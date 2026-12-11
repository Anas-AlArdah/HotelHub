package hotelhub.command;

import hotelhub.booking.BookingChange;
import hotelhub.booking.BookingRequest;
import hotelhub.booking.BookingService;

public final class CreateBookingCommand extends BookingCommand {
    private final BookingRequest request;

    public CreateBookingCommand(BookingService receiver, BookingRequest request) {
        super(receiver, request.id());
        this.request = request;
    }

    @Override
    protected BookingChange apply() {
        return receiver.create(request);
    }

    @Override
    public void redo() {
        remember(receiver.recreate(lastChange().after()));
    }

    @Override
    public String toString() {
        return "Create booking";
    }
}
