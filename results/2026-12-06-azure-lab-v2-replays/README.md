# v2 on every lab replay under the shared policy, with F18 for DG7 (verification, not validation)

## Why a new run
No saved run applied F18 to the lab's DG7. The 2026-11-27 saved v2 file says "DG7 not run" (written before F18 was implemented); the 2026-11-28/29 v2 runs are S01-S30, not the lab. The existing Java path (`LabReport5Runner.map`: R cell -> DEGRADED, nominal = range low end, explicit interval passed to `calculate(observations, ranges)`; covered by `LabReport5RunnerTest`, 4 pass) already implements F18, so no code change. It was run on all replay files. DG7 cards contain R cells (29 "R" provenance entries in the file); the run no longer stops on them.

## Result
- `output/v2_report5_replay_level_changes_F18.csv`: the saved changes file regenerated. Only DG8 L06, L07, L10 (HIGH-CRITICAL to INVESTIGATE-CRITICAL). **DG7: no change for v2** (all five stay UNRESOLVED, HIGH-CRITICAL). The earlier "NOT RUN" row is superseded.
- `output/v2_replays_shared_policy.csv`: v2 range and shared-policy decision per identity for the primary view, telemetry only, and every replay (Arm 2; Arm 1 identical in earlier checks). Shared policy via `RangeDecision.decide/gap`.

## Map of replay names to DG (from `Replay.java` and the extraction manifest)
| Paper replay | DG ids |
|---|---|
| remove sign-in logs | DG1 (service-principal and managed-identity sign-in) |
| remove audit logs | DG2 |
| remove resource logs | DG3a Key Vault, DG3b Storage, DG3c SQL |
| remove activity log | DG4 |
| window shortened to 7 days | DG5-7 (DG5-30 also run, 30 days) |
| snapshot delayed | DG6 (rule-set delay, 20 minutes in the paper) |
| remove directory configuration | DG7 |
| remove resource configuration | DG8 (ARM) |
| telemetry only | DG9 (declared inputs removed; = the telemetry-only view) |

## v2 per replay (same for L01, L02, L06, L07, L10 unless noted)
| Replay | Lowest-highest | Shared decision | vs primary |
|---|---|---|---|
| primary | HIGH-CRITICAL | HIGH, gap | - |
| DG1, DG2, DG3a-c, DG4, DG5-7, DG5-30, DG6, DG7 | HIGH-CRITICAL | HIGH, gap | unchanged |
| DG8 | L01, L02: HIGH-CRITICAL, HIGH; L06, L07, L10: INVESTIGATE-CRITICAL, INVESTIGATE | gap | changed on L06, L07, L10 |
| DG9 | MONITOR_REMEDIATE-CRITICAL (L07: LOW-CRITICAL) | INVESTIGATE, gap | changed on all five |
v2's own policy output is "INVESTIGATE - EVIDENCE_GAP" in every row (reference only).

## Other models, from saved files (`results/2026-11-27-azure-lab-scoring/`)
Base decisions: v3 HIGH (High-Very high), EW INVESTIGATE, PO INVESTIGATE (Moderate), WC CRITICAL. DG1-DG6: no model changes. DG7: v3 and WC unchanged; EW upper end rises on all five (L01, L02 to Very high; L06, L07, L10 to High), PO to Moderate-Very high on all five, decisions unchanged. DG8: v3 HIGH to INVESTIGATE on all five; EW range widens on all five; PO to Very low-Very high on all five, decisions INVESTIGATE; WC unchanged. DG9: every model INVESTIGATE except WC CRITICAL.

## Flag for the paper (fact)
Paper-draft line ~924 says DG8 widens equal-weight "on three (L06, L07, L10)". The saved `replay_level_changes.csv` lists weighted-average (EW) DG8 changes on all five (L01, L02: Low-High to Low-Very high; L06, L07: Low-Moderate to Very low-High; L10: Low-Moderate to Low-High). The three-card count matches v1, not EW. Not edited here.
Also: in `results/2026-11-27-azure-lab-scoring/` the column labelled "v2" is v1 (see that README); v2 here is the Report 5 model.

Dirty tree at run time; nothing committed by instruction.
