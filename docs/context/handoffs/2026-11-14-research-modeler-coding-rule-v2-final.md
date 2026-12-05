# Research-modeler: coding rule v2, final cell list after the researcher's rulings (2026-11-14, later)

## What was done
- Applied the researcher's rulings on Q94-Q107 (end of `DECISIONS.md`) to `docs/research/arm-coding-rule-v2.md`.
- Added three written tests and applied each to all 30 cards in both arms:
  - T1a (owner): "No current owner is specified / identified" states the orphaned condition, so D2.2 is S:50
    (Q97);
  - T1b (inventory remarks): these are not unknowns, and the field that states the fact governs, as in guide
    rubric C5 (Q96);
  - T1c ("No evidence of X is supplied"): a harmful event means none reported; a scored condition means an explicit
    unknown (Q101, consistent with Q95 on S29).
- Confirmed T2 for activity records (Q100). Wrote the reconciliation with label clarification 2 for the paper
  (section 1.3): the rule departs from it on activity records, owner and inventory remarks. The labels are
  unchanged and the difference is reported.
- Wording searches across all cards ("inventor", owner terms, "no evidence of", "does not establish") found two
  cells beyond the named ones:
  - S16 D6.2: the proposed M is dropped and the old S:25 is kept;
  - S20 D6.2 changes from M to A, which lowers its upper value from 100 to 0.
- Final list: **34 cells per arm**, identical in both arms (a script applied it in memory and checked every old
  code). Arm 1: A 344, S 98, S0 12, M 46, R 7, NA 3. Arm 2: A 327, S 98, S0 12, M 63, R 7, NA 3. Evidenced cells go
  from 114 to 110.
- Complete cards: Arm 1 has 6 (S01 S03 S06 S10 S18 S24); Arm 2 has 2 (S06 S10). No gap card becomes complete. The
  capability-rule precondition holds on S04 only.

## Files changed
- `docs/research/arm-coding-rule-v2.md` (final version)
- `docs/research/report5-protocol-all-models.md` (section 1a items 4 and 6: split and evidenced count)
- `docs/research/assumptions-register.md` (rows 1.24, 1.25, 1.27)
- `docs/context/OPEN_QUESTIONS.md` (Q108)
- `docs/context/STATE.md` (Research and Model, dated)
- this note

## Decisions proposed
- None new. P-067 to P-069 stand, with their content now final; the researcher marks their status. `DECISIONS.md`
  was not edited.

## Sources added
- None (repository documents only).

## Next agent
- **independent-critic**: check the 34-cell list and section 2.4 against the cards. Points to check:
  - the T1b line between the S01 inventory remark and the S29 "broader privileges" sentence;
  - row 29 (S20 D6.2 M to A);
  - Q108.
- **java-implementer** (after the critic's check): follow section 6. Verify the counts in step 5 before showing
  any result.

## Open questions
- Q108: is S16 D6.2 S:25 kept, or changed to A? Gap status does not change either way.
- A blind second coder for provenance is still requested.
