# Critique: unanchored expert round, headline numbers (2026-11-26)

_Independent critic. Reviewed: `results/2026-11-26-unanchored-expert-agreement/` (run.json, script, stdout, 12 output
files), the accepted plan `docs/research/unanchored-expert-analysis-plan.md` (P-076, commit `4ec33b6`), and the
implementer handoff of 2026-11-26. No raw rating file was opened. The pseudonymised extract (SHA-256 `266126e6...278f`,
checked) was read in memory only. This file holds no individual expert's rating or flag on any card, and it does not
name the card that is 2+ levels apart. It holds model output and agreement figures. Participants are not named._

## Glossary
- **Consensus**: per card, the median of the two ratings, with ties going to the higher level (the mean rounded up).
- **Lowest end / upper end**: the bottom and top of a model's range of risk levels.
- **QWK**: quadratic-weighted kappa on levels 0-4.
- **C1**: v3's QWK minus the expert-expert QWK. **C2**: v3's QWK minus each other model's QWK, with a Holm correction.
- **Side (a)**: the 16 cards without a fact difference between the expert text and the card text. **Side (b)**: the 28
  cards other than S02 and S22.

## Method (reproducible)
- I wrote my own script with numpy, not the implementer's. QWK was computed from the observed and expected matrices,
  and Krippendorff's ordinal alpha from the coincidence matrix with ordinal distances. The script ran as
  `python3 -I crit.py <repo> <extract>`, with the numpy path added inside the script. It lives in the session
  scratchpad (`crit.py`, `chk2.py` to `chk7.py`) and is not in the repository.
- The model levels came directly from the committed CSVs:
  - v3: `riskLow`, arm2.
  - Guide-based: `nhimg_baseline.csv`, configuration `primary`, `levelLow`, mapped Note..Critical to 0..4.
  - v1: `v2_baseline.csv`, `X1 policy=SHARED(D-a)`, arm2, `lowLevel`.
  - Equal-weight average: arm2, `equal-dimension`.
  - Privilege only: B1, arm2.
  - Worst case: B3 (not B3-A), arm2, `level`.
  - v2 (reference): `nhi5_baseline.csv`, `finalAction` mapped LOW..CRITICAL to 0..4, with S02 (not evaluable)
    dropped.
- Bootstrap: 10,000 card-cluster resamples, percentile intervals, and paired resamples within each card set. My seeds
  differ from the implementer's, so interval ends may differ by about 0.01 from Monte Carlo error alone.
- I also checked:
  - all 15 recorded input hashes in run.json, against the files on disk;
  - the card-by-card file, against my own values, cell by cell.

## Summary table (ranked by impact on the paper's conclusions)

| # | Issue | Severity | Tag |
|---|---|---|---|
| 1 | The v2 (reference) row (0.71) equals the Report 5 labels on 29/29 cards and is the only row coded from the text the experts read. Shown next to v3 without that context, it misleads | High | evidence-backed + opinion |
| 2 | Worst case (= v3's own upper end on 30/30 cards) scores above v3's lowest end (0.46 vs 0.43). v3's lowest end is below the consensus on 18/30 cards and above it on 0/30. The headline must say so | High | evidence-backed |
| 3 | The size of v3's gap depends on the tie rule. With ties to the lower level, v3 scores 0.60 and C1 is -0.11 [-0.32, 0.15] | Medium-High | evidence-backed |
| 4 | v3 beating Guide-based (C2) is fragile: Holm p 0.046, and it fails in 3 of the 6 sensitivity and side sets | Medium | evidence-backed |
| 5 | Storage ruling: the "drop 2+ apart" row, together with committed files, identifies the 2+ gap card uniquely | Medium | evidence-backed |
| 6 | Reliability gate passed by 0.009. Bootstrap share of alpha below 0.667 is 0.47. "Tentative" is correct but not enough on its own | Medium | evidence-backed + opinion |
| 7 | Header bug in `card_by_card_consensus_and_models.csv`: 14 header fields against 13 data fields, so the columns are misaligned | Low (fix before tables) | evidence-backed |
| 8 | Labelling and record: confirmatory files are labelled "exploratory"; the plan header still says "PROPOSED"; the code is not committed; the raw-file hashes are a placeholder | Low | evidence-backed |

## Task 1: independent recomputation

Point estimates are given to 4 decimals where useful. "Match" means equal at 2 decimals.

| Quantity | Implementer | Critic | Match |
|---|---|---|---|
| Cards identical / 1 apart / 2+ apart | 21 / 8 / 1 | 21 / 8 / 1 | yes |
| Cards flagged by either expert | 7 | 7 | yes |
| Consensus per card (30 cards) | file | own | 30/30 |
| Model lowest-end levels in the card-by-card file (6 models x 30) and v2 (reference) column (29) | file | own | 0 mismatches |
| v3 QWK | 0.43 [0.25, 0.62] | 0.4286 [0.25, 0.62] | yes |
| Guide-based | 0.26 [0.11, 0.42] | 0.2571 [0.11, 0.41] | yes (CI end +-0.01, seed) |
| v1 | 0.05 [0.01, 0.09] | 0.0456 [0.01, 0.09] | yes |
| Equal-weight average | 0.04 [0.01, 0.07] | 0.0385 [0.01, 0.07] | yes |
| Privilege only | 0.18 [0.06, 0.32] | 0.1818 [0.06, 0.32] | yes |
| Worst case | 0.46 [0.05, 0.67] | 0.4595 [0.05, 0.67] | yes |
| v3 Arm 1 (lowest end) | 0.43 | 0.4286 | yes (Arm 1 = Arm 2 lowest end on 30/30) |
| v2 (reference), n=29 | 0.71 | 0.7088 | yes |
| Expert-expert QWK | 0.70 [0.39, 0.88] | 0.7039 [0.39, 0.88] | yes |
| Ordinal alpha | 0.676 [0.351, 0.886] | 0.6762 [0.34, 0.89] | yes (point to 4 dp) |
| C1 | -0.28 [-0.44, -0.04] | -0.2754 [-0.44, -0.03] | yes (CI end +-0.01, seed) |
| C2 v3 - Guide-based | 0.17 [0.02, 0.34], Holm p 0.0456 | 0.1715 [0.02, 0.34], Holm p 0.0432 | yes (both reject) |
| C2 v3 - v1 / Equal-weight / Privilege only | 0.38 / 0.39 / 0.25, all Holm p < 0.0001 | 0.3829 / 0.3901 / 0.2468, all p ~ 0 | yes |
| C2 v3 - Worst case | -0.03 [-0.24, 0.32], 0.89 | -0.0309 [-0.24, 0.33], 0.91 | yes |
| Side (a), n=16: v3 / C1 / v3 - Guide-based | 0.39 / -0.33 / 0.05 (Holm 1.00) | 0.3922 / -0.3278 / 0.0504 (Holm 1.00) | yes |
| Side (a): v3 - Privilege only, Holm | 0.0258, rejects | 0.0234, rejects | yes |
| Side (b), n=28: v3 / C1 / v3 - Guide-based | 0.47 / -0.25 [-0.43, -0.00] / 0.20 (Holm 0.040) | 0.4711 / -0.2489 [-0.43, 0.01] / 0.1978 (Holm 0.040) | yes. The C1 upper end sits at 0 under both seeds, so "excludes 0" is not robust |
| Flag sensitivity, n=23: v3 / Worst case / C1 / v3 - Guide-based Holm | 0.49 / 0.61 / -0.22 / 0.076 | 0.4851 / 0.6102 / -0.2218 / 0.0764 | yes |
| Ties to lower: v3 / C1 | 0.60 / -0.11 | 0.5989 / -0.1051 | yes |
| Drop 2+: expert-expert QWK / C1 | 0.79 / -0.36 | 0.7906 / -0.3572 | yes |
| S29-as-gap: Worst case / v3 - Worst case | 0.38 / 0.05 | 0.3814 / 0.0471 | yes |
| Per-expert QWK, v3 | 0.43 / 0.59 | 0.4275 / 0.5869 | yes |

**Verdict [evidence-backed].** Every headline point estimate reproduces at 2 decimals with independent code. Interval
ends agree to within 0.01, which is Monte Carlo error from the different seeds.

## Task 2: inputs and configuration [evidence-backed]
- The model files and configurations match plan section 5.1:
  - coding rule v2 outputs from `b702eb8`;
  - Arm 2 primary;
  - Guide-based `primary`;
  - v1 = X1/D-a;
  - equal-dimension weights;
  - B3, not B3-A.
- All 15 recorded hashes match the files on disk. The committed plan at `4ec33b6` has the SHA-256 recorded in run.json.
- The extract's file time (20:46) is after the plan commit (20:32). This is consistent with the stop rule, but it is
  file-time evidence only.
- The v2 (reference) row is shown without an interval or test, with n=29 and the mapping labelled an assumption. This
  is descriptive, as Q137 requires.
- Minor: the committed plan's first line still reads "Status: PROPOSED, not accepted". Acceptance is recorded only in
  section 11 and in DECISIONS.md.

## Task 3: storage ruling
- **Direct content [evidence-backed]: holds.**
  - No committed file in the folder has a per-expert per-card rating or flag column. The card-by-card file has the
    consensus and model values only.
  - The flag table gives counts only.
  - The 2+ gap card is not named.
  - The script reads the extract but embeds no values.
  - No "@" or rating-field names appear in the outputs.
- **By inference [evidence-backed]: does not fully hold.** Using only committed files, I removed each card in turn and
  compared the six model QWKs and five C2 differences (to 2 decimals) with the "drop cards 2+ levels apart" rows in
  `sensitivities.csv`:
  - The six QWKs alone leave 3 candidate cards.
  - The QWKs and C2 differences together leave exactly 1 candidate, and it is the true card.
  - With that card's published consensus and the known gap of 2 or more, the unordered pair of ratings is narrowed to
    very few options.
  - This is the disclosure the 2026-11-26 ruling meant to prevent, though nothing is attributed to Expert A or B.
- **Not tested [opinion]:** whether the flag-sensitivity rows (7 of 30 cards, about 2 million subsets) also identify the
  flagged cards. A flagged-by-either set does not give per-expert flags, so the risk is lower.
- **Proposal (for the researcher; not entered in DECISIONS.md):** before commit, either
  - remove the per-model drop-2+ rows and state only that "dropping the one card 2+ levels apart changes no conclusion
    (C1 -0.36; C2 pattern unchanged except Guide-based Holm p 0.056)", or
  - record an explicit ruling that this inferential exposure is accepted.

## Task 4: assessment

### 1. The v2 (reference) row (High)
- **Facts [evidence-backed]:**
  - v2 (reference)'s `finalAction` equals the Report 5 `expectedAction` on 29/29 evaluable cards (`baselineMatch` =
    MATCH on all 29). The row therefore is the Report 5 labels, which the researcher wrote with the scenario text.
  - The labels themselves on all 30 cards (S02 as INVESTIGATE, mapped to Moderate) give QWK 0.69 with the consensus.
  - The experts rated the Report 5 descriptions (exact on 18 cards). The other six models were coded from the reworded
    review cards (card-text critique 2026-11-25).
  - On the same 29 cards, v3 scores 0.45. A paired bootstrap of v2 (reference) minus v3 gives [0.05, 0.40]. This is
    exploratory, my seed, not pre-specified.
  - The mapping is not what drives the number: mapping INVESTIGATE to High instead of Moderate gives 0.70.
- **Against the "text mismatch" explanation [evidence-backed]:** on the 15 side-(a) cards that v2 (reference) can score
  (same facts), v2 (reference) gets 0.75 and v3 0.42. The text difference alone does not explain the gap. Two things
  differ that a reader cannot see:
  - the row is a human label, not a model run on shared inputs;
  - that label and the experts' judgement come from people in the same organisation reading the same text.
- **Opinion.** The comparison is not fair as a model comparison. It measures how far two experts agree with the
  researcher's own labels for the text they read. That is useful, as a "label ceiling", but it is not a model
  benchmark. Under the researcher's option 3 (no mention of the card-text difference), the paper cannot give the
  context a reader needs. A bare "v2 (reference) 0.71" next to "v3 0.43" would be read as "the old model agrees better
  with experts".
- **What a reader must be told, at minimum:**
  1. The row reproduces the Report 5 expected actions on every scored card.
  2. It was coded from the same scenario descriptions the experts rated; the other models were not.
  3. Actions were mapped to levels by assumption.
  4. n = 29, descriptive, with no test.
- **Proposal:** either drop the row from the paper and keep it in the repository, or present it as "agreement of the
  scenario labels with the experts", separate from the model table, with points 1 to 4.

### 2. Worst case above v3 and the direction of v3's errors (High)
- **[evidence-backed]**
  - v3's upper end equals Worst case on 30/30 cards. "Worst case vs v3" is therefore v3's lowest end against v3's own
    upper end.
  - Worst case scores 0.46 against v3's 0.43. With S29-as-gap the order flips (0.38 vs 0.43). In the flag sensitivity
    Worst case is 0.61 against v3's 0.49.
  - v3's lowest end is below the consensus on 18/30 cards, above it on 0/30, 2+ levels below on 7, with a mean signed
    difference of -0.87 levels.
  - No expert used Very low. The consensus distribution is Low 1, Moderate 3, High 16, Very high 10.
- **[opinion]**
  - Comparing the bottom of a range with a point rating builds in a downward miss. This was pre-specified (rule R9),
    so it stands, but the paper must say it.
  - Plan 5.2 requires that a model above v3 is "reported prominently". The headline cannot present v3 as the
    best-agreeing model.
  - Exploratory and not pre-specified: the consensus falls inside v3's range on 26/30 cards, and inside Guide-based's
    range on 26/30.
- **Test:** none needed for the paper. A pre-specified midpoint or range-coverage measure belongs to a future round
  only.

### 3. Tie rule (Medium-High)
- **[evidence-backed]**
  - On 7 of the 8 one-level-apart cards, v3's lowest end is below the consensus.
  - With ties to the lower level, v3 scores 0.60 [0.39, 0.76], C1 is -0.11 [-0.32, 0.15] and Worst case 0.35.
  - The rule was pre-specified (Q32), so the primary result stands.
- **[opinion]** The paper should report the ties-to-lower figures beside the primary result. Without them, "v3 agrees
  clearly less than the experts" overstates a result that depends on how 8 split cards are rounded.

### 4. Guide-based comparison (Medium)
- **[evidence-backed]**
  - Holm p is 0.0456 (implementer's seed) and 0.0432 (mine).
  - Over 20 further seeds the raw p ranges from 0.019 to 0.026, and the Holm result goes above 0.05 in 1 of the 20.
  - It does not reject in 3 of the 6 sets: drop 2+ (0.056), flags (0.076) and side (a) (1.00, difference 0.05).
  - It rejects under ties to the lower level, S29-as-gap and side (b).
- **[opinion]** The allowed plan wording may be used. The paper should add that this one result is sensitive to single
  cards and does not hold on the 16 cards whose facts match.

### 5. Reliability and "tentative" (Medium)
- **[evidence-backed]**
  - alpha is 0.676, which is 0.009 above the 0.667 cutoff. Its interval is [0.35, 0.89].
  - The bootstrap share of alpha below 0.667 is 0.47, and below 0.800 is 0.84.
  - Dropping the one 2+ card raises alpha to 0.78. With the flagged cards left out, alpha is 0.670.
- **[opinion]**
  - "Tentative" is applied correctly under the accepted plan, which gates on the point estimate.
  - It is the minimum, though, not a sufficient qualifier. The paper should give the interval and state that
    reliability is borderline and rests on one card.
  - The restricted range (no Very low ratings, 26/30 consensus High or Very high) depresses both alpha and kappa, and
    should be mentioned as a limitation.
  - The Krippendorff page for the 0.667/0.800 convention is still unconfirmed (SOURCES.md).

### 6. What the paper can and cannot claim [opinion, based on the numbers above]
- **Can claim:**
  - moderate agreement of v3's lowest end with two experts' unanchored consensus on the 30 development cards, below
    the experts' agreement with each other;
  - tentatively, better agreement than v1, equal-weight average and privilege only;
  - more narrowly and with sensitivity caveats, better agreement than Guide-based;
  - no evidence of a difference from v3's own upper end (Worst case), which scored slightly higher;
  - v3's lowest end tends to sit below the experts.
- **Cannot claim:**
  - validation;
  - generalisation beyond these cards;
  - that v3 is the best-agreeing model;
  - that v3 approaches expert-level agreement (C1 excludes 0 in the primary analysis, by 0.03 to 0.04, and not
    under ties to the lower level);
  - any comparison with v2 (reference) as a model;
  - independence of the raters (shared employer, prior exposure to v3-aligned drafts);
  - that experts and models saw the same text.

### 7. Smaller errors (Low)
- **Header bug [evidence-backed].** The `card_by_card_consensus_and_models.csv` header field
  `consensus_(median_of_two,_ties_to_higher)` is unquoted, so it splits into two fields: the header has 14 fields and
  the data rows 13. In any CSV reader every label after `card` is shifted by one. The column headed
  `v3_range_(lowest_to_upper)` then holds the Guide-based values. Fix the header before any table is built from the
  file.
- **Labels [evidence-backed].** Every output, including `confirmatory_C1.csv` and `confirmatory_C2.csv`, carries
  "exploratory". The plan treats C1 and C2 as confirmatory, so the label conflicts with the file names and the
  allowed wording.
  - **Proposal:** use "pre-specified; development cards; agreement with two experts; not validation" for C1, C2 and
    the primary measure.
- **Record [evidence-backed].** Still outstanding: the code commit, the raw-file hashes, and the researcher's name
  scan. All are listed in run.json as outstanding.
- **C1 comparator [opinion].** C1 compares model-vs-consensus with rater-vs-rater, which are not the same kind of
  comparison. The sign holds with a like-for-like comparator: v3's mean single-expert QWK is 0.51 against 0.70.
  Optional footnote.

## Earlier items
- **Resolved for this round:** critique 2026-11-13 (expert agreement) items 1 and 2. Expert risk is now rated directly,
  with no v3 matrix and no drafts. The plan was committed (`4ec33b6`) before the extract was made, which meets the
  earlier "commit before opening responses" point for this round.
- **Partly resolved:** card-text critique 2026-11-25. Side comparisons were run, but the as-shown recoding (P-078) was
  not used, and option 3 keeps the difference out of the paper. Issue 1 above shows the cost of that choice.
- **Still open:** C2 of the first critique (circularity of scenarios, labels and model) remains, in a new form in
  issue 1. Raters' prior exposure and shared affiliation remain stated limitations.
- **My earlier claims:** nothing here contradicts them.

## Headline wording I would allow
> On the 30 development cards, v3's lowest-end risk level agreed moderately with the consensus of two experts' unanchored
> ratings (QWK 0.43, 95% CI 0.25 to 0.62), less than the experts agreed with each other (0.70; difference -0.28, -0.44 to
> -0.04; -0.11 if split ratings are rounded down). Tentatively (expert reliability alpha 0.68, just above the 0.667
> threshold; interval 0.35 to 0.89), v3 agreed with the experts better than v1, the equal-weight average and the
> privilege-only baseline, and more narrowly better than the guide-based model, a result that did not hold in three of six
> sensitivity checks. v3's own upper end (the worst-case baseline) agreed slightly better (0.46), with no evidence of a
> difference. v3's lowest end was below the experts on 18 of 30 cards and never above. This is agreement with two experts
> who had earlier seen v3-aligned drafts, on cards used to develop the model; it is not validation.
