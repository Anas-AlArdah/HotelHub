package hotelhub.pricing;

import java.math.BigDecimal;

public final class ExtraBedDecorator extends PriceDecorator {
    private static final BigDecimal CHARGE = new BigDecimal("15");

    public ExtraBedDecorator(PriceCalculator wrapped) {
        super(wrapped);
    }

    @Override
    protected BigDecimal extraCharge(long nights) {
        return CHARGE.multiply(BigDecimal.valueOf(nights));
    }
}
