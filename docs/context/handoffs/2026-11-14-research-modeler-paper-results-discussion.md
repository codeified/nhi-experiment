# Handoff: paper results and discussion draft (research-modeler, 2026-11-14)

## What was done
- Drafted the results (sections 10.1-10.9) and discussion (11.1 implications [opinion], 11.2 limitations) in
  `docs/research/paper-results-discussion-draft.md`. It uses the new model names from the researcher's 2026-11-14
  naming instruction, with a name-map footnote. Everything is labelled exploratory, and the verification and
  validation wording is applied.
- Read-only recounts from saved row files (scripts in the session scratch area, not in the repository):
  - the point-baseline split of the Report 5 table (Arm 1 and Arm 2, new and old inputs), which reproduces the main
    session's and the critic's figures;
  - decision transitions by model;
  - flags against decisions under assumed-normal-to-missing;
  - v3 label agreement, 20/30 and 19/30;
  - v1 upper levels.

## Files changed
- `docs/research/paper-results-discussion-draft.md` (new).
- `docs/context/STATE.md`: Research section, one dated line.
- This handoff.

## Decisions proposed
None.

## Sources added
None. Only sources already registered are cited: SPEC_v3, NIST SP 800-30 via the spec, and Cox 2008.

## New facts surfaced (for the critic to check)
- All 12 v3 Arm 2 assumed-normal-to-missing decision changes are on S29. The 21 Arm 1 changes are on S29 (12) and
  S01 (9).
- v3's Report 5 up-moves under missing and degraded evidence are on S01 and S29 only.
- Both findings add to S29's weight (P-072).

## Next agent
- **Critic:** check sections 10.1-10.9 against the saved files and the two new S29 facts.
- **Research-modeler (doc tidy):** apply the name map to `paper-methods-draft.md`.

## Open questions for the researcher
- Confirm that the "six Report 5 measures" are the six I used (see draft notes A1).
- Confirm "equal-weight average" as the model's name.
- Q125 (worst-case degraded reporting).
- P-072 (S29-as-gap sensitivity row).
- Whether section 11.1 stays in the paper.
