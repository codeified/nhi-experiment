# Main session summary, 2026-11-11 to 2026-11-13 (start here in the next session)

Written by the main session for the next one. The full record is in `DECISIONS.md` (section "Researcher response, 2026-11-11 (recorded by main session)", appended through 2026-11-13), `OPEN_QUESTIONS.md`, `STATE.md` and the handoffs dated 2026-11-11 to 2026-11-13.

## Decided by the researcher (recorded, formal status still to be marked by the researcher)
- The study is a pilot on S01-S30; a held-out set may be added later as a dated amendment.
- Coding is done by AI plus researcher; the 0.60 weighted-kappa cut-off applies once expert scores are in.
- 3 experts per scenario. Employer colleagues from different teams may be raters; shared employer is reported as a limitation.
- Cards are shown as defined (full or partial evidence). The claim is limited to "agreement on partial-evidence cards"; the paired reduced-card test is dropped.
- Breach-analogue tag: mechanical rule (22/8), to be revisited later.
- Dimension-level perturbation definitions accepted. Unknown-rule swap accepted, specified (P-044, rulings A1-A3) and built.
- G04 dropped; gap-card sanity-check rule accepted.
- S29 D4.3 coded as a partial range [25, open]. The reference pack was reissued. The +1 label agreement is a coding change made after the label was known, not an improvement.
- R11: wording fix only.
- "Not enough information": use the ratings given; if all experts say NEI, the card is "undecidable for experts" and is compared with the model's evidence gap.
- Fixed now: 10,000 resamples; ties resolve to the higher level.
- Full/partial evidence rule frozen with three clarifications. AI labels v3: 10 FULL / 20 PARTIAL / 5 ambiguous.
- Model scope: exposure conditions only. Suspected or confirmed misuse is an incident and outside the model.
- v3 keeps "assumed normal" = 0. Only explicitly unstated inputs (M/R) are unknown and affected by the swap. v3 is a distinct model from the NHIMG-based model.
- Deferred: non-inferiority margin, expert-alpha threshold, generic-pattern size. If set after ratings are seen, the results that depend on them are exploratory.

## Built (verification only, nothing committed)
- v3 (model3), NHIMG-based model, weighted-average model, B1, B3/B3-A, the common perturbation protocol, and the unknown-rule swap (off by default).
- 220 tests pass.

## BLINDING: must hold until the researcher finishes their own coding
- Do not show the researcher any model output, decision counts or distributions.
- Folders the researcher must not open: `results/2026-11-11-three-model-first-pass/`, `results/2026-11-13-unknown-rule-swap/`, `src/main/resources/threemodel/`.
- Files the researcher must not open before finishing their own labels: `docs/research/evidence-labels-ai*.md`.
- 2 expert responses were received before the freeze. They stay sealed and unread until the tag. Still to confirm: the collection tool, ethics clearance, and that the experts rated cold.

## Researcher to-do before the tag
1. Full/partial labels in `docs/research/evidence-labels-researcher.md`, then reconcile with the AI labels.
2. Code the 30 cards against the frozen NHIMG rubric (blind to the AI codes and to model output).
3. Anchor text for signals at 0/25/50/75/100, at least D5.2 (Q35).
4. Small spec rulings: Q1, Q11, Q38-Q45 (raised by the three-model build).
5. Set the three deferred numbers before the sealed responses are opened.
6. Confirm the checks on the sealed responses.
7. Mark formal statuses in `DECISIONS.md`.
8. Approve the commit and tag. The model3 and threemodel code has never been committed (HEAD 229883b).

## Suggested next agent steps
- Independent critic review of the three-model build and the swap. Points to review: the driver vs damage-floor flag, and the NHIMG variants omitted in swap runs.

## Working preferences
- Plain language, no ID codes in body text, a glossary of IDs at the top.
- One decision at a time: the problem, a recommendation, then a question.
- Propose only. The researcher marks Accepted.
