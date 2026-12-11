package hotelhub.command;

import hotelhub.audit.AuditEntry;
import hotelhub.audit.AuditLog;
import hotelhub.error.InvalidUndoRedoException;
import java.time.Clock;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Locale;
import java.util.Optional;

public final class CommandHistory {
    private final Deque<Command> undoStack = new ArrayDeque<>();
    private final Deque<Command> redoStack = new ArrayDeque<>();
    private final AuditLog audit;
    private final Clock clock;

    public CommandHistory(AuditLog audit, Clock clock) {
        this.audit = audit;
        this.clock = clock;
    }

    public void execute(Command command) {
        run("EXECUTE", command, command::execute);
        undoStack.push(command);
        redoStack.clear();
    }

    public void undo() {
        Command command = peek(undoStack, "UNDO");
        run("UNDO", command, command::undo);
        undoStack.pop();
        redoStack.push(command);
    }

    public void redo() {
        Command command = peek(redoStack, "REDO");
        run("REDO", command, command::redo);
        redoStack.pop();
        undoStack.push(command);
    }

    private Command peek(Deque<Command> stack, String action) {
        Command command = stack.peek();
        if (command == null) {
            String message = "There is no command to " + action.toLowerCase(Locale.ROOT) + ".";
            record(action, Optional.empty(), "Refused: " + message);
            throw new InvalidUndoRedoException(message);
        }
        return command;
    }

    private void run(String action, Command command, Runnable operation) {
        try {
            operation.run();
        } catch (RuntimeException exception) {
            record(action, Optional.of(command), command + " refused. " + exception.getMessage());
            throw exception;
        }
        record(action, Optional.of(command), command + " succeeded.");
    }

    private void record(String action, Optional<Command> command, String detail) {
        audit.append(new AuditEntry(clock.instant(), action, command.map(Command::bookingId), detail));
    }
}
