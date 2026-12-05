# Java-implementer: coverage completion across six models (verification only; added after first results were seen)

Run on 2026-11-13; note written 2026-11-14. The folder contains model outputs; the researcher stays blind until their own
coding is done. No participant names appear in any new file.

## What was done
- Authority: the section "Researcher responses to the coverage-completion proposals" at the end of `DECISIONS.md`
  (P-051 to P-057, the Q38 flag rule, the v2 written contract). Specification: `docs/research/coverage-completion-proposal.md`
  sections 2-9. Formal status of every item is the researcher's to mark.
- Researcher override implemented: v2 is in the generic-pattern model set. Every perturbation row and summary carries a
  `patternSet` column: `3-model+4-model` (v3, weighted-average, NHIMG-based), `4-model-only` (v2 X1/D-a),
  `outside (baseline comparator)` (B1, B3), `appendix (sensitivity)` (v2 X2, v2 D-c). No pattern was classified.
- Step 1: v2 adapter on the 17 v3 signals. Crosswalk X1 (primary) and X2. Bounds come from two calls of the unchanged
  `RiskCalculatorV2`. Decision D-a (shared `RangeDecision`, primary) and D-c (unchanged `DecisionEngineV2` with native
  confidence from `EvidenceCompletenessEngine`, mapped per proposal section 4). The engine and model classes are unchanged
  (git diff is empty).
- Steps 2-3, 5-6: the unchanged `PerturbationProtocol.signalModel` for v2 (three configurations), B1 and B3 (primary
  variant), beside v3 and the weighted-average model, both arms, all 30 cards. The NHIMG-based model goes through the
  unchanged `PerturbationProtocol.nhimg`.
- Row status on every row of every model. NO comes from the input set: B1 reads D4.1-D4.3, every other signal model reads
  all 17 signals, and NHIMG reads every code. DG is B3 F4a. NA is used for B3 gap outcomes and for the swap of B1 and v2.
- Rates come from T rows only (`perturbation_summary.csv`). The "before relabelling" rates (all rows, NHIMG flags fixed)
  are in `perturbation_summary_before_relabelling.csv`, which is byte-identical to the first-pass summary. The paired
  view is `perturbation_before_after_relabelling.csv`; for NHIMG it adds a status-only and a flag-rule-only column.
- Step 7 (swap): no new run. Statuses are in `swap_status.csv`: B1 and v2 NA, B3 NO, weighted-average "not applied (A3)".
- NHIMG flag rule: when a flag that the card sets has its premise removed, it is off in the low vector and on in the high
  vector. The rule is used in both the perturbation and the MSE.
- Step 4: generalised MSE for v3, weighted-average, v2 (X1, D-a), B1 and B3 (both arms), and for NHIMG (primary plus the
  N-S2 companion), at factor level. It covers two targets and two rules and keeps all tied minimum sets. Rates
  (essential and appearance) are given per signal and dimension (NHIMG: per unit and group), with N_u, the zero-evidence
  cards and a bootstrap interval when N_u >= 8.

## Files changed
- New: `src/main/java/com/nhi/experiment/threemodel/{V2CrosswalkModel,CoverageRules,MseAnalysis,CoverageCompletionRunner}.java`,
  `run-coverage-completion-java.sh`, tests `src/test/java/com/nhi/experiment/threemodel/{V2CrosswalkModelTest,CoverageStressTest,MseAnalysisTest,CoverageRegressionTest}.java`.
- Changed: `threemodel/NhimgModel.java` (new overload `assess(card, leakPremiseRemoved, dormAdmPremiseRemoved)`; with
  both false it is the old path). `run-three-model-java.sh` (build list only: it now compiles the six unchanged v2
  sources that `V2CrosswalkModel` imports; outputs byte-identical).
- Unchanged: model3, `PerturbationProtocol`, `ThreeModelRunner`, `engine`, `model`, `service`, the reference pack.
- `docs/context/STATE.md` (Implementation only) and this note.

## Test results
- `mvn -q clean test`: **278 tests, 0 failures, 0 errors, 0 skipped** (225 + 53 new).
- Hand cases: V2-1 to V2-16, B1-1 to B1-3, B3-1 to B3-4, MSE-V2-1, MSE-V2-2, MSE-B1, MSE-B3-1, MSE-0, N-MSE-1, 1b and 2,
  MSE-AGG-1 and 2, MSE-REG.
- Regression (`regression_check_stdout.txt`): the three-model default, swap runs 1, 2 and 3 and `run-v3-java.sh` are
  byte-identical to their recorded folders, stdout included. The before-relabelling summary equals the first-pass
  summary. A second coverage run equals the first. The v3 Arm 1 MSE through the new engine equals `V3MseAnalysis` on
  64/64 card-definition results.
- Python cross-check (second implementation by the same agent, so not independent): **ALL MATCH**. It covers 180 v2
  baseline rows, 21,668/21,668 perturbation rows (levels, decision, gap, ranks and status, with the status recomputed
  from the actual cell differences), 872 T-only summary groups, 1,440 MSE card results with every minimum set, 1,016
  rate rows and 449 bootstrap intervals. A negative control with 3 corrupted cells is in
  `crosscheck_negative_control_stdout.txt`.

## Key results (Arm 2 primary for signal models; NHIMG on first-pass AI codes)
- **Step 1, v2 decisions (LOW/MON/INV/HIGH/CRIT):**
  - X1/D-a: 1/11/18/0/0 in Arm 2 (17 gaps) and 4/12/14/0/0 in Arm 1 (13 gaps).
  - X2/D-a: 4/10/16/0/0 in Arm 2 and 6/10/14/0/0 in Arm 1.
  - D-c: the same decision counts as D-a; low confidence on 6 cards (Arm 2) and 4 (Arm 1).
  - Structural fact: like the weighted-average model, v2 never reaches HIGH or CRITICAL on S01-S30.
- **Decision-change rates on T rows, F2 (step 2), all units:**

  | Model | T rows | Rate | Before relabelling |
  |---|---|---|---|
  | v3 | 34/172 | 0.198 | 0.189 (180 rows) |
  | weighted-average | 62/172 | 0.360 | 0.344 |
  | v2 | 53/172 | 0.308 | none |
  | B1 | 11/30 | 0.367 | none |
  | B3 | 43/172 | 0.250 | none |
  | NHIMG F2-N | 26/87 | 0.299 | 0.122 (180 rows; status-only 0.253, flag-only 0.144) |

  The highest per-dimension rate is D6 for v3, weighted-average, v2, B3 and NHIMG, and D4 for B1.
- **F1 (step 3):**

  | Model | T rows | Rate | Before relabelling |
  |---|---|---|---|
  | v3 | 28/114 | 0.246 | unchanged |
  | weighted-average | 34/114 | 0.298 | unchanged |
  | v2 | 34/114 | 0.298 | none |
  | B1 | 11/33 | 0.333 | none |
  | B3 | 30/114 | 0.263 | none |
  | NHIMG F1-N | 24/106 | 0.226 | 0.189 (change from the flag rule only) |

  Signals with the highest rate among signals with at least 8 T rows:
  - v3: D4.1 8/19 and D6.1 8/20;
  - weighted-average: D6.2 6/17;
  - v2: D6.1 10/20;
  - B1: D4.3 6/9;
  - B3: D6.2 8/17;
  - NHIMG: privilege 9/24.
- **MSE (step 4):** eligible (no-gap) cards in Arm 2: v3 14, weighted-average 16, v2 13, B1 12, B3 30, NHIMG 3. Exact
  category under evidence only cannot be reached for the weighted-average model and v2 on any card. The dimension
  orderings by essential rate are in `mse_ordering.csv`. Under assumption inclusive, D6 has the highest essential rate in
  v3 (D4 second) and the weighted-average model under both targets, and in v2 under priority floor; for v2 exact
  category, D3, D4, D5 and D6 tie at 1.0. B1: D4 only, by construction. B3 priority floor is trivial (size 0) on every
  card. NHIMG has 3 eligible cards, so counts only. Descriptive only; raw sizes are not compared across models.

## Result folders and commits
- `results/2026-11-13-coverage-completion/` (run.json, java/output, java_stdout.txt, maven_test_summary.txt,
  regression_check_stdout.txt, crosscheck_stdout.txt, scripts/).
- No commits, per the instruction. HEAD is 229883b and the tree is dirty; the code is identified by SHA-256 in run.json.

## What the critic should check
- That the v2 adapter only builds inputs and maps outputs (diff the engine: empty), and the X1/X2 maps against
  proposal 3.1.
- That the NO status is computed from the input set (`CoverageRules.changedCells`, `removalCard`) and never from the
  output.
- The B3 DG exception (S22 D5.2) in `b3_f4a_degenerate_check.csv`, and whether DG should be narrowed to rows where R11
  cannot switch.
- The V2-14 discrepancy (the table value contradicts the rule text).
- The use of the exact risk in the v2 rank key.
- A sample of the MSE sets for the weighted-average model and v2 (assumption inclusive, large sets), and the bootstrap
  intervals (Java `Random`, seed 20261113, reproduced in the Python script).

## Open questions (readings implemented; for the researcher)
1. B3 F4a DG is not identical by construction (R11). Keep "all DG" (implemented), or label the R11-sensitive rows T?
2. V2-14 hand value vs the quality rule: confirm the rule text (implemented) and correct the table.
3. v2 rank key on the exact risk instead of the two-decimal value: confirm.
4. Flag rule only for flags the card sets (a flag the card does not set stays off): confirm.
5. MSE denominator = "selectable under the rule" (A counts under assumption inclusive): confirm the reading of "evidenced".
6. Step 1 v2 agreement with the expert file was not run in this task; say whether it should be added with the existing
   rules.
