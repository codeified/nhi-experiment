package com.nhi.experiment.data;

import com.nhi.experiment.models.guidebased.NhimgModel;

import com.nhi.experiment.models.guidebased.NhimgCodes.*;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifies the JSON input file against its source, docs/research/nhimg-card-scores.md section 3, by
 * re-parsing the markdown tables independently of the JSON: every part code, factor code, deciding
 * part and flag; the coder's stated Impact column (recomputed here from the part codes by the model);
 * and the section 4 summary counts.
 */
class NhimgCardCodesTranscriptionTest {

    private static final Path MD = Path.of("docs", "research", "nhimg-card-scores.md");
    private static final Map<String, Card> CARDS = new NhimgCardLoader().loadDefault().cards();

    private static List<String[]> tableRows(String text, String heading) {
        int start = text.indexOf(heading);
        assertTrue(start >= 0, heading);
        List<String[]> rows = new ArrayList<>();
        for (String line : text.substring(start).split("\n")) {
            if (line.startsWith("### ") && !line.startsWith(heading)) break;
            if (line.startsWith("| S") && line.length() > 5 && Character.isDigit(line.charAt(3))) {
                String[] cells = line.split("\\|");
                String[] trimmed = new String[cells.length - 1];
                for (int i = 1; i < cells.length; i++) trimmed[i - 1] = cells[i].trim();
                rows.add(trimmed);
            }
        }
        return rows;
    }

    private static String md() throws Exception { return Files.readString(MD, StandardCharsets.UTF_8); }

    @Test void impactPartsAndImpactColumnMatchMarkdown() throws Exception {
        List<String[]> rows = tableRows(md(), "### 3.1 Impact");
        assertEquals(30, rows.size());
        Pattern ctrl = Pattern.compile("\\bCtrl (yes|no|U)\\b"), w = Pattern.compile("\\bW (\\d|U)\\b"), r = Pattern.compile("\\bR (\\d|U)\\b");
        Pattern lead = Pattern.compile("^(\\d|U)\\b"), imp = Pattern.compile("^(\\d)(?:-(\\d))?$");
        NhimgModel model = new NhimgModel();
        for (String[] row : rows) {
            String id = row[0];
            Card c = CARDS.get(id);
            assertNotNull(c, id);
            Matcher mc = ctrl.matcher(row[1]);
            assertTrue(mc.find(), id + " ctrl");
            assertEquals(NhimgCardLoader.ctrl(mc.group(1)), c.impact().ctrl(), id + " ctrl");
            Matcher mw = w.matcher(row[1]), mr = r.matcher(row[1]);
            assertEquals(mw.find() ? mw.group(1) : "NC", c.impact().part(Part.W).display(), id + " W");
            assertEquals(mr.find() ? mr.group(1) : "NC", c.impact().part(Part.R).display(), id + " R");
            Matcher cc = lead.matcher(row[2]), sc = lead.matcher(row[3]);
            assertTrue(cc.find() && sc.find(), id + " C/S");
            assertEquals(cc.group(1), c.impact().part(Part.C).display(), id + " C");
            assertEquals(sc.group(1), c.impact().part(Part.S).display(), id + " S");
            Matcher mi = imp.matcher(row[4]);
            assertTrue(mi.find(), id + " impact '" + row[4] + "'");
            int lo = Integer.parseInt(mi.group(1)), hi = mi.group(2) == null ? lo : Integer.parseInt(mi.group(2));
            NhimgModel.Assessment a = model.assess(c);
            assertEquals(lo, a.low().impact(), id + " impact low (coder's column vs model)");
            assertEquals(hi, a.high().impact(), id + " impact high (coder's column vs model)");
        }
    }

    @Test void likelihoodFactorsMatchMarkdown() throws Exception {
        List<String[]> rows = tableRows(md(), "### 3.2 Likelihood factors");
        assertEquals(30, rows.size());
        Pattern code = Pattern.compile("^(\\d+p?|U)\\b"), parts = Pattern.compile("^\\S+ \\[([a-z, ]+)\\]");
        Factor[] order = {Factor.EXPOSURE, Factor.AGE, Factor.OWNERSHIP, Factor.USAGE};
        for (String[] row : rows) {
            Card c = CARDS.get(row[0]);
            for (int i = 0; i < 4; i++) {
                String cell = row[i + 1];
                Matcher m = code.matcher(cell);
                assertTrue(m.find(), row[0] + " " + order[i] + " '" + cell + "'");
                FactorCode fc = c.factor(order[i]);
                assertEquals(m.group(1), fc.display(), row[0] + " " + order[i]);
                Matcher p = parts.matcher(cell);
                List<String> expected = new ArrayList<>();
                if (p.find()) for (String s : p.group(1).split(",")) expected.add(s.trim());
                assertEquals(expected, fc.parts(), row[0] + " " + order[i] + " deciding parts");
            }
        }
    }

    @Test void overrideFlagsMatchMarkdown() throws Exception {
        String text = md();
        String section = text.substring(text.indexOf("### 3.3 Override trigger flags"), text.indexOf("### 3.4"));
        Map<String, Set<String>> listed = new HashMap<>();
        for (String line : section.split("\n")) {
            Matcher m = Pattern.compile("^\\| (LEAK = \\w+|COMP = yes|DORM-ADM = yes|HUMAN = yes)[^|]*\\| (.*)\\|$").matcher(line);
            if (!m.find()) continue;
            Set<String> ids = new TreeSet<>();
            Matcher idm = Pattern.compile("S\\d\\d").matcher(m.group(2).split("\\.")[0]);
            while (idm.find()) ids.add(idm.group());
            listed.put(m.group(1), ids);
        }
        assertEquals(Set.of("S05", "S21"), listed.get("LEAK = ext"));
        assertEquals(Set.of("S03", "S22"), listed.get("LEAK = int"));
        assertEquals(Set.of("S02", "S15", "S23", "S24"), listed.get("LEAK = ne"));
        assertEquals(Set.of("S08"), listed.get("DORM-ADM = yes"));
        for (Card c : CARDS.values()) {
            String leak = "LEAK = " + c.leak().name().toLowerCase(Locale.ROOT);
            if (!leak.equals("LEAK = no")) assertTrue(listed.get(leak).contains(c.id()), c.id());
            assertEquals(listed.get("DORM-ADM = yes").contains(c.id()), c.dormAdm(), c.id());
            assertFalse(c.comp(), c.id() + " COMP: none in 3.3");
            assertFalse(c.human(), c.id() + " HUMAN: ns on all 30 cards");
        }
    }

    /** nhimg-card-scores.md section 4 summary table. */
    @Test void summaryCountsMatchSection4() {
        NhimgModel model = new NhimgModel();
        int single = 0, fullyOpen = 0, bounded = 0;
        for (Card c : CARDS.values()) {
            var a = model.assess(c);
            if (a.low().impact() == a.high().impact()) single++;
            else if (a.low().impact() == 1 && a.high().impact() == 9) fullyOpen++;
            else bounded++;
        }
        assertEquals(13, single);
        assertEquals(9, bounded);
        assertEquals(8, fullyOpen);
        assertCounts(Factor.EXPOSURE, 14, 2, 14);
        assertCounts(Factor.AGE, 6, 2, 22);
        assertCounts(Factor.OWNERSHIP, 3, 0, 27);
        assertCounts(Factor.USAGE, 13, 15, 2);
    }

    private static void assertCounts(Factor f, int known, int partial, int unknown) {
        int k = 0, p = 0, u = 0;
        for (Card c : CARDS.values()) {
            switch (c.factor(f).kind()) {
                case KNOWN -> k++;
                case PARTIAL -> p++;
                case UNKNOWN -> u++;
                default -> fail();
            }
        }
        assertEquals(List.of(known, partial, unknown), List.of(k, p, u), f.key());
    }
}
