# Anchor (cut-point) text for the 17 v3 signals: reconciliation with Report 5

Status: **PROPOSED**, rewritten 2026-11-14 by research-modeler. It replaces the earlier version of this file (same
date), which was written without Report 5. Nothing here is accepted. `SPEC_v3.md`, the data, the Java code, `results/`
and `DECISIONS.md` are unchanged. Proposed decision: P-070 (revised text in the handoff note
`docs/context/handoffs/2026-11-14-research-modeler-anchor-text.md`; this task's note is
`docs/context/handoffs/2026-11-14-research-modeler-anchor-report5.md`). Questions: Q114-Q124 (end of
`OPEN_QUESTIONS.md`, heading "Anchor text (2026-11-14)").

Tags: **[evidence-backed]** = rests on quoted Report 5 or SPEC_v3 text, a repository file, or a cited public source;
**[opinion]** = my judgement; **[precedent]** = the value Report 5 Appendix B itself gave the same fact (the
researcher's own earlier coding, not anchor text).

## Glossary
- **Anchor**: the written condition that a signal value of 0, 25, 50, 75 or 100 stands for (levels 0-4,
  `level = score / 25`, SPEC_v3 section 2).
- **Report 5**: the researcher's own practicum report, NHI Progress Report 5 (`docs/sources/NHI_Progress_Report_5
  (1).docx`, untracked; SHA-256 `1468bf73...60db76`). Appendix A8 gives, for each of its 18 signals, a definition and a
  score table (qualifying condition and required evidence per score). Appendix B gives its 30 scenarios with the values
  Report 5 assigned. Appendix F gives the evidence states.
- **SPEC_v3**: `docs/nhi-v3-reference/SPEC_v3.md`, drawn from Report 6 appendices E-H: the 18-to-17 merge, the revised
  anchors for D4.1 at 50 and D6.2 at 75, the D4.3 table, the scope statement, and the note on the D5.2 gap.
- **Governing anchor**: the Report 5 text, unless SPEC_v3 revises that level; then the SPEC_v3 text.
- **Merge rule** (SPEC_v3 section 2): new D1.2 = the higher of old D1.2 and D2.4; new D3.2 = the higher of old D3.2
  and D3.4; Missing if either source is Missing; N/A only if both are N/A.
- **Scope statement** (SPEC_v3 section 2, 2026-11-11): the model scores exposure conditions. Suspected or confirmed
  unauthorized use is an incident, outside the model.
- **Coding rule v2**: `docs/research/arm-coding-rule-v2.md`, rules (1)-(7) and tests T1-T8. "Lowest certain level"
  (T7): where several values fit the stated words, use the lowest level the words certainly meet.
- **Provenance codes** (SPEC_v3 section 4): S supported, S0 supported zero, A assumed normal, M missing, R partial range
  (floor set, ceiling open), NA not applicable.
- **Capability classes** (SPEC_v3, D4.3): C0 single action or resource; C1 bounded read; C2 data-plane modify; C3
  infrastructure or access administration; C4 tenant or root administration.
- **Gap G1-G10**: the genuine gaps in section 3.
- **Card fields**: IW identity and workload, CL credentials and lifecycle, AG access granted, AN access needed, ET
  exposure and trust, OB observed behaviour, BC business consequence, EL evidence limits (`review_cards.json`).

## 0. Stated before anything else (disclosures)

1. **Report 5 and SPEC_v3 are primary.** The governing anchors in section 2 are the researcher's own earlier text.
   They were written before the v3 outputs existed (Report 5 precedes Report 6). Using them to check the codes is
   **not** a change made after results [evidence-backed: Report 5 Appendix A8; SPEC_v3 section 1].
2. **Only the gap text in section 3 is new.** It is written after results exist, and the researcher has been
   unblinded since 2026-11-13. If it is adopted, it must be disclosed as dated text written after first results were
   seen [evidence-backed: STATE.md].
3. **What I read.** Report 5 Appendix B shows the Report 5 expected actions and the Report 5 (Arm 0) results. The data
   file also carries `expected_action_report5`. I saw both while reading. I did not read v3 outputs, expert ratings or
   agreement figures. No wording was chosen to raise agreement with labels or expert ratings. Adopting text alone
   changes no input value and so no output. A recode for any conflict in section 5 could change outputs. That would
   be a separate, disclosed decision, with before and after results. I computed no output.
4. **Consistency is verification of coding only.** "Consistent with the governing anchor" (section 5) is not
   validation. The S01-S30 cards are development data. The Report 5 anchors were written by the same researcher who
   wrote the scenarios and assigned their values, so agreement between codes and anchors is partly built in. Showing
   that the anchors measure risk would need held-out cards coded blind, or blinded expert ratings.
5. **Something Report 5 announces but the docx lacks.** Appendix A8 says each signal also has "a scoring-rules table
   covering what the signal excludes, evidence rules and guardrails". The docx has no such tables (a search of the
   document XML finds no "Scoring rules" heading). Only the definitions and score tables are reconciled here
   (question 1).
6. **No recode is proposed.** Conflicts are reported only.

## 1. Coverage: how much of the 17-signal anchor set Report 5 and SPEC_v3 supply

| Source | Signals | Level cells (of 85 = 17 x 5) |
|---|---|---|
| Report 5 Appendix A8, unchanged | D1.1 (0-75), D1.2 (from D1.2 and D2.4), D1.3, D2.1, D2.2, D2.3, D3.1, D3.2 (from D3.2 and D3.4), D3.3, D4.1 (except 50), D4.2, D5.1, D5.2, D5.3, D6.1, D6.2 (except 75) | 77 |
| SPEC_v3 revision of a Report 5 level | D4.1 at 50, D6.2 at 75 | 2 |
| SPEC_v3 only (new signal) | D4.3 (0-100) | 5 |
| **No anchor in either** | **D1.1 at 100** (Report 5: "Not set") | **1** |

So 84 of 85 level cells have governing text [evidence-backed]. **The D5.2 gap noted in SPEC_v3 is closed by Report
5**: Report 5 gives D5.2 at all five levels, plus a MISSING row. SPEC_v3 says only that the anchors are not in the v3
reference pack, which is true; it does not revise them. The questions about missing anchor text (Q14, Q35, Q78, and
Q88 for the credential and permission-depth conventions) can close once the researcher confirms that the Report 5
text governs.

Not covered by either source: the Report 5 scoring-rules tables (disclosure 5); cases that fall between two numeric
bands (for example a 4x rate increase sustained for a day under D3.1). Band holes need no new text: a cell takes the
highest level whose condition is fully met, which is the lowest certain level under T7 and Report 5's own sentence "A
score is assigned only when its stated condition is supported" [evidence-backed: Report 5 A8].

## 2. Signal-by-signal governing anchors

The Report 5 "Required evidence" column is not repeated. It applies as written in Appendix A8, as the evidence a
telemetry card needs. For S01-S30, the card text is the evidence (Report 5 Appendix F: "Supported by a scenario fact;
not necessarily live telemetry").

### D1.1 Credential mechanism strength
Report 5 D1.1 "Cryptographic Mechanism Strength". Definition: "Measures the intrinsic strength and type of the authentication mechanism, independently of where secret material is exposed."

| Score | Report 5 qualifying condition (quoted) | SPEC_v3 / Report 6 revision | Governing anchor |
|---|---|---|---|
| 0 | "Passwordless architecture using platform-native identity structures and ephemeral tokens; no static credential secret is part of the authentication mechanism." | None | Report 5 text |
| 25 | "High-strength asymmetric cryptography, such as RSA 2048+ or suitable elliptic-curve keys." | None | Report 5 text |
| 50 | "Standard symmetric credential mechanism, such as a platform-generated API key, connection string, or OAuth client secret." | None | Report 5 text |
| 75 | "Weak or legacy intrinsic authentication mechanism, including legacy Basic authentication, unsalted password hash mechanisms, or a short/user-generated password string where the weakness is supported by the scenario." | None | Report 5 text |
| 100 | "No approved intrinsic-mechanism score-100 anchor is currently specified after the D1.1/D5.2 boundary correction. The prior score-100 condition based on plaintext/cleartext storage is superseded for D1.1." Evidence column: "No score-100 value may be assigned until an intrinsic-mechanism-only criterion is approved." | None | **No anchor** (gap G1). Report 5: no 100 may be assigned until an intrinsic-mechanism-only criterion is approved |

Note: Report 5 moved plaintext or cleartext storage out of D1.1 into D5.2 ("the D1.1/D5.2 boundary correction")
[evidence-backed]. Report 5's approved example: "a static 12-character user-generated database password as
D1.1=75".

### D1.2 Credential validity and renewal (secrets, tokens and certificates)
Merged from Report 5 D1.2 "Validity Lifespan & Rotation Gaps" and D2.4 "Certificate Cryptographic Lifecycle Failure" (SPEC_v3 section 2: new D1.2 = the higher of the two; Missing if either is Missing; N/A only if both are N/A).
Definitions: D1.2 "Measures credential lifetime, expiry enforcement, and rotation/retirement condition."; D2.4 "Measures certificate renewal, validation, and trust-chain process health; absent certificate architecture is N/A."

| Score | Report 5 D1.2 condition (quoted) | Report 5 D2.4 condition (quoted) | SPEC_v3 / Report 6 revision | Governing anchor |
|---|---|---|---|---|
| 0 | "Dynamic short-lived tokens with validity of one hour or less (<= 1 hour) from the issued-at timestamp, automatically expiring without manual intervention or override." | "Certificate-based architecture uses automated short-lived platform-managed certificates with validated renewal/rotation and healthy trust validation, with the prior anchor specifying dynamic rotation below 24 hours." | D2.4: Level conflict inside the merge: the 0 band is "below 24 hours" here but "one hour or less" in D1.2 | The higher level met under either text (merge rule); D2.4: see gap G2 (Q122) |
| 25 | "Automated control loop: credential expiry is enforced through automated rotation/renewal routines at intervals under 90 days." | "Active certificate-authority automation loop: certificates use trusted corporate CA structures and automated enrollment/renewal before expiry (prior anchor specifies update 30 days before expiry)." | Merge rule only | The higher level met under either text (merge rule) |
| 50 | "Long-lived configuration: credential lifetime exceeds 90 days or may be permanent, but a manual rotation has occurred within the prior 12 months." | "Manual high-strength certificate process with an active certificate, approximately one-year lifetime, no automation binding, and documented expiration-tracking metadata." | Merge rule only | The higher level met under either text (merge rule) |
| 75 | "Stale or overdue rotation: credential has exceeded its documented validity/retirement boundary or has not been updated for more than 12 months." | "Expired/invalid certificate trust with handshake-validation warnings while a verified legacy/fallback path continues accepting traffic." | Merge rule only | The higher level met under either text (merge rule) |
| 100 | "Infinite and unmanaged: credential is configured never to expire and no viable architectural or technical programmatic rotation mechanism exists." | "Total revocation/trust-chain collapse: a root/intermediate trust anchor is permanently revoked or the system cannot reissue/renew credentials without loss of tenant/service connectivity." | D2.4: Consequence clause ("without loss of tenant/service connectivity") overlaps D6 under rule R4 | The higher level met under either text (merge rule); D2.4: see gap G2 (Q122) |

Note: Report 5 says D2.4 is N/A where there is no certificate architecture ("absent certificate architecture is
N/A"). Under the merge rule, a non-certificate credential takes the D1.2 text only. Two level conflicts arise inside
the merge (gap G2).

### D1.3 Credential sharing and reuse
Report 5 D1.3 "Credential Sharing & Reuse Scope". Definition: "Measures reuse of the same credential material across replicas, environments, workloads, or an organization."

| Score | Report 5 qualifying condition (quoted) | SPEC_v3 / Report 6 revision | Governing anchor |
|---|---|---|---|
| 0 | "Credential is uniquely associated with one principal/workload and one environment boundary; no reuse of the same credential material is evidenced." | None | Report 5 text |
| 25 | "Credential is used by multiple identical replicas/pods in one localized cluster or namespace as part of one intended workload." | None | Report 5 text |
| 50 | "The same credential material is reused across distinct lifecycle environments, such as Development and Staging." | None | Report 5 text |
| 75 | "The same credential material is embedded or reused across distinct application stacks or business units." | None | Report 5 text |
| 100 | "A root token or administrative credential is used as a universal/shared credential across the tenant or organization." | None | Report 5 text |

### D2.1 Workload association
Report 5 D2.1 "Workload Association Tracking". Definition: "Measures whether the enabled identity has a valid and intended association with a live workload."

| Score | Report 5 qualifying condition (quoted) | SPEC_v3 / Report 6 revision | Governing anchor |
|---|---|---|---|
| 0 | "Verified identity-to-workload association is active, consistent with intended architecture, and referentially valid." | None | Report 5 text |
| 25 | "Transient or intermittent association is expected and deterministic, such as serverless or ephemeral workloads that scale to zero but have a verified operating/binding model." | None | Report 5 text |
| 50 | "Dangling, broken, or unverifiable mapping after infrastructure changes; association integrity does not meet the intended architecture, but a verified deleted-host orphan condition is not established." | None | Report 5 text |
| 75 | "Identity is enabled but currently has zero valid workload associations, with no verified former-host deletion plus retained-entitlement evidence sufficient for the orphaned anchor." | None | Report 5 text |
| 100 | "Underlying host/workload has been permanently deleted or decommissioned while the identity remains enabled and retains active effective entitlements." | None | Report 5 text |

Note: the 75 and 100 conditions both require the identity to be **enabled** [evidence-backed]. That is the wording the
earlier version of this file had to invent for S10; it was already in Report 5.

### D2.2 Ownership
Report 5 D2.2 "Governance, Metadata & Ownership Attribution". Definition: "Measures whether ownership, purpose, organizational attribution, and governance metadata are valid and reconstructable."

| Score | Report 5 qualifying condition (quoted) | SPEC_v3 / Report 6 revision | Governing anchor |
|---|---|---|---|
| 0 | "Fully attributed and verified: required, current metadata identifies technical owner/team, business unit, operational purpose/description, and valid cost-center reference; verified inherited metadata may satisfy missing local tags." | None | Report 5 text |
| 25 | "Stale/deprecated metadata: the schema is populated, but organizational, ownership-reference, or billing/cost-center information is stale while the listed human owner is still active." | None | Report 5 text |
| 50 | "Missing context or partial metadata: material required fields are absent/sparse and no verified inheritance provides the missing information." | None | Report 5 text |
| 75 | "Departed/invalid owner: metadata names a human owner or contract engineer verified as terminated/offboarded or otherwise invalid in authoritative HR/directory records." | None | Report 5 text |
| 100 | "Anonymous/undocumented identity: ownership, purpose, and required metadata cannot be reconstructed, with evidence of bypassed provisioning/tagging controls or absent historical tracking." | None | Report 5 text |

### D2.3 Dormancy
Report 5 D2.3 "Operational Inactivity & Dormancy". Definition: "Measures operational inactivity relative to expected cadence and verified telemetry coverage."

| Score | Report 5 qualifying condition (quoted) | SPEC_v3 / Report 6 revision | Governing anchor |
|---|---|---|---|
| 0 | "No verified inactivity concern within the expected operating cadence. A baseline-assumed zero is not proof of observed activity." | None | Report 5 text |
| 25 | "1–29 days since last relevant activity, when the gap is abnormal relative to the expected cadence." | None | Report 5 text |
| 50 | "30–89 days of supported inactivity, considering the workload’s expected cadence." | None | Report 5 text |
| 75 | "90–364 days of supported inactivity." | None | Report 5 text |
| 100 | "365 days or longer of supported inactivity, with no evidenced operating exception that explains the gap." | None | Report 5 text |

### D3.1 Volume and rate
Report 5 D3.1 "Volumetric & Rate Anomaly Drivers". Definition: "Measures abnormal request or authentication volume against a defensible operating baseline."

| Score | Report 5 qualifying condition (quoted) | SPEC_v3 / Report 6 revision | Governing anchor |
|---|---|---|---|
| 0 | "Hourly and daily request rates remain within ±2 standard deviations of the moving 30-day historical mean." | None | Report 5 text |
| 25 | "Acute volumetric spike: a brief deviation up to 3 standard deviations above the established baseline lasting under one hour, OR an acute automated service-call burst exceeding 10x baseline velocity, bounded and fully resolved within a contiguous window shorter than 15 minutes." | None | Report 5 text |
| 50 | "High-velocity/sustained rate drift: unexplained escalation exceeding 5x operational thresholds for more than four contiguous hours, OR a hyper-acute transaction surge exceeding 15x baseline rate concentrated within a one-minute window." | None | Report 5 text |
| 75 | "High-frequency non-interactive authentication-failure pattern, with localized successes, consistent with automated brute-force/password-spray behavior." | None | Report 5 text |
| 100 | "Continuous bulk queries at maximum API-throttling limits, with repeated HTTP 429s across multiple resource paths and evidence of successful high-volume extraction." | Possible override by the SPEC_v3 scope statement (section 2): this clause requires completed or confirmed unauthorized use, which the statement places outside the model as an incident [opinion; Q120]. Clause: "evidence of successful high-volume extraction" | Report 5 text until ruled; if the scope statement applies, gap G5 |

### D3.2 Sequence and tool-use deviation (absorbs D3.4, AI agents)
Merged from Report 5 D3.2 "API Sequence & Method Deviations" and D3.4 "Autonomous AI-Agent Runtime/Tool-Use Deviation" (SPEC_v3 section 2: new D3.2 = the higher of the two; Missing if either is Missing; N/A only if both are N/A).
Definitions: D3.2 "Measures deviations in API methods, sequence, target scope, and observed operation outcomes."; D3.4 "Measures autonomous AI-agent execution drift and tool-authority deviation from its approved task and workspace."

| Score | Report 5 D3.2 condition (quoted) | Report 5 D3.4 condition (quoted) | SPEC_v3 / Report 6 revision | Governing anchor |
|---|---|---|---|---|
| 0 | "Deterministic action flow: the identity performs its established subset of API methods against predictable resource scopes." | "Deterministic agent containment: an immutable configuration map and strict schema-bounded tool definitions confine the autonomous agent to approved micro-actions and a defined workspace/data boundary; 100% of executed tool calls match pre-defined deterministic routing pathways." | Merge rule only | The higher level met under either text (merge rule) |
| 25 | "Localized, isolated, non-recursive discovery command(s), without crossing security boundaries." | "Localized execution drift: unexpected or repetitive tool calls caused by parsing errors or agent loops remain contained within the approved local workspace or retrieval-index boundary." | Merge rule only | The higher level met under either text (merge rule) |
| 50 | "Unprecedented state-altering/modifying/destructive method relative to the identity's established history, OR an automated high-volume read-only sequence across numerous unrelated protected resources/secrets that materially departs from the established method/resource baseline." | "Unprecedented semantic prompt breakout: evidence supports that prompt injection or a semantic guardrail bypass changed agent behavior and caused tools to target unfamiliar or unmapped data/index locations outside the established operational baseline." | D3.4: Possible tension with coding rule v2 rule (5) and the scope statement: "prompt injection or a semantic guardrail bypass" is an attack event [opinion; Q120] | The higher level met under either text (merge rule); D3.4: Report 5 text; if ruled, the tool-behaviour part only (gap G5) |
| 75 | "Rapid, automated, recursive reconnaissance traversing hundreds of unrelated infrastructure objects outside the identity’s business domain." | "Recursive automated tool probing: the agent autonomously and rapidly invokes system-integration tools to enumerate adjacent cloud resources, tenant administration surfaces, database boundaries, or network/security configuration beyond its business domain." | Merge rule only | The higher level met under either text (merge rule) |
| 100 | "Forensic evidence confirms unauthorized state-altering administrative commands, an unauthorized administrative backdoor, or programmatic bulk data exfiltration disconnected from the identity’s business context." | "Confirmed autonomous privilege elevation/action abuse: forensic evidence establishes that the AI agent used its tool architecture to successfully perform unauthorized state-altering administration, purge repositories, or exfiltrate data to an untrusted destination outside its assigned operational profile." | D3.2: Possible override by the SPEC_v3 scope statement (section 2): this clause requires completed or confirmed unauthorized use, which the statement places outside the model as an incident [opinion; Q120]. Clause: "Forensic evidence confirms unauthorized ..."; D3.4: Possible override by the SPEC_v3 scope statement (section 2): this clause requires completed or confirmed unauthorized use, which the statement places outside the model as an incident [opinion; Q120]. Clause: "Confirmed autonomous privilege elevation/action abuse" | The higher level met under either text (merge rule); D3.2: Report 5 text until ruled; if the scope statement applies, gap G5; D3.4: see D3.2 at 100 |

Note: Report 5 defines D3 as "Observed deviations ... A signal is not standalone proof of compromise" [evidence-backed].
D3.4 applies to autonomous AI agents only; for other identities the merged value is the D3.2 value.

### D3.3 Network location
Report 5 D3.3 "Network Location & Geographic Anomalies". Definition: "Measures unexpected network or geographic origin after accounting for legitimate distributed topology."

| Score | Report 5 qualifying condition (quoted) | SPEC_v3 / Report 6 revision | Governing anchor |
|---|---|---|---|
| 0 | "Connections originate from verified approved internal subnets, enterprise network boundaries, or fixed corporate gateway IPs." | None | Report 5 text |
| 25 | "Traffic uses legitimate cloud-provider subnets or rare regional data centers within the enterprise’s approved country/operational geo-boundaries." | None | Report 5 text |
| 50 | "Authentication originates outside the established regional footprint, such as an unfamiliar international data center or edge node outside the workload’s deployment geography." | None | Report 5 text |
| 75 | "Source IP is identified by reliable threat intelligence as a commercial VPN/proxy, Tor exit node, residential proxy, or unvetted public-cloud host relevant to the scenario." | None | Report 5 text |
| 100 | "Impossible-travel-like signal: the same service-principal/NHI identity is observed from widely separated regions within a window incompatible with the approved scenario, such as US East and Europe within four minutes." | None | Report 5 text |

Note: the 75 (threat intelligence on the source IP) and 100 (impossible travel) anchors describe where the identity
is used from. Under Report 5's D3 definition they are anomaly conditions, not proof of compromise. I read them as
inside the model [opinion]. The earlier version of this file excluded threat-intelligence sign-ins under the scope
statement; that is withdrawn (section 4).

### D4.1 Permission depth
Report 5 D4.1 "Permission Depth & Effective Capability". Definition: "Measures the effective depth of permission and capability, including the documented sensitive-read and bounded cryptographic-operation branches."

| Score | Report 5 qualifying condition (quoted) | SPEC_v3 / Report 6 revision | Governing anchor |
|---|---|---|---|
| 0 | "Single-resource, single-action micro-authority: one explicit non-wildcard operation on one uniquely identified resource, with no broader effective permissions." | None | Report 5 text |
| 25 | "Bounded read/list/description/discovery authority across a logical container, schema, resource group, or comparable defined collection. Also includes a non-exportable HSM/key-vault key where the identity can view metadata and invoke only specified, resource-scoped cryptographic operations, but cannot retrieve/export raw key bytes and has no broader key-policy, infrastructure, or IAM administration authority. For narrowly scoped control-plane authority in verified isolated development/sandbox contexts, production isolation must be confirmed." | None | Report 5 text |
| 50 | "Environment-scoped data-plane modification across a functional environment segment, including create/overwrite/insert/delete of data, without infrastructure management or IAM-altering authority. Also includes verified read access to sensitive or compliance-regulated cleartext records beyond the identity's documented operational requirement where effective access exceeds minimum business need. For read-only sensitive-data overprovisioning, 50 is the provisional baseline unless the scope/authority warrants 75." | SPEC_v3 section 2, revised anchor: "environment-scoped data-plane modification, or read access to sensitive or regulated cleartext. Whether that exceeds need is scored in D4.3, not here." | **SPEC_v3 text.** The Report 5 clauses that compare access with need ("beyond the identity's documented operational requirement where effective access exceeds minimum business need"; the "provisional baseline" sentence for overprovisioning) move to D4.3. The Report 5 boundary "without infrastructure management or IAM-altering authority" is kept as the line to 75 [opinion: compatible with the revision] |
| 75 | "Infrastructure and access-governance administration across a critical environment tier. Includes effective control-plane writes that can change production/core infrastructure, network routing/firewall policy, encryption settings, or local entitlements." | None | Report 5 text |
| 100 | "Unconstrained tenant-wide or organization-root administrative authority capable of changing global identity/role definitions, top-level organization hierarchy, or equivalent root control-plane settings." | None | Report 5 text |

Note: the 75 anchor requires "a critical environment tier" (evidence: "verified environment criticality"). The 25
anchor admits control-plane authority only "in verified isolated development/sandbox contexts". Administration over a
tier in between, or of unstated criticality, has no anchor (gap G6). The 25 anchor's key-vault branch (non-exportable
keys, specified resource-scoped cryptographic operations) describes S29 almost word for word [evidence-backed].

### D4.2 Boundary crossing
Report 5 D4.2 "Boundary-Crossing Topology". Definition: "Measures effective authority crossing lifecycle, security-context, or tenant boundaries; it does not itself establish observed misuse."

| Score | Report 5 qualifying condition (quoted) | SPEC_v3 / Report 6 revision | Governing anchor |
|---|---|---|---|
| 0 | "Absolute context isolation: authorization scopes and identity trust bindings confine the NHI to its native security context/lifecycle phase with no valid path into sibling environments or alternate organizations." | None | Report 5 text |
| 25 | "Read-only horizontal visibility across sibling non-production environments, such as Development to Staging, without modification capability in the peer environment." | None | Report 5 text |
| 50 | "Verified lower-to-higher lifecycle bridge into Production limited to data-plane operations, such as writing production application records or objects." | None | Report 5 text |
| 75 | "Verified lower-to-higher lifecycle bridge into Production with control-plane administrative authority over infrastructure, routing, firewall, or resource configuration." | None | Report 5 text |
| 100 | "Cross-tenant or multi-organization control takeover: effective administrative authority crosses out of the identity's native enterprise directory or parent organization into another tenant/legal entity." | None | Report 5 text |

Note: at 50, "limited to data-plane operations, such as writing" gives writing as an example. A read-only data-plane
path from a lower tier into Production is therefore inside 50 [opinion: reading of "such as"].

### D4.3 Least-privilege gap (new in v3; no Report 5 signal)

| Score | Report 5 | SPEC_v3 condition (quoted) | Governing anchor |
|---|---|---|---|
| 0 | No signal | "No verified gap, or excess covered by an approved, time-bound exception" | SPEC_v3 text |
| 25 | No signal | "Surplus within the required class (unused actions, broader scope, same class)" | SPEC_v3 text |
| 50 | No signal | "One class above requirement, or sensitive/regulated read beyond need" | SPEC_v3 text |
| 75 | No signal | "Administrative surplus: C3/C4 where requirement is C2 or below" | SPEC_v3 text |
| 100 | No signal | "Escalation-capable surplus: can grant roles, consent, bindings or mint credentials" | SPEC_v3 text |

SPEC_v3 also gives the N/A rule, the need sources and the arm rules. Two cases are uncovered (gap G8). The Report 5
D4.1 need-comparison clauses moved here (see D4.1 at 50).

### D5.1 Network exposure
Report 5 D5.1 "Network Boundary Vulnerability & Isolation States". Definition: "Measures network isolation weakness or a demonstrated pathway to unauthorized workload control or credential access."

| Score | Report 5 qualifying condition (quoted) | SPEC_v3 / Report 6 revision | Governing anchor |
|---|---|---|---|
| 0 | "Isolated/private compute runtime with no public inbound/outbound exposure path, private routing, and the specified assurance/attestation requirement." | None | Report 5 text |
| 25 | "Publicly reachable endpoint constrained behind an active authenticated perimeter, such as WAF/proxy controls, mTLS, and explicit trusted-source restrictions." | None | Report 5 text |
| 50 | "Endpoint is not publicly exposed but is broadly reachable throughout internal enterprise network space without effective segmentation or internal security boundaries." | None | Report 5 text |
| 75 | "Externally reachable interface lacking adequate perimeter filtering, or a verified externally reachable application/network vulnerability (such as SSRF) that permits an untrusted context to initiate unintended requests." | None | Report 5 text |
| 100 | "Unauthenticated public interface exposes sensitive data or grants meaningful execution/access capability without effective authentication or authorization." | None | Report 5 text |

### D5.2 Credential leakage
Report 5 D5.2 "Credential Leakage & Unauthorized Access to Secrets". Definition: "Measures accessibility or disclosure of usable authentication material, separately from intrinsic credential strength."

| Score | Report 5 qualifying condition (quoted) | SPEC_v3 / Report 6 revision | Governing anchor |
|---|---|---|---|
| 0 | "Verified complete scan coverage across all in-scope repositories, container images, and log workspaces in the trailing 24 hours, with active signatures for relevant credential classes and zero validated active leaks." | None | Report 5 text |
| 25 | "Confirmed active/usable credentials, bearer tokens or authorization headers in restricted internal logs accessible to an authorized infrastructure-admin group, OR a verified outbound credential-signature packet intercepted and permanently terminated at the corporate perimeter before external disclosure." | None | Report 5 text |
| 50 | "Confirmed active/usable credentials, connection strings, or private keys in cleartext within broad-audience internal repositories, wikis, artifact stores, or private image layers." | None | Report 5 text |
| 75 | "Untrusted code can execute in a CI/CD workflow and dynamically access active deployment secrets, OR a validated web exploit path forces an application to return an active, usable non-production infrastructure token directly to an untrusted external requester." | None | Report 5 text |
| 100 | "Active, usable production credentials or operational access materials are verified as exposed on public source control, open documentation, or unauthenticated public directories." | None | Report 5 text |
| MISSING | "Scanner coverage, scan execution, connectivity, asset inventory reconciliation, freshness, or active signature coverage cannot be verified." | None | Report 5 text, for telemetry cards (consistent with the lab convention: never assumed normal). For S01-S30, coding rule v2 rule (3) governs unmentioned facts (section 5.4) |

Note: the Report 5 name includes "Unauthorized Access to Secrets". The anchors themselves describe where usable
material is accessible, which is an exposure condition. The 25 anchor's evidence column asks for "evidence no external
recipient obtained the material"; that is a condition about where the material went, not about misuse. I read the
D5.2 anchors as compatible with the scope statement [opinion].

### D5.3 Federation and trust
Report 5 D5.3 "Federation & Trust Exposure Paths". Definition: "Measures exposure created by external trust, federation, and assumption policies."

| Score | Report 5 qualifying condition (quoted) | SPEC_v3 / Report 6 revision | Governing anchor |
|---|---|---|---|
| 0 | "Explicitly hardened local trust restricted to the intended local compute/workload principal and native context, with no unauthorized external assumption path." | None | Report 5 text |
| 25 | "Cross-account or cross-subscription role-chaining is restricted to explicitly named entities within the enterprise's own unified administrative root." | None | Report 5 text |
| 50 | "A named external business/vendor/SaaS principal is trusted across an organizational boundary, with a verified caller-context condition such as an appropriate ExternalId or explicit federation condition." | None | Report 5 text |
| 75 | "An external OIDC/SAML federation relationship lacks sufficiently restrictive issuer/subject/audience or equivalent claim validation, allowing broader external workloads to claim the local identity context than intended." | None | Report 5 text |
| 100 | "Provider-native trust semantics establish unconstrained or dangerously broad external-principal trust, including wildcard trust or an open multi-tenant app configuration without effective external restrictions." | None | Report 5 text |

### D6.1 Target criticality
Report 5 D6.1 "Target System Criticality & Dependency Breadth". Definition: "Measures structural criticality and dependency breadth of the target system, independently of permission depth."

| Score | Report 5 qualifying condition (quoted) | SPEC_v3 / Report 6 revision | Governing anchor |
|---|---|---|---|
| 0 | "Isolated Tier-4 sandbox/scratchpad with no downstream production linkage, data pipes, database/API dependencies, or operational users." | None | Report 5 text |
| 25 | "Tier-3 non-critical business utility with localized disruption and no interruption of primary production pipelines or customer transaction streams; the supplied anchor specifies RTO >24 hours." | None | Report 5 text |
| 50 | "Tier-2 standalone production workload/service; loss interrupts a bounded production stream but does not propagate to core enterprise platforms or sister systems." | None | Report 5 text |
| 75 | "Tier-1 core enterprise platform with high downstream dependency breadth across multiple production applications/business lines; supplied anchor specifies RTO <1 hour." | None | Report 5 text |
| 100 | "Global tenant/control-plane apex or equivalent organization-root asset whose configuration governs the top-level hierarchy and can propagate changes across the global organization." | None | Report 5 text |

Note: Report 5 Appendix E: "Report 4 also recorded illustrative criticality values such as 30, 60, 80, and 95. They
are historical inventory annotations and are not substituted into the current 0/25/50/75/100 D6.1 rubric."
[evidence-backed]. See section 6, item 1 (Azure question Q77).

### D6.2 Asset consequence
Report 5 D6.2 "Operational Consequences of Asset Loss / Destruction". Definition: "Measures supported operational, regulatory, legal, or material consequences of asset loss, misuse, or destruction."

| Score | Report 5 qualifying condition (quoted) | SPEC_v3 / Report 6 revision | Governing anchor |
|---|---|---|---|
| 0 | "Loss, alteration, or deletion of accessible data causes no material disruption to corporate workflows, customer transactions, or operational metadata streams." | None | Report 5 text |
| 25 | "Transient system reinitialization: impact is corrected through automated redeployment/re-pull and recovery occurs within minutes." | None | Report 5 text |
| 50 | "Sustained system operational outage: loss/locking causes significant multi-hour downtime to an essential production workflow and halts commercial transactions." | None | Report 5 text |
| 75 | "Compliance/material regulatory breach: permanent exposure or alteration of regulated data requiring disclosure, penalties or contractual/regulatory response, OR persistent unauthorized data-plane read capability over unmasked compliance-regulated cleartext records (e.g., PII, PHI or PCI PAN) that is disconnected from the identity's documented operational requirement and creates a documented material compliance/reporting obligation." | SPEC_v3 section 2, revised anchor: "regulated or highly sensitive data whose exposure requires disclosure, penalties or a regulatory response. Describes the asset only; the identity's access is D4." | **SPEC_v3 text.** The Report 5 second branch ("OR persistent unauthorized data-plane read capability ...") describes the identity's access, so it moves to D4.1 (50, sensitive read) and D4.3 |
| 100 | "Catastrophic infrastructure blackout/unrecoverable state, including permanent loss of master tenant configurations or irrevocable destruction of disaster-recovery resources." | None | Report 5 text |

Note: the Report 5 levels 0, 25, 50 and 100 describe loss of operation or recovery; 75 (as revised) describes
regulated data. Exposure of data that is not regulated has no level of its own (gap G10).

## 3. Genuine gaps, with proposed text (new text, written after results)

Each item says why it is a gap, gives the text, and says where it came from. All proposed text is **[opinion]** and
**new**. If adopted, it is disclosed as written after first results were seen. No S01-S30 value changes because of
it.

**G1. D1.1 at 100 (no anchor).** Report 5: "No score-100 value may be assigned until an intrinsic-mechanism-only
criterion is approved."
- Proposed text (adapted from the earlier version): **100 = no effective authentication mechanism: anonymous access,
  or trust based only on network location.**
- Dropped from the earlier wording: "a default or vendor-supplied credential never changed". A default credential is
  weak because its value is known, which is a disclosure fact (D5.2 under the boundary correction), not a property of
  the mechanism [opinion].
- Structural fact, no change proposed: a Missing D1.1 still has the high value 100 (SPEC_v3 section 4; Report 5 A6
  "any value from 0 to 100"), a value that no anchor describes while G1 is open. Twelve S01-S30 cards have D1.1 = M
  in both arms [evidence-backed: data file]. Changing the Missing range would be a model change; I do not propose it.

**G2. D1.2 merge: two level conflicts between the source texts.**
- At 0, D1.2 needs tokens valid for "one hour or less"; D2.4 gives 0 to certificates with "dynamic rotation below
  24 hours". Under the merge (the higher of the two), a certificate rotated every 12 hours scores 25 on the D1.2 text
  ("automated rotation/renewal routines at intervals under 90 days"), so the D2.4 band for 0 can never decide the
  value.
- At 100, D2.4 includes "the system cannot reissue/renew credentials without loss of tenant/service connectivity",
  which is a consequence. Consequence belongs to D6 (rule R4: D4 = identity, D6 = asset).
- Proposed text: **for a certificate credential, score its validity and renewal on the D2.4 text only; for any other
  credential, on the D1.2 text** (one text per credential type, so the 0 band for certificates is "below 24 hours").
  **At 100, the connectivity-loss clause is read as the condition "cannot be reissued or renewed"; the loss of
  connectivity is scored in D6.**
- No S01-S30 cell is affected: no certificate credential has a coded value or floor of 0 or 100 on D1.2 (S09 is R [50, 100]).

**G3. D1.2: automated renewal failed, credential still valid (S09).** Neither text places this case. D1.2 at 75 needs
the credential to have "exceeded its documented validity/retirement boundary"; D2.4 at 75 needs an
"Expired/invalid certificate"; D2.4 at 50 describes a manual process. Report 5 Appendix B coded the S09 fact as D2.4 =
50 [precedent].
- Proposed text (adapted from the earlier version's 50): **50 = an automated renewal or rotation has failed, and the
  credential is still within its validity and still accepted.**
- This matches the existing S09 floor (R [50, 100]).

**G4. D1.3: human use of a machine identity (no anchor).** Report 5's D1.3 covers reuse across replicas,
environments, stacks and the organisation, not interactive human use. The lab plans a human-use twin (Q83).
- Proposed text (kept from the earlier version): **75 = the credential or identity is used interactively by people
  (by one person, or by a team for routine tasks).**
- Source: OWASP NHI10:2025 "Human Use of NHI" (STD community, already in SOURCES) [evidence-backed that the condition
  is a named risk]; the level is [opinion].
- No S01-S30 card states human use.

**G5. D3 anchors that require confirmed misuse (only if the scope question is answered "out of scope").** D3.1 at 100
requires "independently verified successful extraction"; D3.2 at 100 requires "Forensic evidence confirms unauthorized
..."; D3.4 at 100 requires "Confirmed autonomous privilege elevation/action abuse"; D3.4 at 50 requires that "prompt
injection or a semantic guardrail bypass changed agent behavior". Proposed text, Report 5 wording with the confirmation
or attack clause removed:
- **D3.1 at 100:** "Continuous bulk queries at maximum API-throttling limits, with repeated HTTP 429s across multiple
  resource paths" (Report 5 text, minus "and evidence of successful high-volume extraction").
- **D3.2 at 100:** **observed out-of-baseline state-altering administrative operations, including operations that
  change access or trust (role or permission grants, consent, added credentials or federated credentials, disabled
  logging), or observed bulk data transfer outside the identity's business context. Whether the operation was
  authorized is not scored.** (The access-or-trust list is kept from the earlier version.)
- **D3.4 at 100:** **the agent's tool calls perform out-of-baseline state-altering administration, repository
  purges, or data transfer to a destination outside its assigned operational profile.**
- **D3.4 at 50:** **tools target unfamiliar or unmapped data or index locations outside the established operational
  baseline. A recorded prompt-injection or guardrail event is supporting evidence, not a condition.**
- No S01-S30 cell is at 100 on D3. S12 (D3.2 = 50) is consistent under this reading (section 5.2, item 5).

**G6. D4.1: infrastructure or access administration over a tier not shown to be critical.** Report 5 at 75 requires
"a critical environment tier" and "verified environment criticality". At 25 it admits control-plane authority only in
"verified isolated development/sandbox contexts". At 50 it excludes "infrastructure management or IAM-altering
authority". So administration over a non-critical tier, or over a tier of unstated criticality, fits no level.
SPEC_v3 lists the capability classes "from D4.1" with C3 = "infrastructure/access administration" and no tier
condition [evidence-backed]. Three cards fall here, coded two ways (section 5.1, item 1). Two texts are possible:
- **Option (a), class reading:** **75 = infrastructure or access administration (C3) at any tier below the root.**
  This is the earlier version's Option A text for 75. It keeps D4.1 a property of the identity, as rule R4 asks ("D4 =
  identity, D6 = asset"). The tier is D6.1's subject, and the Report 5 qualifier would count it in both places
  [opinion].
- **Option (b), tier reading:** **50 = infrastructure or access administration over a tier that is not shown to be
  critical.** This keeps the Report 5 qualifier, and it matches Report 5's own value for S08 (50) [precedent].
- I recommend (a). Either way, one or two cards conflict with their codes (section 5.1).

**G8. D4.3: two uncovered cases (already Q90).** Required C0 with granted C2 (two classes up, not administrative), and
required C3 with granted C4 without escalation capability.
- Proposed text (Q90 recommendation, unchanged): **both are "one class above requirement or more" = 50**, stated as a
  reading of the table.

**G9. D5.1 at 0 for the lab: a private runtime without attestation evidence.** The Report 5 anchor at 0 includes "the
specified assurance/attestation requirement". A private runtime whose attestation is not evidenced fits neither 0 nor
25 (25 needs a "Publicly reachable endpoint").
- Proposed text: **0 = isolated or private runtime with no public inbound or outbound path and private routing.
  Attestation becomes evidence, not part of the condition; where it is not evidenced, the lab card records that.**
- No S01-S30 cell is D5.1 = 0 with S or S0 provenance.

**G10. D6.2: exposure of data that is not regulated.** The Report 5 levels 0, 25, 50 and 100 describe loss of
operation or recovery. The revised 75 needs regulated or highly sensitive data. Report 5's definition also names
"material consequences", but no level describes a confidentiality consequence below the regulatory one.
- Proposed text: **exposure or alteration of data that is not regulated or highly sensitive is scored on the
  operational anchors (0, 25, 50, 100) from the stated loss or recovery facts. On its own it does not reach 75.**
- This does not say which level applies when a card states only the data class with no loss or recovery fact. S12 is
  such a card ("They are not regulated records"); its value 25 rests on Report 5's own value for the same fact
  [precedent], not on anchor text (section 5.3).

**Also uncovered, no text proposed (not needed by S01-S30 or the minimal lab).**
- D5.2: a validated exploit path that returns a **production** credential to an external requester (75 names only
  "non-production"; 100 needs public exposure).
- D5.2: credential values in broad-audience internal **logs**. The 50 anchor lists "repositories, wikis, artifact
  stores, or private image layers"; the 25 anchor lists "restricted internal logs accessible to an authorized
  infrastructure-admin group". Report 5 coded S22 (logs readable by all IT staff) at 50 [precedent]. I read "logs
  readable by a broad audience" as inside 50 [opinion], with no new text.

(There is no G7. A read-only bridge into Production, which I first listed as a gap, is inside D4.2 at 50; see the
note under D4.2.)

## 4. Withdrawn from the earlier version of this file

Everything not carried into section 3 is withdrawn.
- **All proposed anchor wording for the 16 signals** (earlier section 3), level by level: D1.1 0-75; D1.2 (24-hour,
  12-month and 24-month bands); D1.3 (replicas as 0, applications within one environment as 50, other organisations as
  100); D2.1 (the "not shown enabled" split, now found in Report 5); D2.2 (review cycle, untraceable owner, not in the
  inventory); D2.3 (30/45/90/365 days); D3.1 (3 times, 1 hour, 24 hours, 10 times); D3.2; D3.3, including the
  exclusion of threat-intelligence sign-ins; D4.1 Options A and B as a full table; D4.2; D5.1; D5.2 (including the
  encrypted-copy clause at 25, third parties at 75, and "revoked counts as 0"); D5.3; D6.1 (the FIPS 199 mapping);
  D6.2 at 0, 25, 50 and 100 (including "confidential business data" at 50, which conflicts with Report 5's 50).
- **Kept or adapted in section 3 only:** the D1.1 100 text (G1, narrowed); the failed-renewal clause (G3); the
  human-use clause (G4); the access-or-trust list for D3.2 at 100 (G5); the class reading for D4.1 at 75 (G6 option
  (a)); the Q90 reading (G8).
- **The common conventions** (earlier section 2). Coding rule v2 and Report 5's own "a score is assigned only when its
  stated condition is supported" cover the same ground.
- **All telemetry forms and numeric cut-points** (the "Telemetry" bullets under every signal). Report 5 already gives
  numeric bands for D1.2, D2.3, D2.4 and D3.1 (question 8).
- **Earlier conflict rows withdrawn:** S16 D4.1 (Tier-1 is stated, so 75 is met; 100 needs the root, and S25's card
  says a root subscription is not the apex); S29 D4.1 (Report 5's key-vault branch at 25); S04 D5.2 (50 needs a
  broad-audience location, which "hardcoded into all twelve workloads" does not state, so M stands); S12 D5.1 (no
  D5.1 level is stated; A stands); S10 D2.1 (consistent under Report 5's "enabled" wording, no longer fragile); S18
  D4.1 under the class table (restated on Report 5's 100 text, section 5.2). **Restated on Report 5 grounds:** S08 and
  S17 D4.1. **Kept:** S07 and S26 D1.1; S13 D4.1.
- **Questions:** Q117 and Q119 are proposed for closure; Q115, Q116, Q118, Q120 and Q121 are reworded; Q114 is
  reworded (section 7).
- **Sources:** the public sources added for the earlier wording stay in `SOURCES.md` as a record of what was read.
  They no longer support any governing anchor. Only OWASP NHI10 (G4) is still used for new text.

## 5. S01-S30 re-checked against the governing anchors (report only; no recode)

Inputs: `docs/nhi-v3-reference/data/scenarios_v3_signals_v2.json` (coding rule v2). Arms 1 and 2 differ only in the
D4.3 cells whose AN reads "Not stated", which are A or M by the arm rule, so the findings hold for both arms.
Method: every S, S0 and R cell checked against the governing anchor (for R, at the floor). Every A cell checked for a
stated fact that certainly meets an anchor above 0, allowing for "scored once" (T6). M cells cannot conflict. I read
all 30 cards in full.

### 5.1 Conflicts (the anchor text plainly gives another value, or two cards with the same fact are coded differently)

1. **D4.1, administration over a tier not shown critical: S08 S:50, S14 S:75, S20 S:75** (gap G6).
   - S08 AG: "The integration identity retains Contributor permissions." BC: "The cloud resources covered by
     Contributor permissions are not itemized." (D6.1 M.)
   - S14 AG: "The identity has effective administrative delete permissions over a protected production recovery
     archive." (D6.1 S:25; no tier stated.)
   - S20 AG: "A ClusterRoleBinding grants that service account the global cluster-admin role." BC: "the cluster
     business tier is not specified." (D6.1 M.)
   - Under Report 5's literal 75 ("across a critical environment tier"), none of the three meets 75, and all three
     exceed 50's "without infrastructure management or IAM-altering authority". Under the class reading (G6 (a)), S08
     conflicts (50, should be 75). Under the tier reading (G6 (b)), S14 and S20 conflict (75, should be 50). Report 5
     itself coded S08 50, S14 75 and S20 75 [precedent], so the inconsistency predates v3.
   - Arithmetic, no output computed: D4.1 enters only the capability side of impact. S08 and S20 have D6.1 M, so the
     effect depends on the high vector. For S14, consequence is level 4 (D6.2 = 100), so impact = MIN(ceil((capability
     + 4) / 2), 4) = 4 whether capability is 2 or 3. A recode of S14 could not change its v3 impact.
2. **D4.1 at 100, S17 S:75.** Report 5 at 100: "Unconstrained tenant-wide or organization-root administrative authority
   capable of changing global identity/role definitions". S17 AG: "The registration has application-level
   Directory.ReadWrite.All and RoleManagement.ReadWrite.Directory permissions". Application-level permissions apply
   tenant-wide, and role management changes role assignments in the directory. On a plain reading the 100 text is met
   [opinion]. Report 5 coded S17 at 75 [precedent], so the researcher read "Unconstrained" or "role definitions" more
   narrowly. Arithmetic: D6.1 is S:100 (consequence level 4), so S17's v3 impact cannot change. Its D4.3 is already
   100.

### 5.2 Possible conflicts (depend on a stated reading)

3. **D4.1 at 100, S18 S:75.** S18 AG: "Domain Admin membership provides directory-wide control of users, groups,
   systems, Group Policy, domain controllers, and privileged domain memberships." BC: "The forest-root directory is the
   production enterprise authentication control plane." Report 5's 100 includes "or equivalent root control-plane
   settings". Whether Domain Admin in the forest root is equivalent is a reading. Report 5 coded 75 [precedent].
   Impact cannot change (D6.1 S:100).
4. **One sentence scored in two signals, S18 D4.2 S:75 and D5.2 S:75.** S18 ET: "The runner processes pull-request
   code from lower-trust developer environments. A hybrid runner route connects that execution context to the
   privileged environment." D4.2 at 75: "Verified lower-to-higher lifecycle bridge into Production with control-plane
   administrative authority". D5.2 at 75: "Untrusted code can execute in a CI/CD workflow and dynamically access
   active deployment secrets". Report 5 coded S18 D4.2 = 75 and D5.2 = 0 (assumed normal) [precedent], so it scored
   the fact once. S23, with the same kind of fact, has D5.2 S:75 and D4.2 A. Report 5 treated S21's two 100 values as
   "separate facts" (section 6, item 2), and the same reading can apply here: a route into the privileged environment
   and a credential reachable by untrusted code [opinion].
5. **D3.2 (agent part), S12 S:50.** D3.4 at 50 needs "evidence supports that prompt injection or a semantic guardrail
   bypass changed agent behavior and caused tools to target unfamiliar or unmapped data/index locations". S12 ET: "An
   inbound retail request contained instructions unrelated to the approved summarization task." OB: "Execution
   telemetry records agent tool calls to directory-schema lookup and employee-path enumeration outside its normal
   workflow." The v3 card does not state that the instructions caused the calls; Report 5's scenario text did ("Malicious
   prompt-injection strings ... manipulate"). The value 50 holds if ET is read as that evidence, or under G5 (tool
   behaviour only). Otherwise the lowest certain level is 25 (D3.2: "Localized, isolated, non-recursive discovery
   command(s)").
6. **D3.1, S13 S:50.** D3.1 at 50: "a hyper-acute transaction surge exceeding 15x baseline rate concentrated within a
   one-minute window". S13 OB: "forty-five lookups for unrelated application secrets in alphabetical order over thirty
   seconds, substantially above the normal lookup pattern"; CL: "normally reads three database connection strings at
   container startup". From the card, 45 against 3 is 15 times, which does not "exceed" 15x. The 18x figure is in a
   Report 5 researcher clarification ("measured as an 18x baseline-rate surge"), not on the v3 card. The value rests
   on Report 5's fact, not on the card text. If 50 is not met, 25 needs "bounded and fully resolved", which the card
   does not state either.
7. **D1.1, S07 A and S26 A (owner-held credential of unstated type).** S07 IW: "An automated HashiCorp Vault process
   rotates a database credential." S26 CL: "Its identity has active database authentication parameters." The 0 anchor
   needs a "Passwordless architecture ... no static credential secret". A rotated database credential is a static
   secret, so 0 is contradicted, and every static mechanism is at least 25 on the Report 5 order (25 asymmetric, 50
   symmetric, 75 weak). The lowest certain level would be 25 (T6). Report 5 coded both 0 [precedent].
8. **D4.1, S13 R [25, 100].** SPEC_v3 at 50: "read access to sensitive or regulated cleartext". S13 AG: "The identity
   can perform Key Vault secret lookups; its maximum allowed secret scope is not specified." CL: "reads three database
   connection strings". If database connection strings are sensitive cleartext, the floor is 50. Report 5 coded 25
   [precedent].
9. **D1.2, S24 S0.** D1.2 at 0: "Dynamic short-lived tokens with validity of one hour or less (<= 1 hour)". S24 CL:
   "The metadata service can issue an active, short-lived non-production infrastructure token." "Short-lived" does not
   state one hour or less. The 25 anchor (automated renewal under 90 days) is certainly met, the 0 anchor is not. T7
   lists "short-lived" as an S0 example, and Report 5 coded S24 D1.2 as supported 0 [precedent]. No likelihood effect
   is possible in v3: S24's likelihood already rests on D5.1 and D5.2 at 75.
10. **D1.3, S20 A.** D1.3 at 25: "Credential is used by multiple identical replicas/pods in one localized cluster or
    namespace as part of one intended workload." S20 IW: "A Kubernetes monitoring daemonset"; CL: "The daemonset uses
    its Kubernetes service-account identity." A daemonset runs one pod per node, but the card does not state more than
    one pod. Each pod also gets its own projected token, so whether the "credential material" is shared is a reading.
    Weak. Report 5 coded 0 [precedent].

### 5.3 Ruled cells where the value rests on precedent or a ruling, not on anchor text (no question reopened)

- **D6.1 "production, tier not stated": S21 S:25, S14 S:25, S05 R [25, 100].** Report 5 at 25 describes a "Tier-3
  non-critical business utility ... no interruption of primary production pipelines". The cards do not state that
  either. Q98 ruled S21 at 25 (lowest certain). Report 5 coded S21 and S05 at 75, and S19 ("a single bucket") at 50
  [precedent].
- **D6.2 at 25 with no recovery fact: S11, S12, S18.** Report 5 at 25 needs "recovery occurs within minutes" through
  "automated redeployment/re-pull". S11 BC states an "RTO below one hour" (a D6.1 fact); S12 BC states "They are not
  regulated records"; S18 BC states only the control-plane role (Q112 kept S:25). Report 5 coded all three at 25
  [precedent]. G10 is the related gap.
- **D1.2, S09 R [50, 100].** The floor rests on Report 5's value for the same fact (D2.4 = 50) [precedent], not on
  anchor text (G3).
- **D5.2, S22 S:50.** Broad-audience logs; Report 5 value 50 [precedent] (section 3, "Also uncovered").

### 5.4 Consistent (summary)

Every other S, S0 and R cell meets its governing anchor at the coded value or floor. Close matches worth naming:
- S03 D5.2 50: "private keys in cleartext within broad-audience internal repositories";
- S15 D5.2 25: "outbound credential-signature packet intercepted and permanently terminated at the corporate perimeter";
- S23 D5.2 75: "Untrusted code can execute in a CI/CD workflow";
- S24 D5.1 75: "SSRF";
- S11 D3.1 25: "exceeding 10x baseline velocity, bounded and fully resolved within a contiguous window shorter than
  15 minutes";
- S29 D4.1 25: the key-vault branch;
- S06 D2.1 100: "host/workload has been permanently deleted ... identity remains enabled and retains active effective
  entitlements";
- S04 D1.3 75: "across distinct application stacks or business units";
- S10 D2.3 100: "365 days or longer";
- S19 D5.3 100: "wildcard trust";
- S14 D6.2 100: "irrevocable destruction of disaster-recovery resources";
- S26 and S28 D6.2 75 (regulated data, SPEC_v3 text).

S06 and S08 D2.2 S:50 (rule (6), "no current owner") match Report 5 at 50, "material required fields are
absent/sparse". 75 needs a named owner "verified as terminated/offboarded", which neither card states.

**A cells.** No other A cell has a stated fact that certainly meets an anchor above 0, after "scored once": S19's
wildcard trust is scored in D5.3, S23's fork route in D5.2, and S04's business units in D1.3. **Report 5's D5.2
MISSING row** ("Scanner coverage ... cannot be verified") is not applied to S01-S30. Report 5 itself coded D5.2 as
assumed normal wherever the scenario was silent, and M only for S02 [precedent]. Coding rule v2 rule (3) governs
unmentioned facts. The MISSING row matches the lab convention (telemetry cards are never assumed normal).

**Counts.**
- 1 conflict group of 3 cells (item 1) and 1 plain-reading conflict (item 2);
- 8 possible conflicts (items 3-10);
- 4 groups of ruled or precedent-based cells (section 5.3).

Against the earlier version (3 definite and 8 possible), 6 rows are withdrawn and 6 are new: S14 and S20 (in item
1), S18 D4.2/D5.2, S12 D3.2, S13 D3.1, S24 D1.2 and S20 D1.3. Those are 7 cells: S14 and S20 count as one row.
Nothing was computed.

## 6. Report 5 statements that bear on decisions already made or questions open

1. **Azure criticality mapping (Q77).** Report 5 says the Report 4 values "30, 60, 80, and 95 ... are not substituted
   into the current 0/25/50/75/100 D6.1 rubric". My Q77 recommendation (nearest step: 30 to 25, 60 to 50, 80 to 75,
   95 to 100) does exactly that substitution, so it contradicts the researcher's own earlier statement.
   **Revised recommendation:** the register declares each lab target's tier and dependency facts (Tier-4 sandbox,
   Tier-3, Tier-2 standalone, Tier-1 with RTO under one hour, organisation root), and D6.1 is scored from the Report 5
   tier anchors. The 0-100 numbers are reported only as historical annotations. Q77 stays open for the researcher.
2. **S21 D5.1 and D5.2 (Q119).** Report 5 S21: "Treat the unauthenticated public endpoint and the public credential
   disclosure as separate facts for D5.1 and D5.2". This answers Q119 in the researcher's own words.
3. **Workload association split (Q117).** Report 5 D2.1 at 75 and 100 both require "enabled". This answers Q117: the
   split was in the researcher's text.
4. **S29 permission depth (Q109 ruling, S:25).** The Report 5 25 anchor's key-vault branch supports the ruling.
5. **Credential mechanism convention for the lab (Q88a).** Managed identity 0, certificate or asymmetric key 25,
   client secret or API key 50 matches Report 5 D1.1 at 0, 25 and 50. Q88b (permission-depth class table) is replaced
   by the Report 5 D4.1 text plus G6.
6. **Coding rule v2, test T5.** T5 says "Most anchor texts are not in the repository ... use the level the existing data
   give the same kind of stated fact on other cards". With Report 5 adopted, anchor text exists for every level but
   D1.1 at 100. The floors set by precedent (S09 D1.2, S05 D6.1) remain precedent-based (section 5.3). The T5 sentence
   would need a wording update later (not made here; the rule file is unchanged).
7. **Report 5 cards differ from v3 cards.** Several Report 5 values rest on scenario text that the v3 cards rewrote
   (for example S12's prompt injection, S13's 18x figure, S14's "actively issues bulk delete operations"). This is the
   facts-changed audit already open as Q3. Precedent values are therefore a guide, not a ruling, for the v3 cards.
8. **Lab evidence states.** Report 5 Appendix F: assumed normal means "Use zero only under the baseline convention" and
   "Numerically populated but not verified evidence"; NOT_APPLICABLE needs "rationale required". This is consistent
   with the lab convention (never assumed normal on telemetry cards) [evidence-backed].

## 7. Questions for the researcher (revised; priority order)

Q114, Q115, Q116, Q120, Q118, Q119, Q121, Q122, Q123, Q124; Q117 for closure. Full rows are in `OPEN_QUESTIONS.md`.

1. **Q114: Make the Report 5 score tables, with the SPEC_v3 revisions, the governing anchors?** Use them for checking
   codes, the second-coder pack and the lab rules. Also: do the "scoring-rules tables" Report 5 mentions exist (they
   are not in the docx)? **Recommendation: yes; supply the scoring-rules tables if they exist; until then the score
   tables alone govern. Q14 and Q35 can then close, and Q78 and Q88 mostly.**
2. **Q115: Administration over a tier not shown critical (S08 at 50, S14 and S20 at 75).** Option (a): class reading,
   75 at any tier. Option (b): tier reading, 50 below a critical tier. **Recommendation: (a), because the tier is the
   asset's property (D6.1). Report S08 as the conflict; any recode is a separate decision with before and after
   outputs.**
3. **Q116: Tenant-wide role management (S17) and forest-root Domain Admin (S18) at 100?** **Recommendation: report S17
   as a plain-reading conflict and S18 as possible; no recode. Their v3 impact cannot change; other models not
   computed.**
4. **Q120 (reworded): D3 anchors that require confirmed misuse.** Under the scope statement, are D3.1
   at 100, D3.2 at 100, D3.4 at 100 and the prompt-injection clause of D3.4 at 50 outside the model? **Recommendation:
   yes; adopt G5 (same conditions without the confirmation clause); keep D3.3 at 75 and 100 as anomaly conditions.**
5. **Q118: Lowest-certain readings.** (a) S07, S26 D1.1: 25 instead of A? (c) S13 D4.1: floor 50? (d) S24 D1.2: 25
   instead of S0? (e) S20 D1.3: 25 instead of A? (b) S04 D5.2 is withdrawn. **Recommendation: rule each as a
   coding-rule question; report either way; note that Report 5 used the lower value in each case.**
6. **Q119 (reworded): S18 D4.2 and D5.2 from one sentence.** (S21 is answered by Report 5.) **Recommendation: two
   conditions, as Report 5 reasoned for S21; disclose that Report 5 scored only D4.2 for S18.**
7. **Q121 (reworded): numeric bands for the lab.** **Recommendation: use the Report 5 numbers as written (D1.2, D2.3,
   D2.4, D3.1); my earlier numbers are withdrawn.**
8. **Q122 (new): the D1.2 merge conflicts (G2).** **Recommendation: one text per credential type (certificates on the
   D2.4 text); the connectivity-loss clause goes to D6.**
9. **Q123 (new): D1.1 at 100 (G1).** **Recommendation: approve the narrowed text for the lab and the second coder;
   leave the Missing range unchanged and state the structural fact.**
10. **Q124 (new): the remaining gap texts as a block (G3, G4, G9, G10).** **Recommendation: adopt, disclosed as
    written after results.** G6 is decided by Q115, G8 by Q90.
11. **Q117: propose closure** (Report 5 D2.1 already requires "enabled").

## 8. Sources used in this version

- **NHI Progress Report 5** (the researcher's own practicum report): Appendix A (A4 dimensions, A5 formula, A6
  missing evidence, A8 definitions and score tables), Appendix B (scenario values and researcher clarifications),
  Appendix E (Azure lab, the criticality-value sentence), Appendix F (evidence states). Text extracted from the docx
  (SHA-256 `1468bf738a29fee51526a3c84051f0d0d590393e0a3715c3862eec514f60db76`); the score tables were quoted by script
  from the extract, not retyped. New row in `SOURCES.md`, type "researcher's own prior report".
- `SPEC_v3.md` sections 1-4 and 10; `arm-coding-rule-v2.md` sections 1.1-1.2; `review_cards.json`;
  `scenarios_v3_signals_v2.json`.
- OWASP NHI Top 10 2025, NHI10 (existing row; G4 only).

Method claims about the anchors rest on the researcher's own reports and the spec. They are not external validation.
No level rests on a PRAC or IND source.
