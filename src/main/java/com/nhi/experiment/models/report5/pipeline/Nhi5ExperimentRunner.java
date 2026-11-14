package com.nhi.experiment.models.report5.pipeline;

import com.nhi.experiment.models.report5.DecisionMatrix;
import com.nhi.experiment.models.report5.ParentDimension;
import com.nhi.experiment.models.report5.RevisedRiskCalculator;
import com.nhi.experiment.models.report5.RevisedRiskResult;
import com.nhi.experiment.models.report5.SignalDefinition;
import com.nhi.experiment.models.report5.SignalObservation;
import com.nhi.experiment.models.report5.SignalScoreRange;
import com.nhi.experiment.models.report5.SignalStatus;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Executes the NHI5 baseline, one-signal-at-a-time MISSING experiment,
 * ASSUMED_NORMAL sensitivity, simultaneous assumption stress, and MSE analyses.
 * All calculations are performed by this Java application; input comes from the
 * adjudicated classpath JSON dataset.
 */
public final class Nhi5ExperimentRunner {
    private final Nhi5DatasetLoader loader;
    private final RevisedRiskCalculator calculator;

    public Nhi5ExperimentRunner() { this(new Nhi5DatasetLoader(), new RevisedRiskCalculator()); }
    public Nhi5ExperimentRunner(Nhi5DatasetLoader loader, RevisedRiskCalculator calculator) {
        this.loader = Objects.requireNonNull(loader);
        this.calculator = Objects.requireNonNull(calculator);
    }

    public Nhi5ExperimentSummary runDefault() {
        return run(Path.of("target", "experiment-results", "nhi5"));
    }

    public Nhi5ExperimentSummary run(Path outputDirectory) {
        Objects.requireNonNull(outputDirectory, "outputDirectory");
        List<Nhi5Scenario> scenarios = loader.loadDefault();
        List<Baseline> baselines = new ArrayList<>();
        List<Nhi5Scenario> incomplete = new ArrayList<>();
        List<String> baselineCsv = new ArrayList<>();
        baselineCsv.add(csvLine("scenarioId", "title", "expectedAction", "L_score", "L_rating", "C_score", "C_rating",
                "matrixOutput", "finalAction", "decisionBasis", "missingSignals", "supportedSignals", "assumedNormalSignals",
                "notApplicableSignals", "baselineMatch", "freezeStatus", "groundTruthRationale"));

        int numericMatches = 0;
        int numericMismatches = 0;
        for (Nhi5Scenario scenario : scenarios) {
            RevisedRiskResult result = calculator.calculate(scenario.observations());
            boolean match = result.isComplete() && result.matrixCategory().equals(scenario.expectedAction());
            if (result.isComplete()) {
                baselines.add(new Baseline(scenario, scenario.observations(), result));
                if (match) numericMatches++; else numericMismatches++;
            } else {
                incomplete.add(scenario);
            }
            String lRating = result.likelihoodMin() == null ? DecisionMatrix.UNRESOLVED : signalRating(result.likelihoodMin());
            String cRating = result.consequenceMin() == null ? DecisionMatrix.UNRESOLVED : signalRating(result.consequenceMin());
            baselineCsv.add(csvLine(scenario.scenarioId(), scenario.title(), scenario.expectedAction(),
                    value(result.likelihoodMin()), lRating, value(result.consequenceMin()), cRating,
                    result.matrixCategory(), result.finalAction(), result.decisionBasis(),
                    joinSignalIds(result.uncertainSignals()), result.scenarioSupportedSignals(), result.assumedNormalSignals(),
                    result.notApplicableSignals(), result.isComplete() ? (match ? "MATCH" : "MISMATCH") : "NOT_EVALUABLE",
                    scenario.freezeStatus(), scenario.groundTruthRationale()));
        }

        List<PerturbationRow> primaryRows = new ArrayList<>();
        List<PerturbationRow> assumedRows = new ArrayList<>();
        List<AssumptionStressRow> stressRows = new ArrayList<>();
        List<DegradedEvidenceRow> degradedRows = new ArrayList<>();
        List<IncorrectEvidenceRow> incorrectUnderRows = new ArrayList<>();
        List<IncorrectEvidenceRow> incorrectOverRows = new ArrayList<>();
        for (Baseline baseline : baselines) {
            for (SignalObservation observation : baseline.observations()) {
                if (observation.status() == SignalStatus.NOT_APPLICABLE) continue;
                if (observation.status() == SignalStatus.SCENARIO_SUPPORTED) {
                    primaryRows.add(runOneSignalRemoval(baseline, observation));
                } else if (observation.status() == SignalStatus.ASSUMED_NORMAL) {
                    assumedRows.add(runOneSignalRemoval(baseline, observation));
                }
            }
            stressRows.add(runAssumedNormalStress(baseline));
            for (SignalObservation observation : baseline.observations()) {
                if (observation.status() == SignalStatus.SCENARIO_SUPPORTED) {
                    degradedRows.add(runOneSignalDegradation(baseline, observation));
                    int trueScore = observation.score().intValue();
                    if (trueScore >= 25) {
                        incorrectUnderRows.add(runOneSignalIncorrect(baseline, observation, trueScore - 25, "UNDER_REPORT"));
                    }
                    if (trueScore <= 75) {
                        incorrectOverRows.add(runOneSignalIncorrect(baseline, observation, trueScore + 25, "OVER_REPORT"));
                    }
                }
            }
        }

        List<IncorrectEvidenceRow> incorrectRows = new ArrayList<>(incorrectUnderRows);
        incorrectRows.addAll(incorrectOverRows);
        List<IncorrectSignalSummary> incorrectSignalSummaries = summarizeIncorrectBySignal(incorrectRows);
        List<IncorrectDimensionSummary> incorrectDimensionSummaries = summarizeIncorrectByDimension(incorrectRows);
        List<IncorrectScenarioSummary> incorrectScenarioSummaries = summarizeIncorrectByScenario(baselines, incorrectRows);

        List<DegradedSignalSummary> degradedSignalSummaries = summarizeDegradedBySignal(degradedRows);
        List<DegradedDimensionSummary> degradedDimensionSummaries = summarizeDegradedByDimension(degradedRows);
        List<DegradedScenarioSummary> degradedScenarioSummaries = summarizeDegradedByScenario(baselines, degradedRows);
        List<DimensionSummary> dimensionSummaries = summarizeByDimension(primaryRows, assumedRows);
        List<SignalSummary> signalSummaries = summarizeBySignal(primaryRows, assumedRows);
        List<MseSummary> priorityMseInclusive = new ArrayList<>();
        List<MseSummary> priorityMseEvidenceOnly = new ArrayList<>();
        List<MseSummary> exactMseInclusive = new ArrayList<>();
        List<MseSummary> exactMseEvidenceOnly = new ArrayList<>();
        List<MseAlternative> mseAlternatives = new ArrayList<>();
        List<MseDetail> mseDetails = new ArrayList<>();
        for (Baseline baseline : baselines) {
            Predicate<RevisedRiskResult> priorityAcceptance = result ->
                    DecisionMatrix.severity(result.possibleCategoryMin())
                            >= DecisionMatrix.severity(baseline.result().matrixCategory());
            Predicate<RevisedRiskResult> exactAcceptance = result ->
                    result.possibleCategoryMin().equals(baseline.result().matrixCategory())
                            && result.possibleCategoryMax().equals(baseline.result().matrixCategory());

            // Assumption-inclusive results preserve ASSUMED_NORMAL as selectable
            // baseline inputs. Evidence-only results can retain only
            // SCENARIO_SUPPORTED observations; all assumptions become unknown.
            MseSearchResult priorityInclusive = findMse(baseline, priorityAcceptance, true);
            MseSearchResult priorityEvidence = findMse(baseline, priorityAcceptance, false);
            MseSearchResult exactInclusive = findMse(baseline, exactAcceptance, true);
            MseSearchResult exactEvidence = findMse(baseline, exactAcceptance, false);

            priorityMseInclusive.add(toMseSummary(baseline, priorityInclusive, "PRIORITY_FLOOR_ASSUMPTION_INCLUSIVE"));
            priorityMseEvidenceOnly.add(toMseSummary(baseline, priorityEvidence, "PRIORITY_FLOOR_EVIDENCE_ONLY"));
            exactMseInclusive.add(toMseSummary(baseline, exactInclusive, "EXACT_CATEGORY_ASSUMPTION_INCLUSIVE"));
            exactMseEvidenceOnly.add(toMseSummary(baseline, exactEvidence, "EXACT_CATEGORY_EVIDENCE_ONLY"));

            addMseRows(baseline, priorityInclusive, "PRIORITY_FLOOR_ASSUMPTION_INCLUSIVE", mseAlternatives, mseDetails);
            addMseRows(baseline, priorityEvidence, "PRIORITY_FLOOR_EVIDENCE_ONLY", mseAlternatives, mseDetails);
            addMseRows(baseline, exactInclusive, "EXACT_CATEGORY_ASSUMPTION_INCLUSIVE", mseAlternatives, mseDetails);
            addMseRows(baseline, exactEvidence, "EXACT_CATEGORY_EVIDENCE_ONLY", mseAlternatives, mseDetails);
        }

        List<ScenarioAttribution> scenarioAttributions = summarizeByScenario(baselines, primaryRows,
                priorityMseInclusive, priorityMseEvidenceOnly, exactMseInclusive, exactMseEvidenceOnly);
        List<SignalSummary> rankedSignals = rankSignals(signalSummaries, primaryRows);
        List<DimensionSummary> rankedDimensions = rankDimensions(dimensionSummaries, primaryRows);
        List<MseAggregateSummary> mseAggregates = List.of(
                aggregateMse("PRIORITY_FLOOR_ASSUMPTION_INCLUSIVE", priorityMseInclusive),
                aggregateMse("PRIORITY_FLOOR_EVIDENCE_ONLY", priorityMseEvidenceOnly),
                aggregateMse("EXACT_CATEGORY_ASSUMPTION_INCLUSIVE", exactMseInclusive),
                aggregateMse("EXACT_CATEGORY_EVIDENCE_ONLY", exactMseEvidenceOnly));

        try {
            Files.createDirectories(outputDirectory);
            // Remove an interim alias emitted by an earlier reporting draft so
            // reruns cannot leave a stale duplicate beside the consolidated report.
            Files.deleteIfExists(outputDirectory.resolve("nhi5_factor_attribution_by_scenario.csv"));
            write(outputDirectory.resolve("nhi5_baseline.csv"), baselineCsv);
            write(outputDirectory.resolve("nhi5_perturbation_leave_one_out_supported.csv"), withHeader(PerturbationRow.HEADER, primaryRows.stream().map(PerturbationRow::toCsv).toList()));
            write(outputDirectory.resolve("nhi5_assumed_normal_sensitivity.csv"), withHeader(PerturbationRow.HEADER, assumedRows.stream().map(PerturbationRow::toCsv).toList()));
            write(outputDirectory.resolve("nhi5_perturbation_by_dimension.csv"), withHeader(DimensionSummary.HEADER, dimensionSummaries.stream().map(DimensionSummary::toCsv).toList()));
            write(outputDirectory.resolve("nhi5_perturbation_by_signal.csv"), withHeader(SignalSummary.HEADER, signalSummaries.stream().map(SignalSummary::toCsv).toList()));
            write(outputDirectory.resolve("nhi5_factor_sensitivity_ranked.csv"), withHeader(SignalSummary.RANKED_HEADER, rankedSignals.stream().map(SignalSummary::toRankedCsv).toList()));
            write(outputDirectory.resolve("nhi5_dimension_sensitivity_ranked.csv"), withHeader(DimensionSummary.RANKED_HEADER, rankedDimensions.stream().map(DimensionSummary::toRankedCsv).toList()));
            write(outputDirectory.resolve("nhi5_factor_attribution_by_scenario.csv"), withHeader(ScenarioAttribution.HEADER, scenarioAttributions.stream().map(ScenarioAttribution::toCsv).toList()));
            write(outputDirectory.resolve("nhi5_assumption_stress.csv"), withHeader(AssumptionStressRow.HEADER, stressRows.stream().map(AssumptionStressRow::toCsv).toList()));
            write(outputDirectory.resolve("nhi5_degraded_evidence_one_anchor.csv"), withHeader(DegradedEvidenceRow.HEADER, degradedRows.stream().map(DegradedEvidenceRow::toCsv).toList()));
            write(outputDirectory.resolve("nhi5_degraded_sensitivity_by_signal.csv"), withHeader(DegradedSignalSummary.HEADER, degradedSignalSummaries.stream().map(DegradedSignalSummary::toCsv).toList()));
            write(outputDirectory.resolve("nhi5_degraded_sensitivity_by_dimension.csv"), withHeader(DegradedDimensionSummary.HEADER, degradedDimensionSummaries.stream().map(DegradedDimensionSummary::toCsv).toList()));
            write(outputDirectory.resolve("nhi5_degraded_sensitivity_ranked_by_signal.csv"), withHeader(DegradedSignalSummary.RANKED_HEADER, degradedSignalSummaries.stream().map(DegradedSignalSummary::toRankedCsv).toList()));
            write(outputDirectory.resolve("nhi5_degraded_sensitivity_ranked_by_dimension.csv"), withHeader(DegradedDimensionSummary.RANKED_HEADER, degradedDimensionSummaries.stream().map(DegradedDimensionSummary::toRankedCsv).toList()));
            write(outputDirectory.resolve("nhi5_degraded_scenario_summary.csv"), withHeader(DegradedScenarioSummary.HEADER, degradedScenarioSummaries.stream().map(DegradedScenarioSummary::toCsv).toList()));
            write(outputDirectory.resolve("nhi5_degraded_run_summary.txt"), degradedSummaryLines(degradedRows, degradedSignalSummaries, degradedDimensionSummaries));
            write(outputDirectory.resolve("nhi5_incorrect_evidence_all.csv"), withHeader(IncorrectEvidenceRow.HEADER, incorrectRows.stream().map(IncorrectEvidenceRow::toCsv).toList()));
            write(outputDirectory.resolve("nhi5_incorrect_evidence_under_reporting.csv"), withHeader(IncorrectEvidenceRow.HEADER, incorrectUnderRows.stream().map(IncorrectEvidenceRow::toCsv).toList()));
            write(outputDirectory.resolve("nhi5_incorrect_evidence_over_reporting.csv"), withHeader(IncorrectEvidenceRow.HEADER, incorrectOverRows.stream().map(IncorrectEvidenceRow::toCsv).toList()));
            write(outputDirectory.resolve("nhi5_incorrect_sensitivity_by_signal.csv"), withHeader(IncorrectSignalSummary.HEADER, incorrectSignalSummaries.stream().map(IncorrectSignalSummary::toCsv).toList()));
            write(outputDirectory.resolve("nhi5_incorrect_sensitivity_by_dimension.csv"), withHeader(IncorrectDimensionSummary.HEADER, incorrectDimensionSummaries.stream().map(IncorrectDimensionSummary::toCsv).toList()));
            write(outputDirectory.resolve("nhi5_incorrect_scenario_summary.csv"), withHeader(IncorrectScenarioSummary.HEADER, incorrectScenarioSummaries.stream().map(IncorrectScenarioSummary::toCsv).toList()));
            write(outputDirectory.resolve("nhi5_incorrect_run_summary.txt"), incorrectSummaryLines(incorrectRows, incorrectUnderRows, incorrectOverRows, incorrectSignalSummaries, incorrectDimensionSummaries));
            write(outputDirectory.resolve("nhi5_mse_priority_floor.csv"), withHeader(MseSummary.HEADER, priorityMseInclusive.stream().map(MseSummary::toCsv).toList()));
            write(outputDirectory.resolve("nhi5_mse_priority_floor_evidence_only.csv"), withHeader(MseSummary.HEADER, priorityMseEvidenceOnly.stream().map(MseSummary::toCsv).toList()));
            write(outputDirectory.resolve("nhi5_mse_exact_category.csv"), withHeader(MseSummary.HEADER, exactMseInclusive.stream().map(MseSummary::toCsv).toList()));
            write(outputDirectory.resolve("nhi5_mse_exact_category_evidence_only.csv"), withHeader(MseSummary.HEADER, exactMseEvidenceOnly.stream().map(MseSummary::toCsv).toList()));
            write(outputDirectory.resolve("nhi5_mse_alternatives.csv"), withHeader(MseAlternative.HEADER, mseAlternatives.stream().map(MseAlternative::toCsv).toList()));
            write(outputDirectory.resolve("nhi5_mse_detail.csv"), withHeader(MseDetail.HEADER, mseDetails.stream().map(MseDetail::toCsv).toList()));
            write(outputDirectory.resolve("nhi5_mse_aggregate_summary.csv"), withHeader(MseAggregateSummary.HEADER, mseAggregates.stream().map(MseAggregateSummary::toCsv).toList()));
            write(outputDirectory.resolve("nhi5_run_summary.txt"), summaryLines(scenarios, baselines, incomplete,
                    numericMatches, numericMismatches, primaryRows, assumedRows, stressRows,
                    priorityMseInclusive, priorityMseEvidenceOnly, exactMseInclusive, exactMseEvidenceOnly,
                    rankedSignals, rankedDimensions, degradedRows, degradedSignalSummaries, degradedDimensionSummaries,
                    incorrectRows, incorrectUnderRows, incorrectOverRows, incorrectSignalSummaries, incorrectDimensionSummaries));
            write(outputDirectory.resolve("nhi5_scenario_level_report.csv"), withHeader(ScenarioAttribution.HEADER, scenarioAttributions.stream().map(ScenarioAttribution::toCsv).toList()));
        } catch (IOException e) {
            throw new IllegalStateException("Could not write NHI5 experiment outputs to " + outputDirectory, e);
        }

        int sensitive = (int) primaryRows.stream().filter(r -> !r.categoryStable()).count();
        int stable = primaryRows.size() - sensitive;
        int assumptionSensitive = (int) assumedRows.stream().filter(r -> !r.categoryStable()).count();
        double avgPriority = averageFound(priorityMseEvidenceOnly);
        double avgExact = averageFound(exactMseEvidenceOnly);
        double avgPriorityInclusive = averageFound(priorityMseInclusive);
        double avgExactInclusive = averageFound(exactMseInclusive);
        return new Nhi5ExperimentSummary(scenarios.size(), baselines.size(), incomplete.size(), numericMatches,
                numericMismatches, primaryRows.size(), sensitive, stable, assumedRows.size(), assumptionSensitive,
                avgPriority, avgExact,
                (int) priorityMseEvidenceOnly.stream().filter(MseSummary::achievable).count(),
                (int) exactMseEvidenceOnly.stream().filter(MseSummary::achievable).count(),
                avgPriorityInclusive, avgExactInclusive,
                (int) exactMseInclusive.stream().filter(MseSummary::achievable).count(),
                degradedRows.size(),
                (int) degradedRows.stream().filter(r -> !r.categoryStable()).count(),
                (int) degradedRows.stream().filter(DegradedEvidenceRow::categoryStable).count(),
                degradedRows.stream().mapToInt(DegradedEvidenceRow::categoryRangeWidth).average().orElse(0.0),
                (int) degradedRows.stream().filter(r -> r.maxDownwardShift() > 0).count(),
                (int) degradedRows.stream().filter(r -> r.maxUpwardShift() > 0).count(),
                incorrectRows.size(), incorrectUnderRows.size(), incorrectOverRows.size(),
                (int) incorrectRows.stream().filter(IncorrectEvidenceRow::categoryChanged).count(),
                (int) incorrectRows.stream().filter(r -> r.outcome().equals("FALSE_REASSURANCE")).count(),
                (int) incorrectRows.stream().filter(r -> r.outcome().equals("UNNECESSARY_ESCALATION")).count(),
                outputDirectory.toAbsolutePath().toString());
    }

    private PerturbationRow runOneSignalRemoval(Baseline baseline, SignalObservation removed) {
        List<SignalObservation> withMissing = replace(baseline.observations(), removed.signal(), SignalObservation.missing(removed.signal()));
        RevisedRiskResult missingResult = calculator.calculate(withMissing);
        TreeSet<String> possible = new TreeSet<>(Comparator.comparingInt(DecisionMatrix::severity));
        for (int anchor : DecisionMatrix.anchors()) {
            SignalObservation counterfactual = new SignalObservation(removed.signal(), (double) anchor,
                    SignalStatus.SCENARIO_SUPPORTED, "Counterfactual anchor used only to bound the effect of the missing signal.", removed.provenance());
            RevisedRiskResult atAnchor = calculator.calculate(replace(baseline.observations(), removed.signal(), counterfactual));
            possible.add(atAnchor.matrixCategory());
        }
        String minCategory = possible.first();
        String maxCategory = possible.last();
        String baselineCategory = baseline.result().matrixCategory();
        int baseRank = DecisionMatrix.severity(baselineCategory);
        int minShift = baseRank - DecisionMatrix.severity(minCategory);
        int maxShift = DecisionMatrix.severity(maxCategory) - baseRank;
        return new PerturbationRow(baseline.scenario(), removed, baseline.result(), missingResult,
                String.join(" | ", possible), minCategory, maxCategory, possible.size() == 1,
                Math.max(0, minShift), Math.max(0, maxShift));
    }

    /**
     * One-at-a-time degraded-evidence treatment. The nominal source score is retained for traceability,
     * while its plausible value is widened by one adjacent NHI5 anchor in either direction (±25).
     */
    private DegradedEvidenceRow runOneSignalDegradation(Baseline baseline, SignalObservation source) {
        if (source.status() != SignalStatus.SCENARIO_SUPPORTED || source.score() == null) {
            throw new IllegalArgumentException("Degradation requires a scored SCENARIO_SUPPORTED signal");
        }
        SignalScoreRange range = SignalScoreRange.oneAnchorAround(source.score());
        SignalObservation degraded = new SignalObservation(source.signal(), source.score(), SignalStatus.DEGRADED,
                "Controlled one-anchor degradation: nominal score retained, plausible score widened by ±25 points.",
                source.provenance());
        RevisedRiskResult result = calculator.calculate(
                replace(baseline.observations(), source.signal(), degraded),
                Map.of(source.signal(), range));
        String base = baseline.result().matrixCategory();
        int baseSeverity = DecisionMatrix.severity(base);
        int minSeverity = DecisionMatrix.severity(result.possibleCategoryMin());
        int maxSeverity = DecisionMatrix.severity(result.possibleCategoryMax());
        return new DegradedEvidenceRow(baseline.scenario().scenarioId(), baseline.scenario().title(),
                baseline.scenario().expectedAction(), source.signal().id(), source.signal().displayName(),
                source.signal().parent().name(), source.score().intValue(), range.lower(), range.upper(),
                base, result.matrixCategory(), result.finalAction(), result.possibleCategoryMin(),
                result.possibleCategoryMax(), baseSeverity >= minSeverity && baseSeverity <= maxSeverity,
                result.possibleCategoryMin().equals(result.possibleCategoryMax()),
                Math.max(0, baseSeverity - minSeverity), Math.max(0, maxSeverity - baseSeverity),
                source.rationale(), source.provenance());
    }

    /**
     * Controlled one-anchor corruption experiment. The true scenario-supported score is
     * changed by one adjacent anchor and marked INCORRECT_UNDETECTED so the consuming
     * decision engine accepts the wrong point estimate. This models an error that has
     * not been detected by upstream evidence-quality controls.
     */
    private IncorrectEvidenceRow runOneSignalIncorrect(Baseline baseline, SignalObservation source,
                                                        int incorrectScore, String direction) {
        int trueScore = source.score().intValue();
        if (direction.equals("UNDER_REPORT") && incorrectScore != trueScore - 25)
            throw new IllegalArgumentException("Under-reporting must lower the score by one anchor");
        if (direction.equals("OVER_REPORT") && incorrectScore != trueScore + 25)
            throw new IllegalArgumentException("Over-reporting must raise the score by one anchor");
        SignalObservation incorrect = new SignalObservation(source.signal(), (double) incorrectScore,
                SignalStatus.INCORRECT_UNDETECTED,
                "Controlled one-anchor " + direction.toLowerCase(Locale.ROOT)
                        + ": an incorrect value is consumed as a point estimate because the error is not detected.",
                "Researcher-controlled perturbation; ground-truth value retained in experiment record");
        RevisedRiskResult result = calculator.calculate(replace(baseline.observations(), source.signal(), incorrect));
        int severityShift = DecisionMatrix.severity(result.matrixCategory())
                - DecisionMatrix.severity(baseline.result().matrixCategory());
        String outcome;
        if (direction.equals("UNDER_REPORT") && severityShift < 0) outcome = "FALSE_REASSURANCE";
        else if (direction.equals("OVER_REPORT") && severityShift > 0) outcome = "UNNECESSARY_ESCALATION";
        else if (severityShift == 0) outcome = "NO_CATEGORY_CHANGE";
        else outcome = "OPPOSITE_DIRECTION_SHIFT_REVIEW";
        return new IncorrectEvidenceRow(baseline.scenario().scenarioId(), baseline.scenario().title(),
                baseline.scenario().expectedAction(), source.signal().id(), source.signal().displayName(),
                source.signal().parent().name(), direction, trueScore, incorrectScore,
                baseline.result().matrixCategory(), result.matrixCategory(), result.finalAction(),
                severityShift, severityShift != 0, outcome, SignalStatus.INCORRECT_UNDETECTED.name(),
                source.rationale(), source.provenance());
    }

    private AssumptionStressRow runAssumedNormalStress(Baseline baseline) {
        List<SignalObservation> stressed = baseline.observations().stream()
                .map(o -> o.status() == SignalStatus.ASSUMED_NORMAL ? SignalObservation.missing(o.signal()) : o)
                .toList();
        RevisedRiskResult result = calculator.calculate(stressed);
        return new AssumptionStressRow(baseline.scenario().scenarioId(), baseline.scenario().title(),
                baseline.result().matrixCategory(), baseline.result().scenarioSupportedSignals(),
                baseline.result().assumedNormalSignals(), result.possibleCategoryMin(), result.possibleCategoryMax(),
                result.possibleCategoryMin().equals(result.possibleCategoryMax()), joinSignalIds(result.uncertainSignals()));
    }

    private MseSearchResult findMse(Baseline baseline, Predicate<RevisedRiskResult> acceptance,
                                    boolean allowAssumedNormal) {
        List<SignalObservation> eligible = baseline.observations().stream()
                .filter(o -> o.status() == SignalStatus.SCENARIO_SUPPORTED
                        || (allowAssumedNormal && o.status() == SignalStatus.ASSUMED_NORMAL))
                .toList();
        for (int retainedCount = 0; retainedCount <= eligible.size(); retainedCount++) {
            List<List<SignalDefinition>> matches = new ArrayList<>();
            enumerateCombinations(eligible, retainedCount, 0, new ArrayList<>(), selected -> {
                Set<SignalDefinition> retained = Set.copyOf(selected);
                List<SignalObservation> subset = baseline.observations().stream()
                        .map(o -> {
                            if (o.status() == SignalStatus.NOT_APPLICABLE) return o;
                            if (retained.contains(o.signal())) return o;
                            return SignalObservation.missing(o.signal());
                        }).toList();
                RevisedRiskResult candidate = calculator.calculate(subset);
                if (acceptance.test(candidate)) matches.add(List.copyOf(selected));
            });
            if (!matches.isEmpty()) return new MseSearchResult(retainedCount, matches, eligible.size());
        }
        return new MseSearchResult(-1, List.of(), eligible.size());
    }

    private static void enumerateCombinations(List<SignalObservation> eligible, int remaining, int start,
                                              List<SignalDefinition> selected,
                                              java.util.function.Consumer<List<SignalDefinition>> consumer) {
        if (remaining == 0) { consumer.accept(selected); return; }
        for (int i = start; i <= eligible.size() - remaining; i++) {
            selected.add(eligible.get(i).signal());
            enumerateCombinations(eligible, remaining - 1, i + 1, selected, consumer);
            selected.remove(selected.size() - 1);
        }
    }

    private static MseSummary toMseSummary(Baseline baseline, MseSearchResult search, String type) {
        if (search.minimumSets().isEmpty()) {
            return new MseSummary(baseline.scenario().scenarioId(), baseline.scenario().title(),
                    baseline.scenario().expectedAction(), baseline.result().matrixCategory(), search.eligibleSignals(),
                    -1, 0, 0, 0, "NOT_ACHIEVABLE_WITH_ALLOWED_INPUTS", type, false);
        }
        boolean allowAssumedNormal = type.endsWith("ASSUMPTION_INCLUSIVE");
        List<SignalObservation> eligible = baseline.observations().stream()
                .filter(o -> o.status() == SignalStatus.SCENARIO_SUPPORTED
                        || (allowAssumedNormal && o.status() == SignalStatus.ASSUMED_NORMAL)).toList();
        Set<SignalDefinition> canonical = Set.copyOf(search.minimumSets().getFirst());
        int supported = (int) eligible.stream().filter(o -> canonical.contains(o.signal()) && o.status() == SignalStatus.SCENARIO_SUPPORTED).count();
        int assumed = (int) eligible.stream().filter(o -> canonical.contains(o.signal()) && o.status() == SignalStatus.ASSUMED_NORMAL).count();
        String set = eligible.stream().filter(o -> canonical.contains(o.signal()))
                .map(o -> o.signal().id() + " (" + o.score().intValue() + "; " + o.status() + ")")
                .collect(Collectors.joining("; "));
        return new MseSummary(baseline.scenario().scenarioId(), baseline.scenario().title(),
                baseline.scenario().expectedAction(), baseline.result().matrixCategory(), eligible.size(),
                search.minimumSignals(), search.minimumSets().size(), supported, assumed, set, type, true);
    }

    private static void addMseRows(Baseline baseline, MseSearchResult search, String type,
                                   List<MseAlternative> alternatives, List<MseDetail> details) {
        if (search.minimumSets().isEmpty()) return;
        List<SignalObservation> eligible = baseline.observations().stream()
                .filter(o -> o.status() == SignalStatus.SCENARIO_SUPPORTED || o.status() == SignalStatus.ASSUMED_NORMAL).toList();
        for (int i = 0; i < search.minimumSets().size(); i++) {
            List<SignalDefinition> set = search.minimumSets().get(i);
            String ids = set.stream().map(SignalDefinition::id).collect(Collectors.joining("; "));
            alternatives.add(new MseAlternative(baseline.scenario().scenarioId(), type, i + 1,
                    search.minimumSets().size(), ids));
            if (i == 0) {
                for (SignalObservation o : eligible) {
                    if (set.contains(o.signal())) details.add(new MseDetail(baseline.scenario().scenarioId(), type,
                            o.signal().id(), o.signal().parent().name(), o.score(), o.status().name(), o.rationale(), o.provenance()));
                }
            }
        }
    }

    private static List<DegradedSignalSummary> summarizeDegradedBySignal(List<DegradedEvidenceRow> rows) {
        List<DegradedSignalSummary> summaries = new ArrayList<>();
        for (SignalDefinition signal : SignalDefinition.values()) {
            List<DegradedEvidenceRow> matches = rows.stream().filter(r -> r.signalId().equals(signal.id())).toList();
            if (matches.isEmpty()) continue;
            long sensitive = matches.stream().filter(r -> !r.categoryStable()).count();
            summaries.add(new DegradedSignalSummary(0, signal.id(), signal.displayName(), matches.size(), (int) sensitive,
                    percent(sensitive, matches.size()), fmt(matches.stream().mapToInt(DegradedEvidenceRow::categoryRangeWidth).average().orElse(0)),
                    matches.stream().mapToInt(DegradedEvidenceRow::categoryRangeWidth).max().orElse(0),
                    (int) matches.stream().filter(r -> r.maxDownwardShift() > 0).count(),
                    (int) matches.stream().filter(r -> r.maxUpwardShift() > 0).count(),
                    matches.stream().filter(r -> !r.categoryStable()).map(DegradedEvidenceRow::scenarioId).distinct().sorted().collect(Collectors.joining("; "))));
        }
        List<DegradedSignalSummary> ranked = summaries.stream()
                .sorted(Comparator.comparingInt(DegradedSignalSummary::categorySensitiveScenarios).reversed()
                        .thenComparing(Comparator.comparingDouble(DegradedSignalSummary::sensitivityRate).reversed())
                        .thenComparing(Comparator.comparingDouble(DegradedSignalSummary::averageCategoryRangeWidth).reversed())
                        .thenComparing(Comparator.comparingInt(DegradedSignalSummary::scenariosTested).reversed())
                        .thenComparing(DegradedSignalSummary::signalId)).toList();
        List<DegradedSignalSummary> withRanks = new ArrayList<>();
        for (int i = 0; i < ranked.size(); i++) withRanks.add(ranked.get(i).withRank(i + 1));
        return List.copyOf(withRanks);
    }

    private static List<DegradedDimensionSummary> summarizeDegradedByDimension(List<DegradedEvidenceRow> rows) {
        List<DegradedDimensionSummary> summaries = new ArrayList<>();
        for (ParentDimension dimension : ParentDimension.values()) {
            List<DegradedEvidenceRow> matches = rows.stream().filter(r -> r.dimension().equals(dimension.name())).toList();
            if (matches.isEmpty()) continue;
            long sensitive = matches.stream().filter(r -> !r.categoryStable()).count();
            summaries.add(new DegradedDimensionSummary(0, dimension.name(), matches.size(), (int) sensitive,
                    percent(sensitive, matches.size()), fmt(matches.stream().mapToInt(DegradedEvidenceRow::categoryRangeWidth).average().orElse(0)),
                    matches.stream().mapToInt(DegradedEvidenceRow::categoryRangeWidth).max().orElse(0),
                    (int) matches.stream().filter(r -> r.maxDownwardShift() > 0).count(),
                    (int) matches.stream().filter(r -> r.maxUpwardShift() > 0).count(),
                    matches.stream().filter(r -> !r.categoryStable()).map(DegradedEvidenceRow::scenarioId).distinct().sorted().collect(Collectors.joining("; "))));
        }
        List<DegradedDimensionSummary> ranked = summaries.stream()
                .sorted(Comparator.comparingInt(DegradedDimensionSummary::categorySensitiveScenarios).reversed()
                        .thenComparing(Comparator.comparingDouble(DegradedDimensionSummary::sensitivityRate).reversed())
                        .thenComparing(Comparator.comparingDouble(DegradedDimensionSummary::averageCategoryRangeWidth).reversed())
                        .thenComparing(DegradedDimensionSummary::dimension)).toList();
        List<DegradedDimensionSummary> withRanks = new ArrayList<>();
        for (int i = 0; i < ranked.size(); i++) withRanks.add(ranked.get(i).withRank(i + 1));
        return List.copyOf(withRanks);
    }

    private static List<DegradedScenarioSummary> summarizeDegradedByScenario(List<Baseline> baselines,
                                                                               List<DegradedEvidenceRow> rows) {
        List<DegradedScenarioSummary> summaries = new ArrayList<>();
        for (Baseline baseline : baselines) {
            List<DegradedEvidenceRow> matches = rows.stream()
                    .filter(r -> r.scenarioId().equals(baseline.scenario().scenarioId())).toList();
            List<DegradedEvidenceRow> sensitive = matches.stream().filter(r -> !r.categoryStable())
                    .sorted(Comparator.comparingInt(DegradedEvidenceRow::categoryRangeWidth).reversed()
                            .thenComparing(DegradedEvidenceRow::signalId)).toList();
            int maxWidth = matches.stream().mapToInt(DegradedEvidenceRow::categoryRangeWidth).max().orElse(0);
            summaries.add(new DegradedScenarioSummary(baseline.scenario().scenarioId(), baseline.scenario().title(),
                    baseline.result().matrixCategory(), matches.size(), sensitive.size(), percent(sensitive.size(), matches.size()),
                    sensitive.stream().map(DegradedEvidenceRow::signalId).collect(Collectors.joining("; ")),
                    maxWidth, matches.stream().filter(r -> r.categoryRangeWidth() == maxWidth && maxWidth > 0)
                    .map(DegradedEvidenceRow::signalId).collect(Collectors.joining("; ")),
                    matches.stream().filter(r -> r.maxDownwardShift() > 0).map(DegradedEvidenceRow::signalId).collect(Collectors.joining("; ")),
                    matches.stream().filter(r -> r.maxUpwardShift() > 0).map(DegradedEvidenceRow::signalId).collect(Collectors.joining("; "))));
        }
        return List.copyOf(summaries);
    }

    private static List<IncorrectSignalSummary> summarizeIncorrectBySignal(List<IncorrectEvidenceRow> rows) {
        List<IncorrectSignalSummary> summaries = new ArrayList<>();
        for (SignalDefinition signal : SignalDefinition.values()) {
            List<IncorrectEvidenceRow> matches = rows.stream().filter(r -> r.signalId().equals(signal.id())).toList();
            if (matches.isEmpty()) continue;
            int changed = (int) matches.stream().filter(IncorrectEvidenceRow::categoryChanged).count();
            summaries.add(new IncorrectSignalSummary(0, signal.id(), signal.displayName(), matches.size(), changed,
                    percent(changed, matches.size()),
                    (int) matches.stream().filter(r -> r.outcome().equals("FALSE_REASSURANCE")).count(),
                    (int) matches.stream().filter(r -> r.outcome().equals("UNNECESSARY_ESCALATION")).count(),
                    matches.stream().filter(IncorrectEvidenceRow::categoryChanged).map(IncorrectEvidenceRow::scenarioId)
                            .distinct().sorted().collect(Collectors.joining("; "))));
        }
        List<IncorrectSignalSummary> sorted = summaries.stream()
                .sorted(Comparator.comparingInt(IncorrectSignalSummary::categoryChangedRuns).reversed()
                        .thenComparing(Comparator.comparingDouble(IncorrectSignalSummary::sensitivityRate).reversed())
                        .thenComparing(Comparator.comparingInt(IncorrectSignalSummary::runsTested).reversed())
                        .thenComparing(IncorrectSignalSummary::signalId)).toList();
        List<IncorrectSignalSummary> ranked = new ArrayList<>();
        for (int i = 0; i < sorted.size(); i++) ranked.add(sorted.get(i).withRank(i + 1));
        return List.copyOf(ranked);
    }

    private static List<IncorrectDimensionSummary> summarizeIncorrectByDimension(List<IncorrectEvidenceRow> rows) {
        List<IncorrectDimensionSummary> summaries = new ArrayList<>();
        for (ParentDimension dimension : ParentDimension.values()) {
            List<IncorrectEvidenceRow> matches = rows.stream().filter(r -> r.dimension().equals(dimension.name())).toList();
            if (matches.isEmpty()) continue;
            int changed = (int) matches.stream().filter(IncorrectEvidenceRow::categoryChanged).count();
            summaries.add(new IncorrectDimensionSummary(0, dimension.name(), matches.size(), changed,
                    percent(changed, matches.size()),
                    (int) matches.stream().filter(r -> r.outcome().equals("FALSE_REASSURANCE")).count(),
                    (int) matches.stream().filter(r -> r.outcome().equals("UNNECESSARY_ESCALATION")).count(),
                    matches.stream().filter(IncorrectEvidenceRow::categoryChanged).map(IncorrectEvidenceRow::scenarioId)
                            .distinct().sorted().collect(Collectors.joining("; "))));
        }
        List<IncorrectDimensionSummary> sorted = summaries.stream()
                .sorted(Comparator.comparingInt(IncorrectDimensionSummary::categoryChangedRuns).reversed()
                        .thenComparing(Comparator.comparingDouble(IncorrectDimensionSummary::sensitivityRate).reversed())
                        .thenComparing(IncorrectDimensionSummary::dimension)).toList();
        List<IncorrectDimensionSummary> ranked = new ArrayList<>();
        for (int i = 0; i < sorted.size(); i++) ranked.add(sorted.get(i).withRank(i + 1));
        return List.copyOf(ranked);
    }

    private static List<IncorrectScenarioSummary> summarizeIncorrectByScenario(List<Baseline> baselines,
                                                                                 List<IncorrectEvidenceRow> rows) {
        List<IncorrectScenarioSummary> summaries = new ArrayList<>();
        for (Baseline baseline : baselines) {
            List<IncorrectEvidenceRow> matches = rows.stream()
                    .filter(r -> r.scenarioId().equals(baseline.scenario().scenarioId())).toList();
            List<IncorrectEvidenceRow> falseReassurance = matches.stream()
                    .filter(r -> r.outcome().equals("FALSE_REASSURANCE")).toList();
            List<IncorrectEvidenceRow> overEscalation = matches.stream()
                    .filter(r -> r.outcome().equals("UNNECESSARY_ESCALATION")).toList();
            int changed = (int) matches.stream().filter(IncorrectEvidenceRow::categoryChanged).count();
            summaries.add(new IncorrectScenarioSummary(baseline.scenario().scenarioId(), baseline.scenario().title(),
                    baseline.result().matrixCategory(), matches.size(), changed, percent(changed, matches.size()),
                    falseReassurance.stream().map(IncorrectEvidenceRow::signalId).distinct().sorted().collect(Collectors.joining("; ")),
                    overEscalation.stream().map(IncorrectEvidenceRow::signalId).distinct().sorted().collect(Collectors.joining("; ")),
                    matches.stream().mapToInt(r -> Math.abs(r.severityShift())).max().orElse(0)));
        }
        return List.copyOf(summaries);
    }

    private static List<String> incorrectSummaryLines(List<IncorrectEvidenceRow> all,
                                                       List<IncorrectEvidenceRow> under,
                                                       List<IncorrectEvidenceRow> over,
                                                       List<IncorrectSignalSummary> signals,
                                                       List<IncorrectDimensionSummary> dimensions) {
        long changed = all.stream().filter(IncorrectEvidenceRow::categoryChanged).count();
        long falseReassurance = all.stream().filter(r -> r.outcome().equals("FALSE_REASSURANCE")).count();
        long overEscalation = all.stream().filter(r -> r.outcome().equals("UNNECESSARY_ESCALATION")).count();
        String topSignal = signals.isEmpty() ? "NONE" : signals.getFirst().signalId() + " ("
                + signals.getFirst().categoryChangedRuns() + "/" + signals.getFirst().runsTested() + ", "
                + signals.getFirst().sensitivityRateLabel() + ")";
        String topDimension = dimensions.isEmpty() ? "NONE" : dimensions.getFirst().dimension() + " ("
                + dimensions.getFirst().categoryChangedRuns() + "/" + dimensions.getFirst().runsTested() + ", "
                + dimensions.getFirst().sensitivityRateLabel() + ")";
        return List.of("NHI5 INCORRECT-EVIDENCE EXPERIMENT SUMMARY",
                "Treatment: one-at-a-time substitution of one adjacent 25-point anchor.",
                "Interpretation: wrong values are marked INCORRECT_UNDETECTED and consumed as numeric point estimates.",
                "Under-reporting runs: " + under.size(),
                "Over-reporting runs: " + over.size(),
                "Total incorrect-evidence perturbation runs: " + all.size(),
                "Runs with a changed matrix category: " + changed + " (" + percent(changed, all.size()) + ")",
                "False-reassurance outcomes (under-reporting produced a lower category): " + falseReassurance,
                "Unnecessary-escalation outcomes (over-reporting produced a higher category): " + overEscalation,
                "No-category-change runs: " + (all.size() - changed),
                "Most decision-sensitive signal: " + topSignal,
                "Most decision-sensitive parent dimension: " + topDimension,
                "All perturbations are one-signal-at-a-time; all other signals remain at baseline values.",
                "The one-anchor corruption magnitude is a researcher-defined controlled treatment, not an empirical error distribution.",
                "These results model an error not detected by the consuming decision system. If incorrect evidence is detected and flagged, the current INCORRECT status remains uncertain and routes to INVESTIGATE — EVIDENCE_GAP.");
    }

    private static List<String> degradedSummaryLines(List<DegradedEvidenceRow> rows,
                                                       List<DegradedSignalSummary> signals,
                                                       List<DegradedDimensionSummary> dimensions) {
        long sensitive = rows.stream().filter(r -> !r.categoryStable()).count();
        long downward = rows.stream().filter(r -> r.maxDownwardShift() > 0).count();
        long upward = rows.stream().filter(r -> r.maxUpwardShift() > 0).count();
        String leadingSignal = signals.isEmpty() ? "NONE" : signals.getFirst().signalId() + " ("
                + signals.getFirst().categorySensitiveScenarios() + "/" + signals.getFirst().scenariosTested()
                + ", " + signals.getFirst().sensitivityRateLabel() + ")";
        String leadingDimension = dimensions.isEmpty() ? "NONE" : dimensions.getFirst().dimension() + " ("
                + dimensions.getFirst().categorySensitiveScenarios() + "/" + dimensions.getFirst().scenariosTested()
                + ", " + dimensions.getFirst().sensitivityRateLabel() + ")";
        return List.of("NHI5 DEGRADED-EVIDENCE EXPERIMENT SUMMARY",
                "Treatment: one-at-a-time, one-anchor uncertainty (nominal score ±25; bounded to 0..100).",
                "Eligible SCENARIO_SUPPORTED signal degradations: " + rows.size(),
                "Category-sensitive degradation runs: " + sensitive,
                "Category-stable degradation runs: " + (rows.size() - sensitive),
                "Category-sensitive degradation rate: " + percent(sensitive, rows.size()),
                "Runs with a possible category downgrade: " + downward,
                "Runs with a possible category escalation: " + upward,
                "Average possible category range width: " + fmt(rows.stream().mapToInt(DegradedEvidenceRow::categoryRangeWidth).average().orElse(0)),
                "Maximum possible category range width: " + rows.stream().mapToInt(DegradedEvidenceRow::categoryRangeWidth).max().orElse(0),
                "Most sensitive signal: " + leadingSignal,
                "Most sensitive parent dimension: " + leadingDimension,
                "S02 is excluded from this perturbation cohort because it already has a pre-existing missing-evidence gap.",
                "A DEGRADED input remains non-complete and retains the separate INVESTIGATE — EVIDENCE_GAP action.",
                "The ±25 interval is a controlled one-anchor sensitivity assumption, not an empirical error distribution.");
    }

    private static List<DimensionSummary> summarizeByDimension(List<PerturbationRow> primary, List<PerturbationRow> assumed) {
        List<DimensionSummary> results = new ArrayList<>();
        for (ParentDimension dimension : ParentDimension.values()) {
            List<PerturbationRow> p = primary.stream().filter(r -> r.removed().signal().parent() == dimension).toList();
            List<PerturbationRow> a = assumed.stream().filter(r -> r.removed().signal().parent() == dimension).toList();
            results.add(new DimensionSummary(dimension.name(), p.size(), countStable(p), p.size() - countStable(p),
                    countUpward(p), countDownward(p), a.size(), a.size() - countStable(a),
                    averageRangeWidth(p), maxRangeWidth(p), affectedScenarioIds(p), 0));
        }
        return results;
    }

    private static List<SignalSummary> summarizeBySignal(List<PerturbationRow> primary, List<PerturbationRow> assumed) {
        List<SignalSummary> results = new ArrayList<>();
        for (SignalDefinition signal : SignalDefinition.values()) {
            List<PerturbationRow> p = primary.stream().filter(r -> r.removed().signal() == signal).toList();
            List<PerturbationRow> a = assumed.stream().filter(r -> r.removed().signal() == signal).toList();
            if (!p.isEmpty() || !a.isEmpty()) results.add(new SignalSummary(signal.id(), signal.displayName(), p.size(),
                    p.size() - countStable(p), countStable(p), a.size(), a.size() - countStable(a),
                    countDownward(p), countUpward(p), averageRangeWidth(p), maxRangeWidth(p), affectedScenarioIds(p), 0));
        }
        return results;
    }

    private static List<SignalSummary> rankSignals(List<SignalSummary> summaries, List<PerturbationRow> rows) {
        List<SignalSummary> sorted = summaries.stream().filter(s -> s.primaryRuns() > 0)
                .sorted(Comparator.comparingLong(SignalSummary::sensitiveRuns).reversed()
                        .thenComparing(Comparator.comparingDouble(SignalSummary::sensitivityRate).reversed())
                        .thenComparing(Comparator.comparingDouble(SignalSummary::averageCategoryRangeWidth).reversed())
                        .thenComparing(Comparator.comparingInt(SignalSummary::primaryRuns).reversed())
                        .thenComparing(SignalSummary::signalId))
                .toList();
        List<SignalSummary> ranked = new ArrayList<>();
        for (int i = 0; i < sorted.size(); i++) ranked.add(sorted.get(i).withRank(i + 1));
        return ranked;
    }

    private static int compareSignalRank(SignalSummary a, SignalSummary b) {
        int c = Double.compare(b.sensitivityRate(), a.sensitivityRate());
        if (c != 0) return c;
        c = Double.compare(b.averageCategoryRangeWidth(), a.averageCategoryRangeWidth());
        if (c != 0) return c;
        c = Integer.compare(b.primaryRuns(), a.primaryRuns());
        if (c != 0) return c;
        return a.signalId().compareTo(b.signalId());
    }

    private static List<DimensionSummary> rankDimensions(List<DimensionSummary> summaries, List<PerturbationRow> rows) {
        List<DimensionSummary> sorted = summaries.stream().filter(s -> s.primaryRuns() > 0)
                .sorted(Comparator.comparingLong(DimensionSummary::sensitiveRuns).reversed()
                        .thenComparing(Comparator.comparingDouble(DimensionSummary::sensitivityRate).reversed())
                        .thenComparing(Comparator.comparingDouble(DimensionSummary::averageCategoryRangeWidth).reversed())
                        .thenComparing(DimensionSummary::dimension))
                .toList();
        List<DimensionSummary> ranked = new ArrayList<>();
        for (int i = 0; i < sorted.size(); i++) ranked.add(sorted.get(i).withRank(i + 1));
        return ranked;
    }

    private static List<ScenarioAttribution> summarizeByScenario(List<Baseline> baselines,
                                                                  List<PerturbationRow> primary,
                                                                  List<MseSummary> priorityInclusive,
                                                                  List<MseSummary> priorityEvidence,
                                                                  List<MseSummary> exactInclusive,
                                                                  List<MseSummary> exactEvidence) {
        List<ScenarioAttribution> results = new ArrayList<>();
        for (Baseline baseline : baselines) {
            List<PerturbationRow> rows = primary.stream()
                    .filter(r -> r.scenario().scenarioId().equals(baseline.scenario().scenarioId())).toList();
            List<PerturbationRow> sensitive = rows.stream().filter(r -> !r.categoryStable())
                    .sorted(Comparator.comparingInt(PerturbationRow::categoryRangeWidth).reversed()
                            .thenComparing(r -> r.removed().signal().id())).toList();
            String sensitiveFactors = sensitive.stream().map(r -> r.removed().signal().id()).distinct()
                    .collect(Collectors.joining("; "));
            int widest = rows.stream().mapToInt(PerturbationRow::categoryRangeWidth).max().orElse(0);
            String widestFactors = rows.stream().filter(r -> r.categoryRangeWidth() == widest && widest > 0)
                    .map(r -> r.removed().signal().id()).distinct().collect(Collectors.joining("; "));
            String downgradeFactors = rows.stream().filter(r -> r.maxDownwardShift() > 0)
                    .sorted(Comparator.comparingInt(PerturbationRow::maxDownwardShift).reversed())
                    .map(r -> r.removed().signal().id()).distinct().collect(Collectors.joining("; "));
            String escalationFactors = rows.stream().filter(r -> r.maxUpwardShift() > 0)
                    .sorted(Comparator.comparingInt(PerturbationRow::maxUpwardShift).reversed())
                    .map(r -> r.removed().signal().id()).distinct().collect(Collectors.joining("; "));
            MseSummary priority = priorityEvidence.stream().filter(m -> m.scenarioId().equals(baseline.scenario().scenarioId())).findFirst().orElseThrow();
            MseSummary exact = exactEvidence.stream().filter(m -> m.scenarioId().equals(baseline.scenario().scenarioId())).findFirst().orElseThrow();
            MseSummary priorityAll = priorityInclusive.stream().filter(m -> m.scenarioId().equals(baseline.scenario().scenarioId())).findFirst().orElseThrow();
            MseSummary exactAll = exactInclusive.stream().filter(m -> m.scenarioId().equals(baseline.scenario().scenarioId())).findFirst().orElseThrow();
            results.add(new ScenarioAttribution(baseline.scenario().scenarioId(), baseline.scenario().title(),
                    baseline.scenario().expectedAction(), baseline.result().matrixCategory(), rows.size(),
                    (int) sensitive.size(), percent(sensitive.size(), rows.size()), sensitiveFactors,
                    widest, widestFactors, downgradeFactors, escalationFactors,
                    priorityAll.achievable(), priorityAll.minimumSignals(), priorityAll.canonicalSet(),
                    priority.achievable(), priority.minimumSignals(), priority.canonicalSet(),
                    exactAll.achievable(), exactAll.minimumSignals(), exactAll.canonicalSet(),
                    exact.achievable(), exact.minimumSignals(), exact.canonicalSet()));
        }
        return results;
    }

    private static MseAggregateSummary aggregateMse(String type, List<MseSummary> rows) {
        List<Integer> found = rows.stream().filter(MseSummary::achievable).map(MseSummary::minimumSignals).sorted().toList();
        double average = found.stream().mapToInt(Integer::intValue).average().orElse(0);
        double median = found.isEmpty() ? 0 : found.size() % 2 == 1
                ? found.get(found.size() / 2)
                : (found.get(found.size() / 2 - 1) + found.get(found.size() / 2)) / 2.0;
        return new MseAggregateSummary(type, rows.size(), found.size(), rows.size() - found.size(),
                fmt(average), fmt(median), found.isEmpty() ? "" : String.valueOf(found.getFirst()),
                found.isEmpty() ? "" : String.valueOf(found.getLast()));
    }

    private static long countStable(List<PerturbationRow> rows) { return rows.stream().filter(PerturbationRow::categoryStable).count(); }
    private static long countUpward(List<PerturbationRow> rows) { return rows.stream().filter(r -> r.maxUpwardShift() > 0).count(); }
    private static long countDownward(List<PerturbationRow> rows) { return rows.stream().filter(r -> r.maxDownwardShift() > 0).count(); }
    private static int rangeWidth(PerturbationRow row) { return row.categoryRangeWidth(); }
    private static double averageRangeWidth(List<PerturbationRow> rows) { return rows.stream().mapToInt(Nhi5ExperimentRunner::rangeWidth).average().orElse(0); }
    private static int maxRangeWidth(List<PerturbationRow> rows) { return rows.stream().mapToInt(Nhi5ExperimentRunner::rangeWidth).max().orElse(0); }
    private static String affectedScenarioIds(List<PerturbationRow> rows) {
        return rows.stream().filter(r -> !r.categoryStable()).map(r -> r.scenario().scenarioId()).distinct()
                .sorted().collect(Collectors.joining("; "));
    }
    private static double averageFound(List<MseSummary> rows) {
        return rows.stream().filter(MseSummary::achievable).mapToInt(MseSummary::minimumSignals).average().orElse(0);
    }

    private static List<SignalObservation> replace(List<SignalObservation> original, SignalDefinition target, SignalObservation replacement) {
        return original.stream().map(o -> o.signal() == target ? replacement : o).toList();
    }

    private static String signalRating(int score) {
        return switch (score) {
            case 0 -> "LOW"; case 25 -> "MONITOR_REMEDIATE"; case 50 -> "INVESTIGATE";
            case 75 -> "HIGH"; case 100 -> "CRITICAL";
            default -> throw new IllegalArgumentException("Invalid signal anchor: " + score);
        };
    }

    private static String value(Integer value) { return value == null ? "" : value.toString(); }
    private static String joinSignalIds(Collection<SignalDefinition> signals) {
        return signals.stream().sorted(Comparator.comparing(SignalDefinition::id)).map(SignalDefinition::id).collect(Collectors.joining(";"));
    }

    private static List<String> withHeader(String header, List<String> rows) {
        List<String> lines = new ArrayList<>(rows.size() + 1);
        lines.add(header);
        lines.addAll(rows);
        return lines;
    }

    private static void write(Path path, List<String> lines) throws IOException {
        Files.write(path, lines, StandardCharsets.UTF_8);
    }

    private static List<String> summaryLines(List<Nhi5Scenario> scenarios, List<Baseline> baselines,
                                             List<Nhi5Scenario> incomplete, int matches, int mismatches,
                                             List<PerturbationRow> primary, List<PerturbationRow> assumed,
                                             List<AssumptionStressRow> stress,
                                             List<MseSummary> priorityInclusive,
                                             List<MseSummary> priorityEvidence,
                                             List<MseSummary> exactInclusive,
                                             List<MseSummary> exactEvidence,
                                             List<SignalSummary> rankedSignals,
                                             List<DimensionSummary> rankedDimensions,
                                             List<DegradedEvidenceRow> degradedRows,
                                             List<DegradedSignalSummary> degradedSignals,
                                             List<DegradedDimensionSummary> degradedDimensions,
                                             List<IncorrectEvidenceRow> incorrectRows,
                                             List<IncorrectEvidenceRow> incorrectUnderRows,
                                             List<IncorrectEvidenceRow> incorrectOverRows,
                                             List<IncorrectSignalSummary> incorrectSignals,
                                             List<IncorrectDimensionSummary> incorrectDimensions) {
        long sensitive = primary.stream().filter(r -> !r.categoryStable()).count();
        long stable = primary.size() - sensitive;
        long assumedSensitive = assumed.stream().filter(r -> !r.categoryStable()).count();
        double priorityAverage = averageFound(priorityEvidence);
        double exactAverage = averageFound(exactEvidence);
        long priorityEvidenceNotAchievable = priorityEvidence.stream().filter(m -> !m.achievable()).count();
        long exactEvidenceNotAchievable = exactEvidence.stream().filter(m -> !m.achievable()).count();
        long stressStable = stress.stream().filter(AssumptionStressRow::categoryStable).count();
        String leadingSignal = rankedSignals.isEmpty() ? "NONE" : rankedSignals.getFirst().signalId()
                + " (" + rankedSignals.getFirst().sensitiveRuns() + "/" + rankedSignals.getFirst().primaryRuns()
                + ", " + percent(rankedSignals.getFirst().sensitiveRuns(), rankedSignals.getFirst().primaryRuns()) + ")";
        String leadingDimension = rankedDimensions.isEmpty() ? "NONE" : rankedDimensions.getFirst().dimension()
                + " (" + rankedDimensions.getFirst().sensitiveRuns() + "/" + rankedDimensions.getFirst().primaryRuns()
                + ", " + percent(rankedDimensions.getFirst().sensitiveRuns(), rankedDimensions.getFirst().primaryRuns()) + ")";
        long degradedSensitive = degradedRows.stream().filter(r -> !r.categoryStable()).count();
        return List.of(
                "NHI5 JAVA EXPERIMENT RUN SUMMARY",
                "Dataset scenarios: " + scenarios.size(),
                "Numeric complete-evidence scenarios: " + baselines.size(),
                "Pre-existing evidence-gap scenarios: " + incomplete.size(),
                "Numeric matrix matches: " + matches,
                "Numeric matrix mismatches: " + mismatches,
                "Primary SCENARIO_SUPPORTED leave-one-out runs: " + primary.size(),
                "Primary category-sensitive runs: " + sensitive,
                "Primary category-stable runs: " + stable,
                "Primary category-sensitive rate: " + percent(sensitive, primary.size()),
                "ASSUMED_NORMAL sensitivity runs: " + assumed.size(),
                "ASSUMED_NORMAL category-sensitive runs: " + assumedSensitive,
                "Simultaneous ASSUMED_NORMAL stress stable scenarios: " + stressStable + "/" + stress.size(),
                "Priority-floor MSE average retained scenario-supported signals (evidence-only): " + String.format(Locale.ROOT, "%.2f", priorityAverage),
                "Priority-floor evidence-only MSE not achievable scenarios: " + priorityEvidenceNotAchievable + "/" + priorityEvidence.size(),
                "Exact-category MSE average retained scenario-supported signals (evidence-only): " + String.format(Locale.ROOT, "%.2f", exactAverage),
                "Exact-category evidence-only MSE not achievable scenarios: " + exactEvidenceNotAchievable + "/" + exactEvidence.size(),
                "Assumption-inclusive priority-floor MSE average retained inputs: " + String.format(Locale.ROOT, "%.2f", averageFound(priorityInclusive)),
                "Assumption-inclusive exact-category MSE average retained inputs: " + String.format(Locale.ROOT, "%.2f", averageFound(exactInclusive)),
                "Most category-sensitive signal by one-at-a-time missing-evidence test: " + leadingSignal,
                "Most category-sensitive dimension by one-at-a-time missing-evidence test: " + leadingDimension,
                "One-at-a-time DEGRADED evidence runs: " + degradedRows.size(),
                "DEGRADED category-sensitive runs: " + degradedSensitive + " (" + percent(degradedSensitive, degradedRows.size()) + ")",
                "Most category-sensitive signal by one-anchor degradation test: " + (degradedSignals.isEmpty() ? "NONE" : degradedSignals.getFirst().signalId()),
                "Most category-sensitive dimension by one-anchor degradation test: " + (degradedDimensions.isEmpty() ? "NONE" : degradedDimensions.getFirst().dimension()),
                "S02: D5.2=MISSING; final action INVESTIGATE — EVIDENCE_GAP; excluded from numeric cohort.",
                "Interpretation: post-adjudication baseline consistency is not independent model validation.",
                "MISSING remains fully unknown (0..100); DEGRADED uses an explicit one-anchor interval around the nominal score.",
                "Category sensitivity is a counterfactual category-envelope measure, not proof of real-world causation.",
                "Evidence-only MSE treats ASSUMED_NORMAL signals as unknown; assumption-inclusive MSE may retain them but does not make them verified evidence.",
                "One-at-a-time INCORRECT_UNDETECTED perturbations: " + incorrectRows.size(),
                "Incorrect under-reporting runs: " + incorrectUnderRows.size(),
                "Incorrect over-reporting runs: " + incorrectOverRows.size(),
                "Incorrect-evidence category changes: " + incorrectRows.stream().filter(IncorrectEvidenceRow::categoryChanged).count(),
                "Incorrect-evidence false-reassurance outcomes: " + incorrectRows.stream().filter(r -> r.outcome().equals("FALSE_REASSURANCE")).count(),
                "Incorrect-evidence unnecessary-escalation outcomes: " + incorrectRows.stream().filter(r -> r.outcome().equals("UNNECESSARY_ESCALATION")).count(),
                "Most decision-sensitive incorrect-evidence signal: " + (incorrectSignals.isEmpty() ? "NONE" : incorrectSignals.getFirst().signalId()),
                "Most decision-sensitive incorrect-evidence dimension: " + (incorrectDimensions.isEmpty() ? "NONE" : incorrectDimensions.getFirst().dimension())
        );
    }

    private static String percent(long numerator, long denominator) {
        return denominator == 0 ? "0.0%" : String.format(Locale.ROOT, "%.1f%%", 100.0 * numerator / denominator);
    }

    private static String fmt(double value) { return String.format(Locale.ROOT, "%.2f", value); }

    private static String csvLine(Object... values) {
        return Arrays.stream(values).map(Nhi5ExperimentRunner::csv).collect(Collectors.joining(","));
    }

    private static String csv(Object value) {
        String text = value == null ? "" : String.valueOf(value);
        return "\"" + text.replace("\"", "\"\"").replace("\r", " ").replace("\n", " ") + "\"";
    }

    private record Baseline(Nhi5Scenario scenario, List<SignalObservation> observations, RevisedRiskResult result) { }

    private record PerturbationRow(Nhi5Scenario scenario, SignalObservation removed,
                                   RevisedRiskResult baseline, RevisedRiskResult missingResult,
                                   String possibleCategories, String possibleMinCategory, String possibleMaxCategory,
                                   boolean categoryStable, int maxDownwardShift, int maxUpwardShift) {
        static final String HEADER = "scenarioId,title,expectedAction,removedSignal,signalName,parentDimension,baselineSignalScore,evidenceState,baselineDimensionMax,L_score,L_rating,C_score,C_rating,baselineCategory,perturbedSignalState,numericMatrixOutput,finalActionOutput,possibleCategories,possibleMinCategory,possibleMaxCategory,categoryStable,possibleMinL,possibleMaxL,possibleMinC,possibleMaxC,maxDownwardCategoryShift,maxUpwardCategoryShift,groundTruthFact,evidenceProvenance";
        String toCsv() {
            return csvLine(scenario.scenarioId(), scenario.title(), scenario.expectedAction(), removed.signal().id(),
                    removed.signal().displayName(), removed.signal().parent().name(), removed.score(), removed.status(),
                    baseline.dimensionMin().get(removed.signal().parent()), baseline.likelihoodMin(),
                    signalRating(baseline.likelihoodMin()), baseline.consequenceMin(), signalRating(baseline.consequenceMin()),
                    baseline.matrixCategory(), "MISSING", missingResult.matrixCategory(), missingResult.finalAction(),
                    possibleCategories, possibleMinCategory, possibleMaxCategory, categoryStable,
                    missingResult.likelihoodMin(), missingResult.likelihoodMax(), missingResult.consequenceMin(),
                    missingResult.consequenceMax(), maxDownwardShift, maxUpwardShift, removed.rationale(), removed.provenance());
        }
        int categoryRangeWidth() {
            return DecisionMatrix.severity(possibleMaxCategory) - DecisionMatrix.severity(possibleMinCategory);
        }
    }

    private record DegradedEvidenceRow(String scenarioId, String title, String expectedAction,
                                       String signalId, String signalName, String dimension,
                                       int nominalScore, int lowerScore, int upperScore,
                                       String baselineCategory, String matrixOutput, String finalAction,
                                       String possibleCategoryMin, String possibleCategoryMax,
                                       boolean baselineWithinRange, boolean categoryStable,
                                       int maxDownwardShift, int maxUpwardShift,
                                       String groundTruthFact, String evidenceProvenance) {
        static final String HEADER = "scenarioId,title,expectedAction,signalId,signalName,dimension,nominalScore,degradedLowerScore,degradedUpperScore,baselineCategory,matrixOutput,finalAction,possibleCategoryMin,possibleCategoryMax,baselineCategoryWithinRange,categoryStable,categoryRangeWidth,maxDownwardCategoryShift,maxUpwardCategoryShift,groundTruthFact,evidenceProvenance";
        String toCsv() { return csvLine(scenarioId,title,expectedAction,signalId,signalName,dimension,nominalScore,
                lowerScore,upperScore,baselineCategory,matrixOutput,finalAction,possibleCategoryMin,possibleCategoryMax,
                baselineWithinRange,categoryStable,categoryRangeWidth(),maxDownwardShift,maxUpwardShift,groundTruthFact,evidenceProvenance); }
        int categoryRangeWidth() { return DecisionMatrix.severity(possibleCategoryMax) - DecisionMatrix.severity(possibleCategoryMin); }
    }

    private record DegradedSignalSummary(int rank, String signalId, String signalName, int scenariosTested,
                                         int categorySensitiveScenarios, String sensitivityRateLabel,
                                         String averageRangeWidthText, int maximumRangeWidth,
                                         int possibleDowngradeScenarios, int possibleEscalationScenarios,
                                         String affectedScenarioIds) {
        static final String HEADER = "rank,signalId,signalName,scenariosTested,categorySensitiveScenarios,sensitivityRate,averageCategoryRangeWidth,maximumCategoryRangeWidth,possibleDowngradeScenarios,possibleEscalationScenarios,affectedScenarioIds";
        static final String RANKED_HEADER = HEADER;
        String toCsv() { return toRankedCsv(); }
        String toRankedCsv() { return csvLine(rank,signalId,signalName,scenariosTested,categorySensitiveScenarios,
                sensitivityRateLabel,averageRangeWidthText,maximumRangeWidth,possibleDowngradeScenarios,possibleEscalationScenarios,affectedScenarioIds); }
        double sensitivityRate() { return scenariosTested == 0 ? 0 : (double) categorySensitiveScenarios / scenariosTested; }
        double averageCategoryRangeWidth() { return Double.parseDouble(averageRangeWidthText); }
        DegradedSignalSummary withRank(int value) { return new DegradedSignalSummary(value,signalId,signalName,scenariosTested,
                categorySensitiveScenarios,sensitivityRateLabel,averageRangeWidthText,maximumRangeWidth,
                possibleDowngradeScenarios,possibleEscalationScenarios,affectedScenarioIds); }
    }

    private record DegradedDimensionSummary(int rank, String dimension, int scenariosTested,
                                            int categorySensitiveScenarios, String sensitivityRateLabel,
                                            String averageRangeWidthText, int maximumRangeWidth,
                                            int possibleDowngradeScenarios, int possibleEscalationScenarios,
                                            String affectedScenarioIds) {
        static final String HEADER = "rank,dimension,scenariosTested,categorySensitiveScenarios,sensitivityRate,averageCategoryRangeWidth,maximumCategoryRangeWidth,possibleDowngradeScenarios,possibleEscalationScenarios,affectedScenarioIds";
        static final String RANKED_HEADER = HEADER;
        String toCsv() { return toRankedCsv(); }
        String toRankedCsv() { return csvLine(rank,dimension,scenariosTested,categorySensitiveScenarios,
                sensitivityRateLabel,averageRangeWidthText,maximumRangeWidth,possibleDowngradeScenarios,possibleEscalationScenarios,affectedScenarioIds); }
        double sensitivityRate() { return scenariosTested == 0 ? 0 : (double) categorySensitiveScenarios / scenariosTested; }
        double averageCategoryRangeWidth() { return Double.parseDouble(averageRangeWidthText); }
        DegradedDimensionSummary withRank(int value) { return new DegradedDimensionSummary(value,dimension,scenariosTested,
                categorySensitiveScenarios,sensitivityRateLabel,averageRangeWidthText,maximumRangeWidth,
                possibleDowngradeScenarios,possibleEscalationScenarios,affectedScenarioIds); }
    }

    private record DegradedScenarioSummary(String scenarioId, String title, String baselineCategory,
                                           int signalTests, int categorySensitiveSignals, String sensitivityRate,
                                           String categorySensitiveSignalIds, int maximumCategoryRangeWidth,
                                           String widestRangeSignalIds, String possibleDowngradeSignalIds,
                                           String possibleEscalationSignalIds) {
        static final String HEADER = "scenarioId,title,baselineCategory,signalTests,categorySensitiveSignals,sensitivityRate,categorySensitiveSignalIds,maximumCategoryRangeWidth,widestRangeSignalIds,possibleDowngradeSignalIds,possibleEscalationSignalIds";
        String toCsv() { return csvLine(scenarioId,title,baselineCategory,signalTests,categorySensitiveSignals,sensitivityRate,
                categorySensitiveSignalIds,maximumCategoryRangeWidth,widestRangeSignalIds,possibleDowngradeSignalIds,possibleEscalationSignalIds); }
    }

    private record IncorrectEvidenceRow(String scenarioId, String title, String expectedAction,
                                        String signalId, String signalName, String dimension, String direction,
                                        int groundTruthScore, int incorrectReportedScore,
                                        String baselineCategory, String incorrectEvidenceCategory,
                                        String finalAction, int severityShift, boolean categoryChanged,
                                        String outcome, String evidenceStatus,
                                        String groundTruthFact, String evidenceProvenance) {
        static final String HEADER = "scenarioId,title,expectedAction,signalId,signalName,dimension,direction,groundTruthScore,incorrectReportedScore,baselineCategory,incorrectEvidenceCategory,finalAction,severityShift,categoryChanged,outcome,evidenceStatus,groundTruthFact,evidenceProvenance";
        String toCsv() { return csvLine(scenarioId,title,expectedAction,signalId,signalName,dimension,direction,
                groundTruthScore,incorrectReportedScore,baselineCategory,incorrectEvidenceCategory,finalAction,
                severityShift,categoryChanged,outcome,evidenceStatus,groundTruthFact,evidenceProvenance); }
    }

    private record IncorrectSignalSummary(int rank, String signalId, String signalName, int runsTested,
                                          int categoryChangedRuns, String sensitivityRateLabel,
                                          int falseReassuranceRuns, int unnecessaryEscalationRuns,
                                          String affectedScenarioIds) {
        static final String HEADER = "rank,signalId,signalName,runsTested,categoryChangedRuns,sensitivityRate,falseReassuranceRuns,unnecessaryEscalationRuns,affectedScenarioIds";
        String toCsv() { return csvLine(rank,signalId,signalName,runsTested,categoryChangedRuns,sensitivityRateLabel,
                falseReassuranceRuns,unnecessaryEscalationRuns,affectedScenarioIds); }
        double sensitivityRate() { return runsTested == 0 ? 0 : (double) categoryChangedRuns / runsTested; }
        IncorrectSignalSummary withRank(int value) { return new IncorrectSignalSummary(value,signalId,signalName,runsTested,
                categoryChangedRuns,sensitivityRateLabel,falseReassuranceRuns,unnecessaryEscalationRuns,affectedScenarioIds); }
    }

    private record IncorrectDimensionSummary(int rank, String dimension, int runsTested,
                                             int categoryChangedRuns, String sensitivityRateLabel,
                                             int falseReassuranceRuns, int unnecessaryEscalationRuns,
                                             String affectedScenarioIds) {
        static final String HEADER = "rank,dimension,runsTested,categoryChangedRuns,sensitivityRate,falseReassuranceRuns,unnecessaryEscalationRuns,affectedScenarioIds";
        String toCsv() { return csvLine(rank,dimension,runsTested,categoryChangedRuns,sensitivityRateLabel,
                falseReassuranceRuns,unnecessaryEscalationRuns,affectedScenarioIds); }
        double sensitivityRate() { return runsTested == 0 ? 0 : (double) categoryChangedRuns / runsTested; }
        IncorrectDimensionSummary withRank(int value) { return new IncorrectDimensionSummary(value,dimension,runsTested,
                categoryChangedRuns,sensitivityRateLabel,falseReassuranceRuns,unnecessaryEscalationRuns,affectedScenarioIds); }
    }

    private record IncorrectScenarioSummary(String scenarioId, String title, String baselineCategory,
                                            int perturbationRuns, int categoryChangedRuns, String sensitivityRate,
                                            String falseReassuranceSignals, String unnecessaryEscalationSignals,
                                            int maximumAbsoluteCategoryShift) {
        static final String HEADER = "scenarioId,title,baselineCategory,perturbationRuns,categoryChangedRuns,sensitivityRate,falseReassuranceSignals,unnecessaryEscalationSignals,maximumAbsoluteCategoryShift";
        String toCsv() { return csvLine(scenarioId,title,baselineCategory,perturbationRuns,categoryChangedRuns,
                sensitivityRate,falseReassuranceSignals,unnecessaryEscalationSignals,maximumAbsoluteCategoryShift); }
    }

    private record AssumptionStressRow(String scenarioId, String title, String baselineCategory,
                                       int supportedSignals, int assumedNormalSignals,
                                       String lowerCategory, String upperCategory, boolean categoryStable,
                                       String missingSignals) {
        static final String HEADER = "scenarioId,title,baselineCategory,scenarioSupportedSignals,assumedNormalSignals,lowerCategory,upperCategory,categoryStable,signalsChangedToMissing";
        String toCsv() { return csvLine(scenarioId,title,baselineCategory,supportedSignals,assumedNormalSignals,
                lowerCategory,upperCategory,categoryStable,missingSignals); }
    }

    private record DimensionSummary(String dimension, int primaryRuns, long stableRuns, long sensitiveRuns,
                                    long possibleUpward, long possibleDownward, int assumedNormalRuns, long assumedSensitive,
                                    double averageCategoryRangeWidth, int maximumCategoryRangeWidth,
                                    String affectedScenarios, int rank) {
        static final String HEADER = "dimension,primaryRuns,stableRuns,categorySensitiveRuns,possibleUpwardShiftRuns,possibleDownwardShiftRuns,assumedNormalRuns,assumedNormalSensitiveRuns,averageCategoryRangeWidth,maximumCategoryRangeWidth,affectedScenarios";
        static final String RANKED_HEADER = "rank,dimension,primaryRuns,categorySensitiveRuns,sensitivityRate,averageCategoryRangeWidth,maximumCategoryRangeWidth,possibleDownwardShiftRuns,possibleUpwardShiftRuns,affectedScenarios";
        String toCsv() { return csvLine(dimension,primaryRuns,stableRuns,sensitiveRuns,possibleUpward,possibleDownward,assumedNormalRuns,assumedSensitive,
                fmt(averageCategoryRangeWidth),maximumCategoryRangeWidth,affectedScenarios); }
        String toRankedCsv() { return csvLine(rank,dimension,primaryRuns,sensitiveRuns,percent(sensitiveRuns,primaryRuns),
                fmt(averageCategoryRangeWidth),maximumCategoryRangeWidth,possibleDownward,possibleUpward,affectedScenarios); }
        double sensitivityRate() { return primaryRuns == 0 ? 0 : (double) sensitiveRuns / primaryRuns; }
        DimensionSummary withRank(int value) {
            return new DimensionSummary(dimension,primaryRuns,stableRuns,sensitiveRuns,possibleUpward,possibleDownward,
                    assumedNormalRuns,assumedSensitive,averageCategoryRangeWidth,maximumCategoryRangeWidth,affectedScenarios,value);
        }
    }

    private record SignalSummary(String signalId, String signalName, int primaryRuns, long sensitiveRuns,
                                 long stableRuns, int assumedNormalRuns, long assumedSensitive,
                                 long possibleDownwardRuns, long possibleUpwardRuns,
                                 double averageCategoryRangeWidth, int maximumCategoryRangeWidth,
                                 String affectedScenarios, long rank) {
        static final String HEADER = "signalId,signalName,primaryRuns,categorySensitiveRuns,stableRuns,assumedNormalRuns,assumedNormalSensitiveRuns,possibleDownwardShiftRuns,possibleUpwardShiftRuns,averageCategoryRangeWidth,maximumCategoryRangeWidth,affectedScenarios";
        static final String RANKED_HEADER = "rank,signalId,signalName,scenariosTested,categorySensitiveScenarios,sensitivityRate,averageCategoryRangeWidth,maximumCategoryRangeWidth,possibleDowngradeScenarios,possibleEscalationScenarios,affectedScenarios";
        String toCsv() { return csvLine(signalId,signalName,primaryRuns,sensitiveRuns,stableRuns,assumedNormalRuns,assumedSensitive,
                possibleDownwardRuns,possibleUpwardRuns,fmt(averageCategoryRangeWidth),maximumCategoryRangeWidth,affectedScenarios); }
        String toRankedCsv() { return csvLine(rank,signalId,signalName,primaryRuns,sensitiveRuns,percent(sensitiveRuns,primaryRuns),
                fmt(averageCategoryRangeWidth),maximumCategoryRangeWidth,possibleDownwardRuns,possibleUpwardRuns,affectedScenarios); }
        double sensitivityRate() { return primaryRuns == 0 ? 0 : (double) sensitiveRuns / primaryRuns; }
        SignalSummary withRank(long value) {
            return new SignalSummary(signalId,signalName,primaryRuns,sensitiveRuns,stableRuns,assumedNormalRuns,assumedSensitive,
                    possibleDownwardRuns,possibleUpwardRuns,averageCategoryRangeWidth,maximumCategoryRangeWidth,affectedScenarios,value);
        }
    }

    private record MseSearchResult(int minimumSignals, List<List<SignalDefinition>> minimumSets, int eligibleSignals) { }

    private record MseSummary(String scenarioId, String title, String expectedAction, String baselineCategory,
                              int eligibleSignals, int minimumSignals, int equivalentMinimumSets,
                              int supportedSignals, int assumedNormalSignals, String canonicalSet, String mseType,
                              boolean achievable) {
        static final String HEADER = "scenarioId,title,expectedAction,baselineCategory,eligibleSignals,minimumSignals,equivalentMinimumSets,scenarioSupportedSignals,assumedNormalSignals,canonicalMinimumSignalSet,mseType,achievable";
        String toCsv() { return csvLine(scenarioId,title,expectedAction,baselineCategory,eligibleSignals,minimumSignals,
                equivalentMinimumSets,supportedSignals,assumedNormalSignals,canonicalSet,mseType,achievable); }
    }

    private record ScenarioAttribution(String scenarioId, String title, String expectedAction, String baselineCategory,
                                       int factorTests, int categorySensitiveFactors, String sensitivityRate,
                                       String categorySensitiveFactorIds, int maximumCategoryRangeWidth,
                                       String widestRangeFactorIds, String possibleDowngradeFactorIds,
                                       String possibleEscalationFactorIds,
                                       boolean priorityFloorInclusiveAchievable, int priorityFloorInclusiveSignals,
                                       String priorityFloorInclusiveSet,
                                       boolean priorityFloorEvidenceAchievable, int priorityFloorEvidenceSignals,
                                       String priorityFloorEvidenceSet,
                                       boolean exactCategoryInclusiveAchievable, int exactCategoryInclusiveSignals,
                                       String exactCategoryInclusiveSet,
                                       boolean exactCategoryEvidenceAchievable, int exactCategoryEvidenceSignals,
                                       String exactCategoryEvidenceSet) {
        static final String HEADER = "scenarioId,title,expectedAction,baselineCategory,factorTests,categorySensitiveFactors,sensitivityRate,categorySensitiveFactorIds,maximumCategoryRangeWidth,widestRangeFactorIds,possibleDowngradeFactorIds,possibleEscalationFactorIds,priorityFloorAssumptionInclusiveAchievable,priorityFloorAssumptionInclusiveSignals,priorityFloorAssumptionInclusiveSet,priorityFloorEvidenceOnlyAchievable,priorityFloorEvidenceOnlySignals,priorityFloorEvidenceOnlySet,exactCategoryAssumptionInclusiveAchievable,exactCategoryAssumptionInclusiveSignals,exactCategoryAssumptionInclusiveSet,exactCategoryEvidenceOnlyAchievable,exactCategoryEvidenceOnlySignals,exactCategoryEvidenceOnlySet";
        String toCsv() { return csvLine(scenarioId,title,expectedAction,baselineCategory,factorTests,categorySensitiveFactors,
                sensitivityRate,categorySensitiveFactorIds,maximumCategoryRangeWidth,widestRangeFactorIds,
                possibleDowngradeFactorIds,possibleEscalationFactorIds,priorityFloorInclusiveAchievable,
                priorityFloorInclusiveSignals,priorityFloorInclusiveSet,priorityFloorEvidenceAchievable,
                priorityFloorEvidenceSignals,priorityFloorEvidenceSet,exactCategoryInclusiveAchievable,
                exactCategoryInclusiveSignals,exactCategoryInclusiveSet,exactCategoryEvidenceAchievable,
                exactCategoryEvidenceSignals,exactCategoryEvidenceSet); }
    }

    private record MseAggregateSummary(String mseType, int totalScenarios, int achievableScenarios,
                                       int notAchievableScenarios, String averageMinimumSignals,
                                       String medianMinimumSignals, String minimumSignals, String maximumSignals) {
        static final String HEADER = "mseType,totalScenarios,achievableScenarios,notAchievableScenarios,averageMinimumSignalsAmongAchievable,medianMinimumSignalsAmongAchievable,minMinimumSignals,maxMinimumSignals";
        String toCsv() { return csvLine(mseType,totalScenarios,achievableScenarios,notAchievableScenarios,
                averageMinimumSignals,medianMinimumSignals,minimumSignals,maximumSignals); }
    }

    private record MseAlternative(String scenarioId, String mseType, int setNumber, int equivalentSetCount, String signals) {
        static final String HEADER = "scenarioId,mseType,setNumber,equivalentMinimumSetCount,signalSet";
        String toCsv() { return csvLine(scenarioId,mseType,setNumber,equivalentSetCount,signals); }
    }

    private record MseDetail(String scenarioId, String mseType, String signalId, String parentDimension,
                             Double score, String evidenceState, String groundTruthFact, String provenance) {
        static final String HEADER = "scenarioId,mseType,retainedSignal,dimension,score,evidenceState,groundTruthFact,provenance";
        String toCsv() { return csvLine(scenarioId,mseType,signalId,parentDimension,score,evidenceState,groundTruthFact,provenance); }
    }

    public static void main(String[] args) {
        Path output = args.length > 0 ? Path.of(args[0]) : Path.of("target", "experiment-results", "nhi5");
        Nhi5ExperimentSummary summary = new Nhi5ExperimentRunner().run(output);
        System.out.println("NHI5 Java experiment completed: " + summary);
    }
}
