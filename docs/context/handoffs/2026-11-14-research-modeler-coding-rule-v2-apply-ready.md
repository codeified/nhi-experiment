# Research-modeler: coding rule v2, final apply-ready version (2026-11-14)

## What was done
- Applied the researcher's rulings on Q108-Q112 (end of `DECISIONS.md`) and every fix in
  `docs/critique/2026-11-14-critique-coding-rule-v2-final.md` to `docs/research/arm-coding-rule-v2.md`.
- Rule text: added the one-sentence governing principle ("an explicit-unknown phrase opens only the signal whose
  subject it names; it does not open neighbouring signals; wording about an event is not an unknown"). Rewrote the
  tests to derive from it (T1 form, T2 subject, T3 one signal only, T4a fixed by other facts, T4b nothing further
  beyond a stated value, T5-T8). Removed the "inventory" word test. S01 and S29 are now read alike: supported at the
  stated value.
- Final list: **38 cells per arm**, identical in both arms. It is the 34-cell list minus S29 D4.1, plus five cells:
  - S16 D6.2 S:25 to A;
  - S29 D4.3 R to S:25;
  - S02, S08 and S15 D6.2 M to A.
- Recounted with a `python3 -I` script (session scratch area). The script:
  - asserts every old code in both arms;
  - asserts 18 kept cells;
  - checks that the arms differ only in the 17 "Not stated" D4.3 cells.
- Results of the recount:
  - Arm 1: 348/99/12/43/5/3 (A/S/S0/M/R/NA). Arm 2: 331/99/12/60/5/3. Evidenced cells: 111 per arm.
  - Complete cards: Arm 1 S01 S03 S06 S10 S18 S24 S29; Arm 2 S06 S10 S29.
  - R11 precondition: S04 only.
  - 33 of 38 cells change a bound (25 raise one, 8 lower one).
- Fixed sections 0.4, 2.2a, 3, 5 and 6 step 5. Rewrote the disclosure and the label reconciliation as the critic asked:
  - "an audit by the project's critic agent";
  - 17 + 2 split of the 19 A-to-M cells;
  - four evidenced cells moved to M or R (not five as the critic counted, because S29 D4.1 is no longer moved);
  - S16 included;
  - the full list of label departures (a)-(g), plus a cross-tab against the AI labels;
  - the S29 three-codings statement.
- Added section 7: the structured 17-row card format for new cards, and the blind second-coder procedure with the
  disagreement-rate measure.

## Files changed
- `docs/research/arm-coding-rule-v2.md` (rewritten, final)
- `docs/research/report5-protocol-all-models.md`: section 1a items 4 and 6 (split 7/23 and 3/27; 111 evidenced cells),
  and the section 7 preamble
- `docs/research/assumptions-register.md`: rows 1.24, 1.25 and 1.27 updated; 1.26 status updated (Q99 ruling); 1.28
  added (card ambiguity, second coder, structured format)
- `docs/context/OPEN_QUESTIONS.md`: Q94-Q112 marked ANSWERED
- `docs/context/STATE.md`: Research and Model, dated lines
- this note

## Decisions proposed
- None new. P-067, P-068 and P-069 stand, with their content now final. The second-coder procedure in section 7.2
  details P-066. `DECISIONS.md` was not edited. The P-067 row's counts (36 cells) are stale. The researcher or main
  session may want to note that the final list is in the file.

## Sources added
- None (repository documents only).

## Next agent
- **independent-critic** (optional quick check):
  - the 38-cell table;
  - T4b against the S13 and S09 contrast;
  - S26 under T3/T4a;
  - the section 1.3 cross-tab.
- **java-implementer**: follow section 6. Assert the old codes before writing. Verify the step 5 figures before
  showing any result.

## Open questions
- None needing a ruling. Points of opinion that are disclosed rather than ruled:
  - the reason S17 and S18 D6.2 meet T7 while S16 does not;
  - D5.1 is not the subject of S26's internal route;
  - the identity of the second coder (proposed: outside the design team).
- Suggested, not required: a sensitivity row treating S29 as a gap card (its previous coding).
