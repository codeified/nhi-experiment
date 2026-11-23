package com.nhi.experiment.azure;

import java.nio.file.Path;
import java.util.*;

/**
 * Declared design inputs transcribed from the committed design-intent register, by research ID (no Azure names or
 * IDs). Under P-064 the need (F4, F5), criticality (F7), data sensitivity (F8) and declared workload (F11) are coded
 * S with source "declared" and are removed in the telemetry-only view (DG9). The identity type (F2) is kept in that
 * view: it is used only to recognise an agent's managed identity, which telemetry cannot tell apart.
 */
public final class DeclaredInputs {

    public static final Set<String> TYPES = Set.of("SPS", "SPC", "FED", "SMI", "UMI", "AGT");

    public record Identity(String type, String primaryTarget, String workload, Integer requiredClass,
                           boolean needStated, Boolean needsEscalation, Boolean needsSensitiveRead,
                           String criticalityTier, Integer criticalityNumber, String dataSensitivity) { }

    private final String registerCommit;
    private final Map<String, Identity> byResearchId;

    public DeclaredInputs(String registerCommit, Map<String, Identity> byResearchId) {
        this.registerCommit = registerCommit;
        this.byResearchId = Map.copyOf(byResearchId);
    }

    public static DeclaredInputs load(Path path) {
        Map<?, ?> root = Json.obj(Json.read(path), "declared");
        Map<String, Identity> m = new LinkedHashMap<>();
        Json.obj(root.get("identities"), "identities").forEach((k, v) -> {
            Map<?, ?> e = Json.obj(v, String.valueOf(k));
            String type = Json.str(e, "type");
            if (type == null || !TYPES.contains(type)) throw new IllegalStateException(k + ": type must be one of " + TYPES);
            String req = Json.str(e, "required_class");
            Integer cls = null;
            boolean stated = req != null && req.matches("C[0-4]");
            if (stated) cls = req.charAt(1) - '0';
            else if (req != null && !req.equalsIgnoreCase("Not stated"))
                throw new IllegalStateException(k + ": required_class must be C0-C4 or \"Not stated\"");
            m.put(String.valueOf(k), new Identity(type, Json.str(e, "primary_target"), Json.str(e, "workload"), cls, stated,
                    Json.bool(e, "needs_escalation"), Json.bool(e, "needs_sensitive_read"),
                    Json.str(e, "criticality_tier"), Json.integer(e, "criticality_number"), Json.str(e, "data_sensitivity")));
        });
        return new DeclaredInputs(Json.str(root, "register_commit"), m);
    }

    public String registerCommit() { return registerCommit; }
    public Optional<Identity> of(String researchId) { return Optional.ofNullable(byResearchId.get(researchId)); }
}
