# Handoff: independent-critic, pre-parse role-table check (2026-11-26)

**Reviewed:** the Azure lab role-to-class table (`src/main/resources/azure/lab-rules-draft.json`), the parser code
that applies it (`LabExtractor`, `ExportSnapshot`, `DeclaredInputs`, `RuleSet`), `RoleTableTest`, `IntentCardsTest`,
the declared-inputs template, the lab register, and `results/2026-11-25-azure-lab-intent-predictions/`. Checked
against DECISIONS.md 2026-11-24 and 2026-11-25. The targeted tests pass. A throwaway probe on the synthetic fixture
ran from the scratchpad and is not in the repository. No Azure access and no raw export.

**Critique:** `docs/critique/2026-11-26-critique-lab-role-table-preparse.md`

**Top items:**
1. Q129 is not implemented in the parser. NHI10's D6.1/D6.2 = 75 holds only if the declared file is filled in by
   hand with APP06's tier and category. Filled in from APP02, the probe gives 50 and unscored.
2. `d62_category_scores` has no entry that gives D6.2 = 50. NHI06 and NHI07 would be unscored on export cards but are
   50 on the intent cards, a parser artefact.
3. The catalog record's `sensitive_read` flag brings declared sensitivity into the telemetry-only view without a
   label. NHI01 and NHI10 keep D4.1 = 50 there; NHI07 does not.
4. The D4.3 results (and NHI07's D4.1) depend on declared fields in the real declared file, which is outside the
   repository and could not be checked. The fixture's `needs_sensitive_read: false` would give 50 if copied.

**Pass/fail:** D4.1 = 50 passes for all five, and D4.3 (25 for NHI06, 0 for the others) passes; both hold only if
the declared file is correct. The catalog evidence class passes. Unlisted roles pass: they are flagged and left as a
floor, never scored silently. NHI10's D6.1/D6.2 fails as code and passes only through hand transcription. The intent
predictions are consistent with the parser except for NHI06 and NHI07 D6.2. The intent-card and register hashes
match `run.json`.

**Resolved:** none (this is the first critique of the lab table).

**Proposals and questions added:** none. The brief forbade editing DECISIONS.md and OPEN_QUESTIONS.md. Item 3 states
a suggested question for the researcher in the critique.

**Next:** for java-implementer, with the researcher's go-ahead: a Q129 parser test or pre-parse assertion, the D6.2 =
50 path, and a lab-shaped synthetic pre-parse test that uses the real declared file's hash. For the researcher: a
ruling on item 3. For research-modeler: nothing blocking.
