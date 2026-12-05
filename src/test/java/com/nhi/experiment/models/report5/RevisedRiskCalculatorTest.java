package com.nhi.experiment.models.report5;

import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class RevisedRiskCalculatorTest {
    private final RevisedRiskCalculator calculator = new RevisedRiskCalculator();

    @Test void maxesSignalsWithinDimensionsAndUsesTheFixedMatrix() {
        var inputs = RevisedRiskCalculator.completeBaseline(Map.of(
                SignalDefinition.D1_1_CRYPTOGRAPHIC_MECHANISM_STRENGTH, 25.0,
                SignalDefinition.D1_2_VALIDITY_LIFESPAN_ROTATION_GAPS, 75.0,
                SignalDefinition.D6_1_TARGET_SYSTEM_CRITICALITY_DEPENDENCY_BREADTH, 75.0
        ), Set.of());
        var result = calculator.calculate(inputs);
        assertTrue(result.isComplete());
        assertEquals(75, result.dimensionMin().get(ParentDimension.D1_AUTHENTICATION_CREDENTIAL));
        assertEquals(75, result.likelihoodMin());
        assertEquals(75, result.consequenceMin());
        assertEquals("HIGH", result.matrixCategory()); // High likelihood x high consequence.
        assertEquals("HIGH", result.finalAction());
    }

    @Test void criticalLikelihoodAndCriticalConsequenceProduceCritical() {
        var inputs = RevisedRiskCalculator.completeBaseline(Map.of(
                SignalDefinition.D4_1_ENTITLEMENT_SCOPE_ROLE_ASSIGNMENT_EXTENT, 100.0,
                SignalDefinition.D6_1_TARGET_SYSTEM_CRITICALITY_DEPENDENCY_BREADTH, 100.0
        ), Set.of());
        assertEquals("CRITICAL", calculator.calculate(inputs).matrixCategory());
    }

    @Test void missingIsNotZeroAndCreatesSeparateEvidenceGapActionAndMatrixBounds() {
        var inputs = RevisedRiskCalculator.completeBaseline(Map.of(
                SignalDefinition.D1_1_CRYPTOGRAPHIC_MECHANISM_STRENGTH, 75.0,
                SignalDefinition.D6_1_TARGET_SYSTEM_CRITICALITY_DEPENDENCY_BREADTH, 25.0
        ), Set.of());
        var perturbed = new ArrayList<>(inputs);
        perturbed.replaceAll(o -> o.signal() == SignalDefinition.D5_2_CODE_LOGS_ASSET_DISCOVERY_LEAKS
                ? SignalObservation.missing(o.signal()) : o);
        var result = calculator.calculate(perturbed);
        assertFalse(result.isComplete());
        assertEquals("UNRESOLVED", result.matrixCategory());
        assertEquals(75, result.likelihoodMin());
        assertEquals(100, result.likelihoodMax());
        assertEquals("INVESTIGATE — EVIDENCE_GAP", result.finalAction());
        assertEquals("EVIDENCE_GAP", result.decisionBasis());
        assertTrue(result.uncertainSignals().contains(SignalDefinition.D5_2_CODE_LOGS_ASSET_DISCOVERY_LEAKS));
    }

    @Test void degradedEvidenceRetainsNominalScoreButUsesExplicitOneAnchorInterval() {
        var inputs = RevisedRiskCalculator.completeBaseline(Map.of(
                SignalDefinition.D1_1_CRYPTOGRAPHIC_MECHANISM_STRENGTH, 50.0,
                SignalDefinition.D6_1_TARGET_SYSTEM_CRITICALITY_DEPENDENCY_BREADTH, 50.0
        ), Set.of());
        var degraded = new ArrayList<>(inputs);
        degraded.replaceAll(o -> o.signal() == SignalDefinition.D1_1_CRYPTOGRAPHIC_MECHANISM_STRENGTH
                ? new SignalObservation(o.signal(), o.score(), SignalStatus.DEGRADED,
                    "One-anchor degradation test", o.provenance()) : o);

        var result = calculator.calculate(degraded, Map.of(
                SignalDefinition.D1_1_CRYPTOGRAPHIC_MECHANISM_STRENGTH,
                new SignalScoreRange(25, 75)));

        assertFalse(result.isComplete());
        assertEquals(25, result.likelihoodMin());
        assertEquals(75, result.likelihoodMax());
        assertEquals(50, result.consequenceMin());
        assertEquals(50, result.consequenceMax());
        assertEquals("UNRESOLVED", result.matrixCategory());
        assertEquals("INVESTIGATE", result.possibleCategoryMin());
        assertEquals("HIGH", result.possibleCategoryMax());
        assertEquals("INVESTIGATE — EVIDENCE_GAP", result.finalAction());
        assertTrue(result.uncertainSignals().contains(SignalDefinition.D1_1_CRYPTOGRAPHIC_MECHANISM_STRENGTH));
        assertEquals(new SignalScoreRange(25, 75), SignalScoreRange.oneAnchorAround(50));
        assertEquals(new SignalScoreRange(0, 25), SignalScoreRange.oneAnchorAround(0));
        assertEquals(new SignalScoreRange(75, 100), SignalScoreRange.oneAnchorAround(100));
    }

    @Test void degradedEvidenceWithoutAnExplicitIntervalRemainsFullyUnknown() {
        var inputs = RevisedRiskCalculator.completeBaseline(Map.of(
                SignalDefinition.D1_1_CRYPTOGRAPHIC_MECHANISM_STRENGTH, 50.0
        ), Set.of());
        var degraded = new ArrayList<>(inputs);
        degraded.replaceAll(o -> o.signal() == SignalDefinition.D1_1_CRYPTOGRAPHIC_MECHANISM_STRENGTH
                ? new SignalObservation(o.signal(), o.score(), SignalStatus.DEGRADED,
                    "Unspecified degradation", o.provenance()) : o);
        var result = calculator.calculate(degraded);
        assertEquals(0, result.likelihoodMin());
        assertEquals(100, result.likelihoodMax());
    }

    @Test void undetectedIncorrectEvidenceIsConsumedAsWrongPointEstimateButNotCountedAsVerified() {
        var inputs = RevisedRiskCalculator.completeBaseline(Map.of(
                SignalDefinition.D1_1_CRYPTOGRAPHIC_MECHANISM_STRENGTH, 75.0,
                SignalDefinition.D6_1_TARGET_SYSTEM_CRITICALITY_DEPENDENCY_BREADTH, 50.0
        ), Set.of());
        var incorrect = new ArrayList<>(inputs);
        incorrect.replaceAll(o -> o.signal() == SignalDefinition.D1_1_CRYPTOGRAPHIC_MECHANISM_STRENGTH
                ? new SignalObservation(o.signal(), 50.0, SignalStatus.INCORRECT_UNDETECTED,
                    "Deliberately under-reported by one anchor; not detected by consuming system.", o.provenance()) : o);

        var result = calculator.calculate(incorrect);
        var altered = incorrect.stream().filter(o -> o.signal() == SignalDefinition.D1_1_CRYPTOGRAPHIC_MECHANISM_STRENGTH)
                .findFirst().orElseThrow();
        assertTrue(result.isComplete());
        assertEquals("INVESTIGATE", result.matrixCategory());
        assertEquals("INVESTIGATE", result.finalAction());
        assertFalse(altered.isUncertain());
        assertFalse(altered.countsAsVerifiedEvidence());
        assertTrue(altered.isIncorrectButAccepted());
    }

    @Test void detectedIncorrectEvidenceRemainsUncertainAndRoutesToEvidenceGapAction() {
        var inputs = RevisedRiskCalculator.completeBaseline(Map.of(
                SignalDefinition.D1_1_CRYPTOGRAPHIC_MECHANISM_STRENGTH, 75.0,
                SignalDefinition.D6_1_TARGET_SYSTEM_CRITICALITY_DEPENDENCY_BREADTH, 50.0
        ), Set.of());
        var incorrect = new ArrayList<>(inputs);
        incorrect.replaceAll(o -> o.signal() == SignalDefinition.D1_1_CRYPTOGRAPHIC_MECHANISM_STRENGTH
                ? new SignalObservation(o.signal(), 50.0, SignalStatus.INCORRECT,
                    "Incorrect evidence was detected and flagged.", o.provenance()) : o);
        var result = calculator.calculate(incorrect);
        assertFalse(result.isComplete());
        assertEquals("UNRESOLVED", result.matrixCategory());
        assertEquals("INVESTIGATE — EVIDENCE_GAP", result.finalAction());
    }

    @Test void structuralNaIsExcludedAndDecisionMatrixAnchorsAreExplicit() {
        var inputs = RevisedRiskCalculator.completeBaseline(Map.of(), Set.of(
                SignalDefinition.D1_3_CREDENTIAL_SHARING_MULTI_TENANT_REUSE));
        var result = calculator.calculate(inputs);
        assertTrue(result.isComplete());
        assertEquals("LOW", DecisionMatrix.lookup(0,0));
        assertEquals("MONITOR_REMEDIATE", DecisionMatrix.lookup(25,25));
        assertEquals("INVESTIGATE", DecisionMatrix.lookup(50,50));
        assertEquals("HIGH", DecisionMatrix.lookup(75,75));
        assertEquals("CRITICAL", DecisionMatrix.lookup(100,100));
        assertEquals("INVESTIGATE", DecisionMatrix.lookup(100,0));
    }

    @Test void exhaustiveEnumeratorStreamsEverySubset() {
        var inputs = RevisedRiskCalculator.completeBaseline(Map.of(), Set.of(
                SignalDefinition.D1_3_CREDENTIAL_SHARING_MULTI_TENANT_REUSE));
        var enumerator = new ExhaustiveMseEnumerator();
        assertEquals(1L << 17, enumerator.subsetCount(inputs));
        long[] seen = {0};
        enumerator.forEachCandidate(inputs, c -> seen[0]++);
        assertEquals(1L << 17, seen[0]);
    }
}
