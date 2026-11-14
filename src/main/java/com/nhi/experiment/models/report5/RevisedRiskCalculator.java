package com.nhi.experiment.models.report5;

import java.util.*;

/**
 * NHI5 six-dimension engine.
 * Signal -> dimension uses MAX. L = MAX(D1..D5), C = MAX(D6.1,D6.2),
 * then a fixed 5x5 ordinal decision-matrix lookup.
 */
public final class RevisedRiskCalculator {

    public RevisedRiskResult calculate(Collection<SignalObservation> observations) {
        return calculate(observations, Map.of());
    }

    /**
     * Calculate a decision using optional explicit uncertainty intervals for non-missing signals.
     * A DEGRADED/STALE/INCORRECT observation without an interval remains conservatively bounded
     * by 0..100. The interval map is intended for controlled, documented sensitivity treatments.
     */
    public RevisedRiskResult calculate(Collection<SignalObservation> observations,
                                        Map<SignalDefinition, SignalScoreRange> uncertaintyRanges) {
        Objects.requireNonNull(observations, "observations");
        Objects.requireNonNull(uncertaintyRanges, "uncertaintyRanges");
        EnumMap<SignalDefinition, SignalObservation> bySignal = new EnumMap<>(SignalDefinition.class);
        for (SignalObservation observation : observations) {
            Objects.requireNonNull(observation, "signal observation");
            if (bySignal.put(observation.signal(), observation) != null)
                throw new IllegalArgumentException("Duplicate signal: " + observation.signal());
        }
        if (bySignal.size() != SignalDefinition.values().length)
            throw new IllegalArgumentException("Exactly 18 signal slots are required; use NOT_APPLICABLE for structural exclusions.");
        for (SignalDefinition signal : SignalDefinition.values()) {
            if (!bySignal.containsKey(signal)) throw new IllegalArgumentException("Missing signal slot: " + signal.id());
        }
        for (SignalDefinition signal : uncertaintyRanges.keySet()) {
            SignalObservation observation = bySignal.get(signal);
            if (observation == null || !observation.isUncertain()) {
                throw new IllegalArgumentException("Uncertainty interval requires an uncertain observation: " + signal.id());
            }
            if (observation.score() != null && (observation.score() < uncertaintyRanges.get(signal).lower()
                    || observation.score() > uncertaintyRanges.get(signal).upper())) {
                throw new IllegalArgumentException("Uncertainty interval must contain the retained nominal score: " + signal.id());
            }
        }

        EnumSet<SignalDefinition> uncertain = EnumSet.noneOf(SignalDefinition.class);
        EnumMap<ParentDimension, Integer> lower = new EnumMap<>(ParentDimension.class);
        EnumMap<ParentDimension, Integer> upper = new EnumMap<>(ParentDimension.class);
        for (ParentDimension parent : ParentDimension.values()) {
            int lowerMax = 0;
            int upperMax = 0;
            boolean hasApplicable = false;
            for (SignalObservation observation : bySignal.values()) {
                if (observation.signal().parent() != parent || observation.status() == SignalStatus.NOT_APPLICABLE) continue;
                hasApplicable = true;
                if (observation.isUncertain()) {
                    uncertain.add(observation.signal());
                    SignalScoreRange range = uncertaintyRanges.get(observation.signal());
                    if (range == null) {
                        // Missing/undefined uncertainty remains fully unknown, never zero.
                        lowerMax = Math.max(lowerMax, 0);
                        upperMax = 100;
                    } else {
                        if (observation.status() == SignalStatus.MISSING || observation.status() == SignalStatus.NOT_APPLICABLE)
                            throw new IllegalArgumentException("Explicit score interval is not valid for " + observation.status());
                        lowerMax = Math.max(lowerMax, range.lower());
                        upperMax = Math.max(upperMax, range.upper());
                    }
                } else if (observation.score() != null) {
                    int score = observation.score().intValue();
                    lowerMax = Math.max(lowerMax, score);
                    upperMax = Math.max(upperMax, score);
                }
            }
            // A parent made entirely N/A is structurally empty and contributes zero.
            lower.put(parent, hasApplicable ? lowerMax : 0);
            upper.put(parent, hasApplicable ? upperMax : 0);
        }

        int supported = (int) bySignal.values().stream().filter(SignalObservation::countsAsVerifiedEvidence).count();
        int assumed = (int) bySignal.values().stream().filter(o -> o.status() == SignalStatus.ASSUMED_NORMAL).count();
        int notApplicable = (int) bySignal.values().stream().filter(o -> o.status() == SignalStatus.NOT_APPLICABLE).count();

        int likelihoodMin = maxLikelihood(lower);
        int likelihoodMax = maxLikelihood(upper);
        int consequenceMin = lower.get(ParentDimension.D6_POTENTIAL_IMPACT_BLAST_RADIUS);
        int consequenceMax = upper.get(ParentDimension.D6_POTENTIAL_IMPACT_BLAST_RADIUS);
        String lowCategory = DecisionMatrix.lookup(likelihoodMin, consequenceMin);
        String highCategory = DecisionMatrix.lookup(likelihoodMax, consequenceMax);
        boolean complete = uncertain.isEmpty();
        String matrixCategory = complete ? lowCategory : DecisionMatrix.UNRESOLVED;
        String finalAction = complete ? matrixCategory : DecisionMatrix.EVIDENCE_GAP_ACTION;
        String decisionBasis = complete ? "L_C_MATRIX" : "EVIDENCE_GAP";

        return new RevisedRiskResult(complete, lower, upper,
                likelihoodMin, likelihoodMax, consequenceMin, consequenceMax,
                matrixCategory, lowCategory, highCategory, finalAction, decisionBasis,
                uncertain, supported, assumed, notApplicable);
    }

    private static int maxLikelihood(Map<ParentDimension, Integer> values) {
        return Math.max(values.get(ParentDimension.D1_AUTHENTICATION_CREDENTIAL),
                Math.max(values.get(ParentDimension.D2_CONFIGURATION_LIFECYCLE),
                        Math.max(values.get(ParentDimension.D3_BEHAVIOR_SECURITY_FINDINGS),
                                Math.max(values.get(ParentDimension.D4_EFFECTIVE_ACCESS_CAPABILITY),
                                        values.get(ParentDimension.D5_EXPOSURE_UNAUTHORIZED_USE_PATH)))));
    }

    /** Create all 18 signal slots; absent applicable signals are explicitly ASSUMED_NORMAL, not verified evidence. */
    public static List<SignalObservation> completeBaseline(Map<SignalDefinition, Double> scenarioScores,
                                                            Set<SignalDefinition> notApplicable) {
        Objects.requireNonNull(scenarioScores, "scenarioScores");
        Objects.requireNonNull(notApplicable, "notApplicable");
        List<SignalObservation> result = new ArrayList<>();
        for (SignalDefinition signal : SignalDefinition.values()) {
            if (notApplicable.contains(signal)) {
                result.add(SignalObservation.notApplicable(signal, "Structurally not applicable; rationale required."));
            } else if (scenarioScores.containsKey(signal)) {
                result.add(new SignalObservation(signal, scenarioScores.get(signal), SignalStatus.SCENARIO_SUPPORTED,
                        "Score supplied from scenario-supported facts/approved anchors.", "Test fixture"));
            } else {
                result.add(SignalObservation.assumedNormal(signal));
            }
        }
        return List.copyOf(result);
    }
}
