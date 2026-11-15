# Report 5 protocol on six models. Added after cross-model outputs existed; exploratory. Reported beside the common protocol, which it does not replace.

Inputs: `results/2026-11-14-v2-s29-gap-sensitivity/inputs/scenarios_v3_signals_v2_s29gap.json`, `src/main/resources/threemodel/nhimg_card_codes_first_pass_v2.json`. Complete cards Arm 1: S01 S03 S06 S10 S18 S24 (6); Arm 2: S06 S10 (2). Gap card = any missing or partial-range input in the arm.

Configurations: v3 = matrix=tailored cap=75 floor=on bound=on; guide-based = primary (first-pass AI codes), flag rule (Q38), shift rule q67; v2 = v2 crosswalk=X1 policy=SHARED(D-a); weighted-average = B2 equal-dimension weights; privilege-only = B1 MAX(D4.1,D4.2,D4.3)/25; worst-case = B3 (v3 high vector).

Cell format: k/n (rate) [95% card-cluster bootstrap interval, B = 10,000, seed 20261114, only with at least 8 cards]; decision rows add (up, down). Only tested (T) rows enter rates.

## Arm 1 (primary), card set: all

| Measure | Report 5 model (reference, own data) | v3 | guide-based | v2 | weighted-average | privilege-only | worst-case |
|---|---|---|---|---|---|---|---|
| card set | 29 (29 of 30 (S02 out)) | 30 (complete 6 / gap 24) | 30 (complete 6 / gap 24; guide-based split by the signal-model inputs of this arm) | 30 (complete 6 / gap 24) | 30 (complete 6 / gap 24) | 30 (complete 6 / gap 24) | 30 (complete 6 / gap 24) |
| baseline: resolved (low level = high level) | 29/29 (100.0%) | 12/30 (40.0%) | 3/30 (10.0%) | 13/30 (43.3%) | 15/30 (50.0%) | 19/30 (63.3%) | 30/30 (100.0%) |
| baseline: v3 equals expected outputs |  | 30/30 (100.0%) | - | - | - | - | - |
| Missing: category-sensitive | 94/130 (72.3%) | 92/110 (83.6%) [76.1%, 91.3%] | 98/106 (92.5%) | 84/110 (76.4%) [62.0%, 90.9%] | 57/110 (51.8%) [37.2%, 69.0%] | 27/30 (90.0%) [80.0%, 100.0%] | not applicable |
| of which the baseline was already a range (sensitive by construction) (sub-row) |  | 47/110 | 92/106 | 46/110 | 37/110 | 1/30 | - |
| Missing: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 35/110 (31.8%) [19.3%, 45.0%] (6 up, 29 down) | 24/106 (22.6%) (3 up, 21 down) | 34/110 (30.9%) [16.3%, 46.2%] (34 up, 0 down) | 20/110 (18.2%) [8.7%, 28.6%] (20 up, 0 down) | 10/30 (33.3%) [15.6%, 53.1%] (5 up, 5 down) | 34/110 (30.9%) [15.2%, 45.7%] (34 up, 0 down) |
| Missing: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 80 (NO 80; DG 0) | 0 (NO 0; DG 0) |
| Degraded: category-sensitive | 51/130 (39.2%) | 74/110 (67.3%) [55.0%, 81.4%] | 98/109 (89.9%) | 60/110 (54.6%) [37.9%, 74.4%] | 44/110 (40.0%) [24.8%, 58.4%] | 25/30 (83.3%) [71.9%, 93.8%] | not applicable |
| Degraded: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 25/110 (22.7%) [12.8%, 33.3%] (2 up, 23 down) | 12/109 (11.0%) (0 up, 12 down) | 14/110 (12.7%) [4.8%, 22.6%] (14 up, 0 down) | 7/110 (6.4%) [0.0%, 15.4%] (7 up, 0 down) | 9/30 (30.0%) [13.8%, 48.0%] (4 up, 5 down) | 0/3 (0.0%) (0 up, 0 down) |
| Degraded: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 80 (NO 80; DG 0) | 107 (NO 0; DG 107) |
| Incorrect: category changed | 51/235 (21.7%) | 44/193 (22.8%) [18.2%, 27.5%] | 31/167 (18.6%) | 21/193 (10.9%) [5.5%, 17.5%] | 20/193 (10.4%) [3.5%, 17.9%] | 35/55 (63.6%) [54.2%, 75.5%] | 29/193 (15.0%) [10.5%, 19.3%] |
| of which under-reporting: false reassurance (sub-row) | 27/117 (23.1%) | 31/97 (32.0%) [21.6%, 42.4%] | 22/93 (23.7%) | 9/97 (9.3%) [1.9%, 19.4%] | 7/97 (7.2%) [0.0%, 18.6%] | 13/28 (46.4%) [29.0%, 69.2%] | 18/97 (18.6%) [10.8%, 27.2%] |
| of which over-reporting: unnecessary escalation (sub-row) | 24/118 (20.3%) | 13/96 (13.5%) [7.1%, 20.6%] | 9/74 (12.2%) | 12/96 (12.5%) [4.4%, 23.2%] | 13/96 (13.5%) [2.2%, 28.2%] | 22/27 (81.5%) [66.7%, 93.6%] | 11/96 (11.5%) [3.6%, 19.5%] |
| opposite-direction shifts (review) (sub-row) | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| point baseline became a range (listed) (sub-row) |  | 15 (S12 D3.2 -25; S12 D4.1 -25; S12 D6.1 -25; S13 D3.1 +25; S13 D3.2 +25; S13 D6.1 +25; S14 D4.1 -25; S14 D4.3 -25; S14 D6.2 -25; S17 D4.1 -25; S17 D6.1 -25; S26 D4.2 -25; S30 D4.1 -25; S30 D4.3 -25; S30 D6.1 -25) | 2 (S06 W -2; S06 C -2) | 17 (S11 D3.1 +25; S11 D3.1 -25; S11 D6.1 +25; S11 D6.1 -25; S11 D6.2 +25; S11 D6.2 -25; S12 D3.2 +25; S14 D6.1 +25; S16 D4.1 +25; S16 D6.1 +25; S21 D1.1 +25; S21 D6.1 +25; S21 D6.1 -25; S26 D4.2 -25; S26 D6.1 -25; S26 D6.2 -25; S28 D6.1 -25) | 3 (S26 D4.2 -25; S26 D6.1 -25; S26 D6.2 -25) | 0 | 0 |
| Incorrect: decision changed (up, down) | 51/235 (21.7%) (24 up, 27 down) | 34/193 (17.6%) [12.5%, 22.6%] (8 up, 26 down) | 16/167 (9.6%) (4 up, 12 down) | 24/193 (12.4%) [5.7%, 21.3%] (18 up, 6 down) | 20/193 (10.4%) [3.5%, 17.9%] (3 up, 17 down) | 34/55 (61.8%) [53.2%, 72.9%] (22 up, 12 down) | 29/193 (15.0%) [10.5%, 19.3%] (11 up, 18 down) |
| Incorrect: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 51 (NO 0; DG 0; skipped (full 2-point step does not fit, Q67) 51) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 138 (NO 138; DG 0) | 0 (NO 0; DG 0) |
| MSE priority floor, evidence only | 29/29; mean 1.90 | 12/12; mean 2.4167 | 3/3; mean 1.3333 | 13/13; mean 2.6154 | 15/15; mean 2.6 | 19/19; mean 0.9474 | 30/30; mean 0 |
| MSE exact category, evidence only | 14/29; mean 2.50 | 7/12; mean 3.1429 | 3/3; mean 2.3333 | 0/13; mean n/a | 0/15; mean n/a | 4/19; mean 1.25 | 24/30; mean 0.4167 |

## Arm 1 (primary), card set: complete

| Measure | Report 5 model (reference, own data) | v3 | guide-based | v2 | weighted-average | privilege-only | worst-case |
|---|---|---|---|---|---|---|---|
| card set | 29 (29 of 30 (S02 out)) | 6 (complete 6 / gap 0) | 6 (complete 6 / gap 0; guide-based split by the signal-model inputs of this arm) | 6 (complete 6 / gap 0) | 6 (complete 6 / gap 0) | 6 (complete 6 / gap 0) | 6 (complete 6 / gap 0) |
| baseline: resolved (low level = high level) | 29/29 (100.0%) | 6/6 (100.0%) | 1/6 (16.7%) | 6/6 (100.0%) | 6/6 (100.0%) | 6/6 (100.0%) | 6/6 (100.0%) |
| baseline: v3 equals expected outputs |  | 6/6 (100.0%) | - | - | - | - | - |
| Missing: category-sensitive | 94/130 (72.3%) | 25/38 (65.8%) | 27/29 (93.1%) | 14/38 (36.8%) | 6/38 (15.8%) | 9/9 (100.0%) | not applicable |
| of which the baseline was already a range (sensitive by construction) (sub-row) |  | 0/38 | 23/29 | 0/38 | 0/38 | 0/9 | - |
| Missing: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 12/38 (31.6%) (6 up, 6 down) | 8/29 (27.6%) (1 up, 7 down) | 10/38 (26.3%) (10 up, 0 down) | 6/38 (15.8%) (6 up, 0 down) | 1/9 (11.1%) (1 up, 0 down) | 19/38 (50.0%) (19 up, 0 down) |
| Missing: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 29 (NO 29; DG 0) | 0 (NO 0; DG 0) |
| Degraded: category-sensitive | 51/130 (39.2%) | 11/38 (29.0%) | 28/33 (84.9%) | 1/38 (2.6%) | 4/38 (10.5%) | 8/9 (88.9%) | not applicable |
| Degraded: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 6/38 (15.8%) (2 up, 4 down) | 5/33 (15.2%) (0 up, 5 down) | 1/38 (2.6%) (1 up, 0 down) | 4/38 (10.5%) (4 up, 0 down) | 1/9 (11.1%) (1 up, 0 down) | 0/0 (0 up, 0 down) |
| Degraded: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 29 (NO 29; DG 0) | 38 (NO 0; DG 38) |
| Incorrect: category changed | 51/235 (21.7%) | 12/63 (19.1%) | 9/49 (18.4%) | 1/63 (1.6%) | 4/63 (6.4%) | 12/17 (70.6%) | 12/63 (19.1%) |
| of which under-reporting: false reassurance (sub-row) | 27/117 (23.1%) | 7/28 (25.0%) | 5/24 (20.8%) | 0/28 (0.0%) | 4/28 (14.3%) | 4/8 (50.0%) | 7/28 (25.0%) |
| of which over-reporting: unnecessary escalation (sub-row) | 24/118 (20.3%) | 5/35 (14.3%) | 4/25 (16.0%) | 1/35 (2.9%) | 0/35 (0.0%) | 8/9 (88.9%) | 5/35 (14.3%) |
| opposite-direction shifts (review) (sub-row) | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| point baseline became a range (listed) (sub-row) |  | 0 | 2 (S06 W -2; S06 C -2) | 0 | 0 | 0 | 0 |
| Incorrect: decision changed (up, down) | 51/235 (21.7%) (24 up, 27 down) | 12/63 (19.1%) (5 up, 7 down) | 6/49 (12.2%) (1 up, 5 down) | 1/63 (1.6%) (1 up, 0 down) | 4/63 (6.4%) (0 up, 4 down) | 12/17 (70.6%) (8 up, 4 down) | 12/63 (19.1%) (5 up, 7 down) |
| Incorrect: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 17 (NO 0; DG 0; skipped (full 2-point step does not fit, Q67) 17) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 46 (NO 46; DG 0) | 0 (NO 0; DG 0) |
| MSE priority floor, evidence only | 29/29; mean 1.90 | 6/6; mean 2.1667 | 1/1; mean 2 | 6/6; mean 2.1667 | 6/6; mean 2.5 | 6/6; mean 1 | 6/6; mean 0 |
| MSE exact category, evidence only | 14/29; mean 2.50 | 3/6; mean 3 | 1/1; mean 5 | 0/6; mean n/a | 0/6; mean n/a | 1/6; mean 2 | 3/6; mean 1.3333 |

## Arm 1 (primary), card set: gap

| Measure | Report 5 model (reference, own data) | v3 | guide-based | v2 | weighted-average | privilege-only | worst-case |
|---|---|---|---|---|---|---|---|
| card set | 29 (29 of 30 (S02 out)) | 24 (complete 0 / gap 24) | 24 (complete 0 / gap 24; guide-based split by the signal-model inputs of this arm) | 24 (complete 0 / gap 24) | 24 (complete 0 / gap 24) | 24 (complete 0 / gap 24) | 24 (complete 0 / gap 24) |
| baseline: resolved (low level = high level) | 29/29 (100.0%) | 6/24 (25.0%) | 2/24 (8.3%) | 7/24 (29.2%) | 9/24 (37.5%) | 13/24 (54.2%) | 24/24 (100.0%) |
| baseline: v3 equals expected outputs |  | 24/24 (100.0%) | - | - | - | - | - |
| Missing: category-sensitive | 94/130 (72.3%) | 67/72 (93.1%) [88.0%, 98.3%] | 71/77 (92.2%) | 70/72 (97.2%) [91.0%, 100.0%] | 51/72 (70.8%) [53.8%, 87.7%] | 18/21 (85.7%) [71.4%, 100.0%] | not applicable |
| of which the baseline was already a range (sensitive by construction) (sub-row) |  | 47/72 | 69/77 | 46/72 | 37/72 | 1/21 | - |
| Missing: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 23/72 (31.9%) [17.8%, 46.4%] (0 up, 23 down) | 16/77 (20.8%) (2 up, 14 down) | 24/72 (33.3%) [13.6%, 53.7%] (24 up, 0 down) | 14/72 (19.4%) [7.4%, 32.9%] (14 up, 0 down) | 9/21 (42.9%) [20.0%, 66.7%] (4 up, 5 down) | 15/72 (20.8%) [5.6%, 38.3%] (15 up, 0 down) |
| Missing: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 51 (NO 51; DG 0) | 0 (NO 0; DG 0) |
| Degraded: category-sensitive | 51/130 (39.2%) | 63/72 (87.5%) [79.5%, 95.6%] | 70/76 (92.1%) | 59/72 (81.9%) [67.1%, 95.5%] | 40/72 (55.6%) [35.1%, 78.1%] | 17/21 (81.0%) [66.7%, 95.0%] | not applicable |
| Degraded: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 19/72 (26.4%) [13.4%, 39.3%] (0 up, 19 down) | 7/76 (9.2%) (0 up, 7 down) | 13/72 (18.1%) [6.6%, 31.1%] (13 up, 0 down) | 3/72 (4.2%) [0.0%, 13.2%] (3 up, 0 down) | 8/21 (38.1%) [18.2%, 59.1%] (3 up, 5 down) | 0/3 (0.0%) (0 up, 0 down) |
| Degraded: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 51 (NO 51; DG 0) | 69 (NO 0; DG 69) |
| Incorrect: category changed | 51/235 (21.7%) | 32/130 (24.6%) [18.7%, 30.6%] | 22/118 (18.6%) | 20/130 (15.4%) [8.1%, 23.3%] | 16/130 (12.3%) [3.4%, 21.9%] | 23/38 (60.5%) [50.0%, 75.0%] | 17/130 (13.1%) [7.8%, 18.7%] |
| of which under-reporting: false reassurance (sub-row) | 27/117 (23.1%) | 24/69 (34.8%) [22.2%, 47.3%] | 17/69 (24.6%) | 9/69 (13.0%) [2.8%, 26.1%] | 3/69 (4.4%) [0.0%, 13.9%] | 9/20 (45.0%) [25.0%, 70.6%] | 11/69 (15.9%) [8.0%, 25.4%] |
| of which over-reporting: unnecessary escalation (sub-row) | 24/118 (20.3%) | 8/61 (13.1%) [5.8%, 21.8%] | 5/49 (10.2%) | 11/61 (18.0%) [5.8%, 32.8%] | 13/61 (21.3%) [3.8%, 40.3%] | 14/18 (77.8%) [55.6%, 94.7%] | 6/61 (9.8%) [0.0%, 20.9%] |
| opposite-direction shifts (review) (sub-row) | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| point baseline became a range (listed) (sub-row) |  | 15 (S12 D3.2 -25; S12 D4.1 -25; S12 D6.1 -25; S13 D3.1 +25; S13 D3.2 +25; S13 D6.1 +25; S14 D4.1 -25; S14 D4.3 -25; S14 D6.2 -25; S17 D4.1 -25; S17 D6.1 -25; S26 D4.2 -25; S30 D4.1 -25; S30 D4.3 -25; S30 D6.1 -25) | 0 | 17 (S11 D3.1 +25; S11 D3.1 -25; S11 D6.1 +25; S11 D6.1 -25; S11 D6.2 +25; S11 D6.2 -25; S12 D3.2 +25; S14 D6.1 +25; S16 D4.1 +25; S16 D6.1 +25; S21 D1.1 +25; S21 D6.1 +25; S21 D6.1 -25; S26 D4.2 -25; S26 D6.1 -25; S26 D6.2 -25; S28 D6.1 -25) | 3 (S26 D4.2 -25; S26 D6.1 -25; S26 D6.2 -25) | 0 | 0 |
| Incorrect: decision changed (up, down) | 51/235 (21.7%) (24 up, 27 down) | 22/130 (16.9%) [10.1%, 23.6%] (3 up, 19 down) | 10/118 (8.5%) (3 up, 7 down) | 23/130 (17.7%) [8.4%, 29.0%] (17 up, 6 down) | 16/130 (12.3%) [3.4%, 21.9%] (3 up, 13 down) | 22/38 (57.9%) [47.6%, 71.0%] (14 up, 8 down) | 17/130 (13.1%) [7.8%, 18.7%] (6 up, 11 down) |
| Incorrect: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 34 (NO 0; DG 0; skipped (full 2-point step does not fit, Q67) 34) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 92 (NO 92; DG 0) | 0 (NO 0; DG 0) |
| MSE priority floor, evidence only | 29/29; mean 1.90 | 6/6; mean 2.6667 | 2/2; mean 1 | 7/7; mean 3 | 9/9; mean 2.6667 | 13/13; mean 0.9231 | 24/24; mean 0 |
| MSE exact category, evidence only | 14/29; mean 2.50 | 4/6; mean 3.25 | 2/2; mean 1 | 0/7; mean n/a | 0/9; mean n/a | 3/13; mean 1 | 21/24; mean 0.2857 |

## Arm 2 (sensitivity), card set: all

| Measure | Report 5 model (reference, own data) | v3 | guide-based | v2 | weighted-average | privilege-only | worst-case |
|---|---|---|---|---|---|---|---|
| card set | 29 (29 of 30 (S02 out)) | 30 (complete 2 / gap 28) | 30 (complete 2 / gap 28; guide-based split by the signal-model inputs of this arm) | 30 (complete 2 / gap 28) | 30 (complete 2 / gap 28) | 30 (complete 2 / gap 28) | 30 (complete 2 / gap 28) |
| baseline: resolved (low level = high level) | 29/29 (100.0%) | 11/30 (36.7%) | 3/30 (10.0%) | 9/30 (30.0%) | 15/30 (50.0%) | 11/30 (36.7%) | 30/30 (100.0%) |
| baseline: v3 equals expected outputs |  | 30/30 (100.0%) | - | - | - | - | - |
| Missing: category-sensitive | 94/130 (72.3%) | 94/110 (85.5%) [77.4%, 93.3%] | 98/106 (92.5%) | 99/110 (90.0%) [77.2%, 100.0%] | 65/110 (59.1%) [43.0%, 76.6%] | 27/30 (90.0%) [80.0%, 100.0%] | not applicable |
| of which the baseline was already a range (sensitive by construction) (sub-row) |  | 54/110 | 92/106 | 67/110 | 37/110 | 10/30 | - |
| Missing: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 29/110 (26.4%) [15.7%, 38.2%] (0 up, 29 down) | 24/106 (22.6%) (3 up, 21 down) | 27/110 (24.6%) [9.3%, 41.0%] (27 up, 0 down) | 28/110 (25.5%) [11.7%, 40.5%] (28 up, 0 down) | 9/30 (30.0%) [12.9%, 48.4%] (4 up, 5 down) | 36/110 (32.7%) [17.0%, 47.5%] (36 up, 0 down) |
| Missing: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 80 (NO 80; DG 0) | 0 (NO 0; DG 0) |
| Degraded: category-sensitive | 51/130 (39.2%) | 79/110 (71.8%) [59.2%, 85.6%] | 98/109 (89.9%) | 81/110 (73.6%) [56.4%, 89.6%] | 47/110 (42.7%) [28.1%, 60.2%] | 26/30 (86.7%) [75.8%, 96.7%] | not applicable |
| Degraded: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 23/110 (20.9%) [10.9%, 31.9%] (0 up, 23 down) | 12/109 (11.0%) (0 up, 12 down) | 14/110 (12.7%) [2.8%, 25.5%] (14 up, 0 down) | 10/110 (9.1%) [1.0%, 18.0%] (10 up, 0 down) | 8/30 (26.7%) [11.1%, 43.3%] (3 up, 5 down) | 0/3 (0.0%) (0 up, 0 down) |
| Degraded: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 80 (NO 80; DG 0) | 107 (NO 0; DG 107) |
| Incorrect: category changed | 51/235 (21.7%) | 44/193 (22.8%) [18.2%, 27.5%] | 31/167 (18.6%) | 21/193 (10.9%) [5.5%, 17.5%] | 20/193 (10.4%) [3.5%, 17.9%] | 35/55 (63.6%) [54.2%, 75.5%] | 25/193 (13.0%) [8.5%, 17.5%] |
| of which under-reporting: false reassurance (sub-row) | 27/117 (23.1%) | 31/97 (32.0%) [21.6%, 42.4%] | 22/93 (23.7%) | 9/97 (9.3%) [1.9%, 19.4%] | 7/97 (7.2%) [0.0%, 18.6%] | 13/28 (46.4%) [29.0%, 69.2%] | 12/97 (12.4%) [6.3%, 19.2%] |
| of which over-reporting: unnecessary escalation (sub-row) | 24/118 (20.3%) | 13/96 (13.5%) [7.1%, 20.6%] | 9/74 (12.2%) | 12/96 (12.5%) [4.4%, 23.2%] | 13/96 (13.5%) [2.2%, 28.2%] | 22/27 (81.5%) [66.7%, 93.6%] | 13/96 (13.5%) [5.8%, 21.2%] |
| opposite-direction shifts (review) (sub-row) | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| point baseline became a range (listed) (sub-row) |  | 20 (S03 D4.1 -25; S03 D6.1 -25; S12 D3.2 -25; S12 D4.1 -25; S12 D6.1 -25; S13 D3.1 +25; S13 D3.2 +25; S13 D6.1 +25; S14 D4.1 -25; S14 D4.3 -25; S14 D6.2 -25; S17 D4.1 -25; S17 D6.1 -25; S18 D5.2 -25; S26 D4.2 -25; S26 D6.2 +25; S26 D6.2 -25; S30 D4.1 -25; S30 D4.3 -25; S30 D6.1 -25) | 2 (S06 W -2; S06 C -2) | 17 (S01 D1.1 +25; S01 D1.3 +25; S01 D4.1 +25; S01 D5.1 +25; S01 D6.1 +25; S01 D6.2 +25; S12 D3.2 +25; S14 D6.1 +25; S16 D4.1 +25; S16 D6.1 +25; S26 D4.2 +25; S26 D4.2 -25; S26 D6.1 +25; S26 D6.1 -25; S26 D6.2 +25; S26 D6.2 -25; S28 D6.1 -25) | 10 (S01 D6.1 +25; S01 D6.2 +25; S21 D6.1 +25; S24 D4.1 -25; S24 D5.1 -25; S24 D5.2 -25; S24 D6.2 -25; S26 D4.2 -25; S26 D6.1 -25; S26 D6.2 -25) | 0 | 0 |
| Incorrect: decision changed (up, down) | 51/235 (21.7%) (24 up, 27 down) | 32/193 (16.6%) [11.2%, 21.9%] (8 up, 24 down) | 16/167 (9.6%) (4 up, 12 down) | 25/193 (13.0%) [4.6%, 22.9%] (17 up, 8 down) | 22/193 (11.4%) [4.5%, 18.9%] (10 up, 12 down) | 29/55 (52.7%) [44.2%, 62.5%] (21 up, 8 down) | 25/193 (13.0%) [8.5%, 17.5%] (13 up, 12 down) |
| Incorrect: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 51 (NO 0; DG 0; skipped (full 2-point step does not fit, Q67) 51) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 138 (NO 138; DG 0) | 0 (NO 0; DG 0) |
| MSE priority floor, evidence only | 29/29; mean 1.90 | 11/11; mean 2.4545 | 3/3; mean 1.3333 | 9/9; mean 2.7778 | 15/15; mean 2.6 | 11/11; mean 1 | 30/30; mean 0 |
| MSE exact category, evidence only | 14/29; mean 2.50 | 7/11; mean 3.1429 | 3/3; mean 2.3333 | 0/9; mean n/a | 0/15; mean n/a | 4/11; mean 1.25 | 24/30; mean 0.4167 |

## Arm 2 (sensitivity), card set: complete

| Measure | Report 5 model (reference, own data) | v3 | guide-based | v2 | weighted-average | privilege-only | worst-case |
|---|---|---|---|---|---|---|---|
| card set | 29 (29 of 30 (S02 out)) | 2 (complete 2 / gap 0) | 2 (complete 2 / gap 0; guide-based split by the signal-model inputs of this arm) | 2 (complete 2 / gap 0) | 2 (complete 2 / gap 0) | 2 (complete 2 / gap 0) | 2 (complete 2 / gap 0) |
| baseline: resolved (low level = high level) | 29/29 (100.0%) | 2/2 (100.0%) | 1/2 (50.0%) | 2/2 (100.0%) | 2/2 (100.0%) | 2/2 (100.0%) | 2/2 (100.0%) |
| baseline: v3 equals expected outputs |  | 2/2 (100.0%) | - | - | - | - | - |
| Missing: category-sensitive | 94/130 (72.3%) | 6/12 (50.0%) | 8/10 (80.0%) | 2/12 (16.7%) | 0/12 (0.0%) | 3/3 (100.0%) | not applicable |
| of which the baseline was already a range (sensitive by construction) (sub-row) |  | 0/12 | 4/10 | 0/12 | 0/12 | 0/3 | - |
| Missing: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 2/12 (16.7%) (0 up, 2 down) | 4/10 (40.0%) (0 up, 4 down) | 2/12 (16.7%) (2 up, 0 down) | 0/12 (0.0%) (0 up, 0 down) | 0/3 (0.0%) (0 up, 0 down) | 4/12 (33.3%) (4 up, 0 down) |
| Missing: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 9 (NO 9; DG 0) | 0 (NO 0; DG 0) |
| Degraded: category-sensitive | 51/130 (39.2%) | 2/12 (16.7%) | 7/12 (58.3%) | 0/12 (0.0%) | 0/12 (0.0%) | 3/3 (100.0%) | not applicable |
| Degraded: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 0/12 (0.0%) (0 up, 0 down) | 4/12 (33.3%) (0 up, 4 down) | 0/12 (0.0%) (0 up, 0 down) | 0/12 (0.0%) (0 up, 0 down) | 0/3 (0.0%) (0 up, 0 down) | 0/0 (0 up, 0 down) |
| Degraded: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 9 (NO 9; DG 0) | 12 (NO 0; DG 12) |
| Incorrect: category changed | 51/235 (21.7%) | 2/21 (9.5%) | 4/20 (20.0%) | 0/21 (0.0%) | 0/21 (0.0%) | 4/6 (66.7%) | 2/21 (9.5%) |
| of which under-reporting: false reassurance (sub-row) | 27/117 (23.1%) | 0/11 (0.0%) | 4/10 (40.0%) | 0/11 (0.0%) | 0/11 (0.0%) | 1/3 (33.3%) | 0/11 (0.0%) |
| of which over-reporting: unnecessary escalation (sub-row) | 24/118 (20.3%) | 2/10 (20.0%) | 0/10 (0.0%) | 0/10 (0.0%) | 0/10 (0.0%) | 3/3 (100.0%) | 2/10 (20.0%) |
| opposite-direction shifts (review) (sub-row) | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| point baseline became a range (listed) (sub-row) |  | 0 | 2 (S06 W -2; S06 C -2) | 0 | 0 | 0 | 0 |
| Incorrect: decision changed (up, down) | 51/235 (21.7%) (24 up, 27 down) | 2/21 (9.5%) (2 up, 0 down) | 4/20 (20.0%) (0 up, 4 down) | 0/21 (0.0%) (0 up, 0 down) | 0/21 (0.0%) (0 up, 0 down) | 4/6 (66.7%) (3 up, 1 down) | 2/21 (9.5%) (2 up, 0 down) |
| Incorrect: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 4 (NO 0; DG 0; skipped (full 2-point step does not fit, Q67) 4) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 15 (NO 15; DG 0) | 0 (NO 0; DG 0) |
| MSE priority floor, evidence only | 29/29; mean 1.90 | 2/2; mean 2 | 1/1; mean 2 | 2/2; mean 3 | 2/2; mean 3 | 2/2; mean 1 | 2/2; mean 0 |
| MSE exact category, evidence only | 14/29; mean 2.50 | 2/2; mean 3 | 1/1; mean 5 | 0/2; mean n/a | 0/2; mean n/a | 1/2; mean 2 | 2/2; mean 2 |

## Arm 2 (sensitivity), card set: gap

| Measure | Report 5 model (reference, own data) | v3 | guide-based | v2 | weighted-average | privilege-only | worst-case |
|---|---|---|---|---|---|---|---|
| card set | 29 (29 of 30 (S02 out)) | 28 (complete 0 / gap 28) | 28 (complete 0 / gap 28; guide-based split by the signal-model inputs of this arm) | 28 (complete 0 / gap 28) | 28 (complete 0 / gap 28) | 28 (complete 0 / gap 28) | 28 (complete 0 / gap 28) |
| baseline: resolved (low level = high level) | 29/29 (100.0%) | 9/28 (32.1%) | 2/28 (7.1%) | 7/28 (25.0%) | 13/28 (46.4%) | 9/28 (32.1%) | 28/28 (100.0%) |
| baseline: v3 equals expected outputs |  | 28/28 (100.0%) | - | - | - | - | - |
| Missing: category-sensitive | 94/130 (72.3%) | 88/98 (89.8%) [83.0%, 96.3%] | 90/96 (93.8%) | 97/98 (99.0%) [96.9%, 100.0%] | 65/98 (66.3%) [50.5%, 83.3%] | 24/27 (88.9%) [77.4%, 100.0%] | not applicable |
| of which the baseline was already a range (sensitive by construction) (sub-row) |  | 54/98 | 88/96 | 67/98 | 37/98 | 10/27 | - |
| Missing: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 27/98 (27.6%) [15.4%, 40.7%] (0 up, 27 down) | 20/96 (20.8%) (3 up, 17 down) | 25/98 (25.5%) [8.8%, 44.0%] (25 up, 0 down) | 28/98 (28.6%) [13.5%, 44.4%] (28 up, 0 down) | 9/27 (33.3%) [14.3%, 53.6%] (4 up, 5 down) | 32/98 (32.7%) [15.2%, 49.5%] (32 up, 0 down) |
| Missing: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 71 (NO 71; DG 0) | 0 (NO 0; DG 0) |
| Degraded: category-sensitive | 51/130 (39.2%) | 77/98 (78.6%) [67.0%, 90.6%] | 91/97 (93.8%) | 81/98 (82.7%) [67.9%, 95.3%] | 47/98 (48.0%) [31.7%, 66.3%] | 23/27 (85.2%) [73.3%, 96.3%] | not applicable |
| Degraded: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 23/98 (23.5%) [12.5%, 35.4%] (0 up, 23 down) | 8/97 (8.3%) (0 up, 8 down) | 14/98 (14.3%) [3.3%, 28.0%] (14 up, 0 down) | 10/98 (10.2%) [1.2%, 19.8%] (10 up, 0 down) | 8/27 (29.6%) [12.0%, 48.0%] (3 up, 5 down) | 0/3 (0.0%) (0 up, 0 down) |
| Degraded: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 71 (NO 71; DG 0) | 95 (NO 0; DG 95) |
| Incorrect: category changed | 51/235 (21.7%) | 42/172 (24.4%) [19.7%, 29.0%] | 27/147 (18.4%) | 21/172 (12.2%) [6.3%, 19.2%] | 20/172 (11.6%) [3.9%, 19.8%] | 31/49 (63.3%) [52.9%, 75.6%] | 23/172 (13.4%) [8.2%, 18.5%] |
| of which under-reporting: false reassurance (sub-row) | 27/117 (23.1%) | 31/86 (36.1%) [25.6%, 46.2%] | 18/83 (21.7%) | 9/86 (10.5%) [2.1%, 21.6%] | 7/86 (8.1%) [0.0%, 20.7%] | 12/25 (48.0%) [28.6%, 71.4%] | 12/86 (14.0%) [7.3%, 21.5%] |
| of which over-reporting: unnecessary escalation (sub-row) | 24/118 (20.3%) | 11/86 (12.8%) [5.8%, 20.6%] | 9/64 (14.1%) | 12/86 (14.0%) [4.9%, 25.3%] | 13/86 (15.1%) [2.6%, 30.8%] | 19/24 (79.2%) [61.9%, 92.9%] | 11/86 (12.8%) [4.1%, 21.5%] |
| opposite-direction shifts (review) (sub-row) | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| point baseline became a range (listed) (sub-row) |  | 20 (S03 D4.1 -25; S03 D6.1 -25; S12 D3.2 -25; S12 D4.1 -25; S12 D6.1 -25; S13 D3.1 +25; S13 D3.2 +25; S13 D6.1 +25; S14 D4.1 -25; S14 D4.3 -25; S14 D6.2 -25; S17 D4.1 -25; S17 D6.1 -25; S18 D5.2 -25; S26 D4.2 -25; S26 D6.2 +25; S26 D6.2 -25; S30 D4.1 -25; S30 D4.3 -25; S30 D6.1 -25) | 0 | 17 (S01 D1.1 +25; S01 D1.3 +25; S01 D4.1 +25; S01 D5.1 +25; S01 D6.1 +25; S01 D6.2 +25; S12 D3.2 +25; S14 D6.1 +25; S16 D4.1 +25; S16 D6.1 +25; S26 D4.2 +25; S26 D4.2 -25; S26 D6.1 +25; S26 D6.1 -25; S26 D6.2 +25; S26 D6.2 -25; S28 D6.1 -25) | 10 (S01 D6.1 +25; S01 D6.2 +25; S21 D6.1 +25; S24 D4.1 -25; S24 D5.1 -25; S24 D5.2 -25; S24 D6.2 -25; S26 D4.2 -25; S26 D6.1 -25; S26 D6.2 -25) | 0 | 0 |
| Incorrect: decision changed (up, down) | 51/235 (21.7%) (24 up, 27 down) | 30/172 (17.4%) [11.4%, 23.1%] (6 up, 24 down) | 12/147 (8.2%) (4 up, 8 down) | 25/172 (14.5%) [5.6%, 25.0%] (17 up, 8 down) | 22/172 (12.8%) [5.0%, 20.8%] (10 up, 12 down) | 25/49 (51.0%) [42.0%, 60.9%] (18 up, 7 down) | 23/172 (13.4%) [8.2%, 18.5%] (11 up, 12 down) |
| Incorrect: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 47 (NO 0; DG 0; skipped (full 2-point step does not fit, Q67) 47) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 123 (NO 123; DG 0) | 0 (NO 0; DG 0) |
| MSE priority floor, evidence only | 29/29; mean 1.90 | 9/9; mean 2.5556 | 2/2; mean 1 | 7/7; mean 2.7143 | 13/13; mean 2.5385 | 9/9; mean 1 | 28/28; mean 0 |
| MSE exact category, evidence only | 14/29; mean 2.50 | 5/9; mean 3.2 | 2/2; mean 1 | 0/7; mean n/a | 0/13; mean n/a | 3/9; mean 1 | 22/28; mean 0.2727 |

Notes:
1. The Report 5 column uses its own data (18 signals) and policy; it is a reference, not a comparison. Its decision-change rows are computed from the saved run files (own policy, not comparable).
2. Columns differ in units and aggregation; there is no column ranking.
3. Guide-based: first-pass AI codes, counts only (no intervals); the card split is the signal-model split of the arm; shift rule Q67 (2-point steps on each unit's own scale, control never shifted, wrong-value steps skipped when the full step does not fit).
4. MSE means are not comparable across columns; eligibility is each model's own no-gap cards within the card set.
5. Intervals appear only where at least 8 cards contribute tested rows; zero-width intervals are flagged in the long CSV.
6. Worst case: missing and degraded category-sensitivity are not applicable; degraded rows are degenerate (DG, = over-reporting) except where the capability rule can act (D4.1 and D4.2 both A or NA), where they are tested (section 1a item 5).
7. Inputs recoded after results existed (coding rule v2) where the v2 data files are used; verification wording only, never validation.
