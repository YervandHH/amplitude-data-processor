package ai.podcastle.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class UserEvent {
    @JsonProperty("event_type")
    private String eventType;

    @JsonProperty("event_id")
    private int eventId;

    @JsonProperty("session_id")
    private String sessionId;

    @JsonProperty("event_time")
    private String eventTime;

    @JsonProperty("user_mail")
    private String userEmail;

    @JsonProperty("user_id")
    private String userId;

    public UserEvent(String eventType, int eventId, String sessionId, String eventTime, String userEmail, String userId) {
        this.eventType = eventType;
        this.eventId = eventId;
        this.sessionId = sessionId;
        this.eventTime = eventTime;
        this.userEmail = userEmail;
        this.userId = userId;
    }

    public UserEvent(String eventType, String userEmail, String userId) {
        this.eventType = eventType;
        this.userId = userId;
        this.userEmail = userEmail;
    }
}
