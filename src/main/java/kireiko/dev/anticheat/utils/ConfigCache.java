package kireiko.dev.anticheat.utils;

import java.net.URI;
import javax.annotation.Nullable;
import kireiko.dev.anticheat.MX;

public final class ConfigCache {

    public static double VL_LIMIT;
    public static float VL_RESET;
    public static String ALERT_MSG;
    public static String UNUSUAL;
    public static String SUSPECTED;
    public static String BAN_COMMAND;
    public static String BYPASS;
    public static boolean IGNORE_CINEMATIC;
    public static boolean LOG_IN_FILES;
    public static boolean ROTATIONS_CONTAINER;
    public static boolean PREVENT_GHOST_BLOCK_ABUSE;
    public static int PREVENTION;
    public static @Nullable URI DASHBOARD_URL = null;
    public static String DASHBOARD_STATS_ROUTER = null;

    public static void loadConfig() {
        VL_LIMIT = MX.getInstance().getConfig().getDouble("vlLimit", 100);
        VL_RESET = (float) MX.getInstance().getConfig().getDouble("vlReset", 15);
        PREVENTION = MX.getInstance().getConfig().getInt("prevention", 2);
        ALERT_MSG = MX.getInstance().getConfig().getString("alertMsg", "&c&l[MX] &e%player% &8>>&c %check% &7(&c%component%&7) &8%info% &f[%vl%/%vlLimit%]");
        UNUSUAL = MX.getInstance().getConfig().getString("unusual", "&9&l[MX] &e%player% &8>>&6 Playing suspiciously");
        SUSPECTED = MX.getInstance().getConfig().getString("suspected", "&9&l[MX] &e%player% &8>>&4 Looks like a cheater!");
        BAN_COMMAND = MX.getInstance().getConfig().getString("banCommand", "ban %player% 1d Unfair advantage");
        BYPASS = MX.getInstance().getConfig().getString("bypass", "mx.bypass");
        IGNORE_CINEMATIC = MX.getInstance().getConfig().getBoolean("ignoreCinematic", false);
        LOG_IN_FILES = MX.getInstance().getConfig().getBoolean("logInFiles", true);
        ROTATIONS_CONTAINER = MX.getInstance().getConfig().getBoolean("rotationsContainer", true);
        PREVENT_GHOST_BLOCK_ABUSE = MX.getInstance().getConfig().getBoolean("preventGhostBlockAbuse", false);
        try {
            String dashboardUrlString = MX.getInstance().getConfig().getString("dashboardUrl");
            if (dashboardUrlString != null) {
                DASHBOARD_URL = URI.create(dashboardUrlString);
            }
        } catch (IllegalArgumentException e) {
            MX.getInstance().getSLF4JLogger().error("Failed to load Dashboard URL, as it was not a valid URI.");
        }
        DASHBOARD_STATS_ROUTER = MX.getInstance().getConfig().getString("dashboardStatsRouter", "player");
    }
}
