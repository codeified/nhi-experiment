package com.nhi.experiment.models.report5;

import java.util.Arrays;

/** Canonical 18-sub-signal taxonomy for the NHI5 six-dimension model. */
public enum SignalDefinition {
    D1_1_CRYPTOGRAPHIC_MECHANISM_STRENGTH("D1.1", "Cryptographic Mechanism Strength", ParentDimension.D1_AUTHENTICATION_CREDENTIAL),
    D1_2_VALIDITY_LIFESPAN_ROTATION_GAPS("D1.2", "Validity Lifespan & Rotation Gaps", ParentDimension.D1_AUTHENTICATION_CREDENTIAL),
    D1_3_CREDENTIAL_SHARING_MULTI_TENANT_REUSE("D1.3", "Credential Sharing & Multi-Tenant Reuse Context", ParentDimension.D1_AUTHENTICATION_CREDENTIAL),
    D2_1_INFRASTRUCTURE_WORKLOAD_ASSOCIATION_TRACKING("D2.1", "Infrastructure & Workload Association Tracking", ParentDimension.D2_CONFIGURATION_LIFECYCLE),
    D2_2_GOVERNANCE_METADATA_OWNERSHIP_ATTRIBUTION("D2.2", "Governance, Metadata, & Ownership Attribution", ParentDimension.D2_CONFIGURATION_LIFECYCLE),
    D2_3_OPERATIONAL_INACTIVITY_DORMANCY("D2.3", "Operational Inactivity & Dormancy", ParentDimension.D2_CONFIGURATION_LIFECYCLE),
    D2_4_CERTIFICATE_CRYPTOGRAPHIC_LIFECYCLE_FAILURE("D2.4", "Certificate Cryptographic Lifecycle Failure", ParentDimension.D2_CONFIGURATION_LIFECYCLE),
    D3_1_VOLUMETRIC_RATE_ANOMALY_DRIVERS("D3.1", "Volumetric & Rate Anomaly Drivers", ParentDimension.D3_BEHAVIOR_SECURITY_FINDINGS),
    D3_2_API_SEQUENCE_METHOD_DEVIATIONS("D3.2", "API Sequence & Method Deviations", ParentDimension.D3_BEHAVIOR_SECURITY_FINDINGS),
    D3_3_NETWORK_LOCATION_GEOGRAPHIC_ANOMALIES("D3.3", "Network Location & Geographic Anomalies", ParentDimension.D3_BEHAVIOR_SECURITY_FINDINGS),
    D3_4_AI_AGENT_API_EXECUTION_TOOL_AUTHORITY_DEVIATION("D3.4", "Autonomous AI-Agent API Execution & Tool-Authority Deviation", ParentDimension.D3_BEHAVIOR_SECURITY_FINDINGS),
    D4_1_ENTITLEMENT_SCOPE_ROLE_ASSIGNMENT_EXTENT("D4.1", "Permission Depth & Effective Capability", ParentDimension.D4_EFFECTIVE_ACCESS_CAPABILITY),
    D4_2_ENVIRONMENTAL_CROSS_BOUNDARY_ENTITLEMENTS("D4.2", "Boundary-Crossing Topology", ParentDimension.D4_EFFECTIVE_ACCESS_CAPABILITY),
    D5_1_NETWORK_BOUNDARY_VULNERABILITY_ISOLATION_STATES("D5.1", "Network Boundary Vulnerability & Isolation States", ParentDimension.D5_EXPOSURE_UNAUTHORIZED_USE_PATH),
    D5_2_CODE_LOGS_ASSET_DISCOVERY_LEAKS("D5.2", "Credential Leakage & Unauthorized Access to Secrets", ParentDimension.D5_EXPOSURE_UNAUTHORIZED_USE_PATH),
    D5_3_FEDERATION_TRUST_EXPOSURE_PATHS("D5.3", "Federation & Trust Exposure Paths", ParentDimension.D5_EXPOSURE_UNAUTHORIZED_USE_PATH),
    D6_1_TARGET_SYSTEM_CRITICALITY_DEPENDENCY_BREADTH("D6.1", "Target System Criticality & Dependency Breadth", ParentDimension.D6_POTENTIAL_IMPACT_BLAST_RADIUS),
    D6_2_OPERATIONAL_CONSEQUENCES_ASSET_LOSS_DESTRUCTION("D6.2", "Operational Consequences of Asset Loss / Destruction", ParentDimension.D6_POTENTIAL_IMPACT_BLAST_RADIUS);

    private final String id;
    private final String displayName;
    private final ParentDimension parent;

    SignalDefinition(String id, String displayName, ParentDimension parent) {
        this.id = id;
        this.displayName = displayName;
        this.parent = parent;
    }

    public String id() { return id; }
    public String displayName() { return displayName; }
    public ParentDimension parent() { return parent; }

    public static SignalDefinition fromId(String id) {
        return Arrays.stream(values())
                .filter(signal -> signal.id.equalsIgnoreCase(id))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown signal id: " + id));
    }
}
