# Research-modeler: unknown-signal ceilings (researcher concern on single-unknown saturation)

## What was done
- Re-verified the researcher's check with the reference `evaluate()`/`bounds()`, using scratch
  scripts outside the repo. One Missing likelihood signal gives a Very high upper bound; the
  dormancy grid matches the researcher's figures.
- In the researcher's example the low bound is already High, because of the damage floor.
- Read the NHI Mgmt Group risk-scoring guide (PRAC, AI-assisted) and the OWASP NHI Top 10 (2025)
  per-risk ratings. Confirmed one MSRC 2024 sentence.
- Built a 17-row single-signal significance table, laid out 4 options, and recommended B + D as
  a ceiling arm.
- Descriptive S01-S30 effect: none on decisions or upper bounds, because Arms 1 and 2 have
  almost no likelihood unknowns. Saturation comes from impact unknowns and R11.
- The Arm 2 upper bound gives 27/30 High or above, matching D-008. Not confirmed as its source.

## Files changed
- `docs/research/unknown-signal-ceilings.md` (new)
- `docs/context/DECISIONS.md` (P-018)
- `docs/context/SOURCES.md` (3 rows)
- `docs/context/OPEN_QUESTIONS.md` (Q12-Q14)
- `docs/context/STATE.md` (Research and Model)

## Decisions proposed
- P-018

## Sources added
- OWASP NHI Top 10 (2025) risk pages
- NHI Mgmt Group NHI Risk Scoring Guide (PRAC, AI-assisted)
- MSRC Midnight Blizzard (19 Jan 2024)

## Not done
- No Java, spec, data or results touched; no status changes.
- The ceilings were not chosen or adjusted using any S01-S30 output.

## Next
- Researcher: decide P-018 and Q12-Q14.
- If accepted, java-implementer builds `unknownCeiling`, `plausibleUpper` and the queue key with
  the tests in section 5 of the research doc. Default map = current outputs.
- Research-modeler: add the 12-signal minimal-pair vignettes to the review plan (with P-014) and
  add the ceiling arm to analysis-plan H7 before the plan is frozen.
- Critic: review the category-to-signal mapping and the three OWASP "Easy" conflicts.

## Open questions
- Q12: impact-side unknowns.
- Q13: component-level ceiling in the crosswalk.
- Q14: anchor text missing from the repo.
- Q11 partly informed: the Arm 2 upper bound gives 27/30.
