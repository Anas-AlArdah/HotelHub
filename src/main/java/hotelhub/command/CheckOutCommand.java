package hotelhub.command;

import hotelhub.booking.BookingChange;
import hotelhub.booking.BookingService;
import java.util.UUID;

public final class CheckOutCommand extends BookingCommand {
    public CheckOutCommand(BookingService receiver, UUID id) {
        super(receiver, id);
    }

    @Override
    protected BookingChange apply() {
        return receiver.checkOut(bookingId());
    }

    @Override
    public String toString() {
        return "Check out";
    }
}
