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
 *   <li>F4-N-a: coded integer to [s-2, s+2] clipped to the unit's scale (p keeps high 9); F4-N-b: s+2 or s-2;
 *       F4-dim-N: all coded integer cells of one factor shifted together.</li>
 * </ul>
 * <p><b>Guide-based shift rule</b> ({@link GuideShiftRule}). Default {@link GuideShiftRule#Q67}: the researcher's ruling
 * of 2026-11-14 on Q67 (DECISIONS.md, "Researcher said yes ... to Q67"; assumptions register 2.2.13, 4.4.2, 4.5.3), for
 * both the common protocol and the Report 5 table: step 2 points; each unit on its own scale (likelihood factors 0..9,
 * register 2.2.3; impact parts W 0..9, R 1..7, C 1..9, S 1..7, the U low/high of card-scores 2.1); control yes/no never
 * shifted; degraded = [s-2, s+2] clipped to the unit's scale, a "p" code shifts the floor and keeps the open ceiling;
 * a wrong-value step is run only where the full 2-point step fits the unit's scale, otherwise it is skipped and counted
 * in {@link Result#skipped()} (never clipped to a half step). {@link GuideShiftRule#CLIP_0_9_LEGACY} reproduces the rule
 * implemented before the ruling (every unit clipped to 0..9; a step run whenever the clipped value differs), kept only so
 * that outputs recorded before the ruling can be reproduced byte for byte.
 * Implementation readings (flagged in the handoff, not model rules): a shift that cannot move a cell
 * (v3/B2 outside 0..100; guide-based: see the shift rule above) leaves that cell unchanged, and a test where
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

    /**
     * A guide-based wrong-value step that was not run because the full 2-point step does not fit the unit's own scale
     * (rule {@link GuideShiftRule#Q67}), or, under the legacy rule, because the clipped value equals the coded value.
     */
    public record Skipped(String model, String family, String unit, String scenarioId, String cell, String direction,
                          String reason) { }

    public record Result(List<Row> rows, List<FleetStat> fleet, List<Skipped> skipped) {
        public Result(List<Row> rows, List<FleetStat> fleet) { this(rows, fleet, List.of()); }
    }

    /** Guide-based shift rule (see the class comment). */
    public enum GuideShiftRule {
        /** Researcher ruling on Q67, 2026-11-14: own scales, full steps only, skipped steps counted. Default. */
        Q67("q67"),
        /** Rule implemented before the Q67 ruling (clip every unit to 0..9). Reproduction of earlier outputs only. */
        CLIP_0_9_LEGACY("clip09-legacy");

        private final String key;
        GuideShiftRule(String key) { this.key = key; }
        public String key() { return key; }
        public static GuideShiftRule fromKey(String k) {
            for (GuideShiftRule r : values()) if (r.key.equals(k)) return r;
            throw new IllegalArgumentException("guide-based shift rule must be q67 or clip09-legacy; got " + k);
        }
    }

    /** Scale of a likelihood factor (assumptions register 2.2.3: 0-9 per factor). */
    public static final int FACTOR_SCALE_MIN = 0, FACTOR_SCALE_MAX = 9;

    /** Own scale of an impact part: the lowest and highest value an Unknown part takes (card-scores 2.1). */
    public static int partScaleMin(Part p) { return p.unknownLow(); }
    public static int partScaleMax(Part p) { return p.unknownHigh(); }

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

    /** Guide-based protocol under the default shift rule ({@link GuideShiftRule#Q67}). */
    public static Result nhimg(String model, Map<String, Card> cards, Function<Card, ModelOutcome> f) {
        return nhimg(model, cards, f, GuideShiftRule.Q67);
    }

    public static Result nhimg(String model, Map<String, Card> cards, Function<Card, ModelOutcome> f, GuideShiftRule rule) {
        Engine<Card> e = new Engine<>(model, "cards", new TreeMap<>(cards), f);
        boolean q67 = rule == GuideShiftRule.Q67;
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
            // F4-N (shift rule: see GuideShiftRule)
            for (Factor fa : Factor.values()) {
                FactorCode code = c.factor(fa);
                if (!code.isCodedInteger()) continue;
                int s = code.score();
                int min = q67 ? FACTOR_SCALE_MIN : 0, max = q67 ? FACTOR_SCALE_MAX : 9;
                int hi = code.kind() == Kind.KNOWN ? Math.min(max, s + 2) : 9;
                e.single("F4-N-a", fa.key(), id, fa.key(), "",
                        c.withFactor(fa, FactorCode.range(Math.max(min, s - 2), hi, code.parts())), null);
                for (int d : new int[]{+2, -2}) {
                    Integer ns = step(s, d, min, max, q67);
                    if (ns == null) {
                        for (String fam : new String[]{"F4-N-b", "F4-dim-N"})
                            e.skip(fam, fa.key(), id, fa.key(), signed(d), skipReason(q67, s, d, min, max));
                        continue;
                    }
                    Card shifted = c.withFactor(fa, code.withScore(ns));
                    e.single("F4-N-b", fa.key(), id, fa.key(), signed(d), shifted, null);
                    e.single("F4-dim-N", fa.key(), id, fa.key(), signed(d), shifted, null);
                }
            }
            for (Part p : Part.values()) {
                PartCode pc = ip.part(p);
                if (!pc.isKnown()) continue;
                int x = pc.lo();
                int min = q67 ? partScaleMin(p) : 0, max = q67 ? partScaleMax(p) : 9;
                e.single("F4-N-a", "impact", id, p.name(), "",
                        c.withImpact(ip.with(p, PartCode.range(Math.max(min, x - 2), Math.min(max, x + 2)))), null);
                for (int d : new int[]{+2, -2}) {
                    Integer nx = step(x, d, min, max, q67);
                    if (nx == null) {
                        e.skip("F4-N-b", "impact", id, p.name(), signed(d), skipReason(q67, x, d, min, max));
                        continue;
                    }
                    e.single("F4-N-b", "impact", id, p.name(), signed(d), c.withImpact(ip.with(p, PartCode.known(nx))), null);
                }
            }
            for (int d : new int[]{+2, -2}) {
                ImpactParts shifted = ip;
                List<String> moved = new ArrayList<>();
                boolean anyKnown = false;
                for (Part p : Part.values()) {
                    PartCode pc = ip.part(p);
                    if (!pc.isKnown()) continue;
                    anyKnown = true;
                    Integer nx = step(pc.lo(), d, q67 ? partScaleMin(p) : 0, q67 ? partScaleMax(p) : 9, q67);
                    if (nx == null) continue;
                    shifted = shifted.with(p, PartCode.known(nx));
                    moved.add(p.name());
                }
                if (!moved.isEmpty()) e.single("F4-dim-N", "impact", id, String.join(" ", moved), signed(d), c.withImpact(shifted), null);
                else if (anyKnown) e.skip("F4-dim-N", "impact", id, "impact-known-parts", signed(d),
                        q67 ? "no known part has room for the full 2-point step on its own scale" : "no known part moves after clipping to 0..9");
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

    /**
     * Wrong-value step of a guide-based unit, or null when the step is not run. Q67: only when s + d lies on the unit's
     * scale [min, max]. Legacy: clipped to 0..9, run when the clipped value differs from s.
     */
    static Integer step(int s, int d, int min, int max, boolean q67) {
        if (q67) return s + d < min || s + d > max ? null : s + d;
        int ns = clip9(s + d);
        return ns == s ? null : ns;
    }

    private static String skipReason(boolean q67, int s, int d, int min, int max) {
        return q67 ? "full 2-point step " + s + (d > 0 ? "+" : "") + d + " = " + (s + d) + " is outside the unit's scale " + min + ".." + max
                : "clipped value equals the coded value " + s;
    }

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
        private final List<Skipped> skipped = new ArrayList<>();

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

        void skip(String family, String unit, String id, String cell, String direction, String reason) {
            skipped.add(new Skipped(model, family, unit, id, cell, direction, reason));
        }

        Result result() { return new Result(List.copyOf(rows), List.copyOf(fleet), List.copyOf(skipped)); }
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
