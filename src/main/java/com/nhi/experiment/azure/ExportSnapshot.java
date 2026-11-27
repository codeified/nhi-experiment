package com.nhi.experiment.azure;

import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * One raw export folder (written by {@code scripts/azure-export/export-lab.sh}), loaded and pseudonymised.
 *
 * <p>Every principal is resolved through the private mapping file: records about a principal that is not mapped to
 * NHI01-NHI10 are dropped (the parser's allow-list filter) and only counted. Tenant, subscription, resource, key,
 * federated-credential, subject, endpoint, owner, ASN and network identifiers become keyed-hash labels or research
 * IDs. IP addresses are reduced to a class (private / azure / public) and a keyed /24 (IPv6 /48) network label at
 * load time and are not kept. The loader refuses an export that contains a secret value.
 */
public final class ExportSnapshot {

    // ---- typed records (research IDs and labels only) ----
    public record Coverage(LabSource source, Integer retentionDays, Instant earliest, Instant latest, long rows) { }
    public record Net(String ipClass, String netLabel, String asnLabel) { }
    public record SignIn(LabSource source, String rid, Instant time, boolean success, String credKind, String keyLabel,
                         Net net, String country, String resourceLabel, String userAgent) { }
    public record ResourceOp(LabSource source, String rid, Instant time, String operation, Net net, String resourceLabel) { }
    public record AuditRow(String rid, Instant time, String activity) { }
    public record Credential(String rid, String kind, String keyLabel, Instant start, Instant end) { }
    public record Fic(String rid, boolean fromArm, String issuerKind, String subjectScope, String subjectLabel, int audiences) { }
    public record DirIdentity(String rid, String spType, Boolean explicitManagedIdentity, String signInAudience) { }
    public record Owner(String rid, String ownerLabel, String kind, Boolean enabled) { }
    public record Grant(String rid, String table, String name, String scopeKind, String scopeTarget, String assignmentLabel) { }
    public record ResourceInfo(String label, String type, String publicNetworkAccess, String defaultAction,
                               Boolean allowBlobPublicAccess, Integer privateEndpoints, Integer webRestrictions, String webDefaultAction) { }
    public record HostLink(String resourceLabel, String type, String systemRid, List<String> userAssignedRids, int tagKeys, boolean ownerTag) { }
    public record UmiInfo(String rid, int tagKeys, boolean ownerTag) { }
    public record DevopsEndpoint(String rid, String endpointLabel, String scheme, String issuerKind, String subjectScope, Boolean allPipelines) { }

    public static final Set<String> FORBIDDEN_KEYS = Set.of("secrettext", "password", "clientsecret", "connectionstring",
            "connectionstrings", "privatekey", "accesstoken", "refreshtoken", "primarykey", "secondarykey", "sastoken",
            "serviceprincipalkey", "hint", "appsettings");
    private static final Pattern GUID = Pattern.compile("(?i)[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}");
    private static final Pattern SCOPE = Pattern.compile("^/subscriptions/([^/]+)(/resourcegroups/([^/]+)(/.+)?)?$");

    private final Path dir;
    private final LabMapping mapping;
    private final Pseudonymiser pz;
    private final RuleSet rules;

    private Instant cutoff;
    private int exportWindowDays;
    private String kvTable = "AzureDiagnostics", sqlTable = "AzureDiagnostics";
    private final EnumSet<LabSource> present = EnumSet.noneOf(LabSource.class);
    private final Map<String, String> idToRid = new HashMap<>();       // object, app and app-object IDs -> NHIxx
    private final Map<LabSource, Coverage> coverage = new EnumMap<>(LabSource.class);
    private final List<SignIn> signIns = new ArrayList<>();
    private final List<ResourceOp> resourceOps = new ArrayList<>();
    private final List<AuditRow> audit = new ArrayList<>();
    private final List<Credential> credentials = new ArrayList<>();
    private final List<Fic> fics = new ArrayList<>();
    private final Map<String, DirIdentity> dirIdentities = new LinkedHashMap<>();
    private final Map<String, String> appSignInAudience = new HashMap<>();
    private final Set<String> ridsWithOwnerFile = new HashSet<>(), ridsWithFicFile = new HashSet<>(),
            ridsWithUmiFicFile = new HashSet<>(), ridsWithCredFiles = new HashSet<>(), ridsWithIdpFile = new HashSet<>(),
            ridsWithDirRoles = new HashSet<>(), ridsWithAppRoles = new HashSet<>();
    private final List<Owner> owners = new ArrayList<>();
    private final List<Grant> grants = new ArrayList<>();
    private final Map<String, ResourceInfo> resources = new LinkedHashMap<>();
    private final List<HostLink> hosts = new ArrayList<>();
    private final Map<String, UmiInfo> umis = new LinkedHashMap<>();
    private final List<DevopsEndpoint> endpoints = new ArrayList<>();
    private final Map<String, Integer> idpDetections = new HashMap<>();
    private final Map<String, Integer> dropped = new TreeMap<>();
    private final SortedSet<String> observedResultTypes = new TreeSet<>(), observedCredentialTypes = new TreeSet<>(),
            observedAuditActivities = new TreeSet<>();
    private final SortedMap<String, String> fileHashes = new TreeMap<>();

    private ExportSnapshot(Path dir, LabMapping mapping, Pseudonymiser pz, RuleSet rules) {
        this.dir = dir; this.mapping = mapping; this.pz = pz; this.rules = rules;
    }

    public static ExportSnapshot load(Path exportDir, LabMapping mapping, Pseudonymiser pz, RuleSet rules) {
        ExportSnapshot s = new ExportSnapshot(exportDir, mapping, pz, rules);
        s.loadAll();
        return s;
    }

    // ---- accessors ----
    public Instant cutoff() { return cutoff; }
    public int exportWindowDays() { return exportWindowDays; }
    public boolean present(LabSource s) { return s == LabSource.DECLARED || present.contains(s); }
    public Optional<Coverage> coverage(LabSource s) { return Optional.ofNullable(coverage.get(s)); }
    public List<SignIn> signIns() { return signIns; }
    public List<ResourceOp> resourceOps() { return resourceOps; }
    public List<AuditRow> audit() { return audit; }
    public List<Credential> credentials() { return credentials; }
    public List<Fic> fics() { return fics; }
    public Optional<DirIdentity> dirIdentity(String rid) { return Optional.ofNullable(dirIdentities.get(rid)); }
    public Optional<String> appSignInAudience(String rid) { return Optional.ofNullable(appSignInAudience.get(rid)); }
    public boolean hasOwnerFile(String rid) { return ridsWithOwnerFile.contains(rid); }
    public boolean hasFicFile(String rid) { return ridsWithFicFile.contains(rid); }
    public boolean hasUmiFicFile(String rid) { return ridsWithUmiFicFile.contains(rid); }
    public boolean hasCredentialFiles(String rid) { return ridsWithCredFiles.contains(rid); }
    public boolean hasIdpFile(String rid) { return ridsWithIdpFile.contains(rid); }
    public boolean hasDirectoryRoleFile(String rid) { return ridsWithDirRoles.contains(rid); }
    public boolean hasAppRoleFile(String rid) { return ridsWithAppRoles.contains(rid); }
    public List<Owner> owners() { return owners; }
    public List<Grant> grants() { return grants; }
    public Optional<ResourceInfo> resource(String label) { return Optional.ofNullable(resources.get(label)); }
    public List<HostLink> hosts() { return hosts; }
    public Optional<UmiInfo> umi(String rid) { return Optional.ofNullable(umis.get(rid)); }
    public List<DevopsEndpoint> endpoints() { return endpoints; }
    public Optional<Integer> idpDetections(String rid) { return Optional.ofNullable(idpDetections.get(rid)); }
    /** Rows or files about principals outside the allow-list, dropped at load, by source. */
    public Map<String, Integer> dropped() { return dropped; }
    public SortedSet<String> observedResultTypes() { return observedResultTypes; }
    public SortedSet<String> observedCredentialTypes() { return observedCredentialTypes; }
    public SortedSet<String> observedAuditActivities() { return observedAuditActivities; }
    /** SHA-256 of every export file, keyed by its pseudonymised relative path. */
    public SortedMap<String, String> fileHashes() { return fileHashes; }
    /** Research label of a mapped resource (APPxx) or a keyed-hash label. */
    public String resourceLabel(String resourceId) {
        if (resourceId == null) return null;
        String n = Pseudonymiser.normalise(resourceId);
        Optional<String> m = mapping.researchIdOfResource(n);
        if (m.isPresent()) return m.get();
        for (LabMapping.Identity i : mapping.identities())
            for (String t : i.targets()) {
                String r = mapping.resourceOf(t).orElse("");
                if (LabMapping.isArm(r) && n.startsWith(r + "/")) return t;
            }
        return pz.label(Pseudonymiser.Field.RESOURCE, n);
    }

    // ---- loading ----

    private void loadAll() {
        if (!Files.isDirectory(dir)) throw new IllegalStateException("Export folder not found");
        guardAndHash();
        Map<?, ?> manifest = Json.obj(Json.read(dir.resolve("manifest.json")), "manifest");
        String t = Json.str(manifest, "cutoff_utc");
        if (t == null) throw new IllegalStateException("manifest.json has no cutoff_utc");
        cutoff = Instant.parse(t);
        Integer w = Json.integer(manifest, "window_days");
        exportWindowDays = w == null ? rules.windowDays() : w;
        if (Json.str(manifest, "kv_table") != null) kvTable = Json.str(manifest, "kv_table");
        if (Json.str(manifest, "sql_table") != null) sqlTable = Json.str(manifest, "sql_table");

        loadDirectory();          // first: it resolves app IDs to research IDs
        loadArm();
        loadLogs();
        loadDevops();
        loadIdp();
    }

    /** Refuse any export holding a secret value; hash every file under a pseudonymised path. */
    private void guardAndHash() {
        List<Path> files;
        try (Stream<Path> st = Files.walk(dir)) { files = st.filter(Files::isRegularFile).sorted().toList(); }
        catch (IOException e) { throw new IllegalStateException("Cannot list the export folder", e); }
        for (Path f : files) {
            String rel = dir.relativize(f).toString().replace('\\', '/');
            byte[] bytes;
            try { bytes = Files.readAllBytes(f); } catch (IOException e) { throw new IllegalStateException("Cannot read " + rel, e); }
            String text = new String(bytes, StandardCharsets.UTF_8);
            if (text.contains("-----BEGIN")) throw new SecretInExportException(rel + " contains PEM material");
            if (rel.endsWith(".json")) scanForSecrets(Json.read(f), rel);
            // ':' as separator: '/' is a base64 character and would trip the leak check on long table names
            fileHashes.put(pseudonymisePath(rel).replace('/', ':'), sha256(bytes));
        }
    }

    private void scanForSecrets(Object node, String rel) {
        if (node instanceof Map<?, ?> m) {
            for (Map.Entry<?, ?> e : m.entrySet()) {
                String k = String.valueOf(e.getKey()).toLowerCase(Locale.ROOT);
                Object v = e.getValue();
                boolean nonEmpty = v != null && !(v instanceof String s && s.isBlank())
                        && !(v instanceof List<?> l && l.isEmpty()) && !(v instanceof Map<?, ?> mm && mm.isEmpty());
                if (FORBIDDEN_KEYS.contains(k) && nonEmpty)
                    throw new SecretInExportException(rel + " holds a value under a secret-bearing field; delete the export");
                scanForSecrets(v, rel);
            }
        } else if (node instanceof List<?> l) for (Object o : l) scanForSecrets(o, rel);
    }

    private String pseudonymisePath(String rel) {
        Matcher m = GUID.matcher(rel);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            String g = m.group();
            String rep = mapping.byObjectId(g).map(LabMapping.Identity::researchId)
                    .orElseGet(() -> pz.label(rel.startsWith("devops/") ? Pseudonymiser.Field.ENDPOINT : Pseudonymiser.Field.PRINCIPAL, g));
            m.appendReplacement(sb, Matcher.quoteReplacement(rep));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    /** Research ID of an object or app ID, or empty (and counted as dropped) if it is not on the allow-list. */
    private Optional<String> rid(String id) {
        if (id == null) return Optional.empty();
        Optional<String> r = mapping.byObjectId(id).map(LabMapping.Identity::researchId);
        if (r.isPresent()) return r;
        return Optional.ofNullable(idToRid.get(Pseudonymiser.normalise(id)));
    }

    private void drop(String what) { dropped.merge(what, 1, Integer::sum); }

    private Optional<String> oidOfFile(Path f, String prefix) {
        String name = f.getFileName().toString();
        if (!name.startsWith(prefix) || !name.endsWith(".json")) return Optional.empty();
        Matcher m = GUID.matcher(name.substring(prefix.length()));
        return m.lookingAt() ? Optional.of(m.group()) : Optional.empty();
    }

    private List<Path> files(String sub, String prefix) {
        Path d = dir.resolve(sub);
        if (!Files.isDirectory(d)) return List.of();
        try (Stream<Path> st = Files.list(d)) {
            return st.filter(p -> p.getFileName().toString().startsWith(prefix) && p.toString().endsWith(".json")).sorted().toList();
        } catch (IOException e) { throw new IllegalStateException("Cannot list " + sub, e); }
    }

    private void loadDirectory() {
        List<Path> sps = files("directory", "sp-");
        if (sps.isEmpty()) return;
        present.add(LabSource.DIRECTORY);
        for (Path f : sps) {
            Optional<String> oid = oidOfFile(f, "sp-");
            Optional<LabMapping.Identity> id = oid.flatMap(mapping::byObjectId);
            if (id.isEmpty()) { drop("directory files"); continue; }
            String rid = id.get().researchId();
            Map<?, ?> sp = Json.obj(Json.read(f), "sp");
            String appId = Json.str(sp, "appId");
            if (appId != null) idToRid.put(Pseudonymiser.normalise(appId), rid);
            Boolean explicit = null;
            for (Object o : Json.list(sp.get("alternativeNames"), "alternativeNames")) {
                String a = String.valueOf(o).toLowerCase(Locale.ROOT);
                if (a.equals("isexplicit=true")) explicit = true;
                if (a.equals("isexplicit=false")) explicit = false;
            }
            dirIdentities.put(rid, new DirIdentity(rid, Json.str(sp, "servicePrincipalType"), explicit, Json.str(sp, "signInAudience")));
            addCredentials(rid, sp.get("passwordCredentials"), "secret");
            addCredentials(rid, sp.get("keyCredentials"), "certificate");
        }
        for (Path f : files("directory", "app-")) {
            Optional<String> rid = oidOfFile(f, "app-").flatMap(mapping::byObjectId).map(LabMapping.Identity::researchId);
            if (rid.isEmpty()) { drop("directory files"); continue; }
            Map<?, ?> app = Json.obj(Json.read(f), "app");
            if (Json.str(app, "id") != null) idToRid.put(Pseudonymiser.normalise(Json.str(app, "id")), rid.get());
            if (Json.str(app, "signInAudience") != null) appSignInAudience.put(rid.get(), Json.str(app, "signInAudience"));
        }
        for (String[] kind : new String[][]{{"secrets-", "secret"}, {"certs-", "certificate"}})
            for (Path f : files("directory", kind[0])) {
                Optional<String> rid = oidOfFile(f, kind[0]).flatMap(mapping::byObjectId).map(LabMapping.Identity::researchId);
                if (rid.isEmpty()) { drop("directory files"); continue; }
                ridsWithCredFiles.add(rid.get());
                addCredentials(rid.get(), Json.read(f), kind[1]);
            }
        for (Path f : files("directory", "fic-")) {
            Optional<String> rid = oidOfFile(f, "fic-").flatMap(mapping::byObjectId).map(LabMapping.Identity::researchId);
            if (rid.isEmpty()) { drop("directory files"); continue; }
            ridsWithFicFile.add(rid.get());
            for (Map<?, ?> r : Json.rows(Json.read(f), "fic")) fics.add(fic(rid.get(), false, r));
        }
        for (Path f : files("directory", "owners-")) {
            Optional<String> rid = oidOfFile(f, "owners-").flatMap(mapping::byObjectId).map(LabMapping.Identity::researchId);
            if (rid.isEmpty()) { drop("directory files"); continue; }
            ridsWithOwnerFile.add(rid.get());
            for (Map<?, ?> r : Json.rows(Json.read(f), "owners")) {
                String type = Optional.ofNullable(Json.str(r, "odataType")).orElse("").toLowerCase(Locale.ROOT);
                String kind = type.contains("user") ? "user" : type.contains("serviceprincipal") ? "service principal"
                        : type.contains("group") ? "group" : "other";
                String ownerId = Json.str(r, "id");
                String label = ownerId == null ? null : pz.label(kind.equals("user") ? Pseudonymiser.Field.UPN : Pseudonymiser.Field.PRINCIPAL, ownerId);
                owners.add(new Owner(rid.get(), label, kind, Json.bool(r, "accountEnabled")));
            }
        }
        Map<String, String> graphRoles = new HashMap<>();
        String graphSpId = null;
        Path gr = dir.resolve("directory/graph-approles.json");
        if (Files.isRegularFile(gr)) {
            Map<?, ?> g = Json.obj(Json.read(gr), "graph-approles");
            graphSpId = Json.str(g, "id");
            for (Map<?, ?> r : Json.rows(g.get("appRoles"), "appRoles"))
                if (Json.str(r, "id") != null) graphRoles.put(Pseudonymiser.normalise(Json.str(r, "id")), Json.str(r, "value"));
        }
        for (Path f : files("directory", "approles-")) {
            Optional<String> rid = oidOfFile(f, "approles-").flatMap(mapping::byObjectId).map(LabMapping.Identity::researchId);
            if (rid.isEmpty()) { drop("directory files"); continue; }
            ridsWithAppRoles.add(rid.get());
            for (Map<?, ?> r : Json.rows(Json.read(f), "approles")) {
                String roleId = Json.str(r, "appRoleId"), resId = Json.str(r, "resourceId");
                boolean graph = resId != null && graphSpId != null && Pseudonymiser.normalise(resId).equals(Pseudonymiser.normalise(graphSpId));
                String name = graph && roleId != null ? graphRoles.get(Pseudonymiser.normalise(roleId)) : null;
                grants.add(new Grant(rid.get(), "graph_app_role_classes",
                        name != null ? name : "unresolved app role " + (roleId == null ? "" : pz.label(Pseudonymiser.Field.ROLE, roleId)),
                        "tenant", null, null));
            }
        }
        for (Path f : files("directory", "dirroles-")) {
            Optional<String> rid = oidOfFile(f, "dirroles-").flatMap(mapping::byObjectId).map(LabMapping.Identity::researchId);
            if (rid.isEmpty()) { drop("directory files"); continue; }
            ridsWithDirRoles.add(rid.get());
            for (Map<?, ?> r : Json.rows(Json.read(f), "dirroles")) {
                String scope = Json.str(r, "directoryScopeId");
                grants.add(new Grant(rid.get(), "directory_role_classes", Json.str(r, "roleName"),
                        scope == null || scope.equals("/") ? "tenant" : "directory-scoped", null, null));
            }
        }
    }

    private void addCredentials(String rid, Object list, String kind) {
        for (Map<?, ?> c : Json.rows(list, "credentials")) {
            String keyId = Json.str(c, "keyId");
            String key = keyId == null ? null : pz.label(Pseudonymiser.Field.KEY, keyId);
            if (key != null && credentials.stream().anyMatch(x -> x.rid().equals(rid) && key.equals(x.keyLabel()))) continue;
            credentials.add(new Credential(rid, kind, key, time(Json.str(c, "startDateTime")), time(Json.str(c, "endDateTime"))));
        }
    }

    private Fic fic(String rid, boolean fromArm, Map<?, ?> r) {
        String issuer = Optional.ofNullable(Json.str(r, "issuer")).orElse("").toLowerCase(Locale.ROOT);
        String subject = Optional.ofNullable(Json.str(r, "subject")).orElse("");
        String sl = subject.toLowerCase(Locale.ROOT);
        String kind = issuer.contains("vstoken") ? "CI service (Azure DevOps)"
                : issuer.contains("token.actions.githubusercontent.com") ? "CI service (GitHub Actions)"
                : issuer.contains("login.microsoftonline.com") && sl.contains("/sc/") ? "CI service (Azure DevOps, Entra issuer)"
                : issuer.contains("login.microsoftonline.com") ? "Entra tenant"
                : issuer.contains("oidc") || issuer.contains("kubernetes") || issuer.contains("aks") ? "Kubernetes or other OIDC"
                : issuer.isEmpty() ? "none" : "other";
        String scope = sl.contains("*") ? "wildcard"
                : sl.startsWith("sc://") || sl.contains("/sc/") ? "one service connection"
                : sl.startsWith("repo:") && sl.contains(":pull_request") ? "pull requests"
                : sl.startsWith("repo:") ? "one repository branch, tag or environment"
                : sl.startsWith("system:serviceaccount:") ? "one service account"
                : sl.isEmpty() ? "none" : "other";
        return new Fic(rid, fromArm, kind, scope, subject.isEmpty() ? null : pz.label(Pseudonymiser.Field.SUBJECT, subject),
                Json.list(r.get("audiences"), "audiences").size());
    }

    private void loadArm() {
        Path armDir = dir.resolve("arm");
        if (!Files.isDirectory(armDir)) return;
        present.add(LabSource.ARM);
        Set<String> seen = new HashSet<>();
        for (Path f : files("arm", "roles-")) {
            Optional<String> rid = oidOfFile(f, "roles-").flatMap(mapping::byObjectId).map(LabMapping.Identity::researchId);
            if (rid.isEmpty()) { drop("arm files"); continue; }
            for (Map<?, ?> r : Json.rows(Json.read(f), "roles")) {
                Optional<String> principal = rid(Json.str(r, "principalId"));
                if (principal.isEmpty() || !principal.get().equals(rid.get())) { drop("role assignments"); continue; }
                String id = Optional.ofNullable(Json.str(r, "id")).orElse(f.getFileName() + "#" + seen.size());
                if (!seen.add(Pseudonymiser.normalise(id))) continue;
                String scope = Optional.ofNullable(Json.str(r, "scope")).orElse("");
                grants.add(new Grant(rid.get(), "role_classes", Json.str(r, "roleDefinitionName"), scopeKind(scope),
                        scopeTarget(scope), pz.label(Pseudonymiser.Field.ASSIGNMENT, id)));
            }
        }
        Path ids = armDir.resolve("identities.json");
        if (Files.isRegularFile(ids))
            for (Map<?, ?> r : Json.rows(Json.read(ids), "identities")) {
                Optional<String> rid = rid(Json.str(r, "principalId"));
                if (rid.isEmpty()) { drop("identities"); continue; }
                umis.put(rid.get(), umiInfo(rid.get(), r));
            }
        for (Path f : files("arm", "umi-")) {
            if (f.getFileName().toString().startsWith("umi-fic-")) continue;
            Optional<String> rid = oidOfFile(f, "umi-").flatMap(mapping::byObjectId).map(LabMapping.Identity::researchId);
            if (rid.isEmpty()) { drop("arm files"); continue; }
            umis.put(rid.get(), umiInfo(rid.get(), Json.obj(Json.read(f), "umi")));
        }
        for (Path f : files("arm", "umi-fic-")) {
            Optional<String> rid = oidOfFile(f, "umi-fic-").flatMap(mapping::byObjectId).map(LabMapping.Identity::researchId);
            if (rid.isEmpty()) { drop("arm files"); continue; }
            ridsWithUmiFicFile.add(rid.get());
            for (Map<?, ?> r : Json.rows(Json.read(f), "umi-fic")) fics.add(fic(rid.get(), true, r));
        }
        Path rg = armDir.resolve("resources-rg.json");
        if (Files.isRegularFile(rg))
            for (Map<?, ?> r : Json.rows(Json.read(rg), "resources-rg")) {
                Optional<String> sys = rid(Json.str(r, "systemPrincipalId"));
                List<String> uas = new ArrayList<>();
                for (Object o : Json.list(r.get("userAssigned"), "userAssigned")) rid(String.valueOf(o)).ifPresent(uas::add);
                if (sys.isEmpty() && uas.isEmpty()) { drop("hosting resources"); continue; }
                List<?> tags = Json.list(r.get("tags"), "tags");
                hosts.add(new HostLink(resourceLabel(Json.str(r, "id")), Json.str(r, "type"), sys.orElse(null), List.copyOf(uas),
                        tags.size(), tags.stream().anyMatch(x -> String.valueOf(x).toLowerCase(Locale.ROOT).contains("owner"))));
            }
        for (Path f : files("arm", "resource-t")) {
            Map<?, ?> r = Json.obj(Json.read(f), "resource");
            String label = resourceLabel(Json.str(r, "id"));
            String k = f.getFileName().toString().replace("resource-t", "").replace(".json", "");
            Integer restrictions = null; String webDefault = null;
            Path acc = armDir.resolve("access-t" + k + ".json");
            if (Files.isRegularFile(acc)) {
                Map<?, ?> a = Json.obj(Json.read(acc), "access");
                restrictions = Json.integer(a, "restrictions");
                webDefault = Json.str(a, "defaultAction");
            }
            resources.put(label, new ResourceInfo(label, Json.str(r, "type"), Json.str(r, "publicNetworkAccess"),
                    Json.str(r, "defaultAction"), Json.bool(r, "allowBlobPublicAccess"), Json.integer(r, "privateEndpoints"),
                    restrictions, webDefault));
        }
    }

    private UmiInfo umiInfo(String rid, Map<?, ?> r) {
        List<?> tags = Json.list(r.get("tags"), "tags");
        return new UmiInfo(rid, tags.size(), tags.stream().anyMatch(x -> String.valueOf(x).toLowerCase(Locale.ROOT).contains("owner")));
    }

    String scopeKind(String scope) {
        String s = Pseudonymiser.normalise(scope);
        if (s.equals("/") || s.startsWith("/providers/microsoft.management/managementgroups")) return "management-group";
        Matcher m = SCOPE.matcher(s);
        if (!m.matches()) return "other";
        if (!m.group(1).equals(mapping.subscriptionId())) return "other-subscription";
        if (m.group(2) == null) return "subscription";
        boolean home = m.group(3).equals(mapping.homeResourceGroup());
        if (m.group(4) == null) return home ? "resource-group" : "other-resource-group";
        return home ? "resource" : "other-rg-resource";
    }

    private String scopeTarget(String scope) {
        String s = Pseudonymiser.normalise(scope);
        Matcher m = SCOPE.matcher(s);
        return m.matches() && m.group(4) != null ? resourceLabel(s) : null;
    }

    private void loadLogs() {
        Path logs = dir.resolve("logs");
        for (LabSource src : LabSource.values()) {
            if (!src.isLog()) continue;
            Path f = logs.resolve(src.logName() + ".json");
            if (!Files.isRegularFile(f)) continue;
            present.add(src);
            loadCoverage(src);
            for (Map<?, ?> r : Json.rows(Json.read(f), src.logName())) {
                switch (src) {
                    case SP_SIGNIN, MI_SIGNIN -> loadSignIn(src, r);
                    case AUDIT -> {
                        Optional<String> rid = rid(Json.str(r, "MatchedId"));
                        if (rid.isEmpty()) { drop(src.logName() + " rows"); continue; }
                        String act = Json.str(r, "ActivityDisplayName");
                        if (act != null) observedAuditActivities.add(act);
                        audit.add(new AuditRow(rid.get(), time(Json.str(r, "TimeGenerated")), act));
                    }
                    default -> {
                        Optional<String> rid = rid(Json.str(r, "MatchedId"));
                        if (rid.isEmpty()) { drop(src.logName() + " rows"); continue; }
                        String op = src == LabSource.ACTIVITY ? Json.str(r, "OperationNameValue") : Json.str(r, "OperationName");
                        resourceOps.add(new ResourceOp(src, rid.get(), time(Json.str(r, "TimeGenerated")), op,
                                net(Json.str(r, "CallerIp"), null), resourceLabel(Json.str(r, "ResourceId"))));
                    }
                }
            }
        }
    }

    private void loadSignIn(LabSource src, Map<?, ?> r) {
        Optional<String> rid = rid(Json.str(r, "ServicePrincipalId"));
        if (rid.isEmpty()) { drop(src.logName() + " rows"); return; }
        String result = Json.str(r, "ResultType");
        if (result != null) observedResultTypes.add(result);
        boolean success = result != null && rules.successResultTypes().contains(result);
        String raw = Json.str(r, "ClientCredentialType");
        if (raw != null) observedCredentialTypes.add(raw);
        String fed = Json.str(r, "FederatedCredentialId");
        String kind = src == LabSource.MI_SIGNIN ? "managed" : fed != null ? "federated"
                : raw == null ? null : rules.clientCredentialTypes().getOrDefault(raw, "unmapped");
        String keyId = Json.str(r, "ServicePrincipalCredentialKeyId");
        String thumb = Json.str(r, "ServicePrincipalCredentialThumbprint");
        String key = keyId != null ? pz.label(Pseudonymiser.Field.KEY, keyId)
                : thumb != null ? pz.label(Pseudonymiser.Field.THUMBPRINT, thumb)
                : fed != null ? pz.label(Pseudonymiser.Field.FEDERATED_CREDENTIAL, fed) : null;
        String res = Json.str(r, "ResourceIdentity");
        signIns.add(new SignIn(src, rid.get(), time(Json.str(r, "TimeGenerated")), success, kind, key,
                net(Json.str(r, "IPAddress"), Json.str(r, "AutonomousSystemNumber")), Json.str(r, "Country"),
                res == null ? null : pz.label(Pseudonymiser.Field.APP, res), Json.str(r, "UserAgent")));
    }

    private void loadCoverage(LabSource src) {
        Path f = dir.resolve("coverage/" + src.logName() + ".json");
        if (!Files.isRegularFile(f)) return;
        List<Map<?, ?>> rows = Json.rows(Json.read(f), "coverage");
        Instant earliest = null, latest = null; long n = 0;
        if (!rows.isEmpty()) {
            Map<?, ?> r = rows.get(0);
            earliest = time(Json.str(r, "Earliest"));
            latest = time(Json.str(r, "Latest"));
            Integer c = Json.integer(r, "Rows");
            n = c == null ? 0 : c;
        }
        String table = src == LabSource.KEYVAULT ? kvTable : src == LabSource.SQL ? sqlTable : src.fixedTable();
        Integer retention = null;
        Path rf = dir.resolve("retention/" + table + ".json");
        if (Files.isRegularFile(rf)) retention = Json.integer(Json.obj(Json.read(rf), "retention"), "retentionInDays");
        coverage.put(src, new Coverage(src, retention, earliest, latest, n));
    }

    private void loadDevops() {
        Path f = dir.resolve("devops/endpoints.json");
        if (!Files.isRegularFile(f)) return;
        present.add(LabSource.DEVOPS);
        for (Map<?, ?> r : Json.rows(Json.read(f), "endpoints")) {
            Optional<String> rid = rid(Json.str(r, "spAppId"));
            if (rid.isEmpty()) { drop("devops endpoints"); continue; }
            String id = Json.str(r, "id");
            Boolean all = null;
            if (id != null) {
                Path p = dir.resolve("devops/perm-" + id + ".json");
                if (Files.isRegularFile(p)) all = Json.bool(Json.obj(Json.read(p), "perm"), "allPipelines");
            }
            Fic shape = fic(rid.get(), false, Map.of("issuer", Optional.ofNullable(Json.str(r, "issuer")).orElse(""),
                    "subject", Optional.ofNullable(Json.str(r, "subject")).orElse("")));
            endpoints.add(new DevopsEndpoint(rid.get(), id == null ? null : pz.label(Pseudonymiser.Field.ENDPOINT, id),
                    Json.str(r, "scheme"), shape.issuerKind(), shape.subjectScope(), all));
        }
    }

    private void loadIdp() {
        for (Path f : files("idp", "sp-risk-")) {
            present.add(LabSource.IDP);
            Optional<String> rid = oidOfFile(f, "sp-risk-").flatMap(mapping::byObjectId).map(LabMapping.Identity::researchId);
            if (rid.isEmpty()) { drop("idp files"); continue; }
            ridsWithIdpFile.add(rid.get());
            idpDetections.put(rid.get(), Json.rows(Json.read(f), "idp").size());
        }
    }

    private Net net(String rawIp, String asn) {
        String asnLabel = asn == null ? null : pz.label(Pseudonymiser.Field.ASN, asn);
        boolean azureAsn = asn != null && rules.azureAsns().contains(asn.trim());
        if (rawIp == null) return new Net("none", null, asnLabel);
        String ip = rawIp.trim();
        if (ip.startsWith("[")) ip = ip.substring(1, Math.max(1, ip.indexOf(']')));
        else if (ip.matches("\\d{1,3}(\\.\\d{1,3}){3}:\\d+")) ip = ip.substring(0, ip.lastIndexOf(':'));
        boolean v4 = ip.matches("\\d{1,3}(\\.\\d{1,3}){3}");
        boolean v6 = !v4 && ip.contains(":") && ip.matches("(?i)[0-9a-f:.]+");
        if (!v4 && !v6) return new Net("unparsed", null, asnLabel);
        InetAddress a;
        try { a = InetAddress.getByName(ip); }          // literal only (checked above), so no DNS lookup
        catch (UnknownHostException e) { return new Net("unparsed", null, asnLabel); }
        byte[] b = a.getAddress();
        boolean priv = a.isSiteLocalAddress() || a.isLoopbackAddress() || a.isLinkLocalAddress()
                || (b.length == 4 && (b[0] & 0xff) == 100 && (b[1] & 0xc0) == 64)
                || (b.length == 16 && (b[0] & 0xfe) == 0xfc);
        String cls = priv ? "private" : azureAsn ? "azure" : "public";
        String netKey;
        if (b.length == 4) netKey = (b[0] & 0xff) + "." + (b[1] & 0xff) + "." + (b[2] & 0xff) + ".0/24";
        else netKey = String.format("%02x%02x:%02x%02x:%02x%02x::/48", b[0], b[1], b[2], b[3], b[4], b[5]);
        return new Net(cls, pz.label(Pseudonymiser.Field.NETWORK, netKey), asnLabel);
    }

    private static Instant time(String s) {
        if (s == null) return null;
        // az CLI writes an empty aggregate (min/max over zero rows) as "None"; treat it, "null" and blank as no time.
        String v = s.trim();
        if (v.isEmpty() || v.equalsIgnoreCase("none") || v.equalsIgnoreCase("null")) return null;
        try { return Instant.parse(s.trim().endsWith("Z") || s.contains("+") ? s.trim() : s.trim() + "Z"); }
        catch (DateTimeParseException e) {
            try { return java.time.OffsetDateTime.parse(s.trim()).toInstant(); }
            catch (DateTimeParseException e2) { throw new IllegalStateException("Unreadable timestamp in export"); }
        }
    }

    private static String sha256(byte[] bytes) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)); }
        catch (NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }

    /** Thrown when an export holds a secret value; the export must be deleted, not parsed. */
    public static final class SecretInExportException extends IllegalStateException {
        public SecretInExportException(String message) { super(message); }
    }
}
