package com.nhi.experiment.models.worstcase;

import com.nhi.experiment.models.common.ModelOutcome;
import com.nhi.experiment.models.common.Provenance;
import com.nhi.experiment.models.common.SignalCell;
import com.nhi.experiment.models.common.V3Decision;
import com.nhi.experiment.models.common.V3Signal;
import com.nhi.experiment.models.v3.V3Assessment;
import com.nhi.experiment.models.v3.V3RiskModel;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * Baseline B3, worst case on unknowns (baselines.md, P-015 approved 2026-11-11).
 * <ul>
 *   <li><b>B3 (primary):</b> v3 unchanged (all rules, including R11) on the high vector only;
 *       lowLevel := highLevel; no evidence-gap flag; decision and action text from the SPEC_v3 section 5
 *       table on that single level. Unknowns = M and R only; A stays 0. Equals the high half of v3.</li>
 *   <li><b>B3-A (secondary):</b> as B3, but A cells are also taken as 100 in the high vector. R11 is
 *       applied exactly as in v3 (condition on the original provenance and the v3 low vector).</li>
 * </ul>
 * Open question Q11: whether A counts as unknown for B3 (primary: no). Not resolved here.
 * Implementation: the v3 high vector is rebuilt as a point vector (every applicable cell supported
 * at its high value, D4.1 = 100 when R11 fired) and assessed by the unchanged {@link V3RiskModel};
 * a point vector has low = high, so v3's own single-level decision and action text apply.
 */
public final class WorstCaseBaseline {

    public enum Variant { B3, B3_A }

    public record Result(Variant variant, V3Assessment pointAssessment, boolean r11Applied) {
        public int level() { return pointAssessment.riskHigh().ordinal(); }
        public V3Decision decision() { return pointAssessment.decision(); }
        public String actionText() { return pointAssessment.actionText(); }
        public ModelOutcome outcome() {
            return new ModelOutcome(level(), level(), decision(), false, new double[]{level()});
        }
    }

    private final V3RiskModel model;

    public WorstCaseBaseline() { this(new V3RiskModel()); }

    public WorstCaseBaseline(V3RiskModel model) { this.model = Objects.requireNonNull(model); }

    public Result assess(Map<V3Signal, SignalCell> vector, Variant variant) {
        V3RiskModel.Bounds b = model.bounds(vector);
        EnumMap<V3Signal, SignalCell> point = new EnumMap<>(V3Signal.class);
        for (Map.Entry<V3Signal, SignalCell> e : vector.entrySet()) {
            SignalCell cell = e.getValue();
            if (!cell.isApplicable()) { point.put(e.getKey(), cell); continue; }
            int high = variant == Variant.B3_A && cell.provenance() == Provenance.A ? 100 : cell.high();
            point.put(e.getKey(), SignalCell.supported(high));
        }
        if (b.r11Applied()) point.put(V3Signal.D4_1, SignalCell.supported(100));
        V3Assessment a = model.assess(point);
        if (a.evidenceGap()) throw new IllegalStateException("point vector cannot have a gap");
        return new Result(variant, a, b.r11Applied());
    }
}
