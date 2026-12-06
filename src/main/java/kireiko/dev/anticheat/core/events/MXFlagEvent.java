package kireiko.dev.anticheat.core.events;

import kireiko.dev.anticheat.checks.CheckType;
import kireiko.dev.anticheat.checks.MetricType;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

@Getter
public final class MXFlagEvent extends Event implements Cancellable {
    private static final HandlerList handlers = new HandlerList();

    private final Player player;
    private final CheckType check;
    private final MetricType metric;
    private final float vl;
    @Setter
    private boolean cancelled;

    public MXFlagEvent(Player player, CheckType check, MetricType metric, float vl) {
        super(true);
        this.player = player;
        this.check = check;
        this.metric = metric;
        this.vl = vl;
    }

    @SuppressWarnings("unused")
    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return handlers;
    }
}
