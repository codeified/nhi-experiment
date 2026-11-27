# Critique: pre-parse check of the Azure lab role-to-capability-class table (2026-11-26)

Reviewer: independent-critic. Scope: the standing check required by DECISIONS.md 2026-11-25, "role-to-capability-class
table (option A)". Reviewed: `src/main/resources/azure/lab-rules-draft.json` (role tables, D4.1/D6 score maps),
`LabExtractor.grants()/d41()/d43()/d61()/d62()`, `ExportSnapshot` (grant and scope parsing), `DeclaredInputs`,
`RoleTableTest`, `IntentCardsTest`, `scripts/azure-export/templates/declared.example.json`, the register
(`docs/research/azure-lab-register.md`) and `results/2026-11-25-azure-lab-intent-predictions/`. Rulings used:
DECISIONS.md 2026-11-24 (permission depth parts 1-2, least-privilege gap) and 2026-11-25 (role table, Q77, asset
consequence, Q129, Q131 as amended by the catalog check). No Azure access; no raw export opened. The lab is one
illustration, so this is kept short.

**How numbers were produced.** (a) Code paths traced by hand. (b) `mvn -o test -Dtest=RoleTableTest,IntentCardsTest,LabExtractionTest`
passes. (c) A throwaway probe (scratchpad, not in the repository) called `LabExtractionRunner.run` on the synthetic
fixture `src/test/resources/azure-fixtures/export-basic` with a patched copy of the fixture's `declared.json`. The
patches: NHI10 transcribed from its primary target APP02 only (`Tier-2`, `confidential`, `needs_sensitive_read: true`),
plus a `catalog_check` for NHI01 (`C1`, `sensitive_read: true`, `[read]`). Output lines are quoted below. (d) SHA-256
of `lab-intent-cards-draft.json` equals `results/.../lab-intent-cards.json` and the hash in `run.json`
(`23033bcc...5cfc`). The register hash matches too (`24efc786...b1`).

## Ranked issues

| # | Issue | Impact on lab conclusions | Tag |
|---|---|---|---|
| 1 | Q129 (highest value across targets) is not in the parser. NHI10's D6.1/D6.2 = 75 on export cards depends on how the declared file is filled in by hand | NHI10 can drop to D6.1 50 and an unscored D6.2 without any warning | evidence-backed |
| 2 | The export parser cannot produce the Accepted D6.2 = 50 for NHI06 and NHI07. The intent predictions record 50 for both | The intent and export cards disagree because of the parser, and that would read as a declared-versus-observed finding | evidence-backed |
| 3 | The catalog-check `sensitive_read` flag carries declared data sensitivity into the telemetry-only view, unmarked | NHI01 and NHI10 keep D4.1 = 50 in that view while NHI07 loses it: the two views treat identities differently | evidence-backed (mechanism); opinion (whether the ruling meant this) |
| 4 | D4.3 = 0 (NHI01, NHI02, NHI07, NHI10) and D4.3 = 25 (NHI06) depend on declared fields that are not in the repository and so cannot be checked | One wrong flag changes D4.3 from 0 to 50, or from 0 to 25 | evidence-backed (code); the real file is unverifiable |
| 5 | Roles missing from the table are flagged and left as a floor, never scored silently (pass). But the parser does not itself "score from A8"; that happens at the researcher's review, and where the review is recorded is unspecified | Low | opinion |
| 6 | `run.json` still names the source commit `d2c7012` with a dirty tree, although the run was committed in `816c7ee` | Low (reproducibility record) | evidence-backed |
| 7 | The template `declared.example.json` gives NHI01 `needed_actions: ["read","update"]`, but the register says read-only | Low (a copying hazard; it would hide an observed update grant) | evidence-backed |

## Per identity and signal (pass = the table and code reproduce the ruling, given a correct declared file)

| ID | D4.1 = 50 | D4.3 | Database grant (Q131 amended) | D6.1/D6.2 |
|---|---|---|---|---|
| NHI01 | Pass: catalog C1 with `sensitive_read` gives 50, class "observed (researcher catalog query)" | 0: pass, conditional (#4) | Pass | not in scope |
| NHI02 | Pass: catalog C2 gives `d41_scores.C2` = 50 (the regulated read gives 50 as well) | 0: pass, conditional (#4: `needed_actions` must include read and update) | Pass | not in scope |
| NHI06 | Pass: Key Vault Secrets Officer, C2 and sensitive_read, gives 50 | 25: pass, conditional (#4) | n/a | D6.2: see #2 |
| NHI07 | Pass, conditional: Storage Blob Data Reader (C1, data_read) on APP03, declared confidential, gives 50, in the telemetry-plus-declared view only | 0: pass, conditional (#4) | n/a | D6.2: see #2 |
| NHI10 | Pass: catalog C1 with `sensitive_read` gives 50 | 0: pass, conditional (#4) | Pass (one catalog record has to cover both databases; both are C1 read, so the score is unaffected) | **Fail as code** (#1); passes only if the declared file is filled in by hand as `Tier-1` and `regulated or highly sensitive` |

Unlisted roles: **pass** (`ROLE-REVIEW` finding, `roles_for_researcher_review`, D4.1 becomes a range; test
`roleNotInTheTableIsFlaggedForReviewAndNeverScoredSilently`).
Intent predictions against the table: **consistent** for D4.1, D4.3, D6.1 and NHI10's D6.2. **Inconsistent** for
NHI06 and NHI07 D6.2 (#2).

## Details

**1. Q129 is not enforced by the parser [evidence-backed].** `d61()` and `d62()` read one `criticality_tier` and one
`data_sensitivity` per identity from the declared file. Nothing takes a maximum over targets. The only Q129 test
(`IntentCardsTest.nhi10TakesTheHighestValueAmongItsTargets`) checks the intent-card JSON, not the parser. In the
probe, with NHI10 filled in from APP02 alone, the parser gives:
`BASE L10 D6_1 prov=S val=50` and `BASE L10 D6_2 prov=S val=unscored`.
Evidence against: if the researcher fills in NHI10 with APP06's values, the parser gives 75 and 75, so the ruling can
still be met.
*Test:* a parser-level test with two targets of different tiers that asserts the maximum. Alternatively, a pre-parse
assertion on the real declared file that NHI10 is `Tier-1` and `regulated or highly sensitive`, with the reason
"Q129" recorded in it.

**2. D6.2 = 50 cannot be scored on export cards [evidence-backed].** `d62_category_scores` holds only
`{"regulated or highly sensitive": 75}`. The Accepted asset-consequence ruling gives APP05, APP03 and APP02 a D6.2 of
50 ("sustained outage", A8 table), and the intent cards record 50 for L06 and L07 (`card_cells.csv`). The export
parser scores D6.2 from the sensitivity category, and "confidential" has no entry. The probe shows the result on the
fixture's confidential identity: `BASE L02 D6_2 prov=S val=unscored`. So on export cards NHI06 and NHI07 would show
D6.2 unscored where the intent cards show 50. That is an artefact of the parser, not a declared-versus-observed
difference.
Evidence against: the ruling states that no lab risk level depends on these 50 values. The harm is to how the two
sets of cards compare and to completeness (the ruling's stated purpose was to prevent a missing-signal gap), not to
the risk levels.
*Test:* for each of the five identities, compare the declared D6.2 on the intent card with the parser's D6.2 on a
lab-shaped synthetic export, and require them to be equal.

**3. Declared sensitivity survives in the telemetry-only view through the catalog record [evidence-backed mechanism].**
In `grants()`, `sens |= dg.sensitiveRead()` takes the flag from the catalog record without setting `usedDecl`. The
researcher's catalog query observed role membership and permissions (DECISIONS 2026-11-25). It did not observe data
classification, so "sensitive" comes from the register's declared sensitivity. Probe: `DG9 L01 D4_1 prov=S val=50
declared=false ev=observed (researcher catalog query)`. Compare NHI07, whose identical "read of confidential data"
basis is removed in that view (`blobDataReaderOnConfidentialDataScoresD41At50AndD43At0`: DG9 unscored). For NHI02 this
makes no difference, because C2 scores 50 anyway.
[opinion] The amended Q131 ruling keeps the observed *grant* in the telemetry-only view. Whether the *sensitivity*
half was meant to stay is not stated. As built, the telemetry-only view gives NHI01 and NHI10 a score that telemetry
alone does not support, so the view no longer isolates the declared inputs.
*Test:* rerun the telemetry-only view with `sensitive_read` taken out of the catalog records. Report which D4.1 cells
change (expected: NHI01 and NHI10, from 50 to unscored) and which risk levels move.
Suggested question for the researcher (not filed; this task's brief forbids editing OPEN_QUESTIONS.md): should the
sensitivity half of a catalog record be labelled declared and removed in the telemetry-only view?

**4. The D4.3 results depend on unverifiable declared fields [evidence-backed for the code].** In `d43()` the check
`g.sensitiveRead() && FALSE.equals(needsSensitiveRead)` returns 50 before the 25 and 0 checks are reached. The
synthetic fixture itself has `needs_sensitive_read: false` for NHI10. If that value were copied, NHI10's D4.3 would
be 50, not 0. In the same way, NHI02's 0 needs `required_class: C2` and `needed_actions ⊇ {read, update}`. NHI06's 25
needs `C2`, `needed_actions = [read, update]` and `needs_sensitive_read` true or null. NHI07's D4.1 = 50 also needs
the Blob Data Reader assignment to be scoped at APP03 or below. A resource-group scope gives an unscored D4.1 and
D4.3 = 25 (broader scope). That would be a correct observed finding, not a bug. The real declared file and the
catalog record are kept outside the repository, so this check cannot confirm them.
*Test:* before the parse, run the parser on a lab-shaped synthetic export, using the real declared file in research
IDs only. The export has Secrets Officer on APP05 for NHI06, Blob Data Reader on APP03 for NHI07, and no ARM role
for NHI01, NHI02 or NHI10. Assert the ten D4.1/D4.3 cells and the NHI10 D6 cells. Record the declared file's SHA-256
in the run manifest.

**5. Unlisted roles [opinion].** The behaviour meets "never silently". The ruling's phrase "scored from A8 ... and
flagged" is met only once the researcher's review assigns the class. The parse output should record that review
(role label, class given, A8 row used); this is not yet specified.

**6-7.** Bookkeeping: re-record `run.json`'s commit as `816c7ee` (or note that the run's tree equals that commit), and
correct the template's NHI01 `needed_actions` to `["read"]`.

## Earlier critique items
There is no earlier critique of the lab role table, so there is nothing to resolve. The independence check is clean:
the reviewed files use research IDs and public Azure built-in role names only, and I found no employer or internal
content.

Language: everything above is verification of the implementation against rulings. None of it is validation.
