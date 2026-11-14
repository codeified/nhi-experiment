package com.nhi.experiment.models.common;

/** Ordinal level 0..4 used for likelihood, impact and risk (R1). Never a probability, never summed. */
public enum Level {
    VERY_LOW("Very low"),
    LOW("Low"),
    MODERATE("Moderate"),
    HIGH("High"),
    VERY_HIGH("Very high");

    private final String label;

    Level(String label) { this.label = label; }

    public String label() { return label; }

    public static Level of(int ordinal) { return values()[ordinal]; }

    /** level = score / 25 for scores on the 0, 25, 50, 75, 100 anchors. */
    public static Level fromScore(int score) { return of(score / 25); }
}
