# Critique: 10-card behavior recode (final), NHIMG codes restored, two-extremes rebuilt (2026-12-05; post hoc, exploratory)

Supersedes the numbers in `docs/critique/2026-12-05-critique-behavior-recode-7cards.md` and `docs/critique/2026-12-05-critique-behavior-recode.md`, except where this file says an item carries over.

**What I reviewed**
- The rulings at the end of `docs/context/DECISIONS.md`: "P-085 answered, NHIMG usage codes restored" and "Behavior recode extended to 10 cards".
- `results/2026-12-05-behavior-recode-10cards/`: README, `run.json`, `paper_figures_changed.md`, `paper_numbers_before_after.csv`, `nhimg_equality_check.txt`, `ten_cards_before_after_arm2.csv`, `before_inputs/`, `pack_regenerated/`, and the subfolders used below.
- `results/2026-12-05-two-extremes-coding/` (rebuilt): README, `run.json`, `per_card_N_C_M.csv`, `group_counts_and_cards.md` and the two extreme input files.
- The implementer's handoff `docs/context/handoffs/2026-12-05-java-implementer-behavior-recode.md`, addendum 3.
- `docs/nhi-v3-reference/data/review_cards.json` (card text), the two scenario files, both NHIMG code files, the regenerated contract files and the unchanged reference code.
- `docs/research/arm-coding-rule-v2.md` (T2, label departure (f), table E, section 2.4).
- The current master `docs/research/ieee/main.docx` (SHA-1 `e9ca971c…`, saved 2026-12-05 11:43, includes round 6a). I took `word/document.xml` and dropped `w:del`, `w:delText` and `w:moveFrom` (301 `w:del` and 379 `w:ins` are present; I read the accepted text only). `footnotes.xml` is empty; the "does not score" footnote is a table note in the body.

**Method.** All work was done in a scratch folder outside the repository, with `python3 -I` and my own code (the scripts from the 7-card check, repointed to the 10-card `before_inputs/`).
- **v3:** `bounds`, `decide`, `evaluate` and `run` from the unchanged `nhi_v3_reference.py`.
- **Equal-weight and worst case:** my own code, written from `baselines.md`.
- **Perturbation families, Table XI, minimum evidence, shift test, QWK point estimates, two extremes, contract fields:** my own code.
- **v1, NHIMG-based, privilege only and v2 on v3 inputs:** recounted from saved Java CSVs (marked "recount").
- **Bootstrap intervals and Holm p values:** read from saved outputs.
- **Tests:** I did not rerun Maven. The saved surefire reports (2026-12-05 11:43) show 53 suites, 442 tests, 0 failures, 0 errors, 0 skipped.
- I read no raw expert ratings: only the consensus column and the aggregate rows (including the two local-only aggregate sensitivity files the paper's Table XXI already reports).
- **I am not blind to the outputs.** The boundary check in section 2 is a careful reading by the rule, not a blind recode.

## Summary table (ranked by impact on the paper's conclusions)

| # | Issue | Impact | Tag |
|---|---|---|---|
| L1 | **The boundary of the one-sentence rule depends on what "use" means, and one card falls on the other side.** Applied to `review_cards.json`, the rule selects the 10 ruled cards if "use" includes access or retrieval by others, which the ruling needs for S02 ("accessed by an unauthorized reader") and S05 ("downloads, external retrieval of the key"). Under that same reading, **S23** qualifies too: "The record does not establish that an external actor successfully retrieved the secret." `arm-coding-rule-v2.md` 2.4 classifies S23 and S24 with the same word ("event"). S14 ("Execution of the defective cleanup operation ... has not been verified") is a weaker candidate. Under the strict reading (only the identity's own use), S02 and S05 drop. Adding S23 changes no v3 decision; it moves v3's upper end on S23 from High to Very high, worst case on S23 from HIGH to CRITICAL, and the v3 upper-end and worst-case QWK from 0.505 to 0.486 | High: the coding rule is post hoc and the paper now states it as a rule. A reader applying it will find S23 | evidence-backed (quotes, counts); opinion (which reading is right) |
| L2 | **Direction of the post-hoc effect.** The primary measures cannot move: v3's lowest level and decision are identical on all 30 cards (A and M both count 0 in the low pass), and the NHIMG codes are back to the original. Every v3 lowest-end figure, the C2 margins and the Holm p values are unchanged. The descriptive figures moved in three directions: (a) **toward the experts** for v3's upper end and worst case (QWK 0.46 → 0.50), for the averaging models' upper ends (equal-weight 0.04 → 0.10; v1 0.10 → 0.18), and for the consensus-in-range count (26 → 28); (b) **in v3's favour by a smaller denominator** for "exact level recovered" (58%, 7/12 → 70%, 7/10; the two cards that left the resolved set, S03 and S24, were both cards where the exact level could not be recovered); (c) **against v3** in v3 minus worst case (−0.03 → −0.08), the shift-test lower bound (0.06 → 0.03), and resolved cards (12 → 10) | High for interpretation: the 58% → 70% figure is in the abstract | evidence-backed |
| L3 | **Two implementer figures do not match the data.** (i) Consensus inside v3's range: the handoff says 26 → 27; my code, the run's own `card_by_card_consensus_and_models.csv` and `counts_below_equal_above_in_range.csv` give **28**. The task brief carries 27. (ii) Worst-case exact category: the handoff says 23/30 → 24/30; the run's `mse_cards.csv` (20 TRIVIAL plus 5 SOLVED) and my code give **25/30 (83%)**. Every other sampled figure matches | Medium: two paper figures would be wrong | evidence-backed |
| L4 | **Round 6a is verified, but it leaves one dangling pointer and one loose word.** Clause (4), Table VI, Table VII, the note and the S17 averaging sentences are all correct against the data. But the table note under the signal-score table says the behavior conditions at 100 describe confirmed misuse, "which the coding rule does not score (Section III-B)". The old clause (4) said that; the new clause (4) does not. The S17 paragraph says the card's sentence "says the record of its use is unknown", but the card says the use itself is unknown | Medium | evidence-backed (text); opinion (fix) |
| L5 | **The coding-rule document still contradicts the data** on all 10 cards: T2 (the event and record bullets), label departure (f), row E9 and section 2.4 (titled "wording that changes no cell"). This carries over from K3 of the 7-card critique; the paper side is now fixed | Medium: the repository's rule and its data disagree | evidence-backed |
| L6 | **About 87 paper locations are stale** (section 6, numbered). New against my 7-card list: "23% to 34%" holds again (NHIMG restored, 24/106 = 22.6%); Table XXII gains S03 and S24; V-G is now 5 cards (24/27, 10/27); v2's own-policy rate on the same inputs is 23%, not 28% (V-B and X) | High for the submission; low for the conclusions | evidence-backed |
| L7 | **Two-extremes sensitivity: verified.** NHIMG is now 9/15/15/0 and, with its codes restored, no longer depends on the recode at all | Low | evidence-backed |
| L8 | Reproducibility: still nothing committed, `run.json` has no SHA, the old-data regression tests read a file in an untracked `results/` folder, and `SPEC_v3.md` and the reference README still quote the original contract counts | Low to Medium | evidence-backed |

## 1. Inputs and contract

**1.1 The input diff is exactly the ruling.** [evidence-backed]
- Each `before_inputs/*_pre-2026-12-05.json` equals HEAD byte for byte (both scenario files, both NHIMG files, both contract files).
- A recursive JSON diff of each scenario file against its pre-recode copy finds **60 changed leaves**, all `prov` A → M on D3.1, D3.2 and D3.3. They cover S02, S03, S05, S08, S17, S19, S21, S22, S24 and S30: 6 per card, 30 per arm. No other key changed, and `value` stays 0.
- Current SHA-256 values match `run.json`: `2f5ed3eb…` (v2 file), `861ea86f…` (old file), `ba2f4f22…` (NHIMG v2 file), `a5ab1eee…` (older NHIMG file), `fb9c1c09…` and `7af5a9b8…` (contract).
- Counts, Arm 2: A 301 (59.0%), S 100, S0 12, M 90 (17.6%), R 4, NA 3. Arm 1: A 318, M 73. Cards with no M or R cell: Arm 2 3 (S06, S10, S29); Arm 1 5 (S01, S06, S10, S18, S29).
- D3 is now M on the 10 cards, S on S11 D3.1, S12 D3.2 and S13 D3.1–D3.2, and A everywhere else. No D3 or D1.1 cell is at 100 on any card in either arm.

**1.2 Both NHIMG files equal their pre-recode codes.** [evidence-backed] The only changed leaf in each file is `status`. The new note says "reviewed by the researcher with no code…" and names the known S04 exposure difference (7 against 7p).

**1.3 The regenerated contract matches.** [evidence-backed]
- `nhi_v3_reference.py --check`: all match. `perturbation_reference.py --check`: matches (eligible 14; missing 37/65, decision 32; degraded 24/65, 21; incorrect 24/113, 24).
- `--check` compares only four fields, so I recomputed every field with my own loop. `expected_outputs.json`: 60 of 60 rows equal `ref.run` on the synced old file. `perturbation_expected.json`: eligible, affected, tests, up, down, dec_changed, widths, by_signal and dims all equal.
- `docs/` copies equal `pack_regenerated/` byte for byte.
- The 19 changed `expected_outputs` fields are on S03 (gap opens, both arms), S17, S22, S24 (gap opens, both arms) and S30 (likelihood upper only). The `d43` labels are unchanged.

## 2. Boundary: the one-sentence rule applied to `review_cards.json`

The rule: *behavior signals are coded missing when the card says the identity's use, or the record that would show its use, is unknown or not supplied; wording that no anomaly or misuse is described, reported or evidenced leaves them assumed normal.*

**2.1 Card by card.** [evidence-backed for the quotes; the reading is mine]
- **Selected, use stated unknown:**
  - S17 "Actual usage of the elevated permissions is not specified";
  - S22 "whether anyone has reused a logged token [is] unknown";
  - S24 "does not establish whether an external requester received or used the token".
- **Selected, record of use not supplied:**
  - S03 "key access history";
  - S08 "access log";
  - S19 "observed assumption events are not supplied";
  - S21 "Access logs ... are not supplied";
  - S30 "transaction logs are [not] specified".
- **Selected only if access or retrieval by others counts as use:**
  - S02 "does not establish whether the actual secret value ... was accessed by an unauthorized reader", with EL "Log-content verification and effective reader authorization ... remain unavailable". That record is of log content, not of the identity's use.
  - S05 "Actual downloads, external retrieval of the key ... are not specified".
- **Not selected (absence wording):** S01, S04, S06, S07, S09–S13, S15, S16, S18, S20, S25–S29. S10, S11, S12 and S13 state the activity or telemetry. S04's "credential rotation history" is not a record of use.
- **Borderline:**
  - **S23** (EL): "The record does not establish that an external actor successfully retrieved the secret." This is the same form and the same act as S02 ("does not establish whether ... accessed") and S05 ("external retrieval ... not specified"). The only textual difference from S24 is "that ... retrieved" against "whether ... received or used". `arm-coding-rule-v2.md` 2.4 lists S23 and S24 on consecutive lines with the same classification, "(event)".
  - **S14** (EL): "Execution of the defective cleanup operation against the archive has not been verified." This is the identity's own use of a destructive capability, stated as unverified. Section 2.4 classifies it "(event)", as it did S17. Weaker, because "has not been verified" can be read as "no completed deletion is reported" (OB), which is absence wording.
  - S06 ("No authentication use after decommissioning is described") and S15 ("No ... subsequent token use ... is established") use the absence form, so they stay A by the rule's second clause.

**2.2 Result.** [evidence-backed]
- Under the reading the ruling needs for S02 and S05 (retrieval by others counts as use), the rule selects the 10 ruled cards **plus S23**, and arguably S14.
- Under the strict reading (the identity's own use only), it selects 8: it **drops S02 and S05** and keeps the other eight.
- No reading I can construct gives exactly the 10.

**2.3 Effect of each boundary choice.** Own code, Arm 2, D3 A → M or M → A on the named cards only.

| Variant | v3 | Equal-weight | Worst case | v3 upper / worst-case QWK | Consensus in v3 range |
|---|---|---|---|---|---|
| Original (pre-recode) | resolved 12 | — | 27 at HIGH+ | 0.459 | 26 |
| 7 cards | resolved 11 | — | 28 | 0.467 | 27 |
| 10 cards (as ruled) | resolved 10 | — | 28 | 0.505 | 28 |
| 10 + S23 | resolved 10; S23 Low–High → Low–Very high, INVESTIGATE kept | S23 upper Low → Moderate | S23 HIGH → CRITICAL | 0.486 | 28 |
| 10 + S23 + S14 | as above | also S14 MONITOR_REMEDIATE → INVESTIGATE, gap | as above | 0.486 | 28 |
| 10 − S02 − S05 (strict) | no change | S02 upper Moderate → Low | no change | 0.505 | 28 |

- [evidence-backed] Each step the researcher ruled (4 → 7 → 10 cards) raised the v3 upper-end and worst-case QWK point estimate (0.459 → 0.467 → 0.505). The one further card the same rule reaches (S23) would lower it (0.486), because its consensus is High.
- [opinion] The extension to 10 cards followed my own proposal P-084(i). So it was not chosen for its effect, and I do not suggest that it was. But a reviewer who applies the written rule will find S23. The paper should not leave the card either way without a reason.
- **Test that would settle it:** give the one sentence, and only the card text, to a second coder who has seen no output. Have them code D3 on all 30 cards, and report the list and the agreement with the ruled 10. If the researcher wants to keep 10 without a second coder, the rule needs a clause that separates S23 from S02, S05 and S24. One option is "use or access by others is stated as undetermined ('whether')", but I could not find a principled version (Q159, P-087).

## 3. Numbers

**3.1 Per-card v3 and baselines** [evidence-backed; own code on `scenarios_v3_signals_v2.json`; Arm 1 identical on these cards]

| Card | Likelihood | Risk | Decision | Gap | Change vs original |
|---|---|---|---|---|---|
| S02 | High–Very high | Low–Very high | INVESTIGATE | yes | none |
| S03 | Moderate–Very high | High–Very high | HIGH | **yes** | was Moderate–High / High, no gap |
| S05 | Very high | High–Very high | HIGH | yes | none |
| S08 | Very high | Moderate–Very high | INVESTIGATE | yes | none |
| S17 | High–Very high | Very high | CRITICAL | no | likelihood upper only |
| S19 | Very high | Moderate–Very high | INVESTIGATE | yes | none |
| S21 | Very high | High–Very high | HIGH | yes | none |
| S22 | Moderate–Very high | Low–Very high | INVESTIGATE | yes | likelihood upper only |
| S24 | High–Very high | Moderate–High | INVESTIGATE | **yes** | was High / Moderate, no gap |
| S30 | High–Very high | Very high | CRITICAL | no | none |

- **v3, Arm 2:** resolved **10**, flagged **20** (**7 at HIGH**: S03 added). Decisions are unchanged on all 30 cards: MONITOR_REMEDIATE 1, INVESTIGATE 13, HIGH 12, CRITICAL 4. The lowest level is unchanged on all 30. Arm 1: resolved 11.
- **Equal-weight:** resolved 11; INVESTIGATE 19, MONITOR_REMEDIATE 9, LOW 2. Its lowest level never exceeds Low. Its upper level reaches Moderate on 9 cards (S02, S03, S05, S08, S17, S19, S21, S22, S30).
- **Worst case:** CRITICAL 20, HIGH 8, INVESTIGATE 1, MONITOR_REMEDIATE 1; HIGH or above on 28 of 30 (not S01, S29).
- **v1 (recount):** resolved 10; decisions unchanged. S17 Low to High.
- **NHIMG (recount):** `nhimg_baseline.csv` is byte-identical to the 2026-11-14 baseline.
- **All match the implementer.**

**3.2 Sampled paper figures** (Arm 2; "own" = my code; "recount" = counted from saved CSVs)

| Figure | Original | Now (mine) | Implementer | Verdict |
|---|---|---|---|---|
| Table IV A / M | 331 (65%) / 60 (12%) | 301 (59%) / 90 (18%) | same | match (own) |
| IX v3 missing: range opens; decision (up, down) | 43/60; 32/112 (3, 29) | 32/46 (70%); unchanged | same | match (own) |
| IX v3 blurred: range opens; decision | 26/60; 24/112 | 21/46 (46%); unchanged | same | match (own) |
| IX v3 wrong: level; decision (up, down); false reassurance; escalation | 45/197; (9, 24); 31/99; 14/98 | 45/197; (9, 23); 31/99; 14/98 | same | match (own) |
| IX v3 exact category | 7/12 (58%) | **7/10 (70%)** | same | match (own) |
| IX EW: missing range opens; missing decision; blurred decision; wrong (up, down) | 32/77; (32, 0); 10; (10, 12) | 29/56 (52%); (29, 0) 26%; 10 (9%); (11, 12) | same | match (own) |
| IX EW exact category | 0/16 | 0/11 | same | match (own) |
| IX WC: missing decision; wrong level; (up, down); false reassurance; escalation | 37; 25/197; (14, 11); 11/99; 14/98 | 30 (27%); 23/197 (12%); (11, 12); 12/99; 11/98 | same | match (own) |
| IX WC exact category | 23/30 | **25/30 (83%)**: 20 trivial (CRITICAL) + 5 solved (S06, S09, S10, S12, S24) | **24/30** | **mismatch**; the run's `mse_cards.csv` agrees with me |
| IX v2 same inputs: missing range opens; exact | 36/50; 6/10 | 23/36 (64%); 6/8 (75%) | same | match (recount) |
| X moves: EW missing; WC missing | MON→INV 21, LOW→INV 11; HIGH→CRIT 21, INV→HIGH 13, MON→HIGH 3 | MON→INV 18, LOW→INV 11; HIGH→CRIT 21, INV→HIGH 6, MON→HIGH 3 | same | match (recount) |
| X v1 wrong (up, down) | (17, 8) | (17, 0) | same | match (recount) |
| v3 F4b gap opened on resolved cards (V-B "19%") | 20/106 | 18/83 (22%) | not listed | own |
| Table XI total; rows | 65/226 | 55/175 (31%); D6.1 15/37, D4.1 12/32, D6.2 7/39, D4.3 10/19, D5.2 3/4, D4.2 3/12, D1.1 0/6; categories 22/76, 25/63, 0/6 | same | match (own) |
| Minimum evidence: floor; mean; decision kept; consequence / capability; essential D6.1 / D4.1; exact; others need | 12/12; 2.42; 11/12; 12 / 8; 6 / 5; 7/12; 14–15 on 5 | **10/10; 2.50**; **9/10 (not S29)**; 10 / 7; 5 / 4; 7/10; 14–15 on 3 (S13 14, S26 15, S29 15) | same, except "decision kept" not listed | own |
| Table XII v3: tests, upper, gap, decision | 331, 68, 50, 12 | **301, 51 (17%), 33 (11%), 12 (4%, all S29)** | same | match (own) |
| Table XII v1 / EW / WC / v2 same inputs | 184, 78, 72 / 128, 43, 43 / 68 / 40, 40, 9 | 154 (51%), 78 (26%), 72 (24%) / 79 (26%), 26 (9%), 26 / 51 (17%) / 22 (7%), 22, 9 (3%, all S01) | same | own (EW, WC); recount (v1, v2) |
| All at once: v3 / EW / WC / v1 / v2 | 1 / 16 / 7 / 9 / 1 | 1 / **11** / 5 / 9 / 1 (own policy 4) | same | own (v3, EW, WC); recount |
| V-G, v2 own and shared rule on its complete cards (Arm 1) | 29/41; 11/41 (7 cards) | **24/27 (89%); 10/27 (37%)**, 5 cards S01 S06 S10 S18 S29 | same | match (recount from `v2ref_report5_protocol_rows.csv`) |
| v2 same inputs, own-policy missing decision | 29/103 (28%) | 24/103 (23%) (7, 17) | same | match (recount) |
| QWK v3 upper = worst case; below / above / exact | 0.459; 4 / 13 / 13 | **0.505**; 2 / 13 / 15 | 0.50 [0.11, 0.71] | match (own point) |
| tau-b worst case | 0.36 | 0.45 | same | read from file |
| v3 minus worst case; Holm p | −0.03; 0.89 | **−0.08; 0.65** | same | read from file |
| QWK EW upper; v1 upper | 0.040; 0.096 | 0.099; 0.177 | 0.10; 0.18 | match (own EW; v1 recount) |
| v3 lowest QWK | 0.429 | 0.429 | same | own |
| Consensus inside v3 range | 26 | **28** (outside: S12, S29) | **27** | **mismatch**; the run's own CSVs say 28 |
| Shift test v3 / EW / v1 / WC | +0.254 / −0.095 / −0.111 / +0.016 | **+0.238 [0.03, 0.45]** / −0.111 [−0.27, 0.05] / −0.111 [−0.26, 0.03] / +0.063 | same | own point; intervals from `pattern_effects_by_model.csv` |
| Floor check: v1 upper below High tag22 / main19 / strict7 | 20 / 17 / 6 | **15** / 12 / 4 | 15 | recount; v3 misses 9 unchanged |
| Table XXI worst case: primary; ties lower; S29 gap; 2+ apart; flagged out | 0.46; 0.35; 0.38; 0.46; 0.61 | 0.50; 0.39; 0.43; 0.50; 0.66 | primary only | read from aggregates |
| Averaging models reach HIGH or CRITICAL under any change | none | none | — | recount |

**3.3 NHIMG equality, checked independently.** [evidence-backed]
- `nhimg_baseline.csv` (10-card baselines) is byte-identical to `results/2026-11-14-v2-baselines/`.
- All 1,312 `nhimg-based` rows of the coverage-completion `perturbation_runs.csv` are equal as sorted row tuples, and so are the 1,312 rows of the baselines run.
- The floor-check NHIMG row (11, 0, 10, 0, 5, 0, 8, 3) is equal.
- **Margin +0.17:** my QWK for the NHIMG lowest level, from the new baseline file, is 0.2571; v3's lowest level is 0.4286; the difference is 0.1714.
- **Holm p 0.046:** read from `confirmatory_C2.csv` (raw 0.0228, Holm 0.0456), identical to the 2026-11-26 file. It cannot have moved: both inputs to the paired bootstrap (v3's lowest level, identical on all 30 cards by my check, and NHIMG's lowest level) are unchanged, and the seed is the same. The comparison is still fourth of five in Holm order (multiplier 2), because worst case (p 0.65) is still the largest.
- I accept the implementer's claim, with the same limit: the Report 5 table's Arm 1 complete/gap split for NHIMG changes, because the card sets come from the v3 inputs.

## 4. Two extremes (rebuilt)

[evidence-backed, own code]
- My N and M constructions equal the implementer's input files on all 510 Arm 2 cells.
- v3, equal-weight and worst case: my range, decision and gap equal `per_card_N_C_M.csv` on 90 of 90 per model, with 0 mismatches.
- The N and M inputs built from the pre-recode file equal those built from the current file. For v3 the lowest level is identical under N, C and M on all 30 cards. Both invariances carry over from the 7-card check.

| Model | (a) | (b) | (c) | (d) | Cards |
|---|---|---|---|---|---|
| v3 | 9 | 9 | 21 | 0 | (a) S01 S02 S07 S11 S15 S20 S22 S23 S29 (own) |
| Equal-weight | 28 | 28 | 2 | 0 | (c) S05 S09 (own) |
| Worst case | 9 | 21 | 9 | 0 | (a) as v3; (c) S05 S06 S09 S10 S12 S14 S17 S18 S30 (own) |
| NHIMG-based | **9** | **15** | **15** | 0 | (a) S07 S12 S13 S15 S19 S20 S23 S24 S29; (b) S03 S07 S12 S13 S14 S15 S16 S17 S19 S20 S23 S24 S28 S29 S30; (c) S01 S02 S04 S05 S06 S08 S09 S10 S11 S18 S21 S22 S25 S26 S27 (recount) |
| v1 / privilege only / v2 shared | 27 / 13 / 3 | 27 / 13 / 3 | 3 / 17 / 27 | 0 | recount |

- All counts and card lists equal `group_counts_and_cards.md` and the addendum.
- The NHIMG N column equals the saved `F3-N-b` rows of the 10-card coverage run on 30 of 30 cards, and M = C on all 30. Four cards have no U code (S01, S05, S06, S21), so N = C on them.
- NHIMG went from 10/16/14 to 9/15/15 because the usage codes were restored. **With its codes restored, NHIMG's two extremes no longer depend on the D3 recode at all** [evidence-backed]. This removes the K6(iii) caveat of the 7-card critique.
- v2 (reference) own policy: N above M on 13 cards. The mechanism is unchanged (carried over from K7 of the 7-card critique).

## 5. Direction of the post-hoc effect (for the researcher; stated neutrally)

[evidence-backed: every number below is from section 3. Original = committed pre-recode inputs.]

**Unchanged by construction, the confirmatory set.**
- v3 lowest-end QWK 0.43 [0.25, 0.62]; below the consensus on 18 of 30.
- v3 minus NHIMG +0.17 (Holm p 0.046); v3 minus v1, equal-weight and privilege only (+0.38, +0.39, +0.25).
- Every NHIMG figure; v3's decisions on all 30 cards; the floor-check v3 misses (9 of 22).

**Moved toward the experts.**

| Figure | Original | Now | Whose figure moved |
|---|---|---|---|
| v3 upper end = worst case, QWK | 0.46 | 0.50 | v3 upper end and worst case |
| Worst case below / exact | 4 / 13 | 2 / 15 | worst case |
| Worst case tau-b | 0.36 | 0.45 | worst case |
| Consensus inside v3's range | 26 | 28 | v3 range |
| Equal-weight upper QWK | 0.04 | 0.10 | averaging model |
| v1 upper QWK | 0.10 | 0.18 | averaging model |
| v1 upper end below High on breach-like cards | 20 of 22 | 15 of 22 | averaging model (less bad) |

**Moved in v3's favour without moving toward the experts.**
- "Exact level recovered", v3: 58% (7/12) → 70% (7/10). The numerator is the same 7 cards. The two cards that left the resolved set (S03, S24) were both among the five where the exact level could not be recovered. This is a denominator effect of the recode, and the figure is in the abstract.
- Table XII, v3 upper raised and gap opened: 21% and 15% → 17% and 11%. Fewer assumed-normal cells remain to test.

**Moved against v3.**
- v3 minus worst case: −0.03 (p 0.89) → −0.08 (p 0.65). The gap is still not significant but is wider in worst case's favour. Flagged cards left out: worst case 0.61 → 0.66.
- Shift test: +0.25 [0.06, 0.46] → +0.24 [0.03, 0.45]. It still excludes zero, but the lower bound is now near zero.
- Resolved cards: 12 → 10; flagged at HIGH: 6 → 7.
- v2 (predecessor) on the same inputs: own-policy missing decision 28% → 23%. This narrows the paper's "82% fell to 28%" contrast in v2's favour.

[opinion] Net: the recode does not touch the paper's tested claims. It strengthens the descriptive reading that the experts sit closer to a worst-signal view (V-F takeaway). It weakens the case that v3's lowest level is preferable to its upper end. And it improves one v3 headline (70%) for a mechanical reason. A reader of the abstract would not know the 70% has this cause. The researcher has ruled out detailed post-hoc disclosures (P-081(b)), so I do not propose one. I record it here so that the choice is made knowingly.

## 6. Paper locations to change (current master, accepted text)

Old → new. Each "old" string is exact accepted text and occurs once in the document, unless a table cell is named. Table cells are given as table, row label and column. Column order of Table IX: v3, NHIMG-based, v1, Equal-weight average, Privilege only, Worst case, v2 (own data), v2 (same inputs). Unmarked items are evidence-backed figure changes; **[opinion]** marks wording proposals. "Holds" means checked and unchanged.

**Abstract**
1. "For v3, the exact level was recovered on 58% of the scenarios it resolves" → "For v3, the exact level was recovered on 70% of the scenarios it resolves".
2. Holds: "one missing fact changed the decision in 23% to 34% of tests, and one blurred fact in 9% to 31%". The lowest is NHIMG 24/106 = 22.6%; the highest is privilege only 11/32 = 34.4%; blurred is equal-weight 10/112 = 8.9% to privilege only 10/32 = 31.3%. Also holding: "using about 3 of its 17 signals" (mean 3.14), "for the two averaging models, never", and "the averaging models never reached an urgent decision". [Withdraws the "24% to 34%" item of my 7-card list, which depended on the NHIMG usage change now reverted.]

**I-B**
3. "v3 does this on 18 of the 30 scenarios" → "v3 does this on 20 of the 30 scenarios".

**III-B**
4. **[opinion]** Clause (4) is verified as applied (round 6a). Restore the event sentence that the table note (item 81) relies on: "wording that no anomaly or misuse is described, reported or evidenced leaves them assumed normal. Section III-D shows the rule on one of the cards." → "wording that no anomaly or misuse is described, reported or evidenced leaves them assumed normal. Other wording about whether misuse or another event happened is neither scored nor treated as unknown. Section III-D shows the rule on one of the cards."
5. "65% (331/510) of signals are assumed normal" → "59% (301/510) of signals are assumed normal". "only 3 of the 30 cards": holds.
6. Table IV, row "A  Assumed normal": "331 (65%)" → "301 (59%)".
7. Table IV, row "M  Missing": "60 (12%)" → "90 (18%)". The other rows and "Cards with no M or R cell 3" hold.

**III-D (round 6a verified)**
8. **[opinion]** "says the record of its use is unknown" → "says its use is unknown". The card states the use is unknown (the rule's first branch); "record" belongs to the second branch. Verified as correct:
   - Table VI behavior row "M";
   - "8 other signals" (8 A on S17);
   - "Its five unknown facts (two credential, three behavior)" (5 M);
   - "would leave it CRITICAL too" (all-at-once on S17: CRITICAL, no gap);
   - Table VII exposure high pass "max(0, 100) = 100", with low pass High, high pass Very high, risk Very high in both;
   - the note under Table VII;
   - "v1 gave Low to High, and the equal-weight average gave Low to Moderate";
   - III-E "eight assumed-normal and five unknown signals, which gave Low at the low end (Low to Moderate overall)".

**IV-A**
9. "Source: results/2026-11-14-v2-baselines/ (perturbation_runs.csv)." → "Source: results/2026-12-05-behavior-recode-10cards/baselines/ (perturbation_runs.csv)." Table VIII's rows hold: every S17 test is identical before and after.

**IV-E**
10. "with 430 automated tests" → "with 442 automated tests".
11. "matched all 21,444 test rows" → "matched all 20,884 test rows".

**V-A**
12. "v3 resolves 12 of 30 cards to a single level, the NHIMG-based model 3, v1 10, the equal-weight average 16 and privilege only 12" → "v3 resolves 10 of 30 cards to a single level, the NHIMG-based model 3, v1 10, the equal-weight average 11 and privilege only 12".
13. "six of its 18 flagged cards (Table XXII) are already at HIGH" → "seven of its 20 flagged cards (Table XXII) are already at HIGH".
14. "the equal-weight average's baseline never exceeds Low at either end" → "the equal-weight average's lowest level never exceeds Low". The old sentence is now false: the upper level is Moderate on 9 cards. **[opinion on wording]**

**V-B, Table IX**
15. Row "Missing, range opens", v3: "72% (43/60)" → "70% (32/46)".
16. Same row, Equal-weight average: "42% (32/77)" → "52% (29/56)".
17. Same row, v2 (same inputs): "72% (36/50)" → "64% (23/36)".
18. Row "Missing, decision changed", Equal-weight average: "29% (32, 0)" → "26% (29, 0)".
19. Same row, Worst case: "33% (37, 0)" → "27% (30, 0)".
20. Row "Wrong, level changed", Worst case (6th cell after the row label): "13%" → "12%".
21. Row "False reassurance", Worst case: "11% (11/99)" → "12% (12/99)".
22. Row "Unnecessary escalation", Worst case (6th cell): "14% (14/98)" → "11% (11/98)". **Do not change the v3 cell**, which has the same text and holds.
23. Row "Exact category from evidence alone", v3: "58% (7/12)" → "70% (7/10)".
24. Same row, Equal-weight average: "0% (0/16)" → "0% (0/11)".
25. Same row, Worst case: "77% (23/30)" → "83% (25/30)". The implementer's handoff says 24/30; the data say 25 (L3).
26. Same row, v2 (same inputs): "60% (6/10)" → "75% (6/8)".
    - Every other Table IX cell holds, including the caption ("106 NHIMG-based"), the whole NHIMG, v1, privilege-only and v2 (own data) columns, and v2 (same inputs) "29% (7, 23)", "17% (3, 15)", "24%", "24% (22/91)" and "24% (22/92)".

**Table X**
27. v3, Wrong (up, down): "9, 24" → "9, 23".
28. v1, Wrong: "17, 8" → "17, 0".
29. Equal-weight, Missing (cell "32, 0"): → "29, 0".
30. Equal-weight, main moves: "MON→INV 21; LOW→INV 11" → "MON→INV 18; LOW→INV 11".
31. Equal-weight, Wrong: "10, 12" → "11, 12".
32. Worst case, Missing (cell "37, 0"): → "30, 0".
33. Worst case, main moves: "HIGH→CRIT 21; INV→HIGH 13; MON→HIGH 3" → "HIGH→CRIT 21; INV→HIGH 6; MON→HIGH 3".
34. Worst case, Wrong: "14, 11" → "11, 12".
    - Holds: the v3 and NHIMG missing columns and moves; privilege only; the note ("for v3, 18 went from HIGH to INVESTIGATE"; "all 12 downward moves came from over-reported values": all 12 come from +25 and close a gap).

**V-B text**
35. "(77% against 72%)" → "(77% against 70%)".
36. "(43% against 30%)" → "(46% against 30%)".
37. "the two opened a range equally often (19% and 20%)" → "the two opened a range about equally often (22% and 20%)". The figures are evidence-backed (v3 18/83, v1 17/84); "about" is **[opinion]**.
38. "it changed 28% (own policy) to 29% (shared policy) of decisions" → "it changed 23% (own policy) to 29% (shared policy) of decisions". 24/103 = 23.3%, still inside the band.
    - Holds: "23% to 34% of tests (Table IX); for v3 it was 29%, 32 of 112"; the whole "Which way" paragraph (29 of 32, 20, 9, 27 of 29, S29, 9 of 32; v1 and equal-weight only up to INVESTIGATE; worst case only up).

**V-C, Table XI and text**
39. "v3 decision changes per signal on its 12 resolved cards (missing, blurred and wrong tests)" → "v3 decision changes per signal on its 10 resolved cards (missing, blurred and wrong tests)".
40. Row "Target criticality" (Cards, Miss., Blur., Wrong, Total): "12", "6/12", "5/12", "7/20", "41% (18/44)" → "10", "5/10", "4/10", "6/17", "41% (15/37)".
41. Row "Permission depth": "10", "5/10", "5/10", "5/20", "38% (15/40)" → "8", "4/8", "4/8", "4/16", "38% (12/32)".
42. Row "Asset consequence": "12", "3/12", "2/12", "4/23", "19% (9/47)" → "10", "3/10", "2/10", "2/19", "18% (7/39)".
43. Row "Least-privilege gap": holds (5, 4/5, 3/5, 3/9, 10/19).
44. Row "Credential leakage": "3", "1/3", "1/3", "2/6", "4/12" → "1", "1/1", "1/1", "1/2", "3/4".
45. Row "Boundary crossing": "4", "1/4", "1/4", "1/7", "3/15" → "3", "1/3", "1/3", "1/6", "3/12".
46. Row "Credential mechanism": "4", "0/4", "0/4", "0/5", "0/13" → "2", "0/2", "0/2", "0/2", "0/6".
47. **[opinion]** "Other signals were stated on at most two resolved cards." Credential leakage (1 card) and credential mechanism (2 cards) now meet this criterion, as do D2.1 and D3.2 (2 cards each, not shown). Either move the two rows into the note or change it to "Other signals were stated on at most two resolved cards; credential leakage and mechanism are shown for comparison".
48. "Across v3's tests on its 12 resolved cards, 29% (65/226) changed the decision." → "Across v3's tests on its 10 resolved cards, 31% (55/175) changed the decision."
49. "(30%, 27/91) is not ahead of capability (38%, 28/74)" → "(29%, 22/76) is not ahead of capability (40%, 25/63)".
50. "changed the decision in 0 of 16 tests" → "changed the decision in 0 of 6 tests".
51. "On all 12 resolved cards, two or three verified facts (mean 2.4)" → "On all 10 resolved cards, two or three verified facts (mean 2.5)".
52. "They kept the decision itself on 11 of 12" → "They kept the decision itself on 9 of 10". S29 is still the exception, so the rest of the sentence holds.
53. "and capability evidence in 8 of 12" → "and capability evidence in 7 of 10".
54. "Target criticality was essential on 6 cards and permission depth on 5" → "Target criticality was essential on 5 cards and permission depth on 4".
55. "the mean was 2.4" → "the mean was 2.5".
56. "it was possible from evidence alone on 7 of 12 cards, with 3 or 4 facts. On the other 5 it needed 14 or 15 inputs" → "it was possible from evidence alone on 7 of 10 cards, with 3 or 4 facts. On the other 3 it needed 14 or 15 inputs".

**V-D, Table XII and text**
57. Row v3 (Tests, Upper, Gap, Decision): "331", "21%", "15%", "4% (all S29)" → "301", "17%", "11%", "4% (all S29)".
58. Row v1: "331", "56%", "24%", "22%" → "301", "51%", "26%", "24%".
59. Row Equal-weight: "331", "39%", "13%", "13%" → "301", "26%", "9%", "9%".
60. Row Worst case: "331", "21%", "n/a", "21%" → "301", "17%", "n/a", "17%".
61. Row "v2 (same inputs)†": "331", "12%", "12%", "3% (all S01)" → "301", "7%", "7%", "3% (all S01)". Privilege only (27, 8/27, 8/27, 3/27) holds.
62. "raised the upper level in 21% of 331 tests and opened a gap flag in 15%" → "raised the upper level in 17% of 301 tests and opened a gap flag in 11%". "4% (12 tests, all on S29)" holds.
63. "against 16 of 30 for the equal-weight average 9 of 30 for v1" → "against 11 of 30 for the equal-weight average, 9 of 30 for v1" (adding the missing comma is **[opinion]**). "1 of 30 for v2" and "On S17 it changed nothing" hold.
64. "With 65% of facts assumed normal" → "With 59% of facts assumed normal".

**V-E**
65. "+0.25 [0.06, 0.46] for v3" → "+0.24 [0.03, 0.45] for v3". Holds: "the only model whose interval excluded zero", and "both intervals include zero" (v1 −0.11 [−0.26, 0.03]; equal-weight −0.11 [−0.27, 0.05]).

**V-F**
66. Table XIII, row "Worst case": "0.46 [0.05, 0.67]" → "0.50 [0.11, 0.71]"; "4/13" → "2/13"; "−0.03; 0.89" → "−0.08; 0.65". The other rows hold.
67. "The consensus fell inside v3's range on 26 of 30 scenarios." → "The consensus fell inside v3's range on 28 of 30 scenarios." (Not 27; see L3.)
68. "v3's own upper end (worst case) agreed slightly better (0.46)" → "v3's own upper end (worst case) agreed slightly better (0.50)".
69. "(tau-b 0.63 against 0.36)" → "(tau-b 0.63 against 0.45)".
70. "while v1's stayed below High on 20" → "while v1's stayed below High on 15".
    - Holds: alpha, 21/8/1, "High or Very high on 26 of 30" (the consensus), the C1 figures, the NHIMG margin sentence (0.046), the averaging models' 22, "5 of the 8 other scenarios", and the takeaway.

**V-G**
71. "On the 7 cards where none of the facts v2 reads is missing or partial, its own rule still changed 71% (29/41) of missing tests, against 27% (11/41) under the shared rule." → "On the 5 cards where none of the facts v2 reads is missing or partial, its own rule still changed 89% (24/27) of missing tests, against 37% (10/27) under the shared rule." The second paragraph holds (0.46; +0.03 [−0.12, 0.15]; 21 of 30; 8 and 1; 6 of 8).

**VI**
72. "pinned the exact level on only 7 of 12" → "pinned the exact level on only 7 of 10".
73. **[opinion]** "about two-thirds of inputs rest on it" → "about three-fifths of inputs (59%) rest on it".
74. "(0.43 to 0.46, tentatively)" → "(0.43 to 0.50, tentatively)". "QWK 0.05 and 0.04" and "tau-b 0.40" hold (lowest ends).

**VII**
75. **[opinion]** "two-thirds of the inputs were not mentioned" → "three-fifths (59%) of the inputs were not mentioned".
76. "on 8 of 12 cards, capability evidence, guaranteed at least the current priority, but fixed the exact level on only 7 of 12" → "on 7 of 10 cards, capability evidence, guaranteed at least the current priority, but fixed the exact level on only 7 of 10". The S17 sentence (round 6a) and "31% against 14%" hold.

**VIII**
77. "65% of inputs are assumed normal" → "59% of inputs are assumed normal".

**X**
78. "fell to 28% on the same inputs" → "fell to 23% on the same inputs". This is the own policy (24/103), which matches the 82% (also own policy) **[opinion on which policy to cite]**. "23% to 34%" holds.

**Appendix A**
79. "src/test/: 430 automated tests" → "src/test/: 442 automated tests".
80. Table XVI: add rows for `results/2026-12-05-behavior-recode-10cards/` and `results/2026-12-05-two-extremes-coding/` with their commit once committed (no SHA exists yet). The rows "Recoded inputs fac5b58", "One-fact tests and minimum evidence, all models b702eb8", "Expert agreement analysis 05b8280", "v2 on the v3 inputs (post hoc) 18063ab" and "... minimum evidence and assumed normal to missing (post hoc) 6f6fe2c" are no longer the source of the reported figures.
81. Table note after the signal-score table (line 994 of my extraction, XML paragraph 1040; it begins "*The gap enters likelihood"): "the behavior conditions at 100 describe confirmed misuse, which the coding rule does not score (Section III-B)". After round 6a, III-B no longer says this [evidence-backed]. Either apply item 4 (then this holds), or change it to "the behavior conditions at 100 describe confirmed misuse, which no card states" **[opinion]**. "no card is coded at these levels" holds (no D1.1 or D3 cell at 100 in either arm).
82. A-D: no change if item 4 is applied. Otherwise add the event sentence after "and not-applicable signals follow the specification." **[opinion]**. Note: the text "Section III-B" in A-D uses a non-breaking space.

**Table XIX**
83. Worst case: "27 of 30 cards at HIGH or above; QWK 0.46" → "28 of 30 cards at HIGH or above; QWK 0.50".
    - Holds: v3 (29 of 32; 31%, 14%; 18 of 30; 0.43), NHIMG (3 of 30; 23%; 0.26), v1, equal-weight (round 6a), privilege only, and v2 ("on the same inputs, 29%, with QWK 0.46": the shared policy and the lowest end).

**Appendix B**
84. Table XXI, Worst case column:
    - row "Primary": "0.46" → "0.50";
    - "Ties to lower level": "0.35" → "0.39";
    - "S29 as a gap card": "0.38" → "0.43";
    - "2+ levels apart left out (1)": "0.46" → "0.50";
    - "Flagged cards left out (7)": "0.61" → "0.66".
    - The v3, A vs. B and NHIMG columns hold. The legend's "in no row the comparison with worst case [is rejected]" holds (Holm p 0.65, 0.13, 0.93, 0.72, 0.21).
85. B-C: "It did so on 18 of the 30 scenarios: 12 end at INVESTIGATE and 6 are already at HIGH" → "It did so on 20 of the 30 scenarios: 13 end at INVESTIGATE and 7 are already at HIGH".
86. Table XXII: insert a row "S03 | High to Very high | HIGH" after the S02 row, and a row "S24 | Moderate to High | INVESTIGATE" after the S23 row. The other 18 rows hold.
87. "Source: results/2026-11-14-v2-v3-detail/ (expected outputs, recoded inputs)." → "Source: results/2026-12-05-behavior-recode-10cards/v3-detail/ (expected outputs, recoded inputs)."

**Coding-rule document `docs/research/arm-coding-rule-v2.md`** (owner research-modeler; not edited). Each old string occurs once.
88. T2, event bullet: "(misuse, use by others, usage of a permission, retrieval, download, publication, execution, key" … "**not an unknown**". Add after "No cell.": "Exception (ruling 2026-12-05, post hoc): when the card says the identity's use, or the record that would show its use, is unknown or not supplied, D3.1-D3.3 are missing." **[opinion on wording]**
89. T2, record bullet: "The record is not the subject of any behaviour or" / "lifecycle signal, so it opens none." → "When the card says such a record is not supplied, D3.1-D3.3 are missing (ruling 2026-12-05); the record opens no lifecycle signal." The D2.3 sentence holds.
90. Label departure (f): "unsupplied fact (PARTIAL, marked ambiguous); the coding rule reads it as an event." → "unsupplied fact (PARTIAL, marked ambiguous); since 2026-12-05 the coding rule also reads it as use unknown (D3.1-D3.3 missing)."
91. Table E: "| E9 | Activity records (S03, S08, S19, S21, S30) | Not coded (question 7) | Yes | T2 |" → "| E9 | Activity records (S03, S08, S19, S21, S30) | D3.1-D3.3 missing (ruling 2026-12-05, post hoc; question 7 superseded) | Yes | T2 |".
92. Section 2.4, "### 2.4 Explicit-unknown and related wording that changes no cell". These ten entries now change cells. Annotate each with "D3.1-D3.3 missing (2026-12-05)", or move them to a new subsection:
    - S02 "\"or was accessed by an unauthorized reader\" (event, T2).";
    - S03 "key access history is an event record (T2). No cell.";
    - S05 "\"Actual downloads, external retrieval of the key\" (events).";
    - S08 "\"access log\" (T2; D2.3 stays A)";
    - S17 "(usage is an event, T2; the need is stated).";
    - S19 "\"observed assumption events\" (T2).";
    - S21 "- **S21**: \"Access logs\" (T2).";
    - S22 "\"whether anyone has reused a logged token\" (event).";
    - S24 "\"does not establish whether an external requester received or used the token\" (event).";
    - S30 "\"transaction logs\" (T2).".
93. Section 2.4, S23 ("\"does not establish that an external actor successfully retrieved the secret\" (event).") and S14 ("- **S14**: \"has not been verified\" (event)."): keep them, but add the reason they are not use unknown once the researcher decides Q159.
94. **[opinion]** Row "| S08 | D2.3 | A | Critic: second-coder risk (\"access log\") |": this holds for D2.3. Add "(the same record makes D3 missing since 2026-12-05)".

**Reference pack** (owner research-modeler; not paper text)
95. `SPEC_v3.md` line 161: "(16 scenarios)" → "(14 scenarios)". Lines 168-169: "missing 47/77, degraded 29/77, incorrect 30/134; decisions changed 34, 23, 30" → "missing 37/65, degraded 24/65, incorrect 24/113; decisions changed 32, 21, 24". Same for `docs/nhi-v3-reference/README.md` lines 59-60.

**Not caused by this recode, still in the master** [evidence-backed]: the header "Practicum report, November 2026"; several references end "Accessed: [date]".

## 7. Earlier critique items

- **7-card K1** (the record class was split): **resolved** by the "extended to 10 cards" ruling. The input diff adds S03, S19 and S30 (section 1.1). It is superseded by L1, which is a different card (S23) and a different question ("use" versus "access by others").
- **7-card K2** (NHIMG hybrid): **resolved** by P-085 option A. Both NHIMG files equal their pre-recode codes, and every NHIMG figure equals the original (section 3.3). Q158 answered.
- **7-card K3** (rule text contradicts data): **partly resolved**. Paper III-B clause (4), Tables VI and VII, the S17 paragraphs and the averaging sentences were applied in round 6a and verified. Still open: `arm-coding-rule-v2.md` (L5), and the dangling table-note pointer (L4).
- **7-card K4** (stale locations): replaced by section 6.
- **7-card K5** (v3 identical between the 4-card and 7-card runs): superseded. v3 now changes on S03 and S24 (gap only).
- **7-card K6 and K7**: carry over; K6(iii) no longer applies (section 4).
- **7-card K8** (reproducibility): partly. Tests are rebased to the 10-card folder and pass (surefire, 442). Still open: no commit, no SHA in `run.json`, and the tests read an untracked folder. P-083 (commit and Table XVI part) and P-086 stay open.
- **P-084:** option (i) chosen and applied to the data and the paper; the coding-rule document part is open. **P-085:** option (A) chosen and applied.
- **Self-critique.** In the 7-card critique (4.1) I wrote that the one-sentence rule, applied blind, would make "S19, and arguably S03 and S30, missing". I did not test the retrieval reading the ruling needs for S02 and S05, so I missed S23 (and S14). L1 corrects that omission. My other 7-card claims about S03, S19 and S30 hold in the 10-card data: S19 and S30 change no v3 result; S03 drops resolved to 10 and moves worst case to CRITICAL.

## 8. Language and independence

- [evidence-backed] `run.json`, both READMEs and the addendum say "verification ... not validation" and "post hoc, exploratory".
- [opinion] Nothing here supports an evaluation claim. All figures are on development cards S01–S30, recoded post hoc by coders who are not blind.
- No employer, customer or internal content was found in the reviewed material or used.

## Sources

No new external sources. Repository material only: the synthetic cards, and the project's own code, data, plans and results.
