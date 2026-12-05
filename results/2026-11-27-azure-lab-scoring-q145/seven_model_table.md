# Seven-model table, Azure lab, q145 re-parse (exploratory; verification, not validation)

Signal models re-scored on `results/2026-11-27-azure-lab-extraction-q145/` (same code paths and 2026-11-27 ruling: observed unscored cells coded M). NHIMG is taken unchanged from `results/2026-11-27-azure-lab-scoring/nhimg/` (its cards already follow Q145). Cells are "range; decision". Signal models are Arm 2 (Arm 1 identical on every card, both views). v1 = earlier weighted scorecard; v2 (ref) = Report 5 model through the reverse mapping, range = possible category range, decision = final action; v3, privilege only, worst case, equal-weight as in the scoring README. NHIMG uses its own scale labels (Note to Critical) and provisional first-pass codes; no equivalence with the signal-model scale is claimed. Added after the export; none of this is a pre-export prediction.

Telemetry-only cells that differ from the previous table (results/2026-11-27-azure-lab-scoring/README.md) are marked with an asterisk (*): L01 and L10 privilege only (low end Moderate to Very low), and L10 v2 (ref) (low end MONITOR_REMEDIATE to LOW). v3, v1, worst case and equal-weight ranges and decisions are unchanged (v3's impact range for L01 and L10 widened from Very low-High to Very low-Very high inside the card; the card-level range and decision did not change). Telemetry plus declared: all six signal-model outputs byte-identical to the previous run.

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
