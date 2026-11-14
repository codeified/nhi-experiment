# Research-modeler: NHIMG direct card coding, impact correction, perturbation equivalents, breach coverage

## What was done
- Recorded the researcher's in-session decisions (i)-(v) and the impact clarification as P-024 to
  P-028. Each is marked "awaiting researcher sign-off". No status was changed, and P-020 and P-023
  are untouched; supersession notes are left for the researcher.
- Retrieved raw HTML copies of both NHIMG pages and verified the guide's factor table, anchors,
  bands, matrix, worked example, overrides and unknown sentences **verbatim**, plus the Top 10 titles,
  OWASP mapping and risk text. The copies are in session scratch only, with hashes in SOURCES (Q22).
- Wrote and froze the card-coding rubric **before** scoring (SHA-256 `1b22fd17...bb6c`, re-verified
  after the scores were appended). Impact uses three parts (privilege, criticality, sensitivity) with
  `MAX(Ctrl_ch, MIN(W, C), MIN(R, S))`. The rule reproduces all five guide anchors; the tier steps are
  opinion.
- Coded all 30 cards with justifying card text per part or factor, deciding parts and override
  flags. This is first-pass AI coding; the coder is not blind (disclosed). Impact ranges were
  recomputed by script.
- **Not done (by instruction):** no NHIMG risk levels, and no comparison with v3, drafts or Report 5
  labels. No signal values, outputs or drafts were opened in this task.
- Revised `nhimg-model.md` (revision 2): card inputs, the corrected impact, the unknown and partial
  rules, flag-based overrides, variants and new tests T1-T11.
- Added analysis plan 11.2a (the NHIMG perturbation equivalents, using the linkage for alignment
  only) and amended 11.1, 11.4, 11.5 and 11.6.
- Breach coverage: 6 covered, 3 partly, 1 not covered (NHI10). Gap-card options A, B and C.

## Files changed
- `docs/research/nhimg-card-scores.md` (new)
- `docs/research/nhimg-breach-coverage.md` (new)
- `docs/research/nhimg-model.md` (revision 2)
- `docs/research/analysis-plan.md` (section 11)
- `docs/context/DECISIONS.md`
- `docs/context/OPEN_QUESTIONS.md` (Q21-Q24)
- `docs/context/SOURCES.md` (6 rows)
- `docs/context/STATE.md` (Research, Model)

## Decisions proposed
- Researcher decisions to sign off: P-024, P-025, P-026, P-027, P-028.
- Research-modeler proposals: P-029 (rubric and provisional codes), P-030 (model revision 2 and
  perturbation equivalents), P-031 (gap cards).

## Sources added
- NHIMG guide and Top 10 raw copies (PRAC, AI-assisted; hashes).
- Microsoft Learn: built-in roles; managed identities.
- Kubernetes RBAC documentation.
- Breach leads (INC, UNCONFIRMED, not read).

## Next
- **Researcher:**
  - sign off P-024 to P-028; decide P-029 to P-031;
  - Q21 (independent coder), Q22 (archive the pages), Q23 (naming), Q24 (gap cards);
  - mark the P-020 parts superseded if agreed.
- **Independent coder:** re-code the 30 cards with the frozen rubric, blind to v3 material; start
  with the 12 hard calls in section 4.1.
- **Critic:** review the impact combination rule, the within-band points, the ended-purpose
  inferences, the "any" rule for F2-N, and the G3 "at most partial" pre-classification.
- **java-implementer (after acceptance and adjudicated codes):** NHIMG package from a new card-code
  data file (a data addition the researcher must approve), tests T1-T11, and the F1-N to F4-N
  operations.

## Open questions
- New: Q21-Q24.
- Still relevant: Q8, Q16 (partly closed by Q22), Q18, Q19, Q20.
- Q17 is resolved by the change of input, pending sign-off.
