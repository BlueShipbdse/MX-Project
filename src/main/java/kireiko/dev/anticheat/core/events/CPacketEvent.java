package kireiko.dev.anticheat.core.events;


import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class CPacketEvent {
    private PacketReceiveEvent packetEvent;
}
