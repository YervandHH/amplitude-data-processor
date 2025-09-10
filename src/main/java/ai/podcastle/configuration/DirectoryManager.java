package ai.podcastle.configuration;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;

import static ai.podcastle.configuration.PathConstants.*;

public final class DirectoryManager {

    public static void createDirectories() {
        create(DATA_OUTPUT_DIRECTORY);
        create(UNZIPPED_DIRECTORY);
        create(USERS_DIRECTORY);
        create(SUBSCRIPTION_CANCEL_USERS_DIRECTORY);
        create(TRIAL_CANCEL_USERS_DIRECTORY);
    }

    public static void deleteDirectories() {
        delete(UNZIPPED_DIRECTORY);
        delete(EXPORT_ZIP_PATH);
    }

    private static void create(Path path) {
        try {
            Files.createDirectories(path);
        } catch (IOException e) {
            throw new RuntimeException("Failed to create directory - " + path, e);
        }
    }

    private static void delete(Path path) {
        try (Stream<Path> walk = Files.walk(path)) {
            walk.sorted(Comparator.reverseOrder())
                    .forEach(p -> {
                        try {
                            Files.delete(p);
                        } catch (IOException e) {
                            throw new RuntimeException("Failed to delete - " + p, e);
                        }
                    });
        } catch (IOException e) {
            throw new RuntimeException("Failed to walk file tree - " + path, e);
        }
    }
}
