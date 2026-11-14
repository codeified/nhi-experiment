package com.nhi.experiment.experiments.runners;

import com.nhi.experiment.data.NhimgCardLoader;
import com.nhi.experiment.data.V3DatasetLoader;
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
 */
class CoverageRegressionTest {

    static final Path FIRST_PASS = Path.of("results", "2026-11-11-three-model-first-pass", "java", "output");
    @TempDir static Path tmp;
    static Path coverageOut;

    @BeforeAll static void runCoverage() {
        coverageOut = tmp.resolve("coverage");
        new CoverageCompletionRunner().run(coverageOut, V3DatasetLoader.DEFAULT_PATH, NhimgCardLoader.DEFAULT_PATH);
    }

    @Test void threeModelRunnerDefaultIsByteIdenticalToFirstPass() throws IOException {
        assumeTrue(Files.isDirectory(FIRST_PASS), "recorded first-pass folder not present");
        Path out = tmp.resolve("three-model");
        new ThreeModelRunner().run(out, V3DatasetLoader.DEFAULT_PATH, NhimgCardLoader.DEFAULT_PATH);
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
        String summary = Files.readString(coverageOut.resolve("run_summary.txt"));
        assertTrue(summary.contains("64 card x definition results, 0 mismatches; eligible 16 (V3MseAnalysis 16)"), summary);
    }
}
