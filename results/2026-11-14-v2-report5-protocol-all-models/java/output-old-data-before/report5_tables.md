# Report 5 protocol on six models. Added after cross-model outputs existed; exploratory. Reported beside the common protocol, which it does not replace.

Inputs: `docs/nhi-v3-reference/data/scenarios_v3_signals.json`, `src/main/resources/threemodel/nhimg_card_codes_first_pass.json`. Complete cards Arm 1: S01 S03 S06 S10 S12 S13 S14 S16 S17 S18 S24 S25 S28 S30 (14); Arm 2: S06 S10 S12 S13 S14 S16 S17 S28 S30 (9). Gap card = any missing or partial-range input in the arm.

Configurations: v3 = matrix=tailored cap=75 floor=on bound=on; guide-based = primary (first-pass AI codes), flag rule (Q38), shift rule q67; v2 = v2 crosswalk=X1 policy=SHARED(D-a); weighted-average = B2 equal-dimension weights; privilege-only = B1 MAX(D4.1,D4.2,D4.3)/25; worst-case = B3 (v3 high vector).

Cell format: k/n (rate) [95% card-cluster bootstrap interval, B = 10,000, seed 20261114, only with at least 8 cards]; decision rows add (up, down). Only tested (T) rows enter rates.

## Arm 1 (primary), card set: all

| Measure | Report 5 model (reference, own data) | v3 | guide-based | v2 | weighted-average | privilege-only | worst-case |
|---|---|---|---|---|---|---|---|
| card set | 29 (29 of 30 (S02 out)) | 30 (complete 14 / gap 16) | 30 (complete 14 / gap 16; guide-based split by the signal-model inputs of this arm) | 30 (complete 14 / gap 16) | 30 (complete 14 / gap 16) | 30 (complete 14 / gap 16) | 30 (complete 14 / gap 16) |
| baseline: resolved (low level = high level) | 29/29 (100.0%) | 16/30 (53.3%) | 3/30 (10.0%) | 17/30 (56.7%) | 17/30 (56.7%) | 22/30 (73.3%) | 30/30 (100.0%) |
| baseline: v3 equals expected outputs |  | 30/30 (100.0%) | - | - | - | - | - |
| Missing: category-sensitive | 94/130 (72.3%) | 84/114 (73.7%) [62.1%, 84.3%] | 98/106 (92.5%) | 77/114 (67.5%) [55.0%, 81.4%] | 59/114 (51.7%) [37.1%, 68.5%] | 30/33 (90.9%) [81.1%, 100.0%] | not applicable |
| of which the baseline was already a range (sensitive by construction) (sub-row) |  | 37/114 | 92/106 | 33/114 | 32/114 | 2/33 | - |
| Missing: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 35/114 (30.7%) [18.1%, 43.4%] (7 up, 28 down) | 24/106 (22.6%) (3 up, 21 down) | 40/114 (35.1%) [22.9%, 47.8%] (40 up, 0 down) | 27/114 (23.7%) [12.3%, 36.4%] (27 up, 0 down) | 13/33 (39.4%) [20.0%, 58.8%] (8 up, 5 down) | 29/114 (25.4%) [11.5%, 40.2%] (29 up, 0 down) |
| Missing: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 81 (NO 81; DG 0) | 0 (NO 0; DG 0) |
| Degraded: category-sensitive | 51/130 (39.2%) | 66/114 (57.9%) [45.2%, 72.4%] | 98/109 (89.9%) | 47/114 (41.2%) [25.8%, 60.6%] | 45/114 (39.5%) [24.0%, 58.1%] | 27/33 (81.8%) [70.6%, 93.3%] | not applicable |
| Degraded: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 24/114 (21.1%) [11.5%, 31.3%] (2 up, 22 down) | 12/109 (11.0%) (0 up, 12 down) | 14/114 (12.3%) [4.1%, 22.8%] (14 up, 0 down) | 13/114 (11.4%) [1.0%, 24.1%] (13 up, 0 down) | 11/33 (33.3%) [17.2%, 50.0%] (6 up, 5 down) | 0/12 (0.0%) (0 up, 0 down) |
| Degraded: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 81 (NO 81; DG 0) | 102 (NO 0; DG 102) |
| Incorrect: category changed | 51/235 (21.7%) | 44/199 (22.1%) [17.1%, 27.2%] | 31/167 (18.6%) | 18/199 (9.0%) [4.0%, 15.4%] | 16/199 (8.0%) [2.1%, 15.2%] | 36/60 (60.0%) [52.2%, 69.8%] | 44/199 (22.1%) [16.7%, 27.9%] |
| of which under-reporting: false reassurance (sub-row) | 27/117 (23.1%) | 30/99 (30.3%) [19.8%, 41.3%] | 22/93 (23.7%) | 8/99 (8.1%) [1.0%, 17.8%] | 7/99 (7.1%) [0.0%, 18.3%] | 12/30 (40.0%) [23.5%, 60.7%] | 35/99 (35.4%) [25.0%, 45.9%] |
| of which over-reporting: unnecessary escalation (sub-row) | 24/118 (20.3%) | 14/100 (14.0%) [7.1%, 22.1%] | 9/74 (12.2%) | 10/100 (10.0%) [2.8%, 19.8%] | 9/100 (9.0%) [1.0%, 21.1%] | 24/30 (80.0%) [65.5%, 93.1%] | 9/100 (9.0%) [2.8%, 16.5%] |
| opposite-direction shifts (review) (sub-row) | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| point baseline became a range (listed) (sub-row) |  | 2 (S26 D4.2 -25; S27 D6.1 -25) | 2 (S06 W -2; S06 C -2) | 8 (S04 D1.3 +25; S04 D6.1 +25; S11 D3.1 -25; S11 D6.1 -25; S11 D6.2 -25; S26 D4.2 -25; S26 D6.1 -25; S26 D6.2 -25) | 3 (S26 D4.2 -25; S26 D6.1 -25; S26 D6.2 -25) | 0 | 0 |
| Incorrect: decision changed (up, down) | 51/235 (21.7%) (24 up, 27 down) | 36/199 (18.1%) [12.7%, 23.4%] (8 up, 28 down) | 16/167 (9.6%) (4 up, 12 down) | 18/199 (9.0%) [4.1%, 15.3%] (13 up, 5 down) | 19/199 (9.6%) [3.1%, 16.9%] (9 up, 10 down) | 34/60 (56.7%) [48.3%, 66.1%] (23 up, 11 down) | 44/199 (22.1%) [16.7%, 27.9%] (9 up, 35 down) |
| Incorrect: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 51 (NO 0; DG 0; skipped (full 2-point step does not fit, Q67) 51) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 139 (NO 139; DG 0) | 0 (NO 0; DG 0) |
| MSE priority floor, evidence only | 29/29; mean 1.90 | 16/16; mean 2.3125 | 3/3; mean 1.3333 | 17/17; mean 2.1765 | 17/17; mean 2.2941 | 22/22; mean 0.8182 | 30/30; mean 0 |
| MSE exact category, evidence only | 14/29; mean 2.50 | 7/16; mean 3.1429 | 3/3; mean 2.3333 | 0/17; mean n/a | 0/17; mean n/a | 4/22; mean 1.25 | 17/30; mean 0.4706 |

## Arm 1 (primary), card set: complete

| Measure | Report 5 model (reference, own data) | v3 | guide-based | v2 | weighted-average | privilege-only | worst-case |
|---|---|---|---|---|---|---|---|
| card set | 29 (29 of 30 (S02 out)) | 14 (complete 14 / gap 0) | 14 (complete 14 / gap 0; guide-based split by the signal-model inputs of this arm) | 14 (complete 14 / gap 0) | 14 (complete 14 / gap 0) | 14 (complete 14 / gap 0) | 14 (complete 14 / gap 0) |
| baseline: resolved (low level = high level) | 29/29 (100.0%) | 14/14 (100.0%) | 1/14 (7.1%) | 14/14 (100.0%) | 14/14 (100.0%) | 14/14 (100.0%) | 14/14 (100.0%) |
| baseline: v3 equals expected outputs |  | 14/14 (100.0%) | - | - | - | - | - |
| Missing: category-sensitive | 94/130 (72.3%) | 43/72 (59.7%) [44.1%, 72.0%] | 56/58 (96.6%) | 35/72 (48.6%) [35.2%, 63.0%] | 20/72 (27.8%) [13.2%, 45.2%] | 23/25 (92.0%) [80.8%, 100.0%] | not applicable |
| of which the baseline was already a range (sensitive by construction) (sub-row) |  | 0/72 | 52/58 | 0/72 | 0/72 | 0/25 | - |
| Missing: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 30/72 (41.7%) [25.3%, 58.1%] (7 up, 23 down) | 19/58 (32.8%) (2 up, 17 down) | 31/72 (43.1%) [29.3%, 58.2%] (31 up, 0 down) | 20/72 (27.8%) [13.2%, 45.2%] (20 up, 0 down) | 9/25 (36.0%) [14.3%, 58.3%] (6 up, 3 down) | 21/72 (29.2%) [9.5%, 48.1%] (21 up, 0 down) |
| Missing: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 47 (NO 47; DG 0) | 0 (NO 0; DG 0) |
| Degraded: category-sensitive | 51/130 (39.2%) | 26/72 (36.1%) [25.6%, 48.4%] | 57/62 (91.9%) | 6/72 (8.3%) [1.3%, 19.4%] | 10/72 (13.9%) [0.0%, 31.1%] | 21/25 (84.0%) [70.8%, 96.0%] | not applicable |
| Degraded: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 20/72 (27.8%) [14.9%, 42.9%] (2 up, 18 down) | 12/62 (19.4%) (0 up, 12 down) | 6/72 (8.3%) [1.3%, 19.4%] (6 up, 0 down) | 10/72 (13.9%) [0.0%, 31.1%] (10 up, 0 down) | 8/25 (32.0%) [12.5%, 52.0%] (5 up, 3 down) | 0/0 (0 up, 0 down) |
| Degraded: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 47 (NO 47; DG 0) | 72 (NO 0; DG 72) |
| Incorrect: category changed | 51/235 (21.7%) | 27/124 (21.8%) [15.0%, 28.7%] | 20/89 (22.5%) | 6/124 (4.8%) [0.8%, 11.4%] | 10/124 (8.1%) [0.0%, 17.8%] | 26/46 (56.5%) [49.0%, 66.7%] | 27/124 (21.8%) [15.0%, 28.7%] |
| of which under-reporting: false reassurance (sub-row) | 27/117 (23.1%) | 21/60 (35.0%) [20.6%, 50.0%] | 15/48 (31.3%) | 1/60 (1.7%) [0.0%, 5.4%] | 4/60 (6.7%) [0.0%, 21.8%] | 7/23 (30.4%) [12.0%, 52.7%] | 21/60 (35.0%) [20.6%, 50.0%] |
| of which over-reporting: unnecessary escalation (sub-row) | 24/118 (20.3%) | 6/64 (9.4%) [1.6%, 19.4%] | 5/41 (12.2%) | 5/64 (7.8%) [0.0%, 20.3%] | 6/64 (9.4%) [0.0%, 27.1%] | 19/23 (82.6%) [65.0%, 95.8%] | 6/64 (9.4%) [1.6%, 19.4%] |
| opposite-direction shifts (review) (sub-row) | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| point baseline became a range (listed) (sub-row) |  | 0 | 2 (S06 W -2; S06 C -2) | 0 | 0 | 0 | 0 |
| Incorrect: decision changed (up, down) | 51/235 (21.7%) (24 up, 27 down) | 27/124 (21.8%) [15.0%, 28.7%] (6 up, 21 down) | 14/89 (15.7%) (2 up, 12 down) | 6/124 (4.8%) [0.8%, 11.4%] (5 up, 1 down) | 10/124 (8.1%) [0.0%, 17.8%] (6 up, 4 down) | 26/46 (56.5%) [49.0%, 66.7%] (19 up, 7 down) | 27/124 (21.8%) [15.0%, 28.7%] (6 up, 21 down) |
| Incorrect: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 35 (NO 0; DG 0; skipped (full 2-point step does not fit, Q67) 35) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 78 (NO 78; DG 0) | 0 (NO 0; DG 0) |
| MSE priority floor, evidence only | 29/29; mean 1.90 | 14/14; mean 2.3571 | 1/1; mean 2 | 14/14; mean 2.2143 | 14/14; mean 2.1429 | 14/14; mean 1 | 14/14; mean 0 |
| MSE exact category, evidence only | 14/29; mean 2.50 | 7/14; mean 3.1429 | 1/1; mean 5 | 0/14; mean n/a | 0/14; mean n/a | 3/14; mean 1.3333 | 7/14; mean 0.8571 |

## Arm 1 (primary), card set: gap

| Measure | Report 5 model (reference, own data) | v3 | guide-based | v2 | weighted-average | privilege-only | worst-case |
|---|---|---|---|---|---|---|---|
| card set | 29 (29 of 30 (S02 out)) | 16 (complete 0 / gap 16) | 16 (complete 0 / gap 16; guide-based split by the signal-model inputs of this arm) | 16 (complete 0 / gap 16) | 16 (complete 0 / gap 16) | 16 (complete 0 / gap 16) | 16 (complete 0 / gap 16) |
| baseline: resolved (low level = high level) | 29/29 (100.0%) | 2/16 (12.5%) | 2/16 (12.5%) | 3/16 (18.8%) | 3/16 (18.8%) | 8/16 (50.0%) | 16/16 (100.0%) |
| baseline: v3 equals expected outputs |  | 16/16 (100.0%) | - | - | - | - | - |
| Missing: category-sensitive | 94/130 (72.3%) | 41/42 (97.6%) [92.5%, 100.0%] | 42/48 (87.5%) | 42/42 (100.0%) [100.0%, 100.0%] | 39/42 (92.9%) [82.9%, 100.0%] | 7/8 (87.5%) | not applicable |
| of which the baseline was already a range (sensitive by construction) (sub-row) |  | 37/42 | 40/48 | 33/42 | 32/42 | 2/8 | - |
| Missing: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 5/42 (11.9%) [0.0%, 27.0%] (0 up, 5 down) | 5/48 (10.4%) (1 up, 4 down) | 9/42 (21.4%) [0.0%, 45.0%] (9 up, 0 down) | 7/42 (16.7%) [0.0%, 34.2%] (7 up, 0 down) | 4/8 (50.0%) (2 up, 2 down) | 8/42 (19.1%) [2.4%, 39.5%] (8 up, 0 down) |
| Missing: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 34 (NO 34; DG 0) | 0 (NO 0; DG 0) |
| Degraded: category-sensitive | 51/130 (39.2%) | 40/42 (95.2%) [87.8%, 100.0%] | 41/47 (87.2%) | 41/42 (97.6%) [92.5%, 100.0%] | 35/42 (83.3%) [61.4%, 100.0%] | 6/8 (75.0%) | not applicable |
| Degraded: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 4/42 (9.5%) [0.0%, 21.7%] (0 up, 4 down) | 0/47 (0.0%) (0 up, 0 down) | 8/42 (19.1%) [0.0%, 40.4%] (8 up, 0 down) | 3/42 (7.1%) [0.0%, 22.5%] (3 up, 0 down) | 3/8 (37.5%) (1 up, 2 down) | 0/12 (0.0%) (0 up, 0 down) |
| Degraded: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 34 (NO 34; DG 0) | 30 (NO 0; DG 30) |
| Incorrect: category changed | 51/235 (21.7%) | 17/75 (22.7%) [15.7%, 30.0%] | 11/78 (14.1%) | 12/75 (16.0%) [6.0%, 26.7%] | 6/75 (8.0%) [0.0%, 17.1%] | 10/14 (71.4%) | 17/75 (22.7%) [13.9%, 32.0%] |
| of which under-reporting: false reassurance (sub-row) | 27/117 (23.1%) | 9/39 (23.1%) [9.5%, 38.6%] | 7/45 (15.6%) | 7/39 (18.0%) [0.0%, 39.1%] | 3/39 (7.7%) [0.0%, 24.3%] | 5/7 (71.4%) | 14/39 (35.9%) [23.3%, 50.0%] |
| of which over-reporting: unnecessary escalation (sub-row) | 24/118 (20.3%) | 8/36 (22.2%) [10.3%, 35.3%] | 4/33 (12.1%) | 5/36 (13.9%) [0.0%, 29.4%] | 3/36 (8.3%) [0.0%, 20.0%] | 5/7 (71.4%) | 3/36 (8.3%) [0.0%, 19.5%] |
| opposite-direction shifts (review) (sub-row) | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| point baseline became a range (listed) (sub-row) |  | 2 (S26 D4.2 -25; S27 D6.1 -25) | 0 | 8 (S04 D1.3 +25; S04 D6.1 +25; S11 D3.1 -25; S11 D6.1 -25; S11 D6.2 -25; S26 D4.2 -25; S26 D6.1 -25; S26 D6.2 -25) | 3 (S26 D4.2 -25; S26 D6.1 -25; S26 D6.2 -25) | 0 | 0 |
| Incorrect: decision changed (up, down) | 51/235 (21.7%) (24 up, 27 down) | 9/75 (12.0%) [4.4%, 19.3%] (2 up, 7 down) | 2/78 (2.6%) (2 up, 0 down) | 12/75 (16.0%) [5.9%, 26.8%] (8 up, 4 down) | 9/75 (12.0%) [2.5%, 22.5%] (3 up, 6 down) | 8/14 (57.1%) (4 up, 4 down) | 17/75 (22.7%) [13.9%, 32.0%] (3 up, 14 down) |
| Incorrect: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 16 (NO 0; DG 0; skipped (full 2-point step does not fit, Q67) 16) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 61 (NO 61; DG 0) | 0 (NO 0; DG 0) |
| MSE priority floor, evidence only | 29/29; mean 1.90 | 2/2; mean 2 | 2/2; mean 1 | 3/3; mean 2 | 3/3; mean 3 | 8/8; mean 0.5 | 16/16; mean 0 |
| MSE exact category, evidence only | 14/29; mean 2.50 | 0/2; mean n/a | 2/2; mean 1 | 0/3; mean n/a | 0/3; mean n/a | 1/8; mean 1 | 10/16; mean 0.2 |

## Arm 2 (sensitivity), card set: all

| Measure | Report 5 model (reference, own data) | v3 | guide-based | v2 | weighted-average | privilege-only | worst-case |
|---|---|---|---|---|---|---|---|
| card set | 29 (29 of 30 (S02 out)) | 30 (complete 9 / gap 21) | 30 (complete 9 / gap 21; guide-based split by the signal-model inputs of this arm) | 30 (complete 9 / gap 21) | 30 (complete 9 / gap 21) | 30 (complete 9 / gap 21) | 30 (complete 9 / gap 21) |
| baseline: resolved (low level = high level) | 29/29 (100.0%) | 14/30 (46.7%) | 3/30 (10.0%) | 13/30 (43.3%) | 16/30 (53.3%) | 12/30 (40.0%) | 30/30 (100.0%) |
| baseline: v3 equals expected outputs |  | 30/30 (100.0%) | - | - | - | - | - |
| Missing: category-sensitive | 94/130 (72.3%) | 87/114 (76.3%) [64.0%, 87.5%] | 98/106 (92.5%) | 90/114 (79.0%) [66.9%, 90.6%] | 69/114 (60.5%) [44.7%, 77.3%] | 30/33 (90.9%) [81.1%, 100.0%] | not applicable |
| of which the baseline was already a range (sensitive by construction) (sub-row) |  | 48/114 | 92/106 | 51/114 | 35/114 | 11/33 | - |
| Missing: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 28/114 (24.6%) [14.1%, 36.0%] (0 up, 28 down) | 24/106 (22.6%) (3 up, 21 down) | 34/114 (29.8%) [15.2%, 44.6%] (34 up, 0 down) | 34/114 (29.8%) [13.9%, 46.1%] (34 up, 0 down) | 11/33 (33.3%) [15.2%, 51.6%] (6 up, 5 down) | 30/114 (26.3%) [12.8%, 40.2%] (29 up, 1 down) |
| Missing: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 81 (NO 81; DG 0) | 0 (NO 0; DG 0) |
| Degraded: category-sensitive | 51/130 (39.2%) | 74/114 (64.9%) [51.2%, 79.1%] | 98/109 (89.9%) | 66/114 (57.9%) [39.8%, 76.6%] | 50/114 (43.9%) [28.5%, 62.1%] | 29/33 (87.9%) [77.8%, 97.0%] | not applicable |
| Degraded: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 22/114 (19.3%) [9.6%, 30.2%] (0 up, 22 down) | 12/109 (11.0%) (0 up, 12 down) | 15/114 (13.2%) [1.9%, 27.0%] (15 up, 0 down) | 15/114 (13.2%) [2.9%, 25.4%] (15 up, 0 down) | 10/33 (30.3%) [13.8%, 47.1%] (5 up, 5 down) | 1/12 (8.3%) (0 up, 1 down) |
| Degraded: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 81 (NO 81; DG 0) | 102 (NO 0; DG 102) |
| Incorrect: category changed | 51/235 (21.7%) | 44/199 (22.1%) [17.1%, 27.2%] | 31/167 (18.6%) | 18/199 (9.0%) [4.0%, 15.4%] | 16/199 (8.0%) [2.1%, 15.2%] | 36/60 (60.0%) [52.2%, 69.8%] | 35/199 (17.6%) [12.3%, 23.0%] |
| of which under-reporting: false reassurance (sub-row) | 27/117 (23.1%) | 30/99 (30.3%) [19.8%, 41.3%] | 22/93 (23.7%) | 8/99 (8.1%) [1.0%, 17.8%] | 7/99 (7.1%) [0.0%, 18.3%] | 12/30 (40.0%) [23.5%, 60.7%] | 25/99 (25.3%) [15.0%, 36.4%] |
| of which over-reporting: unnecessary escalation (sub-row) | 24/118 (20.3%) | 14/100 (14.0%) [7.1%, 22.1%] | 9/74 (12.2%) | 10/100 (10.0%) [2.8%, 19.8%] | 9/100 (9.0%) [1.0%, 21.1%] | 24/30 (80.0%) [65.5%, 93.1%] | 10/100 (10.0%) [4.2%, 16.5%] |
| opposite-direction shifts (review) (sub-row) | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| point baseline became a range (listed) (sub-row) |  | 8 (S03 D4.1 -25; S03 D6.1 -25; S18 D5.2 -25; S25 D6.1 +25; S25 D6.1 -25; S26 D4.2 -25; S26 D6.2 +25; S26 D6.2 -25) | 2 (S06 W -2; S06 C -2) | 19 (S01 D1.1 +25; S01 D1.3 +25; S01 D4.1 +25; S01 D4.2 +25; S01 D5.1 +25; S01 D6.1 +25; S01 D6.2 +25; S11 D3.1 +25; S11 D3.1 -25; S11 D6.1 +25; S11 D6.1 -25; S11 D6.2 +25; S11 D6.2 -25; S26 D4.2 +25; S26 D4.2 -25; S26 D6.1 +25; S26 D6.1 -25; S26 D6.2 +25; S26 D6.2 -25) | 10 (S01 D6.1 +25; S01 D6.2 +25; S21 D1.1 +25; S24 D4.1 -25; S24 D5.1 -25; S24 D5.2 -25; S24 D6.2 -25; S26 D4.2 -25; S26 D6.1 -25; S26 D6.2 -25) | 0 | 0 |
| Incorrect: decision changed (up, down) | 51/235 (21.7%) (24 up, 27 down) | 31/199 (15.6%) [10.0%, 21.3%] (8 up, 23 down) | 16/167 (9.6%) (4 up, 12 down) | 33/199 (16.6%) [6.6%, 28.0%] (20 up, 13 down) | 22/199 (11.1%) [4.4%, 18.2%] (15 up, 7 down) | 30/60 (50.0%) [41.0%, 59.3%] (22 up, 8 down) | 35/199 (17.6%) [12.3%, 23.0%] (10 up, 25 down) |
| Incorrect: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 51 (NO 0; DG 0; skipped (full 2-point step does not fit, Q67) 51) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 139 (NO 139; DG 0) | 0 (NO 0; DG 0) |
| MSE priority floor, evidence only | 29/29; mean 1.90 | 14/14; mean 2.3571 | 3/3; mean 1.3333 | 13/13; mean 2.6154 | 16/16; mean 2.4375 | 12/12; mean 1 | 30/30; mean 0 |
| MSE exact category, evidence only | 14/29; mean 2.50 | 7/14; mean 3.1429 | 3/3; mean 2.3333 | 0/13; mean n/a | 0/16; mean n/a | 4/12; mean 1.25 | 21/30; mean 0.4762 |

## Arm 2 (sensitivity), card set: complete

| Measure | Report 5 model (reference, own data) | v3 | guide-based | v2 | weighted-average | privilege-only | worst-case |
|---|---|---|---|---|---|---|---|
| card set | 29 (29 of 30 (S02 out)) | 9 (complete 9 / gap 0) | 9 (complete 9 / gap 0; guide-based split by the signal-model inputs of this arm) | 9 (complete 9 / gap 0) | 9 (complete 9 / gap 0) | 9 (complete 9 / gap 0) | 9 (complete 9 / gap 0) |
| baseline: resolved (low level = high level) | 29/29 (100.0%) | 9/9 (100.0%) | 1/9 (11.1%) | 9/9 (100.0%) | 9/9 (100.0%) | 9/9 (100.0%) | 9/9 (100.0%) |
| baseline: v3 equals expected outputs |  | 9/9 (100.0%) | - | - | - | - | - |
| Missing: category-sensitive | 94/130 (72.3%) | 22/43 (51.2%) [32.7%, 66.7%] | 34/36 (94.4%) | 20/43 (46.5%) [31.8%, 63.2%] | 12/43 (27.9%) [7.3%, 52.4%] | 15/17 (88.2%) [72.2%, 100.0%] | not applicable |
| of which the baseline was already a range (sensitive by construction) (sub-row) |  | 0/43 | 30/36 | 0/43 | 0/43 | 0/17 | - |
| Missing: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 17/43 (39.5%) [21.3%, 60.5%] (0 up, 17 down) | 14/36 (38.9%) (0 up, 14 down) | 20/43 (46.5%) [31.8%, 63.2%] (20 up, 0 down) | 12/43 (27.9%) [7.3%, 52.4%] (12 up, 0 down) | 6/17 (35.3%) [7.7%, 62.5%] (4 up, 2 down) | 6/43 (14.0%) [0.0%, 27.9%] (6 up, 0 down) |
| Missing: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 26 (NO 26; DG 0) | 0 (NO 0; DG 0) |
| Degraded: category-sensitive | 51/130 (39.2%) | 16/43 (37.2%) [20.4%, 56.4%] | 34/39 (87.2%) | 2/43 (4.7%) [0.0%, 11.6%] | 5/43 (11.6%) [0.0%, 35.7%] | 15/17 (88.2%) [72.2%, 100.0%] | not applicable |
| Degraded: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 13/43 (30.2%) [10.9%, 52.6%] (0 up, 13 down) | 11/39 (28.2%) (0 up, 11 down) | 2/43 (4.7%) [0.0%, 11.6%] (2 up, 0 down) | 5/43 (11.6%) [0.0%, 35.7%] (5 up, 0 down) | 6/17 (35.3%) [7.7%, 62.5%] (4 up, 2 down) | 0/0 (0 up, 0 down) |
| Degraded: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 26 (NO 26; DG 0) | 43 (NO 0; DG 43) |
| Incorrect: category changed | 51/235 (21.7%) | 16/77 (20.8%) [11.4%, 31.8%] | 14/57 (24.6%) | 2/77 (2.6%) [0.0%, 6.6%] | 5/77 (6.5%) [0.0%, 19.7%] | 16/32 (50.0%) [43.8%, 58.6%] | 16/77 (20.8%) [11.4%, 31.8%] |
| of which under-reporting: false reassurance (sub-row) | 27/117 (23.1%) | 13/41 (31.7%) [11.6%, 53.8%] | 14/32 (43.8%) | 1/41 (2.4%) [0.0%, 7.9%] | 0/41 (0.0%) [0.0%, 0.0%] | 3/17 (17.7%) [0.0%, 37.5%] | 13/41 (31.7%) [11.6%, 53.8%] |
| of which over-reporting: unnecessary escalation (sub-row) | 24/118 (20.3%) | 3/36 (8.3%) [0.0%, 17.2%] | 0/25 (0.0%) | 1/36 (2.8%) [0.0%, 10.3%] | 5/36 (13.9%) [0.0%, 41.7%] | 13/15 (86.7%) [61.5%, 100.0%] | 3/36 (8.3%) [0.0%, 17.2%] |
| opposite-direction shifts (review) (sub-row) | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| point baseline became a range (listed) (sub-row) |  | 0 | 2 (S06 W -2; S06 C -2) | 0 | 0 | 0 | 0 |
| Incorrect: decision changed (up, down) | 51/235 (21.7%) (24 up, 27 down) | 16/77 (20.8%) [11.4%, 31.8%] (3 up, 13 down) | 11/57 (19.3%) (0 up, 11 down) | 2/77 (2.6%) [0.0%, 6.6%] (1 up, 1 down) | 5/77 (6.5%) [0.0%, 19.7%] (5 up, 0 down) | 16/32 (50.0%) [43.8%, 58.6%] (13 up, 3 down) | 16/77 (20.8%) [11.4%, 31.8%] (3 up, 13 down) |
| Incorrect: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 21 (NO 0; DG 0; skipped (full 2-point step does not fit, Q67) 21) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 45 (NO 45; DG 0) | 0 (NO 0; DG 0) |
| MSE priority floor, evidence only | 29/29; mean 1.90 | 9/9; mean 2.4444 | 1/1; mean 2 | 9/9; mean 2.6667 | 9/9; mean 2.3333 | 9/9; mean 1 | 9/9; mean 0 |
| MSE exact category, evidence only | 14/29; mean 2.50 | 6/9; mean 3.1667 | 1/1; mean 5 | 0/9; mean n/a | 0/9; mean n/a | 3/9; mean 1.3333 | 6/9; mean 1 |

## Arm 2 (sensitivity), card set: gap

| Measure | Report 5 model (reference, own data) | v3 | guide-based | v2 | weighted-average | privilege-only | worst-case |
|---|---|---|---|---|---|---|---|
| card set | 29 (29 of 30 (S02 out)) | 21 (complete 0 / gap 21) | 21 (complete 0 / gap 21; guide-based split by the signal-model inputs of this arm) | 21 (complete 0 / gap 21) | 21 (complete 0 / gap 21) | 21 (complete 0 / gap 21) | 21 (complete 0 / gap 21) |
| baseline: resolved (low level = high level) | 29/29 (100.0%) | 5/21 (23.8%) | 2/21 (9.5%) | 4/21 (19.1%) | 7/21 (33.3%) | 3/21 (14.3%) | 21/21 (100.0%) |
| baseline: v3 equals expected outputs |  | 21/21 (100.0%) | - | - | - | - | - |
| Missing: category-sensitive | 94/130 (72.3%) | 65/71 (91.6%) [82.3%, 98.5%] | 64/70 (91.4%) | 70/71 (98.6%) [96.2%, 100.0%] | 57/71 (80.3%) [63.4%, 96.2%] | 15/16 (93.8%) [81.3%, 100.0%] | not applicable |
| of which the baseline was already a range (sensitive by construction) (sub-row) |  | 48/71 | 62/70 | 51/71 | 35/71 | 11/16 | - |
| Missing: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 11/71 (15.5%) [5.4%, 27.9%] (0 up, 11 down) | 10/70 (14.3%) (3 up, 7 down) | 14/71 (19.7%) [0.0%, 40.6%] (14 up, 0 down) | 22/71 (31.0%) [9.3%, 52.0%] (22 up, 0 down) | 5/16 (31.3%) [7.1%, 56.3%] (2 up, 3 down) | 24/71 (33.8%) [14.3%, 50.7%] (23 up, 1 down) |
| Missing: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 55 (NO 55; DG 0) | 0 (NO 0; DG 0) |
| Degraded: category-sensitive | 51/130 (39.2%) | 58/71 (81.7%) [68.1%, 95.1%] | 64/70 (91.4%) | 64/71 (90.1%) [75.3%, 100.0%] | 45/71 (63.4%) [45.0%, 85.5%] | 14/16 (87.5%) [72.2%, 100.0%] | not applicable |
| Degraded: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 9/71 (12.7%) [4.2%, 22.9%] (0 up, 9 down) | 1/70 (1.4%) (0 up, 1 down) | 13/71 (18.3%) [0.0%, 37.2%] (13 up, 0 down) | 10/71 (14.1%) [1.8%, 26.8%] (10 up, 0 down) | 4/16 (25.0%) [6.7%, 42.9%] (1 up, 3 down) | 1/12 (8.3%) (0 up, 1 down) |
| Degraded: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 55 (NO 55; DG 0) | 59 (NO 0; DG 59) |
| Incorrect: category changed | 51/235 (21.7%) | 28/122 (23.0%) [17.8%, 28.3%] | 17/110 (15.5%) | 16/122 (13.1%) [5.6%, 22.5%] | 11/122 (9.0%) [1.9%, 17.0%] | 20/28 (71.4%) [58.6%, 87.0%] | 19/122 (15.6%) [9.7%, 21.7%] |
| of which under-reporting: false reassurance (sub-row) | 27/117 (23.1%) | 17/58 (29.3%) [17.9%, 40.7%] | 8/61 (13.1%) | 7/58 (12.1%) [0.0%, 27.6%] | 7/58 (12.1%) [0.0%, 29.5%] | 9/13 (69.2%) [42.9%, 100.0%] | 12/58 (20.7%) [10.9%, 32.1%] |
| of which over-reporting: unnecessary escalation (sub-row) | 24/118 (20.3%) | 11/64 (17.2%) [7.0%, 28.8%] | 9/49 (18.4%) | 9/64 (14.1%) [3.5%, 28.1%] | 4/64 (6.3%) [0.0%, 14.8%] | 11/15 (73.3%) [56.3%, 92.3%] | 7/64 (10.9%) [3.2%, 19.4%] |
| opposite-direction shifts (review) (sub-row) | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| point baseline became a range (listed) (sub-row) |  | 8 (S03 D4.1 -25; S03 D6.1 -25; S18 D5.2 -25; S25 D6.1 +25; S25 D6.1 -25; S26 D4.2 -25; S26 D6.2 +25; S26 D6.2 -25) | 0 | 19 (S01 D1.1 +25; S01 D1.3 +25; S01 D4.1 +25; S01 D4.2 +25; S01 D5.1 +25; S01 D6.1 +25; S01 D6.2 +25; S11 D3.1 +25; S11 D3.1 -25; S11 D6.1 +25; S11 D6.1 -25; S11 D6.2 +25; S11 D6.2 -25; S26 D4.2 +25; S26 D4.2 -25; S26 D6.1 +25; S26 D6.1 -25; S26 D6.2 +25; S26 D6.2 -25) | 10 (S01 D6.1 +25; S01 D6.2 +25; S21 D1.1 +25; S24 D4.1 -25; S24 D5.1 -25; S24 D5.2 -25; S24 D6.2 -25; S26 D4.2 -25; S26 D6.1 -25; S26 D6.2 -25) | 0 | 0 |
| Incorrect: decision changed (up, down) | 51/235 (21.7%) (24 up, 27 down) | 15/122 (12.3%) [5.8%, 18.8%] (5 up, 10 down) | 5/110 (4.6%) (4 up, 1 down) | 31/122 (25.4%) [10.7%, 40.8%] (19 up, 12 down) | 17/122 (13.9%) [6.0%, 22.1%] (10 up, 7 down) | 14/28 (50.0%) [33.3%, 66.7%] (9 up, 5 down) | 19/122 (15.6%) [9.7%, 21.7%] (7 up, 12 down) |
| Incorrect: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 30 (NO 0; DG 0; skipped (full 2-point step does not fit, Q67) 30) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 94 (NO 94; DG 0) | 0 (NO 0; DG 0) |
| MSE priority floor, evidence only | 29/29; mean 1.90 | 5/5; mean 2.2 | 2/2; mean 1 | 4/4; mean 2.5 | 7/7; mean 2.5714 | 3/3; mean 1 | 21/21; mean 0 |
| MSE exact category, evidence only | 14/29; mean 2.50 | 1/5; mean 3 | 2/2; mean 1 | 0/4; mean n/a | 0/7; mean n/a | 1/3; mean 1 | 15/21; mean 0.2667 |

Notes:
1. The Report 5 column uses its own data (18 signals) and policy; it is a reference, not a comparison. Its decision-change rows are computed from the saved run files (own policy, not comparable).
2. Columns differ in units and aggregation; there is no column ranking.
3. Guide-based: first-pass AI codes, counts only (no intervals); the card split is the signal-model split of the arm; shift rule Q67 (2-point steps on each unit's own scale, control never shifted, wrong-value steps skipped when the full step does not fit).
4. MSE means are not comparable across columns; eligibility is each model's own no-gap cards within the card set.
5. Intervals appear only where at least 8 cards contribute tested rows; zero-width intervals are flagged in the long CSV.
6. Worst case: missing and degraded category-sensitivity are not applicable; degraded rows are degenerate (DG, = over-reporting) except where the capability rule can act (D4.1 and D4.2 both A or NA), where they are tested (section 1a item 5).
7. Inputs recoded after results existed (coding rule v2) where the v2 data files are used; verification wording only, never validation.
