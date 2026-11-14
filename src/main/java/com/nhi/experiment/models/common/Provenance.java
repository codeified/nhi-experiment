package com.nhi.experiment.models.common;

/** Evidence provenance codes (SPEC_v3 section 4). */
public enum Provenance {
    /** Supported value. */
    S,
    /** Supported zero. */
    S0,
    /** Assumed normal (baseline convention, not verified evidence). */
    A,
    /** Missing: any value 0..100 (R9). */
    M,
    /** Partial range [low, high]: a stated fact sets the floor, the ceiling is open (R15). */
    R,
    /** Not applicable: excluded from the calculation entirely (R10). */
    NA;

    /** S and S0 are the evidenced codes that the perturbation protocol perturbs. */
    public boolean isEvidenced() { return this == S || this == S0; }
}
