package hotelhub.booking.state;

public final class CheckedOutState extends BookingState {
    @Override
    public String label() {
        return "CHECKED_OUT";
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
