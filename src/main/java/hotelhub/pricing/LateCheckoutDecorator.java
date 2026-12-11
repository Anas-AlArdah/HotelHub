package hotelhub.pricing;

import java.math.BigDecimal;

public final class LateCheckoutDecorator extends PriceDecorator {
    private static final BigDecimal CHARGE = new BigDecimal("25");

    public LateCheckoutDecorator(PriceCalculator wrapped) {
        super(wrapped);
    }

    @Override
    protected BigDecimal extraCharge(long nights) {
        return CHARGE;
    }
}
