package com.nhi.experiment.models;

import com.nhi.experiment.data.V3Arm;
import com.nhi.experiment.data.V3DatasetLoader;
import com.nhi.experiment.data.V3Scenario;
import com.nhi.experiment.models.common.Provenance;
import com.nhi.experiment.models.common.RangeDecision;
import com.nhi.experiment.models.common.SignalCell;
import com.nhi.experiment.models.common.V3Decision;
import com.nhi.experiment.models.common.V3Signal;
import com.nhi.experiment.models.privilegeonly.PrivilegeOnlyBaseline;
import com.nhi.experiment.models.v3.V3Assessment;
import com.nhi.experiment.models.v3.V3RiskModel;
import com.nhi.experiment.models.weightedaverage.WeightedAverageModel;
import com.nhi.experiment.models.worstcase.WorstCaseBaseline;
import com.nhi.experiment.models.weightedaverage.WeightedAverageModel.Fraction;
import com.nhi.experiment.models.weightedaverage.WeightedAverageModel.Weights;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/** Verification of B1, the weighted-average model (B2) and B3 against baselines.md, with hand-worked cases. */
class BaselinesTest {

    private static final List<V3Scenario> SCENARIOS = new V3DatasetLoader().loadDefault();

    private static EnumMap<V3Signal, SignalCell> allZero() {
        EnumMap<V3Signal, SignalCell> v = new EnumMap<>(V3Signal.class);
        for (V3Signal s : V3Signal.values()) v.put(s, SignalCell.supportedZero());
        return v;
    }

    // ---------------------------------------------------------------- B1

    /** baselines.md implementation request (a): D4.1 = 50, D4.3 = M -> low 2, high 4. */
    @Test void b1RequestedCase() {
        var v = allZero();
        v.put(V3Signal.D4_1, SignalCell.supported(50));
        v.put(V3Signal.D4_3, SignalCell.missing());
        var r = new PrivilegeOnlyBaseline().assess(v);
        assertEquals(2, r.lowLevel());
        assertEquals(4, r.highLevel());
        assertTrue(r.evidenceGap());
        assertEquals(V3Decision.INVESTIGATE, r.decision());
    }

    @Test void b1UsesD43UncappedIgnoresOtherDimensionsAndNa() {
        var v = allZero();
        v.put(V3Signal.D4_3, SignalCell.supported(100));     // uncapped: level 4
        v.put(V3Signal.D5_2, SignalCell.supported(100));     // ignored
        v.put(V3Signal.D6_1, SignalCell.missing());          // ignored
        var r = new PrivilegeOnlyBaseline().assess(v);
        assertEquals(4, r.lowLevel());
        assertEquals(V3Decision.CRITICAL, r.decision());
        var na = allZero();
        na.put(V3Signal.D4_1, SignalCell.notApplicable());
        na.put(V3Signal.D4_2, SignalCell.notApplicable());
        na.put(V3Signal.D4_3, SignalCell.notApplicable());
        assertEquals(0, new PrivilegeOnlyBaseline().assess(na).highScore());
    }

    // ---------------------------------------------------------------- B2

    /**
     * baselines.md request (b): one signal at 100, the rest 0. Equal dimension weights: the dimension mean
     * is 100/n_k (n = 3 for D1, D2, D3, D4, D5; 2 for D6), so T = 100/(6 n_k) = 5.56 or 8.33 -> level 0.
     * This is the predicted dilution of a single severe signal.
     */
    @Test void b2OneSignalAt100IsDiluted() {
        WeightedAverageModel m = new WeightedAverageModel();
        for (V3Signal s : V3Signal.values()) {
            var v = allZero();
            v.put(s, SignalCell.supported(100));
            var r = m.assess(v);
            long n = Arrays.stream(V3Signal.values()).filter(x -> x.dimension().equals(s.dimension())).count();
            assertEquals(new Fraction(100, 6 * n), r.totalLow(), s.id());
            assertEquals(0, r.lowLevel(), s.id());
            assertEquals(V3Decision.LOW, r.decision(), s.id());
        }
    }

    /** Cut-points are exact and round half up: T = 12.5 -> level 1; T = 75/... */
    @Test void b2CutPointsRoundHalfUp() {
        WeightedAverageModel m = new WeightedAverageModel();
        var v = allZero();
        v.put(V3Signal.D1_1, SignalCell.supported(75));
        v.put(V3Signal.D1_2, SignalCell.supported(75));
        v.put(V3Signal.D1_3, SignalCell.supported(75));           // D1 = 75, T = 75/6 = 12.5
        var r = m.assess(v);
        assertEquals(new Fraction(25, 2), r.totalLow());
        assertEquals(1, r.lowLevel());
        assertEquals(0, WeightedAverageModel.level(new Fraction(1249, 100)));
        assertEquals(2, WeightedAverageModel.level(new Fraction(75, 2)));     // 37.5
        assertEquals(4, WeightedAverageModel.level(new Fraction(175, 2)));    // 87.5
        assertEquals(4, WeightedAverageModel.level(Fraction.of(100)));
        assertEquals(3, WeightedAverageModel.level(new Fraction(8749, 100)));
    }

    @Test void b2AllFiftyGivesModerateAndNaDimensionIsDropped() {
        WeightedAverageModel m = new WeightedAverageModel();
        var v = new EnumMap<V3Signal, SignalCell>(V3Signal.class);
        for (V3Signal s : V3Signal.values()) v.put(s, SignalCell.supported(50));
        assertEquals(2, m.assess(v).lowLevel());
        // D3 all NA -> dropped; D6.1 = 100, everything else 0: T = (0+0+0+50+0)/5 = 10 -> level 0
        var w = allZero();
        for (V3Signal s : List.of(V3Signal.D3_1, V3Signal.D3_2, V3Signal.D3_3)) w.put(s, SignalCell.notApplicable());
        w.put(V3Signal.D6_1, SignalCell.supported(100));
        assertEquals(Fraction.of(10), m.assess(w).totalLow());
    }

    @Test void b2MissingGivesRangeAndNoR11() {
        WeightedAverageModel m = new WeightedAverageModel();
        var v = allZero();
        v.put(V3Signal.D6_1, SignalCell.missing());
        v.put(V3Signal.D6_2, SignalCell.missing());               // D6 low 0, high 100 -> T high 100/6 = 16.67 -> 1
        var r = m.assess(v);
        assertEquals(0, r.lowLevel());
        assertEquals(1, r.highLevel());
        assertTrue(r.evidenceGap());
        assertEquals(V3Decision.INVESTIGATE, r.decision());
    }

    @Test void b2WeightVariantsHandCases() {
        var v = allZero();
        v.put(V3Signal.D6_1, SignalCell.supported(100));
        v.put(V3Signal.D6_2, SignalCell.supported(100));
        // (a): likelihood group mean 0; impact group = (D4 0 + D6 100)/2 = 50; T = 25 -> level 1
        assertEquals(Fraction.of(25), new WeightedAverageModel(Weights.LIKELIHOOD_IMPACT_50_50).assess(v).totalLow());
        assertEquals(1, new WeightedAverageModel(Weights.LIKELIHOOD_IMPACT_50_50).assess(v).lowLevel());
        // (b): 200/17 = 11.76 -> level 0
        assertEquals(new Fraction(200, 17), new WeightedAverageModel(Weights.PER_SIGNAL).assess(v).totalLow());
        assertEquals(0, new WeightedAverageModel(Weights.PER_SIGNAL).assess(v).lowLevel());
        // primary: D6 = 100, T = 100/6 -> level 1
        assertEquals(new Fraction(50, 3), new WeightedAverageModel().assess(v).totalLow());
    }

    /** Independent check of T on the real data: recompute with doubles from the raw cells. */
    @Test void b2MatchesDirectDoubleComputationOnAllScenarioArms() {
        WeightedAverageModel m = new WeightedAverageModel();
        for (V3Scenario s : SCENARIOS) {
            for (V3Arm arm : V3Arm.values()) {
                Map<V3Signal, SignalCell> v = s.vector(arm);
                for (boolean high : new boolean[]{false, true}) {
                    Map<String, double[]> dims = new TreeMap<>();
                    for (V3Signal sig : V3Signal.values()) {
                        SignalCell c = v.get(sig);
                        if (c.provenance() == Provenance.NA) continue;
                        double[] a = dims.computeIfAbsent(sig.dimension(), k -> new double[2]);
                        a[0] += high ? c.high() : c.low();
                        a[1]++;
                    }
                    double t = dims.values().stream().mapToDouble(a -> a[0] / a[1]).average().orElseThrow();
                    var r = m.assess(v);
                    assertEquals(t, (high ? r.totalHigh() : r.totalLow()).doubleValue(), 1e-9, s.scenarioId() + " " + arm);
                    int lvl = (int) Math.min(4, Math.floor(t / 25 + 0.5 + 1e-9));
                    assertEquals(lvl, high ? r.highLevel() : r.lowLevel(), s.scenarioId() + " " + arm);
                }
            }
        }
    }

    // ---------------------------------------------------------------- B3

    /** baselines.md request (c): B3 equals the v3 high half for all 60 scenario-arms. */
    @Test void b3EqualsV3HighHalfOnAll60() {
        V3RiskModel v3 = new V3RiskModel();
        WorstCaseBaseline b3 = new WorstCaseBaseline(v3);
        int n = 0;
        for (V3Scenario s : SCENARIOS) {
            for (V3Arm arm : V3Arm.values()) {
                V3Assessment a = v3.assess(s.vector(arm));
                var r = b3.assess(s.vector(arm), WorstCaseBaseline.Variant.B3);
                assertEquals(a.riskHigh(), r.pointAssessment().riskHigh(), s.scenarioId() + " " + arm);
                assertEquals(a.likelihoodHigh(), r.pointAssessment().likelihoodHigh());
                assertEquals(a.impactHigh(), r.pointAssessment().impactHigh());
                assertEquals(V3Decision.forLevel(a.riskHigh()), r.decision());
                assertEquals(a.r11Applied(), r.r11Applied());
                assertFalse(r.outcome().evidenceGap());
                var ra = b3.assess(s.vector(arm), WorstCaseBaseline.Variant.B3_A);
                assertTrue(ra.level() >= r.level(), "B3-A never below B3");
                n++;
            }
        }
        assertEquals(60, n);
    }

    /** D-008 reference figure (Q11): worst case rates 27/30 High or above. Confirmed for Arm 1 with B3 (A stays 0). */
    @Test void b3HighOrAboveCountsQ11() {
        WorstCaseBaseline b3 = new WorstCaseBaseline();
        Map<String, Integer> counts = new TreeMap<>();
        for (WorstCaseBaseline.Variant variant : WorstCaseBaseline.Variant.values())
            for (V3Arm arm : V3Arm.values())
                counts.put(variant + " " + arm, (int) SCENARIOS.stream().filter(s -> b3.assess(s.vector(arm), variant).level() >= 3).count());
        assertEquals(28, counts.get("B3 ARM1")); // 27 before the 2026-12-05 behavior recode (S24 now HIGH)
        assertEquals(29, counts.get("B3 ARM2")); // 28 before the 2026-12-05 behavior recode
        assertEquals(30, counts.get("B3_A ARM1"));
        assertEquals(30, counts.get("B3_A ARM2"));
    }

    @Test void b3FloorOnlyHighKeepsReviewText() {
        // impact High (D4.1 75, D6.1 75), likelihood Very low -> floor-only High -> "Review now" text
        var v = allZero();
        v.put(V3Signal.D4_1, SignalCell.supported(75));
        v.put(V3Signal.D6_1, SignalCell.supported(75));
        var r = new WorstCaseBaseline().assess(v, WorstCaseBaseline.Variant.B3);
        assertEquals(3, r.level());
        assertTrue(r.actionText().startsWith("Review now"));
    }

    // ---------------------------------------------------------------- shared policy

    @Test void rangeDecisionPolicy() {
        assertEquals(V3Decision.LOW, RangeDecision.decide(0, 0));
        assertEquals(V3Decision.MONITOR_REMEDIATE, RangeDecision.decide(1, 1));
        assertEquals(V3Decision.INVESTIGATE, RangeDecision.decide(0, 1));
        assertEquals(V3Decision.INVESTIGATE, RangeDecision.decide(1, 4));
        assertEquals(V3Decision.HIGH, RangeDecision.decide(3, 4));
        assertEquals(V3Decision.CRITICAL, RangeDecision.decide(4, 4));
    }
}
