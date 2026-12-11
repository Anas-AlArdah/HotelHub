package hotelhub.shared;

import hotelhub.error.InvalidBookingException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;

public record DateRange(LocalDate checkIn, LocalDate checkOut) {
    public DateRange {
        if (checkIn == null || checkOut == null || !checkOut.isAfter(checkIn)) {
            throw new InvalidBookingException("Check-out must be after check-in.");
        }
    }

    public long nights() {
        return ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    public boolean overlaps(DateRange other) {
        return checkIn.isBefore(other.checkOut) && other.checkIn.isBefore(checkOut);
    }

    public long nightsIn(YearMonth month) {
        LocalDate first = month.atDay(1);
        LocalDate last = month.atEndOfMonth();
        LocalDate start = checkIn.isAfter(first) ? checkIn : first;
        if (checkOut.isAfter(last)) {
            return Math.max(0, ChronoUnit.DAYS.between(start, last) + 1);
        }
        return Math.max(0, ChronoUnit.DAYS.between(start, checkOut));
    }
}
