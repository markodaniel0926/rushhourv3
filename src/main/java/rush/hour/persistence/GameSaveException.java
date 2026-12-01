package rush.hour.persistence;

public class GameSaveException extends RuntimeException {

    public GameSaveException(String message) {
        super(message);
    }

    public GameSaveException(String message, Throwable cause) {
        super(message, cause);
    }
}