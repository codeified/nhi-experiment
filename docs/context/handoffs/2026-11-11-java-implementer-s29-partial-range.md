# Java-implementer: S29 D4.3 recoded as a partial range (rerun)

## What was done
- Implemented the researcher's session response on P-004 (DECISIONS.md, "Researcher response,
  2026-11-11"): S29 D4.3 coded as R (stated floor 25, open ceiling) instead of S 25. Coding change
  only; no rule, parameter or code changed. P-004's formal status is still the researcher's to mark.
- How "ceiling open" is represented: the reference code has no default ceiling; `bounds()` takes
  `[lo, hi]` verbatim from the data. The existing R cells (S05, S21 D6.1) use `[25, 100]`, so the
  variant uses `[25, 100]`. D4.3 enters likelihood as MIN(D4.3, 75), so the effective high is 75.
- Built a variant copy of the scenario data (only the two S29 D4.3 cells differ, checked by diff).
  Ran the unchanged Python reference and perturbation reference through two small wrapper scripts,
  and the Java pipeline with `--data=`.

## Results (S29, Arm 1 and Arm 2 identical)
| Field | Before (S 25) | After (R [25, 100]) |
|---|---|---|
| Likelihood | Low-Low | Low-High |
| Inherent impact | Moderate-Moderate | Moderate-Moderate |
| Risk | Low-Low | Low-High |
| Decision | MONITOR_REMEDIATE | INVESTIGATE |
| Evidence gap | false | true |
| Damage floor | false | false |
| Driver | Privilege gap | Privilege gap |

- Report 5 label for S29: INVESTIGATE. Agreement: Arm 1 20 -> 21/30; Arm 2 19 -> 20/30.
- Evidence gaps: Arm 1 13 -> 14; Arm 2 15 -> 16. No other scenario changed.
- Knock-on effect: S29 leaves the Arm 1 perturbation set (17 -> 16 scenarios). Missing 50/81 -> 47/77
  (decision changed 37 -> 34); degraded 30/81 -> 29/77 (24 -> 23); incorrect 31/142 -> 30/134
  (31 -> 30). Dimension removal and MSE counts shift the same way.
- Verification: Java and Python agree on all 60 rows and on the perturbation totals.

## Files changed
- New: `results/2026-11-11-s29-d43-partial-range/` (run.json, inputs/, python/, java/, two wrapper scripts).
- Edited: `docs/context/STATE.md` (Implementation only), this note.
- No Java, spec, reference-pack or decision-status edits.

## Tests
- `mvn -q clean test`: 149 tests, 0 failures, 0 errors (contract data unchanged, so the 60/60
  expected-output tests still pass).

## Commits
- None, per the task instruction. HEAD is 229883b, and the model3 code is untracked, so this run has
  no code commit SHA yet. Code identity is recorded by content hash in run.json.

## For the critic
- Check that `[25, 100]` is the right reading of "ceiling open" for D4.3. The 100 is clipped to 75 by
  the cap, so 75 or 100 give the same result here. A ceiling of 50 (hand-worked, not run) would give an upper
  risk of Moderate instead of High; the decision would still be INVESTIGATE with an evidence gap.
- The agreement gain (+1) comes from a coding decision made after the label was known. Report it as a
  coding change, not as model improvement.
- The contract files (`expected_outputs.json`, `perturbation_expected.json`) still describe the old
  coding. Someone needs to decide whether they are re-issued.

## Open questions
- **Settled 2026-11-11:** the reference pack was reissued with the new S29 coding (researcher-approved;
  see `2026-11-11-java-implementer-s29-contract-reissue.md`). Original question:
- Should the reference pack be updated to the new S29 coding? That is the research-modeler's or
  researcher's call. Until it is, the default Java run (and the 60/60 tests) use the old value.
