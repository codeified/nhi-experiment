# Running the Report 5 protocol on all six models (adaptation spec, proposal)

_Research-modeler, 2026-11-14. Saved by the main session at the researcher's request (the subagent's write was
refused by the tool); text unchanged. Status: **PROPOSED**, nothing accepted. No Java, test, result, reference data
or spec was changed. No model was run for this spec. The only computations were counts of input codes in
`docs/nhi-v3-reference/data/scenarios_v3_signals.json` and
`src/main/resources/threemodel/nhimg_card_codes_first_pass.json`, and the lists of cards without an evidence gap,
read from the saved baseline file `results/2026-11-13-coverage-completion/java/output/mse_cards.csv`. No summary
rate for this protocol was computed._

## Glossary (decision and question IDs appear only here)
- **Report 5 protocol**: the evidence-perturbation and minimum-sufficient-evidence experiment of the Report 5 model,
  as implemented in `src/main/java/com/nhi/experiment/nhi5/Nhi5ExperimentRunner.java` and summarised in
  `README-NHI5-JAVA.md` and `experiment-results/nhi5-java-run/nhi5_run_summary.txt`.
- **Report 5 model**: the 18-signal maximum-severity model (spec "Arm 0"), run on its own dataset
  `src/main/resources/nhi5/scenarios.json`.
- **Common protocol**: the cross-model stress tests on all 30 cards (analysis plan section 11.2 and the amendment of
  13 November).
- **The six models**: v3; guide-based (the NHI Mgmt Group scoring-guide model, "NHIMG-based" in older files); v2;
  weighted average; privilege only (B1); worst case (B3).
- **Row statuses**: tested, no-op, not applicable, degenerate. Only tested rows enter rates.
- **Complete-evidence card**: no missing and no partial-range input in the chosen arm.
- **Resolved card**: the model's own baseline has the same lowest and highest risk level (no evidence gap).
- **MSE**: minimum sufficient evidence.
- Decisions: this spec is **P-062**. The researcher choice it implements is in `DECISIONS.md` (2026-11-14) and
  reverses **P-056**. It reuses **P-054** (generalised MSE) and **P-055** (MSE comparison rule) and cites the
  critic's **P-058**, **P-059** and **P-060**. The open shift-rule question is **Q41**.
- Questions: section 8 questions are **Q65 to Q72** in `OPEN_QUESTIONS.md`, in the same order.

Tags: **[evidence-backed]** = stated in repository code, data or a cited source, or follows from the arithmetic
shown. **[opinion]** = my judgement.

## 1. Standing (read first)
1. **Chosen after cross-model outputs existed** [evidence-backed]. The researcher chose this protocol on 2026-11-14,
   after common-protocol outputs for all six models existed and after summaries were shown to the researcher. The
   researcher states they have not looked at the data files and has been unblinded since 2026-11-13. **Every result
   from this protocol is exploratory.**
2. **Beside the common protocol, not instead of it.** Both are reported; neither replaces the other. Cross-model
   statements still rest on the common protocol. Table label: "Report 5 protocol, added after cross-model outputs
   existed; exploratory".
3. **It reverses an earlier decision** (Report 5 protocol kept as v3-only verification). Formal status of both is the
   researcher's.
4. **Nothing is tuned.** No weight, cut-point, rule, coding or default changes. Every choice is fixed here before any
   summary is computed. A later change is a new dated proposal, and its results are exploratory.
5. **Most rows already exist** [evidence-backed]. For the five signal models, the missing, degraded and incorrect
   rows are a subset of saved common-protocol rows (`perturbation_runs.csv`), and MSE rows are a subset of the saved
   generalised MSE (`mse_cards.csv`). The table is mostly an aggregation of saved rows. The implementer and critic
   have read those rows. I have read their summaries on all 30 cards, but **I have not computed or seen any
   aggregate on the card sets proposed here**. Predictions in section 6 are informed by those summaries.
6. **Development data, verification wording.** Every run is on S01-S30. "Verification" means agreement with a
   model's own contract or between implementations; nothing here is "validation".
7. **No deferred number is used** (no margin, reliability threshold or effect size); no expert data enter.

## 1a. Amendment, 2026-11-14 (later): all 30 cards under coding rule v2 (research-modeler, PROPOSED)
_Applies the researcher's two answers recorded in `DECISIONS.md` on 2026-11-14: "Confirmed by the researcher" (card
set and arm) and the choice of one coding rule for every signal. The rule and its recode list are in
`docs/research/arm-coding-rule-v2.md`. Where this amendment and the older text below disagree, the amendment
governs, and the older lines are marked "superseded". No model was run and no aggregate was computed for this
amendment._

1. **Card set: all 30 cards**, in both arms, for every signal model. This replaces the 14 complete-evidence cards of
   section 3.1. Only evidenced cells are perturbed (S and S0 for the signal models; coded units for the guide-based
   model). The researcher chose this after cross-model outputs existed, so it is exploratory [evidence-backed].
2. **Arm 1 is primary; Arm 2 is the sensitivity** (unchanged).
3. **Coding rule v2 inputs.** The table is run on the recoded data file, not on the current one. The saved
   common-protocol rows were produced from the current file, so **they cannot be reused as they are**. Section 1
   item 5 ("most rows already exist") is superseded: the signal-model rows must be re-run on the recoded file.
4. **Gap cards reported separately.** Every cell of the table is given three times: all 30 cards, complete cards
   only, and gap cards only. A card is a gap card if it has any missing or partial-range input in the arm, so the
   split is defined from inputs and is shared by every signal model. Under the **final** recode list (researcher's
   rulings of 2026-11-14 applied, including the S01/S29, S16/S20 and asset-consequence rulings), the split is
   **7 complete and 23 gap in Arm 1 (complete: S01, S03, S06, S10, S18, S24, S29), and 3 complete and 27 gap in
   Arm 2 (complete: S06, S10, S29)** [evidence-backed, from the 38-cell final list in `arm-coding-rule-v2.md`
   section 3.3, applied to the data file in memory with every old code checked; unchanged by the Q113 ruling on S23
   D4.1, rechecked 2026-11-14]. _Updated 2026-11-14 (final); the
   earlier figures (6 and 24 in Arm 1, 2 and 28 in Arm 2 for the 34-cell list; 4 and 26, and 1 and 29, from the
   first proposal) are superseded. S29 is complete only because of the researcher's ruling on the S01/S29 sentence
   pair, made with S29's label known._ The split is to be **verified from the recoded file** before any table runs.
5. **The capability rule is now inside the card set** [evidence-backed]. Its precondition (D4.1 and D4.2 both
   assumed normal or not applicable) holds on S04, S21, S22 and S23 under the current coding, and on **S04 only**
   under the recode (S21 and S22 become missing on D4.1, and S23 becomes supported at 50, the Q113 ruling). Consequences:
   - Section 3.1 ("cannot act") and section 4.4 ("equals the five-anchor envelope on the primary set, capability
     rule inactive") are superseded. Wherever the precondition holds, the v3 range may not equal a five-anchor
     envelope.
   - **Worst-case degraded rows are no longer degenerate everywhere.** They are degenerate except on cards where the
     capability rule can act: S04 under the recode, or S04, S21, S22 and S23 under the current coding. Those rows
     are tested. Which rows actually differ is to be recomputed.
   - **Worst-case wrong-value rows equal v3's only on complete cards.** On gap cards, v3 reports its low level
     while worst case reports the high level. "Identical to v3 by construction" holds only on the complete subset.
6. **Tested-row counts are to be recomputed after the recode.** The figures in section 4.3 are superseded: 72
   missing, 72 degraded, 124 wrong-value directions per signal model, and 25 / 25 / 46 for privilege only, on 14
   cards (43 / 43 / 77 and 17 / 17 / 32 in Arm 2). One input fact can be checked now: under the final list the
   recoded file would have **112 evidenced (S or S0) cells per arm** (100 S, 12 S0), against 114 today (the earlier
   111 before the Q113 ruling on S23 D4.1, 110, and the first proposal's 106 are superseded; updated 2026-11-14). Row counts also depend on the 0..100 edge rule and
   on row statuses, so they are not given here.
7. **Guide-based column.** The guide model has no arms and no assumed-normal code, and every card has at least one
   unknown code. Proposal [opinion]:
   - all 30 cards, with only coded units perturbed, using the step rules the researcher accepted on 2026-11-14:
     2 points; each part on its own scale; control never shifted; degraded [s-2, s+2] clipped to the part's scale;
     "s p" shifts the floor; wrong-value tests only where the full step fits, otherwise skipped and counted;
   - the result split by the **shared signal-model complete/gap split** (item 4), labelled as defined by the
     signal-model inputs;
   - if accepted, the guide-based S04 exposure correction (7 to 7p) applied first.
   The 3-card guide-based set of section 3.1 is superseded. This is a question for the researcher.
8. **Reproduction targets.** The v3 targets in section 6 (own resolved Arm 1: 47/77, 29/77, 30/134; decisions 34,
   23, 30) are **old-data targets**. They verify the implementation on the current file only. New v3 targets come
   from the reference pack regenerated on the recoded file. The Report 5 column is unchanged (its own data).
   _2026-12-05: these old-data targets are superseded by the 2026-12-05 behavior recode (post hoc; D3.1-D3.3 missing on 11 cards; Q160 accepted). The pack contract on the old file is now 14 eligible;
   37/65, 24/65, 24/113; decisions changed 32, 21, 24. On the coding-rule v2 file (Arm 1): 11 eligible; 37/53,
   23/53, 20/93; decisions changed 27, 18, 20 (`results/2026-12-05-behavior-recode-11cards/v3-detail/`)._
9. **Predictions.** The section 6 predictions were written for the 14-card set and are **not carried over**. No new
   predictions are made for all 30 cards: common-protocol summaries on all 30 cards (current coding) have already
   been seen, so predictions there would not be informative. The recoded-data run is labelled "exploratory; inputs
   recoded after results existed".
10. **MSE rows.** Minimum-sufficient-evidence eligibility stays each model's own no-gap cards (generalised rule). On
    the recoded file those sets will shrink. They are to be recomputed and reported with their n.

## 2. The Report 5 protocol as implemented [evidence-backed, from the runner code]
| Step | What the runner does | Reference result |
|---|---|---|
| Baseline | Matrix category compared with the dataset's expected action. Cards with any uncertain signal are "not evaluable" | 29/29; S02 not evaluable (D5.2 missing). README: "post-adjudication consistency, not independent validation" |
| Eligible cards | Complete-evidence cards. In this model "complete" and "resolved" coincide | 29 |
| Missing | Each supported signal in turn becomes missing. Envelope = categories over anchors 0/25/50/75/100. Category-sensitive = more than one category | 94/130 |
| Degraded | Each supported signal in turn becomes [v−25, v+25] clipped to 0..100. Sensitive = lowest and highest possible category differ | 51/130 |
| Incorrect (undetected) | v−25 and v+25, each only if within 0..100, consumed as a point value. False reassurance = under-reporting lowered the category; unnecessary escalation = over-reporting raised it; opposite flagged for review | 51/235 (27 / 24) |
| MSE, evidence only | Keep a subset of supported signals; all others (assumed-normal included) become missing. Exhaustive search, all ties kept. Priority floor: lowest possible category at least the baseline. Exact: lowest and highest equal the baseline. Mean over achievable cards, size 0 included | 29/29, mean 1.90; 14/29, mean 2.50 |

Two facts for adaptation:
- **Decision policy.** Report 5 sends any uncertainty to "investigate, evidence gap", however narrow the range. The
  six models use the shared range rule: a gap only when the range spans more than one level, and then the lowest
  level, at least investigate.
- **Monotone.** Report 5 is a maximum, so the five-anchor envelope equals its low-to-high range.

## 3. Choices common to all six models
### 3.1 Card set (question 1)
_Superseded by section 1a items 1, 4, 5 and 7 (all 30 cards; complete and gap cards reported separately). Kept for
the record._

**Primary [opinion]: the complete-evidence cards of the arm, the same set for every signal model.**
- Arm 1: 14 cards (S01, S03, S06, S10, S12, S13, S14, S16, S17, S18, S24, S25, S28, S30).
- Arm 2: 9 cards (S06, S10, S12, S13, S14, S16, S17, S28, S30).

Reasons:
- It is the Report 5 rule taken literally, and it is defined from inputs only. Selecting cards by each model's own
  output is the model-specific selection plan 11.2 warns against [evidence-backed].
- Fact [evidence-backed, saved baselines]: in both arms this set is **exactly the intersection** of the resolved
  sets of v3, weighted average, v2 and privilege only.
- The capability rule (R11) cannot act on it: it needs D4.1 and D4.2 both assumed normal or not applicable, which
  holds only on S04, S21, S22 and S23 [evidence-backed].

**Sensitivity: each model's own resolved cards** [evidence-backed counts]:

| Model | Arm 1 | Arm 2 |
|---|---|---|
| v3 | 16 (contract set) | 14 |
| Weighted average | 17 | 16 |
| v2 | 17 | 13 |
| Privilege only | 22 | 12 |
| Worst case | 30 (no ranges by construction) | 30 |
| Guide-based (no arms) | 3 (S05, S06, S21) | 3 |

**Guide-based exception** [evidence-backed]: no guide-based card is complete-evidence (every card has an unknown
code), so it uses its 3 resolved cards in both views. On two of them (S05, S21) the leaked-credential override
decides the output.

### 3.2 Arm (question 2)
**Primary: Arm 1; sensitivity: Arm 2.**
- Report 5 has no least-privilege-gap signal, and the v3 contract for this protocol is Arm 1 (SPEC_v3 section 8)
  [evidence-backed].
- Arm 1 gives 14 cards, Arm 2 gives 9.
- The common protocol uses Arm 2 first. Departing from that is acceptable only because this protocol sits beside it
  [opinion]. The reason is the Report 5 analogy, not any result.

### 3.3 Outcomes (both reported)
- **Category-sensitive (policy-free).** Missing and degraded: the perturbed lowest and highest levels differ.
  Incorrect: the perturbed level differs from the baseline (lowest level, SPEC_v3 section 8); rows where a point
  value produces a range are counted and listed.
- **Decision changed.** Under the model's policy, with up and down counted separately (low < monitor < investigate
  < high < critical).
- Why both [evidence-backed from the policies]: under the range rule, a widened range on a high or critical card can
  leave the decision unchanged, while on a low or monitor card it always moves the decision up to investigate.
  Decision rates depend on where baselines sit relative to the investigate floor (critic 2026-11-14 item 1; older
  item C4).
- **Report 5 column:** decision change is computed from its saved files, reading "investigate, evidence gap" as
  investigate. Its policy sends every uncertain card to investigate, so the rate mostly counts baselines that were
  not already at investigate. Shown for completeness, not comparable (question 6).

### 3.4 Row statuses
As in the common protocol, decided from inputs. Only tested rows enter rates. Other rows are counted in a footer.

### 3.5 Statistics
- Counts and rates, always with n.
- Scenario-cluster bootstrap 95% interval (cards resampled, 10,000 resamples, seed recorded) only where a column has
  at least 8 cards (small-group rule by analogy [opinion]). Zero-width intervals are flagged. Guide-based: counts only.
- No hypothesis tests and no cross-column tests.

### 3.6 What may and may not be said [opinion]
- Allowed: "On card set X, in model m, k of n one-at-a-time removals of supported evidence widened the risk range
  beyond one level; d of n changed the decision (u up, w down)."
- Not allowed: cross-model rankings; "generic" labels; any "most contributing dimension across models" sentence;
  comparing raw MSE sizes across columns; the word "validation".
- Per-signal and per-dimension rankings are not part of this table.
- The Report 5 column uses different input data (18 signals, from before the cards were rewritten). It is a
  reference for the protocol, not a sixth comparison.

## 4. Per-model adaptation
### 4.1 Baseline match
| Model | Baseline row | Wording |
|---|---|---|
| Report 5 | 29/29 equal the dataset's expected action; S02 not evaluable | Consistency with design-side adjudicated labels (15 pending confirmation, Q2). Not validation |
| v3 | Outputs equal the reference pack's expected outputs, 30/30 per arm | **Verification against its own contract**; the expected outputs are the reference code's own calculations |
| Guide-based | Reproduces the critic's independent recompute (2026-11-13/14) | **Not a reference match**; implementation check only, on first-pass AI codes |
| v2 | Reproduces the critic's recompute (2026-11-14) and hand cases | Not a reference match |
| Weighted average | Reproduces the critic's recompute (2026-11-13) and hand cases | Not a reference match |
| Privilege only | Hand cases and the critic's recompute | Not a reference match |
| Worst case | Equals the high half of v3 (test on 60 card-arms) | Not a reference match |

Each cell also gives "resolved r/30" and the eligible count. Recommendation [opinion]: no Report 5 label-agreement
row. Those labels are descriptive only, and the row would turn the table into a scorecard.

### 4.2 Eligible card set
As section 3.1.

### 4.3 Units and statuses [evidence-backed from the definitions]
| Model | Unit | Tested | Other statuses |
|---|---|---|---|
| Report 5 | 18 signals | Supported | none |
| v3 | 17 signals | S and S0 cells (partial ranges not perturbed, as in the contract) | none on the primary set |
| Guide-based | Exposure, age, ownership, usage; impact parts: privilege block (control/write/read), criticality, sensitivity | Coded units (integer or "p"); unknowns not perturbed. Missing = unit becomes unknown, impact recomputed. Override flags: premise removed → flag unknown (off low, on high) | Control yes/no part never shifted |
| v2 | 17 signals through the crosswalk into 8 inputs (worst signal per input) | S and S0 | A cell hidden by a higher member is tested; an unchanged output is a result, not a no-op |
| Weighted average | 17 signals | S and S0 | none |
| Privilege only | D4.1-D4.3 | S and S0 in D4 | Others no-op. Arm 1: 25 of 72 cells; 46 of 124 directions |
| Worst case | 17 signals | Missing (decision change); incorrect | Envelope not applicable. Degraded degenerate (= over-reporting); no exception on the primary set. Resolved-set side check: tested on S04, S21, S22, S23 if P-060 is accepted (question 7) |

_The counts below are superseded (section 1a item 6): they are for 14 cards on the current coding. All counts are to
be recomputed after the recode._

Tested rows, primary (Arm 1, 14 cards) [evidence-backed, from inputs]:
- v3, v2, weighted average, worst case: 72 missing, 72 degraded (worst case: degenerate), 124 incorrect directions.
- Privilege only: 25 / 25 / 46.

Arm 2: 43 / 43 / 77, and 17 / 17 / 32 for privilege only. v3 own resolved Arm 1: 77 / 77 / 134. Guide-based counts
come from the implementer.

### 4.4 Category range vs decision change
| Model | Category-sensitive | Decision policy |
|---|---|---|
| Report 5 | Five-anchor envelope (= own range; monotone) | Own: any uncertainty → investigate |
| v3 | Own range rule (missing = 0-100) spans more than one level; equals the five-anchor envelope on the primary set (R11 inactive) | Shared range rule |
| Guide-based | Own rule (unknown likelihood factor 3-9; flag rule). Not equal to a five-anchor envelope: the low point 3 can exceed a coded 1 or 2 (question 8) | Shared range rule |
| v2 | Own interval bounds span more than one v2 level | Shared rule (native policy was identical on every saved row) |
| Weighted average | Low and high levels differ | Shared |
| Privilege only | Low and high levels differ | Shared |
| Worst case | Not applicable | Single (high) level |

### 4.5 Anchors
| Model | Step | Degraded | Incorrect |
|---|---|---|---|
| Report 5, v3, v2, weighted average, privilege only | 25 on 0..100 | [v−25, v+25] clipped, as a range | v±25 only if within 0..100, as a supported point |
| v2 | 25 on the signal, before the crosswalk; the worst-signal rule can hide it | as above | as above |
| Worst case | 25 | degenerate | as above; on the primary set identical to v3 by construction [evidence-backed] |
| Guide-based | 2 on 0..9 = one step of the guide's privilege anchors 1/3/5/7/9 [verified verbatim]; each impact part on its own scale, then impact recomputed | [s−2, s+2] clipped to the unit's own scale; "s p" shifts the floor and keeps the open ceiling | s±2 only if the full step fits the unit's own scale (Report 5 rule); clipped steps not run, counted (question 3) |

### 4.6 MSE
- Rules: the accepted generalised MSE, evidence only (S, S0 and R selectable; A becomes M and is not selectable; M
  and NA unchanged), both targets, all ties kept, target = the model's own baseline. Read from saved output and
  filtered to the card set; no new search.
- Report per cell: achievable a/N; mean size over achievable cards **including size 0**; number of trivial cards;
  mean number of selectable units.

| Model | Structural effect printed under the cell |
|---|---|
| v3 | Eligibility needs no gap, and missing consequence always opens one, so consequence is always evidenced and "consequence essential" is partly built in (critic item 2) |
| Guide-based | Evidence only = assumption inclusive (no A code); companion with unknown low point 0 shown beside. 3 cards; on S05/S21 the result is the flag rule, not evidence weight |
| v2 | Exact target needs nearly every input known; with A forced to missing, few cards can be achievable [opinion on how few] |
| Weighted average | Same saturation |
| Privilege only | Every minimum set lies inside D4 |
| Worst case | Priority floor trivial (size 0) by construction on the primary set; printed as "trivial by construction" |

Display rule (question 5): side-by-side means are a display exception to the earlier "never compare raw sizes
across models" ruling. Each mean is printed with its selectable-unit count and "not comparable across columns". No
sentence ranks models by MSE size.

## 5. Output table (exact layout)
Title: **"Report 5 protocol on six models: Arm 1, complete-evidence cards. Added after cross-model outputs existed;
exploratory. Reported beside the common protocol, which it does not replace."** The same table is produced for Arm 2
and for the resolved-set side check.

| Measure | Report 5 model (reference, own data) | v3 | Guide-based | v2 | Weighted average | Privilege only | Worst case |
|---|---|---|---|---|---|---|---|
| Card set | 29 of 30 (S02 out) | 30 (complete c / gap g; to be recomputed after the recode) | 30, coded units only (split as signal models) | 30 (c / g) | 30 (c / g) | 30 (c / g) | 30 (c / g) |
| Units perturbed | 18 signals | 17 signals | 4 factors + 3 impact parts | 17 signals (8 inputs) | 17 signals | 3 signals read | 17 signals |
| Baseline | 29/29 match expected action (S02 unresolved); consistency, not validation | verification: 30/30 equal contract; resolved r/30 | verification only, no reference; resolved 3/30 | verification only, no reference; resolved r/30 | same | same | verification only; no ranges |
| Missing: category-sensitive | 94/130 (72.3%) | k/72 | k/n | k/72 | k/72 | k/25 | not applicable |
| Missing: decision changed (up, down) | k/130 (u, w), own policy | k/72 (u, w) | k/n | k/72 | k/72 | k/25 | k/72 |
| Degraded: category-sensitive | 51/130 (39.2%) | k/72 | k/n | k/72 | k/72 | k/25 | degenerate (= over-reporting) |
| Degraded: decision changed (up, down) | k/130, own policy | k/72 | k/n | k/72 | k/72 | k/25 | degenerate |
| Incorrect: category changed | 51/235 (21.7%) | k/124 | k/n | k/124 | k/124 | k/46 | k/124 (identical to v3 by construction) |
| of which under: false reassurance | 27/117 | k/n_u | k/n_u | k/n_u | k/n_u | k/n_u | k/n_u |
| of which over: unnecessary escalation | 24/118 | k/n_o | k/n_o | k/n_o | k/n_o | k/n_o | k/n_o |
| opposite-direction shifts (review) | 0 | k | k | k | k | k | k |
| Incorrect: decision changed (up, down) | k/235 | k/124 | k/n | k/124 | k/124 | k/46 | k/124 |
| MSE priority floor, evidence only | 29/29; mean 1.90 | a/14; mean (trivial t; selectable s) | a/3; mean (companion beside) | a/14; mean | a/14; mean | a/14; mean | trivial by construction |
| MSE exact category, evidence only | 14/29; mean 2.50 | a/14; mean | a/3; mean (companion beside) | a/14; mean | a/14; mean | a/14; mean | a/14; mean |
| Rows not in rates (no-op / NA / degenerate) | 0 | counts | counts (incl. skipped clipped steps) | counts | counts | counts | counts |

Notes printed under the table:
1. The Report 5 column uses its own data and policy; it is a reference, not a comparison.
2. Columns differ in units and aggregation; there is no column ranking.
3. Guide-based: 3 cards, first-pass AI codes, counts only.
4. MSE means are not comparable across columns.
5. Intervals appear only for columns with at least 8 cards; zero-width intervals are flagged.

Machine-readable output: a long CSV (measure, model, configuration, arm, cardSet, k, n, rate, ciLow, ciHigh, up,
down, status, note) plus the rendered markdown.

## 6. Predictions (stated before any aggregation)
_Superseded for the card set (section 1a items 8 and 9). The predictions below were for the 14-card set on the current
coding; they are not carried over. The reproduction targets are old-data targets._
These are informed by the definitions, input counts and the common-protocol summaries I have read (disclosed).
Numbers already fixed by existing outputs are **reproduction targets**. Nothing will be adjusted to fit.

**Reproduction targets [evidence-backed]:**
- The Report 5 column equals `nhi5_run_summary.txt`.
- v3 own resolved Arm 1: 47/77, 29/77, 30/134; decisions changed 34, 23, 30; v3 MSE equals the existing output.
  _2026-12-05: superseded by the 2026-12-05 behavior recode (post hoc; D3.1-D3.3 missing on 11 cards; Q160 accepted); now 14 eligible, 37/65, 24/65, 24/113, decisions changed 32, 21, 24 (old file);
  11 eligible, 37/53, 23/53, 20/93, decisions changed 27, 18, 20 (v2 file)._
- Worst-case incorrect rows equal v3's on the primary set, row by row.
- Guide-based MSE equals the saved generalised MSE.

**Predictions (Arm 1, 14 cards):**

| Model | Missing | Degraded | Incorrect | MSE (evidence only) |
|---|---|---|---|---|
| v3 | ~55-70% sensitive; fewer decision changes than sensitive rows, mostly down (high/critical → investigate) [opinion, informed by the contract and the critic's direction finding] | ~30-45% | ~15-30%, under and over roughly balanced | Priority floor achievable on all 14, sets of 1-3; exact not achievable on ~3-7 of 14 (A forced to M raises the upper bound) |
| Guide-based | S05/S21: only removing exposure can change anything (override); S06 has at least one sensitive unit; low count [S05/S21 evidence-backed; S06 opinion] | S05/S21: no change | S05/S21: no change; at most 2 changes in total | reproduction target |
| v2 | ~35-60%; **every decision change up, to investigate** (no v2 low level reaches high here; range rule floors at investigate) [structure evidence-backed; rate opinion] | ~10-30%, up only | ≤ ~15% (a 25-point step moves the score at most 5 points) [bound evidence-backed] | Exact achievable on ~0-3 of 14 |
| Weighted average | ~10-30% (one missing signal widens the score by at most 100/(6 × signals in its dimension) = 5.6-8.3 points against 25-point bands) [bound evidence-backed]; up only | ≤ ~15% (width ≤ 4.2) | ≤ ~10% (shift ≤ 2.1) | Exact achievable on ~0-4 of 14 |
| Privilege only | ≥ 75% of tested rows (missing D4 sets high to Very high unless already there); both directions | ~30-60% | ~30-55% | Sets inside D4; exact not achievable where a D4 cell is A and the baseline is below Very high |
| Worst case | Decision changes up only; rate between half of v3's sensitive rate and v3's sensitive rate [opinion] | degenerate | identical to v3 | Priority floor trivial on all 14; exact achievable on a minority |

## 7. Implementation request (java-implementer, only after Q65-Q67 are answered)
_Amended (section 1a): run only after the recoded data file and the regenerated reference pack exist. Step 1 reads
re-run rows on the recoded file, not the saved rows. Step 5 adds the input-count check (112 evidenced cells per arm;
complete/gap split 7/23 in Arm 1 and 3/27 in Arm 2, as in section 1a item 4) and the section 1a item 5
capability-rule checks._
- No change to model code, rules, defaults or the reference pack, and no new model run for the signal models.
- Aggregation code (Java in `threemodel` or a sibling package, or a recorded `python3 -I` script) writes to
  `results/<date>-report5-protocol-all-models/` with a `run.json` recording configuration, code commit or
  "uncommitted" plus file hashes, and input hashes.

Steps:
1. **Read** (read only): `results/2026-11-13-coverage-completion/java/output/perturbation_runs.csv` (one-signal
   removal, degraded range, one-step shifts by direction, status); `mse_cards.csv` and the baseline files;
   `experiment-results/nhi5-java-run/*.csv`; the reference pack expected outputs; the guide-based card codes.
2. **Filter** to the card set, tested rows only, and compute every cell of section 5.
3. **Guide-based shifts:** apply Q67. Drop and count clipped incorrect rows. If a full-step row is not among the
   saved rows, run it with the unchanged model and record that.
4. **Report 5 decision change:** from the saved files (Q70).
5. **Verification before showing anything:** section 6 targets; tested-row counts equal section 4.3; worst-case
   incorrect equals v3 row by row on the primary set; MSE rows equal `mse_cards.csv`; if possible, the critic
   recomputes a sample.
6. **Outputs:** the long CSV; three rendered tables (Arm 1, Arm 2, resolved-set side check); a structural table of
   no-op, not-applicable, degenerate and skipped rows.

## 8. Questions (priority order; Q65-Q72)
1. Shared complete-evidence set first, own resolved as side check? Recommend yes.
2. Arm 1 first? Recommend yes.
3. Guide-based full 2-point steps, own part scales, control never shifted, same ruling for both protocols?
   Recommend yes.
4. Keep the guide-based column? Recommend yes (labelled, counts only).
5. MSE means as a display exception? Recommend yes.
6. Report 5 decision-change row from saved files, "not comparable"? Recommend yes.
7. Worst-case degraded "degenerate" on the shared set; follow P-060 in the side check if accepted? Recommend yes.
8. Own unknown rule for the missing range? Recommend yes.

## 9. Engagement with criticism
- [opinion] A one-anchor perturbation on a five-level matrix measures closeness to a cell boundary as much as the
  importance of the evidence. Cox (2008), "What's Wrong with Risk Matrices?", Risk Analysis 28(2) (section not
  checked here), argues that matrices have coarse resolution and can give quantitatively different risks the same
  rating. Category-sensitive rates are therefore properties of each model's boundaries on these cards.
- [opinion] Complete-evidence eligibility selects the best-evidenced cards, so it says nothing about thin-evidence
  behaviour. The common protocol covers that, which is a reason to keep both.
- [evidence-backed] Adding this protocol after outputs existed is a forking path. The safeguards are: choices fixed
  before aggregation; both protocols reported; no tuning; the exploratory label.
