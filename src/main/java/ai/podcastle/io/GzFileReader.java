package ai.podcastle.io;

import ai.podcastle.model.UserEvent;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.zip.GZIPInputStream;

import static ai.podcastle.model.EventAndPropertySelector.filterEventProperties;
import static ai.podcastle.model.EventAndPropertySelector.isEventExcluded;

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

                    String userEmail = original.path("user_properties").path("User Email").asText();

                    Map<String, String> props = new LinkedHashMap<>();
                    Iterator<Map.Entry<String, JsonNode>> fields = original.fields();
                    while (fields.hasNext()) {
                        Map.Entry<String, JsonNode> field = fields.next();
                        String key = field.getKey();
                        if ("user_id".equals(key) || "event_type".equals(key) ||
                                "user_properties".equals(key) || "event_properties".equals(key)) {
                            continue;
                        }
                        if (!field.getValue().isNull() && !field.getValue().asText().isEmpty()) {
                            props.put(key, field.getValue().asText());
                        }
                    }

                    JsonNode nestedProps = original.path("event_properties");
                    if (!nestedProps.isMissingNode() && nestedProps.isObject()) {
                        Iterator<Map.Entry<String, JsonNode>> nestedFields = nestedProps.fields();
                        while (nestedFields.hasNext()) {
                            Map.Entry<String, JsonNode> field = nestedFields.next();
                            if (!field.getValue().isNull() && !field.getValue().asText().isEmpty()) {
                                props.put(field.getKey(), field.getValue().asText());
                            }
                        }
                    }

                    String eventType = original.path("event_type").asText();
                    if (isEventExcluded(eventType)) {
                        continue;
                    }
                    Map<String, String> filteredProps = filterEventProperties(eventType, props);

                    UserEvent event = new UserEvent(eventType, userId, userEmail, filteredProps);

                    userEvents.computeIfAbsent(userId, s -> new ArrayList<>()).add(event);
                }

            } catch (IOException e) {
                throw new RuntimeException("Unable to read the file - " + file, e);
            }
        }

        return userEvents;
    }
}