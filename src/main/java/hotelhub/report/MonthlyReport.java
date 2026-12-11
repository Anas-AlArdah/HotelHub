package hotelhub.report;

import hotelhub.shared.Money;
import java.math.BigDecimal;
import java.time.YearMonth;

public record MonthlyReport(YearMonth month, long bookedRoomNights, long capacityRoomNights,
        BigDecimal occupancyRate, Money revenue) {
}
