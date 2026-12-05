package com.nhi.experiment.models.report5.pipeline;

import com.nhi.experiment.models.report5.SignalDefinition;
import com.nhi.experiment.models.report5.SignalObservation;
import com.nhi.experiment.models.report5.SignalStatus;

/** Source-row representation loaded from src/main/resources/nhi5/scenarios.json. */
public record Nhi5SignalInput(
        String signalId,
        String dimensionId,
        String signalName,
        String applicability,
        Double score,
        String evidenceState,
        String groundTruthFact,
        String evidenceRequirement,
        String provenance,
        String sourceReference,
        String scoringStatus) {

    public SignalObservation toObservation() {
        SignalDefinition definition = SignalDefinition.fromId(signalId);
        SignalStatus status = SignalStatus.valueOf(evidenceState);
        return new SignalObservation(definition, score, status, groundTruthFact, provenance);
    }
}
