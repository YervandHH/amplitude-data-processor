package ai.podcastle;

import ai.podcastle.service.AmplitudeExportService;
import ai.podcastle.service.AmplitudeExtractorService;

import java.io.IOException;

import static ai.podcastle.configuration.DirectoryManager.createDirectories;
import static ai.podcastle.configuration.DirectoryManager.deleteDirectories;
import static ai.podcastle.configuration.PathConstants.*;

public class App {

    public static void main(String[] args) {
        createDirectories();
        AmplitudeExportService exportService = new AmplitudeExportService();
        AmplitudeExtractorService extractorService = new AmplitudeExtractorService();
        exportService.exportData("20250902T01", "20250902T10");

        try {
            extractorService.extractCancelUserEvents(UNZIPPED_DIRECTORY, USERS_DIRECTORY);
            extractorService.extractCancelUserProperties(SUBSCRIPTION_CANCEL_USERS_DIRECTORY, SUBSCRIPTION_CANCEL_USERS_FILE);
            extractorService.extractCancelUserProperties(TRIAL_CANCEL_USERS_DIRECTORY, TRIAL_CANCEL_USERS_FILE);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        deleteDirectories();
    }
}
