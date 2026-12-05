# Main session summary, 2026-11-28 (start point for the next chat)

Supersedes `2026-11-27-main-session-summary-2.md` for the open queue. Standing constraints and lab background are in
`2026-11-27-main-session-summary.md`. Read this file, then the 2026-11-27 and 2026-11-28 entries at the end of
`DECISIONS.md`. Paper deadline: **Sunday 2026-11-29**. **The deck is already submitted: no more deck work; focus on the
paper only.**

## State of the repository (facts)
- Last commit `9018255` (local, not pushed). Everything listed below is **uncommitted**: `docs/research/paper-draft.md`,
  `paper-references.md`, all context files, critiques, handoffs, `.claude/agents/*`, and
  `results/2026-11-26-unanchored-expert-agreement/` (untracked).
- Pre-edit copies of the paper from this session are in the session scratchpad
  (`/private/tmp/claude-501/-Users-vinit-khera-nhi-experiment/66073f9a-97c1-435d-ab99-7c84b4cc0ff3/scratchpad/`,
  may be cleared): `paper-draft.pre-krippendorff.md`, `.pre-edit-2026-11-27.md`, `.pre-count-restore.md`,
  `.pre-earlier-round.md`, `.pre-unsure-fixes.md`, `.pre-moderately.md`.

## Latest results (use these, not older paper text)
- Expert reference: `results/2026-11-26-unanchored-expert-agreement/` (independent round; all models re-scored
  against it; no later expert run exists). Experts identical on 21/30 cards, one level apart on 8, two or more on 1;
  alpha 0.676 [0.351, 0.886]; v3 QWK 0.43 [0.25, 0.62].
- Real-incident (breach-analogue) floor check: `results/2026-11-27-incident-pattern-floor-check/` (Table 5a).
- Azure lab: **q130 is the latest** (`-extraction-q130/`, `-scoring-q130/`, commit `9018255`; its run.json supersedes
  q145, which superseded the first `-scoring/` run). "q130/q145" are question numbers, not versions.
- NHIMG-based lab scores: `results/2026-11-27-azure-lab-scoring/nhimg/` is still correct. Java-implementer check
  2026-11-28: separate coding from raw facts, raw inputs identical across runs, re-score byte-identical
  (handoff `2026-11-27-java-implementer-nhimg-q130-check.md`). No paper change.

## Done this session (facts)
- **Citations:** incident reports cited by person authors with the impacted organisation named in the sentence;
  CVSS kept as FIRST (2023); Report 5 has no reference entry (it is this project's own earlier model, built with an
  earlier Claude version; "Report 5" stays as a label); Krippendorff (2004, p. 241) confirmed from the researcher's
  scan of the 2nd edition (section 11.4.4: rely on alpha above .800; .667 to .800 tentative). The below-.667 rule is
  on p. 242, not seen; the paper treats it as the study's own pre-set rule. References row updated.
- **Export count:** option B, "Earlier export runs were discarded unread." NHI02 declared-type check closed (no
  score effect).
- **Withheld sensitivities reversed:** both checks (cards 2+ levels apart left out: 1 card; cards either expert
  flagged left out: 7 cards) are reported as aggregates in new **Table 5b** (section 3.8) and Appendix A.5.1 (method
  note and data statement). v3's lead over the NHIMG-based model is not rejected in either (Holm p 0.0556, 0.0760).
  Actual counts kept (consent promised only no names and aggregate reporting); the researcher accepts that the one
  dropped card may be identifiable; a sentence in Limits says so. Card IDs stay unreported. Individual responses are
  not uploaded; raw ratings may be offered to a reviewer subject to the experts' consent.
- **Wording checks, all closed:** earlier round, keep all mentions and use "earlier review round" throughout; RQ2
  kept as is; the 13 "unsure sentences" checked by the critic (`docs/critique/2026-11-27-critique-unsure-sentences.md`)
  and fixed (handoff `2026-11-28-research-modeler-unsure-sentence-fixes.md`): the 47% bootstrap figure replaced by
  alpha's saved interval; "moderately" removed everywhere; consent, say nothing; E1 status "met in the round used as
  the reference: no draft or model output was shown".
- **Card-text difference (Q151): researcher chose to leave it out** (critic and main session had recommended
  disclosure). The paper must not state or imply that experts and models saw the same card text.

## Open, one at a time, recommended option first
1. **Worst case above v3 in the flag check** (critic, evidence-backed): worst case 0.61 against v3's 0.49. Plan
   section 5.2 asks for any model above v3 to be reported prominently; Table 5b shows only the C2 difference. Needs a
   ruling (recommend one sentence under Table 5b).
2. Extraction manifest has no code commit or rules hash (critic item 23/7); optional NHI02 secret unit test. Also check
   whether critic questions Q-C1 to Q-C5 in `2026-11-27-critique-lab-and-new-sections.md` are still open.
3. Mark F42/F43 and other Proposed lab rows Accepted only if the researcher says so.
4. Merge `paper-references.md` into the paper; then a final critic pass over the whole paper against the latest
   results.
5. Commits only when asked: paper, context files, and whether to commit
   `results/2026-11-26-unanchored-expert-agreement/` (the data statement says "in the repository"; Table 5b rows cite
   git-ignored `local-review/` files).
6. Q73 (lab independence from the employer) still open.
7. Researcher housekeeping: old export folders, APP02 working folder, NHI02 Cloud Shell secret; commit author metadata
   uses an employer-domain address (flag only).
8. STATE.md: research-modeler added a 2026-11-28 Research update; other sections not refreshed.

## Standing constraints
As in `2026-11-27-main-session-summary.md`, plus: no funding text; NHI02 is a client secret, never a certificate;
agents save a pre-edit copy before paper edits; decisions one at a time in plain language; no deck work.
