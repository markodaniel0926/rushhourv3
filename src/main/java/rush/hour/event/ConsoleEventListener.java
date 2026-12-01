package rush.hour.event;

public class ConsoleEventListener implements GameEventListener {

    @Override
    public void onEvent(GameEvent event) {
        System.out.println("[" + event.getType() + "] " + event.getMessage());
    }
}