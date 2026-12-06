package kireiko.dev.anticheat.core.events;

import kireiko.dev.anticheat.core.player.PlayerProfile;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public final class NoRotationEvent {
    private PlayerProfile profile;
}
