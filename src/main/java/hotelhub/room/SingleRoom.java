package hotelhub.room;

import java.math.BigDecimal;

public final class SingleRoom extends Room {
    private static final BigDecimal NIGHTLY_RATE = new BigDecimal("50");

    public SingleRoom(int number, RoomStatus status) {
        super(number, status);
    }

    @Override
    public String type() {
        return "SINGLE";
    }

    @Override
    public BigDecimal mandatorySubtotal(long nights) {
        return NIGHTLY_RATE.multiply(BigDecimal.valueOf(nights));
    }

    @Override
    public Room withStatus(RoomStatus status) {
        return new SingleRoom(number(), status);
    }
}
