# Main session summary, 2026-11-29 (start point for the next chat)

Supersedes `2026-11-28-main-session-summary-3.md`. Paper deadline: **2026-11-29** (today). Paper only; the deck is
already submitted. Start the next chat with: *"Read docs/context/handoffs/2026-11-29-main-session-summary.md and
resume."*

## 1. The deliverable and how to edit it (read first)

- **Master file: `docs/research/ieee/main.docx`** (researcher's decision, 2026-11-28). IEEE two-column layout in Word.
  - Do **not** run `docs/research/ieee/build_docx.js`: it regenerates the docx from `main.tex` and would overwrite every
    Word edit and comment.
  - `main.tex` / `references.bib` are a frozen LaTeX backup from 2026-11-28 and are **out of date**. The long Markdown
    draft `docs/research/paper-draft.md` is older still. Neither is kept in sync.
- **Workflow.**
  - The researcher edits in Word with Track Changes on and leaves comments.
  - Claude reads the comments, answers in the comment thread (author "Claude") and makes its edits as tracked changes
    (author "Claude").
  - Every number or claim is checked against `results/` before it goes in.
- **Editing method that works** (no `soffice`, no `pandoc`, Python 3.9 only, so the docx-skill helpers fail):
  1. Copy `main.docx` to the scratchpad and unzip it with `python3 -I -c "import sys,zipfile; zipfile.ZipFile(...).extractall(...)"`.
  2. Edit `word/document.xml` with `docs/research/ieee/tools/trk.py`:
     - `find_para`, `parse`, `replace`, `insert_after`, `new_para`, `add_reply` (threaded comment reply).
     - It handles other authors' `w:ins`, `w:del`, `w:moveTo` and `w:moveFrom`.
     - Set `trk._id[0]` above the highest existing id, and set `trk.DATE` for each batch.
  3. Re-zip with `zip -XrDy`.
  4. Validate every `.xml` with `xml.dom.minidom`.
  5. Preview the accepted text with deletions stripped.
  6. **Before copying back**, check that there is no `~$main.docx` lock file and that the master's content is unchanged
     since it was read (compare zip members, not bytes).
- **Lesson.** Once Word was open, saved over a Claude edit and lost the first AI use statement. Always ask the researcher
  to close the file in Word before writing. A lock file `~$in copy.docx` belongs to a different file, "main copy.docx".
- **Gotchas.**
  - In Python `%`-formatting, `%` in text such as "60% (6/10)" breaks the format; use string concatenation.
  - Text runs use ` ` before citations ("credential [2]").
  - Table numbers in the docx are manual text ("TABLE XIV").

## 2. Repository state (facts)

- **Branch `practicum-work`.** Not pushed. Commits made without the AI-usage line, at the researcher's choice (ask
  again each time).
  - `05b8280` expert results folder and script.
  - `18063ab` v2 on the v3 inputs (decision-change and expert agreement) plus the card-level check.
  - `6f6fe2c` v2 on the v3 inputs: minimum sufficient evidence and assumed normal to missing.
- **Uncommitted:**
  - `docs/research/ieee/` (main.docx, main.tex, references.bib, build_docx.js, README, tools/trk.py)
  - `docs/research/paper-draft.md`
  - `docs/context/DECISIONS.md`, `STATE.md` and `SOURCES.md`
  - the handoffs and critiques of 11-28 and 11-29
  - `.claude/agents/*`
  - Ask before committing any of them.
- Today's rulings and facts are recorded in `DECISIONS.md` (entries dated 2026-11-29). New sources are in `SOURCES.md`
  (rows of 2026-11-29).
- **Critiques today:**
  - `docs/critique/2026-11-28-critique-ieee-version.md`: re-check sections plus the readability-rewrite check.
  - `docs/critique/2026-11-29-critique-v2-mse-a2m.md`.
  - All their items are applied.

## 3. What was done in main.docx (2026-11-28 to 11-29)

Most are tracked changes by Claude; some the researcher already accepted.

1. **Abstract**, rewritten per the researcher's comments.
   - It covers seven models; missing and blurred evidence (23–34% and 9–31% on the same inputs); direction; and the
     minimum-evidence sentence. The current wording, accepted and clean: *"Our analysis found that, for every model, a
     few facts stated on a card were enough to guarantee at least the risk level the model gives with all its evidence.
     For v3, the exact level was recovered on 58% of the scenarios it resolves, using about 3 of its 17 signals; for the
     two averaging models, never."*
   - The urgency sentence was added (attackers use AI to find and exploit weaknesses faster).
   - Model list: "three built in this project (including v3, whose risk matrix is tailored from NIST SP 800-30)".
   - Length about 280 words; the IEEE guide is 150–250.
2. **New citations, all verified on primary pages:**
   - [18] Palo Alto Networks 2026, 109:1 machine-to-human identities. It replaces the deck's 82:1, which couldn't be
     confirmed.
   - [19] Microsoft Security Blog post on MDDR 2026. Uses Microsoft's own wording; "faster than defenders can fix" is
     only in secondary coverage.
   - [20] OWASP Agentic Top 10 2026 (autonomy).
   - [21] Anthropic, "Claude".
   - [22] MITRE ATT&CK T1078.
   - "Attackers favour stolen credentials" was dropped: Verizon's current DBIR says vulnerabilities now lead.
   - **References are out of first-cited order** ([21] is cited last, [22] in Section I-E). Renumber everything in one
     pass at the end.
3. **Deck alignment:**
   - An "Earlier round" item in Section IV-C. The same two experts saw v3-aligned drafts (QWK 0.94), then chose to revise
     their ratings without drafts, and the paper uses only the revised ratings ("chose to revise" is the researcher's
     statement).
   - Three research questions: RQ1 sensitivity, RQ2 sufficiency, RQ3 agreement. The roadmap and discussion labels were
     updated.
   - Practical Application restructured as the deck's five steps.
4. **Section I comments (researcher round 1), all answered in their threads:**
   - Ground truth rewritten as a "reference standard" (OWASP [1], MITRE ATT&CK [22], incident reports, two experts), with
     a short caveat pointing to Section VIII.
   - "A single researcher … with AI assistance".
   - "Study team" and "design team" replaced throughout; new Limitations item "A single researcher".
   - Key-terms clarifications: risk levels, arms, QWK, Holm/"rejected".
   - Gap flag = any difference between lowest and highest risk level. New **Table XIV** (Appendix B-D) lists the 18
     flagged scenarios (12 INVESTIGATE, 6 HIGH), referenced from Sections I-B and V-A.
5. **AI use statement**, before the references, to meet the course AI policy (Georgia Tech, pasted 2026-11-29).
   - It says Claude outlined and drafted most of the text, which the author reviewed and edited; wrote and tested the
     code; recomputed figures as a critic agent; and searched for and checked sources.
   - It points to the records in the repository and says the author keeps the chat transcripts.
   - **If the researcher rewrites text in their own words (the policy advises against verbatim LLM text), update
     "reviewed and edited".** Keep the `~/.claude/projects/` logs.
6. **v2 on the same inputs completed** (`6f6fe2c`, critic verified):
   - v2 resolves 10/30. Priority floor 10/10 with 1–2 facts; exact level 6/10 with 2–3 facts.
   - Assumed normal to missing, shared policy: 331 tests; upper raised 12%; flag 12%; decision 3% (S01 only);
     all-at-once 1/30.
   - In the paper:
     - Table IV v2 (same inputs) "exact category" = **60% (6/10)**.
     - Table VII new row "v2 (same inputs)†" with the note "†Post hoc, shared policy".
     - Section V-D adds "1 of 30 for v2".
     - Section V-G corrected to "On the 7 cards where none of the facts v2 reads is missing or partial" (the 29/41 and
       11/41 figures are unchanged).
     - Appendix A run-record row for `6f6fe2c`.

## 4. Open: researcher's round-2 comments (26 comments plus 1 reply, 2026-11-29 21:29–23:05)

The researcher replied **"ok"** to the plan below. Confirm decisions D1–D4 at the start of the next chat if anything is
unclear, then apply the plan as tracked changes plus threaded replies. Keep the body (abstract to conclusion) **≤ 12
pages**; the appendix and references don't count. Put large tables in the appendix and keep compact ones in the body.

### Decisions (proposed by Claude; researcher replied "ok")
- **D1 Background (comment 1).** Restructure Section II as:
  - (a) how risk is assessed: NIST 800-30 likelihood × impact; CISA SSVC decisions over scores; the NHIMG practitioner
    guide;
  - (b) numerical against ordinal scoring;
  - (c) why ordinal suits NHI risk under missing evidence: no probability or loss data; ranges and gap flags; Cox's
    critique as the known limit of all matrices, not a flaw specific to v3. Comment 4 is answered here.
- **D2 Arms (comment 41).** Report Arm 2 throughout and mention Arm 1 once as a side check.
  - Arm 2 follows the coding rule; "access needed: not stated" is a blank field on 17 cards, the largest single
    assumption.
  - Arm 1 is the older convention.
- **D3 Signal details (reply 51).** The researcher asked for Report 5 ("Project 5") signal and dimension details and the
  scorecard coding in the appendix, or as a repository link to keep the paper short.
  - The Report 5 document is **not in the repository**. Ask the researcher to add it to the sources folder.
  - Otherwise build the table from `docs/nhi-v3-reference/SPEC_v3.md` (score anchors) and Report 5 Appendix A8 as cited
    in DECISIONS (rows F23–F29).
- **D4 Spelling.** Convert to American English throughout (IEEE). The researcher has started ("behavior").

### Comment-by-comment plan (anchor → action)

| # | Anchor | Action |
|---|---|---|
| 0 | "It also checks that the software computes…" (I-E) | Delete the sentence (verification stays in IV-E) |
| 1 | "BACKGROUND" | D1 restructure |
| 2 | "its Table I-2" | Point to v3's tailored matrix (Table XII, Appendix A); optionally add NIST Table I-2 to the appendix |
| 4 | "Without outcome data, no study…" | Explain (D1c): a limit of ordinal matrices in general, and why ordinal is still the right choice here |
| 11 | "Each card has eight fields" | Explain: fields describe a scenario, dimensions score risk; one field feeds several signals ("access granted" → D4.1, D4.2, D4.3). Show it in the signals table |
| 12 | "coded into 17 signals…" | Say why these 17: each maps to an OWASP NHI risk or a NIST control (deck slide 7: OWASP NHI Top 10; OWASP Agentic for D3.2; NIST AC-6 for D4.3). Inherited from Report 5's 18, with two pairs merged and D4.3 added |
| 13 | same | **Table: dimension → signals → model part (likelihood: hygiene or exposure; impact) → source → card field** (body, compact) |
| 31 | "or a partial range when another stated fact sets a floor" | Answer: yes, 4 cells in Arm 2 (S05 D6.1 "at least Limited", S09 D1.2, S13 D4.1, S13 D4.3) |
| 41 | Arms paragraph | D2. Also fix the researcher's broken sentence: "Seventeen cards where the required access was not stated i.e. … , Arm 1 treated…" |
| 48 | "How much is assumed…" | **Coding summary table** (Arm 2, 510 cells): A 331 (65%), S 100 (20%), S0 12 (2%), M 60 (12%), R 4 (1%), NA 3 (1%); Arm 1: A 348, M 43, others the same; complete cards 3 (Arm 1: 7) |
| 49 | "Impact is min(…)" | Formulas on separate lines |
| 51 (reply) | — | D3 |
| 53, 54 | "Missing permissions…" | Plain wording: "If the card says nothing about what the identity can do (permission depth D4.1 and boundary crossing D4.2), and other signals already make compromise at least moderately likely, the worst-case pass assumes full permissions." |
| 55 | Decision-policy sentences | **Table: risk level → decision** (Very low→LOW, Low→MONITOR_REMEDIATE, Moderate→INVESTIGATE, High→HIGH, Very high→CRITICAL; with a gap: the lower level, but at least INVESTIGATE) |
| 56 | "SSVC" | Spell out: CISA's Stakeholder-Specific Vulnerability Categorization, a decision tree that leads to actions rather than scores |
| 61 | S17 "impact is min(⌈(3+4)/2⌉, 4)" | Formula on its own line |
| 62 | S17 calculation paragraph | **Table: step / low pass / high pass / result** for S17. Capability 3, consequence 4 → impact 4 (VH); hygiene min(D4.3 100, 75) = 75 → High; credentials M → high pass 100 → VH; likelihood H–VH; matrix H×VH = 4, VH×VH = 4 → Very high; CRITICAL, no gap |
| 65 | v1 "Risk = 0.40 Threat…" | Formulas on separate lines |
| 66 | "[7" | Name it: "Hubbard and Evans [7]"; name authors wherever a citation stands alone |
| 67 | "v2 (reference)." in the models list | **Appendix table: each model's formula plus our view of its strengths and weaknesses** (deck slides 8, 22 and 32: "Use it when / Watch out for", e.g. v3 "worst signal visible, missing evidence flagged / under-reported facts"; NHIMG "published, explainable / unknown rule changes 4–6 of 30 decisions, most cards stay ranges"; v1 "order within a band / never High here, weights hard to defend"; equal-weight "sanity baseline / dilution"; privilege only "over-privilege clean-up queue / blind to exposure and consequence"; worst case "a ceiling / cannot prioritise"). One summary line in the body. Mark it [opinion] |
| 68 | "one fact at a time" (IV-A) | Add: "We first compute each model's baseline from the stated facts, then change one fact at a time." |
| 69 | "Blurred (degraded)" | Clarify: blurred = the model is told the value is uncertain (a range of ±25); wrong = the value is silently off by 25 and the model believes it |
| 70 | "Assumed normal to missing…" (IV-A list) | Shorten to one line pointing to III-B, or remove (it's defined there) |
| 71 | "On S17. Removing permission depth…" | Simplify; consider a small table (fact removed → new range → decision). Keep the 75-against-100 note (critic RS2) |
| — | Researcher's S17 text "75 is score (Appendix ?)" | Point to the new signals or score-anchor table (D3) |

### Remaining before submission
1. Apply the round-2 plan above. Have the critic check the new tables against `results/`, then do a final meaning-drift
   check.
2. Renumber references in first-cited order (IEEE); update every in-text [n].
3. Red placeholders to fill: course name and number, university, email, repository URL (or "available to the graders on
   request"; note the employer-domain email in the commit metadata before publishing the repository), and "Accessed:
   [date]" on references 1–11.
4. The researcher accepts all tracked changes in Word and checks the layout and page count (body ≤ 12 pages).
5. Commits when asked (ask about the AI-usage line).
6. Still open, not blocking: Q73 (lab independence from the employer); `STATE.md` not updated today; `main.tex` and the
   long draft are stale.

## 5. Standing constraints (unchanged)

- Public, industry or synthetic material only; no employer content.
- Expert A/B only; no raw ratings. No funding text. NHI02 is a client secret.
- Don't state or imply that the experts and the models saw the same card text (the card-text difference is not
  disclosed, per the researcher's ruling).
- Report only final runs. "Verification", never "validation", for implementation agreement. Label post-hoc items.
- Don't help disguise AI authorship. The researcher asked for that once and was refused; the AI use statement was added
  instead.
- Ask before committing; never push.
- Keep facts and opinion apart.

## 6. Key numbers (all checked; sources in `results/`)

- **Inputs:** 65% (331/510) of Arm 2 inputs assumed normal; 3 complete cards. v3 resolves 12/30; decisions MON 1, INV
  13, HIGH 12, CRIT 4; 18 flagged (6 at HIGH).
- **Missing evidence, decision changed:** v3 29% (32/112; 3 up, 29 down; never below INVESTIGATE); NHIMG 23%; v1 28%;
  equal-weight 29%; privilege only 34%; worst case 33%; v2 own data 82%, same inputs 28–29%.
- **Blurred, decision changed:** v3 21%, NHIMG 11%, v1 13%, equal-weight 9%, privilege only 31%, v2 same inputs 17%.
- **Wrong values (v3):** false reassurance 31% (31/99) against escalation 14% (14/98).
- **Minimum evidence (v3):** priority floor 12/12 with 2–3 facts (mean 2.4), decision kept on 11/12 (not S29); exact
  7/12 with 3–4 facts (mean 3.1). v1 and equal-weight 0 exact. v2 same inputs: floor 10/10, exact 6/10.
- **Experts (revised, no-draft round):**
  - v3 lowest-level QWK 0.43 [0.25, 0.62]; expert–expert 0.70; alpha 0.68 [0.35, 0.89].
  - v3 below the consensus 18/30, above 0/30.
  - Worst case 0.46; v2 same inputs 0.46.
  - NHIMG margin +0.17, Holm p 0.046, not robust.
- **Lab:** 42/85 cells missing (26 for lack of a scoring rule); v3 HIGH on all five identities; telemetry only:
  INVESTIGATE on all five.
