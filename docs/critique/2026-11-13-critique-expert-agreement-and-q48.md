# Independent critique: expert-agreement analysis and Q48 spot-check (2026-11-13)

Reviewer: independent-critic. Scope:
- (1) `results/2026-11-13-expert-agreement-analysis/` (run.json, input CSV, output CSVs) and the handoff
  `docs/context/handoffs/2026-11-13-java-implementer-expert-agreement-analysis.md`, against
  `docs/research/analysis-plan.md`, `docs/nhi-v3-reference/SPEC_v3.md` section 11 and
  `docs/nhi-v3-reference/data/review_drafts.json`;
- (2) the NHIMG-based, weighted-average and perturbation rows of `results/2026-11-11-three-model-first-pass/`
  and `results/2026-11-13-unknown-rule-swap/` (open question Q48).

**Blinding.** The researcher has consented to see outputs (task brief, 2026-11-13). This file therefore
contains model output and expert data. **Participants are not named here.** "Expert A" is the IAM-team
reviewer and "Expert B" the Security-team reviewer. Both have status `submitted`.

Tags: **[evidence-backed]** = a number I computed from repository files (the method is in section 6);
**[opinion]** = a judgement the data cannot settle.

## 1. Summary table (ranked by impact on the paper's conclusions)

| # | Severity | Issue | Short action |
|---|---|---|---|
| 1 | **High** | The expert "overall risk" and "action" are not ratings. The tool computed them from the three component answers with v3's own matrix, damage floor and range logic (102 of 102 rows). Every risk- or decision-level agreement figure, including H1 and H2 and every baseline comparison, therefore scores the models against v3's aggregation rule | Record a design deviation. Do not report H1 or H2 as tested on these data. A new instrument must collect risk and decision directly |
| 2 | **High** | The drafts shown to the experts are a v3 projection, and the experts mostly kept them. Draft components lie inside v3 Arm 2's component ranges on 90 of 90 cells. Risk computed from the drafts has the same low end as v3 on 30 of 30 cards (both arms). Where either expert departed from the displayed draft, the two experts disagreed with each other on 13 of 13 cells. v3 at 0.94 and expert-expert at 0.97 measure anchoring | Report as agreement with anchored, v3-aggregated responses only, never as validation. Collect cold ratings from new raters |
| 3 | **High** | Protocol and independence. Ratings were collected while the rating tool and ethics sign-off were still open (Q4), before the plan was committed or tagged. The responses were opened before the tag. The researcher now sees output before finishing their own coding (the plan's R-3 safeguard). Participant names are written into repository documents | Log each as a dated deviation. Pseudonymise names. Settle Q4. Treat the researcher's later coding as non-blind |
| 4 | Medium | The unplanned "lowest end" reading of expert ranges decides how the baselines rank. Under a reading closer to the Q31 rule (an expert range means "could not decide"), the worst-case baseline moves from 0.01 to 0.67 | Report both readings. Fix the primary reading before any new ratings |
| 5 | Medium | NEI handling differs from the recorded rulings. One-NEI components were excluded, although Q31 says "use the rating(s) given". The gap-versus-NEI analysis (H4) was run at card level, although plan section 4 item 4 defines it per component | Recompute both as written. The effect is small and is shown below |
| 6 | Medium | The one partial-vs-full result whose interval excludes 0 (5 full cards, decision outcome) comes from a degenerate bootstrap. It also falls under the frozen rule "fewer than 8 cards: descriptive only" | Do not cite its interval. Label it descriptive |
| 7 | Low | Tool action text departs from SPEC section 5 on 9 rows (an evidence gap with a High lower end shows the floor-only "Review now" text). The decision level is unaffected | Note in the limitations |
| 8 | Low | "Decision column": the CSV column literally named `decision` holds agree/adjust/skip, i.e. acceptance of the draft. Neither available reading gives a cold decision | Report the action-derived level as secondary and agree/adjust as an anchoring descriptor only |
| 9 | Low (resolved) | Component label orders, which the implementer assumed, are confirmed from the data | None |
| 10 | Low | Q48 spot-check: every NHIMG, weighted-average and perturbation row I recomputed matches. Rank and queue fields were not checked | Close Q48 for the fields listed in section 4. Ranks are still open |

Counts: 3 High, 3 Medium, 4 Low.

**What reproduces [evidence-backed].** Every headline number in the handoff reproduces, from my own code
(section 6) with a different bootstrap seed, to two decimals for the point estimates and within 0.01 for the
interval ends. The details are in section 5.

## 2. The High items

### 2.1 Expert risk and action are computed by v3's aggregation, not rated (item 1)

**Evidence [evidence-backed].**
- The tool's risk can be predicted from the three component answers. Use the damage answer as the impact
  level and MAX(hygiene, exposure) as the likelihood level, treat "?" as the range 0..4, and apply
  `RISK_MATRIX` with the R13 damage floor from `nhi_v3_reference.py`. This reproduces the displayed risk
  on **102 of 102** non-skip rows (all reviewers, all statuses).
- Alternatives fit worse: without the floor, 93 of 102 rows match; with the unmodified NIST Table I-2 plus
  the floor, 37 of 102.
- The action is a function of the components: 42 distinct combinations, 0 with two different
  (risk, action) pairs. The implementer found the same.
- The action text equals SPEC section 5 text on 93 of 102 rows. The 9 others are evidence-gap rows with
  a lower end of High (item 7). The "Investigate:" sub-texts follow which component is "?": damage "?"
  gives "what it can reach" (R12).
- `SPEC_v3.md` section 11 states the design: "The review combines them with the same matrix, floor and
  range logic."

**Consequences [evidence-backed by the arithmetic above; the reading is opinion].**
- The plan requires experts to rate "overall risk level (0-4), and decision" (section 1 item 2). The tool
  did not collect either.
- Agreement on the primary outcome therefore tests whether a model reproduces **v3's matrix applied to
  expert components**. For v3 this reduces to component agreement. For the privilege-only,
  weighted-average, worst-case and NHIMG-based models it measures closeness to v3's aggregation. H2
  ("structure adds value") is built to favour v3 and cannot be tested on these data.
- The evidence-gap comparison inherits the same problem: an expert "range" is produced by v3's range logic
  from a "?" answer.

**Evidence against [evidence-backed].** The component answers are the experts' own (subject to item 2), so
component-level agreement (H3) remains informative. Computed for v3 Arm 2 (low end) against the expert
consensus, both experts numeric:

| Component | Cards | QWK |
|---|---|---|
| Damage | 18 | 0.97 [0.89, 1.00] |
| Hygiene | 23 | 0.90 [0.81, 0.96] |
| Exposure | 26 | 0.96 [0.91, 0.99] |

The implementer did not report these model-versus-expert component figures. They are the only v3-expert
figures that do not pass through v3's own aggregation.

**Test that would settle it.** A cold round in which experts give overall risk and decision directly, with
no automatic derivation, and components rated separately. The model's aggregation can then be compared
with the experts' own aggregation of their components. Until then, H1 and H2 have no data.

### 2.2 The drafts are a v3 projection, and anchoring dominates (item 2)

**What produced `review_drafts.json` [evidence-backed].** I compared each draft component with v3's
component levels from `scenarios_v3_signals.json`, using the reference code:
- damage = inherent impact;
- hygiene = level(MAX(D1, D2, MIN(D4.3, 75)));
- exposure = level(MAX(D5, escalated D3)).

| Comparison | Arm 1 | Arm 2 |
|---|---|---|
| Draft equals v3 point value, or "U" where v3 is a range | 78 of 90 | 76 of 90 |
| Draft integer equals the low end of a v3 range | 6 | 14 |
| Draft outside the v3 range | 6 (all hygiene "U" where Arm 1 has 0) | **0** |
| Risk derived from the drafts: same low end as v3 | **30 of 30** | **30 of 30** |
| Risk derived from the drafts: same full range as v3 | 21 of 30 | 22 of 30 |

Results with the pre-reissue data (`data/previous/`) are the same, apart from S29, whose draft hygiene of 1
fits both codings.

**Evidence against a mechanical v3 output [evidence-backed].** Identical provenance gives different draft
values:
- S01 and S11 have the same hygiene provenance in both arms (all A or S0; D4.3 M in Arm 2);
- yet the S01 draft hygiene is 0 and the S11 draft hygiene is "U".

The rationales are hand-written. No generator script is in the repository.

**My reading [opinion].** `review_drafts.json` is a hand-authored draft from the design team (README: "from
the Report 6 design work"). It is aligned with v3 Arm 2 through the shared crosswalk (D-010). It is not a run
of the v3 code. I cannot tell from the repository whether the drafts were written from the signals or the
signals from the drafts (Q50). The circularity holds in either direction.

**What the experts saw [evidence-backed].**
- Values reconstructed from `kept_*=true` are consistent across reviewers (90 cells, 0 conflicts).
- They equal `review_drafts.json` on 88 of 90 cells. S05 and S21 damage were shown as "?", not "Limited".
  This confirms the implementer's finding.
- Component answers equal to the draft: Expert A 74 of 87, Expert B 84 of 90.
- On the 29 two-rater cards (87 cells), both experts kept the displayed value on 74 cells. On the 13 cells
  where either departed, **the two experts disagreed every time** (11 cells with one departure, 2 with two).
  Expert-expert agreement beyond the anchor is therefore nil on these data.
- Draft and v3 are indistinguishable as predictors: the draft's QWK with the expert component consensus
  equals v3's on all three components (0.966, 0.904, 0.964).
- The researcher's statement (DECISIONS, 2026-11-13 late) that experts "were asked to report their decision
  cold" is not supported. No decision independent of the components exists (2.1).

**Consequence [opinion].** The 0.94 figure (v3 against consensus) and the 0.97 figure (expert against expert)
are mainly a measure of how often experts accepted a v3-aligned draft. The plan's rule "Any claim about
anchoring ... Not allowed: experts rated cold" no longer describes the data. The plan needs a dated
deviation entry. The paper may not use "validation" for any of these numbers (CLAUDE.md).

**Test.** Cold ratings from raters who have not seen the drafts. The two current experts have seen them and
cannot be re-used as cold raters [opinion].

### 2.3 Protocol, independence and ethics (item 3)

**Evidence [evidence-backed].**
- Plan header: "Nothing may be sent to raters until the rating tool and the ethics sign-off are settled".
  Q4 is still OPEN.
- Yet the CSV holds 106 rows from 5 reviewers, 2 of them with status draft.
- The plan was never committed or tagged (HEAD `229883b`; the model code is untracked).
- The sealed responses were opened before the tag (DECISIONS 2026-11-13 late).
- R-3 requires the researcher to code "before seeing the AI codes or any model output". The researcher's
  NHIMG coding and full/partial labels are not finished, and outputs are now visible.
- Reviewer full names appear in the implementer's handoff, `STATE.md`, `run.json` and output CSVs
  (`reviewers.csv`, `facts.json`).
- I found no employer branding in the CSV itself. The tool's location is unknown (Q4).

**Evidence for the researcher's position.** The researcher chose to proceed and recorded the blinding
deviation (DECISIONS line 253). Rater affiliation is allowed (P-035 response).

**Action [opinion].**
- Log three dated deviations: collection before ethics and tool clearance; analysis before freeze; loss of
  coder blinding.
- Replace names with codes in shared documents, pending the ethics ruling.
- From now on, treat the researcher's coding as non-blind. An outside coder (Q21) becomes more important.

## 3. Interpretive choices (Medium and Low items)

### 3.1 Lowest-end reading of expert ranges (item 4)

The plan defines low and upper ends for the **model** only (section 4 item 3). Applying them to the expert
ranges is the implementer's choice. It is flagged in their handoff.

**For [opinion].** The expert range is produced by the same low/high logic, so comparing like with like is
coherent.

**Against [opinion].** Under Q31, an expert "?" means "could not decide". A tool-generated range is then
closer to a non-rating than to a low value.

**Alternative computed [evidence-backed].** Use only point risk ratings. Where both experts gave a range,
the card is undecidable. That leaves 14 cards (1 resting on a single rating):

| Model | Lowest-end QWK, 29 cards (implementer) | QWK, 14 cards (alternative) |
|---|---|---|
| v3 Arm 2 | 0.94 | 0.96 [0.77, 1.00] |
| Worst-case (B3) | 0.01 | **0.67** [0.34, 1.00] |
| NHIMG-based | 0.49 | 0.44 [0.02, 0.71] |
| Privilege-only | 0.53 | 0.42 [0.14, 0.71] |
| Weighted-average | 0.15 | 0.09 [0.01, 0.18] |

Under the alternative, the worst-case baseline ranks second. The baseline ordering depends on an unplanned
choice.

**Action.** Report both readings, and pre-declare one before any new ratings.

### 3.2 NEI with two experts (item 5)

**Evidence [evidence-backed].** Q31 says: "If at least one expert gives a rating, use the rating(s) given".
Q32 replaced the strict-majority rule. `run.json` instead excludes a component "if exactly one is NEI". This
affects exposure on 2 cards (0 for damage and hygiene). v3 Arm 2 exposure QWK against consensus is 0.96 on
26 cards with the exclusion, and 0.92 [0.80, 0.98] on 28 cards under Q31.

**Component-level H4** (plan 4.4: model component range spans more than one level vs expert all-NEI), v3
Arm 2:

| Component | Both | v3 only | Experts only | Neither | Cohen kappa |
|---|---|---|---|---|---|
| Damage | 11 | 3 | 0 | 15 | 0.79 |
| Hygiene | 6 | 8 | 0 | 15 | 0.44 |
| Exposure | 1 | 0 | 0 | 28 | — (one case) |

The implementer reported a card-level "all experts have a risk range" rule (kappa 0.65), which is not the
plan's definition. Both versions inherit the draft anchor: the experts' "?" on damage falls exactly where
the draft showed "U".

### 3.3 Decision column (item 8)

**[Evidence-backed]** The CSV column `decision` holds agree 77, adjust 25, skip 4. It records acceptance of
the draft, not a decision. The action-derived level is a function of the components (2.1).

**[Opinion]** The implementer was right to report both. Neither is a cold decision. Recommendation: the
action level is the secondary outcome, labelled "derived"; agree/adjust is an anchoring descriptor only.

### 3.4 Component label orders (item 9, resolved)

**[Evidence-backed]** In rows with `kept_*=true`, each label maps to exactly one draft integer:

| Component | 0 | 1 | 2 | 3 | 4 |
|---|---|---|---|---|---|
| Damage | — | Limited | Serious | Severe | Catastrophic |
| Hygiene | Well maintained | Minor gaps | Clear gaps | Serious gaps | Unmanaged |
| Exposure | None | Limited | Internal | Wide | Public or active |

The S27 draft text ("At least Severe ... it would be Catastrophic") agrees. Damage "Minimal" never occurs in a
kept row, so its position at 0 is inferred. The implementer's assumed orders are confirmed.

### 3.5 Partial vs full, excluding ambiguous cards (item 6)

**[Evidence-backed]**
- The full group has 5 cards, all exact matches on decision. QWK is 1 in every defined resample, and about
  2% of resamples are undefined and dropped (205 of 10,000 in my stratified run).
- The reported interval -0.26 [-0.61, -0.06] therefore reflects variance in the partial group only.
- The frozen Q33 rule says that if either group has fewer than 8 cards, the comparison is descriptive only.

## 4. Q48 spot-check: NHIMG, weighted-average and perturbation rows (item 10)

I implemented each model from its spec, not from the Java or the implementer's Python:
- NHIMG-based: `nhimg-model.md` revision 2 sections 4-7, with the impact rule in `nhimg-card-scores.md` 2.1;
- weighted-average: `baselines.md` B2, with exact fractions;
- perturbation families: plan 11.2 and 11.2a.

Where the specs are silent, I adopted the implementer's documented readings (Q38 flags fixed; Q41 clipping,
p kept, a cell that cannot move is not run; NC parts treated like U). Agreement is therefore conditional on
those open readings.

| Rows | Fields compared | Result |
|---|---|---|
| NHIMG baseline, first pass: primary, N-S2, N-S3, N-S4, N-S6, V-G (180) | impact low/high, likelihood means, levels, decision, gap | **180 of 180** |
| NHIMG baseline, swap run 2 (30) and run 1 (30) | same | **60 of 60** |
| Weighted-average, 3 weightings x 2 arms, in all three runs (540) | T low/high (exact), levels, decision, gap, worst-case decision | **540 of 540** |
| v3 and weighted-average perturbation rows, first pass, all 10 families (5,802) | base and perturbed low/high/decision/gap, decisionChanged, direction, width change | **5,802 of 5,802** |
| NHIMG perturbation rows, first pass, all 10 families incl. "no activity data" (1,361) | base and perturbed low/high/decision/gap, decisionChanged; F2-N cell lists against my own linkage (360 of 360) | **1,361 of 1,361** |
| Swap run 1, v3 perturbation rows with the Medium floor (2,901) | perturbed low/high/decision/gap | **2,901 of 2,901** |
| Swap run 2, NHIMG perturbation rows, unknown low 0 (1,361) | same | **1,361 of 1,361** |
| Coverage: F1 (S/S0 cells) and F3a (A cells), both models and arms | every eligible cell exactly once | complete; no duplicates or extras |

**Not checked:** `rankBefore`, `rankAfter`, `rankDisplacement` and top-10 fields; fleet Kendall tau-b and
top-10 overlap; the `note` column.

**Structural fact re-confirmed.** The weighted-average model's maximum high-vector total over all 60
scenario-arms is 40.3, below the 62.5 High cut-point (addendum A2, Q49).

## 5. Reproduction of the expert-agreement headline numbers

Rules used: status=submitted; the researcher's rows excluded; skip rows dropped; S24 excluded (1 rating).
Consensus is the median of two values, ties to the higher level (ceil of the mean). QWK uses fixed
categories 0-4. Bootstrap: 10,000 scenario resamples, percentile 95%, seed 7; resamples with an undefined
statistic are dropped and counted (0 in every main figure).

| Figure | Implementer | Mine |
|---|---|---|
| Expert vs expert, risk low end | 0.97 [0.92, 1.00] | 0.972 [0.93, 1.00] |
| Expert vs expert, risk upper end | 0.95 [0.81, 1.00] | 0.950 [0.81, 1.00] |
| Expert vs expert, decision | 0.97 [0.89, 1.00] | 0.974 [0.89, 1.00] |
| v3 Arm 2, risk low end | 0.94 [0.87, 0.99] | 0.945 [0.87, 0.99] |
| v3 Arm 2, risk upper end | 0.65 [0.38, 0.86] | 0.650 [0.38, 0.86] |
| v3 Arm 2, decision | 0.85 [0.68, 0.96] | 0.851 [0.68, 0.96] |
| v3 Arm 1, risk low end | 0.94 | 0.945 |
| NHIMG-based, risk low end | 0.49 [0.21, 0.71] | 0.486 [0.22, 0.71] |
| NHIMG-based, decision | 0.22 | 0.220 |
| Privilege-only, risk low end | 0.53 [0.26, 0.72] | 0.526 [0.26, 0.72] |
| Weighted-average, risk low end | 0.15 [0.09, 0.22] | 0.155 [0.09, 0.22] |
| Weighted-average, decision | -0.14 | -0.144 |
| Worst-case, risk low end | 0.01 [-0.15, 0.19] | 0.008 [-0.15, 0.19] |
| Kendall tau-b, weighted-average T(low) vs consensus low end | 0.70 [0.56, 0.81] | 0.704 [0.56, 0.81] |
| Kendall tau-b, weighted-average T(high) vs consensus upper end | 0.52 [0.26, 0.71] | 0.518 [0.27, 0.71] |
| Kendall tau-b, v3 levels | 0.91 [0.80, 0.98] | 0.910 [0.80, 0.98] |
| Evidence gap, v3 Arm 2 (all-range rule) | 13/3/2/11, 83%, kappa 0.65 | identical, 0.828, 0.654 |
| Evidence gap, weighted-average / privilege-only / NHIMG-based | 83% / 72% / 48% | 0.828 / 0.724 / 0.483 (kappa -0.064) |
| Partial vs full (20 vs 9), v3 risk low end | 0.93 vs 0.97, -0.04 [-0.19, 0.06] | 0.926 vs 0.968, -0.042 [-0.20, 0.06] |
| Partial vs full, v3 decision | -0.13 [-0.46, 0.12] | -0.130 [-0.46, 0.12] |
| Partial vs full, NHIMG-based / privilege-only, risk low end | -0.01 / -0.19 | -0.009 / -0.185 |
| Displayed vs `review_drafts.json` | 88 of 90 | 88 of 90 |
| Consensus risk low end equals displayed draft | 27 of 29 | 25 of 29 against the file values; the 2 extra differences are S05 and S21, displayed as "?" |

My partial-vs-full intervals use a bootstrap stratified within group. The implementer's scheme gives the
same intervals to within 0.01.

**Run record [evidence-backed].**
- `run.json` records the configuration, command, deviations and SHA-256 of inputs and script.
- I re-hashed the input CSV, `analysis.py`, the five model CSVs, `analysis-plan.md`, `evidence-labels-ai.md`
  and `review_drafts.json`: all match.
- There is no code commit (the tree is dirty and untracked), as `run.json` states.

## 6. Method (reproducible; scripts in the session scratchpad, not in the repository)

Directory: `/private/tmp/claude-501/-Users-vinit-khera-nhi-experiment/d27a02f6-837c-4ad2-b615-bf46b4e3611b/scratchpad/critic/`.
All scripts were run with `python3 -I`, in pure Python, without numpy and without `scripts/analysis.py`.

| Script | What it computes |
|---|---|
| `ea.py` | Expert filtering, consensus, QWK, Kendall tau-b, gap agreement, partial vs full, bootstrap |
| `circ.py`, `circ2.py` | Label map, tool-derivation test, action test, displayed-value reconstruction, draft vs v3 components, draft-derived risk |
| `comp.py` | Component-level v3 and draft QWK; component-level H4 |
| `alt.py` | Alternative reading of expert ranges; functional check |
| `nh.py` | NHIMG-based model |
| `wa.py` | Weighted-average model |
| `pert.py`, `pertn.py` | Perturbation rows |
| `swapp.py` | Swap-run perturbation rows |

The v3 calculations import the unchanged `nhi_v3_reference.py`.

## 7. Status of earlier critique items

| Item | Status | Basis |
|---|---|---|
| C2 circularity (scenarios, drafts, labels, model) | **Open, and now shown in the expert data** | Section 2.2 |
| C7 no inferential statistics | **Partly resolved** | Cluster bootstrap with B = 10,000 is implemented for the expert analysis, and I reproduced it. The perturbation rates still have no intervals |
| C1 verification vs validation | **Partly resolved** | The implementer's handoff and `run.json` correctly say "not validation". Legacy names remain (P-006) |
| Three-model critique item 6 (commit and tag before the sealed responses are opened) | **Not met** | The responses were opened without a commit or tag |
| Three-model critique item 7 and Q48 (independent recompute of NHIMG and perturbation rows) | **Resolved** for the fields in section 4 | This review |
| Addendum A2 / Q49 (weighted-average reach) | Re-confirmed | Maximum total 40.3. Still open as a reporting decision |

**Self-correction [opinion].** The 2026-11-13 three-model critique ranked the swap issues as the top High
items. The new evidence (sections 2.1 and 2.2) affects the paper's central agreement claim directly. The swap
items are appendix-only and now rank below it. I also wrote there that the researcher "stays blind"; that no
longer holds.

## 8. Proposals and questions added

- `DECISIONS.md`: P-048 to P-050 (Proposed).
- `OPEN_QUESTIONS.md`: Q50 to Q53.
