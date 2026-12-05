package com.nhi.experiment.models.report5;

import java.util.Objects;

/** One signal value with its status, ground-truth fact, and provenance. */
public record SignalObservation(
        SignalDefinition signal,
        Double score,
        SignalStatus status,
        String rationale,
        String provenance) {

    public SignalObservation {
        Objects.requireNonNull(signal, "signal");
        Objects.requireNonNull(status, "status");
        rationale = rationale == null ? "" : rationale;
        provenance = provenance == null ? "" : provenance;
        if (score != null && (!Double.isFinite(score) || score < 0 || score > 100))
            throw new IllegalArgumentException("Signal score must be between 0 and 100");
        if (score != null && !DecisionMatrix.isAnchor(score))
            throw new IllegalArgumentException("NHI5 signal score must be one of 0, 25, 50, 75, 100");
        if ((status == SignalStatus.MISSING || status == SignalStatus.NOT_APPLICABLE) && score != null)
            throw new IllegalArgumentException(status + " signal must have null score");
        if (status != SignalStatus.MISSING && status != SignalStatus.NOT_APPLICABLE && score == null)
            throw new IllegalArgumentException("Scored signal status requires a numeric score");
        if (status == SignalStatus.ASSUMED_NORMAL && score != 0.0)
            throw new IllegalArgumentException("ASSUMED_NORMAL must be score 0");
    }

    public SignalObservation(SignalDefinition signal, Double score, SignalStatus status, String rationale) {
        this(signal, score, status, rationale, "");
    }

    public boolean countsAsVerifiedEvidence() { return status == SignalStatus.SCENARIO_SUPPORTED; }
    /** True when a deliberately incorrect value is nevertheless consumed as a point estimate. */
    public boolean isIncorrectButAccepted() { return status == SignalStatus.INCORRECT_UNDETECTED; }
    public boolean isApplicable() { return status != SignalStatus.NOT_APPLICABLE; }
    public boolean isUncertain() {
        return status == SignalStatus.MISSING || status == SignalStatus.STALE
                || status == SignalStatus.DEGRADED || status == SignalStatus.INCORRECT;
    }

    public static SignalObservation assumedNormal(SignalDefinition signal) {
        return new SignalObservation(signal, 0.0, SignalStatus.ASSUMED_NORMAL,
                "Baseline-only default; scenario does not specify a value; not observed/verified.",
                "Researcher baseline convention");
    }

    public static SignalObservation missing(SignalDefinition signal) {
        return new SignalObservation(signal, null, SignalStatus.MISSING,
                "Evidence removed or unavailable; never interpreted as zero.", "Perturbation operation");
    }

    public static SignalObservation notApplicable(SignalDefinition signal, String reason) {
        return new SignalObservation(signal, null, SignalStatus.NOT_APPLICABLE, reason, "Scenario structural applicability");
    }

    public SignalObservation withStatus(SignalStatus newStatus, Double newScore, String newRationale) {
        return new SignalObservation(signal, newScore, newStatus, newRationale, provenance);
    }
}
