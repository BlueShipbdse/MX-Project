package kireiko.dev.anticheat.api.repository;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.UUID;
import kireiko.dev.anticheat.checks.CheckType;
import kireiko.dev.anticheat.checks.MetricType;
import org.jetbrains.annotations.NotNull;

/**
 * Stores the checks on players.
 */
public class CheckRepository extends AbstractRepository {
    public CheckRepository(@NotNull Connection connection) {
        super(connection);
    }

    public boolean addCheck(@NotNull UUID playerUUID, @NotNull CheckType check, @NotNull MetricType metric, float value) throws SQLException {
        var statement = connection.prepareStatement("INSERT INTO CheckValue(PlayerId, CheckType, Metric, value) VALUES(?,?,?,?)");
        statement.setObject(1, playerUUID);
        statement.setString(2, check.getShortName());
        statement.setString(3, metric.getShortName());
        statement.setFloat(4, value);

        return statement.executeUpdate() == 1;
    }
}
