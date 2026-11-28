# Analysis plan: the unanchored expert round (S01-S30)

**Status: ACCEPTED by the researcher 2026-11-26 (P-076); fixed in commit 4ec33b6 before any rating was read.** Written 2026-11-25 by research-modeler; amended 2026-11-26 to match the
researcher's rulings (change log, section 11). Decision entries P-076 (this plan) and P-077 (data handling, accepted
as amended by the researcher on 2026-11-26) in `docs/context/DECISIONS.md`. Questions Q134-Q143 in
`docs/context/OPEN_QUESTIONS.md` are all answered. This is the single plan for the round.

> **Stop rule.** No comparison of the new ratings with any model or with the Report 5 labels may be run, and no
> summary of the new ratings may be computed or shown, until the researcher has (1) accepted this plan and (2) had
> the accepted plan committed to git. The commit hash is the time stamp of the pre-specification. Only then is the
> pseudonymised extract made (section 3).

**Blind statement (facts).**
- This plan was written and amended without opening, copying or reading the two raw rating files.
- The author **has** seen every model output and every result of the earlier, anchored round. The plan's choices
  were made with that knowledge, not with knowledge of the new ratings.
- **The researcher has been unblinded since 2026-11-13** (model outputs and the anchored ratings) and designed the
  cards, the labels and the model. The researcher states (2026-11-26, Q138) that they have not seen any rating
  value of the new round.
- **The only known exposure to the new files** is a separate research-modeler run of 2026-11-25 that opened them
  for a structure check (coordination error, recorded in DECISIONS.md). It saw counts only: each expert gave a
  valid level on 30 of 30 cards; "not enough information" flags Expert A 5, Expert B 3, every flagged card also
  rated; S24 rated by both; tool card titles differ from `review_cards.json` on 30 of 30 cards. A first dump also
  showed text-field lengths, which could partly reveal rating values; they were not tabulated, compared or used. No
  rating was compared with any model, the anchored round or the other expert. These counts are known to the main
  session and the researcher.
- Every amendment of 2026-11-26 was made before any rating was read.
- The plan is **pre-specified** (committed before the ratings are read), not registered with an outside registry:
  the paper says "pre-specified" or "committed before the ratings were read", not "pre-registered" (Q128).

## Plain-language glossary
- **Card**: one of the 30 development scenarios, S01 to S30.
- **Anchored round**: the 2026-11-13/14 ratings, where experts saw draft values aligned with v3 and the tool
  computed their risk with v3's matrix.
- **Unanchored round**: the new ratings. No drafts, no model output, one overall rating per card.
- **Consensus**: the single reference value per card built from the two experts' ratings (section 4.2).
- **Lowest end / upper end**: a model that is unsure gives a range of levels; the lowest end drives its decision,
  the upper end its priority.
- **Arm 2**: the coding in which an unstated "access needed" is treated as missing. Arm 2 is primary (researcher,
  2026-11-15); Arm 1 is a side check.
- **QWK**: quadratic-weighted kappa, an agreement score for ordered levels (1 = perfect, 0 = chance level).
- **Cluster bootstrap by card**: resampling whole cards with replacement to get an interval; cards are the unit.
- **Confirmatory / exploratory**: confirmatory = specified here before the ratings are read, with a decision rule;
  exploratory = everything else, reported as such.
- **Side comparison**: a fixed leave-out rerun of the primary measure, produced for the researcher's review.

## 1. Question and what this round can show

**Question.** On the 30 development cards, how closely do six models' overall risk levels agree with two experts'
unanchored ratings, and is v3 closer than the simpler models?

**What this round adds [evidence-backed].** The anchored round could not test this: the tool derived expert risk with
v3's matrix (102 of 102 rows) and the drafts matched v3's lowest end on 30 of 30 cards (critique 2026-11-13,
items 1 and 2). An overall rating given without drafts or model output removes both problems for this round.

**Wording.** Results are "agreement with two experts". They are never called "validation". Nothing from the
anchored round is used or reported here.

## 2. Limits stated before any data (all facts unless tagged)
1. **Two raters.** A consensus of two is fragile: one rater moves it. Expert variance cannot be estimated; intervals
   cover card sampling only.
2. **30 development cards.** S01-S30 were used to build and adjust the model and its coding (S29 was coded three
   times with its label known; coding rule v2 was ruled after the anchored ratings were seen). Agreement is
   in-sample. No held-out cards exist. Results describe these 30 cards, not NHI risk in general.
3. **Prior exposure of the raters.** Both experts saw v3-aligned drafts in the anchored round, about 10 to 12 days
   before this round. "Unanchored" means no anchor in this round, not naive raters. [opinion] Any carry-over would
   flatter v3 more than the other models.
4. **Shared affiliation.** Both raters share the researcher's employer (recorded limitation, P-035 response).
5. **Different text from the model inputs** (section 3). The experts rated the Report 5 scenario descriptions; the
   models' inputs were coded from the reworded review cards. Facts differ on 14 cards, and on 14 more only the
   explicit-unknown sentences are missing. The comparison is therefore not like-for-like on those cards.
6. **Other models' inputs.** The guide-based model runs on first-pass AI codes that have not been independently
   re-coded. The v2 (reference) model runs on Report 5's own 18-signal data, not on the shared inputs.

## 3. Card text the experts saw, and data handling

### 3.1 Card text (facts; `docs/critique/2026-11-25-critique-card-text-check.md`)
- The researcher supplied the tool's card text (`nhi-expert-assessment-cards.json`, outside the repository; SHA-256
  `0045997f3f8d0b535bdc7da930770833d3197fe880dad0cdac27e1658452c8f6`). The critic checked it card by card against
  `review_cards.json` before any rating was read.
- The tool showed the **Report 5 scenario descriptions** (exact on 18 cards; on 12 with score annotations and
  model-directed sentences removed), not the review cards the models' inputs come from.
- Same facts: S29. Minor difference: S01. **Fact difference (14):** S03, S06, S09, S10, S12, S13, S14, S16, S18,
  S22, S23, S24, S25, S26 (tiers, recovery times, permission bounds, "verified" isolation, routes, and events stated
  as confirmed in the tool but as not established on the card). **Unknown wording only (14):** S02, S04, S05, S07,
  S08, S11, S15, S17, S19, S20, S21, S27, S28, S30.
- **Action and scoring wording in the tool text:** S02 and S22 (response is "investigation", the Report 5 expected
  action), S13 and S23 (scoring cues).
- **Researcher's ruling (Q143, 2026-11-26):** the ratings are compared with the existing model inputs (coding rule
  v2, Arm 2 primary) on all 30 cards; the cases are the same cards as earlier. The critic's "as-shown" recoding
  (P-078) is not used in this plan. Two side comparisons are fixed now (section 5.3, item 5).
- **Paper reporting (researcher's choice, 2026-11-26, option 3):** the paper does not mention the card-text
  difference. This repository record (the critique, the decisions, the facts above and the side comparisons) is
  kept unchanged. No text written under this plan may describe the comparison as like-for-like or say that experts
  and models saw the same text.

### 3.2 Form facts (researcher statements, Q136 and Q141)
- Cards were shown in a fixed order, S01 to S30, not shuffled.
- One overall rating per card on a five-level scale (Very low, Low, Moderate, High, Very high). The levels were
  defined, one line each, only on the instructions screen; the rating screen showed only the level names.
- A "not enough information" flag with a reason. A rating was in effect required: the instructions said "Always give
  a rating, even when you also tick 'Not enough information'", and Submit stayed disabled until all 30 cards were
  rated (rating tool page source, read 2026-11-26; corrects the researcher's earlier "optional", with the
  researcher's agreement).
- The instructions screen also defined identity risk (how likely an identity is to be compromised or misused,
  combined with how much damage that would cause) and told reviewers: "Use only what the scenario says. Don't assume
  facts that are not stated", and to work on their own.
- Optional free-text reflections at the end. No action, decision or component scores were asked.
- Cards showed only the title and text: no tag, model score or draft value.
- Reviewers could not see each other's answers (each could read and write only their own record).

### 3.3 Data handling [P-077, accepted as amended]
1. The raw files stay outside the repository. No agent opens them.
2. The java-implementer writes a small script; the **researcher runs it on their own machine** and returns the
   extract and its SHA-256. One extract only (the new round), with these columns:
   `card, rater (Expert A | Expert B), overall_rating, nei_flag (yes/no), nei_reason_present (yes/no)`.
   Pseudonyms by alphabetical order of the reviewer name, as before. No agent reads a name-bearing file.
3. Free text (reflections and flag reasons) is not in the extract.
4. The extract stays **outside the repository** (not in git). Its SHA-256, and the raw files' SHA-256 if the
   researcher supplies them, go into the run record, so the run can be reproduced on the researcher's machine.
5. **Committed outputs hold only per-card consensus and summary results.** No committed file shows an individual
   expert's per-card rating or per-card flag. Summary statistics per expert or between experts (counts, QWK,
   alpha, agreement shares) are allowed. Any per-expert per-card working file is written outside the repository.
6. A word-boundary scan of every output file for the reviewer names (run by the researcher, who holds the names)
   must find 0 hits before anything is committed.

## 4. Reference and primary measure (confirmatory)

### 4.1 Card set
All 30 cards. Each card's status is reported as a count: two ratings, one rating, no rating. Flags follow the
researcher's ruling (section 7): every rating is used as given.

### 4.2 Consensus rule for two raters
- **Consensus = the median of the two ratings, ties to the higher level** (the mean rounded up; Q32 ruling, as in
  the anchored round).
- Cards where the experts are 2 or more levels apart are **counted only**; their card IDs are not reported, because
  next to the per-card consensus they would reveal both ratings (researcher ruling 2026-11-26). A sensitivity drops
  them and is reported as summary numbers only.
- **Single-rater cards (Q142 a, option A):** the one rating is used and the card is reported as single-rater; a
  sensitivity drops single-rater cards. A card with no rating is left out of agreement and listed.
- Sensitivity: ties to the **lower** level.

### 4.3 What is compared
- **Expert side:** the consensus overall rating on the five-level scale (section 3.2).
- **Model side:** each model's risk level, **lowest end** (it drives the decision, rule R9). Upper end is secondary.
- **Model inputs:** the existing inputs, coding rule v2, Arm 2 primary (section 3.1).

### 4.4 Primary measure and the reliability gate
- **Primary measure:** QWK between v3 Arm 2 (lowest end) and the consensus, fixed categories 0-4, with a 95%
  cluster-bootstrap interval.
- **Reference ceiling:** QWK between Expert A and Expert B on the cards both rated, with its interval. Krippendorff's
  ordinal alpha is reported beside it.
- **Reliability gate (pre-specified).** If the expert-expert ordinal alpha point estimate is **below 0.667**, the
  consensus is not used as an arbiter: every model comparison becomes descriptive, and the paper says the two
  experts did not agree well enough to serve as a reference. Source: Krippendorff's convention (below 0.667 not used
  for conclusions; 0.667-0.800 tentative). **Edition and page unconfirmed** (SOURCES.md). If alpha is between 0.667
  and 0.800, every confirmatory statement carries the word "tentative".

## 5. Confirmatory comparisons, secondary and exploratory analyses

### 5.1 The models (outputs reused; no model run, no change, no tuning)
Like-for-like model set (same 30 cards, shared inputs, shared decision policy except worst case), in the paper's
order:

| Paper name | Code name | Output file (committed, `b702eb8` unless stated) |
|---|---|---|
| v3 | v3 Arm 2 | `results/2026-11-14-v2-baselines/java/output/v3_baseline.csv` |
| Guide-based | NHIMG-based, primary configuration, first-pass codes v2 | `.../v2-baselines/java/output/nhimg_baseline.csv` |
| v1 | v2 X1/D-a, Arm 2 | `results/2026-11-14-v2-coverage-completion/java/output/v2_baseline.csv` |
| Equal-weight average | weighted average, equal-dimension, Arm 2 | `.../v2-baselines/java/output/weighted_average_baseline.csv` |
| Privilege only | B1, Arm 2 | `.../v2-baselines/java/output/b1_privilege_only.csv` |
| Worst case | B3, Arm 2 (one value, its upper bound) | `.../v2-baselines/java/output/b3_worst_case.csv` |

Separate row, **descriptive only** (Q137, option A): **v2 (reference)**, the Report 5 model on its own 18-signal
data (`experiment-results/nhi5-java-run/nhi5_baseline.csv`, commit `a815c05`). It outputs an action category, so
its five actions are mapped onto the five levels in order (Low action = Very low, Monitor and remediate = Low, and
so on). The mapping is an assumption, stated as such. S02 has no numeric result and is left out of this row.

### 5.2 Confirmatory hypotheses (the only ones)
- **C1 (v3 against the reference; Q139, option A).** Estimate: v3's QWK with the consensus minus the expert-expert
  QWK, with a paired cluster-bootstrap interval. **No margin**: an estimate with an interval, not a "not worse than
  the experts" test. [opinion] With 30 cards the interval will be wide.
- **C2 (structure adds value).** For each of the five other like-for-like models: v3's QWK minus that model's QWK
  against the consensus, paired on the same resampled cards. Holm correction across the five at a family-wise 0.05
  (Holm 1979, pages unconfirmed). Bootstrap p-value = twice the smaller tail share of resampled differences at or
  beyond 0.

Decision rules (what the paper may say):

| Result | Allowed wording |
|---|---|
| Gate failed (alpha < 0.667) | "The two experts did not agree enough to act as a reference"; all comparisons descriptive |
| C2: Holm-adjusted test rejects and the interval excludes 0 in v3's favour | "v3 agreed with the two experts better than model X on the 30 development cards" (add "tentative" if alpha < 0.800) |
| C2: does not reject | "No evidence that v3 agrees better with the two experts than model X" (never "equivalent") |
| Any model above v3 | Reported prominently, with the same test |
| C1 | Estimate and interval only; never "as good as an expert" |
| Always | "Agreement with two experts"; never "validation". "Two raters, 30 development cards, raters previously saw v3-aligned drafts; not held out". Never "like-for-like" with respect to the card text |

### 5.3 Secondary (pre-specified, descriptive, no claim on its own)
1. Same measures with the model's **upper end**, and for v3 Arm 1 (side check).
2. **Each expert separately:** every model's QWK with Expert A and with Expert B, as summary numbers only.
3. Exact agreement, Gwet's AC2 (citation unconfirmed), and the share of cards where the model is **below** the
   consensus (under-triage) and **above** it (over-triage), per model.
4. Kendall tau-b between each model's ordering and the consensus ordering (ties allowed).
5. **Sensitivities:** ties to the lower level; drop cards 2+ levels apart; drop single-rater cards; **flag
   sensitivity** (Q134): leave out every card either expert flagged; the existing **S29-as-gap** inputs
   (`results/2026-11-14-v2-s29-gap-sensitivity/`). **Two fixed side comparisons (Q143 ruling), produced for the
   researcher's review:** (a) leave out the 14 fact-difference cards S03, S06, S09, S10, S12, S13, S14, S16, S18,
   S22, S23, S24, S25, S26 (16 cards remain); (b) leave out S02 and S22 (action wording; 28 remain). Each reruns
   the primary measure, C1 and C2 on the remaining cards, labelled as a side comparison.
6. Card-by-card table: consensus and each model's range; v3 differences from the consensus listed by card. No
   per-expert column.

### 5.4 Exploratory (labelled exploratory wherever shown)
- Partial-evidence versus full-evidence cards (frozen card-text labels): difference in v3 QWK. A group under 8
  cards is descriptive only, with no interval.
- Breach-analogue tagged versus untagged cards (22 and 8; the untagged group is descriptive only by the same rule).
- Anything not listed in this plan.

## 6. (Removed 2026-11-26)
The comparison with the anchored round is not part of this plan (researcher, 2026-11-26). See section 11.

## 7. "Not enough information" flags
Researcher's ruling (Q134, 2026-11-25): "use every rating as given in the primary analysis, report the flag counts,
and run one sensitivity check leaving out every card either expert flagged." Applied as: the number of flags per
expert and the number of cards flagged by either expert are reported; the one flag sensitivity is in section 5.3
item 5. No other use of the flags (Q142 b, option A), for example model evidence-gap flag versus expert flag.
Applied to every model alike.

## 8. Free text
- **Flag reasons (Q135):** reported only as a count of flags with a reason present; the text is not used.
- **Reflections (Q135, option B):** not used.

## 9. Questions
Q134-Q143 are all answered (OPEN_QUESTIONS.md; rulings in DECISIONS.md, 2026-11-25 and 2026-11-26). No question
blocks the run; acceptance and commit of this plan do.

## 10. Run record required
The java-implementer's run folder `results/<date>-unanchored-expert-agreement/` holds: run.json with this plan's
commit hash, the extract's SHA-256 (and the raw files' if supplied), the model-output file hashes, seed
**20261125**, B = **10,000** (Q32 ruling), the number of resamples dropped because a statistic was undefined, and
the name-scan result. Committed files follow section 3.3 item 5. Any change from this plan is listed as a deviation,
dated, with its reason, and the affected results are labelled exploratory.

## 11. Change log
All changes below were made before any rating of the new round was read by the author or, per the researcher's
statement, by the researcher.

**2026-11-26 (research-modeler), to match the researcher's rulings of 2026-11-25/26:**
- Section 6 (movement from the anchored round) and the second, anchored-round extract removed: the researcher left
  the comparison with the earlier round out (P-077 accepted without it). Limit "instrument changed" removed with it.
- Old section 3 item 0 (card-text precondition, "leave out cards whose facts differ") replaced by section 3.1: the
  critic's card-text facts, and the two fixed side comparisons (14 fact-difference cards; S02 and S22) the
  researcher chose under Q143. Limit 5 added. The "as-shown" recoding (P-078) is not used.
- Section 3.3: extract made by a script the researcher runs (Q140 A); one extract; kept out of git; only per-card
  consensus and summary results committed; no per-expert per-card value in any committed file (storage ruling).
  Section 4.2 (2+ gap list) and 5.3 items 2 and 6 adjusted to fit.
- Section 3.2 added: form facts (Q136, Q141). Section 4.3 conditional on the scale removed.
- Blind statement: researcher has seen no rating value (Q138); the structure check is the only known exposure.
- Defaults applied: Q137 A, Q139 A, Q142 A and A. Free text: reflections not used, flag reasons as counts only (Q135).
- Wording: "agreement with two experts", never "validation"; no "like-for-like" claim about the card text.
- Section 9 reduced to a pointer; stop rule shortened (all questions answered).

**2026-11-26 (main session, researcher's rulings; before any rating was read):**
- Section 3.2: "rating optional when flagged" corrected to "in effect required" from the rating tool's page source;
  the instructions' definition of identity risk and "use only what the scenario says" added as form facts.
- Section 4.2: cards 2 or more levels apart are counted only; card IDs not reported.
- Plan accepted by the researcher (P-076), with "agreement with two experts", never "validation", confirmed.
