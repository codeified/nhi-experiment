package com.nhi.experiment.azure;

import com.nhi.experiment.models.guidebased.NhimgCodes.*;
import com.nhi.experiment.models.guidebased.NhimgModel;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.SortedMap;

import static org.junit.jupiter.api.Assertions.*;

/** Wiring test: the coder's first-pass lab codes read into Card and scored by the unchanged NHIMG model (verification, not validation). */
class LabNhimgRunnerTest {

    private static final Path CODES = Path.of("results", "2026-11-27-azure-lab-nhimg", "codes", "lab_nhimg_codes.csv");

    @Test void codesFileReadsAndHandWorkedCardsMatch() throws IOException {
        List<LabNhimgRunner.Row> rows = LabNhimgRunner.readRows(CODES);
        assertEquals(140, rows.size());
        SortedMap<String, Card> v1 = LabNhimgRunner.cards(rows, "telemetry_plus_declared");
        SortedMap<String, Card> v2 = LabNhimgRunner.cards(rows, "telemetry_only");
        assertEquals(List.of("L01", "L02", "L06", "L07", "L10"), List.copyOf(v1.keySet()));
        assertEquals(List.of("L01", "L02", "L06", "L07", "L10"), List.copyOf(v2.keySet()));
        NhimgModel m = LabNhimgRunner.model();
        // L01 view 1, by hand: impact 7 (R 7, S 7); low E 4 + G 4 + O 7 + U 2 = 17 (4.25, Medium) -> High;
        // high E 9 (4p) + 4 + 7 + 9 (2p) = 29 (7.25, High) -> Critical. Decision HIGH (range High-Critical).
        NhimgModel.Assessment a = m.assess(v1.get("L01"));
        assertEquals(17, a.low().likelihoodSum());
        assertEquals(29, a.high().likelihoodSum());
        assertEquals("High-Critical", LabNhimgRunner.range(a));
        assertEquals("HIGH", a.decision().name());
        // L07 view 1: impact 5 (R 7, S 5, W 0); usage U; low 1 + 1 + 7 + 3 = 12 (Medium) -> Medium; high 9 + 1 + 7 + 9 = 26 -> High.
        NhimgModel.Assessment b = m.assess(v1.get("L07"));
        assertEquals(12, b.low().likelihoodSum());
        assertEquals(26, b.high().likelihoodSum());
        assertEquals("Medium-High", LabNhimgRunner.range(b));
        assertEquals("INVESTIGATE", b.decision().name());
        // L01 view 2 (C and S unknown): impact 1-7; Note/Low floor is Low.
        assertEquals("Low-Critical", LabNhimgRunner.range(m.assess(v2.get("L01"))));
        // sensitivity (2): read reach U on L01 gives impact 1-7
        assertTrue(LabNhimgRunner.sensitivityCsv(v1).contains("2 read reach U,L01,R 7 -> U,Low,Critical,INVESTIGATE,true,1,7"));
    }

    private static final Path INTENT = Path.of("results", "2026-12-06-azure-lab-nhimg-intent", "codes", "lab_nhimg_intent_codes.csv");

    /** The "intent" view (codes added after the export) is read; the model is unchanged and the export views are not touched. */
    @Test void intentViewIsRead() throws IOException {
        List<LabNhimgRunner.Row> rows = LabNhimgRunner.readRows(INTENT);
        assertEquals(70, rows.size());
        assertTrue(rows.stream().allMatch(r -> r.view().equals(LabNhimgRunner.INTENT_VIEW)));
        SortedMap<String, Card> c = LabNhimgRunner.cards(rows, LabNhimgRunner.INTENT_VIEW);
        assertEquals(List.of("L01", "L02", "L06", "L07", "L10"), List.copyOf(c.keySet()));
        assertTrue(LabNhimgRunner.cards(rows, "telemetry_only").isEmpty());
        // L07 by hand: W 0, R 7, S 5 -> impact MIN(7,5) = 5; exposure 1 + age 1 + ownership 7 + usage 7 = 16 (mean 4.0, no unknown, no range).
        NhimgModel.Assessment a = LabNhimgRunner.model().assess(c.get("L07"));
        assertEquals(16, a.low().likelihoodSum());
        assertEquals(16, a.high().likelihoodSum());
        assertEquals(5, a.low().impact());
        assertEquals("Medium", LabNhimgRunner.range(a));
        assertEquals("INVESTIGATE", a.decision().name());
        assertFalse(a.evidenceGap());
        // L01: impact 7 (R 7, S 7); exposure 4p, age 7p, ownership 1p, usage 2 give a range, High-Critical, HIGH
        NhimgModel.Assessment l1 = LabNhimgRunner.model().assess(c.get("L01"));
        assertEquals("High-Critical", LabNhimgRunner.range(l1));
        assertEquals("HIGH", l1.decision().name());
    }
}
