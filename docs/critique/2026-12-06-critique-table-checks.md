# Critique: figure checks for Tables IX to XV and the V-C paragraphs (2026-12-06)

Reviewer: independent-critic. Scope: the accepted-view paper text (`rev19/cur.txt` in the session scratchpad, paragraphs P313 to P620) checked against the saved run outputs. Read-only: nothing in code, data, results, the spec, the paper or the decision statuses was changed.

**How the numbers were produced.** I wrote my own `python3 -I` scripts in the session scratchpad (not kept in the repository). They recount from these files:
- `results/2026-12-05-behavior-recode-11cards/report5-protocol-all-models/java/output/report5_rows.csv`: Arm 2 rows (`arm` = `arm2`; NHIMG `arm` = `cards`), status `T` only.
- `.../v2-on-v3-inputs/java/output/v2ref_report5_protocol_rows.csv`: `model` = `v2ref-shared`, `arm2`. This file is byte-identical to `results/2026-12-06-holm-set-v2/v2ref-java/primary/` (checked with `cmp`).
- `.../coverage-completion/java/output/perturbation_runs.csv`, `mse_cards.csv` and `mse_sets.csv`.
- `.../v2-on-v3-inputs-mse-a2m/java/output/v2ref_mse_cards.csv` and `v2ref_a2m_summary.csv`.
- `.../unanchored-expert-agreement/output/card_by_card_consensus_and_models.csv` and `primary_and_secondary_by_model.csv`.
- `.../v2-on-v3-inputs/output/agreement_with_consensus_v2ref_and_v3.csv`.
- `results/2026-12-06-holm-set-v2/output/confirmatory_C2_holm_set_v2_primary.csv`.
- `results/2026-12-05-two-extremes-coding/group_counts_and_cards.md`.
- `results/2026-11-27-azure-lab-scoring/v2-report5/*.csv` and `results/2026-12-06-azure-lab-nhimg-intent/scoring/nhimg_predictions_intent.csv`.
- The decisions under the v3 minimum sets were recomputed with `docs/nhi-v3-reference/reference/nhi_v3_reference.py` (`run()`) on `scenarios_v3_signals_v2.json` Arm 2.

All figures are verification of the implementation on the development cards S01–S30. None is validation.

## Summary (ranked by impact on the paper)

| # | Item | Finding | Tag |
|---|---|---|---|
| 1 | Minimum-evidence paragraph (P465), S29 | "Kept the decision on 9 of 10" is correct. But on S29 the floor set moves the decision from MONITOR_REMEDIATE to INVESTIGATE; "the level held but a gap opened" does not say that the decision changed. Also, 5 of the 9 kept decisions carry a gap flag. | evidence-backed |
| 2 | Table IX worst case, blurred | "same as +25 wrong" can be replaced with **8% (9, 0)**, or 9/112 | evidence-backed |
| 3 | Table IX caption n | NHIMG blurred n is 109 (caption 106); the wrong-value n differs from the caption for every model (v3 197, NHIMG 167, PO 59, v2 183) | evidence-backed |
| 4 | Table X | All five rows match. New v2 (same inputs, shared policy) row supplied. | evidence-backed |
| 5 | Table XIII tau-b / AC2 | All values found in the saved outputs; no new bootstrap was needed. Point estimates were recomputed independently and match. | evidence-backed |
| 6 | Table XV v2 under the shared policy | HIGH (gap) on all five for telemetry plus declared; HIGH (no gap) on all five intent cards. This is derived by me from the saved ranges; no saved shared-policy file exists. | evidence-backed (derivation) |
| 7 | "Credential signals 0 of 6" (P464) | The figure is correct for category D1 (credential security). Credential *leakage* (D5.2) changed the decision in 3/4, so the wording invites a misreading. | evidence-backed / opinion |
| 8 | Every other checked cell in Tables IX, X, XI, XII, XIII and the V-C and V-D paragraphs | Matches | evidence-backed |

## 1. Table IX, cell by cell (Arm 2; v2 own-data column not checked)

**Denominator units [evidence-backed].**
- *Range opens*: missing-fact tests on the cards the model resolves, i.e. cards whose baseline is a single level (rows with `baseLow == baseHigh`). It does not count all cards.
- *Decision changed* (missing and blurred): all tested facts on all 30 cards.
- *Wrong, level changed*: all ±25 tests on all 30 cards where the step fits in 0–100. For NHIMG the unit is a 2-point step, and 51 rows that do not fit are skipped (Q67).
- *False reassurance*: the −25 tests. *Unnecessary escalation*: the +25 tests.
- *Exact category*: the cards the model resolves.

| Row | v3 | NHIMG-based | Equal-weight | Privilege only | Worst case | v2 (same inputs, shared) |
|---|---|---|---|---|---|---|
| Missing, range opens | 32/46 = 70% (46 tests on 10 resolved cards) | 6/14 (3 resolved cards) | 29/56 = 52% (11 cards) | 19/22 = 86% (12 cards; D4 only) | n/a (one vector, no range) | 23/36 = 64% (8 cards; D4.3 not read) |
| Missing, decision changed | 32/112 = 29% (3, 29) | 24/106 = 23% (3, 21) | 29/112 = 26% (29, 0) | 11/32 = 34% (6, 5) | 26/112 = 23% (26, 0) | 30/103 = 29% (7, 23) |
| Blurred, decision changed | 24/112 = 21% (1, 23) | 12/**109** = 11% (0, 12) | 10/112 = 9% (10, 0) | 10/32 = 31% (5, 5) | **9/112 = 8% (9, 0)**; see item 3 | 18/103 = 17% (3, 15) |
| Wrong, level changed | 45/197 = 23% | 31/167 = 19% | 20/197 = 10% | 37/59 = 63% | 21/197 = 11% | 44/183 = 24% |
| False reassurance | 31/99 | 22/93 | 7/99 | 13/30 | 12/99 | 22/91 |
| Unnecessary escalation | 14/98 | 9/74 | 13/98 | 24/29 | 9/98 | 22/92 |
| Exact category, evidence alone | 7/10 | 3/3 | 0/11 | 4/12 | 26/30 | 6/8 |

**Item 1 [evidence-backed].** 46 = 112 missing tests − 66 tests on cards whose baseline is already a range (`report5_tables.md`, Arm 2 all: category-sensitive 98/112, of which 66 were already a range; 98 − 66 = 32). My recount puts all 46 point-baseline missing tests on exactly v3's 10 resolved cards: S06, S10, S12, S13, S14, S17, S18, S26, S29, S30. So 70% is a rate per test on resolved cards, not per card. On the false-reassurance row, every counted under-report lowered the lowest level, for all models. The protocol's "opposite-direction shifts" count is 0.

**Item 2 [evidence-backed].** The NHIMG-based model resolves 3 cards: S05, S06 and S21. The pre-set rule (P272; `report5_tables.md` header "only with at least 8 cards") gives counts without a percentage below 8 cards, so "6/14" and "3/3" follow that rule. The same rule applies to v2 (8 cards: S01, S06, S10, S14, S17, S18, S29, S30), which sits exactly at the threshold, so "75% (6/8)" is allowed.

Opinion: the rule is applied per column of cards, but the other NHIMG rows (for example 23%) are over 30 cards, so they correctly show percentages. A footnote saying that "6/14" and "3/3" are counts because NHIMG resolves only 3 cards would prevent a reader from thinking they are typos.

**Item 3 [evidence-backed].** For worst case, all 109 non-trivial blurred rows have status DG: worst case reads only the upper value, and a blurred upper value equals v+25.
- `coverage-completion/java/output/run_summary.txt` reports "B3 F4a degenerate check: 224 rows; 0 differ from their F4b +25 twin (or baseline)" (112 per arm).
- The +25 twins give 9/98 decision changes, all up.
- The 14 stated facts already at 100 cannot rise, so blur leaves them at baseline (14 cells, listed in my script output: S05 D5.2, S06 D2.1, ... S30 D6.1).

Over the 112 stated facts the cell is **8% (9, 0)**; over the 98 facts where +25 fits it is 9% (9/98). I recommend "8% (9, 0)", which keeps n = 112 as the caption says. The 3 non-DG blurred rows (S04) do not change the decision.

**Item 3a, caption [evidence-backed].** The caption gives one n per model, but the rows use different n:
- NHIMG: missing 106, blurred 109, wrong 167.
- Every model: wrong n is 197 for v3, EW and WC, 59 for PO and 183 for v2, not the caption's 112/32/103.

Suggested caption text (opinion): "n = missing/blurred tests; wrong-value n is given in the false-reassurance and escalation rows."

## 2. Exact category and priority floor (item 4)

**What they count [evidence-backed, from P299 and `mse_cards.csv`].** Both run only on cards the model resolves. Inputs not in the set are made unknown.
- *Priority floor*: the smallest set of stated facts that keeps the lowest level at or above the current level.
- *Exact category*: the smallest set that also keeps the upper level at the current level (low = high = current).
- "Evidence alone" means only stated facts may be in the set. "Assumption-inclusive" also allows assumed-normal facts.
- TRIVIAL means the empty set already suffices (0 facts).

| Model | Floor found (evidence only) | Facts needed | Exact found (evidence only) | Facts needed | Exact, assumption-inclusive |
|---|---|---|---|---|---|
| v3 | 10/10 | 2 or 3 (5 × 2, 5 × 3); mean 2.5 | 7/10 | 3 or 4 (6 × 3, 1 × 4); mean 3.14 | 10/10; the 3 others need 14 (S13) or 15 (S26, S29) |
| NHIMG-based | 3/3 | 1 or 2 (2 × 1, 1 × 2); mean 1.33 | 3/3 | 1 or 5 (2 × 1, 1 × 5); mean 2.33 | same |
| Equal-weight | 11/11 | 0 to 4 (2 trivial, 2 × 2, 6 × 3, 1 × 4); mean 2.36 | 0/11 | n/a | 11/11; 12–17 facts, mean 13.5 |
| Privilege only | 12/12 | 1 on all 12 | 4/12 | 1 or 2 (3 × 1, 1 × 2); mean 1.25 | 12/12; 1–3, mean 2.25 |
| Worst case | 30/30 | 0 on all 30 (all trivial) | 26/30 | 0 or 2 (21 trivial, 5 × 2); mean 0.38 | 30/30; the 4 others need 14 or 15 |
| v2 (same inputs) | 8/8 | 1 or 2 (1 × 1, 7 × 2); mean 1.88 | 6/8 | 2 or 3 (4 × 2, 2 × 3); mean 2.33 | 8/8; S01 and S29 need 16 |

Sources: `coverage-completion/java/output/mse_cards.csv` (Arm 2; NHIMG "cards (first-pass)", the primary, not the N-S2 companion) and `v2-on-v3-inputs-mse-a2m/java/output/v2ref_mse_cards.csv`. Both agree with the `report5_tables.md` "MSE" rows and with `recount_stdout.txt` ("ALL MATCH").

Opinion: the worst-case 26/30 is mostly trivial. 21 cards need 0 facts, because the upper vector of an all-unknown card is already at the card's level. "87%" therefore does not measure how much evidence worst case needs. A footnote "(21 with no facts)" would stop a reader from reading it as a strength.

## 3. Table X (item 5) [evidence-backed]

Recounted from `decisionDirection` and `baseDecision → pertDecision` in the same rows as Table IX:

| Model | Missing (up, down) | Main moves under missing | Wrong (up, down) | Paper |
|---|---|---|---|---|
| v3 | 3, 29 | HIGH→INV 18; CRIT→HIGH 9; MON→INV 3; CRIT→INV 2 | 9, 23 | match |
| NHIMG-based | 3, 21 | HIGH→INV 19; INV→HIGH 3; CRIT→INV 2 | 4, 12 | match |
| Equal-weight | 29, 0 | MON→INV 18; LOW→INV 11 | 11, 8 | match |
| Privilege only | 6, 5 | MON→INV 6; CRIT→HIGH 3; HIGH→INV 2 | 23, 8 | match |
| Worst case | 26, 0 | HIGH→CRIT 17; INV→HIGH 6; MON→HIGH 3 | 9, 12 | match |
| **v2 (same inputs, shared policy)** | **7, 23** | **HIGH→INV 16; MON→INV 7; CRIT→INV 5; CRIT→HIGH 2** | **21, 17** | new row |

The v2 row comes from `v2ref_report5_protocol_rows.csv`, `v2ref-shared`, arm2, T rows (n = 103 missing, 183 wrong). The rates file `v2ref_report5_protocol_rates.csv` (SHARED, arm2, all) gives the same "30/103 (7 up, 23 down)" and "38/183 (21 up, 17 down)".

Opinion: v2's row breaks the paper's simple pattern. It moves up 7 times, always MON→INV, and down 23 times, with 5 CRIT→INV, which v3 has only twice. That is consistent with P408's start-position explanation, but the text should not imply that v2 behaves like v3.

## 4. Per signal, P464 and Table XI (item 6) [evidence-backed]

v3, all three conditions (missing, blurred, wrong), on its 10 resolved cards: **55/175 changed the decision (31%)**. By category:

| Category | Changed / tests |
|---|---|
| D1 credential security | 0/6 (all D1.1) |
| D2 lifecycle | 2/14 |
| D3 behavior | 3/12 |
| D4 capability, including D4.3 | 25/63 (40%) |
| D5 exposure | 3/4 |
| D6 consequence | 22/76 (29%) |

Every Table XI row matches: D6.1, D4.1, D6.2, D4.3, D5.2, D4.2 and D1.1 give card counts, missing/blurred/wrong and totals exactly as printed. Source: `report5_rows.csv`, model v3, arm2, T, restricted to the 10 resolved cards.

"Credential signals changed the decision in 0 of 6 tests" is true of D1 (credential security). Credential leakage (D5.2, an exposure signal) appears in Table XI at 3/4. Suggested wording (opinion): "credential-security signals (D1)".

**Other models.** Per-signal data exist in the saved rows for every model. Each model is counted on its own resolved cards; the cards differ by model, so the rates are not comparable across columns.

| Model (resolved cards) | Tests / changed | By category (changed / tests) |
|---|---|---|
| NHIMG-based (3: S05, S06, S21; factor units) | 48 / 8 | C 3/12; R 0/2; W 2/3; age 0/3; exposure 2/9; ownership 0/4; privilege 1/3; usage 0/12 |
| Equal-weight (11) | 208 / 50 | D1 4/18; D2 1/17; D3 0/8; D4 12/66; D5 8/19; D6 25/80 |
| Privilege only (12) | 84 / 38 | D4 38/84 (reads D4 only) |
| Worst case (30; every card is "resolved" by construction; the blurred rows are DG, so missing and wrong only) | 312 / 47 | D1 3/49; D2 1/17; D3 4/12; D4 6/91; D5 1/37; D6 32/106 |
| v2 same inputs, shared (8) | 133 / 40 | D1 2/9; D2 3/17; D4 13/40 (D4.3 not read); D5 3/8; D6 19/59 (no D3 stated on its resolved cards) |

## 5. Minimum evidence, P465 (item 7) [evidence-backed]

All claims match `mse_cards.csv` (v3, arm2, evidence-only):
- floor size 2 or 3 (mean 2.5) on 10/10;
- D6 appears in every set;
- D4 appears in 7 (S12, S14, S17, S18, S26, S29, S30);
- D6.1 is essential on 5 (S12, S13, S17, S18, S30) and D4.1 on 4 (S12, S14, S17, S30);
- exact category on 7/10 with 3 or 4 facts, and 14 or 15 facts on the other 3;
- equal-weight exact category on 0/11.

**"9 of 10" against Table IX's 7/10.** These are two different targets.
- The **floor** (Table IX does not report it) keeps the lowest level. I recomputed with the reference code the decision v3 gives when only each minimum floor set is known:
  - S14, S17, S18 and S30: exact, decision unchanged with no gap flag (4 cards).
  - S06, S10, S12, S13 and S26: lowest level stays High, the upper level opens to Very high, and the decision stays HIGH but **with a gap flag** (5 cards).
  - S29: lowest level stays Low, the upper level opens to Very high, and the shared policy lifts the decision **MONITOR_REMEDIATE → INVESTIGATE**.
  - So the decision is kept on 9 of 10, but it is kept *without* a gap flag on only 4.
- The **exact category** (Table IX row) also fixes the upper level. That is possible on 7/10 (all but S13, S26 and S29). The two figures do not conflict: 9/10 counts the decision under the floor set, 7/10 counts the exact level.

Suggested wording (opinion): "They kept the decision itself on 9 of 10 (on 5 of them with a gap flag); on S29 the lowest level held but the range opened, so the decision rose to INVESTIGATE."

## 6. Table XIII, tau-b and AC2 (item 8) [evidence-backed]

Lowest level against the consensus, 30 scenarios. CIs are card-level bootstrap, B 10,000, seed 20261125, taken from the saved outputs.

| Model | QWK | Kendall tau-b [95% CI] | Gwet AC2 [95% CI] | Below/above |
|---|---|---|---|---|
| v3 | 0.43 [0.25, 0.62] | 0.63 [0.46, 0.76] | 0.74 [0.59, 0.87] | 18/0 |
| NHIMG-based | 0.26 [0.11, 0.42] | 0.48 [0.25, 0.69] | 0.48 [0.28, 0.68] | 23/1 |
| Equal-weight | 0.04 [0.01, 0.07] | 0.40 [0.10, 0.65] | −0.72 [−0.98, −0.34] | 30/0 |
| Privilege only | 0.18 [0.06, 0.32] | 0.42 [0.16, 0.65] | 0.14 [−0.19, 0.48] | 26/2 |
| Worst case | 0.49 [0.08, 0.69] | 0.43 [0.09, 0.67] | 0.91 [0.86, 0.95] | 2/14 |
| v2 same inputs | 0.46 [0.20, 0.69] | 0.55 [0.30, 0.73] | 0.85 [0.75, 0.93] | 15/0 |

Sources:
- The first five rows: `unanchored-expert-agreement/output/primary_and_secondary_by_model.csv` ("lowest end" rows; "Guide-based" = NHIMG-based).
- v2: `v2-on-v3-inputs/output/agreement_with_consensus_v2ref_and_v3.csv`, row "v2 (reference) on v3 inputs (Arm 2), lowest end of risk range". Its paired-difference file states the same resamples (seed 20261125, B 10000).
- QWK differences and Holm p (+0.17; 0.068 / +0.39; <0.0001 / +0.25; <0.0001 / −0.06; 1.00 / −0.03; 1.00): `results/2026-12-06-holm-set-v2/output/confirmatory_C2_holm_set_v2_primary.csv`. All match the paper.

Independent check: I recomputed the point estimates of QWK (quadratic weights), tau-b and AC2 in pure Python from the card-level file and `v2ref_baseline_both_arms.csv` (arm2 `lowest_level`). For example, v2 gives 0.456 / 0.547 / 0.846 and v3 gives 0.429 / 0.629 / 0.743; all six models match to two decimals. I did not rerun the bootstrap, so the CIs are the implementer's.

## 7. Lab, Table XV v2 column under the shared policy (item 9) [evidence-backed derivation]

There is no saved shared-policy output for v2 on the lab. I applied the shared rule (lowest level gives the decision, and at least INVESTIGATE if the range spans levels) to the `possible_category_range` in `results/2026-11-27-azure-lab-scoring/v2-report5/`. Arm 1 and Arm 2 are identical.

| Card | Telemetry plus declared: range → shared decision | Intent card: range → shared decision | Telemetry only (for reference) |
|---|---|---|---|
| L01 | HIGH–CRITICAL → **HIGH, gap flag** | HIGH–HIGH → **HIGH** | MON–CRIT → INVESTIGATE (gap) |
| L02 | HIGH–CRITICAL → **HIGH, gap flag** | HIGH → **HIGH** | MON–CRIT → INVESTIGATE (gap) |
| L06 | HIGH–CRITICAL → **HIGH, gap flag** | HIGH → **HIGH** | MON–CRIT → INVESTIGATE (gap) |
| L07 | HIGH–CRITICAL → **HIGH, gap flag** | HIGH → **HIGH** | LOW–CRIT → INVESTIGATE (gap) |
| L10 | HIGH–CRITICAL → **HIGH, gap flag** | HIGH → **HIGH** | MON–CRIT → INVESTIGATE (gap) |

Under the shared policy v2 would show HIGH on all five lab identities, the same as v3's column, instead of "gap". Its prediction (HIGH on all five) would then match its lab result on every card.

Caveat (opinion): this is my derivation, not a run. The Report 5 "category" scale is the action scale (LOW … CRITICAL), which the 2026-11-28 v2-on-v3 runner maps one to one to levels. If the paper uses these values, a one-line saved output from the java-implementer should back them. The NHIMG intent figures (L01 HIGH; L02, L06, L07, L10 INVESTIGATE) match `nhimg_predictions_intent.csv` and the "HIGH, INV*" cell.

## 8. Policy of the v2 figures in Table XII and P503 (item 10) [evidence-backed]

- **Table XII v2 row.** These are shared-policy figures: 298 tests, upper level raised 22 (7%), gap flag opened 22 (7%), decision changed 9 (3%, all S01, all up). Source: `v2ref_a2m_summary.csv`, `shared,arm2,F3a`. Under v2's own policy the same test gives gap 53 (18%) and decisions 40 (13%; 9 up, 31 down; S01, S06, S10, S18). The † "shared policy" label is therefore correct and necessary.
- **All at once, "1 of 30".** Shared (`shared,arm2,F3b`: 1, S01). Own policy would give 4/30.
- **Two extremes, "3".** Shared (`two-extremes-coding/group_counts_and_cards.md`: (a) 3 = S01, S15, S22). "The reverse never happened under the shared policy" is correct and the qualifier matters: under v2's own policy, N is higher than M on 13 cards.
- **The other Table XII rows match** (`coverage-completion` `perturbation_runs.csv`, arm2):
  - v3 F3a: 41/298 upper, 33 gap, 12 decision (all S29);
  - EW: 69 (23%), 26 (9%), 26 (9%);
  - PO: 8/27, 8/27, 3/27;
  - WC: 41 (14%), n/a, 41 (14%).
- **All-at-once figures.** v3 1/30 (S29) and EW 11/30 match.

## Earlier items

- 2026-12-06 professor review: the spot checks there (Table IX, Table XIII) still hold on the final outputs. This review extends them to every cell [evidence-backed].
- Still open from that review: the stale `run.json` `code_commit` (not rechecked here), and P-090 and P-091 (Proposed).

## Not covered

- The v2 (own data) column (being removed).
- P551's 24/27 and 10/27.
- P408's "kept its upper level in 27 of 29".
- The bootstrap intervals themselves (taken as saved).
