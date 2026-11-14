# Java-implementer: pattern-class tables and graph data from saved runs (exploratory; verification only)

## What was done
- Authority: researcher decision 11 (four-model pattern classes shown beside the original three-model ones; swap on the three
  applicable models, v2 not applicable) and analysis-plan section 11.4 plus amendment change 7. No decision marked Accepted.
- No model was run and no Java or scoring code changed. One new Python script (standard library, `python3 -I`) reads saved CSVs:
  `results/2026-11-13-coverage-completion/java/output/`, swap runs 1 and 2, and the pairing run 3.
- Classes: per model, an effect with a card-cluster bootstrap interval (B 2000, seed 20261114, same resamples for all models), T rows
  only. "Shows an effect" = interval excludes 0; a direction-only variant is also given. generic = all models in the set same
  sign; partial = 2 to N-1 (named); model-specific = 1; contradicted = opposite signs (plan 11.4 wording).
- Not applied (deferred or not asked): minimum effect size e, the policy-free check, Holm. A "generic" here may be
  policy-driven under plan 11.4.
- G3 is capped at partial (plan 11.2a) and the guide-based model is excluded from it (its operation is the reverse). G5 for the
  guide-based model is an unpaired difference of two pooled rates (units differ: dimensions vs factors).
- Swap rows come from the earlier generation (no row status, guide-based flags fixed). T status was joined from the coverage run
  by row key (all keys matched; key uniqueness checked). The comparator for each model is the same generation under its own rule.
- Graph data (CSV only): a change rate by perturbation type with up and down split and n, on all tested rows and on the 22-card set
  where v3, weighted average and v2 are tested on every dimension; b decision distribution; c rank movement and fleet tau;
  d eligible counts and evidenced share beside essential rate; e dimension removal by direction on the 22-card set.
- **No PNG files: matplotlib is not installed** (system python3 and /usr/bin/python3).
- A findings note in the results folder was blocked by the environment; the findings are in the final report.

## Class results (Arm 2, interval rule)
| Pattern | Four-model | Three-model (original) |
|---|---|---|
| Missing evidence up vs down (F2; F1 detail) | contradicted (up: weighted average, v2; down: v3, guide-based) | contradicted (up: weighted average; down: v3, guide-based) |
| Assumed-normal vs removal (G3) | partial, capped (v3, weighted average, v2) | partial, capped (v3, weighted average) |
| Removal vs 25-point shift (G5) | generic (all four) | generic (all three) |
| Under- vs over-reporting (G6) | model-specific (v3) | model-specific (v3) |
| Fleet removal: lowest queue tau-b unit (G4) | partial (D6: v3, weighted average, v2; D4: guide-based) | partial (D6: v3, weighted average; D4: guide-based) |
| 15 dimension pairs (G1) | 6 partial, 8 model-specific, 1 not shown (Arm 1: 6, 6, 3) | 9 model-specific, 6 not shown |
Swap (three models): unchanged except G5 becomes partial under the guide-based N-S2 rule (gap 0.055, interval 0.00 to 0.14); in
the pairing run two G1 pairs (D2 vs D4, D2 vs D6) become partial.

## Files
New: `results/2026-11-14-pattern-tables-and-graphs/` (`run.json`, `scripts/make_pattern_tables.py`, `tables/`, `graph_data/`,
`make_pattern_tables_stdout.txt`). Changed: `docs/context/STATE.md` (Implementation only) and this note.

## Tests and commits
- No code under `src/` changed, so the 278 tests were not rerun. HEAD 229883b, tree dirty, nothing committed (instruction).
- Input and output SHA-256 values are in `run.json`.

## What the critic should check
- The class function and the G1 to G6 effect definitions (paired by card and unit where possible).
- The 22-card common set (D6 evidenced in v3, weighted average, v2) and that the guide-based n on it is small.
- The swap join of T status by row key.
- Intervals on small counts (guide-based 2 to 20 per dimension; G6 61 and 68 pairs).

## Open questions
- Whether the interval rule, the direction-only rule, or the plan 11.4 rule (with e, a policy-free check and Holm) is the one
  for the paper. Whether "contradicted" should be reported as its own class beside the researcher's four.
- Whether PNG graphs should be rendered (needs matplotlib installed, or a different tool).
