package hotelhub.housekeeping;

import java.time.Instant;
import java.util.UUID;

public record HousekeepingTask(UUID bookingId, int roomNumber, Instant createdAt, boolean completed) {
    public HousekeepingTask complete() {
        return new HousekeepingTask(bookingId, roomNumber, createdAt, true);
    }
}
