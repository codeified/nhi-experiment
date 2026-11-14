package com.nhi.experiment.models.guidebased;

import com.nhi.experiment.data.NhimgCardLoader;
import com.nhi.experiment.data.V3DatasetLoader;
import com.nhi.experiment.experiments.runners.ThreeModelRunner;
import com.nhi.experiment.models.common.ModelOutcome;
import com.nhi.experiment.models.common.V3Decision;
import com.nhi.experiment.models.v3.V3ModelConfig.UnknownLikelihoodFloor;
import com.nhi.experiment.models.guidebased.NhimgCodes.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unknown-rule swap, NHIMG-based side (P-044 section 3, approved by the researcher 2026-11-13):
 * {@code unknownFactorLow} default 3, swap value 0 (label unknownRule=v3), the same code path as N-S2.
 * Tests N1-N8 of {@code docs/research/unknown-rule-swap-spec.md} section 3.4, plus runner-level checks that
 * the swap is off by default and that each swap run leaves the other models unchanged. Verification only.
 */
class NhimgUnknownRuleSwapTest {

    private static final NhimgModel DEFAULT = new NhimgModel();
    private static final NhimgModel SWAP = new NhimgModel(NhimgConfig.unknownRuleV3());

    @TempDir Path tmp;

    private static EnumMap<Factor, FactorCode> f(FactorCode e, FactorCode g, FactorCode o, FactorCode u) {
        EnumMap<Factor, FactorCode> m = new EnumMap<>(Factor.class);
        m.put(Factor.EXPOSURE, e); m.put(Factor.AGE, g); m.put(Factor.OWNERSHIP, o); m.put(Factor.USAGE, u);
        return m;
    }

    private static FactorCode k(int s) { return FactorCode.known(s, "use"); }

    private static FactorCode unk() { return FactorCode.unknown(); }

    @Test void configurationDefaultSwapAndLabel() {
        assertEquals(3, NhimgConfig.primary().unknownFactorLow());
        assertEquals(0, NhimgConfig.unknownRuleV3().unknownFactorLow());
        assertEquals("primary", NhimgConfig.primary().describe());
        assertEquals("primary unknownRule=v3", NhimgConfig.unknownRuleV3().describe());
        assertEquals(NhimgConfig.primary(), NhimgConfig.primary().withUnknownFactorLow(3));
        // reuse, not duplication: N-S2 is the same setting on the same field
        NhimgConfig s2 = NhimgConfig.nS2();
        assertEquals(new NhimgConfig(s2.name(), 0, s2.likelihoodFloor(), s2.overrides(), s2.broadLeak(), s2.guideOnlyImpact()),
                s2);
        assertEquals(NhimgConfig.unknownRuleV3(), new NhimgConfig("primary", s2.unknownFactorLow(), s2.likelihoodFloor(),
                s2.overrides(), s2.broadLeak(), s2.guideOnlyImpact()));
        assertThrows(IllegalArgumentException.class, () -> NhimgConfig.primary().withUnknownFactorLow(-1));
    }

    @Test void n1UnknownOwnershipT6() {
        var d = DEFAULT.assess("N1", 1, 1, f(k(1), k(1), unk(), k(2)), Leak.NO, false, false, false);
        assertEquals(1.75, d.low().likelihoodMean());
        assertEquals(0, d.low().level());                       // Note
        assertEquals(3.25, d.high().likelihoodMean());
        assertEquals(1, d.high().level());                      // Low
        assertTrue(d.evidenceGap());
        assertEquals(V3Decision.INVESTIGATE, d.decision());
        var s = SWAP.assess("N1", 1, 1, f(k(1), k(1), unk(), k(2)), Leak.NO, false, false, false);
        assertEquals(1.0, s.low().likelihoodMean());
        assertEquals(0, s.low().level());                       // Note
        assertEquals(d.high(), s.high());                       // high unchanged
        assertTrue(s.evidenceGap());
        assertEquals(V3Decision.INVESTIGATE, s.decision());
    }

    @Test void n2SwapOpensAGap() {
        var d = DEFAULT.assess("N2", 9, 9, f(k(3), k(4), unk(), k(4)), Leak.NO, false, false, false);
        assertEquals(3.5, d.low().likelihoodMean());
        assertEquals(1, d.low().likelihoodBand());              // Medium
        assertEquals(3, d.low().level());                       // High
        assertEquals(5.0, d.high().likelihoodMean());
        assertEquals(1, d.high().likelihoodBand());             // Medium
        assertEquals(3, d.high().level());                      // High
        assertFalse(d.evidenceGap());
        assertEquals(V3Decision.HIGH, d.decision());
        var s = SWAP.assess("N2", 9, 9, f(k(3), k(4), unk(), k(4)), Leak.NO, false, false, false);
        assertEquals(2.75, s.low().likelihoodMean());
        assertEquals(0, s.low().likelihoodBand());              // Low
        assertEquals(2, s.low().level());                       // Medium
        assertEquals(3, s.high().level());                      // High
        assertTrue(s.evidenceGap());
        assertEquals(V3Decision.INVESTIGATE, s.decision());
    }

    @Test void n3PartialCodesUnchanged() {
        var fs = f(k(1), k(1), k(1), FactorCode.partial(2, "use"));
        var d = DEFAULT.assess("N3", 1, 1, fs, Leak.NO, false, false, false);
        var s = SWAP.assess("N3", 1, 1, fs, Leak.NO, false, false, false);
        assertEquals(d, s);
        assertEquals(0, s.low().level());                       // as T9
        assertEquals(3.0, s.high().likelihoodMean());
        assertEquals(1, s.high().level());
        assertEquals(V3Decision.INVESTIGATE, s.decision());
    }

    @Test void n4LeakOverridePins() {
        var d = DEFAULT.assess("N4", 1, 1, f(unk(), k(1), k(1), k(2)), Leak.EXT, false, false, false);
        var s = SWAP.assess("N4", 1, 1, f(unk(), k(1), k(1), k(2)), Leak.EXT, false, false, false);
        for (var a : List.of(d, s)) {
            assertEquals(4, a.low().level());
            assertEquals(4, a.high().level());
            assertEquals(V3Decision.CRITICAL, a.decision());
            assertFalse(a.evidenceGap());
        }
        assertEquals(3 + 1 + 1 + 2, d.low().likelihoodSum());   // U low 3
        assertEquals(0 + 1 + 1 + 2, s.low().likelihoodSum());   // U low 0; the override still pins Critical
    }

    @Test void n5HumanUseAppliedAfterTheUnknownValue() {
        var d = DEFAULT.assess("N5", 1, 1, f(k(1), k(1), k(1), unk()), Leak.NO, false, false, true);
        var s = SWAP.assess("N5", 1, 1, f(k(1), k(1), k(1), unk()), Leak.NO, false, false, true);
        assertEquals(1 + 1 + 1 + 7, d.low().likelihoodSum());   // MAX(3, 7) = 7
        assertEquals(1 + 1 + 1 + 7, s.low().likelihoodSum());   // MAX(0, 7) = 7
        assertEquals(1 + 1 + 1 + 9, s.high().likelihoodSum());
    }

    @Test void n6NoUnknownIsIdentical() {
        Random rnd = new Random(6L);
        int checked = 0;
        for (int i = 0; i < 6000; i++) {
            Card c = NhimgModelTest.randomCard(rnd);
            if (c.factors().values().stream().anyMatch(FactorCode::isUnknown)) continue;
            assertEquals(DEFAULT.assess(c), SWAP.assess(c), c.toString());
            checked++;
        }
        assertTrue(checked > 500, "checked " + checked);
    }

    /** N7: T10 random completions still lie within [low, high] under the swap (U completes in [0, 9]). */
    @Test void n7RandomCompletionsWithinBounds() {
        Random rnd = new Random(7L);
        for (int iter = 0; iter < 4000; iter++) {
            Card card = NhimgModelTest.randomCard(rnd);
            NhimgModel.Assessment a = SWAP.assess(card);
            Card done = NhimgModelTest.complete(card, rnd, 0);
            int level = SWAP.assess(done).low().level();
            assertEquals(level, SWAP.assess(done).high().level());
            assertTrue(a.low().level() <= level && level <= a.high().level(), card + " -> " + done);
        }
    }

    /** N8: the swap equals variant N-S2 exactly, on random cards and on all 30 first-pass cards. */
    @Test void n8EqualsVariantNS2() {
        NhimgModel s2 = new NhimgModel(NhimgConfig.nS2());
        Random rnd = new Random(8L);
        for (int i = 0; i < 5000; i++) {
            Card c = NhimgModelTest.randomCard(rnd);
            assertEquals(s2.assess(c), SWAP.assess(c), c.toString());
        }
        Map<String, Card> cards = new NhimgCardLoader().loadDefault().cards();
        assertEquals(30, cards.size());
        for (Card c : cards.values()) assertEquals(s2.assess(c), SWAP.assess(c), c.id());
    }

    /** Spec 3.3 item 1: the low level only falls or stays; the high side is unchanged. */
    @Test void swapLowNeverRisesHighUnchanged() {
        Random rnd = new Random(33L);
        for (int i = 0; i < 5000; i++) {
            Card c = NhimgModelTest.randomCard(rnd);
            var d = DEFAULT.assess(c);
            var s = SWAP.assess(c);
            assertEquals(d.high(), s.high());
            assertTrue(s.low().likelihoodSum() <= d.low().likelihoodSum());
            assertTrue(s.low().level() <= d.low().level());
            assertEquals(d.unknownFactorCount(), s.unknownFactorCount());
        }
    }

    // ---- runner level

    @Test void runnerWithSwapExplicitlyOffIsByteIdenticalToDefault() throws IOException {
        Path a = tmp.resolve("default"), b = tmp.resolve("explicit-off");
        new ThreeModelRunner().run(a, V3DatasetLoader.DEFAULT_PATH, NhimgCardLoader.DEFAULT_PATH);
        new ThreeModelRunner().run(b, V3DatasetLoader.DEFAULT_PATH, NhimgCardLoader.DEFAULT_PATH, UnknownLikelihoodFloor.NONE, 3);
        assertSameFiles(a, b, listFiles(a));
    }

    @Test void swapRunsLeaveTheOtherModelsUnchanged() throws IOException {
        Path base = tmp.resolve("default"), run1 = tmp.resolve("run1"), run2 = tmp.resolve("run2");
        new ThreeModelRunner().run(base, V3DatasetLoader.DEFAULT_PATH, NhimgCardLoader.DEFAULT_PATH);
        new ThreeModelRunner().run(run1, V3DatasetLoader.DEFAULT_PATH, NhimgCardLoader.DEFAULT_PATH, UnknownLikelihoodFloor.MEDIUM, 3);
        new ThreeModelRunner().run(run2, V3DatasetLoader.DEFAULT_PATH, NhimgCardLoader.DEFAULT_PATH, UnknownLikelihoodFloor.NONE, 0);
        List<String> unchanged = List.of("weighted_average_baseline.csv", "b1_privilege_only.csv", "b3_worst_case.csv");
        assertSameFiles(base, run1, unchanged);
        assertSameFiles(base, run2, unchanged);
        assertSameFiles(base, run2, List.of("v3_baseline.csv"));           // v3 unchanged in run 2

        // run 1: the NHIMG rows are the primary rows of the default run
        assertEquals(rowsFor(base.resolve("nhimg_baseline.csv"), "primary"), rowsFor(run1.resolve("nhimg_baseline.csv"), "primary"));
        // run 2: the NHIMG rows equal the N-S2 rows of the default run, field by field (label aside)
        assertEquals(rowsFor(base.resolve("nhimg_baseline.csv"), "N-S2"),
                rowsFor(run2.resolve("nhimg_baseline.csv"), "primary unknownRule=v3"));
        // perturbation rows for the unchanged models are identical
        assertEquals(perturbationRows(base, "weighted-average"), perturbationRows(run1, "weighted-average"));
        assertEquals(perturbationRows(base, "weighted-average"), perturbationRows(run2, "weighted-average"));
        assertEquals(perturbationRows(base, "v3"), perturbationRows(run2, "v3"));
        assertEquals(perturbationRows(base, "nhimg-based"), perturbationRows(run1, "nhimg-based"));
        // run 1 records the label and the new column
        String header = Files.readAllLines(run1.resolve("v3_baseline.csv")).getFirst();
        assertTrue(header.endsWith("driver,unknownFloorApplied,configuration"), header);
        assertTrue(Files.readString(run1.resolve("decision_distribution.csv")).contains("unknownRule=nhimg"));
    }

    // ---- wiring of the existing variant N-S3 into the run driver (v3-swap vs N-S3 pairing; no model change)

    @Test void parseDefaultsAndExplicitPrimaryGiveThePrimaryModel() {
        ThreeModelRunner.Options d = ThreeModelRunner.parse(new String[]{});
        assertEquals(NhimgConfig.primary(), d.nhimgRunConfig());
        assertEquals(UnknownLikelihoodFloor.NONE, d.v3UnknownFloor());
        assertEquals(NhimgConfig.primary(), ThreeModelRunner.parse(new String[]{"--nhimg-variant=primary"}).nhimgRunConfig());
        assertEquals(NhimgConfig.unknownRuleV3(),
                ThreeModelRunner.parse(new String[]{"--nhimg-unknown-factor-low=0"}).nhimgRunConfig());
        assertEquals(NhimgConfig.unknownRuleV3(),
                ThreeModelRunner.parse(new String[]{"--nhimg-variant=primary", "--nhimg-unknown-factor-low=0"}).nhimgRunConfig());
    }

    @Test void parseNS3SelectsTheExistingVariantUnchanged() {
        ThreeModelRunner.Options o = ThreeModelRunner.parse(new String[]{"out", "--v3-unknown-floor=medium", "--nhimg-variant=N-S3"});
        assertEquals(NhimgConfig.nS3(), o.nhimgRunConfig());
        assertEquals(new NhimgConfig("N-S3", 0, true, true, false, false), o.nhimgRunConfig());   // definition untouched
        assertEquals(UnknownLikelihoodFloor.MEDIUM, o.v3UnknownFloor());
        assertEquals(Path.of("out"), o.out());
    }

    @Test void parseRejectsUnknownVariantsAndConflictingOptions() {
        assertThrows(IllegalArgumentException.class, () -> ThreeModelRunner.parse(new String[]{"--nhimg-variant=N-S2"}));
        assertThrows(IllegalArgumentException.class, () -> ThreeModelRunner.parse(new String[]{"--nhimg-variant=n-s3"}));
        assertThrows(IllegalArgumentException.class,
                () -> ThreeModelRunner.parse(new String[]{"--nhimg-variant=N-S3", "--nhimg-unknown-factor-low=0"}));
        assertThrows(IllegalArgumentException.class,
                () -> ThreeModelRunner.parse(new String[]{"--nhimg-unknown-factor-low=3", "--nhimg-variant=N-S3"}));
        assertThrows(IllegalArgumentException.class, () -> new ThreeModelRunner().run(tmp.resolve("x"), V3DatasetLoader.DEFAULT_PATH,
                NhimgCardLoader.DEFAULT_PATH, UnknownLikelihoodFloor.NONE, NhimgConfig.nS4()));
    }

    @Test void runnerPrimaryConfigOverloadIsByteIdenticalToTheIntOverload() throws IOException {
        Path a = tmp.resolve("int-default"), b = tmp.resolve("cfg-default"), c = tmp.resolve("int-swap"), d = tmp.resolve("cfg-swap");
        new ThreeModelRunner().run(a, V3DatasetLoader.DEFAULT_PATH, NhimgCardLoader.DEFAULT_PATH, UnknownLikelihoodFloor.NONE, 3);
        new ThreeModelRunner().run(b, V3DatasetLoader.DEFAULT_PATH, NhimgCardLoader.DEFAULT_PATH, UnknownLikelihoodFloor.NONE, NhimgConfig.primary());
        new ThreeModelRunner().run(c, V3DatasetLoader.DEFAULT_PATH, NhimgCardLoader.DEFAULT_PATH, UnknownLikelihoodFloor.MEDIUM, 0);
        new ThreeModelRunner().run(d, V3DatasetLoader.DEFAULT_PATH, NhimgCardLoader.DEFAULT_PATH, UnknownLikelihoodFloor.MEDIUM,
                NhimgConfig.unknownRuleV3());
        assertSameFiles(a, b, listFiles(a));
        assertSameFiles(c, d, listFiles(c));
    }

    @Test void pairingRunUsesNS3ForNhimgAndLeavesEverythingElseAsInRun1() throws IOException {
        Path base = tmp.resolve("default"), run1 = tmp.resolve("run1"), run3 = tmp.resolve("run3");
        new ThreeModelRunner().run(base, V3DatasetLoader.DEFAULT_PATH, NhimgCardLoader.DEFAULT_PATH);
        new ThreeModelRunner().run(run1, V3DatasetLoader.DEFAULT_PATH, NhimgCardLoader.DEFAULT_PATH, UnknownLikelihoodFloor.MEDIUM, 3);
        new ThreeModelRunner().run(run3, V3DatasetLoader.DEFAULT_PATH, NhimgCardLoader.DEFAULT_PATH, UnknownLikelihoodFloor.MEDIUM,
                NhimgConfig.nS3());
        // v3 (swap on) and the unchanged models are exactly as in run 1
        assertSameFiles(run1, run3, List.of("v3_baseline.csv", "weighted_average_baseline.csv", "b1_privilege_only.csv", "b3_worst_case.csv"));
        assertEquals(perturbationRows(run1, "v3"), perturbationRows(run3, "v3"));
        assertEquals(perturbationRows(run1, "weighted-average"), perturbationRows(run3, "weighted-average"));
        // NHIMG baseline rows equal the N-S3 rows of the default run, field by field, with the same label
        List<String> nh = Files.readAllLines(run3.resolve("nhimg_baseline.csv"));
        assertEquals(31, nh.size());
        assertEquals(rowsFor(base.resolve("nhimg_baseline.csv"), "N-S3"), rowsFor(run3.resolve("nhimg_baseline.csv"), "N-S3"));
        // NHIMG perturbation rows are computed with N-S3: each row's baseline equals the N-S3 assessment of its card
        NhimgModel ns3 = new NhimgModel(NhimgConfig.nS3());
        Map<String, Card> cards = new NhimgCardLoader().load(NhimgCardLoader.DEFAULT_PATH).cards();
        List<String> nhRows = perturbationRows(run3, "nhimg-based");
        assertEquals(perturbationRows(base, "nhimg-based").size(), nhRows.size());   // same protocol, same tests
        for (String line : nhRows) {
            String[] f = line.split(",", -1);
            ModelOutcome o = ns3.assess(cards.get(f[4])).outcome();
            assertEquals(String.valueOf(o.low()), f[7], line);
            assertEquals(String.valueOf(o.high()), f[8], line);
            assertEquals(o.decision().name(), f[9], line);
            assertEquals(String.valueOf(o.evidenceGap()), f[10], line);
        }
        // and they differ from the primary rows (the variant is really used)
        assertNotEquals(perturbationRows(base, "nhimg-based"), nhRows);
        String log = Files.readString(run3.resolve("run_summary.txt"));
        assertTrue(log.contains("NHIMG-based configuration: N-S3;"), log);
        assertTrue(log.contains("APPENDIX-ONLY"), log);
        assertTrue(Files.readString(run3.resolve("decision_distribution.csv")).contains("nhimg-based (sensitivity variant),N-S3,"));
    }

    private static List<String> rowsFor(Path csv, String configuration) throws IOException {
        List<String> out = new ArrayList<>();
        for (String line : Files.readAllLines(csv))
            if (line.startsWith(configuration + ",")) out.add(line.substring(configuration.length() + 1));
        assertFalse(out.isEmpty(), configuration);
        return out;
    }

    private static List<String> perturbationRows(Path dir, String model) throws IOException {
        List<String> out = new ArrayList<>();
        for (String line : Files.readAllLines(dir.resolve("perturbation_runs.csv"))) if (line.startsWith(model + ",")) out.add(line);
        assertFalse(out.isEmpty(), model);
        return out;
    }

    private static List<String> listFiles(Path dir) throws IOException {
        try (var s = Files.list(dir)) { return s.map(p -> p.getFileName().toString()).sorted().toList(); }
    }

    private static void assertSameFiles(Path a, Path b, List<String> names) throws IOException {
        assertFalse(names.isEmpty());
        for (String n : names) assertArrayEquals(Files.readAllBytes(a.resolve(n)), Files.readAllBytes(b.resolve(n)), n);
    }
}
