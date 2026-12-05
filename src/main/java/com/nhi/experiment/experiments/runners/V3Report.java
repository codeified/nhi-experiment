package com.nhi.experiment.experiments.runners;

import com.nhi.experiment.data.V3Arm;
import com.nhi.experiment.experiments.aggregation.V3InfluenceAnalysis;
import com.nhi.experiment.experiments.baseline.V3BaselineValidation;
import com.nhi.experiment.experiments.mse.V3MseAnalysis;
import com.nhi.experiment.experiments.perturbation.V3DimensionRemoval;
import com.nhi.experiment.experiments.report5protocol.V3PerturbationHarness;
import com.nhi.experiment.models.common.V3Decision;
import com.nhi.experiment.models.common.V3Signal;
import com.nhi.experiment.models.v3.V3Assessment;

import com.nhi.experiment.experiments.mse.V3MseAnalysis.Definition;
import com.nhi.experiment.experiments.report5protocol.V3PerturbationHarness.Condition;

import java.util.*;
import java.util.stream.Collectors;

/** Builds {@code v3_report.md}: a readable summary of all four steps of a v3 run. */
final class V3Report {

    private V3Report() { }

    static List<String> markdown(V3ExperimentRunner.Summary s) {
        List<String> md = new ArrayList<>();
        md.add("# NHI risk model v3: experiment report");
        md.add("");
        md.add("Configuration: `" + s.configuration() + "`. Scenarios: " + s.scenarios()
                + ". Steps 2–4 use the " + s.perturbation().eligible()
                + " Arm 1 scenarios whose baseline risk is a single level (no evidence gap).");
        md.add("");
        step1(md, s);
        step2(md, s);
        step3(md, s);
        step4(md, s);
        influence(md, s);
        method(md);
        return md;
    }

    // ---- Step 1 ----

    private static void step1(List<String> md, V3ExperimentRunner.Summary s) {
        V3BaselineValidation.Result v = s.validation();
        md.add("## Step 1: Baseline scoring and validation");
        md.add("");
        md.add("Every scenario is scored from its signals in both arms and compared with the established decisions in "
                + "`expected_outputs.json` (likelihood, impact, risk range, decision, evidence gap, damage floor, driver).");
        md.add("");
        md.add("**Result: " + v.matched() + " of " + v.total() + " scenario-arm results match"
                + (v.allMatch() ? " exactly.**" : ". See mismatches below.**"));
        md.add("");
        for (V3Arm arm : V3Arm.values()) {
            md.add("- " + armLabel(arm) + ": decisions " + compact(s.decisions().get(arm)) + "; evidence gaps "
                    + s.evidenceGaps().get(arm));
        }
        md.add("");
        md.add("| Scenario | Title | Arm 1 risk | Arm 1 decision | Arm 2 risk | Arm 2 decision | Match |");
        md.add("|---|---|---|---|---|---|---|");
        Map<String, List<V3BaselineValidation.Row>> byScenario = new LinkedHashMap<>();
        for (V3BaselineValidation.Row r : v.rows()) byScenario.computeIfAbsent(r.scenarioId(), k -> new ArrayList<>()).add(r);
        for (List<V3BaselineValidation.Row> rows : byScenario.values()) {
            V3BaselineValidation.Row a1 = rows.stream().filter(r -> r.arm() == V3Arm.ARM1).findFirst().orElseThrow();
            V3BaselineValidation.Row a2 = rows.stream().filter(r -> r.arm() == V3Arm.ARM2).findFirst().orElseThrow();
            boolean ok = a1.matches() && a2.matches();
            md.add(row(a1.scenarioId(), a1.title(), riskCell(a1.computed()), decisionCell(a1.computed()),
                    riskCell(a2.computed()), decisionCell(a2.computed()),
                    ok ? "✓" : "✗ " + String.join(", ", union(a1.mismatches(), a2.mismatches()))));
        }
        md.add("");
        md.add("_A risk range such as \"Low–High\" means missing evidence leaves more than one level possible; "
                + "the decision is then flagged as an evidence gap._");
        md.add("");
    }

    // ---- Step 2 ----

    private static void step2(List<String> md, V3ExperimentRunner.Summary s) {
        V3DimensionRemoval.Result d = s.dimensionRemoval();
        md.add("## Step 2: Leave one dimension out");
        md.add("");
        md.add("All evidenced signals (S/S0) in one dimension are made Missing at a time; assumed values stay as they are. "
                + "\"Range opened\" means the risk can now be more than one level.");
        md.add("");
        md.add("| Dimension | Name | Tests | Range opened | Decision changed | Risk could fall | Risk could rise |");
        md.add("|---|---|---|---|---|---|---|");
        for (V3DimensionRemoval.DimensionSummary x : d.summaries()) {
            md.add(row(x.dimension(), V3DimensionRemoval.dimensionName(x.dimension()), x.tests(),
                    pct(x.affected(), x.tests()), pct(x.decisionChanged(), x.tests()), x.down(), x.up()));
        }
        md.add("");
        md.add("Decision after removing each dimension (`=` unchanged, **bold** changed, `—` no evidence in that dimension to remove):");
        md.add("");
        md.add("| Scenario | Baseline | " + String.join(" | ", V3DimensionRemoval.DIMENSIONS) + " |");
        md.add("|---|---|" + "---|".repeat(V3DimensionRemoval.DIMENSIONS.size()));
        for (String id : d.eligibleScenarios()) {
            List<V3DimensionRemoval.Run> runs = d.runs().stream().filter(r -> r.scenarioId().equals(id)).toList();
            V3Decision base = s.mse().get(id, Definition.PRIORITY_FLOOR_EVIDENCE_ONLY).baselineDecision();
            List<String> cells = new ArrayList<>(List.of(id, String.valueOf(base)));
            for (String dim : V3DimensionRemoval.DIMENSIONS) {
                cells.add(runs.stream().filter(r -> r.dimension().equals(dim)).findFirst()
                        .map(r -> r.decisionChanged() ? "**" + r.decision() + "**" : "=").orElse("—"));
            }
            md.add(row(cells.toArray()));
        }
        md.add("");
    }

    // ---- Step 3 ----

    private static void step3(List<String> md, V3ExperimentRunner.Summary s) {
        V3PerturbationHarness.Result p = s.perturbation();
        md.add("## Step 3: One-signal perturbation");
        md.add("");
        md.add("Each evidenced signal is perturbed alone: **missing** (unknown 0–100), **degraded** (±25 uncertainty) "
                + "and **incorrect** (value wrong by 25 in either direction, undetected).");
        md.add("");
        md.add("| Condition | Tests | Result affected | Decision changed | Risk could fall | Risk could rise |");
        md.add("|---|---|---|---|---|---|");
        for (Condition c : Condition.values()) {
            V3PerturbationHarness.ConditionSummary cs = p.condition(c);
            md.add(row(c.key(), cs.tests(), pct(cs.affected(), cs.tests()), pct(cs.decisionChanged(), cs.tests()),
                    cs.down(), cs.up()));
        }
        md.add("");
        md.add("_Affected: for missing and degraded, the risk range spans more than one level; for incorrect, the risk differs from the baseline._");
        md.add("");
        md.add("Decision changes by signal (changed / tests):");
        md.add("");
        md.add("| Signal | Name | Missing | Degraded | Incorrect |");
        md.add("|---|---|---|---|---|");
        for (V3Signal sig : V3Signal.values()) {
            V3InfluenceAnalysis.SignalInfluence i = s.influence().signals().stream()
                    .filter(x -> x.signal() == sig).findFirst().orElseThrow();
            if (i.totalTests() == 0) continue;
            md.add(row(sig.id(), sig.displayName(), frac(i, Condition.MISSING), frac(i, Condition.DEGRADED),
                    frac(i, Condition.INCORRECT)));
        }
        md.add("");
    }

    // ---- Step 4 ----

    private static void step4(List<String> md, V3ExperimentRunner.Summary s) {
        V3MseAnalysis.Result mse = s.mse();
        md.add("## Step 4: Minimum sufficient evidence (MSE)");
        md.add("");
        md.add("The MSE is the smallest set of signals that must be known for the result to hold. With any less, "
                + "the decision can change. Everything not kept is treated as Missing.");
        md.add("");
        md.add("- **Priority floor:** the lowest possible risk is still at least the baseline level.");
        md.add("- **Exact category:** the risk is exactly the baseline level, with no evidence gap.");
        md.add("- **Evidence only:** only verified signals can be kept; assumed values become unknown. "
                + "**Assumption inclusive:** assumed values can be kept too.");
        md.add("");
        md.add("| Definition | Achievable | Average size | Median | Range |");
        md.add("|---|---|---|---|---|");
        for (V3MseAnalysis.Aggregate a : mse.aggregates()) {
            md.add(row(a.definition().label(), a.achievable() + " of " + a.scenarios(),
                    a.achievable() == 0 ? "—" : String.format(Locale.ROOT, "%.2f", a.average()),
                    a.achievable() == 0 ? "—" : String.format(Locale.ROOT, "%.1f", a.median()),
                    a.achievable() == 0 ? "—" : a.min() + "–" + a.max()));
        }
        md.add("");
        md.add("Minimum set size per scenario (`n/a` = not achievable with the allowed inputs):");
        md.add("");
        md.add("| Scenario | Baseline risk | Decision | Priority, evidence | Priority, incl. assumptions | Exact, evidence | Exact, incl. assumptions |");
        md.add("|---|---|---|---|---|---|---|");
        for (String id : mse.eligibleScenarios()) {
            V3MseAnalysis.ScenarioResult any = mse.get(id, Definition.PRIORITY_FLOOR_EVIDENCE_ONLY);
            List<Object> cells = new ArrayList<>(List.of(id, any.baselineRisk().label(), any.baselineDecision()));
            for (Definition d : List.of(Definition.PRIORITY_FLOOR_EVIDENCE_ONLY, Definition.PRIORITY_FLOOR_ASSUMPTION_INCLUSIVE,
                    Definition.EXACT_CATEGORY_EVIDENCE_ONLY, Definition.EXACT_CATEGORY_ASSUMPTION_INCLUSIVE)) {
                V3MseAnalysis.ScenarioResult r = mse.get(id, d);
                cells.add(r.achievable() ? r.minimumSize() + " of " + r.selectable().size() : "n/a");
            }
            md.add(row(cells.toArray()));
        }
        md.add("");
        md.add("### MSE factors per scenario");
        md.add("");
        md.add("Which signals must be known to keep the decision. Alternatives are separated by \"or\"; "
                + "**essential** signals appear in every alternative.");
        md.add("");
        md.add("| Scenario | Baseline | Priority floor, evidence only | Exact category, incl. assumptions |");
        md.add("|---|---|---|---|");
        for (String id : mse.eligibleScenarios()) {
            V3MseAnalysis.ScenarioResult pf = mse.get(id, Definition.PRIORITY_FLOOR_EVIDENCE_ONLY);
            V3MseAnalysis.ScenarioResult ex = mse.get(id, Definition.EXACT_CATEGORY_ASSUMPTION_INCLUSIVE);
            md.add(row(id, pf.baselineRisk().label() + " / " + pf.baselineDecision(), sets(pf), sets(ex)));
        }
        md.add("");
        List<String> actionNotes = new ArrayList<>();
        for (V3MseAnalysis.ScenarioResult r : mse.results()) {
            if (!r.definition().exact()) continue;   // priority-floor sets may carry a gap, so their text always differs
            for (int i = 0; i < r.sets().size(); i++) {
                V3MseAnalysis.MinimumSet m = r.sets().get(i);
                if (!m.actionTextMatchesBaseline()) {
                    actionNotes.add("- " + r.scenarioId() + ", " + r.definition().label() + ", set " + (i + 1)
                            + " (" + setText(m.retained(), r.selectable()) + "): same risk level, but action text becomes \""
                            + m.actionText() + "\" instead of \"" + r.baselineActionText() + "\""
                            + (m.damageFloorApplied() ? ". The level is reached through the damage floor alone." : "."));
                }
            }
        }
        md.add("### Action text");
        md.add("");
        if (actionNotes.isEmpty()) {
            md.add("Every exact-category minimum set keeps the baseline action text.");
        } else {
            md.add("The exact-category test uses the risk level only. These exact-category minimum sets keep the level "
                    + "and decision but change the action text (priority-floor sets may leave an evidence gap, so their "
                    + "action text is always the gap text and is not listed):");
            md.add("");
            md.addAll(actionNotes);
        }
        md.add("");
    }

    // ---- Influence ----

    private static void influence(List<String> md, V3ExperimentRunner.Summary s) {
        V3InfluenceAnalysis.Result inf = s.influence();
        md.add("## Factor influence");
        md.add("");
        md.add("How much each factor drives the decision, combining steps 2–4. Signals are ranked by how many single-signal "
                + "perturbations changed the decision, then by how many scenarios need them in the MSE.");
        md.add("");
        md.add("| Rank | Signal | Name | Evidenced in | Decision changes (missing / degraded / incorrect) | Total | Essential to MSE: priority, evidence | Essential to MSE: exact, incl. assumptions |");
        md.add("|---|---|---|---|---|---|---|---|");
        for (V3InfluenceAnalysis.SignalInfluence i : inf.signals()) {
            md.add(row(i.rank(), i.signal().id(), i.signal().displayName(),
                    i.evidencedScenarios() + (i.evidencedScenarios() == 1 ? " scenario" : " scenarios"),
                    i.totalTests() == 0 ? "—" : i.decisionChanged().get(Condition.MISSING) + " / "
                            + i.decisionChanged().get(Condition.DEGRADED) + " / " + i.decisionChanged().get(Condition.INCORRECT),
                    i.totalTests() == 0 ? "—" : i.totalDecisionChanged() + " of " + i.totalTests(),
                    i.essential().get(Definition.PRIORITY_FLOOR_EVIDENCE_ONLY),
                    i.essential().get(Definition.EXACT_CATEGORY_ASSUMPTION_INCLUSIVE)));
        }
        md.add("");
        md.add("_Essential = the signal is in every minimum set for that scenario. In the assumption-inclusive column a "
                + "signal also counts when it is an assumed value: the exact result then depends on that assumption "
                + "holding, even though no evidence was collected for it._");
        md.add("");
        md.add("| Rank | Dimension | Name | Decision changed when removed (step 2) | Signal-level decision changes (step 3) | Scenarios needing it in MSE: priority, evidence | Scenarios needing it in MSE: exact, incl. assumptions |");
        md.add("|---|---|---|---|---|---|---|");
        for (V3InfluenceAnalysis.DimensionInfluence d : inf.dimensions()) {
            md.add(row(d.rank(), d.dimension(), V3DimensionRemoval.dimensionName(d.dimension()),
                    d.removalTests() == 0 ? "—" : d.removalDecisionChanged() + " of " + d.removalTests(),
                    d.signalTests() == 0 ? "—" : d.signalDecisionChanged() + " of " + d.signalTests(),
                    d.scenariosWithEssentialSignal().get(Definition.PRIORITY_FLOOR_EVIDENCE_ONLY),
                    d.scenariosWithEssentialSignal().get(Definition.EXACT_CATEGORY_ASSUMPTION_INCLUSIVE)));
        }
        md.add("");
    }

    private static void method(List<String> md) {
        md.add("## Method notes");
        md.add("");
        md.add("- Model and rules: `docs/nhi-v3-reference/SPEC_v3.md`. Step 3 reproduces `perturbation_expected.json`.");
        md.add("- The MSE method follows Report 5 (`Nhi5ExperimentRunner.findMse`): signals not kept become Missing, NA stays NA, "
                + "sizes are searched upwards and every passing set at the minimum size is recorded.");
        md.add("- The priority floor tests the risk level, not the decision. A decision with an evidence gap is never below "
                + "INVESTIGATE, so a decision test would pass with no evidence for baselines at or below Moderate.");
        md.add("- Rule R11 means keeping more evidence can occasionally open a gap, so a superset of a passing set is not guaranteed "
                + "to pass. The search is exhaustive at each size, so the minimum is exact.");
        md.add("- Full detail: `v3_step1_validation.csv`, `v3_step2_*.csv`, `v3_perturbation_*.csv`, `v3_mse_*.csv`, `v3_influence_*.csv`.");
    }

    // ---- helpers ----

    private static String sets(V3MseAnalysis.ScenarioResult r) {
        if (!r.achievable()) return "not achievable";
        if (r.minimumSize() == 0) return "nothing needed";
        Set<V3Signal> essential = r.essential();
        return r.sets().stream().map(m -> {
            String text = setText(m.retained(), r.selectable());
            if (text.startsWith("all except")) return "{" + text + "}";
            return "{" + m.retained().stream().map(sig -> essential.contains(sig) ? "**" + sig.id() + "**" : sig.id())
                    .collect(Collectors.joining(", ")) + "}";
        }).collect(Collectors.joining(" or "));
    }

    /** Large sets read better as what was dropped. */
    private static String setText(List<V3Signal> kept, List<V3Signal> selectable) {
        if (kept.size() > selectable.size() / 2 && kept.size() > 4) {
            List<V3Signal> dropped = selectable.stream().filter(sig -> !kept.contains(sig)).toList();
            return dropped.isEmpty() ? "all selectable signals" : "all except " + V3ExperimentRunner.ids(dropped).replace(";", ",");
        }
        return V3ExperimentRunner.ids(kept).replace(";", ",");
    }

    private static String frac(V3InfluenceAnalysis.SignalInfluence i, Condition c) {
        int tests = i.tests().get(c);
        return tests == 0 ? "—" : i.decisionChanged().get(c) + " / " + tests;
    }

    private static String riskCell(V3Assessment a) {
        return a.riskLow() == a.riskHigh() ? a.riskLow().label() : a.riskLow().label() + "–" + a.riskHigh().label();
    }

    private static String decisionCell(V3Assessment a) {
        return a.decision() + (a.evidenceGap() ? " (gap)" : "");
    }

    private static String armLabel(V3Arm arm) {
        return arm == V3Arm.ARM1 ? "Arm 1 (unstated D4.3 need assumed 0)" : "Arm 2 (unstated D4.3 need Missing)";
    }

    private static String compact(Map<V3Decision, Integer> counts) {
        return counts.entrySet().stream().map(e -> e.getKey() + " " + e.getValue()).collect(Collectors.joining(", "));
    }

    private static String pct(int n, int of) {
        return of == 0 ? "—" : String.format(Locale.ROOT, "%d of %d (%.0f%%)", n, of, 100.0 * n / of);
    }

    private static List<String> union(List<String> a, List<String> b) {
        LinkedHashSet<String> u = new LinkedHashSet<>(a);
        u.addAll(b);
        return List.copyOf(u);
    }

    private static String row(Object... cells) {
        return "| " + Arrays.stream(cells).map(c -> String.valueOf(c).replace("|", "\\|")).collect(Collectors.joining(" | ")) + " |";
    }
}
