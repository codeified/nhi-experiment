package com.nhi.experiment.models.guidebased;

import com.nhi.experiment.data.NhimgCardLoader;
import com.nhi.experiment.models.common.V3Decision;
import com.nhi.experiment.models.guidebased.NhimgCodes.*;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verification of the NHIMG-based model against nhimg-model.md revision 2 section 9 (T1-T11), the
 * impact anchor check of nhimg-card-scores.md section 2.1, and hand-worked cards.
 */
class NhimgModelTest {

    private static final NhimgModel MODEL = new NhimgModel();

    private static EnumMap<Factor, FactorCode> f(FactorCode e, FactorCode g, FactorCode o, FactorCode u) {
        EnumMap<Factor, FactorCode> m = new EnumMap<>(Factor.class);
        m.put(Factor.EXPOSURE, e); m.put(Factor.AGE, g); m.put(Factor.OWNERSHIP, o); m.put(Factor.USAGE, u);
        return m;
    }

    private static FactorCode k(int s) { return FactorCode.known(s, "use"); }

    private static NhimgModel.Assessment run(int pLo, int pHi, EnumMap<Factor, FactorCode> fs) {
        return MODEL.assess("T", pLo, pHi, fs, Leak.NO, false, false, false);
    }

    @Test void t1GuideWorkedExampleCritical() {
        var a = run(9, 9, f(k(7), k(8), k(8), k(2)));
        assertEquals(25, a.low().likelihoodSum());                 // 6.25
        assertEquals(6.25, a.low().likelihoodMean());
        assertEquals(2, a.low().likelihoodBand());                 // High
        assertEquals(2, a.low().impactBand());
        assertEquals(4, a.low().level());                          // Critical
        assertEquals(V3Decision.CRITICAL, a.decision());
        assertFalse(a.evidenceGap());
    }

    @Test void t2GuideWorkedExampleBoundaryInclusive() {
        var a = run(9, 9, f(k(1), k(1), k(8), k(2)));
        assertEquals(3.0, a.low().likelihoodMean());
        assertEquals(1, a.low().likelihoodBand());                 // Medium (3 is inclusive)
        assertEquals(3, a.low().level());                          // High
        assertEquals(V3Decision.HIGH, a.decision());
    }

    @Test void t3NoteLow() {
        var a = run(1, 1, f(k(1), k(1), k(1), k(2)));
        assertEquals(1.25, a.low().likelihoodMean());
        assertEquals(0, a.low().level());
        assertEquals(V3Decision.LOW, a.decision());
        assertFalse(a.evidenceGap());
    }

    @Test void t4HighImpactLowLikelihoodInvestigate() {
        var a = run(9, 9, f(k(1), k(1), k(1), k(2)));
        assertEquals(2, a.low().level());                          // Medium
        assertEquals(V3Decision.INVESTIGATE, a.decision());
        assertFalse(a.evidenceGap());
    }

    @Test void t5LeakOverride() {
        var a = MODEL.assess("T5", 1, 1, f(k(9), k(1), k(1), k(2)), Leak.EXT, false, false, false);
        assertEquals(3.25, a.low().likelihoodMean());
        assertEquals(1, a.low().matrixLevel());                    // Low
        assertEquals(4, a.low().level());                          // Critical by override
        assertEquals(List.of("LEAK"), a.low().overridesRaised());
        assertEquals(V3Decision.CRITICAL, a.decision());
    }

    @Test void t6UnknownOwnershipGivesGap() {
        var a = run(1, 1, f(k(1), k(1), FactorCode.unknown(), k(2)));
        assertEquals(1.75, a.low().likelihoodMean());
        assertEquals(0, a.low().level());                          // Note
        assertEquals(3.25, a.high().likelihoodMean());
        assertEquals(1, a.high().level());                         // Low
        assertTrue(a.evidenceGap());
        assertEquals(V3Decision.INVESTIGATE, a.decision());
        assertEquals(1, a.unknownFactorCount());
    }

    @Test void t7DormantAdminOverride() {
        var a = MODEL.assess("T7", 7, 7, f(k(1), k(1), k(1), k(7)), Leak.NO, false, true, false);
        assertEquals(2.5, a.low().likelihoodMean());
        assertEquals(2, a.low().matrixLevel());                    // Medium
        assertEquals(3, a.low().level());                          // High by override
        assertEquals(V3Decision.HIGH, a.decision());
    }

    @Test void t8ImpactRangeGivesGap() {
        var a = run(1, 9, f(k(1), k(1), k(1), k(2)));
        assertEquals(0, a.low().level());
        assertEquals(2, a.high().level());
        assertTrue(a.evidenceGap());
        assertEquals(V3Decision.INVESTIGATE, a.decision());
    }

    @Test void t9PartialCode() {
        var a = run(1, 1, f(k(1), k(1), k(1), FactorCode.partial(2, "use")));
        assertEquals(0, a.low().level());
        assertEquals(3.0, a.high().likelihoodMean());
        assertEquals(1, a.high().level());
        assertTrue(a.evidenceGap());
        assertEquals(V3Decision.INVESTIGATE, a.decision());
        assertEquals(1, a.partialFactorCount());
    }

    @Test void t11HumanUseRaisesUsageBeforeAveraging() {
        var a = MODEL.assess("T11", 1, 1, f(k(1), k(1), k(1), k(2)), Leak.NO, false, false, true);
        assertEquals(1 + 1 + 1 + 7, a.low().likelihoodSum());
        var b = MODEL.assess("T11b", 1, 1, f(k(1), k(1), k(1), k(8)), Leak.NO, false, false, true);
        assertEquals(1 + 1 + 1 + 8, b.low().likelihoodSum());     // MAX, never lowers
    }

    /** T10: random completions of U, p and impact ranges lie within [low, high] (monotone bounds). */
    @Test void t10RandomCompletionsWithinBounds() {
        Random rnd = new Random(20261111L);
        for (NhimgConfig cfg : List.of(NhimgConfig.primary(), NhimgConfig.nS2(), NhimgConfig.nS4(), NhimgConfig.nS6())) {
            NhimgModel m = new NhimgModel(cfg);
            for (int iter = 0; iter < 4000; iter++) {
                Card card = randomCard(rnd);
                NhimgModel.Assessment a = m.assess(card);
                Card done = complete(card, rnd, cfg.unknownFactorLow());
                int level = m.assess(done).low().level();
                assertEquals(level, m.assess(done).high().level(), "completion has no range");
                assertTrue(a.low().level() <= level && level <= a.high().level(),
                        () -> cfg.name() + " " + card + " -> " + done + ": " + level + " not in " + a.low().level() + ".." + a.high().level());
            }
        }
    }

    static Card randomCard(Random rnd) {
        Ctrl ctrl = Ctrl.values()[rnd.nextInt(3)];
        PartCode[] parts = new PartCode[4];
        Part[] ps = Part.values();
        for (int i = 0; i < 4; i++) {
            int r = rnd.nextInt(3);
            parts[i] = r == 0 ? PartCode.unknown()
                    : PartCode.known(ps[i].unknownLow() + rnd.nextInt(ps[i].unknownHigh() - ps[i].unknownLow() + 1));
        }
        EnumMap<Factor, FactorCode> fs = new EnumMap<>(Factor.class);
        for (Factor fa : Factor.values()) {
            int r = rnd.nextInt(3);
            fs.put(fa, r == 0 ? FactorCode.unknown() : r == 1 ? FactorCode.partial(rnd.nextInt(10), "use") : FactorCode.known(rnd.nextInt(10), "use"));
        }
        return new Card("R", ImpactParts.of(ctrl, parts[0], parts[1], parts[2], parts[3]), fs,
                Leak.values()[rnd.nextInt(4)], rnd.nextBoolean(), rnd.nextBoolean(), rnd.nextBoolean());
    }

    /** Completion under the model's evidence rules: U factor in [unknownLow, 9], p in [s, 9], U parts in their range. */
    static Card complete(Card c, Random rnd, int unknownLow) {
        EnumMap<Factor, FactorCode> fs = new EnumMap<>(Factor.class);
        for (Factor fa : Factor.values()) {
            FactorCode code = c.factor(fa);
            int v = switch (code.kind()) {
                case KNOWN -> code.score();
                case PARTIAL -> code.score() + rnd.nextInt(10 - code.score());
                case UNKNOWN -> unknownLow + rnd.nextInt(10 - unknownLow);
                default -> throw new IllegalStateException();
            };
            fs.put(fa, FactorCode.known(v, "use"));
        }
        ImpactParts ip = c.impact();
        ImpactParts done = ip.ctrl() == Ctrl.U ? ip.withCtrl(rnd.nextBoolean() ? Ctrl.YES : Ctrl.NO) : ip;
        for (Part p : Part.values()) {
            if (ip.part(p).isUnknown())
                done = done.with(p, PartCode.known(p.unknownLow() + rnd.nextInt(p.unknownHigh() - p.unknownLow() + 1)));
        }
        return new Card(c.id(), done, fs, c.leak(), c.comp(), c.dormAdm(), c.human());
    }

    /** nhimg-card-scores.md section 2.1: the combination rule reproduces the guide's anchors. */
    @Test void impactRuleReproducesGuideAnchors() {
        assertEquals(9, impact(Ctrl.YES, "NC", "NC", "9", "U", false));     // tenant-wide identity config
        assertEquals(7, impact(Ctrl.NO, "7", "7", "7", "U", false));        // write/delete production stores
        assertEquals(7, impact(Ctrl.NO, "0", "7", "U", "7", false));        // broad read of regulated data
        assertEquals(5, impact(Ctrl.NO, "5", "3", "7", "U", false));        // write to one production app
        assertEquals(3, impact(Ctrl.NO, "0", "3", "U", "3", false));        // read internal non-sensitive
        assertEquals(1, impact(Ctrl.NO, "0", "1", "1", "1", false));        // read-only single, non-production
    }

    @Test void impactUnknownsGiveRangeWithLowestAndHighestParts() {
        // all U: low = MAX(0, MIN(0,1), MIN(1,1)) = 1; high = Ctrl yes, MIN(9, 9) = 9
        assertEquals(1, impact(Ctrl.U, "U", "U", "U", "U", false));
        assertEquals(9, impact(Ctrl.U, "U", "U", "U", "U", true));
        // S13: Ctrl no, W 0, R U, C 8, S 5 -> 1-5
        assertEquals(1, impact(Ctrl.NO, "0", "U", "8", "5", false));
        assertEquals(5, impact(Ctrl.NO, "0", "U", "8", "5", true));
        // S06: Ctrl no, W 7, R 7, C 6, S U -> 6-7
        assertEquals(6, impact(Ctrl.NO, "7", "7", "6", "U", false));
        assertEquals(7, impact(Ctrl.NO, "7", "7", "6", "U", true));
    }

    private static int impact(Ctrl ctrl, String w, String r, String c, String s, boolean high) {
        ImpactParts ip = ImpactParts.of(ctrl, NhimgCardLoader.part(w), NhimgCardLoader.part(r), NhimgCardLoader.part(c), NhimgCardLoader.part(s));
        return MODEL.impact(ip, high, false);
    }

    /** Hand-worked first-pass cards (arithmetic in comments). */
    @Test void handWorkedCards() {
        Map<String, Card> cards = new NhimgCardLoader().loadDefault().cards();
        // S05: impact 1-7; E 9, G U, O U, U 2p; LEAK ext.
        // low  L = (9+3+3+2)/4 = 4.25 Medium, I 1 Low -> Low; LEAK -> Critical
        // high L = (9+9+9+9)/4 = 9 High, I 7 High -> Critical
        var s05 = MODEL.assess(cards.get("S05"));
        assertEquals(17, s05.low().likelihoodSum());
        assertEquals(1, s05.low().matrixLevel());
        assertEquals(4, s05.low().level());
        assertEquals(4, s05.high().level());
        assertEquals(V3Decision.CRITICAL, s05.decision());
        // S24: impact 1; E 9, G 1, O U, U U.
        // low (9+1+3+3)=16 -> 4 Medium, I Low -> Low(1); high (9+1+9+9)=28 -> 7 High -> Medium(2). Gap -> INVESTIGATE
        var s24 = MODEL.assess(cards.get("S24"));
        assertEquals(1, s24.low().level());
        assertEquals(2, s24.high().level());
        assertEquals(V3Decision.INVESTIGATE, s24.decision());
        // S08: impact 1-7; E 7, G U, O 8, U 7; DORM-ADM.
        // low (7+3+8+7)=25 -> 6.25 High, I 1 Low -> Medium(2); DORM-ADM -> High(3)
        // high (7+9+8+7)=31 -> High, I 7 High -> Critical(4). Gap; decision = MAX(3, INVESTIGATE) = HIGH
        var s08 = MODEL.assess(cards.get("S08"));
        assertEquals(25, s08.low().likelihoodSum());
        assertEquals(2, s08.low().matrixLevel());
        assertEquals(3, s08.low().level());
        assertEquals(4, s08.high().level());
        assertTrue(s08.evidenceGap());
        assertEquals(V3Decision.HIGH, s08.decision());
        // S16: impact 9 (Ctrl yes, C 9); E U, G U, O U, U 4.
        // low (3+3+3+4)=13 -> 3.25 Medium, I High -> High(3); high (9+9+9+4)=31 -> High -> Critical. Gap -> HIGH
        var s16 = MODEL.assess(cards.get("S16"));
        assertEquals(9, s16.low().impact());
        assertEquals(3, s16.low().level());
        assertEquals(4, s16.high().level());
        assertEquals(V3Decision.HIGH, s16.decision());
        assertFalse(s16.ncSensitive());
    }

    @Test void variantsHandCases() {
        Map<String, Card> cards = new NhimgCardLoader().loadDefault().cards();
        // N-S2 on S16: low (0+0+0+4)=4 -> 1.0 Low, I High -> Medium(2)
        assertEquals(2, new NhimgModel(NhimgConfig.nS2()).assess(cards.get("S16")).low().level());
        // N-S3 on S16: U low 0 but any U -> band at least Medium -> High(3)
        assertEquals(3, new NhimgModel(NhimgConfig.nS3()).assess(cards.get("S16")).low().level());
        // N-S4 on S05: no LEAK override -> low stays Low(1)
        assertEquals(1, new NhimgModel(NhimgConfig.nS4()).assess(cards.get("S05")).low().level());
        // N-S6 on S03 (LEAK int): low raised to Critical
        assertEquals(4, new NhimgModel(NhimgConfig.nS6()).assess(cards.get("S03")).low().level());
        assertTrue(MODEL.assess(cards.get("S03")).low().level() < 4);
    }

    /** V-G maps C 6/8/9 to 7; all of them are in the High band, so no impact band (hence level) can change. */
    @Test void guideOnlyImpactChangesNoLevelOnFirstPassCards() {
        Map<String, Card> cards = new NhimgCardLoader().loadDefault().cards();
        NhimgModel vg = new NhimgModel(NhimgConfig.vG());
        for (Card c : cards.values()) {
            var a = MODEL.assess(c);
            var b = vg.assess(c);
            assertEquals(a.low().impactBand(), b.low().impactBand(), c.id());
            assertEquals(a.high().impactBand(), b.high().impactBand(), c.id());
            assertEquals(a.decision(), b.decision(), c.id());
        }
        assertEquals(7, vg.assess(cards.get("S16")).low().impact());   // Ctrl_ch = MIN(9, 7)
    }

    @Test void noFirstPassCardIsNcSensitive() {
        for (Card c : new NhimgCardLoader().loadDefault().cards().values())
            assertFalse(MODEL.assess(c).ncSensitive(), c.id());
    }
}
