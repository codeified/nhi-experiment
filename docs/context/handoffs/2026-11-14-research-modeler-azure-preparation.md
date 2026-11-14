# Research-modeler: Azure preparation (design-intent register, extraction rules) (2026-11-14)

## What was done
- Filled `docs/research/azure-design-intent-register.md` (stub from the main session). Preparation only: no Azure
  connection, no lab values, no model run.
  1. Register template: header, field definitions F1-F18, signal-table columns (intended raw quantity, intended score,
     intent-card code, evidence class declared / configured / generated traffic, expected source), criticality step
     rule (proposed for Q77), worked example for a fictitious identity with placeholders, ten blocks NHI01-NHI10 with
     inventory facts for confirmation only, extra fields for NHI06 (Q76) and NHI09 (credential type).
  2. Extraction rules per signal: source and field, raw quantity, score status (SPEC anchor / S01-S30 convention /
     raw, not scored), provenance under P-064, script test cases; common definitions (identity join, window,
     coverage test, success filter); cross-cutting tests (no rule returns A, etc.).
  3. Pseudonymisation (fields, HMAC-SHA-256 with domain separation, key outside the repository, fingerprint, leak
     check) and a dated pre-snapshot checklist with proposed independence wording (Q73).
  4. Researcher inputs in order.
- Read seven more Microsoft Learn pages; resolved two protocol UNCONFIRMED points (certificate dates on
  keyCredentials; MI table has an IPAddress column, population still UNCONFIRMED).

## Files changed
- `docs/research/azure-design-intent-register.md` (filled)
- `docs/context/OPEN_QUESTIONS.md` (appended "Azure preparation" block, Q88-Q93)
- `docs/context/SOURCES.md` (7 rows, STD vendor documentation)
- `docs/context/STATE.md` (one dated line, Research section)
- this note

## Decisions proposed
- None in DECISIONS.md (main session records decisions). Proposed content awaiting the researcher: the register
  template, criticality step (Q77), extraction rules, pseudonymisation and checklist (Q79), Q88-Q93.

## Sources added
- Graph keyCredential, federatedIdentityCredential, appRoleAssignment, list SP owners; Azure Monitor AuditLogs and
  AADManagedIdentitySignInLogs tables; ARM Role Assignments List For Scope.

## Next agent
- Researcher: inputs in the order of section 4 of the register file (Q73 first).
- Independent critic: review the extraction rules and the Q89 reading before freezing.
- java-implementer (after the register is committed): build intent cards and run mechanical predictions; later build
  the extraction script against the section 2 tests. Not before the researcher's go-ahead.

## Open questions
- Q73, Q79, Q74, Q77, Q78 with Q88 and Q90, Q89, Q91, Q80, Q93, Q92 (priority order).
- Still UNCONFIRMED: SQL audit field names; credential-change audit activity names; UMI attachment and UMI federated
  credential sources; public-network-access property names; leaked-credential detection export path; directory-role
  read; owner accountEnabled; signInAudience; whether MI sign-in IP is populated.
