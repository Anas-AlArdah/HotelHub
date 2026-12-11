package hotelhub.repository;

import hotelhub.booking.Booking;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BookingRepository {
    Optional<Booking> find(UUID id);

    List<Booking> list();

    void save(Booking value);

    void remove(UUID id);

    List<Booking> findByRoom(int number);
}
