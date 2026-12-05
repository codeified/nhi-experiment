# NHI risk model v3: experiment report

Configuration: `matrix=tailored cap=75 floor=on bound=on`. Scenarios: 30. Steps 2–4 use the 16 Arm 1 scenarios whose baseline risk is a single level (no evidence gap).

## Step 1: Baseline scoring and validation

Every scenario is scored from its signals in both arms and compared with the established decisions in `expected_outputs.json` (likelihood, impact, risk range, decision, evidence gap, damage floor, driver).

**Result: 58 of 60 scenario-arm results match. See mismatches below.**

- Arm 1 (unstated D4.3 need assumed 0): decisions LOW 0, MONITOR_REMEDIATE 1, INVESTIGATE 13, HIGH 12, CRITICAL 4; evidence gaps 14
- Arm 2 (unstated D4.3 need Missing): decisions LOW 0, MONITOR_REMEDIATE 0, INVESTIGATE 14, HIGH 12, CRITICAL 4; evidence gaps 16

| Scenario | Title | Arm 1 risk | Arm 1 decision | Arm 2 risk | Arm 2 decision | Match |
|---|---|---|---|---|---|---|
| S01 | Standard Managed Identity Baseline | Low | MONITOR_REMEDIATE | Low–Moderate | INVESTIGATE (gap) | ✓ |
| S02 | Long-Lived Infrastructure Secrets | Low–Very high | INVESTIGATE (gap) | Low–Very high | INVESTIGATE (gap) | ✓ |
| S03 | Asymmetric Private Key in Internal Source Control | High | HIGH | High | HIGH | ✓ |
| S04 | Cross-Pipeline Shared Legacy Credential | Moderate–Very high | INVESTIGATE (gap) | Moderate–Very high | INVESTIGATE (gap) | ✓ |
| S05 | Exposed Secret in Container Image Layer | High–Very high | HIGH (gap) | High–Very high | HIGH (gap) | ✓ |
| S06 | Orphaned Managed Identity Post-Decommissioning | High | HIGH | High | HIGH | ✓ |
| S07 | Silent Automation Failure with Stale Credential | Low–Very high | INVESTIGATE (gap) | Low–Very high | INVESTIGATE (gap) | ✓ |
| S08 | Retained Access Following Vendor Contract Termination | Moderate–Very high | INVESTIGATE (gap) | Moderate–Very high | INVESTIGATE (gap) | ✓ |
| S09 | Certificate Renewal Failure | Low–Moderate | INVESTIGATE (gap) | Low–High | INVESTIGATE (gap) | ✓ |
| S10 | Dormant Dev Identity with Retained Production Rights | High | HIGH | High | HIGH | ✓ |
| S11 | Volumetric Token Request Anomaly | Low–High | INVESTIGATE (gap) | Low–High | INVESTIGATE (gap) | ✓ |
| S12 | Autonomous AI-Agent API Execution & Tool-Authority Deviation | High | HIGH | High | HIGH | ✓ |
| S13 | Non-Linear Key Vault Secret Harvesting Anomaly | High | HIGH | High | HIGH | ✓ |
| S14 | Erroneous Bulk Object Storage Deletion | Very high | CRITICAL | Very high | CRITICAL | ✓ |
| S15 | Outbound Machine Credential Egress Transmission | Very low–High | INVESTIGATE (gap) | Very low–Very high | INVESTIGATE (gap) | ✓ |
| S16 | Subscription-Wide Over-Scoped Administrative Entitlement | High | HIGH | High | HIGH | ✓ |
| S17 | Excessive Tenant-Wide Graph API Permission Scopes | Very high | CRITICAL | Very high | CRITICAL | ✓ |
| S18 | Privileged Domain Admin Execution Context inside Shared Build Runners | Very high | CRITICAL | Very high | CRITICAL | ✓ |
| S19 | Excessive Cross-Account Cloud Trust Configuration | Moderate–Very high | INVESTIGATE (gap) | Moderate–Very high | INVESTIGATE (gap) | ✓ |
| S20 | Over-Privileged Cluster-Wide Orchestrator Agent Entitlement | Low–Very high | INVESTIGATE (gap) | Low–Very high | INVESTIGATE (gap) | ✓ |
| S21 | Public Internet Retrieval Pathway of Usable Database Credentials | High–Very high | HIGH (gap) | High–Very high | HIGH (gap) | ✓ |
| S22 | Active Authentication Material Ingestion into Operations Logs | Low–High | INVESTIGATE (gap) | Low–Very high | INVESTIGATE (gap) | ✓ |
| S23 | Untrusted Code Access Route to Pipeline Deployment Secrets | Low–Very high | INVESTIGATE (gap) | Low–Very high | INVESTIGATE (gap) | ✓ |
| S24 | Validated Host Metadata Token Extraction via App SSRF | Moderate | INVESTIGATE | Moderate | INVESTIGATE | ✓ |
| S25 | Identity Control-Plane Privilege Escalation Loop | High | HIGH | High | HIGH | ✓ |
| S26 | Cross-Lifecycle Environment Lateral Database Traversal | High | HIGH | High | HIGH | ✓ |
| S27 | Backup Lifecycle Purge Capability over Ransomware-Protected Copies | High | HIGH | High–Very high | HIGH (gap) | ✓ |
| S28 | Reporting Identity Unmasked Payment Data Access Violation | High | HIGH | High | HIGH | ✓ |
| S29 | Cryptographic Key Material Extraction Overreach | Low–High | INVESTIGATE (gap) | Low–High | INVESTIGATE (gap) | ✗ likelihood, risk, decision, evidence_gap |
| S30 | Authoritative DNS Routing Manipulation Control | Very high | CRITICAL | Very high | CRITICAL | ✓ |

_A risk range such as "Low–High" means missing evidence leaves more than one level possible; the decision is then flagged as an evidence gap._

## Step 2: Leave one dimension out

All evidenced signals (S/S0) in one dimension are made Missing at a time; assumed values stay as they are. "Range opened" means the risk can now be more than one level.

| Dimension | Name | Tests | Range opened | Decision changed | Risk could fall | Risk could rise |
|---|---|---|---|---|---|---|
| D1 | Credential security | 5 | 3 of 5 (60%) | 1 of 5 (20%) | 0 | 3 |
| D2 | Lifecycle | 3 | 3 of 3 (100%) | 3 of 3 (100%) | 2 | 1 |
| D3 | Behavior | 2 | 2 of 2 (100%) | 2 of 2 (100%) | 2 | 0 |
| D4 | Capability and privilege gap | 16 | 11 of 16 (69%) | 11 of 16 (69%) | 11 | 0 |
| D5 | Exposure | 4 | 4 of 4 (100%) | 2 of 4 (50%) | 3 | 3 |
| D6 | Consequence | 16 | 16 of 16 (100%) | 15 of 16 (94%) | 16 | 5 |

Decision after removing each dimension (`=` unchanged, **bold** changed, `—` no evidence in that dimension to remove):

| Scenario | Baseline | D1 | D2 | D3 | D4 | D5 | D6 |
|---|---|---|---|---|---|---|---|
| S01 | MONITOR_REMEDIATE | **INVESTIGATE** | **INVESTIGATE** | — | = | **INVESTIGATE** | **INVESTIGATE** |
| S03 | HIGH | = | — | — | **INVESTIGATE** | = | **INVESTIGATE** |
| S06 | HIGH | = | **INVESTIGATE** | — | = | — | **INVESTIGATE** |
| S10 | HIGH | — | **INVESTIGATE** | — | = | — | **INVESTIGATE** |
| S12 | HIGH | — | — | **INVESTIGATE** | **INVESTIGATE** | — | **INVESTIGATE** |
| S13 | HIGH | = | — | **INVESTIGATE** | = | — | **INVESTIGATE** |
| S14 | CRITICAL | — | — | — | **INVESTIGATE** | — | **INVESTIGATE** |
| S16 | HIGH | — | — | — | **INVESTIGATE** | — | **INVESTIGATE** |
| S17 | CRITICAL | — | — | — | **INVESTIGATE** | — | **INVESTIGATE** |
| S18 | CRITICAL | — | — | — | **HIGH** | **HIGH** | **INVESTIGATE** |
| S24 | INVESTIGATE | = | — | — | = | = | = |
| S25 | HIGH | — | — | — | **INVESTIGATE** | — | **INVESTIGATE** |
| S26 | HIGH | — | — | — | **INVESTIGATE** | — | **INVESTIGATE** |
| S27 | HIGH | — | — | — | **INVESTIGATE** | — | **INVESTIGATE** |
| S28 | HIGH | — | — | — | **INVESTIGATE** | — | **INVESTIGATE** |
| S30 | CRITICAL | — | — | — | **INVESTIGATE** | — | **INVESTIGATE** |

## Step 3: One-signal perturbation

Each evidenced signal is perturbed alone: **missing** (unknown 0–100), **degraded** (±25 uncertainty) and **incorrect** (value wrong by 25 in either direction, undetected).

| Condition | Tests | Result affected | Decision changed | Risk could fall | Risk could rise |
|---|---|---|---|---|---|
| missing | 77 | 47 of 77 (61%) | 34 of 77 (44%) | 30 | 21 |
| degraded | 77 | 29 of 77 (38%) | 23 of 77 (30%) | 24 | 6 |
| incorrect | 134 | 30 of 134 (22%) | 30 of 134 (22%) | 24 | 6 |

_Affected: for missing and degraded, the risk range spans more than one level; for incorrect, the risk differs from the baseline._

Decision changes by signal (changed / tests):

| Signal | Name | Missing | Degraded | Incorrect |
|---|---|---|---|---|
| D1.1 | Mechanism strength | 1 / 5 | 0 / 5 | 0 / 6 |
| D1.2 | Credential validity and renewal | 0 / 1 | 0 / 1 | 0 / 1 |
| D1.3 | Sharing and reuse | 1 / 1 | 0 / 1 | 0 / 1 |
| D2.1 | Workload association | 2 / 3 | 0 / 3 | 0 / 4 |
| D2.3 | Dormancy | 1 / 1 | 0 / 1 | 0 / 1 |
| D3.1 | Volume and rate | 0 / 1 | 0 / 1 | 0 / 2 |
| D3.2 | Sequence and tool-use deviation | 1 / 2 | 1 / 2 | 1 / 4 |
| D4.1 | Permission depth | 8 / 15 | 6 / 15 | 6 / 30 |
| D4.2 | Boundary crossing | 1 / 5 | 1 / 5 | 1 / 8 |
| D4.3 | Least-privilege gap | 3 / 7 | 2 / 7 | 2 / 12 |
| D5.1 | Network exposure | 1 / 2 | 1 / 2 | 2 / 4 |
| D5.2 | Credential leakage | 1 / 3 | 1 / 3 | 2 / 6 |
| D5.3 | Federation and trust | 1 / 1 | 0 / 1 | 0 / 1 |
| D6.1 | Target criticality | 9 / 16 | 8 / 16 | 11 / 28 |
| D6.2 | Asset consequence | 4 / 14 | 3 / 14 | 5 / 26 |

## Step 4: Minimum sufficient evidence (MSE)

The MSE is the smallest set of signals that must be known for the result to hold. With any less, the decision can change. Everything not kept is treated as Missing.

- **Priority floor:** the lowest possible risk is still at least the baseline level.
- **Exact category:** the risk is exactly the baseline level, with no evidence gap.
- **Evidence only:** only verified signals can be kept; assumed values become unknown. **Assumption inclusive:** assumed values can be kept too.

| Definition | Achievable | Average size | Median | Range |
|---|---|---|---|---|
| Priority floor, evidence only | 16 of 16 | 2.31 | 2.0 | 2–3 |
| Priority floor, assumption inclusive | 16 of 16 | 2.31 | 2.0 | 2–3 |
| Exact category, evidence only | 7 of 16 | 3.14 | 3.0 | 3–4 |
| Exact category, assumption inclusive | 16 of 16 | 9.13 | 9.5 | 3–15 |

Minimum set size per scenario (`n/a` = not achievable with the allowed inputs):

| Scenario | Baseline risk | Decision | Priority, evidence | Priority, incl. assumptions | Exact, evidence | Exact, incl. assumptions |
|---|---|---|---|---|---|---|
| S01 | Low | MONITOR_REMEDIATE | 2 of 9 | 2 of 17 | n/a | 15 of 17 |
| S03 | High | HIGH | 2 of 5 | 2 of 17 | n/a | 15 of 17 |
| S06 | High | HIGH | 2 of 5 | 2 of 16 | 3 of 5 | 3 of 16 |
| S10 | High | HIGH | 2 of 6 | 2 of 16 | 3 of 6 | 3 of 16 |
| S12 | High | HIGH | 3 of 5 | 3 of 17 | 4 of 5 | 4 of 17 |
| S13 | High | HIGH | 2 of 7 | 2 of 17 | n/a | 5 of 17 |
| S14 | Very high | CRITICAL | 3 of 4 | 3 of 17 | 3 of 4 | 3 of 17 |
| S16 | High | HIGH | 2 of 4 | 2 of 17 | n/a | 15 of 17 |
| S17 | Very high | CRITICAL | 3 of 4 | 3 of 17 | 3 of 4 | 3 of 17 |
| S18 | Very high | CRITICAL | 3 of 5 | 3 of 17 | 3 of 5 | 3 of 17 |
| S24 | Moderate | INVESTIGATE | 2 of 7 | 2 of 17 | n/a | 14 of 17 |
| S25 | High | HIGH | 2 of 3 | 2 of 17 | n/a | 15 of 17 |
| S26 | High | HIGH | 2 of 3 | 2 of 16 | n/a | 15 of 16 |
| S27 | High | HIGH | 2 of 2 | 2 of 16 | n/a | 15 of 16 |
| S28 | High | HIGH | 2 of 4 | 2 of 17 | n/a | 15 of 17 |
| S30 | Very high | CRITICAL | 3 of 4 | 3 of 17 | 3 of 4 | 3 of 17 |

### MSE factors per scenario

Which signals must be known to keep the decision. Alternatives are separated by "or"; **essential** signals appear in every alternative.

| Scenario | Baseline | Priority floor, evidence only | Exact category, incl. assumptions |
|---|---|---|---|
| S01 | Low / MONITOR_REMEDIATE | {**D5.1**, **D6.1**} | {all except D4.1, D4.2} |
| S03 | High / HIGH | {**D4.1**, **D6.1**} | {all except D4.3, D6.2} or {all except D4.2, D6.2} or {all except D4.2, D4.3} |
| S06 | High / HIGH | {**D2.1**, D6.1} or {**D2.1**, D6.2} | {**D2.1**, **D6.1**, **D6.2**} |
| S10 | High / HIGH | {**D2.3**, D6.1} or {**D2.3**, D6.2} | {**D2.3**, **D6.1**, **D6.2**} |
| S12 | High / HIGH | {**D3.2**, **D4.1**, **D6.1**} | {**D3.2**, **D4.1**, **D6.1**, **D6.2**} |
| S13 | High / HIGH | {D3.1, **D6.1**} or {D3.2, **D6.1**} | {D3.1, **D4.1**, **D4.2**, **D6.1**, **D6.2**} or {D3.2, **D4.1**, **D4.2**, **D6.1**, **D6.2**} |
| S14 | Very high / CRITICAL | {**D4.1**, **D4.3**, **D6.2**} | {**D4.1**, **D4.3**, **D6.2**} |
| S16 | High / HIGH | {D4.1, **D6.1**} or {D4.3, **D6.1**} | {all except D4.2, D4.3} or {all except D4.1, D4.2} |
| S17 | Very high / CRITICAL | {**D4.1**, **D4.3**, **D6.1**} | {**D4.1**, **D4.3**, **D6.1**} |
| S18 | Very high / CRITICAL | {D4.1, **D5.2**, **D6.1**} or {D4.2, **D5.2**, **D6.1**} | {D4.1, **D5.2**, **D6.1**} or {D4.2, **D5.2**, **D6.1**} |
| S24 | Moderate / INVESTIGATE | {D5.1, **D6.2**} or {D5.2, **D6.2**} | {all except D4.1, D4.2, D4.3} |
| S25 | High / HIGH | {**D4.1**, **D6.1**} | {all except D4.2, D6.2} or {all except D4.2, D4.3} |
| S26 | High / HIGH | {**D4.2**, **D6.2**} | {all except D6.1} or {all except D4.3} |
| S27 | High / HIGH | {**D4.1**, **D6.1**} | {all except D4.2} |
| S28 | High / HIGH | {**D4.1**, **D6.2**} | {all except D4.3, D6.1} or {all except D4.2, D6.1} or {all except D4.2, D4.3} |
| S30 | Very high / CRITICAL | {**D4.1**, **D4.3**, **D6.1**} | {**D4.1**, **D4.3**, **D6.1**} |

### Action text

The exact-category test uses the risk level only. These exact-category minimum sets keep the level and decision but change the action text (priority-floor sets may leave an evidence gap, so their action text is always the gap text and is not listed):

- S16, Exact category, assumption inclusive, set 1 (all except D4.2, D4.3): same risk level, but action text becomes "Review now, with a named owner: confirm the access is needed, scoped and monitored" instead of "Fix now, with a named owner". The level is reached through the damage floor alone.
- S28, Exact category, assumption inclusive, set 1 (all except D4.3, D6.1): same risk level, but action text becomes "Review now, with a named owner: confirm the access is needed, scoped and monitored" instead of "Fix now, with a named owner". The level is reached through the damage floor alone.
- S28, Exact category, assumption inclusive, set 3 (all except D4.2, D4.3): same risk level, but action text becomes "Review now, with a named owner: confirm the access is needed, scoped and monitored" instead of "Fix now, with a named owner". The level is reached through the damage floor alone.

## Factor influence

How much each factor drives the decision, combining steps 2–4. Signals are ranked by how many single-signal perturbations changed the decision, then by how many scenarios need them in the MSE.

| Rank | Signal | Name | Evidenced in | Decision changes (missing / degraded / incorrect) | Total | Essential to MSE: priority, evidence | Essential to MSE: exact, incl. assumptions |
|---|---|---|---|---|---|---|---|
| 1 | D6.1 | Target criticality | 16 scenarios | 9 / 8 / 11 | 28 of 60 | 10 | 13 |
| 2 | D4.1 | Permission depth | 15 scenarios | 8 / 6 / 6 | 20 of 60 | 8 | 9 |
| 3 | D6.2 | Asset consequence | 14 scenarios | 4 / 3 / 5 | 12 of 54 | 4 | 10 |
| 4 | D4.3 | Least-privilege gap | 7 scenarios | 3 / 2 / 2 | 7 of 26 | 3 | 5 |
| 5 | D5.2 | Credential leakage | 3 scenarios | 1 / 1 / 2 | 4 of 12 | 1 | 9 |
| 6 | D5.1 | Network exposure | 2 scenarios | 1 / 1 / 2 | 4 of 8 | 1 | 8 |
| 7 | D3.2 | Sequence and tool-use deviation | 2 scenarios | 1 / 1 / 1 | 3 of 8 | 1 | 9 |
| 8 | D4.2 | Boundary crossing | 5 scenarios | 1 / 1 / 1 | 3 of 18 | 1 | 2 |
| 9 | D2.1 | Workload association | 3 scenarios | 2 / 0 / 0 | 2 of 10 | 1 | 9 |
| 10 | D2.3 | Dormancy | 1 scenario | 1 / 0 / 0 | 1 of 3 | 1 | 9 |
| 11 | D1.1 | Mechanism strength | 5 scenarios | 1 / 0 / 0 | 1 of 16 | 0 | 8 |
| 12 | D1.3 | Sharing and reuse | 1 scenario | 1 / 0 / 0 | 1 of 3 | 0 | 8 |
| 13 | D5.3 | Federation and trust | 1 scenario | 1 / 0 / 0 | 1 of 3 | 0 | 8 |
| 14 | D1.2 | Credential validity and renewal | 1 scenario | 0 / 0 / 0 | 0 of 3 | 0 | 8 |
| 15 | D2.2 | Ownership | 0 scenarios | — | — | 0 | 8 |
| 16 | D3.1 | Volume and rate | 1 scenario | 0 / 0 / 0 | 0 of 4 | 0 | 8 |
| 17 | D3.3 | Network location | 0 scenarios | — | — | 0 | 8 |

_Essential = the signal is in every minimum set for that scenario. In the assumption-inclusive column a signal also counts when it is an assumed value: the exact result then depends on that assumption holding, even though no evidence was collected for it._

| Rank | Dimension | Name | Decision changed when removed (step 2) | Signal-level decision changes (step 3) | Scenarios needing it in MSE: priority, evidence | Scenarios needing it in MSE: exact, incl. assumptions |
|---|---|---|---|---|---|---|
| 1 | D6 | Consequence | 15 of 16 | 40 of 114 | 14 | 16 |
| 2 | D4 | Capability and privilege gap | 11 of 16 | 30 of 104 | 9 | 11 |
| 3 | D2 | Lifecycle | 3 of 3 | 3 of 13 | 2 | 10 |
| 4 | D5 | Exposure | 2 of 4 | 9 of 23 | 2 | 9 |
| 5 | D3 | Behavior | 2 of 2 | 3 of 12 | 1 | 9 |
| 6 | D1 | Credential security | 1 of 5 | 2 of 22 | 0 | 8 |

## Method notes

- Model and rules: `docs/nhi-v3-reference/SPEC_v3.md`. Step 3 reproduces `perturbation_expected.json`.
- The MSE method follows Report 5 (`Nhi5ExperimentRunner.findMse`): signals not kept become Missing, NA stays NA, sizes are searched upwards and every passing set at the minimum size is recorded.
- The priority floor tests the risk level, not the decision. A decision with an evidence gap is never below INVESTIGATE, so a decision test would pass with no evidence for baselines at or below Moderate.
- Rule R11 means keeping more evidence can occasionally open a gap, so a superset of a passing set is not guaranteed to pass. The search is exhaustive at each size, so the minimum is exact.
- Full detail: `v3_step1_validation.csv`, `v3_step2_*.csv`, `v3_perturbation_*.csv`, `v3_mse_*.csv`, `v3_influence_*.csv`.
