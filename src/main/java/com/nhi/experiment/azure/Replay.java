package com.nhi.experiment.azure;

import java.time.Duration;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * One extraction view on the same export: sources excluded, lookback window, snapshot delay. The baseline is
 * telemetry plus declared inputs; DG1-DG9 are the protocol's degradation set (section 8), replayed subtractively.
 */
public record Replay(String id, String label, Set<LabSource> excluded, Integer windowDays, Duration delay) {

    public Replay {
        excluded = Collections.unmodifiableSet(excluded.isEmpty() ? EnumSet.noneOf(LabSource.class) : EnumSet.copyOf(excluded));
        if (delay == null) delay = Duration.ZERO;
    }

    public static final String BASELINE_ID = "BASE";

    public static Replay baseline() {
        return new Replay(BASELINE_ID, "telemetry_plus_declared", Set.of(), null, Duration.ZERO);
    }

    public static Replay excluding(String id, String label, LabSource... sources) {
        return new Replay(id, label, Set.of(sources), null, Duration.ZERO);
    }

    /** True if the replay removes sources only (no window or delay change); cross-check 2 applies to these. */
    public boolean isSourceRemoval() { return !excluded.isEmpty() && windowDays == null && delay.isZero(); }

    public boolean excludes(LabSource s) { return excluded.contains(s); }

    /** DG1-DG9 as declared in the protocol (DG3 split into a/b/c; DG5 run at each window in the rule set). */
    public static List<Replay> degradations(RuleSet rules) {
        List<Replay> list = new java.util.ArrayList<>();
        list.add(excluding("DG1", "sign_in_logs_removed", LabSource.SP_SIGNIN, LabSource.MI_SIGNIN));
        list.add(excluding("DG2", "audit_logs_removed", LabSource.AUDIT));
        list.add(excluding("DG3a", "key_vault_logs_removed", LabSource.KEYVAULT));
        list.add(excluding("DG3b", "storage_logs_removed", LabSource.STORAGE));
        list.add(excluding("DG3c", "sql_logs_removed", LabSource.SQL));
        list.add(excluding("DG4", "activity_log_removed", LabSource.ACTIVITY));
        for (int w : rules.dg5Windows())
            list.add(new Replay("DG5-" + w, "lookback_" + w + "_days", Set.of(), w, Duration.ZERO));
        list.add(new Replay("DG6", "snapshot_delay_" + rules.dg6DelayMinutes() + "_minutes", Set.of(), null,
                Duration.ofMinutes(rules.dg6DelayMinutes())));
        list.add(excluding("DG7", "directory_config_removed", LabSource.DIRECTORY));
        list.add(excluding("DG8", "arm_config_removed", LabSource.ARM));
        list.add(telemetryOnly());
        return list;
    }

    /** DG9: declared design inputs removed (the telemetry-only view). */
    public static Replay telemetryOnly() { return excluding("DG9", "telemetry_only", LabSource.DECLARED); }

    public static Replay byId(String id, RuleSet rules) {
        if (BASELINE_ID.equals(id)) return baseline();
        return degradations(rules).stream().filter(r -> r.id().equalsIgnoreCase(id)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown replay id: " + id));
    }
}
