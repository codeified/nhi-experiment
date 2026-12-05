package com.nhi.experiment.models.report5.pipeline;

import com.nhi.experiment.models.report5.RevisedRiskCalculator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class Nhi5ExperimentRunnerTest {

    @TempDir Path tempDir;

    @Test void loadsTheAdjudicatedThirtyScenarioEighteenSignalDataset() {
        var scenarios = new Nhi5DatasetLoader().loadDefault();
        assertEquals(30, scenarios.size());
        assertTrue(scenarios.stream().allMatch(s -> s.signals().size() == 18));
        assertEquals("INVESTIGATE", scenarios.stream().filter(s -> s.scenarioId().equals("S02"))
                .findFirst().orElseThrow().expectedAction());
        var s02 = scenarios.stream().filter(s -> s.scenarioId().equals("S02")).findFirst().orElseThrow();
        var d52 = s02.signals().stream().filter(s -> s.signalId().equals("D5.2")).findFirst().orElseThrow();
        assertEquals("MISSING", d52.evidenceState());
        assertNull(d52.score());
    }

    @Test void adjudicatedScenarioExamplesFollowTheAgreedDecisionMatrix() {
        var scenarios = new Nhi5DatasetLoader().loadDefault();
        var calculator = new RevisedRiskCalculator();
        Map<String, String> expected = Map.of(
                "S01", "MONITOR_REMEDIATE",
                "S08", "HIGH",
                "S11", "INVESTIGATE",
                "S14", "CRITICAL",
                "S17", "CRITICAL",
                "S18", "CRITICAL",
                "S28", "HIGH",
                "S29", "INVESTIGATE",
                "S30", "CRITICAL");
        for (var scenario : scenarios) {
            if (!expected.containsKey(scenario.scenarioId())) continue;
            var result = calculator.calculate(scenario.observations());
            assertTrue(result.isComplete(), scenario.scenarioId());
            assertEquals(expected.get(scenario.scenarioId()), result.matrixCategory(), scenario.scenarioId());
        }
        var s02 = scenarios.stream().filter(s -> s.scenarioId().equals("S02")).findFirst().orElseThrow();
        var result = calculator.calculate(s02.observations());
        assertEquals("UNRESOLVED", result.matrixCategory());
        assertEquals("INVESTIGATE — EVIDENCE_GAP", result.finalAction());
    }

    @Test void javaRunnerProducesReproduciblePerturbationAndMseOutputs() {
        var summary = new Nhi5ExperimentRunner().run(tempDir);
        assertEquals(30, summary.totalScenarios());
        assertEquals(29, summary.numericBaselineScenarios());
        assertEquals(1, summary.preExistingEvidenceGapScenarios());
        assertEquals(29, summary.numericMatrixMatches());
        assertEquals(0, summary.numericMatrixMismatches());
        assertEquals(130, summary.primaryPerturbationRuns());
        assertEquals(94, summary.primaryCategorySensitiveRuns());
        assertEquals(36, summary.primaryStableRuns());
        assertEquals(352, summary.assumedNormalSensitivityRuns());
        assertEquals(183, summary.assumedNormalCategorySensitiveRuns());
        assertEquals(1.896551724, summary.averagePriorityFloorMseSignals(), 0.0001);
        assertEquals(2.5, summary.averageExactCategoryMseSignals(), 0.0001);
        assertEquals(29, summary.priorityFloorEvidenceOnlyMseAchievableScenarios());
        assertEquals(14, summary.exactCategoryEvidenceOnlyMseAchievableScenarios());
        assertEquals(9.655172413, summary.averageExactCategoryMseSignalsAssumptionInclusive(), 0.0001);
        assertEquals(29, summary.exactCategoryAssumptionInclusiveMseAchievableScenarios());
        assertEquals(130, summary.degradedPerturbationRuns());
        assertEquals(51, summary.degradedCategorySensitiveRuns());
        assertEquals(79, summary.degradedCategoryStableRuns());
        assertEquals(51.0 / 130.0, summary.degradedCategorySensitiveRuns() / 130.0, 0.0001);
        assertEquals(235, summary.incorrectPerturbationRuns());
        assertEquals(117, summary.incorrectUnderReportingRuns());
        assertEquals(118, summary.incorrectOverReportingRuns());
        assertEquals(51, summary.incorrectCategoryChangedRuns());
        assertEquals(27, summary.incorrectFalseReassuranceRuns());
        assertEquals(24, summary.incorrectUnnecessaryEscalationRuns());
        assertTrue(tempDir.resolve("nhi5_degraded_evidence_one_anchor.csv").toFile().exists());
        assertTrue(tempDir.resolve("nhi5_degraded_sensitivity_ranked_by_signal.csv").toFile().exists());
        assertTrue(tempDir.resolve("nhi5_degraded_sensitivity_ranked_by_dimension.csv").toFile().exists());
        assertTrue(tempDir.resolve("nhi5_degraded_scenario_summary.csv").toFile().exists());
        assertTrue(tempDir.resolve("nhi5_degraded_run_summary.txt").toFile().exists());
        assertTrue(tempDir.resolve("nhi5_incorrect_evidence_all.csv").toFile().exists());
        assertTrue(tempDir.resolve("nhi5_incorrect_evidence_under_reporting.csv").toFile().exists());
        assertTrue(tempDir.resolve("nhi5_incorrect_evidence_over_reporting.csv").toFile().exists());
        assertTrue(tempDir.resolve("nhi5_incorrect_sensitivity_by_signal.csv").toFile().exists());
        assertTrue(tempDir.resolve("nhi5_incorrect_sensitivity_by_dimension.csv").toFile().exists());
        assertTrue(tempDir.resolve("nhi5_incorrect_scenario_summary.csv").toFile().exists());
        assertTrue(tempDir.resolve("nhi5_incorrect_run_summary.txt").toFile().exists());
        assertTrue(tempDir.resolve("nhi5_perturbation_leave_one_out_supported.csv").toFile().exists());
        assertTrue(tempDir.resolve("nhi5_mse_exact_category.csv").toFile().exists());
        assertTrue(tempDir.resolve("nhi5_mse_exact_category_evidence_only.csv").toFile().exists());
        assertTrue(tempDir.resolve("nhi5_mse_aggregate_summary.csv").toFile().exists());
        assertTrue(tempDir.resolve("nhi5_factor_sensitivity_ranked.csv").toFile().exists());
        assertTrue(tempDir.resolve("nhi5_dimension_sensitivity_ranked.csv").toFile().exists());
        assertTrue(tempDir.resolve("nhi5_scenario_level_report.csv").toFile().exists());
        assertTrue(tempDir.resolve("nhi5_run_summary.txt").toFile().exists());
    }
}
