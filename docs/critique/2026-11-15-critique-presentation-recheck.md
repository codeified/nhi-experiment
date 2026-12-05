# Addendum: recheck of the rewritten deck (2026-11-15)

_Independent critic. This is a recheck of the published deck copy (`deckpub/project/`: 25 main slides and 5 backup
slides, in `deck.json` order) against `2026-11-15-critique-presentation.md`. The file contains model output and
expert-agreement figures, so do not show it to the blind second coder (P-066). No participant is named. I edited no
slide._

## Method (reproducible)
All scripts were run with `python3 -I` and the standard library only. They are kept in the session scratch area,
outside the repository (`.../scratchpad/recheck/`):
- `extract.py` from the first critique, run on the new deck. It gives the text and notes in deck order.
- `chk.py`: swap reach from `scenarios_v3_signals_v2.json`. A cell counts when it is likelihood-side (D1, D2, D3,
  D5 or D4.3) with provenance M or R, as defined in `V3ModelConfig` MEDIUM. It also prints the S04 codes.
- `chk2.py`: from `report5_rows.csv`, the S04 D1.3 rows, the missing-test directions per model (Arm 1, T rows), the
  v3 down-move targets and upper-level changes, and the cards with v3 up-moves.
- `chk3.py`: the baseline v3 and v3 stress rows (`2026-11-14-v2-baselines`) compared with swap run 1, and the
  guide-based decisions compared with swap runs 2 and 3.
- `kept2.py`: the part-score "kept" flags in the expert CSV. It keeps submitted rows only, excludes the
  researcher's rows and drops skips. Reviewers are counted anonymously and no name is printed.
- I read `expert_agreement_before_after.csv`, `statement_changes.csv` and `headline_comparison.csv` (S29-gap
  folder) and `perturbation_summary.csv` (coverage completion) directly.

## 1. High and Medium fixes from the first critique

| # | Fix | Status | Tag |
|---|---|---|---|
| H1 | v3-vs-experts "why" column, subtitle and footer | **Applied.** Every cell matches section 6. The subtitle "only one difference shown involves an expert edit" is accurate: S15, not shown, is the other expert split. The footer gives 24/29 for both measures, 22 others, and 24/29 primary against 25/29 either-expert | evidence-backed |
| H2 | "Pre-registered" and "settings fixed" | **Applied** on question and on tests (the measures slide is merged into tests). The Rules box matches the proposed wording | evidence-backed |
| H3 | finding1 rewrite | **Applied, with two errors in the notes and one wording point** (section 2) | evidence-backed |
| H4 | The 13-card base for minimum evidence | **Applied** on summary, learnings, conclusion and the process notes | evidence-backed |
| M5 | models-vs-experts header, counts and reading line | **Applied, with one error.** The footer says "S29 as a gap card: ... others' lowest level unchanged", but worst case's lowest-level kappa moves from 0.11 to 0.05 (`expert_agreement_before_after.csv`, B3 Arm 2). The notes give 0.05 and then say "the other models' lowest-level kappas do not move" | evidence-backed |
| M6 | learnings bullets 1 and 4; Arm 2 for 12/331 | **Applied** | evidence-backed |
| M7 | formulas-v2: v1 wording and the shared-policy sentence | **Applied.** The code path in the notes exists | evidence-backed |
| M8 | defensible rows | **Applied by merging into the conclusion notes**: 38 of 112 tests (34%); "partly tested"; impact 25% against behaviour 20%. The wrong "did not test the old formula" line is gone | evidence-backed |
| M9 | v2-vs-v3 least-privilege row | **Applied** (now in backup) | evidence-backed |
| M10 | next-steps wording | **Applied** | evidence-backed |
| M11 | finding2 anchoring caveat; v1 reach line | **Applied** | evidence-backed |
| M12 | limits: AI first-pass guide codes; plan not frozen | **Applied** | evidence-backed |
| M13 | Card-base sentence on every affected slide | **Applied**, and the card-bases backup slide was added | evidence-backed |
| item 18 | Guide-based inputs as a limit | **Applied** | evidence-backed |

The Low items (14 to 17) are applied, except that the v3-vs-experts cells are still long [opinion]. The merges were
done: problem with shift, gap with foundation, tests with measures, conclusion with defensible. The formula slides
moved to backup.

One slide-level point from section 3 is **not applied**. On experiment-flow, the visible step 3 still reads "Define
the models: Our v1 → v2 → v3 line plus four comparison models" and comes after "2 · Expert review". That order
suggests the model line was defined after the review. v1, v2 and v3 all came first; only the comparison models came
later. The notes say this correctly [evidence-backed: notes step 3]. Step 4 also says "Every model scores all 30
cards", but v2 runs on its own 29 cards [evidence-backed].

## 2. Numbers on new or changed slides

| Slide | Claim | Mine | Verdict |
|---|---|---|---|
| example-s04 | Stated D1.1 50, D1.3 75, D6.1 25; missing D1.2, D5.2, D6.2; 11 assumed normal; Arm 2 adds D4.3 M (10 A) | Same (`chk.py`) | Correct |
| example-s04 | Card text (twelve workloads, hardcoded password, staging warehouse, unstated items) | `review_cards.json` S04 | Correct |
| example-s04 | v3 Moderate–Very high, gap, Investigate, action "what the identity can reach", R11 applied, both arms | `v3_baseline.csv` | Correct; R11 paraphrase matches SPEC_v3 line 123 |
| example-s04 | D1.3 +25 → High–Very high, High; missing or −25 → Low–Very high, Investigate; both arms | `report5_rows.csv` | Correct |
| finding1 | Swap reach 21 cells on 16 cards (Arm 1), 38 on 25 (Arm 2) | 21/16, 38/25 | Correct |
| finding1 | 0 v3 baseline decisions change; 3 of 2,876 rows | 0; 2,876 v3 rows; **3 rows change decision** (all on S01, all Investigate → Monitor); **368 rows change a risk level** | Correct if read as "change decision". The notes say only "change" |
| finding1 notes | "Risk levels change on 3 cards" | **2 cards per arm (S11, S15**: the lowest level rises one step). 3 was the old Arm 2 figure (`v2-before-after/note.md` line 57: "Arm 2 3 to 2") | **Wrong** |
| finding1 | Guide-based 6 (run 2) and 4 (run 3) cards | 6 and 4 | Correct |
| finding1 | F3b Arm 2: equal-weight 16, v1 9, worst case 7, privilege 3/26, v3 1 of 30; Arm 1 v3 2 | Same (`perturbation_summary.csv`) | Correct |
| finding3 | 76/87 and 86/90 left equal to the draft shown | 76/87, 86/90 (kept flags) | Correct |
| learnings | 29 down (20 to Investigate, 9 Critical → High), 9 up; 38, 24, 35 up; 28 of 29 down-moves keep the upper level | 18 + 2 = 20 to Investigate, 9 Critical → High; 28 | Correct |
| learnings notes | Guide-based 24 (3 up, 21 down); v3 up-moves on S01 and S29 only | 3 up and 21 down; missing S01/S29, degraded S01/S29 | Correct |
| learnings | 50 of 331 gaps, 12 decisions, Arm 2; 0/331 with S29 as a gap card | `statement_changes.csv` | Correct |
| disclosures | Label agreement 21/30 (primary 20/30); upper 0.62, decision 0.85 (primary 0.80, 0.89) | Same | Correct |
| models-vs-experts | S29 line: v3 0.62 and 0.85 | Same; **worst case lowest 0.05** | See M5 |
| v3-vs-experts | S29: decision 24/29 | 24 (first critique, section 1.2) | Correct |
| card-bases | All rows | Match first critique section 4.1, `statement_changes.csv` (IN1 to IN3) | Correct. "Used on" for the 13-card row leaves out summary and process (cosmetic) |

## 3. Consistency of names and bases
- Names [evidence-backed]. v1 (weighted scorecard), v2 (18 signals; "the Project 5 model in Report 5"), v3 (17
  signals), guide-based, equal-weight average, privilege only and worst case are used the same way on every slide
  and in every note. The only file names left are inside "called ... in files" notes, as intended.
- Bases [evidence-backed]. Expert slides use 29 cards (S24 skipped), Arm 2. Signal-story, minimum evidence and
  learnings use the 13 resolved cards, Arm 1. eval-all uses 30 cards, Arm 1, with v2 on Report 5's own 29 cards. All
  of these agree with the card-bases slide. No conflicting base found.

## 4. Flow [opinion]
The story is now coherent:
1. Why now, the gap and the question.
2. How it was done: flow, signals, models, reference, tests.
3. One worked card.
4. Disclosures before any result.
5. RQ1 results: eval-all, signal-story, model style, unknown rule.
6. RQ2 results: anchoring first (finding3), then the two agreement tables.
7. Learnings, process, conclusion, limits, next steps.

Putting finding3 before the agreement tables is the right choice. S04 is a good example because it shows a range,
the gap flag, R11 and an expert split, and the card-by-card slide returns to it. The three cards on finding1 mix two
tests: the swap for guide-based and v3, and F3b for the additive models. The sub-label "(Arm 2)" does not say this.
Adding "a different test: all assumed-normal facts made unknown" to the third card would prevent a misreading.

**Self-correction.** The finding1 headline I proposed, "...moves decisions in some models and only flags in
others", is inexact for v3. The swap changes no v3 gap flag. It raises the lowest level on S11 and S15. A better
headline: "...moves decisions in some models and only risk ranges in others" [evidence-backed: `chk3.py`].

## 5. Earlier items
- First presentation critique: H1, H2, H4 and M6 to M13 are resolved. H3 and M5 are partly resolved (section 1).
- Rerun critique item 3 (the secondary-kappa rise): now **resolved**. The disclosures slide shows the S29 figures on
  screen.
- Still open and outside the deck: C2 (circularity), C5 (assumed normal), P-066 (blind second coder).

## 6. Verdict
**Ready to present after five small text fixes** (each takes under a minute):
1. models-vs-experts footer: change "others' lowest level unchanged" to "others' lowest level unchanged except
   worst case (0.11 to 0.05)". Make the same change in the notes [evidence-backed].
2. finding1 notes: change "Risk levels change on 3 cards" to "Lowest risk level rises on 2 cards (S11, S15) in each
   arm" [evidence-backed].
3. finding1 notes: change "Only 3 of 2,876 stress-test rows change" to "Only 3 of 2,876 stress-test rows change
   decision (all S01, Investigate to Monitor)" [evidence-backed].
4. finding1 headline: change "only flags" to "only risk ranges". Label the third card as the F3b test
   [evidence-backed in part; wording opinion].
5. experiment-flow visible step 3: change it to "Compare models: v1 → v2 → v3 (defined before the review) and four
   comparison models added after". On step 4, add "(v2: its own data)" [evidence-backed; wording opinion].

Also check the cover date (14 November) against the talk date; the reminder is in the notes. No number on a visible
slide is wrong except fix 1.
