package rush.hour.persistence;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

public class FileGameRepository implements GameRepository {

    @Override
    public void save(String stateData, Path filePath) {
        Objects.requireNonNull(stateData, "stateData must not be null");
        Objects.requireNonNull(filePath, "filePath must not be null");
        try {
            Path parent = filePath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(filePath, stateData, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new GameSaveException("Nem sikerult menteni a jatekot: " + filePath, e);
        }
    }

    @Override
    public String load(Path filePath) {
        Objects.requireNonNull(filePath, "filePath must not be null");
        try {
            return Files.readString(filePath, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new GameSaveException("Nem sikerult betolteni a jatekot: " + filePath, e);
        }
    }
}