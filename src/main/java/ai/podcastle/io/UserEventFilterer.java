package ai.podcastle.io;

import ai.podcastle.model.UserEvent;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class UserEventFilterer {
    private final ObjectMapper mapper;

    public UserEventFilterer(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    public void filterUsers(Path usersFolder) throws IOException {

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(usersFolder, "*.json")) {
            for (Path file : stream) {
                List<UserEvent> events = mapper.readValue(file.toFile(), new TypeReference<List<UserEvent>>() {
                });
                boolean hasCancel = events.stream()
                        .anyMatch(e ->
                                "subscription_cancel".equalsIgnoreCase(e.getEventType()) || "trial_cancel".equalsIgnoreCase(e.getEventType()));

                if (!hasCancel) {
                    Path target = usersFolder.resolve(file.getFileName());
                    Files.delete(target);
                }
            }
        }
    }
}
