# Java-implementer: package restructure into layers (moves and renames only; verification)

## What was done
- The researcher asked through the main session for a restructure into clear layers that can be explained in the
  paper: pure moves and renames, no logic change and no commit.
- The baseline is tag `pre-recode-2026-11-14` (commit a3126f7, branch practicum-work, clean tree at start).
- 103 Java files were moved with `git mv`, and git records all of them as renames (similarity 75-99%).
- `V3InfluenceAnalysis` was moved a second time, to a new `experiments.aggregation` package. This removed a package
  cycle between perturbation and MSE.
- New: `azure/package-info.java`. The package is empty and holds no code, SDK, credentials or network access.
- No class was renamed, no file was deleted, and no resource or data file moved.
- The package map, the layer diagram, the class-to-model table and the old-to-new path map are in
  `docs/research/code-structure.md`.

### Package map (under `com.nhi.experiment`)
| New package | Contents (old location) |
|---|---|
| `models.common` | Level, Provenance, SignalCell, V3Signal, V3Decision (model3); ModelOutcome, RangeDecision, PriorityQueueStats (threemodel) |
| `models.v3` | V3RiskModel, V3ModelConfig, V3Assessment, V3Evaluation (model3) |
| `models.guidebased` | NhimgModel, NhimgConfig, NhimgCodes (threemodel) |
| `models.v2` | V2CrosswalkModel (threemodel) |
| `models.v2.engine` | RiskCalculatorV2, DecisionEngineV2, EvidenceCompletenessEngine (engine); Evidence, EvidenceQuality, RiskCalculationV2 (model) |
| `models.weightedaverage` / `models.privilegeonly` / `models.worstcase` | WeightedAverageModel / PrivilegeOnlyBaseline / WorstCaseBaseline (threemodel) |
| `models.report5` (legacy, Arm 0) | all 9 classes of `revised` |
| `models.report5.pipeline` (legacy) | all 7 classes of `nhi5`, including the Spring controller and configuration |
| `experiments.baseline` | V3BaselineValidation |
| `experiments.perturbation` | PerturbationProtocol, CoverageRules (threemodel); V3DimensionRemoval (model3) |
| `experiments.report5protocol` | V3PerturbationHarness |
| `experiments.mse` | V3MseAnalysis (model3), MseAnalysis (threemodel) |
| `experiments.aggregation` | V3InfluenceAnalysis |
| `experiments.runners` | V3ExperimentRunner, V3Report (model3); ThreeModelRunner, CoverageCompletionRunner (threemodel) |
| `data` | V3DatasetLoader, V3Scenario, V3Arm, Report5SignalMerge (model3); NhimgCardLoader (threemodel) |
| `azure` | package-info.java only |
| `ui` | unchanged |
| `legacy` / `legacy.v1` / `legacy.v2app` / `legacy.v2experiment` | `legacy`: Main. `legacy.v1`: v1 engine, service and types. `legacy.v2app`: AssessmentServiceV2, BatchRankingEngine, RiskAssessmentV2, RankedRiskAssessmentV2. `legacy.v2experiment`: BaselineScenario(s), EvidencePerturbation |

Choices that differ from the task outline:
1. **Report 5 model.** It is split into two subpackages under `models.report5`, mirroring the old `revised` and
   `nhi5` split, so the legacy code stays together and unchanged.
2. **v2 engine.** The six unchanged classes sit in a subpackage, `models.v2.engine`, so that "unchanged engine" and
   "study adapter" stay separate.
3. **Unknown-rule swap.** It has no package because it has no class of its own: it is two config switches plus
   options of `ThreeModelRunner`.
4. **Pattern tables.** These are a Python script saved in `results/`. The Java port of the graphs is `ui.GraphData`,
   which is UI-only and was not moved.
5. **Run records.** `run.json` writing exists only in `ui.RunService`; the CLI runners write none. It was not moved.
6. **BaselinesTest.** It covers B1, B2 and B3, so it sits in the test-only package `com.nhi.experiment.models`.

## Files changed
- **Moved, with package and import lines updated:** 103 main and test files (see the path map in
  `code-structure.md`), plus the second move of `V3InfluenceAnalysis`.
- **Visibility only (package-private to public), needed across the new boundaries:**
  - `PerturbationProtocol.privilegeCoded` and `privilegeUnknown`;
  - `MseAnalysis.factor`;
  - `ThreeModelRunner.Options`, `parse` and `v3Outcome`;
  - `CoverageCompletionRunner.sameAsV3`;
  - `V3MseAnalysis.search` and `subset`;
  - `WeightedAverageModel.Fraction.of(long)`;
  - `NhimgCardLoader.part`;
  - `Report5SignalMerge.merge`;
  - test code: the class `V2CrosswalkModelTest` and its `zeros`, `with`, `s` and `M`.
- **Comments and string paths:**
  - Javadoc command lines in `ThreeModelRunner` and `V3ExperimentRunner`, and the package names in the `V3Arm`
    Javadoc.
  - One fully qualified type in `BatchRankingEngineTest`.
  - The `UiRunByteIdentityTest` code-hash key path.
  - `ui/RunnerInvoker` runner class strings.
  - `ui/RunService` aggregate-hash filter and label: it now covers `models/`, `experiments/` and `data/`, where before
    it covered `model3/` and `threemodel/`.
- **Scripts:**
  - `run-three-model-java.sh` and `run-coverage-completion-java.sh` compile `models/`, `data/` and `experiments/`.
    These are the same files as the old revised, nhi5, model3 and threemodel folders plus the six v2 files.
  - `run-v3-java.sh` compiles `models/report5` plus an explicit list of the 20 former model3 files.
  - `run-nhi5-java.sh` compiles `models/report5`.
  - All four scripts start the new class names. `run-ui.sh` needed no change.
  - `scripts/*.cjs` reference no Java paths.
- **Docs:**
  - `README-NHI5-JAVA.md`: the `java -cp` command line.
  - New: `docs/research/code-structure.md`.
  - `docs/context/STATE.md`: one dated Implementation line.
  - This note.
- **Not touched:** scenario data, the reference pack, `DECISIONS.md`, `OPEN_QUESTIONS.md`, the assumptions register,
  `pom.xml`, resources and `results/`.

## Test results (verification)
- `mvn -o clean test`: **300 tests, 0 failures, 0 errors, 0 skipped**. The tag build gives the same 300, and the
  count for each of the 35 test classes is identical.
- The UI byte-identity tests (`UiRunByteIdentityTest`, `UiControllerTest`, `GraphDataPortTest`) pass.
- `run-ui.sh` started on port 8779: `/api/meta` and `/` return 200, then the server was stopped.

## Byte identity of runner outputs
Each runner was run from the new tree and from a `git worktree` of the tag, with the same output path strings, and
the results were compared with `diff -r`. All are byte-identical: 152 files in total, including stdout, stderr and
exit codes. The SHA-256 of the sorted manifest is `cb7cd2305cbfaac3e36978d405f72917d42c285add59becd6dd81d68125beaaa`
for both trees. The tag build is deterministic: two runs were identical.

| Run | Files | Tree hash (first 16 hex) | Also equal to the saved folder |
|---|---|---|---|
| coverage completion | 18 | 3ecdcd648f64e316 | `2026-11-13-coverage-completion/java/output` |
| three-model default | 11 | 002a8bb41a31f626 | `2026-11-11-three-model-first-pass/java/output` |
| swap run 1 (`--v3-unknown-floor=medium`) | 11 | 405dc67dc7600a9c | `2026-11-13-unknown-rule-swap/run1.../java/output` |
| swap run 2 (`--nhimg-unknown-factor-low=0`) | 11 | a8fcfcb81b0b99a4 | `2026-11-13-unknown-rule-swap/run2.../java/output` |
| swap run 3 (`... --nhimg-variant=N-S3`) | 11 | aa7b72bce8eb16a2 | `2026-11-13-unknown-rule-swap-ns3-pairing/run3.../java/output` |
| v3 default | 17 | b6a849eb2f0a3506 | `2026-11-11-contract-reissue-s29/java/output` |
| v3 variant (`--matrix=nist --cap=50 --floor=off --bound=off`) | 17 | 87a662cbca51c8c4 | (tag build only) |
| Nhi5 (Report 5) | 32 | b7aa52d5ead891a5 | (tag build only) |

The pattern-table script is Python and reads saved CSVs, so it does not depend on Java. Its Java port is covered by
`GraphDataPortTest`.

## Outputs that differ (UI run records only; no model output)
A `run.json` written by a future UI run differs from one written before the restructure in three ways:
- `invocations[].runner` changes from `com.nhi.experiment.threemodel.*` to
  `com.nhi.experiment.experiments.runners.*`;
- the `sha256.code` keys use the new paths (and the hashes of files whose package or import lines changed are new);
- the aggregate code-hash label and file set are now `models/`, `experiments/` and `data/`.

The `methods.v3` text still begins "model3 defaults", a descriptive string that was left unchanged. No UI run was
saved.

## Result folders and commits
- No new results folder, because no experiment result was produced; the verification outputs are in the scratchpad.
- Nothing was committed. HEAD is still a3126f7. `src/`, the `run-*.sh` scripts and `README-NHI5-JAVA.md` are
  **staged**: `git mv` stages, and the rest was staged so that the renames show. `docs/research/code-structure.md`,
  this note and `STATE.md` are not staged.
- **Not mine:** while this task ran, `docs/context/DECISIONS.md`, `docs/research/arm-coding-rule-v2.md` and
  `docs/research/report5-protocol-all-models.md` were modified, unstaged, between 14:48 and 14:56. None of my
  commands touched them; another session wrote them. They are left as they are.
- The temporary worktree was removed.

## What the critic should check
- `git diff --cached -M HEAD`: apart from package and import lines, only the visibility, comment, path-string and
  script lines listed above change.
- That `run-v3-java.sh` compiles exactly the 20 former model3 files plus the Report 5 files.
- That the four dependencies against the layer direction (listed in `code-structure.md` section 1) are acceptable to
  describe as they are.

## Open questions (for the researcher)
1. Shared types keep their v3 names (`V3Signal`, `V3Decision`) although they sit in `models.common`. Should they be
   renamed? That would be a wider rename, but output would still be identical.
2. Stale paths remain in files I do not own. I did not edit them:
   - `.claude/agents/java-implementer.md` line 17 (agent configuration; the researcher's to change);
   - `docs/research/report5-protocol-all-models.md` line 13;
   - `docs/research/coverage-completion-proposal.md` line 382;
   - `OPEN_QUESTIONS.md` Q35;
   - `docs/research-notes/critique-v3.md` and `docs/critique/2026-11-13-critique-three-model-and-swap.md` (these
     describe past scope).

   Earlier handoffs, `STATE.md` history lines and the `results/*/run.json` and `maven_test_summary.txt` files are
   historical records and were left as they were.
3. Should the UI's aggregate code hash keep its new scope (models, experiments, data) or list the former files
   exactly?
