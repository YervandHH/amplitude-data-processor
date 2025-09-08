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

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(usersFolder, "*.json")) {
            for (Path file : stream) {

                Map<String, Object> userWrapper = mapper.readValue(file.toFile(), new TypeReference<Map<String, Object>>() {
                });

                @SuppressWarnings("unchecked")
                List<Map<String, Object>> events = (List<Map<String, Object>>) userWrapper.get("events");

                boolean hasCancel = events.stream()
                        .anyMatch(e -> {
                            String eventType = (String) e.get("event_type");
                            return "subscription_cancel".equalsIgnoreCase(eventType) ||
                                    "trial_cancel".equalsIgnoreCase(eventType);
                        });

                if (!hasCancel) {
                    Files.delete(file);
                }
            }
        }
    }
}
