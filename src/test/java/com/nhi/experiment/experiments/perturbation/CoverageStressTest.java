package com.nhi.experiment.experiments.perturbation;

import com.nhi.experiment.data.NhimgCardLoader;
import com.nhi.experiment.data.V3Arm;
import com.nhi.experiment.data.V3DatasetLoader;
import com.nhi.experiment.data.V3Scenario;
import com.nhi.experiment.experiments.runners.ThreeModelRunner;
import com.nhi.experiment.models.common.Level;
import com.nhi.experiment.models.common.ModelOutcome;
import com.nhi.experiment.models.common.Provenance;
import com.nhi.experiment.models.common.SignalCell;
import com.nhi.experiment.models.common.V3Decision;
import com.nhi.experiment.models.common.V3Signal;
import com.nhi.experiment.models.guidebased.NhimgConfig;
import com.nhi.experiment.models.guidebased.NhimgModel;
import com.nhi.experiment.models.privilegeonly.PrivilegeOnlyBaseline;
import com.nhi.experiment.models.v3.V3Assessment;
import com.nhi.experiment.models.v3.V3ModelConfig;
import com.nhi.experiment.models.v3.V3RiskModel;
import com.nhi.experiment.models.worstcase.WorstCaseBaseline;
import com.nhi.experiment.experiments.perturbation.CoverageRules.RowStatus;
import com.nhi.experiment.models.guidebased.NhimgCodes.*;
import com.nhi.experiment.experiments.perturbation.PerturbationProtocol.Row;
import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.function.Function;

import static com.nhi.experiment.models.v2.V2CrosswalkModelTest.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Verification of the stress-test extension (coverage-completion-proposal.md section 5 and 9.2): B1 and B3 under the
 * perturbation families, the row status T / NO / DG, and the NHIMG override-flag rule (Q38 ruling).
 */
class CoverageStressTest {

    private static final List<V3Scenario> SCENARIOS = new V3DatasetLoader().loadDefault();
    private static final Map<String, Card> CARDS = new TreeMap<>(new NhimgCardLoader().loadDefault().cards());
    private static final V3RiskModel V3 = new V3RiskModel();
    private static final PrivilegeOnlyBaseline B1 = new PrivilegeOnlyBaseline();
    private static final WorstCaseBaseline B3 = new WorstCaseBaseline(V3);
    private static final Function<Map<V3Signal, SignalCell>, ModelOutcome> B1F = v -> B1.assess(v).outcome();
    private static final Function<Map<V3Signal, SignalCell>, ModelOutcome> B3F = v -> B3.assess(v, WorstCaseBaseline.Variant.B3).outcome();

    private static SortedMap<String, Map<V3Signal, SignalCell>> vectors(V3Arm arm) {
        SortedMap<String, Map<V3Signal, SignalCell>> m = new TreeMap<>();
        for (V3Scenario s : SCENARIOS) m.put(s.scenarioId(), s.vector(arm));
        return m;
    }

    private static SortedMap<String, Map<V3Signal, SignalCell>> one(Map<V3Signal, SignalCell> v) {
        SortedMap<String, Map<V3Signal, SignalCell>> m = new TreeMap<>();
        m.put("X", v);
        return m;
    }

    private static Row row(List<Row> rows, String family, String cell) {
        return rows.stream().filter(r -> r.family().equals(family) && r.cell().equals(cell)).findFirst().orElseThrow();
    }

    // ------------------------------------------------------------------ B1

    /** B1-1: F1 or F2 on any non-D4 unit leaves B1 unchanged, and the status (from the input set) is NO. */
    @Test void b1_1_nonD4RowsAreNoAndUnchanged() {
        int checked = 0;
        for (V3Arm arm : V3Arm.values()) {
            SortedMap<String, Map<V3Signal, SignalCell>> v = vectors(arm);
            for (Row r : PerturbationProtocol.signalModel("B1", arm.key(), v, B1F).rows()) {
                boolean f1f2 = r.family().equals("F1") || r.family().equals("F2") || r.family().equals("F2-fleet");
                if (!f1f2 || r.unit().equals("D4")) continue;
                assertEquals(RowStatus.NO, CoverageRules.signalRowStatus(CoverageRules.B1_READS, false, r, v.get(r.scenarioId())));
                assertEquals(r.base(), r.perturbed(), r.toString());
                checked++;
            }
        }
        assertTrue(checked > 500);
    }

    /** F3b counts as T for B1 only if the card has an A cell in D4. */
    @Test void b1_f3bIsTestedOnlyWithAnAssumedD4Cell() {
        for (V3Arm arm : V3Arm.values()) {
            SortedMap<String, Map<V3Signal, SignalCell>> v = vectors(arm);
            for (Row r : PerturbationProtocol.signalModel("B1", arm.key(), v, B1F).rows()) {
                if (!r.family().equals("F3b")) continue;
                Map<V3Signal, SignalCell> base = v.get(r.scenarioId());
                boolean aInD4 = CoverageRules.B1_READS.stream().anyMatch(s -> base.get(s).provenance() == Provenance.A);
                assertEquals(aInD4 ? RowStatus.T : RowStatus.NO, CoverageRules.signalRowStatus(CoverageRules.B1_READS, false, r, base));
            }
        }
    }

    @Test void b1_2_handCase() {
        EnumMap<V3Signal, SignalCell> v = with(V3Signal.D4_1, s(50), V3Signal.D4_2, s(25));
        ModelOutcome base = B1F.apply(v);
        assertEquals(new ModelOutcome(2, 2, V3Decision.INVESTIGATE, false, new double[]{2, 2}), base);
        List<Row> rows = PerturbationProtocol.signalModel("B1", "x", one(v), B1F).rows();
        Row f1 = row(rows, "F1", "D4.1");                      // B1-2a
        assertEquals(1, f1.perturbed().low());
        assertEquals(4, f1.perturbed().high());
        assertTrue(f1.perturbed().evidenceGap());
        assertEquals(V3Decision.INVESTIGATE, f1.perturbed().decision());
        assertFalse(f1.decisionChanged());
        assertTrue(f1.lowChanged() && f1.highChanged());
        Row f2 = row(rows, "F2", "D4.1 D4.2 D4.3");           // B1-2b
        assertEquals(0, f2.perturbed().low());
        assertEquals(4, f2.perturbed().high());
        assertEquals(V3Decision.INVESTIGATE, f2.perturbed().decision());
    }

    @Test void b1_3_missingMaximumCanLowerTheDecision() {
        List<Row> rows = PerturbationProtocol.signalModel("B1", "x", one(with(V3Signal.D4_1, s(100))), B1F).rows();
        Row f1 = row(rows, "F1", "D4.1");
        assertEquals(V3Decision.CRITICAL, f1.base().decision());
        assertEquals(0, f1.perturbed().low());
        assertEquals(4, f1.perturbed().high());
        assertEquals(V3Decision.INVESTIGATE, f1.perturbed().decision());
        assertEquals(-1, f1.decisionDirection());
    }

    // ------------------------------------------------------------------ B3

    @Test void b3_1_missingEvidenceRaisesB3() {
        EnumMap<V3Signal, SignalCell> v = with(V3Signal.D4_1, s(50), V3Signal.D6_1, s(50));
        V3Assessment a = V3.assess(v);
        assertEquals(Level.LOW, a.riskLow());
        assertEquals(Level.LOW, a.riskHigh());
        assertEquals(1, B3F.apply(v).high());
        assertEquals(V3Decision.MONITOR_REMEDIATE, B3F.apply(v).decision());
        Row f1 = row(PerturbationProtocol.signalModel("B3", "x", one(v), B3F).rows(), "F1", "D1.1");
        assertEquals(3, f1.perturbed().high());
        assertEquals(V3Decision.HIGH, f1.perturbed().decision());
        EnumMap<V3Signal, SignalCell> p = new EnumMap<>(v);
        p.put(V3Signal.D1_1, M);
        V3Assessment ap = V3.assess(p);
        assertEquals(Level.LOW, ap.riskLow());
        assertEquals(Level.HIGH, ap.riskHigh());
        assertEquals(V3Decision.INVESTIGATE, ap.decision());
        assertTrue(ap.evidenceGap());
    }

    /** B3-2 / B3-2a: R11 fires at baseline; removing D1.1 switches R11 off and B3 goes DOWN (through R11 only). */
    @Test void b3_2_r11CanLowerB3() {
        EnumMap<V3Signal, SignalCell> v = with(V3Signal.D1_1, s(75), V3Signal.D6_1, s(100), V3Signal.D4_1, SignalCell.assumed(),
                V3Signal.D4_2, SignalCell.assumed());
        V3Assessment a = V3.assess(v);
        assertTrue(a.r11Applied());
        assertEquals(Level.HIGH, a.riskLow());
        assertEquals(Level.VERY_HIGH, a.riskHigh());
        assertEquals(4, B3F.apply(v).high());
        Row f1 = row(PerturbationProtocol.signalModel("B3", "x", one(v), B3F).rows(), "F1", "D1.1");
        assertEquals(3, f1.perturbed().high());
        assertEquals(V3Decision.HIGH, f1.perturbed().decision());
        assertEquals(-1, f1.decisionDirection());
        EnumMap<V3Signal, SignalCell> p = new EnumMap<>(v);
        p.put(V3Signal.D1_1, M);
        V3Assessment ap = V3.assess(p);
        assertFalse(ap.r11Applied());
        assertEquals(Level.LOW, ap.riskLow());
        assertEquals(Level.HIGH, ap.riskHigh());
    }

    /**
     * B3-3 (property, as stated "B3 outputs identical"): F4a equals F4b +25 for B3 EXCEPT where F4a's lowered low vector
     * switches R11 off. The rows are labelled DG as documented; on S01-S30 the exception occurs on S22 D5.2 only (both arms).
     */
    @Test void b3_3_f4aDuplicatesF4bPlus25ExceptThroughR11() {
        Set<String> exceptions = new TreeSet<>();
        int pairs = 0;
        for (V3Arm arm : V3Arm.values()) {
            SortedMap<String, Map<V3Signal, SignalCell>> v = vectors(arm);
            List<Row> rows = PerturbationProtocol.signalModel("B3", arm.key(), v, B3F).rows();
            Map<String, Row> plus = new HashMap<>();
            for (Row r : rows) if (r.family().equals("F4b") && r.direction().equals("+25")) plus.put(r.scenarioId() + r.cell(), r);
            for (Row r : rows) {
                if (!r.family().equals("F4a")) continue;
                assertEquals(RowStatus.DG, CoverageRules.signalRowStatus(CoverageRules.ALL_SIGNALS, true, r, v.get(r.scenarioId())));
                Row twin = plus.get(r.scenarioId() + r.cell());
                ModelOutcome expected = twin != null ? twin.perturbed() : r.base();
                pairs++;
                if (!expected.equals(r.perturbed())) {
                    exceptions.add(arm.key() + " " + r.scenarioId() + " " + r.cell());
                    assertTrue(V3.bounds(v.get(r.scenarioId())).r11Applied(), "exception must be an R11 card");
                }
            }
        }
        assertEquals(228, pairs);
        assertEquals(Set.of("arm1 S22 D5.2", "arm2 S22 D5.2"), exceptions);
    }

    /** Synthetic counterexample to B3-3 "by construction": D5.2 = 50 with D4.1/D4.2 assumed. */
    @Test void b3_3_syntheticCounterexample() {
        EnumMap<V3Signal, SignalCell> v = with(V3Signal.D5_2, s(50), V3Signal.D6_1, s(100), V3Signal.D4_1, SignalCell.assumed(),
                V3Signal.D4_2, SignalCell.assumed());
        List<Row> rows = PerturbationProtocol.signalModel("B3", "x", one(v), B3F).rows();
        Row f4a = row(rows, "F4a", "D5.2");
        Row plus = rows.stream().filter(r -> r.family().equals("F4b") && r.cell().equals("D5.2") && r.direction().equals("+25")).findFirst().orElseThrow();
        assertNotEquals(plus.perturbed().high(), f4a.perturbed().high());
    }

    /** B3-4 (property): the unknown-rule swap leaves B3 unchanged on every baseline and perturbed vector (status NO). */
    @Test void b3_4_swapIsANoOpForB3() {
        WorstCaseBaseline swapped = new WorstCaseBaseline(new V3RiskModel(V3ModelConfig.defaults()
                .withUnknownLikelihoodFloor(V3ModelConfig.UnknownLikelihoodFloor.MEDIUM)));
        Function<Map<V3Signal, SignalCell>, ModelOutcome> sw = v -> swapped.assess(v, WorstCaseBaseline.Variant.B3).outcome();
        for (V3Arm arm : V3Arm.values()) {
            List<Row> a = PerturbationProtocol.signalModel("B3", arm.key(), vectors(arm), B3F).rows();
            List<Row> b = PerturbationProtocol.signalModel("B3", arm.key(), vectors(arm), sw).rows();
            assertEquals(a, b);
        }
    }

    // ------------------------------------------------------------------ status for v3, weighted-average and NHIMG

    /** v3 / weighted-average: only F2 and F2-fleet rows whose dimension has no non-M applicable cell are NO. */
    @Test void signalModelNoRowsAreExactlyTheAllMissingDimensions() {
        Function<Map<V3Signal, SignalCell>, ModelOutcome> v3f = v -> ThreeModelRunner.v3Outcome(V3.assess(v));
        for (V3Arm arm : V3Arm.values()) {
            SortedMap<String, Map<V3Signal, SignalCell>> v = vectors(arm);
            for (Row r : PerturbationProtocol.signalModel("v3", arm.key(), v, v3f).rows()) {
                RowStatus st = CoverageRules.signalRowStatus(CoverageRules.ALL_SIGNALS, false, r, v.get(r.scenarioId()));
                boolean f2 = r.family().equals("F2") || r.family().equals("F2-fleet");
                boolean allMissing = f2 && Arrays.stream(V3Signal.values()).filter(s -> s.dimension().equals(r.unit()))
                        .map(s -> v.get(r.scenarioId()).get(s)).filter(SignalCell::isApplicable)
                        .allMatch(c -> c.provenance() == Provenance.M);
                assertEquals(allMissing ? RowStatus.NO : RowStatus.T, st, r.toString());
                if (st == RowStatus.NO) assertEquals(r.base(), r.perturbed());
            }
        }
    }

    /** NHIMG: NO exactly when the operation leaves the card unchanged (e.g. F2-N with nothing linked), never otherwise. */
    @Test void nhimgNoRowsAreUnchangedCards() {
        NhimgModel m = new NhimgModel();
        List<Row> rows = PerturbationProtocol.nhimg("nhimg-based", CARDS, CoverageRules.nhimgWithFlagRule(m, CARDS)).rows();
        int no = 0;
        for (Row r : rows) {
            RowStatus st = CoverageRules.nhimgRowStatus(r, CARDS.get(r.scenarioId()));
            if (r.family().equals("F2-N") || r.family().equals("F2-N-all"))
                assertEquals(r.cell().isEmpty() ? RowStatus.NO : RowStatus.T, st, r.toString());
            if (st == RowStatus.NO) { no++; assertEquals(r.base(), r.perturbed()); }
        }
        assertEquals(294, no);
    }

    // ------------------------------------------------------------------ NHIMG override-flag rule

    private static Card card(Leak leak, boolean dorm, int e, int g, int o, int u) {
        EnumMap<Factor, FactorCode> f = new EnumMap<>(Factor.class);
        f.put(Factor.EXPOSURE, FactorCode.known(e, "store"));
        f.put(Factor.AGE, FactorCode.known(g, "valid"));
        f.put(Factor.OWNERSHIP, FactorCode.known(o, "owner"));
        f.put(Factor.USAGE, FactorCode.known(u, "use"));
        return new Card("X", ImpactParts.of(Ctrl.NO, PartCode.known(3), PartCode.known(3), PartCode.known(3), PartCode.known(3)),
                f, leak, false, dorm, false);
    }

    /** Hand case: LEAK ext, exposure 9 -> Critical. Exposure dropped: low vector without LEAK (Low), high vector with LEAK (Critical). */
    @Test void leakBecomesUnknownWhenExposureIsRemoved() {
        NhimgModel m = new NhimgModel();
        Card base = card(Leak.EXT, false, 9, 1, 1, 2);
        assertEquals(4, m.assess(base).low().level());
        Card pert = base.withFactor(Factor.EXPOSURE, FactorCode.unknown());
        NhimgModel.Assessment fixed = m.assess(pert);
        assertEquals(4, fixed.low().level());                       // flags held fixed (before)
        NhimgModel.Assessment rule = CoverageRules.assessWithFlagRule(m, base, pert);
        assertEquals(7, rule.low().likelihoodSum());                 // 3 + 1 + 1 + 2: Low band
        assertEquals(1, rule.low().level());                         // impact Medium x likelihood Low
        assertEquals(4, rule.high().level());
        assertEquals(V3Decision.INVESTIGATE, rule.decision());
        assertTrue(rule.evidenceGap());
        // a shift (premise not removed) keeps the flag
        Card shifted = base.withFactor(Factor.EXPOSURE, FactorCode.known(7, "store"));
        assertEquals(m.assess(shifted), CoverageRules.assessWithFlagRule(m, base, shifted));
        // a card without the flag is unaffected by the rule
        Card noLeak = card(Leak.NO, false, 9, 1, 1, 2);
        Card noLeakPert = noLeak.withFactor(Factor.EXPOSURE, FactorCode.unknown());
        assertEquals(m.assess(noLeakPert), CoverageRules.assessWithFlagRule(m, noLeak, noLeakPert));
    }

    @Test void dormAdmBecomesUnknownWhenUsageOrPrivilegeIsRemoved() {
        NhimgModel m = new NhimgModel();
        Card base = card(Leak.NO, true, 1, 1, 1, 2);
        assertEquals(3, m.assess(base).low().level());              // DORM-ADM raises Low to High
        Card noUsage = base.withFactor(Factor.USAGE, FactorCode.unknown());
        assertTrue(CoverageRules.dormAdmPremiseRemoved(base, noUsage));
        NhimgModel.Assessment r = CoverageRules.assessWithFlagRule(m, base, noUsage);
        assertEquals(1, r.low().level());                            // impact Medium, likelihood 1+1+1+3 = 6 Low -> Low
        assertEquals(3, r.high().level());
        Card noPriv = base.withImpact(PerturbationProtocol.privilegeUnknown(base.impact()));
        assertTrue(CoverageRules.dormAdmPremiseRemoved(base, noPriv));
        assertFalse(CoverageRules.leakPremiseRemoved(base, noPriv));
        assertTrue(CoverageRules.assessWithFlagRule(m, base, noPriv).low().level() < 3);
    }

    /** The NHIMG baseline is unchanged by the rule: every card evaluated against itself equals the default assessment. */
    @Test void nhimgBaselineUnchangedByFlagRule() {
        for (NhimgConfig cfg : List.of(NhimgConfig.primary(), NhimgConfig.nS2(), NhimgConfig.nS3(), NhimgConfig.nS4(), NhimgConfig.nS6(), NhimgConfig.vG())) {
            NhimgModel m = new NhimgModel(cfg);
            for (Card c : CARDS.values()) {
                assertEquals(m.assess(c), m.assess(c, false, false));
                assertEquals(m.assess(c), CoverageRules.assessWithFlagRule(m, c, c));
            }
        }
    }

    /** On S01-S30 the rule changes rows only on cards whose flag fires (S05, S21 LEAK ext; S08 DORM-ADM). */
    @Test void flagRuleTouchesOnlyFiringFlagCards() {
        NhimgModel m = new NhimgModel();
        List<Row> fixed = PerturbationProtocol.nhimg("n", CARDS, c -> m.assess(c).outcome()).rows();
        List<Row> rule = PerturbationProtocol.nhimg("n", CARDS, CoverageRules.nhimgWithFlagRule(m, CARDS)).rows();
        assertEquals(fixed.size(), rule.size());
        Set<String> changedCards = new TreeSet<>();
        for (int i = 0; i < fixed.size(); i++) {
            assertEquals(fixed.get(i).base(), rule.get(i).base());
            if (!fixed.get(i).perturbed().equals(rule.get(i).perturbed())) {
                changedCards.add(rule.get(i).scenarioId());
                assertFalse(CoverageRules.flagRuleNote(rule.get(i), CARDS.get(rule.get(i).scenarioId()), m.config()).isEmpty());
            }
        }
        assertTrue(Set.of("S05", "S08", "S21").containsAll(changedCards), changedCards.toString());
        assertTrue(changedCards.contains("S05"));
    }
}
