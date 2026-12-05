package com.nhi.experiment.experiments.mse;

import com.nhi.experiment.data.NhimgCardLoader;
import com.nhi.experiment.data.V3Arm;
import com.nhi.experiment.data.V3DatasetLoader;
import com.nhi.experiment.data.V3Scenario;
import com.nhi.experiment.experiments.perturbation.CoverageRules;
import com.nhi.experiment.experiments.runners.CoverageCompletionRunner;
import com.nhi.experiment.experiments.runners.ThreeModelRunner;
import com.nhi.experiment.models.common.ModelOutcome;
import com.nhi.experiment.models.common.SignalCell;
import com.nhi.experiment.models.common.V3Decision;
import com.nhi.experiment.models.common.V3Signal;
import com.nhi.experiment.models.guidebased.NhimgConfig;
import com.nhi.experiment.models.guidebased.NhimgModel;
import com.nhi.experiment.models.privilegeonly.PrivilegeOnlyBaseline;
import com.nhi.experiment.models.v2.V2CrosswalkModel;
import com.nhi.experiment.models.v3.V3RiskModel;
import com.nhi.experiment.models.weightedaverage.WeightedAverageModel;
import com.nhi.experiment.models.worstcase.WorstCaseBaseline;
import com.nhi.experiment.experiments.mse.MseAnalysis.*;
import com.nhi.experiment.models.guidebased.NhimgCodes.*;
import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.function.Function;

import static com.nhi.experiment.models.v2.V2CrosswalkModelTest.*;
import static org.junit.jupiter.api.Assertions.*;

/** Verification of the generalised MSE (coverage-completion-proposal.md section 6 and 9.3). */
class MseAnalysisTest {

    private static final List<V3Scenario> SCENARIOS = new V3DatasetLoader().loadDefault();
    private static final Map<String, Card> CARDS = new TreeMap<>(new NhimgCardLoader().loadDefault().cards());
    private static final V3RiskModel V3 = new V3RiskModel();
    private static final V2CrosswalkModel V2 = new V2CrosswalkModel();
    private static final Function<Map<V3Signal, SignalCell>, ModelOutcome> V2F = v -> V2.assess(v).outcome();
    private static final Function<Map<V3Signal, SignalCell>, ModelOutcome> B1F = v -> new PrivilegeOnlyBaseline().assess(v).outcome();
    private static final WorstCaseBaseline B3 = new WorstCaseBaseline(V3);
    private static final Function<Map<V3Signal, SignalCell>, ModelOutcome> B3F = v -> B3.assess(v, WorstCaseBaseline.Variant.B3).outcome();

    private static SortedMap<String, Map<V3Signal, SignalCell>> vectors(V3Arm arm) {
        SortedMap<String, Map<V3Signal, SignalCell>> m = new TreeMap<>();
        for (V3Scenario s : SCENARIOS) m.put(s.scenarioId(), s.vector(arm));
        return m;
    }

    private static CardResult sig(Map<V3Signal, SignalCell> v, Function<Map<V3Signal, SignalCell>, ModelOutcome> f, Target t, Rule r) {
        return MseAnalysis.search("X", v, f, MseAnalysis.SIGNALS, t, r);
    }

    /** MSE-V2-1: exact category, evidence only: size 10, two minimum sets (M with P, or M with As, dropped). */
    @Test void mseV2_1() {
        CardResult r = sig(with(V3Signal.D3_1, s(100)), V2F, Target.EXACT_CATEGORY, Rule.EVIDENCE_ONLY);
        assertEquals(1, r.baselineLevel());
        assertEquals(10, r.minimumSize());
        assertEquals(List.of(
                List.of("D1.1", "D1.2", "D1.3", "D3.1", "D4.1", "D4.2", "D5.1", "D5.2", "D5.3", "D6.1"),
                List.of("D1.1", "D1.2", "D1.3", "D3.1", "D4.2", "D5.1", "D5.2", "D5.3", "D6.1", "D6.2")), r.sets());
        assertEquals(Set.of("D1.1", "D1.2", "D1.3", "D3.1", "D4.2", "D5.1", "D5.2", "D5.3", "D6.1"), r.essential());
        assertTrue(r.appearing().containsAll(Set.of("D4.1", "D6.2")));
        assertEquals(11, r.appearing().size());
        // dropped M with P: high 38.75; M with As: 37.5
        Map<V3Signal, SignalCell> a = MseAnalysis.SIGNALS.keep(with(V3Signal.D3_1, s(100)), r.sets().get(0), Rule.EVIDENCE_ONLY);
        assertEquals("37.5", V2CrosswalkModel.Result.exact(V2.assess(a).exactHigh3200()));
        Map<V3Signal, SignalCell> b = MseAnalysis.SIGNALS.keep(with(V3Signal.D3_1, s(100)), r.sets().get(1), Rule.EVIDENCE_ONLY);
        assertEquals("38.75", V2CrosswalkModel.Result.exact(V2.assess(b).exactHigh3200()));
    }

    @Test void mseV2_2() {
        CardResult r = sig(with(V3Signal.D3_1, s(100)), V2F, Target.PRIORITY_FLOOR, Rule.EVIDENCE_ONLY);
        assertEquals(1, r.minimumSize());
        assertEquals(List.of(List.of("D3.1")), r.sets());
    }

    @Test void mseB1() {
        EnumMap<V3Signal, SignalCell> v = with(V3Signal.D4_1, s(50), V3Signal.D4_2, s(25));
        CardResult exact = sig(v, B1F, Target.EXACT_CATEGORY, Rule.EVIDENCE_ONLY);
        assertEquals(3, exact.minimumSize());
        assertEquals(List.of(List.of("D4.1", "D4.2", "D4.3")), exact.sets());
        CardResult floor = sig(v, B1F, Target.PRIORITY_FLOOR, Rule.EVIDENCE_ONLY);
        assertEquals(1, floor.minimumSize());
        assertEquals(List.of(List.of("D4.1")), floor.sets());
    }

    /** MSE-B3-1: B3, priority floor, size 0 on every S01-S30 card without R11 (both arms, both rules). */
    @Test void mseB3_1_priorityFloorIsTrivial() {
        int n = 0;
        for (V3Arm arm : V3Arm.values())
            for (Map.Entry<String, Map<V3Signal, SignalCell>> e : vectors(arm).entrySet()) {
                if (V3.bounds(e.getValue()).r11Applied()) continue;
                for (Rule r : Rule.values()) {
                    CardResult c = sig(e.getValue(), B3F, Target.PRIORITY_FLOOR, r);
                    assertEquals(0, c.minimumSize(), e.getKey());
                    assertEquals(CardStatus.TRIVIAL, c.status());
                    n++;
                }
            }
        assertTrue(n > 80);
    }

    /** MSE-0: baseline level 0, priority floor: size 0 and trivial for every signal model. */
    @Test void mse0_levelZeroIsTrivial() {
        Function<Map<V3Signal, SignalCell>, ModelOutcome> v3f = v -> ThreeModelRunner.v3Outcome(V3.assess(v));
        Function<Map<V3Signal, SignalCell>, ModelOutcome> b2f = v -> new WeightedAverageModel().assess(v).outcome();
        int n = 0;
        for (Function<Map<V3Signal, SignalCell>, ModelOutcome> f : List.of(v3f, b2f, V2F, B1F, B3F))
            for (V3Arm arm : V3Arm.values())
                for (CardResult c : MseAnalysis.run(vectors(arm), f, MseAnalysis.SIGNALS, Target.PRIORITY_FLOOR, Rule.EVIDENCE_ONLY)) {
                    if (!c.eligible() || c.baselineLevel() != 0) continue;
                    assertEquals(0, c.minimumSize());
                    assertEquals(CardStatus.TRIVIAL, c.status());
                    n++;
                }
        assertTrue(n > 0);
        assertEquals(0, sig(zeros(), V2F, Target.PRIORITY_FLOOR, Rule.EVIDENCE_ONLY).minimumSize());
    }

    private static Card nCard() {
        EnumMap<Factor, FactorCode> f = new EnumMap<>(Factor.class);
        f.put(Factor.EXPOSURE, FactorCode.known(7));
        f.put(Factor.AGE, FactorCode.known(8));
        f.put(Factor.OWNERSHIP, FactorCode.known(8));
        f.put(Factor.USAGE, FactorCode.known(2));
        return new Card("N1", ImpactParts.of(Ctrl.YES, PartCode.known(7), PartCode.known(3), PartCode.known(9), PartCode.known(3)),
                f, Leak.NO, false, false, false);
    }

    /** N-MSE-1: primary, exact: size 5 {privilege, C, E, G, O}; U unnecessary because its U low (3) exceeds its code (2). */
    @Test void nMse1() {
        NhimgModel m = new NhimgModel();
        Card c = nCard();
        assertEquals(4, m.assess(c).low().level());
        assertEquals(25, m.assess(c).low().likelihoodSum());
        CardResult r = MseAnalysis.search("N1", c, CoverageRules.nhimgWithFlagRule(m, Map.of("N1", c)), MseAnalysis.NHIMG,
                Target.EXACT_CATEGORY, Rule.EVIDENCE_ONLY);
        assertEquals(5, r.minimumSize());
        assertEquals(List.of(List.of("exposure", "age", "ownership", "privilege", "C")), r.sets());
        Card dropU = MseAnalysis.NHIMG.keep(c, r.sets().getFirst(), Rule.EVIDENCE_ONLY);
        assertEquals(26, m.assess(dropU).low().likelihoodSum());
    }

    /** N-MSE-1b: N-S2 companion: size 6 (dropping U gives sum 23 < 24). */
    @Test void nMse1b() {
        NhimgModel m = new NhimgModel(NhimgConfig.nS2());
        Card c = nCard();
        CardResult r = MseAnalysis.search("N1", c, CoverageRules.nhimgWithFlagRule(m, Map.of("N1", c)), MseAnalysis.NHIMG,
                Target.EXACT_CATEGORY, Rule.EVIDENCE_ONLY);
        assertEquals(6, r.minimumSize());
        assertEquals(List.of(List.of("exposure", "age", "ownership", "usage", "privilege", "C")), r.sets());
        assertEquals(23, m.assess(c.withFactor(Factor.USAGE, FactorCode.unknown())).low().likelihoodSum());
    }

    /** N-MSE-2: dropping C only gives impact low 3 (Medium), level 3: not sufficient. */
    @Test void nMse2() {
        NhimgModel m = new NhimgModel();
        Card c = nCard().withImpact(nCard().impact().with(Part.C, PartCode.unknown()));
        NhimgModel.Assessment a = m.assess(c);
        assertEquals(3, a.low().impact());
        assertEquals(1, a.low().impactBand());
        assertEquals(3, a.low().level());
    }

    private static CardResult synthetic(String id, List<String> selectable, List<List<String>> sets) {
        return new CardResult(id, Target.EXACT_CATEGORY, Rule.EVIDENCE_ONLY, new ModelOutcome(1, 1, V3Decision.MONITOR_REMEDIATE, false,
                new double[]{1, 1}), selectable, sets.isEmpty() ? -1 : sets.getFirst().size(), sets);
    }

    /** MSE-AGG-1: rates per dimension; the trivial card is not in any N. */
    @Test void mseAgg1() {
        List<CardResult> res = List.of(
                synthetic("c1", List.of("D1.1", "D6.1"), List.of(List.of("D1.1", "D6.1"))),
                synthetic("c2", List.of("D1.1", "D1.2", "D2.1"), List.of(List.of("D1.1"), List.of("D2.1"))),
                synthetic("c3", List.of("D1.1", "D2.1"), List.of(List.of("D2.1"))),
                synthetic("c4", List.of("D1.1"), List.of(List.of())));
        assertEquals(CardStatus.TRIVIAL, res.get(3).status());
        List<Rate> rates = MseAnalysis.rates(res, List.of("D1", "D6"), MseAnalysis.SIGNALS::group);
        Rate d1 = rates.get(0), d6 = rates.get(1);
        assertEquals(3, d1.n());
        assertEquals(1, d1.essential());
        assertEquals(2, d1.appearing());
        assertEquals(1.0 / 3, d1.essentialRate(), 1e-12);
        assertEquals(1, d6.n());
        assertEquals(1, d6.essential());
        assertEquals(List.of("c2", "c3"), d6.zeroEvidenceIds());
        assertNull(d1.essentialCi());   // N < 8: counts only
    }

    /** MSE-AGG-2: a dimension can be essential while none of its signals is. */
    @Test void mseAgg2() {
        CardResult r = synthetic("c", List.of("D1.1", "D1.2", "D6.1"), List.of(List.of("D1.1", "D6.1"), List.of("D1.2", "D6.1")));
        assertEquals(Set.of("D6.1"), r.essential());
        assertEquals(Set.of("D1.1", "D6.1", "D1.2"), r.appearing());
        assertEquals(Set.of("D1", "D6"), r.essentialGroups(MseAnalysis.SIGNALS::group));
    }

    /** MSE-REG: v3 Arm 1 through the generalised engine equals V3MseAnalysis on all eligible cards and four definitions. */
    @Test void mseRegressionAgainstV3MseAnalysis() {
        V3MseAnalysis.Result old = new V3MseAnalysis(V3).run(SCENARIOS);
        Function<Map<V3Signal, SignalCell>, ModelOutcome> v3f = v -> ThreeModelRunner.v3Outcome(V3.assess(v));
        Map<String, List<CardResult>> neu = new HashMap<>();
        for (Target t : Target.values())
            for (Rule r : Rule.values())
                neu.put(t + "|" + r, MseAnalysis.run(vectors(V3Arm.ARM1), v3f, MseAnalysis.SIGNALS, t, r));
        assertEquals(14, old.eligibleScenarios().size());
        assertEquals(old.eligibleScenarios(), neu.get("PRIORITY_FLOOR|EVIDENCE_ONLY").stream().filter(CardResult::eligible).map(CardResult::id).toList());
        assertEquals(56, old.results().size()); // 15 cards x 4 definitions (2026-12-05 behavior recode; previously 16 x 4)
        for (V3MseAnalysis.ScenarioResult o : old.results()) {
            Target t = o.definition().exact() ? Target.EXACT_CATEGORY : Target.PRIORITY_FLOOR;
            Rule r = o.definition().assumptionInclusive() ? Rule.ASSUMPTION_INCLUSIVE : Rule.EVIDENCE_ONLY;
            CardResult n = neu.get(t + "|" + r).stream().filter(c -> c.id().equals(o.scenarioId())).findFirst().orElseThrow();
            assertTrue(CoverageCompletionRunner.sameAsV3(o, n), o.scenarioId() + " " + o.definition());
        }
    }

    /** Ranges count as evidence: a kept R cell keeps its range. */
    @Test void keptRangeKeepsItsRange() {
        EnumMap<V3Signal, SignalCell> v = with(V3Signal.D4_3, SignalCell.range(25, 100), V3Signal.D1_1, SignalCell.assumed());
        Map<V3Signal, SignalCell> k = MseAnalysis.SIGNALS.keep(v, List.of("D4.3"), Rule.EVIDENCE_ONLY);
        assertEquals(SignalCell.range(25, 100), k.get(V3Signal.D4_3));
        assertEquals(SignalCell.missing(), k.get(V3Signal.D1_1));            // A -> M under evidence only
        assertEquals(SignalCell.missing(), k.get(V3Signal.D2_1));            // dropped S0 -> M
        Map<V3Signal, SignalCell> ai = MseAnalysis.SIGNALS.keep(v, List.of("D1.1"), Rule.ASSUMPTION_INCLUSIVE);
        assertEquals(SignalCell.assumed(), ai.get(V3Signal.D1_1));
        assertEquals(SignalCell.missing(), ai.get(V3Signal.D4_3));
    }

    @Test void bootstrapIsSeededAndBounded() {
        List<Boolean> flags = new ArrayList<>();
        for (int i = 0; i < 10; i++) flags.add(i < 3);
        double[] a = MseAnalysis.bootstrap(flags), b = MseAnalysis.bootstrap(flags);
        assertArrayEquals(a, b);
        assertTrue(a[0] >= 0 && a[0] <= 0.3 && a[1] >= 0.3 && a[1] <= 1);
        assertEquals(2.5, MseAnalysis.percentile(new double[]{1, 2, 3, 4}, 0.5), 1e-12);
    }
}
