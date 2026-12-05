package com.nhi.experiment.experiments.report5protocol;

import com.nhi.experiment.data.V3Arm;
import com.nhi.experiment.data.V3DatasetLoader;
import com.nhi.experiment.data.V3Scenario;
import com.nhi.experiment.experiments.mse.MseAnalysis;
import com.nhi.experiment.experiments.mse.MseAnalysis.CardResult;
import com.nhi.experiment.experiments.mse.MseAnalysis.CardStatus;
import com.nhi.experiment.experiments.mse.MseAnalysis.Rate;
import com.nhi.experiment.experiments.mse.MseAnalysis.Rule;
import com.nhi.experiment.experiments.mse.MseAnalysis.Target;
import com.nhi.experiment.experiments.perturbation.CoverageRules;
import com.nhi.experiment.experiments.perturbation.PerturbationProtocol;
import com.nhi.experiment.experiments.perturbation.PerturbationProtocol.Row;
import com.nhi.experiment.experiments.report5protocol.V2RefOnV3Inputs.Policy;
import com.nhi.experiment.models.common.ModelOutcome;
import com.nhi.experiment.models.common.SignalCell;
import com.nhi.experiment.models.common.V3Signal;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.function.Function;

/**
 * v2 (reference) on the v3 inputs, part 2: generalised minimum sufficient evidence (MSE) and assumed normal to missing
 * (common protocol F3a, F3b). EXPLORATORY, post hoc (researcher instruction, DECISIONS.md 2026-11-29). No model change:
 * the MSE search ({@link MseAnalysis}) and the protocol rows ({@link PerturbationProtocol}) are the existing code, applied
 * to {@link V2RefOnV3Inputs#outcome} (v3 cell vectors translated by the lab reverse mapping, accepted rules F17 and F18).
 *
 * <p>MSE: selectable units are the 17 v3 signals ({@link MseAnalysis#SIGNALS}) as for the other signal models. D4.3 is
 * selectable when evidenced on the card but v2 never reads it (dropped by the mapping), exactly as the privilege-only
 * and the other models' unread cells are handled: it can never be in a minimum set (a set with it is never the smallest
 * sufficient one) and is counted in the selectable-unit mean. MSE targets are levels, so they do not depend on the
 * decision policy; the search runs once per (arm, target, rule).
 *
 * <p>Assumed normal to missing: F3a (one A cell to M) and F3b (all A cells of a card at once), rows from the unchanged
 * protocol; status via {@link CoverageRules#signalRowStatus} with the 16 read signals (rows whose only changed cell is D4.3
 * are NO and not tested).
 */
public final class V2RefMseAndAssumedNormal {

    public record Output(Map<String, List<String>> files, Map<String, List<CardResult>> mse, List<String> summary) { }

    private V2RefMseAndAssumedNormal() { }

    public static Output run(List<V3Scenario> scenarios) {
        Map<String, List<String>> files = new LinkedHashMap<>();
        Map<String, List<CardResult>> mse = new LinkedHashMap<>();
        List<String> summary = new ArrayList<>();
        Map<V3Arm, SortedMap<String, Map<V3Signal, SignalCell>>> vectors = new EnumMap<>(V3Arm.class);
        for (V3Arm arm : V3Arm.values()) {
            SortedMap<String, Map<V3Signal, SignalCell>> m = new TreeMap<>();
            for (V3Scenario s : scenarios) m.put(s.scenarioId(), s.vector(arm));
            vectors.put(arm, m);
        }

        // ---------------------------------------------------------------- MSE
        List<String> cards = new ArrayList<>(), sets = new ArrayList<>(), counts = new ArrayList<>(), rates = new ArrayList<>();
        cards.add(csv("model", "arm", "target", "rule", "scenarioId", "baselineLow", "baselineHigh", "status", "selectableUnits",
                "minimumSize", "setsAtMinimum", "essentialUnits", "appearingUnits", "essentialGroups", "appearingGroups", "note"));
        sets.add(csv("model", "arm", "target", "rule", "scenarioId", "alternative", "size", "units"));
        counts.add(csv("model", "arm", "target", "rule", "cards", "eligible", "ineligibleGap", "trivial", "trivialIds", "notAchievable",
                "notAchievableIds", "solved", "minSizeMin", "minSizeMedian", "minSizeMax", "minSizeMean", "selectableUnitsMean", "note"));
        rates.add(csv("model", "arm", "target", "rule", "level", "unit", "N", "essential", "essentialRate", "essentialCiLow",
                "essentialCiHigh", "appearing", "appearingRate", "appearingCiLow", "appearingCiHigh", "zeroEvidenceCards", "zeroEvidenceIds", "note"));
        String model = "v2-reference-on-v3-inputs";
        Function<Map<V3Signal, SignalCell>, ModelOutcome> f = v -> V2RefOnV3Inputs.outcome(v, Policy.SHARED);
        for (V3Arm arm : new V3Arm[]{V3Arm.ARM2, V3Arm.ARM1}) {
            for (Target target : Target.values()) {
                for (Rule rule : Rule.values()) {
                    List<CardResult> res = MseAnalysis.run(vectors.get(arm), f, MseAnalysis.SIGNALS, target, rule);
                    mse.put(key(arm, target, rule), res);
                    for (CardResult r : res) {
                        cards.add(csv(model, arm.key(), target.key(), rule.key(), r.id(), r.baseline().low(), r.baseline().high(), r.status(),
                                String.join(" ", r.selectable()), r.minimumSize(), r.sets().size(), String.join(" ", r.essential()),
                                String.join(" ", r.appearing()), String.join(" ", r.essentialGroups(MseAnalysis.SIGNALS::group)),
                                String.join(" ", r.appearingGroups(MseAnalysis.SIGNALS::group)), ""));
                        for (int i = 0; i < r.sets().size(); i++)
                            sets.add(csv(model, arm.key(), target.key(), rule.key(), r.id(), i + 1, r.sets().get(i).size(), String.join(" ", r.sets().get(i))));
                    }
                    counts.add(countsRow(model, arm, target, rule, res));
                    for (Rate rt : MseAnalysis.rates(res, MseAnalysis.SIGNALS.units(), null)) rates.add(rateRow(model, arm, target, rule, "signal", rt));
                    for (Rate rt : MseAnalysis.rates(res, PerturbationProtocol.DIMENSIONS, MseAnalysis.SIGNALS::group))
                        rates.add(rateRow(model, arm, target, rule, "dimension", rt));
                }
            }
        }
        files.put("v2ref_mse_cards.csv", cards);
        files.put("v2ref_mse_sets.csv", sets);
        files.put("v2ref_mse_counts.csv", counts);
        files.put("v2ref_mse_rates.csv", rates);

        // ---------------------------------------------------------------- Arm 1 versus Arm 2 (side check)
        List<String> arm = new ArrayList<>();
        int baseSame = 0;
        for (String id : vectors.get(V3Arm.ARM1).keySet()) {
            ModelOutcome a = f.apply(vectors.get(V3Arm.ARM1).get(id)), b = f.apply(vectors.get(V3Arm.ARM2).get(id));
            if (a.low() == b.low() && a.high() == b.high() && a.decision() == b.decision()) baseSame++;
        }
        arm.add("baseline (low, high, shared decision) identical on " + baseSame + " of " + vectors.get(V3Arm.ARM1).size() + " cards");
        for (Target t : Target.values())
            for (Rule r : Rule.values()) {
                List<CardResult> a1 = mse.get(key(V3Arm.ARM1, t, r)), a2 = mse.get(key(V3Arm.ARM2, t, r));
                int same = 0;
                List<String> diff = new ArrayList<>();
                for (int i = 0; i < a1.size(); i++) {
                    CardResult x = a1.get(i), y = a2.get(i);
                    if (x.status() == y.status() && x.minimumSize() == y.minimumSize() && x.sets().equals(y.sets())) same++;
                    else diff.add(x.id() + " (Arm 1 " + x.status() + " " + x.minimumSize() + " " + x.sets() + "; Arm 2 " + y.status() + " " + y.minimumSize() + " " + y.sets() + ")");
                }
                arm.add("MSE " + t.key() + " / " + r.key() + ": status, size and all minimum sets identical on " + same + " of " + a1.size()
                        + " cards" + (diff.isEmpty() ? "" : "; differing: " + String.join("; ", diff)));
            }
        files.put("arm1_vs_arm2_check.txt", arm);

        // ---------------------------------------------------------------- A -> M
        List<String> rowsCsv = new ArrayList<>(), sumCsv = new ArrayList<>(), byCard = new ArrayList<>();
        rowsCsv.add("policy,arm,family,scenarioId,cell,status,baseLow,baseHigh,baseDecision,baseGap,pertLow,pertHigh,pertDecision,pertGap,"
                + "upperRaised,upperLowered,lowerChanged,gapOpened,decisionChanged,decisionDirection");
        sumCsv.add("policy,arm,family,rowsTotal,testsT,excludedNO,upperRaised,upperRaisedRate,upperLowered,lowerChanged,gapOpened,gapOpenedRate,"
                + "decisionChanged,decisionChangedRate,up,down,cardsWithChange,cardsWithChangeIds");
        byCard.add("policy,arm,family,scenarioId,tests,decisionChanged,up,down,gapOpened,upperRaised");
        for (Policy p : Policy.values()) {
            Function<Map<V3Signal, SignalCell>, ModelOutcome> fp = v -> V2RefOnV3Inputs.outcome(v, p);
            for (V3Arm a : V3Arm.values()) {
                SortedMap<String, Map<V3Signal, SignalCell>> m = vectors.get(a);
                List<Row> all = PerturbationProtocol.signalModel("v2ref-" + p.name().toLowerCase(Locale.ROOT), a.key(), m, fp).rows();
                for (String fam : List.of("F3a", "F3b")) {
                    int total = 0, t = 0, no = 0, raised = 0, lowered = 0, lowCh = 0, opened = 0, changed = 0, up = 0, down = 0;
                    SortedMap<String, int[]> per = new TreeMap<>();
                    for (Row r : all) {
                        if (!r.family().equals(fam)) continue;
                        total++;
                        String st = CoverageRules.signalRowStatus(V2RefOnV3Inputs.READS, false, r, m.get(r.scenarioId())).name();
                        boolean tested = st.equals("T");
                        boolean ur = r.perturbed().high() > r.base().high(), ul = r.perturbed().high() < r.base().high();
                        boolean lc = r.perturbed().low() != r.base().low();
                        rowsCsv.add(csv(p.name().toLowerCase(Locale.ROOT), a.key(), fam, r.scenarioId(), r.cell(), st, r.base().low(), r.base().high(),
                                r.base().decision(), r.base().evidenceGap(), r.perturbed().low(), r.perturbed().high(), r.perturbed().decision(),
                                r.perturbed().evidenceGap(), ur, ul, lc, r.gapOpened(), r.decisionChanged(), r.decisionDirection()));
                        if (!tested) { no++; continue; }
                        t++;
                        int[] c = per.computeIfAbsent(r.scenarioId(), k -> new int[6]);
                        c[0]++;
                        if (ur) { raised++; c[5]++; }
                        if (ul) lowered++;
                        if (lc) lowCh++;
                        if (r.gapOpened()) { opened++; c[4]++; }
                        if (r.decisionChanged()) { changed++; c[1]++; }
                        if (r.decisionDirection() > 0) { up++; c[2]++; }
                        if (r.decisionDirection() < 0) { down++; c[3]++; }
                    }
                    List<String> ch = new ArrayList<>();
                    for (Map.Entry<String, int[]> e : per.entrySet()) {
                        int[] c = e.getValue();
                        byCard.add(csv(p.name().toLowerCase(Locale.ROOT), a.key(), fam, e.getKey(), c[0], c[1], c[2], c[3], c[4], c[5]));
                        if (c[1] > 0) ch.add(e.getKey() + "(" + c[1] + ")");
                    }
                    sumCsv.add(csv(p.name().toLowerCase(Locale.ROOT), a.key(), fam, total, t, no, raised, rate(raised, t), lowered, lowCh, opened, rate(opened, t),
                            changed, rate(changed, t), up, down, ch.size(), String.join(" ", ch)));
                }
            }
        }
        files.put("v2ref_a2m_rows.csv", rowsCsv);
        files.put("v2ref_a2m_summary.csv", sumCsv);
        files.put("v2ref_a2m_by_card.csv", byCard);
        summary.add("v2 (reference) on v3 inputs, MSE and assumed normal to missing: exploratory, post hoc, verification of model behaviour; not validation.");
        summary.addAll(arm);
        for (String c : counts.subList(1, counts.size())) summary.add("MSE counts: " + c);
        for (String s : sumCsv.subList(1, sumCsv.size())) summary.add("A2M: " + s);
        return new Output(files, mse, summary);
    }

    static String key(V3Arm arm, Target t, Rule r) { return arm.key() + "|" + t.key() + "|" + r.key(); }

    private static String rate(int k, int n) { return n == 0 ? "" : Report5AllModels.fmt((double) k / n); }

    private static String countsRow(String model, V3Arm arm, Target t, Rule r, List<CardResult> res) {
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
        String median = sizes.isEmpty() ? "" : Report5AllModels.fmt(sizes.size() % 2 == 1 ? sizes.get(sizes.size() / 2)
                : (sizes.get(sizes.size() / 2 - 1) + sizes.get(sizes.size() / 2)) / 2.0);
        String mean = sizes.isEmpty() ? "" : Report5AllModels.fmt(sizes.stream().mapToInt(Integer::intValue).sum() / (double) sizes.size());
        return csv(model, arm.key(), t.key(), r.key(), res.size(), eligible, gap, trivial.size(), String.join(" ", trivial), na.size(),
                String.join(" ", na), solved, sizes.isEmpty() ? "" : sizes.getFirst(), median, sizes.isEmpty() ? "" : sizes.getLast(), mean,
                solved == 0 ? "" : Report5AllModels.fmt(sel / solved), "");
    }

    private static String rateRow(String model, V3Arm arm, Target t, Rule r, String level, Rate rt) {
        double[] e = rt.essentialCi(), a = rt.appearingCi();
        return csv(model, arm.key(), t.key(), r.key(), level, rt.unit(), rt.n(), rt.essential(), rt.n() == 0 ? "" : Report5AllModels.fmt(rt.essentialRate()),
                e == null ? "" : Report5AllModels.fmt(e[0]), e == null ? "" : Report5AllModels.fmt(e[1]), rt.appearing(),
                rt.n() == 0 ? "" : Report5AllModels.fmt(rt.appearingRate()), a == null ? "" : Report5AllModels.fmt(a[0]),
                a == null ? "" : Report5AllModels.fmt(a[1]), rt.zeroEvidenceIds().size(), String.join(" ", rt.zeroEvidenceIds()),
                rt.n() < MseAnalysis.BOOTSTRAP_MIN_N ? "N < 8: counts only, no interval" : "");
    }

    static String csv(Object... cells) {
        StringJoiner j = new StringJoiner(",");
        for (Object c : cells) {
            String s = String.valueOf(c);
            j.add(s.contains(",") || s.contains("\"") ? "\"" + s.replace("\"", "\"\"") + "\"" : s);
        }
        return j.toString();
    }

    /** Usage: java ... V2RefMseAndAssumedNormal scenarios_v3_signals_v2.json outDir */
    public static void main(String[] args) throws IOException {
        if (args.length != 2) throw new IllegalArgumentException("usage: <scenarios.json> <outDir>");
        Output o = run(new V3DatasetLoader().load(Path.of(args[0])));
        Path out = Path.of(args[1]);
        Files.createDirectories(out);
        for (Map.Entry<String, List<String>> e : o.files().entrySet()) Files.write(out.resolve(e.getKey()), e.getValue(), StandardCharsets.UTF_8);
        o.summary().forEach(System.out::println);
    }
}
