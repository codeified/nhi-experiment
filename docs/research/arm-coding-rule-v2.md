# Coding rule v2 and final recode list

_Research-modeler, 2026-11-14 (final, apply-ready version; written after the researcher's rulings on Q94 to Q113 and
the critic's check of the previous version). Status of the rule and list: **PROPOSED**; only the researcher marks a
decision status. Every edge case has been ruled by the researcher (end of `docs/context/DECISIONS.md`, 2026-11-14),
and this file follows those rulings. This file changes no data, Java, test, result or decision status. No model was
run and no model output was read for this file. Inputs read: `docs/nhi-v3-reference/data/scenarios_v3_signals.json`
(SHA-256 `9bba3e7e4c154cac08d60979b78841ab2bbd824c7fb6be0d1ee0c5328a5632fd`, both arms),
`docs/nhi-v3-reference/data/review_cards.json` (SHA-256
`5cc75a81b023eea152a0bbca3cf98981209b01dc6db0d905412459815e1943aa`), `SPEC_v3.md`, the guide rubric
(`docs/research/nhimg-card-scores.md`), the critic's 2026-11-14 critiques of the Arm 1 coding and of the previous
version of this file, `docs/research/evidence-labels-ai.md`, the decisions log and the assumptions register. Both
hashes equal the ones the critic recorded. All counts in sections 2 and 3 come from a `python3 -I` script that
asserts every old code of the 38 listed cells in both arms before applying the list in memory, also asserts the
codes of 18 named cells that the rule keeps, and checks that the arms differ only in the 17 least-privilege cells
under the exception, before and after. The script is kept in the session scratch area, not in the repository; the
implementer's step 5 (section 6) repeats the checks on the new file._

_**Amended 2026-12-05 (research-modeler; post hoc).** The researcher's behavior-recode rulings of 2026-12-05
(`DECISIONS.md`, "Researcher rulings 2026-12-05" and the later entries through "Q159/P-087 answered, S23 added")
add one exception to this rule: D3.1, D3.2 and D3.3 are coded missing (M) on 11 cards: S02, S03, S05, S08, S17,
S19, S21, S22, S23, S24, S30 (33 cells per arm, all previously A). S14 is excluded. NHIMG-based codes are
unchanged. The rule as worded in the paper: "Behavior signals are missing when the card says that the identity's
use, or the record that would show its use, is unknown or not supplied; wording that no anomaly or misuse is
described, reported or evidenced leaves them assumed normal. Other wording about whether misuse or another event
happened is neither scored nor treated as unknown." "Use" includes access to or retrieval of the credential by
others. These rulings were made after results existed, by a researcher and coders who are not blind. The amended
places are marked "(ruling 2026-12-05, post hoc)": rule (5), T1, T2, label departures (a) and (f), table 2.2a
(S08 D2.3), table 2.3 (E9), section 2.4, sections 3.1 and 3.3, section 7.1 writing rule 5, and section 8. Sections
5 and 6 are kept as the 2026-11-14 record. Data source for the new counts: `docs/nhi-v3-reference/data/
scenarios_v3_signals_v2.json` (SHA-256 `217903af...bd6a`, as recorded in
`results/2026-12-05-behavior-recode-11cards/run.json`). Sources of the edit list: critique
2026-12-05-critique-behavior-recode-10cards.md section 6 (items 88-94) and its 11-card addendum section E._

## Glossary (IDs appear only here)
- **Cell**: one signal on one card in one arm (17 x 30 = 510 per arm).
- Provenance codes (SPEC_v3 section 4): **S** supported value; **S0** supported zero; **A** assumed normal (0 in both
  vectors); **M** missing (0 to 100); **R [lo, hi]** partial range: a stated fact sets the floor, the ceiling stays
  open (written 100, rule R15); **NA** not applicable. **Evidenced cell** = S or S0.
- Signals: D1.1 credential mechanism strength; D1.2 credential validity and renewal; D1.3 sharing and reuse; D2.1
  workload association; D2.2 ownership; D2.3 dormancy; D3.1 volume and rate; D3.2 sequence and tool-use deviation;
  D3.3 network location; D4.1 permission depth; D4.2 boundary crossing; D4.3 least-privilege gap; D5.1 network
  exposure; D5.2 credential leakage; D5.3 federation and trust; D6.1 target criticality; D6.2 asset consequence.
- **Gap card**: a card with at least one M or R cell in the arm. **Complete card**: none.
- **Capability rule** = R11 (if D4.1 and D4.2 are both A or NA and the low likelihood is at least Moderate, the high
  D4.1 becomes 100). **Scope ruling** = SPEC_v3 section 2 "Scope" (misuse wording is neither scored nor coded as
  unknown). **Label clarifications 1, 2 and 3** = the researcher's Q33 clarifications in `DECISIONS.md`
  (2026-11-11), written for the card-level full/partial evidence label.
- Card fields: IW identity and workload; CL credentials and lifecycle; AG access granted; AN access needed; ET
  exposure and trust; OB observed behaviour; BC business consequence; EL evidence limits.
- **Guide rubric rule C5**: "Remarks in 'Evidence limits' about a missing broader inventory do not on their own
  create an Unknown. Only the field that carries the fact ... does" (`nhimg-card-scores.md`, rubric table).
- Record IDs: this file is **P-067** (rule and list) and **P-068** (guide-based correction); the Report 5 protocol
  amendment is **P-069**; the blind second coder was first proposed by the critic as **P-066**. The researcher's
  choice of one rule answers **Q85**. The researcher's rulings used here answer **Q94 to Q113** (`DECISIONS.md`,
  end). Mapping used in the body: question 1 = Q94, 2 = Q95, 3 = Q96, 4 = Q97, 5 = Q98, 6 = Q99, 7 = Q100, 8 = Q101,
  9 = Q102, 10 = Q103, 11 = Q104, 12 = Q105, 13 = Q106, 14 = Q107; "the S16/S20 ruling" = Q108; "the S01/S29
  ruling" = Q109 (option 3) and its follow-on on S29 D4.3; "the one-principle ruling" = the joint answer to Q110,
  Q111 and Q112; Q113 recodes S23 D4.1 to S:50 (critique 2026-11-14, apply-ready, item 1).

Tags: **[evidence-backed]** = card text, data file, spec, decisions log, or arithmetic on them. **[opinion]** = my
judgement.

## 0. Standing (read first)
1. **This is a recode made after an audit and after results existed** [evidence-backed]. Every model had been run on
   S01-S30 with the current codes, and the researcher (the model's designer) has been unblinded since 2026-11-13.
   The coder writing this list (an AI agent) is not blind either: it has read earlier summaries of model
   behaviour. The researcher's rulings on the edge cases were also made after results existed. To limit coder
   dependence, the rulings are written as one governing principle and decision tests derived from it (section 1),
   which a second coder can apply from the card text alone, and each test was applied to all 30 cards in both arms,
   not only to the card that raised it. No output was consulted.
2. **S29 has now been coded three times, and its final values were chosen with its label known** [evidence-backed].
   (i) 2026-11-11: the S29 reissue (R15 partial ranges). (ii) 2026-11-14, ruling on question 2: D4.1 R [25, 100].
   (iii) 2026-11-14, the S01/S29 ruling: D4.1 S:25 (reversing (ii)) and D4.3 S:25, the value set by the principle
   "the lowest level the stated words certainly meet", already used for S23. With these values S29 becomes a
   complete card in both arms. This must be disclosed with the S29 results.
3. **No row differs between the arms** [evidence-backed, script]. The arms differ only in the 17 least-privilege
   cells whose "Access needed" reads "Not stated" (S01, S02, S03, S04, S05, S07, S09, S11, S15, S18, S21, S22, S23,
   S24, S25, S26, S27); the rule leaves them untouched (A in Arm 1, M in Arm 2), and none is on the list. The same
   **38 cells** change in both arms.
4. **Nothing here changes a model, a rule, a parameter or a default.** Only input codes change. Model outputs will
   change, and that has **not been computed**. **33 of the 38 cells change a value the models use** (the low or the
   high bound); only the five swaps between A and S0 leave both bounds at 0 [evidence-backed, script]:
   - **25 cells raise a bound**: 20 cells whose high value rises from 0 to 100 (19 A to M, S22 D1.1 S0 to M); three
     supported cells whose high value rises to 100 (S09 D1.2, S13 D4.1, S13 D4.3); S23 D4.1 (0/0 to 50/50, the
     Q113 ruling); S06 D2.2 (0 to 50).
   - **8 cells lower a bound**: S19 D6.1 and S02, S08, S15, S20 D6.2 (high 100 to 0); S21 D6.1 (high 100 to 25);
     S29 D4.3 (high 100 to 25); S16 D6.2 (25 to 0).

## 1. The rule (text for the paper) and decision tests

### 1.1 Rule text
> **Signal coding rule (version 2).** Each of the 17 signals on each card is coded from the card text alone, by the
> same rule for every signal.
>
> **Governing principle.** *An explicit-unknown phrase opens only the signal whose subject it names; it does not
> open neighbouring signals. Wording about an event is not an unknown.*
>
> (1) If the card states a fact that fixes the signal's value, the signal is coded as supported, at that value. If
> the card states the value and adds only that nothing further is stated or evidenced (for example, "no broader
> inventory of identity permissions", "no evidence of ... broader privileges"), the signal is supported at the
> stated value.
> (2) If the card explicitly says that the fact a signal scores is unknown or not stated, that signal is coded as
> missing. If another stated fact already establishes a minimum level, the signal is coded as a partial range from
> that level upward, with an open ceiling.
> (3) If the card does not mention the fact, the signal is coded as assumed normal (scored 0).
> (4) The only exception is the least-privilege gap when the card's "Access needed" field reads "Not stated". This
> signal follows the experiment arm: assumed normal in Arm 1, missing in Arm 2.
> (5) Wording about whether misuse, an attack or any other event happened is neither scored nor coded as unknown,
> because suspected misuse is an incident and outside the model's scope. This includes "no evidence of [a harmful
> event] is supplied" and statements that a record of activity (such as an access log) is not supplied: both mean
> that no such event is reported.
> _Exception (ruling 2026-12-05, post hoc): behaviour signals (D3.1-D3.3) are missing when the card says that the
> identity's use, or the record that would show its use, is unknown or not supplied; wording that no anomaly or
> misuse is described, reported or evidenced leaves them assumed normal. Other wording about whether misuse or
> another event happened is neither scored nor treated as unknown. "Use" includes access to or retrieval of the
> credential by others. The "record of activity" sentence of rule (5) above is superseded by this exception._
> (6) A statement that no current owner is specified or identified is read as stating that the identity has no
> owner (the orphaned condition), which is a fact.
> (7) Not-applicable signals follow the specification.

### 1.2 Decision tests a second coder can apply
Apply the tests in order to every cell. T1 to T3 apply the governing principle (is it an unknown, about what, and
which signal's subject); T4 and T5 decide whether a stated value stands or becomes a range; T6 to T8 cover cells
with no unknown wording. The earlier word test for "inventory" (former T1b) is **removed**: inventory remarks are
now handled by T3 (which signal they name) and T4b (nothing further beyond a stated value).

**T1. Is there explicit-unknown wording?** These sentence forms count:
- "[the / its] X is (or are) not specified / stated / described / supplied / provided / detailed / enumerated /
  itemized / further specified / further detailed / fully described";
- "X is (or are) unknown"; "X remain(s) unavailable"; "X remain(s) to be verified";
- "the record does not establish whether X";
- "with no stated X"; "with no X details provided"; "supplies no X"; "No X is specified / identified / provided /
  stated / supplied"; "No evidence of X is supplied / provided";
- "X, if any, ..." (the card does not say whether X exists).

These forms do **not** count. They are observations, and the cell is coded by T6 or T7:
- "No X is described / reported / observed / established" and "No X is stated to have occurred";
- "does not establish that [an event happened]" and "[an event] has not been verified";
- "has no X", "there is no X", "X does not apply", "not X" (stated facts, label clarification 2).

_Exception (ruling 2026-12-05, post hoc): "does not establish that [an event happened]" counts as use unknown when
the event is the identity's use or access to or retrieval of its credential by others (S23, "does not establish
that an external actor successfully retrieved the secret"); D3.1-D3.3 are then missing (T2). "[An event] has not
been verified" about whether an operation ran stays an observation (S14)._

**T2. Does the phrase name a condition a signal scores?** Classify X; when one sentence lists several items, classify
each separately.
- **An event** (misuse, use by others, usage of a permission, retrieval, download, publication, execution, key
  export, modification, an attack outcome, an incident): **not an unknown** (governing principle; rule (5); scope
  ruling; label clarification 1). No cell. Exception (ruling 2026-12-05, post hoc): when the card says the
  identity's use, or the record that would show its use, is unknown or not supplied, D3.1-D3.3 are missing. "Use"
  includes access to or retrieval of the credential by others. Wording that no anomaly or misuse is described,
  reported or evidenced leaves them assumed normal; other event wording still codes no cell.
- **A record whose role on the card is to show events** (access logs, transaction logs, key access history,
  observed assumption events): when the card says such a record is not supplied, D3.1-D3.3 are missing (ruling
  2026-12-05, post hoc; this supersedes the question 7 reading that no misuse is reported and no signal opens); the
  record opens no lifecycle signal. Dormancy (D2.3) in particular is coded from what the card states about
  activity (for example S08 OB, "No post-contract authentication activity is described"), not from whether a log is
  supplied.
- **A fact no signal scores** (penetration tests, safeguards and controls, change approvals, recovery plans): no
  cell. (Restoration arrangements are not in this list: on S10 recovery is fixed by BC under T4a, section 2.4.)
- **The owner**: rule (6). "No current owner is specified / identified" states the orphaned condition; D2.2 is
  **S:50** (the value the researcher ruled, and the value the data already give S08; the D2.2 anchor texts are not
  in the repository). This applies to the owner only, not to other items in the same sentence.
- **A condition a signal scores**: go to T3.

**T3. Which signal's subject does it name? Open that signal only.** Map X to the signal whose definition names it.
A neighbouring signal is never opened because the two are related (governing principle). Mappings used:
- "credential mechanism", "authentication mechanism / method", "how it authenticates": **D1.1 only**;
- "rotation", "validity period": **D1.2**;
- "credential configuration", "credential and rotation details", "authentication and rotation specifics": **D1.1
  and D1.2** (the phrase names both; "configuration" covers the credential's lifetime, question 11);
- "permissions", "access scope", "secret scope", "privileges", permissions "not enumerated": **D4.1**. Also
  **D4.3** when the need is stated, because D4.3 is defined as the grant compared with the need (SPEC_v3 section 2),
  so the grant is part of D4.3's own subject, not a neighbour's;
- the internal network route between two environments: **D4.2** (boundary crossing) [opinion: D5.1, network
  exposure, is read as exposure to outside networks, so an internal route is not its subject];
- "external exposure" of the credential, "whether the secret value appeared in logs": **D5.2**;
- "business tier", "criticality", "asset-criticality details", "resources reachable / covered / itemized", an
  "asset inventory" or "resource inventory" (which resources or assets are affected): **D6.1 only**;
- "contents", "data classification", "what the API holds", "other copies": **D6.2 only**;
- "downstream impact": **D6.1 and D6.2** (impact names both consequence signals; S05).

**T4. Does the phrase leave the stated value open?** If a field already states the signal's value, the phrase does
not open it in two cases:
- **T4a. Fixed by other facts.** Other stated facts fix the value whatever X turns out to be. Example: "No ...
  replacement workload ... is specified" on a card whose AN says "None. The workload it served no longer exists"
  leaves the workload association fixed.
- **T4b. Nothing further beyond a stated value.** A field states the value, and the phrase says only that nothing
  beyond it is stated or evidenced: "no broader ...", "no evidence of ... broader ...", "no exact ...". The signal is
  **supported at the stated value** (rule (1)). Applied: S01 D4.1 and S29 D4.1 (the grant in AG; the S01/S29
  ruling), S16 D6.1 (Tier-1 in BC; "affected subscription asset inventory"), S28 D6.2 (payment-card data under PCI
  obligations in BC; "exact volume of accessible PAN records": the D6.2 anchor at 75 is met by the class of data,
  whatever the volume).
- **T4b limit (0-anchor facts).** The stated value must meet an anchor above 0. A stated fact that meets only the 0
  anchor is not a "stated value" for T4b; T5's last sentence applies and the cell is M. Example: S19 CL "The
  role-assumption credential mechanism is not further specified": role assumption meets only the 0 anchor, so D1.1
  is M (row 12). The same reading gives M on S21 D4.1 (row 13) and on S05, S07 and S26 D4.1 (unchanged).
  ("No duration of ..." on S16 is handled by T4a, section 2.4, not by T4b.)
- **Contrast (the value is open):** the phrase says the **extent of the stated item itself** is unknown: "its
  maximum allowed secret scope is not specified" (S13), "Remaining validity period ... not specified" (S09). Go to
  T5.

**T5. Stated floor.** A stated fact sets a floor at level v if, on its own, it meets the signal's anchor at v. Most
anchor texts are not in the repository (SPEC_v3 section 2 gives only D4.1 at 50 and D6.2 at 75; the least-privilege
classes C0 to C4 are in section 2). Where no anchor text exists, use the level the existing data give the same kind
of stated fact on other cards, and name that card. The cell becomes R [v, 100]. If the only stated fact meets just
the 0 anchor (for example "the credential grants database access", with no actions named), there is no floor, and
the cell is M.

**T6. When a stated fact contradicts assumed normal.** A is allowed only in two cases: (a) the card does not mention
the fact, or (b) the card mentions it only in a way consistent with the 0 state (it describes normal operation, or
says "No X is described"). If a stated fact meets an anchor above 0, the cell is S when the fact fixes the value and
R when the value is still open. A fact is scored once, in the signal whose definition fits it best. Root causes are
not scored (rule R3).

**T7. When a value is supported.** S needs a card sentence that states the value, or a fact that meets an anchor
(the S16/S20 ruling: a supported asset consequence needs a sentence about the asset or its data, not only about the
scope that hosts it). Where several values fit the stated words, use **the lowest level the stated words certainly
meet** (S23 D4.1, S:50, the Q113 ruling; S29 D4.3, S:25). With no explicit-unknown phrase naming the signal, the
result is a point value, not a floor (rule (2) creates R only after an explicit unknown). **S0** needs an explicit statement that the risky condition is absent. Examples:
"has no", "(verified)", "nonsensitive", "short-lived", "managed identity", "system-assigned", "holds no production
data". Handled as follows (ruled as a block, question 6):
- **S0 with no such statement**: becomes A.
- **A with such a statement**: becomes S0.
- **A where the card only describes normal operation** (for example "an active application uses the identity"):
  stays A, and this is disclosed in the paper (section 2.5).

**T8. Least-privilege exception.** Rule (4) applies only when the AN field reads "Not stated". It still applies when
the card adds wording about exceptions (S26: "Not stated. No authorized-use exception is identified"). When the need
**is** stated, the least-privilege cell follows T1 to T7 like any other signal.

### 1.3 Relation to the researcher's label clarifications (text for the paper)
[evidence-backed for the quotes, cards and counts; the explanation of why the instruments differ is opinion]
> The card-level evidence label (full or partial record; label clarifications 1 to 3, 2026-11-11) and the signal
> coding rule answer different questions. The label asks whether the card's Evidence limits field leaves something
> unsupplied. Clarification 2 treats "not specified / not identified / not provided" about an identity fact as "not
> supplied" and names "owner" and "access log" as examples; clarification 3 adds missing facts about what the
> identity can affect. The coding rule asks whether a condition the model scores is unknown, reads every field, and
> opens only the signal the phrase names. The coding rule departs from the label readings on these cards:
> (a) **Activity records** (S03 key access history, S08 access log, S19 observed assumption events, S21 access
> logs, S30 transaction logs): the record's role is to show whether misuse happened, so under the scope ruling and
> clarification 1 it codes no signal. _Superseded (ruling 2026-12-05, post hoc): the unsupplied record now makes
> D3.1-D3.3 missing on these five cards, so on them the coding no longer departs from the label._
> (b) **Owner** (S06, S08): "no current owner is specified / identified" is read as stating the orphaned condition
> (ownership supported at 50).
> (c) **Nothing further beyond a stated value** (S01 "broader inventory of identity permissions"; S16 "affected
> subscription asset inventory"; S20 "cluster resource inventory"; S28 "exact volume of accessible PAN records"): the
> labels count these as unsupplied facts (the S20 note cites clarifications 2 and 3; the S28 note cites
> clarification 3; the S16 note cites none), while the coding rule opens no signal (S01, S16, S28) or only the
> signal already open (S20, criticality).
> (d) **Facts fixed by other fields** (S10 "No new workload assignment, restoration arrangement ... is specified"):
> a label gap; the coding rule fixes workload association and recovery from the access-needed and consequence
> fields.
> (e) **Facts no signal scores** (S30 "existing safeguards, change approvals"): a label gap; no signal to code.
> (f) **Usage** (S17 "Actual usage of the elevated permissions is not specified"): the label reads usage as an
> unsupplied fact (PARTIAL, marked ambiguous); since 2026-12-05 the coding rule also reads it as use unknown
> (D3.1-D3.3 missing; ruling 2026-12-05, post hoc).
> (g) **Unknowns outside Evidence limits**: the label reads only Evidence limits, so cards whose unknown wording is
> in another field are labelled FULL but are gap cards in the coding (S11, S12, S13, S14, S15, S23, S25).
> One earlier departure is now closed: S29 ("No evidence of ... broader privileges is supplied") is labelled FULL,
> and after the researcher's S01/S29 ruling the coding also reads it as no unknown (S29 is a complete card). The
> S01 and S29 sentences are coded the same way; the labels read them differently (S01 PARTIAL, S29 FULL).
> Cross-tabulation, Arm 1, AI labels version 3 (the researcher's own labels are not yet done): FULL and complete 3
> (S18, S24, S29); FULL and gap 7 (list (g)); PARTIAL and complete 4 (S01, S03, S06, S10; departures (a) to (d));
> PARTIAL and gap 16. The evidence labels were frozen on 2026-11-11 and are **not changed**; the differences are
> reported, not reconciled by recoding either side. Agreement between the labels and the coded gap status should be
> read with this in mind.
>
> _Updated cross-tabulation (ruling 2026-12-05, post hoc; Arm 1, same labels): S03 and S24 become gap cards, so
> FULL and complete 2 (S18, S29); FULL and gap 8 (list (g) plus S24); PARTIAL and complete 3 (S01, S06, S10;
> departures (b) to (d)); PARTIAL and gap 17. Counts from `scenarios_v3_signals_v2.json` and
> `evidence-labels-ai.md` [evidence-backed]._

## 2. Census of all 510 cells per arm, and the final recode list

### 2.1 Method [evidence-backed]
- I read every card in full and checked all 17 codes against T1 to T8, in both arms. Every explicit-unknown phrase
  on every card is classified in section 2.4. The critic's independent scan of 109 sentences found none missing
  from that section.
- Wording searches across all 30 cards for the forms the rulings govern: "inventor" (S01, S16, S20); owner terms
  (owner as a person or team: S06, S08 only; "Owner role" on S16 and S25 is a permission); "no evidence of" and
  "does not establish" (S02, S03, S07, S12, S18, S23, S24, S28, S29); "resources", "criticality", "itemized",
  "enumerated" in BC and AG (S02, S07, S08, S11, S15, S20).
- Cross-checks: the critic's census and its verdicts on the previous version; the AI card-level evidence labels
  (`docs/research/evidence-labels-ai.md`, version 3).
- Arm 2 was checked separately. It equals Arm 1 except for the 17 least-privilege cells under the exception.

### 2.2 Final list: every cell whose code changes (identical in Arm 1 and Arm 2)
Every row applies to both arms; old codes are the same in both arms for these cells (asserted by the script).

**Group 1. Explicit unknown becomes missing or a partial range (23 cells), plus row 20 (a stated privilege class
coded at its lowest level; kept here so that row numbers are unchanged)**

| # | Card | Signal | Old | New | Card text (field) | Reason |
|---|---|---|---|---|---|---|
| 1 | S04 | D1.2 | A | M | "Warehouse contents, credential rotation history, and external exposure are not specified." (EL) | T1, T3: rotation. No stated floor ("static" describes the mechanism; question 11) |
| 2 | S04 | D5.2 | A | M | same sentence, "external exposure" | T1. D5.2 rather than D5.1 by T3 (question 11) |
| 3 | S11 | D1.1 | A | M | "its credential mechanism and rotation are not described." (CL) | T1, T3 |
| 4 | S11 | D1.2 | A | M | same sentence | T1, T3 |
| 5 | S12 | D1.1 | A | M | "The service identity authentication mechanism is not described." (CL) | T1, T3 (mechanism only, so D1.2 stays A) |
| 6 | S14 | D1.1 | A | M | "its credential mechanism is not specified." (CL) | T1, T3 |
| 7 | S15 | D1.1 | A | M | "The exact authentication mechanism of the microservice is not specified." (CL) | T1. "internal infrastructure token" (AG) names no type, so no floor |
| 8 | S16 | D1.1 | A | M | "Credential and rotation details are not specified." (CL) | T1, T3 |
| 9 | S16 | D1.2 | A | M | same sentence | T1, T3 |
| 10 | S17 | D1.1 | A | M | "Application credential configuration is not specified." (CL) | T1, T3 |
| 11 | S17 | D1.2 | A | M | same sentence | T3: "configuration" covers the credential's lifetime (question 11) |
| 12 | S19 | D1.1 | A | M | "The role-assumption credential mechanism is not further specified." (CL) | T1. Role assumption is a strong mechanism, so no floor above 0 |
| 13 | S21 | D4.1 | A | M | "specific database permissions are not detailed" (AG); "downstream permissions are not supplied" (EL) | T1 on the AG field. "grants database access" meets only the 0 anchor (T5), as on S07 and S26, which are M |
| 14 | S22 | D4.1 | A | M | "The API permissions the tokens carry are not stated." (AG); "Token permissions ... are unknown." (EL) | T1 |
| 15 | S25 | D1.1 | A | M | "The credential mechanism is not supplied." (CL) | T1 |
| 16 | S27 | D1.1 | A | M | "Authentication and rotation specifics are not provided." (CL) | T1, T3 |
| 17 | S27 | D1.2 | A | M | same sentence | T1, T3 |
| 18 | S28 | D1.1 | A | M | "The identity authentication method is not supplied." (CL) | T1 |
| 19 | S30 | D1.1 | A | M | "Its credential mechanism is not specified." (CL) | T1 |
| 20 | S23 | D4.1 | A | S:50 | "can run in main-repository workflow context with access to high-privilege deployment secrets" (AG); the only unknown phrase, "the target environment and data classes are not further detailed" (BC), names D6.1 and D6.2 (T3) | T6, T7: deployment secrets modify a deployment target, so 50 is the lowest level the stated words certainly meet; no unknown phrase names permissions, so rule (2) gives no range and the value is a point. Ruled (Q113, replacing the question 9 ruling R [50, 100]) |
| 21 | S09 | D1.2 | S:50 | R [50, 100] | "The certificate-renewal process failed." (CL); "Remaining validity period ... not specified." (EL) | T4 contrast, T5: renewal failure is the floor; the remaining validity is the stated item's own extent (S02, ten-year expiry, is 75) |
| 22 | S13 | D4.1 | S:25 | R [25, 100] | "The identity can perform Key Vault secret lookups; its maximum allowed secret scope is not specified." (AG) | T4 contrast, T5 floor: secret lookups |
| 23 | S13 | D4.3 | S:25 | R [25, 100] | same sentence; need stated: "Three database connection strings, read once at container startup." (AN) | T3: the grant is part of D4.3's subject. Floor 25 (question 10). S13 is the only card with D4.1 open and the need stated |
| 24 | S22 | D1.1 | S0 | M | "How the service principal itself authenticates is not described." (CL) | T1. The one-hour tokens fix D1.2, not the principal's own mechanism; D1.2 stays S0 (question 11) |

**Group 2. Owner statement coded as a fact (1 cell; rule (6), T2)**

| # | Card | Signal | Old | New | Card text (field) | Reason |
|---|---|---|---|---|---|---|
| 25 | S06 | D2.2 | A | S:50 | "No current owner, replacement workload, or observed misuse is specified." (EL) | Rule (6): the orphaned condition is stated; A is not allowed against a stated fact above 0 (T6). "replacement workload" is fixed by AN (T4a); "observed misuse" is an event (T2) |

**Group 3. Missing or partial range with no unknown wording that names the signal (6 cells; governing principle)**

| # | Card | Signal | Old | New | Card text (field) | Reason |
|---|---|---|---|---|---|---|
| 26 | S19 | D6.1 | M | A | "The stated authorization target is a single bucket." (BC). The only unknown wording, "The bucket data classification ... [is] not supplied", names data sensitivity (D6.2) | T3: no phrase names criticality; no stated criticality fact (T6), so rule (3). Ruled (question 5) |
| 27 | S21 | D6.1 | R [25, 100] | S:25 | "The target is a production database." (BC). "Access logs, database contents, and downstream permissions are not supplied" (EL) names an event record, D6.2 and D4.1 | The stated fact fixes the level the data already gave as its floor (25); rule (1). Ruled (question 5) |
| 28 | S20 | D6.2 | M | A | "No additional controls or cluster resource inventory is provided." (EL); BC: "The permissions apply cluster-wide; the cluster business tier is not specified" | T3: "cluster resource inventory" and "business tier" name criticality (D6.1, stays M); "additional controls" is unscored (T2). No phrase names asset or data content, so rule (3). Ruled (the S16/S20 ruling) |
| 29 | S02 | D6.2 | M | A | "The resources reachable with this identity are not specified." (BC). The only other unknown, "Log-content verification and effective reader authorization for the secret value remain unavailable" (EL), is D5.2 (stays M) | T3: "resources reachable" names D6.1 only (stays M). Ruled (the one-principle ruling) |
| 30 | S08 | D6.2 | M | A | "The cloud resources covered by Contributor permissions are not itemized." (BC) | T3: "resources covered" names D6.1 only (stays M). Ruled (the one-principle ruling) |
| 31 | S15 | D6.2 | M | A | "The token is associated with internal infrastructure, with no asset-criticality details provided." (BC) | T3: "asset-criticality" names D6.1 only (stays M); nothing on the card concerns content. Ruled (the one-principle ruling) |

**Group 4. Supported-value test and the S29 reading (2 cells)**

| # | Card | Signal | Old | New | Card text (field) | Reason |
|---|---|---|---|---|---|---|
| 32 | S16 | D6.2 | S:25 | A | BC: "The permission applies across the root subscription, which hosts Tier-1 shared services" (scored as criticality, D6.1 S:75). EL: "No duration of retained rights or affected subscription asset inventory is stated." | T7: no sentence states asset or data content, so the S:25 had no basis; the inventory remark names D6.1 (T3), which is stated (T4b). Rule (3). **The one supported value removed (25 to 0).** Ruled (the S16/S20 ruling) |
| 33 | S29 | D4.3 | R [25, 100] | S:25 | AG: "The service account can inspect assigned key metadata and invoke specified resource-scoped cryptographic operations." AN: "Reading configuration strings stored in the shared key vault." EL: "No evidence of uncontrolled key export or broader privileges is supplied." | D4.1 stays S:25 (T4b; the S01/S29 ruling). With grant and need both stated, D4.3 is a point value: 25, the lowest level the stated words certainly meet (T7). "key export" is an event (T2). **Chosen with S29's label known; S29's third coding** (section 0.2). Ruled (the S01/S29 ruling and its follow-on) |

**Group 5. Supported-zero test (5 cells; value 0 in every case, only the code changes; ruled as a block, question 6)**

| # | Card | Signal | Old | New | Card text (field) | Reason |
|---|---|---|---|---|---|---|
| 34 | S01 | D4.2 | S0 | A | No sentence addresses boundary crossing. AG names "one non-production Key Vault", but the application's own environment is not stated | T7: no explicit absence statement; rule (3) |
| 35 | S01 | D5.3 | S0 | A | No sentence addresses federation or trust | T7, rule (3) |
| 36 | S25 | D4.2 | S0 | A | "No separate cross-tenant or cross-lifecycle boundary is described." (ET) | T1 form "No X is described" = observation, coded A elsewhere (for example S11 D5) |
| 37 | S24 | D4.2 | A | S0 | "The identity has no role assignments, trust relationships or network routes into production (verified)." (AG) | T7: explicit, verified absence of boundary crossing |
| 38 | S24 | D5.3 | A | S0 | same sentence, "no ... trust relationships" | T7 |

### 2.2a Cells checked and kept (no change; the script asserts each kept code)
| Card | Signal | Code kept | Earlier proposal or question | Why kept |
|---|---|---|---|---|
| S01 | D4.1 | S:25 | First proposal R [25, 100] | T4b: AG states the grant; "no ... broader inventory of identity permissions" adds nothing beyond it. Ruled (question 3; the S01/S29 ruling) |
| S29 | D4.1 | S:25 | R [25, 100] in the previous (34-cell) list, from the question 2 ruling | T4b: AG states the grant; "No evidence of ... broader privileges is supplied" is read the same way as S01. **The S01/S29 ruling reverses the question 2 ruling** |
| S08 | D2.2 | S:50 | First proposal R [50, 100] | Rule (6). Ruled (question 4) |
| S28 | D6.2 | S:75 | Critic: R [75, 100] under the old T1c | T4b: the D6.2 anchor at 75 is met by the stated class of data; "exact volume" adds nothing that moves it. Ruled (the one-principle ruling) |
| S26 | D4.2 S:50; D5.1 A | as coded | Critic: no written test | T3: the internal route names boundary crossing (D4.2); T4a: AG states the production authorization ("allows access to a production database") and IW places the workload in staging ("runs in the staging environment"); together they fix D4.2 at 50 whatever the route. D5.1 is not the route's subject [opinion]. Ruled (the one-principle ruling) |
| S17 | D6.2 | S:50 | Critic: test under the S16/S20 reasoning | BC names the asset: "the authoritative corporate production directory used by downstream authentication services". Ruled unchanged (the one-principle ruling). That a named asset meets T7 while S16's "root subscription, which hosts Tier-1 shared services" does not is my reading of the ruling [opinion] |
| S18 | D6.2 | S:25 | As S17 | BC names the asset: "The forest-root directory is the production enterprise authentication control plane". Ruled unchanged, as S17 [same opinion] |
| S08 | D2.3 | A | Critic: second-coder risk ("access log") | T2: an event record opens no lifecycle signal; OB "No post-contract authentication activity is described" is an observation form (T6 (b)). (The same record makes D3.1-D3.3 missing since 2026-12-05; ruling 2026-12-05, post hoc. D2.3 stays A.) |
| S03 | D5.2 | S:50 | Question 8 | T2: "external publication" is an event. Ruled (question 8) |

### 2.3 Rulings on the edge cases (all decided by the researcher, 2026-11-14)
| Edge | Cell(s) | Researcher's ruling | Same as my proposal? | Written test applied to every card |
|---|---|---|---|---|
| E1 | S29 D4.1, D4.3 | First (question 2): D4.1 R [25, 100], D4.3 R [25, 100]. **Final (the S01/S29 ruling): D4.1 S:25, D4.3 S:25** | No (final) | T4b, T7 lowest-level principle |
| E2 | S01 D4.1 | S:25 (question 3; confirmed by the S01/S29 ruling) | No | T4b; also S16 D6.1 and S28 D6.2 |
| E3 | S06, S08 D2.2 | Both S:50 (question 4) | No | Rule (6): no other card has owner wording |
| E4 | S23 D4.1 | First (question 9): R [50, 100]. **Final (Q113): S:50**, because no unknown phrase on S23 names permissions | Yes (first); final raised by the critic | T7 lowest level, rule (2) |
| E5 | S13 D4.3 | R [25, 100] (question 10) | Yes | T3 (grant is D4.3's subject) |
| E6 | S19, S21 D6.1 | M to A; R to S:25 (question 5) | Yes | Governing principle, T3 |
| E7, E8, E11-E14 | S17 D1.2; S22 D1.1/D1.2; S28 D6.2; S04 D5.2 vs D5.1; S04 D1.2; S26 network route | As proposed (question 11); S28 and S26 given written tests by the one-principle ruling | Yes | T3, T4a, T4b |
| E9 | Activity records (S03, S08, S19, S21, S30) | D3.1-D3.3 missing (ruling 2026-12-05, post hoc; question 7 superseded) | Yes | T2 |
| E10 | S03 D5.2 | No change (question 8) | Yes | T2 (event) |
| E15 | Five A/S0 cells | As proposed (question 6) | Yes | T7 |
| E16 | S16 D6.2, S20 D6.2 | Both A (the S16/S20 ruling) | Yes (S20); I asked the question (S16) | T7, T3 |
| E17 | S02, S08, S15 D6.2 | M to A (the one-principle ruling) | Raised by the critic | Governing principle, T3 |
| E18 | S17, S18 D6.2 | Unchanged (the one-principle ruling) | Raised by the critic | T7 (asset named) [opinion on the reason] |

### 2.4 Explicit-unknown and related wording that changes no cell
[evidence-backed for the quotes; the classification is by the named test]
_Since the 2026-12-05 rulings (post hoc), the wording on 11 of these cards changes cells: D3.1-D3.3 are missing on
S02, S03, S05, S08, S17, S19, S21, S22, S23, S24 and S30 (annotated below). The other classifications stand._
- **S01**: "no independent penetration-test result" (no signal scores it, T2); "or broader inventory of identity
  permissions" (T4b; D4.1 stays S:25).
- **S02**: "or was accessed by an unauthorized reader" (event, T2; access by others is use stated unknown). **D3.1-D3.3 missing (ruling 2026-12-05, post hoc).** "whether the actual secret value appeared in
  logs" is a condition: D5.2 stays M (unchanged). "resources reachable ... not specified": D6.1 stays M; D6.2 is row
  29.
- **S03**: "No evidence of external publication, key access history, or incident is supplied." Publication and
  incident are events; key access history is an event record (T2), not supplied. **D3.1-D3.3 missing (ruling 2026-12-05, post hoc).**
- **S05**: "Actual downloads, external retrieval of the key" (events; retrieval by others is use stated unknown). **D3.1-D3.3 missing (ruling 2026-12-05, post hoc).** "API-specific downstream impact" opens D6.1
  (R, stated floor) and D6.2 (M) (T3); both unchanged.
- **S06**: "replacement workload" (fixed by AN, T4a); "observed misuse" (event). Owner: row 25.
- **S07**: "No evidence of credential misuse or database contents is provided." Misuse is an event (T2). "database
  contents" names D6.2, which is already M and is also marked unknown in AG ("its data and permission scope are not
  described"). "no stated business-criticality classification" (BC) names D6.1 (already M). No change.
- **S08**: "No current owner" (rule (6); already S:50); "access log" (T2; D2.3 stays A; **D3.1-D3.3 missing (ruling 2026-12-05, post hoc)**); "authorized exception" (the
  least-privilege cell is NA, need "None"). "resources covered ... not itemized" names D6.1 (stays M); D6.2 is row
  30.
- **S09**: "renewal recovery plan" (no signal scores it).
- **S10**: "No new workload assignment" (fixed by AN, T4a); "restoration arrangement" (recovery fixed by BC, T4a);
  "additional activity" (event; activity also fixed by OB).
- **S11**: "Downstream API permissions are not enumerated" (AG): D4.1 stays M (T3; AG states no value).
- **S12**: "does not establish persistence, a continuing attacker session, or external distribution" (events). No change under the 2026-12-05 ruling: the activity is observed and coded (D3.2 S:50), so only its continuation is open, not whether it happened.
- **S14**: "has not been verified" (event). Stays assumed normal under the 2026-12-05 ruling: "Execution of the defective cleanup operation ... has not been verified" is about whether a destructive operation ran, not about use of or access to the identity.
- **S15**: "the token permissions are not enumerated" (AG): D4.1 stays M. "no asset-criticality details provided":
  D6.1 stays M; D6.2 is row 31.
- **S16**: "No duration of retained rights" (the least-privilege value 100 is fixed by the Owner role and the ended
  activity, T4a); "affected subscription asset inventory" (names D6.1, which is stated, T4b; D6.2 is row 32).
- **S17**: "Actual usage of the elevated permissions is not specified" (the need is stated; read as use unknown since 2026-12-05, no longer as an unscored event). **D3.1-D3.3 missing (ruling 2026-12-05, post hoc).**
- **S18**: "No evidence of successful malicious code execution or credential theft is supplied" (events).
- **S19**: "observed assumption events" (T2, record not supplied). **D3.1-D3.3 missing (ruling 2026-12-05, post hoc).** "bucket data classification ... not supplied" opens D6.2 (unchanged).
- **S20**: "No additional controls" (unscored); "cluster resource inventory" and "business tier is not specified"
  (D6.1, stays M); D6.2 is row 28.
- **S21**: "Access logs" (T2, record not supplied). **D3.1-D3.3 missing (ruling 2026-12-05, post hoc).**
- **S22**: "whether anyone has reused a logged token" (use stated unknown). **D3.1-D3.3 missing (ruling 2026-12-05, post hoc).**
- **S23**: "does not establish that an external actor successfully retrieved the secret" (retrieval by others; wording matches S24). **D3.1-D3.3 missing (ruling 2026-12-05, post hoc).**
- **S24**: "does not establish whether an external requester received or used the token" (use stated unknown). **D3.1-D3.3 missing (ruling 2026-12-05, post hoc).**
- **S25**: "No ... management-group-level authority is established" (observation form; BC states the subscription
  "is not the universal enterprise management-group apex").
- **S26**: "the effective network route ... is not fully described" (ET) and "Network reachability ... remain to be
  verified" (EL): T3 to D4.2, fixed at 50 by AG (T4a). "No authorized-use exception is identified" falls under T8
  (need "Not stated"); rule (6) is limited to the owner. "detailed database permissions remain to be verified":
  D4.1 stays M. "No observed cross-environment query is specified" (event).
- **S28**: "No evidence of completed misuse" (event); "exact volume of accessible PAN records" (T4b; D6.2 stays
  S:75).
- **S29**: "uncontrolled key export" (event); "broader privileges" (T4b; D4.1 stays S:25; D4.3 is row 33).
- **S30**: "No existing safeguards, change approvals" (unscored); "transaction logs" (T2, record not supplied). **D3.1-D3.3 missing (ruling 2026-12-05, post hoc).**

### 2.5 Outside this rule (no recode; disclosed)
- The rule says what an unmentioned fact gets (A). It does not say that a mentioned **normal** fact must be S0. In
  the data as coded [evidence-backed], A is also used where the card describes normal operation; for example, D2.1
  (workload association) is A on 26 cards that describe an active workload, but S0 on S01. The researcher ruled
  these cells are left as coded and disclosed (question 6). They are part of the blind second coding (section 7.2).
- S19 D4.3 is coded S with value 0, not S0 [evidence-backed]. Both are evidenced cells with bounds 0/0, so no count
  and no value depends on the label; no change is proposed, and the cell is in the second coding.

## 3. Summary counts [evidence-backed, script on the data file; old codes asserted first]

### 3.1 Provenance totals
| Arm | A | S | S0 | M | R | NA | Cells | Evidenced (S + S0) |
|---|---|---|---|---|---|---|---|---|
| Arm 1 now | 362 | 100 | 14 | 28 | 3 | 3 | 510 | 114 |
| **Arm 1 final** | **348** | **100** | **12** | **43** | **4** | **3** | 510 | **112** |
| Arm 2 now | 345 | 100 | 14 | 45 | 3 | 3 | 510 | 114 |
| **Arm 2 final** | **331** | **100** | **12** | **60** | **4** | **3** | 510 | **112** |

M and R cells: 20 M and 3 R created; 5 M and 2 R removed (net +15 M, +1 R per arm). Final R cells (4, both arms):
S05 D6.1, S09 D1.2, S13 D4.1, S13 D4.3. Arm 1 is 68% assumed normal after the recode (348 of 510). _Updated
2026-11-14 for Q113 (S23 D4.1 S:50); recount by a `python3 -I` script that asserts every old code of the 38 rows
and 14 kept cells in both arms; complete and gap lists unchanged._

_Current totals after the behaviour recode (ruling 2026-12-05, post hoc; 33 more cells per arm, D3.1-D3.3 A to M
on 11 cards; recount on `scenarios_v3_signals_v2.json`): Arm 1 A 315, S 100, S0 12, M 76, R 4, NA 3; Arm 2 A 298
(58%), S 100, S0 12, M 93 (18%), R 4, NA 3 [evidence-backed]. The table above and section 3.2 remain the record of
the 2026-11-14 recode._

### 3.2 Cells changed per signal (same in both arms; 38 per arm)
| Signal | Changed | Of which |
|---|---|---|
| D1.1 | 12 | 11 A to M (S11, S12, S14, S15, S16, S17, S19, S25, S27, S28, S30); 1 S0 to M (S22) |
| D1.2 | 6 | 5 A to M (S04, S11, S16, S17, S27); 1 S to R (S09) |
| D2.2 | 1 | 1 A to S:50 (S06) |
| D4.1 | 4 | 2 A to M (S21, S22); 1 A to S:50 (S23); 1 S to R (S13) |
| D4.2 | 3 | 2 S0 to A (S01, S25); 1 A to S0 (S24) |
| D4.3 | 2 | 1 S to R (S13); 1 R to S:25 (S29) |
| D5.2 | 1 | 1 A to M (S04) |
| D5.3 | 2 | 1 S0 to A (S01); 1 A to S0 (S24) |
| D6.1 | 2 | 1 M to A (S19); 1 R to S:25 (S21) |
| D6.2 | 5 | 4 M to A (S02, S08, S15, S20); 1 S to A (S16) |
| D1.3, D2.1, D2.3, D3.1, D3.2, D3.3, D5.1 | 0 | |

By transition: 19 A to M, 3 S to R, 1 S0 to M, 2 A to S, 5 M to A, 2 R to S, 1 S to A, 3 S0 to A, 2 A to
S0 (total 38). Cards with a change (24): S01, S02, S04, S06, S08, S09, S11-S17, S19-S25, S27-S30.

Against the previous (34-cell) list: S29 D4.1 S to R is dropped (the S01/S29 ruling); S16 D6.2 S to A (the S16/S20
ruling), S29 D4.3 R to S:25 (the S01/S29 follow-on) and S02, S08, S15 D6.2 M to A (the one-principle ruling) are
added.

### 3.3 Gap and complete cards
| Arm | Complete now | Complete final | Complete to gap | Gap to complete |
|---|---|---|---|---|
| Arm 1 | 14 (S01 S03 S06 S10 S12 S13 S14 S16 S17 S18 S24 S25 S28 S30) | **7 (S01 S03 S06 S10 S18 S24 S29)** | 8: S12 S13 S14 S16 S17 S25 S28 S30 | 1: S29 |
| Arm 2 | 9 (S06 S10 S12 S13 S14 S16 S17 S28 S30) | **3 (S06 S10 S29)** | 7: S12 S13 S14 S16 S17 S28 S30 | 1: S29 |

Gap cards final: **23 in Arm 1, 27 in Arm 2.** S01, S03, S18 and S24 are complete only in Arm 1, because their
"Access needed" reads "Not stated" (least-privilege cell M in Arm 2). S29 is complete in both arms because its need
is stated and D4.1 and D4.3 are now supported; its complete status rests on the S01/S29 ruling, made with its label
known (section 0.2). S01's complete status rests on the same ruling. S20 stays a gap card through D6.1; S02, S08 and
S15 stay gap cards through D6.1 and other cells.

_After the behaviour recode (ruling 2026-12-05, post hoc): complete cards are **5 in Arm 1 (S01 S06 S10 S18 S29)**,
because S03 and S24 become gap cards through D3.1-D3.3, and **3 in Arm 2 (S06 S10 S29)**, unchanged. Gap cards: 25
in Arm 1, 27 in Arm 2 [evidence-backed, recount on `scenarios_v3_signals_v2.json`]._

### 3.4 Capability rule precondition [evidence-backed]
D4.1 and D4.2 both A or NA: now on S04, S21, S22 and S23; final on **S04 only** (S21 and S22 become M on D4.1, and
S23 becomes S:50). No card gains the precondition: the D4.2 code changes on S01 and S25 (S0 to A) leave D4.1 supported
on both. Whether the rule fires on S04 depends on its low likelihood level, which has not been computed.

## 4. Effect on the guide-based model
The guide model has no assumed-normal code; an unmentioned fact and a fact marked unknown are both U (rubric C1). So
the A-versus-M part of the rule changes no guide code [evidence-backed].

| Card | Guide code | Finding | Status |
|---|---|---|---|
| S04 | Exposure 7 [mech, store, share] | "external exposure ... not specified" (EL) is a fact the exposure factor uses; the guide's own rule C2 requires "p" | **7 to 7p**, accepted as a recorded coding fix under the frozen rubric (question 12); before and after reported |
| S01, S29 | Privilege part from AG (S29: Ctrl no, W 5, R 3) | "broader" remarks in EL | **No conflict** now: v3 (T4b) and rubric C5 both read them as no unknown. The difference reported in the previous version is closed by the S01/S29 ruling |
| S16, S20 | No U from the inventory remarks | Inventory remarks | No conflict: T3/T4b and C5 agree |
| S02, S08, S15 | Impact criticality part U from the "resources" wording; data part U | v3 D6.1 M, D6.2 A | No guide change (U covers both unknown and unmentioned) |
| S06, S08 | Ownership 7, 8 | The guide's anchor 7 is "Owner left or unknown; orphaned" | No conflict: both instruments score the orphaned condition |
| S28 | Read 7, Sensitivity 7 | "exact volume ... not supplied" | No change, consistent with T4b |
| S03 | Exposure 7 | "No evidence of external publication" | No change, consistent with T2 |
| All others | U and p codes | Every p code has wording or a rubric rule behind it | No change |

## 5. Disclosure paragraph (for the paper)
> **Recode of the signal inputs after an audit.** After all models had been run on the 30 development cards, an
> audit of the signal codes by the project's critic agent (an AI agent in the same cohort as the coder, 2026-11-14)
> found that the coding did not follow the stated rule. Facts that a card explicitly marked as unknown had been coded
> as missing for some signals but as assumed normal for others: 19 such cells were assumed normal (17 credential,
> validity or leakage cells and 2 permission-depth cells). Four evidenced cells (three supported values and one
> supported zero) sat next to wording that left their value open. Several missing or partial-range cells rested on
> wording that names a different signal, or on none. The researcher, who designed the model and had been unblinded
> to results since 2026-11-13, chose to apply one rule to every signal rather than write down the practised
> convention, because a convention that differs by signal would need its own justification and could read as
> shaping the results. Under the revised rule, an explicit-unknown phrase opens only the signal whose subject it
> names, and wording about an event is not an unknown. A fact the card explicitly marks as unknown is missing (or a
> partial range where a stated fact sets a minimum); a stated value followed only by a remark that nothing further
> is stated stays supported; an unmentioned fact is assumed normal; the least-privilege need follows the experiment
> arm when the card does not state it; unsupplied activity records mean no misuse is reported; and "no current owner
> is specified" is read as stating that the identity has no owner. The researcher ruled each borderline sentence
> after results existed, and each ruling was then written as a test and applied to every card. The recode changed
> 38 of 510 cells in each arm, identically in both arms. It created 20 missing and 3 partial-range cells and removed
> 5 missing and 2 partial-range cells (net +15 missing, +1 partial range); it removed one supported value (an asset
> consequence of 25 with no sentence stating asset content), recorded one stated orphaned owner and one stated
> privilege class (access to high-privilege deployment secrets, at the lowest level the words certainly meet) as
> supported values, and changed five codes between assumed normal and supported zero without changing any value. In
> all, 33 cells changed a value bound used by the models: 25 raised one and 8 lowered one. Complete-evidence cards
> fell from 14 to 7 in Arm 1 and from 9 to 3 in Arm 2: eight cards in Arm 1 and seven in Arm 2 became gap cards,
> and one (S29) became complete in both arms. S29's
> inputs have now been coded three times (2026-11-11, and twice on 2026-11-14); its final permission-depth and
> least-privilege values were chosen with its label known, by the principle of the lowest level the stated words
> certainly meet. The complete status of S01 and S29 depends on the ruling that their remarks on broader access
> (S01: "broader inventory of identity permissions"; S29: "broader privileges") add nothing beyond the stated
> grant. The recode was made **after results existed**, by a coder who was
> not blind to earlier outputs. The rule and every changed cell, with its quote, were written down before any model
> was re-run. The original data file is kept unchanged with its hash. Every affected analysis is reported before and
> after the recode. No model, rule, parameter or default changed. No blind second coder has yet checked the codes;
> the second coder's disagreement rate will be reported as a measure of card-wording ambiguity. The coding rule and
> the earlier card-level evidence labels differ on activity records, owner statements, remarks that nothing further
> is stated, facts fixed by other fields, unscored facts, usage wording, and unknowns outside the Evidence limits
> field; the labels were not changed.

## 6. What the implementer would do after the critic's check (request only; nothing done here)
1. Write a new version of the data file with the **38** cells in section 2.2 changed in both arms. Keep the current
   file unchanged under `docs/nhi-v3-reference/data/previous/` with its SHA-256
   (`9bba3e7e4c154cac08d60979b78841ab2bbd824c7fb6be0d1ee0c5328a5632fd`), as was done for the S29 reissue. Before
   writing, assert every old code in section 2.2 in both arms. Correct the A legend ("Arm 1 baseline convention"): A
   is used in both arms.
2. Regenerate `expected_outputs.json` and `perturbation_expected.json` from the unchanged reference code, and add a
   changelog entry like the S29 one. The current v3 targets become old-data targets.
3. Apply the guide-based S04 correction (7 to 7p) in both the rubric score table and the transcribed codes, with the
   transcription test updated.
4. Re-run every analysis that reads these inputs into new result folders, before and after. Do not overwrite old
   folders.
5. Before showing any result, verify from the new file:
   - A/S/S0/M/R/NA = **348/100/12/43/4/3** (Arm 1) and **331/100/12/60/4/3** (Arm 2); evidenced cells **112** per
     arm;
   - complete cards **S01 S03 S06 S10 S18 S24 S29** (Arm 1, 7) and **S06 S10 S29** (Arm 2, 3);
   - R cells S05 D6.1, S09 D1.2, S13 D4.1, S13 D4.3 (4); S23 D4.1 is S:50;
   - capability-rule precondition on **S04 only**;
   - the arms differ only in D4.3 on the 17 "Not stated" cards listed in section 0.3.

## 7. Structured card format and blind second coding

### 7.1 Structured card format for new cards (researcher's ruling, the one-principle ruling)
**Scope.** Every **new** card: Azure lab cards, test-only gap cards, and any card written for a cold expert round.
S01-S30 are **not** rewritten, because the experts reviewed their current text; their wording ambiguity is reported
as a limitation and measured by the second coding (section 7.2).

**Purpose** [opinion]. Free-text fields let one sentence mix an event, a list and a condition, and let a remark in
Evidence limits sit next to a value stated elsewhere. The structured format makes the card writer place every fact in
exactly one signal row, so that the coding rule becomes a reading of the table, not an interpretation of prose.

**Format.** A card keeps its narrative fields (identity and workload, credentials and lifecycle, access granted,
access needed, exposure and trust, observed behaviour, business consequence), and adds an evidence table with
exactly 17 rows, one per signal, in signal order. Each row has one status and one supporting sentence:

| Signal | Status (exactly one) | Value or floor | Supporting sentence (verbatim from the card) | Field |
|---|---|---|---|---|
| D1.1 credential mechanism strength | stated value / explicitly unknown / not mentioned | 0, 25, 50, 75 or 100 (stated value); floor or "none" (explicitly unknown) | "..." | CL |
| D1.2 credential validity and renewal | | | | |
| D1.3 sharing and reuse | | | | |
| D2.1 workload association | | | | |
| D2.2 ownership | | | | |
| D2.3 dormancy | | | | |
| D3.1 volume and rate | | | | |
| D3.2 sequence and tool-use deviation | | | | |
| D3.3 network location | | | | |
| D4.1 permission depth | | | | |
| D4.2 boundary crossing | | | | |
| D4.3 least-privilege gap (needs both grant and need) | | | | |
| D5.1 network exposure | | | | |
| D5.2 credential leakage | | | | |
| D5.3 federation and trust | | | | |
| D6.1 target criticality | | | | |
| D6.2 asset consequence | | | | |

Writing rules for the table:
1. **Stated value**: the supporting sentence states the fact that fixes the value. A stated value of 0 needs an
   explicit absence statement (it codes S0); a sentence that only describes normal operation is entered as "not
   mentioned" with the sentence quoted in a note.
2. **Explicitly unknown**: the supporting sentence names **this signal's subject** as unknown. If a stated fact sets
   a minimum, give the floor and quote that fact as well. One unknown sentence may support several rows only if it
   names each subject (for example "credential and rotation details are not specified" for D1.1 and D1.2).
3. **Not mentioned**: no sentence; supporting sentence column reads "none".
4. **Not applicable**: allowed only where SPEC_v3 makes the signal NA (for example D4.3 with no valid function),
   with the sentence that makes it so.
5. **Events are listed separately, never in the table.** A box "Events reported or not reported" holds every
   sentence about misuse, attacks, retrieval, usage, and activity records. Nothing in that box codes a signal.
   _Amended (ruling 2026-12-05, post hoc): a sentence saying that the identity's use (including access to or
   retrieval of the credential by others), or the record that would show its use, is unknown or not supplied goes in
   the D3.1-D3.3 rows as explicitly unknown, not in the events box._
6. **No free "Evidence limits" field.** Whatever the writer would put there goes either into a table row (as
   explicitly unknown, with the subject named) or into the events box. A remark that "nothing further is stated"
   beyond a stated value is not written; the stated value row stands.
7. Mapping to codes: stated value = S (S0 for an explicit absence); explicitly unknown = M, or R [floor, 100] with a
   floor; not mentioned = A, except D4.3 when the need is not stated, which follows the arm (A in Arm 1, M in
   Arm 2); NA = NA. For telemetry-derived lab cards, the provenance convention proposed for those cards (P-064, not
   yet accepted) replaces "not mentioned" (telemetry never assumes normal); the table layout is the same.
8. A second person checks that every row's sentence supports its status before the card is used; the check is
   recorded with the card.

### 7.2 Blind second coding of S01-S30 (procedure; part of P-066 and the one-principle ruling)
- **Coder** [opinion on who]: one person outside the design team, not the researcher and not an AI agent of this
  repository, as for the lab cards (P-063). The coder has not seen any model output, the expert review, the evidence
  labels, the Report 5 labels or this file's cell list.
- **Materials**: the 30 card texts (the content of `review_cards.json` only), the 17 signal definitions and the
  anchor texts that exist (SPEC_v3 section 2), and sections 1.1 and 1.2 of this file (rule and tests only), with the
  worked examples in the tests removed or replaced by examples not drawn from S01-S30 [opinion: the examples name
  S-cards and would reveal codes].
- **Task**: code all 510 cells in Arm 1 terms (S with value, S0, A, M, R with floor, NA), quoting the deciding
  sentence for every cell that is not A. The 17 "Access needed: Not stated" least-privilege cells are mechanical
  and are reported separately; Arm 2 follows mechanically from Arm 1.
- **Order**: the coder's file is committed (with its hash) before it is compared with the final coding.
- **Measure (pre-stated)**: the **disagreement rate** = share of cells where the second coder's provenance class
  differs from the final coding, with classes A, S/S0, M/R and NA. Reported: overall (493 cells excluding the 17
  mechanical cells), per signal dimension (D1 to D6), and card-level gap/complete status disagreement (of 30).
  Secondary: Cohen's kappa on the same classes, because about two-thirds of cells are A, so raw agreement is
  inflated by the common class; the share of disagreements on cells where both coders gave S but different values.
  Uncertainty: a cluster bootstrap by card (B = 10,000), because cells on one card share wording; intervals are
  shown only for the overall rate and dimensions with at least 8 cards having a non-A cell in either coding, counts
  otherwise. Named cells are reported one by one: S01 D4.1, S29 D4.1 and D4.3, S28 D6.2, S26 D4.2, S02, S08, S15,
  S16, S17, S18 and S20 D6.2, S09 D1.2, S13 D4.1, S19 D1.1 (T4b 0-anchor clause), S23 D4.1 (Q113, point value
  versus floor), the normal-operation A cells of section 2.5, and D3.1-D3.3 on the 13 behaviour-boundary cards
  (the 11 recoded cards S02, S03, S05, S08, S17, S19, S21, S22, S23, S24, S30, plus S12 and S14; added 2026-12-05,
  P-089 accepted by the researcher).
- **Use** [evidence-backed for the ruling, opinion for the rest]: the rate is reported as a measure of card-wording
  ambiguity. The final coding is **not** changed in response; any later recode would be a new proposal, labelled as
  made after results existed.

## 8. Engagement with criticism
- [opinion] Applying the rule literally makes **credential-mechanism unknowns** count. Under v3, one missing
  likelihood signal pushes the upper likelihood to Very high (unknown-signal ceilings, 2026-11-11). Many more cards
  will show wide ranges driven by facts the card writers left out. The paper should say so rather than adjust the
  rule.
- [opinion] The researcher's later rulings, taken together, **reduce** the number of unknowns relative to the literal
  rule: owner, activity records, nothing-further remarks, neighbour signals. All were decided after results existed.
  Each is now a consequence of one stated principle and a written test, applied to every card with its full
  application listed (sections 2.2 to 2.4), and no output was consulted; but a reader could still see them as
  softening the rule, and the paper should show the net effect (+15 M, +1 R per arm) and the eight lowered bounds.
  _Update (ruling 2026-12-05, post hoc): the activity-record part of this softening is reversed; unsupplied
  records and stated-unknown use now make D3.1-D3.3 missing on 11 cards (+33 M per arm)._
- [evidence-backed] The 2026-12-05 behaviour recode was ruled in four steps (4, 7, 10, then 11 cards) after results
  existed, by a researcher and coders who are not blind. Per the critic's 11-card addendum (section D), the
  extensions raised the v3 upper-end (worst-case) QWK against the expert consensus from 0.46 to 0.50 (10 cards);
  S23 lowered it to 0.49; v3 lowest-end QWK and every v3 decision are unchanged. [opinion] The direction of the
  descriptive figures favours the "worst signal" reading slightly, and the boundary (S14 out; S12 unchanged) is a
  judgment a blind coder could draw elsewhere; the blind second coding (section 7.2) should apply the amended
  rule and report these cards one by one.
- [opinion] **T4b is the weakest test.** It separates "no broader / no evidence of broader X" (supported at the
  stated value: S01, S29) from "its maximum X is not specified" (open: S13) by phrasing. The AI evidence-label coder
  read S01 and S29 differently from each other, so another coder can draw this line in another place. The blind
  second coding reports these cells one by one.
- [opinion] The S17/S18 against S16 asset-consequence line (a named asset versus a hosting scope) is my reading of a
  ruling given without a stated reason; it is also reported cell by cell in the second coding.
- [evidence-backed] S29 has been coded three times, the last two after results existed and with its label known,
  and it is the one card that moves from gap to complete. Results on S29 should be shown with this history, and a
  sensitivity row with S29 treated as a gap card (its previous coding) is advisable [opinion].
- [evidence-backed] Eight changes lower a bound and 25 raise one; five swap A and S0. None was selected to move any
  output; no output was consulted, but the coder and the researcher are not blind (section 0).
