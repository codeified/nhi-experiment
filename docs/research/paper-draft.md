# Prioritising non-human identity risk under imperfect evidence: an exploratory study of seven risk models

_Draft for the practicum report, 2026-11-24; expert round added 2026-11-26; Azure lab section and critique fixes
added 2026-11-27. Merged by research-modeler from
`paper-methods-draft.md` and `paper-results-discussion-draft.md`. Every number was re-checked against the saved
`results/` folders (or the Report 5 model's saved run) before it was used here. No data, code, specification, result
or decision status was changed. The study is exploratory: the cards are development data (S01 to S30), the inputs
were recoded after results existed, and the expert reference is two experts' ratings of these development scenarios.
Nothing in this paper is validation._

**Tags.** **[evidence-backed]**: a count, rate or definition in a saved result, the data file, the specification or a
cited source. **[opinion]**: an interpretation or judgement by the study team. Rules are design choices. A rule is
tagged [opinion] only where its own source says so.

**Words.** *Verification* means an implementation agrees with its written contract or with a second implementation.
*Validation* would mean agreement with an independent reference, such as outcome data or independent expert ratings
of held-out cases. This study has neither: its expert comparison is called *agreement with two experts* (section 2.5),
and it makes no validation claim.

**Model names.** Code, result folders and older documents use different names. This paper uses:

| Name in this paper | What it is | Name in code, results and older files |
|---|---|---|
| v3 | This study's model (`SPEC_v3.md`) | v3 |
| NHIMG-based model | Model built on the NHI Mgmt Group scoring guide, on its own card codes | "NHIMG-based", "nhimg-based"; "guide-based" in earlier drafts and "Guide-based" in the 2026-11-26 result files |
| v1 | The project's earliest model, an additive weighted scorecard | "v2", `models.v2`, "v2 X1/D-a" |
| Equal-weight average | Mean of the six dimension means | "weighted average", B2 |
| Privilege only | Baseline: privilege signals only | "privilege-only", B1 |
| Worst case | Baseline: v3 on its upper bound only | "worst-case", B3 |
| v2 (reference) | The project's 18-signal maximum-severity model from Report 5, on its own data | "Report 5 model", "nhi5", "Arm 0" |

In files dated before 2026-11-14, and in Azure lab files up to 2026-11-27 (for example the 2026-11-25 intent
predictions, `comparison_with_predictions.csv` and `replay_level_changes.csv`), "v2" means v1 here; the lab's v2
(reference) outputs are in the `v2-report5/` folders. The six compared models are always listed in the order above.
On S01 to S30, v2 is a reference on its own data, never a like-for-like column. A post-hoc run of v2 on the v3 inputs is
reported in section 3.9. In the Azure lab (section 3.11,
Table 7) it is a seventh column, run on the lab cards through a reverse signal mapping made after the export.

---

## Abstract

Security teams rank non-human identities (service accounts, workload identities, keys, tokens and AI-agent
identities) with incomplete, out-of-date or wrong evidence. We asked how imperfect evidence changes risk
prioritisation, and which evidence decides the action. Six transparent ordinal models read the same 30 synthetic
scenario cards: v3 (a worst-signal model with a tailored NIST SP 800-30 matrix and explicit ranges for unknowns),
a model built on a practitioner scoring guide, an additive scorecard (v1), an equal-weight average, and two
baselines (privilege only, worst case). The project's earlier 18-signal model (v2) is a reference on its own data.
Each model was stress-tested against its own output: one fact made missing, blurred by one step, or wrong by one
step. When one fact went missing, the decision changed in 29% (32/112) of tests for v3, 23% (24/106) for the
NHIMG-based model, 28% (31/112) for v1, 29% (32/112) for the equal-weight average, 34% (11/32) for privilege only
and 33% (37/112) for worst case, against 82% (106/130) for v2 on its own data, where every card it scores is complete (28% on the same inputs as the
others, in a post-hoc check). The rates are similar, but the
directions differ. v3 and the NHIMG-based model mostly soften "fix now" to "investigate". The additive models and
worst case only move up. On the 12 cards v3 resolves, two or three verified facts guaranteed at least its current
priority, whatever the other inputs were. Consequence evidence was in every minimum set, partly because of the
model's own rules. Two experts then rated the 30 scenarios without drafts or model output. v3's lowest-end risk
level agreed with their consensus at quadratic-weighted kappa 0.43 (95% CI 0.25 to 0.62; 0.60 if split
ratings are rounded down), less than the experts agreed with each other (0.70). It was below the experts on 18 of
30 scenarios and never above. v3's own upper end (the worst-case baseline) agreed slightly better (0.46), with no
evidence of a difference. Tentatively (expert reliability alpha 0.68), v3 agreed better than v1, the equal-weight
average and privilege only, and better than the NHIMG-based model by a small, not robust margin. In a post-hoc check on the same inputs, the
earlier 18-signal model (v2) agreed about as well as v3 (0.46). In a small cloud lab (five identities,
verification only), 42 of 85 evidence inputs could not be used, 26 of them observed but without an accepted
scoring rule, and v3 rated all five identities alike. This is agreement
with two experts on development scenarios, not validation; all results are exploratory.

---

## 1. Introduction

**Problem** [evidence-backed for the sources; opinion for the framing]. Non-human identities often outnumber human
accounts and carry standing privilege. The OWASP Non-Human Identities Top 10 (OWASP Foundation, 2025) lists overprivilege (NHI5),
secret leakage (NHI2) and long-lived secrets (NHI7) among its risks. NIST SP 800-30 Rev. 1 (Joint Task Force Transformation Initiative, 2012) frames risk as
likelihood by impact on ordinal levels and asks assessors to express uncertainty. In practice, the inventory behind
a ranking is rarely complete. A permission set may be known while the need behind it is not, and an owner may be
recorded while the data the identity can reach is not. A ranking method must say what it does with facts it does
not have.

**Research questions.**
- **RQ1.** How does imperfect evidence (missing, degraded or incorrect) change the risk prioritisation of NHIs and
  AI-agent identities, and which evidence is decision-critical?
- **RQ2.** How do models with different ways of combining evidence compare with each other and with two experts'
  ratings, and what can such a comparison show on development scenarios?

**Intended contribution** [opinion]. A repeatable method in four parts:
1. structured scenario cards with a written provenance rule for every fact;
2. transparent ordinal models that read the same coded evidence;
3. systematic perturbation of that evidence;
4. identification of the evidence on which decisions depend (minimum sufficient evidence).

**What the study does not claim** [evidence-backed]. No observable ground truth for NHI risk exists for these cards.
They are synthetic and were written, coded and labelled by the design team. The study shows how models behave,
and that implementations match their written contracts (verification). It does not show that any model is right.

**Engaging the risk-matrix critique** [evidence-backed for the source; opinion for the response]. Cox (2008,
*Risk Analysis* 28(2)) shows that risk matrices can rank risks wrongly and lose information through coarse
categories. v3 uses an ordinal 5 x 5 matrix. The study answers in part: it reports ranges and gap flags rather than
points, compares additive and worst-case alternatives on the same inputs, uses rank-based outcomes, and treats
ordinal levels as ordinal, never as probabilities. It cannot answer the main point. Without outcome data, no matrix
can be shown to rank better than a quantitative model.

---

## 2. Methods

### 2.1 Design and standing
- **Exploratory study** [evidence-backed]. All claims are limited to the 30 development cards S01 to S30. The expert
  agreement analysis follows its own plan, pre-specified and committed (`4ec33b6`) before the ratings were read
  (section 2.5); its confirmatory comparisons are still in-sample. No non-inferiority margin was set: v3's distance
  from expert-expert agreement is an estimate with its interval, not a test. The minimum pattern effect size of the
  earlier plan was never set (section 2.4).
- **Within-model stress tests**. Every stress-test outcome is a change against the model's own unperturbed output,
  never against a label or an expert rating.
- **Cross-model comparison** is by rates per unit of evidence, never card by card. It supports statements about
  behaviour, not rankings of models.
- **Arm 2 is primary for every reported result.** Arm 1 is a side check (section 2.2). The researcher chose this on
  2026-11-15, after results existed, because Arm 2 is the arm consistent with the coding rule. Every analysis was run
  in both arms, so no new run was needed.
- **Model scope** [evidence-backed, SPEC_v3 section 2]. The models score the exposure *conditions* of an identity.
  Suspected or confirmed misuse of a credential is a security incident for immediate response and outside the
  models. Card wording about whether misuse happened is neither scored nor coded as unknown.
  _Superseded in part (researcher rulings 2026-12-05, post hoc; this draft is superseded by `ieee/main.docx`):
  behaviour signals D3.1-D3.3 are now missing on 11 cards whose text says the identity's use, or the record that
  would show its use, is unknown or not supplied._

### 2.2 Scenario cards and evidence coding

**Cards** [evidence-backed]. Thirty synthetic cards describe service accounts, workload identities, tokens, keys and
AI-agent identities in cloud and enterprise settings. Each card has eight fields: identity and workload; credentials
and lifecycle; access granted; access needed; exposure and trust; observed behaviour; business consequence; evidence
limits. The card text is the single source of facts for every coding. The cards were not rewritten after results
existed.

**Signals** [evidence-backed, SPEC_v3 section 2]. v3 and the other signal models read 17 signals in six dimensions,
each scored on the ordinal anchors 0, 25, 50, 75 and 100 (level = score / 25):
- credentials (D1): mechanism strength; validity and renewal; sharing and reuse;
- lifecycle (D2): workload association; ownership; dormancy;
- behaviour (D3): volume and rate; sequence and tool-use deviation; network location;
- capability (D4): permission depth; boundary crossing; plus the least-privilege gap (D4.3, granted against needed
  authority);
- exposure (D5): network exposure; credential leakage; federation and trust;
- consequence (D6): target criticality; asset consequence.

**Provenance codes** [evidence-backed, SPEC_v3 section 4]. Each cell (one signal on one card in one arm; 510 per arm)
carries one code, which sets its value in a low vector and a high vector:

| Code | Meaning | Low | High |
|---|---|---|---|
| S | Supported: a stated fact fixes the value | value | value |
| S0 | Supported zero: an explicit statement that the risky condition is absent | 0 | 0 |
| A | Assumed normal: the card does not mention the fact | 0 | 0 |
| M | Missing: the card explicitly marks the fact unknown | 0 | 100 |
| R | Partial range: a stated fact sets a floor; the ceiling stays open | floor | 100 |
| NA | Not applicable (for example, no least-privilege gap when the identity has no valid function) | excluded | excluded |

An assumed-normal cell counts 0 in both vectors. The two vectors are therefore bounds *under the evidence rules*,
not the lowest and highest possible results for the identity. The guide behind the NHIMG-based model says "mark
missing data as unknown, not low". The researcher chose to keep the A code and to report the difference as a
finding, measured by the assumed-normal-to-missing tests and by the arm contrast.

**Arms** [evidence-backed, data file]. The arms differ in one cell type only: the least-privilege gap on the 17 cards
whose "Access needed" field reads "Not stated". In Arm 1 that cell is assumed normal; in Arm 2 it is missing. No other
cell differs.

**Coding rule v2** [evidence-backed for the rule text and counts]. An audit on 2026-11-14 found that facts a card
marked unknown had been coded missing for some signals and assumed normal for others. The researcher chose one
written rule for every signal. Its governing principle: *an explicit-unknown phrase opens only the signal whose
subject it names; wording about an event is not an unknown*. In short:
1. a stated fact that fixes the value is supported at that value;
2. an explicit "unknown" or "not stated" about the scored fact is missing, or a partial range where another stated
   fact sets a floor;
3. an unmentioned fact is assumed normal;
4. the least-privilege gap under "Access needed: Not stated" follows the arm;
5. wording about whether misuse or another event happened is neither scored nor coded as unknown;
6. "no current owner is specified" states the orphaned condition, a fact;
7. not-applicable signals follow the specification.

_Superseded in part (researcher rulings 2026-12-05, post hoc): item 5 now has an exception: behaviour signals are
missing when the card says the identity's use (including access to or retrieval of the credential by others), or the
record that would show its use, is unknown or not supplied (11 cards). The figures in this draft predate that
recode; the master is `ieee/main.docx`._

Eight written decision tests turn the principle into steps a second coder can apply [opinion for the tests].

**The recode (disclosure)** [evidence-backed: recode script with old-code assertions, commit `fac5b58`]:
- 38 of 510 cells changed per arm, identically in both arms; 33 of them changed a value bound (25 raise, 8 lower).
- Arm 2 after the recode: A 331, S 100, S0 12, M 60, R 4, NA 3. Assumed normal fell from 68% (345/510) to 65%
  (331/510) of Arm 2 cells; in Arm 1 from 71% (362/510) to 68% (348/510).
- Evidenced (S or S0) cells fell from 114 to 112 per arm.
- Complete cards (no M or R input) fell from 9 to 3 in Arm 2 (S06, S10, S29) and from 14 to 7 in Arm 1.
- The capability rule's precondition (section 2.3) now holds on one card, S04.
- One NHIMG-based first-pass code was corrected under its own rubric: S04 exposure 7 to 7p.
- The recode was made after all six models had been run and after the earlier review round's ratings were seen
  (section 2.5), by a coder and a researcher who were not blind. The rule and every changed cell, with its quote, were written down and checked by
  the critic before any re-run. The old data file is kept with its hash, and every affected analysis is reported
  before and after (section 3.10).

**S29** [evidence-backed]. S29 has been coded three times, each time with its Report 5 label known: a partial range
on the least-privilege gap (2026-11-11), a partial range on permission depth (2026-11-14), and finally supported
values for both (2026-11-14), by the "lowest level the stated words certainly meet" principle. It is the only card
that moved from gap to complete. A sensitivity run with S29 as a gap card is reported (section 3.10).

**Card-wording ambiguity and a blind second coder.** The root cause of the audit findings was free-text card wording
that does not map cleanly to signals (the researcher's diagnosis [opinion]). A blind second coder, outside the
design team and not an AI agent of this repository, is planned to code all 510 Arm 1 cells from the rule alone. The
pre-stated measure is the disagreement rate in provenance class over the 493 non-mechanical cells, with kappa as a
secondary measure. **No second coder has yet been recruited** [evidence-backed]. The same ruling asked for new cards
to be structured, one row per signal, as a table of stated value, explicitly unknown or not mentioned, with the
supporting sentence. The five Azure lab cards follow it in an equivalent per-signal format, built by the extraction
script under the lab rules (lab-rules-1.1; section 2.7): 17 coded cells per card and view, each with its provenance code,
value, evidence class, sources, reason and raw observed quantity, none assumed normal. The NHIMG-based coder did not
use that format: it worked from free-text fact cards written from the same output. The gap cards were written before the ruling and have no such table [evidence-backed].

**NHIMG-based coding path** [evidence-backed]. The NHIMG-based model does not read the 17 signals. Each card was
coded directly against the guide's factor definitions and anchors (0 to 9, or Unknown) under a rubric hash-frozen
before coding. The codes in use are a first pass by an AI agent, which was not blind to v3 material. They are
provisional; no independent re-coding exists.

**Other card sets** [evidence-backed]. Three test-only gap cards (G01 to G03) were written from public incident
disclosures: Okta's support-system root-cause report (Bradbury, 2023); Cloudflare's report on the Salesloft Drift breach (Zaman et al., 2025);
Huntress's report on the Gladinet CentreStack/Triofox vulnerability (Masters, 2025). They are never pooled with S01 to S30 and
have not yet been coded or run. A draft mapping of S01 to S30 to the OWASP NHI Top 10 (2025) [opinion; card text
only, not independently checked] finds no primary card for NHI3, NHI4 or NHI10, so the study says nothing about
missing evidence for those risks.

### 2.3 The six models and the reference

Every model returns, per card and arm, a lowest and a highest risk level (0 to 4: very low to very high), a decision
and an evidence-gap flag. Five signal models read the same coded signals; the NHIMG-based model reads its own codes,
so its differences can come from coding as well as aggregation [evidence-backed]. On a compensation axis
[opinion on the framing], the equal-weight average and v1 are compensatory (a low score offsets a high one), the
NHIMG-based model is partly compensatory, and v3 is not (the worst signal dominates).

**v3** [evidence-backed, SPEC_v3 sections 3 to 5]:
- capability = level of max(permission depth, boundary crossing); consequence = level of max(target criticality,
  asset consequence);
- **impact** = min(ceil((capability + consequence) / 2), consequence): damage cannot exceed what the asset can
  suffer (consequence bound, R14);
- hygiene = max(credential and lifecycle signals, min(least-privilege gap, 75)) (cap 75);
- behaviour = max of the three behaviour signals, raised by 25 (to at most 100) when it is 50 or more;
- exposure = max(exposure signals, raised behaviour); **likelihood** = level of max(hygiene, exposure);
- **risk** from a 5 x 5 likelihood-by-impact matrix tailored from NIST SP 800-30 Rev. 1 Table I-2;
- **damage floor** (R13): impact high or above gives risk at least high;
- **capability rule** (R11): if permission depth and boundary crossing are both A or NA and the low-vector
  likelihood is at least moderate, the high vector's permission depth becomes 100;
- the low and high vectors are each evaluated; a gap exists only when they give different risk levels.

Primary configuration: tailored matrix, cap 75, floor on, consequence bound on, Arm 2. Design sources: NIST SP
800-30 Rev. 1; NIST SP 800-53 Rev. 5 (Joint Task Force, 2020) AC-6 and OWASP NHI5 (least privilege); CISA SSVC (CISA, 2022) and FIRST CVSS v4.0 (FIRST, 2023)
(separating decision from severity, and exploitability from impact).

**NHIMG-based model** [evidence-backed for the definition]. Source: NHI Mgmt Group, *NHI Risk Scoring Guide:
Prioritising Machine Identity Risk* (NHI Mgmt Group, 2026), "updated 24 October 2026", archived with SHA-256 fingerprints. It is
practitioner content and states that it was written with AI tools, so it is a comparator, not a method source.
Likelihood is the equal-weight mean of four factors (exposure, age, ownership, usage); impact is scored from what
the identity can do, how critical the systems it reaches are, and how sensitive the data is. The criticality steps go
beyond the guide's anchors [opinion]. The guide's 3 x 3 matrix is mapped to five levels [opinion on the map].
Overrides only raise. An unknown likelihood factor takes 3 in the low vector (the guide's "Score unknown as at least
Medium likelihood", applied per factor) and 9 in the high vector. It has no assumed-normal code and no arms.

**v1** [evidence-backed]. The earlier additive scorecard, with its code weights and cut-points unchanged:
Threat = 0.25 authentication + 0.50 behaviour + 0.25 misconfiguration; Exposure = 0.25 privilege + 0.375 sensitive
access + 0.375 observed exposure; Impact = 0.70 criticality + 0.30 asset sensitivity; Risk = 0.40 Threat +
0.35 Exposure + 0.25 Impact; level cut-points 80, 60, 40, 20. The 17 signals reach v1's eight inputs through a
crosswalk (worst signal within each input). Bounds come from two calls of the unchanged calculator.

**Equal-weight average** [evidence-backed]. Each dimension score is the mean of its applicable signals; the total is
the mean of the six dimension scores; level = min(4, floor(total / 25 + 0.5)). Averaging ordinal scores is the
practice criticised by Cox (2008) and by Hubbard and Evans (2010). The model exists to test
whether this matters on these cards, not to endorse it.

**Privilege only** [evidence-backed]. The maximum of permission depth, boundary crossing and the uncapped
least-privilege gap; no likelihood, matrix, consequence or floor. It asks whether privilege alone is enough
(motivation: OWASP NHI5; NIST SP 800-53 AC-6).

**Worst case** [evidence-backed]. v3, unchanged, evaluated on its high vector only; there is no gap flag. Only M and R
count as unknown; A stays 0. It asks whether the range logic adds anything over assuming the worst.

**v2 (reference)** [evidence-backed, SPEC_v3 section 1]. 18 signals, maximum within each dimension, likelihood the
maximum of D1 to D5, impact the maximum of the two consequence signals, the Report 5 matrix, one action category.
Any uncertain signal sends the card to an evidence-gap action. It runs on Report 5's own 18-signal data (29 numeric
cards; S02 excluded) with its own policy, so its column differs in inputs, cards and policy.

**Shared decision policy** [evidence-backed, SPEC_v3 section 5]. Risk is kept separate from decision. Very low gives
LOW (no action); low gives MONITOR_REMEDIATE; moderate gives INVESTIGATE; high gives HIGH (fix now); very high gives
CRITICAL. If the low and high levels differ, the decision is the low level but never below INVESTIGATE, and the gap
flag is set. The upper bound sets priority within the gap queue. Every model except worst case and v2 uses this
policy, so that differences come from scoring, not policy. This is generous to the baselines [opinion].

### 2.4 Experiments
All experiments run on S01 to S30 on the recoded inputs, with pre-recode results reported beside them.

**Report 5 protocol on six models (primary evaluation table)** [evidence-backed for the definition]. The protocol from
the project's earlier report, applied to every model on all 30 cards, perturbing evidenced cells only:
- **missing**: one evidenced cell set to unknown; *category-sensitive* when the low and high levels then differ;
- **degraded**: one evidenced value blurred to [v-25, v+25] (NHIMG-based model: 2 points on its own scale);
- **incorrect**: one value wrong by +25 (over-reporting) or -25 (under-reporting), only within 0 to 100;
  *false reassurance* when under-reporting lowers the category, *unnecessary escalation* when over-reporting raises
  it;
- **decision changed**, with direction (up or down);
- **minimum sufficient evidence (MSE)**, evidence only (section below).

Rows on cards whose baseline is already a range are sensitive by construction. The table therefore leads with
**point-baseline rows** (cards the model itself resolves). It was extended to all six models on 2026-11-14, after
cross-model outputs existed, so every figure from it is exploratory.

**Common protocol** (status Proposed for its exact form). Families on all 30 cards for every model: one signal missing;
one dimension missing; one dimension missing on all cards; assumed normal to missing (one cell; all at once); degraded;
wrong values; dimension shifts. Every row carries a status decided from the model's input set: *tested*, *no-op*
(the change touches no input the model reads), *not applicable* or *degenerate* (identical by construction to another
test). Only tested rows enter rates. Existing no-op rows of v3, the equal-weight average and the NHIMG-based model
were relabelled after first results; rates before and after the relabelling are in section 3.6.

**Minimum sufficient evidence (core outcome)** [evidence-backed for the definition]. For each model, the eligible
cards are its own no-gap cards. Two targets: the *priority floor* (the low level stays at least the baseline level)
and the *exact category* (low and high both equal the baseline level). Under the evidence-only rule, only S, S0 and R
cells may be kept, and every other cell becomes unknown. The search is exhaustive by size and keeps all tied minimum
sets. Set sizes are not compared across models, because units differ.

**Unknown-rule swap** (appendix-level sensitivity). v3 is run with the guide's rule (an M or R likelihood input raises
the low likelihood to at least moderate); the NHIMG-based model with v3's rule (unknown factor low value 0).

**Pattern claims.** Six claims were stated in advance in dated plan text (not committed before data). The one reported
here is claim 6: under-reporting changes decisions more often than over-reporting. The tables as run used a card-
cluster bootstrap of B = 2,000 and did not apply the planned minimum effect size, Holm correction or policy-free check.

**Statistics** [evidence-backed]. Cards are the resampling unit: a card-cluster percentile bootstrap (B = 10,000, seed
20261114) wherever a column has at least 8 cards (Cameron et al., 2008). Groups
under 8 cards are given as counts only. There are no hypothesis tests across models.

### 2.5 Expert review and the agreement analysis

**Raters and task** [evidence-backed: researcher statements and the rating tool's page source, recorded in the
decisions log]. Two IAM and security practitioners, Expert A and Expert B, each gave one overall risk rating to each
of the 30 development scenarios on five levels (Very low to Very high), in a fixed order (S01 to S30). No draft value,
model output, tag or score was shown, and no action or component score was asked. The instructions defined each
level and identity risk (likelihood of compromise or misuse combined with the damage that would cause), and told
reviewers to use only what the scenario says. Each reviewer could see only their own answers. A "not enough
information" flag was available, but a rating was in effect required: the instructions said to always give one, and
the form could not be submitted until all 30 were rated. One response was saved but not formally submitted; the
researcher confirmed it final. Free-text reflections are not used; flag reasons are counted only.

**Standing** [evidence-backed]. Both experts share the researcher's employer. An earlier review round with the same
two experts, about 10 to 12 days before, used a tool that showed draft values aligned with v3; it is not used as the
reference, and its results are not reported. "Without drafts" means no draft was shown in this round; it does not mean naive raters, and carry-over from the earlier drafts cannot be ruled out.

**Pre-specification and data handling** [evidence-backed]. The plan was accepted by the researcher and committed
(`4ec33b6`) before any rating was read: "pre-specified", not registered externally. The researcher, who designed the
scenarios, labels and model and had seen every model output, states that they saw no rating value before the
analysis. Before the plan was fixed, one agent run opened the response files by mistake for a structure check
(completeness and flag counts). Its first output also showed text-field lengths, which could partly reveal ratings;
they were not tabulated or used, and no rating was compared with any model or with the other expert. A script run by the researcher made a pseudonymised
extract, kept outside the repository with its hash recorded. Only per-scenario consensus values and summary results
are stored or reported.

**Reference and measures** [evidence-backed for the definitions; thresholds are design choices]:
- *Consensus*: the median of the two ratings, ties to the higher level. Scenarios two or more levels apart are counted,
  not named.
- *Model side*: each model's lowest-end level (it drives the decision); upper end secondary; Arm 2, with an Arm 1 side
  check for v3. The experts rated no action, so decisions are not compared.
- *Primary*: quadratic-weighted kappa (QWK; Cohen, 1968) on levels 0 to 4, v3's lowest end
  against the consensus; 95% card-cluster percentile bootstrap, B = 10,000, seed 20261125.
- *Reliability gate*: Krippendorff's ordinal alpha between the experts below 0.667 makes every comparison descriptive;
  from 0.667 to 0.800 every confirmatory statement is "tentative" (Krippendorff, 2004, p. 241).
- *Confirmatory*: **C1**, v3's QWK minus the expert-expert QWK, an estimate with a paired interval and no margin;
  **C2**, v3's QWK minus each other model's, paired, Holm-corrected (Holm, 1979) across five at
  0.05.
- *Secondary*: the upper end; each expert separately; exact agreement; Gwet's AC2 (Gwet, 2008); shares
  below and above the consensus; Kendall's tau-b (Kendall, 1945); sensitivities with ties to the lower level, without
  single-rater scenarios, with S29 as a gap card, without the scenarios two or more levels apart, and without every
  scenario either expert flagged. The last two are reported as aggregate figures only, with no scenario IDs and no
  per-scenario markers (researcher's ruling of 2026-11-27, which reverses an earlier ruling, made after the results,
  to withhold them; method in Appendix A.5.1).
- *Exploratory*: v3's agreement on partial- versus full-evidence, and breach-analogue versus other, scenarios.
- *Wording*: "agreement with two experts", never "validation".

### 2.6 Implementation and verification
- **Code** [evidence-backed]. Java, in layers (models, data, experiments, a loopback-only local UI). The v1 study model
  wraps the unchanged v1 calculator.
- **v3 verification**. A Python reference implementation of the written specification generates the expected outputs.
  The Java matches it on all 60 card-arm rows and on all 48 per-signal perturbation rows on the recoded inputs.
- **Other models.** The implementing agent cross-checked every common-protocol row with a second implementation in
  Python (21,444 rows, all matching). That check is not independent. The critic agent then recomputed the baselines,
  perturbation rows and summaries with its own code.
- **Run records.** Every run is saved under `results/` with its configuration, command, input hashes, code version and
  outputs; earlier folders are never overwritten. Versions: tag `pre-recode-2026-11-14` (commit `a3126f7`); recoded
  inputs `fac5b58`; re-run results `b702eb8`; S29 sensitivity `c764007`; expert-round plan `4ec33b6`; expert-round
  analysis `results/2026-11-26-unanchored-expert-agreement/` `05b8280`; Azure lab code, rules and results
(`results/2026-11-27-azure-lab-extraction-q130/`, `results/2026-11-27-azure-lab-scoring-q130/`) and the breach-analogue floor
check (`results/2026-11-27-incident-pattern-floor-check/`) `9018255`; post-hoc v2 on the v3 inputs
(`results/2026-11-28-v2-on-v3-inputs/`) `18063ab`.
- **Expert-round analysis.** The critic agent recomputed every headline figure of section 3.8 with its own code:
  point estimates match at two decimals and interval ends within 0.01 (different bootstrap seed). This is
  verification of the analysis, not of any model.
- **Agents** [evidence-backed; opinion on independence]. Three AI agents worked under the researcher's direction:
  a research modeler, an implementer and a critic. Only the researcher marks a decision Accepted. All three are
  instances of one AI system, so the critic is independent of the others' outputs but not of their model family.

### 2.7 Azure lab (one practical illustration) [evidence-backed]
A small illustration on real telemetry, not part of the main comparison (`results/2026-11-27-azure-lab-scoring-q130/`,
commit 9018255).
- **Setting.** The researcher's own tenant and one lab subscription with synthetic situations (no employer data or system
  used). Five identities by research ID: NHI01 and NHI02
  (service principals), NHI06, NHI07 and NHI10 (managed identities; NHI10 serves an AI agent), scored as cards L01,
  L02, L06, L07 and L10. Pre-export predictions were scored from the researcher's design-intent register; differences
  between register and export are reported, not corrected, except NHI02's declared credential type, set to a client
  secret to match the export (Appendix A.6, F12).
- **Export.** One read-only export by the researcher of the lab resource group only (plus each identity's grants
  from above it); cut-off 2026-11-25T18:01:14Z; 30-day window; coverage counted over the five allow-listed identities
  only; identifiers pseudonymised by keyed hash. Earlier export runs were discarded unread.
  Database grants come from a one-time, researcher-run catalog query taken about 6 hours after the cut-off; no grant
  changes were made in between. They count as observed.
- **Generated traffic.** Sign-in and key-vault activity came from the researcher's traffic script, not natural use.
- **Coding.** Rules lab-rules-1.1; no cell is assumed normal. Two views: telemetry plus declared (primary) and
  telemetry only. Replays DG1 to DG9 remove one source or change the window: sign-in, audit, resource and activity
  logs, a 7-day window, a 20-minute delay, directory configuration, resource (ARM) configuration, and declared inputs
  (DG9 = telemetry only).
- **Amendments after the export** (section 2.8). (1) Observed quantities with no accepted scoring rule are coded
  missing (raw values kept), which can only widen ranges. (2) Seven models, not the five pre-specified signal models
  (v3, v1, equal-weight, privilege only, worst case; v1 appears as "v2" in the pre-export record): the NHIMG-based model
  and v2 (reference) were added without prediction. v2 needs 18 signals, so v3 D1.2 is copied to D1.2 and D2.4, D3.2
  to D3.2 and D3.4, and D4.3 is dropped; on DG7 known ranges pass to v2 as degraded values with their interval.
  (3) NHIMG-based codes come from plain fact cards, coded by a repository agent under frozen rubric v1: first-pass,
  provisional, and not blind to the extraction cells, although the protocol asked for a coder outside the repository.
  (4) The credential-validity rule (secret valid over 90 days or possibly permanent = 50, Report 5 Appendix A8),
  accepted for NHI01 before the export, was extended to NHI02 after it.
- **Separation.** Counts only; never pooled with S01 to S30; no ground truth; verification, not validation.

### 2.8 Deviations and disclosures [evidence-backed]
1. **Unblinding (2026-11-13).** The researcher saw model output and the earlier review round's responses before
   finishing their own coding and before setting the three deferred numbers. Two expert responses that were to stay
   sealed until the plan was tagged were opened with the file.
2. **No commit before data.** The plan, baselines and model documents were approved in session on 2026-11-11 and first
   committed on 2026-11-14, after the earlier review round's expert data were opened. "Stated in advance" rests on dated file
   text, not git. The expert round reported in section 3.8 had its plan committed before its ratings were read.
3. **Expert round.** One response was saved but not formally submitted; the researcher confirmed it final. The
   earlier review round is not used as the reference (section 2.5).
4. **Choices made after outputs existed**, each labelled: relabelling of no-op rows; the NHIMG-based flag rule; adding v1
   to the pattern set; the v1 crosswalk and policy; the generalised MSE; the NHIMG-based step rule; the Report 5
   protocol on six models and on all 30 cards; the recode; Arm 2 as primary everywhere; in the expert round, leaving
   the pre-specified descriptive v2 (reference) row out of the comparison; and how two pre-specified sensitivities are
   reported: first withheld, then, by a later ruling, reported as aggregate figures only (sections 2.5 and 3.8;
   Appendix A.5.1). Both rulings were made after the results existed.
5. **Planned but not done**: matrix elicitation; minimal-pair vignettes; the independent outside coder; the
   researcher's own coding; the gap-card runs.
6. **Azure lab, after the export** (section 2.7): observed quantities without an accepted scoring rule coded missing;
   seven models instead of the five pre-specified signal models (NHIMG-based model and v2 (reference) added, with a
   new reverse signal mapping and a degraded-interval rule for v2); NHIMG-based codes by a repository agent not blind
   to the extraction cells, against the protocol's call for an outside coder; the catalog query ran about 6 hours
   after the cut-off, not before it as first planned; on the telemetry-only cards, the catalog record's "data is
   sensitive" flag is treated as declared and removed; NHI02's declared credential type was set to a client secret to
   match the export (F12); the credential-validity rule accepted for NHI01 was extended to NHI02 after the export,
   when NHI02's raw credential values and earlier lab outputs were already known (Appendix A.6, F43).

---

## 3. Results

All figures: Arm 2, recoded inputs, all 30 cards, unless stated. Exploratory; not validation. Section 3.8 is agreement
with two experts; section 3.11 is the Azure lab, on its own five cards; the other sections verify model behaviour on
development cards.

### 3.1 Inputs and baselines [evidence-backed]
- Assumed normal is 65% (331/510) of Arm 2 cells. Only 3 cards are complete.
- Cards each model resolves to one level (low = high): v3 40% (12/30), NHIMG-based model 10% (3/30), v1 33% (10/30),
  equal-weight average 53% (16/30), privilege only 40% (12/30), worst case 100% (30/30, by definition), v2 100%
  (29/29, on its own complete-evidence cards). Resolution is certainty, not accuracy.
- Every model that gives ranges flags each one: v3 18, NHIMG-based model 27, v1 20, equal-weight 14 and privilege only 18
  gap cards of 30.
- v3 decisions: MONITOR_REMEDIATE 1, INVESTIGATE 13, HIGH 12, CRITICAL 4. Six of v3's 18 gap cards are at HIGH,
  because their lowest level is already high; 15 of the 18 have a very high upper bound. The capability rule acts on
  S04 only.
- The additive models never issue HIGH or CRITICAL on these cards. The equal-weight average never exceeds low at
  either bound; v1's upper bound reaches high on 2 of the 30 cards.
- v3 agrees with the Report 5 labels on 63% (19/30) of cards (Arm 1: 67%, 20/30). The labels were adjudicated on the
  earlier model, and S29 was recoded with its label known, so this is descriptive only.

### 3.2 Report 5 protocol on six models [evidence-backed]

**Table 1.** Report 5 protocol, Arm 2, all 30 cards. Percentages with k/n. "Point" = rows whose baseline is a single
level. Decision rows give (up, down). NHIMG-based model resolves 3 cards, so its point rows are counts only.

| Measure | v3 | NHIMG-based model | v1 | Equal-weight | Privilege only | Worst case | v2 (reference, own data) |
|---|---|---|---|---|---|---|---|
| Missing, category-sensitive, point | 72% (43/60) | 6/14 | 77% (36/47) | 42% (32/77) | 86% (19/22) | not applicable | 72% (94/130) |
| **Missing, decision changed** | **29% (32/112)** (3, 29) | **23% (24/106)** (3, 21) | **28% (31/112)** (31, 0) | **29% (32/112)** (32, 0) | **34% (11/32)** (6, 5) | **33% (37/112)** (37, 0) | **82% (106/130)** (9, 97) |
| Degraded, category-sensitive, point | 43% (26/60) | 2/13 | 30% (14/47) | 13% (10/77) | 82% (18/22) | not applicable | 39% (51/130) |
| Degraded, decision changed | 21% (24/112) (1, 23) | 11% (12/109) (0, 12) | 13% (14/112) (14, 0) | 9% (10/112) (10, 0) | 31% (10/32) (5, 5) | degenerate | 82% (106/130) (9, 97) |
| Incorrect, category changed | 23% (45/197) | 19% (31/167) | 11% (21/197) | 10% (20/197) | 63% (37/59) | 13% (25/197) | 22% (51/235) |
| of which false reassurance (under-reporting) | 31% (31/99) | 24% (22/93) | 9% (9/99) | 7% (7/99) | 43% (13/30) | 11% (11/99) | 23% (27/117) |
| of which unnecessary escalation (over-reporting) | 14% (14/98) | 12% (9/74) | 12% (12/98) | 13% (13/98) | 83% (24/29) | 14% (14/98) | 20% (24/118) |
| Incorrect, decision changed | 17% (33/197) (9, 24) | 10% (16/167) (4, 12) | 13% (25/197) (17, 8) | 11% (22/197) (10, 12) | 53% (31/59) (23, 8) | 13% (25/197) (14, 11) | 22% (51/235) (24, 27) |
| MSE priority floor, evidence only: achievable | 100% (12/12) | 3/3 | 100% (10/10) | 100% (16/16) | 100% (12/12) | 100% (30/30), size 0 | 100% (29/29) |
| MSE exact category, evidence only: achievable | 58% (7/12) | 3/3 | 0% (0/10) | 0% (0/16) | 33% (4/12) | 77% (23/30) | 48% (14/29) |

Note on a row left out [evidence-backed]. The protocol also defines a "missing, category-sensitive" rate over all
rows, not only point rows. It is left out of the table because it cannot measure sensitivity on range cards. A row
counts as category-sensitive when the result after removing one signal is not the same single level as before. On a
card whose baseline is already a range (for example Low–High), every result counts as sensitive, even when removing
the signal changes nothing. The all-row rate therefore rises with the number of range cards a model has, not with how
sensitive the model is. The values were: v3 85% (95/112), NHIMG-based model 92% (98/106), v1 90% (101/112),
equal-weight average 60% (67/112), privilege only 91% (29/32). For the NHIMG-based model, 92 of its 98 sensitive rows
came from range baselines. The point rows and the decision rows in the table can fail on every row and are the
measures to read.

Notes [evidence-backed]. Sources: `results/2026-11-14-v2-report5-protocol-all-models/java/output/` (`report5_tables.md`,
`report5_rows.csv`; point rows recounted from the rows); v2 from `experiment-results/nhi5-java-run/`. Privilege only
has 80 no-op rows per missing and degraded condition and 138 for incorrect (cells it does not read). NHIMG-based model skips
51 wrong-value steps where the full 2-point step does not fit. Worst-case degraded rows are degenerate: they equal the
+25 wrong-value rows on these inputs (the three rows on S04 where the capability rule could act all stay critical).
Card-cluster intervals are in `report5_table_long.csv`. Arm 1 side check: v3 missing point 72% (48/67); missing
decision changed 34% (38/112).

**What the table shows** [evidence-backed]:
- The point rows come from each model's own resolved cards, so the sets differ by column (the all-row rate is in the
  note above and is not comparable across models).
- The decision-change rates under missing evidence are close: 23% to 34% across the six compared models.
- v2's decision changed on 82% (106/130) of missing and of degraded tests. Every perturbed v2 row, including degraded
  rows whose category did not change, ends at "INVESTIGATE, evidence gap"; the 106 are the rows whose baseline was not
  already INVESTIGATE (recount of the saved rows).

**Reading** [opinion]. The table describes how close each model's resolved outputs sit to a category boundary under a
one-step change on these cards. It supports no ranking. Units, resolved card sets and aggregation differ by column, and
a model that resolves few cards has few informative rows. Between v3 and v1, the order depends on the test: v1 is
higher on missing (77% against 72%), v3 on degraded (43% against 30%) and wrong values (23% against 11%). Of the
three signal models that read every signal (v3, v1, equal-weight average), the equal-weight average moves least on
every category row.

### 3.3 Direction of change [evidence-backed]

**Table 2.** Decision moves under one missing fact (Arm 2, all cards), and under one wrong value.

| Model | Missing (up, down) | Main transitions under missing | Incorrect (up, down) |
|---|---|---|---|
| v3 | 3, 29 | HIGH to INVESTIGATE 18; CRITICAL to HIGH 9; MONITOR_REMEDIATE to INVESTIGATE 3; CRITICAL to INVESTIGATE 2 | 9, 24 |
| NHIMG-based model | 3, 21 | HIGH to INVESTIGATE 19; INVESTIGATE to HIGH 3; CRITICAL to INVESTIGATE 2 | 4, 12 |
| v1 | 31, 0 | MONITOR_REMEDIATE to INVESTIGATE 21; LOW to INVESTIGATE 10 | 17, 8 |
| Equal-weight average | 32, 0 | MONITOR_REMEDIATE to INVESTIGATE 21; LOW to INVESTIGATE 11 | 10, 12 |
| Privilege only | 6, 5 | MONITOR_REMEDIATE to INVESTIGATE 6; CRITICAL to HIGH 3; HIGH to INVESTIGATE 2 | 23, 8 |
| Worst case | 37, 0 | HIGH to CRITICAL 21; INVESTIGATE to HIGH 13; MONITOR_REMEDIATE to HIGH 3 | 14, 11 |

- **Missing evidence never moved v3 below INVESTIGATE.** Of v3's 29 down-moves, 20 end at INVESTIGATE and 9 go from
  CRITICAL to HIGH; 27 of the 29 keep the upper level. This follows from the range rule.
- **v3's 3 up-moves are all on S29**, its only Arm 2 card rated MONITOR_REMEDIATE. In Arm 1 its up-moves are on S01
  (6) and S29 (3), its only two cards below INVESTIGATE.
- **v1 and the equal-weight average only move up, and only to INVESTIGATE.** Their baselines sit at LOW or
  MONITOR_REMEDIATE, and the range rule's INVESTIGATE minimum lifts them.
- **Worst case only moves up**, because it reads the upper bound alone.

**Reading** [opinion]. The direction of change is set mainly by where each model's baselines sit relative to
INVESTIGATE, and by the shared range rule. v3 and the NHIMG-based model soften "fix now" into "investigate" when
evidence goes missing, but never to "no action". The additive models are lifted from low baselines. Worst case
escalates. These are properties of each aggregation together with the shared policy on these cards; another policy
would change them.

### 3.4 Which evidence decides: v3 per signal [evidence-backed]

**Table 3.** v3 decision changes per signal across the missing, degraded and incorrect tests on its 12 resolved Arm 2
cards (`report5_rows.csv`, point rows). "Cards" = resolved cards on which the signal is evidenced, and therefore
tested. Signals on fewer than 8 cards are counts only.

| Signal | Cards | Missing | Degraded | Incorrect | Total |
|---|---|---|---|---|---|
| D6.1 target criticality | 12 | 6/12 | 5/12 | 7/20 | 41% (18/44) |
| D4.1 permission depth | 10 | 5/10 | 5/10 | 5/20 | 38% (15/40) |
| D6.2 asset consequence | 12 | 3/12 | 2/12 | 4/23 | 19% (9/47) |
| D4.3 least-privilege gap | 5 | 4/5 | 3/5 | 3/9 | 10/19 |
| D5.2 credential leakage | 3 | 1/3 | 1/3 | 2/6 | 4/12 |
| D4.2 boundary crossing | 4 | 1/4 | 1/4 | 1/7 | 3/15 |
| D3.2 sequence and tool use | 2 | 1/2 | 1/2 | 1/4 | 3/8 |
| D2.1 workload association | 2 | 1/2 | 0/2 | 0/3 | 1/7 |
| D2.3 dormancy | 1 | 1/1 | 0/1 | 0/1 | 1/3 |
| D5.1 network exposure | 1 | 0/1 | 0/1 | 1/2 | 1/4 |
| D1.1 mechanism strength | 4 | 0/4 | 0/4 | 0/5 | 0/13 |
| D1.2, D2.2, D3.1, D5.3 | 1 each | 0 | 0 | 0 | 0 (3 or 4 tests each) |
| D1.3, D3.3 | 0 | not tested | | | |

Totals: 29% (65/226) of tests changed the decision (23 of 60 missing, 18 of 60 degraded, 24 of 106 incorrect). By
dimension: consequence 30% (27/91); capability including the least-privilege gap 38% (28/74); exposure 5/19;
behaviour 3/12; lifecycle 2/14; credentials 0/16.

**Findings** [evidence-backed]. By count, target criticality and permission depth lead. Per test, the consequence
dimension is not ahead of capability. Credential, lifecycle and behaviour signals are evidenced on 1 to 4 resolved
cards, so their rates cannot be estimated in a useful sense.

**Two built-in effects** [evidence-backed for the mechanism]:
- *Selection.* Eligible cards are no-gap cards. A signal whose absence always opens a gap can only appear on cards
  where it is evidenced, so the consequence signals are evidenced on every eligible card and their counts grow with
  exposure. In Arm 2, all 8 cards without consequence evidence and all 9 without capability evidence are gap cards.
- *Design.* Impact is bounded by consequence, and the damage floor sets risk to at least high when impact is high.
  A one-step change in a consequence signal therefore moves impact directly, and through the floor it can move the
  decision.

**Reading** [opinion]. "Consequence evidence matters most" partly restates v3's rules; it is not an independent finding
about NHI risk. v2 also ranks target criticality first on its own data (25 of 29 single removals category-sensitive),
but v2 and v3 share the design team and an impact-maximum design, so this is not corroboration. No statement that one
dimension is "the most contributing" across models is made. On the common 27-card set (whole-dimension removal), v3's
changes run mostly down (consequence 63%, 17/27, 16 down; capability 44%, 12/27, 11 down), while v1's and the
equal-weight average's run only up. No policy-free outcome is shown for this comparison.

### 3.5 Minimum sufficient evidence: enough to act versus enough to classify [evidence-backed]

**v3** (Arm 2, 12 resolved cards; `results/2026-11-14-v2-coverage-completion/java/output/mse_cards.csv`):
- **Priority floor**, evidence only: achievable on 100% (12/12) of cards; size mean 2.4, median 2, range 2 to 3.
  Allowing assumed-normal cells gives the same sizes on every card.
- **The floor holds whatever the other inputs are.** The search makes every non-selected input unknown, and v3 never
  decreases when an input rises, so the lowest level with only the minimum facts is the minimum over every possible
  value of the other inputs.
- **Decision kept** under every minimum floor set on 11 of 12 cards. On S29 the lowest level stays low, but the
  bounds then differ, so the decision becomes INVESTIGATE with a gap flag (recomputed with the Python reference).
- **Exact category**, evidence only: achievable on 58% (7/12) of cards; size mean 3.1, range 3 to 4. With
  assumed-normal cells allowed it is achievable on all 12, but the sizes split: 3 to 4 on the 7 cards solved by
  evidence, and 14 to 15 inputs on the other 5 (S03, S13, S24, S26, S29). The mean of 7.9 describes no card.
- **What appears in minimum sets (priority floor).** The consequence dimension is in every minimum set on 12 of 12
  cards, and capability (including the least-privilege gap) on 8. Essential signals: target criticality on 6 cards,
  permission depth on 5, the least-privilege gap and asset consequence on 3 each.

**Other models** (Table 1). The priority floor is achievable from evidence alone on every eligible card for every model.
The exact category is achievable from evidence alone on 0% of eligible cards for v1 (0/10) and the equal-weight average
(0/16), on these cards; with assumed-normal cells allowed they need about 12 to 13 of 17 inputs.

**Reading** [opinion]:
- On these cards, two or three verified facts guarantee at least v3's current priority. That priority was itself
  computed with 65% of inputs assumed normal, so if any assumed fact is worse, the true priority is higher. The error
  the assumptions can cause runs one way.
- Pinning the exact category needs far more: on 5 of 12 cards it cannot be done from evidence alone.
- That consequence is in every minimum set is partly by design (cards without it never resolve). It supports
  "verify consequence first" as a rule of the model, not as an empirical discovery.

### 3.6 Removing assumptions: flags versus decisions [evidence-backed]

**Table 4.** Assumed normal to missing, one cell at a time (common protocol; tested rows; Arm 2 unless stated).

| Model | Tests | Upper level raised | Gap flag opened | Decision changed (all up) |
|---|---|---|---|---|
| v3 | 331 | 21% (68/331) | 15% (50/331) | 4% (12/331), all on S29 |
| v3, Arm 1 | 348 | 20% (69/348) | 17% (59/348) | 6% (21/348), on S29 (12) and S01 (9) |
| v1 | 331 | 56% (184/331) | 24% (78/331) | 22% (72/331) |
| Equal-weight average | 331 | 39% (128/331) | 13% (43/331) | 13% (43/331) |
| Privilege only | 27 | 8/27 | 8/27 | 3/27 |
| Worst case (no gap flag) | 331 | 21% (68/331) | not applicable | 21% (68/331) |

- v3's lower bounds never move under this test, because A and M both count 0 in the low vector. The flag opens on 50
  tests; the decision changes on 12, all on S29, the one card coded three times with its label known.
- All assumed-normal cells at once (one test per card): v3 changes 1 decision of 30 (S29); the equal-weight average
  53% (16/30); v1 30% (9/30); worst case 23% (7/30); privilege only 3 of 26.
- The NHIMG-based model has no assumed-normal code. Its version of the test runs the other way (unknown to the
  factor's low point): 16% (18/110) of decisions changed, all down.
- **Unknown-rule swap** (appendix-level). On the recoded inputs, the guide's rule reaches 38 v3 cells on 25 cards and
  changes 0 v3 baseline decisions and 3 of 2,876 v3 stress-test rows (all on S01). Under v3's rule, the NHIMG-based
  model changes 6 of 30 decisions; paired with the guide's likelihood-level variant, 4.
- **Relabelling disclosure.** Rates before and after the no-op relabelling: v3 dimension removal 22.2% (40/180) to
  22.6% (40/177); equal-weight average 41.7% (75/180) to 42.4% (75/177); NHIMG-based model single-unit removal 18.9%
  (20/106) to 22.6% (24/106) through the flag rule alone, and dimension removal 12.2% (22/180) to 29.9% (26/87).

**Reading** [opinion]. For v3, removing an assumption mostly shows as a raised ceiling and a flag, not as a new
decision. Where it changes a decision, the change is confined to the card rated below INVESTIGATE, so "4% of tests"
describes S29 rather than a general behaviour. This is the intended split between risk and decision. It also means
that on cards already at INVESTIGATE or above, the flag is the only signal of an assumption. With 65% of inputs
assumed normal, that flag carries much of the uncertainty that "mark missing data as unknown, not low" would put
into the score.

### 3.7 Under- versus over-reporting [evidence-backed]
- **Report 5 protocol** (Table 1). False reassurance against unnecessary escalation: v3 31% (31/99) against 14%
  (14/98); NHIMG-based model 24% (22/93) against 12% (9/74); v1 9% (9/99) against 12% (12/98); equal-weight 7% (7/99)
  against 13% (13/98); privilege only 43% (13/30) against 83% (24/29); worst case 11% (11/99) against 14% (14/98);
  v2 23% (27/117) against 20% (24/118).
- **Part floor effect.** For v1 and the equal-weight average, 38 and 40 of 99 under-reporting tests start at the lowest
  level, where no fall is possible. On the remaining tests the rates are 15% (9/61) and 12% (7/59), still below v3.
- **Pattern claim 6** (dimension shift; difference in decision-change rate, under minus over; B = 2,000): v3 +0.25
  [0.06, 0.46]; equal-weight −0.10 [−0.28, 0.10]; v1 −0.11 [−0.32, 0.11]; NHIMG-based model +0.10 [−0.04, 0.24];
  privilege only −0.05 [−0.32, 0.21]; worst case +0.02 [−0.14, 0.18]. Only v3's interval excludes 0 (Arm 1: +0.30
  [0.10, 0.50]). The computation omits the planned effect size, Holm correction and policy-free check.

**Reading** [opinion]. In v3, an under-reported value does more damage than an over-reported one on these cards. A
plausible mechanism is the maximum within hygiene and exposure together with the consequence bound: lowering the signal
that sets a maximum, or the consequence that bounds impact, moves the result, while raising a signal that is not the
maximum does not. This is a property of v3's structure on development cards, not evidence about how often telemetry
under- or over-reports.

### 3.8 Agreement with two experts (exploratory; not validation) [evidence-backed]

Source: `results/2026-11-26-unanchored-expert-agreement/output/`, under the plan committed as `4ec33b6`. Every figure
is agreement with two experts on the 30 development scenarios; exploratory; not validation.

**Headline** [evidence-backed]. On the 30 development scenarios, v3's
lowest-end risk level agreed with the consensus of two experts' ratings given without drafts (QWK 0.43, 95%
CI 0.25 to 0.62), less than the experts agreed with each other (0.70; difference −0.28, −0.44 to −0.04; −0.11, −0.32
to 0.15, if split ratings are rounded down). Tentatively (expert reliability alpha 0.68, just above the 0.667
threshold; interval 0.35 to 0.89), v3 agreed with the experts better than v1, the equal-weight average and privilege
only, and better than the NHIMG-based model by a small margin that is not robust (Holm-adjusted p 0.046; between 0.04 and
0.06 when the bootstrap is re-run with other random seeds, so whether it passes the 0.05 threshold depends on the
random resampling), and it does not hold in two pre-specified sensitivity checks (Table 5b). v3's own upper end (worst case) agreed slightly better
(0.46), with no evidence of a difference. v3's lowest end was below the experts on 18 of 30 scenarios and never above.
This is agreement with two experts who had earlier seen v3-aligned drafts, on scenarios used to develop the model; it
is not validation.

**Table 5.** Each model's risk level against the consensus (30 scenarios, Arm 2), with 95% card-cluster intervals. The
last column is C2 (v3 minus the model, Holm-adjusted p across five); for the experts' row it is C1.

| Model | QWK, lowest end | Same level | Below / above consensus | Tau-b | QWK, upper end | C2 or C1 |
|---|---|---|---|---|---|---|
| v3 | 0.43 [0.25, 0.62] | 40% (12/30) | 60% (18/30) / 0% (0/30) | 0.63 | 0.46 [0.05, 0.67] | |
| NHIMG-based model | 0.26 [0.11, 0.42] | 20% (6/30) | 77% (23/30) / 3% (1/30) | 0.48 | 0.38 [−0.03, 0.67] | +0.17 [0.02, 0.34]; 0.046 |
| v1 | 0.05 [0.01, 0.09] | 0% (0/30) | 100% (30/30) / 0% (0/30) | 0.40 | 0.10 [−0.03, 0.22] | +0.38 [0.22, 0.55]; <0.0001 |
| Equal-weight average | 0.04 [0.01, 0.07] | 0% (0/30) | 100% (30/30) / 0% (0/30) | 0.40 | 0.04 [0.00, 0.10] | +0.39 [0.22, 0.57]; <0.0001 |
| Privilege only | 0.18 [0.06, 0.32] | 7% (2/30) | 87% (26/30) / 7% (2/30) | 0.42 | −0.03 [−0.34, 0.30] | +0.25 [0.11, 0.41]; <0.0001 |
| Worst case | 0.46 [0.05, 0.67] | 43% (13/30) | 13% (4/30) / 43% (13/30) | 0.36 | one value | −0.03 [−0.24, 0.32]; 0.89 |
| Expert A against Expert B | 0.70 [0.39, 0.88] | 70% (21/30) | | 0.65 | | C1: −0.28 [−0.44, −0.04] |

Notes [evidence-backed]. Worst case equals v3's upper end on every scenario. v3 Arm 1: lowest end identical, upper end
0.53. Tau-b intervals and AC2 are in the results files.
v2 (reference) is not shown: its actions equal the Report 5 labels on all 29 scenarios it scores, so it would measure
agreement with the labels, not with a model (researcher's choice after the results).

**The expert reference.** Ratings were identical on 21 scenarios, one level apart on 8 and two or more apart on 1.
Alpha passed the gate by 0.009, and its 95% interval (0.35 to 0.89) extends well below the gate. No expert used
Very low; the consensus was Low on 1 scenario, Moderate on 3, High on 16 and Very high on 10. "Not enough
information" flags: Expert A 5, Expert B 3, on 7 scenarios in all, each also rated.

**Sensitivities** (pre-specified). *Ties to the lower level*: v3 0.60 [0.39, 0.76]; C1 −0.11 [−0.32, 0.15]; worst
case 0.35, and v3 minus worst case +0.25 [−0.01, 0.62], Holm p 0.065, not rejected; the other four C2 comparisons
still favour v3. *S29 as a gap card*: v3 0.43; worst case 0.38; v3 minus worst case +0.05, not rejected; other C2
results unchanged. *Single-rater scenarios*: none. The NHIMG-based comparison is narrow: in two critic re-runs with 20
other bootstrap seeds each, its Holm-adjusted p ranged from 0.04 to 0.06 and exceeded 0.05 for 1 and 2 of the 20. The
range is reported in the text rather than a count, because the count changes from one set of seeds to the next.
*Cards two or more levels apart left out* and *cards either expert flagged left out*: Table 5b, as aggregate figures
only (section 2.5).

**Table 5b.** Pre-specified sensitivities (Arm 2, lowest end against the consensus, 95% card-cluster intervals).
Aggregates only: no scenario IDs. C2 is v3 minus the model, with the
Holm-adjusted p across five.

| Check | Scenarios left out | v3 QWK | Worst case QWK | Expert A against Expert B | C1 | C2, NHIMG-based model | Other C2 (Holm at 0.05) |
|---|---|---|---|---|---|---|---|
| Primary (Table 5) | none | 0.43 [0.25, 0.62] | 0.46 [0.05, 0.67] | 0.70 [0.39, 0.88] | −0.28 [−0.44, −0.04] | +0.17 [0.02, 0.34]; 0.046 | v1, equal-weight, privilege only rejected; worst case −0.03 [−0.24, 0.32], not |
| Ties to the lower level | none | 0.60 [0.39, 0.76] | 0.35 [−0.07, 0.62] | 0.70 [0.39, 0.88] | −0.11 [−0.32, 0.15] | +0.33 [0.17, 0.49]; <0.0001 | v1, equal-weight, privilege only rejected; worst case +0.25 [−0.01, 0.62], not |
| S29 as a gap card | none (inputs changed) | 0.43 [0.25, 0.62] | 0.38 [0.02, 0.62] | 0.70 [0.39, 0.88] | −0.28 [−0.44, −0.04] | +0.17 [0.02, 0.34]; 0.046 | v1, equal-weight, privilege only rejected; worst case +0.05 [−0.18, 0.37], not |
| Cards two or more levels apart left out | 1 | 0.43 [0.25, 0.63] | 0.46 [0.02, 0.69] | 0.79 [0.58, 0.91] | −0.36 [−0.47, −0.21] | +0.17 [0.02, 0.34]; 0.056, **not rejected** | v1, equal-weight, privilege only rejected; worst case −0.03 [−0.25, 0.35], not |
| Cards either expert flagged left out | 7 | 0.49 [0.26, 0.72] | **0.61 [0.17, 0.76]** | 0.71 [0.35, 0.89] | −0.22 [−0.40, 0.03] | +0.19 [0.01, 0.40]; 0.076, **not rejected** | v1, equal-weight, privilege only rejected; worst case −0.13 [−0.30, 0.19], not |

Sources: rows 1 to 3, `output/` (Table 5 and `sensitivities.csv`); rows 4 and 5, the run's local review files, kept
out of git under the 2026-11-26 storage ruling (Appendix A.5.1). Single-rater scenarios: none, so that check equals
the primary analysis.

Reading of Table 5b [evidence-backed for the figures]. **The NHIMG-based comparison does not hold in either of the
two checks**: v3's lead stays positive (+0.17 and +0.19) and its unadjusted intervals stay just above zero, but the
Holm-adjusted p is 0.056 and 0.076, above 0.05, so Holm does not reject. Together with the 0.04 to 0.06 range under
other seeds, v3's lead over the NHIMG-based model is not robust. The comparisons with v1, the equal-weight average and
privilege only are rejected in every check; the comparison with worst case is rejected in none. **Worst case (v3's
upper end) agreed better than v3's lowest end in three of the five rows**: the primary analysis (0.46 against 0.43),
cards two or more levels apart left out (0.46 against 0.43) and, most clearly, cards either expert flagged left out
(0.61 against 0.49), with no evidence of a difference in any of them (v3 minus worst case −0.03, −0.03 and −0.13; all
intervals include zero). Leaving out the cards
two or more levels apart raises the experts' agreement with each other (0.79) and widens v3's gap to them (C1 −0.36).
In the flag check, alpha is 0.670 [0.30, 0.89], 0.003 above the gate, so the "tentative" label still applies; alpha
for the other check is not in the stored results. [opinion] These checks are on subsets of the 30 development scenarios
with the same two experts; they show how fragile the NHIMG-based comparison is and do not change any other reading.

**Exploratory.** The consensus lies inside v3's range on 26 of 30 scenarios, and inside the NHIMG-based model's
wider ranges on 26 of 30 (a count added after the results, from the card-by-card results file; not pre-specified).
The partial- against full-evidence comparison shows no evidence of a difference for v3 (0.09 [−0.29, 0.43]). The
breach-analogue comparison is descriptive only (tagged 0.43, untagged 0.36 on 8 scenarios; difference 0.07, no
interval).

**Breach-analogue floor check** [evidence-backed for the counts; added after the results were known; exploratory].
This check asks whether each model's lowest end reaches High on the cards that share a pattern with a reported kind of breach (for one of the risks, the one behind S04, the source
gives no incident). It
departs from P-024, which keeps the nhimg.org material out of judging models, and the breach mapping
(`nhimg-breach-coverage.md`, section 3) was not re-coded independently as analysis plan section 12.2 required; the
mapping is our opinion, and the source page's breach examples are unverified. The primary set is the plan's
pre-specified breach-analogue tag (section 12.2: 22 cards, S02 to S10, S14, S16 to S23, S25, S26, S28, S30). Two
secondary sets were chosen after the ratings were seen: the 19 cards mapped to the six risks marked covered, and the 7
closest matches. The cards share a pattern with a reported kind of breach; they are not the breaches, so "should be
High" is our assumption. Source: `results/2026-11-27-incident-pattern-floor-check/`.

**Table 5a.** Lowest end below High (a miss), breach-analogue cards (Arm 2). Counts only; no significance tests.

| Model | Misses, tag (22) | Upper end also below High (of 22) | Misses, covered (19) | Misses, closest (7) | Misses, untagged (8; descriptive) |
|---|---|---|---|---|---|
| v3 | 9 | 0 | 7 | 3 | 5 |
| NHIMG-based model | 11 | 0 | 10 | 5 | 8 |
| v1 | 22 | 20 | 19 | 7 | 8 |
| Equal-weight average | 22 | 22 | 19 | 7 | 8 |
| Privilege only | 15 | 5 | 12 | 6 | 7 |
| Worst case | 0 | 0 | 0 | 0 | 3 |
| Expert consensus (reference) | 2 | | 2 | 0 | 2 |

On the 22 tagged cards v3 misses S02, S04, S07, S08, S09, S19, S20, S22 and S23; on each, its upper end is High or
above. The NHIMG-based model misses 8 of the same cards, plus S18, S25 and S26. The consensus is below High on S07 and
S09, so those two misses are against the rule, not the experts. v3 also misses 5 of the 8 untagged cards, so the check
largely restates its general downward offset rather than a gap specific to breach-like cards [opinion].

**Reading** [opinion]. The experts rated most scenarios High or Very high (26 of 30). v3's lowest end is a floor under
its evidence rules, so comparing it with a point rating builds in a downward miss; that comparison was pre-specified
(the lowest end drives the decision), and the miss shows.
Level agreement is not ordering: v3 orders the scenarios closer to the experts (tau-b 0.63) than worst case (0.36).
With borderline reliability and the limits in section 5, this ranks no model and shows none is right.

### 3.9 Model evolution: v1 to v2 to v3 [evidence-backed]
- **v1 to v2.** The additive scorecard was replaced by a maximum-severity model with 18 signals and a 5 x 5 matrix.
- **v2 to v3** (SPEC_v3 section 1). 17 signals (least-privilege gap added; two merges); permission depth and boundary
  crossing moved from likelihood to impact; likelihood the worse of hygiene and exposure; impact bounded by
  consequence; a matrix tailored from NIST SP 800-30 Table I-2; output split into risk level, decision and gap flag;
  new rules (cap 75, damage floor, consequence bound, partial ranges); a gap only when the range spans more than one
  level, where v2 sends any uncertain signal to the evidence-gap action.

**Table 6.** v2 on its own 29 cards against v3 on its own 12 resolved cards (Arm 2). Not like-for-like.

| Measure | v2 (own data) | v3 (own resolved cards) |
|---|---|---|
| Missing, category-sensitive | 72% (94/130) | 72% (43/60) |
| Missing, decision changed | 82% (106/130) | 38% (23/60) |
| Degraded, category-sensitive | 39% (51/130) | 43% (26/60) |
| Degraded, decision changed | 82% (106/130) | 30% (18/60) |
| Incorrect, category changed | 22% (51/235) | 23% (24/106) |
| Exact category achievable, evidence only | 48% (14/29) | 58% (7/12) |

**Reading** [opinion]. The envelope rates are close; the difference is in decisions. v3 changes decisions under missing or
degraded evidence far less often than v2, because of the change in the missing-evidence rule. This does not show that
v3 handles evidence better. v1 and v3 read the same coded inputs: on these cards, under the shared policy, v1 never
issues HIGH or CRITICAL, and its lowest end is below the experts' consensus on all 30 scenarios (section 3.8).

**Post-hoc check: v2 on the v3 inputs** [evidence-backed; exploratory, chosen after all results, including the expert
round, were known; not pre-specified]. v2 was also run on the same 30 coded cards as the six models, translated by the
lab's reverse mapping (Appendix A.6, F17 and F18). The two copied signals do not change any result, because likelihood
is the maximum over all its signals. v3 D4.3 is dropped, so Arm 1 and Arm 2 are identical for v2, and its 9 missing, 9
degraded and 14 wrong-value tests on D4.3 are no-op rows, left out as for privilege only. Under its own policy, v2's
decision changed in 28% (29/103) of missing tests, inside the six models' 23% to 34%. On the 7 cards it resolves, the
rate was 71% (29/41), against 27% (11/41) for the same rows under the shared policy. Under the shared policy its rates
were 29% (30/103) for missing, 17% (18/103) for degraded and 21% (38/183) for wrong values. The 82% in Table 1
therefore reflects v2's own data, on which every card it scores is complete, as well as its missing-evidence rule.
v2's lowest end agreed with the two experts' consensus at QWK 0.46 (95% CI 0.20 to 0.69), against 0.43 for v3 (paired
difference +0.03, −0.12 to 0.15; descriptive only). On the same inputs, v3 is not shown to agree better with the
experts than its predecessor. The two gave the same lowest level on 21 of 30 cards. Where they differed, v2 was higher
and closer to the consensus on 8 and v3 on 1. On 6 of the 8, the cause was the risk matrix at low impact (Report 5's
matrix gives one level more than v3's tailored matrix); on 2, it was v2's reading of permission depth as likelihood.
This is agreement with two experts on development cards, not validation. Source:
`results/2026-11-28-v2-on-v3-inputs/` (card-level check in `card-level/`).

### 3.10 Sensitivity to the recode and to S29 [evidence-backed]

All from `results/2026-11-14-v2-before-after/` and `results/2026-11-14-v2-s29-gap-sensitivity/`. The recode was made
after results existed, so this is a disclosure, not a robustness result.

- **Baselines.** v3 changed one decision per arm: S29, INVESTIGATE to MONITOR_REMEDIATE. v3's Arm 2 gap cards rose from
  16 to 18. Other models, cards with a changed decision in Arm 2: v1 5; equal-weight 2; privilege only 2; worst case 6;
  NHIMG-based model 0. Worst case's down-moves are S23 (permission depth became supported, so the capability rule no longer
  acts) and S29.
- **Report 5 table, missing, decision changed**: v3 25% (28/114) to 29% (32/112); v1 30% (34/114) to 28% (31/112);
  equal-weight 30% (34/114) to 29% (32/112); privilege only 33% (11/33) to 34% (11/32); worst case 26% (30/114) to
  33% (37/112); NHIMG-based model unchanged at 23% (24/106). v3 missing, point rows: 59% (39/66) to 72% (43/60), on a smaller
  card set (14 to 12 cards).
- **Assumed normal to missing**, v3: 0% (0/345) to 4% (12/331), all 12 on S29.
- **Label agreement**, v3: Arm 2 67% (20/30) to 63% (19/30); Arm 1 70% (21/30) to 67% (20/30); both changes from S29.
- **S29 as a gap card** (S29 back at its earlier partial range): the recode then changes no v3 baseline decision; label
  agreement returns to 67% (20/30) in Arm 2; v3 assumed-normal-to-missing changes 0 of 331 decisions. Agreement with
  the two experts under these inputs is in section 3.8 (v3 unchanged at 0.43; worst case 0.46 to 0.38).

**Reading** [opinion]. The recode mostly moved v3's ranges and flags, not its decisions. It was ruled after results and
the earlier review round's ratings had been seen. The rules were written as text, not as agreement targets, but nothing
that moved with the recode is evidence of improvement. Much of what moved depends on one card, S29.

### 3.11 Azure lab (illustration; verification only) [evidence-backed]

Five lab cards; counts only; never pooled with S01 to S30. Signal models in Arm 2 (Arm 1 is identical on every card).
Sources: `results/2026-11-27-azure-lab-scoring-q130/`, `results/2026-11-27-azure-lab-scoring/nhimg/`,
`results/2026-11-27-azure-lab-extraction-q130/run_manifest.json`, `results/2026-11-25-azure-lab-intent-predictions/`.

**Observability.** The primary view has 85 cells (5 cards, 17 signals). After the missing-coding rule: 20 supported,
23 supported zero, 42 missing, 0 partial range, none assumed normal. Before that rule the extraction gave 16
missing, 2 partial range, 44 supported (24 of them unscored) and 23 supported zero. Telemetry only: 6 supported, 19
supported zero, 60 missing. Causes of the 42 missing cells in the primary view:
- 26: observed, but no accepted scoring rule (sharing, workload binding, ownership, dormancy, network
  location and network exposure), including the 2 cells first extracted as partial ranges (L07 dormancy, L10
  sharing);
- 10: behaviour (volume and sequence) on all five cards; the history is shorter than the baseline period;
- 2: workload binding on the two service principals (this type has no native binding, by design, and none is declared);
- 2: network location on NHI07 (dormant by design, so no sign-in rows) and NHI10 (the IP address is empty on every
  sign-in row);
- 2: credential leakage on the two service principals (no leaked-credential feed in the export).

Two log sources gave nothing usable: storage logs had 0 rows in the window, and the last database audit record was 50
hours (about 2 days) before the cut-off.

**Table 7.** Seven models, telemetry plus declared (primary view). Cells: range; decision. NHIMG-based levels use the
guide's own scale (Note to Critical); no equivalence with the other scale is claimed.

| Card | v3 | NHIMG-based | v1 | Equal-weight | Privilege only | Worst case | v2 (reference) |
|---|---|---|---|---|---|---|---|
| L01 | High–Very high; HIGH | High–Critical; HIGH | Low–High; INVESTIGATE | Low–High; INVESTIGATE | Moderate; INVESTIGATE | Very high; CRITICAL | HIGH–CRITICAL; unresolved |
| L02 | High–Very high; HIGH | High–Critical; HIGH | Low–High; INVESTIGATE | Low–High; INVESTIGATE | Moderate; INVESTIGATE | Very high; CRITICAL | HIGH–CRITICAL; unresolved |
| L06 | High–Very high; HIGH | Medium–Critical; INVESTIGATE | Low–High; INVESTIGATE | Low–Moderate; INVESTIGATE | Moderate; INVESTIGATE | Very high; CRITICAL | HIGH–CRITICAL; unresolved |
| L07 | High–Very high; HIGH | Medium–High; INVESTIGATE | Low–High; INVESTIGATE | Low–Moderate; INVESTIGATE | Moderate; INVESTIGATE | Very high; CRITICAL | HIGH–CRITICAL; unresolved |
| L10 | High–Very high; HIGH | Medium–Critical; INVESTIGATE | Low–High; INVESTIGATE | Low–Moderate; INVESTIGATE | Moderate; INVESTIGATE | Very high; CRITICAL | HIGH–CRITICAL; unresolved |
| Pre-export prediction, all five | High; HIGH | none | Low; MONITOR_REMEDIATE | Low; MONITOR_REMEDIATE | Moderate; INVESTIGATE | High; HIGH | none |

v2's range is its possible category range; "unresolved" means final action INVESTIGATE with an evidence gap. Under
the action-to-level mapping of Appendix A.5 (row E7), HIGH–CRITICAL is High–Very high, the same range as v3's, so
"unresolved" reflects v2's decision rule (any uncertain signal sends the card to the evidence-gap action), not a lower
range. The v1 prediction is filed under its older label "v2". Every card has an evidence gap except under privilege only and
worst case.

- **v3 does not separate the five identities**: HIGH on all five. Its decision matched the pre-export prediction;
  its range did not (predicted High, observed High–Very high). Impact is High on all five cards, and its consequence
  part comes from declared inputs (target criticality 75 on all five). On L07 and L10 the HIGH comes from that declared consequence
  through the damage floor alone: likelihood spans Very low to Very high (driver "Impact only/damage floor" in
  `lab_predictions.csv`). On L06 the driver is the privilege gap with the floor, on L01 and L02 hygiene.
- **The other pre-export predictions**: v1, the equal-weight average and worst case differed from their predictions on
  all five cards, each moved upward by missing evidence (v1 and equal-weight from MONITOR_REMEDIATE to INVESTIGATE;
  worst case from High, HIGH to Very high, CRITICAL). Privilege only matched on all five
  (`results/2026-11-27-azure-lab-scoring-q130/comparison_with_predictions.csv`).
- **The NHIMG-based model is the only one whose decision separates them**: L01 and L02 (static secrets) HIGH, the
  three managed identities INVESTIGATE. The equal-weight ranges split on the same line (Low–High on L01 and L02,
  Low–Moderate on the others), with the same decision on all five. This rests on provisional codes and does not survive two of three exploratory changes to the
  coder's hardest calls (read reach unknown, or data sensitivity one step lower: L01 and L02 fall to INVESTIGATE).
  Under the third (target criticality coded from the declared tier), L06 joins L01 and L02 at HIGH.
- **v2 gives HIGH with a gap flag on all five** (range High to Very high; shared policy,
  results/2026-12-06-azure-lab-v2-shared-policy/).
- **Telemetry only**: every model gives INVESTIGATE on all five cards (v2 with a gap flag), except worst case (CRITICAL).

**Replays.** Removing any log source, shortening the window to 7 days or delaying the snapshot by 20 minutes (DG1 to
DG6) changes no output of any replayed model. Removing directory configuration (DG7) raises upper ends (v1 on 3
cards, equal-weight and privilege only on 5) and changes no decision. Removing resource configuration (DG8) changes
v3's decision on all five, HIGH to INVESTIGATE; v1, equal-weight and privilege only widen on all five; v2's range
widens on three (L06, L07, L10), which under the shared policy moves those three from HIGH to INVESTIGATE
(results/2026-12-06-azure-lab-v2-replays/); no other decision changes. (Corrected 2026-12-06: equal-weight widens on
all five in results/2026-11-27-azure-lab-scoring/replay_level_changes.csv, where the column labelled "v2" is v1.) Worst case changes in no replay. The NHIMG-based model was not
replayed. The "no output changes" result for DG1 to DG6 is close to automatic [opinion]: the sign-in, audit and
activity records began 0 to 2 days before the cut-off (Key Vault 27 days), and behaviour was already missing. DG2,
DG3b, DG3c, DG4, DG5-7, DG5-30 and DG6 leave every cell code as in the base view; of DG1 to DG6, only DG1 and DG3a
change any cell [evidence-backed, extraction manifest].

**Declared against observed** (reported, not corrected, except NHI02's credential type). The register gives NHI01 and NHI02 an owner, but the export
has no owner record for either; NHI06 has no owner tag. NHI02 is a service principal
that signs in with a client secret; its declared type was set to match (Appendix A.6, F12). NHI01's secret was registered as "treated as permanent"; its secrets have a lifetime of at most
180 days.

---

## 4. Discussion

**Facts this discussion rests on** [evidence-backed]: decision-change rates under one missing fact are 23% to 34% for the
six models; the direction differs by model (Table 2); v3's action rests on two or three facts on its resolved cards;
removing assumptions in v3 raises flags far more than it changes decisions; under-reporting changes v3's category more
often than over-reporting; v3's lowest end agreed with two experts' consensus at QWK 0.43, less than the experts with
each other, and sat below the experts on 18 of 30 scenarios (section 3.8).

**Answer to RQ1** [opinion]. On these cards, imperfect evidence changes *how* a decision moves more than *how often*. The
decisive evidence in v3 is what the identity can reach (consequence) and how much it can do there (permission depth and
the least-privilege gap). Much of that is the model's own design, which the study verifies rather than discovers. The
largest single influence was not a model rule. It was the convention that an unmentioned fact is normal: about two-thirds
of inputs were assumed normal, and the result held at a given level rests on that convention.

**Answer to RQ2** [opinion]. The combining style matters less to the rate of change than to its direction and to whether a
model can reach an urgent decision at all. The additive models never issue HIGH or CRITICAL on these cards, and worst case
sends almost everything to the top. Against two experts, tentatively, v3 agreed better than the additive models and
privilege only, and better than the NHIMG-based model by a small, not robust margin; its own upper end did no worse, and its lowest end
erred only downward. On the same inputs, its predecessor v2 also did no worse (post hoc, section 3.9); where the two
differed, the main cause was the risk matrix at low impact, not where permission depth enters the model. On the 22 breach-analogue cards, v3's lowest end fell below High on 9 and the additive models' on
all 22; the additive models' upper end also stayed below High on 20 (v1) and 22 (equal-weight average), while v3's
range, like the NHIMG-based model's, always reached High (section 3.8, Table 5a; exploratory, departs from P-024). The experts' high ratings are reached by worst case and v3's upper end far more often than by the averaging models (Tables 5 and 5a) [evidence-backed]; we read them as closer to a worst-signal view than to averaging [opinion], but the comparison
does not rank the models: two raters, borderline reliability and development scenarios do not support it. Level
agreement is also not queue order: worst case matches the experts' level about as often as v3 but orders the scenarios less
like them, which is consistent with implication 6 below.

**Implications for security teams** [opinion; suggestions from 30 synthetic development cards, not tested practice]:
1. **Record where each fact came from.** An inventory that separates "stated", "explicitly unknown" and "not mentioned"
   shows how much of a ranking rests on assumption.
2. **Verify the facts that decide the action first.** In v3 these were consequence and permission evidence. A team using
   another model should find its own decisive facts.
3. **Treat a gap flag as a work item.** A flagged identity at "investigate" means "collect these facts", not "low risk".
   v3's lowest end is a floor, not an estimate: two experts rated many scenarios higher (section 3.8).
4. **Check values that lower risk.** In v3, an under-reported value caused false reassurance more often than an
   over-reported value caused escalation (31% against 14%). Verifying risk-lowering claims (for example "read-only" or
   "non-production") targets the more damaging error for this model.
5. **Be cautious with averaging scorecards.** Averaging lets clean signals dilute one severe signal (Cox 2008 on coarse
   aggregation; the equal-weight model was built to test this).
6. **A worst-case rule does not prioritise** when most upper bounds are very high.

**The Azure lab** [opinion; facts in section 3.11]. The lab is one illustration, not a test of the models. On real
telemetry from a small tenant, missing evidence was large and structural: 42 of 85 primary-view cells were missing,
26 of them because no accepted rule scores an observed quantity, and the rest because of short history, dormancy by design,
type design, empty fields or absent feeds. Coding those observed quantities as missing widens every range and may hide differences that
scored evidence would show, so it partly limits separation; v3's identical HIGH decisions, however, were already in its
pre-export prediction (its ranges were not), and the one model whose decision separated the identities did so on
provisional codes that two of three coder-call changes undo. Declared inputs set v3's level: on L07 and L10 its HIGH
comes from declared consequence through the damage floor, with likelihood anywhere from Very low to Very high, and
without declared inputs (telemetry only) v3 gives INVESTIGATE on all five. In this lab, configuration evidence, not
log evidence, moved v3's decision.

**Criticism of the approach** [opinion]. A one-step change on a five-level scale measures closeness to a cell boundary as
much as robustness. The ordinal matrix is open to the objections in Cox (2008). The shared policy, the 25-point scale and
the range construction are common to all models, so no pattern here is robust to them. Comparing the bottom of a range
with an expert's point rating favours models that resolve high and penalises wide ranges. The study team wrote the
cards, the rules, the coding and the labels.

---

## 5. Limits

- **No ground truth; development data only** [evidence-backed]. Every figure describes behaviour on cards the design team
  wrote, coded and labelled. Nothing is held out.
- **Expert reference** [evidence-backed]. Two experts, who share the researcher's employer and had seen v3-aligned
  drafts in an earlier review round about 10 to 12 days before; on development scenarios; not held out. Reliability is
  borderline (alpha 0.68 [0.35, 0.89], just above the 0.667 gate), and the range is restricted (no Very low ratings;
  26 of 30 consensus values High or Very high), which can lower both alpha and kappa [opinion]. v3's gap to the experts depends on
  the pre-specified tie rule (C1 −0.28 with ties up, −0.11 with ties down). One response was saved but not formally
  submitted (confirmed final by the researcher). Scenarios appeared in a fixed order. Two pre-specified sensitivities
  (cards two or more levels apart left out; flagged cards left out) are reported as aggregates only, to protect
  individual ratings; in both, v3's lead over the NHIMG-based model is not significant after the Holm correction (Holm p 0.056 and 0.076; Table 5b). With one card removed
  in the first check, a reader could identify that card from the published per-card consensus; this reveals at most a
  two-level disagreement on one synthetic scenario, with no names. The researcher designed the scenarios, labels and model, and had seen
  every model output [evidence-backed]; any carry-over from the earlier drafts would flatter v3 [opinion].
- **Recode after results** [evidence-backed]. The inputs were recoded, and edge cases ruled, after results and the earlier
  review round's ratings had been seen, by people who were not blind. S29 was coded three times with its label known.
- **Card-wording ambiguity and coding independence** [evidence-backed]. Free text did not map cleanly to signals. Both
  coding paths came from the design side, and the NHIMG-based codes are a provisional AI first pass. No blind second
  coder has measured the ambiguity.
- **Assumed-normal share** [evidence-backed]. 65% of Arm 2 inputs are assumed normal, so v3's ranges are bounds under its
  rules, not bounds on the identity.
- **Selection and design effects** [evidence-backed]. Per-signal and MSE results use no-gap cards only, which guarantees
  that gap-opening signals are evidenced and makes rare signals untestable. The influence of consequence, the direction
  of change and the flag-not-decision split largely follow from v3's rules and the shared range rule.
- **Card-set dependence** [evidence-backed]. All-card rates mix rows that cannot fail with rows that can; point-baseline
  rows come from each model's own resolved cards.
- **Pattern safeguards omitted** [evidence-backed]. The pattern computation used B = 2,000 and omitted the planned effect
  size, Holm correction and policy-free check. The three deferred numbers were never set.
- **v2 comparable only post hoc** [evidence-backed]. Its Table 1 column runs on its own data and policy. The post-hoc
  run on the shared inputs (section 3.9) drops v3 D4.3 and was chosen after the results were known.
- **Small samples** [evidence-backed]. Thirty clustered cards give wide intervals; with two experts, expert variance cannot
  be estimated, and the intervals cover scenario sampling only.
- **Checks by one AI system** [opinion]. The cross-checks were made by AI agents of one system under the researcher's
  direction. The critic's recomputation is independent code, not an independent team.
- **Azure lab** [evidence-backed]. One tenant, one snapshot and five identities, all built and declared by the
  researcher; their activity was generated by the researcher's traffic script. Several choices were made after the
  export: coding unscored observed cells as missing, which widens ranges; adding two models with new mapping rules;
  extending an accepted credential-validity rule to NHI02; and NHIMG-based codes from a repository agent who was not blind to the extraction. The lab results are
  verification only and are never pooled with S01 to S30.
- **Coverage** [opinion on the mapping]. Three OWASP NHI risks have no primary card, and machine credentials that survive
  offboarding are not covered.
- **No independent standards-based reference.** [evidence-backed] v3 has no weights; it takes the worst signal
  (section 2.3). Its specification names one external source, NIST SP 800-30 Table I-2, from which
  the matrix is tailored; section 2.3 also names
  NIST SP 800-53 AC-6, OWASP NHI5, CISA SSVC and FIRST CVSS v4.0 (the last used only to separate exploitability from
  impact) as design sources. MITRE ATT&CK and CISA's Known Exploited Vulnerabilities catalog are not v3 sources; they
  list techniques and exploited vulnerabilities, and none of these sources rates scenarios, so a rubric would have to
  be built and applied. [opinion] A rating derived from OWASP NHI or CVSS would not be independent of v3.
  [evidence-backed] Public incident disclosures are positives only (the reasoning of P-023), so blind coding of them
  would show whether a model rates known incidents high, not whether it rates benign cases low, and their documented
  outcomes rarely include a risk level. [opinion] Their independence from v3's sources is also not assured, because
  the OWASP NHI Top 10, a v3 design source, describes the same kinds of incident. A concrete first step is to code and
  run the three gap cards already written from public disclosures (G01 to G03, section 2.2). A larger expert panel
  rating blind is the other route.
- **Citations** [evidence-backed]. Bibliographic details of Cohen (1968), Cameron et al. (2008), Holm (1979), Gwet (2008), Hubbard and Evans (2010) and Kendall (1945) were confirmed from public records; their full texts were not read. The 0.800 and 0.667 thresholds in Krippendorff (2004, p. 241, section 11.4.4) were checked against the printed page. The rule for values below 0.667 falls on the page after and was not seen; the paper treats it as the study's own pre-set rule.

---

## 6. Conclusion

On 30 synthetic development cards, six transparent models changed their decision in 23% to 34% of single missing-fact
tests, against 82% for the earlier 18-signal model on its own data (28% on the same inputs, post hoc). The models differ in the direction of change, not mainly in its rate.
v3 softens urgent decisions into investigation and never drops below it; the additive models are lifted from low
baselines and never reach an urgent decision; worst case escalates. In v3, two or three verified facts guaranteed at least
the current priority on all 12 resolved cards and kept the decision on 11 of them. Those facts were mostly consequence and permission evidence, partly
because of the model's own rules. The held priority itself rests on a convention that unmentioned facts are normal.
Against two experts who rated the 30 scenarios without drafts, v3's lowest end agreed at QWK 0.43, less than
the experts agreed with each other, and erred only downward; tentatively, it agreed better than the additive models,
privilege only and, by a small, not robust margin, the NHIMG-based model, but no better than its own upper end or,
on the same inputs (post hoc), than v2. This is agreement with two
experts on development scenarios, not validation. The next steps that could turn these exploratory results into
evidence are a blind second coder, held-out cards written outside the design team, and more expert raters, independent
of the design team, who rate risk and action on those cards. Blind coding of public incident disclosures, starting with
the three gap cards G01 to G03, would add a reference from outside the design team [opinion]; it would contain
positives only, and its independence from v3's sources is not assured [evidence-backed for "positives only";
opinion for independence].

---

## References

Bradbury, D. (2023, November 3). *Unauthorized access to Okta's support case management system: Root cause and
remediation*. Okta Security.
https://sec.okta.com/articles/2023/11/unauthorized-access-oktas-support-case-management-system-root-cause/

Cameron, A. C., Gelbach, J. B., & Miller, D. L. (2008). Bootstrap-based improvements for inference with clustered
errors. *The Review of Economics and Statistics, 90*(3), 414–427. https://doi.org/10.1162/rest.90.3.414

Cohen, J. (1968). Weighted kappa: Nominal scale agreement provision for scaled disagreement or partial credit.
*Psychological Bulletin, 70*(4), 213–220. https://doi.org/10.1037/h0026256

Cox, L. A., Jr. (2008). What's wrong with risk matrices? *Risk Analysis, 28*(2), 497–512.
https://doi.org/10.1111/j.1539-6924.2008.01030.x

Cybersecurity and Infrastructure Security Agency. (2022). *CISA stakeholder-specific vulnerability categorization
guide*. https://www.cisa.gov/sites/default/files/publications/cisa-ssvc-guide%20508c.pdf

FIRST. (2023). *Common Vulnerability Scoring System version 4.0: Specification document*. Forum of Incident Response
and Security Teams. https://www.first.org/cvss/v4.0/specification-document

Gwet, K. L. (2008). Computing inter-rater reliability and its variance in the presence of high agreement. *British
Journal of Mathematical and Statistical Psychology, 61*(1), 29–48. https://doi.org/10.1348/000711006X126600

Holm, S. (1979). A simple sequentially rejective multiple test procedure. *Scandinavian Journal of Statistics, 6*(2),
65–70. https://www.jstor.org/stable/4615733

Hubbard, D., & Evans, D. (2010). Problems with scoring methods and ordinal scales in risk assessment. *IBM Journal of
Research and Development, 54*(3), Article 2, 2:1–2:10. https://doi.org/10.1147/JRD.2010.2042914

Joint Task Force. (2020). *Security and privacy controls for information systems and organizations* (NIST Special
Publication 800-53, Rev. 5). National Institute of Standards and Technology. https://doi.org/10.6028/NIST.SP.800-53r5

Joint Task Force Transformation Initiative. (2012). *Guide for conducting risk assessments* (NIST Special Publication
800-30, Rev. 1). National Institute of Standards and Technology. https://doi.org/10.6028/NIST.SP.800-30r1

Kendall, M. G. (1945). The treatment of ties in ranking problems. *Biometrika, 33*(3), 239–251.
https://doi.org/10.1093/biomet/33.3.239

Krippendorff, K. (2004). *Content analysis: An introduction to its methodology* (2nd ed.). Sage.

Masters, B. (2025, December 10; updated 2025, December 18). *Active exploitation of Gladinet CentreStack/Triofox
insecure cryptography vulnerability*. Huntress.
https://www.huntress.com/blog/active-exploitation-gladinet-centrestack-triofox-insecure-cryptography-vulnerability

NHI Mgmt Group. (2026, October 24). *NHI risk scoring guide: Prioritising machine identity risk* (L. Choda, Ed.).
https://nhimg.org/nhi-risk-scoring-guide

OWASP Foundation. (2025). *OWASP Non-Human Identities Top 10 – 2025*.
https://owasp.github.io/www-project-non-human-identities-top-10/2025/

Zaman, S., Strubhart, C., & Bourzikas, G. (2025, September 2). *The impact of the Salesloft Drift breach on
Cloudflare and our customers*. The Cloudflare Blog. https://blog.cloudflare.com/response-to-salesloft-drift-incident/

"Report 5" is the project's own earlier work and is used in this paper as a label for that earlier model, protocol and
data, not as a cited reference.

---

## Appendix A. Assumptions and coding rules

Status is copied from `docs/context/DECISIONS.md` as recorded on 2026-11-24 (section A.5, rows A2, A3, A7, A9, B10, D3, D4 and D15:
2026-11-26; rows F23 to F41: 2026-11-25; rows F1 to F22, F42 and F43: 2026-11-28). **Accepted** = the log marks it Accepted.
**Proposed** = the log does not mark it Accepted; this includes researcher rulings that the log records with "formal status
to be marked by the researcher". No status was changed or upgraded.

### A.1 Evidence codes and arms

| # | Assumption or rule | Status | Source |
|---|---|---|---|
| A1 | Unknowns are ranges; an evidence gap gives at least INVESTIGATE; the upper bound sets priority | Accepted (D-008) | DECISIONS; SPEC_v3 4 |
| A2 | Code S: a stated fact fixes the value (low = high = value) | Accepted (researcher 2026-11-26, as specified in SPEC_v3) | SPEC_v3 4 |
| A3 | Code S0: explicit absence of the risky condition (0, 0) | Accepted (researcher 2026-11-26, as specified in SPEC_v3) | SPEC_v3 4 |
| A4 | Code A: an unmentioned fact is assumed normal (0, 0), kept unchanged for this study; the difference from the guide's "unknown, not low" is reported as a finding | Proposed (researcher choice 2026-11-13, recorded) | DECISIONS (P-044 rulings section) |
| A5 | Code M: the card explicitly marks the fact unknown (0, 100) | Accepted as part of D-008 (ranges) | DECISIONS; SPEC_v3 4 |
| A6 | Code R: a stated fact sets a floor, ceiling open (R15) | Accepted (D-011, flagged by the critique for re-examination) | DECISIONS |
| A7 | Code NA: not applicable is excluded, not unknown (R10) | Accepted (researcher 2026-11-26, as specified in SPEC_v3) | SPEC_v3 4 |
| A8 | Least-privilege gap D4.3 added, scored 0/25/50/75/100 | Accepted (D-003) | DECISIONS |
| A9 | Arm 1: D4.3 assumed normal (0) where "Access needed" is "Not stated"; Arm 2: D4.3 missing there; no other cell differs | Accepted (researcher 2026-11-26, as specified in SPEC_v3) | SPEC_v3 |
| A10 | Arm 2 as the comparator for expert data | Proposed (P-003) | DECISIONS |
| A11 | Arm 2 primary for every reported result; Arm 1 as the side check | Proposed (researcher choice 2026-11-15, recorded) | DECISIONS |
| A12 | D4.3 enters likelihood capped at 75 | Accepted (D-004) | DECISIONS |

### A.2 v3 model rules

| # | Rule | Status | Source |
|---|---|---|---|
| B1 | Risk level kept separate from decision | Accepted (D-001) | DECISIONS |
| B2 | Permission depth and boundary crossing are impact (capability), not likelihood | Accepted (D-002) | DECISIONS |
| B3 | Signal merges (old D2.4 into D1.2, old D3.4 into D3.2); D6.2 describes the asset only | Accepted (D-005) | DECISIONS |
| B4 | Matrix tailored from NIST SP 800-30 Table I-2; unmodified matrix as sensitivity | Accepted (D-006) | DECISIONS |
| B5 | **Damage floor** (R13): impact high or above gives risk at least high; floor-only high gives the "review now" action | Accepted (D-007) | DECISIONS |
| B6 | Score the identity's condition, not the root cause | Accepted (D-009) | DECISIONS |
| B7 | Review cards are the single source of facts | Accepted (D-010) | DECISIONS |
| B8 | Damage bounded by consequence (R14) | Accepted (D-011, flagged for re-examination) | DECISIONS |
| B9 | Keep 30 development scenarios | Accepted (D-012) | DECISIONS |
| B10 | **R11** (capability rule): if D4.1 and D4.2 are both A or NA and the low-vector likelihood is at least moderate, the high D4.1 becomes 100 | Accepted (researcher 2026-11-26, as specified in SPEC_v3 4.2) | SPEC_v3 |
| B11 | R11 wording fix (option A: "lowest and highest results under the evidence rules, including R11"); no behaviour change | Proposed (P-009; researcher chose option A 2026-11-11, recorded) | DECISIONS; SPEC_v3 4.3 |
| B12 | Model scope: exposure conditions only; misuse wording neither scored nor coded unknown | Proposed (Q34 ruling, recorded; wording added to SPEC_v3) | DECISIONS |
| B13 | Primary configuration frozen (tailored matrix, cap 75, floor on, bound on); sensitivities never chosen by agreement | Proposed (P-011, P-016) | DECISIONS |

### A.3 Coding rules (coding rule v2 and its rulings)

| # | Rule | Status | Source |
|---|---|---|---|
| C1 | One rule for every signal: explicit unknown = M (or R from a stated floor); unmentioned = A; D4.3 "Not stated" follows the arm; re-run all experiments | Proposed (researcher choice answering Q85, recorded) | DECISIONS |
| C2 | Coding rule v2 text, decision tests T1 to T8 and the recode list | Proposed (P-067) | DECISIONS; `arm-coding-rule-v2.md` |
| C3 | Governing principle: an explicit-unknown phrase opens only the signal whose subject it names; event wording is not an unknown (applied to S02, S08, S15 asset consequence) | Proposed (Q110 to Q112 ruling, recorded) | DECISIONS |
| C4 | "No current owner is specified/identified" states the orphaned condition (S06, S08 ownership supported 50) | Proposed (Q97 ruling, recorded) | DECISIONS |
| C5 | Activity records "not supplied" are not coded missing | Proposed (Q100 ruling, recorded); **superseded 2026-12-05** (post hoc ruling: D3.1-D3.3 missing on S03, S08, S19, S21, S30 and six use-unknown cards) | DECISIONS |
| C6 | "No evidence of external publication is supplied" is no reported event (S03 leakage unchanged) | Proposed (Q101 ruling, recorded) | DECISIONS |
| C7 | S01 and S29 permission depth supported 25 ("nothing further beyond the stated grant") | Proposed (Q96 and Q109 rulings, recorded; Q109 reverses Q95) | DECISIONS |
| C8 | S29 least-privilege gap supported 25 ("lowest level the stated words certainly meet"); third coding of S29, label known | Proposed (Q109 follow-on ruling, recorded) | DECISIONS |
| C9 | S29 first recode to a partial range from 25 (2026-11-11) | Proposed (P-004; researcher choice recorded) | DECISIONS |
| C10 | S23 permission depth supported 50 | Proposed (Q113 ruling, recorded; replaces Q102) | DECISIONS |
| C11 | S13 least-privilege gap partial range from 25 | Proposed (Q103, accepted as a block, recorded) | DECISIONS |
| C12 | S19 target criticality M to A; S21 target criticality R to S:25 | Proposed (Q98 ruling, recorded) | DECISIONS |
| C13 | Five A/S0 switches (S01, S24, S25 boundary and trust); normal-operation cells left as coded and disclosed | Proposed (Q99, accepted as a block, recorded) | DECISIONS |
| C14 | Six small wording calls (S04, S17, S22, S26, S28) | Proposed (Q104, accepted as a block, recorded) | DECISIONS |
| C15 | S16 and S20 asset consequence assumed normal (inventory remarks are not stated facts) | Proposed (Q108 ruling, recorded) | DECISIONS |
| C16 | Card text not rewritten; ambiguity reported as a limitation; blind second coder; structured 17-row format for new cards | Proposed (Q110 to Q112 consequences, recorded) | DECISIONS |
| C17 | Write the Arm 1 rule exactly and classify all cells; blind second-coder provenance codes | Proposed (P-065, P-066) | DECISIONS |
| C18 | Anchor text: Report 5 Appendix A score tables govern, with SPEC_v3 revisions; new text only for gaps G1 to G10 | Proposed (P-070; Q114 rulings, recorded) | DECISIONS |
| C19 | NHIMG-based coding: direct coding of cards against the guide, no crosswalk | Accepted (P-026) | DECISIONS |
| C20 | NHIMG-based impact scored from three parts (privilege, criticality, data sensitivity) | Accepted (P-025) | DECISIONS |
| C21 | Frozen card-coding rubric v1; first-pass codes provisional | Accepted (P-029) | DECISIONS |
| C22 | NHIMG-based correction S04 exposure 7 to 7p | Proposed (P-068; Q105 accepted as a block, recorded) | DECISIONS |
| C23 | NHIMG-based stress steps: 2 points on its own scale; control never shifted; full steps only | Proposed (Q67 ruling, recorded) | DECISIONS |
| C24 | NHIMG-based override flag becomes unknown when its premise is removed | Proposed (Q38 ruling, recorded) | DECISIONS |
| C25 | Full/partial evidence label rule (Evidence limits field; clarifications 1 to 3) | Proposed (Q33 rulings, recorded) | DECISIONS |

### A.4 Other models, experiments and the shared policy

| # | Rule | Status | Source |
|---|---|---|---|
| D1 | Baseline definitions: privilege only (B1), equal-weight average (B2), worst case (B3) | Proposed (P-015, P-001) | DECISIONS |
| D2 | Model lineup and NHIMG-based model revision 2, with perturbation equivalents; the dimension is the cross-model unit | Accepted with amendment (P-030); lineup Proposed (P-019, P-020 remainder) | DECISIONS |
| D3 | Name of the second model in the decisions log: "NHIMG-based model" | Accepted (R-6) | DECISIONS |
| D4 | Paper names v1, v2, v3, NHIMG-based model, equal-weight average, privilege only, worst case ("NHIMG-based model" replaces "guide-based" in the paper) | Proposed (researcher naming instruction 2026-11-14 and researcher choice 2026-11-26, recorded) | DECISIONS |
| D5 | v1 crosswalk X1 and shared policy D-a; v1 written contract | Proposed (P-051, P-052, recorded "yes") | DECISIONS |
| D6 | Row statuses tested / no-op / not applicable / degenerate; only tested rows in rates | Proposed (P-053) | DECISIONS |
| D7 | Generalised MSE and its comparison measure | Proposed (P-054, P-055) | DECISIONS |
| D8 | Report 5 protocol on six models, all 30 cards, recoded inputs | Proposed (researcher decision 2026-11-14, recorded; P-062, P-069) | DECISIONS |
| D9 | Point-baseline rows lead the Report 5 table | Proposed (P-071) | DECISIONS |
| D10 | S29-as-gap sensitivity | Proposed (P-072; run approved) | DECISIONS |
| D11 | Unknown-rule swap as an appendix-only sensitivity | Accepted (R-5); its exact form Proposed (P-044, P-046) | DECISIONS |
| D12 | No "most contributing dimension" sentence without a common card set, direction split and policy-free outcome | Proposed (P-058) | DECISIONS |
| D13 | Shared decision table and range rule for all models except worst case | Accepted for v3 (D-008); Proposed for the other models (P-015, P-019) | DECISIONS |
| D14 | Bootstrap B = 10,000 | Proposed (Q32, recorded) | DECISIONS |
| D15 | Deferred numbers (non-inferiority margin, reliability threshold, pattern effect size) | Proposed (P-036 to P-038; deferred, never set). For the expert round, the accepted plan sets its own gate and no margin (row E3) | DECISIONS |
| D16 | Study described as a "pilot" in the log; this paper says "exploratory study" | Proposed (P-032, recorded) | DECISIONS |

### A.5 Expert reference

| # | Assumption or rule | Status | Source |
|---|---|---|---|
| E1 | Experts rate without drafts or model output | Accepted (R-1); met in the round used as the reference: no draft or model output was shown | DECISIONS |
| E2 | Researcher does not act as an expert rater | Accepted (R-3); the reference uses Expert A and Expert B only | DECISIONS |
| E3 | Analysis plan for the expert round: consensus, primary measure, reliability gate (0.667; "tentative" up to 0.800), C1 with no margin, C2 with Holm, secondary and exploratory lists; committed before ratings were read; "agreement with two experts", never "validation" | Accepted (P-076, as amended 2026-11-26) | DECISIONS; `unanchored-expert-analysis-plan.md` |
| E4 | **Consensus rule**: median of the two ratings, ties to the higher level; ties to the lower level as a sensitivity | Accepted as part of P-076 (Q32 ties rule) | DECISIONS; plan 4.2 |
| E5 | Data handling: pseudonymised extract made by the researcher's script, kept outside the repository; only per-scenario consensus and summary results stored | Accepted (P-077, as amended 2026-11-26) | DECISIONS |
| E6 | "Not enough information" flags: every rating used as given; flag counts reported; one sensitivity leaving out flagged scenarios | Accepted as part of P-076 (Q134 ruling) | DECISIONS |
| E7 | Readings where the plan is silent: tau-b on the row's level; sensitivities rerun the primary measure, expert-expert QWK, C1 and C2; v2 (reference) action-to-level mapping; untagged breach-analogue group descriptive only; Arm 1 for v3 only; bootstrap p of 0 written "<0.0001" | Accepted (researcher, 2026-11-26) | DECISIONS |
| E8 | The new round is the paper's expert reference; the comparison with the earlier review round is not reported | Proposed (researcher choice 2026-11-26, recorded) | DECISIONS |
| E9 | Scenarios two or more levels apart reported as a count only; that sensitivity and the flag sensitivity reported as aggregate figures only (no scenario IDs or per-scenario markers); their rows stay out of committed files | Count-only and storage: Proposed (researcher choices 2026-11-26, recorded). Reporting as aggregates: researcher's ruling 2026-11-27, reversing the 2026-11-26 ruling to withhold them | DECISIONS |
| E10 | v2 (reference) row left out of the expert-agreement results; the Report 5 model's other uses unchanged | Proposed (researcher choice 2026-11-26, recorded) | DECISIONS |
| E11 | Expert round before any validation claim; this paper still makes none | Proposed (P-049) | DECISIONS |

#### A.5.1 Method note: the two rating-based sensitivity checks (Table 5b)
[evidence-backed: `results/2026-11-26-unanchored-expert-agreement/scripts/analysis_unanchored_v1.py`, `run.json`,
`output/facts.json`; plan section 5.3 item 5 and section 7]
- **Per-scenario consensus.** Each rating is a level from 0 (Very low) to 4 (Very high). The consensus is the median
  of the two ratings, ties to the higher level (the mean of the two, rounded up). Both checks reuse these consensus
  values unchanged on the scenarios that remain.
- **Selection, check 1.** A scenario is left out when its two ratings differ by two or more levels (1 scenario, leaving 29). **Check 2.** A
  scenario is left out when either expert ticked "not enough information" on it (the union of the two experts'
  flags: 7 scenarios). Both rules were fixed in the plan before any rating was read and use only the ratings'
  difference or the flag, never a model output.
- **Recomputed on the remaining scenarios.** Each model's QWK (lowest end, Arm 2) against the consensus; the
  expert-expert QWK; C1; C2 with the Holm correction across the five comparisons; ordinal alpha for check 2. Table 5b
  reports v3's QWK, the expert-expert QWK, C1 and the C2 results, not the other models' QWKs.
- **Intervals and seeds.** 95% card-cluster percentile bootstrap, B = 10,000, base seed 20261125. Each scenario set
  gets its own resample stream (numpy SeedSequence of the base seed and a CRC-32 of the set's scenario list), shared by
  every model in that set so that differences are paired. The checks therefore do not reuse the primary resamples, and
  their p-values near 0.05 are as seed-sensitive as the primary NHIMG-based p (section 3.8).
- **Storage.** The two checks' rows are kept in a gitignored local file of the results folder, not in committed files
  (storage ruling 2026-11-26); they can be reproduced on the researcher's machine from the pseudonymised extract,
  whose hash is in `run.json`.

**Data statement.** Aggregate results and the per-scenario consensus are in this paper and the repository; the
experts' raw ratings are not shared, and may be offered to a reviewer on request.

### A.6 Azure lab

| # | Rule | Status | Source |
|---|---|---|---|
| F1 | Lab protocol: observability map, pipeline verification, behaviour under real missingness; no ground truth; counts only; never pooled | Accepted by the researcher 2026-11-28, as amended by later rows; was Proposed (P-063) | DECISIONS |
| F2 | Lab provenance convention: never A; R for floors; M for absent or short sources | Accepted by the researcher 2026-11-28, as amended by later rows; was Proposed (P-064); the short-source part is replaced on the lab cards by the accepted shortened-window rule (F26) | DECISIONS |
| F3 | Minimal version first | Accepted by the researcher 2026-11-28; was Proposed (Q74, researcher said yes 2026-11-15, recorded) | DECISIONS |
| F4 | Resource-group-only export; inherited access of allow-listed identities read as the one exception | Accepted by the researcher 2026-11-28; was Proposed (2026-11-19 rulings, recorded) | DECISIONS |
| F5 | Generated traffic as its own evidence class; dormant-by-design identities left out | Accepted by the researcher 2026-11-28; was Proposed (2026-11-19 ruling, recorded) | DECISIONS |
| F6 | Declared versus observed differences reported, not corrected | Accepted by the researcher 2026-11-28; was Proposed (2026-11-22 and 2026-11-23 entries, recorded) | DECISIONS |
| F7 | Export coverage counts limited to the five allow-listed identities (sign-ins by their object IDs, audit records naming one of them); every Log Analytics query limited to the window; if none of them produced records near the cut-off, the source is coded missing, never normal. A call stopped by the time limit is recorded as failed and its source coded missing | Accepted by the researcher 2026-11-28; was Proposed (researcher instruction 2026-11-27, implemented, recorded) | DECISIONS |
| F8 | Parser reads the text "None", "null" or blank as no timestamp, so a source with no records is coded missing by the existing coverage rule (input handling only, no rule change) | Accepted by the researcher 2026-11-28; was Proposed (parser fix 2026-11-27, recorded) | DECISIONS |
| F9 | Declared-inputs file transcribed by the implementing agent from the committed register, kept outside the repository, research IDs only; the researcher fills only the catalog-check timing and checks the file before the parse | Accepted by the researcher 2026-11-28; was Proposed (researcher ruling 2026-11-27, recorded) | DECISIONS |
| F10 | Catalog-check timing: the researcher's database catalog query ran about 6 hours after the cut-off, not before it; offset recorded as -6 hours for NHI01, NHI02 and NHI10, on the card only, changing no score; no grant changes were made in between. Replaces "taken before the cut-off" in the 2026-11-25 ruling text | Accepted by the researcher 2026-11-28; was Proposed (fact found 2026-11-27; offset set on the researcher's request; wording confirmed by the researcher 2026-11-27, recorded) | DECISIONS |
| F11 | Lab extraction rules final: version lab-rules-1.0, "final, frozen 2026-11-27", content otherwise unchanged; changed once afterwards to lab-rules-1.1 (F42, F43) | Accepted by the researcher 2026-11-28; was Proposed (researcher ruling 2026-11-27, recorded); the extraction rulings it freezes are marked Accepted (2026-11-25; rows F23 to F41) | DECISIONS |
| F12 | NHI02 declared type set to service principal with a client secret, matching the export; the register's earlier credential-type entry is superseded for the lab cards | Accepted by the researcher 2026-11-28; was Proposed (researcher ruling 2026-11-27, recorded) | DECISIONS |
| F13 | Observed signals with no accepted scoring rule (Q78 and Q121 open) coded missing for model scoring; raw observed quantities kept; can only widen ranges; lab cards only | Accepted by the researcher 2026-11-28; was Proposed (main session's recommendation, accepted by the researcher 2026-11-27, recorded) | DECISIONS |
| F14 | Lab run with all seven models, amending P-063(g) (five pre-specified signal models); the models added after the export, with no pre-export prediction, are the NHIMG-based model and v2 (reference) | Accepted by the researcher 2026-11-28; was Proposed (researcher ruling 2026-11-27, recorded; Q149 correction 2026-11-27) | DECISIONS |
| F15 | NHIMG-based lab coding: a repository agent writes plain fact cards from the extraction output (no scores, levels or predictions); a separate agent codes them under frozen rubric v1 against the guide's factor definitions, without seeing model output or predictions; first-pass and provisional. Deviations: P-063(e) asked for a coder who is neither the researcher nor a repository agent; the coding is not blind to the extraction cells | Accepted by the researcher 2026-11-28; was Proposed (researcher ruling 2026-11-27, recorded) | DECISIONS |
| F16 | Before the coder receives the lab fact cards, correct them as critique 2026-11-27 lists (attribution and view membership; every numeric value already matches), apply Q145 to Q148, regenerate both files, run a scripted fact-to-raw check and record the new hashes; card text only | Accepted by the researcher 2026-11-28; was Proposed (P-080) | DECISIONS; applied (`results/2026-11-27-azure-lab-nhimg/README.md`, change log) |
| F17 | v2 (reference) on the lab by a reverse mapping made after the export: v3 D1.2 copied to Report 5 D1.2 and D2.4; v3 D3.2 copied to D3.2 and D3.4; v3 D4.3 dropped; the other 15 signals one to one | Accepted by the researcher 2026-11-28; was Proposed (researcher ruling 2026-11-27, recorded) | DECISIONS |
| F18 | v2 (reference) on replay DG7: a known-range cell is passed as a degraded value, nominal score at the range's low end, with its explicit interval (a missing value would be the full range 0 to 100); post-export rule | Accepted by the researcher 2026-11-28; was Proposed (researcher ruling 2026-11-27, recorded) | DECISIONS |
| F19 | Q145: on the telemetry-only cards, the catalog record's "data is sensitive" flag (L01, L02, L10) is treated as declared and dropped; the telemetry-plus-declared view keeps it. Applied also to the parser's telemetry-only view (DG9) | Accepted by the researcher 2026-11-28; was Proposed (researcher ruling 2026-11-27, recorded; DG9 application by the main session) | DECISIONS |
| F20 | Q146: telemetry-only L10 keeps the AI-agent label, marked as declared and kept by the 2026-11-25 identity-type ruling, with the agent notes | Accepted by the researcher 2026-11-28; was Proposed (researcher ruling 2026-11-27, recorded) | DECISIONS |
| F21 | Q147: telemetry-only cards show the grant action lists on all five cards, labelled with their source (catalog-observed for L01, L02, L10; built-in role actions for L06, L07); observed or configured, not declared | Accepted by the researcher 2026-11-28; was Proposed (researcher ruling 2026-11-27, recorded) | DECISIONS |
| F22 | Q148: lab cards keep "observed" for sign-in and key-vault activity; the README and the paper state that this activity was generated by the researcher's traffic script | Accepted by the researcher 2026-11-28; was Proposed (researcher ruling 2026-11-27, recorded) | DECISIONS |
| F23 | Credential mechanism (Q88a): D1.1 scored from Report 5 Appendix A8's D1.1 table on the credential type observed in the export (managed identity 0, client secret 50) | Accepted (2026-11-25; ruling of 2026-11-24, with its Report 5 correction) | DECISIONS |
| F24 | Permission depth (Q88b, parts 1 and 2): D4.1 from Report 5 Appendix A8's D4.1 table as revised by SPEC_v3; data classification from the design-intent register, "confidential" counting as sensitive; NHI02 and NHI06 score 50, so every built identity scores 50 as declared; observed grants replace declared ones where they differ | Accepted (2026-11-25; rulings of 2026-11-24) | DECISIONS |
| F25 | Least-privilege gap: needs from the design-intent register; declared gaps 0, except NHI06 = 25; the observed grants are compared with the declared need and any further surplus is scored from them; Arm 1 and Arm 2 give the same lab cards | Accepted (2026-11-25; ruling of 2026-11-24) | DECISIONS |
| F26 | Observation window shorter than configured: a table's window starts at its earliest record, stated on the card; D2.3 scored only as far as that window supports; behaviour signals from a shortened window flagged short-window | Accepted (2026-11-25; ruling of 2026-11-24) | DECISIONS |
| F27 | NHI07 expected cadence: regular use (a workload identity on a running host with a data read role); no use in the covered window is abnormal, so D2.3 = 25 (short-window) if the export confirms no use | Accepted (2026-11-25; ruling of 2026-11-24) | DECISIONS |
| F28 | Target criticality (Q77): D6.1 from Report 5 Appendix A8's tier table; tier declared in the register before the export (APP06, APP05, APP03 Tier 1 = 75; APP02 Tier 2 = 50); removed in the telemetry-only view | Accepted (2026-11-25) | DECISIONS |
| F29 | Asset consequence: D6.2 from Report 5 Appendix A8's D6.2 table with the SPEC_v3 revision at 75; declared values added before the export (APP06 75; APP05, APP03, APP02 50); removed in the telemetry-only view | Accepted (2026-11-25) | DECISIONS |
| F30 | Signals the register does not mention (Q91): on the intent card, "not designed" = assumed normal, each such cell listed; differences in the export reported as declared versus observed, not corrected | Accepted (2026-11-25) | DECISIONS |
| F31 | Timestamps (Q92): lab outputs in `results/` store times as offsets from the cut-off, with the cut-off date recorded once | Accepted (2026-11-25) | DECISIONS |
| F32 | Role-to-capability-class table aligned so that the five built roles reproduce the 2026-11-24 D4.1 and D4.3 rulings; any unlisted role scored from Report 5 Appendix A8's D4.1 table as revised by SPEC_v3 and flagged for the researcher's review | Accepted (2026-11-25) | DECISIONS |
| F33 | Credential-change audit events (option B): the activity list stays empty; D1.2 from credential start and end dates in the directory configuration only; rotation history not observed (a limit) | Accepted (2026-11-25) | DECISIONS |
| F34 | Stale-snapshot delay: DG6 keeps the planned 20-minute drop; the measured ingestion delay is reported beside it, not substituted | Accepted (2026-11-25) | DECISIONS |
| F35 | Identity type (service principal or managed identity) stays in the telemetry-only view, because the export observes it | Accepted (2026-11-25) | DECISIONS |
| F36 | Several targets (Q129): an identity's D6.1 and D6.2 are the highest among the targets it can reach; NHI10 scores 75 and 75 from APP06 | Accepted (2026-11-25, with the ruling) | DECISIONS |
| F37 | Grants made inside a database (Q131, option C): the export reads Azure role assignments only; for NHI01, NHI02 and NHI10, D4.1 and D4.3 use the declared grants as a labelled stand-in, removed in the telemetry-only view; amended by F39 | Accepted (2026-11-25, with the ruling) | DECISIONS |
| F38 | NHI01 credential validity (Q130): D1.2 = 50 under Report 5 Appendix A8, scored from the secret's start and end dates; higher bands need evidence of an overdue rotation (a limit); not implemented until F42; extended to NHI02 by F43 | Accepted (2026-11-25, with the ruling) | DECISIONS |
| F39 | Use of the database catalog check (option B; amends Q131): for NHI01, NHI02 and NHI10, D4.1 and D4.3 scored from the researcher's catalog query, evidence class "observed (researcher catalog query)", kept in the telemetry-only view; the declared stand-in is the fallback. Its timing wording is replaced by F10 | Accepted (2026-11-25, with the ruling) | DECISIONS |
| F40 | Declared owner and activity zeros (Q132): on intent cards "has an owner" (D2.2) and "active" (D2.3) are coded assumed normal, not supported zero; "no owner" stays D2.2 = 50 (S, declared); export-based cards use the observed records | Accepted (2026-11-25, with the ruling) | DECISIONS |
| F41 | Two readings of the shortened-window rule (Q133): (a) a table retained for less than the window is treated as starting late, its window being the retention period; (b) D2.3 inactivity counts as abnormal only where an expected cadence is declared (NHI07); otherwise an inactive stretch is left unscored, and a full-window absence stays an unscored floor | Accepted (2026-11-25, with the ruling) | DECISIONS |
| F42 | Q130 not applied (option A): the accepted F38 rule (NHI01 D1.2 = 50) had not been implemented by the extraction (cell left unscored, then coded missing by F13); applied as an implementation correction: parser fixed, re-parse into a new extraction folder, the six signal models re-scored into a new results folder (NHIMG-based inputs unchanged, not re-run), paper lab numbers updated and re-checked by the critic | Accepted by the researcher 2026-11-28; was Proposed (researcher ruling 2026-11-27, recorded) | DECISIONS |
| F43 | NHI02 credential validity (option B): the Q130 band (secret valid over 90 days or possibly permanent = D1.2 50, Report 5 Appendix A8) applied to NHI02 (L02) as well; a new rule made after the export, disclosed as a post-export addition (lab-rules-1.1) | Accepted by the researcher 2026-11-28; was Proposed (researcher ruling 2026-11-27, recorded) | DECISIONS |
