package com.nhi.experiment.nhi5;

import com.nhi.experiment.revised.SignalObservation;

import java.util.List;

/** Adjudicated NHI5 scenario and its 18 source signal observations. */
public record Nhi5Scenario(
        String scenarioId,
        String title,
        String description,
        String expectedAction,
        String expectedActionText,
        String groundTruthRationale,
        String groundTruthEvidenceReferences,
        String freezeStatus,
        List<Nhi5SignalInput> signals) {

    public Nhi5Scenario {
        signals = List.copyOf(signals);
    }

    public List<SignalObservation> observations() {
        return signals.stream().map(Nhi5SignalInput::toObservation).toList();
    }
}
