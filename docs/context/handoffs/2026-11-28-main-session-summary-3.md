# Main session summary 3, 2026-11-28 (start point for the next chat)

Supersedes `2026-11-28-main-session-summary-2.md` for the open queue; standing constraints there still apply. Paper
deadline **Sunday 2026-11-29**; paper only.

## State (facts)
- Commits this session (on `practicum-work`, not pushed, no AI-usage line, researcher's instruction):
  `05b8280` expert results folder and script; `18063ab` v2 on the v3 inputs (run, Java class and test, card-level check).
- Uncommitted: `docs/research/paper-draft.md`, `docs/research/ieee/` (new), `DECISIONS.md`, `STATE.md`, critiques,
  handoffs, `.claude/agents/*`.
- Pre-edit copies of the long draft (scratchpad, may be cleared):
  `/private/tmp/claude-501/-Users-vinit-khera-nhi-experiment/c44a9491-011e-4d2f-a6f0-ab0fdcb70a3b/scratchpad/`
  `paper-draft.pre-references-merge.md`, `paper-draft.pre-v2-same-inputs.md`.

## Done this session (recorded in DECISIONS.md / STATE.md)
1. References merged into the long draft (17 entries; Hayes and Krippendorff dropped, not cited).
2. Final critic pass (`docs/critique/2026-11-28-critique-final-paper.md`): must-fix 1 and 2 applied; must-fix 3
   settled by the v2 edits; should-fix 5 (commit, `05b8280`) and 9 (consent clause cut) ruled by the researcher.
3. v2 (reference) run on the v3 inputs (researcher instruction; post hoc): missing decision changed 28-29% vs 82% on
   own data; lowest-end QWK 0.46 vs v3 0.43 (paired +0.03 [-0.12, 0.15]). Critic verified
   (`2026-11-28-critique-v2-on-v3-inputs.md`). Card-level check: same lowest level 21/30; of 9 differences v2 higher
   and closer on 8 (risk matrix at low impact 6; permission depth as likelihood 2), v3 on 1. Included in the paper
   (option A).
4. STATE.md Model / Implementation / Latest critique sections refreshed.
5. **IEEE version written**: `docs/research/ieee/main.tex` + `references.bib` + README (Overleaf, pdfLaTeX). Body
   about 4,700 words (estimate 7-8 pages); structure per researcher: problem, approach, methodology, results,
   practical application, limitations, future work; process detail cut. Not compiled here (no LaTeX installed).

6. **IEEE version expanded** (researcher: 12-page limit excludes appendix and references; add back results tables,
   methodology detail, lab section, worked example S17). Critic's IEEE critique
   (`2026-11-28-critique-ieee-version.md`) M2-M6, S1-S11, S13 and m1-m12 applied; M1 placeholders kept in red for the
   researcher. Body about 6,900 words and 9 tables (estimate 9-10 pages). `main.docx` built from `main.tex` by
   `build_docx.js` (needs npm `docx`; run with NODE_PATH to a folder where it is installed); red bold = to fill in.
   Not compiled or visually checked in Word (Word automation timed out).

7. Critic re-check of the expanded version done (RM1-RM3, RS1-RS7, Rm1-Rm7 applied). Then a plain-language,
   step-by-step rewrite (researcher request): key-terms table, S17 introduced in III-D and reused in IV, question and
   takeaway per results subsection. Pre-rewrite copy: scratchpad `main.pre-readability.tex`. Body about 8,100 words,
   13 tables in all (10 in body); estimate about 10 pages.

8. Critic meaning-drift check of the rewrite done (`Readability-rewrite check` section of
   `2026-11-28-critique-ieee-version.md`): RW-M1-M5, RW-S1-S8 and Rw-m1, m2, m4 applied; Rw-m3 (optional) skipped.
   No number changed; all internal references verified. `main.docx` rebuilt.

9. **`docs/research/ieee/main.docx` is now the master** (researcher, 2026-11-28). Do not rebuild it from `main.tex`
   (that would overwrite Word edits); `main.tex` is a frozen backup. Workflow: researcher adds Word comments; Claude
   edits the docx with tracked changes and comment replies (docx skill), checking numbers and claims against `results/`.

## Open, one at a time
1. Researcher: open `main.docx` in Word / compile `main.tex` on Overleaf; check layout, page count, wide Table IV.
2. Fill in: repository URL (Appendix A, red placeholder; do not insert the GitHub account without asking) and the
   author/affiliation line.
3. Remaining should-fix 4, 6, 7, 8 and minor 10-13 of the final critique apply to the long draft only; the IEEE
   version already reflects 4, 7 (not quoted), 8 and model order. Ask whether the long draft still matters.
4. Commits only when asked (paper, IEEE files, context files; ask about the AI-usage line).
5. Q73 (lab independence from the employer) still open; researcher housekeeping flags as in summary 2.
