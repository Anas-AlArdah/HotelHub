package hotelhub.pricing;

import hotelhub.room.Room;
import java.math.BigDecimal;

public interface PriceCalculator {
    BigDecimal subtotal(Room room, long nights);
}
