package rush.hour.command;

import rush.hour.event.GameEvent;
import rush.hour.event.GameEventPublisher;
import rush.hour.event.GameEventType;

public class DefaultCommand implements Command {

    private final GameEventPublisher eventPublisher;

    public DefaultCommand(GameEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    @Override
    public boolean canProcess(String input) {
        return true;
    }

    @Override
    public void process(String input) {
        if (eventPublisher != null) {
            eventPublisher.publish(new GameEvent(
                    GameEventType.ERROR,
                    "Ismeretlen parancs: " + input));
        }
    }
}