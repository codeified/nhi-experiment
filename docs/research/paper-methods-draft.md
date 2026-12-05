# Methods (draft for the practicum report)

_Drafted 2026-11-14 by research-modeler from the repository record. Writing only: no data, code, result or decision
status was changed, no model was run, and no output file was read. **This draft contains no result numbers.** The
counts it gives are counts of inputs or design facts. Results will be added after the re-run on the recoded inputs and
the critic's check. Anything the researcher must confirm is collected in "Notes for the researcher" at the end; that
section and the source map are working notes, to be removed before submission._

**Status marks used in this draft.**
- No mark: the rule is marked Accepted in the decisions log, or it is a fact about the data, code or arithmetic.
- **(status pending)**: the researcher agreed in session, but the decisions log does not yet mark it Accepted.
- **(status pending; proposal only)**: written by an agent; the researcher has not answered yet.

**Tags.** **[evidence-backed]** = rests on repository data, code, arithmetic or a cited source. **[opinion]** = a
judgement by the study team. Rules are design choices; a rule is tagged [opinion] only where its own source says so.

**Words.** *Verification* means that an implementation agrees with its written contract or with a second
implementation. *Validation* is used only for agreement with an independent reference (cold expert ratings or outcome
data). No result in this study is validation (sections 5 and 9). *Behaviour* describes what a model does under the
stress tests.

**Glossary.**
- *Card*: one synthetic scenario, S01 to S30. *Cell*: one signal on one card in one arm (17 x 30 = 510 per arm).
- *Provenance codes*: S supported value; S0 supported zero; A assumed normal; M missing; R partial range; NA not
  applicable (section 2.2).
- *Gap card*: a card with at least one M or R cell in the arm. *Complete card*: none.
- *Evidence gap*: a model's lowest and highest risk levels differ.
- *The six models*: v3; the NHIMG-based model (built on the NHI Mgmt Group scoring guide; "guide-based" in newer
  files); v2; weighted average; privilege only; worst case.
- *Report 5 model*: the project's earlier 18-signal maximum-severity model. *Report 5 protocol*: its
  evidence-perturbation and minimum-sufficient-evidence experiment. *Report 5 and Report 6* are the project's earlier
  practicum progress reports.
- *MSE*: minimum sufficient evidence.
- *Common protocol*: the cross-model stress tests on all 30 cards.

---

## 1. Study design and research question

### 1.1 Question and contribution
**Research question.** How does imperfect evidence (missing, degraded or incorrect) change the risk prioritization of
non-human identities (NHIs) and AI-agent identities, and which evidence is decision-critical?

**Intended contribution** [opinion]. A repeatable method with four parts:
1. structured scenario cards;
2. transparent ordinal risk models that read the same coded evidence;
3. systematic perturbation of that evidence;
4. identification of the evidence on which decisions depend.

The study does not claim that any model is correct. No observable ground truth for NHI risk exists for these cards
[evidence-backed: the cards are synthetic].

### 1.2 Design
The study compares six risk models on 30 synthetic development cards (section 2). Each model is stress-tested
against changes to its own evidence (section 4), and each is compared descriptively with a small expert review
(section 5). The study is declared a **pilot** (status pending). Every claim is limited to these 30 cards.

The design is within-model and comparative:
- **Within-model stress tests.** Every outcome is a change relative to the model's own unperturbed output. It is
  never compared with a label or an expert rating (status pending).
- **Cross-model comparison.** The comparison is by rates per unit of evidence (a dimension or a guide factor), never
  case by case. The unit of comparison is the dimension (v3 and the signal models) or the factor (NHIMG-based model).
- **Expert comparison.** This is a secondary, descriptive analysis. Because of how the expert data were collected
  (section 5), it is not validation.

### 1.3 Pre-registered hypotheses and what can be tested
The analysis plan (status pending) set out hypotheses before any expert data or NHIMG-based output existed, according
to its own dated text:
- **H1.** v3's agreement with expert consensus is not meaningfully worse than expert-expert agreement.
- **H2.** v3 agrees with experts better than the baselines.
- **H3 to H9.** Secondary hypotheses: component agreement; evidence gap compared with "not enough information";
  under- and over-triage; rank order; robustness of the evidence result; rule ablation.
- **H10.** Evidence level and model-expert fit, replaced in the pilot by an across-card comparison of full-evidence
  and partial-evidence cards.
- **Cross-model pattern claims.** Six claims, stated before running (section 4.7).

**H1 and H2 are not tested in this study** [evidence-backed]. Three reasons:
- the expert data were anchored on model-aligned drafts (section 5);
- the non-inferiority margin was never set before the ratings were seen;
- the expert-reliability threshold was never set before the ratings were seen.

Every expert-agreement figure is therefore reported as an exploratory estimate with its interval (section 8).

### 1.4 Model scope
The models score the **exposure conditions** of an identity (status pending). Suspected or confirmed use of a
credential by an unauthorised party is a security incident for immediate response. It is outside the models and
outside the study's claims. Card wording about whether misuse happened is neither scored nor coded as unknown.
_Superseded in part (researcher rulings 2026-12-05, post hoc; this draft is superseded by `ieee/main.docx`): behaviour
signals D3.1-D3.3 are now missing on 11 cards whose text says the identity's use, or the record that would show its
use, is unknown or not supplied._

---

## 2. Scenario cards and evidence coding

### 2.1 The cards
- **Thirty synthetic cards, S01 to S30**, describe service accounts, workload identities, tokens, keys and AI-agent
  identities in cloud and enterprise settings [evidence-backed].
- **Fixed template.** Each card has eight fields: identity and workload; credentials and lifecycle; access granted;
  access needed; exposure and trust; observed behaviour; business consequence; evidence limits. The card text is the
  single source of facts for every coding.
- **Development data** [evidence-backed]. The same team wrote the cards, coded the signals, wrote the model rules and
  adjudicated the Report 5 labels. The cards therefore support behaviour and verification claims only.
- **Not held out.** Evaluation claims would need held-out cards written outside the design team, or cold expert
  ratings. Neither exists. The route to a held-out set stays open as a dated amendment, to be added before any of its
  ratings are seen (status pending).
- **Report 5 labels** (each card's expected action from the earlier report) are descriptive only (status pending).
  Some labels are not confirmed, and the audit of cards rewritten since Report 5 is outstanding.
- **Coverage of OWASP risks** [opinion: draft mapping from card text only, by the research-modeler, not independently
  checked]. Mapped against the OWASP Non-Human Identities Top 10 (2025), overprivilege (NHI5) is the primary risk on
  11 cards. Three risks have no primary card: vulnerable third-party NHI (NHI3), insecure authentication (NHI4) and
  human use of NHI (NHI10). The study cannot say anything about missing evidence for those three risks.
- **Breach-analogue tag.** A card is tagged if the project's breach-coverage table names it as matching one of the
  ten risks on the NHI Mgmt Group "Top 10 NHI Risks" page; 22 cards are tagged and 8 untagged (mechanical rule, status
  pending). The tag was meant to be hidden from experts and used only to split the agreement analysis.
- **Gap cards.** Three test-only cards (G01 to G03) were written from primary public incident disclosures for
  partly covered risks:
  - G01: Okta (2023) support-system root-cause report;
  - G02: Cloudflare (2025) report on the Salesloft Drift breach;
  - G03: Huntress (2025) report on the Gladinet CentreStack/Triofox vulnerability, with the NIST NVD record for
    CVE-2025-14611.

  They are never pooled with S01 to S30, have no expert review, and carry no validation claim. They have not yet been
  coded or run [evidence-backed]. A fourth card was dropped because it described a human account. Machine
  credentials that survive offboarding are therefore reported as an uncovered risk.

### 2.2 Signals and provenance codes
**Signals.** v3 reads 17 signals in six dimensions, each on the ordinal anchors 0, 25, 50, 75 and 100
(level = score / 25). Scores are never probabilities, and v3 never sums them [evidence-backed, SPEC_v3 section 2]:
- **credentials** (D1): mechanism strength; validity and renewal; sharing and reuse;
- **lifecycle** (D2): workload association; ownership; dormancy;
- **behaviour** (D3): volume and rate; sequence and tool-use deviation; network location;
- **capability** (D4): permission depth; boundary crossing; plus the **least-privilege gap** (granted against needed
  authority);
- **exposure** (D5): network exposure; credential leakage; federation and trust;
- **consequence** (D6): target criticality; asset consequence.

**Provenance codes.** Each cell carries one code, which sets its value in a low vector and a high vector:

| Code | Meaning | Low | High |
|---|---|---|---|
| S | Supported: a stated fact fixes the value | value | value |
| S0 | Supported zero: an explicit statement that the risky condition is absent | 0 | 0 |
| A | Assumed normal: the card does not mention the fact | 0 | 0 |
| M | Missing: the card explicitly marks the fact unknown | 0 | 100 |
| R | Partial range: a stated fact sets a floor; the ceiling stays open | floor | 100 |
| NA | Not applicable (for example, no least-privilege gap when the identity has no valid function) | excluded | excluded |

**Assumed normal is not an unknown** [evidence-backed, SPEC_v3 section 4]. A counts 0 in both vectors. The low and
high vectors are therefore bounds *under the evidence rules*, not the lowest and highest possible results for the
identity. This differs from the NHI Mgmt Group scoring guide, which says "mark missing data as unknown, not low". The
researcher chose to keep the A code and to report the difference as a finding (status pending). It is measured by the
assumed-normal-to-missing stress tests and by the arm contrast.

**Two experimental arms** differ in one cell type only: the least-privilege gap where the card's "Access needed" field
reads "Not stated" (17 cards).
- **Arm 1:** that cell is assumed normal.
- **Arm 2:** that cell is missing.

No other cell differs between the arms [evidence-backed, data file]. Which arm is primary depends on the analysis:
- **Arm 2** for the expert comparison and the common protocol;
- **Arm 1** for the Report 5 protocol (status pending).

**Second coding path (NHIMG-based model).** This model does not read the 17 signals. Each card is coded directly
against the scoring guide's factor definitions and anchors (0 to 9, or Unknown), under a rubric written and
hash-frozen before any code was written. The justifying card text is recorded per factor. The codes in use are a
first pass by an AI agent and are **provisional**. That coder was not blind: the same agent role had worked with v3
signals and outputs [evidence-backed]. Adjudicated codes from an independent coder were planned as the primary input;
none exist.

**Pilot coding and its agreement check.** The pilot coders are the AI first pass plus the researcher. Safeguards:
- the researcher codes from the frozen rubric before seeing the AI codes or any output;
- disagreements are resolved against the rubric text, and each resolution is logged;
- per-signal and per-factor weighted kappa is reported, with signals below 0.60 labelled "unreliable" (cut-off value
  [opinion]; status pending).

**The researcher's coding is not done, and since 2026-11-13 it can no longer be blind** (section 8).

### 2.3 Coding rule v2 and its governing principle
An audit of the signal codes on 2026-11-14 found that the codes did not follow the stated rule (section 2.4). The
researcher then chose to code every signal by one written rule, version 2 (rule content and every edge case ruled by
the researcher; status pending). Rule text:

> **Governing principle.** An explicit-unknown phrase opens only the signal whose subject it names; it does not open
> neighbouring signals. Wording about an event is not an unknown.
>
> (1) If the card states a fact that fixes the signal's value, the signal is supported at that value. A stated value
> followed only by a remark that nothing further is stated or evidenced stays supported at the stated value.
> (2) If the card explicitly says that the fact a signal scores is unknown or not stated, the signal is missing; if
> another stated fact already sets a minimum, it is a partial range from that level with an open ceiling.
> (3) If the card does not mention the fact, the signal is assumed normal (0).
> (4) The only exception is the least-privilege gap when "Access needed" reads "Not stated"; it follows the arm.
> (5) Wording about whether misuse, an attack or any other event happened is neither scored nor coded as unknown. This
> includes "no evidence of [a harmful event] is supplied" and unsupplied activity records: both mean that no such
> event is reported.
> (6) "No current owner is specified or identified" states the orphaned condition, which is a fact.
> (7) Not-applicable signals follow the specification.

_Superseded in part (researcher rulings 2026-12-05, post hoc): rule (5) now has an exception: behaviour signals are
missing when the card says the identity's use (including access to or retrieval of the credential by others), or the
record that would show its use, is unknown or not supplied; unsupplied activity records no longer mean "no such event
is reported". See `arm-coding-rule-v2.md` (header note)._

**Decision tests.** Eight written tests turn the principle into steps a second coder can apply from card text alone
[opinion for the tests themselves]:
- explicit-unknown versus observation sentence forms;
- whether the phrase names a scored condition or an event;
- which signal's subject it names;
- whether a stated value is left open;
- stated floors;
- when assumed normal is allowed;
- when a value is supported (at the lowest level the stated words certainly meet);
- the scope of the least-privilege exception.

Each test was applied to all 30 cards in both arms, not only to the card that raised it.

**Where the rule departs from the card-level evidence label.** The full/partial evidence label (section 4.6) was
frozen earlier and answers a different question: whether the Evidence limits field leaves something unsupplied. The
coding rule departs from it on activity records, owner statements, "nothing further" remarks, facts fixed by other
fields, facts no signal scores, usage wording, and unknowns stated outside the Evidence limits field. The labels were
not changed; the differences are reported.

**Outside the rule (disclosed).** A mentioned *normal* fact is coded assumed normal on most cards and supported zero
on a few. For example, workload association is A on 26 cards that describe an active workload. These cells were left
as coded (status pending) and are part of the blind second coding.

### 2.4 The recode after the audit (disclosure)
**What happened.** After all six models had been run on S01 to S30, the project's critic agent (an AI agent in the
same cohort as the coder) audited the codes on 2026-11-14. It found that facts a card marked as unknown had been coded
missing for some signals but assumed normal for others. It also found that a few evidenced cells sat next to wording
that left their value open, and that a few missing or partial-range cells rested on wording that named a different
signal, or on none [evidence-backed].

**The researcher's choice.** The researcher, who designed the model and had been unblinded since 2026-11-13, chose one
rule for every signal rather than writing down the convention as practised. The stated reason: a convention that
differed by signal would need its own justification and could read as shaping the results [evidence-backed: decisions
log, 2026-11-14].

**Effect on the inputs** [evidence-backed: recode script with old-code assertions; recoded data committed 2026-11-14]:
- 38 of 510 cells change in each arm, identically in both arms. The 17 exception cells are untouched.
- 33 of the 38 change a value bound used by the models (25 raise a bound, 8 lower one). Five change only between
  assumed normal and supported zero.
- Arm 1 provenance after the recode: A 348, S 100, S0 12, M 43, R 4, NA 3. Arm 2: A 331, S 100, S0 12, M 60, R 4,
  NA 3. Before the recode, Arm 1 was A 362, S 100, S0 14, M 28, R 3, NA 3.
- Evidenced (S or S0) cells per arm fall from 114 to 112.
- Assumed-normal cells are still 68% of Arm 1 inputs (348 of 510); the figure was 71% before the recode.
- Complete cards: Arm 1 falls from 14 to 7 (S01, S03, S06, S10, S18, S24, S29); Arm 2 falls from 9 to 3 (S06, S10,
  S29). Gap cards: 23 in Arm 1, 27 in Arm 2.
- The capability rule's precondition (section 3.1) now holds on one card (S04), against four before.
- On the guide-based codes, one first-pass slip under the guide rubric's own rule was corrected as a recorded coding
  fix: S04 exposure 7 becomes 7p (status pending).

**Safeguards and limits** [evidence-backed]:
- The recode was made after results existed, by a coder who was not blind to earlier outputs.
- The researcher's edge-case rulings were also made after results existed.
- The rule and every changed cell, with its quote, were written down and checked by the critic before any re-run, and
  no model output was consulted for the list.
- The original data file is kept unchanged with its SHA-256 beside the new versioned file.
- Every affected analysis is re-run and reported before and after the recode. No model, rule, parameter or default
  changed.

**S29 history** [evidence-backed]. S29 has been coded three times:
- 2026-11-11: a partial range on the least-privilege gap, chosen after its Report 5 label was known;
- 2026-11-14: a partial range on permission depth;
- 2026-11-14, final: supported values for both, reversing the second coding.

The final values were chosen with the label known, by the "lowest level the stated words certainly meet" principle.
S29 is the only card that moves from gap to complete. Its results must be shown with this history. A sensitivity row
with S29 treated as a gap card is advisable [opinion].

### 2.5 Card-wording ambiguity (limitation) and blind second coder
**Ambiguity.** The root cause of the audit findings is free-text card wording that does not map cleanly to signals
(the researcher's diagnosis, agreed by the study team [opinion]). The S01 to S30 card text is **not rewritten**,
because the experts reviewed the current text. The ambiguity is reported as a limitation (section 9).

**Blind second coder** (procedure status pending). A person outside the design team, who is neither the researcher
nor an AI agent of this repository, codes all 510 Arm 1 cells:
- **Materials:** the card texts, the signal definitions, the anchor texts that exist, and the rule and tests, with
  worked examples drawn from S01 to S30 removed.
- **Blinding:** the coder has not seen any model output, expert response, label or recode list.
- **Order:** the coder's file is committed with its hash before it is compared with the final coding.

**Pre-stated measure:**
- the disagreement rate in provenance class (A, S/S0, M/R, NA), overall (493 cells, excluding the 17 mechanical
  exception cells), per dimension, and in card-level gap/complete status;
- Cohen's kappa as a secondary measure, because about two-thirds of cells are A;
- a card-cluster bootstrap interval;
- the borderline cells reported one by one.

**No recode in response.** The rate is reported as a measure of card-wording ambiguity, and the final coding is not
changed in response. **No second coder has yet been recruited** [evidence-backed].

**New cards.** Every new card (lab cards, gap cards, any cold expert round) uses a structured 17-row evidence table:
one row per signal, each with a status (stated value / explicitly unknown / not mentioned) and its supporting
sentence. Events go in a separate box that codes nothing (status pending).

---

## 3. The six models and the shared rules

Every model returns, per card and arm, a lowest and a highest risk level (0 to 4: very low, low, moderate, high, very
high), a decision and an evidence-gap flag. All six models read the same cards.
- **Five signal models** (v3, v2, weighted average, privilege only, worst case) read the same coded signals.
- **The NHIMG-based model** reads its own card codes.

Because the NHIMG-based model has its own inputs, differences between it and the others can come from coding as well
as from aggregation. This is a stated limitation [evidence-backed]. It also gives a second, less circular coding path
[opinion].

**Compensation axis** [opinion on the framing]:
- the weighted average is fully compensatory (a low score offsets a high one);
- the NHIMG-based model is partly compensatory (averaging within likelihood only);
- v3 is not compensatory (the worst signal dominates);
- v2 is an additive scorecard, close to the weighted average;
- privilege only and worst case are baselines that answer narrower questions.

### 3.1 v3 (this study's model)
- **Inputs.** The 17 signals with provenance codes; Arms 1 and 2.
- **Aggregation** [evidence-backed, SPEC_v3 section 3]:
  - capability = level of the maximum of permission depth and boundary crossing;
  - consequence = level of the maximum of the two consequence signals;
  - **impact** = min(ceil((capability + consequence) / 2), consequence). This is an average bounded by consequence:
    damage cannot exceed what the asset can suffer;
  - **hygiene** = maximum of the credential and lifecycle signals and the least-privilege gap capped at 75;
  - **behaviour** = maximum of the three behaviour signals, raised by 25 (to at most 100) when it is 50 or above;
  - **exposure** = maximum of the exposure signals and raised behaviour;
  - **likelihood** = level of the worse of hygiene and exposure;
  - **risk** comes from a 5 x 5 likelihood-by-impact matrix tailored from NIST SP 800-30 Rev. 1 Table I-2;
  - a **damage floor** applies: impact high or above gives risk at least high.
- **Unknown handling.** The low and high vectors (section 2.2) are each evaluated. **Capability rule:** if permission
  depth and boundary crossing are both assumed normal or not applicable, and the low-vector likelihood is at least
  moderate, the high vector's permission depth becomes 100. A range is reported, not a point. A gap exists only when
  the range spans more than one level.
- **Decision policy.** The shared policy (section 3.7), including two v3-only action texts:
  - "review now" when high comes from the damage floor alone;
  - "fix now, as top priority" for very high with no exposure or activity.
- **Rank key.** The upper bound sets priority within the gap queue. As implemented: high level, then low level, then
  card id (exact key status pending).
- **Configuration.** The primary configuration is the tailored matrix, least-privilege cap 75, damage floor on,
  consequence bound on, Arm 2 (status pending). Sensitivity configurations (unmodified NIST matrix; cap 50, 75 or 100;
  floor on or off; bound on or off; both arms) are reported in full and never selected by agreement.
- **Sources for the design.**
  - NIST SP 800-30 Rev. 1: likelihood by impact, five levels, Table I-2 as an example to tailor, expression of
    uncertainty.
  - NIST SP 800-53 Rev. 5 AC-6 and the OWASP NHI Top 10 (2025) NHI5: least privilege.
  - CISA SSVC and FIRST CVSS v4.0: separating a decision from a severity, and exploitability from impact.
- **What v3 cannot represent** [evidence-backed]:
  - compensation;
  - assumed-normal facts as unknowns;
  - one missing likelihood signal (other than the least-privilege gap) pushes the upper likelihood to very high;
  - missing evidence can lower the upper bound only through the capability rule;
  - human use of a machine credential is folded into the sharing signal.

### 3.2 NHIMG-based model (NHI Mgmt Group scoring guide)
- **Source standing.** NHI Mgmt Group, *NHI Risk Scoring Guide: Prioritising Machine Identity Risk*, version
  "updated 24 October 2026", archived with SHA-256 fingerprints. It is practitioner content (PRAC) and states that it
  was written with AI tools. It is a comparator, not a method grounded in standards or peer review. No nhimg.org
  material is used to judge or validate any model.
- **Inputs.** Card codes on 0 to 9 or Unknown for four likelihood factors (exposure, age, ownership, usage) and for
  impact. Impact is coded from three parts: what the identity can do (control, write, read), the criticality of the
  systems it reaches, and the sensitivity of the data it reaches. Combination: the worst of control bounded by
  criticality, write bounded by criticality, and read bounded by sensitivity. The criticality steps go beyond the
  guide's anchors [opinion]; a guide-only variant limits criticality to the guide's anchors. Flags record leaked
  credential, platform-reported compromise, dormant with admin rights, and human use. The model has no arms.
- **Aggregation.** Likelihood is the equal-weight mean of the four factors; the weights are never calibrated in this
  study. Bands: low below 3, medium 3 to below 6, high 6 and above. The guide's 3 x 3 matrix is mapped to five levels
  [opinion on the map]. Overrides are applied after the matrix and only raise:
  - leaked credential gives critical;
  - reported compromise gives critical;
  - dormant with admin rights gives at least high;
  - human use raises usage to at least 7 before averaging.
- **Unknown handling.** An unknown likelihood factor takes 3 in the low vector (the guide's "Score unknown as at least
  Medium likelihood", applied per factor [opinion on the level]) and 9 in the high vector. A floor mark ("p") keeps the
  coded value as the low value and 9 as the high value. Unknown impact parts take their lowest and highest values.
  There is no assumed-normal code. Under evidence removal, a flag whose premise is removed becomes unknown (off in the
  low vector, on in the high vector) (status pending). This is implemented only for flags the card sets; whether unset
  flags also become unknown is an open choice.
- **Decision policy.** The shared policy; the guide's own response bands are not used.
- **Rank key.** High level, low level, upper likelihood mean, upper impact, then id.
- **Pre-declared variants**, reported and never selected: no unknown floor; floor at the likelihood level; overrides
  off; broad leak reading; guide-only impact.
- **What it cannot represent** [evidence-backed]:
  - the human-use and compromise overrides cannot fire on S01 to S30;
  - the unknown low value (3) can exceed a coded value of 1 or 2, so its range is not a bound and removing evidence
    can raise the low level;
  - its unit is coarser (five factors against 17 signals).

### 3.3 v2 (the project's earlier weighted scorecard)
- **Written contract.** The calculator's arithmetic governs wherever code comments contradict it. The
  coverage-completion proposal (sections 2 to 4) and the researcher's responses form v2's written contract (status
  pending).
- **Inputs (crosswalk, status pending).** The 17 signals map to v2's eight inputs, taking the worst signal within each
  input:
  - authentication from credentials;
  - behaviour from behaviour;
  - misconfiguration from lifecycle and the least-privilege gap;
  - privilege from permission depth;
  - sensitive access from boundary crossing;
  - observed exposure from exposure;
  - resource criticality from target criticality;
  - asset sensitivity from asset consequence.

  The only sensitivity crosswalk (appendix) is v2's older card coding.
- **Aggregation.** Weights and cut-points are taken as written in the code and never changed:
  - Threat = 0.25 authentication + 0.50 behaviour + 0.25 misconfiguration;
  - Exposure = 0.25 privilege + 0.375 sensitive access + 0.375 observed exposure;
  - Impact = 0.70 criticality + 0.30 asset sensitivity;
  - Risk = 0.40 Threat + 0.35 Exposure + 0.25 Impact;
  - level cut-points at 80, 60, 40 and 20.

  Two-decimal rounding cannot move a category on 25-point inputs [evidence-backed: proof in the proposal].
- **Unknown handling.** Member bounds follow the provenance table; an input whose members are all not applicable is a
  known 0. The bounds come from two calls of the unchanged calculator, on the low and the high vector. There is no
  capability rule, cap or behaviour escalation.
- **Decision policy.** Primary: the shared policy on v2 levels. Secondary: v2's native decision engine with computed
  confidence, mapped to the five decisions (status pending).
- **Rank key.** High level, low level, upper risk, lower risk (exact values), then id (implementer reading; open).
- **What it cannot represent** [evidence-backed]:
  - no matrix, damage floor, capability rule or assumed-normal concept;
  - the maximum within an input can hide a missing member.

### 3.4 Weighted average
- **Inputs.** The same 17 signals and codes as v3 (status pending for this and every item below).
- **Aggregation.** Each dimension score is the mean of its non-NA signals (the capability dimension has three). The
  total is the mean of the dimension scores, with equal weight per dimension. Level = min(4, floor(total / 25 + 0.5)),
  with cut-points at 12.5, 37.5, 62.5 and 87.5. Two weight variants (likelihood and impact halves; one-seventeenth per
  signal) are descriptive only. Equal weights are a neutral default, because no public source supports another set
  [opinion].
- **Unknown handling.** The low and high vectors as for v3; no capability rule.
- **Decision policy.** The shared policy; level 3 maps to HIGH and level 4 to CRITICAL. The floor-only text is not
  used.
- **Rank key.** High level, low level, then the raw total (as implemented: on the high vector, then on the low vector),
  then id.
- **Known limitation, stated in advance.** Averaging ordinal levels breaks the ordinal rule. This is the practice
  criticised by Cox (2008, *Risk Analysis* 28(2)) and by Hubbard and Evans (2010; citation unconfirmed, to be verified
  before use). The model exists to test whether this matters on these cards, not to endorse it. Motivation for factor
  averaging: OWASP Risk Rating Methodology.

### 3.5 Privilege only (baseline)
- **Question:** is privilege alone enough? (Motivation: OWASP NHI Top 10 (2025) NHI5; NIST SP 800-53 AC-6.)
- **Inputs:** permission depth, boundary crossing and the least-privilege gap (uncapped) only.
- **Aggregation:** the score is the maximum of the three on each vector (all NA gives 0); level = score / 25. There is
  no matrix, no consequence, no likelihood and no floor.
- **Unknown handling:** the low and high vectors as for v3; no capability rule.
- **Decision policy and rank key:** the shared policy; high level, low level, id.
- **Role:** a baseline only, outside the cross-model pattern rule (status pending for all items).

### 3.6 Worst case (baseline)
- **Question:** does the range logic add anything over assuming the worst?
- **Definition:** v3, unchanged with all its rules including the capability rule, evaluated on the **high vector
  only**. The low level is set equal to the high level, so there is no gap flag and no "investigate" minimum.
- **Unknowns:** only M and R count as unknowns; A stays 0. A variant that also takes A as 100 awaits a ruling.
- **Decision policy:** the v3 table applied to that single level.
- **Rank key:** high level, then id; tied-rank statistics only.
- **Role:** a baseline only, outside the pattern rule (status pending for all items). It cannot prioritise when most
  upper bounds are very high [evidence-backed from the definition].

### 3.7 Shared decision and ranking rules
1. **Risk is kept separate from decision** (measurement against policy).
2. **Decision table:**
   - very low: LOW (no action);
   - low: MONITOR_REMEDIATE (normal backlog);
   - moderate: INVESTIGATE (within days);
   - high: HIGH (fix now, named owner);
   - very high: CRITICAL (contain, then fix).
3. **Range rule.** If the low and high levels are equal, the decision comes from that level. Otherwise the decision is
   the low level but never below INVESTIGATE, and the evidence-gap flag is set. The rule is applied identically to
   every model except worst case, so that differences come from scoring, not policy. This is generous to the
   baselines [opinion]. (Accepted for v3; status pending for the other models.)
4. **Unknown damage** leads to "investigate what the identity can reach".
5. **Decision order** for direction of change: LOW < MONITOR_REMEDIATE < INVESTIGATE < HIGH < CRITICAL (status
   pending).
6. **Ranking principle:** upper bound first, then lower bound, then a model-specific continuous tie-break, then id.
   Rank correlation keeps ties. Top-10 membership and rank displacement use the id tie-break. The upper bound first is
   accepted; the exact keys and tie handling are open.
7. **Queue caveat** [evidence-backed for v2]. An upper-bound-first queue tracks how many inputs are unknown. Queue
   agreement with the experts' lowest end is therefore partly a property of the priority rule, not of scoring.
   Reporting against the expert upper end as well is proposed (status pending; proposal only).

---

## 4. Experiments

All experiments run on S01 to S30, on the recoded inputs of section 2.4, with the pre-recode results reported beside.
They describe model behaviour; they are not evaluations of correctness. Each model's baseline is its own unperturbed
output.

### 4.1 Baseline
- **Card set and arms.** Every model is scored on all 30 cards in both arms (the NHIMG-based model has one
  configuration).
- **v3 verification.** The Java implementation must reproduce the reference pack's expected outputs, which come from
  an independent Python reference implementation of the written specification. The pack is regenerated from the
  unchanged reference code on the recoded inputs, with the old pack kept.
- **Other models.** They have no external reference output. Their baselines are checked by hand-computed unit tests
  and by a recomputation in the critic's own code (an implementation check only).
- **Report 5 labels.** Agreement with them is descriptive only. The record states in advance that removing the
  consequence bound would raise that agreement and that this is not a reason to drop the bound (status pending).

### 4.2 Stress-test families (common protocol) (status pending)
The families apply to all 30 cards and all six models. Arm 2 is primary and Arm 1 is the sensitivity.

| Family | Operation (signal models) | NHIMG-based equivalent |
|---|---|---|
| Signal missing | one evidenced (S or S0) cell set to M | one coded factor or impact part set to Unknown, impact recomputed |
| Dimension missing | all signals of one dimension set to M (NA stays NA) | every linked impact part and every likelihood factor with a linked deciding part set to Unknown ("any" rule primary, "all" rule sensitivity) |
| Dimension missing on all cards | the same removal on all 30 cards at once | the same, plus a "no activity data" variant |
| Assumed normal to missing | one A cell; all A cells at once ("Arm 3"); all A cells of one dimension | the reverse: Unknown set to the factor's low point (it has no A code), so this pattern is capped at "partial" in advance |
| Degraded | range [v-25, v+25] clipped to 0..100 on evidenced cells | [s-2, s+2] on each part's own scale; a floor mark shifts the floor and keeps the open ceiling; control never shifted |
| Wrong value | point v+25 (over-reporting) and v-25 (under-reporting), separately, only within 0..100 | +2 and -2, only where the full step fits (otherwise skipped and counted), never clipped to a half step |
| Dimension shift | all evidenced cells of one dimension shifted together, +25 or -25 | all coded cells of one factor, +2 or -2 |

**Linkage.** The NHIMG-based model is lined up with the v3 dimensions by a deciding-part linkage. The linkage is used
only to align units; no factor value is ever computed from a signal.

**Outcomes:**
- decision change (any, up, down);
- gap opened or closed;
- low-level and high-level change, and range width (these are policy-free);
- rank displacement and top-10 membership;
- for the all-cards family, queue Kendall tau-b and top-10 overlap.

All outcomes are rates per unit of exposure, never raw counts.

**Row statuses.** Every row carries one of four statuses, decided from the model's input set, never from its output:
- **tested**;
- **no-op**: the operation changes no input the model reads, for example privilege only outside capability, or a
  dimension that is already all missing;
- **not applicable**;
- **degenerate**: identical by construction to another test, for example worst-case degraded equals its +25
  wrong-value test except where the capability rule can act.

Only tested rows enter numerators and denominators. The others are counted in a structural table. "Robust" may be
said only of a unit with at least one tested exposure.

**Disclosed reporting change.** Existing no-op rows of v3, the weighted average and the NHIMG-based model were
relabelled after first results were seen. The paper reports the rates before and after the relabelling. The NHIMG
flag rule also changed some rows; its before/after figures are given as counts.

**Statistics.** Cards are the resampling unit: a scenario-cluster percentile bootstrap with B = 10,000 and the seed
recorded, following the cluster-bootstrap rationale of Cameron, Gelbach and Miller (2008; page details unconfirmed).
Over- and under-reporting are reported separately.

**Proposed reporting rule** (status pending; proposal only). Before any "most contributing dimension" sentence, rates
must be shown on a common card set where every dimension is tested, split by direction, and on a policy-free outcome.

### 4.3 Unknown-rule swap (pre-declared sensitivity; appendix only)
Each model keeps its own unknown rule as the primary. Swapping the rules is accepted as a sensitivity run; its exact
form is status pending. It is reported in one sentence in the main text, with the tables in an appendix, and it is
never used to choose anything.
- **Run 1: v3 with the guide's rule.** If any of the 13 likelihood-side signals is M or R, the low likelihood is raised
  to at least moderate (never above the high likelihood), after aggregation and before the matrix. The capability
  rule reads the unraised level. A, S, S0 and NA never trigger it; the swap does not turn A into an unknown.
- **Run 2: NHIMG-based model with v3's rule.** An unknown likelihood factor's low value is 0 instead of 3. This is
  identical to the no-floor variant.
- **Run 3 (reporting only).** Run 1 paired with the NHIMG-based likelihood-level floor variant, plus touched-card
  counts. Whether this pairing may be called a "common unknown rule" is not settled.
- **Not swapped.** The weighted average is not swapped (it already uses v3's rule). Privilege only and v2 have no
  likelihood level, so the swap does not apply. Worst case is a no-op (only the low vector changes).

### 4.4 Minimum sufficient evidence (generalised) (status pending)
- **Eligible cards.** Per model and arm, the model's own cards with no gap at baseline. The counts differ by model and
  are reported.
- **Two targets:**
  - priority floor: the low level is at least the baseline level;
  - exact category: low and high both equal the baseline level.
- **Two evidence rules:**
  - evidence only: S, S0 and R cells are selectable, and A becomes M;
  - assumption inclusive: A cells are also selectable.
- **Search.** Exhaustive search by size; all tied minimum sets kept; supersets not assumed sufficient, because the
  capability rule and the NHIMG unknown low value break monotonicity [evidence-backed]. The NHIMG-based model is
  searched at factor level, with a companion run at unknown low 0. v2 is searched on the 17 signals.
- **Regression check.** The original v3 Arm 1 MSE must reproduce exactly on the pre-recode inputs.
- **Comparison measure.** Per unit, the essential rate (in every minimum set) and the appearance rate (in at least
  one), each divided by the number of eligible, achievable, non-trivial cards on which the unit is selectable.
  Intervals are given only where that count is at least 8. The measure is descriptive only; raw set sizes are never
  compared across models.
- **Disclosed selection effect** (status pending; proposal only). Eligible cards are no-gap cards, so a unit whose
  absence always opens a gap is evidenced on every eligible card. The denominator under "assumption inclusive" is an
  open choice.

### 4.5 Report 5 protocol on all six models (exploratory) (status pending)
**Standing.** The researcher chose on 2026-11-14 to run the Report 5 summary table for all six models. This was after
cross-model outputs existed and after summaries had been shown to the researcher. It reverses an earlier decision to
keep this protocol as v3-only verification. It sits **beside** the common protocol and does not replace it.
**All of its results are exploratory.**
- **Card set.** All 30 cards on the recoded inputs. Arm 1 is primary and Arm 2 the sensitivity. Only evidenced cells
  are perturbed.
- **Split.** Every cell of the table is reported three times: all cards, complete cards, and gap cards. The split is
  defined from inputs and shared by the signal models: Arm 1 has 7 complete and 23 gap cards; Arm 2 has 3 and 27.
- **NHIMG-based column.** All 30 cards, coded units only, under the step rules of section 4.2, split as the signal
  models (proposal only).
- **Rows:**
  - baseline;
  - missing evidence, one cell at a time: category-sensitive when the five-anchor envelope spans more than one level,
    and decision change up and down;
  - degraded evidence, one anchor;
  - undetected wrong values, under- and over-reporting: false reassurance when under-reporting lowers the category,
    unnecessary escalation when over-reporting raises it;
  - priority-floor and exact-category MSE, evidence only.
- **Units and steps.** Privilege only reads capability only, so other cells are no-ops. For worst case the envelope is
  not applicable and degraded is degenerate except where the capability rule can act.
- **Reference column.** The Report 5 model on its own 18-signal data and its own policy. It is a reference for the
  protocol, not a seventh comparison.
- **Statistics.** Counts and rates with n. A card-cluster bootstrap interval is given only where a column has at least
  8 cards, with zero-width intervals flagged. There are no hypothesis tests and no cross-column tests (proposal only).
- **Not allowed in the write-up:** cross-model rankings, "generic" labels, any "most contributing dimension across
  models" sentence, comparison of raw MSE sizes, and the word "validation".
- **v3 deep runs on the pre-recode inputs.** The original runs on the Arm 1 cards that v3 resolves are reported as
  v3 verification against the reference pack and as v3-specific findings: dimension removal of evidenced cells, the
  per-signal families, the influence ranking, MSE and the comparison with Report 5. They are not generalised.

### 4.6 Pattern classes
**Six claims, stated before running** (status pending):
1. the ordering of dimensions by decision-change rate under removal;
2. missing evidence moves decisions up more often than down;
3. assumed-normal-to-missing differs from removal for the same unit;
4. the unit whose fleet-wide absence most disturbs the queue;
5. removal changes decisions more often than a one-step shift;
6. under-reporting differs from over-reporting.

**Pre-registered rule (three models: v3, NHIMG-based, weighted average).** A claim is "generic" if it holds in the
same direction in all three models and four conditions are met:
- its 95% interval excludes 0;
- the effect is at least a minimum size e;
- it survives a Holm correction across the six claims within each model (Holm 1979; page details unconfirmed);
- it holds on a policy-free outcome.

Otherwise the claim is classed as policy-driven generic, partial (two models), model-specific, structural (implied by
a definition and listed before running) or contradicted. **e was never set; it was deferred.**

**Amended rule, added after first results** (status pending). v2 is added to the set. "Generic" then means all four
models; "partial" means two or three, with the models named; "model-specific" means one. The three-model
classification is shown beside the four-model one. The additive style now counts twice, so a four-model "generic" is
less independent than the count suggests [opinion]. The swap sentence uses the three applicable models.

**As run.** The pattern tables were computed with a card-cluster bootstrap of B = 2,000 (seed recorded), on tested
rows only, **without** e, the policy-free check or Holm. A "generic" label under that computation may therefore be
policy-driven. Which rule the paper uses is open (section 8 and the notes).

**Limit stated in advance** [opinion]. "Generic" means robust to the aggregation rule and to two coding paths. It does
not mean robust to the cards, the 25-point scale, the range construction or the shared decision policy.

**Full/partial evidence comparison.** Cards are labelled full or partial from card text only. A card is partial only
if its Evidence limits field states that a fact about the identity, or about what it can affect, is unknown, not
supplied or not verified (rule frozen; status pending). Groups under 8 cards are descriptive only. The allowed claim
is limited to "the model agrees with experts on partial-evidence cards about as often as on full-evidence cards". The
causal claim is future work.

### 4.7 Expert-agreement comparison (exploratory; not validation)
- **Reference.** The primary reference is the **qualifying independent experts with equal weight**. The researcher's
  own ratings are reported in a **separate column** and never pooled into the reference (status pending).
- **Optional side check.** A weighted reference is allowed only if the weights and their reason are written down
  before it is computed, and the reason depends neither on model outputs nor on how much a rater changed the drafts.
  It must be labelled as chosen after results were seen (status pending).
- **Rows used.** Submitted rows only; the researcher's rows and draft-status rows are excluded. This leaves two
  qualifying experts. Twenty-nine cards have two ratings; one card has a single rating and is skipped [evidence-backed:
  input counts].
- **Consensus.** The median of the ratings given, with ties resolved to the higher level. An expert's "not enough
  information" means the expert could not decide from the card. If at least one expert rates, the ratings given are
  used. If all say "not enough information", the card is "undecidable for experts" and is compared with the model's
  gap output (status pending). The analysis as first run excluded components with one such answer, which departs from
  this ruling; aligning the analysis is proposed (proposal only).
- **Reading ranges.** Model ranges are compared at their lowest end (primary) and upper end (sensitivity). The primary
  reading of expert ranges is open; the reading "a range means could not decide" is a sensitivity.
- **Statistics:**
  - quadratic-weighted kappa (Cohen 1968; page details unconfirmed);
  - Gwet's AC2 (Gwet 2008; citation unconfirmed, and whether that paper defines AC2 or only AC1 needs checking);
  - Krippendorff's ordinal alpha (edition and page unconfirmed);
  - Kendall tau-b (no source registered yet);
  - Cohen's kappa and AC1 for gap against "not enough information";
  - a scenario-cluster bootstrap with 10,000 resamples and the seed recorded;
  - paired differences with Holm over the model pairs (exploratory);
  - full/partial groups under 8 cards descriptive only.
- **v2 settings.** v2 enters with its primary crosswalk and the shared policy; the alternative crosswalk, the native
  policy and Arm 1 go to the appendix (status pending).
- **Wording rule.** Every figure is described as "agreement with anchored, v3-aggregated responses; exploratory".

---

## 5. Expert review: anchoring, not validation

**Plan.** IAM and security practitioners were to rate each card cold: card only, no draft, no model output, no
breach tag, card order randomised. They were to rate damage, hygiene and exposure (0 to 4 or "not enough
information"), and overall risk and decision directly. The target was three experts per card. Raters could be
colleagues of the researcher's employer if they came from different teams; the shared employer is a stated
limitation. The rating tool and the ethics sign-off were to be settled before any contact.

**What happened** [evidence-backed: audit of the response file by the implementer, reproduced by the critic]:
- **Drafts shown.** The tool pre-filled each card's three components with drafts aligned to v3. 88 of 90 displayed
  component values equal the project's drafts file, and experts mostly kept them.
- **Risk and decision derived by v3's rules.** The tool computed overall risk and action from the three components
  with v3's own matrix, damage floor and range logic. No expert rated overall risk or decision directly.
- **Panel size and timing.** Two qualifying experts, not three. The data were collected and opened before the rating
  tool, ethics sign-off and consent were settled, and before the plan was committed.
- **Unknowns.** Who wrote the drafts file, when, and from what is not recorded. Whether card order was randomised is
  not confirmed.

**Consequence.** Agreement with this review measures how closely each model reproduces v3-aligned drafts that experts
mostly accepted, combined by v3's own aggregation. The comparison is anchored and partly circular. It favours v3 by
construction and is **not validation** of any model [evidence-backed for the mechanism; the size of the favour is not
estimated]. The non-inferiority and "structure adds value" hypotheses are not tested.

**The route to validation** (status pending; proposal only) is a cold, draft-free round with new raters, after the
tool and ethics are settled. Overall risk and decision would be rated directly, components separately, and card
order randomised. The reading of expert ranges and the "not enough information" rule would be pre-declared, and new
cards would use the structured format.

---

## 6. Implementation and reproducibility

**Layers** [evidence-backed, code-structure note]. All code is Java under one root package, in four layers:
- **models**: the six study models plus the legacy Report 5 model, with shared types;
- **data**: loaders for the signal file and the guide-based card codes;
- **experiments**: baseline, perturbation, Report 5 protocol, MSE, aggregation and command-line runners;
- **ui**: a local web page that starts runs and views saved results.

An empty **azure** package holds no connection code, SDK or credentials until the lab protocol is approved. Older
code that no study run uses is kept in **legacy**. Dependencies point downwards, with four documented exceptions. The
v2 study model wraps the unchanged v2 calculator and decision engine.

**Reference and second implementation.** v3 has a Python reference implementation of the written specification. The
Java must match its expected outputs and perturbation totals. For the other models, the implementing agent
cross-checked every row with a second implementation in Python. That check is not independent. The critic then
recomputed the baseline, perturbation, status, MSE and summary rows with its own code.

**Run records.** Every run is saved under `results/` with:
- its configuration and command;
- the input file hashes;
- code hashes;
- its outputs.

Earlier folders are never overwritten. The recode is saved as its own record: the recode script, which asserts every
old code before applying the list, its output and a run record.

**Versions** [evidence-backed, git]:
- tag `pre-recode-2026-11-14` (commit a3126f7, 2026-11-14): the state before the recode, and the first commit of the
  study's documents and code since the initial commits;
- commit 39f256c: the restructure into layers and the final coding-rule documents;
- commit fac5b58: the recoded inputs as new versioned files. The signal file's SHA-256 changes from `9bba3e7e...` to
  `cdf2f008...`, and the guide-based codes from `c3d08f2d...` to `7ab683d1...`; the old files are kept unchanged.

The re-run on the recoded inputs is in progress and will be committed with its run records.

**Byte-identity checks.**
- **Restructure.** It moved and renamed packages only. The eight command-line runner invocations (coverage
  completion, the three-model default, swap runs 1 to 3, v3 default and one variant, and the Report 5 model) were run
  from the new tree and from a worktree of the tag. Their outputs are byte-identical, including standard output: 152
  files with one manifest hash. They also equal the saved result folders. The test suite gave the same count per test
  class before and after.
- **Earlier changes.** With new switches off, every earlier run was checked to be byte-identical to its saved folder.
- **UI.** A UI run is checked to be byte-identical to the command-line entry points.

**UI.** The UI listens on the loopback address only and calls the unchanged runners in process. It writes a run
record for each UI run under a dated `results/` folder. It is tooling only and changes no model.

**Agents** [evidence-backed]. Three AI agents worked under the researcher's direction: a research modeler (spec,
plans, coding proposals), an implementer (code, tests, runs) and an independent critic (reviews and recomputation).
Only the researcher marks a decision Accepted. All three agents are instances of one AI system, so the critic is
independent of the other agents' outputs but not of their model family [opinion].

---

## 7. Planned Azure lab (status: proposed)

**Status.** The lab protocol and its provenance convention are **proposals only**. Nothing has been extracted, no
agent connects to Azure, and no lab result exists. They were written after S01 to S30 results were seen, so
pre-registration covers lab outputs only.

**Setting.** The researcher's personal Azure environment, built for this study with synthetic situations. It has 10
identities (service principals with secret, certificate or federated credential; system- and user-assigned managed
identities; one managed identity used by an AI agent), 8 applications, and diagnostics sent to one Log Analytics
workspace.
- The Entra tenant is the researcher's own directory, not an employer directory.
- Extraction is limited to the ten listed identities and their targets.
- **The subscription is paid by the researcher's employer.** The paper must carry a funding statement, and the
  project's independence rule may need the researcher's own amendment to name this exception.

**What the lab may claim** (proposal):
1. **Observability:** which of the 17 signals Azure telemetry can set, per identity type, under stated licences.
2. **Verification of the evidence pipeline** against conditions that are true by construction.
3. **Behaviour** under real, correlated missingness.

It gives **no ground truth for risk or decision, no validation, and is not held out**, because the design team built
it.

**Steps.** Each step is committed before the next: independence confirmation; a design-intent register written by the
researcher; mechanical and structural predictions; frozen extraction rules and pseudonymisation; one read-only
snapshot taken by the researcher; extraction; model runs.

**Degradation and provenance.** Degradation is by subtractive replay on the frozen snapshot: one telemetry source is
excluded at a time, or the lookback window is shortened. Telemetry-derived cards follow their own provenance
convention:
- supported only when the source covered the whole window;
- partial range when telemetry sets only a floor;
- missing when the source is absent or too short;
- **never assumed normal**;
- declared design inputs coded as supported "declared" and removed in a telemetry-only view.

**Separation and minimal version.** Lab cards are never pooled with S01 to S30 or the gap cards, and are reported as
counts only. The minimal version uses the existing identities, free-tier sources and the five signal models.

**Sources.** Telemetry sources and their licence and retention limits come from the Microsoft Learn pages listed in
SOURCES.md, read 2026-11-14 (vendor documentation, some marked AI-assisted by Microsoft). Points that could not be
confirmed (for example, whether exporting Entra logs needs a paid edition) are marked unconfirmed.

---

## 8. Deviations and disclosures

1. **Unblinding (2026-11-13).** The researcher chose to see model output and run the expert analysis before finishing
   their own coding and before setting the three deferred numbers:
   - the non-inferiority margin;
   - the expert-reliability threshold;
   - the minimum pattern effect size e.

   Two expert responses received earlier, which had been agreed to stay sealed until the plan was tagged, were opened
   as part of the response file. Consequences:
   - the researcher's coding cannot be blind;
   - every result that depends on a deferred number is exploratory.
2. **No commit before data.** The analysis plan, baselines and model documents were approved in session on
   2026-11-11. They were first committed on 2026-11-14, after the expert data were opened. Their "written before"
   status rests on dated file text and the decisions log, not on git.
3. **Expert data collection** departed from the plan (section 5): drafts shown; risk and decision derived by v3's
   rules; two experts instead of three; collection before tool, ethics and consent were settled. The researcher
   submitted ratings although an earlier safeguard said the researcher would not rate; those ratings are reported
   separately.
4. **Choices made after outputs existed**, each labelled in its table and each with the earlier rule's result shown
   beside it where a rule was amended:
   - relabelling of no-op rows (rates before and after);
   - the NHIMG flag rule (before and after, as counts);
   - adding v2 to the pattern set (three-model view beside);
   - the v2 crosswalk and policy;
   - the generalised MSE;
   - the NHIMG step and edge rule;
   - extending the Report 5 protocol to all six models;
   - its all-30-card set;
   - the discussion of expert weighting (equal weight kept as primary);
   - the recode of section 2.4.
5. **S29** was recoded three times, each time with its Report 5 label known. The first recode raised agreement with
   the Report 5 labels by one card in each arm. That increase is not evidence of improvement.
6. **Pre-registered against exploratory.**
   - *Written before the corresponding outputs existed* (by their own dated text, not committed): the plan sections up
     to the gap cards; the baseline definitions; the NHIMG-based model revision and its hash-frozen rubric; the swap
     form; the gap-card rules.
   - *Exploratory:* anything that uses a deferred number; every comparison with the current expert file; the
     13 November amendment where it uses a deferred number; the Report 5 protocol on six models; every result on the
     recoded inputs, labelled "inputs recoded after results existed".
7. **Planned but not done:** matrix elicitation; minimal-pair vignettes; the paired full/reduced card test; the
   independent outside coder; the researcher's coding and evidence labels; the breach-tag re-coding; the gap-card runs.

---

## 9. Limitations

**Evidence and design**
- **No ground truth; development data only** [evidence-backed]. The cards are synthetic and were written, coded and
  labelled by the design team. Nothing here is a held-out evaluation.
- **Anchored expert reference** [evidence-backed]. Two experts, drafts shown, risk derived by v3's rules. Agreement
  favours v3 by construction. All raters share one employer, which may share practices and raise expert-expert
  agreement [opinion on the direction].
- **Card-wording ambiguity** [evidence-backed]. Free text did not map cleanly to signals. It needed an audit, a recode
  and a series of rulings, all after results existed. A blind second coder has not yet measured it.
- **The coding is not independent** [evidence-backed]. Both coding paths were produced by the design side: the AI
  agents, the researcher's rulings and the provisional NHIMG codes.
- **Assumed-normal share** [evidence-backed]. About two-thirds of inputs are assumed normal, so v3's ranges are bounds
  under its rules, not on the identity. The arm and assumed-normal tests measure this but do not remove it.
- **Missing anchor texts** [evidence-backed]. Anchor texts for credential leakage, and the original anchor texts at 100
  for every signal, are not in the repository, so those codes cannot be checked against written anchors.
- **Coverage gaps** [opinion on the mapping]. Three OWASP NHI risks have no primary card, and machine credentials that
  survive offboarding are uncovered.

**Models and analysis**
- **Risk-matrix criticism.** Cox (2008) shows that risk matrices can rank risks poorly and discard information through
  coarse categories. v3 uses an ordinal 5 x 5 matrix. Responses built in: ranges and gap flags; additive and
  worst-case alternatives; rank-based outcomes; a statement that ordinal levels are not probabilities. Not addressed:
  without outcome data the matrix cannot be shown to beat a quantitative model [opinion].
- **Shared elements** [opinion]. All models share the cards, the 25-point scale (or the guide's 0 to 9), the
  low/high range construction and the decision policy. "Generic" patterns are not robust to these. The additive style
  appears twice in the four-model set.
- **Forking paths** [evidence-backed]. Many choices were made after outputs existed (section 8). They are disclosed
  and labelled, but they cannot be undone, and the pattern computation as run omits three of the pre-registered
  safeguards.
- **Small samples** [evidence-backed]. Thirty clustered cards give wide intervals. With two experts, expert-expert
  reliability is weak and the leave-one-out reference reduces to a single other rater. Groups under 8 cards are
  descriptive only.
- **Independence of checks** [opinion]. The cross-checks were made by AI agents of one system under the researcher's
  direction. The critic's recomputation is independent code, not an independent team.
- **Practitioner comparator** [evidence-backed]. The NHIMG-based model rests on an AI-assisted practitioner guide.
  The study adds interpretations where the guide is silent, and these are tagged as opinion.
- **Source confirmation** [evidence-backed]. Several method citations (Gwet; Krippendorff; Holm; Cohen; Cameron et
  al.; Hubbard and Evans; Stuart and Maxwell) are still marked unconfirmed in the sources register and must be
  verified before submission. No source is registered yet for Kendall's tau-b or unweighted Cohen's kappa.

---

## Notes for the researcher (working notes; remove before submission)

### A. Where documents disagree
1. **The assumptions register is stale on the recode.** Rows 1.25 and 4.9.9 say the critic's check and the recode are
   not done. The critic's apply-ready check passed, and the recoded file is in commit fac5b58. Row 4.0.6 says nothing
   has been committed since the initial commits; three commits now exist. STATE (Implementation) says the restructure
   is "staged, not committed"; it is commit 39f256c.
2. **Assumed-normal share.** The Azure lab protocol, the register (row 1.6) and a proposal entry quote 71% (362 of
   510), which is the pre-recode figure. After the recode it is 68% (348 of 510). This draft uses the recoded figure
   with the old one beside it.
3. **Report 5 card set.** Register row 4.9.2 ties the all-30 set to the older Arm 1 rule (row 1.9, superseded). The
   protocol's amendment (section 1a) uses coding rule v2 inputs and governs. This draft follows the amendment.
4. **Bootstrap size.** The plan fixes B = 10,000. The pattern tables used B = 2,000 and omitted e, Holm and the
   policy-free check.
5. **"Not enough information" rule.** Plan sections 3 and 4 still give the strict-majority rule. The researcher
   replaced it with "use the ratings given", and the first analysis excluded one-NEI components.
6. **Full/partial rule.** Plan 11.6 says "DEFERRED", but the rule was frozen with three clarifications.
7. **Model name.** The accepted name is "NHIMG-based model". Newer files and the register say "guide-based". This
   draft uses the accepted name.
8. **Baselines table.** Its comparison table still says the NHIMG-based model ignores consequence and treats A as
   known normal. That came from the withdrawn first revision.
9. **Researcher as rater.** The earlier safeguard says the researcher does not rate; the researcher submitted ratings,
   now in a separate column.
10. **Wrong-value cells.** The spec says S or S0, the plan says S, and the implementation uses S and S0.
11. **v3 sensitivity grid.** Plan section 5 calls matrix x cap x floor x bound x arm "24 configurations". That
    product is 24 without the arm and 48 with it.
12. **Arm 2 as the expert comparator** is still a proposal in the decisions log, but the plan and every run use it.
13. **Kept-cell count.** The coding-rule file header says its script asserts 18 kept cells; the last recount asserted
    14, and the critic 16.
14. **Report 5 protocol.** The earlier decision kept it as v3-only verification; the 2026-11-14 decision reverses
    that. Both statuses are pending.

### B. Items to confirm before this draft is final
1. Formal statuses. Almost every rule after 2026-11-11 is "(status pending)". Do you want to mark them in the
   decisions log before the paper cites them as settled?
2. Which pattern-class rule the paper reports as primary: the pre-registered rule (with e, Holm and the policy-free
   check, e still unset) or the interval rule as run. If e is set now, it is set after outputs were seen.
3. Primary reading of expert ranges (lowest end, or "range = could not decide").
4. Whether the expert analysis is re-run on the recoded inputs, with before/after figures (assumed in section 4).
5. Whether the reference pack (expected outputs and perturbation targets) has been regenerated on the recoded inputs.
   Only the new signal file is in the data folder.
6. Whether a sensitivity row with S29 as a gap card is added.
7. The funding statement for the employer-paid Azure subscription, and whether the project's independence rule is
   amended to name it.
8. Whether the rating tool randomised card order, and who wrote the drafts file.
9. Whether citations marked unconfirmed (and Kendall's tau-b, Cohen's unweighted kappa, Gwet's AC2) are verified
   before submission. This draft names no page numbers.
10. Whether the earlier practicum reports (Report 5, Report 6) are cited as such.
11. Pseudonymisation of participant names elsewhere in the repository before anything is shared. This draft names no
    participant.

### C. Source map (for traceability only)
| Section | Main repository sources |
|---|---|
| 1 | STATE (Research); analysis plan sections 0, 2, 7; decisions log (pilot response; scope ruling) |
| 2.1 to 2.2 | SPEC_v3 sections 2, 4, 7; data file legend; analysis plan 11.5, 12; gap-cards file; NHIMG rubric; register section 1 |
| 2.3 to 2.5 | `arm-coding-rule-v2.md` sections 0 to 3, 5, 7; decisions log rulings of 2026-11-14; recode run record |
| 3 | SPEC_v3 sections 3 to 5, 9; `nhimg-model.md`; `baselines.md`; coverage-completion proposal sections 2 to 4; register section 2 |
| 4 | analysis plan 11 and the 13 November amendment; coverage-completion proposal 5 to 7; swap spec; Report 5 protocol file sections 1, 1a, 2, 3; register section 4 |
| 5 | expert-agreement handoffs; expert-agreement critique; decisions log 2026-11-13 (late) and 2026-11-14 (later) |
| 6 | `code-structure.md`; restructure handoff; git log and tag |
| 7 | `azure-lab-protocol.md`; decisions log (lab independence statements) |
| 8 to 9 | register sections 6 and 8; analysis plan sections 8 and 9 |
