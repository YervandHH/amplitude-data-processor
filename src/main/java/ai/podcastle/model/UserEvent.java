package ai.podcastle.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor
public class UserEvent {
    @Getter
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

    @JsonProperty("log_rocket_session_url")
    private String logRocketSessionUrl;

    public UserEvent(String eventType, int eventId, String sessionId, String eventTime, String userEmail, String logRocketSessionUrl) {
        this.eventType = eventType;
        this.eventId = eventId;
        this.sessionId = sessionId;
        this.eventTime = eventTime;
        this.userEmail = userEmail;
        this.logRocketSessionUrl = logRocketSessionUrl;
    }
}
