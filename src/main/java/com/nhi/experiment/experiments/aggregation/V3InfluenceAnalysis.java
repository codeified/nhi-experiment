package com.nhi.experiment.experiments.aggregation;

import com.nhi.experiment.experiments.mse.V3MseAnalysis;
import com.nhi.experiment.experiments.perturbation.V3DimensionRemoval;
import com.nhi.experiment.experiments.report5protocol.V3PerturbationHarness;
import com.nhi.experiment.models.common.V3Signal;

import com.nhi.experiment.experiments.mse.V3MseAnalysis.Definition;
import com.nhi.experiment.experiments.report5protocol.V3PerturbationHarness.Condition;

import java.util.*;

/**
 * Factor influence, combining steps 2–4 for the same Arm 1 baseline set.
 *
 * <p>Per signal: how often perturbing it alone (missing, degraded, incorrect) changed the decision,
 * and in how many scenarios it is <i>essential</i> to the MSE (present in every minimum set) or
 * <i>appears</i> in at least one minimum set. Signals are ranked by total decision changes, then by
 * essential count under the priority-floor evidence-only MSE, then by essential count under the
 * exact-category assumption-inclusive MSE, then by signal order.
 *
 * <p>Per dimension: decision changes when the whole dimension is removed (step 2), the sum of its
 * signals' decision changes, and the number of scenarios in which at least one of its signals is
 * essential to the MSE. Dimensions are ranked by removal decision changes, then by signal decision
 * changes.
 */
public final class V3InfluenceAnalysis {

    public record SignalInfluence(int rank, V3Signal signal, int evidencedScenarios,
                                  Map<Condition, Integer> decisionChanged, Map<Condition, Integer> tests,
                                  Map<Definition, Integer> essential, Map<Definition, Integer> appearing) {
        public int totalDecisionChanged() { return decisionChanged.values().stream().mapToInt(Integer::intValue).sum(); }
        public int totalTests() { return tests.values().stream().mapToInt(Integer::intValue).sum(); }
    }

    public record DimensionInfluence(int rank, String dimension, int removalTests, int removalDecisionChanged,
                                     int removalAffected, int signalDecisionChanged, int signalTests,
                                     Map<Definition, Integer> scenariosWithEssentialSignal) { }

    public record Result(List<SignalInfluence> signals, List<DimensionInfluence> dimensions) { }

    public Result run(V3DimensionRemoval.Result dimensions, V3PerturbationHarness.Result perturbation,
                      V3MseAnalysis.Result mse) {
        List<SignalInfluence> signals = new ArrayList<>();
        for (V3Signal signal : V3Signal.values()) {
            EnumMap<Condition, Integer> changed = new EnumMap<>(Condition.class);
            EnumMap<Condition, Integer> tests = new EnumMap<>(Condition.class);
            for (Condition c : Condition.values()) { changed.put(c, 0); tests.put(c, 0); }
            Set<String> evidenced = new TreeSet<>();
            for (V3PerturbationHarness.Run r : perturbation.runs()) {
                if (r.signal() != signal) continue;
                evidenced.add(r.scenarioId());
                tests.merge(r.condition(), 1, Integer::sum);
                if (r.decisionChanged()) changed.merge(r.condition(), 1, Integer::sum);
            }
            EnumMap<Definition, Integer> essential = new EnumMap<>(Definition.class);
            EnumMap<Definition, Integer> appearing = new EnumMap<>(Definition.class);
            for (Definition d : Definition.values()) {
                List<V3MseAnalysis.ScenarioResult> rows = mse.forDefinition(d);
                essential.put(d, (int) rows.stream().filter(r -> r.essential().contains(signal)).count());
                appearing.put(d, (int) rows.stream().filter(r -> r.appearing().contains(signal)).count());
            }
            signals.add(new SignalInfluence(0, signal, evidenced.size(), changed, tests, essential, appearing));
        }
        Comparator<SignalInfluence> signalOrder = Comparator
                .comparingInt(SignalInfluence::totalDecisionChanged).reversed()
                .thenComparing(Comparator.comparingInt((SignalInfluence s) -> s.essential().get(Definition.PRIORITY_FLOOR_EVIDENCE_ONLY)).reversed())
                .thenComparing(Comparator.comparingInt((SignalInfluence s) -> s.essential().get(Definition.EXACT_CATEGORY_ASSUMPTION_INCLUSIVE)).reversed())
                .thenComparing(s -> s.signal().ordinal());
        signals.sort(signalOrder);
        List<SignalInfluence> rankedSignals = new ArrayList<>();
        for (int i = 0; i < signals.size(); i++) {
            SignalInfluence s = signals.get(i);
            rankedSignals.add(new SignalInfluence(i + 1, s.signal(), s.evidencedScenarios(), s.decisionChanged(),
                    s.tests(), s.essential(), s.appearing()));
        }

        List<DimensionInfluence> dims = new ArrayList<>();
        for (String dimension : V3DimensionRemoval.DIMENSIONS) {
            List<V3DimensionRemoval.Run> removal = dimensions.runs().stream().filter(r -> r.dimension().equals(dimension)).toList();
            int sigChanged = 0, sigTests = 0;
            for (SignalInfluence s : rankedSignals) {
                if (!s.signal().dimension().equals(dimension)) continue;
                sigChanged += s.totalDecisionChanged();
                sigTests += s.totalTests();
            }
            EnumMap<Definition, Integer> withEssential = new EnumMap<>(Definition.class);
            for (Definition d : Definition.values()) {
                withEssential.put(d, (int) mse.forDefinition(d).stream()
                        .filter(r -> r.essential().stream().anyMatch(s -> s.dimension().equals(dimension))).count());
            }
            dims.add(new DimensionInfluence(0, dimension, removal.size(),
                    (int) removal.stream().filter(V3DimensionRemoval.Run::decisionChanged).count(),
                    (int) removal.stream().filter(V3DimensionRemoval.Run::affected).count(),
                    sigChanged, sigTests, withEssential));
        }
        dims.sort(Comparator.comparingInt(DimensionInfluence::removalDecisionChanged).reversed()
                .thenComparing(Comparator.comparingInt(DimensionInfluence::signalDecisionChanged).reversed())
                .thenComparing(DimensionInfluence::dimension));
        List<DimensionInfluence> rankedDims = new ArrayList<>();
        for (int i = 0; i < dims.size(); i++) {
            DimensionInfluence d = dims.get(i);
            rankedDims.add(new DimensionInfluence(i + 1, d.dimension(), d.removalTests(), d.removalDecisionChanged(),
                    d.removalAffected(), d.signalDecisionChanged(), d.signalTests(), d.scenariosWithEssentialSignal()));
        }
        return new Result(List.copyOf(rankedSignals), List.copyOf(rankedDims));
    }
}
