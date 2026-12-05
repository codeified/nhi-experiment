package com.nhi.experiment.models.common;

import com.nhi.experiment.models.v3.V3RiskModel;

import java.util.Objects;

/**
 * One signal's provenance and its low/high values (SPEC_v3 section 4 table).
 * For NA the values are ignored; the signal is excluded from both vectors.
 */
public record SignalCell(Provenance provenance, int low, int high) {

    public SignalCell {
        Objects.requireNonNull(provenance, "provenance");
        if (!V3RiskModel.isAnchor(low) || !V3RiskModel.isAnchor(high))
            throw new IllegalArgumentException("Signal values must be one of 0, 25, 50, 75, 100");
        if (low > high) throw new IllegalArgumentException("Low value cannot exceed high value");
        switch (provenance) {
            case S -> { if (low != high) throw new IllegalArgumentException("S requires a single value"); }
            case S0, A, NA -> { if (low != 0 || high != 0) throw new IllegalArgumentException(provenance + " requires value 0"); }
            case M -> { if (low != 0 || high != 100) throw new IllegalArgumentException("M spans 0..100"); }
            case R -> { }
        }
    }

    public static SignalCell supported(int value) { return new SignalCell(Provenance.S, value, value); }
    public static SignalCell supportedZero() { return new SignalCell(Provenance.S0, 0, 0); }
    public static SignalCell assumed() { return new SignalCell(Provenance.A, 0, 0); }
    public static SignalCell missing() { return new SignalCell(Provenance.M, 0, 100); }
    public static SignalCell range(int low, int high) { return new SignalCell(Provenance.R, low, high); }
    public static SignalCell notApplicable() { return new SignalCell(Provenance.NA, 0, 0); }

    public boolean isApplicable() { return provenance != Provenance.NA; }

    /** The point value for S/S0/A cells (used by the perturbation protocol). */
    public int value() {
        if (low != high) throw new IllegalStateException(provenance + " cell has no single value");
        return low;
    }
}
