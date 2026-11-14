# Coding rule v2 and final recode list

_Research-modeler, 2026-11-14 (final cell list, revised the same day after the researcher's rulings). Status of the
rule and list: **PROPOSED**; only the researcher marks a decision status. Every edge case has now been ruled by the
researcher (end of `docs/context/DECISIONS.md`, 2026-11-14). This file follows those rulings. The independent critic
checks this list before the implementer applies it. This file changes no data, Java, test, result or decision
status. No model was run and no model output was read for this file. Inputs read: `docs/nhi-v3-reference/data/scenarios_v3_signals.json`
(both arms), `docs/nhi-v3-reference/data/review_cards.json` (card texts), `SPEC_v3.md`, the guide rubric
(`docs/research/nhimg-card-scores.md`), the 2026-11-14 critique of the Arm 1 coding, the evidence-label files, the
decisions log and the assumptions register. Counts in sections 2 and 3 were computed by a `python3 -I` script that
applies this list in memory to the data file and asserts every old code (script kept in the session scratch area,
not in the repository). The script also confirmed that the two arms still differ only in the 17 least-privilege
cells under the exception._

## Glossary (IDs appear only here)
- **Cell**: one signal on one card in one arm (17 x 30 = 510 per arm).
- Provenance codes (SPEC_v3 section 4): **S** supported value; **S0** supported zero; **A** assumed normal (0 in both
  vectors); **M** missing (0 to 100); **R [lo, hi]** partial range: a stated fact sets the floor, the ceiling stays
  open (written 100, rule R15); **NA** not applicable.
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
  amendment is **P-069**. The researcher's choice of one rule is the 2026-11-14 entry answering **Q85**. The
  researcher's rulings used here answer **Q94 to Q107** (`DECISIONS.md`, end). The critic's proposals are **P-065**
  and **P-066**. Mapping used in the body: question 1 = Q94, 2 = Q95, 3 = Q96, 4 = Q97, 5 = Q98, 6 = Q99, 7 = Q100,
  8 = Q101, 9 = Q102, 10 = Q103, 11 = Q104, 12 = Q105, 13 = Q106, 14 = Q107. The one new question raised here is
  **Q108**.

Tags: **[evidence-backed]** = card text, data file, spec, decisions log, or arithmetic on them. **[opinion]** = my
judgement.

## 0. Standing (read first)
1. **This is a recode made after an audit and after results existed** [evidence-backed]. Every model had been run on
   S01-S30 with the current codes, and the researcher has been unblinded since 2026-11-13. The coder writing this
   list (an AI agent) is not blind either: it has read earlier summaries of model behaviour. The researcher's
   rulings on the edge cases were also made after results existed. To limit coder dependence, every ruling is
   written as a decision test (section 1.2) that a second coder can apply from the card text alone, and each test
   was applied to all 30 cards in both arms, not only to the card that raised it. No output was consulted.
2. **Option numbering** (question 1): resolved. The researcher's "option 2" refers to the main session's numbering;
   the rule text is what the researcher chose (`DECISIONS.md`, clarification resolving question 1).
3. **No row differs between the arms** [evidence-backed, script]. The arms differ only in the 17 least-privilege
   cells whose "Access needed" reads "Not stated"; the rule leaves them untouched (A in Arm 1, M in Arm 2), and none
   is on the list. The same **34 cells** change in both arms.
4. **Nothing here changes a model, a rule, a parameter or a default.** Only input codes change. Model outputs will
   change, and that has **not been computed**. Two changes alter a value used by the models (not only a code):
   S06 D2.2 rises from 0 to 50, and S20 D6.2's upper value falls from 100 to 0 (section 2.2, rows 26 and 29).

## 1. The rule (text for the paper) and decision tests

### 1.1 Rule text
> **Signal coding rule (version 2).** Each of the 17 signals on each card is coded from the card text alone, by the
> same rule for every signal.
> (1) If the card states a fact that fixes the signal's value, the signal is coded as supported, at that value.
> (2) If the card explicitly says that the fact is unknown or not stated, the signal is coded as missing. If another
> stated fact on the card already establishes a minimum level, the signal is coded as a partial range from that
> level upward, with an open ceiling.
> (3) If the card does not mention the fact, the signal is coded as assumed normal (scored 0).
> (4) The only exception is the least-privilege gap when the card's "Access needed" field reads "Not stated". This
> signal follows the experiment arm: assumed normal in Arm 1, missing in Arm 2.
> (5) Card wording about whether misuse or an attack happened is neither scored nor coded as unknown, because
> suspected misuse is an incident and outside the model's scope. This includes statements that no evidence of a
> harmful event is supplied, and statements that a record of activity (such as an access log) is not supplied:
> both mean that no such event is reported.
> (6) A remark that the card gives no broader inventory (of permissions, resources or assets) is not an unknown.
> The signal is coded from the field that states the fact.
> (7) A statement that no current owner is specified or identified is read as stating that the identity has no
> owner (the orphaned condition), which is a fact.
> (8) Not-applicable signals follow the specification.

### 1.2 Decision tests a second coder can apply
Apply the tests in order to every cell. Each test names what to look for in the card text. Tests T1a, T1b and T1c
were added after the researcher's rulings on questions 3, 4 and 8; T2 was confirmed by the ruling on question 7.

**T1. Is there explicit-unknown wording?** These sentence forms count as explicitly unknown, unless T1a, T1b or T1c
applies:
- "[the / its] X is (or are) not specified / stated / described / supplied / provided / detailed / enumerated /
  itemized / further specified / further detailed / fully described";
- "X is (or are) unknown"; "X remain(s) unavailable"; "X remain(s) to be verified";
- "the record does not establish whether X", where X is a condition, not an event;
- "with no stated X"; "with no X details provided"; "supplies no X";
- "No X is specified / identified / provided / stated / supplied" and "No evidence of X is supplied / provided",
  where X is a condition a signal scores (T2);
- "X, if any, ..." (the card does not say whether X exists).

These forms do **not** count. They are observations, and the cell is coded by T6 or T7:
- "No X is described / reported / observed / established" and "No X is stated to have occurred";
- "does not establish that [an event happened]" and "[an event] has not been verified";
- "has no X", "there is no X", "X does not apply", "not X" (stated facts, label clarification 2).

**T1a. Owner statements (ruling on question 4).** "No current owner is specified" and "No current owner is
identified" state the orphaned condition. Code D2.2 as **S:50** (the value the researcher ruled, and the value the
data already give S08 for its absent ownership tag; the D2.2 anchor texts are not in the repository). The sentence
creates no unknown. Applies to the owner only, not to other items listed in the same sentence: those are classified
by T1 to T4 as usual.

**T1b. Inventory remarks (ruling on question 3; consistent with guide rubric rule C5).** A remark that the card
supplies or states no broader or fuller **inventory** (of identity permissions, of affected assets, of resources)
creates no unknown. The signal is coded from the field that states the fact (AG for permissions, BC for assets and
criticality). If that field states a value, the code stands; if no field mentions the fact, rule (3) gives A.
- Scope of the test: the remark must be about a list the card does not include, not about the condition itself. A
  sentence that leaves open whether the identity **holds** a condition (for example "No evidence of ... broader
  privileges is supplied", S29) is not an inventory remark; it is classified by T1 and T2. The researcher ruled the
  two sentences (S01 and S29) this way [evidence-backed]. That the line between them is drawn by the object (a list
  versus a condition) is my wording of the rulings [opinion], and the critic should check it.

**T1c. "No evidence of" statements (ruling on question 8).** "No evidence of X is supplied / provided":
- X is a **harmful event** (misuse, credential theft, malicious execution, key export, external publication, an
  incident): no such event is reported. No cell is coded from it (rule (5); scope ruling; label clarification 1).
- X is a **condition a signal scores** (broader privileges, database contents): explicit unknown under T1.
When one sentence lists both, each item is classified separately.

**T2. What is X?** Explicit-unknown wording changes a cell only if X is a **condition that a signal scores**:
- credential mechanism, validity or sharing;
- workload, owner or dormancy (owner: see T1a);
- the activity pattern;
- permissions, boundary, need or grant;
- exposure path, leak location or trust;
- target criticality;
- asset or data content.

It changes no cell when X is:
- **an event**: misuse, use by others, retrieval, download, publication, execution, modification, an attack
  outcome. This follows the scope ruling and label clarification 1;
- **a record whose role on the card is to show such events**: access logs, transaction logs, key access history,
  observed assumption events. Confirmed by the researcher (question 7): a record that is not supplied is missing
  proof of misuse, so no misuse is reported, and the behaviour signals keep their codes;
- **a fact no signal scores**: penetration tests, safeguards and controls, change approvals, recovery plans,
  restoration arrangements.

**T3. Which signal?** Map X to the signal whose definition names it. These mappings were used:
- "credential mechanism", "authentication method", "how it authenticates" go to **D1.1**;
- "rotation", "validity period" go to **D1.2**;
- "credential configuration" and "credential and rotation details" go to **D1.1 and D1.2**;
- "permissions", "access scope", "secret scope", "broader privileges" go to **D4.1**. They also go to **D4.3** when
  the need is stated, because the gap compares the grant with the need;
- "external exposure" of the credential, and "whether the secret value appeared in logs", go to **D5.2**;
- "business tier", "criticality", "importance", "resources reachable / covered" go to **D6.1**;
- "contents", "data classification", "what the API holds", "other copies" go to **D6.2**;
- "downstream impact" goes to **D6.1 and D6.2**.
(Removed after the ruling on question 3: "inventory of identity permissions" to D4.1 and "asset inventory" to D6.2.
These are inventory remarks under T1b. The owner mapping is now T1a.)

**T4. Do other stated facts already fix the value, whatever X turns out to be?** If yes, the cell does not change.
Example: "No ... replacement workload ... is specified" on a card whose "Access needed" says "None. The workload it
served no longer exists" leaves the workload association fixed.

**T5. Stated floor.** A stated fact sets a floor at level v if, on its own, it meets the signal's anchor at v. Most
anchor texts are not in the repository (SPEC_v3 section 2 gives only D4.1 at 50 and D6.2 at 75; the least-privilege
classes C0 to C4 are in section 2). Where no anchor text exists, use the level the existing data give the same kind
of stated fact on other cards, and name that card. The cell becomes R [v, 100]. If the only stated fact meets just the
0 anchor (for example "the credential grants database access", with no actions named), there is no floor, and the
cell is M.

**T6. When a stated fact contradicts assumed normal.** A is allowed only in two cases: (a) the card does not mention
the fact, or (b) the card mentions it only in a way consistent with the 0 state (it describes normal operation, or
says "No X is described"). If a stated fact meets an anchor above 0, the cell is S when the fact fixes the value and
R when the value is still open. A fact is scored once, in the signal whose definition fits it best. Root causes are
not scored (rule R3).

**T7. When a value is supported.** S needs a card sentence that states the value, or a fact that meets an anchor.
**S0** needs an explicit statement that the risky condition is absent. Examples: "has no", "(verified)",
"nonsensitive", "short-lived", "managed identity", "system-assigned", "holds no production data". Handled as
follows (ruled as a block, question 6):
- **S0 with no such statement**: becomes A.
- **A with such a statement**: becomes S0.
- **A where the card only describes normal operation** (for example "an active application uses the identity"):
  stays A, and this is disclosed in the paper (section 2.5).

**T8. Least-privilege exception.** Rule (4) applies only when the "Access needed" field reads "Not stated". It still
applies when the card adds wording about exceptions (S26: "Not stated. No authorized-use exception is identified").
When the need **is** stated, the least-privilege cell follows T1 to T7 like any other signal.

### 1.3 Relation to the researcher's label clarifications (text for the paper)
[evidence-backed for the quotes and the cards; the explanation of why the instruments differ is opinion]
> Label clarification 2 (2026-11-11) was written for the card-level evidence label (full or partial record). It
> treats "not specified / not identified / not provided" about an identity fact as "not supplied", and names
> "owner" and "access log" as examples. The signal coding rule departs from that example list in three places.
> (a) **Activity records** (S03 key access history, S08 access log, S19 observed assumption events, S21 access
> logs, S30 transaction logs): the record's role on these cards is to show whether misuse happened. Under the scope
> ruling and label clarification 1, unreported misuse is not an unknown condition, so the records code no signal.
> (b) **Owner** (S06, S08): the coding rule reads "no current owner is specified / identified" as stating the
> orphaned condition (D2.2 supported at 50). (c) **Inventory remarks** (S01, S16, S20): the AI evidence-label notes
> cite clarifications 2 and 3 for S16 and S20 (`evidence-labels-ai.md`); the coding rule does not treat these
> remarks as unknowns. The label rule asks whether the card's record leaves something unsupplied, and a missing
> activity record, owner or inventory does leave something out. The coding rule asks whether a condition the model
> scores is unknown. The two questions differ, so the instruments differ on these cards. The evidence labels were
> frozen on 2026-11-11 and are **not changed**; the difference is reported, not reconciled by recoding either side.
> Agreement between the labels and the coded gap status should be read with this in mind.

## 2. Census of all 510 cells per arm, and the final recode list

### 2.1 Method [evidence-backed]
- I read every card in full and checked all 17 codes against T1 to T8, in both arms. Every explicit-unknown phrase
  on every card is classified in section 2.4.
- For the three new tests I searched all 30 cards for the wording each one governs: "inventor" (3 sentences: S01,
  S16, S20); "owner", "ownership", "orphan", "steward", "responsib", "accountab", "custodian" (owner as a person
  or team: S06, S08 only; "Owner role" on S16 and S25 is a permission); "no evidence of" and "does not establish"
  (S02, S03, S07, S12, S18, S23, S24, S28, S29).
- Cross-checks: the critic's census and its 31 M/R verdicts; the researcher's card-level evidence labels
  (`docs/research/evidence-labels-ai.md`, version 3), to keep readings of the same sentences consistent.
- Arm 2 was checked separately. It equals Arm 1 except for the 17 least-privilege cells under the exception.

### 2.2 Final list: every cell whose code changes (identical in Arm 1 and Arm 2)
"Arms" is "1, 2" for every row. Old codes are the same in both arms for these cells.

**Group 1. Explicit unknown becomes missing or a partial range (25 cells)**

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
| 13 | S21 | D4.1 | A | M | "specific database permissions are not detailed" (AG); "downstream permissions are not supplied" (EL) | T1 on the AG field, which carries the fact. "grants database access" meets only the 0 anchor (T5), as on S07 and S26, which are M |
| 14 | S22 | D4.1 | A | M | "The API permissions the tokens carry are not stated." (AG); "Token permissions ... are unknown." (EL) | T1 |
| 15 | S25 | D1.1 | A | M | "The credential mechanism is not supplied." (CL) | T1 |
| 16 | S27 | D1.1 | A | M | "Authentication and rotation specifics are not provided." (CL) | T1 |
| 17 | S27 | D1.2 | A | M | same sentence | T1 |
| 18 | S28 | D1.1 | A | M | "The identity authentication method is not supplied." (CL) | T1 |
| 19 | S30 | D1.1 | A | M | "Its credential mechanism is not specified." (CL) | T1 |
| 20 | S23 | D4.1 | A | R [50, 100] | "can run in main-repository workflow context with access to high-privilege deployment secrets" (AG); "the target environment and data classes are not further detailed" (BC) | T6, T5: deployment secrets modify a deployment target (at least 50); ceiling open. Floor 50 ruled (question 9) |
| 21 | S09 | D1.2 | S:50 | R [50, 100] | "The certificate-renewal process failed." (CL); "Remaining validity period ... not specified." (EL) | T5: renewal failure is the floor. T1: a long remaining validity could score higher (S02, ten-year expiry, is 75) |
| 22 | S13 | D4.1 | S:25 | R [25, 100] | "The identity can perform Key Vault secret lookups; its maximum allowed secret scope is not specified." (AG) | T1 on the AG field; T5 floor: secret lookups |
| 23 | S13 | D4.3 | S:25 | R [25, 100] | same sentence; need stated: "Three database connection strings, read once at container startup." (AN) | T3: the grant side of the gap is open. Floor 25 (question 10) |
| 24 | S29 | D4.1 | S:25 | R [25, 100] | "No evidence of uncontrolled key export or broader privileges is supplied." (EL) | T1c: "broader privileges" is a condition (T1, T3); "key export" is an event and is set aside. Not an inventory remark (T1b). Ruled (question 2). This cell's card was recoded once before, on 2026-11-11, after its label was known |
| 25 | S22 | D1.1 | S0 | M | "How the service principal itself authenticates is not described." (CL) | T1. The one-hour tokens fix D1.2, not the principal's own mechanism; D1.2 stays S0 (question 11) |

**Group 2. Owner statement coded as a fact (1 cell; test T1a)**

| # | Card | Signal | Old | New | Card text (field) | Reason |
|---|---|---|---|---|---|---|
| 26 | S06 | D2.2 | A | S:50 | "No current owner, replacement workload, or observed misuse is specified." (EL) | T1a: the orphaned condition is stated. A is not allowed against a stated fact above 0 (T6). **Value changes from 0 to 50.** "replacement workload" is fixed by AN (T4); "observed misuse" is an event (T2) |

S08 D2.2 ("No current owner, access log, or authorized exception is identified", EL; "its ownership tag was absent",
ET) is already **S:50** and **does not change** under T1a.

**Group 3. Missing or partial range with no unknown wording for the signal (3 cells)**

| # | Card | Signal | Old | New | Card text (field) | Reason |
|---|---|---|---|---|---|---|
| 27 | S19 | D6.1 | M | A | "The stated authorization target is a single bucket." (BC). The only unknown wording, "The bucket data classification ... [is] not supplied", is about data sensitivity (D6.2) | No T1 wording for criticality; no stated criticality fact (T6), so rule (3). Ruled (question 5) |
| 28 | S21 | D6.1 | R [25, 100] | S:25 | "The target is a production database." (BC). "Access logs, database contents, and downstream permissions are not supplied" maps to an event record, D6.2 and D4.1 | The stated fact fixes the level the data already gave as its floor (25); rule (1). Ruled (question 5) |
| 29 | S20 | D6.2 | M | A | "No additional controls or cluster resource inventory is provided." (EL) is the only wording behind the M. BC states "The permissions apply cluster-wide; the cluster business tier is not specified", which is criticality (D6.1, stays M) | **New under T1b** (the inventory test applied to every card). "Additional controls" is a fact no signal scores (T2). No field states or marks unknown any asset or data content, so rule (3). **Upper value falls from 100 to 0.** S20 stays a gap card through D6.1 |

**Group 4. Supported-zero test (5 cells; value 0 in every case, only the code changes; ruled as a block, question 6)**

| # | Card | Signal | Old | New | Card text (field) | Reason |
|---|---|---|---|---|---|---|
| 30 | S01 | D4.2 | S0 | A | No sentence addresses boundary crossing. AG names "one non-production Key Vault", but the application's own environment is not stated | T7: no explicit absence statement; rule (3) |
| 31 | S01 | D5.3 | S0 | A | No sentence addresses federation or trust | T7, rule (3) |
| 32 | S25 | D4.2 | S0 | A | "No separate cross-tenant or cross-lifecycle boundary is described." (ET) | T1 form "No X is described" = observation, coded A elsewhere (for example S11 D5) |
| 33 | S24 | D4.2 | A | S0 | "The identity has no role assignments, trust relationships or network routes into production (verified)." (AG) | T7: explicit, verified absence of boundary crossing |
| 34 | S24 | D5.3 | A | S0 | same sentence, "no ... trust relationships" | T7 |

### 2.2a Cells dropped from the earlier proposal (no change; old code kept)
| Card | Signal | Code kept | Proposed earlier | Why dropped |
|---|---|---|---|---|
| S01 | D4.1 | S:25 | R [25, 100] | Researcher's ruling (question 3): the inventory remark is not an unknown (T1b). AG states the permission |
| S06 | D2.2 | (now S:50, row 26) | M | Researcher's ruling (question 4): orphaned condition stated (T1a) |
| S08 | D2.2 | S:50 | R [50, 100] | Researcher's ruling (question 4), T1a |
| S16 | D6.2 | S:25 | M | **New under T1b**: "No duration of retained rights or affected subscription asset inventory is stated" (EL) is an inventory remark. "duration of retained rights" is fixed for the signals that use it (T4, section 2.4). See Q108 on the basis of the kept S:25 |

### 2.3 Rulings on the edge cases (all decided by the researcher, 2026-11-14)
| Edge | Cell(s) | Researcher's ruling | Same as my proposal? | Applied to other cards by a written test |
|---|---|---|---|---|
| E1 | S29 D4.1, D4.3 | D4.1 R [25, 100]; D4.3 stays R [25, 100] (question 2) | Yes | T1c (condition vs event) |
| E2 | S01 D4.1 | Stays S:25 (question 3) | **No** | T1b: S16 D6.2 kept S:25 (row dropped); S20 D6.2 M to A (row 29) |
| E3 | S06, S08 D2.2 | Both S:50 (question 4) | **No** | T1a: no other card has owner wording |
| E4 | S23 D4.1 | R [50, 100] (question 9) | Yes | |
| E5 | S13 D4.3 | R [25, 100] (question 10) | Yes | |
| E6 | S19, S21 D6.1 | M to A; R to S:25 (question 5) | Yes | |
| E7, E8, E11-E14 | S17 D1.2; S22 D1.1/D1.2; S28 D6.2; S04 D5.2 vs D5.1; S04 D1.2; S26 network route | As proposed (question 11) | Yes | |
| E9 | Activity records (S03, S08, S19, S21, S30) | Not coded (question 7) | Yes | T2; reconciliation with label clarification 2 in section 1.3 |
| E10 | S03 D5.2 | No change (question 8) | Yes | T1c: S07, S18, S28 checked, no further change (section 2.4) |
| E15 | Five A/S0 cells | As proposed (question 6) | Yes | T7 |

### 2.4 Explicit-unknown and related wording that changes no cell
[evidence-backed for the quotes; the classification is by the named test]
- **S01**: "no independent penetration-test result" (no signal scores it, T2); "or broader inventory of identity
  permissions" (inventory remark, T1b; D4.1 stays S:25).
- **S02**: "or was accessed by an unauthorized reader" (misuse, scope ruling). "whether the actual secret value
  appeared in logs" is a condition: D5.2 stays M (unchanged).
- **S03**: "No evidence of external publication, key access history, or incident is supplied." Publication and
  incident are events (T1c); key access history is an event record (T2). No cell.
- **S05**: "Actual downloads, external retrieval of the key" (misuse).
- **S06**: "replacement workload" (fixed by AN, T4); "observed misuse" (event). Owner: row 26.
- **S07**: "No evidence of credential misuse or database contents is provided." Misuse is an event (T1c). "database
  contents" is a condition (D6.2), which is already M and is also marked unknown in AG ("its data and permission
  scope are not described"). No change.
- **S08**: "No current owner" (T1a; already S:50); "access log" (T2); "authorized exception" (the least-privilege
  cell is NA, need "None").
- **S09**: "renewal recovery plan" (no signal scores it).
- **S10**: "No new workload assignment" (fixed by AN, T4); "restoration arrangement" (recovery fixed by BC, T4);
  "additional activity" (event).
- **S12**: "does not establish persistence, a continuing attacker session, or external distribution" (events).
- **S16**: "No duration of retained rights" (least-privilege value 100 fixed by the Owner role and the ended
  activity, T4); "affected subscription asset inventory" (inventory remark, T1b; D6.2 stays S:25, see Q108).
- **S17**: "Actual usage of the elevated permissions is not specified" (use, an event; the need is stated).
- **S18**: "No evidence of successful malicious code execution or credential theft is supplied" (events, T1c).
- **S19**: "observed assumption events" (T2).
- **S20**: "No additional controls" (no signal scores it); "cluster resource inventory" (T1b; row 29).
- **S21**: "Access logs" (T2).
- **S22**: "whether anyone has reused a logged token" (misuse).
- **S23**: "does not establish that an external actor successfully retrieved the secret" (event).
- **S24**: "does not establish whether an external requester received or used the token" (event).
- **S25**: "No ... management-group-level authority is established" (observation form; BC states the subscription
  "is not the universal enterprise management-group apex").
- **S26**: network route (question 11). "No authorized-use exception is identified" falls under T8 (need "Not
  stated"); T1a is limited to the owner, so it is not read as a stated fact here, and no cell depends on it.
- **S28**: "No evidence of completed misuse" (event, T1c); "exact volume of accessible PAN records" (question 11; no
  change).
- **S30**: "No existing safeguards, change approvals" (no signal scores them); "transaction logs" (T2).

### 2.5 Outside this rule (no recode; disclosed)
The rule says what an unmentioned fact gets (A). It does not say that a mentioned **normal** fact must be S0. In the
data as coded [evidence-backed], A is also used where the card describes normal operation; for example, D2.1
(workload association) is A on 26 cards that describe an active workload, but S0 on S01. The researcher ruled these
cells are left as coded and disclosed (question 6). They should be included in the blind second coding.

## 3. Summary counts [evidence-backed, script on the data file]

### 3.1 Provenance totals
| Arm | A | S | S0 | M | R | NA | Cells |
|---|---|---|---|---|---|---|---|
| Arm 1 now | 362 | 100 | 14 | 28 | 3 | 3 | 510 |
| Arm 1 final | 344 | 98 | 12 | 46 | 7 | 3 | 510 |
| Arm 2 now | 345 | 100 | 14 | 45 | 3 | 3 | 510 |
| Arm 2 final | 327 | 98 | 12 | 63 | 7 | 3 | 510 |

Evidenced cells (S or S0), which are what the stress tests perturb: **114 now, 110 final**, in each arm.

### 3.2 Cells changed per signal (same in both arms; 34 per arm)
| Signal | Changed | Of which |
|---|---|---|
| D1.1 | 12 | 11 A to M (S11, S12, S14, S15, S16, S17, S19, S25, S27, S28, S30); 1 S0 to M (S22) |
| D1.2 | 6 | 5 A to M (S04, S11, S16, S17, S27); 1 S to R (S09) |
| D2.2 | 1 | 1 A to S:50 (S06) |
| D4.1 | 5 | 2 A to M (S21, S22); 1 A to R (S23); 2 S to R (S13, S29) |
| D4.2 | 3 | 2 S0 to A (S01, S25); 1 A to S0 (S24) |
| D4.3 | 1 | 1 S to R (S13) |
| D5.2 | 1 | 1 A to M (S04) |
| D5.3 | 2 | 1 S0 to A (S01); 1 A to S0 (S24) |
| D6.1 | 2 | 1 M to A (S19); 1 R to S:25 (S21) |
| D6.2 | 1 | 1 M to A (S20) |
| D1.3, D2.1, D2.3, D3.1, D3.2, D3.3, D5.1 | 0 | |

By transition: 19 A to M, 1 A to R, 4 S to R, 1 S0 to M, 1 A to S, 2 M to A, 1 R to S, 3 S0 to A, 2 A to S0.

Against the earlier proposal (36 cells): S01 D4.1, S08 D2.2 and S16 D6.2 are dropped; S06 D2.2 changes to S:50
instead of M; S20 D6.2 is added.

### 3.3 Gap and complete cards
| Arm | Complete now | Complete final | Complete to gap | Gap to complete |
|---|---|---|---|---|
| Arm 1 | 14 (S01 S03 S06 S10 S12 S13 S14 S16 S17 S18 S24 S25 S28 S30) | **6 (S01 S03 S06 S10 S18 S24)** | 8: S12 S13 S14 S16 S17 S25 S28 S30 | 0 |
| Arm 2 | 9 (S06 S10 S12 S13 S14 S16 S17 S28 S30) | **2 (S06 S10)** | 7: S12 S13 S14 S16 S17 S28 S30 | 0 |

Gap cards final: **24 in Arm 1, 28 in Arm 2.** S01, S03 and S18 are complete only in Arm 1 because their "Access
needed" reads "Not stated" (least-privilege cell M in Arm 2); S24 likewise. S20 and S29 stay gap cards (S20 through
D6.1, S29 through D4.1 and D4.3). The complete-card list differs from the earlier proposal (Arm 1: S03 S10 S18 S24;
Arm 2: S10) by adding S01 and S06 in Arm 1 and S06 in Arm 2.

### 3.4 Capability rule precondition [evidence-backed]
D4.1 and D4.2 both A or NA: now on S04, S21, S22 and S23; final on **S04 only** (S21 and S22 become M on D4.1, and
S23 becomes R). No card gains the precondition: the D4.2 code changes on S01 and S25 (S0 to A) leave D4.1 supported
on both. Whether the rule fires on S04 depends on its low likelihood level, which has not been computed.

## 4. Effect on the guide-based model
The guide model has no assumed-normal code; an unmentioned fact and a fact marked unknown are both U (rubric C1). So
the A-versus-M part of the rule changes no guide code [evidence-backed].

| Card | Guide code | Finding | Status |
|---|---|---|---|
| S04 | Exposure 7 [mech, store, share] | "external exposure ... not specified" (EL) is a fact the exposure factor uses; the guide's own rule C2 requires "p" | **7 to 7p**, accepted as a recorded coding fix under the frozen rubric (question 12); before and after reported |
| S01 | Privilege part Ctrl no, W 0, R 7 | Inventory remark | **No conflict** now: the v3 coding (T1b) and rubric C5 agree |
| S16, S20 | (no U from the inventory remarks) | Inventory remarks | No conflict: T1b and C5 agree |
| S06, S08 | Ownership 7, 8 | The guide's anchor 7 is "Owner left or unknown; orphaned" | **No conflict** now: both instruments score the orphaned condition (T1a) |
| S29 | Privilege part Ctrl no, W 5, R 3 | "No evidence of ... broader privileges is supplied" (EL). v3: R (question 2). C5 reads EL remarks as no U | **Remaining difference between the instruments.** C5 is not amended; the difference is reported |
| S28 | Read 7, Sensitivity 7 | "exact volume ... not supplied" | No change, consistent with question 11 |
| S03 | Exposure 7 | "No evidence of external publication" | No change, consistent with T1c |
| All others | U and p codes | Every p code has wording or a rubric rule behind it | No change |

## 5. Disclosure paragraph (for the paper)
> **Recode of the signal inputs after an audit.** After all models had been run on the 30 development cards, an
> independent audit of the signal codes (2026-11-14) found that the coding did not follow the stated rule. The data
> coded a fact that the card explicitly marked as unknown as missing only for capability and consequence signals.
> For credential, lifecycle and exposure signals, such facts had been coded as assumed normal (19 cells). Two
> supported cells sat next to wording that left their value open. Three missing or partial-range cells had no card
> wording marking anything unknown. The researcher then chose to apply one rule to every signal, rather than writing
> the practised convention down, because a convention that differs by signal would need its own justification and
> could read as shaping the results. Under the revised rule, a fact the card explicitly marks as unknown is missing
> (or a partial range where a stated fact sets a minimum); an unmentioned fact is assumed normal; and the
> least-privilege need follows the experiment arm when the card does not state it. Wording about unreported misuse,
> unsupplied activity records and unsupplied broader inventories is not treated as an unknown, and "no current
> owner is specified" is read as stating that the identity has no owner. The researcher ruled each borderline
> sentence after results existed, and each ruling was then written as a test and applied to every card. The recode
> changed 34 of 510 cells in each arm. It created 20 missing and 5 partial-range cells, removed two missing and one
> partial-range cell (net +18 missing, +4 partial ranges), recorded one stated orphaned owner as a supported value,
> and changed five codes between assumed normal and supported zero without changing any value. Complete-evidence
> cards fell from 14 to 6 in Arm 1 and from 9 to 2 in Arm 2. The recode was made **after results existed**, by a
> coder who was not blind to earlier outputs. The rule and every changed cell, with its quote, were written down
> before any model was re-run. The original data file is kept unchanged with its hash. Every affected analysis is
> reported before and after the recode. No model, rule, parameter or default changed. No blind second coder has yet
> checked the codes. The coding rule and the earlier card-level evidence labels differ on activity records, owner
> statements and inventory remarks; the labels were not changed.

## 6. What the implementer would do after the critic's check (request only; nothing done here)
1. Write a new version of the data file with the **34** cells in section 2.2 changed in both arms. Keep the current
   file unchanged under `docs/nhi-v3-reference/data/previous/` with its SHA-256, as was done for the S29 reissue.
   Correct the A legend ("Arm 1 baseline convention"): A is used in both arms.
2. Regenerate `expected_outputs.json` and `perturbation_expected.json` from the unchanged reference code, and add a
   changelog entry like the S29 one. The current v3 targets become old-data targets.
3. Apply the guide-based S04 correction (7 to 7p) in both the rubric score table and the transcribed codes, with the
   transcription test updated.
4. Re-run every analysis that reads these inputs into new result folders, before and after. Do not overwrite old
   folders.
5. Before showing any result, verify the section 3 counts from the new file: A/S/S0/M/R/NA = 344/98/12/46/7/3 (Arm 1)
   and 327/98/12/63/7/3 (Arm 2); complete cards S01 S03 S06 S10 S18 S24 (Arm 1) and S06 S10 (Arm 2); capability-rule
   precondition on S04 only.

## 7. Engagement with criticism
- [opinion] Applying the rule literally makes **credential-mechanism unknowns** count. Under v3, one missing
  likelihood signal pushes the upper likelihood to Very high (unknown-signal ceilings, 2026-11-11). Many more cards
  will show wide ranges driven by facts the card writers left out. The paper should say so rather than adjust the
  rule.
- [opinion] The three tests added after the researcher's rulings (T1a, T1b, T1c) each **reduce** the number of
  unknowns relative to the literal T1 list, and two of them were decided after results existed. They are applied to
  every card, and no output was consulted, but a reader could see them as softening the rule. The safeguard is that
  each is a wording test stated before re-running, with its full application listed (sections 2.2 to 2.4).
- [opinion] T1b's line between an inventory remark (S01) and an open condition (S29) is the weakest of the tests;
  the two sentences are close in form. The critic should check it, and the blind second coder will show whether
  others draw the line in the same place.
- [evidence-backed] Three changes remove unknowns (rows 27 to 29), and five swap A and S0. One raises a value (row
  26). None was selected to move any output; no output was consulted, but the coder is not blind (section 0).
