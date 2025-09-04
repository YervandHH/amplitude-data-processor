package ai.podcastle.service;

import ai.podcastle.api.AmplitudeAPIClient;
import ai.podcastle.io.FileSaver;
import ai.podcastle.io.ZipExtractor;
import io.restassured.response.Response;

import java.nio.file.Path;
import java.nio.file.Paths;

import static ai.podcastle.configuration.Configuration.getApiKey;

public class AmplitudeExportService {
    private final AmplitudeAPIClient apiClient;
    private final FileSaver fileSaver;
    private final ZipExtractor zipExtractor;

    private static final Path EXPORT_ZIP_PATH = Paths.get("src/main/export/amplitude-export.zip");
    private static final Path UNZIP_DIR_PATH = Paths.get("src/main/export/unzipped");
    private static final String apiKey = getApiKey();

    public AmplitudeExportService() {
        this.apiClient = new AmplitudeAPIClient(apiKey);
        this.fileSaver = new FileSaver();
        this.zipExtractor = new ZipExtractor();
    }

    public void exportData(String startDate, String endDate) {
        Response response = apiClient.fetchExport(startDate, endDate);
        fileSaver.save(response.asInputStream(), EXPORT_ZIP_PATH);
        zipExtractor.unzip(EXPORT_ZIP_PATH, UNZIP_DIR_PATH);
    }
}
