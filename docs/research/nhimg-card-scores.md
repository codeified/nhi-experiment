# NHIMG factor coding of the 30 scenario cards: rubric and first-pass scores

_Research-modeler, 2026-11-11. Status: **PROPOSED** (P-029). This is **first-pass coding by an AI
agent** (the research-modeler). It must be re-coded independently before any use (Q21, linked to
Q8 and Q20). No Java, spec, data or results were changed. **No NHIMG risk level was computed and no
comparison with v3 outputs, drafts or Report 5 labels was made**, so the coding cannot have been
steered by outcomes._

Tags: **[evidence-backed]** = stated in the guide or card text; **[opinion]** = my rule, frozen
before scoring.

## 1. Method

- **Source of facts:** the card title and the eight card fields in
  `docs/nhi-v3-reference/data/review_cards.json`. Nothing else.
- **Not consulted in this task:** v3 signal values and provenance (`scenarios_v3_signals.json`; only
  its key names were listed), `expected_outputs.json`, `review_drafts.json` and the Report 5 labels.
- **Disclosure (fact):** the coder is not blind. The same agent role wrote the earlier v3-signal
  crosswalk and the draft OWASP mapping (analysis plan 11.5), and earlier tasks worked with signal
  values and outputs. The rubric was also drafted with the card texts in view, so I knew which kinds
  of facts the cards contain. This is why independent re-coding is required (Q21).
- **Definitions:** NHI Mgmt Group, *NHI Risk Scoring Guide*, "Updated 24 October 2026". The factor
  table, anchors, bands, matrix and overrides were checked **verbatim** against a raw HTML copy
  retrieved 2026-11-11 (SHA-256 `ee6fdc5d3ca03613e84d54e8a0d8b8091204edb618af374213d10f1c3eb2c0fc`;
  the copy is in the session scratch area and is not in the repository, see Q22). The guide says its
  rubrics "are illustrative ... Adjust the anchors to your platforms and data classifications".
- **Order of work:** sections 1-2 (rubric) were written and hashed before section 3 (scores) was
  written. The hash is in section 2.8.

## 2. Rubric (frozen before scoring)

### 2.0 General coding rules

| Rule | Text |
|---|---|
| C1 | Code each card × factor as an integer from the point tables below, or **U** (Unknown) when the card states no fact the factor's anchors use. |
| C2 | **p** (partial) marks a likelihood score that is a floor: the card establishes at least this state, and either says that a fact this factor uses is not stated or unknown, or the rule for that score says so. A higher state is not excluded. |
| C3 | "Not described" statements (for example "No anomaly is described") are **not** evidence of the Low state. Basis: the guide's "mark missing data as unknown, not low" [evidence-backed]; the application to card wording is [opinion]. |
| C4 | Inference is allowed only where a rule names it: (a) built-in role names read with the vendor's published meaning (Microsoft Learn Azure built-in roles; Kubernetes RBAC default roles; see SOURCES); (b) inferences named in a factor rule. Every inference is marked **inf**. |
| C5 | Remarks in "Evidence limits" about a missing broader inventory do not on their own create an Unknown. Only the field that carries the fact (for example "Access granted: ... not specified") does [opinion]. |
| C6 | One card fact may justify more than one factor if it meets each factor's anchor on its own. Such overlaps are listed (section 3.4). |
| C7 | Score the identity's state as the card describes it at that time, not the root cause (as D-009). |
| C8 | For every score, record the card field(s) quoted and the **deciding part**: the element of the guide's "what it measures" text that the score rests on. The deciding part is used only to align perturbations (`nhimg-model.md` section 10). |

Card field abbreviations: **IW** Identity & workload, **CL** Credentials & lifecycle, **AG** Access
granted, **AN** Access needed, **ET** Exposure & trust, **OB** Observed behavior, **BC** Business
consequence, **EL** Evidence limits.

### 2.1 Impact: three parts combined into one 0-9 score (researcher decision, P-025)

The guide defines privilege (the impact factor) as "What the identity can do and reach: admin
rights, write vs read, number of resources, data sensitivity, ability to grant itself more access"
[evidence-backed]. On the researcher's decision (2026-11-11), impact is coded from **three parts**:

1. **Privilege part (what the identity can do).** Three sub-codes:
   - **Ctrl** (yes / no / U). Yes when the card states that the identity can create or change role
     assignments, permissions, directory objects or credentials of other identities, or grant itself
     more access, across a whole administrative boundary (tenant, directory or forest, cloud
     subscription or account, cluster). Also yes for "application permission to read all mailboxes"-type
     tenant-wide reads, and when the identity can obtain, or sign with, a signing key that production
     trusts for authentication, tokens or code. The first sentence and the two examples follow the
     guide's anchor 9; the list of boundaries is [opinion].
   - **W**, write, delete or operate:
     - 9: full control of an entire system, including bypassing its protections (for example
       administrative delete over a protected archive, a retention-lock override, full authority over
       a DNS zone, cluster-wide full control);
     - 7: write or delete across a data store, a deployment pipeline or many resources;
     - 5: write to, or invoke operations on, one application's resources;
     - 0: none stated (read only).
   - **R**, read reach:
     - 7: a whole data store, database, bucket or vault, or many resources;
     - 5: a defined subset of one store;
     - 3: bounded lookups of named items or metadata;
     - 1: a single item.
   - Rules: write implies read of the same scope [opinion]. When "Access granted" names a target but
     no actions, W = U and R = U with lowest value 1. When it says permissions are not
     specified/enumerated and names no specific system, Ctrl, W and R are all U. Ctrl is "no" when the
     only named target is a single system that is not an identity or access platform [opinion].
2. **Resource criticality part, C (how critical the systems it reaches are).** Score the systems the
   identity can act on, not the identity's own workload [opinion; follows "can do and reach"]:
   - 9: enterprise foundation: the identity or authentication control plane, a tenant, the root
     subscription or management-group apex, enterprise root DNS, or systems that trust a production
     signing key;
   - 8: production Tier-1, a disaster-recovery store for Tier-1, or a sole or unrecoverable copy;
   - 7: production, tier not stated; deployment pipelines into production;
   - 6: production stated as Tier-2 or standalone, or stated recoverable within minutes;
   - 3: non-production (staging, development), path to production not stated as absent;
   - 1: non-production with no path to production (stated);
   - U: the environment is not stated.

   Only the production / non-production split (7 vs 1-3) comes from the guide's anchors. The tier
   steps 6, 8 and 9 are [opinion].
3. **Data sensitivity part, S (sensitivity of the data it reaches):**
   - 7: regulated data (personal data under privacy regulation, payment-card data, similar);
   - 5: sensitive but not stated as regulated (secrets, credentials, keys, business-confidential or
     financial records);
   - 3: internal, non-sensitive;
   - 1: stated non-sensitive, or non-production holding no production data;
   - U: not stated.

   The 7, 3 and 1 points follow the guide's anchors ("broad read of regulated data", "internal,
   non-sensitive", "no sensitive data"). The 5 point is [opinion]. The guide gives no data-sensitivity
   case above 7.

**Combination rule [opinion, frozen before scoring]:**

```
Impact = MAX( Ctrl_ch , MIN(W, C) , MIN(R, S) )
Ctrl_ch = MIN(9, C) if Ctrl = yes, else 0
```

Reading: damage comes through three channels.
- **Control:** access administration, bounded by the criticality of the boundary.
- **Integrity / availability:** write capability, bounded by criticality.
- **Disclosure:** read reach, bounded by sensitivity.

The score is the worst channel. **Unknowns:** compute a **low** value with each U part at its
lowest (Ctrl no, W 0, R 1, C 1, S 1) and a **high** value with each U part at its highest (Ctrl yes,
W 9, R 7, C 9, S 7). Record impact as `low-high`; a single number means low = high. Both are
mechanical consequences of the part codes.

Check against the guide's own anchors, with C = 7 for "production" and C = 9 for tenant-wide
boundaries:

| Guide anchor | Parts | Impact |
|---|---|---|
| 9 tenant-wide identity or access configuration | Ctrl yes, C 9 | 9 |
| 9 production-trusted signing key | Ctrl yes, C 9 | 9 |
| 7 write or delete on production data stores or pipelines | W 7, C 7 | 7 |
| 7 broad read of regulated data | R 7, S 7 | 7 |
| 5 write to a single production application's resources | W 5, C 7 | 5 |
| 3 read of internal, non-sensitive resources | R ≥ 3, S 3 | 3 |
| 1 read-only, single resource, no sensitive data, non-production | R any, S 1, W 0 | 1 |

The rule reproduces every guide anchor. Criticality moves the score away from a guide anchor only
when the card states tier information (C = 6, 8 or 9).

**Pre-declared variant V-G (guide-only impact):** C limited to {1, 3, 7} (tier steps off). It is
computed mechanically from the same part codes, reported, and never selected.

### 2.2 Exposure ("How reachable and stealable the credential is")

| Point | State | Basis |
|---|---|---|
| 1 | Managed identity or workload identity federation, no static secret | Guide Low; worked example "workload identity federation drops exposure ... to 1" |
| 4 | Static secret in a vault and/or network-restricted; **4p** when a static credential's storage is not stated | Guide Medium; point [opinion] |
| 7 | Static secret in code, config files, CI variables, images or logs, or shared with a third party or across workloads; any detection of the secret value outside its store; reachable only by an internal audience | Guide High; worked example "static access key held in a CI variable (exposure 7)" |
| 9 | As 7, or any credential (including managed or role-based), stated as obtainable by anonymous, public or untrusted external parties (public repository or image, anonymous URL, untrusted fork code, wildcard trust, a validated SSRF return path) | [opinion]: top of the High band for "reachable" |
| U | The credential mechanism and storage are not described | |

Deciding parts: **mech** (static vs managed or federated), **store** (where stored), **reach** (who
can obtain it, known leaks), **net** (network restrictions), **share** (third party or other
workloads), **trust** (trust-policy reach).

### 2.3 Age ("How long the credential has been valid and when it expires")

| Point | State | Basis |
|---|---|---|
| 1 | Short-lived or auto-rotated; managed identity or federation | Guide Low; worked example sets age 1 after moving to federation |
| 4 | Has an expiry and was rotated within the last year; **4p** when an expiry exists but the rotation date is not stated | Guide Medium; point [opinion] |
| 7 | No expiry, or not rotated for more than a year, or accepted after its required retirement date (no enforced expiry, **inf**) | Guide High; retirement-date reading [opinion] |
| 8 | High, plus one aggravator: validity ≥ 5 years (or no expiry), or not rotated for ≥ 2 years | Worked example "not rotated for two years (age 8)"; aggravator rule [opinion] |
| 9 | High, plus both aggravators | [opinion] |
| U | No validity or rotation facts | |

When a card describes several credentials (for example an underlying secret and derived tokens), score
the worst one stated and mark **p** if another is undescribed. Deciding part: **valid**.

### 2.4 Ownership ("Whether a current, accountable owner exists and has recently attested")

| Point | State | Basis |
|---|---|---|
| 1 | Active owner and backup owner, attested this cycle | Guide Low |
| 4 | Active owner, attestation overdue | Guide Medium; point [opinion] |
| 7 | Owner unknown, or orphaned: the card states that no owner is identified, or that the ownership tag is absent, or that the identity's workload or purpose has ended and no current owner is named (**inf**) | Guide High "Owner left or unknown; orphaned"; the ended-purpose reading is [opinion] |
| 8 | The card states that the owning person or party has left | Worked example "owner left last quarter (ownership 8)" |
| U | Ownership is not mentioned | |

Deciding part: **owner**.

### 2.5 Usage ("Whether the identity is used, and whether its use looks normal")

| Point | State | Basis |
|---|---|---|
| 2 | Used, matching its purpose, with need stated as about equal to the grant; **2p** when in use but the share of used permissions is not stated | Guide Low; worked example "used daily (usage 2)" |
| 4 | Used, and the card states that granted access substantially exceeds stated need ("Access needed" narrower than "Access granted", or "beyond its function") | Guide Medium "large share of unused permissions" |
| 7 | Dormant but enabled: observed inactivity, or the workload or purpose has ended while the identity stays enabled (**inf**) | Guide High; ended-purpose reading [opinion] |
| 8 | Anomalous use observed: sudden use after dormancy, interactive human sign-in, a threat or anomaly detection, or telemetry of use outside the normal pattern | Guide High |
| 9 | As 8, with the card stating that the use was confirmed unauthorized | [opinion] |
| U | The card does not say whether or how the identity is used | |

- Excess must be **stated** (in the "Access needed" field or as explicit text); "Access needed: Not
  stated" never gives 4.
- An anomaly that the card attributes to a benign cause, and states has ended with no unauthorized
  action, does not give 8 [opinion].

Deciding parts: **use** (in use or dormant), **unused** (unused permissions), **anom** (anomalous
use, detections), **human** (human use).

### 2.6 Override trigger flags (facts for the guide's four overrides)

| Flag | Values and rule |
|---|---|
| LEAK, "Valid credential found leaked" | **ext**: a currently valid credential value is stated as present where public or external parties can read it. **int**: present in a repository, log or similar location readable beyond its intended holders, but internal only. **ne**: a path exists but retrieval is not established. **no**: none stated. The primary reading is ext only; int is a pre-declared variant [opinion] |
| COMP, "Platform reports compromise" | **yes** only if the card states that a platform or administrator reported or confirmed compromise. Anomaly telemetry alone is not a compromise report [opinion] |
| DORM-ADM, "Dormant identity with admin rights" | **yes** if usage = 7 or more via **use** (dormant) and Ctrl = yes or the card names an administrative role (Owner, Contributor, cluster-admin, Domain Admin, User Access Administrator) **inf** |
| HUMAN, "Human use of an NHI" | **yes** if the card states interactive use by a person. **ns** (not stated) otherwise |

### 2.7 Perturbation linkage of deciding parts (used ONLY to align perturbations)

| Deciding part | v3 dimension it is linked to |
|---|---|
| Impact Ctrl, W, R | D4 (D4.1, D4.2) |
| Impact C | D6 (D6.1); the environment split also touches D4.2 |
| Impact S | D6 (D6.2) |
| Exposure mech, share | D1 |
| Exposure store, reach, net, trust | D5 |
| Age valid | D1 |
| Ownership owner | D2 |
| Usage use | D2 |
| Usage unused | D4 (D4.3) |
| Usage anom | D3 |
| Usage human | D1 |

This table is not a crosswalk: no factor score is computed from v3 signals.

### 2.8 Freeze

The rubric (sections 2.0-2.7) is frozen as written above. Its SHA-256 is recorded below; scores in
section 3 were written after this hash was taken. Any later change to the rubric is a new proposal,
and the codes would be redone.

Rubric SHA-256 (UTF-8 text from the line `## 2. Rubric` up to and including the blank line before this
paragraph): `1b22fd17570f52ddf6be60f68d8405530ed41e33cf9a2ae4843d173aa0b8bb6c`, taken
2026-11-12T01:52Z UTC (2026-11-11 local), before section 3 existed.

## 3. First-pass scores (AI agent coding; needs independent re-coding, Q21)

### 3.1 Impact: three parts and combined score

Ctrl / W / R = privilege part; C = criticality; S = sensitivity; U = Unknown; inf = inference
(rule C4). Impact = `low-high` (section 2.1).

| Card | Privilege part: code and card text | C: code and card text | S: code and card text | Impact |
|---|---|---|---|---|
| S01 | Ctrl no, W 0, R 7: "Key Vault Secrets User access to one non-production Key Vault" (AG) | 3: "one non-production Key Vault" (AG); no stated absence of a path to production | 1: "containing nonsensitive text configuration" (AG) | 1 |
| S02 | Ctrl U, W U, R U: "permissions associated with the service principal are not specified" (AG) | U: "resources reachable ... are not specified" (BC) | U | 1-9 |
| S03 | Ctrl no, W 7, R 7: "can create, change and delete billing records across production, but has no infrastructure or IAM rights" (AG) | 8: "The billing platform is Tier-1: many services depend on it" (BC) | 5: "billing records" (AG), financial records | 7 |
| S04 | Ctrl no, W U, R U: "authenticates to a staging data warehouse" (AG), no actions stated | 3: "staging data warehouse" (BC) | U: "Warehouse contents ... are not specified" (EL) | 1-7 |
| S05 | Ctrl no, W U, R U: "authenticates to a production API gateway; its API permissions are not detailed" (AG) | 7: "belongs to a production API gateway" (BC) | U | 1-7 |
| S06 | Ctrl no, W 7, R 7: "Storage Blob Data Contributor permissions on a production data lake" (AG; vendor: "Read, write, and delete ... blobs") | 6: "a Tier-2 production store. Lost data can be restored from backup within minutes" (BC) | U | 6-7 |
| S07 | Ctrl no, W U, R U: "its data and permission scope are not described" (AG) | U: "no stated business-criticality classification" (BC); environment not stated | U: "database contents" not provided (EL) | 1-9 |
| S08 | Ctrl no (vendor: Contributor "does not allow you to assign roles"), W 7, R 7: "retains Contributor permissions" (AG) | U: "resources covered ... are not itemized" (BC) | U | 1-7 |
| S09 | Ctrl U, W U, R U: "The API account permissions are not supplied" (AG) | U: BC describes the identity's own API, not what it reaches (rule 2.1.2) | U | 1-9 |
| S10 | Ctrl no, W 7, R 7: "write entitlements to a production cold-storage archive vault" (AG) | 6: "Tier-2 production archive vault; lost objects can be restored within minutes" (BC) | U | 6-7 |
| S11 | Ctrl U, W U, R U: "Downstream API permissions are not enumerated" (AG) | U: BC describes its own service | U | 1-9 |
| S12 | Ctrl no, W 0, R 3: "tools capable of looking up internal directory schemas and employee system paths" (AG) | 6: "held in a Tier-2 production service" (BC) | 3: "internal directory metadata ... They are not regulated records" (BC) | 3 |
| S13 | Ctrl no, W 0, R U: "can perform Key Vault secret lookups; its maximum allowed secret scope is not specified" (AG) | 8: "Tier-1 payment-gateway backend" (BC) | 5: secrets, "database connection strings" (CL, AN) | 1-5 |
| S14 | Ctrl no, W 9, R 7: "effective administrative delete permissions over a protected production recovery archive" (AG) | 8: "the only authoritative recovery copy. No independent immutable or offsite replica exists" (BC) | U | 8 |
| S15 | Ctrl U, W U, R U: "the token permissions are not enumerated" (AG) | U: "internal infrastructure, with no asset-criticality details" (BC) | U | 1-9 |
| S16 | Ctrl yes: "built-in Owner role at the root subscription level" (AG; vendor: Owner includes "the ability to assign roles") | 9: "the root subscription, which hosts Tier-1 shared services" (BC) | U | 9 |
| S17 | Ctrl yes: "Directory.ReadWrite.All and RoleManagement.ReadWrite.Directory" (AG) | 9: "authoritative corporate production directory used by downstream authentication services" (BC) | U | 9 |
| S18 | Ctrl yes: "directory-wide control of users, groups, systems, Group Policy, domain controllers, and privileged domain memberships" (AG) | 9: "the production enterprise authentication control plane" (BC) | U | 9 |
| S19 | Ctrl no, W 0, R 7: "read-only access to one target storage bucket" (AG) | U: environment not stated; "a single bucket" (BC) | U: "bucket data classification ... not supplied" (EL) | 1-7 |
| S20 | Ctrl yes, W 9: "ClusterRoleBinding grants ... the global cluster-admin role" (AG; vendor: "full control over every resource in the cluster") | U: "the cluster business tier is not specified" (BC) | U | 1-9 |
| S21 | Ctrl no, W U, R U: "grants database access; specific database permissions are not detailed" (AG) | 7: "The target is a production database" (BC) | U | 1-7 |
| S22 | Ctrl U, W U, R U: "The API permissions the tokens carry are not stated" (AG) | U: "What the downstream API holds or controls is not stated" (BC) | U | 1-9 |
| S23 | Ctrl U, W U, R U: "access to high-privilege deployment secrets" (AG), no actions or system named | U: "the target environment and data classes are not further detailed" (BC) | U | 1-9 |
| S24 | Ctrl no, W 7, R 7: "can read and change resources inside a non-production environment, with no administrative or access-management rights" (AG) | 1: "no role assignments, trust relationships or network routes into production (verified)" (AG) | 1: "holds no production data, including no copies of production records (verified)" (BC) | 1 |
| S25 | Ctrl yes: "can grant Owner rights to itself or another principal at subscription scope" (AG) | 8: "shared Tier-1 services ... but is not the universal enterprise management-group apex" (BC) | U | 8 |
| S26 | Ctrl no, W U, R U: "database-level authorization allows access to a production database" (AG), actions not stated; "detailed database permissions remain to be verified" (EL) | 6: "a Tier-2 production database" (BC) | 7: "personal data subject to privacy regulation" (BC) | 1-7 |
| S27 | Ctrl no, W 9, R 7: "can modify retention configuration and holds a high-privilege retention-lock override permitting permanent object deletion" (AG) | 8: "part of a Tier-1 offsite disaster-recovery architecture" (BC) | U | 8 |
| S28 | Ctrl no, W 0, R 7: "can persistently read unmasked primary account numbers" (AG) | 6: "a Tier-2 production financial-ledger database" (IW) | 7: "payment-card information subject to PCI-related obligations" (BC) | 7 |
| S29 | Ctrl no: keys "nonexportable" (CL), "no dependency on the enterprise authentication control plane" (ET); W 5: "invoke specified resource-scoped cryptographic operations"; R 3: "inspect assigned key metadata" (AG) | 6: "standalone Tier-2 messaging cryptographic service" (IW); "reissued through a bounded service-recovery process" (BC) | U | 5 |
| S30 | Ctrl no, W 9: "full write and modify authority over the enterprise root DNS zone" (AG) | 9: "enterprise email delivery, public-facing services, and authentication routing" (BC) | U | 9 |

Notes:
- On S16, S17, S18 and S25, W and R are not coded. The control channel (Ctrl yes) decides impact at
  every value of W and R.
- Impact ranges were recomputed by script from the part codes, and they match the table.

### 3.2 Likelihood factors

Format: `score [deciding part] "card text" (field)`.

| Card | Exposure | Age | Ownership | Usage |
|---|---|---|---|---|
| S01 | 1 [mech] "Azure managed-identity mechanism" (CL) | 1 [valid] managed identity (CL) | U | 2p [use] "an active marketing-catalog application" (IW); need "Not stated" |
| S02 | 7 [mech, store] "client secret" (CL); "Secret masking is disabled" (ET): CI secret, inf | 8 [valid] "ten-year expiration. No rotation ... for more than twelve months" (CL) | U | 2p [use] "workflow authenticates as an Azure service principal" (IW) |
| S03 | 7 [mech, store, reach] "unencrypted private key ... PEM file" (CL); "committed to an internal Git repository readable by ... 450 human users" (ET) | U | U | 2p [use] "billing daemon authenticates using an active ... key" (IW) |
| S04 | 7 [mech, store, share] "same static ... password is hardcoded into all twelve workloads" (CL) | U: "rotation history ... not specified" (EL) | U | 2p [use] "Twelve ... workloads ... use" (IW) |
| S05 | 9 [store, reach] "included in an intermediate Docker image layer" (CL); "readable publicly" (ET) | U | U | 2p [use] "uses an API gateway key during a container build" (IW) |
| S06 | 1 [mech] "user-assigned managed identity" (CL) | 1 [valid] managed identity (CL) | 7 [owner] "has been removed from the environment" (IW); "No current owner ... is specified" (EL), inf | 7 [use] host "removed"; identity "remains active" (IW, CL), inf |
| S07 | 4 [mech, store] "HashiCorp Vault process rotates a database credential" (IW) | 7 [valid] "still accepts the old credential, now 60 days beyond its required retirement date" (CL), inf | U | U: use of the credential not described |
| S08 | 7 [mech, share] "valid client secrets" (CL); vendor identity of an "external consultancy" (IW): shared with a third party, inf | U | 8 [owner] "contract has expired and was offboarded" (IW); "ownership tag was absent" (ET) | 7 [use] contract ended; identity "remain[s] enabled" (CL), inf |
| S09 | 4p [mech] "authenticates using a certificate" (IW); storage not stated | 4p [valid] "remains unexpired" (CL); "Remaining validity period ... not specified" (EL) | U | 2p [use] "authentication continues to succeed" (OB) |
| S10 | U | U | 7 [owner] "project finished and its compute cluster was permanently shut down" (IW); "No new workload assignment" (EL), inf | 7 [use] "zero sign-in attempts for fourteen consecutive months" (OB) |
| S11 | U: "credential mechanism and rotation are not described" (CL) | U | U | 2p [use] supports "a shared Tier-1 production service" (IW); burst from "a connection-pooling malfunction ... The burst ended, and no unauthorized API actions were observed" (OB): benign rule |
| S12 | U: "authentication mechanism is not described" (CL) | U | U | 8 [anom] "tool calls to directory-schema lookup and employee-path enumeration outside its normal workflow" (OB) |
| S13 | 1 [mech] "A managed identity" (IW) | 1 [valid] managed identity (IW) | U | 8 [anom] "forty-five lookups for unrelated application secrets ... substantially above the normal lookup pattern" (OB) |
| S14 | U: "credential mechanism is not specified" (CL) | U | U | 4 [unused] "administrative delete permissions over a protected production recovery archive" (AG) vs need "Cleanup of temporary storage paths" (AN) |
| S15 | 7 [reach] "outbound packet containing a string matching the internal token" (ET); "blocked ... before the external endpoint received it" (OB) | U | U | 8 [anom] "Perimeter instrumentation detected" traffic to an endpoint that "is not approved" (ET) |
| S16 | U: "Credential and rotation details are not specified" (CL) | U | U | 4 [unused] Owner (AG) vs "Read-only metrics queries" (AN) |
| S17 | U: "credential configuration is not specified" (CL) | U | U | 4 [unused] "beyond its profile-lookup function" (AG) |
| S18 | U: "runs under a Domain Admin group account" (CL), mechanism and storage not described | U | U | 2p [use] "executes background orchestration tasks" (IW); need "Not stated" |
| S19 | 9 [trust, reach] "trust policy permits a wildcard principal and uses a weak, nonvalidated ExternalId condition" (ET) | U: "credential mechanism is not further specified" (CL) | U | 2p [use] "supports cross-account monitoring data collection" (IW); "observed assumption events are not supplied" (EL) |
| S20 | U: "Kubernetes service-account identity" (CL); token type not stated | U | U | 4 [unused] cluster-admin (AG) vs "Metrics collection from one namespace" (AN) |
| S21 | 9 [store, reach] "plaintext username and password ... anonymous internet users can download" (ET) | U | U | 2p [use] "accessed using a service-account username and password" (IW) |
| S22 | 7p [store, reach] "writes each raw token to a central log database ... readable by all internal IT staff" (ET); "How the service principal itself authenticates is not described" (CL) | 1p [valid] "Each bearer token is valid for one hour" (CL); underlying credential not described | U | 2p [use] "requests a new one as it runs" (CL) |
| S23 | 9 [store, reach] "Code submitted through an external fork can run ... with access to high-privilege deployment secrets" (AG); "symmetric client secret" (CL) | U | U | 2p [use] "runs automated tests" (IW); secret "supports deployment operations" (BC) |
| S24 | 9 [reach] "validated server-side request forgery path ... can return the resulting usable token to an external requester" (ET) | 1 [valid] "active, short-lived ... token" (CL) | U | U: use of the token by the application not stated |
| S25 | U: "credential mechanism is not supplied" (CL) | U | U | 2p [use] "patch-automation identity operates" (IW); need "Not stated" |
| S26 | U: "active database authentication parameters" (CL), mechanism not stated | U | U | 2p [use] "analytics workload runs" (IW); need "Not stated" |
| S27 | U: "Authentication and rotation specifics are not provided" (CL) | U | U | 2p [use] "manages an offsite recovery storage vault" (IW); need "Not stated" |
| S28 | U: "authentication method is not supplied" (CL) | U | U | 4 [unused] "needs only aggregate sums" (AG) |
| S29 | U: the nonexportable keys (CL) are operation keys, not the identity's credential | U | U | 4 [unused] crypto operations (AG) vs "Reading configuration strings" (AN) |
| S30 | U: "credential mechanism is not specified" (CL) | U | U | 4 [unused] whole root zone (AG) vs "Updating dynamic IP routing entries" (AN) |

### 3.3 Override trigger flags

| Flag | Cards |
|---|---|
| LEAK = ext | S05, S21 |
| LEAK = int (variant only) | S03, S22 |
| LEAK = ne (path, retrieval not established) | S02, S15, S23, S24 |
| LEAK = no | all other cards |
| COMP = yes | none. Nearest: S12, S13 (anomaly telemetry), S15 (perimeter detection) |
| DORM-ADM = yes | S08 (dormant via ended contract; Contributor). S06 and S10 are dormant without an administrative role (S06's Storage Blob Data Contributor is a data role, not Contributor) |
| HUMAN = yes | none; ns on all 30 cards |

### 3.4 Overlaps (rule C6)

- S06, S08, S10: one fact, the ended workload or purpose, gives both ownership High and usage 7.
- S15: the perimeter detection gives both exposure 7 and usage 8.
- S23: the same "Access granted" sentence gives exposure 9 and leaves impact U.

## 4. Summary of the coding

| Factor | Known | Partial (p) or range | Unknown |
|---|---|---|---|
| Impact (combined) | 13 single values | 9 bounded ranges (S04, S05, S06, S08, S10, S13, S19, S21, S26) | 8 fully open 1-9 (S02, S07, S09, S11, S15, S20, S22, S23) |
| - privilege part (any of Ctrl, W, R = U) | 18 | | 12 |
| - criticality C | 20 | | 10 |
| - sensitivity S | 7 | | 23 (rarely decisive: the write or control channel sets impact on most cards) |
| Exposure | 14 | 2 (S09, S22) | 14 |
| Age | 6 | 2 (S09, S22) | 22 |
| Ownership | 3 | 0 | 27 |
| Usage | 13 | 15 at 2p | 2 (S07, S24) |

Descriptive facts (no levels computed):
- The cards rarely describe ownership, so 27 of 30 ownership codes are U. Under the guide's "Score
  unknown as at least Medium likelihood", every one of those 27 carries an at-least-Medium
  ownership factor. This follows from the cards plus the guide's rule, not from any output.
- Credential age is unstated on 22 cards.

### 4.1 Hardest calls (each one for the independent coder to check first)

1. **S20 impact 1-9:** cluster-admin (Ctrl yes), but the cluster's tier is not stated, so C = U
   bounds the control channel. Under V-G, C is still U.
2. **S30 Ctrl no:** root DNS authority includes "SAML authentication-portal mappings", but it is
   not identity or access configuration. Impact reaches 9 through W 9 and C 9 anyway.
3. **S29 signing key:** keys that the service can sign with but not export, with no dependency on
   authentication, are not coded as the guide's "holds a signing key trusted by production". Usage
   is coded 4 because the stated need differs entirely from the grant.
4. **S26 and S21:** "allows access" / "grants database access" are not coded as read reach, so
   impact is 1-7 even with regulated data on S26.
5. **S23:** "high-privilege deployment secrets" names no action or system, so impact stays 1-9.
6. **S24 and S19 exposure 9:** non-secret credentials (a metadata-service token; wildcard role
   trust) are scored at the top of High because they are reachable externally. The guide's anchors
   are keyed to static secrets.
7. **S18 exposure U:** untrusted pull-request code reaches the Domain Admin context, but the
   credential's form is not stated. The guide's exposure anchors cannot express this.
8. **S12:** prompt injection ("instructions unrelated to the approved summarization task") is not a
   credential exposure under the guide, so exposure is U. The guide has no factor for agent
   manipulation.
9. **S08 exposure 7 and DORM-ADM:** "shared with a third party" is inferred from the vendor
   context; Contributor is counted as an administrative role.
10. **S07 age 7:** "accepted after its required retirement date" is read as no enforced expiry.
11. **S11 usage 2p:** a 12x token burst is attributed to a malfunction, so the benign rule applies.
    The alternative is 8.
12. **S06, S08 and S10 ownership and usage** from the ended purpose (overlap).

## 5. Limitations

- **Fact:** one AI coder, not blind (section 1). No reliability estimate exists yet.
- **Fact:** within-band points (for example 4 for Medium) and the impact combination rule are
  [opinion]. The guide gives point values only in its worked example.
- **Fact:** the guide calls its rubrics illustrative. The researcher's three-part impact goes beyond
  the guide's anchors in the tier steps (C = 6, 8, 9). V-G isolates this.
- **Fact:** the cards were written for v3's 17 signals. Facts that the NHIMG anchors need (owner
  attestation, rotation dates, credential storage) are often absent, and absence becomes U here.
  This is a property of the cards, not of either model.

