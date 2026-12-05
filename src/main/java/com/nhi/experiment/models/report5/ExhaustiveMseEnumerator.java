package com.nhi.experiment.models.report5;

import java.util.*;
import java.util.function.Consumer;

/** Exhaustive signal-subset enumerator using the NHI5 max-severity decision matrix. */
public final class ExhaustiveMseEnumerator {
    public record Candidate(long mask, int retainedCount, List<SignalObservation> observations,
                            RevisedRiskResult result, boolean sameCategoryAsCompleteBaseline) {
        public Candidate { observations = List.copyOf(observations); }
    }

    public long subsetCount(List<SignalObservation> baseline) {
        return 1L << eligibleSignals(baseline).size();
    }

    /** Calls the consumer once per eligible subset, including the empty subset. */
    public void forEachCandidate(List<SignalObservation> completeBaseline, Consumer<Candidate> consumer) {
        Objects.requireNonNull(consumer, "consumer");
        EnumMap<SignalDefinition, SignalObservation> baseline = indexAndValidate(completeBaseline);
        List<SignalDefinition> eligible = eligibleSignals(completeBaseline);
        if (eligible.size() >= 63) throw new IllegalStateException("Subset mask supports fewer than 63 eligible signals");
        RevisedRiskCalculator calculator = new RevisedRiskCalculator();
        RevisedRiskResult baselineResult = calculator.calculate(completeBaseline);
        if (!baselineResult.isComplete()) throw new IllegalArgumentException("MSE baseline must be complete");
        String baselineCategory = baselineResult.matrixCategory();
        long count = 1L << eligible.size();
        for (long mask = 0; mask < count; mask++) {
            List<SignalObservation> subset = new ArrayList<>(18);
            int retained = 0;
            for (SignalDefinition signal : SignalDefinition.values()) {
                SignalObservation original = baseline.get(signal);
                if (original.status() == SignalStatus.NOT_APPLICABLE) {
                    subset.add(original);
                } else {
                    int index = eligible.indexOf(signal);
                    if ((mask & (1L << index)) != 0) {
                        subset.add(original);
                        retained++;
                    } else {
                        subset.add(SignalObservation.missing(signal));
                    }
                }
            }
            RevisedRiskResult result = calculator.calculate(subset);
            boolean exact = baselineCategory.equals(result.possibleCategoryMin())
                    && baselineCategory.equals(result.possibleCategoryMax());
            consumer.accept(new Candidate(mask, retained, subset, result, exact));
        }
    }

    private static EnumMap<SignalDefinition, SignalObservation> indexAndValidate(List<SignalObservation> observations) {
        Objects.requireNonNull(observations, "observations");
        EnumMap<SignalDefinition, SignalObservation> bySignal = new EnumMap<>(SignalDefinition.class);
        for (SignalObservation observation : observations) {
            if (bySignal.put(observation.signal(), observation) != null)
                throw new IllegalArgumentException("Duplicate signal: " + observation.signal());
        }
        if (bySignal.size() != SignalDefinition.values().length)
            throw new IllegalArgumentException("Expected all 18 signal slots");
        return bySignal;
    }

    private static List<SignalDefinition> eligibleSignals(List<SignalObservation> observations) {
        EnumMap<SignalDefinition, SignalObservation> bySignal = indexAndValidate(observations);
        return Arrays.stream(SignalDefinition.values())
                .filter(s -> bySignal.get(s).status() != SignalStatus.NOT_APPLICABLE).toList();
    }
}
