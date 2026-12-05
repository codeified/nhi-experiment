package com.nhi.experiment.experiments.runners;

import com.nhi.experiment.data.NhimgCardLoader;
import com.nhi.experiment.data.V3Arm;
import com.nhi.experiment.data.V3DatasetLoader;
import com.nhi.experiment.data.V3Scenario;
import com.nhi.experiment.experiments.mse.MseAnalysis;
import com.nhi.experiment.experiments.mse.V3MseAnalysis;
import com.nhi.experiment.experiments.perturbation.CoverageRules;
import com.nhi.experiment.experiments.perturbation.PerturbationProtocol;
import com.nhi.experiment.models.common.ModelOutcome;
import com.nhi.experiment.models.common.PriorityQueueStats;
import com.nhi.experiment.models.common.SignalCell;
import com.nhi.experiment.models.common.V3Decision;
import com.nhi.experiment.models.common.V3Signal;
import com.nhi.experiment.models.guidebased.NhimgConfig;
import com.nhi.experiment.models.guidebased.NhimgModel;
import com.nhi.experiment.models.privilegeonly.PrivilegeOnlyBaseline;
import com.nhi.experiment.models.v2.V2CrosswalkModel;
import com.nhi.experiment.models.v3.V3RiskModel;
import com.nhi.experiment.models.weightedaverage.WeightedAverageModel;
import com.nhi.experiment.models.worstcase.WorstCaseBaseline;
import com.nhi.experiment.experiments.perturbation.CoverageRules.RowStatus;
import com.nhi.experiment.experiments.mse.MseAnalysis.*;
import com.nhi.experiment.models.guidebased.NhimgCodes.*;
import com.nhi.experiment.experiments.perturbation.PerturbationProtocol.Row;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.function.Function;

import static com.nhi.experiment.experiments.runners.ThreeModelRunner.csv;
import static com.nhi.experiment.experiments.runners.ThreeModelRunner.fmt;

/**
 * Coverage completion run (coverage-completion-proposal.md sections 3-6; researcher responses recorded in DECISIONS.md,
 * "Researcher responses to the coverage-completion proposals", 2026-11-13 late). VERIFICATION of the implementation and
 * description of model behaviour on synthetic development cards S01-S30; nothing here is validation, and nothing was
 * compared with labels or expert ratings.
 * <ol>
 *   <li>v2 baseline: X1 / D-a (primary), X2 / D-a and X1 / D-c (appendix), both arms; decision distribution of all models.</li>
 *   <li>Common perturbation protocol ({@link PerturbationProtocol#signalModel}, unchanged) for v2 (three configurations),
 *       B1 and B3 (primary variant), beside v3 and the weighted-average model, both arms; NHIMG-based through
 *       {@link PerturbationProtocol#nhimg} (unchanged) with the override-flag rule.</li>
 *   <li>Row status T / NO / NA / DG on every row; rates from T rows only; "before relabelling" rates (all rows, NHIMG
 *       flags held fixed) for v3, weighted-average and NHIMG, which reproduce the first-pass summary file.</li>
 *   <li>Generalised MSE for v3, weighted-average, v2, B1, B3 (signals, both arms) and NHIMG (primary and the
 *       unknown-low-0 companion N-S2) with essential / appearance rates.</li>
 * </ol>
 * Generic-pattern sets (column {@code patternSet}): v3, weighted-average and NHIMG-based are in the pre-registered
 * three-model set and the amended four-model set; v2 (X1, D-a) is in the amended four-model set only (researcher decision,
 * made after first results were seen); B1 and B3 are baseline comparators outside the rule; the v2 X2 and D-c rows are
 * appendix sensitivity rows. No pattern is classified here (no generic-pattern rule has its deferred size e).
 */
public final class CoverageCompletionRunner {

    public static final Path DEFAULT_OUTPUT = Path.of("target", "experiment-results", "coverage-completion");

    static final String SET_3_AND_4 = "3-model+4-model";
    static final String SET_4_ONLY = "4-model-only";
    static final String SET_OUTSIDE = "outside (baseline comparator)";
    static final String SET_APPENDIX = "appendix (sensitivity)";

    /** One model run through the generalised MSE (inputs keyed by card id). */
    record MseModel(String label, String arm, SortedMap<String, ?> inputs, Function<Object, ModelOutcome> f, Units<Object> units, boolean nhimg) { }

    /** One signal model in the protocol. */
    record SignalModel(String label, String patternSet, Set<V3Signal> reads, boolean b3,
                       Function<Map<V3Signal, SignalCell>, ModelOutcome> f) { }

    private final PerturbationProtocol.GuideShiftRule guideShiftRule;

    /** Default guide-based shift rule: {@link PerturbationProtocol.GuideShiftRule#Q67} (researcher ruling, 2026-11-14). */
    public CoverageCompletionRunner() { this(PerturbationProtocol.GuideShiftRule.Q67); }

    /** {@code CLIP_0_9_LEGACY} reproduces the outputs recorded before the Q67 ruling. */
    public CoverageCompletionRunner(PerturbationProtocol.GuideShiftRule guideShiftRule) {
        this.guideShiftRule = Objects.requireNonNull(guideShiftRule, "guideShiftRule");
    }

    /** Options: [outputDir] [--data=...] [--nhimg=...] [--nhimg-shift-rule=q67|clip09-legacy]. */
    public static void main(String[] args) {
        Path out = DEFAULT_OUTPUT, data = V3DatasetLoader.DEFAULT_PATH, nhimg = NhimgCardLoader.DEFAULT_PATH;
        PerturbationProtocol.GuideShiftRule rule = PerturbationProtocol.GuideShiftRule.Q67;
        for (String a : args) {
            if (a.startsWith("--data=")) data = Path.of(a.substring(7));
            else if (a.startsWith("--nhimg=")) nhimg = Path.of(a.substring(8));
            else if (a.startsWith("--nhimg-shift-rule=")) rule = PerturbationProtocol.GuideShiftRule.fromKey(a.substring(19));
            else if (a.startsWith("--")) throw new IllegalArgumentException("unknown option " + a);
            else out = Path.of(a);
        }
        new CoverageCompletionRunner(rule).run(out, data, nhimg).forEach(System.out::println);
    }

    public List<String> run(Path out, Path dataPath, Path nhimgPath) {
        List<V3Scenario> scenarios = new V3DatasetLoader().load(dataPath);
        Map<String, Card> cards = new TreeMap<>(new NhimgCardLoader().load(nhimgPath).cards());
        if (cards.size() != 30) throw new IllegalStateException("expected 30 NHIMG cards");
        Map<String, List<String>> files = new LinkedHashMap<>();
        List<String> log = new ArrayList<>();
        log.add("Coverage completion run (verification and model behaviour on synthetic development cards S01-S30; not validation).");
        log.add("Added after first results were seen (dated post-hoc amendment, 2026-11-13). No parameter was tuned; nothing was compared with labels or experts.");
        log.add(ThreeModelRunner.FIRST_PASS_NOTE);

        V3RiskModel v3 = new V3RiskModel();
        WeightedAverageModel b2 = new WeightedAverageModel();
        V2CrosswalkModel v2 = new V2CrosswalkModel(V2CrosswalkModel.Crosswalk.X1, V2CrosswalkModel.Policy.SHARED);
        V2CrosswalkModel v2x2 = new V2CrosswalkModel(V2CrosswalkModel.Crosswalk.X2, V2CrosswalkModel.Policy.SHARED);
        V2CrosswalkModel v2dc = new V2CrosswalkModel(V2CrosswalkModel.Crosswalk.X1, V2CrosswalkModel.Policy.NATIVE);
        PrivilegeOnlyBaseline b1 = new PrivilegeOnlyBaseline();
        WorstCaseBaseline b3 = new WorstCaseBaseline(v3);
        NhimgModel nh = new NhimgModel(NhimgConfig.primary());
        NhimgModel nhS2 = new NhimgModel(NhimgConfig.nS2());

        Map<V3Arm, SortedMap<String, Map<V3Signal, SignalCell>>> vectors = new EnumMap<>(V3Arm.class);
        for (V3Arm arm : V3Arm.values()) {
            SortedMap<String, Map<V3Signal, SignalCell>> m = new TreeMap<>();
            for (V3Scenario s : scenarios) m.put(s.scenarioId(), s.vector(arm));
            vectors.put(arm, m);
        }

        List<SignalModel> signalModels = List.of(
                new SignalModel("v3", SET_3_AND_4, CoverageRules.ALL_SIGNALS, false, v -> ThreeModelRunner.v3Outcome(v3.assess(v))),
                new SignalModel("weighted-average", SET_3_AND_4, CoverageRules.ALL_SIGNALS, false, v -> b2.assess(v).outcome()),
                new SignalModel("v2", SET_4_ONLY, CoverageRules.ALL_SIGNALS, false, v -> v2.assess(v).outcome()),
                new SignalModel("v2-X2-sensitivity", SET_APPENDIX, CoverageRules.ALL_SIGNALS, false, v -> v2x2.assess(v).outcome()),
                new SignalModel("v2-Dc-native-policy", SET_APPENDIX, CoverageRules.ALL_SIGNALS, false, v -> v2dc.assess(v).outcome()),
                new SignalModel("B1-privilege-only", SET_OUTSIDE, CoverageRules.B1_READS, false, v -> b1.assess(v).outcome()),
                new SignalModel("B3-worst-case", SET_OUTSIDE, CoverageRules.ALL_SIGNALS, true,
                        v -> b3.assess(v, WorstCaseBaseline.Variant.B3).outcome()));

        // ================================================================ step 1: v2 baseline and all-model distribution
        List<String> v2Csv = new ArrayList<>();
        List<String> head = new ArrayList<>(List.of("configuration", "arm", "scenarioId"));
        for (V2CrosswalkModel.Input in : V2CrosswalkModel.Input.values()) { head.add(in.name() + "Low"); head.add(in.name() + "High"); }
        for (V2CrosswalkModel.Input in : V2CrosswalkModel.Input.values()) head.add(in.name() + "Quality");
        head.addAll(List.of("riskLow", "riskHigh", "riskLowExact", "riskHighExact", "lowCategory", "highCategory", "lowLevel",
                "highLevel", "decision", "evidenceGap", "worstCaseViewDecision", "confidence", "nativeDecisionCategory", "lowConfidence"));
        v2Csv.add(csv(head.toArray()));
        List<String> dist = new ArrayList<>();
        dist.add(csv("model", "configuration", "patternSet", "arm", "LOW", "MONITOR_REMEDIATE", "INVESTIGATE", "HIGH", "CRITICAL", "evidenceGaps", "scenarios"));
        Map<String, String> v2Headline = new LinkedHashMap<>();
        for (V2CrosswalkModel m : List.of(v2, v2x2, v2dc)) {
            for (V3Arm arm : new V3Arm[]{V3Arm.ARM2, V3Arm.ARM1}) {
                List<V3Decision> ds = new ArrayList<>();
                int gaps = 0, lowConf = 0;
                for (V3Scenario s : scenarios) {
                    V2CrosswalkModel.Result r = m.assess(s.vector(arm));
                    ds.add(r.decision());
                    if (r.evidenceGap()) gaps++;
                    if (r.lowConfidence()) lowConf++;
                    List<Object> row = new ArrayList<>(List.of(m.describe(), arm.key(), s.scenarioId()));
                    for (V2CrosswalkModel.Input in : V2CrosswalkModel.Input.values()) { row.add(r.inputLow().get(in)); row.add(r.inputHigh().get(in)); }
                    for (V2CrosswalkModel.Input in : V2CrosswalkModel.Input.values()) row.add(r.quality().get(in));
                    row.addAll(List.of(fmt(r.riskLow()), fmt(r.riskHigh()), V2CrosswalkModel.Result.exact(r.exactLow3200()),
                            V2CrosswalkModel.Result.exact(r.exactHigh3200()), r.lowCategory(), r.highCategory(), r.lowLevel(), r.highLevel(),
                            r.decision(), r.evidenceGap(), r.worstCaseDecision(), fmt(r.confidence()), r.decisionCategory(), r.lowConfidence()));
                    v2Csv.add(csv(row.toArray()));
                }
                String set = m == v2 ? SET_4_ONLY : SET_APPENDIX;
                dist.add(distribution(m == v2 ? "v2" : m == v2x2 ? "v2-X2-sensitivity" : "v2-Dc-native-policy", m.describe(), set, arm.key(), ds, gaps));
                v2Headline.put(m.describe() + " " + arm.key(), counts(ds) + "; gaps " + gaps + (m == v2dc ? "; lowConfidence " + lowConf : ""));
            }
        }
        for (V3Arm arm : new V3Arm[]{V3Arm.ARM2, V3Arm.ARM1}) {
            for (SignalModel sm : signalModels) {
                if (sm.label().startsWith("v2")) continue;
                List<V3Decision> ds = new ArrayList<>();
                int gaps = 0;
                for (Map<V3Signal, SignalCell> v : vectors.get(arm).values()) {
                    ModelOutcome o = sm.f().apply(v);
                    ds.add(o.decision());
                    if (o.evidenceGap()) gaps++;
                }
                dist.add(distribution(sm.label(), sm.label().equals("v3") ? v3.config().describe() : "", sm.patternSet(), arm.key(), ds, gaps));
            }
        }
        {
            List<V3Decision> ds = new ArrayList<>();
            int gaps = 0;
            for (Card c : cards.values()) { NhimgModel.Assessment a = nh.assess(c); ds.add(a.decision()); if (a.evidenceGap()) gaps++; }
            dist.add(distribution("nhimg-based", "primary", SET_3_AND_4, "cards (first-pass)", ds, gaps));
        }
        files.put("v2_baseline.csv", v2Csv);
        files.put("decision_distribution_all_models.csv", dist);
        List<String> queue = new ArrayList<>();
        queue.add(csv("model", "arm", "scenarioId", "position", "rankKey"));
        for (V3Arm arm : new V3Arm[]{V3Arm.ARM2, V3Arm.ARM1})
            for (SignalModel sm : signalModels) if (sm.label().startsWith("v2")) addQueue(queue, sm.label(), arm.key(), vectors.get(arm), sm.f());
        files.put("v2_baseline_queues.csv", queue);

        // ================================================================ steps 2, 3, 5, 6: perturbation protocol
        record Tagged(Row row, String patternSet, RowStatus status, String flagRule) { }
        List<Tagged> after = new ArrayList<>();
        List<Tagged> nhimgFlagsFixed = new ArrayList<>();
        List<PerturbationProtocol.FleetStat> fleet = new ArrayList<>();
        List<Row> beforeRows = new ArrayList<>();
        for (V3Arm arm : new V3Arm[]{V3Arm.ARM2, V3Arm.ARM1}) {
            for (SignalModel sm : signalModels) {
                PerturbationProtocol.Result r = PerturbationProtocol.signalModel(sm.label(), arm.key(), vectors.get(arm), sm.f());
                for (Row row : r.rows()) {
                    RowStatus st = CoverageRules.signalRowStatus(sm.reads(), sm.b3(), row, vectors.get(arm).get(row.scenarioId()));
                    after.add(new Tagged(row, sm.patternSet(), st, ""));
                }
                fleet.addAll(r.fleet());
                if (sm.label().equals("v3") || sm.label().equals("weighted-average")) beforeRows.addAll(r.rows());
            }
        }
        PerturbationProtocol.Result nhFixed = PerturbationProtocol.nhimg("nhimg-based", cards, c -> nh.assess(c).outcome(), guideShiftRule);
        PerturbationProtocol.Result nhRule = PerturbationProtocol.nhimg("nhimg-based", cards, CoverageRules.nhimgWithFlagRule(nh, cards), guideShiftRule);
        beforeRows.addAll(nhFixed.rows());
        for (Row row : nhFixed.rows())
            nhimgFlagsFixed.add(new Tagged(row, SET_3_AND_4, CoverageRules.nhimgRowStatus(row, cards.get(row.scenarioId())), ""));
        for (Row row : nhRule.rows()) {
            Card base = cards.get(row.scenarioId());
            after.add(new Tagged(row, SET_3_AND_4, CoverageRules.nhimgRowStatus(row, base), CoverageRules.flagRuleNote(row, base, nh.config())));
        }
        fleet.addAll(nhRule.fleet());

        List<String> runs = new ArrayList<>();
        runs.add(csv("model", "patternSet", "arm", "family", "unit", "scenarioId", "cell", "direction", "status", "baseLow", "baseHigh",
                "baseDecision", "baseGap", "pertLow", "pertHigh", "pertDecision", "pertGap", "decisionChanged", "decisionDirection",
                "gapOpened", "gapClosed", "lowChanged", "highChanged", "widthChange", "rankBefore", "rankAfter", "rankDisplacement",
                "top10Before", "top10After", "flagRule", "note"));
        for (Tagged t : after) {
            Row r = t.row();
            boolean wc = r.model().equals("B3-worst-case");
            runs.add(csv(r.model(), t.patternSet(), r.arm(), r.family(), r.unit(), r.scenarioId(), r.cell(), r.direction(), t.status(),
                    r.base().low(), r.base().high(), r.base().decision(), wc ? "NA" : r.base().evidenceGap(), r.perturbed().low(),
                    r.perturbed().high(), r.perturbed().decision(), wc ? "NA" : r.perturbed().evidenceGap(), r.decisionChanged(),
                    r.decisionDirection(), wc ? "NA" : r.gapOpened(), wc ? "NA" : r.gapClosed(), r.lowChanged(), r.highChanged(),
                    wc ? "NA" : r.widthChange(), r.rankBefore(), r.rankAfter(), r.rankDisplacement(), r.top10Before(), r.top10After(),
                    t.flagRule(), r.note()));
        }
        files.put("perturbation_runs.csv", runs);

        // ---- "before relabelling": the existing summary format, all rows, NHIMG flags fixed (must equal the first-pass file)
        List<String> before = new ArrayList<>();
        before.add(csv("model", "arm", "family", "unit", "tests", "decisionChanged", "decisionChangedRate", "up", "down",
                "gapOpened", "gapClosed", "lowChanged", "lowChangedRate", "highChanged", "highChangedRate", "meanWidthChange",
                "meanRankDisplacement", "top10MembershipChanged"));
        for (PerturbationProtocol.Summary s : PerturbationProtocol.summarize(beforeRows))
            before.add(csv(s.model(), s.arm(), s.family(), s.unit(), s.tests(), s.decisionChanged(), fmt(s.rate(s.decisionChanged())),
                    s.up(), s.down(), s.gapOpened(), s.gapClosed(), s.lowChanged(), fmt(s.rate(s.lowChanged())), s.highChanged(),
                    fmt(s.rate(s.highChanged())), fmt((double) s.sumWidthChange() / s.tests()),
                    fmt((double) s.sumRankDisplacement() / s.tests()), s.top10Changed()));
        files.put("perturbation_summary_before_relabelling.csv", before);

        // ---- "after": T rows only, every model
        List<Agg> afterAgg = aggregate(after.stream().map(t -> new StatusRow(t.row(), t.patternSet(), t.status())).toList(), false);
        List<String> sum = new ArrayList<>();
        sum.add(csv("model", "patternSet", "arm", "family", "unit", "rowsTotal", "testsT", "excludedNO", "excludedDG",
                "decisionChanged", "decisionChangedRate", "up", "down", "gapOpened", "gapClosed", "lowChanged", "lowChangedRate",
                "highChanged", "highChangedRate", "meanWidthChange", "meanRankDisplacement", "top10MembershipChanged"));
        for (Agg a : afterAgg) sum.add(a.csvRow());
        files.put("perturbation_summary.csv", sum);
        List<String> structural = new ArrayList<>();
        structural.add(csv("model", "arm", "family", "unit", "rowsTotal", "T", "NO", "DG", "meaning"));
        for (Agg a : afterAgg) {
            if (a.no == 0 && a.dg == 0) continue;
            List<String> meaning = new ArrayList<>();
            if (a.no > 0) meaning.add("NO = not read by the model (no cell the model reads was changed)");
            if (a.dg > 0) meaning.add("DG = duplicates F4b +25 (B3 reads only the high vector)");
            structural.add(csv(a.model, a.arm, a.family, a.unit, a.total, a.t, a.no, a.dg, String.join("; ", meaning)));
        }
        files.put("perturbation_structural.csv", structural);

        // ---- per signal / factor cell for the single-cell families (detail)
        List<Agg> byCell = aggregate(after.stream().filter(t -> isSingleCell(t.row().family()))
                .map(t -> new StatusRow(t.row(), t.patternSet(), t.status())).toList(), true);
        List<String> cellCsv = new ArrayList<>();
        cellCsv.add(csv("model", "patternSet", "arm", "family", "cell", "rowsTotal", "testsT", "excludedNO", "excludedDG",
                "decisionChanged", "decisionChangedRate", "up", "down", "gapOpened", "gapClosed", "lowChanged", "lowChangedRate",
                "highChanged", "highChangedRate", "meanWidthChange", "meanRankDisplacement", "top10MembershipChanged"));
        for (Agg a : byCell) if (!a.unit.equals("ALL")) cellCsv.add(a.csvRow());
        files.put("perturbation_summary_by_cell.csv", cellCsv);

        // ---- before / after for v3, weighted-average and NHIMG (NHIMG decomposed into status-only and flag-rule-only)
        List<Agg> beforeAgg = aggregate(beforeRows.stream().map(r -> new StatusRow(r, SET_3_AND_4, RowStatus.T)).toList(), false);
        List<Agg> statusOnly = aggregate(nhimgFlagsFixed.stream().map(t -> new StatusRow(t.row(), t.patternSet(), t.status())).toList(), false);
        List<Agg> flagOnly = aggregate(nhRule.rows().stream().map(r -> new StatusRow(r, SET_3_AND_4, RowStatus.T)).toList(), false);
        Map<List<String>, Agg> afterIdx = index(afterAgg), statusIdx = index(statusOnly), flagIdx = index(flagOnly);
        List<String> ba = new ArrayList<>();
        ba.add(csv("model", "arm", "family", "unit", "beforeTests", "beforeDecisionChanged", "beforeDecisionChangedRate",
                "beforeLowChangedRate", "beforeHighChangedRate", "afterTestsT", "afterDecisionChanged", "afterDecisionChangedRate",
                "afterLowChangedRate", "afterHighChangedRate", "nhimgStatusOnlyTestsT", "nhimgStatusOnlyDecisionChangedRate",
                "nhimgFlagRuleOnlyTests", "nhimgFlagRuleOnlyDecisionChangedRate", "rateDifferenceAfterMinusBefore"));
        for (Agg b : beforeAgg) {
            Agg a = afterIdx.get(b.key());
            boolean isNh = b.model.equals("nhimg-based");
            Agg so = isNh ? statusIdx.get(b.key()) : null, fo = isNh ? flagIdx.get(b.key()) : null;
            ba.add(csv(b.model, b.arm, b.family, b.unit, b.t, b.changed, fmt(b.rate(b.changed)), fmt(b.rate(b.lowChanged)),
                    fmt(b.rate(b.highChanged)), a.t, a.changed, fmt(a.rate(a.changed)), fmt(a.rate(a.lowChanged)), fmt(a.rate(a.highChanged)),
                    so == null ? "" : so.t, so == null ? "" : fmt(so.rate(so.changed)), fo == null ? "" : fo.t,
                    fo == null ? "" : fmt(fo.rate(fo.changed)), fmt(a.rate(a.changed) - b.rate(b.changed))));
        }
        files.put("perturbation_before_after_relabelling.csv", ba);

        // ---- fleet statistics (queue level; NO scenarios are unchanged by construction and stay in the queue)
        Map<String, Integer> fleetT = new HashMap<>();
        for (Tagged t : after) {
            Row r = t.row();
            if (!r.family().startsWith("F2-fleet")) continue;
            if (t.status() == RowStatus.T) fleetT.merge(r.model() + "|" + r.arm() + "|" + r.family() + "|" + r.unit(), 1, Integer::sum);
        }
        List<String> fleetCsv = new ArrayList<>();
        fleetCsv.add(csv("model", "arm", "family", "unit", "scenarios", "scenariosT", "decisionsChanged", "kendallTauB", "top10Overlap"));
        for (PerturbationProtocol.FleetStat f : fleet)
            fleetCsv.add(csv(f.model(), f.arm(), f.family(), f.unit(), f.scenarios(),
                    fleetT.getOrDefault(f.model() + "|" + f.arm() + "|" + f.family() + "|" + f.unit(), 0), f.decisionsChanged(),
                    fmt(f.tauB()), f.top10Overlap()));
        files.put("perturbation_fleet.csv", fleetCsv);

        // ---- B3 DG identity check (F4a vs F4b +25, or vs the baseline where +25 is out of range)
        Map<String, Row> plus25 = new HashMap<>();
        for (Tagged t : after) {
            Row r = t.row();
            if (r.model().equals("B3-worst-case") && r.family().equals("F4b") && r.direction().equals("+25"))
                plus25.put(r.arm() + "|" + r.scenarioId() + "|" + r.cell(), r);
        }
        List<String> dgCsv = new ArrayList<>();
        dgCsv.add(csv("arm", "scenarioId", "cell", "twin", "f4aLevel", "twinLevel", "identical"));
        int dgRows = 0, dgDiffer = 0;
        for (Tagged t : after) {
            Row r = t.row();
            if (!r.model().equals("B3-worst-case") || !r.family().equals("F4a")) continue;
            dgRows++;
            Row twin = plus25.get(r.arm() + "|" + r.scenarioId() + "|" + r.cell());
            int twinLevel = twin != null ? twin.perturbed().high() : r.base().high();
            boolean same = twinLevel == r.perturbed().high() && (twin == null || twin.perturbed().equals(r.perturbed()));
            if (!same) dgDiffer++;
            dgCsv.add(csv(r.arm(), r.scenarioId(), r.cell(), twin != null ? "F4b +25" : "baseline (v + 25 > 100)", r.perturbed().high(),
                    twinLevel, same));
        }
        files.put("b3_f4a_degenerate_check.csv", dgCsv);

        // ---- swap statuses (step 7: no new run)
        List<String> swap = new ArrayList<>();
        swap.add(csv("model", "swapStatus", "reason"));
        swap.add(csv("v3", "T (run 1, run 3)", "results/2026-11-13-unknown-rule-swap/ and results/2026-11-13-unknown-rule-swap-ns3-pairing/"));
        swap.add(csv("nhimg-based", "T (run 2 = N-S2; run 3 = N-S3)", "same folders"));
        swap.add(csv("weighted-average", "not applied (ruling A3)", "the weighted-average model already uses v3's rule; unchanged in both swap runs; not 'robust'"));
        swap.add(csv("v2", "NA", "no likelihood level; an analogue would be a new v2 rule (not proposed)"));
        swap.add(csv("B1-privilege-only", "NA", "no likelihood"));
        swap.add(csv("B3-worst-case", "NO", "the v3 swap raises only the low vector; R11 reads the unraised level (ruling A2); B3 reads the high vector only"));
        files.put("swap_status.csv", swap);

        // ================================================================ step 4: generalised MSE
        List<MseModel> mseModels = new ArrayList<>();
        @SuppressWarnings("unchecked") Units<Object> sigUnits = (Units<Object>) (Units<?>) MseAnalysis.SIGNALS;
        @SuppressWarnings("unchecked") Units<Object> nhUnits = (Units<Object>) (Units<?>) MseAnalysis.NHIMG;
        for (V3Arm arm : new V3Arm[]{V3Arm.ARM2, V3Arm.ARM1}) {
            for (SignalModel sm : signalModels) {
                if (sm.label().equals("v2-X2-sensitivity") || sm.label().equals("v2-Dc-native-policy")) continue;
                @SuppressWarnings("unchecked") Function<Object, ModelOutcome> f = o -> sm.f().apply((Map<V3Signal, SignalCell>) o);
                mseModels.add(new MseModel(sm.label(), arm.key(), vectors.get(arm), f, sigUnits, false));
            }
        }
        Function<Card, ModelOutcome> nhF = CoverageRules.nhimgWithFlagRule(nh, cards), nhS2F = CoverageRules.nhimgWithFlagRule(nhS2, cards);
        mseModels.add(new MseModel("nhimg-based", "cards (first-pass)", (SortedMap<String, ?>) cards, o -> nhF.apply((Card) o), nhUnits, true));
        mseModels.add(new MseModel("nhimg-based N-S2 companion (unknown low 0)", "cards (first-pass)", (SortedMap<String, ?>) cards,
                o -> nhS2F.apply((Card) o), nhUnits, true));

        List<String> mseCards = new ArrayList<>(), mseSets = new ArrayList<>(), mseRates = new ArrayList<>(), mseCounts = new ArrayList<>(),
                mseOrder = new ArrayList<>();
        mseCards.add(csv("model", "arm", "target", "rule", "scenarioId", "baselineLow", "baselineHigh", "status", "selectableUnits",
                "minimumSize", "setsAtMinimum", "essentialUnits", "appearingUnits", "essentialGroups", "appearingGroups", "note"));
        mseSets.add(csv("model", "arm", "target", "rule", "scenarioId", "alternative", "size", "units"));
        mseRates.add(csv("model", "arm", "target", "rule", "level", "unit", "linkage", "N", "essential", "essentialRate",
                "essentialCiLow", "essentialCiHigh", "appearing", "appearingRate", "appearingCiLow", "appearingCiHigh",
                "zeroEvidenceCards", "zeroEvidenceIds", "note"));
        mseCounts.add(csv("model", "arm", "target", "rule", "cards", "eligible", "ineligibleGap", "trivial", "trivialIds", "notAchievable",
                "notAchievableIds", "solved", "minSizeMin", "minSizeMedian", "minSizeMax", "selectableUnitsMean", "note"));
        mseOrder.add(csv("model", "arm", "target", "rule", "level", "orderingByEssentialRate (rate, N)"));
        Map<String, List<CardResult>> mseByKey = new LinkedHashMap<>();
        for (MseModel mm : mseModels) {
            for (Target target : Target.values()) {
                List<CardResult> evidenceOnlyNh = null;
                for (Rule rule : Rule.values()) {
                    String note = mm.nhimg() ? "NHIMG: evidence only and assumption inclusive are identical by construction (no assumed-normal code); run once" : "";
                    List<CardResult> res;
                    if (mm.nhimg() && rule == Rule.ASSUMPTION_INCLUSIVE) res = evidenceOnlyNh;
                    else {
                        @SuppressWarnings("unchecked") SortedMap<String, Object> in = (SortedMap<String, Object>) mm.inputs();
                        res = MseAnalysis.run(in, mm.f(), mm.units(), target, rule);
                    }
                    if (mm.nhimg() && rule == Rule.EVIDENCE_ONLY) evidenceOnlyNh = res;
                    mseByKey.put(mm.label() + "|" + mm.arm() + "|" + target.key() + "|" + rule.key(), res);
                    Function<String, String> group = mm.units()::group;
                    for (CardResult r : res) {
                        mseCards.add(csv(mm.label(), mm.arm(), target.key(), rule.key(), r.id(), r.baseline().low(), r.baseline().high(),
                                r.status(), String.join(" ", r.selectable()), r.minimumSize(), r.sets().size(), String.join(" ", r.essential()),
                                String.join(" ", r.appearing()), String.join(" ", r.essentialGroups(group)),
                                String.join(" ", r.appearingGroups(group)), note));
                        for (int i = 0; i < r.sets().size(); i++)
                            mseSets.add(csv(mm.label(), mm.arm(), target.key(), rule.key(), r.id(), i + 1, r.sets().get(i).size(),
                                    String.join(" ", r.sets().get(i))));
                    }
                    mseCounts.add(countsRow(mm.label(), mm.arm(), target, rule, res, note));
                    List<String> unitKeys = mm.units().units();
                    List<String> groupKeys = mm.nhimg() ? List.of("exposure", "age", "ownership", "usage", "impact") : PerturbationProtocol.DIMENSIONS;
                    String unitLevel = mm.nhimg() ? "nhimg-unit" : "signal", groupLevel = mm.nhimg() ? "nhimg-group" : "dimension";
                    List<Rate> unitRates = MseAnalysis.rates(res, unitKeys, null);
                    List<Rate> groupRates = MseAnalysis.rates(res, groupKeys, group);
                    for (Rate rt : unitRates) mseRates.add(rateRow(mm, target, rule, unitLevel, rt, linkage(mm, rt, cards, res), note));
                    for (Rate rt : groupRates) mseRates.add(rateRow(mm, target, rule, groupLevel, rt, mm.nhimg() ? groupLinkage(rt.unit()) : rt.unit(), note));
                    mseOrder.add(csv(mm.label(), mm.arm(), target.key(), rule.key(), groupLevel, ordering(groupRates)));
                    mseOrder.add(csv(mm.label(), mm.arm(), target.key(), rule.key(), unitLevel, ordering(unitRates)));
                }
            }
        }
        files.put("mse_cards.csv", mseCards);
        files.put("mse_sets.csv", mseSets);
        files.put("mse_rates.csv", mseRates);
        files.put("mse_counts.csv", mseCounts);
        files.put("mse_ordering.csv", mseOrder);

        // ---- MSE regression: v3 Arm 1 through the new engine vs V3MseAnalysis
        V3MseAnalysis.Result old = new V3MseAnalysis(v3).run(scenarios);
        int compared = 0, mismatches = 0;
        for (V3MseAnalysis.ScenarioResult o : old.results()) {
            Target t = o.definition().exact() ? Target.EXACT_CATEGORY : Target.PRIORITY_FLOOR;
            Rule rl = o.definition().assumptionInclusive() ? Rule.ASSUMPTION_INCLUSIVE : Rule.EVIDENCE_ONLY;
            CardResult n = mseByKey.get("v3|arm1|" + t.key() + "|" + rl.key()).stream().filter(c -> c.id().equals(o.scenarioId())).findFirst().orElseThrow();
            compared++;
            if (!sameAsV3(o, n)) mismatches++;
        }
        long newEligible = mseByKey.get("v3|arm1|priority-floor|evidence-only").stream().filter(CardResult::eligible).count();

        // ================================================================ stdout and files
        log.add("");
        log.add("STEP 1 - baseline decision counts (LOW/MONITOR_REMEDIATE/INVESTIGATE/HIGH/CRITICAL):");
        v2Headline.forEach((k, v) -> log.add("  " + k + ": " + v));
        log.add("  (all models: decision_distribution_all_models.csv)");
        log.add("");
        log.add("STEPS 2-3, 5-6 - perturbation rows: " + after.size() + " (all models, after view); fleet runs: " + fleet.size()
                + ". Rates use T rows only. NO = not read by the model; DG = duplicate test (B3 F4a); NA = not defined (B3 gap outcomes).");
        Map<String, int[]> statusCounts = new TreeMap<>();
        for (Tagged t : after) statusCounts.computeIfAbsent(t.row().model() + " " + t.row().arm(), k -> new int[4])[t.status().ordinal()]++;
        statusCounts.forEach((k, c) -> log.add(String.format(Locale.ROOT, "  %-40s T %5d  NO %5d  DG %5d", k, c[0], c[1], c[3])));
        log.add("  B3 F4a degenerate check: " + dgRows + " rows; " + dgDiffer + " differ from their F4b +25 twin (or baseline).");
        if (guideShiftRule == PerturbationProtocol.GuideShiftRule.Q67) log.add("  " + ThreeModelRunner.guideShiftLine(nhRule.skipped()));
        log.add("");
        log.add("Headline decision-change rates (T rows; Arm 2 primary for signal models), with before-relabelling rates where defined:");
        for (Agg a : afterAgg) {
            if (!a.unit.equals("ALL") || !(a.family.equals("F1") || a.family.equals("F1-N") || a.family.equals("F2") || a.family.equals("F2-N")
                    || a.family.equals("F2-fleet") || a.family.equals("F2-fleet-N"))) continue;
            Agg b = index(beforeAgg).get(a.key());
            log.add(String.format(Locale.ROOT, "  %-28s %-8s %-11s T %4d  decisionChanged %4d (%s)%s", a.model, a.arm, a.family, a.t, a.changed,
                    fmt(a.rate(a.changed)), b == null ? "" : "   before: " + b.t + " rows, " + b.changed + " (" + fmt(b.rate(b.changed)) + ")"));
        }
        log.add("");
        log.add("STEP 4 - MSE regression: v3 Arm 1 via the generalised engine vs V3MseAnalysis: " + compared + " card x definition results, "
                + mismatches + " mismatches; eligible " + newEligible + " (V3MseAnalysis " + old.eligibleScenarios().size() + ").");
        log.add("MSE counts per model (eligible / trivial / not achievable / solved): mse_counts.csv; rates: mse_rates.csv; orderings: mse_ordering.csv.");
        for (String line : mseCounts.subList(1, mseCounts.size())) log.add("  " + line);
        files.put("run_summary.txt", log);

        try {
            Files.createDirectories(out);
            for (Map.Entry<String, List<String>> e : files.entrySet()) Files.write(out.resolve(e.getKey()), e.getValue());
        } catch (IOException e) {
            throw new IllegalStateException("could not write outputs to " + out, e);
        }
        if (mismatches != 0 || newEligible != old.eligibleScenarios().size())
            throw new IllegalStateException("MSE regression failed: " + mismatches + " mismatches");
        return log;
    }

    // ------------------------------------------------------------------ aggregation with status

    record StatusRow(Row row, String patternSet, RowStatus status) { }

    static final class Agg {
        final String model, patternSet, arm, family, unit;
        int total, t, no, dg, changed, up, down, gapOpened, gapClosed, lowChanged, highChanged, sumWidth, sumRank, top10;
        boolean b3;
        Agg(String model, String patternSet, String arm, String family, String unit) {
            this.model = model; this.patternSet = patternSet; this.arm = arm; this.family = family; this.unit = unit;
            this.b3 = model.equals("B3-worst-case");
        }
        List<String> key() { return List.of(model, arm, family, unit); }
        double rate(int count) { return t == 0 ? Double.NaN : (double) count / t; }
        void add(Row r, RowStatus s) {
            total++;
            switch (s) {
                case NO -> { no++; return; }
                case DG -> { dg++; return; }
                case NA -> throw new IllegalStateException("NA is not a row status");
                case T -> { }
            }
            t++;
            if (r.decisionChanged()) changed++;
            if (r.decisionDirection() > 0) up++;
            if (r.decisionDirection() < 0) down++;
            if (r.gapOpened()) gapOpened++;
            if (r.gapClosed()) gapClosed++;
            if (r.lowChanged()) lowChanged++;
            if (r.highChanged()) highChanged++;
            sumWidth += r.widthChange();
            sumRank += r.rankDisplacement();
            if (r.top10Changed()) top10++;
        }
        String csvRow() {
            String noT = "no-T-rows";
            return csv(model, patternSet, arm, family, unit, total, t, no, dg, changed, t == 0 ? noT : fmt(rate(changed)), up, down,
                    b3 ? "NA" : gapOpened, b3 ? "NA" : gapClosed, lowChanged, t == 0 ? noT : fmt(rate(lowChanged)), highChanged,
                    t == 0 ? noT : fmt(rate(highChanged)), b3 ? "NA" : t == 0 ? noT : fmt((double) sumWidth / t),
                    t == 0 ? noT : fmt((double) sumRank / t), top10);
        }
    }

    /** Per (model, arm, family, unit or cell) plus "ALL" per (model, arm, family); order of first appearance. */
    static List<Agg> aggregate(List<StatusRow> rows, boolean byCell) {
        LinkedHashMap<List<String>, Agg> acc = new LinkedHashMap<>();
        for (StatusRow sr : rows) {
            Row r = sr.row();
            for (String unit : new String[]{byCell ? r.cell() : r.unit(), "ALL"})
                acc.computeIfAbsent(List.of(r.model(), r.arm(), r.family(), unit), k -> new Agg(r.model(), sr.patternSet(), r.arm(), r.family(), unit))
                        .add(r, sr.status());
        }
        return new ArrayList<>(acc.values());
    }

    private static Map<List<String>, Agg> index(List<Agg> aggs) {
        Map<List<String>, Agg> m = new HashMap<>();
        for (Agg a : aggs) m.put(a.key(), a);
        return m;
    }

    private static boolean isSingleCell(String family) {
        return switch (family) { case "F1", "F3a", "F4a", "F4b", "F1-N", "F3-N-a", "F4-N-a", "F4-N-b" -> true; default -> false; };
    }

    // ------------------------------------------------------------------ MSE helpers

    public static boolean sameAsV3(V3MseAnalysis.ScenarioResult o, CardResult n) {
        if (o.minimumSize() != n.minimumSize() || o.achievable() != !n.sets().isEmpty()) return false;
        List<List<String>> oldSets = new ArrayList<>();
        for (V3MseAnalysis.MinimumSet m : o.sets()) oldSets.add(m.retained().stream().map(V3Signal::id).toList());
        if (!oldSets.equals(n.sets())) return false;
        Set<String> ess = new LinkedHashSet<>(), app = new LinkedHashSet<>();
        for (V3Signal s : o.essential()) ess.add(s.id());
        for (V3Signal s : o.appearing()) app.add(s.id());
        return new TreeSet<>(ess).equals(new TreeSet<>(n.essential())) && new TreeSet<>(app).equals(new TreeSet<>(n.appearing()))
                && o.selectable().stream().map(V3Signal::id).toList().equals(n.selectable());
    }

    private static String countsRow(String model, String arm, Target t, Rule r, List<CardResult> res, String note) {
        List<String> trivial = new ArrayList<>(), na = new ArrayList<>();
        List<Integer> sizes = new ArrayList<>();
        int eligible = 0, gap = 0, solved = 0;
        double sel = 0;
        for (CardResult c : res) {
            switch (c.status()) {
                case INELIGIBLE_GAP -> gap++;
                case TRIVIAL -> { trivial.add(c.id()); eligible++; }
                case NOT_ACHIEVABLE -> { na.add(c.id()); eligible++; }
                case SOLVED -> { solved++; eligible++; sizes.add(c.minimumSize()); sel += c.selectable().size(); }
            }
        }
        Collections.sort(sizes);
        String median = sizes.isEmpty() ? "" : fmt(sizes.size() % 2 == 1 ? sizes.get(sizes.size() / 2)
                : (sizes.get(sizes.size() / 2 - 1) + sizes.get(sizes.size() / 2)) / 2.0);
        return csv(model, arm, t.key(), r.key(), res.size(), eligible, gap, trivial.size(), String.join(" ", trivial), na.size(),
                String.join(" ", na), solved, sizes.isEmpty() ? "" : sizes.getFirst(), median, sizes.isEmpty() ? "" : sizes.getLast(),
                solved == 0 ? "" : fmt(sel / solved), note);
    }

    private static String rateRow(MseModel mm, Target t, Rule r, String level, Rate rt, String linkage, String note) {
        String model = mm.label(), arm = mm.arm();
        double[] e = rt.essentialCi(), a = rt.appearingCi();
        return csv(model, arm, t.key(), r.key(), level, rt.unit(), linkage, rt.n(), rt.essential(), rt.n() == 0 ? "" : fmt(rt.essentialRate()),
                e == null ? "" : fmt(e[0]), e == null ? "" : fmt(e[1]), rt.appearing(), rt.n() == 0 ? "" : fmt(rt.appearingRate()),
                a == null ? "" : fmt(a[0]), a == null ? "" : fmt(a[1]), rt.zeroEvidenceIds().size(), String.join(" ", rt.zeroEvidenceIds()),
                (rt.n() < MseAnalysis.BOOTSTRAP_MIN_N ? "N < 8: counts only, no interval" : "") + (note.isEmpty() ? "" : (rt.n() < 8 ? "; " : "") + note));
    }

    /** NHIMG unit linkage to v3 dimensions (plan 11.2a deciding-part linkage), counted over the N_u cards. */
    private static String linkage(MseModel mm, Rate rt, Map<String, Card> cards, List<CardResult> res) {
        boolean nhimg = mm.nhimg();
        if (!nhimg) return rt.unit().substring(0, 2);
        switch (rt.unit()) {
            case "privilege": return "D4";
            case "C": case "S": return "D6";
            default: break;
        }
        Factor f = MseAnalysis.factor(rt.unit());
        TreeMap<String, Integer> n = new TreeMap<>();
        for (CardResult r : res) {
            if (r.status() != CardStatus.SOLVED || !r.selectable().contains(rt.unit())) continue;
            for (String d : cards.get(r.id()).factor(f).linkedDimensions()) n.merge(d, 1, Integer::sum);
        }
        StringJoiner j = new StringJoiner(" ");
        n.forEach((d, k) -> j.add(d + "(" + k + ")"));
        return j.toString();
    }

    private static String groupLinkage(String group) {
        return group.equals("impact") ? "D4 (privilege block), D6 (C, S)" : "see nhimg-unit row";
    }

    private static String ordering(List<Rate> rates) {
        List<Rate> sorted = new ArrayList<>(rates.stream().filter(r -> r.n() > 0).toList());
        sorted.sort((a, b) -> {
            int c = Double.compare(b.essentialRate(), a.essentialRate());
            return c != 0 ? c : a.unit().compareTo(b.unit());
        });
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sorted.size(); i++) {
            Rate r = sorted.get(i);
            if (i > 0) sb.append(Double.compare(sorted.get(i - 1).essentialRate(), r.essentialRate()) == 0 ? " = " : " > ");
            sb.append(r.unit()).append(" ").append(fmt(r.essentialRate())).append(" (").append(r.n()).append(")");
        }
        List<String> none = rates.stream().filter(r -> r.n() == 0).map(Rate::unit).toList();
        if (!none.isEmpty()) sb.append("; not selectable on any solved card: ").append(String.join(" ", none));
        return sb.toString();
    }

    // ------------------------------------------------------------------ small helpers

    private static String distribution(String model, String cfg, String set, String arm, List<V3Decision> ds, int gaps) {
        int[] n = new int[5];
        for (V3Decision d : ds) n[d.ordinal()]++;
        return csv(model, cfg, set, arm, n[0], n[1], n[2], n[3], n[4], gaps, ds.size());
    }

    private static String counts(List<V3Decision> ds) {
        int[] n = new int[5];
        for (V3Decision d : ds) n[d.ordinal()]++;
        return n[0] + "/" + n[1] + "/" + n[2] + "/" + n[3] + "/" + n[4];
    }

    private static <I> void addQueue(List<String> out, String model, String arm, Map<String, I> inputs, Function<I, ModelOutcome> f) {
        Map<String, ModelOutcome> o = new TreeMap<>();
        inputs.forEach((id, in) -> o.put(id, f.apply(in)));
        Map<String, Integer> pos = PriorityQueueStats.positions(o);
        List<String> ids = new ArrayList<>(o.keySet());
        ids.sort(Comparator.comparing(pos::get));
        for (String id : ids) {
            StringJoiner k = new StringJoiner(" ");
            for (double d : o.get(id).rankKey()) k.add(fmt(d));
            out.add(csv(model, arm, id, pos.get(id), k.toString()));
        }
    }
}
