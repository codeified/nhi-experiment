package com.nhi.experiment.models.report5;

/** Evidence status for a revised-model sub-signal. */
public enum SignalStatus {
    /** Value supported by the scenario specification or a documented observation. */
    SCENARIO_SUPPORTED,
    /** Baseline-only zero default; not verified evidence. */
    ASSUMED_NORMAL,
    /** Evidence deliberately withheld in a subset/perturbation run. */
    MISSING,
    /** Signal is structurally irrelevant to this scenario. */
    NOT_APPLICABLE,
    /** Evidence is available but stale, degraded, or suspected incorrect. */
    STALE,
    DEGRADED,
    INCORRECT,
    /** Incorrect value that the consuming system has not detected and therefore uses as numeric input. */
    INCORRECT_UNDETECTED
}
