# v2 lab decisions under the shared decision policy (verification, not validation)

## Purpose and ruling
Researcher ruling 2026-12-06 (paper comments): report model v2 only under the shared decision policy, never under its own evidence-gap policy. This run re-expresses v2's already-saved lab ranges under the shared policy. No model behavior change; v2 was not re-run.

## Inputs (`results/2026-11-27-azure-lab-scoring/v2-report5/`, SHA-256)
- v2_report5_predictions_telemetry_plus_declared.csv `ac1cca2e...6531`
- v2_report5_predictions_telemetry_only.csv `1cc694a5...1b77b`
- v2_report5_intent_cards_added_after_export.csv `60149d87...a340da`
- v2_report5_replay_level_changes.csv `614322a0...c1a2`
(Full hashes in `run.json`.)

## Method
Shared policy (`RangeDecision.java`): levels 0..4 = Very low LOW, Low MONITOR_REMEDIATE, Moderate INVESTIGATE, High HIGH, Very high CRITICAL. If lowest = highest, the level's decision. Otherwise the lowest level's decision, at least INVESTIGATE, gap flag set. The saved v2 `possible_category_range` (lowest-highest Report 5 category) supplies the levels. Applied by `scripts/v2_shared_policy.py`; all 33 output rows cross-checked against the repository's Java `RangeDecision.decide/gap` via `scripts/CrossCheck.java` (0 mismatches). Arm 1 and Arm 2 are identical on every row (checked); the table shows Arm 2. Output: `output/v2_lab_shared_policy.csv` (`decision_own_reference` is v2's own policy output, for reference only).

## Results (same for L01, L02, L06, L07, L10 unless noted)
| View | Lowest-highest | Shared decision | Gap | v2 own (reference) |
|---|---|---|---|---|
| Telemetry plus declared (primary) | HIGH-CRITICAL | HIGH | yes | INVESTIGATE - EVIDENCE_GAP |
| Telemetry only (DG9) | MONITOR_REMEDIATE-CRITICAL (L07: LOW-CRITICAL) | INVESTIGATE | yes | INVESTIGATE - EVIDENCE_GAP |
| Intent cards | HIGH-HIGH | HIGH | no | HIGH |
| Replay DG8 (L06, L07, L10; plus-declared base) | INVESTIGATE-CRITICAL | INVESTIGATE | yes | INVESTIGATE - EVIDENCE_GAP |

Replays: DG1-DG6 caused no v2 change (saved file), so they equal the primary row (HIGH, gap) for all five. DG7 was not run for v2 (partial-range R cells, no documented mapping), so there is no result. DG9 is the telemetry-only row. The "log sources removed / window shortened / directory config removed / resource config removed" replays are not individually named in the saved v2 files; only the DG-level statements above exist.

## Comparison with the critic's expectation
Primary all HIGH with gap, intent all HIGH no gap, telemetry only all INVESTIGATE with gap: all three confirmed, no difference. (L07 telemetry-only lowest is LOW, not MONITOR_REMEDIATE; the decision is still INVESTIGATE by the floor.)

This is verification (script versus Java policy code and saved files), not validation.
