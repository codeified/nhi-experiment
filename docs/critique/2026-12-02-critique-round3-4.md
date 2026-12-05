# Critique: paper rounds 3 and 4, and the researcher's own edits between them (2026-12-02)

**Reviewed.** These are scratchpad copies, not the master `docs/research/ieee/main.docx`:
- (a) Claude's round-3 output, accepted-text dump `a.txt`;
- (b) the researcher's latest saved version, `b.txt`;
- (c) the round-4 candidate `r4/main_new.docx`, dump `c.txt`.

The edit scripts were not used as evidence.

**Method.** All checks ran with `python3 -I` from a scratch folder outside the repository.
- I diffed a→b and b→c word by word.
- I listed every in-text table reference, including references that use a non-breaking space.
- I checked rows marked deleted in the `.docx` tables.
- I recounted codes from `docs/nhi-v3-reference/data/scenarios_v3_signals_v2.json` and checked the old-to-new
  recode against `scenarios_v3_signals.json`.
- I recounted perturbation rows (v3 and equal-weight, `arm2`) from
  `results/2026-11-14-v2-baselines/java/output/perturbation_runs.csv`.
- Agreement figures came from `results/2026-11-26-unanchored-expert-agreement/output/` (`sensitivities.csv`,
  `confirmatory_C2.csv`, `primary_and_secondary_by_model.csv`, `facts.json`). For the two aggregate local-review
  sensitivity files I read only the aggregate rows, not raw ratings.
- Sensitivity definitions came from `scripts/analysis_unanchored_v1.py` (lines 209–227 and 483–497).
- The NHIMG material came from `docs/sources/nhimg/guide.txt` (lines 150–247), `docs/research/nhimg-model.md` §5,
  `docs/research/nhimg-card-scores.md` §2.1 and `src/main/resources/threemodel/nhimg_card_codes_first_pass_v2.json`.
- Model code: `WeightedAverageModel.level` and `PrivilegeOnlyBaseline`.

## Check table

| # | Claim in the candidate (c) | My value | Verdict |
|---|---|---|---|
| 1 | "Arm 1/Arm 2" removed | 0 occurrences of "arm" in c. Every remaining figure is the arm-2 value: A 331, S 100, M 60, S0 12, R 4, NA 3 (510); tests 112 / 331; the S01 range Low–Moderate is INVESTIGATE. No figure depends on Arm 1 (the arms differ in 17 D4.3 cells, A→M only; v3 QWK 0.43 in both) | Pass [evidence-backed] |
| 2 | Table IV is a single column; empty tables after Table IV and Table XIX in the dump | The two "empty" tables have 8 of 8 rows marked deleted. Word removes them when the changes are accepted | Pass, a dump artefact [evidence-backed] |
| 3 | "Signal categories" rename | One leftover: the Table II note says "one row per group" | Minor fix R10 [evidence-backed] |
| 4 | Impact formula "on levels 0–4" | Matches Table VII (min(⌈3.5⌉, 4)) | Pass [evidence-backed] |
| 5 | V-F: QWK 0.05 / 0.04 / 0.18 against 0.43, Holm p < 0.0001 each | `confirmatory_C2.csv`: all three "<0.0001"; QWK 0.05, 0.04, 0.18; v3 0.43 | Match [evidence-backed] |
| 6 | V-F: "ranges from about 0.04 to 0.05 with other bootstrap seeds in the critic's re-runs" | My 2026-11-27 re-runs: Holm p 0.040 to 0.056. The 2026-11-27 ruling says "between 0.04 and 0.06". The wording predates round 3 | Mismatch, fix R5 [evidence-backed] |
| 7 | A-E: four v3 changes; * note says no card is coded D1.1 = 100 or behavior = 100 | Matches SPEC_v3 lines 16, 29, 31, 50–64. No D1.1/D3.x cell is 100 in arm 2. D5.2 anchors: SPEC_v3 line 46 says they are not in the v3 pack (Q35), so Table XVIII's D5.2 rows rest on Report 5 | Pass; D5.2 note still open (earlier F10(d)) [evidence-backed] |
| 8 | Table XIX "What we observed" | Every figure is in `results/` or in Tables IX/XIII. One wording error: v3 "moved urgent decisions down to INVESTIGATE, never lower". 9 of 29 downward moves are CRITICAL→HIGH, and 3 moves are upward (S29) | Fix R7 [evidence-backed] |
| 9 | Table XXI: 0.43/0.46/0.70/+0.17; 0.046 · 0.60/0.35/0.70/+0.33; <0.0001 · 0.43/0.38/0.70/+0.17; 0.046 · 0.43/0.46/0.79/+0.17; 0.056 · 0.49/0.61/0.71/+0.19; 0.076 | All 20 values match `sensitivities.csv` and the aggregate local-review rows. The rejections stated in the note hold (privilege only in the ties-lower row: Holm 0.0012; worst case never rejected: 0.065, 0.65, 0.93, 0.40) | Match [evidence-backed] |
| 10 | Table XXI note: row meanings | Ties lower = `floor((A+B)/2)`, so it applies only to splits with no middle level. S29 gap = the pre-Q109 codes D4.1/D4.3 R[25,100] (`run.json`). "2+ apart" = `gap < 2` kept, 1 dropped. "Flagged" = `nei_flag` by either expert, 7 (A 5, B 3) | Accurate [evidence-backed] |
| 11 | NHIMG: five outcomes Note/Low/Medium/High/Critical, four overrides, bands, matrix, anchors (Table XX) | Guide lines 220–247: same matrix, bands "0 to below 3 / 3 to below 6 / 6 to 9", four overrides. Anchors condensed (the "cloud account administrator" example is dropped, as the note discloses). Outcome map Note 0 … Critical 4 = `nhimg-model.md` l.100 (tagged opinion there) | Match [evidence-backed] |
| 12 | "Overrides 2 and 4 never apply to S01–S30" | Code file: COMP "no" on 30/30 cards; HUMAN "ns" on 30/30. DORM_ADM "yes" on 1 card; LEAK ext 2, int 2, ne 4 | True [evidence-backed]. Override 1 fires only on external leaks (LEAK = ext; N-S6 is the broad variant), so state it (R9) |
| 13 | A-G three channels; control "bounded by criticality" | `nhimg-card-scores.md` l.108–109: `MAX(Ctrl_ch, MIN(W,C), MIN(R,S))`, Ctrl_ch = MIN(9, C) | Match [evidence-backed] |
| 14 | "An unknown factor … takes 3 in the low pass (as per the guide's 'at least Medium')" | The guide (l.370) puts "at least Medium" on likelihood. Applying it per factor is our reading (P-020 N8; critique P-047: 3 can exceed a legitimate completion) | Overstated, fix R8 [opinion] |
| 15 | Equal weight: "dividing it by 25 and rounding gives a level from 0 to 4" | `level = floor((2t+25)/50)`, i.e. t/25 rounded half up, capped at 4. S17 by hand: low 22.2 → 1, high 33.3 → 1 (Low) | Match [evidence-backed]. "Eleven assumed-normal ones" leaves out the 2 missing signals, which count 0 in the low pass (optional) |
| 16 | Privilege only: level = max(D4.1, D4.2, D4.3) ÷ 25 | `lo / 25` on the max, with D4.3 uncapped | Match [evidence-backed] |
| 17 | Blurred test: 112 tests for v3 | F4a arm 2: 112 rows, 24 changes (1 up, 23 down); range opens 26/60 = 43% | Match [evidence-backed]. "Like every change, it is applied to one stated fact at a time" is false for the assumed-normal-to-missing test (unstated facts, plus an all-at-once variant) and for the category shift in V-E (fix R6) |
| 18 | Minimum evidence: floor = "level cannot fall below current"; exact = "cannot fall nor rise" | P-054: floor = low ≥ baseline level; exact = low = high = baseline | Faithful [evidence-backed]. "A floor is enough to act on; an exact category is needed to classify it" is opinion, acceptable |
| 19 | Statistics: "each interval is a 95% percentile bootstrap interval from 10,000 resamples" | V-E reports an interval "with 2,000 resamples" (`results/2026-11-14-v2-pattern-tables/`) | Internal contradiction, fix R4 [evidence-backed] |
| 20 | Statistics: "because intervals from fewer cards are unreliable" | The plan gives no reason. The 8-card rule comes from P-055 / plan §11 item 9, "Q33 small-group rule applied by analogy (opinion)". The clustering reason (tests nested in cards) matches plan §6 | Label as our choice (R4) [evidence-backed] |
| 21 | Table X "how to read" note | v3 18 HIGH→INV, 9 CRIT→HIGH, 3 MON→INV, 2 CRIT→INV; equal-weight wrong values: 12 downward moves, all from +25 | Match [evidence-backed] |
| 22 | Renumbering XX→XXI, XXI→XXII; new XX | 22 captions in order. Every in-text reference points to the intended table (XX ×2 = NHIMG anchors; XXI ×1 = sensitivities; XXII ×2 = flagged cards) | Pass [evidence-backed] |
| 23 | NHIMG codes "by an AI agent and reviewed by the researcher" | No review is recorded in DECISIONS.md, STATE.md or the handoffs. The model input file's own status says "Provisional … Awaits the researcher's re-coding and adjudication (R-3, Q21). Not a researcher-approved data addition." Limitations and Table XIX say "provisional AI first pass" | Unsupported and contradicts the paper, R1 [evidence-backed] |
| 24 | Researcher's deletion of IV-F "Disclosures" | Still disclosed in Limitations: recoded after results; not blind; post-hoc breach check and v2 run. **Now disclosed nowhere:** (i) 38 of 510 cells recoded (recount: 38 in both arms); (ii) S29 coded three times with its label known; (iii) coding an unstated need as missing was chosen after results, and the earlier choice changes S01; (iv) the breach mapping is our own, not re-coded independently, and departs from P-024 (2026-11-27 ruling, item 2, required this disclosure) | Loss of required disclosure, R2 [evidence-backed] |
| 25 | Deleted in-place post-hoc labels (V-F, V-G), "(some set after the export…)" (IV-D), "never with a label" (IV-A), "They saw no model output, draft value or score" (IV-C) | V-G and V-F carry no post-hoc label in the text. Table XIII † and Table IX still say post hoc. IV-D's "(Section VIII)" now points to Limitations as if the rules were there. P79 still says "rated without any codes or model output", and IV-C says "without any draft". "Never with a label" was the anti-circularity safeguard of P-054 | R3, R11 [evidence-backed]; how much to restore is the researcher's call |
| 26 | Deleted IV-E agent sentences; the AI use statement remains | The statement covers drafting, code, the critic agent, sources and "made every research decision". It does not cover AI agents coding the inputs or proposing model and analysis rules, though Limitations covers the coding. "October to November 2026" and [21] "Oct.–Nov. 2026" are now false (round 4 is dated 2026-12-02). "The implementing agent" in IV-E is now undefined | R2b (date) [evidence-backed]; completeness is a researcher decision [opinion] |
| 27 | Researcher's new Worst case and v2 wording | Worst case: the NHIMG-based model also gives an unknown factor its maximum (9) in the high pass, so "Unlike NHIMG …" contrasts the wrong things. Assumed-normal facts stay 0 in worst case. v2: "an earlier variant of v3" reverses the lineage (v3 was derived from v2) | Inaccurate, R7 [evidence-backed] |
| 28 | Researcher's v1 edit | Deleting "(its eight inputs are filled from the 17 signals by a fixed crosswalk)" leaves "It combines them" with no referent, and readers cannot tell how 17 signals feed 8 inputs. "This was project's" is ungrammatical | R7 [evidence-backed] |
| 29 | Standing constraints | Only "Expert A/B" appear. No text implies that experts and models saw the same card text. "Validation" is used correctly | Pass [evidence-backed] |

## Required fixes (ranked by impact)

**R1. The NHIMG "reviewed by the researcher" claim (P82)** [evidence-backed]. Unless a review record is added (see
D1), replace the last sentence of P82 with:
> "Its inputs were coded directly from the card text against the guide's own definitions, not translated from v3's
> signals. The codes are a provisional first pass by an AI agent that had seen v3's coding, and have not been
> re-coded independently."

[opinion] Because the coder was not blind to v3 (P-029: "it wrote the v3 crosswalk earlier"), the current wording "so
that it would not inherit v3's reading" states an aim as if it were achieved.

**R2. Restore the lost disclosures, in the Limitations bullet "Coding after results"** [evidence-backed for the facts;
where they go is the researcher's call]. Replace the bullet with:
> "Coding after results. The inputs were recoded once after first results existed (38 of 510 signals), by the
> researcher with an AI coding agent, neither of them blind; one card (S29) was coded three times with its label
> known. Coding an unstated access need as missing, rather than assumed normal, was also chosen after results
> existed; the earlier choice changes one v3 decision (S01). The NHIMG-based codes are a provisional AI first pass.
> No blind second coder has measured how ambiguous the coding is."

**R2b. AI-use dates** [evidence-backed]. "October to November 2026" → "October to December 2026", and in [21],
"Oct.–Nov. 2026" → "Oct.–Dec. 2026". Also "analysis run is saved" → "each analysis run is saved". In IV-E,
"by the implementing agent (not independent)" → "by the AI implementing agent (not independent)".

**R3. In-place labels for the post-hoc checks** [evidence-backed; CLAUDE.md requires post-hoc items to be labelled].
- V-G: "Question: … same facts? v2 was run" → "… same facts? In a post-hoc check, v2 was run".
- V-F breach paragraph: before "v3's lowest level was also below High", insert:
  > "This check was added after the results; the breach mapping is our own and was not re-coded independently."

**R4. Statistics paragraph (P108)** [evidence-backed]. Replace "each interval is a 95% percentile bootstrap interval
from 10,000 resamples of the cards" with "each interval is a 95% percentile bootstrap interval from resampled cards
(10,000 resamples unless stated)". Replace "because intervals from fewer cards are unreliable" with "a threshold we set
in advance, since intervals from so few cards would be very unstable". [opinion] [12] (Cameron, Gelbach and Miller)
is cited for a percentile pairs-cluster interval. That paper's own recommendations for few clusters concern
bootstrap-t / wild variants. The researcher should check that [12] supports the method as used, or cite it only for
the idea of resampling clusters.

**R5. Seed range (V-F)** [evidence-backed]. "ranges from about 0.04 to 0.05" → "lies between 0.04 and 0.06".

**R6. Blurred-test sentence (P97)** [evidence-backed]. "Like every change, it is applied to one stated fact at a time"
→ "Like the other two changes, it is applied to one stated fact at a time".

**R7. Model descriptions (P83, P90, P91; Table XIX v3 row)** [evidence-backed].
- v1: "v1. The project's earliest model: an additive weighted scorecard with unchanged weights. Its eight inputs are
  filled from the 17 signals by a fixed crosswalk, and it combines them as follows, with level cut-points at 80, 60,
  40 and 20 on the risk score:"
- Worst case: "Worst case. v3's high pass alone: every missing fact counts as 100 (a partial range at its top), while
  assumed-normal facts still count 0. It tests whether the range adds anything over assuming the worst."
- v2: "v2 (reference). The project's earlier 18-signal model, from which v3 was derived. It also lets the worst
  signal dominate, but uses its own matrix and sends any uncertain card to an evidence-gap action."
- Table XIX, v3: "Missing facts moved decisions down in 29 of 32 changes, never below INVESTIGATE; …"

**R8. NHIMG unknown rule (P82)** [opinion]. "(as per the guide's 'at least Medium')" → "(our factor-level reading
of the guide's 'at least Medium' likelihood)".

**R9. Override 1 (P291)** [evidence-backed]. After "(1) a valid credential found leaked is Critical until rotated",
add "(applied when the leak is outside the organization)".

**R10. Minor** [evidence-backed]. Table II note: "one row per group" → "one row per category". IV-D: "(Section VIII)"
→ "(some set after the export; Section VIII)", or point to the lab appendix. "We recorded predictions for five
models and then the export" → "We recorded predictions for five models before the export". Table VI: the double
space in "actual usage  is not specified" (open since round 2).

**R11. IV-A safeguard** [opinion]. Restore "never with a label" ("…compared with the same model's baseline, never
with a label"). It is the one sentence that tells a reviewer the stress tests do not use the researcher's labels.

## Researcher decisions needed

- **D1. NHIMG review.** If you did review the AI codes, record it in DECISIONS.md: date, what was reviewed, and
  whether any code changed. Even then, R-3 required independent researcher coding with per-factor kappa, which a
  review does not meet, so Limitations should still say "provisional". If you did not, apply R1.
- **D2. Disclosures.** Restore them via R2 and R3, or by bringing back IV-F. Items (ii) S29 label-aware coding, (iii)
  the S01 choice and (iv) the breach mapping are disclosed nowhere else. Item (iv) was required by your 2026-11-27
  ruling.
- **D3. AI use statement completeness.** Consider adding: "AI agents also proposed model rules and analysis options,
  which the author accepted or rejected, and helped code the scenario inputs (Section VIII)." [opinion] "The author
  designed the study" reads stronger than the decision log, where many entries are "AI-suggested,
  researcher-accepted".
- **D4. IV-C sentence.** Restoring "They saw no model output, draft value or score" is optional. P79 and "without any
  draft" already cover it, but no sentence says that the experts saw no scores.
- **D5. Reference [22]** (round-2 F4, still open): T1078 only, while Table II cites T1078.004, T1098.001 and T1552.

## Earlier items

- Round 2: F1, F2, F5, F7 and F10(b) resolved in a/c. F3 and F10(a) are moot (arms removed). F4 is open (D5).
  F10(c) is partly open (double space). F10(d) is open (D5.2 anchors not in the v3 pack).
- No earlier claim of mine is contradicted.
