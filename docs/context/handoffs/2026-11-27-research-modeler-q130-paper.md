# 2026-11-27 research-modeler: paper updated for the lab-rules-1.1 (Q130) re-run

## What was done
Updated `docs/research/paper-draft.md` to the q130 re-run (`results/2026-11-27-azure-lab-extraction-q130/`,
`results/2026-11-27-azure-lab-scoring-q130/`), following the researcher's rulings of 2026-11-27 (Q130 not applied,
option A; NHI02 credential validity, option B). Backup of the earlier text:
`/private/tmp/claude-501/-Users-vinit-khera-nhi-experiment/7c7916d3-8643-47eb-9ce3-12cb2888c64a/scratchpad/paper-draft.pre-q130.md`
(scratchpad, not durable).

Every number below was re-counted from the result files, not copied from the brief:
- Primary view `card_cells.csv`: S 20, S0 23, M 42 (was S 18, S0 23, M 44). Telemetry only: S 6, S0 19, M 60 (was 4, 19, 62).
- Ruling-coded M (primary): 26 rows (was 28); D1.2 no longer listed. Cause breakdown 26/10/2/2/2 (behaviour D3.1/D3.2 x5;
  D2.1 on L01/L02; D3.3 on L07/L10; D5.2 on L01/L02).
- Extraction BASE, primary view, before the missing-coding rule: M 16, R 2, S 44 (24 unscored, was 26), S0 23.
- Five-model replay changes: the two DG8 equal-weight rows (L01, L02) are gone; all other rows identical.

## Edits (section: old -> new)
- Abstract: 44 of 85 / 28 -> 42 of 85 / 26.
- 2.2 (structured-card paragraph): "under the frozen lab rules" -> "under the lab rules (lab-rules-1.1; section 2.7)".
- 2.6 run records: added that the lab-rules-1.1 change and the q130 folders are not yet committed (base 39c82ed).
- 2.7: source path q145 -> q130, "commit 39c82ed" -> "base commit 39c82ed; ... not yet committed"; Coding line now
  says lab-rules-1.1 (1.0 frozen 2026-11-27, changed once); new amendment (4): credential-validity rule extended to NHI02.
- 2.8 item 6: new deviation (rules changed once after freeze to 1.1; (a) applied the accepted 2026-11-25 ruling left
  out of rules and code; (b) extended it to NHI02 as a post-export rule; no range or decision changed).
- 3.11: source paths q145 -> q130; new sentence on the comparison with the 1.0 run; observability 18/44/62/4 ->
  20/42/60/6; "26 of them unscored" -> "24"; cause line 28 -> 26 and "credential lifetime and age" removed from its list;
  DG8 sentence: equal-weight now widens on three cards (L06, L07, L10), not five; prediction-comparison path ->
  q130 folder.
- 4 (Azure lab paragraph): 44 / 28 -> 42 / 26.
- 5 Limits (Azure lab bullet): added the one rules change.
- Appendix A header: "rows F7 to F41" -> "rows F7 to F43"; F11 and F38 annotated; new rows F42 (Q130 not applied,
  option A) and F43 (NHI02 credential validity, option B), both Proposed (researcher ruling 2026-11-27, recorded).
- Table 7: unchanged (every cell equals the q145 table; `seven_model_table.md`).

## Files changed
- `docs/research/paper-draft.md`
- this handoff

## Decisions proposed
None. Sources added: none.

## Not changed, by instruction
DECISIONS, OPEN_QUESTIONS, STATE (the brief excluded STATE, so the Research and Model sections were not updated),
code, results.

## Next agent
- independent-critic: re-check the lab numbers in sections 2.7, 2.8, 3.11, 4, 5 and A.6 against the q130 folders
  (F42 asks for this).
- Researcher: decide whether the q130 code and results are committed; the paper says "not yet committed".

## Open questions / things not reconciled
- The q130 extraction's `run_manifest.json` still carries the old rules-status wording ("1.1 adds only the Q130 D1.2
  rule"); the README of the q130 scoring explains it. The paper cites that manifest as a source; the wording mismatch is
  not visible in the paper but a reader of the manifest would see it.
- The v2 (reference) missing Report 5 cell totals (51 -> 47, 64 -> 60) and the telemetry-only ruling-coded count
  (31 -> 29) do not appear in the paper, so nothing changed there.
- Whether the accepted 2026-11-25 Q130 ruling predates the export cut-off (2026-11-25T18:01Z) is not stated in the log
  entries I read; the paper therefore calls it "an accepted 2026-11-25 ruling" without saying pre-export.
