package com.nhi.experiment.threemodel;

import com.nhi.experiment.model3.V3Decision;

/**
 * The shared decision policy (SPEC_v3 section 5 with R9), applied identically to every model
 * (baselines.md "Decision policy"; nhimg-model.md N10): if low = high the decision comes from the
 * level (0 LOW, 1 MONITOR_REMEDIATE, 2 INVESTIGATE, 3 HIGH, 4 CRITICAL); otherwise it is the low
 * level but never below INVESTIGATE, and the evidence-gap flag is set.
 */
public final class RangeDecision {

    private RangeDecision() { }

    public static V3Decision decide(int low, int high) {
        if (low == high) return V3Decision.values()[low];
        return V3Decision.values()[Math.max(low, V3Decision.INVESTIGATE.ordinal())];
    }

    public static boolean gap(int low, int high) { return low != high; }

    /** Single-level decision (worst-case views, B3): no gap logic. */
    public static V3Decision forLevel(int level) { return V3Decision.values()[level]; }

    /** v3 / baseline labels for levels 0-4. */
    public static String v3Label(int level) {
        return switch (level) {
            case 0 -> "Very low";
            case 1 -> "Low";
            case 2 -> "Moderate";
            case 3 -> "High";
            case 4 -> "Very high";
            default -> throw new IllegalArgumentException("level " + level);
        };
    }
}
