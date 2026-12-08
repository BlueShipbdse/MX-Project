package kireiko.dev.anticheat.api.repository;

import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.UUID;
import kireiko.dev.anticheat.api.data.DashboardData;
import kireiko.dev.anticheat.api.data.DashboardSession;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.apache.commons.lang3.RandomStringUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@RequiredArgsConstructor
public class DashboardRepository {
    private final @NotNull Connection connection;

    public @NotNull DashboardData createDashboardSession(@NotNull UUID playerUUID) {
        return createDashboardSession(playerUUID, LocalDateTime.now().plusHours(1));
    }

    @SneakyThrows
    public @NotNull DashboardData createDashboardSession(@NotNull UUID playerUUID, @NotNull LocalDateTime expiresAt) {
        final Timestamp expirationDate = Timestamp.valueOf(expiresAt);
        final String session_id = RandomStringUtils.random(16, 32, 127, true, true, null, SecureRandom.getInstanceStrong());

        var result = getSessionResult(playerUUID);

        boolean insert = result.getRow() == 0;

        if (insert) {
            result.moveToInsertRow();
        }

        result.updateString(1, playerUUID.toString());
        result.updateString(2, session_id);
        result.updateTimestamp(3, expirationDate);

        if (insert) {
            result.insertRow();
        } else {
            result.updateRow();
        }

        return new DashboardData(playerUUID, session_id, expirationDate.toLocalDateTime(), result.rowUpdated(), result.rowInserted());
    }

    @SneakyThrows
    public @Nullable DashboardSession getDashboardSession(@NotNull UUID playerUUID) {
        var getStatement = connection.prepareStatement("SELECT SessionId, ExpirationDate FROM Session WHERE UserId = ? FETCH FIRST 1 ROWS ONLY");
        getStatement.setString(1, playerUUID.toString());
        var results = getStatement.executeQuery();
        if (results.getRow() == 0) {
            return null;
        }
        return new DashboardSession(playerUUID, results.getString(1), results.getTimestamp(2).toLocalDateTime());
    }

    @SneakyThrows
    private @NotNull ResultSet getSessionResult(@NotNull UUID playerUUID) {
        var getStatement = connection.prepareStatement("SELECT UserId, SessionId, ExpirationDate FROM Session WHERE UserId = ? FETCH FIRST 1 ROWS ONLY");
        getStatement.setString(1, playerUUID.toString());
        var results = getStatement.executeQuery();

        return results;
    }
}
