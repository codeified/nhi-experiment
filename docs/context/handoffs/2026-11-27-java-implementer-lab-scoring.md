# Handoff: java-implementer, Azure lab scoring (2026-11-27)

## Outcome
Stopped under the task rule: models cannot be run under the accepted coding rule. No model output exists. Nothing committed; no Java, rule, spec or decision change.

## Findings
- model_ready_cards = 0 is caused by cells with prov S or R and value null (scored false), 5-6 per card in both views (Q78 and Q121 are OPEN; Q88 covers D1.1 and D4.1 only). M cells are fine. LabModelRunner throws a NullPointerException on them (`results/2026-11-27-azure-lab-scoring/runner_attempt.txt`). Unscored: D1.2 (secret SPs), D1.3, D2.1 (MI), D2.2, D2.3, D3.3, D5.1.
- Pipeline verified: the runner on the intent cards reproduces the 2026-11-25 predictions byte for byte. 408 tests pass.
- Signal comparison (`signal_comparison.csv`): 41 of 85 plus-declared cells unchanged; 16 predicted-A cells now M (D2.1 SP, D3.1/D3.2 all, D3.3 NHI07/10, D5.2 SP); 28 now raw and unscored.
- Replay effects are cell-state only (README). The replay run yields no model-ready card.
- Declared versus observed: see README (NHI02 type and clientSecret; owners 0 for NHI01/02; NHI06 no owner tag; NHI01 two credentials, 180-day lifetime; catalog offset -6).
- Rule set label "draft, not frozen" persists despite Accepted rulings; reported only.

## Decisions touched
None implemented. Candidate (needs the researcher): scoring rulings for the seven unscored signals, or an accepted rule to code them M (that is an evidence-discarding rule). Accepted Q130 (NHI01 D1.2 = 50) and Q132 (observed owner and activity scored) are not applied by the draft parser.

## For the critic
Check that unscored cells really have no accepted anchor; check Q130 and Q132 against the parser; check the -6 offset.

## Open questions for the researcher
1. Which of Q78 and Q121 to rule so the seven signals get values, or may unscored cells be coded M (stated as a limit)?
2. Should the parser apply Q130 (NHI01 D1.2 = 50) and Q132 now?
3. Is the catalog offset sign -6 correct?
4. Update the rule-set status string?
