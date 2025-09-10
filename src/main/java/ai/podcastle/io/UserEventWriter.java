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

import static ai.podcastle.configuration.PathConstants.*;

public class UserEventWriter {

    private final ObjectMapper mapper;

    public UserEventWriter(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    public void writeEventsPerUser(Path outputDirectory, Map<String, List<UserEvent>> userEvents) {
        for (Map.Entry<String, List<UserEvent>> entry : userEvents.entrySet()) {
            List<UserEvent> events = entry.getValue();
            if (events.isEmpty()) continue;

            UserEvent firstEvent = events.get(0);

            Map<String, Object> userJson = new LinkedHashMap<>();
            userJson.put("user_mail", firstEvent.getUserEmail());
            userJson.put("user_id", firstEvent.getUserId());

            List<Map<String, Object>> eventsList = events.stream()
                    .map(event -> {
                        Map<String, Object> eventMap = new LinkedHashMap<>();
                        eventMap.put("event_type", event.getEventType());

                        if (!event.getEventProperties().isEmpty()) {
                            eventMap.put("event_properties",
                                    Collections.singletonList(event.getEventProperties()));
                        }

                        return eventMap;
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

    public void extractUserIdsAndEmails() {
        try {
            extractUserIdsAndEmails(SUBSCRIPTION_CANCEL_USERS_DIRECTORY, SUBSCRIPTION_CANCEL_USERS_FILE);
            extractUserIdsAndEmails(TRIAL_CANCEL_USERS_DIRECTORY, TRIAL_CANCEL_USERS_FILE);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void extractUserIdsAndEmails(Path outputDirectory, Path outputFile) throws IOException {
        List<Map<String, String>> results = new ArrayList<>();

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(outputDirectory, "*.json")) {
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
