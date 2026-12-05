# NHI Identity Risk Model v3 — Implementation Specification

Source: NHI Progress Report 6 (Appendices E–H). This file is the contract for the Java
implementation. `reference/nhi_v3_reference.py` implements it exactly; the Java code must
produce identical results for every scenario and arm (`data/expected_outputs.json`) and the
same perturbation counts (`data/perturbation_expected.json`).

The Report 5 model (18 signals, Arm 0) must remain runnable unchanged for comparison.

---

## 1. What changed from Report 5

| Area | Report 5 | v3 |
|---|---|---|
| Signals | 18 | 17: D4.3 added; D2.4 merged into D1.2; D3.4 merged into D3.2 |
| Role of D4.1, D4.2 | Likelihood | Impact (capability) |
| Likelihood | MAX(D1–D5) | MAX(hygiene, exposure) |
| Impact | MAX(D6.1, D6.2) | Inherent impact from capability and consequence |
| Output | One action category | Risk level (5 levels) + decision + evidence-gap flag |
| Matrix | Report 5 matrix | Tailored from NIST SP 800-30 Table I-2 (below) |
| Missing evidence | Any uncertain signal → UNRESOLVED | Gap only when the range spans more than one risk level |
| New rules | — | D4.3 cap 75, damage floor, damage bounded by consequence, partial ranges |

## 2. Signals (17) and their role

| Dimension | Signals | Role |
|---|---|---|
| D1 Credential security | D1.1 mechanism strength; **D1.2 credential validity and renewal** (secrets, tokens and certificates; absorbs D2.4); D1.3 sharing and reuse | Hygiene (likelihood) |
| D2 Lifecycle | D2.1 workload association; D2.2 ownership; D2.3 dormancy | Hygiene (likelihood) |
| D3 Behavior | D3.1 volume and rate; **D3.2 sequence and tool-use deviation** (absorbs D3.4, AI agents); D3.3 network location | Exposure (likelihood), escalated |
| D4 Capability | D4.1 permission depth; D4.2 boundary crossing | Impact (capability) |
| D4 Privilege gap | **D4.3 least-privilege gap** (new) | Hygiene (likelihood), capped at 75 |
| D5 Exposure | D5.1 network exposure; D5.2 credential leakage; D5.3 federation and trust | Exposure (likelihood) |
| D6 Consequence | D6.1 target criticality; D6.2 asset consequence | Impact (consequence) |

**Scope (wording only, added 2026-11-11 by researcher ruling; no change in behaviour).** The model
scores exposure **conditions** of an identity. If an unauthorized party is suspected of using a
credential, or has been confirmed to use it, that is a security incident for immediate response. It is
outside this proactive risk model. Card wording about whether misuse or another event happened is neither
scored nor coded as unknown, with one exception (researcher rulings 2026-12-05, post hoc): behavior signals
D3.1-D3.3 are Missing when the card says that the identity's use, or the record that would show its use, is
unknown or not supplied; "use" includes access to or retrieval of the credential by others. Wording that no
anomaly or misuse is described, reported or evidenced leaves them assumed normal. Example: on S02, "does not
establish whether ... [the secret] was accessed by an unauthorized reader" makes D3.1-D3.3 Missing; D5.2 stays
Missing because the card does not establish whether the secret value appeared in logs, which is an exposure fact.
_Wording corrected 2026-12-05 (researcher acceptance of P-088). No change in behaviour: the calculation, the
reference code and every expected output are unchanged; the data already carry these codes._

**Gap in this spec:** the anchor definitions for D5.2 (credential leakage) at 0/25/50/75/100 are not
written in this file or elsewhere in the v3 reference pack (see OPEN_QUESTIONS Q35 and Q14). This file
does not define them.

**Merging (data migration from Report 5):** new D1.2 = the higher of old D1.2 and D2.4;
new D3.2 = the higher of old D3.2 and D3.4. If either source is Missing, the merged signal is
Missing. If both are N/A, the merged signal is N/A.

All anchors are on 0, 25, 50, 75, 100 and map to levels 0–4 (`level = score / 25`).
Scores are ordinal, never probabilities, never summed (R1).

### Revised anchors
- **D4.1 at 50:** environment-scoped data-plane modification, or read access to sensitive or
  regulated cleartext. Whether that exceeds need is scored in D4.3, not here.
- **D6.2 at 75:** regulated or highly sensitive data whose exposure requires disclosure,
  penalties or a regulatory response. Describes the asset only; the identity's access is D4.

### D4.3 Least-privilege gap (granted vs required authority)
Capability classes from D4.1: C0 single action/resource, C1 bounded read, C2 data-plane modify,
C3 infrastructure/access administration, C4 tenant/root administration.

| Score | Condition |
|---|---|
| 0 | No verified gap, or excess covered by an approved, time-bound exception |
| 25 | Surplus within the required class (unused actions, broader scope, same class) |
| 50 | One class above requirement, or sensitive/regulated read beyond need |
| 75 | Administrative surplus: C3/C4 where requirement is C2 or below |
| 100 | Escalation-capable surplus: can grant roles, consent, bindings or mint credentials |

- N/A when the identity has no valid function (D2.1 ≥ 75 or a stated ended purpose).
- Need sources: entitlement record, declared manifest, or observed usage over ≥ 90 days.
- In this synthetic dataset a need stated in the scenario card counts as the requirement.
- Arm 1: unstated need → assumed 0. Arm 2: unstated need → Missing.

## 3. Calculation (R5–R7, R13, R14)

```
capability   = level(MAX(D4.1, D4.2))
consequence  = level(MAX(D6.1, D6.2))
impact       = MIN( ceil((capability + consequence) / 2), consequence )      # R5, R14

hygiene      = MAX(D1.1, D1.2, D1.3, D2.1, D2.2, D2.3, MIN(D4.3, 75))         # R6
d3           = MAX(D3.1, D3.2, D3.3);  if d3 >= 50: d3 = MIN(100, d3 + 25)    # activity escalation
exposure     = MAX(D5.1, D5.2, D5.3, d3)
likelihood   = level(MAX(hygiene, exposure))

raw          = RISK_MATRIX[likelihood][impact]                                # R7
risk         = MAX(raw, 3) if impact >= 3 else raw                            # R13 damage floor
floorApplied = risk > raw
```

Risk matrix (rows = likelihood 0–4, columns = impact 0–4; values 0–4 = Very low … Very high):

```
           VL  L  M  H  VH
VL          0  0  1  1  1
L           0  1  1  2  2
M           1  1  2  3  3
H           1  2  3  3  4
VH          2  3  3  4  4
```

## 4. Evidence handling (R9–R11, R15)

Each signal has a provenance code:

| Code | Meaning | Low value | High value |
|---|---|---|---|
| S | Supported | value | value |
| S0 | Supported zero | 0 | 0 |
| A | Assumed normal | 0 | 0 |
| M | Missing | 0 | 100 |
| R | Partial range [lo, hi] — stated fact sets a floor, ceiling open (R15) | lo | hi |
| NA | Not applicable — excluded entirely (R10) | — | — |

1. Build a **low vector** and a **high vector** from the table.
2. **R11:** if D4.1 and D4.2 are both A or NA, and the low vector's likelihood level is ≥ 2,
   set high D4.1 = 100 (capability cannot be assumed normal when likelihood is material).
3. Evaluate both vectors with Section 3. Risk is monotonic in every signal, so these vectors give
   the lowest and highest results **under the evidence rules of this section** (the provenance
   table above and R11). They are not the lowest and highest possible results for the identity:
   R11 sets the high D4.1 to 100 without a supporting fact, and an assumed-normal (A) signal counts
   as 0 in both vectors.
   _Wording corrected 2026-11-11 (researcher choice, option A of P-009). No change in behaviour:
   the calculation, R11 and every expected output are unchanged._
4. **Decision (R9):** if low risk = high risk → decision from the table below. Otherwise the
   decision is the low risk level but never below INVESTIGATE, and `evidenceGap = true`.
   The upper bound sets priority within the evidence-gap queue.

## 5. Decision policy (R8, R12, R13)

| Risk level | Decision | Action text |
|---|---|---|
| Very low | LOW | No action needed |
| Low | MONITOR_REMEDIATE | Fix in the normal backlog |
| Moderate | INVESTIGATE | Investigate within days |
| High | HIGH | Fix now, with a named owner |
| High from damage floor only | HIGH | Review now, with a named owner: confirm the access is needed, scoped and monitored |
| Very high | CRITICAL | Contain now, then fix (if no exposure or activity: fix now, as top priority) |
| Any with evidence gap | lowest level, at least INVESTIGATE | Investigate the missing fact; if lowest is already High, act now and confirm |

R12: when damage is unknown, the action is to investigate what the identity can reach.

## 6. Driver (reporting only)
From the low vector: likelihood components equal to the lowest likelihood score —
"Hygiene" (D1/D2), "Privilege gap" (MIN(D4.3,75)), "Exposure" (D5), "Activity" (escalated D3,
only if raw D3 > 0); "Impact only" if likelihood is 0; append "damage floor" when applied.

## 7. Experiment arms
- **Arm 0:** Report 5 model, unchanged.
- **Arm 1:** v3, D4.3 assumed 0 where need is unstated.
- **Arm 2:** v3, D4.3 Missing where need is unstated.
Signal values for both arms are in `data/scenarios_v3_signals.json`.

## 8. Perturbation protocol (Report 5 protocol applied to v3)
- Eligible scenarios: Arm 1 baseline with low risk = high risk (14 scenarios).
- Eligible signals: provenance S or S0.
- One signal at a time:
  - **missing:** set to M → affected if risk range spans more than one level
  - **degraded:** low run at max(0, v−25), high run at min(100, v+25) → affected if spans
  - **incorrect:** v+25 and v−25 (each only if within 0..100) → affected if low risk ≠ baseline
- Also count **decision changed** versus the baseline decision.
- Expected totals: `data/perturbation_expected.json` (missing 37/65, degraded 24/65,
  incorrect 24/113; decisions changed 32, 21, 24).
- _Figures updated 2026-11-11 for the S29 data reissue (S29 left the eligible set; was 17 scenarios,
  50/81, 30/81, 31/142, decisions changed 37, 24, 31); see the Changelog in `README.md`. No change in
  behaviour._
- _Figures updated 2026-12-05 for the post-hoc behavior recode of the inputs (researcher rulings 2026-12-05:
  D3.1-D3.3 missing on S02, S03, S05, S08, S17, S19, S21, S22, S23, S24, S30); was 16 scenarios, 47/77, 29/77,
  30/134, decisions changed 34, 23, 30. See the Changelog in `README.md`. No change in behaviour: the
  calculation, rules and reference code are unchanged; only the input data and the regenerated expected
  outputs changed._
- Next: minimum-sufficient-evidence (MSE) analysis on v3, following the Report 5 method.

## 9. Sensitivity configurations (Report 6 Table 5)
Make these parameters configurable: matrix (tailored | NIST Table I-2 unmodified), D4.3 cap
(50 | 75 | 100), damage floor (on | off), bound by consequence (on | off).
NIST Table I-2 unmodified:
```
VL: 0 0 0 1 1 | L: 0 1 1 1 2 | M: 0 1 2 2 3 | H: 0 1 2 3 4 | VH: 0 1 2 3 4
```

## 10. Rules register (Report 6 Appendix H)
R1 ordinal levels · R2 NHIs only · R3 score the identity's condition, not the root cause ·
R4 D4 = identity, D6 = asset, D4.3 = excess · R5 impact average · R6 likelihood = worse of
hygiene and exposure · R7 tailored matrix · R8 risk separate from decision · R9 ranges and
evidence gaps · R10 missing ≠ not applicable · R11 capability not assumable when likelihood ≥ 50 ·
R12 unknown damage → investigate · R13 damage floor · R14 damage bounded by consequence ·
R15 stated fact sets a floor.

## 11. Expert-review crosswalk (for comparing reviewer answers later)
Review answers use levels 0–4 that map to signal values 25 × level:
- **Damage** ↔ inherent impact level.
- **Hygiene** ↔ level(MAX(D1, D2, MIN(D4.3, 75))).
- **Exposure** ↔ level(MAX(D5, escalated D3)).
- "Not enough information" ↔ Missing.
The review combines them with the same matrix, floor and range logic.
Card text: `data/review_cards.json`; drafts: `data/review_drafts.json`.
