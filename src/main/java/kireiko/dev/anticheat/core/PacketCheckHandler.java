package kireiko.dev.anticheat.core;

import java.util.Map;
import kireiko.dev.anticheat.core.data.ConfigLabel;

public interface PacketCheckHandler extends Cloneable {
    void event(Object event);
    void applyConfig(Map<String, Object> params);
    Map<String, Object> getConfig();
    ConfigLabel config();
}
