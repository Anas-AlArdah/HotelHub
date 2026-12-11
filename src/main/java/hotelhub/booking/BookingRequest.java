package hotelhub.booking;

import java.time.LocalDate;
import java.util.UUID;

public record BookingRequest(UUID id, UUID guestId, int roomNumber, LocalDate checkIn,
        LocalDate checkOut, BookingExtras extras) {
}
