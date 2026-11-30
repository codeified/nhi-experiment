package com.nhi.experiment.experiments.report5protocol;

import com.nhi.experiment.data.V3Arm;
import com.nhi.experiment.data.V3DatasetLoader;
import com.nhi.experiment.data.V3Scenario;
import com.nhi.experiment.experiments.mse.MseAnalysis;
import com.nhi.experiment.experiments.mse.MseAnalysis.CardResult;
import com.nhi.experiment.experiments.mse.MseAnalysis.CardStatus;
import com.nhi.experiment.experiments.mse.MseAnalysis.Rule;
import com.nhi.experiment.experiments.mse.MseAnalysis.Target;
import com.nhi.experiment.experiments.perturbation.CoverageRules;
import com.nhi.experiment.experiments.perturbation.PerturbationProtocol;
import com.nhi.experiment.experiments.perturbation.PerturbationProtocol.Row;
import com.nhi.experiment.experiments.report5protocol.V2RefOnV3Inputs.Policy;
import com.nhi.experiment.models.common.ModelOutcome;
import com.nhi.experiment.models.common.SignalCell;
import com.nhi.experiment.models.common.V3Signal;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.*;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verification of the v2 (reference) MSE and assumed-normal-to-missing runs on the v3 inputs (exploratory, post hoc;
 * DECISIONS.md 2026-11-29). Hand-worked cases use the 5x5 matrix with row = likelihood index (score / 25) and column =
 * consequence index: M[2][3] = HIGH (3), M[4][3] = CRITICAL (4), M[2][4] = HIGH (3).
 */
class V2RefMseAndAssumedNormalTest {

    static List<V3Scenario> SCENARIOS;
    static V2RefMseAndAssumedNormal.Output OUT;

    @BeforeAll static void load() {
        SCENARIOS = new V3DatasetLoader().load(Path.of("docs", "nhi-v3-reference", "data", "scenarios_v3_signals_v2.json"));
        OUT = V2RefMseAndAssumedNormal.run(SCENARIOS);
    }

    /** All assumed; D4.1 = 50 (L idx 2), D6.1 = 75 (C idx 3), D6.2 = 25, D2.1 = 25, D4.3 = 100 evidenced (never read by v2). */
    private static Map<V3Signal, SignalCell> card() {
        EnumMap<V3Signal, SignalCell> m = new EnumMap<>(V3Signal.class);
        for (V3Signal s : V3Signal.values()) m.put(s, SignalCell.assumed());
        m.put(V3Signal.D4_1, SignalCell.supported(50));
        m.put(V3Signal.D6_1, SignalCell.supported(75));
        m.put(V3Signal.D6_2, SignalCell.supported(25));
        m.put(V3Signal.D2_1, SignalCell.supported(25));
        m.put(V3Signal.D4_3, SignalCell.supported(100));
        return m;
    }

    private static final Function<Map<V3Signal, SignalCell>, ModelOutcome> F = v -> V2RefOnV3Inputs.outcome(v, Policy.SHARED);

    @Test void handWorkedFloorNeedsLikelihoodAndConsequenceCells() {
        TreeMap<String, Map<V3Signal, SignalCell>> in = new TreeMap<>(Map.of("H", card()));
        CardResult r = MseAnalysis.run(in, F, MseAnalysis.SIGNALS, Target.PRIORITY_FLOOR, Rule.EVIDENCE_ONLY).get(0);
        assertEquals(3, r.baselineLevel());
        assertEquals(CardStatus.SOLVED, r.status());
        assertEquals(2, r.minimumSize());
        assertEquals(List.of(List.of("D2.1", "D4.1", "D6.1", "D6.2", "D4.3").stream().filter(u -> u.equals("D4.1") || u.equals("D6.1")).toList()), r.sets());
        assertEquals(Set.of("D4.1", "D6.1"), r.essential());
    }

    @Test void d43IsSelectableButNeverInAMinimumSetBecauseV2DoesNotReadIt() {
        TreeMap<String, Map<V3Signal, SignalCell>> in = new TreeMap<>(Map.of("H", card()));
        for (Target t : Target.values()) {
            CardResult r = MseAnalysis.run(in, F, MseAnalysis.SIGNALS, t, Rule.EVIDENCE_ONLY).get(0);
            assertTrue(r.selectable().contains("D4.3"));
            assertFalse(r.appearing().contains("D4.3"));
        }
    }

    @Test void handWorkedExactCategoryEvidenceOnlyIsNotAchievableBecauseAssumedCellsBecomeMissing() {
        // Evidence only turns every A cell into M, so the likelihood range is 50..100 and the high end is M[4][3] = 4 whatever is kept.
        TreeMap<String, Map<V3Signal, SignalCell>> in = new TreeMap<>(Map.of("H", card()));
        CardResult r = MseAnalysis.run(in, F, MseAnalysis.SIGNALS, Target.EXACT_CATEGORY, Rule.EVIDENCE_ONLY).get(0);
        assertEquals(CardStatus.NOT_ACHIEVABLE, r.status());
    }

    @Test void handWorkedExactCategoryAssumptionInclusiveKeepsEveryLikelihoodCellAndD61() {
        // Keep 12 A likelihood cells (D1.x, D2.2, D2.3, D3.x, D4.2, D5.x) and the S cells D2.1, D4.1, D6.1: size 15.
        // D6.2 (C stays 75..100, M[2][4] = HIGH) and D4.3 (not read) can be dropped.
        TreeMap<String, Map<V3Signal, SignalCell>> in = new TreeMap<>(Map.of("H", card()));
        CardResult r = MseAnalysis.run(in, F, MseAnalysis.SIGNALS, Target.EXACT_CATEGORY, Rule.ASSUMPTION_INCLUSIVE).get(0);
        assertEquals(15, r.minimumSize());
        assertEquals(1, r.sets().size());
        assertFalse(r.sets().get(0).contains("D6.2"));
        assertFalse(r.sets().get(0).contains("D4.3"));
    }

    @Test void assumedNormalRowsAreNotSelectableEvidenceOnlyButAreSelectableWhenAssumptionInclusive() {
        TreeMap<String, Map<V3Signal, SignalCell>> in = new TreeMap<>(Map.of("H", card()));
        CardResult e = MseAnalysis.run(in, F, MseAnalysis.SIGNALS, Target.PRIORITY_FLOOR, Rule.EVIDENCE_ONLY).get(0);
        CardResult a = MseAnalysis.run(in, F, MseAnalysis.SIGNALS, Target.PRIORITY_FLOOR, Rule.ASSUMPTION_INCLUSIVE).get(0);
        assertEquals(List.of("D2.1", "D4.1", "D4.3", "D6.1", "D6.2"), e.selectable());
        assertEquals(17, a.selectable().size());
        assertEquals(2, a.minimumSize());
    }

    @Test void handWorkedAssumedNormalToMissingOnOneCard() {
        Map<V3Signal, SignalCell> v = new EnumMap<>(V3Signal.class);
        for (V3Signal s : V3Signal.values()) v.put(s, SignalCell.assumed());
        v.put(V3Signal.D4_1, SignalCell.supported(50));
        v.put(V3Signal.D6_1, SignalCell.supported(75));   // 15 A cells including D4.3 (not read)
        for (Policy p : Policy.values()) {
            Function<Map<V3Signal, SignalCell>, ModelOutcome> f = x -> V2RefOnV3Inputs.outcome(x, p);
            List<Row> rows = PerturbationProtocol.signalModel("t", "arm2", new TreeMap<>(Map.of("H", v)), f).rows().stream()
                    .filter(r -> r.family().equals("F3a")).toList();
            assertEquals(15, rows.size());
            int tested = 0, raised = 0, lowChanged = 0, gap = 0, down = 0;
            for (Row r : rows) {
                String st = CoverageRules.signalRowStatus(V2RefOnV3Inputs.READS, false, r, v).name();
                if (r.cell().equals("D4.3")) { assertEquals("NO", st); continue; }
                assertEquals("T", st);
                tested++;
                if (r.perturbed().high() > r.base().high()) raised++;
                if (r.lowChanged()) lowChanged++;
                if (r.gapOpened()) gap++;
                if (r.decisionDirection() < 0) down++;
            }
            assertEquals(14, tested);
            assertEquals(0, lowChanged);
            // 13 likelihood cells (D1.x, D2.x, D3.x, D4.2, D5.x) to M: likelihood 50..100, high M[4][3] = CRITICAL; D6.2 to M leaves M[2][4] = HIGH.
            assertEquals(13, raised);
            if (p == Policy.SHARED) assertEquals(13, gap);
            else { assertEquals(14, gap); assertEquals(14, down); }   // native: any uncertain signal gives INVESTIGATE / gap
        }
    }

    @Test void allAtOnceIsOneRowPerCardWithAssumedCells() {
        Map<V3Signal, SignalCell> v = card();
        List<Row> rows = PerturbationProtocol.signalModel("t", "arm2", new TreeMap<>(Map.of("H", v)), F).rows().stream()
                .filter(r -> r.family().equals("F3b")).toList();
        assertEquals(1, rows.size());
        assertEquals(3, rows.get(0).base().low());
        assertEquals(4, rows.get(0).perturbed().high());
    }

    // ---------------------------------------------------------------- run on the real inputs (regression of this run's figures)

    @Test void resolvedCardsAndMseCountsOnTheV3Inputs() {
        for (V3Arm arm : V3Arm.values()) {
            for (Target t : Target.values())
                for (Rule r : Rule.values()) {
                    List<CardResult> res = OUT.mse().get(arm.key() + "|" + t.key() + "|" + r.key());
                    assertEquals(30, res.size());
                    assertEquals(10, res.stream().filter(CardResult::eligible).count());
                    assertEquals(0, res.stream().filter(c -> c.status() == CardStatus.TRIVIAL).count());
                }
            List<CardResult> floor = OUT.mse().get(arm.key() + "|priority-floor|evidence-only");
            assertEquals(10, floor.stream().filter(c -> c.status() == CardStatus.SOLVED).count());
            List<CardResult> exact = OUT.mse().get(arm.key() + "|exact-category|evidence-only");
            assertEquals(6, exact.stream().filter(c -> c.status() == CardStatus.SOLVED).count());
            assertEquals(Set.of("S01", "S03", "S24", "S29"), new TreeSet<>(exact.stream().filter(c -> c.status() == CardStatus.NOT_ACHIEVABLE).map(CardResult::id).toList()));
        }
    }

    @Test void d43NeverAppearsInAnyV2MinimumSet() {
        for (List<CardResult> res : OUT.mse().values())
            for (CardResult c : res) assertFalse(c.appearing().contains("D4.3"), c.id());
    }

    @Test void arm1AndArm2GiveIdenticalMseStatusSizesAndSets() {
        for (Target t : Target.values())
            for (Rule r : Rule.values()) {
                List<CardResult> a1 = OUT.mse().get("arm1|" + t.key() + "|" + r.key()), a2 = OUT.mse().get("arm2|" + t.key() + "|" + r.key());
                for (int i = 0; i < a1.size(); i++) {
                    assertEquals(a1.get(i).status(), a2.get(i).status());
                    assertEquals(a1.get(i).sets(), a2.get(i).sets());
                }
            }
    }

    @Test void assumedNormalFiguresOnTheV3Inputs() {
        Map<String, String[]> byKey = new HashMap<>();
        for (String line : OUT.files().get("v2ref_a2m_summary.csv").subList(1, OUT.files().get("v2ref_a2m_summary.csv").size())) {
            String[] c = line.split(",", -1);
            byKey.put(c[0] + "|" + c[1] + "|" + c[2], c);
        }
        // columns: policy,arm,family,rowsTotal,testsT,excludedNO,upperRaised,...,gapOpened(10),...,decisionChanged(12),...,up(14),down(15)
        String[] s2 = byKey.get("shared|arm2|F3a"), s1 = byKey.get("shared|arm1|F3a"), n2 = byKey.get("native|arm2|F3a");
        assertEquals("331", s2[4]); assertEquals("0", s2[5]); assertEquals("40", s2[6]); assertEquals("40", s2[10]); assertEquals("9", s2[12]); assertEquals("9", s2[14]);
        assertEquals("348", s1[3]); assertEquals("331", s1[4]); assertEquals("17", s1[5]); assertEquals("40", s1[6]); assertEquals("9", s1[12]);
        assertEquals("71", n2[10]); assertEquals("51", n2[12]); assertEquals("9", n2[14]); assertEquals("42", n2[15]);
        assertEquals("1", byKey.get("shared|arm2|F3b")[12]);
        assertEquals("5", byKey.get("native|arm2|F3b")[12]);
        for (String[] c : byKey.values()) assertEquals("0", c[8], "no upper level lowered"); // upperLowered
    }
}
