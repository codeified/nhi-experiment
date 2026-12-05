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
                           String criticalityTier, Integer criticalityNumber, String dataSensitivity,
                           String expectedCadence, List<String> neededActions, DbGrant databaseGrant,
                           Integer assetConsequence, List<Target> additionalTargets) {
        /** Identity without an asset-consequence value or further targets (single declared target). */
        public Identity(String type, String primaryTarget, String workload, Integer requiredClass,
                        boolean needStated, Boolean needsEscalation, Boolean needsSensitiveRead,
                        String criticalityTier, Integer criticalityNumber, String dataSensitivity,
                        String expectedCadence, List<String> neededActions, DbGrant databaseGrant) {
            this(type, primaryTarget, workload, requiredClass, needStated, needsEscalation, needsSensitiveRead,
                    criticalityTier, criticalityNumber, dataSensitivity, expectedCadence, neededActions, databaseGrant, null, List.of());
        }

        /** Every target whose consequence the identity can reach: the primary target first, then the additional ones (Q129). */
        public List<Target> allTargets() {
            List<Target> l = new ArrayList<>();
            l.add(new Target(primaryTarget, criticalityTier, criticalityNumber, dataSensitivity, assetConsequence));
            l.addAll(additionalTargets);
            return l;
        }
    }

    /** Declared consequence inputs of one target: tier (D6.1), data sensitivity category and declared asset-consequence value (D6.2). */
    public record Target(String target, String criticalityTier, Integer criticalityNumber, String dataSensitivity, Integer assetConsequence) { }

    /** Declared database grant (register "granted access"), a stand-in because in-database roles are not in the export (Q131, option C). */
    public record DbGrant(int capabilityClass, boolean sensitiveRead, List<String> actions) { }

    private final String registerCommit;
    private final Map<String, Identity> byResearchId;
    private final Map<String, DbGrant> catalog = new LinkedHashMap<>();
    private final Map<String, Long> catalogOffsetHours = new LinkedHashMap<>();
    private String catalogDate;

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
                    Json.str(e, "criticality_tier"), Json.integer(e, "criticality_number"), Json.str(e, "data_sensitivity"),
                    Json.str(e, "expected_cadence"), actions(e.get("needed_actions"), String.valueOf(k)), dbGrant(e.get("database_grant"), String.valueOf(k)),
                    Json.integer(e, "asset_consequence"), targets(e.get("additional_targets"), String.valueOf(k))));
        });
        DeclaredInputs di = new DeclaredInputs(Json.str(root, "register_commit"), m);
        // Optional catalog check (researcher's read-only database catalog queries; research IDs only; amends Q131, Accepted 2026-11-25).
        if (root.get("catalog_check") != null) {
            Map<?, ?> cc = Json.obj(root.get("catalog_check"), "catalog_check");
            di.catalogDate = Json.str(cc, "date");
            Json.obj(cc.get("identities"), "catalog_check.identities").forEach((k, v) -> {
                Map<?, ?> e = Json.obj(v, String.valueOf(k));
                di.catalog.put(String.valueOf(k), dbGrant(e, String.valueOf(k)));
                Integer off = Json.integer(e, "offset_hours_before_cutoff");
                if (off != null) di.catalogOffsetHours.put(String.valueOf(k), off.longValue());
            });
        }
        return di;
    }

    private static final Set<String> ACTIONS = Set.of("read", "update", "delete");

    /** Optional list of data-plane action classes the declared need covers; null if not declared. */
    private static List<String> actions(Object o, String id) {
        if (o == null) return null;
        List<String> l = Json.list(o, id + ".needed_actions").stream().map(String::valueOf).toList();
        for (String a : l) if (!ACTIONS.contains(a)) throw new IllegalStateException(id + ": needed_actions must be from " + ACTIONS);
        return l;
    }

    /** Optional further targets the identity can reach (Q129): each with its own tier, sensitivity and asset consequence. */
    private static List<Target> targets(Object o, String id) {
        if (o == null) return List.of();
        List<Target> l = new ArrayList<>();
        for (Map<?, ?> t : Json.rows(o, id + ".additional_targets"))
            l.add(new Target(Json.str(t, "target"), Json.str(t, "criticality_tier"), Json.integer(t, "criticality_number"),
                    Json.str(t, "data_sensitivity"), Json.integer(t, "asset_consequence")));
        return List.copyOf(l);
    }

    private static DbGrant dbGrant(Object o, String id) {
        if (o == null) return null;
        Map<?, ?> m = Json.obj(o, id + ".database_grant");
        String c = Json.str(m, "class");
        if (c == null || !c.matches("C[0-4]")) throw new IllegalStateException(id + ": database_grant.class must be C0-C4");
        return new DbGrant(c.charAt(1) - '0', Boolean.TRUE.equals(Json.bool(m, "sensitive_read")), actions(m.get("actions"), id + ".database_grant"));
    }

    /** The catalog check for an identity (not removed in the telemetry-only view). */
    public Optional<DbGrant> catalogOf(String researchId) { return Optional.ofNullable(catalog.get(researchId)); }
    public Long catalogOffsetHours(String researchId) { return catalogOffsetHours.get(researchId); }
    public String catalogDate() { return catalogDate; }

    public String registerCommit() { return registerCommit; }
    public Optional<Identity> of(String researchId) { return Optional.ofNullable(byResearchId.get(researchId)); }
}
