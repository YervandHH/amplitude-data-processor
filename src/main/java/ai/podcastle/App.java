package ai.podcastle;

import ai.podcastle.service.AmplitudeExportService;
import ai.podcastle.service.AmplitudeExtractorService;

import static ai.podcastle.io.DirectoryManager.createDirectories;
import static ai.podcastle.io.DirectoryManager.deleteDirectories;

public class App {

    public static void main(String[] args) {
        createDirectories();
        AmplitudeExportService exportService = new AmplitudeExportService();
        AmplitudeExtractorService extractorService = new AmplitudeExtractorService();
        exportService.exportData("20250902T01", "20250902T10");

        extractorService.extractCancelUserEvents();
        extractorService.extractCancelUserProperties();
        extractorService.extractCancelUserProperties();
        deleteDirectories();
    }
}
