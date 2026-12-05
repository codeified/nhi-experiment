package com.nhi.experiment.experiments.perturbation;

import com.nhi.experiment.data.V3Arm;
import com.nhi.experiment.data.V3Scenario;
import com.nhi.experiment.models.common.Level;
import com.nhi.experiment.models.common.SignalCell;
import com.nhi.experiment.models.common.V3Decision;
import com.nhi.experiment.models.common.V3Signal;
import com.nhi.experiment.models.v3.V3RiskModel;

import java.util.*;

/**
 * Step 2: leave one dimension out. For each Arm 1 scenario whose baseline risk is a single level
 * (the same 17 used by the section 8 perturbation and the MSE analysis), every evidenced signal
 * (S or S0) in one dimension D1–D6 is set to Missing. Assumed (A), Missing and NA signals are left
 * as they are, matching the one-signal protocol. A dimension with no evidenced signal in a scenario
 * is not tested for that scenario.
 */
public final class V3DimensionRemoval {

    public static final List<String> DIMENSIONS = List.of("D1", "D2", "D3", "D4", "D5", "D6");

    private static final Map<String, String> NAMES = Map.of(
            "D1", "Credential security", "D2", "Lifecycle", "D3", "Behavior",
            "D4", "Capability and privilege gap", "D5", "Exposure", "D6", "Consequence");

    public static String dimensionName(String dimension) { return NAMES.getOrDefault(dimension, dimension); }

    /** One dimension removal. {@code affected}: the risk range now spans more than one level. */
    public record Run(String scenarioId, String dimension, List<V3Signal> removed,
                      Level baselineRisk, V3Decision baselineDecision,
                      Level riskLow, Level riskHigh, V3Decision decision) {
        public boolean affected() { return riskLow != riskHigh; }
        public boolean decisionChanged() { return decision != baselineDecision; }
        public boolean down() { return riskLow.ordinal() < baselineRisk.ordinal(); }
        public boolean up() { return riskHigh.ordinal() > baselineRisk.ordinal(); }
        public int width() { return riskHigh.ordinal() - riskLow.ordinal(); }
    }

    public record DimensionSummary(String dimension, int tests, int affected, int decisionChanged, int down, int up) { }

    public record Result(List<String> eligibleScenarios, List<Run> runs, List<DimensionSummary> summaries) { }

    private final V3RiskModel model;

    public V3DimensionRemoval(V3RiskModel model) { this.model = Objects.requireNonNull(model, "model"); }

    public Result run(List<V3Scenario> scenarios) {
        List<String> eligible = new ArrayList<>();
        List<Run> runs = new ArrayList<>();
        for (V3Scenario scenario : scenarios) {
            Map<V3Signal, SignalCell> v = scenario.vector(V3Arm.ARM1);
            V3RiskModel.Bounds baseline = model.bounds(v);
            if (baseline.spansMoreThanOneLevel()) continue;
            eligible.add(scenario.scenarioId());
            Level base = baseline.low().risk();
            V3Decision baseDecision = V3RiskModel.decide(baseline);
            for (String dimension : DIMENSIONS) {
                EnumMap<V3Signal, SignalCell> perturbed = new EnumMap<>(v);
                List<V3Signal> removed = new ArrayList<>();
                for (V3Signal signal : V3Signal.values()) {
                    if (signal.dimension().equals(dimension) && v.get(signal).provenance().isEvidenced()) {
                        perturbed.put(signal, SignalCell.missing());
                        removed.add(signal);
                    }
                }
                if (removed.isEmpty()) continue;
                V3RiskModel.Bounds b = model.bounds(perturbed);
                runs.add(new Run(scenario.scenarioId(), dimension, List.copyOf(removed), base, baseDecision,
                        b.low().risk(), b.high().risk(), V3RiskModel.decide(b)));
            }
        }
        List<DimensionSummary> summaries = new ArrayList<>();
        for (String dimension : DIMENSIONS) {
            List<Run> d = runs.stream().filter(r -> r.dimension().equals(dimension)).toList();
            summaries.add(new DimensionSummary(dimension, d.size(),
                    (int) d.stream().filter(Run::affected).count(),
                    (int) d.stream().filter(Run::decisionChanged).count(),
                    (int) d.stream().filter(Run::down).count(),
                    (int) d.stream().filter(Run::up).count()));
        }
        return new Result(List.copyOf(eligible), List.copyOf(runs), List.copyOf(summaries));
    }
}
