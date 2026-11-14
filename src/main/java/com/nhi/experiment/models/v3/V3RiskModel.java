package com.nhi.experiment.models.v3;

import com.nhi.experiment.models.common.Level;
import com.nhi.experiment.models.common.Provenance;
import com.nhi.experiment.models.common.SignalCell;
import com.nhi.experiment.models.common.V3Decision;
import com.nhi.experiment.models.common.V3Signal;

import java.util.*;

/**
 * NHI identity risk model v3 (Report 6), implementing SPEC_v3.md rules R5–R15.
 * Results must match {@code docs/nhi-v3-reference/reference/nhi_v3_reference.py}.
 */
public final class V3RiskModel {

    private static final int[] ANCHORS = {0, 25, 50, 75, 100};

    /**
     * The 13 likelihood-side signals (D1, D2, D3, D4.3, D5) that can trigger the unknown-rule swap
     * (P-044 section 2.2). The impact side (D4.1, D4.2, D6.1, D6.2) never triggers it.
     */
    public static final Set<V3Signal> LIKELIHOOD_SIDE = Collections.unmodifiableSet(EnumSet.of(
            V3Signal.D1_1, V3Signal.D1_2, V3Signal.D1_3, V3Signal.D2_1, V3Signal.D2_2, V3Signal.D2_3, V3Signal.D4_3,
            V3Signal.D3_1, V3Signal.D3_2, V3Signal.D3_3, V3Signal.D5_1, V3Signal.D5_2, V3Signal.D5_3));

    private final V3ModelConfig config;

    public V3RiskModel() { this(V3ModelConfig.defaults()); }

    public V3RiskModel(V3ModelConfig config) { this.config = Objects.requireNonNull(config, "config"); }

    public V3ModelConfig config() { return config; }

    public static boolean isAnchor(int score) {
        for (int anchor : ANCHORS) if (anchor == score) return true;
        return false;
    }

    /**
     * Low and high evaluations of a provenance vector, plus whether R11 raised high D4.1.
     * {@code unraisedLow} is the low evaluation before the unknown-rule swap (P-044); it equals {@code low}
     * unless {@code unknownFloorApplied}.
     */
    public record Bounds(V3Evaluation low, V3Evaluation high, boolean r11Applied, V3Evaluation unraisedLow,
                         boolean unknownFloorApplied) {
        public Bounds(V3Evaluation low, V3Evaluation high, boolean r11Applied) { this(low, high, r11Applied, low, false); }
        public boolean spansMoreThanOneLevel() { return low.risk() != high.risk(); }
    }

    /**
     * Section 3: score one fully specified vector. Signals absent from the map (NA) count as 0,
     * which is safe because every term is a MAX of non-negative scores.
     */
    public V3Evaluation evaluate(Map<V3Signal, Integer> values) { return evaluate(values, 0); }

    /**
     * As {@link #evaluate(Map)}, with the likelihood level raised to at least {@code minimumLikelihood}
     * after aggregation and before the matrix (P-044 section 2.3 step 4). With 0 it is identical to
     * {@link #evaluate(Map)}.
     */
    public V3Evaluation evaluate(Map<V3Signal, Integer> values, int minimumLikelihood) {
        if (minimumLikelihood < 0 || minimumLikelihood > 4) throw new IllegalArgumentException("minimum likelihood level 0..4");
        int credentialLifecycle = 0, rawActivity = 0, d5 = 0, capabilityScore = 0, consequenceScore = 0;
        for (Map.Entry<V3Signal, Integer> e : values.entrySet()) {
            int v = e.getValue();
            switch (e.getKey().role()) {
                case HYGIENE -> credentialLifecycle = Math.max(credentialLifecycle, v);
                case ACTIVITY -> rawActivity = Math.max(rawActivity, v);
                case EXPOSURE -> d5 = Math.max(d5, v);
                case CAPABILITY -> capabilityScore = Math.max(capabilityScore, v);
                case CONSEQUENCE -> consequenceScore = Math.max(consequenceScore, v);
                case PRIVILEGE_GAP -> { }
            }
        }
        int privilegeGap = Math.min(values.getOrDefault(V3Signal.D4_3, 0), config.d43Cap());      // R6
        int activity = rawActivity >= 50 ? Math.min(100, rawActivity + 25) : rawActivity;          // activity escalation
        int hygiene = Math.max(credentialLifecycle, privilegeGap);
        int exposure = Math.max(d5, activity);
        int likelihood = Math.max(Math.max(hygiene, exposure) / 25, minimumLikelihood);

        int capability = capabilityScore / 25;
        int consequence = consequenceScore / 25;
        int impact = (capability + consequence + 1) / 2;                                           // R5: ceil of the average
        if (config.boundByConsequence()) impact = Math.min(impact, consequence);                    // R14

        int raw = config.lookup(likelihood, impact);                                                // R7
        int risk = config.damageFloor() && impact >= 3 ? Math.max(raw, 3) : raw;                    // R13
        return new V3Evaluation(credentialLifecycle, privilegeGap, rawActivity, activity, d5,
                Level.of(likelihood), capability, consequence, Level.of(impact),
                Level.of(raw), Level.of(risk), risk > raw);
    }

    /**
     * Section 4 steps 1–3: build low/high vectors (R9, R10, R15), apply R11, evaluate both. With the
     * unknown-rule swap on (P-044 section 2.3), R11 reads the unraised low likelihood (ruling A2) and the
     * low vector is then re-evaluated with likelihood MAX(L, MIN(2, highL)) when a likelihood-side signal is
     * M or R (ruling A1). A, S, S0 and NA never trigger it. The high vector is unchanged.
     */
    public Bounds bounds(Map<V3Signal, SignalCell> vector) {
        requireComplete(vector);
        EnumMap<V3Signal, Integer> lo = new EnumMap<>(V3Signal.class);
        EnumMap<V3Signal, Integer> hi = new EnumMap<>(V3Signal.class);
        for (Map.Entry<V3Signal, SignalCell> e : vector.entrySet()) {
            SignalCell cell = e.getValue();
            if (!cell.isApplicable()) continue;                       // R10
            lo.put(e.getKey(), cell.low());
            hi.put(e.getKey(), cell.high());
        }
        V3Evaluation low = evaluate(lo);
        boolean r11 = false;
        if (assumedOrNotApplicable(vector.get(V3Signal.D4_1)) && assumedOrNotApplicable(vector.get(V3Signal.D4_2))
                && low.likelihood().ordinal() >= 2) {                 // R11 (reads the unraised low likelihood)
            hi.put(V3Signal.D4_1, 100);
            r11 = true;
        }
        V3Evaluation high = evaluate(hi);
        if (config.unknownLikelihoodFloor() == V3ModelConfig.UnknownLikelihoodFloor.MEDIUM && hasLikelihoodUnknown(vector)) {
            int target = Math.min(V3ModelConfig.UNKNOWN_FLOOR_LEVEL, high.likelihood().ordinal());
            if (low.likelihood().ordinal() < target) return new Bounds(evaluate(lo, target), high, r11, low, true);
        }
        return new Bounds(low, high, r11);
    }

    /** Swap trigger (P-044 section 2.2, ruling A1): any likelihood-side signal with provenance M or R. */
    public static boolean hasLikelihoodUnknown(Map<V3Signal, SignalCell> vector) {
        for (V3Signal s : LIKELIHOOD_SIDE) {
            Provenance p = vector.get(s).provenance();
            if (p == Provenance.M || p == Provenance.R) return true;
        }
        return false;
    }

    /** Section 4 step 4 and section 5: decision and evidence-gap flag (R9). */
    public static V3Decision decide(Bounds bounds) {
        Level low = bounds.low().risk();
        if (!bounds.spansMoreThanOneLevel()) return V3Decision.forLevel(low);
        return V3Decision.values()[Math.max(low.ordinal(), V3Decision.INVESTIGATE.ordinal())];
    }

    public V3Assessment assess(Map<V3Signal, SignalCell> vector) {
        Bounds b = bounds(vector);
        V3Decision decision = decide(b);
        boolean gap = b.spansMoreThanOneLevel();
        String driver = driver(b.unraisedLow()) + (b.unknownFloorApplied() ? "/unknown floor" : "");   // P-044 2.4
        return new V3Assessment(b.low(), b.high(), b.r11Applied(), decision, gap,
                driver, actionText(b, gap), b.unknownFloorApplied());
    }

    /**
     * Section 6: likelihood components equal to the lowest likelihood score, taken from the
     * low vector (M and NA count as 0, R as its floor). Reporting only.
     */
    static String driver(V3Evaluation low) {
        int hygiene = low.credentialLifecycleScore();
        int gap = low.privilegeGapScore();
        int activity = low.activityScore();
        int exposure = low.d5Score();
        int l = Math.max(Math.max(hygiene, gap), Math.max(activity, exposure));
        List<String> parts = new ArrayList<>();
        if (l == 0) {
            parts.add("Impact only");
        } else {
            if (hygiene == l) parts.add("Hygiene");
            if (gap == l) parts.add("Privilege gap");
            if (exposure == l) parts.add("Exposure");
            if (activity == l && low.rawActivityScore() > 0) parts.add("Activity");
        }
        if (low.floorApplied()) parts.add("damage floor");
        return String.join("/", parts);
    }

    /**
     * Section 5 action text. The SPEC does not give machine conditions for two variants; this
     * implementation uses (see the change summary for the open question):
     * <ul>
     *   <li>"no exposure or activity" = the low vector's exposure term MAX(D5, escalated D3) is 0;</li>
     *   <li>R12 "damage unknown" = an evidence gap whose inherent-impact range spans more than one level.</li>
     * </ul>
     */
    static String actionText(Bounds b, boolean gap) {
        Level low = b.low().risk();
        if (gap) {
            if (low.ordinal() >= Level.HIGH.ordinal()) return "Act now and confirm the missing fact";
            if (b.low().impact() != b.high().impact()) return "Investigate the missing fact: what the identity can reach";
            return "Investigate the missing fact";
        }
        return switch (low) {
            case VERY_LOW -> "No action needed";
            case LOW -> "Fix in the normal backlog";
            case MODERATE -> "Investigate within days";
            case HIGH -> b.low().floorApplied()
                    ? "Review now, with a named owner: confirm the access is needed, scoped and monitored"
                    : "Fix now, with a named owner";
            case VERY_HIGH -> b.low().exposureScore() == 0 ? "Fix now, as top priority" : "Contain now, then fix";
        };
    }

    private static boolean assumedOrNotApplicable(SignalCell cell) {
        return cell.provenance() == Provenance.A || cell.provenance() == Provenance.NA;
    }

    private static void requireComplete(Map<V3Signal, SignalCell> vector) {
        Objects.requireNonNull(vector, "vector");
        for (V3Signal signal : V3Signal.values()) {
            if (vector.get(signal) == null)
                throw new IllegalArgumentException("Missing signal slot " + signal.id() + "; use NA for structural exclusions");
        }
    }
}
