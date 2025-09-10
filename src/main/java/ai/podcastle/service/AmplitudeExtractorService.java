package ai.podcastle.service;

import ai.podcastle.io.GzFileReader;
import ai.podcastle.io.UserEventFilterer;
import ai.podcastle.io.UserEventWriter;
import ai.podcastle.model.UserEvent;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static ai.podcastle.configuration.PathConstants.UNZIPPED_DIRECTORY;
import static ai.podcastle.configuration.PathConstants.USERS_DIRECTORY;

public class AmplitudeExtractorService {
    private final GzFileReader reader;
    private final UserEventWriter writer;
    private final UserEventFilterer filterer;

    public AmplitudeExtractorService() {
        ObjectMapper mapper = new ObjectMapper();
        this.reader = new GzFileReader(mapper);
        this.writer = new UserEventWriter(mapper);
        this.filterer = new UserEventFilterer(mapper);
    }

    public void extractCancelUserEvents() {
        List<Path> gzFiles;
        try (Stream<Path> paths = Files.walk(UNZIPPED_DIRECTORY)) {
            gzFiles = paths.filter(p -> p.toString().endsWith(".json.gz"))
                    .collect(Collectors.toList());

            Map<String, List<UserEvent>> userEvents = reader.readEvents(gzFiles);

            writer.writeEventsPerUser(USERS_DIRECTORY, userEvents);
            filterer.filterUserEvents(USERS_DIRECTORY);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void extractCancelUserProperties() {
        writer.extractUserIdsAndEmails();
    }
}
