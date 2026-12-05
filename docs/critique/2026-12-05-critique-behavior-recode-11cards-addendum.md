# Addendum: 11-card behavior recode (S23 added), final check (2026-12-05; post hoc, exploratory)

This addendum to `docs/critique/2026-12-05-critique-behavior-recode-10cards.md` supersedes that file's section 5 (direction) and section 6 (locations). Items L1-L8 there carry over, except where this file says otherwise.

**What I reviewed**
- The ruling "Q159/P-087 answered, S23 added" (DECISIONS.md).
- `results/2026-12-05-behavior-recode-11cards/`: README, `run.json`, `figures_11_vs_10.md`, `paper_figures_changed.md`, `nhimg_equality_check.txt`, and the saved CSVs.
- The rebuilt `results/2026-12-05-two-extremes-coding/`.
- The master `main.docx`, unchanged since the 10-card check (SHA-1 `e9ca971c…`).

**Method.** The crit10 scripts, copied to a scratch `crit11/` folder and repointed to the 11-card `before_inputs/`. I used `python3 -I` and my own code for v3, equal-weight, worst case, perturbations, minimum evidence, QWK points, shift-test points and the two extremes. v1, NHIMG, v2 and the intervals are recounts or reads from saved CSVs.

## A. Delta against the 10-card check

**A.1 Inputs.** [evidence-backed]
- Each scenario file differs from its pre-recode copy (= HEAD) in **66 cells**: D3.1-D3.3, A → M, on 11 cards in both arms. **S23 is the only addition** (6 cells per file); nothing else changed.
- Both NHIMG files still differ from HEAD only in the status note.
- Contract: `expected_outputs.json` reproduces on 60/60 rows in every field; the S23 likelihood upper bound moves to Very high in both arms. `perturbation_expected.json` reproduces in every field and is unchanged from the 10-card contract (eligible 14; 37/65, 24/65, 24/113). This is expected: S23 is a gap card, so it is not in the perturbation set.
- Counts, Arm 2: A 298 (58.4%), M 93 (18.2%), S 100, S0 12, R 4, NA 3. Arm 1: A 315, M 76.

**A.2 S23 per card.** [evidence-backed]

| Model | 10 cards | 11 cards | Source |
|---|---|---|---|
| v3 | Low–High, INVESTIGATE, gap | **Low–Very high**, INVESTIGATE, gap | own |
| Worst case | High, HIGH | **Very high, CRITICAL** | own |
| Equal-weight | Very low–Low, INVESTIGATE, gap | **Very low–Moderate**, INVESTIGATE, gap | own |
| v1 | Very low–Moderate, INVESTIGATE | **Very low–High**, INVESTIGATE | recount, `v2_baseline.csv` |

- No other card changes in any model.
- v3 is still resolved on 10 cards and flagged on 20 (7 at HIGH), with the same decisions on all 30 cards.

**A.3 Changed figures (mine against the implementer).**

| Figure | 10 cards | 11 cards (mine) | Implementer | Verdict |
|---|---|---|---|---|
| Table IV A / M | 301 / 90 | 298 (58%) / 93 (18%) | 298 / 93 | match (own) |
| Table XII v3: tests, upper raised, gap opened, decision | 301, 51, 33, 12 | 298, **41 (14%)**, 33 (11%), 12 (4%, all S29) | 298 / 41 / 33 | match (own) |
| Table XII v1 / EW / WC / v2 same inputs | 154,78,72 / 79,26,26 / 51 / 22,22,9 | 151 (51%), 78 (26%), 72 (24%) / 69 (23%), 26 (9%), 26 / 41 (14%) / 22 (7%), 22, 9 (3%) | same | own (EW, WC); recount |
| Worst case baseline | CRIT 20, HIGH 8 | CRIT 21, HIGH 7; HIGH or above 28 | same | match (own) |
| WC missing (up, down); moves | 30 (30, 0); HIGH→CRIT 21 | 26 (23%) (26, 0); HIGH→CRIT 17, INV→HIGH 6, MON→HIGH 3 | same | match (own; moves recount) |
| WC wrong: level; (up, down); false reassurance; escalation | 23/197; (11, 12); 12/99; 11/98 | 21/197 (11%); (9, 12); 12/99; **9/98 (9%)** | same | match (own; FR/esc recount) |
| EW wrong (up, down) | (11, 12) | **(11, 8)**; all 8 down moves from +25 values, each closing a gap | same | match (own) |
| All at once: v3 / EW / WC | 1 / 11 / 5 | 1 / 11 / **4** | same | match (own) |
| QWK v3 upper = worst case | 0.505 | **0.486** = 0.49 [0.08, 0.69]; below 2, above 14, exact 14 | 0.49 [0.08, 0.69] | match (own point; interval read) |
| tau-b worst case | 0.45 | 0.43 | 0.43 | read from file |
| v3 minus worst case; Holm p | −0.08; 0.65 | −0.06; 0.74 | same | read from file |
| Consensus inside v3 range | 28 | **28** | 28 | match (own); the 10-card handoff's 27 is now corrected |
| Worst-case exact category | 25/30 | **26/30 (87%)**: 21 trivial + 5 solved; not achievable S01 S13 S26 S29 | 26/30 | match (own) |
| Floor check, v1 upper below High tag22 / main19 / strict7 | 15 / 12 / 4 | **14** / 11 / 3 | 14 | match (recount); v3 9 and NHIMG 11 unchanged |
| Table XXI worst case: primary; ties lower; S29 gap; 2+ apart; flagged out | 0.50; 0.39; 0.43; 0.50; 0.66 | 0.49; 0.39; 0.41; 0.48; 0.66 | primary only | read from aggregates |

**Unchanged, re-checked with own code:**
- Table IX v3 column and EW range rows (29/56, 10/56);
- v3 exact category 7/10;
- Table XI (55/175 and every row);
- minimum evidence (10/10, mean 2.50, decision kept 9/10, 7 of 10 with capability, 5 and 4 essential);
- v3 F4b gap opened 18/83;
- v3 lowest QWK 0.429.

**NHIMG equality:** `nhimg_baseline.csv` is byte-identical, all 1,312 NHIMG perturbation rows are equal, the lowest-end QWK is 0.2571, the margin is +0.17, and the C2 row reads 0.0228 / Holm 0.0456.

**Two extremes:** my N and M inputs equal the implementer's on all 510 cells. v3, equal-weight and worst case match on 90/90 results each. The group counts and card lists are unchanged from the 10-card build, as they must be, because N and M do not depend on the recode: v3 9/9/21/0, EW 28/28/2/0, WC 9/21/9/0, NHIMG 9/15/15/0, v1 27/27/3/0, privilege only 13/13/17/0, v2 shared 3/3/27/0. NHIMG N = F3-N-b on 30/30.

**No mismatches.** Both 10-card mismatches (L3) are now right in the implementer's outputs: 28 and 26/30.

## B. The two values the implementer did not report

1. **V-G, v2's own rule on its complete cards (Arm 1).** Recount from `v2-on-v3-inputs/java/output/v2ref_report5_protocol_rows.csv` and `v2ref_baseline_both_arms.csv`:
   - complete cards: S01, S06, S10, S18, S29 (5);
   - own rule: **24/27 (89%)**, up 7 and down 17;
   - shared rule: **10/27 (37%)**, up 7 and down 3.
   - Both are unchanged from the 10-card run; S23 is not a complete card. Own policy on all 30 cards in Arm 2: 24/103 (23%), also unchanged.
2. **Shift test, under minus over (G6, F4-dim, Arm 2, 63 pairs; privilege only 20; NHIMG 52).** Intervals are from `pattern-tables/tables/pattern_effects_by_model.csv`; I recomputed the points for v3, EW and WC with my own code.

| Model | Point [95% CI] | 10-card value | Paper (original) |
|---|---|---|---|
| v3 | **+0.24 [0.03, 0.45]** | +0.24 [0.03, 0.45] | +0.25 [0.06, 0.46] |
| Equal-weight | **−0.06 [−0.20, 0.07]** | −0.11 [−0.27, 0.05] | −0.10 |
| v1 | **−0.11 [−0.26, 0.03]** | −0.11 [−0.26, 0.03] | −0.11 |
| Worst case | **+0.10 [−0.07, 0.25]** | +0.06 [−0.11, 0.23] | +0.02 |
| NHIMG-based | +0.10 [−0.04, 0.24] | same | same |
| Privilege only | −0.05 [−0.32, 0.21] | same | same |

v3 is still the only model whose interval excludes zero. V-E's "for v1 and the equal-weight average the pattern reverses in the point estimates (both intervals include zero)" still holds.

## C. Boundary rule rerun ("use" includes access or retrieval by others)

[evidence-backed for the quotes; the reading is mine. I am not blind to the outputs.]

- **Selected:** the 11 ruled cards.
  - Use or access by others stated unknown: S02, S05, S17, S22, S23, S24.
  - Record of use not supplied: S03, S08, S19, S21, S30.
- **Absence wording, stays A:** S01, S04, S06, S07, S09, S10, S11, S13, S15, S16, S18, S20, S25, S26, S27, S28, S29. S10 and S11 state the activity. S15 uses "No ... subsequent token use ... is established", which is the no-evidence form, like S25.
- **Borderline: two cards remain.**
  - **S14**: "Execution of the defective cleanup operation against the archive has not been verified." The researcher ruled this out: it is about whether an operation ran. That is a judgment, and I accept the ruling as a line that can be stated. The paper's rule sentence does not state that line, so a blind coder could still disagree.
  - **S12 (new; I missed it in the 10-card check):** "The record does not establish persistence, a continuing attacker session, or external distribution of the returned information." "Does not establish ... a continuing attacker session" is the same form as S23 and S24, and an attacker session is use by others. S12 differs in that its behavior is already observed and stated (D3.2 S:50). A coder could still read D3.1 and D3.3 as missing.
  - **Sensitivity** (own code, Arm 2): adding S12, S14 or both changes no v3, worst-case or QWK figure (v3 resolved 10; upper QWK 0.486; consensus in range 28). Only S14 moves equal-weight (MONITOR_REMEDIATE → INVESTIGATE with a gap).
- **Result:** exactly the 11 cards, except for S12 and S14. Neither changes any reported figure except one equal-weight decision (S14). [opinion] This is defensible as it stands. A short phrase in `arm-coding-rule-v2.md` 2.4, for example "S12: the activity is observed and coded; the open question is its continuation, not whether it happened", would close it. No new proposal or question.

## D. Direction of the post-hoc effect, updated to 11 cards

[evidence-backed. Original = committed pre-recode inputs.]

**Unchanged by construction.**
- v3 lowest-end QWK 0.43 and below 18 of 30.
- C2 against NHIMG (+0.17, Holm p 0.046), v1, equal-weight and privilege only.
- All NHIMG figures, v3 decisions, and the floor-check v3 misses (9 of 22).

**Toward the experts.**

| Figure | Original | 10 cards | 11 cards |
|---|---|---|---|
| v3 upper end = worst case, QWK | 0.46 | 0.50 | **0.49** |
| Consensus inside v3 range | 26 | 28 | **28** |
| Equal-weight upper QWK | 0.04 | 0.10 | 0.10 |
| v1 upper QWK | 0.10 | 0.18 | 0.18 |
| v1 upper end below High (breach-like) | 20 of 22 | 15 | **14** |

- Worst-case tau-b: 0.36 → 0.45 → 0.43.
- S23 is the one step that moved the upper-end QWK down (consensus High; v3 upper and worst case now Very high). The net change from the original is still upward (+0.03).

**In v3's favour by denominator.** "Exact level recovered" 58% (7/12) → 70% (7/10): unchanged by S23.

**Against v3.**
- v3 minus worst case: −0.03 (p 0.89) → −0.08 → **−0.06 (p 0.74)**.
- Shift-test lower bound: 0.06 → 0.03.
- Resolved cards: 12 → 10.
- v2 own policy on the same inputs: 28% → 23%.

**Worst case itself.**
- Exact category: 77% → 87% (23 → 26 of 30).
- Missing-decision rate: 33% → 23%.
- Flagged-out QWK: 0.61 → 0.66.

[opinion] The net picture is as in the 10-card check. The tested claims are untouched, the descriptive "worst signal" reading is slightly stronger, and the abstract's 70% rises for a mechanical reason. S23 trimmed the upper-end gain (0.50 → 0.49) rather than adding to it.

## E. Final paper locations (11 cards), against the current master

Same numbering as section 6 of the 10-card critique. Each old string is the exact accepted text of `main.docx` (SHA-1 `e9ca971c…`, the same master the 10-card list was checked against). **[opinion]** marks wording proposals. "Holds" means checked and unchanged. Column order of Table IX: v3, NHIMG-based, v1, Equal-weight average, Privilege only, Worst case, v2 (own data), v2 (same inputs). New items carry a letter (34a, 86a).

**Abstract**
1. "For v3, the exact level was recovered on 58% of the scenarios it resolves" → "For v3, the exact level was recovered on 70% of the scenarios it resolves".
2. Holds: "one missing fact changed the decision in 23% to 34% of tests, and one blurred fact in 9% to 31%"; "about 3 of its 17 signals"; "for the two averaging models, never"; "the averaging models never reached an urgent decision". Worst case at 23% is still inside the 23%–34% band.

**I-B**
3. "v3 does this on 18 of the 30 scenarios" → "v3 does this on 20 of the 30 scenarios".

**III-B**
4. **[opinion]** "wording that no anomaly or misuse is described, reported or evidenced leaves them assumed normal. Section III-D shows the rule on one of the cards." → "wording that no anomaly or misuse is described, reported or evidenced leaves them assumed normal. Other wording about whether misuse or another event happened is neither scored nor treated as unknown. Section III-D shows the rule on one of the cards."
5. "65% (331/510) of signals are assumed normal" → "58% (298/510) of signals are assumed normal". "only 3 of the 30 cards" holds.
6. Table IV, row "A  Assumed normal": "331 (65%)" → "298 (58%)".
7. Table IV, row "M  Missing": "60 (12%)" → "93 (18%)".

**III-D**
8. **[opinion]** "says the record of its use is unknown" → "says its use is unknown". The rest of round 6a holds.

**IV-A**
9. "Source: results/2026-11-14-v2-baselines/ (perturbation_runs.csv)." → "Source: results/2026-12-05-behavior-recode-11cards/baselines/ (perturbation_runs.csv)." Table VIII rows hold.

**IV-E**
10. "with 430 automated tests" → "with 442 automated tests".
11. "matched all 21,444 test rows" → "matched all 20,828 test rows".

**V-A**
12. "v3 resolves 12 of 30 cards to a single level, the NHIMG-based model 3, v1 10, the equal-weight average 16 and privilege only 12" → "v3 resolves 10 of 30 cards to a single level, the NHIMG-based model 3, v1 10, the equal-weight average 11 and privilege only 12".
13. "six of its 18 flagged cards (Table XXII) are already at HIGH" → "seven of its 20 flagged cards (Table XXII) are already at HIGH".
14. "the equal-weight average's baseline never exceeds Low at either end" → "the equal-weight average's lowest level never exceeds Low". The old sentence is false: the upper level is Moderate on 10 cards. **[opinion on wording]**

**Table IX**
15. Row "Missing, range opens", v3: "72% (43/60)" → "70% (32/46)".
16. Same row, Equal-weight average: "42% (32/77)" → "52% (29/56)".
17. Same row, v2 (same inputs): "72% (36/50)" → "64% (23/36)".
18. Row "Missing, decision changed", Equal-weight average: "29% (32, 0)" → "26% (29, 0)".
19. Same row, Worst case: "33% (37, 0)" → "23% (26, 0)".
20. Row "Wrong, level changed", Worst case (6th cell): "13%" → "11%".
21. Row "False reassurance", Worst case: "11% (11/99)" → "12% (12/99)".
22. Row "Unnecessary escalation", Worst case (6th cell): "14% (14/98)" → "9% (9/98)". Do not change the v3 cell with the same text.
23. Row "Exact category from evidence alone", v3: "58% (7/12)" → "70% (7/10)".
24. Same row, Equal-weight average: "0% (0/16)" → "0% (0/11)".
25. Same row, Worst case: "77% (23/30)" → "87% (26/30)".
26. Same row, v2 (same inputs): "60% (6/10)" → "75% (6/8)".
    - All other cells hold.

**Table X**
27. v3 Wrong: "9, 24" → "9, 23".
28. v1 Wrong: "17, 8" → "17, 0".
29. Equal-weight Missing (cell "32, 0"): → "29, 0".
30. Equal-weight main moves: "MON→INV 21; LOW→INV 11" → "MON→INV 18; LOW→INV 11".
31. Equal-weight Wrong: "10, 12" → "11, 8".
32. Worst case Missing (cell "37, 0"): → "26, 0".
33. Worst case main moves: "HIGH→CRIT 21; INV→HIGH 13; MON→HIGH 3" → "HIGH→CRIT 17; INV→HIGH 6; MON→HIGH 3".
34. Worst case Wrong: "14, 11" → "9, 12".
34a. Note under Table X: "for the equal-weight average all 12 downward moves came from over-reported values" → "for the equal-weight average all 8 downward moves came from over-reported values". The rest of the sentence holds: each move closes a range.

**V-B text**
35. "(77% against 72%)" → "(77% against 70%)".
36. "(43% against 30%)" → "(46% against 30%)".
37. "the two opened a range equally often (19% and 20%)" → "the two opened a range about equally often (22% and 20%)". The figures are evidence-backed; "about" is **[opinion]**.
38. "it changed 28% (own policy) to 29% (shared policy) of decisions" → "it changed 23% (own policy) to 29% (shared policy) of decisions".

**V-C** (items 39-56 are unchanged from the 10-card list; re-verified)
39. "v3 decision changes per signal on its 12 resolved cards (missing, blurred and wrong tests)" → "... on its 10 resolved cards ...".
40. Target criticality: "12", "6/12", "5/12", "7/20", "41% (18/44)" → "10", "5/10", "4/10", "6/17", "41% (15/37)".
41. Permission depth: "10", "5/10", "5/10", "5/20", "38% (15/40)" → "8", "4/8", "4/8", "4/16", "38% (12/32)".
42. Asset consequence: "12", "3/12", "2/12", "4/23", "19% (9/47)" → "10", "3/10", "2/10", "2/19", "18% (7/39)".
43. Least-privilege gap: holds.
44. Credential leakage: "3", "1/3", "1/3", "2/6", "4/12" → "1", "1/1", "1/1", "1/2", "3/4".
45. Boundary crossing: "4", "1/4", "1/4", "1/7", "3/15" → "3", "1/3", "1/3", "1/6", "3/12".
46. Credential mechanism: "4", "0/4", "0/4", "0/5", "0/13" → "2", "0/2", "0/2", "0/2", "0/6".
47. **[opinion]** The note "Other signals were stated on at most two resolved cards." (as in the 10-card list).
48. "Across v3's tests on its 12 resolved cards, 29% (65/226) changed the decision." → "Across v3's tests on its 10 resolved cards, 31% (55/175) changed the decision."
49. "(30%, 27/91) is not ahead of capability (38%, 28/74)" → "(29%, 22/76) is not ahead of capability (40%, 25/63)".
50. "changed the decision in 0 of 16 tests" → "changed the decision in 0 of 6 tests".
51. "On all 12 resolved cards, two or three verified facts (mean 2.4)" → "On all 10 resolved cards, two or three verified facts (mean 2.5)".
52. "They kept the decision itself on 11 of 12" → "They kept the decision itself on 9 of 10".
53. "and capability evidence in 8 of 12" → "and capability evidence in 7 of 10".
54. "Target criticality was essential on 6 cards and permission depth on 5" → "Target criticality was essential on 5 cards and permission depth on 4".
55. "the mean was 2.4" → "the mean was 2.5".
56. "it was possible from evidence alone on 7 of 12 cards, with 3 or 4 facts. On the other 5 it needed 14 or 15 inputs" → "it was possible from evidence alone on 7 of 10 cards, with 3 or 4 facts. On the other 3 it needed 14 or 15 inputs".

**V-D, Table XII and text**
57. Row v3: "331", "21%", "15%", "4% (all S29)" → "298", "14%", "11%", "4% (all S29)".
58. Row v1: "331", "56%", "24%", "22%" → "298", "51%", "26%", "24%".
59. Row Equal-weight: "331", "39%", "13%", "13%" → "298", "23%", "9%", "9%".
60. Row Worst case: "331", "21%", "n/a", "21%" → "298", "14%", "n/a", "14%".
61. Row "v2 (same inputs)†": "331", "12%", "12%", "3% (all S01)" → "298", "7%", "7%", "3% (all S01)". Privilege only holds.
62. "raised the upper level in 21% of 331 tests and opened a gap flag in 15%" → "raised the upper level in 14% of 298 tests and opened a gap flag in 11%".
63. "against 16 of 30 for the equal-weight average 9 of 30 for v1" → "against 11 of 30 for the equal-weight average, 9 of 30 for v1" (the comma is **[opinion]**).
64. "With 65% of facts assumed normal" → "With 58% of facts assumed normal".

**V-E**
65. "+0.25 [0.06, 0.46] for v3" → "+0.24 [0.03, 0.45] for v3". The rest holds (section B).

**V-F**
66. Table XIII, row "Worst case": "0.46 [0.05, 0.67]" → "0.49 [0.08, 0.69]"; "4/13" → "2/14"; "−0.03; 0.89" → "−0.06; 0.74".
67. "The consensus fell inside v3's range on 26 of 30 scenarios." → "The consensus fell inside v3's range on 28 of 30 scenarios."
68. "v3's own upper end (worst case) agreed slightly better (0.46)" → "v3's own upper end (worst case) agreed slightly better (0.49)".
69. "(tau-b 0.63 against 0.36)" → "(tau-b 0.63 against 0.43)".
70. "while v1's stayed below High on 20" → "while v1's stayed below High on 14".

**V-G**
71. "On the 7 cards where none of the facts v2 reads is missing or partial, its own rule still changed 71% (29/41) of missing tests, against 27% (11/41) under the shared rule." → "On the 5 cards where none of the facts v2 reads is missing or partial, its own rule still changed 89% (24/27) of missing tests, against 37% (10/27) under the shared rule."

**VI**
72. "pinned the exact level on only 7 of 12" → "pinned the exact level on only 7 of 10".
73. **[opinion]** "about two-thirds of inputs rest on it" → "about three-fifths of inputs (58%) rest on it".
74. "(0.43 to 0.46, tentatively)" → "(0.43 to 0.49, tentatively)".

**VII**
75. **[opinion]** "two-thirds of the inputs were not mentioned" → "three-fifths (58%) of the inputs were not mentioned".
76. "on 8 of 12 cards, capability evidence, guaranteed at least the current priority, but fixed the exact level on only 7 of 12" → "on 7 of 10 cards, capability evidence, guaranteed at least the current priority, but fixed the exact level on only 7 of 10".

**VIII**
77. "65% of inputs are assumed normal" → "58% of inputs are assumed normal".

**X**
78. "fell to 28% on the same inputs" → "fell to 23% on the same inputs". Which policy to cite is **[opinion]**.

**Appendix A**
79. "src/test/: 430 automated tests" → "src/test/: 442 automated tests".
80. Table XVI: add rows for `results/2026-12-05-behavior-recode-11cards/` and `results/2026-12-05-two-extremes-coding/`, with their commits once committed (none yet).
81. **[opinion]** Table note: "the behavior conditions at 100 describe confirmed misuse, which the coding rule does not score (Section III-B)". Holds if item 4 is applied; otherwise → "... which no card states".
82. **[opinion]** A-D: no change if item 4 is applied; otherwise add the event sentence after "and not-applicable signals follow the specification."

**Table XIX**
83. Worst case: "27 of 30 cards at HIGH or above; QWK 0.46" → "28 of 30 cards at HIGH or above; QWK 0.49". The other rows hold.

**Appendix B**
84. Table XXI, Worst case column:
    - "Primary" "0.46" → "0.49";
    - "Ties to lower level" "0.35" → "0.39";
    - "S29 as a gap card" "0.38" → "0.41";
    - "2+ levels apart left out (1)" "0.46" → "0.48";
    - "Flagged cards left out (7)" "0.61" → "0.66".
    - The other columns and the legend hold (Holm p for worst case 0.74, 0.11, 0.81, 0.81, 0.21).
85. "It did so on 18 of the 30 scenarios: 12 end at INVESTIGATE and 6 are already at HIGH" → "It did so on 20 of the 30 scenarios: 13 end at INVESTIGATE and 7 are already at HIGH".
86. Table XXII: insert "S03 | High to Very high | HIGH" after the S02 row, and "S24 | Moderate to High | INVESTIGATE" after the S23 row.
86a. Table XXII, row "S23", range cell "Low to High" → "Low to Very high". The S09 row has the same "Low to High" cell and holds.
87. "Source: results/2026-11-14-v2-v3-detail/ (expected outputs, recoded inputs)." → "Source: results/2026-12-05-behavior-recode-11cards/v3-detail/ (expected outputs, recoded inputs)."

**Coding-rule document `docs/research/arm-coding-rule-v2.md`**
- Items 88-91 and 94: as in the 10-card list.
92. The 2.4 entries to annotate "D3.1-D3.3 missing (2026-12-05)" are now 11: the ten in the 10-card list plus S23, "\"does not establish that an external actor successfully retrieved the secret\" (event).".
93. S14 ("- **S14**: \"has not been verified\" (event)."): add the ruling's reason (whether an operation ran, not use). **[opinion]** For S12 ("does not establish persistence, a continuing attacker session, or external distribution" (events).), add that the activity is observed and coded, so only its continuation is open.

**Reference pack**
95. As in the 10-card list. The contract counts are unchanged by S23.

**Not caused by the recode:** "Practicum report, November 2026"; "Accessed: [date]".

## F. Earlier items

- **L1** (S23 boundary): **resolved** by the "S23 added" ruling; verified in section A.1. Q159 and P-087 are answered by the researcher. S12 is newly named, with no figure effect (section C).
- **L3** (two figure mismatches): **resolved** in the 11-card outputs (28 and 26/30).
- **Still open:** L2 (direction; updated in section D), L4 (dangling table note; items 4 and 81), L5 (coding-rule document), L6 (locations; replaced by section E), L8 (nothing committed; no SHA).
- **Self-critique:** the 10-card boundary check missed S12's "does not establish ... a continuing attacker session".
