# Report 5 protocol on six models. Added after cross-model outputs existed; exploratory. Reported beside the common protocol, which it does not replace.

Inputs: `results/2026-12-05-behavior-recode-11cards/s29-gap-sensitivity/inputs/scenarios_v3_signals_v2_s29gap.json`, `src/main/resources/threemodel/nhimg_card_codes_first_pass_v2.json`. Complete cards Arm 1: S01 S06 S10 S18 (4); Arm 2: S06 S10 (2). Gap card = any missing or partial-range input in the arm.

Configurations: v3 = matrix=tailored cap=75 floor=on bound=on; guide-based = primary (first-pass AI codes), flag rule (Q38), shift rule q67; v2 = v2 crosswalk=X1 policy=SHARED(D-a); weighted-average = B2 equal-dimension weights; privilege-only = B1 MAX(D4.1,D4.2,D4.3)/25; worst-case = B3 (v3 high vector).

Cell format: k/n (rate) [95% card-cluster bootstrap interval, B = 10,000, seed 20261114, only with at least 8 cards]; decision rows add (up, down). Only tested (T) rows enter rates.

## Arm 1 (primary), card set: all

| Measure | Report 5 model (reference, own data) | v3 | guide-based | v2 | weighted-average | privilege-only | worst-case |
|---|---|---|---|---|---|---|---|
| card set | 29 (29 of 30 (S02 out)) | 30 (complete 4 / gap 26) | 30 (complete 4 / gap 26; guide-based split by the signal-model inputs of this arm) | 30 (complete 4 / gap 26) | 30 (complete 4 / gap 26) | 30 (complete 4 / gap 26) | 30 (complete 4 / gap 26) |
| baseline: resolved (low level = high level) | 29/29 (100.0%) | 10/30 (33.3%) | 3/30 (10.0%) | 10/30 (33.3%) | 11/30 (36.7%) | 19/30 (63.3%) | 30/30 (100.0%) |
| baseline: v3 equals expected outputs |  | 30/30 (100.0%) | - | - | - | - | - |
| Missing: category-sensitive | 94/130 (72.3%) | 95/110 (86.4%) [78.1%, 94.2%] | 98/106 (92.5%) | 93/110 (84.6%) [69.4%, 99.0%] | 71/110 (64.6%) [48.3%, 82.0%] | 27/30 (90.0%) [80.0%, 100.0%] | not applicable |
| of which the baseline was already a range (sensitive by construction) (sub-row) |  | 61/110 | 92/106 | 64/110 | 53/110 | 1/30 | - |
| Missing: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 35/110 (31.8%) [19.3%, 45.0%] (6 up, 29 down) | 24/106 (22.6%) (3 up, 21 down) | 25/110 (22.7%) [9.4%, 38.3%] (25 up, 0 down) | 18/110 (16.4%) [5.7%, 27.9%] (18 up, 0 down) | 10/30 (33.3%) [15.6%, 53.1%] (5 up, 5 down) | 23/110 (20.9%) [8.5%, 34.2%] (23 up, 0 down) |
| Missing: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 80 (NO 80; DG 0) | 0 (NO 0; DG 0) |
| Degraded: category-sensitive | 51/130 (39.2%) | 83/110 (75.4%) [62.3%, 88.8%] | 98/109 (89.9%) | 75/110 (68.2%) [49.6%, 86.8%] | 60/110 (54.6%) [37.0%, 74.5%] | 25/30 (83.3%) [71.9%, 93.8%] | not applicable |
| Degraded: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 25/110 (22.7%) [12.8%, 33.3%] (2 up, 23 down) | 12/109 (11.0%) (0 up, 12 down) | 11/110 (10.0%) [2.7%, 20.0%] (11 up, 0 down) | 7/110 (6.4%) [0.0%, 15.4%] (7 up, 0 down) | 9/30 (30.0%) [13.8%, 48.0%] (4 up, 5 down) | 0/3 (0.0%) (0 up, 0 down) |
| Degraded: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 80 (NO 80; DG 0) | 107 (NO 0; DG 107) |
| Incorrect: category changed | 51/235 (21.7%) | 44/193 (22.8%) [18.2%, 27.5%] | 31/167 (18.6%) | 21/193 (10.9%) [5.5%, 17.5%] | 20/193 (10.4%) [3.5%, 17.9%] | 35/55 (63.6%) [54.2%, 75.5%] | 23/193 (11.9%) [7.9%, 16.1%] |
| of which under-reporting: false reassurance (sub-row) | 27/117 (23.1%) | 31/97 (32.0%) [21.6%, 42.4%] | 22/93 (23.7%) | 9/97 (9.3%) [1.9%, 19.4%] | 7/97 (7.2%) [0.0%, 18.6%] | 13/28 (46.4%) [29.0%, 69.2%] | 17/97 (17.5%) [9.7%, 26.3%] |
| of which over-reporting: unnecessary escalation (sub-row) | 24/118 (20.3%) | 13/96 (13.5%) [7.1%, 20.6%] | 9/74 (12.2%) | 12/96 (12.5%) [4.4%, 23.2%] | 13/96 (13.5%) [2.2%, 28.2%] | 22/27 (81.5%) [66.7%, 93.6%] | 6/96 (6.3%) [1.0%, 13.5%] |
| opposite-direction shifts (review) (sub-row) | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| point baseline became a range (listed) (sub-row) |  | 15 (S12 D3.2 -25; S12 D4.1 -25; S12 D6.1 -25; S13 D3.1 +25; S13 D3.2 +25; S13 D6.1 +25; S14 D4.1 -25; S14 D4.3 -25; S14 D6.2 -25; S17 D4.1 -25; S17 D6.1 -25; S26 D4.2 -25; S30 D4.1 -25; S30 D4.3 -25; S30 D6.1 -25) | 2 (S06 W -2; S06 C -2) | 14 (S11 D3.1 +25; S11 D3.1 -25; S11 D6.1 +25; S11 D6.1 -25; S11 D6.2 +25; S11 D6.2 -25; S12 D3.2 +25; S14 D6.1 +25; S16 D4.1 +25; S16 D6.1 +25; S26 D4.2 -25; S26 D6.1 -25; S26 D6.2 -25; S28 D6.1 -25) | 7 (S24 D4.1 -25; S24 D5.1 -25; S24 D5.2 -25; S24 D6.2 -25; S26 D4.2 -25; S26 D6.1 -25; S26 D6.2 -25) | 0 | 0 |
| Incorrect: decision changed (up, down) | 51/235 (21.7%) (24 up, 27 down) | 33/193 (17.1%) [12.2%, 21.8%] (8 up, 25 down) | 16/167 (9.6%) (4 up, 12 down) | 18/193 (9.3%) [3.3%, 17.8%] (14 up, 4 down) | 16/193 (8.3%) [2.2%, 15.5%] (7 up, 9 down) | 34/55 (61.8%) [53.2%, 72.9%] (22 up, 12 down) | 23/193 (11.9%) [7.9%, 16.1%] (6 up, 17 down) |
| Incorrect: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 51 (NO 0; DG 0; skipped (full 2-point step does not fit, Q67) 51) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 138 (NO 138; DG 0) | 0 (NO 0; DG 0) |
| MSE priority floor, evidence only | 29/29; mean 1.90 | 10/10; mean 2.5 | 3/3; mean 1.3333 | 10/10; mean 2.8 | 11/11; mean 2.6364 | 19/19; mean 0.9474 | 30/30; mean 0 |
| MSE exact category, evidence only | 14/29; mean 2.50 | 7/10; mean 3.1429 | 3/3; mean 2.3333 | 0/10; mean n/a | 0/11; mean n/a | 4/19; mean 1.25 | 27/30; mean 0.4444 |

## Arm 1 (primary), card set: complete

| Measure | Report 5 model (reference, own data) | v3 | guide-based | v2 | weighted-average | privilege-only | worst-case |
|---|---|---|---|---|---|---|---|
| card set | 29 (29 of 30 (S02 out)) | 4 (complete 4 / gap 0) | 4 (complete 4 / gap 0; guide-based split by the signal-model inputs of this arm) | 4 (complete 4 / gap 0) | 4 (complete 4 / gap 0) | 4 (complete 4 / gap 0) | 4 (complete 4 / gap 0) |
| baseline: resolved (low level = high level) | 29/29 (100.0%) | 4/4 (100.0%) | 1/4 (25.0%) | 4/4 (100.0%) | 4/4 (100.0%) | 4/4 (100.0%) | 4/4 (100.0%) |
| baseline: v3 equals expected outputs |  | 4/4 (100.0%) | - | - | - | - | - |
| Missing: category-sensitive | 94/130 (72.3%) | 14/24 (58.3%) | 17/19 (89.5%) | 7/24 (29.2%) | 1/24 (4.2%) | 6/6 (100.0%) | not applicable |
| of which the baseline was already a range (sensitive by construction) (sub-row) |  | 0/24 | 13/19 | 0/24 | 0/24 | 0/6 | - |
| Missing: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 10/24 (41.7%) (6 up, 4 down) | 5/19 (26.3%) (1 up, 4 down) | 3/24 (12.5%) (3 up, 0 down) | 1/24 (4.2%) (1 up, 0 down) | 1/6 (16.7%) (1 up, 0 down) | 10/24 (41.7%) (10 up, 0 down) |
| Missing: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 18 (NO 18; DG 0) | 0 (NO 0; DG 0) |
| Degraded: category-sensitive | 51/130 (39.2%) | 6/24 (25.0%) | 16/21 (76.2%) | 0/24 (0.0%) | 0/24 (0.0%) | 6/6 (100.0%) | not applicable |
| Degraded: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 4/24 (16.7%) (2 up, 2 down) | 4/21 (19.1%) (0 up, 4 down) | 0/24 (0.0%) (0 up, 0 down) | 0/24 (0.0%) (0 up, 0 down) | 1/6 (16.7%) (1 up, 0 down) | 0/0 (0 up, 0 down) |
| Degraded: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 18 (NO 18; DG 0) | 24 (NO 0; DG 24) |
| Incorrect: category changed | 51/235 (21.7%) | 6/40 (15.0%) | 6/32 (18.8%) | 0/40 (0.0%) | 0/40 (0.0%) | 8/12 (66.7%) | 6/40 (15.0%) |
| of which under-reporting: false reassurance (sub-row) | 27/117 (23.1%) | 4/19 (21.1%) | 4/15 (26.7%) | 0/19 (0.0%) | 0/19 (0.0%) | 2/6 (33.3%) | 4/19 (21.1%) |
| of which over-reporting: unnecessary escalation (sub-row) | 24/118 (20.3%) | 2/21 (9.5%) | 2/17 (11.8%) | 0/21 (0.0%) | 0/21 (0.0%) | 6/6 (100.0%) | 2/21 (9.5%) |
| opposite-direction shifts (review) (sub-row) | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| point baseline became a range (listed) (sub-row) |  | 0 | 2 (S06 W -2; S06 C -2) | 0 | 0 | 0 | 0 |
| Incorrect: decision changed (up, down) | 51/235 (21.7%) (24 up, 27 down) | 6/40 (15.0%) (2 up, 4 down) | 5/32 (15.6%) (1 up, 4 down) | 0/40 (0.0%) (0 up, 0 down) | 0/40 (0.0%) (0 up, 0 down) | 8/12 (66.7%) (6 up, 2 down) | 6/40 (15.0%) (2 up, 4 down) |
| Incorrect: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 10 (NO 0; DG 0; skipped (full 2-point step does not fit, Q67) 10) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 28 (NO 28; DG 0) | 0 (NO 0; DG 0) |
| MSE priority floor, evidence only | 29/29; mean 1.90 | 4/4; mean 2.25 | 1/1; mean 2 | 4/4; mean 2.5 | 4/4; mean 2 | 4/4; mean 1 | 4/4; mean 0 |
| MSE exact category, evidence only | 14/29; mean 2.50 | 3/4; mean 3 | 1/1; mean 5 | 0/4; mean n/a | 0/4; mean n/a | 1/4; mean 2 | 3/4; mean 1.3333 |

## Arm 1 (primary), card set: gap

| Measure | Report 5 model (reference, own data) | v3 | guide-based | v2 | weighted-average | privilege-only | worst-case |
|---|---|---|---|---|---|---|---|
| card set | 29 (29 of 30 (S02 out)) | 26 (complete 0 / gap 26) | 26 (complete 0 / gap 26; guide-based split by the signal-model inputs of this arm) | 26 (complete 0 / gap 26) | 26 (complete 0 / gap 26) | 26 (complete 0 / gap 26) | 26 (complete 0 / gap 26) |
| baseline: resolved (low level = high level) | 29/29 (100.0%) | 6/26 (23.1%) | 2/26 (7.7%) | 6/26 (23.1%) | 7/26 (26.9%) | 15/26 (57.7%) | 26/26 (100.0%) |
| baseline: v3 equals expected outputs |  | 26/26 (100.0%) | - | - | - | - | - |
| Missing: category-sensitive | 94/130 (72.3%) | 81/86 (94.2%) [89.3%, 98.6%] | 81/87 (93.1%) | 86/86 (100.0%) [100.0%, 100.0%] | 70/86 (81.4%) [67.4%, 94.7%] | 21/24 (87.5%) [75.0%, 100.0%] | not applicable |
| of which the baseline was already a range (sensitive by construction) (sub-row) |  | 61/86 | 79/87 | 64/86 | 53/86 | 1/24 | - |
| Missing: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 25/86 (29.1%) [16.3%, 43.0%] (0 up, 25 down) | 19/87 (21.8%) (2 up, 17 down) | 22/86 (25.6%) [8.3%, 44.6%] (22 up, 0 down) | 17/86 (19.8%) [6.4%, 33.3%] (17 up, 0 down) | 9/24 (37.5%) [16.7%, 59.1%] (4 up, 5 down) | 13/86 (15.1%) [3.0%, 28.6%] (13 up, 0 down) |
| Missing: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 62 (NO 62; DG 0) | 0 (NO 0; DG 0) |
| Degraded: category-sensitive | 51/130 (39.2%) | 77/86 (89.5%) [81.7%, 96.6%] | 82/88 (93.2%) | 75/86 (87.2%) [74.2%, 98.7%] | 60/86 (69.8%) [51.7%, 88.9%] | 19/24 (79.2%) [66.7%, 92.0%] | not applicable |
| Degraded: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 21/86 (24.4%) [12.8%, 36.8%] (0 up, 21 down) | 8/88 (9.1%) (0 up, 8 down) | 11/86 (12.8%) [3.6%, 24.7%] (11 up, 0 down) | 7/86 (8.1%) [0.0%, 18.9%] (7 up, 0 down) | 8/24 (33.3%) [15.4%, 52.2%] (3 up, 5 down) | 0/3 (0.0%) (0 up, 0 down) |
| Degraded: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 62 (NO 62; DG 0) | 83 (NO 0; DG 83) |
| Incorrect: category changed | 51/235 (21.7%) | 38/153 (24.8%) [19.5%, 30.1%] | 25/135 (18.5%) | 21/153 (13.7%) [7.4%, 21.1%] | 20/153 (13.1%) [4.8%, 21.6%] | 27/43 (62.8%) [52.1%, 76.3%] | 17/153 (11.1%) [6.5%, 16.4%] |
| of which under-reporting: false reassurance (sub-row) | 27/117 (23.1%) | 27/78 (34.6%) [23.3%, 45.5%] | 18/78 (23.1%) | 9/78 (11.5%) [2.4%, 23.9%] | 7/78 (9.0%) [0.0%, 22.5%] | 11/22 (50.0%) [29.6%, 73.7%] | 13/78 (16.7%) [8.8%, 25.7%] |
| of which over-reporting: unnecessary escalation (sub-row) | 24/118 (20.3%) | 11/75 (14.7%) [6.8%, 23.0%] | 7/57 (12.3%) | 12/75 (16.0%) [6.1%, 28.8%] | 13/75 (17.3%) [3.0%, 34.8%] | 16/21 (76.2%) [57.1%, 91.7%] | 4/75 (5.3%) [0.0%, 14.5%] |
| opposite-direction shifts (review) (sub-row) | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| point baseline became a range (listed) (sub-row) |  | 15 (S12 D3.2 -25; S12 D4.1 -25; S12 D6.1 -25; S13 D3.1 +25; S13 D3.2 +25; S13 D6.1 +25; S14 D4.1 -25; S14 D4.3 -25; S14 D6.2 -25; S17 D4.1 -25; S17 D6.1 -25; S26 D4.2 -25; S30 D4.1 -25; S30 D4.3 -25; S30 D6.1 -25) | 0 | 14 (S11 D3.1 +25; S11 D3.1 -25; S11 D6.1 +25; S11 D6.1 -25; S11 D6.2 +25; S11 D6.2 -25; S12 D3.2 +25; S14 D6.1 +25; S16 D4.1 +25; S16 D6.1 +25; S26 D4.2 -25; S26 D6.1 -25; S26 D6.2 -25; S28 D6.1 -25) | 7 (S24 D4.1 -25; S24 D5.1 -25; S24 D5.2 -25; S24 D6.2 -25; S26 D4.2 -25; S26 D6.1 -25; S26 D6.2 -25) | 0 | 0 |
| Incorrect: decision changed (up, down) | 51/235 (21.7%) (24 up, 27 down) | 27/153 (17.7%) [11.7%, 23.2%] (6 up, 21 down) | 11/135 (8.2%) (3 up, 8 down) | 18/153 (11.8%) [4.3%, 21.8%] (14 up, 4 down) | 16/153 (10.5%) [2.9%, 18.6%] (7 up, 9 down) | 26/43 (60.5%) [50.0%, 73.0%] (16 up, 10 down) | 17/153 (11.1%) [6.5%, 16.4%] (4 up, 13 down) |
| Incorrect: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 41 (NO 0; DG 0; skipped (full 2-point step does not fit, Q67) 41) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 110 (NO 110; DG 0) | 0 (NO 0; DG 0) |
| MSE priority floor, evidence only | 29/29; mean 1.90 | 6/6; mean 2.6667 | 2/2; mean 1 | 6/6; mean 3 | 7/7; mean 3 | 15/15; mean 0.9333 | 26/26; mean 0 |
| MSE exact category, evidence only | 14/29; mean 2.50 | 4/6; mean 3.25 | 2/2; mean 1 | 0/6; mean n/a | 0/7; mean n/a | 3/15; mean 1 | 24/26; mean 0.3333 |

## Arm 2 (sensitivity), card set: all

| Measure | Report 5 model (reference, own data) | v3 | guide-based | v2 | weighted-average | privilege-only | worst-case |
|---|---|---|---|---|---|---|---|
| card set | 29 (29 of 30 (S02 out)) | 30 (complete 2 / gap 28) | 30 (complete 2 / gap 28; guide-based split by the signal-model inputs of this arm) | 30 (complete 2 / gap 28) | 30 (complete 2 / gap 28) | 30 (complete 2 / gap 28) | 30 (complete 2 / gap 28) |
| baseline: resolved (low level = high level) | 29/29 (100.0%) | 9/30 (30.0%) | 3/30 (10.0%) | 9/30 (30.0%) | 10/30 (33.3%) | 11/30 (36.7%) | 30/30 (100.0%) |
| baseline: v3 equals expected outputs |  | 30/30 (100.0%) | - | - | - | - | - |
| Missing: category-sensitive | 94/130 (72.3%) | 97/110 (88.2%) [79.6%, 96.0%] | 98/106 (92.5%) | 99/110 (90.0%) [77.2%, 100.0%] | 83/110 (75.4%) [57.6%, 91.7%] | 27/30 (90.0%) [80.0%, 100.0%] | not applicable |
| of which the baseline was already a range (sensitive by construction) (sub-row) |  | 68/110 | 92/106 | 67/110 | 58/110 | 10/30 | - |
| Missing: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 29/110 (26.4%) [15.7%, 38.2%] (0 up, 29 down) | 24/106 (22.6%) (3 up, 21 down) | 27/110 (24.6%) [9.3%, 41.0%] (27 up, 0 down) | 25/110 (22.7%) [5.5%, 41.2%] (25 up, 0 down) | 9/30 (30.0%) [12.9%, 48.4%] (4 up, 5 down) | 25/110 (22.7%) [10.2%, 36.1%] (25 up, 0 down) |
| Missing: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 80 (NO 80; DG 0) | 0 (NO 0; DG 0) |
| Degraded: category-sensitive | 51/130 (39.2%) | 88/110 (80.0%) [67.2%, 91.8%] | 98/109 (89.9%) | 81/110 (73.6%) [56.4%, 89.6%] | 68/110 (61.8%) [45.0%, 79.6%] | 26/30 (86.7%) [75.8%, 96.7%] | not applicable |
| Degraded: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 23/110 (20.9%) [10.9%, 31.9%] (0 up, 23 down) | 12/109 (11.0%) (0 up, 12 down) | 14/110 (12.7%) [2.8%, 25.5%] (14 up, 0 down) | 10/110 (9.1%) [0.0%, 19.4%] (10 up, 0 down) | 8/30 (26.7%) [11.1%, 43.3%] (3 up, 5 down) | 0/3 (0.0%) (0 up, 0 down) |
| Degraded: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 80 (NO 80; DG 0) | 107 (NO 0; DG 107) |
| Incorrect: category changed | 51/235 (21.7%) | 44/193 (22.8%) [18.2%, 27.5%] | 31/167 (18.6%) | 21/193 (10.9%) [5.5%, 17.5%] | 20/193 (10.4%) [3.5%, 17.9%] | 35/55 (63.6%) [54.2%, 75.5%] | 21/193 (10.9%) [7.1%, 14.8%] |
| of which under-reporting: false reassurance (sub-row) | 27/117 (23.1%) | 31/97 (32.0%) [21.6%, 42.4%] | 22/93 (23.7%) | 9/97 (9.3%) [1.9%, 19.4%] | 7/97 (7.2%) [0.0%, 18.6%] | 13/28 (46.4%) [29.0%, 69.2%] | 13/97 (13.4%) [6.9%, 20.7%] |
| of which over-reporting: unnecessary escalation (sub-row) | 24/118 (20.3%) | 13/96 (13.5%) [7.1%, 20.6%] | 9/74 (12.2%) | 12/96 (12.5%) [4.4%, 23.2%] | 13/96 (13.5%) [2.2%, 28.2%] | 22/27 (81.5%) [66.7%, 93.6%] | 8/96 (8.3%) [2.5%, 15.5%] |
| opposite-direction shifts (review) (sub-row) | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| point baseline became a range (listed) (sub-row) |  | 18 (S12 D3.2 -25; S12 D4.1 -25; S12 D6.1 -25; S13 D3.1 +25; S13 D3.2 +25; S13 D6.1 +25; S14 D4.1 -25; S14 D4.3 -25; S14 D6.2 -25; S17 D4.1 -25; S17 D6.1 -25; S18 D5.2 -25; S26 D4.2 -25; S26 D6.2 +25; S26 D6.2 -25; S30 D4.1 -25; S30 D4.3 -25; S30 D6.1 -25) | 2 (S06 W -2; S06 C -2) | 17 (S01 D1.1 +25; S01 D1.3 +25; S01 D4.1 +25; S01 D5.1 +25; S01 D6.1 +25; S01 D6.2 +25; S12 D3.2 +25; S14 D6.1 +25; S16 D4.1 +25; S16 D6.1 +25; S26 D4.2 +25; S26 D4.2 -25; S26 D6.1 +25; S26 D6.1 -25; S26 D6.2 +25; S26 D6.2 -25; S28 D6.1 -25) | 11 (S01 D6.1 +25; S01 D6.2 +25; S24 D4.1 -25; S24 D5.1 -25; S24 D5.2 -25; S24 D6.1 +25; S24 D6.2 +25; S24 D6.2 -25; S26 D4.2 -25; S26 D6.1 -25; S26 D6.2 -25) | 0 | 0 |
| Incorrect: decision changed (up, down) | 51/235 (21.7%) (24 up, 27 down) | 31/193 (16.1%) [11.0%, 21.1%] (8 up, 23 down) | 16/167 (9.6%) (4 up, 12 down) | 17/193 (8.8%) [1.6%, 18.5%] (17 up, 0 down) | 19/193 (9.8%) [2.7%, 18.1%] (11 up, 8 down) | 29/55 (52.7%) [44.2%, 62.5%] (21 up, 8 down) | 21/193 (10.9%) [7.1%, 14.8%] (8 up, 13 down) |
| Incorrect: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 51 (NO 0; DG 0; skipped (full 2-point step does not fit, Q67) 51) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 138 (NO 138; DG 0) | 0 (NO 0; DG 0) |
| MSE priority floor, evidence only | 29/29; mean 1.90 | 9/9; mean 2.5556 | 3/3; mean 1.3333 | 9/9; mean 2.7778 | 10/10; mean 2.6 | 11/11; mean 1 | 30/30; mean 0 |
| MSE exact category, evidence only | 14/29; mean 2.50 | 7/9; mean 3.1429 | 3/3; mean 2.3333 | 0/9; mean n/a | 0/10; mean n/a | 4/11; mean 1.25 | 27/30; mean 0.4444 |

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
| baseline: resolved (low level = high level) | 29/29 (100.0%) | 7/28 (25.0%) | 2/28 (7.1%) | 7/28 (25.0%) | 8/28 (28.6%) | 9/28 (32.1%) | 28/28 (100.0%) |
| baseline: v3 equals expected outputs |  | 28/28 (100.0%) | - | - | - | - | - |
| Missing: category-sensitive | 94/130 (72.3%) | 91/98 (92.9%) [85.6%, 98.7%] | 90/96 (93.8%) | 97/98 (99.0%) [96.9%, 100.0%] | 83/98 (84.7%) [69.1%, 97.8%] | 24/27 (88.9%) [77.4%, 100.0%] | not applicable |
| of which the baseline was already a range (sensitive by construction) (sub-row) |  | 68/98 | 88/96 | 67/98 | 58/98 | 10/27 | - |
| Missing: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 27/98 (27.6%) [15.4%, 40.7%] (0 up, 27 down) | 20/96 (20.8%) (3 up, 17 down) | 25/98 (25.5%) [8.8%, 44.0%] (25 up, 0 down) | 25/98 (25.5%) [6.5%, 44.7%] (25 up, 0 down) | 9/27 (33.3%) [14.3%, 53.6%] (4 up, 5 down) | 21/98 (21.4%) [7.6%, 36.4%] (21 up, 0 down) |
| Missing: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 71 (NO 71; DG 0) | 0 (NO 0; DG 0) |
| Degraded: category-sensitive | 51/130 (39.2%) | 86/98 (87.8%) [79.2%, 95.7%] | 91/97 (93.8%) | 81/98 (82.7%) [67.9%, 95.3%] | 68/98 (69.4%) [52.1%, 86.7%] | 23/27 (85.2%) [73.3%, 96.3%] | not applicable |
| Degraded: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 23/98 (23.5%) [12.5%, 35.4%] (0 up, 23 down) | 8/97 (8.3%) (0 up, 8 down) | 14/98 (14.3%) [3.3%, 28.0%] (14 up, 0 down) | 10/98 (10.2%) [0.0%, 21.2%] (10 up, 0 down) | 8/27 (29.6%) [12.0%, 48.0%] (3 up, 5 down) | 0/3 (0.0%) (0 up, 0 down) |
| Degraded: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 71 (NO 71; DG 0) | 95 (NO 0; DG 95) |
| Incorrect: category changed | 51/235 (21.7%) | 42/172 (24.4%) [19.7%, 29.0%] | 27/147 (18.4%) | 21/172 (12.2%) [6.3%, 19.2%] | 20/172 (11.6%) [3.9%, 19.8%] | 31/49 (63.3%) [52.9%, 75.6%] | 19/172 (11.1%) [6.8%, 15.5%] |
| of which under-reporting: false reassurance (sub-row) | 27/117 (23.1%) | 31/86 (36.1%) [25.6%, 46.2%] | 18/83 (21.7%) | 9/86 (10.5%) [2.1%, 21.6%] | 7/86 (8.1%) [0.0%, 20.7%] | 12/25 (48.0%) [28.6%, 71.4%] | 13/86 (15.1%) [8.1%, 22.8%] |
| of which over-reporting: unnecessary escalation (sub-row) | 24/118 (20.3%) | 11/86 (12.8%) [5.8%, 20.6%] | 9/64 (14.1%) | 12/86 (14.0%) [4.9%, 25.3%] | 13/86 (15.1%) [2.6%, 30.8%] | 19/24 (79.2%) [61.9%, 92.9%] | 6/86 (7.0%) [1.2%, 14.8%] |
| opposite-direction shifts (review) (sub-row) | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| point baseline became a range (listed) (sub-row) |  | 18 (S12 D3.2 -25; S12 D4.1 -25; S12 D6.1 -25; S13 D3.1 +25; S13 D3.2 +25; S13 D6.1 +25; S14 D4.1 -25; S14 D4.3 -25; S14 D6.2 -25; S17 D4.1 -25; S17 D6.1 -25; S18 D5.2 -25; S26 D4.2 -25; S26 D6.2 +25; S26 D6.2 -25; S30 D4.1 -25; S30 D4.3 -25; S30 D6.1 -25) | 0 | 17 (S01 D1.1 +25; S01 D1.3 +25; S01 D4.1 +25; S01 D5.1 +25; S01 D6.1 +25; S01 D6.2 +25; S12 D3.2 +25; S14 D6.1 +25; S16 D4.1 +25; S16 D6.1 +25; S26 D4.2 +25; S26 D4.2 -25; S26 D6.1 +25; S26 D6.1 -25; S26 D6.2 +25; S26 D6.2 -25; S28 D6.1 -25) | 11 (S01 D6.1 +25; S01 D6.2 +25; S24 D4.1 -25; S24 D5.1 -25; S24 D5.2 -25; S24 D6.1 +25; S24 D6.2 +25; S24 D6.2 -25; S26 D4.2 -25; S26 D6.1 -25; S26 D6.2 -25) | 0 | 0 |
| Incorrect: decision changed (up, down) | 51/235 (21.7%) (24 up, 27 down) | 29/172 (16.9%) [11.1%, 22.4%] (6 up, 23 down) | 12/147 (8.2%) (4 up, 8 down) | 17/172 (9.9%) [1.9%, 20.0%] (17 up, 0 down) | 19/172 (11.1%) [3.1%, 19.4%] (11 up, 8 down) | 25/49 (51.0%) [42.0%, 60.9%] (18 up, 7 down) | 19/172 (11.1%) [6.8%, 15.5%] (6 up, 13 down) |
| Incorrect: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 47 (NO 0; DG 0; skipped (full 2-point step does not fit, Q67) 47) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 123 (NO 123; DG 0) | 0 (NO 0; DG 0) |
| MSE priority floor, evidence only | 29/29; mean 1.90 | 7/7; mean 2.7143 | 2/2; mean 1 | 7/7; mean 2.7143 | 8/8; mean 2.5 | 9/9; mean 1 | 28/28; mean 0 |
| MSE exact category, evidence only | 14/29; mean 2.50 | 5/7; mean 3.2 | 2/2; mean 1 | 0/7; mean n/a | 0/8; mean n/a | 3/9; mean 1 | 25/28; mean 0.32 |

Notes:
1. The Report 5 column uses its own data (18 signals) and policy; it is a reference, not a comparison. Its decision-change rows are computed from the saved run files (own policy, not comparable).
2. Columns differ in units and aggregation; there is no column ranking.
3. Guide-based: first-pass AI codes, counts only (no intervals); the card split is the signal-model split of the arm; shift rule Q67 (2-point steps on each unit's own scale, control never shifted, wrong-value steps skipped when the full step does not fit).
4. MSE means are not comparable across columns; eligibility is each model's own no-gap cards within the card set.
5. Intervals appear only where at least 8 cards contribute tested rows; zero-width intervals are flagged in the long CSV.
6. Worst case: missing and degraded category-sensitivity are not applicable; degraded rows are degenerate (DG, = over-reporting) except where the capability rule can act (D4.1 and D4.2 both A or NA), where they are tested (section 1a item 5).
7. Inputs recoded after results existed (coding rule v2) where the v2 data files are used; verification wording only, never validation.
