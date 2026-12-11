package hotelhub.pricing;

import hotelhub.guest.Membership;
import hotelhub.shared.DateRange;
import java.math.BigDecimal;

public interface PricingPolicy {
    BigDecimal adjust(BigDecimal subtotal, DateRange stay, Membership membership);
}
