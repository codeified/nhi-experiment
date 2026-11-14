# Critique: does the Arm 1 coding follow the stated rule? (2026-11-14)

_Independent critic. Reviewed before the Report 5 protocol runs on all 30 cards. Contains **no model
output**: only card text and input codes. No participant is named. Nothing in the repository was edited
except critique, context and handoff files._

## Glossary
- **Rule under test** (researcher, 2026-11-14, end of `DECISIONS.md`): a fact the card does not mention is
  coded A (assumed normal); a fact the card explicitly marks as unknown or not stated is coded M (missing),
  or R (partial range) where a stated fact sets a floor.
- **Gap card**: a card with at least one M or R cell in Arm 1 (16 cards today). **Complete card**: none (14).
- Codes: S supported value, S0 supported zero, A assumed normal, M missing, R partial range, NA not applicable.
- Signals: D1.1 credential mechanism strength, D1.2 credential validity and renewal, D2.2 ownership,
  D4.1 permission depth, D4.2 boundary crossing, D4.3 least-privilege gap, D5.1 network exposure,
  D5.2 credential leakage, D6.1 target criticality, D6.2 asset consequence.

## Method (reproducible)
- Inputs: `docs/nhi-v3-reference/data/scenarios_v3_signals.json` (Arm 1) and
  `docs/nhi-v3-reference/data/review_cards.json` (the card texts shown to experts). Python run with `-I`
  from a scratch directory outside the repository.
- Counts recomputed: Arm 1 has 362 A, 100 S, 14 S0, 28 M, 3 R, 3 NA cells (510); 16 cards have an M or R
  cell. The 31 M/R cells match the list in the task, with one correction: S05 D6.1 and S21 D6.1 are **R**
  [25, 100], not M (S29 D4.3 is the third R).
- Every one of the 30 cards was read in full and each of the 17 Arm 1 codes compared with the card text
  (a census of all 510 cells, more than the 60-cell sample the task asked for). A keyword scan for
  "not stated / specified / described / supplied / detailed / enumerated / itemized / provided / further /
  fully / established / verified", "unknown", "no stated", "if any" and "no ... details / inventory" was used
  as a check on the reading; sentences of the form "No X is specified / identified" were also checked by hand.
- A seeded random sample of 60 A cells (seed 20261114; 26 cards, all 14 signals that have A cells) is
  listed in section 4 as an audit trail. Every A cell for D4.1 (S04, S21, S22, S23), D6.1 (none) and D6.2
  (S25) was checked.
- Scope ruling applied (SPEC_v3, "Scope", 2026-11-11): wording about whether misuse happened ("not
  established whether ... accessed by an unauthorized reader") is not coded as unknown. Statements of that
  kind are treated as consistent with A.

## Summary (ranked by impact on the paper's conclusions)

| # | Finding | Tag | Impact |
|---|---|---|---|
| 1 | The rule as stated is **not the rule the data were coded with**. All 31 M/R cells are in D4.1, D5.2, D6.1, D6.2 or D4.3. The card says a fact is not specified in **19 A cells** in other signals, or in D4.1 cells coded A (D1.1 x11, D1.2 x4, D4.1 x2, D2.2 x1, a D5 cell x1). Under the stated rule these would be M. | evidence-backed | High |
| 2 | If the stated rule were applied literally, **9 of the 14 complete cards would become gap cards** (S06, S12, S13, S14, S16, S17, S25, S28, S30). Only 5 complete cards would remain (S01, S03, S10, S18, S24). The "16 gap cards reported separately" split would be roughly 24 gap and 6 complete. | evidence-backed (counts from codes and quotes); the recode itself is a proposal | High |
| 3 | **D4.3 "Access needed: Not stated."** is coded A on 17 cards. The literal rule says M, but the spec defines Arm 1 this way (SPEC_v3 section 8: "D4.3 assumed 0 where need is unstated"). The rule as the researcher stated it leaves this exception out. Written literally, the rule produces Arm 2 for D4.3. | evidence-backed | High (wording); none on data if the exception is stated |
| 4 | **28 of 31 M/R cells are consistent**: each rests on an explicit card sentence. 3 are unclear: S19 D6.1, S21 D6.1, S29 D4.3. None is clearly "should be A". | evidence-backed (quotes); verdicts on the 3 are opinion | Medium |
| 5 | S29 D4.3 R is the one M/R cell with **no card sentence marking anything unknown**. It is a coder's judgement about class mapping, recoded after the S29 label was known (README changelog 2026-11-11). Under the stated rule it would be S. That is the only one of the 16 gap cards whose status could change. | evidence-backed (no wording); verdict opinion | Medium |
| 6 | Cells coded S where the card marks the fact unknown: **S13 D4.1** S:25 ("its maximum allowed secret scope is not specified") and **S16 D6.2** S:25 ("affected subscription asset inventory is not stated"). The second contradicts S20 D6.2 = M for "No ... cluster resource inventory is provided". | evidence-backed | Medium |
| 7 | **S23 D4.1 = A (assumed normal, 0)** although the card states "access to high-privilege deployment secrets". An A code contradicts a stated fact. A stated floor (R, or S) fits the rule. | evidence-backed (quote); level is opinion | Medium (S23 is a gap card already; R11 acts on it) |
| 8 | **The same wording is coded differently on different cards.** "Permissions ... not specified / detailed / stated" is M on S02, S05, S07, S09, S11, S15 and A on S21 and S22. "No current owner ... specified / identified" is A on S06 and S:50 on S08. | evidence-backed | Medium (coder reliability; no second coder exists) |
| 9 | Four further cells are borderline (S01 D4.1, S09 D1.2, S22 D1.1 S0, S29 D4.1). Each card has "no broader inventory / not specified" wording that might set an open ceiling. | opinion | Low |

## 1. Every M/R cell

| Card | Cell | Code | Verdict | Card text (field: quote) |
|---|---|---|---|---|
| S02 | D4.1 | M | consistent | Access granted: "The permissions associated with the service principal are not specified." |
| S02 | D5.2 | M | consistent | Observed behavior: "The available record does not establish whether the actual secret value appeared in logs". The spec names this cell as an exposure fact, not misuse. |
| S02 | D6.1 | M | consistent | Business consequence: "The resources reachable with this identity are not specified." |
| S02 | D6.2 | M | consistent | same sentence; Evidence limits: "Log-content verification ... remain unavailable" (supports D5.2) |
| S04 | D6.2 | M | consistent | Evidence limits: "Warehouse contents, credential rotation history, and external exposure are not specified." |
| S05 | D4.1 | M | consistent | Access granted: "its API permissions are not detailed." |
| S05 | D6.1 | R [25,100] | consistent | Floor: "The key belongs to a production API gateway." Open: "API-specific downstream impact are not specified." |
| S05 | D6.2 | M | consistent | "API-specific downstream impact are not specified." |
| S07 | D4.1 | M | consistent | Access granted: "its data and permission scope are not described." |
| S07 | D6.1 | M | consistent | Business consequence: "a database, with no stated business-criticality classification." |
| S07 | D6.2 | M | consistent | "its data ... scope are not described"; Evidence limits: "No evidence of ... database contents is provided." |
| S08 | D6.1 | M | consistent | Business consequence: "The cloud resources covered by Contributor permissions are not itemized." |
| S08 | D6.2 | M | consistent | same sentence |
| S09 | D4.1 | M | consistent | Access granted: "The API account permissions are not supplied."; Evidence limits: "access scope ... not specified." |
| S11 | D4.1 | M | consistent | Access granted: "Downstream API permissions are not enumerated." |
| S15 | D4.1 | M | consistent | Access granted: "the token permissions are not enumerated." |
| S15 | D6.1 | M | consistent | Business consequence: "with no asset-criticality details provided." |
| S15 | D6.2 | M | consistent | same sentence |
| S19 | D6.1 | M | **unclear (leans A)** | Only "The bucket data classification ... [is] not supplied." That is data sensitivity (D6.2). The card says nothing on the bucket's criticality: "The stated authorization target is a single bucket." |
| S19 | D6.2 | M | consistent | Evidence limits: "The bucket data classification and observed assumption events are not supplied." |
| S20 | D6.1 | M | consistent | Business consequence: "the cluster business tier is not specified." |
| S20 | D6.2 | M | consistent | Evidence limits: "No additional controls or cluster resource inventory is provided." |
| S21 | D6.1 | R [25,100] | **unclear** | Floor: "The target is a production database." No sentence marks criticality unknown. By the rule's first clause it would be A, but A (0) contradicts the stated production floor. The rule does not cover this case. |
| S21 | D6.2 | M | consistent | Evidence limits: "Access logs, database contents, and downstream permissions are not supplied." |
| S22 | D6.1 | M | consistent | Evidence limits: "Token permissions, the importance of the downstream API, ... are unknown." |
| S22 | D6.2 | M | consistent | Business consequence: "What the downstream API holds or controls is not stated." |
| S23 | D6.1 | M | consistent | Business consequence: "the target environment and data classes are not further detailed." |
| S23 | D6.2 | M | consistent | same sentence |
| S26 | D4.1 | M | consistent (R arguably closer) | Evidence limits: "detailed database permissions remain to be verified". Floor stated: "authorization allows access to a production database containing customer records." |
| S27 | D6.2 | M | consistent | Evidence limits: "Other independent copies, if any, are not described." |
| S29 | D4.3 | R [25,100] | **unclear (rule says S)** | No unknown wording on the card. Need: "Reading configuration strings stored in the shared key vault"; grant: "inspect assigned key metadata and invoke specified resource-scoped cryptographic operations". The R comes from the coder being unsure which class the grant falls in (README 2026-11-11), not from the card. |

Totals: 28 consistent, 3 unclear, 0 clearly "should be A" [evidence-backed for the quotes; the three
verdicts are opinion].

**Gap-card status from this side.** S19 and S21 stay gap cards through D6.2 whatever D6.1 becomes. Only
**S29** would change (gap to complete) if its D4.3 were coded as a point value. **15 of the 16 gap cards
keep their status** under any reading [evidence-backed].

## 2. A cells (and S cells) the card marks as unknown

### 2.1 A cells that should be M under the rule as stated [evidence-backed: quote and code]

| Card | Cell | Card text | Gap card already? |
|---|---|---|---|
| S11 | D1.1 | "its credential mechanism and rotation are not described." | yes |
| S11 | D1.2 | same sentence | yes |
| S12 | D1.1 | "The service identity authentication mechanism is not described." | **no** |
| S14 | D1.1 | "its credential mechanism is not specified." | **no** |
| S15 | D1.1 | "The exact authentication mechanism of the microservice is not specified." | yes |
| S16 | D1.1 | "Credential and rotation details are not specified." | **no** |
| S16 | D1.2 | same sentence | **no** |
| S17 | D1.1 | "Application credential configuration is not specified." | **no** |
| S19 | D1.1 | "The role-assumption credential mechanism is not further specified." | yes |
| S25 | D1.1 | "The credential mechanism is not supplied." | **no** |
| S27 | D1.1 | "Authentication and rotation specifics are not provided." | yes |
| S27 | D1.2 | same sentence | yes |
| S28 | D1.1 | "The identity authentication method is not supplied." | **no** |
| S30 | D1.1 | "Its credential mechanism is not specified." | **no** |
| S04 | D1.2 | "Warehouse contents, credential rotation history, and external exposure are not specified." | yes |
| S04 | D5.1 or D5.2 | same sentence ("external exposure"); which signal is unclear | yes |
| S21 | D4.1 | "specific database permissions are not detailed"; "downstream permissions are not supplied" (R with floor "grants database access" also fits) | yes |
| S22 | D4.1 | "The API permissions the tokens carry are not stated."; "Token permissions ... are unknown." | yes |
| S06 | D2.2 | "No current owner, replacement workload, or observed misuse is specified." The researcher's own evidence-label clarification 2 says "No X is specified / identified / provided (e.g. owner ...) = not supplied = gap". S08 codes the same wording as S:50. | **no** |

Nineteen cells. Against the finding [evidence-backed]: the cells D1.1/D1.2 = A, D4.1 = A with D4.2 = A,
and D2.2 = A all follow a consistent unwritten practice. In that practice, M is used only for
capability and consequence facts (D4.1, D5.2, D6), and the capability rule (R11: D4.1 and D4.2 both
A/NA and likelihood material, so high D4.1 = 100) handles unknown capability on S21 and S22. So the
data may follow a coherent rule. The point is that it is **not the rule stated** [opinion].

### 2.2 A cell that contradicts a stated fact
- **S23 D4.1 = A** while Access granted says code "can run in main-repository workflow context with access
  to high-privilege deployment secrets" [evidence-backed]. Under the rule a stated floor gives R (or S).
  The level (50 or 75) is opinion. S23 is a gap card already (D6), and R11 acts on it because D4.1 and
  D4.2 are both A.

### 2.3 S cells the card marks as incomplete
- **S13 D4.1 S:25**: "its maximum allowed secret scope is not specified" [evidence-backed]. The rule gives
  R [25, 100]. S13 D4.3 S:25 is derived from it. S13 is a complete card today and would become a gap card.
- **S16 D6.2 S:25**: "No duration of retained rights or affected subscription asset inventory is stated"
  [evidence-backed]. S20 D6.2 is M for "No additional controls or cluster resource inventory is provided".
  Near-identical wording, different code.
- Borderline [opinion]: S01 D4.1 S:25 ("supplies no ... broader inventory of identity permissions"); S09
  D1.2 S:50 ("Remaining validity period ... not specified"); S22 D1.1 S0 ("How the service principal itself
  authenticates is not described"); S29 D4.1 S:25 ("No evidence of ... broader privileges is supplied", an
  observation-style sentence). Only S01 is a complete card.

### 2.4 The D4.3 convention
"Access needed: Not stated." appears on 17 cards (S01, S02, S03, S04, S05, S07, S09, S11, S15, S18, S21,
S22, S23, S24, S25, S26, S27), and D4.3 is A on all 17 [evidence-backed]. This is the Arm 1 definition
(SPEC_v3 section 8). These same 17 cells are the only Arm 1 to Arm 2 differences (D4.3 A to M), and S26
reads "Not stated. No authorized-use exception is identified." The researcher's evidence-label rule also
excludes "Access needed: Not stated" alone. So the coding is consistent with the spec, but the rule as
the researcher stated it on 2026-11-14 contradicts it unless the exception is written in [evidence-backed].
Applied literally, the stated rule would also move S01, S03, S18, S24 and S25 into the gap set. That is
the Arm 2 complete set of 9 cards, which matches the protocol spec's count [evidence-backed].

## 3. Effect on gap status (no model output computed)

| Reading of the rule | Complete cards | Gap cards |
|---|---|---|
| Data as coded | 14: S01 S03 S06 S10 S12 S13 S14 S16 S17 S18 S24 S25 S28 S30 | 16 |
| Stated rule with D4.3 exception, evidence-backed recodes only (2.1, 2.3 S13/S16) and S29 D4.3 to S | 6: S01 S03 S10 S18 S24 S29 | 24 |
| Same, plus borderline S01 D4.1 as R | 5 | 25 |
| Stated rule with no D4.3 exception | 2: S10 (need "None", D4.3 NA) and S29 (need stated) | 28 |

[evidence-backed: derived from codes and the quoted text; counts by hand from section 2]. Of the
**16 gap cards, 1 (S29) would change status**. Of the **14 complete cards, 9 would change**. Whether a
recode moves any model's level or decision was not computed (out of scope).

## 4. Audit sample of 60 A cells (seed 20261114)
Consistent with A (54): S02 D3.1, D3.2; S04 D2.1, D3.3; S06 D1.3, D4.2, D5.3; S07 D2.3, D3.1, D5.2; S09
D1.3, D2.1, D2.3, D3.1; S10 D3.3; S11 D5.1, D5.2; S12 D5.2; S13 D1.3, D5.1; S14 D1.3; S15 D5.1; S16 D4.2;
S17 D1.3, D3.1, D3.3; S18 D2.1, D2.2; S19 D2.1, D2.2, D4.2; S20 D1.2, D5.1, D5.2; S21 D5.3; S22 D3.3, D5.1;
S23 D3.3, D4.2; S24 D3.1; S25 D1.2, D3.1, D3.2; S26 D2.2; S27 D2.1, D2.3, D5.3; S28 D1.2, D2.2, D2.3, D5.2,
D5.3; S29 D5.3; S30 D3.2.
Should be M (2): S11 D1.1, S17 D1.1 (section 2.1).
D4.3 convention (4): S07, S09, S11, S21 D4.3 ("Access needed: Not stated").
Notes [opinion]: S23 D4.2 (fork code running in the main repository's context) and S19 D2.x are A by the
rule because no unknown is stated, but a second coder might code boundary crossing on S23. "Observed
assumption events are not supplied" (S19) and "Access logs ... not supplied" (S21) are treated as misuse
wording under the scope ruling. The researcher's evidence-label clarification 2 counts "access log" as a
gap, so the two instruments disagree here.

## 5. Is the rule applied consistently?
- **For capability and consequence facts (D4.1, D5.2, D6.1, D6.2): mostly yes.** 27 of the 28 M cells
  quote explicit wording. The exceptions are S21/S22 D4.1 (A despite "permissions not detailed / stated"),
  S23 D4.1 (A despite a stated floor), S13 D4.1 and S16 D6.2 (S despite open scope) [evidence-backed].
- **For credential, lifecycle, behaviour and exposure facts (D1-D3, D5.1, D5.3, D4.2): no.** Not one M is
  used, although 17 cells have explicit "not specified" wording (16 if the S04 "external exposure" cell
  is read as D5.2) [evidence-backed]. The working practice is
  "explicit unknowns count only on the impact side". That is a defensible model choice (unknown
  likelihood inputs are already absorbed by the minimum-INVESTIGATE policy) [opinion]. But it must be
  written as the rule, and the paper must say so.
- **D4.3: consistent with the spec, inconsistent with the stated wording** (section 2.4).
- **Coder reliability: untested.** One coder, no second coder, same team that wrote the cards. The
  inconsistent pairs (S06 against S08, S16 against S20, S21/S22 against S02/S05/S07) are the kind a
  double-coding exercise would surface [evidence-backed for the pairs; opinion on cause].

## 6. Tests that would settle this
1. **Rule statement test.** The researcher writes the rule exactly as it is to be applied. Options:
   (a) the stated rule plus the D4.3 exception; (b) the rule as practised: M only for D4.1, D5.2, D6.1 and
   D6.2, and D4.3 per arm. Each of the 510 cells is then classified against it **before** the Report 5
   protocol runs. Pass = zero cells inconsistent with the written rule.
2. **Blind double coding.** A second coder (not the researcher, not a repository agent) codes provenance
   only (A / M / R / S) from `review_cards.json` using the written rule, without seeing the existing codes.
   Report Cohen's kappa on provenance class per signal group. Pass threshold to be fixed in advance.
3. **Sensitivity, not replacement.** If the data stay as coded under option (b), report the
   gap/complete split under the literal reading as a pre-declared sensitivity (section 3). Recoding after
   model outputs exist would be a coding change made after results were seen. Like the S29 reissue, it
   must be labelled as such.

## 7. Earlier critique items
- C5 (71% assumed normal; first critique): **still open and sharpened**. Some of the 362 A cells are not
  "unmentioned" facts but facts the card explicitly marks unknown (19 cells, plus the 17 D4.3 cells by
  convention).
- 2026-11-11 S29 correction: **still open**. The R code on S29 D4.3 has no card wording behind it under the
  stated rule (item 5).
- Three-model critique item 5 (the swap leaves the assumed-normal against unknown convention untouched):
  **still open**. This critique shows the convention itself is applied differently by signal group.
- Nothing in this task resolves any earlier item.

## 8. Independence check
Card texts name public products (Azure, GitHub Actions, AWS, Kubernetes, HashiCorp Vault) and contain no
employer, customer or internal content that I could detect. No participant names appear in the files
used. No new source was used, so `SOURCES.md` is unchanged.
