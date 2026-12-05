# Critique: final coding rule v2 and the 35-cell recode list (2026-11-14)

_Independent critic. Checked before the implementer applies the recode. Contains **no model output**: card text and
input codes only. No participant is named. Nothing in the repository was edited except this file, the critic line in
`STATE.md`, `OPEN_QUESTIONS.md` (new questions) and a handoff note._

## Glossary
- Codes (SPEC_v3 section 4): S supported value, S0 supported zero, A assumed normal (0/0), M missing (0/100),
  R partial range [lo, 100], NA not applicable. Evidenced cell = S or S0.
- Tests T1-T8, T1a (owner), T1b (inventory remark), T1c ("no evidence of"), T2 (what X is), T3 (signal mapping),
  T4 (other facts fix the value), T5 (floor): `docs/research/arm-coding-rule-v2.md` section 1.2.
- **Gap card**: at least one M or R cell in the arm. **Complete card**: none. **R11 precondition**: D4.1 and D4.2
  both A or NA.
- Card fields: AG access granted, AN access needed, BC business consequence, EL evidence limits, CL credentials and
  lifecycle, ET exposure and trust, OB observed behaviour.
- Signals used here: D1.1 credential mechanism, D1.2 validity and renewal, D2.2 ownership, D2.3 dormancy, D4.1
  permission depth, D4.2 boundary crossing, D4.3 least-privilege gap, D5.1 network exposure, D5.2 credential leakage,
  D6.1 target criticality, D6.2 asset consequence.

## Method (reproducible)
- Inputs: `docs/nhi-v3-reference/data/scenarios_v3_signals.json` (SHA-256
  `9bba3e7e4c154cac08d60979b78841ab2bbd824c7fb6be0d1ee0c5328a5632fd`) and
  `docs/nhi-v3-reference/data/review_cards.json` (SHA-256
  `5cc75a81b023eea152a0bbca3cf98981209b01dc6db0d905412459815e1943aa`). Both files are untracked in git (HEAD `229883b`), so the hashes are the only provenance.
- I read all 30 cards in full and coded every one of the 510 cells per arm against the written rule and tests,
  without the modeler's scripts. As a completeness check, a `python3 -I` regex scan (scratch directory outside the
  repository) pulled every sentence with an explicit-unknown or observation form, "no evidence", "if any",
  "inventor" or "owner": **109 sentences**. I classified each one by hand. None was missed in the modeler's
  section 2.4.
- A second `python3 -I` script encoded the 35-cell list (34 rows of section 2.2 plus S16 D6.2 S:25 to A from the
  Q108 ruling). It asserted every old code in both arms, applied the list, and recomputed provenance totals,
  evidenced cells, complete cards and the R11 precondition. It also checked that the arms differ only in D4.3.

## Verdict
**Needs fixes before applying.** The 35 listed cells are right: every one reproduces from the written tests and the
rulings, and every old code matches in both arms. The problems are elsewhere:
- **The document text is stale or wrong in several places.** These are the counts, the "two value changes" claim,
  and parts of the disclosure and the reconciliation paragraph.
- **Three cells not on the list disagree with written test T3** (S02, S08, S15 D6.2).
- **Two ruled "no change" calls have no written test** behind them (S28 D6.2, S26 network route).
- **The S01/S29 line cannot be drawn by a meaning-based test.** Another coder in this project read the S29 sentence
  the opposite way.

## Summary (ranked by impact on the paper's conclusions)

| # | Finding | Tag | Impact |
|---|---|---|---|
| 1 | **S01 and S29 are the same kind of sentence, coded opposite ways.** Both sentences are in Evidence limits. In both, AG states a value and the remark is about privileges beyond that value. The only thing that separates them is the word "inventory". The AI evidence-label coder read S29 as an observation (label FULL, "I chose FULL") and S01 as a gap (PARTIAL): the opposite of the coding rule. | evidence-backed (quotes, labels); reproducibility verdict opinion | High: decides S01's complete status (Arm 1 complete cards 6 vs 5) and S29's D4.1 |
| 2 | **Section 3, section 6 step 5 and the disclosure still give the 34-cell counts.** With S16 D6.2 the counts are **Arm 1 A/S/S0/M/R/NA = 345/97/12/46/7/3; Arm 2 328/97/12/63/7/3; evidenced 109 (not 110)**. The implementer's check in step 5 would fail. | evidence-backed (script) | High for the implementer step; none on the cells |
| 3 | **Written test T3 sends S02, S08 and S15 D6.2 (now M) to A.** T3 maps "resources reachable / covered" and "criticality" to D6.1 only. No other sentence on these cards marks asset or data content unknown. The researcher already used this logic for S19 D6.1 (M to A), S20 D6.2 (M to A) and S16 D6.2 (S to A). | evidence-backed (quotes, T3 text); which reading is right is opinion | Medium: no gap-status change; v3 impact is MAX(D6.1, D6.2) with D6.1 M, so the v3 high vector does not move; models that read D6.2 separately may change |
| 4 | **Two "no change" rulings have no written test** (question 11 block). (a) S28: "No evidence of ... exact volume of accessible PAN records is supplied". Under T1c the volume is a condition, so it is an explicit unknown; with the stated PCI floor, T5 gives R [75, 100], the same form as S09 D1.2 and S13 D4.1. (b) S26: "network route ... is not fully described" and "Network reachability ... remain to be verified" are T1 forms about an exposure path (a T2 condition), but T3 maps them to no signal. | evidence-backed (quotes); outcome opinion | Medium: a blind second coder would likely differ; no gap-status change (S26 and S28 already gap cards) |
| 5 | **Section 0.4 is wrong.** It says only two cells change a value the models use. In fact **30 of 35** cells change the low or high bound; only the 5 A/S0 swaps leave both bounds alone. S16 D6.2 (25 to 0), S19 D6.1 (high 100 to 0) and S21 D6.1 (high 100 to 25) lower values. | evidence-backed (script) | Medium: disclosure accuracy |
| 6 | **The disclosure paragraph has four errors.** (i) It says 34 cells and leaves out S16 S:25 to A, the one supported value removed. (ii) "missing only for capability and consequence signals ... credential, lifecycle and exposure ... (19 cells)" is wrong: 2 of the 19 A-to-M cells are D4.1 (S21, S22), a capability signal. (iii) "Two supported cells sat next to wording that left their value open": the final list moves **five** supported cells to R or M (S09 D1.2, S13 D4.1, S13 D4.3, S29 D4.1, S22 D1.1). (iv) "independent audit" should be "an audit by the project's critic agent". | evidence-backed (iii-ii); (iv) opinion | Medium |
| 7 | **The reconciliation with the evidence labels (section 1.3) lists three departures; there are at least seven.** It omits S29, where the labels read the sentence as FULL and the coding reads it as open. It also omits S28 (volume), S10 (workload assignment), S30 (safeguards, approvals) and S17 (usage): the labels count these as unsupplied, the coding scores no cell. Its sentence "cite clarifications 2 and 3 for S16 and S20" is exact for S20 only. | evidence-backed (label file quotes) | Medium: the label vs gap-status comparison is reported in the paper |
| 8 | **T1b's scope test ("a list, not the condition") also fits S08 "not itemized", S11 and S15 "not enumerated".** These stay M only because of the clause "coded from the field that states the fact". That clause is not stated as a condition of the test. Read as an inventory remark, S08 would become **complete in both arms**. | evidence-backed (counts); likely coder behaviour opinion | Medium-Low |
| 9 | **The Q108 test ("S needs wording stating asset or data content") also catches S18 D6.2 S:25, and possibly S17 D6.2 S:50.** In S18, BC states only the role as control plane, which is scored as criticality 100. Neither cell was re-checked after the ruling. | evidence-backed (quotes); verdict opinion | Low: no gap-status change; evidenced count would fall to 108 |
| 10 | Smaller second-coder risks: "mechanism not described" opens D1.1 only (8 cards) but S17 "configuration" opens both; S08 "access log" vs D2.3 dormancy; S17 "usage"; S19 D4.3 coded S with value 0, not S0. | opinion; S19 code evidence-backed | Low |

## 1. Cell-by-cell comparison (task item 1)

### 1.1 The 35 listed cells [evidence-backed, script]
- All 35 old codes match the data file in **both** arms.
- Applying the written tests to the card text gives the listed new code for every one of the 35 cells, given the
  researcher's rulings (Q95 to Q108). I found no listed cell where the tests give a different code.
- Transitions: 19 A to M, 4 S to R, 3 S0 to A, 2 M to A, 2 A to S0, 1 A to R, 1 S0 to M, 1 A to S, 1 R to S,
  **1 S to A** (S16 D6.2, new). Total 35.

### 1.2 Disagreements: cells not on the list where the written tests give another code

| Card | Cell | Data (unchanged by list) | Written tests give | Quote (field) | Deciding test |
|---|---|---|---|---|---|
| S02 | D6.2 | M | A | "The resources reachable with this identity are not specified." (BC). The only other unknown, "Log-content verification and effective reader authorization for the secret value remain unavailable" (EL), is D5.2 | T3: "resources reachable" goes to D6.1 only; rule (3). Same logic as the S19 D6.1 ruling |
| S08 | D6.2 | M | A | "The cloud resources covered by Contributor permissions are not itemized." (BC) | T3: "resources covered" goes to D6.1 only; rule (3) |
| S15 | D6.2 | M | A | "The token is associated with internal infrastructure, with no asset-criticality details provided." (BC) | T3: "criticality" goes to D6.1; nothing on the card concerns content or recovery |
| S28 | D6.2 | S:75 | R [75, 100] | "No evidence of completed misuse or exact volume of accessible PAN records is supplied." (EL); floor "payment-card information subject to PCI-related obligations" (BC) | T1c (condition, not event), T3 ("contents"), T5 (floor 75, the SPEC_v3 D6.2 anchor). Ruled "no change" (question 11) without a written test |
| S26 | D5.1 or D4.2 | A / S:50 | M (D5.1) or R [50, 100] (D4.2), not decidable | "the effective network route between the workload and production database is not fully described" (ET); "Network reachability ... remain to be verified" (EL) | T1 form; T2 lists "exposure path" as a scored condition; T3 has no mapping. Ruled "no change" without a written test |

Evidence for M on S02, S08 and S15 D6.2 [opinion]: if the reachable resources are unknown, their content is unknown
too. T3 already sends "downstream impact" to both D6.1 and D6.2 for this reason (S05). Evidence against
[evidence-backed]: T3 as written does not do the same for "resources reachable / covered". The S19 ruling, and the
reason given for it ("no card wording marks criticality unknown"), is the same argument in the other direction. The
rule needs one of two fixes: extend T3 ("resources reachable / covered / not itemized" to D6.1 and D6.2) and keep
the cells M, or apply T3 as written and add the three cells to the list.

Effect if they become A [evidence-backed, script; v3 formula SPEC_v3 section 3]:
- Arm 1 M falls from 46 to 43 and A rises to 348; Arm 2 M falls from 63 to 60.
- No card changes gap status.
- v3 impact = MAX(D6.1, D6.2), and D6.1 is M on all three cards, so v3's high vector is unchanged.

Effect of S28 D6.2 R [75, 100]: R rises to 8, S falls to 96, evidenced cells fall to 108. No gap-status change
(S28 is a gap card through D1.1).

### 1.3 Classified the same as the modeler (selected, to show coverage)
- S10 "No ... additional activity is specified": T1 form, but T4 decides it. OB fixes activity ("zero sign-in
  attempts for fourteen consecutive months"). The modeler calls it an event; same result.
- S26 "No observed cross-environment query is specified": T1 form; X is an event (T2). No cell.
- S25 "No ... management-group-level authority is established": observation form ("established"). No cell.
- S12, S23, S24 "does not establish ...": events. No cell. S14 "has not been verified": event. No cell.

## 2. Specific checks (task item 2)

### 2.1 (a) T1b: S01 against S29
- S01 (EL): "The application description supplies no independent penetration-test result or broader inventory of
  identity permissions." AG states "Key Vault Secrets User access to one non-production Key Vault"; D4.1 S:25.
- S29 (EL): "No evidence of uncontrolled key export or broader privileges is supplied." AG states "can inspect
  assigned key metadata and invoke specified resource-scoped cryptographic operations"; D4.1 S:25 before the list.

The two sentences are alike in four ways [evidence-backed]:
- both are in Evidence limits;
- both use a T1 form ("supplies no X"; "No evidence of X is supplied");
- on both cards the carrying field (AG) states a value;
- both remarks concern permissions beyond that value ("broader").

The only differences are the head noun ("inventory of identity permissions" against "privileges") and the
grammatical form (T1 list against T1c).

**Is it applied consistently?** Yes, lexically [evidence-backed]. "inventor" occurs on exactly three cards (S01,
S16, S20), and all three are treated under T1b. No other card is.

**Can a second coder reproduce it?** [opinion, with one fact] Only if T1b is read as a word test. A meaning-based
version of T1b would catch S29 too: "the remark is in EL, another field states the value, and the remark is about
items beyond it". The fact: the project's AI evidence-label coder read the same two sentences the other way round
(`docs/research/evidence-labels-ai.md`):
- S01 is PARTIAL.
- S29 is FULL, with the note: "'No evidence of broader privileges' could mean the full permission set was not
  supplied ... or that no broader privileges were found ... I chose FULL".

The label rule counts any unsupplied item, so S01 PARTIAL is expected under it. S29 FULL is not explained by that
difference. It is a different reading of the sentence itself. So one other coder has already drawn the line
differently.

Test that would settle it: in the blind second coding (P-066), include S01 and S29 and report agreement on these two
cells separately. Before that, the researcher should choose one of three options:
- (i) keep the word test and say in the paper that T1b is lexical;
- (ii) code both as R [25, 100]. S01 becomes a gap card, so the Arm 1 complete cards are 5: S03 S06 S10 S18 S24;
- (iii) code both as S:25. Then S29 D4.3 R loses its written basis again (my 2026-11-14 item 5). With D4.3 also S,
  S29 becomes complete: Arm 1 has 7 complete cards and Arm 2 has 3.

All three counts are from the script [evidence-backed].

### 2.2 (b) T1a owner wording
- "owner" appears on S06 (EL), S08 (EL, plus ET "ownership tag was absent"), S16 ("Owner role") and S25 ("grant
  Owner rights"). Only S06 and S08 are about an owner as a person or team [evidence-backed, scan].
- S06 D2.2 A to S:50 (listed); S08 stays S:50. Other items in the same sentences: "replacement workload" is fixed by
  AN under T4; "observed misuse" is an event; "access log" falls under T2; "authorized exception" sits on an NA
  D4.3. These are as listed.
- **Consistent.** Note [opinion]: T1a reads a "not specified" form as a stated fact. That is a narrowing of rule (2),
  limited by name to the owner (section 5).

### 2.3 (c) T1c "no evidence of" wording
Five cards use it [evidence-backed, scan]:

| Card | Items | Classification | Result |
|---|---|---|---|
| S03 | publication, incident | events | no cell |
| S03 | key access history | event record (T2) | no cell |
| S07 | misuse | event | no cell |
| S07 | database contents | condition | already M (D6.2) |
| S18 | execution, credential theft | events | no cell |
| S28 | misuse | event | no cell |
| S28 | exact volume of PAN records | condition | **disagreement, section 1.2** |
| S29 | key export | event | no cell |
| S29 | broader privileges | condition | R (listed) |

S28 is the one inconsistency. T1c says a condition becomes an explicit unknown, and the volume of accessible
regulated records is a condition. The ruling keeps it as S:75 without a written reason.

### 2.4 (d) T2 activity records
- Records named "not supplied / specified / identified": S03 key access history, S08 access log, S19 observed
  assumption events, S21 access logs, S30 transaction logs. These are exactly the five the rule lists
  [evidence-backed, scan].
- No cell is coded from any of them, consistent with the Q100 ruling.
- Second-coder risk [opinion]: S08's access log is also the evidence for dormancy (D2.3) after the contract ended.
  T2 lists dormancy as a scored condition, so a coder could open S08 D2.3. The rule's reason ("the record's role is
  to show misuse") needs a sentence on why it does not also serve dormancy.

### 2.5 (e) D4.3 "Access needed: Not stated" exception
- AN begins "Not stated" on 17 cards [evidence-backed, script]: S01, S02, S03, S04, S05, S07, S09, S11, S15, S18,
  S21, S22, S23, S24, S25, S26, S27.
- D4.3 is A in Arm 1 and M in Arm 2 on all 17.
- No listed cell touches them.
- These 17 cells are the **only** differences between the arms, before and after the list.
- S26 ("Not stated. No authorized-use exception is identified"; EL "authorized use exceptions ... remain to be
  verified") stays under T8.
- **Untouched, as required.**

### 2.6 (f) S16 and S20 D6.2
- Both become A in both arms [evidence-backed].
- S16: BC "The permission applies across the root subscription, which hosts Tier-1 shared services" is criticality
  (D6.1 S:75). No sentence states content or recovery.
- S20: BC "The permissions apply cluster-wide; the cluster business tier is not specified". No content stated.
- Consistent with S25 D6.2 A, whose BC is of the same kind.
- The same test should be run on S18 D6.2 S:25 (BC: "The forest-root directory is the production enterprise
  authentication control plane") and S17 D6.2 S:50 (BC: "The permissions affect the authoritative corporate
  production directory used by downstream authentication services"). In both, the only consequence wording is
  criticality or dependency. Under the Q108 reason, S18 at least would be A [opinion on the verdict; the quotes are
  evidence-backed].

## 3. Recomputed counts (task item 3) [evidence-backed, script]

| Arm | State | A | S | S0 | M | R | NA | Evidenced (S+S0) |
|---|---|---|---|---|---|---|---|---|
| 1 | now | 362 | 100 | 14 | 28 | 3 | 3 | 114 |
| 1 | 34-cell list (document) | 344 | 98 | 12 | 46 | 7 | 3 | 110 |
| 1 | **35-cell list (final)** | **345** | **97** | **12** | **46** | **7** | **3** | **109** |
| 2 | now | 345 | 100 | 14 | 45 | 3 | 3 | 114 |
| 2 | 34-cell list (document) | 327 | 98 | 12 | 63 | 7 | 3 | 110 |
| 2 | **35-cell list (final)** | **328** | **97** | **12** | **63** | **7** | **3** | **109** |

- The 34-cell figures in the document reproduce exactly. The S16 change moves 1 cell from S to A in each arm.
- **Complete cards**: Arm 1 is **S01 S03 S06 S10 S18 S24** (6). Arm 2 is **S06 S10** (2). **The S16 change alters
  neither list**: S16 is already a gap card through D1.1 and D1.2, and A is not a gap code.
- Gap cards: 24 in Arm 1 and 28 in Arm 2. No gap card becomes complete.
- **R11 precondition**: now S04, S21, S22, S23; final **S04 only**. This matches the document.
- R cells (7): S05 D6.1, S09 D1.2, S13 D4.1, S13 D4.3, S23 D4.1, S29 D4.1, S29 D4.3.
- **Bound changes**: 30 of 35 cells change the low or high value; only the 5 A/S0 swaps change neither.
  - Raised: S06 D2.2 (0 to 50, both bounds); S23 D4.1 (low 0 to 50); 20 cells high 0 to 100; 4 S-to-R cells high to
    100.
  - Lowered: S16 D6.2 (25 to 0); S19 D6.1 and S20 D6.2 (high 100 to 0); S21 D6.1 (high 100 to 25).

## 4. Disclosure paragraph and reconciliation text (task item 4)

### 4.1 Disclosure (section 5) [evidence-backed unless tagged]
- "changed 34 of 510 cells": now **35**. Add "removed one supported value (S16 asset consequence, 25 to 0)".
- "created 20 missing and 5 partial-range cells, removed two missing and one partial-range cell (net +18 missing, +4
  partial ranges)": **correct**. A/S0 swaps (5) and the owner (1) are correct.
- "coded ... as missing only for capability and consequence signals. For credential, lifecycle and exposure signals
  ... (19 cells)": **inaccurate**. Of the 19 A-to-M cells, 17 are D1.1, D1.2 or D5.2, and 2 are **D4.1** (S21,
  S22). The old data also left capability unknowns as A, and covered them with R11.
- "Two supported cells sat next to wording that left their value open": **five** supported cells change on such
  wording (four S to R, one S0 to M).
- "Three missing or partial-range cells had no card wording marking anything unknown": in the final list, two such
  cells change (S19 D6.1, S21 D6.1). S20 D6.2 had wording and changes under the inventory test. S29 D4.3 is kept.
  The sentence describes the audit, not the recode, and should say so or be replaced by the final transitions.
- "independent audit" [opinion]: say "an audit by the project's critic agent (an AI agent in the same cohort)". The
  critic is separate from the coder, but it is not external.
- "Complete-evidence cards fell from 14 to 6 in Arm 1 and from 9 to 2 in Arm 2": correct.
- Add [opinion]: that S01's complete status depends on the inventory ruling (item 1), and that the rulings were made
  by the model's designer, who has been unblinded since 2026-11-13.

### 4.2 Reconciliation with the label clarifications (section 1.3)
- The quote of clarification 2 is accurate. `DECISIONS.md`, Q33 clarification 2: "'not specified / not identified /
  not provided' (about an identity fact such as owner or access log) = not supplied = gap".
- "the AI evidence-label notes cite clarifications 2 and 3 for S16 and S20": exact for S20 ("Clarification 2, and the
  resource inventory also falls under clarification 3"). The S16 note says only "The affected asset inventory is
  also a consequence gap", which names no clarification.
- **Departures missing from the list** [evidence-backed, label file]:
  - S29: labels FULL, coding open. This is the opposite direction and the more important omission.
  - S28: label gap "volume of accessible target data was not supplied", coding S:75.
  - S10: "No new workload assignment ... is specified" is a label gap; the coding fixes it under T4.
  - S30: "safeguards, change approvals" is a label gap; the coding treats them as unscored facts.
  - S17: "usage" is a label gap; the coding calls it an event.
- The paragraph should cover these, or say it lists only the classes of departure. The S29 case should be named
  because it is not explained by the two instruments asking different questions.

## 5. Stated rule against written rule (task item 5)
The researcher's stated rule (Q85 answer) has three parts:
- an explicit unknown is missing, or a partial range where a stated floor exists;
- an unmentioned fact is assumed normal;
- the D4.3 "Not stated" need follows the arm.

The written text matches it in clauses (1) to (4) [evidence-backed]. The rulings **narrow** clause (2) in these
places. Each one turns explicit-unknown wording into "no unknown":

| # | Narrowing | Where it applies | Written as a test? |
|---|---|---|---|
| 1 | Owner (T1a): "No current owner is specified / identified" read as the orphaned fact, S:50 | S06, S08 | yes |
| 2 | Inventory remarks (T1b) | S01 D4.1, S16 D6.2, S20 D6.2 | yes, but lexical (item 1) |
| 3 | "No evidence of [event]" (T1c) | S03, S07, S18, S28, S29 event items | yes. This follows the scope ruling of 2026-11-11, so it narrows the literal text, not the researcher's intent |
| 4 | Activity records (T2) | S03, S08, S19, S21, S30 | yes. Contradicts label clarification 2 |
| 5 | Unscored facts (T2) | penetration tests, controls, safeguards, approvals, recovery plans | yes. Not really a narrowing, since no signal exists to code |
| 6 | "Fixed by other facts" (T4) | S06 and S10 workload, S16 duration, S10 activity | yes |
| 7 | One-signal mappings (T3) | "mechanism" opens D1.1 but not D1.2 (S12, S14, S15, S19, S22, S25, S28, S30); S22 keeps D1.2 S0 | yes, but a second coder may open D1.2 [opinion] |
| 8 | **S28 "exact volume"** | S28 D6.2 | **no** |
| 9 | **S26 "network route" / "reachability"** | S26 | **no** |

The rulings **widen** or add in five places:
- T6: A is not allowed against a stated fact (S23 D4.1 A to R);
- T7: the S0 tests;
- T1a raises a value;
- the Q108 "S needs wording" test removes a supported value (S16);
- T5 floors (S09, S13, S29).

These follow from clause (1) and are consistent with it [opinion].

Clauses a blind second coder would likely apply differently [opinion], ranked:
1. T1b against T1c on S01 and S29 (item 1).
2. T3 for unknown "resources" sentences: one D6 signal or both (S02, S08, S15).
3. S28 volume and S26 route (no written test).
4. T1b reach ("not itemized", "not enumerated").
5. Mechanism-only sentences and D1.2.
6. S08 access log and dormancy.
7. Normal-operation cells coded A rather than S0 (section 2.5 of the rule file; disclosed).

## 6. Items needing a researcher ruling (priority order)
1. **S01 against S29** (item 1): keep the word test and disclose it; or code both cells the same way, either both
   R [25, 100] or both S:25. The latter also decides S29 D4.3.
2. **S02, S08, S15 D6.2** (item 3): extend T3 so that "resources reachable / covered" goes to D6.1 and D6.2, keeping
   M; or apply T3 as written and add 3 cells (M to A) to the list.
3. **S28 D6.2 and S26 route** (item 4): write the test that gives "no change" (for example, T4: the 75 anchor is met
   whatever the volume, and no 100 anchor depends on volume), or recode S28 D6.2 to R [75, 100]. For S26, name the
   signal or state that no signal scores an internal route.
4. **S18 (and S17) D6.2 under the Q108 test** (item 9).
5. Not a ruling, but needed before applying: the modeler updates sections 0.4, 2.2a, 3 and 5, and section 6 step 5,
   to the 35-cell list and the figures in section 3 of this critique. The modeler also widens the reconciliation
   paragraph (items 2, 5, 6, 7).

## 7. Earlier critique items (2026-11-14, Arm 1 coding)
- Item 1 (rule differs from the data): **resolved in substance by the list once applied**. Open on the five cells
  in section 1.2.
- Item 2 (complete cards): **resolved as a count**. Under the final rulings, 8 of the 14 complete cards become gap
  cards, not the 9 I estimated. S06 stays complete because of the owner ruling.
- Item 3 (D4.3 exception): **resolved**. Rule (4) and T8; all 17 cells untouched.
- Items 4 and 5 (S19 D6.1, S21 D6.1, S29 D4.3): S19 and S21 **resolved** (Q98). S29 D4.3 is **partly resolved**: it
  now has a written basis (T3, grant open), but that basis is the S29 D4.1 ruling, made after results existed, and
  depends on item 1.
- Item 6 (S13 D4.1, S16 D6.2): **resolved** (R; A).
- Item 7 (S23 D4.1): **resolved** (R [50, 100]).
- Item 8 (inconsistent pairs): S06/S08, S16/S20 and S21-S22 against S02/S05/S07 are **resolved**. A new pair is
  open: S01 against S29.
- Item 9 (borderline cells): all four **ruled**.
- P-066 (blind second coder): **open**. C5 (share of assumed-normal cells): **open**. Arm 1 is still 68% A
  (345/510).
- **Self-correction** [evidence-backed]: in my earlier table I marked S02, S08 and S15 D6.2 "consistent" because of
  "the same sentence". That used a broader mapping than T3 now states. Under the written T3 the verdict does not
  hold (item 3). My earlier census also did not flag S17 D1.2; it was added by the T3 "configuration" mapping
  (question 11).

## 8. Independence check
No employer, customer or internal content was used or found in the files read. The card texts name public products
only. No participant is named here. No new source was used, so `SOURCES.md` is unchanged.
