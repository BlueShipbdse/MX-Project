package kireiko.dev.anticheat.api.service.checks;

import kireiko.dev.anticheat.checks.CheckType;
import kireiko.dev.anticheat.checks.MetricType;
import kireiko.dev.anticheat.core.player.PlayerProfile;
import kireiko.dev.anticheat.utils.MessageUtils;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

public class FileServiceImpl implements ChecksService {
    @Override
    public void addCheck(@NotNull PlayerProfile profile, @NotNull CheckType check, @NotNull MetricType metric, float value) {
        profile.getLogs().add("[" + MessageUtils.getDate() + "] "
                         + profile.getPlayer().getName()
                         + " >> " + check + " / " + metric.getShortName() + ") [+" + value + "]");
    }

    @Override
    public void modifyVL(@NonNull PlayerProfile profile, @NotNull CheckType reason, @NotNull VLBehavior behavior, float value) {
        this.addCheck(profile, reason, behavior.toMetric(), value);
    }
}
