package hotelhub.booking.state;

public final class PendingState extends BookingState {
    @Override
    public String label() {
        return "PENDING";
    }

    @Override
    public BookingState pay() {
        return new ConfirmedState();
    }

    @Override
    public BookingState cancel() {
        return new CancelledState();
    }

    @Override
    public boolean reservesRoom() {
        return true;
    }
}
