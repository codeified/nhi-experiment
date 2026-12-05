# Report 5 protocol on six models. Added after cross-model outputs existed; exploratory. Reported beside the common protocol, which it does not replace.

Inputs: `docs/nhi-v3-reference/data/scenarios_v3_signals_v2.json`, `src/main/resources/threemodel/nhimg_card_codes_first_pass_v2.json`. Complete cards Arm 1: S01 S06 S10 S18 S29 (5); Arm 2: S06 S10 S29 (3). Gap card = any missing or partial-range input in the arm.

Configurations: v3 = matrix=tailored cap=75 floor=on bound=on; guide-based = primary (first-pass AI codes), flag rule (Q38), shift rule q67; v2 = v2 crosswalk=X1 policy=SHARED(D-a); weighted-average = B2 equal-dimension weights; privilege-only = B1 MAX(D4.1,D4.2,D4.3)/25; worst-case = B3 (v3 high vector).

Cell format: k/n (rate) [95% card-cluster bootstrap interval, B = 10,000, seed 20261114, only with at least 8 cards]; decision rows add (up, down). Only tested (T) rows enter rates.

## Arm 1 (primary), card set: all

| Measure | Report 5 model (reference, own data) | v3 | guide-based | v2 | weighted-average | privilege-only | worst-case |
|---|---|---|---|---|---|---|---|
| card set | 29 (29 of 30 (S02 out)) | 30 (complete 5 / gap 25) | 30 (complete 5 / gap 25; guide-based split by the signal-model inputs of this arm) | 30 (complete 5 / gap 25) | 30 (complete 5 / gap 25) | 30 (complete 5 / gap 25) | 30 (complete 5 / gap 25) |
| baseline: resolved (low level = high level) | 29/29 (100.0%) | 11/30 (36.7%) | 3/30 (10.0%) | 11/30 (36.7%) | 12/30 (40.0%) | 20/30 (66.7%) | 30/30 (100.0%) |
| baseline: v3 equals expected outputs |  | 30/30 (100.0%) | - | - | - | - | - |
| Missing: category-sensitive | 94/130 (72.3%) | 96/112 (85.7%) [77.6%, 93.6%] | 98/106 (92.5%) | 95/112 (84.8%) [69.8%, 99.0%] | 73/112 (65.2%) [48.8%, 82.6%] | 29/32 (90.6%) [80.7%, 100.0%] | not applicable |
| of which the baseline was already a range (sensitive by construction) (sub-row) |  | 59/112 | 92/106 | 62/112 | 51/112 | 1/32 | - |
| Missing: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 38/112 (33.9%) [21.4%, 47.0%] (9 up, 29 down) | 24/106 (22.6%) (3 up, 21 down) | 29/112 (25.9%) [11.7%, 42.4%] (29 up, 0 down) | 22/112 (19.6%) [7.8%, 32.1%] (22 up, 0 down) | 12/32 (37.5%) [18.2%, 57.1%] (7 up, 5 down) | 24/112 (21.4%) [8.9%, 34.6%] (24 up, 0 down) |
| Missing: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 80 (NO 80; DG 0) | 0 (NO 0; DG 0) |
| Degraded: category-sensitive | 51/130 (39.2%) | 82/112 (73.2%) [59.8%, 86.9%] | 98/109 (89.9%) | 73/112 (65.2%) [46.7%, 84.0%] | 58/112 (51.8%) [34.6%, 71.3%] | 27/32 (84.4%) [73.0%, 96.2%] | not applicable |
| Degraded: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 26/112 (23.2%) [13.5%, 33.6%] (3 up, 23 down) | 12/109 (11.0%) (0 up, 12 down) | 11/112 (9.8%) [2.6%, 19.6%] (11 up, 0 down) | 7/112 (6.3%) [0.0%, 15.2%] (7 up, 0 down) | 11/32 (34.4%) [16.7%, 52.9%] (6 up, 5 down) | 0/3 (0.0%) (0 up, 0 down) |
| Degraded: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 80 (NO 80; DG 0) | 109 (NO 0; DG 109) |
| Incorrect: category changed | 51/235 (21.7%) | 45/197 (22.8%) [18.4%, 27.4%] | 31/167 (18.6%) | 21/197 (10.7%) [5.4%, 17.2%] | 20/197 (10.2%) [3.5%, 17.6%] | 37/59 (62.7%) [53.8%, 73.6%] | 23/197 (11.7%) [7.7%, 15.7%] |
| of which under-reporting: false reassurance (sub-row) | 27/117 (23.1%) | 31/99 (31.3%) [21.1%, 41.8%] | 22/93 (23.7%) | 9/99 (9.1%) [1.9%, 19.0%] | 7/99 (7.1%) [0.0%, 18.4%] | 13/30 (43.3%) [26.5%, 64.3%] | 16/99 (16.2%) [8.5%, 24.7%] |
| of which over-reporting: unnecessary escalation (sub-row) | 24/118 (20.3%) | 14/98 (14.3%) [7.9%, 21.2%] | 9/74 (12.2%) | 12/98 (12.2%) [4.3%, 22.8%] | 13/98 (13.3%) [2.2%, 27.6%] | 24/29 (82.8%) [67.9%, 96.0%] | 7/98 (7.1%) [1.4%, 14.3%] |
| opposite-direction shifts (review) (sub-row) | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| point baseline became a range (listed) (sub-row) |  | 15 (S12 D3.2 -25; S12 D4.1 -25; S12 D6.1 -25; S13 D3.1 +25; S13 D3.2 +25; S13 D6.1 +25; S14 D4.1 -25; S14 D4.3 -25; S14 D6.2 -25; S17 D4.1 -25; S17 D6.1 -25; S26 D4.2 -25; S30 D4.1 -25; S30 D4.3 -25; S30 D6.1 -25) | 2 (S06 W -2; S06 C -2) | 14 (S11 D3.1 +25; S11 D3.1 -25; S11 D6.1 +25; S11 D6.1 -25; S11 D6.2 +25; S11 D6.2 -25; S12 D3.2 +25; S14 D6.1 +25; S16 D4.1 +25; S16 D6.1 +25; S26 D4.2 -25; S26 D6.1 -25; S26 D6.2 -25; S28 D6.1 -25) | 7 (S24 D4.1 -25; S24 D5.1 -25; S24 D5.2 -25; S24 D6.2 -25; S26 D4.2 -25; S26 D6.1 -25; S26 D6.2 -25) | 0 | 0 |
| Incorrect: decision changed (up, down) | 51/235 (21.7%) (24 up, 27 down) | 34/197 (17.3%) [12.5%, 21.9%] (9 up, 25 down) | 16/167 (9.6%) (4 up, 12 down) | 18/197 (9.1%) [3.2%, 17.5%] (14 up, 4 down) | 16/197 (8.1%) [2.1%, 15.4%] (7 up, 9 down) | 36/59 (61.0%) [52.4%, 71.4%] (24 up, 12 down) | 23/197 (11.7%) [7.7%, 15.7%] (7 up, 16 down) |
| Incorrect: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 51 (NO 0; DG 0; skipped (full 2-point step does not fit, Q67) 51) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 138 (NO 138; DG 0) | 0 (NO 0; DG 0) |
| MSE priority floor, evidence only | 29/29; mean 1.90 | 11/11; mean 2.4545 | 3/3; mean 1.3333 | 11/11; mean 2.5455 | 12/12; mean 2.4167 | 20/20; mean 0.95 | 30/30; mean 0 |
| MSE exact category, evidence only | 14/29; mean 2.50 | 7/11; mean 3.1429 | 3/3; mean 2.3333 | 0/11; mean n/a | 0/12; mean n/a | 4/20; mean 1.25 | 26/30; mean 0.3846 |

## Arm 1 (primary), card set: complete

| Measure | Report 5 model (reference, own data) | v3 | guide-based | v2 | weighted-average | privilege-only | worst-case |
|---|---|---|---|---|---|---|---|
| card set | 29 (29 of 30 (S02 out)) | 5 (complete 5 / gap 0) | 5 (complete 5 / gap 0; guide-based split by the signal-model inputs of this arm) | 5 (complete 5 / gap 0) | 5 (complete 5 / gap 0) | 5 (complete 5 / gap 0) | 5 (complete 5 / gap 0) |
| baseline: resolved (low level = high level) | 29/29 (100.0%) | 5/5 (100.0%) | 1/5 (20.0%) | 5/5 (100.0%) | 5/5 (100.0%) | 5/5 (100.0%) | 5/5 (100.0%) |
| baseline: v3 equals expected outputs |  | 5/5 (100.0%) | - | - | - | - | - |
| Missing: category-sensitive | 94/130 (72.3%) | 17/28 (60.7%) | 20/22 (90.9%) | 11/28 (39.3%) | 5/28 (17.9%) | 8/8 (100.0%) | not applicable |
| of which the baseline was already a range (sensitive by construction) (sub-row) |  | 0/28 | 16/22 | 0/28 | 0/28 | 0/8 | - |
| Missing: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 13/28 (46.4%) (9 up, 4 down) | 5/22 (22.7%) (1 up, 4 down) | 7/28 (25.0%) (7 up, 0 down) | 5/28 (17.9%) (5 up, 0 down) | 3/8 (37.5%) (3 up, 0 down) | 13/28 (46.4%) (13 up, 0 down) |
| Missing: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 20 (NO 20; DG 0) | 0 (NO 0; DG 0) |
| Degraded: category-sensitive | 51/130 (39.2%) | 7/28 (25.0%) | 20/25 (80.0%) | 0/28 (0.0%) | 0/28 (0.0%) | 8/8 (100.0%) | not applicable |
| Degraded: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 5/28 (17.9%) (3 up, 2 down) | 4/25 (16.0%) (0 up, 4 down) | 0/28 (0.0%) (0 up, 0 down) | 0/28 (0.0%) (0 up, 0 down) | 3/8 (37.5%) (3 up, 0 down) | 0/0 (0 up, 0 down) |
| Degraded: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 20 (NO 20; DG 0) | 28 (NO 0; DG 28) |
| Incorrect: category changed | 51/235 (21.7%) | 7/48 (14.6%) | 8/40 (20.0%) | 0/48 (0.0%) | 0/48 (0.0%) | 10/16 (62.5%) | 7/48 (14.6%) |
| of which under-reporting: false reassurance (sub-row) | 27/117 (23.1%) | 4/23 (17.4%) | 5/19 (26.3%) | 0/23 (0.0%) | 0/23 (0.0%) | 2/8 (25.0%) | 4/23 (17.4%) |
| of which over-reporting: unnecessary escalation (sub-row) | 24/118 (20.3%) | 3/25 (12.0%) | 3/21 (14.3%) | 0/25 (0.0%) | 0/25 (0.0%) | 8/8 (100.0%) | 3/25 (12.0%) |
| opposite-direction shifts (review) (sub-row) | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| point baseline became a range (listed) (sub-row) |  | 0 | 2 (S06 W -2; S06 C -2) | 0 | 0 | 0 | 0 |
| Incorrect: decision changed (up, down) | 51/235 (21.7%) (24 up, 27 down) | 7/48 (14.6%) (3 up, 4 down) | 6/40 (15.0%) (2 up, 4 down) | 0/48 (0.0%) (0 up, 0 down) | 0/48 (0.0%) (0 up, 0 down) | 10/16 (62.5%) (8 up, 2 down) | 7/48 (14.6%) (3 up, 4 down) |
| Incorrect: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 10 (NO 0; DG 0; skipped (full 2-point step does not fit, Q67) 10) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 32 (NO 32; DG 0) | 0 (NO 0; DG 0) |
| MSE priority floor, evidence only | 29/29; mean 1.90 | 5/5; mean 2.2 | 1/1; mean 2 | 5/5; mean 2 | 5/5; mean 1.6 | 5/5; mean 1 | 5/5; mean 0 |
| MSE exact category, evidence only | 14/29; mean 2.50 | 3/5; mean 3 | 1/1; mean 5 | 0/5; mean n/a | 0/5; mean n/a | 1/5; mean 2 | 3/5; mean 1.3333 |

## Arm 1 (primary), card set: gap

| Measure | Report 5 model (reference, own data) | v3 | guide-based | v2 | weighted-average | privilege-only | worst-case |
|---|---|---|---|---|---|---|---|
| card set | 29 (29 of 30 (S02 out)) | 25 (complete 0 / gap 25) | 25 (complete 0 / gap 25; guide-based split by the signal-model inputs of this arm) | 25 (complete 0 / gap 25) | 25 (complete 0 / gap 25) | 25 (complete 0 / gap 25) | 25 (complete 0 / gap 25) |
| baseline: resolved (low level = high level) | 29/29 (100.0%) | 6/25 (24.0%) | 2/25 (8.0%) | 6/25 (24.0%) | 7/25 (28.0%) | 15/25 (60.0%) | 25/25 (100.0%) |
| baseline: v3 equals expected outputs |  | 25/25 (100.0%) | - | - | - | - | - |
| Missing: category-sensitive | 94/130 (72.3%) | 79/84 (94.1%) [89.2%, 98.6%] | 78/84 (92.9%) | 84/84 (100.0%) [100.0%, 100.0%] | 68/84 (81.0%) [67.0%, 94.7%] | 21/24 (87.5%) [75.0%, 100.0%] | not applicable |
| of which the baseline was already a range (sensitive by construction) (sub-row) |  | 59/84 | 76/84 | 62/84 | 51/84 | 1/24 | - |
| Missing: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 25/84 (29.8%) [16.3%, 43.8%] (0 up, 25 down) | 19/84 (22.6%) (2 up, 17 down) | 22/84 (26.2%) [8.8%, 46.3%] (22 up, 0 down) | 17/84 (20.2%) [6.6%, 34.1%] (17 up, 0 down) | 9/24 (37.5%) [16.7%, 59.1%] (4 up, 5 down) | 11/84 (13.1%) [2.5%, 26.3%] (11 up, 0 down) |
| Missing: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 60 (NO 60; DG 0) | 0 (NO 0; DG 0) |
| Degraded: category-sensitive | 51/130 (39.2%) | 75/84 (89.3%) [81.3%, 96.5%] | 78/84 (92.9%) | 73/84 (86.9%) [73.4%, 98.6%] | 58/84 (69.1%) [51.2%, 88.4%] | 19/24 (79.2%) [66.7%, 92.0%] | not applicable |
| Degraded: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 21/84 (25.0%) [12.9%, 37.3%] (0 up, 21 down) | 8/84 (9.5%) (0 up, 8 down) | 11/84 (13.1%) [3.8%, 25.4%] (11 up, 0 down) | 7/84 (8.3%) [0.0%, 19.3%] (7 up, 0 down) | 8/24 (33.3%) [15.4%, 52.2%] (3 up, 5 down) | 0/3 (0.0%) (0 up, 0 down) |
| Degraded: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 60 (NO 60; DG 0) | 81 (NO 0; DG 81) |
| Incorrect: category changed | 51/235 (21.7%) | 38/149 (25.5%) [20.3%, 30.7%] | 23/127 (18.1%) | 21/149 (14.1%) [7.5%, 21.8%] | 20/149 (13.4%) [4.8%, 22.2%] | 27/43 (62.8%) [52.1%, 76.3%] | 16/149 (10.7%) [6.0%, 15.8%] |
| of which under-reporting: false reassurance (sub-row) | 27/117 (23.1%) | 27/76 (35.5%) [23.8%, 46.6%] | 17/74 (23.0%) | 9/76 (11.8%) [2.5%, 24.3%] | 7/76 (9.2%) [0.0%, 23.4%] | 11/22 (50.0%) [29.6%, 73.7%] | 12/76 (15.8%) [7.8%, 24.7%] |
| of which over-reporting: unnecessary escalation (sub-row) | 24/118 (20.3%) | 11/73 (15.1%) [7.0%, 23.5%] | 6/53 (11.3%) | 12/73 (16.4%) [6.0%, 29.6%] | 13/73 (17.8%) [3.1%, 35.1%] | 16/21 (76.2%) [57.1%, 91.7%] | 4/73 (5.5%) [0.0%, 14.7%] |
| opposite-direction shifts (review) (sub-row) | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| point baseline became a range (listed) (sub-row) |  | 15 (S12 D3.2 -25; S12 D4.1 -25; S12 D6.1 -25; S13 D3.1 +25; S13 D3.2 +25; S13 D6.1 +25; S14 D4.1 -25; S14 D4.3 -25; S14 D6.2 -25; S17 D4.1 -25; S17 D6.1 -25; S26 D4.2 -25; S30 D4.1 -25; S30 D4.3 -25; S30 D6.1 -25) | 0 | 14 (S11 D3.1 +25; S11 D3.1 -25; S11 D6.1 +25; S11 D6.1 -25; S11 D6.2 +25; S11 D6.2 -25; S12 D3.2 +25; S14 D6.1 +25; S16 D4.1 +25; S16 D6.1 +25; S26 D4.2 -25; S26 D6.1 -25; S26 D6.2 -25; S28 D6.1 -25) | 7 (S24 D4.1 -25; S24 D5.1 -25; S24 D5.2 -25; S24 D6.2 -25; S26 D4.2 -25; S26 D6.1 -25; S26 D6.2 -25) | 0 | 0 |
| Incorrect: decision changed (up, down) | 51/235 (21.7%) (24 up, 27 down) | 27/149 (18.1%) [12.0%, 23.7%] (6 up, 21 down) | 10/127 (7.9%) (2 up, 8 down) | 18/149 (12.1%) [4.5%, 22.7%] (14 up, 4 down) | 16/149 (10.7%) [3.0%, 19.1%] (7 up, 9 down) | 26/43 (60.5%) [50.0%, 73.0%] (16 up, 10 down) | 16/149 (10.7%) [6.0%, 15.8%] (4 up, 12 down) |
| Incorrect: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 41 (NO 0; DG 0; skipped (full 2-point step does not fit, Q67) 41) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 106 (NO 106; DG 0) | 0 (NO 0; DG 0) |
| MSE priority floor, evidence only | 29/29; mean 1.90 | 6/6; mean 2.6667 | 2/2; mean 1 | 6/6; mean 3 | 7/7; mean 3 | 15/15; mean 0.9333 | 25/25; mean 0 |
| MSE exact category, evidence only | 14/29; mean 2.50 | 4/6; mean 3.25 | 2/2; mean 1 | 0/6; mean n/a | 0/7; mean n/a | 3/15; mean 1 | 23/25; mean 0.2609 |

## Arm 2 (sensitivity), card set: all

| Measure | Report 5 model (reference, own data) | v3 | guide-based | v2 | weighted-average | privilege-only | worst-case |
|---|---|---|---|---|---|---|---|
| card set | 29 (29 of 30 (S02 out)) | 30 (complete 3 / gap 27) | 30 (complete 3 / gap 27; guide-based split by the signal-model inputs of this arm) | 30 (complete 3 / gap 27) | 30 (complete 3 / gap 27) | 30 (complete 3 / gap 27) | 30 (complete 3 / gap 27) |
| baseline: resolved (low level = high level) | 29/29 (100.0%) | 10/30 (33.3%) | 3/30 (10.0%) | 10/30 (33.3%) | 11/30 (36.7%) | 12/30 (40.0%) | 30/30 (100.0%) |
| baseline: v3 equals expected outputs |  | 30/30 (100.0%) | - | - | - | - | - |
| Missing: category-sensitive | 94/130 (72.3%) | 98/112 (87.5%) [79.0%, 95.2%] | 98/106 (92.5%) | 101/112 (90.2%) [77.5%, 100.0%] | 85/112 (75.9%) [58.1%, 91.8%] | 29/32 (90.6%) [80.7%, 100.0%] | not applicable |
| of which the baseline was already a range (sensitive by construction) (sub-row) |  | 66/112 | 92/106 | 65/112 | 56/112 | 10/32 | - |
| Missing: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 32/112 (28.6%) [17.5%, 40.6%] (3 up, 29 down) | 24/106 (22.6%) (3 up, 21 down) | 31/112 (27.7%) [11.9%, 44.9%] (31 up, 0 down) | 29/112 (25.9%) [8.1%, 44.3%] (29 up, 0 down) | 11/32 (34.4%) [15.6%, 53.3%] (6 up, 5 down) | 26/112 (23.2%) [10.6%, 36.5%] (26 up, 0 down) |
| Missing: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 80 (NO 80; DG 0) | 0 (NO 0; DG 0) |
| Degraded: category-sensitive | 51/130 (39.2%) | 87/112 (77.7%) [64.8%, 90.2%] | 98/109 (89.9%) | 79/112 (70.5%) [53.2%, 87.1%] | 66/112 (58.9%) [42.0%, 77.0%] | 28/32 (87.5%) [76.5%, 96.9%] | not applicable |
| Degraded: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 24/112 (21.4%) [11.6%, 32.2%] (1 up, 23 down) | 12/109 (11.0%) (0 up, 12 down) | 14/112 (12.5%) [2.7%, 25.0%] (14 up, 0 down) | 10/112 (8.9%) [0.0%, 19.1%] (10 up, 0 down) | 10/32 (31.3%) [13.9%, 48.6%] (5 up, 5 down) | 0/3 (0.0%) (0 up, 0 down) |
| Degraded: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 80 (NO 80; DG 0) | 109 (NO 0; DG 109) |
| Incorrect: category changed | 51/235 (21.7%) | 45/197 (22.8%) [18.4%, 27.4%] | 31/167 (18.6%) | 21/197 (10.7%) [5.4%, 17.2%] | 20/197 (10.2%) [3.5%, 17.6%] | 37/59 (62.7%) [53.8%, 73.6%] | 21/197 (10.7%) [7.0%, 14.5%] |
| of which under-reporting: false reassurance (sub-row) | 27/117 (23.1%) | 31/99 (31.3%) [21.1%, 41.8%] | 22/93 (23.7%) | 9/99 (9.1%) [1.9%, 19.0%] | 7/99 (7.1%) [0.0%, 18.4%] | 13/30 (43.3%) [26.5%, 64.3%] | 12/99 (12.1%) [5.8%, 19.3%] |
| of which over-reporting: unnecessary escalation (sub-row) | 24/118 (20.3%) | 14/98 (14.3%) [7.9%, 21.2%] | 9/74 (12.2%) | 12/98 (12.2%) [4.3%, 22.8%] | 13/98 (13.3%) [2.2%, 27.6%] | 24/29 (82.8%) [67.9%, 96.0%] | 9/98 (9.2%) [3.3%, 16.2%] |
| opposite-direction shifts (review) (sub-row) | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| point baseline became a range (listed) (sub-row) |  | 18 (S12 D3.2 -25; S12 D4.1 -25; S12 D6.1 -25; S13 D3.1 +25; S13 D3.2 +25; S13 D6.1 +25; S14 D4.1 -25; S14 D4.3 -25; S14 D6.2 -25; S17 D4.1 -25; S17 D6.1 -25; S18 D5.2 -25; S26 D4.2 -25; S26 D6.2 +25; S26 D6.2 -25; S30 D4.1 -25; S30 D4.3 -25; S30 D6.1 -25) | 2 (S06 W -2; S06 C -2) | 17 (S01 D1.1 +25; S01 D1.3 +25; S01 D4.1 +25; S01 D5.1 +25; S01 D6.1 +25; S01 D6.2 +25; S12 D3.2 +25; S14 D6.1 +25; S16 D4.1 +25; S16 D6.1 +25; S26 D4.2 +25; S26 D4.2 -25; S26 D6.1 +25; S26 D6.1 -25; S26 D6.2 +25; S26 D6.2 -25; S28 D6.1 -25) | 11 (S01 D6.1 +25; S01 D6.2 +25; S24 D4.1 -25; S24 D5.1 -25; S24 D5.2 -25; S24 D6.1 +25; S24 D6.2 +25; S24 D6.2 -25; S26 D4.2 -25; S26 D6.1 -25; S26 D6.2 -25) | 0 | 0 |
| Incorrect: decision changed (up, down) | 51/235 (21.7%) (24 up, 27 down) | 32/197 (16.2%) [11.3%, 21.2%] (9 up, 23 down) | 16/167 (9.6%) (4 up, 12 down) | 17/197 (8.6%) [1.5%, 18.1%] (17 up, 0 down) | 19/197 (9.6%) [2.6%, 17.8%] (11 up, 8 down) | 31/59 (52.5%) [44.6%, 61.4%] (23 up, 8 down) | 21/197 (10.7%) [7.0%, 14.5%] (9 up, 12 down) |
| Incorrect: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 51 (NO 0; DG 0; skipped (full 2-point step does not fit, Q67) 51) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 138 (NO 138; DG 0) | 0 (NO 0; DG 0) |
| MSE priority floor, evidence only | 29/29; mean 1.90 | 10/10; mean 2.5 | 3/3; mean 1.3333 | 10/10; mean 2.5 | 11/11; mean 2.3636 | 12/12; mean 1 | 30/30; mean 0 |
| MSE exact category, evidence only | 14/29; mean 2.50 | 7/10; mean 3.1429 | 3/3; mean 2.3333 | 0/10; mean n/a | 0/11; mean n/a | 4/12; mean 1.25 | 26/30; mean 0.3846 |

## Arm 2 (sensitivity), card set: complete

| Measure | Report 5 model (reference, own data) | v3 | guide-based | v2 | weighted-average | privilege-only | worst-case |
|---|---|---|---|---|---|---|---|
| card set | 29 (29 of 30 (S02 out)) | 3 (complete 3 / gap 0) | 3 (complete 3 / gap 0; guide-based split by the signal-model inputs of this arm) | 3 (complete 3 / gap 0) | 3 (complete 3 / gap 0) | 3 (complete 3 / gap 0) | 3 (complete 3 / gap 0) |
| baseline: resolved (low level = high level) | 29/29 (100.0%) | 3/3 (100.0%) | 1/3 (33.3%) | 3/3 (100.0%) | 3/3 (100.0%) | 3/3 (100.0%) | 3/3 (100.0%) |
| baseline: v3 equals expected outputs |  | 3/3 (100.0%) | - | - | - | - | - |
| Missing: category-sensitive | 94/130 (72.3%) | 9/16 (56.3%) | 11/13 (84.6%) | 6/16 (37.5%) | 4/16 (25.0%) | 5/5 (100.0%) | not applicable |
| of which the baseline was already a range (sensitive by construction) (sub-row) |  | 0/16 | 7/13 | 0/16 | 0/16 | 0/5 | - |
| Missing: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 5/16 (31.3%) (3 up, 2 down) | 4/13 (30.8%) (0 up, 4 down) | 6/16 (37.5%) (6 up, 0 down) | 4/16 (25.0%) (4 up, 0 down) | 2/5 (40.0%) (2 up, 0 down) | 7/16 (43.8%) (7 up, 0 down) |
| Missing: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 11 (NO 11; DG 0) | 0 (NO 0; DG 0) |
| Degraded: category-sensitive | 51/130 (39.2%) | 3/16 (18.8%) | 11/16 (68.8%) | 0/16 (0.0%) | 0/16 (0.0%) | 5/5 (100.0%) | not applicable |
| Degraded: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 1/16 (6.3%) (1 up, 0 down) | 4/16 (25.0%) (0 up, 4 down) | 0/16 (0.0%) (0 up, 0 down) | 0/16 (0.0%) (0 up, 0 down) | 2/5 (40.0%) (2 up, 0 down) | 0/0 (0 up, 0 down) |
| Degraded: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 11 (NO 11; DG 0) | 16 (NO 0; DG 16) |
| Incorrect: category changed | 51/235 (21.7%) | 3/29 (10.3%) | 6/28 (21.4%) | 0/29 (0.0%) | 0/29 (0.0%) | 6/10 (60.0%) | 3/29 (10.3%) |
| of which under-reporting: false reassurance (sub-row) | 27/117 (23.1%) | 0/15 (0.0%) | 5/14 (35.7%) | 0/15 (0.0%) | 0/15 (0.0%) | 1/5 (20.0%) | 0/15 (0.0%) |
| of which over-reporting: unnecessary escalation (sub-row) | 24/118 (20.3%) | 3/14 (21.4%) | 1/14 (7.1%) | 0/14 (0.0%) | 0/14 (0.0%) | 5/5 (100.0%) | 3/14 (21.4%) |
| opposite-direction shifts (review) (sub-row) | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| point baseline became a range (listed) (sub-row) |  | 0 | 2 (S06 W -2; S06 C -2) | 0 | 0 | 0 | 0 |
| Incorrect: decision changed (up, down) | 51/235 (21.7%) (24 up, 27 down) | 3/29 (10.3%) (3 up, 0 down) | 5/28 (17.9%) (1 up, 4 down) | 0/29 (0.0%) (0 up, 0 down) | 0/29 (0.0%) (0 up, 0 down) | 6/10 (60.0%) (5 up, 1 down) | 3/29 (10.3%) (3 up, 0 down) |
| Incorrect: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 4 (NO 0; DG 0; skipped (full 2-point step does not fit, Q67) 4) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 19 (NO 19; DG 0) | 0 (NO 0; DG 0) |
| MSE priority floor, evidence only | 29/29; mean 1.90 | 3/3; mean 2 | 1/1; mean 2 | 3/3; mean 2 | 3/3; mean 2 | 3/3; mean 1 | 3/3; mean 0 |
| MSE exact category, evidence only | 14/29; mean 2.50 | 2/3; mean 3 | 1/1; mean 5 | 0/3; mean n/a | 0/3; mean n/a | 1/3; mean 2 | 2/3; mean 2 |

## Arm 2 (sensitivity), card set: gap

| Measure | Report 5 model (reference, own data) | v3 | guide-based | v2 | weighted-average | privilege-only | worst-case |
|---|---|---|---|---|---|---|---|
| card set | 29 (29 of 30 (S02 out)) | 27 (complete 0 / gap 27) | 27 (complete 0 / gap 27; guide-based split by the signal-model inputs of this arm) | 27 (complete 0 / gap 27) | 27 (complete 0 / gap 27) | 27 (complete 0 / gap 27) | 27 (complete 0 / gap 27) |
| baseline: resolved (low level = high level) | 29/29 (100.0%) | 7/27 (25.9%) | 2/27 (7.4%) | 7/27 (25.9%) | 8/27 (29.6%) | 9/27 (33.3%) | 27/27 (100.0%) |
| baseline: v3 equals expected outputs |  | 27/27 (100.0%) | - | - | - | - | - |
| Missing: category-sensitive | 94/130 (72.3%) | 89/96 (92.7%) [85.6%, 98.2%] | 87/93 (93.6%) | 95/96 (99.0%) [96.8%, 100.0%] | 81/96 (84.4%) [68.9%, 97.7%] | 24/27 (88.9%) [77.4%, 100.0%] | not applicable |
| of which the baseline was already a range (sensitive by construction) (sub-row) |  | 66/96 | 85/93 | 65/96 | 56/96 | 10/27 | - |
| Missing: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 27/96 (28.1%) [16.2%, 41.7%] (0 up, 27 down) | 20/93 (21.5%) (3 up, 17 down) | 25/96 (26.0%) [8.8%, 44.8%] (25 up, 0 down) | 25/96 (26.0%) [6.7%, 46.2%] (25 up, 0 down) | 9/27 (33.3%) [14.3%, 53.6%] (4 up, 5 down) | 19/96 (19.8%) [6.3%, 35.0%] (19 up, 0 down) |
| Missing: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 69 (NO 69; DG 0) | 0 (NO 0; DG 0) |
| Degraded: category-sensitive | 51/130 (39.2%) | 84/96 (87.5%) [78.6%, 95.4%] | 87/93 (93.6%) | 79/96 (82.3%) [67.7%, 95.0%] | 66/96 (68.8%) [51.7%, 86.3%] | 23/27 (85.2%) [73.3%, 96.3%] | not applicable |
| Degraded: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 23/96 (24.0%) [13.1%, 35.9%] (0 up, 23 down) | 8/93 (8.6%) (0 up, 8 down) | 14/96 (14.6%) [3.3%, 28.8%] (14 up, 0 down) | 10/96 (10.4%) [0.0%, 21.8%] (10 up, 0 down) | 8/27 (29.6%) [12.0%, 48.0%] (3 up, 5 down) | 0/3 (0.0%) (0 up, 0 down) |
| Degraded: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 69 (NO 69; DG 0) | 93 (NO 0; DG 93) |
| Incorrect: category changed | 51/235 (21.7%) | 42/168 (25.0%) [20.3%, 29.8%] | 25/139 (18.0%) | 21/168 (12.5%) [6.5%, 19.9%] | 20/168 (11.9%) [4.2%, 20.4%] | 31/49 (63.3%) [52.9%, 75.6%] | 18/168 (10.7%) [6.3%, 15.2%] |
| of which under-reporting: false reassurance (sub-row) | 27/117 (23.1%) | 31/84 (36.9%) [26.4%, 47.0%] | 17/79 (21.5%) | 9/84 (10.7%) [2.2%, 22.2%] | 7/84 (8.3%) [0.0%, 21.4%] | 12/25 (48.0%) [28.6%, 71.4%] | 12/84 (14.3%) [7.2%, 22.1%] |
| of which over-reporting: unnecessary escalation (sub-row) | 24/118 (20.3%) | 11/84 (13.1%) [5.9%, 21.3%] | 8/60 (13.3%) | 12/84 (14.3%) [5.3%, 26.2%] | 13/84 (15.5%) [2.9%, 31.7%] | 19/24 (79.2%) [61.9%, 92.9%] | 6/84 (7.1%) [1.2%, 15.5%] |
| opposite-direction shifts (review) (sub-row) | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| point baseline became a range (listed) (sub-row) |  | 18 (S12 D3.2 -25; S12 D4.1 -25; S12 D6.1 -25; S13 D3.1 +25; S13 D3.2 +25; S13 D6.1 +25; S14 D4.1 -25; S14 D4.3 -25; S14 D6.2 -25; S17 D4.1 -25; S17 D6.1 -25; S18 D5.2 -25; S26 D4.2 -25; S26 D6.2 +25; S26 D6.2 -25; S30 D4.1 -25; S30 D4.3 -25; S30 D6.1 -25) | 0 | 17 (S01 D1.1 +25; S01 D1.3 +25; S01 D4.1 +25; S01 D5.1 +25; S01 D6.1 +25; S01 D6.2 +25; S12 D3.2 +25; S14 D6.1 +25; S16 D4.1 +25; S16 D6.1 +25; S26 D4.2 +25; S26 D4.2 -25; S26 D6.1 +25; S26 D6.1 -25; S26 D6.2 +25; S26 D6.2 -25; S28 D6.1 -25) | 11 (S01 D6.1 +25; S01 D6.2 +25; S24 D4.1 -25; S24 D5.1 -25; S24 D5.2 -25; S24 D6.1 +25; S24 D6.2 +25; S24 D6.2 -25; S26 D4.2 -25; S26 D6.1 -25; S26 D6.2 -25) | 0 | 0 |
| Incorrect: decision changed (up, down) | 51/235 (21.7%) (24 up, 27 down) | 29/168 (17.3%) [11.7%, 22.9%] (6 up, 23 down) | 11/139 (7.9%) (3 up, 8 down) | 17/168 (10.1%) [1.9%, 20.7%] (17 up, 0 down) | 19/168 (11.3%) [3.4%, 20.0%] (11 up, 8 down) | 25/49 (51.0%) [42.0%, 60.9%] (18 up, 7 down) | 18/168 (10.7%) [6.3%, 15.2%] (6 up, 12 down) |
| Incorrect: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 47 (NO 0; DG 0; skipped (full 2-point step does not fit, Q67) 47) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 119 (NO 119; DG 0) | 0 (NO 0; DG 0) |
| MSE priority floor, evidence only | 29/29; mean 1.90 | 7/7; mean 2.7143 | 2/2; mean 1 | 7/7; mean 2.7143 | 8/8; mean 2.5 | 9/9; mean 1 | 27/27; mean 0 |
| MSE exact category, evidence only | 14/29; mean 2.50 | 5/7; mean 3.2 | 2/2; mean 1 | 0/7; mean n/a | 0/8; mean n/a | 3/9; mean 1 | 24/27; mean 0.25 |

Notes:
1. The Report 5 column uses its own data (18 signals) and policy; it is a reference, not a comparison. Its decision-change rows are computed from the saved run files (own policy, not comparable).
2. Columns differ in units and aggregation; there is no column ranking.
3. Guide-based: first-pass AI codes, counts only (no intervals); the card split is the signal-model split of the arm; shift rule Q67 (2-point steps on each unit's own scale, control never shifted, wrong-value steps skipped when the full step does not fit).
4. MSE means are not comparable across columns; eligibility is each model's own no-gap cards within the card set.
5. Intervals appear only where at least 8 cards contribute tested rows; zero-width intervals are flagged in the long CSV.
6. Worst case: missing and degraded category-sensitivity are not applicable; degraded rows are degenerate (DG, = over-reporting) except where the capability rule can act (D4.1 and D4.2 both A or NA), where they are tested (section 1a item 5).
7. Inputs recoded after results existed (coding rule v2) where the v2 data files are used; verification wording only, never validation.
