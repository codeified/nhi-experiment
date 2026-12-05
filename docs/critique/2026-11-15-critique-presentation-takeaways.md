# Addendum: "What this tells us" blocks, drivers-all and eval-read (2026-11-15)

_Independent critic. Final check of the published deck copy (`deckpub/project/`, `deck.json` order) against the
pre-takeaway copies (`deckpub/slides-backup-pre-takeaway/`). Contains model output and expert-agreement figures:
not for the blind second coder (P-066). No participant is named. No slide was edited._

## Method (reproducible)
- `python3 -I`, standard library, scripts outside the repository (`.../scratchpad/final/`).
- `drv.py`: from `results/2026-11-14-v2-report5-protocol-all-models/java/output/report5_rows.csv`, Arm 1 (guide-based:
  `arm=cards`), `status=T`, all three conditions. A row counts as a change if `baseDecision != pertDecision`. Area
  is the cell prefix D1 to D6. Guide factors are mapped as in the slide notes: age to D1, ownership to D2, usage to
  D3, W/R/privilege to D4, exposure to D5, C/S to D6. Direction comes from `decisionDirection`.
- Single-level rates come from the same file (`baseLow == baseHigh`, sensitive if `pertLow != pertHigh`).
- Also read directly: `report5_tables.md`; `v3_influence_signals.csv` (v3-detail); `v3_baseline.csv` (v2-baselines),
  gap flag by decision; `model_reach.csv` and `model_vs_expert_consensus.csv` (rates x 29); the S29-gap
  `expert_agreement_before_after.csv`; `before_after_counts.csv`.
- Layout: headless rendering was not permitted. `est.py` estimates content height from text length, CSS font sizes
  and widths. These are estimates, not measurements.

## Summary table (ranked by impact on what the audience takes away)

| # | Slide | Issue | Tag | Severity |
|---|---|---|---|---|
| 1 | drivers-all | The headline "in every signal model" is false for guide-based (capability 18 > consequence 14) and privilege only (reads no consequence). It holds by count only. It is a cross-model superlative on unequal denominators, which breaks the earlier ruling | evidence-backed | High |
| 2 | drivers-all | The guide-based bold is on the wrong cell. Capability 21% (18/86) leads by count and by rate, not behaviour 16% (17/109). The footer still says "not yet critic-checked" | evidence-backed | Medium |
| 3 | v3-vs-experts | Moving text to the notes removed S15, the "22 others" count and the range/gap counts. On screen, "24 of 29" plus "six differences shown" does not add up | evidence-backed | Medium |
| 4 | models-vs-experts | The kappa explanation and the S29 line left the slide. 0.80 and 0.89 are shown with no S29 flag. The 0/29 vs 0.15 and 25/29 vs 0.94 pairs are unexplained on screen | evidence-backed (content); opinion (need) | Medium |
| 5 | signal-story | Mixed base: 348/510 covers all 30 cards, Arm 1, but the slide's base is the 13 resolved cards | evidence-backed | Medium-low |
| 6 | finding1 | "A card with an evidence gap is already held at Investigate" is inexact: 6 of 17 gap-flag cards (Arm 1) and 6 of 18 (Arm 2) are at High. This corrects my own acceptance in the recheck | evidence-backed | Medium-low |
| 7 | example-s04 | 14 of 98 is a risk-level rise, not a decision escalation. "A wrong value" holds only for over-reporting | evidence-backed | Low |
| 8 | eval-all | v3 72% vs v1 62% are on different single-level card sets (67 vs 68 tests). "Sensitivity follows..." is causal wording for an opinion | evidence-backed / opinion | Low |
| 9 | Layout | Likely to overflow: summary, disclosures, learnings, example-s04. Tight: v3-vs-experts, process, eval-read | opinion (estimate) | Medium |

## 1. drivers-all: recomputed

Every cell reproduces exactly (Arm 1, T rows; changed/tested; up/down):

| Model (file name) | D1 | D2 | D3 | D4 | D5 | D6 (up / down) |
|---|---|---|---|---|---|---|
| v3 | 3/65 | 3/24 | 4/16 | 33/123 | 11/51 | 45/142 (9 / 36) |
| v1 (`v2`) | 6/65 | 0/24 | 7/16 | 20/123 | 0/51 | 43/142 (41 / 2) |
| equal-weight (`weighted-average`) | 1/65 | 1/24 | 1/16 | 14/123 | 10/51 | 24/142 (17 / 7) |
| worst case | 8/49 | 2/17 | 4/12 | 8/91 | 12/37 | 30/106 (21 / 9) |
| privilege only | - | - | - | 59/123 | - | - |
| guide-based (mapped) | 0/26 | 0/11 | 17/109 | **18/86** | 3/56 | 14/94 (0 / 14) |

All percentages round correctly (for example 4.6 to 5, 12.5 to 13, 43.8 to 44, 1.5 to 2, 16.9 to 17) [evidence-backed].
The guide factors are usage 17/109, C 11/70, privilege 9/24, W 7/36, S 3/24, exposure 3/56, R 2/26, age 0/26 and
ownership 0/11 [evidence-backed].

**Headline against the earlier rulings.**
- For the headline [evidence-backed]: by count, consequence leads in v3, v1, equal-weight and worst case, and the
  directions are as stated.
- Against the headline [evidence-backed]:
  - "Every signal model" is wrong for guide-based (capability leads) and for privilege only.
  - By rate, other areas lead in v1 (behaviour 44%), worst case (behaviour 33%, exposure 32%) and equal-weight
    (exposure 20% vs 17%).
  - The denominators differ eightfold (142 vs 16).
- [opinion]: the headline is the kind of cross-model "most" claim the earlier rulings excluded. The notes say this
  themselves ("Do not say ... most important ... across models").

A smaller point in the notes [evidence-backed]: "v3 drops to Investigate when consequence is missing or wrong" is
only partly true. 23 of the 36 down-moves go to Investigate, 10 go from Critical to High, and 3 go elsewhere.

## 2. eval-read
Every number matches `report5_tables.md` and my recomputation: 24/77, 7/77, 20/197; 28/31, 26/31, 37/59; 48/67,
28/67, 45/197; 31/99 and 14/98; 30/30 and 13/30. "Flagging 17" matches `v3_baseline.csv` (Arm 1: 17 gap flags).
"Never rates a card High" holds: equal-weight reaches at most Moderate on every baseline row. The wording is careful
("is consistent with") [evidence-backed]. No fix needed.

## 3. "What this tells us" blocks

| Slide | Numbers | Wording / lost caution | Tag |
|---|---|---|---|
| summary | 29/38 down; 38, 24, 35 up; 0/0/16/27, experts 15 (`model_reach.csv`): correct | Fine. "Design property" is marked as interpretation | evidence-backed |
| example-s04 | 3/3/11 and the test outcomes: correct. 14/98 is a risk-level rise, not a decision | Item 7 | evidence-backed |
| disclosures | 14 to 7, 9 to 3 (`before_after_counts.csv`); 0.94 unchanged; the S29 kappas: correct | Fine | evidence-backed |
| eval-all | All 26 percentages convert correctly | Item 8 | evidence-backed |
| eval-read | Correct | Fine | evidence-backed |
| drivers-all | Correct | Items 1 and 2 | evidence-backed |
| signal-story | 21/48, 10/50, 15/44, 10/19, 13/13, 11/13, 5/13, 4/8, 4/12, and "0-5 / 0-3": correct | Item 5 | evidence-backed |
| finding2 | 0, 0, 8, 11, 16, 27; 15: correct | Fine; the anchoring caveat is kept | evidence-backed |
| finding1 | 4-6, 0, 16, 9, 7, 1, 3/26: correct | Item 6 | evidence-backed |
| finding3 | 76/87, 86/90, 13/13, 0.94: correct | "Not evidence that v3 is right" keeps the old "does not validate" caution | evidence-backed |
| models-vs-experts | 25, 12, 11, 6, 1, 0; 28-29 lower; 18 higher (rates x 29): correct | Item 4 | evidence-backed |
| v3-vs-experts | 24/29: correct | Item 3 | evidence-backed |
| learnings | 29/38, 38/24/35: correct | Fine | evidence-backed |
| process | 31/99 vs 14/98: correct; labelled a recommendation | Fine | evidence-backed |

No block uses "validation" for expert agreement, and none says "best model" [evidence-backed: text search of the 14
blocks].

## 4. Percentages with x/y
On eval-all, signal-story and drivers-all I found no wrong conversion. Each was recomputed to one decimal and
rounded half up [evidence-backed].

## 5. Layout (estimate, not rendered) [opinion]
The content area is about 792 px (1080 minus 128 px top and 160 px bottom padding). Estimated heights:
- **Likely to overflow into the footer band:**
  - summary (~880 px; four c2 cards plus a four-line block);
  - disclosures (~890 px; long c2 card text plus a three-line block);
  - learnings (~815 px; five 28 px items plus a block);
  - example-s04 (~815 px).
- **Tight:** v3-vs-experts (~790 px; a three-line h2), process (~760 px) and eval-read (~760 px).
- **Fine:** eval-all, drivers-all, signal-story, finding1-3 and models-vs-experts.

Check these seven in the viewer before locking. The fix in item 3 adds about a line to v3-vs-experts. The
replacement headline below takes it to two lines.

## 6. Earlier items
- Recheck fixes 2, 3, 4 and 5 are applied (finding1 notes and headline, the separate-test label, experiment-flow
  steps 3 and 4).
- Fix 1 is applied in the notes. Moving the text into the notes then removed the visible S29 line, which reopens
  the issue as item 4.
- The cover date (14 November) still needs checking against the talk date.
- Still open, outside the deck: C2, C5 and P-066.
- Self-correction: in the recheck I accepted the finding1 mechanism. `v3_baseline.csv` shows that 6 gap-flag cards
  per arm are at High, so the statement needs "mainly" (item 6).

## 7. Verdict: do not lock yet. Minimal fixes (exact wording)
1. **drivers-all h2:** "Consequence evidence moves v3 mostly down and v1, equal-weight and worst case mostly up".
2. **drivers-all guide row:** move `<b>` from "16% (17/109)" to "21% (18/86)". **Footer:** replace "not yet
   critic-checked" with "critic-checked 15 Nov". **Notes:** replace "not yet checked by the critic" with
   "critic-checked 2026-11-15". After "usage (17) and criticality (11)", add "; by area, capability leads (18 of
   86)". Replace "v3 drops to Investigate when consequence is missing or wrong" with "v3 mostly drops (23 of 36
   down-moves to Investigate, 10 Critical to High)".
3. **v3-vs-experts block:** "v3 and the expert consensus match on both lowest level and decision on 24 of 29 cards,
   and on everything on 22. Of the six differences shown, five are cards where both experts kept every draft
   value; only S04 involves an expert edit. S15 (not shown) is a second expert split, on lowest level only. Range
   vs gap flag 24/29 (25/29 if either expert's range counts). Consistency with an anchored review, not
   validation." To keep the space, shorten the h2 to "Same lowest level and decision as the experts on 25 of 29
   cards each".
4. **models-vs-experts block:** append "Kappa weights misses by size and removes chance; it is not the share of
   matching cards. S29 as a gap card: v3 upper 0.62, decision 0.85; worst case lowest 0.05." Also change
   "consistency with an anchored review" to "consistency with an anchored review, not validation".
5. **signal-story block:** "With 68% (348/510) of all inputs on the 30 cards assumed normal (Arm 1), a low count can
   mean rarely evidenced, not unimportant."
6. **finding1 v3 card:** "...and changes 0 decisions: no lowest level crosses a decision line, so gap cards stay at
   Investigate (or at High, where already High)." **Block:** "v3's 0 comes mainly from its Investigate floor on gap
   cards, a design property, not robustness."

Optional (Low):
7. **example-s04:** "Over-reporting raises v3's risk level in 14 of 98 over-report tests (all 30 cards, Arm 1)" and
   "...so on this card an over-reported value moves it further than a gap."
8. **eval-all:** after "62% (42/68) missing", add "(each on its own single-level cards)". Change "Sensitivity
   follows" to "Sensitivity is consistent with".

After fixes 1 to 6 and a visual check of the seven slides in section 5, the deck can be locked. No new decision
proposal or open question is needed.
