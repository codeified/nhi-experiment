package com.nhi.experiment.models.v3;

import com.nhi.experiment.models.common.Level;
import com.nhi.experiment.models.common.V3Decision;

/**
 * Full v3 output for one identity: low/high evaluations, decision, evidence-gap flag,
 * driver and action text (SPEC_v3 sections 4–6). {@code unknownFloorApplied} is true only when the
 * unknown-rule swap (P-044, off by default) raised the low likelihood level.
 */
public record V3Assessment(
        V3Evaluation low,
        V3Evaluation high,
        boolean r11Applied,
        V3Decision decision,
        boolean evidenceGap,
        String driver,
        String actionText,
        boolean unknownFloorApplied) {

    public Level likelihoodLow() { return low.likelihood(); }
    public Level likelihoodHigh() { return high.likelihood(); }
    public Level impactLow() { return low.impact(); }
    public Level impactHigh() { return high.impact(); }
    public Level riskLow() { return low.risk(); }
    public Level riskHigh() { return high.risk(); }
    /** Reported from the low vector, as in the reference implementation. */
    public boolean damageFloorApplied() { return low.floorApplied(); }
}
