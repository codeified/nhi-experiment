# 2026-11-27 research-modeler: two withheld sensitivities reported as aggregates

## What was done
- Applied the researcher's ruling of 2026-11-27: the two pre-specified checks (cards two or more levels apart left
  out; cards either expert flagged left out) are now reported in the paper as aggregate figures only.
- Numbers taken from the saved results, no new run, raw rating files not opened (P-077):
  `results/2026-11-26-unanchored-expert-agreement/local-review/sensitivity_drop_2plus_LOCAL_ONLY.csv`,
  `sensitivity_flag_LOCAL_ONLY.csv`, `alpha_flag_sensitivity_LOCAL_ONLY.csv`; other rows from `output/sensitivities.csv`.
- Paper edits (`docs/research/paper-draft.md`): section 2.5 secondary list; section 2.8 item 4; section 3.8 headline
  (one clause), the sensitivities paragraph, new Table 5b with a short reading; Limits expert-reference bullet;
  Appendix A.5 row E9; new A.5.1 method note and data statement.
- Pre-edit copy: `/private/tmp/claude-501/-Users-vinit-khera-nhi-experiment/66073f9a-97c1-435d-ab99-7c84b4cc0ff3/scratchpad/paper-draft.pre-edit-2026-11-27.md`
  (SHA-256 b1c6a1ae08dcdfc6c9e59cd5164b8e518301b179e3f5a365e4e9a0cafa1bc1d2; scratchpad, may be cleared).

## Files changed
- `docs/research/paper-draft.md`
- `docs/context/DECISIONS.md` (new dated section at the end: researcher ruling recorded, numbers, concerns)
- This note. STATE.md not touched (task instruction).

## Decisions proposed
- None (no new P-id). The ruling is the researcher's and is recorded as such; no status changed.

## Sources added
- None (no external source used).

## Facts and opinions
- [evidence-backed] In both checks C2 v3 minus NHIMG-based is not rejected by Holm (0.056; 0.076); v1, equal-weight
  and privilege only are rejected; worst case is not.
- [opinion] Reporting fewer figures (v3, expert-expert, C1, C2) leaks less than the full model table; not tested.

## Next agent
- independent-critic: check Table 5b against the local-review files; run a leak test on the reported subset of figures
  (both checks) against the per-card consensus and model levels.
- Researcher: see open questions.

## Open questions (for the researcher)
1. Count already public: section 3.8 says "two or more apart on 1" and `output/facts.json` gives 1, so writing
   "a few cards" in Table 5b does not hide the count. Keep, or also reword section 3.8?
2. Re-identification risk: with one card left out and the per-card consensus published, check 1's v3 QWK may identify
   the card, and its consensus then bounds both ratings. Accept, or report fewer figures for check 1?
3. Table 5b rows 4 and 5 cite gitignored files; the results folder itself is still untracked, which also affects the
   data statement ("in the repository").
4. Alpha for check 1 is not in the stored results; left as "not in the stored results" rather than recomputed.

## Update (2026-11-27, later): actual count restored
- Researcher's ruling: keep the actual count; the "under 5, write 'a few cards'" rule (from the main session's brief,
  never a researcher ruling) is withdrawn. Card IDs stay unreported. Resolves open questions 1 and 2 above (accepted
  identifiability of the one card).
- Pre-edit copy: `/private/tmp/claude-501/-Users-vinit-khera-nhi-experiment/66073f9a-97c1-435d-ab99-7c84b4cc0ff3/scratchpad/paper-draft.pre-count-restore.md`.
- Paper edits (`docs/research/paper-draft.md`): section 2.5 secondary list ("a few" clause removed); Table 5b caption
  ("a few" clause removed) and check-1 row ("a few cards" to "1"); Limits expert-reference bullet (one sentence added
  on identifiability); Appendix A.5 row E9 ("a few" clause removed); A.5.1 check 1 ("1 scenario, leaving 29" added).
  The A.5.1 method note itself had no "a few" wording; the appendix instance was in row E9.
- DECISIONS.md: ruling appended at the end of the 2026-11-27 sensitivities section. No status changes.
- Decisions proposed: none. Sources added: none. STATE.md not touched (task instruction).
- Next agent: independent-critic may confirm no "a few" wording remains and that 1 and 29 match `output/facts.json`.
