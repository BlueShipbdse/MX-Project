package kireiko.dev.anticheat.commands.subcommands;

import java.util.List;
import java.util.UUID;
import kireiko.dev.anticheat.MX;
import kireiko.dev.anticheat.api.service.DashboardService;
import kireiko.dev.anticheat.commands.MXSubCommand;
import kireiko.dev.anticheat.utils.ConfigCache;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import static kireiko.dev.anticheat.utils.MessageUtils.wrapColors;

public class StatsCommand extends MXSubCommand {
    public StatsCommand() {
        super("stats");
    }

    @Override
    public String getDescription() {
        return "Open a dashboard to view a player's stats.";
    }

    @Override
    public String getUsage() {
        return "/" + MX.command + " stats (<uuid>|<name>)";
    }

    @Override
    public int getMinArgs() {
        return 1;
    }

    @Override
    public int getMaxArgs() {
        return 1;
    }

    @Override
    public boolean onlyPlayerCanUse() {
        return true;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, String[] args) {
        DashboardService service = MX.getInstance().getDashboardService();
        if (service == null) {
            sender.sendMessage(wrapColors("&cUnable to create dashboard session. Service is not running."));
            return false;
        }
        var dashboardURL = ConfigCache.DASHBOARD_URL;
        if (dashboardURL == null) {
            sender.sendMessage(wrapColors("&cUnable to create dashboard session. Service is not available."));
            return false;
        }

        String uuidOrName = args[0];
        UUID targetUUID;
        try {
            targetUUID = UUID.fromString(uuidOrName);
        } catch (IllegalArgumentException exception) {
            targetUUID = Bukkit.getOfflinePlayer(uuidOrName).getUniqueId();;
        }
        var sessionData = service.createDashboardSession(sender instanceof Player pl ? pl.getUniqueId() : null);

        String sessionLink = dashboardURL.resolve(ConfigCache.DASHBOARD_STATS_ROUTER).resolve("").resolve(targetUUID + "?uuid=" + sessionData.getPlayerUUID().toString() + "&sid=" + sessionData.getSessionId()).toString();
        sender.sendMessage(Component.text("Session created! You can connect with the following link: ", NamedTextColor.GOLD)
                   .append(Component.text(sessionLink, NamedTextColor.BLUE, TextDecoration.UNDERLINED.withState(true)
                                    .decoration())
                                    .clickEvent(ClickEvent.openUrl(sessionLink))
                   )
        );
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, String[] args) {
        return List.of();
    }
}
