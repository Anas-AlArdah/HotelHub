package hotelhub.pricing;

import hotelhub.guest.Membership;
import hotelhub.shared.DateRange;
import java.math.BigDecimal;
import java.time.Month;
import java.util.Map;

public final class StandardPricingPolicy implements PricingPolicy {
    private static final BigDecimal SUMMER = new BigDecimal("1.20");
    private static final BigDecimal LONG_STAY = new BigDecimal("0.90");
    private static final Map<Membership, BigDecimal> membershipFactors = Map.of(
            Membership.REGULAR, BigDecimal.ONE,
            Membership.SILVER, new BigDecimal("0.95"),
            Membership.GOLD, new BigDecimal("0.90"));

    @Override
    public BigDecimal adjust(BigDecimal subtotal, DateRange stay, Membership membership) {
        Month month = stay.checkIn().getMonth();
        BigDecimal adjusted = subtotal;
        if (month == Month.JULY || month == Month.AUGUST) {
            adjusted = adjusted.multiply(SUMMER);
        }
        if (stay.nights() >= 7) {
            adjusted = adjusted.multiply(LONG_STAY);
        }
        return adjusted.multiply(membershipFactors.get(membership));
    }
}
