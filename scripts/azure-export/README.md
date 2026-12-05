# Azure lab export (export-then-parse)

Status: built 2026-11-14 for the Azure lab protocol (proposal P-063, **PROPOSED, not frozen**). The extraction rule
set it feeds is **draft, not frozen**. Nothing here has been run against any tenant. No agent connects to Azure.
Only the researcher runs the export, under their own interactive sign-in.

## Resource-group-only rule (researcher, 2026-11-19)
Every ARM read, target, the Log Analytics workspace and every resource-log row must sit inside the one lab resource
group of the one lab subscription in the config; the script stops otherwise. The ten identities are Entra objects with
no resource group, so they are read by allow-listed object ID only. Not read: subscription diagnostic settings, Entra
diagnostic settings, service-principal risk detections and Azure DevOps (sources absent from the export are coded M).

## How it works
1. **Export (researcher).** `export-lab.sh` makes read-only Azure CLI calls about the allow-listed identities
   (NHI01-NHI10) and their listed targets. It writes raw JSON to a folder **outside the repository**. The raw export
   holds real IDs, so it never enters git, `results/` or chat.
2. **Parse (Java, local files only).** `com.nhi.experiment.azure.LabExtractionRunner` reads that folder. It
   pseudonymises every identifier (HMAC-SHA-256, key outside the repository) and applies the draft rule set
   (`src/main/resources/azure/lab-rules-draft.json`). It then writes lab cards L01-L10 for the baseline view, the
   telemetry-only view and each replay DG1-DG9. Every output passes a leak check before anything is written.

## Generated traffic (researcher go-ahead 2026-11-19)
The lab is new, so sign-in and resource logs are thin. `generate-traffic.sh` makes each identity do a few harmless
READ calls of its normal kind on its own targets, before the cut-off, so the export has activity to read. The
researcher runs it; no agent does.
- **Plan**: `local/traffic-plan.txt` (template `templates/traffic-plan.example.txt`): one call per line. Allowed
  operations: a token only (leaves a sign-in record; used for SQL), Key Vault secret list (names and dates, no
  values), blob list, resource list in the lab resource group, Graph read. Nothing else passes the plan check.
- **Laptop mode** (`--mode laptop`): service principals with a secret (from the Keychain item `nhi-lab-NHIxx` or a
  hidden prompt) or a certificate (PEM outside the repository). The certificate path uses a temporary, isolated az
  profile, so your own az sign-in is untouched.
- **Host mode** (`--mode host`): managed identities can only get tokens on their own host. Copy the script, a copy
  of `lab.env` holding only TENANT_ID, SUBSCRIPTION_ID and RESOURCE_GROUP, and the plan lines for that host to the
  App Service or Function console (or VM shell) and run it there.
- **NHI03** (federated): run its Azure DevOps pipeline by hand.
- **Ledger** (`--ledger`, outside the repository): UTC time, research ID, operation, HTTP status, for each call.
  The analysis marks this activity as **generated traffic**; behaviour signals from it are researcher-made, not
  natural, and are reported that way (protocol section 9).
- **Rules**: GET only (the token request is the one POST); bodies discarded; tokens and secrets never printed or
  stored; never use NHI08's delete rights or NHI09's admin rights; leave out identities designed to be dormant; no
  planted anomalies, leaks or human use (those need their own go-ahead, Q83).
- **Suggested schedule**: once or twice a day for 7 to 14 days before the cut-off, at regular times. Always
  `--dry-run` first.

## Files
| File | Where the filled copy lives | Git |
|---|---|---|
| `templates/lab.env.example`: tenant, subscription, resource group, workspace, cut-off, window, DevOps | `local/lab.env` or outside the repository | `local/` is git-ignored |
| `templates/allow-list.example.txt`: object IDs of NHI01-NHI10 | `local/allow-list.txt` or outside | ignored |
| `templates/targets.example.txt`: ARM resource IDs of the listed targets and hosts | `local/targets.txt` or outside | ignored |
| `templates/mapping.example.json`: object ID to NHIxx, resource ID to APPxx, home resource group, custom domains | **outside the repository**, beside the key | never in git |
| `templates/declared.example.json`: declared inputs transcribed from the committed register (research IDs only) | anywhere; it holds no Azure identifiers | may be committed |

The script refuses an input file that is inside the repository unless git ignores it. It refuses an export folder
inside the repository. It stops if the allow-list is empty or has more than ten IDs.

## Read-only roles the export identity needs
Grant these to the account you sign in with for the export. A dedicated read-only user in the lab tenant is best,
because checklist item 2 (register 3.4) asks that no write role be active during the export.

| Scope | Role | Used by |
|---|---|---|
| Lab resource group (and any listed target in another resource group) | **Reader** (Azure RBAC) | role assignments, identities, resources, network properties, web access restrictions, diagnostic settings. Reader cannot list app settings (that needs a list action Reader does not have) |
| Log Analytics workspace | **Log Analytics Reader** | all log queries, table retention |
| Entra ID (lab tenant) | **Directory Readers** | service principals, applications, credential metadata, federated credentials, owners, app role and directory role assignments |
| Entra ID | **Reports Reader** (protocol 12) | not used by any call in this script (sign-ins are read from the workspace); keep it only if the protocol requires it |

Not needed, and not to be granted: any Key Vault, storage or SQL **data-plane** role; Contributor or Owner; any
Entra administrator role.
UNCONFIRMED (no Microsoft page read): whether Directory Readers can read `roleManagement/directory/roleAssignments`,
and which role reads Entra diagnostic settings and Azure DevOps pipeline permissions. A refused read is written to
`errors.txt`, its file is left absent, and the parser codes that source as missing (M), never as normal.

## Commands it runs (all read-only; the plan is printed first)
Run with `--plan-only` to see the exact list with your values, without any call. Values in braces come from
earlier read-only calls in the same plan.
- `az account show`, `az version`: confirm the signed-in tenant and subscription match the config. The script
  never logs in.
- `az ad sp show` (projected: no credential hints), `az ad app show` (projected), `az ad app credential list`
  and `--cert` (key ID and dates only), `az ad app federated-credential list`, `az ad sp owner list`.
- `az rest --method get` for Graph `servicePrincipals/{id}/appRoleAssignments`,
  `roleManagement/directory/roleAssignments`, optional `identityProtection/servicePrincipalRiskDetections`. Only these GET URLs are allowed.
- `az role assignment list --assignee {id} --scope {RG or target} --include-inherited`.
- `az identity list`, `az identity show`, `az identity federated-credential list`.
- `az resource list --resource-group` (filtered to resources whose identity is allow-listed), `az resource show`
  (network properties only), `az webapp config access-restriction show`.
- `az monitor diagnostic-settings list`, `az monitor diagnostic-settings subscription list`.
- `az monitor log-analytics workspace table show` (retention), and `az monitor log-analytics query` for aggregate
  coverage and allow-listed rows. Tables: AADServicePrincipalSignInLogs, AADManagedIdentitySignInLogs, AuditLogs,
  AzureActivity, Key Vault AuditEvent and SQL audit (in AzureDiagnostics by default), StorageBlobLogs. Rows are
  limited to `T - W < TimeGenerated <= T`, and only named columns are projected (no request URIs, statements,
  secret names or user names).
- `az devops service-endpoint list` (projected fields), `az devops invoke --http-method GET` (pipeline permissions).

## Commands it never runs
The wrapper `ro_az` refuses anything not on its read-only allow-list, and anything matching the deny-list. A unit
test (`ExportScriptGuardTest`) checks the script text for each of these:
`az webapp config appsettings list`, any `connection-string` command, `az keyvault secret|key|certificate ...`,
`az storage blob|file|queue|table ...`, `az storage account keys list`, `show-connection-string`,
`get-shared-keys`, `list-publishing-profiles`, `get-access-token`, `credential reset`, `--show-secrets`,
`az sql db query`, any `functionapp` command, `az login`, and any create, update, delete, set or assign command.

## Steps for the researcher
1. Install: Azure CLI; the `azure-devops` CLI extension if DevOps is in scope; JDK 21+ (the IntelliJ-bundled Maven
   builds the parser).
2. Grant the roles above to the export account. Sign in yourself: `az login --tenant <lab tenant>`, then select the
   lab subscription.
3. Fill `local/lab.env`, `local/allow-list.txt` and `local/targets.txt` from the templates. Fill the mapping file
   outside the repository.
4. Create the key once (32 random bytes). Store it in your keychain or password manager, never in the repository.
   At run time, expose it through one of: `NHI_LAB_HMAC_KEY` (hex or base64), `NHI_LAB_HMAC_KEY_FILE` (a path
   outside the repository) or `NHI_LAB_HMAC_KEYCHAIN_SERVICE` (macOS keychain service name).
5. `scripts/azure-export/export-lab.sh --config local/lab.env --allow-list local/allow-list.txt --targets local/targets.txt --out <folder outside the repository> --plan-only`,
   then the same without `--plan-only` (type YES).
6. Parse (only after the rules are frozen, protocol step 3):
   `mvn -q compile` then
   `java -cp target/classes com.nhi.experiment.azure.LabExtractionRunner --export=<folder> --mapping=<mapping> --declared=<declared> --out=results/<date>-azure-lab-extraction`.
7. Record the export files' SHA-256s (written to `run_manifest.json` under pseudonymised names) and keep the raw
   export outside the repository until study end.
