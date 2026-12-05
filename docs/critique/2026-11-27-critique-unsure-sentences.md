# Critique: the 13 sentences flagged as uncertain in the expert-round sections (2026-11-27)

Reviewer: independent-critic. Paper reviewed: `docs/research/paper-draft.md` (uncommitted working copy, 1,232 lines,
read 2026-11-27 after the q130, floor-check and Table 5b edits). Checked against `results/2026-11-26-unanchored-expert-agreement/`
(`output/`, `run.json`, `local-review/`), `results/2026-11-27-incident-pattern-floor-check/` and `docs/context/DECISIONS.md`.
No raw expert rating file or the pseudonymised extract was opened. No participant is named. The paper was not edited.

How numbers were produced: values quoted from the files named. In-range counts, exact-match counts and mean range widths
were recomputed by a throwaway script (`python3 -I`, session scratchpad, not kept) from
`output/card_by_card_consensus_and_models.csv` (levels Very low=0 to Very high=4; "inside" means lowest end <= consensus
<= upper end).

## Summary table (ranked by impact on the paper's conclusions)

| # | Sentence (current line) | Verdict | Evidence | Suggested change |
|---|---|---|---|---|
| 13 | A.5 row E1, l. 1150: "Accepted (R-1); met by the round used as the reference" | **Needs researcher ruling** | R-1 (DECISIONS l. 108): "experts see cards only, never drafts or model output". Met literally: no draft, score or tag shown (DECISIONS l. 484). But the tool showed "the earlier Report 5 scenario text (facts differ on 14 of 30 cards; on 14 more only the unknown-stated sentences are missing)" (DECISIONS l. 482). The paper does not disclose this anywhere (search for "14 of 30", "scenario text", "side comparison": 0 hits). Without those 14 cards, v3 minus NHIMG-based is +0.05 [−0.14, 0.26], Holm p 1.00 (`side_comparisons.csv`, set (a)) | [evidence-backed] "Accepted (R-1); met in the round used as the reference: no draft or model output shown. The cards shown were the earlier scenario text, whose facts differ from the model inputs on 14 of 30 scenarios (section 2.5)." Plus a disclosure in 2.5 or 2.8 (see decision 1) |
| 1 | 2.5, l. 335: "'Without drafts' means no anchor in this round, not naive raters." | Fix wording | Same two experts saw v3-aligned drafts about 10 to 12 days before (l. 333–334; P-048(b)). "No anchor" overstates: an earlier exposure can carry over. The sentence's intent (not naive) is right | [opinion] "'Without drafts' means no draft was shown in this round; it does not mean naive raters, and carry-over from the earlier drafts cannot be ruled out." |
| 6 | 3.8 Exploratory, l. 753–754: "The planned group comparisons show no evidence of a difference for v3 (partial minus full 0.09 [−0.29, 0.43]; breach-analogue groups descriptive only)." | Fix wording | `exploratory_v3_groups.csv`: partial minus full 0.09 [−0.29, 0.43] (interval). Tagged 0.43 [0.21, 0.63], untagged 0.36 (n = 8, no interval), difference 0.07, "descriptive only". "No evidence of a difference" can be said only of the first. Table 5a is consistent: v3 misses 9 of 22 tagged and 5 of 8 untagged | [evidence-backed] "The partial- against full-evidence comparison shows no evidence of a difference for v3 (0.09 [−0.29, 0.43]). The breach-analogue comparison is descriptive only (tagged 0.43, untagged 0.36 on 8 scenarios; difference 0.07, no interval)." |
| 7 | 3.8 expert reference, l. 713: "in the critic's bootstrap it fell below 0.667 in 47% of resamples" | Needs researcher ruling | 0.47 is from my own 2026-11-26 script (critique 2026-11-26, l. 194), not in any `output/` file; it cannot be re-derived without per-card ratings. Committed: alpha 0.676 [0.351, 0.886] (`expert_reference_and_gate.csv`); 0.6762 − 0.667 = 0.009 (matches "by 0.009") | [evidence-backed] "Alpha passed the gate by 0.009, and its 95% interval (0.35 to 0.89) extends well below it." (decision 2) |
| 2 | 2.5 consent sentence | Gone; needs researcher ruling | The paper has no "consent" or "ethics" text (0 hits). DECISIONS l. 480 (2026-11-25: "settled") and l. 569 (2026-11-27: consent promised no names and aggregate reporting) | [evidence-backed, researcher statements] "The experts agreed to take part on the terms that no names would be published and results would be reported in aggregate (researcher's statement)." Say nothing on ethics approval unless the form of the sign-off is recorded (decision 3) |
| 3 | 2.5, l. 340–341: "structure check (completeness, flag counts, field lengths) and compared no rating with anything" | Fix wording | DECISIONS l. 458 and plan l. 21–25: an unintended run (coordination error); text-field lengths appeared in a first dump "which could partly reveal rating values; they were not tabulated, compared or used"; it also found the tool's card titles differ on 30/30; the counts are known to the main session and the researcher | [evidence-backed] "Before the plan was fixed, one agent run opened the response files by mistake for a structure check (completeness and flag counts). Its first output also showed text-field lengths, which could partly reveal ratings; they were not tabulated or used, and no rating was compared with any model or with the other expert." |
| 4 | 3.8 headline, l. 682–683 (and abstract l. 56): "agreed moderately", tagged as reading | Fix wording (minor) | QWK 0.43 [0.25, 0.62]. Under Landis and Koch (1977) bands, 0.41–0.60 is "moderate", but the interval spans "fair" to "substantial", and the bands are themselves a convention without empirical basis. The tag "our reading" is present at l. 682 but not in the abstract | Option A [opinion]: drop the adjective ("v3's lowest-end level agreed with the consensus at QWK 0.43 …"). Option B: keep it and cite "on the Landis and Koch (1977) bands, which are a convention". Apply the same to the abstract |
| 5 | 3.8 Exploratory, l. 752: "inside v3's range on 26 of 30 … as for the NHIMG-based model (critic's count, not pre-specified)" | Fix wording | Recomputed: inside v3 26/30, NHIMG-based 26/30 (privilege only 19, worst case 13, v1 3, equal-weight 0). Mean range width: v3 1.20 levels, NHIMG-based 1.80, so coverage favours the wider ranges. On all 4 outside cards the consensus is above v3's upper end (consistent with worst case below consensus 4/30, Table 5) | [evidence-backed] "The consensus lies inside v3's range on 26 of 30 scenarios, and inside the NHIMG-based model's wider ranges on 26 (a count added after the results, from the card-by-card file; not pre-specified). On the other 4 it is above v3's upper end." "Critic's count" is not a source a reader can check |
| 10 | Discussion, l. 937: "worst case matches the experts' level about as often as v3" | Fine | Exact agreement worst case 0.43 (13/30), v3 0.40 (12/30); tau-b 0.36 against 0.63 (`primary_and_secondary_by_model.csv`). Recomputed 13 and 12. Consistent with Table 5b (worst case not rejected in any check) | Optional: add "(13 against 12 of 30)" |
| 8 | 3.8 Reading, l. 784–786: "builds in a downward miss … and the miss shows" [opinion] | Fine | Built in: the lowest end cannot be above a consensus inside the range. Shows: below 18/30, above 0/30 (Table 5; `primary_and_secondary_by_model.csv` 0.60 / 0.00). Table 5a: v3 misses 9 of 22 tagged, upper end at High or above on all 22 | Optional: "(below on 18 of 30, above on none)" [evidence-backed] |
| 9 | Discussion, l. 935: "The experts' high ratings sit closer to a worst-signal view than to averaging" | Fine; split the tag | Averaging models: lowest end below consensus 30/30 (v1, equal-weight); upper end inside 3/30 and 0/30; Table 5a upper end below High on 20 and 22 of 22. Worst case and v3's upper end: 13/30 exact, above on 13/30. Holds under ties-down too (v1 0.07, equal-weight 0.05, worst case 0.35, `sensitivities.csv`) | Tag the comparison evidence-backed (cite Table 5 and 5a); keep "worst-signal view" as opinion |
| 11 | Criticism, l. 967–968: "favours models that resolve high and penalises wide ranges" | Fine | Worst case (one value) 0.46 ≈ v3 0.43; NHIMG-based (mean width 1.80) 0.26. Narrow but low ranges are not favoured (v1 width 0.97, QWK 0.05), so "resolve high" carries the claim, as written | None needed. Optional: note that the range-coverage count (item 5) leans the other way |
| 12 | Limits, l. 980: "which can lower both alpha and kappa [opinion]" | Fine | Between the experts: QWK 0.70, Gwet AC2 0.94, alpha 0.676 (`expert_reference_and_gate.csv`). AC2 is less sensitive to skewed marginals; the gap is consistent with a prevalence effect but does not prove it | Optional [evidence-backed]: "(between the experts, Gwet's AC2, which is less affected by this, is 0.94 against QWK 0.70)" |

Consistency with Table 5b and Table 5a: no sentence conflicts with either table. The headline's "does not hold in two
pre-specified sensitivity checks" matches the local-review files (Holm p 0.0556 and 0.0760). One point to watch [evidence-backed]:
in the flag check worst case scores 0.61 against v3's 0.49 (`local-review/sensitivity_flag_LOCAL_ONLY.csv`). This does not
contradict sentences 8 to 11 (C2 −0.13 [−0.30, 0.19], not rejected), but it is one more set where a model is above v3.
Plan 5.2 asks for that to be reported prominently, and Table 5b gives only the C2 value.

Earlier items: 2026-11-26 item 6 (reliability) stays resolved for the interval. The 47% share is now a reproducibility
issue, because it rests on my uncommitted script (my earlier fix created it). The 2026-11-26 point "26/30 inside the range
for both models" is confirmed.

## Items needing the researcher's decision (recommended option first)

1. **Card text shown to the experts is not disclosed** (affects E1, sentence 1 context, and the NHIMG-based margin).
   A: add one sentence to 2.5 or 2.8: "The rating tool showed the earlier scenario text; its facts differ from the model
   inputs on 14 of 30 scenarios (on 14 more only the explicit-unknown sentences were missing); the researcher chose to
   compare on all 30 (2026-11-26)." Report side comparison (a) as an aggregate (v3 minus NHIMG-based +0.05, Holm p 1.00).
   B: disclose the difference without the side figure. C: leave as is (not recommended: a reviewer would see it as an
   undisclosed construct-validity threat).
2. **The 47% alpha share.** A: replace it with the committed interval (wording in row 7). B: have the java-implementer
   add the share to the run's output from the same resamples, then keep it. C: keep it as "the critic's re-analysis".
   That source is not reproducible from `results/`.
3. **Consent and ethics sentence.** A: add the consent sentence in row 2, and say nothing on ethics approval.
   B: also state "ethics sign-off settled (researcher's statement)", but only if the form of sign-off (who and when) can be
   named. C: leave none (a reviewer will ask).
4. **"Moderately".** A: drop the adjective in 3.8 and the abstract. B: keep it with the Landis and Koch (1977) citation
   and the word "convention".
5. **E1 status text.** A: the wording in row 13 (after decision 1). B: "partly met", if the researcher reads R-1's "cards
   only" as meaning the model's cards.
