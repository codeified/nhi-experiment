# Analysis plan (DRAFT, proposals P-007, P-016, P-017)

Status: DRAFT for the researcher. Not committed or pre-registered until the researcher accepts it and it is
committed to git **before any expert rating arrives**. Written 2026-11-11 by research-modeler.
Amended 2026-11-11 to reflect the researcher's decisions of that date (change log in section 14).
Items marked **[RESEARCHER]** are numbers or choices I cannot set from public sources and need a decision.

**Update 2026-11-11 (researcher response, recorded in `DECISIONS.md`).** The researcher approved the plan
documents in session, with a partial freeze. Formal status marking in the decisions log is the
researcher's. The plan is tagged only after four pre-tag tasks: (1) the reference is rerun with the new
S29 coding (section 5.1) and the changed output is recorded; (2) the R11 wording is fixed in the spec
(done 2026-11-11, section 5.1); (3) this plan and `gap-cards.md` reflect the researcher's responses (this
amendment); (4) the S29 description in the critique is corrected by the critic. As of the end of
2026-11-11, (1) has been run but not committed (section 5.1), and the critic has filed (4) as
`docs/critique/2026-11-11-critique-correction-S29.md`. Items the researcher
deferred carry the label **"DEFERRED: to be set before expert ratings are seen; otherwise
exploratory"**. A number set after any expert rating has been seen turns every result that depends on it
into an exploratory result, not a pre-declared test. **Nothing may be sent to raters** until the rating
tool and the ethics sign-off are settled (section 1, item 2).

Tags: **[evidence-backed]** = rests on repository data or a cited source; **[opinion]** = my judgement.

## 0. Scope and status of the data

- S01-S30 are **development data**: the same team wrote the scenarios, coded the signals, wrote the rules
  and adjudicated Report 5 labels (critique C2, C6) [evidence-backed]. Nothing in S01-S30 supports an
  evaluation claim. The 30 cards are declared a **pilot** [P-007].
- Evaluation claims need (a) blinded expert ratings of S01-S30 cards, treated as pilot, and (b) a held-out set
  written outside the design team (Q5). Without (b), conclusions are limited to "agreement with experts on
  cards the model was developed on".
- **Researcher response 2026-11-11: the study is a pilot.** Every claim is a pilot claim on S01-S30, with
  the limits in section 7; the researcher will revisit this later. The route to a stronger claim stays
  open: if a held-out set (Q5) is written by people outside the design team, it is added as a separate,
  dated amendment **before any of its ratings are seen**, and primary evaluation then moves to it.
- **Model scope (researcher ruling 2026-11-11, wording only).** All three models score exposure
  **conditions**. If an unauthorized party is suspected of using a credential, or has been confirmed to
  use it, that is a security incident for immediate response. It is outside the proactive risk models
  and outside the study's claims. Card wording about whether misuse happened is neither scored nor coded
  as unknown, in v3 or in the NHIMG-based coding. A check of the current coding found no cell that rests
  on such wording; S02 D5.2 stays Missing because it rests on an exposure fact (`SPEC_v3.md` section 2).
  _Superseded in part (researcher rulings 2026-12-05, post hoc; recorded here, plan text above unchanged): in v3,
  D3.1-D3.3 are now missing on 11 cards (S02, S03, S05, S08, S17, S19, S21, S22, S23, S24, S30) whose text says
  the identity's use (including access to or retrieval of the credential by others), or the record that would
  show its use, is unknown or not supplied. Other wording about whether misuse or another event happened is still
  neither scored nor treated as unknown. NHIMG-based codes are unchanged. See `arm-coding-rule-v2.md` (header
  note)._
- Wording (C1, P-006): "verification" = Java reproduces the reference pack (60/60). "Validation" = agreement
  with independent blinded expert ratings (or outcome data). Neither is claimed from Report 5 labels.
- Sources used: STD or PR only for methods (see `SOURCES.md`; unconfirmed ones are marked and must be
  verified before the paper cites them).

## 1. Design

1. **Signal coding for the pilot (P-010, C2; revised by R-3 and the researcher response of 2026-11-11).**
   - Original target (kept as the standard for any non-pilot claim): at least two coders outside the
     design team code the 17 signals (and the NHIMG factors) from the cards alone, with a third
     independent coder resolving disagreements.
   - **Pilot coding:** the AI first pass plus the researcher, under the R-3 safeguards (the researcher
     codes from the frozen rubric before seeing the AI codes or any model output; disagreements are
     resolved by the researcher against the rubric text and each resolution is logged; the researcher is
     not an expert rater). **Stated limitation in every write-up:** the researcher designed the models, so
     the coding is not independent of the design team.
   - **Agreement:** weighted kappa between the two codings, per signal (v3) and per factor (NHIMG-based),
     and the share of cells that differ.
   - **Cut-off (fixed now):** weighted kappa below **0.60** marks that signal or factor "unreliable"
     [opinion; no source confirmed for the value]. As the researcher directed, the cut-off is **applied
     once the expert scores are in for all scenarios**. The value 0.60 is fixed now and is not changed
     after that point. A signal or factor marked unreliable is labelled so wherever a result depends on
     it, and the results are reported under both codings; no rule or parameter is changed because of it.
   - Model results are reported on the adjudicated pilot coding, with differences between codings
     reported, not tuned away. An outside coder is sought before any non-pilot claim (Q21).
2. **Blinded expert review (C2).** Experts (IAM/security practitioners) rate each card on: damage (0-4 or
   "not enough information", NEI), hygiene
   (0-4 or NEI), exposure (0-4 or NEI), overall risk level (0-4), and decision. **Experts rate cold:** they
   see the cards only, never a draft rating, a model output or a breach-analogue tag. There is no
   draft-shown arm. Card order is randomized per expert. The study does not estimate anchoring.
   - **Raters (researcher response 2026-11-11):** raters may be employed by the researcher's employer
     (for example, colleagues from interview panels), provided they come from **different teams**. The
     independence rule is about not using employer data, documents, systems or tooling; it is not about
     who rates synthetic cards. **Limitation, reported in every write-up:** all raters share one
     employer, so their ratings may share practices and blind spots, and expert-expert agreement may be
     higher than in a mixed panel [opinion on the direction].
   - **Still open and blocking (Q4):** (a) the rating tool, in particular whether it may sit on employer
     systems, which CLAUDE.md lists as excluded; (b) the ethics sign-off. **Nothing is sent to any rater
     until both are settled.**
3. **Matrix elicitation (secondary).** Before seeing cards, experts fill in a 5 x 5 likelihood-by-impact table
   (two Delphi-style rounds), to compare with the tailored and the NIST matrices (critique C6).
4. **Minimal-pair vignettes (P-014).** Added to the review; analysed separately from the 30 cards.
5. **Comparators.** v3 Arm 2 (P-003); baselines B1, B2, B3 (`baselines.md`, P-015); Arm 1 as sensitivity.
6. **Sample size (researcher response 2026-11-11): 3 experts per scenario.** With 30 cards, a kappa CI
   half-width is about 0.15-0.25 (critique section 4; not re-derived by me) [evidence-backed per critique].
   Power is therefore too low to detect small differences between model and baselines; the plan reports
   estimates with CIs and does not claim equivalence or superiority from non-significance.
   Consequences of 3 per card, stated before data [fact about the rules as written]:
   - the paired full/reduced-card test needs at least 6 experts, so it is not run (section 11.6, item 3);
   - the leave-one-rater-out reference (H1) compares each expert with the consensus of the other two,
     which is a median of two values, so the tie rule in section 3 decides it whenever they differ;
   - under section 4 item 2, a strict NEI majority is 2 of 3, and a component with one NEI answer has
     only 2 numeric answers and is excluded from ordinal agreement for that component (see Q31).

## 2. Hypotheses

Primary:
- **H1 (model-expert agreement).** v3 Arm 2 agreement with the expert consensus (overall risk level,
  quadratic-weighted kappa, QWK) is not worse than the expert-expert reference by more than a margin delta.
  Reference = mean QWK of each single expert against the consensus of the others (leave-one-rater-out).
  **Margin delta: DEFERRED: to be set before expert ratings are seen; otherwise exploratory.** The
  researcher deferred it until after the experiments and expert ratings (2026-11-11). My earlier
  suggestion was 0.10 **[opinion]**. If delta is set after any rating is seen, H1 is reported as an
  exploratory estimate with its CI, not as a pre-declared non-inferiority test.
- **H2 (structure adds value).** v3 Arm 2 QWK with the expert consensus exceeds each of B1, B2, B3.
  Three paired comparisons, Holm-adjusted.

Secondary:
- **H3 (components).** Agreement on damage, hygiene and exposure separately (QWK) identifies where
  disagreement is located. Descriptive; no directional claim.
- **H4 (evidence gaps).** Model evidence gap coincides with expert NEI on the same component more often than
  chance (nominal agreement, Cohen kappa and Gwet AC1 on the binary gap/NEI indicator).
- **H5 (withdrawn).** There is no draft-shown arm, so anchoring is not tested. The number is kept so that
  H6 to H10 keep their labels. The limitation is stated: experts who rate cold cannot be influenced by
  drafts, and the study cannot say how much drafts would have shifted them.
- **H6 (triage bias).** Direction of model disagreement with experts: under-triage vs over-triage rates, and
  Stuart-Maxwell test of marginal homogeneity. Reported for v3 and every baseline separately (P-012).
- **H7 (rank order).** Kendall tau-b between each method's priority queue and the expert-consensus ordering.
- **H8 (robustness of the evidence result).** On Arm 3 (all A set to M, P-008) and on evidence-gap scenarios,
  report the share of scenarios with an evidence gap, the upper-bound distribution and the share where the
  decision changes. Descriptive, no test; its purpose is to show how much "decision changed" is the INVESTIGATE
  floor (critique C4, C5).
- **H9 (rules).** Per-rule ablation (section 5), judged against expert labels. Descriptive.

## 3. Outcomes

- **Primary outcome:** QWK between method (v3 Arm 2, B1, B2, B3) and expert consensus on the overall risk
  level. Consensus = median of non-NEI expert ratings, rounded half up; ties of two medians go
  to the **higher** level (conservative; sensitivity: lower). Gwet AC2 is reported alongside because the level
  distribution is likely skewed toward High and Investigate (Cohen's kappa is unstable under skewed
  prevalence, critique section 4) [evidence-backed per critique; Gwet 2008 UNCONFIRMED].
- **Expert reliability:** Krippendorff alpha (ordinal), all raters, per component and overall (the ceiling).
  **Reliability threshold** below which experts cannot serve as a reference: **DEFERRED: to be set before
  expert ratings are seen; otherwise exploratory** (researcher, 2026-11-11; my earlier suggestion 0.40,
  opinion). The other fixed numbers in this plan (B = 10,000 resamples; ties between two medians go to the
  higher level; NEI consensus needs a strict majority) stay as written; whether the researcher's deferral
  also covers them is Q32. Any of them changed after ratings are seen carries the same exploratory label.
- **Secondary outcomes:** decision-level agreement (five decisions, QWK and exact match); component agreement
  (damage, hygiene, exposure); NEI agreement (nominal); under-/over-triage rates with CIs; Kendall tau-b;
  independent-coding kappa per signal; model-expert agreement reported separately for breach-analogue
  tagged and untagged cards (section 12).
- All results are reported **per arm** (the model arms, not expert arms) and with the design-team vs
  independent coding.

## 4. Handling "not enough information" (NEI) [P-017]

Fixed now, before data:
1. NEI is a **nominal** response, not a point on the ordinal scale. It is never recoded to 0 or 4 in the primary analysis.
2. **Expert consensus per component:** NEI if a strict majority of the experts on that card (>50%) answered NEI;
   otherwise the median of the non-NEI answers. A card with no strict majority and fewer than 3 numeric
   answers is excluded from ordinal agreement for that component and counted in NEI agreement only.
3. **Ordinal agreement (primary)** is computed on cards where the expert consensus is numeric. For the model,
   a range is compared by its **lowest** value in the primary analysis (this is the model's decision rule,
   R9) and by its **upper bound** in a pre-declared sensitivity analysis. Range-vs-point agreement:
   "contained" = expert value lies in the model range; reported as a proportion with a CI.
4. **NEI agreement (H4):** model NEI-equivalent = component range spans more than one level (provenance M or R).
   Cross-tabulate against expert NEI consensus; report counts, kappa, AC1. Arm 2 is the comparator because Arm 1
   assumes 0 where D4.3's need is unstated, which is not "missing" in the experts' sense (critique C2, D3).
5. Number and share of cards excluded for each rule are reported. No post-hoc change of rule.

## 5. Rules and configurations (C6, P-011)

- **Configuration choice, a priori:** primary configuration = v3 defaults (tailored matrix, D4.3 cap 75, damage
  floor on, bound by consequence on), Arm 2, frozen at a recorded git commit before expert data arrive. The 24 sensitivity
  configurations (matrix x cap x floor x bound x arm, SPEC_v3 section 9) are run and **reported in full**;
  none is selected by its agreement score. Selection of any configuration by agreement with labels or experts
  is prohibited. If a post-data change is wanted, it is a new proposal, labelled exploratory, and evaluated
  only on held-out data.
- **Evaluation standard for rules (stated now):** a rule is "supported" if its ablation lowers QWK with the
  blinded expert consensus (point estimate) and the bootstrap CI of the paired difference ablated minus default
  excludes 0; "unsupported" if the CI excludes 0 in the other direction; otherwise "inconclusive". Held-out
  data are required before any rule is dropped or added.
- **Open admission [evidence-backed]:** removing the consequence bound (R14) raises agreement with Report 5
  labels from 20/30 to 24/30 (critique C6). This is not a reason to drop R14, because those labels share authors with the model (C2).
  R14 is judged against expert ratings and minimal-pair vignettes. If experts support removal, the finding is
  reported as such.
- **Leave-one-scenario-out audit [opinion]:** for each rule, list the scenarios it changes and whether a
  recorded rationale existed before those scenarios were used. Report as a transparency table (does not test).
- Report 5 labels: descriptive only, with their status (15 not frozen, Q2) and facts-changed audit (Q3).

### 5.1 Model details settled before the freeze (researcher response 2026-11-11)

- **S29 least-privilege gap (D4.3): coded as a partial range under R15, not a point value.** Floor 25,
  because the card states a fact: granted ("invoke specified resource-scoped cryptographic operations"
  and inspect key metadata) exceeds needed ("Reading configuration strings stored in the shared key
  vault"). Ceiling open, because the card does not settle whether crypto operations are the same
  capability class as config reads (25) or one class above (50) [evidence-backed: card text in
  `data/review_cards.json`]. Provenance R [25, 100] in both arms (the need is stated, so Arm 1 and Arm 2
  do not differ for this cell); in the likelihood, the high value is limited by the D4.3 cap (75).
  - This is a **coding change, not a rule change**, chosen by the researcher. It was not chosen by its
    effect on agreement. It does change model output: S29 becomes an evidence-gap case (decision at
    least INVESTIGATE; it was MONITOR_REMEDIATE), and agreement with Report 5 labels (20/30, Arm 1) may
    change by one card [expected direction from the rules; not computed by me].
  - **Rerun (pre-tag task 1):** the exact new output comes from the java-implementer's rerun of the
    reference. As reported by the java-implementer in `STATE.md` (Implementation, 2026-11-11), run on
    a variant input with the contract files untouched, results in
    `results/2026-11-11-s29-d43-partial-range/`: S29 in Arms 1 and 2 goes from risk Low-Low to Low-High
    and from MONITOR_REMEDIATE to INVESTIGATE, with an evidence gap. Agreement with Report 5 labels goes
    from 20/30 to 21/30 (Arm 1) and from 19/30 to 20/30 (Arm 2). The Arm 1 perturbation set drops from
    17 to 16 scenarios. **This agreement increase comes from a coding choice the researcher made on card
    text. It was not tuned, but it was made after the S29 label (INVESTIGATE) was known** (README
    Changelog), so it is not evidence of model improvement. Report 5 labels remain descriptive only. The run is not yet committed, so
    it is not final. The research-modeler did not change the reference data files and did not recompute
    these numbers.
  - The earlier 25-vs-50 point-value choice is replaced by this range. The independent-coding
    route (section 1, item 1) still applies to S29.
- **R11 wording (option A, wording only).** `SPEC_v3.md` section 4, step 3 now says the low and high
  vectors give the lowest and highest results **under the evidence rules, including R11**, not "the
  lowest and highest possible results". No behaviour change; every expected output is unchanged.
  Restricting R11 (option B) is considered only if a later blinded expert test supports it; the R11
  ablation row stays in the sensitivity table.

## 6. Statistics

- **Clustering.** Cards (scenarios) are the unit of resampling. Perturbation runs are nested in scenarios;
  expert ratings are nested in cards and in experts (crossed).
- **Confidence intervals:** scenario-cluster percentile bootstrap, B = 10,000, fixed seed recorded in the
  results manifest; sensitivity: two-way bootstrap (resample cards and experts). Where bootstrap behaviour is
  doubtful with 30 clusters, also report a mixed-effects logistic or ordinal model with a random intercept
  for card (and expert) (`changed ~ condition + signal role + (1 | scenario)`). Source on cluster bootstrap:
  Cameron, Gelbach and Miller (2008), UNCONFIRMED.
- **Comparisons between methods:** paired difference in QWK on the same resampled cards; Holm correction
  across the three baseline comparisons in H2 (Holm 1979, UNCONFIRMED). All other tests are
  exploratory and flagged so; no p-value threshold is used to claim a finding without the CI.
- **Weighted kappa:** quadratic weights (Cohen 1968, UNCONFIRMED). **Marginal homogeneity:** Stuart-Maxwell
  (UNCONFIRMED). **Alpha:** Krippendorff ordinal (UNCONFIRMED edition/page).
- **Perturbation results (steps 2-4):** report scenario-cluster bootstrap CIs, separate over- and under-reporting
  rates for "incorrect" (P-012), and range width and upper bound alongside "decision changed" (P-008).
  Existing numbers to be re-reported with CIs (after the S29 reissue, `nhi-v3-reference/README.md`
  Changelog): decision changed 34/77 (44.2%), 23/77 (29.9%), 30/134 (22.4%). The critique's Wilson and
  bootstrap CIs were computed on the earlier figures (37/81, 24/81, 31/142) and must be recomputed; I have
  not recomputed them.
- **Signal influence (P-013):** per-exposure rates plus Morris screening under stated priors (Morris 1991,
  UNCONFIRMED). Count-based rankings not used as findings (Spearman 0.88 with evidence counts).
- **Missing data:** cards or experts with incomplete responses are analysed as completed; reported counts of
  exclusions; no imputation.

## 7. Decision rules (for what the paper may say)

| Result | Allowed wording |
|---|---|
| H1 lower CI bound of (model QWK - expert reference) > -delta, with delta set before ratings are seen | "Not meaningfully worse than a typical expert against the others, on a 30-card pilot" |
| H1 with delta set after ratings are seen (DEFERRED item) | Estimate and CI only, labelled exploratory; the "not meaningfully worse" wording is not used as a tested result |
| Full- vs partial-evidence comparison (11.6 item 3) | "The model agrees with experts on partial-evidence cards about as often as on full-evidence cards", always with the difference and its CI; if the CI is wide, say so. **Not allowed:** "removing evidence changes model and expert decisions the same way" (named as future work for a larger panel) |
| H1 not met | "Model agreement is below the expert reference"; report where (components) |
| H2 Holm-adjusted CI of paired difference excludes 0 in v3's favour | "v3 agrees better than baseline X on this pilot" |
| H2 CI includes 0 | "No evidence the added structure improves agreement" (never "equivalent") |
| Any baseline better than v3 | Reported prominently; model structure is not claimed as the source of value |
| Any claim about anchoring or the effect of drafts | Not allowed: experts rated cold and the study has no draft arm |
| Agreement on gap cards | Not allowed as agreement or validation: the gap cards have no expert ratings. Allowed: "behaviour" and "sanity check", with counts only |
| Expert alpha below the reliability threshold (DEFERRED: to be set before expert ratings are seen; otherwise exploratory) | Experts cannot serve as an arbiter; claims limited to descriptive disagreement |
| Held-out set absent (the current state: pilot only) | No claim beyond "development/pilot" |
| Shared employer of all raters | Stated as a limitation wherever expert agreement is reported |

## 8. Risk-matrix criticism (engagement)

Cox (2008) [PR, already in SOURCES]: risk matrices can rank risks worse than random in some conditions and
discard information through coarse categories. Relevance to v3: [evidence-backed] v3 uses a 5 x 5 ordinal
matrix, and signals are ordinal levels. Responses built into this plan: (1) ranges and evidence-gap flags
carry the information a single cell would hide; (2) B2 and B3 test a score-based and a worst-case alternative;
(3) rank-based outcomes (Kendall tau-b) and matrix elicitation test whether the cells are used as experts use
them; (4) the paper states that ordinal levels are not probabilities (R1). Not addressed: the
matrix cannot be shown to be better than a quantitative model without outcome data [opinion].

## 9. Deviations and reporting

Everything not in this plan is labelled exploratory. Each deviation is logged in `DECISIONS.md` with date. The
plan is frozen by a git tag once committed; the expert instrument is built from section 1 after the freeze.

## 10. Items still needing the researcher

delta (H1); expert alpha threshold; number of experts and recruitment (Q4, Q8); coders (P-010); bootstrap B;
which held-out set will exist (Q5). The full list of decisions to freeze the plan is in section 13.

**Status 2026-11-11 (researcher response):** pilot only; pilot coders are the AI first pass and the
researcher, with the 0.60 cut-off; 3 experts per scenario; employer-affiliated raters from different teams.
DEFERRED (to be set before expert ratings are seen; otherwise exploratory): delta, the reliability
threshold, the generic-pattern size. Still open and blocking contact with raters: the rating tool and the
ethics sign-off (Q4). Still open, not blocking the tag: the rule that classes cards as full or partial
evidence (Q33, needed before ratings are seen), Q31 and Q32.

---

## 11. PROPOSED AMENDMENT A1 (2026-11-11): three-model perturbation study (P-021, P-022, P-023; revised by P-024 to P-030)

Status: proposed, not accepted. If accepted, A1 becomes part of the plan, and the whole plan is frozen
before any output of the NHIMG-based model or any expert data exists. A1 does not change sections 1-10
except where it says so.

### 11.1 Models and configuration (fixed a priori)

| Model | Definition | Primary configuration | Pre-declared sensitivity |
|---|---|---|---|
| v3 | SPEC_v3 | Defaults, Arm 2 | Arm 1; SPEC section 9 configurations |
| NHIMG-based | `nhimg-model.md` revision 2 | Adjudicated card codes (`nhimg-card-scores.md`); no arms; compared with v3 Arm 2 | N-S2, N-S3, N-S4, N-S6, V-G |
| Weighted-average | B2 in `baselines.md` | Equal-dimension weights, Arm 2 | Weight variants (a), (b); Arm 1 |

- **Revised 2026-11-11 (P-026, P-027):** v3 and B2 use the 17 signals. The NHIMG-based model uses its
  own direct coding of the cards against the guide's definitions.
  - **Fact (limitation):** the "identical inputs" property is lost. Between-model differences can
    come from coding as well as from aggregation.
  - **Opinion (benefit):** this gives an independent coding path that is less circular than a
    crosswalk from v3 signals.
- All three share the low/high vector principle (apart from the model-specific rules), the decision
  policy (SPEC_v3 section 5 with R9) and the rank-key ordering principle.
- **Role of evidence (P-024):**
  - nhimg.org material is **not** used to judge or validate any model;
  - S01-S30 are used for perturbation;
  - blinded expert ratings judge which model is right (11.6).
- Baselines B1 and the worst-case view are reported, but are outside the generic-pattern rule (11.4).
- **[evidence-backed] Data status:** S01-S30 are development data for v3 and were not used to build the
  other two models. Even so, every perturbation result on S01-S30 describes **model behaviour on
  synthetic cards**. It is neither verification nor validation of correctness. Verification = each
  implementation reproduces its own hand-computed tests and reference outputs. Validation = agreement
  with blinded experts or outcomes (11.6).

### 11.2 Perturbation protocol (identical for all three models)

- **Unit of cross-model comparison: the dimension.**
  - Each model is perturbed one **dimension** (v3, B2) or one **factor** (NHIMG-based) at a time. The
    six v3 dimensions and the five NHIMG factors are the comparison units. The linkage in 11.2a is used
    only to line the two sets up.
  - Cross-model results are **rates per unit**, never case-by-case comparisons.
  - v3 signal-level results (one signal at a time) are **fine-grained detail for v3 only**. They are
    reported, but no cross-model claim rests on them. The NHIMG part-level results (for example, one
    impact part) are likewise detail for that model only.
  - Dimension-level definitions of the four families are in the table below.
  - Every model reports a **range** for unknowns, built by that model's own rule (the swap in section 11.7
    is a sensitivity run, not the primary).
- **Scenarios:** all 30, for each model.
  - **[opinion]** The old eligibility rule (the Arm 1 scenarios with low = high: 17, now 16 after the S29 reissue) is model-specific,
    because "resolved" differs by model. Conditioning on it would bias comparisons.
  - The old eligible-set v3 counts (16 scenarios after the S29 reissue) remain the v3 verification
    targets.
  - Results are also reported for the subset resolved in each model (descriptive).
- **Arms:** Arm 2 primary, Arm 1 sensitivity.
- **Baseline per model:** that model's own unperturbed output. All outcomes are within-model changes.

| Family | Operation | Cells |
|---|---|---|
| F1 missing signal | One signal set to M | Each S/S0 cell, one at a time |
| F2 missing dimension | All signals of one dimension set to M (NA stays NA) | D1, D2, D3, D4 (D4.1, D4.2, D4.3), D5, D6; one dimension at a time |
| F2-fleet | As F2, applied to **all 30 scenarios at once** | One dimension at a time (for example, "no telemetry anywhere" = D3) |
| F3 assumed-normal → missing | (a) one A cell to M at a time; (b) all A to M at once (= Arm 3) | A cells |
| F4 value shift | (a) degraded: range [v−25, v+25] clipped; (b) incorrect: point v+25 (over-reporting) and v−25 (under-reporting), each only if within 0..100, reported separately | S cells |

The table above applies to v3 and B2, which use the signal inputs. **Dimension-level versions used for
cross-model comparison [opinion; accepted by the researcher 2026-11-11 as written: all assumed-normal
inputs of one dimension set to unknown together; all supported inputs of one dimension shifted together,
plus or minus 25 on 0-100 and plus or minus 2 on 0-9]:**

| Family | Cross-model operation at dimension level |
|---|---|
| F2 | As above (all signals of the dimension to M) |
| F2-fleet | As above |
| F3-dim | All A cells of one dimension to M at once (v3, B2). NHIMG: the reverse operation of 11.2a, applied to all U cells of one factor |
| F4-dim | All supported cells of one dimension shifted together, by +25 or -25 (v3, B2); all coded cells of one factor shifted by +2 or -2 (NHIMG) |

The single-cell versions (F1, F3a, F4 per cell) are v3 and B2 detail only.

### 11.2a NHIMG-based model: equivalent operations (P-027)

The NHIMG inputs are card codes (`nhimg-card-scores.md`), so each family needs an equivalent
operation on factor codes. Alignment uses only the **deciding-part linkage** (`nhimg-card-scores.md`
2.7). That linkage ties each part of a guide factor definition to the v3 dimension that covers the
same subject:

| Linked part | v3 dimension |
|---|---|
| Impact privilege part (Ctrl, W, R) | D4 |
| Impact criticality C | D6 |
| Impact sensitivity S | D6 |
| Exposure mech, share | D1 |
| Exposure store, reach, net, trust | D5 |
| Age | D1 |
| Ownership | D2 |
| Usage use | D2 |
| Usage unused | D4 (D4.3) |
| Usage anom | D3 |
| Usage human | D1 |

No factor value is ever computed from a signal.

| Family | v3 / B2 operation | NHIMG-based equivalent [opinion, frozen] | Unit of exposure |
|---|---|---|---|
| F1 missing signal | One S/S0 cell → M | **F1-N:** one coded (non-U) factor → U. For impact: one non-U part (Ctrl/W/R as a block, C or S) → U, and impact is recomputed mechanically | Each coded factor or impact part |
| F2 missing dimension | All signals of Dx → M | **F2-N(Dx):** every impact part linked to Dx → U (recompute impact). Every likelihood factor whose deciding part is linked to Dx → U. **Primary "any" rule:** U if any of its deciding parts is linked. **Sensitivity "all" rule:** U only if all of them are. Example: "no telemetry" (D3) makes usage U on cards whose usage rests on [anom] (S12, S13, S15); usage stays coded where it rests on [use] or [unused] | Card × dimension |
| F2-fleet | F2 on all 30 cards at once | F2-N(Dx) on all 30 cards. Extra pre-declared NHIMG variant **"no activity data"**: D2-use and D3 together, so usage → U everywhere it is coded from [use] or [anom] | Dimension |
| F3 assumed-normal → missing | A → M, (a) one at a time, (b) all at once | **Not applicable as stated:** the NHIMG coding has no A cells. **F3-N (reverse):** U → the factor's Low point (exposure 1, age 1, ownership 1, usage 2), and impact U parts → their lowest values. (a) one at a time; (b) all at once. This measures the same contrast (assumed normal vs unknown) from the other side | U cells |
| F4 value shift | ±25 on S cells | **F4-N:** ±2 points on a coded integer (impact parts on their own scale, then recompute), clipped to 0..9. (a) degraded = range [s−2, s+2]; (b) incorrect = s+2 and s−2 separately. Sensitivity: ±1 band (Low/Medium/High points) | Coded cells |

Consequences, stated before running (facts about the design):
- **Coarser unit:** the NHIMG model has 5 factors (impact with 3 parts) against v3's 17 signals.
  F1-N therefore removes more information per operation than F1. Cross-model comparison uses
  **per-exposure rates within each model**, never paired cells.
- **G3** (assumed-normal vs supported cells) cannot be evaluated the same way in the NHIMG model,
  because F3-N reverses the direction. G3 is therefore classed in advance as **at most "partial"**
  (v3 and B2), and the NHIMG F3-N result is reported descriptively beside it.
- **G5** (F1 vs F4b on the same cell) is evaluated within each model on its own cells.
- The 11.4 limit sentence now also covers the **input coding**: "generic" means robust to two
  coding paths and three aggregation rules. It does not mean robust to the cards themselves, the
  decision policy or the range construction.
- **Check of the F2-N rule:** for the H10 reduced cards (11.6), the independent coder also re-codes
  each reduced card with the frozen rubric. The agreement between the mechanical F2-N codes and the
  re-coded ones is reported (kappa per factor).
  - **Update 2026-11-11:** the paired reduced-card test is not used in the pilot (11.6 item 3), so no
    reduced cards exist and this check is not available. Stated as a limitation: the mechanical F2-N
    rule is unchecked against re-coding in the pilot.

### 11.3 Outcomes (per perturbation, per model)

- **Policy-dependent:**
  - **decision change** (any; and direction, using the order LOW < MONITOR_REMEDIATE < INVESTIGATE <
    HIGH < CRITICAL);
  - **gap flag change** (opened or closed).
- **Policy-free:**
  - **low-level change**;
  - **high-level change**;
  - **range width** (high − low levels) and its change.
- **Queue:** the scenario's rank displacement |Δrank| under the model's rank key, and change in
  membership of the top 10. For F2-fleet: Kendall tau-b between the baseline and perturbed 30-scenario
  queues, and top-10 overlap.
- Rates are given per unit of exposure (per-exposure, P-013), never as raw counts. For cross-model
  claims the unit is the dimension or factor (11.2).

### 11.4 Cross-model "generic patterns": defined now

A **pattern** is one of the pre-declared claims below. Each claim is evaluated separately in each model,
with a scenario-cluster bootstrap (B as in section 6) that is paired across models on the same resampled
scenarios.

| Id | Claim template |
|---|---|
| G1 | Under F2, missing unit X changes decisions more often than missing unit Y. Evaluated within each model on its own units (15 pairs in v3 and B2, 10 in the NHIMG-based model); the cross-model statement compares the ordering and size of the per-unit rates, using the linkage in 11.2a only to name matching units |
| G2 | Under F2 (and v3 F1 as detail), missing evidence moves decisions upward more often than downward |
| G3 | Under F3-dim, the decision-change rate differs from the F2 rate for the same unit, with the direction reported. Single-cell F3a and F3(b) (all A at once) are reported beside it, descriptively |
| G4 | Under F2-fleet, the unit whose absence lowers queue tau-b the most is the same unit (by the linkage) |
| G5 | For the same unit, F2 (missing) changes the decision more often than F4-dim (wrong by one step) |
| G6 | Under F4-dim, under-reporting changes decisions more often than over-reporting, or the reverse (direction reported) |

Classification rule:
- **Generic:** the claim holds, in the same direction, in **all three models**:
  - the 95% CI of the effect excludes 0; and
  - the point estimate is at least the minimum effect size e. **e: DEFERRED: to be set before expert
    ratings are seen; otherwise exploratory** (researcher, 2026-11-11; my earlier suggestion was an
    absolute difference of 0.10 in rates **[opinion]**). Perturbation results do not use expert ratings,
    but e should also be set before any perturbation output is seen; if it is set after, every
    "generic" label is exploratory [opinion]; and
  - the claim also holds on a **policy-free** outcome (the high-level or low-level change in place of the
    decision change).
- **Policy-driven generic:** holds in all three models on decision outcomes but not on policy-free ones.
  The pattern then comes from the shared decision policy (for example, the INVESTIGATE floor), not from
  how evidence is scored.
- **Partial:** holds in exactly two models. Reported with the structural feature that the third model
  lacks. (How partial patterns are reported was deferred with e; this text stands until the researcher
  sets it, under the same DEFERRED label.)
- **Model-specific:** holds in one model only.
- **Structural:** implied by a model's definition, listed **before running**:
  - ~~D6 has no effect in the NHIMG-based model~~ and ~~D4.3 alone moves NHIMG usage only to
    Medium~~: **withdrawn 2026-11-11**. Impact now includes criticality and sensitivity (P-025), and
    the crosswalk is gone (P-026);
  - NHIMG: the human-use and compromise overrides cannot fire on S01-S30 (HUMAN = ns, COMP = no on all
    cards);
  - NHIMG: ownership is U on 27 of 30 first-pass codes, so the "at least Medium" floor applies there.
    This is a coding fact, to be rechecked on the adjudicated codes;
  - NHIMG: F2-N(D6) can move impact only where C or S decides a channel;
  - one high-signal compensation in B2;
  - v3 single-unknown saturation of the upper bound.

  Structural results are reported, never counted as findings.
- **Contradicted:** a CI excludes 0 in opposite directions in two models.

Further rules:
- **Multiplicity:** Holm across the G1-G6 family within each model. "Generic" needs the Holm-adjusted
  result in all three.
- **Pre-stated limit [opinion]:** "generic" means robust to the aggregation choice (MAX vs partial
  average vs full average). It does not mean robust to the elements all three share: the input coding,
  the 25-point scale, the range construction and the decision policy. The paper must say this
  wherever it uses the word.
  - **Amended 2026-11-11 (P-027):** the NHIMG model now has its own coding path. "Generic" therefore
    also spans two coding paths, but it is still not robust to the cards themselves, the decision
    policy or the range construction (see 11.2a).
- **Not enough information** in models: there is no NEI output. The analogue is the gap flag and range
  width; NEI handling for experts is as in section 4.

### 11.5 Test sets

- **S01-S30** is the primary perturbation set (development data; behavioural results only).
- **NHIMG "10 scenarios":** **[evidence-backed]** not published.
  - The Top 10 page lists 10 risks, each mapped to an OWASP NHI risk and illustrated by named breaches.
    It has no scores or scenario cards.
  - The scoring guide scores one worked example.
  - Proposal (P-023): do **not** build a test set from NHIMG pages for validation. Three reasons:
    1. the risk taxonomy and examples were chosen by the NHIMG model's authors (a bias toward that
       model);
    2. every example is a real breach, so the set has known positives only: it can estimate
       sensitivity, not specificity;
    3. cards written by the design team are not held out.
  - **Replaced by the gap cards (section 12):** up to 6 test-only cards from primary public disclosures,
    written by the design side, with no expert review. The earlier optional coverage set (up to 10 cards,
    written outside the design team) is not pursued.
  - **Researcher decision 2026-11-11 (P-024):** nhimg.org material is not used to judge or validate
    the models.
  - **Known-breach coverage (P-028):** `nhimg-breach-coverage.md` maps the 10 NHIMG risks to S01-S30.
    The result: 6 covered, 3 partly covered (NHI1, NHI3, NHI4) and 1 not covered (NHI10). The gap cards
    for the uncovered and partly covered risks are described in section 12.
- **OWASP NHI Top 10 mapping of S01-S30**, from card text only, by the research-modeler. This is a draft
  coding **[opinion]** for independent coders to check (P-010), with no outputs consulted:

| OWASP NHI (2025) | Primary in | Secondary in |
|---|---|---|
| NHI1 Improper Offboarding | S06, S08, S10 | — |
| NHI2 Secret Leakage | S03, S05, S15, S21, S22 | S02, S23, S24 |
| NHI3 Vulnerable Third-Party NHI | — | S08 |
| NHI4 Insecure Authentication | — | S04, S19 |
| NHI5 Overprivileged NHI | S12, S14, S16, S17, S18, S20, S25, S27, S28, S29, S30 | S06, S10, S13 |
| NHI6 Insecure Cloud Deployment Configurations | S19, S23 | — |
| NHI7 Long-Lived Secrets | S02, S07, S09 | — |
| NHI8 Environment Isolation | S26 | S10, S18 |
| NHI9 NHI Reuse | S04 | — |
| NHI10 Human Use of NHI | — | — |
| No clean fit (behavioural or benign) | S01, S11, S13, S24 | S12: OWASP Agentic ASI03 fits better |

  Descriptive fact from this draft: NHI5 dominates (11 primaries), and NHI3, NHI4 and NHI10 have no
  primary scenario. The study therefore cannot say anything about missing evidence for those risks.
  It also cannot test the NHIMG human-use override, which is not implemented anyway.

### 11.6 How expert data enters (validation, never tuning)

1. **Frozen first.** All three models, their variants and this amendment are committed and tagged
   before any expert rating arrives. Nothing in any model is changed in response to expert data. The
   NHIMG guide's "calibration" step is **not** performed in the primary analysis. If it is ever run, it
   is labelled exploratory and evaluated only on held-out cards.
2. **Base decisions.** Sections 2-7 apply to each model.
   - H1 is computed for each model.
   - H2 is replaced by **H2-A1**: the three pairwise model comparisons (QWK with the expert
     consensus; paired cluster bootstrap; Holm across the 3 pairs; two-sided). There is no prior claim
     that v3 is best.
   - B1 and the worst-case views are secondary comparators.
3. **Evidence level and model-expert fit (H10, revised 2026-11-11 by the researcher's design).**
   - **Replaced:** the paired full/reduced-card test (each expert sees a full or a reduced version of
     the same card) is **not used in the pilot**. With 3 experts per scenario it could not give 3 raters
     per version. The earlier text is withdrawn from the pilot; it is the design for future work.
   - **Pilot design:** every card is shown once, as defined, with full or partial evidence. Experts rate
     it as shown. Model-expert fit (primary outcome, QWK and AC2; secondary, decision-level agreement) is
     computed separately for **full-evidence** and **partial-evidence** cards, and the comparison is
     made **across cards**: the difference in fit (partial minus full) with a scenario-cluster bootstrap
     CI. Descriptive; no test of equivalence.
   - **Classification of cards as full or partial evidence:** DEFERRED: to be set before expert ratings
     are seen; otherwise exploratory (Q33). The rule must use card text only, never model output.
   - **Limitation (confirmed by the researcher):** the across-card comparison mixes evidence level with
     scenario content. The claim is limited to "the model agrees with experts on partial-evidence cards
     about as often as on full-evidence cards". The causal claim that removing evidence changes model and
     expert decisions in the same way is **not made**; it is named as future work for a larger panel.
   - With 30 cards split into two groups, the CI of the difference will be wide [opinion, from the
     sample-size note in section 1]; "about as often" is then reported with that CI, not as a tested
     equivalence.
4. **Defensible decisions (reporting rule).** A decision is reported as **triangulated** when:
   - all three models agree on it at baseline;
   - it is unchanged under F1 for every supported cell in v3 and B2, and under F1-N for every coded
     factor in the NHIMG model; and
   - (after expert data) it matches the expert consensus.

   Decisions that hold in only one model, or that flip under one-cell missingness, are reported as
   **fragile**. They are listed by which evidence would settle them (the F1 cells that flip them). This
   is the output that IAM and security teams can use: which missing fact to collect first. **[opinion]**
   on usefulness; the definitions are fixed now.
5. Verification remains separate: per-model hand-computed tests, Java reproduction of the reference
   outputs for v3, and property tests (monotone bounds) for all three.

### 11.7 Unknown-rule swap (pre-declared sensitivity, appendix only)

Each model keeps its **own** unknown rule as the primary. This run swaps the rules to see whether any
cross-model pattern depends on them. **Accepted by the researcher 2026-11-11 as written below**; a written
spec proposal is still needed before the java-implementer builds the switch.

| Run | Rule applied | Operationalisation [opinion; accepted 2026-11-11] |
|---|---|---|
| v3 with the NHIMG rule | An unknown likelihood input has a low end of at least Medium | In v3, if any likelihood-side input of a card is unknown (M, or a range that reaches below it), the low end of the likelihood is raised to the Medium level if it is lower. The high end, the impact side and all other rules are unchanged |
| NHIMG-based with the v3 rule | An unknown starts at the bottom of the scale | An unknown likelihood factor has a low point of 0 instead of 3. The high point (9) and the impact rules are unchanged |

- Both runs use the 30 scenarios, the dimension-level families (11.2), and the generic-pattern rules
  of 11.4. They are **sensitivity runs**: they never replace a primary result and are not used to pick a
  model, a rule or a configuration.
- **Reporting:** one sentence in the main report that says whether each cross-model pattern still holds
  under a common unknown rule. The full tables go in an appendix only.
- The swap is declared now, before any output of either run exists. Its exact code form is set by a
  written spec proposal that the researcher approves before the java-implementer builds it. No change
  is made to v3 or to the NHIMG-based model by this run: it is a switch that is off by default.

## 12. Test-only gap cards and the breach-analogue tag

### 12.1 Gap cards

- **What:** up to 6 cards (G01-G06; four written, three in use, see `gap-cards.md`) from **primary public
  breach disclosures**, for breach risks that S01-S30 cover only partly or not at all. Each card is written
  without model terms, rule names, scores or levels, in the eight-field card template.
- **G04 dropped (researcher, 2026-11-11):** it describes a human administrator account, not an NHI. The
  cards in use are G01, G02 and G03. "Machine credentials surviving offboarding" is **uncovered** and is
  reported as uncovered. G04's text stays in `gap-cards.md` for traceability only.
- **Status:** **test only.** There is no expert review of these cards. No validation claim and no
  expert-agreement claim may rest on them. They were written by the design side, so they are **not
  held-out data**. They are never pooled with S01-S30 in any estimate, test or confidence interval.
- **Allowed uses (pre-declared):**
  1. **Model behaviour:** each model's output on each card (levels, ranges, decision, gap flag).
  2. **Perturbation behaviour:** the dimension-level families (11.2) applied to the gap cards, reported
     descriptively and separately.
  3. **Known-breach sanity check (rule accepted by the researcher 2026-11-11):** for each model, count
     how many gap cards are rated High or Critical. Primary rule: the **lowest** value of the risk level
     range is High or above (the model's own decision rule). Secondary: the upper bound is High or above.
     Report counts out of the number of cards in use (out of 3), for v3 Arm 2 and Arm 1, the NHIMG-based
     model and the weighted-average model. Counts only: no confidence interval, no test, no threshold for
     "pass" and no validation claim.
- **Reading the sanity check [opinion]:** a card that is rated below High is a prompt to look at why (a
  coding choice, a rule, or a real model limit). It is not evidence that the model is wrong, because the
  cards omit the breach event and describe only the condition. A card rated High or above does not
  show that the model recognises breaches.
- Coding follows the same frozen rubrics and coders as S01-S30. Nothing in a card or its coding is
  changed after any model output on it has been seen.
- Wording: "verification" and "behaviour" only. The word "validation" is not used for this set.

### 12.2 Breach-analogue tag

- A **tag** marks cards that resemble a real breach. It is used **in analysis and write-up only**. It is
  never shown to experts, in the card text, the title, the order or the instrument.
- **Researcher response 2026-11-11:** the mechanical rule below is the **primary** rule, to be revisited
  later. Any revised rule is reported as a **secondary** split; if it is set after any rating is seen, it
  is exploratory. The mechanical rule stays primary in every case.
- **Tagging rule [opinion, fixed before expert data]:** an S01-S30 card is tagged if the breach
  coverage table (`nhimg-breach-coverage.md`, section 3) names it as matching one of the ten risks, in
  the "Covered" or "Partly" rows. By that rule 22 cards are tagged (S02-S10, S14, S16-S23, S25, S26,
  S28, S30) and 8 are untagged (S01, S11, S12, S13, S15, S24, S27, S29). The mapping itself is a draft
  by the research-modeler and is to be re-coded independently before expert data are analysed. Gap
  cards are tagged by construction.
- **Reporting:** model-expert agreement (primary outcome, QWK and AC2) is reported **separately for
  tagged and untagged cards**, each with a scenario-cluster bootstrap CI, beside the pooled result.
  With 8 untagged cards the untagged estimate is descriptive only and is labelled so. No claim of a
  difference between the groups is made without a CI for the difference.
- The tag is not an input to any model, and is not used to choose a configuration.

## 13. What the researcher still has to settle before the plan is frozen

Plain-language list, in the order I recommend. Each item has its own entry in the decisions log (proposed
only) and an entry in the open-questions list.

1. What claims the study can make at all (pilot only, or a held-out set as well).
2. Who the independent coder is, and when.
3. How many experts rate each card, and how they are recruited.
4. Whether the review instrument and the ethics process are independent of any employer.
5. The margin for "not meaningfully worse than a typical expert".
6. The agreement level below which experts cannot be treated as a reference, and the other fixed
   numbers (resampling count, tie rule, majority rule).
7. The minimum size of a difference that counts as a "generic" pattern, and how to report a pattern
   that holds in only two models.
8. How large the reduced-card perturbation test is.
9. The rule for the breach-analogue tag.
10. The dimension-level definitions for cross-model perturbation.
11. The exact form of the unknown-rule swap.
12. Whether to keep the departed-employee gap card, and the sanity-check rule.
13. Two model details to settle before any model is frozen: the S29 least-privilege value and the
    wording of the lowest-and-highest-results rule.
14. Approval and freezing: accept the plan documents, commit and tag before any expert data arrive.

**Where each item stands after the researcher response of 2026-11-11** (as recorded in the decisions log;
formal status marking is the researcher's):

| Item | Researcher response | Where in this plan |
|---|---|---|
| 1 Claims | Pilot only; revisit later; held-out amendment route kept open | 0 |
| 2 Coder | AI first pass plus researcher; 0.60 cut-off applied once expert scores are in for all scenarios | 1.1 |
| 3 Experts | 3 per scenario | 1.6 |
| 4 Instrument and ethics | Employer-affiliated raters from different teams allowed, shared employer a limitation; rating tool and ethics sign-off **open and blocking** | 1.2 |
| 5 Margin | DEFERRED: to be set before expert ratings are seen; otherwise exploratory | 2 (H1), 7 |
| 6 Reliability threshold | DEFERRED, same label; other fixed numbers as written (Q32) | 3, 7 |
| 7 Pattern size | DEFERRED, same label | 11.4 |
| 8 Reduced-card test | Replaced by the across-card full/partial-evidence comparison, limited wording confirmed | 11.6 item 3, 7 |
| 9 Tag rule | Mechanical rule primary; revisit later; any later rule secondary | 12.2 |
| 10 Dimension definitions | Accepted as written | 11.2 |
| 11 Unknown-rule swap | Accepted as written; spec proposal still needed before it is built | 11.7 |
| 12 Gap card G04, sanity check | G04 dropped; sanity-check rule accepted | 12.1 |
| 13 S29, R11 | S29 D4.3 = R15 partial range (floor 25, ceiling open), rerun done, not yet committed; R11 option A done | 5.1 |
| 14 Approval | Approved in session with a partial freeze; tag after the four pre-tag tasks (top of this file) | header |

## 14. Change log (2026-11-11, research-modeler; only place decision IDs appear for these edits)

| Change | Where | Decision |
|---|---|---|
| Draft-shown expert arm removed; experts rate cold; anchoring hypothesis withdrawn (label kept); "no-draft" wording removed throughout; reference to the rejected randomisation proposal removed from section 1 | 1.2, 2 (H5), 3, 4, 7, 10, 11.6 | R-1; P-002 Rejected |
| Dimension (v3) and factor (NHIMG-based) as the unit of cross-model comparison; signal-level v3 results are detail only; rates not case-by-case; each model reports a range under its own unknown rule; dimension-level definitions of F3 and F4; G1 to G6 restated on units | 11.2, 11.3, 11.4 | P-030 as amended |
| Unknown-rule swap added as a pre-declared sensitivity run; one sentence in the main report, full results in an appendix | 11.7 | R-5 |
| Test-only gap cards (up to 6; four written) with no expert review, no validation claim, sanity-check rule; optional coverage set from earlier proposal replaced | 11.5, 12.1, 7 | P-031 as amended; P-024; P-028 |
| Breach-analogue tag hidden from experts; agreement reported separately for tagged and untagged cards | 1.2, 3, 12.2 | R-2 |
| List of decisions to freeze the plan | 13 | P-032 to P-043 (Proposed) |
| "Verification" and "behaviour" used for gap-card and implementation results; "validation" reserved for expert agreement | 12.1 | P-006 |
| Header: approval in session with partial freeze, four pre-tag tasks, DEFERRED label, no contact with raters until tool and ethics settled | header | Researcher response 2026-11-11 (plan documents) |
| Study declared a pilot; held-out amendment route kept open | 0 | Researcher response on P-032 |
| Pilot coders = AI first pass plus researcher (R-3 safeguards); 0.60 weighted-kappa cut-off fixed now, applied once expert scores are in for all scenarios; outside coder before any non-pilot claim | 1.1 | Researcher response on P-033; R-3 |
| Employer-affiliated raters from different teams allowed; shared employer a stated limitation; rating tool and ethics open and blocking; "public-facing recruitment, no employer instrument" wording removed | 1.2, 7 | Researcher response on P-035 |
| 3 experts per scenario, with stated consequences for the leave-one-out reference and the NEI rule | 1.6 | Researcher response on P-034 |
| Margin delta DEFERRED (to be set before expert ratings are seen; otherwise exploratory); exploratory wording row added | 2 (H1), 7 | Researcher response on P-036 |
| Reliability threshold DEFERRED, same label; other fixed numbers kept as written | 3, 7 | Researcher response on P-037 |
| Generic-pattern size e and partial-pattern reporting DEFERRED, same label | 11.4 | Researcher response on P-038 |
| Paired reduced-card test replaced by the across-card full/partial-evidence comparison; confirmed limited wording; causal claim named as future work; F2-N re-coding check unavailable in the pilot | 11.6 item 3, 11.2a, 7 | Researcher response on P-039 |
| Mechanical tag rule primary; revisit later; any later rule secondary (exploratory if after ratings) | 12.2 | Researcher response on P-040 |
| Dimension-level perturbation definitions marked accepted as written | 11.2 | Researcher response on P-041 |
| Unknown-rule swap marked accepted as written; spec proposal still required | 11.7 | Researcher response on P-042 |
| G04 dropped; offboarding of machine credentials uncovered; sanity-check rule accepted; counts out of 3 | 12.1 | Researcher response on P-043 |
| S29 D4.3 coded as an R15 partial range (floor 25, ceiling open); the java-implementer's rerun output is cited (agreement with Report 5 labels 20 to 21/30 Arm 1, 19 to 20/30 Arm 2, from a coding choice, not tuning); final once committed | 5.1 | Researcher response on P-004 |
| R11 wording fixed in the spec (option A, wording only) | 5.1; `SPEC_v3.md` section 4 step 3 | Researcher response on P-009 |
| Status table for the section 13 items | 10, 13 | Researcher response 2026-11-11 |
| Model scope statement added: exposure conditions only; suspected or confirmed unauthorized use is an incident, outside the models; misuse wording neither scored nor coded as unknown; S02 D5.2 stays Missing (also added to `SPEC_v3.md` section 2, with a note that D5.2 anchors are not in the spec) | 0 | Researcher ruling on Q34 and model scope |
| Perturbation figures updated for the S29 reissue (16 scenarios; decisions changed 34/77, 23/77, 30/134); critique CIs flagged for recomputation | 6, 11.2 | Researcher response on P-004 (data reissue) |

---

## Amendment, 13 November 2026, made after first results were seen

_Written 2026-11-13 (late) by research-modeler, at the researcher's instruction, from the researcher
responses recorded in `DECISIONS.md` ("Researcher responses to the coverage-completion proposals",
2026-11-13 late). The full design is in `docs/research/coverage-completion-proposal.md`. **No earlier text
of this plan was edited**; where this amendment changes an earlier rule, the earlier text stays as the
pre-registered version and both are reported. Formal status of every source decision is still the
researcher's to mark; none is marked Accepted here._

**Glossary (IDs appear only in this glossary and in the "Source decision" column).**
- **v2**: the earlier weighted model (`RiskCalculatorV2` / `DecisionEngineV2`), now a study model.
- **B1** privilege-only baseline; **B3** worst-case-on-unknowns baseline (primary variant only; the
  variant that also takes assumed-normal as 100 waits for Q11).
- **MSE**: minimum sufficient evidence (the smallest set of kept evidence that still gives the model's own
  full-evidence result).
- **Row statuses**: T tested; NO structural no-op; NA structurally not applicable; DG degenerate.
- **Crosswalk X1 / X2** and **policy D-a / D-c**: defined in the proposal file, sections 3 and 4.
- Source decisions: P-048 (expert-data deviations), P-051 to P-057 (coverage completion), Q38 (NHIMG
  override flags), Q57 (v2 and the generic-pattern rule), Q59 (v2 written contract).

### A. Standing of this amendment (read first)

1. **Made after first results were seen** [evidence-backed]. Before these choices were fixed, the
   following had been produced and read by agents (not by the researcher, except the expert-agreement
   figures): the three-model first pass, the unknown-rule swap runs, the expert-agreement analysis, and
   critiques that quote output. Every change below is therefore a dated post-hoc deviation under section
   9, and every table it produces carries the label **"added after first results were seen"**.
2. **Earlier dated events this amendment builds on** (recorded in `DECISIONS.md`, 2026-11-13 late):
   - the researcher chose to run the expert analysis on the current expert file before finishing their
     own coding and before setting the three deferred numbers. That is a blinding deviation;
   - on the researcher's instruction, an extra swap reporting run paired "v3 with the NHIMG rule" with the
     NHIMG variant that uses a likelihood-level floor (N-S3), plus touched-card counts. That run is
     reporting only; the pairing proposal itself is still awaiting formal status.
3. **What is exploratory** [evidence-backed from the plan's own rules]:
   - **any result that uses one of the three deferred numbers**: the non-inferiority margin, the
     expert-reliability (alpha) threshold and the minimum effect size e of a generic pattern. All three
     are still unset, and expert ratings and model outputs have already been seen, so any later value
     makes the dependent results exploratory. This includes every "generic", "partial" or
     "policy-driven generic" label, in both the three-model and the four-model classification;
   - **any comparison with the current expert file** (`nhi_calibration_answers_v5.csv`). Its risk and
     action were derived by v3's aggregation, and the experts saw and mostly kept v3-aligned drafts. Every
     such figure, for every model including v2, is "agreement with anchored, v3-aggregated responses;
     exploratory". It is never called validation, and H1 and H2 are not tested on it;
   - the MSE comparison (item 7 below) uses none of the deferred numbers. It is descriptive by design, not
     a test.
4. **No tuning toward expert agreement or labels.** Every choice below (crosswalk, decision policy, MSE
   rules, flag rule, row statuses) is fixed here before any v2 output and any new MSE output exists.
   - None may be revised after its outputs, or its agreement with experts or labels, are seen. A revision
     is a new dated proposal, and its results are exploratory.
   - v2's weights (0.40 / 0.35 / 0.25 and the within-construct weights) and cut-points (80 / 60 / 40 / 20)
     are taken as written in the code and are not changed.
   - Every MSE target is the model's own full-evidence output, never a label or an expert rating.
5. **Development data.** Every run in this amendment is on S01-S30. Results describe model behaviour
   (verification and behaviour), not correctness. Evaluation claims still need held-out cards or a cold
   expert round.

### B. Changes, each with its reason and source decision

| # | Change | Reason | Source decision |
|---|---|---|---|
| 1 | **v2 written contract.** `RiskCalculatorV2`'s arithmetic governs wherever code comments contradict it (the older comments in `model/Evidence.java` that group privilege under Threat and misconfiguration under Exposure are ignored). The proposal file, sections 2-4, together with the researcher responses, is v2's written contract | v2 had no written specification; overall risk is unaffected by the comment conflict, but construct sub-scores depend on it [evidence-backed] | Q59; researcher response "v2 written contract" |
| 2 | **v2 crosswalk: X1 primary, X2 the only sensitivity.** X1 maps the 17 v3 signals to v2's eight inputs (authentication from D1; behaviour from D3; misconfiguration from D2 and D4.3; privilege from D4.1; sensitive access from D4.2; observed exposure from D5; resource criticality from D6.1; asset sensitivity from D6.2), with the worst signal within each input. Bounds come from two calls of the unchanged calculator on the low and high vectors. X2 (v2's historical card coding) is reported in an appendix. The mean-within-input alternative is not run | X1 keeps v3 dimensions whole and keeps D4.3 on the likelihood side [opinion]. X2 follows how v2's own older cards were coded [evidence-backed]. Interval bounds keep stated floors that native nulls would lose [evidence-backed, test V2-7] | P-051 |
| 3 | **v2 decision policy: D-a primary, D-c secondary.** D-a applies the shared decision policy (SPEC_v3 section 5 with R9) to v2's levels. D-c ("v2 native") uses `DecisionEngineV2` with confidence computed from per-input quality, mapped to the five-level scale as in proposal section 4. The fixed-confidence bypass is not run | Every other model uses the shared policy, so differences come from scoring, not policy; D-c shows how much v2's own decision rules change the picture [opinion] | P-052 |
| 4 | **Full common protocol for B1, B3 and v2.** Each runs through the unchanged signal-model perturbation protocol on all 30 cards and both arms: missing signal, missing dimension, missing dimension for all cards, assumed-normal to missing (per cell, all at once, per dimension), and value shifts (degraded, +25 and -25 separately, per dimension). v2 runs with X1 and D-a; X2 and D-c are appendix rows. For the unknown-rule swap no new run is made: B1 and v2 are NA (no likelihood level), B3 is NO, and the weighted-average model is "not applied" (an earlier ruling) | Researcher scope extension: every model goes through every stress test where the test is defined | P-053 |
| 5 | **Row statuses T / NO / NA / DG on every row of every model, and only T rows in rates.** NO is assigned from the model's input set (the perturbed cells lie outside what the model reads), never from the output not changing. NO, NA and DG rows are left out of numerators and denominators and listed in a separate structural table with counts. "Robust" or "unchanged" may be said only of a unit with at least one T exposure. The applicability table is in proposal section 5.2 | A no-op cannot show robustness; counting it inflates "unchanged" rates [evidence-backed from the definitions; critique 2026-11-13 item 4] | P-053 |
| 6 | **Relabelling of existing no-op rows for v3, the weighted-average model and the NHIMG-based model.** Existing structural no-op pairs (for example NHIMG missing-dimension pairs with nothing linked) are relabelled NO and so leave the existing rates. **The paper and the deck must state:** (a) the four statuses and that only T rows count in rates; (b) that this relabelling is a reporting change made after first results were seen; (c) the rates **before and after** relabelling, side by side | Consistency with change 5; condition set by the researcher ("be explicit about it in the report paper and ppt") | P-053, researcher condition |
| 7 | **v2 added to the generic-pattern model set.** A "generic" pattern (section 11.4) must now hold across four models: v3, the NHIMG-based model, the weighted-average model and v2. The **pre-registered three-model classification is reported beside the amended four-model one**, for every pattern. The paper states that the additive (compensating) style is now represented twice (v2 and the weighted-average model), so a four-model "generic" label is less independent than the count suggests. B1 and B3 stay outside the rule as baseline comparators | The researcher overrode the proposal's recommendation (which was "no", because the rule was fixed for three named models before v2 was added). This amends a rule fixed before results [evidence-backed: section 11.4 text] | Q57; researcher response "generic-pattern set" |
| 8 | **Generalised MSE for all six models.** For each model and arm: eligible cards are the model's own no-gap baseline cards (sets reported per model); two targets (priority floor: low level at least the baseline level; exact category: low and high both equal the baseline level) times two evidence rules (evidence only: assumed-normal cells become missing and are not selectable; assumption inclusive: assumed-normal cells are selectable). Exhaustive search by size; **all tied minimum sets kept**, no tie-break; supersets not assumed sufficient. The NHIMG-based model is searched at factor level (dropped unit becomes unknown), with a pre-declared companion run where an unknown factor's low point is 0. v2 is searched on the 17 signals through X1. No all-30 target is added. **The existing v3 MSE (Arm 1, 16 cards, four definitions) must reproduce exactly** | MSE is the one deep run with no common-protocol counterpart [opinion]. The companion run is needed because the NHIMG unknown low point (3) can make a low-coded factor look unnecessary [evidence-backed, test N-MSE-1] | P-054 |
| 9 | **MSE comparison measure.** Per unit (signal, dimension, NHIMG factor or part): essential rate (unit in every minimum set) and appearance rate (unit in at least one minimum set), each divided by the number of eligible, achievable, non-trivial cards on which that unit is evidenced (selectable). Cards where the unit is not evidenced, trivial cards (size 0) and "not achievable" cards are left out of the rate but counted and listed. Interval (scenario-cluster bootstrap, 10,000 resamples) only where the count is at least 8; otherwise counts only. Cross-model statement: the ordering of dimensions by essential rate, NHIMG named by the linkage. **Descriptive only**: no "generic" label, raw set sizes never compared across models | Raw sizes depend on how many units a model has and how it aggregates [evidence-backed]; normalising by evidenced count follows the per-exposure principle already in the plan | P-055 |
| 10 | **NHIMG override flag rule under evidence removal.** One rule for stress tests and MSE: when a flag's premise factor or evidence is removed, the flag becomes unknown (off in the low vector, on in the high vector). Premises: the leaked-credential flag rests on the exposure factor; the dormant-admin flag rests on the usage factor or the privilege block. The NHIMG baseline is unchanged. **Existing NHIMG perturbation rates change; the paper and deck report them before and after**, as a disclosed change made after first results were seen | Flags held fixed made a removed premise still fire its override [evidence-backed, implementer note on Q38]; one reading for perturbation and MSE keeps the two consistent | Q38 (and Q58); researcher response "NHIMG override flags" |
| 11 | **v3-only deep runs kept as v3 verification, findings reported.** The Report 5 protocol on the 16 single-level Arm 1 cards (missing, degraded and incorrect per signal), dimension removal, influence ranking, v3 MSE and the comparison with Report 5 are not generalised to other models. Cross-model claims rest on the common protocol on all 30 cards. **The paper and deck report the deep-run findings**, labelled as v3 verification and v3-specific results | Their eligibility rule is model-specific, and conditioning on it biases comparisons (section 11.2); the researcher asked that the findings still be reported | P-056, researcher condition |
| 12 | **v2 against the expert file (step 1).** v2 (X1 with D-a primary; X2 and D-c appendix) is added to the expert-agreement analysis with the same rules as the existing run. If the proposal on aligning that analysis with the recorded rulings is later marked Accepted, its rules apply to all six models | Complete coverage; same caveats as the other five models | P-051, P-052; P-048 caveat; P-050 still awaiting status |
| 13 | **Registration.** This section is the dated registration of changes 1-12 | Working rules; section 9 | P-057 |

### C. Reporting rules that follow from this amendment

- Each result table names the configuration (crosswalk, policy, arm, flag rule, unknown-rule companion)
  and carries "added after first results were seen" where it comes from this amendment.
- Where an earlier rule is amended (changes 6, 7 and 10), the earlier-rule result is shown beside the
  amended one, never replaced.
- Exploratory results (section A item 3) are labelled exploratory in the paper, the deck and every table.
- "Verification" means agreement between implementations or with the reference contract; "validation" is
  not used for any result in this amendment.
