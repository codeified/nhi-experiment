package com.nhi.experiment.experiments.perturbation;

import com.nhi.experiment.data.NhimgCardLoader;
import com.nhi.experiment.experiments.perturbation.PerturbationProtocol.GuideShiftRule;
import com.nhi.experiment.experiments.perturbation.PerturbationProtocol.Row;
import com.nhi.experiment.experiments.perturbation.PerturbationProtocol.Skipped;
import com.nhi.experiment.models.common.ModelOutcome;
import com.nhi.experiment.models.guidebased.NhimgCodes.*;
import com.nhi.experiment.models.guidebased.NhimgModel;
import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Guide-based perturbation step rule decided by the researcher on Q67 (2026-11-14): 2-point steps; each unit on its own
 * scale (factors 0..9; W 0..9, R 1..7, C 1..9, S 1..7); control never shifted; degraded [s-2, s+2] clipped to the unit's
 * scale, "p" shifts the floor and keeps the open ceiling; wrong-value steps only where the full step fits, otherwise
 * skipped and counted. Hand cases on the first-pass card codes S01 (W 0, R 7, C 3, S 1; exposure 1, age 1, usage 2p) and
 * S06 (W 7, R 7, C 6; exposure 1, age 1, ownership 7, usage 7).
 */
class GuideShiftRuleQ67Test {

    private static final Map<String, Card> CARDS = new NhimgCardLoader().loadDefault().cards();
    private static final NhimgModel MODEL = new NhimgModel();

    /** Runs the protocol on one card and records every card the model was asked to score. */
    private static PerturbationProtocol.Result run(String id, GuideShiftRule rule, List<Card> seen) {
        Function<Card, ModelOutcome> f = c -> { seen.add(c); return MODEL.assess(c).outcome(); };
        return PerturbationProtocol.nhimg("nh", Map.of(id, CARDS.get(id)), f, rule);
    }

    private static Optional<Row> row(PerturbationProtocol.Result r, String family, String cell, String dir) {
        return r.rows().stream().filter(x -> x.family().equals(family) && x.cell().equals(cell) && x.direction().equals(dir)).findFirst();
    }

    private static boolean skipped(PerturbationProtocol.Result r, String family, String cell, String dir) {
        return r.skipped().stream().anyMatch(k -> k.family().equals(family) && k.cell().equals(cell) && k.direction().equals(dir));
    }

    @Test void defaultRuleIsQ67() {
        Function<Card, ModelOutcome> f = c -> MODEL.assess(c).outcome();
        assertEquals(PerturbationProtocol.nhimg("nh", CARDS, f).rows(), PerturbationProtocol.nhimg("nh", CARDS, f, GuideShiftRule.Q67).rows());
        assertEquals(GuideShiftRule.Q67, GuideShiftRule.fromKey("q67"));
        assertEquals(GuideShiftRule.CLIP_0_9_LEGACY, GuideShiftRule.fromKey("clip09-legacy"));
        assertThrows(IllegalArgumentException.class, () -> GuideShiftRule.fromKey("clip"));
    }

    @Test void partScalesAreTheUnknownLowHighOfCardScores21() {
        assertEquals(List.of(0, 9), List.of(PerturbationProtocol.partScaleMin(Part.W), PerturbationProtocol.partScaleMax(Part.W)));
        assertEquals(List.of(1, 7), List.of(PerturbationProtocol.partScaleMin(Part.R), PerturbationProtocol.partScaleMax(Part.R)));
        assertEquals(List.of(1, 9), List.of(PerturbationProtocol.partScaleMin(Part.C), PerturbationProtocol.partScaleMax(Part.C)));
        assertEquals(List.of(1, 7), List.of(PerturbationProtocol.partScaleMin(Part.S), PerturbationProtocol.partScaleMax(Part.S)));
    }

    /** S01: R 7 +2 = 9 > 7, S 1 -2 = -1 < 1, W 0 -2 < 0, exposure 1 -2 < 0, age 1 -2 < 0: all skipped under Q67. */
    @Test void wrongValueStepsRunOnlyWhereTheFullStepFits() {
        PerturbationProtocol.Result q = run("S01", GuideShiftRule.Q67, new ArrayList<>());
        assertTrue(row(q, "F4-N-b", "R", "+2").isEmpty());
        assertTrue(skipped(q, "F4-N-b", "R", "+2"));
        assertTrue(row(q, "F4-N-b", "R", "-2").isPresent());              // 7 - 2 = 5 fits 1..7
        assertTrue(row(q, "F4-N-b", "S", "-2").isEmpty());
        assertTrue(skipped(q, "F4-N-b", "S", "-2"));
        assertTrue(row(q, "F4-N-b", "S", "+2").isPresent());              // 1 + 2 = 3
        assertTrue(row(q, "F4-N-b", "W", "-2").isEmpty());
        assertTrue(skipped(q, "F4-N-b", "W", "-2"));
        assertTrue(row(q, "F4-N-b", "C", "-2").isPresent());              // 3 - 2 = 1 fits 1..9
        for (String fa : List.of("exposure", "age")) {
            assertTrue(row(q, "F4-N-b", fa, "-2").isEmpty(), fa);
            assertTrue(skipped(q, "F4-N-b", fa, "-2"), fa);
            assertTrue(skipped(q, "F4-dim-N", fa, "-2"), fa);             // the factor's dimension twin is skipped too
            assertTrue(row(q, "F4-N-b", fa, "+2").isPresent(), fa);
        }
        // usage 2p: -2 -> 0p fits 0..9
        assertTrue(row(q, "F4-N-b", "usage", "-2").isPresent());
        // skipped: R+2, S-2, W-2, exposure-2 (x2 families), age-2 (x2) = 7
        assertEquals(7, q.skipped().size(), q.skipped().toString());
        for (Skipped k : q.skipped()) assertTrue(k.reason().startsWith("full 2-point step"), k.reason());
    }

    @Test void legacyRuleReproducesTheClippedSteps() {
        PerturbationProtocol.Result l = run("S01", GuideShiftRule.CLIP_0_9_LEGACY, new ArrayList<>());
        assertTrue(row(l, "F4-N-b", "R", "+2").isPresent());              // 7 -> 9 (above R's own maximum 7)
        assertTrue(row(l, "F4-N-b", "S", "-2").isPresent());              // 1 -> 0 (below S's own minimum 1)
        assertTrue(row(l, "F4-N-b", "exposure", "-2").isPresent());       // 1 -> 0
        assertTrue(row(l, "F4-N-b", "W", "-2").isEmpty());                // 0 -> 0 does not move
        assertTrue(skipped(l, "F4-N-b", "W", "-2"));
    }

    /** Degraded: S01 R 7 -> [5, 7] on its own scale (legacy [5, 9]); S 1 -> [1, 3] (legacy [0, 3]); W 0 -> [0, 2]. */
    @Test void degradedRangeIsClippedToTheUnitsOwnScale() {
        List<Card> seen = new ArrayList<>(), legacy = new ArrayList<>();
        run("S01", GuideShiftRule.Q67, seen);
        run("S01", GuideShiftRule.CLIP_0_9_LEGACY, legacy);
        assertTrue(hasPart(seen, Part.R, PartCode.range(5, 7)));
        assertFalse(hasPart(seen, Part.R, PartCode.range(5, 9)));
        assertTrue(hasPart(legacy, Part.R, PartCode.range(5, 9)));
        assertTrue(hasPart(seen, Part.S, PartCode.range(1, 3)));
        assertTrue(hasPart(legacy, Part.S, PartCode.range(0, 3)));
        assertTrue(hasPart(seen, Part.W, PartCode.range(0, 2)));
        assertTrue(hasPart(seen, Part.C, PartCode.range(1, 5)));
        for (Card c : seen) for (Part p : Part.values()) {
            PartCode pc = c.impact().part(p);
            if (pc.kind() == Kind.KNOWN || pc.kind() == Kind.RANGE)
                assertTrue(pc.lo() >= p.unknownLow() && pc.hi() <= p.unknownHigh(), c.id() + " " + p + " " + pc);
        }
    }

    /** "p" code: the floor moves, the ceiling stays open (9): S01 usage 2p -> degraded [0, 9]; wrong value 0p and 4p. */
    @Test void partialCodeShiftsTheFloorAndKeepsTheOpenCeiling() {
        List<Card> seen = new ArrayList<>();
        run("S01", GuideShiftRule.Q67, seen);
        FactorCode base = CARDS.get("S01").factor(Factor.USAGE);
        assertEquals(Kind.PARTIAL, base.kind());
        assertTrue(seen.stream().anyMatch(c -> c.factor(Factor.USAGE).equals(FactorCode.range(0, 9, base.parts()))));
        assertTrue(seen.stream().anyMatch(c -> c.factor(Factor.USAGE).equals(base.withScore(0))));
        assertTrue(seen.stream().anyMatch(c -> c.factor(Factor.USAGE).equals(base.withScore(4))));
        assertEquals(Kind.PARTIAL, base.withScore(4).kind());
        assertEquals(9, base.withScore(4).rangeHigh());
    }

    @Test void controlIsNeverShifted() {
        Function<Card, ModelOutcome> f = c -> MODEL.assess(c).outcome();
        for (Row r : PerturbationProtocol.nhimg("nh", CARDS, f).rows()) {
            if (!r.family().startsWith("F4")) continue;
            assertFalse(r.cell().toLowerCase(Locale.ROOT).contains("ctrl"), r.toString());
        }
        List<Card> seen = new ArrayList<>();
        Function<Card, ModelOutcome> g = c -> { seen.add(c); return MODEL.assess(c).outcome(); };
        PerturbationProtocol.Result r = PerturbationProtocol.nhimg("nh", CARDS, g);
        Set<String> shiftRowsCtrlChanged = new TreeSet<>();
        for (Card c : seen) if (c.impact().ctrl() != CARDS.get(c.id()).impact().ctrl() && c.impact().ctrl() != Ctrl.U
                && CARDS.get(c.id()).impact().ctrl() != Ctrl.U) shiftRowsCtrlChanged.add(c.id());
        assertEquals(Set.of(), shiftRowsCtrlChanged);   // only removal (to U) and reverse (U to no) touch Ctrl
        assertFalse(r.rows().isEmpty());
    }

    /** S06 impact dimension shift: +2 moves W 7->9 and C 6->8 (R 7 cannot move); -2 moves W, R, C. */
    @Test void dimensionShiftOfImpactMovesOnlyPartsWhereTheStepFits() {
        PerturbationProtocol.Result q = run("S06", GuideShiftRule.Q67, new ArrayList<>());
        assertTrue(row(q, "F4-dim-N", "W C", "+2").isPresent(), q.rows().stream().filter(x -> x.family().equals("F4-dim-N")).toList().toString());
        assertTrue(row(q, "F4-dim-N", "W R C", "-2").isPresent());
        PerturbationProtocol.Result l = run("S06", GuideShiftRule.CLIP_0_9_LEGACY, new ArrayList<>());
        assertTrue(row(l, "F4-dim-N", "W R C", "+2").isPresent());       // legacy: R 7 -> 9
    }

    /** Under Q67 the guide rows differ from the legacy rule only in the shift families F4-N-a, F4-N-b, F4-dim-N. */
    @Test void onlyShiftFamiliesDifferFromTheLegacyRule() {
        Function<Card, ModelOutcome> f = CoverageRules.nhimgWithFlagRule(MODEL, CARDS);
        List<Row> q = PerturbationProtocol.nhimg("nh", CARDS, f, GuideShiftRule.Q67).rows();
        List<Row> l = PerturbationProtocol.nhimg("nh", CARDS, f, GuideShiftRule.CLIP_0_9_LEGACY).rows();
        Set<String> shift = Set.of("F4-N-a", "F4-N-b", "F4-dim-N");
        assertEquals(l.stream().filter(r -> !shift.contains(r.family())).toList(), q.stream().filter(r -> !shift.contains(r.family())).toList());
        assertNotEquals(l, q);
        // every Q67 row's step fits; every legacy-only row is a clipped or out-of-scale step or a wider degraded range
        assertTrue(q.size() < l.size());
    }

    private static boolean hasPart(List<Card> cards, Part p, PartCode code) {
        return cards.stream().anyMatch(c -> c.impact().part(p).equals(code));
    }
}
