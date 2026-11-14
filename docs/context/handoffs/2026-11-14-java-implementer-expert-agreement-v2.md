# Java-implementer: v2 added to the expert-agreement analysis (2026-11-14)

Every v2 figure here is an **anchored, v3-aggregated draft; exploratory; not validation**. The experts saw v3-aligned
drafts, and the tool derived risk and action with v3's aggregation (critique 2026-11-13, items 1-2). No participant
names appear in this note or in the new folder: the experts are called Expert A and Expert B. Nothing was committed.

## What was done
- Authority: researcher instruction at the end of `DECISIONS.md` (2026-11-14, "yes start both", item 1).
- New script `scripts/analysis_v2.py`. It reuses the earlier `analysis.py` rules, statistics, bootstrap (B = 10,000,
  seed 20261113) and resample tags unchanged. It adds the following models, read from
  `results/2026-11-13-coverage-completion/java/output/v2_baseline*.csv` (no model was rerun):
  - v2 X1/D-a Arm 2 (primary);
  - v2 X2/D-a and X1/D-c (appendix);
  - v2 X1/D-a Arm 1 (sensitivity, matching the other models).
- Outcomes:
  - overall risk QWK at the lowest end (primary), plus the upper end;
  - decision;
  - card-level evidence-gap match;
  - Kendall tau-b;
  - reach;
  - partial vs full (AI labels, exploratory).
- Added for every model, so the table is consistent:
  - the critic's "range = could not decide" reading as a sensitivity (only point risk ratings; cards where all
    experts gave a range are left out, leaving 14 cards, 1 of which rests on a single rating);
  - partial/full groups under 8 cards are descriptive only, with no interval.
- NEI (critique item 5): this run does not change NEI handling. The item concerns expert-vs-expert component figures
  and a component-level H4. No model component statistic is computed, and v2 has no damage, hygiene or exposure
  components. The earlier expert-vs-expert figures are not repeated.
- The expert CSV is referenced in the earlier folder (hash checked at run time), not copied. The researcher's reviewer
  string is read from the earlier hashed `analysis.py`, so it is never written into a new file.

## Results (29 cards; Arm 2 unless stated)

| Model | Risk QWK, lowest end | Alt. reading (14 cards) | Decision QWK | Gap match (kappa) | tau-b, lowest end |
|---|---|---|---|---|---|
| v3 | 0.94 [0.87 to 0.99] | 0.96 | 0.85 | 83% (0.65) | 0.91 (levels) |
| NHIMG-based (AI codes) | 0.49 [0.21 to 0.71] | 0.44 | 0.22 | 48% (-0.06) | 0.43 (levels) |
| Weighted-average | 0.15 [0.09 to 0.22] | 0.09 | -0.14 | 83% (0.66) | 0.70 (continuous) |
| Privilege-only (B1) | 0.53 [0.26 to 0.72] | 0.42 | 0.37 | 72% (0.44) | 0.61 |
| Worst-case (B3) | 0.01 [-0.15 to 0.19] | 0.67 | 0.08 | n/a (no gap flag) | -0.02 (levels) |
| **v2 X1/D-a** | **0.18 [0.09 to 0.27]** | **0.12 [0.01 to 0.24]** | **-0.11 [-0.34 to 0.11]** | **83% (0.65)** | **0.71 [0.55 to 0.83] (continuous)** |
| v2 X2/D-a (appendix) | 0.14 [0.04 to 0.24] | 0.09 | -0.06 | 90% (0.79) | 0.63 |
| v2 X1/D-c (appendix) | same as D-a | same | same | same | same |
| v2 X1/D-a Arm 1 | 0.18 | 0.12 | -0.15 | 86% (0.73) | 0.71 |

- **[fact]** v2 is below the consensus on 97% of cards (lowest end). Its low end never reaches High (0 of 29 cards,
  against 15 consensus cards). As with the weighted-average model, its level kappa mostly measures scale compression.
  Its rank agreement on the continuous score (0.71) is about the same as the weighted-average model's (0.70).
- **[fact]** v2 queue-position tau-b is -0.13 [-0.43 to 0.18] in Arm 2 (Arm 1: 0.12), against 0.30 for the
  weighted-average model. **[opinion, not checked]** A likely cause is that the rank key sorts on highLevel first,
  and highLevel follows unknown inputs.
- **[fact]** D-c gives the same decisions and gap flags as D-a on all 30 cards, so every D-c figure equals the D-a one.
- Partial vs full, v2 X1/D-a, risk at the lowest end: partial 0.16, full 0.23 (20 vs 9 cards), difference -0.08
  [-0.30 to 0.15]. Without the ambiguous cards the full group has 5 cards, so these figures are descriptive only:
  0.15 vs 0.39.
- **[opinion]** The alternative reading changes the baseline order (B3 moves from last to second) but leaves v2's
  position near the weighted-average model unchanged. Which reading is primary is still open (Q52).

## Files changed
- New: `results/2026-11-14-expert-agreement-v2/`, containing:
  - `run.json`, `analysis_stdout.txt`, `regression_check_stdout.txt`, `maven_test_summary.txt`;
  - `scripts/analysis_v2.py`, `scripts/regression_check.py`;
  - `output/`: `model_vs_expert_consensus.csv`, `alternative_range_reading_could_not_decide.csv`,
    `evidence_gap_vs_expert_NEI.csv`, `rank_agreement_kendall_tau_b.csv`, `partial_vs_full_by_group.csv`,
    `partial_vs_full_difference_EXPLORATORY.csv`, `model_reach.csv`, `facts.json`,
    `crosscheck_pure_python_point_estimates.txt`.
- `docs/context/STATE.md`: Implementation section only.
- This note.
- No Java, spec, data, decision or earlier results folder was changed.

## Decisions implemented
None new. This is the researcher instruction of 2026-11-14, applied with the existing rules. The alternative reading
and the under-8 rule come from critic proposal P-050 (Proposed); they are applied here as the researcher's instruction
asked, as a sensitivity and a reporting rule.

## Test and verification results
- `mvn -q clean test`: 278 tests, 0 failures, 0 errors, 0 skipped. No Java was changed.
- Regression: 646 checks, 0 mismatches. Every existing-model figure equals `results/2026-11-13-expert-agreement-analysis/output`,
  and the alternative reading reproduces the critic's point estimates.
- The pure-Python point-estimate cross-check found 0 mismatches. It was written by the same author, so it is not
  independent.
- A second run gave byte-identical output.
- Name scan of the new folder: no participant names.

## Result folders and commits
- `results/2026-11-14-expert-agreement-v2/`. Not committed, per the instruction. HEAD is 229883b and the tree is
  dirty. Inputs and code are identified by SHA-256 in `run.json`.

## What the critic should check
- That the v2 rows read the right columns and configurations (`lowLevel`, `highLevel`, `decision`, `evidenceGap`,
  `riskLowExact`; queue model names).
- The alternative-reading implementation, and that applying it to v2 is the reading the critic intended.
- Whether the v2 queue-position tau-b (-0.13) reflects the rank key as written (Q43, coverage reading 3).
- An independent recompute of the v2 QWK and tau-b.

## Open questions
- Q52 (which range reading is primary) is still open. Both readings are now reported for all models.
- The five coverage-completion readings remain open for the researcher (DECISIONS.md, 2026-11-14).
- Earlier name exposure (Q51): the 2026-11-13 handoff, STATE.md and the earlier output files still contain names. I
  did not edit them; that is for the researcher to rule on.
