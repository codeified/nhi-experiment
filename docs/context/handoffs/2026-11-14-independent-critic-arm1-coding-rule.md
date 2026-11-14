# Independent critic: Arm 1 coding rule check (2026-11-14)

## Reviewed
- The researcher's Arm 1 rule (end of `DECISIONS.md`, 2026-11-14) against `docs/nhi-v3-reference/data/scenarios_v3_signals.json`
  (Arm 1) and the card texts in `docs/nhi-v3-reference/data/review_cards.json`. All 510 cells were read. A seeded
  sample of 60 A cells was kept as an audit trail, and every A cell in D4.1 and D6.2 was checked (D6.1 has none).
  No model output was computed or read.

## Critique file
- `docs/critique/2026-11-14-critique-arm1-coding-rule.md` (no model output; no participants named)

## Top items
1. The data do not follow the rule as stated. All M/R cells are in D4.1, D5.2, D6.1, D6.2 or D4.3. 19 A cells quote
   explicit "not specified" wording: D1.1 x11, D1.2 x4, D4.1 on S21 and S22, D2.2 on S06, and a D5 cell on S04.
2. Applied literally, the rule would move 9 of the 14 complete cards into the gap set. Only 1 of the 16 gap cards
   (S29) would change.
3. "Access needed: Not stated" is A on 17 cards by the spec's Arm 1 definition. The stated rule omits this exception.
4. 28 of the 31 M/R cells are consistent. S19 D6.1, S21 D6.1 and S29 D4.3 are unclear. S05 and S21 D6.1 are R, not M.
5. Inconsistent pairs suggest coder reliability is untested: S06/S08 owner, S16/S20 inventory, and S21/S22
   against S02/S05/S07 permissions. S23 D4.1 is A although the card states "high-privilege".

## Resolved
- None. C5 (assumed normal) is sharpened; the S29 correction is still open.

## Proposals and questions added
- P-065, P-066 (Proposed). Q85, Q86, Q87.

## Next for the research-modeler
- Draft the written Arm 1 provenance rule for the researcher. Offer both options (literal rule with the D4.3
  exception, and the rule as practised) and a cell-by-cell classification against each. Use the critique's
  sections 1 and 2 as the worklist. Do not recode data before the researcher answers Q85.
- Add the literal-reading gap/complete split to the Report 5 protocol spec as a pre-declared sensitivity
  (section 3 of the critique gives the card lists).
