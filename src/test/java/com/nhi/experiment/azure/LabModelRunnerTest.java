package com.nhi.experiment.azure;

import com.nhi.experiment.data.V3DatasetLoader;
import com.nhi.experiment.models.common.Level;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verification of the lab model runner against the reference contract: the runner is pointed at the S01-S30 data file (same scenario
 * shape as lab cards) and its v3 predictions must equal docs/nhi-v3-reference/data/expected_outputs.json on all 60 rows. The other four
 * models are the unchanged classes the S01-S30 runs use, so only wiring is checked for them.
 */
class LabModelRunnerTest {

    static final Path CONTRACT = V3DatasetLoader.DEFAULT_PATH;
    static final Path EXPECTED = Path.of("docs/nhi-v3-reference/data/expected_outputs.json");

    @Test void v3PredictionsEqualTheReferenceContractOnAllSixtyRows() {
        LabModelRunner.Result r = LabModelRunner.run(CONTRACT);
        Map<?, ?> exp = Json.obj(Json.obj(Json.read(EXPECTED), "expected").get("scenarios"), "scenarios");
        int checked = 0;
        for (LabModelRunner.Prediction p : r.predictions()) {
            if (!p.model().equals("v3")) continue;
            Map<?, ?> e = Json.obj(Json.obj(exp.get(p.card()), p.card()).get(p.arm()), p.arm());
            List<?> risk = Json.list(e.get("risk"), "risk");
            assertEquals(risk.get(0), Level.of(p.outcome().low()).label(), p.card() + " " + p.arm() + " low");
            assertEquals(risk.get(1), Level.of(p.outcome().high()).label(), p.card() + " " + p.arm() + " high");
            assertEquals(e.get("decision"), p.outcome().decision().name(), p.card() + " " + p.arm() + " decision");
            assertEquals(e.get("evidence_gap"), p.outcome().evidenceGap(), p.card() + " " + p.arm() + " gap");
            checked++;
        }
        assertEquals(60, checked);
        assertFalse(r.armsIdentical(), "S01-S30 differ between the arms where the need is not stated");
        assertEquals(30 * 2 * LabModelRunner.MODELS.size(), r.predictions().size());
    }

    @Test void aFieldTheRulingsDoNotSettleStopsTheRun(@TempDir Path tmp) throws IOException {
        String cell = "{\"prov\": \"S0\", \"value\": 0}";
        StringBuilder arm = new StringBuilder("{");
        String[] ids = {"D1.1", "D1.2", "D1.3", "D2.1", "D2.2", "D2.3", "D3.1", "D3.2", "D3.3", "D4.1", "D4.2", "D4.3", "D5.1", "D5.2", "D5.3", "D6.1", "D6.2"};
        for (int i = 0; i < ids.length; i++)
            arm.append(i > 0 ? "," : "").append('"').append(ids[i]).append("\": ").append(ids[i].equals("D6.1") ? "{\"prov\": \"OPEN\", \"value\": null}" : cell);
        arm.append('}');
        Path f = tmp.resolve("cards.json");
        Files.writeString(f, "{\"scenarios\": {\"L10\": {\"title\": \"t\", \"arm1\": " + arm + ", \"arm2\": " + arm + "}}}");
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> LabModelRunner.run(f));
        assertTrue(e.getMessage().contains("no model was run") && e.getMessage().contains("L10 arm1 D6.1"));
    }

    @Test void allZeroCardIsLowOnEveryModelAndArmsMatch(@TempDir Path tmp) throws IOException {
        String cell = "{\"prov\": \"S0\", \"value\": 0, \"basis\": \"not designed\"}";
        String[] ids = {"D1.1", "D1.2", "D1.3", "D2.1", "D2.2", "D2.3", "D3.1", "D3.2", "D3.3", "D4.1", "D4.2", "D4.3", "D5.1", "D5.2", "D5.3", "D6.1", "D6.2"};
        StringBuilder arm = new StringBuilder("{");
        for (int i = 0; i < ids.length; i++) arm.append(i > 0 ? "," : "").append('"').append(ids[i]).append("\": ").append(cell);
        arm.append('}');
        Path f = tmp.resolve("cards.json");
        Files.writeString(f, "{\"scenarios\": {\"L01\": {\"title\": \"t\", \"arm1\": " + arm + ", \"arm2\": " + arm + "}}}");
        LabModelRunner.Result r = LabModelRunner.run(f);
        assertTrue(r.armsIdentical());
        for (LabModelRunner.Prediction p : r.predictions()) {
            assertEquals(0, p.outcome().low(), p.model());
            assertEquals(0, p.outcome().high(), p.model());
            assertFalse(p.outcome().evidenceGap(), p.model());
        }
        assertEquals(17, r.files().get("not_designed_cells.csv").lines().count() - 1);
    }

    // ---- 2026-11-27 ruling: observed cells without an accepted scoring rule are coded M for scoring (lab cards only) ----

    private static final String[] IDS = {"D1.1", "D1.2", "D1.3", "D2.1", "D2.2", "D2.3", "D3.1", "D3.2", "D3.3", "D4.1", "D4.2", "D4.3", "D5.1", "D5.2", "D5.3", "D6.1", "D6.2"};

    private static String arm(java.util.function.Function<String, String> cellFor) {
        StringBuilder a = new StringBuilder("{");
        for (int i = 0; i < IDS.length; i++) a.append(i > 0 ? "," : "").append('"').append(IDS[i]).append("\": ").append(cellFor.apply(IDS[i]));
        return a.append('}').toString();
    }

    private static final String UNSCORED = "{\"prov\": \"S\", \"value\": null, \"scored\": false, \"reason\": \"not scored (Q78)\", \"raw\": {\"owners\": 0}}";
    private static final String UNSCORED_R = "{\"prov\": \"R\", \"value\": null, \"scored\": false, \"reason\": \"not scored (Q121)\", \"raw\": {}}";

    @Test void anUnscoredObservedCellBecomesMForScoringAndIsMarked(@TempDir Path tmp) throws IOException {
        String a = arm(id -> id.equals("D2.2") ? UNSCORED : id.equals("D2.3") ? UNSCORED_R : "{\"prov\": \"S0\", \"value\": 0, \"scored\": true}");
        Path f = tmp.resolve("cards.json");
        Files.writeString(f, "{\"scenarios\": {\"L01\": {\"title\": \"t\", \"arm1\": " + a + ", \"arm2\": " + a + "}}}");
        LabModelRunner.Result r = LabModelRunner.run(f);
        String coded = r.files().get("ruling_coded_m_cells.csv");
        assertEquals(3, coded.lines().count(), "header plus two cells");
        assertTrue(coded.contains("L01,D2.2,S,") && coded.contains("L01,D2.3,R,"));
        assertTrue(coded.contains(LabModelRunner.RULING_REASON));
        assertTrue(r.files().get("card_cells.csv").contains("L01,D2.2,M,0,"));
        // identical to a card where those two cells are written as M directly
        String b = arm(id -> id.equals("D2.2") || id.equals("D2.3") ? "{\"prov\": \"M\", \"value\": 0}" : "{\"prov\": \"S0\", \"value\": 0, \"scored\": true}");
        Path g = tmp.resolve("direct.json");
        Files.writeString(g, "{\"scenarios\": {\"L01\": {\"title\": \"t\", \"arm1\": " + b + ", \"arm2\": " + b + "}}}");
        assertEquals(r.files().get("lab_predictions.csv"), LabModelRunner.run(g).files().get("lab_predictions.csv"));
    }

    @Test void aScoredCellIsUntouchedAndSCellsWithoutAScoredFieldAreNotRecoded(@TempDir Path tmp) throws IOException {
        String a = arm(id -> id.equals("D4.1") ? "{\"prov\": \"S\", \"value\": 50, \"scored\": true}" : id.equals("D6.1") ? "{\"prov\": \"S\", \"value\": 75}" : "{\"prov\": \"S0\", \"value\": 0, \"scored\": true}");
        Path f = tmp.resolve("cards.json");
        Files.writeString(f, "{\"scenarios\": {\"L01\": {\"title\": \"t\", \"arm1\": " + a + ", \"arm2\": " + a + "}}}");
        LabModelRunner.Result r = LabModelRunner.run(f);
        assertEquals(1, r.files().get("ruling_coded_m_cells.csv").lines().count(), "header only");
        assertTrue(r.files().get("card_cells.csv").contains("L01,D4.1,S,50,"));
        assertTrue(r.files().get("card_cells.csv").contains("L01,D6.1,S,75,"));
    }

    @Test void theRulingNeverTouchesTheContractCards() {
        LabModelRunner.Result r = LabModelRunner.run(CONTRACT);
        assertEquals(1, r.files().get("ruling_coded_m_cells.csv").lines().count());
    }

    @Test void v1WiringEqualsTheRunnersWeightedScorecardColumnAndTheNov14Configuration() {
        String v1 = LabModelRunner.v1Csv(CONTRACT);
        List<String> old = LabModelRunner.run(CONTRACT).files().get("lab_predictions.csv").lines()
                .filter(l -> l.split(",", 9)[2].equals("v2")).map(l -> l.split(",", 8)).map(c -> String.join(",", c[0], c[1], c[3], c[4], c[5], c[6])).toList();
        List<String> now = v1.lines().skip(1).map(l -> l.split(",", 8)).map(c -> String.join(",", c[0], c[1], c[3], c[4], c[5], c[6])).toList();
        assertEquals(60, now.size());
        assertEquals(old, now);
        assertTrue(v1.lines().skip(1).allMatch(l -> l.contains(",v1,") && l.endsWith("v2 crosswalk=X1 policy=SHARED(D-a)")));
    }
}
