package ai.podcastle.io;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public class UserEventFilterer {
    private final ObjectMapper mapper;

    public UserEventFilterer(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    public void filterUserEvents(Path usersFolder) throws IOException {
        Path subscriptionCancelFolder = usersFolder.resolve("dataOutput/users/subscriptionCancelUsers");
        Path trialCancelFolder = usersFolder.resolve("dataOutput/users/trialCancelUsers");
        Files.createDirectories(subscriptionCancelFolder);
        Files.createDirectories(trialCancelFolder);

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(usersFolder, "*.json")) {
            for (Path file : stream) {

                Map<String, Object> userWrapper = mapper.readValue(file.toFile(), new TypeReference<Map<String, Object>>() {
                });

                @SuppressWarnings("unchecked")
                List<Map<String, Object>> events = (List<Map<String, Object>>) userWrapper.get("events");

                boolean isSubscriptionCancel = events.stream()
                        .anyMatch(e -> {
                            String eventType = (String) e.get("event_type");
                            return "subscription_cancel".equalsIgnoreCase(eventType);
                        });

                boolean isTrialCancel = events.stream()
                        .anyMatch(e -> {
                            String eventType = (String) e.get("event_type");
                            return "trial_cancel".equalsIgnoreCase(eventType);
                        });

                if (isSubscriptionCancel) {
                    Path target = subscriptionCancelFolder.resolve(file.getFileName());
                    Files.move(file, target);
                } else if (isTrialCancel) {
                    Path target = trialCancelFolder.resolve(file.getFileName());
                    Files.move(file, target);
                } else {
                    Files.delete(file);
                }
            }
        }
    }
}
