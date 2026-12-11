package hotelhub.command;

import hotelhub.booking.BookingChange;
import hotelhub.booking.BookingService;
import java.util.UUID;

public final class CheckInCommand extends BookingCommand {
    public CheckInCommand(BookingService receiver, UUID id) {
        super(receiver, id);
    }

    @Override
    protected BookingChange apply() {
        return receiver.checkIn(bookingId());
    }

    @Override
    public String toString() {
        return "Check in";
    }
}
