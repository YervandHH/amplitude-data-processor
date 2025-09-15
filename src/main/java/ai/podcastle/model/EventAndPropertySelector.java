package ai.podcastle.model;

import java.util.*;
import java.util.stream.Collectors;

public class EventAndPropertySelector {
    private static final Map<String, Set<String>> ALLOWED_FIELDS = new HashMap<>();
    private static final Set<String> EXCLUDED_EVENTS = new HashSet<>();

    static {
        EXCLUDED_EVENTS.add("LogRocket");
        EXCLUDED_EVENTS.add("[Amplitude] Page Viewed");
    }

    static {
        //Editor
        ALLOWED_FIELDS.put("editor_action_done", Set.of("editor_type", "action", "item_type", "editor_item"));
        ALLOWED_FIELDS.put("soundboard_action_done", Set.of("editor_type", "action"));
        ALLOWED_FIELDS.put("editor_done", Set.of("editor_type", "aspect_ratio", "duration", "format", "include_summary", "output"));
        ALLOWED_FIELDS.put("ai_effect_apply", Set.of("value", "item_type", "touchpoint"));
        //Studio
        ALLOWED_FIELDS.put("device_select", Set.of("camera", "microphone", "participant_type", "type"));
        ALLOWED_FIELDS.put("recording_session_open", Set.of("camera_permission", "microphone_permission", "type"));
        ALLOWED_FIELDS.put("recording_session_action", Set.of("action", "participant_type", "type"));
        ALLOWED_FIELDS.put("recording_session_end", Set.of("participant_type", "touchpoint", "type"));
        //Cancellation
        ALLOWED_FIELDS.put("subscription_cancel", Set.of("plan_type", "plan_name", "reason"));
        ALLOWED_FIELDS.put("trial_cancel", Set.of("plan_type", "plan_name", "reason"));
    }

    public static boolean isEventExcluded(String eventType) {
        return EXCLUDED_EVENTS.contains(eventType);
    }

    public static Map<String, String> filterEventProperties(String eventType, Map<String, String> allProps) {
        Set<String> allowed = new LinkedHashSet<>(ALLOWED_FIELDS.getOrDefault(eventType, Set.of()));

        return allProps.entrySet().stream()
                .filter(e -> allowed.contains(e.getKey()))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
    }
}
