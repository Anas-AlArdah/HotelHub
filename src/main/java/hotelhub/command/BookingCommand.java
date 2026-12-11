package hotelhub.command;

import hotelhub.booking.BookingChange;
import hotelhub.booking.BookingService;
import hotelhub.error.InvalidUndoRedoException;
import java.util.Optional;
import java.util.UUID;

public abstract class BookingCommand implements Command {
    protected final BookingService receiver;
    private final UUID id;
    private Optional<BookingChange> change = Optional.empty();

    protected BookingCommand(BookingService receiver, UUID id) {
        this.receiver = receiver;
        this.id = id;
    }

    @Override
    public UUID bookingId() {
        return id;
    }

    @Override
    public final void execute() {
        remember(apply());
    }

    @Override
    public final void undo() {
        receiver.reverse(lastChange());
    }

    protected abstract BookingChange apply();

    protected BookingChange lastChange() {
        return change.orElseThrow(() -> new InvalidUndoRedoException("This command has not run yet."));
    }

    protected void remember(BookingChange change) {
        this.change = Optional.of(change);
    }
}
