# Figures that differ between the 10-card run and the 11-card run (S23 added), copied by script from saved outputs

'Before' = results/2026-12-05-behavior-recode-10cards, 'After' = this folder.

### A. Items computed by `scripts/paper_numbers.py` (changed only)

| Group | Item | Before | After |
|---|---|---|---|
| Table IV inputs | Arm 2 provenance counts (A S S0 M R NA) | A 301 S 100 S0 12 M 90 R 4 NA 3 | A 298 S 100 S0 12 M 93 R 4 NA 3 |
| Table IV inputs | Arm 1 provenance counts | A 318 S 100 S0 12 M 73 R 4 NA 3 | A 315 S 100 S0 12 M 76 R 4 NA 3 |
| Baseline (V-A) | worst case Arm 2 | decisions {'CRITICAL': 20, 'HIGH': 8, 'INVESTIGATE': 1, 'MONITOR_REMEDIATE': 1} | decisions {'CRITICAL': 21, 'HIGH': 7, 'INVESTIGATE': 1, 'MONITOR_REMEDIATE': 1} |
| Table IX/XII decision changed | v3 Assumed normal to missing, one at a time: T, changed, up, down | 301 tests, 12 changed (4.0%), up 12, down 0 | 298 tests, 12 changed (4.0%), up 12, down 0 |
| Table IX/XII decision changed | v2 Assumed normal to missing, one at a time: T, changed, up, down | 301 tests, 72 changed (23.9%), up 72, down 0 | 298 tests, 72 changed (24.2%), up 72, down 0 |
| Table IX/XII decision changed | weighted-average Wrong value: T, changed, up, down | 197 tests, 23 changed (11.7%), up 11, down 12 | 197 tests, 19 changed (9.6%), up 11, down 8 |
| Table IX/XII decision changed | weighted-average Assumed normal to missing, one at a time: T, changed, up, down | 301 tests, 26 changed (8.6%), up 26, down 0 | 298 tests, 26 changed (8.7%), up 26, down 0 |
| Table IX/XII decision changed | B3-worst-case Missing: T, changed, up, down | 112 tests, 30 changed (26.8%), up 30, down 0 | 112 tests, 26 changed (23.2%), up 26, down 0 |
| Table IX/XII decision changed | B3-worst-case Wrong value: T, changed, up, down | 197 tests, 23 changed (11.7%), up 11, down 12 | 197 tests, 21 changed (10.7%), up 9, down 12 |
| Table IX/XII decision changed | B3-worst-case Assumed normal to missing, one at a time: T, changed, up, down | 301 tests, 51 changed (16.9%), up 51, down 0 | 298 tests, 41 changed (13.8%), up 41, down 0 |
| Table IX/XII decision changed | B3-worst-case Assumed normal to missing, all at once: T, changed, up, down | 30 tests, 5 changed (16.7%), up 5, down 0 | 30 tests, 4 changed (13.3%), up 4, down 0 |
| Table X moves | B3-worst-case Missing main moves | {'HIGH>CRITICAL': 21, 'INVESTIGATE>HIGH': 6, 'MONITOR_REMEDIATE>HIGH': 3}; S17 0 | {'HIGH>CRITICAL': 17, 'INVESTIGATE>HIGH': 6, 'MONITOR_REMEDIATE>HIGH': 3}; S17 0 |
| MSE (Arm 2) | B3-worst-case exact-category assumption-inclusive | eligible 30, solved 10, mean size 8.10, range 2-15 | eligible 30, solved 9, mean size 7.44, range 2-15 |
| v2 (ref) on v3 inputs: assumed normal to missing | shared Arm 2 F3a | tests 301, upperRaised 22 (7.3%), gapOpened 22 (7.3%), decisionChanged 9 (3.0%) | tests 298, upperRaised 22 (7.4%), gapOpened 22 (7.4%), decisionChanged 9 (3.0%) |
| v2 (ref) on v3 inputs: assumed normal to missing | native Arm 2 F3a | tests 301, upperRaised 22 (7.3%), gapOpened 53 (17.6%), decisionChanged 40 (13.3%) | tests 298, upperRaised 22 (7.4%), gapOpened 53 (17.8%), decisionChanged 40 (13.4%) |
| Expert agreement (unanchored) | v3 upper end | QWK 0.50 [0.11 to 0.71]; exact 0.50 [0.33 to 0.67]; under 0.07 [0.00 to 0.17]; over 0.43 [0.27 to 0.60]; tau-b 0.45 [0.13 to 0.69] | QWK 0.49 [0.08 to 0.69]; exact 0.47 [0.30 to 0.63]; under 0.07 [0.00 to 0.17]; over 0.47 [0.30 to 0.63]; tau-b 0.43 [0.09 to 0.67] |
| Expert agreement (unanchored) | v1 upper end | QWK 0.18 [-0.00 to 0.35]; exact 0.07 [0.00 to 0.17]; under 0.87 [0.73 to 0.97]; over 0.07 [0.00 to 0.17]; tau-b 0.31 [-0.04 to 0.61] | QWK 0.18 [-0.01 to 0.36]; exact 0.10 [0.00 to 0.23]; under 0.83 [0.70 to 0.97]; over 0.07 [0.00 to 0.17]; tau-b 0.29 [-0.06 to 0.59] |
| Expert agreement (unanchored) | Equal-weight average upper end | QWK 0.10 [0.02 to 0.19]; exact 0.00 [0.00 to 0.00]; under 1.00 [1.00 to 1.00]; over 0.00 [0.00 to 0.00]; tau-b 0.45 [0.11 to 0.72] | QWK 0.10 [0.01 to 0.20]; exact 0.00 [0.00 to 0.00]; under 1.00 [1.00 to 1.00]; over 0.00 [0.00 to 0.00]; tau-b 0.41 [0.06 to 0.69] |
| Expert agreement (unanchored) | Worst case lowest end | QWK 0.50 [0.11 to 0.71]; exact 0.50 [0.33 to 0.67]; under 0.07 [0.00 to 0.17]; over 0.43 [0.27 to 0.60]; tau-b 0.45 [0.13 to 0.69] | QWK 0.49 [0.08 to 0.69]; exact 0.47 [0.30 to 0.63]; under 0.07 [0.00 to 0.17]; over 0.47 [0.30 to 0.63]; tau-b 0.43 [0.09 to 0.67] |
| Expert agreement (unanchored) | Worst case upper end | QWK 0.50 [0.11 to 0.71]; exact 0.50 [0.33 to 0.67]; under 0.07 [0.00 to 0.17]; over 0.43 [0.27 to 0.60]; tau-b 0.45 [0.13 to 0.69] | QWK 0.49 [0.08 to 0.69]; exact 0.47 [0.30 to 0.63]; under 0.07 [0.00 to 0.17]; over 0.47 [0.30 to 0.63]; tau-b 0.43 [0.09 to 0.67] |
| Expert agreement (unanchored) | v3 Arm 1 (side check) upper end | QWK 0.57 [0.11 to 0.79]; exact 0.53 [0.37 to 0.70]; under 0.07 [0.00 to 0.17]; over 0.40 [0.23 to 0.57]; tau-b 0.46 [0.13 to 0.71] | QWK 0.55 [0.09 to 0.78]; exact 0.50 [0.33 to 0.67]; under 0.07 [0.00 to 0.17]; over 0.43 [0.27 to 0.60]; tau-b 0.44 [0.09 to 0.69] |
| Expert agreement (unanchored) | C2 v3 minus Worst case | C2, v3 minus Worst case, -0.08 [-0.28 to 0.27], 0.6500, 0.6500, no, No evidence that v3 agrees better with the two experts than this model (tentative: alpha below 0.800); this model is above v3 on the point estimate and is reported prominently with the same test, agreement with two experts; development cards; exploratory; not validation | C2, v3 minus Worst case, -0.06 [-0.26 to 0.29], 0.7392, 0.7392, no, No evidence that v3 agrees better with the two experts than this model (tentative: alpha below 0.800); this model is above v3 on the point estimate and is reported prominently with the same test, agreement with two experts; development cards; exploratory; not validation |
| Incident-pattern floor check | summary_by_model.csv rows (model, misses of 22, ...) | v3,9,0,7,0,3,0,5,2; NHIMG-based,11,0,10,0,5,0,8,3; v1,22,15,19,12,7,4,8,8; Equal-weight average,22,22,19,19,7,7,8,8; Privilege only,15,5,12,2,6,0,7,2; Worst case,0,0,0,0,0,0,2,2; expert consensus (reference, cards below High),2,n/a,2,n/a,0,n/a,2,n/a | v3,9,0,7,0,3,0,5,2; NHIMG-based,11,0,10,0,5,0,8,3; v1,22,14,19,11,7,3,8,8; Equal-weight average,22,22,19,19,7,7,8,8; Privilege only,15,5,12,2,6,0,7,2; Worst case,0,0,0,0,0,0,2,2; expert consensus (reference, cards below High),2,n/a,2,n/a,0,n/a,2,n/a |

### B. Table IX style (six models plus v2), rows with a change (columns: v3 / NHIMG-based / v1 / Equal-weight / Privilege only / Worst case / v2 (reference, own data) / v2 on v3 inputs, own policy / v2 on v3 inputs, shared policy)

- **Missing, decision changed (up, down)**: Worst case: 27% (30/112) (30, 0) to 23% (26/112) (26, 0)
- **Incorrect, category changed**: Worst case: 12% (23/197) to 11% (21/197)
- **of which unnecessary escalation (over-reporting)**: Worst case: 11% (11/98) to 9% (9/98)
- **Incorrect, decision changed (up, down)**: Equal-weight: 12% (23/197) (11, 12) to 10% (19/197) (11, 8); Worst case: 12% (23/197) (11, 12) to 11% (21/197) (9, 12)

### C. Counts below / equal / above the consensus and consensus inside the model range (counts_below_equal_above_in_range.csv)

- **v1**: consensus_within_model_range: 4 to 5
- **Worst case**: lowest_end_equal: 15 to 14; lowest_end_above_consensus: 13 to 14; consensus_within_model_range: 15 to 14

All rows of the new file:

- v3: below 18, equal 12, above 0, consensus inside range 28 of 30
- Guide-based: below 23, equal 6, above 1, consensus inside range 26 of 30
- v1: below 30, equal 0, above 0, consensus inside range 5 of 30
- Equal-weight average: below 30, equal 0, above 0, consensus inside range 0 of 30
- Privilege only: below 26, equal 2, above 2, consensus inside range 19 of 30
- Worst case: below 2, equal 14, above 14, consensus inside range 14 of 30
- v2 (reference) on v3 inputs, risk range: below 15, equal 15, above 0, consensus inside range 29 of 30
- v2 (reference) on v3 inputs, decision shared policy: below 15, equal 15, above 0, consensus inside range 15 of 30
- v2 (reference) on v3 inputs, decision own policy (E7): below 23, equal 7, above 0, consensus inside range 7 of 30
- v2 (reference), own Report 5 data (29 cards, S02 not evaluable): below 8, equal 19, above 2, consensus inside range 19 of 29

### D. Agreement with the consensus (primary_and_secondary_by_model.csv), changed rows

- **Worst case | lowest end**: qwk_with_consensus: 0.50 [0.11 to 0.71] to 0.49 [0.08 to 0.69]; gwet_ac2: 0.92 [0.86 to 0.96] to 0.91 [0.86 to 0.95]; exact_agreement: 0.50 [0.33 to 0.67] to 0.47 [0.30 to 0.63]; model_above_consensus_(over_triage): 0.43 [0.27 to 0.60] to 0.47 [0.30 to 0.63]; kendall_tau_b: 0.45 [0.13 to 0.69] to 0.43 [0.09 to 0.67]
- **v3 | upper end**: qwk_with_consensus: 0.50 [0.11 to 0.71] to 0.49 [0.08 to 0.69]; gwet_ac2: 0.92 [0.86 to 0.96] to 0.91 [0.86 to 0.95]; exact_agreement: 0.50 [0.33 to 0.67] to 0.47 [0.30 to 0.63]; model_above_consensus_(over_triage): 0.43 [0.27 to 0.60] to 0.47 [0.30 to 0.63]; kendall_tau_b: 0.45 [0.13 to 0.69] to 0.43 [0.09 to 0.67]
- **v1 | upper end**: qwk_with_consensus: 0.18 [-0.00 to 0.35] to 0.18 [-0.01 to 0.36]; gwet_ac2: 0.43 [0.21 to 0.65] to 0.44 [0.22 to 0.66]; exact_agreement: 0.07 [0.00 to 0.17] to 0.10 [0.00 to 0.23]; model_below_consensus_(under_triage): 0.87 [0.73 to 0.97] to 0.83 [0.70 to 0.97]; kendall_tau_b: 0.31 [-0.04 to 0.61] to 0.29 [-0.06 to 0.59]
- **Equal-weight average | upper end**: qwk_with_consensus: 0.10 [0.02 to 0.19] to 0.10 [0.01 to 0.20]; gwet_ac2: 0.13 [-0.04 to 0.35] to 0.14 [-0.04 to 0.37]; kendall_tau_b: 0.45 [0.11 to 0.72] to 0.41 [0.06 to 0.69]
- **Worst case | upper end**: qwk_with_consensus: 0.50 [0.11 to 0.71] to 0.49 [0.08 to 0.69]; gwet_ac2: 0.92 [0.86 to 0.96] to 0.91 [0.86 to 0.95]; exact_agreement: 0.50 [0.33 to 0.67] to 0.47 [0.30 to 0.63]; model_above_consensus_(over_triage): 0.43 [0.27 to 0.60] to 0.47 [0.30 to 0.63]; kendall_tau_b: 0.45 [0.13 to 0.69] to 0.43 [0.09 to 0.67]
- **v3 Arm 1 (side check) | upper end**: qwk_with_consensus: 0.57 [0.11 to 0.79] to 0.55 [0.09 to 0.78]; exact_agreement: 0.53 [0.37 to 0.70] to 0.50 [0.33 to 0.67]; model_above_consensus_(over_triage): 0.40 [0.23 to 0.57] to 0.43 [0.27 to 0.60]; kendall_tau_b: 0.46 [0.13 to 0.71] to 0.44 [0.09 to 0.69]

### E. Confirmatory contrasts (confirmatory_C2.csv), changed rows

- **v3 minus Worst case**: estimate_[95%_CI]: -0.08 [-0.28 to 0.27] to -0.06 [-0.26 to 0.29]; bootstrap_p_two_sided: 0.6500 to 0.7392; holm_adjusted_p_(5_comparisons): 0.6500 to 0.7392

### F. Minimum sufficient evidence, coverage run (mse_counts.csv), changed rows

- **B3-worst-case | arm2 | exact-category | evidence-only**: trivial: 20 to 21; notAchievable: 5 to 4; notAchievableIds: S01 S13 S23 S26 S29 to S01 S13 S26 S29
- **B3-worst-case | arm2 | exact-category | assumption-inclusive**: trivial: 20 to 21; solved: 10 to 9; minSizeMedian: 8 to 2

### G. Incident-pattern floor check (summary_by_model.csv), changed rows

- **v1**: upper end also below High tag22 (primary) (n/22): 15 to 14; upper end also below High main19 (secondary) (n/19): 12 to 11; upper end also below High strict7 (secondary) (n/7): 4 to 3

### I. Assumed normal to missing (Table XII), perturbation_summary.csv, all units, Arm 2

- **v3 F3a**: tests 301, decisions changed 12, up 12, gap opened 33, upper changed 51  =>  tests 298, decisions changed 12, up 12, gap opened 33, upper changed 41
- **v3 F3b**: tests 30, decisions changed 1, up 1, gap opened 3, upper changed 5  =>  tests 30, decisions changed 1, up 1, gap opened 3, upper changed 4
- **weighted-average F3a**: tests 301, decisions changed 26, up 26, gap opened 26, upper changed 79  =>  tests 298, decisions changed 26, up 26, gap opened 26, upper changed 69
- **weighted-average F3b**: tests 30, decisions changed 11, up 11, gap opened 11, upper changed 30
- **v2 F3a**: tests 301, decisions changed 72, up 72, gap opened 78, upper changed 154  =>  tests 298, decisions changed 72, up 72, gap opened 78, upper changed 151
- **v2 F3b**: tests 30, decisions changed 9, up 9, gap opened 10, upper changed 27
- **v2-X2-sensitivity F3a**: tests 301, decisions changed 59, up 59, gap opened 62, upper changed 188  =>  tests 298, decisions changed 59, up 59, gap opened 62, upper changed 185
- **v2-X2-sensitivity F3b**: tests 30, decisions changed 7, up 7, gap opened 8, upper changed 29
- **v2-Dc-native-policy F3a**: tests 301, decisions changed 72, up 72, gap opened 78, upper changed 154  =>  tests 298, decisions changed 72, up 72, gap opened 78, upper changed 151
- **v2-Dc-native-policy F3b**: tests 30, decisions changed 9, up 9, gap opened 10, upper changed 27
- **B1-privilege-only F3a**: tests 27, decisions changed 3, up 3, gap opened 8, upper changed 8
- **B1-privilege-only F3b**: tests 26, decisions changed 3, up 3, gap opened 8, upper changed 8
- **B3-worst-case F3a**: tests 301, decisions changed 51, up 51, gap opened NA, upper changed 51  =>  tests 298, decisions changed 41, up 41, gap opened NA, upper changed 41
- **B3-worst-case F3b**: tests 30, decisions changed 5, up 5, gap opened NA, upper changed 5  =>  tests 30, decisions changed 4, up 4, gap opened NA, upper changed 4

### H. Exact category from evidence alone, (solved + trivial) / eligible, from mse_counts.csv (evidence-only, Arm 2)

- **v3**: 7/10 to 7/10
- **weighted-average**: 0/11 to 0/11
- **v2**: 0/10 to 0/10
- **B1-privilege-only**: 4/12 to 4/12
- **B3-worst-case**: 25/30 to 26/30  (changed)
