package ai.podcastle.io;

import ai.podcastle.model.UserEvent;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

public class UserEventWriter {

    private final ObjectMapper mapper;

    public UserEventWriter(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    public void writeEventsPerUser(Path outputDir, Map<String, List<UserEvent>> userEvents) {
        try {
            Files.createDirectories(outputDir);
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

            Path userFile = outputDir.resolve(entry.getKey() + ".json");
            try {
                mapper.writerWithDefaultPrettyPrinter().writeValue(userFile.toFile(), userJson);
            } catch (IOException e) {
                throw new RuntimeException("Unable to write the user events - " + entry.getKey(), e);
            }
        }
    }

    public void writeCancelUsers(Path outputDir, List<UserEvent> events) throws IOException {
        Set<Map<String, String>> trialCancel = new HashSet<>();
        Set<Map<String, String>> subscriptionCancel = new HashSet<>();

        for (UserEvent event : events) {
            Map<String, String> userData = new HashMap<>();
            userData.put("userId", event.getUserId());
            userData.put("email", event.getUserEmail());

            if ("trial_cancel".equalsIgnoreCase(event.getEventType())) {
                trialCancel.add(userData);
            } else if ("subscription_cancel".equalsIgnoreCase(event.getEventType())) {
                subscriptionCancel.add(userData);
            }
        }
        Files.createDirectories(outputDir);

        mapper.writerWithDefaultPrettyPrinter()
                .writeValue(outputDir.resolve("trial_cancel_users.json").toFile(), trialCancel);

        mapper.writerWithDefaultPrettyPrinter()
                .writeValue(outputDir.resolve("subscription_cancel_users.json").toFile(), subscriptionCancel);
    }
}
