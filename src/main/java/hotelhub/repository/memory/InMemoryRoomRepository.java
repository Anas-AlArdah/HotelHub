package hotelhub.repository.memory;

import hotelhub.repository.RoomRepository;
import hotelhub.room.Room;
import java.util.List;
import java.util.Optional;
import java.util.LinkedHashMap;
import java.util.Map;

public final class InMemoryRoomRepository implements RoomRepository {
    private final Map<Integer, Room> values = new LinkedHashMap<>();

    @Override
    public Optional<Room> find(int number) {
        return Optional.ofNullable(values.get(number));
    }

    @Override
    public List<Room> list() {
        return List.copyOf(values.values());
    }

    @Override
    public void save(Room value) {
        values.put(value.number(), value);
    }
}
