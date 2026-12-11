package hotelhub.room;

import java.math.BigDecimal;

public final class DoubleRoom extends Room {
    private static final BigDecimal NIGHTLY_RATE = new BigDecimal("80");
    private static final BigDecimal BREAKFAST_FOR_TWO = new BigDecimal("10");

    public DoubleRoom(int number, RoomStatus status) {
        super(number, status);
    }

    @Override
    public String type() {
        return "DOUBLE";
    }

    @Override
    public BigDecimal mandatorySubtotal(long nights) {
        return NIGHTLY_RATE.add(BREAKFAST_FOR_TWO).multiply(BigDecimal.valueOf(nights));
    }

    @Override
    public Room withStatus(RoomStatus status) {
        return new DoubleRoom(number(), status);
    }
}
