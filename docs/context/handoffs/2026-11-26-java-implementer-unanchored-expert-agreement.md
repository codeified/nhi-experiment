# Handoff 2026-11-26 (java-implementer): unanchored expert round analysis

## What was done
Ran the accepted plan `docs/research/unanchored-expert-analysis-plan.md` (P-076, plan commit 4ec33b6) on the pseudonymised extract (SHA-256 266126e6440b99395b4505c5e21cb64764b7f8534a4eb12bd24344c4e082278f, checked in the script and by hand). No raw rating file was opened. No model, input, parameter or Java change. Not committed (task instruction); code SHA pending.

## Files
- `results/2026-11-26-unanchored-expert-agreement/` : `run.json`, `analysis_stdout.txt`, `scripts/analysis_unanchored_v1.py`, `output/` (12 files: expert_reference_and_gate, primary_and_secondary_by_model, confirmatory_C1, confirmatory_C2, qwk_with_each_expert_separately, card_by_card_consensus_and_models, sensitivities, side_comparisons, expert_expert_alpha_by_set, exploratory_v3_groups, crosscheck_pure_python_point_estimates.txt, facts.json).
- `docs/context/STATE.md` (Implementation section) updated.

## Decisions implemented
P-076 (plan), P-077 storage rules, rulings of 2026-11-25/26 (Q134, Q137, Q139, Q142, Q143 side comparisons, 2+ apart counted only).

## Tests
403 tests, 0 failures, 0 errors, 0 skipped (`mvn -o -q clean test`). Script self-tests (hand-worked QWK, tau-b, alpha, Holm) pass; pure-Python cross-check 0 mismatches (same author: verification).

## Headline numbers (30 cards; lowest end; QWK with consensus, 95% card-cluster bootstrap)
v3 0.43 [0.25, 0.62]; Guide-based 0.26 [0.11, 0.42]; v1 0.05 [0.01, 0.09]; Equal-weight average 0.04 [0.01, 0.07]; Privilege only 0.18 [0.06, 0.32]; Worst case 0.46 [0.05, 0.67]; v3 Arm 1 0.43 [0.25, 0.62]; v2 (reference) 0.71 (29 cards, point only, descriptive).
Expert-expert QWK 0.70 [0.39, 0.88]; ordinal alpha 0.676 (gate passed, tentative band 0.667 to 0.800: confirmatory statements say "tentative"). Flags A 5, B 3, either 7. Cards 2+ apart: 1 (count only).
C1: v3 minus expert-expert -0.28 [-0.44, -0.04].
C2 (v3 minus model; Holm-adjusted p): Guide-based +0.17 [0.02, 0.34], 0.046 (rejects); v1 +0.38, Equal-weight +0.39, Privilege only +0.25 (all <0.0001, reject); Worst case -0.03 [-0.24, 0.32], 0.89 (no evidence; worst case is above v3 on the point estimate).
Side (a) 16 cards: v3 0.39; C1 -0.33; Guide-based diff +0.05 [-0.14, 0.26] not rejected; Worst case -0.12. Side (b) 28 cards: v3 0.47; C1 -0.25 [-0.43, -0.00]; Guide-based +0.20 rejects; Worst case -0.02.
Flag sensitivity (23 cards): v3 0.49; C1 -0.22 [-0.40, 0.03]; Guide-based diff +0.19, Holm does not reject.

## Readings where the plan is silent (please confirm or rule)
1. Kendall tau-b (5.3.4) uses each model's risk level (lowest end for the lowest-end row, upper end for the upper-end row) vs the consensus.
2. Sensitivities (ties lower, drop 2+ apart, flag, S29-as-gap) rerun the primary measure, expert-expert QWK, C1 and C2, same as the side comparisons (the plan says so only for the side comparisons).
3. v2 (reference): five actions mapped LOW=Very low ... CRITICAL=Very high using `finalAction`; S02 (not evaluable) left out; point estimates only, no interval, no test.
4. Breach-analogue untagged group (n=8) shown descriptive only because plan 5.4 says so, although 8 is not under 8.
5. Arm 1 side check shown for v3 only (plan 5.3.1); not for the other models.
6. Bootstrap p-values of exactly 0 are written "<0.0001"; Holm applied over the five C2 p-values per set. Resamples where a statistic was undefined: 1,266 in total, all in the secondary upper-end tau-b (Equal-weight average 1,252; Guide-based 13; Privilege only 1); none in QWK, alpha, C1, C2.
7. Krippendorff alpha interval is bootstrap, descriptive; the gate uses the point estimate only.

## What the critic should check
Consensus rule (ceil of mean), the alpha formula (ordinal metric; hand-worked test in the script), the paired-resample design (resample stream depends on the card set, so identical sets share resamples), Holm and p-value definition, that no committed file reveals an individual expert's per-card rating or flag (card table has consensus only; only counts for flags and 2+ apart), and the readings above. Note the worst-case row: it is above v3 on the point estimate in the primary and all sensitivities except ties-lower and S29-as-gap.

## Name scan
Participant labels are only Expert A and Expert B. Capitalised-word review plus the researcher's name: 0 hits. Agents do not hold the reviewer names, so the plan's named scan by the researcher is still required before commit. Raw-file hashes: placeholder in run.json.

## Open questions
None blocking; items 1 to 5 above are readings to confirm.

## Follow-up 2026-11-26 (critique issues 5 and 7; researcher rulings; not committed)
- **Moved to local-review/ (gitignored, `results/*/local-review/`):** `sensitivity_drop_2plus_LOCAL_ONLY.csv` (13 rows), `sensitivity_flag_LOCAL_ONLY.csv` (13 rows), `alpha_flag_sensitivity_LOCAL_ONLY.csv` (1 row). Removed from committed files: sensitivities.csv (26 rows), expert_expert_alpha_by_set.csv (flag row), facts.json and stdout (the drop-2+ set size 29). Counts only remain (1 card 2+ apart; 7 flagged; 5 and 3 flags).
- **Flag-row leak test (committed files only):** from the committed per-card consensus and model levels, I computed v3, Guide-based, v1, Equal-weight, Privilege only and Worst case QWK (lowest end) for every one of the 2,035,800 ways to leave out 7 cards, and kept those matching the six reported 23-card values at 2 decimals. Result: 53 candidate sets; the true flagged set (read from the extract, boolean check only) is among them; one card is in all 53 and 14 cards in none, so 15 cards' flag status is inferable. Not "very few", but a large narrowing plus certain individual cards, so the flag rows were moved. The expert-expert alpha and QWK on those 23 cards would narrow further, so that row moved too.
- **CSV header (issue 7):** `write()` now quotes header fields that contain a comma; the card file header has 13 fields like its rows. All other output CSVs checked: equal field counts, no other header had a comma. Regenerated with the same command and inputs.
- **Numbers unchanged:** card_by_card body identical (header line only differs); sensitivities.csv equals the old file minus the 26 moved rows; alpha file minus the flag row; facts.json minus set_sizes.drop_2plus; all other outputs byte-identical; the local files equal the old rows. Crosscheck mismatches 0. Script SHA-256 updated in run.json (2191d252...64211500).
- **v2 (reference):** kept as a descriptive record; note added to run.json that the paper does not report it.
- **Left for the researcher:** the local-review files are for review only. The aggregate counts in facts.json (set size 23 for the flag set) stay. Tests: no Java change (403 tests last run). Not committed; raw-file hashes and name scan still outstanding.
