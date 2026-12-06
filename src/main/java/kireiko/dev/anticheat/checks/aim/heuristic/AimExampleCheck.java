package kireiko.dev.anticheat.checks.aim.heuristic;

import java.util.Map;
import java.util.TreeMap;
import kireiko.dev.anticheat.checks.aim.AimHeuristicCheck;
import kireiko.dev.anticheat.core.data.ConfigLabel;
import kireiko.dev.anticheat.core.events.RotationEvent;
import kireiko.dev.anticheat.core.player.PlayerProfile;
import kireiko.dev.millennium.vectors.Vec2f;

public final class AimExampleCheck implements HeuristicComponent {
    private final AimHeuristicCheck check;
    private Vec2f oldDelta = new Vec2f(0, 0), oldAbsDelta = new Vec2f(0, 0);
    private final int buffer = 0;
    private Map<String, Object> localCfg = new TreeMap<>();
    public AimExampleCheck(final AimHeuristicCheck check) {
        this.check = check;
    }

    @Override
    public ConfigLabel config() {
        localCfg.put("vl", 5);
        return new ConfigLabel("example_check", localCfg);
    }
    @Override
    public void applyConfig(Map<String, Object> params) {
        localCfg = params;
    }

    @Override
    public void process(final RotationEvent event) {
        //if (check.getProfile().ignoreCinematic()) return;
        final PlayerProfile profile = check.getProfile();
        final Vec2f delta = event.getDelta(), absDelta = event.getAbsDelta();
        { // check logic

        }
        oldDelta = delta;
        oldAbsDelta = absDelta;
    }

    private float getNumCfg(String key) {
        return ((Number) localCfg.get(key)).floatValue();
    }
}