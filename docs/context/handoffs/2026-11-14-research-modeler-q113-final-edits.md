# Handoff: research-modeler, Q113 and critic fixes to coding rule v2 (2026-11-14)

## What was done
- Applied the researcher's Q113 ruling (DECISIONS.md, last entry): S23 D4.1 = S:50 in both arms, replacing R [50, 100].
- Recounted with a new `python3 -I` script (session scratch area, `recount_q113.py`) that asserts every old code of
  the 38 rows and 14 kept cells in both arms (data SHA-256 `9bba3e7e...a5632fd`, unchanged).
- Applied critic items 2-5 (critique 2026-11-14 apply-ready): T4b 0-anchor clause (S19 D1.1 stays M); S19 D1.1 and
  S23 D4.1 added to the named cells in section 7.2; disclosure wording (eight cards Arm 1, seven Arm 2; correct S01
  quote); one reason each for "restoration arrangements" (T4a, removed from T2's list) and "no duration of" (T4a,
  removed from T4b's examples); S26 quote (AG states production, IW states staging).

## Final counts [evidence-backed, script]
- Arm 1 A/S/S0/M/R/NA 348/100/12/43/4/3; Arm 2 331/100/12/60/4/3; evidenced 112 per arm.
- R cells: S05 D6.1, S09 D1.2, S13 D4.1, S13 D4.3.
- Complete cards unchanged: Arm 1 S01 S03 S06 S10 S18 S24 S29 (7); Arm 2 S06 S10 S29 (3). Gap 23 and 27.
- Transitions: 19 A-M, 5 M-A, 3 S-R, 3 S0-A, 2 A-S, 2 R-S, 2 A-S0, 1 S0-M, 1 S-A (38). 25 raise, 8 lower, 5 same.
- Capability-rule precondition: S04 only. Arms differ only in 17 D4.3 cells.

## Files changed
- `docs/research/arm-coding-rule-v2.md` (sections header/glossary, 0.4, 1.2 T2/T4b/T7, 2.2 row 20 and Group 1
  heading, 2.2a S26, 2.3 E4, 3.1, 3.2, 3.4, 5, 6 step 5, 7.2, 8)
- `docs/research/report5-protocol-all-models.md` (section 1a items 4-6, section 7 step 5)
- `docs/research/assumptions-register.md` (row 1.25)
- `docs/context/OPEN_QUESTIONS.md` (Q113 answered), `docs/context/STATE.md` (Research, Model)

## Decisions proposed
None new. No sources added.

## Next agent
- java-implementer: apply the 38 cells (section 2.2) once the researcher signs off; step 5 checks use the counts above.
- critic: optional recheck of the Q113 counts.

## Open questions
- P-066 (blind second coder) and C5 remain open. Note: the file header says the script asserts 18 kept cells; this
  recount asserted 14 (the critic asserted 16). Not changed here; the researcher may want the header aligned.
