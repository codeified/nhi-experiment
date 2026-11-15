# Handoff: S29-as-gap sensitivity (P-072) on the coding-rule-v2 inputs (java-implementer, 2026-11-14)

Exploratory. The inputs were recoded after results existed, and S29 has been coded three times, the last two with its
label known. Every figure is verification of implementations or a description of model behaviour on S01-S30. None of
it is validation. The researcher approved the run on 2026-11-14. No code, model, rule, parameter or default changed.

## What was done
1. **Input (commit `bda73d1`).** `results/2026-11-14-v2-s29-gap-sensitivity/scripts/make_s29_gap_input.py` writes
   `inputs/scenarios_v3_signals_v2_s29gap.json` (SHA-256 `14ce862492beabc87cd2c443eeac33509bf0e593f70eb9b8ca78d40d121ad390`). It is a copy of
   the v2 file with S29 D4.1 and D4.3 changed from S:25 to R [25, 100] in both arms (4 cells).
   - The script first asserts the v2 and old hashes and the current codes. It then asserts that every other cell and
     field equals v2.
   - Counts: Arm 1 A/S/S0/M/R/NA 348/98/12/43/6/3; Arm 2 331/98/12/60/6/3. Complete cards: Arm 1 6, Arm 2 2.
   - **Codes used:** the pre-Q109 rule-v2 list (`arm-coding-rule-v2.md` 2.3 row E1; 2.2a row S29 D4.1), as the task
     specified. The old data file differs only in D4.1 (S:25), and P-072's text names only D4.3.
   - Scratch check, not saved: with D4.1 S:25 instead, the S29 baseline levels and decisions of all six headline
     configurations are identical. Stress-test row counts would differ.
2. **Runs** (commands in `run.json`), the same as the primary v2 folders:
   - baselines;
   - coverage completion;
   - swaps 1-3 and pattern tables (needed for the draft's claim 5 and claim 6 figures);
   - v3 detail, against Python targets generated from the unchanged reference code;
   - Report 5 table on six models (Arm 1 and 2; all, complete and gap cards);
   - expert agreement (Expert A + B consensus; researcher column separate).
3. **Comparison** (`comparison/`):
   - `headline_comparison.csv`: 220 headline items from the four deck slides (eval-all, signal-story, learnings,
     v2-vs-v3) and draft section 10. Each item is recomputed by one function for the primary and the sensitivity
     folders. Every quoted figure equals its primary recomputation, except one: the draft's G5 v1 lower bound is -0.06,
     while the saved file has -0.0652.
   - `statement_changes.csv`: 34 statements, each judged YES, NUMBER or NO [opinion]. There are 5 YES.
   - `before_after_counts.csv` and the CSVs beside it come from a parametrised copy of the before/after script.

## Statements whose direction or conclusion changes (S29 as a gap card)
1. v3 label agreement does **not** fall after the recode. It is 21/30 and 20/30 (primary 20, 19).
2. The recode changes **no** v3 baseline decision (primary: 1 per arm, S29).
3. v3 assumed normal to missing (F3a), Arm 2: **0/331** (primary 12/331, all on S29). "0 to 12" becomes "0 to 0". The
   learnings message gets stronger.
4. v3's secondary expert agreement: upper end 0.62 and decision 0.85 in Arm 2, 0.69 and 0.89 in Arm 1 (primary 0.80,
   0.89; 0.84, 0.92). That is back at the old-input level (0.65, 0.85; 0.68, 0.89), so the whole rise comes from S29.
   The lowest end stays 0.94.
5. signal-story: D4.3 no longer has "the highest rate when known": it is 7/15 (0.47) against D5.1 4/8 (0.50).

Number-only changes include:
- v3 own-resolved results: 12 cards; 45/63, 27/63, 25/108.
- Up-moves: S01 only.
- Other models' recode decision changes: each loses S29.
- Worst case lowest end: 0.05.
- Privilege-only upper end: 0.29 to 0.01.

## Tests and verification
- `mvn -o -q clean test`: **326 tests, 0 failures, 0 errors, 0 skipped** (no change to `src/`).
- v3 Java = Python reference: 60/60 baselines; 48/48 per-signal rows and all totals (`v3-detail/java_vs_python_check.txt`).
- Coverage cross-check (second implementation by the same agent, not independent): ALL MATCH on 21,304 rows, 180 v2
  baselines, 872 groups, 1,440 MSE cards, 1,016 rates and 437 intervals.
- Name scan: 149 files, 16 terms, 0 hits.

## Files changed
- New: `results/2026-11-14-v2-s29-gap-sensitivity/` (inputs, scripts, runs, comparison, `run.json`).
- `docs/context/STATE.md`: Implementation section, one dated line. Not committed, because the file also holds other
  agents' uncommitted edits.
- This handoff.

## Commits (local, branch practicum-work; not pushed)
`bda73d1` input and generator; `c764007` results.

## What the critic should check
1. The generator's diff (4 cells) and the choice of codes (pre-Q109 list vs old file).
2. `headline_numbers.py`: that each function measures what the deck or draft statement says. In particular:
   - the point-baseline split;
   - the up-move and transition counts;
   - the F3a and F3b columns.
3. The YES/NUMBER/NO judgements in `statement_changes.csv` (opinion).
4. The expert-agreement drops on secondary outcomes. They come from one card: S29 is the only card whose baseline
   differs between primary and sensitivity, for all six models and both arms
   (`comparison/baseline_decisions_per_card.csv`). For example, v3 moves from Low-Low MONITOR_REMEDIATE to Low-High
   INVESTIGATE, and worst case from Low to High. The size of the drop from one card is worth an independent check.

## Open questions
- None blocking. The researcher (or research-modeler) decides whether the S29-as-gap figures go beside the primary
  figures in the deck and draft, and how the five YES statements are reworded.
- Q68-Q72 are still open. This run uses the same readings as the primary run.
