# Handoff: java-implementer, v1 on the Azure lab (2026-11-27)

## Done
- Found that the lab runner's column named "v2" is already v1 (code `models.v2` / `V2CrosswalkModel`, X1, shared policy D-a, identical to the 2026-11-14 configuration). Added `LabModelRunner.v1Csv` and `LabModelRunner$V1Main`, which write that model under the label v1 to a separate file. `MODELS`, the five-model outputs and the intent prediction files are unchanged (not regenerated).
- Results in `results/2026-11-27-azure-lab-scoring/v1/`: predictions for both views (both arms), `v1_replay_level_changes.csv`, `v1_intent_cards_added_after_export.csv` (labelled added after export). README and run.json updated (addendum). v1 files agree with the existing "v2" rows on every card, arm, view, replay and intent card (checked by script; replay compared on content, line endings differ).
- Test added: `v1WiringEqualsTheRunnersWeightedScorecardColumnAndTheNov14Configuration`. Suite: 412 pass, 0 fail.

## Results (Arm 2; Arm 1 identical)
- Plus-declared: L01, L02, L06, L07, L10 all Low-High, INVESTIGATE, evidence gap. Telemetry-only: all Very low-Very high, INVESTIGATE.
- Intent cards (added after export): Low-Low, MONITOR_REMEDIATE, no gap, all five.
- Replay: 8 changes, decisions unchanged. DG7 L01, L02, L10 upper end Very high; DG8 L01, L02 upper end Very high; DG8 L06, L07, L10 Very low-Very high.

## For the researcher and critic
- The "v2 (ref)" label in the earlier README, CSVs and comparison file means v1. The Report 5 model (paper v2) is not scored on the lab; it needs its own wiring (models.report5, 18 signals) and a mapping, so I did not add it. Say if you want it.
- Not committed (instruction); run.json records base commit 4ec33b6 with a dirty tree.
- A mistaken first invocation created directories in `results/.../v1/`; I moved them out to the scratchpad (nothing deleted). Folder holds only the four intended files.
