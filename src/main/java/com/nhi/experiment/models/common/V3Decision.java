package com.nhi.experiment.models.common;

/** Decision categories (SPEC_v3 section 5). The ordinal matches the risk level it is derived from. */
public enum V3Decision {
    LOW, MONITOR_REMEDIATE, INVESTIGATE, HIGH, CRITICAL;

    public static V3Decision forLevel(Level level) { return values()[level.ordinal()]; }
}
