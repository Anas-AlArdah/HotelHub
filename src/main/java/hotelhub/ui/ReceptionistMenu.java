package hotelhub.ui;

import hotelhub.booking.Booking;
import hotelhub.booking.BookingExtras;
import hotelhub.booking.BookingRequest;
import hotelhub.booking.BookingService;
import hotelhub.command.CancelBookingCommand;
import hotelhub.command.CheckInCommand;
import hotelhub.command.CheckOutCommand;
import hotelhub.command.CommandHistory;
import hotelhub.command.CreateBookingCommand;
import hotelhub.error.InvalidBookingException;
import hotelhub.error.InvalidEmailException;
import hotelhub.error.InvalidStateTransitionException;
import hotelhub.error.InvalidUndoRedoException;
import hotelhub.error.PaymentDeclinedException;
import hotelhub.error.RecordNotFoundException;
import hotelhub.error.RoomNotAvailableException;
import hotelhub.guest.Guest;
import hotelhub.guest.GuestService;
import hotelhub.guest.Membership;
import hotelhub.repository.RoomRepository;
import hotelhub.room.Room;
import hotelhub.room.RoomStatus;
import hotelhub.shared.Money;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public final class ReceptionistMenu {
    private final ConsoleIO io;
    private final GuestService guests;
    private final BookingService bookings;
    private final RoomRepository rooms;
    private final CommandHistory history;

    public ReceptionistMenu(ConsoleIO io, GuestService guests, BookingService bookings, RoomRepository rooms,
            CommandHistory history) {
        this.io = io;
        this.guests = guests;
        this.bookings = bookings;
        this.rooms = rooms;
        this.history = history;
    }

    public void run() {
        while (true) {
            io.print("""

                    Receptionist
                    1. Register guest
                    2. List guests
                    3. List rooms
                    4. Create booking
                    5. List bookings
                    6. Pay booking
                    7. Check in
                    8. Check out
                    9. Cancel booking
                    10. Mark no-show
                    11. Undo
                    12. Redo
                    0. Back""");
            try {
                switch (io.read("Choice: ")) {
                    case "1" -> registerGuest();
                    case "2" -> listGuests();
                    case "3" -> listRooms();
                    case "4" -> createBooking();
                    case "5" -> listBookings();
                    case "6" -> pay();
                    case "7" -> checkIn();
                    case "8" -> checkOut();
                    case "9" -> cancel();
                    case "10" -> markNoShow();
                    case "11" -> undo();
                    case "12" -> redo();
                    case "0" -> { return; }
                    default -> io.print("Choose a menu number.");
                }
            } catch (IllegalArgumentException | InvalidBookingException | InvalidEmailException
                    | InvalidStateTransitionException | InvalidUndoRedoException | PaymentDeclinedException
                    | RecordNotFoundException | RoomNotAvailableException exception) {
                io.print("Error: " + exception.getMessage());
            }
        }
    }

    private void registerGuest() {
        String name = io.read("Guest name: ");
        String email = io.read("Email: ");
        String phone = io.read("Phone (optional): ");
        Membership membership = io.choose(List.of(Membership.values()), Membership::name, "membership");
        Guest guest = guests.register(name, email, Optional.of(phone), membership);
        io.print("Guest registered: " + describeGuest(guest) + ".");
    }

    private void listGuests() {
        List<Guest> registered = guests.list();
        if (registered.isEmpty()) {
            io.print("No guests are registered.");
        }
        registered.forEach(guest -> io.print(describeGuest(guest) + " | Phone: " + guest.phone().orElse("none")));
    }

    private void listRooms() {
        rooms.list().forEach(room -> io.print(describeRoom(room)));
    }

    private void createBooking() {
        Guest guest = io.choose(guests.list(), this::describeGuest, "guest");
        Room room = io.choose(rooms.list(), this::describeRoom, "room");
        if (room.status() == RoomStatus.MAINTENANCE) {
            throw new RoomNotAvailableException("Room " + room.number() + " is under maintenance and cannot be booked.");
        }
        LocalDate checkIn = io.date("Check-in (YYYY-MM-DD): ");
        LocalDate checkOut = io.date("Check-out (YYYY-MM-DD): ");
        boolean bed = io.yesOrNo("Extra bed, 15.00 per night (y/N): ");
        boolean pickup = io.yesOrNo("Airport pickup, 20.00 once (y/N): ");
        boolean late = io.yesOrNo("Late checkout, 25.00 once (y/N): ");
        String requests = io.read("Special requests (optional): ");
        BookingExtras extras = new BookingExtras(bed, pickup, late, Optional.of(requests));
        UUID id = UUID.randomUUID();
        history.execute(new CreateBookingCommand(bookings,
                new BookingRequest(id, guest.id(), room.number(), checkIn, checkOut, extras)));
        io.print("Booking created: " + describeBooking(bookings.find(id)) + ".");
    }

    private void listBookings() {
        List<Booking> saved = bookings.list();
        if (saved.isEmpty()) {
            io.print("No bookings exist.");
        }
        for (Booking booking : saved) {
            io.print(describeBooking(booking) + " | ID: " + booking.id());
            BookingExtras extras = booking.extras();
            io.print("  Extra bed: " + yesNo(extras.extraBed()) + " | Airport pickup: " + yesNo(extras.airportPickup())
                    + " | Late checkout: " + yesNo(extras.lateCheckout())
                    + " | Special requests: " + extras.specialRequests().orElse("none"));
        }
    }

    private void pay() {
        Booking paid = bookings.pay(selectBooking());
        io.print("Payment accepted via " + paid.payment().orElseThrow().provider() + ". " + describeBooking(paid) + ".");
    }

    private void checkIn() {
        UUID id = selectBooking();
        history.execute(new CheckInCommand(bookings, id));
        io.print("Guest checked in. " + describeBooking(bookings.find(id)) + ".");
    }

    private void checkOut() {
        UUID id = selectBooking();
        history.execute(new CheckOutCommand(bookings, id));
        io.print("Guest checked out. A housekeeping task was opened for room " + bookings.find(id).roomNumber() + ".");
    }

    private void cancel() {
        UUID id = selectBooking();
        history.execute(new CancelBookingCommand(bookings, id));
        Booking cancelled = bookings.find(id);
        Money refund = cancelled.refund().map(receipt -> receipt.amount())
                .orElseGet(() -> Money.of(BigDecimal.ZERO, cancelled.total().currency()));
        io.print("Booking cancelled. Refund paid: " + refund + ".");
    }

    private void markNoShow() {
        Booking booking = bookings.markNoShow(selectBooking());
        io.print("Booking marked as a no-show. " + describeBooking(booking) + ".");
    }

    private void undo() {
        history.undo();
        io.print("Undid the last receptionist command.");
    }

    private void redo() {
        history.redo();
        io.print("Redid the last undone receptionist command.");
    }

    private UUID selectBooking() {
        return io.choose(bookings.list(), this::describeBooking, "booking").id();
    }

    private String describeGuest(Guest guest) {
        return guest.name() + " | " + guest.email().value() + " | " + guest.membership();
    }

    private String describeRoom(Room room) {
        return room.number() + " | " + room.type() + " | " + room.status();
    }

    private String describeBooking(Booking booking) {
        return booking.guest().name() + " | Room " + booking.roomNumber() + " | " + booking.stay().checkIn()
                + " to " + booking.stay().checkOut() + " | " + booking.state().label() + " | " + booking.total();
    }

    private String yesNo(boolean selected) {
        return selected ? "yes" : "no";
    }
}
