# Main session summary 2, 2026-11-27 (start point for the next chat)

Supersedes `2026-11-27-main-session-summary.md` for the open queue; that file still holds the standing constraints and
the lab background. Read this, then the 2026-11-27 entries at the end of `DECISIONS.md`. Paper deadline: **Sunday
2026-11-29**. STATE.md sections were not updated by the agents today (they were told not to); this file is the record.

## Done this session (facts)
- **Commit `9018255`** (local, not pushed; generic AI-usage line at the researcher's request): lab-rules-1.1 parser fix
  (`LabExtractor`, `RuleSet`, `lab-rules-draft.json`, test), `scripts/incident_pattern_floor_check.py`, results
  `2026-11-27-azure-lab-extraction-q130/`, `2026-11-27-azure-lab-scoring-q130/`, `2026-11-27-incident-pattern-floor-check/`.
  421 tests pass. **Not committed on purpose:** paper drafts, context files, `.claude/agents/*`,
  `results/2026-11-26-unanchored-expert-agreement/` (also the floor check's input), older critiques and handoffs.
- **Rulings recorded in DECISIONS (2026-11-27):** Q149 A (post-export additions are NHIMG-based and v2 (reference));
  Q150 A (A.6 and section 2.2 updated); no funding statement, and no mention of funding or of who paid for the
  subscription; v3 vs NHIMG-based wording "small, not robust margin"; no standards-based (OWASP/MITRE/CVSS/KEV) reference;
  incident-pattern floor check rule, then put in the paper (A); critic items 1, 2, 3, 5, 6 rulings; seed wording A (range
  0.04 to 0.06, not a count); Q130 not applied, option A (implementation correction); NHI02 credential validity B
  (post-export extension). The researcher declined a fresh p-value re-run (critic's same-seed reproduction 0.0456 is enough).
- **Paper (`docs/research/paper-draft.md`, uncommitted)**:
  - A.6 retitled "Azure lab", rows F7 to F43.
  - Section 3.8 has the breach-analogue floor check with Table 5a. The plan's 22-card tag is primary; the 19- and 7-card
    sets are secondary; the 8 untagged cards are descriptive. The departure from P-024 is disclosed.
  - Margin and seed wording are in.
  - The new section 5 bullet on a standards-based reference is in.
  - Critic fixes are applied: items 1 to 9, 11 to 18 and 22, plus the re-check items.
  - Lab numbers are at q130: main view 20 S / 23 S0 / 42 M; causes 26/10/2/2/2; telemetry-only 6/19/60.
  - The lab-rules-1.1 deviation is disclosed. Section 2.6 and section 2.7 cite `9018255`.
  - Pre-edit copies are in the 2026-11-27 session scratchpad (may be cleared).
- **Critique:** `docs/critique/2026-11-27-critique-lab-and-new-sections.md` (with "Re-check after lab-rules-1.1").

## Open, one at a time, recommended option first
1. Critic leftovers needing a ruling: item 19 (disclose number of export runs and whether earlier ones were parsed,
   Q-C4); Q-C1 to Q-C5 in the critique file; item 23/7 (extraction manifest has no code commit or rules hash; the rules
   file was hashed after a status-text edit). Optional: unit test for NHI02's rule with a real secret.
2. Mark F42/F43 (and other Proposed lab rows) Accepted only if the researcher says so.
3. Citations: incident-report authorship; CVSS v4.0 document version; Report 5 author, date and institution;
   Krippendorff 2nd ed. p. 241.
4. A's wording checks (earlier round mentions; withheld sensitivities; RQ2 rewording; unsure sentences).
5. Final critic pass over the whole paper; merge `paper-references.md` into the paper.
6. Deck fixes (cover date, 31/98 to 31/99, slide 8); optional lab slide.
7. Commit paper and context files only when the researcher asks; decide on committing
   `results/2026-11-26-unanchored-expert-agreement/`.
8. Q73 (lab independence from the employer) still open; the funding removal did not close it.
9. Housekeeping as before: old export folders (researcher deletes), APP02 working folder, NHI02 Cloud Shell secret.
10. Commit author metadata uses an employer-domain address (critic flag, for the researcher only).

## Standing constraints
Unchanged from `2026-11-27-main-session-summary.md`, plus: no funding text in the paper; NHI02 is a client secret
(SPS), never a certificate; agents' paper edits save a pre-edit copy first.
