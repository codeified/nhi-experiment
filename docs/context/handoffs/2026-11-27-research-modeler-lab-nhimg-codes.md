# Handoff: research-modeler, first-pass NHIMG codes for five Azure lab cards

Date: 2026-11-27

## What was done
- Checked the SHA-256 of both fact-card files against the values in the task. Both match.
- Recomputed the frozen rubric's SHA-256 (`nhimg-card-scores.md` sections 2.0-2.7):
  `1b22fd17...bb6c`. It matches section 2.8.
- Coded L01, L02, L06, L07 and L10 in two views, telemetry plus declared and telemetry only, under
  rubric v1. Each code covers the impact parts and combined impact, exposure, age, ownership, usage
  and the four override flags, with the card text quoted. I ran no model and committed nothing.
- **Blindness scope (fact):** on the caller's instruction I read only rubric sections 1-2, the
  section-3 table layout, `nhimg-model.md` section 1 and the two card files. The usual start-of-task
  reads (STATE, DECISIONS, OPEN_QUESTIONS, SOURCES, handoffs, critique, SPEC) were skipped so that
  no model output or prediction would be seen. For the same reason I did **not** update the
  Research/Model sections of `STATE.md`. That update is left to the researcher or a later
  research-modeler task.

## Files changed (new)
- `results/2026-11-27-azure-lab-nhimg/codes/lab_nhimg_codes.md`
- `results/2026-11-27-azure-lab-nhimg/codes/lab_nhimg_codes.csv` (140 rows)
- this handoff

## Decisions proposed
- None. The codes are first-pass and provisional, under the researcher's 2026-11-27 "NHIMG lab
  coding" ruling.

## Sources added
- None. Only the existing rubric and the guide definitions it already cites were used.

## Next agent should
- java-implementer, if the researcher approves: run the NHIMG model on `lab_nhimg_codes.csv` and
  label the result "first-pass coding".
- Researcher: decide the hardest calls in `lab_nhimg_codes.md` section 3, in particular C = U
  despite declared tiers, R 7 for "a database grant", and S 7 for "regulated or highly sensitive".
- Add the deviation from P-063(e) to `STATE.md`: the coder is a repository agent, not blind to
  extraction cells.

## Open questions (candidates for OPEN_QUESTIONS.md, not yet added)
- Does a declared tier without a stated environment justify a C point? The rubric reads no; this
  affects L06.
- How should the rubric treat a missing data source (no anomaly feed, no leak feed) under C2? I used
  p.
- Does LEAK need a U value for cards that say leak status is "not specified"?
- The fact card for L10 does not say which target its database grant is on.
