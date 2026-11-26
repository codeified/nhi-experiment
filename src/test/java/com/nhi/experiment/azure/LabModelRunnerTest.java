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
}
