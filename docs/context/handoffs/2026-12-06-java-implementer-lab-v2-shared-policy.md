# Handoff 2026-12-06 java-implementer: v2 lab decisions under the shared policy
**Done:** applied the existing shared decision policy to v2's saved lab ranges (ruling 2026-12-06). No model change, no Java change, nothing committed.
**Files:** `results/2026-12-06-azure-lab-v2-shared-policy/` (README.md, run.json, scripts/v2_shared_policy.py, scripts/CrossCheck.java, output/v2_lab_shared_policy.csv).
**Results:** primary view all five HIGH with gap; telemetry only all five INVESTIGATE with gap (floor); intent cards all five HIGH, no gap; DG8 (L06, L07, L10) INVESTIGATE with gap; DG1-DG6 unchanged from primary; DG7 not run for v2 (R cells). Matches the critic's expectation exactly.
**Tests:** none added or run (no Java change). Cross-check: 33/33 rows agree with `RangeDecision.java`.
**Commit:** none. Run recorded against HEAD ba13fe8 with a dirty tree.
**Critic should check:** the saved range strings are the right level source; named replays (log sources removed etc.) are not separately saved for v2, only DG labels.
**Open questions:** DG7 for v2 still needs a ruling on R-cell mapping if the paper wants it.
