# Incident-pattern floor check (exploratory, post-hoc)

**Label:** exploratory and post-hoc. The rule was fixed on 2026-11-27 before any figure was looked at. Descriptive only, no p-values. The mapping of scenarios to incident patterns is opinion and not independently checked. The scenarios resemble breach patterns, not the breaches themselves. "Agreement with two experts", not validation; development cards S01-S30.

## Rule (quoted from `docs/context/DECISIONS.md`, 2026-11-27)
> **Ruling (2026-11-27), incident-pattern floor check (exploratory, rule fixed before any figure was looked at):** a descriptive check of whether each model rates the incident-pattern scenarios High or above. Scenario set (main): the cards `nhimg-breach-coverage.md` section 3 lists for the six risks marked Covered, excluding "partly" mentions and the S24 contrast: S02, S03, S04, S05, S07, S09, S10, S14, S16, S17, S18, S20, S21, S22, S23, S25, S26, S28, S30 (19). Strict subset (closest match per risk): S21, S05, S02, S25, S23, S26, S04 (7). Miss = lowest-end level below High (level < 3); upper end shown alongside. Output: scenarios x models table, misses per model, expert consensus as a reference column; no p-values. Input: `results/2026-11-26-unanchored-expert-agreement/output/card_by_card_consensus_and_models.csv` (Arm 2). Labelled in the paper as exploratory and post-hoc; the mapping is opinion and not independently checked; scenarios resemble breach patterns, not the breaches themselves.

## Superseding ruling (2026-11-27, DECISIONS.md, critic item 2; added after the first version of this folder)
> the floor check is reported on the plan's pre-specified breach-analogue tag (analysis plan section 12.2: 22 cards, S02-S10, S14, S16-S23, S25, S26, S28, S30) as primary; the 19-card and strict 7-card sets are secondary. The paper discloses that this departs from P-024 (nhimg.org material not used to judge models) and that the mapping was not independently re-coded as section 12.2 required.

The miss rule is unchanged (lowest end below High, level < 3; upper end shown). Primary set: **tag22** (22 cards). Secondary: main19 and strict7 (as quoted below). The 8 untagged cards (S01, S11, S12, S13, S15, S24, S27, S29) are reported per model as a descriptive-only row, with no pass/fail reading. Tag22 contains all of main19 plus S06, S08, S19.

## Inputs (SHA-256)
- `results/2026-11-26-unanchored-expert-agreement/output/card_by_card_consensus_and_models.csv`: 322994a3bfe55236a13a0d3c82e22892a48d5492f85e0b2debc4da9eb4db1356
- `results/2026-11-26-unanchored-expert-agreement/output/primary_and_secondary_by_model.csv` (reconciliation only): dae1e2f5db4cbfcd72050ed8ec637ef5e3593dd6a2396494e48cad6c23e41230

## Script
`scripts/incident_pattern_floor_check.py` (SHA-256 26e196a2acf4e7691ef1c6fd7bc0b557dcf1947aabc283f6517ae63aea77cd92 (version of 2026-11-27 with tag22; the script is uncommitted)). Command, from the repository root:
`python3 -I scripts/incident_pattern_floor_check.py results/2026-11-26-unanchored-expert-agreement/output/card_by_card_consensus_and_models.csv results/2026-11-26-unanchored-expert-agreement/output/primary_and_secondary_by_model.csv results/2026-11-27-incident-pattern-floor-check`

## Git
HEAD 39c82ed. The working tree is dirty (many uncommitted files, including this folder and the script). Nothing committed by this task. Date 2026-11-27.

## Column reading
Each model column is "lowest end to upper end" (or one level if the range is a point). Levels: Very low 0, Low 1, Moderate 2, High 3, Very high 4. Consensus = median of two experts, ties to the higher (Expert A/B only). "Guide-based" in the input is the NHIMG-based model. Arm 2 (the input's v3 columns).

## Reconciliation
`reconciliation.csv`: for all six models, lowest-end and upper-end "below / above consensus" shares over 30 cards, recomputed from the range columns, equal the values in `primary_and_secondary_by_model.csv` in all 12 cases. For v3 lowest end: 18/30 below (0.60), 0 above, matching paper Table 5.

## v2 (reference)
Present in the input only as a descriptive "action as level" column (one scenario, S02, not evaluable). It is excluded from the expert comparison by design and not scored in this check. It is shown as a trailing column of the table for information only.

## Files
- `scenario_by_model.csv`: 30 scenarios (tag22 first, then the 8 untagged) x models (lowest, upper, MISS flag), a `set` column (tag22, untagged, plus main19 / strict7 where they apply), consensus.
- `summary_by_model.csv`: per model, misses and "upper end also below High" for tag22 (primary, n/22), main19, strict7 (secondary) and untagged8 (descriptive only); last row is the consensus's own count below High.
- `misses_by_model.txt`: scenario lists per set.
- `reconciliation.csv`: unchanged, 12 of 12 OK.

## Reconciliation with the critic's independent counts (tag22)
The critic's counts on the 22 cards were v3 9, NHIMG-based 11, v1 22, equal-weight 22, privilege only 15, worst case 0, consensus 2. This script gives the same seven numbers. No difference.

## Change log
- 2026-11-27: first version (main19 primary, strict7).
- 2026-11-27: re-based on the researcher's ruling (critic item 2): tag22 primary, main19 and strict7 secondary, untagged8 descriptive row, "upper end also below High" count added to every set, script and hashes updated. Reconciliation file unchanged.
