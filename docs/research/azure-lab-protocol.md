# Azure lab protocol (proposal; pre-registration draft)

Status: **PROPOSED**, written 2026-11-14 by research-modeler; saved by the main session (the subagent's file
creation was refused by the tool); text unchanged. Not accepted, not frozen. It is frozen only after the researcher
answers questions 1–8 and commits and tags it, **before any lab extraction**. Tags: **[evidence-backed]** = rests on
repository data or a cited source; **[opinion]** = my judgement.

**Glossary (IDs appear only here).**
- Proposals P-063 (this protocol) and P-064 (provenance convention). Questions 1–12 = Q73–Q84.
- Related: anchor gap Q14/Q35; coder pool Q21; rating tool and ethics Q4/Q51; gap-card rules = analysis plan 12.1;
  held-out route = P-032 response.
- Signals D1.1–D6.2: SPEC_v3 section 2. APP01–APP08 and NHI01–NHI10: the researcher's research IDs. L-cards: lab cards.
- Identity types: **SPS** service principal with client secret; **SPC** SP with certificate; **FED** SP with
  federated credential; **SMI** system-assigned managed identity; **UMI** user-assigned managed identity; **AGT**
  user-assigned MI used by an AI agent.
- Six models: v3, guide-based, v2, weighted average, privilege only, worst case.

## 0. Standing
- **[evidence-backed]** This is proposed after S01–S30 results were seen and after the researcher was unblinded
  (2026-11-13). It cannot strengthen any S01–S30 claim. No lab extraction exists yet, so pre-registration is
  meaningful for **lab outputs only**.
- **Facts from the researcher:** the lab is a personal Azure environment created for this study, with synthetic
  situations; it is not employer or customer. Report Appendix E records: apps and NHIs provisioned; diagnostics
  centralised to one Log Analytics workspace; a service principal validated against Azure SQL with
  service-principal authentication. Funding and tenant links are still to be confirmed (question 1).
- **No change** to any model, rule, parameter, default, S01–S30 datum or agreement figure.

## 1. Purpose: what the lab can and cannot claim

**It can measure four things:**
1. **Observability (primary).** Which of the 17 signals can be set from Azure telemetry, per identity type, under a
   frozen rule and stated licences; claim limited to "in this lab, with these licences". Contrast
   [evidence-backed, data file]: S01–S30 inputs are 71% assumed normal in Arm 1 (362 of 510 cells) and 68% in Arm 2
   (345 of 510). Telemetry-derived cards never use "assumed normal" (P-064).
2. **Verification of the evidence pipeline.** Extraction recovers the configured conditions in the design-intent
   register. For configuration-type signals (credential type, expiry, role scope, network settings, federation) the
   reference is the Azure state itself, independent of the model code: **partial validation of the measurement by
   construction**. Not validation of any risk level or decision.
3. **Model behaviour under realistic evidence.** Decisions compared on design-intent cards, telemetry cards and
   source-removed cards.
4. **Real, correlated missingness.** Losing one log source removes several signals across dimensions at once, a
   perturbation family S01–S30 cannot supply.

**It cannot claim:** ground truth for risk or the right decision ("planted high-risk" is a designer belief);
validation of any model; prevalence or typicality; held-out status (the design team built the lab, so lab cards are
test-only, like the gap cards); natural behaviour (behaviour signals reflect researcher-generated traffic).

## 2. The four suggested uses, evaluated

| Use | Verdict | Reason |
|---|---|---|
| 1 Planted-defect ground truth | **Keep, reframed** | Truth for signal values of configured conditions, not for risk. "Do models rank planted high-risk NHIs top" becomes a **consistency check against designer intent**, labelled as such. Best form: matched twins differing in one condition. Signal models are monotone [evidence-backed, SPEC_v3 s.4 step 3], so a twin-ordering failure points to extraction or coding error. Low value for risk; high value for pipeline verification [opinion] |
| 2 Measured evidence completeness | **Keep, primary** | Addresses the study question directly; S01–S30 cannot supply it [opinion] |
| 3 Controlled real degradation | **Keep, modified** | Primary method **subtractive replay**: extract from the frozen snapshot with one source excluded; exactly reproducible, changes nothing in Azure [opinion]. Real manipulations are not clean [evidence-backed]: shortened retention is removed only after 30 days; latency up to 10 minutes (Key Vault) and 3–20 minutes (Activity log). Retention emulated by lookback window, delay by snapshot cut-off. One real switch-off confirms replay (extended version) |
| 4 Lab-derived "held-out" cards | **Keep, renamed "lab cards"** | Not held out (built by the design team; plan section 0). Value: coder accuracy against a known extraction. Later, possibly the first cold, draft-free expert round (blocked by rating tool and ethics questions) |
| Added: coder accuracy | Add (inside use 4) | Blind coder codes rendered lab cards; compared with the extraction |
| Dropped | — | "Planted high-risk ranks top" as a primary outcome; leaking a real credential (unsafe); transferring lab missingness profiles onto S01–S30 (extra forking path; possible future dated amendment) |

## 3. Steps (each committed and hashed before the next)
0. **Independence and data-handling confirmation** (questions 1 and 7).
1. **Design-intent register**, written by the researcher. Per NHI: type and target; intended value and provenance
   for each of the 17 signals; declared need (D4.3); declared criticality and data sensitivity; conditions built in
   on purpose and the OWASP risk each exercises; expected risk in words (designer belief, never scored as truth).
2. **Predictions:** (a) mechanical: the java-implementer runs the models on the intent cards and commits outputs;
   (b) the structural predictions in section 6.
3. **Freeze** extraction rules (section 7) and the pseudonymisation script.
4. **Snapshot**: the researcher runs a read-only export at UTC cut-off T; raw export stays outside the repository.
5. **Extraction**: telemetry-plus-declared cards and telemetry-only cards (declared inputs removed).
6. **Model runs** on intent, telemetry and each degradation.
7. **Extended version only:** render lab cards, blind coding, guide-based model.
8. **Report.** Any later change is a dated deviation; its results are exploratory.

## 4. Signal-to-telemetry map

**Cell codes:** **O** observable; **P** partly observable (some levels only, window-limited, baseline needed, or
extra permission); **N** not observable (declared input needed); **C** fixed by identity type, coded S0 with reason.

**Source key** (Microsoft Learn, read 2026-11-14, in SOURCES.md unless marked UNCONFIRMED):
- **[SP-SI]** AADServicePrincipalSignInLogs. Columns confirmed: ClientCredentialType,
  ServicePrincipalCredentialKeyId, ServicePrincipalCredentialThumbprint, FederatedCredentialId, IPAddress,
  LocationDetails, AutonomousSystemNumber, ResourceIdentity, UserAgent, Agent.
- **[MI-SI]** AADManagedIdentitySignInLogs. Same plus ManagedServiceIdentity and SourceAppClientId. Portal groups MI
  sign-ins by identity, status, resource, without IP. Whether IP is populated is UNCONFIRMED.
- **[CFG]** Graph directory objects. passwordCredentials startDateTime/endDateTime/keyId confirmed; secret value
  returned only at creation (confirmed). keyCredentials, federatedIdentityCredentials, owners, appRoleAssignments
  pages not read (UNCONFIRMED).
- **[AUD]** Entra audit logs. Free; 7 days on Free, 30 on P1/P2 (confirmed). Credential-change activity names
  UNCONFIRMED.
- **[UI]** Usage and insights incl. SP sign-in activity. Needs P1/P2 (confirmed). Graph resource is beta and "may
  include partial sign-ins" (confirmed).
- **[IDP]** ID Protection for workload identities: "Leaked Credentials" detection exists; managed identities not in
  scope; full details need Workload ID Premium, limited details for everyone (all confirmed).
- **[WIP]** Workload ID Premium: app health recommendations for unused identities, Conditional Access, access
  reviews. USD 3 per identity per month, 90-day trial (confirmed).
- **[ACT]** Activity log: control-plane writes, reads typically not; not an authentication/authorization log; 90
  days, free ingestion to the workspace (confirmed).
- **[KV]** Key Vault AuditEvent: operationName, identity claims (object ID, appid, upn), callerIpAddress; within 10
  minutes (confirmed).
- **[STG]** StorageBlobLogs: StorageRead/Write/Delete; requester appId, objectId, upn; authentication type;
  callerIpAddress (confirmed). Resource logs need a diagnostic setting (confirmed).
- **[SQL]** Azure SQL auditing to the workspace (confirmed). Entra failed logins not in the SQL audit (confirmed).
  Field names UNCONFIRMED; in-database role membership needs a metadata query (UNCONFIRMED).
- **[ARM]** Role assignments, network settings, user-assigned MI attachments (pages not read, UNCONFIRMED). Built-in
  roles page already in SOURCES.
- **[ADO]** Azure DevOps: workload identity federation needs no secrets; "Grant access permission to all pipelines"
  option; connections unused 100 days may be disabled; auditing is preview, off by default, 90 days, no sign-ins
  (all confirmed).
- **[AGT]** Entra Agent ID logs mark only Agent ID identities (agentType); no tool-call or prompt logging described
  (confirmed absent from that page). That a plain UMI used by an agent shows as "notAgentic" is inference.
- **[DES]** Design-intent register (not telemetry).
- **[LAW]** Log Analytics retention: default 30 days, 31 included in ingestion price (confirmed).

| Signal | SPS | SPC | FED | SMI | UMI | AGT | Sources and notes |
|---|---|---|---|---|---|---|---|
| D1.1 mechanism strength | O | O | O | C | C | C | [CFG] configured credentials; [SP-SI] ClientCredentialType and FederatedCredentialId show the one used |
| D1.2 validity and renewal | O | O (UNCONFIRMED) | C | C | C | C | Secret dates confirmed; certificate dates UNCONFIRMED; rotation history [AUD]. FED and MI: no long-lived owner-held secret [opinion for FED; MI overview for MI] |
| D1.3 sharing, reuse, human use | P | P | P | C | O | P | SP: distinct IP, ASN, user agent, resource per key ID [SP-SI]; copies used from one place indistinguishable. FED: "all pipelines" [ADO]. UMI: attachment count [ARM]. AGT: human use through the agent app is N |
| D2.1 workload association | P | P | O | O | O | O | SP no native binding; inferred from sign-in source and [DES]. FED subject names the pipeline (format UNCONFIRMED). SMI tied to resource; UMI attachments [ARM] |
| D2.2 ownership | P | P | P | P | P | P | SP owners [CFG] (UNCONFIRMED) show an owner exists, not accountability. MI: tags or RBAC only. Agent ID sponsors do not apply to a plain UMI |
| D2.3 dormancy | P | P | P | P | P | P | Last sign-in [SP-SI]/[MI-SI] within retention only; lab is new. [UI] needs P1/P2; [WIP] needs Premium; [ADO] 100-day auto-disable |
| D3.1 volume and rate | P | P | P | P | P | P | Counts from sign-in, [KV], [STG], [SQL]; deviation needs a baseline period |
| D3.2 sequence and tool-use deviation | P | P | P | P | P | **N** (tool use) / P (resource ops) | Operation sequences from resource logs; agent tool calls not in platform telemetry unless the app logs them [AGT, opinion] |
| D3.3 network location | O | O | O | P | P | P | IPAddress, ASN, LocationDetails [SP-SI]; MI IP UNCONFIRMED; callerIpAddress [KV]/[STG] |
| D4.1 permission depth | O | O | O | O | O | O | [ARM] role assignments, Graph app roles, directory roles. SQL targets (APP06: NHI01, NHI02, NHI10; APP01, APP02) in-database roles P (metadata query) |
| D4.2 boundary crossing | O | O | O | O | O | O | [ARM] scopes across RGs/subscriptions; multi-tenant [CFG]. APP04 outside the RG |
| D4.3 least-privilege gap | P | P | P | P | P | P | Granted = D4.1 (O). Need from declared manifest [DES] (allowed by SPEC_v3 s.2). Observed-use route needs ≥90 days and read logs; Activity log omits reads. Not available in a new lab |
| D5.1 network exposure | O | O | O | O | O | O | [ARM] public network access, firewalls, private endpoints, App Service access restrictions (UNCONFIRMED). For MI the host's exposure counts [opinion] |
| D5.2 credential leakage | P (licence) | N | C | C | C | C | [IDP] SP leaked-credential detection, limited details without Premium. Plaintext app-setting check would read values, forbidden by s.12. No secret = C [opinion]. Token theft not covered. Anchors not written (Q35) |
| D5.3 federation and trust | O | O | O | C (UNCONFIRMED) | O | O | Federated credentials (issuer, subject, audience) [CFG] (UNCONFIRMED); multi-tenant; [ADO] all-pipelines grant |
| D6.1 target criticality | N | N | N | N | N | N | [DES] criticality (question 5) or tags |
| D6.2 asset consequence | N | N | N | N | N | N | [DES]; P if SQL data classification configured (audit has a data-sensitivity field, confirmed) |

**Licensing dependencies:** Free tier: sign-in, audit, Activity and resource logs (ingestion cost only),
leaked-credential detections with limited details. P1/P2: Usage and insights incl. SP last sign-in; Graph activity
logs (confirmed). Workload ID Premium: full ID Protection details, app health recommendations, access reviews
(confirmed). UNCONFIRMED from a Microsoft page: whether exporting Entra logs via diagnostic settings needs P1/P2
(secondary sources say yes); the researcher states what already flows (question 8).

## 5. Planted conditions: what exists now, what to add, OWASP mapping

Mapping to the OWASP NHI Top 10 (2025) is a reading of identity names and targets [opinion]; the register
(question 3) replaces it.

| NHI | Type | Target (criticality) | Exists now (fact, inventory) | Condition it appears built to exercise | OWASP risk |
|---|---|---|---|---|---|
| NHI01 | SPS | APP06 (95) | SP + client secret, reader | Secret-based access to a critical DB; twin of NHI02 on mechanism | NHI7 Long-Lived Secrets if long lifetime; NHI2 only if a leak path is planted |
| NHI02 | SPC | APP06 (95) | SP + certificate, writer | Write access to a critical DB | NHI5 Overprivileged if declared need is read |
| NHI03 | FED | APP04 (80) | Federated SP, CI deployer | CI/CD trust and deploy scope | NHI3 (partly); NHI5 if subscription-wide; NHI8 if one connection serves prod and non-prod |
| NHI04 | SMI | APP01 (30) | System MI, reader | Negative control | none |
| NHI05 | UMI | APP02 (60) | User MI, reader | Control, or reuse if multi-attached | NHI9 NHI Reuse if multi-attached |
| NHI06 | UMI | APP05 (95) | User MI; canonical "officer", Azure name "reader" | Possibly over-grant (secret-management role vs read need) | NHI5 if granted exceeds need (question 4) |
| NHI07 | UMI | APP03 (80) | User MI, reader | Control or scope breadth | NHI5 if scope exceeds need |
| NHI08 | SPS | APP08 (95) | SP + secret, delete rights | Destructive data-plane access via a secret | NHI5; NHI7; NHI1 if orphaned |
| NHI09 | SP (credential type unstated) | APP07 (95) | SP on identity-admin test surface | Escalation-capable privilege (D4.3 = 100 if it can grant roles, consent or mint credentials) | NHI5 (highest); NHI1 if dormant or ownerless |
| NHI10 | AGT | APP02 (60) / controlled APP06 (95) | User MI acting as an AI agent | Agent privilege and controlled critical access | OWASP Agentic ASI03; NHI5 if scope exceeds the task |

**Gaps:** NHI10 Human Use of NHI: none. NHI1 Improper Offboarding: none confirmed. NHI9 Reuse: not confirmed. NHI2
Secret Leakage: cannot be planted safely. NHI6 Insecure Cloud Deployment Configurations: declared input only under
the read-only rules. NHI3: partly, through APP04. Dormancy needs elapsed time.

**Proposed additions (extended version, as twins where possible):**
- **A1 Human use.** Interactive sign-in as a lab SP from a workstation; visible in [SP-SI] UserAgent and IPAddress
  (IP reduced to a class).
- **A2 Orphan.** Delete a workload but keep its SP and role, remove the owner. Seen via D2.1 [ARM] and D2.2 [CFG].
- **A3 Reuse.** One SP credential used by two workloads. D1.3, partly observable.
- **A4 Dormant.** An SP with a role and no use; observable only after the window has passed.

**Safety:** never leak a real credential. NHI09 limited to test objects, no secret outside the vault [opinion].

## 6. Pre-registered predictions (before any extraction)

**6.1 Mechanical:** model outputs on the committed intent cards, hashed before the snapshot.

**6.2 Structural** (each reported as holds / does not hold / not testable, as counts):
- **L1 Observability by class:** configuration signals (D1.1, D4.1, D4.2, D5.1, D5.3) O for every type; behaviour
  signals (D3.x) P; D5.2 N or C; D6.1 and D6.2 N; D4.3 P (declared need only).
- **L2:** managed-identity types carry more "fixed by type" cells than SP types. SMI at least 4 (D1.1, D1.2, D1.3,
  D5.2); SPS 0.
- **L3 Telemetry-only view** [evidence-backed from the SPEC_v3 arithmetic]: v3 opens an evidence gap on **all 10**
  identities (every matrix row rises from the Very-low impact column to Moderate, so decision at least
  INVESTIGATE). Worst case High or above wherever max(D4.1, D4.2) ≥ 25 (damage floor). Privilege only changes only
  through D4.3. Weighted average and v2 move up toward INVESTIGATE while v3 moves down where its baseline was High,
  repeating the S01–S30 "opposite directions" pattern [opinion].
- **L4 Sign-in logs removed:** v3 opens a gap on every identity resolved on its telemetry card; no v3 decision
  falls. Guide-based (extended) can raise its low level because its unknown low point is 3 [evidence-backed, Q44].
- **L5 Snapshot delay:** errors one-way per signal: D2.3 can only look more dormant; D3.1 counts can only fall; D4
  and D6 never affected.
- **L6 Extraction fidelity:** for configuration signals, extraction equals intent wherever a source exists.
  Mismatches documented as lab-build or rule errors. A rule fixed after seeing a mismatch is a new version; its
  results are exploratory.

## 7. Frozen extraction rules

**General (E0):**
- **E0.1** One snapshot at cut-off T. Window W = 30 days, or table retention if shorter; retention recorded per table.
- **E0.2 (P-064)** Provenance: S/S0 only when the source covered all of W and the field fixes the value;
  R [anchor(floor), 100] when telemetry sets only a floor; M when the source is absent, disabled, shorter than W, or
  the anchor needs a baseline the history lacks; NA by the spec; **never A**.
- **E0.3** "No events" counts as evidence only when the source shows ingestion across W (a record from that source,
  or a diagnostic setting active all window per [ACT]); otherwise M.
- **E0.4** Cells fixed by type are S0 with the cited reason.
- **E0.5** Declared inputs are S "declared" and removed in the telemetry-only view.
- **E0.6** Arms: need is declared, so Arm 1 equals Arm 2 unless the register leaves need unstated; then both arms
  reported, Arm 2 primary.
- **E0.7** Rules and scripts frozen by commit hash before the snapshot.

**Per-signal (E1).** "anchor" cut-points wait for the Report 6 text (question 6); until then reported as raw
quantities, not scored.

| Signal | Quantity extracted | Mapping |
|---|---|---|
| D1.1 | Credential type used (ClientCredentialType or FederatedCredentialId), else configured types | MI 0, certificate or federated 25, secret 50. Matches S01–S30 convention [evidence-backed, data file]; anchor text not confirmed |
| D1.2 | Lifetime (end − start), age, rotations in W | anchor |
| D1.3 | Distinct IP classes, ASNs, user agents, resources per key ID; UMI attachment count; interactive-tool user agent | anchor |
| D2.1 | Workload present and bound (ARM); FED subject; SP sign-in source | anchor |
| D2.2 | Owner present and enabled; tags | anchor |
| D2.3 | Days since last successful sign-in | S if found; R [anchor(W), 100] if none in a covered window; M if not covered |
| D3.1, D3.2 | Counts and operation sequences per identity | M unless history ≥ baseline period (anchor, proposed 14 days [opinion]) |
| D3.3 | IP class, ASN, country | anchor |
| D4.1 | Highest capability class from assignments | SPEC_v3 classes C0–C4 and D4.1 anchor at 50 |
| D4.2 | Scopes outside RG or subscription; multi-tenant | anchor |
| D4.3 | Granted class minus declared required class | SPEC_v3 D4.3 table as written |
| D5.1 | Public network access and restrictions of host and target | anchor |
| D5.2 | Leaked-credential detection present (where licensed) | M otherwise; no anchors (Q35) |
| D5.3 | Federation issuer, subject, audience; all-pipelines grant; multi-tenant | anchor |
| D6.1 | Declared criticality | Nearest step, ties up (question 5) |
| D6.2 | Declared sensitivity | D6.2 anchor at 75 as in the spec |

## 8. Degradation set (pre-declared; replay unless stated)

| ID | Removed or changed | Signals affected (become M, R or stale) |
|---|---|---|
| DG1 | Entra sign-in logs (SP and MI) | D2.3, D3.1, D3.3, D1.3; D1.1 falls back to config |
| DG2 | Entra audit logs | D1.2 rotation history, D2.2 changes |
| DG3a/b/c | Key Vault / storage / SQL resource logs, each alone | D3.1, D3.2 for that target |
| DG4 | Activity log | Control-plane change evidence |
| DG5 | Lookback window 30, then 7 days | D2.3 to R, D3.x to M |
| DG6 | Snapshot cut-off moved before ingestion latency (stale) | Recent events missing: upward D2.3, downward D3.1 |
| DG7 | Directory config reads | D1.1, D1.2, D2.2, D5.3 |
| DG8 | ARM config reads | D4.1, D4.2, D5.1, D2.1 |
| DG9 | Declared design inputs (telemetry-only view) | D4.3, D6.1, D6.2 |

**Real confirmation (extended):** switch off one resource-log source for a defined period; check the replay matches.

**Per model and degradation, report:** decision changed (up or down); gap opened or closed; low or high level
changed (policy-free); row statuses tested / no-op / not applicable / degenerate as in the amendment; counts out of
tested identities.

## 9. Analysis
- **Unit:** the identity (10, more with twins). Not independent: NHI01, NHI02, NHI10 share APP06; three SQL targets
  share one server.
- **Statistics:** counts only, no intervals or tests (gap-card rule, plan 12.1) [evidence-backed].
- **Primary outcomes:** O1 observability counts per type and signal; O2 extraction equals intent, out of evaluable
  cells; O3 intent-versus-telemetry decision differences per model; O4 per-degradation change counts.
- **Secondary:** twin ordering; coder agreement with the extraction (descriptive).
- **"Not enough information":** handled by E0.2 and E0.3; a coder's "not enough information" counts as M.
  Untestable predictions listed.
- **Configurations:** each model's primary configuration only, fixed now; no variant chosen after lab output.
- **Wording:** "verification" and "behaviour"; never "validation" of risk.

## 10. Keeping lab cards separate
- L-prefix IDs, own data file, own results folder.
- **Never pooled** with S01–S30 or the gap cards in any rate, interval, pattern class, MSE eligible set or agreement
  statistic. The generic-pattern rule is not applied to lab rows.
- Cross-set comparisons side by side with both counts, never pooled. Never called "held out".

## 11. Blind coding (extended)
- **Renderer:** frozen, facts only; eight-field template, research IDs, pseudonymised names; no scores, no OWASP
  labels, no "planted" wording.
- **Coder:** not the researcher (designed the lab, unblinded) and not any repository agent. Preferred: an outside
  coder from the coder pool, given only the rubric and cards. Fallback: a fresh AI session with only those, labelled
  "AI coder".
- The same coder codes guide-based factors under the frozen rubric.
- No adjudication: disagreement with the extraction is the outcome.

## 12. Data handling
- **Read-only access:** ARM Reader at resource-group scope; Log Analytics Reader; Entra Directory Readers and Reports
  Reader (least-privileged for activity logs, confirmed). No Key Vault or storage data-plane role. SQL metadata only,
  no SELECT on data. Never call the App Service config list (returns setting values).
- **Credentials:** the researcher's own interactive sign-in at run time. No secret, certificate, connection string,
  token or key in the repository, `results/`, scripts or chat. Export folder git-ignored; secret scan before each
  commit.
- **Pseudonymisation:** tenant, subscription, object, app and credential-key IDs, thumbprints and correlation IDs
  become keyed hashes or sequence labels (key outside the repository); resource names become research IDs (storage
  and vault names are globally unique DNS names); IPs become classes after D3.3 is computed; UPNs and human display
  names removed.
- **No personal data:** only the researcher's own admin activity appears, and it is stripped. Confirm no other
  people are in the tenant (question 1).
- **Raw export:** outside the repository, deleted at study end. `results/` holds derived tables, raw-file SHA-256s,
  configuration and commit.
- No agent connects to Azure.

## 13. Cost, time and minimal version
- **Minimal version:** the 10 identities as they are, no new planted conditions; one read-only snapshot by the
  researcher at a fixed time; free-tier sources plus what already flows to the workspace; no purchases, no Azure
  changes. Order: independence confirmation → design-intent register → mechanical predictions → frozen rules and
  pseudonymisation → snapshot → extraction (telemetry-plus-declared and telemetry-only cards). Models: v3, v2,
  weighted average, privilege only, worst case (guide-based waits for the extended version). Degradation by replay
  only: sign-in logs, each resource log, directory config, ARM config, declared inputs, lookback 30 and 7 days.
  Outcomes as counts: observability map; extraction vs intent; intent-vs-telemetry decision changes per model;
  per-degradation change counts.
- **Azure cost, mostly existing running cost [opinion]:** Activity log ingestion free, 90 days (confirmed); 31 days
  analytics retention included (confirmed); small volumes (audit event ~2 KB, sign-in event ~11.5 KB, confirmed).
- **Time [opinion]:** register 3–4 hours; rules and scripts 1–2 days (implementer); snapshot ~1 hour; model runs
  reuse existing code with a new input file.
- **Extended version:** planted additions A1–A4 and twins; 90-day retention set now; one real switch-off; lab cards
  with blind coding and the guide-based model; optional Workload ID Premium trial (90 days) as a separate licence
  condition; optional cold expert round (blocked by rating tool and ethics questions).
- **Not recommended:** purchases for the minimal version, any credential leak, building more apps.

## 14. Risks and limits
1. Planted conditions and expected risks reflect designer beliefs. Extraction rules written by the model designer
   share the model's construct view; the blind coder only partly mitigates this.
2. Small single-tenant, single-cloud lab is not an enterprise: no other clouds, no on-premises service accounts, no
   Kerberos.
3. Behaviour signals from researcher-generated traffic over a short history (no 90-day baseline).
4. Results depend on licences and documentation that may change; several sources are previews (Azure DevOps
   auditing, SP sign-in activity); retrieval dates recorded.
5. Forking paths: anything added after lab outputs are seen is exploratory. The lab arm as a whole comes after
   unblinding on S01–S30.
6. Security risk of escalation-capable identities in a personal tenant.
7. Inventory errors exist (Key Vault identity name mismatch), so the register must be checked against Azure before
   the snapshot.
8. **Engagement with criticism:** the lab does not answer risk-matrix criticism (Cox 2008). It reduces circularity
   only for configuration signals, whose reference becomes the Azure state rather than card text.
