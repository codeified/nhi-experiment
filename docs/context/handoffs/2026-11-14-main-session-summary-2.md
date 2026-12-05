# Main session summary, 2026-11-14 (second; start here in the next session)

Supersedes `2026-11-14-main-session-summary.md`. Full record: `DECISIONS.md` (entries dated 2026-11-14, "recorded by
main session"), `OPEN_QUESTIONS.md`, `STATE.md`, `docs/research/assumptions-register.md`, and the handoffs of 2026-11-14.

## Working preferences (unchanged)
- Plain language; IDs only in a glossary. One decision at a time with a recommendation. Propose only; the researcher
  marks Accepted. Subagents cannot create new report files: the main session creates stubs or saves their text.

## Git (local only, branch `practicum-work`, nothing pushed)
- `a3126f7` pre-recode snapshot, tag `pre-recode-2026-11-14`; `39f256c` layered code restructure (byte-identical);
  `fac5b58` recoded data (v2 files; old files untouched); `ddb3f10`, `cd28814` guide-based Q67 rule and Report 5 table
  on six models; `b702eb8` v2 re-run results; `71e859e` handoff.
- Excluded from git (`.gitignore`): name-bearing expert-analysis folder and one handoff (pseudonymise first, Q51),
  `.planning/`, `.claude/hooks/`, the Report 5 docx (hash in SOURCES.md).
- Uncommitted now: doc edits by agents (STATE, OPEN_QUESTIONS, SOURCES, DECISIONS, register, research docs), `.gitignore`.
- Commits carry the researcher's employer-domain author email; consider changing before any public push.

## Decisions taken this session (all recorded; formal status pending unless stated)
- Report 5 protocol on all six models (reverses P-056); all 30 cards, Arm 1 primary, complete vs gap split.
- Expert reference: equal-weight independent experts; researcher's ratings in a separate column; preferred weighting
  only as a disclosed side check. Expert "not enough information" rule: NOT recorded (researcher's instruction).
- Guide-based stress rules (Q67): 2-point step, own scales, control never shifted, full steps only.
- Coding rule v2: one rule for every signal (explicit unknown = missing; unmentioned = assumed normal; D4.3
  "Not stated" follows the arm), governed by one principle (an unknown phrase opens only the signal it names; event
  wording is not an unknown). 38 cells recoded per arm; rulings Q94-Q113. Card text not rewritten; ambiguity is a
  limitation; blind second coder planned; structured 17-row format for new cards.
- Anchors: Report 5 Appendix A score tables govern (+ SPEC_v3 revisions, D4.3 from spec), new text only for gaps
  G1-G10; no separate scoring-rules tables.
- Azure: personal tenant (own directory), subscription employer-paid (disclose); only NHI01-NHI10 pulled.

## Verified results (critic 2026-11-14, `docs/critique/2026-11-14-critique-coding-rule-v2-rerun.md`)
All re-run numbers reproduce. Safe headline numbers and wording to avoid are listed there. Key cautions: lead Report 5
missing/degraded figures with point-baseline cards (P-071); S29 is v3's only decision change, label agreement now
20/30 Arm 1 and 19/30 Arm 2 (P-072); report all three expert-agreement measures (Q126).

## Built
- Local UI: `./run-ui.sh`, http://127.0.0.1:8770/ (v2 data file selectable).
- Docs ready: `arm-coding-rule-v2.md`, `report5-protocol-all-models.md`, `assumptions-register.md` (stale in places),
  `paper-methods-draft.md` (no results yet), `second-coder-pack.md` (4 researcher choices pending),
  `anchor-text-proposal.md` (reconciled with Report 5), `azure-lab-protocol.md`, `azure-design-intent-register.md`,
  `code-structure.md` (says Report 5 table not implemented: stale).

## Next (suggested order)
1. Formal-status checklist: one page of every pending decision for the researcher to mark (offered, not yet built);
   include P-062..P-072, Q68-Q72, Q125-Q126, second-coder choices, anchor gap questions Q115-Q124.
2. Doc tidy pass (research-modeler): register and plan to current state, the 14 cross-document inconsistencies,
   stale "21/30", code-structure.md.
3. Deck: methods slides, then findings from critic-safe numbers (deck: https://claude.ai/artifact/Eyy5A85kYv14x13LdBYQSj;
   local source in this session's scratchpad `deckpub/`).
4. Pseudonymise names (Q51), then commit the expert-analysis folder.
5. Azure: researcher fills the design-intent register; remaining items Q74-Q93.

## Backlog added 2026-11-15 (researcher's request)
- **Re-score the guide-based model's inputs.** An AI agent (research-modeler) scored the guide's five factors (exposure, age, ownership, usage, privilege) and override flags for all 30 cards in one first pass (P-026, Q21); no independent re-score has been done. Next: the researcher or an independent coder re-scores the factors on all 30 cards blind to the first pass; compare and report agreement; re-run the guide-based model if codes change (dated recode, before/after). Until then, the deck and paper state it as a limitation.
