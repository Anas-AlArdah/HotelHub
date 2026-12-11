package hotelhub.room;

public final class SingleRoomCreator extends RoomCreator {
    @Override
    protected Room newRoom(int number, RoomStatus status) {
        return new SingleRoom(number, status);
    }
}
