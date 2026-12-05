# Critique: apply-ready coding rule v2 and the 38-cell list (2026-11-14, recheck)

_Independent critic. Card text and input codes only; no model output read. Nothing edited except this file, the
critic line in `STATE.md`, one new row in `OPEN_QUESTIONS.md` and a handoff note._

## Method (reproducible)
- Inputs: `scenarios_v3_signals.json` SHA-256 `9bba3e7e...a5632fd` and `review_cards.json` SHA-256
  `5cc75a81...1943aa`. Both hashes are unchanged from my previous critique, so my earlier 109-sentence wording census
  still applies.
- My own `python3 -I` script (scratch area, not the modeler's recount) encodes the 38 rows of section 2.2. It
  asserts every old code in both arms and asserts 16 kept cells (the section 2.2a rows plus S05 D6.1, S16 D6.1,
  S19 D4.3, S01 D2.1, S09 and S13 D6.2). It then applies the list and recomputes totals, gap status, R11, bound
  changes and the arm difference.
- Full pass, both arms: every final M or R cell checked for a phrase that names its own signal, and every T4/T5
  card read in full (S01, S05, S06, S09, S10, S13, S15, S16, S19, S21, S23, S26, S28, S29).

## Verdict
**Ready to apply the 38 cells as listed.** Every count reproduces. One researcher sentence is needed (item 1), and
three text fixes are editorial. None of them changes a cell unless the researcher chooses to change one.

| # | Finding | Tag | Impact |
|---|---|---|---|
| 1 | **S23 D4.1 R [50, 100] is the only R cell with no explicit-unknown phrase that names its signal.** Rule (2) produces R only after an explicit unknown. On S23, the one unknown phrase ("target environment and data classes are not further detailed", BC) names D6.1 and D6.2 (T3). T7 cites "the lowest level the stated words certainly meet" for both S23 D4.1 (used as a floor, R) and S29 D4.3 (used as a point, S:25). | evidence-backed (quotes, rule text); which is right is opinion | Medium. Gap status unchanged (S23 is a gap card through D6.1 and D6.2). If recoded to S:50: R 4, S 100, evidenced 112 per arm, and S23's D4.1 high bound falls from 100 to 50 |
| 2 | **T4b's wording also fits S19 D1.1** ("The role-assumption credential mechanism is not further specified", CL; row 12 keeps M). The practice is consistent: a stated fact that meets only the 0 anchor is not treated as a "stated value" (S19 D1.1, S21 D4.1, S26 D4.1, S05 D4.1, S07 D4.1 are all M). But T4b does not say so. | evidence-backed (quotes, codes); second-coder risk opinion | Low-Medium (no cell change) |
| 3 | Disclosure: "eight cards became gap cards" is Arm 1 only (Arm 2: seven). "Their two 'broader privileges' sentences" misquotes S01, which reads "broader inventory of identity permissions". | evidence-backed | Low |
| 4 | "Restoration arrangement" gets two reasons. T2 lists "restoration arrangements" as a fact no signal scores. Section 2.4 (S10) and section 1.3(d) say recovery is fixed by BC under T4a, and D6.2 is coded from recovery sentences on S06, S09, S10 and S29. T4b also lists "no duration of" as an example, while section 2.4 puts S16 "No duration of retained rights" under T4a. | evidence-backed | Low (no cell change) |
| 5 | Section 2.2a, S26: "AG states the staging-to-production authorization". AG states only production ("allows access to a production database"); staging is stated in IW. | evidence-backed | Low |

## 1. Detail
**Item 1.** Evidence for keeping R [opinion]: T6 says R "when the value is still open". "High-privilege deployment
secrets" names a class, not actions. The researcher ruled R (Q102). Evidence against [evidence-backed]: rule text
1.1 has no route to R without an explicit unknown. The one-principle ruling (later than Q102) says an unknown opens
only the signal it names. And S29 D4.3 was given a point value by the same "lowest level" principle, although its
grant ("invoke specified resource-scoped cryptographic operations") is also open between the 25 and 50 rows of the
SPEC_v3 D4.3 table.
**Minimal fix:** the researcher either (a) confirms R and adds one sentence to rule (2) or T6, for example "a stated
fact that names a privilege class without the actions leaves the value open (R from the floor), even with no
unknown wording", or (b) recodes S23 D4.1 to S:50. Under (a), the paper should say why S29 D4.3's words fix its value.
Under (b), the step-5 checks become A/S/S0/M/R/NA 348/100/12/43/4/3 (Arm 1) and 331/100/12/60/4/3 (Arm 2), with
112 evidenced cells [evidence-backed, arithmetic on the script output]. Test that would settle it: report S23 D4.1
cell by cell in the blind second coding (add it to the section 7.2 named-cell list).

**Item 2. Minimal fix:** add to T4b: "the stated value must meet an anchor above 0; if it meets only the 0 anchor,
T5's last sentence applies (M)". Add S19 D1.1 to the named cells in section 7.2.

## 2. Checks requested [evidence-backed, script]
- **38 cells:** every old code matches in both arms, and every new code follows from the written tests and the
  rulings. Transitions: 19 A to M, 5 M to A, 3 S to R, 3 S0 to A, 2 R to S, 2 A to S0, and one each of A to R, S0 to
  M, A to S and S to A. Per signal: D1.1 12, D1.2 6, D6.2 5, D4.1 4, D4.2 3, D4.3 2, D5.3 2, D6.1 2, D2.2 1, D5.2 1.
  24 cards are touched, as listed.
- **Kept cells:** all 16 asserted codes match in both arms.
- **Full pass:** every final M/R cell other than S23 D4.1 has a phrase naming its own signal (rule (2)). I found no
  other cell off the list that the governing principle would change.
- **T4b:** S01 D4.1 S:25, S29 D4.1 S:25, S16 D6.1 S:75 and S28 D6.2 S:75 are all supported at the stated value.
  The contrast cases (the stated item's own extent is open) are S13 D4.1 and D4.3 R [25, 100] ("maximum allowed
  secret scope") and S09 D1.2 R [50, 100] ("Remaining validity period"). S16 D6.2 is A. T4b is applied
  consistently; the S19 wording gap is item 2.
- **T4a:** S26 D4.2 S:50 (item 5 is about the quote only), S06 workload and S10 are consistent.
- **Counts:** Arm 1 is 348/99/12/43/5/3, with 111 evidenced cells and 7 complete cards (S01 S03 S06 S10 S18 S24
  S29). Arm 2 is 331/99/12/60/5/3, with 111 evidenced cells and 3 complete cards (S06 S10 S29). Gap cards are 23 and
  27. Complete to gap is 8 cards in Arm 1 and 7 in Arm 2; S29 goes from gap to complete. The R cells are as
  listed. R11 precondition: S04 only. 25 cells raise a bound and 8 lower one. The arms differ only in the 17 "Not
  stated" D4.3 cells, before and after. All match the expected values.
- **Disclosure:** the numbers are correct: 19 = 17 + 2; four evidenced cells; 20 M and 4 R created; 5 M and 2 R
  removed; 33 bounds changed; complete cards 14 to 7 and 9 to 3. The only problems are in item 3.
- **Reconciliation cross-tab:** reproduces against `evidence-labels-ai.md` v3. FULL and complete: 3 (S18 S24 S29).
  FULL and gap: 7. PARTIAL and complete: 4 (S01 S03 S06 S10). PARTIAL and gap: 16. The clarification citations for
  S16, S20 and S28 are accurate.

## 3. Earlier items (critique 2026-11-14, final)
- **Resolved:**
  - item 1 (S01/S29), by Q109 option 3;
  - items 2 and 5 (counts, bounds), by the rewrite;
  - item 3, by the one-principle ruling (rows 29 to 31);
  - item 4, by T4b (S28) and T4a/T3 (S26);
  - item 6 (disclosure), all four points;
  - item 7 (reconciliation), list (a) to (g);
  - item 8, because T1b was removed and S08, S11 and S15 are now handled by T3;
  - item 10 (S08 dormancy), by a sentence added to T2.
- **Ruled, reason still opinion:** item 9 (S17/S18 D6.2). It is disclosed and in the second coding.
- **Still open:** P-066 (blind second coder) and C5 (68% of Arm 1 cells are A).
- **Self-correction:** my earlier critiques marked S23 D4.1 "resolved" (R [50, 100]). That verdict came before the
  one-principle ruling and does not hold under rule (2) as now written (item 1).

## 4. Independence
No employer, customer or internal content was used or found in the files read. No new source was used.
