package ai.podcastle.io;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileSaver {

    private static final int BUFFER_SIZE = 8192;

    public void save(InputStream input, Path outputFile) {
        try {
            Files.createDirectories(outputFile.getParent());
            try (FileOutputStream fos = new FileOutputStream(outputFile.toFile())) {
                stream(input, fos);
            }
        } catch (IOException e) {
            throw new RuntimeException("Unable to save the file - ", e);
        }
    }

    private void stream(InputStream input, FileOutputStream output) throws IOException {
        byte[] buffer = new byte[BUFFER_SIZE];
        int bytesRead;
        while ((bytesRead = input.read(buffer)) != -1) {
            output.write(buffer, 0, bytesRead);
        }
    }
}
