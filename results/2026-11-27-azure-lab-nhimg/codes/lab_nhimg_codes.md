# NHIMG factor codes for five Azure lab cards (L01, L02, L06, L07, L10), two views

_Research-modeler, 2026-11-27._

**Status and disclosures (facts):**
- **First-pass and provisional**, the same standing as the S01-S30 first pass (researcher ruling
  2026-11-27, "NHIMG lab coding"). The codes are coded straight from the card facts against the
  guide's factor definitions, with no crosswalk from the 17 signals (P-026).
- **The coder is a repository agent** (the research-modeler), not an independent human coder. This
  is a deviation from P-063(e).
- **The coder is not blind to the extraction.** The fact cards were written from the extraction
  cells, so the coding is not independent of them. In this task I did not see any model output,
  signal score or prediction. I read only rubric sections 1-2 (and the section-3 table layout, not
  its codes), section 1 of `nhimg-model.md`, and the two card files.
- Card SHA-256, checked before coding (both match the values given in the task):
  - `fact-cards/lab_fact_cards_telemetry_plus_declared.md`:
    `10f47cac4d52bb2d6d91133c25897b030ebdbf9a777597627295cb2b31dd161c`
  - `fact-cards/lab_fact_cards_telemetry_only.md`:
    `854af08e66701dd8424c6aca9742b953f9d47f6ef6bcf7830c2aeb3094b629f0`
- Rubric: `docs/research/nhimg-card-scores.md` sections 2.0-2.7, frozen. SHA-256
  `1b22fd17570f52ddf6be60f68d8405530ed41e33cf9a2ae4843d173aa0b8bb6c`. I recomputed it from the file
  and it matches the value in section 2.8 (cited by P-029). I did not change the rubric.
- I coded each view from its own card text only. I ran no model.
- Machine-readable copy: `lab_nhimg_codes.csv` (view, card, factor, code, justification; 140 rows).

Notation: Ctrl / W / R = privilege part; C = criticality; S = sensitivity; U = Unknown; p = floor;
inf = inference (rule C4). Impact = `low-high` (rubric 2.1). Field abbreviations follow rubric 2.0,
plus Ownership (the card's Ownership field).

## 1. View: telemetry plus declared

### 1.1 Impact: three parts and combined score

| Card | Privilege part: code and card text | C: code and card text | S: code and card text | Impact |
|---|---|---|---|---|
| L01 | Ctrl no, W 0, R 7: "holds a database grant ... Actions the grant allows: read" (AG) | U: "Declared tier: Tier-1" but "Environment: not specified in the export" (BC) | 7: "Declared data category: regulated or highly sensitive" (BC); "marks the grant as reading sensitive data" (AG) | 7 |
| L02 | Ctrl no, W 7, R 7: "database grant ... Actions the grant allows: read, update" (AG) | U: "Declared tier: Tier-1"; "Environment: not specified" (BC) | 7: "regulated or highly sensitive" (BC); "reading sensitive data" (AG) | 7 |
| L06 | Ctrl no, W 7, R 7: "Key Vault Secrets Officer on 1 resource, APP05, at resource scope ... delete, read, update" (AG) | U: "Declared tier: Tier-1"; "Environment: not specified" (BC) | 5: "Declared data category: confidential" (BC); the role acts on secrets (inf, C4a) | 5-7 |
| L07 | Ctrl no, W 0, R 7: "Storage Blob Data Reader on 1 resource, APP03, at resource scope ... read" (AG) | U: "Declared tier: Tier-1"; "Environment: not specified" (BC) | 5: "Declared data category: confidential" (BC) | 5 |
| L10 | Ctrl no, W 0, R 7: "database grant ... Actions the grant allows: read" (AG) | U: "APP02 (primary): Tier-2"; "Second target ... Tier-1"; "Environment: not specified" (BC) | 7: "Second target (APP06 in the target list): Tier-1, regulated or highly sensitive" (BC); "Targets listed: APP02 and APP06" (ET) | 7 |

### 1.2 Likelihood factors

Format: `score [deciding part] "card text" (field)`.

| Card | Exposure | Age | Ownership | Usage |
|---|---|---|---|---|
| L01 | 4p [mech, store] "Active credential types configured: secret"; "Where the secret value is stored: not specified" (CL) | 4 [valid] "Longest credential lifetime: 180 days; no credential is without an expiry"; "Oldest active credential age ...: 58 days" (CL) | 7 [owner] "Owner records in the directory: 0 (enabled owners: 0)" | 2p [use] "7 sign-in rows over 2 active days"; "days since last successful sign-in: 0" (OB); need "read" = grant "read" (AN, AG); p: "No anomaly or detection source is in the export" (OB) |
| L02 | 4p [mech, store] "certificate and secret"; "used to sign in ...: secret"; "stored: not specified" (CL) | 4 [valid] "Longest credential lifetime: 365 days; no credential is without an expiry"; "58 days" (CL) | 7 [owner] "Owner records in the directory: 0" | 2p [use] "6 sign-in rows over 2 active days"; "0" days since last sign-in (OB); need "read, update" = grant (AN, AG); p: no anomaly source (OB) |
| L06 | 1p [mech, reach] "user-assigned managed identity" (IW); "no owner-held credential or secret is configured" (CL); p: "leak status is not specified" (ET) | 1 [valid] "the platform manages the credential" (CL) | 7 [owner] "Owner tag on the identity resource: absent" | 4p [use, unused] "Sign-in log rows: 2"; "Key Vault log rows: 3" (OB); need "read, update" (AN) narrower than "delete, read, update" (AG); p: no anomaly source (OB) |
| L07 | 1p [mech, reach] managed identity (IW, CL); p: leak status not specified (ET) | 1 [valid] managed identity (CL) | 7 [owner] "Owner tag ...: absent" | U "sign-in log rows: 0"; "whether the identity was used before then is not specified" (OB) |
| L10 | 1p [mech, reach] managed identity (IW, CL); p: leak status not specified (ET) | 1 [valid] managed identity (CL) | 7 [owner] "Owner tag ...: absent" | 2p [use] "sign-in log rows: 3 across 2 active days"; "0" days since last sign-in (OB); need "read" = grant "read" (AN, AG); p: "Agent tool-call logs are not in platform telemetry"; no anomaly source (OB) |

### 1.3 Override trigger flags

| Flag | Cards |
|---|---|
| LEAK = ext / int / ne | none. All five are **no**. Each card says "leak status is not specified in the export" and states no leak location or path. The rubric has no U value for LEAK |
| COMP = yes | none ("No anomaly or detection source is in the export") |
| DORM-ADM = yes | none. L07 has usage U, not dormant, and no administrative role. The rest are in use |
| HUMAN = yes | none; ns on all five. L01, L02: "Interactive user-agent check: not evaluated". L10: "Human use through the agent application is not visible in platform telemetry" |

## 2. View: telemetry only

### 2.1 Impact: three parts and combined score

| Card | Privilege part: code and card text | C: code and card text | S: code and card text | Impact |
|---|---|---|---|---|
| L01 | Ctrl no, W 0, R 7: "holds a database grant ... Actions the grant allows: read" (AG) | U: "Declared tier ... removed in this view. Environment: not specified" (BC) | U: "declared data sensitivity [is] removed in this view" (BC) | 1-7 |
| L02 | Ctrl no, W 7, R 7: "database grant ... read, update" (AG) | U (BC as L01) | U (BC as L01) | 1-7 |
| L06 | Ctrl no, W 7, R 7: "Key Vault Secrets Officer on 1 resource, APP05, at resource scope ... delete, read, update" (AG) | U (BC as L01) | 5 inf: the role "Key Vault Secrets Officer" acts on vault secrets (C4a); declared sensitivity removed | 5-7 |
| L07 | Ctrl no, W 0, R 7: "Storage Blob Data Reader on 1 resource, APP03 ... read" (AG) | U (BC as L01) | U (BC as L01) | 1-7 |
| L10 | Ctrl no, W 0, R 7: "database grant ... read" (AG) | U (BC as L01) | U (BC as L01) | 1-7 |

### 2.2 Likelihood factors

| Card | Exposure | Age | Ownership | Usage |
|---|---|---|---|---|
| L01 | 4p [mech, store] as view 1 (CL text identical) | 4 [valid] as view 1 | 7 [owner] "Owner records in the directory: 0" | 2p [use] "7 sign-in rows over 2 active days" (OB); "Declared need: removed in this view" (AN); p: no anomaly source |
| L02 | 4p [mech, store] as view 1 | 4 [valid] as view 1 | 7 [owner] "Owner records in the directory: 0" | 2p [use] "6 sign-in rows over 2 active days" (OB); need removed (AN); p: no anomaly source |
| L06 | 1p [mech, reach] managed identity; leak status not specified | 1 [valid] | 7 [owner] "Owner tag ...: absent" | 2p [use] "Sign-in log rows: 2"; "Key Vault log rows: 3" (OB); need removed (AN), so no stated excess; p: no anomaly source |
| L07 | 1p [mech, reach] | 1 [valid] | 7 [owner] "Owner tag ...: absent" | U "whether the identity was used before then is not specified" (OB) |
| L10 | 1p [mech, reach] | 1 [valid] | 7 [owner] "Owner tag ...: absent" | 2p [use] "sign-in log rows: 3 across 2 active days" (OB); need removed (AN); p: tool-call logs not in telemetry; no anomaly source |

### 2.3 Override trigger flags

The same as view 1: LEAK no, COMP no, DORM-ADM no and HUMAN ns on all five cards. The card text
behind them is identical in both views.

### 2.4 Differences between views (fact, follows from the codes)

- Impact: L01, L02 and L10 go from 7 to 1-7, and L07 from 5 to 1-7, because S becomes U. L06 stays
  at 5-7 because S comes from the role name (C4a), not from the declared category.
- Usage: L06 goes from 4p to 2p because the declared need is removed, so no excess is stated.
- Exposure, age, ownership and the flags do not change.

### 2.5 Overlaps (rule C6)

- L06, view 1: the role "Key Vault Secrets Officer ... delete, read, update" gives W/R, part of S
  (inf), and the excess for usage 4p (together with the declared need).
- No other overlaps.

## 3. Hardest calls (for an independent coder to check first)

1. **C = U despite declared tiers** (all cards, both views). Each card in view 1 states a tier
   (Tier-1, or Tier-2 for L10's APP02) but also says "Environment: not specified in the export". The
   rubric's C points rest on environment, and "U: the environment is not stated" [opinion: literal
   reading]. The alternative is to read Tier-1 as production, giving C 8. This holds only
   where the tier is stated, which is view 1. There it changes only L06: 5-7 becomes 7. In view 2 the
   tier is removed, so C stays U. Cards with W 0 (L01, L07, L10) would be unchanged in any case.
2. **R 7 for "a database grant"** (L01, L02, L10). I read the grant as database-level reach, a whole
   database [opinion]. The card does not say whether the grant is on the database or on a subset
   (schema or table). With R U instead, L01 and L10 in view 1 become 1-7, and L02 in view 1 becomes
   1-7 as well, because its C is U.
3. **S 7 for "regulated or highly sensitive"** (L01, L02, L10 in view 1). The category is
   disjunctive. Rubric point 7 needs regulated data ("or similar"), and point 5 is sensitive but not
   stated as regulated. I took the top declared class as 7 [opinion]. With S 5, L01 becomes 5,
   L02 5-7 and L10 5.
4. **L10's grant target.** The access-granted field does not say which target (APP02 or APP06) the
   database grant is on. Business consequence lists both, and I used the worst listed target (APP06,
   S 7). If the grant is on APP02 only, S is 5 and impact is 5 (view 1).
5. **Age 4, not 4p** (L01, L02). The rubric text gives 4p when "rotation date is not stated", and
   the card says "Rotation history ... not specified". But "no credential is without an expiry" and
   the oldest active credential is 58 days old, which rules out the 7 state. So the C2 floor meaning
   does not apply [opinion]. The literal-text alternative is 4p.
6. **Usage U for L07, not 7.** No sign-in rows appear, but the log covers less than 1 day and the
   card says use before then "is not specified". I did not treat that as observed dormancy. Coding 7
   would not trigger DORM-ADM, because the role is a reader.
7. **p from missing sources** (C2). Usage is 2p or 4p because "No anomaly or detection source is in
   the export". Managed-identity exposure is 1p because "leak status is not specified". Both apply
   C2 to the absence of a source, not to a stated gap in the card's own facts [opinion]. Without
   them, usage would be 2 where need equals the grant, and exposure 1.
8. **L06, S 5 in the telemetry-only view.** This comes from the role name, an inference allowed by
   rule C4a: Secrets Officer acts on secrets, which are sensitivity point 5. The declared sensitivity
   is removed in this view. Reading the rule more narrowly gives S U, and L06 in view 2 then becomes
   1-7.
9. **Ownership 7 from "Owner records in the directory: 0"** (L01, L02). I read this as "no owner is
   identified". Directory owner records may not be the only place an owner is recorded. The full view
   names no declared owner either.
10. **LEAK = no where leak status is "not specified".** The rubric has only ext, int, ne and no. I
    chose no ("none stated"). Every card says outright that leak status is not specified.
