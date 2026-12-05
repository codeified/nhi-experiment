package com.nhi.experiment.ui;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Read-only views over saved runner outputs: the 30 x 6 decision grid (baseline, one perturbation, or the unknown-rule
 * swap), the perturbation change-rate table from tested (T) rows, the swap change table and the MSE table. Every number
 * is read from the saved CSV files or counted from their rows; no model is called here.
 */
@Component
@ConditionalOnProperty(name = "nhi.ui.enabled", havingValue = "true")
class Views {

    /** The six study models, in display order, with a colour-blind-safe colour each (Okabe-Ito palette). */
    static final List<Map<String, String>> MODELS = List.of(
            model("v3", "v3", "#0072B2", "3-model and 4-model pattern sets"),
            model("nhimg-based", "guide-based", "#E69F00", "3-model and 4-model pattern sets; arm-free card codes (first-pass AI codes)"),
            model("v2", "v2", "#009E73", "4-model pattern set only (crosswalk X1, shared policy)"),
            model("weighted-average", "weighted average", "#CC79A7", "3-model and 4-model pattern sets"),
            model("B1-privilege-only", "privilege only", "#56B4E9", "baseline comparator, outside the pattern rule"),
            model("B3-worst-case", "worst case", "#D55E00", "baseline comparator, outside the pattern rule"));
    static final List<String> MODEL_KEYS = MODELS.stream().map(m -> m.get("key")).toList();
    static final List<String> DECISIONS = List.of("LOW", "MONITOR_REMEDIATE", "INVESTIGATE", "HIGH", "CRITICAL");
    static final List<String> V3_LEVELS = List.of("Very low", "Low", "Moderate", "High", "Very high");
    static final List<String> NHIMG_LEVELS = List.of("Note", "Low", "Medium", "High", "Critical");
    static final Set<String> SINGLE_CELL = Set.of("F1", "F3a", "F4a", "F4b");

    /** Test groups offered in the run panel, with the runner families that belong to each. */
    static final LinkedHashMap<String, String> TESTS = new LinkedHashMap<>();
    static final Map<String, String> FAMILY_TEST = new HashMap<>();
    static final Map<String, String> FAMILY_LABEL = new LinkedHashMap<>();
    static {
        TESTS.put("baseline", "Baseline (decision of every model on S01-S30)");
        TESTS.put("dimension-removal", "Dimension removal (F2, F2-fleet; guide-based F2-N, F2-N-all, F2-fleet-N)");
        TESTS.put("signal-missing", "Signal missing (F1; guide-based F1-N)");
        TESTS.put("degraded", "Degraded evidence (F4a; guide-based F4-N-a)");
        TESTS.put("wrong", "Wrong value (F4b, F4-dim; guide-based F4-N-b, F4-dim-N)");
        TESTS.put("assumed-normal", "Assumed normal to unknown (F3a, F3b, F3-dim; guide-based reverse operation F3-N-*)");
        TESTS.put("swap", "Unknown-rule swap (appendix-only sensitivity; runs 1, 2 and 3)");
        TESTS.put("mse", "Minimum sufficient evidence (generalised MSE)");
        for (String f : List.of("F2", "F2-fleet", "F2-N-all")) FAMILY_TEST.put(f, "dimension-removal");
        FAMILY_TEST.put("F1", "signal-missing");
        FAMILY_TEST.put("F4a", "degraded");
        for (String f : List.of("F4b", "F4-dim")) FAMILY_TEST.put(f, "wrong");
        for (String f : List.of("F3a", "F3b", "F3-dim")) FAMILY_TEST.put(f, "assumed-normal");
        FAMILY_LABEL.put("F2", "dimension removal: all signals of one dimension to missing");
        FAMILY_LABEL.put("F2-fleet", "dimension removal on all 30 cards at once (fleet)");
        FAMILY_LABEL.put("F2-N-all", "guide-based dimension removal, 'all' rule (sensitivity)");
        FAMILY_LABEL.put("F1", "signal missing: one evidenced signal to missing");
        FAMILY_LABEL.put("F4a", "degraded: one evidenced signal to a range (v -25 to v +25; guide-based s -2 to s +2)");
        FAMILY_LABEL.put("F4b", "wrong value: one evidenced signal shifted (+25 / -25; guide-based +2 / -2)");
        FAMILY_LABEL.put("F4-dim", "wrong value: all evidenced signals of one dimension shifted together");
        FAMILY_LABEL.put("F3a", "assumed normal to unknown: one assumed cell to missing (guide-based: reverse, unknown to low value)");
        FAMILY_LABEL.put("F3b", "assumed normal to unknown: all assumed cells at once (guide-based: reverse, all unknowns to low)");
        FAMILY_LABEL.put("F3-dim", "assumed normal to unknown: assumed cells of one dimension (guide-based: reverse, per factor)");
    }

    private final SavedRuns runs;
    private final Map<String, Object> cache = new ConcurrentHashMap<>();

    Views(SavedRuns runs) { this.runs = runs; }

    private static Map<String, String> model(String key, String display, String colour, String note) {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("key", key); m.put("display", display); m.put("colour", colour); m.put("note", note);
        return m;
    }

    static String stdFamily(String model, String family) {
        if (!model.equals("nhimg-based")) return family;
        for (Map.Entry<String, String> e : GraphData.NHIMG_FAMILY.entrySet()) if (e.getValue().equals(family)) return e.getKey();
        return family; // F2-N-all has no signal-model equivalent
    }

    static String levelLabel(String model, int level) {
        return (model.equals("nhimg-based") ? NHIMG_LEVELS : V3_LEVELS).get(level);
    }

    // ------------------------------------------------------------------ coverage rows

    record PRow(String model, String arm, String family, String unit, String sid, String cell, String direction, String status,
                int baseLow, int baseHigh, String baseDecision, String baseGap, int pertLow, int pertHigh, String pertDecision,
                String pertGap, int ddir, int rankBefore, int rankAfter, String flagRule, String note) {
        String key() {
            String std = stdFamily(model, family);
            return std + "|" + (SINGLE_CELL.contains(std) ? cell : unit) + "|" + direction;
        }
    }

    record Coverage(List<PRow> rows, Map<String, Map<String, PRow>> byKey, Map<String, PRow> baseline, Map<String, String> titles) { }

    Coverage coverage(SavedRuns.Run run) {
        if (run.coverage() == null) throw new NoSuchElementException("run " + run.id() + " has no coverage-completion outputs");
        Path p = run.coverage().resolve("perturbation_runs.csv");
        String ck = "cov|" + p + "|" + mtime(p);
        return (Coverage) cache.computeIfAbsent(ck, k -> loadCoverage(p));
    }

    private static Coverage loadCoverage(Path p) {
        Csv.Table t = Csv.read(p);
        int[] c = {t.col("model"), t.col("arm"), t.col("family"), t.col("unit"), t.col("scenarioId"), t.col("cell"), t.col("direction"),
                t.col("status"), t.col("baseLow"), t.col("baseHigh"), t.col("baseDecision"), t.col("baseGap"), t.col("pertLow"),
                t.col("pertHigh"), t.col("pertDecision"), t.col("pertGap"), t.col("decisionDirection"), t.col("rankBefore"),
                t.col("rankAfter"), t.col("flagRule"), t.col("note")};
        List<PRow> rows = new ArrayList<>(t.rows().size());
        Map<String, Map<String, PRow>> byKey = new LinkedHashMap<>();
        Map<String, PRow> baseline = new HashMap<>();
        for (List<String> r : t.rows()) {
            PRow x = new PRow(r.get(c[0]), r.get(c[1]), r.get(c[2]), r.get(c[3]), r.get(c[4]), r.get(c[5]), r.get(c[6]), r.get(c[7]),
                    Integer.parseInt(r.get(c[8])), Integer.parseInt(r.get(c[9])), r.get(c[10]), r.get(c[11]), Integer.parseInt(r.get(c[12])),
                    Integer.parseInt(r.get(c[13])), r.get(c[14]), r.get(c[15]), Integer.parseInt(r.get(c[16])), Integer.parseInt(r.get(c[17])),
                    Integer.parseInt(r.get(c[18])), r.get(c[19]), r.get(c[20]));
            rows.add(x);
            byKey.computeIfAbsent(x.key(), k -> new LinkedHashMap<>()).putIfAbsent(x.model() + "|" + x.arm() + "|" + x.sid(), x);
            baseline.putIfAbsent(x.model() + "|" + x.arm() + "|" + x.sid(), x);
        }
        return new Coverage(rows, byKey, baseline, Map.of());
    }

    private static long mtime(Path p) {
        try { return Files.getLastModifiedTime(p).toMillis(); } catch (java.io.IOException e) { return -1; }
    }

    static String armFor(String model, String arm) { return model.equals("nhimg-based") ? "cards" : arm; }

    /** Perturbation choices for the grid, grouped by test, with the models that have rows for each. */
    List<Map<String, Object>> perturbations(SavedRuns.Run run, String arm) {
        Coverage cov = coverage(run);
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map.Entry<String, Map<String, PRow>> e : cov.byKey().entrySet()) {
            String[] k = e.getKey().split("\\|", -1);
            Set<String> models = new LinkedHashSet<>();
            String fam = null;
            for (PRow r : e.getValue().values()) {
                if (!r.arm().equals(armFor(r.model(), arm))) continue;
                if (MODEL_KEYS.contains(r.model())) { models.add(r.model()); fam = r.family(); }
            }
            if (models.isEmpty()) continue;
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("key", e.getKey());
            m.put("family", k[0]);
            m.put("test", FAMILY_TEST.getOrDefault(k[0], "other"));
            m.put("unit", k[1]);
            m.put("direction", k[2]);
            m.put("familyLabel", FAMILY_LABEL.getOrDefault(k[0], k[0] + " (" + fam + ")"));
            m.put("models", models);
            m.put("guideBasedOnly", models.size() == 1 && models.contains("nhimg-based"));
            out.add(m);
        }
        out.sort(Comparator.comparing((Map<String, Object> m) -> new ArrayList<>(TESTS.keySet()).indexOf(m.get("test")))
                .thenComparing(m -> (String) m.get("family")).thenComparing(m -> (Boolean) m.get("guideBasedOnly"))
                .thenComparing(m -> (String) m.get("unit")).thenComparing(m -> (String) m.get("direction")));
        return out;
    }

    private static Map<String, Object> side(String model, int low, int high, String decision, String gap, int rank) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("low", low);
        m.put("high", high);
        m.put("lowLabel", levelLabel(model, low));
        m.put("highLabel", levelLabel(model, high));
        m.put("decision", decision);
        m.put("gap", gap);
        m.put("rank", rank);
        return m;
    }

    /** 30 cards x 6 models for the baseline ({@code key = "baseline"}) or one perturbation key. */
    Map<String, Object> grid(SavedRuns.Run run, String arm, String key) {
        Coverage cov = coverage(run);
        boolean base = key == null || key.isBlank() || key.equals("baseline");
        Map<String, PRow> sel = base ? Map.of() : cov.byKey().getOrDefault(key, Map.of());
        List<Map<String, Object>> cards = new ArrayList<>();
        for (String sid : GraphData.CARDS) {
            List<Map<String, Object>> cells = new ArrayList<>();
            for (String m : MODEL_KEYS) {
                String a = armFor(m, arm);
                Map<String, Object> cell = new LinkedHashMap<>();
                cell.put("model", m);
                PRow b = cov.baseline().get(m + "|" + a + "|" + sid);
                if (b == null) { cell.put("state", "none"); cell.put("reason", "no output for this model"); cells.add(cell); continue; }
                cell.put("before", side(m, b.baseLow(), b.baseHigh(), b.baseDecision(), b.baseGap(), b.rankBefore()));
                if (base) { cell.put("state", "baseline"); cells.add(cell); continue; }
                PRow r = sel.get(m + "|" + a + "|" + sid);
                if (r == null) {
                    cell.put("state", "none");
                    cell.put("reason", "not run for this card and model (no cell of this kind to perturb, or the unit does not exist for this model)");
                    cells.add(cell);
                    continue;
                }
                cell.put("state", "row");
                cell.put("status", r.status());
                cell.put("family", r.family());
                cell.put("cell", r.cell());
                cell.put("after", side(m, r.pertLow(), r.pertHigh(), r.pertDecision(), r.pertGap(), r.rankAfter()));
                cell.put("changed", !r.baseDecision().equals(r.pertDecision()));
                cell.put("direction", r.ddir());
                cell.put("note", r.note());
                cell.put("flagRule", r.flagRule());
                cells.add(cell);
            }
            Map<String, Object> c = new LinkedHashMap<>();
            c.put("id", sid);
            c.put("cells", cells);
            cards.add(c);
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("run", run.id());
        out.put("arm", arm);
        out.put("key", base ? "baseline" : key);
        out.put("cards", cards);
        out.put("models", MODELS);
        out.put("note", "Rows and ranks are read from java/output/perturbation_runs.csv. Guide-based codes are arm-free. "
                + "Rank = position in the model's own priority queue (1 = first); rank keys differ by model.");
        return out;
    }

    /** Graph tables a-e: computed from coverage outputs (port), or the run's saved graph_data/ files. */
    @SuppressWarnings("unchecked")
    Map<String, Csv.Table> graphs(SavedRuns.Run r) {
        if (r.coverage() != null) {
            Path p = r.coverage().resolve("perturbation_runs.csv");
            return (Map<String, Csv.Table>) cache.computeIfAbsent("graphs|" + p + "|" + mtime(p), k -> {
                Map<String, Csv.Table> m = new LinkedHashMap<>();
                for (GraphData.Graph g : GraphData.compute(r.coverage())) m.put(g.file(), Csv.parse(g.csv()));
                return m;
            });
        }
        Map<String, Csv.Table> m = new LinkedHashMap<>();
        if (r.graphData() != null)
            for (String f : GraphData.FILES) {
                Path p = r.graphData().resolve(f);
                if (Files.isRegularFile(p)) m.put(f, Csv.read(p));
            }
        return m;
    }

    // ------------------------------------------------------------------ summary tables

    /** Change rates per model and family from T rows only (perturbation_summary.csv, unit ALL), with NO / NA / DG counts. */
    Map<String, Object> perturbationTable(SavedRuns.Run run, boolean byUnit) {
        Csv.Table t = Csv.read(run.coverage().resolve("perturbation_summary.csv"));
        Map<String, Integer> na = new HashMap<>();
        for (PRow r : coverage(run).rows()) if (r.status().equals("NA")) na.merge(r.model() + "|" + r.arm() + "|" + r.family(), 1, Integer::sum);
        List<String> header = List.of("model", "modelDisplay", "patternSet", "arm", "test", "family", "unit", "rowsTotal", "n (T rows)",
                "no-op (NO)", "not applicable (NA)", "degenerate (DG)", "decisionChanged", "decisionChangedRate", "up", "down", "gapOpened",
                "gapClosed", "meanRankDisplacement");
        List<List<String>> rows = new ArrayList<>();
        for (List<String> r : t.rows()) {
            String unit = t.get(r, "unit");
            if (!byUnit && !unit.equals("ALL")) continue;
            String m = t.get(r, "model"), fam = t.get(r, "family");
            String std = stdFamily(m, fam);
            rows.add(List.of(m, display(m), t.get(r, "patternSet"), t.get(r, "arm"), FAMILY_TEST.getOrDefault(std, "other"), fam, unit,
                    t.get(r, "rowsTotal"), t.get(r, "testsT"), t.get(r, "excludedNO"),
                    String.valueOf(na.getOrDefault(m + "|" + t.get(r, "arm") + "|" + fam, 0)), t.get(r, "excludedDG"),
                    t.get(r, "decisionChanged"), t.get(r, "decisionChangedRate"), t.get(r, "up"), t.get(r, "down"), t.get(r, "gapOpened"),
                    t.get(r, "gapClosed"), t.get(r, "meanRankDisplacement")));
        }
        Map<String, Object> out = Csv.json("perturbation_summary (T rows only)", header, rows);
        out.put("source", "java/output/perturbation_summary.csv (rates from tested rows only); NA counted from perturbation_runs.csv");
        out.put("notes", List.of(
                "Rates use tested (T) rows only. NO = no cell the model reads was changed (structural no-op); DG = degenerate duplicate (worst case F4a); NA = outcome not defined.",
                "Worst case has no gap outcomes (gapOpened / gapClosed are NA for it). The unknown-rule swap is NA for privilege only and v2 (see the swap table).",
                "Guide-based F3-N rows are the reverse operation (unknown to the factor's low value), not the same direction as F3 for signal models."));
        return out;
    }

    static String display(String m) {
        for (Map<String, String> x : MODELS) if (x.get("key").equals(m)) return x.get("display");
        return m + " (appendix)";
    }

    /** MSE per (arm, target, rule), one column per model; never compare sizes across columns. */
    Map<String, Object> mseTable(SavedRuns.Run run) {
        Path out = run.coverage();
        Csv.Table cards = Csv.read(out.resolve("mse_cards.csv"));
        Csv.Table counts = Csv.read(out.resolve("mse_counts.csv"));
        Csv.Table rates = Csv.read(out.resolve("mse_rates.csv"));
        Map<String, int[]> agg = new LinkedHashMap<>(); // cards, eligible, achievable, notAchievable, trivial, solved, sumSize, sumSelectable
        for (List<String> r : cards.rows()) {
            String k = cards.get(r, "model") + "|" + cards.get(r, "arm") + "|" + cards.get(r, "target") + "|" + cards.get(r, "rule");
            int[] a = agg.computeIfAbsent(k, x -> new int[8]);
            String st = cards.get(r, "status");
            a[0]++;
            if (st.equals("INELIGIBLE_GAP")) continue;
            a[1]++;
            if (st.equals("NOT_ACHIEVABLE")) { a[3]++; continue; }
            a[2]++;
            if (st.equals("TRIVIAL")) a[4]++;
            if (st.equals("SOLVED")) a[5]++;
            a[6] += Integer.parseInt(cards.get(r, "minimumSize"));
            String sel = cards.get(r, "selectableUnits");
            a[7] += sel.isBlank() ? 0 : sel.trim().split("\\s+").length;
        }
        Map<String, Integer> solved = new HashMap<>();
        for (List<String> r : counts.rows())
            solved.put(counts.get(r, "model") + "|" + counts.get(r, "arm") + "|" + counts.get(r, "target") + "|" + counts.get(r, "rule"),
                    Integer.parseInt(counts.get(r, "solved")));
        Map<String, List<String>> share = new HashMap<>();
        for (List<String> r : rates.rows()) {
            String level = rates.get(r, "level");
            if (!level.equals("dimension") && !level.equals("nhimg-group")) continue;
            String k = rates.get(r, "model") + "|" + rates.get(r, "arm") + "|" + rates.get(r, "target") + "|" + rates.get(r, "rule");
            int s = solved.getOrDefault(k, 0), n = Integer.parseInt(rates.get(r, "N"));
            share.computeIfAbsent(k, x -> new ArrayList<>()).add(rates.get(r, "unit") + " " + (s == 0 ? "n/a" : fmt((double) n / s)) + " (" + n + "/" + s + ")");
        }
        List<Map<String, Object>> blocks = new ArrayList<>();
        for (String arm : List.of("arm2", "arm1"))
            for (String target : List.of("priority-floor", "exact-category"))
                for (String rule : List.of("evidence-only", "assumption-inclusive")) {
                    List<String> header = new ArrayList<>(List.of("measure"));
                    List<String> keys = new ArrayList<>();
                    for (String m : MODEL_KEYS) {
                        String a = m.equals("nhimg-based") ? "cards (first-pass)" : arm;
                        String k = m + "|" + a + "|" + target + "|" + rule;
                        if (!agg.containsKey(k)) continue;
                        header.add(display(m) + (m.equals("nhimg-based") ? " (arm-free)" : ""));
                        keys.add(k);
                    }
                    String[] names = {"cards", "eligible (own no-gap cards)", "achievable", "not achievable", "trivial (size 0)", "solved (size >= 1)",
                            "mean minimum size (achievable cards, size 0 included)", "mean selectable units (achievable cards)",
                            "evidenced share by dimension or group (N_u / solved)"};
                    List<List<String>> rows = new ArrayList<>();
                    for (int i = 0; i < names.length; i++) {
                        List<String> row = new ArrayList<>(List.of(names[i]));
                        for (String k : keys) {
                            int[] a = agg.get(k);
                            row.add(switch (i) {
                                case 0, 1, 2, 3, 4, 5 -> String.valueOf(a[i]);
                                case 6 -> a[2] == 0 ? "n/a" : fmt((double) a[6] / a[2]);
                                case 7 -> a[2] == 0 ? "n/a" : fmt((double) a[7] / a[2]);
                                default -> String.join("; ", share.getOrDefault(k, List.of()));
                            });
                        }
                        rows.add(row);
                    }
                    Map<String, Object> b = Csv.json(arm + " / " + target + " / " + rule, header, rows);
                    b.put("arm", arm); b.put("target", target); b.put("rule", rule);
                    blocks.add(b);
                }
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("label", "Not comparable across columns: each model has its own eligible cards, units and scale.");
        m.put("source", "java/output/mse_cards.csv, mse_counts.csv, mse_rates.csv");
        m.put("notes", List.of("Guide-based: evidence only and assumption inclusive are identical by construction (run once).",
                "Evidenced share = cards on which the unit is selectable / solved cards (same definition as graph d)."));
        m.put("blocks", blocks);
        return m;
    }

    static String fmt(double d) {
        if (d == Math.rint(d)) return Long.toString((long) d);
        return String.format(Locale.ROOT, "%.4f", d).replaceAll("0+$", "");
    }

    // ------------------------------------------------------------------ unknown-rule swap

    record Base(int low, int high, String decision, String gap, int rank) { }

    record Swap(Map<String, Map<String, Base>> byRun) { }

    Swap swap(SavedRuns.Run run) {
        if (!run.hasSwap()) throw new NoSuchElementException("run " + run.id() + " has no unknown-rule swap outputs (runs 1 and 2)");
        String ck = "swap|" + run.swap() + "|" + run.swap().values().stream().map(p -> mtime(p.resolve("v3_baseline.csv"))).toList();
        return (Swap) cache.computeIfAbsent(ck, k -> loadSwap(run.swap()));
    }

    private static Swap loadSwap(Map<String, Path> dirs) {
        Map<String, Map<String, Base>> byRun = new TreeMap<>();
        for (Map.Entry<String, Path> e : dirs.entrySet()) {
            Path d = e.getValue();
            Map<String, Integer> pos = new HashMap<>();
            Csv.Table q = Csv.read(d.resolve("baseline_queues.csv"));
            for (List<String> r : q.rows()) pos.put(q.get(r, "model") + "|" + q.get(r, "arm") + "|" + q.get(r, "scenarioId"), Integer.parseInt(q.get(r, "position")));
            Map<String, Base> m = new HashMap<>();
            Csv.Table v3 = Csv.read(d.resolve("v3_baseline.csv"));
            for (List<String> r : v3.rows()) {
                String k = "v3|" + v3.get(r, "arm") + "|" + v3.get(r, "scenarioId");
                m.put(k, new Base(V3_LEVELS.indexOf(v3.get(r, "riskLow")), V3_LEVELS.indexOf(v3.get(r, "riskHigh")), v3.get(r, "decision"),
                        v3.get(r, "evidenceGap"), pos.getOrDefault(k, -1)));
            }
            Csv.Table wa = Csv.read(d.resolve("weighted_average_baseline.csv"));
            for (List<String> r : wa.rows()) {
                if (!wa.get(r, "weights").equals("equal-dimension")) continue;
                String k = "weighted-average|" + wa.get(r, "arm") + "|" + wa.get(r, "scenarioId");
                m.put(k, new Base(Integer.parseInt(wa.get(r, "lowLevel")), Integer.parseInt(wa.get(r, "highLevel")), wa.get(r, "decision"),
                        wa.get(r, "evidenceGap"), pos.getOrDefault(k, -1)));
            }
            Csv.Table nh = Csv.read(d.resolve("nhimg_baseline.csv"));
            String first = nh.rows().isEmpty() ? "" : nh.get(nh.rows().getFirst(), "configuration");
            for (List<String> r : nh.rows()) {
                if (!nh.get(r, "configuration").equals(first)) continue; // swap runs list only the configuration used in the run
                String k = "nhimg-based|cards|" + nh.get(r, "cardId");
                m.put(k, new Base(NHIMG_LEVELS.indexOf(nh.get(r, "levelLow")), NHIMG_LEVELS.indexOf(nh.get(r, "levelHigh")), nh.get(r, "decision"),
                        nh.get(r, "evidenceGap"), pos.getOrDefault("nhimg-based|cards (first-pass)|" + nh.get(r, "cardId"), -1)));
            }
            Csv.Table b3 = Csv.read(d.resolve("b3_worst_case.csv"));
            for (List<String> r : b3.rows()) {
                if (!b3.get(r, "variant").equals("B3")) continue;
                int lv = Integer.parseInt(b3.get(r, "level"));
                m.put("B3-worst-case|" + b3.get(r, "arm") + "|" + b3.get(r, "scenarioId"), new Base(lv, lv, b3.get(r, "decision"), "NA", -1));
            }
            Csv.Table b1 = Csv.read(d.resolve("b1_privilege_only.csv"));
            for (List<String> r : b1.rows())
                m.put("B1-privilege-only|" + b1.get(r, "arm") + "|" + b1.get(r, "scenarioId"), new Base(Integer.parseInt(b1.get(r, "lowLevel")),
                        Integer.parseInt(b1.get(r, "highLevel")), b1.get(r, "decision"), b1.get(r, "evidenceGap"), -1));
            m.put("__nhimgConfig", new Base(0, 0, first, "", -1));
            byRun.put(e.getKey(), m);
        }
        return new Swap(byRun);
    }

    /** Which saved run supplies "before" and "after" for each model, by swap variant. */
    static String[] swapSources(String model, String variant) {
        boolean run3 = "run3".equals(variant);
        return switch (model) {
            case "v3" -> new String[]{"run2", run3 ? "run3" : "run1", "T"};
            case "nhimg-based" -> new String[]{"run1", run3 ? "run3" : "run2", "T"};
            case "weighted-average" -> new String[]{"run1", "run1", "not applied (ruling A3: already uses v3's rule)"};
            case "B3-worst-case" -> new String[]{"run1", "run1", "NO (reads the high vector only; the swap raises only the low vector)"};
            case "B1-privilege-only" -> new String[]{"run1", null, "NA (no likelihood)"};
            default -> new String[]{null, null, "NA (no likelihood level; an analogue would be a new v2 rule)"};
        };
    }

    Map<String, Object> swapGrid(SavedRuns.Run run, String arm, String variant) {
        Swap s = swap(run);
        if ("run3".equals(variant) && !s.byRun().containsKey("run3")) throw new NoSuchElementException("run 3 (N-S3 pairing) not in this folder");
        List<Map<String, Object>> cards = new ArrayList<>();
        for (String sid : GraphData.CARDS) {
            List<Map<String, Object>> cells = new ArrayList<>();
            for (String m : MODEL_KEYS) {
                String[] src = swapSources(m, variant);
                String k = m + "|" + armFor(m, arm) + "|" + sid;
                Map<String, Object> cell = new LinkedHashMap<>();
                cell.put("model", m);
                cell.put("status", src[2]);
                Base b = src[0] == null ? null : s.byRun().get(src[0]).get(k);
                if (b == null) { cell.put("state", "none"); cell.put("reason", src[2]); cells.add(cell); continue; }
                cell.put("before", side(m, b.low(), b.high(), b.decision(), b.gap(), b.rank()));
                if (src[1] == null) { cell.put("state", "none"); cell.put("reason", src[2]); cells.add(cell); continue; }
                Base a = s.byRun().get(src[1]).get(k);
                cell.put("state", "row");
                cell.put("after", side(m, a.low(), a.high(), a.decision(), a.gap(), a.rank()));
                cell.put("changed", !a.decision().equals(b.decision()));
                cell.put("direction", Integer.signum(DECISIONS.indexOf(a.decision()) - DECISIONS.indexOf(b.decision())));
                cell.put("cell", "before: " + src[0] + ", after: " + src[1]);
                cells.add(cell);
            }
            Map<String, Object> c = new LinkedHashMap<>();
            c.put("id", sid);
            c.put("cells", cells);
            cards.add(c);
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("run", run.id());
        out.put("arm", arm);
        out.put("key", "swap|" + ("run3".equals(variant) ? "run3" : "run12"));
        out.put("cards", cards);
        out.put("models", MODELS);
        out.put("note", "Unknown-rule swap (appendix-only sensitivity). v3: default (run 2) vs NHIMG-style unknown floor (run 1"
                + ("run3".equals(variant) ? "; run 3 identical setting" : "") + "). Guide-based: primary (run 1) vs "
                + ("run3".equals(variant) ? "N-S3 (run 3)" : "unknown low 0 = N-S2 (run 2)") + ". Read from the swap runs' baseline files.");
        return out;
    }

    /** Swap change counts per model and arm (n = 30 cards), the "rule swap" row of the summary. */
    Map<String, Object> swapTable(SavedRuns.Run run, String variant) {
        Swap s = swap(run);
        List<String> header = List.of("model", "modelDisplay", "arm", "variant", "status", "n", "decisionChanged", "decisionChangedRate", "up",
                "down", "gapOpened", "gapClosed", "lowLevelChanged", "highLevelChanged", "meanRankDisplacement");
        List<List<String>> rows = new ArrayList<>();
        for (String arm : List.of("arm2", "arm1")) {
            for (String m : MODEL_KEYS) {
                if (m.equals("nhimg-based") && arm.equals("arm1")) continue;
                String[] src = swapSources(m, variant);
                String a = m.equals("nhimg-based") ? "cards (arm-free)" : arm;
                if (src[0] == null || src[1] == null) {
                    rows.add(List.of(m, display(m), a, variant, src[2], "0", "", "", "", "", "", "", "", "", ""));
                    continue;
                }
                int n = 0, ch = 0, up = 0, dn = 0, go = 0, gc = 0, lo = 0, hi = 0;
                long disp = 0;
                boolean ranks = true;
                for (String sid : GraphData.CARDS) {
                    String k = m + "|" + armFor(m, arm) + "|" + sid;
                    Base b = s.byRun().get(src[0]).get(k), af = s.byRun().get(src[1]).get(k);
                    if (b == null || af == null) continue;
                    n++;
                    int d = Integer.signum(DECISIONS.indexOf(af.decision()) - DECISIONS.indexOf(b.decision()));
                    if (d != 0) ch++;
                    if (d > 0) up++;
                    if (d < 0) dn++;
                    if (b.gap().equals("false") && af.gap().equals("true")) go++;
                    if (b.gap().equals("true") && af.gap().equals("false")) gc++;
                    if (b.low() != af.low()) lo++;
                    if (b.high() != af.high()) hi++;
                    if (b.rank() < 0 || af.rank() < 0) ranks = false; else disp += Math.abs(af.rank() - b.rank());
                }
                boolean gapsNa = m.equals("B3-worst-case");
                rows.add(List.of(m, display(m), a, variant, src[2], String.valueOf(n), String.valueOf(ch), n == 0 ? "" : fmt((double) ch / n),
                        String.valueOf(up), String.valueOf(dn), gapsNa ? "NA" : String.valueOf(go), gapsNa ? "NA" : String.valueOf(gc),
                        String.valueOf(lo), String.valueOf(hi), ranks && n > 0 ? fmt((double) disp / n) : "not recorded"));
            }
        }
        Map<String, Object> out = Csv.json("unknown_rule_swap_baseline_changes", header, rows);
        out.put("source", "swap runs' v3_baseline.csv, nhimg_baseline.csv, weighted_average_baseline.csv, b1/b3 files and baseline_queues.csv");
        out.put("notes", List.of("Appendix-only sensitivity: the swap changes a rule, so the unit is the card (n = 30 per arm).",
                "Status: T = the swap acts on the model; not applied / NO / NA as in swap_status.csv of the coverage run."));
        return out;
    }
}
