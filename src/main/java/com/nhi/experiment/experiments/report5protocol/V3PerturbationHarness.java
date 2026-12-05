package com.nhi.experiment.experiments.report5protocol;

import com.nhi.experiment.data.V3Arm;
import com.nhi.experiment.data.V3Scenario;
import com.nhi.experiment.models.common.Level;
import com.nhi.experiment.models.common.SignalCell;
import com.nhi.experiment.models.common.V3Decision;
import com.nhi.experiment.models.common.V3Signal;
import com.nhi.experiment.models.v3.V3Evaluation;
import com.nhi.experiment.models.v3.V3RiskModel;

import java.util.*;

/**
 * Evidence perturbation experiment for model v3 (SPEC_v3 section 8; Report 5 protocol applied to v3).
 * Must reproduce {@code docs/nhi-v3-reference/data/perturbation_expected.json}.
 *
 * <ul>
 *   <li>Eligible scenarios: Arm 1 baseline whose risk range is a single level.</li>
 *   <li>Eligible signals: provenance S or S0. One signal is perturbed at a time.</li>
 *   <li>missing: set to M; affected if the risk range spans more than one level.</li>
 *   <li>degraded: low run at max(0, v−25), high run at min(100, v+25); affected if the range spans.</li>
 *   <li>incorrect: v+25 and v−25 (each only if within 0..100); affected if low risk ≠ baseline.</li>
 * </ul>
 * Also counts decision changes versus the baseline decision, downward/upward shifts and range widths.
 */
public final class V3PerturbationHarness {

    public enum Condition {
        MISSING("missing"), DEGRADED("degraded"), INCORRECT("incorrect");
        private final String key;
        Condition(String key) { this.key = key; }
        public String key() { return key; }
    }

    /** One perturbation run. {@code perturbedLow/High} are the signal values used in the low and high runs. */
    public record Run(String scenarioId, V3Signal signal, Condition condition, int originalValue,
                      int perturbedLow, int perturbedHigh, Level baselineRisk, V3Decision baselineDecision,
                      Level riskLow, Level riskHigh, V3Decision decision, boolean affected, boolean decisionChanged) {
        public int width() { return riskHigh.ordinal() - riskLow.ordinal(); }
        public boolean down() { return riskLow.ordinal() < baselineRisk.ordinal(); }
        public boolean up() {
            Level compared = condition == Condition.INCORRECT ? riskLow : riskHigh;
            return compared.ordinal() > baselineRisk.ordinal();
        }
    }

    /** Affected count over tests. */
    public record Count(int affected, int tests) {
        Count add(boolean hit) { return new Count(affected + (hit ? 1 : 0), tests + 1); }
    }

    public record ConditionSummary(int affected, int tests, double pct, int down, int up, int decisionChanged,
                                   SortedMap<String, Count> bySignal, SortedMap<Integer, Integer> widths) { }

    public record Result(List<String> eligibleScenarios, Map<Condition, ConditionSummary> conditions,
                         SortedMap<String, Map<Condition, Count>> byDimension, List<Run> runs) {
        public int eligible() { return eligibleScenarios.size(); }
        public ConditionSummary condition(Condition c) { return conditions.get(c); }
    }

    private final V3RiskModel model;

    public V3PerturbationHarness() { this(new V3RiskModel()); }

    public V3PerturbationHarness(V3RiskModel model) { this.model = Objects.requireNonNull(model, "model"); }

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
            for (V3Signal signal : V3Signal.values()) {
                SignalCell cell = v.get(signal);
                if (!cell.provenance().isEvidenced()) continue;
                int val = cell.value();

                V3RiskModel.Bounds missing = model.bounds(with(v, signal, SignalCell.missing()));
                runs.add(run(scenario, signal, Condition.MISSING, val, 0, 100, base, baseDecision,
                        missing.low(), missing.high()));

                int lo = Math.max(0, val - 25), hi = Math.min(100, val + 25);
                V3Evaluation degradedLow = model.bounds(with(v, signal, SignalCell.supported(lo))).low();
                V3Evaluation degradedHigh = model.bounds(with(v, signal, SignalCell.supported(hi))).high();
                runs.add(run(scenario, signal, Condition.DEGRADED, val, lo, hi, base, baseDecision, degradedLow, degradedHigh));

                for (int nv : new int[]{val + 25, val - 25}) {
                    if (nv < 0 || nv > 100) continue;
                    V3RiskModel.Bounds incorrect = model.bounds(with(v, signal, SignalCell.supported(nv)));
                    runs.add(run(scenario, signal, Condition.INCORRECT, val, nv, nv, base, baseDecision,
                            incorrect.low(), incorrect.high()));
                }
            }
        }
        return summarize(eligible, runs);
    }

    private static Run run(V3Scenario scenario, V3Signal signal, Condition condition, int original, int pLow, int pHigh,
                           Level base, V3Decision baseDecision, V3Evaluation low, V3Evaluation high) {
        V3Decision decision = V3RiskModel.decide(new V3RiskModel.Bounds(low, high, false));
        boolean affected = condition == Condition.INCORRECT ? low.risk() != base : low.risk() != high.risk();
        return new Run(scenario.scenarioId(), signal, condition, original, pLow, pHigh, base, baseDecision,
                low.risk(), high.risk(), decision, affected, decision != baseDecision);
    }

    private static Result summarize(List<String> eligible, List<Run> runs) {
        EnumMap<Condition, ConditionSummary> conditions = new EnumMap<>(Condition.class);
        SortedMap<String, Map<Condition, Count>> dims = new TreeMap<>();
        for (Condition c : Condition.values()) {
            int affected = 0, tests = 0, down = 0, up = 0, changed = 0;
            SortedMap<String, Count> bySignal = new TreeMap<>();
            SortedMap<Integer, Integer> widths = new TreeMap<>();
            for (Run r : runs) {
                if (r.condition() != c) continue;
                tests++;
                if (r.affected()) affected++;
                if (r.down()) down++;
                if (r.up()) up++;
                if (r.decisionChanged()) changed++;
                bySignal.merge(r.signal().id(), new Count(0, 0).add(r.affected()),
                        (a, b) -> new Count(a.affected() + b.affected(), a.tests() + b.tests()));
                if (c != Condition.INCORRECT) widths.merge(r.width(), 1, Integer::sum);
                dims.computeIfAbsent(r.signal().dimension(), k -> new EnumMap<>(Condition.class))
                        .merge(c, new Count(0, 0).add(r.affected()),
                                (a, b) -> new Count(a.affected() + b.affected(), a.tests() + b.tests()));
            }
            double pct = tests == 0 ? 0 : Math.round(1000.0 * affected / tests) / 10.0;
            conditions.put(c, new ConditionSummary(affected, tests, pct, down, up, changed,
                    Collections.unmodifiableSortedMap(bySignal), Collections.unmodifiableSortedMap(widths)));
        }
        return new Result(List.copyOf(eligible), Collections.unmodifiableMap(conditions),
                Collections.unmodifiableSortedMap(dims), List.copyOf(runs));
    }

    private static Map<V3Signal, SignalCell> with(Map<V3Signal, SignalCell> v, V3Signal signal, SignalCell cell) {
        EnumMap<V3Signal, SignalCell> copy = new EnumMap<>(v);
        copy.put(signal, cell);
        return copy;
    }
}
