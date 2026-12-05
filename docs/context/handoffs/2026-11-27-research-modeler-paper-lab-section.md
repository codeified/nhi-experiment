# Handoff: research-modeler, Azure lab section of the paper (2026-11-27)

## What was done
Writing only, in `docs/research/paper-draft.md` (untracked, not committed). The lab is written as one short practical
illustration. The title ("six risk models") is unchanged, and the seven-model run is described as an amendment.
- Section 2.7: rewritten as the method actually used. "In progress" and "proposed" are gone. About 360 words of body
  text (380 with heading and source line; old section 438).
- Section 2.8: new item 6, lab deviations after the export (97 words).
- Results header: one cross-reference to section 3.11.
- New section 3.11 "Azure lab (illustration; verification only)": 544 words of text including heading, sources and
  caption, plus Table 7 (seven models, primary view, plus a pre-export prediction row).
- Section 4: one paragraph "The Azure lab" [opinion], 4 sentences (129 words).
- Section 5: one bullet "Azure lab", 4 sentences (78 words).
- Abstract: one sentence added and the closing sentence shortened. Net +17 words (353 to 370).
- Paper total: 13,515 to 14,509 words (wc).
- Pre-edit copy: `/private/tmp/claude-501/-Users-vinit-khera-nhi-experiment/e2ae0ff8-8a59-4903-903d-a2dec1173bbe/scratchpad/paper-draft.pre-lab.md`,
  SHA-256 `7f242129592309478b266da8fbb6b464780ca01884c622f9fd7aecea15ffe5bd` (the scratchpad may be cleared; the
  file is untracked, so git has no copy).

## Every number and its source
Abbreviations: Q = `results/2026-11-27-azure-lab-scoring-q145/`; S = `results/2026-11-27-azure-lab-scoring/`;
X = `results/2026-11-27-azure-lab-extraction-q145/`; I = `results/2026-11-25-azure-lab-intent-predictions/`.

| Number or fact in the paper | Source |
|---|---|
| Cut-off 2026-11-25T18:01:14Z; 30-day window; lab-rules-1.0 | X `run_manifest.json` (cutoff_utc, window_days, rule_set) |
| Catalog query about 6 hours after the cut-off; no grant changes in between | DECISIONS 2026-11-27 (catalog-check timing fact; researcher confirmation of the wording) |
| Coverage over allow-listed identities only | DECISIONS 2026-11-27 (export coverage queries) |
| Replays DG1 to DG9 and what each removes (7-day window, 20-minute delay, directory and ARM configuration, DG9 = telemetry only) | X `run_manifest.json` views |
| Commit 39c82ed | DECISIONS 2026-11-27 (local commit fact) |
| Reverse mapping (D1.2 to D1.2 and D2.4; D3.2 to D3.2 and D3.4; D4.3 dropped); DG7 degraded intervals | Q `v2-report5/mapping_table_applied.txt`; Q `README.md`; DECISIONS 2026-11-27 |
| Five pre-registered signal models = v3, v1 ("v2"), equal-weight, privilege only, worst case | `LabModelRunner.MODELS` (read only); DECISIONS 2026-11-27 correction; paper section 2.3 |
| 85 cells; after the rule 18 S, 23 S0, 44 M, 0 R; telemetry only 4 S, 19 S0, 62 M | counted from Q `telemetry_plus_declared/card_cells.csv` and Q `telemetry_only/card_cells.csv` (prov column; read-only `python3 -I` count). Before the rule: X manifest BASE M 16, R 2, S 44, S0 23, 28 not scored |
| 28 observed but no scoring rule (6, 6, 6, 5, 5) | Q `telemetry_plus_declared/ruling_coded_m_cells.csv` (28 rows); S `README.md` |
| 10 behaviour cells (D3.1, D3.2 on all five): history shorter than baseline | X `extraction_cells.csv` BASE reasons; Q card_cells (M without ruling note) |
| 2 workload binding (L01, L02 D2.1): no native binding, none declared | X `extraction_cells.csv` reason |
| 2 network location (L07, L10 D3.3): IP empty on all rows | X `extraction_cells.csv` reason |
| 2 leakage (L01, L02 D5.2): no leaked-credential feed | X `extraction_cells.csv` reason |
| Storage 0 rows; database audit latest 50 hours before the cut-off | X `run_manifest.json` log_coverage STG, SQL |
| Table 7, every cell (six signal models) | Q `seven_model_table.md` (primary view); Q `telemetry_plus_declared/lab_predictions.csv`; Q `v1/`, Q `v2-report5/` |
| Table 7 NHIMG-based column | S `nhimg/nhimg_predictions_telemetry_plus_declared.csv` |
| Pre-export prediction row (v3 High HIGH; v1 "v2" Low MONITOR_REMEDIATE; equal-weight Low MONITOR_REMEDIATE; privilege only Moderate INVESTIGATE; worst case High HIGH) | I `lab_predictions.csv` (Arm 2) |
| Evidence gap on every card except privilege only and worst case | Q `telemetry_plus_declared/lab_predictions.csv` (evidence_gap column); S nhimg CSV; v2 unresolved |
| NHIMG sensitivity: read reach U and sensitivity 5 drop L01 and L02 to INVESTIGATE; criticality 8 raises L06 to HIGH | S `nhimg/nhimg_sensitivity_exploratory.csv`; S `nhimg/README.md` |
| NHIMG separation from credential type (static secret vs managed identity) | S `nhimg/README.md` |
| Telemetry only: all INVESTIGATE except worst case CRITICAL; v2 unresolved | Q `seven_model_table.md` (telemetry only) |
| DG1 to DG6 no change; DG7 v1 3 cards, equal-weight 5, privilege only 5, no decision change; DG8 v3 HIGH to INVESTIGATE on all five, v1/equal-weight/privilege only widen on five, v2 range on three; worst case never changes; NHIMG not replayed | Q `replay_level_changes.csv` ("v2" rows = v1), Q `v1/v1_replay_level_changes.csv`, Q `v2-report5/v2_report5_replay_level_changes.csv`, Q `README.md` (DG7 v2 no change) |
| No owner record for NHI01, NHI02; NHI06 no owner tag; NHI02 holds certificate and secret, signs in with secret; NHI01 2 active secrets, max lifetime 180 days | X `extraction_cells.csv` BASE raw for D2.2, D1.1, D1.2 |
| Register: NHI01 secret "treated as permanent"; owners for NHI01, NHI02, NHI06; NHI02 certificate | `docs/research/azure-lab-register.md` lines 18 and 52; DECISIONS 2026-11-22 |
| Abstract "44 of 85" | as the 85-cell row above |

No number was taken from memory. No number could not be sourced.

## Discrepancy found (needs the researcher)
The brief and the 2026-11-27 seven-model ruling say v1 and the NHIMG-based model were added. The record says
otherwise. The five pre-registered signal models were v3, v1, equal-weight, privilege only and worst case:
- the runner's `MODELS` list is `v3, v2, weighted-average, privilege-only, worst-case`, and "v2" there is v1 (DECISIONS
  correction);
- the 2026-11-25 pre-export predictions contain v1 rows under the "v2" label.

So the models added after the export are the NHIMG-based model and v2 (reference). The paper says this, and notes
that v1's pre-export rows are filed as "v2". Raised as Q149.

## Files changed
- `docs/research/paper-draft.md` (sections listed above)
- `docs/context/STATE.md` (Research: update 2026-11-27)
- `docs/context/OPEN_QUESTIONS.md` (Q149, Q150)
- this handoff

## Decisions proposed
None. No new P-NNN entry. Q149 is a wording and record question.

## Sources added
None. Only repository results and records were used, and no external source was cited.

## Not opened
`~/nhi-lab-*`, `scripts/azure-export/local/*`, `results/*/local-review/`.

## Next agent should
- independent-critic: check section 3.11 and Table 7 against the sources above. Check that the 44-of-85 breakdown is
  stated correctly, and that the discussion sentence "partly limits separation" is tagged as opinion.
- Researcher: answer Q149 and Q150. Confirm that the abstract sentence should stay.

## Open questions
Q149 (which models the amendment added), Q150 (appendix A.6 title and rows; section 2.2 "will use" wording).
