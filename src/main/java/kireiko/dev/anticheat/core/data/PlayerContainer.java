package kireiko.dev.anticheat.core.data;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import kireiko.dev.anticheat.MX;
import kireiko.dev.anticheat.core.AsyncScheduler;
import kireiko.dev.anticheat.core.player.PlayerProfile;
import kireiko.dev.anticheat.utils.LogUtils;
import lombok.Getter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

public final class PlayerContainer {

    @Getter
    private static final Map<UUID, PlayerProfile> uuidPlayerProfileMap = new ConcurrentHashMap<>();

    public static void init(Player player) {
        AsyncScheduler.run(() -> {
            PlayerProfile profile = new PlayerProfile(player);
            uuidPlayerProfileMap.put(player.getUniqueId(), profile);
            profile.initChecks(profile.getInstance());
            MX.getInstance().getPlayerService();
        });
    }

    public static void unload(Player player) {
        PlayerProfile profile = uuidPlayerProfileMap.get(player.getUniqueId());
        if (profile == null) return;
        if (!profile.getLogs().isEmpty()) {
            final StringBuilder logBuilder = new StringBuilder();
            LogUtils.createLog(player.getName());
            for (final String l : profile.getLogs()) logBuilder.append("\n").append(l);
            LogUtils.addLog(player.getName(), logBuilder.toString());
            profile.getLogs().clear();
        }
        uuidPlayerProfileMap.remove(player.getUniqueId());
    }

    @Nullable
    public static PlayerProfile getProfile(Player player) {
        return uuidPlayerProfileMap.get(player.getUniqueId());
    }

    @Nullable
    public static PlayerProfile getProfileByName(String name) {
        for (PlayerProfile profile : uuidPlayerProfileMap.values()) {
            if (profile.getPlayer().getName().equalsIgnoreCase(name)) {
                return profile;
            }
            if (profile.getPlayer().getUniqueId().toString().equals(name)) {
                return profile;
            }
        }
        return null;
    }
}
