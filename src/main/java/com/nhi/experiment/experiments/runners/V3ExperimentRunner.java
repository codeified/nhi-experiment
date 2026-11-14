package com.nhi.experiment.experiments.runners;

import com.nhi.experiment.data.V3Arm;
import com.nhi.experiment.data.V3DatasetLoader;
import com.nhi.experiment.data.V3Scenario;
import com.nhi.experiment.experiments.aggregation.V3InfluenceAnalysis;
import com.nhi.experiment.experiments.baseline.V3BaselineValidation;
import com.nhi.experiment.experiments.mse.V3MseAnalysis;
import com.nhi.experiment.experiments.perturbation.V3DimensionRemoval;
import com.nhi.experiment.experiments.report5protocol.V3PerturbationHarness;
import com.nhi.experiment.models.common.Provenance;
import com.nhi.experiment.models.common.SignalCell;
import com.nhi.experiment.models.common.V3Decision;
import com.nhi.experiment.models.common.V3Signal;
import com.nhi.experiment.models.v3.V3Assessment;
import com.nhi.experiment.models.v3.V3ModelConfig;
import com.nhi.experiment.models.v3.V3RiskModel;

import com.nhi.experiment.experiments.mse.V3MseAnalysis.Definition;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Runs the model v3 experiment pipeline and writes CSV outputs plus a Markdown report
 * ({@code v3_report.md}). Arm 0 (Report 5) is run separately and unchanged by {@code Nhi5ExperimentRunner}.
 *
 * <ol>
 *   <li>Baseline: score all 30 scenarios in Arms 1 and 2 and validate against expected_outputs.json.</li>
 *   <li>Leave one dimension out (Arm 1, single-level baselines).</li>
 *   <li>One-signal perturbation: missing, degraded, incorrect (SPEC_v3 section 8).</li>
 *   <li>Minimum sufficient evidence and factor influence.</li>
 * </ol>
 *
 * <pre>
 * java ... com.nhi.experiment.experiments.runners.V3ExperimentRunner [outputDir] [--matrix=tailored|nist]
 *          [--cap=50|75|100] [--floor=on|off] [--bound=on|off] [--data=path/to/scenarios_v3_signals.json]
 *          [--expected=path/to/expected_outputs.json]   (step-1 comparison target; default: the reference pack's file)
 * </pre>
 */
public final class V3ExperimentRunner {

    public static final Path DEFAULT_OUTPUT = Path.of("target", "experiment-results", "v3");

    public record Summary(String configuration, int scenarios, Map<V3Arm, Map<V3Decision, Integer>> decisions,
                          Map<V3Arm, Integer> evidenceGaps, V3BaselineValidation.Result validation,
                          V3DimensionRemoval.Result dimensionRemoval, V3PerturbationHarness.Result perturbation,
                          V3MseAnalysis.Result mse, V3InfluenceAnalysis.Result influence, Path outputDirectory) { }

    private final V3ModelConfig config;
    private final Path dataPath;
    private final Path expectedPath;

    public V3ExperimentRunner() { this(V3ModelConfig.defaults(), V3DatasetLoader.DEFAULT_PATH); }

    public V3ExperimentRunner(V3ModelConfig config, Path dataPath) {
        this(config, dataPath, V3BaselineValidation.DEFAULT_EXPECTED);
    }

    public V3ExperimentRunner(V3ModelConfig config, Path dataPath, Path expectedPath) {
        this.config = Objects.requireNonNull(config, "config");
        this.dataPath = Objects.requireNonNull(dataPath, "dataPath");
        this.expectedPath = Objects.requireNonNull(expectedPath, "expectedPath");
    }

    public Summary run(Path outputDirectory) {
        List<V3Scenario> scenarios = new V3DatasetLoader().load(dataPath);
        V3RiskModel model = new V3RiskModel(config);

        // Step 1: baseline scoring and validation
        List<String> baseline = new ArrayList<>();
        baseline.add(csvLine("scenarioId", "title", "arm", "expectedActionReport5", "likelihoodLow", "likelihoodHigh",
                "impactLow", "impactHigh", "riskLow", "riskHigh", "decision", "evidenceGap", "damageFloorApplied",
                "r11Applied", "driver", "actionText", "d43Provenance", "configuration"));
        Map<V3Arm, Map<V3Decision, Integer>> decisions = new EnumMap<>(V3Arm.class);
        Map<V3Arm, Integer> gaps = new EnumMap<>(V3Arm.class);
        for (V3Arm arm : V3Arm.values()) {
            Map<V3Decision, Integer> counts = new EnumMap<>(V3Decision.class);
            for (V3Decision d : V3Decision.values()) counts.put(d, 0);
            int gapCount = 0;
            for (V3Scenario s : scenarios) {
                V3Assessment a = model.assess(s.vector(arm));
                counts.merge(a.decision(), 1, Integer::sum);
                if (a.evidenceGap()) gapCount++;
                baseline.add(csvLine(s.scenarioId(), s.title(), arm.key(), s.expectedActionReport5(),
                        a.likelihoodLow().label(), a.likelihoodHigh().label(), a.impactLow().label(), a.impactHigh().label(),
                        a.riskLow().label(), a.riskHigh().label(), a.decision(), a.evidenceGap(), a.damageFloorApplied(),
                        a.r11Applied(), a.driver(), a.actionText(), s.vector(arm).get(V3Signal.D4_3).provenance(),
                        config.describe()));
            }
            decisions.put(arm, counts);
            gaps.put(arm, gapCount);
        }
        V3BaselineValidation.Result validation = new V3BaselineValidation(model).run(scenarios, expectedPath);

        // Steps 2–4
        V3DimensionRemoval.Result dimensionRemoval = new V3DimensionRemoval(model).run(scenarios);
        V3PerturbationHarness.Result perturbation = new V3PerturbationHarness(model).run(scenarios);
        V3MseAnalysis.Result mse = new V3MseAnalysis(model).run(scenarios);
        V3InfluenceAnalysis.Result influence = new V3InfluenceAnalysis().run(dimensionRemoval, perturbation, mse);

        Summary summary = new Summary(config.describe(), scenarios.size(), decisions, gaps, validation,
                dimensionRemoval, perturbation, mse, influence, outputDirectory);
        try {
            Files.createDirectories(outputDirectory);
            Files.write(outputDirectory.resolve("v3_baseline.csv"), baseline);
            Files.write(outputDirectory.resolve("v3_step1_validation.csv"), validationCsv(validation));
            Files.write(outputDirectory.resolve("v3_step2_dimension_removal.csv"), dimensionRunsCsv(dimensionRemoval));
            Files.write(outputDirectory.resolve("v3_step2_dimension_summary.csv"), dimensionSummaryCsv(dimensionRemoval));
            Files.write(outputDirectory.resolve("v3_perturbation_runs.csv"), perturbationRunsCsv(perturbation));
            Files.write(outputDirectory.resolve("v3_perturbation_by_signal.csv"), perturbationBySignalCsv(perturbation));
            for (Definition d : Definition.values()) {
                Files.write(outputDirectory.resolve(mseFileName(d)), mseSummaryCsv(mse.forDefinition(d)));
            }
            Files.write(outputDirectory.resolve("v3_mse_alternatives.csv"), mseAlternativesCsv(mse));
            Files.write(outputDirectory.resolve("v3_mse_detail.csv"), mseDetailCsv(mse));
            Files.write(outputDirectory.resolve("v3_mse_aggregate_summary.csv"), mseAggregateCsv(mse));
            Files.write(outputDirectory.resolve("v3_influence_signals.csv"), signalInfluenceCsv(influence));
            Files.write(outputDirectory.resolve("v3_influence_dimensions.csv"), dimensionInfluenceCsv(influence));
            Files.write(outputDirectory.resolve("v3_run_summary.txt"), summaryLines(summary));
            Files.write(outputDirectory.resolve("v3_report.md"), V3Report.markdown(summary));
        } catch (IOException e) {
            throw new IllegalStateException("Could not write v3 outputs to " + outputDirectory, e);
        }
        return summary;
    }

    /** File names follow Report 5: the assumption-inclusive variant has no suffix. */
    static String mseFileName(Definition d) {
        return switch (d) {
            case PRIORITY_FLOOR_ASSUMPTION_INCLUSIVE -> "v3_mse_priority_floor.csv";
            case PRIORITY_FLOOR_EVIDENCE_ONLY -> "v3_mse_priority_floor_evidence_only.csv";
            case EXACT_CATEGORY_ASSUMPTION_INCLUSIVE -> "v3_mse_exact_category.csv";
            case EXACT_CATEGORY_EVIDENCE_ONLY -> "v3_mse_exact_category_evidence_only.csv";
        };
    }

    static List<String> summaryLines(Summary s) {
        List<String> lines = new ArrayList<>();
        lines.add("NHI model v3 run (SPEC_v3.md)");
        lines.add("Configuration: " + s.configuration());
        lines.add("Scenarios: " + s.scenarios());
        lines.add("Step 1 validation against expected_outputs.json: " + s.validation().matched() + "/" + s.validation().total() + " match");
        for (V3Arm arm : V3Arm.values()) {
            lines.add(arm.key() + " decisions: " + s.decisions().get(arm) + "; evidence gaps: " + s.evidenceGaps().get(arm));
        }
        lines.add("Step 2 leave one dimension out (Arm 1, " + s.dimensionRemoval().eligibleScenarios().size() + " scenarios):");
        for (V3DimensionRemoval.DimensionSummary d : s.dimensionRemoval().summaries()) {
            lines.add(String.format(Locale.ROOT, "  %s range opened %d of %d, decision changed %d, down %d, up %d",
                    d.dimension(), d.affected(), d.tests(), d.decisionChanged(), d.down(), d.up()));
        }
        V3PerturbationHarness.Result p = s.perturbation();
        lines.add("Step 3 perturbation (Arm 1, eligible scenarios " + p.eligible() + "): " + String.join(",", p.eligibleScenarios()));
        for (V3PerturbationHarness.Condition c : V3PerturbationHarness.Condition.values()) {
            V3PerturbationHarness.ConditionSummary cs = p.condition(c);
            lines.add(String.format(Locale.ROOT, "  %-9s affected %d of %d (%.1f%%), down %d, up %d, decision changed %d, widths %s",
                    c.key(), cs.affected(), cs.tests(), cs.pct(), cs.down(), cs.up(), cs.decisionChanged(), cs.widths()));
        }
        lines.add("Step 4 minimum sufficient evidence:");
        for (V3MseAnalysis.Aggregate a : s.mse().aggregates()) {
            lines.add(String.format(Locale.ROOT, "  %-38s achievable %d of %d, average %.2f, median %.1f, range %s",
                    a.definition().label(), a.achievable(), a.scenarios(), a.average(), a.median(),
                    a.achievable() == 0 ? "-" : a.min() + "-" + a.max()));
        }
        lines.add("Most influential signals: " + s.influence().signals().stream().limit(5)
                .map(i -> i.signal().id() + " (" + i.totalDecisionChanged() + ")").collect(Collectors.joining(", ")));
        return lines;
    }

    // ---- CSV writers ----

    private static List<String> validationCsv(V3BaselineValidation.Result v) {
        List<String> out = new ArrayList<>();
        out.add(csvLine("scenarioId", "title", "arm", "expectedRisk", "computedRisk", "expectedDecision",
                "computedDecision", "expectedEvidenceGap", "computedEvidenceGap", "match", "mismatchedFields"));
        for (V3BaselineValidation.Row r : v.rows()) {
            out.add(csvLine(r.scenarioId(), r.title(), r.arm().key(), r.expectedRisk(), r.computedRisk(),
                    r.expectedDecision(), r.computed().decision(), r.expectedGap(), r.computed().evidenceGap(),
                    r.matches() ? "MATCH" : "MISMATCH", String.join("; ", r.mismatches())));
        }
        return out;
    }

    private static List<String> dimensionRunsCsv(V3DimensionRemoval.Result d) {
        List<String> out = new ArrayList<>();
        out.add(csvLine("scenarioId", "dimension", "dimensionName", "removedSignals", "baselineRisk", "baselineDecision",
                "riskLow", "riskHigh", "decision", "rangeOpened", "decisionChanged"));
        for (V3DimensionRemoval.Run r : d.runs()) {
            out.add(csvLine(r.scenarioId(), r.dimension(), V3DimensionRemoval.dimensionName(r.dimension()),
                    ids(r.removed()), r.baselineRisk().label(), r.baselineDecision(), r.riskLow().label(),
                    r.riskHigh().label(), r.decision(), r.affected(), r.decisionChanged()));
        }
        return out;
    }

    private static List<String> dimensionSummaryCsv(V3DimensionRemoval.Result d) {
        List<String> out = new ArrayList<>();
        out.add(csvLine("dimension", "dimensionName", "tests", "rangeOpened", "decisionChanged", "down", "up"));
        for (V3DimensionRemoval.DimensionSummary s : d.summaries()) {
            out.add(csvLine(s.dimension(), V3DimensionRemoval.dimensionName(s.dimension()), s.tests(), s.affected(),
                    s.decisionChanged(), s.down(), s.up()));
        }
        return out;
    }

    private static List<String> perturbationRunsCsv(V3PerturbationHarness.Result p) {
        List<String> out = new ArrayList<>();
        out.add(csvLine("scenarioId", "signal", "condition", "originalValue", "perturbedLow", "perturbedHigh",
                "baselineRisk", "baselineDecision", "riskLow", "riskHigh", "decision", "affected", "decisionChanged"));
        for (V3PerturbationHarness.Run r : p.runs()) {
            out.add(csvLine(r.scenarioId(), r.signal().id(), r.condition().key(), r.originalValue(), r.perturbedLow(),
                    r.perturbedHigh(), r.baselineRisk().label(), r.baselineDecision(), r.riskLow().label(),
                    r.riskHigh().label(), r.decision(), r.affected(), r.decisionChanged()));
        }
        return out;
    }

    private static List<String> perturbationBySignalCsv(V3PerturbationHarness.Result p) {
        List<String> out = new ArrayList<>();
        out.add(csvLine("condition", "signal", "affected", "tests"));
        for (V3PerturbationHarness.Condition c : V3PerturbationHarness.Condition.values()) {
            p.condition(c).bySignal().forEach((sig, count) -> out.add(csvLine(c.key(), sig, count.affected(), count.tests())));
        }
        return out;
    }

    private static List<String> mseSummaryCsv(List<V3MseAnalysis.ScenarioResult> rows) {
        List<String> out = new ArrayList<>();
        out.add(csvLine("scenarioId", "title", "baselineRisk", "baselineDecision", "selectableSignals", "minimumSignals",
                "equivalentMinimumSets", "evidencedSignals", "assumedSignals", "canonicalMinimumSignalSet",
                "essentialSignals", "setsMatchingBaselineActionText", "mseType", "achievable"));
        for (V3MseAnalysis.ScenarioResult r : rows) {
            if (!r.achievable()) {
                out.add(csvLine(r.scenarioId(), r.title(), r.baselineRisk().label(), r.baselineDecision(),
                        r.selectable().size(), -1, 0, 0, 0, "NOT_ACHIEVABLE_WITH_ALLOWED_INPUTS", "", 0,
                        r.definition().name(), false));
                continue;
            }
            List<V3Signal> canonical = r.sets().getFirst().retained();
            int assumed = (int) canonical.stream().filter(s -> r.baselineVector().get(s).provenance() == Provenance.A).count();
            out.add(csvLine(r.scenarioId(), r.title(), r.baselineRisk().label(), r.baselineDecision(),
                    r.selectable().size(), r.minimumSize(), r.sets().size(), canonical.size() - assumed, assumed,
                    describe(canonical, r.baselineVector()), ids(r.essential()),
                    r.sets().stream().filter(V3MseAnalysis.MinimumSet::actionTextMatchesBaseline).count(),
                    r.definition().name(), true));
        }
        return out;
    }

    private static List<String> mseAlternativesCsv(V3MseAnalysis.Result mse) {
        List<String> out = new ArrayList<>();
        out.add(csvLine("scenarioId", "mseType", "alternative", "alternativesAtMinimum", "signals", "riskLow", "riskHigh",
                "decision", "damageFloorApplied", "actionText", "actionTextMatchesBaseline"));
        for (V3MseAnalysis.ScenarioResult r : mse.results()) {
            for (int i = 0; i < r.sets().size(); i++) {
                V3MseAnalysis.MinimumSet m = r.sets().get(i);
                out.add(csvLine(r.scenarioId(), r.definition().name(), i + 1, r.sets().size(), ids(m.retained()),
                        m.riskLow().label(), m.riskHigh().label(), m.decision(), m.damageFloorApplied(),
                        m.actionText(), m.actionTextMatchesBaseline()));
            }
        }
        return out;
    }

    private static List<String> mseDetailCsv(V3MseAnalysis.Result mse) {
        List<String> out = new ArrayList<>();
        out.add(csvLine("scenarioId", "mseType", "signal", "signalName", "dimension", "value", "provenance"));
        for (V3MseAnalysis.ScenarioResult r : mse.results()) {
            if (!r.achievable()) continue;
            for (V3Signal s : r.sets().getFirst().retained()) {
                SignalCell c = r.baselineVector().get(s);
                out.add(csvLine(r.scenarioId(), r.definition().name(), s.id(), s.displayName(), s.dimension(),
                        c.low() == c.high() ? String.valueOf(c.low()) : c.low() + "-" + c.high(), c.provenance()));
            }
        }
        return out;
    }

    private static List<String> mseAggregateCsv(V3MseAnalysis.Result mse) {
        List<String> out = new ArrayList<>();
        out.add(csvLine("mseType", "scenarios", "achievable", "notAchievable", "averageMinimumSignals",
                "medianMinimumSignals", "minMinimumSignals", "maxMinimumSignals"));
        for (V3MseAnalysis.Aggregate a : mse.aggregates()) {
            out.add(csvLine(a.definition().name(), a.scenarios(), a.achievable(), a.scenarios() - a.achievable(),
                    String.format(Locale.ROOT, "%.2f", a.average()), String.format(Locale.ROOT, "%.1f", a.median()),
                    a.achievable() == 0 ? "" : a.min(), a.achievable() == 0 ? "" : a.max()));
        }
        return out;
    }

    private static List<String> signalInfluenceCsv(V3InfluenceAnalysis.Result inf) {
        List<String> out = new ArrayList<>();
        List<Object> header = new ArrayList<>(List.of("rank", "signal", "signalName", "dimension", "evidencedScenarios"));
        for (V3PerturbationHarness.Condition c : V3PerturbationHarness.Condition.values()) {
            header.add(c.key() + "DecisionChanged");
            header.add(c.key() + "Tests");
        }
        header.add("totalDecisionChanged");
        header.add("totalTests");
        for (Definition d : Definition.values()) {
            header.add("essential_" + d.name());
            header.add("appearing_" + d.name());
        }
        out.add(csvLine(header.toArray()));
        for (V3InfluenceAnalysis.SignalInfluence s : inf.signals()) {
            List<Object> row = new ArrayList<>(List.of(s.rank(), s.signal().id(), s.signal().displayName(),
                    s.signal().dimension(), s.evidencedScenarios()));
            for (V3PerturbationHarness.Condition c : V3PerturbationHarness.Condition.values()) {
                row.add(s.decisionChanged().get(c));
                row.add(s.tests().get(c));
            }
            row.add(s.totalDecisionChanged());
            row.add(s.totalTests());
            for (Definition d : Definition.values()) {
                row.add(s.essential().get(d));
                row.add(s.appearing().get(d));
            }
            out.add(csvLine(row.toArray()));
        }
        return out;
    }

    private static List<String> dimensionInfluenceCsv(V3InfluenceAnalysis.Result inf) {
        List<String> out = new ArrayList<>();
        List<Object> header = new ArrayList<>(List.of("rank", "dimension", "dimensionName", "removalTests",
                "removalDecisionChanged", "removalRangeOpened", "signalDecisionChanged", "signalTests"));
        for (Definition d : Definition.values()) header.add("scenariosWithEssentialSignal_" + d.name());
        out.add(csvLine(header.toArray()));
        for (V3InfluenceAnalysis.DimensionInfluence d : inf.dimensions()) {
            List<Object> row = new ArrayList<>(List.of(d.rank(), d.dimension(), V3DimensionRemoval.dimensionName(d.dimension()),
                    d.removalTests(), d.removalDecisionChanged(), d.removalAffected(), d.signalDecisionChanged(), d.signalTests()));
            for (Definition def : Definition.values()) row.add(d.scenariosWithEssentialSignal().get(def));
            out.add(csvLine(row.toArray()));
        }
        return out;
    }

    static String ids(Collection<V3Signal> signals) {
        return signals.stream().map(V3Signal::id).collect(Collectors.joining("; "));
    }

    static String describe(List<V3Signal> signals, Map<V3Signal, SignalCell> vector) {
        return signals.stream().map(s -> {
            SignalCell c = vector.get(s);
            String v = c.low() == c.high() ? String.valueOf(c.low()) : c.low() + "-" + c.high();
            return s.id() + " (" + v + "; " + c.provenance() + ")";
        }).collect(Collectors.joining("; "));
    }

    public static void main(String[] args) {
        V3ModelConfig config = V3ModelConfig.defaults();
        Path output = DEFAULT_OUTPUT;
        Path data = V3DatasetLoader.DEFAULT_PATH;
        Path expected = V3BaselineValidation.DEFAULT_EXPECTED;
        for (String arg : args) {
            if (arg.startsWith("--matrix=")) {
                String m = arg.substring(9);
                config = switch (m) {
                    case "tailored" -> config.withTailoredMatrix();
                    case "nist" -> config.withNistMatrix();
                    default -> throw new IllegalArgumentException("--matrix must be tailored or nist");
                };
            } else if (arg.startsWith("--cap=")) {
                config = config.withD43Cap(Integer.parseInt(arg.substring(6)));
            } else if (arg.startsWith("--floor=")) {
                config = config.withDamageFloor(onOff(arg.substring(8)));
            } else if (arg.startsWith("--bound=")) {
                config = config.withBoundByConsequence(onOff(arg.substring(8)));
            } else if (arg.startsWith("--data=")) {
                data = Path.of(arg.substring(7));
            } else if (arg.startsWith("--expected=")) {
                expected = Path.of(arg.substring(11));
            } else if (arg.startsWith("--")) {
                throw new IllegalArgumentException("Unknown option: " + arg);
            } else {
                output = Path.of(arg);
            }
        }
        Summary summary = new V3ExperimentRunner(config, data, expected).run(output);
        summaryLines(summary).forEach(System.out::println);
        System.out.println("Outputs: " + output.toAbsolutePath());
        System.out.println("Report:  " + output.resolve("v3_report.md").toAbsolutePath());
    }

    private static boolean onOff(String v) {
        return switch (v) {
            case "on" -> true;
            case "off" -> false;
            default -> throw new IllegalArgumentException("Expected on or off; got " + v);
        };
    }

    static String csvLine(Object... values) {
        StringJoiner j = new StringJoiner(",");
        for (Object v : values) {
            String s = String.valueOf(v);
            j.add(s.contains(",") || s.contains("\"") || s.contains("\n") ? "\"" + s.replace("\"", "\"\"") + "\"" : s);
        }
        return j.toString();
    }
}
