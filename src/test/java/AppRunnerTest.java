import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;
import rush.hour.Game;
import rush.hour.Main;
import rush.hour.command.DefaultCommand;
import rush.hour.command.ExitCommand;
import rush.hour.command.InputHandler;
import rush.hour.event.GameEventPublisher;

class AppRunnerTest {

    @Test
    void testGameStartWithExitCommand() {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        ByteArrayOutputStream outBuffer = new ByteArrayOutputStream();
        AtomicBoolean running = new AtomicBoolean(true);

        try {
            System.setIn(new ByteArrayInputStream("unknown\nexit\n".getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(outBuffer, true, StandardCharsets.UTF_8));

            GameEventPublisher publisher = new GameEventPublisher();
            InputHandler handler = new InputHandler(List.of(
                    new ExitCommand(() -> running.set(false)),
                    new DefaultCommand(publisher)));

            Game game = new Game(handler, publisher, running::get, () -> { });
            assertDoesNotThrow(game::start);
            assertFalse(running.get());
            assertTrue(outBuffer.toString(StandardCharsets.UTF_8).contains("Rush Hour"));
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
    }

    @Test
    void testMainExitsCleanlyOnInput() {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        ByteArrayOutputStream outBuffer = new ByteArrayOutputStream();

        try {
            System.setIn(new ByteArrayInputStream("exit\n".getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(outBuffer, true, StandardCharsets.UTF_8));

            assertDoesNotThrow(() -> Main.main(new String[0]));
            assertTrue(outBuffer.toString(StandardCharsets.UTF_8).contains("Rush Hour"));
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
    }
}