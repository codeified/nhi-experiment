package com.nhi.experiment.model3;

/**
 * v3 experiment arms (SPEC_v3 section 7). Arm 0 is the unchanged Report 5 model in
 * {@code com.nhi.experiment.revised} / {@code com.nhi.experiment.nhi5}.
 */
public enum V3Arm {
    /** D4.3 assumed 0 where the need is unstated. */
    ARM1("arm1"),
    /** D4.3 Missing where the need is unstated. */
    ARM2("arm2");

    private final String key;

    V3Arm(String key) { this.key = key; }

    /** Key used in the JSON data files. */
    public String key() { return key; }
}
