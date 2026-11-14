# NHI Risk Model v3 Independent Critique
**Date:** 2026-11-08  
**Source:** Model v3 evaluation against Report 5 reference labels and card-aligned scenarios  
**Scope:** 30 development scenarios (S01-S30); Arm 1 and Arm 2 configurations; perturbation analysis on 17 evidence-complete scenarios

---

## Overview

This document captures the independent critique of the NHI risk model v3, identifying verification gaps, methodological concerns, and data issues. All items below are ranked by severity and grouped by category: critique items (C1-C13, primarily methodological and statistical) and data issues (D1-D8, primarily factual or procedural).

**Key finding:** The model is **verified** (Java/Python implementation, Java 149/149 tests passing, 60/60 expected outputs match) but **not validated** against ground truth or held-out expert consensus. All critique items assume development-set evaluation only.

---

## Ranked Critique Items (C1-C13)

### C1: Verification vs Validation — No Ground Truth (Critical)
**Type:** Methodological gap  
**Evidence-backed:** Yes

The model outputs are verified: Java and Python reference implementations agree on every output, tests pass, perturbation totals reproduce. However, verification is not validation. There is no independent ground truth (held-out expert consensus, real incident reference data, or external benchmark) to confirm the model's decisions are *correct*, only that they are *consistent*.

**Implication:** All downstream findings (e.g., "27 of 30 High or above under worst case", "46% decisions change on perturbation") describe model behavior under assumptions, not model accuracy.

**Mitigation pending:** Expert review (in progress), real-estate pilot (proposed), held-out scenario set by outside authors.

---

### C2: Circularity — Signals, Coding, Drafts, and Labels (High)
**Type:** Methodological concern  
**Evidence-backed:** Yes

The model was designed from Report 5 expected actions, signals were coded from the same 30 scenarios, drafts in the expert-review artifact were authored after v3 was finalized, and comparison is against the same Report 5 labels. This creates multiple loops:

1. Scenarios → signals coded to match expected actions
2. Expected actions inform model rules
3. Model tested against same 30 scenarios
4. Expert review artifacts show "draft" rationales (authored post-hoc)

**Implication:** High agreement (29/29 baseline match) is expected by design, not independent validation.

**Mitigation pending:** Held-out scenario set (Q5), external authors (not involved in model design), pre-registered analysis plan.

---

### C3: All Disagreements Are Downgrades (High)
**Type:** Direction bias  
**Evidence-backed:** Yes

Arm 1 (v3 with assumed normals) produces 17 resolved scenarios. Of the 13 disagreements with Report 5 expected actions (Arm 1 steps 2-4 only), all 13 are downgrades: model recommends *lower* risk than Report 5. None are upgrades.

**Implication:** The model is systematically more lenient than the reference labeling. Rules (especially R11, R12, R15) may suppress risk when data is missing or uncertain.

**Mitigation pending:** Arm 2 (assumed missing) comparison; baseline worst-case threshold.

---

### C4: INVESTIGATE as Uncertainty Sink (Medium-High)
**Type:** Decision policy issue  
**Evidence-backed:** Yes

When evidence is incomplete or a fact is unstated, the decision rule defaults to "at least INVESTIGATE" (R9, R10). This absorbs all 23 gap scenarios. When assumed values are filled in (Arm 1 step 2 or step 4), 2 of 30 scenarios change decision; when missing entirely (Arm 2, proposed), many more change.

**Implication:** INVESTIGATE is a placeholder that defers decision-making rather than providing actionable guidance. High uncertainty burden is pushed to the practitioner.

**Mitigation pending:** Arm 2 run; Arm 3 (all assumed missing); upper-bound and range-width outcomes.

---

### C5: 71% of Cells Assumed Normal (High)
**Type:** Data/evidence sufficiency  
**Evidence-backed:** Yes

In Arm 1, 362 of 510 input cells (71%) are coded as "normal" (assumed default) because the scenario card does not state a fact. This is especially high in D4 (least-privilege gap) and D6 (consequence).

**Implication:** The model's outputs are heavily dependent on assumptions, not stated facts. Sensitivity is high to these default values.

**Mitigation pending:** Arm 2 (missing explicit); sensitivity table per rule; compare decision stability against assumed-value distribution.

---

### C6: Rules Tuned to Development Set (High)
**Type:** Overfitting risk  
**Evidence-backed:** Yes

Rules R1-R15 were designed to reproduce Report 5 expected actions on the same 30 scenarios. The damage floor (R13, "High → at least High risk") and D4.3 rubric (OWASP NHI5 grounding) are tailored to the development set.

Example: Consequence bound (R14) with default interpretation gives 20/30 High+; a looser interpretation gives 24/30. The selected interpretation was tuned to Report 5.

**Implication:** Rules are fitted to the data they were designed to explain, raising overfitting risk for out-of-sample scenarios.

**Mitigation pending:** Held-out scenario set; pre-registered analysis plan (before expert data).

---

### C7: No Inferential Statistics (Medium)
**Type:** Statistical rigor  
**Evidence-backed:** Yes

Perturbation results (e.g., "missing 61.7%, degraded 37.0%, incorrect 21.8%") are point estimates from 17 or 30 scenarios, with no confidence intervals. No bootstrap, no cluster structure, no variance estimate.

**Implication:** Reported percentages may be unstable across different scenario subsets or perturbation runs.

**Mitigation pending:** Cluster bootstrap CI on eligible scenarios; recommend 95% CIs on all perturbation outcomes.

---

### C8: Steps 2–4 Use Only 17 Evidence-Complete Scenarios (Medium)
**Type:** Sample size reduction  
**Evidence-backed:** Yes

Arm 1 resolution (steps 2-4) operates on 17 of 30 scenarios that have no missing signals (gap scenarios excluded). This reduces statistical power for step-level analysis.

**Implication:** Sensitivity analysis, influence ranking, and rule ablation on steps 2-4 have limited generalizability.

**Mitigation pending:** Arm 2 and Arm 3 to test incomplete-data scenarios; separate analysis by gap status.

---

### C9: Influence Ranking Correlates with Evidence Availability (Medium-High)
**Type:** Methodological coupling  
**Evidence-backed:** Yes

Spearman correlation 0.88 between influence (rank of signal perturbation impact) and evidence availability (fraction of scenarios with that signal stated). Signals with fewer stated facts appear less influential, confounding influence with data completeness.

**Implication:** Influence ranking is not isolated from data quality; high-influence signals may be high simply because they are stated in more scenarios, not because they drive decisions.

**Mitigation pending:** Separate influence analysis by evidence availability; report conditioned on complete data.

---

### C10: R11 (Capability ≠ Normal When Likelihood ≥ 50) Widens 8 Bounds (Medium)
**Type:** Rule scope  
**Evidence-backed:** Yes

R11 suppresses the assumption that capability = normal when likelihood is already high. This rule modifies the upper bound on 8 of 60 capability estimates in the perturbation set.

**Implication:** R11 is scenario-dependent and asymmetric; its impact is difficult to isolate.

**Mitigation pending:** Per-rule ablation table; separate run with R11 disabled.

---

### C12: R5 Averages Ordinal Levels (Medium)
**Type:** Ordinal arithmetic  
**Evidence-backed:** Opinion

Rule R5 computes inherent impact as `MIN(ceil((capability + consequence) / 2), consequence)`. This averages two ordinal levels (0-100 rubric codes), which assumes interval scale and may lose information.

**Implication:** An impact of 50 from (0+100)/2 is treated identically to a stated 50, even though one is derived and uncertain.

**Mitigation pending:** Replace with lookup table or ordinal-preserving rule; test sensitivity to averaging method.

---

### C13: MAX Ignores Accumulation (Medium)
**Type:** Aggregation method  
**Evidence-backed:** Opinion

Likelihood = MAX(hygiene, exposure) and hygiene = MAX(D1, D2, MIN(D4.3, 75)) use the maximum operator, which ignores accumulation. Multiple moderate risks do not compound; the highest single dimension dominates.

**Implication:** A scenario with moderate risk in five dimensions has the same likelihood as one with high risk in one dimension. Accumulation effects are not captured.

**Mitigation pending:** Sensitivity analysis comparing MAX to weighted sum; document trade-off between simplicity and accumulation.

---

## Data Issues (D1-D8)

### D1: S24 Facts Changed Between Report 5 and v3 Card (High)
**Type:** Data mutation  
**Evidence-backed:** Yes

Scenario S24 (verified non-production boundary) was rewritten for v3. Report 5 called it a verification bypass; v3 card describes a verified boundary. The expected action changed from investigate to Moderate.

**Implication:** S24 is not a consistent baseline; v3 cannot be directly compared to Report 5 on this scenario.

**Status:** Documented; included in Report 6 as an intentional rewrite (Table 4).

---

### D2: S29 D4.3 Coding Ambiguity (High)
**Type:** Data ambiguity  
**Evidence-backed:** Yes

Scenario S29 (privilege creep over time): Does the identity have a least-privilege gap (D4.3) of 25 (excess over observed need) or 50 (significant unreviewed access)? Card states "no review in 2 years" but does not quantify the gap. Two coders may assign different levels.

**Implication:** S29 decision can shift from Low (D4.3=25) to Moderate or High (D4.3=50). Sensitivity is high.

**Status:** Unresolved. Q2 in OPEN_QUESTIONS.md.

---

### D3: Arm of Drafts (Medium)
**Type:** Metadata confusion  
**Evidence-backed:** Yes

Expert-review artifact shows "draft" for each scenario (the model's reasoning for its decision). These drafts were authored *after* model v3 was finalized, using the model output as input. They are post-hoc rationalizations, not evidence of model design intent.

**Implication:** Reviewers may conflate the draft quality with model quality, and may assume the draft represents the model's "thinking."

**Mitigation pending:** In expert-review re-run, separate model output (decision + reason code) from post-hoc narrative.

---

### D4: Scenario Titles and Descriptions Inconsistent (Low)
**Type:** Metadata quality  
**Evidence-backed:** Yes

Some scenario titles in Report 5 Appendix B differ from v3 card titles; some cards have been rewritten (S22, S24) with new descriptions.

**Implication:** Cross-referencing scenarios between documents is error-prone.

**Status:** Documented in Report 6 Table 4.

---

### D5: "Exactness" Claim Unsupported (Low)
**Type:** Specification language  
**Evidence-backed:** Yes

Reference SPEC_v3.md claims model outputs are "exact" given inputs. This is true for deterministic calculation but misleading about validity; "consistent" or "deterministic" is more precise.

**Mitigation pending:** Update SPEC_v3.md section 11 to use "deterministic" instead of "exact."

---

### D6: Perturbation Test Direction (Low)
**Type:** Statistical design  
**Evidence-backed:** Yes

Early perturbation analysis reported incorrect-decision rate as 235 cases (claimed 21.7%); re-run on aligned data reports 142 cases (21.8%). The denominator changed from 1,081 to 650 (expected decisions that could change). Original test was two-sided; corrected test is one-sided (decision change only).

**Implication:** Published figures (21.7% vs 21.8%) are close but from different denominators; clarity needed.

**Status:** Corrected in final runs; see critique note C8 and perturbation reference.

---

### D7: Specification Open Questions Not Resolved (Medium)
**Type:** Spec completeness  
**Evidence-backed:** Yes

SPEC_v3.md has three unresolved open questions flagged in-line:
- Q1: Machine conditions for D4.3 rubric (what is "least privilege" in a given environment?)
- Q2: Should exposure escalation (+25 at D3≥50) apply symmetrically to D3 downgrades?
- Q3: Are there scenario-specific constraints on D6.1 or D6.2 that should override the consequence floor?

**Implication:** Users may interpret these sections differently.

**Status:** Pending. Q1-Q3 in OPEN_QUESTIONS.md; proposed answers exist in Report 6 Appendix H.

---

### D8: Report 5 Labels Not Frozen (Medium)
**Type:** Baseline stability  
**Evidence-backed:** Yes

Report 5 expected-action labels were not locked before model design began. Any subsequent Review or revision of Report 5 would invalidate baseline comparisons.

**Implication:** If Report 5 labels change, all v3 vs Report 5 comparisons must be re-run.

**Status:** Mitigation agreed: freeze Report 5 labels before expert-review analysis plan is finalized. Q2 in OPEN_QUESTIONS.md.

---

## Limitations Register (L1-L18)

See Report 6 Appendix H for the full limitations register. Key practitioner gaps:

- **L15:** Attack path analysis not modeled (e.g., token reuse chains, lateral movement)
- **L16:** Known exploitability or CVE correlation not captured
- **L17:** Monitoring coverage and alert fidelity not factored into exposure or activity scoring
- **L12:** Detection and incident-response scope outside model boundary
- **L13:** Queue size for floor scenarios not modeled (e.g., 1,000 High-risk identities with no owner)
- **L14:** Perturbation results depend on reference script implementation; results may differ in production environment

---

## Recommendations (from independent review and professor feedback)

1. **Pre-register analysis plan** before expert data arrives (agreed; implementation pending)
2. **Add three baselines** for comparison:
   - Privilege-only (D4 signals only)
   - Weighted additive (e.g., 0.35T + 0.35E + 0.30I, not MAX)
   - Worst-case on unknowns (assume unknowns are maximum risk)
3. **Arm 2 and Arm 3** to test missing-data behavior
4. **Bootstrap confidence intervals** on perturbation outcomes
5. **Held-out scenario set** by authors not involved in model design
6. **Freeze Report 5 labels** and run facts-changed audit
7. **Replace employer-branded expert-review instrument** with neutral, independent version
8. **Engage peer-reviewed literature** on risk matrix design (Cox 2008, etc.)

---

## Next Steps

- [ ] Implement and run three baselines + Arm 2 + Arm 3
- [ ] Bootstrap CIs on perturbation outcomes and range widths
- [ ] Per-rule ablation table (especially R5, R11, R13)
- [ ] Facts-changed audit on Report 5 vs v3 scenarios
- [ ] Freeze Report 5 labels; resolve Q2 (S29 D4.3)
- [ ] Write and commit pre-registered analysis plan
- [ ] Set up independent expert review (resolve Q4: independence and IRB)
- [ ] Held-out scenario set (Q5)
- [ ] Grow SOURCES.md with peer-reviewed methods literature

---

**Last updated:** 2026-11-08  
**Reconstructed for:** Agent cohort shared context  
**Approved by:** Independent critique role
