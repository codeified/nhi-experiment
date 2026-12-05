# Handoff: java-implementer, NHIMG on the five lab cards (2026-11-27)

## Done
- Ran the NHIMG-based model (`NhimgModel`, `NhimgConfig.primary()`, same configuration as S01-S30 in `results/2026-11-14-v2-report5-protocol-all-models/`; P-030) on the coder's first-pass provisional codes, both views (plus-declared primary, telemetry-only). No model change; no code or card change. Added after the export; there is no pre-export NHIMG prediction.
- Exploratory sensitivity (one change at a time, plus-declared codes): C 8, R U (L01, L02, L10), S 5 (S = 7 cards).
- Appended NHIMG and a seven-model per-card table (both views, Arm 2) to the scoring README. Telemetry-only scores of the six signal models are marked "to be re-run" (Q145 re-parse pending).
- Did not open `~/nhi-lab-export-*`, `~/nhi-lab-private/*` or `scripts/azure-export/local/*`.

## Files
- New: `src/main/java/com/nhi/experiment/azure/LabNhimgRunner.java`, `src/test/java/com/nhi/experiment/azure/LabNhimgRunnerTest.java`, `results/2026-11-27-azure-lab-scoring/nhimg/` (README, two prediction CSVs, sensitivity CSV).
- Edited: `NhimgCardLoader.java` (two public pass-through methods, `ctrlOf` and `factorOf`; behaviour unchanged), `results/2026-11-27-azure-lab-scoring/README.md` (appended), `docs/context/STATE.md` (Implementation lines).

## Results (level low-high; decision)
Plus-declared: L01 High-Critical HIGH; L02 High-Critical HIGH; L06 Medium-Critical INVESTIGATE; L07 Medium-High INVESTIGATE; L10 Medium-Critical INVESTIGATE. Telemetry-only: L01, L02, L06, L07 Low-Critical INVESTIGATE; L10 Note-Critical INVESTIGATE. Evidence gap on all. Sensitivity and the seven-model table are in the nhimg README and the scoring README.

## Tests
`mvn -q -o test`: 420 run, 0 failures (419 plus 1 wiring test with hand-worked L01 and L07 sums). Verification only. No Python cross-check exists for this model on lab codes.

## Commit
None (per instruction). Base commit 4ec33b6; working tree dirty. Codes SHA-256 7d0098f6...32a32 (csv), 04f51128...2a23 (md).

## For the critic
- Parser reads the likelihood-factor deciding parts from the leading "[...]" of each justification (the CSV has no parts column), and ignores the coder's "impact" rows. Check that a few cards (L06 usage `use, unused`, L07 usage U) parse as intended.
- Variant (1) sets C = 8 on all five cards (all state a Tier-1 declared tier, including L10's second target); it only matters for L06.
- NHIMG telemetry-only codes follow the post-Q145 card wording; the six other models' telemetry-only scores do not.
- NHIMG scale labels (Note to Critical) are shown beside "Very low to Very high" without a claimed equivalence.

## Open questions
- None new. The coder's open questions (declared tier without environment; missing feed under C2; LEAK U; L10 grant target) remain with the researcher.
