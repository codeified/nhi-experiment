package com.nhi.experiment.ui;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * Graph data a-e with the same definitions as {@code results/2026-11-14-pattern-tables-and-graphs/scripts/make_pattern_tables.py}
 * (section "graph data"), computed from the saved CSV outputs of a coverage-completion run. Reporting only: nothing here
 * runs or changes a model. The written files reproduce the Python files byte for byte (CRLF, Python float formatting);
 * {@code GraphDataPortTest} checks this on the recorded coverage-completion run.
 *
 * <p>Graph c here is the rank-movement table only (the fleet queue-stability table of that run is taken from its
 * pattern-class step and is not recomputed).
 */
final class GraphData {

    static final List<String> FOUR = List.of("v3", "weighted-average", "v2", "nhimg-based");
    static final List<String> REFS = List.of("B1-privilege-only", "B3-worst-case");
    static final List<String> GM = List.of("v3", "weighted-average", "v2", "nhimg-based", "B1-privilege-only", "B3-worst-case");
    static final List<String> DIMS = List.of("D1", "D2", "D3", "D4", "D5", "D6");
    static final List<String> CARDS;
    static {
        List<String> c = new ArrayList<>();
        for (int i = 1; i <= 30; i++) c.add(String.format(Locale.ROOT, "S%02d", i));
        CARDS = List.copyOf(c);
    }
    static final Map<String, String> DISPLAY = Map.of("v3", "v3", "weighted-average", "weighted average", "v2", "v2",
            "nhimg-based", "guide-based", "B1-privilege-only", "privilege only (reference)", "B3-worst-case", "worst case (reference)");
    static final String[][] TYPES = {{"dimension missing (F2)", "F2"}, {"signal missing (F1)", "F1"}, {"degraded (F4a)", "F4a"},
            {"wrong value (F4b)", "F4b"}, {"assumed-normal to unknown (F3a)", "F3a"}};
    static final Map<String, String> NHIMG_FAMILY = Map.of("F1", "F1-N", "F2", "F2-N", "F3a", "F3-N-a", "F3-dim", "F3-dim-N",
            "F4a", "F4-N-a", "F4b", "F4-N-b", "F4-dim", "F4-dim-N", "F2-fleet", "F2-fleet-N");

    static final String A = "graph_a_change_rate_by_perturbation.csv";
    static final String B = "graph_b_decision_distribution.csv";
    static final String C = "graph_c_rank_movement_by_perturbation.csv";
    static final String D_UNIT = "graph_d_minimum_evidence_by_unit.csv";
    static final String D_COUNTS = "graph_d_eligible_counts.csv";
    static final String E = "graph_e_dimension_removal_by_direction.csv";
    static final List<String> FILES = List.of(A, B, C, D_UNIT, D_COUNTS, E);

    record Graph(String file, List<String> header, List<List<Object>> rows) {
        String csv() { return Csv.pyCsv(header, rows); }
    }

    private record TRow(String sid, String unit, boolean chg, int ddir, int disp, boolean top10) { }

    private GraphData() { }

    static String fam(String model, String key) { return model.equals("nhimg-based") ? NHIMG_FAMILY.get(key) : key; }

    static String armKey(String model, String arm) { return model.equals("nhimg-based") ? "cards" : arm; }

    /** Computes graphs a, b, c (rank movement), d (both files) and e from a coverage-completion output directory. */
    static List<Graph> compute(Path out) {
        Csv.Table runs = Csv.read(out.resolve("perturbation_runs.csv"));
        Map<List<String>, List<TRow>> idx = new HashMap<>();
        int cm = runs.col("model"), ca = runs.col("arm"), cf = runs.col("family"), cu = runs.col("unit"), cs = runs.col("scenarioId"),
                cst = runs.col("status"), cdc = runs.col("decisionChanged"), cdd = runs.col("decisionDirection"),
                cdisp = runs.col("rankDisplacement"), ctb = runs.col("top10Before"), cta = runs.col("top10After");
        for (List<String> r : runs.rows()) {
            if (!r.get(cst).equals("T")) continue;
            idx.computeIfAbsent(List.of(r.get(cm), r.get(ca), r.get(cf)), k -> new ArrayList<>())
                    .add(new TRow(r.get(cs), r.get(cu), r.get(cdc).equals("true"), Integer.parseInt(r.get(cdd)),
                            Integer.parseInt(r.get(cdisp)), !r.get(ctb).equals(r.get(cta))));
        }
        java.util.function.BiFunction<String, String[], List<TRow>> rows = (m, ak) ->
                idx.getOrDefault(List.of(m, armKey(m, ak[0]), fam(m, ak[1])), List.of());

        List<Graph> out2 = new ArrayList<>();

        // (a)
        Map<String, List<String>> common = new HashMap<>();
        for (String arm : List.of("arm2", "arm1")) {
            Set<String> s = new TreeSet<>(CARDS);
            for (String m : List.of("v3", "weighted-average", "v2")) {
                List<TRow> rs = rows.apply(m, new String[]{arm, "F2"});
                for (String d : DIMS) {
                    Set<String> sd = new HashSet<>();
                    for (TRow r : rs) if (r.unit().equals(d)) sd.add(r.sid());
                    s.retainAll(sd);
                }
            }
            common.put(arm, new ArrayList<>(s));
        }
        List<List<Object>> ga = new ArrayList<>();
        for (String arm : List.of("arm2", "arm1")) {
            for (String m : GM) {
                if (m.equals("nhimg-based") && arm.equals("arm1")) continue;
                for (String[] t : TYPES) {
                    List<TRow> all = rows.apply(m, new String[]{arm, t[1]});
                    List<TRow> sub = all.stream().filter(r -> common.get(arm).contains(r.sid())).toList();
                    String[] scopes = {"all tested rows", "common card set (" + common.get(arm).size() + " cards)"};
                    List<List<TRow>> sets = List.of(all, sub);
                    for (int i = 0; i < 2; i++) {
                        int[] c = counts(sets.get(i));
                        String note = "";
                        if (m.equals("nhimg-based") && t[1].equals("F3a")) note = "reverse operation (unknown to low value), not the same direction as the others";
                        if (REFS.contains(m)) note = "reference row, not in class count";
                        ga.add(row(DISPLAY.get(m), m.equals("nhimg-based") ? "cards (arm-free)" : arm, t[0], scopes[i], c[0], c[1],
                                div(c[1], c[0]), c[2], c[3], div(c[2], c[0]), div(c[3], c[0]), note));
                    }
                }
            }
        }
        out2.add(new Graph(A, List.of("model", "arm", "perturbation", "scope", "n_tested", "changed", "rate", "up_to_higher_decision",
                "down_to_lower_decision", "rate_up", "rate_down", "note"), ga));

        // (b)
        Csv.Table dist = Csv.read(out.resolve("decision_distribution_all_models.csv"));
        List<List<Object>> gb = new ArrayList<>();
        for (List<String> r : dist.rows()) {
            String m = dist.get(r, "model");
            if (m.equals("v2-X2-sensitivity") || m.equals("v2-Dc-native-policy")) continue;
            int tot = Integer.parseInt(dist.get(r, "scenarios"));
            int[] v = new int[5];
            String[] ks = {"LOW", "MONITOR_REMEDIATE", "INVESTIGATE", "HIGH", "CRITICAL"};
            for (int i = 0; i < 5; i++) v[i] = Integer.parseInt(dist.get(r, ks[i]));
            gb.add(row(DISPLAY.getOrDefault(m, m), dist.get(r, "arm"), v[0], v[1], v[2], v[3], v[4], v[3] + v[4], (double) (v[3] + v[4]) / tot,
                    dist.get(r, "evidenceGaps"), tot, m.equals("nhimg-based") ? "arm-free card codes" : ""));
        }
        out2.add(new Graph(B, List.of("model", "arm", "LOW", "MONITOR_REMEDIATE", "INVESTIGATE", "HIGH", "CRITICAL", "high_or_critical",
                "share_high_or_critical", "evidence_gaps", "cards", "note"), gb));

        // (c) rank movement
        List<List<Object>> gc = new ArrayList<>();
        for (String arm : List.of("arm2", "arm1")) {
            for (String m : GM) {
                if (m.equals("nhimg-based") && arm.equals("arm1")) continue;
                for (String[] t : TYPES) {
                    List<TRow> rs = rows.apply(m, new String[]{arm, t[1]});
                    int n = rs.size();
                    if (n == 0) continue;
                    long disp = 0, any = 0, top = 0;
                    for (TRow r : rs) { disp += r.disp(); if (r.disp() > 0) any++; if (r.top10()) top++; }
                    gc.add(row(DISPLAY.get(m), m.equals("nhimg-based") ? "cards (arm-free)" : arm, t[0], n, (double) disp / n,
                            (double) any / n, (double) top / n, "rank key and ties differ by model: sizes not comparable across models"));
                }
            }
        }
        out2.add(new Graph(C, List.of("model", "arm", "perturbation", "n_tested", "mean_rank_displacement", "share_any_rank_move",
                "share_top10_membership_changed", "note"), gc));

        // (d)
        Csv.Table counts = Csv.read(out.resolve("mse_counts.csv"));
        LinkedHashMap<List<String>, List<String>> countRows = new LinkedHashMap<>();
        for (List<String> r : counts.rows())
            countRows.put(List.of(counts.get(r, "model"), counts.get(r, "arm"), counts.get(r, "target"), counts.get(r, "rule")), r);
        Csv.Table rates = Csv.read(out.resolve("mse_rates.csv"));
        List<List<Object>> gd = new ArrayList<>();
        for (List<String> r : rates.rows()) {
            String level = rates.get(r, "level"), m = rates.get(r, "model");
            if (!level.equals("dimension") && !level.equals("nhimg-unit")) continue;
            if (!GM.contains(m)) continue;
            List<String> c = countRows.get(List.of(m, rates.get(r, "arm"), rates.get(r, "target"), rates.get(r, "rule")));
            int solved = Integer.parseInt(counts.get(c, "solved"));
            int n = Integer.parseInt(rates.get(r, "N"));
            gd.add(row(DISPLAY.get(m), rates.get(r, "arm"), rates.get(r, "target"), rates.get(r, "rule"), rates.get(r, "unit"),
                    Integer.parseInt(counts.get(c, "cards")), Integer.parseInt(counts.get(c, "eligible")), solved, counts.get(c, "trivial"),
                    counts.get(c, "notAchievable"), n, solved == 0 ? null : (double) n / solved, Integer.parseInt(rates.get(r, "essential")),
                    rates.get(r, "essentialRate"), Integer.parseInt(rates.get(r, "appearing")), rates.get(r, "appearingRate"),
                    rates.get(r, "essentialCiLow"), rates.get(r, "essentialCiHigh"), rates.get(r, "zeroEvidenceCards"),
                    (REFS.contains(m) ? "reference row" : "") + (n < 8 ? "; N<8: counts only" : "")));
        }
        out2.add(new Graph(D_UNIT, List.of("model", "arm", "target", "rule", "unit", "cards", "eligible_no_gap", "solved_nontrivial", "trivial",
                "not_achievable", "N_unit_evidenced", "evidenced_share", "essential", "essential_rate", "appearing", "appearing_rate", "ci_low",
                "ci_high", "zero_evidence_cards", "note"), gd));
        List<List<Object>> ge = new ArrayList<>();
        countRows.forEach((k, c) -> {
            if (!GM.contains(k.get(0))) return;
            ge.add(row(DISPLAY.get(k.get(0)), k.get(1), k.get(2), k.get(3), Integer.parseInt(counts.get(c, "cards")),
                    Integer.parseInt(counts.get(c, "eligible")), Integer.parseInt(counts.get(c, "ineligibleGap")), counts.get(c, "trivial"),
                    counts.get(c, "notAchievable"), counts.get(c, "solved"), counts.get(c, "minSizeMedian")));
        });
        out2.add(new Graph(D_COUNTS, List.of("model", "arm", "target", "rule", "cards", "eligible_no_gap", "ineligible_gap", "trivial",
                "not_achievable", "solved_nontrivial", "min_size_median"), ge));

        // (e)
        List<List<Object>> gee = new ArrayList<>();
        for (String arm : List.of("arm2", "arm1")) {
            Map<String, Set<String>> own = new HashMap<>();
            for (String m : GM) {
                if (m.equals("nhimg-based") && arm.equals("arm1")) continue;
                List<TRow> rs = rows.apply(m, new String[]{arm, "F2"});
                Set<String> s = null;
                boolean allNonEmpty = true;
                for (String d : DIMS) {
                    Set<String> sd = new HashSet<>();
                    for (TRow r : rs) if (r.unit().equals(d)) sd.add(r.sid());
                    if (sd.isEmpty()) allNonEmpty = false;
                    if (s == null) s = sd; else s.retainAll(sd);
                }
                own.put(m, allNonEmpty ? s : Set.of());
            }
            Set<String> four = new HashSet<>(common.get(arm));
            for (String m : GM) {
                if (m.equals("nhimg-based") && arm.equals("arm1")) continue;
                String[] names = {"own-model card set (all six dimensions tested)",
                        "common card set (v3, weighted average and v2 all tested on every dimension)"};
                List<Set<String>> sets = List.of(own.get(m), four);
                for (int i = 0; i < 2; i++) {
                    Set<String> cardSet = sets.get(i);
                    for (String d : DIMS) {
                        List<TRow> rs = rows.apply(m, new String[]{arm, "F2"}).stream().filter(r -> r.unit().equals(d) && cardSet.contains(r.sid())).toList();
                        int[] c = counts(rs);
                        gee.add(row(DISPLAY.get(m), m.equals("nhimg-based") ? "cards (arm-free)" : arm, names[i], cardSet.size(), d, c[0], c[1],
                                div(c[1], c[0]), c[2], c[3], REFS.contains(m) ? "reference row" : ""));
                    }
                }
            }
        }
        out2.add(new Graph(E, List.of("model", "arm", "card_set", "cards_in_set", "dimension_removed", "n_tested", "changed", "rate",
                "up_to_higher_decision", "down_to_lower_decision", "note"), gee));
        return out2;
    }

    /** Writes the computed graph files into {@code dir} (UI-run derived outputs). */
    static List<Path> write(List<Graph> graphs, Path dir) {
        List<Path> written = new ArrayList<>();
        try {
            Files.createDirectories(dir);
            for (Graph g : graphs) {
                Path p = dir.resolve(g.file());
                Files.writeString(p, g.csv(), StandardCharsets.UTF_8);
                written.add(p);
            }
        } catch (java.io.IOException e) {
            throw new IllegalStateException("cannot write graph data to " + dir, e);
        }
        return written;
    }

    private static int[] counts(List<TRow> rs) {
        int ch = 0, up = 0, dn = 0;
        for (TRow r : rs) { if (r.chg()) ch++; if (r.ddir() > 0) up++; if (r.ddir() < 0) dn++; }
        return new int[]{rs.size(), ch, up, dn};
    }

    private static Double div(int a, int b) { return b == 0 ? null : (double) a / b; }

    private static List<Object> row(Object... v) { return new ArrayList<>(Arrays.asList(v)); }
}
