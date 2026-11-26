package com.nhi.experiment.azure;

import com.nhi.experiment.models.common.Provenance;
import com.nhi.experiment.models.common.V3Signal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The shortened-window rule (Accepted 2026-11-25). Cut-off of the fixtures is 2026-12-01T00:00:00Z, W = 30 days, slack 1 day.
 * Expected values are worked out by hand: a table whose earliest record is T-4d has a 4-day window; D2.3 is then at most 25
 * (Report 5 Appendix A8: 1-29 days since last activity), and only when the inactivity is abnormal for the expected cadence.
 */
class ShortWindowTest {

    static void copyTree(Path from, Path to) throws IOException {
        try (Stream<Path> w = Files.walk(from)) {
            for (Path p : (Iterable<Path>) w::iterator) {
                Path d = to.resolve(from.relativize(p).toString());
                if (Files.isDirectory(p)) Files.createDirectories(d); else Files.copy(p, d, StandardCopyOption.REPLACE_EXISTING);
            }
        }
    }

    /** Copy of the fixture export with the earliest record of one table moved (and optionally retention/latest changed). */
    static Path variant(Path tmp, String table, String earliest, String latest, Integer retention, String retentionFile) throws IOException {
        Path ex = tmp.resolve("export");
        copyTree(LabExtractionTest.EXPORT, ex);
        Path cov = ex.resolve("coverage/" + table + ".json");
        String t = Files.readString(cov);
        if (earliest != null) t = t.replaceAll("\"Earliest\": \"[^\"]*\"", "\"Earliest\": \"" + earliest + "\"");
        if (latest != null) t = t.replaceAll("\"Latest\": \"[^\"]*\"", "\"Latest\": \"" + latest + "\"");
        Files.writeString(cov, t);
        if (retention != null) {
            Path r = ex.resolve("retention/" + retentionFile + ".json");
            Files.writeString(r, Files.readString(r).replaceAll("\"retentionInDays\": \\d+", "\"retentionInDays\": " + retention));
        }
        return ex;
    }

    static Path declaredWithCadence(Path tmp) throws IOException {
        Path d = tmp.resolve("declared.json");
        Files.writeString(d, Files.readString(LabExtractionTest.DECLARED).replace("\"type\": \"AGT\",", "\"type\": \"AGT\", \"expected_cadence\": \"regular\","));
        return d;
    }

    static List<LabCard> run(Path export, Path declared, RuleSet rules) {
        return LabExtractionRunner.run(export, LabExtractionTest.MAPPING, declared, rules, PseudonymiserTest.KEY, "none")
                .cardsByReplay().get(Replay.BASELINE_ID);
    }

    static LabCell d23(List<LabCard> cards, String id) { return LabExtractionTest.card(cards, id).cells().get(V3Signal.D2_3); }

    @Test void tableThatDoesNotCoverTheWholeWindowIsNoLongerMissing(@TempDir Path tmp) throws IOException {
        Path ex = variant(tmp, "mi_signin", "2026-11-27T00:00:00Z", null, null, null);
        List<LabCard> cards = run(ex, LabExtractionTest.DECLARED, RuleSet.loadDefault());
        // L10 (agent managed identity): no successful sign-in in a 4-day window. Cadence not declared in the fixture: not scored, not M.
        LabCell c = d23(cards, "L10");
        assertEquals(Provenance.R, c.provenance());
        assertFalse(c.scored());
        assertEquals(4L, c.raw().get("days_since_last_success_at_least"), "window = earliest record to T = 4 days");
        assertEquals(true, c.raw().get("short_window"));
        assertTrue(c.reason().contains("expected cadence not declared"));
        assertTrue(LabExtractionTest.card(cards, "L10").findings().stream().anyMatch(f -> f.startsWith("window: MI-SI window shortened to 4 days (of 30)")),
                "the shortened window is stated on the card");
    }

    @Test void dormantWithRegularCadenceInAShortWindowScoresAtMost25(@TempDir Path tmp) throws IOException {
        Path ex = variant(tmp, "mi_signin", "2026-11-27T00:00:00Z", null, null, null);
        LabCell c = d23(run(ex, declaredWithCadence(tmp), RuleSet.loadDefault()), "L10");
        assertEquals(Provenance.S, c.provenance());
        assertEquals(25, c.fileValue(), "1-29 days supports 25, never 50 (30-89 days)");
        assertTrue(c.declared(), "the cadence is a declared input: removed in the telemetry-only view");
        assertEquals(true, c.raw().get("short_window"));
        assertTrue(c.sources().containsAll(List.of("MI-SI", "DES")));
        // a 28.75-day window (28 whole days) is outside the 1-day slack, so it is shortened, and it still supports at most 25
        Path ex29 = variant(tmp.resolve("b"), "mi_signin", "2026-11-02T06:00:00Z", null, null, null);
        LabCell c29 = d23(run(ex29, declaredWithCadence(tmp), RuleSet.loadDefault()), "L10");
        assertEquals(25, c29.fileValue());
        assertEquals(28L, c29.raw().get("window_days"));
    }

    @Test void windowUnderOneDayCannotSupportTheD23Table(@TempDir Path tmp) throws IOException {
        Path ex = variant(tmp, "mi_signin", "2026-11-30T12:00:00Z", null, null, null);
        LabCell c = d23(run(ex, declaredWithCadence(tmp), RuleSet.loadDefault()), "L10");
        assertEquals(Provenance.R, c.provenance());
        assertFalse(c.scored());
        assertEquals(0L, c.raw().get("window_days"));
    }

    @Test void telemetryOnlyViewDropsTheDeclaredCadence(@TempDir Path tmp) throws IOException {
        Path ex = variant(tmp, "mi_signin", "2026-11-27T00:00:00Z", null, null, null);
        var r = LabExtractionRunner.run(ex, LabExtractionTest.MAPPING, declaredWithCadence(tmp), RuleSet.loadDefault(), PseudonymiserTest.KEY, "DG9");
        LabCell c = d23(r.cardsByReplay().get("DG9"), "L10");
        assertFalse(c.scored(), "no declared cadence in the telemetry-only view: abnormal inactivity cannot be judged");
        assertFalse(c.sources().contains("DES"));
    }

    @Test void fullWindowIsUnchangedAndNotFlagged() {
        List<LabCard> cards = run(LabExtractionTest.EXPORT, LabExtractionTest.DECLARED, RuleSet.loadDefault());
        LabCell c = d23(cards, "L10");
        assertEquals(Provenance.R, c.provenance());
        assertEquals(30, c.raw().get("days_since_last_success_at_least"));
        assertNull(c.raw().get("short_window"));
        assertNull(c.raw().get("window_days_by_shortened_source"));
    }

    @Test void d3SignalsFromAShortenedWindowAreFlaggedShortWindow() {
        List<LabCard> cards = run(LabExtractionTest.EXPORT, LabExtractionTest.DECLARED, RuleSet.loadDefault());
        // Fixture design: the SQL table starts 11 days before T (shortened); the other resource logs cover 30 days.
        boolean any = false;
        for (LabCard card : cards)
            for (V3Signal s : List.of(V3Signal.D3_1, V3Signal.D3_2, V3Signal.D3_3)) {
                LabCell c = card.cells().get(s);
                boolean usesSql = c.sources().contains("SQL");
                assertEquals(usesSql ? Boolean.TRUE : null, c.raw().get("short_window"), card.cardId() + " " + s.id());
                if (usesSql) { any = true; assertEquals(Map.of("SQL", 11L), c.raw().get("window_days_by_shortened_source")); }
            }
        assertTrue(any, "the fixture has at least one D3 cell that reads the SQL table");
        for (LabCard card : cards)
            for (V3Signal s : V3Signal.values())
                if (!List.of(V3Signal.D3_1, V3Signal.D3_2, V3Signal.D3_3, V3Signal.D2_3).contains(s))
                    assertNull(card.cells().get(s).raw().get("short_window"), "only D3 and D2.3 carry the short-window flag");
    }

    @Test void retentionShorterThanTheWindowShortensIt(@TempDir Path tmp) throws IOException {
        // Keep the earliest record at T-30d but declare 3 days of retention: the table can hold only the last 3 days.
        Path ex = variant(tmp, "mi_signin", null, null, 3, "AADManagedIdentitySignInLogs");
        LabCard l10 = LabExtractionTest.card(run(ex, LabExtractionTest.DECLARED, RuleSet.loadDefault()), "L10");
        assertEquals(3L, l10.cells().get(V3Signal.D2_3).raw().get("window_days"));
        assertTrue(l10.findings().stream().anyMatch(f -> f.contains("MI-SI window shortened to 3 days") && f.contains("retention 3 days")));
    }

    @Test void tableWithNoRecordNearTheCutOffIsStillMissing(@TempDir Path tmp) throws IOException {
        Path ex = variant(tmp, "mi_signin", "2026-11-27T00:00:00Z", "2026-11-28T00:00:00Z", null, null);
        LabCell c = d23(run(ex, declaredWithCadence(tmp), RuleSet.loadDefault()), "L10");
        assertEquals(Provenance.M, c.provenance(), "ingestion stopped three days before T: not a window, a gap");
        // an empty table
        Path ex2 = variant(tmp.resolve("b"), "mi_signin", null, null, null, null);
        try { Files.writeString(ex2.resolve("coverage/mi_signin.json"), "[{\"Earliest\": null, \"Latest\": null, \"Rows\": \"0\"}]"); }
        catch (IOException e) { throw new IllegalStateException(e); }
        assertEquals(Provenance.M, d23(run(ex2, declaredWithCadence(tmp), RuleSet.loadDefault()), "L10").provenance());
    }

    @Test void auditRotationPathStillWorksWhenTheActivityListIsRestored() {
        RuleSet withAudit = RuleSet.load(LabExtractionTest.FIX.resolve("rules-with-audit-activities.json"));
        assertFalse(withAudit.credentialChangeActivities().isEmpty());
        assertTrue(RuleSet.loadDefault().credentialChangeActivities().isEmpty(), "Accepted 2026-11-25: the list is empty in the real rule set");
        LabCell c = LabExtractionTest.card(run(LabExtractionTest.EXPORT, LabExtractionTest.DECLARED, withAudit), "L01").cells().get(V3Signal.D1_2);
        assertTrue(c.sources().contains("AUD"));
        assertNotNull(c.raw().get("rotations_in_window"));
        assertEquals(Map.of("AUD", 6L), c.raw().get("window_days_by_shortened_source"),
                "fixture audit table: retention 7 days, earliest 6 days 20 hours before T");
    }
    @Test void earliestRecordWithinTheOneDaySlackIsAFullWindow(@TempDir Path tmp) throws IOException {
        Path ex = variant(tmp, "mi_signin", "2026-11-02T00:00:00Z", null, null, null);   // exactly T-29d = T-W+1 day
        LabCell c = d23(run(ex, declaredWithCadence(tmp), RuleSet.loadDefault()), "L10");
        assertEquals(Provenance.R, c.provenance(), "full window: unchanged behaviour, floor not scored");
        assertNull(c.raw().get("short_window"));
    }
}
