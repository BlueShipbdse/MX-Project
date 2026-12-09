package kireiko.dev.anticheat.api.repository;

import java.sql.Connection;
import java.util.UUID;
import lombok.SneakyThrows;
import org.jetbrains.annotations.NotNull;


public class PlayerRepository extends AbstractRepository {
    public PlayerRepository(@NotNull Connection connection) {
        super(connection);
    }

    @SneakyThrows
    public void addPlayer(@NotNull UUID playerUUID, @NotNull String playerName) {
        var insertStatement = connection.prepareStatement("INSERT INTO Player(PlayerId, Name) VALUES (?, ?) ON CONFLICT DO NOTHING");
        insertStatement.setObject(1, playerUUID);
        insertStatement.setString(2, playerName);
        insertStatement.executeUpdate();
    }
}
