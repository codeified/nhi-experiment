# Main session summary, 2026-11-13 to 2026-11-14 (start here in the next session)

Written by the main session for the next one. It supersedes `2026-11-13-main-session-summary.md`.
The full record is in `DECISIONS.md` (sections dated 2026-11-13 late and 2026-11-14, all "recorded by main
session", formal status still to be marked by the researcher), `OPEN_QUESTIONS.md`, `STATE.md`, the
analysis-plan amendment and the handoffs dated 2026-11-13 and 2026-11-14.

## Working preferences (unchanged)
- Plain language. No ID codes in body text; put IDs in a glossary at the top.
- One decision at a time: the problem, a recommendation, then the question.
- Propose only. The researcher marks Accepted.

## Blinding: no longer in force (fact)
- On 2026-11-13 the researcher chose to run the expert analysis before finishing their own coding and before
  setting the three deferred numbers. This is recorded as a deviation. The researcher now sees model output.
- The two sealed expert responses were opened as part of `nhi_calibration_answers_v5.csv`.
- Consequence: the researcher's own coding is no longer blind (Q53); everything depending on the deferred
  numbers is exploratory.

## Expert review (facts, critic-verified)
- Input: `nhi_calibration_answers_v5.csv`, 106 rows, 5 reviewer names; 2 qualifying experts (submitted rows,
  researcher's own rows excluded), 29 cards (S24 has 1 rating).
- The tool pre-filled v3-aligned drafts (88 of 90 cells equal `review_drafts.json`) and derived overall risk
  and the action with v3's own rules. So no expert rated overall risk or decision directly.
- Agreement with experts is therefore anchored and partly circular. It is not validation.
- Agreement table (risk, lowest end, Arm 2): v3 0.94; privilege only 0.53; guide-based 0.49; v2 0.18;
  weighted average 0.15; worst case 0.01. Folders: `results/2026-11-13-expert-agreement-analysis/`,
  `results/2026-11-14-expert-agreement-v2/`.
- Participant full names still appear in `STATE.md`, one older handoff and the 2026-11-13 output files (Q51).
  Recommend pseudonymising (Expert A/B) before anything is shared. Researcher has not decided yet.

## Six models (all run on S01-S30 now)
v3 (ours), guide-based (NHI Mgmt Group scoring guide, nhimg.org/nhi-risk-scoring-guide), v2 (project's earlier
weighted scorecard, `engine/RiskCalculatorV2`), weighted average (equal weight per dimension), privilege only,
worst case.

## Researcher decisions recorded 2026-11-13 late / 2026-11-14 (all "said yes", formal status pending)
1. v2 crosswalk: worst signal within each v2 input (X1), X2 older-cards coding as sensitivity.
2. v2 decision: shared rule primary, v2's own rule (with confidence) as side check.
3. Same full stress tests for privilege only, worst case and v2; row statuses tested / no-op / not applicable
   / degenerate; only tested rows in rates. Condition: paper and deck state this, including the relabelling of
   existing rows and the before/after rates.
4. v2 ADDED to the generic-pattern model set (researcher overrode the recommendation). Show the original
   three-model classification beside the four-model one; note the additive style counts twice.
5. Generalised minimum sufficient evidence: each model's own no-gap cards; two targets x two rules; ties kept.
6. Guide-model override flags: if the premise is removed, the flag becomes unknown.
7. MSE comparison: essential and appearance rates normalised by how often the unit is evidenced; descriptive.
8. v3 deep runs (Report 5 protocol on 16 cards) kept as v3 verification. Condition: report their findings.
9. Dated amendment written: end of `docs/research/analysis-plan.md`.
10. v2 contract = calculator arithmetic plus `docs/research/coverage-completion-proposal.md`.
11. Four-model pattern classes: generic = all four; partial = two or three (named); model-specific = one;
    swap uses the three applicable models, v2 NA.

## Built and run (verification only, nothing committed, HEAD 229883b)
- Coverage completion: `results/2026-11-13-coverage-completion/`. 278 tests pass. Independent critic
  recomputed every row with its own code: all reproduce. The critic could not rebuild the Java from a clean
  copy (permission denied); byte-identity rests on the implementer's run.
- Earlier runs: three-model first pass, unknown-rule swap runs 1-3, v3 contract reissue (S29).

## Key findings and their correct wording (critic 2026-11-14)
- Additive models (weighted average, v2) cannot reach High on these cards; they order cards reasonably
  (tau-b about 0.7) but squeeze them into low levels.
- Worst case rates nearly everything High, so it cannot prioritise.
- Removing consequence (D6) evidence pulls models to Investigate from opposite sides: v3 and guide-based drop
  to Investigate; weighted average and v2 rise to Investigate. D6 is one of the most influential dimensions,
  tied with others on a like-for-like card set. Do NOT say "D6 is the most contributing dimension across
  models" (the lead came from a denominator artefact).
- MSE "D6 essential" is partly built in (cards with D6 missing are never eligible); guide-based has only 3
  eligible cards; additive models score near 1.0 on every dimension under exact category.
- v3 does not change decisions when all assumed-normal facts become unknown (F3b: 0/30 Arm 2), but gaps open
  on 7, upper bounds rise on 9, ranks move 3.8 places. v3's decision rests on the evidenced low end; missing
  evidence shows in flags and ranks. The guide-based model changes decisions on 4-6 cards in the swap.
- v2's weak queue-order agreement (-0.13) comes from its rank key (upper bound tracks unknown count).

## Open for the researcher (one at a time)
- Critic proposals P-058 to P-061 and questions Q61-Q64 (2026-11-14 critique).
- Five implementer readings, critic recommendations in brackets: v2 exact rank key (keep); hand case V2-14
  (fix the table, not the code); worst-case degraded "duplicate" label (narrow by input condition to S04,
  S21, S22, S23); flag rule only for set flags (state it as a choice); MSE denominator (report both, researcher
  rules).
- Which reading of expert ranges is primary (Q52).
- Pseudonymise names (Q51).
- The three deferred numbers; researcher's own labels and NHIMG coding (now unblinded); D5.2 anchors (Q35).
- Mark formal statuses in DECISIONS.md. Approve commit and tag (nothing committed since 229883b).

## The deck
- Claude Slides artifact: https://claude.ai/artifact/Eyy5A85kYv14x13LdBYQSj (private; share from its Share menu).
- Local source: scratchpad of session d27a02f6 (`.../scratchpad/deck/project/`). Republish to the same url.
- Done: title, problem, why now, gap, question, foundations, six models, formulas (3 slides), weighted vs worst
  signal, factors, 17 signals, five-step method, reference standard, four-step approach, steps 1-4, coverage
  table (needs updating: all cells now done), unknown-rule swap, what we measure, references.
- Every slide has detailed speaker notes with sources and run commands. No employer branding.
- Next: update the coverage slide, then build the findings section from critic-checked numbers, using the
  corrected wording above, the before/after relabelling rates, the v3 deep-run findings, and the
  three-model and four-model pattern views. Then limits and conclusion.

## Run commands
- All models and stress tests: `./run-three-model-java.sh <outdir>`; coverage completion:
  `./run-coverage-completion-java.sh`; v3 detail: `./run-v3-java.sh`.
- Tests: IntelliJ's bundled Maven (see memory note on Maven location).
