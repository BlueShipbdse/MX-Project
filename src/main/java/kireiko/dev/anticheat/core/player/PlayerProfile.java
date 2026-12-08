package kireiko.dev.anticheat.core.player;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import kireiko.dev.anticheat.MX;
import kireiko.dev.anticheat.api.service.checks.ChecksService;
import kireiko.dev.anticheat.checks.CheckType;
import kireiko.dev.anticheat.checks.MetricType;
import kireiko.dev.anticheat.core.CheckPacketRegister;
import kireiko.dev.anticheat.core.PacketCheckHandler;
import kireiko.dev.anticheat.core.events.MXFlagEvent;
import kireiko.dev.anticheat.managers.CheckManager;
import kireiko.dev.anticheat.utils.ConfigCache;
import kireiko.dev.anticheat.utils.MessageUtils;
import kireiko.dev.millennium.math.Statistics;
import kireiko.dev.millennium.types.EvictingList;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.SneakyThrows;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

@Getter
@Setter
@RequiredArgsConstructor
public final class PlayerProfile {

    private final Player player;
    private final Set<PacketCheckHandler> checks = new HashSet<>();
    private final List<Location> pastLoc = new EvictingList<>(20);
    private final List<Long> ping = new EvictingList<>(10);
    private final List<Integer> sensitivity = new EvictingList<>(14);
    private final SensitivityProcessor sensitivityProcessor = new SensitivityProcessor(this);
    private final CinematicComponent cinematicComponent = new CinematicComponent(this);
    private final List<String> logs = new ArrayList<>();
    public boolean transactionSentKeep;
    public boolean transactionBoot = true;
    public long transactionTime, transactionLastTime, transactionPing, transactionId;
    public int airTicks, flagCount, punishAnimation, teleportTicks;
    public boolean sneaking = false, sprinting = false, ground = false;
    private boolean cinematic = false;
    private Location to;
    private Location from;
    private float vl;
    private long attackBlockToTime, lastTeleport = 0;
    private boolean alerts, debug, ignoreExitBan, ignoreFirstTick = true;
    private final Object instance;

    public PlayerProfile(Player player) {
        this.player = player;
        this.to = this.from = player.getLocation();
        this.instance = this;
    }

    public void flag(final CheckType check, final MetricType metric, final float value) {
        MXFlagEvent event = new MXFlagEvent(this.player, check, metric, value);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return;
        }

        MX.getInstance().getChecksService().addCheck(this, check, metric, value);
    }

    /**
     *
     * @deprecated To be migrated to {@link punish(CheckType, String, float)}.
     */
    @Deprecated(forRemoval = true)
    public void punish(final String check, final String info, final float m) {
        try {
            punish(CheckType.valueOf(check.toUpperCase()), info, m);
        } catch (IllegalArgumentException ignored) {}
    }

    public void punish(final CheckType check, final String info, final float m) {
        if (!ConfigCache.BYPASS.equalsIgnoreCase("none")
                && this.player.hasPermission(ConfigCache.BYPASS)) {
            return;
        }
        final String checkName = check.getLongName();
        final float vlToAdd = 10.0f * m;
        final float tempVl = this.vl + vlToAdd;

        MXFlagEvent event = new MXFlagEvent(this.player, check, MetricType.VL_ADD, tempVl);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return;
        }

        this.vl = tempVl;
        this.flagCount += (m == 0.0) ? 0 : 1;
        String builder = this.wrapString(ConfigCache.ALERT_MSG
                .replace("%check%", checkName)
                .replace("%component%", MetricType.VL_ADD.getLongName())
                .replace("%info%", info));
        MessageUtils.sendMessagesToPlayers(MX.permission, builder);

        MX.getInstance().getChecksService().modifyVL(this, check, ChecksService.VLBehavior.ADD, vlToAdd);
    }

    public void fade(float vl) {
        if (vl >= 0) {
            if (vl > this.vl) vl = this.vl;
            this.vl -= vl;
            if (vl <= 0) return;
            MX.getInstance().getChecksService().modifyVL(this, CheckType.PLUGIN, ChecksService.VLBehavior.SUBTRACT, vl);
        }
    }

    @SneakyThrows
    public void initChecks(Object dependency) {
        for (Class<? extends PacketCheckHandler> checkHandler : CheckManager.getChecks()) {
            this.checks.add(checkHandler.getConstructor(dependency.getClass()).newInstance(this));
        }
    }

    public void run(Object handler) {
        CheckPacketRegister.runCustom(handler, checks);
    }

    private String wrapString(String v) {
        return MessageUtils.wrapColors(v.replace("%player%", this.getPlayer().getName())
                .replace("%vl%", String.valueOf(this.vl))
                .replace("%vlLimit%", String.valueOf(ConfigCache.VL_LIMIT))
        );
    }

    public boolean ignoreCinematic() {
        return cinematic && ConfigCache.IGNORE_CINEMATIC;
    }

    public boolean toggleAlerts() {
        this.alerts = !this.alerts;
        return this.alerts;
    }

    public boolean toggleDebug() {
        this.debug = !this.debug;
        return this.debug;
    }

    public void forcePunish(String check, String info) {

    }

    public void debug(String msg) {
        if (debug)
            this.player.sendMessage(wrapString("&9&l[Debug] &f" + msg));
    }

    public void debug(String title, String msg) {
        if (debug)
            this.player.sendMessage(wrapString("&9&l[Debug] &7&4" + title + " &7" + msg));
    }

    public void setAttackBlockToTime(long time) {
        if (time < System.currentTimeMillis() + 10) return;
        if (!ConfigCache.BYPASS.equalsIgnoreCase("none")
                && this.player.hasPermission(ConfigCache.BYPASS)) {
            return;
        }
        this.attackBlockToTime = time;
    }

    public int getEntityId() {
        return this.getPlayer().getEntityId();
    }

    public int calculateSensitivity() {
        if (Statistics.getDistinct(getSensitivity()) != getSensitivity().size()) {
            final Set<Integer> prev = new HashSet<>();
            for (int i : getSensitivity()) {
                if (prev.contains(i / 5)) {
                    return i;
                } else {
                    prev.add(i / 5);
                }
            }
        }
        return -1;
    }
    @Override public int hashCode() {
        return System.identityHashCode(this);
    }
    @Override public boolean equals(Object o) {
        return this == o;
    }
}
