package com.nhi.experiment.experiments.perturbation;

import com.nhi.experiment.models.common.ModelOutcome;
import com.nhi.experiment.models.common.Provenance;
import com.nhi.experiment.models.common.SignalCell;
import com.nhi.experiment.models.common.V3Signal;
import com.nhi.experiment.models.guidebased.NhimgConfig;
import com.nhi.experiment.models.guidebased.NhimgModel;
import com.nhi.experiment.models.guidebased.NhimgCodes.*;

import java.util.*;
import java.util.function.Function;

/**
 * Reporting rules of the coverage completion (coverage-completion-proposal.md section 5; researcher responses to P-053
 * and to the Q38 flag question, DECISIONS.md 2026-11-13 late). Nothing here changes how any model scores a vector.
 * <ul>
 *   <li><b>Row status</b> T / NO / NA / DG. NO is assigned from the model's input set, never from the output: a row is NO
 *       when no cell that the model reads was changed by the operation (B1 reads D4.1-D4.3; every other signal model reads
 *       all 17; the NHIMG-based model reads every code, so an NHIMG row is NO when the card is unchanged). DG: B3 F4a
 *       (proposal table 5.2: B3 reads only v+25, so F4a duplicates F4b +25). NA is used for outcomes and for the swap
 *       (not for perturbation rows).</li>
 *   <li><b>NHIMG override flags</b>: when the premise of a flag the card sets has been removed (set to U), the flag
 *       becomes unknown: off in the low vector, on in the high vector. Premises: LEAK, the exposure factor; DORM-ADM, the
 *       usage factor or the privilege block (Ctrl, W, R all U).</li>
 * </ul>
 */
public final class CoverageRules {

    public enum RowStatus { T, NO, NA, DG }

    /** Signals read by B1 (baselines.md). */
    public static final Set<V3Signal> B1_READS = Collections.unmodifiableSet(EnumSet.of(V3Signal.D4_1, V3Signal.D4_2, V3Signal.D4_3));
    public static final Set<V3Signal> ALL_SIGNALS = Collections.unmodifiableSet(EnumSet.allOf(V3Signal.class));

    private CoverageRules() { }

    /**
     * Cells of the base vector that a signal-model perturbation row changed. F2 / F2-fleet set every applicable signal of
     * the unit dimension to M, so cells already M are unchanged; every other family lists exactly the cells it changes in
     * {@code cell} (F1, F3a, F4a, F4b, F3b, F3-dim, F4-dim).
     */
    public static Set<V3Signal> changedCells(PerturbationProtocol.Row r, Map<V3Signal, SignalCell> base) {
        EnumSet<V3Signal> out = EnumSet.noneOf(V3Signal.class);
        if (r.family().equals("F2") || r.family().equals("F2-fleet")) {
            for (V3Signal s : V3Signal.values()) {
                SignalCell c = base.get(s);
                if (s.dimension().equals(r.unit()) && c.isApplicable() && c.provenance() != Provenance.M) out.add(s);
            }
            return out;
        }
        if (!r.cell().isBlank()) for (String id : r.cell().trim().split(" ")) out.add(V3Signal.fromId(id));
        return out;
    }

    public static RowStatus signalRowStatus(Set<V3Signal> reads, boolean worstCaseB3, PerturbationProtocol.Row r,
                                            Map<V3Signal, SignalCell> base) {
        Set<V3Signal> changed = changedCells(r, base);
        changed.retainAll(reads);
        if (changed.isEmpty()) return RowStatus.NO;
        if (worstCaseB3 && r.family().equals("F4a")) return RowStatus.DG;
        return RowStatus.T;
    }

    /**
     * NHIMG-based rows: NO when the perturbed card equals the base card (the model reads every code). Only the removal
     * families (F1-N, F2-N, F2-N-all, F2-fleet-N) can leave a card unchanged; every other family is emitted only when it
     * changes a code, so its rows are T.
     */
    public static RowStatus nhimgRowStatus(PerturbationProtocol.Row r, Card base) {
        Card pert = removalCard(r, base);
        return pert != null && pert.equals(base) ? RowStatus.NO : RowStatus.T;
    }

    /**
     * Rebuilds the perturbed card of an NHIMG removal row (F1-N, F2-N, F2-N-all, F2-fleet-N) with the protocol's own
     * operations; null for the other families (F3-N reverse and F4-N shifts never set a code to U).
     */
    static Card removalCard(PerturbationProtocol.Row r, Card base) {
        return switch (r.family()) {
            case "F1-N" -> {
                if (!r.unit().equals("impact")) {
                    Factor f = Arrays.stream(Factor.values()).filter(x -> x.key().equals(r.unit())).findFirst().orElseThrow();
                    yield base.withFactor(f, FactorCode.unknown());
                }
                if (r.cell().equals("privilege")) yield base.withImpact(PerturbationProtocol.privilegeUnknown(base.impact()));
                yield base.withImpact(base.impact().with(Part.valueOf(r.cell()), PartCode.unknown()));
            }
            case "F2-N" -> PerturbationProtocol.f2(base, r.unit(), false).card();
            case "F2-N-all" -> PerturbationProtocol.f2(base, r.unit(), true).card();
            case "F2-fleet-N" -> {
                if (!r.unit().equals("no-activity-data")) yield PerturbationProtocol.f2(base, r.unit(), false).card();
                FactorCode u = base.factor(Factor.USAGE);
                boolean hit = !u.isUnknown() && (u.parts().contains("use") || u.parts().contains("anom"));
                yield hit ? base.withFactor(Factor.USAGE, FactorCode.unknown()) : base;
            }
            default -> null;
        };
    }

    /** Flag-rule note of an NHIMG row ("" when no flag premise was removed). */
    public static String flagRuleNote(PerturbationProtocol.Row r, Card base, NhimgConfig cfg) {
        Card pert = removalCard(r, base);
        return pert == null ? "" : flagRuleNote(base, pert, cfg);
    }

    // ------------------------------------------------------------------ NHIMG override-flag rule

    public static boolean leakPremiseRemoved(Card base, Card pert) {
        return !base.factor(Factor.EXPOSURE).isUnknown() && pert.factor(Factor.EXPOSURE).isUnknown();
    }

    public static boolean dormAdmPremiseRemoved(Card base, Card pert) {
        boolean usage = !base.factor(Factor.USAGE).isUnknown() && pert.factor(Factor.USAGE).isUnknown();
        boolean privilege = PerturbationProtocol.privilegeCoded(base.impact()) && !PerturbationProtocol.privilegeCoded(pert.impact());
        return usage || privilege;
    }

    /** NHIMG assessment of a perturbed card under the flag rule, against the unperturbed card of the same id. */
    public static NhimgModel.Assessment assessWithFlagRule(NhimgModel m, Card base, Card pert) {
        return m.assess(pert, leakPremiseRemoved(base, pert), dormAdmPremiseRemoved(base, pert));
    }

    /** Model function for the protocol and MSE: the base card is looked up by id. */
    public static Function<Card, ModelOutcome> nhimgWithFlagRule(NhimgModel m, Map<String, Card> baseCards) {
        return pert -> {
            Card base = Objects.requireNonNull(baseCards.get(pert.id()), "no base card " + pert.id());
            return assessWithFlagRule(m, base, pert).outcome();
        };
    }

    /** Text for the {@code flagRule} output column. */
    public static String flagRuleNote(Card base, Card pert, NhimgConfig cfg) {
        List<String> n = new ArrayList<>();
        boolean leakSet = base.leak() == Leak.EXT || (cfg.broadLeak() && base.leak() == Leak.INT);
        if (leakSet && leakPremiseRemoved(base, pert)) n.add("LEAK-unknown");
        if (base.dormAdm() && dormAdmPremiseRemoved(base, pert)) n.add("DORM-ADM-unknown");
        return String.join(" ", n);
    }
}
