package com.nhi.experiment.models.v3;

import java.util.Arrays;
import java.util.Objects;

/**
 * Sensitivity parameters for model v3 (SPEC_v3 section 9, Report 6 Table 5):
 * risk matrix, D4.3 cap, damage floor (R13) and bound by consequence (R14).
 * {@link #defaults()} is the specified model.
 * <p>
 * {@link UnknownLikelihoodFloor} is the v3 side of the unknown-rule swap (P-044, approved by the
 * researcher 2026-11-13; {@code docs/research/unknown-rule-swap-spec.md} section 2). It is an
 * appendix-only sensitivity setting and is {@code NONE} by default.
 */
public final class V3ModelConfig {

    /** Matrix tailored from NIST SP 800-30 Table I-2: [likelihood][impact] -> risk level (R7). */
    public static final int[][] TAILORED_MATRIX = {
            {0, 0, 1, 1, 1},
            {0, 1, 1, 2, 2},
            {1, 1, 2, 3, 3},
            {1, 2, 3, 3, 4},
            {2, 3, 3, 4, 4},
    };

    /** NIST SP 800-30 Rev. 1 Table I-2, unmodified. */
    public static final int[][] NIST_TABLE_I2_MATRIX = {
            {0, 0, 0, 1, 1},
            {0, 1, 1, 1, 2},
            {0, 1, 2, 2, 3},
            {0, 1, 2, 3, 4},
            {0, 1, 2, 3, 4},
    };

    public static final int DEFAULT_D43_CAP = 75;

    /**
     * Unknown-rule swap, v3 side (P-044 section 2). {@code NONE} (default) is the specified model.
     * {@code MEDIUM} applies the NHIMG rule: when a likelihood-side signal is M or R (ruling A1), the low
     * vector's likelihood level is raised to MAX(L, MIN(2, highL)) after aggregation, before the matrix.
     */
    public enum UnknownLikelihoodFloor { NONE, MEDIUM }

    /** Level 2 (Moderate) is v3's equivalent of the guide's "Medium" (swap spec, ambiguity A5). */
    public static final int UNKNOWN_FLOOR_LEVEL = 2;

    private final String matrixName;
    private final int[][] matrix;
    private final int d43Cap;
    private final boolean damageFloor;
    private final boolean boundByConsequence;
    private final UnknownLikelihoodFloor unknownLikelihoodFloor;

    public V3ModelConfig(String matrixName, int[][] matrix, int d43Cap, boolean damageFloor, boolean boundByConsequence) {
        this(matrixName, matrix, d43Cap, damageFloor, boundByConsequence, UnknownLikelihoodFloor.NONE);
    }

    public V3ModelConfig(String matrixName, int[][] matrix, int d43Cap, boolean damageFloor, boolean boundByConsequence,
                         UnknownLikelihoodFloor unknownLikelihoodFloor) {
        this.matrixName = Objects.requireNonNull(matrixName, "matrixName");
        this.matrix = copyAndValidate(matrix);
        if (!V3RiskModel.isAnchor(d43Cap)) throw new IllegalArgumentException("D4.3 cap must be an anchor; got " + d43Cap);
        this.d43Cap = d43Cap;
        this.damageFloor = damageFloor;
        this.boundByConsequence = boundByConsequence;
        this.unknownLikelihoodFloor = Objects.requireNonNull(unknownLikelihoodFloor, "unknownLikelihoodFloor");
    }

    public static V3ModelConfig defaults() {
        return new V3ModelConfig("tailored", TAILORED_MATRIX, DEFAULT_D43_CAP, true, true);
    }

    public V3ModelConfig withTailoredMatrix() { return withMatrix("tailored", TAILORED_MATRIX); }
    public V3ModelConfig withNistMatrix() { return withMatrix("nist", NIST_TABLE_I2_MATRIX); }
    public V3ModelConfig withMatrix(String name, int[][] newMatrix) {
        return new V3ModelConfig(name, newMatrix, d43Cap, damageFloor, boundByConsequence, unknownLikelihoodFloor);
    }
    public V3ModelConfig withD43Cap(int cap) { return new V3ModelConfig(matrixName, matrix, cap, damageFloor, boundByConsequence, unknownLikelihoodFloor); }
    public V3ModelConfig withDamageFloor(boolean on) { return new V3ModelConfig(matrixName, matrix, d43Cap, on, boundByConsequence, unknownLikelihoodFloor); }
    public V3ModelConfig withBoundByConsequence(boolean on) { return new V3ModelConfig(matrixName, matrix, d43Cap, damageFloor, on, unknownLikelihoodFloor); }
    public V3ModelConfig withUnknownLikelihoodFloor(UnknownLikelihoodFloor floor) {
        return new V3ModelConfig(matrixName, matrix, d43Cap, damageFloor, boundByConsequence, floor);
    }

    public String matrixName() { return matrixName; }
    public int d43Cap() { return d43Cap; }
    public boolean damageFloor() { return damageFloor; }
    public boolean boundByConsequence() { return boundByConsequence; }
    public UnknownLikelihoodFloor unknownLikelihoodFloor() { return unknownLikelihoodFloor; }
    public int lookup(int likelihood, int impact) { return matrix[likelihood][impact]; }

    /**
     * Short label for reports, e.g. "matrix=tailored cap=75 floor=on bound=on". The swap adds
     * " unknownRule=nhimg"; the default label is unchanged.
     */
    public String describe() {
        return "matrix=" + matrixName + " cap=" + d43Cap + " floor=" + onOff(damageFloor) + " bound=" + onOff(boundByConsequence)
                + (unknownLikelihoodFloor == UnknownLikelihoodFloor.MEDIUM ? " unknownRule=nhimg" : "");
    }

    private static String onOff(boolean b) { return b ? "on" : "off"; }

    private static int[][] copyAndValidate(int[][] source) {
        Objects.requireNonNull(source, "matrix");
        if (source.length != 5) throw new IllegalArgumentException("Risk matrix must be 5x5");
        int[][] copy = new int[5][];
        for (int i = 0; i < 5; i++) {
            if (source[i].length != 5) throw new IllegalArgumentException("Risk matrix must be 5x5");
            for (int v : source[i]) if (v < 0 || v > 4) throw new IllegalArgumentException("Matrix values must be 0..4");
            copy[i] = source[i].clone();
        }
        return copy;
    }

    @Override public boolean equals(Object o) {
        return o instanceof V3ModelConfig c && d43Cap == c.d43Cap && damageFloor == c.damageFloor
                && boundByConsequence == c.boundByConsequence && unknownLikelihoodFloor == c.unknownLikelihoodFloor
                && Arrays.deepEquals(matrix, c.matrix);
    }

    @Override public int hashCode() {
        return Objects.hash(Arrays.deepHashCode(matrix), d43Cap, damageFloor, boundByConsequence, unknownLikelihoodFloor);
    }

    @Override public String toString() { return describe(); }
}
