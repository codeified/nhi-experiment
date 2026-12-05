# 2026-11-13 independent-critic: expert-agreement recompute and Q48 spot-check

## Reviewed
- `results/2026-11-13-expert-agreement-analysis/`: `run.json`, the input CSV and the output CSVs.
- The java-implementer handoff of the same date.
- `docs/research/analysis-plan.md`, in particular sections 1-4, 11.6 and the Q31, Q32 and Q33 rulings.
- `SPEC_v3.md` section 11, `review_drafts.json` and `scenarios_v3_signals.json`, including the
  pre-reissue copy.
- For Q48: the NHIMG, weighted-average and perturbation CSVs in
  `results/2026-11-11-three-model-first-pass/` and `results/2026-11-13-unknown-rule-swap/`, against
  `nhimg-model.md`, `nhimg-card-scores.md` 2.1 and `baselines.md`.

The researcher consented to see outputs.

## Critique file
`docs/critique/2026-11-13-critique-expert-agreement-and-q48.md`. It contains output, and participants are
not named.

## Top-ranked items
1. **High.** Expert "overall risk" and "action" are computed by the tool from the components, using v3's
   matrix, floor and range logic (102 of 102 rows). H1 and H2, and every baseline comparison, are scored
   against v3's own aggregation. No expert rated risk or decision.
2. **High.** `review_drafts.json` is a hand-written draft aligned with v3:
   - inside v3 Arm 2 component ranges on 90 of 90 cells;
   - risk derived from it has v3's low end on 30 of 30 cards, both arms;
   - not a mechanical v3 run.

   The experts kept the displayed draft on most cells, and on all 13 cells where either departed, the two
   disagreed. The 0.94 (v3 against consensus) and 0.97 (expert against expert) figures measure anchoring.
   The researcher's statement that the decision was cold is not supported.
3. **High.** Ratings were collected before the rating tool and ethics sign-off (Q4) were settled and
   before the plan was frozen. The responses were opened before the tag. Coder blinding (R-3) is lost.
   Participant names are in repository documents.
4. **Medium.**
   - The lowest-end reading of expert ranges decides the baseline order (worst-case 0.01 against 0.67 under
     the Q31-style reading).
   - The one-NEI exclusion and the card-level H4 depart from the recorded rulings. The effect is small:
     exposure QWK 0.96 against 0.92; component H4 kappa is 0.79 for damage and 0.44 for hygiene.
   - The 5-card partial/full interval is a degenerate bootstrap.

## What reproduces
Every headline number in the implementer's handoff reproduces from my own code. All recorded hashes
match.

For Q48, everything I checked matches:
- NHIMG baseline: 240 of 240 rows, all variants;
- weighted-average: 540 of 540 rows;
- perturbation rows: 7,163 in the first pass and 4,262 in the swap runs.

Rank, top-10 and fleet tau-b fields were not checked. Scripts are in
`/private/tmp/claude-501/-Users-vinit-khera-nhi-experiment/d27a02f6-837c-4ad2-b615-bf46b4e3611b/scratchpad/critic/`.

## Items resolved or partly resolved
- **Q48:** resolved for the fields checked.
- **C7:** partly resolved (the bootstrap is implemented and reproduced).
- **Component label orders:** confirmed from the data.
- **C2:** still open, and now shown in the expert data.
- **Three-model critique item 6** (commit and tag before the responses were opened): not met.

## Proposals and questions added
- P-048 (record the three deviations; H1 and H2 not tested on these data).
- P-049 (a cold round with new raters and direct ratings of risk and decision).
- P-050 (align the NEI, H4, range-reading and small-group rules).
- Q50 (who wrote the drafts), Q51 (tool, consent and participant names), Q52 (primary reading of expert
  ranges), Q53 (non-blind researcher coding).
- An update note on Q48.

## Next for the research-modeler
1. Draft the deviation entries (P-048) and amend plan section 7. Remove "experts rated cold" and add rows
   for the anchored and derived data.
2. Specify the cold-round instrument (P-049): direct risk and decision items, no auto-derivation, no
   drafts, new raters. Pre-declare the reading of expert ranges (Q52) and the NEI rule.
3. Ask the researcher for the provenance of the drafts (Q50) and for the tool and ethics facts (Q51).
   Propose pseudonymising participant names in the shared documents.
4. Reword every expert-agreement sentence as "agreement with anchored, v3-aggregated responses;
   exploratory". Report the component-level figures (critique 2.1) as the only v3-expert figures that do
   not pass through v3's aggregation.
5. Still open from earlier: P-045 to P-047, Q38, Q42 and Q49. Rank fields of the perturbation output have
   not been checked independently.
