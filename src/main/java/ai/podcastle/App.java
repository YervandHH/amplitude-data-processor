package ai.podcastle;

import ai.podcastle.service.AmplitudeExportService;
import ai.podcastle.service.AmplitudeExtractorService;

import java.util.Map;

import static ai.podcastle.DateRangeUtil.*;
import static ai.podcastle.io.DirectoryManager.createDirectories;
import static ai.podcastle.io.DirectoryManager.deleteDirectories;

public class App {

    public static void main(String[] args) {
        createDirectories();
        AmplitudeExportService exportService = new AmplitudeExportService();
        AmplitudeExtractorService extractorService = new AmplitudeExtractorService();
        Map<String, String> startAndEndDates = getStartAndEndDates(1);
        exportService.exportData(getStartDate(startAndEndDates), getEndDate(startAndEndDates));

        extractorService.extractCancelUserEvents();
        extractorService.extractCancelUserProperties();
        deleteDirectories();
    }
}
