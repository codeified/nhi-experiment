package com.nhi.experiment.azure;

import com.nhi.experiment.models.common.Provenance;
import com.nhi.experiment.models.common.V3Signal;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

/**
 * Command-line entry point: parses one export folder into lab cards (baseline view telemetry plus declared, and every
 * replay DG1-DG9), checks the outputs for leaks, then writes them. No network access: it only reads local files.
 *
 * <pre>
 * java -cp target/classes com.nhi.experiment.azure.LabExtractionRunner \
 *   --export=&lt;raw export folder, outside the repository&gt; --mapping=&lt;private mapping file, outside the repository&gt; \
 *   --declared=&lt;declared inputs file&gt; --out=&lt;output folder&gt; [--rules=&lt;rule-set file&gt;] [--replays=all|none|DG1,DG7,...]
 * </pre>
 * The HMAC key comes from {@code NHI_LAB_HMAC_KEY}, {@code NHI_LAB_HMAC_KEY_FILE} or {@code NHI_LAB_HMAC_KEYCHAIN_SERVICE}.
 */
public final class LabExtractionRunner {

    /** In-memory result: file name to content, plus the cards per replay. */
    public record Result(SortedMap<String, String> files, Map<String, List<LabCard>> cardsByReplay, List<String> crossCheckViolations) { }

    private LabExtractionRunner() { }

    public static void main(String[] args) throws IOException {
        Map<String, String> o = new HashMap<>();
        for (String a : args) {
            if (!a.startsWith("--") || !a.contains("=")) throw new IllegalArgumentException("Arguments are --name=value: " + a);
            o.put(a.substring(2, a.indexOf('=')), a.substring(a.indexOf('=') + 1));
        }
        for (String k : List.of("export", "mapping", "declared", "out"))
            if (!o.containsKey(k)) throw new IllegalArgumentException("Missing --" + k + "=");
        Path repo = Path.of(o.getOrDefault("repo-root", ".")).toAbsolutePath().normalize();
        Path export = Path.of(o.get("export")), mappingFile = Path.of(o.get("mapping")), out = Path.of(o.get("out"));
        checkPaths(repo, export, mappingFile, out);

        byte[] key = HmacKeySource.load(System.getenv(), repo);
        RuleSet rules = o.containsKey("rules") ? RuleSet.load(Path.of(o.get("rules"))) : RuleSet.loadDefault();
        Result r = run(export, mappingFile, Path.of(o.get("declared")), rules, key, o.getOrDefault("replays", "all"));
        Files.createDirectories(out);
        for (Map.Entry<String, String> e : r.files().entrySet()) {
            Path f = out.resolve(e.getKey());
            Files.createDirectories(f.getParent());
            Files.writeString(f, e.getValue(), StandardCharsets.UTF_8);
        }
        System.out.println("Wrote " + r.files().size() + " files; rule set " + rules.version() + " (" + rules.status() + ")");
        if (!r.crossCheckViolations().isEmpty()) {
            System.out.println("CROSS-CHECK VIOLATIONS: " + r.crossCheckViolations().size() + " (see run_manifest.json)");
            System.exit(3);
        }
    }

    /**
     * The raw export and the mapping file must be outside the repository (protocol section 12); the only exception
     * is the synthetic fixture folder. Outputs inside the repository go under results/ or target/ only.
     */
    static void checkPaths(Path repo, Path export, Path mappingFile, Path out) {
        Path fixtures = repo.resolve("src/test/resources/azure-fixtures");
        for (Path p : List.of(export, mappingFile))
            if (LabPaths.isInside(p, repo) && !LabPaths.isInside(p, fixtures))
                throw new IllegalStateException("Raw export and mapping file must be outside the repository (protocol 12): " + p.getFileName());
        if (LabPaths.isInside(out, repo) && !LabPaths.isInside(out, repo.resolve("results")) && !LabPaths.isInside(out, repo.resolve("target")))
            throw new IllegalStateException("Inside the repository, outputs go under results/ or target/ only");
    }

    public static Result run(Path export, Path mappingFile, Path declaredFile, RuleSet rules, byte[] key, String replays) {
        LabMapping mapping = LabMapping.load(mappingFile);
        DeclaredInputs declared = DeclaredInputs.load(declaredFile);
        Pseudonymiser pz = new Pseudonymiser(key);
        ExportSnapshot snap = ExportSnapshot.load(export, mapping, pz, rules);
        LabExtractor ex = new LabExtractor(snap, mapping, declared, rules, pz);

        List<Replay> views = new ArrayList<>();
        views.add(Replay.baseline());
        if (replays.equalsIgnoreCase("all")) views.addAll(Replay.degradations(rules));
        else if (!replays.equalsIgnoreCase("none"))
            for (String id : replays.split(",")) views.add(Replay.byId(id.trim(), rules));

        Map<String, List<LabCard>> byReplay = new LinkedHashMap<>();
        for (Replay r : views) byReplay.put(r.id(), ex.extract(r));

        SortedMap<String, String> files = new TreeMap<>();
        StringBuilder cells = new StringBuilder("replay,view,card,research_id,type,signal,prov,value,scored,declared,evidence_class,sources,reason,raw\n");
        for (Replay r : views) {
            List<LabCard> cards = byReplay.get(r.id());
            files.put(fileName(r), Json.write(cardFile(r, cards, rules)));
            for (LabCard c : cards)
                for (LabCell cell : c.cells().values())
                    cells.append(csv(r.id(), r.label(), c.cardId(), c.researchId(), c.typeUsed(), cell.signal().id(),
                            cell.provenance().name(), String.valueOf(Json.compact(cell.fileValue())), String.valueOf(cell.scored()),
                            String.valueOf(cell.declared()), cell.evidenceClass(), String.join(" ", cell.sources()), cell.reason(),
                            Json.compact(cell.raw()))).append('\n');
        }
        files.put("extraction_cells.csv", cells.toString());

        List<String> violations = new ArrayList<>();
        StringBuilder changes = new StringBuilder("replay,card,signal,baseline_prov,baseline_value,replay_prov,replay_value,m_to_supported_on_source_removal\n");
        List<LabCard> base = byReplay.get(Replay.BASELINE_ID);
        for (Replay r : views) {
            if (r.id().equals(Replay.BASELINE_ID)) continue;
            List<LabCard> cards = byReplay.get(r.id());
            for (int i = 0; i < base.size(); i++)
                for (V3Signal s : V3Signal.values()) {
                    LabCell b = base.get(i).cells().get(s), x = cards.get(i).cells().get(s);
                    boolean changed = b.provenance() != x.provenance() || !Objects.equals(b.fileValue(), x.fileValue()) || b.scored() != x.scored();
                    if (!changed) continue;
                    boolean violation = r.isSourceRemoval() && b.provenance() == Provenance.M
                            && (x.provenance() == Provenance.S || x.provenance() == Provenance.S0);
                    if (violation) violations.add(r.id() + " " + base.get(i).cardId() + " " + s.id() + " M to " + x.provenance());
                    changes.append(csv(r.id(), base.get(i).cardId(), s.id(), b.provenance().name(), String.valueOf(Json.compact(b.fileValue())),
                            x.provenance().name(), String.valueOf(Json.compact(x.fileValue())), String.valueOf(violation))).append('\n');
                }
        }
        files.put("replay_changes.csv", changes.toString());

        for (List<LabCard> cards : byReplay.values())
            for (LabCard c : cards)
                for (LabCell cell : c.cells().values())
                    if (cell.provenance() == Provenance.A) violations.add("assumed normal on " + c.cardId() + " " + cell.signal().id());

        files.put("run_manifest.json", Json.write(manifest(rules, pz, snap, mappingFile, declaredFile, declared, views, byReplay, violations)));

        LeakCheck leak = new LeakCheck(mapping.customDomains(), rules.leakCheckAllowedTokens());
        List<String> leaks = new ArrayList<>();
        files.forEach((name, text) -> leaks.addAll(leak.scan(name, text)));
        if (!leaks.isEmpty()) throw new IllegalStateException("Leak check failed; nothing written: " + leaks);
        return new Result(files, byReplay, violations);
    }

    static String fileName(Replay r) {
        if (r.id().equals(Replay.BASELINE_ID)) return "lab_cards_telemetry_plus_declared.json";
        if (r.id().equals("DG9")) return "lab_cards_telemetry_only.json";
        return "replay/lab_cards_" + r.id() + ".json";
    }

    private static Map<String, Object> cardFile(Replay r, List<LabCard> cards, RuleSet rules) {
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("version", "Azure lab cards (protocol P-063, minimal version); lab cards only, never pooled with S01-S30");
        root.put("view", r.label());
        root.put("replay", r.id());
        root.put("rule_set", Map.of("version", rules.version(), "status", rules.status()));
        root.put("signals", Arrays.stream(V3Signal.values()).map(V3Signal::id).toList());
        Map<String, Object> codes = new LinkedHashMap<>();
        codes.put("S", "supported value");
        codes.put("S0", "supported zero");
        codes.put("M", "missing: any value 0-100");
        codes.put("NA", "not applicable");
        codes.put("R", "partial range [low, high]: telemetry sets a floor, ceiling open");
        codes.put("A", "never used on lab cards (P-064)");
        root.put("provenance_codes", codes);
        root.put("note", "value null with scored false = raw quantity, not scored (anchor or its measurable form not ruled). "
                + "arm1 equals arm2: need is declared (protocol E0.6); an unstated need is M in both arms (Q89 open).");
        Map<String, Object> scen = new LinkedHashMap<>();
        for (LabCard c : cards) {
            Map<String, Object> sc = new LinkedHashMap<>();
            sc.put("title", c.researchId() + " (" + c.typeUsed() + ")");
            sc.put("research_id", c.researchId());
            sc.put("declared_type", c.declaredType());
            sc.put("type", c.typeUsed());
            sc.put("type_from", c.kindSource());
            sc.put("model_ready", c.modelReady());
            sc.put("findings", c.findings());
            Map<String, Object> arm = new LinkedHashMap<>();
            for (LabCell cell : c.cells().values()) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("prov", cell.provenance().name());
                m.put("value", cell.fileValue());
                m.put("scored", cell.scored());
                m.put("declared", cell.declared());
                m.put("evidence_class", cell.evidenceClass());
                m.put("source", cell.sources());
                m.put("reason", cell.reason());
                m.put("raw", cell.raw());
                arm.put(cell.signal().id(), m);
            }
            sc.put("arm1", arm);
            sc.put("arm2", arm);
            scen.put(c.cardId(), sc);
        }
        root.put("scenarios", scen);
        return root;
    }

    private static Map<String, Object> manifest(RuleSet rules, Pseudonymiser pz, ExportSnapshot snap, Path mappingFile, Path declaredFile,
                                                DeclaredInputs declared, List<Replay> views, Map<String, List<LabCard>> byReplay,
                                                List<String> violations) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("what", "Azure lab extraction (export-then-parse). Verification of the evidence pipeline only; not validation of any risk level");
        m.put("rule_set", Map.of("version", rules.version(), "status", rules.status()));
        m.put("key_fingerprint", pz.fingerprint());
        m.put("cutoff_utc", snap.cutoff().toString());
        m.put("window_days", rules.windowDays());
        m.put("export_window_days", snap.exportWindowDays());
        m.put("register_commit", declared.registerCommit());
        if (declared.catalogDate() != null) m.put("catalog_check_date", declared.catalogDate());
        m.put("mapping_file_sha256", sha256(mappingFile));
        m.put("declared_file_sha256", sha256(declaredFile));
        m.put("export_files_sha256", snap.fileHashes());
        m.put("allow_list_filter_dropped", snap.dropped());
        Map<String, Object> obs = new LinkedHashMap<>();
        obs.put("result_type_values", snap.observedResultTypes());
        obs.put("client_credential_type_values", snap.observedCredentialTypes());
        obs.put("audit_activity_names", snap.observedAuditActivities());
        m.put("observed_values_for_freezing", obs);
        Map<String, Object> cov = new LinkedHashMap<>();
        for (LabSource s : LabSource.values())
            snap.coverage(s).ifPresent(c -> {
                Map<String, Object> e = new LinkedHashMap<>();
                e.put("retention_days", c.retentionDays());
                e.put("rows_in_export_window", c.rows());
                e.put("earliest_days_before_T", c.earliest() == null ? null : java.time.Duration.between(c.earliest(), snap.cutoff()).toDays());
                e.put("latest_hours_before_T", c.latest() == null ? null : java.time.Duration.between(c.latest(), snap.cutoff()).toHours());
                cov.put(s.key(), e);
            });
        m.put("log_coverage", cov);
        List<Map<String, Object>> rs = new ArrayList<>();
        for (Replay r : views) {
            Map<String, Object> e = new LinkedHashMap<>();
            e.put("id", r.id());
            e.put("label", r.label());
            e.put("excluded_sources", r.excluded().stream().map(LabSource::key).toList());
            e.put("window_days", r.windowDays() == null ? rules.windowDays() : r.windowDays());
            e.put("delay_minutes", r.delay().toMinutes());
            List<LabCard> cards = byReplay.get(r.id());
            Map<String, Integer> prov = new TreeMap<>();
            int unscored = 0;
            for (LabCard c : cards) for (LabCell cell : c.cells().values()) {
                prov.merge(cell.provenance().name(), 1, Integer::sum);
                if (!cell.scored()) unscored++;
            }
            e.put("cells_by_provenance", prov);
            e.put("cells_not_scored", unscored);
            e.put("model_ready_cards", cards.stream().filter(LabCard::modelReady).count());
            e.put("file", fileName(r));
            rs.add(e);
        }
        m.put("views", rs);
        Map<String, Object> cc = new LinkedHashMap<>();
        cc.put("no_assumed_normal", violations.stream().noneMatch(v -> v.startsWith("assumed")));
        cc.put("violations", violations);
        cc.put("note", "Checked: no cell is A; on source-removal replays no cell moves from M to S or S0. Window and delay replays (DG5, DG6) are reported, not checked.");
        m.put("cross_checks", cc);
        m.put("pseudonyms_issued", pz.issued());
        return m;
    }

    private static String csv(String... v) {
        StringJoiner j = new StringJoiner(",");
        for (String s : v) {
            String x = s == null ? "" : s;
            j.add(x.contains(",") || x.contains("\"") || x.contains("\n") ? "\"" + x.replace("\"", "\"\"") + "\"" : x);
        }
        return j.toString();
    }

    private static String sha256(Path p) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(p))); }
        catch (IOException | NoSuchAlgorithmException e) { throw new IllegalStateException("Cannot hash " + p.getFileName(), e); }
    }
}
