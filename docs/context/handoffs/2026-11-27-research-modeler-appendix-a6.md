# Handoff: research-modeler, appendix A.6 and section 2.2 lab wording (Q150, option A)

Date: 2026-11-27

## What was done
Writing only, in `docs/research/paper-draft.md` (untracked). No number or results text changed.
Pre-edit copy: `/private/tmp/claude-501/-Users-vinit-khera-nhi-experiment/7c7916d3-8643-47eb-9ce3-12cb2888c64a/scratchpad/paper-draft.pre-a6.md`.

1. Appendix A.6 retitled "Azure lab" (was "Azure lab (method only)"). Rows F7 to F22 added, each copied from
   the 2026-11-27 entries of `DECISIONS.md` (plus P-080). None is marked Accepted, because the log marks none of them Accepted:
   - F7 export scoped to allow-listed identities (with the "missing, never normal" effect and the time-limit addendum): Proposed (researcher instruction, implemented)
   - F8 parser reads "None"/"null"/blank as no timestamp: Proposed (parser fix, recorded)
   - F9 declared-inputs file built by java-implementer: Proposed (researcher ruling)
   - F10 catalog timing, offset -6, wording "about 6 hours after the cut-off; no grant changes": Proposed (fact; offset on researcher's request; wording confirmed)
   - F11 lab-rules-1.0 final: Proposed (ruling); the rulings it freezes are marked Accepted 2026-11-25
   - F12 NHI02 = SPS: Proposed (researcher ruling)
   - F13 observed but unscored cells coded M: Proposed (main session's recommendation, accepted by the researcher)
   - F14 seven models, amends P-063(g); added after export = NHIMG-based and v2 (reference) per Q149: Proposed (ruling; Q149 correction)
   - F15 NHIMG lab coding from fact cards, deviations from P-063(e): Proposed (researcher ruling)
   - F16 P-080 fact-card corrections: Proposed (P-080)
   - F17 v2 reverse mapping: Proposed (researcher ruling)
   - F18 v2 known ranges as degraded intervals on DG7: Proposed (researcher ruling)
   - F19 Q145 (incl. DG9 parser application): Proposed (ruling; DG9 application by main session)
   - F20 Q146, F21 Q147, F22 Q148: Proposed (researcher rulings)
2. Appendix A status line: added "rows F7 to F22: 2026-11-27".
3. Section 2.2: "will use a structured 17-row evidence table" replaced with what was done (lab cards built by the
   extraction script as 17 coded cells per card and view; NHIMG lab codes from plain fact cards; gap cards written
   before the ruling, no such table). Consistent with section 2.7 ("Frozen rules lab-rules-1.0; no cell is assumed
   normal"; "plain fact cards").
4. Rest of paper checked (abstract, 2.6, 3 intro, 4, 5, 6): no other future-tense or "method only" lab wording found.

## Files changed
- `docs/research/paper-draft.md`
- this handoff

## Decisions proposed
- None.

## Sources added
- None.

## Not done (by instruction)
- `STATE.md`, `DECISIONS.md`, `OPEN_QUESTIONS.md` not edited (main session handles them; Q150 can be closed there).

## Next agent
- Critic: check rows F7 to F22 against the log, and the new section 2.2 sentences against
  `results/2026-11-27-azure-lab-extraction-q145/extraction_cells.csv` and `docs/research/gap-cards.md`.

## Open points (unclear in the log)
1. "Gaps kept as missing, not assumed normal" (main-session summary) has no separate log entry. Its only log text is
   in the export-scoping entry ("missing (M), never normal") and in the unscored-cells ruling, so it is folded into F7 and F13.
2. Status wording "accepted by the researcher" (unscored-cells ruling) is a researcher acceptance of a recommendation,
   not a formal Accepted status; kept as Proposed. Row E10 uses the same convention but cites "researcher choice",
   which the 2026-11-27 correction now says was the main session's recommendation.
3. P-080: the log does not record whether it was applied.
4. A.6 has no rows for the 2026-11-24/25 extraction rulings the log marks Accepted (line "ACCEPTED by the researcher
   (2026-11-25): Azure lab extraction rules", Q129 to Q133, catalog option B). F2 ("M for absent or short sources")
   predates the accepted shortened-window rule.
5. The model-names note says v2 is "never a seventh like-for-like column", but Table 7 shows it as the seventh lab column.
   The note "files dated before 2026-11-14, v2 means v1" does not cover lab files before 2026-11-27. Section 2.6 versions
   list does not mention commit 39c82ed. Front-matter date line does not mention the lab addition.
