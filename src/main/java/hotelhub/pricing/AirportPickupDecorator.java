package hotelhub.pricing;

import java.math.BigDecimal;

public final class AirportPickupDecorator extends PriceDecorator {
    private static final BigDecimal CHARGE = new BigDecimal("20");

    public AirportPickupDecorator(PriceCalculator wrapped) {
        super(wrapped);
    }

    @Override
    protected BigDecimal extraCharge(long nights) {
        return CHARGE;
    }
}
