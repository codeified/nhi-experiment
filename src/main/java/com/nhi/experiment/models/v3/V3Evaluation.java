package com.nhi.experiment.models.v3;

import com.nhi.experiment.models.common.Level;

/**
 * Result of evaluating one fully specified vector (SPEC_v3 section 3).
 * Component scores are on the 0..100 anchors; levels are 0..4.
 *
 * @param credentialLifecycleScore MAX(D1.x, D2.x)
 * @param privilegeGapScore        MIN(D4.3, cap)
 * @param rawActivityScore         MAX(D3.x) before escalation
 * @param activityScore            escalated D3 (+25 when raw D3 >= 50, capped at 100)
 * @param d5Score                  MAX(D5.x)
 * @param capability               level(MAX(D4.1, D4.2))
 * @param consequence              level(MAX(D6.1, D6.2))
 * @param rawRisk                  matrix lookup before the damage floor
 * @param floorApplied             true when the damage floor (R13) raised the risk
 */
public record V3Evaluation(
        int credentialLifecycleScore,
        int privilegeGapScore,
        int rawActivityScore,
        int activityScore,
        int d5Score,
        Level likelihood,
        int capability,
        int consequence,
        Level impact,
        Level rawRisk,
        Level risk,
        boolean floorApplied) {

    /** hygiene = MAX(D1, D2, MIN(D4.3, cap)) (R6). */
    public int hygieneScore() { return Math.max(credentialLifecycleScore, privilegeGapScore); }

    /** exposure = MAX(D5, escalated D3) (R6). */
    public int exposureScore() { return Math.max(d5Score, activityScore); }
}
