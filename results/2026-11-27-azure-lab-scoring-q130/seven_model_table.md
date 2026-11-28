# Seven-model table, Azure lab, q130 re-parse (exploratory; verification, not validation)

Signal models re-scored on `results/2026-11-27-azure-lab-extraction-q130/` (lab-rules-1.1: Q130 D1.2 rule for NHI01 and, by the researcher's 2026-11-27 ruling, NHI02; observed unscored cells otherwise coded M). NHIMG is taken unchanged from `results/2026-11-27-azure-lab-scoring/nhimg/`: the fact cards' inputs (the raw column of all 1,105 cells) are identical to q145, so the fact cards and codes stand (see README). Cells are "range; decision". Signal models are Arm 2 (Arm 1 identical on every card, both views). v1 = earlier weighted scorecard; v2 (ref) = Report 5 model through the reverse mapping, range = possible category range, decision = final action; v3, privilege only, worst case, equal-weight as in the scoring README. NHIMG uses its own scale labels (Note to Critical) and provisional first-pass codes; no equivalence with the signal-model scale is claimed. Added after the export; none of this is a pre-export prediction.

**Every cell of this table equals the q145 table** (`results/2026-11-27-azure-lab-scoring-q145/seven_model_table.md`): the D1.2 change on L01 and L02 moves no range or decision of any of the six signal models in either view. What changes is below the table (missing-cell counts, ruling-M counts, two replay rows). Asterisks (*) keep the earlier meaning: cells that differ from the first scoring folder (`results/2026-11-27-azure-lab-scoring/`), carried over from q145: L01 and L10 privilege only (low end Moderate to Very low), L10 v2 (ref) (low end MONITOR_REMEDIATE to LOW).

## Telemetry plus declared (primary view)

| Card | v1 | v2 (ref) | v3 | privilege only | worst case | equal-weight | NHIMG |
|---|---|---|---|---|---|---|---|
| L01 | Low-High; INVESTIGATE | HIGH-CRITICAL; INVESTIGATE-EVIDENCE_GAP | High-Very high; HIGH | Moderate; INVESTIGATE | Very high; CRITICAL | Low-High; INVESTIGATE | High-Critical; HIGH |
| L02 | Low-High; INVESTIGATE | HIGH-CRITICAL; INVESTIGATE-EVIDENCE_GAP | High-Very high; HIGH | Moderate; INVESTIGATE | Very high; CRITICAL | Low-High; INVESTIGATE | High-Critical; HIGH |
| L06 | Low-High; INVESTIGATE | HIGH-CRITICAL; INVESTIGATE-EVIDENCE_GAP | High-Very high; HIGH | Moderate; INVESTIGATE | Very high; CRITICAL | Low-Moderate; INVESTIGATE | Medium-Critical; INVESTIGATE |
| L07 | Low-High; INVESTIGATE | HIGH-CRITICAL; INVESTIGATE-EVIDENCE_GAP | High-Very high; HIGH | Moderate; INVESTIGATE | Very high; CRITICAL | Low-Moderate; INVESTIGATE | Medium-High; INVESTIGATE |
| L10 | Low-High; INVESTIGATE | HIGH-CRITICAL; INVESTIGATE-EVIDENCE_GAP | High-Very high; HIGH | Moderate; INVESTIGATE | Very high; CRITICAL | Low-Moderate; INVESTIGATE | Medium-Critical; INVESTIGATE |

## Telemetry only

| Card | v1 | v2 (ref) | v3 | privilege only | worst case | equal-weight | NHIMG |
|---|---|---|---|---|---|---|---|
| L01 | Very low-Very high; INVESTIGATE | MONITOR_REMEDIATE-CRITICAL; INVESTIGATE-EVIDENCE_GAP | Low-Very high; INVESTIGATE | Very low-Very high; INVESTIGATE * | Very high; CRITICAL | Very low-High; INVESTIGATE | Low-Critical; INVESTIGATE |
| L02 | Very low-Very high; INVESTIGATE | MONITOR_REMEDIATE-CRITICAL; INVESTIGATE-EVIDENCE_GAP | Low-Very high; INVESTIGATE | Moderate-Very high; INVESTIGATE | Very high; CRITICAL | Very low-High; INVESTIGATE | Low-Critical; INVESTIGATE |
| L06 | Very low-Very high; INVESTIGATE | MONITOR_REMEDIATE-CRITICAL; INVESTIGATE-EVIDENCE_GAP | Very low-Very high; INVESTIGATE | Moderate-Very high; INVESTIGATE | Very high; CRITICAL | Very low-High; INVESTIGATE | Low-Critical; INVESTIGATE |
| L07 | Very low-Very high; INVESTIGATE | LOW-CRITICAL; INVESTIGATE-EVIDENCE_GAP | Very low-Very high; INVESTIGATE | Very low-Very high; INVESTIGATE | Very high; CRITICAL | Very low-High; INVESTIGATE | Low-Critical; INVESTIGATE |
| L10 | Very low-Very high; INVESTIGATE | LOW-CRITICAL; INVESTIGATE-EVIDENCE_GAP * | Very low-Very high; INVESTIGATE | Very low-Very high; INVESTIGATE * | Very high; CRITICAL | Very low-High; INVESTIGATE | Note-Critical; INVESTIGATE |

Fact: v3 does not separate the five identities in either view (primary view: all High-Very high, HIGH). In the primary view NHIMG places L01 and L02 above L06, L07 and L10 on provisional codes. No agreement with intent is judged here. The NHIMG telemetry-only column is now on the same card basis as the six signal models.
