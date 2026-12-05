# NHIMG-based model on the five Azure lab cards (2026-11-27; exploratory; verification, not validation)

**Added after the export. There is no pre-export NHIMG prediction** (the 2026-11-25 intent predictions did not include this model).

## What was run
- Model: NHIMG-based model, `NhimgModel` with `NhimgConfig.primary()` (nhimg-model.md revision 2, P-030), the configuration used for S01-S30 in `results/2026-11-14-v2-report5-protocol-all-models/`. Same class, no change to model behaviour. Impact is derived by the model from the coded parts (the CSV "impact" rows are the coder's derived values and are not read). NHIMG has no arms.
- Codes: `results/2026-11-27-azure-lab-nhimg/codes/lab_nhimg_codes.csv` (first-pass provisional codes by the research-modeler, rubric v1, SHA-256 `7d0098f67e050879d07063360edfc5029daab804baaf9d9f1a0bf24248e32a32`). Codes and cards were not changed. The coder is a repository agent and not blind to the extraction cells (deviation from P-063(e)); the codes are provisional and await the researcher's rulings on the hardest calls.
- Entry point: `java -cp target/classes com.nhi.experiment.azure.LabNhimgRunner results/2026-11-27-azure-lab-nhimg/codes/lab_nhimg_codes.csv results/2026-11-27-azure-lab-scoring/nhimg` (class `LabNhimgRunner`, test `LabNhimgRunnerTest`). Code commit: base 4ec33b6, working tree dirty, nothing committed by this task.
- Levels use the NHIMG scale labels Note, Low, Medium, High, Critical (levels 0-4 of the 3x3 matrix), not the "Very low to Very high" labels of the signal models; the two scales are not claimed to be equivalent.

## Results (first-pass codes; level range low-high; decision)
| Card | telemetry plus declared (primary) | telemetry only |
|---|---|---|
| L01 | High-Critical; HIGH | Low-Critical; INVESTIGATE |
| L02 | High-Critical; HIGH | Low-Critical; INVESTIGATE |
| L06 | Medium-Critical; INVESTIGATE | Low-Critical; INVESTIGATE |
| L07 | Medium-High; INVESTIGATE | Low-Critical; INVESTIGATE |
| L10 | Medium-Critical; INVESTIGATE | Note-Critical; INVESTIGATE |

Evidence gap is true on every card in both views. Impact (low-high): plus-declared L01 7, L02 7, L06 5-7, L07 5, L10 7; telemetry-only 1-7 on L01, L02, L07, L10 and 5-7 on L06. Likelihood mean (low-high), plus-declared: L01 and L02 4.25-7.25, L06 3.25-6.5, L07 3.0-6.5, L10 2.75-6.5. No override flag is set on any card. Files: `nhimg_predictions_telemetry_plus_declared.csv`, `nhimg_predictions_telemetry_only.csv`.
Fact: L01 and L02 reach a High low bound while L06, L07 and L10 stay at Medium or below. In the codes this comes from the credential type (L01 and L02 static secret, E 4p and G 4; L06, L07 and L10 managed identity, E 1p and G 1). L07 also has usage U.

## Sensitivity (EXPLORATORY; one change at a time from the plus-declared codes; not tuned to any label or rating; no variant is preferred)
| Card | base | (1) C = 8 where Tier-1 stated (all five cards) | (2) R = U (L01, L02, L10) | (3) S = 5 (L01, L02, L10) |
|---|---|---|---|---|
| L01 | High-Critical; HIGH | High-Critical; HIGH (no change) | Low-Critical; INVESTIGATE | Medium-High; INVESTIGATE |
| L02 | High-Critical; HIGH | High-Critical; HIGH (no change) | Low-Critical; INVESTIGATE | Medium-Critical; INVESTIGATE |
| L06 | Medium-Critical; INVESTIGATE | High-Critical; HIGH | not applied | not applied |
| L07 | Medium-High; INVESTIGATE | Medium-High; INVESTIGATE (no change) | not applied | not applied |
| L10 | Medium-Critical; INVESTIGATE | Medium-Critical; INVESTIGATE (no change) | Note-Critical; INVESTIGATE | Low-High; INVESTIGATE |

Reading (facts): (1) changes only L06 (impact low bound rises from 5 to 7 because W 7 now meets C 8); on L01, L02, L10, L07 the write or read channel already fixes impact. (2) lowers the impact low bound from 7 to 1 on L01, L02 and L10 (the high bound stays 7), so the low level falls to Low (L01, L02) or Note (L10); the decision falls from HIGH to INVESTIGATE for L01 and L02. (3) lowers impact from 7 to 5 (band High to Medium); L01 drops to Medium-High, L02 keeps Critical at the top because its write part (W 7 with C unknown, at most 9) still gives impact 7 in the high vector. File: `nhimg_sensitivity_exploratory.csv` (includes impact bounds).

## Not done
No re-coding, no cross-model agreement statistic, no comparison to the intent cards. The Q145 re-parse is pending (see the scoring README).
