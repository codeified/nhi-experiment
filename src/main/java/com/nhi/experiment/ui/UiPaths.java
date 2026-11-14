package com.nhi.experiment.ui;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Stream;

/**
 * Repository locations used by the UI. {@code nhi.ui.repo-root} defaults to the working directory (start the UI from the
 * repository root); {@code nhi.ui.results-root} defaults to {@code <repo>/results}. Input files must lie inside the
 * repository.
 */
@Component
@ConditionalOnProperty(name = "nhi.ui.enabled", havingValue = "true")
class UiPaths {

    static final String DEFAULT_DATA = "docs/nhi-v3-reference/data/scenarios_v3_signals.json";
    static final String DEFAULT_NHIMG = "src/main/resources/threemodel/nhimg_card_codes_first_pass.json";

    private final Path repo;
    private final Path results;

    UiPaths(@Value("${nhi.ui.repo-root:}") String repoRoot, @Value("${nhi.ui.results-root:}") String resultsRoot) {
        this.repo = (repoRoot.isBlank() ? Path.of("") : Path.of(repoRoot)).toAbsolutePath().normalize();
        this.results = (resultsRoot.isBlank() ? repo.resolve("results") : Path.of(resultsRoot)).toAbsolutePath().normalize();
        if (!Files.isRegularFile(repo.resolve("pom.xml")) || !Files.isDirectory(repo.resolve("docs/nhi-v3-reference")))
            throw new IllegalStateException("nhi.ui.repo-root must be the repository root (pom.xml and docs/nhi-v3-reference); got " + repo);
    }

    Path repo() { return repo; }

    Path results() { return results; }

    /** Repository-relative path in forward-slash form (for records and command equivalents). */
    String rel(Path p) {
        Path a = p.toAbsolutePath().normalize();
        return a.startsWith(repo) ? repo.relativize(a).toString().replace('\\', '/') : a.toString();
    }

    /** Resolves a user-chosen input path; it must be a regular .json file inside the repository. */
    Path input(String relOrDefault, String fallback) {
        String s = relOrDefault == null || relOrDefault.isBlank() ? fallback : relOrDefault.trim();
        Path p = repo.resolve(s).normalize();
        if (!p.startsWith(repo)) throw new IllegalArgumentException("input must be inside the repository: " + s);
        if (!p.getFileName().toString().endsWith(".json")) throw new IllegalArgumentException("input must be a .json file: " + s);
        if (!Files.isRegularFile(p)) throw new IllegalArgumentException("input file not found: " + s);
        return p;
    }

    /** Candidate scenario-signal files (v3 signals) and guide-based code files, repository-relative. */
    Map<String, List<String>> inputCandidates() {
        Map<String, List<String>> m = new LinkedHashMap<>();
        m.put("data", find(repo.resolve("docs"), n -> n.startsWith("scenarios") && n.endsWith(".json"), DEFAULT_DATA));
        m.put("nhimg", find(repo.resolve("src/main/resources/threemodel"), n -> n.endsWith(".json"), DEFAULT_NHIMG));
        List<String> extra = find(repo.resolve("docs"), n -> n.contains("nhimg") && n.contains("codes") && n.endsWith(".json"), null);
        for (String e : extra) if (!m.get("nhimg").contains(e)) m.get("nhimg").add(e);
        return m;
    }

    private List<String> find(Path base, java.util.function.Predicate<String> name, String first) {
        List<String> out = new ArrayList<>();
        if (first != null && Files.isRegularFile(repo.resolve(first))) out.add(first);
        if (!Files.isDirectory(base)) return out;
        try (Stream<Path> s = Files.walk(base, 6)) {
            for (Path p : s.filter(Files::isRegularFile).sorted().toList()) {
                String r = rel(p);
                if (name.test(p.getFileName().toString()) && !out.contains(r)) out.add(r);
            }
        } catch (IOException e) {
            throw new IllegalStateException("cannot list " + base, e);
        }
        return out;
    }
}
