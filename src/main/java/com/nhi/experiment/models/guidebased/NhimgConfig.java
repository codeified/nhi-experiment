package com.nhi.experiment.models.guidebased;

/**
 * NHIMG-based model configuration: the primary model and its pre-declared sensitivity variants
 * (nhimg-model.md revision 2 section 7). Variants are reported, never selected.
 *
 * @param name               label
 * @param unknownFactorLow   low value of a U likelihood factor (primary 3, N8; N-S2 and N-S3 use 0). This is
 *                           also the NHIMG side of the unknown-rule swap (P-044 section 3, approved by the
 *                           researcher 2026-11-13): value 0 = "unknown starts at 0" (label unknownRule=v3), the
 *                           same code path as N-S2
 * @param likelihoodFloor    N-S3: if any likelihood factor is U, the likelihood band is at least Medium
 * @param overrides          N-S4 turns the four overrides off
 * @param broadLeak          N-S6: LEAK = int also triggers the leak override
 * @param guideOnlyImpact    V-G: criticality limited to {1, 3, 7}
 */
public record NhimgConfig(String name, int unknownFactorLow, boolean likelihoodFloor, boolean overrides,
                          boolean broadLeak, boolean guideOnlyImpact) {

    /** Default low value of a U likelihood factor (N8). */
    public static final int DEFAULT_UNKNOWN_FACTOR_LOW = 3;
    /** Swap value (P-044 section 3.1): v3's rule, an unknown starts at 0. */
    public static final int V3_RULE_UNKNOWN_FACTOR_LOW = 0;

    public NhimgConfig {
        java.util.Objects.requireNonNull(name, "name");
        if (unknownFactorLow < 0 || unknownFactorLow > 9) throw new IllegalArgumentException("unknownFactorLow must be 0..9");
    }

    /** Same configuration with a different low value for U likelihood factors (name unchanged). */
    public NhimgConfig withUnknownFactorLow(int low) {
        return new NhimgConfig(name, low, likelihoodFloor, overrides, broadLeak, guideOnlyImpact);
    }

    /**
     * Unknown-rule swap run 2 (P-044 section 3): the primary model with {@code unknownFactorLow = 0}.
     * Identical in every output to N-S2 (test N8); only the label differs.
     */
    public static NhimgConfig unknownRuleV3() { return primary().withUnknownFactorLow(V3_RULE_UNKNOWN_FACTOR_LOW); }

    /** Label for swap runs: the name, plus " unknownRule=v3" when U low = 0 (default label = name). */
    public String describe() {
        if (unknownFactorLow == DEFAULT_UNKNOWN_FACTOR_LOW) return name;
        if (unknownFactorLow == V3_RULE_UNKNOWN_FACTOR_LOW) return name + " unknownRule=v3";
        return name + " unknownFactorLow=" + unknownFactorLow;
    }

    public static NhimgConfig primary() { return new NhimgConfig("primary", 3, false, true, false, false); }

    /** N-S2: no unknown floor (U low = 0). */
    public static NhimgConfig nS2() { return new NhimgConfig("N-S2", 0, false, true, false, false); }

    /** N-S3: floor at likelihood level; U factors' low = 0. */
    public static NhimgConfig nS3() { return new NhimgConfig("N-S3", 0, true, true, false, false); }

    /** N-S4: overrides off. */
    public static NhimgConfig nS4() { return new NhimgConfig("N-S4", 3, false, false, false, false); }

    /** N-S6: broad leak reading. */
    public static NhimgConfig nS6() { return new NhimgConfig("N-S6", 3, false, true, true, false); }

    /** V-G: guide-only impact (criticality tier steps off). */
    public static NhimgConfig vG() { return new NhimgConfig("V-G", 3, false, true, false, true); }
}
