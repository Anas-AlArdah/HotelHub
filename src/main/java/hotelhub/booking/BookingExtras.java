package hotelhub.booking;

import java.util.Optional;

public record BookingExtras(boolean extraBed, boolean airportPickup, boolean lateCheckout,
        Optional<String> specialRequests) {
    public BookingExtras {
        specialRequests = specialRequests.map(String::strip).filter(text -> !text.isEmpty());
    }
}
