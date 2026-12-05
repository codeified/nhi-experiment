# Critique: verification of the coding-rule v2 re-run (2026-11-14)

_Independent critic. This file contains model output and expert-agreement figures. The researcher is already unblinded,
but this file must not be shown to the blind second coder (P-066). No participant is named. Nothing was edited except
this file, the critic line in `STATE.md`, two rows in `DECISIONS.md`, two rows in `OPEN_QUESTIONS.md` and a handoff
note._

## Method (reproducible)
- All figures come from my own `python3 -I` scripts. They sit in the session scratch area, outside the repository
  (`.../scratchpad/c3/`: `s1_data.py`, `s2_base.py`, `s3_guide.py`, `v2_step2_pert.py`, `v2_step3_nhimg.py`,
  `s3_summary.py`, `s4_r5.py`, `s5_ea.py`). They reuse my own model module from the 2026-11-14 coverage critique
  (`models.py`: v3 through the Python reference, plus my own B1, B2, B3, v2 and guide-based code). The only change is
  that the input file is now a parameter. I did not run or read the implementer's cross-check scripts.
- The 38-cell list was typed again from `arm-coding-rule-v2.md` section 2.2. The Q67 step rule was implemented from
  the `DECISIONS.md` text, not from the Java code.
- Expert consensus: the experts-only consensus file saved by my 2026-11-13 script (29 cards; S24 has fewer than two
  expert ratings). The input CSV hash `22ce3f2a...91621` is unchanged. The researcher column reads the same CSV in
  place. No name is printed or written.
- Inputs: old `9bba3e7e...a5632fd` and v2 `cdf2f008...e33` signal files; guide codes `c3d08f2d...c16e` and
  `7ab683d1...dec7`. All match the `run.json` records.

## Verdict per requested check
| # | Check | Verdict | How it was produced |
|---|---|---|---|
| 1 | Data: 38 cells, counts, guide S04 | **Reproduces** | `s1_data.py` [evidence-backed] |
| 2 | Six-model baselines, both arms, decision changes | **Reproduces** (330/330 Java rows) | `s2_base.py` [evidence-backed] |
| 3 | Stress-test rows, T-only summaries, Q67 rule, Q67 old-data diff | **Reproduces**: all rows, not a sample | `v2_step2_pert.py`, `v2_step3_nhimg.py`, `s3_guide.py`, `s3_summary.py` [evidence-backed] |
| 4 | Report 5 table cells; v3 own-resolved 48/67, 28/67, 26/116; worst case on S04 | **Reproduces** (4,210/4,210 signal rows, 382/382 guide rows). S04 handling is correct as written, but the rows are degenerate in fact (item 5) | `s4_r5.py` [evidence-backed] |
| 5 | Expert agreement; no names | **Reproduces**; 0 name hits in 209 files | `s5_ea.py` and a word-boundary scan [evidence-backed] |
| 6 | G5 generic to partial | **Reproduces. A real change, not a bootstrap artefact.** | own pairing and bootstrap [evidence-backed] |
| 7 | Before/after note | **Counts are right. One explanation is wrong (item 4), and two omissions matter (items 2, 3).** | comparison with my outputs [evidence-backed] |

No headline number in the handoff is wrong. The problems are wording, omissions and one wrong explanation.

## Ranked issues (impact on the paper's conclusions)
| # | Issue | Tag | Impact |
|---|---|---|---|
| 1 | Report 5 table, all 30 cards: "missing/degraded category-sensitive" on gap cards is mostly true by construction. For guide-based, 92 of the 98 sensitive missing rows had a range baseline (only 6/14 point-baseline rows are sensitive). For v3, 45 of 93. The v3 rise from 84/114 to 93/112 is driven by the card set (by-construction rows 37 to 45) | evidence-backed; wording advice is opinion | **High** (deck and paper headline) |
| 2 | S29 is the only v3 decision change, and it reverses the 2026-11-11 S29 recode. v3 agreement with Report 5 labels falls from 21 to 20/30 (Arm 1) and from 20 to 19/30 (Arm 2). `analysis-plan.md` 5.1 and line 708 still cite "20 to 21". S29 is in the decision-change list of every signal model | evidence-backed | **High** |
| 3 | The recode was made after expert ratings were seen. v3's lowest end is unchanged (0.94), but v3's upper-end and decision agreement rose (Arm 2 0.65 to 0.80 and 0.85 to 0.89; Arm 1 0.68 to 0.84 and 0.89 to 0.92). The note reports only the lowest end. The worst-case "0.01 to 0.11" comes with exact agreement falling from 0.45 to 0.38, and the two intervals overlap almost entirely | evidence-backed; the circularity reading is opinion | **Medium-High** |
| 4 | Note item 2 gives the wrong cause for worst case's 2 down-moves. They are S23 (D4.1 A to S:50, so the capability rule no longer acts: Critical to High) and S29 (D4.3 R to S:25: High to Monitor). Neither involves the five M-to-A cells the note names | evidence-backed | Medium (an explanation in a disclosure) |
| 5 | The worst-case degraded rows on S04 (3 per arm, status T under section 1a item 5) are degenerate in fact. Each stays Critical, and on the v2 inputs worst-case degraded equals the +25 wrong-value row on all 224 evidenced-cell rows, S04 included. The "0/3" cell carries no information | evidence-backed; the reporting choice is opinion | Medium-Low |
| 6 | G5: the change is real, but the class was fragile before (lower bound 0.02 to 0.03). Two of the 9 "interval-rule class changes" are only the G3 cap annotation disappearing. Direction-rule flips (G6 Arm 1 generic to contradicted; G1 D1-D2 Arm 1 contradicted to generic) are not mentioned | evidence-backed | Medium-Low |
| 7 | Some rate changes come from the denominator only. Guide-based F4-N-b goes from 16/200 to 16/167: the 33 removed rows changed nothing. Weighted-average F2 "0.361" before is 62/172 = 0.3605, which rounds to 0.360 | evidence-backed | Low |
| 8 | The Q67 factor scale 0..9 follows the written rule (register 2.2.3). Under an anchor-range reading, the 15 usage "2p -2" rows in each of F4-N-b and F4-dim-N would be skipped. None of them changes a decision, so only denominators would move (F4-N-b 16/167 to 16/152) | evidence-backed counts; reading is opinion | Low |
| 9 | `results/2026-11-14-v2-data-recode/run.json` has no commit field (the folder is committed in `fac5b58` itself). Commit metadata on the branch carries an employer-domain author address; this is not content, but consider it before any public release | evidence-backed / opinion | Low |

## 1. Detail on the checks

### 1.1 Data [evidence-backed, `s1_data.py`]
- The old and v2 files differ in exactly 38 cells per arm, equal to the section 2.2 list. Every old and new code
  matches in both arms. No non-cell field differs, except the A legend: "Arm 1 baseline convention" became "used in
  both arms".
- Counts are A/S/S0/M/R/NA 348/100/12/43/4/3 (Arm 1) and 331/100/12/60/4/3 (Arm 2). There are 112 evidenced cells
  per arm.
- Complete cards: Arm 1 S01 S03 S06 S10 S18 S24 S29; Arm 2 S06 S10 S29.
- R cells: S05 D6.1, S09 D1.2, S13 D4.1, S13 D4.3. The R11 precondition holds on S04 only.
- The arms differ only in the 17 D4.3 cells, before and after the recode.
- The guide codes differ only in `version` and S04 exposure 7 to 7p.

### 1.2 Baselines [evidence-backed, `s2_base.py`]
- All 330 Java baseline rows on the v2 inputs match my levels, decisions and gaps: v3 60, weighted average 60,
  privilege only 60, worst case 60, v2 X1/D-a 60, guide-based 30.
- Decision changes, old to v2 inputs (Arm 1 / Arm 2):

| Model | Arm 1 / Arm 2 | Up/down | Cards |
|---|---|---|---|
| v3 | 1 / 1 | 0/1 each | S29 |
| v2 | 7 / 5 | 5/2 and 4/1 | Arm 1: S04 S13 S17 S21 S25 S29 S30 |
| Weighted average | 3 / 2 | | |
| Privilege only | 5 / 2 | | |
| Worst case | 10 / 6 | 8/2 and 4/2 | |
| Guide-based | 0 | | |

- v3 gap cards: 14 to 17 and 16 to 18. v3 levels changed on 10 and 6 cards.
- The guide-based S04 upper likelihood mean goes from 8.5 to 9. No level changes.

### 1.3 Stress tests [evidence-backed]
- I recomputed every row, not a sample:
  - all 20,132 signal-model rows (7 configurations x 2,876), including ranks and T/NO/DG status;
  - all 1,312 guide-based rows, including the flag rule and the Q67 rows.
  All match.
- The F4 row set equals my own Q67 enumeration (406 rows). Skipped steps: F4-N-b 51 and F4-dim-N 26 (77 in all), the
  same on the old and v2 codes. No row touches control.
- Degraded ranges are clipped to each part's scale. "p" keeps a ceiling of 9. Only full steps are run.
- T-only summaries: all 812 signal-model groups and 60 guide-based groups match.
- Headline rates:
  - v3 F1, Arm 2: 28/114 = 0.246 to 32/112 = 0.286.
  - v3 F3a: 0/345 to 12/331.
  - Weighted average F2: 62/172 = 0.360 to 75/177 = 0.424.
  - v2 F2: 53/172 = 0.308 to 42/177 = 0.237.
  - Guide-based F1-N: 24/106 (unchanged).
  - Guide-based F4-N-b: 16/200 to 16/167.
- Q67 on the old data: 33 F4-N-b rows and 28 F4-dim-N rows are removed and 12 F4-dim-N rows added. The F4-N-b
  removals are R 7 +2 (10), C 8 +2 (5), C 1 -2 (1), S (4), age (6), exposure (3), usage (3) and ownership (1). All
  1,300 common rows have identical output.
- The v3 swap baselines on v2 (runs 1 and 3) match 60/60. The level changes are on S11 and S15 in each arm, with no
  decision change. This is consistent with the note's "2 / 2". I did not recompute the swap perturbation rows.

### 1.4 Report 5 table [evidence-backed, `s4_r5.py`]
- All 4,210 signal-model rows match: status, levels, decision, category flag and direction. The guide-based rows equal
  the verified coverage rows (382/382).
- Arm 1, all cards, recomputed:

| Model | Missing sensitive | Degraded sensitive | Incorrect changed | Incorrect decision changes |
|---|---|---|---|---|
| v3 | 93/112 | 73/112 | 45/197 (31/99 under, 14/98 over; 15 point-to-range) | |
| v2 | 86/112 | | | |
| Weighted average | 59/112 | | | |
| Privilege only | 29/32 (80 NO) | | | |
| Worst case | | 0/3 T, 109 DG | 29/197 | 12 up, 17 down |

- The complete/gap splits also match. On the old inputs, the same code gives 84/114, 77/114, 59/114 and worst-case
  44/199.
- v3 on its own 13 resolved Arm 1 cards (S01 S03 S06 S10 S12 S13 S14 S17 S18 S24 S26 S29 S30) gives missing 48/67,
  degraded 28/67 and incorrect 26/116. Decisions changed: 29, 20 and 26.

### 1.5 Expert agreement [evidence-backed, `s5_ea.py`]
- QWK, lowest end, Arm 2, against the Expert A + B consensus (29 cards):

| Model | Old inputs | v2 inputs |
|---|---|---|
| v3 | 0.945 | 0.945 |
| Guide-based | 0.486 | 0.486 |
| Weighted average | 0.155 | 0.155 |
| v2 | 0.181 | 0.181 |
| Privilege only | 0.526 | 0.502 |
| Worst case | 0.008 | 0.107 |

- The researcher column (separate, 29 cards rated) for v3 is 0.795 before and after.
- Name scan: every file in the ten `2026-11-14-v2-*` folders and the implementer's handoff, all five reviewer strings
  and their name parts, word boundary, gives 0 hits.

### 1.6 G5 [evidence-backed]
- I paired each F2 row with the F4-dim rows of the same card and unit, using T rows only.
- v2 Arm 2 effect: 0.212 (132 pairs) before, 0.067 (135 pairs) after.
- My card-cluster percentile intervals, with B = 2,000 and 10,000 and three seeds each:
  - before: lower bound 0.029 to 0.035;
  - after: [-0.067, 0.209] to [-0.064, 0.204].
- The number of resamples does not matter. The point estimate fell by 0.15.
- v3 (0.252 [0.12, 0.37]) and weighted average (0.333 [0.14, 0.51]) stay clearly positive.

## 2. Detail on the ranked issues

**Item 1 (by-construction sensitivity).**
- For: the table has the reading-aid sub-row, and the note says such rows "count as sensitive by construction".
- Against: the headline figures quoted in the handoff (v3 84/114 to 93/112; guide-based 98/106) mix rows that cannot
  fail with rows that can.
- Rows whose baseline is a point (Arm 1):

| Model | Missing | Degraded |
|---|---|---|
| v3 | 48/67 (old 47/77) | 28/67 (old 29/77) |
| v2 | 42/68 (old 44/81) | 14/68 |
| Weighted average | 24/77 (old 27/82) | 7/77 |
| Privilege only | 28/31 | 26/31 |
| Guide-based | 6/14 (S05, S06, S21) | 2/13 |

- These are the informative figures. For v3 they equal the own-resolved protocol figures.
- **Test:** add a "point-baseline rows" line to every missing and degraded cell and lead with it (P-071).
- **Wording to avoid** [opinion]: "v3 is sensitive to 83% of missing evidence"; "guide-based is the most sensitive
  model (92.5%)".

**Item 2 (S29).**
- For the current coding: Q109 and its follow-on were ruled by the researcher and are disclosed as S29's third coding.
- Against: S29 now carries every v3 decision change and lowers label agreement, which reverses a figure the plan still
  cites.
- S29 is in the changed list of v3, v2, weighted average and privilege only (both arms) and of worst case (both arms).
- **Test:** an S29-as-gap sensitivity row (its earlier D4.3 R [25, 100]) for baselines, label agreement and expert
  agreement (P-072). The methods draft already calls this "advisable".

**Item 3 (expert agreement after the recode).**
- For: the primary outcome (lowest end) is unchanged for v3, guide-based, weighted average and v2.
- Against: the secondary outcomes moved towards the experts for v3. The recode was ruled with the expert data already
  seen [evidence-backed, DECISIONS 2026-11-13/14]. Whether that is circular is opinion; the rulings were stated as
  text rules, not as agreement targets.
- Worst case: [-0.07, 0.33] after against [-0.15, 0.19] before. Privilege only: [0.22, 0.70] against [0.26, 0.72].
- **Test:** report all three outcomes before and after, with intervals, in the disclosure. Do not say "worst case
  improved".

**Item 4.** `note.md` item 2, last clause. Replace it with the S23 and S29 causes.

**Item 5.**
- For T status: section 1a item 5 says these rows "are tested". On the old inputs, 1 of 24 such rows did change
  (S22 Arm 2 D5.2, Critical to High).
- Against: on v2 inputs, none can change.
- **Test:** report the cell as "3 rows tested, all at the Critical ceiling; output-identical to the +25 rows" (Q125).

**Item 6.** Report the G5 effect sizes with intervals rather than class labels. This is consistent with the methods
draft's ban on "generic" labels in the write-up.

## 3. Headline numbers safe to use (all exploratory; inputs recoded after results existed)
Each figure must keep the label "verification of model behaviour on S01-S30, not validation".

Input facts [evidence-backed]:
- Complete cards 14 to 7 (Arm 1) and 9 to 3 (Arm 2).
- 38 cells changed per arm.
- Arm 1 is 68% assumed normal (348/510).

Model results:
- v3 decisions changed on 1 card per arm (S29, a card coded three times with its label known); v3 gap cards 14 to 17
  and 16 to 18 [evidence-backed].
- Decisions changed of 30 (Arm 1 / Arm 2): v2 7/5, weighted average 3/2, privilege only 5/2, worst case 10/6,
  guide-based 0 [evidence-backed].
- v3 own-resolved Report 5 protocol, Arm 1, 13 cards: missing 48/67, degraded 28/67, incorrect 26/116
  [evidence-backed].
- Report 5 table missing and degraded figures: only with the point-baseline split (item 1) [evidence-backed numbers;
  presentation opinion].
- Common-protocol T-only rates in section 1.3, with n always shown [evidence-backed].

Agreement:
- QWK, lowest end, Arm 2, against the anchored, v3-aggregated Expert A + B consensus: v3 0.94, guide-based 0.49,
  privilege only 0.50, v2 0.18, weighted average 0.15, worst case 0.11 [evidence-backed].
- Call these "agreement", not validation. Give intervals. Do not claim a change for privilege only or worst case
  [opinion].
- v3 agreement with Report 5 labels: 20/30 Arm 1 and 19/30 Arm 2 on v2 inputs [evidence-backed]. Replace "21/30"
  wherever it is cited.

## 4. Earlier items
- Apply-ready critique (2026-11-14):
  - item 1 **resolved** by Q113 (S23 D4.1 S:50 is in the data file);
  - item 2 **resolved** (T4b 0-anchor clause, `arm-coding-rule-v2.md` line 166);
  - item 3 **resolved** (the disclosure states eight and seven);
  - items 4-5 not rechecked.
- Earlier critiques' "commit or tag before running": **resolved for this re-run**. Tag `pre-recode-2026-11-14` exists,
  and code and data were committed before the runs (`fac5b58`, `ddb3f10`, `cd28814`), with results in `b702eb8`.
- P-066 (blind second coder): open. C5 (assumed normal): open (68%). C2 (circularity): open and extended by item 3.
- My own earlier claim in the coverage critique that "B3 F4a DG can be narrowed by an input condition (R11 cards)"
  held on the old inputs (S22 Arm 2). On the v2 inputs it no longer produces any difference (item 5).
