package kireiko.dev.anticheat.checks.aim.heuristic;

import java.util.Map;
import kireiko.dev.anticheat.core.data.ConfigLabel;
import kireiko.dev.anticheat.core.events.RotationEvent;

public interface HeuristicComponent {
    void process(final RotationEvent event);
    ConfigLabel config();
    void applyConfig(Map<String, Object> fileSection);
}
