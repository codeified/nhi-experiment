package com.nhi.experiment.experiments.runners;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Test helper: lines of the runner outputs that can depend on the guide-based shift rule (Q67 ruling, 2026-11-14).
 * Output recorded before the ruling (legacy rule) and output under the Q67 rule must be equal on every other line.
 * Dependent lines: guide-based rows and summaries of the shift families F4-N-a, F4-N-b and F4-dim-N; the run-summary
 * totals of perturbation rows; the guide-based status-count line of the coverage run; the Q67 line itself.
 */
public final class GuideShiftLines {

    private static final Pattern SHIFT_ROW = Pattern.compile("nhimg.*(,F4-N-a,|,F4-N-b,|,F4-dim-N,)");
    private static final Pattern SHIFT_SUMMARY_TEXT = Pattern.compile("^\\s+nhimg-based\\s.*(F4-N-a|F4-N-b|F4-dim-N)\\s");
    private static final Pattern STATUS_COUNTS_TEXT = Pattern.compile("^\\s+nhimg-based\\s.*\\sT\\s+\\d+\\s+NO\\s+\\d+");

    private GuideShiftLines() { }

    public static boolean dependent(String line) {
        return SHIFT_ROW.matcher(line).find() || SHIFT_SUMMARY_TEXT.matcher(line).find() || STATUS_COUNTS_TEXT.matcher(line).find()
                || line.startsWith("Perturbation protocol: ") || line.startsWith("STEPS 2-3, 5-6 - perturbation rows: ")
                || line.contains("Guide-based shift rule Q67");
    }

    public static List<String> independent(Path file) throws IOException {
        return Files.readAllLines(file).stream().filter(l -> !dependent(l)).toList();
    }

    /** Equal on every line that cannot depend on the guide-based shift rule. */
    public static void assertEqualExceptGuideShift(Path expected, Path actual, String message) throws IOException {
        assertEquals(independent(expected), independent(actual), message);
    }
}
