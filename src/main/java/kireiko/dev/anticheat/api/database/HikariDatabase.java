package kireiko.dev.anticheat.api.database;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.sql.Connection;
import lombok.SneakyThrows;
import org.jetbrains.annotations.NotNull;

public class HikariDatabase implements Database {
    private final HikariDataSource dataSource;

    public HikariDatabase(HikariConfig config) {
        this.dataSource = new HikariDataSource(config);
    }

    @SneakyThrows
    @Override
    public @NotNull Connection getConnection() {
        return dataSource.getConnection();
    }

    @Override
    public void shutdown() {
        dataSource.close();
    }
}
