package hotelhub.pricing;

import hotelhub.guest.Membership;
import hotelhub.shared.DateRange;
import java.math.BigDecimal;

public final class RamadanPricingPolicy implements PricingPolicy {
    private static final BigDecimal OFFER = new BigDecimal("0.85");

    @Override
    public BigDecimal adjust(BigDecimal subtotal, DateRange stay, Membership membership) {
        return subtotal.multiply(OFFER);
    }
}
