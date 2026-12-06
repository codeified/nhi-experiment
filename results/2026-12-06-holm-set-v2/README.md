# 2026-12-06-holm-set-v2

**Post hoc change of the comparison set, by researcher decision (2026-12-06, P-092).** The Holm set for the expert-agreement comparison is now five: Guide-based (NHIMG-based), equal-weight average, privilege only, worst case, and v2 (reference) on the v3 inputs. v1 is out of the set; its figures are given unadjusted for the appendix. Nothing else changed: same unanchored analysis, consensus rule, bootstrap (card level, B 10,000, seed 20261125) and test. Existing folders are untouched. Exploratory; agreement with two experts on development cards; not validation.

- `output/confirmatory_C2_holm_set_v2_primary.csv`, `output/sensitivities_holm_set_v2.csv` (ties to lower, S29 as gap), `output/v1_appendix_figures_NOT_IN_HOLM_SET.csv`
- `local-review/` (gitignored): rows for 2+ apart left out and flagged cards left out
- `output/reproduction_check_vs_existing_outputs.txt` (0 mismatches), `output/crosscheck_pure_python_holm.txt`
- `v2ref-java/`: V2RefOnV3Inputs rerun (primary inputs byte-identical to the earlier file; S29-gap inputs new)
- `run.json`: configuration, parent commit, input hashes, commands
