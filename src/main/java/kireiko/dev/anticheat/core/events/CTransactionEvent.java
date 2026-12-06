package kireiko.dev.anticheat.core.events;

import kireiko.dev.anticheat.core.player.PlayerProfile;

public final class CTransactionEvent {

    public final PlayerProfile protocol;
    public final long time, delay;

    public CTransactionEvent(PlayerProfile protocol) {
        this.time = System.currentTimeMillis();
        this.protocol = protocol;
        this.delay = protocol.transactionPing;
    }
}
