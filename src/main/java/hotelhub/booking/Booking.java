package hotelhub.booking;

import hotelhub.booking.state.BookingState;
import hotelhub.booking.state.PendingState;
import hotelhub.guest.Guest;
import hotelhub.payment.PaymentReceipt;
import hotelhub.payment.RefundReceipt;
import hotelhub.shared.DateRange;
import hotelhub.shared.Money;
import java.util.Optional;
import java.util.UUID;

public final class Booking {
    private final UUID id;
    private final Guest guest;
    private final int roomNumber;
    private final DateRange stay;
    private final BookingExtras extras;
    private final Money total;
    private final BookingState state;
    private final Optional<PaymentReceipt> payment;
    private final Optional<RefundReceipt> refund;

    Booking(BookingBuilder builder, DateRange stay, BookingExtras extras) {
        id = builder.id;
        guest = builder.guest;
        roomNumber = builder.roomNumber;
        this.stay = stay;
        this.extras = extras;
        total = builder.total;
        state = new PendingState();
        payment = Optional.empty();
        refund = Optional.empty();
    }

    private Booking(Booking original, BookingState state, Optional<PaymentReceipt> payment,
            Optional<RefundReceipt> refund) {
        id = original.id;
        guest = original.guest;
        roomNumber = original.roomNumber;
        stay = original.stay;
        extras = original.extras;
        total = original.total;
        this.state = state;
        this.payment = payment;
        this.refund = refund;
    }

    public UUID id() {
        return id;
    }

    public Guest guest() {
        return guest;
    }

    public int roomNumber() {
        return roomNumber;
    }

    public DateRange stay() {
        return stay;
    }

    public BookingExtras extras() {
        return extras;
    }

    public Money total() {
        return total;
    }

    public BookingState state() {
        return state;
    }

    public Optional<PaymentReceipt> payment() {
        return payment;
    }

    public Optional<RefundReceipt> refund() {
        return refund;
    }

    Booking withState(BookingState next, Optional<PaymentReceipt> payment, Optional<RefundReceipt> refund) {
        return new Booking(this, next, payment, refund);
    }
}
