# Java-implementer: reference-pack data reissue for S29

## What was done
- Researcher approval: the end of `docs/context/DECISIONS.md`, 2026-11-11, "Contract reissue for S29".
- Kept the three prior contract files, byte-identical, in
  `docs/nhi-v3-reference/data/previous/2026-11-11-pre-S29-reissue/`, with a README of SHA-256 hashes
  (previous and reissued).
- Wrote `regenerate_contract.py`. It uses the unchanged reference `run`, `bounds` and `decide`, and adds
  the fields the reference scripts do not compute: `d43`, `down`, `up`, `widths` and `dims`. Proof: it
  reproduces the previous `expected_outputs.json` and `perturbation_expected.json` byte for byte from the
  previous scenario file.
- Reissued `scenarios_v3_signals.json`: S29 D4.3 changed from S 25 to R [25, 100] in both arms. Then
  regenerated `expected_outputs.json` and `perturbation_expected.json`.
- Diffs:
  - The scenario file changes only in the two S29 D4.3 cells.
  - The expected outputs change only in the two S29 rows.
  - The perturbation file changes only in counts that S29 contributed.
- The reissued files equal the earlier variant run (`results/2026-11-11-s29-d43-partial-range/`).
- Updated three Java tests that hard-coded old values (eligible 17, the old totals, and the S29 MSE
  entry). No main code changed.
- Added a changelog section to `docs/nhi-v3-reference/README.md`. It states that the +1 label agreement
  (Arm 1 20 to 21, Arm 2 19 to 20) is a coding change made after the label was known, not a model
  improvement.

## Files changed
- `docs/nhi-v3-reference/data/scenarios_v3_signals.json`, `expected_outputs.json`,
  `perturbation_expected.json` (reissued)
- `docs/nhi-v3-reference/data/previous/2026-11-11-pre-S29-reissue/` (new: 3 copies + README)
- `docs/nhi-v3-reference/README.md` (changelog appended)
- `src/test/java/com/nhi/experiment/model3/V3PipelineTest.java`, `V3PerturbationHarnessTest.java`
- `results/2026-11-11-contract-reissue-s29/` (run.json, scripts, self-check output, Java output, stdout)
- `docs/context/STATE.md` (Implementation section only), this note

## Test results
- `python3 nhi_v3_reference.py --check`: all match.
- `perturbation_reference.py --check`: matches expected. Eligible 16; missing 47/77, degraded 29/77,
  incorrect 30/134; decisions changed 34, 23, 30.
- `mvn -q clean test`: 149 tests, 0 failures, 0 errors.
- Java run on the reissued data: step 1 shows 60/60.

## Commits
- None, per the instruction. HEAD is 229883b, and the model3 code is still untracked.

## For the critic
- `d43` for S29 is written as `[25, 100]`. It is an informational field with no R precedent; I followed
  the S rule (the cell value). Check whether that is acceptable.
- Check that the three test edits only follow the data change. MSE sizes are computed per scenario, so
  removing the S29 entry leaves the other 16 untouched.
- The label-agreement gain must be reported as a post-hoc coding change.

## Open questions
- SPEC_v3.md section 8 still says 17 scenarios and the totals 50/81, 30/81 and 31/142 (decisions changed
  37, 24, 31). The research-modeler needs to update it to 16 scenarios, 47/77, 29/77 and 30/134 (34, 23,
  30). I did not edit the spec.
