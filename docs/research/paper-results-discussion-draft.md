# Results and discussion (draft for the practicum report)

_Drafted 2026-11-14 by research-modeler. Writing only: no data, code, result, decision status or question was changed,
and no model was run. Every figure comes from a saved `results/` folder, from the critic's verified re-run
(`docs/critique/2026-11-14-critique-coding-rule-v2-rerun.md`), or from my own read-only recount of saved row files
(stated where used; scripts in the session scratch area, outside the repository). The structure and terms follow
`paper-methods-draft.md`; the model names follow the researcher's naming instruction of 2026-11-14 (name map below).
"Notes for the researcher" at the end are working notes, to be removed before submission._

**Standing of every result in this draft (read first).**
- **Exploratory throughout.** The inputs were recoded after results existed (methods 2.4), the Report 5 protocol was
  extended to six models after cross-model outputs existed (methods 4.5), and the researcher has been unblinded since
  2026-11-13 (methods 8). No deferred number (non-inferiority margin, reliability threshold, effect size e) is used.
- **Verification, not validation.** Every behaviour figure is verification of model behaviour on the synthetic
  development cards S01 to S30. Every expert figure is agreement with anchored, v3-aggregated responses (methods 5).
  Nothing in this draft is validation.
- **Development data only.** S01 to S30 were written, coded and labelled by the design team. No held-out data and no
  blinded expert ratings exist, so no evaluation claim is made.

**Tags.** **[evidence-backed]** = a count or rate in a saved result file, a recount of one, or a definition in the
specification. **[opinion]** = an interpretation or judgement by the study team.

**Model names used in this draft**¹
- **v3**: this study's model (SPEC_v3).
- **v2**: the project's earlier 18-signal maximum-severity model with a 5 x 5 matrix (the "Report 5 model"). It runs on
  its own 18-signal data, so it is a **reference column**, not a like-for-like comparison.
- **v1**: the project's earliest model, an additive weighted scorecard, run on the 17 signals through a crosswalk
  (primary crosswalk X1, shared decision policy).
- **Guide-based**: the model built on the NHI Mgmt Group scoring guide (practitioner content, AI-assisted), on its own
  card codes (first-pass AI codes, provisional).
- **Equal-weight average**: mean of the dimension means, equal weight per dimension (name to be confirmed by the
  researcher).
- **Privilege only** and **worst case**: baselines (methods 3.5 and 3.6).

¹ _Name map. Code, results folders and documents written before 2026-11-14 keep the old names:_

| Name in this paper | Name in code, results and older files |
|---|---|
| v1 | "v2", `models.v2`, `RiskCalculatorV2`, "v2 X1/D-a" |
| v2 | "Report 5 model", `models.report5`, "nhi5", "Arm 0" |
| v3 | v3 |
| Guide-based | "NHIMG-based", "nhimg-based", "guide-based" |
| Equal-weight average | "weighted average", "weighted-average", B2 |
| Privilege only | "privilege-only", B1 |
| Worst case | "worst-case", B3 |

_Caution: in every file dated before 2026-11-14, including `paper-methods-draft.md`, "v2" means the weighted
scorecard (v1 here)._

---

## 10. Results

### 10.1 Report 5 protocol on six models: evaluation table (Arm 1, all 30 cards)

**What the table shows.** The six measures of the Report 5 summary table (baseline resolution; missing, degraded and
incorrect evidence; minimum sufficient evidence for the priority floor and for the exact category), per model, on
Arm 1 (primary) and all 30 cards. Only tested rows enter the rates. v2 is a reference column on its own data and
policy.

**Why the point-baseline line comes first** [evidence-backed for the mechanism; the presentation is opinion]. On a card
where a model's baseline is already a range, removing or degrading one cell cannot narrow that range, so the row
counts as "category-sensitive" by construction. The informative rows are those whose baseline is a point (lowest
level = highest level). The point-baseline cards are, for each model, its own resolved cards.

**Recount.** The point-baseline split was first computed by the main session. I recomputed it from
`results/2026-11-14-v2-report5-protocol-all-models/java/output/report5_rows.csv` (tested rows only; a row is
"point-baseline" when its baseline low and high levels are equal). My recount reproduces every figure the main
session gave (degraded: v3 28/67, guide-based 2/13, v1 14/68, equal-weight average 7/77, privilege only 26/31) and
the critic's missing-evidence figures [evidence-backed].

**Table 10.1.** Report 5 protocol, Arm 1, all 30 cards. Cells are k/n; decision rows give (up, down). "pt" =
point-baseline rows; "all" = all tested rows. Exploratory; inputs recoded after results existed; verification of model
behaviour on S01 to S30, not validation.

| Measure | v3 | Guide-based | v1 | Equal-weight average | Privilege only | Worst case | v2 (reference, own data) |
|---|---|---|---|---|---|---|---|
| Point-baseline (resolved) cards | 13/30 | 3/30 | 14/30 | 16/30 | 20/30 | 30/30 (by definition) | 29/29 |
| **Missing, category-sensitive, pt** | **48/67** (13 cards) | **6/14** (3) | **42/68** (14) | **24/77** (16) | **28/31** (19) | not applicable | 94/130 |
| Missing, category-sensitive, all | 93/112 | 98/106 | 86/112 | 59/112 | 29/32 | not applicable | |
| Missing, decision changed, pt | 29/67 (9, 20) | 4/14 (0, 4) | 38/68 (38, 0) | 24/77 (24, 0) | 12/31 (7, 5) | 35/112 (35, 0) | 106/130 (9, 97), own policy |
| Missing, decision changed, all | 38/112 (9, 29) | 24/106 (3, 21) | 38/112 (38, 0) | 24/112 (24, 0) | 12/32 (7, 5) | 35/112 (35, 0) | |
| **Degraded, category-sensitive, pt** | **28/67** | **2/13** | **14/68** | **7/77** | **26/31** | not applicable | 51/130 |
| Degraded, category-sensitive, all | 73/112 | 98/109 | 58/112 | 42/112 | 27/32 | not applicable | |
| Degraded, decision changed, pt | 20/67 (3, 17) | 2/13 (0, 2) | 14/68 (14, 0) | 7/77 (7, 0) | 11/31 (6, 5) | see note c | 106/130 (9, 97), own policy |
| Degraded, decision changed, all | 26/112 (3, 23) | 12/109 (0, 12) | 14/112 (14, 0) | 7/112 (7, 0) | 11/32 (6, 5) | 0/3 (note c) | |
| Incorrect, category changed, pt | 26/116 | 2/21 | 9/119 | 7/132 | 35/57 | 29/197 | 51/235 |
| Incorrect, category changed, all | 45/197 | 31/167 | 21/197 | 20/197 | 37/59 | 29/197 | |
| of which under-reporting (false reassurance), all | 31/99 | 22/93 | 9/99 | 7/99 | 13/30 | 17/99 | 27/117 |
| of which over-reporting (unnecessary escalation), all | 14/98 | 9/74 | 12/98 | 13/98 | 24/29 | 12/98 | 24/118 |
| Incorrect, decision changed, all | 35/197 (9, 26) | 16/167 (4, 12) | 24/197 (18, 6) | 20/197 (3, 17) | 36/59 (24, 12) | 29/197 (12, 17) | 51/235 (24, 27) |
| MSE priority floor, evidence only: achievable | 13/13 | 3/3 | 14/14 | 16/16 | 20/20 | 30/30 (size 0) | 29/29 |
| MSE exact category, evidence only: achievable | 7/13 | 3/3 | 0/14 | 0/16 | 4/20 | 23/30 | 14/29 |

Notes [evidence-backed unless tagged]:
- a. Sources: `report5_tables.md` and `report5_rows.csv` (folder above); point-baseline lines are my recount. Arm 2 and
  the complete/gap split are in the same file. Card-cluster intervals (B = 10,000, seed 20261114) are in
  `report5_table_long.csv` for columns with at least 8 cards; guide-based has counts only.
- b. Rows not in rates: privilege only has 80 no-op rows per condition (cells it does not read) and 138 for incorrect;
  guide-based skips 51 wrong-value steps whose full 2-point step does not fit.
- c. Worst case: degraded rows are degenerate (identical to the +25 wrong-value row) except where the capability rule
  can act. Three such rows remain (all on S04). All three stay at the Critical ceiling, and on these inputs worst-case
  degraded equals the +25 row on every evidenced cell, so the "0/3" carries no information (critic item 5; Q125).
- d. MSE mean sizes are in the source file but are not compared across columns (methods 4.4).
- e. Columns differ in units and aggregation. The table supports no ranking of models [opinion, following the
  protocol's pre-stated rule].

**What the table shows** [evidence-backed]:
- On v3's 13 resolved cards, 48 of 67 single-cell removals widened the category envelope and 29 changed the decision;
  28 of 67 one-anchor degradations widened it and 20 changed the decision; 26 of 116 undetected wrong values changed
  the category. These are the same figures as v3's own-resolved Report 5 protocol run
  (`results/2026-11-14-v2-v3-detail/java/output/v3_run_summary.txt`).
- The all-card figures are much higher than the point-baseline figures for every model with many gap cards. For
  guide-based, 92 of its 98 sensitive missing rows have a range baseline; only 3 of its cards resolve.
- Privilege only reads three signals. On its 31 point-baseline rows, 28 removals and 26 degradations widened the
  envelope, and 35 of 57 wrong values changed the category.

**Reading** [opinion]. The table describes how close each model's resolved outputs sit to a category boundary under a
one-anchor change on these cards. It does not show that one model handles imperfect evidence better than another:
the units, resolved card sets and aggregation differ by column, and a model that resolves few cards has few
informative rows.

### 10.2 Per-signal findings for v3 (Arm 1, own resolved cards)

**Table 10.2.** v3 decision changes per signal across the missing, degraded and incorrect tests on its 13 resolved
Arm 1 cards (`v3_influence_signals.csv`). "Cards" = eligible cards on which the signal is evidenced (and therefore
tested). Rate = decision changes / tests. No intervals: most signals are tested on very few cards.

| Signal | Cards | Missing | Degraded | Incorrect | Total | Rate per test |
|---|---|---|---|---|---|---|
| D6.1 target criticality | 13 | 7/13 | 6/13 | 8/22 | 21/48 | 0.44 |
| D4.1 permission depth | 11 | 5/11 | 5/11 | 5/22 | 15/44 | 0.34 |
| D6.2 asset consequence | 13 | 4/13 | 2/13 | 4/24 | 10/50 | 0.20 |
| D4.3 least-privilege gap | 5 | 4/5 | 3/5 | 3/9 | 10/19 | 0.53 |
| D5.2 credential leakage | 3 | 1/3 | 1/3 | 2/6 | 4/12 | 0.33 |
| D5.1 network exposure | 2 | 1/2 | 1/2 | 2/4 | 4/8 | 0.50 |
| D3.2 sequence and tool use | 2 | 1/2 | 1/2 | 1/4 | 3/8 | 0.38 |
| D4.2 boundary crossing | 4 | 1/4 | 1/4 | 1/7 | 3/15 | 0.20 |
| D2.1 workload association | 3 | 2/3 | 0/3 | 0/4 | 2/10 | 0.20 |
| D2.3 dormancy | 1 | 1/1 | 0/1 | 0/1 | 1/3 | 0.33 |
| D1.1 mechanism strength | 5 | 1/5 | 0/5 | 0/6 | 1/16 | 0.06 |
| D1.3 sharing and reuse | 1 | 1/1 | 0/1 | 0/1 | 1/3 | 0.33 |
| D1.2, D2.2, D3.1, D5.3 | 1 each | 0 | 0 | 0 | 0 (3 or 4 tests each) | 0 |
| D3.3 network location | 0 | not tested | | | | |

Totals: 75 decision changes in 250 tests (29 + 20 + 26 changes; 67 + 67 + 116 tests) [evidence-backed; the totals
reconcile with the run summary].

**Findings** [evidence-backed]:
- By raw count, the consequence signals (D6.1, D6.2) and permission depth (D4.1) lead. Together, the consequence
  dimension accounts for 31 of the 75 changes from 98 of the 250 tests (0.32 per test). The capability-and-gap
  dimension accounts for 28 changes from 78 tests (0.36 per test).
- Per test, the consequence dimension is not ahead of capability. The highest per-test rates belong to signals tested
  on 2 to 5 cards (D4.3 0.53 on 5 cards; D5.1 0.50 on 2 cards).
- Under whole-dimension removal on the same 13 cards, removing consequence opened a range on 13 of 13 and changed the
  decision on 12; removing capability changed it on 8 of 12 (`v3_run_summary.txt`, step 2).

**Selection caveat** [evidence-backed for the mechanism]. The eligible cards are v3's no-gap cards. A signal whose
absence always opens a gap can only appear on cards where it is evidenced, so the consequence signals are evidenced on
every eligible card, and their counts grow with exposure. Signals rarely evidenced on these cards (credential, lifecycle
and behaviour signals) are tested 1 to 5 times; their rates are not estimable in any useful sense. The ranking in the
run summary ("most influential signals: D6.1 (21), D4.1 (15) ...") is a count ranking and carries this exposure
effect [opinion on the reading].

**Consequence is influential partly by design** [evidence-backed for the rules, SPEC_v3 section 3]. In v3, impact is
bounded by consequence (impact = min(ceil((capability + consequence) / 2), consequence)), and the damage floor sets risk
to at least high when impact is high or above. A one-anchor change in a consequence signal therefore moves impact
directly, and through the floor it can move the decision. The finding that consequence evidence matters most on these
cards partly restates these rules; it is not an independent discovery about NHI risk [opinion]. v2's run on its own
data also ranks D6.1 first (25 of 29 single removals category-sensitive;
`experiment-results/nhi5-java-run/nhi5_run_summary.txt`). v2 and v3 share the design team and an impact-maximum
design, so this agreement is not corroboration [opinion].

**Not allowed from these data** [opinion, following P-058 and methods 4.5]: no statement that one dimension is "the
most contributing" across models. On the common 27-card set (Arm 2, dimension removal), v3's changes run mostly down
(consequence 17/27, 16 down; capability 12/27, 11 down), while the equal-weight average and v1 run only up
(`graph_e_dimension_removal_by_direction.csv`). No policy-free outcome is shown for this comparison.

### 10.3 Direction of failure by model

**Decision moves under the Report 5 protocol** (Arm 1, all cards; recount of `report5_rows.csv` by baseline and
perturbed decision) [evidence-backed]:

| Model | Missing (up, down) | Main transitions | Incorrect (up, down) |
|---|---|---|---|
| v3 | 9, 29 | HIGH to INVESTIGATE 18; CRITICAL to HIGH 9; MONITOR to INVESTIGATE 9; CRITICAL to INVESTIGATE 2 | 9, 26 |
| Guide-based | 3, 21 | HIGH to INVESTIGATE 19; INVESTIGATE to HIGH 3; CRITICAL to INVESTIGATE 2 | 4, 12 |
| v1 | 38, 0 | MONITOR to INVESTIGATE 27; LOW to INVESTIGATE 11 | 18, 6 |
| Equal-weight average | 24, 0 | MONITOR to INVESTIGATE 19; LOW to INVESTIGATE 5 | 3, 17 |
| Privilege only | 7, 5 | MONITOR to INVESTIGATE 7; CRITICAL to HIGH 3; HIGH to INVESTIGATE 2 | 24, 12 |
| Worst case | 35, 0 | HIGH to CRITICAL 19; MONITOR to HIGH 9; INVESTIGATE to HIGH 7 | 12, 17 |

**Findings** [evidence-backed]:
- **Missing evidence never moved v3 below INVESTIGATE.** Every v3 down-move under removal or degradation ends at
  INVESTIGATE or HIGH. This follows from the range rule: with a gap, the decision is the low level but never below
  INVESTIGATE (methods 3.7).
- **v3's up-moves under missing and degraded evidence sit on two cards**: S01 (6 and 2) and S29 (3 and 1). These are
  its only Arm 1 cards rated MONITOR_REMEDIATE (my recount).
- **v1 and the equal-weight average only move up under missing evidence**, and only to INVESTIGATE. Their baselines
  never reach HIGH or CRITICAL decisions on S01 to S30 (Arm 1 baseline decisions: v1 3/10/17/0/0; equal-weight
  average 2/14/14/0/0, LOW to CRITICAL). v1's upper level does reach high on 2 Arm 2 cards. The up-moves are the range
  rule's INVESTIGATE minimum acting on low baselines.
- **Worst case only moves up** under missing evidence, because it reads the upper bound only.
- **Against the expert consensus** (lowest end, Arm 2, 29 cards; share of cards with the model below / above the
  consensus; `model_vs_expert_consensus.csv`): v3 0.07 / 0.07; guide-based 0.45 / 0.14; v1 0.97 / 0.00; equal-weight
  average 1.00 / 0.00; privilege only 0.69 / 0.10; worst case 0.00 / 0.62. The reference is anchored and
  v3-aggregated, so v3's balance is expected by construction (section 10.7).

**Reading** [opinion]. The direction of failure is set mainly by two things: where each model's baselines sit
relative to INVESTIGATE, and the shared range rule. The additive models fail by under-rating: they sit low and are
lifted only by the INVESTIGATE minimum. v3 and guide-based fail by softening: they move "fix now" to "investigate"
when evidence goes missing, but not to "no action". Worst case fails by over-rating. These are properties of the
policy and of each aggregation on these cards; a different decision policy would change them.

### 10.4 Under- versus over-reporting

**Report 5 protocol** (Table 10.1, Arm 1, all cards) [evidence-backed]. False reassurance (an under-reported value
lowers the category) against unnecessary escalation (an over-reported value raises it):
- v3 31/99 against 14/98;
- guide-based 22/93 against 9/74;
- v1 9/99 against 12/98;
- equal-weight average 7/99 against 13/98;
- privilege only 13/30 against 24/29;
- worst case 17/99 against 12/98;
- v2 (reference) 27/117 against 24/118.

**Common protocol, pre-stated claim 6** (dimension shift, Arm 2, difference under minus over;
`pattern_effects_by_model.csv`, card-cluster bootstrap B = 2,000) [evidence-backed]:
- v3 +0.25 [0.06, 0.46] (63 rows);
- equal-weight average -0.10 [-0.28, 0.10];
- v1 -0.11 [-0.32, 0.11];
- guide-based +0.10 [-0.04, 0.24];
- privilege only -0.05 [-0.32, 0.21];
- worst case +0.02 [-0.14, 0.18].

Only v3's interval excludes 0 (Arm 1: +0.30 [0.10, 0.50]). The pattern computation as run omits e, Holm and the
policy-free check (methods 4.6).

**Reading** [opinion]. In v3, an under-reported value does more damage than an over-reported one on these cards. A
plausible mechanism is the maximum within hygiene and exposure together with the consequence bound: lowering the one
signal that sets a maximum, or the consequence that bounds impact, moves the result, while raising a signal that is
not the maximum does not. This is an asymmetry of v3's structure, shown on development cards. It is not evidence about
how often real telemetry under- or over-reports.

### 10.5 Minimum sufficient evidence: enough to act versus enough to classify

**v3** (Arm 1, 13 resolved cards; `v3_run_summary.txt`) [evidence-backed]:
- **Priority floor** (the low level stays at least the baseline level, so the baseline action is still justified):
  achievable on 13 of 13 cards from evidence alone; size mean 2.38, median 2, range 2 to 3. Allowing assumed-normal
  cells gives the same sizes.
- **Exact category** (low and high both equal the baseline level): achievable from evidence alone on 7 of 13 cards;
  size mean 3.14, range 3 to 4. With assumed-normal cells allowed, it is achievable on 13 of 13, mean 8.46, median 4,
  range 3 to 15.
- **Essential signals** (in every minimum set, evidence only): priority floor D6.1 on 7 cards, D4.1 on 5, D6.2 and
  D4.3 on 3 each; exact category D6.1 on 6, D4.1 and D6.2 on 4 each, D4.3 on 3.

**Other models** (Table 10.1) [evidence-backed]. The priority floor is achievable from evidence alone on every
eligible card for every model. The exact category is achievable from evidence alone on 0 of 14 (v1) and 0 of 16
(equal-weight average) eligible cards, on 4 of 20 for privilege only and on 3 of 3 for guide-based. Set sizes are not
compared across models (methods 4.4).

**Reading** [opinion]:
- On these cards, the facts needed to justify v3's action are few: two or three, usually consequence plus permission
  depth or the least-privilege gap.
- The facts needed to pin down the exact category are more, and on 6 of 13 cards they cannot be supplied from evidence
  alone. Classification there rests on assumed-normal cells.
- For v1 and the equal-weight average, turning every assumed-normal cell into an unknown leaves the upper bound open
  on every card. Under the evidence-only rule they can never confirm a category. This is consistent with their
  averaging over all signals (one unknown member raises an average's upper bound), but I have not traced it card by
  card.
- The selection caveat of 10.2 applies: eligible cards are no-gap cards.

### 10.6 Assumptions removed: flags versus decisions

**Assumed normal to missing, one cell at a time** (common protocol, family F3a; my recount of
`results/2026-11-14-v2-coverage-completion/java/output/perturbation_runs.csv`, tested rows) [evidence-backed]:

| Model (Arm 2 unless stated) | Tests | Upper level raised | Gap flag opened | Decision changed (all up) | Gap opened, decision unchanged |
|---|---|---|---|---|---|
| v3 | 331 | 68 | 50 | 12 | 38 |
| v3, Arm 1 | 348 | 69 | 59 | 21 | 38 |
| Equal-weight average | 331 | 128 | 43 | 43 | 0 |
| v1 | 331 | 184 | 78 | 72 | 6 |
| Privilege only | 27 | 8 | 8 | 3 | 5 |
| Worst case (no gap flag by definition) | 331 | 68 | not applicable | 68 | not applicable |

- **v3 lower bounds never move** under this test, since an assumed-normal cell and a missing cell both count 0 in the
  low vector (methods 2.2). The flag opens on 50 of 331 tests but the decision changes on 12.
- **Those 12 changes are all on one card, S29** (MONITOR_REMEDIATE to INVESTIGATE, one per assumed-normal cell). In
  Arm 1 the 21 changes are on S29 (12) and S01 (9), the only two cards v3 rates below INVESTIGATE in that arm. The
  range rule allows no other change: a new gap keeps the low level, floored at INVESTIGATE. S29 is the card coded
  three times with its label known (methods 2.4).
- **All assumed-normal cells at once** ("Arm 3", one test per card): in Arm 2, v3 raises the upper level on 7 of 30
  cards, opens the flag on 5 and changes the decision on 1 (S29). In Arm 1 it changes 2 (S01, S29). In Arm 2 the
  equal-weight average changes 16 and v1 changes 9.
- **Guide-based** has no assumed-normal code. Its version of the test runs the other way (unknown to the factor's low
  point): 18 of 110 decisions changed, all down.

**Reading** [opinion]. For v3, removing an assumption mostly shows up as a flag and a raised ceiling, not as a new
decision. Where it does change a decision, the change is confined to the one or two cards rated below INVESTIGATE, so
the "12 of 331" rate describes S29 rather than a general behaviour. That is the intended split between risk and decision (methods 3.7). It also means v3 is silent about
assumptions on cards it already rates INVESTIGATE or above: the flag is the only signal. With about two-thirds of
inputs assumed normal (348 of 510 in Arm 1), that flag carries much of the uncertainty that the guide's "mark missing
data as unknown, not low" would put into the score.

### 10.7 Expert agreement (anchored; not validation)

**Reference.** The two qualifying experts, equal weight, 29 cards (S24 has one rating). Arm 2 is primary. Every figure
is agreement with anchored, v3-aggregated responses; exploratory; not validation (methods 5). Quadratic-weighted kappa
with card-cluster bootstrap intervals (`model_vs_expert_consensus.csv`) [evidence-backed]:

| Model (Arm 2) | Lowest end (primary) | Upper end (sensitivity) | Decision (secondary) |
|---|---|---|---|
| v3 | 0.94 [0.87, 0.99] | 0.80 [0.35, 0.92] | 0.89 [0.72, 0.98] |
| Guide-based | 0.49 [0.21, 0.71] | 0.66 [0.24, 0.87] | 0.22 [-0.10, 0.51] |
| Privilege only | 0.50 [0.22, 0.70] | 0.29 [-0.13, 0.65] | 0.47 [0.14, 0.69] |
| v1 | 0.18 [0.09, 0.27] | 0.12 [-0.02, 0.26] | 0.09 [-0.20, 0.32] |
| Equal-weight average | 0.15 [0.09, 0.22] | 0.05 [0.00, 0.11] | -0.03 [-0.25, 0.18] |
| Worst case | 0.11 [-0.07, 0.33] | 0.80 [0.35, 0.92] | 0.22 [-0.06, 0.48] |

- v3 Arm 1: 0.94, 0.84 [0.35, 0.96] and 0.92 [0.77, 1.00].
- Worst case's upper end equals v3's upper end by definition (it is v3's high vector).
- **Gap flag against experts' "not enough information"** (Arm 2, primary rule): v3 kappa 0.65 [0.36, 0.92];
  equal-weight average 0.66 [0.36, 0.93]; v1 0.58 [0.27, 0.86]; privilege only 0.44 [0.10, 0.73]; guide-based -0.06
  [-0.28, 0.17] (`evidence_gap_vs_expert_NEI.csv`).
- **The researcher's own ratings**, in a separate column, never pooled: v3 lowest end 0.79 [0.57, 0.95].
- **v2 is not in this analysis**, because it runs on its own data.

**Reading** [opinion]:
- The experts mostly kept v3-aligned drafts, and the tool derived risk and decision with v3's own rules. v3's high
  agreement is therefore largely expected by construction, and its size says little about v3's correctness. The two
  hypotheses on expert agreement (H1, H2) are not tested.
- What the comparison can show is how far other aggregations depart from v3-shaped judgements: the additive models
  sit below the consensus on almost every card (10.3).
- The intervals for the baselines overlap widely; no ordering among guide-based, privilege only, v1, equal-weight
  average and worst case is supported.

### 10.8 Model evolution: v1 to v2 to v3

**What changed** [evidence-backed: methods 3.3; SPEC_v3 section 1]:
- **v1 to v2.** The additive weighted scorecard (Risk = 0.40 Threat + 0.35 Exposure + 0.25 Impact) was replaced by
  a maximum-severity model: 18 signals, the maximum within each dimension, likelihood the maximum of D1 to D5, impact
  the maximum of the two consequence signals, a 5 x 5 matrix, and one action category.
- **v2 to v3** (SPEC_v3 section 1):
  - 17 signals: least-privilege gap added; two merges;
  - permission depth and boundary crossing moved from likelihood to impact (capability);
  - likelihood = the worse of hygiene and exposure;
  - impact from capability bounded by consequence;
  - a matrix tailored from NIST SP 800-30 Rev. 1 Table I-2;
  - output split into risk level, decision and evidence-gap flag;
  - new rules: least-privilege cap 75, damage floor, consequence bound, partial ranges;
  - missing evidence: v2 sends any uncertain signal to an unresolved, evidence-gap action, while v3 sets a gap only
    when the range spans more than one level.

**Effect on results** (Arm 1, Report 5 protocol; v2 on its own 29 numeric cards, v3 on its own 13 resolved cards)
[evidence-backed numbers]:

| Measure | v2 (own data) | v3 (own resolved cards) |
|---|---|---|
| Missing, category-sensitive | 94/130 (72%) | 48/67 (72%) |
| Missing, decision changed | 106/130 (82%) | 29/67 (43%) |
| Degraded, category-sensitive | 51/130 (39%) | 28/67 (42%) |
| Degraded, decision changed | 106/130 (82%) | 20/67 (30%) |
| Incorrect, category changed | 51/235 (22%) | 26/116 (22%) |
| Exact category achievable, evidence only | 14/29 | 7/13 |
| Agreement with Report 5 labels | (labels adjudicated on v2) | 20/30 Arm 1, 19/30 Arm 2 |

- v2's decision-change rows for missing and degraded are identical (106/130, 9 up, 97 down). This is consistent with
  its rule that any uncertain signal gives the evidence-gap action. I have not traced the derivation in the table
  code.
- The v3 label figures are my recount from `v3_step1_validation.csv` and the data file's `expected_action_report5`
  field. They match the critic.

**Reading** [opinion]:
- **Not like-for-like.** v2 runs on its own 18-signal data, with fewer unknowns and its own policy, so the columns
  differ in inputs, cards and policy.
- With that caveat, the envelope rates are close, and the main difference is in decisions: v3 changes decisions under
  missing or degraded evidence far less often than v2. The mechanism is the change in the missing-evidence rule
  (range spanning more than one level; decision from the low level). It does not show that v3 handles evidence
  better.
- **v1 against v3** is like-for-like on inputs (crosswalk). On these cards and the shared policy, v1 never issues a
  HIGH or CRITICAL decision, and it sits below the anchored consensus on 28 of 29 cards.
- The 20/30 label agreement is descriptive only: the labels were adjudicated with the earlier model, and S29 was
  coded three times with its label known.

### 10.9 Effects of the recode (before and after coding rule v2)

All figures: `results/2026-11-14-v2-before-after/`, checked by the critic, plus my recount of the old-input Report 5
rows (`java/output-old-data-before/report5_rows.csv`). "Before" = old inputs; "after" = recoded inputs. The recode was
made after results existed; this section is a disclosure, not a robustness result.

**Inputs** [evidence-backed]:
- 38 cells changed per arm.
- Complete cards fell from 14 to 7 (Arm 1) and from 9 to 3 (Arm 2).
- Assumed normal fell from 71% to 68% of Arm 1 cells.

**Baselines** [evidence-backed]:
- **v3** changed a decision on 1 card per arm: S29, INVESTIGATE to MONITOR_REMEDIATE. S29 has been coded three times,
  the last two with its label known. v3's gap cards rose from 14 to 17 (Arm 1) and from 16 to 18 (Arm 2).
- **Other models**, cards with a changed decision, of 30 (Arm 1 / Arm 2): v1 7/5; equal-weight average 3/2; privilege
  only 5/2; worst case 10/6; guide-based 0.
- **Worst case.** Its two Arm 1 down-moves are S23 and S29:
  - S23: permission depth became supported at 50, so the capability rule no longer acts (CRITICAL to HIGH);
  - S29: least-privilege gap from a partial range to supported 25 (HIGH to MONITOR_REMEDIATE).

  The implementer's note gives a different cause; the critic corrected it (item 4).
- **v3 agreement with Report 5 labels** fell from 21 to 20/30 (Arm 1) and from 20 to 19/30 (Arm 2). Both changes come
  from S29.

**Report 5 table, Arm 1, before to after** [evidence-backed]:

| Model | Missing pt | Degraded pt | Incorrect pt | Missing all |
|---|---|---|---|---|
| v3 | 47/77 to 48/67 | 29/77 to 28/67 | 30/134 to 26/116 | 84/114 to 93/112 |
| v1 | 44/81 to 42/68 | 14/81 to 14/68 | 12/142 to 9/119 | 77/114 to 86/112 |
| Equal-weight average | 27/82 to 24/77 | 13/82 to 7/77 | 13/141 to 7/132 | 59/114 to 59/112 |
| Privilege only | 28/31 to 28/31 | 25/31 to 26/31 | 33/56 to 35/57 | 30/33 to 29/32 |
| Guide-based | 6/14 (unchanged) | 2/13 (unchanged) | 2/21 (unchanged) | 98/106 (unchanged) |
| Worst case, incorrect all | | | 44/199 to 29/197 | |

_2026-12-05: the v3 row is superseded by the 2026-12-05 behavior recode (post hoc; D3.1-D3.3 missing on 11 cards;
Q160 accepted). Old totals kept above. Now: old-file contract 14 eligible, 37/65, 24/65, 24/113 (decisions changed
32, 21, 24); coding-rule v2 file 11 eligible, 37/53, 23/53, 20/93 (decisions changed 27, 18, 20;
`results/2026-12-05-behavior-recode-11cards/v3-detail/`). The other rows and the "Missing all" column were not
rechecked here._

- The rise in v3's all-card missing figure (84/114 to 93/112) comes from the card set: by-construction rows rose from
  37 to 45. On point-baseline rows the rate moved from 0.61 to 0.72 over a smaller set (16 to 13 cards).

**Common protocol** (tested rows, Arm 2 unless stated) [evidence-backed]:
- v3 single-signal removal: 28/114 to 32/112 decisions changed.
- v3 assumed normal to missing: 0/345 to 12/331. All 12 are on S29, which became a complete MONITOR_REMEDIATE card
  through its third coding (my recount of the after rows).
- Equal-weight average, dimension removal: 62/172 to 75/177.
- v1, dimension removal: 53/172 to 42/177.
- Guide-based single-unit removal: unchanged at 24/106.
- Guide-based wrong-value shifts: 16/200 to 16/167. Only the denominator changed, from the Q67 step rule, not from
  the recode.
- Claim 5 (removal against a one-step shift): v1's effect fell from 0.21 to 0.07 [-0.06, 0.20]; it was fragile before
  (lower bound about 0.03). v3 is at 0.25 [0.13, 0.37] and the equal-weight average at 0.33 [0.15, 0.51].

**Expert agreement before to after** (Arm 2; all three measures, as the critic advises) [evidence-backed]:
- **v3**
  - lowest end 0.94 to 0.94;
  - upper end 0.65 [0.38, 0.86] to 0.80 [0.35, 0.92];
  - decision 0.85 [0.68, 0.96] to 0.89 [0.72, 0.98];
  - Arm 1: upper end 0.68 to 0.84 and decision 0.89 to 0.92.
- **Guide-based, v1, equal-weight average:** lowest end unchanged (0.49, 0.18, 0.15).
- **Privilege only:** lowest end 0.53 to 0.50.
- **Worst case:**
  - lowest end 0.01 [-0.15, 0.19] to 0.11 [-0.07, 0.33], with exact agreement falling from 0.45 to 0.38;
  - the two intervals overlap almost entirely, so no change is claimed.

**Reading** [opinion]:
- The recode mostly moved v3's ranges and flags, not its decisions.
- The secondary agreement measures for v3 moved towards the experts after a recode ruled with the expert data already
  seen. The rules were written as text rules, not as agreement targets. Even so, the rise cannot be separated from
  that sequence, and it is not evidence of improvement.

---

## 11. Discussion

### 11.1 Implications for security teams [opinion throughout]

These are suggestions from behaviour on 30 synthetic development cards, not tested practice.
1. **Record where each fact came from.** The largest single influence on the results was not a model rule: it was
   whether an unmentioned fact was treated as normal or as unknown. About two-thirds of inputs were assumed normal.
   An inventory that separates "stated", "explicitly unknown" and "not mentioned" makes this visible.
2. **Collect the facts that decide the action first.** On these cards, v3's action was justified by two or three
   facts, usually what the identity can reach and how much damage that asset can take, plus permission depth or the
   least-privilege gap. That is partly v3's design, and a team using another model should check its own decisive
   facts.
3. **Treat an evidence-gap flag as a work item.** In v3, removing assumptions mostly raised the flag without changing
   the action; the few action changes were on the one or two cards rated below INVESTIGATE. A flagged identity rated "investigate" means "collect these facts", not "low risk".
4. **Check values that lower risk.** Under-reported values caused false reassurance more often than over-reported
   values caused escalation in v3 (31/99 against 14/98). A process that verifies risk-lowering claims (for example
   "read-only" or "non-production") would target the more damaging error for this model.
5. **Be cautious with averaging scorecards.** On these cards, the additive models never reached an urgent decision and
   sat below the experts on almost every card. Averaging lets clean signals dilute one severe signal (Cox 2008 on
   coarse aggregation; the study's own equal-weight model was built to test this).
6. **A worst-case rule does not prioritise.** When most upper bounds are very high, assuming the worst sends most
   identities to the top.

### 11.2 Limitations

Methods section 9 lists the design limitations. The ones that bear on these results:
- **No ground truth, development data only** [evidence-backed]. Every figure describes model behaviour on cards the
  design team wrote, coded and labelled. Nothing is held out.
- **Recode after results** [evidence-backed]. The inputs were recoded, and edge cases ruled, after results and expert
  ratings had been seen, by a coder and a researcher who were not blind. S29 was coded three times with its label
  known. A sensitivity row with S29 as a gap card has not been run (P-072).
- **Anchored expert reference** [evidence-backed]. Two experts, v3-aligned drafts, risk and decision derived by v3's
  rules. Agreement favours v3 by construction; the size of the favour is not estimated.
- **Card-set dependence of the evaluation table** [evidence-backed]. All-card rates mix rows that cannot fail with rows
  that can. Point-baseline rows are informative but few for some models (guide-based 3 cards), and they are each
  model's own resolved cards, so the sets differ by column.
- **Selection of eligible cards** [evidence-backed]. Per-signal and MSE findings use no-gap cards only, which
  guarantees that gap-opening signals are evidenced and makes rare signals untestable.
- **Design-driven findings** [opinion]. The influence of consequence, the direction of failure and the
  flag-not-decision split are largely consequences of v3's rules and the shared range rule. They show that the rules
  behave as written (verification); they do not show that the rules are right.
- **Shared policy** [opinion]. Every model except worst case uses the same decision policy, including the INVESTIGATE
  minimum on ranges. The direction-of-failure results would change under another policy.
- **Pattern safeguards omitted** [evidence-backed]. The pattern computation used B = 2,000 and omitted e, Holm and the
  policy-free check.
- **Provisional comparator codes** [evidence-backed]. Guide-based rests on first-pass AI codes and an AI-assisted
  practitioner guide.
- **v2 not comparable** [evidence-backed]. v2 runs on its own data and policy; its column is a reference.
- **Single-anchor perturbations** [opinion]. A one-anchor change on a five-level matrix measures closeness to a cell
  boundary as much as robustness. Cox (2008) shows how coarse matrix categories can mis-rank risks, and nothing here
  shows that v3's matrix ranks better than a quantitative alternative.
- **Card-wording ambiguity** [evidence-backed]. A blind second coder has not yet measured it.

---

## Notes for the researcher (working notes; remove before submission)

### A. Numbers I could not reproduce or did not recompute
1. "Six Report 5 measures": I read these as baseline resolution, missing, degraded, incorrect, MSE priority floor and
   MSE exact category, with the decision-change and under/over sub-rows kept. Please confirm.
2. v2's identical missing and degraded decision rows (106/130 each): not traced in the table code.
3. Common-protocol "before" rates and the claim-5 intervals are from the before/after folder and the critic. I did not
   recompute them.
4. Per-signal rates have no intervals (n of 1 to 13 cards).

### B. Inconsistencies found
1. `paper-methods-draft.md` uses the old names throughout ("v2" = v1 here; "NHIMG-based model" as the accepted name).
   It needs a renaming pass and the same name map before both sections go into one paper.
2. `v3_run_summary.txt` gives "down 23, up 29" beside "decision changed 29" for missing evidence. The up/down there
   are level moves, not decision moves; the summary does not say so. The decision split is 9 up, 20 down on
   point-baseline rows.
3. Privilege only resolves 20 cards in Arm 1, but its point-baseline rows come from 19 cards; one resolved card has no
   evidenced capability cell. This is not an error, but the table's card counts differ for that reason.
4. The implementer's before/after note (item 2) gives the wrong cause for worst case's down-moves (critic item 4).
   This draft uses the S23/S29 causes.
5. `analysis-plan.md` still cites "20 to 21" for label agreement; the current figures are 20/30 and 19/30.
6. The before/after note reports v3's assumed-normal-to-missing rate as 0 to 0.036 without saying that all 12 changed
   rows are on S29. That adds to S29's weight in the results (P-072).
7. "Equal-weight average" is not yet confirmed as the model's name (naming instruction, 2026-11-14).

### C. Items to confirm
- Whether worst-case degraded is reported as "0/3" or as degenerate (Q125).
- Whether the S29-as-gap sensitivity row (P-072) is run before submission.
- Whether section 11.1 stays in the paper (it is opinion only).
