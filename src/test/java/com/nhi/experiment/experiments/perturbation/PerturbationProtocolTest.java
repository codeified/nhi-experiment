package com.nhi.experiment.experiments.perturbation;

import com.nhi.experiment.data.NhimgCardLoader;
import com.nhi.experiment.data.V3Arm;
import com.nhi.experiment.data.V3DatasetLoader;
import com.nhi.experiment.data.V3Scenario;
import com.nhi.experiment.experiments.runners.ThreeModelRunner;
import com.nhi.experiment.models.common.ModelOutcome;
import com.nhi.experiment.models.common.PriorityQueueStats;
import com.nhi.experiment.models.common.Provenance;
import com.nhi.experiment.models.common.SignalCell;
import com.nhi.experiment.models.common.V3Decision;
import com.nhi.experiment.models.common.V3Signal;
import com.nhi.experiment.models.guidebased.NhimgConfig;
import com.nhi.experiment.models.guidebased.NhimgModel;
import com.nhi.experiment.models.v3.V3Assessment;
import com.nhi.experiment.models.v3.V3RiskModel;
import com.nhi.experiment.models.weightedaverage.WeightedAverageModel;
import com.nhi.experiment.models.guidebased.NhimgCodes.*;
import com.nhi.experiment.experiments.perturbation.PerturbationProtocol.Row;
import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/** Verification of the common perturbation protocol (analysis plan 11.2, 11.2a). */
class PerturbationProtocolTest {

    private static final List<V3Scenario> SCENARIOS = new V3DatasetLoader().loadDefault();
    private static final Map<String, Card> CARDS = new NhimgCardLoader().loadDefault().cards();
    private static final V3RiskModel V3 = new V3RiskModel();
    private static final Function<Map<V3Signal, SignalCell>, ModelOutcome> V3F = v -> ThreeModelRunner.v3Outcome(V3.assess(v));

    private static Map<String, Map<V3Signal, SignalCell>> vectors(V3Arm arm) {
        Map<String, Map<V3Signal, SignalCell>> m = new TreeMap<>();
        for (V3Scenario s : SCENARIOS) m.put(s.scenarioId(), s.vector(arm));
        return m;
    }

    /**
     * Cross-check against the reference-pack contract: restricted to the SPEC_v3 section 8 eligible set
     * (Arm 1, low = high), the per-cell families reproduce perturbation_expected.json:
     * missing (F1) 47/77 affected, 34 decisions changed; incorrect (F4b) 30/134, 30 changed;
     * degraded (F4a, built here as one range cell) 29/77, 23 changed.
     */
    @Test void perCellFamiliesReproduceReferencePerturbationTotalsOnEligibleSet() {
        Map<?, ?> exp = (Map<?, ?>) V3DatasetLoader.readJson(V3DatasetLoader.REFERENCE_DATA_DIR.resolve("perturbation_expected.json"));
        List<Row> rows = PerturbationProtocol.signalModel("v3", "arm1", vectors(V3Arm.ARM1), V3F).rows();
        Set<String> eligible = new TreeSet<>();
        for (V3Scenario s : SCENARIOS) {
            V3Assessment a = V3.assess(s.vector(V3Arm.ARM1));
            if (!a.evidenceGap()) eligible.add(s.scenarioId());
        }
        assertEquals(((Number) exp.get("eligible")).intValue(), eligible.size());
        for (String[] pair : new String[][]{{"F1", "missing"}, {"F4a", "degraded"}, {"F4b", "incorrect"}}) {
            List<Row> fam = rows.stream().filter(r -> r.family().equals(pair[0]) && eligible.contains(r.scenarioId())).toList();
            Map<?, ?> e = (Map<?, ?>) exp.get(pair[1]);
            long affected = fam.stream().filter(r -> pair[1].equals("incorrect")
                    ? r.perturbed().low() != r.base().low() : r.perturbed().low() != r.perturbed().high()).count();
            long changed = fam.stream().filter(Row::decisionChanged).count();
            assertEquals(((Number) e.get("tests")).intValue(), fam.size(), pair[1] + " tests");
            assertEquals(((Number) e.get("affected")).intValue(), (int) affected, pair[1] + " affected");
            assertEquals(((Number) e.get("dec_changed")).intValue(), (int) changed, pair[1] + " decisions changed");
        }
    }

    @Test void unitCountsPerFamily() {
        for (V3Arm arm : V3Arm.values()) {
            List<Row> rows = PerturbationProtocol.signalModel("v3", arm.key(), vectors(arm), V3F).rows();
            assertEquals(180, rows.stream().filter(r -> r.family().equals("F2")).count());
            assertEquals(180, rows.stream().filter(r -> r.family().equals("F2-fleet")).count());
            assertEquals(30, rows.stream().filter(r -> r.family().equals("F3b")).count());
            long sCells = 0, aCells = 0;
            for (V3Scenario s : SCENARIOS)
                for (SignalCell c : s.vector(arm).values()) {
                    if (c.provenance().isEvidenced()) sCells++;
                    if (c.provenance() == Provenance.A) aCells++;
                }
            assertEquals(sCells, rows.stream().filter(r -> r.family().equals("F1")).count());
            assertEquals(sCells, rows.stream().filter(r -> r.family().equals("F4a")).count());
            assertEquals(aCells, rows.stream().filter(r -> r.family().equals("F3a")).count());
        }
        List<Row> nh = PerturbationProtocol.nhimg("nhimg-based", CARDS, c -> new NhimgModel().assess(c).outcome()).rows();
        assertEquals(180, nh.stream().filter(r -> r.family().equals("F2-N")).count());
        assertEquals(180, nh.stream().filter(r -> r.family().equals("F2-N-all")).count());
        assertEquals(210, nh.stream().filter(r -> r.family().equals("F2-fleet-N")).count());   // 6 dims + no-activity
    }

    /** Hand case: F2 on D6 for a synthetic v3 vector. */
    @Test void f2SetsWholeDimensionMissingAndKeepsNa() {
        EnumMap<V3Signal, SignalCell> v = new EnumMap<>(V3Signal.class);
        for (V3Signal s : V3Signal.values()) v.put(s, SignalCell.supportedZero());
        v.put(V3Signal.D4_1, SignalCell.supported(75));
        v.put(V3Signal.D6_1, SignalCell.supported(75));
        v.put(V3Signal.D6_2, SignalCell.notApplicable());
        List<Row> rows = PerturbationProtocol.signalModel("v3", "x", Map.of("X", v), V3F).rows();
        Row d6 = rows.stream().filter(r -> r.family().equals("F2") && r.unit().equals("D6")).findFirst().orElseThrow();
        assertEquals("D6.1", d6.cell());                              // D6.2 is NA and stays NA
        // baseline: likelihood VL, impact High -> floor High (3-3, HIGH). D6 missing: consequence 0..4 ->
        // low impact MIN(ceil((3+0)/2), 0) = 0 -> risk VL; high impact MIN(ceil(7/2), 4) = 4 -> floor High (3)
        assertEquals(3, d6.base().low());
        assertEquals(0, d6.perturbed().low());
        assertEquals(3, d6.perturbed().high());
        assertEquals(V3Decision.INVESTIGATE, d6.perturbed().decision());
        assertTrue(d6.decisionChanged());
        assertEquals(-1, d6.decisionDirection());
    }

    /** F2-N linkage hand cases (analysis plan 11.2a; card-scores 2.7). */
    @Test void f2nLinkageAnyAndAllRules() {
        // S02 exposure [mech, store]: D1 and D5 under "any"; never under "all"
        assertTrue(PerturbationProtocol.f2(CARDS.get("S02"), "D1", false).card().factor(Factor.EXPOSURE).isUnknown());
        assertTrue(PerturbationProtocol.f2(CARDS.get("S02"), "D5", false).card().factor(Factor.EXPOSURE).isUnknown());
        assertFalse(PerturbationProtocol.f2(CARDS.get("S02"), "D1", true).card().factor(Factor.EXPOSURE).isUnknown());
        // S02 age [valid] -> D1 under both rules
        assertTrue(PerturbationProtocol.f2(CARDS.get("S02"), "D1", true).card().factor(Factor.AGE).isUnknown());
        // "no telemetry" (D3): usage U on [anom] cards S12, S13, S15 only
        Set<String> d3 = new TreeSet<>();
        for (Card c : CARDS.values())
            if (!c.factor(Factor.USAGE).isUnknown() && PerturbationProtocol.f2(c, "D3", false).card().factor(Factor.USAGE).isUnknown())
                d3.add(c.id());
        assertEquals(Set.of("S12", "S13", "S15"), d3);
        // D4: privilege block U; usage [unused] U (S14); D6: C and S U
        Card s14 = PerturbationProtocol.f2(CARDS.get("S14"), "D4", false).card();
        assertEquals(Ctrl.U, s14.impact().ctrl());
        assertTrue(s14.impact().part(Part.W).isUnknown() && s14.impact().part(Part.R).isUnknown());
        assertTrue(s14.factor(Factor.USAGE).isUnknown());
        assertTrue(s14.impact().part(Part.C).isKnown());
        Card s28 = PerturbationProtocol.f2(CARDS.get("S28"), "D6", false).card();
        assertTrue(s28.impact().part(Part.C).isUnknown() && s28.impact().part(Part.S).isUnknown());
        assertEquals("impact.C impact.S", PerturbationProtocol.f2(CARDS.get("S28"), "D6", false).cells());
        // S28 D6 missing: impact Ctrl no, W 0, R 7, C U, S U -> 1-7, was 7
        var a = new NhimgModel().assess(s28);
        assertEquals(1, a.low().impact());
        assertEquals(7, a.high().impact());
    }

    /** F3-N reverse hand case: S01 ownership U -> 1: low (1+1+1+2) = 5 Low, high (1+1+1+9) = 12 -> 3.0 Medium. */
    @Test void f3nReverseHandCase() {
        List<Row> nh = PerturbationProtocol.nhimg("nhimg-based", CARDS, c -> new NhimgModel().assess(c).outcome()).rows();
        Row r = nh.stream().filter(x -> x.family().equals("F3-N-a") && x.scenarioId().equals("S01") && x.cell().equals("ownership"))
                .findFirst().orElseThrow();
        // impact 1 (Low): low Note(0); high Low(1) -> still a gap, INVESTIGATE
        assertEquals(0, r.perturbed().low());
        assertEquals(1, r.perturbed().high());
        assertEquals(V3Decision.INVESTIGATE, r.perturbed().decision());
        assertFalse(r.decisionChanged());
    }

    /** Monotone models: an upward shift never lowers a level; a downward shift never raises one. */
    @Test void shiftsAreMonotoneInAllThreeModels() {
        WeightedAverageModel b2 = new WeightedAverageModel();
        List<Row> rows = new ArrayList<>();
        for (V3Arm arm : V3Arm.values()) {
            rows.addAll(PerturbationProtocol.signalModel("v3", arm.key(), vectors(arm), V3F).rows());
            rows.addAll(PerturbationProtocol.signalModel("b2", arm.key(), vectors(arm), v -> b2.assess(v).outcome()).rows());
        }
        rows.addAll(PerturbationProtocol.nhimg("nh", CARDS, c -> new NhimgModel().assess(c).outcome()).rows());
        int checked = 0;
        for (Row r : rows) {
            if (r.direction().isEmpty()) continue;
            boolean up = r.direction().startsWith("+");
            if (up) assertTrue(r.perturbed().low() >= r.base().low() && r.perturbed().high() >= r.base().high(), r.toString());
            else assertTrue(r.perturbed().low() <= r.base().low() && r.perturbed().high() <= r.base().high(), r.toString());
            checked++;
        }
        assertTrue(checked > 500);
        // Missing (F1, F2, F1-N, F2-N) only widens in B2 and NHIMG: low never rises, high never falls.
        // In v3 the high bound can FALL, only through R11: R11 fires when the low-vector likelihood is >= Moderate,
        // and missing evidence lowers the low vector, so R11 can switch off (SPEC_v3 section 4 step 3 wording).
        Map<String, V3Scenario> byId = SCENARIOS.stream().collect(Collectors.toMap(V3Scenario::scenarioId, s -> s));
        // In NHIMG the LOW bound can RISE: U has low value 3 (N8), so a coded factor below 3 (e.g. usage 2p,
        // exposure 1) that becomes U raises the low vector. Structural; it disappears under N-S2 (U low 0).
        int v3HighFell = 0, nhLowRose = 0;
        for (Row r : rows) {
            if (!Set.of("F1", "F2", "F2-fleet", "F3a", "F3b", "F3-dim", "F1-N", "F2-N", "F2-N-all", "F2-fleet-N").contains(r.family())) continue;
            if (r.perturbed().low() > r.base().low()) {
                assertEquals("nh", r.model(), r.toString());
                nhLowRose++;
            }
            if (r.perturbed().high() < r.base().high()) {
                assertEquals("v3", r.model(), r.toString());
                V3Arm arm = r.arm().equals("arm1") ? V3Arm.ARM1 : V3Arm.ARM2;
                assertTrue(V3.assess(byId.get(r.scenarioId()).vector(arm)).r11Applied(), "only via R11: " + r);
                v3HighFell++;
            }
        }
        assertTrue(v3HighFell > 0, "the R11 exception exists on S01-S30");
        assertTrue(nhLowRose > 0, "the unknown-floor effect exists on the first-pass codes");
        NhimgModel noFloor = new NhimgModel(NhimgConfig.nS2());
        for (Row r : PerturbationProtocol.nhimg("nh-S2", CARDS, c -> noFloor.assess(c).outcome()).rows()) {
            if (!Set.of("F1-N", "F2-N", "F2-N-all", "F2-fleet-N").contains(r.family())) continue;
            assertTrue(r.perturbed().low() <= r.base().low() && r.perturbed().high() >= r.base().high(), "N-S2 widen-only: " + r);
        }
        // Reverse (U -> Low point): the high bound never rises. The low bound can FALL in the primary NHIMG
        // model, because U's low value (3) is above the Low points (1, or 2 for usage). Under N-S2 (U low 0)
        // the reverse operation only narrows.
        int reverseLowFell = 0;
        for (Row r : rows) {
            if (!r.family().startsWith("F3-N") && !r.family().equals("F3-dim-N")) continue;
            assertTrue(r.perturbed().high() <= r.base().high(), r.toString());
            if (r.perturbed().low() < r.base().low()) reverseLowFell++;
        }
        assertTrue(reverseLowFell > 0);
        for (Row r : PerturbationProtocol.nhimg("nh-S2", CARDS, c -> noFloor.assess(c).outcome()).rows()) {
            if (!r.family().startsWith("F3-N") && !r.family().equals("F3-dim-N")) continue;
            assertTrue(r.perturbed().low() >= r.base().low() && r.perturbed().high() <= r.base().high(), "N-S2 narrow-only: " + r);
        }
    }

    @Test void kendallTauBHandCases() {
        Map<String, ModelOutcome> a = new TreeMap<>(), b = new TreeMap<>(), c = new TreeMap<>();
        int[] keys = {3, 2, 1};
        String[] ids = {"A", "B", "C"};
        for (int i = 0; i < 3; i++) {
            a.put(ids[i], new ModelOutcome(0, 0, V3Decision.LOW, false, new double[]{keys[i]}));
            b.put(ids[i], new ModelOutcome(0, 0, V3Decision.LOW, false, new double[]{-keys[i]}));
            c.put(ids[i], new ModelOutcome(0, 0, V3Decision.LOW, false, new double[]{i == 2 ? 1 : 2}));   // A, B tied
        }
        assertEquals(1.0, PriorityQueueStats.tauB(a, a), 1e-12);
        assertEquals(-1.0, PriorityQueueStats.tauB(a, b), 1e-12);
        // a vs c: pairs AB (a +, c tie), AC (+,+), BC (+,+): nc = 2, nd = 0, n0 = 3, tiesA 0, tiesC 1 -> 2/sqrt(3*2)
        assertEquals(2 / Math.sqrt(6), PriorityQueueStats.tauB(a, c), 1e-12);
        Map<String, Integer> pos = PriorityQueueStats.positions(c);
        assertEquals(1, pos.get("A"));                                  // tie broken by id
        assertEquals(2, pos.get("B"));
        assertEquals(3, pos.get("C"));
    }

    @Test void fleetStatisticsAreWellFormed() {
        List<PerturbationProtocol.FleetStat> fleet = PerturbationProtocol.signalModel("v3", "arm2", vectors(V3Arm.ARM2), V3F).fleet();
        assertEquals(6, fleet.size());
        for (var f : fleet) {
            assertEquals(30, f.scenarios());
            assertTrue(f.top10Overlap() >= 0 && f.top10Overlap() <= 10);
            assertTrue(f.tauB() >= -1 && f.tauB() <= 1, f.toString());
        }
        List<PerturbationProtocol.FleetStat> nh = PerturbationProtocol.nhimg("nh", CARDS, c -> new NhimgModel().assess(c).outcome()).fleet();
        assertEquals(7, nh.size());
    }

    @Test void flagsHeldFixedAndPremiseNoted() {
        List<Row> nh = PerturbationProtocol.nhimg("nhimg-based", CARDS, c -> new NhimgModel().assess(c).outcome()).rows();
        // S05 exposure to U: LEAK ext still fires (flags fixed), so low stays Critical
        Row r = nh.stream().filter(x -> x.family().equals("F1-N") && x.scenarioId().equals("S05") && x.cell().equals("exposure"))
                .findFirst().orElseThrow();
        assertEquals(4, r.perturbed().low());
        assertEquals("LEAK-ext-premise-perturbed", r.note());
        Set<String> noted = nh.stream().filter(x -> !x.note().isEmpty()).map(Row::scenarioId).collect(Collectors.toCollection(TreeSet::new));
        assertEquals(Set.of("S03", "S05", "S08", "S21", "S22"), noted);
    }
}
