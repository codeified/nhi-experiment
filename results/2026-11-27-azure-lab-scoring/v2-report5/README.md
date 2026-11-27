# v2 (reference) = Report 5 model on the lab cards (ADDED AFTER THE EXPORT; exploratory; verification, not validation)
Researcher ruling 2026-11-27 (DECISIONS.md, "v2 (reference) on the lab (option 2)"). The paper's v2 is the Report 5 model (`models.report5`, `RevisedRiskCalculator`, 18 signals, MAX within dimension, 5x5 matrix). It is run here on the same lab cards the other models scored (2026-11-27 ruling applied: observed-but-unscored cells coded M), through a **reverse mapping made after the export**. Not a pre-export prediction. v2 had never been run on S01-S30; the lab is its only run on the study's own cards. The other models' files in the parent folder are untouched.

## Mapping actually applied (`mapping_table_applied.txt`)
- Signals: v3 D1.2 is copied to Report 5 D1.2 and D2.4 (same value and provenance); v3 D3.2 to D3.2 and D3.4; v3 D4.3 dropped; the other 15 map one to one by ID.
- Status (v3 provenance to Report 5 SignalStatus): S to SCENARIO_SUPPORTED with the value; S0 to SCENARIO_SUPPORTED with 0; A to ASSUMED_NORMAL; M to MISSING; NA to NOT_APPLICABLE. This is the inverse of `Report5SignalMerge.toCell`, the repository's documented Report 5 / v3 migration (SPEC_v3 section 2 "Merging"); no new status choice was made.
- Partial range R: **no documented mapping**; the run stops on an R cell. After the ruling no cell in the two views or the intent cards is R, so those files are complete. Replay file DG7 has scored R cells (D1.1, D4.1 [50,100]; D4.3 [0,100] / [25,100], which is dropped) and was **not run**; see `v2_report5_replay_level_changes.csv`. Open for the researcher (options in the handoff).
- Report 5 reports UNRESOLVED when any applicable signal is uncertain (any M); the final action is then "INVESTIGATE - EVIDENCE_GAP". The possible-category range is the matrix lookup at the lower and upper bounds.

## Output (Arm 2 primary; Arm 1 identical on every card, both views)
| Card | telemetry_plus_declared | telemetry_only |
|---|---|---|
| L01 | UNRESOLVED (HIGH-CRITICAL; 12 M cells) | UNRESOLVED (MONITOR_REMEDIATE-CRITICAL; 14) |
| L02 | UNRESOLVED (HIGH-CRITICAL; 12) | UNRESOLVED (MONITOR_REMEDIATE-CRITICAL; 14) |
| L06 | UNRESOLVED (HIGH-CRITICAL; 9) | UNRESOLVED (MONITOR_REMEDIATE-CRITICAL; 11) |
| L07 | UNRESOLVED (HIGH-CRITICAL; 9) | UNRESOLVED (LOW-CRITICAL; 12) |
| L10 | UNRESOLVED (HIGH-CRITICAL; 9) | UNRESOLVED (MONITOR_REMEDIATE-CRITICAL; 11) |
The M counts are Report 5 cells (D1.2 and D3.2 count twice when missing). Report 5 does not separate the five identities in either view (all UNRESOLVED); only the lower end differs (L07 telemetry-only LOW).

## Intent cards (`v2_report5_intent_cards_added_after_export.csv`; separate file; the 2026-11-25 prediction files are byte-identical)
All five (L01, L02, L06, L07, L10), both arms: HIGH (likelihood 50, consequence 75), not UNRESOLVED. Intent predictions had v1 Low; this is a fact about the output, whether it counts as agreement is not judged here.

## Replay (Arm 2, plus-declared base; `v2_report5_replay_level_changes.csv`)
DG1-DG6: no change (as for the other models). DG8: three changes (L06, L07, L10): still UNRESOLVED, possible range HIGH-CRITICAL to INVESTIGATE-CRITICAL. DG7: not run (R cells). DG9 is the telemetry-only view.
