# Research-modeler: coding rule v2 and full recode list (2026-11-14)

## What was done
- Wrote the researcher's chosen rule (one rule for every signal) as paper text, with decision tests T1-T8 for a
  second coder.
- Classified all 510 cells in each arm against it. I read every card, and a `python3 -I` script applied the list in
  memory to count the changes. **36 cells change, identically in both arms**: 29 explicit-unknown changes, 2
  changes that remove an unknown with no wording behind it, and 5 changes between assumed normal and supported zero
  (value 0 throughout).
- Covered every item named in the task: the critic's 19 cells (the S04 exposure cell is credential leakage), S13,
  S16, S06/S08, the borderline cells, S29, S23, S19 and S21. I also found more: S17 credential validity, and the
  five supported-zero cells.
- Fifteen edge cases, each with a ruling, an alternative and its effect on gap status.
- Guide-based check: the rule's A/M split changes no guide code. One first-pass slip under the guide's own rubric
  (S04 exposure 7 should be 7p). Two conditional conflicts with rubric C5 (S01, S29).
- Disclosure paragraph for the paper.
- Report 5 protocol: added amendment section 1a (all 30 cards, recoded inputs, complete and gap cards reported
  separately, capability-rule consequences). All counts are marked "to be recomputed"; older lines are marked
  superseded.
- Assumptions register: added rows for rule v2, the recode, the outside-rule A/S0 issue, the guide-based coding
  under v2, the guide-based perturbation steps decided today, the Report 5 amendment and the recode disclosure.
  Marked the rows they resolve.
- Found that the decisions log calls the researcher's choice "option 2", while the rule text the researcher gave
  matches the critic's option 1.

## Files changed
- `docs/research/arm-coding-rule-v2.md` (filled the stub)
- `docs/research/report5-protocol-all-models.md` (section 1a added; superseded markers in 3.1, 4.3, 5, 6 and 7)
- `docs/research/assumptions-register.md` (rows 1.24-1.27, 2.2.13, 4.9.10, 6.11, 8.18; status notes on 1.9, 1.10,
  4.9.9, 8.1, 8.2, 8.5, 8.16; glossary ARM2)
- `docs/context/DECISIONS.md` (P-067, P-068, P-069 Proposed)
- `docs/context/OPEN_QUESTIONS.md` (Q94-Q107; Q88-Q93 were already used by the Azure task)
- `docs/context/STATE.md` (Research and Model, dated 2026-11-14)
- this note

## Decisions proposed
- P-067 (rule v2 text, tests and 36-cell recode list), P-068 (guide-based S04 exposure 7 to 7p; C5 conflict), P-069
  (Report 5 protocol on all 30 cards with recoded inputs).

## Sources added
- None. Only repository documents were used (spec, data, cards, rubric, critique, decisions).

## Next agent
- **Researcher**: answer Q94-Q104 (Q94-Q101 change gap status or tested-row counts), then Q105-Q107. Mark the
  statuses.
- **independent-critic**: check the 36-cell list and the "no change" wording list (section 2.4) against the cards
  before the implementer applies anything. In particular, check the T1/T2 readings of E1, E2, E9 and E10.
- **java-implementer** (only after sign-off and the critic's check):
  - write the new data file and keep the old one hashed under `data/previous/`;
  - fix the A legend;
  - regenerate the expected outputs and perturbation targets;
  - apply P-068 if accepted;
  - re-run every affected analysis into new folders, before/after;
  - verify the section 3 input counts first.

## Open questions
- Q94-Q107. Critic questions Q85-Q87 are answered in substance by the edge-case rulings, pending the researcher.
- Not blocking: a blind second coder for provenance (critic P-066) is still needed. The A/S0 convention for
  mentioned normal facts is outside the rule (Q99).
