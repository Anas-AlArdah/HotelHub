package hotelhub.room;

import java.math.BigDecimal;
import java.util.Objects;

public abstract class Room {
    private final int number;
    private final RoomStatus status;

    protected Room(int number, RoomStatus status) {
        if (number <= 0) {
            throw new IllegalArgumentException("Room number must be positive.");
        }
        this.number = number;
        this.status = Objects.requireNonNull(status);
    }

    public int number() {
        return number;
    }

    public RoomStatus status() {
        return status;
    }

    public abstract String type();

    public abstract BigDecimal mandatorySubtotal(long nights);

    public abstract Room withStatus(RoomStatus status);
}
