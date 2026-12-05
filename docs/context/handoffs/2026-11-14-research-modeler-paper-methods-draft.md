# Handoff: research-modeler, paper methods draft (2026-11-14)

## What was done
- Drafted the methods section in `docs/research/paper-methods-draft.md` (stub replaced), from the assumptions register
  (primary source), the analysis plan and its 13 November amendment, coding rule v2, the Report 5 protocol file (with
  amendment 1a), baselines, the coverage-completion proposal, the code-structure note, the Azure lab protocol, the
  decisions log, SOURCES.md, the latest handoffs and critique, and `git log` / `git tag`.
- Sections: 1 design and question; 2 cards and coding (provenance, arms, rule v2 and its principle, recode disclosure,
  S29 history, wording ambiguity, blind second coder, structured format); 3 six models (inputs, aggregation, unknown
  handling, decision policy, rank key each) and shared rules; 4 experiments (baseline, families and row statuses, swap,
  generalised MSE, Report 5 protocol on six models, pattern classes, expert comparison with equal-weight experts and
  the researcher's column separate); 5 expert review as anchoring, not validation; 6 implementation and
  reproducibility (layers, run records, tag and commits, byte identity, UI, agents); 7 Azure lab (proposed); 8
  deviations; 9 limitations. Working notes at the end: document disagreements, items to confirm, source map.
- No result numbers. Only input counts and design facts (for example 510 cells, 38 recoded, 348/100/12/43/4/3, 7 and 3
  complete cards, 88 of 90 drafts displayed, 2 experts, 29 cards).

## Files changed
- `docs/research/paper-methods-draft.md` (filled)
- `docs/context/STATE.md` (Research, one dated line)
- this note

## Decisions proposed
None. No status marked. No sources added (citations taken from SOURCES.md; unconfirmed ones are marked so in the
draft; Kendall tau-b and unweighted Cohen's kappa have no registered source and are flagged, not cited).

## Next agent
- Researcher: answer the 11 items in the draft's "Notes for the researcher", part B; mark formal statuses if the paper
  is to cite rules as settled.
- research-modeler (later): add results after the re-run and the critic's check; update sections 2.4 and 4 if the
  reference pack regeneration or the expert re-run differs from what the draft assumes; reconcile the stale register
  rows (1.6, 1.25, 4.0.6, 4.9.2, 4.9.9) if the researcher wants.
- independent-critic: optional check of the draft against the register (fact vs opinion tags, status marks,
  verification/validation wording).

## Open questions (in the draft, not added to OPEN_QUESTIONS.md, as the task excluded that file)
- Which pattern-class rule is primary (plan rule with e, Holm, policy-free check; or the interval rule as run).
- Whether the expert analysis is re-run on the recoded inputs; whether the reference pack is regenerated.
- Funding statement for the employer-paid Azure subscription; independence-rule amendment.
- S29 gap-card sensitivity row; card-order randomisation and drafts-file origin; source verification.
