package com.nhi.experiment.experiments.report5protocol;

import com.nhi.experiment.data.V3Arm;
import com.nhi.experiment.data.V3DatasetLoader;
import com.nhi.experiment.data.V3Scenario;
import com.nhi.experiment.experiments.report5protocol.V2RefOnV3Inputs.Policy;
import com.nhi.experiment.models.common.ModelOutcome;
import com.nhi.experiment.models.common.SignalCell;
import com.nhi.experiment.models.common.V3Decision;
import com.nhi.experiment.models.common.V3Signal;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verification of v2 (reference) on the v3 inputs (exploratory, post hoc; DECISIONS.md 2026-11-28). Hand-worked cases on the
 * 5x5 matrix rows {LOW, MON, MON, INV, INV}, {MON, MON, INV, INV, HIGH}, {MON, INV, INV, HIGH, HIGH}, {INV, INV, HIGH, HIGH,
 * CRIT}, {INV, HIGH, HIGH, CRIT, CRIT} (index = score / 25), and properties on the real inputs.
 */
class V2RefOnV3InputsTest {

    static final Path V2_DATA = Path.of("docs", "nhi-v3-reference", "data", "scenarios_v3_signals_v2.json");
    static List<V3Scenario> SCENARIOS;
    static V2RefOnV3Inputs.Output OUT;

    @BeforeAll static void load() {
        SCENARIOS = new V3DatasetLoader().load(V2_DATA);
        OUT = new V2RefOnV3Inputs().run(SCENARIOS);
    }

    private static Map<V3Signal, SignalCell> base() {
        EnumMap<V3Signal, SignalCell> m = new EnumMap<>(V3Signal.class);
        for (V3Signal s : V3Signal.values()) m.put(s, SignalCell.assumed());
        return m;
    }

    @Test void completeCardL50C75IsHighUnderBothPolicies() {
        Map<V3Signal, SignalCell> v = base();
        v.put(V3Signal.D4_1, SignalCell.supported(50));
        v.put(V3Signal.D6_1, SignalCell.supported(75));
        for (Policy p : Policy.values()) {
            ModelOutcome o = V2RefOnV3Inputs.outcome(v, p);
            assertEquals(3, o.low()); assertEquals(3, o.high());
            assertEquals(V3Decision.HIGH, o.decision()); assertFalse(o.evidenceGap());
        }
    }

    @Test void missingConsequenceGivesRangeAndTheTwoPoliciesDiffer() {
        // L = 100 (D4.1), C: D6.1 missing (0..100), D6.2 = 50 -> C 50..100. low = M[4][2] = HIGH, high = M[4][4] = CRITICAL.
        Map<V3Signal, SignalCell> v = base();
        v.put(V3Signal.D4_1, SignalCell.supported(100));
        v.put(V3Signal.D6_1, SignalCell.missing());
        v.put(V3Signal.D6_2, SignalCell.supported(50));
        ModelOutcome nat = V2RefOnV3Inputs.outcome(v, Policy.NATIVE), sh = V2RefOnV3Inputs.outcome(v, Policy.SHARED);
        assertEquals(3, nat.low()); assertEquals(4, nat.high());
        assertEquals(3, sh.low()); assertEquals(4, sh.high());
        assertEquals(V3Decision.INVESTIGATE, nat.decision()); assertTrue(nat.evidenceGap());   // Report 5: any uncertainty
        assertEquals(V3Decision.HIGH, sh.decision()); assertTrue(sh.evidenceGap());            // SPEC_v3 section 5: low level, at least INVESTIGATE
    }

    @Test void partialRangeIsDegradedWithExplicitInterval() {
        // L = 50 (D4.1); D6.1 = R[25,100], nominal 25: C 25..100 -> low M[2][1] = INVESTIGATE, high M[2][4] = HIGH
        Map<V3Signal, SignalCell> v = base();
        v.put(V3Signal.D4_1, SignalCell.supported(50));
        v.put(V3Signal.D6_1, SignalCell.range(25, 100));
        ModelOutcome o = V2RefOnV3Inputs.outcome(v, Policy.SHARED);
        assertEquals(2, o.low()); assertEquals(3, o.high());
        assertTrue(V2RefOnV3Inputs.calc(v).uncertainSignals().stream().anyMatch(s -> s.id().equals("D6.1")));
    }

    @Test void d12CopiedToD24SoCertificateLifecycleRaisesLikelihood() {
        // v3 D1.2 = 75 reaches Report 5 D1.2 and D2.4 (different parents D1, D2); C = 25 (D6.1): L 75, C 25 -> M[3][1] = INVESTIGATE
        Map<V3Signal, SignalCell> v = base();
        v.put(V3Signal.D1_2, SignalCell.supported(75));
        v.put(V3Signal.D6_1, SignalCell.supported(25));
        ModelOutcome o = V2RefOnV3Inputs.outcome(v, Policy.SHARED);
        assertEquals(2, o.low()); assertEquals(2, o.high());
    }

    @Test void d43IsDroppedSoTheArmsAreIdenticalOnEveryCard() {
        for (V3Scenario s : SCENARIOS)
            for (Policy p : Policy.values())
                assertEquals(V2RefOnV3Inputs.outcome(s.vector(V3Arm.ARM1), p), V2RefOnV3Inputs.outcome(s.vector(V3Arm.ARM2), p), s.scenarioId());
        Map<V3Signal, SignalCell> a = base(), b = base();
        b.put(V3Signal.D4_3, SignalCell.supported(100));
        assertEquals(V2RefOnV3Inputs.outcome(a, Policy.NATIVE), V2RefOnV3Inputs.outcome(b, Policy.NATIVE));
    }

    @Test void d43RowsAreNotTestedAndChangeNothing() {
        long d43 = OUT.rowsCsv().stream().skip(1).filter(l -> l.contains(",\"D4.3\",")).count();
        assertTrue(d43 > 0);
        for (String l : OUT.rowsCsv().stream().skip(1).filter(l -> l.contains(",\"D4.3\",")).toList()) {
            String[] f = l.split(",");
            assertEquals("NO", f[9], l);
            assertEquals(f[10] + "," + f[11], f[13] + "," + f[14], l);   // base range = perturbed range
        }
    }

    @Test void thirtyCardsBothArmsAndS02IsNowScored() {
        assertEquals(1 + 60, OUT.baselineCsv().size());
        String s02 = OUT.baselineCsv().stream().filter(l -> l.startsWith("arm2,S02,")).findFirst().orElseThrow();
        assertTrue(s02.contains("UNRESOLVED") && s02.contains("INVESTIGATE"));
    }

    @Test void nativeAndSharedAgreeOnCompleteCardsAndLevelsAreTheSame() {
        for (V3Scenario s : SCENARIOS) {
            ModelOutcome n = V2RefOnV3Inputs.outcome(s.vector(V3Arm.ARM2), Policy.NATIVE), h = V2RefOnV3Inputs.outcome(s.vector(V3Arm.ARM2), Policy.SHARED);
            assertEquals(n.low(), h.low()); assertEquals(n.high(), h.high());
            if (!n.evidenceGap()) assertEquals(n.decision(), h.decision());
            else assertEquals(V3Decision.INVESTIGATE, n.decision());
        }
    }

    @Test void inputDifferenceReportCoversTwentyNineSharedCards() {
        assertEquals(2, OUT.inputDiffSummary().size());
        assertTrue(OUT.inputDiffSummary().get(1).startsWith("arm2: shared cards 29;"));
        assertEquals(1 + 58, OUT.inputDiffCsv().size());
    }
}
