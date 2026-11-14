# Java-implementer: swap reporting run (v3-swap vs NHIMG N-S3) and touched counts (appendix-only; verification)

## What was done
- On the researcher's instruction (DECISIONS.md, 2026-11-13 late), I ran one reporting run. It pairs v3 with the NHIMG
  rule against the existing NHIMG variant N-S3, the likelihood-level floor. Both go through the baseline and the full
  common perturbation protocol. Before this run, N-S3 had no perturbation rows.
- The pairing proposal (P-046) is still **Proposed**. No model behaviour, rule, parameter or default changed.
- **Wiring only** (`ThreeModelRunner`):
  - new option `--nhimg-variant=primary|N-S3`, through `parse()` and an `Options` record;
  - a `run(..., NhimgConfig)` overload (the old int overload delegates to it);
  - a guard so that only primary-derived configurations or exactly `NhimgConfig.nS3()` can run;
  - N-S3 cannot be combined with `--nhimg-unknown-factor-low`.
- **Label choice:** the N-S3 CSV label is `N-S3`. `describe()` would give "N-S3 unknownRule=v3", which would mislabel
  the variant. Existing labels are unchanged.
- I counted the inputs and cards that each swap run actually touched, for runs 1, 2 and 3, at baseline and per pattern
  G1-G6 (`touched_counts.txt` / `.csv`). These are counts only: no levels and no per-card decisions.

## Files changed
- `src/main/java/com/nhi/experiment/threemodel/ThreeModelRunner.java` (wiring)
- `src/test/java/com/nhi/experiment/threemodel/NhimgUnknownRuleSwapTest.java` (5 tests)
- new `results/2026-11-13-unknown-rule-swap-ns3-pairing/`
- `docs/context/STATE.md` (Implementation only) and this note

## Test results
- `mvn -q clean test`: **225 tests, 0 failures, 0 errors, 0 skipped**.
- The new tests cover:
  - parsing (defaults, explicit primary, N-S3 selects the unchanged definition, rejects unknown variants and the
    conflicting option);
  - the config overload byte-identical to the int overload;
  - the pairing run: v3, B2, B1 and B3 equal run 1; the NHIMG rows equal the first-pass N-S3 rows; every NHIMG
    perturbation baseline equals the N-S3 assessment of its card.
- Regression: the default, explicit-off, run 1 and run 2 settings and `run-v3-java.sh` are byte-identical to the
  recorded folders (`regression_check_stdout.txt`).
- Python cross-check of run 3: ALL MATCH. It is a second implementation by the same agent, so not independent. The
  wrapper self-checks on the first-pass run and run 1 also match, and the 3 negative controls fail.

## Touched counts (from `touched_counts.txt`)
| | Run 1 (v3 floor; NHIMG primary) | Run 2 (NHIMG U low 0; v3 default) | Run 3 (v3 floor; NHIMG N-S3) |
|---|---|---|---|
| Inputs eligible | v3 Arm 2: 19 cells / 18 cards; Arm 1: 2 / 2 | NHIMG: 65 U codes / 29 cards | both of these |
| Baseline cards changed (any output) | v3 7 (Arm 2), 1 (Arm 1) | NHIMG 29 | v3 7 / 1; NHIMG 29 |
| Of which risk/level, decision or gap changed | 3 / 1 | 17 | v3 3 / 1; NHIMG 6 |
| Of which decision changed | 0 / 0 | 6 | v3 0 / 0; NHIMG 4 |
| Perturbation rows touched | v3 376 / 2901 | NHIMG 822 / 1361 | v3 376 / 2901; NHIMG 383 / 1361 |
| Rows where the decision-change outcome differs | v3 3 | NHIMG 148 | v3 3; NHIMG 120 |

- The weighted-average model, B1 and B3 are touched 0 times in every run.
- Per-pattern counts are in the file. **No pattern has been classified for any run**: no bootstrap code exists, and
  the minimum effect size e is deferred.

## Commits
None, per the instruction. HEAD is 229883b and the tree is dirty. The code is identified by the SHA-256 values in
`run.json`.

## What the critic should check
- That the runner change is wiring only (diff `ThreeModelRunner`), and that N-S3 is unchanged.
- That "touched" is defined sensibly in `count_touched.py`. A perturbation row counts as touched when a base or
  perturbed level, decision or gap differs from the switch-off run.
- The pattern-to-family map in `count_touched.py` (G1-G6, from plan 11.4).
- Whether run 3 is enough for P-046. In run 3 the weighted-average model still has no floor (ruling A3), so the shared
  rule covers two of the three models.

## Open questions
- None new. This run bears on Q46 and Q49: the counts asked for are now available. Q38, Q42 and Q47 still affect the
  NHIMG rows of run 3. P-045 (driver versus damage floor) is present in run 3's v3 rows, exactly as in run 1.
