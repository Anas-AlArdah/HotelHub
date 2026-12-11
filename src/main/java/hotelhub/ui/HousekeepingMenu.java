package hotelhub.ui;

import hotelhub.error.RecordNotFoundException;
import hotelhub.error.RoomNotAvailableException;
import hotelhub.housekeeping.HousekeepingService;
import hotelhub.housekeeping.HousekeepingTask;
import java.util.List;

public final class HousekeepingMenu {
    private final ConsoleIO io;
    private final HousekeepingService housekeeping;

    public HousekeepingMenu(ConsoleIO io, HousekeepingService housekeeping) {
        this.io = io;
        this.housekeeping = housekeeping;
    }

    public void run() {
        while (true) {
            io.print("""

                    Housekeeping
                    1. List housekeeping tasks
                    2. Mark a room cleaned
                    0. Back""");
            try {
                switch (io.read("Choice: ")) {
                    case "1" -> listTasks();
                    case "2" -> markCleaned();
                    case "0" -> { return; }
                    default -> io.print("Choose a menu number.");
                }
            } catch (IllegalArgumentException | RecordNotFoundException | RoomNotAvailableException exception) {
                io.print("Error: " + exception.getMessage());
            }
        }
    }

    private void listTasks() {
        List<HousekeepingTask> tasks = housekeeping.listTasks();
        if (tasks.isEmpty()) {
            io.print("No housekeeping tasks.");
        }
        tasks.forEach(task -> io.print(describeTask(task) + " | Created " + task.createdAt()));
    }

    private void markCleaned() {
        List<HousekeepingTask> open = housekeeping.listTasks().stream().filter(task -> !task.completed()).toList();
        HousekeepingTask selected = io.choose(open, this::describeTask, "open task");
        HousekeepingTask completed = housekeeping.markCleaned(selected.bookingId());
        io.print("Room " + completed.roomNumber() + " is AVAILABLE. Task completed.");
    }

    private String describeTask(HousekeepingTask task) {
        return "Room " + task.roomNumber() + " | " + (task.completed() ? "completed" : "open")
                + " | Booking " + task.bookingId();
    }
}
