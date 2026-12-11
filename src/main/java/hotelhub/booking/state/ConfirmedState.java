package hotelhub.booking.state;

import hotelhub.error.InvalidStateTransitionException;
import hotelhub.shared.DateRange;
import java.time.LocalDate;

public final class ConfirmedState extends BookingState {
    @Override
    public String label() {
        return "CONFIRMED";
    }

    @Override
    public BookingState checkIn(DateRange stay, LocalDate today) {
        if (!today.equals(stay.checkIn())) {
            throw new InvalidStateTransitionException("Check-in is only allowed on " + stay.checkIn() + ".");
        }
        return new CheckedInState();
    }

    @Override
    public BookingState markNoShow(DateRange stay, LocalDate today) {
        if (today.isBefore(stay.checkIn())) {
            throw new InvalidStateTransitionException("A no-show can be recorded from " + stay.checkIn() + ".");
        }
        return new NoShowState();
    }

    @Override
    public BookingState cancel() {
        return new CancelledState();
    }

    @Override
    public boolean refundOnCancel() {
        return true;
    }

    @Override
    public boolean reservesRoom() {
        return true;
    }

    @Override
    public boolean countsInReports() {
        return true;
    }
}
