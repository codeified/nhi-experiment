package com.nhi.experiment.experiments.runners;

import com.nhi.experiment.data.NhimgCardLoader;
import com.nhi.experiment.data.V3Arm;
import com.nhi.experiment.data.V3DatasetLoader;
import com.nhi.experiment.data.V3Scenario;
import com.nhi.experiment.experiments.perturbation.PerturbationProtocol;
import com.nhi.experiment.models.common.ModelOutcome;
import com.nhi.experiment.models.common.PriorityQueueStats;
import com.nhi.experiment.models.common.RangeDecision;
import com.nhi.experiment.models.common.SignalCell;
import com.nhi.experiment.models.common.V3Decision;
import com.nhi.experiment.models.common.V3Signal;
import com.nhi.experiment.models.guidebased.NhimgConfig;
import com.nhi.experiment.models.guidebased.NhimgModel;
import com.nhi.experiment.models.privilegeonly.PrivilegeOnlyBaseline;
import com.nhi.experiment.models.v3.V3Assessment;
import com.nhi.experiment.models.v3.V3ModelConfig;
import com.nhi.experiment.models.v3.V3RiskModel;
import com.nhi.experiment.models.weightedaverage.WeightedAverageModel;
import com.nhi.experiment.models.worstcase.WorstCaseBaseline;
import com.nhi.experiment.models.guidebased.NhimgCodes.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.function.Function;

/**
 * Three-model study runner (P-019, P-021 approved 2026-11-11): v3 (unchanged, defaults), the
 * weighted-average model (= B2) and the NHIMG-based model, plus baselines B1 and B3, on S01-S30, and
 * the common perturbation protocol for the three models. Everything written here is VERIFICATION of
 * the implementations and description of model behaviour on synthetic cards; nothing is validation.
 * The NHIMG inputs are the research-modeler's first-pass AI codes, awaiting the researcher's re-coding.
 *
 * <pre>
 * java ... com.nhi.experiment.experiments.runners.ThreeModelRunner [outputDir] [--data=scenarios_v3_signals.json] [--nhimg=codes.json]
 *          [--v3-unknown-floor=none|medium] [--nhimg-unknown-factor-low=3|0] [--nhimg-variant=primary|N-S3]
 *          [--nhimg-shift-rule=q67|clip09-legacy]
 * </pre>
 * {@code --nhimg-shift-rule}: guide-based perturbation step rule ({@link PerturbationProtocol.GuideShiftRule}). Default
 * {@code q67} = the researcher's ruling on Q67 (2026-11-14): own scales, full 2-point steps only, skipped steps counted
 * (count printed in the run summary). {@code clip09-legacy} reproduces outputs recorded before that ruling.
 * {@code --nhimg-variant=N-S3} runs the existing pre-declared NHIMG variant N-S3 (unchanged) through the baseline
 * and the perturbation protocol; with {@code --v3-unknown-floor=medium} this is the v3-swap vs N-S3 reporting
 * pairing (P-046, Proposed). Default {@code primary}: outputs unchanged.
 * The two last options are the unknown-rule swap (P-044, approved 2026-11-13; appendix-only sensitivity
 * run). Both are off by default, and with both off every output is unchanged. Run 1 =
 * {@code --v3-unknown-floor=medium} (v3 with the NHIMG rule); run 2 = {@code --nhimg-unknown-factor-low=0}
 * (NHIMG-based with the v3 rule, = N-S2). The weighted-average model, B1 and B3 are unchanged in both
 * (ruling A3); B3 always uses the default v3 high vector (unchanged by the swap). In a swap run the NHIMG
 * baseline lists only the configuration used in the run (the pre-declared variants are not part of it).
 */
public final class ThreeModelRunner {

    public static final Path DEFAULT_OUTPUT = Path.of("target", "experiment-results", "three-model");
    static final String FIRST_PASS_NOTE = "NHIMG inputs are FIRST-PASS AI codes (research-modeler, P-029); provisional; await the researcher's re-coding (R-3, Q21).";

    /** Parsed command line (see the class comment). */
    public record Options(Path out, Path data, Path nhimg, V3ModelConfig.UnknownLikelihoodFloor v3UnknownFloor, NhimgConfig nhimgRunConfig,
                          PerturbationProtocol.GuideShiftRule guideShiftRule) {}

    private final PerturbationProtocol.GuideShiftRule guideShiftRule;

    /** Default guide-based shift rule: {@link PerturbationProtocol.GuideShiftRule#Q67}. */
    public ThreeModelRunner() { this(PerturbationProtocol.GuideShiftRule.Q67); }

    public ThreeModelRunner(PerturbationProtocol.GuideShiftRule guideShiftRule) {
        this.guideShiftRule = Objects.requireNonNull(guideShiftRule, "guideShiftRule");
    }

    public static void main(String[] args) {
        Options o = parse(args);
        List<String> stdout = new ThreeModelRunner(o.guideShiftRule()).run(o.out(), o.data(), o.nhimg(), o.v3UnknownFloor(), o.nhimgRunConfig());
        stdout.forEach(System.out::println);
    }

    /**
     * Parses the options. {@code --nhimg-variant=primary|N-S3} selects the NHIMG-based configuration used for the
     * baseline and the perturbation protocol of a reporting run; N-S3 is the existing pre-declared variant
     * ({@link NhimgConfig#nS3()}, unchanged), wired in for the v3-swap vs N-S3 pairing (researcher instruction
     * 2026-11-13; P-046 Proposed). N-S3 has its own fixed unknown low value, so it cannot be combined with
     * {@code --nhimg-unknown-factor-low}.
     */
    public static Options parse(String[] args) {
        Path out = DEFAULT_OUTPUT, data = V3DatasetLoader.DEFAULT_PATH, nhimg = NhimgCardLoader.DEFAULT_PATH;
        V3ModelConfig.UnknownLikelihoodFloor floor = V3ModelConfig.UnknownLikelihoodFloor.NONE;
        Integer unknownFactorLow = null;
        String variant = "primary";
        PerturbationProtocol.GuideShiftRule shiftRule = PerturbationProtocol.GuideShiftRule.Q67;
        for (String a : args) {
            if (a.startsWith("--data=")) data = Path.of(a.substring(7));
            else if (a.startsWith("--nhimg=")) nhimg = Path.of(a.substring(8));
            else if (a.startsWith("--v3-unknown-floor=")) floor = switch (a.substring(19)) {
                case "none" -> V3ModelConfig.UnknownLikelihoodFloor.NONE;
                case "medium" -> V3ModelConfig.UnknownLikelihoodFloor.MEDIUM;
                default -> throw new IllegalArgumentException("--v3-unknown-floor must be none or medium");
            };
            else if (a.startsWith("--nhimg-unknown-factor-low=")) unknownFactorLow = switch (a.substring(27)) {
                case "3" -> 3;
                case "0" -> 0;
                default -> throw new IllegalArgumentException("--nhimg-unknown-factor-low must be 3 or 0");
            };
            else if (a.startsWith("--nhimg-variant=")) variant = switch (a.substring(16)) {
                case "primary" -> "primary";
                case "N-S3" -> "N-S3";
                default -> throw new IllegalArgumentException("--nhimg-variant must be primary or N-S3");
            };
            else if (a.startsWith("--nhimg-shift-rule=")) shiftRule = PerturbationProtocol.GuideShiftRule.fromKey(a.substring(19));
            else if (a.startsWith("--")) throw new IllegalArgumentException("unknown option " + a);
            else out = Path.of(a);
        }
        NhimgConfig cfg;
        if (variant.equals("N-S3")) {
            if (unknownFactorLow != null)
                throw new IllegalArgumentException("--nhimg-variant=N-S3 cannot be combined with --nhimg-unknown-factor-low");
            cfg = NhimgConfig.nS3();
        } else {
            cfg = NhimgConfig.primary().withUnknownFactorLow(unknownFactorLow == null ? NhimgConfig.DEFAULT_UNKNOWN_FACTOR_LOW : unknownFactorLow);
        }
        return new Options(out, data, nhimg, floor, cfg, shiftRule);
    }

    public List<String> run(Path out, Path dataPath, Path nhimgPath) {
        return run(out, dataPath, nhimgPath, V3ModelConfig.UnknownLikelihoodFloor.NONE, NhimgConfig.DEFAULT_UNKNOWN_FACTOR_LOW);
    }

    /** Full run; the last two arguments are the unknown-rule swap settings (P-044), defaults = off. */
    public List<String> run(Path out, Path dataPath, Path nhimgPath, V3ModelConfig.UnknownLikelihoodFloor v3UnknownFloor,
                            int nhimgUnknownFactorLow) {
        return run(out, dataPath, nhimgPath, v3UnknownFloor, NhimgConfig.primary().withUnknownFactorLow(nhimgUnknownFactorLow));
    }

    /**
     * Full run with an explicit NHIMG-based run configuration: the primary model (optionally with the swap value of
     * {@code unknownFactorLow}) or the pre-declared variant N-S3. Model code is not changed by the choice.
     */
    public List<String> run(Path out, Path dataPath, Path nhimgPath, V3ModelConfig.UnknownLikelihoodFloor v3UnknownFloor,
                            NhimgConfig nhimgRunConfig) {
        List<V3Scenario> scenarios = new V3DatasetLoader().load(dataPath);
        NhimgCardLoader.Dataset nh = new NhimgCardLoader().load(nhimgPath);
        if (nh.cards().size() != 30) throw new IllegalStateException("expected 30 NHIMG cards; got " + nh.cards().size());
        boolean nhimgVariant = !nhimgRunConfig.name().equals("primary");
        if (nhimgVariant && !nhimgRunConfig.equals(NhimgConfig.nS3()))
            throw new IllegalArgumentException("only the primary NHIMG configuration or the existing variant N-S3 can be run");
        boolean v3Swap = v3UnknownFloor == V3ModelConfig.UnknownLikelihoodFloor.MEDIUM;
        boolean nhimgSwap = nhimgVariant || nhimgRunConfig.unknownFactorLow() != NhimgConfig.DEFAULT_UNKNOWN_FACTOR_LOW;
        boolean swapRun = v3Swap || nhimgSwap;
        V3RiskModel v3Default = new V3RiskModel();
        V3RiskModel v3 = new V3RiskModel(V3ModelConfig.defaults().withUnknownLikelihoodFloor(v3UnknownFloor));
        String nhimgRunLabel = nhimgVariant ? nhimgRunConfig.name() : nhimgRunConfig.describe();
        List<String> log = new ArrayList<>();
        log.add("Three-model run (verification and model behaviour on synthetic cards S01-S30; not validation)");
        log.add("v3 configuration: " + v3.config().describe());
        if (swapRun) {
            log.add("UNKNOWN-RULE SWAP RUN (P-044): APPENDIX-ONLY sensitivity run; verification of the implementation, not validation;"
                    + " never compared with Report 5 labels or expert ratings.");
            log.add("NHIMG-based configuration: " + nhimgRunLabel
                    + "; weighted-average (B2), B1 and B3 unchanged (ruling A3).");
            if (nhimgVariant)
                log.add("NHIMG-based run configuration is the existing pre-declared variant N-S3 (likelihood-level floor: if any"
                        + " likelihood factor is U, the likelihood band is at least Medium; U factors' low = 0), used for the"
                        + " v3-swap vs N-S3 pairing (P-046, Proposed; reporting run on researcher instruction 2026-11-13).");
        }
        log.add(FIRST_PASS_NOTE);
        log.add("Gap cards G01-G03: not coded (no v3 signals, no NHIMG factor codes exist); skipped.");

        Map<String, String> v3Rows = new LinkedHashMap<>();
        List<String> distribution = new ArrayList<>();
        distribution.add(csv("model", "configuration", "arm", "LOW", "MONITOR_REMEDIATE", "INVESTIGATE", "HIGH", "CRITICAL", "evidenceGaps", "scenarios"));

        // ---- v3 baseline (reference for the perturbation baselines)
        List<String> v3Csv = new ArrayList<>();
        if (v3Swap) v3Csv.add(csv("arm", "scenarioId", "riskLow", "riskHigh", "decision", "evidenceGap", "r11Applied", "actionText",
                "likelihoodLow", "likelihoodHigh", "impactLow", "impactHigh", "driver", "unknownFloorApplied", "configuration"));
        else v3Csv.add(csv("arm", "scenarioId", "riskLow", "riskHigh", "decision", "evidenceGap", "r11Applied", "actionText"));
        Map<V3Arm, Map<String, Map<V3Signal, SignalCell>>> vectors = new EnumMap<>(V3Arm.class);
        for (V3Arm arm : V3Arm.values()) {
            Map<String, Map<V3Signal, SignalCell>> m = new TreeMap<>();
            for (V3Scenario s : scenarios) m.put(s.scenarioId(), s.vector(arm));
            vectors.put(arm, m);
            List<V3Decision> ds = new ArrayList<>();
            int gaps = 0;
            for (V3Scenario s : scenarios) {
                V3Assessment a = v3.assess(s.vector(arm));
                ds.add(a.decision());
                if (a.evidenceGap()) gaps++;
                if (v3Swap) v3Csv.add(csv(arm.key(), s.scenarioId(), a.riskLow().label(), a.riskHigh().label(), a.decision(),
                        a.evidenceGap(), a.r11Applied(), a.actionText(), a.likelihoodLow().label(), a.likelihoodHigh().label(),
                        a.impactLow().label(), a.impactHigh().label(), a.driver(), a.unknownFloorApplied(), v3.config().describe()));
                else v3Csv.add(csv(arm.key(), s.scenarioId(), a.riskLow().label(), a.riskHigh().label(), a.decision(), a.evidenceGap(),
                        a.r11Applied(), a.actionText()));
            }
            distribution.add(distributionRow("v3", v3.config().describe(), arm.key(), ds, gaps));
        }

        // ---- weighted-average model (B2) and weight variants
        List<String> b2Csv = new ArrayList<>();
        b2Csv.add(csv("arm", "weights", "scenarioId", "TLow", "THigh", "TLowDecimal", "THighDecimal", "lowLevel", "highLevel",
                "lowLabel", "highLabel", "decision", "evidenceGap", "worstCaseViewDecision"));
        for (WeightedAverageModel.Weights w : WeightedAverageModel.Weights.values()) {
            WeightedAverageModel m = new WeightedAverageModel(w);
            for (V3Arm arm : V3Arm.values()) {
                List<V3Decision> ds = new ArrayList<>();
                int gaps = 0;
                for (V3Scenario s : scenarios) {
                    WeightedAverageModel.Result r = m.assess(s.vector(arm));
                    ds.add(r.decision());
                    if (r.evidenceGap()) gaps++;
                    b2Csv.add(csv(arm.key(), w.key(), s.scenarioId(), r.totalLow(), r.totalHigh(), fmt(r.totalLow().doubleValue()),
                            fmt(r.totalHigh().doubleValue()), r.lowLevel(), r.highLevel(), RangeDecision.v3Label(r.lowLevel()),
                            RangeDecision.v3Label(r.highLevel()), r.decision(), r.evidenceGap(), r.worstCaseDecision()));
                }
                distribution.add(distributionRow(w == WeightedAverageModel.Weights.EQUAL_DIMENSION ? "weighted-average" : "weighted-average (descriptive weight variant)",
                        w.key(), arm.key(), ds, gaps));
            }
        }

        // ---- NHIMG-based model, primary and pre-declared variants
        List<String> nhCsv = new ArrayList<>();
        nhCsv.add(csv("configuration", "cardId", "codingStatus", "impactParts", "exposure", "age", "ownership", "usage",
                "LEAK", "COMP", "DORM_ADM", "HUMAN", "impactLow", "impactHigh", "impactBandLow", "impactBandHigh",
                "likelihoodMeanLow", "likelihoodMeanHigh", "likelihoodBandLow", "likelihoodBandHigh", "matrixLevelLow",
                "matrixLevelHigh", "levelLow", "levelHigh", "overrideTriggers", "overrideRaisedLow", "overrideRaisedHigh",
                "decision", "evidenceGap", "worstCaseViewDecision", "unknownFactorCount", "partialFactorCount", "ncSensitive",
                "likelihoodFloorRaisedHigh"));
        List<NhimgConfig> configs = swapRun ? List.of(nhimgRunConfig)
                : List.of(NhimgConfig.primary(), NhimgConfig.nS2(), NhimgConfig.nS3(), NhimgConfig.nS4(), NhimgConfig.nS6(), NhimgConfig.vG());
        for (NhimgConfig cfg : configs) {
            NhimgModel m = new NhimgModel(cfg);
            List<V3Decision> ds = new ArrayList<>();
            int gaps = 0;
            for (Card c : nh.cards().values()) {
                NhimgModel.Assessment a = m.assess(c);
                ds.add(a.decision());
                if (a.evidenceGap()) gaps++;
                nhCsv.add(csv(swapRun ? nhimgRunLabel : cfg.name(), c.id(), "first-pass", c.impact().display(), c.factor(Factor.EXPOSURE).display(),
                        c.factor(Factor.AGE).display(), c.factor(Factor.OWNERSHIP).display(), c.factor(Factor.USAGE).display(),
                        c.leak().name().toLowerCase(Locale.ROOT), yn(c.comp()), yn(c.dormAdm()), c.human() ? "yes" : "ns",
                        a.low().impact(), a.high().impact(), NhimgModel.BAND_LABELS[a.low().impactBand()],
                        NhimgModel.BAND_LABELS[a.high().impactBand()], fmt(a.low().likelihoodMean()), fmt(a.high().likelihoodMean()),
                        NhimgModel.BAND_LABELS[a.low().likelihoodBand()], NhimgModel.BAND_LABELS[a.high().likelihoodBand()],
                        NhimgModel.LEVEL_LABELS[a.low().matrixLevel()], NhimgModel.LEVEL_LABELS[a.high().matrixLevel()],
                        NhimgModel.LEVEL_LABELS[a.low().level()], NhimgModel.LEVEL_LABELS[a.high().level()],
                        String.join(" ", a.overrideTriggers()), String.join(" ", a.low().overridesRaised()),
                        String.join(" ", a.high().overridesRaised()), a.decision(), a.evidenceGap(), a.worstCaseDecision(),
                        a.unknownFactorCount(), a.partialFactorCount(), a.ncSensitive(), a.likelihoodFloorRaisedHigh()));
            }
            distribution.add(distributionRow(cfg.name().equals("primary") ? "nhimg-based" : "nhimg-based (sensitivity variant)",
                    swapRun ? nhimgRunLabel : cfg.name(), "cards (first-pass)", ds, gaps));
        }

        // ---- B1 and B3
        List<String> b1Csv = new ArrayList<>();
        b1Csv.add(csv("arm", "scenarioId", "scoreLow", "scoreHigh", "lowLevel", "highLevel", "decision", "evidenceGap"));
        PrivilegeOnlyBaseline b1 = new PrivilegeOnlyBaseline();
        for (V3Arm arm : V3Arm.values()) {
            List<V3Decision> ds = new ArrayList<>();
            int gaps = 0;
            for (V3Scenario s : scenarios) {
                PrivilegeOnlyBaseline.Result r = b1.assess(s.vector(arm));
                ds.add(r.decision());
                if (r.evidenceGap()) gaps++;
                b1Csv.add(csv(arm.key(), s.scenarioId(), r.lowScore(), r.highScore(), r.lowLevel(), r.highLevel(), r.decision(), r.evidenceGap()));
            }
            distribution.add(distributionRow("B1 privilege-only", "MAX(D4.1,D4.2,D4.3)/25", arm.key(), ds, gaps));
        }
        List<String> b3Csv = new ArrayList<>();
        b3Csv.add(csv("arm", "variant", "scenarioId", "level", "levelLabel", "decision", "actionText", "r11Applied", "equalsV3HighHalf"));
        WorstCaseBaseline b3 = new WorstCaseBaseline(v3Default);
        Map<String, Integer> highOrAbove = new LinkedHashMap<>();
        for (WorstCaseBaseline.Variant variant : WorstCaseBaseline.Variant.values()) {
            for (V3Arm arm : V3Arm.values()) {
                List<V3Decision> ds = new ArrayList<>();
                int high = 0;
                for (V3Scenario s : scenarios) {
                    WorstCaseBaseline.Result r = b3.assess(s.vector(arm), variant);
                    ds.add(r.decision());
                    if (r.level() >= 3) high++;
                    boolean eq = r.level() == v3Default.assess(s.vector(arm)).riskHigh().ordinal();
                    b3Csv.add(csv(arm.key(), variant.name().replace('_', '-'), s.scenarioId(), r.level(), RangeDecision.v3Label(r.level()),
                            r.decision(), r.actionText(), r.r11Applied(), variant == WorstCaseBaseline.Variant.B3 ? eq : ""));
                }
                highOrAbove.put(variant.name().replace('_', '-') + " " + arm.key(), high);
                distribution.add(distributionRow(variant == WorstCaseBaseline.Variant.B3 ? "B3 worst-case" : "B3-A worst-case incl. A (Q11 open)",
                        "v3 high vector", arm.key(), ds, 0));
            }
        }

        // ---- baseline queues
        List<String> queueCsv = new ArrayList<>();
        queueCsv.add(csv("model", "arm", "scenarioId", "position", "rankKey"));

        // ---- perturbation protocol
        List<PerturbationProtocol.Result> results = new ArrayList<>();
        WeightedAverageModel b2 = new WeightedAverageModel();
        for (V3Arm arm : new V3Arm[]{V3Arm.ARM2, V3Arm.ARM1}) {
            Function<Map<V3Signal, SignalCell>, ModelOutcome> v3f = v -> v3Outcome(v3.assess(v));
            Function<Map<V3Signal, SignalCell>, ModelOutcome> b2f = v -> b2.assess(v).outcome();
            results.add(PerturbationProtocol.signalModel("v3", arm.key(), vectors.get(arm), v3f));
            results.add(PerturbationProtocol.signalModel("weighted-average", arm.key(), vectors.get(arm), b2f));
            addQueue(queueCsv, "v3", arm.key(), vectors.get(arm), v3f);
            addQueue(queueCsv, "weighted-average", arm.key(), vectors.get(arm), b2f);
        }
        NhimgModel nhPrimary = new NhimgModel(nhimgRunConfig);
        Function<Card, ModelOutcome> nhf = c -> nhPrimary.assess(c).outcome();
        PerturbationProtocol.Result nhResult = PerturbationProtocol.nhimg("nhimg-based", nh.cards(), nhf, guideShiftRule);
        results.add(nhResult);
        addQueue(queueCsv, "nhimg-based", "cards (first-pass)", nh.cards(), nhf);

        List<PerturbationProtocol.Row> rows = new ArrayList<>();
        List<PerturbationProtocol.FleetStat> fleet = new ArrayList<>();
        for (PerturbationProtocol.Result r : results) { rows.addAll(r.rows()); fleet.addAll(r.fleet()); }
        List<String> runsCsv = new ArrayList<>();
        runsCsv.add(csv("model", "arm", "family", "unit", "scenarioId", "cell", "direction", "baseLow", "baseHigh", "baseDecision",
                "baseGap", "pertLow", "pertHigh", "pertDecision", "pertGap", "decisionChanged", "decisionDirection", "gapOpened",
                "gapClosed", "lowChanged", "highChanged", "widthChange", "rankBefore", "rankAfter", "rankDisplacement",
                "top10Before", "top10After", "note"));
        int premiseRows = 0;
        for (PerturbationProtocol.Row r : rows) {
            if (!r.note().isEmpty()) premiseRows++;
            runsCsv.add(csv(r.model(), r.arm(), r.family(), r.unit(), r.scenarioId(), r.cell(), r.direction(), r.base().low(),
                    r.base().high(), r.base().decision(), r.base().evidenceGap(), r.perturbed().low(), r.perturbed().high(),
                    r.perturbed().decision(), r.perturbed().evidenceGap(), r.decisionChanged(), r.decisionDirection(), r.gapOpened(),
                    r.gapClosed(), r.lowChanged(), r.highChanged(), r.widthChange(), r.rankBefore(), r.rankAfter(),
                    r.rankDisplacement(), r.top10Before(), r.top10After(), r.note()));
        }
        List<PerturbationProtocol.Summary> summaries = PerturbationProtocol.summarize(rows);
        List<String> sumCsv = new ArrayList<>();
        sumCsv.add(csv("model", "arm", "family", "unit", "tests", "decisionChanged", "decisionChangedRate", "up", "down",
                "gapOpened", "gapClosed", "lowChanged", "lowChangedRate", "highChanged", "highChangedRate", "meanWidthChange",
                "meanRankDisplacement", "top10MembershipChanged"));
        for (PerturbationProtocol.Summary s : summaries) {
            sumCsv.add(csv(s.model(), s.arm(), s.family(), s.unit(), s.tests(), s.decisionChanged(), fmt(s.rate(s.decisionChanged())),
                    s.up(), s.down(), s.gapOpened(), s.gapClosed(), s.lowChanged(), fmt(s.rate(s.lowChanged())), s.highChanged(),
                    fmt(s.rate(s.highChanged())), fmt((double) s.sumWidthChange() / s.tests()),
                    fmt((double) s.sumRankDisplacement() / s.tests()), s.top10Changed()));
        }
        List<String> fleetCsv = new ArrayList<>();
        fleetCsv.add(csv("model", "arm", "family", "unit", "scenarios", "decisionsChanged", "kendallTauB", "top10Overlap"));
        for (PerturbationProtocol.FleetStat f : fleet)
            fleetCsv.add(csv(f.model(), f.arm(), f.family(), f.unit(), f.scenarios(), f.decisionsChanged(), fmt(f.tauB()), f.top10Overlap()));

        // ---- stdout summary
        log.add("");
        log.add("Decision distribution (model, configuration, arm: LOW/MONITOR_REMEDIATE/INVESTIGATE/HIGH/CRITICAL; gaps)");
        for (String d : distribution.subList(1, distribution.size())) log.add("  " + d);
        log.add("");
        log.add("B3 (and B3-A) count of scenarios at High or above (D-008 reference figure 27/30; Q11):");
        highOrAbove.forEach((k, v) -> log.add("  " + k + ": " + v + "/30"));
        log.add("");
        log.add("Perturbation protocol: " + rows.size() + " rows; " + fleet.size() + " fleet runs; "
                + premiseRows + " NHIMG rows mark a perturbed override-flag premise (flags held fixed).");
        if (guideShiftRule == PerturbationProtocol.GuideShiftRule.Q67) log.add(guideShiftLine(nhResult.skipped()));
        log.add("Dimension-level decision-change rates (unit ALL):");
        for (PerturbationProtocol.Summary s : summaries) {
            if (!s.unit().equals("ALL")) continue;
            log.add(String.format(Locale.ROOT, "  %-17s %-20s %-12s tests %4d  decisionChanged %4d (%.3f)  up %4d  down %4d",
                    s.model(), s.arm(), s.family(), s.tests(), s.decisionChanged(), s.rate(s.decisionChanged()), s.up(), s.down()));
        }

        try {
            Files.createDirectories(out);
            Files.write(out.resolve("v3_baseline.csv"), v3Csv);
            Files.write(out.resolve("weighted_average_baseline.csv"), b2Csv);
            Files.write(out.resolve("nhimg_baseline.csv"), nhCsv);
            Files.write(out.resolve("b1_privilege_only.csv"), b1Csv);
            Files.write(out.resolve("b3_worst_case.csv"), b3Csv);
            Files.write(out.resolve("decision_distribution.csv"), distribution);
            Files.write(out.resolve("baseline_queues.csv"), queueCsv);
            Files.write(out.resolve("perturbation_runs.csv"), runsCsv);
            Files.write(out.resolve("perturbation_summary.csv"), sumCsv);
            Files.write(out.resolve("perturbation_fleet.csv"), fleetCsv);
            Files.write(out.resolve("run_summary.txt"), log);
        } catch (IOException e) {
            throw new IllegalStateException("could not write outputs to " + out, e);
        }
        return log;
    }

    /**
     * Run-summary line for the guide-based shift rule Q67 (printed only under that rule, so that legacy-rule runs stay
     * byte-identical to outputs recorded before the ruling).
     */
    public static String guideShiftLine(List<PerturbationProtocol.Skipped> skipped) {
        Map<String, Integer> byFamily = new TreeMap<>();
        for (PerturbationProtocol.Skipped k : skipped) byFamily.merge(k.family(), 1, Integer::sum);
        StringJoiner j = new StringJoiner(", ");
        byFamily.forEach((f, n) -> j.add(f + " " + n));
        return "Guide-based shift rule Q67 (researcher 2026-11-14): 2-point steps on each unit's own scale, control never shifted;"
                + " wrong-value steps whose full step does not fit are skipped, not clipped: " + skipped.size() + " skipped"
                + (skipped.isEmpty() ? "" : " (" + j + ")") + ".";
    }

    public static ModelOutcome v3Outcome(V3Assessment a) {
        int lo = a.riskLow().ordinal(), hi = a.riskHigh().ordinal();
        return new ModelOutcome(lo, hi, a.decision(), a.evidenceGap(), new double[]{hi, lo});
    }

    private static <I> void addQueue(List<String> csvOut, String model, String arm, Map<String, I> inputs, Function<I, ModelOutcome> f) {
        Map<String, ModelOutcome> o = new TreeMap<>();
        inputs.forEach((id, in) -> o.put(id, f.apply(in)));
        Map<String, Integer> pos = PriorityQueueStats.positions(o);
        List<String> ids = new ArrayList<>(o.keySet());
        ids.sort(Comparator.comparing(pos::get));
        for (String id : ids) {
            StringJoiner k = new StringJoiner(" ");
            for (double d : o.get(id).rankKey()) k.add(fmt(d));
            csvOut.add(csv(model, arm, id, pos.get(id), k.toString()));
        }
    }

    private static String distributionRow(String model, String cfg, String arm, List<V3Decision> ds, int gaps) {
        int[] n = new int[5];
        for (V3Decision d : ds) n[d.ordinal()]++;
        return csv(model, cfg, arm, n[0], n[1], n[2], n[3], n[4], gaps, ds.size());
    }

    private static String yn(boolean b) { return b ? "yes" : "no"; }

    static String fmt(double d) {
        if (Double.isNaN(d)) return "NaN";
        if (d == Math.rint(d)) return Long.toString((long) d);
        return String.format(Locale.ROOT, "%.4f", d).replaceAll("0+$", "");
    }

    static String csv(Object... fields) {
        StringJoiner j = new StringJoiner(",");
        for (Object o : fields) {
            String s = String.valueOf(o);
            if (s.contains(",") || s.contains("\"") || s.contains("\n")) s = "\"" + s.replace("\"", "\"\"") + "\"";
            j.add(s);
        }
        return j.toString();
    }
}
