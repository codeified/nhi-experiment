package com.nhi.experiment.models.guidebased;

import com.nhi.experiment.models.common.ModelOutcome;
import com.nhi.experiment.models.common.RangeDecision;
import com.nhi.experiment.models.common.V3Decision;
import com.nhi.experiment.models.guidebased.NhimgCodes.*;

import java.util.*;

/**
 * NHIMG-based model, nhimg-model.md revision 2 (P-030 accepted 2026-11-11; P-020 remainder approved
 * 2026-11-11), with impact from the three-part rule of nhimg-card-scores.md section 2.1 (P-025).
 * <pre>
 * Impact = MAX(Ctrl_ch, MIN(W, C), MIN(R, S)),  Ctrl_ch = MIN(9, C) if Ctrl = yes, else 0
 *          low vector: U parts at lowest (Ctrl no, W 0, R 1, C 1, S 1); high: highest (Ctrl yes, W 9, R 7, C 9, S 7)
 * L      = (E + G + O + U) / 4                                  equal weights (N5); exact sums compared (N6)
 *          integer s -> s/s; s p -> s/9; U -> 3/9 (N8, factor level)
 *          HUMAN = yes -> usage = MAX(usage, 7) before averaging (per vector)
 * band   = Low if x < 3; Medium if 3 <= x < 6; High if x >= 6
 * level  = 3x3 matrix (Impact rows, Likelihood columns) -> Note 0 .. Critical 4
 * overrides (raise only, after the matrix, per vector): LEAK ext -> 4; COMP yes -> 4; DORM-ADM yes -> MAX(level, 3)
 * decision: N10 (shared policy with R9)
 * rank key: highLevel, lowLevel, likelihoodMeanHigh, impactHigh (all desc), id asc
 * </pre>
 * Impact parts coded NC ("not coded") are evaluated at both their lowest and highest values; the
 * result is recorded as NC-sensitive if that changes either impact bound (never the case for the
 * first-pass codes: the control or write channel dominates). In that case the wider bound is used.
 */
public final class NhimgModel {

    /** Matrix [impact band][likelihood band] (section 4, verified verbatim by the research-modeler). */
    public static final int[][] MATRIX = {
            {0, 1, 2},   // Impact Low:    Note, Low, Medium
            {1, 2, 3},   // Impact Medium: Low, Medium, High
            {2, 3, 4},   // Impact High:   Medium, High, Critical
    };

    public static final String[] LEVEL_LABELS = {"Note", "Low", "Medium", "High", "Critical"};
    public static final String[] BAND_LABELS = {"Low", "Medium", "High"};

    /** One vector's evaluation. {@code likelihoodSum} is E + G + O + U (mean = sum / 4). */
    public record Vector(int impact, int impactBand, int likelihoodSum, int likelihoodBand,
                         int matrixLevel, int level, List<String> overridesRaised) {
        public double likelihoodMean() { return likelihoodSum / 4.0; }
    }

    public record Assessment(String cardId, Vector low, Vector high, V3Decision decision, boolean evidenceGap,
                             int unknownFactorCount, int partialFactorCount, List<String> overrideTriggers,
                             boolean ncSensitive, boolean likelihoodFloorRaisedHigh) {
        public ModelOutcome outcome() {
            return new ModelOutcome(low.level(), high.level(), decision, evidenceGap,
                    new double[]{high.level(), low.level(), high.likelihoodMean(), high.impact()});
        }
        public V3Decision worstCaseDecision() { return RangeDecision.forLevel(high.level()); }
    }

    private final NhimgConfig config;

    public NhimgModel() { this(NhimgConfig.primary()); }

    public NhimgModel(NhimgConfig config) { this.config = Objects.requireNonNull(config); }

    public NhimgConfig config() { return config; }

    public static int band(int value) { return value < 3 ? 0 : value < 6 ? 1 : 2; }

    /** Likelihood band from the exact sum of the four factors: mean < 3 <=> sum < 12; mean >= 6 <=> sum >= 24. */
    public static int likelihoodBand(int sum) { return sum < 12 ? 0 : sum < 24 ? 1 : 2; }

    public Assessment assess(Card card) { return assess(card, false, false); }

    /**
     * Override-flag rule under evidence removal (Q38 ruling, researcher response 2026-11-13 late, recorded in
     * DECISIONS.md): when a flag's premise has been removed, the flag becomes unknown: off in the low vector, on in
     * the high vector. Premises: LEAK, the exposure factor; DORM-ADM, the usage factor or the privilege block. Only a
     * flag that the card sets can be affected (implementation reading: a flag the card does not set stays off).
     * With both arguments false this is exactly {@link #assess(Card)}.
     */
    public Assessment assess(Card card, boolean leakPremiseRemoved, boolean dormAdmPremiseRemoved) {
        int[] impLowBoth = {impact(card.impact(), false, false), impact(card.impact(), false, true)};
        int[] impHighBoth = {impact(card.impact(), true, false), impact(card.impact(), true, true)};
        boolean ncSensitive = impLowBoth[0] != impLowBoth[1] || impHighBoth[0] != impHighBoth[1];
        int impLow = Math.min(impLowBoth[0], impLowBoth[1]);
        int impHigh = Math.max(impHighBoth[0], impHighBoth[1]);
        return assess(card.id(), impLow, impHigh, card.factors(), card.leak(), card.comp(), card.dormAdm(),
                card.human(), ncSensitive, leakPremiseRemoved, dormAdmPremiseRemoved);
    }

    /** Factor-level API (nhimg-model.md section 9 tests): impact given directly as low-high on 0-9. */
    public Assessment assess(String id, int impactLow, int impactHigh, Map<Factor, FactorCode> factors,
                             Leak leak, boolean comp, boolean dormAdm, boolean human) {
        return assess(id, impactLow, impactHigh, factors, leak, comp, dormAdm, human, false, false, false);
    }

    private Assessment assess(String id, int impactLow, int impactHigh, Map<Factor, FactorCode> factors,
                              Leak leak, boolean comp, boolean dormAdm, boolean human, boolean ncSensitive,
                              boolean leakPremiseRemoved, boolean dormAdmPremiseRemoved) {
        if (impactLow < 0 || impactHigh > 9 || impactLow > impactHigh) throw new IllegalArgumentException("impact range");
        int unknown = 0, partial = 0;
        for (Factor f : Factor.values()) {
            FactorCode c = Objects.requireNonNull(factors.get(f), "factor " + f);
            if (c.kind() == Kind.UNKNOWN) unknown++;
            if (c.kind() == Kind.PARTIAL) partial++;
        }
        List<String> triggers = new ArrayList<>();
        boolean leakFires = leak == Leak.EXT || (config.broadLeak() && leak == Leak.INT);
        if (config.overrides()) {
            if (leakFires) triggers.add("LEAK");
            if (comp) triggers.add("COMP");
            if (dormAdm) triggers.add("DORM-ADM");
        }
        Vector lo = vector(false, impactLow, factors, unknown > 0, leakFires && !leakPremiseRemoved, comp,
                dormAdm && !dormAdmPremiseRemoved, human);
        Vector hi = vector(true, impactHigh, factors, unknown > 0, leakFires, comp, dormAdm, human);
        boolean floorRaisedHigh = false;
        if (lo.level() > hi.level()) throw new IllegalStateException(id + ": low level above high level");
        if (config.likelihoodFloor() && unknown > 0 && likelihoodBand(hi.likelihoodSum()) < 1) floorRaisedHigh = true;
        return new Assessment(id, lo, hi, RangeDecision.decide(lo.level(), hi.level()),
                RangeDecision.gap(lo.level(), hi.level()), unknown, partial, List.copyOf(triggers), ncSensitive,
                floorRaisedHigh);
    }

    private Vector vector(boolean high, int impact, Map<Factor, FactorCode> factors, boolean anyUnknown,
                          boolean leakFires, boolean comp, boolean dormAdm, boolean human) {
        int sum = 0;
        for (Factor f : Factor.values()) {
            int v = factorValue(factors.get(f), high);
            if (f == Factor.USAGE && human) v = Math.max(v, 7);           // human-use override, before averaging
            sum += v;
        }
        int lBand = likelihoodBand(sum);
        if (config.likelihoodFloor() && anyUnknown) lBand = Math.max(lBand, 1);   // N-S3
        int iBand = band(impact);
        int matrix = MATRIX[iBand][lBand];
        int level = matrix;
        List<String> raised = new ArrayList<>();
        if (config.overrides()) {
            if (leakFires && level < 4) { level = 4; raised.add("LEAK"); }
            if (comp && level < 4) { level = 4; raised.add("COMP"); }
            if (dormAdm && level < 3) { level = 3; raised.add("DORM-ADM"); }
        }
        return new Vector(impact, iBand, sum, lBand, matrix, level, List.copyOf(raised));
    }

    int factorValue(FactorCode c, boolean high) {
        return switch (c.kind()) {
            case KNOWN -> c.score();
            case PARTIAL -> high ? 9 : c.score();
            case UNKNOWN -> high ? 9 : config.unknownFactorLow();
            case RANGE -> high ? c.rangeHigh() : c.score();
            case NOT_CODED -> throw new IllegalStateException("NC likelihood factor");
        };
    }

    /** Impact for one vector; {@code ncAtMax} chooses the value used for NC parts. */
    int impact(ImpactParts p, boolean high, boolean ncAtMax) {
        boolean ctrl = p.ctrl() == Ctrl.YES || (p.ctrl() == Ctrl.U && high);
        int w = partValue(p.part(Part.W), Part.W, high, ncAtMax);
        int r = partValue(p.part(Part.R), Part.R, high, ncAtMax);
        int c = criticality(partValue(p.part(Part.C), Part.C, high, ncAtMax));
        int s = partValue(p.part(Part.S), Part.S, high, ncAtMax);
        int ctrlChannel = ctrl ? Math.min(9, c) : 0;
        return Math.max(ctrlChannel, Math.max(Math.min(w, c), Math.min(r, s)));
    }

    /** V-G maps the tier steps 6, 8, 9 to the guide's production anchor 7 (1 and 3 unchanged). */
    private int criticality(int c) {
        if (!config.guideOnlyImpact()) return c;
        return switch (c) {
            case 1, 3, 7 -> c;
            case 6, 8, 9 -> 7;
            default -> throw new IllegalStateException("V-G is defined for criticality codes 1, 3, 6, 7, 8, 9 only; got " + c);
        };
    }

    private static int partValue(PartCode code, Part part, boolean high, boolean ncAtMax) {
        return switch (code.kind()) {
            case KNOWN -> code.lo();
            case RANGE -> high ? code.hi() : code.lo();
            case UNKNOWN -> high ? part.unknownHigh() : part.unknownLow();
            case NOT_CODED -> ncAtMax ? part.unknownHigh() : part.unknownLow();
            case PARTIAL -> throw new IllegalStateException("impact parts have no p code");
        };
    }
}
