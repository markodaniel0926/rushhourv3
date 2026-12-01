package rush.hour.command;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import rush.hour.event.GameEvent;
import rush.hour.event.GameEventPublisher;
import rush.hour.event.GameEventType;
import rush.hour.model.Orientation;
import rush.hour.model.Vehicle;
import rush.hour.service.GameManager;

public class MoveCommand implements Command {

    private static final Pattern MOVE_PATTERN = Pattern.compile(
            "^move\\s+([A-Za-z])\\s+(up|down|left|right)(?:\\s+(\\d+))?$",
            Pattern.CASE_INSENSITIVE);

    private final GameManager gameManager;
    private final GameEventPublisher eventPublisher;
    private final Runnable onWinAction;

    public MoveCommand(
            GameManager gameManager,
            GameEventPublisher eventPublisher,
            Runnable onWinAction) {
        this.gameManager = Objects.requireNonNull(
                gameManager, "gameManager must not be null");
        this.eventPublisher = Objects.requireNonNull(
                eventPublisher, "eventPublisher must not be null");
        this.onWinAction = onWinAction;
    }

    @Override
    public boolean canProcess(String input) {
        return input != null && MOVE_PATTERN.matcher(input).matches();
    }

    @Override
    public void process(String input) {
        Matcher matcher = MOVE_PATTERN.matcher(input);
        if (!matcher.matches()) {
            return;
        }
        String vehicleId = matcher.group(1).toUpperCase(Locale.ROOT);
        String direction = matcher.group(2).toLowerCase(Locale.ROOT);
        int steps = matcher.group(3) != null ? Integer.parseInt(matcher.group(3)) : 1;

        Vehicle vehicle = gameManager.getBoard().findVehicleById(vehicleId);
        if (vehicle == null) {
            eventPublisher.publish(new GameEvent(
                    GameEventType.ERROR,
                    "Nem letezo jarmu: " + vehicleId));
            return;
        }

        int delta = toDelta(vehicle.getOrientation(), direction, steps);
        if (delta == 0) {
            eventPublisher.publish(new GameEvent(
                    GameEventType.ERROR,
                    "Ervenytelen irany (" + direction + ") a "
                            + vehicle.getOrientation() + " jarmuhoz: " + vehicleId));
            return;
        }

        boolean moved = gameManager.applyMove(vehicle, delta);
        if (!moved) {
            eventPublisher.publish(new GameEvent(
                    GameEventType.ERROR,
                    "Ervenytelen lepes: " + vehicleId + " " + direction + " (" + steps + ")"));
            return;
        }

        eventPublisher.publish(new GameEvent(
                GameEventType.MOVE_MADE,
                "Lepes: " + vehicleId + " " + direction + " (" + steps + ")"));

        if (gameManager.getBoard().isSolved()) {
            eventPublisher.publish(new GameEvent(
                    GameEventType.GAME_OVER,
                    "Gratulalunk! Az X jarmu kijutott "
                            + gameManager.getMoveCount() + " lepesbol!"));
            if (onWinAction != null) {
                onWinAction.run();
            }
        }
    }

    private int toDelta(Orientation orientation, String direction, int steps) {
        if (orientation == Orientation.HORIZONTAL) {
            if ("right".equals(direction)) {
                return steps;
            }
            if ("left".equals(direction)) {
                return -steps;
            }
            return 0;
        }
        if ("down".equals(direction)) {
            return steps;
        }
        if ("up".equals(direction)) {
            return -steps;
        }
        return 0;
    }
}