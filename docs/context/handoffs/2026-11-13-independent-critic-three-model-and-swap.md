# 2026-11-13 independent-critic: three-model build and unknown-rule swap

- **Reviewed:** `model3/` and `threemodel/` code, the swap and three-model tests, both result folders
  (`results/2026-11-11-three-model-first-pass/`, `results/2026-11-13-unknown-rule-swap/`), the swap spec
  (P-044), rulings A1-A3, and the five handoffs named in the task. Not read: NHIMG card codes,
  first-pass scores, evidence labels (blinding).
- **Critique file:** `docs/critique/2026-11-13-critique-three-model-and-swap.md` (blind-safe: no outputs).
  Companion with output-dependent detail: `docs/critique/2026-11-13-critique-three-model-and-swap-OUTPUT-DETAIL.md`
  (researcher not to open before finishing their own coding).
- **Counts:** 10 points: 2 High, 5 Medium, 3 Low.
- **Top items:**
  1. The swap is not a common-rule test. NHIMG N-S3, the variant matching v3's swapped rule, is omitted
     from the swap runs (the researcher's question 2). Spec A6 already says so.
  2. NHIMG primary: unknown low value 3 can exceed a legitimate completion, so the range is not a bound.
  3. Driver text and damage-floor flag disagree in swap outputs (the researcher's question 1). The
     implementer followed spec 2.4; the ambiguity is in the spec.
  4. NHIMG override flags are fixed under perturbation and no-op pairs are counted (Q38, Q42).
  5. The swap does not touch the assumed-normal vs unknown convention.
- **Verified independently:** v3 swap baseline 60/60 rows (own implementation on the reference
  `evaluate`); run 2 equals N-S2 (0 differing fields); five recorded SHA-256 values; reference
  `--check`; selected test classes pass (no `clean`, `results/` untouched). Not verified
  independently: NHIMG, weighted-average, perturbation rows, queue statistics.
- **Conformity:** implementation matches P-044, A1, A2, A3 and the scope ruling. Off-by-default
  evidence recorded and consistent. Wording of the new runs is correct ("verification", "not
  validation"); legacy v3 outputs still use "validation" (P-006 Proposed).
- **Resolved or partly resolved:** C8 (common protocol on all 30), P-001 (baselines built), C1 partly.
  Open: C2 (extended to first-pass NHIMG codes), C7 (no bootstrap code).
- **Proposals added:** P-045 (driver source and flag columns), P-046 (pair v3-swap with N-S3, reword
  sentence), P-047 (NHIMG unknown-low structural fact and coherence test).
- **Questions added:** Q46, Q47, Q48.
- **Next for the research-modeler:** rule on P-045 to P-047 and on Q38 and Q42 before any NHIMG rate is
  reported; decide the report sentence for the swap; note in the appendix that the swap does not test
  the A-versus-U convention and that A1 treats R as unknown while NHIMG p gets no floor. Also commit
  and tag before the sealed responses are opened (researcher's call).
- **Housekeeping noticed (not edited):** Q37 row still reads OPEN; swap spec header still says PROPOSED.
