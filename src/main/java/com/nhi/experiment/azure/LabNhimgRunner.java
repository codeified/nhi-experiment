package com.nhi.experiment.azure;

import com.nhi.experiment.data.NhimgCardLoader;
import com.nhi.experiment.models.guidebased.NhimgCodes.*;
import com.nhi.experiment.models.guidebased.NhimgConfig;
import com.nhi.experiment.models.guidebased.NhimgModel;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * NHIMG-based model (nhimg-model.md revision 2, P-030; {@link NhimgModel} with {@link NhimgConfig#primary()}, the configuration used for S01-S30 in
 * results/2026-11-14-v2-report5-protocol-all-models) run on the five Azure lab cards from the coder's first-pass provisional codes
 * (results/2026-11-27-azure-lab-nhimg/codes/lab_nhimg_codes.csv). No model behaviour is changed: this class only reads the codes into the existing
 * {@link Card} type and calls {@link NhimgModel#assess(Card)}. The "impact" rows of the CSV are the coder's derived values and are not read; the
 * model derives impact from the parts. NHIMG has no arms. Added after the export; there is no pre-export NHIMG prediction.
 */
public final class LabNhimgRunner {

    public static final String[] VIEWS = {"telemetry_plus_declared", "telemetry_only"};
    /** Declared-design view of the five pre-export intent cards; codes added after the export (2026-12-06, P-092 item 3). Input path only; no model change. */
    public static final String INTENT_VIEW = "intent";
    public static final String INTENT_LABEL = "coded after the export, AI first pass; not a pre-export prediction; codes pending researcher review (Q163)";
    private static final Pattern LEAD = Pattern.compile("^(\\d+p?|U)(?: \\[([^\\]]*)\\])?:?.*", Pattern.DOTALL);

    private LabNhimgRunner() { }

    /** One CSV row. */
    public record Row(String view, String card, String factor, String code, String justification) { }

    /** Minimal RFC 4180 reader (quoted fields, doubled quotes). */
    public static List<List<String>> parseCsv(String text) {
        List<List<String>> rows = new ArrayList<>();
        List<String> cur = new ArrayList<>();
        StringBuilder f = new StringBuilder();
        boolean q = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (q) {
                if (c == '"') { if (i + 1 < text.length() && text.charAt(i + 1) == '"') { f.append('"'); i++; } else q = false; }
                else f.append(c);
            } else if (c == '"') q = true;
            else if (c == ',') { cur.add(f.toString()); f.setLength(0); }
            else if (c == '\n' || c == '\r') {
                if (c == '\r' && i + 1 < text.length() && text.charAt(i + 1) == '\n') i++;
                cur.add(f.toString()); f.setLength(0);
                if (!(cur.size() == 1 && cur.get(0).isEmpty())) rows.add(cur);
                cur = new ArrayList<>();
            } else f.append(c);
        }
        if (f.length() > 0 || !cur.isEmpty()) { cur.add(f.toString()); rows.add(cur); }
        return rows;
    }

    public static List<Row> readRows(Path csv) throws IOException {
        List<List<String>> all = parseCsv(Files.readString(csv, StandardCharsets.UTF_8));
        List<Row> out = new ArrayList<>();
        for (List<String> r : all.subList(1, all.size())) {
            if (r.size() != 5) throw new IllegalStateException("expected 5 columns, got " + r.size() + ": " + r);
            out.add(new Row(r.get(0), r.get(1), r.get(2), r.get(3), r.get(4)));
        }
        return out;
    }

    /** Cards of one view, in id order, built from the factor rows. Likelihood-factor parts come from the leading "[...]" of the justification. */
    public static SortedMap<String, Card> cards(List<Row> rows, String view) {
        Map<String, Map<String, Row>> by = new TreeMap<>();
        for (Row r : rows) if (r.view().equals(view)) by.computeIfAbsent(r.card(), k -> new HashMap<>()).put(r.factor(), r);
        SortedMap<String, Card> out = new TreeMap<>();
        for (Map.Entry<String, Map<String, Row>> e : by.entrySet()) {
            Map<String, Row> m = e.getValue();
            String id = e.getKey();
            ImpactParts impact = ImpactParts.of(NhimgCardLoader.ctrlOf(code(m, "Ctrl")), NhimgCardLoader.part(code(m, "W")),
                    NhimgCardLoader.part(code(m, "R")), NhimgCardLoader.part(code(m, "C")), NhimgCardLoader.part(code(m, "S")));
            EnumMap<Factor, FactorCode> f = new EnumMap<>(Factor.class);
            for (Factor fa : Factor.values()) f.put(fa, factor(id, m.get(fa.key())));
            out.put(id, new Card(id, impact, f, Leak.valueOf(code(m, "LEAK").toUpperCase(Locale.ROOT)),
                    yesNo(code(m, "COMP")), yesNo(code(m, "DORM-ADM")), humanOf(code(m, "HUMAN"))));
        }
        return out;
    }

    private static String code(Map<String, Row> m, String k) {
        Row r = m.get(k);
        if (r == null) throw new IllegalStateException("missing row " + k);
        return r.code().trim();
    }

    private static FactorCode factor(String id, Row r) {
        if (r == null) throw new IllegalStateException(id + ": missing factor");
        Matcher mt = LEAD.matcher(r.justification().trim());
        if (!mt.matches() || !mt.group(1).equals(r.code().trim()))
            throw new IllegalStateException(id + " " + r.factor() + ": justification does not start with the code " + r.code());
        List<String> parts = new ArrayList<>();
        if (mt.group(2) != null) for (String p : mt.group(2).split(",")) parts.add(p.trim());
        return NhimgCardLoader.factorOf(id, Factor.valueOf(r.factor().toUpperCase(Locale.ROOT)), r.code().trim(), parts);
    }

    private static boolean yesNo(String v) {
        return switch (v) { case "yes" -> true; case "no" -> false; default -> throw new IllegalStateException("expected yes or no: " + v); };
    }

    private static boolean humanOf(String v) {
        return switch (v) { case "yes" -> true; case "ns" -> false; default -> throw new IllegalStateException("HUMAN must be yes or ns: " + v); };
    }

    public static NhimgModel model() { return new NhimgModel(NhimgConfig.primary()); }

    public static String level(int l) { return NhimgModel.LEVEL_LABELS[l]; }

    public static String range(NhimgModel.Assessment a) {
        String lo = level(a.low().level()), hi = level(a.high().level());
        return lo.equals(hi) ? lo : lo + "-" + hi;
    }

    public static String predictionsCsv(SortedMap<String, Card> cards, String view) {
        NhimgModel m = model();
        StringBuilder sb = new StringBuilder("view,card,model,level_low,level_high,decision,evidence_gap,impact_low,impact_high,"
                + "likelihood_mean_low,likelihood_mean_high,unknown_factors,partial_factors,overrides_in_effect,first_pass_codes\n");
        for (Card c : cards.values()) {
            NhimgModel.Assessment a = m.assess(c);
            sb.append(String.join(",", view, c.id(), "nhimg-primary", level(a.low().level()), level(a.high().level()), a.decision().name(),
                    String.valueOf(a.evidenceGap()), String.valueOf(a.low().impact()), String.valueOf(a.high().impact()),
                    String.valueOf(a.low().likelihoodMean()), String.valueOf(a.high().likelihoodMean()),
                    String.valueOf(a.unknownFactorCount()), String.valueOf(a.partialFactorCount()),
                    String.join(" ", a.overrideTriggers()), "provisional")).append('\n');
        }
        return sb.toString();
    }

    /** Exploratory sensitivity, one change at a time, from the view 1 codes. */
    public static String sensitivityCsv(SortedMap<String, Card> view1) {
        NhimgModel m = model();
        StringBuilder sb = new StringBuilder("variant,card,change,level_low,level_high,decision,evidence_gap,impact_low,impact_high\n");
        for (Card c : view1.values()) row(sb, m, "base", c, "none");
        for (Card c : view1.values()) {
            // (1) criticality 8 instead of U where the card states Tier-1 (all five view 1 cards state a Tier-1 declared tier)
            if (c.impact().part(Part.C).isUnknown()) row(sb, m, "1 criticality 8", withPart(c, Part.C, PartCode.known(8)), "C U -> 8");
        }
        for (Card c : view1.values()) {
            // (2) read reach U instead of 7 for L01, L02, L10
            if (Set.of("L01", "L02", "L10").contains(c.id())) row(sb, m, "2 read reach U", withPart(c, Part.R, PartCode.unknown()), "R 7 -> U");
        }
        for (Card c : view1.values()) {
            // (3) sensitivity 5 instead of 7 for "regulated or highly sensitive"
            PartCode s = c.impact().part(Part.S);
            if (s.isKnown() && s.lo() == 7) row(sb, m, "3 sensitivity 5", withPart(c, Part.S, PartCode.known(5)), "S 7 -> 5");
        }
        return sb.toString();
    }

    private static Card withPart(Card c, Part p, PartCode v) {
        return new Card(c.id(), c.impact().with(p, v), c.factors(), c.leak(), c.comp(), c.dormAdm(), c.human());
    }

    private static void row(StringBuilder sb, NhimgModel m, String variant, Card c, String change) {
        NhimgModel.Assessment a = m.assess(c);
        sb.append(String.join(",", variant, c.id(), change, level(a.low().level()), level(a.high().level()), a.decision().name(),
                String.valueOf(a.evidenceGap()), String.valueOf(a.low().impact()), String.valueOf(a.high().impact()))).append('\n');
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 2) throw new IllegalArgumentException("usage: <lab_nhimg_codes.csv> <outDir>");
        List<Row> rows = readRows(Path.of(args[0]));
        Path out = Path.of(args[1]);
        Files.createDirectories(out);
        for (String view : VIEWS)
            if (rows.stream().anyMatch(r -> r.view().equals(view)))
                Files.writeString(out.resolve("nhimg_predictions_" + view + ".csv"), predictionsCsv(cards(rows, view), view), StandardCharsets.UTF_8);
        if (rows.stream().anyMatch(r -> r.view().equals(INTENT_VIEW))) {
            String[] lines = predictionsCsv(cards(rows, INTENT_VIEW), INTENT_VIEW).split("\n");
            StringBuilder sb = new StringBuilder(lines[0] + ",label\n");
            for (int i = 1; i < lines.length; i++) sb.append(lines[i]).append(",\"").append(INTENT_LABEL).append("\"\n");
            Files.writeString(out.resolve("nhimg_predictions_" + INTENT_VIEW + ".csv"), sb.toString(), StandardCharsets.UTF_8);
        }
        if (rows.stream().anyMatch(r -> r.view().equals(VIEWS[0])))
            Files.writeString(out.resolve("nhimg_sensitivity_exploratory.csv"), sensitivityCsv(cards(rows, VIEWS[0])), StandardCharsets.UTF_8);
    }
}
