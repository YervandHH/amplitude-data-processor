package ai.podcastle.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;

@Getter
@AllArgsConstructor
public class UserEvent {
    @JsonProperty("event_type")
    private String eventType;

    @JsonProperty("user_mail")
    private String userEmail;

    @JsonProperty("user_id")
    private String userId;

    @JsonProperty("event_properties")
    private Map<String, String> eventProperties;
}
