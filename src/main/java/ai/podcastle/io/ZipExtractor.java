package ai.podcastle.io;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Enumeration;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class ZipExtractor {

    public void unzip(Path zipFile, Path targetDir) {
        try (ZipFile zf = new ZipFile(zipFile.toFile())) {
            Files.createDirectories(targetDir);
            Enumeration<? extends ZipEntry> entries = zf.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                Path outPath = targetDir.resolve(entry.getName()).normalize();
                if (entry.isDirectory()) {
                    Files.createDirectories(outPath);
                    continue;
                }
                Files.createDirectories(outPath.getParent());
                try (InputStream in = zf.getInputStream(entry)) {
                    Files.copy(in, outPath, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                }
            }
        } catch (IOException e) {
            throw new ZipExtractionException("Failed to extract zip", e);
        }
    }

    public static class ZipExtractionException extends RuntimeException {
        public ZipExtractionException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
