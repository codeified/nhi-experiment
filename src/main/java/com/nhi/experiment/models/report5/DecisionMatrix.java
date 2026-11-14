package com.nhi.experiment.models.report5;

import java.util.Map;

/** Fixed NHI5 five-by-five ordinal likelihood/consequence decision matrix. */
public final class DecisionMatrix {
    public static final String UNRESOLVED = "UNRESOLVED";
    public static final String EVIDENCE_GAP_ACTION = "INVESTIGATE — EVIDENCE_GAP";
    private static final int[] ANCHORS = {0, 25, 50, 75, 100};
    private static final String[][] MATRIX = {
            {"LOW", "MONITOR_REMEDIATE", "MONITOR_REMEDIATE", "INVESTIGATE", "INVESTIGATE"},
            {"MONITOR_REMEDIATE", "MONITOR_REMEDIATE", "INVESTIGATE", "INVESTIGATE", "HIGH"},
            {"MONITOR_REMEDIATE", "INVESTIGATE", "INVESTIGATE", "HIGH", "HIGH"},
            {"INVESTIGATE", "INVESTIGATE", "HIGH", "HIGH", "CRITICAL"},
            {"INVESTIGATE", "HIGH", "HIGH", "CRITICAL", "CRITICAL"}
    };
    private static final Map<String, Integer> SEVERITY = Map.of(
            "LOW", 0, "MONITOR_REMEDIATE", 1, "INVESTIGATE", 2, "HIGH", 3, "CRITICAL", 4);

    private DecisionMatrix() { }

    public static String lookup(int likelihood, int consequence) {
        return MATRIX[indexOf(likelihood)][indexOf(consequence)];
    }

    public static int severity(String category) {
        Integer value = SEVERITY.get(category);
        if (value == null) throw new IllegalArgumentException("Unknown risk category: " + category);
        return value;
    }

    public static boolean isAnchor(double score) {
        for (int anchor : ANCHORS) if (Double.compare(score, anchor) == 0) return true;
        return false;
    }

    public static int[] anchors() { return ANCHORS.clone(); }

    private static int indexOf(int score) {
        for (int i = 0; i < ANCHORS.length; i++) if (ANCHORS[i] == score) return i;
        throw new IllegalArgumentException("L and C must use 0/25/50/75/100 anchors; got " + score);
    }
}
