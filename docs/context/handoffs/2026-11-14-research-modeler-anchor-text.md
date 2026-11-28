# Handoff: research-modeler, anchor (cut-point) text for signals that lack it (2026-11-14)

## What was done
- Filled `docs/research/anchor-text-proposal.md`. It proposes 0/25/50/75/100 wording for 16 signals:
  - D1.1, D1.2, D1.3, D2.1, D2.2, D2.3, D3.1, D3.2, D3.3, D4.2, D5.1, D5.2 (credential leakage), D5.3 and D6.1;
  - D4.1 at 0, 25, 75 and 100, in two options;
  - D6.2 at 0, 25, 50 and 100.
- Each level has a public STD source, or is marked [data] (the level the S01-S30 codes already give) or [opinion].
  Each signal also has a measurable telemetry form for the Azure lab, with cut-points to freeze before the snapshot.
- Read all 30 cards against the recoded inputs (`scenarios_v3_signals_v2.json`, commit fac5b58), cell by cell, for
  consistency. The arms differ only in D4.3, which is not covered, so the results hold for both arms.
- Disclosures stated before anything else (file section 0):
  - adopting anchors now is a change made after results exist;
  - not tuned (no outputs, labels or expert data read);
  - [data] levels are fitted to the development set, so consistency is coding verification only, not validation;
  - this is new text, not Report 6's;
  - no recode is proposed.
- Did not touch `SPEC_v3.md`, data, Java, tests, `results/`, `target/` or `DECISIONS.md`. No model was run.

## Conflicts found (report only)
- **Definite, D4.1 Option A (class table):** S08 S:50 (Contributor is C3 = 75), S17 S:75 (C4 = 100), S18 S:75 (C4 =
  100). Under Option B (data-implied), S08 only.
- **Possible (8):**
  - S16 D4.1 and S20 D4.1 (root scope or not);
  - S29 D4.1 (C0 or C1);
  - S13 D4.1 (against the **existing** 50 anchor: a floor of 50, not 25);
  - S07 D1.1 and S26 D1.1 (A; an owner-held credential of unstated type gives 25);
  - S04 D5.2 (M; "hardcoded" gives R [50, 100]);
  - S12 D5.1 (A; agent input channel).
- **Fragile:** S10 D2.1. It is consistent only through the "shown enabled" wording, which was written from S10.
- **Arithmetic fact:** a recode of S17 and S18 D4.1 could not change their impact (consequence level 4). Nothing was
  computed for S08.

## Files changed
- `docs/research/anchor-text-proposal.md` (stub replaced)
- `docs/context/SOURCES.md` (12 rows appended)
- `docs/context/OPEN_QUESTIONS.md` (block "Anchor text (2026-11-14)", Q114-Q121)
- `docs/context/STATE.md` (Model section, one dated update)
- this handoff

## Decision proposed (for the researcher to enter in DECISIONS.md; not written there by me)

Note 2026-11-14: the P-070 row below was revised after Report 5 was read; see `2026-11-14-research-modeler-anchor-report5.md`. The rest of this note describes the earlier, now largely withdrawn, version.

| ID | Decision | Rationale | Evidence and sources | Scenarios affected | Expected effect on results | Status |
|---|---|---|---|---|---|---|
| P-070 | **Revised 2026-11-14 after reading Report 5 (supersedes the earlier text of this row).** Adopt as the governing anchor text for the 17 v3 signals: the Report 5 Appendix A8 score tables (qualifying condition per score; evidence column for telemetry), with the SPEC_v3 revisions (D4.1 at 50, D6.2 at 75, the D4.3 table, the merge rules for D1.2 and D3.2, the scope statement). Adopt new text only for the genuine gaps in `anchor-text-proposal.md` section 3 (G1 D1.1 at 100; G2 D1.2 merge conflicts; G3 failed renewal; G4 human use; G5 D3 confirmation clauses; G6 D4.1 administration over a tier not shown critical, option per Q115; G8 D4.3 cases per Q90; G9 D5.1 at 0 without attestation; G10 non-regulated data), recorded as written after first results were seen. All other earlier wording, the earlier telemetry cut-points and the D4.1 Option A/B tables are withdrawn (section 4). Scope: checking S01-S30 codes, the second-coder pack, the lab extraction rules, the paper's signal table | Report 5 is the researcher's own anchor text, written before v3 outputs existed; SPEC_v3 records the Report 6 revisions. Together they cover 84 of 85 level cells; only D1.1 at 100 is unanchored. The D5.2 gap noted in SPEC_v3 and Q14/Q35 is closed by Report 5. New text is limited to cases neither source covers | Report 5 Appendices A8, B, E, F (SOURCES row, researcher's own prior report); SPEC_v3 sections 1-4, 10; coding rule v2; OWASP NHI10 (G4 only). Levels tagged [precedent] rest on Report 5 Appendix B values, not on anchor text | S01-S30: no input changes from the text alone. Conflicts listed for separate decisions (section 5): S08/S14/S20 D4.1 (inconsistent group), S17 D4.1 (100 text met on a plain reading), 8 possible. Lab cards: signals become scorable from the Report 5 bands | None on S01-S30 outputs unless a conflict is recoded (not proposed; effect not computed, except that S14, S17 and S18 v3 impact cannot change). Agreement with labels or experts is not a criterion and was not examined | Proposed |

## Sources added
Twelve rows (SOURCES.md, 2026-11-14):
- OWASP NHI pages (8 risks);
- NIST SP 800-53 Rev. 5 (PDF hash recorded);
- NIST SP 800-63B (partial read);
- FIPS 199 (PDF hash recorded);
- CIS v8 Control 5, via the CIS assessment specification;
- Microsoft Learn: app credentials, unused apps, federation considerations, Azure roles, enterprise access model,
  and a re-read of workload identity risk;
- AWS confused deputy.

All are STD. No PRAC or IND source supports a level.

## What the next agent should do
- **Researcher:** Q114 first (Report 6 text), then Q115 (D4.1 option) and Q121 (lab cut-points), which block lab
  scoring. Then Q116-Q120.
- **independent-critic (optional):**
  - check the section 4 conflict list against the cards and the v2 inputs;
  - check the [data] levels for any wording that only one card supports (S10 D2.1 is flagged);
  - check whether any [evidence-backed] tag overstates its source (several OWASP quotes come via fetch summaries).
- **java-implementer:** nothing until the researcher decides. If P-070 is accepted, the lab extraction rules (register
  section 2.2) gain scores. No change to the v3 model code is implied.
- **research-modeler (later):** if accepted, update the register's "raw, not scored" column and the second-coder
  pack; Q88 and Q78 can then close.

## Open questions
Q114-Q121 (priority order in the file, section 6). Q90 (D4.3 uncovered cases) remains open and is not affected.
Note: `docs/research/second-coder-pack.md` (untracked) tells the coder to use anchors where they exist. If these
anchors go into the pack, the [data] levels carry the first coder's values into the second coder's instructions.
Report that agreement on value as partly built in (Q114 recommendation).
