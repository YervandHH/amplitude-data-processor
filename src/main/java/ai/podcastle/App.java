package ai.podcastle;

import ai.podcastle.service.AmplitudeExportService;
import ai.podcastle.service.AmplitudeExtractorService;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

public class App {

    public static void main(String[] args) {
        Path unzippedDirectory = Paths.get("dataOutput/unzipped");
        Path usersDirectory = Paths.get("dataOutput/users");
        Path userPropertiesDirectory = Paths.get("dataOutput/userProperties");

        AmplitudeExportService exportService = new AmplitudeExportService();
        AmplitudeExtractorService extractorService = new AmplitudeExtractorService();

        exportService.exportData("20250902T01", "20250903T00");

        try {
            extractorService.extractCancelUserProperties(unzippedDirectory, userPropertiesDirectory);
            extractorService.extractCancelUserEvents(unzippedDirectory, usersDirectory);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
