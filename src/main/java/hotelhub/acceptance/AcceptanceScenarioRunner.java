package hotelhub.acceptance;

import hotelhub.app.HotelServices;
import hotelhub.audit.AuditEntry;
import hotelhub.booking.Booking;
import hotelhub.booking.BookingExtras;
import hotelhub.booking.BookingRequest;
import hotelhub.command.CancelBookingCommand;
import hotelhub.command.CheckInCommand;
import hotelhub.command.CheckOutCommand;
import hotelhub.command.CreateBookingCommand;
import hotelhub.error.InvalidEmailException;
import hotelhub.error.InvalidStateTransitionException;
import hotelhub.error.InvalidUndoRedoException;
import hotelhub.error.PaymentDeclinedException;
import hotelhub.error.RoomNotAvailableException;
import hotelhub.guest.Guest;
import hotelhub.guest.Membership;
import hotelhub.housekeeping.HousekeepingTask;
import hotelhub.payment.PaymentProvider;
import hotelhub.payment.PaymentReceipt;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class AcceptanceScenarioRunner {
    private static final LocalDate MAR_10 = LocalDate.of(2027, 3, 10);
    private static final LocalDate JUL_1 = LocalDate.of(2027, 7, 1);
    private static final LocalDate NOV_5 = LocalDate.of(2027, 11, 5);
    private static final BookingExtras NO_EXTRAS = new BookingExtras(false, false, false, Optional.empty());
    private static final BookingExtras BED = new BookingExtras(true, false, false, Optional.empty());
    private static final BookingExtras TRANSFER_AND_LATE = new BookingExtras(false, true, true, Optional.empty());

    private final BiFunction<Clock, Consumer<String>, HotelServices> assemble;
    private final ZoneId zone;

    public AcceptanceScenarioRunner(BiFunction<Clock, Consumer<String>, HotelServices> assemble, ZoneId zone) {
        this.assemble = assemble;
        this.zone = zone;
    }

    public List<ScenarioResult> runAll() {
        List<ScenarioResult> results = new ArrayList<>();
        results.addAll(pricing());
        results.addAll(payments());
        results.addAll(refunds());
        results.addAll(lifecycle());
        results.addAll(undoRedo());
        return List.copyOf(results);
    }

    private List<ScenarioResult> pricing() {
        return List.of(
                compare("P1", "174.00", () -> standardTotal(Membership.REGULAR, 101, MAR_10, 3, NO_EXTRAS)),
                compare("P2", "231.42", () -> standardTotal(Membership.SILVER, 201, NOV_5, 2, BED)),
                compare("P3", "1702.56", () -> standardTotal(Membership.GOLD, 301, JUL_1, 8, TRANSFER_AND_LATE)),
                compare("P4", "266.22", () -> {
                    HotelServices ramadan = fresh(clockOn(LocalDate.of(2027, 2, 1)), message -> { });
                    ramadan.pricing().usePolicy(ramadan.policies().get("Ramadan Offer"));
                    return total(create(ramadan, Membership.REGULAR, 201, LocalDate.of(2027, 2, 15), 3, NO_EXTRAS, false));
                }),
                compare("P5", "231.42 before and 231.42 after the switch", () -> {
                    HotelServices switching = fresh(clockOn(MAR_10.minusDays(30)), message -> { });
                    Booking p2 = create(switching, Membership.SILVER, 201, NOV_5, 2, BED, false);
                    switching.pricing().usePolicy(switching.policies().get("Ramadan Offer"));
                    return total(p2) + " before and " + total(switching.bookings().find(p2.id())) + " after the switch";
                }));
    }

    private String standardTotal(Membership membership, int room, LocalDate arrival, int nights, BookingExtras extras) {
        HotelServices hotel = fresh(clockOn(arrival.minusDays(30)), message -> { });
        return total(create(hotel, membership, room, arrival, nights, extras, false));
    }

    private List<ScenarioResult> payments() {
        ScenarioClock clock = clockOn(MAR_10.minusDays(9));
        HotelServices payFast = fresh(clock, message -> { });
        HotelServices retry = fresh(clock, message -> { });
        UUID retryId = UUID.randomUUID();
        return List.of(
                compare("Y1", "CONFIRMED; PAYFAST charged 174.00", () -> {
                    Booking booking = create(payFast, Membership.REGULAR, 101, MAR_10, 3, NO_EXTRAS, false);
                    return paymentResult(payFast.bookings().pay(booking.id()));
                }),
                compare("Y2", "3784.50; PENDING; no payment; GlobalPay declined the payment because it is over the GlobalPay limit of 3000.00.", () -> {
                    Guest guest = register(retry, Membership.REGULAR, false);
                    retry.payments().useProvider(PaymentProvider.GLOBALPAY);
                    LocalDate november = NOV_5.withDayOfMonth(1);
                    retry.history().execute(new CreateBookingCommand(retry.bookings(),
                            new BookingRequest(retryId, guest.id(), 301, november, november.plusDays(20), NO_EXTRAS)));
                    try {
                        return paymentResult(retry.bookings().pay(retryId));
                    } catch (PaymentDeclinedException exception) {
                        Booking unpaid = retry.bookings().find(retryId);
                        return total(unpaid) + "; " + paymentResult(unpaid) + "; " + exception.getMessage();
                    }
                }),
                compare("Y3", "CONFIRMED; PAYFAST charged 3784.50", () -> {
                    retry.payments().useProvider(PaymentProvider.PAYFAST);
                    return paymentResult(retry.bookings().pay(retryId));
                }));
    }

    private List<ScenarioResult> refunds() {
        return List.of(
                compare("R1", "CANCELLED; refund 174.00", () -> paidCancellation(9, Membership.REGULAR, 101, MAR_10, 3, NO_EXTRAS)),
                compare("R2", "CANCELLED; refund 87.00", () -> paidCancellation(4, Membership.REGULAR, 101, MAR_10, 3, NO_EXTRAS)),
                compare("R3", "CANCELLED; refund 0.00", () -> paidCancellation(1, Membership.REGULAR, 101, MAR_10, 3, NO_EXTRAS)),
                compare("R4", "CANCELLED; refund 1702.56", () -> paidCancellation(1, Membership.GOLD, 301, JUL_1, 8, TRANSFER_AND_LATE)),
                compare("R5", "CANCELLED; no payment; no refund", () -> {
                    HotelServices hotel = fresh(clockOn(MAR_10.minusDays(9)), message -> { });
                    Booking booking = create(hotel, Membership.REGULAR, 101, MAR_10, 3, NO_EXTRAS, false);
                    Booking cancelled = cancel(hotel, booking.id());
                    return paymentResult(cancelled) + (cancelled.refund().isEmpty() ? "; no refund" : "; refund recorded");
                }));
    }

    private String paidCancellation(int daysBefore, Membership membership, int room, LocalDate arrival, int nights,
            BookingExtras extras) {
        ScenarioClock clock = clockOn(arrival.minusDays(10));
        HotelServices hotel = fresh(clock, message -> { });
        Booking booking = create(hotel, membership, room, arrival, nights, extras, false);
        hotel.bookings().pay(booking.id());
        clock.advanceTo(arrival.minusDays(daysBefore));
        Booking cancelled = cancel(hotel, booking.id());
        return cancelled.state().label() + "; refund " + refund(cancelled);
    }

    private List<ScenarioResult> lifecycle() {
        ScenarioClock clock = clockOn(MAR_10.minusDays(9));
        List<String> notifications = new ArrayList<>();
        HotelServices flow = fresh(clock, notifications::add);
        return List.of(
                compare("L1", "Room 201 is not available because it is already booked for overlapping dates.", () -> {
                    HotelServices hotel = fresh(clock, message -> { });
                    create(hotel, Membership.REGULAR, 201, MAR_10, 3, NO_EXTRAS, false);
                    try {
                        return create(hotel, Membership.REGULAR, 201, MAR_10.plusDays(2), 2, NO_EXTRAS, false).state().label();
                    } catch (RoomNotAvailableException exception) {
                        return exception.getMessage();
                    }
                }),
                compare("L2", "Room 201; PENDING; 2027-03-13 to 2027-03-15", () -> {
                    HotelServices hotel = fresh(clock, message -> { });
                    create(hotel, Membership.REGULAR, 201, MAR_10, 3, NO_EXTRAS, false);
                    Booking adjacent = create(hotel, Membership.REGULAR, 201, MAR_10.plusDays(3), 2, NO_EXTRAS, false);
                    return "Room " + adjacent.roomNumber() + "; " + adjacent.state().label() + "; "
                            + adjacent.stay().checkIn() + " to " + adjacent.stay().checkOut();
                }),
                compare("L3", "Room 302 is under maintenance and is not available.", () -> {
                    HotelServices hotel = fresh(clock, message -> { });
                    try {
                        return create(hotel, Membership.REGULAR, 302, MAR_10, 3, NO_EXTRAS, false).state().label();
                    } catch (RoomNotAvailableException exception) {
                        return exception.getMessage();
                    }
                }),
                compare("L4", "Invalid state transition: cannot check in a PENDING booking. State remains PENDING.", () -> {
                    HotelServices hotel = fresh(clockOn(MAR_10), message -> { });
                    Booking pending = create(hotel, Membership.REGULAR, 101, MAR_10, 3, NO_EXTRAS, false);
                    try {
                        hotel.history().execute(new CheckInCommand(hotel.bookings(), pending.id()));
                        return hotel.bookings().find(pending.id()).state().label();
                    } catch (InvalidStateTransitionException exception) {
                        return exception.getMessage() + " State remains "
                                + hotel.bookings().find(pending.id()).state().label() + ".";
                    }
                }),
                compare("L5", "CHECKED_OUT; DIRTY; 1 open task; email=4, SMS=4, audited transitions=4", () -> {
                    Booking booking = checkOut(flow, clock);
                    List<String> transitions = List.of("NEW -> PENDING", "PENDING -> CONFIRMED",
                            "CONFIRMED -> CHECKED_IN", "CHECKED_IN -> CHECKED_OUT");
                    long audited = transitions.stream().filter(transition -> flow.audit().entries().stream()
                            .anyMatch(entry -> entry.bookingId().equals(Optional.of(booking.id()))
                                    && entry.detail().endsWith(transition))).count();
                    return roomAndTask(flow, booking) + "; email=" + notices(notifications, "[Email]", booking, transitions)
                            + ", SMS=" + notices(notifications, "[SMS]", booking, transitions)
                            + ", audited transitions=" + audited;
                }),
                compare("L6", "Room 101 AVAILABLE; task completed", () -> {
                    HousekeepingTask task = flow.housekeeping().listTasks().get(0);
                    flow.housekeeping().markCleaned(task.bookingId());
                    HousekeepingTask completed = flow.housekeeping().listTasks().get(0);
                    return "Room " + completed.roomNumber() + " " + flow.rooms().find(completed.roomNumber()).orElseThrow().status()
                            + (completed.completed() ? "; task completed" : "; task open");
                }),
                compare("L7", "CONFIRMED; email=1, SMS=0", () -> {
                    List<String> output = new ArrayList<>();
                    HotelServices hotel = fresh(clock, output::add);
                    Booking booking = create(hotel, Membership.REGULAR, 101, MAR_10, 3, NO_EXTRAS, false);
                    output.clear();
                    Booking paid = hotel.bookings().pay(booking.id());
                    List<String> confirmation = List.of("PENDING -> CONFIRMED");
                    return paid.state().label() + "; email=" + notices(output, "[Email]", booking, confirmation)
                            + ", SMS=" + notices(output, "[SMS]", booking, List.of());
                }),
                compare("L8", "Invalid email address. Use an address such as guest@example.com. Guests saved: 0", () -> {
                    HotelServices hotel = fresh(clock, message -> { });
                    try {
                        return hotel.guests().register("Ahmad", "ahmad.mail.com", Optional.empty(), Membership.REGULAR)
                                .email().value();
                    } catch (InvalidEmailException exception) {
                        return exception.getMessage() + " Guests saved: " + hotel.guests().list().size();
                    }
                }));
    }

    private List<ScenarioResult> undoRedo() {
        ScenarioClock clock = clockOn(MAR_10.minusDays(9));
        HotelServices flow = fresh(clock, message -> { });
        return List.of(
                compare("U1", "CHECKED_IN; OCCUPIED; 0 tasks; undo audited", () -> {
                    Booking booking = checkOut(flow, clock);
                    flow.history().undo();
                    return roomAndTask(flow, booking) + "; " + auditOutcome(flow, booking.id(), "UNDO");
                }),
                compare("U2", "CHECKED_OUT; DIRTY; 1 open task; redo audited", () -> {
                    Booking booking = flow.bookings().list().get(0);
                    flow.history().redo();
                    return roomAndTask(flow, booking) + "; " + auditOutcome(flow, booking.id(), "REDO");
                }),
                compare("U3", "CANCELLED; refund 174.00; This cancellation cannot be undone because its refund was already paid. Refusal audited.", () -> {
                    HotelServices hotel = fresh(clockOn(MAR_10.minusDays(9)), message -> { });
                    Booking booking = create(hotel, Membership.REGULAR, 101, MAR_10, 3, NO_EXTRAS, false);
                    hotel.bookings().pay(booking.id());
                    cancel(hotel, booking.id());
                    try {
                        hotel.history().undo();
                        return hotel.bookings().find(booking.id()).state().label();
                    } catch (InvalidUndoRedoException exception) {
                        Booking cancelled = hotel.bookings().find(booking.id());
                        AuditEntry latest = hotel.audit().entries().get(hotel.audit().entries().size() - 1);
                        boolean audited = latest.action().equals("UNDO") && latest.bookingId().equals(Optional.of(booking.id()))
                                && latest.detail().contains(exception.getMessage());
                        return cancelled.state().label() + "; refund " + refund(cancelled) + "; " + exception.getMessage()
                                + (audited ? " Refusal audited." : " Refusal missing from audit.");
                    }
                }));
    }

    private Booking checkOut(HotelServices hotel, ScenarioClock clock) {
        Booking booking = create(hotel, Membership.REGULAR, 101, MAR_10, 3, NO_EXTRAS, true);
        hotel.bookings().pay(booking.id());
        clock.advanceTo(MAR_10);
        hotel.history().execute(new CheckInCommand(hotel.bookings(), booking.id()));
        clock.advanceTo(MAR_10.plusDays(3));
        hotel.history().execute(new CheckOutCommand(hotel.bookings(), booking.id()));
        return hotel.bookings().find(booking.id());
    }

    private Booking create(HotelServices hotel, Membership membership, int room, LocalDate arrival, int nights,
            BookingExtras extras, boolean withPhone) {
        Guest guest = register(hotel, membership, withPhone);
        UUID id = UUID.randomUUID();
        hotel.history().execute(new CreateBookingCommand(hotel.bookings(),
                new BookingRequest(id, guest.id(), room, arrival, arrival.plusDays(nights), extras)));
        return hotel.bookings().find(id);
    }

    private Guest register(HotelServices hotel, Membership membership, boolean withPhone) {
        Optional<String> phone = withPhone ? Optional.of("+9705550100") : Optional.empty();
        return hotel.guests().register("Demo Guest", "guest@example.com", phone, membership);
    }

    private Booking cancel(HotelServices hotel, UUID id) {
        hotel.history().execute(new CancelBookingCommand(hotel.bookings(), id));
        return hotel.bookings().find(id);
    }

    private String paymentResult(Booking booking) {
        Optional<PaymentReceipt> receipt = booking.payment();
        String charged = receipt.map(value -> value.provider() + " charged " + value.amount().amount().toPlainString())
                .orElse("no payment");
        return booking.state().label() + "; " + charged;
    }

    private String roomAndTask(HotelServices hotel, Booking prior) {
        Booking booking = hotel.bookings().find(prior.id());
        String taskSummary = "0 tasks";
        List<HousekeepingTask> tasks = hotel.housekeeping().listTasks();
        if (!tasks.isEmpty()) {
            long open = tasks.stream().filter(task -> task.bookingId().equals(booking.id())
                    && task.roomNumber() == booking.roomNumber() && !task.completed()).count();
            taskSummary = open + " open task" + (open == 1 ? "" : "s");
            if (tasks.size() != open) {
                taskSummary += " and " + (tasks.size() - open) + " other task(s)";
            }
        }
        return booking.state().label() + "; " + hotel.rooms().find(booking.roomNumber()).orElseThrow().status()
                + "; " + taskSummary;
    }

    private String notices(List<String> output, String prefix, Booking booking, List<String> transitions) {
        List<String> delivered = new ArrayList<>();
        for (String message : output) {
            if (message.startsWith(prefix)) {
                String bookingReference = " | Booking " + booking.id() + " | ";
                delivered.add(message.contains(bookingReference)
                        ? message.substring(message.lastIndexOf(" | ") + 3) : message);
            }
        }
        return delivered.equals(transitions) ? Integer.toString(delivered.size()) : delivered.toString();
    }

    private String auditOutcome(HotelServices hotel, UUID id, String action) {
        boolean recorded = hotel.audit().entries().stream().anyMatch(entry -> entry.action().equals(action)
                && entry.bookingId().equals(Optional.of(id)) && entry.detail().equals("Check out succeeded."));
        return action.toLowerCase(Locale.ROOT) + (recorded ? " audited" : " missing from audit");
    }

    private String total(Booking booking) {
        return booking.total().amount().toPlainString();
    }

    private String refund(Booking cancelled) {
        return cancelled.refund().map(receipt -> receipt.amount().amount().toPlainString()).orElse("0.00");
    }

    private HotelServices fresh(ScenarioClock clock, Consumer<String> notifications) {
        HotelServices hotel = assemble.apply(clock, notifications);
        hotel.payments().useProvider(PaymentProvider.PAYFAST);
        return hotel;
    }

    private ScenarioClock clockOn(LocalDate date) {
        return new ScenarioClock(date, zone);
    }

    private ScenarioResult compare(String id, String expected, Supplier<String> scenario) {
        try {
            return new ScenarioResult(id, expected, scenario.get());
        } catch (RuntimeException exception) {
            return new ScenarioResult(id, expected, "Unexpected error: " + exception);
        }
    }
}
