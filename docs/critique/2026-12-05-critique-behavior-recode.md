# Critique: behavior recode and rerun of 2026-12-05 (post hoc, exploratory)

**Reviewed.**
- The ruling: DECISIONS.md "Researcher rulings 2026-12-05" and Q154.
- The two input files and their `before_inputs/` copies.
- `docs/nhi-v3-reference/data/review_cards.json` and `docs/research/arm-coding-rule-v2.md` (T1, T2, §2.4).
- The implementer's run, `results/2026-12-05-behavior-recode/`: `run.json`, `README.md`, `paper_numbers_before_after.csv`, `before_after/` and every subfolder used below.
- The implementer's handoff `docs/context/handoffs/2026-12-05-java-implementer-behavior-recode.md`.
- The accepted text of `docs/research/ieee/main.docx`. I took `word/document.xml` and dropped `w:del` and `w:moveFrom` content. The file is dated 2026-12-02 and its SHA-1 is `866965c4…`, identical to `main copy 2.docx`.

**Method.** I worked in a scratch folder outside the repository, with `python3 -I`, and wrote my own code.
- **v3:** I imported `bounds`, `decide`, `evaluate` and `run` from the unchanged `docs/nhi-v3-reference/reference/nhi_v3_reference.py`. I never used its `load()`, which reads the old file.
- **Equal-weight and worst case:** I wrote these from `docs/research/baselines.md` (B2, B3), not from the implementer's cross-check code.
- **Perturbation families:** I implemented F1 (missing), F4a (blurred), F4b (wrong ±25), F3a and F3b (assumed normal to missing, one at a time and all at once), F2 and F4-dim myself. They follow the definitions in the paper and the coverage-completion proposal.
- **Minimum evidence:** exhaustive search, with evidence-only selectable codes S, S0 and R.
- **QWK:** my own quadratic-weighted kappa. The inputs were my own model levels and the per-card consensus column of `unanchored-expert-agreement/output/card_by_card_consensus_and_models.csv`. I read no raw ratings.
- **NHIMG-based, v1 (Java code name `v2`), privilege only and v2 on v3 inputs:** I did not re-implement these. I recounted them from the saved Java CSVs, and each such figure is marked "recount".
- **Bootstrap intervals and Holm p:** taken from the saved outputs, not recomputed.

**Coordinator note received during this review.** The implementer is now recoding `scenarios_v3_signals.json` and regenerating `expected_outputs.json` and `perturbation_expected.json`, by researcher ruling. At the end of this review the three files showed as modified (old file SHA-256 now `4a4d684b…`, was `9bba3e7e…`). `scenarios_v3_signals_v2.json` (`05be5a3d…`) and the reference code have no diff against HEAD, so my recomputation is unaffected. **That sync step has not been checked here and needs its own check** (item B6).

## Summary table (ranked by impact on the paper's conclusions)

| # | Issue | Impact | Tag |
|---|---|---|---|
| B1 | The paper's written coding rule (III-B clause 4) and its worked example (III-D, Table VI, its paragraph and Table VII) now contradict the data. The rule says event wording is "neither scored nor treated as unknown", yet S17's "actual usage ... is not specified" is now coded missing. `arm-coding-rule-v2.md` T2 and §2.4 say the same as the old text | High: the method section describes a rule that does not produce the inputs | evidence-backed |
| B2 | The ruling's line is narrower than its own wording test. S02 uses the same "record does not establish whether ..." form as S24 about use of the secret. Six more cards use counted unknown forms about misuse. Extending the ruling to them would change v3 on S29 (its only card below INVESTIGATE) and S26, and would drop v3 resolved cards from 11 to 9 | High: post-hoc line-drawing that affects headline claims | evidence-backed (text, counts); opinion (which reading is right) |
| B3 | About 60 paper figures and sentences are now stale, including the abstract, I-B, V-A to V-G, VI, VII, VIII, Tables IV, VI, VII, IX to XIII, XIX, XX, XXI and Appendix A. The list is in section 4 | High for the submission, low for the conclusions: directions and rankings hold | evidence-backed |
| B4 | Figures the implementer missed or left unverified, all now resolved: "19% and 20%" becomes 22% and 20%; "decision kept on 11 of 12" becomes 10 of 11; v1 S17 is now Low to High (not Low to Moderate); worst case reaches HIGH or above on 28 of 30 (not 27); the abstract blurred range is now 10% to 31%; the flagged-out worst case is 0.62; the cross-check covers 21,208 rows; mean 2.45 rounds to 2.5 | Medium | evidence-backed |
| B5 | Equal-weight no longer "never exceeds Low" (S05, S17, S22 now reach a Moderate upper end), and v1's S17 upper end is now High. "Never issues HIGH or CRITICAL" still holds for decisions under every family I ran | Medium: the qualitative averaging story stays, but one sentence is false | evidence-backed |
| B6 | Reproducibility state: the run is uncommitted on a dirty tree. Three wrapper scripts cited in Appendix A do not compile. The old-input contract is being synced in parallel (unchecked). The `diff_cells.csv` claim of "every changed cell" is not true for 26 files whose row counts changed | Medium for reproducibility; no reported number affected | evidence-backed |
| B7 | Four regression assertions in the v2-on-v3 script were replaced by a print, so the script no longer guards anything | Low: my own recount matches the printed values | evidence-backed |
| B8 | Worst-case S17 action text changed from "Fix now, as top priority" to "Contain now, then fix" with no level or decision change | Low: not a reported figure | evidence-backed |

## 1. Input diff and consistency of the ruling

**1.1 The diff is exactly the ruling.** [evidence-backed]
- `before_inputs/` copies equal HEAD (SHA-256 `cdf2f008…` and `7ab683d1…`).
- A recursive JSON diff of the scenario file finds exactly 24 changed leaves. All are `prov` A to M on D3.1–D3.3 for S05, S17, S22 and S24, in both arms. `value` stays 0, which is irrelevant for M because R9 sets [0, 100].
- No other key changed. S01, S08 and S21 are unchanged.
- The NHIMG file has exactly 6 changed leaves: usage code and parts on S05 (`2p` [use] to U []), S17 (`4` [unused] to U []) and S22 (`2p` [use] to U []). S24 was already U.
- New hashes match `run.json`: `05be5a3d…` and `09f16ee6…`.
- Counts (Arm 2): A 319, S 100, S0 12, M 72, R 4, NA 3. Cards with no M or R cell: 3. S17 assumed-normal cells: 11 before, 8 after.

**1.2 The line drawn is narrower than its own wording test.**
- [evidence-backed] All four recoded cards use a sentence form that `arm-coding-rule-v2.md` T1 counts as explicit-unknown wording:
  - S05: "Actual downloads, external retrieval of the key ... are not specified" ("X is not specified").
  - S17: "Actual usage of the elevated permissions is not specified".
  - S22: "whether anyone has reused a logged token are unknown" ("X is unknown").
  - S24: "The record does not establish whether an external requester received or used the token" ("the record does not establish whether X").
- The cards kept at assumed normal (S01, S08, S21) were described in the ruling as cards that "only say no activity is described or is stated". That is true of S01. It is not the whole text of S08 or S21:
  - S08 EL: "No current owner, access log, or authorized exception is identified" (T1 form).
  - S21 EL: "Access logs, database contents, and downstream permissions are not supplied" (T1 form).

**Other cards that state use or misuse as unknown in a T1-counted form and still sit at A on all three D3 signals** [evidence-backed for the quotes and codes]:

| Tier | Card | Text | T1 form |
|---|---|---|---|
| 1 (same form as S24, about use of the credential) | S02 OB | "The available record does not establish whether the actual secret value appeared in logs or was accessed by an unauthorized reader." | "does not establish whether X" |
| 2 (counted form, X = misuse or use event) | S06 EL | "No current owner, replacement workload, or observed misuse is specified." | "No X is specified" |
| 2 | S07 EL | "No evidence of credential misuse or database contents is provided." | "No evidence of X is provided" |
| 2 | S18 EL | "No evidence of successful malicious code execution or credential theft is supplied." | "No evidence of X is supplied" |
| 2 | S26 OB | "No observed cross-environment query is specified." | "No X is specified" |
| 2 | S28 EL | "No evidence of completed misuse or exact volume ... is supplied." | "No evidence of X is supplied" |
| 2 | S29 EL | "No evidence of uncontrolled key export or broader privileges is supplied." | "No evidence of X is supplied" |
| 3 (counted form, X = an activity record) | S03, S08, S19, S21, S30 | key access history; access log; "observed assumption events are not supplied"; access logs; transaction logs | various T1 forms |

These cards use the forms T1 treats as observations, not unknowns, so they are consistent with the ruling: S13, S14, S15, S23 and S25 ("is described / established", "does not establish that", "has not been verified"). The S23/S24 split, "does not establish that" against "does not establish whether", matches T1.

**What a consistent extension would change.** [evidence-backed] This is my sensitivity analysis: the selected cards' D3.1–D3.3 go from A to M, Arm 2, reference code. It is not a proposal to recode.
- **Tier 1 (S02):** no v3, worst-case or decision change. The equal-weight upper end on S02 goes from Low to Moderate. Assumed normal falls to 316.
- **Tiers 1+2:** v3 resolved falls from 11 to 9.
  - S29: MONITOR_REMEDIATE to INVESTIGATE with a gap. This removes v3's only card below INVESTIGATE, which the paper uses for "all three upward moves were on S29" and "12 tests, all on S29".
  - S26: High–High to High–Very high, still HIGH.
  - Worst case: S26 goes from HIGH to CRITICAL, and S29 from MONITOR_REMEDIATE to HIGH.
  - Five equal-weight upper ends rise.
  - Assumed normal falls to 298.
- **Tiers 1+2+3:** v3 resolved falls to 8 (S03 also opens). Assumed normal falls to 283.

**Reading.**
- [opinion] The ruling can be defended: use of the identity is stated as unknown on S05, S17, S22 and S24, whereas "no evidence of misuse" reports an absence of an attack signal. But that distinction is not written anywhere. T1 counts "No evidence of X is supplied" as explicit-unknown wording, and S02 is a near twin of S24.
- [opinion] A peer reviewer will see a post-hoc line drawn where its extension would cost v3 its only sub-INVESTIGATE card. The fair test is to write the boundary as a rule first and apply it blind. The claims, stated as facts, are as follows. S29 was coded with its label known (already recorded). S29's D3 signals are behind all 12 of v3's assumed-normal-to-missing decision changes. That holds before and after the recode, by my F3a recount: decision-changed rows are only on S29.
- **Test that would settle it:** write the boundary as one added T1 or T2 sentence. Two candidates: "use of the identity or credential stated unknown → D3 missing", or "every T1 form whose X is an event → D3 missing". Have a second coder who is blind to outputs apply it to all 30 cards, and report agreement and the resulting code list.

## 2. Per-card v3 results and baseline

[evidence-backed: reference code on `scenarios_v3_signals_v2.json`, Arm 2; Arm 1 is identical on these four cards]

| Card | Likelihood | Risk | Decision | Gap |
|---|---|---|---|---|
| S05 | Very high–Very high | High–Very high | HIGH | yes (unchanged) |
| S17 | High–Very high | Very high–Very high | CRITICAL | no (unchanged) |
| S22 | Moderate–Very high | Low–Very high | INVESTIGATE | yes (unchanged) |
| S24 before | High–High | Moderate–Moderate | INVESTIGATE | no |
| S24 after | High–Very high | Moderate–High | INVESTIGATE | **yes** |

- v3 Arm 2 baseline: resolved 11 of 30 and flagged 19, of which 6 are already at HIGH. Decisions are unchanged: MONITOR 1, INVESTIGATE 13, HIGH 12, CRITICAL 4.
- Arm 1: resolved 12 (was 13).
- The regenerated contract `v3-detail/reference/expected_outputs.json` equals my reference run on the new file on 60 of 60 rows.
- **Matches the implementer on every value.**

## 3. Sample of changed paper figures (my value vs implementer)

All values are Arm 2. "Own" means my independent code; "recount" means a count of saved Java CSV rows.

| Figure | Before | After (mine) | Implementer | Verdict |
|---|---|---|---|---|
| Table IV A / M | 331 (65%) / 60 (12%) | 319 (63%) / 72 (14%) | same | match (own) |
| v3 missing, range opens on resolved cards | 43/60 | 36/51 (71%) | same | match (own) |
| v3 blurred, range opens | 26/60 | 23/51 (45%) | same | match (own) |
| v3 missing, decision changed | 32/112 (3 up, 29 down) | unchanged | same | match (own) |
| v3 wrong, level changed | 45/197 | 45/197 (23%) | same | match (own) |
| v3 wrong, decision (up, down) | (9, 24) | (9, 23) | same | match (own) |
| EW missing, range opens / decision | 32/77; 32 up | 36/73 (49%); 36 up | same | match (own) |
| EW blurred range opens / decision | 10/77; 10 | 11/73 (15%); 11/112 (10%) | same | match (own) |
| EW wrong (up, down) | (10, 12) | (12, 12) | same | match (own) |
| WC missing decision | 37 up | 32 up (29%) | same | match (own) |
| WC wrong level changed; (up, down) | 25/197; (14, 11) | 22/197 (11%); (11, 11) | same | match (own) |
| v3 exact category, evidence only | 7/12 | 7/11 (64%), mean 3.14, not achievable S03 S13 S26 S29 | same | match (own) |
| EW exact category | 0/16 | 0/15 | same | match (recount) |
| WC exact category (trivial cards counted) | 23/30 | 24/30 (80%) | same | match (own) |
| Table XII v3: tests, upper raised, gap, decision | 331, 68, 50, 12 | 319, 61 (19%), 43 (13%), 12 (all S29; 3.8%) | same | match (own) |
| Table XII EW | 128 (39%), 43 (13%), 43 (13%) | 100 (31%), 36 (11%), 36 (11%) | not in handoff text (in CSV) | own; **paper row needs change** |
| Table XII WC | 68 (21%) / 68 | 61 (19%) / 61 (19%) | same (CSV) | match (own) |
| Table XII v1 (recount) | 184 (56%), 78 (24%), 72 (22%) | 172 (54%), 78 (24%), 72 (23%) | not in handoff | recount; **paper row needs change** |
| Table XII v2 same inputs (recount) | 12%, 12%, 3% (S01) | 33/319 (10%), 10%, 9 (2.8%, all S01) | same | recount |
| All at once: v3 / EW / v1 / v2 | 1 / 16 / 9 / 1 | 1 / 15 / 9 / 1 | same | match (own for v3 and EW) |
| Minimum-evidence floor | 12/12, mean 2.42 | 11/11, mean 2.455, sizes 2–3 | same | match (own) |
| Decision kept with floor set | 11 of 12 (S29 not) | **10 of 11 (S29 not)** | "not recomputed" | resolved here (own) |
| Consequence in every set / capability / D6.1 essential / D4.1 essential | 12, 8, 6, 5 | 11 of 11, 8 of 11, 6, 5 | same | match (own) |
| Exact needs 14 or 15 inputs on the rest | 5 cards | 4 cards (S03 15, S13 14, S26 15, S29 15) | same | match (own) |
| Table XI rows and total | 65/226 | 61/195; D6.1 18/41; D4.1 15/36; D6.2 7/43; D4.3 10/19; D5.2 3/8; D4.2 3/12; D1.1 0/10; categories 25/84, 28/67, 0/10 | same | match (own) |
| v3 upper end QWK | 0.459 | 0.467 (0.47) | 0.47 | match (own point estimate) |
| Worst case lowest-end QWK; below/above | 0.459; 4/13 | 0.467; 3/13; exact 14/30 (0.47) | same | match (own) |
| Consensus inside v3 range | 26 | 27 | same | match (own) |
| v3 lowest QWK; below | 0.429; 18 | 0.429; 18 | same | match (own) |
| EW upper end QWK | 0.040 | 0.049 | 0.05 | match (own) |
| Shift test v3 / EW / WC (point) | +0.254 / −0.095 / +0.016 | +0.238 / −0.143 / +0.048 (n 63) | +0.24 [0.03, 0.45]; −0.14; +0.05 | match (own point; intervals from saved output) |
| V-G cards with no missing or partial v2-read fact | 7 cards, 41 tests | S01 S03 S06 S10 S18 S29, 32 tests; own rule 29/32 (91%), shared 11/32 (34%) | same | match (denominators own, numerators recount) |
| "19% and 20%" (V-B) | v3 F4b gap opened on resolved cards 20/106 = 19%; v1 17/84 = 20% | **v3 20/93 = 22%; v1 17/84 = 20%** | "unverified" | resolved here: source is coverage-completion F4b `gapOpened` on point-baseline rows (own for v3, recount for v1) |
| EW 12 downward wrong-value moves | 12, all +25 | 12, all +25, all from a gap baseline to no gap (INVESTIGATE→MONITOR) | "should be rechecked" | resolved here: the Table X note still holds (own) |
| Averaging models issue HIGH or CRITICAL under any change | none | EW none (all my families incl. F2, F3b, F4-dim); v1 none (recount) | — | holds |

**No mismatches between my values and the implementer's.** The handoff omitted or left open eight paper-relevant items (B4).

## 4. Paper locations to change (accepted text of `main.docx`)

Old → new. "Rerun" means the value in section 3.

**Abstract**
1. "one blurred fact in 9% to 31%" → "10% to 31%". Equal-weight 11/112 and NHIMG 11/106 are both 10% now; the lowest of the six is no longer 9%. [evidence-backed]
2. "the exact level was recovered on 58% of the scenarios it resolves" → "64%".
3. "the averaging models never reached an urgent decision" holds: no HIGH or CRITICAL decision under any change. Keep it.

**I-B**
4. "v3 does this on 18 of the 30 scenarios" → "19 of the 30".

**III-B**
5. Clause (4), "Any wording about whether misuse or another event happened is neither scored nor treated as unknown." This is now false for S05, S17, S22 and S24 (B1). Add the ruling's reading. Suggested wording: "except that a statement that use of the identity or credential is unknown makes the behavior signals missing". The final boundary wording waits on Q155.
6. "65% (331/510) of signals are assumed normal" → "63% (319/510)". "Only 3 of the 30 cards" is unchanged.
7. Table IV: "A 331 (65%)" → "319 (63%)"; "M 60 (12%)" → "72 (14%)". The other rows are unchanged.

**III-D (S17 worked example)**
8. Table VI, behavior row: "Event wording only (... 'actual usage is not specified') | A" → card evidence "'Actual usage of the elevated permissions is not specified'" | code **M**. "8 other signals | Not mentioned | A" stays (8).
9. The paragraph "'No unauthorized modification is described' and 'actual usage is not specified' are about whether something happened, so they are event wording, and behavior stays assumed normal." Rewrite it. "Actual usage ... is not specified" states that use is unknown, so the three behavior signals are missing. "No unauthorized modification is described" alone would leave them assumed normal, as on S01.
10. "The two unknown credential facts do not change this card. Nor does the reading of the usage sentence: treating every assumed-normal signal of S17 as unknown leaves it CRITICAL." The facts still hold: F3b on S17 stays CRITICAL with no gap, and the five missing facts do not change the result. The wording no longer fits. Suggested: "The five unknown facts (two credential, three behavior) do not change this card, and treating the eight remaining assumed-normal signals as unknown also leaves it CRITICAL."
11. Table VII, "Exposure = max(D5, behavior)" row: high pass "0" → "100" (behavior missing counts 100 and stays at 100 after +25). Likelihood, risk and decision rows are unchanged.
12. The note under Table VII, "The two credential signals are missing, so they count 0 in the low pass and 100 in the high pass" → "The two credential and three behavior signals are missing ...".
13. "the additive scorecard v1 gave Low to Moderate, and the equal-weight average gave Low" → "v1 gave Low to High, and the equal-weight average Low to Moderate" (recount; my own EW). "averaged with eleven assumed-normal ones" → "eight". Optional: say "thirteen zero-valued ones (eight assumed normal, five missing)", which is what the lowest end averages.

**IV-A, Table VIII and IV-B (S17)**: unchanged. I checked every S17 F1, F4a and F4b row and the minimum set {D4.1, D4.3, D6.1} with my own code. The note "Source: results/2026-11-14-v2-baselines/" should point to the new run once it is committed.

**IV-B Statistics**: unchanged.

**IV-E**
14. "with 430 automated tests" → "442". It was already stale at 441 before this run.
15. "matched all 21,444 test rows" → "21,208".

**V-A**
16. "v3 resolves 12 of 30 ..., the equal-weight average 16" → "11 of 30 ... 15". NHIMG 3, v1 10 and privilege only 12 are unchanged.
17. "six of its 18 flagged cards" → "19".
18. "the equal-weight average's baseline never exceeds Low at either end" is **false**: S05, S17 and S22 reach Moderate at the upper end. Delete it or replace it with "the equal-weight average's lowest level never exceeds Low". "Never issue HIGH or CRITICAL on any card, before or after any change" still holds.

**V-B, Table IX**
19. Caption: "106 NHIMG-based" → "103".
20. Missing, range opens: v3 "72% (43/60)" → "71% (36/51)"; NHIMG "6/14" → "6/13"; EW "42% (32/77)" → "49% (36/73)"; v2 same inputs "72% (36/50)" → "66% (27/41)".
21. Missing, decision changed: EW "29% (32, 0)" → "32% (36, 0)"; WC "33% (37, 0)" → "29% (32, 0)". NHIMG stays "23% (3, 21)" (24/103).
22. Blurred, decision changed: NHIMG "11% (0, 12)" → "10% (0, 11)"; EW "9% (10, 0)" → "10% (11, 0)".
23. Wrong, level changed: NHIMG "19%" → "17%"; WC "13%" → "11%".
24. False reassurance: NHIMG "24% (22/93)" → "21% (19/90)". WC 11% (11/99) is unchanged.
25. Unnecessary escalation: NHIMG "12% (9/74)" → "13% (9/71)"; WC "14% (14/98)" → "11% (11/98)".
26. Exact category: v3 "58% (7/12)" → "64% (7/11)"; EW "0% (0/16)" → "0% (0/15)"; WC "77% (23/30)" → "80% (24/30)"; v2 same inputs "60% (6/10)" → "67% (6/9)".

**Table X**
27. EW "32, 0 | MON→INV 21; LOW→INV 11 | 10, 12" → "36, 0 | MON→INV 25; LOW→INV 11 | 12, 12".
28. WC "37, 0 | HIGH→CRIT 21; INV→HIGH 13; MON→HIGH 3 | 14, 11" → "32, 0 | HIGH→CRIT 23; INV→HIGH 6; MON→HIGH 3 | 11, 11".
29. Wrong column: v3 "9, 24" → "9, 23"; NHIMG "4, 12" → "4, 11"; v1 "17, 8" → "17, 7".
30. The note "all 12 downward moves came from over-reported values ... closed a range" still holds.

**V-B text**
31. "for v3 it was 29%, 32 of 112": unchanged. "23% to 34%": still holds. "29 of its 32 ... 20 ... 9 ... 27 of the 29 ... S29 ... (9 of 32)": unchanged. "v1 and the equal-weight average moved only up, and only to INVESTIGATE": still holds.
32. "v1 opens a range more often when a fact goes missing (77% against 72%)" → "(77% against 71%)".
33. "v3 opens one more often when a fact is blurred (43% against 30%)" → "(45% against 30%)".
34. "on resolved cards the two opened a range equally often (19% and 20%)" → "about equally often (22% and 20%)". [opinion] "Equally" is now a stretch.

**V-C, Table XI**
35. Title: "12 resolved cards" → "11".
36. Rows (cards, miss, blur, wrong, total):
    - target criticality: 11, 6/11, 5/11, 7/19, 44% (18/41)
    - permission depth: 9, 5/9, 5/9, 5/18, 42% (15/36)
    - asset consequence: 11, 3/11, 2/11, 2/21, 16% (7/43)
    - least-privilege gap: unchanged
    - credential leakage: 2, 1/2, 1/2, 1/4, 3/8
    - boundary crossing: 3, 1/3, 1/3, 1/6, 3/12
    - credential mechanism: 3, 0/3, 0/3, 0/4, 0/10
    - [opinion] Credential leakage is now on 2 cards, so by the table's own note ("at most two resolved cards") it could move to "other signals".
37. "12 resolved cards, 29% (65/226)" → "11 ..., 31% (61/195)". "consequence category (30%, 27/91) ... capability (38%, 28/74)" → "(30%, 25/84) ... (42%, 28/67)". "0 of 16 tests" → "0 of 10".

**V-C, minimum evidence**
38. "On all 12 resolved cards ... (mean 2.4)" → "On all 11 ... (mean 2.5)". The mean is 2.455; keep one decimal or write 2.45. The same applies to the second "the mean was 2.4".
39. "They kept the decision itself on 11 of 12" → "10 of 11" (S29 is still the exception).
40. "capability evidence in 8 of 12" → "8 of 11". "Target criticality ... 6 ... permission depth ... 5": unchanged.
41. "possible from evidence alone on 7 of 12 cards ... On the other 5 it needed 14 or 15" → "7 of 11 ... other 4 ... 14 or 15".
42. "Cards without consequence evidence never resolve": still true.

**V-D, Table XII**
43. v3: "331 | 21% | 15% | 4% (all S29)" → "319 | 19% | 13% | 4% (all S29)".
44. v1: "331 | 56% | 24% | 22%" → "319 | 54% | 24% | 23%" (recount).
45. EW: "331 | 39% | 13% | 13%" → "319 | 31% | 11% | 11%".
46. Privilege only: unchanged (27).
47. WC: "331 | 21% | n/a | 21%" → "319 | 19% | n/a | 19%".
48. v2 same inputs: "331 | 12% | 12% | 3% (all S01)" → "319 | 10% | 10% | 3% (all S01)".

**V-D text**
49. "in 21% of 331 tests and opened a gap flag in 15%" → "19% of 319 ... 13%". "only 4% (12 tests, all on S29)": unchanged.
50. "against 16 of 30 for the equal-weight average" → "15 of 30". "On S17 it changed nothing": still true.
51. "With 65% of facts assumed normal" → "63%".

**V-E**
52. "+0.25 [0.06, 0.46]" → "+0.24 [0.03, 0.45]". "The only model whose interval excluded zero" and "both intervals include zero" (EW −0.14 [−0.30, 0.02]; v1 −0.08) still hold.

**V-F**
53. Table XIII worst case: "0.46 [0.05, 0.67] | 4/13 | −0.03; 0.89" → "0.47 [0.03, 0.69] | 3/13 | −0.04; 0.86". The other rows are unchanged.
54. "The consensus fell inside v3's range on 26 of 30" → "27 of 30".
55. "v3's own upper end (worst case) agreed slightly better (0.46)" → "(0.47)". "tau-b 0.63 against 0.36" → "against 0.37".
56. Breach-like scenarios: "v1's stayed below High on 20" → "19" (recount). The other figures are unchanged.

**V-G**
57. "On the 7 cards ... 71% (29/41) of missing tests, against 27% (11/41)" → "On the 6 cards ... 91% (29/32) ..., against 34% (11/32)". "0.46 vs 0.43; 21 of 30; 8 and 1; 6 of those 8": unchanged.

**VI**
58. "pinned the exact level on only 7 of 12" → "7 of 11". "about two-thirds of inputs rest on it": 63%. [opinion] "nearly two-thirds" is more accurate.
59. "averaged with eleven assumed-normal ones" → "eight" (see item 13).
60. "(0.43 to 0.46, tentatively)" → "(0.43 to 0.47 ...)". "tau-b 0.40": unchanged.

**VII**
61. "on S17 they gave Low or Low to Moderate" → "on S17 they gave Low to Moderate (equal-weight) and Low to High (v1)". [opinion] The averaging argument now rests on the lowest end and on decisions; say so.
62. "on 8 of 12 cards ... only 7 of 12" → "8 of 11 ... 7 of 11". "two-thirds of the inputs were not mentioned": 63%.

**VIII**
63. "65% of inputs are assumed normal" → "63%".
64. "Coding after results": [opinion] its general wording still covers a second post-hoc recode. The researcher ruled out detailed disclosures (P-081(b)), so I do not re-propose them.

**Appendix A**
65. A-A: "430 automated tests" → "442".
66. "./run-report5-all-models-java.sh and ./run-coverage-completion-java.sh reproduce the tests" is currently false: they do not compile (B6). Fix them, or cite the Maven command.
67. Table XVI: add the 2026-12-05 recode run once it is committed. "Recoded inputs fac5b58" and "One-fact tests ... b702eb8" are now superseded as sources of the reported figures.

**Table XIX**
68. Equal-weight "(S17: Low where the experts gave Very high)" → "(S17: Low to Moderate ...)".
69. Worst case "27 of 30 cards at HIGH or above; QWK 0.46" → "28 of 30 ...; QWK 0.47" (HIGH 9 + CRITICAL 19, own).
70. NHIMG "missing facts changed 23% of decisions": unchanged. v1 "Never reached HIGH or CRITICAL": still true for decisions (its S17 upper level is now High).

**Appendix B**
71. Table XX worst-case column: primary "0.46" → "0.47"; ties lower "0.35" → "0.36"; S29 as gap "0.38" → "0.39"; 2+ apart "0.46" unchanged; flagged out "0.61" → "0.62". These are aggregate rows only (`sensitivities.csv`, `local-review/*` aggregates). The other columns are unchanged, and the note "in no row the comparison with worst case [is rejected]" still holds (ties-lower p 0.083).
72. B-C: "18 of the 30 scenarios: 12 end at INVESTIGATE and 6 are already at HIGH" → "19 ...: 13 ... and 6".
73. Table XXI: add "S24 | Moderate to High | INVESTIGATE" between S23 and S25.

**Not caused by this recode, but still open in this file** [evidence-backed]
- The AI use statement and [21] still say "October to November 2026"; P-081(c) was accepted.
- The NHIMG Limitations wording and the added AI-use sentence from the 2026-12-05 rulings are not in this `main.docx`.
- Either round 5 is in another file, or it is not yet applied.

## 5. The implementer's deviations

- **(a) Old input file not recoded.** [evidence-backed]
  - No reported figure reads `scenarios_v3_signals.json`. Every run in `run.json` passes `--data=…_v2.json`, and my recomputation never touched it.
  - The reference module's `load()` and `--check`, and `./run-v3-java.sh`, verify the old-input contract, not the inputs the paper reports. That was already so before this run.
  - This is now overtaken by the coordinator's notice that the old file is being synced. **That sync and the regenerated `expected_outputs.json` and `perturbation_expected.json` need their own check.** Test: the regenerated pack's 60 rows should equal `results/2026-12-05-behavior-recode/v3-detail/reference/expected_outputs.json` if the two input files are now meant to be identical in D3 coding.
  - **Effect on reported numbers: none.**
- **(b) Three run wrappers do not compile.** [evidence-backed by inspection, not by running them]
  - They `find` sources under `models`, `data` and `experiments` only.
  - `experiments/report5protocol/V2RefOnV3Inputs.java` imports `com.nhi.experiment.azure`.
  - The runners were run from Maven-built `target/classes`, and the coverage-completion Python cross-check matches all 21,208 rows.
  - **Effect on reported numbers: none.** Effect on the paper: Appendix A's reproduction claim (item 66).
- **(c) Four assertions replaced by a print.** [evidence-backed]
  - The printed `SIX` values equal my own values for v3, equal-weight and worst case on every field I computed.
  - The script now has no regression guard.
  - **Effect on reported numbers: none.**
  - Fix: restore the assertions with the new values (proposal P-083).
- **(d) Additional observations.** [evidence-backed]
  - `before_after/diff_cells.csv` diffs cells only where the row counts are equal. 26 files are flagged −1 and are not cell-diffed, including `perturbation_runs.csv`, `mse_sets.csv` and `report5_rows.csv`, so "every changed cell of every CSV" in the README overstates it.
  - The expert scripts ran with `python3 -B`, not `-I`.
  - Subfolders have no `run.json` of their own; the top-level one covers them.
  - The run is uncommitted (`code_commit` dirty).

## 6. Earlier critique items

- **2026-12-02:**
  - **R1 (NHIMG review claim): closed by researcher ruling** (P-081(a)); the review is a statement with no date.
  - **R2 and R3: closed by ruling** (P-081(b) rejected), not resolved in substance.
  - **R2b: accepted but not visible in `main.docx`** (still "October to November 2026").
  - R4–R11: not rechecked here.
- **My own earlier claim, corrected.**
  - The 2026-12-02 check table, item 15, said S17's equal-weight result is "Low" and that "eleven assumed-normal ones" omits the 2 missing.
  - After this recode S17 is Low to Moderate, with eight assumed-normal and five missing signals. The earlier statement was correct for the old inputs and is now stale.
  - Item 21 ("equal-weight wrong values: 12 downward moves, all from +25") still holds.

## 7. Language

- [evidence-backed] The run record and handoff say "verification" and "not validation" correctly.
- [evidence-backed] The paper still calls every result exploratory and development-only.
- [opinion] Nothing in this rerun supports an evaluation claim. Every figure is on S01–S30, recoded post hoc by a non-blind coder.

## Sources

No new external sources. Repository material only: the synthetic cards and the project's own code, data and results.
