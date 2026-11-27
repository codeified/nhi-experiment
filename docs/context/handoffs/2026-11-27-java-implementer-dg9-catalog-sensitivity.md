# Handoff 2026-11-27, java-implementer: DG9 drops the catalog sensitive-read flag

## What was done
Implemented the researcher ruling Q145 and the "Applied consistently" line (DECISIONS.md, 2026-11-27). In the
telemetry-only view (replay DG9, the one that excludes declared inputs) the catalog record's `sensitive_read` flag is
treated as declared and removed. Catalog class and actions stay (observed permissions). Base view and every other
replay (DG1 to DG8) are unchanged.

## Files changed (not committed)
- `src/main/java/com/nhi/experiment/azure/LabExtractor.java` (grants(), d41(), three constants)
- `src/main/java/com/nhi/experiment/azure/LabCell.java` (Builder.reasonSuffix, appended to the reason; no effect when unset)
- `src/test/java/com/nhi/experiment/azure/RoleTableTest.java` (one assertion updated, three tests added)

## Behaviour
Where the flag feeds the model: only D4.1 (D4.3 is already Missing in DG9; its only use of the flag, "sensitive read
beyond need", was inside the declared-need branch).
In DG9, for a cell that uses the catalog record:
- The flag no longer sets "sensitive read". Raw `sensitive_read` shows `"M: catalog sensitive-read flag removed (declared in this view)"`
  unless an ARM role already sets sensitive read.
- Reason gets the suffix "; catalog sensitive-read flag treated as declared in telemetry-only view (Q145, 2026-11-27)".
- If the flag could change the score (highest class C0 to C2 and the class's own score is missing or below the
  sensitive-read score of 50), the cell gets the missing part "database sensitive-read flag (declared in this view, removed)".
  The existing rule for a part not read then applies: score from the class as a floor, range; if the class has no ruled
  score the cell is an unscored range (R, raw). No new score was invented.
- If the class alone already scores 50 (C2), value and provenance are unchanged; only the raw field and reason change.

## Judgement call to check
The instruction said "e.g. M where sensitivity is needed". I used the existing D4.1 floor rule for a part not read
(observed class kept, range, unscored when the class has no ruled score), because making the whole cell M would discard the
observed class, which the ruling says stays. Alternative if the researcher wants it: M (0 to 100) for those cells. One-line change.

## Expected change on the real export (from results/2026-11-27-azure-lab-extraction/extraction_cells.csv)
Currently DG9 D4.1 for L01 (C1), L02 (C2), L10 (C1) are all "S 50 scored", sources ARM CFG CAT, with sensitive_read true.
Expected after re-parse, DG9 only, signal D4.1:
- L01: S 50 scored -> R, unscored (C1 has no ruled score), parts_not_read gains the flag part.
- L10: same as L01.
- L02: stays S 50 scored; raw sensitive_read and the reason text change.
No other DG9 cell should change (D4.3 already M). Baseline and DG1 to DG8 byte-identical to the current output
(the run manifest hashes and any replay_changes.csv rows for DG9 D4.1 L01 and L10 will differ). The telemetry-only
cards file lab_cards_telemetry_only.json changes for those three cards only.
Cells for other cards that use catalog records, if any, follow the same rule.

## Command for the researcher
    cd ~/nhi-experiment && "/Applications/IntelliJ IDEA.app/Contents/plugins/maven-plugin/lib/maven3/bin/mvn" -q -o compile
    java -cp target/classes com.nhi.experiment.azure.LabExtractionRunner --export=<export folder> --mapping=<mapping file> --declared=<declared file> --out=results/<date>-azure-lab-extraction
with the HMAC key exposed as before (NHI_LAB_HMAC_KEY, NHI_LAB_HMAC_KEY_FILE or NHI_LAB_HMAC_KEYCHAIN_SERVICE). Commit the code first so the SHA exists.
Then diff the new base and DG1 to DG8 outputs against the current folder to confirm they are identical.

## Tests
Full suite: 419 run, 0 failures (416 before). Changed: `catalogCheckHasPriorityAndIsKeptInTheTelemetryOnlyView` (its DG9
assertion encoded the old behaviour; now expects the R unscored floor with class C1 kept). New: DG9 drops the flag and
keeps class/actions/source/evidence class; DG9 output identical whether the catalog flag is true or false while the
plus-declared view differs; DG1 still sees the flag; C2 case changes only raw field and reason. The base view and
S01 to S30 and intent-card prediction tests are the existing tests and still pass unchanged (verification, not new proof;
the real export was not run).

## For the critic
Whether floor range (not M) is the right reading of "existing rules for an unstated fact"; that the six signal models
need their telemetry-only scoring re-run after the re-parse (not done here).

## Open questions
None added to OPEN_QUESTIONS.md; the M versus range choice is the one item above.
