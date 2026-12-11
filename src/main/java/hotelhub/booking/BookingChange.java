package hotelhub.booking;

import hotelhub.room.Room;
import java.util.Optional;

public record BookingChange(Optional<Booking> before, Booking after, Optional<Room> roomBefore,
        Optional<Room> roomAfter) {
}
