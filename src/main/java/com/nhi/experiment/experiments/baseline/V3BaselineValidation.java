package com.nhi.experiment.experiments.baseline;

import com.nhi.experiment.data.V3Arm;
import com.nhi.experiment.data.V3DatasetLoader;
import com.nhi.experiment.data.V3Scenario;
import com.nhi.experiment.models.common.Level;
import com.nhi.experiment.models.v3.V3Assessment;
import com.nhi.experiment.models.v3.V3RiskModel;

import java.nio.file.Path;
import java.util.*;

/**
 * Step 1: score all 30 scenarios in both arms and compare every output field with the
 * established decisions in {@code docs/nhi-v3-reference/data/expected_outputs.json}.
 * The {@code d43} field in that file is informational (the D4.3 provenance) and is not compared.
 */
public final class V3BaselineValidation {

    public static final Path DEFAULT_EXPECTED = V3DatasetLoader.REFERENCE_DATA_DIR.resolve("expected_outputs.json");

    /** One scenario-arm comparison. {@code mismatches} lists the fields that differ (empty when matched). */
    public record Row(String scenarioId, String title, V3Arm arm, V3Assessment computed,
                      String expectedRisk, String expectedDecision, boolean expectedGap,
                      List<String> mismatches) {
        public boolean matches() { return mismatches.isEmpty(); }
        public String computedRisk() { return range(computed.riskLow(), computed.riskHigh()); }
    }

    public record Result(List<Row> rows) {
        public int matched() { return (int) rows.stream().filter(Row::matches).count(); }
        public int total() { return rows.size(); }
        public boolean allMatch() { return matched() == total(); }
    }

    private final V3RiskModel model;

    public V3BaselineValidation(V3RiskModel model) { this.model = Objects.requireNonNull(model, "model"); }

    public Result run(List<V3Scenario> scenarios, Path expectedPath) {
        Map<?, ?> expected = (Map<?, ?>) ((Map<?, ?>) V3DatasetLoader.readJson(expectedPath)).get("scenarios");
        List<Row> rows = new ArrayList<>();
        for (V3Scenario s : scenarios) {
            Map<?, ?> byArm = (Map<?, ?>) expected.get(s.scenarioId());
            if (byArm == null) throw new IllegalStateException("No expected output for " + s.scenarioId());
            for (V3Arm arm : V3Arm.values()) {
                Map<?, ?> e = (Map<?, ?>) byArm.get(arm.key());
                V3Assessment a = model.assess(s.vector(arm));
                List<String> mismatches = new ArrayList<>();
                check(mismatches, "likelihood", e.get("likelihood"), List.of(a.likelihoodLow().label(), a.likelihoodHigh().label()));
                check(mismatches, "inherent_impact", e.get("inherent_impact"), List.of(a.impactLow().label(), a.impactHigh().label()));
                check(mismatches, "risk", e.get("risk"), List.of(a.riskLow().label(), a.riskHigh().label()));
                check(mismatches, "decision", e.get("decision"), a.decision().name());
                check(mismatches, "evidence_gap", e.get("evidence_gap"), a.evidenceGap());
                check(mismatches, "damage_floor_applied", e.get("damage_floor_applied"), a.damageFloorApplied());
                check(mismatches, "driver", e.get("driver"), a.driver());
                List<?> risk = (List<?>) e.get("risk");
                rows.add(new Row(s.scenarioId(), s.title(), arm, a,
                        risk.get(0) + "–" + risk.get(1), String.valueOf(e.get("decision")),
                        Boolean.TRUE.equals(e.get("evidence_gap")), List.copyOf(mismatches)));
            }
        }
        return new Result(List.copyOf(rows));
    }

    static String range(Level low, Level high) { return low.label() + "–" + high.label(); }

    private static void check(List<String> mismatches, String field, Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) mismatches.add(field);
    }
}
