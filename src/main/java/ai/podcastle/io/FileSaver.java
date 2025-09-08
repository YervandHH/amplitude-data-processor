package ai.podcastle.io;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileSaver {

    public void save(InputStream input, Path outputFile) {
        try {
            Files.createDirectories(outputFile.getParent());
            try (InputStream in = input) {
                Files.copy(in, outputFile, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new RuntimeException("Unable to save the file", e);
        }
    }
}
