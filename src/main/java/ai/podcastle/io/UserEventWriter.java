package ai.podcastle.io;

import ai.podcastle.model.UserEvent;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

public class UserEventWriter {

    private final ObjectMapper mapper;

    public UserEventWriter(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    public void writeEventsPerUser(Path outputDirectory, Map<String, List<UserEvent>> userEvents) {
        try {
            Files.createDirectories(outputDirectory);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        for (Map.Entry<String, List<UserEvent>> entry : userEvents.entrySet()) {
            List<UserEvent> events = entry.getValue();
            if (events.isEmpty()) continue;

            UserEvent firstEvent = events.get(0);

            Map<String, Object> userJson = new LinkedHashMap<>();
            userJson.put("user_mail", firstEvent.getUserEmail());
            userJson.put("user_id", firstEvent.getUserId());

            List<Map<String, Object>> eventsList = events.stream()
                    .map(event -> {
                        Map<String, Object> m = new LinkedHashMap<>();
                        m.put("event_type", event.getEventType());
                        m.put("event_id", event.getEventId());
                        m.put("session_id", event.getSessionId());
                        m.put("event_time", event.getEventTime());
                        return m;
                    })
                    .collect(Collectors.toList());

            userJson.put("events", eventsList);

            Path userFile = outputDirectory.resolve(entry.getKey() + ".json");
            try {
                mapper.writerWithDefaultPrettyPrinter().writeValue(userFile.toFile(), userJson);
            } catch (IOException e) {
                throw new RuntimeException("Unable to write the user events - " + entry.getKey(), e);
            }
        }
    }

    public void extractUserIdAndEmails(Path inputDirectory, Path outputFile) throws IOException {
        List<Map<String, String>> results = new ArrayList<>();

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(inputDirectory, "*.json")) {
            for (Path file : stream) {
                JsonNode rootNode = mapper.readTree(file.toFile());

                String userId = rootNode.path("user_id").asText("");
                String userEmail = rootNode.path("user_mail").asText("");
                if (!userId.isEmpty() || !userEmail.isEmpty()) {
                    Map<String, String> userData = new HashMap<>();
                    userData.put("user_id", userId);
                    userData.put("user_mail", userEmail);
                    results.add(userData);
                }
            }
        }

        mapper.writerWithDefaultPrettyPrinter()
                .writeValue(outputFile.toFile(), results);
    }
}
