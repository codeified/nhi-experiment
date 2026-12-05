# 2026-11-13 independent-critic: second pass on the three-model build and the swap

A first critique of the same material was filed minutes before I finished (`2026-11-13-independent-critic-three-model-and-swap.md`). I did not edit it. This note covers my own pass.

- **Reviewed:** `model3/` and `threemodel/` code, swap tests, `results/2026-11-11-three-model-first-pass/`, `results/2026-11-13-unknown-rule-swap/`, P-044 spec, rulings A1-A3, the handoffs of 2026-11-11 to 2026-11-13. Not opened: sealed expert responses, evidence-label files, NHIMG first-pass code and score tables.
- **Critique file:** `docs/critique/2026-11-13-critique-three-model-and-swap-addendum.md`. Sections 3 and 4 contain model output: the researcher must not open them before finishing their coding. Sections 1, 2 and 5 are output-free.
- **Top items:**
  1. Swap runs differ greatly in strength: run 1 can touch very few v3 cells, run 2 touches almost every NHIMG card. "Common unknown rule" wording overclaims (A1).
  2. The weighted-average model cannot reach High on any S01-S30 vector, worst case included (A2).
  3. The driver/damage-floor split also changes the action text of floor-test cards (A3; agrees with P-045).
  4. N-S2 is described in `nhimg-model.md` as "the guide's unknown rule" although it removes the guide's floor (A4).
  5. First-pass `run.json` code hashes are stale after the swap edit; outputs still reproduce byte for byte (A5).
- **Verified independently:** clean-copy `mvn -o test`: 220 tests pass; all three runs rebuilt with `javac` from current sources and diffed: byte-identical to the recorded folders; reference `--check`; v3 swap 60/60 rows by my own implementation; decision counts for v3, weighted-average, B1, B3 recomputed from the data file; v3 perturbation totals equal the SPEC section 8 contract; band and matrix columns of the NHIMG CSVs consistent (N-S3 differs by design). Not independently implemented: NHIMG factor means and impact rule, NHIMG and weighted-average perturbation rows.
- **Wording and tuning:** new runs say "verification, not validation"; legacy v3 report names still say "validation" (P-006 Proposed). No parameter was found tuned toward labels or ratings; no label or expert data are read by the three-model code.
- **Items resolved or partly resolved:** C8 and P-001 (confirmed independently, section 7 of the addendum); C1 still partly resolved.
- **Proposals added:** none (P-045 to P-047 from the first critique already cover the findings).
- **Questions added:** Q49 (weighted-average reach; cards touched per swap run).
- **Next for the research-modeler:**
  - Rule on P-045 to P-047, Q38, Q42 and Q49 before any NHIMG or weighted-average rate is reported.
  - Fix the swap sentence: report cards touched per run, pair v3-swap with N-S3, add the all-A-to-M companion.
  - State the weighted-average reachable range as a structural fact; consider a rank outcome as primary for it.
  - Reword the N-S2 row in `nhimg-model.md` section 7.
  - Arrange an independent implementation of the NHIMG model and a sample of perturbation rows (Q48).
- **Housekeeping (not edited):** commit and tag is still the researcher's call; no commit reproduces these results.
