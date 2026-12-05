package com.nhi.experiment.experiments.report5protocol;

import com.nhi.experiment.data.V3DatasetLoader;
import com.nhi.experiment.experiments.runners.V3ExperimentRunner;

import com.nhi.experiment.experiments.report5protocol.V3PerturbationHarness.Condition;
import com.nhi.experiment.experiments.report5protocol.V3PerturbationHarness.ConditionSummary;
import com.nhi.experiment.experiments.report5protocol.V3PerturbationHarness.Count;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/** Reproduces docs/nhi-v3-reference/data/perturbation_expected.json (SPEC_v3 section 8). */
class V3PerturbationHarnessTest {

    @TempDir Path tempDir;

    @Test void reproducesExpectedPerturbationResults() {
        Map<?, ?> expected = (Map<?, ?>) V3DatasetLoader.readJson(
                V3DatasetLoader.REFERENCE_DATA_DIR.resolve("perturbation_expected.json"));
        V3PerturbationHarness.Result result = new V3PerturbationHarness().run(new V3DatasetLoader().loadDefault());

        assertEquals(number(expected.get("eligible")), result.eligible(), "eligible");
        for (Condition c : Condition.values()) {
            Map<?, ?> e = (Map<?, ?>) expected.get(c.key());
            ConditionSummary s = result.condition(c);
            assertAll(c.key(),
                    () -> assertEquals(number(e.get("affected")), s.affected(), "affected"),
                    () -> assertEquals(number(e.get("tests")), s.tests(), "tests"),
                    () -> assertEquals(((Number) e.get("pct")).doubleValue(), s.pct(), 1e-9, "pct"),
                    () -> assertEquals(number(e.get("down")), s.down(), "down"),
                    () -> assertEquals(number(e.get("up")), s.up(), "up"),
                    () -> assertEquals(number(e.get("dec_changed")), s.decisionChanged(), "dec_changed"),
                    () -> assertEquals(pairs((Map<?, ?>) e.get("by_signal")), counts(s.bySignal()), "by_signal"),
                    () -> assertEquals(widths((Map<?, ?>) e.get("widths")), s.widths(), "widths"));
        }

        Map<?, ?> dims = (Map<?, ?>) expected.get("dims");
        assertEquals(dims.keySet(), result.byDimension().keySet(), "dimensions");
        for (Map.Entry<String, Map<Condition, Count>> d : result.byDimension().entrySet()) {
            Map<?, ?> e = (Map<?, ?>) dims.get(d.getKey());
            for (Condition c : Condition.values()) {
                Count count = d.getValue().get(c);
                assertEquals(pair(e.get(c.key())), List.of(count.affected(), count.tests()), d.getKey() + " " + c.key());
            }
        }
    }

    @Test void specTotalsAndRunnerOutputs() {
        V3ExperimentRunner.Summary summary = new V3ExperimentRunner().run(tempDir);
        V3PerturbationHarness.Result p = summary.perturbation();
        // Totals after the 2026-11-11 reissue (S29 D4.3 = R [25, 100]); previously 17; 50/81/37, 30/81/24, 31/142/31.
        // Behavior recode 2026-12-05 (post hoc; D3.1-D3.3 missing on S05, S17, S22, S24): 10-card scope (S02 S03 S05 S08 S17 S19 S21 S22 S24 S30); S03 and S24 leave the set; previously 16; 47/77/34, 29/77/23, 30/134/30.
        assertEquals(14, p.eligible());
        assertEquals(List.of(37, 65, 32), totals(p.condition(Condition.MISSING)));
        assertEquals(List.of(24, 65, 21), totals(p.condition(Condition.DEGRADED)));
        assertEquals(List.of(24, 113, 24), totals(p.condition(Condition.INCORRECT)));
        for (String f : List.of("v3_baseline.csv", "v3_perturbation_runs.csv", "v3_perturbation_by_signal.csv", "v3_run_summary.txt"))
            assertTrue(Files.exists(tempDir.resolve(f)), f);
    }

    private static List<Integer> totals(ConditionSummary s) { return List.of(s.affected(), s.tests(), s.decisionChanged()); }

    private static int number(Object o) { return ((Number) o).intValue(); }

    private static List<Integer> pair(Object o) {
        List<?> l = (List<?>) o;
        return List.of(number(l.get(0)), number(l.get(1)));
    }

    private static Map<String, List<Integer>> pairs(Map<?, ?> m) {
        Map<String, List<Integer>> out = new TreeMap<>();
        m.forEach((k, v) -> out.put(String.valueOf(k), pair(v)));
        return out;
    }

    private static Map<String, List<Integer>> counts(SortedMap<String, Count> m) {
        Map<String, List<Integer>> out = new TreeMap<>();
        m.forEach((k, v) -> out.put(k, List.of(v.affected(), v.tests())));
        return out;
    }

    private static Map<Integer, Integer> widths(Map<?, ?> m) {
        Map<Integer, Integer> out = new TreeMap<>();
        m.forEach((k, v) -> out.put(Integer.parseInt(String.valueOf(k)), number(v)));
        return out;
    }
}
