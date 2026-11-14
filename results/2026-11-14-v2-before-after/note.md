# Before and after the coding-rule-v2 recode: what changed (exploratory)

_Java-implementer, 2026-11-14. Facts from the saved folders only, computed by `scripts/before_after.py`. Exploratory:
the inputs were recoded after results existed, and the coder and the researcher are not blind to earlier outputs.
Every figure is verification of model behaviour on synthetic development cards S01-S30, not validation. Agreement
figures are agreement with the anchored, v3-aggregated expert review (Expert A and Expert B, equal weight), not
validation. "Before" = folders on the old inputs; "after" = the `2026-11-14-v2-*` folders. The guide-based shift
rule (Q67) also changed between the two; its effect alone is shown in `results/2026-11-14-v2-q67-rule-old-data/`._

## Counts first
| Item | Arm 1 before | Arm 1 after | Arm 2 before | Arm 2 after |
|---|---|---|---|---|
| Cells A / S / S0 / M / R / NA | 362 / 100 / 14 / 28 / 3 / 3 | 348 / 100 / 12 / 43 / 4 / 3 | 345 / 100 / 14 / 45 / 3 / 3 | 331 / 100 / 12 / 60 / 4 / 3 |
| Evidenced cells (S + S0) | 114 | 112 | 114 | 112 |
| Complete cards (no M or R) | 14 | 7 | 9 | 3 |
| v3 evidence-gap cards | 14 | 17 | 16 | 18 |
| v3 cards whose decision changed | | 1 (S29) | | 1 (S29) |
| v2 (X1/D-a) cards whose decision changed | | 7 | | 5 |
| Weighted average cards whose decision changed | | 3 | | 2 |
| Privilege only cards whose decision changed | | 5 | | 2 |
| Worst case cards whose decision changed | | 10 | | 6 |
| Guide-based cards whose decision changed (no arms) | | 0 | | 0 |

Full per-card table: `baseline_decisions_per_card.csv`; distributions: `baseline_decision_distribution.csv`; every count:
`before_after_counts.csv`.

## What changed most, and why (facts)
1. **Evidence gaps, not decisions, moved for v3.** v3 decisions changed on one card per arm (S29, which became a
   complete card and resolves Low, so its decision moved down from INVESTIGATE to MONITOR_REMEDIATE). Its levels changed
   on 10 cards in Arm 1 and 6 in Arm 2, and its gap cards rose from 14 to 17 (Arm 1). Why: most new missing cells are
   credential-mechanism and validity cells (D1.1, D1.2); on every card that gained a missing cell, v3's decision was
   already INVESTIGATE or above; the missing cell raised the upper level (for example S16, S25, S27, S28 High-High to
   High-Very high), and the range rule keeps the lowest level as the decision. S23's upper level fell (Very high to
   High) because D4.1 became supported at 50, so the capability rule no longer applies there.
2. **The worst-case model moved most.** 10 decisions changed in Arm 1 (8 up, 2 down) and 6 in Arm 2: it reads only the
   upper end, so every assumed-normal cell turned missing (19 A to M per arm) can raise it, and the five cells moved
   from missing to assumed normal can lower it. Its QWK with the expert consensus (risk, lowest end, Arm 2) moved from
   0.01 to 0.11.
3. **v2 decisions moved up on most changed cards** (Arm 1: 5 up, 2 down), because its interval bounds widen with every
   new missing cell and the shared range rule floors a gap at INVESTIGATE.
4. **v3's own Report 5 protocol set shrank** from 16 to 13 resolved Arm 1 cards (S16, S25, S27, S28 left; S29 joined).
   Missing evidence: 47/77 before, 48/67 after; degraded 29/77 before, 28/67 after; incorrect 30/134 before, 26/116
   after. Java equals the Python reference on the regenerated v2-data targets (60/60 baselines; all per-signal counts).
5. **Report 5 table, all 30 cards, Arm 1 (same code, old vs new inputs):** missing category-sensitive v3 84/114 to
   93/112, v2 77/114 to 86/112, weighted average 59/114 to 59/112; worst-case incorrect category changes 44/199 to
   29/197 (worst case now differs from v3 on gap cards). On gap cards a removal cannot narrow a range that is already
   open, so such rows count as sensitive by construction; the table reports how many (`report5_table_before_after.csv`,
   and the "baseline was already a range" sub-row in the v2 table).
6. **Change rates (common protocol, T rows, Arm 2):** v3 single-signal removal (F1) decision-change rate 0.246 to
   0.286; v3 assumed-normal-to-missing (F3a) 0 to 0.036 (12 of 331 rows; before, no such row changed a decision);
   weighted-average dimension removal (F2) 0.361 to 0.424; v2 F2 0.308 to 0.237. Guide-based single-unit removal is
   unchanged (0.226). Guide-based wrong-value shifts (F4-N-b): 200 rows to 167 and 0.080 to 0.096; this change comes
   entirely from the Q67 rule (identical on old inputs with the Q67 rule), not from the recode.
7. **MSE eligibility shrank** with the number of resolved cards: v3 Arm 1 16 to 13, v2 Arm 1 17 to 14, privilege only
   Arm 1 22 to 20; worst case and guide-based unchanged (`mse_counts_before_after.csv`).
8. **Unknown-rule swap:** decisions changed by the swap are unchanged (v3 0 in both arms; guide-based 6 in run 2, 4 in
   run 3). Cards whose v3 levels the swap changed: Arm 1 1 to 2, Arm 2 3 to 2 (`swap_cards_changed_before_after.csv`).
9. **Expert agreement (reference: Expert A and Expert B, equal weight):** v3 0.94, guide-based 0.49, weighted average
   0.15 and v2 0.18 (risk, lowest end, Arm 2) are unchanged; privilege only 0.53 to 0.50; worst case 0.01 to 0.11. The
   researcher's own ratings are shown in a separate column only (`expert_agreement_before_after.csv`); for example v3
   Arm 2 agrees with the researcher at QWK 0.79 before and after.
10. **Pattern classes:** of 410 class rows, the primary four-model rows changed in 9 (interval rule) and 8 (direction
    rule) cases; the swap-set direction-rule rows changed most (54). One primary headline moved: G5 (removal versus a
    25-point shift, Arm 2, four-model, interval rule) went from generic (all four models) to partial (v3, weighted
    average, guide-based; v2 no longer). `pattern_classes_before_after.csv` lists every row.
11. **Guide-based S04 fix (exposure 7 to 7p)** raised S04's upper likelihood mean from 8.5 to 9 and changed no level,
    decision or gap.

## Limits of this comparison (facts)
- The recode changed 38 cells per arm after results existed; S29 has been coded three times, the last two with its
  label known (arm-coding-rule-v2.md section 0).
- Before and after differ in the card sets each model resolves, so rates are over different denominators; n is shown
  in every file.
- The guide-based model's before/after differences mix the Q67 step rule with the S04 fix; the decomposition column in
  `change_rates_common_protocol.csv` separates them.
