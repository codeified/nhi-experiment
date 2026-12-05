# Research-modeler: three-model study (NHIMG-based, weighted-average, v3)

## What was done
- Recorded P-018 as Rejected (researcher, 2026-11-11, researcher judgment). No other status changed.
- Read nhimg.org/top-10-nhi-risks and re-read nhimg.org/nhi-risk-scoring-guide, through fetch
  summaries (not verbatim). Both pages are PRAC and AI-assisted.
  - Neither page publishes 10 scored scenarios.
  - The Top 10 page gives 10 risks, each mapped to an OWASP NHI risk with breach illustrations.
  - The guide scores one worked example.
- Wrote an implementable spec of the NHIMG-based model. Every gap in the source is frozen as an
  assumption (N1-N10), with five pre-declared variants. **No S01-S30 output was computed**; only
  synthetic hand tests T1-T10 were worked.
- Decided that the weighted-average model = B2 unchanged. B1 stays a baseline; B3 is generalised to a
  worst-case view per model.
- Analysis-plan amendment A1 covers:
  - the common perturbation protocol (F1-F4, F2-fleet) on all 30 scenarios;
  - outcomes, both policy-dependent and policy-free;
  - generic-pattern rules G1-G6 with a classification;
  - test sets and the draft OWASP mapping of S01-S30;
  - expert data as validation only (H2-A1, H10, triangulated/fragile reporting).

## Files changed
- `docs/research/nhimg-model.md` (new)
- `docs/research/analysis-plan.md` (section 11 added)
- `docs/research/baselines.md` (amendment section)
- `docs/research/unknown-signal-ceilings.md` (rejection banner)
- `docs/context/DECISIONS.md` (Rejected section; P-019 to P-023)
- `docs/context/SOURCES.md` (2 rows)
- `docs/context/OPEN_QUESTIONS.md` (Q15-Q20)
- `docs/context/STATE.md` (Research, Model)

## Decisions proposed
P-019, P-020, P-021, P-022, P-023.

## Sources added
- NHIMG Top 10 NHI Risks (PRAC, AI-assisted).
- NHIMG scoring guide re-read (PRAC, AI-assisted; FS details listed).
- Breaches named on the Top 10 page were not checked and are not used.

## Next
- **Researcher:**
  - decide P-019 to P-023;
  - answer Q15 (another scenario URL?), Q16 (archive the source and check it verbatim), Q18 (e) and
    Q19 (H10 size).
- **java-implementer (after acceptance):**
  - build the NHIMG-based model in a separate package, with tests T1-T10 and the monotonicity property
    test;
  - build the perturbation families F1-F4 for all three models;
  - save outputs with config, commit and source version.
- **Critic:**
  - review the signal-to-factor crosswalk (`nhimg-model.md` section 3), the scale map at the 3.0
    boundary, the generic-pattern rule (does "policy-free" go far enough?) and the OWASP draft mapping.

## Open questions
Q15-Q20 (new); Q8, Q10 and Q14 are still relevant.
