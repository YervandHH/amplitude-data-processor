package ai.podcastle.service;

import ai.podcastle.api.AmplitudeAPIClient;
import ai.podcastle.io.FileSaver;
import ai.podcastle.io.ZipExtractor;
import io.restassured.response.Response;

import static ai.podcastle.configuration.Configuration.getApiKey;
import static ai.podcastle.configuration.PathConstants.EXPORT_ZIP_PATH;
import static ai.podcastle.configuration.PathConstants.UNZIPPED_DIRECTORY;

public class AmplitudeExportService {
    private static final String apiKey = getApiKey();
    private final AmplitudeAPIClient apiClient;
    private final FileSaver fileSaver;
    private final ZipExtractor zipExtractor;

    public AmplitudeExportService() {
        this.apiClient = new AmplitudeAPIClient(apiKey);
        this.fileSaver = new FileSaver();
        this.zipExtractor = new ZipExtractor();
    }

    public void exportData(String startDate, String endDate) {
        Response response = apiClient.fetchExport(startDate, endDate);
        fileSaver.save(response.asInputStream(), EXPORT_ZIP_PATH);
        zipExtractor.unzip(EXPORT_ZIP_PATH, UNZIPPED_DIRECTORY);
    }
}
