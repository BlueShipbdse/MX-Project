package kireiko.dev.anticheat.api.repository;

import java.sql.Connection;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.jetbrains.annotations.NotNull;

@RequiredArgsConstructor
public class AbstractRepository implements AutoCloseable {
    protected final @NotNull Connection connection;

    @SneakyThrows
    @Override
    public void close() {
        connection.close();
    }
}
