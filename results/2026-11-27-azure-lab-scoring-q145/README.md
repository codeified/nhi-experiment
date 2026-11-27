# Azure lab scoring on the Q145 re-parse, 2026-11-27 (exploratory; verification of the pipeline, not validation)
Input: `results/2026-11-27-azure-lab-extraction-q145/` (manifest hash in `run.json`). Versus `results/2026-11-27-azure-lab-extraction/` only three DG9 (telemetry-only) D4.1 cells differ: L01 and L10 S 50 to R unscored; L02 raw/reason text only. Plus-declared cards and all eleven replay card files are byte-identical to the earlier extraction (checked with cmp).
Same code paths and the 2026-11-27 ruling as `results/2026-11-27-azure-lab-scoring/` (observed unscored cells coded M). Models: v3, v1, v2 (reference = Report 5 model, reverse mapping), privilege only, worst case, equal-weight. No model rule, parameter or default changed. Not committed; base commit 4ec33b6, working tree dirty (see `run.json`).

## Result
- **telemetry_plus_declared: all outputs byte-identical to the previous scoring** (lab_predictions, card_cells, not_designed_cells, ruling_coded_m_cells, model_configurations; v1 and v2-report5 prediction files; replay change list). Verified by cmp.
- **telemetry_only changes** (full list in `comparison_with_previous_scoring.csv`, 26 field changes over 310 compared rows; Arm 1 and Arm 2 alike):
  - Cells: L01 and L10 D4.1 S 50 to M (coded M by the ruling; both now appear in `telemetry_only/ruling_coded_m_cells.csv`, which has 2 more rows; ruling M count telemetry-only 6,6,6,6,5 becomes 7,6,6,6,6 on L01 / L10).
  - Privilege only: L01 and L10 low end Moderate to Very low (L01 Very low-Very high, L10 Very low-Very high). Decision INVESTIGATE unchanged.
  - v3: card-level range and decision unchanged (L01 Low-Very high, L10 Very low-Very high, INVESTIGATE); only the impact range inside the detail text widens (Very low-High to Very low-Very high).
  - v2 (reference): L10 possible range MONITOR_REMEDIATE-CRITICAL to LOW-CRITICAL (likelihood_min 50 to 0); L01 range unchanged, one more missing cell (14 to 15, D4.1 now uncertain). All five still UNRESOLVED, INVESTIGATE - EVIDENCE_GAP.
  - v1, worst case, equal-weight: no change in range or decision.
- Replay (Arm 2, plus-declared base): five-model change list and v1 change list are identical to the earlier ones (34 and 9 lines); see `replay_level_changes.csv`, `v1/v1_replay_level_changes.csv`.

## v2 (reference) and DG7 (researcher ruling 2026-11-27)
A known partial range R now maps to Report 5 status DEGRADED with nominal score = the range's low end, and the explicit interval [lo,hi] is passed to `RevisedRiskCalculator.calculate(observations, uncertaintyRanges)`. Unscored R cells remain M (earlier ruling); D4.3 remains dropped (an R at D4.3 produces no interval). The mapping is in `v2-report5/mapping_table_applied.txt`. A DEGRADED cell is uncertain, so a card stays UNRESOLVED; the interval only sets the possible-range bounds. D1.2 and D3.2 copies carry the same interval to D2.4 and D3.4.
DG7 is now run: all five cards UNRESOLVED, possible range HIGH-CRITICAL, INVESTIGATE - EVIDENCE_GAP, equal to the plus-declared base, so DG7 produces no row in `v2-report5/v2_report5_replay_level_changes.csv` (which lists changes only; DG8 L06, L07, L10 range HIGH-CRITICAL to INVESTIGATE-CRITICAL as before). Because every card was already UNRESOLVED with D1.1/D4.1 uncertain-or-M, the nominal-low-end choice does not change the outcome here; the likelihood range 50-100 is the same as the base. The earlier "NOT RUN" row is gone. This is a treatment not documented before the ruling; it is recorded here as the researcher's choice.

## Files
`telemetry_plus_declared/`, `telemetry_only/` (five-model runner outputs), `v1/` (predictions, replay), `v2-report5/` (predictions, replay changes, mapping table), `replay_level_changes.csv`, `comparison_with_previous_scoring.csv`, `seven_model_table.md` (final table, both views; NHIMG taken unchanged from `results/2026-11-27-azure-lab-scoring/nhimg/`), `run.json`. v1 and Report 5 intent-card files are not repeated (no input change).
