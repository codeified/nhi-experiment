package com.nhi.experiment.experiments.perturbation;

import com.nhi.experiment.models.common.ModelOutcome;
import com.nhi.experiment.models.common.PriorityQueueStats;
import com.nhi.experiment.models.common.Provenance;
import com.nhi.experiment.models.common.SignalCell;
import com.nhi.experiment.models.common.V3Signal;
import com.nhi.experiment.models.guidebased.NhimgCodes.*;

import java.util.*;
import java.util.function.Function;
import java.util.function.UnaryOperator;

/**
 * Common perturbation protocol (analysis plan section 11.2, P-021 approved 2026-11-11; dimension-level
 * definitions P-041 accepted 2026-11-11; NHIMG equivalents 11.2a, P-030 accepted 2026-11-11).
 * All 30 scenarios; baseline per model = its own unperturbed output; all outcomes are within-model.
 *
 * <p><b>Signal models (v3, weighted-average)</b>, per arm:
 * <ul>
 *   <li>F1: one S/S0 cell to M (detail).</li>
 *   <li>F2: all applicable signals of one dimension to M (NA stays NA).</li>
 *   <li>F2-fleet: F2 on all 30 scenarios at once.</li>
 *   <li>F3a: one A cell to M (detail); F3b: all A cells to M at once (Arm 3); F3-dim: all A cells of one dimension to M.</li>
 *   <li>F4a: one S/S0 cell to the range [v-25, v+25] clipped (detail); F4b: one S/S0 cell to v+25 or v-25, each
 *       only if within 0..100 (detail); F4-dim: all S/S0 cells of one dimension shifted by +25 or -25 together.</li>
 * </ul>
 * <p><b>NHIMG-based model</b> (unit = factor, or v3 dimension through the deciding-part linkage):
 * <ul>
 *   <li>F1-N: one coded factor to U; impact: the privilege block (Ctrl/W/R), C or S to U.</li>
 *   <li>F2-N(Dx), "any" rule (primary) and F2-N-all ("all" rule, sensitivity).</li>
 *   <li>F2-fleet-N per Dx, plus the variant "no activity data" (usage to U where coded from [use] or [anom]).</li>
 *   <li>F3-N-a / F3-N-b (reverse: U to the factor's Low point; impact U parts to their lowest values);
 *       F3-dim-N: all U cells of one factor.</li>
 *   <li>F4-N-a: coded integer to [s-2, s+2] clipped to 0..9 (p keeps high 9); F4-N-b: s+2 or s-2 clipped;
 *       F4-dim-N: all coded integer cells of one factor shifted together.</li>
 * </ul>
 * Implementation readings (flagged in the handoff, not model rules): a shift that cannot move a cell
 * (v3/B2 outside 0..100; NHIMG clipped to the same value) leaves that cell unchanged, and a test where
 * no cell moves is not run. Ctrl (yes/no/U) is not an integer and is never shifted. Override flags are
 * card codes and are held fixed under every perturbation; rows where a flag's premise factor was
 * perturbed are marked in {@code note}.
 */
public final class PerturbationProtocol {

    public static final List<String> DIMENSIONS = List.of("D1", "D2", "D3", "D4", "D5", "D6");

    public record Row(String model, String arm, String family, String unit, String scenarioId, String cell,
                      String direction, ModelOutcome base, ModelOutcome perturbed, int rankBefore, int rankAfter,
                      boolean top10Before, boolean top10After, String note) {
        public boolean decisionChanged() { return base.decision() != perturbed.decision(); }
        public int decisionDirection() { return Integer.signum(perturbed.decision().ordinal() - base.decision().ordinal()); }
        public boolean gapOpened() { return !base.evidenceGap() && perturbed.evidenceGap(); }
        public boolean gapClosed() { return base.evidenceGap() && !perturbed.evidenceGap(); }
        public boolean lowChanged() { return base.low() != perturbed.low(); }
        public boolean highChanged() { return base.high() != perturbed.high(); }
        public int widthChange() { return perturbed.width() - base.width(); }
        public int rankDisplacement() { return Math.abs(rankAfter - rankBefore); }
        public boolean top10Changed() { return top10Before != top10After; }
    }

    public record FleetStat(String model, String arm, String family, String unit, int scenarios, int decisionsChanged,
                            double tauB, int top10Overlap) { }

    public record Result(List<Row> rows, List<FleetStat> fleet) { }

    public record Summary(String model, String arm, String family, String unit, int tests, int decisionChanged,
                          int up, int down, int gapOpened, int gapClosed, int lowChanged, int highChanged,
                          int sumWidthChange, int sumRankDisplacement, int top10Changed) {
        public double rate(int count) { return tests == 0 ? Double.NaN : (double) count / tests; }
    }

    private PerturbationProtocol() { }

    // ------------------------------------------------------------------ signal models (v3, B2)

    public static Result signalModel(String model, String arm, Map<String, Map<V3Signal, SignalCell>> vectors,
                                     Function<Map<V3Signal, SignalCell>, ModelOutcome> f) {
        Engine<Map<V3Signal, SignalCell>> e = new Engine<>(model, arm, new TreeMap<>(vectors), f);
        for (String id : e.ids()) {
            Map<V3Signal, SignalCell> v = vectors.get(id);
            for (V3Signal s : V3Signal.values()) {
                SignalCell cell = v.get(s);
                if (cell.provenance().isEvidenced()) {
                    int val = cell.value();
                    e.single("F1", s.dimension(), id, s.id(), "", with(v, s, SignalCell.missing()), "");
                    e.single("F4a", s.dimension(), id, s.id(), "",
                            with(v, s, SignalCell.range(Math.max(0, val - 25), Math.min(100, val + 25))), "");
                    for (int d : new int[]{+25, -25}) {
                        int nv = val + d;
                        if (nv < 0 || nv > 100) continue;
                        e.single("F4b", s.dimension(), id, s.id(), signed(d), with(v, s, SignalCell.supported(nv)), "");
                    }
                }
                if (cell.provenance() == Provenance.A)
                    e.single("F3a", s.dimension(), id, s.id(), "", with(v, s, SignalCell.missing()), "");
            }
            List<V3Signal> assumed = signals(v, Provenance.A, null);
            if (!assumed.isEmpty()) e.single("F3b", "all", id, ids(assumed), "", toMissing(v, assumed), "");
            for (String dim : DIMENSIONS) {
                List<V3Signal> applicable = new ArrayList<>();
                for (V3Signal s : V3Signal.values()) if (s.dimension().equals(dim) && v.get(s).isApplicable()) applicable.add(s);
                e.single("F2", dim, id, ids(applicable), "", toMissing(v, applicable), "");
                List<V3Signal> dimAssumed = signals(v, Provenance.A, dim);
                if (!dimAssumed.isEmpty()) e.single("F3-dim", dim, id, ids(dimAssumed), "", toMissing(v, dimAssumed), "");
                for (int d : new int[]{+25, -25}) {
                    EnumMap<V3Signal, SignalCell> shifted = new EnumMap<>(v);
                    List<V3Signal> moved = new ArrayList<>();
                    for (V3Signal s : V3Signal.values()) {
                        SignalCell cell = v.get(s);
                        if (!s.dimension().equals(dim) || !cell.provenance().isEvidenced()) continue;
                        int nv = cell.value() + d;
                        if (nv < 0 || nv > 100) continue;
                        shifted.put(s, SignalCell.supported(nv));
                        moved.add(s);
                    }
                    if (!moved.isEmpty()) e.single("F4-dim", dim, id, ids(moved), signed(d), shifted, "");
                }
            }
        }
        for (String dim : DIMENSIONS) {
            e.fleet("F2-fleet", dim, v -> {
                List<V3Signal> applicable = new ArrayList<>();
                for (V3Signal s : V3Signal.values()) if (s.dimension().equals(dim) && v.get(s).isApplicable()) applicable.add(s);
                return toMissing(v, applicable);
            });
        }
        return e.result();
    }

    private static Map<V3Signal, SignalCell> with(Map<V3Signal, SignalCell> v, V3Signal s, SignalCell cell) {
        EnumMap<V3Signal, SignalCell> copy = new EnumMap<>(v);
        copy.put(s, cell);
        return copy;
    }

    private static Map<V3Signal, SignalCell> toMissing(Map<V3Signal, SignalCell> v, List<V3Signal> signals) {
        EnumMap<V3Signal, SignalCell> copy = new EnumMap<>(v);
        for (V3Signal s : signals) copy.put(s, SignalCell.missing());
        return copy;
    }

    private static List<V3Signal> signals(Map<V3Signal, SignalCell> v, Provenance p, String dim) {
        List<V3Signal> out = new ArrayList<>();
        for (V3Signal s : V3Signal.values())
            if (v.get(s).provenance() == p && (dim == null || s.dimension().equals(dim))) out.add(s);
        return out;
    }

    private static String ids(List<V3Signal> signals) {
        StringJoiner j = new StringJoiner(" ");
        for (V3Signal s : signals) j.add(s.id());
        return j.toString();
    }

    private static String signed(int d) { return d > 0 ? "+" + d : Integer.toString(d); }

    // ------------------------------------------------------------------ NHIMG-based model

    public static Result nhimg(String model, Map<String, Card> cards, Function<Card, ModelOutcome> f) {
        Engine<Card> e = new Engine<>(model, "cards", new TreeMap<>(cards), f);
        for (String id : e.ids()) {
            Card c = cards.get(id);
            // F1-N
            for (Factor fa : Factor.values()) {
                if (!c.factor(fa).isUnknown())
                    e.single("F1-N", fa.key(), id, fa.key(), "", c.withFactor(fa, FactorCode.unknown()), null);
            }
            ImpactParts ip = c.impact();
            if (privilegeCoded(ip))
                e.single("F1-N", "impact", id, "privilege", "", c.withImpact(privilegeUnknown(ip)), null);
            for (Part p : new Part[]{Part.C, Part.S}) {
                if (!ip.part(p).isUnknown())
                    e.single("F1-N", "impact", id, p.name(), "", c.withImpact(ip.with(p, PartCode.unknown())), null);
            }
            // F2-N (any, all)
            for (String dim : DIMENSIONS) {
                Changed any = f2(c, dim, false), all = f2(c, dim, true);
                e.single("F2-N", dim, id, any.cells(), "", any.card(), null);
                e.single("F2-N-all", dim, id, all.cells(), "", all.card(), null);
            }
            // F3-N reverse
            List<String> allCells = new ArrayList<>();
            Card allLow = c;
            for (Factor fa : Factor.values()) {
                if (c.factor(fa).isUnknown()) {
                    Card r = c.withFactor(fa, FactorCode.known(fa.lowPoint()));
                    e.single("F3-N-a", fa.key(), id, fa.key(), "", r, null);
                    e.single("F3-dim-N", fa.key(), id, fa.key(), "", r, null);
                    allLow = allLow.withFactor(fa, FactorCode.known(fa.lowPoint()));
                    allCells.add(fa.key());
                }
            }
            if (privilegeHasUnknown(ip))
                e.single("F3-N-a", "impact", id, "privilege", "", c.withImpact(privilegeLowest(ip)), null);
            for (Part p : new Part[]{Part.C, Part.S}) {
                if (ip.part(p).isUnknown())
                    e.single("F3-N-a", "impact", id, p.name(), "", c.withImpact(ip.with(p, PartCode.known(p.unknownLow()))), null);
            }
            ImpactParts impactLowest = impactAllLowest(ip);
            if (!impactLowest.equals(ip)) {
                e.single("F3-dim-N", "impact", id, "impact-U-parts", "", c.withImpact(impactLowest), null);
                allLow = allLow.withImpact(impactLowest);
                allCells.add("impact-U-parts");
            }
            if (!allCells.isEmpty()) e.single("F3-N-b", "all", id, String.join(" ", allCells), "", allLow, null);
            // F4-N
            for (Factor fa : Factor.values()) {
                FactorCode code = c.factor(fa);
                if (!code.isCodedInteger()) continue;
                int s = code.score();
                int hi = code.kind() == Kind.KNOWN ? Math.min(9, s + 2) : 9;
                e.single("F4-N-a", fa.key(), id, fa.key(), "",
                        c.withFactor(fa, FactorCode.range(Math.max(0, s - 2), hi, code.parts())), null);
                for (int d : new int[]{+2, -2}) {
                    int ns = clip9(s + d);
                    if (ns == s) continue;
                    Card shifted = c.withFactor(fa, code.withScore(ns));
                    e.single("F4-N-b", fa.key(), id, fa.key(), signed(d), shifted, null);
                    e.single("F4-dim-N", fa.key(), id, fa.key(), signed(d), shifted, null);
                }
            }
            for (Part p : Part.values()) {
                PartCode pc = ip.part(p);
                if (!pc.isKnown()) continue;
                int x = pc.lo();
                e.single("F4-N-a", "impact", id, p.name(), "",
                        c.withImpact(ip.with(p, PartCode.range(Math.max(0, x - 2), Math.min(9, x + 2)))), null);
                for (int d : new int[]{+2, -2}) {
                    int nx = clip9(x + d);
                    if (nx == x) continue;
                    e.single("F4-N-b", "impact", id, p.name(), signed(d), c.withImpact(ip.with(p, PartCode.known(nx))), null);
                }
            }
            for (int d : new int[]{+2, -2}) {
                ImpactParts shifted = ip;
                List<String> moved = new ArrayList<>();
                for (Part p : Part.values()) {
                    PartCode pc = ip.part(p);
                    if (!pc.isKnown()) continue;
                    int nx = clip9(pc.lo() + d);
                    if (nx == pc.lo()) continue;
                    shifted = shifted.with(p, PartCode.known(nx));
                    moved.add(p.name());
                }
                if (!moved.isEmpty()) e.single("F4-dim-N", "impact", id, String.join(" ", moved), signed(d), c.withImpact(shifted), null);
            }
        }
        for (String dim : DIMENSIONS) e.fleet("F2-fleet-N", dim, c -> f2(c, dim, false).card());
        e.fleet("F2-fleet-N", "no-activity-data", c -> {
            FactorCode u = c.factor(Factor.USAGE);
            boolean hit = !u.isUnknown() && (u.parts().contains("use") || u.parts().contains("anom"));
            return hit ? c.withFactor(Factor.USAGE, FactorCode.unknown()) : c;
        });
        return e.result();
    }

    /** Result of F2-N on one card: the perturbed card and the cells set to U. */
    public record Changed(Card card, String cells) { }

    /** F2-N(Dx): impact parts linked to Dx and likelihood factors whose deciding parts are linked to Dx go to U. */
    public static Changed f2(Card c, String dim, boolean allRule) {
        List<String> changed = new ArrayList<>();
        ImpactParts ip = c.impact();
        if (dim.equals("D4") && privilegeCoded(ip)) { ip = privilegeUnknown(ip); changed.add("impact.privilege"); }
        if (dim.equals("D6")) {
            for (Part p : new Part[]{Part.C, Part.S}) {
                if (!ip.part(p).isUnknown()) { ip = ip.with(p, PartCode.unknown()); changed.add("impact." + p.name()); }
            }
        }
        Card out = c.withImpact(ip);
        for (Factor fa : Factor.values()) {
            FactorCode code = c.factor(fa);
            if (code.isUnknown()) continue;
            Set<String> linked = code.linkedDimensions();
            boolean hit = allRule ? linked.equals(Set.of(dim)) : linked.contains(dim);
            if (hit) { out = out.withFactor(fa, FactorCode.unknown()); changed.add(fa.key()); }
        }
        return new Changed(out, String.join(" ", changed));
    }

    public static boolean privilegeCoded(ImpactParts ip) {
        return ip.ctrl() != Ctrl.U || !ip.part(Part.W).isUnknown() || !ip.part(Part.R).isUnknown();
    }

    static boolean privilegeHasUnknown(ImpactParts ip) {
        return ip.ctrl() == Ctrl.U || ip.part(Part.W).isUnknown() || ip.part(Part.R).isUnknown();
    }

    public static ImpactParts privilegeUnknown(ImpactParts ip) {
        return ip.withCtrl(Ctrl.U).with(Part.W, PartCode.unknown()).with(Part.R, PartCode.unknown());
    }

    /** Reverse operation on the privilege block: U parts to their lowest values (Ctrl no, W 0, R 1). */
    static ImpactParts privilegeLowest(ImpactParts ip) {
        ImpactParts out = ip.ctrl() == Ctrl.U ? ip.withCtrl(Ctrl.NO) : ip;
        for (Part p : new Part[]{Part.W, Part.R})
            if (ip.part(p).isUnknown()) out = out.with(p, PartCode.known(p.unknownLow()));
        return out;
    }

    static ImpactParts impactAllLowest(ImpactParts ip) {
        ImpactParts out = privilegeLowest(ip);
        for (Part p : new Part[]{Part.C, Part.S})
            if (ip.part(p).isUnknown()) out = out.with(p, PartCode.known(p.unknownLow()));
        return out;
    }

    private static int clip9(int v) { return Math.max(0, Math.min(9, v)); }

    /** Marks rows where an override flag's premise factor was perturbed (flags are held fixed). */
    static String premiseNote(Card base, Card pert) {
        List<String> notes = new ArrayList<>();
        boolean exposureChanged = !base.factor(Factor.EXPOSURE).equals(pert.factor(Factor.EXPOSURE));
        if ((base.leak() == Leak.EXT || base.leak() == Leak.INT) && exposureChanged)
            notes.add("LEAK-" + base.leak().name().toLowerCase(Locale.ROOT) + "-premise-perturbed");
        boolean usageChanged = !base.factor(Factor.USAGE).equals(pert.factor(Factor.USAGE));
        boolean privilegeChanged = base.impact().ctrl() != pert.impact().ctrl()
                || !base.impact().part(Part.W).equals(pert.impact().part(Part.W))
                || !base.impact().part(Part.R).equals(pert.impact().part(Part.R));
        if (base.dormAdm() && (usageChanged || privilegeChanged)) notes.add("DORM-ADM-premise-perturbed");
        return String.join(" ", notes);
    }

    // ------------------------------------------------------------------ engine

    private static final class Engine<I> {
        private final String model, arm;
        private final SortedMap<String, I> inputs;
        private final Function<I, ModelOutcome> f;
        private final Map<String, ModelOutcome> base = new HashMap<>();
        private final Map<String, Integer> basePos;
        private final Set<String> baseTop;
        private final List<Row> rows = new ArrayList<>();
        private final List<FleetStat> fleet = new ArrayList<>();

        Engine(String model, String arm, SortedMap<String, I> inputs, Function<I, ModelOutcome> f) {
            this.model = model; this.arm = arm; this.inputs = inputs; this.f = f;
            inputs.forEach((id, in) -> base.put(id, f.apply(in)));
            basePos = PriorityQueueStats.positions(base);
            baseTop = PriorityQueueStats.top(basePos, PriorityQueueStats.TOP_K);
        }

        Set<String> ids() { return inputs.keySet(); }

        /** One scenario perturbed; the other 29 keep their baseline outcomes. note == null -> derive premise note (NHIMG). */
        void single(String family, String unit, String id, String cell, String direction, I perturbed, String note) {
            ModelOutcome p = f.apply(perturbed);
            Map<String, ModelOutcome> q = new HashMap<>(base);
            q.put(id, p);
            Map<String, Integer> pos = PriorityQueueStats.positions(q);
            String n = note != null ? note : premiseNote((Card) inputs.get(id), (Card) perturbed);
            rows.add(new Row(model, arm, family, unit, id, cell, direction, base.get(id), p, basePos.get(id), pos.get(id),
                    baseTop.contains(id), pos.get(id) <= PriorityQueueStats.TOP_K, n));
        }

        void fleet(String family, String unit, UnaryOperator<I> op) {
            Map<String, ModelOutcome> q = new HashMap<>();
            Map<String, I> perturbed = new HashMap<>();
            inputs.forEach((id, in) -> { I p = op.apply(in); perturbed.put(id, p); q.put(id, f.apply(p)); });
            Map<String, Integer> pos = PriorityQueueStats.positions(q);
            int changed = 0;
            for (String id : inputs.keySet()) {
                I in = inputs.get(id);
                String n = in instanceof Card ? premiseNote((Card) in, (Card) perturbed.get(id)) : "";
                Row r = new Row(model, arm, family, unit, id, "", "", base.get(id), q.get(id), basePos.get(id), pos.get(id),
                        baseTop.contains(id), pos.get(id) <= PriorityQueueStats.TOP_K, n);
                rows.add(r);
                if (r.decisionChanged()) changed++;
            }
            Set<String> top = PriorityQueueStats.top(pos, PriorityQueueStats.TOP_K);
            top.retainAll(baseTop);
            fleet.add(new FleetStat(model, arm, family, unit, inputs.size(), changed, PriorityQueueStats.tauB(base, q), top.size()));
        }

        Result result() { return new Result(List.copyOf(rows), List.copyOf(fleet)); }
    }

    // ------------------------------------------------------------------ summaries

    /** Per (model, arm, family, unit), plus unit "ALL" per (model, arm, family). Order of first appearance. */
    public static List<Summary> summarize(List<Row> rows) {
        LinkedHashMap<List<String>, int[]> acc = new LinkedHashMap<>();
        for (Row r : rows) {
            for (String unit : new String[]{r.unit(), "ALL"}) {
                int[] a = acc.computeIfAbsent(List.of(r.model(), r.arm(), r.family(), unit), k -> new int[11]);
                a[0]++;
                if (r.decisionChanged()) a[1]++;
                if (r.decisionDirection() > 0) a[2]++;
                if (r.decisionDirection() < 0) a[3]++;
                if (r.gapOpened()) a[4]++;
                if (r.gapClosed()) a[5]++;
                if (r.lowChanged()) a[6]++;
                if (r.highChanged()) a[7]++;
                a[8] += r.widthChange();
                a[9] += r.rankDisplacement();
                if (r.top10Changed()) a[10]++;
            }
        }
        List<Summary> out = new ArrayList<>();
        acc.forEach((k, a) -> out.add(new Summary(k.get(0), k.get(1), k.get(2), k.get(3), a[0], a[1], a[2], a[3], a[4], a[5],
                a[6], a[7], a[8], a[9], a[10])));
        return out;
    }
}
