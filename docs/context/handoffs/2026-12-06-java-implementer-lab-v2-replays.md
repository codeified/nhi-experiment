# Handoff 2026-12-06 java-implementer: v2 on all lab replays (F18 applied to DG7)
**Done:** no saved run had F18 on lab DG7, so ran the existing Java path (no code change) on every replay file. DG7 for v2: no change (HIGH-CRITICAL, HIGH with gap, all five). Full v2 replay table under shared policy saved.
**Files:** `results/2026-12-06-azure-lab-v2-replays/` (README.md, run.json, scripts/V2Replays.java, output/v2_report5_replay_level_changes_F18.csv, output/v2_replays_shared_policy.csv).
**Decisions implemented:** F18 (already in code), shared policy ruling 2026-12-06.
**Tests:** LabReport5RunnerTest 4 pass (only that class run; no Java change).
**Commit:** none; run against HEAD ba13fe8, dirty tree.
**Critic should check:** DG7 R cells really pass as DEGRADED with intervals (nominal low end); an interval-based range may be expected to widen the upper end but does not. DG8 EW count: paper says three cards, saved CSV shows five.
**Open questions:** none new. Paper line on DG8 equal-weight needs the researcher's attention.
