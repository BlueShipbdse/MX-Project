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
    AIM_BASIC_FLAW("Aim Basic Flaw", "Abf"),
    AIM_BASIC_STREAK("Aim Basic Streak", "Abs"),
    AIM_BASIC_INTERP("Aim Basic Interpolation", "Abi"),
    AIM_COMPLEX_PERFECT("Aim Complex Entropy Perfect", "Acep"),
    AIM_COMPLEX_SIMILAR("Aim Complex Entropy Similar", "Aces"),
    AIM_COMPLEX_DISTINCT("Aim Complex Distinct", "Acd"),
    AIM_COMPLEX_SPIKES("Aim Complex Spikes", "Acs"),
    AIM_COMPLEX_RANDOMIZER("Aim Complex Randomizer", "Acr"),
    AIM_CONSTANT_1("Aim Constant Type 1", "Ac1"),
    AIM_CONSTANT_2("Aim Constant Type 2", "Ac2"),
    AIM_CONSTANT_3("Aim Constant Type 3", "Ac3"),
    AIM_FACTOR("Aim Factor", "Af"),
    AIM_INVALID("Aim Invalid Pitch", "Aip"),
    AIM_INCONSISTENT_LOW("Aim Inconsistent Too Low", "Ail"),
    AIM_INCONSISTENT_ZERO("Aim Inconsistent Zero", "Aiz"),
    AIM_PATTERN("Aim Pattern", "Ap"),
    AIM_SMOOTH("Aim Smooth", "As"),

    ;
    private final @NotNull String longName;
    private final @NotNull String shortName;
}
