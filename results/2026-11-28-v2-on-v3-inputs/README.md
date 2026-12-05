# v2 (reference) on the v3 inputs (2026-11-28)

**EXPLORATORY, post hoc. Agreement with two experts on 30 development cards. Not validation.**
Chosen by the researcher after all results, including the expert round, were known (DECISIONS.md 2026-11-28, "v2 (reference)
on the v3 inputs"). Not pre-specified. Verification of model behaviour; no label or expert rating is used to change anything.

## What was run
The Report 5 model (`models.report5`, 18 signals; "v2 (reference)") on the coding-rule-v2 S01-S30 v3 cards
(`docs/nhi-v3-reference/data/scenarios_v3_signals_v2.json`), both arms. Each v3 card is translated with the reverse mapping
already accepted for the lab (F17: v3 D1.2 to D1.2 and D2.4; v3 D3.2 to D3.2 and D3.4; v3 D4.3 dropped; other 15 one to one;
A to assumed normal, S/S0 to scenario-supported, M to missing, NA to not applicable) and partial ranges as F18 (degraded,
nominal at the low end, explicit interval). Code reused: `azure/LabReport5Runner.map` (unchanged, lab outputs untouched).
New code: `experiments/report5protocol/V2RefOnV3Inputs.java` (+ test), `scripts/analysis_v2ref_on_v3_inputs.py`.
No cell lacked a defined mapping. Two decision policies on the same risk range: **own** (Report 5 action; any uncertain
signal gives INVESTIGATE, evidence gap) and **shared** (SPEC_v3 section 5).

## Facts to read first
1. **Arm 1 and Arm 2 are identical for this model.** The arms differ only in v3 D4.3, which the mapping drops. Every number below holds for both arms; only the complete/gap card split (a v3-input property) differs.
2. **Input difference, 29 shared cards** (S02 left out: its own Report 5 data has D5.2 missing). Identical Report 5 inputs before and after: **0 of 29** on status and score; **4 of 29** (S01, S03, S10, S29) on effective value (NA, assumed normal and supported zero all contribute 0 to the MAX). Differing cells: 108 of 522 strict, 66 of 522 effective. Most strict differences are structural: D3.4 (28 of 29 cards) and D2.4 (17) are not applicable in Report 5's own data but copied from D3.2 and D1.2 here (assumed normal or a value); the rest are v3 coding that differs from Report 5's own data (D6.2 13, D1.1 12, D4.1 11, D6.1 10, D1.2 7).
3. S02 is now scored: range Moderate to Very high, INVESTIGATE under both policies (it was unscorable on Report 5's own data).
4. D4.3 rows in the protocol are not tested (status NO, 9 per missing and degraded condition, 14 for incorrect); denominators are 103 / 103 / 183 where the other models have 112 / 112 / 197.

## Summary table (Arm 2 = Arm 1 for v2; v3 as in the existing runs)
| Item | v3 | v2 (reference) on v3 inputs |
|---|---|---|
| Cards resolved to one level (of 30) | 12 | 10 |
| Decisions, shared policy (MON / INV / HIGH / CRIT) | 1 / 13 / 12 / 4 | 1 / 14 / 11 / 4 |
| Decisions, own policy | (v3 has one policy) | 1 / 25 / 3 / 1 |
| Agrees with Report 5 labels, shared policy | 19/30 Arm 2; 20/30 Arm 1 | 20/30 both arms |
| Agrees with Report 5 labels, own policy | - | 12/30 both arms |
| QWK with consensus, lowest end | 0.43 [0.25, 0.62] | 0.46 [0.20, 0.69] |
| QWK, upper end | 0.46 [0.05, 0.67] | 0.46 [-0.03, 0.72] |
| QWK, decision, shared policy | 0.52 [0.30, 0.69] | 0.51 [0.22, 0.74] |
| QWK, decision, own policy (E7 levels) | - | 0.16 [-0.01, 0.36] |
| Lowest end below / equal / above consensus (cards) | 18 / 12 / 0 | 15 / 15 / 0 |
| Consensus inside the model's range (cards of 30) | 26 | 27 |
| v2 minus v3, lowest-end QWK (paired bootstrap, descriptive only) | | +0.03 [-0.12, 0.15] |

For reference, v2 on its own Report 5 data (29 cards, point estimates only, existing unanchored run): QWK 0.71.
Table 1-style protocol rows (Arm 2, all 30 cards, beside the six models and v2 own data): `output/table1_style_side_by_side_arm2_all30.md`.

## Limits
- The mapping copies two v3 signals into two Report 5 signals each (D1.2 to D1.2 and D2.4; D3.2 to D3.2 and D3.4), and loses v3 D4.3. Report 5's structural not-applicable status for D2.4 and D3.4 cannot be reproduced from v3 cells.
- v2's own data and the Report 5 labels were made with this model; label agreement is not independent.
- Agreement with two experts on 30 development cards; the interval is a card-cluster percentile bootstrap (B 10,000, seed 20261125, same resamples as the unanchored analysis, so the v3 rows reproduce exactly). The paired difference carries no Holm correction and no test claim.
- Own-policy decision rows collapse every gap card to INVESTIGATE (the E7 level Moderate), so the own-policy QWK mainly measures how many cards are complete (7 of 30).
- Resamples dropped for an undefined statistic: 91, all in Kendall tau-b of the two nearly constant v2 rows (see `output/facts.json`).
- MSE rows are not computed for v2 on v3 inputs (not requested).
- Expert data: only the per-card consensus column of `results/2026-11-26-unanchored-expert-agreement/output/card_by_card_consensus_and_models.csv`; no raw rating file was opened. Cards two or more apart are not identifiable from anything written here.

## Files
- `java/output/`: `v2ref_baseline_both_arms.csv` (range, both policies, label match), `v2ref_translated_cells.csv`, `v2ref_report5_protocol_rows.csv`, `v2ref_report5_protocol_rates.csv` (with card-cluster intervals), `input_difference_*`.
- `output/`: `agreement_with_consensus_v2ref_and_v3.csv`, `paired_difference_v2ref_minus_v3.csv`, `counts_below_equal_above_in_range.csv`, `label_agreement_report5_labels.csv`, `table1_style_side_by_side_arm2_all30.{csv,md}`, `own_data_vs_v3_input_output_level.csv`, `crosscheck_independent_python.txt`, `facts.json`.
- `run.json`: configuration, commands, commit, hashes. `scripts/`: the analysis script.
