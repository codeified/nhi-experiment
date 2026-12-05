# Independent critique: coverage-completion build and run, and v2 in the expert-agreement analysis (2026-11-14)

Reviewer: independent-critic. Scope:
- `results/2026-11-13-coverage-completion/` (run.json, java/output, crosscheck files);
- the new code in `threemodel/` (`V2CrosswalkModel`, `CoverageRules`, `MseAnalysis`, `CoverageCompletionRunner`, the
  `NhimgModel` flag-rule overload) and its four new test classes;
- read against `docs/research/coverage-completion-proposal.md`, the analysis-plan amendment of 13 November, the
  researcher responses in `DECISIONS.md` (2026-11-13 late and 2026-11-14) and the implementer handoff of 2026-11-14;
- added mid-task by the coordinator: `results/2026-11-14-expert-agreement-v2/` and its handoff.

**Blinding.** This file contains model output. The researcher is blind to output until their own coding is done and
should not open this file before then. **No participant is named.** The experts are "Expert A" and "Expert B".

Tags: **[evidence-backed]** = a number I computed from repository data, code or results (method in section 7);
**[opinion]** = a judgement the data cannot settle.

## 1. Summary table (ranked by impact on the paper's conclusions)

| # | Severity | Issue | Short action |
|---|---|---|---|
| 1 | **High** | "D6 has the highest per-dimension decision-change rate" holds clearly only for v3, and modestly for the weighted-average model. On a common set of cards, D6 **ties** with D3 and D4 in v2, with D1 in B3, and with D4 in NHIMG. The lead comes from the denominator: the 8 cards with D6 already missing are relabelled NO for D6 only. The changes also go in **opposite directions**: in v3 and NHIMG every change is a drop to INVESTIGATE; in the weighted-average model and v2 every change is a rise to INVESTIGATE | Do not state a cross-model D6 finding from these rates. Report rates on a common card set, split by direction, and beside a policy-free outcome |
| 2 | **High** | The MSE "D6 is most essential" result is largely built in. Every v3 and v2 eligible card has D6 evidenced (0 of 14 and 0 of 13 lack it), because missing D6 always opens a gap. In the weighted-average model and v2 under the exact target with assumptions allowed, the minimum sets hold almost every unit, so all dimensions sit near 1.0 (v2: D3 to D6 all 1.0). NHIMG has 3 cards, 2 of them decided by the leaked-credential override alone. B3 priority floor is trivial on 30 of 30 cards | Report MSE as structural description only. Name the selection effect. Do not rank dimensions across models from it |
| 3 | Medium | The NHIMG "before/after" split is path-dependent if it is given as rates. In counts it is clean: relabelling changes only the denominator (F2-N 180 to 87 rows), and the flag rule changes only the numerator (22 to 26 changes, on S05, S08 and S21) | Report it as counts: "denominator from relabelling, numerator from the flag rule" |
| 4 | Medium | v2 queue tau-b of -0.13 (Arm 2) reproduces. It is caused by the rank key, not by ties. The queue sorts on the upper bound first, and v2's upper bound tracks how many inputs are unknown (tau-b 0.60), so the queue runs uncertainty-first. Against the experts' upper end it is +0.46; with a low-first key it is +0.71. v3 and the weighted-average model hide the same effect because their upper levels are heavily tied | Report the queue figure as a property of the priority rule. Add queue vs the expert upper end. Do not read -0.13 as "v2 ranks badly" |
| 5 | Medium | The MSE denominator under "assumption inclusive" counts assumed-normal cells as "evidenced". The researcher's wording ("divided by the number of eligible cards where the unit is evidenced") says otherwise. With evidenced-only denominators, v3's D2, D3 and D5 tie with D6 at 1.0 (on N = 2 to 3) | Researcher to rule (open reading 5). Report both, with N |
| 6 | Medium | v2 native policy (D-c) is identical to D-a on all 60 baseline card-arms and all 2,901 v2 perturbation rows. The appendix run adds no information on S01-S30 | Report it as "identical on these data", not as a sensitivity result |
| 7 | Medium | The flag rule touches only flags the card sets (open reading 4). The symmetric reading (an unset flag also becomes unknown when its premise is removed) leaves every decision unchanged. It changes the upper level on 30 NHIMG T rows (S01, S13, S24) | Researcher to rule. If kept, state that the rule is asymmetric |
| 8 | Low | B3 F4a "degenerate" fails on S22 D5.2 (both arms), through R11. R11 can act only where D4.1 and D4.2 are both A or NA (S04, S21, S22, S23 in Arm 2), and that is an input condition. So DG can be narrowed without looking at outputs | Mark B3 F4a as T on those four cards, DG elsewhere (open reading 1) |
| 9 | Low | Hand case V2-14 contradicts the written quality rule. The implementer followed the rule. Under that rule, low confidence never changes a mapped v2 decision on S01-S30 (item 6) | Correct the table, not the code (open reading 2) |
| 10 | Low | Wording and provenance. "v2 never reaches HIGH or CRITICAL" is true of decisions, but v2's upper level is HIGH on 2 Arm 2 cards. Several bootstrap intervals are degenerate ([1, 1] at 14 of 14). The code is still untracked (HEAD 229883b). Participant names remain in two older documents (Q51) | Reword. Mark degenerate intervals. Commit and tag. Pseudonymise |

Counts: 2 High, 5 Medium, 3 Low.

## 2. What reproduces (independent implementation) [evidence-backed]

I wrote my own code from the proposal (sections 2-6), `baselines.md`, the v2 engine source as written and the v3 Python
reference (`nhi_v3_reference.py`). I did **not** use or read the implementer's `crosscheck_coverage_completion.py`. The
NHIMG model and the weighted-average model come from my own scripts of 2026-11-13. All the code is in my scratchpad
(section 7).

| Check | Result |
|---|---|
| v2 engine classes unmodified | `git status`/`git diff` show only `.gitignore` and `Nhi5DatasetLoader.java` changed; the SHA-256 of `RiskCalculatorV2`, `DecisionEngineV2`, `EvidenceCompletenessEngine`, `Evidence`, `EvidenceQuality`, `RiskCalculationV2` equal run.json. All other code, input and output hashes in run.json match the files |
| v2 crosswalk and decisions follow the researcher's decisions | X1 and X2 member lists in `V2CrosswalkModel` equal proposal table 3.1 exactly; MAX within an input; A 0/0, M 0/100, R lo/hi, NA excluded; bounds from two unchanged `calculate()` calls (I1); D-a = shared policy with R9; D-c mapping on `decisionCategory` as in proposal section 4. No R11, cap or escalation |
| (1) v2 baseline, X1 and X2, D-a and D-c, both arms | **180 of 180** rows match on every input bound, quality, rounded risk (Java `Math.round` arithmetic, calculator summation order), exact risk, levels, decision, gap, confidence and native category. Counts: X1/D-a Arm 2 1/11/18/0/0 with 17 gaps; Arm 1 4/12/14/0/0, 13 gaps; X2 Arm 2 4/10/16/0/0; X2 Arm 1 6/10/14/0/0; D-c low confidence on 6 (Arm 2) and 4 (Arm 1) cards. Queue positions 180 of 180 |
| (2) Stress-test rows, all signal models (v3, weighted-average, v2 x3, B1, B3) | **20,307 of 20,307** rows match on base and perturbed levels, decision, gap (NA for B3), decision change, rank before and after, and **status**. The row set equals the set I generated from the protocol definitions, for every model and arm |
| (2) NHIMG rows with the flag rule | **1,361 of 1,361** rows match on levels, decision, gap, status and the `flagRule` note |
| (2) Status decided from inputs | My status uses only the cells that differ between the base and perturbed vector (or card), intersected with what the model reads. It agrees on every row. It is not output-based: T rows with unchanged output are common (v3 1,770, B1 210), and every NO row has unchanged output |
| (3) T-only summaries | **872 of 872** summary groups match (rows, T, NO, DG, decision, low and high changes). Relabelling and NHIMG split: section 4 |
| (4) Generalised MSE, six models | **1,440 of 1,440** card results match (status, selectable units, minimum size, number of sets, every minimum set, essential and appearing units and dimensions). **1,016 of 1,016** rate rows match (N, essential, appearing, zero-evidence count). Eligible counts in Arm 2: v3 14, weighted-average 16, v2 13, B1 12, B3 30, NHIMG 3 (S05, S06, S21). v3 Arm 1 against the original `V3MseAnalysis` files of the contract-reissue run: **64 of 64** |
| (4) Bootstrap intervals | 12 of 12 sampled dimension rows match. I used my own re-implementation of `java.util.Random` (seed 20261113, interpolation p x (B - 1)) |
| (5) Handoff headline table | Every rate reproduces. F2 Arm 2: v3 34/172, weighted-average 62/172, v2 53/172, B1 11/30, B3 43/172, NHIMG F2-N 26/87. F1: 28/114, 34/114, 34/114, 11/33, 30/114, NHIMG 24/106. Top F1 signals as stated (v3 D4.1 8/19 and D6.1 8/20; weighted-average D6.2 6/17; v2 D6.1 10/20; B1 D4.3 6/9; B3 D6.2 8/17; NHIMG privilege block within impact 17/51 at group level) |
| Added: v2 expert agreement | v2 X1/D-a Arm 2: risk QWK at the lowest end 0.181 [0.09, 0.27]; decision -0.114; gap match 24/29 = 83%; continuous tau-b 0.709 [0.54, 0.83]; queue tau-b -0.127 (Arm 1 0.116); below consensus on 28 of 29 cards; alternative reading 0.125 on 14 cards (1 resting on one rating). X2: 0.138, gap 90%, alternative 0.089. All match the handoff (my bootstrap seed differs; interval ends agree within 0.01) |

Not done: a rebuild of the Java from a clean copy (the permission was denied in this session). The byte-identity claims
in `regression_check_stdout.txt` therefore rest on the implementer's run. My row-level recompute covers every output
row of the files I checked.

## 3. The High items

### 3.1 "D6 most contributing across models" is mostly a denominator and policy effect (item 1)

**Evidence [evidence-backed]** (F2, Arm 2, T rows, decision change):

| Model | Handoff denominators | Same 22 cards (D6 evidenced) for every dimension | Direction of every change |
|---|---|---|---|
| v3 | D6 16/22, D4 11/30 | D6 16/22, D4 11/22 | all down to INVESTIGATE |
| weighted-average | D6 12/22, D1-D5 10/30 each | D6 12/22, D1-D5 9/22 each | all up to INVESTIGATE |
| v2 | D6 12/22, D3 and D4 12/30 | **D3 = D4 = D6 = 12/22** (the same 12 cards) | all up to INVESTIGATE |
| B3 | D6 9/22, D1 and D5 9/30 | **D1 = D6 = 9/22** | up (one down) |
| NHIMG F2-N | D6 8/20, D4 9/24 | **D4 = D6 = 8/20** on the 20 shared cards | all down to INVESTIGATE |

- The 8 cards with D6.1 and D6.2 both M (S02, S07, S08, S15, S19, S20, S22, S23) are NO for D6 only. In v3 all 8 are
  already INVESTIGATE at baseline, so they can never change, under any dimension. Dropping them from the D6
  denominator alone raises D6 relative to every other dimension.
- In v3, the 16 D6 changes are exactly the 16 cards whose baseline is not INVESTIGATE (12 HIGH, 4 CRITICAL). Removing
  D6 always opens the impact range, and R9 sends the decision to INVESTIGATE. The D6 rate is therefore "share of cards
  not already in the INVESTIGATE floor". This is critique item C4 of 2026-11-08 (the INVESTIGATE minimum absorbs
  uncertainty) in a new form.
- In the weighted-average model the changed card sets under D1, D2, D3 and D5 are nearly identical (S01, S03, S08,
  S12, S17, S18, S21, S26, S30 in every one). Whether a card changes depends on where its baseline score sits, not on
  which dimension is removed.
- F1 shows the same split: v3 changes are HIGH to INVESTIGATE (17), CRITICAL to HIGH (9) and CRITICAL to INVESTIGATE
  (2); weighted-average and v2 changes are all LOW or MONITOR_REMEDIATE to INVESTIGATE (34 of 34 each).

**Evidence for the claim [evidence-backed].** For v3, D6 leads on any denominator (16 vs 11 on the same cards). For
the weighted-average model it leads by 3 cards on the same 22. D6 carries the largest v2 weight (0.25), and in v3 it
bounds impact (R14). So "losing D6 matters" is true **by construction** in those models [opinion: by construction is
not a finding about evidence].

**Judgement [opinion].** A cross-model sentence such as "D6 is the most decision-critical dimension across models" is
not supported. It mixes opposite directions, and plan 11.4 requires the same direction before a pattern can be called
generic. It also rests on denominators that differ by dimension, and on the shared INVESTIGATE floor.

**Test that would settle it.** For each model, recompute F2 rates (a) on the common card set where every dimension has
a T row, (b) split into up and down, and (c) on a policy-free outcome (low level changed, high level changed, width
change). Pre-declare that a "most contributing" statement needs a lead on (a) in the same direction.

### 3.2 MSE "D6 essential" is largely selection and saturation (item 2)

**Evidence [evidence-backed].**
- **Selection.** Eligibility means no gap at baseline. In v3 and v2 a missing D6 always opens a gap, so every eligible
  card has D6 evidenced: 0 of 14 (v3) and 0 of 13 (v2) eligible cards have D6 all M. Within those cards, keeping the
  baseline also needs D6. In v3, priority floor, D6 is essential on 14 of 14 under both rules.
- **Saturation.** Under exact category with assumption inclusive, the minimum sets are almost the whole selectable set
  in the weighted-average model (sizes 12 to 17, median 13) and in v2 (10 to 13). Essential rates are high for every
  dimension. In v2, D3, D4, D5 and D6 are all 13/13 = 1.0 (the handoff says so). Weighted-average: D6 14/15, the other
  dimensions 10-11/16.
- **NHIMG**, 3 eligible cards. S05 and S21: the MSE is {exposure} under both targets and both unknown rules. These two
  cards carry LEAK = ext, so the result is the flag rule (exposure dropped, so the override becomes unknown), not
  evidence weight. S06: size 2 (priority floor) or 5 with two sets (exact). The N-S2 companion changes S06 only.
- **B3**: priority floor is trivial on 30 of 30 cards in both arms, as predicted in proposal 6.4.
- Intervals such as D6 14/14 give a bootstrap interval of [1, 1]. That carries no information about uncertainty.

**Judgement [opinion].** The handoff already says "descriptive only", which is right. The main text should still not
present "D6 has the highest essential rate in v3, the weighted-average model and v2" as a finding about which evidence
is decision-critical. It is mostly a consequence of who is eligible and of each model's aggregation.

**Test.** Report, per model, the share of eligible cards on which each dimension is evidenced, beside every rate.
Add the all-30 "range-preserving" target (Q56, not adopted) only as a sensitivity: it removes the selection, but it was
added after results, so it would be exploratory.

## 4. Relabelling and the NHIMG split (item 3) [evidence-backed]

| NHIMG family (ALL units) | Before: all rows, flags fixed | Relabel only: T rows, flags fixed | Flag rule only: all rows | After: T rows, flag rule |
|---|---|---|---|---|
| F1-N | 20/106 = 0.189 | 20/106 | 24/106 | 24/106 = 0.226 |
| F2-N | 22/180 = 0.122 | 22/87 = 0.253 | 26/180 = 0.144 | 26/87 = 0.299 |
| F2-N-all | 20/180 | 20/81 | 24/180 | 24/81 = 0.296 |
| F2-fleet-N | 25/210 | 25/108 | 30/210 | 30/108 = 0.278 |

- The rise from 0.122 to 0.299 splits as +0.131 then +0.046 if relabelling comes first, and +0.022 then +0.155 if
  the flag rule comes first. Neither split is unique. The counts are: **relabelling moves the denominator (180 to 87);
  the flag rule adds 4 changes (S05, S08, S21)**. The paper should give the counts.
- v3 and the weighted-average model lose 8 D6 rows per arm from F2 (and 8 from F2-fleet). The v3 F2 rate moves from
  34/180 to 34/172. This is a small, denominator-only change.
- **[opinion]** For NHIMG, most of the after rate comes from no longer counting card-dimension pairs that change
  nothing (93 of 180 F2-N rows). That is the intended effect of the T-only rule. Because the change is large, the
  paper's before/after sentence should put the counts first.

## 5. The five open implementer readings, plus D-c

1. **B3 F4a DG exceptions (item 8).** [evidence-backed] 228 B3 F4a rows; 226 equal their F4b +25 twin, and 2 differ
   (S22 D5.2, both arms: F4a HIGH, twin CRITICAL). Counted as T, B3 F4a would change decisions on 11 of 114 (Arm 2) and
   8 of 114 (Arm 1). [opinion] DG should be narrowed by an **input** condition, so that the "decided from inputs" rule
   still holds: R11 can act only when D4.1 and D4.2 are both A or NA (S04, S21, S22, S23 in Arm 2). On those cards
   label F4a as T; elsewhere DG is exact by construction.
2. **V2-14 (item 9).** [evidence-backed] Under the written rule, D1.1, D2.1 and D5.1 = M with the other members S0
   gives A, M and O PARTIAL, confidence 81.25 and RISK_UNCERTAIN. Only fully missing inputs give 62.5 and
   LOW_CONFIDENCE. The implementer is right; the table needs correcting. [opinion] Keep the rule. Changing it now, after
   D-c outputs exist, would be a post-hoc choice.
3. **v2 exact rank key.** [evidence-backed] The positions reproduce with the exact fractions. S02 Arm 2 has a
   half-cent upper risk (64.375). [opinion] Using the exact value is correct: it implements "riskHigh" as defined
   without introducing a floating-point order effect, and categories are unaffected.
4. **Flag rule only on set flags (item 7).** [evidence-backed] Decision-change rates are identical under both
   readings. The upper-level change rises from 14 to 18 of 106 (F1-N) and from 10 to 14 of 87 (F2-N): 30 T rows on S01,
   S13 and S24. [opinion] The asymmetric reading is defensible: the card states the leak status, and that statement is
   not the exposure factor. It should still be stated as a choice, because "the flag becomes unknown" can be read
   either way.
5. **MSE denominator under assumption inclusive (item 5).** [evidence-backed] With evidenced-only denominators
   (S, S0, R), v3 exact category reads D1 2/4, D2 2/2, D3 2/2, D4 11/14, D5 3/3, D6 14/14, against 6/14, 8/14, 8/14,
   11/14, 7/14, 14/14 as implemented. [opinion] The researcher wrote "evidenced", and under assumption inclusive an A
   cell is an assumption, not evidence. Both versions should be reported, and the researcher should rule.
6. **D-c (item 6).** [evidence-backed] D-c equals D-a on 60 of 60 baseline card-arms and 2,901 of 2,901 perturbation
   rows (levels, decision, gap). Low confidence occurs only on cards that already have a gap, and no v2 low level
   reaches HIGH, so neither difference allowed by proposal section 4 can occur.

## 6. v2 queue tau-b of -0.13 (item 4)

**Evidence [evidence-backed]** (Arm 2, 29 cards, consensus at the lowest end unless stated):
- Queue position (negated) vs consensus lowest end: -0.127. Against the consensus upper end: +0.464.
- The same 30 cards ordered by a low-first key (lowLevel, riskLow): +0.706, which equals the continuous low-score
  tau-b of 0.709.
- v2 highLevel vs consensus lowest end: -0.331. Continuous riskHigh vs consensus lowest end: -0.236.
- v2 riskHigh vs the number of inputs that are not COMPLETE: +0.597. riskLow vs the same count: -0.571.
- 9 of the top 10 queue positions are gap cards.
- v3 and the weighted-average model: highLevel vs consensus lowest end is -0.02 and -0.06. Their upper levels are
  heavily tied (v3 is mostly Very high), so their queues are ordered mainly by the low level. v2's continuous upper
  bound has few ties, so the uncertainty-first order shows through.

**Judgement [opinion].** -0.13 is the rank key working as designed (upper bound first, D-008), set against the wrong
comparator (the experts' lowest end). It is not a tie or rounding artefact, and not a defect in v2 scoring. Report the
queue against the upper end as well. The experts were never asked for a priority order, so neither comparison
validates the queue.

## 7. Method (reproducible)

Scripts in `/private/tmp/claude-501/-Users-vinit-khera-nhi-experiment/d27a02f6-837c-4ad2-b615-bf46b4e3611b/scratchpad/critic2/`
(not in the repository), each run with `python3 -I`:
- `models.py`: v3 and B3 through the unchanged reference `bounds()` and `decide()`; B1, weighted-average, v2 (X1/X2;
  D-a/D-c; Java `Math.round` and summation order; exact fractions) and NHIMG with the flag rule (plus a symmetric
  variant), written from the specifications;
- `step1_v2.py`: v2 baseline and queues;
- `step2_pert.py`: every signal-model row, rebuilt from my own reading of the protocol; status from the cell differences;
- `step3_nhimg.py`: NHIMG rows, status, flag note and the before/after split;
- `step4_mse.py` and `step5_msecmp.py`: exhaustive MSE search (multiprocessing), compared with `mse_cards.csv`,
  `mse_sets.csv`, `mse_rates.csv` and the 2026-11-11 `v3_mse_*.csv`;
- inline scripts (commands in this session) for the denominator, direction, bootstrap and expert-agreement checks.
  The expert-agreement checks reuse my own `critic/ea.py` consensus of 2026-11-13.

## 8. Earlier critique items

- **Resolved:** three-model critique item 4 (no-op pairs counted; flags fixed). The T/NO/NA/DG status and the flag rule
  were both verified row by row here. Q38 is resolved in the implementation (the researcher's ruling). Q42(a) is
  resolved by the NO status. Q48: ranks are now checked for every signal-model row and for the v2 queue, so Q48 is
  resolved for signal models; NHIMG ranks are still unchecked.
- **Partly resolved:** three-model item 7 (independent check). This run is now independently recomputed, but the
  Java rebuild was not repeated by me. Three-model item 2 and Q47 (NHIMG unknown low point): the N-S2 companion is in
  the MSE, and on S06 it changes the minimum set (size 2 to 4, priority floor). C7 (statistics): the bootstrap is
  reproduced, but degenerate intervals are not flagged.
- **Still open:** C4 (the INVESTIGATE floor absorbs uncertainty), now visible as the main driver of cross-model
  decision-change rates (item 1). Three-model item 6 (commit and tag), not met. Q51 (names in older documents). C2
  (circularity): the v2 expert figures inherit it, and the handoff labels them correctly.
- **My own earlier claims:** nothing found contradicts them.

## 9. Language and independence

- "Verification" is used correctly throughout the run record, and no figure is called validation. The v2 expert
  figures carry "anchored, v3-aggregated; exploratory".
- All material is synthetic or repository-internal. No new external source was used, and no employer content was
  found in the new files. No participant names appear in the new run folders. Two older documents still contain
  names (Q51).
