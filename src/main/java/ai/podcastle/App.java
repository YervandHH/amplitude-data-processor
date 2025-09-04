package ai.podcastle;

import ai.podcastle.service.AmplitudeExportService;
import ai.podcastle.service.AmplitudeExtractorService;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

public class App {

    public static void main(String[] args) {
        Path unzippedDirectory = Paths.get("src/main/export/unzipped");
        Path usersDirectory = Paths.get("src/main/export/users");

        AmplitudeExportService exportService = new AmplitudeExportService();
        AmplitudeExtractorService extractorService = new AmplitudeExtractorService();

        exportService.exportData("20250902T00", "20250903T12");

        try {
            extractorService.extract(unzippedDirectory, usersDirectory);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
