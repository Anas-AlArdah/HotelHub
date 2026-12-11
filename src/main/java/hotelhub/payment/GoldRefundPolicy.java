package hotelhub.payment;

import java.math.BigDecimal;

public final class GoldRefundPolicy implements RefundPolicy {
    @Override
    public BigDecimal fraction(long daysBeforeCheckIn) {
        return BigDecimal.ONE;
    }
}
