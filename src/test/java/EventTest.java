import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import rush.hour.event.ConsoleEventListener;
import rush.hour.event.GameEvent;
import rush.hour.event.GameEventListener;
import rush.hour.event.GameEventPublisher;
import rush.hour.event.GameEventType;

class EventTest {

    @Test
    void testGameEventCreationAndValidation() {
        GameEvent event = new GameEvent(GameEventType.MAP_LOADED, "Teszt uzenet");
        assertEquals(GameEventType.MAP_LOADED, event.getType());
        assertEquals("Teszt uzenet", event.getMessage());
        assertNotNull(event.getTimestamp());

        assertThrows(NullPointerException.class, () -> new GameEvent(null, "msg"));
        assertThrows(NullPointerException.class, () -> new GameEvent(GameEventType.MAP_LOADED, null));
    }

    @Test
    void testPublisherSubscribeUnsubscribeAndPublish() {
        GameEventPublisher publisher = new GameEventPublisher();
        List<GameEvent> received = new ArrayList<>();
        GameEventListener listener = received::add;

        publisher.subscribe(listener);
        GameEvent first = new GameEvent(GameEventType.GAME_SAVED, "Mentve");
        publisher.publish(first);
        assertEquals(1, received.size());
        assertEquals(first, received.get(0));

        publisher.unsubscribe(listener);
        publisher.publish(new GameEvent(GameEventType.ERROR, "Hiba"));
        assertEquals(1, received.size());

        assertThrows(NullPointerException.class, () -> publisher.subscribe(null));
        assertThrows(NullPointerException.class, () -> publisher.publish(null));
    }

    @Test
    void testConsoleEventListenerPrintsMessages() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8));
        try {
            ConsoleEventListener listener = new ConsoleEventListener();
            listener.onEvent(new GameEvent(GameEventType.MOVE_MADE, "Lepes megtortent"));
            listener.onEvent(new GameEvent(GameEventType.ERROR, "Hiba szoveg"));
            assertNotNull(listener);
        } finally {
            System.setOut(originalOut);
        }

        String printed = out.toString(StandardCharsets.UTF_8);
        assertTrue(printed.contains("Lepes megtortent"));
        assertTrue(printed.contains("Hiba szoveg"));
    }
}