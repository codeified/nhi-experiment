# Research-modeler: unknown-rule swap spec and open-questions tidy

## What was done
- Wrote the spec proposal for the unknown-rule swap, in the form the researcher accepted (plan 11.7,
  R-5, P-042): `docs/research/unknown-rule-swap-spec.md`.
  - **v3:** config field `unknownLikelihoodFloor` (`NONE` default, `MEDIUM`). The switch acts on the
    low vector's likelihood level, after aggregation and escalation and before the matrix:
    `MAX(L, MIN(2, highL))`. It triggers when a likelihood-side M or R is present. R11 uses the
    unraised level.
  - **NHIMG-based:** `unknownFactorLow` (3 default, 0). It replaces the U low value before averaging
    and equals variant N-S2.
  - **B2:** unchanged.
  - The spec also gives structural expected effects, tests V1-V10 and N1-N8, seven ambiguities (A1-A7)
    and a main-report sentence template.
- Checked the v3 test values V2-V7 with a scratch script outside the repository. It used the
  unchanged reference `run()` for "off" and an in-memory version of the swap for "on", on **synthetic
  vectors only**. No S01-S30 card was evaluated with the switch on. Input counts of triggered cells
  were read from `scenarios_v3_signals.json`.
- Added **P-044 (Proposed)** to `DECISIONS.md`. No status was changed.
- `OPEN_QUESTIONS.md`: added a status column and kept the original text.
  - Closed: Q7, Q19, Q22, Q23, Q24, Q25 (rule), Q26, Q28, Q31, Q32, Q33, Q34.
  - Partly closed: Q8, Q10, Q18, Q27, Q29, Q30.
  - Open, each with a one-line status: the rest.
  - "Probably resolved, researcher confirms": Q6, Q13, Q16, Q17.
  - New: Q36 (checks on the two sealed expert responses) and Q37 (P-044 rulings A1-A3).
- Deviation from the task's example list: Q22 and Q23 are marked closed, because R-4 and R-6 name
  them explicitly. Q16 is left open as "probably resolved".
- Updated the `STATE.md` Research and Model sections.

## Files changed
- `docs/research/unknown-rule-swap-spec.md` (new)
- `docs/context/DECISIONS.md` (appended P-044 section)
- `docs/context/OPEN_QUESTIONS.md`
- `docs/context/STATE.md` (Research, Model)
- this note

## Decisions proposed
- P-044

## Sources added
- None. Only repository files were used (SPEC_v3, `nhimg-model.md`, `baselines.md`, data).

## Disclosure
- A `grep` for "reconcil" was run on `docs/research/evidence-labels-researcher.md` while looking for
  pre-tag steps. It returned no output. No content of any `evidence-labels-*` file was read.

## Next agent
- **java-implementer:** build nothing until the researcher approves P-044 and rules on A1-A3. After
  that:
  - add the two config fields, off by default;
  - check that 60/60 outputs and the SPEC section 8 totals still match with the switches off;
  - add tests V1-V10 and N1-N8.
- **independent-critic:** may review the spec's ambiguity list, especially A6 (the asymmetry between
  the guide's "at least Medium likelihood" and the NHIMG model's factor-level floor).

## Open questions
- Q37 (A1 R trigger; A2 R11 order; A3 B2 unchanged)
- Q36 (sealed expert responses)
- Fact: the deferred numbers (margin, alpha threshold, pattern size) must be set **before the tag**,
  because the two sealed responses are opened at the tag. Setting them later makes the dependent
  results exploratory.
