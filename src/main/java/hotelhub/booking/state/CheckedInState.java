package hotelhub.booking.state;

public final class CheckedInState extends BookingState {
    @Override
    public String label() {
        return "CHECKED_IN";
    }

    @Override
    public BookingState checkOut() {
        return new CheckedOutState();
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
