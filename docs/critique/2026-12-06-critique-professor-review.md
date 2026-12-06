# Critique: the paper as a professor would grade or referee it (2026-12-06)

**Reviewed:** `docs/research/ieee/main.docx`, read with every tracked change accepted (text taken read-only by the extraction command in the task, plus `word/comments.xml`). The repository facts behind it: `docs/context/` (STATE, DECISIONS, OPEN_QUESTIONS), `results/2026-12-05-behavior-recode-11cards/` (`run.json`, `paper_numbers_before_after.csv`, the coverage-completion, baselines and unanchored expert outputs), and the earlier critiques up to the 11-card addendum.

**How I checked numbers:** I wrote my own scripts in the session scratchpad and ran them with `python3 -I` against the saved CSVs: `coverage-completion/java/output/perturbation_runs.csv` (status T, arm2), `baselines/java/output/*_baseline.csv`, `coverage-completion/java/output/mse_cards.csv`, `unanchored-expert-agreement/output/*.csv`, and `docs/nhi-v3-reference/data/scenarios_v3_signals_v2.json`. I did not reimplement the models this time, because the 11-card addendum already recomputed them with independent code. No file outside `docs/critique/` and `docs/context/` was changed.

**Tags:** [evidence-backed] means a number I computed from repository data and quote here; [opinion] means a reviewer's judgement that the data cannot settle.

## 0. Verdict

The work is careful, honest and unusually reproducible for a practicum. It states its limits plainly and keeps "verification" apart from "validation". What would hold it back from the top grade is that the two headline results are mostly consequences of the design, not findings about NHI risk:
- **RQ1, "direction, not rate":** this follows deductively from the shared decision policy and where each model starts.
- **RQ3, "v3 beats averaging":** this is guaranteed by comparators that cannot reach the experts' range.

The one external check (two experts) is weak and partly contaminated. The paper also does not say that the latest post hoc recode moved a headline figure, or in which direction. A referee would accept the method contribution, but would ask for the claims to be cut back to it and for the untested design choices of v3 to be named, or tested.

## 1. Summary table (ranked by impact on the conclusions)

| # | Issue | Where | Tag | Fix | Needs |
|---|---|---|---|---|---|
| 1 | The RQ1 "direction" headline is a theorem of the shared policy, not an empirical finding | Abstract; V-B; X | evidence + opinion | Restate it as a property of the design; lead with what is not determined | Text |
| 2 | RQ3's only positive result is against models that cannot reach the consensus range by construction; v3 is not shown better than the simplest worst-signal rules | V-F; VI; X; III-E | evidence + opinion | One sentence in III-E and in X; drop "tentatively better" as a headline | Text |
| 3 | Post hoc recoding, done after expert ratings were seen, moved headline figures; the paper does not say which ones or which way | Abstract "70%"; VIII "Coding after results" | evidence | One sentence plus a before→after note for the abstract figures | Text (numbers already saved) |
| 4 | v3's distinctive rules are untested design choices, and V-G shows the matrix is where v3 and v2 differ | III-C; Table XVII; V-G | evidence + opinion | Name them as design assumptions; optionally run the four existing switches | Text; run is a researcher decision |
| 5 | RQ2 is answered only on the 10 resolved cards; the 20 cards with missing evidence, the study's subject, are excluded | Abstract; V-C; VI | evidence | State the scope in the abstract and RQ2 answer; optionally a gap-closing analysis on the 20 | Text; analysis is new work |
| 6 | Practical advice and a section title rest on an analysis that departed from its plan, with the departure unexplained | V-E title; VII | evidence + opinion | Give the reason, or apply Holm; soften the title and VII | Text, or a small rerun |
| 7 | Ethics and disclosure: no human-participants statement; "personal" lab tenant | IV-C; IV-D | opinion | One sentence each | Researcher decision |
| 8 | Novelty: provenance coding is not placed against the missing-data literature | II "What this paper adds" | opinion | One sentence and a citation | Text |
| 9 | Length and presentation: abstract 338 words; body near or over 12 pages; grammar in the abstract, I-A and I-E; contradictory policy statements | Throughout | evidence | Trim and copy-edit | Text |
| 10 | The final run record still says "not committed, no SHA" | `run.json`; Table XVI | evidence | Update `run.json` | Implementer |

## 2. Major weaknesses

### 1. RQ1's headline result is deductive

- **Where.** Abstract: "The models differed mainly in which way the decision moved"; X: "The models differ in which way the decision moves, not mainly in how often"; V-B: "So the direction is set mainly by where each model's decisions start relative to INVESTIGATE, together with the shared range rule".
- **Evidence [evidence-backed].** Under one missing fact, every model is monotone and a missing fact counts 0 in the low pass, so the lower level can only fall or stay. The shared policy then gives max(decision(lower), INVESTIGATE) whenever a gap opens. So:
  - a card starting at INVESTIGATE can never change;
  - a card at HIGH or CRITICAL can only fall, and never below INVESTIGATE;
  - a card at LOW or MONITOR_REMEDIATE can only rise, to INVESTIGATE.

  I checked this against `perturbation_runs.csv` (F1, status T, arm2). For v3, v1, equal-weight and privilege only, **103 of 103** decision changes follow this rule, with no exception:
  - v3: HIGH→INV 18, CRIT→HIGH 9, MON→INV 3, CRIT→INV 2;
  - v1: MON→INV 21, LOW→INV 10;
  - equal-weight: MON→INV 18, LOW→INV 11;
  - privilege only: MON→INV 6, CRIT→HIGH 3, HIGH→INV 2.

  The "direction" result is therefore fixed once the baseline decision distribution is known (V-A). The "rate" (23–34%) is likewise bounded by the share of tests on cards not at INVESTIGATE.
- **Against [evidence-backed].** The paper says this itself in V-B ("this follows from the design") and in VI ("Criticism of the approach"). The NHIMG-based model has 3 INV→HIGH moves (its unknown low value of 3 can exceed a stated value), so it is the one partial exception.
- **Why it matters [opinion].** The abstract and conclusion present as the main empirical finding something a reader can derive on paper. A referee will say RQ1 is answered by the policy, not by the evidence.
- **Smallest fix (text).**
  - In V-B, state it as a property in one sentence, for example: "Under the shared policy a missing fact can only move a decision toward INVESTIGATE; so the direction of change is fixed by where a model's decisions start."
  - In the abstract and conclusion, lead instead with what is not fixed by design: the averaging models cannot reach an urgent decision on these cards, and v3 starts 16 of 30 cards at HIGH or above.
- **Test that would settle it.** Rerun the F1 tests under a policy without the INVESTIGATE floor (decision = decision(lower)). If the directions then converge, the claim is a policy effect. This is a new run, so it is the researcher's decision.

### 2. RQ3's positive result is guaranteed by the comparators

- **Where.** V-F: "The comparisons with model v1, the equal-weight average and privilege only are rejected …"; X: "Tentatively, it agreed better than the averaging models and privilege only".
- **Evidence [evidence-backed]** (`unanchored-expert-agreement/output/primary_and_secondary_by_model.csv`; `baselines/java/output/weighted_average_baseline.csv`):
  - The consensus is High or Very high on 26 of 30 cards.
  - The equal-weight lowest level is Very low on 16 cards and Low on 14, and never higher. v1 is below the consensus on 30 of 30.
  - A significant difference against these two is therefore close to certain before any data are seen.
  - Against the models that can reach the range, there is no difference: worst case −0.06 (Holm p 0.74), v2 on the same inputs −0.03, and NHIMG +0.17 (Holm p 0.046, which fails 2 of 4 sensitivity checks).
  - "Consensus inside v3's range on 28 of 30" is weak evidence. 7 of the 20 flagged ranges span three or more levels, and 17 of 20 reach Very high (Table XXII).
- **Against [evidence-backed].** The paper already says v3's advantage over NHIMG "is not established" and that v3 is no better than worst case or v2. The comment 24 reply also suggested a III-E sentence; it was not added.
- **Why it matters [opinion].** The only confirmatory "win" is against straw men. On top of that, the expert reference has alpha 0.68 [0.35, 0.89], two raters who share the author's employer, and an earlier round anchored on v3. A referee will grade RQ3 as "not answered beyond the averaging failure".
- **Smallest fix (text).**
  - In III-E, add: "v1 and the equal-weight average are the project's own averaging models and, on these cards, cannot reach High; they stand for the averaging approach, not for strong rivals."
  - In X, add: "the rejections show that averaging fails on these cards, not that v3 is right".

### 3. Undisclosed direction of the post hoc recode

- **Where.** Abstract: "the exact decision level was recovered on 70% of the scenarios it resolves"; VIII: "The inputs were recoded after results existed … neither of them blind".
- **Evidence [evidence-backed]** (`paper_numbers_before_after.csv`; the 11-card addendum, section D):
  - Before the 2026-12-05 recode, v3 resolved 12 cards and recovered the exact level on 7 (58%). After it, v3 resolves 10 and still recovers 7 (70%). The headline rose only because the denominator shrank.
  - The recode was ruled after the expert ratings had been read. Upper-end QWK moved 0.46→0.49 and consensus-in-range 26→28, both toward the experts.
  - Changes that went against v3: resolved cards 12→10, and the shift-test lower bound 0.06→0.03.
  - The earlier 38-cell coding-rule v2 recode (2026-11-14) was also made with results visible.
- **Against [evidence-backed].** The confirmatory figures did not move (v3 lowest-level QWK 0.43, the C2 tests). VIII does disclose that the recode was post hoc.
- **Why it matters [opinion].** A grader who finds that the abstract's percentage rose through a post hoc denominator change will discount the whole paper.
- **Smallest fix (text; the numbers are saved).** Add to VIII: "The last recode (66 behavior cells on 11 cards) was made after the expert ratings were read; it left the confirmatory figures unchanged, moved upper-end agreement toward the experts (0.46→0.49), and reduced v3's resolved cards from 12 to 10, which raises the exact-level share from 58% to 70%." Alternatively, give "7 of the cards it resolves" in the abstract instead of a percentage.

### 4. v3's design rules are untested, and the evidence points at them

- **Where.** III-C, Table XVII note ("Model v3 raises 11 of the 25 cells … and lowers none"); V-G ("the cause was the risk matrix at low impact"); comment 45, which has no "Applied" reply.
- **Evidence [evidence-backed].**
  - Matrix: I checked the 11 raised cells against the published values in the note (rows VL to VH: 1, 1, 2, 3 and 4 cells). The text gives no reason for raising them.
  - V-G: where v2 and v3 differ, 6 of 8 differences come from those low-impact cells.
  - Per the comment 46 reply, the code has switches for:
    - the published NIST matrix;
    - a least-privilege cap of 50;
    - the damage floor off;
    - the consequence bound off.

    The final run used only the defaults.
- **Against.** Table XVIII's note gives a reason for the least-privilege cap (OWASP rates NHI5 "Hard" to exploit). VI concedes that "the 25-point scale and the range construction" are common to all models.
- **Why it matters [opinion].** The paper's own model is distinguished only by these rules, and the one place the data separate v3 from v2 points at them. A referee will ask why the cells were raised and what happens with the published matrix.
- **Smallest fix.**
  - Text: one sentence in III-C naming the five rules as design assumptions without empirical calibration (11 raised cells, damage floor, least-privilege cap, behavior one step up at 50+, 25-point bands).
  - Better: a one-row-per-switch appendix table on the final inputs (resolved count, v3 lowest-level QWK, F1 decision rate). This is a new run, so the researcher decides (P-091).

### 5. RQ2 is answered only where evidence is nearly complete

- **Where.** Abstract: "for every model, a few facts stated on a card were enough …"; V-C: "On all 10 resolved cards …"; VI: "Two or three verified facts were enough … on every resolved card".
- **Evidence [evidence-backed]** (`mse_cards.csv`, arm2, priority floor, evidence only):
  - v3 has SOLVED on 10 cards and INELIGIBLE_GAP on 20.
  - v1 and equal-weight have SOLVED on 8 and 9 cards, TRIVIAL on 2 each, and INELIGIBLE on 20 and 19.
  - Worst case is TRIVIAL on 30.
  - So the "for every model" floor claim rests partly on trivial cases. For v3 it excludes all 20 cards that have missing evidence, which is the paper's subject.
- **Against.** VIII says "The per-signal and minimum evidence results use resolved cards only."
- **Why it matters [opinion].** RQ2 asks which facts decide the action under imperfect evidence. The analysis answers it only where evidence is nearly complete.
- **Smallest fix.**
  - Text: put the scope into the abstract and the RQ2 answer ("on the 10 cards v3 resolves").
  - New work (researcher decision): for the 20 flagged cards, report which single missing fact, once supplied, closes the gap.

### 6. The under-reporting claim and practical advice rest on a departure from the plan

- **Where.** The V-E title "Under-reporting is the more damaging error for model v3"; V-E: "the planned effect-size threshold, Holm correction and policy-free check were not applied"; VII: "verify first the inputs that could make a risky identity look safe"; "Act on that minimum set".
- **Evidence [evidence-backed].**
  - The interval is +0.24 [0.03, 0.45] at 2,000 resamples, and v3 is one of six models tested.
  - The lower bound fell from 0.06 to 0.03 with the recode (11-card addendum, B.2).
  - The paper gives no reason why the planned safeguards were not applied.
  - The mechanism, that lowering the maximum signal matters and raising a non-maximum one does not, follows from the max operator in v3.
- **Against.** The 31% vs 14% point rates reproduce exactly from the saved rows (lower-level falls 31/99 and rises 14/98). V-E marks the result "exploratory", and VII opens with "not tested practice".
- **Why it matters [opinion].** A section title and a practical recommendation stand on an analysis that departed from its own plan.
- **Smallest fix.**
  - Text: give the reason for the departure, retitle V-E as a question, and in VII say "in model v3, by its max rule".
  - Small rerun: apply Holm across the six models.

### 7. Ethics and disclosure [opinion; researcher decision]

- **Human participants.** IV-C describes two practitioners' ratings but gives no consent or ethics statement. The researcher ruled on 2026-11-28 to "say nothing", and stated on 2026-11-25 that consent and ethics are settled. Q4 and Q51 are still listed OPEN in `OPEN_QUESTIONS.md`. A grader at a university will expect one sentence, for example: "Both raters gave informed consent; [exempt / approved by …]." (Q161.)
- **"Personal Azure lab tenant" (IV-D).** `DECISIONS.md` (2026-11-14) records that the subscription is paid by the employer. The researcher ruled that the paper carries no funding statement (2026-11-27). Calling the tenant "personal" without qualification may read as inaccurate if this is later found. I flag it as an independence and disclosure risk; I am not reopening the ruling (Q162).
- The AI-use acknowledgement is adequate: it names the tool and the dates, says it drafted most of the text, and says the author is responsible for the content.

### 8. Novelty is not placed against the missing-data literature [opinion]

- **Where.** II "What this paper adds": "Every fact is coded as stated, explicitly unknown or not mentioned (assumed normal) …".
- **The point.** Treating an unmentioned fact as normal is the closed-world reading. The distinction between an unknown and an assumed fact is the core of the missing-data mechanism literature: Rubin (1976) on when missingness can be ignored; "assumed normal" amounts to treating missingness as uninformative. Section II now covers sensitivity analysis, bounds and explanations well, but not this, which is the paper's claimed novel part.
- **Fix (text).** One sentence citing Rubin, D. B., "Inference and missing data", *Biometrika* 63(3), 581–592, 1976 (verified 2026-12-06), saying that the coding makes the missing-data assumption explicit per fact instead of per dataset.

### 9. Length and presentation (would cost marks) [evidence-backed]

- **Abstract.** It is 338 words, while IEEE abstracts are usually 150–250. It also contains "lack of a standard identity risk scoring model doesn't help either" and "a privilege-only and worst-case baselines".
- **Length.** The body (Sections I to X, with 15 tables) is about 11,050 words. Word's `docProps/app.xml` reports 16 pages for the whole file (14,363 words), so the body is likely at or over the 12-page limit. Check this in the final PDF.
- **Grammar.**
  - I-A: "As per 2026 survey conducted by …, Machine identities"; "NHIs presents"; "which … it need to protect".
  - I-E: "a reference standard based on the scenarios draw on …".
  - III-C Impact paragraph: "And Consequence which captures …".
- **Contradictory policy statements.** III-C says "except worst case and the earlier model", but Tables IX and XII use v2 "(same inputs; … shared policy)". VI says v3's policy is what it "adds over model v2", then "(applied to every comparison model)". Reconcile them.
- **Process wording and cross-references.**
  - V-F: "with other bootstrap seeds in the critic's re-runs" reads as a working note; prefer "in re-runs with other seeds".
  - Headings III and IV say "WE" after the switch to "I".
  - IV-D: "under written rules (Section VIII)" points to Limitations.
  - I-F does not mention the related work or Appendix B.

### 10. The run record is stale [evidence-backed]

`results/2026-12-05-behavior-recode-11cards/run.json` still reads `"code_commit": "f1ce20c3… Working tree DIRTY. NOT committed …; no SHA for the code exists yet."`. That is the same text as in commit `b7b94e4`, which Table XVI cites for this run. The commit exists (`git cat-file -t b7b94e4` gives commit), but the record does not point to it. Fix: the implementer updates `run.json` to the committing SHA (and the post-rewrite hash map). This is a practical reproducibility gap, not a wrong number.

## 3. Earlier points that are now adequately handled (stop worrying)

- **Related work and originality** (comments 13 and 17): II now covers OAT (Saltelli et al.), interval analysis, Dempster–Shafer, sufficient reasons and abductive explanations, Anchors, and risk-based access control.
- **Background organisation** (comment 15): restructured into assessment, numerical vs ordinal, and why ordinal.
- **Unsupported vendor claim** (comment 6): removed.
- **Unknown-handling claim** (comment 9): now points to the study's own 58%.
- **CVSS v4.0 wording and the AC-6 reading** (comment 21): attributed as "which this paper takes to mean".
- **NHIMG "written with AI tools" note** (comment 24, first half): restored.
- **"In our judgment" on outcome data** (comment 32): dropped; the point now rests on this study's own data.
- **Circularity at the findings** (comment 78): "(this follows from the design; Section VIII)" at V-B and V-C.
- **Expert reference** (comment 81): "v3's advantage over the NHIMG-based model is not established" is stated; alpha, its interval, the tie rule, the shared employer and the earlier anchored round are all disclosed.
- **Lab** (comment 84): "a feasibility demonstration, not validation" is stated.
- **AI-agent framing** (comment 1): now motivation only (abstract wording, and VII's last paragraph).
- **AI-use dates**: now "October to December 2026" (closes my 2026-12-05 R2b).
- **S17 worked example and coding-rule clause (4)**: consistent with the 11-card data (closes 2026-12-05 B1).
- **Second-coder and single-researcher limits** (comment 73): disclosed in VIII and IX. The work itself is still undone, but it is now properly a limitation.

**Still open from the comments:**
- comment 45 (design assumptions), see item 4;
- comment 24, second half (weak comparator set), see item 2;
- comment 87, the access-date placeholders (known; not reported).

## 4. Numbers checked against the saved outputs

All matched. I found no mismatch.

**Coding counts** (`scenarios_v3_signals_v2.json`): Table IV A 298 / S 100 / M 93 / S0 12 / R 4 / NA 3, and 3 complete cards.

**Baselines** (`baselines/java/output/`):
- v3 decisions MON 1 / INV 13 / HIGH 12 / CRIT 4;
- the equal-weight lowest level never above Low, and its decisions never HIGH or CRITICAL.

**Table IX** (F1, F4a, F4b, status T, arm2):
- Missing, decision changed, with (up, down):
  - v3 32/112 (3, 29);
  - v1 31 (31, 0);
  - equal-weight 29 (29, 0);
  - privilege only 11/32 (6, 5);
  - worst case 26 (26, 0).
- Range opens: v3 32/46, v1 36/47, equal-weight 29/56, privilege only 19/22.
- Blurred, decision changed: v3 24 (1, 23).
- Wrong, level changed: v3 45/197 (23%), v1 21, equal-weight 20, privilege only 37/59, worst case 21.
- False reassurance and unnecessary escalation (lower level): v3 31/99 and 14/98, v1 9 and 12, equal-weight 7 and 13, privilege only 13/30 and 24/29, worst case 12 and 9.
- Exact category from evidence alone (`paper_numbers_before_after.csv`): 7/10, mean size 3.14.

**V-B text:**
- "kept its upper level in 27 of the 29";
- blurred range opens 46% vs 30% (21/46, 14/47);
- wrong, on resolved cards, 22% vs 20% (18/83, 17/84).

**Table XIII and V-F** (`unanchored-expert-agreement/output/`):
- QWK: v3 0.43 [0.25, 0.62], NHIMG 0.26, v1 0.05, equal-weight 0.04, privilege only 0.18, worst case 0.49 [0.08, 0.69];
- v3 minus NHIMG +0.17, Holm p 0.0456;
- C1 −0.28 [−0.44, −0.04];
- tau-b: v3 0.63, worst case 0.43, v1 and equal-weight 0.40.

**Table XVII note:** 11 raised cells, 7 of them in the High and Very high rows.

## 5. Proposals and questions added

- **P-090** (Proposed): text changes for items 1–3. This means restating the direction result as a design property, adding the comparator sentence, and adding the post hoc direction sentence. No number changes.
- **P-091** (Proposed): a one-switch sensitivity table for the four existing v3 switches on the final inputs (item 4). This is a new run, so the researcher decides.
- **Q161:** should the paper carry a one-sentence consent and ethics statement, despite the 2026-11-28 "say nothing" ruling? Q4 and Q51 are still OPEN in the file.
- **Q162:** does "personal Azure lab tenant" need a qualifier, given the employer-paid subscription recorded on 2026-11-14?
- **Source added:** Rubin (1976), PR.
