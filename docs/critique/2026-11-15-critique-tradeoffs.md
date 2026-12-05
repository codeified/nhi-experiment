# Addendum: tradeoffs and model-fit slides, and three reworded phrases (2026-11-15)

_Independent critic. Reviewed in the published deck copy (`deckpub/project/slides/`): tradeoffs, model-fit, the
eval-read v3 card title and the finding2 v3 card and notes. Contains model output and expert-agreement figures, so do
not show it to the blind second coder (P-066). No participant is named. I edited no slide._

## Method (reproducible)
- `python3 -I`, standard library only. Scripts are in the session scratchpad (`critic-tradeoffs/`), not in the repository.
- `r5.py` reads `results/2026-11-14-v2-report5-protocol-all-models/java/output/report5_rows.csv`. It takes each
  model's baseline per card (guide-based uses `arm=cards`) and counts ranges (`baseLow != baseHigh`). For wrong-value
  tests it uses T rows with `condition=incorrect`, under-reporting being a `-` direction and a change being
  `categorySensitiveOrChanged`. It also checks that `pertLow < baseLow` gives the same count, which it does on every
  row.
- Gap flags come from `evidenceGap` in `2026-11-14-v2-baselines/.../{v3_baseline, b1_privilege_only,
  weighted_average_baseline (equal-dimension), nhimg_baseline (primary)}.csv` and
  `2026-11-14-v2-coverage-completion/.../v2_baseline.csv` (X1/D-a).
- Expert figures: `2026-11-14-v2-expert-agreement/output/model_reach.csv`, `model_vs_expert_consensus.csv` (exact
  agreement x 29) and `rank_agreement_kendall_tau_b.csv`.
- Swap: guide-based decisions in `nhimg_baseline.csv` for the primary configuration, compared with N-S2 (equal to swap
  run 2) and N-S3 (equal to swap run 3).
- Layout: headless Chrome at 1920x1080 using the deck CSS. Web fonts did not load, so fallback fonts were used. Each
  slide was rendered with and without a margin reset, because the deck CSS sets no h2 or p margins. These are
  measurements, but with substitute fonts.

## Numbers: all reproduce [evidence-backed]

| Claim | Recomputed (Arm 2) | Verdict |
|---|---|---|
| Ranges of 30: 18 / 27 / 20 / 14 / 18 / 0 | 18 / 27 / 20 / 14 / 18 / 0 | Correct |
| False reassurance 31/99, 22/93, 9/99, 7/99, 13/30, 11/99 | Same. Escalation: 14/98, 9/74, 12/98, 13/98, 24/29, 14/98 | Correct |
| High+ at lowest level of 29: 16 / 11 / 0 / 0 / 8 / 27 (experts 15) | Same (`model_reach.csv`) | Correct |
| Same level of 29: 25 / 12 / 1 / 0 / 6 / 11 | 0.86, 0.41, 0.03, 0.00, 0.21, 0.38 x 29 = 25, 12, 1, 0, 6, 11 | Correct |
| Swap changes 4-6 of 30 | N-S2 changes 6 (S03 S14 S16 S17 S28 S30) and N-S3 changes 4 (S01 S18 S25 S27) | Correct |
| Rank correlation about 0.65-0.71 | Equal-weight 0.68 (score) and 0.65 (level); v1 0.70 (score) and 0.63 (level). No value is 0.71 | Slightly off: use "about 0.63-0.70" |
| Arm 1 side checks: v3 13 resolved (17), privilege 20 (10), v1 14 (16), worst case 17/99 | Same | Correct |
| eval-read and finding2 numbers (72/43/23%; 31/99 vs 14/98; 16/29; 18 ranges; v1 upper end 2) | Same | Correct |
| model-fit notes (86/82/63%; 28/29 below; 29/29 below; 18/29 above; 3 of 30 resolved) | Same | Correct |

## Summary (ranked by impact on what the audience takes away)

| # | Slide | Issue | Tag | Severity |
|---|---|---|---|---|
| 1 | tradeoffs | The claim "the only model that both surfaces severe risk and flags what it does not know" is false. Guide-based surfaces 11 (marked ✓ on the same slide) and flags all 27 of its ranges. Every model that gives ranges flags each one: v3 18/18, guide 27/27, v1 20/20, equal-weight 14/14, privilege 18/18. "The most exposed to under-reported facts" is also false by rate, because privilege only is at 43% (13/30) against v3's 31% | evidence-backed | High |
| 2 | tradeoffs | Several marks are inconsistent, and each time the inconsistency favours v3. (a) Privilege only has 18 flagged ranges, the same as v3, but gets ● where v3 gets ✓. (b) Privilege only has the worst false-reassurance rate (43%) but gets ●, while v3 (31%) gets ✗. Worst case (11%) gets ●, while v1 (9%) gets ✓. (c) Worst case gets ● on 11 exact matches with kappa 0.11, while privilege only gets ✗ on 6 with kappa 0.50. (d) The asterisk is on v3's 25 only, but its 16 is also partly built in, as finding2 says | evidence-backed (numbers); opinion (marks) | High |
| 3 | tradeoffs | The headline "Every model does something well" contradicts the grid: privilege only and worst case have no ✓. As drawn, v3 has 4 ✓ out of 5 and no other model has more than 1. Two of the five columns are scored against the anchored expert review | evidence-backed (count); opinion (balance) | Medium |
| 4 | tradeoffs | "The additive models resist false reassurance only because they rarely rate anything high" is too strong. 38 of 99 (v1) and 40 of 99 (equal-weight) under-reporting tests start at the lowest level, where a fall is impossible. On the remaining tests they are at 9/61 (15%) and 7/59 (12%), still below v3's 31/98 (32%). So the effect is partly a floor, not only a floor | evidence-backed | Medium |
| 5 | tradeoffs | "Can rank what to fix first" has no stated measure. On queue order against the consensus (tau-b), equal-weight is at 0.53, v3 0.45, guide 0.30 and v1 0.15. v1 "orders well" only on its continuous score (0.70), not on its queue | evidence-backed (numbers); opinion (mark) | Medium |
| 6 | eval-read | "v3 moves on most tests" is false. That holds only for missing evidence (72%). The rates are 43% for blurred and 23% for wrong, and 114 of 317 (36%) pooled | evidence-backed | Medium |
| 7 | model-fit | Privilege only "moves on almost every changed fact" is false. 80 of 112 missing, 80 of 112 degraded and 138 of 197 wrong-value tests are no-ops (facts it does not read) | evidence-backed | Medium-low |
| 8 | model-fit | "Its unknown rule alone changes 4-6" reads as the rule's own effect. The figure is for swapping the rule. "A weighted score with a worst-signal flag" was not tested | evidence-backed / opinion | Low |
| 9 | tradeoffs notes | "A value 25 too low" does not apply to guide-based, which uses a 2-point step on its own scale (93 tests). "27, everything" should read "27 of 29" | evidence-backed | Low |
| 10 | Layout | Tradeoffs fits with a margin reset (content ends about 835 px, footer top about 992 px). Without a reset, the third line of the takeaway overlaps the footer. Model-fit without a reset ends about 20 px above the footer. Eval-read with a reset ends about 935 px. Finding2 was not rendered (estimate 687 of 792 px) | evidence-backed (render, substitute fonts) | Medium |

Finding2 is fine. Its v3 card is careful ("partly by construction"), and its notes reproduce [evidence-backed].
Model-fit's v3 line is supported: v3's 31 false-reassurance changes fall mostly in consequence (14) and privilege (9),
with criticality D6.1 at 10 and permissions D4.1 at 6 [evidence-backed].

## Fixes (exact wording)
1. **tradeoffs "What this tells us":** "v3 and the guide-based model both surface severe risk and flag what they do
   not know; v3 leaves fewer cards as ranges (18 vs 27 of 30). Of the models that read every signal, v3 is the most
   exposed to under-reported facts (31 of 99). The additive models' low counts are partly a floor. ✓ works · ●
   partly · ✗ falls short (our reading). * partly built in: drafts were v3-aligned."
2. **tradeoffs marks** [opinion, based on the numbers above]:
   - Missing evidence header: "(ranges of 30; every range is flagged)". Cells:
     - v3 "✓ 18";
     - guide "● 27, nearly every card";
     - v1 "✓ 20";
     - equal-weight "✓ 14";
     - privilege "● 18, privilege gaps only";
     - worst case "✗ 0".
   - False reassurance: show percentages. Cells:
     - v3 "✗ 31 of 99 (31%)";
     - guide "✗ 22 of 93 (24%)";
     - v1 "● 9 of 99, partly a floor";
     - equal-weight "● 7 of 99, partly a floor";
     - privilege "✗ 13 of 30 (43%)";
     - worst case "✓ 11 of 99".
   - Same level: worst case "✗ 11 (kappa 0.11)".
   - Surfaces the worst risk: v3 "✓ 16*"; worst case "✗ 27 of 29".
   - Rank header: "Can rank what to fix first (spread of levels)". The v1 and equal-weight cells keep "orders well,
     squeezed low". In the notes, replace "about 0.65-0.71" with "0.68 and 0.70 on the score (queue order: equal-weight
     0.53, v3 0.45, v1 0.15)".
   - Re-run the Arm 1 side check ("the marks do not change") after these changes. Worst case is at 17/99 in Arm 1.
3. **tradeoffs h2:** "No model does every job, and each one has a blind spot".
4. **eval-read v3 card title:** "v3 moves on most missing-evidence tests, and its errors lean low".
5. **model-fit:**
   - Privilege only: "Blind to exposure and consequence; moves on almost every changed privilege fact and ignores the
     rest".
   - Guide-based: "Swapping its unknown rule changes 4-6 of 30 decisions; most cards stay ranges".
   - Takeaway: "...or a weighted score with a worst-signal flag (not tested here)".
6. **tradeoffs notes:** "a value 25 too low (guide-based: 2 points on its own scale)".
7. **Layout:** check tradeoffs and model-fit in the real viewer. If the viewer does not reset margins, shorten the
   tradeoffs takeaway to two lines by moving the legend into the footer.

Test that would settle the mark choices: score each column with one written threshold, set before the marks are
assigned (for example ✓ at or below 15% false reassurance), and apply it to every row.

## Earlier items
- Arm 2 switch fixes 1-3 (model-set order, v2 kept off the grid with a footer reason, and v1 above v3 on missing)
  are respected on these slides [evidence-backed: footer text, column order, eval-read notes].
- Still open, outside the deck: C2, C5, P-066.

## Verdict
**Not fine yet.** Fixes 1 to 4 are needed before the deck is locked. Fixes 5 to 7 are small. No new decision proposal
or open question.
