package com.nhi.experiment.ui;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Finds saved run folders under {@code results/} that the UI can show, read-only. A folder is listed when it holds
 * coverage-completion outputs ({@code java/output/perturbation_runs.csv} with a status column), unknown-rule swap outputs
 * ({@code run1-* / run2-* / run3-*} folders with {@code java/output/v3_baseline.csv}, directly or under {@code swap/}),
 * or pattern-table graph data ({@code graph_data/}). Folders whose name mentions expert data are never listed or opened,
 * so no participant information can reach the page.
 */
@Component
@ConditionalOnProperty(name = "nhi.ui.enabled", havingValue = "true")
class SavedRuns {

    static final Pattern ID = Pattern.compile("[0-9A-Za-z][0-9A-Za-z._-]{0,120}");

    private final UiPaths paths;
    private final ObjectMapper json = new ObjectMapper();

    SavedRuns(UiPaths paths) { this.paths = paths; }

    /** What one saved folder contains. Paths are absolute; any may be null. */
    record Run(String id, Path dir, Path coverage, Map<String, Path> swap, Path graphData, Path tables, JsonNode record) {
        boolean hasCoverage() { return coverage != null; }
        boolean hasSwap() { return swap.containsKey("run1") && swap.containsKey("run2"); }
        boolean hasGraphs() { return coverage != null || graphData != null; }
        boolean uiRun() { return id.contains("-ui-"); }
    }

    List<Run> list() {
        List<Run> out = new ArrayList<>();
        Path root = paths.results();
        if (!Files.isDirectory(root)) return out;
        try (Stream<Path> s = Files.list(root)) {
            for (Path d : s.sorted().toList()) {
                String id = d.getFileName().toString();
                if (!Files.isDirectory(d) || !ID.matcher(id).matches() || excluded(id)) continue;
                Run r = inspect(id, d);
                if (r.hasCoverage() || r.hasSwap() || r.graphData() != null || r.uiRun()) out.add(r);
            }
        } catch (IOException e) {
            throw new IllegalStateException("cannot list " + root, e);
        }
        return out;
    }

    Run get(String id) {
        if (id == null || !ID.matcher(id).matches() || excluded(id)) throw new NoSuchElementException("unknown run " + id);
        Path d = paths.results().resolve(id).normalize();
        if (!d.startsWith(paths.results()) || !Files.isDirectory(d)) throw new NoSuchElementException("unknown run " + id);
        return inspect(id, d);
    }

    /** Expert-agreement folders hold rating data; this version of the UI does not show it at all. */
    static boolean excluded(String id) {
        String l = id.toLowerCase(Locale.ROOT);
        return l.contains("expert") || l.contains("calibration") || l.contains("rating");
    }

    private Run inspect(String id, Path d) {
        Path cov = d.resolve("java").resolve("output");
        Path coverage = null;
        Path pr = cov.resolve("perturbation_runs.csv");
        if (Files.isRegularFile(pr) && firstLine(pr).contains(",status,")) coverage = cov;
        Map<String, Path> swap = new TreeMap<>();
        for (Path base : List.of(d, d.resolve("swap"))) {
            if (!Files.isDirectory(base)) continue;
            try (Stream<Path> s = Files.list(base)) {
                for (Path sub : s.sorted().toList()) {
                    String n = sub.getFileName().toString();
                    Path o = sub.resolve("java").resolve("output");
                    if (n.matches("run[123]-.*") && Files.isRegularFile(o.resolve("v3_baseline.csv"))) swap.putIfAbsent(n.substring(0, 4), o);
                }
            } catch (IOException e) {
                throw new IllegalStateException("cannot list " + base, e);
            }
        }
        Path gd = d.resolve("graph_data");
        Path graphData = Files.isDirectory(gd) && Files.isRegularFile(gd.resolve(GraphData.A)) ? gd : null;
        Path tb = d.resolve("tables");
        Path tables = Files.isDirectory(tb) ? tb : null;
        JsonNode rec = null;
        Path rj = d.resolve("run.json");
        if (Files.isRegularFile(rj)) {
            try { rec = json.readTree(rj.toFile()); } catch (IOException e) { rec = null; }
        }
        return new Run(id, d, coverage, swap, graphData, tables, rec);
    }

    private static String firstLine(Path p) {
        try (var r = Files.newBufferedReader(p)) {
            String l = r.readLine();
            return l == null ? "" : l;
        } catch (IOException e) {
            return "";
        }
    }

    /** The run's own wording decides; with no wording the conservative label is used. */
    static String exploratoryLabel(String status) {
        if (status.contains("EXPLORATORY") || status.startsWith("Exploratory")) return "Exploratory";
        if (status.toLowerCase(Locale.ROOT).contains("exploratory")) return "Exploratory where the run record says so (see its status text)";
        return "Exploratory status not stated in the run record (see its status text)";
    }

    /** Summary for the run list. */
    Map<String, Object> describe(Run r) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", r.id());
        m.put("uiRun", r.uiRun());
        m.put("coverage", r.hasCoverage());
        m.put("swap", r.hasSwap());
        m.put("swapRuns", new ArrayList<>(r.swap().keySet()));
        m.put("graphs", r.hasGraphs());
        m.put("graphSource", r.coverage() != null ? "computed by the UI from java/output (port of the pattern-tables graph definitions a-e)"
                : r.graphData() != null ? "saved graph_data/ files" : null);
        m.put("patternTables", r.tables() != null);
        String status = r.record() != null && r.record().hasNonNull("status") ? r.record().get("status").asText() : "";
        String state = r.record() != null && r.record().hasNonNull("state") ? r.record().get("state").asText() : (r.record() != null ? "recorded" : "no run.json");
        m.put("state", state);
        m.put("statusText", status);
        m.put("exploratoryLabel", exploratoryLabel(status));
        if (r.record() != null && r.record().has("configuration")) m.put("configuration", r.record().get("configuration"));
        return m;
    }
}
