package ai.podcastle.model;

import java.util.*;
import java.util.stream.Collectors;

public class EventPropertySelector {
    private static final Map<String, Set<String>> ALLOWED_FIELDS = new HashMap<>();

    private static final Set<String> GLOBAL_FIELDS = Set.of("session_id", "event_time");

    static {
        ALLOWED_FIELDS.put("editor_action_done", Set.of(
                "editor_type", "project_id", "action", "item_type", "editor_item"
        ));
        ALLOWED_FIELDS.put("soundboard_action_done", Set.of(
                "editor_type", "project_id", "action"
        ));
        ALLOWED_FIELDS.put("editor_done", Set.of(
                "editor_type", "aspect_ratio", "duration", "format",
                "include_summary", "output", "project_id"
        ));
        ALLOWED_FIELDS.put("ai_effects_apply", Set.of(
                "value", "item_type", "touchpoint", "project_id"
        ));
    }

    public static Map<String, String> filter(String eventType, Map<String, String> allProps) {
        Set<String> allowed = new LinkedHashSet<>();
        allowed.addAll(GLOBAL_FIELDS);
        allowed.addAll(ALLOWED_FIELDS.getOrDefault(eventType, Set.of()));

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

