package hotelhub.booking.state;

import hotelhub.error.InvalidStateTransitionException;
import hotelhub.shared.DateRange;
import java.time.LocalDate;

public abstract class BookingState {
    protected BookingState() {
    }

    public abstract String label();

    public BookingState pay() {
        throw invalid("pay");
    }

    public BookingState checkIn(DateRange stay, LocalDate today) {
        throw invalid("check in");
    }

    public BookingState checkOut() {
        throw invalid("check out");
    }

    public BookingState cancel() {
        throw invalid("cancel");
    }

    public BookingState markNoShow(DateRange stay, LocalDate today) {
        throw invalid("mark as a no-show");
    }

    public boolean refundOnCancel() {
        return false;
    }

    public boolean reservesRoom() {
        return false;
    }

    public boolean countsInReports() {
        return false;
    }

    protected InvalidStateTransitionException invalid(String action) {
        return new InvalidStateTransitionException(
                "Invalid state transition: cannot " + action + " a " + label() + " booking.");
    }
}
