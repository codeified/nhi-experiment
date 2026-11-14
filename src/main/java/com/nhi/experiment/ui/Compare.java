package com.nhi.experiment.ui;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * Differences between two saved runs, table by table, matched on key columns. Reads saved files only. Graph tables come
 * from the run's saved graph_data/ files, or are computed with {@link GraphData} from its coverage outputs.
 */
@Component
@ConditionalOnProperty(name = "nhi.ui.enabled", havingValue = "true")
class Compare {

    static final int MAX_LISTED = 300;

    /** Coverage output tables and their key columns. */
    static final LinkedHashMap<String, List<String>> COVERAGE_TABLES = new LinkedHashMap<>();
    static final LinkedHashMap<String, List<String>> GRAPH_TABLES = new LinkedHashMap<>();
    static {
        COVERAGE_TABLES.put("decision_distribution_all_models.csv", List.of("model", "configuration", "arm"));
        COVERAGE_TABLES.put("perturbation_summary.csv", List.of("model", "arm", "family", "unit"));
        COVERAGE_TABLES.put("perturbation_fleet.csv", List.of("model", "arm", "family", "unit"));
        COVERAGE_TABLES.put("mse_counts.csv", List.of("model", "arm", "target", "rule"));
        COVERAGE_TABLES.put("v2_baseline.csv", List.of("configuration", "arm", "scenarioId"));
        GRAPH_TABLES.put(GraphData.A, List.of("model", "arm", "perturbation", "scope"));
        GRAPH_TABLES.put(GraphData.B, List.of("model", "arm"));
        GRAPH_TABLES.put(GraphData.C, List.of("model", "arm", "perturbation"));
        GRAPH_TABLES.put(GraphData.D_COUNTS, List.of("model", "arm", "target", "rule"));
        GRAPH_TABLES.put(GraphData.D_UNIT, List.of("model", "arm", "target", "rule", "unit"));
        GRAPH_TABLES.put(GraphData.E, List.of("model", "arm", "card_set", "dimension_removed"));
    }

    private final Views views;

    Compare(Views views) { this.views = views; }

    Map<String, Object> compare(SavedRuns.Run a, SavedRuns.Run b) {
        List<Map<String, Object>> tables = new ArrayList<>();
        for (Map.Entry<String, List<String>> e : COVERAGE_TABLES.entrySet()) {
            Csv.Table ta = a.coverage() == null ? null : readIf(a.coverage().resolve(e.getKey()));
            Csv.Table tb = b.coverage() == null ? null : readIf(b.coverage().resolve(e.getKey()));
            tables.add(diff(e.getKey(), e.getValue(), ta, tb));
        }
        Map<String, Csv.Table> ga = views.graphs(a), gb = views.graphs(b);
        for (Map.Entry<String, List<String>> e : GRAPH_TABLES.entrySet())
            tables.add(diff("graph: " + e.getKey(), e.getValue(), ga.get(e.getKey()), gb.get(e.getKey())));
        Csv.Table sa = a.hasSwap() ? swap(a) : null, sb = b.hasSwap() ? swap(b) : null;
        tables.add(diff("unknown-rule swap: baseline changes (runs 1 and 2)", List.of("model", "arm"), sa, sb));
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("a", a.id());
        out.put("b", b.id());
        out.put("tables", tables);
        out.put("note", "Rows are matched on the key columns; a changed row lists the columns that differ. Only saved files are read.");
        return out;
    }

    private Csv.Table swap(SavedRuns.Run r) {
        Map<String, Object> t = views.swapTable(r, "run12");
        @SuppressWarnings("unchecked") List<String> h = (List<String>) t.get("header");
        @SuppressWarnings("unchecked") List<List<String>> rows = (List<List<String>>) t.get("rows");
        return new Csv.Table(h, rows);
    }

    static Csv.Table readIf(Path p) { return Files.isRegularFile(p) ? Csv.read(p) : null; }

    static Map<String, Object> diff(String name, List<String> keys, Csv.Table a, Csv.Table b) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("table", name);
        m.put("keyColumns", keys);
        if (a == null || b == null) {
            m.put("status", a == null && b == null ? "not in either run" : a == null ? "only in B" : "only in A");
            return m;
        }
        if (!a.header().equals(b.header())) {
            m.put("status", "columns differ");
            m.put("headerA", a.header());
            m.put("headerB", b.header());
        }
        List<String> header = a.header();
        Map<List<String>, List<String>> ia = index(a, keys), ib = index(b, keys);
        List<Map<String, Object>> changed = new ArrayList<>();
        List<List<String>> onlyA = new ArrayList<>(), onlyB = new ArrayList<>();
        int same = 0, changedCount = 0;
        for (Map.Entry<List<String>, List<String>> e : ia.entrySet()) {
            List<String> rb = ib.get(e.getKey());
            if (rb == null) { if (onlyA.size() < MAX_LISTED) onlyA.add(e.getValue()); continue; }
            List<String> cols = new ArrayList<>();
            for (String h : header) {
                if (!b.has(h)) continue;
                String va = e.getValue().get(a.col(h)), vb = rb.get(b.col(h));
                if (!va.equals(vb)) cols.add(h);
            }
            if (cols.isEmpty()) { same++; continue; }
            changedCount++;
            if (changed.size() < MAX_LISTED) {
                Map<String, Object> c = new LinkedHashMap<>();
                c.put("key", e.getKey());
                c.put("columns", cols);
                List<String> va = new ArrayList<>(), vb = new ArrayList<>();
                for (String h : cols) { va.add(e.getValue().get(a.col(h))); vb.add(rb.get(b.col(h))); }
                c.put("a", va);
                c.put("b", vb);
                changed.add(c);
            }
        }
        int onlyBCount = 0;
        for (Map.Entry<List<String>, List<String>> e : ib.entrySet())
            if (!ia.containsKey(e.getKey())) { onlyBCount++; if (onlyB.size() < MAX_LISTED) onlyB.add(e.getValue()); }
        int onlyACount = (int) ia.keySet().stream().filter(k -> !ib.containsKey(k)).count();
        m.putIfAbsent("status", changedCount == 0 && onlyACount == 0 && onlyBCount == 0 ? "identical" : "different");
        m.put("header", header);
        m.put("identicalRows", same);
        m.put("changedRows", changedCount);
        m.put("onlyInA", onlyACount);
        m.put("onlyInB", onlyBCount);
        m.put("changed", changed);
        m.put("onlyARows", onlyA);
        m.put("onlyBRows", onlyB);
        m.put("listedLimit", MAX_LISTED);
        return m;
    }

    private static Map<List<String>, List<String>> index(Csv.Table t, List<String> keys) {
        Map<List<String>, List<String>> m = new LinkedHashMap<>();
        Map<List<String>, Integer> seen = new HashMap<>();
        for (List<String> r : t.rows()) {
            List<String> k = new ArrayList<>();
            for (String c : keys) k.add(t.has(c) ? r.get(t.col(c)) : "");
            int n = seen.merge(k, 1, Integer::sum);
            if (n > 1) k.add("#" + n); // keep duplicate keys apart (e.g. descriptive variants)
            m.put(k, r);
        }
        return m;
    }
}
