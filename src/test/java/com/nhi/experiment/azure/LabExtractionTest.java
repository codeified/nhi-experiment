package com.nhi.experiment.azure;

import com.nhi.experiment.models.common.Provenance;
import com.nhi.experiment.models.common.V3Signal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Extraction on the synthetic export (src/test/resources/azure-fixtures). The baseline table below was worked out by
 * hand from the fixture design (make_fixtures.py) and the rules in the register, section 2.2; it is not a copy of
 * program output.
 */
class LabExtractionTest {

    static final Path FIX = Path.of("src/test/resources/azure-fixtures");
    static final Path EXPORT = FIX.resolve("export-basic");
    static final Path MAPPING = FIX.resolve("mapping.json");
    static final Path DECLARED = FIX.resolve("declared.json");

    static LabExtractionRunner.Result run(String replays) {
        return LabExtractionRunner.run(EXPORT, MAPPING, DECLARED, RuleSet.loadDefault(), PseudonymiserTest.KEY, replays);
    }

    /** Compact form of one card: "D1.1:S=50" scored, "D1.2:R*" not scored, "D3.2:M". */
    static String compact(LabCard c) {
        return c.cells().values().stream().map(x -> x.signal().id() + ":" + x.provenance()
                + (x.scored() ? (x.fileValue() instanceof Integer v && v != 0 ? "=" + v
                : x.fileValue() instanceof List<?> l ? "=" + l.get(0) + "-" + l.get(1) : "") : "*"))
                .collect(Collectors.joining(" "));
    }

    static LabCard card(List<LabCard> cards, String id) {
        return cards.stream().filter(c -> c.cardId().equals(id)).findFirst().orElseThrow();
    }

    @Test void baselineMatchesHandWorkedTable() {
        Map<String, String> expected = new LinkedHashMap<>();
        expected.put("L01", "D1.1:S=50 D1.2:S=50 D1.3:S* D2.1:S* D2.2:S* D2.3:S* D3.1:S* D3.2:M D3.3:S* D4.1:R* D4.2:S0 D4.3:R=0-100 D5.1:M D5.2:M D5.3:S0 D6.1:S=75 D6.2:S=75");
        expected.put("L02", "D1.1:S=25 D1.2:S* D1.3:S* D2.1:M D2.2:S* D2.3:S* D3.1:S* D3.2:S* D3.3:S* D4.1:S=50 D4.2:S0 D4.3:S=50 D5.1:S* D5.2:M D5.3:S0 D6.1:S* D6.2:S*");
        expected.put("L03", "D1.1:S* D1.2:S0 D1.3:S* D2.1:S* D2.2:S* D2.3:S* D3.1:S* D3.2:S* D3.3:S* D4.1:S* D4.2:S* D4.3:S=75 D5.1:M D5.2:S0 D5.3:S* D6.1:S=50 D6.2:M");
        expected.put("L04", "D1.1:S0 D1.2:S0 D1.3:S0 D2.1:S* D2.2:S* D2.3:S* D3.1:S* D3.2:M D3.3:M D4.1:S* D4.2:S0 D4.3:S0 D5.1:S* D5.2:S0 D5.3:S0 D6.1:S=25 D6.2:S*");
        expected.put("L05", "D1.1:S0 D1.2:S0 D1.3:S* D2.1:S* D2.2:S* D2.3:S* D3.1:S* D3.2:M D3.3:S* D4.1:S* D4.2:S0 D4.3:M D5.1:R* D5.2:S0 D5.3:S0 D6.1:S=50 D6.2:S*");
        expected.put("L10", "D1.1:S0 D1.2:S0 D1.3:R* D2.1:S* D2.2:S* D2.3:R* D3.1:S* D3.2:R* D3.3:S* D4.1:S=50 D4.2:S0 D4.3:S=50 D5.1:S* D5.2:S0 D5.3:S0 D6.1:S=75 D6.2:S=75");
        List<LabCard> cards = run("none").cardsByReplay().get(Replay.BASELINE_ID);
        assertEquals(List.copyOf(expected.keySet()), cards.stream().map(LabCard::cardId).toList());
        for (LabCard c : cards) assertEquals(expected.get(c.cardId()), compact(c), c.cardId());
        assertEquals(List.of("SPS", "SPC", "FED", "SMI", "UMI", "AGT"), cards.stream().map(LabCard::typeUsed).toList(),
                "one identity per type; type read from telemetry, AGT from the declared type");
        assertTrue(cards.stream().flatMap(c -> c.findings().stream()).allMatch(f -> f.startsWith("window: ")),
                "declared types agree with telemetry; the only findings are the shortened-window statements");
    }

    @Test void q130ScoresNhi01AndNhi02SecretValidityAndNothingElse() {
        LabCell c = card(run("none").cardsByReplay().get(Replay.BASELINE_ID), "L01").cells().get(V3Signal.D1_2);
        assertEquals(Provenance.S, c.provenance());
        assertTrue(c.scored());
        assertEquals(50, c.fileValue(), "fixture secret 2026-01-01 to 2027-01-01 = 365 days, over 90");
        assertTrue(c.reason().startsWith("Q130"));
        assertEquals(Set.of("NHI01", "NHI02"), RuleSet.loadDefault().d12ScoredResearchIds(), "post-export extension to NHI02, ruling 2026-11-27");
        LabCell l02 = card(run("none").cardsByReplay().get(Replay.BASELINE_ID), "L02").cells().get(V3Signal.D1_2);
        assertFalse(l02.scored(), "fixture L02 holds a certificate only, no active secret: the same condition is not met, so it stays raw (the real L02 holds secrets)");
        RuleSet noRule = RuleSet.load(FIX.resolve("rules-with-audit-activities.json"));
        assertNull(noRule.d12LongLivedSecretScore(), "a rule set without the Q130 keys leaves D1.2 unscored");
    }

    @Test void handWorkedRawQuantities() {
        List<LabCard> cards = run("none").cardsByReplay().get(Replay.BASELINE_ID);
        Map<String, Object> d12 = card(cards, "L01").cells().get(V3Signal.D1_2).raw();
        assertEquals(365L, d12.get("max_lifetime_days"), "2026-01-01 to 2027-01-01");
        assertEquals(334L, d12.get("max_age_days_at_T"), "2026-01-01 to cut-off 2026-12-01");
        assertTrue(String.valueOf(d12.get("rotations_in_window")).startsWith("M"), "credential-change activity list is empty by ruling: rotation history is not observed");
        assertFalse(card(cards, "L01").cells().get(V3Signal.D1_2).sources().contains(LabSource.AUDIT.key()), "audit log is not read for D1.2");
        assertEquals(2L, card(cards, "L02").cells().get(V3Signal.D2_3).raw().get("days_since_last_success"));
        assertEquals(30, card(cards, "L10").cells().get(V3Signal.D2_3).raw().get("days_since_last_success_at_least"));
        assertEquals(List.of("azure"), card(cards, "L03").cells().get(V3Signal.D3_3).raw().get("ip_classes"), "ASN 8075 is Azure-owned in the draft");
        assertEquals(List.of("private"), card(cards, "L05").cells().get(V3Signal.D3_3).raw().get("ip_classes"));
        assertEquals("IP empty on all rows", card(cards, "L04").cells().get(V3Signal.D3_3).reason());
        assertEquals(2L, card(cards, "L05").cells().get(V3Signal.D1_3).raw().get("attachments"));
        assertEquals(true, card(cards, "L03").cells().get(V3Signal.D5_3).raw().get("all_pipelines_grant"));
        assertTrue(card(cards, "L10").cells().get(V3Signal.D4_3).reason().contains("sensitive read beyond need"));
        assertTrue(card(cards, "L03").cells().get(V3Signal.D4_3).reason().contains("administrative surplus"));
        assertTrue(card(cards, "L05").cells().get(V3Signal.D4_3).reason().contains("Q89"), "unstated need is M, not A");
        assertTrue(card(cards, "L01").cells().get(V3Signal.D4_1).raw().get("parts_not_read").toString().contains("SQL in-database"));
    }

    @Test void neverAssumedNormal() {
        for (List<LabCard> cards : run("all").cardsByReplay().values())
            for (LabCard c : cards)
                for (LabCell cell : c.cells().values()) assertNotEquals(Provenance.A, cell.provenance(), c.cardId() + " " + cell.signal().id());
        assertThrows(IllegalArgumentException.class, () -> new LabCell(V3Signal.D3_1, Provenance.A, 0, 0, true, Map.of(), List.of(), "x", false, "x"));
    }

    @Test void scoredCellsAreOnAnchorsAndUnscoredCellsCarryRawQuantities() {
        for (List<LabCard> cards : run("all").cardsByReplay().values())
            for (LabCard c : cards)
                for (LabCell cell : c.cells().values()) {
                    if (cell.scored()) {
                        Object v = cell.fileValue();
                        List<?> vals = v instanceof List<?> l ? l : List.of(v);
                        for (Object x : vals) assertTrue(Set.of(0, 25, 50, 75, 100).contains(x), c.cardId() + " " + cell.signal().id());
                    } else {
                        assertNull(cell.fileValue());
                        assertFalse(cell.raw().isEmpty(), "not-scored cell needs its raw quantity: " + c.cardId() + " " + cell.signal().id());
                    }
                }
    }

    @Test void allowListFilterDropsEveryUnlistedPrincipal() {
        LabExtractionRunner.Result r = run("all");
        String manifest = r.files().get("run_manifest.json");
        for (String what : List.of("\"sp_signin rows\": 1", "\"directory files\": 1", "\"arm files\": 1", "\"audit rows\": 1", "\"hosting resources\": 1"))
            assertTrue(manifest.contains(what), what);
        String outsiderLabel = new Pseudonymiser(PseudonymiserTest.KEY).label(Pseudonymiser.Field.PRINCIPAL, "99999999-9999-4999-8999-999999999999");
        for (Map.Entry<String, String> f : r.files().entrySet()) {
            String text = f.getValue();
            if (!f.getKey().equals("run_manifest.json"))
                assertFalse(text.contains(outsiderLabel), "outsider appears in " + f.getKey());
            assertFalse(text.contains("99999999") || text.contains("11111111-") || text.contains("rg-fixture") || text.contains("fixture-tenant"),
                    "raw identifier in " + f.getKey());
        }
        assertEquals(6, r.cardsByReplay().get(Replay.BASELINE_ID).size());
    }

    @Test void cardFileHasScenarioShapeWithLabIdsOnly() {
        String json = run("none").files().get("lab_cards_telemetry_plus_declared.json");
        Map<?, ?> root = Json.obj(com.nhi.experiment.models.report5.pipeline.Nhi5DatasetLoader.parseJson(json), "root");
        assertEquals(17, ((List<?>) root.get("signals")).size());
        Map<?, ?> sc = Json.obj(root.get("scenarios"), "scenarios");
        assertTrue(sc.keySet().stream().allMatch(k -> String.valueOf(k).matches("L(0[1-9]|10)")), "never S01-S30");
        for (Object v : sc.values()) {
            Map<?, ?> card = Json.obj(v, "card");
            assertEquals(card.get("arm1"), card.get("arm2"), "need is declared, so the arms are equal (E0.6)");
            assertEquals(17, Json.obj(card.get("arm1"), "arm1").size());
        }
        assertTrue(json.contains("\"status\": \"final, frozen 2026-11-27"));
    }

    @Test void runsAreDeterministic() {
        assertEquals(run("all").files(), run("all").files());
    }

    @Test void refusesExportHoldingASecretValue(@TempDir Path tmp) throws Exception {
        assertThrows(ExportSnapshot.SecretInExportException.class, () -> LabExtractionRunner.run(FIX.resolve("export-with-secret"),
                MAPPING, DECLARED, RuleSet.loadDefault(), PseudonymiserTest.KEY, "none"));
        for (String bad : List.of("[{\"keyId\": \"k\", \"hint\": \"abc\"}]", "[{\"note\": \"-----BEGIN PRIVATE KEY-----\"}]",
                "{\"appSettings\": [{\"name\": \"X\", \"value\": \"y\"}]}")) {
            Path d = Files.createTempDirectory(tmp, "exp");
            Files.writeString(d.resolve("manifest.json"), "{\"cutoff_utc\": \"2026-12-01T00:00:00Z\"}");
            Files.createDirectories(d.resolve("directory"));
            Files.writeString(d.resolve("directory/secrets-11111111-1111-4111-8111-000000000001.json"), bad);
            assertThrows(ExportSnapshot.SecretInExportException.class,
                    () -> LabExtractionRunner.run(d, MAPPING, DECLARED, RuleSet.loadDefault(), PseudonymiserTest.KEY, "none"), bad);
        }
    }

    @Test void leakCheckStopsOutputsHoldingIdentifiers() {
        LeakCheck leak = new LeakCheck(List.of("fixture-tenant.example"), RuleSet.loadDefault().leakCheckAllowedTokens());
        run("all").files().forEach((name, text) -> assertEquals(List.of(), leak.scan(name, text), name));
    }

    @Test void mappingRefusesIdsOutsideTheScopeRuling() {
        assertThrows(IllegalStateException.class, () -> new LabMapping("t", "s", "rg", List.of(),
                List.of(new LabMapping.Identity("NHI11", "x", List.of())), Map.of()));
        assertThrows(IllegalStateException.class, () -> new LabMapping("t", "s", "rg", List.of(),
                List.of(), Map.of("APP09", "/subscriptions/x")));
    }

    @Test void rawInputsMustStayOutsideTheRepository(@TempDir Path tmp) {
        Path repo = Path.of(".").toAbsolutePath().normalize();
        Path outside = tmp.resolve("export");
        LabExtractionRunner.checkPaths(repo, EXPORT, MAPPING, repo.resolve("target/x"));          // fixtures allowed
        LabExtractionRunner.checkPaths(repo, outside, tmp.resolve("m.json"), repo.resolve("results/x"));
        assertThrows(IllegalStateException.class, () -> LabExtractionRunner.checkPaths(repo, repo.resolve("docs"), tmp.resolve("m.json"), tmp));
        assertThrows(IllegalStateException.class, () -> LabExtractionRunner.checkPaths(repo, outside, repo.resolve("mapping.json"), tmp));
        assertThrows(IllegalStateException.class, () -> LabExtractionRunner.checkPaths(repo, outside, tmp.resolve("m.json"), repo.resolve("src")));
    }

    @Test void ruleSetIsMarkedFinal() {
        RuleSet r = RuleSet.loadDefault();
        assertEquals("lab-rules-1.1", r.version());
        assertTrue(r.status().startsWith("final, frozen 2026-11-27"));
    }
}
