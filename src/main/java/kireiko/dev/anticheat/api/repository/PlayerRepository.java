package kireiko.dev.anticheat.api.repository;

import java.sql.Connection;
import org.jetbrains.annotations.NotNull;

public class PlayerRepository {
    private final @NotNull Connection connection;

    public PlayerRepository(@NotNull Connection connection) {
        this.connection = connection;
    }
}
