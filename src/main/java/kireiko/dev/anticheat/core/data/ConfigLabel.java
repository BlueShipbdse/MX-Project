package kireiko.dev.anticheat.core.data;

import java.util.Map;

public record ConfigLabel(String name, Map<String, Object> parameters) {
}
