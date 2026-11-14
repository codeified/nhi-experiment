package com.nhi.experiment.ui;

import com.nhi.experiment.experiments.runners.CoverageCompletionRunner;
import com.nhi.experiment.experiments.runners.ThreeModelRunner;
import com.nhi.experiment.models.guidebased.NhimgConfig;
import com.nhi.experiment.models.v3.V3ModelConfig;

import java.nio.file.Path;
import java.util.List;

/**
 * Calls the existing runners exactly as their {@code main} methods do (no model setting of its own). The CLI argument
 * lists are kept beside each call so the run record can state the command equivalent, and the byte-identity test runs
 * {@code main(args)} with the same lists.
 */
final class RunnerInvoker {

    private RunnerInvoker() { }

    /** One runner invocation of a UI run. */
    record Step(String name, String runner, String script, String outputSubdir, List<String> extraArgs) { }

    static final Step COVERAGE = new Step("coverage completion (baseline, perturbation families, MSE; all six models, both arms)",
            "com.nhi.experiment.experiments.runners.CoverageCompletionRunner", "./run-coverage-completion-java.sh", "java/output", List.of());
    static final Step SWAP_RUN1 = new Step("unknown-rule swap run 1: v3 with the NHIMG-style unknown floor",
            "com.nhi.experiment.experiments.runners.ThreeModelRunner", "./run-three-model-java.sh", "swap/run1-v3-unknown-rule-nhimg/java/output",
            List.of("--v3-unknown-floor=medium"));
    static final Step SWAP_RUN2 = new Step("unknown-rule swap run 2: guide-based with v3's rule (unknown factor low 0)",
            "com.nhi.experiment.experiments.runners.ThreeModelRunner", "./run-three-model-java.sh", "swap/run2-nhimg-unknown-rule-v3/java/output",
            List.of("--nhimg-unknown-factor-low=0"));
    static final Step SWAP_RUN3 = new Step("unknown-rule swap run 3: v3 swap paired with guide-based N-S3",
            "com.nhi.experiment.experiments.runners.ThreeModelRunner", "./run-three-model-java.sh", "swap/run3-v3-swap-vs-nhimg-NS3/java/output",
            List.of("--v3-unknown-floor=medium", "--nhimg-variant=N-S3"));

    /** CLI argument list for a step (output directory first, then data, codes and the step's own options). */
    static List<String> args(Step s, Path out, Path data, Path nhimg) {
        List<String> a = new java.util.ArrayList<>();
        a.add(out.toString());
        a.add("--data=" + data);
        a.add("--nhimg=" + nhimg);
        a.addAll(s.extraArgs());
        return a;
    }

    /** Runs one step in-process; returns the lines the runner's main would print. */
    static List<String> run(Step s, Path out, Path data, Path nhimg) {
        if (s == COVERAGE) return new CoverageCompletionRunner().run(out, data, nhimg);
        // Same settings as ThreeModelRunner.parse for these option lists.
        if (s == SWAP_RUN1)
            return new ThreeModelRunner().run(out, data, nhimg, V3ModelConfig.UnknownLikelihoodFloor.MEDIUM,
                    NhimgConfig.primary().withUnknownFactorLow(NhimgConfig.DEFAULT_UNKNOWN_FACTOR_LOW));
        if (s == SWAP_RUN2)
            return new ThreeModelRunner().run(out, data, nhimg, V3ModelConfig.UnknownLikelihoodFloor.NONE,
                    NhimgConfig.primary().withUnknownFactorLow(0));
        if (s == SWAP_RUN3)
            return new ThreeModelRunner().run(out, data, nhimg, V3ModelConfig.UnknownLikelihoodFloor.MEDIUM, NhimgConfig.nS3());
        throw new IllegalArgumentException("unknown step " + s.name());
    }
}
