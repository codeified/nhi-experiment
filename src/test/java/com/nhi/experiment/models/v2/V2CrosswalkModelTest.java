package com.nhi.experiment.models.v2;

import com.nhi.experiment.data.V3Arm;
import com.nhi.experiment.data.V3DatasetLoader;
import com.nhi.experiment.data.V3Scenario;
import com.nhi.experiment.models.common.SignalCell;
import com.nhi.experiment.models.common.V3Decision;
import com.nhi.experiment.models.common.V3Signal;
import com.nhi.experiment.models.v2.engine.DecisionEngineV2;
import com.nhi.experiment.models.v2.engine.Evidence;
import com.nhi.experiment.models.v2.engine.EvidenceQuality;
import com.nhi.experiment.models.v2.engine.RiskCalculationV2;
import com.nhi.experiment.models.v2.engine.RiskCalculatorV2;
import com.nhi.experiment.models.v2.V2CrosswalkModel.*;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verification of the v2 crosswalk adapter against the hand-computed cases of coverage-completion-proposal.md section 9.1
 * (V2-1 to V2-16). All signals not listed are S0. X1 and D-a unless stated.
 */
public class V2CrosswalkModelTest {

    private static final V2CrosswalkModel X1 = new V2CrosswalkModel();
    private static final V2CrosswalkModel X2 = new V2CrosswalkModel(Crosswalk.X2, Policy.SHARED);
    private static final V2CrosswalkModel DC = new V2CrosswalkModel(Crosswalk.X1, Policy.NATIVE);

    public static EnumMap<V3Signal, SignalCell> zeros() {
        EnumMap<V3Signal, SignalCell> v = new EnumMap<>(V3Signal.class);
        for (V3Signal s : V3Signal.values()) v.put(s, SignalCell.supportedZero());
        return v;
    }

    public static EnumMap<V3Signal, SignalCell> with(Object... pairs) {
        EnumMap<V3Signal, SignalCell> v = zeros();
        for (int i = 0; i < pairs.length; i += 2) v.put((V3Signal) pairs[i], (SignalCell) pairs[i + 1]);
        return v;
    }

    public static SignalCell s(int x) { return SignalCell.supported(x); }
    public static final SignalCell M = SignalCell.missing();

    private static void check(V2CrosswalkModel m, Map<V3Signal, SignalCell> v, String exLow, String exHigh, int lo, int hi,
                              V3Decision d, boolean gap) {
        Result r = m.assess(v);
        assertEquals(exLow, Result.exact(r.exactLow3200()), "exact low");
        assertEquals(exHigh, Result.exact(r.exactHigh3200()), "exact high");
        assertEquals(lo, r.lowLevel(), "low level");
        assertEquals(hi, r.highLevel(), "high level");
        assertEquals(d, r.decision(), "decision");
        assertEquals(gap, r.evidenceGap(), "gap");
    }

    @Test void v2_1_allZero() { check(X1, zeros(), "0", "0", 0, 0, V3Decision.LOW, false); }

    @Test void v2_2_all100() {
        EnumMap<V3Signal, SignalCell> v = zeros();
        for (V3Signal sg : V3Signal.values()) v.put(sg, s(100));
        check(X1, v, "100", "100", 4, 4, V3Decision.CRITICAL, false);
    }

    @Test void v2_3_behaviourCutPointInclusive() { check(X1, with(V3Signal.D3_2, s(100)), "20", "20", 1, 1, V3Decision.MONITOR_REMEDIATE, false); }

    @Test void v2_4_consequenceOnly() {
        check(X1, with(V3Signal.D6_1, s(100), V3Signal.D6_2, s(100)), "25", "25", 1, 1, V3Decision.MONITOR_REMEDIATE, false);
    }

    @Test void v2_5_missingInputNeedNotOpenGap() { check(X1, with(V3Signal.D1_1, M), "0", "10", 0, 0, V3Decision.LOW, false); }

    @Test void v2_6_missingBehaviourOpensGap() { check(X1, with(V3Signal.D3_1, M), "0", "20", 0, 1, V3Decision.INVESTIGATE, true); }

    /** V2-7: interval bounds keep the stated R floor; the native-null alternative I2 opens a gap. */
    @Test void v2_7_partialRangeKeepsFloor() {
        EnumMap<V3Signal, SignalCell> v = with(V3Signal.D3_2, s(75), V3Signal.D6_1, s(25), V3Signal.D4_3, SignalCell.range(25, 100));
        check(X1, v, "21.875", "29.375", 1, 1, V3Decision.MONITOR_REMEDIATE, false);
        Result r = X1.assess(v);
        assertEquals(21.88, r.riskLow(), 0.0);   // calculator two-decimal value
        assertEquals(29.38, r.riskHigh(), 0.0);
        // I2: misconfiguration (D2.x 0, D4.3 R) as null
        Evidence e = new Evidence();
        e.setAuthentication(0.0); e.setBehavior(75.0); e.setMisconfiguration(null); e.setPrivilegeLevel(0.0); e.setSensitiveAccess(0.0);
        e.setObservedExposure(0.0); e.setResourceCriticality(25.0); e.setAssetSensitivity(0.0);
        e.setAuthenticationQuality(EvidenceQuality.COMPLETE); e.setBehaviorQuality(EvidenceQuality.COMPLETE);
        e.setMisconfigurationQuality(EvidenceQuality.MISSING); e.setPrivilegeQuality(EvidenceQuality.COMPLETE);
        e.setSensitiveAccessQuality(EvidenceQuality.COMPLETE); e.setObservedExposureQuality(EvidenceQuality.COMPLETE);
        e.setResourceCriticalityQuality(EvidenceQuality.COMPLETE); e.setAssetSensitivityQuality(EvidenceQuality.COMPLETE);
        RiskCalculationV2 i2 = new RiskCalculatorV2().calculate(e);
        assertEquals(19.38, i2.riskMin(), 0.0);   // exact 19.375
        assertEquals(29.38, i2.riskMax(), 0.0);
        assertEquals(0, V2CrosswalkModel.categoryLevel(i2.riskMin()));
        assertEquals(1, V2CrosswalkModel.categoryLevel(i2.riskMax()));
    }

    @Test void v2_8_mixedAuthenticationInput() {
        EnumMap<V3Signal, SignalCell> v = with(V3Signal.D1_1, s(50), V3Signal.D1_2, M);
        check(X1, v, "5", "10", 0, 0, V3Decision.LOW, false);
        Result r = X1.assess(v);
        assertEquals(50, r.inputLow().get(Input.A));
        assertEquals(100, r.inputHigh().get(Input.A));
        check(X2, v, "5", "15", 0, 0, V3Decision.LOW, false);
    }

    @Test void v2_9_allNaInputIsKnownZero() {
        EnumMap<V3Signal, SignalCell> v = with(V3Signal.D3_1, SignalCell.notApplicable(), V3Signal.D3_2, SignalCell.notApplicable(),
                V3Signal.D3_3, SignalCell.notApplicable());
        check(X1, v, "0", "0", 0, 0, V3Decision.LOW, false);
        assertEquals(EvidenceQuality.COMPLETE, DC.assess(v).quality().get(Input.B));
    }

    @Test void v2_10_investigateBandInclusive() {
        check(X1, with(V3Signal.D1_1, s(100), V3Signal.D2_1, s(100), V3Signal.D3_1, s(100)), "40", "40", 2, 2, V3Decision.INVESTIGATE, false);
    }

    @Test void v2_11_criticalCutPoint() {
        EnumMap<V3Signal, SignalCell> v = zeros();
        for (V3Signal sg : V3Signal.values()) v.put(sg, s(100));
        v.put(V3Signal.D3_1, s(0)); v.put(V3Signal.D3_2, s(0)); v.put(V3Signal.D3_3, s(0));
        check(X1, v, "80", "80", 4, 4, V3Decision.CRITICAL, false);
    }

    @Test void v2_12_highCutPoint() {
        check(X1, with(V3Signal.D4_1, s(100), V3Signal.D4_2, s(100), V3Signal.D5_1, s(100), V3Signal.D5_2, s(100), V3Signal.D5_3, s(100),
                V3Signal.D6_1, s(100), V3Signal.D6_2, s(100)), "60", "60", 3, 3, V3Decision.HIGH, false);
    }

    /** V2-13: D-a gives HIGH with a gap; D-c (confidence 87.5) gives RISK_UNCERTAIN -> INVESTIGATE with a gap. */
    @Test void v2_13_sharedVersusNativePolicy() {
        EnumMap<V3Signal, SignalCell> v = zeros();
        for (V3Signal sg : V3Signal.values()) v.put(sg, s(100));
        v.put(V3Signal.D6_2, s(0));
        v.put(V3Signal.D3_1, M); v.put(V3Signal.D3_2, M); v.put(V3Signal.D3_3, M);
        check(X1, v, "72.5", "92.5", 3, 4, V3Decision.HIGH, true);
        Result n = DC.assess(v);
        assertEquals(87.5, n.confidence(), 0.0);
        assertEquals("RISK_UNCERTAIN", n.decisionCategory());
        assertEquals(V3Decision.INVESTIGATE, n.decision());
        assertTrue(n.evidenceGap());
        assertFalse(n.lowConfidence());
    }

    /**
     * V2-14 as written in the proposal (D1.1, D2.1, D5.1 = M; others S0). Under the proposal's own per-input quality rule
     * (section 4: MISSING only if EVERY applicable member is M; a mix of known and M members is PARTIAL) the three inputs
     * A, M and O are PARTIAL, so confidence = (5 + 3 x 0.5) / 8 = 81.25 and D-c gives RISK_UNCERTAIN, not the
     * LOW_CONFIDENCE / 62.5 stated in table 9.1. The rule text governs (implemented reading; listed in the handoff).
     * The mapped decision (INVESTIGATE, gap) is the same either way.
     */
    @Test void v2_14_asWrittenFollowsTheQualityRule() {
        EnumMap<V3Signal, SignalCell> v = with(V3Signal.D1_1, M, V3Signal.D2_1, M, V3Signal.D5_1, M);
        check(X1, v, "0", "33.125", 0, 1, V3Decision.INVESTIGATE, true);
        Result n = DC.assess(v);
        assertEquals(EvidenceQuality.PARTIAL, n.quality().get(Input.A));
        assertEquals(EvidenceQuality.PARTIAL, n.quality().get(Input.M));
        assertEquals(EvidenceQuality.PARTIAL, n.quality().get(Input.O));
        assertEquals(81.25, n.confidence(), 0.0);
        assertEquals("RISK_UNCERTAIN", n.decisionCategory());
        assertEquals(V3Decision.INVESTIGATE, n.decision());
        assertTrue(n.evidenceGap());
        assertFalse(n.lowConfidence());
    }

    /** The low-confidence path V2-14 intends: A, M and O fully missing (every member M) -> confidence 62.5. */
    @Test void v2_14b_threeFullyMissingInputsGiveLowConfidence() {
        EnumMap<V3Signal, SignalCell> v = zeros();
        for (V3Signal sg : List.of(V3Signal.D1_1, V3Signal.D1_2, V3Signal.D1_3, V3Signal.D2_1, V3Signal.D2_2, V3Signal.D2_3, V3Signal.D4_3,
                V3Signal.D5_1, V3Signal.D5_2, V3Signal.D5_3)) v.put(sg, M);
        Result n = DC.assess(v);
        assertEquals(62.5, n.confidence(), 0.0);
        assertEquals("LOW_CONFIDENCE", n.decisionCategory());
        assertEquals(V3Decision.INVESTIGATE, n.decision());
        assertTrue(n.evidenceGap());
        assertTrue(n.lowConfidence());
        assertEquals("33.125", Result.exact(n.exactHigh3200()));
    }

    /** D-c with no missing evidence equals D-a (the native category is the level). */
    @Test void nativePolicyOnPointVectorsEqualsShared() {
        for (V3Scenario sc : new V3DatasetLoader().loadDefault())
            for (V3Arm arm : V3Arm.values()) {
                Map<V3Signal, SignalCell> point = new EnumMap<>(V3Signal.class);
                sc.vector(arm).forEach((k, c) -> point.put(k, c.isApplicable() ? SignalCell.supported(c.high()) : c));
                assertEquals(X1.assess(point).outcome(), DC.assess(point).outcome());
            }
    }

    /**
     * V2-15: when every input is a point or exactly [0, 100], I1 equals the native calculate() bounds in category and
     * exact value; the reported two-decimal value can differ by 0.01 at a half-cent tie (floating-point order).
     */
    @Test void v2_15_intervalBoundsEqualNativeCall() {
        Random rnd = new Random(15);
        int[] anchors = {0, 25, 50, 75, 100};
        RiskCalculatorV2 calc = new RiskCalculatorV2();
        for (int trial = 0; trial < 5000; trial++) {
            EnumMap<V3Signal, SignalCell> v = zeros();
            Evidence e = new Evidence();
            for (Input in : Input.values()) {
                boolean missing = rnd.nextInt(3) == 0;
                int max = 0;
                for (V3Signal sg : V2CrosswalkModel.members(Crosswalk.X1, in)) {
                    if (missing) v.put(sg, M);
                    else { int x = anchors[rnd.nextInt(5)]; v.put(sg, s(x)); max = Math.max(max, x); }
                }
                setNative(e, in, missing ? null : (double) max);
            }
            RiskCalculationV2 nat = calc.calculate(e);
            Result r = X1.assess(v);
            assertSameBound(nat.riskMin(), r.riskLow(), r.exactLow3200(), trial);
            assertSameBound(nat.riskMax(), r.riskHigh(), r.exactHigh3200(), trial);
            if (nat.riskMin() != r.riskLow() || nat.riskMax() != r.riskHigh()) halfCentTies++;
        }
        assertTrue(halfCentTies > 0, "the property test should meet at least one half-cent tie");
    }

    private int halfCentTies;

    /**
     * Equal category always; equal two-decimal value except at a half-cent tie (exact value x 1000 ending in 5), where
     * the calculator's Math.round depends on floating-point summation order and the two calls may differ by 0.01.
     */
    private static void assertSameBound(double nat, double i1, long exact3200, int trial) {
        assertEquals(V2CrosswalkModel.categoryLevel(nat), V2CrosswalkModel.categoryLevel(i1), "category, trial " + trial);
        assertEquals(V2CrosswalkModel.exactLevel(exact3200), V2CrosswalkModel.categoryLevel(i1), "exact category, trial " + trial);
        if (nat != i1) {
            assertEquals(0.01, Math.abs(nat - i1), 1e-9, "trial " + trial);
            assertEquals(0, (exact3200 * 1000) % 3200, "the exact value has at most three decimals, trial " + trial);
            long thousandths = exact3200 * 1000 / 3200;
            assertEquals(5, thousandths % 10, "difference only at a half-cent tie, trial " + trial);
        }
    }

    /** V2-16: on 25-point inputs, the category of the two-decimal value equals the category of the exact value. */
    @Test void v2_16_roundingNeverMovesACategory() {
        Random rnd = new Random(16);
        int[] anchors = {0, 25, 50, 75, 100};
        for (int trial = 0; trial < 20000; trial++) {
            EnumMap<V3Signal, SignalCell> v = zeros();
            for (V3Signal sg : V3Signal.values()) {
                int k = rnd.nextInt(8);
                if (k == 0) v.put(sg, M);
                else if (k == 1) { int lo = anchors[rnd.nextInt(5)]; v.put(sg, SignalCell.range(lo, Math.max(lo, anchors[rnd.nextInt(5)]))); }
                else if (k == 2) v.put(sg, SignalCell.notApplicable());
                else if (k == 3) v.put(sg, SignalCell.assumed());
                else v.put(sg, s(anchors[rnd.nextInt(5)]));
            }
            for (V2CrosswalkModel m : List.of(X1, X2)) {
                Result r = m.assess(v);   // assess() throws if the categories disagree
                assertEquals(V2CrosswalkModel.exactLevel(r.exactLow3200()), V2CrosswalkModel.categoryLevel(r.riskLow()));
                assertEquals(V2CrosswalkModel.exactLevel(r.exactHigh3200()), V2CrosswalkModel.categoryLevel(r.riskHigh()));
            }
        }
    }

    /** The local cut-points equal DecisionEngineV2's own categories. */
    @Test void cutPointsMatchDecisionEngineV2() {
        DecisionEngineV2 d = new DecisionEngineV2();
        for (double x : new double[]{0, 19.99, 20, 39.99, 40, 59.99, 60, 79.99, 80, 100}) {
            RiskCalculationV2 c = new RiskCalculationV2(null, null, null, x, x, x, List.of());
            assertEquals(V2CrosswalkModel.CATEGORIES[V2CrosswalkModel.categoryLevel(x)], d.decide(c, 100).decisionCategory(), "risk " + x);
        }
    }

    @Test void crosswalksArePartitionsAndWeightsSumTo3200() {
        int sum = 0;
        for (Input in : Input.values()) sum += in.weight3200();
        assertEquals(3200, sum);
        for (Crosswalk x : Crosswalk.values()) {
            List<V3Signal> all = new ArrayList<>();
            for (Input in : Input.values()) all.addAll(V2CrosswalkModel.members(x, in));
            assertEquals(17, all.size());
            assertEquals(EnumSet.allOf(V3Signal.class), EnumSet.copyOf(all));
        }
        assertEquals(List.of(V3Signal.D4_1, V3Signal.D4_3), V2CrosswalkModel.members(Crosswalk.X2, Input.P));
        assertEquals("v2 crosswalk=X1 policy=SHARED(D-a)", X1.describe());
        assertEquals("v2 crosswalk=X1 policy=NATIVE(D-c)", DC.describe());
    }

    /** Rank key and worst-case view (proposal 3.2). */
    @Test void rankKeyAndWorstCaseView() {
        Result r = X1.assess(with(V3Signal.D3_1, M));
        assertArrayEquals(new double[]{1, 0, 20, 0}, r.outcome().rankKey());
        assertEquals(V3Decision.MONITOR_REMEDIATE, r.worstCaseDecision());
    }

    private static void setNative(Evidence e, Input in, Double v) {
        EvidenceQuality q = v == null ? EvidenceQuality.MISSING : EvidenceQuality.COMPLETE;
        switch (in) {
            case A -> { e.setAuthentication(v); e.setAuthenticationQuality(q); }
            case B -> { e.setBehavior(v); e.setBehaviorQuality(q); }
            case M -> { e.setMisconfiguration(v); e.setMisconfigurationQuality(q); }
            case P -> { e.setPrivilegeLevel(v); e.setPrivilegeQuality(q); }
            case S -> { e.setSensitiveAccess(v); e.setSensitiveAccessQuality(q); }
            case O -> { e.setObservedExposure(v); e.setObservedExposureQuality(q); }
            case R -> { e.setResourceCriticality(v); e.setResourceCriticalityQuality(q); }
            case AS -> { e.setAssetSensitivity(v); e.setAssetSensitivityQuality(q); }
        }
    }
}
