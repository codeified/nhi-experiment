# Coverage completion: one consistent stress-test programme for all six models (proposal)

_Research-modeler, 2026-11-13 (late). Status: **PROPOSED**, nothing accepted. Decisions P-051 to P-057 in
`DECISIONS.md`; questions Q54 to Q59 in `OPEN_QUESTIONS.md`. No Java, test, result, reference data or spec
was changed. No model was run on S01-S30 for this proposal. The only computations were (a) counts of
input codes in `scenarios_v3_signals.json` and (b) the synthetic test cases in section 9, which were checked
with the unchanged Python reference (`nhi_v3_reference.py`) and exact fractions. Scratch script:
`/private/tmp/claude-501/-Users-vinit-khera-nhi-experiment/d27a02f6-837c-4ad2-b615-bf46b4e3611b/scratchpad/rm/check.py`._

_**Status update 2026-11-13 (late), research-modeler.** The researcher has responded to every item
(recorded by the main session at the end of `DECISIONS.md`): "yes" to P-051, P-052, P-054, P-055, the
Q38 flag rule and the v2 written contract (Q59); "yes, with conditions" to P-053 (statuses and before/after
rates stated in the paper and deck) and P-056 (deep-run findings reported); "ok" to P-057. **One
recommendation was overridden:** v2 is ADDED to the generic-pattern model set (section 5.3 recommended
not), with the three-model classification reported beside the four-model one. The responses are registered
in `analysis-plan.md`, section "Amendment, 13 November 2026, made after first results were seen". Formal
status in `DECISIONS.md` is still **Proposed** until the researcher marks it; the body below is unchanged._

Tags: **[evidence-backed]** = stated in repository code, data or a cited source, or follows from the
arithmetic shown. **[opinion]** = my judgement, for the researcher to accept or replace.

## 0. Standing of this proposal (read first)

1. **These are additions made after first results were seen** [evidence-backed]. Before this proposal
   was written, the following were produced and read: the three-model first pass, the unknown-rule swap
   runs, the expert-agreement analysis and two critiques that quote output. Everything in this file is
   therefore a **post-hoc amendment** to the analysis plan, not part of the pre-registered design. If it is
   accepted, it is logged as a dated deviation (plan section 9) and labelled "added after first results".
2. **Exploratory where it depends on the three deferred numbers** (non-inferiority margin, expert-alpha
   threshold, minimum effect size e). Any result in this programme that uses one of them is exploratory.
   The MSE comparison (section 6) uses none of them and is descriptive by design.
3. **No tuning toward expert agreement.** Every choice below (crosswalk, decision policy, MSE rules,
   no-op rules) is fixed in this file before any v2 output exists and before any new MSE output exists.
   - None of these choices may be revised after their outputs or their agreement with experts or labels
     are seen. A revision is a new proposal, labelled exploratory.
   - The v2 weights (0.40/0.35/0.25 and the within-construct weights) and its cut-points (80/60/40/20)
     are taken **as written in the code**. They are not changed.
   - The historical v2 MSE test (`MinimumSufficientEvidenceExperimentTest`) used expected labels as the
     target. That target is **not** used here: every target is the model's own full-evidence output.
4. **Step 1 inherits the expert-data caveats.** The current expert file
   (`nhi_calibration_answers_v5.csv`) has risk and action derived by v3's aggregation, and anchored to
   v3-aligned drafts (critique 2026-11-13, items 1-2; P-048). Any v2 figure against it is "agreement with
   anchored, v3-aggregated responses; exploratory", exactly as for the other five models. It is never
   called validation.
5. **Development data.** All four steps run on S01-S30, which are development data. They describe model
   behaviour on synthetic cards (verification and behaviour), not correctness. Evaluation claims still
   need held-out cards or blinded cold ratings (P-049).

## 1. Coverage now and after this proposal

Step labels: (1) baseline vs expert review; (2) remove each dimension (F2, F2-fleet); (3) remove single
signals or factors (F1, F1-N); (4) minimum sufficient evidence (MSE). Added at the researcher's request:
(5) F3 assumed-normal to missing (F3a, F3b, F3-dim); (6) F4 value shift (F4a, F4b, F4-dim); (7) the
unknown-rule swap.

| Model | 1 | 2 | 3 | 4 MSE | 5 F3 | 6 F4 | 7 swap |
|---|---|---|---|---|---|---|---|
| v3 | done | done | done | v3 Arm 1 only (16 cards) -> generalise | done | done | done |
| NHIMG-based | done | done (F2-N) | done (F1-N) | **add** (factor level) | done (F3-N reverse) | done (F4-N) | done |
| weighted-average (B2) | done | done | done | **add** | done | done | not applied (ruling A3) |
| v2 | **add** | **add** | **add** | **add** | **add** | **add** | structurally not applicable |
| B1 privilege-only | done | **add** | **add** | **add** | **add** | **add** | structurally not applicable |
| B3 worst-case | done | **add** | **add** | **add** | **add** | **add** | structural no-op |

"done" means built and run as verification; nothing about whether it is accepted is implied.

## 2. The v2 model as built (facts from the code) [evidence-backed]

Source: `engine/RiskCalculatorV2.java`, `engine/DecisionEngineV2.java`,
`engine/EvidenceCompletenessEngine.java`, `service/AssessmentServiceV2.java`.

- Eight inputs on 0-100: A authentication, B behaviour, M misconfiguration (Threat); P privilege,
  S sensitive access, O observed exposure (Exposure); R resource criticality, As asset sensitivity (Impact).
- Threat = 0.25A + 0.50B + 0.25M; Exposure = 0.25P + 0.375S + 0.375O; Impact = 0.70R + 0.30As;
  Risk = 0.40T + 0.35E + 0.25I. Global weights: A 0.10, B 0.20, M 0.10, P 0.0875, S 0.13125, O 0.13125,
  R 0.175, As 0.075 (sum 1).
- A missing input is `null` with quality MISSING. Weights are never redistributed. riskMin = sum of
  known contributions; riskMax = riskMin + 100 x (weight of missing inputs). Results are rounded to two
  decimals before categorising.
- Categories: CRITICAL >= 80, HIGH >= 60, INVESTIGATE >= 40, MONITOR_REMEDIATE >= 20, LOW < 20.
- Decision: confidence < 75 -> "Investigate – Low Confidence" (category LOW_CONFIDENCE); otherwise, if the
  two bounds fall in different categories -> "Investigate – Risk Uncertain" (RISK_UNCERTAIN); otherwise the
  category label. The priority category is always the upper-bound category.
- Confidence (native) = mean of input quality weights x 100 (COMPLETE 1, PARTIAL 0.5, MISSING 0).
- **Inconsistency in the code comments:** `model/Evidence.java` groups privilege under Threat and
  misconfiguration under Exposure; `RiskCalculatorV2` puts P in Exposure and M in Threat. The calculator
  governs the arithmetic. Overall risk uses global weights, so overall risk is unaffected; only the
  construct sub-scores depend on it (Q59).
- **Rounding cannot change a category on 25-point inputs.** With inputs on multiples of 25, risk x 3200
  is a multiple of 500, and every cut-point x 3200 is also a multiple of 500. A risk is therefore either
  exactly on a cut-point or at least 0.156 away from it, so two-decimal rounding never moves a category.
- v2 has no likelihood x impact matrix, no damage floor, no R11 and no "assumed normal" concept.
- v2 has **no written specification** in `docs/`. This file is its first written contract (Q59).

## 3. v2 crosswalk (P-051)

The study needs v2 to read the same 17 v3 signals and provenance codes as v3, the weighted-average model,
B1 and B3, so that the perturbation families and MSE act on the same cells.

### 3.1 Alternatives

| Point | X1 (recommended) | X2 (sensitivity) | X3 (not recommended) |
|---|---|---|---|
| A authentication | D1.1, D1.2, D1.3 | D1.1 | as X1 |
| B behaviour | D3.1, D3.2, D3.3 | same | same |
| M misconfiguration | D2.1, D2.2, D2.3, D4.3 | D1.2, D1.3, D2.1, D2.2, D2.3 | as X1 |
| P privilege | D4.1 | D4.1, D4.3 | as X1 |
| S sensitive access | D4.2 | D4.2 | as X1 |
| O observed exposure | D5.1, D5.2, D5.3 | same | same |
| R resource criticality | D6.1 | same | same |
| As asset sensitivity | D6.2 | same | same |
| Combining signals within one input | MAX | MAX | arithmetic mean |

Reasons:
- **X1** keeps whole v3 dimensions together where it can (D1 -> A, D3 -> B, D5 -> O). It puts D4.3 in
  Threat (M), which matches v3's use of D4.3 on the likelihood side (R6) and its reading as a
  configuration fault (OWASP NHI5) [opinion on the fit; the v3 role is evidence-backed, SPEC section 2].
- **X2** follows how v2's own historical cards were coded (`experiment/BaselineScenarios.java`, a
  different 20-card set) [evidence-backed for the coding]:
  - rotation, dormancy, unknown owner and a shared, long-lived credential raised M (S05, S06, S07, S12);
  - weak authentication raised A (S11);
  - "access without justified need" raised P and S, not M (S10).
- **X3** (mean within an input) lets several clean signals dilute one bad one inside an input. That
  makes v2 a near-duplicate of the weighted-average model's compensation [opinion]. MAX matches how a
  rater would score one input from several facts [opinion] and how v3 and NHIMG combine within a unit.
- Each signal goes to exactly one input under X1 and X2 (a partition), so no signal is counted twice.
  A double-mapped alternative (for example S <- MAX(D4.1, D4.2)) is rejected because it double counts.
- Weight that each v3 dimension receives under X1 (fact from the weights): D1 0.10; D2 up to 0.10 (shared
  with D4.3 in M); D3 0.20; D4 0.21875 plus D4.3's share of M; D5 0.13125; D6 0.25.

**Recommendation:** X1 primary; X2 as the only pre-declared sensitivity run (appendix); X3 not run.

### 3.2 Provenance codes to v2 bounds

Each input gets a low and a high value: the MAX over its applicable member signals of the members' low
and high values. The member values come from SPEC_v3 section 4 step 1:

| v3 code | Member low | Member high | Note |
|---|---|---|---|
| S, S0 | value | value | |
| A | 0 | 0 | Same convention as v3 and the weighted-average model (researcher ruling 2026-11-13: A stays 0). Unknown only in F3 |
| M | 0 | 100 | |
| R [lo, hi] | lo | hi | Stated floor kept (R15) |
| NA | excluded | excluded | If every member is NA, the input is a known 0 (COMPLETE). On S01-S30 no input is all-NA under X1 or X2 in either arm (fact from the data) |

- R11 is not applied (a v3 rule), as for B1 and the weighted-average model.
- No v3 cap on D4.3 and no activity escalation (v3 rules).
- **Bound evaluation (recommended, I1):** call the unchanged `RiskCalculatorV2.calculate` twice, once
  with every input at its low value and once at its high value, all quality COMPLETE. riskLow = the
  first riskScore, riskHigh = the second. v2 is linear with fixed weights, so this gives the exact bounds.
  - **Property:** when every input is either a point or exactly [0, 100], I1 equals the native call
    (null for each [0, 100] input) on riskMin and riskMax (test V2-11).
  - **Alternative I2 (not recommended):** native nulls only. Any input with 0 < low or high < 100 and
    low < high (an R code, or a mix of known and missing members) would have to become null, which
    throws away a stated floor. Test V2-7 shows a case where I2 opens a gap that I1 does not.
- Levels: lowLevel = category(riskLow), highLevel = category(riskHigh), with LOW 0, MONITOR_REMEDIATE 1,
  INVESTIGATE 2, HIGH 3, CRITICAL 4. v2's INVESTIGATE **category** is a risk band (40 to under 60), the
  counterpart of level 2 (Moderate); it is not the evidence-gap decision.
- Evidence gap = lowLevel != highLevel.
- Rank key: highLevel, lowLevel, riskHigh, riskLow (all descending), then id ascending. This mirrors the
  weighted-average model (Q43 reading).
- Worst-case view of v2 (generalised B3 view, `baselines.md`): decision from highLevel, no gap.
- Arms: v2 runs on Arm 1 and Arm 2 (they differ through D4.3). Arm 2 is primary.

### 3.3 v3 dimension of each v2 input (for v2-native detail only)

A -> D1; B -> D3; M -> D2 (and D4 for D4.3); P -> D4; S -> D4; O -> D5; R -> D6; As -> D6.

## 4. v2 decision policy and the confidence input (P-052)

| Option | Decision | Confidence |
|---|---|---|
| **D-a (recommended primary)** | Shared policy (`RangeDecision.decide(lowLevel, highLevel)`): SPEC_v3 section 5 with R9. `DecisionEngineV2` is not called | Not used |
| D-b (not run) | `DecisionEngineV2` with confidence fixed at 100 | Bypassed |
| **D-c (pre-declared secondary, "v2 native")** | `DecisionEngineV2`, bounds from I1, mapped to the 5-level scale (below) | Native: `EvidenceCompletenessEngine` formula on per-input qualities (below) |

Reasons: every other model uses the shared policy, "so that differences come from the scoring, not from
the policy" (`baselines.md`). D-c shows how much v2's own decision rules change the picture [opinion].
D-b differs from D-a only on gap rows with lowLevel >= 3 (D-a gives HIGH or CRITICAL; D-b gives
INVESTIGATE) [evidence-backed from the two rules], and D-c covers that difference, so D-b adds nothing.

**Mapping for D-c (map on `decisionCategory`, not on the display string, which contains an en dash):**

| decisionCategory | 5-level decision | evidenceGap |
|---|---|---|
| CRITICAL | CRITICAL | false |
| HIGH | HIGH | false |
| INVESTIGATE | INVESTIGATE | false |
| MONITOR_REMEDIATE | MONITOR_REMEDIATE | false |
| LOW | LOW | false |
| RISK_UNCERTAIN | INVESTIGATE | true |
| LOW_CONFIDENCE | INVESTIGATE | true (plus flag `lowConfidence = true`) |

**Per-input quality for D-c:** COMPLETE if input low = high (A and all-NA count as known);
MISSING if every applicable member is M; PARTIAL otherwise (an R member, or a mix of known and M members).
Confidence = (sum of quality weights / 8) x 100.

Fact: with three or more MISSING inputs the range is at least 26.25 points wide, so it always crosses a
cut-point and D-c gives INVESTIGATE with a gap under either rule. With no PARTIAL input, two MISSING inputs
give confidence exactly 75, which is not below 75. The low-confidence rule can therefore change a mapped
decision only on cards with fewer than three MISSING inputs and at least one PARTIAL input
[evidence-backed by the arithmetic].

## 5. Stress tests for B1, B3 and v2, and the no-op rule (P-053)

### 5.1 What is run

B1, B3 (primary variant only; B3-A waits for Q11) and v2 (X1, D-a) go through
`PerturbationProtocol.signalModel` unchanged, on both arms, all 30 cards. That one call already produces
every signal-model family: F1, F2, F2-fleet, F3a, F3b, F3-dim, F4a, F4b, F4-dim. v2 X2 and v2 D-c are run
through the same call as appendix rows.

### 5.2 Applicability table (stated before any output) [evidence-backed from the definitions]

Status codes:
- **T** tested;
- **NO** structural no-op (the operation changes no input that the model reads);
- **NA** structurally not applicable (the operation or outcome is not defined for the model);
- **DG** degenerate (defined, but identical by construction to another test).

| Family | B1 privilege-only | B3 worst-case | v2 |
|---|---|---|---|
| F1 one signal to M | T for D4.1-D4.3; NO for the other 14 | T. Only the high vector is read, so the level can rise; it can fall only through R11 (test B3-2) | T |
| F2 / F2-fleet | T for D4; NO for D1, D2, D3, D5, D6 | T, same note | T |
| F3a / F3b / F3-dim (A to M) | T for A cells in D4; NO elsewhere; F3b counts as T only if the card has an A cell in D4 | T (A to M raises the high vector to 100) | T |
| F4a degraded [v-25, v+25] | T for D4 cells; NO elsewhere | **DG**: B3 reads only v+25, so F4a equals F4b +25 | T |
| F4b +25 / -25 (separately) | T for D4 cells; NO elsewhere | T | T |
| F4-dim | T for D4; NO elsewhere | T | T |
| Gap outcomes (opened or closed), range width | T | **NA** (no gap, width always 0) | T |
| Unknown-rule swap | **NA** (no likelihood) | **NO** (the v3 swap raises only the low vector; R11 reads the unraised level, ruling A2; the high vector is unchanged) | **NA** (no likelihood level). An analogue (for example a floor on Threat inputs) would be a new v2 rule; not proposed |

Already recorded: the weighted-average model is unchanged in the swap by ruling A3, so its status is
"not applied (ruling A3)", not "robust".

### 5.3 How no-ops are reported (so they are never counted as "robust")

- Every row and summary carries a status column (T, NO, NA, DG). The implementer computes NO **from the
  model's input set**, not from the output: a row is NO when every perturbed cell lies outside the cells
  the model reads (B1: outside D4.1-D4.3), never because the output did not change.
- **Rates use T rows only.** NO, NA and DG rows are excluded from numerators and denominators and are
  listed in a separate "structural" table with their counts.
- **Wording rule:** "robust" or "unchanged under X" may be used only for a unit with at least one T
  exposure. NO cells are reported as "not read by the model". NA cells are reported as "not defined for
  the model". DG cells point to the test they duplicate.
- B1 and B3 stay outside the generic-pattern rule (`baselines.md`, P-019), so these rows are baseline
  comparators only. v2 enters the generic-pattern rule only if the researcher says so (Q57); I recommend
  it does not, because the rule was fixed for three named models before v2 was added [opinion].

### 5.4 Structural expectations stated in advance [evidence-backed from the definitions]

- B1 can change only through D4. Setting the D4 cell that holds the maximum to M can **lower** the
  decision, for example CRITICAL to INVESTIGATE (test B1-3).
- B3 moves upward under any missing operation, except where removing evidence switches R11 off (test B3-2).
- v2 is linear: an input adds 100 x its weight to the range width when it becomes fully unknown. The
  categories are 20 points wide, so making B (weight 0.20) fully unknown always opens a gap, unless the
  low end is already 80 or more.
- In v2, MAX inside an input can **hide** a missing member: if another member is already at 100, setting a
  member to M changes nothing (fact from MAX).

## 6. Minimum sufficient evidence, generalised (P-054, P-055)

### 6.1 Definition (all models)

For a card c, model m and arm a, a **kept set** K is a set of selectable units. Every selectable unit
outside K becomes unknown (signals: M; NHIMG factors and impact parts: U). The model is evaluated on the
result. K is **sufficient** under a target if:
- **priority floor:** the low level is at least the baseline level;
- **exact category:** the low level and the high level both equal the baseline level (no gap, so the
  decision under the shared policy is also unchanged).

The **MSE size** is the smallest |K| with at least one sufficient K. Search is exhaustive by size, from 0
upwards, and **all** sufficient sets of the minimum size are kept. Supersets of a sufficient set are not
assumed to be sufficient: R11 (v3, B3) and the NHIMG unknown low point 3 break that property.

The baseline is the model's own full-evidence output on the original vector (A as coded). It is never a
label or an expert rating.

### 6.2 Eligible cards

- **Primary:** per model and arm, the cards whose baseline has low = high (no gap). This is the existing
  v3 rule (V3MseAnalysis), applied to each model's own baseline.
- Consequence (fact): the eligible sets differ by model. The MSE comparison is therefore
  descriptive only, and every table states the eligible count per model.
- **Not proposed:** an all-30 "range-preserving" target (low and high both unchanged). It would remove the
  eligibility difference but adds a third target after results were seen [opinion]; listed as Q56.

### 6.3 Selectable units per model

| Model | Unit | Selectable (evidence only) | Assumption inclusive adds | Dropped unit becomes |
|---|---|---|---|---|
| v3, weighted-average, v2, B1, B3 | the 17 signals | S, S0, R | A | M |
| NHIMG-based | E, G, O, U factors; impact parts: privilege block (Ctrl, W, R together), C, S | coded: integer, p, range | (no A code exists) | U |

Common rules:
- M and NA cells are never selectable and stay as they are.
- **Evidence only:** A cells become M (not selectable). **Assumption inclusive:** A cells are selectable.
- A kept R or p unit keeps its range: ranges count as evidence.
- **NHIMG:** evidence only and assumption inclusive are identical by construction. It is run once and
  reported under both labels with the note "no assumed-normal code".
- **NHIMG override flags:** follow the Q38 ruling, so that perturbation and MSE use the same reading.
  - Recommended reading [opinion]: when a flag's premise unit is dropped, the flag becomes unknown (off in
    the low vector, on in the high vector). Premises: LEAK, the exposure factor; DORM-ADM, the usage
    factor or the privilege block.
  - Until Q38 is ruled, run with flags held fixed (the current reading) and mark the affected rows.
- **v2 is searched on the 17 signals** (through X1), like the other signal models. A v2-native search
  over its 8 inputs is optional detail only (not recommended for the main tables).
- Arms: Arm 2 is primary for the cross-model tables. **v3 Arm 1 must reproduce the existing 16-card
  V3MseAnalysis output exactly** (regression).

### 6.4 Known structural effects, stated before running [evidence-backed from the definitions]

- **B3, priority floor:** dropping evidence can only raise B3 (apart from R11), so the size is 0 or near 0
  by construction. Reported, not compared.
- **B1:** every minimum set lies inside D4.1-D4.3. Non-D4 signals cannot be essential.
- **Priority floor at baseline level 0:** the size is 0 for every model (the empty set is sufficient).
- **NHIMG primary:** dropping a factor coded 1 or 2 raises its low value to 3. A low-coded factor can
  therefore look unnecessary because its absence helps the floor (critique 3.1, Q47; test N-MSE-1). A
  companion run under N-S2 (U low 0) is pre-declared, and both are reported side by side. The primary
  stays the model's own rule (R-5).

### 6.5 Ties and ranges

- **Ties:** all minimum sets of the same size are kept. No tie-break chooses one; the lexical order is
  used for display only.
- **Essential (unit):** in every minimum set. **Appears (unit):** in at least one minimum set.
- **Dimension level:**
  - a dimension is essential if every minimum set contains at least one of its cells;
  - it appears if at least one minimum set contains one of its cells.
  - A dimension can be essential while none of its signals is (test MSE-AGG-2).
- **Ranges:** sufficiency is judged on the levels of both vectors, as in section 6.1.
- **No sufficient set** (possible in evidence-only runs, where A becomes M): reported as "not achievable".
  The card is excluded from the rate denominators and counted.

### 6.6 Comparison metric (P-055)

Raw MSE sizes are **not** compared across models: they depend on how many units a model has and how it
aggregates. The comparison is which unit contributes most, normalised for how often that unit is
evidenced (per-exposure rates, as P-013 asks for signal influence).

For model m, arm a, target t, evidence rule r, and unit u (signal, dimension or NHIMG factor/part):
- N_u = number of eligible, achievable, **non-trivial** cards (size >= 1) on which u is selectable;
- **essential rate** = (cards where u is essential) / N_u (primary);
- **appearance rate** = (cards where u appears) / N_u (secondary);
- trivial cards (size 0) and not-achievable cards are counted and listed, never in N_u.

Reporting:
- one table per model with N_u beside every rate;
- a scenario-cluster bootstrap interval (B = 10,000) only where N_u >= 8 (the frozen small-group rule of
  Q33, applied by analogy [opinion]); otherwise counts only.
- **Cross-model statement:** the ordering of the six dimensions by essential rate in each signal model,
  and the NHIMG factor ordering beside it, named through the deciding-part linkage (plan 11.2a) only.
  - It is descriptive only. No "generic" label: MSE is not one of G1-G6, and adding a G7 after results
    were seen would be post hoc.
  - It uses none of the three deferred numbers.
- A normalised size (size / number of selectable units) may be shown within a model only, never ranked
  across models.

## 7. v3-only deep runs: generalise or replace? (P-056)

The v3 deep runs are: the Report 5 protocol on the 16 single-level Arm 1 cards (77 missing / 77 degraded /
134 incorrect), the dimension removal (`V3DimensionRemoval`, evidenced cells only, same 16 cards) and MSE.

**Recommendation [opinion]:**
- **Keep them as v3 verification targets only.** They reproduce the reference contract and must keep
  matching it.
- **Do not generalise them to the other models.** For cross-model claims use the common protocol on all
  30 cards. Reasons:
  - their eligibility rule (single-level in Arm 1) is model-specific; conditioning on it biases
    comparisons (plan 11.2, already accepted);
  - `V3DimensionRemoval` removes only evidenced cells, whereas F2 removes all applicable cells, so the two
    measure different things;
  - generalising would double the number of cross-model tables and forking paths after results were seen.
- **"Resolved subset" view:** for each model, the common-protocol rows can be filtered to that model's
  own single-level cards and reported descriptively (plan 11.2 already says so). That needs no new run.
  For v3 Arm 1, the F1, F4a and F4b rows filtered this way are the cells the contract counts (STATE,
  Implementation 2026-11-11).
- **MSE is the exception:** it has no common-protocol counterpart, so it is generalised as in section 6.

## 8. Implementation request (for the java-implementer, after acceptance)

Constraints: no change to `model3`, `engine`, `model`, `service` or the reference pack. New code goes in
`com.nhi.experiment.threemodel` (or a sibling package). Each run goes to a new dated folder under
`results/` with configuration, code hashes and input hashes. Nothing is committed without the researcher.

1. **`V2CrosswalkModel`**: `Map<V3Signal, SignalCell> -> ModelOutcome` plus detail fields:
   - per-input low and high values;
   - riskLow and riskHigh (from two calls to the unchanged `RiskCalculatorV2`);
   - lowCategory and highCategory;
   - for D-c: confidence, decisionCategory and lowConfidence.

   Config: `crosswalk = X1 | X2`, `policy = SHARED | NATIVE`; label both in `describe()`.
2. **Baseline (step 1):** v2 (X1/D-a primary; X2 and D-c appendix) on S01-S30, both arms, in the runner's
   baseline CSV and distribution table. Add v2 to the expert-agreement script with the **same** rules as
   the existing run. If P-050 is accepted, use its rules for all six models, including both readings of
   expert ranges. Label the output as in section 0 item 4.
3. **Perturbation (steps 2, 3, 5, 6):** add `signalModel` calls for v2, B1 and B3 (primary variant),
   both arms. Add the status column T/NO/NA/DG (section 5.2) to rows and summaries for **every** model.
   For v3, the weighted-average model and NHIMG, the existing no-op pairs (Q42a) get NO.
4. **Swap (step 7):** no new run. Add rows to the swap report stating the B1/v2 NA and B3 NO statuses and
   the B2 "not applied (A3)" status.
5. **Generalised MSE (step 4):** a model-agnostic `MseAnalysis` taking:
   - a model function;
   - a unit list with a "drop" operation;
   - the two targets and the two evidence rules.

   Outputs per model, arm, target and rule:
   - eligible ids; trivial ids; not-achievable ids;
   - minimum size; all minimum sets;
   - essential and appearing units at signal and dimension level;
   - the rate table (section 6.6).

   Adapters: the 17 signals (v3, weighted-average, v2, B1, B3); NHIMG factors and parts (primary, and
   N-S2 as companion). The flag reading follows Q38.
6. **Regression:** with the new code present and switches at default, every existing run folder
   reproduces byte for byte; v3 Arm 1 MSE through the new engine equals `V3MseAnalysis` on all 16 cards
   and four definitions.
7. **Second implementation:** a Python cross-check of v2 and the MSE engine. If possible, the
   independent critic recomputes a sample (Q48 precedent).

## 9. Test cases with hand-computed expected values

All signals not listed are S0 (0). "M" = Missing. Expected values were computed by hand and re-checked with
exact fractions (v2) and with the unchanged Python reference (v3/B3). v2 tests use X1 and D-a unless stated.

### 9.1 v2 crosswalk

| # | Input | riskLow / riskHigh | Levels | Decision (D-a) |
|---|---|---|---|---|
| V2-1 | all S0 | 0 / 0 | 0 / 0 | LOW |
| V2-2 | all 17 at S 100 | 100 / 100 | 4 / 4 | CRITICAL |
| V2-3 | D3.2 = 100 | 20 / 20 | 1 / 1 (cut-point inclusive) | MONITOR_REMEDIATE |
| V2-4 | D6.1 = 100, D6.2 = 100 | 25 / 25 | 1 / 1 | MONITOR_REMEDIATE |
| V2-5 | D1.1 = M | 0 / 10 | 0 / 0 | LOW, no gap (a missing input need not open a gap) |
| V2-6 | D3.1 = M | 0 / 20 | 0 / 1 | INVESTIGATE, gap |
| V2-7 | D3.2 = 75, D6.1 = 25, D4.3 = R [25, 100] | 21.875 / 29.375 | 1 / 1 | MONITOR_REMEDIATE, no gap. **Under I2** (D4.3 as null): 19.375 / 29.375, levels 0 / 1, INVESTIGATE with a gap |
| V2-8 | D1.1 = 50, D1.2 = M | 5 / 10 (A input [50, 100]) | 0 / 0 | LOW. Under X2: 5 / 15 |
| V2-9 | D3.1, D3.2, D3.3 = NA | 0 / 0 (B = known 0) | 0 / 0 | LOW |
| V2-10 | D1.1 = D2.1 = D3.1 = 100 | 40 / 40 | 2 / 2 (inclusive) | INVESTIGATE, no gap |
| V2-11 | all 100 except D3.1-D3.3 = 0 | 80 / 80 | 4 / 4 | CRITICAL |
| V2-12 | D4.1, D4.2, D5.x, D6.x = 100; rest 0 | 60 / 60 | 3 / 3 | HIGH |
| V2-13 | all 100 except D6.2 = 0 and D3.1-D3.3 = M | 72.5 / 92.5 | 3 / 4 | D-a: HIGH, gap. D-c: confidence 87.5, RISK_UNCERTAIN -> INVESTIGATE, gap |
| V2-14 | D1.1 = M, D2.1 = M, D5.1 = M | 0 / 33.125 | 0 / 1 | D-a: INVESTIGATE, gap. D-c: confidence 62.5, LOW_CONFIDENCE -> INVESTIGATE, gap, lowConfidence true |
| V2-15 (property) | random vectors where each input is a point or exactly [0, 100] | I1 = native `calculate` riskMin/riskMax | | |
| V2-16 (property) | random vectors on 25-point values | category(two-decimal rounding) = category(exact fraction) | | |

### 9.2 B1 and B3 under the stress tests

| # | Input | Operation | Expected |
|---|---|---|---|
| B1-1 (property) | every S01-S30 card, both arms | F1 or F2 on any non-D4 unit | output identical, status NO (assigned from the input set) |
| B1-2 | D4.1 = 50, D4.2 = 25, D4.3 = 0 | baseline | level 2/2, INVESTIGATE, no gap |
| B1-2a | same | F1 D4.1 | low 1 (D4.2 = 25), high 4, gap, INVESTIGATE (decision unchanged; low and high changed) |
| B1-2b | same | F2 D4 | 0 / 4, gap, INVESTIGATE |
| B1-3 | D4.1 = 100 | F1 D4.1 | baseline 4/4 CRITICAL -> 0/4, INVESTIGATE (decision down) |
| B3-1 | D4.1 = 50, D6.1 = 50 | baseline; F1 D1.1 | v3 risk Low/Low, B3 = 1 MONITOR_REMEDIATE; after F1 the high vector likelihood is Very high, impact Moderate, B3 = 3 HIGH (up). v3: Low-High, INVESTIGATE, gap |
| B3-2 | D1.1 = 75, D6.1 = 100, D4.1 = A, D4.2 = A | baseline | R11 fires (low likelihood High). v3 low risk 3, high risk 4; B3 = 4 CRITICAL |
| B3-2a | same | F1 D1.1 | low likelihood 0, so R11 off. High vector likelihood 4, impact 2, B3 = 3 HIGH (**down, through R11 only**); v3 low risk 1, high 3 |
| B3-3 (property) | any card | F4a vs F4b +25 | B3 outputs identical (status DG) |
| B3-4 (property) | any card | swap on vs off | B3 identical (status NO) |

### 9.3 MSE

| # | Model, card | Target | Expected |
|---|---|---|---|
| MSE-V2-1 | v2, D3.1 = 100 (risk 20, level 1) | exact, evidence only | size 10; **two** minimum sets: {D1.1, D1.2, D1.3, D3.1, D4.1, D4.2, D5.1, D5.2, D5.3, D6.1} and {D1.1, D1.2, D1.3, D3.1, D4.2, D5.1, D5.2, D5.3, D6.1, D6.2}. Dropped inputs M with P (high 38.75) or M with As (high 37.5). Essential: D1.x, D3.1, D4.2, D5.x, D6.1; appearing also D4.1, D6.2 |
| MSE-V2-2 | same | priority floor | size 1, single set {D3.1} |
| MSE-B1-1 | B1, D4.1 = 50, D4.2 = 25 | exact | size 3, {D4.1, D4.2, D4.3} |
| MSE-B1-2 | same | priority floor | size 1, {D4.1} |
| MSE-B3-1 (property) | B3, any card without R11 | priority floor | size 0 |
| MSE-0 (property) | any model, baseline level 0 | priority floor | size 0, card counted as trivial, excluded from N_u |
| N-MSE-1 | NHIMG primary: Ctrl yes, W 7, R 3, C 9, S 3 (impact 9); E 7, G 8, O 8, U 2; no flags (baseline L 6.25 High, Critical) | exact | size 5, single set {privilege block, C, E, G, O}. S is unnecessary (the control channel decides), and **U is unnecessary because dropping it raises its low from 2 to 3** (likelihood low sum 26) |
| N-MSE-1b | same card under N-S2 | exact | size 6, {privilege block, C, E, G, O, U} (dropping U gives sum 23 < 24) |
| N-MSE-2 | same card | drop C only | impact low = MAX(MIN(9,1), MIN(7,1), MIN(3,3)) = 3, Medium band -> level 3: not sufficient |
| MSE-AGG-1 | synthetic results: cards c1, c2, c3 (D1 selectable in all; essential in c1; appears in c1, c2); D6 selectable in c1 only and essential there; c4 with size 0 | rates | D1 essential 1/3, appearance 2/3; D6 essential 1/1; c4 listed as trivial, not in any N_u |
| MSE-AGG-2 | minimum sets {D1.1, D6.1} and {D1.2, D6.1} | dimension rule | D6.1 essential; D1.1 and D1.2 appear but are not essential; dimension D1 **essential** |
| MSE-REG | v3 Arm 1, all four definitions | regression | identical to `V3MseAnalysis` (sizes, sets, essential, appearing) on the 16 cards |

## 10. Decisions for the researcher (summary; details in `DECISIONS.md`)

- P-051: v2 crosswalk X1, MAX within inputs, interval bounds I1; X2 as the only sensitivity.
- P-052: v2 decision on the shared policy (D-a) as primary; native v2 policy with computed confidence
  (D-c) as secondary.
- P-053: B1, B3 and v2 through every signal-model family; status column T/NO/NA/DG; rates on T rows only.
- P-054: generalised MSE definition (section 6.1 to 6.5).
- P-055: MSE comparison by essential and appearance rates per evidenced exposure; descriptive only.
- P-056: v3-only deep runs kept as verification targets, not generalised; cross-model claims from the
  common protocol.
- P-057: register the whole programme as a dated post-hoc amendment (A2) with the section 0 labels.
