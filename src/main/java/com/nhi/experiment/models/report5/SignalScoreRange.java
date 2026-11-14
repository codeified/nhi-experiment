package com.nhi.experiment.models.report5;

/** Explicit lower/upper plausible signal-score bounds used in evidence-quality experiments. */
public record SignalScoreRange(int lower, int upper) {
    public SignalScoreRange {
        if (!DecisionMatrix.isAnchor(lower) || !DecisionMatrix.isAnchor(upper)) {
            throw new IllegalArgumentException("Signal score bounds must use NHI5 anchors 0, 25, 50, 75, or 100");
        }
        if (lower > upper) throw new IllegalArgumentException("Lower signal bound cannot exceed upper bound");
    }

    /** One-anchor degradation: allow the underlying signal to be one anchor above or below its nominal score. */
    public static SignalScoreRange oneAnchorAround(double nominalScore) {
        if (!DecisionMatrix.isAnchor(nominalScore)) {
            throw new IllegalArgumentException("Nominal score must use an NHI5 scoring anchor");
        }
        int score = (int) nominalScore;
        return new SignalScoreRange(Math.max(0, score - 25), Math.min(100, score + 25));
    }
}
