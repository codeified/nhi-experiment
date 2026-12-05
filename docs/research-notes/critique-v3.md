# Critique of NHI risk model v3 (Report 6): a skeptical review

**Reviewer stance.** This note reads the model, the data and the results the way a skeptical peer reviewer would. It does not change any code. Each point is tagged:

- **[evidence-backed]**: supported by a number computed from the repository's data, the reference implementation or the run outputs. The number is quoted.
- **[opinion]**: a reasoned judgement that the data here cannot settle.

**What was read.** `docs/nhi-v3-reference/SPEC_v3.md`, the reference pack data (`scenarios_v3_signals.json`, `expected_outputs.json`, `perturbation_expected.json`, `review_cards.json`, `review_drafts.json`), the Report 5 dataset (`src/main/resources/nhi5/scenarios.json`), the `com.nhi.experiment.model3` implementation, and the run outputs in `target/experiment-results/v3` (149 tests passing; 60/60 expected outputs; perturbation totals as specified).

**How the numbers were produced.** The numbers come from ad-hoc analyses run against `reference/nhi_v3_reference.py` and the Java CSV outputs. These analyses are not committed. Every figure can be reproduced from the files named.

---

## Ranked summary (by impact on the paper's conclusions)

| Rank | ID | Issue | Tag | Why it matters for the conclusions |
|---|---|---|---|---|
| 1 | C1 | "Validation" is verification: there is no independent ground truth | evidence-backed | The claim that the model works currently rests on Java reproducing Python |
| 2 | C2 | Circularity: the same team wrote the scenarios, coded the signals, drafted the review answers and adjudicated the labels | evidence-backed | Agreement between model and drafts is guaranteed by construction |
| 3 | C3 | All 10 disagreements with the Report 5 labels are downgrades | evidence-backed (pattern) / opinion (interpretation) | v3 may under-prioritize, and that is a safety-relevant direction |
| 4 | C4 | The INVESTIGATE minimum absorbs uncertainty, so "decision changed" understates the effect of missing evidence | evidence-backed | The robustness and MSE conclusions are partly an artefact of the decision rule |
| 5 | C5 | 71% of input cells are "assumed normal", and the arms vary only D4.3 | evidence-backed | Most conclusions are conditional on untested assumptions |
| 6 | C6 | Each tailored rule changes decisions in only 2–8 named scenarios | evidence-backed (pattern) / opinion ("tuned") | This looks like case-fitting on the development set |
| 7 | C7 | No inferential statistics; runs are clustered by scenario; n = 17 | evidence-backed | The quoted percentages carry wide uncertainty |
| 8 | C8 | Steps 2–4 use only the 17 scenarios without an evidence gap | evidence-backed | The findings exclude exactly the uncertain cases |
| 9 | C9 | The influence ranking mostly reflects how often a signal is evidenced in the dataset | evidence-backed | The "most influential factors" claim is about the dataset, not the model |
| 10 | C10 | R11 makes some ranges wider than the true min/max and treats A inconsistently | evidence-backed | The spec's exactness claim is false in 8 of 60 cases; S21's gap exists only because of R11 |
| 11 | C11 | Several rules and signals almost never fire in the data | evidence-backed | Those rules cannot be supported or refuted by this dataset |
| 12 | C12 | Impact averages ordinal levels, which conflicts with R1 | evidence-backed (spec text) | A methodological objection reviewers will raise |
| 13 | C13 | MAX aggregation of likelihood ignores accumulation | opinion | A face-validity objection |
| 14 | D1–D6 | Data and result inconsistencies (S24 facts changed, S29 coding, titles, arm alignment of drafts, one-sided "incorrect" tests) | evidence-backed | Each weakens a specific comparison |

---

## 1. Assumptions a peer reviewer would challenge

### C1. The step 1 check is verification, not validation [evidence-backed]

**Claim under challenge:** scoring the 30 scenarios and matching the established decisions shows the risk model works.

- **Against.** `expected_outputs.json` holds the reference pack's own model outputs. Its README says "Results are reference calculations from Report 6". The 60/60 match shows the Java code reproduces the Python code. It says nothing about whether the decisions are right. The Java run report calls this step "validation" (heading in `v3_report.md`); "verification" would be the accurate word.
- **Against.** The only independent-looking labels are the Report 5 adjudicated actions, and v3 agrees with them in **20 of 30** scenarios (Arm 1).
- **For.** Implementation correctness is well established, so an implementation defect is not a plausible alternative explanation for any result:
  - 60/60 expected outputs;
  - the full `perturbation_expected.json`;
  - an independent Python search reproduces all 84 MSE minimum sets and all 48 dimension removals exactly.
- **Test.** An independent criterion: blinded expert labels (see section 4) or, better, outcome data (incidents, red-team findings) for real identities. Report model–criterion agreement with confidence intervals.

### C2. Circularity between scenarios, signal coding, drafts and labels [evidence-backed]

**Claim under challenge:** comparing experts with the model, and the model with labelled decisions, tests the model.

- **Against: the drafts never contradict the model.** The review drafts were mapped onto the model's own components using the spec §11 crosswalk (damage = impact, hygiene, exposure). That gives 90 component judgments per arm, and **none contradicts the model**:
  - In Arm 1, 69 equal the model's point value, 5 fall inside the model's range, 10 are "not enough information" where the model has a range, and 6 are "not enough information" where Arm 1 assumes 0.
  - In Arm 2 the fit is perfect: every "not enough information" coincides with a model range, and every point value is the model value or lies inside the range.
- **Against: the drafts read like the rules.** For example, "At least Limited… could be more" (S04, S05) is the R15 partial-range rule written in prose. The drafts look derived from the same coding as the signals, not written independently.
- **Against: the labels come from the designers.** In the Report 5 dataset, 15 labels are marked "USER ADJUDICATED/APPROVED" and 15 "REVIEWED — freeze status pending researcher confirmation". None is frozen. The labels come from the model's designers.
- **For.** The circularity is visible and documented, not hidden, and the expert-review stage has not happened yet, so it can still be designed out.
- **Test.**
  - Have two or more people outside the design team code the signals from the cards alone, and report inter-coder agreement (weighted κ per signal).
  - Run the expert review without showing drafts. If drafts must be shown, randomize experts to see a draft or not and measure the anchoring effect.

### C3. v3 is systematically less severe than Report 5 [evidence-backed pattern; interpretation is opinion]

All 10 Arm 1 disagreements with the Report 5 labels go **down**:

| Change | Scenarios |
|---|---|
| CRITICAL → HIGH | S05, S21, S27 |
| HIGH → INVESTIGATE | S07, S08, S19, S20, S23, S24 |
| INVESTIGATE → MONITOR_REMEDIATE | S29 |

Seven of the ten are evidence-gap cases where the decision follows the low bound.

- **Against v3.** A one-sided shift is what a reviewer will call under-triage. In security, under-triage costs more than over-triage.
- **For v3.** The Report 5 labels are not ground truth (C2), and for some scenarios the card facts changed since labelling (D1). The shift may be a deliberate correction of Report 5's conservatism.
- **Test.** Use a Stuart–Maxwell or Bhapkar test for marginal shift on the paired 30 × 5 table against independent labels. Report under-triage and over-triage rates separately, each with a confidence interval.

### C4. The INVESTIGATE minimum hides uncertainty from the decision [evidence-backed]

Rule R9 sets an evidence-gap decision to the low risk level, but never below INVESTIGATE. INVESTIGATE therefore works as an absorbing state.

- **Evidence.** Making every assumed value Missing in Arm 1 opens an evidence gap in **23 of 30** scenarios, and in all 23 the high bound is Very high. Yet the decision changes in only **2 of 30**.
- **Consequences.**
  - "Decision changed" (steps 2–3) mostly records the move to INVESTIGATE.
  - The priority-floor MSE of 2–3 signals partly reflects the low-bound rule, not how much evidence the decision needs.
- **For the rule.** It is an explicit and defensible policy: act on what is known, and investigate the rest.
- **Test.** Report the upper bound and range width as outcomes, not just the decision. Simulate the queue: does rank order inside the evidence-gap queue, which the spec says is set by the upper bound, match expert priority?

### C5. "Assumed normal" carries most of the model's input [evidence-backed]

- In Arm 1, **362 of 510** input cells (71%) are A; only 115 are evidenced (S or S0).
- The arms differ only in D4.3 (16 of 30 cards say "Access needed: Not stated").
- Exact-category MSE, assumption-inclusive, needs a median of **14 of 17** signals: for 10 of the 17 scenarios the exact level depends on nearly every assumed value staying 0.
- **For.** Assuming normal for undescribed facts mirrors how analysts read incident descriptions, and Arm 2 shows the D4.3 assumption matters.
- **Test.** Add an Arm 3 in which every A becomes M (above: 23/30 gaps). Add an Arm 4 that replaces A with elicited base rates, so each identity gets a probability per level. Report how far each conclusion survives.

### C12. Averaging ordinal levels conflicts with R1 [evidence-backed from the spec text]

R1 says levels are "ordinal… never summed". R5 computes `ceil((capability + consequence) / 2)`, which is arithmetic on ordinal codes. A reviewer will point out the inconsistency.

- **For.** On five levels the average acts as a lookup table and is monotone.
- **Test.** Restate R5 as an explicit 5 × 5 impact table (as the risk matrix already is), and compare it with an expert-elicited impact table.

### C13. MAX aggregation of likelihood ignores accumulation [opinion]

Likelihood is the maximum over 13 signals (plus escalated D3). An identity with five independent Moderate weaknesses scores the same as one with a single Moderate weakness. Many practitioners would rate the first higher.

- **Test.** Use minimal-pair vignettes (one weakness vs several at the same level) and ask experts for paired preferences; a sign test is enough.

---

## 2. Rules that look arbitrary or tuned, and an experiment for each

**Overall pattern [evidence-backed].** Every rule changes decisions in only a handful of named scenarios. Each count below is out of 60 scenario-arms, changing one rule from the default:

| Rule (default → alternative) | Decisions changed | Scenarios |
|---|---|---|
| Tailored matrix → NIST Table I-2 | 15 | S05, S06, S10, S12, S13, S21, S24 (both arms), S01 (Arm 2) |
| D4.3 cap 75 → 50 | 7 | S14, S17, S30 (CRITICAL → HIGH), S01 (Arm 2) |
| D4.3 cap 75 → 100 | 2 | S16 (HIGH → CRITICAL) |
| Damage floor on → off | 6 | S25, S26, S27 (HIGH → MONITOR_REMEDIATE in Arm 1) |
| Consequence bound on → off | 8 | S08, S19, S20, S24 (INVESTIGATE → HIGH) |

Rules that each rescue two to four named cases look like development-set fitting.

**Counter-evidence: no sign of tuning to the Report 5 labels [evidence-backed].**
- Across all 24 configurations, the default agrees with the Report 5 labels in 20 of 30 scenarios (Arm 1). Turning the consequence bound **off** gives **24 of 30**.
- Of the 25 single-cell edits to the tailored matrix that keep it monotone, 6 lower agreement and 2 raise it (best: 22).
- The defaults are therefore not fitted to the Report 5 labels. The tailoring, though, moves toward them: across cap, floor, bound and arm, the NIST matrix agrees in 7–16 of 30 and the tailored matrix in 15–24.
- **[opinion]** The likelier story is that the rules were fitted to the designers' judgement of particular scenarios, which C2 says is the same source as the labels.

**Generic experiment for all rules.**
1. Freeze the rules.
2. Have people outside the design team write a held-out set of scenarios (30 or more).
3. Score the held-out set and compare each rule's ablation against blinded expert labels.

Within the current set, a leave-one-scenario-out check asks whether each rule would still have been adopted without the scenarios it changes. This works only if the rationale behind each rule was recorded.

| Rule | What looks arbitrary | Evidence | Experiment |
|---|---|---|---|
| **Matrix tailoring (R7)** | 11 of 25 NIST cells raised, **all upward** | The raised cells hold most low/high vectors in this data, e.g. (L3, I0) 8, (L3, I1) 7, (L3, I2) 9, (L4, I2) 8 | Experts fill in a 5 × 5 matrix independently (Delphi, 2 rounds) before seeing the model; compare the cells with the tailored and NIST matrices; then compare the decisions each matrix produces against blinded scenario labels |
| **D4.3 cap 75** | Why 75 and not 50 or 100? | It binds only where D4.3 = 100 (S16, S17, S20); 50 moves 3 CRITICALs down, 100 moves S16 up | Minimal pairs: identical identities that vary only in an escalation-capable surplus (D4.3 75 vs 100) with no other likelihood signal. Ask whether experts treat "can grant roles" as exposure-equivalent |
| **Damage floor (R13)** | Makes High the minimum whenever impact ≥ High | It changes only S25–S27; without it they fall to MONITOR_REMEDIATE (Arm 1) | Vignettes at impact ≥ High with Very low/Low likelihood: do experts choose High? Also a **prevalence** check: in a realistic estate, how many identities would the floor promote? A floor that is right per case can still flood the High queue |
| **Consequence bound (R14)** | Impact can never exceed consequence | It lowers the low-vector impact in S08, S19, S20, S24. Removing it is the single change that most improves agreement with Report 5 (20 → 24) | Minimal pairs: high capability with consequence unknown or low. The current data **argues against** this rule; the paper should address that directly |
| **Partial ranges (R15)** | "Stated fact sets a floor" | Used in **4 cells** only (D6.1 = [25, 100] in S05, S21, both arms) | Compare R15 with treating the cell as M or as a point at the floor, on the decisions for S05 and S21 and on expert labels. With 2 scenarios this can only be illustrated, not tested; add vignettes |
| **Activity escalation (+25 at D3 ≥ 50)** | Fixed step, threshold 50 | Fires in **S12, S13** only | Vary the step (0, +25, +50) and the threshold; get expert labels on behaviour-only vignettes |
| **R11 (capability not assumable)** | Applies to D4.1 only | See C10 | Ablate R11; report which gaps disappear (S21's does) |
| **Merges (D2.4 → D1.2, D3.4 → D3.2 by MAX)** | Information lost | Not measurable here (the merged signals are coded post-merge) | Code a sample in both schemas and check whether any decision depends on the unmerged signals |

---

## 3. Threats to validity

### Construct validity

- **No outcome criterion (C1) [evidence-backed].** "Risk" is defined by the model and checked against labels from the same designers. Nothing links the levels to the likelihood or impact of real compromise.
- **The decision construct [evidence-backed, C4].** "Decision changed" and the MSE measure the decision rule's sensitivity. That rule has an absorbing INVESTIGATE state, so the constructs measure less than "how much the evidence matters".
- **MSE as "evidence needed" [opinion].** The MSE counts signals, but signals differ greatly in how costly they are to collect. Signal count is a weak proxy for investigation effort.
- **Coding validity [opinion; evidence on who coded is not in the repository].** Translating card prose into anchors (0/25/…/100) is the largest unmeasured step. There is no inter-coder agreement on record.
- **Ordinal arithmetic (C12) [evidence-backed].**

### Internal validity

- **Circularity (C2) [evidence-backed].** The scenarios, rules, signal coding, drafts and labels share authors. The rules were revised from Report 5 to v3 on the same 30 scenarios.
- **Development-set reuse (C6) [evidence-backed pattern].** Each rule affects few, named scenarios, and none of the reported results comes from a held-out evaluation.
- **Selection into the perturbation set (C8) [evidence-backed].** Steps 2–4 use the 17 scenarios with no baseline evidence gap. Fourteen of them are High or Very high (Low: S01, S29; Moderate: S24). The 13 excluded scenarios are the uncertain ones, so robustness is measured only where the model is already confident.
- **Implementation error [evidence-backed, threat ruled out].** Java and Python agree on every output, perturbation total, MSE set and dimension removal.
- **R11 widening [evidence-backed, C10].** The spec says the low and high vectors are "the lowest and highest possible results". Against the true min/max over all completions of the M and R cells (with A held at 0, as defined), **8 of 60** bounds are wider, all where R11 fires: S04, S21, S22 and S23, in both arms. S21's evidence gap, and so its gap flag, exists **only** because of R11; without it, S21 is High–High. In effect R11 treats A as unknown for D4.1 alone, while A means a known 0 everywhere else.
- **A caveat in this repository's own report [evidence-backed].** `v3_report.md` warns that R11 could make a superset of a passing MSE set fail. That is true in principle but was **not observed**: 0 of 606 one-signal supersets fail. The caveat should say so.

### External validity

- **Synthetic, small and designed [evidence-backed for the size; opinion for representativeness].** There are 30 scenarios written to exercise the rules. Real estates are dominated by unremarkable identities, so the prevalence of each cell in the risk matrix will differ. That matters for the floor (queue size) and for the INVESTIGATE minimum.
- **Signal coverage [evidence-backed].**
  - 7 of 17 signals are evidenced in at most 2 of 30 scenarios: D1.3, D2.2, D2.3, D3.1, D3.2, D3.3, D5.3.
  - D3.3 is evidenced in none.
  - The Behavior dimension (D3) is evidenced in 2 of the 17 perturbation scenarios.
  - AI agents appear in one card (S12).
  - The paper cannot make claims about these signals or that identity class.
- **Platform mix [evidence-backed, weak].** The cards mention Azure (8), CI/CD or GitHub (6), Kubernetes (2) and AWS (1). The rest are platform-neutral. Generalization to other estates is untested.

---

## 4. Better statistical methods

### Evidence experiments (steps 2–4)

1. **Report uncertainty and model the clustering [evidence-backed need].** Perturbation runs are nested in scenarios (2–9 missing-signal runs per scenario; 4–13 incorrect runs), so treating them as independent overstates precision.

   | Condition | Decision changed | Wilson 95% CI (runs independent) | Scenario-cluster bootstrap 95% CI |
   |---|---|---|---|
   | Missing | 37/81 = 45.7% | 35.3–56.5% | 30.3–61.4% |
   | Degraded | 24/81 = 29.6% | 20.8–40.3% | 18.1–43.5% |
   | Incorrect | 31/142 = 21.8% | 15.8–29.3% | 15.8–28.0% |

   Use the cluster bootstrap, or a mixed-effects logistic model: `changed ~ condition + signal role + (1 | scenario)`.
2. **Stop ranking signals by raw counts (C9) [evidence-backed].**
   - The influence ranking in `v3_influence_signals.csv` has Spearman ρ = **0.88** with the number of scenarios in which each signal is evidenced. It mostly measures dataset composition.
   - Per-signal rates rest on 1–3 tests for 9 signals.
   - Replace it with a **global sensitivity analysis** over an explicit input distribution: Morris screening or Sobol indices, with inputs drawn from elicited or empirical priors.
   - A uniform-prior probe shows why the prior matters. With uniform inputs, the 13-way MAX saturates, so every likelihood signal scores ≈ 0.005 and the two consequence signals ≈ 0.20. The design must specify realistic priors, and with that caveat the probe supports the qualitative point that the two consequence signals dominate structurally.
3. **Replace worst-case ranges with distributions where possible [opinion].** M = 0..100 gives a worst-case interval. A Bayesian variant, with a prior per signal and posterior probabilities per risk level, would show *how likely* a gap is to resolve upward. That is the quantity the evidence-gap queue actually needs.
4. **Value of information instead of, or alongside, the MSE [opinion].** The expected reduction in decision loss from learning each signal ranks evidence-collection effort directly and accounts for asymmetric costs (C3).
5. **Make "incorrect" tests symmetric (D6).**

### Expert comparison (spec §11)

1. **Pre-register** the hypotheses, the agreement metrics, the acceptance thresholds and the rule for "not enough information", before any responses arrive.
2. **Blind the experts to the drafts and the model (C2).** If drafts are part of the protocol, randomize which experts see them and estimate the anchoring effect.
3. **Use enough raters to measure expert agreement.** With 3–5 experts per card, report **Krippendorff's α (ordinal)** among the experts as the ceiling.
4. **Benchmark the model against that ceiling.**
   - Compute **quadratic-weighted κ** between the model and each expert, plus a leave-one-rater-out comparison: is the model–expert agreement within the expert–expert distribution?
   - Report Gwet's AC2 as well: the levels are skewed toward High and INVESTIGATE, and κ is unstable under skewed prevalence.
5. **Treat "not enough information" as its own nominal outcome.** Compute agreement on it separately (does the model's evidence gap coincide with the experts' "not enough information"?). Don't force it onto the ordinal scale.
6. **Compare components and decisions.** Test damage, hygiene and exposure separately, so a disagreement can be located in the model.
7. **Measure bias, not just agreement.** Use a Stuart–Maxwell test for marginal shift, plus under-triage and over-triage rates with CIs (C3).
8. **Size the study.** With 30 cards, a κ estimate carries a CI half-width of roughly ±0.15–0.25. Report it, and treat 30 cards as a pilot unless a held-out set is added.

---

## 5. Inconsistencies in the data or results

| ID | Finding | Tag | Consequence |
|---|---|---|---|
| D1 | **S24 facts changed between Report 5 and v3.** The Report 5 rationale for HIGH says the SSRF path "disclosed an active, usable… token to an untrusted external requester". The v3 card says "The record does not establish whether an external requester received or used the token." v3 scores it Moderate / INVESTIGATE | evidence-backed | S24 cannot count as a disagreement with Report 5. Every rewritten card needs a facts-changed audit before any Report 5 vs v3 comparison |
| D2 | **S29 D4.3 coding is debatable.** Report 5 chose INVESTIGATE because the cryptographic operations "appear broader than the documented configuration-string requirement". v3 codes D4.3 = 25 ("surplus within the required class"), giving Low / MONITOR_REMEDIATE. Configuration-string read and cryptographic operation invocation are arguably different classes (D4.3 = 50) | evidence-backed (conflict) / opinion (correct code) | A single anchor choice decides one of the ten disagreements in C3 |
| D3 | **The drafts follow Arm 2, but Arm 1 is the primary arm.** In S11, S15, S18, S25, S26 and S27 the drafts say "not enough information" for hygiene, while Arm 1 codes hygiene as a point (D4.3 assumed 0) | evidence-backed | The expert comparison must state which arm it compares against; against Arm 1 these six disagree by design |
| D4 | **Titles out of sync.** All 30 titles in `scenarios_v3_signals.json` are the old Report 5 titles and differ from the card titles in `review_cards.json` (for example S29, "Cryptographic Key Material Extraction Overreach" vs "Messaging service with nonexportable key operations") | evidence-backed | Cosmetic, but with D1 it makes it unclear which version of each scenario a result refers to. Keep one title, plus a card version id |
| D5 | **Spec exactness claim vs R11.** "These are the lowest and highest possible results" is false in 8 of 60 bounds (C10) | evidence-backed | Fix the wording or the rule |
| D6 | **"Incorrect" tests are one-sided at the boundaries.** 142 tests, not 2 × 81 = 162: the 20 signals at 0 or 100 can only move one way | evidence-backed | Under-reporting and over-reporting rates are not comparable; report them separately |
| D7 | **Open spec questions still change outputs.** The machine conditions for the action text (Very high with no exposure; R12 "damage unknown"), the S/A merge tie-break, and the status of `d43` in `expected_outputs.json` are unresolved | evidence-backed (they are unresolved) | The action-text findings (for example S16 and S28 reaching High through the floor alone) are provisional |
| D8 | **The Report 5 labels are not frozen.** 15 are "freeze status pending researcher confirmation" | evidence-backed | Any comparison against them is against a moving target; freeze them first |

---

## Suggested order of work

1. **Before writing the results:** rename step 1 to verification (C1). Freeze the Report 5 labels (D8). Audit the rewritten cards for changed facts (D1). Fix the spec wording on R11 (C10, D5).
2. **Before the expert review:** apply the blinding and pre-registration design (C2, §4). Decide which arm is the comparator (D3).
3. **Cheap analyses on the existing data:** cluster-bootstrap CIs (C7); an all-assumptions-Missing arm (C5); report range width and upper bound alongside "decision changed" (C4); a per-rule ablation table (C6); normalized influence (C9).
4. **Needed for strong claims:** a held-out scenario set written by people outside the design team, and independent signal coding (C1, C2, C6).
