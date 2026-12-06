package kireiko.dev.anticheat.core.events;


import com.github.retrooper.packetevents.event.ProtocolPacketEvent;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public final class WindowClickEvent {
    private ProtocolPacketEvent packetEvent;
}
