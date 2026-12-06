package kireiko.dev.anticheat.checks;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

@Getter
@RequiredArgsConstructor
public enum MetricType {
    BASIC("Basic", "gen"),

    MIN("Minimum", "min"),
    MAX("Maximum", "max"),
    AVERAGE("Average", "avg"),
    SUM("Total", "sum"),
    COUNT("Count", "ct"),
    DISTINCT("Distinct", "dis"),

    S_DEVIATION("Standard Deviation", "std"),
    ENTROPY("Entropy", "et"),
    KURTOSIS("Kurtosis", "kt"),
    Z_FACTOR("Z Factor", "zf"),
    RANK("Rank", "r"),

    PITCH("Pitch", "pitch"),
    YAW("Yaw", "yaw"),

    VL_ADD("VL Addition", "vla"),
    VL_SUBTRACT("VL Reduction", "vlr"),
    VEL_HORIZONTAL("Horizontal Basic", "Vh"),
    VEL_JUMP_AIR("Vertical Jump Reset", "Vjr"),
    VEL_JUMP_BASIC("Vertical Basic", "Vb"),
    INVALID_SPRINT("Instant Sprints", "Si")
    ;

    private final @NotNull String longName;
    private final @NotNull String shortName;
}
