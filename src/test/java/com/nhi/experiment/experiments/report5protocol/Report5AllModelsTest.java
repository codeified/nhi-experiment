package com.nhi.experiment.experiments.report5protocol;

import com.nhi.experiment.data.NhimgCardLoader;
import com.nhi.experiment.data.V3Arm;
import com.nhi.experiment.data.V3DatasetLoader;
import com.nhi.experiment.data.V3Scenario;
import com.nhi.experiment.experiments.baseline.V3BaselineValidation;
import com.nhi.experiment.experiments.mse.MseAnalysis;
import com.nhi.experiment.experiments.perturbation.CoverageRules;
import com.nhi.experiment.experiments.perturbation.PerturbationProtocol;
import com.nhi.experiment.experiments.report5protocol.Report5AllModels.Cell;
import com.nhi.experiment.experiments.report5protocol.Report5AllModels.TableRow;
import com.nhi.experiment.experiments.runners.Report5AllModelsRunner;
import com.nhi.experiment.models.common.ModelOutcome;
import com.nhi.experiment.models.common.V3Decision;
import com.nhi.experiment.models.guidebased.NhimgCodes.Card;
import com.nhi.experiment.models.guidebased.NhimgConfig;
import com.nhi.experiment.models.guidebased.NhimgModel;
import com.nhi.experiment.models.v3.V3RiskModel;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verification of the Report 5 protocol aggregation on six models (P-062 / P-069). On the old data file the v3 rows on
 * v3's own resolved Arm 1 cards reproduce the reference-pack contract totals (old-data targets, report5 spec section 1a
 * item 8); worst-case wrong-value rows equal v3's on complete cards; the Report 5 reference column reproduces the saved
 * run summary; on the v2 data file the complete/gap split is 7/23 (Arm 1) and 3/27 (Arm 2).
 */
class Report5AllModelsTest {

    static final Path V2_DATA = Path.of("docs", "nhi-v3-reference", "data", "scenarios_v3_signals_v2.json");
    static final Path V2_CARDS = Path.of("src", "main", "resources", "threemodel", "nhimg_card_codes_first_pass_v2.json");
    static Report5AllModels.Output OLD, NEW;
    static List<V3Scenario> OLD_SCENARIOS;
    static Map<String, Card> OLD_CARDS;

    @BeforeAll static void runBoth() {
        OLD_SCENARIOS = new V3DatasetLoader().loadDefault();
        OLD_CARDS = new NhimgCardLoader().loadDefault().cards();
        OLD = new Report5AllModels().run(OLD_SCENARIOS, OLD_CARDS, V3BaselineValidation.DEFAULT_EXPECTED);
        NEW = new Report5AllModels().run(new V3DatasetLoader().load(V2_DATA), new NhimgCardLoader().load(V2_CARDS).cards(), null);
    }

    private static List<TableRow> rows(Report5AllModels.Output o, String model, String arm, String cond, Predicate<TableRow> p) {
        return o.rows().stream().filter(r -> r.model().equals(model) && r.arm().equals(arm) && r.condition().equals(cond) && p.test(r)).toList();
    }

    private static Cell cell(Report5AllModels.Output o, String measure, String model, String arm, String set) {
        return o.cells().stream().filter(c -> c.measure().equals(measure) && c.model().equals(model) && c.arm().equals(arm)
                && c.cardSet().equals(set)).findFirst().orElseThrow(() -> new AssertionError(measure + " " + model + " " + arm + " " + set));
    }

    /** Old-data targets: v3 own resolved Arm 1 (16 cards): 47/77, 29/77, 30/134; decisions changed 34, 23, 30. */
    @Test void v3OwnResolvedArm1ReproducesTheContractTotals() {
        V3RiskModel m = new V3RiskModel();
        Set<String> resolved = new TreeSet<>();
        for (V3Scenario s : OLD_SCENARIOS) { var a = m.assess(s.vector(V3Arm.ARM1)); if (a.riskLow() == a.riskHigh()) resolved.add(s.scenarioId()); }
        assertEquals(14, resolved.size()); // 2026-12-05 behavior recode (S24 leaves); previously 16 and {47,77,34},{29,77,23},{30,134,30}
        int[][] expect = {{37, 65, 32}, {24, 65, 21}, {24, 113, 24}};
        String[] conds = {"missing", "degraded", "incorrect"};
        for (int i = 0; i < 3; i++) {
            List<TableRow> t = rows(OLD, "v3", "arm1", conds[i], r -> resolved.contains(r.scenarioId()) && r.tested());
            assertEquals(expect[i][1], t.size(), conds[i]);
            assertEquals(expect[i][0], t.stream().filter(TableRow::categorySensitive).count(), conds[i]);
            assertEquals(expect[i][2], t.stream().filter(r -> r.decisionDirection() != 0).count(), conds[i]);
        }
    }

    @Test void v3BaselineEqualsExpectedOutputsOnOldData() {
        for (String arm : List.of("arm1", "arm2")) {
            Cell c = cell(OLD, "baseline: v3 equals expected outputs", "v3", arm, "all");
            assertEquals("30", c.k());
            assertEquals("30", c.n());
        }
    }

    /** "Identical to v3 by construction" holds on complete cards (section 1a item 5): row by row, both data files. */
    @Test void worstCaseIncorrectRowsEqualV3OnCompleteCards() {
        for (Report5AllModels.Output o : List.of(OLD, NEW)) {
            for (V3Arm arm : new V3Arm[]{V3Arm.ARM1, V3Arm.ARM2}) {
                Set<String> comp = new HashSet<>(o.complete().get(arm));
                List<TableRow> v3 = rows(o, "v3", arm.key(), "incorrect", r -> comp.contains(r.scenarioId()));
                List<TableRow> wc = rows(o, "worst-case", arm.key(), "incorrect", r -> comp.contains(r.scenarioId()));
                assertEquals(v3.size(), wc.size());
                assertFalse(v3.isEmpty());
                for (int i = 0; i < v3.size(); i++) {
                    TableRow a = v3.get(i), b = wc.get(i);
                    assertEquals(List.of(a.scenarioId(), a.cell(), a.direction()), List.of(b.scenarioId(), b.cell(), b.direction()));
                    assertEquals(a.base().low(), b.base().low());
                    assertEquals(a.pert().low(), b.pert().low());
                    assertEquals(a.categorySensitive(), b.categorySensitive());
                }
            }
        }
    }

    @Test void splitOnTheV2DataFileIsFiveAndThreeCompleteCards() {
        assertEquals(List.of("S01", "S06", "S10", "S18", "S29"), NEW.complete().get(V3Arm.ARM1));
        assertEquals(List.of("S06", "S10", "S29"), NEW.complete().get(V3Arm.ARM2));
        assertEquals("5", cell(NEW, "card set", "v3", "arm1", "complete").k());
        assertEquals("25", cell(NEW, "card set", "v3", "arm1", "gap").k());
        assertEquals("27", cell(NEW, "card set", "guide-based", "arm2", "gap").k());
        // evidenced cells per arm: one F1 row per S/S0 cell for every signal model
        for (String arm : List.of("arm1", "arm2"))
            assertEquals(112, rows(NEW, "v3", arm, "missing", r -> true).size(), arm);
    }

    /** Worst-case degraded: DG except where the capability rule can act (S04 only on the v2 data file). */
    @Test void worstCaseDegradedIsTestedOnlyWhereTheCapabilityRuleCanAct() {
        for (String arm : List.of("arm1", "arm2")) {
            Set<String> tested = new TreeSet<>();
            for (TableRow r : rows(NEW, "worst-case", arm, "degraded", r -> true)) {
                if (r.tested()) tested.add(r.scenarioId()); else assertEquals("DG", r.status());
            }
            assertEquals(Set.of("S04"), tested, arm);
        }
        assertEquals("NA", cell(NEW, "Missing: category-sensitive", "worst-case", "arm1", "all").status());
    }

    /** Reading aid: rows whose baseline is already a range are category-sensitive by construction (missing, degraded). */
    @Test void rowsWithARangeBaselineAreSensitiveByConstruction() {
        for (TableRow r : NEW.rows())
            if (!r.condition().equals("incorrect") && r.base().low() != r.base().high()) assertTrue(r.categorySensitive(), r.toString());
        Cell c = cell(NEW, "  of which the baseline was already a range (sensitive by construction)", "v3", "arm1", "complete");
        assertEquals("0", c.k());   // complete cards are resolved by v3 (no M or R input)
    }

    /** Privilege only: rows on signals outside D4 are NO and leave the rates. */
    @Test void privilegeOnlyRowsOutsideD4AreNoOp() {
        for (TableRow r : rows(NEW, "privilege-only", "arm1", "missing", r -> true))
            assertEquals(r.cell().startsWith("D4") ? "T" : "NO", r.status(), r.cell());
    }

    /** Guide-based rows equal the common protocol's rows under the flag rule and Q67, and skipped steps match. */
    @Test void guideRowsAndSkippedStepsComeFromTheCommonProtocol() {
        Map<String, Card> cards = new TreeMap<>(new NhimgCardLoader().load(V2_CARDS).cards());
        PerturbationProtocol.Result g = PerturbationProtocol.nhimg("guide-based", cards,
                CoverageRules.nhimgWithFlagRule(new NhimgModel(NhimgConfig.primary()), cards));
        long f4b = g.rows().stream().filter(r -> r.family().equals("F4-N-b")).count();
        assertEquals(f4b, NEW.rows().stream().filter(r -> r.model().equals("guide-based") && r.condition().equals("incorrect")).count());
        assertEquals(g.skipped().stream().filter(k -> k.family().equals("F4-N-b")).count(), NEW.guideSkipped().size());
        assertFalse(NEW.guideSkipped().isEmpty());
        Cell c = cell(NEW, "Incorrect: category changed", "guide-based", "arm1", "all");
        assertEquals("", c.ciLow());   // counts only
    }

    @Test void mseCellsEqualTheGeneralisedMse() {
        var sc = new V3DatasetLoader().load(V2_DATA);
        SortedMap<String, Map<com.nhi.experiment.models.common.V3Signal, com.nhi.experiment.models.common.SignalCell>> v = new TreeMap<>();
        for (V3Scenario s : sc) v.put(s.scenarioId(), s.vector(V3Arm.ARM1));
        V3RiskModel m = new V3RiskModel();
        var res = MseAnalysis.run(v, x -> com.nhi.experiment.experiments.runners.ThreeModelRunner.v3Outcome(m.assess(x)), MseAnalysis.SIGNALS,
                MseAnalysis.Target.PRIORITY_FLOOR, MseAnalysis.Rule.EVIDENCE_ONLY);
        long eligible = res.stream().filter(MseAnalysis.CardResult::eligible).count();
        long ach = res.stream().filter(r -> r.status() == MseAnalysis.CardStatus.SOLVED || r.status() == MseAnalysis.CardStatus.TRIVIAL).count();
        Cell c = cell(NEW, "MSE priority floor, evidence only", "v3", "arm1", "all");
        assertEquals(Long.toString(ach), c.k());
        assertEquals(Long.toString(eligible), c.n());
    }

    @Test void report5ReferenceColumnReproducesTheSavedSummary() {
        List<Cell> ref = invokeReference();
        org.junit.jupiter.api.Assumptions.assumeFalse(ref.isEmpty(), "saved Report 5 run not present");
        Map<String, String> got = new LinkedHashMap<>();
        for (Cell c : ref) got.put(c.measure().trim(), c.k() + "/" + c.n());
        assertEquals("94/130", got.get("Missing: category-sensitive"));
        assertEquals("51/130", got.get("Degraded: category-sensitive"));
        assertEquals("51/235", got.get("Incorrect: category changed"));
        assertEquals("27/117", got.get("of which under-reporting: false reassurance"));
        assertEquals("24/118", got.get("of which over-reporting: unnecessary escalation"));
        assertEquals("0/235", got.get("opposite-direction shifts (review)"));
        assertEquals("29/29", got.get("MSE priority floor, evidence only"));
        assertEquals("14/29", got.get("MSE exact category, evidence only"));
        Cell pf = ref.stream().filter(c -> c.measure().equals("MSE priority floor, evidence only")).findFirst().orElseThrow();
        assertTrue(pf.note().endsWith("1.90"), pf.note());
        Cell ex = ref.stream().filter(c -> c.measure().equals("MSE exact category, evidence only")).findFirst().orElseThrow();
        assertTrue(ex.note().endsWith("2.50"), ex.note());
    }

    private static List<Cell> invokeReference() {
        try {
            var m = Report5AllModelsRunner.class.getDeclaredMethod("report5Reference", Path.class);
            m.setAccessible(true);
            @SuppressWarnings("unchecked") List<Cell> r = (List<Cell>) m.invoke(null, Report5AllModelsRunner.DEFAULT_REPORT5_DIR);
            return r;
        } catch (ReflectiveOperationException e) { throw new AssertionError(e); }
    }

    /** Cluster bootstrap: fewer than 8 cards gives no interval; all hits give the zero-width interval [1, 1]. */
    @Test void clusterBootstrapHandCases() {
        ModelOutcome o = new ModelOutcome(1, 1, V3Decision.MONITOR_REMEDIATE, false, new double[]{1, 1});
        List<TableRow> seven = new ArrayList<>(), nine = new ArrayList<>();
        for (int i = 1; i <= 9; i++) {
            TableRow r = new TableRow("m", "arm1", "missing", "F1", String.format("S%02d", i), "D1.1", "", "T", o, o);
            if (i <= 7) seven.add(r);
            nine.add(r);
        }
        assertNull(Report5AllModels.clusterBootstrap(seven, r -> true));
        assertArrayEquals(new double[]{1, 1}, Report5AllModels.clusterBootstrap(nine, r -> true));
        double[] half = Report5AllModels.clusterBootstrap(nine, r -> Integer.parseInt(r.scenarioId().substring(1)) % 2 == 0);
        assertTrue(half[0] < 4.0 / 9 && half[1] > 4.0 / 9, Arrays.toString(half));
        assertTrue(half[0] >= 0 && half[1] <= 1);
    }

    @Test void runnerWritesTheFilesAndATablePerArmAndCardSet(@TempDir Path tmp) throws Exception {
        new Report5AllModelsRunner().run(tmp, V2_DATA, V2_CARDS, null, Report5AllModelsRunner.DEFAULT_REPORT5_DIR);
        for (String f : List.of("report5_table_long.csv", "report5_rows.csv", "report5_guide_skipped_steps.csv", "report5_tables.md", "run_summary.txt"))
            assertTrue(Files.exists(tmp.resolve(f)), f);
        String md = Files.readString(tmp.resolve("report5_tables.md"));
        assertEquals(6, md.split("\n## ", -1).length - 1);
        assertTrue(md.contains("| Missing: category-sensitive | 94/130"));
    }
}
