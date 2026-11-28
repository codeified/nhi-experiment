package com.nhi.experiment.azure;

import java.nio.file.Path;
import java.util.*;

/**
 * The configurable extraction rule set (default: {@code /azure/lab-rules-draft.json}, version "lab-rules-draft-0.1",
 * status "draft, not frozen"). The rule set holds every table and cut-off the extractor uses; the extractor holds
 * none of its own.
 */
public final class RuleSet {

    public static final String DEFAULT_RESOURCE = "/azure/lab-rules-draft.json";

    /** One role-table entry. */
    /**
     * One role-table entry. {@code dataRead}: the role reads data-plane content, so it counts as a sensitive read when the
     * target's declared sensitivity is confidential or regulated (Accepted 2026-11-24, D4.1 part 1). {@code actions}: the
     * data-plane action classes (read, update, delete) the role allows; null = not listed, so no surplus is claimed from it.
     */
    public record RoleClass(int capabilityClass, boolean escalation, boolean sensitiveRead, boolean dataRead, Set<String> actions) { }

    private final Map<?, ?> root;

    private RuleSet(Map<?, ?> root) {
        this.root = root;
        if (version() == null || status() == null) throw new IllegalStateException("Rule set needs version and status");
    }

    public static RuleSet loadDefault() { return new RuleSet(Json.obj(Json.readResource(DEFAULT_RESOURCE), "rules")); }
    public static RuleSet load(Path path) { return new RuleSet(Json.obj(Json.read(path), "rules")); }

    public String version() { return Json.str(root, "version"); }
    public String status() { return Json.str(root, "status"); }
    public int windowDays() { return Json.integer(root, "window_days"); }
    public int coverageSlackDays() { return Json.integer(root, "coverage_slack_days"); }
    public int baselineDays() { return Json.integer(root, "baseline_days"); }
    public int dg6DelayMinutes() { return Json.integer(root, "dg6_delay_minutes"); }
    public boolean idpFeedLicensed() { return Boolean.TRUE.equals(Json.bool(root, "idp_feed_licensed")); }
    public boolean d42NoCrossingIsZero() { return Boolean.TRUE.equals(Json.bool(root, "d42_no_crossing_is_zero")); }
    /** Q130 (Accepted 2026-11-25): score for a research identity's active secret valid over d12_secret_over_days or with no end date; null = rule absent. */
    public Integer d12LongLivedSecretScore() { return root.containsKey("d12_long_lived_secret_score") ? Json.integer(root, "d12_long_lived_secret_score") : null; }
    public int d12SecretOverDays() { return root.containsKey("d12_secret_over_days") ? Json.integer(root, "d12_secret_over_days") : 90; }
    public Set<String> d12ScoredResearchIds() { return root.containsKey("d12_scored_research_ids") ? Set.copyOf(strings("d12_scored_research_ids")) : Set.of(); }
    public Integer d41SensitiveReadScore() { return Json.integer(root, "d41_sensitive_read_score"); }

    public List<Integer> dg5Windows() {
        return Json.list(root.get("dg5_windows"), "dg5_windows").stream().map(o -> ((Number) o).intValue()).toList();
    }

    public Set<String> successResultTypes() { return Set.copyOf(strings("success_result_types")); }
    public List<String> credentialStrengthOrder() { return strings("credential_strength_order"); }
    public Set<String> credentialChangeActivities() { return Set.copyOf(strings("credential_change_activities")); }
    public List<String> interactiveUserAgentSubstrings() { return strings("interactive_user_agent_substrings"); }
    public Set<String> azureAsns() { return Set.copyOf(strings("azure_asns")); }
    public List<String> leakCheckAllowedTokens() { return strings("leak_check_allowed_tokens"); }

    public Map<String, String> clientCredentialTypes() {
        Map<String, String> m = new HashMap<>();
        Json.obj(root.get("client_credential_types"), "client_credential_types").forEach((k, v) -> m.put(String.valueOf(k), String.valueOf(v)));
        return m;
    }

    /** Mechanism score for a credential kind; null = not scored. */
    public Integer mechanismScore(String kind) {
        return Json.integer(Json.obj(root.get("credential_mechanism_scores"), "credential_mechanism_scores"), kind);
    }

    /** Identity types whose cell is fixed by type for a signal (empty if none), and the reason. */
    public Set<String> typeFixed(String signalId) {
        Map<?, ?> tf = Json.obj(root.get("type_fixed"), "type_fixed");
        Object e = tf.get(signalId);
        if (e == null) return Set.of();
        Set<String> s = new HashSet<>();
        for (Object o : Json.list(Json.obj(e, signalId).get("types"), signalId)) s.add(String.valueOf(o));
        return s;
    }

    public String typeFixedReason(String signalId) {
        return Json.str(Json.obj(Json.obj(root.get("type_fixed"), "type_fixed").get(signalId), signalId), "reason");
    }

    public Optional<RoleClass> roleClass(String table, String name) {
        Object entry = Json.obj(root.get(table), table).get(name);
        if (entry == null) return Optional.empty();
        Map<?, ?> m = Json.obj(entry, name);
        String cls = Json.str(m, "class");
        if (cls == null || !cls.matches("C[0-4]")) throw new IllegalStateException("Bad class for " + name);
        Set<String> actions = m.get("actions") == null ? null
                : Json.list(m.get("actions"), name + ".actions").stream().map(String::valueOf).collect(java.util.stream.Collectors.toUnmodifiableSet());
        return Optional.of(new RoleClass(cls.charAt(1) - '0', Boolean.TRUE.equals(Json.bool(m, "escalation")),
                Boolean.TRUE.equals(Json.bool(m, "sensitive_read")), Boolean.TRUE.equals(Json.bool(m, "data_read")), actions));
    }

    /** D4.1 score for a capability class; null = not scored. */
    public Integer d41Score(int capabilityClass) {
        return Json.integer(Json.obj(root.get("d41_scores"), "d41_scores"), "C" + capabilityClass);
    }

    public Integer d61TierScore(String tier) {
        return tier == null ? null : Json.integer(Json.obj(root.get("d61_tier_scores"), "d61_tier_scores"), tier);
    }

    public Integer d62CategoryScore(String category) {
        return category == null ? null : Json.integer(Json.obj(root.get("d62_category_scores"), "d62_category_scores"), category);
    }

    /** True if a declared asset-consequence value is one the Accepted asset-consequence ruling allows (Appendix A8 D6.2 anchors 50 and 75). */
    public boolean d62DeclaredValueAllowed(Integer v) {
        if (v == null || root.get("d62_declared_scores") == null) return false;
        return Json.list(root.get("d62_declared_scores"), "d62_declared_scores").stream().anyMatch(x -> x instanceof Number n && n.intValue() == v);
    }

    private List<String> strings(String key) {
        return Json.list(root.get(key), key).stream().map(String::valueOf).toList();
    }
}
