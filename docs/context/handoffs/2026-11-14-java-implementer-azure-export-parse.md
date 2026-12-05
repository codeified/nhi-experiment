# Java-implementer: Azure lab export-then-parse layer (2026-11-14)

## What was done
- Built the Azure lab integration as **export-then-parse**, tested on synthetic fixtures only. No agent connected
  to Azure. No credential exists anywhere. Nothing was committed (the researcher approves commits). No model, rule,
  parameter, default, S01-S30 datum or reference-pack file changed: the diff under `models/`, `experiments/`,
  `data/` and `docs/nhi-v3-reference/` is empty.
- Authority: the task from the main session. The protocol (P-063) and the provenance convention (P-064) are
  **PROPOSED**. The rule set is therefore labelled `lab-rules-draft-0.1`, "draft, not frozen". The scope ruling
  (NHI01-NHI10 and their listed targets only) is enforced in the script (at most ten object IDs) and in the
  mapping (research IDs NHI01-NHI10, APP01-APP08 only).
- **Export script** `scripts/azure-export/export-lab.sh`, which the researcher runs under their own `az login`:
  - read-only calls only, each through a guarded wrapper with a read-only command allow-list, a GET-only URL
    allow-list for `az rest` and `devops invoke`, and a deny-list;
  - prints the exact command plan first; `--plan-only` makes no call;
  - stops if the allow-list is empty or has more than ten IDs;
  - refuses an export folder inside the repository, and refuses input files inside it unless git ignores them;
  - parses the config file and never sources it;
  - a refused read leaves the file absent and is logged in `errors.txt`, so the parser codes that source as M.
  - The README lists the roles needed, the commands run and the commands never run. Templates are in
    `templates/`.
- **Java parser** in `com.nhi.experiment.azure`, which reads local files only:
  - `Pseudonymiser`: HMAC-SHA-256 with a field-type domain, one prefix per field, 12 hex characters, fails on
    collision, and gives a key fingerprint.
  - `HmacKeySource`: the key comes from `NHI_LAB_HMAC_KEY`, `NHI_LAB_HMAC_KEY_FILE` (refused if inside the
    repository) or `NHI_LAB_HMAC_KEYCHAIN_SERVICE`.
  - `LabMapping`: the private mapping file, which is also the parse-side allow-list.
  - `DeclaredInputs`: register-derived, research IDs only.
  - `ExportSnapshot`: loads and pseudonymises the export. It refuses any export that holds a value under a
    secret-bearing field or PEM material. IP addresses become a class plus a keyed /24 (or /48) label at load.
    Unlisted principals are dropped and counted.
  - `RuleSet`: configurable, JSON.
  - `LabExtractor`: the 17 rules of register 2.2 under P-064.
  - `Replay`: baseline plus DG1, DG2, DG3a/b/c, DG4, DG5-30, DG5-7, DG6, DG7, DG8 and DG9.
  - `LabCell` and `LabCard`: A is impossible by construction; IDs L01-L10.
  - `LeakCheck`: the register 3.3 patterns.
  - `LabExtractionRunner`: the CLI. It writes the cards, `extraction_cells.csv`, `replay_changes.csv` and
    `run_manifest.json`, and leak-checks everything before writing.
- **Fixtures** in `src/test/resources/azure-fixtures/`: made-up IDs, RFC 5737 or private IP addresses, generated
  by `make_fixtures.py`. One identity per type (SPS, SPC, FED, SMI, UMI, AGT) plus one outsider principal. A
  second export holds a secret value and must be refused.

## Files changed
- New: `scripts/azure-export/export-lab.sh`, `scripts/azure-export/README.md`, `scripts/azure-export/templates/`
  (5 files); `src/main/java/com/nhi/experiment/azure/` (15 new classes); `src/main/resources/azure/lab-rules-draft.json`;
  `src/test/java/com/nhi/experiment/azure/` (5 test classes); `src/test/resources/azure-fixtures/` (generator,
  two exports, mapping, declared, README).
- Edited: `src/main/java/com/nhi/experiment/azure/package-info.java` (describes the new layer);
  `.gitignore` (adds `scripts/azure-export/local/` and `azure-export-raw/`); `docs/context/STATE.md` (Implementation
  line).
- Not edited: DECISIONS, OPEN_QUESTIONS, the register, the protocol and the spec. Also `docs/research/code-structure.md`:
  its `azure` row still says "Empty" and is now stale. It is in `docs/research/`, so I left it for the
  research-modeler or the researcher.

## Decisions implemented
- None are Accepted for the lab. The build follows the task and these PROPOSED texts: P-063 sections 7, 8 and 12;
  P-064; register sections 2 and 3. Q114 (researcher said yes: Report 5 anchors govern) is used only where the
  register already scores: D1.1 at 0/25/50, D6.1 tier anchors. Everything else stays raw and not scored, as the
  task asked.

## Test results
- **369 tests pass** (326 before, plus 43 new): PseudonymiserTest 9, LeakCheckTest 3, LabExtractionTest 12,
  ReplayTest 11, ExportScriptGuardTest 8.
- Hand-worked case: the full 6 × 17 baseline table (provenance, score or not scored) was written from the fixture
  design before the first run. The first run matched it. Raw quantities were checked too, for example a lifetime
  of 365 days, an age of 334 days, dormancy at least 30 days, and dormancy of 3 days under DG6.
- Independent cross-check: pseudonym labels and the key fingerprint equal values computed with Python's `hmac`
  module.
- Fixture run (in `target/`, not a results folder): 102 baseline cells: S 60, S0 23, R 8, M 11; 53 not scored;
  **0 model-ready cards** in every view. Cross-check violations: none (no A; no M to S or S0 on any source-removal
  replay).
- The export script was **not executed against any az binary**. A stub-`az` run was declined by the permission
  system and I did not work around it. Tests run it only with `--plan-only`, plus static scans.

## Result folders and commit SHAs
- None. No lab export exists, and nothing is committed. Working tree on top of HEAD `f12b7f9` (dirty: the other
  agents' uncommitted doc edits listed in git status, plus this work).

## What the critic should check
1. Every reading I made where the texts are silent or conflict. All are in the draft rule set or the code, and
   none comes from a decision:
   - federated D1.1 left unscored (the protocol says 25; the Report 5 0 anchor may fit);
   - only active credentials count for D1.1 and D1.2;
   - "partial parts" become R (not scored) for D1.2, D1.3 (AGT), D3.2 (AGT), D4.1 and D5.1;
   - D4.1 treats SQL in-database roles as never read, so any identity with a SQL target is R at best;
   - D4.3 "broader scope" = the highest-class grant sits at a resource group, subscription or management group;
   - the identity type is kept in the telemetry-only view (only need, criticality, sensitivity and workload are
     removed);
   - the D4.3 NA rule is not applied (D2.1 is not scored);
   - DG6 delay is 20 minutes, the largest latency quoted in the protocol.
2. **Window conflict.** E0.1 says W is "30 days, or table retention if shorter". The register's coverage test (a)
   and P-064 say a source shorter than W is M. I implemented the stricter reading: retention below W means not
   covered, so M. Consequence on the fixture: DG5-7 turns L01 D1.2 from R to S, because the 7-day audit table
   covers a 7-day window. Window replays are reported, not checked by cross-check 2.
3. The draft role, Graph app-role and directory-role class tables, and the ClientCredentialType mapping. Built-in
   names only; unlisted roles become unclassified, and the class is then a floor.
4. The KQL and JMESPath in the script are untested against a live tenant by design. Several column and property
   names are UNCONFIRMED in the register. The script uses `column_ifexists` where it can. The SQL and Key Vault
   rows are matched by searching the whole row for an allow-listed ID, because the principal column is
   UNCONFIRMED.
5. Possible anchor tension, worth checking (I have not verified the token lifetime). Managed-identity D1.2 is S0
   by type (P-064 example), but the Report 5 D1.2 0 anchor needs tokens valid one hour or less.

## Open questions (not added to OPEN_QUESTIONS.md; for the main session to log)
- The federated D1.1 score; per-table window versus P-064; the DG6 delay value; the role-class tables; the
  credential-change audit activity names and interactive user-agent list (both left empty or UNCONFIRMED in the
  draft); whether the identity type may stay in the telemetry-only view.
- Unstated need: implemented as M in both arms on every lab card (Q89 is open; no A anywhere).
