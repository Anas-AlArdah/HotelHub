package hotelhub.command;

import java.util.UUID;

public interface Command {
    UUID bookingId();
    void execute();
    void undo();

    default void redo() {
        execute();
    }
}
