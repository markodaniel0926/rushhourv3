package rush.hour;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import rush.hour.command.InputHandler;
import rush.hour.event.GameEvent;
import rush.hour.event.GameEventPublisher;
import rush.hour.event.GameEventType;

public class Game {

    private final InputHandler inputHandler;
    private final GameEventPublisher eventPublisher;
    private final BooleanSupplier runningSupplier;
    private final Runnable boardPrinter;

    public Game(
            InputHandler inputHandler,
            GameEventPublisher eventPublisher,
            BooleanSupplier runningSupplier,
            Runnable boardPrinter) {
        this.inputHandler = Objects.requireNonNull(
                inputHandler, "inputHandler must not be null");
        this.eventPublisher = Objects.requireNonNull(
                eventPublisher, "eventPublisher must not be null");
        this.runningSupplier = Objects.requireNonNull(
                runningSupplier, "runningSupplier must not be null");
        this.boardPrinter = boardPrinter;
    }

    public void start() {
        System.out.println(
                "Rush Hour - Parancsok: move <A-Z> <up|down|left|right> [lepesszam]"
                        + " | save <fajl> | load <fajl> | exit");
        if (boardPrinter != null) {
            boardPrinter.run();
        }
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(System.in, StandardCharsets.UTF_8));
        try {
            while (runningSupplier.getAsBoolean()) {
                System.out.print("> ");
                String line = reader.readLine();
                if (line == null) {
                    break;
                }
                inputHandler.handleInput(line);
                if (boardPrinter != null && runningSupplier.getAsBoolean()) {
                    boardPrinter.run();
                }
            }
        } catch (IOException e) {
            eventPublisher.publish(new GameEvent(
                    GameEventType.ERROR,
                    "Nem sikerult beolvasni a bemenetet: " + e.getMessage()));
        }
    }
}