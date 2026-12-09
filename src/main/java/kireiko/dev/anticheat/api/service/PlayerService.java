package kireiko.dev.anticheat.api.service;

import java.util.UUID;
import java.util.function.Supplier;
import kireiko.dev.anticheat.api.repository.PlayerRepository;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

@RequiredArgsConstructor
public class PlayerService {
    private final @NotNull Supplier<PlayerRepository> repositorySupplier;

    public void addPlayer(@NotNull UUID playerUUID, @NotNull String playerName) {
        var repository = repositorySupplier.get();
        repository.addPlayer(playerUUID, playerName);
        repository.close();
    }
}
