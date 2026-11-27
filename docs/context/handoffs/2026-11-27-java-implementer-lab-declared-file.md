# Handoff: java-implementer, Azure lab declared-inputs file (2026-11-27)

## Done (nothing committed; no Java, test, spec or decision change)
- Wrote `/Users/vinit.khera/nhi-lab-private/declared.json` (outside the repository, research IDs only, no Azure names, IDs or secrets), schema `nhi-lab-declared-v1`, transcribed from `docs/research/azure-lab-register.md` and the Accepted lab rulings (Q129, Q130, Q131 as amended, Q132, Q133; 2026-11-24/25/26). The mapping file, traffic ledger, export folders and `scripts/azure-export/local/` were not opened. The parser was not run on the export.
- `register_commit` = `816c7ee` (abbreviated). Full hash of the last commit that changed the register: 816c7eef323c1e340d27093ac7e3ebed185d0c17. The abbreviation is deliberate: `LeakCheck` rejects any 30+ character base64-like run that is not a SHA-256 (64 hex), and the manifest echoes `register_commit`. A 40-character hash would have blocked the parse (found by running the lab-shaped helper on a scratch copy).
- `docs/research/azure-design-intent-register.md` is the blank template; the filled register is `azure-lab-register.md`. Both were read.

## Values per identity
| ID | type | primary target (tier, asset consequence) | required class / actions | database_grant and catalog_check | other |
|---|---|---|---|---|---|
| NHI01 | SPS | APP06 (Tier-1, 75), regulated | C1, read | C1, sensitive_read, [read] | |
| NHI02 | SPC | APP06 (Tier-1, 75), regulated | C2, read+update | C2, sensitive_read, [read, update] | |
| NHI06 | UMI | APP05 (Tier-1, 50), confidential | C2, read+update | none (ARM role) | workload APP02 |
| NHI07 | UMI | APP03 (Tier-1, 50), confidential | C1, read | none (ARM role) | workload APP02; expected_cadence regular |
| NHI10 | AGT | APP02 (Tier-2, 50), confidential; additional_targets APP06 (Tier-1, regulated, 75) | C1, read | C1, sensitive_read, [read] (one record covers both databases) | workload APP02 |
All five: needs_escalation false, needs_sensitive_read true, criticality_number null (Report 4 values 95/80/60 are reference only, not scores). NHI01/NHI02 workload null (used from the laptop; no research-ID workload). catalog_check date 2026-11-25 for NHI01, NHI02, NHI10 (the register's catalog query found the grants match). `database_grant` is also filled for those three as the Q131 fallback; it equals the catalog record.

## Lines the researcher must fill
Three lines in `catalog_check.identities` (NHI01, NHI02, NHI10), each reading `"offset_hours_before_cutoff": <FILL: hours before cut-off>`. Replace the whole `<FILL: ...>` token with a number (hours the catalog query was taken before the export cut-off; the tests use positive values such as 12). The placeholder is unquoted on purpose: `DeclaredInputs`/`Json.integer` turns a non-numeric quoted string into null and skips it silently (offset just missing from the card), whereas the bare token is invalid JSON and fails the load loudly ("Invalid JSON ... position 3166"). Nothing else needs filling.

## Check against the pre-export intent cards (results/2026-11-25-azure-lab-intent-predictions/)
- D6.1/D6.2 declared values: identical for all five (75/75 NHI01, NHI02, NHI10; 75/50 NHI06, NHI07; NHI10 = max over APP02 50/50 and APP06 75/75).
- D4.1/D4.3: on a lab-shaped synthetic export (the `LabShapedPreParseTest` helper, scratch copy with a numeric offset), this file gives D4.1 = 50 for all five; D4.3 = 25 NHI06, 0 for the others; D6 as above; all equal to `card_cells.csv`. Verification, not validation.
- D2.2/D2.3 (owner, activity) and D1.2 are not declared-file fields; intent-card values for them (NHI07/NHI10 no owner = 50, NHI07 D2.3 = 25) come from the register and are produced on the export side.
- Differences, reported not resolved: (1) NHI02 type. Register says certificate (SPC, as written in the file); the intent card D1.1 = 50 reads "client-secret service principal" and DECISIONS records a client secret added 2026-11-24. The parser takes the type from telemetry and will add a "declared type differs" finding if it sees SPS. (2) The intent cards do not use `criticality_number` (null here); consistent.

## Transcription inferences for the researcher to confirm (not in the register as words)
- `required_class` C1/C2/C1/C2/C1 and `needs_escalation` false: derived from the register's "intended access" wording and SPEC classes (C1 bounded read, C2 data-plane modify).
- NHI02 `needed_actions` read+update (register says "update controlled test records"; the Accepted gap ruling needs read included for D4.3 = 0).
- `needs_sensitive_read` true for all five (needs reading data the register classes as regulated or confidential). Setting it null gives the same ten D4 results; false would turn D4.3 to 50 for the SQL identities (critique issue 4).
- NHI10 primary target APP02 with APP06 as additional (the register lists APP02 first; Q129 takes the maximum, so order does not matter, tested).

## Tests
Maven offline `mvn -o test`: 408 pass, 0 fail. Throwaway checks (scratchpad, not committed): `DeclaredInputs.load` parses the scratch copy (all five identities, 2 targets for NHI10, catalog records for three, offsets read) and fails on the real file with the placeholder.

## For the critic
Compare `declared.json` with the `DECLARED` text in `LabShapedPreParseTest` (especially NHI10 targets, NHI06 and NHI07 asset_consequence 50, needed_actions, needs_sensitive_read). Record the file's SHA-256 in the parse run manifest after the offsets are filled.

## Open questions
None filed. Candidate: should the researcher confirm the three inference groups above, and NHI02's type (SPC vs secret)?
