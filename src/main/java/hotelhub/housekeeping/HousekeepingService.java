package hotelhub.housekeeping;

import hotelhub.error.InvalidUndoRedoException;
import hotelhub.error.RecordNotFoundException;
import hotelhub.error.RoomNotAvailableException;
import hotelhub.repository.HousekeepingTaskRepository;
import hotelhub.repository.RoomRepository;
import hotelhub.room.Room;
import hotelhub.room.RoomStatus;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class HousekeepingService {
    private final HousekeepingTaskRepository tasks;
    private final RoomRepository rooms;

    public HousekeepingService(HousekeepingTaskRepository tasks, RoomRepository rooms) {
        this.tasks = tasks;
        this.rooms = rooms;
    }

    public void openCheckoutTask(UUID bookingId, int roomNumber, Instant at) {
        tasks.save(new HousekeepingTask(bookingId, roomNumber, at, false));
    }

    public HousekeepingTask requireOpenTask(UUID bookingId) {
        return tasks.find(bookingId)
                .filter(task -> !task.completed())
                .orElseThrow(() -> new InvalidUndoRedoException(
                        "Check-out cannot be undone because its housekeeping task is missing or already completed."));
    }

    public void withdrawCheckoutTask(UUID bookingId) {
        requireOpenTask(bookingId);
        tasks.remove(bookingId);
    }

    public List<HousekeepingTask> listTasks() {
        return tasks.list();
    }

    public HousekeepingTask markCleaned(UUID bookingId) {
        HousekeepingTask task = tasks.find(bookingId)
                .orElseThrow(() -> new RecordNotFoundException("Housekeeping task " + bookingId + " was not found."));
        if (task.completed()) {
            throw new RoomNotAvailableException("This housekeeping task is already completed.");
        }
        Room room = rooms.find(task.roomNumber())
                .orElseThrow(() -> new RecordNotFoundException("Room " + task.roomNumber() + " was not found."));
        if (room.status() != RoomStatus.DIRTY) {
            throw new RoomNotAvailableException("Room " + room.number() + " is " + room.status() + " and cannot be marked cleaned.");
        }
        HousekeepingTask completed = task.complete();
        rooms.save(room.withStatus(RoomStatus.AVAILABLE));
        tasks.save(completed);
        return completed;
    }
}
