package kireiko.dev.anticheat.api.repository;

import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Calendar;
import java.util.UUID;
import kireiko.dev.anticheat.api.data.DashboardData;
import kireiko.dev.anticheat.api.data.DashboardSession;
import lombok.SneakyThrows;
import org.apache.commons.lang3.RandomStringUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.postgresql.util.PGTimestamp;

public class DashboardRepository extends AbstractRepository {
    public DashboardRepository(@NotNull Connection connection) {
        super(connection);
    }

    public @NotNull DashboardData createDashboardSession(@NotNull UUID playerUUID) {
        return createDashboardSession(playerUUID, Instant.from(Instant.now()).plus(1, ChronoUnit.HOURS));
    }

    @SneakyThrows
    public @NotNull DashboardData createDashboardSession(@NotNull UUID playerUUID, @NotNull Instant expiresAt) {
        final Timestamp expirationDate = new PGTimestamp(expiresAt.toEpochMilli(), Calendar.getInstance());
        final String session_id = RandomStringUtils.random(16, 32, 127, true, true, null, SecureRandom.getInstanceStrong());

        var result = getSessionResult(playerUUID);

        boolean insert = !result.first();

        if (insert) {
            result.moveToInsertRow();
        }

        result.updateObject(1, playerUUID);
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
        var getStatement = connection.prepareStatement("SELECT SessionId, ExpirationDate FROM Session WHERE UserId = (cast(? as uuid)) FETCH FIRST 1 ROWS ONLY");
        getStatement.setObject(1, playerUUID);
        var results = getStatement.executeQuery();
        if (results.getRow() == 0) {
            return null;
        }
        return new DashboardSession(playerUUID, results.getString(1), results.getTimestamp(2).toLocalDateTime());
    }

    @SneakyThrows
    private @NotNull ResultSet getSessionResult(@NotNull UUID playerUUID) {
        var getStatement = connection.prepareStatement("SELECT UserId, SessionId, ExpirationDate FROM Session WHERE UserId = (cast(? as uuid)) FETCH FIRST 1 ROWS ONLY",
                                                       ResultSet.TYPE_SCROLL_SENSITIVE, ResultSet.CONCUR_UPDATABLE);
        getStatement.setObject(1, playerUUID);
        var results = getStatement.executeQuery();

        return results;
    }
}
