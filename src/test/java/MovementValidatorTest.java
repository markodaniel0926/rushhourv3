import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import rush.hour.model.Board;
import rush.hour.model.Orientation;
import rush.hour.model.Vehicle;
import rush.hour.service.GameManager;
import rush.hour.service.MovementValidator;

/**
 * Egysegtesztek a mozgasszabalyokhoz, palyabetolteshez es mentokorhoz.
 */
class MovementValidatorTest {

    @Test
    void validHorizontalMoveSucceeds() {
        Board board = new Board();
        Vehicle car = new Vehicle("X", 2, 0, 2, Orientation.HORIZONTAL);
        board.addVehicle(car);

        MovementValidator validator = new MovementValidator();
        assertTrue(validator.isValidMove(board, car, 2));
    }

    @Test
    void outOfBoundsMoveFails() {
        Board board = new Board();
        Vehicle car = new Vehicle("X", 2, 4, 2, Orientation.HORIZONTAL);
        board.addVehicle(car);

        MovementValidator validator = new MovementValidator();
        assertFalse(validator.isValidMove(board, car, 1));
    }

    @Test
    void collisionWithAnotherVehicleFails() {
        Board board = new Board();
        Vehicle car = new Vehicle("X", 2, 0, 2, Orientation.HORIZONTAL);
        Vehicle blocker = new Vehicle("A", 2, 3, 2, Orientation.VERTICAL);
        board.addVehicle(car);
        board.addVehicle(blocker);

        MovementValidator validator = new MovementValidator();
        assertFalse(validator.isValidMove(board, car, 2));
    }

    @Test
    void zeroStepMoveFails() {
        Board board = new Board();
        Vehicle car = new Vehicle("X", 2, 1, 2, Orientation.HORIZONTAL);
        board.addVehicle(car);

        MovementValidator validator = new MovementValidator();
        assertFalse(validator.isValidMove(board, car, 0));
    }

    @Test
    void boardSolvedWhenTargetReachesExit() {
        Board board = new Board();
        Vehicle car = new Vehicle("X", 2, 4, 2, Orientation.HORIZONTAL);
        board.addVehicle(car);

        assertTrue(board.isSolved());
        assertNotNull(board.render());
    }

    @Test
    void loadMapFromResourceWorks() {
        GameManager manager = new GameManager();
        manager.loadInitialBoardFromResource("/map.txt");

        assertNotNull(manager.getBoard());
        assertNotNull(manager.getBoard().findVehicleById("X"));
    }

    @Test
    void saveAndLoadPreservesTwoPlayerTurn(@TempDir final Path tempDir) {
        GameManager manager = new GameManager();
        manager.loadInitialBoardFromResource("/map.txt");
        manager.setTwoPlayerMode(true);

        Vehicle target = manager.getBoard().findVehicleById("X");
        manager.applyMove(target, 1);
        manager.setCurrentPlayer(2);

        Path saveFile = tempDir.resolve("test_save.txt");
        manager.saveGame(saveFile.toString());

        GameManager loadedManager = new GameManager();
        loadedManager.setTwoPlayerMode(true);
        loadedManager.loadGame(saveFile.toString());

        assertTrue(loadedManager.isTwoPlayerMode());
        assertEquals(2, loadedManager.getCurrentPlayer());
        assertEquals(2, loadedManager.getBoard().findVehicleById("X").getCol());
    }
}