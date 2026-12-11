package hotelhub.pricing;

import hotelhub.room.Room;
import java.math.BigDecimal;

public abstract class PriceDecorator implements PriceCalculator {
    private final PriceCalculator wrapped;

    protected PriceDecorator(PriceCalculator wrapped) {
        this.wrapped = wrapped;
    }

    @Override
    public final BigDecimal subtotal(Room room, long nights) {
        return wrapped.subtotal(room, nights).add(extraCharge(nights));
    }

    protected abstract BigDecimal extraCharge(long nights);
}
