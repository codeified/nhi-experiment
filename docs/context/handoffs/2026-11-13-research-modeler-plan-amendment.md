# 2026-11-13 (late) research-modeler: plan amendment registered (made after first results were seen)

## What was done
- Appended "Amendment, 13 November 2026, made after first results were seen" to
  `docs/research/analysis-plan.md`. No earlier text was edited: the first 712 lines have the same SHA-256 as
  before (`bf50d4a2...642ed`).
- The amendment has three parts:
  - a standing section: post-hoc; the earlier expert-analysis and swap-pairing events; what is
    exploratory; no tuning; development data;
  - a table of 13 changes, each with its reason and source decision;
  - reporting rules.
- Exploratory: (a) anything using the margin, the expert-alpha threshold or the effect size e, which
  covers every generic, partial or policy-driven label in both the three- and four-model classifications;
  (b) anything compared with the anchored, v3-aggregated expert file. The MSE comparison is descriptive.
- Updated the status header of `docs/research/coverage-completion-proposal.md` to record the researcher
  responses, including the override on v2 in the generic-pattern set. Status stays Proposed; the body is
  unchanged.
- No model was run. No Java, test, data, result or decision status was changed.

## Files changed
- `docs/research/analysis-plan.md` (appended section only)
- `docs/research/coverage-completion-proposal.md` (status header only)
- `docs/context/STATE.md` (Research section)
- `docs/context/OPEN_QUESTIONS.md` (Q60 appended)
- This note

## Decisions proposed
None new. Registered the researcher responses to P-051 to P-057, Q38/Q58, Q57 and Q59. Formal status is
still the researcher's to mark.

## Sources added
None. Only repository documents were used.

## Next agent
- **Researcher:** mark formal statuses for P-051 to P-057 if you wish. Answer Q60 before any four-model
  pattern is classified. Open questions Q38 and Q54 to Q59 still show OPEN in `OPEN_QUESTIONS.md` and can
  be closed against the recorded responses.
- **java-implementer:** build per proposal section 8 and the amendment changes 1-12. Produce before/after
  rates for the no-op relabelling (change 6) and for the NHIMG flag rule (change 10). Run the v3 MSE
  regression.
- **independent-critic:** check that the amendment matches the recorded responses, and that the choices
  were fixed before any v2 or new MSE output existed.

## Open questions
- Q60: definition of "partial" and "model-specific" with four models, and the swap sentence given that v2
  is NA in the swap.
