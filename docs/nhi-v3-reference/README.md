# NHI v3 reference pack

Everything needed to implement model v3 in the Java project, taken from the Report 6 design work.

| File | Purpose |
|---|---|
| `SPEC_v3.md` | The full model specification (rules R1–R15, formulas, matrices, evidence handling, decisions, perturbation protocol) |
| `data/scenarios_v3_signals.json` | Card-aligned signal values and provenance for all 30 scenarios, Arm 1 and Arm 2 |
| `data/expected_outputs.json` | Expected likelihood, impact, risk range, decision, gap flag and driver per scenario and arm |
| `data/perturbation_expected.json` | Expected perturbation totals and per-signal counts |
| `data/review_cards.json`, `data/review_drafts.json` | Expert-review scenario text and draft assessments (for later comparison) |
| `reference/nhi_v3_reference.py` | Reference implementation (`python3 nhi_v3_reference.py --check` → "all match") |
| `reference/perturbation_reference.py` | Reference perturbation run (`--check` → "matches expected") |

## How to use with Claude Code

1. Copy this folder into the repository root as `docs/nhi-v3-reference/`.
2. Open the project in Claude Code and paste the prompt below.

```
Read docs/nhi-v3-reference/README.md and SPEC_v3.md first. Then:

1. Study the existing Java implementation of the Report 5 model (18 signals) and keep it
   runnable as "Arm 0". Do not change its results.
2. Implement model v3 exactly as specified in SPEC_v3.md, as a separate model version:
   17 signals plus D4.3, the merges (D2.4 into D1.2, D3.4 into D3.2), provenance codes
   S/S0/A/M/R/NA, low/high vector evaluation, rules R5-R15, the tailored matrix, the damage
   floor, the consequence bound, the decision policy with action text, and Arms 1 and 2.
   Make matrix, D4.3 cap, floor and bound configurable for the sensitivity runs.
3. Load the scenario data from data/scenarios_v3_signals.json.
4. Add JUnit tests that load data/expected_outputs.json and assert identical likelihood,
   inherent impact, risk range, decision, evidence-gap flag and driver for all 30 scenarios
   in both arms.
5. Update the perturbation harness to the protocol in SPEC_v3.md section 8 and add a test
   that reproduces data/perturbation_expected.json totals.
6. Run the full test suite and fix any differences. When Java and the Python reference
   disagree, the reference and SPEC are authoritative; report anything that looks like a
   spec ambiguity rather than guessing.
7. Summarize the changes, the test results and any open questions.
```

## Notes
- Results are reference calculations from Report 6; the Java run becomes the official record.
- MSE analysis for v3 is the next step after the perturbation harness passes.
- Expert-review responses may change the matrix, cap or floor; keep them configurable.

## Changelog

### 2026-12-05: behavior recode of the inputs (post hoc coding change, not a rule change)
- **What changed:** D3.1, D3.2 and D3.3 were recoded from assumed normal (`A`, 0) to missing (`M`) on 11 cards,
  S02, S03, S05, S08, S17, S19, S21, S22, S23, S24 and S30, in Arm 1 and Arm 2 of `data/scenarios_v3_signals.json`
  (66 cells; the same cells in `data/scenarios_v3_signals_v2.json`). `expected_outputs.json` and
  `perturbation_expected.json` were regenerated from the unchanged reference code. No rule, parameter or code
  changed, and `SPEC_v3.md` changes only in its quoted totals (section 8).
- **Why:** the researcher's rulings of 2026-12-05 (`docs/context/DECISIONS.md`, "Researcher rulings 2026-12-05" and
  the later entries, final scope "S23 added"): behavior signals are missing when the card says that the identity's
  use (including access to or retrieval of the credential by others), or the record that would show its use, is
  unknown or not supplied. These rulings were made **after results existed** (post hoc).
- **Effect on the contract:** eligible scenarios 16 to 14; missing 47/77 to 37/65, degraded 29/77 to 24/65,
  incorrect 30/134 to 24/113; decisions changed 34, 23, 30 to 32, 21, 24. Python `--check` on both reference
  scripts: all match.
- **Previous versions and run record:** `results/2026-12-05-behavior-recode-11cards/before_inputs/` (suffix
  `_pre-2026-12-05`; SHA-256 in `run.json`) and `results/2026-12-05-behavior-recode-11cards/run.json`.

### 2026-11-11: data reissue for S29 (coding change, not a rule change)
- **What changed:** S29 D4.3 (least-privilege gap) was recoded from `{"prov": "S", "value": 25}` to
  `{"prov": "R", "value": [25, 100]}` in Arm 1 and Arm 2 (R15: the stated fact that granted exceeds
  needed sets the floor at 25; the ceiling is open, written as 100 as in the existing R cells).
  `expected_outputs.json` and `perturbation_expected.json` were regenerated from the reference code.
  No other cell, rule, parameter or code changed. `SPEC_v3.md` is not part of this reissue.
- **Why:** the researcher's decision on P-004 (`docs/context/DECISIONS.md`, researcher response
  2026-11-11): the card does not settle whether crypto operations are the same capability class as
  config reads (25) or one class above (50), so the unknown rule is applied instead of a point value.
- **Effect:** S29 risk changes from Low-Low to Low-High; decision MONITOR_REMEDIATE becomes INVESTIGATE
  with an evidence gap (both arms). S29 leaves the Arm 1 perturbation set (17 to 16 scenarios):
  missing 47/77, degraded 29/77, incorrect 30/134; decisions changed 34, 23, 30. _(Superseded by the
  2026-12-05 entry above: now 14 scenarios; missing 37/65, degraded 24/65, incorrect 24/113; decisions changed
  32, 21, 24.)_
- **Agreement with Report 5 labels:** Arm 1 20 to 21 of 30, Arm 2 19 to 20 of 30. This +1 comes from a
  coding change made after the S29 label (INVESTIGATE) was known. It is not a model improvement and
  must not be reported as one.
- **Previous versions:** `data/previous/2026-11-11-pre-S29-reissue/` (SHA-256 in its README). Run
  record: `results/2026-11-11-contract-reissue-s29/run.json`.
