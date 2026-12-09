package kireiko.dev.anticheat;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.packettype.PacketTypeCommon;
import com.zaxxer.hikari.HikariConfig;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import java.net.http.HttpClient;
import java.util.HashSet;
import java.util.Set;
import kireiko.dev.anticheat.api.database.Database;
import kireiko.dev.anticheat.api.database.HikariDatabase;
import kireiko.dev.anticheat.api.repository.CheckRepository;
import kireiko.dev.anticheat.api.repository.DashboardRepository;
import kireiko.dev.anticheat.api.repository.PlayerRepository;
import kireiko.dev.anticheat.api.service.DashboardService;
import kireiko.dev.anticheat.api.service.PlayerService;
import kireiko.dev.anticheat.api.service.checks.ChecksService;
import kireiko.dev.anticheat.api.service.checks.DatabaseServiceImpl;
import kireiko.dev.anticheat.api.service.checks.FileServiceImpl;
import kireiko.dev.anticheat.api.service.checks.NoServiceImpl;
import kireiko.dev.anticheat.commands.MXCommandHandler;
import kireiko.dev.anticheat.core.AsyncScheduler;
import kireiko.dev.anticheat.core.data.PlayerContainer;
import kireiko.dev.anticheat.core.player.PlayerProfile;
import kireiko.dev.anticheat.listeners.*;
import kireiko.dev.anticheat.managers.CheckManager;
import kireiko.dev.anticheat.managers.DatasetManager;
import kireiko.dev.anticheat.utils.ConfigCache;
import kireiko.dev.anticheat.utils.version.VersionUtil;
import kireiko.dev.millennium.ml.ClientML;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.Nullable;

import static kireiko.dev.anticheat.utils.ConfigCache.LOG_IN_FILES;

public class MX extends JavaPlugin {

    public static final String
            command = "mx",
            name = "MX",
            permissionHead = "mx.",
            permission = permissionHead + "admin";
    @Getter
    private static MX instance;
    private @Nullable Database database = null;
    @Getter
    private ChecksService checksService;
    @Getter
    private PlayerService playerService = null;
    @Getter
    private @Nullable DashboardService dashboardService = null;
    private HttpClient httpClient;

    @Override
    public void onEnable() {
        instance = this;
        CheckManager.init();
        saveDefaultConfig();
        ConfigCache.loadConfig();
        DatasetManager.init();

        loadListeners();
        punishTimer();
        MXCommandHandler handler = new MXCommandHandler(permission);
        getLifecycleManager().registerEventHandler(
                LifecycleEvents.COMMANDS, (commandRegistrar) -> commandRegistrar.registrar().register("mx", handler)
        );

        String databaseLocation = getConfig().getString("dbUrl", "");
        String databaseUser = getConfig().getString("dbUser", "");
        String databasePassword = getConfig().getString("dbPassword", "");

        if (!databaseLocation.isEmpty() && !databaseUser.isEmpty() && !databasePassword.isEmpty()) {
            var dbConfig = new HikariConfig();
            try {
                Class.forName("org.postgresql.Driver");
                dbConfig.setJdbcUrl(databaseLocation);
                dbConfig.setUsername(databaseUser);
                dbConfig.setPassword(databasePassword);

                database = new HikariDatabase(dbConfig);
                checksService = new DatabaseServiceImpl(() -> new CheckRepository(database.getConnection()));
                dashboardService = new DashboardService(() -> new DashboardRepository(database.getConnection()));
                playerService = new PlayerService(() -> new PlayerRepository(database.getConnection()));
            } catch (Exception e) {
                getSLF4JLogger().error("", e);
                initializeFileService();
            }
        }
        else {
            initializeFileService();
        }

        httpClient = HttpClient.newBuilder().build();

        getLogger().info("Launching ML (Kireiko Millennium 5)...");
        ClientML.run();
    }

    @Override
    public void onDisable() {
        AsyncScheduler.shutdown();
        if (database != null) {
            database.shutdown();
            database = null;
        }
        if (httpClient != null) {
            httpClient.close();
        }
    }

    private void initializeFileService() {
        if (LOG_IN_FILES) {
            checksService = new FileServiceImpl();
        } else {
            checksService = new NoServiceImpl();
        }
    }

    private void punishTimer() {
        // reset vl
        Bukkit.getScheduler().runTaskTimerAsynchronously(this, () -> {
            float r = ConfigCache.VL_RESET;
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
}
