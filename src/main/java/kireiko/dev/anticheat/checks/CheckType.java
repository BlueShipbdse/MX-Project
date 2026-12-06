package kireiko.dev.anticheat.checks;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

@Getter
@RequiredArgsConstructor
public enum CheckType {
    PLUGIN("Plugin", "pl"),
    VELOCITY("Velocity", "v"),
    SPRINT("Sprint", "s"),
    MOVEMENT("Movement", "m"),
    AUTO_CLICK("Auto Clicker", "ac"),
    AIM_ML("Aim ML", "Aml"),
    AIM_IQR("Aim IQR", "Aiqr"),
    AIM_IQR_ENTROPY("Aim IQR Entropy", "Aiqre"),
    AIM_IQR_PATTERN("Aim IQR Pattern", "Aiqrp"),
    AIM_IQR_FACTOR("Aim IQR Factor", "Aiqrf"),
    AIM_IQR_IMPOSSIBLE("Aim IQR Improbable", "Aiqri"),
    AIM_ANALYSIS("Aim Analysis", "Aan"),
    AIM_ANALYSIS_RAW("Aim Analysis Rank", "Aanr"),
    AIM_COMPLEX_PERFECT("Aim Complex Entropy Perfect", "Acep"),
    AIM_COMPLEX_SIMILAR("Aim Complex Entropy Similar", "Aces"),
    AIM_COMPLEX_DISTINCT("Aim Complex Distinct", "Acd"),
    AIM_COMPLEX_SPIKES("Aim Complex Spikes", "Acs"),
    AIM_COMPLEX_RANDOMIZER("Aim Complex Randomizer", "Acr")
    ;
    private final @NotNull String longName;
    private final @NotNull String shortName;
}
