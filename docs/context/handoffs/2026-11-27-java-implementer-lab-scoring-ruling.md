# Handoff: java-implementer, lab scoring after the 2026-11-27 ruling

## Done
- Implemented the ruling in `LabModelRunner.load` (not the parser): a cell with `scored:false`, null value and prov S or R becomes M; reason `RULING_REASON` appears in card_cells.csv note and new `ruling_coded_m_cells.csv`. Cells without a `scored` field (S01-S30, intent cards) and scored cells are untouched.
- Tests (3 new, 411 pass, 0 fail): unscored becomes M and equals a card written with M; scored/no-field cells untouched; contract file yields no coded cells. Existing test keeps v3 60/60. Intent cards: all four output files byte-identical to 2026-11-25.
- Manifest rule_set.version = lab-rules-1.0, declared hash 36717dbb...; scored both views, five models, Arm 2 primary, Arm 1 identical on every card.
- Results: `results/2026-11-27-azure-lab-scoring/` (README, run.json, comparison_with_predictions.csv, replay_level_changes.csv, per-view folders, runner_attempt_before_ruling.txt). Replay outputs are not stored beyond the change list.

## Findings (see README)
v3 does not separate the five identities (plus-declared all High-Very high, HIGH; telemetry-only Low/Very low to Very high, INVESTIGATE). Observed ranges are wider than the point predictions (v3 High, v2/avg Low, privilege Moderate, worst High): worst case moved to Very high, v2/avg upper ends High. M by ruling: plus-declared 6,6,6,5,5 (28); telemetry-only 6,6,6,6,5 (29). Replay: DG1-DG6 no change; DG7 13 changes (not v3); DG8 20 (v3 on all five HIGH to INVESTIGATE). No DG9 replay file (it is the telemetry-only view).

## Files changed
src/main/java/com/nhi/experiment/azure/LabModelRunner.java, src/test/java/com/nhi/experiment/azure/LabModelRunnerTest.java, STATE.md, results folder.

## Notes
Working tree dirty and nothing committed (instruction), so run.json records the base commit 4ec33b6 only. Critic: check the coded-M condition (prov S/R, scored false, value null) and that the lab section states the limit.
## Open for the researcher
1. Commit code and results so the SHA is recorded. 2. How to present that v3 does not separate the identities (M-coding widens ranges). 3. Q78/Q121 remain open; Q130/Q132 not part of this task.
