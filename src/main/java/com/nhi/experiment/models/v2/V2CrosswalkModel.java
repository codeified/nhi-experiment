package com.nhi.experiment.models.v2;

import com.nhi.experiment.models.common.ModelOutcome;
import com.nhi.experiment.models.common.Provenance;
import com.nhi.experiment.models.common.RangeDecision;
import com.nhi.experiment.models.common.SignalCell;
import com.nhi.experiment.models.common.V3Decision;
import com.nhi.experiment.models.common.V3Signal;
import com.nhi.experiment.models.v2.engine.DecisionEngineV2;
import com.nhi.experiment.models.v2.engine.Evidence;
import com.nhi.experiment.models.v2.engine.EvidenceCompletenessEngine;
import com.nhi.experiment.models.v2.engine.EvidenceQuality;
import com.nhi.experiment.models.v2.engine.RiskCalculationV2;
import com.nhi.experiment.models.v2.engine.RiskCalculatorV2;

import java.math.BigDecimal;
import java.util.*;

/**
 * The v2 model read through the 17 v3 signals (coverage-completion-proposal.md sections 2-4; researcher responses to
 * P-051 and P-052 recorded 2026-11-13 late: crosswalk X1 primary, X2 the only sensitivity; shared decision policy D-a
 * primary, native policy D-c secondary). The v2 arithmetic is the UNCHANGED {@link RiskCalculatorV2} and
 * {@link DecisionEngineV2}; this class only builds their inputs and maps their outputs.
 * <pre>
 * input (A, B, M, P, S, O, R, As) = MAX over its applicable member signals, per vector
 *         member low/high: S, S0 value; A 0/0; M 0/100; R lo/hi; NA excluded; all-NA input = known 0
 * X1: A <- D1.1-D1.3; B <- D3.1-D3.3; M <- D2.1-D2.3, D4.3; P <- D4.1; S <- D4.2; O <- D5.1-D5.3; R <- D6.1; As <- D6.2
 * X2: A <- D1.1;      B <- D3.1-D3.3; M <- D1.2, D1.3, D2.1-D2.3; P <- D4.1, D4.3; S <- D4.2; O, R, As as X1
 * bounds (I1): riskLow / riskHigh = riskScore of RiskCalculatorV2.calculate on the low / high point vectors (all COMPLETE)
 * level = v2 category of the bound: LOW 0 (&lt;20), MONITOR_REMEDIATE 1 (&gt;=20), INVESTIGATE 2 (&gt;=40), HIGH 3 (&gt;=60), CRITICAL 4 (&gt;=80)
 * D-a: decision = RangeDecision.decide(lowLevel, highLevel); gap = levels differ
 * D-c: DecisionEngineV2.decide(bounds, native confidence); decisionCategory mapped to the 5-level scale
 *      (RISK_UNCERTAIN and LOW_CONFIDENCE -> INVESTIGATE with gap; LOW_CONFIDENCE also sets lowConfidence)
 *      quality per input: COMPLETE if low = high; MISSING if every applicable member is M; else PARTIAL
 *      confidence = EvidenceCompletenessEngine.calculate (mean quality weight x 100)
 * rank key: highLevel, lowLevel, riskHigh, riskLow (all desc, exact values), id asc
 * </pre>
 * No R11, no D4.3 cap and no activity escalation (v3 rules). The exact risk (x 3200, an integer on 25-point inputs) is
 * also computed and the category from the calculator's two-decimal value is checked against it on every call (the
 * rounding proof of proposal section 2; property V2-16).
 */
public final class V2CrosswalkModel {

    public enum Crosswalk { X1, X2 }

    public enum Policy { SHARED, NATIVE }

    /** v2 inputs in calculator order, with the global weight x 3200 (A 0.10 ... As 0.075; sum 3200). */
    public enum Input {
        A("A_AUTHENTICATION", 320), B("B_BEHAVIOR", 640), M("M_MISCONFIGURATION", 320), P("P_PRIVILEGE", 280),
        S("S_SENSITIVE_ACCESS", 420), O("O_OBSERVED_EXPOSURE", 420), R("R_RESOURCE_CRITICALITY", 560),
        AS("AS_ASSET_SENSITIVITY", 240);

        private final String calculatorName;
        private final int weight3200;
        Input(String calculatorName, int weight3200) { this.calculatorName = calculatorName; this.weight3200 = weight3200; }
        public String calculatorName() { return calculatorName; }
        public int weight3200() { return weight3200; }
    }

    public static final String[] CATEGORIES = {"LOW", "MONITOR_REMEDIATE", "INVESTIGATE", "HIGH", "CRITICAL"};

    private static final Map<Crosswalk, EnumMap<Input, List<V3Signal>>> MAPS = new EnumMap<>(Crosswalk.class);

    static {
        EnumMap<Input, List<V3Signal>> x1 = new EnumMap<>(Input.class);
        x1.put(Input.A, List.of(V3Signal.D1_1, V3Signal.D1_2, V3Signal.D1_3));
        x1.put(Input.B, List.of(V3Signal.D3_1, V3Signal.D3_2, V3Signal.D3_3));
        x1.put(Input.M, List.of(V3Signal.D2_1, V3Signal.D2_2, V3Signal.D2_3, V3Signal.D4_3));
        x1.put(Input.P, List.of(V3Signal.D4_1));
        x1.put(Input.S, List.of(V3Signal.D4_2));
        x1.put(Input.O, List.of(V3Signal.D5_1, V3Signal.D5_2, V3Signal.D5_3));
        x1.put(Input.R, List.of(V3Signal.D6_1));
        x1.put(Input.AS, List.of(V3Signal.D6_2));
        EnumMap<Input, List<V3Signal>> x2 = new EnumMap<>(x1);
        x2.put(Input.A, List.of(V3Signal.D1_1));
        x2.put(Input.M, List.of(V3Signal.D1_2, V3Signal.D1_3, V3Signal.D2_1, V3Signal.D2_2, V3Signal.D2_3));
        x2.put(Input.P, List.of(V3Signal.D4_1, V3Signal.D4_3));
        MAPS.put(Crosswalk.X1, x1);
        MAPS.put(Crosswalk.X2, x2);
        for (EnumMap<Input, List<V3Signal>> m : MAPS.values()) {           // each signal in exactly one input
            EnumSet<V3Signal> seen = EnumSet.noneOf(V3Signal.class);
            for (List<V3Signal> l : m.values()) for (V3Signal s : l) if (!seen.add(s)) throw new IllegalStateException("double mapped " + s);
            if (seen.size() != V3Signal.values().length) throw new IllegalStateException("crosswalk is not a partition");
        }
    }

    /** Member signals of one input under a crosswalk. */
    public static List<V3Signal> members(Crosswalk x, Input in) { return MAPS.get(x).get(in); }

    public record Result(Crosswalk crosswalk, Policy policy, EnumMap<Input, Integer> inputLow, EnumMap<Input, Integer> inputHigh,
                         EnumMap<Input, EvidenceQuality> quality, double riskLow, double riskHigh, long exactLow3200,
                         long exactHigh3200, int lowLevel, int highLevel, V3Decision decision, boolean evidenceGap,
                         double confidence, String decisionCategory, boolean lowConfidence) {
        /**
         * Rank key highLevel, lowLevel, riskHigh, riskLow (proposal 3.2), with the risks taken at their EXACT value
         * (x3200 / 3200): the calculator's two-decimal value of a half-cent tie (e.g. 84.375) depends on floating-point
         * summation order, so equal exact risks could otherwise rank apart (found by property V2-15).
         */
        public ModelOutcome outcome() {
            return new ModelOutcome(lowLevel, highLevel, decision, evidenceGap,
                    new double[]{highLevel, lowLevel, exactHigh3200 / 3200.0, exactLow3200 / 3200.0});
        }
        public String lowCategory() { return CATEGORIES[lowLevel]; }
        public String highCategory() { return CATEGORIES[highLevel]; }
        public V3Decision worstCaseDecision() { return RangeDecision.forLevel(highLevel); }
        /** Exact risk as a decimal string (x3200 / 3200 terminates). */
        public static String exact(long v3200) {
            return new BigDecimal(v3200).divide(BigDecimal.valueOf(3200)).stripTrailingZeros().toPlainString();
        }
    }

    private final Crosswalk crosswalk;
    private final Policy policy;
    private final RiskCalculatorV2 calculator = new RiskCalculatorV2();
    private final DecisionEngineV2 decisionEngine = new DecisionEngineV2();
    private final EvidenceCompletenessEngine completeness = new EvidenceCompletenessEngine();

    public V2CrosswalkModel() { this(Crosswalk.X1, Policy.SHARED); }

    public V2CrosswalkModel(Crosswalk crosswalk, Policy policy) {
        this.crosswalk = Objects.requireNonNull(crosswalk);
        this.policy = Objects.requireNonNull(policy);
    }

    public Crosswalk crosswalk() { return crosswalk; }
    public Policy policy() { return policy; }

    public String describe() { return "v2 crosswalk=" + crosswalk + " policy=" + (policy == Policy.SHARED ? "SHARED(D-a)" : "NATIVE(D-c)"); }

    public Result assess(Map<V3Signal, SignalCell> vector) {
        EnumMap<Input, Integer> lo = new EnumMap<>(Input.class), hi = new EnumMap<>(Input.class);
        EnumMap<Input, EvidenceQuality> q = new EnumMap<>(Input.class);
        for (Input in : Input.values()) {
            int l = 0, h = 0, applicable = 0, missing = 0;
            for (V3Signal s : members(crosswalk, in)) {
                SignalCell cell = vector.get(s);
                if (cell == null) throw new IllegalArgumentException("missing slot " + s.id());
                if (!cell.isApplicable()) continue;
                applicable++;
                if (cell.provenance() == Provenance.M) missing++;
                l = Math.max(l, cell.low());
                h = Math.max(h, cell.high());
            }
            lo.put(in, l);
            hi.put(in, h);
            q.put(in, l == h ? EvidenceQuality.COMPLETE : (applicable > 0 && missing == applicable) ? EvidenceQuality.MISSING : EvidenceQuality.PARTIAL);
        }
        RiskCalculationV2 cLow = calculator.calculate(pointEvidence(lo));
        RiskCalculationV2 cHigh = calculator.calculate(pointEvidence(hi));
        double riskLow = cLow.riskScore(), riskHigh = cHigh.riskScore();
        long exLow = exact3200(lo), exHigh = exact3200(hi);
        int lowLevel = categoryLevel(riskLow), highLevel = categoryLevel(riskHigh);
        if (lowLevel != exactLevel(exLow) || highLevel != exactLevel(exHigh))
            throw new IllegalStateException("two-decimal rounding moved a v2 category (proposal section 2 proof violated)");
        double confidence = completeness.calculate(qualityEvidence(q));
        String category;
        V3Decision decision;
        boolean gap, lowConf = false;
        if (policy == Policy.SHARED) {
            decision = RangeDecision.decide(lowLevel, highLevel);
            gap = RangeDecision.gap(lowLevel, highLevel);
            category = "";
        } else {
            List<String> missingNames = new ArrayList<>();
            for (Input in : Input.values()) if (q.get(in) == EvidenceQuality.MISSING) missingNames.add(in.calculatorName());
            RiskCalculationV2 bounds = new RiskCalculationV2(null, null, null, lowLevel == highLevel && riskLow == riskHigh ? riskLow : null,
                    riskLow, riskHigh, missingNames);
            DecisionEngineV2.DecisionResult d = decisionEngine.decide(bounds, confidence);
            category = d.decisionCategory();
            switch (category) {
                case "LOW", "MONITOR_REMEDIATE", "INVESTIGATE", "HIGH", "CRITICAL" -> {
                    decision = V3Decision.valueOf(category);
                    gap = false;
                }
                case "RISK_UNCERTAIN" -> { decision = V3Decision.INVESTIGATE; gap = true; }
                case "LOW_CONFIDENCE" -> { decision = V3Decision.INVESTIGATE; gap = true; lowConf = true; }
                default -> throw new IllegalStateException("unexpected v2 decision category " + category);
            }
        }
        return new Result(crosswalk, policy, lo, hi, q, riskLow, riskHigh, exLow, exHigh, lowLevel, highLevel, decision, gap,
                confidence, category, lowConf);
    }

    /** v2 category cut-points as in DecisionEngineV2.categoryFor (inclusive lower bounds). */
    public static int categoryLevel(double risk) {
        if (risk >= 80.0) return 4;
        if (risk >= 60.0) return 3;
        if (risk >= 40.0) return 2;
        if (risk >= 20.0) return 1;
        return 0;
    }

    /** Same cut-points on the exact value x 3200 (80 -> 256000, 60 -> 192000, 40 -> 128000, 20 -> 64000). */
    public static int exactLevel(long risk3200) {
        if (risk3200 >= 256000) return 4;
        if (risk3200 >= 192000) return 3;
        if (risk3200 >= 128000) return 2;
        if (risk3200 >= 64000) return 1;
        return 0;
    }

    public static long exact3200(Map<Input, Integer> values) {
        long sum = 0;
        for (Input in : Input.values()) sum += (long) in.weight3200() * values.get(in);
        return sum;
    }

    private static Evidence pointEvidence(Map<Input, Integer> v) {
        Evidence e = new Evidence();
        e.setAuthentication(v.get(Input.A).doubleValue());
        e.setBehavior(v.get(Input.B).doubleValue());
        e.setMisconfiguration(v.get(Input.M).doubleValue());
        e.setPrivilegeLevel(v.get(Input.P).doubleValue());
        e.setSensitiveAccess(v.get(Input.S).doubleValue());
        e.setObservedExposure(v.get(Input.O).doubleValue());
        e.setResourceCriticality(v.get(Input.R).doubleValue());
        e.setAssetSensitivity(v.get(Input.AS).doubleValue());
        e.setAuthenticationQuality(EvidenceQuality.COMPLETE);
        e.setBehaviorQuality(EvidenceQuality.COMPLETE);
        e.setMisconfigurationQuality(EvidenceQuality.COMPLETE);
        e.setPrivilegeQuality(EvidenceQuality.COMPLETE);
        e.setSensitiveAccessQuality(EvidenceQuality.COMPLETE);
        e.setObservedExposureQuality(EvidenceQuality.COMPLETE);
        e.setResourceCriticalityQuality(EvidenceQuality.COMPLETE);
        e.setAssetSensitivityQuality(EvidenceQuality.COMPLETE);
        return e;
    }

    /** Evidence carrying only the per-input qualities (values are not read by EvidenceCompletenessEngine). */
    private static Evidence qualityEvidence(Map<Input, EvidenceQuality> q) {
        Evidence e = new Evidence();
        e.setAuthenticationQuality(q.get(Input.A));
        e.setBehaviorQuality(q.get(Input.B));
        e.setMisconfigurationQuality(q.get(Input.M));
        e.setPrivilegeQuality(q.get(Input.P));
        e.setSensitiveAccessQuality(q.get(Input.S));
        e.setObservedExposureQuality(q.get(Input.O));
        e.setResourceCriticalityQuality(q.get(Input.R));
        e.setAssetSensitivityQuality(q.get(Input.AS));
        return e;
    }
}
