package hotelhub.repository;

import hotelhub.guest.Guest;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GuestRepository {
    Optional<Guest> find(UUID id);

    List<Guest> list();

    void save(Guest value);
}
