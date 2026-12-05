package com.nhi.experiment.azure;

import com.nhi.experiment.models.common.Provenance;
import com.nhi.experiment.models.common.V3Signal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pre-parse test (critique 2026-11-26, issue 4): the parser run on a synthetic export shaped like the lab (five identities NHI01,
 * NHI02, NHI06, NHI07, NHI10; the two managed-identity ARM roles built; no ARM role for the database identities; catalog-query
 * records) with declared inputs transcribed from the committed register (azure-lab-register.md, azure-design-intent-register.md).
 * All IDs are made up (the fixture export is reused; its telemetry is not the lab's). Only the role, grant and consequence cells are
 * asserted. The researcher's real declared file is outside the repository and must be checked against this test before the parse.
 */
class LabShapedPreParseTest {

    static final String SUB = "/subscriptions/bbbbbbbb-0000-4000-8000-000000000002/resourceGroups/rg-fixture/providers/";
    static final String KV = SUB + "Microsoft.KeyVault/vaults/kv-app05-fixture", ST = SUB + "Microsoft.Storage/storageAccounts/stapp03fixture";
    static final String OID = "11111111-1111-4111-8111-0000000000";
    static final String OBS = "observed (researcher catalog query)";

    static final String MAPPING = """
            {"schema": "nhi-lab-mapping-v1", "tenant_id": "aaaaaaaa-0000-4000-8000-000000000001",
             "subscription_id": "bbbbbbbb-0000-4000-8000-000000000002", "home_resource_group": "rg-fixture",
             "custom_domains": ["fixture-tenant.example"],
             "identities": [
              {"research_id": "NHI01", "object_id": "%1$s01", "targets": ["APP06"]},
              {"research_id": "NHI02", "object_id": "%1$s02", "targets": ["APP06"]},
              {"research_id": "NHI06", "object_id": "%1$s04", "targets": ["APP05"]},
              {"research_id": "NHI07", "object_id": "%1$s05", "targets": ["APP03"]},
              {"research_id": "NHI10", "object_id": "%1$s10", "targets": ["APP02", "APP06"]}],
             "resources": [
              {"research_id": "APP02", "resource_id": "%2$sMicrosoft.Web/sites/app02-fixture"},
              {"research_id": "APP03", "resource_id": "%3$s"},
              {"research_id": "APP05", "resource_id": "%4$s"},
              {"research_id": "APP06", "resource_id": "%2$sMicrosoft.Sql/servers/sql-fixture/databases/db-app06"}]}
            """.formatted(OID, SUB, ST, KV);

    /** Declared inputs transcribed from the register: research IDs only. NHI10 holds APP02 as primary target and APP06 as a further target (Q129). */
    static final String DECLARED = """
            {"schema": "nhi-lab-declared-v1", "register_commit": "synthetic-test",
             "catalog_check": {"date": "2026-11-25", "identities": {
               "NHI01": {"class": "C1", "sensitive_read": true, "actions": ["read"], "offset_hours_before_cutoff": 12},
               "NHI02": {"class": "C2", "sensitive_read": true, "actions": ["read", "update"], "offset_hours_before_cutoff": 12},
               "NHI10": {"class": "C1", "sensitive_read": true, "actions": ["read"], "offset_hours_before_cutoff": 12}}},
             "identities": {
              "NHI01": {"type": "SPS", "primary_target": "APP06", "workload": null, "required_class": "C1", "needs_escalation": false,
                        "needs_sensitive_read": true, "needed_actions": ["read"], "criticality_tier": "Tier-1",
                        "data_sensitivity": "regulated or highly sensitive", "asset_consequence": 75},
              "NHI02": {"type": "SPC", "primary_target": "APP06", "workload": null, "required_class": "C2", "needs_escalation": false,
                        "needs_sensitive_read": true, "needed_actions": ["read", "update"], "criticality_tier": "Tier-1",
                        "data_sensitivity": "regulated or highly sensitive", "asset_consequence": 75},
              "NHI06": {"type": "SMI", "primary_target": "APP05", "workload": "APP02", "required_class": "C2", "needs_escalation": false,
                        "needs_sensitive_read": true, "needed_actions": ["read", "update"], "criticality_tier": "Tier-1",
                        "data_sensitivity": "confidential", "asset_consequence": @A06@},
              "NHI07": {"type": "UMI", "primary_target": "APP03", "workload": "APP02", "required_class": "C1", "needs_escalation": false,
                        "needs_sensitive_read": true, "needed_actions": ["read"], "expected_cadence": "regular", "criticality_tier": "Tier-1",
                        "data_sensitivity": "confidential", "asset_consequence": 50},
              "NHI10": {"type": "AGT", @NHI10@}}}
            """;

        static final String N10_APP02 = "\"primary_target\": \"APP02\", \"workload\": \"APP02\", \"required_class\": \"C1\", \"needs_escalation\": false, "
            + "\"needs_sensitive_read\": true, \"needed_actions\": [\"read\"], \"criticality_tier\": \"Tier-2\", \"data_sensitivity\": \"confidential\", \"asset_consequence\": 50";
    static final String N10_APP06 = "\"primary_target\": \"APP06\", \"workload\": \"APP02\", \"required_class\": \"C1\", \"needs_escalation\": false, "
            + "\"needs_sensitive_read\": true, \"needed_actions\": [\"read\"], \"criticality_tier\": \"Tier-1\", \"data_sensitivity\": \"regulated or highly sensitive\", \"asset_consequence\": 75";
    static final String ADD_APP06 = ", \"additional_targets\": [{\"target\": \"APP06\", \"criticality_tier\": \"Tier-1\", \"data_sensitivity\": \"regulated or highly sensitive\", \"asset_consequence\": 75}]";
    static final String ADD_APP02 = ", \"additional_targets\": [{\"target\": \"APP02\", \"criticality_tier\": \"Tier-2\", \"data_sensitivity\": \"confidential\", \"asset_consequence\": 50}]";

    static String declared(String nhi10, int asset06) {
        return DECLARED.replace("@NHI10@", nhi10).replace("@A06@", String.valueOf(asset06));
    }

    static String role(String oid, String name, String scope) {
        return "[{\"id\": \"" + scope + "/providers/Microsoft.Authorization/roleAssignments/r" + oid + "\", \"principalId\": \"" + OID + oid
                + "\", \"roleDefinitionName\": \"" + name + "\", \"scope\": \"" + scope + "\", \"condition\": null}]";
    }

    static Path lab(Path tmp) throws IOException {
        Path ex = tmp.resolve("export");
        ShortWindowTest.copyTree(LabExtractionTest.EXPORT, ex);
        Files.writeString(ex.resolve("arm/roles-" + OID + "01-t5.json"), "[]");   // NHI01: no ARM role
        Files.writeString(ex.resolve("arm/roles-" + OID + "02-t3.json"), "[]");   // NHI02: no ARM role
        Files.writeString(ex.resolve("arm/roles-" + OID + "10-t4.json"), "[]");   // NHI10: no ARM role
        Files.writeString(ex.resolve("arm/roles-" + OID + "04-t1.json"), role("04", "Key Vault Secrets Officer", KV));        // NHI06
        Files.writeString(ex.resolve("arm/roles-" + OID + "05-t2.json"), role("05", "Storage Blob Data Reader", ST));         // NHI07
        return ex;
    }

    static LabExtractionRunner.Result run(Path tmp, String declared) throws IOException {
        Path ex = lab(tmp);
        Path m = tmp.resolve("mapping.json"), d = tmp.resolve("declared.json");
        Files.writeString(m, MAPPING);
        Files.writeString(d, declared);
        return LabExtractionRunner.run(ex, m, d, RuleSet.loadDefault(), PseudonymiserTest.KEY, "DG9");
    }

    static LabCell c(LabExtractionRunner.Result r, String replay, String card, V3Signal s) {
        return LabExtractionTest.card(r.cardsByReplay().get(replay), card).cells().get(s);
    }

    @Test void labShapedExportScoresTheRuledValues(@TempDir Path tmp) throws IOException {
        var r = run(tmp, declared(N10_APP02 + ADD_APP06, 50));
        assertEquals(List.of("L01", "L02", "L06", "L07", "L10"), r.cardsByReplay().get("BASE").stream().map(LabCard::cardId).toList());
        for (String id : List.of("L01", "L02", "L06", "L07", "L10")) assertEquals(50, c(r, "BASE", id, V3Signal.D4_1).fileValue(), id + " D4.1");
        Map<String, Integer> d43 = Map.of("L01", 0, "L02", 0, "L06", 25, "L07", 0, "L10", 0);
        d43.forEach((id, v) -> assertEquals(v, c(r, "BASE", id, V3Signal.D4_3).fileValue(), id + " D4.3"));
        Map<String, int[]> d6 = Map.of("L01", new int[]{75, 75}, "L02", new int[]{75, 75}, "L06", new int[]{75, 50},
                "L07", new int[]{75, 50}, "L10", new int[]{75, 75});
        d6.forEach((id, v) -> {
            assertEquals(v[0], c(r, "BASE", id, V3Signal.D6_1).fileValue(), id + " D6.1");
            assertEquals(v[1], c(r, "BASE", id, V3Signal.D6_2).fileValue(), id + " D6.2");
            assertEquals(Provenance.S, c(r, "BASE", id, V3Signal.D6_2).provenance());
        });
        for (String id : List.of("L01", "L02", "L10")) {
            assertEquals(OBS, c(r, "BASE", id, V3Signal.D4_1).evidenceClass(), id);
            assertEquals(OBS, c(r, "BASE", id, V3Signal.D4_3).evidenceClass(), id);
            assertEquals(OBS, c(r, "DG9", id, V3Signal.D4_1).evidenceClass(), id + " kept in the telemetry-only view");
        }
        assertEquals(25, c(r, "BASE", "L06", V3Signal.D4_3).fileValue());
        assertTrue(c(r, "BASE", "L06", V3Signal.D4_3).reason().contains("actions beyond the declared need"));
        assertTrue(LabExtractionTest.card(r.cardsByReplay().get("BASE"), "L06").findings().stream().noneMatch(f -> f.startsWith("ROLE-REVIEW")),
                "both built roles are in the table");
        assertTrue(r.files().get("run_manifest.json").contains("\"catalog_check_date\": \"2026-11-25\""));
        for (String id : List.of("L06", "L07", "L10")) {   // declared consequence is removed in the telemetry-only view
            assertEquals(Provenance.M, c(r, "DG9", id, V3Signal.D6_1).provenance());
            assertEquals(Provenance.M, c(r, "DG9", id, V3Signal.D6_2).provenance());
        }
    }

    @Test void parserD6CellsEqualTheIntentCardCells(@TempDir Path tmp) throws IOException {
        // Critique issue 2: the export parser and the intent cards must not disagree on D6 because of the parser.
        var r = run(tmp, declared(N10_APP02 + ADD_APP06, 50));
        Map<?, ?> sc = Json.obj(Json.obj(Json.read(IntentCardsTest.CARDS), "cards").get("scenarios"), "scenarios");
        for (String id : List.of("L01", "L02", "L06", "L07", "L10")) {
            Map<?, ?> arm = Json.obj(Json.obj(sc.get(id), id).get("arm1"), "arm1");
            for (String sig : List.of("D4.1", "D4.3", "D6.1", "D6.2")) {
                V3Signal v = sig.equals("D4.1") ? V3Signal.D4_1 : sig.equals("D4.3") ? V3Signal.D4_3 : sig.equals("D6.1") ? V3Signal.D6_1 : V3Signal.D6_2;
                assertEquals(((Number) Json.obj(arm.get(sig), sig).get("value")).intValue(), c(r, "BASE", id, v).fileValue(), id + " " + sig);
            }
        }
    }

    @Test void nhi10ScoresTheHighestValueAmongItsTargets(@TempDir Path tmp) throws IOException {
        // Q129 (Accepted 2026-11-25): APP02 (Tier 2, 50/50) and APP06 (Tier 1, 75/75) -> 75/75.
        var r = run(tmp, declared(N10_APP02 + ADD_APP06, 50));
        assertEquals(75, c(r, "BASE", "L10", V3Signal.D6_1).fileValue());
        assertEquals(75, c(r, "BASE", "L10", V3Signal.D6_2).fileValue());
        assertEquals(2, c(r, "BASE", "L10", V3Signal.D6_1).raw().get("targets_considered"));
        // the order of the targets does not matter
        var r2 = run(tmp.resolve("b"), declared(N10_APP06 + ADD_APP02, 50));
        assertEquals(75, c(r2, "BASE", "L10", V3Signal.D6_1).fileValue());
        assertEquals(75, c(r2, "BASE", "L10", V3Signal.D6_2).fileValue());
        // APP02 alone would give 50/50: the maximum is what lifts it
        var r3 = run(tmp.resolve("c"), declared(N10_APP02, 50));
        assertEquals(50, c(r3, "BASE", "L10", V3Signal.D6_1).fileValue());
        assertEquals(50, c(r3, "BASE", "L10", V3Signal.D6_2).fileValue());
    }

    @Test void aDeclaredValueOutsideTheRuledAnchorsIsNotScored(@TempDir Path tmp) throws IOException {
        var r = run(tmp, declared(N10_APP02 + ADD_APP06, 40));
        LabCell d62 = c(r, "BASE", "L06", V3Signal.D6_2);
        assertFalse(d62.scored(), "40 is not a ruled declared value; category 'confidential' has no anchor");
        assertNull(d62.fileValue(), "raw only: no score is written");
    }

    @Test void realDeclaredFileInTheRepositoryIfAnyIsRecorded() throws Exception {
        List<Path> found;
        try (Stream<Path> w = Files.walk(Path.of("."))) {
            found = w.filter(p -> p.getFileName().toString().matches("declared.*\\.json"))
                    .filter(p -> !p.toString().contains("/templates/") && !p.toString().contains("/target/") && !p.toString().contains("/src/test/resources/azure-fixtures/")
                            && !p.toString().contains("/.git/") && !p.toString().contains("/tmp") && !p.toString().contains("/local/"))
                    .toList();
        }
        for (Path p : found) {
            String sha = java.util.HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(p)));
            System.out.println("REAL DECLARED FILE IN REPOSITORY: " + p + " sha256=" + sha);
        }
        assertTrue(found.isEmpty(), "a declared file exists in the repository: add it to this test and record its SHA-256 (found " + found + ")");
    }
}
