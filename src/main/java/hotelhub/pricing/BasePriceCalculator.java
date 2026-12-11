package hotelhub.pricing;

import hotelhub.room.Room;
import java.math.BigDecimal;

public final class BasePriceCalculator implements PriceCalculator {
    @Override
    public BigDecimal subtotal(Room room, long nights) {
        return room.mandatorySubtotal(nights);
    }
}
