package com.nhi.experiment.azure;

/** The named evidence sources of the export (protocol section 4 source keys). Replays exclude them by name. */
public enum LabSource {
    SP_SIGNIN("SP-SI", "sp_signin", "AADServicePrincipalSignInLogs"),
    MI_SIGNIN("MI-SI", "mi_signin", "AADManagedIdentitySignInLogs"),
    AUDIT("AUD", "audit", "AuditLogs"),
    ACTIVITY("ACT", "activity", "AzureActivity"),
    KEYVAULT("KV", "keyvault", null),
    STORAGE("STG", "storage", "StorageBlobLogs"),
    SQL("SQL", "sql", null),
    DIRECTORY("CFG", null, null),
    ARM("ARM", null, null),
    DEVOPS("ADO", null, null),
    IDP("IDP", null, null),
    DECLARED("DES", null, null),
    /** The researcher's read-only database catalog check (research IDs only); never removed by a replay. */
    CATALOG("CAT", null, null);

    private final String key;
    private final String logName;
    private final String fixedTable;

    LabSource(String key, String logName, String fixedTable) {
        this.key = key;
        this.logName = logName;
        this.fixedTable = fixedTable;
    }

    /** Protocol source key, for example "SP-SI". */
    public String key() { return key; }
    /** True for Log Analytics tables (coverage test applies). */
    public boolean isLog() { return logName != null; }
    /** File stem under logs/ and coverage/. */
    public String logName() { return logName; }
    /** Table name for the retention file; Key Vault and SQL tables come from the export manifest. */
    public String fixedTable() { return fixedTable; }
}
