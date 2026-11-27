# Azure lab scoring, 2026-11-27 (exploratory; verification of the pipeline, not validation)
Extraction rule set lab-rules-1.0 (final). Observed cells with no accepted scoring rule (scored false, value null) are coded M for scoring per the 2026-11-27 ruling; the cell reads "observed, no accepted scoring rule (Q78/Q121); coded M per 2026-11-27 ruling" and is listed in `<view>/ruling_coded_m_cells.csv`. Raw quantities stay in the extraction output. Arm 1 equals Arm 2 on every card (need declared), so the side check is identical.

## Arm 2 ranges, plus-declared (primary view) vs 2025-11-25 predictions
| Card | v3 | v2 (ref) | equal-weight | privilege only | worst case |
|---|---|---|---|---|---|
| all five (L01,L02,L06,L07,L10) predicted | High | Low | Low | Moderate | High |
| L01 | High-Very high | Low-High | Low-High | Moderate (same) | Very high |
| L02 | High-Very high | Low-High | Low-High | Moderate (same) | Very high |
| L06 | High-Very high | Low-High | Low-Moderate | Moderate (same) | Very high |
| L07 | High-Very high | Low-High | Low-Moderate | Moderate (same) | Very high |
| L10 | High-Very high | Low-High | Low-Moderate | Moderate (same) | Very high |
## Telemetry-only view
v3: L01, L02 Low-Very high; L06, L07, L10 Very low-Very high, all INVESTIGATE. v2 and equal-weight: Very low to Very high / High. Privilege only: Moderate-Very high (L01, L02, L06), Very low-Very high (L07, L10). Worst case: Very high on all.
## Does v3 separate the five identities?
No, in either view. Plus-declared every card is High-Very high (decision HIGH); the predictions did not separate them either. Within v3, likelihood ranges differ only in their low end (L01/L02 Moderate-Very high; L06 Low; L07/L10 Very low); impact is High on all (D6 declared Tier-1/sensitive). Only the lower end of the range ordering hints at L01/L02 > L06 > L07/L10.
## Ruling M counts (cells coded M by the ruling)
Plus-declared: L01 6, L02 6, L06 6, L07 5, L10 5 (28). Telemetry-only: 6, 6, 6, 6 (L07 includes D4.1), 5 (29). Total M cells per card after the ruling, plus-declared: 10, 10, 8, 8, 8.
## Replay (Arm 2, plus-declared; `replay_level_changes.csv`)
DG1 to DG6 (including DG3a-c, DG5-7, DG5-30): no model output changes. DG7: 13 changes, v3 and worst case unchanged; v2, equal-weight and privilege-only upper ends rise. DG8: 20 changes including v3 on all five (High-Very high to Moderate/Low-Very high, decision HIGH to INVESTIGATE). DG9 (declared inputs) is the telemetry-only view above; no replay file exists for it.

## Added 2026-11-27 (later the same day): v1 (files in `v1/`)
Naming (DECISIONS.md, 2026-11-14): v1 = the earlier weighted scorecard (code `models.v2`, `V2CrosswalkModel`, crosswalk X1, shared policy D-a, the configuration of `results/2026-11-14-v2-report5-protocol-all-models`). **Correction to the labels above:** the column called "v2" / "v2 (ref)" in this folder's tables, CSVs and `model_configurations.txt` is this v1 model (same class and configuration), not the Report 5 model, which the paper calls v2 and which is not scored here. The v1 files were produced by a separate entry point (`LabModelRunner$V1Main`) and agree with the existing "v2" rows on every card, arm and view; the five-model outputs are unchanged (nothing regenerated).
- `v1/v1_predictions_telemetry_plus_declared.csv` (primary view), `v1/v1_predictions_telemetry_only.csv`: both arms; Arm 2 primary, Arm 1 identical on every card.
- Arm 2, plus-declared: L01, L02, L06, L07, L10 all Low-High, INVESTIGATE, evidence gap true. Telemetry-only: all Very low-Very high, INVESTIGATE.
- `v1/v1_replay_level_changes.csv`: 8 changes (DG7 L01, L02, L10: upper end High to Very high; DG8 L01, L02: upper end to Very high; DG8 L06, L07, L10: Very low-Very high). Decision stays INVESTIGATE throughout; DG1 to DG6 no change.
- `v1/v1_intent_cards_added_after_export.csv`: v1 on the 2026-11-25 intent cards. **Added after the export; not a pre-export prediction.** Low on all five cards, MONITOR_REMEDIATE, no evidence gap. The committed 2026-11-25 prediction files are untouched.
Fact: v1 is not able to separate the five identities in either view (identical ranges). Whether Low-High against intent Low counts as agreement is not judged here.

## Added 2026-11-27 (later the same day): v2 (reference) = Report 5 model (files in `v2-report5/`; README there)
**Added after the export through a reverse mapping (v3 D1.2 to D1.2 and D2.4; D3.2 to D3.2 and D3.4; D4.3 dropped; 15 one to one); not a pre-export prediction.** Both views: UNRESOLVED on all five cards in both arms (final action INVESTIGATE - EVIDENCE_GAP). Possible range HIGH-CRITICAL on plus-declared; telemetry-only MONITOR_REMEDIATE-CRITICAL (L07 LOW-CRITICAL). On the 2026-11-25 intent cards (separate file): HIGH on all five. Replay: DG1-DG6 no change, DG8 three range changes, DG7 not run (scored partial ranges, no documented Report 5 mapping). The five-model and v1 outputs above are unchanged.

## Added 2026-11-27 (later the same day): NHIMG and the seven-model table (files in `nhimg/`; README there)
NHIMG-based model (primary configuration, as for S01-S30) on the coder's first-pass provisional codes. **Added after the export; there is no pre-export NHIMG prediction.** NHIMG has no arms. Existing six-model outputs are unchanged. Exploratory; verification, not validation.
**Telemetry-only scores of the six signal models are to be re-run:** they predate the pending Q145 re-parse (only L01 and L10 D4.1 are expected to change). The NHIMG telemetry-only codes were made from the cards after the Q145 wording, so that column is not on the same basis as the six.
Cells are "range; decision". The signal models are Arm 2 (Arm 1 identical on every card). v1 = the earlier weighted scorecard (the "v2" column of the first tables); v2 (ref) = Report 5 model through the reverse mapping, its range is the possible category range. NHIMG levels use its own scale labels (Note to Critical).

Telemetry plus declared (primary view)
| Card | v1 | v2 (ref) | v3 | privilege only | worst case | equal-weight | NHIMG |
|---|---|---|---|---|---|---|---|
| L01 | Low-High; INVESTIGATE | HIGH-CRITICAL; INVESTIGATE-EVIDENCE_GAP | High-Very high; HIGH | Moderate; INVESTIGATE | Very high; CRITICAL | Low-High; INVESTIGATE | High-Critical; HIGH |
| L02 | Low-High; INVESTIGATE | HIGH-CRITICAL; INVESTIGATE-EVIDENCE_GAP | High-Very high; HIGH | Moderate; INVESTIGATE | Very high; CRITICAL | Low-High; INVESTIGATE | High-Critical; HIGH |
| L06 | Low-High; INVESTIGATE | HIGH-CRITICAL; INVESTIGATE-EVIDENCE_GAP | High-Very high; HIGH | Moderate; INVESTIGATE | Very high; CRITICAL | Low-Moderate; INVESTIGATE | Medium-Critical; INVESTIGATE |
| L07 | Low-High; INVESTIGATE | HIGH-CRITICAL; INVESTIGATE-EVIDENCE_GAP | High-Very high; HIGH | Moderate; INVESTIGATE | Very high; CRITICAL | Low-Moderate; INVESTIGATE | Medium-High; INVESTIGATE |
| L10 | Low-High; INVESTIGATE | HIGH-CRITICAL; INVESTIGATE-EVIDENCE_GAP | High-Very high; HIGH | Moderate; INVESTIGATE | Very high; CRITICAL | Low-Moderate; INVESTIGATE | Medium-Critical; INVESTIGATE |

Telemetry only (six signal models: to be re-run after the Q145 re-parse)
| Card | v1 | v2 (ref) | v3 | privilege only | worst case | equal-weight | NHIMG |
|---|---|---|---|---|---|---|---|
| L01 | Very low-Very high; INVESTIGATE | MONITOR_REMEDIATE-CRITICAL; INVESTIGATE-EVIDENCE_GAP | Low-Very high; INVESTIGATE | Moderate-Very high; INVESTIGATE | Very high; CRITICAL | Very low-High; INVESTIGATE | Low-Critical; INVESTIGATE |
| L02 | Very low-Very high; INVESTIGATE | MONITOR_REMEDIATE-CRITICAL; INVESTIGATE-EVIDENCE_GAP | Low-Very high; INVESTIGATE | Moderate-Very high; INVESTIGATE | Very high; CRITICAL | Very low-High; INVESTIGATE | Low-Critical; INVESTIGATE |
| L06 | Very low-Very high; INVESTIGATE | MONITOR_REMEDIATE-CRITICAL; INVESTIGATE-EVIDENCE_GAP | Very low-Very high; INVESTIGATE | Moderate-Very high; INVESTIGATE | Very high; CRITICAL | Very low-High; INVESTIGATE | Low-Critical; INVESTIGATE |
| L07 | Very low-Very high; INVESTIGATE | LOW-CRITICAL; INVESTIGATE-EVIDENCE_GAP | Very low-Very high; INVESTIGATE | Very low-Very high; INVESTIGATE | Very high; CRITICAL | Very low-High; INVESTIGATE | Low-Critical; INVESTIGATE |
| L10 | Very low-Very high; INVESTIGATE | MONITOR_REMEDIATE-CRITICAL; INVESTIGATE-EVIDENCE_GAP | Very low-Very high; INVESTIGATE | Moderate-Very high; INVESTIGATE | Very high; CRITICAL | Very low-High; INVESTIGATE | Note-Critical; INVESTIGATE |

Fact: in the primary view NHIMG separates L01 and L02 (High-Critical, HIGH) from L06, L07 and L10 (INVESTIGATE); v3 does not separate the five. This follows the coder's credential-type codes and is on provisional codes. No agreement with intent is judged here.

**Superseded 2026-11-27 (telemetry-only scores):** the telemetry-only scores in this folder are superseded by `results/2026-11-27-azure-lab-scoring-q145/` (Q145 re-parse; plus-declared outputs there are byte-identical to these). Seven-model table: `results/2026-11-27-azure-lab-scoring-q145/seven_model_table.md`.
