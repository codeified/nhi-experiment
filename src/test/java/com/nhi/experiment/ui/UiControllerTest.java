package com.nhi.experiment.ui;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Controller tests on a temporary copy of the recorded result folders (the originals are never touched): run list,
 * scenario grid, summary tables, graphs, compare, the swap-only UI run (byte-identical to the recorded CLI swap folders)
 * and the local-only guards.
 */
@SpringBootTest(classes = NhiUiApplication.class, properties = {"nhi.ui.enabled=true",
        "spring.web.resources.static-locations=" + NhiUiApplication.STATIC_LOCATION})
@AutoConfigureMockMvc
class UiControllerTest {

    static final String COV = "2026-11-13-coverage-completion";
    static final String PT = "2026-11-14-pattern-tables-and-graphs";
    static final String SWAP = "2026-11-13-unknown-rule-swap";
    static final String NS3 = "2026-11-13-unknown-rule-swap-ns3-pairing";
    static final String EXPERT_DUMMY = "2026-01-01-expert-agreement-dummy";

    @TempDir static Path tmp;
    static boolean recorded;

    @Autowired MockMvc mvc;
    final ObjectMapper json = new ObjectMapper();

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry r) throws Exception {
        Path results = tmp.resolve("results");
        Files.createDirectories(results);
        recorded = Files.isDirectory(Path.of("results", COV)) && Files.isDirectory(Path.of("results", PT)) && Files.isDirectory(Path.of("results", SWAP));
        if (recorded) {
            copy(Path.of("results", COV, "java", "output"), results.resolve(COV).resolve("java").resolve("output"));
            Files.copy(Path.of("results", COV, "run.json"), results.resolve(COV).resolve("run.json"));
            copy(Path.of("results", PT, "graph_data"), results.resolve(PT).resolve("graph_data"));
            copy(Path.of("results", PT, "tables"), results.resolve(PT).resolve("tables"));
            Files.copy(Path.of("results", PT, "run.json"), results.resolve(PT).resolve("run.json"));
            for (String run : List.of("run1-v3-unknown-rule-nhimg", "run2-nhimg-unknown-rule-v3"))
                copy(Path.of("results", SWAP, run, "java", "output"), results.resolve(SWAP).resolve(run).resolve("java").resolve("output"));
        }
        // a folder that must never be listed or opened (expert data); its content is a placeholder
        Files.createDirectories(results.resolve(EXPERT_DUMMY).resolve("java").resolve("output"));
        r.add("nhi.ui.results-root", results::toString);
    }

    static void copy(Path from, Path to) throws Exception {
        try (Stream<Path> s = Files.walk(from)) {
            for (Path p : s.toList()) {
                Path t = to.resolve(from.relativize(p).toString());
                if (Files.isDirectory(p)) Files.createDirectories(t);
                else Files.copy(p, t, StandardCopyOption.REPLACE_EXISTING);
            }
        }
    }

    JsonNode getJson(String url, Object... vars) throws Exception {
        MvcResult r = mvc.perform(get(url, vars)).andExpect(status().isOk()).andReturn();
        return json.readTree(r.getResponse().getContentAsString());
    }

    @Test
    void metaCarriesLabelsSixModelsAndTests() throws Exception {
        JsonNode m = getJson("/api/meta");
        assertTrue(m.get("labels").toString().contains("Verification, not validation"));
        assertTrue(m.get("labels").toString().contains("S01-S30"));
        assertEquals(6, m.get("models").size());
        Set<String> colours = new HashSet<>();
        m.get("models").forEach(x -> colours.add(x.get("colour").asText()));
        assertEquals(6, colours.size());
        assertEquals(8, m.get("tests").size());
        assertTrue(m.get("inputs").get("data").toString().contains(UiPaths.DEFAULT_DATA));
    }

    @Test
    void runListShowsRecordedFoldersAndNeverExpertFolders() throws Exception {
        assumeTrue(recorded);
        JsonNode runs = getJson("/api/runs");
        Set<String> ids = new HashSet<>();
        runs.forEach(r -> ids.add(r.get("id").asText()));
        assertTrue(ids.containsAll(List.of(COV, PT, SWAP)), ids.toString());
        assertFalse(ids.contains(EXPERT_DUMMY));
        mvc.perform(get("/api/runs/" + EXPERT_DUMMY)).andExpect(status().isNotFound());
        mvc.perform(get("/api/runs/..%2Fpom.xml")).andExpect(status().is4xxClientError());
        mvc.perform(get("/api/runs/does-not-exist/grid")).andExpect(status().isNotFound());
    }

    @Test
    void baselineGridIs30By6AndMatchesTheSavedDistribution() throws Exception {
        assumeTrue(recorded);
        JsonNode g = getJson("/api/runs/" + COV + "/grid?arm=arm2&key=baseline");
        assertEquals(30, g.get("cards").size());
        Map<String, Integer> v3 = new HashMap<>(), nh = new HashMap<>();
        for (JsonNode c : g.get("cards")) {
            assertEquals(6, c.get("cells").size());
            for (JsonNode cell : c.get("cells")) {
                assertEquals("baseline", cell.get("state").asText(), c.get("id") + " " + cell.get("model"));
                String d = cell.get("before").get("decision").asText();
                if (cell.get("model").asText().equals("v3")) v3.merge(d, 1, Integer::sum);
                if (cell.get("model").asText().equals("nhimg-based")) nh.merge(d, 1, Integer::sum);
            }
        }
        // decision_distribution_all_models.csv: v3 arm2 0/0/14/12/4; nhimg-based 0/0/19/9/2
        assertEquals(Map.of("INVESTIGATE", 14, "HIGH", 12, "CRITICAL", 4), v3);
        assertEquals(Map.of("INVESTIGATE", 19, "HIGH", 9, "CRITICAL", 2), nh);
    }

    @Test
    void perturbationGridCountsEqualTheTestedRowSummary() throws Exception {
        assumeTrue(recorded);
        JsonNode perts = getJson("/api/runs/" + COV + "/perturbations?arm=arm2");
        assertTrue(perts.size() > 50);
        JsonNode g = getJson("/api/runs/" + COV + "/grid?arm=arm2&key={k}", "F2|D6|");
        int t = 0, changed = 0, no = 0, up = 0, down = 0;
        for (JsonNode c : g.get("cards"))
            for (JsonNode cell : c.get("cells")) {
                if (!cell.get("model").asText().equals("v3")) continue;
                assertEquals("row", cell.get("state").asText());
                if (cell.get("status").asText().equals("NO")) { no++; continue; }
                t++;
                if (cell.get("changed").asBoolean()) changed++;
                if (cell.get("direction").asInt() > 0) up++;
                if (cell.get("direction").asInt() < 0) down++;
            }
        // perturbation_summary.csv row: v3, arm2, F2, D6 (T rows only)
        Csv.Table s = Csv.read(Path.of("results", COV, "java", "output", "perturbation_summary.csv"));
        List<String> row = s.rows().stream().filter(r -> s.get(r, "model").equals("v3") && s.get(r, "arm").equals("arm2")
                && s.get(r, "family").equals("F2") && s.get(r, "unit").equals("D6")).findFirst().orElseThrow();
        assertEquals(Integer.parseInt(s.get(row, "testsT")), t);
        assertEquals(Integer.parseInt(s.get(row, "excludedNO")), no);
        assertEquals(Integer.parseInt(s.get(row, "decisionChanged")), changed);
        assertEquals(Integer.parseInt(s.get(row, "up")), up);
        assertEquals(Integer.parseInt(s.get(row, "down")), down);
        // the guide-based model shares the F2 D6 key (F2-N, arm-free)
        long nhRows = 0;
        for (JsonNode c : g.get("cards")) for (JsonNode cell : c.get("cells"))
            if (cell.get("model").asText().equals("nhimg-based") && cell.get("state").asText().equals("row")) {
                nhRows++;
                assertEquals("F2-N", cell.get("family").asText());
            }
        assertEquals(30, nhRows);
    }

    @Test
    void summaryTablesUseTestedRowsAndLabelMse() throws Exception {
        assumeTrue(recorded);
        JsonNode s = getJson("/api/runs/" + COV + "/summary");
        JsonNode p = s.get("perturbation");
        List<String> h = new ArrayList<>();
        p.get("header").forEach(x -> h.add(x.asText()));
        assertTrue(h.containsAll(List.of("n (T rows)", "no-op (NO)", "not applicable (NA)", "degenerate (DG)")));
        boolean found = false;
        for (JsonNode r : p.get("rows"))
            if (r.get(0).asText().equals("v3") && r.get(3).asText().equals("arm2") && r.get(5).asText().equals("F2")) {
                assertEquals("172", r.get(h.indexOf("n (T rows)")).asText());
                assertEquals("34", r.get(h.indexOf("decisionChanged")).asText());
                found = true;
            }
        assertTrue(found);
        assertTrue(s.get("mse").get("label").asText().contains("Not comparable across columns"));
        assertEquals(8, s.get("mse").get("blocks").size());
        JsonNode sw = getJson("/api/runs/" + SWAP + "/summary").get("swap");
        assertEquals(1, sw.size());
    }

    @Test
    void graphsComputedFromCoverageEqualTheSavedPatternTableGraphs() throws Exception {
        assumeTrue(recorded);
        JsonNode cmp = getJson("/api/compare?a=" + COV + "&b=" + PT);
        int graphTables = 0;
        for (JsonNode t : cmp.get("tables")) {
            if (!t.get("table").asText().startsWith("graph: ")) continue;
            graphTables++;
            assertEquals("identical", t.get("status").asText(), t.get("table").asText());
        }
        assertEquals(6, graphTables);
        JsonNode g = getJson("/api/runs/" + PT + "/graphs");
        assertEquals(6, g.get("graphs").size());
        assertTrue(getJson("/api/runs/" + PT + "/pattern-tables").size() >= 8);
    }

    @Test
    void swapGridReadsRunsOneAndTwo() throws Exception {
        assumeTrue(recorded);
        JsonNode g = getJson("/api/runs/" + SWAP + "/grid?arm=arm2&key={k}", "swap|run12");
        assertEquals(30, g.get("cards").size());
        for (JsonNode c : g.get("cards"))
            for (JsonNode cell : c.get("cells")) {
                String m = cell.get("model").asText();
                if (m.equals("v2") || m.equals("B1-privilege-only")) assertEquals("none", cell.get("state").asText());
                if (m.equals("weighted-average")) assertFalse(cell.get("changed").asBoolean());
            }
    }

    @Test
    void swapOnlyRunThroughTheControllerIsRecordedAndEqualsTheRecordedCliFolders() throws Exception {
        assumeTrue(recorded && Files.isDirectory(Path.of("results", NS3)));
        MvcResult r = mvc.perform(post("/api/runs").contentType(MediaType.APPLICATION_JSON)
                .content("{\"tests\":[\"swap\"],\"models\":[\"v3\",\"nhimg-based\"],\"arms\":[\"arm2\"],\"dataFile\":\"results/2026-12-05-behavior-recode-11cards/before_inputs/scenarios_v3_signals_pre-2026-12-05.json\"}"))  // recorded folders were made on the pre-2026-12-05-recode inputs
                .andExpect(status().isAccepted()).andReturn();
        String id = json.readTree(r.getResponse().getContentAsString()).get("id").asText();
        assertTrue(id.matches("\\d{4}-\\d{2}-\\d{2}-ui-[0-9a-f]{6}"), id);
        JsonNode done = getJson("/api/jobs/" + id + "/wait?seconds=900");
        assertEquals("COMPLETED", done.get("state").asText(), done.toString());
        Path dir = tmp.resolve("results").resolve(id);
        Map<String, Path> recordedDirs = Map.of(
                RunnerInvoker.SWAP_RUN1.outputSubdir(), Path.of("results", SWAP, "run1-v3-unknown-rule-nhimg", "java", "output"),
                RunnerInvoker.SWAP_RUN2.outputSubdir(), Path.of("results", SWAP, "run2-nhimg-unknown-rule-v3", "java", "output"),
                RunnerInvoker.SWAP_RUN3.outputSubdir(), Path.of("results", NS3, "run3-v3-swap-vs-nhimg-NS3", "java", "output"));
        for (Map.Entry<String, Path> e : recordedDirs.entrySet()) {
            List<String> names;
            try (Stream<Path> s = Files.list(e.getValue())) { names = s.map(p -> p.getFileName().toString()).sorted().toList(); }
            List<String> uiNames;
            try (Stream<Path> s = Files.list(dir.resolve(e.getKey()))) { uiNames = s.map(p -> p.getFileName().toString()).sorted().toList(); }
            assertEquals(names, uiNames);
            for (String n : names)   // recorded before the Q67 ruling; the UI runs the Q67 default (see GuideShiftLines)
                com.nhi.experiment.experiments.runners.GuideShiftLines.assertEqualExceptGuideShift(e.getValue().resolve(n),
                        dir.resolve(e.getKey()).resolve(n), e.getKey() + "/" + n);
        }
        assertFalse(Files.exists(dir.resolve("java/output")), "swap-only run must not invoke the coverage runner");
        JsonNode rec = json.readTree(dir.resolve("run.json").toFile());
        assertEquals("COMPLETED", rec.get("state").asText());
        assertEquals(3, rec.get("invocations").size());
        JsonNode listed = getJson("/api/runs/" + id);
        assertTrue(listed.get("swap").asBoolean());
        assertEquals("Exploratory", listed.get("exploratoryLabel").asText());
        JsonNode g3 = getJson("/api/runs/" + id + "/grid?arm=arm1&key={k}", "swap|run3");
        assertEquals(30, g3.get("cards").size());
    }

    @Test
    void writesNeedJsonAndValidInput() throws Exception {
        mvc.perform(post("/api/runs").contentType(MediaType.APPLICATION_FORM_URLENCODED).content("tests=baseline"))
                .andExpect(status().isUnsupportedMediaType());
        mvc.perform(post("/api/runs").contentType(MediaType.APPLICATION_JSON).content("{\"tests\":[],\"models\":[\"v3\"],\"arms\":[\"arm2\"]}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/runs").contentType(MediaType.APPLICATION_JSON)
                .content("{\"tests\":[\"baseline\"],\"models\":[\"v3\"],\"arms\":[\"arm2\"],\"dataFile\":\"../../etc/hosts.json\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void localOnlyGuards() throws Exception {
        mvc.perform(get("/api/meta").header("Host", "example.org")).andExpect(status().isForbidden());
        mvc.perform(get("/api/meta").with(req -> { req.setRemoteAddr("192.168.1.20"); return req; })).andExpect(status().isForbidden());
        mvc.perform(get("/api/meta").header("Host", "127.0.0.1:8765")).andExpect(status().isOk());
        mvc.perform(get("/index.html")).andExpect(status().isOk());
        mvc.perform(get("/app.js")).andExpect(status().isOk());
    }

    @Test
    void pageAssetsMakeNoExternalRequests() throws Exception {
        for (String f : List.of("index.html", "app.js", "app.css")) {
            String s = Files.readString(Path.of("src/main/resources/nhi-ui/static", f));
            assertFalse(s.contains("src=\"http") || s.contains("href=\"http") || s.contains("url(http") || s.contains("@import"), f);
            assertFalse(s.contains("fetch('http") || s.contains("fetch(\"http"), f);
        }
    }
}
