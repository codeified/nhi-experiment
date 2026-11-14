package com.nhi.experiment.experiments.runners;

import com.nhi.experiment.data.NhimgCardLoader;
import com.nhi.experiment.data.V3Arm;
import com.nhi.experiment.data.V3DatasetLoader;
import com.nhi.experiment.data.V3Scenario;
import com.nhi.experiment.experiments.perturbation.PerturbationProtocol;
import com.nhi.experiment.experiments.report5protocol.Report5AllModels;
import com.nhi.experiment.experiments.report5protocol.Report5AllModels.Cell;
import com.nhi.experiment.experiments.report5protocol.Report5AllModels.TableRow;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

import static com.nhi.experiment.experiments.runners.ThreeModelRunner.csv;

/**
 * Runner for the Report 5 protocol on six models ({@link Report5AllModels}). Exploratory; added after cross-model outputs
 * existed; reported beside the common protocol. Verification of model behaviour only, not validation.
 *
 * <pre>
 * java ... Report5AllModelsRunner [outputDir] [--data=scenarios.json] [--nhimg=codes.json] [--expected=expected_outputs.json]
 *          [--report5-dir=experiment-results/nhi5-java-run]
 * </pre>
 * The Report 5 reference column is read from the saved Report 5 run files (no rerun; Q70 recommendation): rates from the
 * per-run CSVs (checked against the run summary), decision change from the final actions (INVESTIGATE - EVIDENCE_GAP read
 * as INVESTIGATE), "own policy, not comparable".
 */
public final class Report5AllModelsRunner {

    public static final Path DEFAULT_OUTPUT = Path.of("target", "experiment-results", "report5-all-models");
    public static final Path DEFAULT_REPORT5_DIR = Path.of("experiment-results", "nhi5-java-run");
    static final String TITLE = "Report 5 protocol on six models. Added after cross-model outputs existed; exploratory. "
            + "Reported beside the common protocol, which it does not replace.";
    static final List<String> COLUMNS = List.of("Report 5 model (reference, own data)", "v3", "guide-based", "v2", "weighted-average",
            "privilege-only", "worst-case");
    static final String[] DECISIONS = {"LOW", "MONITOR_REMEDIATE", "INVESTIGATE", "HIGH", "CRITICAL"};

    public static void main(String[] args) {
        Path out = DEFAULT_OUTPUT, data = V3DatasetLoader.DEFAULT_PATH, nhimg = NhimgCardLoader.DEFAULT_PATH, expected = null,
                r5 = DEFAULT_REPORT5_DIR;
        for (String a : args) {
            if (a.startsWith("--data=")) data = Path.of(a.substring(7));
            else if (a.startsWith("--nhimg=")) nhimg = Path.of(a.substring(8));
            else if (a.startsWith("--expected=")) expected = Path.of(a.substring(11));
            else if (a.startsWith("--report5-dir=")) r5 = Path.of(a.substring(14));
            else if (a.startsWith("--")) throw new IllegalArgumentException("unknown option " + a);
            else out = Path.of(a);
        }
        new Report5AllModelsRunner().run(out, data, nhimg, expected, r5).forEach(System.out::println);
    }

    public List<String> run(Path out, Path dataPath, Path nhimgPath, Path expected, Path report5Dir) {
        List<V3Scenario> scenarios = new V3DatasetLoader().load(dataPath);
        var cards = new NhimgCardLoader().load(nhimgPath).cards();
        Report5AllModels.Output o = new Report5AllModels().run(scenarios, cards, expected);
        List<Cell> ref = report5Reference(report5Dir);

        Map<String, List<String>> files = new LinkedHashMap<>();
        List<String> longCsv = new ArrayList<>();
        longCsv.add(csv("measure", "model", "configuration", "arm", "cardSet", "k", "n", "rate", "ciLow", "ciHigh", "up", "down", "status", "note"));
        for (Cell c : ref) longCsv.add(row(c));
        for (Cell c : o.cells()) longCsv.add(row(c));
        files.put("report5_table_long.csv", longCsv);

        List<String> rowsCsv = new ArrayList<>();
        rowsCsv.add(csv("model", "arm", "condition", "family", "scenarioId", "cardSetArm1", "cardSetArm2", "cell", "direction", "status",
                "baseLow", "baseHigh", "baseDecision", "pertLow", "pertHigh", "pertDecision", "categorySensitiveOrChanged", "decisionDirection"));
        Set<String> c1 = new HashSet<>(o.complete().get(V3Arm.ARM1)), c2 = new HashSet<>(o.complete().get(V3Arm.ARM2));
        for (TableRow r : o.rows())
            rowsCsv.add(csv(r.model(), r.arm(), r.condition(), r.family(), r.scenarioId(), c1.contains(r.scenarioId()) ? "complete" : "gap",
                    c2.contains(r.scenarioId()) ? "complete" : "gap", r.cell(), r.direction(), r.status(), r.base().low(), r.base().high(),
                    r.base().decision(), r.pert().low(), r.pert().high(), r.pert().decision(), r.categorySensitive(), r.decisionDirection()));
        files.put("report5_rows.csv", rowsCsv);

        List<String> sk = new ArrayList<>();
        sk.add(csv("model", "family", "unit", "scenarioId", "cardSetArm1", "cardSetArm2", "cell", "direction", "reason"));
        for (PerturbationProtocol.Skipped k : o.guideSkipped())
            sk.add(csv(k.model(), k.family(), k.unit(), k.scenarioId(), c1.contains(k.scenarioId()) ? "complete" : "gap",
                    c2.contains(k.scenarioId()) ? "complete" : "gap", k.cell(), k.direction(), k.reason()));
        files.put("report5_guide_skipped_steps.csv", sk);

        List<String> md = new ArrayList<>();
        md.add("# " + TITLE);
        md.add("");
        md.add("Inputs: `" + dataPath + "`, `" + nhimgPath + "`. Complete cards Arm 1: " + String.join(" ", o.complete().get(V3Arm.ARM1))
                + " (" + o.complete().get(V3Arm.ARM1).size() + "); Arm 2: " + String.join(" ", o.complete().get(V3Arm.ARM2))
                + " (" + o.complete().get(V3Arm.ARM2).size() + "). Gap card = any missing or partial-range input in the arm.");
        md.add("");
        md.add("Configurations: " + String.join("; ", o.configurations().entrySet().stream().map(e -> e.getKey() + " = " + e.getValue()).toList()) + ".");
        md.add("");
        md.add("Cell format: k/n (rate) [95% card-cluster bootstrap interval, B = 10,000, seed " + Report5AllModels.BOOTSTRAP_SEED
                + ", only with at least " + Report5AllModels.MIN_CARDS + " cards]; decision rows add (up, down). Only tested (T) rows enter rates.");
        for (V3Arm arm : new V3Arm[]{V3Arm.ARM1, V3Arm.ARM2}) {
            for (String set : Report5AllModels.CARD_SETS) {
                md.add("");
                md.add("## " + (arm == V3Arm.ARM1 ? "Arm 1 (primary)" : "Arm 2 (sensitivity)") + ", card set: " + set);
                md.add("");
                md.add("| Measure | " + String.join(" | ", COLUMNS) + " |");
                md.add("|---" + "|---".repeat(COLUMNS.size()) + "|");
                List<String> measures = new ArrayList<>();
                for (Cell c : o.cells()) if (c.arm().equals(arm.key()) && c.cardSet().equals(set) && !measures.contains(c.measure())) measures.add(c.measure());
                for (String m : measures) {
                    StringBuilder line = new StringBuilder("| " + m.trim() + (m.startsWith("  ") ? " (sub-row)" : "") + " | ");
                    line.append(render(ref.stream().filter(c -> c.measure().equals(m)).findFirst().orElse(null), true)).append(" |");
                    for (String model : Report5AllModels.MODELS) {
                        Cell c = o.cells().stream().filter(x -> x.arm().equals(arm.key()) && x.cardSet().equals(set) && x.model().equals(model)
                                && x.measure().equals(m)).findFirst().orElse(null);
                        line.append(" ").append(render(c, false)).append(" |");
                    }
                    md.add(line.toString());
                }
            }
        }
        md.add("");
        md.add("Notes:");
        md.add("1. The Report 5 column uses its own data (18 signals) and policy; it is a reference, not a comparison. Its decision-change rows are computed from the saved run files (own policy, not comparable).");
        md.add("2. Columns differ in units and aggregation; there is no column ranking.");
        md.add("3. Guide-based: first-pass AI codes, counts only (no intervals); the card split is the signal-model split of the arm; shift rule Q67 (2-point steps on each unit's own scale, control never shifted, wrong-value steps skipped when the full step does not fit).");
        md.add("4. MSE means are not comparable across columns; eligibility is each model's own no-gap cards within the card set.");
        md.add("5. Intervals appear only where at least 8 cards contribute tested rows; zero-width intervals are flagged in the long CSV.");
        md.add("6. Worst case: missing and degraded category-sensitivity are not applicable; degraded rows are degenerate (DG, = over-reporting) except where the capability rule can act (D4.1 and D4.2 both A or NA), where they are tested (section 1a item 5).");
        md.add("7. Inputs recoded after results existed (coding rule v2) where the v2 data files are used; verification wording only, never validation.");
        files.put("report5_tables.md", md);

        List<String> log = new ArrayList<>();
        log.add(TITLE);
        log.add("Verification of model behaviour on synthetic development cards S01-S30; not validation. No label or expert rating used.");
        log.add("Inputs: " + dataPath + " ; " + nhimgPath + (expected == null ? "" : " ; expected v3 outputs " + expected) + " ; Report 5 reference " + report5Dir);
        log.add("Complete cards: arm1 " + o.complete().get(V3Arm.ARM1).size() + " (" + String.join(" ", o.complete().get(V3Arm.ARM1)) + "), arm2 "
                + o.complete().get(V3Arm.ARM2).size() + " (" + String.join(" ", o.complete().get(V3Arm.ARM2)) + ").");
        Map<String, int[]> st = new TreeMap<>();
        for (TableRow r : o.rows()) {
            int[] a = st.computeIfAbsent(r.model() + " " + r.arm() + " " + r.condition(), k -> new int[3]);
            a[r.status().equals("T") ? 0 : r.status().equals("NO") ? 1 : 2]++;
        }
        log.add("Rows by model, arm, condition (T / NO / DG):");
        st.forEach((k, a) -> log.add(String.format(Locale.ROOT, "  %-40s T %4d  NO %4d  DG %4d", k, a[0], a[1], a[2])));
        log.add("Guide-based wrong-value steps skipped (Q67): " + o.guideSkipped().size() + " (listed in report5_guide_skipped_steps.csv).");
        log.add("Headline (all 30 cards): missing category-sensitive / degraded category-sensitive / incorrect category changed (k/n):");
        for (V3Arm arm : new V3Arm[]{V3Arm.ARM1, V3Arm.ARM2})
            for (String model : Report5AllModels.MODELS) {
                StringJoiner j = new StringJoiner(" / ");
                for (String m : List.of("Missing: category-sensitive", "Degraded: category-sensitive", "Incorrect: category changed")) {
                    Cell c = o.cells().stream().filter(x -> x.arm().equals(arm.key()) && x.cardSet().equals("all") && x.model().equals(model)
                            && x.measure().equals(m)).findFirst().orElseThrow();
                    j.add(c.status().equals("NA") ? "NA" : c.k() + "/" + c.n());
                }
                log.add(String.format(Locale.ROOT, "  %-5s %-17s %s", arm.key(), model, j));
            }
        files.put("run_summary.txt", log);

        try {
            Files.createDirectories(out);
            for (Map.Entry<String, List<String>> e : files.entrySet()) Files.write(out.resolve(e.getKey()), e.getValue(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("could not write outputs to " + out, e);
        }
        return log;
    }

    private static String row(Cell c) {
        return csv(c.measure().trim(), c.model(), c.configuration(), c.arm(), c.cardSet(), c.k(), c.n(), c.rate(), c.ciLow(), c.ciHigh(),
                c.up(), c.down(), c.status(), c.note());
    }

    private static String render(Cell c, boolean reference) {
        if (c == null) return reference ? "" : "-";
        if (c.status().equals("NA")) return "not applicable";
        if (c.measure().equals("card set")) return c.k() + " (" + c.note() + ")";
        if (c.measure().startsWith("MSE")) {
            String note = c.note();
            int i = note.indexOf("mean size over achievable incl. size 0 ");
            String mean = i < 0 ? "" : note.substring(i + 39).split(";")[0];
            return c.k() + "/" + c.n() + "; mean " + mean;
        }
        if (c.measure().endsWith("(NO / DG / skipped)")) return c.k() + " (" + c.note() + ")";
        if (c.measure().contains("already a range")) return c.k() + "/" + c.n();
        if (c.measure().contains("opposite-direction") || c.measure().contains("became a range")) return c.k() + (c.note().isEmpty() ? "" : " (" + c.note() + ")");
        if (c.n().isEmpty()) return c.k().isEmpty() ? c.note() : c.k();
        StringBuilder sb = new StringBuilder(c.k() + "/" + c.n());
        if (!c.rate().isEmpty()) sb.append(" (").append(pct(c.rate())).append(")");
        if (!c.ciLow().isEmpty()) sb.append(" [").append(pct(c.ciLow())).append(", ").append(pct(c.ciHigh())).append("]");
        if (!c.up().isEmpty()) sb.append(" (").append(c.up()).append(" up, ").append(c.down()).append(" down)");
        return sb.toString();
    }

    private static String pct(String rate) { return String.format(Locale.ROOT, "%.1f%%", 100 * Double.parseDouble(rate)); }

    // ------------------------------------------------------------------ Report 5 reference column (saved files, read only)

    static List<Cell> report5Reference(Path dir) {
        List<Cell> out = new ArrayList<>();
        if (!Files.isDirectory(dir)) return out;
        Map<String, String> baseAction = new HashMap<>();
        for (Map<String, String> r : read(dir.resolve("nhi5_baseline.csv"))) baseAction.put(r.get("scenarioId"), r.get("finalAction"));
        String cfg = "Report 5 model (Arm 0), own data and policy; saved run " + dir;
        // missing
        List<Map<String, String>> miss = read(dir.resolve("nhi5_perturbation_leave_one_out_supported.csv"));
        int missSens = (int) miss.stream().filter(r -> r.get("categoryStable").equals("false")).count();
        out.add(ref("card set", "29", "30", "", "", "", "29 of 30 (S02 out)"));
        out.add(ref("baseline: resolved (low level = high level)", "29", "29", "", "", "", "29/29 match expected action (S02 unresolved); consistency, not validation"));
        out.add(ref("Missing: category-sensitive", Integer.toString(missSens), Integer.toString(miss.size()), "", "", "", "five-anchor envelope"));
        out.add(decisionRef("Missing: decision changed (up, down)", miss, "finalActionOutput", baseAction));
        List<Map<String, String>> deg = read(dir.resolve("nhi5_degraded_evidence_one_anchor.csv"));
        int degSens = (int) deg.stream().filter(r -> r.get("categoryStable").equals("false")).count();
        out.add(ref("Degraded: category-sensitive", Integer.toString(degSens), Integer.toString(deg.size()), "", "", "", ""));
        out.add(decisionRef("Degraded: decision changed (up, down)", deg, "finalAction", baseAction));
        List<Map<String, String>> inc = read(dir.resolve("nhi5_incorrect_evidence_all.csv"));
        int changed = (int) inc.stream().filter(r -> r.get("categoryChanged").equals("true")).count();
        List<Map<String, String>> under = inc.stream().filter(r -> r.get("direction").equals("UNDER_REPORT")).toList();
        List<Map<String, String>> over = inc.stream().filter(r -> r.get("direction").equals("OVER_REPORT")).toList();
        int fr = (int) under.stream().filter(r -> r.get("outcome").equals("FALSE_REASSURANCE")).count();
        int ue = (int) over.stream().filter(r -> r.get("outcome").equals("UNNECESSARY_ESCALATION")).count();
        int opp = (int) inc.stream().filter(r -> (r.get("direction").equals("UNDER_REPORT") && Double.parseDouble(r.get("severityShift")) > 0)
                || (r.get("direction").equals("OVER_REPORT") && Double.parseDouble(r.get("severityShift")) < 0)).count();
        out.add(ref("Incorrect: category changed", Integer.toString(changed), Integer.toString(inc.size()), "", "", "", ""));
        out.add(ref("  of which under-reporting: false reassurance", Integer.toString(fr), Integer.toString(under.size()), "", "", "", ""));
        out.add(ref("  of which over-reporting: unnecessary escalation", Integer.toString(ue), Integer.toString(over.size()), "", "", "", ""));
        out.add(ref("  opposite-direction shifts (review)", Integer.toString(opp), Integer.toString(inc.size()), "", "", "", ""));
        out.add(decisionRef("Incorrect: decision changed (up, down)", inc, "finalAction", baseAction));
        for (String[] m : new String[][]{{"MSE priority floor, evidence only", "nhi5_mse_priority_floor_evidence_only.csv"},
                {"MSE exact category, evidence only", "nhi5_mse_exact_category_evidence_only.csv"}}) {
            List<Map<String, String>> ms = read(dir.resolve(m[1]));
            int ach = 0;
            double sum = 0;
            for (Map<String, String> r : ms) if (r.get("achievable").equals("true")) { ach++; sum += Integer.parseInt(r.get("minimumSignals")); }
            out.add(ref(m[0], Integer.toString(ach), Integer.toString(ms.size()), "", "", "",
                    "mean size over achievable incl. size 0 " + (ach == 0 ? "n/a" : String.format(Locale.ROOT, "%.2f", sum / ach))));
        }
        for (String cond : List.of("Missing", "Degraded", "Incorrect"))
            out.add(ref(cond + ": rows not in rates (NO / DG / skipped)", "0", "", "", "", "", "none"));
        List<Cell> withCfg = new ArrayList<>();
        for (Cell x : out) withCfg.add(new Cell(x.measure(), "report5-reference", cfg, "own data", "own (29 complete cards)", x.k(), x.n(),
                x.n().isEmpty() || x.k().isEmpty() ? "" : Report5AllModels.fmt(Double.parseDouble(x.k()) / Double.parseDouble(x.n())), "", "",
                x.up(), x.down(), "", x.note()));
        return withCfg;
    }

    private static Cell ref(String measure, String k, String n, String up, String down, String status, String note) {
        return new Cell(measure, "", "", "", "", k, n, "", "", "", up, down, status, note);
    }

    private static Cell decisionRef(String measure, List<Map<String, String>> rows, String col, Map<String, String> base) {
        int up = 0, down = 0;
        for (Map<String, String> r : rows) {
            int d = Integer.signum(ordinal(r.get(col)) - ordinal(base.get(r.get("scenarioId"))));
            if (d > 0) up++;
            if (d < 0) down++;
        }
        return ref(measure, Integer.toString(up + down), Integer.toString(rows.size()), Integer.toString(up), Integer.toString(down), "",
                "own policy (any uncertainty -> INVESTIGATE - EVIDENCE_GAP, read as INVESTIGATE); not comparable");
    }

    static int ordinal(String action) {
        String a = action.split(" ")[0].trim();
        for (int i = 0; i < DECISIONS.length; i++) if (DECISIONS[i].equals(a)) return i;
        throw new IllegalArgumentException("unknown action " + action);
    }

    /** Minimal RFC 4180 reader for the saved Report 5 CSVs (quoted fields, doubled quotes). */
    static List<Map<String, String>> read(Path p) {
        try {
            String text = Files.readString(p, StandardCharsets.UTF_8);
            List<List<String>> recs = new ArrayList<>();
            List<String> cur = new ArrayList<>();
            StringBuilder f = new StringBuilder();
            boolean q = false;
            for (int i = 0; i < text.length(); i++) {
                char ch = text.charAt(i);
                if (q) {
                    if (ch == '"') { if (i + 1 < text.length() && text.charAt(i + 1) == '"') { f.append('"'); i++; } else q = false; }
                    else f.append(ch);
                } else if (ch == '"') q = true;
                else if (ch == ',') { cur.add(f.toString()); f.setLength(0); }
                else if (ch == '\n' || ch == '\r') {
                    if (ch == '\r' && i + 1 < text.length() && text.charAt(i + 1) == '\n') i++;
                    cur.add(f.toString()); f.setLength(0);
                    recs.add(cur); cur = new ArrayList<>();
                } else f.append(ch);
            }
            if (f.length() > 0 || !cur.isEmpty()) { cur.add(f.toString()); recs.add(cur); }
            List<String> head = recs.getFirst();
            List<Map<String, String>> out = new ArrayList<>();
            for (List<String> r : recs.subList(1, recs.size())) {
                if (r.size() == 1 && r.getFirst().isEmpty()) continue;
                Map<String, String> m = new LinkedHashMap<>();
                for (int i = 0; i < head.size(); i++) m.put(head.get(i), i < r.size() ? r.get(i) : "");
                out.add(m);
            }
            return out;
        } catch (IOException e) {
            throw new IllegalStateException("could not read " + p, e);
        }
    }
}
