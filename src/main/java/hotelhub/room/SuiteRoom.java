package hotelhub.room;

import java.math.BigDecimal;

public final class SuiteRoom extends Room {
    private static final BigDecimal NIGHTLY_RATE = new BigDecimal("150");
    private static final BigDecimal BUTLER_PER_NIGHT = new BigDecimal("30");
    private static final BigDecimal WELCOME_BASKET = new BigDecimal("25");

    public SuiteRoom(int number, RoomStatus status) {
        super(number, status);
    }

    @Override
    public String type() {
        return "SUITE";
    }

    @Override
    public BigDecimal mandatorySubtotal(long nights) {
        return NIGHTLY_RATE.add(BUTLER_PER_NIGHT).multiply(BigDecimal.valueOf(nights)).add(WELCOME_BASKET);
    }

    @Override
    public Room withStatus(RoomStatus status) {
        return new SuiteRoom(number(), status);
    }
}
