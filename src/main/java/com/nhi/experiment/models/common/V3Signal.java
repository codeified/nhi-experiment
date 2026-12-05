package com.nhi.experiment.models.common;

import java.util.Arrays;

/**
 * The 17 model v3 signals (SPEC_v3 section 2). D2.4 is merged into D1.2 and D3.4 into D3.2;
 * D4.3 is new. D4.1 and D4.2 move from likelihood to impact (capability).
 */
public enum V3Signal {
    D1_1("D1.1", "Mechanism strength", Role.HYGIENE),
    D1_2("D1.2", "Credential validity and renewal", Role.HYGIENE),
    D1_3("D1.3", "Sharing and reuse", Role.HYGIENE),
    D2_1("D2.1", "Workload association", Role.HYGIENE),
    D2_2("D2.2", "Ownership", Role.HYGIENE),
    D2_3("D2.3", "Dormancy", Role.HYGIENE),
    D3_1("D3.1", "Volume and rate", Role.ACTIVITY),
    D3_2("D3.2", "Sequence and tool-use deviation", Role.ACTIVITY),
    D3_3("D3.3", "Network location", Role.ACTIVITY),
    D4_1("D4.1", "Permission depth", Role.CAPABILITY),
    D4_2("D4.2", "Boundary crossing", Role.CAPABILITY),
    D4_3("D4.3", "Least-privilege gap", Role.PRIVILEGE_GAP),
    D5_1("D5.1", "Network exposure", Role.EXPOSURE),
    D5_2("D5.2", "Credential leakage", Role.EXPOSURE),
    D5_3("D5.3", "Federation and trust", Role.EXPOSURE),
    D6_1("D6.1", "Target criticality", Role.CONSEQUENCE),
    D6_2("D6.2", "Asset consequence", Role.CONSEQUENCE);

    /** How a signal enters the calculation (SPEC_v3 section 3). */
    public enum Role { HYGIENE, PRIVILEGE_GAP, ACTIVITY, EXPOSURE, CAPABILITY, CONSEQUENCE }

    private final String id;
    private final String displayName;
    private final Role role;

    V3Signal(String id, String displayName, Role role) {
        this.id = id;
        this.displayName = displayName;
        this.role = role;
    }

    public String id() { return id; }
    public String displayName() { return displayName; }
    public Role role() { return role; }
    /** Parent dimension label, e.g. "D4". */
    public String dimension() { return id.substring(0, 2); }

    public static V3Signal fromId(String id) {
        return Arrays.stream(values())
                .filter(signal -> signal.id.equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown v3 signal id: " + id));
    }
}
