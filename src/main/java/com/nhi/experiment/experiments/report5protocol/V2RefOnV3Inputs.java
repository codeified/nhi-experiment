package com.nhi.experiment.experiments.report5protocol;

import com.nhi.experiment.azure.LabReport5Runner;
import com.nhi.experiment.data.V3Arm;
import com.nhi.experiment.data.V3DatasetLoader;
import com.nhi.experiment.data.V3Scenario;
import com.nhi.experiment.experiments.perturbation.CoverageRules;
import com.nhi.experiment.experiments.perturbation.PerturbationProtocol;
import com.nhi.experiment.experiments.perturbation.PerturbationProtocol.Row;
import com.nhi.experiment.experiments.report5protocol.Report5AllModels.TableRow;
import com.nhi.experiment.models.common.ModelOutcome;
import com.nhi.experiment.models.common.RangeDecision;
import com.nhi.experiment.models.common.SignalCell;
import com.nhi.experiment.models.common.V3Decision;
import com.nhi.experiment.models.common.V3Signal;
import com.nhi.experiment.models.report5.DecisionMatrix;
import com.nhi.experiment.models.report5.RevisedRiskCalculator;
import com.nhi.experiment.models.report5.RevisedRiskResult;
import com.nhi.experiment.models.report5.SignalDefinition;
import com.nhi.experiment.models.report5.SignalObservation;
import com.nhi.experiment.models.report5.pipeline.Nhi5DatasetLoader;
import com.nhi.experiment.models.report5.pipeline.Nhi5Scenario;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * v2 (reference) = the Report 5 model ({@code models.report5}, 18 signals) run on the coding-rule-v2 S01-S30 v3 inputs.
 * EXPLORATORY, post hoc (researcher instruction recorded in DECISIONS.md 2026-11-28, "v2 (reference) on the v3 inputs").
 * No model rule, parameter or default changes: the v3 cards are translated by the reverse mapping already used for the lab
 * ({@link LabReport5Runner#map}; accepted rules F17 and F18) and scored by the unchanged {@link RevisedRiskCalculator}.
 *
 * <p>Two decision policies on the same risk range (possible category min..max):
 * NATIVE = Report 5's own action (complete card: matrix category; any uncertain signal: INVESTIGATE - EVIDENCE_GAP, read as
 * INVESTIGATE, with the evidence-gap flag); SHARED = SPEC_v3 section 5 ({@link RangeDecision}).
 *
 * <p>Protocol rows: the same single-cell missing / degraded / incorrect operations on the v3 cells as for the other models
 * ({@link PerturbationProtocol#signalModel}), the perturbed v3 card then translated. v3 D4.3 reaches no Report 5 signal, so
 * rows on D4.3 are status NO (no read cell changed), exactly as for the privilege-only model's unread cells.
 */
public final class V2RefOnV3Inputs {

    public enum Policy { NATIVE, SHARED }

    /** Every v3 signal except D4.3 (dropped by the reverse mapping). */
    public static final Set<V3Signal> READS = Collections.unmodifiableSet(EnumSet.complementOf(EnumSet.of(V3Signal.D4_3)));

    public V2RefOnV3Inputs() { }

    public static RevisedRiskResult calc(Map<V3Signal, SignalCell> v3) {
        LabReport5Runner.Mapped m = LabReport5Runner.map(v3);
        return new RevisedRiskCalculator().calculate(m.observations(), m.ranges());
    }

    public static ModelOutcome outcome(Map<V3Signal, SignalCell> v3, Policy policy) {
        return outcome(calc(v3), policy);
    }

    public static ModelOutcome outcome(RevisedRiskResult r, Policy policy) {
        int lo = DecisionMatrix.severity(r.possibleCategoryMin()), hi = DecisionMatrix.severity(r.possibleCategoryMax());
        if (policy == Policy.SHARED)
            return new ModelOutcome(lo, hi, RangeDecision.decide(lo, hi), RangeDecision.gap(lo, hi), new double[]{hi, lo});
        V3Decision d = r.complete() ? V3Decision.valueOf(r.matrixCategory()) : V3Decision.INVESTIGATE;
        return new ModelOutcome(lo, hi, d, !r.complete(), new double[]{hi, lo});
    }

    // ------------------------------------------------------------------ protocol aggregation

    public record Rates(String policy, String arm, String cardSet, String measure, String k, String n, String rate,
                        String ciLow, String ciHigh, String up, String down, String note) { }

    public record Output(List<String> baselineCsv, List<String> cellsCsv, List<String> rowsCsv, List<Rates> rates,
                         List<String> inputDiffCsv, List<String> inputDiffSummary) { }

    private static final String[] LEVEL = {"Very low", "Low", "Moderate", "High", "Very high"};

    public Output run(List<V3Scenario> scenarios) {
        List<String> base = new ArrayList<>(), cells = new ArrayList<>(), rowsCsv = new ArrayList<>(), diff = new ArrayList<>();
        base.add("arm,card,report5_label,lowest_level,upper_level,lowest_name,upper_name,matrix_category,final_action_native,native_decision,"
                + "shared_decision,native_matches_label,shared_matches_label,complete,missing_report5_cells,uncertain_signals,card_set_v3_inputs");
        cells.add("arm,card,report5_signal,source_v3_signal,v3_provenance,v3_low,v3_high,report5_status,report5_score,interval_low,interval_high");
        rowsCsv.add("model,arm,condition,family,scenarioId,cardSetArm1,cardSetArm2,cell,direction,status,baseLow,baseHigh,baseDecision,"
                + "pertLow,pertHigh,pertDecision,categorySensitiveOrChanged,decisionDirection");
        diff.add("card,arm,identical_strict,identical_effective,cells_differing_strict,cells_differing_effective,differences");

        Map<V3Arm, SortedMap<String, Map<V3Signal, SignalCell>>> vectors = new EnumMap<>(V3Arm.class);
        Map<V3Arm, Set<String>> complete = new EnumMap<>(V3Arm.class);
        for (V3Arm arm : V3Arm.values()) {
            SortedMap<String, Map<V3Signal, SignalCell>> m = new TreeMap<>();
            Set<String> c = new TreeSet<>();
            for (V3Scenario s : scenarios) {
                m.put(s.scenarioId(), s.vector(arm));
                if (Report5AllModels.isComplete(s.vector(arm))) c.add(s.scenarioId());
            }
            vectors.put(arm, m);
            complete.put(arm, c);
        }
        Set<String> comp1 = complete.get(V3Arm.ARM1), comp2 = complete.get(V3Arm.ARM2);

        // baselines and translated cells
        for (V3Scenario s : scenarios)
            for (V3Arm arm : V3Arm.values()) {
                Map<V3Signal, SignalCell> v = s.vector(arm);
                LabReport5Runner.Mapped mp = LabReport5Runner.map(v);
                RevisedRiskResult r = new RevisedRiskCalculator().calculate(mp.observations(), mp.ranges());
                ModelOutcome nat = outcome(r, Policy.NATIVE), sh = outcome(r, Policy.SHARED);
                int missing = (int) mp.observations().stream().filter(o -> o.status() == com.nhi.experiment.models.report5.SignalStatus.MISSING).count();
                String unc = String.join(" ", r.uncertainSignals().stream().map(SignalDefinition::id).sorted().toList());
                base.add(String.join(",", arm.key(), s.scenarioId(), s.expectedActionReport5(), String.valueOf(sh.low()), String.valueOf(sh.high()),
                        LEVEL[sh.low()], LEVEL[sh.high()], r.complete() ? r.matrixCategory() : "UNRESOLVED", "\"" + r.finalAction() + "\"",
                        nat.decision().name(), sh.decision().name(), String.valueOf(nat.decision().name().equals(s.expectedActionReport5())),
                        String.valueOf(sh.decision().name().equals(s.expectedActionReport5())), String.valueOf(r.complete()),
                        String.valueOf(missing), unc, (arm == V3Arm.ARM1 ? comp1 : comp2).contains(s.scenarioId()) ? "complete" : "gap"));
                for (SignalObservation o : mp.observations()) {
                    V3Signal src = LabReport5Runner.sourceOf(o.signal());
                    SignalCell c = v.get(src);
                    var rg = mp.ranges().get(o.signal());
                    cells.add(String.join(",", arm.key(), s.scenarioId(), o.signal().id(), src.id(), c.provenance().name(),
                            String.valueOf(c.low()), String.valueOf(c.high()), o.status().name(), o.score() == null ? "" : String.valueOf(o.score().intValue()),
                            rg == null ? "" : String.valueOf(rg.lower()), rg == null ? "" : String.valueOf(rg.upper())));
                }
            }

        // input difference against Report 5's own data (29 shared cards; S02 has an open D5.2 in the own data)
        List<String> sumLines = new ArrayList<>();
        Map<String, Nhi5Scenario> own = new TreeMap<>();
        for (Nhi5Scenario n : new Nhi5DatasetLoader().loadDefault()) own.put(n.scenarioId(), n);
        for (V3Arm arm : V3Arm.values()) {
            int shared = 0, strictSame = 0, effSame = 0, cellsStrict = 0, cellsEff = 0;
            List<String> sameStrict = new ArrayList<>();
            for (V3Scenario s : scenarios) {
                Nhi5Scenario n = own.get(s.scenarioId());
                if (s.scenarioId().equals("S02")) continue;   // own data has D5.2 missing: no Report 5 numeric result, not a shared card
                shared++;
                Map<SignalDefinition, SignalObservation> a = new EnumMap<>(SignalDefinition.class);
                n.observations().forEach(o -> a.put(o.signal(), o));
                LabReport5Runner.Mapped mp = LabReport5Runner.map(s.vector(arm));
                int ds = 0, de = 0;
                List<String> d = new ArrayList<>();
                for (SignalObservation o : mp.observations()) {
                    SignalObservation w = a.get(o.signal());
                    boolean strict = w.status() == o.status() && Objects.equals(w.score(), o.score()) && !mp.ranges().containsKey(o.signal());
                    boolean eff = Arrays.equals(effective(w, null), effective(o, mp.ranges().get(o.signal())));
                    if (!strict) { ds++; d.add(o.signal().id() + " own " + show(w) + " / v3 " + show(o) + (mp.ranges().containsKey(o.signal()) ? "[" + mp.ranges().get(o.signal()).lower() + "," + mp.ranges().get(o.signal()).upper() + "]" : "")); }
                    if (!eff) de++;
                }
                cellsStrict += ds; cellsEff += de;
                if (ds == 0) { strictSame++; sameStrict.add(s.scenarioId()); }
                if (de == 0) effSame++;
                diff.add(String.join(",", s.scenarioId(), arm.key(), String.valueOf(ds == 0), String.valueOf(de == 0), String.valueOf(ds), String.valueOf(de),
                        "\"" + String.join("; ", d) + "\""));
            }
            sumLines.add(arm.key() + ": shared cards " + shared + "; identical on all 18 signals (status and score) " + strictSame
                    + (sameStrict.isEmpty() ? "" : " (" + String.join(" ", sameStrict) + ")") + "; identical on effective value (not applicable, assumed normal and supported zero all contribute 0 to the MAX; "
                    + "missing = 0..100) " + effSame + "; differing cells over the 29 cards, strict " + cellsStrict + " of " + (shared * 18) + ", effective " + cellsEff);
        }

        // protocol rows, once per policy (same levels, different decisions)
        List<TableRow> rows = new ArrayList<>();
        for (Policy p : Policy.values()) {
            Function<Map<V3Signal, SignalCell>, ModelOutcome> f = v -> outcome(v, p);
            String label = "v2ref-" + p.name().toLowerCase(Locale.ROOT);
            for (V3Arm arm : V3Arm.values()) {
                SortedMap<String, Map<V3Signal, SignalCell>> m = vectors.get(arm);
                for (Row r : PerturbationProtocol.signalModel(label, arm.key(), m, f).rows()) {
                    String cond = switch (r.family()) { case "F1" -> "missing"; case "F4a" -> "degraded"; case "F4b" -> "incorrect"; default -> null; };
                    if (cond == null) continue;
                    String st = CoverageRules.signalRowStatus(READS, false, r, m.get(r.scenarioId())).name();
                    TableRow tr = new TableRow(label, arm.key(), cond, r.family(), r.scenarioId(), r.cell(), r.direction(), st, r.base(), r.perturbed());
                    rows.add(tr);
                    rowsCsv.add(String.join(",", label, arm.key(), cond, r.family(), r.scenarioId(), comp1.contains(r.scenarioId()) ? "complete" : "gap",
                            comp2.contains(r.scenarioId()) ? "complete" : "gap", "\"" + r.cell() + "\"", r.direction(), st,
                            String.valueOf(r.base().low()), String.valueOf(r.base().high()), r.base().decision().name(),
                            String.valueOf(r.perturbed().low()), String.valueOf(r.perturbed().high()), r.perturbed().decision().name(),
                            String.valueOf(tr.categorySensitive()), String.valueOf(tr.decisionDirection())));
                }
            }
        }

        List<Rates> rates = new ArrayList<>();
        for (Policy p : Policy.values()) {
            String label = "v2ref-" + p.name().toLowerCase(Locale.ROOT);
            for (V3Arm arm : V3Arm.values()) {
                Set<String> comp = complete.get(arm);
                for (String set : Report5AllModels.CARD_SETS) {
                    Set<String> ids = new TreeSet<>();
                    for (String id : vectors.get(arm).keySet()) {
                        boolean c = comp.contains(id);
                        if (set.equals("all") || (set.equals("complete") && c) || (set.equals("gap") && !c)) ids.add(id);
                    }
                    List<TableRow> mr = rows.stream().filter(r -> r.model().equals(label) && r.arm().equals(arm.key()) && ids.contains(r.scenarioId())).toList();
                    Agg a = new Agg(rates, p.name(), arm.key(), set);
                    for (String cond : List.of("missing", "degraded", "incorrect")) {
                        List<TableRow> all = mr.stream().filter(r -> r.condition().equals(cond)).toList();
                        List<TableRow> t = all.stream().filter(TableRow::tested).toList();
                        String c = cond.substring(0, 1).toUpperCase(Locale.ROOT) + cond.substring(1);
                        int no = (int) all.stream().filter(r -> r.status().equals("NO")).count();
                        a.simple(c + ": rows not tested (NO; the D4.3 rows)", no, all.size(), "");
                        if (!cond.equals("incorrect")) {
                            a.rate(c + ": category-sensitive, point rows (baseline a single level)", t.stream().filter(r -> r.base().low() == r.base().high()).toList(),
                                    TableRow::categorySensitive, "");
                            a.rate(c + ": category-sensitive, all rows (reading aid; rises with range cards)", t, TableRow::categorySensitive, "");
                        } else {
                            a.rate("Incorrect: category changed", t, TableRow::categorySensitive, "");
                            a.rate("  of which under-reporting: false reassurance", t.stream().filter(TableRow::under).toList(), r -> r.pert().low() < r.base().low(), "");
                            a.rate("  of which over-reporting: unnecessary escalation", t.stream().filter(r -> !r.under()).toList(), r -> r.pert().low() > r.base().low(), "");
                        }
                        a.decision(c + ": decision changed (up, down)", t);
                    }
                }
            }
        }
        return new Output(base, cells, rowsCsv, rates, diff, sumLines);
    }

    private static String show(SignalObservation o) {
        return switch (o.status()) {
            case ASSUMED_NORMAL -> "A0";
            case SCENARIO_SUPPORTED -> "S" + o.score().intValue();
            case MISSING -> "M";
            case NOT_APPLICABLE -> "NA";
            default -> o.status() + (o.score() == null ? "" : String.valueOf(o.score().intValue()));
        };
    }

    /** Effective [low, high] contribution of one Report 5 observation to its dimension max (NA and assumed normal contribute 0; MISSING 0..100). */
    private static int[] effective(SignalObservation o, com.nhi.experiment.models.report5.SignalScoreRange rg) {
        return switch (o.status()) {
            case NOT_APPLICABLE -> new int[]{0, 0};
            case MISSING -> new int[]{0, 100};
            case DEGRADED -> rg == null ? new int[]{0, 100} : new int[]{rg.lower(), rg.upper()};
            default -> new int[]{o.score().intValue(), o.score().intValue()};
        };
    }

    private static final class Agg {
        final List<Rates> out;
        final String policy, arm, set;
        Agg(List<Rates> out, String policy, String arm, String set) { this.out = out; this.policy = policy; this.arm = arm; this.set = set; }
        void simple(String measure, int k, int n, String note) {
            out.add(new Rates(policy, arm, set, measure, String.valueOf(k), String.valueOf(n), n == 0 ? "" : Report5AllModels.fmt((double) k / n), "", "", "", "", note));
        }
        void rate(String measure, List<TableRow> t, Predicate<TableRow> hit, String note) {
            int k = (int) t.stream().filter(hit).count();
            double[] ci = Report5AllModels.clusterBootstrap(t, hit);
            out.add(new Rates(policy, arm, set, measure, String.valueOf(k), String.valueOf(t.size()), t.isEmpty() ? "" : Report5AllModels.fmt((double) k / t.size()),
                    ci == null ? "" : Report5AllModels.fmt(ci[0]), ci == null ? "" : Report5AllModels.fmt(ci[1]), "", "", ci == null && !t.isEmpty() ? "fewer than 8 cards: counts only" : note));
        }
        void decision(String measure, List<TableRow> t) {
            int up = (int) t.stream().filter(r -> r.decisionDirection() > 0).count(), down = (int) t.stream().filter(r -> r.decisionDirection() < 0).count();
            double[] ci = Report5AllModels.clusterBootstrap(t, r -> r.decisionDirection() != 0);
            out.add(new Rates(policy, arm, set, measure, String.valueOf(up + down), String.valueOf(t.size()),
                    t.isEmpty() ? "" : Report5AllModels.fmt((double) (up + down) / t.size()), ci == null ? "" : Report5AllModels.fmt(ci[0]),
                    ci == null ? "" : Report5AllModels.fmt(ci[1]), String.valueOf(up), String.valueOf(down), ci == null && !t.isEmpty() ? "fewer than 8 cards: counts only" : ""));
        }
    }

    // ------------------------------------------------------------------ main

    /** Usage: java ... V2RefOnV3Inputs scenarios_v3_signals_v2.json outDir */
    public static void main(String[] args) throws IOException {
        if (args.length != 2) throw new IllegalArgumentException("usage: <scenarios.json> <outDir>");
        Output o = new V2RefOnV3Inputs().run(new V3DatasetLoader().load(Path.of(args[0])));
        Path out = Path.of(args[1]);
        Files.createDirectories(out);
        Files.write(out.resolve("v2ref_baseline_both_arms.csv"), o.baselineCsv(), StandardCharsets.UTF_8);
        Files.write(out.resolve("v2ref_translated_cells.csv"), o.cellsCsv(), StandardCharsets.UTF_8);
        Files.write(out.resolve("v2ref_report5_protocol_rows.csv"), o.rowsCsv(), StandardCharsets.UTF_8);
        Files.write(out.resolve("input_difference_vs_report5_own_data.csv"), o.inputDiffCsv(), StandardCharsets.UTF_8);
        Files.write(out.resolve("input_difference_summary.txt"), o.inputDiffSummary(), StandardCharsets.UTF_8);
        List<String> rl = new ArrayList<>();
        rl.add("policy,arm,card_set,measure,k,n,rate,ci_low,ci_high,up,down,note");
        for (Rates r : o.rates())
            rl.add(String.join(",", r.policy(), r.arm(), r.cardSet(), "\"" + r.measure() + "\"", r.k(), r.n(), r.rate(), r.ciLow(), r.ciHigh(), r.up(), r.down(), r.note()));
        Files.write(out.resolve("v2ref_report5_protocol_rates.csv"), rl, StandardCharsets.UTF_8);
        System.out.println("v2 (reference) on v3 inputs: exploratory, post hoc, verification of model behaviour; not validation.");
        o.inputDiffSummary().forEach(System.out::println);
    }
}
