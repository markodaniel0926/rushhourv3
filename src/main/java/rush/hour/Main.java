package rush.hour;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import rush.hour.command.Command;
import rush.hour.command.DefaultCommand;
import rush.hour.command.ExitCommand;
import rush.hour.command.InputHandler;
import rush.hour.command.LoadCommand;
import rush.hour.command.MoveCommand;
import rush.hour.command.SaveCommand;
import rush.hour.event.ConsoleEventListener;
import rush.hour.event.GameEvent;
import rush.hour.event.GameEventPublisher;
import rush.hour.event.GameEventType;
import rush.hour.persistence.FileGameRepository;
import rush.hour.persistence.GameRepository;
import rush.hour.service.GameManager;

public class Main {

    public static void main(String[] args) {
        GameEventPublisher publisher = new GameEventPublisher();
        publisher.subscribe(new ConsoleEventListener());

        GameManager gameManager = new GameManager();
        gameManager.loadInitialBoardFromResource("/map.txt");

        GameRepository repository = new FileGameRepository();
        AtomicBoolean running = new AtomicBoolean(true);

        List<Command> commands = List.of(
                new ExitCommand(() -> running.set(false)),
                new SaveCommand(gameManager, repository, publisher),
                new LoadCommand(gameManager, repository, publisher),
                new MoveCommand(gameManager, publisher, () -> running.set(false)),
                new DefaultCommand(publisher)
        );

        InputHandler inputHandler = new InputHandler(commands);
        publisher.publish(new GameEvent(
                GameEventType.MAP_LOADED,
                "Palya betoltve (/map.txt)."));

        Game game = new Game(
                inputHandler,
                publisher,
                running::get,
                () -> System.out.println(gameManager.getBoard().render()));
        game.start();
    }
}