package kireiko.dev.anticheat;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.packettype.PacketTypeCommon;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.sql.DataSource;
import kireiko.dev.anticheat.api.database.Database;
import kireiko.dev.anticheat.api.database.HikariDatabase;
import kireiko.dev.anticheat.api.repository.CheckRepository;
import kireiko.dev.anticheat.api.service.checks.ChecksService;
import kireiko.dev.anticheat.api.service.checks.DatabaseServiceImpl;
import kireiko.dev.anticheat.api.service.checks.FileServiceImpl;
import kireiko.dev.anticheat.api.service.checks.NoServiceImpl;
import kireiko.dev.anticheat.core.data.PlayerContainer;
import kireiko.dev.anticheat.core.player.PlayerProfile;
import kireiko.dev.anticheat.commands.MXCommandHandler;
import kireiko.dev.anticheat.core.AsyncScheduler;
import kireiko.dev.anticheat.listeners.*;
import kireiko.dev.anticheat.managers.CheckManager;
import kireiko.dev.anticheat.managers.DatasetManager;
import kireiko.dev.anticheat.utils.ConfigCache;
import kireiko.dev.anticheat.utils.version.VersionUtil;
import kireiko.dev.millennium.ml.ClientML;
import kireiko.dev.millennium.types.EvictingList;
import lombok.Getter;
import lombok.SneakyThrows;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.UnknownNullability;

import static kireiko.dev.anticheat.utils.ConfigCache.LOG_IN_FILES;

public class MX extends JavaPlugin {

    public static final String
            command = "mx",
            name = "MX",
            permissionHead = "mx.",
            permission = permissionHead + "admin";
    @Getter
    private static MX instance;
    private @Nullable Database database;

    @Override
    public void onEnable() {
        instance = this;
        CheckManager.init();
        saveDefaultConfig();
        ConfigCache.loadConfig();
        DatasetManager.init();

        loadListeners();
        punishTimer();
        PluginCommand pCommand = this.getCommand(command);
        if (pCommand != null) {
            MXCommandHandler handler = new MXCommandHandler();
            pCommand.setExecutor(handler);
            pCommand.setTabCompleter(handler);
        }

        String databaseLocation = getConfig().getString("db-url", "");
        String databaseUser = getConfig().getString("db-user", "");
        String databasePassword = getConfig().getString("db-password", "");

        if (!databaseLocation.isEmpty() && !databaseUser.isEmpty() && !databasePassword.isEmpty()) {
            var dbConfig = new HikariConfig();
            try {
                database = new HikariDatabase(dbConfig);
                checksService = new DatabaseServiceImpl(() -> new CheckRepository(database.getConnection()));
            } catch (RuntimeException e) {
                getSLF4JLogger().error("", e);
                database = null;
                initializeFileService();
            }
        }
        else {
            initializeFileService();
        }

        getLogger().info("Launching ML (Kireiko Millennium 5)...");
        ClientML.run();
    }

    private void punishTimer() {
        //SimulationFlagService.init();
        //CrasherShieldNewListener.watchdog();

        // reset vl
        Bukkit.getScheduler().runTaskTimerAsynchronously(this, () -> {
            float r = ConfigCache.VL_RESET;
            bannedPerMinuteList.add(bannedPerMinuteCount);
            bannedPerMinuteCount = 0;
            blockedPerMinuteList.add(blockedPerMinuteCount);
            blockedPerMinuteCount = 0;
            for (PlayerProfile profile : PlayerContainer.getUuidPlayerProfileMap().values()) {
                profile.fade(r);
                profile.setFlagCount(0);
            }
        }, 20L, 1200L);
    }

    private void loadListeners() {
        Bukkit.getPluginManager().registerEvents(new JoinQuitListener(), this);
        Bukkit.getPluginManager().registerEvents(new BlockBreakListener(), this);
        var eventManager = PacketEvents.getAPI().getEventManager();
        EntityTrackerListener.register();
        eventManager.registerListener(new RawMovementListener());
        eventManager.registerListener(new EntityActionListener());
        eventManager.registerListener(new EntityAttackListener());
        eventManager.registerListener(new LatencyHandler());
        //eventManager.registerListener(new VelocityListener());
        eventManager.registerListener(new VehicleTeleportListener());
        eventManager.registerListener(new InventoryListener());
        { // omni listener
            var version = VersionUtil.getVersion().toClientVersion();
            final Set<PacketTypeCommon> listeners = new HashSet<>();
            for (PacketTypeCommon packetType : PacketType.Play.Client.values()) {
                if (packetType.getId(version) > 0) {
                    listeners.add(packetType);
                }
            }

            eventManager.registerListener(new OmniPacketListener(listeners));
        }
    }

    @Override
    public void onDisable() {
        AsyncScheduler.shutdown();
        if (database != null) {
            database.shutdown();
            database = null;
        }
    }
}
