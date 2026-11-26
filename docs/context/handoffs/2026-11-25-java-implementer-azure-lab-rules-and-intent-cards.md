# Handoff: Azure lab extraction rules and intent cards (java-implementer, 2026-11-25)

## Status
Implementation done and tested (398 tests pass, 0 failures). **The intent-card run was not performed**: one field is open (Q129, NHI10's D6.1 and D6.2), and the task said to stop and report before running. Nothing is committed. No results folder exists. No Azure connection; research IDs only.

## What was done
1. **Window rule** (Accepted 2026-11-24/25). `LabExtractor.window(source)` replaces the all-or-nothing coverage test. Window start = max(T-W, earliest record, T-retention). Shortened if the start is later than T-W plus the 1-day slack. A table with unknown retention, no rows, or no record within a day of T still has no window (cell M). The shortened window is stated as a card finding (`window: ...`) and on each cell that reads the table (`window_days_by_shortened_source`). D3 cells reading a shortened table carry `short_window = true`. D2.3: no use in a window under 30 days is scored 25 (S, declared source) only when the declared input `expected_cadence = regular` (NHI07 ruling); window under 1 day, or no declared cadence, leaves it an unscored floor. Full window: unchanged (unscored floor).
2. **Role-to-class table** (`lab-rules-draft.json`, `RuleSet.RoleClass`). Added `data_read` and `actions` fields. A data-read role counts as a sensitive read when the declared sensitivity of its target (the identity's primary target) is confidential or regulated, so Storage Blob Data Reader on a confidential target gives D4.1 = 50. Secrets Officer (C2, secret values) gives 50. D4.3 = 25 when the role's actions at the highest class are not all inside the declared `needed_actions` (Secrets Officer: read, update, delete versus need read, update). A role not in the table is flagged `ROLE-REVIEW` (pseudonymised label), D4.1 stays a floor, nothing is scored silently. Credential-change activity list emptied; D1.2 reads credential dates only.
3. **Intent cards**: `src/main/resources/azure/lab-intent-cards-draft.json` (L01, L02, L06, L07, L10), each cell with `basis` and `source`.
4. **Runner**: `LabModelRunner` (v3, v2 X1 shared, weighted-average, privilege-only, worst-case). It refuses to run while any cell is OPEN.

## Files changed
Code: `src/main/java/com/nhi/experiment/azure/{LabExtractor,RuleSet,DeclaredInputs,LabCell}.java` (edited), `LabModelRunner.java` (new). Data: `src/main/resources/azure/lab-rules-draft.json`, `src/main/resources/azure/lab-intent-cards-draft.json` (new), `scripts/azure-export/templates/declared.example.json`. Tests: `ShortWindowTest` (10), `RoleTableTest` (5), `LabModelRunnerTest` (3), `IntentCardsTest` (4) new; `LabExtractionTest` and `ReplayTest` updated; `src/test/resources/azure-fixtures/rules-with-audit-activities.json` new. Context: `STATE.md` (Implementation), `OPEN_QUESTIONS.md` (Q129-Q133).

## Decisions implemented
The Accepted entry of 2026-11-25 and its rulings: window shorter than configured; NHI07 expected cadence; role-to-class table; credential-change audit events (option B); signals the register does not mention; timestamps as offsets; target criticality; asset consequence; D1.1, D4.1, D4.3 rulings. No model, SPEC_v3 or S01-S30 change.

## Tests
398 pass (was 376). Changed expectations, each worked by hand: L01 and L02 D1.2 R* to S* (dates only, audit not read); DG2 and DG5-7 (the audit log is no longer read, so removing it changes nothing and no rotation count exists); fixture SQL table (11-day history) is now a shortened window, not missing, and its message was updated. New verification: the runner's v3 predictions equal `expected_outputs.json` on all 60 rows.

## What the critic should check
- The window rule readings in Q133 (retention-limited window; the cadence input).
- The "any contributing source is shortened" reading for the D3 flag (a cell mixing full and shortened tables is flagged).
- The role table entries against the rulings; the actions lists are my reading of the built-in roles.
- The derived scores (Q130, Q132) against Report 5 A8.

## Open questions
Q129 (blocks the run), Q130, Q131, Q132, Q133 in `OPEN_QUESTIONS.md`.

## Update after Q129 (same day)
Q129 answered (highest value among targets): NHI10 D6.1 = D6.2 = 75 (test `nhi10TakesTheHighestValueAmongItsTargets`). Run done: `results/2026-11-25-azure-lab-intent-predictions/` (source commit d2c7012, tree dirty, not committed). 398 tests pass; v3 60/60. Model mapping: v3; v2 = Report 5 model (Arm 0) via X1 shared; weighted-average = equal-weight; privilege-only; worst-case. Guide-based not run (needs card codes for lab cards; coding is a research step). Telemetry-only view not run (empty by construction). Q130-Q133 still open.

## Update: Q131 option C implemented
`DeclaredInputs.databaseGrant`; `LabExtractor` uses it when a SQL target leaves the in-database part unread; label "declared (database grant not observed)"; telemetry-only view drops it (existing floor rule: range [floor of observed roles, 100], unscored if the floor class has no ruled score). Test `declaredDatabaseGrantStandsInAndIsRemovedInTheTelemetryOnlyView`. 399 tests pass; run folder regenerated byte-identical.

## Update: catalog check
`DeclaredInputs.catalog_check` (date once, per-identity offset hours), `LabSource.CATALOG`; priority over the declared stand-in; kept in DG9; DECLARED-VS-OBSERVED finding when it differs. Three tests in `RoleTableTest`. 402 tests pass; intent-card outputs byte-identical.

## Update: Q132 option A
Owner/active cells relabelled S0 to A on the intent cards; predictions folder regenerated; lab_predictions.csv identical; 403 tests pass.
