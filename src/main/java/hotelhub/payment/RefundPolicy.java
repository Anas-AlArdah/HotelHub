package hotelhub.payment;

import java.math.BigDecimal;

public interface RefundPolicy {
    BigDecimal fraction(long daysBeforeCheckIn);
}
