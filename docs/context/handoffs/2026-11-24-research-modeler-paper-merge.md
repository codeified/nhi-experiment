# Handoff: paper drafts merged into one paper draft (research-modeler, 2026-11-24)

## What was done
- Merged `docs/research/paper-methods-draft.md` and `docs/research/paper-results-discussion-draft.md` into one paper,
  `docs/research/paper-draft.md`. Sections: abstract; 1 introduction; 2 methods (2.1 to 2.8); 3 results (3.1 to 3.10);
  4 discussion; 5 limits; 6 conclusion; Appendix A "Assumptions and coding rules" (A.1 to A.6).
- Switched every primary figure to **Arm 2** (researcher choice 2026-11-15); Arm 1 appears only as side checks. The
  results draft had used Arm 1 for the Report 5 table, per-signal detail and MSE; those are now recomputed for Arm 2.
- New model names throughout (v1, v2 reference, v3, guide-based, equal-weight average, privilege only, worst case),
  with a name map; fixed model order; v2 set apart as a reference on its own data.
- Applied the 2026-11-15 critiques: point-baseline rows lead; MSE framing (floor holds whatever the other inputs are;
  decision kept on 11 of 12; exact split 3-4 vs 14-15, mean 7.9 describes no card); selection effect named where the
  result is shown; "every model that gives ranges flags each one"; floor effect on additive under-reporting; v1 above v3
  on missing, v3 above v1 on degraded and wrong; card-level expert differences attributed to the tool where both
  experts kept the draft; S29 sensitivity reported.
- "Exploratory study" replaces "pilot". No expert "not enough information" rule is recorded, and the gap-flag versus
  "not enough information" kappas are left out. Participants are Expert A and Expert B; the researcher's ratings are
  a separate column. Azure lab: method only, research IDs only, no resource, role or table names, no lab results.
- Appendix statuses are copied from DECISIONS.md: Accepted, Proposed (including researcher rulings recorded with formal
  status pending), or "no decision entry" for rules that exist only in SPEC_v3 (R11, the S/S0/NA codes, the arm
  definitions). Nothing was upgraded.

## How numbers were checked
Read-only `python3 -I` scripts in the session scratch area (outside the repository) recomputed, from saved files:
- Report 5 protocol, both arms, all models: point-baseline splits, decision directions and transitions, under/over,
  floor effect (`results/2026-11-14-v2-report5-protocol-all-models/java/output/report5_rows.csv`, and
  `output-old-data-before/` for before/after);
- v3 per-signal decision changes on its 12 resolved Arm 2 cards (same rows);
- MSE per model and arm, v3 essential and appearing units, exact-size split (`.../v2-coverage-completion/.../mse_cards.csv`);
- decision kept under every minimum floor set: 11 of 12 (Arm 2), 11 of 13 (Arm 1), with the Python reference used
  read-only;
- F1, F2, F3a, F3b totals and change cards (`perturbation_summary.csv`, `perturbation_runs.csv`); relabelling before/after;
- swap: 3 of 2,876 v3 stress rows change decision (baselines vs run 1 `perturbation_runs.csv`); reach 21/16 and 38/25
  from the data file;
- provenance counts, complete cards, the 38-cell recode and its 25 raise / 8 lower bound changes (old vs v2 data files);
- cards without consequence (8) or capability (9) evidence, all gap cards;
- v2 reference: 106/130 decision changes for both missing and degraded, because every perturbed row ends at
  "INVESTIGATE, evidence gap" (`experiment-results/nhi5-java-run/`), which resolves an item the results draft could
  not trace.
Expert, S29, S24 and before/after figures were read directly from their saved CSV files.

## Files changed
- `docs/research/paper-draft.md` (new).
- `docs/context/STATE.md` (Research section, one dated update).
- This handoff.
The two source drafts were not changed. No data, Java, spec, result, decision or question file was changed. No model
was run. Nothing committed.

## Decisions proposed
None. No new P-id.

## Sources added
None. The paper cites only sources already in SOURCES.md; unconfirmed ones are marked as such in the paper.

## Numbers not traced by me
1. Card-level expert differences in section 3.8 (7 of 29 cards differ; both experts kept every value on S01, S05, S21,
   S26, S28; "?" displayed on S05 and S21; S04 and S15 one-to-one splits). From the critic's 2026-11-15 check of the
   name-bearing response file, which I did not open.
2. The OWASP mapping statement (no primary card for NHI3, NHI4, NHI10). A draft mapping from the analysis plan, not
   re-checked.
3. Implementation facts quoted from run records, not re-run: Java vs Python 60/60 and 48/48, and the 21,444-row
   cross-check (read from the saved check files, not recomputed).

## What the next agent should do
- Researcher: answer the open choices below; then the critic checks `paper-draft.md` number by number.
- research-modeler (after answers): remove or keep the gap-flag / expert-uncertainty comparison, fix names, and tidy the
  appendix if any status is marked.

## Open questions (for the researcher)
1. Should the paper name the guide-based model "guide-based" (2026-11-14 naming instruction) when the Accepted naming
   decision R-6 says "NHIMG-based model"?
2. Should "exploratory study" be recorded in DECISIONS.md, since P-032 records "pilot"?
3. Should the gap-flag versus expert "not enough information" comparison stay out of the paper entirely?
4. Should rules with no decision entry (R11, the S, S0 and NA codes, the arm definitions) get one, so the appendix can
   give them a status?
5. Should the card-level expert differences (section 3.8) stay, given they come only from the critic's check of the
   name-bearing file?
6. Should Table 1 keep the all-card category rows, or show only point-baseline rows?
7. Is the employer funding statement for the lab subscription worded as you want it?
8. Should the unconfirmed method citations be verified before submission, or the sentences that use them be cut?
