import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import rush.hour.model.Vehicle;
import rush.hour.service.GameManager;

class GameManagerTest {

    @TempDir
    Path tempDir;

    @Test
    void testTwoPlayerModeConfigurationAndTurnSwitching() {
        GameManager manager = new GameManager();
        manager.loadInitialBoardFromResource("/map.txt");

        manager.configurePlayers(true, "Anna", "Bela");
        assertTrue(manager.isTwoPlayerMode());
        assertEquals("Anna", manager.getPlayer1Name());
        assertEquals("Bela", manager.getPlayer2Name());
        assertEquals("Anna", manager.getCurrentPlayerName());
        assertEquals("save_2p_anna_bela.txt", manager.buildSaveFileName());

        Vehicle movable = manager.getBoard().getVehicles().get(0);
        boolean moved = manager.applyMove(movable, 1) || manager.applyMove(movable, -1);
        if (moved) {
            assertEquals(2, manager.getCurrentPlayer());
            assertEquals("Bela", manager.getCurrentPlayerName());
        }

        manager.setTwoPlayerMode(false);
        assertFalse(manager.isTwoPlayerMode());
        assertEquals(1, manager.getCurrentPlayer());

        manager.configurePlayers(false, "  ", null);
        assertEquals("Jatekos1", manager.getPlayer1Name());
        assertEquals("", manager.getPlayer2Name());
        assertEquals("save_1p_jatekos1.txt", manager.buildSaveFileName());
    }

    @Test
    void testSaveAndLoadGameFilesAndModeMismatch() {
        GameManager manager = new GameManager();
        manager.loadInitialBoardFromResource("/map.txt");
        manager.configurePlayers(true, "P1", "P2");

        Path savePath = tempDir.resolve("nested").resolve("state.txt");
        String saved = manager.saveGame(savePath.toString());
        assertEquals(savePath.toString(), saved);

        GameManager singlePlayerLoader = new GameManager();
        assertThrows(IllegalStateException.class,
                () -> singlePlayerLoader.loadGame(savePath.toString()));

        GameManager twoPlayerLoader = new GameManager();
        twoPlayerLoader.setTwoPlayerMode(true);
        twoPlayerLoader.loadGame(savePath.toString());
        assertEquals("P1", twoPlayerLoader.getPlayer1Name());
        assertEquals("P2", twoPlayerLoader.getPlayer2Name());

        Path singleSavePath = tempDir.resolve("single.txt");
        singlePlayerLoader.setTwoPlayerMode(false);
        singlePlayerLoader.saveGame(singleSavePath.toString());
        assertThrows(IllegalStateException.class,
                () -> twoPlayerLoader.loadGame(singleSavePath.toString()));
    }

    @Test
    void testInvalidInputsAndEdgeCases() {
        GameManager manager = new GameManager();
        assertThrows(IllegalArgumentException.class,
                () -> manager.loadInitialBoardFromResource("/nem_letezo_map.txt"));
        assertThrows(IllegalArgumentException.class,
                () -> manager.loadGame(tempDir.resolve("missing.txt").toString()));
        assertThrows(IllegalArgumentException.class,
                () -> manager.deserializeState("   "));
        assertThrows(IllegalArgumentException.class,
                () -> manager.deserializeState("V;X;HORIZONTAL;2"));
        assertFalse(manager.applyMove(null, 1));
    }
}