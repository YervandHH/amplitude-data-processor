package ai.podcastle.io;

import ai.podcastle.model.UserEvent;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPInputStream;

public class GzFileReader {

    private final ObjectMapper mapper;

    public GzFileReader(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    public Map<String, List<UserEvent>> readEvents(List<Path> gzFiles) {
        Map<String, List<UserEvent>> userEvents = new HashMap<>();

        for (Path file : gzFiles) {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(new GZIPInputStream(Files.newInputStream(file))))) {

                String line;
                while ((line = reader.readLine()) != null) {
                    JsonNode original = mapper.readTree(line);
                    String userId = original.path("user_id").asText(null);
                    if (userId == null || userId.isEmpty()) continue;

                    UserEvent event = new UserEvent(
                            original.path("event_type").asText(),
                            original.path("event_id").asInt(-1),
                            original.path("session_id").asText(),
                            original.path("event_time").asText(),
                            original.path("user_properties").path("User Email").asText(),
                            userId
                    );

                    userEvents.computeIfAbsent(userId, S -> new ArrayList<>()).add(event);
                }

            } catch (IOException e) {
                throw new RuntimeException("Unable to read the file - ", e);
            }
        }
        return userEvents;
    }

    public List<UserEvent> readCancelUserProperties(List<Path> gzFiles) throws IOException {
        List<UserEvent> results = new ArrayList<>();

        for (Path file : gzFiles) {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(new GZIPInputStream(Files.newInputStream(file))))) {

                String line;
                while ((line = reader.readLine()) != null) {
                    JsonNode original = mapper.readTree(line);
                    String eventType = original.path("event_type").asText();
                    if (!"trial_cancel".equalsIgnoreCase(eventType) &&
                            !"subscription_cancel".equalsIgnoreCase(eventType)) {
                        continue;
                    }

                    String userId = original.path("user_id").asText();
                    String userEmail = original.path("user_properties").path("User Email").asText();

                    if (userId == null || userId.isEmpty()) continue;

                    results.add(new UserEvent(eventType, userEmail, userId));
                }
            }
        }
        return results;
    }
}
