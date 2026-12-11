package hotelhub.event;

import hotelhub.guest.Guest;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public record BookingEvent(BookingEventType type, UUID bookingId, Guest guest, int roomNumber,
        Optional<String> from, Optional<String> to, Instant at) {
}
