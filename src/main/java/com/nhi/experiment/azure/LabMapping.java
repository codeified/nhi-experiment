package com.nhi.experiment.azure;

import java.nio.file.Path;
import java.util.*;

/**
 * The private mapping file (outside the repository, beside the key; register section 3.2): Azure object IDs to
 * NHI01-NHI10, resource IDs to APP01-APP08, each identity's listed targets, the home resource group, the tenant
 * and subscription, and any custom domains for the leak check. The identities listed here are the parser's
 * allow-list: every record about any other principal is dropped.
 */
public final class LabMapping {

    public record Identity(String researchId, String objectId, List<String> targets) { }

    private final String tenantId, subscriptionId, homeResourceGroup;
    private final List<String> customDomains;
    private final Map<String, Identity> byObjectId = new LinkedHashMap<>();
    private final Map<String, String> resourceToResearch = new LinkedHashMap<>();
    private final Map<String, String> researchToResource = new LinkedHashMap<>();

    public LabMapping(String tenantId, String subscriptionId, String homeResourceGroup, List<String> customDomains,
                      List<Identity> identities, Map<String, String> resources) {
        this.tenantId = Pseudonymiser.normalise(tenantId);
        this.subscriptionId = Pseudonymiser.normalise(subscriptionId);
        this.homeResourceGroup = Pseudonymiser.normalise(homeResourceGroup);
        this.customDomains = List.copyOf(customDomains);
        for (Identity i : identities) {
            if (!i.researchId().matches("NHI(0[1-9]|10)"))
                throw new IllegalStateException("Research ID must be NHI01-NHI10 (scope ruling): " + i.researchId());
            if (byObjectId.values().stream().anyMatch(x -> x.researchId().equals(i.researchId())))
                throw new IllegalStateException("Duplicate research ID in mapping: " + i.researchId());
            if (byObjectId.put(Pseudonymiser.normalise(i.objectId()), i) != null)
                throw new IllegalStateException("Duplicate object ID in mapping");
        }
        resources.forEach((rid, res) -> {
            if (!rid.matches("APP0[1-8]")) throw new IllegalStateException("Resource research ID must be APP01-APP08: " + rid);
            resourceToResearch.put(Pseudonymiser.normalise(res), rid);
            researchToResource.put(rid, Pseudonymiser.normalise(res));
        });
        for (Identity i : identities)
            for (String t : i.targets())
                if (!researchToResource.containsKey(t)) throw new IllegalStateException(i.researchId() + " target not in resources: " + t);
    }

    public static LabMapping load(Path path) {
        Map<?, ?> root = Json.obj(Json.read(path), "mapping");
        List<Identity> ids = new ArrayList<>();
        for (Object o : Json.list(root.get("identities"), "identities")) {
            Map<?, ?> m = Json.obj(o, "identity");
            List<String> targets = Json.list(m.get("targets"), "targets").stream().map(String::valueOf).toList();
            ids.add(new Identity(Json.str(m, "research_id"), Json.str(m, "object_id"), targets));
        }
        Map<String, String> res = new LinkedHashMap<>();
        for (Object o : Json.list(root.get("resources"), "resources")) {
            Map<?, ?> m = Json.obj(o, "resource");
            res.put(Json.str(m, "research_id"), Json.str(m, "resource_id"));
        }
        List<String> domains = Json.list(root.get("custom_domains"), "custom_domains").stream().map(String::valueOf).toList();
        return new LabMapping(Json.str(root, "tenant_id"), Json.str(root, "subscription_id"),
                Json.str(root, "home_resource_group"), domains, ids, res);
    }

    public String tenantId() { return tenantId; }
    public String subscriptionId() { return subscriptionId; }
    public String homeResourceGroup() { return homeResourceGroup; }
    public List<String> customDomains() { return customDomains; }
    public Collection<Identity> identities() { return byObjectId.values(); }
    public Optional<Identity> byObjectId(String objectId) {
        return objectId == null ? Optional.empty() : Optional.ofNullable(byObjectId.get(Pseudonymiser.normalise(objectId)));
    }
    public Optional<String> researchIdOfResource(String resourceId) {
        return resourceId == null ? Optional.empty() : Optional.ofNullable(resourceToResearch.get(Pseudonymiser.normalise(resourceId)));
    }
    /** Lower-cased resource ID of a mapped resource research ID. */
    public Optional<String> resourceOf(String researchId) { return Optional.ofNullable(researchToResource.get(researchId)); }
    public static boolean isArm(String resourceId) { return resourceId != null && resourceId.startsWith("/subscriptions/"); }
}
