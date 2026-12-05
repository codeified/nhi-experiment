# NHI risk model v3: experiment report

Configuration: `matrix=tailored cap=75 floor=on bound=on`. Scenarios: 30. Steps 2–4 use the 28 Arm 1 scenarios whose baseline risk is a single level (no evidence gap).

## Step 1: Baseline scoring and validation

Every scenario is scored from its signals in both arms and compared with the established decisions in `expected_outputs.json` (likelihood, impact, risk range, decision, evidence gap, damage floor, driver).

**Result: 19 of 60 scenario-arm results match. See mismatches below.**

- Arm 1 (unstated D4.3 need assumed 0): decisions LOW 1, MONITOR_REMEDIATE 8, INVESTIGATE 5, HIGH 12, CRITICAL 4; evidence gaps 2
- Arm 2 (unstated D4.3 need Missing): decisions LOW 1, MONITOR_REMEDIATE 8, INVESTIGATE 5, HIGH 12, CRITICAL 4; evidence gaps 2

| Scenario | Title | Arm 1 risk | Arm 1 decision | Arm 2 risk | Arm 2 decision | Match |
|---|---|---|---|---|---|---|
| S01 | Standard Managed Identity Baseline | Low | MONITOR_REMEDIATE | Low | MONITOR_REMEDIATE | ✗ likelihood, risk, decision, evidence_gap |
| S02 | Long-Lived Infrastructure Secrets | Low | MONITOR_REMEDIATE | Low | MONITOR_REMEDIATE | ✗ likelihood, inherent_impact, risk, decision, evidence_gap |
| S03 | Asymmetric Private Key in Internal Source Control | High | HIGH | High | HIGH | ✗ likelihood, risk, evidence_gap |
| S04 | Cross-Pipeline Shared Legacy Credential | Moderate | INVESTIGATE | Moderate | INVESTIGATE | ✗ inherent_impact, risk, evidence_gap |
| S05 | Exposed Secret in Container Image Layer | High–Very high | HIGH (gap) | High–Very high | HIGH (gap) | ✓ |
| S06 | Orphaned Managed Identity Post-Decommissioning | High | HIGH | High | HIGH | ✓ |
| S07 | Silent Automation Failure with Stale Credential | Low | MONITOR_REMEDIATE | Low | MONITOR_REMEDIATE | ✗ inherent_impact, risk, decision, evidence_gap |
| S08 | Retained Access Following Vendor Contract Termination | Moderate | INVESTIGATE | Moderate | INVESTIGATE | ✗ inherent_impact, risk, evidence_gap |
| S09 | Certificate Renewal Failure | Low–High | INVESTIGATE (gap) | Low–High | INVESTIGATE (gap) | ✗ likelihood, risk |
| S10 | Dormant Dev Identity with Retained Production Rights | High | HIGH | High | HIGH | ✓ |
| S11 | Volumetric Token Request Anomaly | Low | MONITOR_REMEDIATE | Low | MONITOR_REMEDIATE | ✗ inherent_impact, risk, decision, evidence_gap, likelihood |
| S12 | Autonomous AI-Agent API Execution & Tool-Authority Deviation | High | HIGH | High | HIGH | ✓ |
| S13 | Non-Linear Key Vault Secret Harvesting Anomaly | High | HIGH | High | HIGH | ✗ inherent_impact |
| S14 | Erroneous Bulk Object Storage Deletion | Very high | CRITICAL | Very high | CRITICAL | ✓ |
| S15 | Outbound Machine Credential Egress Transmission | Very low | LOW | Very low | LOW | ✗ inherent_impact, risk, decision, evidence_gap, likelihood |
| S16 | Subscription-Wide Over-Scoped Administrative Entitlement | High | HIGH | High | HIGH | ✓ |
| S17 | Excessive Tenant-Wide Graph API Permission Scopes | Very high | CRITICAL | Very high | CRITICAL | ✗ likelihood |
| S18 | Privileged Domain Admin Execution Context inside Shared Build Runners | Very high | CRITICAL | Very high | CRITICAL | ✓ |
| S19 | Excessive Cross-Account Cloud Trust Configuration | Moderate | INVESTIGATE | Moderate | INVESTIGATE | ✗ inherent_impact, risk, evidence_gap |
| S20 | Over-Privileged Cluster-Wide Orchestrator Agent Entitlement | Low | MONITOR_REMEDIATE | Low | MONITOR_REMEDIATE | ✗ inherent_impact, risk, decision, evidence_gap |
| S21 | Public Internet Retrieval Pathway of Usable Database Credentials | High | HIGH | High | HIGH | ✗ inherent_impact, risk, evidence_gap |
| S22 | Active Authentication Material Ingestion into Operations Logs | Low | MONITOR_REMEDIATE | Low | MONITOR_REMEDIATE | ✗ likelihood, inherent_impact, risk, decision, evidence_gap |
| S23 | Untrusted Code Access Route to Pipeline Deployment Secrets | Low | MONITOR_REMEDIATE | Low | MONITOR_REMEDIATE | ✗ inherent_impact, risk, decision, evidence_gap |
| S24 | Validated Host Metadata Token Extraction via App SSRF | Moderate | INVESTIGATE | Moderate | INVESTIGATE | ✗ likelihood, risk, evidence_gap |
| S25 | Identity Control-Plane Privilege Escalation Loop | High | HIGH | High | HIGH | ✗ likelihood |
| S26 | Cross-Lifecycle Environment Lateral Database Traversal | High | HIGH | High | HIGH | ✗ likelihood |
| S27 | Backup Lifecycle Purge Capability over Ransomware-Protected Copies | High | HIGH | High | HIGH | ✗ inherent_impact, likelihood, risk, evidence_gap |
| S28 | Reporting Identity Unmasked Payment Data Access Violation | High | HIGH | High | HIGH | ✓ |
| S29 | Cryptographic Key Material Extraction Overreach | Low | MONITOR_REMEDIATE | Low | MONITOR_REMEDIATE | ✗ likelihood, risk, decision, evidence_gap |
| S30 | Authoritative DNS Routing Manipulation Control | Very high | CRITICAL | Very high | CRITICAL | ✗ likelihood |

_A risk range such as "Low–High" means missing evidence leaves more than one level possible; the decision is then flagged as an evidence gap._

## Step 2: Leave one dimension out

All evidenced signals (S/S0) in one dimension are made Missing at a time; assumed values stay as they are. "Range opened" means the risk can now be more than one level.

| Dimension | Name | Tests | Range opened | Decision changed | Risk could fall | Risk could rise |
|---|---|---|---|---|---|---|
| D1 | Credential security | 12 | 9 of 12 (75%) | 5 of 12 (42%) | 3 | 9 |
| D2 | Lifecycle | 4 | 4 of 4 (100%) | 3 of 4 (75%) | 3 | 1 |
| D3 | Behavior | 3 | 3 of 3 (100%) | 3 of 3 (100%) | 2 | 2 |
| D4 | Capability and privilege gap | 20 | 13 of 20 (65%) | 13 of 20 (65%) | 13 | 1 |
| D5 | Exposure | 9 | 9 of 9 (100%) | 6 of 9 (67%) | 6 | 6 |
| D6 | Consequence | 20 | 20 of 20 (100%) | 18 of 20 (90%) | 20 | 9 |

Decision after removing each dimension (`=` unchanged, **bold** changed, `—` no evidence in that dimension to remove):

| Scenario | Baseline | D1 | D2 | D3 | D4 | D5 | D6 |
|---|---|---|---|---|---|---|---|
| S01 | MONITOR_REMEDIATE | **INVESTIGATE** | **INVESTIGATE** | — | = | **INVESTIGATE** | **INVESTIGATE** |
| S02 | MONITOR_REMEDIATE | **INVESTIGATE** | — | — | — | — | — |
| S03 | HIGH | = | — | — | **INVESTIGATE** | = | **INVESTIGATE** |
| S04 | INVESTIGATE | = | — | — | — | — | = |
| S06 | HIGH | = | **INVESTIGATE** | — | = | — | **INVESTIGATE** |
| S07 | MONITOR_REMEDIATE | **INVESTIGATE** | — | — | — | — | — |
| S08 | INVESTIGATE | = | = | — | = | — | — |
| S10 | HIGH | — | **INVESTIGATE** | — | = | — | **INVESTIGATE** |
| S11 | MONITOR_REMEDIATE | — | — | **INVESTIGATE** | — | — | **INVESTIGATE** |
| S12 | HIGH | — | — | **INVESTIGATE** | **INVESTIGATE** | — | **INVESTIGATE** |
| S13 | HIGH | = | — | **INVESTIGATE** | — | — | **INVESTIGATE** |
| S14 | CRITICAL | — | — | — | **INVESTIGATE** | — | **INVESTIGATE** |
| S15 | LOW | — | — | — | — | **INVESTIGATE** | — |
| S16 | HIGH | — | — | — | **INVESTIGATE** | — | **INVESTIGATE** |
| S17 | CRITICAL | — | — | — | **INVESTIGATE** | — | **INVESTIGATE** |
| S18 | CRITICAL | — | — | — | **HIGH** | **HIGH** | **INVESTIGATE** |
| S19 | INVESTIGATE | — | — | — | = | = | — |
| S20 | MONITOR_REMEDIATE | — | — | — | **INVESTIGATE** | — | — |
| S21 | HIGH | = | — | — | — | **INVESTIGATE** | **INVESTIGATE** |
| S22 | MONITOR_REMEDIATE | **INVESTIGATE** | — | — | — | **INVESTIGATE** | — |
| S23 | MONITOR_REMEDIATE | **INVESTIGATE** | — | — | = | **INVESTIGATE** | — |
| S24 | INVESTIGATE | = | — | — | = | = | = |
| S25 | HIGH | — | — | — | **INVESTIGATE** | — | **INVESTIGATE** |
| S26 | HIGH | — | — | — | **INVESTIGATE** | — | **INVESTIGATE** |
| S27 | HIGH | — | — | — | **INVESTIGATE** | — | **INVESTIGATE** |
| S28 | HIGH | — | — | — | **INVESTIGATE** | — | **INVESTIGATE** |
| S29 | MONITOR_REMEDIATE | — | — | — | **INVESTIGATE** | — | **INVESTIGATE** |
| S30 | CRITICAL | — | — | — | **INVESTIGATE** | — | **INVESTIGATE** |

## Step 3: One-signal perturbation

Each evidenced signal is perturbed alone: **missing** (unknown 0–100), **degraded** (±25 uncertainty) and **incorrect** (value wrong by 25 in either direction, undetected).

| Condition | Tests | Result affected | Decision changed | Risk could fall | Risk could rise |
|---|---|---|---|---|---|
| missing | 107 | 71 of 107 (66%) | 48 of 107 (45%) | 38 | 42 |
| degraded | 107 | 44 of 107 (41%) | 31 of 107 (29%) | 30 | 17 |
| incorrect | 188 | 43 of 188 (23%) | 43 of 188 (23%) | 30 | 13 |

_Affected: for missing and degraded, the risk range spans more than one level; for incorrect, the risk differs from the baseline._

Decision changes by signal (changed / tests):

| Signal | Name | Missing | Degraded | Incorrect |
|---|---|---|---|---|
| D1.1 | Mechanism strength | 3 / 10 | 0 / 10 | 0 / 16 |
| D1.2 | Credential validity and renewal | 3 / 4 | 2 / 4 | 2 / 6 |
| D1.3 | Sharing and reuse | 1 / 2 | 0 / 2 | 2 / 3 |
| D2.1 | Workload association | 2 / 4 | 0 / 4 | 1 / 5 |
| D2.2 | Ownership | 0 / 2 | 0 / 2 | 0 / 4 |
| D2.3 | Dormancy | 1 / 1 | 0 / 1 | 0 / 1 |
| D3.1 | Volume and rate | 1 / 2 | 1 / 2 | 1 / 4 |
| D3.2 | Sequence and tool-use deviation | 1 / 2 | 1 / 2 | 1 / 4 |
| D4.1 | Permission depth | 8 / 19 | 6 / 19 | 6 / 38 |
| D4.2 | Boundary crossing | 1 / 4 | 1 / 4 | 1 / 7 |
| D4.3 | Least-privilege gap | 5 / 9 | 3 / 9 | 3 / 14 |
| D5.1 | Network exposure | 2 / 4 | 1 / 4 | 2 / 7 |
| D5.2 | Credential leakage | 4 / 7 | 4 / 7 | 5 / 13 |
| D5.3 | Federation and trust | 0 / 2 | 0 / 2 | 1 / 2 |
| D6.1 | Target criticality | 11 / 20 | 9 / 20 | 13 / 36 |
| D6.2 | Asset consequence | 5 / 15 | 3 / 15 | 5 / 28 |

## Step 4: Minimum sufficient evidence (MSE)

The MSE is the smallest set of signals that must be known for the result to hold. With any less, the decision can change. Everything not kept is treated as Missing.

- **Priority floor:** the lowest possible risk is still at least the baseline level.
- **Exact category:** the risk is exactly the baseline level, with no evidence gap.
- **Evidence only:** only verified signals can be kept; assumed values become unknown. **Assumption inclusive:** assumed values can be kept too.

| Definition | Achievable | Average size | Median | Range |
|---|---|---|---|---|
| Priority floor, evidence only | 28 of 28 | 1.82 | 2.0 | 0–3 |
| Priority floor, assumption inclusive | 28 of 28 | 1.82 | 2.0 | 0–3 |
| Exact category, evidence only | 7 of 28 | 3.14 | 3.0 | 3–4 |
| Exact category, assumption inclusive | 28 of 28 | 10.54 | 14.0 | 3–16 |

Minimum set size per scenario (`n/a` = not achievable with the allowed inputs):

| Scenario | Baseline risk | Decision | Priority, evidence | Priority, incl. assumptions | Exact, evidence | Exact, incl. assumptions |
|---|---|---|---|---|---|---|
| S01 | Low | MONITOR_REMEDIATE | 2 of 7 | 2 of 17 | n/a | 15 of 17 |
| S02 | Low | MONITOR_REMEDIATE | 1 of 2 | 1 of 17 | n/a | 14 of 17 |
| S03 | High | HIGH | 2 of 5 | 2 of 17 | n/a | 15 of 17 |
| S04 | Moderate | INVESTIGATE | 2 of 3 | 2 of 17 | n/a | 14 of 17 |
| S06 | High | HIGH | 2 of 6 | 2 of 16 | 3 of 6 | 3 of 16 |
| S07 | Low | MONITOR_REMEDIATE | 1 of 1 | 1 of 17 | n/a | 14 of 17 |
| S08 | Moderate | INVESTIGATE | 1 of 4 | 1 of 16 | n/a | 3 of 16 |
| S10 | High | HIGH | 2 of 6 | 2 of 16 | 3 of 6 | 3 of 16 |
| S11 | Low | MONITOR_REMEDIATE | 1 of 3 | 1 of 17 | n/a | 16 of 17 |
| S12 | High | HIGH | 3 of 5 | 3 of 17 | 4 of 5 | 4 of 17 |
| S13 | High | HIGH | 2 of 7 | 2 of 17 | n/a | 14 of 17 |
| S14 | Very high | CRITICAL | 3 of 4 | 3 of 17 | 3 of 4 | 3 of 17 |
| S15 | Very low | LOW | 0 of 1 | 0 of 17 | n/a | 15 of 17 |
| S16 | High | HIGH | 2 of 3 | 2 of 17 | n/a | 15 of 17 |
| S17 | Very high | CRITICAL | 3 of 4 | 3 of 17 | 3 of 4 | 3 of 17 |
| S18 | Very high | CRITICAL | 3 of 5 | 3 of 17 | 3 of 5 | 3 of 17 |
| S19 | Moderate | INVESTIGATE | 1 of 3 | 1 of 17 | n/a | 3 of 17 |
| S20 | Low | MONITOR_REMEDIATE | 1 of 2 | 1 of 17 | n/a | 15 of 17 |
| S21 | High | HIGH | 2 of 4 | 2 of 17 | n/a | 3 of 17 |
| S22 | Low | MONITOR_REMEDIATE | 1 of 2 | 1 of 17 | n/a | 14 of 17 |
| S23 | Low | MONITOR_REMEDIATE | 1 of 4 | 1 of 17 | n/a | 14 of 17 |
| S24 | Moderate | INVESTIGATE | 2 of 9 | 2 of 17 | n/a | 14 of 17 |
| S25 | High | HIGH | 2 of 2 | 2 of 17 | n/a | 15 of 17 |
| S26 | High | HIGH | 2 of 3 | 2 of 17 | n/a | 15 of 17 |
| S27 | High | HIGH | 2 of 2 | 2 of 17 | n/a | 15 of 17 |
| S28 | High | HIGH | 2 of 4 | 2 of 17 | n/a | 15 of 17 |
| S29 | Low | MONITOR_REMEDIATE | 2 of 4 | 2 of 17 | n/a | 15 of 17 |
| S30 | Very high | CRITICAL | 3 of 4 | 3 of 17 | 3 of 4 | 3 of 17 |

### MSE factors per scenario

Which signals must be known to keep the decision. Alternatives are separated by "or"; **essential** signals appear in every alternative.

| Scenario | Baseline | Priority floor, evidence only | Exact category, incl. assumptions |
|---|---|---|---|
| S01 | Low / MONITOR_REMEDIATE | {**D5.1**, **D6.1**} | {all except D4.1, D4.2} |
| S02 | Low / MONITOR_REMEDIATE | {D1.1} or {D1.2} | {all except D4.1, D4.2, D4.3} |
| S03 | High / HIGH | {**D4.1**, **D6.1**} | {all except D4.3, D6.2} or {all except D4.2, D6.2} or {all except D4.2, D4.3} |
| S04 | Moderate / INVESTIGATE | {**D1.3**, **D6.1**} | {all except D4.1, D4.2, D4.3} |
| S06 | High / HIGH | {**D2.1**, D6.1} or {**D2.1**, D6.2} | {**D2.1**, **D6.1**, **D6.2**} |
| S07 | Low / MONITOR_REMEDIATE | {**D1.2**} | {all except D4.1, D4.2, D4.3} |
| S08 | Moderate / INVESTIGATE | {**D2.1**} | {**D2.1**, **D6.1**, **D6.2**} |
| S10 | High / HIGH | {**D2.3**, D6.1} or {**D2.3**, D6.2} | {**D2.3**, **D6.1**, **D6.2**} |
| S11 | Low / MONITOR_REMEDIATE | {**D6.1**} | {all except D6.2} or {all except D6.1} |
| S12 | High / HIGH | {**D3.2**, **D4.1**, **D6.1**} | {**D3.2**, **D4.1**, **D6.1**, **D6.2**} |
| S13 | High / HIGH | {D3.1, **D6.1**} or {D3.2, **D6.1**} | {all except D4.1, D4.2, D4.3} |
| S14 | Very high / CRITICAL | {**D4.1**, **D4.3**, **D6.2**} | {**D4.1**, **D4.3**, **D6.2**} |
| S15 | Very low / LOW | nothing needed | {all except D4.1, D4.2} |
| S16 | High / HIGH | {D4.1, **D6.1**} or {D4.3, **D6.1**} | {all except D4.2, D4.3} or {all except D4.1, D4.2} |
| S17 | Very high / CRITICAL | {**D4.1**, **D4.3**, **D6.1**} | {**D4.1**, **D4.3**, **D6.1**} |
| S18 | Very high / CRITICAL | {D4.1, **D5.2**, **D6.1**} or {D4.2, **D5.2**, **D6.1**} | {D4.1, **D5.2**, **D6.1**} or {D4.2, **D5.2**, **D6.1**} |
| S19 | Moderate / INVESTIGATE | {**D5.3**} | {**D5.3**, **D6.1**, **D6.2**} |
| S20 | Low / MONITOR_REMEDIATE | {**D4.3**} | {all except D4.1, D4.2} |
| S21 | High / HIGH | {D5.1, **D6.1**} or {D5.2, **D6.1**} | {D5.1, **D6.1**, **D6.2**} or {D5.2, **D6.1**, **D6.2**} |
| S22 | Low / MONITOR_REMEDIATE | {**D5.2**} | {all except D4.1, D4.2, D4.3} |
| S23 | Low / MONITOR_REMEDIATE | {D1.1} or {D5.2} | {all except D4.1, D4.2, D4.3} |
| S24 | Moderate / INVESTIGATE | {D5.1, **D6.2**} or {D5.2, **D6.2**} | {all except D4.1, D4.2, D4.3} |
| S25 | High / HIGH | {**D4.1**, **D6.1**} | {all except D4.2, D6.2} or {all except D4.2, D4.3} |
| S26 | High / HIGH | {**D4.2**, **D6.2**} | {all except D4.3, D6.1} or {all except D4.1, D6.1} or {all except D4.1, D4.3} |
| S27 | High / HIGH | {**D4.1**, **D6.1**} | {all except D4.2, D6.2} or {all except D4.2, D4.3} |
| S28 | High / HIGH | {**D4.1**, **D6.2**} | {all except D4.3, D6.1} or {all except D4.2, D6.1} or {all except D4.2, D4.3} |
| S29 | Low / MONITOR_REMEDIATE | {D4.1, D6.1} or {D4.3, D6.1} or {D4.3, D6.2} | {all except D4.1, D4.2} |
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
| 1 | D6.1 | Target criticality | 20 scenarios | 11 / 9 / 13 | 33 of 76 | 13 | 24 |
| 2 | D4.1 | Permission depth | 19 scenarios | 8 / 6 / 6 | 20 of 76 | 8 | 9 |
| 3 | D6.2 | Asset consequence | 15 scenarios | 5 / 3 / 5 | 13 of 58 | 4 | 21 |
| 4 | D5.2 | Credential leakage | 7 scenarios | 4 / 4 / 5 | 13 of 27 | 2 | 19 |
| 5 | D4.3 | Least-privilege gap | 9 scenarios | 5 / 3 / 3 | 11 of 32 | 4 | 8 |
| 6 | D1.2 | Credential validity and renewal | 4 scenarios | 3 / 2 / 2 | 7 of 14 | 1 | 18 |
| 7 | D5.1 | Network exposure | 4 scenarios | 2 / 1 / 2 | 5 of 15 | 1 | 18 |
| 8 | D2.1 | Workload association | 4 scenarios | 2 / 0 / 1 | 3 of 13 | 2 | 20 |
| 9 | D3.2 | Sequence and tool-use deviation | 2 scenarios | 1 / 1 / 1 | 3 of 8 | 1 | 19 |
| 10 | D1.3 | Sharing and reuse | 2 scenarios | 1 / 0 / 2 | 3 of 7 | 1 | 18 |
| 11 | D4.2 | Boundary crossing | 4 scenarios | 1 / 1 / 1 | 3 of 15 | 1 | 2 |
| 12 | D1.1 | Mechanism strength | 10 scenarios | 3 / 0 / 0 | 3 of 36 | 0 | 18 |
| 13 | D3.1 | Volume and rate | 2 scenarios | 1 / 1 / 1 | 3 of 8 | 0 | 18 |
| 14 | D2.3 | Dormancy | 1 scenario | 1 / 0 / 0 | 1 of 3 | 1 | 19 |
| 15 | D5.3 | Federation and trust | 2 scenarios | 0 / 0 / 1 | 1 of 6 | 1 | 19 |
| 16 | D2.2 | Ownership | 2 scenarios | 0 / 0 / 0 | 0 of 8 | 0 | 18 |
| 17 | D3.3 | Network location | 0 scenarios | — | — | 0 | 18 |

_Essential = the signal is in every minimum set for that scenario. In the assumption-inclusive column a signal also counts when it is an assumed value: the exact result then depends on that assumption holding, even though no evidence was collected for it._

| Rank | Dimension | Name | Decision changed when removed (step 2) | Signal-level decision changes (step 3) | Scenarios needing it in MSE: priority, evidence | Scenarios needing it in MSE: exact, incl. assumptions |
|---|---|---|---|---|---|---|
| 1 | D6 | Consequence | 18 of 20 | 46 of 134 | 17 | 27 |
| 2 | D4 | Capability and privilege gap | 13 of 20 | 34 of 123 | 10 | 14 |
| 3 | D5 | Exposure | 6 of 9 | 19 of 48 | 4 | 20 |
| 4 | D1 | Credential security | 5 of 12 | 13 of 57 | 2 | 18 |
| 5 | D3 | Behavior | 3 of 3 | 6 of 16 | 1 | 19 |
| 6 | D2 | Lifecycle | 3 of 4 | 4 of 24 | 3 | 21 |

## Method notes

- Model and rules: `docs/nhi-v3-reference/SPEC_v3.md`. Step 3 reproduces `perturbation_expected.json`.
- The MSE method follows Report 5 (`Nhi5ExperimentRunner.findMse`): signals not kept become Missing, NA stays NA, sizes are searched upwards and every passing set at the minimum size is recorded.
- The priority floor tests the risk level, not the decision. A decision with an evidence gap is never below INVESTIGATE, so a decision test would pass with no evidence for baselines at or below Moderate.
- Rule R11 means keeping more evidence can occasionally open a gap, so a superset of a passing set is not guaranteed to pass. The search is exhaustive at each size, so the minimum is exact.
- Full detail: `v3_step1_validation.csv`, `v3_step2_*.csv`, `v3_perturbation_*.csv`, `v3_mse_*.csv`, `v3_influence_*.csv`.
