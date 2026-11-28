# Handoff: research-modeler, anchor text reconciled with Report 5 (2026-11-14)

## What was done
- Read the researcher's own NHI Progress Report 5 (Appendix A8 definitions and score tables, Appendix B scenario values,
  Appendix E, Appendix F) and reconciled it with SPEC_v3 and the earlier anchor proposal.
- Rewrote `docs/research/anchor-text-proposal.md`. The Report 5 score tables were quoted by script from the extract
  (scratch scripts `parse.py` and `build.py`, session scratchpad), not retyped. Sections:
  1. coverage;
  2. the 17 governing tables (Report 5 text, the SPEC_v3 revision, the governing text);
  3. gaps G1-G10 with new text;
  4. what was withdrawn;
  5. the S01-S30 re-check;
  6. Report 5 statements that bear on earlier decisions;
  7. questions.
- Coverage: 84 of 85 level cells have governing text (Report 5 77, SPEC_v3 revisions 2, D4.3 from SPEC_v3 5). Only
  D1.1 at 100 is unanchored. Report 5 supplies D5.2 at every level, so the D5.2 gap in SPEC_v3 (Q14, Q35) is closed
  once the researcher confirms. The per-signal "scoring-rules tables" that Report 5 announces are not in the docx.
- Re-checked all 30 cards (v2 inputs; both arms) against the governing anchors:
  - conflict group S08 (50) vs S14 and S20 (75): permission depth over a tier not shown critical;
  - S17 permission depth meets the 100 text on a plain reading;
  - 8 possible conflicts: S18 D4.1; S18 D4.2 and D5.2 from one sentence; S12 D3.2; S13 D3.1 (18x is not on the
    card); S07 and S26 D1.1; S13 D4.1; S24 D1.2; S20 D1.3;
  - 4 groups resting on precedent or rulings.
- Report 5 statements that bear on earlier decisions:
  - the 30/60/80/95 criticality values are not substituted into D6.1 (Q77 recommendation revised);
  - S21 D5.1 and D5.2 are "separate facts" (answers the S21 part of Q119);
  - D2.1 already requires "enabled" (answers Q117).
- Nothing in `SPEC_v3.md`, data, Java, tests, `results/`, `target/` or `DECISIONS.md` was touched. No model was run.

## Files changed
- `docs/research/anchor-text-proposal.md` (rewritten)
- `docs/context/OPEN_QUESTIONS.md`:
  - anchor block rewritten: Q114-Q121 revised, Q122-Q124 added;
  - Q77 status cell updated, plus a note.
- `docs/context/SOURCES.md` (one row: Report 5)
- `docs/context/STATE.md` (Model section, one dated line)
- `docs/context/handoffs/2026-11-14-research-modeler-anchor-text.md` (P-070 row replaced; a pointer note added)
- this note

## Decisions proposed
- **P-070, revised.** The full row is in the earlier handoff:
  - Report 5 plus the SPEC_v3 revisions become the governing anchors;
  - new text only for G1-G10, disclosed as written after results;
  - the rest of the earlier wording is withdrawn.

  Not written to `DECISIONS.md`.

## Sources added
- NHI Progress Report 5, type "researcher's own prior report" (SHA-256 recorded). The public rows added earlier today
  stay as a record. Only OWASP NHI10 still supports text (G4).

## What the next agent should do
- **Researcher:**
  - Q114 first (adopt Report 5 plus SPEC_v3; do the scoring-rules tables exist?);
  - then Q115 (permission depth over a tier not shown critical);
  - then Q116, Q120, Q118, Q119, Q121-Q124;
  - confirm closure of Q117, of Q14 and Q35, and of the S21 part of Q119;
  - Q77 has a revised recommendation.
- **independent-critic (optional):**
  - check section 5 against the cards;
  - check that the quoted Report 5 text in section 2 matches the docx;
  - check the [precedent] tags against Report 5 Appendix B.
- **research-modeler (later, if Q114 is accepted):**
  - update the second-coder pack to point at Report 5 A8 plus SPEC_v3;
  - update the wording of coding rule v2 test T5 ("Most anchor texts are not in the repository");
  - update the paper methods draft;
  - write the lab extraction rules from the Report 5 bands.
- **java-implementer:** nothing. No model change is implied.

## Open questions
- Q114-Q124 (priority order in the block header); Q90 unchanged; Q77 revised.
- Q3 (facts-changed audit) matters here. Several Report 5 precedent values rest on scenario text that the v3 cards
  rewrote (S12, S13, S14).
