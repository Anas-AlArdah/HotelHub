package hotelhub.room;

public final class SuiteRoomCreator extends RoomCreator {
    @Override
    protected Room newRoom(int number, RoomStatus status) {
        return new SuiteRoom(number, status);
    }
}
