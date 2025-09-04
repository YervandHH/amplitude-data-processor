package ai.podcastle.io;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Enumeration;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class ZipExtractor {

    private static final int BUFFER_SIZE = 8192;

    public void unzip(Path zipFile, Path targetDir) {
        try {
            Files.createDirectories(targetDir);
        } catch (IOException e) {
            throw new ZipExtractionException("Failed to create target directory: " + targetDir, e);
        }

        try (ZipFile zip = new ZipFile(zipFile.toFile())) {
            Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                Path entryPath = targetDir.resolve(entry.getName());

                if (entry.isDirectory()) {
                    Files.createDirectories(entryPath);
                } else {
                    Files.createDirectories(entryPath.getParent());
                    try (InputStream is = zip.getInputStream(entry);
                         FileOutputStream fos = new FileOutputStream(entryPath.toFile())) {
                        stream(is, fos);
                    }
                }
            }
        } catch (IOException e) {
            throw new ZipExtractionException("Unable to unzip the file " + zipFile + " ", e);
        }
    }

    private void stream(InputStream input, FileOutputStream output) throws IOException {
        byte[] buffer = new byte[BUFFER_SIZE];
        int bytesRead;
        while ((bytesRead = input.read(buffer)) != -1) {
            output.write(buffer, 0, bytesRead);
        }
    }

    public static class ZipExtractionException extends RuntimeException {
        public ZipExtractionException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
