package hotelhub.repository;

import hotelhub.housekeeping.HousekeepingTask;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HousekeepingTaskRepository {
    Optional<HousekeepingTask> find(UUID bookingId);

    List<HousekeepingTask> list();

    void save(HousekeepingTask value);

    void remove(UUID bookingId);
}
