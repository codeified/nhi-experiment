package com.nhi.experiment.experiments.report5protocol;

import com.nhi.experiment.data.V3Arm;
import com.nhi.experiment.data.V3Scenario;
import com.nhi.experiment.experiments.baseline.V3BaselineValidation;
import com.nhi.experiment.experiments.mse.MseAnalysis;
import com.nhi.experiment.experiments.mse.MseAnalysis.CardResult;
import com.nhi.experiment.experiments.mse.MseAnalysis.CardStatus;
import com.nhi.experiment.experiments.mse.MseAnalysis.Rule;
import com.nhi.experiment.experiments.mse.MseAnalysis.Target;
import com.nhi.experiment.experiments.perturbation.CoverageRules;
import com.nhi.experiment.experiments.perturbation.PerturbationProtocol;
import com.nhi.experiment.experiments.perturbation.PerturbationProtocol.GuideShiftRule;
import com.nhi.experiment.experiments.perturbation.PerturbationProtocol.Row;
import com.nhi.experiment.models.common.ModelOutcome;
import com.nhi.experiment.models.common.Provenance;
import com.nhi.experiment.models.common.SignalCell;
import com.nhi.experiment.models.common.V3Signal;
import com.nhi.experiment.models.guidebased.NhimgCodes.Card;
import com.nhi.experiment.models.guidebased.NhimgConfig;
import com.nhi.experiment.models.guidebased.NhimgModel;
import com.nhi.experiment.models.privilegeonly.PrivilegeOnlyBaseline;
import com.nhi.experiment.models.v2.V2CrosswalkModel;
import com.nhi.experiment.models.v3.V3RiskModel;
import com.nhi.experiment.models.weightedaverage.WeightedAverageModel;
import com.nhi.experiment.models.worstcase.WorstCaseBaseline;

import java.nio.file.Path;
import java.util.*;
import java.util.function.Function;

/**
 * Report 5 protocol on the six study models (docs/research/report5-protocol-all-models.md, P-062 as amended by section 1a,
 * P-069; researcher decisions recorded in DECISIONS.md on 2026-11-14: "go with recommendation B", the all-30 / Arm 1
 * confirmation, Q67 and the block acceptance of Q106). Added after cross-model outputs existed; EXPLORATORY; reported
 * beside the common protocol, which it does not replace. Verification of model behaviour only, never validation; no
 * label or expert rating enters.
 *
 * <p>Aggregation of rows produced by a fresh run of the unchanged common protocol ({@link PerturbationProtocol}) on the
 * input files given; saved rows are not reused (section 1a item 3). Per arm (Arm 1 primary, Arm 2 sensitivity) and per
 * card set (all 30; complete = no M or R input in the arm; gap = the rest; the split is input-defined and shared by every
 * signal model; the guide-based model is split by the same signal-model split):
 * <ul>
 *   <li>missing = F1 (one S/S0 cell to M) / F1-N (one coded guide unit to U); category-sensitive = perturbed low level
 *       differs from the perturbed high level;</li>
 *   <li>degraded = F4a (one S/S0 cell to [v-25, v+25] clipped) / F4-N-a (Q67 rule); category-sensitive as above;</li>
 *   <li>incorrect = F4b (v+25 or v-25, each only within 0..100) / F4-N-b (Q67: full 2-point steps only, skipped steps
 *       counted); category changed = perturbed low level differs from the baseline low level (SPEC_v3 section 8);
 *       under-reporting (-25 / -2) that lowers it = false reassurance; over-reporting (+25 / +2) that raises it =
 *       unnecessary escalation; the reverse directions are listed as opposite-direction shifts; rows where a point
 *       baseline becomes a range are counted;</li>
 *   <li>decision changed under each model's policy, split up and down (LOW &lt; MONITOR_REMEDIATE &lt; INVESTIGATE &lt;
 *       HIGH &lt; CRITICAL);</li>
 *   <li>MSE: generalised MSE (P-054), evidence only, both targets, each model's own no-gap cards within the card set;
 *       mean size over achievable cards including size 0;</li>
 *   <li>row statuses: T rows only enter rates; NO (no read cell changed, privilege only), DG (worst-case degraded where
 *       the capability rule cannot act: section 1a item 5 - DG unless D4.1 and D4.2 are both A or NA on the card, in which
 *       case T), and skipped guide-based steps are counted separately;</li>
 *   <li>worst case: missing and degraded "category-sensitive" are not applicable (a single level).</li>
 * </ul>
 * Intervals: scenario-cluster percentile bootstrap (cards resampled, B = 10,000, seed {@link #BOOTSTRAP_SEED}), only
 * where at least {@link #MIN_CARDS} cards contribute tested rows; never for the guide-based column (counts only).
 * Zero-width intervals are flagged. Readings of open questions Q68-Q72 follow the research-modeler's recommendations
 * (guide-based column kept, counts only; MSE means shown with "not comparable across columns"; Report 5 decision change
 * from the saved files, "own policy, not comparable"; each model's own unknown rule).
 */
public final class Report5AllModels {

    public static final long BOOTSTRAP_SEED = 20261114L;
    public static final int BOOTSTRAP_B = 10_000;
    public static final int MIN_CARDS = 8;

    public static final List<String> MODELS = List.of("v3", "guide-based", "v2", "weighted-average", "privilege-only", "worst-case");
    public static final List<String> CARD_SETS = List.of("all", "complete", "gap");

    /** One protocol row with the table's condition and status. */
    public record TableRow(String model, String arm, String condition, String family, String scenarioId, String cell,
                           String direction, String status, ModelOutcome base, ModelOutcome pert) {
        public boolean tested() { return status.equals("T"); }
        public boolean categorySensitive() {
            return condition.equals("incorrect") ? pert.low() != base.low() : pert.low() != pert.high();
        }
        public int decisionDirection() { return Integer.signum(pert.decision().ordinal() - base.decision().ordinal()); }
        public boolean under() { return direction.startsWith("-"); }
    }

    /** One cell of the long table. Empty strings for fields that do not apply. */
    public record Cell(String measure, String model, String configuration, String arm, String cardSet, String k, String n,
                       String rate, String ciLow, String ciHigh, String up, String down, String status, String note) { }

    public record Output(List<TableRow> rows, List<Cell> cells, List<PerturbationProtocol.Skipped> guideSkipped,
                         Map<V3Arm, List<String>> complete, Map<String, String> configurations) { }

    private record SignalModel(String label, String configuration, Set<V3Signal> reads, boolean worstCase,
                               Function<Map<V3Signal, SignalCell>, ModelOutcome> f) { }

    private final V3RiskModel v3 = new V3RiskModel();

    public Output run(List<V3Scenario> scenarios, Map<String, Card> cardsIn, Path expectedV3) {
        SortedMap<String, Card> cards = new TreeMap<>(cardsIn);
        if (cards.size() != 30 || scenarios.size() != 30) throw new IllegalStateException("expected 30 cards and 30 scenarios");
        WeightedAverageModel b2 = new WeightedAverageModel();
        V2CrosswalkModel v2 = new V2CrosswalkModel(V2CrosswalkModel.Crosswalk.X1, V2CrosswalkModel.Policy.SHARED);
        PrivilegeOnlyBaseline b1 = new PrivilegeOnlyBaseline();
        WorstCaseBaseline b3 = new WorstCaseBaseline(v3);
        NhimgModel nh = new NhimgModel(NhimgConfig.primary());
        NhimgModel nhS2 = new NhimgModel(NhimgConfig.nS2());
        List<SignalModel> signalModels = List.of(
                new SignalModel("v3", v3.config().describe(), CoverageRules.ALL_SIGNALS, false,
                        v -> com.nhi.experiment.experiments.runners.ThreeModelRunner.v3Outcome(v3.assess(v))),
                new SignalModel("v2", v2.describe(), CoverageRules.ALL_SIGNALS, false, v -> v2.assess(v).outcome()),
                new SignalModel("weighted-average", "B2 equal-dimension weights", CoverageRules.ALL_SIGNALS, false, v -> b2.assess(v).outcome()),
                new SignalModel("privilege-only", "B1 MAX(D4.1,D4.2,D4.3)/25", CoverageRules.B1_READS, false, v -> b1.assess(v).outcome()),
                new SignalModel("worst-case", "B3 (v3 high vector)", CoverageRules.ALL_SIGNALS, true,
                        v -> b3.assess(v, WorstCaseBaseline.Variant.B3).outcome()));
        Map<String, String> configs = new LinkedHashMap<>();
        configs.put("v3", v3.config().describe());
        configs.put("guide-based", "primary (first-pass AI codes), flag rule (Q38), shift rule " + GuideShiftRule.Q67.key());
        for (SignalModel sm : signalModels) if (!sm.label().equals("v3")) configs.put(sm.label(), sm.configuration());

        List<TableRow> rows = new ArrayList<>();
        Map<V3Arm, SortedMap<String, Map<V3Signal, SignalCell>>> vectors = new EnumMap<>(V3Arm.class);
        Map<V3Arm, List<String>> complete = new EnumMap<>(V3Arm.class);
        V3Arm[] arms = {V3Arm.ARM1, V3Arm.ARM2};
        for (V3Arm arm : arms) {
            SortedMap<String, Map<V3Signal, SignalCell>> m = new TreeMap<>();
            for (V3Scenario s : scenarios) m.put(s.scenarioId(), s.vector(arm));
            vectors.put(arm, m);
            List<String> c = new ArrayList<>();
            m.forEach((id, v) -> { if (isComplete(v)) c.add(id); });
            complete.put(arm, List.copyOf(c));
            for (SignalModel sm : signalModels) {
                for (Row r : PerturbationProtocol.signalModel(sm.label(), arm.key(), m, sm.f()).rows()) {
                    String cond = switch (r.family()) { case "F1" -> "missing"; case "F4a" -> "degraded"; case "F4b" -> "incorrect"; default -> null; };
                    if (cond == null) continue;
                    Map<V3Signal, SignalCell> base = m.get(r.scenarioId());
                    String st;
                    if (sm.worstCase() && cond.equals("degraded")) st = capabilityRuleCanAct(base) ? "T" : "DG";
                    else {
                        CoverageRules.RowStatus rs = CoverageRules.signalRowStatus(sm.reads(), false, r, base);
                        st = rs.name();
                    }
                    rows.add(new TableRow(sm.label(), arm.key(), cond, r.family(), r.scenarioId(), r.cell(), r.direction(), st, r.base(), r.perturbed()));
                }
            }
        }
        PerturbationProtocol.Result g = PerturbationProtocol.nhimg("guide-based", cards, CoverageRules.nhimgWithFlagRule(nh, cards), GuideShiftRule.Q67);
        List<TableRow> guideRows = new ArrayList<>();
        for (Row r : g.rows()) {
            String cond = switch (r.family()) { case "F1-N" -> "missing"; case "F4-N-a" -> "degraded"; case "F4-N-b" -> "incorrect"; default -> null; };
            if (cond == null) continue;
            String st = CoverageRules.nhimgRowStatus(r, cards.get(r.scenarioId())).name();
            guideRows.add(new TableRow("guide-based", "cards", cond, r.family(), r.scenarioId(), r.cell(), r.direction(), st, r.base(), r.perturbed()));
        }
        rows.addAll(guideRows);
        List<PerturbationProtocol.Skipped> skipped = g.skipped().stream().filter(k -> k.family().equals("F4-N-b")).toList();

        // ---- baselines and MSE
        Map<String, Map<V3Arm, Map<String, ModelOutcome>>> base = new HashMap<>();
        Map<String, Map<V3Arm, Map<Target, List<CardResult>>>> mse = new HashMap<>();
        for (SignalModel sm : signalModels) {
            for (V3Arm arm : arms) {
                Map<String, ModelOutcome> b = new TreeMap<>();
                vectors.get(arm).forEach((id, v) -> b.put(id, sm.f().apply(v)));
                base.computeIfAbsent(sm.label(), k -> new EnumMap<>(V3Arm.class)).put(arm, b);
                Map<Target, List<CardResult>> t = new EnumMap<>(Target.class);
                for (Target target : Target.values())
                    t.put(target, MseAnalysis.run(vectors.get(arm), sm.f(), MseAnalysis.SIGNALS, target, Rule.EVIDENCE_ONLY));
                mse.computeIfAbsent(sm.label(), k -> new EnumMap<>(V3Arm.class)).put(arm, t);
            }
        }
        Function<Card, ModelOutcome> nhF = CoverageRules.nhimgWithFlagRule(nh, cards), nhS2F = CoverageRules.nhimgWithFlagRule(nhS2, cards);
        Map<String, ModelOutcome> nhBase = new TreeMap<>();
        cards.forEach((id, c) -> nhBase.put(id, nhF.apply(c)));
        Map<Target, List<CardResult>> nhMse = new EnumMap<>(Target.class), nhS2Mse = new EnumMap<>(Target.class);
        for (Target target : Target.values()) {
            nhMse.put(target, MseAnalysis.run(cards, nhF, MseAnalysis.NHIMG, target, Rule.EVIDENCE_ONLY));
            nhS2Mse.put(target, MseAnalysis.run(cards, nhS2F, MseAnalysis.NHIMG, target, Rule.EVIDENCE_ONLY));
        }
        Map<V3Arm, Map<String, Boolean>> v3Match = new EnumMap<>(V3Arm.class);
        if (expectedV3 != null) {
            for (V3BaselineValidation.Row r : new V3BaselineValidation(v3).run(scenarios, expectedV3).rows())
                v3Match.computeIfAbsent(r.arm(), k -> new TreeMap<>()).put(r.scenarioId(), r.matches());
        }

        // ---- cells
        List<Cell> cells = new ArrayList<>();
        for (V3Arm arm : arms) {
            Set<String> comp = new TreeSet<>(complete.get(arm));
            for (String set : CARD_SETS) {
                Set<String> ids = new TreeSet<>();
                for (String id : vectors.get(arm).keySet()) {
                    boolean c = comp.contains(id);
                    if (set.equals("all") || (set.equals("complete") && c) || (set.equals("gap") && !c)) ids.add(id);
                }
                for (String model : MODELS) {
                    boolean guide = model.equals("guide-based");
                    List<TableRow> mr = new ArrayList<>();
                    for (TableRow r : guide ? guideRows : rows)
                        if (r.model().equals(model) && (guide || r.arm().equals(arm.key())) && ids.contains(r.scenarioId())) mr.add(r);
                    Map<String, ModelOutcome> b = guide ? nhBase : base.get(model).get(arm);
                    Map<Target, List<CardResult>> ms = guide ? nhMse : mse.get(model).get(arm);
                    String cfg = configs.get(model);
                    Cells out = new Cells(cells, model, cfg, arm.key(), set, guide);
                    out.add("card set", Integer.toString(ids.size()), "", "", "", "", "",
                            "complete " + count(ids, comp, true) + " / gap " + count(ids, comp, false)
                                    + (guide ? "; guide-based split by the signal-model inputs of this arm" : ""));
                    int resolved = 0;
                    for (String id : ids) if (b.get(id).low() == b.get(id).high()) resolved++;
                    out.ratio("baseline: resolved (low level = high level)", resolved, ids.size(), "", model.equals("worst-case") ? "single level by construction" : "");
                    if (model.equals("v3")) {
                        if (v3Match.isEmpty()) out.add("baseline: v3 equals expected outputs", "", "", "", "", "", "not checked", "no expected-output file given");
                        else {
                            int ok = 0;
                            for (String id : ids) if (v3Match.get(arm).get(id)) ok++;
                            out.ratio("baseline: v3 equals expected outputs", ok, ids.size(), "", "verification against the reference code's outputs (" + expectedV3 + ")");
                        }
                    }
                    boolean wc = model.equals("worst-case");
                    for (String cond : List.of("missing", "degraded", "incorrect")) {
                        List<TableRow> all = mr.stream().filter(r -> r.condition().equals(cond)).toList();
                        List<TableRow> t = all.stream().filter(TableRow::tested).toList();
                        String label = cond.substring(0, 1).toUpperCase(Locale.ROOT) + cond.substring(1);
                        if (!cond.equals("incorrect")) {
                            if (wc) out.add(label + ": category-sensitive", "", Integer.toString(t.size()), "", "", "", "NA",
                                    "not applicable: worst case has a single level" + (cond.equals("degraded") ? "; T only where the capability rule can act (section 1a item 5)" : ""));
                            else {
                                out.rate(label + ": category-sensitive", t, TableRow::categorySensitive, "", guide ? "counts only" : "");
                                int already = (int) t.stream().filter(r -> r.base().low() != r.base().high()).count();
                                out.add("  of which the baseline was already a range (sensitive by construction)", Integer.toString(already),
                                        Integer.toString(t.size()), "", "", "", "", "reading aid: on a card whose own baseline spans more"
                                                + " than one level, a removal or widening cannot narrow the range, so the row counts as sensitive");
                            }
                        } else {
                            out.rate("Incorrect: category changed", t, TableRow::categorySensitive, "", guide ? "counts only" : "");
                            List<TableRow> under = t.stream().filter(TableRow::under).toList(), over = t.stream().filter(r -> !r.under()).toList();
                            out.rate("  of which under-reporting: false reassurance", under, r -> r.pert().low() < r.base().low(), "", "");
                            out.rate("  of which over-reporting: unnecessary escalation", over, r -> r.pert().low() > r.base().low(), "", "");
                            List<String> opp = new ArrayList<>();
                            for (TableRow r : t)
                                if ((r.under() && r.pert().low() > r.base().low()) || (!r.under() && r.pert().low() < r.base().low()))
                                    opp.add(r.scenarioId() + " " + r.cell() + " " + r.direction());
                            out.add("  opposite-direction shifts (review)", Integer.toString(opp.size()), Integer.toString(t.size()), "", "", "", "",
                                    String.join("; ", opp));
                            List<String> ranged = new ArrayList<>();
                            for (TableRow r : t)
                                if (r.base().low() == r.base().high() && r.pert().low() != r.pert().high())
                                    ranged.add(r.scenarioId() + " " + r.cell() + " " + r.direction());
                            out.add("  point baseline became a range (listed)", Integer.toString(ranged.size()), Integer.toString(t.size()), "", "", "", "",
                                    String.join("; ", ranged));
                        }
                        out.decision(label + ": decision changed (up, down)", t);
                        int no = (int) all.stream().filter(r -> r.status().equals("NO")).count();
                        int dg = (int) all.stream().filter(r -> r.status().equals("DG")).count();
                        String extra = "";
                        int sk = 0;
                        if (guide && cond.equals("incorrect")) {
                            for (PerturbationProtocol.Skipped k : skipped) if (ids.contains(k.scenarioId())) sk++;
                            extra = "; skipped (full 2-point step does not fit, Q67) " + sk;
                        }
                        out.add(label + ": rows not in rates (NO / DG / skipped)", Integer.toString(no + dg + sk), Integer.toString(all.size() + sk),
                                "", "", "", "", "NO " + no + "; DG " + dg + extra);
                    }
                    for (Target target : Target.values()) {
                        List<CardResult> res = ms.get(target).stream().filter(r -> ids.contains(r.id())).toList();
                        String name = target == Target.PRIORITY_FLOOR ? "MSE priority floor, evidence only" : "MSE exact category, evidence only";
                        String note = mseNote(res) + "; not comparable across columns";
                        if (guide) {
                            List<CardResult> comp2 = nhS2Mse.get(target).stream().filter(r -> ids.contains(r.id())).toList();
                            note += "; companion N-S2 (unknown low 0): " + mseShort(comp2);
                        }
                        if (wc && target == Target.PRIORITY_FLOOR) note += "; trivial by construction where the card is eligible";
                        int eligible = (int) res.stream().filter(CardResult::eligible).count();
                        int achievable = (int) res.stream().filter(r -> r.status() == CardStatus.SOLVED || r.status() == CardStatus.TRIVIAL).count();
                        out.add(name, Integer.toString(achievable), Integer.toString(eligible),
                                eligible == 0 ? "" : fmt((double) achievable / eligible), "", "", "", note);
                    }
                }
            }
        }
        return new Output(List.copyOf(rows), List.copyOf(cells), skipped, complete, configs);
    }

    // ------------------------------------------------------------------ cell builder

    private static final class Cells {
        final List<Cell> out;
        final String model, cfg, arm, set;
        final boolean countsOnly;
        Cells(List<Cell> out, String model, String cfg, String arm, String set, boolean countsOnly) {
            this.out = out; this.model = model; this.cfg = cfg; this.arm = arm; this.set = set; this.countsOnly = countsOnly;
        }
        void add(String measure, String k, String n, String rate, String up, String down, String status, String note) {
            out.add(new Cell(measure, model, cfg, arm, set, k, n, rate, "", "", up, down, status, note));
        }
        void ratio(String measure, int k, int n, String status, String note) {
            out.add(new Cell(measure, model, cfg, arm, set, Integer.toString(k), Integer.toString(n), n == 0 ? "" : fmt((double) k / n), "", "", "", "", status, note));
        }
        void rate(String measure, List<TableRow> t, java.util.function.Predicate<TableRow> hit, String status, String note) {
            int k = (int) t.stream().filter(hit).count();
            double[] ci = countsOnly ? null : clusterBootstrap(t, hit);
            String n2 = note;
            if (ci != null && ci[0] == ci[1]) n2 = (n2.isEmpty() ? "" : n2 + "; ") + "zero-width interval";
            if (!countsOnly && ci == null && !t.isEmpty()) n2 = (n2.isEmpty() ? "" : n2 + "; ") + "fewer than " + MIN_CARDS + " cards: counts only";
            out.add(new Cell(measure, model, cfg, arm, set, Integer.toString(k), Integer.toString(t.size()),
                    t.isEmpty() ? "" : fmt((double) k / t.size()), ci == null ? "" : fmt(ci[0]), ci == null ? "" : fmt(ci[1]),
                    "", "", t.isEmpty() ? "no tested rows" : status, n2));
        }
        void decision(String measure, List<TableRow> t) {
            int up = (int) t.stream().filter(r -> r.decisionDirection() > 0).count();
            int down = (int) t.stream().filter(r -> r.decisionDirection() < 0).count();
            double[] ci = countsOnly ? null : clusterBootstrap(t, r -> r.decisionDirection() != 0);
            String note = "";
            if (ci != null && ci[0] == ci[1]) note = "zero-width interval";
            if (!countsOnly && ci == null && !t.isEmpty()) note = "fewer than " + MIN_CARDS + " cards: counts only";
            out.add(new Cell(measure, model, cfg, arm, set, Integer.toString(up + down), Integer.toString(t.size()),
                    t.isEmpty() ? "" : fmt((double) (up + down) / t.size()), ci == null ? "" : fmt(ci[0]), ci == null ? "" : fmt(ci[1]),
                    Integer.toString(up), Integer.toString(down), t.isEmpty() ? "no tested rows" : "", note));
        }
    }

    // ------------------------------------------------------------------ helpers

    /** No missing and no partial-range input (section 1a item 4). */
    public static boolean isComplete(Map<V3Signal, SignalCell> v) {
        for (SignalCell c : v.values()) if (c.provenance() == Provenance.M || c.provenance() == Provenance.R) return false;
        return true;
    }

    /** Capability rule (R11) precondition: D4.1 and D4.2 both A or NA (section 1a item 5). */
    public static boolean capabilityRuleCanAct(Map<V3Signal, SignalCell> v) {
        return aOrNa(v.get(V3Signal.D4_1)) && aOrNa(v.get(V3Signal.D4_2));
    }

    private static boolean aOrNa(SignalCell c) { return c.provenance() == Provenance.A || c.provenance() == Provenance.NA; }

    private static int count(Set<String> ids, Set<String> comp, boolean inComplete) {
        int n = 0;
        for (String id : ids) if (comp.contains(id) == inComplete) n++;
        return n;
    }

    private static String mseNote(List<CardResult> res) {
        int eligible = 0, trivial = 0, notAch = 0, solved = 0;
        double sumSize = 0, sumSel = 0;
        for (CardResult r : res) {
            switch (r.status()) {
                case INELIGIBLE_GAP -> { }
                case TRIVIAL -> { eligible++; trivial++; sumSel += r.selectable().size(); }
                case NOT_ACHIEVABLE -> { eligible++; notAch++; sumSel += r.selectable().size(); }
                case SOLVED -> { eligible++; solved++; sumSize += r.minimumSize(); sumSel += r.selectable().size(); }
            }
        }
        int ach = trivial + solved;
        return "eligible (own no-gap cards) " + eligible + "; achievable " + ach + "; mean size over achievable incl. size 0 "
                + (ach == 0 ? "n/a" : fmt(sumSize / ach)) + "; trivial " + trivial + "; not achievable " + notAch
                + "; mean selectable units " + (eligible == 0 ? "n/a" : fmt(sumSel / eligible));
    }

    private static String mseShort(List<CardResult> res) {
        int eligible = 0, ach = 0;
        double sum = 0;
        for (CardResult r : res) {
            if (r.status() == CardStatus.INELIGIBLE_GAP) continue;
            eligible++;
            if (r.status() == CardStatus.SOLVED || r.status() == CardStatus.TRIVIAL) { ach++; sum += Math.max(0, r.minimumSize()); }
        }
        return ach + "/" + eligible + ", mean " + (ach == 0 ? "n/a" : fmt(sum / ach));
    }

    /**
     * Scenario-cluster percentile bootstrap of sum(k)/sum(n): the cards that contribute tested rows are resampled with
     * replacement; null when fewer than {@link #MIN_CARDS} cards contribute. java.util.Random seeded with
     * {@link #BOOTSTRAP_SEED} for every cell; 95% interval by linear interpolation (position p x (B - 1)).
     */
    static double[] clusterBootstrap(List<TableRow> t, java.util.function.Predicate<TableRow> hit) {
        Map<String, int[]> byCard = new TreeMap<>();
        for (TableRow r : t) {
            int[] a = byCard.computeIfAbsent(r.scenarioId(), k -> new int[2]);
            a[1]++;
            if (hit.test(r)) a[0]++;
        }
        if (byCard.size() < MIN_CARDS) return null;
        List<int[]> cl = new ArrayList<>(byCard.values());
        int m = cl.size();
        Random rnd = new Random(BOOTSTRAP_SEED);
        double[] stats = new double[BOOTSTRAP_B];
        for (int b = 0; b < BOOTSTRAP_B; b++) {
            int k = 0, n = 0;
            for (int i = 0; i < m; i++) { int[] a = cl.get(rnd.nextInt(m)); k += a[0]; n += a[1]; }
            stats[b] = (double) k / n;
        }
        Arrays.sort(stats);
        return new double[]{percentile(stats, 0.025), percentile(stats, 0.975)};
    }

    static double percentile(double[] sorted, double p) {
        double pos = p * (sorted.length - 1);
        int lo = (int) Math.floor(pos);
        int hi = Math.min(sorted.length - 1, lo + 1);
        return sorted[lo] + (pos - lo) * (sorted[hi] - sorted[lo]);
    }

    public static String fmt(double d) {
        if (Double.isNaN(d)) return "NaN";
        if (d == Math.rint(d)) return Long.toString((long) d);
        return String.format(Locale.ROOT, "%.4f", d).replaceAll("0+$", "");
    }
}
