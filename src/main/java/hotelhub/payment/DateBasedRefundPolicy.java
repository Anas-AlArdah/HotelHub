package hotelhub.payment;

import java.math.BigDecimal;

public final class DateBasedRefundPolicy implements RefundPolicy {
    @Override
    public BigDecimal fraction(long daysBeforeCheckIn) {
        if (daysBeforeCheckIn >= 7) {
            return BigDecimal.ONE;
        }
        if (daysBeforeCheckIn >= 2) {
            return new BigDecimal("0.50");
        }
        return BigDecimal.ZERO;
    }
}
