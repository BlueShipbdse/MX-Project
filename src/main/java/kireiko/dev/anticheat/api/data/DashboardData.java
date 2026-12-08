package kireiko.dev.anticheat.api.data;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
public class DashboardData {
    private final UUID playerUUID;
    private String sessionId;
    private LocalDateTime expiresAt;
    private boolean updated;
    private boolean inserted;
}
