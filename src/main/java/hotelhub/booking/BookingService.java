package hotelhub.booking;

import hotelhub.booking.state.BookingState;
import hotelhub.error.InvalidBookingException;
import hotelhub.error.InvalidUndoRedoException;
import hotelhub.error.RecordNotFoundException;
import hotelhub.error.RoomNotAvailableException;
import hotelhub.event.BookingEvent;
import hotelhub.event.BookingEventPublisher;
import hotelhub.event.BookingEventType;
import hotelhub.guest.Guest;
import hotelhub.housekeeping.HousekeepingService;
import hotelhub.payment.PaymentReceipt;
import hotelhub.payment.PaymentService;
import hotelhub.payment.RefundReceipt;
import hotelhub.pricing.PricingService;
import hotelhub.repository.BookingRepository;
import hotelhub.repository.GuestRepository;
import hotelhub.repository.RoomRepository;
import hotelhub.room.Room;
import hotelhub.room.RoomStatus;
import hotelhub.shared.DateRange;
import hotelhub.shared.Money;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public final class BookingService {
    private final BookingRepository bookings;
    private final GuestRepository guests;
    private final RoomRepository rooms;
    private final PricingService pricing;
    private final PaymentService payments;
    private final BookingEventPublisher events;
    private final HousekeepingService housekeeping;
    private final Clock clock;

    public BookingService(BookingRepository bookings, GuestRepository guests, RoomRepository rooms,
            PricingService pricing, PaymentService payments, BookingEventPublisher events,
            HousekeepingService housekeeping, Clock clock) {
        this.bookings = bookings;
        this.guests = guests;
        this.rooms = rooms;
        this.pricing = pricing;
        this.payments = payments;
        this.events = events;
        this.housekeeping = housekeeping;
        this.clock = clock;
    }

    public BookingChange create(BookingRequest request) {
        if (request == null || request.id() == null || request.guestId() == null || request.extras() == null
                || request.roomNumber() <= 0) {
            throw new InvalidBookingException("A booking needs an ID, guest, room, dates and extras selection.");
        }
        if (bookings.find(request.id()).isPresent()) {
            throw new InvalidBookingException("A booking with ID " + request.id() + " already exists.");
        }
        Guest guest = guests.find(request.guestId())
                .orElseThrow(() -> new RecordNotFoundException("Guest " + request.guestId() + " was not found."));
        Room room = findRoom(request.roomNumber());
        DateRange stay = new DateRange(request.checkIn(), request.checkOut());
        requireRoomForStay(room, stay, Optional.empty());
        BookingExtras extras = request.extras();
        Money total = pricing.quote(room, stay, guest.membership(), extras);
        Booking booking = new BookingBuilder(request.id(), guest, room.number(), stay.checkIn(), stay.checkOut(), total)
                .extraBed(extras.extraBed())
                .airportPickup(extras.airportPickup())
                .lateCheckout(extras.lateCheckout())
                .specialRequests(extras.specialRequests())
                .build();
        return saveCreation(booking);
    }

    public Booking find(UUID id) {
        return bookings.find(id).orElseThrow(() -> new RecordNotFoundException("Booking " + id + " was not found."));
    }

    public List<Booking> list() {
        return bookings.list();
    }

    public Booking pay(UUID id) {
        Booking booking = find(id);
        BookingState next = booking.state().pay();
        PaymentReceipt receipt = payments.charge(booking.total(), booking.id());
        Booking updated = booking.withState(next, Optional.of(receipt), Optional.empty());
        commit(stateChange(booking, updated), BookingEventType.STATE_CHANGED);
        return updated;
    }

    public BookingChange checkIn(UUID id) {
        Booking booking = find(id);
        BookingState next = booking.state().checkIn(booking.stay(), LocalDate.now(clock));
        Room room = findRoom(booking.roomNumber());
        if (room.status() != RoomStatus.AVAILABLE) {
            throw new RoomNotAvailableException("Room " + room.number() + " is " + room.status()
                    + ". Check-in requires an available room.");
        }
        BookingChange change = roomChange(booking, next, room, RoomStatus.OCCUPIED);
        commit(change, BookingEventType.STATE_CHANGED);
        return change;
    }

    public BookingChange checkOut(UUID id) {
        Booking booking = find(id);
        BookingState next = booking.state().checkOut();
        Room room = findRoom(booking.roomNumber());
        if (room.status() != RoomStatus.OCCUPIED) {
            throw new RoomNotAvailableException("Room " + room.number() + " must be OCCUPIED to check out.");
        }
        BookingChange change = roomChange(booking, next, room, RoomStatus.DIRTY);
        commit(change, BookingEventType.CHECKED_OUT);
        return change;
    }

    public BookingChange cancel(UUID id) {
        Booking booking = find(id);
        BookingState next = booking.state().cancel();
        Optional<RefundReceipt> refund = Optional.empty();
        if (booking.state().refundOnCancel()) {
            PaymentReceipt receipt = booking.payment().orElseThrow();
            refund = payments.refund(receipt, booking.guest().membership(), booking.stay().checkIn());
        }
        Booking updated = booking.withState(next, booking.payment(), refund);
        BookingChange change = stateChange(booking, updated);
        commit(change, BookingEventType.STATE_CHANGED);
        return change;
    }

    public Booking markNoShow(UUID id) {
        Booking booking = find(id);
        BookingState next = booking.state().markNoShow(booking.stay(), LocalDate.now(clock));
        Booking updated = booking.withState(next, booking.payment(), Optional.empty());
        commit(stateChange(booking, updated), BookingEventType.STATE_CHANGED);
        return updated;
    }

    public void reverse(BookingChange change) {
        Booking after = change.after();
        if (after.refund().isPresent()) {
            throw new InvalidUndoRedoException("This cancellation cannot be undone because its refund was already paid.");
        }
        if (bookings.find(after.id()).orElse(null) != after) {
            throw new InvalidUndoRedoException("Undo is unavailable because the booking changed after this command.");
        }
        if (change.before().isEmpty()) {
            bookings.remove(after.id());
            publish(BookingEventType.REMOVED, after, labelOf(after), Optional.empty());
            return;
        }
        Booking before = change.before().orElseThrow();
        Room room = findRoom(before.roomNumber());
        if (change.roomAfter().isPresent() && change.roomAfter().get() != room) {
            throw new InvalidUndoRedoException("Undo is unavailable because room " + room.number()
                    + " changed after this command.");
        }
        boolean undoCheckout = change.roomAfter().isPresent() && room.status() == RoomStatus.DIRTY;
        if (undoCheckout && housekeeping.requireOpenTask(after.id()).roomNumber() != room.number()) {
            throw new InvalidUndoRedoException("Undo is unavailable because the housekeeping task has a different room.");
        }
        if (before.state().reservesRoom()) {
            try {
                requireRoomForStay(room, before.stay(), Optional.of(before.id()));
            } catch (RoomNotAvailableException exception) {
                throw new InvalidUndoRedoException("Undo is unavailable. " + exception.getMessage());
            }
        }
        bookings.save(before);
        change.roomBefore().ifPresent(rooms::save);
        publish(undoCheckout ? BookingEventType.CHECKOUT_UNDONE : BookingEventType.STATE_CHANGED,
                before, labelOf(after), labelOf(before));
    }

    public BookingChange recreate(Booking snapshot) {
        if (bookings.find(snapshot.id()).isPresent()) {
            throw new InvalidUndoRedoException("Redo is unavailable because booking " + snapshot.id() + " already exists.");
        }
        if (snapshot.payment().isPresent() || !snapshot.state().reservesRoom()) {
            throw new InvalidUndoRedoException("Redo requires an unpaid booking creation.");
        }
        Room room = findRoom(snapshot.roomNumber());
        try {
            requireRoomForStay(room, snapshot.stay(), Optional.empty());
        } catch (RoomNotAvailableException exception) {
            throw new InvalidUndoRedoException("Redo is unavailable. " + exception.getMessage());
        }
        return saveCreation(snapshot);
    }

    private Room findRoom(int number) {
        return rooms.find(number).orElseThrow(() -> new RecordNotFoundException("Room " + number + " was not found."));
    }

    private void requireRoomForStay(Room room, DateRange stay, Optional<UUID> exclude) {
        if (room.status() == RoomStatus.MAINTENANCE) {
            throw new RoomNotAvailableException("Room " + room.number() + " is under maintenance and is not available.");
        }
        for (Booking existing : bookings.findByRoom(room.number())) {
            if (!exclude.equals(Optional.of(existing.id())) && existing.state().reservesRoom()
                    && existing.stay().overlaps(stay)) {
                throw new RoomNotAvailableException("Room " + room.number()
                        + " is not available because it is already booked for overlapping dates.");
            }
        }
    }

    private BookingChange saveCreation(Booking booking) {
        BookingChange change = new BookingChange(Optional.empty(), booking, Optional.empty(), Optional.empty());
        commit(change, BookingEventType.CREATED);
        return change;
    }

    private BookingChange stateChange(Booking before, Booking after) {
        return new BookingChange(Optional.of(before), after, Optional.empty(), Optional.empty());
    }

    private BookingChange roomChange(Booking booking, BookingState next, Room room, RoomStatus status) {
        Booking after = booking.withState(next, booking.payment(), booking.refund());
        return new BookingChange(Optional.of(booking), after, Optional.of(room), Optional.of(room.withStatus(status)));
    }

    private void commit(BookingChange change, BookingEventType type) {
        Booking after = change.after();
        bookings.save(after);
        change.roomAfter().ifPresent(rooms::save);
        publish(type, after, change.before().flatMap(this::labelOf), labelOf(after));
    }

    private Optional<String> labelOf(Booking booking) {
        return Optional.of(booking.state().label());
    }

    private void publish(BookingEventType type, Booking booking, Optional<String> from, Optional<String> to) {
        events.publish(new BookingEvent(type, booking.id(), booking.guest(), booking.roomNumber(), from, to, clock.instant()));
    }
}
