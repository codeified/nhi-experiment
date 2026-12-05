# Azure lab: design-intent register template and extraction-rule detail (preparation)

Status: **PROPOSED**, written 2026-11-14 by research-modeler, for the lab protocol (proposal P-063) and its
provenance convention (P-064). Nothing here is accepted or frozen. No agent connected to Azure; no value in this file
comes from the lab. Tags: **[evidence-backed]** = rests on repository text or a cited public source; **[opinion]** =
my judgement. **UNCONFIRMED** = not verified on a public Microsoft page.

## Glossary (IDs appear mainly here)
- **Register**: the researcher's written record, committed before any extraction, of what each lab identity was built
  to be. It is a designer belief, never truth for risk (protocol section 1).
- **Intent card**: the 17-signal input card built from the register. Models are run on it before the snapshot
  (protocol step 2a, "mechanical predictions").
- **Telemetry card**: the card built by the frozen extraction rules from the snapshot. **Telemetry-only card**: the
  same with declared inputs removed (degradation DG9).
- **T**: snapshot cut-off (UTC). **W**: lookback window, 30 days or the table's retention if shorter (rule E0.1).
- Provenance codes (SPEC_v3 section 4): S supported, S0 supported zero, A assumed normal, M missing, R partial range
  (floor set, ceiling open), NA not applicable.
- **Evidence class** (new, this file): **declared** (the register is the only source), **configured** (Azure
  configuration state), **generated traffic** (behaviour the researcher caused, seen in logs).
- Identity types: SPS service principal with secret; SPC with certificate; FED federated; SMI system-assigned managed
  identity; UMI user-assigned managed identity; AGT user-assigned MI used by an AI agent.
- Source keys [SP-SI], [MI-SI], [CFG], [AUD], [UI], [IDP], [WIP], [ACT], [KV], [STG], [SQL], [ARM], [ADO], [AGT],
  [DES], [LAW]: as in the protocol, section 4.
- Questions: independence Q73; register Q75; Key Vault identity name and role Q76; criticality mapping Q77; missing
  anchors Q78 (same gap as Q14, Q35); data handling Q79; licences Q80. New questions from this file: Q88-Q93 (end of
  `OPEN_QUESTIONS.md`, "Azure preparation").
- Capability classes (SPEC_v3 D4.3): C0 single action or resource; C1 bounded read; C2 data-plane modify; C3
  infrastructure or access administration; C4 tenant or root administration.

## 0. How the two coding rules apply here

**Intent cards follow coding rule v2** (researcher's choice, option 2, 2026-11-14) [evidence-backed, DECISIONS.md end]:
- a value the register states → S (or S0 for a stated zero);
- a fact the register explicitly marks "unknown" or "not stated" → M, or R where a stated fact sets a floor;
- a fact the register does not mention → A (assumed normal);
- the one named exception: if "declared required access" is "Not stated", D4.3 follows the arm (A in Arm 1, M in
  Arm 2), as in SPEC_v3 section 2.

To keep "not mentioned" from happening by accident, **every signal row in the template is mandatory** and must hold a
value, "unknown", or "not designed" (= the designer has no intent for it; coded A on the intent card, and recorded as
such) [opinion; question Q91].

**Telemetry cards follow P-064**: S/S0 only when the source covered all of W; R when telemetry sets only a floor; M
when the source is absent, too short, or the anchor needs a baseline the history lacks; NA by the spec; **never A**.
Declared inputs (need, criticality, sensitivity) are coded S with source "declared" and are removed in the
telemetry-only view.

**Known conflict (needs a ruling, Q89):** if the register leaves the need unstated, the arm rule makes D4.3 A in
Arm 1, but P-064 forbids A on telemetry cards. Proposed reading [opinion]: the need is a declared input, not
telemetry, so on telemetry-plus-declared cards the arm rule applies (Arm 1 A, Arm 2 M) and this is recorded as the
only A on any lab card; on telemetry-only cards D4.3 is M in both arms. The conflict does not arise if every
identity has a declared need.

## 1. Design-intent register (template for the researcher)

### 1.1 Register header (fill once)

| Field | Entry |
|---|---|
| Register version and date (UTC) | |
| Author (researcher only; no agent fills values) | |
| Independence statement signed (Q73), date | |
| Entra edition and log categories flowing to the workspace (Q80) | |
| Retention per table (days): SP sign-ins, MI sign-ins, audit, AzureActivity, Key Vault, storage, SQL | |
| Planned cut-off T (UTC) and window W | |
| Changes made to the lab in the 7 days before T (none expected; renames are logged) | |
| Commit hash of this register (filled after commit, before predictions run) | |

### 1.2 Field definitions (one block per identity)

| # | Field | What to write | Feeds |
|---|---|---|---|
| F1 | Research ID | NHI01-NHI10 only. **Never an Azure resource name, object ID or app ID** | key |
| F2 | Identity type | SPS / SPC / FED / SMI / UMI / AGT | E0.4, type-fixed cells |
| F3 | Target app(s) | APP01-APP08 research IDs; name the primary target if more than one | D6 |
| F4 | Declared required access | Capability class C0-C4 **and** in words (actions, scope). Or "Not stated" | D4.3 need |
| F5 | Needs escalation capability? | yes / no: does the task need to grant roles, consent, bindings or mint credentials? | D4.3 = 100 test |
| F6 | Granted access as configured | Each role or permission in words (built-in role name allowed; no resource names), its scope as a research-ID path (for example "APP06 resource", "lab RG", "subscription"), and the class C0-C4 you believe it is | D4.1, D4.2 |
| F7 | Target criticality (0-100) | Your number, and the step it maps to (section 1.3) | D6.1 |
| F8 | Data sensitivity | One of: none / internal / confidential / regulated or highly sensitive; one line why | D6.2 |
| F9 | Credential type and lifetime | secret / certificate / federated / managed (no credential held); configured lifetime in days; created date (day only); rotation planned in W yes/no | D1.1, D1.2 |
| F10 | Owner | owner recorded in Entra yes/no; owner kind (the researcher's admin account, a group, none); tags used | D2.2 |
| F11 | Workload binding | which workload uses it (research ID); is it attached or bound (MI attachment, federated subject) | D2.1 |
| F12 | Traffic plan | what traffic you generated or will generate in W (calls per day, from where: lab host / workstation / pipeline) | D3.x, D1.3, D2.3 |
| F13 | Network intent | public network access on host and target: on / off / restricted | D5.1 |
| F14 | Federation and trust | issuer kind (for example CI service), subject scope (one pipeline / all pipelines), multi-tenant yes/no | D5.3 |
| F15 | Conditions planted on purpose | each condition in one line | protocol 5 |
| F16 | OWASP risk each condition exercises | NHI1-NHI10 (OWASP NHI Top 10, 2025) or ASI03 (OWASP Agentic 2026); "none" for controls | protocol 5 |
| F17 | Twin of | research ID of the matched twin and the one condition that differs, or "none" | twin ordering |
| F18 | Expected risk in words | designer belief (for example "should be top priority because ..."); **never scored, never used as truth** | report only |
| F19 | Signal table | 17 rows, section 1.4 | intent card |

### 1.3 Criticality step (proposed for Q77; not accepted)
- Nearest step on 0/25/50/75/100, ties up [opinion]. For integer inputs: **0-12 → 0; 13-37 → 25; 38-62 → 50;
  63-87 → 75; 88-100 → 100**. Inventory values give 30 → 25, 60 → 50, 80 → 75, 95 → 100.
- Ties cannot occur with integers (the half-way points are 12.5, 37.5, 62.5, 87.5); "ties up" matters only if a
  non-integer is written.
- Script test: `crit_step(x) = 25 * floor(x/25 + 0.5)` for 0 ≤ x ≤ 100; cases 12→0, 13→25, 37→25, 38→50, 62→50,
  63→75, 87→75, 88→100, 100→100.
- **Data sensitivity:** SPEC_v3 defines only the D6.2 anchor at 75 ("regulated or highly sensitive data whose
  exposure requires disclosure, penalties or a regulatory response"). The register category "regulated or highly
  sensitive" maps to 75 [evidence-backed]. Other categories have no written anchor (Q78); the researcher writes an
  intended score on the intent card, and the extraction reports the category as a raw quantity, not scored.

### 1.4 Signal table columns (inside every block)
- **Intended raw quantity**: the measurable fact you built (for example "secret, lifetime 365 days"). Needed so that
  extraction can be compared with intent even where no anchor exists (prediction L6).
- **Intended score**: 0/25/50/75/100, or "unknown" (→ M), "≥ x" (→ R [x, 100]), "not designed" (→ A), NA.
- **Intent-card code**: S / S0 / M / R / A / NA, derived from the score column by section 0 (the researcher may
  leave this to the script).
- **Evidence class**: declared / configured / generated traffic.
- **Expected source**: the source key the extraction should use (section 2).

### 1.5 Worked example (placeholders only; NOT real values)

Fictitious identity **NHI-EX** (not one of NHI01-NHI10). Angle-bracket entries are placeholders.

| # | Entry |
|---|---|
| F1 | NHI-EX |
| F2 | SPS |
| F3 | APP-EX (primary) |
| F4 | C1: read rows of one database; scope: the APP-EX database only |
| F5 | no |
| F6 | `<data-plane writer role>` at "APP-EX resource" (class C2, my belief); `<reader role>` at "lab RG" (C1) |
| F7 | `<0-100>` → step by 1.3 |
| F8 | `<category>`, because `<one line>` |
| F9 | secret; lifetime `<days>`; created `<YYYY-MM-DD>`; no rotation in W |
| F10 | owner recorded: `<yes/no>`; kind `<researcher admin / group / none>` |
| F11 | used by workload `<APP-EX host>`; no native binding (service principal) |
| F12 | `<n>` calls/day from the lab host only |
| F13 | target public access `<on/off/restricted>` |
| F14 | none; single tenant |
| F15 | (a) write granted where read is needed; (b) long secret lifetime |
| F16 | (a) NHI5 Overprivileged NHI; (b) NHI7 Long-Lived Secrets |
| F17 | twin of `<NHI-EY>`, differing only in credential type |
| F18 | "I expect this to be prioritised above its twin because the secret and the write grant both raise hygiene" |

| Signal | Intended raw quantity | Intended score | Code | Evidence class | Expected source |
|---|---|---|---|---|---|
| D1.1 | client secret | 50 (S01-S30 convention, see E-D1.1) | S | configured | [CFG], [SP-SI] |
| D1.2 | lifetime `<days>`, age `<days>` at T, 0 rotations | `<score>` | S | configured | [CFG], [AUD] |
| D1.3 | one host, one user agent, one resource per key | `<score>` | S | generated traffic | [SP-SI] |
| D2.1 | workload exists; no native binding | `<score>` | S | declared + configured | [DES], [ARM] |
| D2.2 | owner `<yes/no>` | `<score>` | S | configured | [CFG] |
| D2.3 | last sign-in within `<days>` of T | `<score>` | S | generated traffic | [SP-SI] |
| D3.1 | `<n>`/day, no baseline | unknown | M | generated traffic | [SP-SI], [SQL] |
| D3.2 | not designed | not designed | A | generated traffic | [SQL] |
| D3.3 | lab host network only | `<score>` | S | generated traffic | [SP-SI] |
| D4.1 | C2 at one resource | `<score>` | S | configured | [ARM] |
| D4.2 | no scope outside lab RG | 0 | S0 | configured | [ARM] |
| D4.3 | granted C2, required C1 → one class above | 50 (SPEC table row 50) | S | declared + configured | [DES], [ARM] |
| D5.1 | target public access `<state>` | `<score>` | S | configured | [ARM] |
| D5.2 | no leak planted | unknown (anchors missing, Q35) | M | configured | [IDP] |
| D5.3 | no federation, single tenant | 0 | S0 | configured | [CFG] |
| D6.1 | criticality `<x>` | step of `<x>` | S | declared | [DES] |
| D6.2 | `<category>` | `<score>` | S | declared | [DES] |

Reading notes for the example: D3.2 "not designed" becomes A on the intent card (coding rule v2: not stated by the
designer) but can never be A on the telemetry card (P-064). D5.2 is "unknown", not 0, because a secret exists and no
written anchor says what 0 means [opinion].

### 1.6 Blocks NHI01-NHI10 (researcher fills; inventory facts from protocol section 5 shown for confirmation only)

Each block has fields F1-F18 (copy the table in 1.2) and the 17-row signal table (columns as in 1.4). The prefilled
"inventory" line is from the protocol and must be confirmed or corrected; it is **not** the register.

#### NHI01
- Inventory (confirm): SPS; target APP06; criticality 95; secret; reader.
- F1-F18: | F2 | F3 | F4 | F5 | F6 | F7 | F8 | F9 | F10 | F11 | F12 | F13 | F14 | F15 | F16 | F17 | F18 | (fill)

| Signal | Intended raw | Intended score | Code | Evidence class | Expected source |
|---|---|---|---|---|---|
| D1.1 | | | | | |
| D1.2 | | | | | |
| D1.3 | | | | | |
| D2.1 | | | | | |
| D2.2 | | | | | |
| D2.3 | | | | | |
| D3.1 | | | | | |
| D3.2 | | | | | |
| D3.3 | | | | | |
| D4.1 | | | | | |
| D4.2 | | | | | |
| D4.3 | | | | | |
| D5.1 | | | | | |
| D5.2 | | | | | |
| D5.3 | | | | | |
| D6.1 | | | | | |
| D6.2 | | | | | |

#### NHI02
- Inventory (confirm): SPC; target APP06; criticality 95; certificate; writer. Possible twin of NHI01 (mechanism).
- F1-F18: (fill). Signal table: copy of the 17-row table above.

#### NHI03
- Inventory (confirm): FED; target APP04 (outside the lab RG); criticality 80; CI deployer.
- F1-F18: (fill). F14 must state subject scope (one pipeline / all pipelines) and whether one connection serves more
  than one environment. Signal table: 17 rows.

#### NHI04
- Inventory (confirm): SMI; target APP01; criticality 30; reader. Intended as negative control.
- F1-F18: (fill). Signal table: 17 rows. Cells fixed by type (D1.1, D1.2, D1.3, D5.2) to be written with their reason.

#### NHI05
- Inventory (confirm): UMI; target APP02; criticality 60; reader. F11 must state the number of attachments (reuse).
- F1-F18: (fill). Signal table: 17 rows.

#### NHI06 (Key Vault identity; question Q76)
- Inventory (confirm): UMI; target APP05; criticality 95. Canonical name says "officer", Azure name says "reader".
- Extra fields, mandatory:

| Field | Entry |
|---|---|
| Q76-a Role actually granted (built-in role name and scope as research-ID path) | |
| Q76-b Role needed for the task (class C0-C4 and in words) | |
| Q76-c Is the name mismatch planted on purpose, or a naming slip? | planted / slip |
| Q76-d If planted: which OWASP risk it exercises | |
| Q76-e Confirm nothing was renamed in Azure since provisioning, and nothing will be before T | yes / no |

- F1-F18: (fill). Signal table: 17 rows. D4.3 is computed from Q76-a against Q76-b, never from either name.

#### NHI07
- Inventory (confirm): UMI; target APP03; criticality 80; reader.
- F1-F18: (fill). Signal table: 17 rows.

#### NHI08
- Inventory (confirm): SPS; target APP08; criticality 95; secret; delete rights.
- F1-F18: (fill). Signal table: 17 rows.

#### NHI09 (identity-administration surface; credential type not in inventory)
- Inventory (confirm): service principal; target APP07; criticality 95; escalation-capable surface.
- Extra fields, mandatory:

| Field | Entry |
|---|---|
| NHI09-a Credential type | secret / certificate / federated / none |
| NHI09-b Lifetime (days) and where the credential is stored (only "in the vault" / "elsewhere"; never the value) | |
| NHI09-c Which escalation actions it can perform: grant roles / grant consent / add bindings / mint or add credentials (each yes/no) | |
| NHI09-d Limited to test objects only? | yes / no |

- F1-F18: (fill). F5 (needs escalation?) decides whether D4.3 can reach 100. Signal table: 17 rows.

#### NHI10
- Inventory (confirm): AGT; targets APP02 (60) and controlled APP06 (95).
- F1-F18: (fill). F3 must name the primary target for D6. F12 must state whether the agent application logs its own
  tool calls (if not, D3.2 tool-use is M on the telemetry card). Signal table: 17 rows.

## 2. Extraction rules per signal (proposed; to be frozen by commit hash before the snapshot)

### 2.1 Common definitions (testable)
- **Identity join.** A private mapping file (outside the repository, section 3) maps each research ID to its object ID
  and app ID. Every extraction filters on those IDs: [SP-SI] `ServicePrincipalId`; [MI-SI] `ServicePrincipalId`
  (column confirmed on the MI table page) [evidence-backed]; [KV] identity claim object ID or appid [evidence-backed];
  [STG] requester objectId or appId [evidence-backed]; [ARM] role assignment `properties.principalId`
  [evidence-backed]; [SQL] principal field (UNCONFIRMED).
- **Window.** Events with `T - W < TimeGenerated ≤ T` (both tables carry `TimeGenerated`, confirmed for [SP-SI],
  [MI-SI], [AUD]).
- **Coverage test `covered(source, W)` (operationalises E0.3; Q93).** True iff (a) the table's retention ≥ W, (b) the
  earliest record of that table for **any** identity is at or before `T - W + 1 day`, and (c) the latest is at or after
  `T - 1 day` [opinion]. Tests: earliest `T-31d`, latest `T-2h`, retention 30 → true; earliest `T-10d` → false; table
  empty → false.
- **Success filter.** Sign-in rows count as successful when `ResultType` = "0" or "Success" (UNCONFIRMED: the table
  page describes ResultType as "Success or Failure"; the encoding seen in exports may be an error code; the script
  must read the observed values and the rule records which encoding was found).
- **Output of every rule:** `(raw_quantity, provenance_code, score_or_None, source_used, reason)`. `score = None`
  means "raw quantity, not scored" (Q78). A telemetry rule may never return provenance A (unit test: all rules × all
  fixtures, assert code ≠ A).

### 2.2 Per-signal rules

Column "Score" says **SPEC anchor** (written in SPEC_v3), **convention** (used in S01-S30 data but not written as an
anchor), or **raw, not scored** (no anchor; Q78).

| Rule | Source and field | Raw quantity | Score | Provenance (P-064) | Script tests |
|---|---|---|---|---|---|
| E-D1.1 mechanism | [SP-SI] `ClientCredentialType`, `FederatedCredentialId` on successful rows in W [evidence-backed, column list]; else [CFG] `passwordCredentials` (secret) and `keyCredentials` with `type` such as `AsymmetricX509Cert` [evidence-backed, Graph keyCredential page] and federated credentials [evidence-backed, Graph federatedIdentityCredential page]. Strongest-risk credential present wins (secret over certificate over federated) [opinion] | set of credential types configured; type(s) used in W | **convention**: MI 0, certificate or federated 25, secret 50 [evidence-backed for the S01-S30 data; no anchor text]. Scored only if the researcher accepts the convention (Q88); else raw | SMI/UMI/AGT: S0, reason "managed identity, no owner-held credential" (MI overview). SP: S from [CFG] (configuration is complete at T); M if [CFG] not read | SP with one secret → 50 S; SP with cert only → 25 S; SP with cert and secret → 50 S; SMI → 0 S0; [CFG] missing → M |
| E-D1.2 validity and renewal | [CFG] `passwordCredentials[].startDateTime/endDateTime/keyId` [evidence-backed]; `keyCredentials[].startDateTime/endDateTime/keyId` [evidence-backed]; rotations: [AUD] rows whose `TargetResources` contain the identity and whose `ActivityDisplayName` is a credential-change activity (activity names UNCONFIRMED; script lists the observed names and the frozen rule names them before scoring) | lifetime days = end − start (max over active credentials); age days = T − start; rotations in W | **raw, not scored** (Q78) | FED/MI: S0 by type. SP: lifetime and age S from [CFG]; rotation count S only if `covered([AUD], W)`, else M for that part. Free tier audit is 7 days, so on Free W(audit) = 7 and E0.1 records it [evidence-backed] | start 2026-01-01, end 2027-01-01 → lifetime 365; age at T; no audit coverage → rotations M |
| E-D1.3 sharing, reuse, human use | [SP-SI] per `ServicePrincipalCredentialKeyId` (or `ServicePrincipalCredentialThumbprint`): distinct IPv4 /24 (IPv6 /48) classes of `IPAddress`, distinct `AutonomousSystemNumber`, distinct `UserAgent`, distinct `ResourceIdentity` [evidence-backed, columns]; UMI attachment count [ARM] (UNCONFIRMED source property); interactive-tool user agent flag (rule lists frozen user-agent substrings before T) [opinion] | counts per key; attachments | **raw, not scored** (Q78) | SMI: S0 by type (one resource). SP/FED: S if `covered([SP-SI], W)` and ≥ 1 sign-in; **M** if no sign-in (sharing cannot be bounded, so not R) [opinion]. AGT: human use through the agent app is not visible → M for that part | 1 key, 1 class, 1 UA → (1,1,1); 2 classes → (2,...); not covered → M |
| E-D2.1 workload association | [ARM] MI attachment (SMI: host resource exists; UMI: attached resources, UNCONFIRMED property); FED: federated `subject` [evidence-backed, Graph page; format has "no fixed format"]; SP: no native binding, inferred from sign-in source and [DES] | bound workload present yes/no; attachment count | **raw, not scored** (Q78) | S if [ARM] read; SP: declared part S "declared", removed in telemetry-only view → M | SMI with existing host → present; UMI with 0 attachments → absent |
| E-D2.2 ownership | [CFG] `GET /servicePrincipals/{id}/owners` (least privileged: Application.Read.All, or Directory Readers role) [evidence-backed, Graph page]; owner enabled (user `accountEnabled`, UNCONFIRMED: page not read); MI: tags [ARM] (UNCONFIRMED) | owner count; any enabled owner; tag present | **raw, not scored** (Q78). Note: an owner record shows an owner exists, not accountability [opinion] | S from [CFG] for SP; MI: S if tags read, else M | 0 owners → 0; 1 enabled owner → 1 |
| E-D2.3 dormancy | [SP-SI]/[MI-SI] max `TimeGenerated` of successful rows | days since last successful sign-in | **raw, not scored** (anchor missing; Q78) | found in W → S (raw days); none and `covered` → R with floor "≥ W days" (numeric floor waits for the anchor); not covered → M. Snapshot delay can only make it look older (prediction L5) | last at T−3d → 3 S; none, covered → R(≥30); not covered → M |
| E-D3.1 volume and rate | [SP-SI]/[MI-SI] row counts per day; [KV] `AuditEvent` per `operationName` [evidence-backed]; [STG] StorageRead/Write/Delete counts [evidence-backed]; [SQL] audit rows (field names UNCONFIRMED) | daily counts per source | **raw, not scored** | **M** unless the identity's history in a covered source is ≥ 14 days before the scoring window (baseline period; 14 is [opinion]); counts still reported | 10 days of history → M with counts; covered 30 days → raw counts, score None |
| E-D3.2 sequence and tool-use | Ordered `operationName` sequences per identity from [KV], [STG], [SQL]; AGT tool calls only if the agent app logs them (not platform telemetry) [evidence-backed, Agent ID page describes no tool-call logging] | distinct operation n-grams (n = 2) per identity | **raw, not scored** | M without baseline (as D3.1); AGT tool-use part M unless F12 says the app logs it | AGT without app logs → M |
| E-D3.3 network location | [SP-SI] `IPAddress`, `AutonomousSystemNumber`, `LocationDetails` [evidence-backed]; [MI-SI] `IPAddress` column exists [evidence-backed, MI table page] but **whether it is populated is UNCONFIRMED**; [KV]/[STG] `callerIpAddress` [evidence-backed] | IP class (private / Azure-owned / other public), ASN set, country set; computed **before** IPs are pseudonymised | **raw, not scored** | S if covered and ≥ 1 row with a non-empty IP; M if IP empty on all rows (likely for MI, UNCONFIRMED) | MI rows with empty IP → M |
| E-D4.1 permission depth | [ARM] role assignments: `properties.roleDefinitionId`, `properties.scope`, `properties.principalId`, `properties.condition` (`GET {scope}/providers/Microsoft.Authorization/roleAssignments?$filter=principalId eq {id}`, permission `Microsoft.Authorization/roleAssignments/read`) [evidence-backed, REST page 2022-04-01]; Graph app roles `appRoleId`, `resourceId` [evidence-backed, appRoleAssignment page]; Entra directory roles (UNCONFIRMED: page not read); SQL in-database roles (metadata query, UNCONFIRMED) | highest class C0-C4 over all grants, with the role list | **SPEC anchor only at 50**: "environment-scoped data-plane modification, or read access to sensitive or regulated cleartext" → 50 [evidence-backed]. Other classes: **raw, not scored** unless the researcher accepts a class-to-score table (Q88) | S if [ARM] read (configuration complete at T); M if not read. SQL in-database part M if the metadata query is not run | Storage Blob Data Contributor at one account → C2 → 50; Reader → C1, score None; Owner at RG → C3, score None |
| E-D4.2 boundary crossing | [ARM] assignment `scope` outside the lab RG or outside the subscription; [CFG] multi-tenant setting (`signInAudience`, UNCONFIRMED: application page not read) | count of scopes outside the home RG; outside subscription yes/no; multi-tenant yes/no | **raw, not scored** | S / S0 (no crossing) from [ARM] | APP04 scope outside RG → 1 |
| E-D4.3 least-privilege gap | granted = E-D4.1 class, scope set, escalation flag; required = F4, F5 from [DES] | (granted class, required class, scope surplus, escalation surplus) | **SPEC table** [evidence-backed]: 100 if granted can grant roles, consent, bindings or mint credentials and F5 = no; else 75 if granted ∈ {C3, C4} and required ≤ C2; else 50 if granted = required + 1, or sensitive/regulated read beyond need; else 25 if same class with broader scope or unused actions; else 0. Order of checks as written (100 first) [opinion]. Cases the table does not cover (required C0, granted C2; required C3, granted C4 without escalation) → Q90 | Need declared → S "declared"; removed in telemetry-only view → M; need "Not stated" → Q89. NA if D2.1 shows no valid function (SPEC) | req C1, gr C2 → 50; req C2, gr C3 → 75; gr Owner (can assign roles), F5 no → 100; req C1, gr C1 at RG instead of resource → 25 |
| E-D5.1 network exposure | [ARM] public network access and firewall settings on Key Vault, storage, SQL; App Service access restrictions (all property names UNCONFIRMED); for MI the host's exposure counts [opinion] | public access on/off/restricted for host and target | **raw, not scored** | S from [ARM]; M if the property is absent from the export | public off, private endpoint → "off" |
| E-D5.2 credential leakage | [IDP] leaked-credential risk detections for the SP (detection exists, confirmed; export table or API name UNCONFIRMED); limited details without Workload ID Premium [evidence-backed] | detection present yes/no, count | **raw, not scored** (anchors absent, Q35) | MI/FED: S0 by type, reason "no owner-held secret" [opinion]; SP: S only if the detection feed is licensed and covered, else **M**. Never read app-setting values (forbidden, protocol 12) | SP on Free with no feed → M; SMI → S0 |
| E-D5.3 federation and trust | [CFG] federated credential `issuer`, `subject`, `audiences` [evidence-backed for applications; for UMI federated credentials the ARM source is UNCONFIRMED]; [ADO] "grant access permission to all pipelines" (option confirmed; read path UNCONFIRMED); multi-tenant (as D4.2) | issuer kind, subject scope, all-pipelines yes/no, multi-tenant yes/no | **raw, not scored** | S / S0 (no federation) from [CFG]; [ADO] part M if not readable | no FIC, single tenant → S0 |
| E-D6.1 target criticality | [DES] F7 | number 0-100 | **step by 1.3** (Q77) | S "declared"; M in telemetry-only view | 95 → 100 |
| E-D6.2 asset consequence | [DES] F8; [SQL] data-classification field if configured (audit sensitivity field exists, confirmed in protocol; field name UNCONFIRMED) | category | **SPEC anchor at 75** for "regulated or highly sensitive" [evidence-backed]; other categories raw, not scored | S "declared"; M in telemetry-only view | regulated → 75; internal → None |

### 2.3 Cross-cutting tests (each a unit test in the extraction script)
1. No telemetry rule returns A (section 2.1).
2. Removing a source (replay DG1-DG9) never changes a cell from M to S; it can change S to M or R only [opinion,
   follows P-064].
3. Every scored cell is on {0, 25, 50, 75, 100}; every unscored cell has `score = None` and a raw quantity.
4. For configuration signals (D1.1, D4.1, D4.2, D5.1, D5.3), extraction is compared with the register's intended raw
   quantity cell by cell (prediction L6); mismatches are listed, not fixed. A rule changed after a mismatch is a new
   version and its results are exploratory.
5. Output files contain no value matching the leak patterns in section 3.3.

## 3. Pseudonymisation specification and pre-snapshot checklist

### 3.1 Fields and treatment

| Field | Treatment |
|---|---|
| Tenant ID, subscription ID, resource group names | Fixed labels: TEN1, SUB1, RG-LAB (and RG-n for others) |
| Identity object IDs, app IDs, service-principal IDs | Research IDs NHI01-NHI10 from the private mapping file; unmapped principals → keyed hash label `PRN-<12 hex>` |
| Resource names and resource IDs (vault, storage and SQL names are globally unique DNS names) | Research IDs APP01-APP08; unmapped → `RES-<12 hex>` |
| Credential key IDs, thumbprints, federated credential IDs | `KEY-<12 hex>` (keyed hash), so sharing per key stays countable |
| Correlation IDs, session IDs, unique token identifiers, request IDs | Dropped unless a rule needs them; if needed, `COR-<12 hex>` |
| IP addresses | Never written. Class (private / Azure-owned / other public) and ASN computed first (E-D3.3); ASN kept only as a keyed label `ASN-<12 hex>` if needed for D1.3 counts |
| UPNs, human display names, email addresses, the researcher's own account | Removed; actor shown as `HUMAN-ADMIN` |
| Federated subject and issuer strings | Issuer → kind only (for example "CI service"); subject → scope class (one pipeline / all) plus `SUB-<12 hex>` |
| Role definition IDs | Built-in role display name kept (public); custom role → `ROLE-<12 hex>` |
| Timestamps | Kept as offsets from T in seconds (`t_minus_s`), plus the date of T itself [opinion; Q92] |
| Secret values, connection strings, app-setting values, tokens | Never read, so never present; scanned for anyway (3.3) |

### 3.2 Keyed-hash scheme
- `label = PREFIX + "-" + hex(HMAC-SHA-256(K, field_type + ":" + normalise(value)))[0:12]`, where `normalise` =
  trim and lower-case; `field_type` separates domains so the same GUID in two fields gets different labels [opinion].
- K = 32 random bytes, generated once by the researcher.
- **Where K lives:** only outside the repository, in the researcher's password manager or operating-system keychain.
  The script reads it from an environment variable at run time. Never in a file under the repository, `results/`,
  scripts, shell history or chat.
- **Key fingerprint:** `hex(HMAC-SHA-256(K, "nhi-lab-fingerprint"))[0:16]` is recorded in `results/` with each run,
  so runs can be shown to use the same key without revealing it.
- 12 hex = 48 bits; the script fails on any collision within a run.
- The private mapping file (research ID ↔ object ID, app ID, resource name) lives beside K, outside the repository.
- At study end, K, the mapping file and the raw export are deleted together; the deletion date is recorded.

### 3.3 Leak check (run on every output before commit; fail = no commit)
Patterns: GUID (8-4-4-4-12 hex); IPv4 dotted quad; IPv6; `@`; `.onmicrosoft.com`; `.vault.azure.net`;
`.blob.core.windows.net`; `.database.windows.net`; `.azurewebsites.net`; `-----BEGIN`; strings of 30 or more base64
characters; the tenant's custom domain, if any (read from the mapping file, never written). Exceptions list
(allowed GUIDs such as built-in role definition IDs) is frozen with the rules [opinion].

### 3.4 Pre-snapshot checklist (researcher; each item dated)
1. **Independence (Q73), proposed wording for the decisions log:** "I confirm that the Azure tenant and subscription
   used for the lab are mine, created for this study and paid by me; no employer credits, subscription benefits,
   accounts, guests, devices, tooling or data are linked to them; no other person's activity or data is in them. If
   any of this changes, I will stop lab work and tell the study." Signed and dated by the researcher.
2. **Read-only roles for the export account** (protocol 12): ARM Reader at the lab RG; Log Analytics Reader on the
   workspace; Entra Directory Readers and Reports Reader. No Key Vault, storage or SQL data-plane role; SQL metadata
   only. Confirm no write role is active for the export session.
3. **Forbidden calls:** App Service configuration list (returns setting values); any secret or key read.
4. **Export folder** outside the repository path. Additionally, add the folder name to `.gitignore` and confirm with
   `git check-ignore <path>`; confirm `git status` shows nothing from it.
5. **Secret scan** of the working tree and staged changes before each commit (any public scanner, plus the 3.3
   patterns).
6. **Commit order confirmed:** register committed → intent cards and mechanical predictions committed with hashes →
   extraction rules, coverage test, pseudonymisation script and leak check frozen and committed → only then the
   snapshot.
7. Licences and log categories recorded (Q80); retention per table recorded; T and W recorded.
8. No change to the lab (including renames, Q76-e) in the 7 days before T.
9. After the export: raw files' SHA-256 recorded in `results/`; raw files stay outside the repository.

## 4. Researcher inputs needed, in order
1. Independence statement (Q73), signed in the decisions log. Blocks everything.
2. Data handling approval (Q79), including key custody (3.2) and the checklist (3.4).
3. Minimal version first (Q74).
4. Criticality step rule (Q77) and the sensitivity categories (1.3).
5. Rulings on the scoring gaps: Q78 (anchor text), Q88 (D1.1 convention and D4.1 class table), Q90 (uncovered D4.3
   cases). Without them, most signals stay raw, not scored, and the telemetry cards cannot be run through the models.
6. Ruling on unstated need on telemetry cards (Q89) and on blank register fields (Q91).
7. Licences and log categories now flowing (Q80); retention per table.
8. The filled register: header, NHI01-NHI10 blocks including the NHI06 (Q76) and NHI09 fields; then commit.
9. Coverage-test definition (Q93) and timestamp handling (Q92), before the rules are frozen.
