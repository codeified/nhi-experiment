# Known-breach coverage: NHIMG Top 10 NHI risks vs scenarios S01-S30

_Research-modeler, 2026-11-11. Status: PROPOSED (P-028 records the researcher's decision; P-031 is the
option on gap cards). Coverage judged from card text only. No model output was consulted. This is a
draft coding by an AI agent; it should be re-coded with the OWASP mapping (Q20)._

## 1. Source and its limits

- NHI Mgmt Group, *Top 10 NHI Risks: OWASP-Aligned, Breach-Backed*, "Updated 24 October 2026",
  nhimg.org/top-10-nhi-risks. Type **PRAC**, AI-assisted ("Researched and written by the NHI Mgmt
  Group editorial team using AI tools").
- Risk titles, OWASP mapping and risk descriptions were checked **verbatim** against a raw HTML copy
  retrieved 2026-11-11 (SHA-256 `8a705f7b...518e`, full hash in SOURCES). The breach one-liners
  below come from a fetch summary, not from the raw copy.
- **[evidence-backed]** The page states: "The order reflects how often the risk appears in the
  breach pages we maintain and how much damage it does when it does, not the OWASP numbering."
- **The breach examples have not been checked against any primary disclosure.** They are used only
  to describe each risk's pattern. They are not evidence, and they are not cited as incident facts.
- Under the researcher's decision (P-024), this mapping is a **coverage** statement. It is not used
  to judge or validate any model.

## 2. Coverage rule [opinion, fixed before mapping]

- **Covered:** at least one card presents the risk's core identity condition as its main issue, and
  the pattern of at least one named example is represented.
- **Partly:** the condition appears only as a secondary issue, or the examples' key element is
  absent from every card.
- **Not covered:** no card contains the condition.

## 3. Mapping

| # | NHIMG risk (OWASP) | Named examples (page, unverified) | Coverage | Cards and reason |
|---|---|---|---|---|
| 1 | Leaked secrets in code, files and images (NHI2) | Contractor public repository with admin AWS GovCloud keys; exposed `.env` files yielding AWS keys | **Covered** | S21 (plaintext credentials downloadable anonymously), S05 (key in a public image layer), S03 (key in an internal repository), S22 (tokens in logs); S02 partly (log exposure not established) |
| 2 | Long-lived credentials that never expire (NHI7) | Employee GitHub token public for about two years; signing keys valid for five to ten years | **Covered** | S02 (ten-year secret, no rotation for over 12 months), S07 (credential accepted past retirement), S09 (failed renewal). No card combines a long-lived credential with a public leak, and none has a long-lived signing key |
| 3 | Overprivileged NHIs (NHI5) | AI coding agent found an over-scoped token; IAM user able to create roles and attach policies | **Covered** | S16, S17, S20, S25 (self-grant matches "create roles and attach policies"), S14, S28, S30. The agent-found-token pattern is absent: S12 is an agent case without credential discovery |
| 4 | Machine credentials that survive offboarding (NHI1) | A former developer used an unrotated token-signing key to forge customer tokens | **Partly** | S06, S08, S10: identities that outlive their workload or contract. No card has a **departed person** who keeps a machine credential, and none has a token-signing key |
| 5 | Compromised third-party integrations (NHI3) | OAuth tokens stored at a vendor used to export SaaS data | **Partly** | S08 (vendor identity kept after the contract ended), S19 (cross-account trust). No card has a vendor-held token into the tenant, or a vendor breach |
| 6 | Static cloud secrets in CI/CD (NHI6) | Tampered CI uploader sent CI environment variables to an attacker | **Covered** | S23 (untrusted fork code reaches deployment secrets), S02 (CI secret, masking off), S18 (CI runner with Domain Admin). The tampered-tool vector differs, but the identity condition is present (D-009). OIDC federation "without tight subject conditions" is not represented |
| 7 | Weak or shared-key authentication (NHI4) | The same AES key and IV embedded in every installation of a product (CVE-2025-14611) | **Partly** | S04 (one static password in twelve workloads; organisation-internal sharing), S19 (weak ExternalId). No card has a **vendor-embedded** key identical across installations, or a deprecated authentication method |
| 8 | Test and production not isolated (NHI8) | Password spray on a legacy test-tenant account without MFA; a staging token that could delete production | **Covered** | S26 (staging identity authorized on a production database) and S10 (development identity with production write) match the staging-token pattern. S24 is the verified-isolation contrast. The legacy-test-tenant-without-MFA pattern is absent |
| 9 | One identity reused across many workloads (NHI9) | Blast-radius illustration (no separate incident) | **Covered** | S04 |
| 10 | Humans holding and using machine credentials (NHI10) | Production keys in an engineer's personal vault; a developer's hijacked AWS sessions | **Not covered** | No card states human use or human custody. S03 and S22 let humans *read* NHI credentials, which is exposure, not human use. The guide's human-use override cannot be exercised (HUMAN = ns on all 30 cards) |

Summary (fact, from the table):
- 6 risks are covered, 3 are partly covered and 1 is not covered.
- Gaps by element:
  - human custody or use of machine credentials (risk 10);
  - a vendor-held token into the tenant (5);
  - a vendor-embedded shared key (7);
  - a departed person keeping a machine credential, and token-signing keys (4, 2);
  - a weakly authenticated legacy test account (8);
  - an agent that discovers and uses a credential (3);
  - loose OIDC federation subject conditions (6).
- This is consistent with the draft OWASP mapping in analysis plan 11.5: NHI3, NHI4 and NHI10 have no
  primary scenario.

## 4. Option for the researcher: gap cards (P-031)

| Option | What | Pros | Cons |
|---|---|---|---|
| A | No new cards. Report the gaps as a scope limitation | No new circularity; nothing to write | The study says nothing about NHI10 or vendor-held tokens; the human-use override is untested |
| B (my recommendation, [opinion]) | Up to 6 **gap cards**, one per gap element for risks 10, 5, 7 and 4, plus one each for 8 (test tenant) and 3 (agent-found token). Written **from primary public disclosures** (the vendor's or victim's own incident report, an advisory, or a CVE record), not from the NHIMG page, by someone outside the design team (Q5). Each card uses the eight-field template, and its facts are checked against the disclosure. Reported as a separate **coverage set**, never pooled with S01-S30, and coded with the frozen rubric by the independent coder | Covers the unreachable risks and exercises the human-use override; separate reporting avoids dilution | Positives only (sensitivity, not specificity); small n; the disclosures still have to be found and confirmed |
| C | As B, plus matched "near-miss" controls (the same condition, remediated) | Adds a specificity check | Doubles the authoring work; the controls are synthetic |

Primary disclosures for B are **not yet identified or confirmed**. The organisations the NHIMG page
names for the gap risks (LastPass 2022, Bybit / Safe{Wallet} 2025, Salesloft Drift, Gladinet
CVE-2025-14611, Coupang, Microsoft Midnight Blizzard 2024) are leads only, UNCONFIRMED. The MSRC
Midnight Blizzard post (19 Jan 2024) is already in SOURCES with one confirmed sentence.
