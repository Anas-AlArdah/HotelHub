package hotelhub.repository.memory;

import hotelhub.repository.GuestRepository;
import hotelhub.guest.Guest;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.LinkedHashMap;
import java.util.Map;

public final class InMemoryGuestRepository implements GuestRepository {
    private final Map<UUID, Guest> values = new LinkedHashMap<>();

    @Override
    public Optional<Guest> find(UUID id) {
        return Optional.ofNullable(values.get(id));
    }

    @Override
    public List<Guest> list() {
        return List.copyOf(values.values());
    }

    @Override
    public void save(Guest value) {
        values.put(value.id(), value);
    }
}
