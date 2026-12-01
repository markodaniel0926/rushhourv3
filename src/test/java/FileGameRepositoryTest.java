import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import rush.hour.persistence.FileGameRepository;
import rush.hour.persistence.GameSaveException;

class FileGameRepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    void testSaveAndLoadSuccess() {
        FileGameRepository repository = new FileGameRepository();
        Path file = tempDir.resolve("save.txt");
        String content = "X 2 0 H 2\nA 0 0 V 3";

        repository.save(content, file);
        String loaded = repository.load(file);

        assertEquals(content, loaded);
    }

    @Test
    void testLoadNonExistentFileThrowsException() {
        FileGameRepository repository = new FileGameRepository();
        Path missing = tempDir.resolve("missing.txt");

        assertThrows(GameSaveException.class, () -> repository.load(missing));
    }

    @Test
    void testSaveToInvalidDirectoryThrowsException() {
        FileGameRepository repository = new FileGameRepository();

        assertThrows(GameSaveException.class, () -> repository.save("data", tempDir));
    }
}