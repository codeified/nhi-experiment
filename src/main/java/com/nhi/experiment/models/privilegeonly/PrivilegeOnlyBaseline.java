package com.nhi.experiment.models.privilegeonly;

import com.nhi.experiment.models.common.ModelOutcome;
import com.nhi.experiment.models.common.RangeDecision;
import com.nhi.experiment.models.common.SignalCell;
import com.nhi.experiment.models.common.V3Decision;
import com.nhi.experiment.models.common.V3Signal;

import java.util.Map;

/**
 * Baseline B1, privilege-only ranking (baselines.md, P-015 approved 2026-11-11).
 * <pre>
 * score = MAX(D4.1, D4.2, D4.3) on each vector (D4.3 uncapped; NA excluded; all NA -> 0)
 * level = score / 25
 * </pre>
 * Low/high vectors per SPEC_v3 section 4 step 1 (S/S0 value, A 0, M 0/100, R [lo, hi]); R11 is not
 * applied. Decision: shared policy with R9.
 */
public final class PrivilegeOnlyBaseline {

    public record Result(int lowScore, int highScore, int lowLevel, int highLevel, V3Decision decision, boolean evidenceGap) {
        public ModelOutcome outcome() {
            return new ModelOutcome(lowLevel, highLevel, decision, evidenceGap, new double[]{highLevel, lowLevel});
        }
    }

    private static final V3Signal[] SIGNALS = {V3Signal.D4_1, V3Signal.D4_2, V3Signal.D4_3};

    public Result assess(Map<V3Signal, SignalCell> vector) {
        int lo = 0, hi = 0;
        for (V3Signal s : SIGNALS) {
            SignalCell cell = vector.get(s);
            if (cell == null) throw new IllegalArgumentException("missing slot " + s.id());
            if (!cell.isApplicable()) continue;
            lo = Math.max(lo, cell.low());
            hi = Math.max(hi, cell.high());
        }
        int lowLevel = lo / 25, highLevel = hi / 25;
        return new Result(lo, hi, lowLevel, highLevel, RangeDecision.decide(lowLevel, highLevel),
                RangeDecision.gap(lowLevel, highLevel));
    }
}
