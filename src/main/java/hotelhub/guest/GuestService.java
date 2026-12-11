package hotelhub.guest;

import hotelhub.error.RecordNotFoundException;
import hotelhub.repository.GuestRepository;
import hotelhub.shared.Email;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public final class GuestService {
    private final GuestRepository guests;

    public GuestService(GuestRepository guests) {
        this.guests = guests;
    }

    public Guest register(String name, String email, Optional<String> phone, Membership membership) {
        Guest guest = new Guest(UUID.randomUUID(), name, new Email(email), phone, membership);
        guests.save(guest);
        return guest;
    }

    public Guest find(UUID id) {
        return guests.find(id).orElseThrow(() -> new RecordNotFoundException("Guest " + id + " was not found."));
    }

    public List<Guest> list() {
        return guests.list();
    }
}
