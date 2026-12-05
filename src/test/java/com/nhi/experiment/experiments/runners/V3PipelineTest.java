package com.nhi.experiment.experiments.runners;

import com.nhi.experiment.data.V3Arm;
import com.nhi.experiment.data.V3DatasetLoader;
import com.nhi.experiment.data.V3Scenario;
import com.nhi.experiment.experiments.baseline.V3BaselineValidation;
import com.nhi.experiment.experiments.mse.V3MseAnalysis;
import com.nhi.experiment.experiments.perturbation.V3DimensionRemoval;
import com.nhi.experiment.models.common.Level;
import com.nhi.experiment.models.common.Provenance;
import com.nhi.experiment.models.common.SignalCell;
import com.nhi.experiment.models.common.V3Signal;
import com.nhi.experiment.models.v3.V3Assessment;
import com.nhi.experiment.models.v3.V3RiskModel;

import com.nhi.experiment.experiments.mse.V3MseAnalysis.Definition;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/** Steps 1, 2 and 4 of the v3 pipeline (step 3 is covered by V3PerturbationHarnessTest). */
class V3PipelineTest {

    private static final V3RiskModel MODEL = new V3RiskModel();
    private static final List<V3Scenario> SCENARIOS = new V3DatasetLoader().loadDefault();

    @TempDir Path tempDir;

    @Test void step1AllSixtyMatchExpectedOutputs() {
        V3BaselineValidation.Result v = new V3BaselineValidation(MODEL).run(SCENARIOS, V3BaselineValidation.DEFAULT_EXPECTED);
        assertEquals(60, v.total());
        assertTrue(v.allMatch(), () -> v.rows().stream().filter(r -> !r.matches())
                .map(r -> r.scenarioId() + " " + r.arm() + " " + r.mismatches()).toList().toString());
    }

    @Test void step2RemovesOnlyEvidencedSignalsOfOneDimension() {
        V3DimensionRemoval.Result d = new V3DimensionRemoval(MODEL).run(SCENARIOS);
        // 16 since the 2026-11-11 reissue: S29 (D4.3 = R [25, 100]) is no longer a single-level baseline.
        assertEquals(14, d.eligibleScenarios().size()); // 2026-12-05 behavior recode: S24 leaves; previously 16
        for (V3DimensionRemoval.Run r : d.runs()) {
            assertFalse(r.removed().isEmpty());
            for (V3Signal s : r.removed()) assertEquals(r.dimension(), s.dimension());
        }
        // Every scenario has consequence evidence (D6), so D6 is tested in all 14.
        assertEquals(14, d.summaries().stream().filter(x -> x.dimension().equals("D6")).findFirst().orElseThrow().tests());
    }

    /** Hand-worked: only D5.1, D4.1, D6.1 apply, all at 100 → Very high; all three are needed. */
    @Test void mseHandWorkedExample() {
        EnumMap<V3Signal, SignalCell> v = new EnumMap<>(V3Signal.class);
        for (V3Signal s : V3Signal.values()) v.put(s, SignalCell.notApplicable());
        v.put(V3Signal.D5_1, SignalCell.supported(100));
        v.put(V3Signal.D4_1, SignalCell.supported(100));
        v.put(V3Signal.D6_1, SignalCell.supported(100));
        V3Scenario scenario = new V3Scenario("T1", "test", "", Map.of(V3Arm.ARM1, v, V3Arm.ARM2, v));
        V3Assessment base = MODEL.assess(v);
        assertEquals(Level.VERY_HIGH, base.riskLow());
        V3MseAnalysis mse = new V3MseAnalysis(MODEL);
        for (Definition d : Definition.values()) {
            V3MseAnalysis.ScenarioResult r = mse.search(scenario, v, base, d);
            assertEquals(3, r.minimumSize(), d.name());
            assertEquals(1, r.sets().size(), d.name());
            assertEquals(EnumSet.of(V3Signal.D4_1, V3Signal.D5_1, V3Signal.D6_1), r.essential(), d.name());
        }
    }

    @Test void evidenceOnlyTurnsAssumedValuesIntoMissing() {
        EnumMap<V3Signal, SignalCell> v = new EnumMap<>(V3Signal.class);
        for (V3Signal s : V3Signal.values()) v.put(s, SignalCell.assumed());
        v.put(V3Signal.D6_1, SignalCell.supported(50));
        v.put(V3Signal.D2_1, SignalCell.notApplicable());
        Map<V3Signal, SignalCell> sub = V3MseAnalysis.subset(v, Definition.EXACT_CATEGORY_EVIDENCE_ONLY, List.of(V3Signal.D6_1));
        assertEquals(Provenance.M, sub.get(V3Signal.D1_1).provenance());
        assertEquals(Provenance.S, sub.get(V3Signal.D6_1).provenance());
        assertEquals(Provenance.NA, sub.get(V3Signal.D2_1).provenance());
        Map<V3Signal, SignalCell> inc = V3MseAnalysis.subset(v, Definition.EXACT_CATEGORY_ASSUMPTION_INCLUSIVE, List.of(V3Signal.D1_1));
        assertEquals(Provenance.A, inc.get(V3Signal.D1_1).provenance());
        assertEquals(Provenance.M, inc.get(V3Signal.D1_2).provenance());
        assertEquals(Provenance.M, inc.get(V3Signal.D6_1).provenance());
    }

    /**
     * Minimum sizes cross-checked against an independent search written on top of the Python
     * reference ({@code nhi_v3_reference.bounds}); -1 = not achievable.
     * Order: priority evidence-only, priority inclusive, exact evidence-only, exact inclusive.
     */
    @Test void mseMinimumSizesMatchPythonCrossCheck() {
        Map<String, List<Integer>> expected = new LinkedHashMap<>();
        expected.put("S01", List.of(2, 2, -1, 15));
        // S03 (previously 2, 2, -1, 15) left the eligible set with the 10-card behavior recode (D3.1-D3.3 missing).
        expected.put("S06", List.of(2, 2, 3, 3));
        expected.put("S10", List.of(2, 2, 3, 3));
        expected.put("S12", List.of(3, 3, 4, 4));
        expected.put("S13", List.of(2, 2, -1, 5));
        expected.put("S14", List.of(3, 3, 3, 3));
        expected.put("S16", List.of(2, 2, -1, 15));
        expected.put("S17", List.of(3, 3, 3, 3));
        expected.put("S18", List.of(3, 3, 3, 3));
        // S24 (previously 2, 2, -1, 14) left the eligible set with the 2026-12-05 behavior recode (D3.1-D3.3 missing).
        expected.put("S25", List.of(2, 2, -1, 15));
        expected.put("S26", List.of(2, 2, -1, 15));
        expected.put("S27", List.of(2, 2, -1, 15));
        expected.put("S28", List.of(2, 2, -1, 15));
        // S29 (previously 2, 2, -1, 15) left the eligible set with the 2026-11-11 reissue (D4.3 = R [25, 100]).
        expected.put("S30", List.of(3, 3, 3, 3));
        V3MseAnalysis.Result mse = new V3MseAnalysis(MODEL).run(SCENARIOS);
        assertEquals(List.copyOf(expected.keySet()), mse.eligibleScenarios());
        List<Definition> order = List.of(Definition.PRIORITY_FLOOR_EVIDENCE_ONLY, Definition.PRIORITY_FLOOR_ASSUMPTION_INCLUSIVE,
                Definition.EXACT_CATEGORY_EVIDENCE_ONLY, Definition.EXACT_CATEGORY_ASSUMPTION_INCLUSIVE);
        expected.forEach((id, sizes) -> assertEquals(sizes,
                order.stream().map(d -> mse.get(id, d).minimumSize()).toList(), id));
    }

    @Test void mseInvariants() {
        V3MseAnalysis.Result mse = new V3MseAnalysis(MODEL).run(SCENARIOS);
        for (String id : mse.eligibleScenarios()) {
            V3MseAnalysis.ScenarioResult pe = mse.get(id, Definition.PRIORITY_FLOOR_EVIDENCE_ONLY);
            V3MseAnalysis.ScenarioResult pi = mse.get(id, Definition.PRIORITY_FLOOR_ASSUMPTION_INCLUSIVE);
            V3MseAnalysis.ScenarioResult ee = mse.get(id, Definition.EXACT_CATEGORY_EVIDENCE_ONLY);
            V3MseAnalysis.ScenarioResult ei = mse.get(id, Definition.EXACT_CATEGORY_ASSUMPTION_INCLUSIVE);
            assertTrue(ei.achievable(), id + ": keeping everything reproduces the baseline");
            assertTrue(pi.minimumSize() <= ei.minimumSize(), id);
            if (pe.achievable()) assertTrue(pi.minimumSize() <= pe.minimumSize(), id);
            if (ee.achievable()) {
                assertTrue(ei.minimumSize() <= ee.minimumSize(), id);
                assertTrue(pe.minimumSize() <= ee.minimumSize(), id);
            }
        }
    }

    @Test void runnerWritesAllOutputsAndReport() throws Exception {
        V3ExperimentRunner.Summary s = new V3ExperimentRunner().run(tempDir);
        assertEquals(60, s.validation().matched());
        for (String f : List.of("v3_step1_validation.csv", "v3_step2_dimension_removal.csv", "v3_step2_dimension_summary.csv",
                "v3_mse_priority_floor.csv", "v3_mse_priority_floor_evidence_only.csv", "v3_mse_exact_category.csv",
                "v3_mse_exact_category_evidence_only.csv", "v3_mse_alternatives.csv", "v3_mse_detail.csv",
                "v3_mse_aggregate_summary.csv", "v3_influence_signals.csv", "v3_influence_dimensions.csv", "v3_report.md"))
            assertTrue(Files.exists(tempDir.resolve(f)), f);
        String report = Files.readString(tempDir.resolve("v3_report.md"));
        assertTrue(report.contains("60 of 60 scenario-arm results match exactly"));
        assertEquals(17, s.influence().signals().size());
    }
}
