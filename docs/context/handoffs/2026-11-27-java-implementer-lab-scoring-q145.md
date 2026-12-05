# Handoff: java-implementer, lab scoring on the Q145 re-parse (2026-11-27)

## Done
- Re-scored v3, v1, v2 (reference, Report 5 reverse mapping), privilege only, worst case, equal-weight on `results/2026-11-27-azure-lab-extraction-q145/`, both views, both arms, replays. Same code paths and 2026-11-27 ruling (observed unscored cells coded M). No model change.
- Researcher ruling applied mid-task: in `LabReport5Runner` a known partial range R maps to DEGRADED with nominal = low end and the interval [lo,hi] passed to `RevisedRiskCalculator.calculate(observations, uncertaintyRanges)`; unscored R stays M; D4.3 stays dropped. New `Mapped` record and `map(...)`; `reverseMap` kept. The old test asserting a stop was replaced by one for DEGRADED with interval (low end kept, dimension bounds 50..100). DG7 is run for v2.
- Replay change lists for the five-model runner and v1 were made by a throwaway script (not stored); on the earlier inputs it reproduces the earlier `replay_level_changes.csv` byte for byte.

## Results
- Plus-declared: all outputs byte-identical to `results/2026-11-27-azure-lab-scoring/` (cmp). Replay inputs (all 11 files) byte-identical, change lists identical.
- Telemetry-only: 26 field changes, only L01 and L10 (both arms): D4.1 S 50 to M; privilege-only low end Moderate to Very low; v3 card-level range and decision unchanged (impact detail widens); v2 (ref) L10 possible range MONITOR_REMEDIATE-CRITICAL to LOW-CRITICAL, L01 one more missing cell; v1, worst case, equal-weight unchanged. Ruling M counts telemetry-only now 7,6,6,6,6.
- v2 DG7: UNRESOLVED, HIGH-CRITICAL on all five, equal to base, so no change row (earlier NOT RUN row removed).
- Seven-model table: `results/2026-11-27-azure-lab-scoring-q145/seven_model_table.md` (NHIMG unchanged).
- Old folder: one line added to its README pointing here (nothing else edited).

## Files changed
src/main/java/com/nhi/experiment/azure/LabReport5Runner.java, src/test/java/com/nhi/experiment/azure/LabReport5RunnerTest.java, STATE.md, old scoring README (one line), new folder `results/2026-11-27-azure-lab-scoring-q145/` (README, run.json with input and output hashes, comparison_with_previous_scoring.csv, seven_model_table.md, replay lists, per-view and per-model files).

## Tests
`mvn -q -o test`: 420 run, 0 failures. Verification only.

## Commit
None (instruction). Base 4ec33b6, dirty tree.

## For the critic
- DEGRADED mapping is the researcher's ruling, a use of the calculator's interval mechanism not documented before; it did not change any DG7 outcome.
- The Report 5 replay list contains changes only; DG7 absence means no change.
- The seven-model table marks changed telemetry-only cells with an asterisk.
- I did not open `~/nhi-lab-export-*`, `~/nhi-lab-private/*` or `scripts/azure-export/local/*`.

## Open questions
None new.
