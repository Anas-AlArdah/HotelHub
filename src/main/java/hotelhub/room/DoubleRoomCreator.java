package hotelhub.room;

public final class DoubleRoomCreator extends RoomCreator {
    @Override
    protected Room newRoom(int number, RoomStatus status) {
        return new DoubleRoom(number, status);
    }
}
