package hotelhub.room;

public abstract class RoomCreator {
    protected RoomCreator() {
    }

    public final Room create(int number, RoomStatus status) {
        return newRoom(number, status);
    }

    protected abstract Room newRoom(int number, RoomStatus status);
}
