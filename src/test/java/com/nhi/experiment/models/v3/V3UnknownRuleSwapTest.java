package com.nhi.experiment.models.v3;

import com.nhi.experiment.data.V3Arm;
import com.nhi.experiment.data.V3DatasetLoader;
import com.nhi.experiment.data.V3Scenario;
import com.nhi.experiment.experiments.baseline.V3BaselineValidation;
import com.nhi.experiment.experiments.report5protocol.V3PerturbationHarness;
import com.nhi.experiment.models.common.Level;
import com.nhi.experiment.models.common.Provenance;
import com.nhi.experiment.models.common.SignalCell;
import com.nhi.experiment.models.common.V3Decision;
import com.nhi.experiment.models.common.V3Signal;

import com.nhi.experiment.models.v3.V3ModelConfig.UnknownLikelihoodFloor;
import com.nhi.experiment.experiments.report5protocol.V3PerturbationHarness.Condition;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unknown-rule swap, v3 side (P-044, approved by the researcher 2026-11-13; rulings A1 = M or R triggers,
 * A2 = R11 reads the unraised likelihood). Tests V1-V10 of {@code docs/research/unknown-rule-swap-spec.md}
 * section 2.7, hand-computed from SPEC_v3. Unlisted signals are S0 = 0, as in the spec table.
 * This is verification of the implementation, not validation.
 */
class V3UnknownRuleSwapTest {

    private static final V3RiskModel OFF = new V3RiskModel();
    private static final V3RiskModel ON = new V3RiskModel(
            V3ModelConfig.defaults().withUnknownLikelihoodFloor(UnknownLikelihoodFloor.MEDIUM));

    /** Spec convention for V2-V8: unlisted signals are S0 = 0. */
    private static EnumMap<V3Signal, SignalCell> s0(Object... pairs) {
        EnumMap<V3Signal, SignalCell> v = new EnumMap<>(V3Signal.class);
        for (V3Signal s : V3Signal.values()) v.put(s, SignalCell.supportedZero());
        for (int i = 0; i < pairs.length; i += 2) v.put((V3Signal) pairs[i], (SignalCell) pairs[i + 1]);
        return v;
    }

    private static void assertBounds(V3Assessment a, Level lLo, Level lHi, Level iLo, Level iHi, Level rLo, Level rHi,
                                     boolean gap, V3Decision decision) {
        assertAll(
                () -> assertEquals(List.of(lLo, lHi), List.of(a.likelihoodLow(), a.likelihoodHigh()), "likelihood"),
                () -> assertEquals(List.of(iLo, iHi), List.of(a.impactLow(), a.impactHigh()), "impact"),
                () -> assertEquals(List.of(rLo, rHi), List.of(a.riskLow(), a.riskHigh()), "risk"),
                () -> assertEquals(gap, a.evidenceGap(), "gap"),
                () -> assertEquals(decision, a.decision(), "decision"));
    }

    // ---- configuration and label

    @Test void defaultIsOffAndLabelUnchanged() {
        V3ModelConfig d = V3ModelConfig.defaults();
        assertEquals(UnknownLikelihoodFloor.NONE, d.unknownLikelihoodFloor());
        assertEquals("matrix=tailored cap=75 floor=on bound=on", d.describe());
        V3ModelConfig none = d.withUnknownLikelihoodFloor(UnknownLikelihoodFloor.NONE);
        assertEquals(d, none);
        assertEquals(d.hashCode(), none.hashCode());
        assertEquals(d.describe(), none.describe());
    }

    @Test void swapLabelIsRecordedInDescribeEqualsAndHashCode() {
        V3ModelConfig on = ON.config();
        assertEquals("matrix=tailored cap=75 floor=on bound=on unknownRule=nhimg", on.describe());
        assertNotEquals(V3ModelConfig.defaults(), on);
        assertNotEquals(V3ModelConfig.defaults().hashCode(), on.hashCode());
        // other builders keep the setting
        assertEquals(UnknownLikelihoodFloor.MEDIUM, on.withNistMatrix().withD43Cap(50).withDamageFloor(false)
                .withBoundByConsequence(false).unknownLikelihoodFloor());
    }

    @Test void likelihoodSideHasThirteenSignalsAndExcludesImpactSide() {
        assertEquals(13, V3RiskModel.LIKELIHOOD_SIDE.size());
        for (V3Signal s : List.of(V3Signal.D4_1, V3Signal.D4_2, V3Signal.D6_1, V3Signal.D6_2))
            assertFalse(V3RiskModel.LIKELIHOOD_SIDE.contains(s), s.id());
        for (V3Signal s : V3Signal.values()) {
            boolean impactSide = s.role() == V3Signal.Role.CAPABILITY || s.role() == V3Signal.Role.CONSEQUENCE;
            assertEquals(!impactSide, V3RiskModel.LIKELIHOOD_SIDE.contains(s), s.id());
        }
    }

    @Test void impactSideUnknownNeverTriggers() {
        var v = s0(V3Signal.D6_1, SignalCell.missing(), V3Signal.D4_1, SignalCell.range(25, 100));
        V3Assessment off = OFF.assess(v), on = ON.assess(v);
        assertEquals(off, on);
        assertFalse(on.unknownFloorApplied());
    }

    // ---- V1: no likelihood-side M or R -> identical field by field

    @Test void v1NoLikelihoodUnknownIsIdenticalFieldByField() {
        Random rnd = new Random(20261113L);
        Provenance[] codes = {Provenance.S, Provenance.S0, Provenance.A, Provenance.NA};
        for (int iter = 0; iter < 5000; iter++) {
            EnumMap<V3Signal, SignalCell> v = new EnumMap<>(V3Signal.class);
            for (V3Signal s : V3Signal.values()) {
                boolean likelihoodSide = V3RiskModel.LIKELIHOOD_SIDE.contains(s);
                v.put(s, likelihoodSide ? cell(codes[rnd.nextInt(codes.length)], rnd) : randomCell(rnd));
            }
            assertFalse(V3RiskModel.hasLikelihoodUnknown(v));
            V3Assessment off = OFF.assess(v), on = ON.assess(v);
            assertEquals(off, on, v.toString());
            assertFalse(on.unknownFloorApplied());
        }
    }

    // ---- V2 to V8 (spec table, hand-computed)

    @Test void v2LeakageMissing() {
        var v = s0(V3Signal.D5_2, SignalCell.missing(), V3Signal.D4_1, SignalCell.supported(25), V3Signal.D6_1, SignalCell.supported(25));
        V3Assessment off = OFF.assess(v);
        assertBounds(off, Level.VERY_LOW, Level.VERY_HIGH, Level.LOW, Level.LOW, Level.VERY_LOW, Level.HIGH, true, V3Decision.INVESTIGATE);
        assertFalse(off.unknownFloorApplied());
        V3Assessment on = ON.assess(v);
        assertBounds(on, Level.MODERATE, Level.VERY_HIGH, Level.LOW, Level.LOW, Level.LOW, Level.HIGH, true, V3Decision.INVESTIGATE);
        assertTrue(on.unknownFloorApplied());
        assertEquals(off.high(), on.high());
    }

    @Test void v3PrivilegeGapMissingClosesTheGap() {
        var v = s0(V3Signal.D4_3, SignalCell.missing());
        V3Assessment off = OFF.assess(v);
        assertBounds(off, Level.VERY_LOW, Level.HIGH, Level.VERY_LOW, Level.VERY_LOW, Level.VERY_LOW, Level.LOW, true, V3Decision.INVESTIGATE);
        V3Assessment on = ON.assess(v);
        assertBounds(on, Level.MODERATE, Level.HIGH, Level.VERY_LOW, Level.VERY_LOW, Level.LOW, Level.LOW, false,
                V3Decision.MONITOR_REMEDIATE);
        assertTrue(on.unknownFloorApplied());
    }

    @Test void v4PartialRangeTriggersUnderRulingA1() {
        var v = s0(V3Signal.D4_3, SignalCell.range(25, 100), V3Signal.D4_1, SignalCell.supported(25), V3Signal.D6_1, SignalCell.supported(50));
        V3Assessment off = OFF.assess(v);
        assertBounds(off, Level.LOW, Level.HIGH, Level.MODERATE, Level.MODERATE, Level.LOW, Level.HIGH, true, V3Decision.INVESTIGATE);
        V3Assessment on = ON.assess(v);   // A1-a (researcher ruling 2026-11-12): R counts as unknown
        assertBounds(on, Level.MODERATE, Level.HIGH, Level.MODERATE, Level.MODERATE, Level.MODERATE, Level.HIGH, true, V3Decision.INVESTIGATE);
        assertTrue(on.unknownFloorApplied());
    }

    @Test void v5R11ReadsTheUnraisedLikelihood() {
        var v = s0(V3Signal.D4_1, SignalCell.assumed(), V3Signal.D4_2, SignalCell.assumed(), V3Signal.D5_2, SignalCell.missing(),
                V3Signal.D6_1, SignalCell.supported(75));
        V3Assessment off = OFF.assess(v);
        assertFalse(off.r11Applied());
        assertBounds(off, Level.VERY_LOW, Level.VERY_HIGH, Level.MODERATE, Level.MODERATE, Level.LOW, Level.HIGH, true, V3Decision.INVESTIGATE);
        V3Assessment on = ON.assess(v);
        assertFalse(on.r11Applied(), "R11 must read the unraised low likelihood (ruling A2)");
        // If R11 read the raised level, high impact would be High and high risk Very high: these asserts would fail.
        assertBounds(on, Level.MODERATE, Level.VERY_HIGH, Level.MODERATE, Level.MODERATE, Level.MODERATE, Level.HIGH, true,
                V3Decision.INVESTIGATE);
        assertTrue(on.unknownFloorApplied());
    }

    @Test void v6FloorActsAfterActivityEscalation() {
        var v = s0(V3Signal.D3_1, SignalCell.missing(), V3Signal.D4_1, SignalCell.supported(25), V3Signal.D6_1, SignalCell.supported(25));
        V3Assessment off = OFF.assess(v);
        assertBounds(off, Level.VERY_LOW, Level.VERY_HIGH, Level.LOW, Level.LOW, Level.VERY_LOW, Level.HIGH, true, V3Decision.INVESTIGATE);
        V3Assessment on = ON.assess(v);
        assertBounds(on, Level.MODERATE, Level.VERY_HIGH, Level.LOW, Level.LOW, Level.LOW, Level.HIGH, true, V3Decision.INVESTIGATE);
        assertEquals(0, on.low().rawActivityScore(), "the floor acts on the level, not on the D3 signal");
    }

    @Test void v7GuardKeepsLowAtOrBelowHigh() {
        var v = s0(V3Signal.D1_2, SignalCell.range(0, 25), V3Signal.D4_1, SignalCell.supported(25), V3Signal.D6_1, SignalCell.supported(25));
        V3Assessment off = OFF.assess(v);
        assertBounds(off, Level.VERY_LOW, Level.LOW, Level.LOW, Level.LOW, Level.VERY_LOW, Level.LOW, true, V3Decision.INVESTIGATE);
        V3Assessment on = ON.assess(v);
        assertBounds(on, Level.LOW, Level.LOW, Level.LOW, Level.LOW, Level.LOW, Level.LOW, false, V3Decision.MONITOR_REMEDIATE);
        assertTrue(on.unknownFloorApplied());
    }

    @Test void v8NotApplicableAndAssumedDoNotTrigger() {
        var v = s0(V3Signal.D4_3, SignalCell.notApplicable(), V3Signal.D1_2, SignalCell.assumed());
        assertFalse(V3RiskModel.hasLikelihoodUnknown(v));
        V3Assessment off = OFF.assess(v), on = ON.assess(v);
        assertEquals(off, on);
        assertFalse(on.unknownFloorApplied());
    }

    // ---- reporting fields (spec 2.4)

    @Test void driverIsFromTheUnraisedLowVectorWithUnknownFloorAppended() {
        var v = s0(V3Signal.D5_2, SignalCell.missing(), V3Signal.D4_1, SignalCell.supported(25), V3Signal.D6_1, SignalCell.supported(25));
        assertEquals("Impact only", OFF.assess(v).driver());
        assertEquals("Impact only/unknown floor", ON.assess(v).driver());
        // unraised driver keeps "damage floor" from the unraised low vector (impact High, likelihood Very low)
        var w = s0(V3Signal.D5_2, SignalCell.missing(), V3Signal.D4_1, SignalCell.supported(75), V3Signal.D6_1, SignalCell.supported(75));
        assertEquals("Impact only/damage floor", OFF.assess(w).driver());
        assertEquals("Impact only/damage floor/unknown floor", ON.assess(w).driver());
    }

    @Test void noChangeWhenLowLikelihoodIsAlreadyModerate() {
        var v = s0(V3Signal.D5_2, SignalCell.missing(), V3Signal.D1_1, SignalCell.supported(50));
        V3Assessment off = OFF.assess(v), on = ON.assess(v);
        assertEquals(off, on);
        assertFalse(on.unknownFloorApplied());
    }

    // ---- V9: property over all codes

    @Test void v9PropertyHighSideIdenticalLowNeverFalls() {
        Random rnd = new Random(44L);
        int applied = 0;
        for (V3ModelConfig base : List.of(V3ModelConfig.defaults(), V3ModelConfig.defaults().withNistMatrix(),
                V3ModelConfig.defaults().withDamageFloor(false), V3ModelConfig.defaults().withD43Cap(50),
                V3ModelConfig.defaults().withD43Cap(100), V3ModelConfig.defaults().withBoundByConsequence(false))) {
            V3RiskModel off = new V3RiskModel(base);
            V3RiskModel on = new V3RiskModel(base.withUnknownLikelihoodFloor(UnknownLikelihoodFloor.MEDIUM));
            for (int iter = 0; iter < 4000; iter++) {
                EnumMap<V3Signal, SignalCell> v = new EnumMap<>(V3Signal.class);
                for (V3Signal s : V3Signal.values()) v.put(s, randomCell(rnd));
                V3Assessment a = off.assess(v), b = on.assess(v);
                String ctx = base.describe() + " " + v;
                assertEquals(a.high(), b.high(), ctx);
                assertEquals(a.r11Applied(), b.r11Applied(), ctx);
                assertEquals(a.impactLow(), b.impactLow(), ctx);
                assertTrue(b.likelihoodLow().ordinal() >= a.likelihoodLow().ordinal(), ctx);
                assertTrue(b.riskLow().ordinal() >= a.riskLow().ordinal(), ctx);
                assertTrue(b.likelihoodLow().ordinal() <= b.likelihoodHigh().ordinal(), ctx);
                assertTrue(b.riskLow().ordinal() <= b.riskHigh().ordinal(), ctx);
                if (!V3RiskModel.hasLikelihoodUnknown(v)) assertEquals(a, b, ctx);
                if (b.unknownFloorApplied()) {
                    applied++;
                    assertTrue(V3RiskModel.hasLikelihoodUnknown(v), ctx);
                    assertEquals(Math.min(2, a.likelihoodHigh().ordinal()), b.likelihoodLow().ordinal(), ctx);
                } else {
                    assertEquals(a, b, ctx);
                }
            }
        }
        assertTrue(applied > 1000, "property test exercised the floor " + applied + " times");
    }

    // ---- V10: regression, switch off (explicit NONE): 60/60 and SPEC section 8 totals

    @Test void v10SwitchOffReproducesTheContract() {
        V3RiskModel none = new V3RiskModel(V3ModelConfig.defaults().withUnknownLikelihoodFloor(UnknownLikelihoodFloor.NONE));
        List<V3Scenario> scenarios = new V3DatasetLoader().loadDefault();
        V3BaselineValidation.Result r = new V3BaselineValidation(none).run(scenarios, V3BaselineValidation.DEFAULT_EXPECTED);
        assertEquals(60, r.total());
        assertTrue(r.allMatch(), "60/60 expected outputs with the switch off");
        for (V3BaselineValidation.Row row : r.rows()) assertFalse(row.computed().unknownFloorApplied());
        V3PerturbationHarness.Result p = new V3PerturbationHarness(none).run(scenarios);
        assertEquals(14, p.eligible()); // 2026-12-05 behavior recode; previously 16, 47/77/34, 29/77/23
        assertEquals(List.of(37, 65, 32), totals(p.condition(Condition.MISSING)));
        assertEquals(List.of(24, 65, 21), totals(p.condition(Condition.DEGRADED)));
        assertEquals(List.of(24, 113, 24), totals(p.condition(Condition.INCORRECT)));
    }

    /** Spec 2.6 item 3 (input counts): the trigger holds on S02, S29 in Arm 1 and on 18 cards in Arm 2. */
    @Test void triggerSetOnScenarioInputsMatchesSpecInputCounts() {
        List<String> arm1 = new ArrayList<>(), arm2 = new ArrayList<>();
        for (V3Scenario s : new V3DatasetLoader().loadDefault()) {
            if (V3RiskModel.hasLikelihoodUnknown(s.vector(V3Arm.ARM1))) arm1.add(s.scenarioId());
            if (V3RiskModel.hasLikelihoodUnknown(s.vector(V3Arm.ARM2))) arm2.add(s.scenarioId());
        }
        // 2026-12-05 behavior recode: D3 is missing on the 11 recoded cards, so the likelihood-unknown trigger now also holds on them (previously S02, S29 / 18 cards).
        assertEquals(List.of("S02", "S03", "S05", "S08", "S17", "S19", "S21", "S22", "S23", "S24", "S29", "S30"), arm1);
        assertEquals(List.of("S01", "S02", "S03", "S04", "S05", "S07", "S08", "S09", "S11", "S15", "S17", "S18", "S19", "S21", "S22", "S23",
                "S24", "S25", "S26", "S27", "S29", "S30"), arm2);
    }

    private static List<Integer> totals(V3PerturbationHarness.ConditionSummary s) {
        return List.of(s.affected(), s.tests(), s.decisionChanged());
    }

    private static final int[] ANCHORS = {0, 25, 50, 75, 100};

    private static SignalCell randomCell(Random rnd) {
        return cell(Provenance.values()[rnd.nextInt(Provenance.values().length)], rnd);
    }

    private static SignalCell cell(Provenance p, Random rnd) {
        return switch (p) {
            case S -> SignalCell.supported(ANCHORS[rnd.nextInt(5)]);
            case S0 -> SignalCell.supportedZero();
            case A -> SignalCell.assumed();
            case NA -> SignalCell.notApplicable();
            case M -> SignalCell.missing();
            case R -> {
                int lo = rnd.nextInt(5), hi = lo + rnd.nextInt(5 - lo);
                yield SignalCell.range(ANCHORS[lo], ANCHORS[hi]);
            }
        };
    }
}
