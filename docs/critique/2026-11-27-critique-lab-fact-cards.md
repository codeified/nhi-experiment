# Critique: lab fact cards for the guide-based (NHIMG) coding, checked against the extraction output (2026-11-27)

Reviewer: independent-critic. Scope: `results/2026-11-27-azure-lab-nhimg/fact-cards/lab_fact_cards_telemetry_plus_declared.md`
and `lab_fact_cards_telemetry_only.md` (cards L01, L02, L06, L07, L10), the README in that folder, and the writer's
handoff `docs/context/handoffs/2026-11-27-java-implementer-lab-fact-cards.md`. Source: `results/2026-11-27-azure-lab-extraction/`
(`extraction_cells.csv` raw column, both `lab_cards_*.json`, `run_manifest.json`). Rubric: `docs/research/nhimg-card-scores.md`
section 2. Rulings: DECISIONS.md 2026-11-25 (identity type in the telemetry-only view; Q129; Q131 and its catalog-check
amendment). Code read only to explain fields (`LabExtractor.java`, `DeclaredInputs.java`, `lab-rules-draft.json`,
`declared.example.json`).

Not opened, as instructed: the intent-predictions and scoring folders, home-directory exports, `scripts/azure-export/local/`.
Disclosure [evidence-backed]: the extraction CSV holds signal scores, so I saw them. I also read the java-implementer's
2026-11-27 v1 handoff, which quotes lab model levels. I am not the coder, and neither fact affects a check of fact against source.

**How numbers were produced.** (a) A throwaway script (scratchpad, not in the repository; `python3 -I`) printed every BASE
and DG9 row of `extraction_cells.csv` with its evidence class, sources, reason and raw value. I compared each card
sentence with these rows by hand. (b) A second script compared the CSV raw column with both card JSONs: BASE 85/85 rows
and DG9 85/85 rows match on raw value and evidence class. (c) The same script diffed the plus-declared JSON against the
telemetry-only JSON per card and signal. Only D4.3, D6.1 and D6.2 (all five cards) and L07 D4.1 differ. (d) SHA-256 of the
three source files and the two card files equal the README values. (e) A text search of the cards for signal ids, provenance codes,
capability-class codes, "score", "level", "model", "predict" and type codes found one hit: "(AGT)" on L10 in both views.

## Verdict per card and view

"Values" means the numbers, counts, names and booleans. A card fails if any sentence states something the source does not support.

| Card | Plus declared | Telemetry only |
|---|---|---|
| L01 | **Fail, minor.** Every value matches. Shared errors S1 to S3 apply | **Fail.** Shared errors S1 to S3, plus T1, T2 and T4. Sensitivity sentence pending ruling R1 |
| L02 | **Fail, minor.** As L01 | **Fail.** As L01 |
| L06 | **Fail, minor.** S1 to S3, plus #8 (network sentence mislabelled) | **Fail.** S1 to S3, #8, T1, T2 |
| L07 | **Fail.** S1 to S3, plus #5 (dormancy wording) | **Fail.** S1 to S3, #5, T1, plus T3 (it states an action list the source does not hold in this view) |
| L10 | **Fail.** S1 to S3, plus #3 (agent label wrongly attributed to the directory) and "(AGT)" | **Fail.** S1 to S3, #3, T1, T2. Sensitivity and agent label pending rulings R1 and R2 |

No numeric value on any card is wrong [evidence-backed, method (a)]. I checked every count, lifetime, age, window, network,
role, target, tier and category. Every failure is about wording, attribution or which view a fact belongs to.

## Ranked issues

| # | Issue | Effect on the coding | Tag |
|---|---|---|---|
| 1 | The telemetry-only L01, L02 and L10 cards say "the catalog query flags the data as sensitive". That flag reaches this view through the catalog record. My 2026-11-26 critique (item 3) found that it carries declared sensitivity, and the issue is still open | Data-sensitivity part: about 5 on three telemetry-only cards instead of U, while L07's similar basis is removed | evidence-backed (mechanism, source); opinion (what the ruling meant) |
| 2 | "SQL logs: not in the export" is false on all 10 cards. The export holds 15 SQL rows, but the last one is 50 hours before the cutoff, so the extraction treats the source as not covering the window | Little effect on scores (usage on the databases is unknown either way), but it is a false fact on every card | evidence-backed |
| 3 | L10: "Identity type read from the directory: agent identity" is wrong. The directory shows a user-assigned managed identity, and the agent label comes from the declared type. The telemetry-only view therefore contains a declared-derived fact that the 2026-11-25 ruling does not cover | Human-use and usage readings on L10; which facts belong in which view | evidence-backed |
| 4 | Telemetry-only action lists: L07 states "read" while L06 says "not specified". "Not specified in the export" is false (the export has them). The catalog actions are observed and were meant to stay in this view | Write and read sub-codes: U on four telemetry-only cards because of how the source is packaged, not because the facts are absent | evidence-backed (source); opinion (what to do) |
| 5 | Short sign-in windows: "covers 0 days" sits next to "2 active days", and L07's "at least 0 days" can read as dormancy | L07 usage could be read as dormant (7) on a log that covers under one day | evidence-backed (fields); opinion (risk of misreading) |
| 6 | "Rotation history: not observed (the credential-change activity list is empty)". By ruling, rotation is not read at all. The export holds audit rows named "Update application – Certificates and secrets management" | Age: "not observed" can be read as evidence that no rotation happened | evidence-backed |
| 7 | Source-class labels differ from the source. Sign-in, Key Vault and network facts are "generated traffic" in the source but "observed" on the cards. The managed-identity credential sentence is "fixed by type" in the source but "configured" on the cards. Service-principal owner records are "configured" in the source but "observed" on the cards | Exposure and age for managed identities rest on a type rule, not an observation. Whether to disclose generated traffic needs a ruling (R4) | evidence-backed (mismatch); opinion (R4) |
| 8 | L06: "Key Vault sign-ins came from 2 networks". The source pools managed-identity sign-in rows and Key Vault rows | Low | evidence-backed |
| 9 | Small text defects: garbled telemetry-only preamble; "(AGT)" type code; telemetry-only L01 and L02 name "the target" (a declared designation); a double space on L06 | Low | evidence-backed |
| 10 | Environment (production or not) is not stated on any card. The source has no environment field. An explicit line would stop "Tier-1" being read as "production" | Criticality part (U, versus 8 if production is assumed) | opinion |
| 11 | L10 tier and category pairing: the export does determine it (primary target first) | Low: under the worst-channel rule both pairings give the same maximum | evidence-backed (code); opinion (effect) |

## Shared errors (all ten cards)

**S1. SQL and storage logs [evidence-backed].** Each card's "Observed behavior" (service principals) and every
"Evidence limits" line says "Storage-account logs and SQL logs: not in the export". `run_manifest.json` `log_coverage`
records SQL with `rows_in_export_window: 15`, `earliest_days_before_T: 2`, `latest_hours_before_T: 50`. Storage shows
`rows_in_export_window: 0`. In `LabExtractor.window()`, a source whose latest record is older than `coverage_slack_days` (1)
before the cutoff is "no record near the cut-off (ingestion stopped)". That is why D3.1 and D3.2 list `sources_not_covered:
["STG","SQL"]`. Evidence against: the raw cell itself says only "not covered", and "not in the export" is a fair loose
paraphrase for storage.
*Correction:* "Storage-account logs: no rows in the export. SQL logs: in the export, but the last record is about 2 days
before the cutoff, so they do not cover the window and nothing is read from them."

**S2. Rotation wording [evidence-backed].** For L01 and L02, raw D1.2 is `"rotations_in_window": "M: rotation history not observed
(credential-change activity list is empty by ruling)"`. The accepted 2026-11-25 ruling was to "leave the credential-change
activity list empty", so the audit log is not read for rotations. The manifest's `observed_values_for_freezing.audit_activity_names`
includes "Update application – Certificates and secrets management". I cannot tell whether those rows concern NHI01 or NHI02
without the raw export, which I did not open. "Not observed" invites the reading "no rotation was seen".
*Correction:* "Rotation history: not read from the export (an extraction ruling excludes credential-change events);
not specified."

**S3. Source classes [evidence-backed mismatch].**
(a) Sign-in counts, active days, days since last sign-in, networks, autonomous systems and countries have
`evidence_class: "generated traffic"` but are labelled "[observed, ...]". See ruling R4.
(b) On L06, L07 and L10, "the platform manages the credential; no owner-held credential or secret is configured [configured,
identity overview]" comes from cells with `evidence_class: "fixed by type"`, reason "managed identity: no owner-held credential (MI
overview)". *Correction:* "[inferred from identity type (managed identity), not read from configuration]". The rubric's exposure 1
and age 1 rest on this sentence, so its class should be accurate.
(c) L01 and L02 ownership: D2.2 is `evidence_class: "configured"`. *Correction:* "[configured, directory]" in place of "[observed, directory]".

## Card-specific points

**#3. L10's agent label [evidence-backed].** `LabExtractor` line 122 maps a declared "AGT" to the "UMI" kind. Line 134
then sets `type = "AGT"` only when the declared type is AGT. So the directory and ARM show a user-assigned managed identity,
and the agent part is declared. The 2026-11-25 ruling keeps "the identity type (service principal or managed identity)" in
the telemetry-only view "because the export observes it and it is not a declared input". That reason does not hold for the
agent label. Evidence for keeping it: the template comment says the type is kept "to tell an agent's managed identity apart
from a plain one", and the telemetry-only JSON itself carries the agent-only notes (D1.3 "human use through the agent app", D3.2
"agent tool-call logs"), so the card matches its JSON.
*Correction (plus declared):* "Identity type read from the directory: user-assigned managed identity [observed, directory]. It
is the managed identity of an AI-agent application [declared]." Drop "(AGT)" in both views. *Telemetry only:* depends on R2.

**#5. Short windows and L07's wording [evidence-backed fields; opinion on misreading].** Window days are
`Duration.toDays()` (floored). Active days are distinct UTC calendar dates (`LabExtractor` line 436, `substring(0, 10)`).
The managed-identity sign-in log starts less than 24 hours before the cutoff (`earliest_days_before_T: 0`). So "2 active days" means
two calendar dates within less than 24 hours, and the service-principal log (1 day, floored) works the same way.
*Correction (L06, L07, L10 Evidence limits):* "Managed-identity sign-in log: less than 1 day of history before the cutoff." In
the active-day counts, add "(calendar dates, UTC)".
*L07 Observed behavior, correction:* "No managed-identity sign-in row for this identity in the export. That log starts less
than 1 day before the cutoff, so whether the identity was used before then is not specified." Remove "'at least 0 days'". Rubric
usage 7 needs "observed inactivity", and a log that covers under one day does not show inactivity. Rule C3 covers this only
if the coder reads it that way.

**#8. L06 network sentence [evidence-backed].** D3.3 sources are `MI-SI KV`. *Correction:* "Sign-in and Key Vault log rows for this
identity came from 2 networks (public address class, pseudonymised); autonomous systems: none resolved; country: none resolved."

**L10 network [evidence-backed; low].** D3.3 reason: "IP empty on all rows" (3 sign-in rows). The card says nothing about networks.
*Addition:* "Network origin: the IP address is empty on all 3 sign-in rows, so network, autonomous system and country are not
specified." This prevents silence being read as "nothing unusual".

## Telemetry-only view

**T1. Preamble [evidence-backed].** The sentence "declared facts (workload, need, tier, data sensitivity); the action lists of
grants are also not in this view are removed" is garbled. *Correction:* "Telemetry-only view: declared facts (workload, need,
tier, data sensitivity) are removed. Action lists of grants are also absent, because the source holds them only together with
the declared need."

**T2. "Not specified in the export" for action lists (L01, L02, L06, L10) [evidence-backed].** The export does hold them (see
the plus-declared view). They are absent from this view's JSON because the whole D4.3 cell is removed (reason "declared need
removed (telemetry-only view, DG9)"). *Correction:* "Actions the grant allows: removed in this view". If R3 decides otherwise, state
the actions instead.

**T3. L07 "Actions available under the role: read [configured]" [evidence-backed].** Telemetry-only L07 D4.1 raw is
`{"role": "Storage Blob Data Reader", "class": ..., "scope": "resource", "target": "APP03"}`, with no action list. The D4.3 cell
that held `granted_actions_at_highest_class: ["read"]` is removed. The card treats L07 and L06 differently. Evidence against: rubric
C4(a) lets the coder read "Storage Blob Data Reader" with its published meaning, so a coder reaches "read" anyway.
*Correction:* as T2, for consistency.

**T4. L01 and L02 "Business consequence. The target is APP06." [evidence-backed; low].** "Primary target" exists only in the
removed D6.1 cell. APP06 is still in D5.1, so naming the resource is fine, but calling it "the target" uses the declared
designation. *Correction:* use the L06 wording, "Declared tier and declared data sensitivity are removed in this view", and keep
APP06 in Exposure.

**#1 / R1. Catalog sensitivity flag.** Telemetry-only L01, L02 and L10 D4.1 raw: `sensitive_read: true`, evidence class
"observed (researcher catalog query)". So the card matches its JSON [evidence-backed]. The researcher types the catalog record
(`declared.example.json`, `catalog_check.identities.*.sensitive_read`). The catalog query reads role membership and permissions,
not data classification. So "sensitive" most likely restates the register's declared sensitivity (critique 2026-11-26 item 3;
probe `DG9 L01 D4_1 prov=S val=50 declared=false`) [evidence-backed mechanism; opinion on intent]. The 2026-11-25 catalog
ruling says the *grant* stays in the telemetry-only view because it is observed. It says nothing about sensitivity. Under the
rubric this one sentence sets the data-sensitivity part (5 rather than U) on three of five telemetry-only cards, and L07's
equivalent basis is removed. Separately, in both views "the catalog query flags" credits the query with a classification it
does not perform. *Correction if kept:* "The researcher's catalog-check record marks the grant as reading sensitive data."

## Facts the rubric reads that the cards omit (check 2)

The cards cover the impact parts (role or grant, actions, scope, target, tier, category), exposure (mechanism, storage
"not specified", network settings, federation, leak feed), age (lifetime, expiry, oldest age, rotation), ownership,
usage (counts, recency, need versus grant) and override flags (leak feed, no detection source, interactive check not evaluated,
human use through the agent not visible) [evidence-backed, rubric 2.1-2.6 against raw]. Omissions:
- L10 IP empty on all rows (above).
- L06 role reads secret values (`sensitive_read: true` from the role table, kept in both views). The coder can infer it from
  "Key Vault Secrets Officer" under C4(a), so it is low [evidence-backed field; opinion on effect].
- `escalation_capable: false` (all five, both views) feeds the control sub-code. It is a derived classification from the role
  table, much like the sensitivity flag the writer did include. Include both or neither. I lean towards neither, because a coder
  infers built-in roles under C4(a), and for the catalog grant "a database grant ... read" already gives control "no" [opinion].
- Environment: no field exists. Add "Environment (production or not): not specified in the export" (#10) [opinion].

## Leakage (check 3)

No signal ids, provenance codes, capability classes, scores, levels, model names or predictions [evidence-backed, method (e)].
Exceptions: "(AGT)" (a type code; remove it). "RES-3a5fe6ceb2ab" is a pseudonym, not a code, and is acceptable. Research ids
(NHI01, APP06) follow the lab convention.

## Absent data read as normal (check 4)

Mostly good. "No anomaly or detection source is in the export", "Interactive user-agent check: not evaluated" and "leak status is
not specified" meet rule C3. Two exceptions: rotation "not observed" (S2) and L07's "at least 0 days" (#5).

## The writer's ambiguities

The handoff lists five. The brief mentions six. I take the sixth to be the telemetry-only action lists, which the preamble raises.
This is an assumption; if a different sixth was meant, it is not covered here.

1. **Catalog sensitivity flag in telemetry-only.** The card matches its JSON [evidence-backed]. Whether the flag belongs in
   this view needs ruling R1 [opinion]. Recommend: remove it from the telemetry-only cards until the researcher rules.
2. **L10 tier pairing.** Determinable [evidence-backed]. `DeclaredInputs.allTargets()` puts the primary target first, so
   element 0 is APP02 (Tier-2, confidential) and element 1 is the further target (Tier-1, regulated or highly sensitive). The
   further target's name is not in the raw D6 cell. D5.1 lists only APP02 and APP06 as targets, and DECISIONS 2026-11-25 (Q129)
   names APP06. *Suggested text:* "APP02 (primary): Tier-2, confidential. Second target (APP06 in the target list): Tier-1,
   regulated or highly sensitive [declared]." Effect on coding is small, because the rubric takes the worst channel [opinion].
3. **L06 window counts.** Explained in #5: calendar dates within less than 24 hours [evidence-backed]. Reword as proposed.
4. **Host resource RES-3a5f....** The same pseudonym, with identical settings, appears in D5.1 for L06, L07 and L10, and it
   is not their declared target. Reason text: "targets and hosts". So it is most likely the one shared host (web access restrictions
   suggest a web app) [evidence-backed pattern; opinion on role]. The card's neutral wording is acceptable. "Host" should not be
   stated as fact unless the researcher confirms it.
5. **Oldest-credential reading of the age field.** Correct [evidence-backed]. `max_age_days_at_T` is the maximum over active secrets
   and certificates of (cutoff minus start) (`LabExtractor` d12), so it is the oldest active credential. Whether a credential
   issued 58 days ago counts as "rotated within the last year" (age 4 or 4p) is a coding question, not a card fact [opinion].
6. **Telemetry-only action lists.** See T2 and T3, and ruling R3 [evidence-backed inconsistency].

## Items needing a researcher ruling

- **R1.** Telemetry-only: keep or drop "sensitive" on the catalog grants (L01, L02, L10)? Recommended: drop it, or
  keep it labelled as the researcher's catalog-check record. Either way, say so in the paper.
- **R2.** Telemetry-only L10: does the "identity type stays" ruling cover the agent label, which the export does not observe?
  Option A: keep it, labelled [declared, kept by ruling], with the agent notes. Option B: show it as a user-assigned managed
  identity only, and drop the agent notes.
- **R3.** Telemetry-only action lists. Option A (recommended): show the catalog-observed actions (the catalog ruling says observed
  grants stay) and the built-in role actions (configured), because neither is declared. Option B: remove them for all five and
  correct L07. Option A also means the source JSON drops them only through packaging, and that is a java-implementer point.
- **R4.** Should source classes say that sign-in activity is lab-generated traffic? Option A: keep "observed", and disclose it
  in the README and paper. Option B: label it "[observed, sign-in logs; lab-generated traffic]". I lean A, because S01-S30 are
  synthetic too and a label might cue "benign" [opinion].

## Test that would settle the card text

Regenerate both card files from the corrected fact list. Then rerun method (a) as a script: for each card sentence that carries a number
or name, assert equality with the named raw field. Assert that the telemetry-only text holds no fact whose only source is a removed
cell (D4.3, D6.1, D6.2, the declared part of D2.1). Record the new hashes in the README before the coder receives the files.

## Other observation (not a card error)

[evidence-backed] The telemetry-only JSON keeps L01 and L02 D2.1 with evidence class "declared + generated traffic" and reason "no
native binding and no declared workload". So the DG9 view leaves declared wording in one unscored cell. The cards handle it correctly
("removed in this view"). This is for the java-implementer.

## Earlier critique items

- 2026-11-26 item 1 (Q129 multi-target not in the parser): **resolved in the output**. L10 D6.1 and D6.2 raw list two targets
  [evidence-backed, raw]. The scored value was not checked.
- 2026-11-26 item 2 (D6.2 50 for NHI06 and NHI07): **resolved in the output**. Raw `declared_asset_consequence: 50` for L06 and L07
  [evidence-backed].
- 2026-11-26 item 3 (catalog sensitivity into telemetry-only): **still open**, and now visible in the card text (#1, R1).

---

## Re-check of the corrected cards (2026-11-27, second pass)

Scope: `lab_fact_cards_telemetry_plus_declared.md` (SHA-256 5df476399d93657117cf0955523f326aa3a461d72d85188ce2b19f239174396f) and
`lab_fact_cards_telemetry_only.md` (c989c27a1a11fb6c776e5dac426646b4ec9a16f48f90670525650849e02c9074), the folder README, and
the researcher's rulings Q145 to Q148 (DECISIONS.md, 2026-11-27). Source: `results/2026-11-27-azure-lab-extraction/`. Not opened:
the intent-predictions and scoring folders, home-directory exports, `~/nhi-lab-private/`, `scripts/azure-export/local/`.

**How produced.** (a) `shasum -a 256` of both card files and the three source files: all five equal the README values
[evidence-backed]. (b) A throwaway script in the session scratchpad (`python3 -I`, not in the repository) printed every BASE and DG9 row
of `extraction_cells.csv` with evidence class, sources, reason and raw value, without the value or provenance columns. I compared every
card sentence with these rows by hand. (c) The same script diffed BASE against DG9. The only differences are D4.3, D6.1 and D6.2 on all
five cards, plus L07 D4.1, as in the first pass. (d) `diff` between the two card files. The only differing lines are the title, the
preamble, Identity (declared workload; the L10 label tag), Access granted (the sensitivity sentence), Access needed and Business
consequence. (e) A case-insensitive text search of both card files for signal ids, provenance codes, "score", "level", "model",
"predict", "PENDING", HTML comments, type codes (AGT, UMI), capability classes (C0 to C9), question ids, replay ids, "Report 5", "SPEC",
"generated", "traffic", "normal", "benign" and "assumed". The only hits are "specified" (from "spec"); there are no real hits.

### Verdict

| View | Result | Why |
|---|---|---|
| Telemetry plus declared | **FAIL (one factual error, text fix only)** | RC1: the catalog check is "taken 6 hours before the cutoff" on L01, L02 and L10. The source says it was about 6 hours *after* the cutoff. Also RC3 and RC4 (low) |
| Telemetry only | **FAIL (two errors, text fix only)** | RC1 as above, plus RC2: the preamble still says action lists are absent, which contradicts Q147 and the card bodies. Also RC3 to RC5 (low) |

Every other fact on both views matches the source [evidence-backed, method (b)]. After the corrections RC1 and RC2 (required) are made,
I would pass both views. RC3 to RC5 are recommended. None of them changes a number.

### New issues, ranked

| # | Issue | Effect | Tag |
|---|---|---|---|
| RC1 | "taken 6 hours before the cutoff" (L01, L02, L10; both views; 6 sentences). Raw D4.1 for all three, in BASE and DG9: `"catalog_check_offset_hours_before_cutoff":-6`. DECISIONS.md 2026-11-27 ("Fact found ... catalog-check timing") says negative means after the cutoff: the query ran about 5.75 hours **after** 18:01:14Z. The writer seems to have read the field name and dropped the sign | Factual error. It also hides the fact that the grant evidence post-dates the cutoff. For a coder this is a point-in-time observation either way, so the effect on the codes is probably small [opinion] | evidence-backed |
| RC2 | Telemetry-only preamble: "Action lists of grants are also absent, because the source holds them only together with the declared need." Under Q147 all five telemetry-only cards now show action lists, so the preamble contradicts the card bodies. It also says nothing about the one declared fact that the ruling keeps (L10's agent label, Q146) | A coder told that action lists are absent, who then finds them, may doubt or discount them | evidence-backed |
| RC3 | Source label for built-in role actions (L06, L07). Telemetry-only: "[configured, role definition]"; plus-declared: "[configured]". The lists ("delete, read, update"; "read") come from the frozen lab rule set's role table (`lab-rules-draft.json` lines 59 and 64, `"actions"`), not from a role definition read in the export. The values match that table and the BASE D4.3 raw `granted_actions_at_highest_class`. Evidence against: the table summarises published built-in roles, and a coder would reach the same lists from the role names under C4(a) | Low. Q147 asks for the source to be labelled, and "role definition" suggests the export read it | evidence-backed (origin); opinion (effect) |
| RC4 | Plus-declared L01, L02, L10: "The catalog query flags the data as sensitive." My first pass (#1) gave a correction "if kept"; it is kept in this view and the correction was not applied. The catalog query reads role membership and permissions, not data classification. The flag is the researcher's catalog-check record, and Q145 treats it as declared | Low. It credits the query with a classification it does not make | evidence-backed (mechanism, first pass); opinion (wording) |
| RC5 | Both preambles: "Nothing is stated that the export does not contain." The catalog grants come from a query outside the export (2026-11-25 ruling), and declared facts are not in the export either. Telemetry-only L10 heading "NHI10, agent identity" uses the declared label without its tag (the body tags it correctly) | Low | evidence-backed |

### Exact corrections

- **RC1 (required; six sentences).** Replace "taken 6 hours before the cutoff" with "taken about 6 hours after the cutoff, outside the
  export". Note: the 2026-11-25 ruling text and the paper still say "before the cut-off". DECISIONS.md records this as open for the researcher.
  The cards must follow the source value, not the ruling text.
- **RC2 (required; telemetry-only line 5).** "Telemetry-only view: declared facts (workload, need, tier, data sensitivity) are removed,
  including the catalog record's sensitivity flag. One declared fact is kept by ruling and marked on its card: L10's AI-agent label. Grant
  action lists are shown with their source (the researcher's catalog check, or the lab's action list for the built-in role)."
- **RC3 (recommended; L06 and L07, both views).** Label the role actions as "[lab rule set's action list for this built-in role]" in place of
  "[configured, role definition]" or "[configured]".
- **RC4 (recommended; plus-declared L01, L02, L10).** "The researcher's catalog-check record marks the grant as reading sensitive data [declared by the researcher]."
- **RC5 (recommended).** Preamble: "Nothing is stated that the source records (export, the researcher's catalog check and, in the full view,
  the declared register) do not contain." Telemetry-only L10 heading: "NHI10, user-assigned managed identity (AI-agent application, declared)".

### Check 1: earlier corrections, applied as written?

| Earlier item | Status | Evidence |
|---|---|---|
| S1 SQL and storage logs | **Resolved** | Text matches my correction on all 10 card-views (Observed behavior for service principals; every Evidence limits line) |
| S2 rotation wording | **Resolved** | L01 and L02, both views: "not read from the export (an extraction ruling excludes credential-change events); not specified" |
| S3(a) generated traffic | **Resolved by ruling Q148 (option A)** | "observed" is kept, and the README line "Sign-in and Key Vault activity ... generated by the researcher's traffic script" discloses it |
| S3(b) managed-identity credential class | **Resolved** | L06, L07, L10, both views: "[inferred from identity type (managed identity), not read from configuration]"; raw evidence class "fixed by type" |
| S3(c) service-principal owner class | **Resolved** | "[configured, directory]"; raw D2.2 "configured" |
| #3 L10 agent label, "(AGT)" | **Resolved** | Plus-declared: directory type stated as user-assigned managed identity, agent label "[declared]". "(AGT)" is gone (method (e)) |
| #5 short windows, L07 dormancy | **Resolved** | "less than 1 day of history"; "(calendar dates, UTC)"; L07 has the corrected sentence, and "at least 0 days" is gone |
| #8 L06 network sentence | **Resolved** | Text matches my correction; raw D3.3 sources MI-SI KV, networks 2, asns 0, countries [] |
| L10 empty IP | **Resolved** | "the IP address is empty on all 3 sign-in rows"; raw D3.3 reason "IP empty on all rows", MI-SI rows 3 |
| #9 text defects | **Resolved**, except the preamble (RC2, a new contradiction created by Q147) | No double space found; "the target" is gone from the telemetry-only Business consequence |
| #10 environment line | **Resolved** | "Environment: not specified in the export" on all 10 |
| #11 / ambiguity 2, L10 tier pairing | **Resolved** | Plus-declared: "APP02 (primary): Tier-2, confidential. Second target (APP06 in the target list): Tier-1, regulated or highly sensitive"; raw D6.1/D6.2 order matches |
| T1 preamble | **Superseded**. It was applied as written, but Q147 made the second sentence false (RC2) | |
| T2, T3 action lists | **Superseded by Q147** (option A of R3) | See check 2 |
| T4 "the target" (telemetry-only) | **Resolved** | Business consequence now uses the L06 wording. APP06 stays in Exposure, from D5.1, which is kept in DG9 |
| #1 "if kept" wording | **Not applied** | RC4 |
| Escalation flag | Not added, as the first pass leaned | |

### Check 2: rulings Q145 to Q148

- **Q145: applied.** The telemetry-only file contains no "sensitive" anywhere (method (e)). The plus-declared file keeps the sentence on L01,
  L02 and L10. Note [evidence-backed]: the source DG9 rows still carry `"sensitive_read":true` for L01, L02 and L10 D4.1. So on this point
  the telemetry-only cards now differ from their source JSON. The cards follow the ruling directly, as instructed, and the parser change (DG9) is in progress.
  After the re-parse, check that DG9 D4.1 for these three no longer reports `sensitive_read: true` (for example, that it reports the
  `"M: ..."` form at `LabExtractor` line 618).
- **Q146: applied.** Telemetry-only L10: "It is the managed identity of an AI-agent application [declared; kept in this view by the 2026-11-25
  identity-type ruling]". The agent notes (tool-call logs, human use through the agent application) are present. They match DG9 D1.3 and D3.2 raw. Heading: RC5.
- **Q147: applied in the bodies, contradicted by the preamble (RC2).** Values: L01 read; L02 read, update; L10 read [researcher catalog
  query]; L06 delete, read, update; L07 read. These equal BASE D4.3 `granted_actions_at_highest_class` for each card [evidence-backed]. DG9
  D4.3 is `{}`, so the source of the telemetry-only lists is the BASE cell, as the ruling intends. Labels: catalog lists correct; built-in role lists, RC3.
- **Q148: applied.** "observed" is kept and the README discloses the generated traffic. The disclosure covers sign-in and Key Vault rows, and the
  source also labels the activity-log counts "generated traffic". All activity-log counts are 0, so this has no practical effect.

### Check 3: facts against the source

Apart from RC1, every count, lifetime, age, window, network, autonomous system, country, role, scope, target, resource setting, tag, owner, federation and tenant
value on both views equals the BASE row (plus-declared view) or the DG9 row (telemetry-only view) [evidence-backed, method (b)]. Examples:
L01 7 sign-in rows / 2 active days / 1 key / 2 networks / 1 ASN / US; L02 3 active credentials, longest 365 days, oldest 58 days; L06 Key Vault 3 rows,
1 distinct operation; L07 APP03 `allow_blob_public_access:false`; L10 D5.1 lists APP02, APP06 and RES-3a5fe6ceb2ab. Coverage lines match `run_manifest.json`
`log_coverage` (SP-SI 1 day floored; MI-SI earliest 0 days; ACT 2; KV 27; STG 0 rows; SQL 15 rows, latest 50 hours).

### Check 4: leakage

No signal ids, scores, provenance codes, capability classes, levels, model names, predictions, type codes, question ids or PENDING/HTML comments in either
card file [evidence-backed, method (e)]. The README contains rulings, question ids and the word "scores". It is not for the coder, and its own
instruction says the coder receives only the fact-cards files. Keep it that way.

### Check 5: absent data read as normal

No wording implies normal for absent data [evidence-backed, reading of all 10 card-views]. Absences are stated as "not specified", "not evaluated",
"removed in this view", "not read ... by ruling", or as a count with its window stated in Evidence limits. RC1 is the nearest risk:
"before the cutoff" presents post-cutoff evidence as if it were available at the cutoff.

### Self-critique

My first pass reported "No numeric value on any card is wrong" and did not flag the catalog-check sign. If the extraction then already held
-6, I missed RC1. I cannot tell from the repository whether that run held -6 or a positive value, because the declared file was changed on
2026-11-27 and the extraction folder is not committed. In either case my first-pass statement does not hold for the current files.

### Other observations (not card errors)

- [evidence-backed] Both results folders are untracked (`git status`: `?? results/2026-11-27-azure-lab-extraction/`, `?? results/2026-11-27-azure-lab-nhimg/`),
  and the README says "Not committed". The manifest records `register_commit` 816c7ee but no code commit. Under the working rule (configuration, commit
  and inputs per run), commit the extraction folder and the card folder, and record the commit in the README, before the coder starts.
- Question for the researcher (recorded here only, as instructed): should evidence gathered after the cutoff (the catalog check, about 6 hours after) appear on export-based
  cards at all? Or should it appear with an explicit "after the cutoff" note, as RC1 proposes? The paper's "taken before the cut-off" needs amending either way.

### Test that settles it

After the edits: (1) a script asserts that every "catalog check" sentence contains "after the cutoff" when the raw offset is below 0; (2) the telemetry-only preamble
contains no "absent" for action lists; (3) rerun method (e) with zero hits; (4) after the DG9 re-parse, DG9 D4.1 for L01, L02 and L10 does not report
`sensitive_read: true`; (5) record the new hashes and a commit in the README.
