# Handoff: independent-critic, final readiness review (2026-12-06)

## What was reviewed
- `docs/research/ieee/main.docx` (scratchpad copy): the accepted-view text (numbered paragraphs P1–P1177) and the raw package (`document.xml`, `comments.xml`, `commentsExtended.xml`, `people.xml`, `docProps`).
- The committed file `git show HEAD:docs/research/ieee/main.docx` (HEAD `ba13fe8`), for comparison.
- `docs/context/` (STATE, DECISIONS, OPEN_QUESTIONS, SOURCES) and the 2026-12-06 critiques and handoffs.
- `results/2026-12-05-behavior-recode-11cards/`, `results/2026-12-06-holm-set-v2/` and `results/2026-12-06-azure-lab-*`.
- Headline figures recomputed with my own `python3 -I` script, which does not import the reference. It lives in the session scratchpad and is not kept in the repository.
- References [1], [6] and [14] re-read against the live pages.

Read-only: no paper, code, data, results, spec or decision status was changed.

## Critique file
`docs/critique/2026-12-06-critique-final-readiness.md`

## Score
- **58% now.** Content and science 68, presentation 64, compliance, format and integrity 30, weighted 50/25/25.
- **About 77%** after the blocking fixes.
- **About 85%** with the top five improvements as well.

## Top-ranked items (blocking)
1. **B1.** Two disclosures in HEAD are gone from the working copy, with no tracked deletion and no ruling:
   - the raters share the author's employer (IV-C, VIII);
   - "Coding after results" (VIII): recoded after results and after the ratings were read, with an AI agent, not blind.
2. **B2.** The file is not clean:
   - 174 insertions, 167 deletions and 108 comments (62 not done);
   - a corporate account ID in `word/people.xml`;
   - the `docProps` title says "Seven Risk Models".
3. **B3.** Unsettled decisions:
   - P-092 is still Proposed;
   - Q163 is open (marked blocking for Table XV);
   - Table XV's "Predicted" row and P306 present the post-export NHIMG and v2 scores as predictions.
4. **B4.** References:
   - 11 online sources have no access date, and [1]'s is misplaced;
   - [10] and [26] have no year;
   - [29] is cited before [28];
   - quote styles are mixed.
5. **B5.** Reproducibility:
   - the primary Holm run and the lab runs are untracked;
   - `run.json` still says "NOT committed";
   - two Table XX rows come from a git-ignored file;
   - Appendix A-A ends in a dangling colon and pins no commit or tag.
6. **B6.** Length: the abstract is 345 words; the body is at the 12-page limit and must be checked in the PDF.

## Number mismatches found (all in the abstract, P5)
- Blur range "9% to 31%"; Table IX gives 8% (worst case, 9/112) to 31%.
- "Softened urgent decisions into 'investigate'": 9 of v3's 29 downward moves are CRITICAL→HIGH.
- "For every model, a few facts … guarantee …": true only on resolved cards; trivial (0 facts) for worst case.
- "70%" is 7/10; it was 7/12 = 58% before the post hoc recode, which is now undisclosed.

Everything else I recomputed matches:
- Tables IV, IX (missing and blurred), X, XII, XIII and XX, and Table XXI;
- the V-A baselines and the two extremes;
- the matrix note;
- the S17 arithmetic.

## Items resolved
- Table-checks items 1, 2, 3 and 7.
- Professor-review items 1, 2, 5 and 9 partly.
- Professor-review item 3 **regressed**.
- Professor-review items 4, 6, 7, 8 and 10 still open; comment 87 (access dates) still open.

## Proposals and questions added
- P-093: restore the two disclosures, or record a ruling.
- P-094: mark the post-export cells of Table XV.
- Q164: were the removals deliberate? (blocking)

## What the research-modeler should address next
1. B1 (P-093 / Q164): ask the researcher. Then restore the employer sentence in IV-C and VIII and the "Coding after results" paragraph, with the recode direction.
2. B3 (P-094): reword P306 and the Table XV note once the researcher accepts P-092 and answers Q163.
3. Abstract: fix M1–M4 and cut it to 250 words or fewer. Apply P-090(a)/(b) in the abstract, III-E and X.
4. B4 references: access dates, the [28]/[29] order, years for [10] and [26], and uniform quotes. Complete Appendix A-A with a tag or commit.
5. Then the java-implementer commits the 2026-12-06 runs and updates `run.json`. The researcher accepts or rejects every change, deletes the comments, strips the personal information (Document Inspector), sets the title, exports the PDF and checks the 12-page body.
