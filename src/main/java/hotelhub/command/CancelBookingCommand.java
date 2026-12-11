package hotelhub.command;

import hotelhub.booking.BookingChange;
import hotelhub.booking.BookingService;
import java.util.UUID;

public final class CancelBookingCommand extends BookingCommand {
    public CancelBookingCommand(BookingService receiver, UUID id) {
        super(receiver, id);
    }

    @Override
    protected BookingChange apply() {
        return receiver.cancel(bookingId());
    }

    @Override
    public String toString() {
        return "Cancel booking";
    }
}
