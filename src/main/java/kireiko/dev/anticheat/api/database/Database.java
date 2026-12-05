package kireiko.dev.anticheat.api.database;

import java.sql.Connection;
import lombok.SneakyThrows;
import org.jetbrains.annotations.NotNull;

public interface Database {
    @SneakyThrows
    @NotNull Connection getConnection();

    void shutdown();
}
