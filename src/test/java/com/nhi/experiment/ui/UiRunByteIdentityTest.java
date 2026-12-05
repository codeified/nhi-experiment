package com.nhi.experiment.ui;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nhi.experiment.experiments.runners.CoverageCompletionRunner;
import com.nhi.experiment.experiments.runners.ThreeModelRunner;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * A run started through the UI service produces output files and stdout byte-identical to the CLI entry points
 * ({@code CoverageCompletionRunner.main}, {@code ThreeModelRunner.main}) on the same inputs and options, and its run.json
 * records configuration, git state, command equivalents and correct SHA-256 values. Verification of the tooling only.
 */
class UiRunByteIdentityTest {

    @TempDir static Path tmp;
    static Path uiDir, cliDir;
    static JsonNode record;
    static final Path DATA = Path.of(UiPaths.DEFAULT_DATA).toAbsolutePath();
    static final Path NHIMG = Path.of(UiPaths.DEFAULT_NHIMG).toAbsolutePath();

    @BeforeAll
    static void runBoth() throws Exception {
        Path results = tmp.resolve("results");
        UiPaths paths = new UiPaths("", results.toString());
        SavedRuns saved = new SavedRuns(paths);
        Views views = new Views(saved);
        RunService service = new RunService(paths, saved, views);
        String id = service.submit(new RunService.RunRequest(new ArrayList<>(Views.TESTS.keySet()), Views.MODEL_KEYS, List.of("arm2", "arm1"), "", ""));
        Map<String, Object> job = service.await(id, 15, TimeUnit.MINUTES);
        assertEquals("COMPLETED", job.get("state"), String.valueOf(job.get("error")));
        uiDir = results.resolve(id);
        record = new ObjectMapper().readTree(uiDir.resolve("run.json").toFile());
        service.stop();

        cliDir = tmp.resolve("cli");
        cli(() -> CoverageCompletionRunner.main(args(RunnerInvoker.COVERAGE)), cliDir.resolve("java_stdout.txt"));
        for (RunnerInvoker.Step s : List.of(RunnerInvoker.SWAP_RUN1, RunnerInvoker.SWAP_RUN2, RunnerInvoker.SWAP_RUN3))
            cli(() -> ThreeModelRunner.main(args(s)), RunService.stdoutPath(cliDir, s));
    }

    static String[] args(RunnerInvoker.Step s) {
        return RunnerInvoker.args(s, cliDir.resolve(s.outputSubdir()), DATA, NHIMG).toArray(new String[0]);
    }

    /** Runs a CLI main and captures what it prints, as the shell redirect in the recorded commands does. */
    static void cli(Runnable main, Path stdoutFile) throws Exception {
        PrintStream old = System.out;
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        try (PrintStream ps = new PrintStream(buf, true, StandardCharsets.UTF_8)) {
            System.setOut(ps);
            main.run();
        } finally {
            System.setOut(old);
        }
        Files.createDirectories(stdoutFile.getParent());
        Files.write(stdoutFile, buf.toByteArray());
    }

    static SortedMap<String, Path> files(Path root, String sub) throws Exception {
        SortedMap<String, Path> m = new TreeMap<>();
        Path base = root.resolve(sub);
        try (Stream<Path> s = Files.walk(base)) {
            s.filter(Files::isRegularFile).forEach(p -> m.put(base.relativize(p).toString(), p));
        }
        return m;
    }

    @Test
    void coverageOutputsAndStdoutAreByteIdenticalToTheCli() throws Exception {
        SortedMap<String, Path> ui = files(uiDir, "java/output"), cli = files(cliDir, "java/output");
        assertEquals(cli.keySet(), ui.keySet());
        assertEquals(18, ui.size());
        for (String f : ui.keySet()) assertArrayEquals(Files.readAllBytes(cli.get(f)), Files.readAllBytes(ui.get(f)), f);
        assertArrayEquals(Files.readAllBytes(cliDir.resolve("java_stdout.txt")), Files.readAllBytes(uiDir.resolve("java_stdout.txt")));
    }

    @Test
    void swapOutputsAndStdoutAreByteIdenticalToTheCli() throws Exception {
        for (RunnerInvoker.Step s : List.of(RunnerInvoker.SWAP_RUN1, RunnerInvoker.SWAP_RUN2, RunnerInvoker.SWAP_RUN3)) {
            SortedMap<String, Path> ui = files(uiDir, s.outputSubdir()), cli = files(cliDir, s.outputSubdir());
            assertEquals(cli.keySet(), ui.keySet(), s.name());
            assertEquals(11, ui.size(), s.name());
            for (String f : ui.keySet()) assertArrayEquals(Files.readAllBytes(cli.get(f)), Files.readAllBytes(ui.get(f)), s.name() + " " + f);
            assertArrayEquals(Files.readAllBytes(RunService.stdoutPath(cliDir, s)), Files.readAllBytes(RunService.stdoutPath(uiDir, s)), s.name());
        }
    }

    /**
     * Where the recorded CLI folders exist, the UI run on the default inputs also equals them on every line that cannot
     * depend on the guide-based shift rule. The folders were recorded before the researcher's Q67 ruling (2026-11-14) and
     * the UI runs the Q67 default; byte identity under the legacy rule is checked in CoverageRegressionTest.
     */
    @Test
    void defaultInputsReproduceTheRecordedCliFolders() throws Exception {
        Map<String, Path> recorded = Map.of(
                "java/output", Path.of("results/2026-11-13-coverage-completion/java/output"),
                RunnerInvoker.SWAP_RUN1.outputSubdir(), Path.of("results/2026-11-13-unknown-rule-swap/run1-v3-unknown-rule-nhimg/java/output"),
                RunnerInvoker.SWAP_RUN2.outputSubdir(), Path.of("results/2026-11-13-unknown-rule-swap/run2-nhimg-unknown-rule-v3/java/output"),
                RunnerInvoker.SWAP_RUN3.outputSubdir(), Path.of("results/2026-11-13-unknown-rule-swap-ns3-pairing/run3-v3-swap-vs-nhimg-NS3/java/output"));
        // The recorded folders were made on the pre-2026-12-05-recode inputs; run the UI on the kept pre-recode copy.
        Path res2 = tmp.resolve("results-pre-recode");
        UiPaths paths2 = new UiPaths("", res2.toString());
        SavedRuns saved2 = new SavedRuns(paths2);
        RunService service2 = new RunService(paths2, saved2, new Views(saved2));
        String id2 = service2.submit(new RunService.RunRequest(new ArrayList<>(Views.TESTS.keySet()), Views.MODEL_KEYS, List.of("arm2", "arm1"),
                "results/2026-12-05-behavior-recode-11cards/before_inputs/scenarios_v3_signals_pre-2026-12-05.json", ""));
        Map<String, Object> job2 = service2.await(id2, 15, TimeUnit.MINUTES);
        assertEquals("COMPLETED", job2.get("state"), String.valueOf(job2.get("error")));
        service2.stop();
        Path uiDir = res2.resolve(id2);
        int compared = 0;
        for (Map.Entry<String, Path> e : recorded.entrySet()) {
            if (!Files.isDirectory(e.getValue())) continue;
            SortedMap<String, Path> ui = files(uiDir, e.getKey()), rec = files(e.getValue().getParent().getParent(), "java/output");
            assertEquals(rec.keySet(), ui.keySet(), e.getKey());
            for (String f : ui.keySet())
                com.nhi.experiment.experiments.runners.GuideShiftLines.assertEqualExceptGuideShift(rec.get(f), ui.get(f), e.getKey() + " " + f);
            compared++;
        }
        org.junit.jupiter.api.Assumptions.assumeTrue(compared > 0, "recorded folders not present");
    }

    @Test
    void runRecordIsComplete() throws Exception {
        assertEquals("COMPLETED", record.get("state").asText());
        assertTrue(record.get("status").asText().startsWith("Exploratory."));
        assertTrue(record.get("labels").toString().contains("verification, not validation"));
        JsonNode cfg = record.get("configuration");
        assertEquals(UiPaths.DEFAULT_DATA, cfg.get("data_file").asText());
        assertEquals(UiPaths.DEFAULT_NHIMG, cfg.get("nhimg_codes_file").asText());
        assertEquals(8, cfg.get("tests").size());
        assertEquals(6, cfg.get("models").size());
        assertTrue(record.get("git").get("head").asText().matches("[0-9a-f]{40}|unavailable"));
        assertTrue(record.get("git").has("working_tree"));
        JsonNode inv = record.get("invocations");
        assertEquals(4, inv.size());
        assertTrue(inv.get(0).get("command_equivalent").asText().contains("./run-coverage-completion-java.sh"));
        assertTrue(inv.get(1).get("command_equivalent").asText().contains("--v3-unknown-floor=medium"));
        assertTrue(inv.get(3).get("command_equivalent").asText().contains("--nhimg-variant=N-S3"));
        for (JsonNode i : inv) assertEquals("DONE", i.get("state").asText());
        JsonNode sha = record.get("sha256");
        assertEquals(RunService.sha256(DATA), sha.get("inputs").get(UiPaths.DEFAULT_DATA).asText());
        assertEquals(RunService.sha256(NHIMG), sha.get("inputs").get(UiPaths.DEFAULT_NHIMG).asText());
        assertTrue(sha.get("code").has("src/main/java/com/nhi/experiment/experiments/runners/CoverageCompletionRunner.java"));
        // every output file of the folder (except run.json) is hashed, and every hash is right
        Set<String> onDisk = new TreeSet<>();
        try (Stream<Path> s = Files.walk(uiDir)) {
            s.filter(Files::isRegularFile).forEach(p -> onDisk.add(uiDir.relativize(p).toString()));
        }
        onDisk.remove("run.json");
        Set<String> hashed = new TreeSet<>();
        sha.get("outputs").fieldNames().forEachRemaining(hashed::add);
        assertEquals(onDisk, hashed);
        for (String f : hashed) assertEquals(RunService.sha256(uiDir.resolve(f)), sha.get("outputs").get(f).asText(), f);
        assertTrue(hashed.contains("ui_derived/graph_a_change_rate_by_perturbation.csv"));
        assertTrue(hashed.contains("ui_derived/swap_baseline_changes.csv"));
    }

    @Test
    void invalidRequestsAreRejectedBeforeAnythingIsWritten() {
        Path results = tmp.resolve("results-invalid");
        UiPaths paths = new UiPaths("", results.toString());
        SavedRuns saved = new SavedRuns(paths);
        RunService service = new RunService(paths, saved, new Views(saved));
        assertThrows(IllegalArgumentException.class, () -> service.submit(new RunService.RunRequest(List.of(), Views.MODEL_KEYS, List.of("arm2"), "", "")));
        assertThrows(IllegalArgumentException.class, () -> service.submit(new RunService.RunRequest(List.of("nonsense"), Views.MODEL_KEYS, List.of("arm2"), "", "")));
        assertThrows(IllegalArgumentException.class, () -> service.submit(new RunService.RunRequest(List.of("baseline"), Views.MODEL_KEYS, List.of("arm3"), "", "")));
        assertThrows(IllegalArgumentException.class, () -> service.submit(new RunService.RunRequest(List.of("baseline"), Views.MODEL_KEYS, List.of("arm2"), "../outside.json", "")));
        assertThrows(IllegalArgumentException.class, () -> service.submit(new RunService.RunRequest(List.of("baseline"), Views.MODEL_KEYS, List.of("arm2"), "pom.xml", "")));
        assertFalse(Files.exists(results));
        service.stop();
    }
}
