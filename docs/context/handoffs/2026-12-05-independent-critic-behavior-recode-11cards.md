# Handoff: independent-critic, 11-card behavior recode (S23 added), 2026-12-05

**Critique:** `docs/critique/2026-12-05-critique-behavior-recode-11cards-addendum.md`. It is an addendum to the 10-card critique and supersedes that file's sections 5 and 6.

## What was reviewed
- `results/2026-12-05-behavior-recode-11cards/` (README, run.json, figures_11_vs_10.md, paper_figures_changed.md, saved CSVs).
- The rebuilt `results/2026-12-05-two-extremes-coding/`.
- `review_cards.json`.
- The master `main.docx` (SHA-1 `e9ca971c…`, unchanged).
- Method: own code (scratch `crit11/`, repointed crit10 scripts).

## Verified (no mismatches)
- **Inputs:** 66 cells per scenario file, S23 the only addition; NHIMG files unchanged; contract reproduces (the perturbation contract is unchanged).
- **S23:** v3 Low–Very high, INVESTIGATE, gap; worst case CRITICAL; equal-weight Very low–Moderate; v1 Very low–High.
- **Figures:**
  - Table IV 298/93;
  - Table XII 298/41/33/12 and the other rows;
  - worst case: missing 26 (23%), wrong 21/197 with (9, 12), escalation 9/98, exact 26/30, all at once 4;
  - equal-weight wrong (11, 8);
  - QWK 0.49 [0.08, 0.69], tau-b 0.43, −0.06 (p 0.74);
  - consensus in range 28/30;
  - floor check 14/22;
  - NHIMG equality; the two extremes (unchanged counts).

## Two values not reported by the implementer
- **V-G:** own rule 24/27 (89%), shared 10/27 (37%); 5 complete cards; unchanged.
- **Shift test:** v3 +0.24 [0.03, 0.45]; equal-weight −0.06 [−0.20, 0.07]; v1 −0.11 [−0.26, 0.03]; worst case +0.10 [−0.07, 0.25].

## Boundary
- The rule selects the 11 cards.
- S14 is ruled out by the researcher.
- S12 is newly named ("does not establish persistence, a continuing attacker session ..."). It changes no figure; at most a phrase in `arm-coding-rule-v2.md` 2.4.

## Resolved
- L1 (S23 ruling); L3 (figures corrected in the outputs).

## Proposals and questions added
- None. Q159 and P-087 are already answered by the researcher.

## Next
- **research-modeler / main session:** apply section E (items 1-95, 34a, 86a) to the paper. Bring the [opinion] items (4, 8, 14, 37, 47, 63, 73, 75, 78, 81, 82) to the researcher. Update `arm-coding-rule-v2.md` (items 88-94, now including S23, S14 and S12).
- **java-implementer:** commit the 11-card and two-extremes runs, and record the SHA in run.json and Table XVI.
