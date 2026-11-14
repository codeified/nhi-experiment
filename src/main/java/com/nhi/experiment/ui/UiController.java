package com.nhi.experiment.ui;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

/** JSON endpoints of the local UI. Read-only except {@code POST /api/runs}, which starts a recorded run. */
@RestController
@RequestMapping("/api")
@ConditionalOnProperty(name = "nhi.ui.enabled", havingValue = "true")
class UiController {

    static final List<String> LABELS = List.of("Verification, not validation",
            "Development scenarios S01-S30 (synthetic)",
            "Exploratory where the run is (cross-model results added after first results were seen)");

    private final SavedRuns runs;
    private final Views views;
    private final RunService service;
    private final Compare compare;
    private final UiPaths paths;

    UiController(SavedRuns runs, Views views, RunService service, Compare compare, UiPaths paths) {
        this.runs = runs;
        this.views = views;
        this.service = service;
        this.compare = compare;
        this.paths = paths;
    }

    @GetMapping("/meta")
    Map<String, Object> meta() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("labels", LABELS);
        m.put("models", Views.MODELS);
        m.put("tests", Views.TESTS);
        m.put("arms", List.of(Map.of("key", "arm2", "label", "Arm 2 (primary: least-privilege need missing where unstated)"),
                Map.of("key", "arm1", "label", "Arm 1 (sensitivity: need assumed where unstated)")));
        m.put("armNote", "Arm 0 (the Report 5 model) is not part of these runners. Guide-based codes are arm-free.");
        m.put("inputs", paths.inputCandidates());
        m.put("defaults", Map.of("data", UiPaths.DEFAULT_DATA, "nhimg", UiPaths.DEFAULT_NHIMG));
        m.put("decisions", Views.DECISIONS);
        return m;
    }

    @GetMapping("/runs")
    List<Map<String, Object>> list() { return runs.list().stream().map(runs::describe).toList(); }

    @GetMapping("/runs/{id}")
    Map<String, Object> one(@PathVariable String id) { return runs.describe(runs.get(id)); }

    @PostMapping(value = "/runs", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Map<String, Object>> start(@RequestBody RunService.RunRequest req) {
        String id = service.submit(req);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(service.job(id).view());
    }

    @GetMapping("/jobs")
    List<Map<String, Object>> jobs() { return service.jobs(); }

    @GetMapping("/jobs/{id}")
    Map<String, Object> job(@PathVariable String id) { return service.job(id).view(); }

    /** Blocks until a job finishes (at most {@code seconds}); used by scripted checks. */
    @GetMapping("/jobs/{id}/wait")
    Map<String, Object> await(@PathVariable String id, @RequestParam(defaultValue = "600") long seconds) throws Exception {
        return service.await(id, Math.min(seconds, 1800), TimeUnit.SECONDS);
    }

    @GetMapping("/runs/{id}/perturbations")
    List<Map<String, Object>> perturbations(@PathVariable String id, @RequestParam(defaultValue = "arm2") String arm) {
        return views.perturbations(runs.get(id), arm(arm));
    }

    @GetMapping("/runs/{id}/grid")
    Map<String, Object> grid(@PathVariable String id, @RequestParam(defaultValue = "arm2") String arm,
                             @RequestParam(defaultValue = "baseline") String key) {
        SavedRuns.Run r = runs.get(id);
        if (key.startsWith("swap|")) return views.swapGrid(r, arm(arm), key.endsWith("run3") ? "run3" : "run12");
        return views.grid(r, arm(arm), key);
    }

    @GetMapping("/runs/{id}/summary")
    Map<String, Object> summary(@PathVariable String id, @RequestParam(defaultValue = "false") boolean byUnit) {
        SavedRuns.Run r = runs.get(id);
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("run", r.id());
        if (r.hasCoverage()) {
            m.put("perturbation", views.perturbationTable(r, byUnit));
            m.put("mse", views.mseTable(r));
        }
        if (r.hasSwap()) {
            List<Object> sw = new ArrayList<>();
            sw.add(views.swapTable(r, "run12"));
            if (r.swap().containsKey("run3")) sw.add(views.swapTable(r, "run3"));
            m.put("swap", sw);
        }
        return m;
    }

    @GetMapping("/runs/{id}/graphs")
    Map<String, Object> graphs(@PathVariable String id) {
        SavedRuns.Run r = runs.get(id);
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("run", r.id());
        m.put("source", r.coverage() != null ? "computed by the UI from java/output with the graph definitions a-e of the pattern-tables run"
                : r.graphData() != null ? "saved graph_data/ files of this run" : "none");
        m.put("label", "Exploratory (same definitions as results/2026-11-14-pattern-tables-and-graphs); verification of behaviour, not validation");
        Map<String, Object> g = new LinkedHashMap<>();
        views.graphs(r).forEach((k, t) -> g.put(k, Csv.json(k, t.header(), t.rows())));
        m.put("graphs", g);
        return m;
    }

    /** Pattern-class tables of a pattern-tables run (class_table_*.csv only). */
    @GetMapping("/runs/{id}/pattern-tables")
    List<Map<String, Object>> patternTables(@PathVariable String id) {
        SavedRuns.Run r = runs.get(id);
        List<Map<String, Object>> out = new ArrayList<>();
        if (r.tables() == null) return out;
        try (Stream<Path> s = Files.list(r.tables())) {
            for (Path p : s.sorted().toList()) {
                String n = p.getFileName().toString();
                if (!n.startsWith("class_table_") || !n.endsWith(".csv")) continue;
                Csv.Table t = Csv.read(p);
                out.add(Csv.json(n, t.header(), t.rows()));
            }
        } catch (java.io.IOException e) {
            throw new IllegalStateException(e);
        }
        return out;
    }

    @GetMapping("/compare")
    Map<String, Object> compare(@RequestParam String a, @RequestParam String b) { return compare.compare(runs.get(a), runs.get(b)); }

    private static String arm(String a) {
        if (!a.equals("arm1") && !a.equals("arm2")) throw new IllegalArgumentException("arm must be arm1 or arm2");
        return a;
    }

    @ExceptionHandler(NoSuchElementException.class)
    ResponseEntity<Map<String, Object>> notFound(NoSuchElementException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", String.valueOf(e.getMessage())));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<Map<String, Object>> bad(IllegalArgumentException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", String.valueOf(e.getMessage())));
    }
}
