package com.nhi.experiment.data;

import com.nhi.experiment.models.common.Provenance;
import com.nhi.experiment.models.common.SignalCell;
import com.nhi.experiment.models.common.V3Signal;
import com.nhi.experiment.models.guidebased.NhimgCodes.*;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The recoded input files (signal coding rule v2, arm-coding-rule-v2.md section 6 step 5; guide-based S04 fix, Q105) load
 * through the Java loaders and show the expected counts. Independent of the Python recode script, which asserted the same.
 */
class RecodedInputFilesTest {

    static final Path V2_DATA = Path.of("docs", "nhi-v3-reference", "data", "scenarios_v3_signals_v2.json");
    static final Path V2_CARDS = Path.of("src", "main", "resources", "threemodel", "nhimg_card_codes_first_pass_v2.json");

    @Test void v2ScenarioFileCountsAndSplit() {
        List<V3Scenario> sc = new V3DatasetLoader().load(V2_DATA);
        assertEquals(30, sc.size());
        Map<V3Arm, int[]> expect = Map.of(V3Arm.ARM1, new int[]{348, 100, 12, 43, 4, 3}, V3Arm.ARM2, new int[]{331, 100, 12, 60, 4, 3});
        Provenance[] order = {Provenance.A, Provenance.S, Provenance.S0, Provenance.M, Provenance.R, Provenance.NA};
        for (V3Arm arm : new V3Arm[]{V3Arm.ARM1, V3Arm.ARM2}) {
            int[] n = new int[6];
            List<String> complete = new ArrayList<>(), capability = new ArrayList<>();
            for (V3Scenario s : sc) {
                Map<V3Signal, SignalCell> v = s.vector(arm);
                boolean gap = false;
                for (SignalCell c : v.values()) {
                    n[Arrays.asList(order).indexOf(c.provenance())]++;
                    if (c.provenance() == Provenance.M || c.provenance() == Provenance.R) gap = true;
                }
                if (!gap) complete.add(s.scenarioId());
                Provenance p1 = v.get(V3Signal.D4_1).provenance(), p2 = v.get(V3Signal.D4_2).provenance();
                if ((p1 == Provenance.A || p1 == Provenance.NA) && (p2 == Provenance.A || p2 == Provenance.NA)) capability.add(s.scenarioId());
            }
            assertArrayEquals(expect.get(arm), n, arm.key());
            assertEquals(List.of("S04"), capability, arm.key());
            assertEquals(arm == V3Arm.ARM1 ? List.of("S01", "S03", "S06", "S10", "S18", "S24", "S29") : List.of("S06", "S10", "S29"), complete);
        }
        V3Scenario s23 = sc.stream().filter(s -> s.scenarioId().equals("S23")).findFirst().orElseThrow();
        assertEquals(SignalCell.supported(50), s23.vector(V3Arm.ARM1).get(V3Signal.D4_1));
    }

    @Test void v2CardCodesDifferOnlyInS04Exposure() {
        Map<String, Card> old = new NhimgCardLoader().loadDefault().cards();
        NhimgCardLoader.Dataset nd = new NhimgCardLoader().load(V2_CARDS);
        Map<String, Card> neu = nd.cards();
        assertEquals(old.keySet(), neu.keySet());
        for (String id : old.keySet()) {
            if (!id.equals("S04")) { assertEquals(old.get(id), neu.get(id), id); continue; }
            assertEquals(FactorCode.known(7, "mech", "store", "share"), old.get(id).factor(Factor.EXPOSURE));
            assertEquals(FactorCode.partial(7, "mech", "store", "share"), neu.get(id).factor(Factor.EXPOSURE));
            assertEquals(old.get(id).withFactor(Factor.EXPOSURE, neu.get(id).factor(Factor.EXPOSURE)), neu.get(id));
        }
        assertTrue(nd.version().startsWith("nhimg-card-codes-first-pass-v2"));
    }
}
