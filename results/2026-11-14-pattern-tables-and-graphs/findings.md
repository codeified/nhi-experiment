# Pattern tables and graph data: findings note (2026-11-14)

Written by the java-implementer; saved by the main session at the researcher's request (the subagent's write of
this file was refused by the tool). Content unchanged from the implementer's report.

Everything here is **exploratory** and is **verification** of model behaviour, not validation. Development data
S01-S30 only. No model was run; all numbers come from saved runs (see `run.json`). Each trend is tagged as a design
property, a data finding, or a selection/denominator effect.

## Method
- Only tested rows count. No-op, not-applicable and degenerate rows are excluded.
- A model "shows" an effect when its 95% interval excludes 0 (card-cluster bootstrap, 2000 resamples, seed
  20261114, same resamples for every model). A direction-only reading is in the `_dir` tables.
- Classes: generic = all models in the set, same direction; partial = two or three, named; model-specific = one;
  "contradicted" (plan 11.4 wording) = opposite directions.
- Not applied: the minimum effect size, the policy-free check and the Holm adjustment of plan 11.4.
- Guide-based excluded from G3 (reverse operation; plan caps G3 at partial). G5 for guide-based is an unpaired
  difference of pooled rates (its units are factors).
- Swap rows joined to the tested/no-op status of the coverage run by row key (status depends on inputs only).

## Class tables (Arm 2, interval rule)
Original three-model set: v3, guide-based, weighted average. Four-model set adds v2; the additive style counts
twice in the four-model column.

| Pattern | Four-model | Original three-model |
|---|---|---|
| Missing evidence up vs down (dimension removal) | contradicted: up in weighted average and v2, down in v3 and guide-based | contradicted |
| Assumed-normal to unknown vs dimension removal (G3) | partial, capped by the plan (v3, weighted average, v2) | partial, capped (v3, weighted average) |
| Dimension removal vs a 25-point shift (G5) | generic (all four) | generic (all three) |
| Under- vs over-reporting (G6) | model-specific (v3 only) | model-specific (v3 only) |
| Dimension whose fleet removal most lowers queue agreement (G4) | partial: D6 in v3, weighted average, v2; D4 in guide-based | partial: D6 in v3 and weighted average; D4 in guide-based |
| 15 dimension pairs (G1) | 6 partial (all v3 and v2), 8 model-specific, 1 not shown, 0 generic | 9 model-specific, 6 not shown |

- G6 under direction-only reading: contradicted (v3 and guide-based higher, weighted average lower).
- G4 Arm 1: D4 in three models and D5 in v3. G1 Arm 1 four-model: 6 partial, 6 model-specific, 3 not shown.
- Swap (three models; v2 not applicable): classes unchanged except G5 drops to partial under guide-based with v3's
  rule (gap 0.055, interval 0.00 to 0.14), and in the pairing run two G1 pairs (D2 vs D4, D2 vs D6) become partial.
- Privilege only and worst case are reference rows in `tables/pattern_effects_by_model.csv`, not in class counts.

## Findings
1. **Opposite directions (design property).** On 172 tested dimension-removal rows in Arm 2, all 34 v3 changes go
   down to Investigate; all 62 weighted-average and 53 v2 changes go up. Guide-based: 23 down and 3 up of 87.
2. **Additive models never reach High (design property plus data).** High or Critical cards of 30, Arm 2:
   weighted average 0, v2 0, privilege only 8, guide-based 11, v3 16, worst case 28. Worst case cannot prioritise.
3. **Consequence (D6) removal on the 22-card common set (selection effect on a design property).** v3: 16 of 22,
   all down, against 11 for D4 and 0-3 for the rest; the 16 are exactly the cards not already at Investigate.
   Weighted average: 12 of 22 against 9 for each other dimension, all up. v2: 12 of 22, same as D3 and D4.
   Guide-based: 8 of 20, same as D4. Not a cross-model D6 finding; do not say "D6 is the most contributing
   dimension across models".
4. **Removal beats a 25-point shift (design property).** The only generic pattern.
5. **Assumed-normal to unknown (model-dependent).** v3 changes 0 of 345 rows; weighted average 40, v2 78, worst case
   85, all up. Guide-based 18 of 110, all down, via the reverse operation (not like for like).
6. **Under- vs over-reporting (data finding, small counts).** Difference in decision-change rate: v3 0.25 (0.04 to
   0.45); weighted average -0.08, v2 0.00, guide-based 0.07 (intervals include 0). 61 pairs v3, 68 guide-based.
7. **Queue stability (sizes not comparable).** Mean rank displacement under dimension removal: v3 4.1, guide-based
   5.5, v2 6.5, weighted average 9.5. Rank keys and ties differ by model. Guide-based D3 fleet result rests on 3
   tested cards.
8. **Minimum sufficient evidence (selection effect, descriptive).** Eligible no-gap cards, Arm 2: v3 14, weighted
   average 16 (14 non-trivial), v2 13 (12), privilege only 12, worst case 30 (all trivial), guide-based 3. Under
   evidence-only, D6 is evidenced on 14 of 14 eligible v3 cards, D2, D3, D5 on only 2-3. Under
   assumption-inclusive almost every unit counts as evidenced (the denominator reading the critic raised).

## Not supported
- Any generic pattern other than removal vs a 25-point shift; any cross-model D6 claim; a cross-model
  under/over-reporting claim.
- Whether any class survives the minimum effect size, policy-free check or Holm adjustment (not computed).
- Per-card queue stability for the swap runs (graph c); same-unit pairing for guide-based on G5.
- PNG graphs: matplotlib not installed; CSVs only in `graph_data/`.

## Open for the researcher
- Classification rule for the paper: interval, direction-only, or full plan 11.4 once the minimum effect size is set.
- Whether "contradicted" is reported as its own class.
- Whether PNG graphs should be rendered (needs matplotlib or another tool).
