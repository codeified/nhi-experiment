package com.nhi.experiment.experiments.mse;

import com.nhi.experiment.data.V3Arm;
import com.nhi.experiment.data.V3Scenario;
import com.nhi.experiment.models.common.Level;
import com.nhi.experiment.models.common.Provenance;
import com.nhi.experiment.models.common.SignalCell;
import com.nhi.experiment.models.common.V3Decision;
import com.nhi.experiment.models.common.V3Signal;
import com.nhi.experiment.models.v3.V3Assessment;
import com.nhi.experiment.models.v3.V3RiskModel;

import java.util.*;
import java.util.function.Consumer;

/**
 * Step 4: minimum sufficient evidence (MSE), following the Report 5 method
 * ({@code Nhi5ExperimentRunner.findMse}) applied to model v3.
 *
 * <p>Baselines: the Arm 1 scenarios whose risk is a single level (the section 8 set). For each one,
 * choose which signals to keep; every other selectable signal becomes Missing (0..100). NA stays NA
 * and signals already Missing stay Missing. Set sizes are searched from 0 upwards; the first size
 * with at least one passing set is the MSE, and every passing set of that size is recorded.
 *
 * <ul>
 *   <li><b>Priority floor:</b> the lowest possible risk is at least the baseline risk level.
 *       (The risk level, not the decision: the evidence-gap rule keeps a gap decision at
 *       INVESTIGATE or above, which would make the test pass with no evidence for baselines at
 *       or below Moderate.)</li>
 *   <li><b>Exact category:</b> lowest and highest possible risk both equal the baseline level
 *       (no evidence gap, so the decision is also unchanged).</li>
 *   <li><b>Evidence only:</b> only evidenced signals (S, S0, R) can be kept; assumed values (A)
 *       become Missing. <b>Assumption inclusive:</b> assumed values can be kept as well.</li>
 * </ul>
 *
 * <p>Whether the action text matches the baseline is reported per set but is not part of the test.
 * Because of R11, passing is not guaranteed to hold for supersets of a passing set; the search is
 * exhaustive per size, so the minimum is still exact.
 */
public final class V3MseAnalysis {

    public enum Definition {
        PRIORITY_FLOOR_EVIDENCE_ONLY(false, false, "Priority floor, evidence only"),
        PRIORITY_FLOOR_ASSUMPTION_INCLUSIVE(false, true, "Priority floor, assumption inclusive"),
        EXACT_CATEGORY_EVIDENCE_ONLY(true, false, "Exact category, evidence only"),
        EXACT_CATEGORY_ASSUMPTION_INCLUSIVE(true, true, "Exact category, assumption inclusive");

        private final boolean exact;
        private final boolean assumptionInclusive;
        private final String label;

        Definition(boolean exact, boolean assumptionInclusive, String label) {
            this.exact = exact;
            this.assumptionInclusive = assumptionInclusive;
            this.label = label;
        }

        public boolean exact() { return exact; }
        public boolean assumptionInclusive() { return assumptionInclusive; }
        public String label() { return label; }

        boolean selectable(Provenance p) {
            return switch (p) {
                case S, S0, R -> true;
                case A -> assumptionInclusive;
                case M, NA -> false;
            };
        }

        boolean accepts(V3RiskModel.Bounds b, Level baseline) {
            if (exact) return b.low().risk() == baseline && b.high().risk() == baseline;
            return b.low().risk().ordinal() >= baseline.ordinal();
        }
    }

    /** One minimum set and the result it produces. */
    public record MinimumSet(List<V3Signal> retained, Level riskLow, Level riskHigh, V3Decision decision,
                             boolean damageFloorApplied, String actionText, boolean actionTextMatchesBaseline) { }

    public record ScenarioResult(String scenarioId, String title, Definition definition,
                                 Map<V3Signal, SignalCell> baselineVector, Level baselineRisk,
                                 V3Decision baselineDecision, String baselineActionText,
                                 List<V3Signal> selectable, int minimumSize, List<MinimumSet> sets) {
        public boolean achievable() { return !sets.isEmpty(); }

        /** Signals present in every minimum set: no alternative can do without them. */
        public Set<V3Signal> essential() {
            if (sets.isEmpty()) return Set.of();
            EnumSet<V3Signal> common = EnumSet.noneOf(V3Signal.class);
            common.addAll(sets.getFirst().retained());
            for (MinimumSet s : sets) common.retainAll(s.retained());
            return common;
        }

        /** Signals present in at least one minimum set. */
        public Set<V3Signal> appearing() {
            EnumSet<V3Signal> all = EnumSet.noneOf(V3Signal.class);
            for (MinimumSet s : sets) all.addAll(s.retained());
            return all;
        }
    }

    public record Aggregate(Definition definition, int scenarios, int achievable, double average,
                            double median, int min, int max) { }

    public record Result(List<String> eligibleScenarios, List<ScenarioResult> results, List<Aggregate> aggregates) {
        public List<ScenarioResult> forDefinition(Definition d) {
            return results.stream().filter(r -> r.definition() == d).toList();
        }
        public ScenarioResult get(String scenarioId, Definition d) {
            return results.stream().filter(r -> r.definition() == d && r.scenarioId().equals(scenarioId))
                    .findFirst().orElseThrow();
        }
    }

    private final V3RiskModel model;

    public V3MseAnalysis(V3RiskModel model) { this.model = Objects.requireNonNull(model, "model"); }

    public Result run(List<V3Scenario> scenarios) {
        List<String> eligible = new ArrayList<>();
        List<ScenarioResult> results = new ArrayList<>();
        for (V3Scenario scenario : scenarios) {
            Map<V3Signal, SignalCell> v = scenario.vector(V3Arm.ARM1);
            V3Assessment baseline = model.assess(v);
            if (baseline.evidenceGap()) continue;
            eligible.add(scenario.scenarioId());
            for (Definition d : Definition.values()) results.add(search(scenario, v, baseline, d));
        }
        List<Aggregate> aggregates = new ArrayList<>();
        for (Definition d : Definition.values()) {
            List<ScenarioResult> rows = results.stream().filter(r -> r.definition() == d).toList();
            aggregates.add(aggregate(d, rows));
        }
        return new Result(List.copyOf(eligible), List.copyOf(results), List.copyOf(aggregates));
    }

    /** Search one scenario under one definition. Package-private for tests. */
    public ScenarioResult search(V3Scenario scenario, Map<V3Signal, SignalCell> v, V3Assessment baseline, Definition d) {
        Level base = baseline.riskLow();
        List<V3Signal> selectable = Arrays.stream(V3Signal.values())
                .filter(s -> d.selectable(v.get(s).provenance())).toList();
        for (int size = 0; size <= selectable.size(); size++) {
            List<MinimumSet> sets = new ArrayList<>();
            combinations(selectable, size, 0, new ArrayList<>(), chosen -> {
                Map<V3Signal, SignalCell> subset = subset(v, d, chosen);
                V3RiskModel.Bounds b = model.bounds(subset);
                if (d.accepts(b, base)) {
                    V3Assessment a = model.assess(subset);
                    sets.add(new MinimumSet(List.copyOf(chosen), a.riskLow(), a.riskHigh(), a.decision(),
                            a.damageFloorApplied(), a.actionText(), a.actionText().equals(baseline.actionText())));
                }
            });
            if (!sets.isEmpty()) {
                return new ScenarioResult(scenario.scenarioId(), scenario.title(), d, v, base, baseline.decision(),
                        baseline.actionText(), selectable, size, List.copyOf(sets));
            }
        }
        return new ScenarioResult(scenario.scenarioId(), scenario.title(), d, v, base, baseline.decision(),
                baseline.actionText(), selectable, -1, List.of());
    }

    /** Keep the chosen signals; other selectable signals and (evidence-only) assumed values become Missing. */
    public static Map<V3Signal, SignalCell> subset(Map<V3Signal, SignalCell> v, Definition d, Collection<V3Signal> kept) {
        EnumMap<V3Signal, SignalCell> out = new EnumMap<>(V3Signal.class);
        for (V3Signal s : V3Signal.values()) {
            SignalCell cell = v.get(s);
            Provenance p = cell.provenance();
            boolean dropped = (d.selectable(p) && !kept.contains(s)) || (p == Provenance.A && !d.assumptionInclusive());
            out.put(s, dropped ? SignalCell.missing() : cell);
        }
        return out;
    }

    private static void combinations(List<V3Signal> items, int remaining, int start, List<V3Signal> chosen,
                                     Consumer<List<V3Signal>> consumer) {
        if (remaining == 0) { consumer.accept(chosen); return; }
        for (int i = start; i <= items.size() - remaining; i++) {
            chosen.add(items.get(i));
            combinations(items, remaining - 1, i + 1, chosen, consumer);
            chosen.removeLast();
        }
    }

    private static Aggregate aggregate(Definition d, List<ScenarioResult> rows) {
        List<Integer> found = rows.stream().filter(ScenarioResult::achievable).map(ScenarioResult::minimumSize).sorted().toList();
        double avg = found.stream().mapToInt(Integer::intValue).average().orElse(0);
        double median = found.isEmpty() ? 0 : found.size() % 2 == 1 ? found.get(found.size() / 2)
                : (found.get(found.size() / 2 - 1) + found.get(found.size() / 2)) / 2.0;
        return new Aggregate(d, rows.size(), found.size(), avg, median,
                found.isEmpty() ? -1 : found.getFirst(), found.isEmpty() ? -1 : found.getLast());
    }
}
