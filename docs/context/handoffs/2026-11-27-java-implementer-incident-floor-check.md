# Handoff 2026-11-27, java-implementer: incident-pattern floor check

**Done:** implemented the researcher's 2026-11-27 incident-pattern floor check (exploratory, post-hoc) exactly as ruled in DECISIONS.md. No model code, scenario set or threshold changed. No commit made; tree dirty at HEAD 39c82ed.

**Files:** `scripts/incident_pattern_floor_check.py` (new); `results/2026-11-27-incident-pattern-floor-check/` (README.md, scenario_by_model.csv, summary_by_model.csv, misses_by_model.txt, reconciliation.csv). Only Expert A/B consensus values were read; no raw rating files.

**Reconciliation:** all 12 below/above shares (6 models x lowest/upper end) recomputed from the range columns equal `primary_and_secondary_by_model.csv`; v3 lowest end 18 below, 0 above (Table 5). Nothing failed to reconcile. "Guide-based" in the file is the NHIMG-based model. v2 (reference) appears only as a descriptive action-level column (S02 not evaluable); not scored.

**Results (main n/19, strict n/7, upper end also below High in main):** v3 7, 3, 0; NHIMG-based 10, 5, 0; v1 19, 7, 17; equal-weight average 19, 7, 19; privilege only 12, 6, 2; worst case 0, 0, 0. Consensus below High: 2/19 (S07, S09), 0/7.

**Tests:** no Java change, so the 408-test suite was not rerun. The script has no unit tests; its only check is the reconciliation above.

**Critic should check:** that the scenario lists match DECISIONS; the "miss" definition (lowest end < 3); the reading of range strings.

**Open questions:** none. Note [fact] that the worst-case model has no misses by construction (it always sits at its maximum), and that S07 and S09 are below High in the experts' own consensus, so misses there are against the rule, not against the experts.

## Addendum 2026-11-27: tag22 primary (researcher ruling, critic item 2)
Script and folder `results/2026-11-27-incident-pattern-floor-check/` extended (no new folder): set column, tag22 (22 cards, analysis plan 12.2) first and primary, main19 and strict7 secondary, untagged8 descriptive row, "upper end also below High" for every set. Script SHA-256 now 26e196a2...2cd92; README quotes the ruling and logs the change. Reconciliation file still 12/12 OK. Tag22 results (misses, upper end also below High, of 22): v3 9/0, NHIMG-based 11/0, v1 22/20, equal-weight 22/22, privilege only 15/5, worst case 0/0; consensus 2 (S07, S09). Matches the critic's independent counts exactly. Untagged 8 misses: v3 5, NHIMG-based 8, v1 8, equal-weight 8, privilege only 7, worst case 3, consensus 2. Not committed; no Java change. Critic should check: the tag22 list against analysis-plan 12.2 (I took it from the task text, not re-derived from card attributes).
