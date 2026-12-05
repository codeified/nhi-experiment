# Handoff: java-implementer, lab parser rulings from the pre-parse critique (2026-11-26)

## Done (not committed)
- Q129 (Accepted 2026-11-25): `LabExtractor.d61()/d62()` take the highest value over every declared target of an identity. The declared file keeps the primary target in the existing fields and lists further targets in an optional `additional_targets` array (each with `target`, `criticality_tier`, `data_sensitivity`, `asset_consequence`). `DeclaredInputs.Identity.allTargets()` returns them. Absent array = old single-target behaviour (all existing tests unchanged).
- Asset consequence ruling (Accepted 2026-11-25): new optional declared field `asset_consequence` per target. `lab-rules-draft.json` gains `d62_declared_scores: [50, 75]` (only the ruled values 50 and 75 score; any other declared value is raw, not scored). The category table (regulated = 75) is unchanged; per target the score is the larger of the category score and the allowed declared value.
- Critique issue 4: new `LabShapedPreParseTest` (lab-shaped synthetic export, five identities, built roles, catalog-query records, declared inputs transcribed from the two registers). Asserts D4.1 = 50 all five; D4.3 = 25 NHI06, 0 others; D6.1/D6.2 = 75/75 NHI01, NHI02, NHI10; 75/50 NHI06, NHI07; catalog class "observed (researcher catalog query)" (also kept in the telemetry-only view); parser D4.1/D4.3/D6.1/D6.2 equal the intent-card cells; NHI10 APP02 + APP06 = 75/75 in either target order (APP02 alone = 50/50); an unruled declared value (40) is not scored. No declared file exists inside the repository outside templates, the fixture and `local/`; a test fails if one appears. **The researcher's real declared file (outside the repository) must be checked against this test's DECLARED text, especially NHI10 (Q129 targets), NHI06 and NHI07 `asset_consequence` 50, and the `needed_actions`/`needs_sensitive_read` fields, before the parse.** The test fixture reuses fixture telemetry; identity types in it are the fixture's, so only role, grant and consequence cells are asserted.
- Issue 6: `results/2026-11-25-azure-lab-intent-predictions/run.json` has one added `commit_note` key (committed in 816c7ee). No value or hash changed.
- Issue 7: `scripts/azure-export/templates/declared.example.json` NHI01 `needed_actions` = ["read"]; the template also shows `asset_consequence` and `additional_targets`.
- Not changed: issue 3 (declared sensitivity via catalog `sensitive_read` in the telemetry-only view) and issue 5.

## Intent-card predictions
Unchanged. `lab-intent-cards-draft.json` untouched (SHA-256 still 23033bcc...5cfc, equal to `run.json`); `LabModelRunner` reads only it. The change is on the export parser side: parser D6.2 on NHI06 and NHI07 now gives 50, matching the intent cards (previously unscored). No intent-card cell changes.

## Tests
Full suite with IntelliJ's Maven (`mvn -o clean test`): 408 pass, 0 fail (was 403 before this task plus the recorded count; 5 new in `LabShapedPreParseTest`).

## Files changed
`src/main/java/com/nhi/experiment/azure/{DeclaredInputs,LabExtractor,RuleSet}.java`, `src/main/resources/azure/lab-rules-draft.json`, `src/test/java/com/nhi/experiment/azure/LabShapedPreParseTest.java` (new), `scripts/azure-export/templates/declared.example.json`, `results/2026-11-25-azure-lab-intent-predictions/run.json`, this note.

## For the critic
Check: the max rule when a target has a tier but another has none; the choice of `asset_consequence` as field name and `[50, 75]` as the allowed set (my reading of "Report 5 A8 D6.2 table with the SPEC_v3 revision"; only values the ruling names are allowed); that `d4.1` still uses the primary target's sensitivity only for the "declared sensitive" test (not changed, not part of Q129 as written).

## Open questions
- Issue 3 awaits the researcher's ruling. Should D4.1's declared-sensitivity test also consider additional targets? Not changed.
