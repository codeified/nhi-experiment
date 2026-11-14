package com.nhi.experiment.ui;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.nhi.experiment.models.v3.V3ModelConfig;
import jakarta.annotation.PreDestroy;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;

/**
 * Starts UI-triggered runs in the background and records each one under {@code results/<date>-ui-<id>/} like the CLI
 * runs: run.json (configuration, git HEAD and dirty-tree note, code / input / output SHA-256, command equivalents),
 * the runner outputs and their stdout. The record is written before the first runner starts and updated after every
 * step, so a failed or interrupted run is still recorded.
 */
@Service
@ConditionalOnProperty(name = "nhi.ui.enabled", havingValue = "true")
class RunService {

    static final String STATUS_TEXT = "Exploratory. Verification of the implementation and description of model behaviour on the synthetic "
            + "development scenarios S01-S30; not validation. Run from the local web UI, which calls the existing runners unchanged "
            + "(no model rule, parameter or default of its own). Cross-model runs were added after first results were seen, and the "
            + "researcher is unblinded since 2026-11-13. Nothing was compared with Report 5 labels or expert ratings; nothing was tuned.";
    static final Set<String> COVERAGE_TESTS = Set.of("baseline", "dimension-removal", "signal-missing", "degraded", "wrong", "assumed-normal", "mse");

    /** Request from the run panel. Empty fields mean the defaults (current data files). */
    record RunRequest(List<String> tests, List<String> models, List<String> arms, String dataFile, String nhimgFile) { }

    /** Progress of one run. */
    static final class Job {
        final String id;
        volatile String state = "QUEUED";
        volatile String error;
        volatile String startedAt, finishedAt;
        final List<StepState> steps = new CopyOnWriteArrayList<>();
        volatile Future<?> future;

        Job(String id) { this.id = id; }

        Map<String, Object> view() {
            List<Map<String, Object>> st = new ArrayList<>();
            for (StepState s : steps) {
                Map<String, Object> x = new LinkedHashMap<>();
                x.put("name", s.name);
                x.put("state", s.state);
                x.put("seconds", s.seconds);
                st.add(x);
            }
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", id);
            m.put("state", state);
            m.put("error", error);
            m.put("startedAt", startedAt);
            m.put("finishedAt", finishedAt);
            m.put("steps", st);
            long done = steps.stream().filter(s -> "DONE".equals(s.state)).count();
            m.put("stepsDone", done);
            m.put("stepsTotal", steps.size());
            return m;
        }
    }

    /** State of one runner step (written by the run thread, read by status requests). */
    static final class StepState {
        final String name;
        volatile String state = "QUEUED";
        volatile Double seconds;
        StepState(String name) { this.name = name; }
    }

    private final UiPaths paths;
    private final SavedRuns savedRuns;
    private final Views views;
    private final ExecutorService pool = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "nhi-ui-run");
        t.setDaemon(true);
        return t;
    });
    private final Map<String, Job> jobs = new ConcurrentHashMap<>();
    private final ObjectMapper json = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
    private final SecureRandom random = new SecureRandom();

    RunService(UiPaths paths, SavedRuns savedRuns, Views views) {
        this.paths = paths;
        this.savedRuns = savedRuns;
        this.views = views;
    }

    @PreDestroy
    void stop() { pool.shutdownNow(); }

    Job job(String id) {
        Job j = jobs.get(id);
        if (j == null) throw new NoSuchElementException("no job " + id + " in this session");
        return j;
    }

    List<Map<String, Object>> jobs() { return jobs.values().stream().map(Job::view).toList(); }

    /** Validates the request, creates the folder and run.json, and queues the run. Returns the run id. */
    String submit(RunRequest req) {
        List<String> tests = clean(req.tests(), new ArrayList<>(Views.TESTS.keySet()), "tests");
        List<String> models = clean(req.models(), Views.MODEL_KEYS, "models");
        List<String> arms = clean(req.arms(), List.of("arm2", "arm1"), "arms");
        Path data = paths.input(req.dataFile(), UiPaths.DEFAULT_DATA);
        Path nhimg = paths.input(req.nhimgFile(), UiPaths.DEFAULT_NHIMG);
        List<RunnerInvoker.Step> steps = new ArrayList<>();
        if (tests.stream().anyMatch(COVERAGE_TESTS::contains)) steps.add(RunnerInvoker.COVERAGE);
        if (tests.contains("swap")) steps.addAll(List.of(RunnerInvoker.SWAP_RUN1, RunnerInvoker.SWAP_RUN2, RunnerInvoker.SWAP_RUN3));
        String id = newId();
        Path dir = paths.results().resolve(id);
        try {
            Files.createDirectories(paths.results());
            Files.createDirectory(dir);
        } catch (IOException e) {
            throw new IllegalStateException("cannot create " + dir, e);
        }
        Job job = new Job(id);
        for (RunnerInvoker.Step s : steps) job.steps.add(new StepState(s.name()));
        Map<String, Object> rec = record(id, dir, tests, models, arms, data, nhimg, steps);
        writeRecord(dir, rec, job);
        jobs.put(id, job);
        job.future = pool.submit(() -> execute(job, dir, rec, steps, data, nhimg));
        return id;
    }

    /** Waits for a run to finish (tests and scripted use). */
    Map<String, Object> await(String id, long timeout, TimeUnit unit) throws Exception {
        job(id).future.get(timeout, unit);
        return job(id).view();
    }

    private static List<String> clean(List<String> in, List<String> allowed, String what) {
        if (in == null || in.isEmpty()) throw new IllegalArgumentException("choose at least one of the " + what);
        List<String> out = new ArrayList<>();
        for (String s : allowed) if (in.contains(s)) out.add(s);
        for (String s : in) if (!allowed.contains(s)) throw new IllegalArgumentException("unknown " + what + " value: " + s);
        return out;
    }

    private String newId() {
        String date = LocalDate.now().toString();
        for (int i = 0; i < 100; i++) {
            String id = date + "-ui-" + String.format(Locale.ROOT, "%06x", random.nextInt(1 << 24));
            if (!Files.exists(paths.results().resolve(id))) return id;
        }
        throw new IllegalStateException("cannot allocate a run id");
    }

    // ------------------------------------------------------------------ execution

    private void execute(Job job, Path dir, Map<String, Object> rec, List<RunnerInvoker.Step> steps, Path data, Path nhimg) {
        job.state = "RUNNING";
        job.startedAt = now();
        rec.put("state", "RUNNING");
        rec.put("started", job.startedAt);
        writeRecord(dir, rec, job);
        @SuppressWarnings("unchecked") List<Map<String, Object>> inv = (List<Map<String, Object>>) rec.get("invocations");
        @SuppressWarnings("unchecked") Map<String, Object> outHashes = (Map<String, Object>) ((Map<String, Object>) rec.get("sha256")).get("outputs");
        try {
            for (int i = 0; i < steps.size(); i++) {
                RunnerInvoker.Step s = steps.get(i);
                StepState st = job.steps.get(i);
                st.state = "RUNNING";
                inv.get(i).put("state", "RUNNING");
                writeRecord(dir, rec, job);
                long t0 = System.nanoTime();
                Path out = dir.resolve(s.outputSubdir());
                List<String> stdout = RunnerInvoker.run(s, out, data, nhimg);
                Path stdoutFile = stdoutPath(dir, s);
                Files.createDirectories(stdoutFile.getParent());
                Files.write(stdoutFile, stdout);
                double secs = (System.nanoTime() - t0) / 1e9;
                st.seconds = Math.round(secs * 10) / 10.0;
                st.state = "DONE";
                inv.get(i).put("state", "DONE");
                inv.get(i).put("seconds", Math.round(secs * 10) / 10.0);
                outHashes.putAll(hashTree(dir, out));
                outHashes.put(rel(dir, stdoutFile), sha256(stdoutFile));
                writeRecord(dir, rec, job);
            }
            // Derived views written beside the runner outputs (reporting only; recorded and hashed).
            List<String> derived = new ArrayList<>();
            SavedRuns.Run saved = savedRuns.get(job.id);
            if (saved.hasCoverage()) {
                for (Path p : GraphData.write(GraphData.compute(saved.coverage()), dir.resolve("ui_derived")))
                    derived.add(rel(dir, p));
            }
            if (saved.hasSwap()) {
                Path p = dir.resolve("ui_derived").resolve("swap_baseline_changes.csv");
                Files.createDirectories(p.getParent());
                StringBuilder sb = new StringBuilder();
                for (String variant : saved.swap().containsKey("run3") ? List.of("run12", "run3") : List.of("run12")) {
                    Map<String, Object> t = views.swapTable(saved, variant);
                    @SuppressWarnings("unchecked") List<String> h = (List<String>) t.get("header");
                    @SuppressWarnings("unchecked") List<List<String>> rows = (List<List<String>>) t.get("rows");
                    if (sb.isEmpty()) sb.append(String.join(",", h)).append('\n');
                    for (List<String> r : rows) sb.append(String.join(",", r.stream().map(Csv::pyField).toList())).append('\n');
                }
                Files.writeString(p, sb.toString(), StandardCharsets.UTF_8);
                derived.add(rel(dir, p));
            }
            for (String d : derived) outHashes.put(d, sha256(dir.resolve(d)));
            rec.put("derived_outputs", Map.of("files", derived, "note",
                    "ui_derived/graph_*.csv: same definitions as graphs a-e of results/2026-11-14-pattern-tables-and-graphs (Java port, "
                            + "verified byte-identical on the recorded coverage-completion run by GraphDataPortTest); graph c here is rank "
                            + "movement only. ui_derived/swap_baseline_changes.csv: per-model card counts of the swap (before/after baselines)."));
            job.state = "COMPLETED";
        } catch (Throwable t) {
            job.state = "FAILED";
            job.error = t.getClass().getSimpleName() + ": " + t.getMessage();
            rec.put("error", job.error);
            for (StepState st : job.steps) if (!"DONE".equals(st.state)) st.state = "NOT COMPLETED";
            for (Map<String, Object> i : inv) if (!"DONE".equals(i.get("state"))) i.put("state", "NOT COMPLETED");
        } finally {
            job.finishedAt = now();
            rec.put("state", job.state);
            rec.put("finished", job.finishedAt);
            writeRecord(dir, rec, job);
        }
    }

    static Path stdoutPath(Path dir, RunnerInvoker.Step s) {
        String sub = s.outputSubdir();
        String parent = sub.substring(0, sub.length() - "java/output".length());
        return dir.resolve(parent).resolve("java_stdout.txt").normalize();
    }

    // ------------------------------------------------------------------ run record

    private Map<String, Object> record(String id, Path dir, List<String> tests, List<String> models, List<String> arms, Path data,
                                       Path nhimg, List<RunnerInvoker.Step> steps) {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("run", id);
        r.put("date", LocalDate.now().toString());
        r.put("state", "QUEUED");
        r.put("created", now());
        r.put("status", STATUS_TEXT);
        r.put("labels", List.of("verification, not validation", "exploratory", "development scenarios S01-S30 (synthetic)"));
        r.put("created_by", "local web UI (com.nhi.experiment.ui), loopback only");
        Map<String, Object> cfg = new LinkedHashMap<>();
        cfg.put("tests", tests);
        cfg.put("models", models);
        cfg.put("arms", arms);
        cfg.put("data_file", paths.rel(data));
        cfg.put("nhimg_codes_file", paths.rel(nhimg));
        cfg.put("selection_note", "The runners always compute every model, family and both arms; the test choice decides which runners are "
                + "invoked (coverage completion for baseline, perturbation families and MSE; ThreeModelRunner runs 1-3 for the swap). The "
                + "model and arm choices filter the views only. Every runner output is saved unfiltered.");
        Map<String, Object> ms = new LinkedHashMap<>();
        ms.put("v3", "model3 defaults (" + V3ModelConfig.defaults().describe() + "; unknown-rule swap off), Arm 2 primary, Arm 1 sensitivity;"
                + " swap run 1 and 3 use --v3-unknown-floor=medium");
        ms.put("guide_based", "NHIMG-based primary (first-pass AI codes, provisional) with the override-flag rule; MSE companion N-S2;"
                + " swap run 2 --nhimg-unknown-factor-low=0, run 3 --nhimg-variant=N-S3");
        ms.put("v2", "crosswalk X1, shared policy (D-a) primary; X2 and native policy (D-c) appendix rows in the outputs");
        ms.put("weighted_average", "B2 equal-dimension weights (unchanged)");
        ms.put("privilege_only", "B1 (unchanged)");
        ms.put("worst_case", "B3 primary variant (unchanged)");
        cfg.put("model_settings", ms);
        r.put("configuration", cfg);
        List<Map<String, Object>> inv = new ArrayList<>();
        for (RunnerInvoker.Step s : steps) {
            Path out = dir.resolve(s.outputSubdir());
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("name", s.name());
            m.put("runner", s.runner());
            m.put("state", "QUEUED");
            List<String> cli = new ArrayList<>();
            cli.add(s.script());
            cli.add(paths.rel(out));
            cli.add("--data=" + paths.rel(data));
            cli.add("--nhimg=" + paths.rel(nhimg));
            cli.addAll(s.extraArgs());
            m.put("command_equivalent", "cd <repository root> && " + String.join(" ", cli) + " > " + paths.rel(stdoutPath(dir, s)));
            m.put("in_process_call", s.runner().substring(s.runner().lastIndexOf('.') + 1) + ".run(...) with the settings that main() "
                    + "derives from the same arguments (byte-identical outputs: UiRunByteIdentityTest)");
            m.put("output_dir", paths.rel(out));
            m.put("stdout_file", paths.rel(stdoutPath(dir, s)));
            inv.add(m);
        }
        r.put("invocations", inv);
        r.put("git", git());
        Map<String, Object> env = new LinkedHashMap<>();
        env.put("java", System.getProperty("java.version") + " (" + System.getProperty("java.vendor") + ")");
        env.put("os", System.getProperty("os.name") + " " + System.getProperty("os.version"));
        env.put("build", "classes compiled by Maven (release 21) and run inside the UI process; the CLI scripts compile the same sources with javac --release 21");
        r.put("environment", env);
        Map<String, Object> sha = new LinkedHashMap<>();
        Map<String, Object> in = new LinkedHashMap<>();
        in.put(paths.rel(data), sha256(data));
        in.put(paths.rel(nhimg), sha256(nhimg));
        sha.put("inputs", in);
        sha.put("code", codeHashes());
        sha.put("outputs", new LinkedHashMap<String, Object>());
        r.put("sha256", sha);
        return r;
    }

    private void writeRecord(Path dir, Map<String, Object> rec, Job job) {
        try {
            synchronized (rec) {
                Path tmp = dir.resolve("run.json.tmp");
                json.writeValue(tmp.toFile(), rec);
                Files.move(tmp, dir.resolve("run.json"), StandardCopyOptionHolder.REPLACE);
            }
        } catch (IOException e) {
            throw new IllegalStateException("cannot write run.json in " + dir, e);
        }
    }

    private static final class StandardCopyOptionHolder {
        static final java.nio.file.CopyOption[] REPLACE = {java.nio.file.StandardCopyOption.REPLACE_EXISTING,
                java.nio.file.StandardCopyOption.ATOMIC_MOVE};
    }

    private Map<String, Object> git() {
        Map<String, Object> g = new LinkedHashMap<>();
        String head = cmd("git", "rev-parse", "HEAD");
        String status = cmd("git", "status", "--porcelain");
        g.put("head", head == null ? "unavailable" : head.trim());
        if (status == null) {
            g.put("working_tree", "unknown (git status unavailable)");
        } else {
            List<String> lines = status.lines().filter(l -> !l.isBlank()).toList();
            g.put("working_tree", lines.isEmpty() ? "CLEAN" : "DIRTY: " + lines.size() + " modified or untracked entries; HEAD does not "
                    + "necessarily contain the code that produced this run. The code SHA-256 values below identify it.");
            g.put("status_porcelain", lines.size() > 300 ? lines.subList(0, 300) : lines);
        }
        return g;
    }

    private String cmd(String... c) {
        try {
            Process p = new ProcessBuilder(c).directory(paths.repo().toFile()).redirectErrorStream(true).start();
            String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            if (!p.waitFor(20, TimeUnit.SECONDS) || p.exitValue() != 0) return null;
            return out;
        } catch (IOException | InterruptedException e) {
            return null;
        }
    }

    private Map<String, Object> codeHashes() {
        Map<String, Object> m = new LinkedHashMap<>();
        Path src = paths.repo().resolve("src/main/java/com/nhi/experiment");
        List<Path> files = new ArrayList<>();
        try (Stream<Path> s = Files.walk(src)) {
            s.filter(p -> Files.isRegularFile(p) && p.toString().endsWith(".java")).sorted().forEach(files::add);
        } catch (IOException e) {
            throw new IllegalStateException("cannot list " + src, e);
        }
        for (String extra : List.of("run-coverage-completion-java.sh", "run-three-model-java.sh", "run-v3-java.sh", "run-ui.sh", "pom.xml"))
            if (Files.isRegularFile(paths.repo().resolve(extra))) files.add(paths.repo().resolve(extra));
        Path statics = paths.repo().resolve("src/main/resources/nhi-ui/static");
        if (Files.isDirectory(statics)) {
            try (Stream<Path> s = Files.walk(statics)) {
                s.filter(Files::isRegularFile).sorted().forEach(files::add);
            } catch (IOException e) {
                throw new IllegalStateException("cannot list " + statics, e);
            }
        }
        for (Path f : files) m.put(paths.rel(f), sha256(f));
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            for (Path f : files) {
                String r = paths.rel(f);
                if (r.contains("/experiment/models/") || r.contains("/experiment/experiments/") || r.contains("/experiment/data/")) md.update(Files.readAllBytes(f));
            }
            m.put("concatenation of src/main/java/com/nhi/experiment/models/**, experiments/** and data/** *.java (sorted path order)", hex(md.digest()));
        } catch (IOException | NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
        return m;
    }

    private static Map<String, Object> hashTree(Path dir, Path sub) throws IOException {
        Map<String, Object> m = new LinkedHashMap<>();
        try (Stream<Path> s = Files.walk(sub)) {
            for (Path p : s.filter(Files::isRegularFile).sorted().toList()) m.put(rel(dir, p), sha256(p));
        }
        return m;
    }

    private static String rel(Path dir, Path p) { return dir.relativize(p).toString().replace('\\', '/'); }

    static String sha256(Path p) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return hex(md.digest(Files.readAllBytes(p)));
        } catch (IOException | NoSuchAlgorithmException e) {
            throw new IllegalStateException("cannot hash " + p, e);
        }
    }

    private static String hex(byte[] b) {
        StringBuilder sb = new StringBuilder();
        for (byte x : b) sb.append(String.format(Locale.ROOT, "%02x", x));
        return sb.toString();
    }

    private static String now() { return OffsetDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME); }
}
