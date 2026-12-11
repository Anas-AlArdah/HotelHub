package hotelhub.report;

import hotelhub.booking.Booking;
import hotelhub.payment.RefundReceipt;
import hotelhub.repository.BookingRepository;
import hotelhub.repository.RoomRepository;
import hotelhub.shared.Money;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.Currency;
import java.util.Optional;

public final class ReportService {
    private final BookingRepository bookings;
    private final RoomRepository rooms;
    private final Currency currency;

    public ReportService(BookingRepository bookings, RoomRepository rooms, Currency currency) {
        this.bookings = bookings;
        this.rooms = rooms;
        this.currency = currency;
    }

    public MonthlyReport monthly(YearMonth month) {
        long capacity = (long) rooms.list().size() * month.lengthOfMonth();
        long nights = 0;
        Money revenue = Money.of(BigDecimal.ZERO, currency);
        for (Booking booking : bookings.list()) {
            if (booking.state().countsInReports()) {
                nights += booking.stay().nightsIn(month);
                if (YearMonth.from(booking.stay().checkIn()).equals(month)) {
                    revenue = revenue.plus(booking.total());
                }
            }
            Optional<RefundReceipt> refund = booking.refund();
            if (refund.isPresent() && YearMonth.from(refund.get().date()).equals(month)) {
                revenue = revenue.minus(refund.get().amount());
            }
        }
        BigDecimal rate = capacity == 0 ? BigDecimal.ZERO
                : BigDecimal.valueOf(nights).divide(BigDecimal.valueOf(capacity), 12, RoundingMode.HALF_UP);
        return new MonthlyReport(month, nights, capacity, rate, revenue);
    }
}
