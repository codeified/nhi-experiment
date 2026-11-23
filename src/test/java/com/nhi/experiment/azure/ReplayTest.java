package com.nhi.experiment.azure;

import com.nhi.experiment.models.common.Provenance;
import com.nhi.experiment.models.common.V3Signal;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Source-removal replay DG1-DG9 (protocol section 8) on the same synthetic export. Expected changes are worked out
 * by hand from the fixture design. Cross-check 2 (register 2.3): removing a source never moves a cell from M to S/S0.
 */
class ReplayTest {

    static final LabExtractionRunner.Result ALL = LabExtractionTest.run("all");

    static LabCell cell(String replay, String card, V3Signal s) {
        return LabExtractionTest.card(ALL.cardsByReplay().get(replay), card).cells().get(s);
    }

    static void assertProv(String replay, String card, V3Signal s, Provenance p, Object value) {
        LabCell c = cell(replay, card, s);
        assertEquals(p, c.provenance(), replay + " " + card + " " + s.id());
        assertEquals(value, c.fileValue(), replay + " " + card + " " + s.id() + " value");
    }

    /** Cells whose provenance, value or scored flag differ from the baseline. */
    static Set<String> changed(String replay) {
        Set<String> out = new TreeSet<>();
        List<LabCard> base = ALL.cardsByReplay().get(Replay.BASELINE_ID), rep = ALL.cardsByReplay().get(replay);
        for (int i = 0; i < base.size(); i++)
            for (V3Signal s : V3Signal.values()) {
                LabCell a = base.get(i).cells().get(s), b = rep.get(i).cells().get(s);
                if (a.provenance() != b.provenance() || !Objects.equals(a.fileValue(), b.fileValue()) || a.scored() != b.scored())
                    out.add(base.get(i).cardId() + " " + s.id());
            }
        return out;
    }

    @Test void everyDeclaredReplayIsRun() {
        assertEquals(List.of("BASE", "DG1", "DG2", "DG3a", "DG3b", "DG3c", "DG4", "DG5-30", "DG5-7", "DG6", "DG7", "DG8", "DG9"),
                List.copyOf(ALL.cardsByReplay().keySet()));
    }

    @Test void dg1SignInLogsRemoved() {
        assertProv("DG1", "L01", V3Signal.D1_1, Provenance.S, 50);            // configuration still read
        for (V3Signal s : List.of(V3Signal.D1_3, V3Signal.D2_3, V3Signal.D3_1, V3Signal.D3_3)) assertProv("DG1", "L01", s, Provenance.M, 0);
        assertProv("DG1", "L10", V3Signal.D2_3, Provenance.M, 0);             // R (dormant >= 30) becomes M
        assertEquals(Provenance.S, cell("DG1", "L10", V3Signal.D3_3).provenance(), "Key Vault caller addresses remain");
    }

    @Test void dg2AuditRemovedChangesNothingWhenAuditNeverCoveredTheWindow() {
        assertEquals(Set.of(), changed("DG2"));
        assertTrue(cell("DG2", "L01", V3Signal.D1_2).raw().get("rotations_in_window").toString().contains("excluded (DG2)"));
    }

    @Test void dg3ResourceLogsEachAlone() {
        assertEquals(Set.of("L10 D3.1", "L10 D3.2", "L10 D3.3"), changed("DG3a"));
        assertEquals(Set.of("L02 D3.1", "L02 D3.2"), changed("DG3b"));
        assertEquals(Set.of(), changed("DG3c"), "SQL table starts 11 days before T, so it never covered the window");
    }

    @Test void dg4ActivityLogRemoved() {
        assertEquals(Set.of("L03 D3.2"), changed("DG4"));
    }

    @Test void dg5LookbackWindow() {
        assertEquals(Set.of(), changed("DG5-30"), "30 days is the baseline window");
        assertEquals(7, cell("DG5-7", "L10", V3Signal.D2_3).raw().get("days_since_last_success_at_least"));
        assertEquals(Provenance.S, cell("DG5-7", "L01", V3Signal.D1_2).provenance(),
                "7-day audit table covers a 7-day window: rotation history becomes known (window replay, not a source removal)");
        assertEquals(1L, cell("DG5-7", "L01", V3Signal.D1_2).raw().get("rotations_in_window"));
        for (String c : List.of("L01", "L02", "L03", "L04", "L05", "L10"))
            assertEquals(Provenance.M, cell("DG5-7", c, V3Signal.D3_1).provenance(), c + ": 7 days is shorter than the 14-day baseline");
    }

    @Test void dg6SnapshotDelayHidesTheLatestEvents() {
        assertEquals(0L, cell(Replay.BASELINE_ID, "L05", V3Signal.D2_3).raw().get("days_since_last_success"));
        assertEquals(3L, cell("DG6", "L05", V3Signal.D2_3).raw().get("days_since_last_success"), "dormancy can only look older (L5)");
    }

    @Test void dg7DirectoryConfigRemoved() {
        assertProv("DG7", "L01", V3Signal.D1_1, Provenance.R, List.of(50, 100));  // used secret sets a floor
        assertProv("DG7", "L02", V3Signal.D4_1, Provenance.R, List.of(50, 100));  // Graph and directory roles unknown
        assertProv("DG7", "L02", V3Signal.D4_3, Provenance.R, List.of(50, 100));
        assertProv("DG7", "L01", V3Signal.D2_2, Provenance.M, 0);
        assertProv("DG7", "L04", V3Signal.D1_1, Provenance.S0, 0);
        assertEquals("arm", LabExtractionTest.card(ALL.cardsByReplay().get("DG7"), "L04").kindSource(), "type from ARM when the directory is removed");
    }

    @Test void dg8ArmConfigRemoved() {
        for (String c : List.of("L01", "L02", "L03", "L04", "L05", "L10"))
            for (V3Signal s : List.of(V3Signal.D4_1, V3Signal.D4_2, V3Signal.D4_3, V3Signal.D5_1))
                assertProv("DG8", c, s, Provenance.M, 0);
        assertProv("DG8", "L05", V3Signal.D1_3, Provenance.M, 0);
        assertProv("DG8", "L04", V3Signal.D2_1, Provenance.M, 0);
        assertEquals(Provenance.S0, cell("DG8", "L04", V3Signal.D1_1).provenance(), "type still known from the directory");
    }

    @Test void dg9TelemetryOnlyDropsDeclaredInputs() {
        for (String c : List.of("L01", "L02", "L03", "L04", "L05", "L10"))
            for (V3Signal s : List.of(V3Signal.D4_3, V3Signal.D6_1, V3Signal.D6_2)) assertProv("DG9", c, s, Provenance.M, 0);
        assertProv("DG9", "L01", V3Signal.D2_1, Provenance.M, 0);
        for (LabCard c : ALL.cardsByReplay().get("DG9"))
            for (LabCell x : c.cells().values())
                assertFalse(x.sources().contains(LabSource.DECLARED.key()), "declared source used in telemetry-only view: " + c.cardId() + " " + x.signal().id());
        assertEquals("AGT", LabExtractionTest.card(ALL.cardsByReplay().get("DG9"), "L10").typeUsed(), "identity type is kept");
        assertTrue(ALL.files().containsKey("lab_cards_telemetry_only.json"));
    }

    @Test void removingASourceNeverTurnsMissingIntoSupported() {
        assertEquals(List.of(), ALL.crossCheckViolations());
        List<LabCard> base = ALL.cardsByReplay().get(Replay.BASELINE_ID);
        for (Replay r : Replay.degradations(RuleSet.loadDefault())) {
            if (!r.isSourceRemoval()) continue;
            List<LabCard> rep = ALL.cardsByReplay().get(r.id());
            for (int i = 0; i < base.size(); i++)
                for (V3Signal s : V3Signal.values())
                    if (base.get(i).cells().get(s).provenance() == Provenance.M)
                        assertEquals(Provenance.M, rep.get(i).cells().get(s).provenance(), r.id() + " " + base.get(i).cardId() + " " + s.id());
        }
    }
}
