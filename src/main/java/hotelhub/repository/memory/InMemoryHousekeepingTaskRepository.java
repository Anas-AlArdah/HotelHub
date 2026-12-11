package hotelhub.repository.memory;

import hotelhub.repository.HousekeepingTaskRepository;
import hotelhub.housekeeping.HousekeepingTask;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.LinkedHashMap;
import java.util.Map;

public final class InMemoryHousekeepingTaskRepository implements HousekeepingTaskRepository {
    private final Map<UUID, HousekeepingTask> values = new LinkedHashMap<>();

    @Override
    public Optional<HousekeepingTask> find(UUID bookingId) {
        return Optional.ofNullable(values.get(bookingId));
    }

    @Override
    public List<HousekeepingTask> list() {
        return List.copyOf(values.values());
    }

    @Override
    public void save(HousekeepingTask value) {
        values.put(value.bookingId(), value);
    }

    @Override
    public void remove(UUID bookingId) {
        values.remove(bookingId);
    }
}
