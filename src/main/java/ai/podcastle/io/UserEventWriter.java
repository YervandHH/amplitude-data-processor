package ai.podcastle.io;

import ai.podcastle.model.UserEvent;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public class UserEventWriter {

    private final ObjectMapper mapper;

    public UserEventWriter(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    public void writeEvents(Path outputDir, Map<String, List<UserEvent>> userEvents) {
        try {
            Files.createDirectories(outputDir);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        for (Map.Entry<String, List<UserEvent>> entry : userEvents.entrySet()) {
            Path userFile = outputDir.resolve(entry.getKey() + ".json");
            try {
                mapper.writerWithDefaultPrettyPrinter().writeValue(userFile.toFile(), entry.getValue());
            } catch (IOException e) {
                throw new RuntimeException("Unable to write the user events - " + userEvents + " ", e);
            }
        }

    }
}
