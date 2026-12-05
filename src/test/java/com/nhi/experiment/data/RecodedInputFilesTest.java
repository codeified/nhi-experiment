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
        Map<V3Arm, int[]> expect = Map.of(V3Arm.ARM1, new int[]{315, 100, 12, 76, 4, 3}, V3Arm.ARM2, new int[]{298, 100, 12, 93, 4, 3});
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
            assertEquals(arm == V3Arm.ARM1 ? List.of("S01", "S06", "S10", "S18", "S29") : List.of("S06", "S10", "S29"), complete);
        }
        V3Scenario s23 = sc.stream().filter(s -> s.scenarioId().equals("S23")).findFirst().orElseThrow();
        assertEquals(SignalCell.supported(50), s23.vector(V3Arm.ARM1).get(V3Signal.D4_1));
    }

    /** The v2 card-code file differs from the first-pass file in S04 exposure only (Q105). The NHIMG usage codes were NOT changed by the
     *  2026-12-05 behavior recode (researcher ruling P-085: usage stays coded where it rests on a stated use or non-use). */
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
        assertEquals(FactorCode.partial(2, "use"), neu.get("S02").factor(Factor.USAGE));
        assertEquals(FactorCode.known(4, "unused"), neu.get("S17").factor(Factor.USAGE));
        assertEquals(FactorCode.known(7, "use"), neu.get("S08").factor(Factor.USAGE));
        assertTrue(nd.version().startsWith("nhimg-card-codes-first-pass-v2"));
    }

    /** Behavior recode (post hoc, 2026-12-05): D3.1-D3.3 are missing (M, 0) on S02, S03, S05, S08, S17, S19, S21, S22, S23, S24, S30 in both arms
     *  (11-card scope, 2026-12-05) and assumed normal on S01, S06, S07, S11, S18, S26, S28, S29. */
    @Test void behaviorSignalsAreMissingOnTheElevenBehaviorUnknownCardsOnly() {
        List<V3Scenario> sc = new V3DatasetLoader().load(V2_DATA);
        Set<String> four = Set.of("S02", "S03", "S05", "S08", "S17", "S19", "S21", "S22", "S23", "S24", "S30");
        for (V3Scenario s : sc)
            for (V3Arm arm : new V3Arm[]{V3Arm.ARM1, V3Arm.ARM2})
                for (V3Signal sig : new V3Signal[]{V3Signal.D3_1, V3Signal.D3_2, V3Signal.D3_3}) {
                    SignalCell c = s.vector(arm).get(sig);
                    if (four.contains(s.scenarioId())) assertEquals(Provenance.M, c.provenance(), s.scenarioId() + " " + sig);
                    else if (Set.of("S01", "S06", "S07", "S11", "S14", "S18", "S26", "S28", "S29").contains(s.scenarioId())) assertNotEquals(Provenance.M, c.provenance(), s.scenarioId() + " " + sig); // unchanged: A, or a stated S cell (e.g. S11 D3.1)
                }
    }
}
