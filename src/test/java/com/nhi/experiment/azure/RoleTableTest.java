package com.nhi.experiment.azure;

import com.nhi.experiment.models.common.Provenance;
import com.nhi.experiment.models.common.V3Signal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The role-to-class table aligned with the rulings of 2026-11-24 (Accepted 2026-11-25). Hand-worked expectations, on patched copies
 * of the synthetic fixture (made-up IDs): a data-read role on a target the register declares confidential scores D4.1 = 50 whatever
 * the need; a secrets-management role whose delete action the declared need does not include scores D4.3 = 25; a role not in the
 * table is never scored silently.
 */
class RoleTableTest {

    static Path patched(Path tmp, String file, String from, String to) throws IOException {
        Path ex = tmp.resolve("export");
        ShortWindowTest.copyTree(LabExtractionTest.EXPORT, ex);
        Path f = ex.resolve(file);
        String t = Files.readString(f);
        assertTrue(t.contains(from), "fixture changed: " + from);
        Files.writeString(f, t.replace(from, to));
        return ex;
    }

    static Path declared(Path tmp, String... fromTo) throws IOException {
        String t = Files.readString(LabExtractionTest.DECLARED);
        for (int i = 0; i < fromTo.length; i += 2) {
            assertTrue(t.contains(fromTo[i]), "fixture changed: " + fromTo[i]);
            t = t.replace(fromTo[i], fromTo[i + 1]);
        }
        Files.createDirectories(tmp);
        Path d = tmp.resolve("declared.json");
        Files.writeString(d, t);
        return d;
    }

    static LabExtractionRunner.Result run(Path ex, Path decl) {
        return LabExtractionRunner.run(ex, LabExtractionTest.MAPPING, decl, RuleSet.loadDefault(), PseudonymiserTest.KEY, "DG9");
    }

    static LabCell cell(LabExtractionRunner.Result r, String replay, String card, V3Signal s) {
        return LabExtractionTest.card(r.cardsByReplay().get(replay), card).cells().get(s);
    }

    @Test void tableHoldsTheFiveBuiltRoleFamilies() {
        RuleSet r = RuleSet.loadDefault();
        RuleSet.RoleClass reader = r.roleClass("role_classes", "Storage Blob Data Reader").orElseThrow();
        assertEquals(1, reader.capabilityClass());
        assertTrue(reader.dataRead());
        assertEquals(Set.of("read"), reader.actions());
        RuleSet.RoleClass officer = r.roleClass("role_classes", "Key Vault Secrets Officer").orElseThrow();
        assertEquals(2, officer.capabilityClass());
        assertTrue(officer.sensitiveRead());
        assertEquals(Set.of("read", "update", "delete"), officer.actions());
        assertTrue(r.roleClass("role_classes", "Not A Listed Role").isEmpty());
        assertEquals(50, r.d41Score(2));
        assertEquals(50, r.d41SensitiveReadScore());
        assertNull(r.d41Score(1), "C1 has no score of its own: the 50 for a read comes from the sensitivity of the data");
    }

    @Test void blobDataReaderOnConfidentialDataScoresD41At50AndD43At0(@TempDir Path tmp) throws IOException {
        // Patch NHI02 (card L02): Contributor-class role replaced by Storage Blob Data Reader; the fixture declares APP03 confidential, need C1.
        Path ex = patched(tmp, "arm/roles-11111111-1111-4111-8111-000000000002-t3.json", "Storage Blob Data Contributor", "Storage Blob Data Reader");
        var r = run(ex, LabExtractionTest.DECLARED);
        LabCell d41 = cell(r, "BASE", "L02", V3Signal.D4_1), d43 = cell(r, "BASE", "L02", V3Signal.D4_3);
        assertEquals(Provenance.S, d41.provenance());
        assertEquals(50, d41.fileValue(), "read of confidential data = 50 whatever the need");
        assertTrue(d41.declared() && d41.sources().contains("DES"), "the 50 rests on the declared sensitivity");
        assertEquals(Provenance.S0, d43.provenance());
        assertEquals(0, d43.fileValue(), "granted class C1 = required class C1, scope is the target itself, actions within need");
        // telemetry-only view: the declared sensitivity is gone, so the read has no score (not M: the role is still observed)
        LabCell d41dg9 = cell(r, "DG9", "L02", V3Signal.D4_1);
        assertFalse(d41dg9.scored());
        assertFalse(d41dg9.sources().contains("DES"));
    }

    @Test void blobDataReaderOnInternalDataIsNotScored(@TempDir Path tmp) throws IOException {
        Path ex = patched(tmp, "arm/roles-11111111-1111-4111-8111-000000000002-t3.json", "Storage Blob Data Contributor", "Storage Blob Data Reader");
        var r = run(ex, declared(tmp, "\"data_sensitivity\": \"confidential\"},\n    \"NHI03\"", "\"data_sensitivity\": \"internal\"},\n    \"NHI03\""));
        assertFalse(cell(r, "BASE", "L02", V3Signal.D4_1).scored(), "internal data: C1 has no ruled score");
    }

    @Test void secretsOfficerWithTheDeleteActionOutsideTheNeedScoresD43At25(@TempDir Path tmp) throws IOException {
        // Patch NHI10 (card L10) to look like the vault identity: Secrets Officer on the vault, need C2 (read, update), reads secret values by need.
        Path ex = patched(tmp, "arm/roles-11111111-1111-4111-8111-000000000010-t4.json", "Key Vault Secrets User", "Key Vault Secrets Officer");
        Path decl = declared(tmp, "\"primary_target\": \"APP02\", \"workload\": \"APP02\", \"required_class\": \"C1\", \"needs_escalation\": false,\n              \"needs_sensitive_read\": false,",
                "\"primary_target\": \"APP05\", \"workload\": \"APP02\", \"required_class\": \"C2\", \"needs_escalation\": false,\n              \"needs_sensitive_read\": true, \"needed_actions\": [\"read\", \"update\"],");
        var r = run(ex, decl);
        LabCell d41 = cell(r, "BASE", "L10", V3Signal.D4_1), d43 = cell(r, "BASE", "L10", V3Signal.D4_3);
        assertEquals(50, d41.fileValue(), "secret values are sensitive cleartext; C2 data-plane change");
        assertEquals(Provenance.S, d43.provenance());
        assertEquals(25, d43.fileValue(), "same class (C2), delete is allowed but not needed: surplus within the required class");
        assertEquals(List.of("delete", "read", "update"), new ArrayList<>((Collection<?>) d43.raw().get("granted_actions_at_highest_class")));
        assertTrue(d43.reason().contains("actions beyond the declared need"));

        // the same role with a need that includes delete: no surplus
        Path decl2 = declared(tmp.resolve("b"), "\"primary_target\": \"APP02\", \"workload\": \"APP02\", \"required_class\": \"C1\", \"needs_escalation\": false,\n              \"needs_sensitive_read\": false,",
                "\"primary_target\": \"APP05\", \"workload\": \"APP02\", \"required_class\": \"C2\", \"needs_escalation\": false,\n              \"needs_sensitive_read\": true, \"needed_actions\": [\"read\", \"update\", \"delete\"],");
        assertEquals(0, cell(run(ex, decl2), "BASE", "L10", V3Signal.D4_3).fileValue());

        // no declared actions: no surplus is claimed from the table (the declared need must state them)
        Path decl3 = declared(tmp.resolve("c"), "\"primary_target\": \"APP02\", \"workload\": \"APP02\", \"required_class\": \"C1\", \"needs_escalation\": false,\n              \"needs_sensitive_read\": false,",
                "\"primary_target\": \"APP05\", \"workload\": \"APP02\", \"required_class\": \"C2\", \"needs_escalation\": false,\n              \"needs_sensitive_read\": true,");
        assertEquals(0, cell(run(ex, decl3), "BASE", "L10", V3Signal.D4_3).fileValue());
    }

    @Test void roleNotInTheTableIsFlaggedForReviewAndNeverScoredSilently(@TempDir Path tmp) throws IOException {
        Path ex = patched(tmp, "arm/roles-11111111-1111-4111-8111-000000000004-t1.json", "\"Reader\"", "\"Frobnicator Role\"");
        var r = run(ex, LabExtractionTest.DECLARED);
        LabCard card = LabExtractionTest.card(r.cardsByReplay().get("BASE"), "L04");
        assertTrue(card.findings().stream().anyMatch(f -> f.startsWith("ROLE-REVIEW:")), "flagged for the researcher's review");
        LabCell d41 = card.cells().get(V3Signal.D4_1);
        assertFalse(d41.scored(), "a role outside the table is not given a score by the parser");
        assertTrue(d41.raw().containsKey("roles_for_researcher_review"));
        assertEquals("unclassified", ((Map<?, ?>) ((List<?>) d41.raw().get("grants")).get(0)).get("class"));
        r.files().forEach((name, text) -> assertFalse(text.contains("Frobnicator"), "role name pseudonymised in " + name));
    }
    @Test void declaredDatabaseGrantStandsInAndIsRemovedInTheTelemetryOnlyView(@TempDir Path tmp) throws IOException {
        // Accepted 2026-11-25 (Q131, option C). NHI01 (card L01) targets the SQL database; in-database roles are not in the export.
        String label = "declared (database grant not observed)";
        Path decl = declared(tmp, "\"type\": \"SPS\", \"primary_target\": \"APP06\",",
                "\"type\": \"SPS\", \"database_grant\": {\"class\": \"C1\", \"sensitive_read\": true, \"actions\": [\"read\"]}, \"primary_target\": \"APP06\",");
        var r = run(LabExtractionTest.EXPORT, decl);
        LabCell d41 = cell(r, "BASE", "L01", V3Signal.D4_1), d43 = cell(r, "BASE", "L01", V3Signal.D4_3);
        assertEquals(Provenance.S, d41.provenance());
        assertEquals(50, d41.fileValue(), "declared regulated read stands in for the unobserved database grant");
        assertEquals(label, d41.evidenceClass());
        assertEquals(label, d43.evidenceClass());
        assertTrue(d41.declared() && d43.declared());
        assertFalse(d41.raw().containsKey("parts_not_read") && d41.raw().get("parts_not_read").toString().contains("SQL"));
        assertTrue(r.files().get("lab_cards_telemetry_plus_declared.json").contains(label), "the label survives into the output");
        // telemetry-only view: removed like every declared input; the existing floor rule applies (range from the observed roles, floor unscored here)
        LabCell t41 = cell(r, "DG9", "L01", V3Signal.D4_1);
        assertNotEquals(label, t41.evidenceClass());
        assertFalse(t41.scored(), "observed read-only role is C1: unscored floor, ceiling open");
        assertEquals(Provenance.R, t41.provenance());
        assertTrue(t41.raw().get("parts_not_read").toString().contains("SQL in-database roles"));
        assertFalse(r.files().get("lab_cards_telemetry_only.json").contains(label));
        assertEquals(Provenance.M, cell(r, "DG9", "L01", V3Signal.D4_3).provenance());
    }
    static final String OBS = "observed (researcher catalog query)", DECL = "declared (database grant not observed)";
    static final String STAND_IN = "\"type\": \"SPS\", \"database_grant\": {\"class\": \"C1\", \"sensitive_read\": true, \"actions\": [\"read\"]}, \"primary_target\": \"APP06\",";

    static Path withCatalog(Path tmp, String catalogJson, boolean standIn) throws IOException {
        return declared(tmp, "\"schema\": \"nhi-lab-declared-v1\",", "\"schema\": \"nhi-lab-declared-v1\", \"catalog_check\": " + catalogJson + ",",
                "\"type\": \"SPS\", \"primary_target\": \"APP06\",", standIn ? STAND_IN : "\"type\": \"SPS\", \"primary_target\": \"APP06\",");
    }

    static final String CAT_SAME = "{\"date\": \"2026-11-25\", \"identities\": {\"NHI01\": {\"class\": \"C1\", \"sensitive_read\": true, \"actions\": [\"read\"], \"offset_hours_before_cutoff\": 12}}}";

    @Test void catalogCheckHasPriorityAndIsKeptInTheTelemetryOnlyView(@TempDir Path tmp) throws IOException {
        var r = run(LabExtractionTest.EXPORT, withCatalog(tmp, CAT_SAME, true));
        LabCell d41 = cell(r, "BASE", "L01", V3Signal.D4_1);
        assertEquals(50, d41.fileValue());
        assertEquals(OBS, d41.evidenceClass(), "catalog beats the declared stand-in");
        assertTrue(d41.sources().contains("CAT"));
        assertEquals(12L, d41.raw().get("catalog_check_offset_hours_before_cutoff"), "time as an offset from the cut-off");
        assertEquals(OBS, cell(r, "BASE", "L01", V3Signal.D4_3).evidenceClass());
        assertTrue(r.files().get("run_manifest.json").contains("\"catalog_check_date\": \"2026-11-25\""), "date recorded once");
        LabCell t41 = cell(r, "DG9", "L01", V3Signal.D4_1);
        // Q145 (2026-11-27): the class stays (observed); the sensitive-read flag is dropped, so C1 is an unscored floor here.
        assertEquals(Provenance.R, t41.provenance());
        assertFalse(t41.scored());
        assertEquals("C1", t41.raw().get("highest_class"));
        assertEquals(OBS, t41.evidenceClass());
        assertFalse(t41.declared());
        assertEquals(Provenance.M, cell(r, "DG9", "L01", V3Signal.D4_3).provenance(), "D4.3 needs the declared need, which that view removes");
        assertTrue(LabExtractionTest.card(r.cardsByReplay().get("BASE"), "L01").findings().stream().noneMatch(f -> f.startsWith("DECLARED-VS-OBSERVED")));
        assertFalse(r.files().get("lab_cards_telemetry_only.json").contains(DECL));
    }

    @Test void withoutACatalogCheckTheDeclaredStandInIsTheFallback(@TempDir Path tmp) throws IOException {
        var r = run(LabExtractionTest.EXPORT, withCatalog(tmp, "{\"date\": \"2026-11-25\", \"identities\": {}}", true));
        assertEquals(DECL, cell(r, "BASE", "L01", V3Signal.D4_1).evidenceClass());
        assertNotEquals(DECL, cell(r, "DG9", "L01", V3Signal.D4_1).evidenceClass());
    }

    @Test void aCatalogCheckThatDiffersFromTheRegisterIsFlagged(@TempDir Path tmp) throws IOException {
        String cat = "{\"date\": \"2026-11-25\", \"identities\": {\"NHI01\": {\"class\": \"C2\", \"sensitive_read\": true, \"actions\": [\"read\", \"update\"], \"offset_hours_before_cutoff\": 12}}}";
        var r = run(LabExtractionTest.EXPORT, withCatalog(tmp, cat, true));
        LabCard c = LabExtractionTest.card(r.cardsByReplay().get("BASE"), "L01");
        assertTrue(c.findings().stream().anyMatch(f -> f.startsWith("DECLARED-VS-OBSERVED") && f.contains("declared C1") && f.contains("observed C2")));
        assertEquals(OBS, c.cells().get(V3Signal.D4_1).evidenceClass());
        assertEquals(50, c.cells().get(V3Signal.D4_1).fileValue(), "observed grant used, not corrected");
        assertEquals(50, c.cells().get(V3Signal.D4_3).fileValue(), "C2 granted against a declared C1 need: one class above");
    }

    static final String Q145 = "catalog sensitive-read flag treated as declared in telemetry-only view (Q145, 2026-11-27)";
    static String cat(String cls, boolean sens, String actions) {
        return "{\"date\": \"2026-11-25\", \"identities\": {\"NHI01\": {\"class\": \"" + cls + "\", \"sensitive_read\": " + sens
                + ", \"actions\": " + actions + ", \"offset_hours_before_cutoff\": 12}}}";
    }

    @Test void telemetryOnlyViewDropsTheCatalogSensitiveReadFlagAndKeepsClassAndActions(@TempDir Path tmp) throws IOException {
        var yes = run(LabExtractionTest.EXPORT, withCatalog(tmp, cat("C1", true, "[\"read\"]"), false));
        LabCell b = cell(yes, "BASE", "L01", V3Signal.D4_1), t = cell(yes, "DG9", "L01", V3Signal.D4_1);
        assertEquals(50, b.fileValue(), "base view keeps the flag");
        assertFalse(b.reason().contains("Q145"));
        assertEquals(Provenance.R, t.provenance());
        assertFalse(t.scored(), "C1 has no ruled score without the flag");
        assertEquals("C1", t.raw().get("highest_class"));
        assertTrue(t.raw().get("sensitive_read").toString().startsWith("M:"));
        assertTrue(t.raw().get("parts_not_read").toString().contains("sensitive-read flag"));
        assertTrue(t.reason().endsWith(Q145), t.reason());
        assertTrue(t.sources().contains("CAT"));
        assertEquals(OBS, t.evidenceClass());
    }

    @Test void telemetryOnlyViewIsTheSameWhateverTheCatalogFlagSaysAndOtherViewsAreUnchanged(@TempDir Path tmp) throws IOException {
        var yes = run(LabExtractionTest.EXPORT, withCatalog(tmp, cat("C1", true, "[\"read\"]"), false));
        var no = run(LabExtractionTest.EXPORT, withCatalog(tmp.resolve("n"), cat("C1", false, "[\"read\"]"), false));
        assertEquals(yes.files().get("lab_cards_telemetry_only.json"), no.files().get("lab_cards_telemetry_only.json"));
        assertNotEquals(yes.files().get("lab_cards_telemetry_plus_declared.json"), no.files().get("lab_cards_telemetry_plus_declared.json"));
        // a source-removal replay that keeps the declared inputs still sees the flag
        var all = LabExtractionRunner.run(LabExtractionTest.EXPORT, LabExtractionTest.MAPPING, withCatalog(tmp.resolve("a"), cat("C1", true, "[\"read\"]"), false),
                RuleSet.loadDefault(), PseudonymiserTest.KEY, "DG1");
        assertEquals(50, cell(all, "DG1", "L01", V3Signal.D4_1).fileValue());
        assertFalse(cell(all, "DG1", "L01", V3Signal.D4_1).reason().contains("Q145"));
    }

    @Test void whenTheClassAloneScoresTheFlagChangesOnlyTheRawFieldAndReason(@TempDir Path tmp) throws IOException {
        var r = run(LabExtractionTest.EXPORT, withCatalog(tmp, cat("C2", true, "[\"read\", \"update\"]"), false));
        LabCell b = cell(r, "BASE", "L01", V3Signal.D4_1), t = cell(r, "DG9", "L01", V3Signal.D4_1);
        assertEquals(50, t.fileValue());
        assertEquals(b.provenance(), t.provenance());
        assertFalse(t.raw().containsKey("parts_not_read"));
        assertTrue(t.reason().endsWith(Q145));
    }
}
