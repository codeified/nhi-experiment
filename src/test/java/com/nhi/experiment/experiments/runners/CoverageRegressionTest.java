package com.nhi.experiment.experiments.runners;

import com.nhi.experiment.data.NhimgCardLoader;
import com.nhi.experiment.data.V3DatasetLoader;
import com.nhi.experiment.experiments.perturbation.PerturbationProtocol.GuideShiftRule;
import com.nhi.experiment.models.guidebased.NhimgConfig;
import com.nhi.experiment.models.v3.V3ModelConfig.UnknownLikelihoodFloor;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Regression for the coverage completion: with the new code present, the existing three-model pipeline reproduces the
 * recorded first-pass folder byte for byte, and the "before relabelling" summary of the new runner (all rows, NHIMG flags
 * held fixed) reproduces the recorded first-pass summary byte for byte. The intended differences (status column, T-only
 * rates, NHIMG flag rule) appear only in the new runner's other files.
 *
 * <p>Since the researcher's Q67 ruling (2026-11-14) the default guide-based shift rule is {@code Q67}; the recorded
 * folders predate it, so the byte-for-byte comparisons run under {@code CLIP_0_9_LEGACY}, and separate tests show that the
 * Q67 default differs from the legacy rule only on guide-based shift lines ({@link GuideShiftLines}).
 */
class CoverageRegressionTest {

    static final Path FIRST_PASS = Path.of("results", "2026-11-11-three-model-first-pass", "java", "output");
    static final Path COVERAGE = Path.of("results", "2026-11-13-coverage-completion", "java", "output");
    static final Path SWAP = Path.of("results", "2026-11-13-unknown-rule-swap");
    static final Path NS3 = Path.of("results", "2026-11-13-unknown-rule-swap-ns3-pairing", "run3-v3-swap-vs-nhimg-NS3", "java", "output");
    /** The recorded folders above were produced on the pre-recode inputs; the pre-2026-12-05 copy is kept with the 2026-12-05 run. */
    static final Path PRE_RECODE = Path.of("results", "2026-12-05-behavior-recode-11cards", "before_inputs", "scenarios_v3_signals_pre-2026-12-05.json");
    @TempDir static Path tmp;
    static Path coverageOut, coverageQ67;

    @BeforeAll static void runCoverage() {
        coverageOut = tmp.resolve("coverage");
        new CoverageCompletionRunner(GuideShiftRule.CLIP_0_9_LEGACY).run(coverageOut, PRE_RECODE, NhimgCardLoader.DEFAULT_PATH);
        coverageQ67 = tmp.resolve("coverage-q67");
        new CoverageCompletionRunner().run(coverageQ67, PRE_RECODE, NhimgCardLoader.DEFAULT_PATH);
    }

    static List<Path> list(Path dir) throws IOException {
        try (Stream<Path> s = Files.list(dir)) { return s.sorted().toList(); }
    }

    static void assertByteIdentical(Path recordedDir, Path outDir) throws IOException {
        List<Path> recorded = list(recordedDir);
        assertEquals(recorded.stream().map(p -> p.getFileName().toString()).toList(), list(outDir).stream().map(p -> p.getFileName().toString()).toList());
        for (Path p : recorded) assertEquals(-1L, Files.mismatch(p, outDir.resolve(p.getFileName())), recordedDir + " " + p.getFileName());
    }

    /** Under the legacy rule the coverage run equals the recorded coverage folder byte for byte (all 18 files). */
    @Test void legacyRuleCoverageIsByteIdenticalToRecordedFolder() throws IOException {
        assumeTrue(Files.isDirectory(COVERAGE), "recorded coverage folder not present");
        assertByteIdentical(COVERAGE, coverageOut);
    }

    /** Under the legacy rule the swap runs 1 to 3 equal their recorded folders byte for byte. */
    @Test void legacyRuleSwapRunsAreByteIdenticalToRecordedFolders() throws IOException {
        assumeTrue(Files.isDirectory(SWAP) && Files.isDirectory(NS3), "recorded swap folders not present");
        ThreeModelRunner legacy = new ThreeModelRunner(GuideShiftRule.CLIP_0_9_LEGACY);
        Path r1 = tmp.resolve("swap1"), r2 = tmp.resolve("swap2"), r3 = tmp.resolve("swap3");
        legacy.run(r1, PRE_RECODE, NhimgCardLoader.DEFAULT_PATH, UnknownLikelihoodFloor.MEDIUM, 3);
        legacy.run(r2, PRE_RECODE, NhimgCardLoader.DEFAULT_PATH, UnknownLikelihoodFloor.NONE, 0);
        legacy.run(r3, PRE_RECODE, NhimgCardLoader.DEFAULT_PATH, UnknownLikelihoodFloor.MEDIUM, NhimgConfig.nS3());
        assertByteIdentical(SWAP.resolve("run1-v3-unknown-rule-nhimg/java/output"), r1);
        assertByteIdentical(SWAP.resolve("run2-nhimg-unknown-rule-v3/java/output"), r2);
        assertByteIdentical(NS3, r3);
    }

    /** The Q67 default differs from the legacy rule only on guide-based shift lines, and it does differ there. */
    @Test void q67DefaultDiffersFromLegacyOnlyOnGuideShiftLines() throws IOException {
        Path q = tmp.resolve("three-model-q67"), l = tmp.resolve("three-model-legacy");
        new ThreeModelRunner().run(q, PRE_RECODE, NhimgCardLoader.DEFAULT_PATH);
        new ThreeModelRunner(GuideShiftRule.CLIP_0_9_LEGACY).run(l, PRE_RECODE, NhimgCardLoader.DEFAULT_PATH);
        int differing = 0;
        for (Path[] pair : List.of(new Path[]{l, q}, new Path[]{coverageOut, coverageQ67})) {
            assertEquals(list(pair[0]).stream().map(Path::getFileName).toList(), list(pair[1]).stream().map(Path::getFileName).toList());
            for (Path p : list(pair[0])) {
                Path o = pair[1].resolve(p.getFileName());
                GuideShiftLines.assertEqualExceptGuideShift(p, o, p.getFileName().toString());
                if (Files.mismatch(p, o) != -1L) differing++;
            }
        }
        assertTrue(differing > 0, "the Q67 rule changed no output");
        assertTrue(Files.readString(q.resolve("run_summary.txt")).contains("Guide-based shift rule Q67"));
        assertFalse(Files.readString(l.resolve("run_summary.txt")).contains("Guide-based shift rule Q67"));
    }

    @Test void threeModelRunnerDefaultIsByteIdenticalToFirstPass() throws IOException {
        assumeTrue(Files.isDirectory(FIRST_PASS), "recorded first-pass folder not present");
        Path out = tmp.resolve("three-model");
        new ThreeModelRunner(GuideShiftRule.CLIP_0_9_LEGACY).run(out, PRE_RECODE, NhimgCardLoader.DEFAULT_PATH);
        List<Path> recorded;
        try (Stream<Path> s = Files.list(FIRST_PASS)) { recorded = s.sorted().toList(); }
        assertEquals(11, recorded.size());
        for (Path p : recorded) assertEquals(-1L, Files.mismatch(p, out.resolve(p.getFileName())), p.getFileName().toString());
    }

    @Test void beforeRelabellingSummaryEqualsFirstPassSummary() throws IOException {
        assumeTrue(Files.isDirectory(FIRST_PASS), "recorded first-pass folder not present");
        assertEquals(-1L, Files.mismatch(FIRST_PASS.resolve("perturbation_summary.csv"),
                coverageOut.resolve("perturbation_summary_before_relabelling.csv")));
    }

    /** The v3 / weighted-average rows of the new runs file equal the first-pass rows in every shared column. */
    @Test void sharedRowsUnchangedForV3AndWeightedAverage() throws IOException {
        assumeTrue(Files.isDirectory(FIRST_PASS), "recorded first-pass folder not present");
        List<String> old = Files.readAllLines(FIRST_PASS.resolve("perturbation_runs.csv"));
        List<String> neu = Files.readAllLines(coverageOut.resolve("perturbation_runs.csv"));
        List<String> oldSig = old.stream().filter(l -> l.startsWith("v3,") || l.startsWith("weighted-average,")).toList();
        List<String> newSig = neu.stream().filter(l -> l.startsWith("v3,") || l.startsWith("weighted-average,"))
                .map(CoverageRegressionTest::dropNewColumns).toList();
        assertEquals(oldSig.size(), newSig.size());
        assertEquals(oldSig, newSig);
    }

    /** New columns: patternSet (2), status (9), flagRule (30); removing them gives the first-pass column layout. */
    static String dropNewColumns(String line) {
        String[] f = line.split(",", -1);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < f.length; i++) {
            if (i == 1 || i == 8 || i == 29) continue;
            if (sb.length() > 0) sb.append(',');
            sb.append(f[i]);
        }
        return sb.toString();
    }

    @Test void mseRegressionLineReportsNoMismatch() throws IOException {
        String summary = Files.readString(coverageQ67.resolve("run_summary.txt"));
        assertTrue(summary.contains("64 card x definition results, 0 mismatches; eligible 16 (V3MseAnalysis 16)"), summary);
    }
}
