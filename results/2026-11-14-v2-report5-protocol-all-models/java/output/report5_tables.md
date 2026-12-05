# Report 5 protocol on six models. Added after cross-model outputs existed; exploratory. Reported beside the common protocol, which it does not replace.

Inputs: `docs/nhi-v3-reference/data/scenarios_v3_signals_v2.json`, `src/main/resources/threemodel/nhimg_card_codes_first_pass_v2.json`. Complete cards Arm 1: S01 S03 S06 S10 S18 S24 S29 (7); Arm 2: S06 S10 S29 (3). Gap card = any missing or partial-range input in the arm.

Configurations: v3 = matrix=tailored cap=75 floor=on bound=on; guide-based = primary (first-pass AI codes), flag rule (Q38), shift rule q67; v2 = v2 crosswalk=X1 policy=SHARED(D-a); weighted-average = B2 equal-dimension weights; privilege-only = B1 MAX(D4.1,D4.2,D4.3)/25; worst-case = B3 (v3 high vector).

Cell format: k/n (rate) [95% card-cluster bootstrap interval, B = 10,000, seed 20261114, only with at least 8 cards]; decision rows add (up, down). Only tested (T) rows enter rates.

## Arm 1 (primary), card set: all

| Measure | Report 5 model (reference, own data) | v3 | guide-based | v2 | weighted-average | privilege-only | worst-case |
|---|---|---|---|---|---|---|---|
| card set | 29 (29 of 30 (S02 out)) | 30 (complete 7 / gap 23) | 30 (complete 7 / gap 23; guide-based split by the signal-model inputs of this arm) | 30 (complete 7 / gap 23) | 30 (complete 7 / gap 23) | 30 (complete 7 / gap 23) | 30 (complete 7 / gap 23) |
| baseline: resolved (low level = high level) | 29/29 (100.0%) | 13/30 (43.3%) | 3/30 (10.0%) | 14/30 (46.7%) | 16/30 (53.3%) | 20/30 (66.7%) | 30/30 (100.0%) |
| baseline: v3 equals expected outputs |  | 30/30 (100.0%) | - | - | - | - | - |
| Missing: category-sensitive | 94/130 (72.3%) | 93/112 (83.0%) [75.6%, 90.5%] | 98/106 (92.5%) | 86/112 (76.8%) [62.3%, 91.2%] | 59/112 (52.7%) [38.0%, 69.8%] | 29/32 (90.6%) [80.7%, 100.0%] | not applicable |
| of which the baseline was already a range (sensitive by construction) (sub-row) |  | 45/112 | 92/106 | 44/112 | 35/112 | 1/32 | - |
| Missing: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 38/112 (33.9%) [21.4%, 47.0%] (9 up, 29 down) | 24/106 (22.6%) (3 up, 21 down) | 38/112 (33.9%) [19.1%, 49.2%] (38 up, 0 down) | 24/112 (21.4%) [10.6%, 33.0%] (24 up, 0 down) | 12/32 (37.5%) [18.2%, 57.1%] (7 up, 5 down) | 35/112 (31.3%) [15.6%, 45.8%] (35 up, 0 down) |
| Missing: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 80 (NO 80; DG 0) | 0 (NO 0; DG 0) |
| Degraded: category-sensitive | 51/130 (39.2%) | 73/112 (65.2%) [53.2%, 79.2%] | 98/109 (89.9%) | 58/112 (51.8%) [35.4%, 71.0%] | 42/112 (37.5%) [22.4%, 55.6%] | 27/32 (84.4%) [73.0%, 96.2%] | not applicable |
| Degraded: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 26/112 (23.2%) [13.5%, 33.6%] (3 up, 23 down) | 12/109 (11.0%) (0 up, 12 down) | 14/112 (12.5%) [4.7%, 22.2%] (14 up, 0 down) | 7/112 (6.3%) [0.0%, 15.2%] (7 up, 0 down) | 11/32 (34.4%) [16.7%, 52.9%] (6 up, 5 down) | 0/3 (0.0%) (0 up, 0 down) |
| Degraded: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 80 (NO 80; DG 0) | 109 (NO 0; DG 109) |
| Incorrect: category changed | 51/235 (21.7%) | 45/197 (22.8%) [18.4%, 27.4%] | 31/167 (18.6%) | 21/197 (10.7%) [5.4%, 17.2%] | 20/197 (10.2%) [3.5%, 17.6%] | 37/59 (62.7%) [53.8%, 73.6%] | 29/197 (14.7%) [10.3%, 18.9%] |
| of which under-reporting: false reassurance (sub-row) | 27/117 (23.1%) | 31/99 (31.3%) [21.1%, 41.8%] | 22/93 (23.7%) | 9/99 (9.1%) [1.9%, 19.0%] | 7/99 (7.1%) [0.0%, 18.4%] | 13/30 (43.3%) [26.5%, 64.3%] | 17/99 (17.2%) [9.4%, 25.6%] |
| of which over-reporting: unnecessary escalation (sub-row) | 24/118 (20.3%) | 14/98 (14.3%) [7.9%, 21.2%] | 9/74 (12.2%) | 12/98 (12.2%) [4.3%, 22.8%] | 13/98 (13.3%) [2.2%, 27.6%] | 24/29 (82.8%) [67.9%, 96.0%] | 12/98 (12.2%) [4.5%, 20.2%] |
| opposite-direction shifts (review) (sub-row) | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| point baseline became a range (listed) (sub-row) |  | 15 (S12 D3.2 -25; S12 D4.1 -25; S12 D6.1 -25; S13 D3.1 +25; S13 D3.2 +25; S13 D6.1 +25; S14 D4.1 -25; S14 D4.3 -25; S14 D6.2 -25; S17 D4.1 -25; S17 D6.1 -25; S26 D4.2 -25; S30 D4.1 -25; S30 D4.3 -25; S30 D6.1 -25) | 2 (S06 W -2; S06 C -2) | 17 (S11 D3.1 +25; S11 D3.1 -25; S11 D6.1 +25; S11 D6.1 -25; S11 D6.2 +25; S11 D6.2 -25; S12 D3.2 +25; S14 D6.1 +25; S16 D4.1 +25; S16 D6.1 +25; S21 D1.1 +25; S21 D6.1 +25; S21 D6.1 -25; S26 D4.2 -25; S26 D6.1 -25; S26 D6.2 -25; S28 D6.1 -25) | 3 (S26 D4.2 -25; S26 D6.1 -25; S26 D6.2 -25) | 0 | 0 |
| Incorrect: decision changed (up, down) | 51/235 (21.7%) (24 up, 27 down) | 35/197 (17.8%) [12.8%, 22.6%] (9 up, 26 down) | 16/167 (9.6%) (4 up, 12 down) | 24/197 (12.2%) [5.5%, 20.9%] (18 up, 6 down) | 20/197 (10.2%) [3.5%, 17.6%] (3 up, 17 down) | 36/59 (61.0%) [52.4%, 71.4%] (24 up, 12 down) | 29/197 (14.7%) [10.3%, 18.9%] (12 up, 17 down) |
| Incorrect: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 51 (NO 0; DG 0; skipped (full 2-point step does not fit, Q67) 51) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 138 (NO 138; DG 0) | 0 (NO 0; DG 0) |
| MSE priority floor, evidence only | 29/29; mean 1.90 | 13/13; mean 2.3846 | 3/3; mean 1.3333 | 14/14; mean 2.4286 | 16/16; mean 2.4375 | 20/20; mean 0.95 | 30/30; mean 0 |
| MSE exact category, evidence only | 14/29; mean 2.50 | 7/13; mean 3.1429 | 3/3; mean 2.3333 | 0/14; mean n/a | 0/16; mean n/a | 4/20; mean 1.25 | 23/30; mean 0.3478 |

## Arm 1 (primary), card set: complete

| Measure | Report 5 model (reference, own data) | v3 | guide-based | v2 | weighted-average | privilege-only | worst-case |
|---|---|---|---|---|---|---|---|
| card set | 29 (29 of 30 (S02 out)) | 7 (complete 7 / gap 0) | 7 (complete 7 / gap 0; guide-based split by the signal-model inputs of this arm) | 7 (complete 7 / gap 0) | 7 (complete 7 / gap 0) | 7 (complete 7 / gap 0) | 7 (complete 7 / gap 0) |
| baseline: resolved (low level = high level) | 29/29 (100.0%) | 7/7 (100.0%) | 1/7 (14.3%) | 7/7 (100.0%) | 7/7 (100.0%) | 7/7 (100.0%) | 7/7 (100.0%) |
| baseline: v3 equals expected outputs |  | 7/7 (100.0%) | - | - | - | - | - |
| Missing: category-sensitive | 94/130 (72.3%) | 28/42 (66.7%) | 30/32 (93.8%) | 18/42 (42.9%) | 10/42 (23.8%) | 11/11 (100.0%) | not applicable |
| of which the baseline was already a range (sensitive by construction) (sub-row) |  | 0/42 | 26/32 | 0/42 | 0/42 | 0/11 | - |
| Missing: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 15/42 (35.7%) (9 up, 6 down) | 8/32 (25.0%) (1 up, 7 down) | 14/42 (33.3%) (14 up, 0 down) | 10/42 (23.8%) (10 up, 0 down) | 3/11 (27.3%) (3 up, 0 down) | 22/42 (52.4%) (22 up, 0 down) |
| Missing: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 31 (NO 31; DG 0) | 0 (NO 0; DG 0) |
| Degraded: category-sensitive | 51/130 (39.2%) | 12/42 (28.6%) | 32/37 (86.5%) | 1/42 (2.4%) | 4/42 (9.5%) | 10/11 (90.9%) | not applicable |
| Degraded: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 7/42 (16.7%) (3 up, 4 down) | 5/37 (13.5%) (0 up, 5 down) | 1/42 (2.4%) (1 up, 0 down) | 4/42 (9.5%) (4 up, 0 down) | 3/11 (27.3%) (3 up, 0 down) | 0/0 (0 up, 0 down) |
| Degraded: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 31 (NO 31; DG 0) | 42 (NO 0; DG 42) |
| Incorrect: category changed | 51/235 (21.7%) | 13/71 (18.3%) | 11/57 (19.3%) | 1/71 (1.4%) | 4/71 (5.6%) | 14/21 (66.7%) | 13/71 (18.3%) |
| of which under-reporting: false reassurance (sub-row) | 27/117 (23.1%) | 7/32 (21.9%) | 6/28 (21.4%) | 0/32 (0.0%) | 4/32 (12.5%) | 4/10 (40.0%) | 7/32 (21.9%) |
| of which over-reporting: unnecessary escalation (sub-row) | 24/118 (20.3%) | 6/39 (15.4%) | 5/29 (17.2%) | 1/39 (2.6%) | 0/39 (0.0%) | 10/11 (90.9%) | 6/39 (15.4%) |
| opposite-direction shifts (review) (sub-row) | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| point baseline became a range (listed) (sub-row) |  | 0 | 2 (S06 W -2; S06 C -2) | 0 | 0 | 0 | 0 |
| Incorrect: decision changed (up, down) | 51/235 (21.7%) (24 up, 27 down) | 13/71 (18.3%) (6 up, 7 down) | 7/57 (12.3%) (2 up, 5 down) | 1/71 (1.4%) (1 up, 0 down) | 4/71 (5.6%) (0 up, 4 down) | 14/21 (66.7%) (10 up, 4 down) | 13/71 (18.3%) (6 up, 7 down) |
| Incorrect: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 17 (NO 0; DG 0; skipped (full 2-point step does not fit, Q67) 17) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 50 (NO 50; DG 0) | 0 (NO 0; DG 0) |
| MSE priority floor, evidence only | 29/29; mean 1.90 | 7/7; mean 2.1429 | 1/1; mean 2 | 7/7; mean 1.8571 | 7/7; mean 2.1429 | 7/7; mean 1 | 7/7; mean 0 |
| MSE exact category, evidence only | 14/29; mean 2.50 | 3/7; mean 3 | 1/1; mean 5 | 0/7; mean n/a | 0/7; mean n/a | 1/7; mean 2 | 3/7; mean 1.3333 |

## Arm 1 (primary), card set: gap

| Measure | Report 5 model (reference, own data) | v3 | guide-based | v2 | weighted-average | privilege-only | worst-case |
|---|---|---|---|---|---|---|---|
| card set | 29 (29 of 30 (S02 out)) | 23 (complete 0 / gap 23) | 23 (complete 0 / gap 23; guide-based split by the signal-model inputs of this arm) | 23 (complete 0 / gap 23) | 23 (complete 0 / gap 23) | 23 (complete 0 / gap 23) | 23 (complete 0 / gap 23) |
| baseline: resolved (low level = high level) | 29/29 (100.0%) | 6/23 (26.1%) | 2/23 (8.7%) | 7/23 (30.4%) | 9/23 (39.1%) | 13/23 (56.5%) | 23/23 (100.0%) |
| baseline: v3 equals expected outputs |  | 23/23 (100.0%) | - | - | - | - | - |
| Missing: category-sensitive | 94/130 (72.3%) | 65/70 (92.9%) [87.7%, 97.5%] | 68/74 (91.9%) | 68/70 (97.1%) [90.9%, 100.0%] | 49/70 (70.0%) [52.8%, 87.5%] | 18/21 (85.7%) [71.4%, 100.0%] | not applicable |
| of which the baseline was already a range (sensitive by construction) (sub-row) |  | 45/70 | 66/74 | 44/70 | 35/70 | 1/21 | - |
| Missing: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 23/70 (32.9%) [18.6%, 47.3%] (0 up, 23 down) | 16/74 (21.6%) (2 up, 14 down) | 24/70 (34.3%) [14.3%, 54.3%] (24 up, 0 down) | 14/70 (20.0%) [7.7%, 33.8%] (14 up, 0 down) | 9/21 (42.9%) [20.0%, 66.7%] (4 up, 5 down) | 13/70 (18.6%) [3.0%, 35.8%] (13 up, 0 down) |
| Missing: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 49 (NO 49; DG 0) | 0 (NO 0; DG 0) |
| Degraded: category-sensitive | 51/130 (39.2%) | 61/70 (87.1%) [79.0%, 95.4%] | 66/72 (91.7%) | 57/70 (81.4%) [66.7%, 95.2%] | 38/70 (54.3%) [33.3%, 76.7%] | 17/21 (81.0%) [66.7%, 95.0%] | not applicable |
| Degraded: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 19/70 (27.1%) [14.3%, 40.3%] (0 up, 19 down) | 7/72 (9.7%) (0 up, 7 down) | 13/70 (18.6%) [7.0%, 32.1%] (13 up, 0 down) | 3/70 (4.3%) [0.0%, 13.9%] (3 up, 0 down) | 8/21 (38.1%) [18.2%, 59.1%] (3 up, 5 down) | 0/3 (0.0%) (0 up, 0 down) |
| Degraded: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 49 (NO 49; DG 0) | 67 (NO 0; DG 67) |
| Incorrect: category changed | 51/235 (21.7%) | 32/126 (25.4%) [19.6%, 31.5%] | 20/110 (18.2%) | 20/126 (15.9%) [8.3%, 24.0%] | 16/126 (12.7%) [3.6%, 22.3%] | 23/38 (60.5%) [50.0%, 75.0%] | 16/126 (12.7%) [7.1%, 18.3%] |
| of which under-reporting: false reassurance (sub-row) | 27/117 (23.1%) | 24/67 (35.8%) [23.2%, 48.5%] | 16/65 (24.6%) | 9/67 (13.4%) [2.9%, 27.3%] | 3/67 (4.5%) [0.0%, 14.5%] | 9/20 (45.0%) [25.0%, 70.6%] | 10/67 (14.9%) [7.1%, 24.2%] |
| of which over-reporting: unnecessary escalation (sub-row) | 24/118 (20.3%) | 8/59 (13.6%) [6.1%, 22.6%] | 4/45 (8.9%) | 11/59 (18.6%) [6.4%, 33.9%] | 13/59 (22.0%) [4.4%, 41.7%] | 14/18 (77.8%) [55.6%, 94.7%] | 6/59 (10.2%) [0.0%, 21.2%] |
| opposite-direction shifts (review) (sub-row) | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| point baseline became a range (listed) (sub-row) |  | 15 (S12 D3.2 -25; S12 D4.1 -25; S12 D6.1 -25; S13 D3.1 +25; S13 D3.2 +25; S13 D6.1 +25; S14 D4.1 -25; S14 D4.3 -25; S14 D6.2 -25; S17 D4.1 -25; S17 D6.1 -25; S26 D4.2 -25; S30 D4.1 -25; S30 D4.3 -25; S30 D6.1 -25) | 0 | 17 (S11 D3.1 +25; S11 D3.1 -25; S11 D6.1 +25; S11 D6.1 -25; S11 D6.2 +25; S11 D6.2 -25; S12 D3.2 +25; S14 D6.1 +25; S16 D4.1 +25; S16 D6.1 +25; S21 D1.1 +25; S21 D6.1 +25; S21 D6.1 -25; S26 D4.2 -25; S26 D6.1 -25; S26 D6.2 -25; S28 D6.1 -25) | 3 (S26 D4.2 -25; S26 D6.1 -25; S26 D6.2 -25) | 0 | 0 |
| Incorrect: decision changed (up, down) | 51/235 (21.7%) (24 up, 27 down) | 22/126 (17.5%) [10.7%, 24.2%] (3 up, 19 down) | 9/110 (8.2%) (2 up, 7 down) | 23/126 (18.3%) [8.7%, 30.1%] (17 up, 6 down) | 16/126 (12.7%) [3.6%, 22.3%] (3 up, 13 down) | 22/38 (57.9%) [47.6%, 71.0%] (14 up, 8 down) | 16/126 (12.7%) [7.1%, 18.3%] (6 up, 10 down) |
| Incorrect: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 34 (NO 0; DG 0; skipped (full 2-point step does not fit, Q67) 34) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 88 (NO 88; DG 0) | 0 (NO 0; DG 0) |
| MSE priority floor, evidence only | 29/29; mean 1.90 | 6/6; mean 2.6667 | 2/2; mean 1 | 7/7; mean 3 | 9/9; mean 2.6667 | 13/13; mean 0.9231 | 23/23; mean 0 |
| MSE exact category, evidence only | 14/29; mean 2.50 | 4/6; mean 3.25 | 2/2; mean 1 | 0/7; mean n/a | 0/9; mean n/a | 3/13; mean 1 | 20/23; mean 0.2 |

## Arm 2 (sensitivity), card set: all

| Measure | Report 5 model (reference, own data) | v3 | guide-based | v2 | weighted-average | privilege-only | worst-case |
|---|---|---|---|---|---|---|---|
| card set | 29 (29 of 30 (S02 out)) | 30 (complete 3 / gap 27) | 30 (complete 3 / gap 27; guide-based split by the signal-model inputs of this arm) | 30 (complete 3 / gap 27) | 30 (complete 3 / gap 27) | 30 (complete 3 / gap 27) | 30 (complete 3 / gap 27) |
| baseline: resolved (low level = high level) | 29/29 (100.0%) | 12/30 (40.0%) | 3/30 (10.0%) | 10/30 (33.3%) | 16/30 (53.3%) | 12/30 (40.0%) | 30/30 (100.0%) |
| baseline: v3 equals expected outputs |  | 30/30 (100.0%) | - | - | - | - | - |
| Missing: category-sensitive | 94/130 (72.3%) | 95/112 (84.8%) [77.0%, 92.6%] | 98/106 (92.5%) | 101/112 (90.2%) [77.5%, 100.0%] | 67/112 (59.8%) [44.0%, 77.1%] | 29/32 (90.6%) [80.7%, 100.0%] | not applicable |
| of which the baseline was already a range (sensitive by construction) (sub-row) |  | 52/112 | 92/106 | 65/112 | 35/112 | 10/32 | - |
| Missing: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 32/112 (28.6%) [17.5%, 40.6%] (3 up, 29 down) | 24/106 (22.6%) (3 up, 21 down) | 31/112 (27.7%) [11.9%, 44.9%] (31 up, 0 down) | 32/112 (28.6%) [13.9%, 43.9%] (32 up, 0 down) | 11/32 (34.4%) [15.6%, 53.3%] (6 up, 5 down) | 37/112 (33.0%) [17.4%, 47.6%] (37 up, 0 down) |
| Missing: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 80 (NO 80; DG 0) | 0 (NO 0; DG 0) |
| Degraded: category-sensitive | 51/130 (39.2%) | 78/112 (69.6%) [57.1%, 83.2%] | 98/109 (89.9%) | 79/112 (70.5%) [53.2%, 87.1%] | 45/112 (40.2%) [25.6%, 57.6%] | 28/32 (87.5%) [76.5%, 96.9%] | not applicable |
| Degraded: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 24/112 (21.4%) [11.6%, 32.2%] (1 up, 23 down) | 12/109 (11.0%) (0 up, 12 down) | 14/112 (12.5%) [2.7%, 25.0%] (14 up, 0 down) | 10/112 (8.9%) [1.0%, 17.7%] (10 up, 0 down) | 10/32 (31.3%) [13.9%, 48.6%] (5 up, 5 down) | 0/3 (0.0%) (0 up, 0 down) |
| Degraded: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 80 (NO 80; DG 0) | 109 (NO 0; DG 109) |
| Incorrect: category changed | 51/235 (21.7%) | 45/197 (22.8%) [18.4%, 27.4%] | 31/167 (18.6%) | 21/197 (10.7%) [5.4%, 17.2%] | 20/197 (10.2%) [3.5%, 17.6%] | 37/59 (62.7%) [53.8%, 73.6%] | 25/197 (12.7%) [8.3%, 17.1%] |
| of which under-reporting: false reassurance (sub-row) | 27/117 (23.1%) | 31/99 (31.3%) [21.1%, 41.8%] | 22/93 (23.7%) | 9/99 (9.1%) [1.9%, 19.0%] | 7/99 (7.1%) [0.0%, 18.4%] | 13/30 (43.3%) [26.5%, 64.3%] | 11/99 (11.1%) [5.4%, 17.7%] |
| of which over-reporting: unnecessary escalation (sub-row) | 24/118 (20.3%) | 14/98 (14.3%) [7.9%, 21.2%] | 9/74 (12.2%) | 12/98 (12.2%) [4.3%, 22.8%] | 13/98 (13.3%) [2.2%, 27.6%] | 24/29 (82.8%) [67.9%, 96.0%] | 14/98 (14.3%) [6.6%, 21.8%] |
| opposite-direction shifts (review) (sub-row) | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| point baseline became a range (listed) (sub-row) |  | 20 (S03 D4.1 -25; S03 D6.1 -25; S12 D3.2 -25; S12 D4.1 -25; S12 D6.1 -25; S13 D3.1 +25; S13 D3.2 +25; S13 D6.1 +25; S14 D4.1 -25; S14 D4.3 -25; S14 D6.2 -25; S17 D4.1 -25; S17 D6.1 -25; S18 D5.2 -25; S26 D4.2 -25; S26 D6.2 +25; S26 D6.2 -25; S30 D4.1 -25; S30 D4.3 -25; S30 D6.1 -25) | 2 (S06 W -2; S06 C -2) | 17 (S01 D1.1 +25; S01 D1.3 +25; S01 D4.1 +25; S01 D5.1 +25; S01 D6.1 +25; S01 D6.2 +25; S12 D3.2 +25; S14 D6.1 +25; S16 D4.1 +25; S16 D6.1 +25; S26 D4.2 +25; S26 D4.2 -25; S26 D6.1 +25; S26 D6.1 -25; S26 D6.2 +25; S26 D6.2 -25; S28 D6.1 -25) | 10 (S01 D6.1 +25; S01 D6.2 +25; S21 D6.1 +25; S24 D4.1 -25; S24 D5.1 -25; S24 D5.2 -25; S24 D6.2 -25; S26 D4.2 -25; S26 D6.1 -25; S26 D6.2 -25) | 0 | 0 |
| Incorrect: decision changed (up, down) | 51/235 (21.7%) (24 up, 27 down) | 33/197 (16.8%) [11.6%, 21.9%] (9 up, 24 down) | 16/167 (9.6%) (4 up, 12 down) | 25/197 (12.7%) [4.4%, 22.5%] (17 up, 8 down) | 22/197 (11.2%) [4.4%, 18.5%] (10 up, 12 down) | 31/59 (52.5%) [44.6%, 61.4%] (23 up, 8 down) | 25/197 (12.7%) [8.3%, 17.1%] (14 up, 11 down) |
| Incorrect: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 51 (NO 0; DG 0; skipped (full 2-point step does not fit, Q67) 51) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 138 (NO 138; DG 0) | 0 (NO 0; DG 0) |
| MSE priority floor, evidence only | 29/29; mean 1.90 | 12/12; mean 2.4167 | 3/3; mean 1.3333 | 10/10; mean 2.5 | 16/16; mean 2.4375 | 12/12; mean 1 | 30/30; mean 0 |
| MSE exact category, evidence only | 14/29; mean 2.50 | 7/12; mean 3.1429 | 3/3; mean 2.3333 | 0/10; mean n/a | 0/16; mean n/a | 4/12; mean 1.25 | 23/30; mean 0.3478 |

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
| baseline: resolved (low level = high level) | 29/29 (100.0%) | 9/27 (33.3%) | 2/27 (7.4%) | 7/27 (25.9%) | 13/27 (48.2%) | 9/27 (33.3%) | 27/27 (100.0%) |
| baseline: v3 equals expected outputs |  | 27/27 (100.0%) | - | - | - | - | - |
| Missing: category-sensitive | 94/130 (72.3%) | 86/96 (89.6%) [82.7%, 96.1%] | 87/93 (93.6%) | 95/96 (99.0%) [96.8%, 100.0%] | 63/96 (65.6%) [49.5%, 82.5%] | 24/27 (88.9%) [77.4%, 100.0%] | not applicable |
| of which the baseline was already a range (sensitive by construction) (sub-row) |  | 52/96 | 85/93 | 65/96 | 35/96 | 10/27 | - |
| Missing: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 27/96 (28.1%) [16.2%, 41.7%] (0 up, 27 down) | 20/93 (21.5%) (3 up, 17 down) | 25/96 (26.0%) [8.8%, 44.8%] (25 up, 0 down) | 28/96 (29.2%) [13.9%, 45.2%] (28 up, 0 down) | 9/27 (33.3%) [14.3%, 53.6%] (4 up, 5 down) | 30/96 (31.3%) [13.1%, 47.9%] (30 up, 0 down) |
| Missing: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 69 (NO 69; DG 0) | 0 (NO 0; DG 0) |
| Degraded: category-sensitive | 51/130 (39.2%) | 75/96 (78.1%) [66.4%, 90.2%] | 87/93 (93.6%) | 79/96 (82.3%) [67.7%, 95.0%] | 45/96 (46.9%) [30.9%, 65.1%] | 23/27 (85.2%) [73.3%, 96.3%] | not applicable |
| Degraded: decision changed (up, down) | 106/130 (81.5%) (9 up, 97 down) | 23/96 (24.0%) [13.1%, 35.9%] (0 up, 23 down) | 8/93 (8.6%) (0 up, 8 down) | 14/96 (14.6%) [3.3%, 28.8%] (14 up, 0 down) | 10/96 (10.4%) [1.2%, 20.4%] (10 up, 0 down) | 8/27 (29.6%) [12.0%, 48.0%] (3 up, 5 down) | 0/3 (0.0%) (0 up, 0 down) |
| Degraded: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 69 (NO 69; DG 0) | 93 (NO 0; DG 93) |
| Incorrect: category changed | 51/235 (21.7%) | 42/168 (25.0%) [20.3%, 29.8%] | 25/139 (18.0%) | 21/168 (12.5%) [6.5%, 19.9%] | 20/168 (11.9%) [4.2%, 20.4%] | 31/49 (63.3%) [52.9%, 75.6%] | 22/168 (13.1%) [7.9%, 18.3%] |
| of which under-reporting: false reassurance (sub-row) | 27/117 (23.1%) | 31/84 (36.9%) [26.4%, 47.0%] | 17/79 (21.5%) | 9/84 (10.7%) [2.2%, 22.2%] | 7/84 (8.3%) [0.0%, 21.4%] | 12/25 (48.0%) [28.6%, 71.4%] | 11/84 (13.1%) [6.7%, 20.5%] |
| of which over-reporting: unnecessary escalation (sub-row) | 24/118 (20.3%) | 11/84 (13.1%) [5.9%, 21.3%] | 8/60 (13.3%) | 12/84 (14.3%) [5.3%, 26.2%] | 13/84 (15.5%) [2.9%, 31.7%] | 19/24 (79.2%) [61.9%, 92.9%] | 11/84 (13.1%) [4.1%, 21.8%] |
| opposite-direction shifts (review) (sub-row) | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| point baseline became a range (listed) (sub-row) |  | 20 (S03 D4.1 -25; S03 D6.1 -25; S12 D3.2 -25; S12 D4.1 -25; S12 D6.1 -25; S13 D3.1 +25; S13 D3.2 +25; S13 D6.1 +25; S14 D4.1 -25; S14 D4.3 -25; S14 D6.2 -25; S17 D4.1 -25; S17 D6.1 -25; S18 D5.2 -25; S26 D4.2 -25; S26 D6.2 +25; S26 D6.2 -25; S30 D4.1 -25; S30 D4.3 -25; S30 D6.1 -25) | 0 | 17 (S01 D1.1 +25; S01 D1.3 +25; S01 D4.1 +25; S01 D5.1 +25; S01 D6.1 +25; S01 D6.2 +25; S12 D3.2 +25; S14 D6.1 +25; S16 D4.1 +25; S16 D6.1 +25; S26 D4.2 +25; S26 D4.2 -25; S26 D6.1 +25; S26 D6.1 -25; S26 D6.2 +25; S26 D6.2 -25; S28 D6.1 -25) | 10 (S01 D6.1 +25; S01 D6.2 +25; S21 D6.1 +25; S24 D4.1 -25; S24 D5.1 -25; S24 D5.2 -25; S24 D6.2 -25; S26 D4.2 -25; S26 D6.1 -25; S26 D6.2 -25) | 0 | 0 |
| Incorrect: decision changed (up, down) | 51/235 (21.7%) (24 up, 27 down) | 30/168 (17.9%) [12.0%, 23.8%] (6 up, 24 down) | 11/139 (7.9%) (3 up, 8 down) | 25/168 (14.9%) [5.6%, 25.8%] (17 up, 8 down) | 22/168 (13.1%) [5.5%, 21.2%] (10 up, 12 down) | 25/49 (51.0%) [42.0%, 60.9%] (18 up, 7 down) | 22/168 (13.1%) [7.9%, 18.3%] (11 up, 11 down) |
| Incorrect: rows not in rates (NO / DG / skipped) | 0 (none) | 0 (NO 0; DG 0) | 47 (NO 0; DG 0; skipped (full 2-point step does not fit, Q67) 47) | 0 (NO 0; DG 0) | 0 (NO 0; DG 0) | 119 (NO 119; DG 0) | 0 (NO 0; DG 0) |
| MSE priority floor, evidence only | 29/29; mean 1.90 | 9/9; mean 2.5556 | 2/2; mean 1 | 7/7; mean 2.7143 | 13/13; mean 2.5385 | 9/9; mean 1 | 27/27; mean 0 |
| MSE exact category, evidence only | 14/29; mean 2.50 | 5/9; mean 3.2 | 2/2; mean 1 | 0/7; mean n/a | 0/13; mean n/a | 3/9; mean 1 | 21/27; mean 0.1905 |

Notes:
1. The Report 5 column uses its own data (18 signals) and policy; it is a reference, not a comparison. Its decision-change rows are computed from the saved run files (own policy, not comparable).
2. Columns differ in units and aggregation; there is no column ranking.
3. Guide-based: first-pass AI codes, counts only (no intervals); the card split is the signal-model split of the arm; shift rule Q67 (2-point steps on each unit's own scale, control never shifted, wrong-value steps skipped when the full step does not fit).
4. MSE means are not comparable across columns; eligibility is each model's own no-gap cards within the card set.
5. Intervals appear only where at least 8 cards contribute tested rows; zero-width intervals are flagged in the long CSV.
6. Worst case: missing and degraded category-sensitivity are not applicable; degraded rows are degenerate (DG, = over-reporting) except where the capability rule can act (D4.1 and D4.2 both A or NA), where they are tested (section 1a item 5).
7. Inputs recoded after results existed (coding rule v2) where the v2 data files are used; verification wording only, never validation.
