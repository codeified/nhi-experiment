# Independent-critic: coverage completion and v2 expert agreement (2026-11-14)

Contains model output by reference only; the critique file itself contains output and the researcher should not open it
before finishing their own coding. No participants are named.

## What was reviewed
- `results/2026-11-13-coverage-completion/` (run.json, java/output, crosscheck files) and the new `threemodel` code
  (`V2CrosswalkModel`, `CoverageRules`, `MseAnalysis`, `CoverageCompletionRunner`, `NhimgModel` flag-rule overload)
  with its tests, against the coverage-completion proposal, the plan amendment of 13 November and the researcher
  responses of 2026-11-13 (late) and 2026-11-14.
- Added by the coordinator: `results/2026-11-14-expert-agreement-v2/` and its handoff, including the v2 queue tau-b.

## Critique file
`docs/critique/2026-11-14-critique-coverage-completion.md`

## Verification (own implementation; implementer's Python not used)
v2 baseline 180/180; perturbation 20,307 signal-model + 1,361 NHIMG rows, including ranks and status; summaries
872/872; MSE 1,440/1,440 card results and 1,016/1,016 rate rows; v3 Arm 1 MSE 64/64 against the original; bootstrap
sample 12/12; all handoff headline rates; v2 expert-agreement figures. v2 engine unmodified; all run.json hashes match.
Not done: a Java rebuild (permission denied in this session).

## Top-ranked items
1. High: the "D6 most contributing" claim for missing-dimension rates is a denominator effect in v2, B3 and NHIMG (ties
   on a common card set), and the changes go in opposite directions across models.
2. High: MSE "D6 essential" is largely selection (eligible cards all have D6) and saturation; NHIMG MSE is 3 cards,
   2 of them decided by an override.
3. Medium: give the NHIMG before/after split as counts; v2 queue tau-b is a rank-key effect; the MSE denominator reading
   departs from "evidenced"; D-c is identical to D-a everywhere; the flag-rule asymmetry is a choice.

## Resolved
Three-model critique item 4; Q38 and Q42(a) in the implementation; Q48 for signal-model ranks.

## Proposals and questions added
P-058 to P-061 (DECISIONS.md); Q61 to Q64 (OPEN_QUESTIONS.md).

## What the research-modeler should address next
- Rewrite any cross-model dimension sentence to the P-058 standard before it reaches the paper or the deck.
- Draft the MSE reporting rule (P-059): evidenced share beside each rate, both denominators, selection effect stated.
- Put the five open readings, the D-c result and Q61 to Q64 to the researcher one at a time.
- C4 (the INVESTIGATE floor) now drives most decision-change rates; propose how the paper reports policy-free outcomes
  next to the decision-change rates.
