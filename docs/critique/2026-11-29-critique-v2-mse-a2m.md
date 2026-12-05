# Critique: v2 (reference) on the v3 inputs, minimum evidence and assumed normal to missing (2026-11-29)

**Reviewed:** `results/2026-11-29-v2-on-v3-inputs-mse-a2m/` (README, run.json, all CSVs), handoff
`docs/context/handoffs/2026-11-29-java-implementer-v2-on-v3-inputs-mse-a2m.md`, researcher instruction (last entry,
`DECISIONS.md`), the six-model MSE run `results/2026-11-14-v2-coverage-completion/` (`mse_counts.csv`,
`MseAnalysis.java`), and the text of `docs/research/ieee/main.docx` (abstract, Tables IV and VII, Section V-G).
Post hoc and exploratory; verification on development cards S01-S30, not validation.

**Scope note.** Instruction for this task: write only this file. STATE.md, the handoff note, OPEN_QUESTIONS.md and
DECISIONS.md were **not** updated; the main session should record this critique.

**How the numbers were produced.** I wrote an independent calculator
(`<scratchpad>/mse29/chk.py`, run with `python3 -I`). It reads only `scenarios_v3_signals_v2.json` and applies the
F17/F18 mapping, the Report 5 MAX rules and matrix, and both policies. It does not call or copy the Java code or the
implementer's recount script. For MSE: units are the 17 v3 signals; selectable = S, S0, R (plus A in the
assumption-inclusive variant); every non-kept S/S0/R/A cell becomes M; NA kept; exhaustive by size; all tied sets
kept; eligible = baseline low = high. For assumed normal to missing: each A cell is set to M (F3a), and all A cells of a
card at once (F3b). Rows where D4.3 is the only changed cell are excluded.

## Summary of issues (ranked by impact on the paper)

| # | Rank | Issue | Tag |
|---|---|---|---|
| 1 | Must-fix | Paper V-G says "the 7 cards it resolves"; v2 resolves **10**. The 7 are the cards with no uncertain signal that v2 reads. The error goes back to my own 2026-11-28 critique | evidence-backed |
| 2 | Should-fix | Table VII v2 row must use the shared policy; under v2's own policy the caption "Every decision change in this test was upward" would be false (42 of 51 changes go down) | evidence-backed |
| 3 | Should-fix | Run not committed (run.json: base `18063ab`, dirty tree). Commit it before the paper cites these numbers, as was done for `18063ab` | evidence-backed |
| 4 | Minor | The README comparison table gives floor counts for v1 (8/10), equal-weight (14/16) and worst case (0/30) without the trivial (size-0) cards; the paper's convention counts them (worst case exact 23/30 = 19 trivial + 4). This does not affect v2 (0 trivial) | evidence-backed |
| 5 | Minor | Abstract "for every model, a few facts": for worst case the floor needs **zero** facts (30/30 trivial); "a few" is vacuous there | evidence-backed + opinion |

## Verification (all match the Java outputs)

1. **Eligible cards** [evidence-backed]. v2 resolves 10/30 in both arms: S01 S03 S06 S10 S14 S17 S18 S24 S29 S30.
   Arm 1 and Arm 2 baselines are identical on 30/30 cards.
2. **MSE, evidence only** [evidence-backed]. Floor: 10/10 achievable, 0 trivial, sizes 1-2, mean 1.8. Size 1 on S01
   (any of D4.1, D5.1, D6.1) and S24 (D5.1 or D5.2). Exact: 6/10, sizes 2-3, mean 2.33; not achievable on S01 S03
   S24 S29. Essential units, floor: D6.1 5, D4.1 4, D2.1 1, D2.3 1, D6.2 1. Exact: D6.1 5, D4.1 3, D6.2 3, D2.1 1,
   D2.3 1. Assumption-inclusive: the floor is the same; exact is 10/10, sizes 2-16, mean 7.7. The number of tied sets
   per card equals `v2ref_mse_cards.csv` (for example, floor S01 3 sets, S18 3, S14 1). Arm 1 equals Arm 2 for every
   target and rule.
   **Method match** [evidence-backed]. Same `MseAnalysis` class as the six-model run. Same selectable provenances
   (`selectableProvenance`: S, S0, R; A only when assumptions are allowed; M and NA never). Same eligibility (line
   117), same targets (floor `low >= level`; exact `low = high = level`) and the same exhaustive search by size. D4.3
   is selectable when evidenced but unread, so it can never be in a minimum set. Cells a model does not read were
   handled the same way for the other models (for example privilege only). The only visible effect is on the
   selectable-unit mean (5.4), which is not reported in the paper.
   **Floor guarantee** [evidence-backed]. The Report 5 matrix does not decrease in either axis, and the low pass sets
   unknowns to 0. So a floor found this way holds whatever the other inputs are, as it does for v3.
3. **Assumed normal to missing** [evidence-backed]. Arm 2 has 331 A cells, none of them D4.3, so 331 tests. Arm 1 has
   348 rows; the 17 D4.3-only rows are excluded, leaving 331 tests.
   - Shared policy: upper level raised 40 (12%); gap flag opened 40 (12%); decision changed 9 (2.7%), all up, all on
     S01; all at once 1/30 (S01, up).
   - Own policy: upper 40; flag opened 71 (21%); decision changed 51 (15%): 9 up (S01); 42 down (S03 11, S06 10,
     S10 10, S18 11). All at once 5/30 (1 up, 4 down).
   - The lower level never moves and the upper level never falls (asserted on every row). The two arms are identical.

**Verdict on the implementer's choices** [opinion]. D4.3 handling, the 331 denominator and the reading of the
own-policy down-moves are correct. The down-moves are v2's action rule: a complete card goes to INVESTIGATE once any
signal is unknown. They are not a change in risk.

## Item details

**1. "7 cards it resolves" (must-fix)** [evidence-backed]. V-G says: "On the 7 cards it resolves, its own rule still
changed 71% (29/41) …". In fact v2 resolves 10 cards. The 7 (S01 S03 S06 S10 S18 S24 S29) are the cards with no
missing or partial fact among the 16 signals v2 reads. My recount: 29/41 own and 11/41 shared on those 7 cards. On the
10 resolved cards the figures are 29/50 and 17/50. Table IV already uses the 10 cards ("range opens" 36/50), so the
paper contradicts itself. The mislabel started in my 2026-11-28 critique (lines 141-142 and 207), which I correct
here. The figures are right; only the label is wrong. Evidence against this being an error: none. "Complete" here
differs from the paper's "3 of 30 cards have no missing or partial fact" only because v2 does not read D4.3, which is
M on 17 Arm 2 cards.
Fix text: "On the 7 cards where none of the facts v2 reads is missing or partial, its own rule still changed 71%
(29/41) of missing tests, against 27% (11/41) under the shared rule."

**2. Policy for the Table VII row (should-fix)** [evidence-backed]. Every other row uses the shared policy, and the
caption says all changes were upward. That holds for v2 only under the shared policy (9 up, 0 down). Use the shared
policy. If the own policy is mentioned at all, put it in a footnote [opinion: leave it out; it repeats the V-G point].

**3. Provenance (should-fix)** [evidence-backed]. Input SHA-256 matches the 2026-11-14 run (`cdf2f008…`). The code and
results are untracked. The paper cites commits for the other runs (section 2.6), so it needs a commit here too.

**4 and 5 (minor).** The six-model `mse_counts.csv` Arm 2 floor rows, counting trivial cards: v1 2 trivial + 8 =
10/10; equal-weight 2 + 14 = 16/16; worst case 30 trivial; v3 12/12; privilege only 12/12; NHIMG-based 3/3; v2 (same
inputs) 10/10. So the floor was met on every resolved card of every model. On the same inputs, the abstract
sentence is now true for all seven models [evidence-backed]. For worst case it holds with zero facts, and v1 and the
equal-weight average have two zero-fact cards each [opinion: acceptable as written; optionally say "a few facts, at
most four,"].

## Answer to the researcher's question 4

- **Abstract** [evidence-backed + opinion]: fair on the same inputs. v2 needs 1-2 facts on all 10 of its resolved
  cards. Nothing needs to change. One reading to keep in mind: the claim is about the risk level, not the decision.
  Under v2's own policy the decision on an incomplete card is INVESTIGATE whatever the level.
- **Table IV, "Exact category from evidence alone", v2 (same inputs) column:** `60% (6/10)`. This is the same
  convention as v3's `58% (7/12)` and v1's `0% (0/10)`. MSE targets are levels, so the cell does not depend on the
  policy.
- **Table VII (assumed normal to missing; the researcher's "Table VI"), new row after Worst case, shared policy:**
  `v2 (same inputs)†` | `331` | `12%` | `12%` | `3% (all S01)`. † = post hoc, shared policy; use the same mark as
  Table VIII. The caption "Every decision change in this test was upward." still holds.
- Optional text (V-D paragraph after Table VII): "… against 16 of 30 for the equal-weight average, 9 of 30 for v1 and
  1 of 30 for v2 (same inputs, post hoc)."

## Earlier items
- 2026-11-28 v2-on-v3-inputs critique: the claim that v2 resolves 7 cards is **retracted** (item 1 above). Its other
  findings stand. This run fills the two "–" gaps it left open.
