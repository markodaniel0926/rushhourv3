package rush.hour.persistence;

import java.nio.file.Path;

public interface GameRepository {

    void save(String stateData, Path filePath);

    String load(Path filePath);
}