package rush.hour.command;

import java.nio.file.Path;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import rush.hour.event.GameEvent;
import rush.hour.event.GameEventPublisher;
import rush.hour.event.GameEventType;
import rush.hour.persistence.GameRepository;
import rush.hour.persistence.GameSaveException;
import rush.hour.service.GameManager;

public class LoadCommand implements Command {

    private static final Pattern LOAD_PATTERN =
            Pattern.compile("^load (\\S+)$", Pattern.CASE_INSENSITIVE);

    private final GameManager gameManager;
    private final GameRepository gameRepository;
    private final GameEventPublisher eventPublisher;

    public LoadCommand(
            GameManager gameManager,
            GameRepository gameRepository,
            GameEventPublisher eventPublisher) {
        this.gameManager = Objects.requireNonNull(
                gameManager, "gameManager must not be null");
        this.gameRepository = Objects.requireNonNull(
                gameRepository, "gameRepository must not be null");
        this.eventPublisher = Objects.requireNonNull(
                eventPublisher, "eventPublisher must not be null");
    }

    @Override
    public boolean canProcess(String input) {
        return input != null && LOAD_PATTERN.matcher(input).matches();
    }

    @Override
    public void process(String input) {
        Matcher matcher = LOAD_PATTERN.matcher(input);
        if (!matcher.matches()) {
            return;
        }
        Path sourceFile = Path.of(matcher.group(1));
        try {
            String rawContent = gameRepository.load(sourceFile);
            gameManager.deserializeState(rawContent);
            eventPublisher.publish(new GameEvent(
                    GameEventType.GAME_LOADED,
                    "Jatek betoltve: " + sourceFile));
        } catch (GameSaveException | IllegalArgumentException | IllegalStateException e) {
            eventPublisher.publish(new GameEvent(
                    GameEventType.ERROR,
                    e.getMessage()));
        }
    }
}