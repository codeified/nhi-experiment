# Critique: the 33-slide practicum presentation (2026-11-15)

_Independent critic. Reviewed the read-only deck copy (`deck.json` order, 33 slides, visible text and speaker notes).
This file contains model output and expert-agreement figures. Do not show it to the blind second coder (P-066).
No participant is named. I edited nothing except this file, one critic line in `STATE.md`, two rows in
`DECISIONS.md`, two rows in `OPEN_QUESTIONS.md` and a handoff note._

Model names follow the deck: **v1** = weighted scorecard (`v2` in code and files); **v2** = Report 5 model (reference
column); v3; guide-based; equal-weight average (`weighted-average` in files); privilege only (B1); worst case (B3).

## 0. Method (reproducible)
All scripts were run with `python3 -I`, standard library only. They are in the session scratch area, outside the
repository (`.../scratchpad/crit-deck/`):
- `extract.py`: slide text and notes in deck order.
- `pb.py <report5_rows.csv>`: point-baseline split per model, arm and condition. Only rows with status T count. A row
  is "point" when `baseLow == baseHigh`. It was run on the primary folder and on the S29-gap folder.
- `ex.py <arm> <v3_baseline.csv>`: per-card v3 against the expert consensus. It reads the expert CSV in place
  (SHA-256 `22ce3f2a9d9b5e6a...`, unchanged). Only submitted rows are used, the researcher's rows are excluded, and
  skips are dropped. Consensus = ceil(mean) per end and for the decision, as in `analysis_v3.py`. The researcher
  string is read in memory from the earlier script and never printed. No name is printed or written.
- Inline checks of: `v3_influence_signals.csv`, the v3 MSE files, coverage `perturbation_summary.csv` (F3a, F3b) and
  `perturbation_runs.csv` (v3 F1 down-moves), the swap run-1 rows against the v2 baselines, swap reach from the
  data files, `model_reach.csv`, `model_vs_expert_consensus.csv` (converted to x/29), and the part-score "kept"
  flags.

## 1. The two main-session number sets, verified

### 1.1 Degraded point-baseline split (eval-all) [evidence-backed, `pb.py`]
Arm 1, all 30 cards, recoded inputs, T rows whose baseline is a single level:

| Model | Missing (slide) | Missing (mine) | Degraded (slide) | Degraded (mine) |
|---|---|---|---|---|
| v3 | 48/67 | 48/67 | 28/67 | **28/67** |
| guide-based (own codes) | 6/14 | 6/14 | 2/13 | **2/13** |
| v1 | 42/68 | 42/68 | 14/68 | **14/68** |
| equal-weight average | 24/77 | 24/77 | 7/77 | **7/77** |
| privilege only | 28/31 | 28/31 | 26/31 | **26/31** |

**Verdict: all correct.** The percentages round correctly. The rows on range baselines are all sensitive by
construction (v3 45/45, v1 44/44, equal-weight 35/35, privilege 1/1, guide-based 92/92 and 96/96). With S29 as a gap
card: v3 45/63 and 27/63; v1 38/64 and 14/64; equal-weight 20/73 and 7/73; privilege 26/29 and 24/29; guide-based
unchanged.

### 1.2 Per-card v3 against the experts (v3-vs-experts) [evidence-backed, `ex.py arm2`]
29 cards; S24 is out because one of the two experts skipped it (one qualifying rating; `analysis_stdout.txt` line 1).

| Claim on the slide | Mine | Verdict |
|---|---|---|
| Six differing cards S04, S05, S21, S01, S26, S28 | Differ on lowest level, decision or range/gap: S01, S04, S05, S15, S21, S26, S28 (7) | Six shown; **S15 also differs** (lowest level Very low against Low). The note admits this, but "On the other 23 ... all match" is **wrong: 22** |
| Lowest level 25/29 | 25 (S04, S05, S15, S21 differ) | Correct |
| Decision 25/29 | 25 (S01, S04, S05, S21 differ) | Correct |
| Lowest level **and** decision | **24/29** | "Same answer on 25 of 29 cards" is loose: the two 25s are different card sets |
| Range vs gap 25/29 (15 both, 10 neither) | 25 = 15 + 10, with v3 only on S01, S04, S28 and experts only on S26 | Correct under the **sensitivity rule** ("either expert gave a range"). Under the **primary rule** ("both experts gave a range") it is 24/29 (14 + 10), which is the critic-checked 83%. The slide does not say which rule it uses |
| Upper end (not on the slide) | 22/29 | Fine |
| Consensus lowest end: Low 10, Moderate 4, High 11, Very high 4 | Same | Correct (not found on any slide in this copy) |
| Consensus upper end: Low 2, High 10, Very high 17 | Same | Correct (not found on any slide in this copy) |
| Arm 1 | lowest 25, decision 26, range/gap 26 | S01 matches in Arm 1, as the note says |
| S29 as a gap card (Arm 2) | lowest 25, decision **24**, range/gap **24**, upper **21** | The decision and gap figures depend on S29 |

**New fact that changes the narrative [evidence-backed].** I checked the part-score "kept" flags (names are not read
out):
- On **S01, S05, S21, S26 and S28, both experts kept every displayed draft value.** These five differences involve
  no expert judgement. They are differences between the tool's derivation from the displayed drafts and v3 on the
  current inputs.
- S04 is the only shown card with an expert edit. The experts **split**: one gave Moderate and Investigate (the same
  as v3), the other High and High. The consensus is High only because ties round up.
- S15 (not shown) is the same kind of case: the experts split, Low–Very high against Very low–Very high, and the
  rounding gives Low.
- S05 and S21: the drafts file has damage 1 ("at least Limited"), but the tool **displayed "?"**. This is the 2 of
  90 display mismatches already recorded on 2026-11-13. From the kept "?" it derived a lowest level of Moderate. v3
  keeps the stated floor (S05 D6.1 R [25, 100]) and gives High. So these two differences come from the rating
  tool's display, not from the experts.

**Self-correction.** My 2026-11-13 claim that "risk derived from the drafts has the same low end as v3 on 30 of 30"
holds for the drafts file. It does **not** hold for what the tool showed and derived: on S05 and S21 the tool's
derived lowest level, which both experts accepted unchanged, is Moderate, not v3's High. The finding3 notes repeat
the old claim.

## 2. Ranked issues (impact on the talk's conclusions)

| # | Slide(s) | Issue | Tag | Impact |
|---|---|---|---|---|
| 1 | v3-vs-experts | The "Why they differ" column attributes judgements to the experts ("experts judged the stated facts enough", "experts left it open", "the experts' consensus starts at Moderate"). But on 5 of the 6 cards both experts kept every draft value, and S04 is a 1-1 split rounded up | evidence-backed | **High** |
| 2 | question, measures | "Pre-registered analysis plan" is false. `analysis-plan.md` line 3: "DRAFT ... Not committed or pre-registered until the researcher accepts it". Expert data were collected before any freeze. "Settings fixed before results" contradicts the disclosures slide (recode, relabelling, Report 5 protocol and Q67 all came after results) | evidence-backed | **High** |
| 3 | finding1 | Stale and the mechanism no longer holds. On the recoded inputs the v3 swap reaches **21 cells on 16 cards (Arm 1) and 38 cells on 25 cards (Arm 2)**, not "2 on 2 / 19 on 18". It still changes 0 decisions (3 of **2,876** stress rows, not 2,901). So "the swap barely reaches it" is wrong now; the absorbing rule is the Investigate floor on gap cards. "Not done yet: every assumed-normal fact to unknown" is wrong: F3b was run (v3 1 of 30, Arm 2). "No pattern classified" is stale. Saved-copy paths are pre-recode | evidence-backed | **High** |
| 4 | summary, learnings, process, conclusion | "Two or three verified facts hold most of v3's priorities" is on **13 resolved cards only** (17 of 30 are gap cards). The facts hold the decision only because the other inputs stay "assumed normal": the selectable evidence per card is 3-9 (mean 5.3), and with assumed-normal cells allowed the exact-category mean is 8.5 | evidence-backed; framing is opinion | **High** |
| 5 | models-vs-experts, finding2, finding3 | Agreement figures lack x/y and a plain reading. The 29-card base is never explained. The two different "29"s (29 expert cards, S24 out; Report 5's 29 cards, S02 out) are not distinguished | evidence-backed | Medium-High |
| 6 | learnings, conclusion, summary | "pushes v3 down to Investigate (29 down)": 20 of the 29 go to Investigate and **9 go Critical to High**. On 28 of 29 the upper level is unchanged. The direction is largely set by the shared range rule (gap → Investigate), not discovered. "v1 and the averaging models (38, 24, 35)" counts worst case as an averaging model | evidence-backed | Medium-High |
| 7 | learnings | "12 of 331" is **Arm 2**, under an "Arm 1 unless stated" note (Arm 1 is 21/348, on S29 and S01). By construction v3's lower bound cannot move under F3a, so decisions can change only on cards below Investigate. With S29 as a gap card it is 0/331 | evidence-backed | Medium |
| 8 | formulas-v2 | The visible text says "so **v2** reports a range" on the v1 slide, and the notes are headed "WHAT V2 IS". The decision cut-offs shown are v1's **native** policy; the results use the shared policy (D-a), with native D-c only in the appendix | evidence-backed | Medium |
| 9 | defensible | "the study did not test the old 0.4/0.35/0.25 formula" contradicts formulas-v2 (v1 *is* that formula, run on 30 cards). "consequence carries the largest single weight" contradicts the formulas-v2 notes (behaviour 20% > resource criticality 17.5%; consequence as a group 25%). "34% of its decisions change" means 34% of single-fact removal **tests** | evidence-backed | Medium |
| 10 | v2-vs-v3 | "Least-privilege gap becomes a top driver" conflicts with signal-story: D4.3 is fourth by count (10), evidenced on 5 of 13 cards, and with S29 as a gap card it is 7/15, below network exposure | evidence-backed | Medium |
| 11 | next-steps | "Ten **planted** identities", "in progress", "(pre-registered)". P-063 is Proposed; its minimal version has "no new plants"; nothing is frozen or committed; the tooling ran on synthetic fixtures only | evidence-backed | Medium |
| 12 | finding2, evolution notes | "v3 16 vs experts 15" sits beside a review whose drafts were v3-aligned. Consensus lowest equals v3 on 25/29 by anchoring, so the closeness is partly built in. The notes say v1's "highest reachable level stays below High": v1's upper end reaches High on 2 cards (`model_reach.csv`) | evidence-backed | Medium |
| 13 | shift | "AI makes weaknesses faster to find" is stated as fact on the slide; the notes say a source is "still to add" | evidence-backed (missing source); claim is opinion | Medium-Low |
| 14 | finding3 | "Expert A kept the draft 74/87, B 84/90" counts equality with the drafts file. Against what was **displayed**, it is 76/87 and 86/90 (S05 and S21 damage shown as "?"). "13/13 edits disagreed" is correct | evidence-backed | Low-Medium |
| 15 | signals notes, reference notes | "D5.2 anchors not yet written" is stale: Report 5 Appendix A covers D5.2 (researcher ruling, Q114). Input file named `scenarios_v3_signals.json` (old); "six incidents serve as sanity checks" (none run); "GitHub" names the advisory host, not the breached project | evidence-backed | Low |
| 16 | eval-all | Footnote "* Cards whose baseline was a single level": denominators are rows, not cards. Guide-based 6/14 is 3 cards. The Report 5 column is 29 cards on its own data. Notes say the degraded split is "not critic-checked": it is now | evidence-backed | Low |
| 17 | models, eval-all, v3-vs-experts, v2-vs-v3, signal-story | Layout: 7 data rows plus a header; eval-all has 8 columns at 24px and about 200 words; v3-vs-experts has about 200 words of sentences in table cells | opinion (no CSS in the copy) | Low-Medium |
| 18 | limits | Missing: the guide-based model runs on **first-pass AI codes, not re-coded** (Q21), and the guide-based inputs are not the signal models' inputs | evidence-backed (STATE); its weight is opinion | Medium |

## 3. Slide by slide
Each slide is checked against (a) numbers, (b) narrative, (c) fact/opinion and language, (d) over- or understatement
and S29, (e) consistency, (f) flow and value, and (g) layout. Only findings are listed. Value verdicts are [opinion].

**1 cover.** (a-e) No numbers. "six models": v2 is a seventh, reference column; say "six models plus our earlier
model as a reference" [opinion]. The date reads 14 November; check it against the talk date. (f) **Keep.**

**2 summary.**
- (a) Notes: 29 down / 9 up; 0 / 16 / 27 / 15; 13/13 and 7/13; QWK 0.94 / 0.50 / 0.49 / 0.18 / 0.15 / 0.11 all
  match [evidence-backed].
- (b, d) "Two or three verified facts hold most of v3's priorities" is overstated (item 4). Replace with: "On the 13
  cards v3 can decide, two or three verified facts keep its action, while the other inputs stay assumed normal."
- "Verify ... criticality, permissions, the least-privilege gap": criticality is influential partly by design. Mark
  it as a recommendation (opinion).
- (c) Good exploratory label. (f) **Keep.**

**3 problem.**
- (a) 82:1 is in SOURCES as an industry survey; say "about 82 to 1 (CyberArk 2025 survey)" on the slide itself, as
  the note asks.
- (c) "Old assumptions break" is opinion presented as a heading. Mark it as motivation.
- (f) **Merge** with shift into one "why now" slide [opinion]: the talk is 33 slides, and these two carry one point.

**4 shift.**
- (c) The AI-assisted discovery claim has no source (item 13). Replace with: "Attackers already favour stolen
  credentials (Verizon DBIR 2025), so teams need to find risky identities before they are used." Or add a confirmed
  source.
- (f) **Merge** with problem.

**5 gap.**
- (a) "about 1% of granted permissions" is from Microsoft 2023, an industry report. Fine.
- (c) The notes mark the opinions well.
- (f) **Keep.** This is the slide that motivates the study.

**6 question.**
- (a, c) "Method: pre-registered analysis plan" is false (item 2). Replace with: "Method: written analysis plan
  (draft, not frozen); all results exploratory; agreement by weighted kappa with card-level bootstrap intervals."
- (b) The RQ1/RQ2 split is clear and good.
- (f) **Keep.**

**7 experiment-flow.**
- (b) The step order implies the models were defined after the expert review. v3 and its aligned drafts came first;
  the comparison models were added later. Replace step 3 with: "3 · Compare models: v3 (ours, defined before the
  review) against six alternatives added afterwards."
- "Two independent experts qualified" is accurate, but neither the slide nor the note says that 29 of 30 cards had
  both ratings (item 5).
- (g) Dense at about 176 words; cut each step to one line.
- (f) **Keep.**

**8 foundation.**
- (a) The notes give "6 of 10 covered, 3 partly, NHI10 not". That coverage comes from the NHIMG Top-10 breach
  mapping (`nhimg-breach-coverage.md`), labelled with OWASP IDs, not from the OWASP list itself. Say so.
- (f) **Merge** into the gap slide or the references [opinion]: it repeats sources that the references slide lists.

**9 signals.**
- (e) Notes "OPEN ITEM: D5.2 anchors not yet written" is stale (item 15). Replace with: "Anchors: Report 5
  Appendix A tables, with SPEC_v3 revisions; new text only for gaps G1-G10."
- (f) **Keep**, but it could merge with evolution.
- (g) 17 items is dense, but it is a reference slide.

**10 evolution.**
- (a) Notes: "never rate a card High or above (0 of 30), while v3 rates 16". Both figures are at the lowest end on
  29 expert cards; v1's upper end reaches High on 2. Replace with: "At the lowest end, on the 29 expert-reviewed
  cards, the additive models rate none High or above; v3 rates 16."
- "Report 5 records that the earlier weights were not defensible": I could not check this (the Report 5 docx is
  outside the repository).
- (e) Naming: see section 5.
- (f) **Merge** with models: both explain the model line-up.

**11 models.**
- (a) "Worst case: v3 with every unknown at 100". Add "explicit unknowns only; assumed-normal facts stay 0", because
  that clause is what drives its results.
- (e) Rename the v2 row (section 5).
- (g) 7 rows plus a header, three columns: borderline. **Keep.**

**12 formulas-structured.** (a) Matches SPEC_v3 and the guide summary. Good contrast in the notes. **Keep**, or move
to backup [opinion]: three formula slides in a row is heavy for a mixed audience.

**13 formulas-v2 (v1).**
- (e) Visible text "so v2 reports a range": replace with "so v1 reports a range" (item 8).
- (b) Add: "In this study v1 uses the shared decision rule (a range that crosses a level → Investigate); its native
  cut-offs are an appendix check and give identical results."
- Notes code paths (`engine/RiskCalculatorV2.java`) are stale after the restructure (`models.v2.engine`).
- (f) **Backup** [opinion].

**14 formulas-simple.** The notes are headed "WEIGHTED AVERAGE": rename to equal-weight average. "What to expect
(written beforehand)" is good practice. **Backup** or merge with 12 [opinion].

**15 reference.**
- (b) The notes say the incidents "serve as sanity checks". No sanity check was run (the gap cards were never
  scored). Replace with: "informed the scenario patterns; no incident was scored."
- The notes input file is the old one: use `scenarios_v3_signals_v2.json`.
- "GitHub (2025)": the advisory GHSA-mrrh-fwg8-r2c3 concerns a third-party Action hosted on GitHub. Name it as
  "GitHub advisory GHSA-mrrh-fwg8-r2c3 (third-party Action compromise)" so it does not read as a breach of GitHub.
  I did not re-read the advisory today; check it against SOURCES.
- (f) **Keep.**

**16 tests.** (a) The step sizes are correct. "Minimum evidence" should say "on cards the model resolves"; this is
where the 13-card base starts. **Keep.**

**17 measures.**
- (a, c) "Settings fixed before results" and "Method: pre-registered analysis plan" (item 2). Replace the Rules box
  with: "Model definitions written before results; the protocol was extended and the inputs recoded after results
  (labelled); nothing tuned to expert answers; tested rows only; every run saved with commit and inputs; critic
  re-computation."
- "95% intervals from 10,000 resamples" holds for agreement and the Report 5 table, but the pattern tables use 2,000.
  Say "card-level bootstrap".
- (f) **Merge** with tests [opinion].

**18 disclosures.**
- (a) The notes "21/30", 0.62 / 0.85 and 0.80 / 0.89 match `statement_changes.csv`. "88 of 90 draft cells equal the
  drafts file" should read "88 of 90 **displayed** cells equal the drafts file (S05 and S21 damage shown as
  unknown)".
- (b) This is the right place, and the deck's strongest credibility slide [opinion].
- Add one line on the card bases: "30 cards; 29 in the expert analysis (one expert skipped S24)."
- (f) **Keep.**

**19 eval-all.**
- (a) Every cell matches `report5_tables.md` and my split (section 1.1).
- (b) Replace the footnote with: "* Missing and degraded rows: only tests on cards whose own baseline is a single
  level (on cards already showing a range, widening is automatic). n = tests, not cards; guide-based 14 and 13 tests
  on 3 cards."
- Add to the notes: v3 72% and Report 5 72% are a coincidence of different protocols and data; do not say "as
  sensitive as Report 5".
- Change the notes line "Degraded split computed by the main session" to "critic-verified 2026-11-15".
- (d) S29 as a gap card: v3 45/63 and 27/63. The direction is unchanged.
- (g) 8 columns × 7 rows at 24px is the densest slide. Grey out the MSE rows or move them to backup.
- (f) **Keep.**

**20 signal-story.**
- (a) Every figure matches `v3_influence_signals.csv` [evidence-backed].
- (b) "Target criticality: when missing, the most common cause of a High card dropping to Investigate": I did not
  trace this per row. Soften to "the largest single source of decision changes (21 of 48 tests)".
- "Among the highest rates when known" is right, given S29.
- Base: "13 resolved cards", Arm 1. State: "13 of 30 cards v3 resolves in Arm 1".
- (f) **Keep.**

**21 finding2.**
- (a) 0 / 16 / 27 / 11 / 8 / 15 all match `model_reach.csv`.
- (b) Add the anchoring caveat on the slide: "Experts started from v3-aligned drafts, so v3's closeness to 15 is
  partly built in."
- Notes "highest reachable level stays below High" is wrong for v1 (item 12). Replace with: "The equal-weight
  average never reaches High even at its upper end; v1 reaches High only at its upper end, on 2 cards."
- (f) **Keep.** It is one of the clearest findings.

**22 finding1.** Rewrite (item 3).
- Suggested headline: "How a model handles unknowns moves decisions in some models and only flags in others."
- Suggested body: "Guide-based: swapping its unknown rule changes 4-6 of 30 decisions. v3: the swap now reaches 16
  cards (Arm 1) and 25 (Arm 2), and changes 0 decisions, because a card with an evidence gap is already held at
  Investigate. Equal-weight average and v1: turning all assumed-normal facts into unknowns changes 16 and 9 of 30
  decisions (Arm 2)."
- Update the notes to the `2026-11-14-v2-unknown-rule-swap/` paths, use 3 of 2,876, and delete "Not done yet" and
  "No pattern classified".
- (d) The old message "v3 is stable because it labels few facts unknown" was a finding of the pre-recode coding.
  Say so in the disclosures.
- (f) **Keep**, rewritten.

**23 finding3.**
- (a) 13/13 is correct. 74/87 and 84/90 count against the drafts file; against the display it is 76/87 and 86/90
  (item 14). Label it: "part-scores left equal to the draft".
- The notes "the risk worked out from the drafts has the same lower end as v3 on all 30 cards": replace with "on 28
  of 30; on S05 and S21 the tool showed damage as unknown and derived Moderate where v3 gives High" (my
  self-correction).
- The part-score QWKs (0.97 / 0.90 / 0.96) are from the 2026-11-13 run on the old inputs. Label them so.
- "How to run" points to a name-bearing folder. Keep the caution, and do not show the path on screen.
- (f) **Keep.** This is a real and honest finding.

**24 models-vs-experts.** See section 4 for the x/y counts and a new header. (a) Every figure matches. (d) S29 side
check: the notes are correct. (f) **Keep.**

**25 v3-vs-experts.** Rewrite the "why" column (item 1; text in section 6). (g) Long cell sentences at 24px: cut each
to one clause. (f) **Keep**, rewritten: it is now the most informative slide about the review.

**26 v2-vs-v3.**
- (a) 106/130 and 38/112 are correct, but on different data and policies. 20/30 is correct (21/30 with S29 as a gap
  card).
- (b) Replace "Least-privilege gap becomes a top driver" with "Least-privilege gap: high per-test rate (10 of 19) but
  stated on only 5 of 13 cards".
- "Decision changes 106/130 vs 38/112": add "v2 sends any uncertainty to Investigate, so most of its changes are
  'not already Investigate'". The notes have this; the slide does not.
- "30/30 vs own contract" is verification by construction: the expected outputs are regenerated from the reference
  code.
- (f) **Merge** into evolution, or keep as backup [opinion].

**27 learnings.**
- (a) 29/9, 38/24/35, 31/99, 14/98, 13/13, 7/13, 12/331 and 14 to 7 all match. The arm for 12/331 is wrong (item 7).
- (b) Replace bullet 1 with: "Know which way your model fails. A missing fact lowers v3's decision in 29 of 38
  changes (20 to Investigate, 9 Critical to High) and raises it in 9; v1, the equal-weight average and worst case
  only ever move up (38, 24, 35)."
- Replace bullet 4 with: "Read the gap flag, not only the decision. Turning one assumed-normal fact into an unknown
  opens a gap in 50 of 331 tests but changes v3's decision in 12, all on one card (Arm 2); by design, v3's lower
  bound cannot move here."
- (f) **Keep.**

**28 defensible.** Fix item 9. Row 2 should read: "v3 matches its own contract on 30/30 cards (verification), yet one
missing fact changes its decision in 38 of 112 tests (34%)." Row 5 should read: "Partly tested: v1 ran on all 30
cards, but behaviour is stated on 0-2 cards, so its influence cannot be shown." (f) **Merge** with conclusion
[opinion]: it overlaps learnings and conclusion.

**29 process.** Opinion, correctly labelled. Step 4 needs a measured basis: use "under-reporting caused false
reassurance in 31 of 99 v3 tests". The notes say "the exact level held on about half": say 7 of 13. (f) **Keep**;
this is the practical takeaway.

**30 conclusion.**
- (b) "A few verified facts hold most priorities" (item 4). Replace with: "On the cards a model can resolve, a few
  verified facts hold the action; the rest rests on assumed-normal inputs."
- The notes S29 line (29 down, 6 up) matches.
- (f) **Keep.**

**31 limits.** Add "Guide-based inputs are first-pass AI codes, not yet re-coded (item 18)" and "Analysis plan not
frozen". "2 qualifying experts, not the planned 3; 29 of 30 cards" is right. (f) **Keep.**

**32 next-steps.** Fix item 11. The Azure title should read: "Azure lab · protocol proposed (not yet frozen); tooling
tested on synthetic data." Replace "Ten planted machine identities" with "Ten study identities in the researcher's
own lab directory". Replace "Expected early finding (pre-registered)" with "Predicted in the proposed protocol". (f)
**Keep.**

**33 references.**
- Cox 2008 is the only peer-reviewed source, so a reviewer will call the literature thin [opinion]. I do not suggest
  specific additions here, because I have not confirmed any new citation.
- "Research. ... peer-reviewed papers" in the notes is plural for one paper.
- (f) **Keep.**

**Missing slides a reviewer would expect [opinion]:**
1. **One worked example card.** Card text, then the 17 codes, then v3's output, then one perturbation. S04 or S26
   would show ranges, gaps and the capability rule concretely.
2. **One S29 sensitivity slide or row.** It sits in the notes only, but it carries the label-agreement and
   secondary-QWK changes.
3. **The card-base map** (section 4.1), as a backup slide.

## 4. The researcher's added points

### 4.1 Card and row bases (every slide where the base is not 30) [evidence-backed]
| Base | Why | Slides | Wording to add |
|---|---|---|---|
| 30 cards | All synthetic cards S01-S30 | cover, eval-all baseline row, finding1 | "30 synthetic cards" |
| **29 expert cards** | One of the two qualifying experts skipped S24, so it has a single rating and is left out | summary notes, experiment-flow notes, finding2, finding3, models-vs-experts, v3-vs-experts, defensible notes, limits | "29 cards rated by both experts (one expert skipped S24)" |
| 29 Report 5 cards | A different 29: Report 5's own run, with S02 unresolved | eval-all (v2 column), v2-vs-v3 | "Report 5's own 29 cards (S02 unresolved), own data" |
| 13 v3 resolved cards (Arm 1) | Cards where v3 gives one level; needed for per-signal and minimum-evidence tests | summary, signal-story, learnings, process, conclusion | "the 13 of 30 cards v3 resolves (Arm 1)" |
| 7 / 3 complete cards | No missing or partial input (Arm 1 / Arm 2) | disclosures, learnings | "complete cards (no unknown input): 14 to 7 in Arm 1" |
| 112 rows | One test per evidenced cell, Arm 1 (missing, degraded) | eval-all notes, v2-vs-v3, defensible | "112 single-fact tests (one per evidenced cell)" |
| 67 / 68 / 77 / 31 / 14 rows | Tests on cards whose baseline is a single level | eval-all | as in item 16 |
| 99 / 98 rows | Under- / over-reporting tests | learnings, process | "of 99 tests" |
| 331 / 348 rows | Assumed-normal cells (Arm 2 / Arm 1) | learnings | "331 assumed-normal cells (Arm 2)" |

### 4.2 Slide 24 (models-vs-experts): x/y and a clearer header [evidence-backed]
**What the columns mean.**
- "Agreement, lowest level" is a quadratic-weighted kappa between the low end of the model's risk range and the
  expert consensus low end. It is not a count: 1 is perfect, 0 is chance, and two-level misses cost more than
  one-level misses.
- "Exact match", "below" and "above" are counts out of 29.

Counts, from the CSV rates × 29. Each k/29 is unique at 2 decimals.

| Model | Lowest-level kappa | Exact match | Model below / above experts | Upper-level kappa (exact) | Decision kappa (exact) |
|---|---|---|---|---|---|
| v3 | 0.94 | 25/29 | 2/29 (S04, S15) / 2/29 (S05, S21) | 0.80 (22/29) | 0.89 (25/29) |
| Privilege only | 0.50 | 6/29 | 20/29 / 3/29 | 0.29 (14/29) | 0.47 (14/29) |
| Guide-based | 0.49 | 12/29 | 13/29 / 4/29 | 0.66 (20/29) | 0.22 (14/29) |
| v1 | 0.18 | 1/29 | 28/29 / 0 | 0.12 (1/29) | 0.09 (12/29) |
| Equal-weight average | 0.15 | 0/29 | 29/29 / 0 | 0.05 (0/29) | -0.03 (10/29) |
| Worst case | 0.11 | 11/29 | 0 / 18/29 | 0.80 (22/29) | 0.22 (11/29) |

- Proposed title: "How close each model's lowest risk level is to the experts' (29 cards)".
- Proposed header: "Kappa, lowest level (1 = same, 0 = chance) | Same level (of 29) | Model lower / higher (of 29) |
  Kappa, upper level | Kappa, decision".
- Reading line: "v3 gives the experts' lowest level on 25 of 29 cards; the additive models are lower on 28-29;
  worst case is higher on 18. The experts adjusted v3-aligned drafts, so v3's lead is partly built in."
- Note for the speaker: worst case's upper-level kappa equals v3's because worst case *is* v3's upper bound.

### 4.3 Naming v2 and v3
- Proposed names: **"v2 (Report 5, 18 signals)"** and **"v3 (17 signals)"**. Short forms in tables: "v2 · 18
  signals", "v3 · 17 signals".
- The signal count is **not** the only difference [evidence-backed, SPEC_v3 section 1, as in the evolution notes].
  One line for the models slide: "v3 also moves permissions from likelihood to impact, adds a capped least-privilege
  gap, uses a matrix tailored from NIST SP 800-30 with a damage floor and a consequence bound, and flags a gap only
  when the range crosses a level (v2 sends any uncertainty to Investigate)."
- Also keep "runs on its own data; reference only".

### 4.4 Value of each slide [opinion]
- **Keep (22):** cover, summary, gap, question, experiment-flow, signals, models, reference, tests, disclosures,
  eval-all, signal-story, finding2, finding1 (rewritten), finding3, models-vs-experts, v3-vs-experts (rewritten),
  learnings, process, conclusion, limits, next-steps, references.
- **Merge:** problem + shift; foundation into gap or references; evolution + models; tests + measures;
  defensible into conclusion; v2-vs-v3 into evolution.
- **Backup:** formulas-structured, formulas-v2, formulas-simple. They can stay in the main deck only if the audience
  is technical.

Result: about 24 main slides plus 3-4 backup, with room to add the worked-example card.

## 5. Fixes, ranked, with replacement wording
**High**
1. v3-vs-experts: replace the "why" column and the footer as in section 6.
2. question and measures: "pre-registered analysis plan" → "written analysis plan (draft, not frozen); results
   exploratory". "Settings fixed before results" → "Model definitions written before results; later changes
   labelled".
3. finding1: the headline and body in section 3, slide 22.
4. summary, learnings and conclusion, minimum evidence: "On the 13 cards v3 can resolve, two or three verified facts
   keep its action; the other inputs stay assumed normal."

**Medium**
5. models-vs-experts: header, counts and reading line (section 4.2).
6. learnings bullets 1 and 4 (section 3, slide 27). State Arm 2 for 12/331.
7. formulas-v2: "v2 reports" → "v1 reports". Add the shared-policy sentence.
8. defensible rows 2 and 5 (section 3, slide 28). Delete "consequence carries the largest single weight", or
   replace it with "impact inputs together weigh 25%, behaviour alone 20%".
9. v2-vs-v3, least-privilege row (section 3, slide 26).
10. next-steps wording (section 3, slide 32).
11. finding2: the anchoring caveat on the slide; fix the v1 reach line in the notes.
12. limits: add AI first-pass guide codes and the plan not being frozen.
13. Card-base sentence on every slide in section 4.1.

**Low**
14. finding3 "left equal to the draft"; the notes 28-of-30 correction; the old-input label on part-score kappas.
15. eval-all footnote and notes, as in section 3.
16. shift: a source or a softer wording. Foundation coverage attribution. Signals and reference notes stale items.
    GitHub advisory naming.
17. Layout: trim eval-all and v3-vs-experts.

## 6. Replacement text for v3-vs-experts [evidence-backed facts; wording opinion]
- **Title:** "v3 against the expert review, card by card"
- **Subtitle:** "Same lowest level on 25 of 29 cards and same decision on 25; only one difference involves an expert
  edit"

| Card | v3 | Experts (consensus) | Why they differ |
|---|---|---|---|
| S04 | Moderate–Very high · Investigate | High · High | The experts split: one gave Moderate/Investigate (as v3), one High/High; the consensus rounds up |
| S05 | High–Very high · High | Moderate–Very high · Investigate | Both kept the draft; the tool showed damage as unknown, so it derived Moderate. v3 keeps the stated "at least Limited" floor |
| S21 | High–Very high · High | Moderate–Very high · Investigate | Same as S05 |
| S01 | Low–Moderate · Investigate | Low · Monitor | Both kept the draft. Arm 2 treats "access needed: not stated" as missing; Arm 1 matches |
| S26 | High · no gap | High–Very high | Both kept the draft, which left hygiene unknown. v3's consequence bound keeps the level at High |
| S28 | High–Very high · gap | High | Both kept the draft. The 14 Nov recode made the credential mechanism unknown after the review |

**Footer:** "Both lowest level and decision match on 24 of 29. Range vs gap flag: 25/29 if either expert's range
counts (24/29 if both must give one). With S29 as a gap card: decision 24/29. Anchored review: consistency, not
validation."

## 7. Strongest lines to say out loud [opinion; each number is evidence-backed]
1. "The same missing fact sends models in opposite directions. When one fact goes missing, v3's decision falls in 29
   of its 38 changes; v1, the equal-weight average and worst case only ever move up."
2. "Averaging hides the worst signal. On 29 reviewed cards, the two additive models never put a card at High or above
   at their lowest level; worst case puts 27 there; the experts put 15."
3. "For v3 the dangerous error is under-reporting. A value reported 25 points too low lowers its category in 31 of 99
   tests; too high, in 14 of 98."
4. "Passing your own test cases is not robustness. v3 matches its contract on all 30 cards, yet one missing fact
   changes its decision in about a third of tests."
5. "Our expert review mainly measured anchoring. On the 13 part-scores where either expert changed the draft, they
   never agreed with each other."

## 8. Can the paper and the talk conclude without the Azure lab? [opinion]
**Yes, if the claims stay as the conclusion slide states them.** Reasons:
- The research question asks how imperfect evidence changes prioritization and which evidence is decision-critical.
  The claimed contribution is a repeatable method, shown on synthetic cards. Perturbation on S01-S30 answers that
  for model behaviour.
- By P-063's own terms the lab gives no ground truth, no validation and no held-out data. It would not change the
  evidential status of any agreement or sensitivity claim.
- What the lab would add is external grounding for one premise: that 68% assumed-normal inputs and rarely evidenced
  credential, lifecycle and behaviour signals reflect real telemetry limits. Without it, "which evidence is missing
  in practice" stays a limitation, not a finding.

Conditions:
1. Present the lab as proposed future work, not "in progress" or "pre-registered".
2. Do not claim observability findings.
3. Keep the limits slide's "results do not generalise".
4. For RQ2 (agreement), the **cold expert round** matters more than the lab. Without it the agreement answer is "not
   established", which the deck already says.

The subscription is employer-funded. This is disclosed, and it is a resource, not content; if the lab is run, the
researcher should confirm the institution's view of it.

## 9. Earlier items
- Rerun critique, item 1 (point-baseline split): **resolved in the deck** (eval-all leads with it; the notes hold
  the all-card figures).
- Item 2 (S29; 21/30 replaced by 20/30): **resolved in the deck** (v2-vs-v3 notes; disclosures).
- Item 3 (secondary QWK rose after a recode ruled with the expert data seen): **partly resolved**. The disclosures
  notes say the rise comes from S29; the visible slides do not.
- Item 4 (worst-case down-move cause): not used in the deck.
- Item 5 (worst-case degraded degenerate): resolved for the deck ("n/a").
- "Do not say worst case improved": respected.
- C2 (circularity): open. It is now sharper: 5 of 6 per-card differences involve no expert edit.
- C5 (assumed normal): open (68%).
- P-066 (blind second coder): open.
- Self-correction to 2026-11-13 item 2: see section 1.2.
