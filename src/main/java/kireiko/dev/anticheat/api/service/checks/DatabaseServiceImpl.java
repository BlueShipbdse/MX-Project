package kireiko.dev.anticheat.api.service.checks;

import java.sql.SQLException;
import java.util.function.Supplier;
import kireiko.dev.anticheat.MX;
import kireiko.dev.anticheat.api.repository.CheckRepository;
import kireiko.dev.anticheat.checks.CheckType;
import kireiko.dev.anticheat.checks.MetricType;
import kireiko.dev.anticheat.core.player.PlayerProfile;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

@RequiredArgsConstructor
public class DatabaseServiceImpl implements ChecksService {
    private final @NotNull Supplier<CheckRepository> repositorySupplier;

    @Override
    public void addCheck(@NonNull PlayerProfile profile, @NotNull CheckType check, @NotNull MetricType metric, float value) {
        var repository = repositorySupplier.get();
        try {
            repository.addCheck(profile.getPlayer().getUniqueId(), check, metric, value);
        } catch (SQLException e) {
            MX.getInstance().getSLF4JLogger().error("", e);
        }
        repository.close();
    }

    @Override
    public void modifyVL(@NonNull PlayerProfile profile, @NotNull CheckType reason, @NotNull VLBehavior behavior, float value) {
        this.addCheck(profile, reason, behavior.toMetric(), value);
    }
}
