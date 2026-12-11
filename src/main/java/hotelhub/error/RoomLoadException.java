package hotelhub.error;

public class RoomLoadException extends RuntimeException {
    public RoomLoadException(String message) {
        super(message);
    }

    public RoomLoadException(String message, Throwable cause) {
        super(message, cause);
    }
}
