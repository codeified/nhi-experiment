# Java-implementer: unknown-rule swap built and run once (appendix-only; verification)

## What was done
- Built the swap as specified in `docs/research/unknown-rule-swap-spec.md` (P-044). The researcher approved it on
  2026-11-13 with these rulings:
  - A1: an R input counts as unknown;
  - A2: R11 reads the unraised likelihood;
  - A3: the weighted-average model is unchanged;
  - scope: A stays 0 and never triggers.
- **v3** (`com.nhi.experiment.model3`):
  - New setting `V3ModelConfig.UnknownLikelihoodFloor` {`NONE` (default), `MEDIUM`}, with builder
    `withUnknownLikelihoodFloor`.
  - The label ` unknownRule=nhimg` is appended to `describe()` only when the setting is `MEDIUM`. `equals()` and
    `hashCode()` include the setting.
  - `V3RiskModel.LIKELIHOOD_SIDE` holds the 13 likelihood-side signals. `hasLikelihoodUnknown` is true when any of
    them is M or R.
  - `evaluate(values, minimumLikelihood)` is new. With 0 it is the old `evaluate`.
  - `bounds()` order:
    1. evaluate the unraised low vector;
    2. run R11 on it;
    3. evaluate the high vector;
    4. if the setting is `MEDIUM` and the trigger holds, re-evaluate the low vector with MIN(2, highL) as its
       minimum likelihood.
  - `Bounds` gained `unraisedLow` and `unknownFloorApplied`. The old 3-argument constructor is kept.
  - `V3Assessment` gained `unknownFloorApplied`. The driver is taken from `unraisedLow`, with "/unknown floor"
    appended when the floor was applied.
- **NHIMG-based** (`com.nhi.experiment.threemodel`):
  - The record component `NhimgConfig.unknownLow` was renamed to `unknownFactorLow`. This is a pure rename; the
    outputs are byte-identical.
  - Added `DEFAULT_UNKNOWN_FACTOR_LOW = 3`, `withUnknownFactorLow`, `unknownRuleV3()` (the primary model with 0) and
    `describe()`, which appends ` unknownRule=v3` when the value is 0.
  - No new code path: the swap uses the same field as N-S2.
- **Runner:** `ThreeModelRunner` has two new options, `--v3-unknown-floor=none|medium` and
  `--nhimg-unknown-factor-low=3|0`. Both are off by default. In a swap run:
  - the v3 CSV gains these columns: likelihood, impact, driver, `unknownFloorApplied`, configuration;
  - the NHIMG baseline lists only the configuration used in that run;
  - B3 uses the default v3;
  - stdout gains an "APPENDIX-ONLY ... verification" line.
- Ran the swap once on S01-S30:
  - run 1 `v3-unknown-rule-nhimg` (both arms; NHIMG primary unchanged);
  - run 2 `nhimg-unknown-rule-v3` (v3 unchanged).

  Both runs include the common perturbation protocol with the switch on.

## Files changed
- Main: `model3/V3ModelConfig.java`, `model3/V3RiskModel.java`, `model3/V3Assessment.java`,
  `threemodel/NhimgConfig.java`, `threemodel/NhimgModel.java` (accessor rename only),
  `threemodel/ThreeModelRunner.java`.
- Tests:
  - new `model3/V3UnknownRuleSwapTest.java` (17 tests);
  - new `threemodel/NhimgUnknownRuleSwapTest.java` (12 tests);
  - `threemodel/NhimgModelTest.java`: accessor rename, and two helpers made package-visible.
- `results/2026-11-13-unknown-rule-swap/` (new).
- `docs/context/STATE.md` (Implementation section only), and this note.

## Decisions implemented
P-044 with rulings A1, A2 and A3 and the scope ruling. The spec's main text also settles A4 (the floor acts at
likelihood level) and A5 (level 2).

## Test results
- `mvn -q clean test`: **220 tests, 0 failures, 0 errors, 0 skipped** (191 existing + 29 new).
- Hand-computed tests:
  - V2-V8 match the spec table. V4 and V7 were built under A1-a only, as ruled.
  - V5 confirms that R11 is not applied under the swap.
  - V1 and V9 are property tests. V9 covers all codes and six base configurations (defaults, NIST, floor off,
    cap 50 and 100, bound off).
  - V10: with the setting explicitly `NONE`, 60/60 expected outputs and the SPEC section 8 totals are reproduced.
  - N1-N7 match the spec. N8: the swap equals N-S2 on 5000 random cards and on all 30 first-pass cards.
- Trigger set on the inputs: S02 and S29 in Arm 1, and the 18 cards listed in the spec in Arm 2. This matches
  spec 2.6 item 3.
- **Off by default:**
  - `run-v3-java.sh` output is byte-identical to `results/2026-11-11-contract-reissue-s29/java/output`.
  - `run-three-model-java.sh` output, with no options and with both options explicitly off, is byte-identical to
    `results/2026-11-11-three-model-first-pass/java/output`.
  - Both stdouts are identical too.
- Python cross-check of both swap runs (same agent, so not independent; `scripts/crosscheck_unknown_rule_swap.py`):
  - **ALL MATCH** on every baseline row, 7163/7163 perturbation rows, 31 fleet runs, 150 queue positions, and the
    60 extra v3 rows.
  - The v3 swap is checked against the unchanged reference `ref.bounds()` plus the raise from spec 2.3.
  - Negative controls (wrong settings) fail as they should.

## Result folder and commits
- `results/2026-11-13-unknown-rule-swap/` contains:
  - `run.json`;
  - per run: `java/output/`, `java_stdout.txt` and `crosscheck_stdout.txt`;
  - `maven_test_summary.txt`, `off_by_default_check_stdout.txt`, `crosscheck_negative_control_stdout.txt`,
    `crosscheck_wrapper_selfcheck_on_first_pass_stdout.txt`, `changed_card_counts.txt` (counts only) and `scripts/`.
- **No commit and no tag**, per the researcher's instruction. HEAD is 229883b and the tree is dirty. The code is
  identified by the SHA-256 values in `run.json`.
- **Blinding:** the folder contains model outputs. The researcher should not open them until their coding is done.
  This note reports counts of changed cards only (`changed_card_counts.txt`).

## What the critic should check
- **Driver and damage floor in reporting.** The spec (2.4) takes the driver from the unraised low vector. When the
  raise lifts raw risk to High, the driver can still contain "damage floor", while `damageFloorApplied`, which comes
  from the raised vector that drives R13 and the action text, is false. I followed the spec literally. Check whether
  that is the intent.
- The "/unknown floor" suffix format, and that the extra v3 columns appear only in v3-swap runs.
- Whether omitting the NHIMG variants from swap runs, and leaving `V3ExperimentRunner` without a swap option, fit
  A7 and plan 11.7.
- `V3ModelConfig.hashCode()` now hashes one more field. Hash values changed; no output depends on them (verified
  byte-identical).

## Items stopped on
- None. I found no conflict between the spec and the rulings, and no point where the spec was silent on behaviour.

## Open questions
- Q27 and Q37 can be closed by the researcher: P-044 was approved and A1-A3 were ruled. I did not edit
  `OPEN_QUESTIONS.md`.
- Q44(c) is now confirmed by test N8: the NHIMG swap is the same operation as N-S2.
- Still relevant: Q38-Q43, which affect the NHIMG perturbation rows in run 2 just as they affect the first pass.
