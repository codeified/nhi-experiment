# Handoff: research-modeler, critic fixes to the paper (2026-11-27)

## What was done
Applied the researcher-accepted factual fixes from `docs/critique/2026-11-27-critique-lab-and-new-sections.md` to
`docs/research/paper-draft.md`: items 4, 7, 8, 9, 12, 13, 14, 15, 16, 17, 18, 21, 22, plus commit `39c82ed` in the
section 2.6 version list. Items 1, 2, 3, 5, 6, 11 and 20 were already handled by the main session and were not
touched. Items 10, 19, 23 and 24 were left for the researcher, as instructed. Every fix was checked against its source
before writing:
- SPEC_v3 (grep: only external source NIST SP 800-30 Table I-2; no OWASP, CVSS, MITRE or KEV);
- `results/2026-11-27-azure-lab-scoring/comparison_with_predictions.csv` (item 7);
- `results/2026-11-27-azure-lab-scoring-q145/telemetry_plus_declared/lab_predictions.csv` detail column and
  `card_cells.csv` D6 sources (item 8);
- `ruling_coded_m_cells.csv` (item 16);
- `results/2026-11-27-azure-lab-extraction-q145/run_manifest.json` views and log coverage (items 15, 16);
- `results/2026-11-27-azure-lab-scoring-q145/replay_level_changes.csv` and the 2026-11-25 intent predictions, for the
  "v2" = v1 labels (item 12);
- `results/2026-11-27-azure-lab-nhimg/README.md` change log (F16 applied);
- DECISIONS.md: the 2026-11-24/25 lab extraction entries, the 2026-11-25 acceptance block, the F7 export entry, P-023
  and P-024.

No result number was changed. The only new numbers come from saved files: the pre-rule cell counts M 16, R 2, S 44
(26 unscored), S0 23; log start 0 to 2 days, Key Vault 27.

A pre-edit copy of the paper is in the main session's scratchpad (`paper-draft.pre-critic-fixes.md`).

## Files changed
- `docs/research/paper-draft.md` (untracked; paper only)
- this handoff

## Decisions proposed
None.

## Sources added
None. All sources used were already logged.

## For the next agent / researcher
- **Possible inconsistency, not fixed (results question).** Accepted Q130 (2026-11-25, A.6 F38) sets NHI01 D1.2 = 50
  from the secret's dates. The q145 extraction leaves L01 D1.2 unscored "(Q121)": raw max lifetime 180 days, never
  expires false. The 2026-11-27 ruling (F13) then codes it M. The researcher should say whether F13 was meant to
  override Q130 for L01. If not, L01's cells change, and that needs a decision before the paper says anything new.
- **A.6 F14** still says "five pre-registered signal models", because that is the log's own wording. Item 14 named
  only sections 2.7 and 2.8. The researcher may want "pre-specified" there too.
- **A.6 F12:** "the register's 'certificate' entry" was changed to "the register's earlier credential-type entry",
  to follow the rule that NHI02 is never described as a certificate. The substance is unchanged.
- **Title** changed from "six" to "seven risk models", as instructed. The abstract still says "Six transparent ordinal
  models" (the S01 to S30 comparison) with v2 as a reference. The researcher may prefer a different title.
- Still waiting for the researcher: item 10 (seed count, 1 vs 2 of 20), item 19 (number of export runs), item 23
  (untracked floor-check and expert-round files; lab `run.json` base 4ec33b6), item 24 (author metadata).

## Open questions
- The Q130 versus F13 point above (not added to OPEN_QUESTIONS.md: this task's scope was the paper only).
