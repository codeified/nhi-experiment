# Assumptions and prerequisites register (for the paper)

_Stub created by the main session on 2026-11-14 at the researcher's request. Filled by research-modeler on
2026-11-14. **Compilation only:** no rule is proposed, changed or marked here; every row restates a rule that
already exists in the documents named in its "Source" column. Where two documents disagree, both are given
and the row says so (list in section 8). No model was run and no output was read for this register._

## How to read this register

**Status words**
- **Accepted**: marked Accepted (or Rejected) by the researcher in the decisions log.
- **Yes, pending**: the researcher said yes (or ruled) in session; recorded by an agent; formal status not yet
  marked by the researcher.
- **Proposed**: written by an agent; no researcher answer yet.
- **Open**: a question with no ruling.
- **Fact**: a property of the data, code or arithmetic; needs no ruling.
- **Superseded**: replaced by a later row (both kept).

**Tags:** [fact] = rests on repository data, code, arithmetic or a cited source; [opinion] = a judgement.
Most rules are design choices; a choice is tagged [opinion] where its own source says so.

**Glossary (IDs appear only here and in the "Source" column)**
- Documents: DEC = `docs/context/DECISIONS.md`; OQ = `docs/context/OPEN_QUESTIONS.md`; STATE =
  `docs/context/STATE.md`; SPEC = `docs/nhi-v3-reference/SPEC_v3.md`; DATA =
  `docs/nhi-v3-reference/data/scenarios_v3_signals.json`; PLAN = `docs/research/analysis-plan.md` (PLAN-A2 = its
  "Amendment, 13 November 2026"); BASE = `docs/research/baselines.md`; GUIDE = `docs/research/nhimg-model.md`;
  RUBRIC = `docs/research/nhimg-card-scores.md`; SWAP = `docs/research/unknown-rule-swap-spec.md`; COV =
  `docs/research/coverage-completion-proposal.md`; R5P = `docs/research/report5-protocol-all-models.md` (R5P 1a =
  its amendment of 2026-11-14, later); ARM2 = `docs/research/arm-coding-rule-v2.md`; LAB =
  `docs/research/azure-lab-protocol.md`; CR-COV = `docs/critique/2026-11-14-critique-coverage-completion.md`;
  CR-ARM1 = `docs/critique/2026-11-14-critique-arm1-coding-rule.md`; H-EA = handoff
  `2026-11-13-java-implementer-expert-agreement-analysis.md`; H-PT = handoff
  `2026-11-14-java-implementer-pattern-tables-and-graphs.md`.
- v3 rule names used in the body: ordinal levels (R1); impact average (R5); consequence bound (R14); worse of
  hygiene and exposure (R6); tailored matrix (R7); risk separate from decision (R8); ranges and evidence gaps
  (R9); missing is not "not applicable" (R10); **capability rule**: capability cannot be assumed normal when
  likelihood is material (R11); unknown damage leads to investigate (R12); **damage floor** (R13); **stated-floor
  rule**: a stated fact sets a floor (R15). Design decisions D-001 to D-012.
- Models: **v3** (this study's model); **guide-based** (the NHI Mgmt Group scoring-guide model, "NHIMG-based" in
  older files); **v2** (the project's earlier weighted scorecard); **weighted average** (B2); **privilege only** (B1);
  **worst case** (B3; B3-A = variant that also takes assumed-normal as 100).
- Perturbation families: **signal missing** (F1; guide-based F1-N); **dimension missing** (F2; F2-N); **dimension
  missing on all cards** (F2-fleet); **assumed normal to missing** (F3a one cell, F3b all at once = "Arm 3",
  F3-dim one dimension; guide-based reverse F3-N); **degraded** (F4a); **wrong value** (F4b); **dimension shift**
  (F4-dim). Patterns G1-G6 (PLAN 11.4).
- Row statuses: tested (T), no-op (NO), not applicable (NA), degenerate (DG).
- v2 options: crosswalk X1 (primary) and X2 (older-cards coding); policy D-a (shared) and D-c (v2 native).
- MSE = minimum sufficient evidence. QWK = quadratic-weighted kappa.
- Decision and question IDs: P-NNN proposals, R-N researcher decisions of 2026-11-11, Q-NN questions.

---

## 1. Data and coding prerequisites

| # | Rule, prerequisite or assumption | Status | Date | Source |
|---|---|---|---|---|
| 1.1 | The study uses 30 synthetic scenario cards (S01-S30). They are **development data**: the same team wrote the cards, coded the signals, wrote the rules and adjudicated the Report 5 labels. They support behaviour and verification claims only; evaluation claims need held-out cards or cold expert ratings. The study is declared a **pilot** [fact about authorship] | Accepted (30 cards); Yes, pending (pilot) | 2026-11-08; 2026-11-11 | DEC D-012; DEC "Researcher response 2026-11-11" (P-032); PLAN 0 |
| 1.2 | Each card is shown in an eight-field template (identity and workload, credentials and lifecycle, access granted, access needed, exposure and trust, observed behaviour, business consequence, evidence limits). The card text is the single source of facts for every coding | Accepted | 2026-11-08 | DEC D-010; RUBRIC 1, 2.0 |
| 1.3 | **Model scope:** models score exposure *conditions*. Suspected or confirmed use by an unauthorised party is an incident, outside the models and the claims. Card wording about whether misuse happened is neither scored nor coded as unknown. _Amended 2026-12-05 (researcher ruling, post hoc): except that v3 behaviour signals D3.1-D3.3 are missing when the card says the identity's use (including access to or retrieval of the credential by others), or the record that would show its use, is unknown or not supplied (11 cards: S02, S03, S05, S08, S17, S19, S21, S22, S23, S24, S30); NHIMG-based codes unchanged_ | Yes, pending; amendment ruled 2026-12-05 | 2026-11-11; 2026-12-05 | DEC Q34 ruling; SPEC 2 "Scope"; PLAN 0; DEC "Researcher rulings 2026-12-05" to "S23 added"; ARM2 header note |
| 1.4 | **Provenance codes (v3 signals).** S = supported value (low = high = value); S0 = supported zero (0/0); A = assumed normal (0/0); M = missing (low 0, high 100); R = partial range [lo, hi], where a stated fact sets the floor and the ceiling stays open (stated-floor rule); NA = not applicable, excluded entirely | Accepted (v3 contract); stated-floor rule flagged for re-examination | 2026-11-08 | SPEC 4 table; DATA `provenance_codes`; DEC D-008, D-011 |
| 1.5 | A is **not an unknown** in v3: it counts 0 in both vectors, so v3's low/high vectors are bounds "under the evidence rules", not the lowest and highest possible results. The difference from the guide ("unknown, not low") is reported as a finding, measured by the assumed-normal-to-missing family and the arm difference | Yes, pending (keep A unchanged); wording Yes, pending | 2026-11-11; 2026-11-13 | SPEC 4 step 3; DEC "v3 assumed normal code (2026-11-13)"; DEC P-009 response |
| 1.6 | Share of assumed-normal cells: Arm 1 362 of 510 (71%), Arm 2 345 of 510 (68%). Arm 1 also has 100 S, 14 S0, 28 M, 3 R, 3 NA [fact] | Fact | 2026-11-14 | DATA (counted); CR-ARM1 "Method"; DEC P-063 |
| 1.7 | **Arm 1 vs Arm 2 differ only in the least-privilege gap (D4.3)** where the card's "Access needed" is not stated: Arm 1 codes it A (0), Arm 2 codes it M. This affects 17 cells; no other cell differs [fact, data checked] | Accepted (arms); Fact (17 cells) | 2026-11-08 | SPEC 2 (D4.3), 7; DATA; CR-ARM1 2.4 |
| 1.8 | Which arm is primary depends on the analysis: Arm 2 for the expert comparison and the common stress-test protocol (Arm 1 sensitivity); Arm 1 for the Report 5 protocol table (Arm 2 sensitivity) | Proposed (Arm 2 for experts); Yes, pending (PLAN 11.1 Arm 2 primary; Report 5 table Arm 1 primary) | 2026-11-11; 2026-11-14 | DEC P-003; PLAN 4 item 4, 11.1, 11.2; DEC 2026-11-14 "Confirmed by the researcher" (Q66); R5P 3.2 |
| 1.9 | **Arm 1 coding rule, as stated by the researcher:** a fact the card does not mention = A (assumed normal); a fact the card explicitly marks unknown = M (or R where a stated fact sets a floor). Pending check: every M cell traces to explicit card text | Superseded by 1.24 (same rule, now for every signal, with written tests) | 2026-11-14 | DEC 2026-11-14 "Confirmed by the researcher ('yes')" |
| 1.10 | **Check of that rule against the data (critic):** 28 of 31 M/R cells rest on explicit card wording; 3 are unclear (S19 and S21 target criticality, S29 least-privilege gap). But 19 A cells and 2 S cells quote explicit "not specified" wording, and the 17 "Access needed: Not stated" cells are A by the Arm 1 definition, an exception the stated rule omits. As practised, M is used only for permission depth, credential leakage, target criticality, asset consequence and (by arm) the least-privilege gap [fact for quotes and counts; opinion on the three unclear cells] | Fact (findings); Proposed (write the rule, classify all 510 cells; literal-reading sensitivity, blind second coder); Open (which rule governs; S29; S23). **Rule question answered by the researcher (one rule for every signal; 1.24); cell classification done (1.25); S29 and S23 are edge cases there** | 2026-11-14 | CR-ARM1 summary, 1, 2, 5; DEC P-065, P-066; OQ Q85, Q86, Q87; ARM2 |
| 1.11 | **S29 least-privilege gap coded as a partial range R [25, 100] in both arms** (stated grant exceeds stated need; whether crypto operations sit one class above config reads is unsettled). Coding change, not a rule change; made after the S29 label was known; raised Report 5 label agreement 20 to 21/30 (Arm 1), 19 to 20/30 (Arm 2); reference pack reissued, prior files kept | Yes, pending | 2026-11-11 | DEC P-004 response, "Contract reissue for S29"; PLAN 5.1; CR-ARM1 item 5 |
| 1.12 | Signals are ordinal on 0/25/50/75/100 (level = score / 25), never probabilities, never summed in v3 | Accepted | 2026-11-08 | SPEC 2; SPEC 10 (R1) |
| 1.13 | Anchor text for credential leakage (D5.2) at each step, and Report 6 anchor text at 100 for every signal, is **not in the repository**; codes for those signals cannot be checked against written anchors [fact] | Open | 2026-11-11 | SPEC 2 "Gap in this spec"; OQ Q14, Q35, Q78 |
| 1.14 | **Guide-based coding: no crosswalk.** Each card is coded directly against the guide's factor definitions and anchors (0-9 or Unknown), with the justifying card text and the "deciding part" recorded per factor. The rubric was written and frozen (SHA-256 recorded) before any scores were written | Accepted | 2026-11-11 | DEC P-026, P-029; RUBRIC 2.0-2.8 |
| 1.15 | Rubric rules: U when the card states no fact the anchors use; "p" marks a likelihood floor (higher state not excluded); "not described" is not evidence of the Low state; inference only where a rule names it (vendor role meanings), marked; evidence-limits remarks about a missing broader inventory do not on their own create U; score the state described, not the root cause [opinion for the applications, as tagged in the rubric] | Accepted (rubric frozen) | 2026-11-11 | RUBRIC 2.0 (C1-C8) |
| 1.16 | Guide-based impact is coded from three parts in one 0-9 score: what the identity can do (control yes/no/U, write, read), criticality of the systems it reaches, sensitivity of the data it reaches. Combination: worst of the control channel (bounded by criticality), write bounded by criticality, read bounded by sensitivity. Criticality steps 6, 8, 9 go beyond the guide [opinion]; a guide-only variant limits criticality to 1, 3, 7 | Accepted | 2026-11-11 | DEC P-025, R-6; RUBRIC 2.1 |
| 1.17 | **Codes in use are first-pass AI codes**, provisional, for building and testing only. The first-pass coder was not blind (the same agent role worked with v3 signals and outputs earlier) [fact]. The primary input was to be adjudicated codes from an independent coder; none exists [fact] | Accepted (provisional status); Open (independent coder) | 2026-11-11 | DEC P-029; RUBRIC 1; STATE Implementation 2026-11-11; OQ Q21 |
| 1.18 | Pilot coders = AI first pass plus the researcher, with safeguards (researcher codes before seeing AI codes or outputs; disagreements resolved against the rubric and logged; researcher not an expert rater). Agreement reported as weighted kappa per signal/factor; below **0.60** a signal or factor is labelled "unreliable" (cut-off fixed, applied once expert scores are in for all scenarios) [opinion on the value]. The researcher's coding is not done and is no longer blind | Accepted (safeguards); Yes, pending (0.60 rule); Open (non-blind coding) | 2026-11-11; 2026-11-13 | DEC R-3, P-033 response; PLAN 1.1; OQ Q53 |
| 1.19 | **v2 crosswalk (primary):** v2's eight inputs read the 17 v3 signals: authentication from D1.1-D1.3; behaviour from D3.1-D3.3; misconfiguration from D2.1-D2.3 and D4.3; privilege from D4.1; sensitive access from D4.2; observed exposure from D5.1-D5.3; resource criticality from D6.1; asset sensitivity from D6.2. **Worst signal within each input** (maximum). Each signal goes to exactly one input [opinion on the fit] | Yes, pending | 2026-11-13 | DEC P-051 response; COV 3.1; PLAN-A2 B2 |
| 1.20 | v2 crosswalk sensitivity = v2's older-cards coding (D1.2 and D1.3 to misconfiguration; D4.3 to privilege), the only sensitivity run (appendix). Mean-within-input is not run | Yes, pending | 2026-11-13 | DEC P-051 response; COV 3.1 |
| 1.21 | **Full/partial evidence label (card level, card text only):** a card is PARTIAL only if its Evidence limits field states that a fact about the identity, or about what it can affect, is unknown, not supplied or not verified. "Access needed: Not stated" alone does not count; "has no X" is an observation; "not established whether misuse happened" is an observation. Groups under 8 cards are descriptive only. Labels: AI labels v3 (10 full, 20 partial, 5 ambiguous); the researcher's labels and the reconciliation are not done [fact] | Yes, pending (rule frozen) | 2026-11-11 | DEC Q33 entries and clarifications 1-3; OQ Q33; H-EA 7 |
| 1.22 | **Breach-analogue tag:** a card is tagged if the breach-coverage table names it in a "Covered" or "Partly" row (22 tagged, 8 untagged). Used in analysis only, never shown to experts. Any later rule is a secondary split | Accepted (tag hidden from experts); Yes, pending (mechanical rule) | 2026-11-11 | DEC R-2, P-040 response; PLAN 12.2 |
| 1.23 | Test-only gap cards (three in use) are never pooled with S01-S30, have no expert review and carry no validation claim. They have not been coded or run [fact] | Accepted (with change) | 2026-11-11 | DEC P-031, P-043 response; PLAN 12.1; STATE Implementation 2026-11-11 |
| 1.24 | **Signal coding rule v2 (every signal, both arms):** governing principle: an explicit-unknown phrase opens only the signal whose subject it names, not neighbouring signals; wording about an event is not an unknown. Stated fact that fixes the value = supported; a stated value followed only by a remark that nothing further is stated or evidenced ("no broader ...", "no evidence of ... broader ...", "no exact ...") stays supported at the stated value; fact the card explicitly marks unknown or not stated = M, or R from a stated floor with an open ceiling; unmentioned fact = A (0); only exception: least-privilege gap when "Access needed: Not stated" follows the arm (A in Arm 1, M in Arm 2); misuse and other event wording, including "no evidence of [harmful event] is supplied" and unsupplied activity records, is neither scored nor coded unknown (= no misuse reported) _(amended 2026-12-05, post hoc: stated-unknown use, including access or retrieval by others, and unsupplied activity records now make D3.1-D3.3 missing on 11 cards; see row 1.3)_; "no current owner is specified / identified" states the orphaned condition (D2.2 supported 50); supported needs a stating sentence, at the lowest level the stated words certainly meet; NA per spec. Second-coder decision tests T1-T8 (T4a fixed by other facts, T4b nothing further beyond a stated value), each applied to all 30 cards; the former inventory word test is removed. The rule differs from the card-level evidence labels on activity records, owner, nothing-further remarks, facts fixed by other fields, unscored facts, usage wording and unknowns outside Evidence limits; labels unchanged, difference reported (ARM2 1.3). New cards use the structured 17-row evidence table (ARM2 7.1) [opinion for the tests] | Yes, pending (rule content and every edge-case reading ruled by the researcher 2026-11-14, Q94-Q112); Proposed (exact text and tests) | 2026-11-14 (final, apply-ready) | DEC 2026-11-14 "Researcher chose ... answering Q85" and rulings Q94-Q112; DEC P-067; ARM2 1 |
| 1.25 | **Final recode list under 1.24 (researcher's rulings Q94-Q112 applied):** 38 of 510 cells change, identically in both arms (19 A to M, 3 S to R, 1 S0 to M, 2 A to S, 5 M to A, 2 R to S, 1 S to A, 3 S0 to A, 2 A to S0). Arm 1 final: 348 A, 100 S, 12 S0, 43 M, 4 R, 3 NA (Arm 2: 331, 100, 12, 60, 4, 3); evidenced (S/S0) cells 114 to 112 per arm. S23 D4.1 is S:50 (Q113, replacing R [50, 100]; updated 2026-11-14); R cells S05 D6.1, S09 D1.2, S13 D4.1, S13 D4.3. Complete cards Arm 1 14 to 7 (S01, S03, S06, S10, S18, S24, S29), Arm 2 9 to 3 (S06, S10, S29); 8 (Arm 1) and 7 (Arm 2) complete cards become gap cards and S29 becomes complete. Capability-rule precondition holds on S04 only (was S04, S21, S22, S23). 33 of 38 cells change a value bound (25 raise, 8 lower); only the 5 A/S0 swaps leave bounds unchanged. S29 coded three times; its final D4.1 S:25 (reversing Q95) and D4.3 S:25 were chosen with its label known, by the lowest-level principle. Against the 34-cell list: S29 D4.1 dropped; S16 D6.2 S to A, S29 D4.3 R to S:25, S02/S08/S15 D6.2 M to A added [fact for counts, script with old-code asserts; rulings by the researcher] | Yes, pending (edge cases ruled 2026-11-14); critic check of the final list and recode not yet done | 2026-11-14 (final, apply-ready) | ARM2 2, 3; DEC P-067 and rulings Q94-Q112 |
| 1.26 | Outside rule v2: a mentioned **normal** fact may be A or S0 in the data as coded (for example workload association A on 26 cards describing an active workload, S0 on S01). Not recoded; to be stated in the paper and covered by blind second coding | Yes, pending (left as coded and disclosed, Q99 ruling) | 2026-11-14 | ARM2 2.5; DEC Q99 ruling |
| 1.27 | **Guide-based coding under rule v2:** no A code, so the A/M split changes no guide code. One first-pass slip under the guide's own rubric, S04 exposure 7 to 7p (rubric C2), accepted as a recorded coding fix (Q105). After the rulings, S01 and S29 (nothing-further remarks), S16 and S20 (inventory remarks) and S06/S08 (owner) agree between the instruments; no difference between v3 coding and rubric C5 remains | Yes, pending (S04 correction) | 2026-11-14 (final, apply-ready) | ARM2 4; DEC P-068, Q105 and Q109 rulings; RUBRIC 2.0 |
| 1.28 | **Card wording ambiguity and new cards:** S01-S30 card text is not rewritten (experts reviewed it); ambiguity is a stated limitation, measured by a blind second coder's disagreement rate on all 510 cells (classes A, S/S0, M/R, NA; overall, per dimension, card gap status; kappa secondary; cluster bootstrap by card), with no recode in response. Every new card (lab, gap, cold expert round) uses a structured 17-row evidence table: stated value / explicitly unknown / not mentioned, each with its supporting sentence; events in a separate box that codes nothing [opinion for the measure details] | Yes, pending (researcher's one-principle ruling, 2026-11-14); procedure details Proposed | 2026-11-14 | DEC Q110-Q112 ruling; DEC P-066; ARM2 7 |

## 2. Per model

### 2.1 v3

| # | Item | Rule | Status | Date | Source |
|---|---|---|---|---|---|
| 2.1.1 | Inputs read | 17 signals in six dimensions: credentials (D1), lifecycle (D2), behaviour (D3), capability (D4.1, D4.2), least-privilege gap (D4.3), exposure (D5), consequence (D6), with provenance codes | Accepted | 2026-11-08 | SPEC 2; DEC D-002, D-003, D-005 |
| 2.1.2 | Scale | 0-100 in 25-point steps; levels 0-4 (very low to very high) | Accepted | 2026-11-08 | SPEC 2 |
| 2.1.3 | Aggregation | capability = level of max(D4.1, D4.2); consequence = level of max(D6.1, D6.2); impact = min(ceil((capability + consequence)/2), consequence). Hygiene = max(D1, D2, min(D4.3, 75)); behaviour = max(D3), raised by 25 (to at most 100) when at least 50; exposure = max(D5, raised behaviour); likelihood = level of max(hygiene, exposure). Risk = tailored 5 x 5 matrix; damage floor: impact High or above gives risk at least High | Accepted (consequence bound flagged for re-examination) | 2026-11-08 | SPEC 3; DEC D-002, D-004, D-006, D-007, D-011 |
| 2.1.4 | Unknown rule | Low and high vectors from the provenance table (1.4). Capability rule: if D4.1 and D4.2 are both A or NA and the low-vector likelihood is at least Moderate, the high D4.1 becomes 100. Ranges, not points; gap only when the range spans more than one level | Accepted | 2026-11-08 | SPEC 4; DEC D-008 |
| 2.1.5 | Decision policy | Shared policy (section 3), including the floor-only "review now" text and the critical-with-no-exposure text | Accepted | 2026-11-08 | SPEC 5; DEC D-001 |
| 2.1.6 | Rank key | Upper bound sets priority within the gap queue. Implemented: high level, low level (both descending), then id | Accepted (principle); Open (exact key) | 2026-11-08; 2026-11-11 | DEC D-008; SPEC 4 step 4; OQ Q43 |
| 2.1.7 | Overrides / flags | Damage floor only; driver text (reporting only) from the low vector | Accepted | 2026-11-08 | SPEC 3, 6 |
| 2.1.8 | Configuration | Primary: tailored matrix, least-privilege cap 75, damage floor on, consequence bound on, Arm 2. Sensitivity configurations (matrix x cap 50/75/100 x floor x bound x arm) reported in full, none selected by agreement | Yes, pending | 2026-11-11 | PLAN 5; SPEC 9 |
| 2.1.9 | Cannot represent | No compensation (worst signal dominates) [fact]; assumed-normal facts count as 0, so ranges are not bounds on the real identity [fact]; one missing likelihood signal (other than D4.3) sets the upper likelihood to very high [fact]; missing evidence can lower the upper bound only through the capability rule [fact]; human use is mixed into D1.3 [fact]; incidents are out of scope | Fact | 2026-11-11 to 2026-11-13 | SPEC 4; STATE Research 2026-11-11 (ceilings); OQ Q17, Q44(a) |

### 2.2 Guide-based (NHI Mgmt Group scoring guide)

| # | Item | Rule | Status | Date | Source |
|---|---|---|---|---|---|
| 2.2.1 | Source standing | Practitioner guide, AI-assisted (as the pages state), archived copy of the 24 Oct 2026 version with fingerprints; a comparator, not a method grounded in standards or peer review. nhimg.org material is not used to judge or validate any model | Accepted | 2026-11-11 | DEC R-4, P-024; GUIDE 0 |
| 2.2.2 | Inputs read | Card codes (1.14-1.17): impact parts; exposure, age, ownership, usage; flags for leaked credential, platform-reported compromise, dormant-with-admin, human use. No arms | Accepted | 2026-11-11 | DEC P-026, P-030; GUIDE 1 |
| 2.2.3 | Scale | 0-9 per factor; bands Low below 3, Medium 3 to below 6, High 6 and above (exact sums compared) | Accepted | 2026-11-11 | GUIDE 4 |
| 2.2.4 | Aggregation | Likelihood = equal-weight mean of exposure, age, ownership, usage; weights **never calibrated** in this study. Impact band and likelihood band enter the guide's 3 x 3 matrix, mapped to five levels (note, low, medium, high, critical = 0-4) [opinion on the map] | Accepted (revision 2); Yes, pending (equal weights and other unchanged items) | 2026-11-11 | GUIDE 4; DEC P-020 (remainder), P-030 |
| 2.2.5 | Unknown rule | Unknown likelihood factor: low 3 ("at least Medium", applied per factor) [opinion on the level], high 9. "p" code: low = score, high 9. Impact: unknown parts at their lowest for the low value, highest for the high value. No assumed-normal code | Accepted | 2026-11-11 | GUIDE 6; DEC P-030 |
| 2.2.6 | Decision policy | Shared policy (section 3); the guide's own response bands are not used | Accepted | 2026-11-11 | GUIDE 6 (N10) |
| 2.2.7 | Rank key | High level, low level, upper likelihood mean, upper impact (all descending), then id | Accepted | 2026-11-11 | GUIDE 6 |
| 2.2.8 | Overrides | Raise only, after the matrix, per vector: leaked credential (external reading) gives critical; reported compromise gives critical; dormant with admin rights gives at least high; human use raises usage to at least 7 before averaging | Accepted | 2026-11-11 | GUIDE 5; RUBRIC 2.6 |
| 2.2.9 | Flags under evidence removal | When a flag's premise is removed (leak: exposure factor; dormant-admin: usage or the privilege block), the flag becomes unknown (off in the low vector, on in the high vector). Same rule for stress tests and MSE. Implemented only for flags the card sets; whether an unset flag also becomes unknown is a choice | Yes, pending (rule); Open (unset flags) | 2026-11-13; 2026-11-14 | DEC "NHIMG override flags" response; PLAN-A2 B10; CR-COV item 7; OQ Q63 |
| 2.2.10 | Pre-declared variants | No unknown floor; floor at likelihood level; overrides off; broad leak reading; guide-only impact. Reported, never selected | Accepted | 2026-11-11 | GUIDE 7; DEC P-030 |
| 2.2.11 | Name | "NHIMG-based model" with the stated write-up wording on the added criticality levels; newer files say "guide-based" | Accepted (name) | 2026-11-11 | DEC R-6; R5P glossary |
| 2.2.13 | Perturbation steps (decided 2026-11-14, for both the Report 5 table and the common protocol) | Step = 2 points on 0-9 (one step between the guide's anchors 1/3/5/7/9); each impact part shifted on its own scale, then impact recomputed; control yes/no part never shifted; degraded = [s-2, s+2] clipped to the part's own scale, "s p" shifts the floor and keeps the open ceiling; wrong-value tests only where the full 2-point step fits, otherwise skipped and counted (never clipped to a half step). Settled after outputs existed; saved common-protocol guide rows (clipped to 0..9) predate it and are to be re-run | Yes, pending | 2026-11-14 | DEC 2026-11-14 "Researcher said yes ... to Q67"; OQ Q41, Q67; R5P 1a item 7 |
| 2.2.12 | Cannot represent | Human-use and compromise overrides cannot fire on S01-S30 (no card states them) [fact]; the unknown low value 3 can exceed a coded 1 or 2, so its range is not a bound and removing evidence can raise the low level [fact]; coarser unit (5 factors vs 17 signals) [fact]; inputs differ from the signal models, so differences can come from coding as well as aggregation [fact] | Fact; Open (accept or revisit the unknown floor) | 2026-11-11; 2026-11-13 | PLAN 11.4 "Structural", 11.2a; GUIDE 11; OQ Q44(b), Q47 |

### 2.3 v2 (earlier weighted scorecard)

| # | Item | Rule | Status | Date | Source |
|---|---|---|---|---|---|
| 2.3.1 | Written contract | The calculator's arithmetic governs over contradicting code comments; the coverage-completion proposal sections 2-4 plus the researcher responses are v2's written contract | Yes, pending | 2026-11-13 | DEC "v2 written contract"; PLAN-A2 B1; COV 2 |
| 2.3.2 | Inputs read | 17 signals through the primary crosswalk (1.19) into eight inputs on 0-100 | Yes, pending | 2026-11-13 | COV 3 |
| 2.3.3 | Aggregation | Threat = 0.25 authentication + 0.50 behaviour + 0.25 misconfiguration; Exposure = 0.25 privilege + 0.375 sensitive access + 0.375 observed exposure; Impact = 0.70 criticality + 0.30 asset sensitivity; Risk = 0.40 Threat + 0.35 Exposure + 0.25 Impact. Weights and cut-points (80/60/40/20) taken as written in the code, never changed. Two-decimal rounding cannot move a category on 25-point inputs [fact, proof in source] | Yes, pending | 2026-11-13 | COV 2; PLAN-A2 A4 |
| 2.3.4 | Unknown rule | Member bounds: S/S0 value; A 0/0; M 0/100; R lo/hi; NA excluded; an all-NA input is a known 0. Bounds from two calls of the unchanged calculator (low and high vectors). No capability rule, cap or behaviour escalation | Yes, pending | 2026-11-13 | COV 3.2 |
| 2.3.5 | Decision policy | Primary: shared policy on v2 levels. Secondary: v2's native engine with computed confidence, mapped to five decisions. On S01-S30 the native policy equals the shared one on every row [fact] | Yes, pending; Proposed (report as "identical on these data") | 2026-11-13; 2026-11-14 | DEC P-052 response; COV 4; CR-COV item 6; DEC P-060 |
| 2.3.6 | Rank key | High level, low level, upper risk, lower risk (exact values), then id | Open (implementer reading; critic says keep) | 2026-11-14 | COV 3.2; CR-COV 5.3; DEC 2026-11-14 "five implementer readings" |
| 2.3.7 | Overrides | None | Fact | 2026-11-13 | COV 2 |
| 2.3.8 | Cannot represent | No matrix, damage floor, capability rule or assumed-normal concept [fact]; the maximum within an input can hide a missing member [fact]; on S01-S30 no v2 decision reaches high or critical (its upper level is high on 2 Arm 2 cards) [fact]; the additive style is shared with the weighted average | Fact | 2026-11-13; 2026-11-14 | COV 2, 5.4; CR-COV item 10; PLAN-A2 B7 |

### 2.4 Weighted average

| # | Item | Rule | Status | Date | Source |
|---|---|---|---|---|---|
| 2.4.1 | Inputs read | The same 17 signals and codes as v3 | Yes, pending | 2026-11-11 | BASE "Common conventions"; DEC P-015, P-019, P-026 clarification |
| 2.4.2 | Scale | 0-100; level = min(4, floor(total/25 + 0.5)), cut-points 12.5, 37.5, 62.5, 87.5 | Yes, pending | 2026-11-11 | BASE B2 |
| 2.4.3 | Aggregation | Dimension score = mean of its non-NA signals (D4 has three); total = mean of retained dimension scores, equal weight per dimension. Weight variants (likelihood/impact halves; one-seventeenth per signal) are descriptive only. Weights frozen, never chosen by agreement | Yes, pending | 2026-11-11 | BASE B2; DEC P-019 |
| 2.4.4 | Unknown rule | Low and high vectors as v3 (A 0; M 0/100; R lo/hi; NA excluded); no capability rule | Yes, pending | 2026-11-11 | BASE "Common conventions" |
| 2.4.5 | Decision policy | Shared policy; level 3 maps to HIGH and 4 to CRITICAL; the floor-only "review now" text is not used | Yes, pending | 2026-11-11 | BASE "Common conventions" |
| 2.4.6 | Rank key | High level, low level, then raw total (implemented: total on the high vector, then on the low vector), then id; ties kept for rank correlation | Yes, pending (principle); Open (which vector) | 2026-11-11 | BASE "Ranking"; OQ Q43 |
| 2.4.7 | Overrides | None | Fact | 2026-11-11 | BASE comparison table |
| 2.4.8 | Unknown-rule swap | Not applied (it already uses v3's rule) | Yes, pending | 2026-11-13 | DEC swap ruling A3 |
| 2.4.9 | Cannot represent | Full compensation: one severe signal is diluted [fact by construction]; averaging ordinal levels breaks the ordinal rule (risk-matrix and scoring critiques) [opinion on relevance]; on S01-S30 its vectors cannot reach the High cut-point [fact] | Fact; Open (report as structural, add a rank outcome) | 2026-11-11; 2026-11-13 | BASE B2; OQ Q49 |

### 2.5 Privilege only

| # | Item | Rule | Status | Date | Source |
|---|---|---|---|---|---|
| 2.5.1 | Inputs read | D4.1, D4.2, D4.3 (uncapped) only | Yes, pending | 2026-11-11 | BASE B1 |
| 2.5.2 | Scale and aggregation | Score = max of the three on each vector (NA excluded; all NA = 0); level = score / 25. No matrix, consequence, likelihood or floor | Yes, pending | 2026-11-11 | BASE B1 |
| 2.5.3 | Unknown rule | Low/high vectors as v3, no capability rule | Yes, pending | 2026-11-11 | BASE "Common conventions" |
| 2.5.4 | Decision policy and rank key | Shared policy; high level, low level, id | Yes, pending | 2026-11-11 | BASE "Common conventions" |
| 2.5.5 | Role | A baseline only; outside the generic-pattern rule | Yes, pending | 2026-11-11 | BASE amendment; DEC P-019 |
| 2.5.6 | Cannot represent | Ignores exposure, hygiene, behaviour and consequence; any perturbation outside D4 is a no-op [fact]; removing the cell that holds the maximum can lower the decision [fact] | Fact | 2026-11-13 | COV 5.2, 5.4 |

### 2.6 Worst case

| # | Item | Rule | Status | Date | Source |
|---|---|---|---|---|---|
| 2.6.1 | Definition | v3 unchanged (all rules, including the capability rule) evaluated on the **high vector only**; low level := high level; no gap flag, no investigate minimum; decision from the v3 table on that level, including "review now" text | Yes, pending | 2026-11-11 | BASE B3 |
| 2.6.2 | Unknown rule | Unknowns are M and R only; A stays 0. The variant that also takes A as 100 waits for a ruling (Arm 1 gives 27/30 High or above; Arm 2 28/30; the variant 30/30) [fact] | Yes, pending; Open (variant) | 2026-11-11; 2026-11-13 | BASE B3; OQ Q11, Q45 |
| 2.6.3 | Rank key | High level then id; tied-rank statistics only | Yes, pending | 2026-11-11 | BASE B3 |
| 2.6.4 | Generalised view | A worst-case view of each model (decision from its high vector, no gap) | Yes, pending | 2026-11-11 | BASE amendment |
| 2.6.5 | Role | Baseline only; outside the generic-pattern rule | Yes, pending | 2026-11-11 | BASE amendment |
| 2.6.6 | Cannot represent | Cannot prioritise when most upper bounds are very high [fact]; gap and width outcomes not applicable [fact]; degraded equals the +25 wrong-value test except where the capability rule can act (cards where D4.1 and D4.2 are both A or NA: S04, S21, S22, S23) [fact] | Fact; Proposed (narrow the degenerate label to those cards) | 2026-11-13; 2026-11-14 | COV 5.2; CR-COV 5.1; DEC P-060 |

## 3. Shared decision policy and ranking rules

| # | Rule | Status | Date | Source |
|---|---|---|---|---|
| 3.1 | Risk level (measurement) is kept separate from decision (policy) | Accepted | 2026-11-08 | DEC D-001; SPEC 10 (R8) |
| 3.2 | Decision table: very low = LOW (no action); low = MONITOR_REMEDIATE (normal backlog); moderate = INVESTIGATE (within days); high = HIGH (fix now, named owner); high from the damage floor only = HIGH with "review now" text (v3 and worst case only); very high = CRITICAL (contain, then fix) | Accepted | 2026-11-08 | SPEC 5 |
| 3.3 | **Range rule:** if low level = high level, the decision comes from that level; otherwise the decision is the low level but never below INVESTIGATE, and the evidence-gap flag is set. Applied identically to every model except worst case, so that differences come from scoring, not policy [opinion that this is generous to baselines] | Accepted (v3); Yes, pending (other models) | 2026-11-08; 2026-11-11; 2026-11-13 | SPEC 4 step 4; BASE "Common conventions"; GUIDE 6; COV 4 |
| 3.4 | Unknown damage leads to "investigate what the identity can reach" | Accepted | 2026-11-08 | SPEC 5 (R12) |
| 3.5 | Decision order for direction: LOW < MONITOR_REMEDIATE < INVESTIGATE < HIGH < CRITICAL | Yes, pending | 2026-11-11 | PLAN 11.3 |
| 3.6 | Ranking principle: upper bound first, then lower bound, then a model-specific continuous tie-break, then id. Rank correlation (Kendall tau-b) keeps ties; top-10 membership and rank displacement use the id tie-break | Accepted (upper bound first); Open (exact keys and tie handling) | 2026-11-08; 2026-11-11 | DEC D-008; BASE "Ranking"; OQ Q43 |
| 3.7 | The upper-bound-first queue tracks how many inputs are unknown; queue agreement with the experts' lowest end is a property of the priority rule, not of scoring [fact for v2] | Proposed (report also against the upper end); Open (is it meaningful) | 2026-11-14 | CR-COV item 4, 6; DEC P-061; OQ Q64 |
| 3.8 | "Triangulated" decision = all three pre-registered models agree at baseline, it survives one-cell missingness in every model, and (after expert data) it matches the expert consensus; otherwise "fragile", listed with the missing facts that would settle it | Yes, pending | 2026-11-11 | PLAN 11.6 item 4 |
| 3.9 | Machine conditions in the action text ("no exposure or activity"; "damage unknown") are not fully defined | Open | 2026-11-08 | OQ Q1 |
| 3.10 | Driver text in swap runs comes from the unraised low vector while the action text comes from the raised one; they disagree on 3 rows [fact] | Proposed (fix the source) | 2026-11-13 | DEC P-045 |

## 4. Per experiment run

Common to every stress test (rows 4.0.x apply unless a run says otherwise).

| # | Rule | Status | Date | Source |
|---|---|---|---|---|
| 4.0.1 | Each model's baseline is its own unperturbed output; every outcome is a within-model change; never a label or expert rating | Yes, pending | 2026-11-11; 2026-11-13 | PLAN 11.2; COV 6.1 |
| 4.0.2 | Unit of cross-model comparison: the **dimension** (v3, weighted average, v2, privilege only, worst case) or the **factor** (guide-based), aligned by the deciding-part linkage, used only to line units up. Comparison by rates, never case by case. Signal-level and part-level results are detail for that model only | Accepted (amendment); Yes, pending (definitions) | 2026-11-11 | DEC P-030 amendment, P-041 response; PLAN 11.2, 11.2a |
| 4.0.3 | **Row statuses**: tested; no-op (the operation changes no input the model reads; decided from inputs, never from output); not applicable; degenerate (identical by construction to another test). **Only tested rows enter numerators and denominators**; others are counted in a structural table. "Robust" only for a unit with at least one tested exposure. Existing no-op rows of v3, weighted average and guide-based were relabelled after first results; the paper and deck must state the four statuses, the relabelling and the rates before and after | Yes, pending (with that condition) | 2026-11-13 | DEC P-053 response; PLAN-A2 B5, B6; COV 5.2-5.3 |
| 4.0.4 | Outcomes: decision change (any; up; down); gap opened or closed; low-level change; high-level change; range width and its change (policy-free); rank displacement and top-10 membership; for the all-cards family, queue tau-b and top-10 overlap. Rates per unit of exposure, never raw counts | Yes, pending | 2026-11-11 | PLAN 11.3 |
| 4.0.5 | Statistics: cards are the resampling unit; scenario-cluster percentile bootstrap, B = 10,000, seed recorded; separate over- and under-reporting rates; range width and upper bound beside "decision changed" | Yes, pending (B fixed); Proposed (over/under, width) | 2026-11-11 | PLAN 6; DEC Q32 response, P-008, P-012 |
| 4.0.6 | Every run is saved with its configuration, inputs and code hashes under `results/`. Nothing has been committed since the initial commits; runs have no code commit SHA [fact] | Accepted (working rule); Fact (uncommitted) | 2026-11-11 to 2026-11-14 | CLAUDE.md; STATE Implementation |

### 4.1 Baseline

| # | Rule | Status | Date | Source |
|---|---|---|---|---|
| 4.1.1 | Card set: S01-S30, both arms (guide-based: one configuration) | Yes, pending | 2026-11-11 | PLAN 11.1, 11.2 |
| 4.1.2 | v3 baseline is **verification**: the Java reproduces the reference pack's own calculations (60/60), not validation | Accepted (contract); Proposed (wording rule) | 2026-11-08; 2026-11-11 | SPEC preamble; DEC P-006; PLAN 0 |
| 4.1.3 | Other models have no reference output; their baselines are checked by hand-computed tests and independent recompute (implementation check only) | Fact | 2026-11-13; 2026-11-14 | R5P 4.1; CR-COV 2 |
| 4.1.4 | Agreement with Report 5 labels is descriptive only (15 labels unconfirmed; facts-changed audit outstanding). Removing the consequence bound raises that agreement 20 to 24/30 and is not a reason to drop it | Yes, pending (descriptive); Open (labels, audit) | 2026-11-11 | PLAN 5; DEC P-011; OQ Q2, Q3 |

### 4.2 Dimension removal

| # | Rule | Status | Date | Source |
|---|---|---|---|---|
| 4.2.1 | **Common protocol:** all signals of one dimension set to M (NA stays NA), one dimension at a time, all 30 cards, Arm 2 primary, Arm 1 sensitivity; run for all six models | Yes, pending | 2026-11-11; 2026-11-13 | PLAN 11.2; DEC P-041, P-053 responses |
| 4.2.2 | Guide-based equivalent: every impact part linked to the dimension becomes U (impact recomputed); a likelihood factor becomes U if **any** of its deciding parts is linked (primary) or only if **all** are (sensitivity) [opinion, frozen] | Accepted (amendment); Yes, pending (definitions) | 2026-11-11 | PLAN 11.2a |
| 4.2.3 | All-cards version: the same removal on all 30 cards at once; extra guide-based variant "no activity data" | Yes, pending | 2026-11-11 | PLAN 11.2, 11.2a |
| 4.2.4 | Statuses: no-op where the model does not read the dimension (privilege only outside D4) or the dimension is already all M (D6 on 8 cards per arm for v3 and weighted average); the guide-based linkage gives many no-op card-dimension pairs | Yes, pending | 2026-11-13 | COV 5.2; STATE Implementation 2026-11-14 |
| 4.2.5 | Whether criticality is also linked to D4.2 (environment split) for guide-based removal | Open | 2026-11-11 | OQ Q42(b); RUBRIC 2.7 |
| 4.2.6 | A "most contributing dimension" sentence needs rates on a common card set where every dimension is tested, split by direction, and on a policy-free outcome; on such a set the D6 lead disappears in three models and the changes run in opposite directions [fact] | Proposed; Open | 2026-11-14 | CR-COV 3.1; DEC P-058; OQ Q61 |
| 4.2.7 | **v3-only deep run:** dimension removal of evidenced cells only, on the 16 single-level Arm 1 cards; v3 verification only, findings reported, not generalised | Yes, pending (with that condition) | 2026-11-13 | DEC P-056 response; COV 7; PLAN-A2 B11 |

### 4.3 Signal missing

| # | Rule | Status | Date | Source |
|---|---|---|---|---|
| 4.3.1 | One S/S0 cell set to M at a time, all 30 cards; detail for the signal models only | Yes, pending | 2026-11-11; 2026-11-13 | PLAN 11.2; COV 5.1 |
| 4.3.2 | Guide-based: one coded factor or one impact part (control/write/read as a block, criticality, sensitivity) set to U, impact recomputed | Accepted (amendment) | 2026-11-11 | PLAN 11.2a |
| 4.3.3 | v3 contract (Report 5 protocol on v3): eligible = 16 Arm 1 cards with low = high; signals S or S0; affected if the range spans more than one level: 47/77 (decisions changed 34). Verification target. _2026-12-05: superseded by the 2026-12-05 behavior recode (post hoc; D3.1-D3.3 missing on 11 cards; Q160 accepted): eligible 14; missing 37/65, degraded 24/65, incorrect 24/113; decisions changed 32, 21, 24 (SPEC 8, `perturbation_expected.json`)_ | Accepted (contract); Yes, pending (reissue) | 2026-11-11 | SPEC 8; DEC "Contract reissue for S29" |

### 4.4 Degraded

| # | Rule | Status | Date | Source |
|---|---|---|---|---|
| 4.4.1 | Signal models: a range [v−25, v+25] clipped to 0..100 on supported cells (implemented on S and S0); affected if the range spans more than one level. v3 contract 29/77 (decisions 23) | Accepted (contract); Yes, pending (common protocol); Open (S vs S and S0) | 2026-11-11 | SPEC 8; PLAN 11.2; OQ Q41(d) |
| 4.4.2 | Guide-based: [s−2, s+2] clipped to the part's **own** scale; a "p" code shifts the floor and keeps the open ceiling; control yes/no never shifted; for both the Report 5 table and the common protocol | Yes, pending | 2026-11-14 | DEC 2026-11-14 "Researcher said yes ... to Q67" |
| 4.4.3 | Worst case: degenerate (it reads only v+25) except on cards where the capability rule can act | Yes, pending (degenerate); Proposed (narrowing) | 2026-11-13; 2026-11-14 | COV 5.2; DEC P-060 |

### 4.5 Wrong value (undetected incorrect evidence)

| # | Rule | Status | Date | Source |
|---|---|---|---|---|
| 4.5.1 | Signal models: point value v+25 (over-reporting) and v−25 (under-reporting), each only if within 0..100, reported separately; affected if the low level differs from baseline. v3 contract 30/134 (decisions 30) | Accepted (contract); Yes, pending (common protocol); Proposed (separate rates) | 2026-11-11 | SPEC 8; PLAN 11.2; DEC P-012 |
| 4.5.2 | Dimension shift: all supported cells of one dimension shifted together, ±25 (signal models) or ±2 on coded cells (guide-based). A cell that cannot move is left unchanged; a test where no cell moves is not run | Yes, pending (definition); Open (edge handling) | 2026-11-11 | DEC P-041 response; PLAN 11.2; OQ Q41(a) |
| 4.5.3 | Guide-based: ±2 points (one step between the guide's anchors 1/3/5/7/9) on each part's own scale; run **only where the full 2-point step fits**, otherwise skipped and counted, never clipped to a half step; control never shifted | Yes, pending | 2026-11-14 | DEC 2026-11-14 "Q67" |
| 4.5.4 | Report 5 wording: under-reporting that lowers the category = false reassurance; over-reporting that raises it = unnecessary escalation; opposite-direction shifts flagged for review | Proposed | 2026-11-14 | R5P 2, 5; DEC P-062 |

### 4.6 Assumed normal to unknown

| # | Rule | Status | Date | Source |
|---|---|---|---|---|
| 4.6.1 | A → M: one A cell at a time; all A cells at once ("Arm 3"); all A cells of one dimension at once (cross-model unit). Privilege only is tested only on A cells in D4 | Yes, pending (common protocol); Proposed (Arm 3 as an arm) | 2026-11-11; 2026-11-13 | PLAN 11.2; DEC P-008, P-041 response; COV 5.2 |
| 4.6.2 | Guide-based has no A code, so the reverse operation is run: U → the factor's Low point (exposure 1, age 1, ownership 1, usage 2) and unknown impact parts to their lowest; one at a time and all at once. The assumed-normal pattern is therefore capped at "partial" in advance, and the guide-based result is descriptive beside it | Accepted (amendment) | 2026-11-11 | PLAN 11.2a |

### 4.7 Unknown-rule swap

| # | Rule | Status | Date | Source |
|---|---|---|---|---|
| 4.7.1 | Pre-declared sensitivity, off by default, appendix only, one sentence in the main report; each model's own rule stays primary; never used to choose anything | Accepted (swap); Yes, pending (form and spec) | 2026-11-11; 2026-11-13 | DEC R-5, P-042 response, P-044 approval; SWAP 1 |
| 4.7.2 | **Run 1, v3 with the guide's rule:** if any of the 13 likelihood-side signals is M or R (partial ranges count), the low likelihood is raised to at least Moderate after aggregation and behaviour escalation, before the matrix (never above the high likelihood). The capability rule reads the unraised level. A, S, S0 and NA never trigger. High side unchanged | Yes, pending | 2026-11-12; 2026-11-13 | SWAP 2; DEC swap rulings A1, A2 |
| 4.7.3 | The swap does not convert A to unknown | Yes, pending | 2026-11-13 | DEC swap ruling A2 (scope) |
| 4.7.4 | **Run 2, guide-based with v3's rule:** an unknown likelihood factor's low value is 0 instead of 3 (identical to the no-floor variant) | Yes, pending | 2026-11-13 | SWAP 3 |
| 4.7.5 | Run 3 (reporting only): v3 with the guide's rule paired with the guide-based likelihood-level floor variant, plus touched-card counts. The pairing proposal and the wording "common unknown rule" are not settled | Yes, pending (run); Proposed (pairing); Open (wording) | 2026-11-13 | DEC "yes run it", P-046; OQ Q46 |
| 4.7.6 | Statuses: weighted average "not applied"; privilege only and v2 not applicable (no likelihood level); worst case no-op (only the low vector is raised) | Yes, pending | 2026-11-13 | COV 5.2; PLAN-A2 B4 |
| 4.7.7 | Swap rows were produced before the flag rule and the row statuses existed; tested status was joined from the coverage run by row key for the pattern tables [fact] | Fact | 2026-11-14 | H-PT "What was done" |

### 4.8 Minimum sufficient evidence (generalised)

| # | Rule | Status | Date | Source |
|---|---|---|---|---|
| 4.8.1 | Per model and arm, eligible cards = the model's own cards with no gap at baseline (counts differ by model and are stated). No all-30 target is added | Yes, pending | 2026-11-13 | DEC P-054 response; COV 6.2 |
| 4.8.2 | Two targets: priority floor (low level at least the baseline level) and exact category (low = high = baseline level). Two rules: evidence only (S, S0, R selectable; A becomes M) and assumption inclusive (A also selectable). M and NA never selectable | Yes, pending | 2026-11-13 | COV 6.1, 6.3 |
| 4.8.3 | Exhaustive search by size; all tied minimum sets kept; supersets not assumed sufficient (capability rule and the guide-based unknown low value break monotonicity) [fact]; "not achievable" cards counted and excluded | Yes, pending | 2026-11-13 | COV 6.1, 6.5 |
| 4.8.4 | Guide-based searched at factor/part level; evidence only and assumption inclusive coincide; companion run with unknown low 0 shown beside; flags follow the flag rule (2.2.9). v2 searched on the 17 signals | Yes, pending | 2026-11-13 | COV 6.3; PLAN-A2 B8 |
| 4.8.5 | v3 Arm 1 must reproduce the existing 16-card result exactly (regression) | Yes, pending | 2026-11-13 | COV 6.3 |
| 4.8.6 | Comparison measure: per unit, essential rate (in every minimum set) and appearance rate (in at least one), each over the eligible, achievable, non-trivial cards on which the unit is selectable; dimension essential if every set has one of its cells. Interval (bootstrap B = 10,000, seed 20261113) only if that count is at least 8. Descriptive only; no "generic" label; raw sizes never compared across models | Yes, pending | 2026-11-13 | DEC P-055 response; COV 6.6; coverage run record |
| 4.8.7 | Under "assumption inclusive", the denominator counts A cells as evidenced (implemented); the researcher's wording says "evidenced". The selection effect (eligible cards always have consequence evidenced) is to be stated; zero-width intervals flagged | Open; Proposed | 2026-11-14 | CR-COV 3.2, 5.5; DEC P-059; OQ Q62 |

### 4.9 Report 5 protocol on all six models

| # | Rule | Status | Date | Source |
|---|---|---|---|---|
| 4.9.1 | Produce the Report 5 summary table for all six models, **beside** the common protocol (which it does not replace). Reverses the earlier "v3-only" decision. Chosen after cross-model outputs existed; **all results exploratory** | Yes, pending | 2026-11-14 | DEC 2026-11-14 "go with recommendation B"; R5P 1 |
| 4.9.2 | **Card set:** all 30 cards under the Arm 1 coding rule (1.9); only evidenced cells are perturbed; the 16 Arm 1 cards with a pre-existing missing or partial cell are reported separately. (The written spec had proposed the 14 complete-evidence cards, with own resolved cards as a side check) | Yes, pending (replaces the proposal's card set) | 2026-11-14 | DEC 2026-11-14 "Confirmed by the researcher"; R5P 3.1; DEC P-062 |
| 4.9.3 | Arm 1 primary, Arm 2 sensitivity | Yes, pending (Arm 1); Proposed (Arm 2 side table) | 2026-11-14 | DEC 2026-11-14 (Q66); R5P 3.2 |
| 4.9.4 | Rows: baseline; missing evidence (category-sensitive = the category envelope spans more than one level; decision changed up/down); degraded (one anchor); incorrect (under and over; false reassurance and unnecessary escalation); MSE priority floor and exact category, evidence only | Yes, pending | 2026-11-14 | DEC 2026-11-14 "go with recommendation B" |
| 4.9.5 | Report 5 reference column (own 18-signal data and own policy): baseline 29/29 (S02 unresolved); missing 94/130; degraded 51/130; incorrect 51/235 (27 false reassurance, 24 unnecessary escalation); priority floor 29/29 achievable, mean 1.90; exact 14/29, mean 2.50. A reference for the protocol, not a comparison | Fact (numbers); Yes, pending (use) | 2026-11-14 | DEC 2026-11-14; R5P 2 |
| 4.9.6 | Steps: 25 points on 0..100 (signal models; for v2 before the crosswalk); guide-based per 4.4.2 and 4.5.3. Privilege only reads D4 (others no-op); worst-case envelope not applicable, degraded degenerate | Yes, pending (guide-based); Proposed (rest) | 2026-11-14 | DEC 2026-11-14 (Q67); R5P 4.3, 4.5 |
| 4.9.7 | Statistics: counts and rates with n; cluster bootstrap 95% interval (10,000 resamples, seed recorded) only where a column has at least 8 cards; zero-width intervals flagged; guide-based counts only; no hypothesis or cross-column tests | Proposed | 2026-11-14 | R5P 3.5 |
| 4.9.8 | Reporting: no cross-model ranking, no "generic" label, no "most contributing dimension", no "validation"; MSE means shown only as a labelled display exception | Proposed; Open (display exception) | 2026-11-14 | R5P 3.6, 4.6; OQ Q69 |
| 4.9.9 | Before the protocol runs, the Arm 1 rule must be written as applied and all 510 cells classified (see 1.10) | Done as a proposal (1.24, 1.25); blocking until the researcher signs off and the critic checks | 2026-11-14 | DEC P-065, P-066, P-067; OQ Q85; ARM2 |
| 4.9.10 | **Amendment: all 30 cards on the recoded (v2) inputs**, Arm 1 primary; every cell reported for all, complete and gap cards (input-defined split shared by the signal models); saved rows not reusable (old inputs); capability rule inside the set (precondition on S04 only after the recode), so worst-case degraded is tested there and worst-case wrong-value equals v3 only on complete cards; tested-row counts, splits and v3 targets to be recomputed; old predictions not carried over; guide-based column on all 30 cards with coded units only, split as the signal models | Proposed | 2026-11-14 | R5P 1a; ARM2 3.3, 3.4 |

### 4.10 Expert-agreement analysis

| # | Rule | Status | Date | Source |
|---|---|---|---|---|
| 4.10.1 | Run on `nhi_calibration_answers_v5.csv` before the researcher's coding was finished and before the three deferred numbers were set | Yes, pending (recorded, not Accepted) | 2026-11-13 | DEC "Researcher response, 2026-11-13 (late)" |
| 4.10.2 | Rows used: submitted rows only; researcher's rows excluded; draft-status rows excluded. Result: 2 qualifying experts, 29 cards with 2 ratings (S24 has 1 and is skipped) [fact] | Yes, pending (rule); Fact (counts) | 2026-11-13 | DEC "Researcher response, 2026-11-13 (late)"; H-EA 2, 3 |
| 4.10.3 | Consensus = median of the ratings given, ties resolve to the **higher** level; NEI rule: if at least one expert rates, use the ratings given; if all say NEI, the card is "undecidable for experts" and is compared with the model's gap output; report how many cards rest on 1 or 2 ratings | Yes, pending | 2026-11-11 | DEC Q31, Q32 responses |
| 4.10.4 | Model ranges compared at their lowest end (primary) and upper end (sensitivity); expert ranges read the same way (implementer reading); the "range = could not decide" reading is a sensitivity; which expert-range reading is primary is not settled | Yes, pending (model lowest end); Open (expert ranges) | 2026-11-11; 2026-11-13 | PLAN 4 item 3; H-EA 8; OQ Q52 |
| 4.10.5 | Statistics: QWK, Gwet AC2, Krippendorff ordinal alpha, Kendall tau-b, Cohen kappa and AC1 for gap vs NEI; scenario-cluster percentile bootstrap, 10,000 resamples, seed 20261113; paired differences with Holm over three pairs (exploratory); full/partial groups under 8 cards descriptive only | Fact (as run); Yes, pending (B, tie rule) | 2026-11-13; 2026-11-14 | expert-agreement run records; H-EA preamble; DEC Q32 response |
| 4.10.6 | Wording: every figure is "agreement with anchored, v3-aggregated responses; exploratory"; never validation; the non-inferiority and structure-adds-value hypotheses are not tested on these data | Proposed (deviation record); applied in run records | 2026-11-13 | DEC P-048; PLAN-A2 A3 |
| 4.10.7 | v2 added with the same rules (primary crosswalk and shared policy, Arm 2; appendix: older-cards coding and native policy; Arm 1 sensitivity) | Yes, pending | 2026-11-14 | DEC 2026-11-14 "yes start both"; PLAN-A2 B12 |
| 4.10.8 | Alignment of the analysis with recorded rulings (one-NEI components use the rating given; component-level gap analysis primary; both range readings) | Proposed | 2026-11-13 | DEC P-050 |

### 4.11 Pattern classes

| # | Rule | Status | Date | Source |
|---|---|---|---|---|
| 4.11.1 | Six pre-declared pattern claims (ordering of dimensions under removal; up vs down; assumed-normal vs removal; all-cards queue effect; removal vs one-step shift; under- vs over-reporting) | Yes, pending | 2026-11-11 | PLAN 11.4 |
| 4.11.2 | **Pre-registered three-model rule:** "generic" needs the claim in the same direction in all three models with a 95% interval excluding 0, an effect at least e (deferred), Holm across the six claims within each model, and the same result on a policy-free outcome; otherwise policy-driven generic, partial (exactly two), model-specific, structural or contradicted | Yes, pending (rule); Open (e deferred) | 2026-11-11 | PLAN 11.4; DEC P-038 response |
| 4.11.3 | **Amended four-model set** (adds v2; researcher overrode the recommendation): generic = all four; partial = two or three, models named; model-specific = one. The three-model classification is shown beside. The additive style counts twice. Swap sentence uses the three applicable models; v2 not applicable | Yes, pending | 2026-11-13 | DEC "Generic-pattern set", Q60 response; PLAN-A2 B7 |
| 4.11.4 | The assumed-normal pattern is capped at "partial"; guide-based excluded from it | Accepted (amendment) | 2026-11-11 | PLAN 11.2a |
| 4.11.5 | "Generic" means robust to aggregation and two coding paths, not to the cards, the 25-point scale, the range construction or the decision policy; the paper must say so wherever it uses the word [opinion] | Yes, pending | 2026-11-11 | PLAN 11.4 "Pre-stated limit" |
| 4.11.6 | As run: card-cluster bootstrap B = 2000, seed 20261114, tested rows only; e, the policy-free check and Holm **not applied**, so a "generic" may be policy-driven. Which rule the paper uses is not settled | Fact (as run); Open | 2026-11-14 | H-PT; pattern run record |

### 4.12 Azure lab (not accepted)

| # | Rule | Status | Date | Source |
|---|---|---|---|---|
| 4.12.1 | Claims limited to: which signals are observable from Azure telemetry per identity type; verification of the evidence pipeline against configured conditions; behaviour under real, correlated missingness. No ground truth for risk, no validation, not held out | Proposed | 2026-11-14 | DEC P-063; LAB 1 |
| 4.12.2 | Lab-card provenance: S/S0 only when the source covered the whole window; R when telemetry sets only a floor; M when the source is absent or too short; NA by the spec; **never A**; "no events" is evidence only when ingestion across the window is shown; declared design inputs coded S "declared" and removed in the telemetry-only view | Proposed | 2026-11-14 | DEC P-064; LAB 7 (E0) |
| 4.12.3 | Order (each committed before the next): independence confirmation; design-intent register; mechanical and structural predictions; frozen extraction rules and pseudonymisation; one read-only snapshot by the researcher; extraction; model runs. Degradation by replay on the snapshot | Proposed | 2026-11-14 | LAB 3, 8 |
| 4.12.4 | Lab cards never pooled with S01-S30 or gap cards; counts only; no intervals; generic-pattern rule not applied; minimal version uses five signal models; no agent connects to Azure | Proposed | 2026-11-14 | LAB 9, 10, 12, 13 |
| 4.12.5 | Twelve blocking or design questions (independence, register, role mismatch, criticality mapping, anchors, data handling, licences, retention, guide-based coding, planted additions, blind coder) | Open | 2026-11-14 | OQ Q73-Q84 |

## 5. Expert reference

| # | Rule | Status | Date | Source |
|---|---|---|---|---|
| 5.1 | Who qualifies: IAM and security practitioners; colleagues of the researcher's employer allowed if from different teams (shared employer reported as a limitation); independence rule concerns employer data, documents, systems and tooling | Yes, pending | 2026-11-11 | DEC P-035 response; PLAN 1.2 |
| 5.2 | Panel target: 3 experts per card. Actual: 2 qualifying experts on 29 cards [fact] | Yes, pending (target); Fact (actual) | 2026-11-11; 2026-11-13 | DEC P-034 response; H-EA 3 |
| 5.3 | Experts rate cold (cards only; no draft, model output or breach tag); no draft-shown arm; overall risk and decision rated directly | Accepted | 2026-11-11 | DEC R-1; PLAN 1.2 |
| 5.4 | **Anchoring caveat [fact]:** the tool pre-filled v3-aligned drafts (88 of 90 cells), experts mostly kept them, and the tool derived overall risk and action from the components with v3's matrix, floor and range logic. Agreement is therefore anchored and partly circular; not validation. Origin of the drafts file is unknown | Fact; Proposed (record as deviation); Open (draft origin) | 2026-11-13 | H-EA 2; DEC P-048; OQ Q50 |
| 5.5 | **Primary reference: qualifying independent experts with equal weight**; the researcher's own rows excluded | Yes, pending ("yes for now") | 2026-11-14 | DEC 2026-11-14 (later) "expert reference weighting" |
| 5.6 | The researcher's own ratings are reported in a **separate column**, never pooled into the reference. (Earlier safeguard: the researcher does not act as an expert rater) | Yes, pending; Accepted (earlier safeguard) | 2026-11-14; 2026-11-11 | DEC 2026-11-14 (later); DEC R-3 |
| 5.7 | Optional side check with the researcher's preferred weighting only if the weights and reason are written down before computing, the reason does not depend on model outputs or on how much a rater changed the drafts, and the paper labels it as chosen after results were seen | Yes, pending (conditions) | 2026-11-14 | DEC 2026-11-14 (later) |
| 5.8 | Deferred numbers: non-inferiority margin, expert-reliability (alpha) threshold. Set after ratings were seen, any result using them is exploratory | Open (deferred) | 2026-11-11 | DEC P-036, P-037 responses; PLAN 2, 3 |
| 5.9 | Rating tool, ethics sign-off and consent are not settled; participant names still appear in some repository documents | Open (blocking further contact) | 2026-11-11; 2026-11-13 | OQ Q4, Q36, Q51 |
| 5.10 | The route to a validation claim is a cold, draft-free expert round with directly rated risk and decision, randomised card order, after the tool and ethics are settled | Proposed | 2026-11-13 | DEC P-049; DEC 2026-11-14 (later) context |
| 5.11 | Full vs partial evidence comparison: allowed wording "the model agrees with experts on partial-evidence cards about as often as on full-evidence cards", with the difference and interval; the causal "removing evidence" claim is future work | Yes, pending | 2026-11-11 | DEC P-039 response; PLAN 7, 11.6 item 3 |

## 6. Disclosures and deviations

| # | Disclosure | Status | Date | Source |
|---|---|---|---|---|
| 6.1 | **Unblinding:** the researcher chose to see model output and run the expert analysis before finishing their own coding and before setting the deferred numbers; sealed expert responses were opened before the plan was committed or tagged and before the tool and ethics were settled | Fact (recorded deviation) | 2026-11-13 | DEC "Researcher response, 2026-11-13 (late)"; DEC P-048 |
| 6.2 | S29 recoded to a partial range after its Report 5 label was known (+1 label agreement in each arm); not evidence of improvement | Fact (disclosed) | 2026-11-11 | DEC P-004 response; PLAN 5.1 |
| 6.3 | Choices made **after first results** were seen (each labelled "added after first results were seen"; earlier results shown beside): relabelling existing no-op rows (rates before and after); the guide-based flag rule (rates before and after, as counts); adding v2 to the generic-pattern set (three-model view beside); the v2 crosswalk and policy; generalised MSE | Yes, pending | 2026-11-13 | PLAN-A2 A, B6, B7, B10, C; CR-COV 4 |
| 6.4 | **Report 5 protocol reversal:** the protocol, first kept as v3-only verification, is extended to all six models after cross-model outputs and summaries were shown to the researcher | Yes, pending; exploratory | 2026-11-14 | DEC 2026-11-14 "go with recommendation B" |
| 6.5 | **All-30-card Arm 1 rule** for the Report 5 table, answering the card-set question differently from the recommendation, made after outputs existed | Yes, pending; exploratory | 2026-11-14 | DEC 2026-11-14 "Confirmed by the researcher" |
| 6.6 | Guide-based step and edge rule settled after outputs existed (it changes the common-protocol guide-based shift rows, which were built with clipping to 0..9) | Yes, pending; exploratory | 2026-11-14 | DEC 2026-11-14 "Q67"; OQ Q41 |
| 6.7 | Expert-reference weighting discussed after outputs existed; equal weighting kept as primary | Yes, pending | 2026-11-14 | DEC 2026-11-14 (later) |
| 6.8 | **Pre-registered vs exploratory.** Written before the corresponding outputs existed, according to their own headers and the decisions log, and approved in session, but never committed or tagged (so the timing rests on file text, not on git): plan sections 0-12, baselines, guide-based model revision 2, rubric (hash-frozen), unknown-rule swap form, gap-card rules. **Exploratory:** anything using the margin, the alpha threshold or e; every comparison with the current expert file; everything in the 13 November amendment where it uses a deferred number; the Report 5 protocol on six models; any later recode | Fact (dates); Yes, pending (labels) | 2026-11-11 to 2026-11-14 | PLAN header, 9, PLAN-A2 A3; R5P 1 |
| 6.9 | **Wording:** "verification" = an implementation agrees with its contract or with another implementation; "validation" only for agreement with an independent reference (cold expert ratings or outcome data); "behaviour" for stress tests on S01-S30 and gap cards | Proposed (rename); Yes, pending (plan wording) | 2026-11-11 | DEC P-006; PLAN 0, 11.1, 12.1, PLAN-A2 C |
| 6.11 | **Recode of signal inputs after an audit, after results existed** (rule 1.24, list 1.25): coder not blind to earlier outputs; rule and every changed cell written before any re-run; old data file kept and hashed; every affected analysis reported before and after; no blind second coder yet. Disclosure text: ARM2 5 | Proposed (text); Yes, pending (re-run and before/after reporting) | 2026-11-14 | DEC 2026-11-14 (Q85 choice); ARM2 0, 5 |
| 6.10 | Sources: method claims rest on standards and peer-reviewed sources; the guide is a practitioner, AI-assisted source; several method citations (Gwet, Krippendorff, Holm, Cohen, Cameron et al., Hubbard and Evans, Morris) are still marked unconfirmed | Fact | 2026-11-11 | PLAN 0, 3, 6; BASE B2 |

## 7. Open items not yet ruled

Questions (from the questions log unless stated):
1. Action-text machine conditions ("no exposure or activity"; "damage unknown") (Q1).
2. Confirmation of the 15 pending Report 5 labels and the facts-changed audit of rewritten cards (Q2, Q3).
3. Rating tool, ethics, consent, and pseudonymising participant names (Q4, Q36, Q51).
4. A held-out card set written outside the design team (Q5).
5. An independent outside coder for v3 signals, guide-based factors and the OWASP mapping (Q20, Q21); whether the researcher's now non-blind coding is reported as such (Q53).
6. Whether worst case should also treat assumed-normal as unknown (Q11, Q45).
7. Whether impact-side unknown handling needs its own study (Q12).
8. Anchor text for credential leakage and the Report 6 anchors (Q14, Q35, Q78).
9. Guide-based variant definitions and the one-band shift sensitivity (Q39, Q40).
10. Shift edge cases other than the guide-based step: unmovable cells, S vs S and S0 (Q41 a, d).
11. Whether criticality is also linked to boundary crossing for guide-based removal (Q42 b).
12. Exact rank keys and tie handling (Q43).
13. Structural facts to list before pattern classification (Q44); the guide-based unknown floor above coded values (Q47).
14. Swap pairing and the phrase "common unknown rule" (Q46).
15. Weighted average cannot reach High: report as structural, add a rank outcome (Q49).
16. Who wrote the drafts file, when and from what (Q50).
17. Primary reading of expert risk ranges (Q52).
18. Common card set and direction for "most contributing dimension" (Q61).
19. MSE denominator under "assumption inclusive" (Q62).
20. Flag rule for flags the card does not set (Q63).
21. Whether queue agreement with the experts' lowest end is meaningful (Q64).
22. Report 5 table: keep the guide-based column; MSE means as a display exception; Report 5 decision-change row; worst-case degraded row; missing-range rule (Q68-Q72).
23. Which written Arm 1 rule governs; S29 partial range; assumed normal where a stated fact sets a floor (Q85-Q87).
24. Azure lab questions (Q73-Q84).
25. The three deferred numbers: non-inferiority margin, expert-alpha threshold, minimum effect size e.
26. Which pattern-class rule the paper uses (plan rule with e, policy-free check and Holm, or the interval rule as run) (H-PT open question).
27. Five implementer readings: worst-case degraded exceptions, the v2 hand case vs the written confidence rule, the v2 exact rank key, the flag rule on set flags only, the MSE denominator (DEC 2026-11-14 "yes start both").

Proposals awaiting a status: baselines and arms for expert comparison (P-001, P-003); impact lookup table (P-005); wording, plan contents, Arm 3, R11 ablation, independent coding, rule ablation, over/under reporting, influence ranking, minimal pairs (P-006 to P-014); expert-data deviations, cold round, alignment (P-048 to P-050); swap driver, pairing, coherence (P-045 to P-047); critic reporting proposals (P-058 to P-061); Report 5 adaptation spec (P-062); Azure lab (P-063, P-064); Arm 1 rule and sensitivity (P-065, P-066). Proposals with a "yes" but no formal status are marked "Yes, pending" in the rows above.

## 8. Rules stated inconsistently between documents (for the researcher)

| # | Inconsistency | Where |
|---|---|---|
| 8.1 | The Arm 1 rule as stated (explicit unknown = missing) does not match the coding: 19 assumed-normal and 2 supported cells quote "not specified" wording; the "Access needed: Not stated" exception is missing from the stated rule. **Resolved on sign-off of 1.24 and 1.25** (rule written with the exception; all 510 cells classified; recode proposed) | DEC 2026-11-14 vs DATA; CR-ARM1; ARM2 |
| 8.2 | **Resolved in part by R5P 1a** (all-30 set, capability-rule consequences, counts marked for recomputation, guide-based application proposed; open: researcher answers). The Report 5 card set: the written spec uses 14 complete-evidence cards and states that the capability rule cannot act and that worst-case degraded is degenerate without exception; under the all-30 rule the capability rule can act (S04, S21, S22, S23 are in the set), so those statements and the tested-row counts (72/72/124; 25/25/46) no longer hold and have not been recomputed. How the all-30 Arm 1 rule applies to the guide-based model (no arms, no A code) is not stated | R5P 3.1, 4.3 vs DEC 2026-11-14 |
| 8.3 | Bootstrap: B = 10,000 fixed for the plan; the pattern tables used B = 2000 (seed 20261114) and omitted e, the policy-free check and Holm | DEC Q32 response; PLAN 6, 11.4 vs H-PT |
| 8.4 | NEI rule: plan sections 3 and 4 still give the strict-majority rule (and say the Q32 deferral is unsettled); the researcher replaced it with the "use the ratings given" rule; the first expert analysis excluded components with one NEI, which departs from that ruling | PLAN 3, 4 vs DEC Q31, Q32 responses; DEC P-050 |
| 8.5 | Guide-based shifts: the implemented common protocol clipped to 0..9 (read and sensitivity could reach 8 or 9, above their own maximum of 7); the 2026-11-14 ruling requires each part's own scale and full steps only. Saved rows predate the ruling. **Resolved as a rule by 2.2.13; the saved rows still need re-running** (they will be re-run on the recoded inputs anyway) | OQ Q41 vs DEC 2026-11-14 (Q67) |
| 8.6 | Full/partial label rule: plan 11.6 still says "DEFERRED"; the rule was frozen with three clarifications | PLAN 11.6 item 3 vs DEC Q33 entries |
| 8.7 | Guide-based primary input: adjudicated independent codes (accepted) vs every run on first-pass AI codes | DEC P-029; GUIDE 1 vs STATE Implementation |
| 8.8 | Model name: accepted "NHIMG-based model" vs "guide-based" in the newer files | DEC R-6 vs R5P, DEC 2026-11-14 |
| 8.9 | The baselines comparison table still says the guide-based model does not use consequence and treats A as known normal (from the withdrawn first revision) | BASE amendment table; DEC P-020 vs DEC P-025, GUIDE revision 2 |
| 8.10 | Researcher as rater: the safeguard says the researcher does not act as an expert rater; the researcher submitted ratings, now handled as a separate column | DEC R-3 vs DEC 2026-11-14 (later) |
| 8.11 | Expert design: plan requires 3 experts, cold, directly rated risk and decision; data have 2 experts, drafts shown, derived risk and action | PLAN 1.2, 1.6 vs H-EA |
| 8.12 | Cells perturbed by the wrong-value family: spec says S or S0, plan says S cells, implementation S and S0 | SPEC 8; PLAN 11.2; OQ Q41(d) |
| 8.13 | Weighted-average rank key: "raw continuous score" without naming the vector vs the implemented high-then-low totals | BASE "Ranking" vs OQ Q43 |
| 8.14 | Worst-case degraded called degenerate "by construction"; it differs on S22 (credential leakage), both arms, through the capability rule | COV 5.2 vs CR-COV 5.1 |
| 8.15 | v2 hand case for low confidence contradicts the written quality rule (the rule was implemented) | COV 9.1 (V2-14) vs CR-COV 5.2 |
| 8.16 | The data file describes A as the "Arm 1 baseline convention", but A is used in both arms (345 cells in Arm 2). **Addressed by 1.24** (A defined for both arms); legend fix requested in the recoded file (ARM2 6) | DATA `provenance_codes` |
| 8.18 | The decisions log records the researcher's choice as "option 2", but in the critic's question option 2 was the rule as practised; the rule text the researcher gave is the critic's option 1. ARM2 follows the text | DEC 2026-11-14 (Q85 choice) vs OQ Q85; ARM2 0 |
| 8.17 | Status columns lag the rulings: several questions are marked OPEN although the researcher answered them (swap rulings, flag rule, shift step, v2 crosswalk and policy, MSE target, pattern set, Report 5 card set and arm); STATE says the Report 5 and Azure files were not created, but both now exist | OQ Q37, Q38, Q41, Q54-Q60, Q65-Q67 vs DEC; STATE Research 2026-11-14 |
