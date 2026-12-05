# NHI risk model v3: experiment report

Configuration: `matrix=tailored cap=75 floor=on bound=on`. Scenarios: 30. Steps 2–4 use the 11 Arm 1 scenarios whose baseline risk is a single level (no evidence gap).

## Step 1: Baseline scoring and validation

Every scenario is scored from its signals in both arms and compared with the established decisions in `expected_outputs.json` (likelihood, impact, risk range, decision, evidence gap, damage floor, driver).

**Result: 60 of 60 scenario-arm results match exactly.**

- Arm 1 (unstated D4.3 need assumed 0): decisions LOW 0, MONITOR_REMEDIATE 2, INVESTIGATE 12, HIGH 12, CRITICAL 4; evidence gaps 19
- Arm 2 (unstated D4.3 need Missing): decisions LOW 0, MONITOR_REMEDIATE 1, INVESTIGATE 13, HIGH 12, CRITICAL 4; evidence gaps 20

| Scenario | Title | Arm 1 risk | Arm 1 decision | Arm 2 risk | Arm 2 decision | Match |
|---|---|---|---|---|---|---|
| S01 | Standard Managed Identity Baseline | Low | MONITOR_REMEDIATE | Low–Moderate | INVESTIGATE (gap) | ✓ |
| S02 | Long-Lived Infrastructure Secrets | Low–Very high | INVESTIGATE (gap) | Low–Very high | INVESTIGATE (gap) | ✓ |
| S03 | Asymmetric Private Key in Internal Source Control | High–Very high | HIGH (gap) | High–Very high | HIGH (gap) | ✓ |
| S04 | Cross-Pipeline Shared Legacy Credential | Moderate–Very high | INVESTIGATE (gap) | Moderate–Very high | INVESTIGATE (gap) | ✓ |
| S05 | Exposed Secret in Container Image Layer | High–Very high | HIGH (gap) | High–Very high | HIGH (gap) | ✓ |
| S06 | Orphaned Managed Identity Post-Decommissioning | High | HIGH | High | HIGH | ✓ |
| S07 | Silent Automation Failure with Stale Credential | Low–Very high | INVESTIGATE (gap) | Low–Very high | INVESTIGATE (gap) | ✓ |
| S08 | Retained Access Following Vendor Contract Termination | Moderate–Very high | INVESTIGATE (gap) | Moderate–Very high | INVESTIGATE (gap) | ✓ |
| S09 | Certificate Renewal Failure | Low–High | INVESTIGATE (gap) | Low–High | INVESTIGATE (gap) | ✓ |
| S10 | Dormant Dev Identity with Retained Production Rights | High | HIGH | High | HIGH | ✓ |
| S11 | Volumetric Token Request Anomaly | Low–Very high | INVESTIGATE (gap) | Low–Very high | INVESTIGATE (gap) | ✓ |
| S12 | Autonomous AI-Agent API Execution & Tool-Authority Deviation | High | HIGH | High | HIGH | ✓ |
| S13 | Non-Linear Key Vault Secret Harvesting Anomaly | High | HIGH | High | HIGH | ✓ |
| S14 | Erroneous Bulk Object Storage Deletion | Very high | CRITICAL | Very high | CRITICAL | ✓ |
| S15 | Outbound Machine Credential Egress Transmission | Very low–Very high | INVESTIGATE (gap) | Very low–Very high | INVESTIGATE (gap) | ✓ |
| S16 | Subscription-Wide Over-Scoped Administrative Entitlement | High–Very high | HIGH (gap) | High–Very high | HIGH (gap) | ✓ |
| S17 | Excessive Tenant-Wide Graph API Permission Scopes | Very high | CRITICAL | Very high | CRITICAL | ✓ |
| S18 | Privileged Domain Admin Execution Context inside Shared Build Runners | Very high | CRITICAL | Very high | CRITICAL | ✓ |
| S19 | Excessive Cross-Account Cloud Trust Configuration | Moderate–Very high | INVESTIGATE (gap) | Moderate–Very high | INVESTIGATE (gap) | ✓ |
| S20 | Over-Privileged Cluster-Wide Orchestrator Agent Entitlement | Low–Very high | INVESTIGATE (gap) | Low–Very high | INVESTIGATE (gap) | ✓ |
| S21 | Public Internet Retrieval Pathway of Usable Database Credentials | High–Very high | HIGH (gap) | High–Very high | HIGH (gap) | ✓ |
| S22 | Active Authentication Material Ingestion into Operations Logs | Low–Very high | INVESTIGATE (gap) | Low–Very high | INVESTIGATE (gap) | ✓ |
| S23 | Untrusted Code Access Route to Pipeline Deployment Secrets | Low–Very high | INVESTIGATE (gap) | Low–Very high | INVESTIGATE (gap) | ✓ |
| S24 | Validated Host Metadata Token Extraction via App SSRF | Moderate–High | INVESTIGATE (gap) | Moderate–High | INVESTIGATE (gap) | ✓ |
| S25 | Identity Control-Plane Privilege Escalation Loop | High–Very high | HIGH (gap) | High–Very high | HIGH (gap) | ✓ |
| S26 | Cross-Lifecycle Environment Lateral Database Traversal | High | HIGH | High | HIGH | ✓ |
| S27 | Backup Lifecycle Purge Capability over Ransomware-Protected Copies | High–Very high | HIGH (gap) | High–Very high | HIGH (gap) | ✓ |
| S28 | Reporting Identity Unmasked Payment Data Access Violation | High–Very high | HIGH (gap) | High–Very high | HIGH (gap) | ✓ |
| S29 | Cryptographic Key Material Extraction Overreach | Low | MONITOR_REMEDIATE | Low | MONITOR_REMEDIATE | ✓ |
| S30 | Authoritative DNS Routing Manipulation Control | Very high | CRITICAL | Very high | CRITICAL | ✓ |

_A risk range such as "Low–High" means missing evidence leaves more than one level possible; the decision is then flagged as an evidence gap._

## Step 2: Leave one dimension out

All evidenced signals (S/S0) in one dimension are made Missing at a time; assumed values stay as they are. "Range opened" means the risk can now be more than one level.

| Dimension | Name | Tests | Range opened | Decision changed | Risk could fall | Risk could rise |
|---|---|---|---|---|---|---|
| D1 | Credential security | 3 | 2 of 3 (67%) | 1 of 3 (33%) | 0 | 2 |
| D2 | Lifecycle | 3 | 3 of 3 (100%) | 3 of 3 (100%) | 2 | 1 |
| D3 | Behavior | 2 | 2 of 2 (100%) | 2 of 2 (100%) | 2 | 1 |
| D4 | Capability and privilege gap | 10 | 7 of 10 (70%) | 7 of 10 (70%) | 7 | 1 |
| D5 | Exposure | 2 | 2 of 2 (100%) | 2 of 2 (100%) | 2 | 1 |
| D6 | Consequence | 11 | 11 of 11 (100%) | 11 of 11 (100%) | 11 | 6 |

Decision after removing each dimension (`=` unchanged, **bold** changed, `—` no evidence in that dimension to remove):

| Scenario | Baseline | D1 | D2 | D3 | D4 | D5 | D6 |
|---|---|---|---|---|---|---|---|
| S01 | MONITOR_REMEDIATE | **INVESTIGATE** | **INVESTIGATE** | — | = | **INVESTIGATE** | **INVESTIGATE** |
| S06 | HIGH | = | **INVESTIGATE** | — | = | — | **INVESTIGATE** |
| S10 | HIGH | — | **INVESTIGATE** | — | = | — | **INVESTIGATE** |
| S12 | HIGH | — | — | **INVESTIGATE** | **INVESTIGATE** | — | **INVESTIGATE** |
| S13 | HIGH | = | — | **INVESTIGATE** | — | — | **INVESTIGATE** |
| S14 | CRITICAL | — | — | — | **INVESTIGATE** | — | **INVESTIGATE** |
| S17 | CRITICAL | — | — | — | **INVESTIGATE** | — | **INVESTIGATE** |
| S18 | CRITICAL | — | — | — | **HIGH** | **HIGH** | **INVESTIGATE** |
| S26 | HIGH | — | — | — | **INVESTIGATE** | — | **INVESTIGATE** |
| S29 | MONITOR_REMEDIATE | — | — | — | **INVESTIGATE** | — | **INVESTIGATE** |
| S30 | CRITICAL | — | — | — | **INVESTIGATE** | — | **INVESTIGATE** |

## Step 3: One-signal perturbation

Each evidenced signal is perturbed alone: **missing** (unknown 0–100), **degraded** (±25 uncertainty) and **incorrect** (value wrong by 25 in either direction, undetected).

| Condition | Tests | Result affected | Decision changed | Risk could fall | Risk could rise |
|---|---|---|---|---|---|
| missing | 53 | 37 of 53 (70%) | 27 of 53 (51%) | 20 | 20 |
| degraded | 53 | 23 of 53 (43%) | 18 of 53 (34%) | 17 | 6 |
| incorrect | 93 | 20 of 93 (22%) | 20 of 93 (22%) | 17 | 3 |

_Affected: for missing and degraded, the risk range spans more than one level; for incorrect, the risk differs from the baseline._

Decision changes by signal (changed / tests):

| Signal | Name | Missing | Degraded | Incorrect |
|---|---|---|---|---|
| D1.1 | Mechanism strength | 1 / 3 | 0 / 3 | 0 / 3 |
| D1.3 | Sharing and reuse | 1 / 1 | 0 / 1 | 0 / 1 |
| D2.1 | Workload association | 2 / 3 | 0 / 3 | 0 / 4 |
| D2.2 | Ownership | 0 / 1 | 0 / 1 | 0 / 2 |
| D2.3 | Dormancy | 1 / 1 | 0 / 1 | 0 / 1 |
| D3.1 | Volume and rate | 0 / 1 | 0 / 1 | 0 / 2 |
| D3.2 | Sequence and tool-use deviation | 1 / 2 | 1 / 2 | 1 / 4 |
| D4.1 | Permission depth | 4 / 9 | 4 / 9 | 4 / 18 |
| D4.2 | Boundary crossing | 1 / 3 | 1 / 3 | 1 / 6 |
| D4.3 | Least-privilege gap | 4 / 5 | 3 / 5 | 3 / 9 |
| D5.1 | Network exposure | 1 / 1 | 1 / 1 | 1 / 2 |
| D5.2 | Credential leakage | 1 / 1 | 1 / 1 | 1 / 2 |
| D6.1 | Target criticality | 6 / 11 | 5 / 11 | 7 / 19 |
| D6.2 | Asset consequence | 4 / 11 | 2 / 11 | 2 / 20 |

## Step 4: Minimum sufficient evidence (MSE)

The MSE is the smallest set of signals that must be known for the result to hold. With any less, the decision can change. Everything not kept is treated as Missing.

- **Priority floor:** the lowest possible risk is still at least the baseline level.
- **Exact category:** the risk is exactly the baseline level, with no evidence gap.
- **Evidence only:** only verified signals can be kept; assumed values become unknown. **Assumption inclusive:** assumed values can be kept too.

| Definition | Achievable | Average size | Median | Range |
|---|---|---|---|---|
| Priority floor, evidence only | 11 of 11 | 2.45 | 2.0 | 2–3 |
| Priority floor, assumption inclusive | 11 of 11 | 2.45 | 2.0 | 2–3 |
| Exact category, evidence only | 7 of 11 | 3.14 | 3.0 | 3–4 |
| Exact category, assumption inclusive | 11 of 11 | 7.36 | 3.0 | 3–15 |

Minimum set size per scenario (`n/a` = not achievable with the allowed inputs):

| Scenario | Baseline risk | Decision | Priority, evidence | Priority, incl. assumptions | Exact, evidence | Exact, incl. assumptions |
|---|---|---|---|---|---|---|
| S01 | Low | MONITOR_REMEDIATE | 2 of 7 | 2 of 17 | n/a | 15 of 17 |
| S06 | High | HIGH | 2 of 6 | 2 of 16 | 3 of 6 | 3 of 16 |
| S10 | High | HIGH | 2 of 6 | 2 of 16 | 3 of 6 | 3 of 16 |
| S12 | High | HIGH | 3 of 5 | 3 of 16 | 4 of 5 | 4 of 16 |
| S13 | High | HIGH | 2 of 7 | 2 of 17 | n/a | 14 of 17 |
| S14 | Very high | CRITICAL | 3 of 4 | 3 of 16 | 3 of 4 | 3 of 16 |
| S17 | Very high | CRITICAL | 3 of 4 | 3 of 12 | 3 of 4 | 3 of 12 |
| S18 | Very high | CRITICAL | 3 of 5 | 3 of 17 | 3 of 5 | 3 of 17 |
| S26 | High | HIGH | 2 of 3 | 2 of 16 | n/a | 15 of 16 |
| S29 | Low | MONITOR_REMEDIATE | 2 of 4 | 2 of 17 | n/a | 15 of 17 |
| S30 | Very high | CRITICAL | 3 of 4 | 3 of 13 | 3 of 4 | 3 of 13 |

### MSE factors per scenario

Which signals must be known to keep the decision. Alternatives are separated by "or"; **essential** signals appear in every alternative.

| Scenario | Baseline | Priority floor, evidence only | Exact category, incl. assumptions |
|---|---|---|---|
| S01 | Low / MONITOR_REMEDIATE | {**D5.1**, **D6.1**} | {all except D4.1, D4.2} |
| S06 | High / HIGH | {**D2.1**, D6.1} or {**D2.1**, D6.2} | {**D2.1**, **D6.1**, **D6.2**} |
| S10 | High / HIGH | {**D2.3**, D6.1} or {**D2.3**, D6.2} | {**D2.3**, **D6.1**, **D6.2**} |
| S12 | High / HIGH | {**D3.2**, **D4.1**, **D6.1**} | {**D3.2**, **D4.1**, **D6.1**, **D6.2**} |
| S13 | High / HIGH | {D3.1, **D6.1**} or {D3.2, **D6.1**} | {all except D4.1, D4.2, D4.3} |
| S14 | Very high / CRITICAL | {**D4.1**, **D4.3**, **D6.2**} | {**D4.1**, **D4.3**, **D6.2**} |
| S17 | Very high / CRITICAL | {**D4.1**, **D4.3**, **D6.1**} | {**D4.1**, **D4.3**, **D6.1**} |
| S18 | Very high / CRITICAL | {D4.1, **D5.2**, **D6.1**} or {D4.2, **D5.2**, **D6.1**} | {D4.1, **D5.2**, **D6.1**} or {D4.2, **D5.2**, **D6.1**} |
| S26 | High / HIGH | {**D4.2**, **D6.2**} | {all except D6.1} or {all except D4.3} |
| S29 | Low / MONITOR_REMEDIATE | {D4.1, D6.1} or {D4.3, D6.1} or {D4.3, D6.2} | {all except D4.1, D4.2} |
| S30 | Very high / CRITICAL | {**D4.1**, **D4.3**, **D6.1**} | {**D4.1**, **D4.3**, **D6.1**} |

### Action text

Every exact-category minimum set keeps the baseline action text.

## Factor influence

How much each factor drives the decision, combining steps 2–4. Signals are ranked by how many single-signal perturbations changed the decision, then by how many scenarios need them in the MSE.

| Rank | Signal | Name | Evidenced in | Decision changes (missing / degraded / incorrect) | Total | Essential to MSE: priority, evidence | Essential to MSE: exact, incl. assumptions |
|---|---|---|---|---|---|---|---|
| 1 | D6.1 | Target criticality | 11 scenarios | 6 / 5 / 7 | 18 of 41 | 6 | 9 |
| 2 | D4.1 | Permission depth | 9 scenarios | 4 / 4 / 4 | 12 of 36 | 4 | 4 |
| 3 | D4.3 | Least-privilege gap | 5 scenarios | 4 / 3 / 3 | 10 of 19 | 3 | 5 |
| 4 | D6.2 | Asset consequence | 11 scenarios | 4 / 2 / 2 | 8 of 42 | 2 | 8 |
| 5 | D3.2 | Sequence and tool-use deviation | 2 scenarios | 1 / 1 / 1 | 3 of 8 | 1 | 5 |
| 6 | D5.2 | Credential leakage | 1 scenario | 1 / 1 / 1 | 3 of 4 | 1 | 5 |
| 7 | D5.1 | Network exposure | 1 scenario | 1 / 1 / 1 | 3 of 4 | 1 | 4 |
| 8 | D4.2 | Boundary crossing | 3 scenarios | 1 / 1 / 1 | 3 of 12 | 1 | 1 |
| 9 | D2.1 | Workload association | 3 scenarios | 2 / 0 / 0 | 2 of 10 | 1 | 5 |
| 10 | D2.3 | Dormancy | 1 scenario | 1 / 0 / 0 | 1 of 3 | 1 | 5 |
| 11 | D1.1 | Mechanism strength | 3 scenarios | 1 / 0 / 0 | 1 of 9 | 0 | 4 |
| 12 | D1.3 | Sharing and reuse | 1 scenario | 1 / 0 / 0 | 1 of 3 | 0 | 4 |
| 13 | D1.2 | Credential validity and renewal | 0 scenarios | — | — | 0 | 4 |
| 14 | D2.2 | Ownership | 1 scenario | 0 / 0 / 0 | 0 of 4 | 0 | 4 |
| 15 | D3.1 | Volume and rate | 1 scenario | 0 / 0 / 0 | 0 of 4 | 0 | 4 |
| 16 | D3.3 | Network location | 0 scenarios | — | — | 0 | 4 |
| 17 | D5.3 | Federation and trust | 0 scenarios | — | — | 0 | 4 |

_Essential = the signal is in every minimum set for that scenario. In the assumption-inclusive column a signal also counts when it is an assumed value: the exact result then depends on that assumption holding, even though no evidence was collected for it._

| Rank | Dimension | Name | Decision changed when removed (step 2) | Signal-level decision changes (step 3) | Scenarios needing it in MSE: priority, evidence | Scenarios needing it in MSE: exact, incl. assumptions |
|---|---|---|---|---|---|---|
| 1 | D6 | Consequence | 11 of 11 | 26 of 83 | 8 | 11 |
| 2 | D4 | Capability and privilege gap | 7 of 10 | 25 of 67 | 5 | 7 |
| 3 | D2 | Lifecycle | 3 of 3 | 3 of 17 | 2 | 6 |
| 4 | D5 | Exposure | 2 of 2 | 6 of 8 | 2 | 5 |
| 5 | D3 | Behavior | 2 of 2 | 3 of 12 | 1 | 5 |
| 6 | D1 | Credential security | 1 of 3 | 2 of 12 | 0 | 4 |

## Method notes

- Model and rules: `docs/nhi-v3-reference/SPEC_v3.md`. Step 3 reproduces `perturbation_expected.json`.
- The MSE method follows Report 5 (`Nhi5ExperimentRunner.findMse`): signals not kept become Missing, NA stays NA, sizes are searched upwards and every passing set at the minimum size is recorded.
- The priority floor tests the risk level, not the decision. A decision with an evidence gap is never below INVESTIGATE, so a decision test would pass with no evidence for baselines at or below Moderate.
- Rule R11 means keeping more evidence can occasionally open a gap, so a superset of a passing set is not guaranteed to pass. The search is exhaustive at each size, so the minimum is exact.
- Full detail: `v3_step1_validation.csv`, `v3_step2_*.csv`, `v3_perturbation_*.csv`, `v3_mse_*.csv`, `v3_influence_*.csv`.
