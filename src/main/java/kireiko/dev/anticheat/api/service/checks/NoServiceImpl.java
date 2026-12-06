package kireiko.dev.anticheat.api.service.checks;

import kireiko.dev.anticheat.checks.CheckType;
import kireiko.dev.anticheat.checks.MetricType;
import kireiko.dev.anticheat.core.player.PlayerProfile;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

public class NoServiceImpl implements ChecksService {
    @Override
    public void addCheck(@NonNull PlayerProfile profile, @NotNull CheckType check, @NotNull MetricType metric, float value) {}

    @Override
    public void modifyVL(@NonNull PlayerProfile profile, @NotNull CheckType reason, @NotNull VLBehavior behavior, float value) {}
}
