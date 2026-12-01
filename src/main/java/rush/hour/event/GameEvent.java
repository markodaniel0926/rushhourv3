package rush.hour.event;

import java.time.Instant;
import java.util.Objects;

public class GameEvent {

    private final GameEventType type;
    private final String message;
    private final Instant timestamp;

    public GameEvent(GameEventType type, String message) {
        this.type = Objects.requireNonNull(type, "type must not be null");
        this.message = Objects.requireNonNull(message, "message must not be null");
        this.timestamp = Instant.now();
    }

    public GameEventType getType() {
        return type;
    }

    public String getMessage() {
        return message;
    }

    public Instant getTimestamp() {
        return timestamp;
    }
}