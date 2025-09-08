package ai.podcastle;

import ai.podcastle.service.AmplitudeExportService;
import ai.podcastle.service.AmplitudeExtractorService;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

public class App {

    public static void main(String[] args) {
        Path unzippedDirectory = Paths.get("dataOutput/unzipped");
        Path outputDirectory = Paths.get("dataOutput/users");
        Path subscriptionCancelUsersFiles = Paths.get("dataOutput/users/subscriptionCancelUserEvents");
        Path trialCancelUsersFiles = Paths.get("dataOutput/users/trialCancelUserEvents");
        Path subscriptionCancelUsersFile = Paths.get("dataOutput/users/subscriptionCancelUserEvents/subscription_cancel_users.json");
        Path trialCancelUsersFile = Paths.get("dataOutput/users/trialCancelUserEvents/trial_cancel_users.json");

        AmplitudeExportService exportService = new AmplitudeExportService();
        AmplitudeExtractorService extractorService = new AmplitudeExtractorService();

        exportService.exportData("20250902T01", "20250902T10");

        try {
            extractorService.extractCancelUserEvents(unzippedDirectory, outputDirectory);
            extractorService.extractCancelUserProperties(subscriptionCancelUsersFiles, subscriptionCancelUsersFile);
            extractorService.extractCancelUserProperties(trialCancelUsersFiles, trialCancelUsersFile);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
