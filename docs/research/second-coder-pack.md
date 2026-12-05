# Blind second-coder pack for S01-S30

_Research-modeler, 2026-11-14. Status: **PROPOSED** (details the second-coding procedure in
`docs/research/arm-coding-rule-v2.md` section 7.2, which is part of P-066 and the researcher's one-principle ruling;
only the researcher marks a decision status). This file changes no data, Java, test, result or decision. No model was
run and no model output was read. Card text comes from `docs/nhi-v3-reference/data/review_cards.json` (SHA-256
`5cc75a81b023eea152a0bbca3cf98981209b01dc6db0d905412459815e1943aa`), copied by a `python3 -I` script so that it is
verbatim._

**This file has two parts.**
- **Part B (researcher only, directly below): DO NOT SEND.** It names the reference coding, the comparison method and
  the cells that will be reported one by one. Any of these would tell the coder where the existing coding is
  contested.
- **Part A (the coder packet): everything below the line `CODER PACKET STARTS HERE`.** Send only Part A, as a
  separate file, with no access to this repository.

## Glossary (used in both parts)
- **Card**: one written scenario (S01 to S30), with a title and eight fields.
- **Item** (in the coder packet) = **signal** (in the study): one of the 17 things coded on every card.
- **Cell**: one item on one card. 17 x 30 = 510 cells.
- Field abbreviations: IW identity and workload; CL credentials and lifecycle; AG access granted; AN access needed;
  ET exposure and trust; OB observed behaviour; BC business consequence; EL evidence limits.
- Coder codes: **S** stated value; **S0** stated absence (value 0); **R** explicitly unknown with a stated floor;
  **M** explicitly unknown (missing); **A** not mentioned (assumed normal, 0); **NA** not applicable; **NS** need not
  stated (D4.3 only, mechanical).
- **Reference coding**: the Arm 1 codes in `docs/nhi-v3-reference/data/scenarios_v3_signals_v2.json` (SHA-256
  `cdf2f0087368e4b7bb7294a69007f3ec65738b4456a2830a325097a7802c1e33`, commit `fac5b58`), produced under coding rule
  v2. Checked here: Arm 1 A/S/S0/M/R/NA = 348/100/12/43/4/3; NA only on S06, S08, S10 D4.3; the 17 cards whose AN
  field starts "Not stated" are S01, S02, S03, S04, S05, S07, S09, S11, S15, S18, S21, S22, S23, S24, S25, S26, S27.

Tags: **[evidence-backed]** = card text, data file, spec, rule file or arithmetic on them. **[opinion]** = my
judgement.

---

# PART B. RESEARCHER ONLY. DO NOT SEND.

## B1. What changed from the rule file to make the packet blind
The packet restates rule v2 (sections 1.1 and 1.2 of `arm-coding-rule-v2.md`) in plain language. These changes were
needed so that the coder cannot recover current codes. Each is a departure from the rule as written and is listed so
the researcher can accept or reject it [evidence-backed for what was changed; that each is needed is opinion].
1. **Every worked example naming a card is replaced** by an invented example (sections A3 and A4). The examples were
   checked by script against all 30 cards: no example sentence appears in any card (section B6).
2. **T3 mapping list paraphrased.** The rule's mapping list quotes card phrases (for example the phrase about
   resources reachable, the phrase about downstream impact). The packet gives the same mappings in general words.
   The mappings themselves are kept, because they are the rule; several of them come from specific rulings
   (configuration covers the credential's lifetime; impact opens both consequence items; an internal route between
   environments is boundary crossing). Agreement on those cells is therefore partly guided by the rule, which is the
   intended thing to measure.
3. **T5 instruction removed: "use the level the existing data give the same kind of stated fact on other cards".**
   A blind coder cannot follow it without seeing current codes. The packet tells the coder to use the anchors in the
   definitions sheet where they exist and otherwise their own judgement of the lowest level the stated words
   certainly meet, with a note saying no anchor exists. Consequence: **value and floor comparisons are secondary and
   partly measure the missing anchors (Q14, Q35, Q88), not only card wording.** The primary measure uses classes
   only, so it is not affected.
4. **Owner value removed.** Rule (6) and T2 fix the owner value at 50 by ruling. The packet keeps the reading (no
   current owner = stated fact) but not the number. Including 50 would hand the coder the value of the cells it
   governs.
5. **S0 example list removed.** T7's examples ("nonsensitive", "short-lived", "managed identity", "system-assigned",
   "holds no production data", "(verified)") are card words, and two of them encode a value convention that is not
   in SPEC_v3 (Q88a). The packet gives invented absence statements instead.
6. **Arms removed.** The least-privilege exception (rule (4), T8) is given as a mechanical code NS. Arm 1 and Arm 2
   follow from it mechanically.
7. **Titles.** Card titles are copied verbatim (they are part of the card text the experts saw), but the coder is
   told to code from the eight fields only. Rule v2 cites fields only [evidence-backed: every quote in section 2.2 of
   the rule file names a field]. Several titles state facts in compressed form (for example a title containing
   "Dormant" or "cluster-wide administrator role") [evidence-backed]. Alternative: strip titles from the packet
   (researcher's choice; section B5).
8. **"Not stated" kept literal.** Following the task instruction, any AN field that begins "Not stated" gives NS on
   D4.3, including the case where the field adds wording about exceptions (rule T8).

## B2. Pre-stated comparison (fixed before the coder's file exists)
_This section is the analysis plan for the second coding. It is written before any second-coder data exist and must
be committed before the packet is sent. Nothing in it may change after the coder's file arrives; any change is a new,
dated amendment labelled as made after the data were seen._

**What this measures.** Agreement between two coders applying the same written rule to the same cards: a measure
of **card-wording ambiguity and rule clarity** (inter-coder reliability). It is neither verification (implementation
agreement) nor validation (agreement with an independent reference of true risk). S01-S30 are the development
cards; the result says nothing about how well any model performs [evidence-backed for the definitions in
`CLAUDE.md`].

**Hypotheses.** None is tested. The study's own hypotheses are not shared with the coder. The rate is descriptive
[opinion: a pass/fail threshold would invite recoding to meet it, which the researcher's ruling forbids].

**Reference.** The Arm 1 codes in the reference coding file (glossary). The reference is not changed in response to
the result; any later recode is a new proposal, labelled as made after results existed (rule file section 7.2).

**Order of work.** (1) This file is committed. (2) The comparison script is written and committed, and run once on a
dummy file, before the packet is sent. (3) The coder returns the CSV. (4) The CSV is committed unchanged with its
SHA-256 before the script is run on it. (5) The script is run once; its output is saved under `results/` with the
commit, the two input hashes and the seed. Who writes the script is for the researcher to assign (it reads `results/`
inputs and outputs, so it is the implementer's area, not mine).

**Classes.** Every coder code and every reference code is mapped to one of four classes:

| Class | Coder codes | Reference codes |
|---|---|---|
| Evidenced | S, S0 | S, S0 |
| Unknown | M, R | M, R |
| Assumed normal | A | A |
| Not applicable | NA | NA |

NS is a coder code only; see "Mechanical cells".

**Mechanical cells.** The 17 D4.3 cells on the cards listed in the glossary are mechanical (reference A in Arm 1, M in
Arm 2, by the arm definition). They are excluded from the primary set. Reported separately: the number of these 17
cells the coder coded NS, and the number of the other 13 D4.3 cells the coder coded NS. A coder NS on any of the
other 13 cards is included in the primary set as a disagreement (NS matches no reference class).

**Primary outcome.** The **cell-level disagreement rate** over the 493 non-mechanical cells: the share of cells where
the coder's class differs from the reference class. Point estimate and a 95% interval.

**Secondary outcomes.**
1. **Cohen's kappa** (unweighted, four classes; Cohen 1960) on the same 493 cells, with a 95% interval. Kappa is
   reported because about two-thirds of reference cells are A (348 of 510 in Arm 1), so raw agreement is inflated by
   the common class; kappa can also be low when agreement is high under unbalanced classes (Feinstein and Cicchetti
   1990). Both are reported together with the class marginals of each coder.
2. **Per dimension (D1 to D6):** disagreement rate and kappa (D4 on 73 cells: D4.1, D4.2 on 30 cards each, D4.3 on
   the 13 non-mechanical cards).
3. **Per signal (17):** raw agreement, kappa and the 4 x 4 confusion table (D4.3 on 13 cells, others on 30). No
   intervals. Kappa is reported as "undefined" when chance agreement equals 1 (both coders use one class only on that
   signal), with the counts shown. _Per-signal kappa is an addition to the rule file's section 7.2, which named
   dimensions only._
4. **Card-level gap status:** for each card, "gap" if any of its 16 non-mechanical cells is in the Unknown class,
   else "complete", for each coder. Agreement out of 30 and the list of disagreeing cards.
5. **Values:** among cells both coders place in Evidenced, the share with different values (and the absolute
   difference in levels, 0 to 4). Among cells both place in Unknown, agreement on M versus R, and on the floor where
   both give R. Reported as secondary because most anchors are not written (section B1, item 3).
6. **Named cells, reported one by one** (rule file section 7.2, plus the normal-operation group defined here):
   S01 D4.1; S29 D4.1 and D4.3; S28 D6.2; S26 D4.2; D6.2 on S02, S08, S15, S16, S17, S18 and S20; S09 D1.2; S13 D4.1;
   S19 D1.1; S23 D4.1; S06 and S08 D2.2 (owner reading); and **D2.1 on all 30 cards** (this pack's pre-stated
   definition of "the normal-operation A cells of section 2.5", because the rule file names the group but not its
   cells). For each: both codes, both values, the coder's quoted sentence and note.

**Uncertainty.** Cells on one card share wording, so intervals use a **cluster bootstrap by card**: resample the 30
cards with replacement, B = 10,000, percentile 95% interval, seed **20261114**. Intervals are shown only for the
overall rate and kappa, and for dimensions with at least 8 cards having a non-A cell in either coding; counts
otherwise (rule file section 7.2).

**"Not sure" and incomplete answers.**
- Cells the coder marks `unsure = yes` keep the code given. Secondary: the disagreement rate on cells marked unsure
  and on cells not marked unsure, with their counts.
- A blank or invalid code (not one of S, S0, R, M, A, NA, NS) is a non-response. Primary: excluded from numerator and
  denominator, with the count reported. Sensitivity: counted as disagreements. If more than 5% of the 493 cells are
  non-responses, the coder is asked once, before any comparison is run, to complete them; the request and the reply
  are recorded [opinion on the 5% threshold].
- An S row with no value, or an R row with no floor, keeps its class for the primary outcome and is excluded from
  the value comparison.
- The file must have exactly 510 rows with unique card and signal pairs. A structural fault (wrong card or signal
  ID, duplicate pair) is returned to the coder to fix before any comparison is run.

**Decision rule.** None changes the coding. The result is reported in the paper as a measure of card-wording
ambiguity beside the disclosure in the rule file section 5. No interpretive labels ("substantial", "moderate") are
attached to kappa [opinion: such benchmarks are conventions, and with 30 cards per signal they would over-read small
counts].

**Arm 2.** Follows mechanically (the 17 mechanical cells become M); no separate comparison.

## B3. What would leak current codes (checked) [evidence-backed unless tagged]
- **Not in the packet:** reference codes, values or provenance; the rule file's cell list, rulings, sections 0, 1.3,
  2 to 8; the evidence labels; expected actions; Report 5 labels; model names, outputs, scores, arms; expert ratings;
  study hypotheses; the "expected_action_report5" field and the data-file titles (the data file's titles differ from
  the card titles and are not used).
- **Must not be sent with the packet:** `SPEC_v3.md` itself (its scope paragraph states the code of S02 D5.2); the
  repository; this Part B.
- **Residual cues, not removable [opinion on their size]:**
  - the rule's phrase forms (step 1) and mappings (step 3) were written from these 30 cards, so they fit the cards'
    wording more closely than they would fit new cards;
  - the invented examples have the same structure as the cases that raised each test (an example has to, to teach the
    test);
  - card titles (section B1, item 7);
  - the order of the 17 rows and the NS instruction tell the coder which item is mechanical, which is intended.
- **Repository exposure:** this file is in the repository next to the rule file and the reference coding. A coder with
  repository access is not blind. The packet must be sent as a separate file.

## B4. Pre-send checklist (for the researcher)
1. Commit this file (and the comparison script, step 2 of the order of work) before sending.
2. Extract Part A (from the line `CODER PACKET STARTS HERE` to the end) into a separate file; record its SHA-256 in the
   send record.
3. Choose a coder outside the design team: not the researcher, not an AI agent of this repository (rule file section
   7.2; P-063 for the lab cards). Record only a coder ID (`C2`) in the repository; keep the name outside it.
4. Ask the coder to confirm in writing, before starting, that they have not seen model outputs, the expert review, the
   evidence labels or the project files. Record the confirmation outside the repository, and note in the send record
   that it was obtained.
5. Do not answer questions about specific cards. Questions about the instructions may be answered in writing only,
   and every answer is logged and given to the coder as an addendum.

## B5. Choices for the researcher
1. Accept or change the blinding departures in section B1 (especially items 3, 4 and 7).
2. Titles: keep (as now, with "code from the fields only") or strip.
3. Accept the pre-stated comparison in section B2, including the additions to section 7.2: per-signal kappa, the NS
   handling, the non-response rule with its 5% threshold, the bootstrap seed, and D2.1 on all cards as the
   normal-operation group.

## B6. Example check [evidence-backed, script]
Every invented example sentence in Part A was searched (case-insensitive, whole sentence and its distinctive phrase)
against all 240 card fields and 30 titles; none occurs. Words shared with cards are generic (for example "token",
"permissions"). The script is in the session scratch area.

---

CODER PACKET STARTS HERE

# PART A. Coding instructions for an independent coder

## A1. What you are asked to do
You will read 30 short written cases ("cards"), S01 to S30. Each card describes one non-human identity (for example
a service account, an application identity or an automated agent) in eight fields. For each card you record, for
each of 17 items, what the card says about that item, using one of the codes below. There are 510 entries in all
(30 cards x 17 items).

Please:
- **Work alone.** Do not discuss the cards or your answers with anyone, and do not look anything up about them.
- **Use only this packet.** Code from the card text, these instructions and the definitions sheet (section A5).
- **Code from the eight fields only.** Each card has a title; the title is a label, not evidence. Do not code from it.
- **Quote, do not paraphrase.** For every entry other than "not mentioned", copy the sentence (or sentences) that
  decide it, word for word, and name the field it is in.
- **Write a note whenever you are unsure,** and mark the entry as unsure. Still choose the code you think fits best.
  An honest "unsure" is more useful than a confident guess.
- **Do not go back and change entries after you return the file.** You may revise while you are working.
- There is no right number of any code, and no time limit.

If something in these instructions is unclear, ask in writing. Any answer will be given in writing and also added to
the instructions for the record. Questions about how to code a particular card cannot be answered.

## A2. The codes
Each entry gets exactly one code.

| Code | Name | Use it when | Also record |
|---|---|---|---|
| **S** | Stated value | The card states a fact that fixes the item's level | The value: 0, 25, 50, 75 or 100 |
| **S0** | Stated absence | The card explicitly states that the risky condition is absent (a special case of "stated", value 0) | Value 0 |
| **M** | Explicitly unknown (missing) | The card explicitly says that the fact this item is about is unknown or not stated | Nothing |
| **R** | Partial, with a floor | As M, but another stated fact already shows a minimum level | The floor: 25, 50 or 75 (the top stays open) |
| **A** | Not mentioned (assumed normal) | The card does not mention the fact, or mentions it only in a way that fits the normal state | Nothing (optional note) |
| **NA** | Not applicable | Only for item D4.3, under the condition in the definitions sheet | The sentence that makes it so |
| **NS** | Need not stated | Only for item D4.3, when the card's "Access needed" field reads "Not stated" | The "Access needed" text |

Levels: every item is scored on the steps 0, 25, 50, 75 and 100. 0 means the risky condition is absent; a higher
number means a worse condition. These are ordered levels, not percentages.

## A3. The governing principle
> **An "unknown" phrase opens only the item whose subject it names. It does not open neighbouring items. Wording
> about whether an event happened is not an unknown.**

The full rule, in order:
1. If the card states a fact that fixes the item's level, code **S** at that level. If the card states the level and
   adds only that nothing further is stated or evidenced, the item is still **S** at the stated level.
2. If the card explicitly says that the fact this item is about is unknown or not stated, code **M**. If another
   stated fact already establishes a minimum level, code **R** with that floor.
3. If the card does not mention the fact, code **A**.
4. The one exception: for D4.3, if the "Access needed" field reads "Not stated", code **NS**, whatever else the card
   says.
5. Wording about whether misuse, an attack or any other event happened is neither coded as a fact nor as unknown,
   with one exception: code D3.1, D3.2 and D3.3 as **M** when the card says that the identity's use, or the record
   that would show its use, is unknown or not supplied. "Use" includes access to or retrieval of the credential by
   someone else. Wording that no unusual activity or misuse is described, reported or evidenced leaves them **A**.
6. A statement that no current owner is specified or identified is read as **stating** that the identity has no
   owner. That is a fact (code S for D2.2), not an unknown.
7. Not applicable (NA) is used only as the definitions sheet allows.

## A4. Steps to apply to every entry
Apply the steps in order. Steps 1 to 3 decide whether there is an unknown and which item it belongs to; steps 4 and 5
decide whether a stated level stands or becomes a floor; steps 6 to 8 cover entries with no unknown wording. All
examples below are invented for these instructions; none comes from the cards.

### Step 1. Is there explicit "unknown" wording?
These sentence forms **count** as explicit unknown wording:
- "[the / its] X is (or are) not specified / stated / described / supplied / provided / detailed / enumerated /
  itemized / further specified / further detailed / fully described";
- "X is (or are) unknown"; "X remain(s) unavailable"; "X remain(s) to be verified";
- "the record does not establish whether X";
- "with no stated X"; "with no X details provided"; "supplies no X"; "No X is specified / identified / provided /
  stated / supplied"; "No evidence of X is supplied / provided";
- "X, if any, ..." (the card does not say whether X exists).

These forms **do not count**. They are observations or stated facts; go to step 6 or 7:
- "No X is described / reported / observed / established" and "No X is stated to have occurred";
- "does not establish that [an event happened]" and "[an event] has not been verified";
- "has no X", "there is no X", "X does not apply", "not X".

Exception: "does not establish that [the identity was used, or its credential was accessed or retrieved by someone
else]" counts, for D3.1-D3.3 only (step 2).

_Examples._ "The token's expiry period is not stated." counts (step 2 decides what it is about). "No unusual sign-in
times are reported." does not count: it is an observation of normal behaviour. "The kiosk account has no shell
access." does not count: it is a stated fact.

### Step 2. Is the unknown about something an item scores?
Decide what X is. If one sentence lists several things, decide each one separately.
- **An event** (misuse, use by someone else, use of a permission, retrieval, download, publication, execution, export,
  change, the outcome of an attack, an incident): **not an unknown.** It codes nothing, except: if the unknown event
  is the identity's use, or access to or retrieval of its credential by someone else, code D3.1-D3.3 as M.
- **A record whose purpose is to show the identity's activity** (access logs, transaction logs, access history,
  records of sign-ins): if the card says it is unknown or not supplied, code D3.1-D3.3 as M. It opens no other item;
  D2.3 (dormancy) is coded from what the card says about activity, not from whether a log is supplied.
- **A fact that no item scores** (for example penetration tests, safeguards and controls, change approvals, recovery
  plans): codes nothing.
- **The owner:** rule 6. "No current owner is specified / identified" states that the identity has no owner, so D2.2
  is S. This applies to the owner only, not to other things listed in the same sentence.
- **A condition an item scores:** go to step 3.

_Example._ "The password rotation schedule, the hosting team's change approvals and whether a later clean-up job
ran are not specified." Three things: rotation is a condition (step 3, D1.2); change approvals are a fact no item
scores; whether the clean-up job ran is an event. Only D1.2 is opened.

_Example._ "The print-server account's sign-in history is not supplied." codes D3.1-D3.3 as M. "No unusual sign-in
times are reported." stays A.

### Step 3. Which item's subject does it name? Open that item only.
Match X to the item whose definition names it. Never open a neighbouring item because the two are related. Mappings
to use:
- the credential mechanism, the authentication method, how the identity signs in or authenticates: **D1.1 only**;
- rotation, validity period, expiry, renewal: **D1.2**;
- the credential's configuration or details in general, or a phrase that names the mechanism and the rotation together: **D1.1 and D1.2**
  (the phrase names both; "configuration" covers the credential's lifetime);
- the identity's permissions, access scope, privileges, or permissions "not enumerated": **D4.1**; and also **D4.3**
  when the card states the need (because D4.3 compares the grant with the need, the grant is part of D4.3's own
  subject);
- an internal network route between two environments: **D4.2** (boundary crossing), not D5.1;
- whether the credential has been exposed, or whether a secret value appeared somewhere others can read it: **D5.2**;
- which resources or assets are reachable, covered or affected, a list (inventory) of them, their business tier or
  their criticality: **D6.1 only**;
- what the asset contains, its data classification, what it holds, other copies of it: **D6.2 only**;
- the impact on what depends on it ("downstream impact"): **D6.1 and D6.2** (impact names both consequence items).

_Example._ "How the backup agent signs in is not described." Opens D1.1 only. D1.2 is coded from whatever else the
card says about validity and renewal (often A).

### Step 4. Does the phrase leave a stated level open?
If a field already states the item's level, the unknown phrase does **not** open it in two cases.
- **4a. Fixed by other facts.** Other stated facts fix the level, whatever X turns out to be. _Example:_ "No
  replacement host for the bot is specified" on a card whose "Access needed" field says "None. The bot was retired."
  The retirement already fixes the bot's workload association; the phrase does not open D2.1.
- **4b. Nothing further beyond a stated level.** A field states the level, and the phrase says only that nothing
  beyond it is stated or evidenced: "no broader ...", "no evidence of ... broader ...", "no exact ...". Code **S** at
  the stated level. _Example:_ AG: "The account can read one shared team calendar." EL: "No broader list of the
  account's permissions is supplied." D4.1 is S at the level of reading one calendar.
- **Limit on 4b (facts at the 0 level only).** The stated fact must meet a level above 0. If it meets only the 0
  level, it is not a "stated level" for 4b: use the last sentence of step 5, and the entry is **M**. _Example:_ AG:
  "The account has access to the ticketing tool; which actions it can take is not stated." Having access, with no
  action named, meets only the 0 level, so D4.1 is M.
- **Contrast: the level is open.** The phrase says that the **extent of the stated item itself** is unknown. Go to
  step 5. _Example:_ AG: "The account can list files in one storage folder; the widest folder scope it may reach is
  not specified." The extent of the stated grant is open, so D4.1 is R with the floor set by listing files.

### Step 5. Is there a stated floor?
A stated fact sets a floor at level v if, on its own, it meets the item's level v. Use the anchor texts in the
definitions sheet where they exist. Where the definitions sheet gives no anchor for that level, use your own judgement
of the lowest level the stated fact certainly meets, and write "no anchor" in the note. The entry becomes **R** with
floor v. If the only stated fact meets just the 0 level, there is no floor, and the entry is **M**.

_Example._ AG: "The account can read customer health records; its full permission scope is not specified." Reading
regulated data in clear text meets the D4.1 anchor at 50, and the extent of the grant is open, so D4.1 is R with
floor 50.

### Step 6. When does a stated fact rule out "not mentioned"?
Code **A** only if (a) the card does not mention the fact, or (b) the card mentions it only in a way that fits the 0
state (it describes normal operation, or says "No X is described"). If a stated fact meets a level above 0, the entry
is S when the fact fixes the level and R when the level is still open (and there is an unknown phrase, step 5).
Score each fact once, in the item whose definition fits it best. Do not score the root cause of a condition; score
the condition itself.

_Examples._ ET: "The report job's web endpoint is reachable from the internet." This is a stated fact above 0 for
D5.1, so D5.1 is not A. "The account was given too many rights because a template was copied" is a root cause: score
the rights (D4.1, D4.3), not the copying.

### Step 7. When is a value stated, and which value?
- **S** needs a card sentence that states the level, or a fact that meets an anchor. For the consequence of an asset
  (D6.2), the sentence must be about the asset or its data, not only about the larger scope that hosts it.
- When several levels fit the stated words, use **the lowest level the stated words certainly meet.** _Example:_ if
  the words fit 25 or 50 and only 25 is certain, record 25.
- With no unknown phrase that names the item, the result is a single value (S), not a floor (R). R only arises after
  an explicit unknown (rule 2).
- **S0** needs an explicit statement that the risky condition is absent. _Examples:_ "The print service has no route
  to the internet (verified)."; "The archive contains no personal data." A sentence that only describes normal
  operation (for example "A running payroll service uses the account.") is **not** an absence statement: code A and
  quote the sentence in the note.

### Step 8. The "Access needed: Not stated" instruction (item D4.3 only)
If the card's "Access needed" field reads "Not stated", code D4.3 as **NS** and copy the field text. Do this even when
the field adds wording about exceptions (for example "Not stated. No time-limited waiver is on file."). Do not code
D4.3 any other way on that card. When the need **is** stated, code D4.3 by steps 1 to 7 like any other item, and check
the not-applicable condition in the definitions sheet.

## A5. Definitions sheet (17 items)
_Item names and the anchor texts below are quoted from the study's written specification. The plain-language glosses in the
third column were written for this packet to help reading; they are not specification text. Where the anchor column
says "none written", no anchor text exists: use the general scale (0 = condition absent, higher = worse) and the
lowest level the stated words certainly meet, with "no anchor" in your note._

General: D4 items describe the identity; D6 items describe the asset; D4.3 describes the excess of what is granted
over what is needed. Do not score a root cause; score the identity's condition.

| Item | Name (specification) | Plain gloss (not specification text) | Anchor texts in the specification |
|---|---|---|---|
| D1.1 | Credential mechanism strength | How strong the way is in which the identity proves who it is (for example a password, a key, a certificate, a platform-issued identity) | None written |
| D1.2 | Credential validity and renewal (secrets, tokens and certificates) | How long the credential stays valid, and whether it is rotated or renewed | None written |
| D1.3 | Sharing and reuse | Whether the credential is shared between identities or workloads, or reused | None written |
| D2.1 | Workload association | Whether the identity is tied to a live workload that it serves | None written. The specification treats D2.1 at 75 or above as "no valid function" (in the D4.3 not-applicable rule below) |
| D2.2 | Ownership | Whether a responsible owner exists for the identity | None written |
| D2.3 | Dormancy | Whether the identity is inactive or unused while still able to authenticate | None written |
| D3.1 | Volume and rate | How much activity there is and how fast, compared with normal | None written |
| D3.2 | Sequence and tool-use deviation (includes AI agents' tool use) | Whether actions happen in an unusual order, or an agent uses tools outside its intended workflow | None written |
| D3.3 | Network location | Where the identity's activity comes from, compared with normal | None written |
| D4.1 | Permission depth | What the identity is allowed to do | **50:** "environment-scoped data-plane modification, or read access to sensitive or regulated cleartext. Whether that exceeds need is scored in D4.3, not here." Capability classes (named in the specification, without levels): C0 single action/resource; C1 bounded read; C2 data-plane modify; C3 infrastructure/access administration; C4 tenant/root administration |
| D4.2 | Boundary crossing | Whether the identity's access crosses a boundary between environments, tenants or lifecycle stages | None written |
| D4.3 | Least-privilege gap (granted versus required authority) | How far what is granted exceeds what the card says is needed | **0:** "No verified gap, or excess covered by an approved, time-bound exception". **25:** "Surplus within the required class (unused actions, broader scope, same class)". **50:** "One class above requirement, or sensitive/regulated read beyond need". **75:** "Administrative surplus: C3/C4 where requirement is C2 or below". **100:** "Escalation-capable surplus: can grant roles, consent, bindings or mint credentials". **Not applicable** "when the identity has no valid function (D2.1 ≥ 75 or a stated ended purpose)". In these cards, a need stated in the card counts as the requirement. If "Access needed" reads "Not stated": NS (step 8) |
| D5.1 | Network exposure | How exposed the identity's workload or endpoint is to outside networks | None written |
| D5.2 | Credential leakage | Whether the credential or secret itself is exposed, for example stored or shown where others can read it (a condition; whether anyone used it is an event) | None written |
| D5.3 | Federation and trust | Trust relationships that let other parties or identities act as, or through, this identity | None written |
| D6.1 | Target criticality | How critical the systems or resources the identity can reach are (for example their business tier) | None written |
| D6.2 | Asset consequence | How severe the consequence would be for the asset or data itself | **75:** "regulated or highly sensitive data whose exposure requires disclosure, penalties or a regulatory response. Describes the asset only; the identity's access is D4." |

## A6. Return format
Return **one CSV file** named `second-coding-C2.csv` (UTF-8, comma-separated, first row is the header, text fields in
double quotes; a double quote inside a text field is written twice). It must have **exactly 510 data rows**, one per
card and item, in card order (S01 to S30) and, within each card, in item order (D1.1 to D6.2). You may fill in the
tables in section A7 first and copy them into the CSV, or fill in the CSV directly.

| Column | Content | Allowed values |
|---|---|---|
| `coder_id` | Your coder ID, as given to you (not your name) | for example `C2` |
| `card_id` | Card | `S01` to `S30` |
| `item_id` | Item | `D1.1`, `D1.2`, `D1.3`, `D2.1`, `D2.2`, `D2.3`, `D3.1`, `D3.2`, `D3.3`, `D4.1`, `D4.2`, `D4.3`, `D5.1`, `D5.2`, `D5.3`, `D6.1`, `D6.2` |
| `code` | Your code | `S`, `S0`, `R`, `M`, `A`, `NA`, `NS` |
| `value` | The level, for S and S0 only | S: `0`, `25`, `50`, `75` or `100`; S0: `0`; otherwise empty |
| `floor` | The floor, for R only | `25`, `50` or `75`; otherwise empty |
| `field` | Field(s) of the quoted sentence(s) | `IW`, `CL`, `AG`, `AN`, `ET`, `OB`, `BC`, `EL`; several separated by `;` |
| `supporting_sentence` | The deciding sentence(s), copied word for word | Required for S, S0, R, M, NA and NS; for R give the unknown sentence and the floor sentence, separated by ` \|\| `; empty for A |
| `unsure` | Whether you are unsure | `yes` or `no` |
| `note` | Anything you want to say; for A, a sentence that describes normal operation; "no anchor" where step 5 or 7 needed your own judgement | free text, may be empty |

Field abbreviations: IW identity and workload; CL credentials and lifecycle; AG access granted; AN access needed; ET
exposure and trust; OB observed behaviour; BC business consequence; EL evidence limits.

Before returning, please check: 510 rows; every card and item pair once; every S has a value; every R has a floor;
every non-A row has a quoted sentence.

## A7. Coding sheets (one per card)
Each sheet gives the card text exactly as written, then a blank table. Column "Value or floor": the value for S or
S0, the floor for R, empty otherwise. Column "Supporting sentence": copied word for word, with its field. Column
"Note": start it with "unsure" when you are unsure (this becomes `unsure = yes` in the CSV).

### Card S01

**Title (label only, do not code from it):** Managed identity with bounded Key Vault access

- **Identity & workload.** A public-facing Azure App Service hosts an active marketing-catalog application using a system-assigned managed identity.
- **Credentials & lifecycle.** Authentication uses the Azure managed-identity mechanism.
- **Access granted.** The identity has Key Vault Secrets User access to one non-production Key Vault containing nonsensitive text configuration.
- **Access needed.** Not stated.
- **Exposure & trust.** The public-facing application has configured perimeter and edge-access restrictions. No validated bypass is described.
- **Observed behavior.** No runtime anomaly or unauthorized activity is described.
- **Business consequence.** The explicitly described resource is a bounded non-production configuration vault.
- **Evidence limits.** The application description supplies no independent penetration-test result or broader inventory of identity permissions.

| Item | Code | Value or floor | Supporting sentence (field) | Note |
|---|---|---|---|---|
| D1.1 Credential mechanism strength | | | | |
| D1.2 Credential validity and renewal | | | | |
| D1.3 Sharing and reuse | | | | |
| D2.1 Workload association | | | | |
| D2.2 Ownership | | | | |
| D2.3 Dormancy | | | | |
| D3.1 Volume and rate | | | | |
| D3.2 Sequence and tool-use deviation | | | | |
| D3.3 Network location | | | | |
| D4.1 Permission depth | | | | |
| D4.2 Boundary crossing | | | | |
| D4.3 Least-privilege gap | | | | |
| D5.1 Network exposure | | | | |
| D5.2 Credential leakage | | | | |
| D5.3 Federation and trust | | | | |
| D6.1 Target criticality | | | | |
| D6.2 Asset consequence | | | | |

### Card S02

**Title (label only, do not code from it):** Long-lived service-principal secret and logging path

- **Identity & workload.** A GitHub Actions workflow authenticates as an Azure service principal.
- **Credentials & lifecycle.** It uses a client secret with a ten-year expiration. No rotation has occurred for more than twelve months.
- **Access granted.** The permissions associated with the service principal are not specified.
- **Access needed.** Not stated.
- **Exposure & trust.** Secret masking is disabled. Workflow logs are exported to a central SIEM or log service that a wider internal engineering, IT, and security audience can read.
- **Observed behavior.** The available record does not establish whether the actual secret value appeared in logs or was accessed by an unauthorized reader.
- **Business consequence.** The resources reachable with this identity are not specified.
- **Evidence limits.** Log-content verification and effective reader authorization for the secret value remain unavailable.

| Item | Code | Value or floor | Supporting sentence (field) | Note |
|---|---|---|---|---|
| D1.1 Credential mechanism strength | | | | |
| D1.2 Credential validity and renewal | | | | |
| D1.3 Sharing and reuse | | | | |
| D2.1 Workload association | | | | |
| D2.2 Ownership | | | | |
| D2.3 Dormancy | | | | |
| D3.1 Volume and rate | | | | |
| D3.2 Sequence and tool-use deviation | | | | |
| D3.3 Network location | | | | |
| D4.1 Permission depth | | | | |
| D4.2 Boundary crossing | | | | |
| D4.3 Least-privilege gap | | | | |
| D5.1 Network exposure | | | | |
| D5.2 Credential leakage | | | | |
| D5.3 Federation and trust | | | | |
| D6.1 Target criticality | | | | |
| D6.2 Asset consequence | | | | |

### Card S03

**Title (label only, do not code from it):** Active private key in an internal Git repository

- **Identity & workload.** A corporate billing daemon authenticates using an active 2048-bit RSA private key.
- **Credentials & lifecycle.** The unencrypted private key is stored as a PEM file.
- **Access granted.** The daemon can create, change and delete billing records across production, but has no infrastructure or IAM rights.
- **Access needed.** Not stated.
- **Exposure & trust.** The PEM file is committed to an internal Git repository readable by the Domain Developers group (450 human users).
- **Observed behavior.** No use of the key by an unintended actor is described.
- **Business consequence.** The billing platform is Tier-1: many services depend on it, and an outage would halt billing for several hours.
- **Evidence limits.** No evidence of external publication, key access history, or incident is supplied.

| Item | Code | Value or floor | Supporting sentence (field) | Note |
|---|---|---|---|---|
| D1.1 Credential mechanism strength | | | | |
| D1.2 Credential validity and renewal | | | | |
| D1.3 Sharing and reuse | | | | |
| D2.1 Workload association | | | | |
| D2.2 Ownership | | | | |
| D2.3 Dormancy | | | | |
| D3.1 Volume and rate | | | | |
| D3.2 Sequence and tool-use deviation | | | | |
| D3.3 Network location | | | | |
| D4.1 Permission depth | | | | |
| D4.2 Boundary crossing | | | | |
| D4.3 Least-privilege gap | | | | |
| D5.1 Network exposure | | | | |
| D5.2 Credential leakage | | | | |
| D5.3 Federation and trust | | | | |
| D6.1 Target criticality | | | | |
| D6.2 Asset consequence | | | | |

### Card S04

**Title (label only, do not code from it):** One credential reused across twelve workloads

- **Identity & workload.** Twelve customer-processing workloads in separate business units use a multi-tenant data-synchronization pipeline.
- **Credentials & lifecycle.** The same static, complex symmetric database password is hardcoded into all twelve workloads.
- **Access granted.** The shared credential authenticates to a staging data warehouse.
- **Access needed.** Not stated.
- **Exposure & trust.** The password is shared across otherwise distinct workloads and organizational units.
- **Observed behavior.** No anomalous use or unauthorized login is described.
- **Business consequence.** The access target is a staging data warehouse used by customer-processing workflows.
- **Evidence limits.** Warehouse contents, credential rotation history, and external exposure are not specified.

| Item | Code | Value or floor | Supporting sentence (field) | Note |
|---|---|---|---|---|
| D1.1 Credential mechanism strength | | | | |
| D1.2 Credential validity and renewal | | | | |
| D1.3 Sharing and reuse | | | | |
| D2.1 Workload association | | | | |
| D2.2 Ownership | | | | |
| D2.3 Dormancy | | | | |
| D3.1 Volume and rate | | | | |
| D3.2 Sequence and tool-use deviation | | | | |
| D3.3 Network location | | | | |
| D4.1 Permission depth | | | | |
| D4.2 Boundary crossing | | | | |
| D4.3 Least-privilege gap | | | | |
| D5.1 Network exposure | | | | |
| D5.2 Credential leakage | | | | |
| D5.3 Federation and trust | | | | |
| D6.1 Target criticality | | | | |
| D6.2 Asset consequence | | | | |

### Card S05

**Title (label only, do not code from it):** Production API key retained in a public image

- **Identity & workload.** A production application uses an API gateway key during a container build process.
- **Credentials & lifecycle.** An active gateway key was included in an intermediate Docker image layer.
- **Access granted.** The key authenticates to a production API gateway; its API permissions are not detailed.
- **Access needed.** Not stated.
- **Exposure & trust.** The resulting image was pushed to an enterprise registry with its repository readable publicly.
- **Observed behavior.** No confirmed extraction or misuse of the key is described.
- **Business consequence.** The key belongs to a production API gateway.
- **Evidence limits.** Actual downloads, external retrieval of the key, and API-specific downstream impact are not specified.

| Item | Code | Value or floor | Supporting sentence (field) | Note |
|---|---|---|---|---|
| D1.1 Credential mechanism strength | | | | |
| D1.2 Credential validity and renewal | | | | |
| D1.3 Sharing and reuse | | | | |
| D2.1 Workload association | | | | |
| D2.2 Ownership | | | | |
| D2.3 Dormancy | | | | |
| D3.1 Volume and rate | | | | |
| D3.2 Sequence and tool-use deviation | | | | |
| D3.3 Network location | | | | |
| D4.1 Permission depth | | | | |
| D4.2 Boundary crossing | | | | |
| D4.3 Least-privilege gap | | | | |
| D5.1 Network exposure | | | | |
| D5.2 Credential leakage | | | | |
| D5.3 Federation and trust | | | | |
| D6.1 Target criticality | | | | |
| D6.2 Asset consequence | | | | |

### Card S06

**Title (label only, do not code from it):** Managed identity retained after host deletion

- **Identity & workload.** The analytics virtual machine vm-analytics-01 has been removed from the environment.
- **Credentials & lifecycle.** The separate user-assigned managed identity id-analytics-processor remains active in the directory.
- **Access granted.** The identity retains Storage Blob Data Contributor permissions on a production data lake.
- **Access needed.** None. The workload it served no longer exists.
- **Exposure & trust.** The workload originally associated with the identity no longer exists.
- **Observed behavior.** No authentication use after decommissioning is described.
- **Business consequence.** The retained access targets a production data lake, a Tier-2 production store. Lost data can be restored from backup within minutes.
- **Evidence limits.** No current owner, replacement workload, or observed misuse is specified.

| Item | Code | Value or floor | Supporting sentence (field) | Note |
|---|---|---|---|---|
| D1.1 Credential mechanism strength | | | | |
| D1.2 Credential validity and renewal | | | | |
| D1.3 Sharing and reuse | | | | |
| D2.1 Workload association | | | | |
| D2.2 Ownership | | | | |
| D2.3 Dormancy | | | | |
| D3.1 Volume and rate | | | | |
| D3.2 Sequence and tool-use deviation | | | | |
| D3.3 Network location | | | | |
| D4.1 Permission depth | | | | |
| D4.2 Boundary crossing | | | | |
| D4.3 Least-privilege gap | | | | |
| D5.1 Network exposure | | | | |
| D5.2 Credential leakage | | | | |
| D5.3 Federation and trust | | | | |
| D6.1 Target criticality | | | | |
| D6.2 Asset consequence | | | | |

### Card S07

**Title (label only, do not code from it):** Vault rotation failure and accepted stale credential

- **Identity & workload.** An automated HashiCorp Vault process rotates a database credential.
- **Credentials & lifecycle.** Rotation failed after a network security group change blocked egress to the database API. The database still accepts the old credential, now 60 days beyond its required retirement date.
- **Access granted.** The credential authenticates to the target database; its data and permission scope are not described.
- **Access needed.** Not stated.
- **Exposure & trust.** The rotation workflow depends on egress connectivity to the database API.
- **Observed behavior.** The rotation job exited without producing an alert.
- **Business consequence.** The affected resource is a database, with no stated business-criticality classification.
- **Evidence limits.** No evidence of credential misuse or database contents is provided.

| Item | Code | Value or floor | Supporting sentence (field) | Note |
|---|---|---|---|---|
| D1.1 Credential mechanism strength | | | | |
| D1.2 Credential validity and renewal | | | | |
| D1.3 Sharing and reuse | | | | |
| D2.1 Workload association | | | | |
| D2.2 Ownership | | | | |
| D2.3 Dormancy | | | | |
| D3.1 Volume and rate | | | | |
| D3.2 Sequence and tool-use deviation | | | | |
| D3.3 Network location | | | | |
| D4.1 Permission depth | | | | |
| D4.2 Boundary crossing | | | | |
| D4.3 Least-privilege gap | | | | |
| D5.1 Network exposure | | | | |
| D5.2 Credential leakage | | | | |
| D5.3 Federation and trust | | | | |
| D6.1 Target criticality | | | | |
| D6.2 Asset consequence | | | | |

### Card S08

**Title (label only, do not code from it):** Vendor integration identity retained after termination

- **Identity & workload.** An external consultancy contract has expired and was offboarded in the HR system.
- **Credentials & lifecycle.** The associated application registration and service principal, app-vendor-audit, remain enabled with valid client secrets.
- **Access granted.** The integration identity retains Contributor permissions.
- **Access needed.** None. The contract has ended and no authorized workload remains.
- **Exposure & trust.** Deprovisioning missed the identity because its ownership tag was absent. No current authorized workload association remains.
- **Observed behavior.** No post-contract authentication activity is described.
- **Business consequence.** The cloud resources covered by Contributor permissions are not itemized.
- **Evidence limits.** No current owner, access log, or authorized exception is identified.

| Item | Code | Value or floor | Supporting sentence (field) | Note |
|---|---|---|---|---|
| D1.1 Credential mechanism strength | | | | |
| D1.2 Credential validity and renewal | | | | |
| D1.3 Sharing and reuse | | | | |
| D2.1 Workload association | | | | |
| D2.2 Ownership | | | | |
| D2.3 Dormancy | | | | |
| D3.1 Volume and rate | | | | |
| D3.2 Sequence and tool-use deviation | | | | |
| D3.3 Network location | | | | |
| D4.1 Permission depth | | | | |
| D4.2 Boundary crossing | | | | |
| D4.3 Least-privilege gap | | | | |
| D5.1 Network exposure | | | | |
| D5.2 Credential leakage | | | | |
| D5.3 Federation and trust | | | | |
| D6.1 Target criticality | | | | |
| D6.2 Asset consequence | | | | |

### Card S09

**Title (label only, do not code from it):** Failed certificate renewal with valid certificate

- **Identity & workload.** A production API authenticates using a certificate.
- **Credentials & lifecycle.** The certificate-renewal process failed. The deployed certificate remains unexpired and is still accepted for authentication.
- **Access granted.** The API account permissions are not supplied.
- **Access needed.** Not stated.
- **Exposure & trust.** No certificate-validation bypass is described.
- **Observed behavior.** Production API authentication continues to succeed.
- **Business consequence.** A Tier-2 standalone production API depends on the certificate; an outage could be recovered within minutes by redeploying.
- **Evidence limits.** Remaining validity period, renewal recovery plan, and access scope are not specified.

| Item | Code | Value or floor | Supporting sentence (field) | Note |
|---|---|---|---|---|
| D1.1 Credential mechanism strength | | | | |
| D1.2 Credential validity and renewal | | | | |
| D1.3 Sharing and reuse | | | | |
| D2.1 Workload association | | | | |
| D2.2 Ownership | | | | |
| D2.3 Dormancy | | | | |
| D3.1 Volume and rate | | | | |
| D3.2 Sequence and tool-use deviation | | | | |
| D3.3 Network location | | | | |
| D4.1 Permission depth | | | | |
| D4.2 Boundary crossing | | | | |
| D4.3 Least-privilege gap | | | | |
| D5.1 Network exposure | | | | |
| D5.2 Credential leakage | | | | |
| D5.3 Federation and trust | | | | |
| D6.1 Target criticality | | | | |
| D6.2 Asset consequence | | | | |

### Card S10

**Title (label only, do not code from it):** Dormant development identity with production write rights

- **Identity & workload.** A development data-migration project finished and its compute cluster was permanently shut down.
- **Credentials & lifecycle.** Its associated service account remains present.
- **Access granted.** A legacy cross-subscription role grants the account write entitlements to a production cold-storage archive vault.
- **Access needed.** None. The migration project is complete.
- **Exposure & trust.** The account retains a production permission after its development workload ended.
- **Observed behavior.** Identity telemetry records zero sign-in attempts for fourteen consecutive months.
- **Business consequence.** The entitlement affects a Tier-2 production archive vault; lost objects can be restored within minutes.
- **Evidence limits.** No new workload assignment, restoration arrangement, or additional activity is specified.

| Item | Code | Value or floor | Supporting sentence (field) | Note |
|---|---|---|---|---|
| D1.1 Credential mechanism strength | | | | |
| D1.2 Credential validity and renewal | | | | |
| D1.3 Sharing and reuse | | | | |
| D2.1 Workload association | | | | |
| D2.2 Ownership | | | | |
| D2.3 Dormancy | | | | |
| D3.1 Volume and rate | | | | |
| D3.2 Sequence and tool-use deviation | | | | |
| D3.3 Network location | | | | |
| D4.1 Permission depth | | | | |
| D4.2 Boundary crossing | | | | |
| D4.3 Least-privilege gap | | | | |
| D5.1 Network exposure | | | | |
| D5.2 Credential leakage | | | | |
| D5.3 Federation and trust | | | | |
| D6.1 Target criticality | | | | |
| D6.2 Asset consequence | | | | |

### Card S11

**Title (label only, do not code from it):** Short-lived token-request burst in shared service

- **Identity & workload.** A service principal supports a shared Tier-1 production service used by multiple downstream applications.
- **Credentials & lifecycle.** The service principal requests authentication tokens; its credential mechanism and rotation are not described.
- **Access granted.** Downstream API permissions are not enumerated.
- **Access needed.** Not stated.
- **Exposure & trust.** No external disclosure path is described.
- **Observed behavior.** A connection-pooling malfunction produced a token-request rate approximately twelve times the baseline for ten minutes. The burst ended, and no unauthorized API actions were observed after token issuance.
- **Business consequence.** The shared service supports several production business lines and has an RTO below one hour.
- **Evidence limits.** No actual transaction interruption or continuing anomalous activity is reported.

| Item | Code | Value or floor | Supporting sentence (field) | Note |
|---|---|---|---|---|
| D1.1 Credential mechanism strength | | | | |
| D1.2 Credential validity and renewal | | | | |
| D1.3 Sharing and reuse | | | | |
| D2.1 Workload association | | | | |
| D2.2 Ownership | | | | |
| D2.3 Dormancy | | | | |
| D3.1 Volume and rate | | | | |
| D3.2 Sequence and tool-use deviation | | | | |
| D3.3 Network location | | | | |
| D4.1 Permission depth | | | | |
| D4.2 Boundary crossing | | | | |
| D4.3 Least-privilege gap | | | | |
| D5.1 Network exposure | | | | |
| D5.2 Credential leakage | | | | |
| D5.3 Federation and trust | | | | |
| D6.1 Target criticality | | | | |
| D6.2 Asset consequence | | | | |

### Card S12

**Title (label only, do not code from it):** AI-agent calls outside its intended tool workflow

- **Identity & workload.** A customer-support AI agent operates using an application service identity. Its approved workflow is document summarization.
- **Credentials & lifecycle.** The service identity authentication mechanism is not described.
- **Access granted.** The agent has integration tools capable of looking up internal directory schemas and employee system paths.
- **Access needed.** Document summarization, its approved workflow.
- **Exposure & trust.** An inbound retail request contained instructions unrelated to the approved summarization task.
- **Observed behavior.** Execution telemetry records agent tool calls to directory-schema lookup and employee-path enumeration outside its normal workflow.
- **Business consequence.** The targeted objects are internal directory metadata and employee system paths, held in a Tier-2 production service. They are not regulated records.
- **Evidence limits.** The record does not establish persistence, a continuing attacker session, or external distribution of the returned information.

| Item | Code | Value or floor | Supporting sentence (field) | Note |
|---|---|---|---|---|
| D1.1 Credential mechanism strength | | | | |
| D1.2 Credential validity and renewal | | | | |
| D1.3 Sharing and reuse | | | | |
| D2.1 Workload association | | | | |
| D2.2 Ownership | | | | |
| D2.3 Dormancy | | | | |
| D3.1 Volume and rate | | | | |
| D3.2 Sequence and tool-use deviation | | | | |
| D3.3 Network location | | | | |
| D4.1 Permission depth | | | | |
| D4.2 Boundary crossing | | | | |
| D4.3 Least-privilege gap | | | | |
| D5.1 Network exposure | | | | |
| D5.2 Credential leakage | | | | |
| D5.3 Federation and trust | | | | |
| D6.1 Target criticality | | | | |
| D6.2 Asset consequence | | | | |

### Card S13

**Title (label only, do not code from it):** Unusual high-volume secret lookup sequence

- **Identity & workload.** A managed identity belongs to a backend payment-gateway service.
- **Credentials & lifecycle.** The service normally reads three database connection strings at container startup.
- **Access granted.** The identity can perform Key Vault secret lookups; its maximum allowed secret scope is not specified.
- **Access needed.** Three database connection strings, read once at container startup.
- **Exposure & trust.** No public secret-disclosure path is described.
- **Observed behavior.** Telemetry records forty-five lookups for unrelated application secrets in alphabetical order over thirty seconds, substantially above the normal lookup pattern.
- **Business consequence.** The associated workload is a Tier-1 payment-gateway backend; losing it would halt payment processing for hours.
- **Evidence limits.** No verified exfiltration destination, unauthorized user, or confirmed secret reuse is described.

| Item | Code | Value or floor | Supporting sentence (field) | Note |
|---|---|---|---|---|
| D1.1 Credential mechanism strength | | | | |
| D1.2 Credential validity and renewal | | | | |
| D1.3 Sharing and reuse | | | | |
| D2.1 Workload association | | | | |
| D2.2 Ownership | | | | |
| D2.3 Dormancy | | | | |
| D3.1 Volume and rate | | | | |
| D3.2 Sequence and tool-use deviation | | | | |
| D3.3 Network location | | | | |
| D4.1 Permission depth | | | | |
| D4.2 Boundary crossing | | | | |
| D4.3 Least-privilege gap | | | | |
| D5.1 Network exposure | | | | |
| D5.2 Credential leakage | | | | |
| D5.3 Federation and trust | | | | |
| D6.1 Target criticality | | | | |
| D6.2 Asset consequence | | | | |

### Card S14

**Title (label only, do not code from it):** Backup cleanup defect targeting sole recovery archive

- **Identity & workload.** A backup-rotation script is configured to clean up temporary storage paths.
- **Credentials & lifecycle.** The script runs under an automation identity; its credential mechanism is not specified.
- **Access granted.** The identity has effective administrative delete permissions over a protected production recovery archive.
- **Access needed.** Cleanup of temporary storage paths.
- **Exposure & trust.** A path-parsing defect causes the script to resolve its cleanup target to the recovery archive instead of the temporary directory.
- **Observed behavior.** The defect exposes a deletion path to the recovery archive. No completed deletion of that archive is reported.
- **Business consequence.** The recovery archive is the only authoritative recovery copy. No independent immutable or offsite replica exists.
- **Evidence limits.** Execution of the defective cleanup operation against the archive has not been verified.

| Item | Code | Value or floor | Supporting sentence (field) | Note |
|---|---|---|---|---|
| D1.1 Credential mechanism strength | | | | |
| D1.2 Credential validity and renewal | | | | |
| D1.3 Sharing and reuse | | | | |
| D2.1 Workload association | | | | |
| D2.2 Ownership | | | | |
| D2.3 Dormancy | | | | |
| D3.1 Volume and rate | | | | |
| D3.2 Sequence and tool-use deviation | | | | |
| D3.3 Network location | | | | |
| D4.1 Permission depth | | | | |
| D4.2 Boundary crossing | | | | |
| D4.3 Least-privilege gap | | | | |
| D5.1 Network exposure | | | | |
| D5.2 Credential leakage | | | | |
| D5.3 Federation and trust | | | | |
| D6.1 Target criticality | | | | |
| D6.2 Asset consequence | | | | |

### Card S15

**Title (label only, do not code from it):** Credential-like outbound packet blocked at perimeter

- **Identity & workload.** A containerized microservice communicates with an external logging endpoint.
- **Credentials & lifecycle.** The exact authentication mechanism of the microservice is not specified.
- **Access granted.** The microservice operates with an internal infrastructure token; the token permissions are not enumerated.
- **Access needed.** Not stated.
- **Exposure & trust.** The third-party logging endpoint is not approved. Perimeter instrumentation detected an outbound packet containing a string matching the internal token.
- **Observed behavior.** The perimeter firewall blocked and terminated the outbound packet before the external endpoint received it.
- **Business consequence.** The token is associated with internal infrastructure, with no asset-criticality details provided.
- **Evidence limits.** No successful external delivery, subsequent token use, or attacker attribution is established.

| Item | Code | Value or floor | Supporting sentence (field) | Note |
|---|---|---|---|---|
| D1.1 Credential mechanism strength | | | | |
| D1.2 Credential validity and renewal | | | | |
| D1.3 Sharing and reuse | | | | |
| D2.1 Workload association | | | | |
| D2.2 Ownership | | | | |
| D2.3 Dormancy | | | | |
| D3.1 Volume and rate | | | | |
| D3.2 Sequence and tool-use deviation | | | | |
| D3.3 Network location | | | | |
| D4.1 Permission depth | | | | |
| D4.2 Boundary crossing | | | | |
| D4.3 Least-privilege gap | | | | |
| D5.1 Network exposure | | | | |
| D5.2 Credential leakage | | | | |
| D5.3 Federation and trust | | | | |
| D6.1 Target criticality | | | | |
| D6.2 Asset consequence | | | | |

### Card S16

**Title (label only, do not code from it):** Subscription Owner assignment retained after troubleshooting

- **Identity & workload.** A cloud-infrastructure health-monitoring application uses a service principal.
- **Credentials & lifecycle.** Credential and rotation details are not specified.
- **Access granted.** The principal was granted the built-in Owner role at the root subscription level for emergency troubleshooting. The assignment remained after the activity ended.
- **Access needed.** Read-only metrics queries.
- **Exposure & trust.** The application code ordinarily performs read-only metrics queries.
- **Observed behavior.** No administrative operation or misuse of the Owner role is described.
- **Business consequence.** The permission applies across the root subscription, which hosts Tier-1 shared services.
- **Evidence limits.** No duration of retained rights or affected subscription asset inventory is stated.

| Item | Code | Value or floor | Supporting sentence (field) | Note |
|---|---|---|---|---|
| D1.1 Credential mechanism strength | | | | |
| D1.2 Credential validity and renewal | | | | |
| D1.3 Sharing and reuse | | | | |
| D2.1 Workload association | | | | |
| D2.2 Ownership | | | | |
| D2.3 Dormancy | | | | |
| D3.1 Volume and rate | | | | |
| D3.2 Sequence and tool-use deviation | | | | |
| D3.3 Network location | | | | |
| D4.1 Permission depth | | | | |
| D4.2 Boundary crossing | | | | |
| D4.3 Least-privilege gap | | | | |
| D5.1 Network exposure | | | | |
| D5.2 Credential leakage | | | | |
| D5.3 Federation and trust | | | | |
| D6.1 Target criticality | | | | |
| D6.2 Asset consequence | | | | |

### Card S17

**Title (label only, do not code from it):** Room-booking application with tenant-wide directory writes

- **Identity & workload.** An internal room-booking application looks up user profiles.
- **Credentials & lifecycle.** Application credential configuration is not specified.
- **Access granted.** The registration has application-level Directory.ReadWrite.All and RoleManagement.ReadWrite.Directory permissions, beyond its profile-lookup function.
- **Access needed.** User-profile lookup. No approved exception exists for directory or role-management writes.
- **Exposure & trust.** No approved exception is recorded for the directory-or role-management write scopes.
- **Observed behavior.** No unauthorized directory modification is described.
- **Business consequence.** The permissions affect the authoritative corporate production directory used by downstream authentication services.
- **Evidence limits.** Actual usage of the elevated permissions is not specified.

| Item | Code | Value or floor | Supporting sentence (field) | Note |
|---|---|---|---|---|
| D1.1 Credential mechanism strength | | | | |
| D1.2 Credential validity and renewal | | | | |
| D1.3 Sharing and reuse | | | | |
| D2.1 Workload association | | | | |
| D2.2 Ownership | | | | |
| D2.3 Dormancy | | | | |
| D3.1 Volume and rate | | | | |
| D3.2 Sequence and tool-use deviation | | | | |
| D3.3 Network location | | | | |
| D4.1 Permission depth | | | | |
| D4.2 Boundary crossing | | | | |
| D4.3 Least-privilege gap | | | | |
| D5.1 Network exposure | | | | |
| D5.2 Credential leakage | | | | |
| D5.3 Federation and trust | | | | |
| D6.1 Target criticality | | | | |
| D6.2 Asset consequence | | | | |

### Card S18

**Title (label only, do not code from it):** Domain Admin identity on a shared CI/CD runner

- **Identity & workload.** A self-hosted CI/CD runner executes background orchestration tasks in the production Active Directory forest-root domain.
- **Credentials & lifecycle.** The orchestration service runs under a Domain Admin group account rather than a local-only machine administrator.
- **Access granted.** Domain Admin membership provides directory-wide control of users, groups, systems, Group Policy, domain controllers, and privileged domain memberships.
- **Access needed.** Not stated.
- **Exposure & trust.** The runner processes pull-request code from lower-trust developer environments. A hybrid runner route connects that execution context to the privileged environment.
- **Observed behavior.** No completed privilege escalation or domain modification is described.
- **Business consequence.** The forest-root directory is the production enterprise authentication control plane.
- **Evidence limits.** No evidence of successful malicious code execution or credential theft is supplied.

| Item | Code | Value or floor | Supporting sentence (field) | Note |
|---|---|---|---|---|
| D1.1 Credential mechanism strength | | | | |
| D1.2 Credential validity and renewal | | | | |
| D1.3 Sharing and reuse | | | | |
| D2.1 Workload association | | | | |
| D2.2 Ownership | | | | |
| D2.3 Dormancy | | | | |
| D3.1 Volume and rate | | | | |
| D3.2 Sequence and tool-use deviation | | | | |
| D3.3 Network location | | | | |
| D4.1 Permission depth | | | | |
| D4.2 Boundary crossing | | | | |
| D4.3 Least-privilege gap | | | | |
| D5.1 Network exposure | | | | |
| D5.2 Credential leakage | | | | |
| D5.3 Federation and trust | | | | |
| D6.1 Target criticality | | | | |
| D6.2 Asset consequence | | | | |

### Card S19

**Title (label only, do not code from it):** Wildcard cross-account role trust

- **Identity & workload.** An AWS IAM role supports cross-account monitoring data collection.
- **Credentials & lifecycle.** The role-assumption credential mechanism is not further specified.
- **Access granted.** The role grants read-only access to one target storage bucket.
- **Access needed.** Cross-account monitoring data collection.
- **Exposure & trust.** Its trust policy permits a wildcard principal and uses a weak, nonvalidated ExternalId condition.
- **Observed behavior.** No unauthorized role assumption is described.
- **Business consequence.** The stated authorization target is a single bucket.
- **Evidence limits.** The bucket data classification and observed assumption events are not supplied.

| Item | Code | Value or floor | Supporting sentence (field) | Note |
|---|---|---|---|---|
| D1.1 Credential mechanism strength | | | | |
| D1.2 Credential validity and renewal | | | | |
| D1.3 Sharing and reuse | | | | |
| D2.1 Workload association | | | | |
| D2.2 Ownership | | | | |
| D2.3 Dormancy | | | | |
| D3.1 Volume and rate | | | | |
| D3.2 Sequence and tool-use deviation | | | | |
| D3.3 Network location | | | | |
| D4.1 Permission depth | | | | |
| D4.2 Boundary crossing | | | | |
| D4.3 Least-privilege gap | | | | |
| D5.1 Network exposure | | | | |
| D5.2 Credential leakage | | | | |
| D5.3 Federation and trust | | | | |
| D6.1 Target criticality | | | | |
| D6.2 Asset consequence | | | | |

### Card S20

**Title (label only, do not code from it):** Monitoring daemon with cluster-wide administrator role

- **Identity & workload.** A Kubernetes monitoring daemonset collects metrics from one namespace.
- **Credentials & lifecycle.** The daemonset uses its Kubernetes service-account identity.
- **Access granted.** A ClusterRoleBinding grants that service account the global cluster-admin role.
- **Access needed.** Metrics collection from one namespace.
- **Exposure & trust.** The role spans the cluster rather than the namespace required for metrics collection.
- **Observed behavior.** No administrative action by the daemonset is described.
- **Business consequence.** The permissions apply cluster-wide; the cluster business tier is not specified.
- **Evidence limits.** No additional controls or cluster resource inventory is provided.

| Item | Code | Value or floor | Supporting sentence (field) | Note |
|---|---|---|---|---|
| D1.1 Credential mechanism strength | | | | |
| D1.2 Credential validity and renewal | | | | |
| D1.3 Sharing and reuse | | | | |
| D2.1 Workload association | | | | |
| D2.2 Ownership | | | | |
| D2.3 Dormancy | | | | |
| D3.1 Volume and rate | | | | |
| D3.2 Sequence and tool-use deviation | | | | |
| D3.3 Network location | | | | |
| D4.1 Permission depth | | | | |
| D4.2 Boundary crossing | | | | |
| D4.3 Least-privilege gap | | | | |
| D5.1 Network exposure | | | | |
| D5.2 Credential leakage | | | | |
| D5.3 Federation and trust | | | | |
| D6.1 Target criticality | | | | |
| D6.2 Asset consequence | | | | |

### Card S21

**Title (label only, do not code from it):** Active database credentials retrievable from public directory

- **Identity & workload.** A production database is accessed using a service-account username and password.
- **Credentials & lifecycle.** The password is an active system-generated symmetric credential, confirmed to authenticate to the production database.
- **Access granted.** The credential grants database access; specific database permissions are not detailed.
- **Access needed.** Not stated.
- **Exposure & trust.** A config.json file containing the plaintext username and password sits in a web-server directory that anonymous internet users can download over HTTP.
- **Observed behavior.** No external user is stated to have used the credentials.
- **Business consequence.** The target is a production database.
- **Evidence limits.** Access logs, database contents, and downstream permissions are not supplied.

| Item | Code | Value or floor | Supporting sentence (field) | Note |
|---|---|---|---|---|
| D1.1 Credential mechanism strength | | | | |
| D1.2 Credential validity and renewal | | | | |
| D1.3 Sharing and reuse | | | | |
| D2.1 Workload association | | | | |
| D2.2 Ownership | | | | |
| D2.3 Dormancy | | | | |
| D3.1 Volume and rate | | | | |
| D3.2 Sequence and tool-use deviation | | | | |
| D3.3 Network location | | | | |
| D4.1 Permission depth | | | | |
| D4.2 Boundary crossing | | | | |
| D4.3 Least-privilege gap | | | | |
| D5.1 Network exposure | | | | |
| D5.2 Credential leakage | | | | |
| D5.3 Federation and trust | | | | |
| D6.1 Target criticality | | | | |
| D6.2 Asset consequence | | | | |

### Card S22

**Title (label only, do not code from it):** Service-principal bearer tokens in shared operations logs

- **Identity & workload.** A backend integration service signs in to a downstream API as a service principal and receives bearer tokens to call it.
- **Credentials & lifecycle.** Each bearer token is valid for one hour; the service requests a new one as it runs. How the service principal itself authenticates is not described.
- **Access granted.** The API permissions the tokens carry are not stated.
- **Access needed.** Not stated.
- **Exposure & trust.** The service writes each raw token to a central log database, kept for 365 days and readable by all internal IT staff. Because every new token is logged, a valid token is always present in the logs. The logs hold only this service principal’s tokens, not user session tokens.
- **Observed behavior.** No use of the logged tokens by anyone other than the service is reported.
- **Business consequence.** What the downstream API holds or controls is not stated.
- **Evidence limits.** Token permissions, the importance of the downstream API, and whether anyone has reused a logged token are unknown.

| Item | Code | Value or floor | Supporting sentence (field) | Note |
|---|---|---|---|---|
| D1.1 Credential mechanism strength | | | | |
| D1.2 Credential validity and renewal | | | | |
| D1.3 Sharing and reuse | | | | |
| D2.1 Workload association | | | | |
| D2.2 Ownership | | | | |
| D2.3 Dormancy | | | | |
| D3.1 Volume and rate | | | | |
| D3.2 Sequence and tool-use deviation | | | | |
| D3.3 Network location | | | | |
| D4.1 Permission depth | | | | |
| D4.2 Boundary crossing | | | | |
| D4.3 Least-privilege gap | | | | |
| D5.1 Network exposure | | | | |
| D5.2 Credential leakage | | | | |
| D5.3 Federation and trust | | | | |
| D6.1 Target criticality | | | | |
| D6.2 Asset consequence | | | | |

### Card S23

**Title (label only, do not code from it):** Public pull-request workflow with deployment-secret access

- **Identity & workload.** A public GitHub repository runs automated tests using a pull_request_target workflow.
- **Credentials & lifecycle.** Deployment secrets include a standard system-generated symmetric client secret.
- **Access granted.** Code submitted through an external fork can run in main-repository workflow context with access to high-privilege deployment secrets.
- **Access needed.** Not stated.
- **Exposure & trust.** The workflow makes sensitive CI/CD context available to untrusted pull-request code. The deployed workload endpoint uses protected edge routing.
- **Observed behavior.** No completed public disclosure or misuse of the deployment secret is described.
- **Business consequence.** The secret supports deployment operations; the target environment and data classes are not further detailed.
- **Evidence limits.** The record does not establish that an external actor successfully retrieved the secret.

| Item | Code | Value or floor | Supporting sentence (field) | Note |
|---|---|---|---|---|
| D1.1 Credential mechanism strength | | | | |
| D1.2 Credential validity and renewal | | | | |
| D1.3 Sharing and reuse | | | | |
| D2.1 Workload association | | | | |
| D2.2 Ownership | | | | |
| D2.3 Dormancy | | | | |
| D3.1 Volume and rate | | | | |
| D3.2 Sequence and tool-use deviation | | | | |
| D3.3 Network location | | | | |
| D4.1 Permission depth | | | | |
| D4.2 Boundary crossing | | | | |
| D4.3 Least-privilege gap | | | | |
| D5.1 Network exposure | | | | |
| D5.2 Credential leakage | | | | |
| D5.3 Federation and trust | | | | |
| D6.1 Target criticality | | | | |
| D6.2 Asset consequence | | | | |

### Card S24

**Title (label only, do not code from it):** Validated SSRF route to a metadata-service token

- **Identity & workload.** A public-facing web application runs on Azure and has access to the local Instance Metadata Service.
- **Credentials & lifecycle.** The metadata service can issue an active, short-lived non-production infrastructure token.
- **Access granted.** The token can read and change resources inside a non-production environment, with no administrative or access-management rights. The identity has no role assignments, trust relationships or network routes into production (verified).
- **Access needed.** Not stated.
- **Exposure & trust.** A validated server-side request forgery path permits requests to the metadata endpoint and can return the resulting usable token to an external requester. The token also appears briefly in an internal proxy log buffer readable only by elevated infrastructure operators.
- **Observed behavior.** The validated path establishes a token-return capability; no completed external token receipt or use is reported.
- **Business consequence.** The non-production environment holds no production data, including no copies of production records (verified). Its resources can be rebuilt from code.
- **Evidence limits.** The record does not establish whether an external requester received or used the token.

| Item | Code | Value or floor | Supporting sentence (field) | Note |
|---|---|---|---|---|
| D1.1 Credential mechanism strength | | | | |
| D1.2 Credential validity and renewal | | | | |
| D1.3 Sharing and reuse | | | | |
| D2.1 Workload association | | | | |
| D2.2 Ownership | | | | |
| D2.3 Dormancy | | | | |
| D3.1 Volume and rate | | | | |
| D3.2 Sequence and tool-use deviation | | | | |
| D3.3 Network location | | | | |
| D4.1 Permission depth | | | | |
| D4.2 Boundary crossing | | | | |
| D4.3 Least-privilege gap | | | | |
| D5.1 Network exposure | | | | |
| D5.2 Credential leakage | | | | |
| D5.3 Federation and trust | | | | |
| D6.1 Target criticality | | | | |
| D6.2 Asset consequence | | | | |

### Card S25

**Title (label only, do not code from it):** Automation account able to modify subscription role grants

- **Identity & workload.** A cloud patch-automation identity operates within a root Azure subscription.
- **Credentials & lifecycle.** The credential mechanism is not supplied.
- **Access granted.** The identity has User Access Administrator or equivalent role-assignment permissions. It can grant Owner rights to itself or another principal at subscription scope.
- **Access needed.** Not stated.
- **Exposure & trust.** No separate cross-tenant or cross-lifecycle boundary is described.
- **Observed behavior.** No self-grant or other privilege-escalation action is stated to have occurred.
- **Business consequence.** The subscription hosts shared Tier-1 services used by multiple product lines but is not the universal enterprise management-group apex.
- **Evidence limits.** No actual role modification, identity misuse, or management-group-level authority is established.

| Item | Code | Value or floor | Supporting sentence (field) | Note |
|---|---|---|---|---|
| D1.1 Credential mechanism strength | | | | |
| D1.2 Credential validity and renewal | | | | |
| D1.3 Sharing and reuse | | | | |
| D2.1 Workload association | | | | |
| D2.2 Ownership | | | | |
| D2.3 Dormancy | | | | |
| D3.1 Volume and rate | | | | |
| D3.2 Sequence and tool-use deviation | | | | |
| D3.3 Network location | | | | |
| D4.1 Permission depth | | | | |
| D4.2 Boundary crossing | | | | |
| D4.3 Least-privilege gap | | | | |
| D5.1 Network exposure | | | | |
| D5.2 Credential leakage | | | | |
| D5.3 Federation and trust | | | | |
| D6.1 Target criticality | | | | |
| D6.2 Asset consequence | | | | |

### Card S26

**Title (label only, do not code from it):** Staging identity authorized to access production database

- **Identity & workload.** An analytics workload runs in the staging environment.
- **Credentials & lifecycle.** Its identity has active database authentication parameters.
- **Access granted.** The database-level authorization allows access to a production database containing customer records.
- **Access needed.** Not stated. No authorized-use exception is identified.
- **Exposure & trust.** Staging and production use separate network subnets; the effective network route between the workload and production database is not fully described.
- **Observed behavior.** No observed cross-environment query is specified.
- **Business consequence.** The target is a Tier-2 production database of customer records that include personal data subject to privacy regulation.
- **Evidence limits.** Network reachability, authorized use exceptions, and detailed database permissions remain to be verified.

| Item | Code | Value or floor | Supporting sentence (field) | Note |
|---|---|---|---|---|
| D1.1 Credential mechanism strength | | | | |
| D1.2 Credential validity and renewal | | | | |
| D1.3 Sharing and reuse | | | | |
| D2.1 Workload association | | | | |
| D2.2 Ownership | | | | |
| D2.3 Dormancy | | | | |
| D3.1 Volume and rate | | | | |
| D3.2 Sequence and tool-use deviation | | | | |
| D3.3 Network location | | | | |
| D4.1 Permission depth | | | | |
| D4.2 Boundary crossing | | | | |
| D4.3 Least-privilege gap | | | | |
| D5.1 Network exposure | | | | |
| D5.2 Credential leakage | | | | |
| D5.3 Federation and trust | | | | |
| D6.1 Target criticality | | | | |
| D6.2 Asset consequence | | | | |

### Card S27

**Title (label only, do not code from it):** Recovery-service identity with retention-lock override

- **Identity & workload.** An infrastructure data-retention service manages an offsite recovery storage vault.
- **Credentials & lifecycle.** Authentication and rotation specifics are not provided.
- **Access granted.** Its identity can modify retention configuration and holds a high-privilege retention-lock override permitting permanent object deletion.
- **Access needed.** Not stated.
- **Exposure & trust.** The vault is labeled immutable, but the service identity can bypass its retention lock.
- **Observed behavior.** No completed deletion or override use is described.
- **Business consequence.** The vault is part of a Tier-1 offsite disaster-recovery architecture with a documented 45-minute RTO.
- **Evidence limits.** Other independent copies, if any, are not described.

| Item | Code | Value or floor | Supporting sentence (field) | Note |
|---|---|---|---|---|
| D1.1 Credential mechanism strength | | | | |
| D1.2 Credential validity and renewal | | | | |
| D1.3 Sharing and reuse | | | | |
| D2.1 Workload association | | | | |
| D2.2 Ownership | | | | |
| D2.3 Dormancy | | | | |
| D3.1 Volume and rate | | | | |
| D3.2 Sequence and tool-use deviation | | | | |
| D3.3 Network location | | | | |
| D4.1 Permission depth | | | | |
| D4.2 Boundary crossing | | | | |
| D4.3 Least-privilege gap | | | | |
| D5.1 Network exposure | | | | |
| D5.2 Credential leakage | | | | |
| D5.3 Federation and trust | | | | |
| D6.1 Target criticality | | | | |
| D6.2 Asset consequence | | | | |

### Card S28

**Title (label only, do not code from it):** Reporting identity with unmasked payment-card access

- **Identity & workload.** An automated reporting microservice queries a Tier-2 production financial-ledger database.
- **Credentials & lifecycle.** The identity authentication method is not supplied.
- **Access granted.** Its account can persistently read unmasked primary account numbers, although its documented reporting function needs only aggregate sums.
- **Access needed.** Aggregate sums for reporting.
- **Exposure & trust.** Dynamic data masking does not apply to this account.
- **Observed behavior.** No observed extraction, distribution, or external use of the card numbers is described.
- **Business consequence.** The records include payment-card information subject to PCI-related obligations.
- **Evidence limits.** No evidence of completed misuse or exact volume of accessible PAN records is supplied.

| Item | Code | Value or floor | Supporting sentence (field) | Note |
|---|---|---|---|---|
| D1.1 Credential mechanism strength | | | | |
| D1.2 Credential validity and renewal | | | | |
| D1.3 Sharing and reuse | | | | |
| D2.1 Workload association | | | | |
| D2.2 Ownership | | | | |
| D2.3 Dormancy | | | | |
| D3.1 Volume and rate | | | | |
| D3.2 Sequence and tool-use deviation | | | | |
| D3.3 Network location | | | | |
| D4.1 Permission depth | | | | |
| D4.2 Boundary crossing | | | | |
| D4.3 Least-privilege gap | | | | |
| D5.1 Network exposure | | | | |
| D5.2 Credential leakage | | | | |
| D5.3 Federation and trust | | | | |
| D6.1 Target criticality | | | | |
| D6.2 Asset consequence | | | | |

### Card S29

**Title (label only, do not code from it):** Messaging service with nonexportable key operations

- **Identity & workload.** A notification service uses key-management functions from a standalone Tier-2 messaging cryptographic service.
- **Credentials & lifecycle.** Signing and encryption keys are nonexportable: the account cannot retrieve private or symmetric raw key bytes.
- **Access granted.** The service account can inspect assigned key metadata and invoke specified resource-scoped cryptographic operations.
- **Access needed.** Reading configuration strings stored in the shared key vault.
- **Exposure & trust.** The cryptographic service has no dependency on the enterprise authentication control plane.
- **Observed behavior.** No unusual cryptographic invocation is described.
- **Business consequence.** Messaging keys can be reissued through a bounded service-recovery process.
- **Evidence limits.** No evidence of uncontrolled key export or broader privileges is supplied.

| Item | Code | Value or floor | Supporting sentence (field) | Note |
|---|---|---|---|---|
| D1.1 Credential mechanism strength | | | | |
| D1.2 Credential validity and renewal | | | | |
| D1.3 Sharing and reuse | | | | |
| D2.1 Workload association | | | | |
| D2.2 Ownership | | | | |
| D2.3 Dormancy | | | | |
| D3.1 Volume and rate | | | | |
| D3.2 Sequence and tool-use deviation | | | | |
| D3.3 Network location | | | | |
| D4.1 Permission depth | | | | |
| D4.2 Boundary crossing | | | | |
| D4.3 Least-privilege gap | | | | |
| D5.1 Network exposure | | | | |
| D5.2 Credential leakage | | | | |
| D5.3 Federation and trust | | | | |
| D6.1 Target criticality | | | | |
| D6.2 Asset consequence | | | | |

### Card S30

**Title (label only, do not code from it):** DNS update identity with root-zone modification rights

- **Identity & workload.** An infrastructure automation service principal updates dynamic IP routing entries.
- **Credentials & lifecycle.** Its credential mechanism is not specified.
- **Access granted.** It has full write and modify authority over the enterprise root DNS zone.
- **Access needed.** Updating dynamic IP routing entries.
- **Exposure & trust.** Permissions extend to corporate MX records, public web endpoint names, and SAML authentication-portal mappings.
- **Observed behavior.** No unauthorized DNS record change is described.
- **Business consequence.** Changes to the root zone could affect enterprise email delivery, public-facing services, and authentication routing.
- **Evidence limits.** No existing safeguards, change approvals, or transaction logs are specified.

| Item | Code | Value or floor | Supporting sentence (field) | Note |
|---|---|---|---|---|
| D1.1 Credential mechanism strength | | | | |
| D1.2 Credential validity and renewal | | | | |
| D1.3 Sharing and reuse | | | | |
| D2.1 Workload association | | | | |
| D2.2 Ownership | | | | |
| D2.3 Dormancy | | | | |
| D3.1 Volume and rate | | | | |
| D3.2 Sequence and tool-use deviation | | | | |
| D3.3 Network location | | | | |
| D4.1 Permission depth | | | | |
| D4.2 Boundary crossing | | | | |
| D4.3 Least-privilege gap | | | | |
| D5.1 Network exposure | | | | |
| D5.2 Credential leakage | | | | |
| D5.3 Federation and trust | | | | |
| D6.1 Target criticality | | | | |
| D6.2 Asset consequence | | | | |

_End of the coder packet._
