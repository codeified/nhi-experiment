# Figures that change against the ORIGINAL (pre-recode, committed coding-rule-v2) values: 11-card behavior recode, NHIMG usage codes at original values (post hoc, exploratory)

Every figure below is copied by script from saved output files (`scripts/make_figures_md.py`, `scripts/paper_numbers.py`); nothing is typed. Arm 2 unless stated. 'Before' = the committed originals named in `run.json`; 'After' = this folder. NHIMG-only figures are all equal to the original (`nhimg_equality_check.txt`).

### A. Items computed by `scripts/paper_numbers.py` (changed only)

| Group | Item | Before | After |
|---|---|---|---|
| Table IV inputs | Arm 2 provenance counts (A S S0 M R NA) | A 331 S 100 S0 12 M 60 R 4 NA 3 | A 298 S 100 S0 12 M 93 R 4 NA 3 |
| Table IV inputs | Arm 1 provenance counts | A 348 S 100 S0 12 M 43 R 4 NA 3 | A 315 S 100 S0 12 M 76 R 4 NA 3 |
| Baseline (V-A) | v3 Arm 2 | resolved 12; decisions {'CRITICAL': 4, 'HIGH': 12, 'INVESTIGATE': 13, 'MONITOR_REMEDIATE': 1}; flagged 18 (at HIGH 6) | resolved 10; decisions {'CRITICAL': 4, 'HIGH': 12, 'INVESTIGATE': 13, 'MONITOR_REMEDIATE': 1}; flagged 20 (at HIGH 7) |
| Baseline (V-A) | equal-weight average Arm 2 | resolved 16; decisions {'INVESTIGATE': 14, 'LOW': 2, 'MONITOR_REMEDIATE': 14}; max level high end 1 | resolved 11; decisions {'INVESTIGATE': 19, 'LOW': 2, 'MONITOR_REMEDIATE': 9}; max level high end 2 |
| Baseline (V-A) | worst case Arm 2 | decisions {'CRITICAL': 19, 'HIGH': 8, 'INVESTIGATE': 2, 'MONITOR_REMEDIATE': 1} | decisions {'CRITICAL': 21, 'HIGH': 7, 'INVESTIGATE': 1, 'MONITOR_REMEDIATE': 1} |
| Table IX/XII decision changed | v3 Wrong value: T, changed, up, down | 197 tests, 33 changed (16.8%), up 9, down 24 | 197 tests, 32 changed (16.2%), up 9, down 23 |
| Table IX/XII decision changed | v3 Assumed normal to missing, one at a time: T, changed, up, down | 331 tests, 12 changed (3.6%), up 12, down 0 | 298 tests, 12 changed (4.0%), up 12, down 0 |
| Table IX/XII decision changed | v2 Wrong value: T, changed, up, down | 197 tests, 25 changed (12.7%), up 17, down 8 | 197 tests, 17 changed (8.6%), up 17, down 0 |
| Table IX/XII decision changed | v2 Assumed normal to missing, one at a time: T, changed, up, down | 331 tests, 72 changed (21.8%), up 72, down 0 | 298 tests, 72 changed (24.2%), up 72, down 0 |
| Table IX/XII decision changed | weighted-average Missing: T, changed, up, down | 112 tests, 32 changed (28.6%), up 32, down 0 | 112 tests, 29 changed (25.9%), up 29, down 0 |
| Table IX/XII decision changed | weighted-average Wrong value: T, changed, up, down | 197 tests, 22 changed (11.2%), up 10, down 12 | 197 tests, 19 changed (9.6%), up 11, down 8 |
| Table IX/XII decision changed | weighted-average Assumed normal to missing, one at a time: T, changed, up, down | 331 tests, 43 changed (13.0%), up 43, down 0 | 298 tests, 26 changed (8.7%), up 26, down 0 |
| Table IX/XII decision changed | weighted-average Assumed normal to missing, all at once: T, changed, up, down | 30 tests, 16 changed (53.3%), up 16, down 0 | 30 tests, 11 changed (36.7%), up 11, down 0 |
| Table IX/XII decision changed | B3-worst-case Missing: T, changed, up, down | 112 tests, 37 changed (33.0%), up 37, down 0 | 112 tests, 26 changed (23.2%), up 26, down 0 |
| Table IX/XII decision changed | B3-worst-case Wrong value: T, changed, up, down | 197 tests, 25 changed (12.7%), up 14, down 11 | 197 tests, 21 changed (10.7%), up 9, down 12 |
| Table IX/XII decision changed | B3-worst-case Assumed normal to missing, one at a time: T, changed, up, down | 331 tests, 68 changed (20.5%), up 68, down 0 | 298 tests, 41 changed (13.8%), up 41, down 0 |
| Table IX/XII decision changed | B3-worst-case Assumed normal to missing, all at once: T, changed, up, down | 30 tests, 7 changed (23.3%), up 7, down 0 | 30 tests, 4 changed (13.3%), up 4, down 0 |
| Table X moves | weighted-average Missing main moves | {'MONITOR_REMEDIATE>INVESTIGATE': 21, 'LOW>INVESTIGATE': 11}; S17 1 | {'MONITOR_REMEDIATE>INVESTIGATE': 18, 'LOW>INVESTIGATE': 11}; S17 0 |
| Table X moves | B3-worst-case Missing main moves | {'HIGH>CRITICAL': 21, 'INVESTIGATE>HIGH': 13, 'MONITOR_REMEDIATE>HIGH': 3}; S17 0 | {'HIGH>CRITICAL': 17, 'INVESTIGATE>HIGH': 6, 'MONITOR_REMEDIATE>HIGH': 3}; S17 0 |
| Table XI per signal | v3 resolved cards (Arm 2) | 12 | 10 |
| Table XI per signal | v3 total decision changes / tests | 65/226 | 55/175 |
| Table XI per signal | D6.1 Miss. (changed/tests; cards) | 6/12; 12 cards | 5/10; 10 cards |
| Table XI per signal | D6.1 Blur. (changed/tests; cards) | 5/12; 12 cards | 4/10; 10 cards |
| Table XI per signal | D6.1 Wrong (changed/tests; cards) | 7/20; 12 cards | 6/17; 10 cards |
| Table XI per signal | D6.1 Total (changed/tests; cards) | 18/44; 12 cards | 15/37; 10 cards |
| Table XI per signal | D4.1 Miss. (changed/tests; cards) | 5/10; 10 cards | 4/8; 8 cards |
| Table XI per signal | D4.1 Blur. (changed/tests; cards) | 5/10; 10 cards | 4/8; 8 cards |
| Table XI per signal | D4.1 Wrong (changed/tests; cards) | 5/20; 10 cards | 4/16; 8 cards |
| Table XI per signal | D4.1 Total (changed/tests; cards) | 15/40; 10 cards | 12/32; 8 cards |
| Table XI per signal | D6.2 Miss. (changed/tests; cards) | 3/12; 12 cards | 3/10; 10 cards |
| Table XI per signal | D6.2 Blur. (changed/tests; cards) | 2/12; 12 cards | 2/10; 10 cards |
| Table XI per signal | D6.2 Wrong (changed/tests; cards) | 4/23; 12 cards | 2/19; 10 cards |
| Table XI per signal | D6.2 Total (changed/tests; cards) | 9/47; 12 cards | 7/39; 10 cards |
| Table XI per signal | D5.2 Miss. (changed/tests; cards) | 1/3; 3 cards | 1/1; 1 cards |
| Table XI per signal | D5.2 Blur. (changed/tests; cards) | 1/3; 3 cards | 1/1; 1 cards |
| Table XI per signal | D5.2 Wrong (changed/tests; cards) | 2/6; 3 cards | 1/2; 1 cards |
| Table XI per signal | D5.2 Total (changed/tests; cards) | 4/12; 3 cards | 3/4; 1 cards |
| Table XI per signal | D4.2 Miss. (changed/tests; cards) | 1/4; 4 cards | 1/3; 3 cards |
| Table XI per signal | D4.2 Blur. (changed/tests; cards) | 1/4; 4 cards | 1/3; 3 cards |
| Table XI per signal | D4.2 Wrong (changed/tests; cards) | 1/7; 4 cards | 1/6; 3 cards |
| Table XI per signal | D4.2 Total (changed/tests; cards) | 3/15; 4 cards | 3/12; 3 cards |
| Table XI per signal | D1.1 Miss. (changed/tests; cards) | 0/4; 4 cards | 0/2; 2 cards |
| Table XI per signal | D1.1 Blur. (changed/tests; cards) | 0/4; 4 cards | 0/2; 2 cards |
| Table XI per signal | D1.1 Wrong (changed/tests; cards) | 0/5; 4 cards | 0/2; 2 cards |
| Table XI per signal | D1.1 Total (changed/tests; cards) | 0/13; 4 cards | 0/6; 2 cards |
| Table XI per signal | D1.2 Miss. (changed/tests; cards) | 0/1; 1 cards | 0/0; 0 cards |
| Table XI per signal | D1.2 Blur. (changed/tests; cards) | 0/1; 1 cards | 0/0; 0 cards |
| Table XI per signal | D1.2 Wrong (changed/tests; cards) | 0/1; 1 cards | 0/0; 0 cards |
| Table XI per signal | D1.2 Total (changed/tests; cards) | 0/3; 1 cards | 0/0; 0 cards |
| Table XI per signal | D5.1 Miss. (changed/tests; cards) | 0/1; 1 cards | 0/0; 0 cards |
| Table XI per signal | D5.1 Blur. (changed/tests; cards) | 0/1; 1 cards | 0/0; 0 cards |
| Table XI per signal | D5.1 Wrong (changed/tests; cards) | 1/2; 1 cards | 0/0; 0 cards |
| Table XI per signal | D5.1 Total (changed/tests; cards) | 1/4; 1 cards | 0/0; 0 cards |
| Table XI per signal | D5.3 Miss. (changed/tests; cards) | 0/1; 1 cards | 0/0; 0 cards |
| Table XI per signal | D5.3 Blur. (changed/tests; cards) | 0/1; 1 cards | 0/0; 0 cards |
| Table XI per signal | D5.3 Wrong (changed/tests; cards) | 0/1; 1 cards | 0/0; 0 cards |
| Table XI per signal | D5.3 Total (changed/tests; cards) | 0/3; 1 cards | 0/0; 0 cards |
| Table XI per signal | D6.1 Miss. (changed/tests; cards) | 6/12; 12 cards | 5/10; 10 cards |
| Table XI per signal | D6.1 Blur. (changed/tests; cards) | 5/12; 12 cards | 4/10; 10 cards |
| Table XI per signal | D6.1 Wrong (changed/tests; cards) | 7/20; 12 cards | 6/17; 10 cards |
| Table XI per signal | D6.1 Total (changed/tests; cards) | 18/44; 12 cards | 15/37; 10 cards |
| Table XI per signal | category consequence: changed/tests | 27/91 | 22/76 |
| Table XI per signal | category capability: changed/tests | 28/74 | 25/63 |
| Table XI per signal | category credential: changed/tests | 0/16 | 0/6 |
| MSE (Arm 2) | v3 priority-floor evidence-only | eligible 12, solved 12, mean size 2.42, range 2-3 | eligible 10, solved 10, mean size 2.50, range 2-3 |
| MSE (Arm 2) | v3 priority-floor assumption-inclusive | eligible 12, solved 12, mean size 2.42, range 2-3 | eligible 10, solved 10, mean size 2.50, range 2-3 |
| MSE (Arm 2) | v3 exact-category evidence-only | eligible 12, solved 7, mean size 3.14, range 3-4 | eligible 10, solved 7, mean size 3.14, range 3-4 |
| MSE (Arm 2) | v3 exact-category assumption-inclusive | eligible 12, solved 12, mean size 7.92, range 3-15 | eligible 10, solved 10, mean size 6.60, range 3-15 |
| MSE (Arm 2) | weighted-average priority-floor evidence-only | eligible 16, solved 14, mean size 2.79, range 2-4 | eligible 11, solved 9, mean size 2.89, range 2-4 |
| MSE (Arm 2) | weighted-average priority-floor assumption-inclusive | eligible 16, solved 14, mean size 2.79, range 2-4 | eligible 11, solved 9, mean size 2.89, range 2-4 |
| MSE (Arm 2) | weighted-average exact-category evidence-only | eligible 16, solved 0, mean size nan, range --- | eligible 11, solved 0, mean size nan, range --- |
| MSE (Arm 2) | weighted-average exact-category assumption-inclusive | eligible 16, solved 16, mean size 13.44, range 12-17 | eligible 11, solved 11, mean size 13.55, range 12-17 |
| MSE (Arm 2) | B3-worst-case exact-category evidence-only | eligible 30, solved 4, mean size 2.00, range 2-2 | eligible 30, solved 5, mean size 2.00, range 2-2 |
| MSE (Arm 2) | B3-worst-case exact-category assumption-inclusive | eligible 30, solved 11, mean size 9.73, range 2-15 | eligible 30, solved 9, mean size 7.44, range 2-15 |
| MSE (Arm 2) | v3 priority floor: groups and essential signals | cards 12; consequence in a minimum set on 12; capability on 8; D6.1 essential on 6; D4.1 essential on 5 | cards 10; consequence in a minimum set on 10; capability on 7; D6.1 essential on 5; D4.1 essential on 4 |
| MSE (Arm 2) | v3 exact category evidence only: not achievable cards | S03 S13 S24 S26 S29 | S13 S26 S29 |
| v2 (ref) on v3 inputs: assumed normal to missing | shared Arm 2 F3a | tests 331, upperRaised 40 (12.1%), gapOpened 40 (12.1%), decisionChanged 9 (2.7%) | tests 298, upperRaised 22 (7.4%), gapOpened 22 (7.4%), decisionChanged 9 (3.0%) |
| v2 (ref) on v3 inputs: assumed normal to missing | shared Arm 2 F3b | tests 30, upperRaised 4 (13.3%), gapOpened 4 (13.3%), decisionChanged 1 (3.3%) | tests 30, upperRaised 2 (6.7%), gapOpened 2 (6.7%), decisionChanged 1 (3.3%) |
| v2 (ref) on v3 inputs: assumed normal to missing | native Arm 2 F3a | tests 331, upperRaised 40 (12.1%), gapOpened 71 (21.4%), decisionChanged 51 (15.4%) | tests 298, upperRaised 22 (7.4%), gapOpened 53 (17.8%), decisionChanged 40 (13.4%) |
| v2 (ref) on v3 inputs: assumed normal to missing | native Arm 2 F3b | tests 30, upperRaised 4 (13.3%), gapOpened 7 (23.3%), decisionChanged 5 (16.7%) | tests 30, upperRaised 2 (6.7%), gapOpened 5 (16.7%), decisionChanged 4 (13.3%) |
| v2 (ref) on v3 inputs: MSE | Arm 2 | priority-floor evidence-only: eligible 10 solved 10 mean 1.8; priority-floor assumption-inclusive: eligible 10 solved 10 mean 1.8; exact-category evidence-only: eligible 10 solved 6 mean 2.3333; exact-category assumption-inclusive: eligible 10 solved 10 mean 7.7 | priority-floor evidence-only: eligible 8 solved 8 mean 1.875; priority-floor assumption-inclusive: eligible 8 solved 8 mean 1.875; exact-category evidence-only: eligible 8 solved 6 mean 2.3333; exact-category assumption-inclusive: eligible 8 solved 8 mean 5.75 |
| v2 (ref) on v3 inputs: Report 5 protocol | NATIVE arm2 all Missing: decision changed | 29/103 (28.2%) up 7 down 22 | 24/103 (23.3%) up 7 down 17 |
| v2 (ref) on v3 inputs: Report 5 protocol | NATIVE arm2 all Degraded: decision changed | 29/103 (28.2%) up 7 down 22 | 24/103 (23.3%) up 7 down 17 |
| v2 (ref) on v3 inputs: Report 5 protocol | NATIVE arm2 all Incorrect: decision changed | 12/183 (6.6%) up 8 down 4 | 8/183 (4.4%) up 5 down 3 |
| v2 (ref) on v3 inputs: Report 5 protocol | NATIVE arm2 all Missing: category-sensitive, point | 36/50 (72.0%) up  down  | 23/36 (63.9%) up  down  |
| v2 (ref) on v3 inputs: Report 5 protocol | NATIVE arm2 all Degraded: category-sensitive, point | 18/50 (36.0%) up  down  | 14/36 (38.9%) up  down  |
| v2 (ref) on v3 inputs: Report 5 protocol | SHARED arm2 all Missing: category-sensitive, point | 36/50 (72.0%) up  down  | 23/36 (63.9%) up  down  |
| v2 (ref) on v3 inputs: Report 5 protocol | SHARED arm2 all Degraded: category-sensitive, point | 18/50 (36.0%) up  down  | 14/36 (38.9%) up  down  |
| Expert agreement (unanchored) | v3 upper end | QWK 0.46 [0.05 to 0.67]; exact 0.43 [0.27 to 0.60]; under 0.13 [0.03 to 0.27]; over 0.43 [0.27 to 0.60]; tau-b 0.36 [0.02 to 0.63] | QWK 0.49 [0.08 to 0.69]; exact 0.47 [0.30 to 0.63]; under 0.07 [0.00 to 0.17]; over 0.47 [0.30 to 0.63]; tau-b 0.43 [0.09 to 0.67] |
| Expert agreement (unanchored) | v1 upper end | QWK 0.10 [-0.03 to 0.22]; exact 0.10 [0.00 to 0.23]; under 0.90 [0.77 to 1.00]; over 0.00 [0.00 to 0.00]; tau-b 0.23 [-0.15 to 0.56] | QWK 0.18 [-0.01 to 0.36]; exact 0.10 [0.00 to 0.23]; under 0.83 [0.70 to 0.97]; over 0.07 [0.00 to 0.17]; tau-b 0.29 [-0.06 to 0.59] |
| Expert agreement (unanchored) | Equal-weight average upper end | QWK 0.04 [0.00 to 0.10]; exact 0.00 [0.00 to 0.00]; under 1.00 [1.00 to 1.00]; over 0.00 [0.00 to 0.00]; tau-b 0.44 [0.29 to 0.66] | QWK 0.10 [0.01 to 0.20]; exact 0.00 [0.00 to 0.00]; under 1.00 [1.00 to 1.00]; over 0.00 [0.00 to 0.00]; tau-b 0.41 [0.06 to 0.69] |
| Expert agreement (unanchored) | Worst case lowest end | QWK 0.46 [0.05 to 0.67]; exact 0.43 [0.27 to 0.60]; under 0.13 [0.03 to 0.27]; over 0.43 [0.27 to 0.60]; tau-b 0.36 [0.02 to 0.63] | QWK 0.49 [0.08 to 0.69]; exact 0.47 [0.30 to 0.63]; under 0.07 [0.00 to 0.17]; over 0.47 [0.30 to 0.63]; tau-b 0.43 [0.09 to 0.67] |
| Expert agreement (unanchored) | Worst case upper end | QWK 0.46 [0.05 to 0.67]; exact 0.43 [0.27 to 0.60]; under 0.13 [0.03 to 0.27]; over 0.43 [0.27 to 0.60]; tau-b 0.36 [0.02 to 0.63] | QWK 0.49 [0.08 to 0.69]; exact 0.47 [0.30 to 0.63]; under 0.07 [0.00 to 0.17]; over 0.47 [0.30 to 0.63]; tau-b 0.43 [0.09 to 0.67] |
| Expert agreement (unanchored) | v3 Arm 1 (side check) upper end | QWK 0.53 [0.05 to 0.76]; exact 0.47 [0.30 to 0.63]; under 0.13 [0.03 to 0.27]; over 0.40 [0.23 to 0.57]; tau-b 0.37 [0.02 to 0.65] | QWK 0.55 [0.09 to 0.78]; exact 0.50 [0.33 to 0.67]; under 0.07 [0.00 to 0.17]; over 0.43 [0.27 to 0.60]; tau-b 0.44 [0.09 to 0.69] |
| Expert agreement (unanchored) | C2 v3 minus Worst case | C2, v3 minus Worst case, -0.03 [-0.24 to 0.32], 0.8920, 0.8920, no, No evidence that v3 agrees better with the two experts than this model (tentative: alpha below 0.800); this model is above v3 on the point estimate and is reported prominently with the same test, agreement with two experts; development cards; exploratory; not validation | C2, v3 minus Worst case, -0.06 [-0.26 to 0.29], 0.7392, 0.7392, no, No evidence that v3 agrees better with the two experts than this model (tentative: alpha below 0.800); this model is above v3 on the point estimate and is reported prominently with the same test, agreement with two experts; development cards; exploratory; not validation |
| Incident-pattern floor check | summary_by_model.csv rows (model, misses of 22, ...) | v3,9,0,7,0,3,0,5,3; NHIMG-based,11,0,10,0,5,0,8,3; v1,22,20,19,17,7,6,8,8; Equal-weight average,22,22,19,19,7,7,8,8; Privilege only,15,5,12,2,6,0,7,2; Worst case,0,0,0,0,0,0,3,3; expert consensus (reference, cards below High),2,n/a,2,n/a,0,n/a,2,n/a | v3,9,0,7,0,3,0,5,2; NHIMG-based,11,0,10,0,5,0,8,3; v1,22,14,19,11,7,3,8,8; Equal-weight average,22,22,19,19,7,7,8,8; Privilege only,15,5,12,2,6,0,7,2; Worst case,0,0,0,0,0,0,2,2; expert consensus (reference, cards below High),2,n/a,2,n/a,0,n/a,2,n/a |

### B. Table IX style (six models plus v2), rows with a change (columns: v3 / NHIMG-based / v1 / Equal-weight / Privilege only / Worst case / v2 (reference, own data) / v2 on v3 inputs, own policy / v2 on v3 inputs, shared policy)

- **Missing, category-sensitive, point**: v3: 72% (43/60) to 70% (32/46); Equal-weight: 42% (32/77) to 52% (29/56); v2 on v3 inputs, own policy: 72% (36/50) to 64% (23/36); v2 on v3 inputs, shared policy: 72% (36/50) to 64% (23/36)
- **Missing, decision changed (up, down)**: Equal-weight: 29% (32/112) (32, 0) to 26% (29/112) (29, 0); Worst case: 33% (37/112) (37, 0) to 23% (26/112) (26, 0); v2 on v3 inputs, own policy: 28% (29/103) (7, 22) to 23% (24/103) (7, 17)
- **Degraded, category-sensitive, point**: v3: 43% (26/60) to 46% (21/46); Equal-weight: 13% (10/77) to 18% (10/56); v2 on v3 inputs, own policy: 36% (18/50) to 39% (14/36); v2 on v3 inputs, shared policy: 36% (18/50) to 39% (14/36)
- **Degraded, decision changed (up, down)**: v2 on v3 inputs, own policy: 28% (29/103) (7, 22) to 23% (24/103) (7, 17)
- **Incorrect, category changed**: Worst case: 13% (25/197) to 11% (21/197)
- **of which false reassurance (under-reporting)**: Worst case: 11% (11/99) to 12% (12/99)
- **of which unnecessary escalation (over-reporting)**: Worst case: 14% (14/98) to 9% (9/98)
- **Incorrect, decision changed (up, down)**: v3: 17% (33/197) (9, 24) to 16% (32/197) (9, 23); v1: 13% (25/197) (17, 8) to 9% (17/197) (17, 0); Equal-weight: 11% (22/197) (10, 12) to 10% (19/197) (11, 8); Worst case: 13% (25/197) (14, 11) to 11% (21/197) (9, 12); v2 on v3 inputs, own policy: 7% (12/183) (8, 4) to 4% (8/183) (5, 3)

### C. Counts below / equal / above the consensus and consensus inside the model range (counts_below_equal_above_in_range.csv)

- **v3**: consensus_within_model_range: 26 to 28
- **v1**: consensus_within_model_range: 3 to 5
- **Worst case**: lowest_end_below_consensus: 4 to 2; lowest_end_equal: 13 to 14; lowest_end_above_consensus: 13 to 14; consensus_within_model_range: 13 to 14
- **v2 (reference) on v3 inputs, risk range**: consensus_within_model_range: 27 to 29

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

- **Worst case | lowest end**: qwk_with_consensus: 0.46 [0.05 to 0.67] to 0.49 [0.08 to 0.69]; gwet_ac2: 0.91 [0.85 to 0.95] to 0.91 [0.86 to 0.95]; exact_agreement: 0.43 [0.27 to 0.60] to 0.47 [0.30 to 0.63]; model_below_consensus_(under_triage): 0.13 [0.03 to 0.27] to 0.07 [0.00 to 0.17]; model_above_consensus_(over_triage): 0.43 [0.27 to 0.60] to 0.47 [0.30 to 0.63]; kendall_tau_b: 0.36 [0.02 to 0.63] to 0.43 [0.09 to 0.67]
- **v3 | upper end**: qwk_with_consensus: 0.46 [0.05 to 0.67] to 0.49 [0.08 to 0.69]; gwet_ac2: 0.91 [0.85 to 0.95] to 0.91 [0.86 to 0.95]; exact_agreement: 0.43 [0.27 to 0.60] to 0.47 [0.30 to 0.63]; model_below_consensus_(under_triage): 0.13 [0.03 to 0.27] to 0.07 [0.00 to 0.17]; model_above_consensus_(over_triage): 0.43 [0.27 to 0.60] to 0.47 [0.30 to 0.63]; kendall_tau_b: 0.36 [0.02 to 0.63] to 0.43 [0.09 to 0.67]
- **v1 | upper end**: qwk_with_consensus: 0.10 [-0.03 to 0.22] to 0.18 [-0.01 to 0.36]; gwet_ac2: 0.26 [0.04 to 0.51] to 0.44 [0.22 to 0.66]; model_below_consensus_(under_triage): 0.90 [0.77 to 1.00] to 0.83 [0.70 to 0.97]; model_above_consensus_(over_triage): 0.00 [0.00 to 0.00] to 0.07 [0.00 to 0.17]; kendall_tau_b: 0.23 [-0.15 to 0.56] to 0.29 [-0.06 to 0.59]
- **Equal-weight average | upper end**: qwk_with_consensus: 0.04 [0.00 to 0.10] to 0.10 [0.01 to 0.20]; gwet_ac2: 0.11 [-0.06 to 0.31] to 0.14 [-0.04 to 0.37]; kendall_tau_b: 0.44 [0.29 to 0.66] to 0.41 [0.06 to 0.69]
- **Worst case | upper end**: qwk_with_consensus: 0.46 [0.05 to 0.67] to 0.49 [0.08 to 0.69]; gwet_ac2: 0.91 [0.85 to 0.95] to 0.91 [0.86 to 0.95]; exact_agreement: 0.43 [0.27 to 0.60] to 0.47 [0.30 to 0.63]; model_below_consensus_(under_triage): 0.13 [0.03 to 0.27] to 0.07 [0.00 to 0.17]; model_above_consensus_(over_triage): 0.43 [0.27 to 0.60] to 0.47 [0.30 to 0.63]; kendall_tau_b: 0.36 [0.02 to 0.63] to 0.43 [0.09 to 0.67]
- **v3 Arm 1 (side check) | upper end**: qwk_with_consensus: 0.53 [0.05 to 0.76] to 0.55 [0.09 to 0.78]; gwet_ac2: 0.91 [0.86 to 0.95] to 0.92 [0.87 to 0.96]; exact_agreement: 0.47 [0.30 to 0.63] to 0.50 [0.33 to 0.67]; model_below_consensus_(under_triage): 0.13 [0.03 to 0.27] to 0.07 [0.00 to 0.17]; model_above_consensus_(over_triage): 0.40 [0.23 to 0.57] to 0.43 [0.27 to 0.60]; kendall_tau_b: 0.37 [0.02 to 0.65] to 0.44 [0.09 to 0.69]

### E. Confirmatory contrasts (confirmatory_C2.csv), changed rows

- **v3 minus Worst case**: estimate_[95%_CI]: -0.03 [-0.24 to 0.32] to -0.06 [-0.26 to 0.29]; bootstrap_p_two_sided: 0.8920 to 0.7392; holm_adjusted_p_(5_comparisons): 0.8920 to 0.7392

### F. Minimum sufficient evidence, coverage run (mse_counts.csv), changed rows

- **v3 | arm2 | priority-floor | evidence-only**: eligible: 12 to 10; ineligibleGap: 18 to 20; solved: 12 to 10; minSizeMedian: 2 to 2.5
- **v3 | arm2 | priority-floor | assumption-inclusive**: eligible: 12 to 10; ineligibleGap: 18 to 20; solved: 12 to 10; minSizeMedian: 2 to 2.5
- **v3 | arm2 | exact-category | evidence-only**: eligible: 12 to 10; ineligibleGap: 18 to 20; notAchievable: 5 to 3; notAchievableIds: S03 S13 S24 S26 S29 to S13 S26 S29
- **v3 | arm2 | exact-category | assumption-inclusive**: eligible: 12 to 10; ineligibleGap: 18 to 20; solved: 12 to 10; minSizeMedian: 3.5 to 3
- **weighted-average | arm2 | priority-floor | evidence-only**: eligible: 16 to 11; ineligibleGap: 14 to 19; solved: 14 to 9
- **weighted-average | arm2 | priority-floor | assumption-inclusive**: eligible: 16 to 11; ineligibleGap: 14 to 19; solved: 14 to 9
- **weighted-average | arm2 | exact-category | evidence-only**: eligible: 16 to 11; ineligibleGap: 14 to 19; notAchievable: 16 to 11; notAchievableIds: S01 S03 S06 S08 S10 S13 S14 S16 S17 S18 S21 S24 S26 S28 S29 S30 to S01 S06 S10 S13 S14 S16 S18 S24 S26 S28 S29
- **weighted-average | arm2 | exact-category | assumption-inclusive**: eligible: 16 to 11; ineligibleGap: 14 to 19; solved: 16 to 11
- **B3-worst-case | arm2 | exact-category | evidence-only**: trivial: 19 to 21; notAchievable: 7 to 4; notAchievableIds: S01 S03 S13 S23 S24 S26 S29 to S01 S13 S26 S29; solved: 4 to 5
- **B3-worst-case | arm2 | exact-category | assumption-inclusive**: trivial: 19 to 21; solved: 11 to 9; minSizeMedian: 14 to 2

### G. Incident-pattern floor check (summary_by_model.csv), changed rows

- **v3**: upper end also below High untagged8 (descriptive only) (n/8): 3 to 2
- **v1**: upper end also below High tag22 (primary) (n/22): 20 to 14; upper end also below High main19 (secondary) (n/19): 17 to 11; upper end also below High strict7 (secondary) (n/7): 6 to 3
- **Worst case**: misses untagged8 (descriptive only) (n/8): 3 to 2; upper end also below High untagged8 (descriptive only) (n/8): 3 to 2

### I. Assumed normal to missing (Table XII), perturbation_summary.csv, all units, Arm 2

- **v3 F3a**: tests 331, decisions changed 12, up 12, gap opened 50, upper changed 68  =>  tests 298, decisions changed 12, up 12, gap opened 33, upper changed 41
- **v3 F3b**: tests 30, decisions changed 1, up 1, gap opened 5, upper changed 7  =>  tests 30, decisions changed 1, up 1, gap opened 3, upper changed 4
- **weighted-average F3a**: tests 331, decisions changed 43, up 43, gap opened 43, upper changed 128  =>  tests 298, decisions changed 26, up 26, gap opened 26, upper changed 69
- **weighted-average F3b**: tests 30, decisions changed 16, up 16, gap opened 16, upper changed 30  =>  tests 30, decisions changed 11, up 11, gap opened 11, upper changed 30
- **v2 F3a**: tests 331, decisions changed 72, up 72, gap opened 78, upper changed 184  =>  tests 298, decisions changed 72, up 72, gap opened 78, upper changed 151
- **v2 F3b**: tests 30, decisions changed 9, up 9, gap opened 10, upper changed 30  =>  tests 30, decisions changed 9, up 9, gap opened 10, upper changed 27
- **v2-X2-sensitivity F3a**: tests 331, decisions changed 91, up 91, gap opened 94, upper changed 218  =>  tests 298, decisions changed 59, up 59, gap opened 62, upper changed 185
- **v2-X2-sensitivity F3b**: tests 30, decisions changed 10, up 10, gap opened 11, upper changed 30  =>  tests 30, decisions changed 7, up 7, gap opened 8, upper changed 29
- **v2-Dc-native-policy F3a**: tests 331, decisions changed 72, up 72, gap opened 78, upper changed 184  =>  tests 298, decisions changed 72, up 72, gap opened 78, upper changed 151
- **v2-Dc-native-policy F3b**: tests 30, decisions changed 9, up 9, gap opened 10, upper changed 30  =>  tests 30, decisions changed 9, up 9, gap opened 10, upper changed 27
- **B1-privilege-only F3a**: tests 27, decisions changed 3, up 3, gap opened 8, upper changed 8
- **B1-privilege-only F3b**: tests 26, decisions changed 3, up 3, gap opened 8, upper changed 8
- **B3-worst-case F3a**: tests 331, decisions changed 68, up 68, gap opened NA, upper changed 68  =>  tests 298, decisions changed 41, up 41, gap opened NA, upper changed 41
- **B3-worst-case F3b**: tests 30, decisions changed 7, up 7, gap opened NA, upper changed 7  =>  tests 30, decisions changed 4, up 4, gap opened NA, upper changed 4

### H. Exact category from evidence alone, (solved + trivial) / eligible, from mse_counts.csv (evidence-only, Arm 2)

- **v3**: 7/12 to 7/10  (changed)
- **weighted-average**: 0/16 to 0/11  (changed)
- **v2**: 0/10 to 0/10
- **B1-privilege-only**: 4/12 to 4/12
- **B3-worst-case**: 23/30 to 26/30  (changed)
