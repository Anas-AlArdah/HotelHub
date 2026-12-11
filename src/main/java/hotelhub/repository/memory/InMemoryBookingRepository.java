package hotelhub.repository.memory;

import hotelhub.repository.BookingRepository;
import hotelhub.booking.Booking;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.ArrayList;

public final class InMemoryBookingRepository implements BookingRepository {
    private final Map<UUID, Booking> values = new LinkedHashMap<>();

    @Override
    public Optional<Booking> find(UUID id) {
        return Optional.ofNullable(values.get(id));
    }

    @Override
    public List<Booking> list() {
        return List.copyOf(values.values());
    }

    @Override
    public void save(Booking value) {
        values.put(value.id(), value);
    }

    @Override
    public void remove(UUID id) {
        values.remove(id);
    }

    @Override
    public List<Booking> findByRoom(int number) {
        List<Booking> matches = new ArrayList<>();
        for (Booking booking : values.values()) {
            if (booking.roomNumber() == number) {
                matches.add(booking);
            }
        }
        return List.copyOf(matches);
    }
}
