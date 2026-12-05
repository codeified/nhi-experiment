# Research-modeler: Azure lab protocol (2026-11-14)

## What was done
- Proposed how the researcher's personal Azure lab enters the study, as a pre-registered protocol (P-063) with an
  evidence-coding convention for telemetry-derived cards (P-064). Both Proposed; nothing marked Accepted.
- Evaluated the four suggested uses. Kept, with changes: observability map (primary); planted conditions as
  signal-value truth with matched twins (not risk truth); degradation by replay on one frozen snapshot (one real
  switch-off only as a confirmation); "held-out cards" renamed lab cards (test-only, never pooled, not held out).
  Added: coder accuracy against a known extraction. Dropped: "planted high-risk ranks top" as a primary outcome;
  any real credential leak.
- Built the signal-to-telemetry map for the 17 signals by identity type from Microsoft documentation read on
  2026-11-14; unverified points marked UNCONFIRMED.
- Stated structural predictions before any extraction; set the minimal version.
- The protocol file `docs/research/azure-lab-protocol.md` was not created (new research files were blocked for this
  agent before); the full text is in the report to the main session.
- No agent connected to Azure; no credentials requested; nothing extracted; no model run; no Java, data or output
  changed. Azure resource names were kept out of repository files (research IDs only).

## Files changed
- `docs/context/DECISIONS.md` (P-063, P-064)
- `docs/context/OPEN_QUESTIONS.md` (Q73-Q84, plain-language section with glossary)
- `docs/context/SOURCES.md` (17 Microsoft Learn rows, type STD vendor documentation; AI-assisted pages marked)
- `docs/context/STATE.md` (Research and Model sections)
- this note

## Decisions proposed
- P-063 (lab protocol and minimal version), P-064 (provenance convention for lab cards).

## Sources added
- Microsoft Learn pages on Entra sign-in logs (SP, MI), Azure Monitor sign-in tables, Entra retention, access and
  licensing, log integration, Workload ID FAQ, ID Protection for workload identities, Activity log, Key Vault
  logging, Blob storage log reference, Azure SQL auditing, Log Analytics retention, Graph passwordCredential and
  SP sign-in activity, Azure DevOps service connections and auditing, Entra Agent ID logs.

## Next agent
- Researcher: answer Q73-Q80 (blocking for the minimal version), in order; mark statuses.
- Main session: save the protocol text to `docs/research/azure-lab-protocol.md`.
- After answers: researcher writes and commits the design-intent register; java-implementer runs the models on the
  intent cards and commits the outputs with hashes **before** the snapshot; then the extraction rules and the
  pseudonymisation script are frozen and committed; only then the researcher takes the snapshot.
- Independent critic: review P-063 before the register is committed.

## Open questions
- Q73-Q84 (priority order). Links: Q14 and Q35 (anchor text), Q21 (coder pool), Q4 and Q51 (any expert round on
  lab cards).
