package hotelhub.repository;

import hotelhub.room.Room;
import java.util.List;
import java.util.Optional;

public interface RoomRepository {
    Optional<Room> find(int number);

    List<Room> list();

    void save(Room value);
}
