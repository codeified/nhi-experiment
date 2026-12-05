# Critique addendum: minimum sufficient evidence (MSE) slides and four edits (2026-11-15)

Reviewed: deck viewer copy `slides/mse.html`, `mse-caveats.html`, `question.html` (third card), `summary.html`
("What we found"), `conclusion.html` ("What it showed"), `learnings.html` (item 3). Data: Arm 2,
`results/2026-11-14-v2-coverage-completion/java/output/mse_cards.csv`, `mse_rates.csv`, `mse_counts.csv`; inputs
`docs/nhi-v3-reference/data/scenarios_v3_signals_v2.json`; reference `nhi_v3_reference.py`.

**Verdict: not fine yet.** All numbers reproduce. One claim on four slides is wrong in substance, and it repeats
my own wording from 15 Nov (item 4 of `2026-11-15-critique-presentation.md`), which I now correct. Three smaller
fixes follow.

## How the numbers were produced
- `agg.py` (Python 3.9, `-I`, temporary directory): aggregates `mse_cards.csv` per model, arm, target and rule.
  Achievable = SOLVED + TRIVIAL; eligible = not INELIGIBLE_GAP; mean size over achievable cards, size 0 included.
- `mse.py`: my own exhaustive search for v3 using `bounds()`/`decide()` from the Python reference on the v2
  inputs. Selectable = S, S0, R cells; all others (A, M) become M; NA kept. Floor: lowest risk at least the
  baseline. Exact: lowest = highest = baseline. Independent of the Java and of the crosscheck script.
- `dec.py`: the decision under each minimum floor set. `sel.py`, `gap.py`: selection and gap-cause checks.

## Summary table (ranked by impact on the paper's claims)

| # | Impact | Where | Issue | Tag |
|---|---|---|---|---|
| 1 | High | mse-caveats 2; summary; conclusion; learnings 3; mse notes | "The 2-3 facts hold only because everything unmentioned is assumed normal" is wrong for the priority floor. The search makes every other input unknown, and the floor still holds. All assumed-normal values are 0, and v3 never decreases when an input rises (max/min/ceil and a matrix that never decreases). So the floor holds **whatever the other inputs are**. What does rest on assumptions is the **level being held**, which was computed with those inputs at 0. If any of them is worse, the true priority is higher. The "about 8" is a mix of two groups: 3.1 on the 7 cards where evidence alone holds the exact level, and 14-15 on the other 5 | evidence-backed; framing opinion |
| 2 | Medium | mse body | "consequence in every minimum set (12 of 12) ... those are the facts to verify first" appears with no caveat, and caveat 4 is on the next slide. This breaks the 14 Nov ruling, which says to name the selection effect where the result is shown. Capability is subject to the same selection | evidence-backed; ruling application opinion |
| 3 | Medium | mse, summary, conclusion | "Keep its action" holds on 11 of 12. On S29 (baseline Monitor), the minimum facts hold the risk floor, but the decision becomes Investigate with a gap flag | evidence-backed |
| 4 | Low | mse body | "Additive models never hold the exact level" needs "on these cards". "Two or three facts ... each model" is wrong for privilege only (1.0), guide-based (1.3) and worst case (0) | evidence-backed |
| 5 | Low | mse table | Percentages on N = 3 (guide-based) go against the output's own "N < 8: counts only" rule | evidence-backed (rule); opinion (applying it) |
| 6 | Low | caveat 1 | On S09 the gap comes from a partly known fact (stated floor, open ceiling), not a missing one. "Collect it first" is a recommendation | evidence-backed; opinion |
| 7 | Low | mse-caveats notes | The verify-first order ("criticality and asset consequence, then permission depth ...") does not follow "appear most": asset consequence appears on 6 of 12, permission depth on 7 of 11 | evidence-backed |
| 8 | Low | question notes | WHAT TO SAY still names only two questions ("The first ... The second ...") | evidence-backed |

## Numbers checked (all reproduce)

| Claim | Recomputed | Result |
|---|---|---|
| Floor, evidence only: v3 12/12 2.4; guide 3/3 1.3; v1 10/10 2.5; equal-weight 16/16 2.4; privilege 12/12 1.0; worst 30/30 0 | 12/12 2.417; 3/3 1.333; 10/10 2.5 (file label `v2`, 8 SOLVED + 2 TRIVIAL); 16/16 2.438; 12/12 1.0; 30/30 0 (all TRIVIAL) | Correct |
| Exact, evidence only: v3 7/12 3.1; guide 3/3 2.3; v1 0/10; EW 0/16; privilege 4/12 1.3; worst 23/30 0.3 | 7/12 3.143; 3/3 2.333; 0/10; 0/16; 4/12 1.25; 23/30 0.348 (19 TRIVIAL + 4 SOLVED) | Correct |
| My own v3 search (reference code) | Arm 2 floor 12/12 2.417, exact 7/12 3.143; Arm 1 13/13 2.385, 7/13 3.143; same 12 eligible cards; same appearance counts | Matches Java |
| v3 areas (floor): consequence 12/12 essential 12; capability 8/12; exposure 2/3; lifecycle 2/2; behaviour 2/2; credential 0/4 | D6 12 appear, 12 essential, evidenced 12; D4 8/8/12; D5 2/2/3; D2 2/2/2; D3 2/2/2; D1 0/0/4 | Correct |
| Signals: criticality 9/12; permission depth 7/11; LP gap 4/6 | D6.1 9/12; D4.1 7/11; D4.3 4/6 | Correct |
| Assumption-inclusive exact mean 7.9 (Arm 2), 8.5 (Arm 1) | 7.917; 8.462 | Correct, but see item 1 |
| 65% (331/510) assumed normal | 331/510 = 64.9% (all 30 cards). On the 12 resolved cards: 130/204 = 63.7% | Correct as an all-card figure |
| v3 resolves 12 of 30 | 12 eligible, 18 INELIGIBLE_GAP | Correct |
| Arm 1 side check (v1 14/14 2.4, 0/14; privilege 20/20 0.95, 4/20 1.25) | 2.429; 0.95; 1.25 | Correct |
| v2 reference 29/29 1.9; 14/29 2.5 | Not recomputed (separate own data). Matches assumptions register 4.9.5 and `report5-protocol-all-models.md` line 123 | Matches documentation only |

Denominators [evidence-backed]. The notes give exposure "2 of 3 evidenced", lifecycle 2 of 2, behaviour 2 of 2 and
credential 0 of 4. These are evidenced-on-eligible denominators, and they are correct. Consequence and capability
are evidenced on all 12, so "of 12" is both the eligible count and the evidenced count. State the rule once: "out of
the resolved cards on which the area is evidenced". The "capability" group (`D4`) also contains D4.3, a hygiene
signal. The count is unchanged: D4.1 or D4.2 appears on the same 8 cards.

## 1. "Leans on assumed normal" (High)

**Evidence [evidence-backed].**
- Evidence only, floor: the assumption-inclusive minimum equals the evidence-only minimum on all 12 cards (mean 2.417
  both). Allowing assumed-normal values adds nothing to the floor.
- Every A value in the v2 inputs, in both arms, is 0. An unknown's low end is 0. v3's `evaluate` is built from
  max, min, ceil((a+b)/2) and a risk matrix that never decreases along a row or a column (checked), with a max-type
  floor (R13). So the lowest level with only the minimum facts is the minimum over **every** possible value of the
  other inputs.
- Exact level: on the 7 cards solved on evidence alone, the assumption-inclusive size is also 3.1 (identical card by
  card). On the other 5 (S03, S13, S24, S26, S29), it is 14-15 of about 16 inputs. So "counting those assumptions, the
  exact level needs about 8 inputs" describes no card. 7.9 is the average of a 3-or-15 split. Arm 1 is the same:
  3.1 against 14.7.

**For the current wording [opinion].** The baseline the search must reproduce was computed with 65% of inputs
assumed normal. In that sense the result does rest on assumptions. **Against it [evidence-backed]:** the minimum facts
do not need those assumptions to hold. The error the assumptions can cause runs one way: the held priority may be too
low.

**Fix (caveat 2):** "2 · The level it holds rests on assumptions. The 2-3 facts guarantee at least the current
priority, whatever the other inputs are. But that priority was computed with 65% of inputs assumed normal; if any is
worse, the true priority is higher. Without assumptions the exact level holds on 7 of 12 cards (3 facts); on the
other 5 it needs 14-15 inputs."
- Summary: "... 2-3 verified facts guarantee at least its current action on 11 of 12, with four caveats."
- Conclusion: "A few verified facts guarantee at least the current action, not the exact level; and that action
  was computed with the rest assumed normal."
- Learnings 3: "On the 12 cards v3 can resolve, 2-3 verified facts guarantee at least its current action, whatever
  the other inputs are; the exact level holds on 7. The action itself was computed with the rest assumed normal."
- mse notes CAUTIONS: change "leans on assumed-normal inputs" to "the held level was computed with assumed-normal inputs".

**Test.** For each of the 12 cards and each minimum set, draw random completions of the non-selected inputs. Confirm
the lowest level never falls below the baseline (it should not, by the argument above). Count how often it rises above it.

**Self-correction.** Item 4 of my 15 Nov critique ("the facts hold the decision only because the other inputs stay
assumed normal") was imprecise in the same way. The 8.5 figure there should be read as split (3.1 against 14.7).

## 2. Selection effect on the mse slide (Medium)

**Evidence [evidence-backed].** In Arm 2, 8 of 30 cards have no consequence evidence and 9 have no capability evidence.
All 17 are gap cards, so none is eligible. Setting consequence to missing opens a gap on all 12 eligible cards.
Setting capability to missing opens a gap on 7 of the 12. **For the recommendation [opinion]:** "verify consequence
first" can be defended, but by the design rule (missing consequence always blocks a confident priority), not by the
12 of 12. **Against [opinion]:** the slide presents a frequency that is partly built in as if it were evidence of
importance, and the 14 Nov ruling asks for the selection to be named where the result is shown.

**Fix (mse body, second sentence):** "In v3, consequence appears in every minimum set (12 of 12), partly by design:
cards without it never resolve (caveat 4). Capability appears in 8. Our recommendation: verify these first."

## 3. "Keep its action" (Medium)

[evidence-backed] With only its minimum set (2 facts, 3 tied sets), S29's lowest level stays Low (its baseline).
The bounds then differ, though, so the decision is Investigate with a gap flag, not Monitor. On the other 11 cards
the decision is unchanged. In Arm 1, S01 and S29 behave the same way (11 of 13). Fix: in the column header and the
notes, say "priority floor held". Wherever "keeps its action" stays, add "11 of 12; on S29 the decision rises to
Investigate". [opinion] S29 was coded three times with its label known, so this one-card exception is worth naming.

## 4. Caveat wording, fact against opinion
- Caveat 1 [evidence-backed]: on 17 of 18 gap cards, setting the missing cells to known removes the gap. On S09, a
  partly known D1.2 (stated floor, open ceiling) keeps it. Say "a missing or partly known fact". "Collect it first"
  is a recommendation: label it as such or move it to the takeaway.
- Caveat 2: see item 1.
- Caveat 3 [evidence-backed]: the numbers are correct. "The additive models never hold" is true **on these cards**
  (0/10, 0/16). Add those words. [opinion] The near-structural reason is that with assumptions allowed, they need
  12.3 and 13.4 of 17 inputs.
- Caveat 4 [evidence-backed]: the consequence statement is correct. Capability is partly selected too (all 9 cards
  without capability evidence are gap cards). Add "and, less strongly, capability". "Cannot be compared across
  models" is correct: guide-based is searched by factor and part, not by signal.
- Takeaway "use minimum evidence to decide which facts to verify first, not as a reason to stop collecting": this is
  a recommendation [opinion]. It is fine as worded.

## 5. Layout [opinion; not rendered by me]
The mse slide has a 6-row by 5-column table at 24px, a takeaway of about 60 words and a five-clause footer. That is
dense but readable. To lighten it, drop the percentages (counts only, which also fixes item 5) and shorten the
footer to "Arm 2 · evidence only · resolved cards · not comparable across rows". The caveats slide is fine. The
fixes above add about 15 words to caveat 2, so cut "Four things a security team must keep in mind" if it overflows.

## Earlier items
- 14 Nov item 2 (selection effect): **partly resolved**. Caveat 4 and the notes name it, but the slide body does not (item 2).
- 15 Nov item 4 (13-card base, assumed normal): base **resolved** (now 12, Arm 2). The assumed-normal framing is
  **superseded** by item 1 of this addendum.
- C5 (assumed-normal share): still open (65%).
