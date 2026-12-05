# v2 (reference) on the v3 inputs: minimum sufficient evidence and assumed normal to missing

**Exploratory, post hoc. Verification of model behaviour on 30 synthetic development cards. Not validation.** Completes `results/2026-11-28-v2-on-v3-inputs/` (researcher instruction, DECISIONS.md 2026-11-29). Not committed. No model rule, parameter or default changed; nothing tuned.

Model: Report 5 model (v2 reference) on the coding-rule-v2 S01-S30 v3 cards, translated by `LabReport5Runner.map` (F17, F18). Arm 2 primary, Arm 1 side check. Code: `V2RefMseAndAssumedNormal.java` (reuses `MseAnalysis` and `PerturbationProtocol` unchanged). Tests: 441, 0 failures; v3 60/60.

## Facts

**Eligible cards.** v2 resolves 10 of 30 cards to one level (S01 S03 S06 S10 S14 S17 S18 S24 S29 S30), identical in both arms. v3 resolves 12; nine are shared (v2 only: S01; v3 only: S12 S13 S26).

**MSE (Arm 2, evidence only).** D4.3 is selectable when evidenced but v2 never reads it, so it is in no minimum set (same handling as every unread cell of the other models); it is counted in the selectable-unit mean.

| Target / rule | Achievable | Size range | Median | Mean | Essential and appearing units |
|---|---|---|---|---|---|
| Priority floor, evidence only | 10/10 | 1-2 | 2 | 1.8 | essential: D6.1 5/10, D4.1 4/10, D6.2 1/10, D2.3 1/1, D2.1 1/3; dimension D6 8/10, D4 4/10 |
| Exact category, evidence only | 6/10 (not S01 S03 S24 S29) | 2-3 | 2 | 2.33 | essential: D6.1 5/6, D4.1 3/6, D6.2 3/6, D2.3 1/1, D2.1 1/2; dimension D6 6/6, D2 2/2, D4 3/6 |
| Priority floor, assumed normal allowed | 10/10 | 1-2 | 2 | 1.8 | same sets as evidence only |
| Exact category, assumed normal allowed | 10/10 | 2-16 | 3 | 7.7 | four cards need 15-16 cells (S01, S03, S24, S29: every likelihood cell) |

Per-card sets, essential and appearing units: `java/output/v2ref_mse_cards.csv`, `v2ref_mse_sets.csv`; unit and dimension rates with intervals only where N >= 8: `v2ref_mse_rates.csv`. Arm 1 equals Arm 2 on baseline (30/30) and on status, size and every minimum set (30/30 per target and rule); only the selectable-unit lists differ (D4.3, assumed-normal counts): `arm1_vs_arm2_check.txt`.

Exact category evidence only is not achievable on four cards because evidence only turns every assumed-normal cell into missing, which widens the likelihood range upward whatever is kept (hand-worked in the tests).

**Comparison with the six models (Arm 2, evidence only; existing run, same inputs; the v1 and equal-weight averages are those models' own eligible sets, not like for like).**

| Model | Eligible | Floor achievable, sizes | Exact achievable, sizes |
|---|---|---|---|
| v2 (reference), this run | 10 | 10/10, 1-2 (mean 1.8) | 6/10, 2-3 (mean 2.33) |
| v3 | 12 | 12/12, 2-3 (mean 2.4) | 7/12, 3-4 (mean 3.1) |
| v1 | 10 | 8/10, 2-4 | 0/10 |
| Equal-weight average | 16 | 14/16, 2-4 | 0/16 |
| Privilege only | 12 | 12/12, 1 | 4/12, 1-2 |
| Worst case | 30 | 0/30 | 4/30, 2 |

## Assumed normal to missing (F3a one cell at a time, F3b all cells at once; tested rows)

| Policy | Arm | Tests | Upper level raised | Gap flag opened | Decision changed (up, down) | All at once (decision changed) |
|---|---|---|---|---|---|---|
| Shared | Arm 2 | 331 | 12% (40/331) | 12% (40/331) | 2.7% (9/331) (9, 0), all on S01 | 1/30 (S01) |
| Own | Arm 2 | 331 | 12% (40/331) | 21% (71/331) | 15% (51/331) (9, 42): S01 9 up; S03 11, S06 10, S10 10, S18 11 down | 5/30 (1 up, 4 down) |
| Shared / own | Arm 1 | 331 tested of 348 rows (17 D4.3-only rows excluded) | identical | identical | identical | identical |

The lower level never changes and the upper level is never lowered. Per-card counts: `v2ref_a2m_by_card.csv`; all rows: `v2ref_a2m_rows.csv`; summary: `v2ref_a2m_summary.csv`.

Comparison (Arm 2, existing Table VI figures): v3 331 tests, upper 21% (68), flag 15% (50), decision 4% (12, all S29), all at once 1/30; v1 331, 56%, 24%, 22%; equal-weight 331, 39%, 13%, 13%; worst case 331, 21%, n/a, 21%.

## Opinion and caution
- The own policy changes decisions down because a complete card's matrix category becomes INVESTIGATE as soon as any signal is missing; this is the model's own action rule, not a risk change. Under the shared policy, a lower decision is never produced (all changes up).
- v2's lower-than-v3 MSE sizes partly reflect a different card set and a model that reads 16 of 17 cells with a MAX rule; they are not an efficiency claim.
- Same-author recount only (`scripts/recount_a2m_and_mse.py`, `recount_stdout.txt`, ALL MATCH). Not independent.
