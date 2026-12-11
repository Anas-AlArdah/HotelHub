package hotelhub.booking.state;

public final class CancelledState extends BookingState {
    @Override
    public String label() {
        return "CANCELLED";
    }
}
