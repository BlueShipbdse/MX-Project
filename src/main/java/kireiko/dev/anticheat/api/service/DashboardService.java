package kireiko.dev.anticheat.api.service;

import java.util.UUID;
import java.util.function.Supplier;
import kireiko.dev.anticheat.api.data.DashboardData;
import kireiko.dev.anticheat.api.data.DashboardSession;
import kireiko.dev.anticheat.api.repository.DashboardRepository;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@RequiredArgsConstructor
public class DashboardService {
    private final @NotNull Supplier<DashboardRepository> repositorySupplier;

    public @NotNull DashboardData createDashboardSession(@NotNull UUID playerUUID) {
        var repository = repositorySupplier.get();
        var result = repository.createDashboardSession(playerUUID);
        repository.close();
        return result;
    }

    public @Nullable DashboardSession getDashboardSession(@NotNull UUID playerUUID) {
        var repository = repositorySupplier.get();
        var result = repository.getDashboardSession(playerUUID);
        repository.close();
        return result;
    }
}
