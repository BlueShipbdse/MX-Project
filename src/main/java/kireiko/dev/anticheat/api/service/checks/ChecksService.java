package kireiko.dev.anticheat.api.service.checks;

import kireiko.dev.anticheat.checks.CheckType;
import kireiko.dev.anticheat.checks.MetricType;
import kireiko.dev.anticheat.core.player.PlayerProfile;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import static kireiko.dev.anticheat.checks.MetricType.VL_ADD;
import static kireiko.dev.anticheat.checks.MetricType.VL_SUBTRACT;

public interface ChecksService {
    void addCheck(@NotNull PlayerProfile profile, @NotNull CheckType check, @NotNull MetricType metric, float value);
    void modifyVL(@NotNull PlayerProfile profile, @NotNull CheckType reason, @NotNull VLBehavior behavior, float value);


    @RequiredArgsConstructor
    enum VLBehavior {
        ADD(VL_ADD),
        SUBTRACT(VL_SUBTRACT),
        ;
        private final @NotNull MetricType metric;

        public @NotNull MetricType toMetric() {
            return metric;
        }
    }
}
