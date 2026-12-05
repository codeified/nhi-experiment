# Handoff: java-implementer, v2 (reference) = Report 5 model on the lab (added after export)

## Done
- New `src/main/java/com/nhi/experiment/azure/LabReport5Runner.java`: reads the same lab cards through `LabModelRunner.load` (2026-11-27 ruling applied), applies the reverse mapping (D1.2 to D1.2 and D2.4; D3.2 to D3.2 and D3.4; D4.3 dropped; 15 one to one) and runs the unchanged `RevisedRiskCalculator`. No Report 5 or other model code changed.
- Status mapping: the inverse of `Report5SignalMerge.toCell` (the repository's documented migration): S to SCENARIO_SUPPORTED(value), S0 to SCENARIO_SUPPORTED(0), A to ASSUMED_NORMAL, M to MISSING, NA to NOT_APPLICABLE. Mechanical, so no stop.
- Tests: `LabReport5RunnerTest` (4): D1.2 copied to D2.4 and D3.2 to D3.4, D4.3 absent; status mapping; R stops the run; one M makes the card UNRESOLVED. Suite 416 pass, 0 fail.
- Results: `results/2026-11-27-azure-lab-scoring/v2-report5/` (predictions per view, intent-card file, replay changes, mapping_table_applied.txt, README); addendum in the scoring README and run.json (hashes). Intent-prediction files untouched.

## Results (verification only)
Both views, both arms: UNRESOLVED on L01, L02, L06, L07, L10 (final action INVESTIGATE - EVIDENCE_GAP). Plus-declared possible range HIGH-CRITICAL; telemetry-only MONITOR_REMEDIATE-CRITICAL (L07 LOW-CRITICAL). Intent cards: HIGH on all five. Replay: DG1-DG6 none, DG8 L06/L07/L10 range HIGH-CRITICAL to INVESTIGATE-CRITICAL, DG7 not run.

## Stopped item (needs the researcher)
Replay DG7 has scored partial ranges (D1.1 and D4.1 [50,100]; D4.3 dropped). Report 5 has no range status and no migration rule covers R. Options: (a) R to MISSING (0..100; simplest, loses the floor; conservative); (b) R to DEGRADED with nominal score = lo and an explicit interval [lo, hi] passed to the calculator (keeps the floor; uses the calculator's own interval mechanism; recommended, but it is not a documented use in this study); (c) leave DG7 out of v2 and state why. Card category is UNRESOLVED either way (every card already has M cells); only the possible range differs. The file is marked NOT RUN in the replay CSV.

## Notes for the critic
Check the status mapping against `Report5SignalMerge`; that M counts in the CSV count D1.2 and D3.2 twice; that Arm 1 equals Arm 2 for v2 (D4.3, the only arm difference, is dropped). Working tree dirty, nothing committed; run.json records base commit 4ec33b6 only.
