# Handoff: coding rule v2 applied as new data files, Q67 step rule, Report 5 table, full re-run (java-implementer, 2026-11-14)

Exploratory throughout: the inputs were recoded after results existed, and neither the coder nor the researcher is
blind. Every figure is verification of implementations or a description of model behaviour on S01-S30, not validation.

## What was done
1. **Data (commit `fac5b58`).** `results/2026-11-14-v2-data-recode/recode_v2.py` wrote
   `docs/nhi-v3-reference/data/scenarios_v3_signals_v2.json` (SHA-256 `cdf2f0087368e4b7bb7294a69007f3ec65738b4456a2830a325097a7802c1e33`)
   from the unchanged old file (`9bba3e7e4c154cac08d60979b78841ab2bbd824c7fb6be0d1ee0c5328a5632fd`). Before writing it checked the old
   file hash, the old counts, every old code of the 38 listed cells in both arms (76 checks), and the 10 kept cells of
   section 2.2a. It then applied the list and checked the result: Arm 1 A/S/S0/M/R/NA 348/100/12/43/4/3, Arm 2
   331/100/12/60/4/3, 112 evidenced cells per arm, complete cards Arm 1 S01 S03 S06 S10 S18 S24 S29 and Arm 2 S06 S10 S29,
   R cells S05 D6.1, S09 D1.2, S13 D4.1 and S13 D4.3, S23 D4.1 = S:50, the R11 precondition on S04 only, the arms differing
   only in the 17 "Not stated" D4.3 cells, and a cell diff equal to the list. The only change that is not a cell is the
   A legend ("used in both arms"; section 6 step 1). The guide-based file
   `src/main/resources/threemodel/nhimg_card_codes_first_pass_v2.json` (`7ab683d189aa4cf739da7f435316b20f10ceec8ef8192b52572ea3c8e2cbdec7`)
   differs from the old one (`c3d08f2d...c16e`) only in S04 exposure 7 -> 7p and its version line.
2. **Code (commits `ddb3f10`, `cd28814`).**
   - `PerturbationProtocol`: the Q67 guide-based step rule (`GuideShiftRule.Q67`, default). Steps are 2 points on each
     unit's own scale (factors 0..9; W 0..9, R 1..7, C 1..9, S 1..7, the Unknown low/high of card-scores 2.1). Control is
     never shifted. The degraded range is clipped to the unit's scale, and "p" keeps its open ceiling. A wrong-value step
     runs only where the full step fits; otherwise it is skipped and recorded in `Result.skipped()`. The old rule
     survives as `CLIP_0_9_LEGACY` (`--nhimg-shift-rule=clip09-legacy`) only to reproduce earlier outputs.
   - `ThreeModelRunner` and `CoverageCompletionRunner` take the option. Under Q67 they print one extra summary line with
     the skipped count (77: F4-N-b 51, F4-dim-N 26).
   - `V3ExperimentRunner`: `--expected=` option.
   - New `experiments.report5protocol.Report5AllModels` and `experiments.runners.Report5AllModelsRunner`, run by
     `run-report5-all-models-java.sh`. This is the Report 5 table for six models on all 30 cards, Arm 1 and Arm 2, with
     three card sets (all, complete, gap). It reports category-sensitive or changed counts, decision changes split up and
     down, false reassurance, unnecessary escalation, opposite-direction shifts, point-to-range rows, a reading-aid count
     of rows whose baseline was already a range, NO/DG/skipped counts, MSE, a card-cluster bootstrap (B 10,000, seed
     20261114, only with at least 8 cards; guide-based counts only), and the Report 5 reference column read from
     `experiment-results/nhi5-java-run/`. Outputs: a long CSV, the row CSV, the skipped-steps CSV and rendered markdown.
3. **Runs on the v2 inputs.** The command for each run is in its `run.json`:
   - three-model runner (baselines of v3, B2, guide-based, B1 and B3);
   - coverage completion (all six models, all families, statuses, MSE);
   - swap runs 1 to 3;
   - v3 detail, against v2-data targets regenerated from the unchanged reference code into the results folder;
   - the Report 5 table (and the same code on the old inputs as "before");
   - pattern tables (a parametrised copy of the script);
   - expert agreement (`analysis_v3.py`: Expert A and Expert B with equal weight as the reference, the researcher in a
     separate column).
   The Azure layer was not run.
4. **Before/after** in `results/2026-11-14-v2-before-after/`: counts first (`before_after_counts.csv`), then per-card
   baselines, distributions, change rates, MSE, swap, agreement, pattern classes and Report 5 cells, plus `note.md`.

## Decisions implemented
Q67 (guide-based step rule for both protocols); Q94-Q113 and the block acceptance of Q99-Q107 (the recode, applied as a
new file; Q105 S04 7 -> 7p; Q106 Report 5 table on all 30 cards); P-062 with amendment 1a (P-069) as the table
specification; the expert-reference weighting ruling (equal-weight experts, researcher in a separate column).
Formal status of all of these is the researcher's. **Q68-Q72 are still OPEN**: the table follows the research-modeler's
recommendations (guide column kept, counts only; MSE means with "not comparable across columns"; Report 5 decision
change from saved files, own policy; worst-case degraded DG except where the capability rule can act, per section 1a
item 5; each model's own unknown rule).

## Tests and verification
- `mvn -o -q clean test`: **326 tests, 0 failures, 0 errors, 0 skipped** (300 existing + 26 new: `GuideShiftRuleQ67Test` 9,
  `Report5AllModelsTest` 12, `RecodedInputFilesTest` 2, `CoverageRegressionTest` +3).
- **Existing tests edited.** `CoverageRegressionTest` now runs its byte-identity checks under the legacy rule. It also
  checks the recorded coverage and swap 1-3 folders byte for byte, and that the Q67 default differs only on guide-based
  shift lines. `UiRunByteIdentityTest.defaultInputsReproduceTheRecordedCliFolders` and
  `UiControllerTest.swapOnly...` compare the UI's Q67 output with the recorded folders on every line except guide-based
  shift lines (helper `GuideShiftLines`). Reason: those folders predate the researcher's Q67 ruling.
- **Old inputs against tag `pre-recode-2026-11-14`.** There are 8 CLI invocations. Under the legacy rule, all 152 files
  are byte-identical (stdout with the tree root normalised). Under the Q67 default:
  - v3 default, v3 variant and Nhi5 are byte-identical.
  - Coverage, three-model and swaps 1-3 differ only in guide-based rows. 33 F4-N-b rows are removed: steps that leave the
    unit's own scale, such as R 7 +2, C 8/9 +2, C 1 -2, S 1 -2, S 7 +2, age/exposure 1 -2, and usage/ownership/age 8 +2.
    28 F4-dim-N rows are removed (13 factor twins and 15 impact shifts with a changed part set), and 12 F4-dim-N rows are
    added.
  - No degraded row changes its output.
  - Full list: `results/2026-11-14-v2-q67-rule-old-data/q67_row_diff.csv`.
- **Cross-checks on the v2 inputs (same agent, not independent).** The coverage cross-check gives ALL MATCH: 21,444
  perturbation rows with status, 180 v2 baseline rows, 872 summary groups, 1,440 MSE cards, 1,016 rate rows and 440
  bootstrap intervals. v3 matches the Python reference on the v2 targets: 60/60 baselines, and 48/67, 28/67, 26/116 on 13
  eligible cards with all per-signal counts equal. The generator reproduces the current pack files byte for byte from the
  old data.
- **Self-checks.** The pattern-table and expert scripts run on the old folders reproduce the earlier outputs byte for
  byte.

## Headline before/after (exploratory; full tables in `results/2026-11-14-v2-before-after/`)
- Complete cards: Arm 1 14 -> 7; Arm 2 9 -> 3. v3 gap cards: Arm 1 14 -> 17; Arm 2 16 -> 18.
- Decisions changed (of 30): v3 1 per arm (S29, INVESTIGATE -> MONITOR_REMEDIATE); v2 7 / 5; weighted average 3 / 2;
  privilege only 5 / 2; worst case 10 / 6; guide-based 0.
- v3 Report 5 protocol on its own resolved Arm 1 cards (16 -> 13): missing 47/77 -> 48/67; degraded 29/77 -> 28/67;
  incorrect 30/134 -> 26/116.
- Report 5 table, all 30 cards, Arm 1, missing category-sensitive: v3 84/114 -> 93/112; v2 77/114 -> 86/112; weighted
  average 59/114 -> 59/112; guide-based 98/106 (unchanged). Worst-case incorrect: 44/199 -> 29/197.
- QWK with the Expert A + B consensus (risk at its lowest end, Arm 2): v3 0.94, guide-based 0.49, weighted average 0.15
  and v2 0.18 are unchanged; privilege only 0.53 -> 0.50; worst case 0.01 -> 0.11. Researcher column (separate): v3 0.79
  before and after.
- Pattern classes: G5 (removal vs shift, Arm 2, four-model, interval rule) moves from generic to partial (v2 no longer
  shows it). 9 and 8 primary four-model rows change class (interval and direction rules respectively).

## Files changed
- New: `docs/nhi-v3-reference/data/scenarios_v3_signals_v2.json`,
  `src/main/resources/threemodel/nhimg_card_codes_first_pass_v2.json`, `run-report5-all-models-java.sh`,
  `.../experiments/report5protocol/Report5AllModels.java`, `.../experiments/runners/Report5AllModelsRunner.java`, and 4
  test files plus the `GuideShiftLines` test helper.
- Modified: `PerturbationProtocol.java`, `ThreeModelRunner.java`, `CoverageCompletionRunner.java`,
  `V3ExperimentRunner.java`, `CoverageRegressionTest.java`, `UiRunByteIdentityTest.java`, `UiControllerTest.java`, and
  `docs/context/STATE.md` (Implementation section only; not committed, because the file also holds other agents'
  uncommitted edits).
- Results: the ten `results/2026-11-14-v2-*` folders (data recode in `fac5b58`; the rest in `b702eb8`).

## Commits (local, branch practicum-work; not pushed)
`fac5b58` data, `ddb3f10` code, `cd28814` code (reading-aid sub-row), `b702eb8` results.

## What the critic should check
1. The recode script against arm-coding-rule-v2.md section 2.2, row by row (it holds the list as data).
2. The Q67 reading of "own scale" for likelihood factors (0..9, register 2.2.3). Should a factor's scale be its anchor
   range, for example exposure 1..9? If so, exposure 1 -2 would be skipped as now, but its degraded floor would be 1, not
   0.
3. That impact dimension shifts (F4-dim-N) move only the parts where the full step fits. When no part fits, the test is
   skipped and counted. This mirrors the signal-model F4-dim reading.
4. The Report 5 table: on gap cards, missing and degraded rows are category-sensitive by construction (the sub-row
   counts them). The worst-case degraded T rows on S04 follow section 1a item 5, which was not separately ruled. The
   Report 5 reference decision-change rows (106/130 for missing and degraded) are mostly baselines moved down to
   INVESTIGATE by Report 5's own policy.
5. The expert-agreement copy (`analysis_v3.py`): the researcher column uses the same 29 cards and its own bootstrap tag
   (`researcher_column`). The researcher kept the draft on 28 of these 29 cards.
6. The name scan, and that no input with names was copied.

## Open questions / not done
- Q68-Q72 open (readings above). Q41 is now answered by the Q67 ruling; OPEN_QUESTIONS.md not edited (instruction).
- Not done: Python cross-check of the swap runs on the v2 inputs (the old scripts read fixed paths); the
  resolved-set side check of the Report 5 table (section 5 mentions it; section 1a replaced the card set); Azure layer.
- `docs/research/code-structure.md` still says the Report 5 protocol on six models is not implemented. It is a research
  document, so I did not edit it.
- The reference pack's `expected_outputs.json` and `perturbation_expected.json` remain old-data targets. Whether to
  install the v2-data targets there (section 6 step 2) is for the research-modeler or researcher.
