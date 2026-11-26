# Azure lab: design-intent register (minimal version)

Status: **PARTIAL, not committed, not frozen.** Written by the researcher, transcribed by the main session on
2026-11-22. It must be complete and committed before any generated traffic or export (protocol P-063, step order).
Sources: the researcher's statement of 2026-11-22 (access) and Progress Report 4, Appendix E (types, targets,
criticality; SOURCES.md). Research IDs only; Azure resource, table and role names are kept out of the repository.

Researcher's caveat (verbatim in substance): **these are configured permissions reported during setup, not
independently verified effective-access results.** The export is what checks them.

Scope: NHI01, NHI02, NHI06, NHI07, NHI10 (DECISIONS.md, 2026-11-22). Not built and out of scope: NHI03, NHI04,
NHI05, NHI08, NHI09, APP04, APP07. One further service principal named like NHI01 exists outside the design and is
out of scope.

| ID | Type | Target (criticality, Report 4) | Granted access (configured) | Intended (needed) access | Status |
|---|---|---|---|---|---|
| NHI01 | Service principal, client secret | APP06 critical production database (95) | Database-wide read role on APP06 | Read-only access to the critical database | Confirmed configured |
| NHI02 | Service principal, certificate | APP06 critical production database (95) | Read and update on one test table of APP06, through a custom database role | Update controlled test records | Confirmed configured |
| NHI06 | User-assigned managed identity | APP05 secrets vault (95) | Key Vault Secrets Officer on APP05 | Read and update lab secrets | Confirmed configured |
| NHI07 | User-assigned managed identity | APP03 enterprise data lake (80) | Storage Blob Data Reader on APP03 | Read data-lake blobs | Confirmed configured |
| NHI10 | User-assigned managed identity used by an AI agent | APP02 confidential business data (60); controlled APP06 (95) | Attached to APP02. Database-wide read role on APP02's database; read on the one APP06 test table (the table NHI02 updates), through a custom database role. No Azure (ARM) role | Read APP02 business data; read the one APP06 test table for its task | Configured by the researcher 2026-11-22 (time not stated), defined with the main session that day |

Notes (main session, not the researcher's words):
- NHI06: its Azure name says "reader", its canonical name says "officer". The configured role (Secrets Officer)
  matches the stated need to update secrets, so the name is the mismatch, not the grant (Q76; researcher to
  confirm). Secrets Officer also allows deleting secrets, which the stated need does not mention; how that surplus
  scores is a rule question for later, not a register entry.

## Data sensitivity (researcher confirmed 2026-11-22; declared design intent, not the test data actually held)
| Target | Used by | Sensitivity |
|---|---|---|
| APP06 critical production database (payments) | NHI01, NHI02, NHI10 | Regulated (payment data) |
| APP05 secrets vault | NHI06 | Confidential |
| APP03 enterprise data lake | NHI07 | Confidential |
| APP02 confidential business data | NHI10 | Confidential |

## What uses each identity (researcher, 2026-11-22; attachment read by the researcher from Azure that day)
| ID | Used from | Notes |
|---|---|---|
| NHI01 | The researcher's laptop | One fixed location for all calls (a second location would read as credential sharing) |
| NHI02 | The researcher's laptop | As NHI01 |
| NHI06 | APP02 App Service (user-assigned, attached) | Shares the host with NHI07 and NHI10 |
| NHI07 | APP02 App Service (user-assigned, attached) | Shares the host with NHI06 and NHI10 |
| NHI10 | APP02 App Service (user-assigned, attached) | Shares the host with NHI06 and NHI07 |

Each managed identity is attached to one host only (no multi-attachment). One host holding three identities is
recorded as designed; it is not credential reuse.

## Conditions built in on purpose (researcher, 2026-11-22)
| ID | Condition |
|---|---|
| NHI01 | Long-lived client secret, treated as permanent (OWASP NHI7). Declared; the export reads the actual dates |
| NHI02 | None |
| NHI06 | None |
| NHI07 | **Dormant** (no use planned; left out of generated traffic so it stays unused) |
| NHI10 | None (its controlled access to APP06 is intended, not a flaw) |

## Ownership and activity (researcher, 2026-11-22; declared, to be compared with what the export shows)
| ID | Owner | Active |
|---|---|---|
| NHI01 | Has an owner | Active |
| NHI02 | Has an owner | Active |
| NHI06 | Has an owner | Active |
| NHI07 | No owner | Dormant |
| NHI10 | No owner | Active |

Main-session notes: (a) these are declared values; where the export shows otherwise (for example credential dates
or owner records), the difference is reported as a declared-versus-observed finding, not corrected; (b) Entra has
no native owner field for a managed identity (protocol section 4: tags or RBAC only), so NHI06's owner can only be
seen if it is recorded as a tag or similar; otherwise telemetry shows it as missing.

## Target criticality (researcher declared 2026-11-25, before the export)
Declared tier under Report 5 Appendix A8's D6.1 table. Report 4's illustrative values are kept for reference only; they
are not scores (Report 5).
| Target | Declared tier | D6.1 | Report 4 value (reference only) |
|---|---|---|---|
| APP06 critical production database | Tier 1 | 75 | 95 |
| APP05 secrets vault | Tier 1 | 75 | 95 |
| APP03 enterprise data lake | Tier 1 | 75 | 80 |
| APP02 confidential business data | Tier 2 | 50 | 60 |

## Asset consequence (researcher declared 2026-11-25, before the export)
Declared under Report 5 Appendix A8's D6.2 table (SPEC_v3 revision at 75).
| Target | D6.2 | Reason |
|---|---|---|
| APP06 critical production database | 75 | Regulated payment data |
| APP05 secrets vault | 50 | Loss stops every service that reads its secrets |
| APP03 enterprise data lake | 50 | Loss is a sustained outage of the workflows that rely on it |
| APP02 confidential business data | 50 | Loss is an outage of that business service |

## Status
All register rows filled 2026-11-22. Next: the researcher reviews this file; then it is committed before any
generated traffic or export (protocol step order).
