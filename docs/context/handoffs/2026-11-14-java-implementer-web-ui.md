# Java-implementer: local web UI for running and viewing the experiments (tooling only)

## What was done
- New package `com.nhi.experiment.ui` (Spring Boot, already in the pom; no new dependency, no Chart.js: plain SVG/JS).
- The UI does not change any model behaviour, rule, default or data file. Runs call the unchanged `CoverageCompletionRunner.run(...)`
  and `ThreeModelRunner.run(...)` with the same settings `main()` derives from the swap options (run 1 `--v3-unknown-floor=medium`, run 2
  `--nhimg-unknown-factor-low=0`, run 3 `--v3-unknown-floor=medium --nhimg-variant=N-S3`).
- Run panel:
  - Inputs: tests (baseline, the five perturbation families, swap, MSE), the six models, arms, the scenario-signal file and the guide-based codes file.
    Files are any `.json` inside the repository; the default is the current file. A recoded data file v2 under `docs/` that is named `scenarios*.json`
    is listed automatically.
  - Runs execute in the background with step progress.
  - **Reading to note:** the runners always compute every model, family and both arms. The test choice selects which runners run (coverage for
    baseline, families and MSE; swap runs 1 to 3 for the swap). The model and arm choices filter the views only. This is stated in run.json.
- Recording: every UI run goes to `results/<date>-ui-<6 hex>/`. Its run.json holds:
  - the configuration and selection note, and the git HEAD with the porcelain dirty-tree list;
  - SHA-256 of all Java sources, the scripts, the pom and the page assets, of the inputs, and of every output;
  - the CLI command equivalent per runner, the state (written before the run, updated after each step, so FAILED runs are recorded too) and the
    environment.
  - Folder layout as the CLI runs: `java/output`, `java_stdout.txt`, `swap/run1-.../java/output`, and so on. Derived files are in `ui_derived/`:
    graph a to e CSVs and `swap_baseline_changes.csv`.
- Views:
  - Scenario grid: 30 cards x 6 models for the baseline, any perturbation key, or the swap (runs 1/2 or run 3). Changed cells use colour plus
    a symbol (up: orange with a solid border and ▲; down: blue with a dashed border and ▼). NO, DG and not-run cells are marked. Clicking a cell
    shows the levels, gap flag, rank before and after, row status, cells, note and flag rule.
  - Summary: change rates from T rows (`perturbation_summary.csv`), with n, NO, NA and DG counts. Swap card-level change table. MSE table
    (eligible, achievable, mean size, mean selectable units, evidenced share), labelled "Not comparable across columns". The pattern-class
    tables of the pattern-tables run.
  - Graphs a to e: one colour per model (Okabe-Ito), hatching for direction, n and counts printed on every bar.
  - Compare: any two saved runs, table by table, matched on key columns.
- Saved runs listed: `2026-11-13-coverage-completion`, `2026-11-13-unknown-rule-swap` (swap view) and `2026-11-14-pattern-tables-and-graphs`
  (saved graph_data and tables). Folders whose name contains "expert", "calibration" or "rating" are never listed or opened, so no expert data
  and no participant names appear.
- Labels: "Verification, not validation", "Development scenarios S01-S30", and an exploratory badge taken from each run record's own wording.
  Where the record says nothing, the badge reads "Exploratory status not stated". UI runs are labelled Exploratory.
- Local only:
  - The server address is forced to 127.0.0.1 in code.
  - A filter refuses non-loopback clients and non-local Host headers (DNS rebinding).
  - POST needs a JSON body, so a cross-site form cannot start a run.
  - The page loads no external asset.
- UI beans are off unless `nhi.ui.enabled=true`, so the existing `NhiExperimentApplication` is unaffected. `NhiUiApplication` is deliberately
  not `@SpringBootApplication`.

## How to start
`./run-ui.sh`, then open **http://127.0.0.1:8770/**. Use `./run-ui.sh --nhi.ui.port=NNNN` for another port.
- The script compiles offline with IntelliJ's Maven, reads the compile classpath from Maven's debug output and starts plain `java`.
- `spring-boot:run` is not used because its plugin dependencies are not in `~/.m2`, and downloading them would add artifacts.
- Port 8765 was taken on this machine by an unrelated local process, so 8770 is the default.
- Deep links: `#tab=graphs&run=<folder>`.

## Files
New:
- `src/main/java/com/nhi/experiment/ui/{NhiUiApplication,UiController,RunService,RunnerInvoker,SavedRuns,Views,GraphData,Compare,Csv,UiPaths}.java`
- `src/main/resources/nhi-ui/static/{index.html,app.js,app.css}`
- `run-ui.sh`
- tests `src/test/java/com/nhi/experiment/ui/{UiRunByteIdentityTest,UiControllerTest,GraphDataPortTest,LoopbackTest}.java`

Changed: `docs/context/STATE.md` (one dated Implementation line) and this note. No model, runner, data, reference-pack or results file changed.

## Test results (verification)
`mvn -o clean test`: **300 tests, 0 failures, 0 errors, 0 skipped** (278 existing + 22 new).
- UiRunByteIdentityTest:
  - a UI run of all tests, including the swap, equals `CoverageCompletionRunner.main` and `ThreeModelRunner.main` on the same arguments, byte for
    byte (18 coverage files, 3 x 11 swap files, and every stdout);
  - it also equals the recorded folders `2026-11-13-coverage-completion`, `unknown-rule-swap` runs 1 and 2, and `ns3-pairing` run 3;
  - the run.json hashes match every file on disk.
- UiControllerTest (MockMvc on a temp copy of the recorded folders):
  - a swap-only POST run equals the recorded CLI swap folders byte for byte;
  - the baseline grid matches the saved distribution (v3 Arm 2 14/12/4; guide-based 19/9/2);
  - the F2 D6 grid counts equal the T-row summary;
  - the computed graphs a to e are "identical" to the saved pattern-tables graphs in Compare;
  - the guards work (expert folder 404, foreign Host 403, non-loopback 403, form POST 415, bad input 400).
- GraphDataPortTest: the Java port of graphs a, b, c (rank movement), d (both files) and e reproduces the six `graph_data/*.csv` files byte for
  byte (CRLF and Python float formatting).
- Manual check: the server listens on 127.0.0.1:8770 only. Headless Chrome rendered the runs, scenarios (180 grid cells), summary and graphs tabs
  with no errors. The swap counts were recounted from the CSVs in Python: v3 0 decision changes (low end moves on S11, S15, S29 in Arm 2);
  guide-based N-S2 6 cards HIGH to INVESTIGATE.

## Result folders and commits
- No UI-triggered run was saved in `results/`; the tests write to temp folders only.
- Nothing committed (instruction). HEAD is 229883b and the tree is dirty.

## What the critic should check
- `RunnerInvoker.run` against `ThreeModelRunner.parse` for the three swap option sets: the byte-identity test covers this, but read it.
- That `GraphData` follows `make_pattern_tables.py` graph definitions a to e (common card set, own-model set, T rows only).
- That `Views` reads only saved columns. Grid baseline = the base columns of the first row per model, arm and card. Swap "before" = run 2 for v3
  and run 1 for the guide-based model.
- The exploratory badge rule (the run record's own wording decides).

## Not done / open
- Not done:
  - Graph c fleet queue-stability panel (only rank movement is computed).
  - Report 5 reference column.
  - Expert agreement (deliberately not shown).
  - A swap-under-perturbation view.
- The swap grid for the `ns3-pairing` folder alone is not listed: it has run 3 but no runs 1 and 2, so it has no "before". UI runs have all three.
- If the server is stopped during a run, that run's record stays at state RUNNING. It is still saved, and the state must be read as interrupted.
- `mvn package` (repackage) cannot run offline here: the Spring Boot plugin dependencies are missing. This was already true before this task.
- Long full suites were not re-run beyond what the byte-identity tests need. The coming recode re-run can be started from the panel by choosing
  the new data file.
