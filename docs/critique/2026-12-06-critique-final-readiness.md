# Critique: final readiness of the practicum paper before submission (2026-12-06)

**Reviewer:** independent-critic. I read the paper fresh, as a skeptical IEEE-style referee and as an academic grader. I used earlier critiques only to check which items are still open.

**Reviewed:**
- The accepted view of `docs/research/ieee/main.docx`, as numbered paragraphs (`[Pn]`), from the session scratchpad copy `final/paper_text.txt`.
- The raw package of the same `main.docx` copy: `word/document.xml`, `comments.xml`, `commentsExtended.xml`, `people.xml`, `docProps/`.
- The committed version `git show HEAD:docs/research/ieee/main.docx` (HEAD `ba13fe8`), for comparison.
- `docs/context/` (STATE, DECISIONS, OPEN_QUESTIONS, SOURCES and the latest handoffs).
- `results/2026-12-05-behavior-recode-11cards/`, `results/2026-12-06-holm-set-v2/` and `results/2026-12-06-azure-lab-*`.

**Read-only:** I changed nothing in the paper, code, data, results, spec or decision statuses.

**How I produced the numbers:**
- My own script, `fc/scripts/recount.py` in the session scratchpad (not kept in the repository), run with `python3 -I`. It independently re-implements v3, the equal-weight average, privilege only and worst case; it does not import the reference. It reads:
  - `docs/nhi-v3-reference/data/scenarios_v3_signals_v2.json`, Arm 2 (SHA-256 `217903af…bcd6a`, which equals `run.json`);
  - `results/2026-12-05-behavior-recode-11cards/unanchored-expert-agreement/output/card_by_card_consensus_and_models.csv`.
- I recount QWK with my own quadratic-weighted kappa.
- The Holm results and sensitivities are read directly from `results/2026-12-06-holm-set-v2/output/*.csv` and `local-review/…LOCAL_ONLY.csv`.
- Word counts come from the numbered paragraphs. Page layout comes from the `<w:lastRenderedPageBreak/>` markers of the last Word save.
- Revision and comment counts come from `document.xml` and `commentsExtended.xml`.

**Tags:** [evidence-backed] means a figure I computed or read from repository files, quoted here. [opinion] means a reviewer's judgement that the data cannot settle.

All recomputed figures are **verification** of the implementation on the development cards S01–S30. None of them is validation.

---

## 0. Verdict and score

**Overall readiness now: 58%. After the blocking fixes: about 77%. With the top five non-blocking improvements as well: about 85%.**

**Overall judgement [opinion]:**
- The science is careful for a practicum. Every headline number I recomputed matches the result files. The limits are stated, and "validation" is not claimed.
- What stops submission today is not the analysis but three other things:
  - two disclosures that were in the committed version are missing from the working copy (B1);
  - the file is not clean (B2);
  - the governance and reproducibility loose ends (B3, B5).
- As an IEEE referee I would rate it *major revision*: the method contribution is sound, the evaluation is weak by design, and some headline findings follow from the design.
- As a grader of a practicum paper I would put it in the B+/A− band once the blocking items are fixed.

### Scoring rubric (stated before scoring)

| Component | Weight | What it covers | Now | After blocking fixes |
|---|---|---|---|---|
| Content and science | 50% | RQs well posed and answered; methods fit the RQs; claims in proportion to the evidence; statistics; threats to validity named; numbers consistent | 68 | 72 |
| Presentation | 25% | Structure, RQ order, terms defined before use, consistent names, abstract, length, grammar | 64 | 70 |
| Compliance, format and integrity | 25% | Clean file (no tracked changes or comments), references in IEEE format, cross-references, required disclosures, reproducibility claims true, independence | 30 | 92 |
| **Weighted total** | | | **58** | **77** |

The 85% figure assumes the five improvements in section 3, which would raise science to about 80 and presentation to about 78.

---

## 1. Summary table (ranked by impact on the paper)

| # | Item | Where | Class | Tag |
|---|---|---|---|---|
| B1 | Two disclosures in the committed paper are gone from the working copy, with no ruling recorded: (a) the raters share the author's employer; (b) "Coding after results": the inputs were recoded after results existed (and after the expert ratings were read), with an AI coding agent, neither blind | IV-C P302, VIII P651–P659 | **Blocking (integrity)** | evidence-backed |
| B2 | The file is not clean: 174 tracked insertions, 167 deletions and 108 comments (62 not marked done). `people.xml` holds a corporate (employer-domain) directory account ID. The `docProps` title still reads "…Seven Risk Models" | whole file | **Blocking (compliance, independence hygiene)** | evidence-backed |
| B3 | The paper rests on decisions that are not settled. P-092 (Holm set, v1 removal, lab intent scoring, IV-E removal) is still Proposed. Q163 (NHIMG intent codes, marked "Yes, blocking for the Table XV NHIMG Predicted cell") is OPEN. Table XV's "Predicted" row mixes pre-export predictions with post-export scores, against P-092 ruling (3) | P556, Table XV P626–P633, P306 | **Blocking (governance, disclosure)** | evidence-backed |
| B4 | References are not in IEEE form: 11 online sources have no access date, [1] puts it in the wrong place, [10] and [26] have no year, [29] is cited before [28], and quote styles are mixed | P674–P705, P303 | **Blocking (format)** | evidence-backed |
| B5 | The reproducibility claim is not yet true. P670 says "every run record [is] in the project repository", but the primary Holm run and the lab runs are untracked; the final run's `run.json` says "NOT committed … no SHA"; two Table XX rows come from a git-ignored LOCAL_ONLY file; Appendix A-A ends in a colon with an empty paragraph and pins no commit or tag | P670, P708–P709, Table XX | **Blocking (reproducibility)** | evidence-backed |
| B6 | Length: the abstract is 345 words (IEEE norm 150–250). The body (I–X) is 10,597 words plus 15 tables, and the last Word layout ends the Conclusion on page 12. The body is at the limit, so it must be confirmed in the final PDF after the changes are accepted | P5; P7–P668 | **Blocking until checked** | evidence-backed |
| 1 | The RQ1 headline ("direction, not rate") is a property of the shared policy, not an empirical finding; the abstract and conclusion still lead with it | P5, P404, P668 | Science | evidence-backed + opinion |
| 2 | RQ3's only rejections are against models that cannot reach the consensus range by construction. The experts also rated an earlier card text (facts differ on 14 of 30); this is not disclosed, by researcher ruling | P559, P668; Q151 | Science / integrity | evidence-backed + opinion |
| 3 | v3's distinctive rules are named nowhere as uncalibrated design assumptions, though V-G points at the matrix | III-C, P564, P757 | Science | evidence-backed + opinion |
| 4 | The RQ2 and abstract sufficiency claims are scoped only implicitly to resolved cards. The 70% is a post hoc denominator effect (7/12 → 7/10) | P5, P461, P639 | Science | evidence-backed |
| 5 | Number mismatches in the abstract (blur range 9–31% vs Table IX 8–31%; "softened … into investigate"; "for every model") | P5 | Consistency | evidence-backed |
| 6 | Structure: RQs are answered out of order; I-F omits the related work and Appendix B; the breach tag and "not enough information" flags are not defined in Methods; v1 appears in Table XVIII as well as B-D | P24, P308, P560, Table XVIII | Presentation | evidence-backed / opinion |
| 7 | No ethics or consent sentence for the raters (Q161), and "personal Azure lab tenant" for an employer-paid subscription (Q162) | IV-C, P306 | Integrity (researcher decision) | opinion |
| 8 | The V-E title and the VII advice rest on a shift test that departed from its plan, with no reason given | P501–P503, P648 | Science | evidence-backed + opinion |

---

## 2. Blocking issues

### B1. Two required disclosures were removed (integrity) [evidence-backed]

**Evidence.** I compared the committed file (`git show HEAD:docs/research/ieee/main.docx`, with deleted runs stripped) with the working copy.

- HEAD, IV-C: "Both experts share the author's **employer** and had seen draft values aligned with v3 in an earlier round (below)." Working copy P303 now ends: "Both experts had seen draft values aligned with model v3 in an earlier round (below)."
- HEAD, VIII: "Two raters, who share the author's employer and had earlier seen drafts aligned with v3; …". Working copy P654: "Two raters, who had earlier seen drafts aligned with model v3; …".
- HEAD, VIII had a paragraph, **"Coding after results.** The inputs were recoded after results existed, by the researcher with an AI coding agent, neither of them blind, and the NHIMG-based codes are an AI first pass that the researcher reviewed without changing any code. No blind second coder has measured how ambiguous the coding is." It is absent from the working copy's VIII (P651–P659).
- Neither removal is a tracked deletion: `grep employer` and `grep "Coding after"` find nothing in the working copy's `w:delText`. So the removal will not be visible to a reader of the tracked changes.
- No ruling authorises either removal:
  - `DECISIONS.md` P-035 (cont.) says "shared employer to be reported as a limitation".
  - The only nearby non-disclosure rulings are Q151 (card text), Q153 (the four IV-F items) and P-092 (4) (the structure check and IV-E). None covers the employer or "coding after results".

**What the removed paragraph protected [evidence-backed]** (`results/2026-12-05-behavior-recode-11cards/paper_numbers_before_after.csv`; professor-review critique item 3):
- The 2026-12-05 recode (66 behavior cells on 11 cards) was ruled after the expert ratings had been read.
- It raised the abstract's exact-category share from 58% (7/12) to 70% (7/10) through the denominator alone.
- It moved the v3 upper-end QWK 0.46 → 0.49 and consensus-in-range 26 → 28, both toward the experts.
- It cut the worst-case missing-fact rate from 33% to 23%, which is now the lower end of the abstract's "23% to 34%".
- P302 still says "The analysis plan was fixed and committed before any rating was read", which a reader will take to cover the inputs too.

**Against [evidence-backed].**
- The confirmatory figures did not move: v3 lowest-level QWK 0.43, and the Holm tests.
- P22 and P653 say that a single researcher coded everything, and the AI acknowledgement says AI agents "proposed model and analysis rules".
- P258 and Table XVIII still say that the NHIMG codes are an AI first pass.

**Why it blocks [opinion].** A shared employer between the author and the only external reference, and inputs recoded after the reference was seen, are the two facts a referee most needs to weigh RQ3. Removing them after they were disclosed is the kind of change an integrity review treats as concealment, whatever the intent. This alone could fail the paper if it were found.

**Fix (text only).**
- Restore both HEAD sentences. In VIII, add the direction sentence already proposed in P-090(c), or replace "70%" with "7 of the 10" in the abstract.
- If the researcher removed them deliberately, record the ruling in `DECISIONS.md` with its reason. My recommendation stands against it.

**Test that settles it.** `grep -c employer` on the accepted text of the final file is at least 1, and VIII contains a sentence on recoding after results.

### B2. The file is not clean [evidence-backed]

- `word/document.xml` holds 174 `<w:ins>` and 167 `<w:del>`, all authored "Claude". There are 108 comment ranges; `commentsExtended.xml` marks 62 not done and 46 done.
- The comments contain working notes, for example comment 384: "two experts from the author's employer …". Submitting with them would expose process notes.
- `word/people.xml` holds a presenceInfo entry with a corporate directory user ID at an employer email domain. This conflicts with the public-repository hygiene rule and the independence rule. I do not quote the value here, because this file is in a public repository.
- `docProps/core.xml` and `app.xml` give the title as "…An Exploratory Comparison of Seven Risk Models", while the body title (P1) says "…of Identity Risk Models".
- The untracked `~$main.docx`, `~$in copy.docx` and `main copy*.docx` files in `docs/research/ieee/` must not be committed.

**Fix.**
- After B1 and B3, accept or reject every revision and delete every comment.
- Remove personal information on save (Word: *File → Info → Inspect Document*). Then confirm that `people.xml` is absent or holds no corporate ID, and set the document title.
- **Test:** the counts of `w:ins`, `w:del` and `commentRangeStart` are 0; `people.xml` has no `@` address.

### B3. The paper depends on undecided items [evidence-backed]

- **P-092 is Proposed.** The paper applies all four of its rulings:
  - the Holm set with v2 instead of v1 (P556; the `confirmatory_C2_holm_set_v2_primary.csv` label reads "POST HOC comparison set (researcher decision 2026-12-06)");
  - v1 in the appendix;
  - the NHIMG and v2 intent-card scoring;
  - IV-E removed.

  Only the researcher can mark it Accepted.
- **Q163 is OPEN, marked "Yes, for the Table XV NHIMG Predicted cell".** Every row of `results/2026-12-06-azure-lab-nhimg-intent/scoring/nhimg_predictions_intent.csv` is labelled "coded after the export, AI first pass; not a pre-export prediction; codes pending researcher review (Q163)".
- **The Table XV "Predicted" row (P626–P632) and P306 ("as a prediction of its lab result")** present the NHIMG cells ("HIGH, INV*") and the v2 cell (HIGH) as predictions. P-092 ruling (3) requires both to be "marked in the paper as scored after the export". P659 says only "two models were added with a new signal mapping", without naming them.

**Fix.**
- The researcher accepts (or amends) P-092 and answers Q163.
- Mark the NHIMG and v2 cells of the Predicted row "scored after export" (for example with a dagger and a note), and change P306 to "v3, equal-weight, privilege only and worst case were predicted before the export; the NHIMG-based model and model v2 were scored on the same intent cards after it".

### B4. References are not in IEEE form [evidence-backed]

- **Access dates.** Eleven online sources have no "Accessed:" date: [2], [3], [4], [5], [6], [10], [12], [13], [14], [19] and [26]. [1] places it after the URL ("…report Accessed: Nov. 29, 2026."). IEEE form is "…, 2026. Accessed: Nov. 29, 2026. [Online]. Available: URL". This is the comment 87 placeholder, still open.
- **Missing year.** [26] has none, and [10] gives a content version but no year.
- **Citation order.** P303 cites [29] (Krippendorff) before [28] (Cohen), so the list is not in order of first citation. Either swap the two entries or cite QWK [28] first, for example in Table I's QWK row (P61).
- **Quote marks.** [1], [6], [10] and [26] use curly quotes; the others use straight quotes.
- **Checked and correct** (all citations): [1] through [32] are each cited at least once, and every number cited is in the list.
- **Verified today against the live pages:**
  - [1]: "2,930 global cybersecurity leaders surveyed"; "Machine identities outnumber humans 109:1".
  - [6]: T. Cox, 1 Oct. 2026, "identities, exposed systems, and trusted access continue to feature prominently". P9's "prime feature" is a fair paraphrase.
  - [14]: "Updated 24 October 2026", editorial direction L. Choda, "Score unknown as at least Medium likelihood", "generated using AI tools".
- **Not verified:** that ATT&CK "content v20.1" exists as cited in [10]. Please confirm it on the ATT&CK site.

### B5. The reproducibility statements are not yet true [evidence-backed]

- **P670:** "all code and every run record are in the project repository". But `git status` shows these as untracked:
  - `results/2026-12-06-holm-set-v2/` (the primary Holm test behind Table XIII and P559);
  - `results/2026-12-06-azure-lab-v2-replays/`, `…-v2-shared-policy/` and `…-nhimg-intent/` (Table XV and P636);
  - `results/scripts/`.
- **Stale run records.** `results/2026-12-05-behavior-recode-11cards/run.json` `code_commit` still reads "Working tree DIRTY. NOT committed …; no SHA for the code exists yet" (professor-review item 10, still open). `2026-12-06-azure-lab-v2-shared-policy/run.json` records `working_tree_dirty: true`.
- **Ignored inputs.** Table XX rows "2+ levels apart left out" and "Not enough information cards left out" come from `results/2026-12-06-holm-set-v2/local-review/sensitivity_drop_2plus_and_flag_LOCAL_ONLY.csv`, which `.gitignore:66` excludes. The values match: v3 0.43 and 0.49; worst case 0.48 and 0.66; +0.17 with p 0.0834; +0.19 with p 0.1140. The paper's "reported as aggregates only" covers this if it is intended, but then P670 should say so.
- **Appendix A-A (P708–P709)** ends "…and the decision records:" followed by an empty paragraph. A list was dropped. The repository is given only in the heading, without "https://" and without a commit, tag or release. The old run/commit table (former Table XVI) is gone, so nothing in the paper pins the code version.
- **Fix:**
  - commit the runs, and update `run.json` to the committing SHA;
  - finish A-A with the list and a tag (for example `v1.0-submission`) or a commit hash;
  - in P670, say that two sensitivity rows rest on rater-level data that is not shared.

### B6. Length [evidence-backed; final check needed]

- **Abstract.** It is 345 words, above the 150–250 IEEE norm and longer than at the last review (338).
- **Body.** Sections I–X (P7–P668) hold 10,597 words, plus the availability and AI statements (170 words), references (780), Appendix A (2,144) and Appendix B (776). `app.xml` reports 17 pages. The last-rendered page breaks put Section VI at the top of page 11, the end of VIII on page 12, and reference [13] at the top of page 13. So the body ends on page 12, at the limit.
- **Caveat.** This layout may include tracked markup. **Test:** accept all changes, export to PDF, and check that the Conclusion ends on or before page 12.

---

## 3. Scientific soundness

### 3.1 Headline numbers: all recomputed, four abstract mismatches

**Recomputed with my own implementation; all match [evidence-backed]:**
- **Table IV:** A 298, S 100, M 93, S0 12, R 4, NA 3; 3 cards with no M or R cell. D4.3 is missing on 17 cards, which matches P142.
- **V-A:**
  - v3 resolves 10 cards, with decisions MON 1, INV 13, HIGH 12, CRIT 4. Its 20 flagged cards and ranges match Table XXI exactly, 7 of them at HIGH.
  - Equal-weight resolves 11, and its lowest level is never above Low (max 1).
  - Privilege only resolves 12.
  - Worst case is HIGH or above on 28/30 (Table XVIII).
- **Table IX, missing:**
  - v3 32/112 (3, 29);
  - equal-weight 29/112 (29, 0);
  - privilege only 11/32 (6, 5);
  - worst case 26/112 (26, 0).
- **Table IX, blurred:** v3 24/112 (1, 23); equal-weight 10/112; privilege only 10/32; worst case **9/112 = 8%**.
- **Table X:** v3 HIGH→INV 18, CRIT→HIGH 9, MON→INV 3, CRIT→INV 2. The equal-weight, privilege-only and worst-case rows match too.
- **Table XII:**
  - v3 41/298 (14%), 33 (11%) and 12 (4%);
  - equal-weight 69 (23%), 26 (9%) and 26 (9%);
  - privilege only 8, 8 and 3 of 27;
  - worst case 41 (14%) with 41 decisions changed.
- **All assumed-normal facts missing at once (P499):** v3 1/30, equal-weight 11/30.
- **Two extremes:** v3 9, equal-weight 28, privilege only 13, worst case 9.
- **Table XIII:**
  - QWK v3 0.429, NHIMG 0.257, equal-weight 0.039, privilege only 0.182, worst case 0.486;
  - below/above: v3 18/0, NHIMG 23/1, equal-weight 30/0, privilege only 26/2, worst case 2/14;
  - consensus inside v3's range on 28/30;
  - consensus High or Very high on 26/30 (High 16, Very high 10, Moderate 3, Low 1);
  - S17 consensus Very high (P255).
- **Holm (from the saved CSV):**
  - NHIMG +0.17 [0.02, 0.34], raw p 0.0228, Holm 0.0684;
  - equal-weight and privilege only below 0.0001;
  - worst case −0.06, Holm 1.00; v2 −0.03, Holm 1.00.
- **Table XX:** every cell matches `sensitivities_holm_set_v2.csv` and the LOCAL_ONLY file. The worst-case and v2 Holm p values range from 0.21 to 1.00, as P1066 says.
- **Matrix note (P757):** checked cell by cell against NIST SP 800-30 Table I-2. v3 raises 11 cells (1, 1, 2, 3 and 4 by likelihood row), 7 of them in the High and Very high rows, and lowers none.
- **Arithmetic in the text:**
  - S17 equal-weight: 133.3/6 = 22.2 gives Low, and the high pass gives 50, Moderate.
  - S17 NHIMG: 3.25 and 7.75.
  - Table XI totals and P460's 55/175, 22/76 and 25/63.
  - Table XIV causes add up to 42; 20 + 23 + 42 = 85.

**Mismatches and over-statements in the abstract [evidence-backed]:**

| # | Abstract (P5) | Result files | Fix |
|---|---|---|---|
| M1 | "one blurred fact in 9% to 31%" | Table IX blurred row is 8% (worst case, 9/112) to 31% | "8% to 31%", or "9% to 31% (worst case, which reads only the upper value, 8%)" |
| M2 | "model v3 softened urgent decisions into 'investigate' and never went lower" | 20 of v3's 29 downward moves end at INVESTIGATE; 9 are CRITICAL→HIGH | "softened urgent decisions, to HIGH or INVESTIGATE, and never below INVESTIGATE" |
| M3 | "for every model, a few facts stated on a card were enough to guarantee at least the risk level …" | Holds only on each model's resolved cards (v3 10, equal-weight 11, privilege only 12, NHIMG 3, v2 8). For worst case it is 0 facts on all 30 (trivial), and for equal-weight 0 facts on 2 (table-checks critique, section 2) | "on the cards each model resolves" |
| M4 | "on 70% of the scenarios it resolves" | 7/10. Before the post hoc recode it was 7/12 = 58% (`paper_numbers_before_after.csv`) | "on 7 of the 10 scenarios it resolves", plus the B1 disclosure |

Minor wording [evidence-backed]: P460 says the other models "changed most often on consequence signals". That is true by count. By rate, exposure is higher for equal-weight (D5 8/19 = 42% vs D6 25/80 = 31%) and for v2 (3/8 vs 19/59). Say "most often by count".

### 3.2 Proportionality of claims

- **No validation claim [evidence-backed].** "Validation" appears only negated or as future work (P5, P22, P637, P663). "Verified facts" (P299, P461, P639, P648, P668) means facts confirmed about an identity, not implementation agreement. That is acceptable, but a one-word gloss in Table I would avoid a clash with the project's "verification" term [opinion].
- **RQ1 (item 1) [evidence-backed + opinion].**
  - My recount confirms the start-position rule. Every v3 change goes toward INVESTIGATE, or CRIT→HIGH. Equal-weight and worst case move only up. The NHIMG-based model's 3 INV→HIGH moves are the one partial exception.
  - P404 already says "this follows from the design", but the abstract ("The models differed mainly in which way the decision moved") and X still present it as the main finding. P-090(a) is still Proposed and not applied to the abstract or conclusion.
- **RQ3 (item 2) [evidence-backed + opinion].**
  - The only rejected comparisons are against the equal-weight average (lowest level never above Low, below the consensus on 30/30) and privilege only (below on 26/30). With the consensus at High or Very high on 26/30, these rejections were close to certain before the data.
  - The conclusion (P668) still says "Tentatively, it agreed better than the equal-weight average and privilege only". The III-E sentence of P-090(b) was not added.
  - P640's "the equal-weight average never did [reach an urgent decision]" is a partial fix.
  - Separately, the experts rated the earlier scenario text. DECISIONS 2026-11-26 records that facts differ on 14 of 30 cards; on the 16 like-for-like cards, v3 minus NHIMG is +0.05 [−0.14, 0.26] (Q151). The researcher ruled not to disclose this (DECISIONS 2026-11-28). I do not reopen the ruling.
  - I record that it is a construct-validity threat to the only external reference. The ruling also requires that "the paper must not state or imply that the experts and the models saw the same card text". RQ3 (P18, "experts' ratings of the same scenarios") is closest to implying it. "of these scenarios" would be safer.
- **Design assumptions (item 3) [evidence-backed + opinion].**
  - P564: 6 of the 8 v2/v3 differences come from the low-impact matrix cells.
  - P757 shows 11 raised cells with no stated reason.
  - The damage floor, the least-privilege cap of 75 (reason given in the P954 note), behavior raised one step at 50+, and the 25-point bands are nowhere called uncalibrated design assumptions in III-C.
  - P66 says this only for the signal mapping. P-091 (the switch table) is Proposed. A referee will ask for this first.
- **RQ2 (item 4) [evidence-backed].** P461 and P656 scope the result to the resolved cards. The abstract (M3, M4) and P639 ("on every resolved card") are accurate but say nothing about the 20 flagged cards, which are the study's subject.
- **V-E (item 8) [evidence-backed + opinion].**
  - +0.24 [0.03, 0.45] at 2,000 resamples, for one of six models, with the planned threshold, Holm correction and policy-free check "not applied" and no reason given (P502).
  - The section title asserts the result. VII (P648) turns it into advice; "(exploratory)" at P503 is the only hedge.
  - Retitle it as a question, and give the reason for the departure.
- **Expert reliability [evidence-backed + opinion].** Alpha is 0.68 [0.35, 0.89]. The lower bound is far below the 0.667 gate, so "just above the gate" (P557) is true of the point estimate only. "Tentative" is the right word; "every comparison is tentative" could add "and the gate is not met with confidence".

### 3.3 Statistics

[evidence-backed] The card-cluster percentile bootstrap (10,000 resamples) and the minimum of 8 cards for an interval are stated (P272) and applied: NHIMG shows counts only. The Holm adjustment is computed across the five comparisons (I checked the CSV).

[opinion] Three points a statistician would raise:
1. QWK on the lowest level penalises ranges. P642 concedes this. The secondary upper-end QWK (v3 0.49) is in the result files but not in the paper, though it would show the bias directly.
2. The paired-bootstrap p-values on 30 cards with a 26/30 ceiling are unstable. The NHIMG p of 0.068 sits next to a raw p of 0.023. The paper handles this correctly by not claiming the difference.
3. Table XX's caption says "Pre-specified sensitivity checks", but the Holm set inside it is post hoc. Say "pre-specified checks, with the post hoc comparison set".

---

## 4. Clarity and structure

- **RQ order [evidence-backed].** P308 maps V-A, V-B, V-D and V-E to RQ1, V-C to RQ2, and V-F and V-G to RQ3. So RQ1 resumes after RQ2, and VI answers RQ1 and RQ2 together. [opinion] Move V-C after V-E, or say in P308 why the order is kept.
- **RQ1's AI-agent clause [opinion].** RQ1 asks about "NHIs and AI-agent identities", but nothing is reported for AI agents (P650 concedes this). Either drop the clause from RQ1 or answer it explicitly in VI ("not tested").
- **I-F roadmap (P24) [evidence-backed].** It does not mention the related-work parts of II (identity and access risk, sensitivity analysis, bounds) or Appendix B. Appendices A-B, A-C, B-A and B-B are never cited by letter. A-C (the remaining coding-rule clauses) should be cited from III-B, and B-B from P635.
- **Terms not defined in Methods [evidence-backed].**
  - "Breach-like scenarios", "22 scenarios that share a pattern with a reported kind of breach" (P560): the tagging rule is not described in IV.
  - The experts' "not enough information" flag (Table XX) is not described in IV-C.
  - "Resolves" is used in the abstract before it is defined (Table I).
- **Model names [evidence-backed].**
  - The names are consistent in the body: v3, v2, NHIMG-based, equal-weight average, privilege only, worst case.
  - The abstract uses "one based on a practitioner guide".
  - Table XV uses "NHIMG", "EW", "PO" and "WC". These are defined in the note, which is fine.
  - v1 is mentioned in III-E (P263, allowed by P-092 ruling 1) and has a full row in Table XVIII (Appendix A-E, with QWK 0.05) as well as Table XXII (B-D). The ruling says "reports its figures in an appendix table" (singular). Drop the Table XVIII row, or point it to B-D only.
- **Grammar [evidence-backed].**
  - P5: "lack of a standard identity risk scoring model doesn't help either" (a contraction and an informal register).
  - P9: "As per 2026 survey conducted by Palo Alto Networks across 2,930 security leaders" (should be "A 2026 survey of 2,930 security leaders by Palo Alto Networks found…"); "From the exploit spectrum".
  - P15: "The paper tries to cover the following research questions" (should be "The paper addresses three research questions").

---

## 5. Integrity and disclosure

| Point | Status | Tag |
|---|---|---|
| AI-use acknowledgement (P672) | Present and substantive. It names Claude Code, says that AI drafted most of the text, and gives the author's responsibility. Since the last review it has lost the dates (P-081(c), accepted: "October to December 2026"). Restore them | evidence-backed |
| Independence of the expert reference | Shared employer now undisclosed (B1). Earlier anchored round disclosed (P304, P654). Card-text difference undisclosed by ruling (Q151) | evidence-backed |
| Deviations from the pre-registered plan | Disclosed: the Holm set (P556), the V-E safeguards (P502), the post hoc two extremes and v2 runs (P271, P314, P499), and the lab rules set after the export (P659). Not disclosed: recoding after results (B1); the NHIMG and v2 intent cards scored after the export (B3); the 2026-11-25 structure check of the rating files (P-092 (4), researcher's choice). [opinion] P302's "before any rating was read" is defensible only as "before any rating value was read" (DECISIONS 2026-11-26: counts and text lengths only). Use that wording | evidence-backed + opinion |
| Employer or internal content in the paper text | None found: no tenant or subscription IDs, GUIDs, internal product names or report numbers (grep of the accepted text). The file metadata does hold a corporate account ID (B2) | evidence-backed |
| Lab tenant "personal" (P306) | The subscription is employer-paid (DECISIONS 2026-11-14), and the researcher ruled out a funding statement (2026-11-27). Q162 is open. [opinion] "the author's own lab tenant" is accurate and costs nothing | opinion |
| Human-participants statement | None (Q161 open; researcher ruling 2026-11-28 "say nothing"). [opinion] A university grader will look for one sentence | opinion |

---

## 6. Status of earlier critique items

**Professor review (2026-12-06):**

| Item | Status | Evidence |
|---|---|---|
| 1 RQ1 deductive | Partly resolved | P404 states it is by design; the abstract and X still lead with it |
| 2 RQ3 comparators | Partly resolved | P640 sentence added; the III-E and X sentences are not |
| 3 Direction of the post hoc recode | **Regressed** | the whole "Coding after results" paragraph was removed (B1) |
| 4 Design rules untested | Open | no III-C sentence; P-091 Proposed |
| 5 RQ2 scope | Partly resolved | P461 and P656 scope it; the abstract does not (M3) |
| 6 V-E departure | Open | no reason given; title unchanged |
| 7 Ethics and "personal" | Open | Q161, Q162 |
| 8 Rubin (1976) | Open | not cited |
| 9 Length and presentation | Partly resolved | "WE" headings, the policy contradictions and IV-D's "(Section VIII)" are fixed; the abstract is longer (345); the P9 grammar remains |
| 10 Stale `run.json` | Open | still "NOT committed" |

**Table checks (2026-12-06):**

| Item | Status |
|---|---|
| 1 (S29 floor wording) | Resolved (P461) |
| 2 (worst-case blurred 8%) | Resolved (Table IX) |
| 3 (caption n) | Resolved (P314) |
| 7 ("credential-security signals (D1)") | Resolved (P460) |

**Comment 87 (access dates):** Open (B4).

**Self-critique.** In the professor review I listed "the shared employer" as disclosed. That was true of the file I reviewed then, and it is no longer true. I had not set up a check that would catch a later untracked removal. From now on I diff the accepted text against HEAD for the disclosure sentences.

---

## 7. Top five non-blocking improvements (ranked)

1. **Reframe RQ1 in the abstract and conclusion (P-090a).** Lead with what the design does not fix: averaging models cannot reach an urgent decision on these cards, and v3 starts 16 of 30 cards at HIGH or above. Present "direction, not rate" as a property of the shared policy.
2. **Tighten RQ3.**
   - Add the P-090(b) sentence in III-E and X ("the rejections show that averaging fails on these cards, not that v3 is right").
   - Keep "not shown better than NHIMG, worst case or v2".
   - Report the upper-end QWK beside the lowest-level QWK.
   - Revisit Q151 and Q161 with the researcher.
3. **Name v3's design assumptions in III-C:** the 11 raised cells, the damage floor, the least-privilege cap of 75, behavior +1 at 50, and the 25-point bands. Better still, run the P-091 switch table (a new run; the researcher decides).
4. **Scope and de-escalate.**
   - Abstract: "on the cards each model resolves" and "7 of 10".
   - Retitle V-E as a question and give the reason for the plan departure.
   - In VII, say "in model v3, by its max rule".
5. **Copy-edit to IEEE norms.**
   - Abstract to 250 words or fewer.
   - Fix the P5, P9 and P15 grammar.
   - Extend I-F to cover II's related work and Appendix B.
   - Define the breach tag and the "not enough information" flag in IV-C.
   - Cite A-C and B-B.
   - Remove v1 from Table XVIII.
   - Restore the AI-use dates.
   - Add Rubin (1976) in II "What this paper adds".

---

## 8. Proposals and questions added

- **P-093** (Proposed; from this critique B1): restore the shared-employer disclosure in IV-C and VIII and the "Coding after results" limitation (with the direction of the 2026-12-05 recode). Otherwise the researcher records a ruling with its reason.
- **P-094** (Proposed; from this critique B3): mark the NHIMG and v2 cells of Table XV's Predicted row as scored after the export, and reword P306, as P-092 ruling (3) requires.
- **Q164:** were the two disclosures (employer; coding after results) removed by the researcher deliberately? If so, under what ruling? Blocking.

No new source was used. [1], [6] and [14] were re-read on 2026-12-06 and agree with their existing `SOURCES.md` rows.
