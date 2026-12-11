package hotelhub.booking;

import hotelhub.error.InvalidBookingException;
import hotelhub.guest.Guest;
import hotelhub.shared.DateRange;
import hotelhub.shared.Money;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public final class BookingBuilder {
    final UUID id;
    final Guest guest;
    final int roomNumber;
    final Money total;
    private final LocalDate checkIn;
    private final LocalDate checkOut;
    private boolean extraBed;
    private boolean airportPickup;
    private boolean lateCheckout;
    private Optional<String> specialRequests = Optional.empty();

    public BookingBuilder(UUID id, Guest guest, int roomNumber, LocalDate checkIn, LocalDate checkOut, Money total) {
        this.id = id;
        this.guest = guest;
        this.roomNumber = roomNumber;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.total = total;
    }

    public BookingBuilder extraBed(boolean enabled) {
        extraBed = enabled;
        return this;
    }

    public BookingBuilder airportPickup(boolean enabled) {
        airportPickup = enabled;
        return this;
    }

    public BookingBuilder lateCheckout(boolean enabled) {
        lateCheckout = enabled;
        return this;
    }

    public BookingBuilder specialRequests(Optional<String> text) {
        if (text == null) {
            throw new InvalidBookingException("Supply special requests or leave them empty.");
        }
        specialRequests = text;
        return this;
    }

    public Booking build() {
        if (id == null || guest == null || roomNumber <= 0 || total == null || !total.isPositive()) {
            throw new InvalidBookingException("A booking needs an ID, guest, room and positive total.");
        }
        return new Booking(this, new DateRange(checkIn, checkOut),
                new BookingExtras(extraBed, airportPickup, lateCheckout, specialRequests));
    }
}
