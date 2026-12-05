package com.nhi.experiment.models.report5;

import java.util.Map;
import java.util.Set;

/** Result of max-severity aggregation and the ordinal L-C decision matrix. */
public record RevisedRiskResult(
        boolean complete,
        Map<ParentDimension, Integer> dimensionMin,
        Map<ParentDimension, Integer> dimensionMax,
        Integer likelihoodMin,
        Integer likelihoodMax,
        Integer consequenceMin,
        Integer consequenceMax,
        String matrixCategory,
        String possibleCategoryMin,
        String possibleCategoryMax,
        String finalAction,
        String decisionBasis,
        Set<SignalDefinition> uncertainSignals,
        int scenarioSupportedSignals,
        int assumedNormalSignals,
        int notApplicableSignals) {

    public RevisedRiskResult {
        dimensionMin = Map.copyOf(dimensionMin);
        dimensionMax = Map.copyOf(dimensionMax);
        uncertainSignals = Set.copyOf(uncertainSignals);
    }

    public boolean isComplete() { return complete; }
    public boolean hasEvidenceGap() { return !uncertainSignals.isEmpty(); }
}
