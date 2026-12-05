# Addendum: deck switch to Arm 2 as primary, and model-set consistency (2026-11-15)

_Independent critic. Reviewed: the published deck (`deckpub/project/`, `deck.json` order; `defensible.html` ignored),
against the researcher's 2026-11-15 decision "Arm 2 is the primary arm for every reported result". The coordinator
widened the task to a slide-by-slide review of every main slide for model-set consistency, ordering and reading. This
file contains model output and expert-agreement figures, so do not show it to the blind second coder (P-066). No
participant is named. I edited no slide._

## Method (reproducible)
I wrote my own scripts. I did not reuse the switching agent's `scratchpad/arm2/` scripts. All scripts use the
standard library only, were run with `python3 -I` and are kept outside the repository in `.../scratchpad/critic-arm2/`:
- `ext.py`: slide text and notes.
- `chk_r5.py <report5_rows.csv>`: for every model and arm it computes:
  - the single-level baseline (low = high, per card);
  - missing and degraded on single-level and all cards (T rows; `pertLow != pertHigh`, cross-checked against the flag);
  - wrong ±25 with under- and over-reporting;
  - decision changes with up and down directions;
  - v3 transitions and up-move cards;
  - drivers by area (all three tests, T rows);
  - v3 per-signal counts on v3's own resolved cards.

  It was run on the primary run (`2026-11-14-v2-report5-protocol-all-models`) and on the S29 run
  (`2026-11-14-v2-s29-gap-sensitivity/report5-protocol-all-models`).
- `chk_data.py`: provenance counts, complete cards and S04 codes, from `scenarios_v3_signals.json` (old) and
  `scenarios_v3_signals_v2.json` (new).
- `chk_mse.py`: v3 minimum sufficient evidence (MSE) from coverage-completion `mse_cards.csv`.
- Inline checks:
  - label agreement (v3 `v3_baseline.csv` decision against `expected_action_report5`);
  - High-or-above at the lowest level on the 29 expert cards (v3, worst case, equal-weight, v1);
  - S04 D1.3 rows.
- Read directly:
  - `report5_tables.md` (Arm 1 and Arm 2 MSE rows);
  - S29 `comparison/headline_comparison.csv` (label agreement LA, F3a);
  - `experiment-results/nhi5-java-run/` by-dimension CSVs and `nhi5_run_summary.txt`.

## Summary table (ranked by impact on what the audience takes away)

| # | Issue | Slides | Severity | Tag |
|---|---|---|---|---|
| 1 | v2 is the first column of eval-all, and its 29/29 single-level figure reads as "best". The row label does not say that certainty is not accuracy | eval-all | High | evidence-backed (order, 29/29 cause); opinion (reading risk) |
| 2 | The model set and model order differ from slide to slide. v2 is absent without saying so on four slides. models-vs-experts is sorted by kappa (an implied ranking) and is titled "Every model" | eval-all, drivers-all, models, models-vs-experts, finding2, experiment-flow, cover | Medium | evidence-backed |
| 3 | The "combining style" explanation no longer orders v3 and v1 on missing evidence in Arm 2. v1 (additive) is at 77% and v3 (worst signal) at 72%. The eval-all closing line and the eval-read card title "Averaging moves least" generalise beyond what the numbers show | eval-all, eval-read | Medium | evidence-backed (numbers); opinion (wording) |
| 4 | Three sets of notes still say the Arm 2 figures are "not yet checked by the critic". They are now checked | eval-all, drivers-all, signal-story | Low | evidence-backed |
| 5 | The researcher's viewer copy (`artifact-files/.../project/slides/`) still has Arm 1 text on the switched slides (for example summary "13 cards", "29 of 38"). Only the published copy is on Arm 2 | all switched slides | Low (procedural, but could put the wrong version on screen) | evidence-backed |
| 6 | Small wording: experiment-flow says v2 scores "all 30 cards"; cover says "our earlier model" (ambiguous between v1 and v2); example-s04 says "exposure: not stated", but the coded signal is credential leakage (D5.2), not network exposure (D5.1) | experiment-flow, cover, example-s04 | Low | evidence-backed |

**No Arm 2 number on any slide is wrong.** Every figure in the switch list reproduces. Details follow.

## 1. Arm 2 figures: all reproduce [evidence-backed]

| Claim (slides) | Mine | Verdict |
|---|---|---|
| Single-level baseline v3 12/30, v1 10/30, privilege only 12/30 (also guide 3, equal-weight 16, worst 30) | Same; v3 cards S03 S06 S10 S12 S13 S14 S17 S18 S24 S26 S29 S30; v3 gap flags 18 | Correct |
| Missing, single-level cards: v3 43/60, v1 36/47, equal-weight 32/77, privilege 19/22 (guide 6/14) | Same (the flag and `pertLow != pertHigh` agree on every row) | Correct |
| Blurred: 26/60, 14/47, 10/77, 18/22 (guide 2/13) | Same | Correct |
| All-card notes: missing 95/101/67/29 and 98/106; degraded 78/79/45/28 and 98/109; 52 of 112 by construction | Same; 52/112 is in `report5_tables.md` | Correct |
| Worst case wrong 25/197, false reassurance 11, escalation 14 | 25/197, 11/99, 14/98 | Correct |
| v3 wrong 45/197, 31/99 and 14/98 (process, learnings, example-s04) | Same in both arms | Correct |
| Drivers by area, every cell (v3, v1, equal-weight, worst case, privilege 52/123) and consequence directions: v3 35 down / 6 up; v1 3/31; equal-weight 5/26; worst 7/25 | Every cell and direction is the same. The bold cells are the row maxima by count (guide-based: capability 18/86) | Correct |
| drivers-all notes: "24 of its 35 down-moves go to Investigate, 10 Critical to High" | 22 High→Investigate + 2 Critical→Investigate = 24; 10 Critical→High; 1 Investigate→Monitor | Correct |
| v3 per signal on the 12 cards: criticality 18/44 (6/12, 5/12, 7/20), permission depth 15/40 (10 cards), least-privilege gap 10/19 (5), asset consequence 9/47, leakage 4/12 (3), network exposure 1/4 (1), D3.2 3/8, D4.2 3/15, D2.1 1/7, D2.3 1/3, D1.1 0/13; D1.3 and D3.3 on no resolved card | Same | Correct |
| Missing decision changes: v3 32/112 (29 down, 3 up, all on S29); v1 31, equal-weight 32, worst case 37 (all up); guide 24 (3/21) | Same. Down-moves: 20 to Investigate, 9 Critical→High; 27 of 29 keep the upper level | Correct |
| MSE (Arm 2): 12/12, mean 2.42, range 2-3; exact 7/12, mean 3.14; selectable 3-9 (mean 5.17); assumption-inclusive exact mean 7.92 | Same (`mse_cards.csv`) | Correct |
| eval-all notes, MSE for the other models (v1 10/10 2.50, equal-weight 16/16 2.44, and so on) | Equal to `report5_tables.md`. That table counts TRIVIAL cards as achievable at size 0, by its documented rule, so v1 is 8 SOLVED + 2 TRIVIAL in `mse_cards.csv` | Correct for its source |
| 65% (331/510) assumed normal | 331/510 = 64.9% | Correct |
| Label agreement 19/30 (20/30 with S29 as a gap card) | 19/30 from `v3_baseline.csv` against `expected_action_report5`; 20/30 is from `headline_comparison.csv` (LA) | Correct |
| Complete cards 9 → 3 (Arm 2) | Old file: 9 (S06 S10 S12 S13 S14 S16 S17 S28 S30); new file: 3 (S06 S10 S29) | Correct |
| S04: 3 stated, 4 missing (D1.2, D5.2, D6.2, D4.3), 10 assumed normal; D1.3 +25 → lowest level High, decision High; missing → Investigate; "same answer" in Arm 1 | Same; Arm 1 has 3/3/11, and the baseline and D1.3 rows are identical | Correct |
| F3a (learnings 4): 50 of 331, 12 decisions, all on S29; 0 with S29 as a gap card | `headline_comparison.csv` F3a-v3-arm2 | Correct |
| High or above at the lowest level (summary, finding2): v1 0, equal-weight 0, v3 16, worst case 27 | Same (29 cards, S24 left out) | Correct |
| S29 Arm 2 figures: v3 missing 40/56, degraded 25/56, false reassurance 31/97, escalation 13/96; missing 29 down / 0 up; per signal LP gap 7/15 (4 cards), criticality 17/40, permission depth 15/36, asset consequence 8 (LP gap fourth) | Same, recomputed from the S29 run's own `report5_rows.csv` | Correct |
| Kappas (0.94, 0.80, 0.89; S29 0.62 and 0.85) | Already Arm 2; checked in earlier critiques; unchanged | Correct |

## 2. Arm 1 side-check notes: all correct [evidence-backed]
Each of these matches my Arm 1 output:
- eval-all: every Arm 1 cell, and the MSE row (13/13 2.38; v1 14/14 2.43; privilege 20/20 0.95), from
  `report5_tables.md` line 30.
- eval-read: v3 flags 17.
- drivers-all: v3 36 down / 9 up, with 23 to Investigate and 10 Critical→High; v1 2/41; equal-weight 7/17; worst
  case 9/21.
- signal-story: 21/48, 10/50, 15/44, 10/19, 4/8 and 348/510.
- summary: "6 extra up-moves all on S01". Arm 1 has S01 6 and S29 3; Arm 2 has S29 3. S01's Arm 2 baseline is Low to
  Moderate, Investigate.
- learnings: 28 of 29 keep the upper level; with S29 as a gap card, 29 down / 6 up; F3a 21/348 on S01 and S29.
- conclusion: 38/112 (34%).
- v2-vs-v3: label agreement 20/30 (21/30 with S29 as a gap card).
- disclosures and limits: 14 → 7 complete cards; 348 (68%).
- example-s04: 3/3/11.
- card-bases: 67/68/77/31/14.

S29 Arm 1 (45/63, 27/63; LP gap 7/15 below network exposure 4/8) also matches.

## 3. Switch-specific checks
- **No Arm 1 figure is presented as primary** [evidence-backed]. I scanned the visible text of every slide in
  `deck.json` for Arm 1 values (13 cards, 38 changes, 48/67, 348, 68%, 14 → 7, 20/30 and 21/30 as primary). The only
  hits are labelled arm descriptions (tests, example-s04 footer, v3-vs-experts S01 row, finding1 swap reach). These
  are correct.
- **Disclosure sentence present** on disclosures and card-bases. tests says "Arm 2 (reported)", and its notes give
  the decision and its date [evidence-backed].
- **Summary layout edit kept** [evidence-backed]. The takeaway paragraph style
  (`min-height:193px; transform:translate(0, -78px); ... flex:0 0 auto`) is byte-identical to the researcher's viewer
  copy. Only the text changed.
- **"What this tells us" lines on Arm 2**:
  - Hold: summary, drivers-all, signal-story, learnings, process, conclusion, disclosures, limits, example-s04.
  - The change from "barely moves" to "moves least" holds. Equal-weight is lowest of the signal models on every row:
    42%, 13%, 10%. Guide-based is 43% and 15%.
  - The exposure wording on signal-story holds: 1 card, 1/4.
  - The note "v1 now above v3 on missing" holds: 77% against 72%.
  - Item 3 below is the exception.

## 4. Model-set consistency (coordinator point 1)
**Proposed rule** [opinion; the suggested rule is sound and I adopt it]:
- Six compared models, always in this order: v3 · guide-based · v1 · equal-weight average · privilege only · worst
  case.
- v2 (18 signals) appears only as a reference on its own data. It goes last and is visually set apart, headed
  "Reference: v2 · 18 signals, own data".
- Wherever v2 is absent, the footer says why.
- Fixed order avoids an implied ranking. Any sorted view must say "sorted by X, not a ranking".

Where each slide breaks it [evidence-backed, from the slide HTML]:

| Slide | Now | Fix |
|---|---|---|
| cover | "six models plus our earlier model as a reference" | "six models, plus v2 (our 18-signal model) as a reference on its own data" ("earlier model" could mean v1) |
| summary | "with six models" | Consistent. Optional: add "(v2 as a reference)" |
| experiment-flow | Step 3 "v1 → v2 → v3 ... and four comparison models" (7 named); step 4 "Every model scores all 30 cards (v2: its own data)" | Step 4: "Every compared model scores all 30 cards; v2 (reference) runs on Report 5's own 29" |
| models | v2 is row 2 | Move v2 to the last row and shade it or set it apart, labelled "Reference (own data)". Row order as in the rule |
| eval-all | v2 is column 1 | See section 5 |
| drivers-all | No v2; order v3, v1, equal-weight, worst, privilege, guide | Rule order. Add to the footer: "v2 not shown: its own run measures range widening on its own 18-signal data, not decision change (see notes)" (section 6) |
| finding2 | No v2; not stated | Footer: add "v2 not shown: not run on the review cards' inputs" |
| models-vs-experts | Title "Every model against the expert review"; rows sorted by kappa | Title "The six compared models against the expert review"; rows in rule order; footer: "v2 not shown: own data" |
| finding1 | No v2 (not part of the swap) | Optional footer: "v2 not in the swap runs" |
| v3-vs-experts, learnings, process, conclusion | v3, or named subsets | No change |

Note on models-vs-experts [opinion]: sorting by kappa puts v3 on top. On an anchored review this is the strongest
implied ranking in the deck. Rule order keeps v3 first anyway, but it stops the eye from reading a league table down
the column.

## 5. eval-all ordering and reading (coordinator point 2)
- Why v2 is 29/29 [evidence-backed]. `nhi5_run_summary.txt` reports "Numeric complete-evidence scenarios: 29;
  Pre-existing evidence-gap scenarios: 1" (S02, excluded), and "post-adjudication baseline consistency is not
  independent model validation". v2 resolves every card it reports because its own cohort is the complete-evidence
  cards. Worst case is 30/30 because it never produces a range (every unknown is set to 100). Neither figure says
  anything about accuracy.
- Exact fixes:
  1. Column order: v3 · Guide-based · v1 · Equal-weight avg. · Privilege only · Worst case, then a separated last
     column headed "Reference: v2 · 18 signals, own data".
  2. Row 1 label: "Cards given one level (no range): certainty, not accuracy".
  3. Add this line before "What this tells us": "Reading the table: higher means the answer is more certain (row 1)
     or moves more often (other rows); neither means more correct. v2 is 29/29 because Report 5's own cards had
     complete evidence after adjudication (S02 excluded); worst case is 30/30 because it never gives a range."
     If space is short, put the v2 and worst-case clause in the notes and keep the first sentence.

## 6. drivers-all and v2 (coordinator point 3)
**Recommendation: do not add a v2 row. State the absence.** [opinion, with evidence-backed reasons]:
- v2's saved by-dimension outputs count **category-sensitive runs** (the range widens). drivers-all counts
  **decision changes**. v2's decision changes are mostly mechanical: missing 106/130, because any uncertainty goes to
  Investigate.
- The data differ too: 18 signals, Report 5's own 29 cards, and v2's own dimension names.
- A row in the same grid would invite a like-for-like reading the slide itself warns against.

Footer wording: "v2 not shown: its saved run counts range widening on its own 18-signal data, not decision changes."

For the notes (exact, from `experiment-results/nhi5-java-run/`), v2 range widening by dimension, as missing + degraded
+ incorrect (k/n):
- D1: 15/64 (23%)
- D2: 9/24 (38%)
- D3: 5/20 (25%)
- D4: 45/114 (39%)
- D5: 19/47 (40%)
- D6: 103/226 (46%)

Missing alone: D6 47/58 (81%), D4 19/29, D1 11/18, D5 9/13, D2 5/7, D3 3/5. The totals reproduce eval-all's v2 column:
- missing 94/130;
- degraded 51/130;
- incorrect 51/235, with 27 false reassurance and 24 escalation.

So consequence (D6) leads v2 by count too, which is consistent with the slide's story. Observation: v2's degraded and
incorrect counts per dimension are identical (28, 13, 5, 2, 2, 1). This is plausible if no signal changes category in
both directions, but it is unchecked. If the row is ever added, confirm it from `nhi5_*_by_signal.csv` first
[evidence-backed: equality; opinion: cause].

## 7. Other reading issues (coordinator point 4)
- **Item 3, combining style** [evidence-backed numbers; opinion wording]:
  - The evidence: on missing evidence, v1 (additive, 77%, 36/47) is above v3 (worst signal, 72%, 43/60). The order
    reverses on blurred (v3 43%, v1 30%) and on wrong (v3 23%, v1 11%). In Arm 1 v1 was below v3 on missing as well
    (62%).
  - Against the challenge: the claim is hedged ("consistent with"), and it still holds at the extremes (privilege
    only most, equal-weight least).
  - Fixes:
    - eval-all last line: "Reading little goes with moving most (privilege only) and averaging all signals equally
      with moving least; between v3 and v1 the order depends on the test (v1 higher on missing, v3 on blurred and
      wrong)."
    - eval-read card title: change "Averaging moves least" to "The equal-weight average moves least". v1 also
      averages, and on missing it moves more than v3.
  - Test that would settle it: for v1, split the missing single-level rows by whether the widened range comes from a
    high-weight dimension.
- **Item 4**:
  - eval-all notes: replace "the Arm 2 split is recomputed from the same saved rows and not yet checked by the
    critic" with "Arm 2 split critic-checked 2026-11-15 (arm2-switch addendum)".
  - drivers-all notes: replace "not yet checked by the critic (the Arm 1 table was critic-checked on 15 Nov)" with
    "critic-checked 2026-11-15 (both arms)".
  - signal-story notes: replace "Arm 2 figures not yet critic-checked" with "Arm 2 figures critic-checked
    2026-11-15".
- **Item 5**: present from the published copy, or sync the viewer copy before the talk. `diff` shows the viewer
  summary still says "13 cards" and "29 of 38 ... (38, 24, 35)".
- **Item 6**:
  - experiment-flow: see the table in section 4.
  - cover: see the table in section 4.
  - example-s04 card 1: change "Access needed, contents, rotation and exposure: not stated" to "Access needed,
    contents, rotation and leak history: not stated", or keep the card quote and change card 2 to "leakage
    (exposure)". Otherwise the reader looks for network exposure, which is coded assumed normal. This is a reading
    point, not a coding change.
- card-bases: the "Used on" entry for the 12 resolved cards omits summary, process and tests (cosmetic).
- Rows where "higher" is not "better": eval-all (all rows, fixed by the reading line), drivers-all (more changes is
  not more importance; already said in the notes) and finding2 (more High is not better; the reading line covers it).
  No further change is needed beyond section 5.

## 8. Earlier items
- From the takeaways critique: fixes 1-6 remain applied. The drivers-all headline no longer says "every signal
  model". The guide bold is on capability.
- The S29 sensitivity (P-072) is now reported on the Arm 2 basis throughout.
- Still open and outside the deck: C2 (circularity), C5 (assumed normal) and P-066 (blind second coder).

## 9. Verdict
**Arm 2 switch: verified. Every number is correct, no Arm 1 figure is presented as primary, the disclosure is
present, and the layout edit is kept.**

**Do not lock yet. Make these minimal fixes first**, all text or ordering, with no number changes:
1. eval-all: reorder the columns, set v2 apart as the last column, relabel row 1, and add the reading line
   (section 5).
2. Apply the model-set rule on models, models-vs-experts (rule order and title), drivers-all, finding2,
   experiment-flow and cover (section 4 table). For drivers-all, add the v2-absent footer rather than a row
   (section 6).
3. eval-all closing line and eval-read card title (section 7).
4. Change the three "not yet checked by the critic" notes (section 7).
5. Present from the published copy, or sync the viewer copy.
6. Optional: example-s04 "leak history"; card-bases "Used on".

After fixes 1-5 the deck can be locked without another critic pass. I suggest only a visual check of the eval-all
and models-vs-experts layouts in the viewer [opinion].
