# 2026-11-13 (late) research-modeler: coverage completion across six models

## What was done
- Wrote a proposal for one consistent stress-test programme for v3, NHIMG-based, weighted-average, v2,
  B1 and B3. It covers:
  - baseline against the expert file;
  - F1, F2, F2-fleet, F3a/F3b/F3-dim and F4a/F4b/F4-dim;
  - the unknown-rule swap;
  - a generalised minimum-sufficient-evidence analysis.

  It includes the researcher's scope extension (all families for B1, B3 and v2; no-op reporting; whether
  to generalise the v3-only deep runs).
- Wrote v2's first written contract from the code:
  - crosswalk X1, with X2 as sensitivity;
  - interval bounds from two unchanged calculator calls;
  - shared policy primary, native policy secondary;
  - mapping of the decision categories.
- Proved that two-decimal rounding cannot move a v2 category on 25-point inputs.
- Checked every hand-computed test value with exact fractions and the unchanged Python reference
  (synthetic vectors only). Scratch script:
  `/private/tmp/claude-501/-Users-vinit-khera-nhi-experiment/d27a02f6-837c-4ad2-b615-bf46b4e3611b/scratchpad/rm/check.py`.
- Only input codes were counted on S01-S30 (no all-NA v2 input under X1 or X2; R cells: D6.1 on 2 cards, D4.3 on S29). **No model output was computed or read** for this task.

## Files changed
- New: `docs/research/coverage-completion-proposal.md`
- Appended: `docs/context/DECISIONS.md` (P-051 to P-057), `docs/context/OPEN_QUESTIONS.md` (Q54 to Q59)
- `docs/context/STATE.md` (Research and Model sections only)
- This note

## Decisions proposed
P-051 (v2 crosswalk), P-052 (v2 decision and confidence), P-053 (all families for B1/B3/v2 plus status
column T/NO/NA/DG), P-054 (generalised MSE), P-055 (MSE comparison metric), P-056 (v3-only deep runs kept
as verification targets), P-057 (register as post-hoc amendment A2).

## Sources added
None new. The proposal rests on repository code and data and on sources already in `SOURCES.md` (SPEC_v3,
OWASP NHI5, plan, critiques).

## Next agent
- **Researcher:** rule on P-051 to P-057 and Q54 to Q58 **before** any v2 or new MSE output exists.
- **java-implementer (only after acceptance):** spec section 8 request list, with the section 9 tests.
  Regression: byte-identical existing runs, and the v3 Arm 1 MSE equal to `V3MseAnalysis`.
- **independent-critic:**
  - check that the crosswalk and the no-op rule were fixed before output;
  - check the rounding proof;
  - recompute a sample of v2 and MSE rows after the build.

## Open questions
- Q54: crosswalk.
- Q55: v2 policy and quality rule.
- Q56: MSE eligibility.
- Q57: v2 in the generic-pattern rule.
- Q58: NHIMG flags in MSE (tied to Q38).
- Q59: v2 contract and the `Evidence.java` comment inconsistency.
