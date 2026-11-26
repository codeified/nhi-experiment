package com.nhi.experiment.azure;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/** Structure checks on the draft intent cards (register only; research IDs only). No model result is asserted here. */
class IntentCardsTest {

    static final Path CARDS = Path.of("src/main/resources/azure/lab-intent-cards-draft.json");

    @Test void noCellIsOpenAndTheCardsRun() {
        LabModelRunner.Result r = LabModelRunner.run(CARDS);
        assertTrue(r.armsIdentical());
        assertEquals(5 * 2 * LabModelRunner.MODELS.size(), r.predictions().size());
    }

    @Test void nhi10TakesTheHighestValueAmongItsTargets() {
        // Accepted 2026-11-25 (Q129, option A): APP02 = (D6.1 50, D6.2 50), controlled APP06 = (75, 75); the identity scores the maximum.
        Map<?, ?> sc = Json.obj(Json.obj(Json.read(CARDS), "cards").get("scenarios"), "scenarios");
        Map<?, ?> arm = Json.obj(Json.obj(sc.get("L10"), "L10").get("arm1"), "arm1");
        int[] app02 = {50, 50}, app06 = {75, 75};
        assertEquals(Math.max(app02[0], app06[0]), ((Number) Json.obj(arm.get("D6.1"), "D6.1").get("value")).intValue());
        assertEquals(Math.max(app02[1], app06[1]), ((Number) Json.obj(arm.get("D6.2"), "D6.2").get("value")).intValue());
        assertEquals("S", Json.obj(arm.get("D6.1"), "D6.1").get("prov"));
    }

    @Test void structureMatchesTheRegister() {
        Map<?, ?> sc = Json.obj(Json.obj(Json.read(CARDS), "cards").get("scenarios"), "scenarios");
        assertEquals(List.of("L01", "L02", "L06", "L07", "L10"), List.copyOf(sc.keySet().stream().map(String::valueOf).toList()));
        int notDesigned = 0;
        for (Map.Entry<?, ?> e : sc.entrySet()) {
            Map<?, ?> card = Json.obj(e.getValue(), "card");
            assertEquals(card.get("arm1"), card.get("arm2"), "every need is declared, so the arms are equal");
            Map<?, ?> a = Json.obj(card.get("arm1"), "arm1");
            assertEquals(17, a.size());
            for (Map.Entry<?, ?> c : a.entrySet()) {
                Map<?, ?> cell = Json.obj(c.getValue(), "cell");
                String basis = String.valueOf(cell.get("basis"));
                if (basis.equals("not designed")) { notDesigned++; assertEquals("A", cell.get("prov")); assertEquals(0, ((Number) cell.get("value")).intValue()); }
                assertFalse(basis.isBlank() || basis.equals("null"), e.getKey() + " " + c.getKey());
                assertFalse(String.valueOf(cell.get("note")).toLowerCase().contains("azure"), "no Azure names in the cards");
            }
        }
        assertEquals(49, notDesigned, "9 + 10 + 10 + 10 + 10 cells are 'not designed'; the 7 owner/active cells are register facts coded A");
    }

    @Test void ownerAndActiveCellsAreAssumedNormalAndNoOwnerIsSupported50() {
        Map<?, ?> sc = Json.obj(Json.obj(Json.read(CARDS), "cards").get("scenarios"), "scenarios");
        for (String id : List.of("L01", "L02", "L06", "L10")) {
            Map<?, ?> arm = Json.obj(Json.obj(sc.get(id), id).get("arm1"), "arm1");
            assertEquals("A", Json.obj(arm.get("D2.3"), "D2.3").get("prov"), id + " active = A");
        }
        for (String id : List.of("L01", "L02", "L06"))
            assertEquals("A", Json.obj(Json.obj(Json.obj(sc.get(id), id).get("arm1"), "arm1").get("D2.2"), "D2.2").get("prov"), id + " has an owner = A");
        for (String id : List.of("L07", "L10")) {
            Map<?, ?> c = Json.obj(Json.obj(Json.obj(sc.get(id), id).get("arm1"), "arm1").get("D2.2"), "D2.2");
            assertEquals("S", c.get("prov")); assertEquals(50, ((Number) c.get("value")).intValue());
        }
    }

    @Test void declaredValuesMatchTheRulings() {
        Map<?, ?> sc = Json.obj(Json.obj(Json.read(CARDS), "cards").get("scenarios"), "scenarios");
        Map<String, Map<String, Integer>> exp = new LinkedHashMap<>();
        exp.put("L01", Map.of("D1.1", 50, "D4.1", 50, "D4.3", 0, "D6.1", 75, "D6.2", 75, "D2.2", 0));
        exp.put("L02", Map.of("D1.1", 50, "D4.1", 50, "D4.3", 0, "D6.1", 75, "D6.2", 75, "D2.2", 0));
        exp.put("L06", Map.of("D1.1", 0, "D4.1", 50, "D4.3", 25, "D6.1", 75, "D6.2", 50, "D2.2", 0));
        exp.put("L07", Map.of("D1.1", 0, "D4.1", 50, "D4.3", 0, "D6.1", 75, "D6.2", 50, "D2.2", 50, "D2.3", 25));
        exp.put("L10", Map.of("D1.1", 0, "D4.1", 50, "D4.3", 0, "D2.2", 50, "D6.1", 75, "D6.2", 75));
        exp.forEach((id, cells) -> cells.forEach((s, v) -> {
            Map<?, ?> arm = Json.obj(Json.obj(sc.get(id), id).get("arm1"), "arm1");
            assertEquals(v, ((Number) Json.obj(arm.get(s), s).get("value")).intValue(), id + " " + s);
        }));
        Map<?, ?> l01 = Json.obj(Json.obj(sc.get("L01"), "L01").get("arm1"), "arm1");
        assertEquals(50, ((Number) Json.obj(l01.get("D1.2"), "D1.2").get("value")).intValue(), "NHI01 long-lived secret (derived; researcher to check)");
    }
}
