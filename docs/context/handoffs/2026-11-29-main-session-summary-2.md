# Main session summary 2, 2026-11-29 (start point for the next chat)

Supersedes `2026-11-29-main-session-summary.md` for status. Sections 1 (editing method), 5 (standing constraints) and
6 (key numbers) of that note still apply. Start the next chat with: *"Read
docs/context/handoffs/2026-11-29-main-session-summary-2.md and resume."*

## Done this session (facts)
- **Round-2 plan applied to `docs/research/ieee/main.docx`.** All tracked changes are by "Claude" (dated
  2026-11-29T23:50, 2026-11-30T00:30 and 00:40), with replies in all 26 round-2 threads. Scripts:
  `docs/research/ieee/tools/round2_2026-11-29.py`, `round2b_…`, `round2c_…`.
  - Section II restructured (D1). Arm 2 is used throughout, and Arm 1 is a side check: only S01 differs, and 17 cards
    are flagged against 18 (D2). American spelling (D4).
  - New body tables:
    - II signals (dimension, model part, usual card field, sources);
    - IV coding summary;
    - V decision policy;
    - VII S17 step by step;
    - VIII S17 one-fact changes.
  - New appendix sections:
    - A-E, signal scores: Table XVIII gives all 17 signals at 0 (normal) to 100 (maximum), from Report 5 A8 and the
      SPEC_v3 revisions, per the 2026-11-14 ruling on Q114;
    - A-F, model formulas and use/watch-out, marked as opinion (Table XIX);
    - a NIST Table I-2 note under Table XVII.
  - Tables renumbered I–XXI. Old to new: II→III, III→VI, IV→IX, V→X, VI→XI, VII→XII, VIII→XIII, IX→XIV, X→XV,
    XI→XVI, XII→XVII, XIII→XX, XIV→XXI.
- **Critic check:** `docs/critique/2026-11-29-critique-round2-tables.md`. All numbers verified. Applied: F1–F3,
  F5–F9, and F10 (the arms wording and the Table XX pointer).
  - Not applied: F4 (reference [22] covers T1078 only, while Table II cites T1078.004, T1098.001 and T1552). Do it in
    the reference renumbering pass, and check the technique pages first.
  - Not applied: the S17 quote ellipses (they predate round 2).
- **Report 5 checked in:** commit `f1ce20c` ("Include AI line" chosen by the researcher). It removes the `.gitignore`
  line and adds `docs/sources/NHI_Progress_Report_5 (1).docx`, unchanged. SOURCES.md row updated (uncommitted).
- Body is now about 10,800 words including tables (an estimate of about 11 pages). The researcher must check the page
  count in Word (limit: 12 pages).

## Remaining before submission
1. The researcher reviews and accepts the tracked changes in Word and checks layout and page count.
2. Renumber references in first-cited order (IEEE), including F4.
3. Red placeholders: course name and number, university, email, repository URL, and "Accessed: [date]" on references
   1–11.
4. Commits when asked (ask about the AI-usage line each time). Uncommitted: `docs/research/ieee/`, the context files,
   the critiques and handoffs, and `.claude/agents/*`.

## Update 2026-12-01: researcher's round-3 comments (17)
Applied as tracked changes by "Claude" (2026-12-01T23:30), with replies in every thread. Script:
`docs/research/ieee/tools/round3_2026-12-01.py`.
- **Arms removed.** "Arm 1" and "Arm 2" no longer appear anywhere. The coded-as-missing analysis is the only one
  reported; Table IV now has one column. One disclosure stays in Section IV-F: coding an unstated need as missing was
  chosen after results existed, and the earlier choice changes one v3 decision (S01).
- **Wording.**
  - The six groups are now called "signal categories".
  - Simpler fields and signals paragraph.
  - The impact formula line now says "on levels 0–4".
  - V-F gives the QWK and p values of the three rejected models.
- **Appendix.**
  - A-E has no Report 5 or SPEC pointers. It links to `[Repository URL]/docs/sources/` and lists the four v3 changes.
    The cap reason is a * note on the D4.3 row.
  - A-F is now formula plus "What we observed" (facts only, full words).
  - Table XX has a how-to-read note.
  - Appendix B's breach-pattern subsection is deleted and the rest relettered B and C.
- **Open, the researcher's decision:**
  1. Comment 39, S17 "actual usage is not specified". Recommended: keep the code (coding-rule test T2: usage is an
     event) and only clarify the sentence; no rerun.
  2. Comment 31, "treat unstated permission as 50". Not possible without a model change; a plainer sentence is offered
     in the thread.
  3. Comment 84 follow-up: also drop the V-F "Breach-like scenarios" paragraph, the Disclosures mention, the Limitations
     mention and the run-record wording?

## Update 2026-12-05: rounds 4, 4b and 5 written to the master; behavior recode in progress
- **Written to `docs/research/ieee/main.docx` on 2026-12-05** (tracked changes by "Claude"). The master was checked unchanged against the copy read in round 4 before writing; the pre-write copy is in the session scratchpad. Scripts: `tools/round4_2026-12-02.py`, `round4b_2026-12-02.py`, `round5_2026-12-05.py`.
  - Round 4: researcher comments of 2026-12-02 (NHIMG paragraph, equal-weight, privilege only, blurred test, minimum evidence, statistics, Table X note), new Appendix A-G with Table XX (NHIMG anchors), tables XX→XXI and XXI→XXII, 11 replies.
  - Round 4b: critic fixes from `docs/critique/2026-12-02-critique-round3-4.md` (AI-use dates Oct–Dec 2026, seed range 0.04–0.06, v1/worst case/v2 descriptions, Table XIX v3 cell, override 1, small fixes).
  - Round 5: researcher rulings 2026-12-05: NHIMG codes reviewed, no changes (Limitations, Table XIX, lab paragraph); disclosures kept out of the paper (recorded in DECISIONS.md and git); AI use sentence on AI-proposed rules added for the researcher's review.
- **Behavior recode (post hoc, rulings 2026-12-05 in DECISIONS.md, Q154/Q155):** D3.1–D3.3 missing and NHIMG usage unknown on S02, S05, S08, S17, S21, S22, S24. The implementer is rerunning everything on the 7-card inputs (plus input sync, reference expected outputs, wrapper fix, two-extremes sensitivity). The 4-card rerun (`results/2026-12-05-behavior-recode/`) and its critique (`docs/critique/2026-12-05-critique-behavior-recode.md`, 73 paper locations) are superseded once the 7-card run lands.
- **Next:** critic check of the 7-card run; then update the paper's numbers, S17 text, Tables IV, VI, VII, IX–XIII, XIX–XXI and the coding-rule clause (4) in a new round; draft one or two sentences on the two-extremes sensitivity. Remaining from earlier: reference renumbering (incl. [22]), red placeholders, page count.

## Update 2026-12-05 (later): behavior recode finished and in the paper
- **Final ruling (DECISIONS.md, 2026-12-05):** v3 behavior signals D3.1–D3.3 are missing on 11 cards (S02, S03, S05, S08, S17, S19, S21, S22, S23, S24, S30) by the rule "missing when the card says the identity's use (including access or retrieval by others), or the record that would show its use, is unknown or not supplied; no anomaly or misuse described/reported/evidenced stays assumed normal". S14 excluded. NHIMG codes unchanged (first pass restored, S08 usage 7). Post hoc; the researcher keeps the disclosure out of the paper.
- **Final run:** `results/2026-12-05-behavior-recode-11cards/` (442 tests pass; reference `--check` all match); the 4-, 7- and 10-card folders are SUPERSEDED. Two-extremes sensitivity: `results/2026-12-05-two-extremes-coding/`. Critic: `docs/critique/2026-12-05-critique-behavior-recode-11cards-addendum.md` (all figures verified; section D gives the direction of the post-hoc effect).
- **Paper:** rounds 6a (coding rule clause 4, S17 text and Tables VI/VII) and 6b (critic items 1–87 plus a two-extremes sentence in V-D) written to `main.docx` as tracked changes. Scripts `tools/round6a_2026-12-05.py`, `round6b_2026-12-05.py`.
- **Still to do:** Table XVI run rows after a commit (item 80); coding-rule document `docs/research/arm-coding-rule-v2.md` items 88–94 and `SPEC_v3.md`/reference README item 95 (research-modeler); nothing committed (results, data, tests, context files, paper); reference renumbering, placeholders, page count.
