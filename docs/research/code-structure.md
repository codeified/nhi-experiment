# Code structure of the Java project (for the paper)

Written 2026-11-14 by the java-implementer after the package restructure. The restructure moved and renamed
packages only. No model, rule, parameter, default or output changed. Every CLI runner gives byte-identical output to
the tagged version `pre-recode-2026-11-14` (commit a3126f7), and all 300 tests pass. Verification details are in
`docs/context/handoffs/2026-11-14-java-implementer-package-restructure.md`.

All packages sit under `com.nhi.experiment`. Short names are used below (for example `models.v3` means
`com.nhi.experiment.models.v3`).

## 1. The layers in plain language

```
            ui  (local web page: start runs, view saved results)
             |
     experiments  (what is done to the models: baseline check, perturbation, MSE, aggregation, runners)
         |      \
       data      \   (reads the scenario file and the guide-based card codes into model inputs)
         |        \
          models  (the six study models plus the legacy Report 5 model; shared types in models.common)

     azure   (empty: no connection code until the researcher approves the Azure lab protocol)
     legacy  (older code that no study run uses; kept, not deleted)
```

- **Models** turn one card's inputs into levels, a decision and an evidence-gap flag. They know nothing about
  experiments or files.
- **Data** reads the input files and builds the model inputs. It does not score anything.
- **Experiments** take the models and the data and do things to them: score the baseline, perturb the evidence,
  search for minimum sufficient evidence (MSE), combine results and write CSV files. The **runners** are the command
  line entry points that the `run-*.sh` scripts start.
- **UI** is a local-only web page. It calls the runners without changing them and reads saved result folders.
- **Azure** is a placeholder and has no code.
- **Legacy** holds older code (the v1 engine, the v2 service layer and the S01-S20 experiment classes). The study
  runs do not use it. Its tests still run.

Dependencies point downwards: ui uses experiments, experiments use data and models, and data uses models. There
are four exceptions, kept because removing them would change code, not only move it:
1. `models.common.SignalCell` calls `models.v3.V3RiskModel.isAnchor` to check that values are on the 0/25/50/75/100
   anchors.
2. `data.V3DatasetLoader` reuses the JSON parser in `models.report5.pipeline.Nhi5DatasetLoader`.
3. `data.Report5SignalMerge` uses the Report 5 signal types in `models.report5`.
4. `data.NhimgCardLoader` builds the card-code records defined in `models.guidebased.NhimgCodes`.

## 2. One line per package

| Package | What it does |
|---|---|
| (root) `com.nhi.experiment` | `NhiExperimentApplication`: the Spring Boot entry point. It scans every subpackage, which also exposes the legacy Report 5 REST controller. |
| `models.common` | Types shared by all models: the 17 signals, provenance codes, levels, decision categories, a signal cell (provenance with low and high values), the model-neutral outcome, the shared decision policy and the priority-queue ranking statistics. |
| `models.v3` | Model v3 (SPEC_v3, rules R5-R15) and its configuration, including the unknown-rule swap switch (off by default). |
| `models.guidebased` | The guide-based model built on the NHI Management Group scoring guide (called NHIMG in the code), with its configuration (primary and pre-declared variants) and card-code types. |
| `models.v2` | The v2 model read through the 17 v3 signals (crosswalks X1 and X2; decision policies D-a and D-c). |
| `models.v2.engine` | The unchanged v2 calculator, decision engine, completeness engine and their input and output types. |
| `models.weightedaverage` | The weighted-average model (baseline B2). |
| `models.privilegeonly` | The privilege-only model (baseline B1). |
| `models.worstcase` | The worst-case-on-unknowns model (baseline B3, and its variant B3-A). |
| `models.report5` | Legacy: the Report 5 model (Arm 0). This is the six-dimension maximum-severity calculator and its 18-signal types. It is unchanged. |
| `models.report5.pipeline` | Legacy: the Report 5 experiment pipeline, unchanged. It holds the dataset loader, scenario records, runner, summary, and the Spring controller and configuration. |
| `experiments.baseline` | Scores all 30 cards in both arms and checks v3 against the reference pack's expected outputs. |
| `experiments.perturbation` | The common perturbation protocol for all models (F1-F4, fleet). It also holds the row-status rules (T, NO, NA, DG; the guide-based flag rule) and v3's leave-one-dimension-out step. |
| `experiments.report5protocol` | The Report 5 perturbation protocol applied to v3 (SPEC_v3 section 8: missing, degraded and incorrect evidence). |
| `experiments.mse` | Minimum sufficient evidence: the original v3 search and the generalised search for all six models. |
| `experiments.aggregation` | v3 factor influence. It combines the perturbation, dimension-removal and MSE results per signal and per dimension. |
| `experiments.runners` | Command line runners: the v3 pipeline and its Markdown report, the three-model run (including the swap runs 1 to 3), and the coverage-completion run (six models). |
| `data` | Loads the v3 scenario-signal file and the guide-based card codes. Defines the scenario record and the arms. Holds the Report 5 to v3 signal merge. |
| `azure` | Empty. It holds only `package-info.java`, which states that no connection code exists until `docs/research/azure-lab-protocol.md` is approved. There is no SDK dependency, no credentials and no network code. |
| `ui` | The local web UI (unchanged). It runs on 127.0.0.1 only and calls the runners in process. It writes a `run.json` for each UI run and includes a Java port of the pattern-table graph data. |
| `legacy` | `Main`: an empty IDE template class. |
| `legacy.v1` | The v1 risk engine, decision engine, assessment service and their types. |
| `legacy.v2app` | The v2 assessment service, batch ranking engine and their output records. They are not part of the v2 study model, which uses only `models.v2.engine`. |
| `legacy.v2experiment` | The older S01-S20 complete-evidence baseline and the evidence-perturbation helper used with the v2 service. |

## 3. Which model or experiment each class belongs to

| Class | Package | Belongs to |
|---|---|---|
| Level, Provenance, SignalCell, V3Signal, V3Decision | models.common | shared input and output types (they kept their v3 names) |
| ModelOutcome, RangeDecision, PriorityQueueStats | models.common | shared outcome, shared decision policy, queue ranking (tau-b, top-k) |
| V3RiskModel, V3ModelConfig, V3Assessment, V3Evaluation | models.v3 | v3 |
| NhimgModel, NhimgConfig, NhimgCodes | models.guidebased | guide-based model |
| V2CrosswalkModel | models.v2 | v2 (study adapter) |
| RiskCalculatorV2, DecisionEngineV2, EvidenceCompletenessEngine, Evidence, EvidenceQuality, RiskCalculationV2 | models.v2.engine | v2 (unchanged engine) |
| WeightedAverageModel | models.weightedaverage | weighted average (B2) |
| PrivilegeOnlyBaseline | models.privilegeonly | privilege only (B1) |
| WorstCaseBaseline | models.worstcase | worst case (B3, B3-A) |
| RevisedRiskCalculator, RevisedRiskResult, DecisionMatrix, ExhaustiveMseEnumerator, ParentDimension, SignalDefinition, SignalObservation, SignalScoreRange, SignalStatus | models.report5 | Report 5 model (Arm 0), legacy |
| Nhi5DatasetLoader, Nhi5Scenario, Nhi5SignalInput, Nhi5ExperimentRunner, Nhi5ExperimentSummary, Nhi5ExperimentController, Nhi5ExperimentConfiguration | models.report5.pipeline | Report 5 pipeline and protocol on the Report 5 model, legacy |
| V3BaselineValidation | experiments.baseline | baseline (v3 against expected outputs) |
| PerturbationProtocol | experiments.perturbation | common perturbation families F1-F4 and fleet, all models |
| CoverageRules | experiments.perturbation | row status and guide-based flag rule (coverage completion) |
| V3DimensionRemoval | experiments.perturbation | v3 step 2, leave one dimension out |
| V3PerturbationHarness | experiments.report5protocol | Report 5 protocol applied to v3 (SPEC_v3 section 8) |
| V3MseAnalysis | experiments.mse | v3 MSE (step 4) |
| MseAnalysis | experiments.mse | generalised MSE, all six models |
| V3InfluenceAnalysis | experiments.aggregation | v3 factor influence (steps 2 to 4 combined) |
| V3ExperimentRunner, V3Report | experiments.runners | v3 pipeline runner (`run-v3-java.sh`) |
| ThreeModelRunner | experiments.runners | three-model run and unknown-rule swap runs 1 to 3 (`run-three-model-java.sh`) |
| CoverageCompletionRunner | experiments.runners | coverage completion, six models (`run-coverage-completion-java.sh`) |
| V3DatasetLoader, V3Scenario, V3Arm, Report5SignalMerge | data | v3 scenario file, arms, Report 5 to v3 merge |
| NhimgCardLoader | data | guide-based card codes file |
| NhiUiApplication, UiController, RunService, RunnerInvoker, SavedRuns, Views, GraphData, Compare, Csv, UiPaths | ui | web UI |
| Main | legacy | unused template |
| RiskEngine, DecisionEngine, RiskAssessment, NhiIdentity, GroundTruth, AssessmentService | legacy.v1 | v1 |
| AssessmentServiceV2, BatchRankingEngine, RiskAssessmentV2, RankedRiskAssessmentV2 | legacy.v2app | v2 service layer |
| BaselineScenario, BaselineScenarios, EvidencePerturbation | legacy.v2experiment | older S01-S20 experiment |

Where an experiment has no class of its own:
- **Unknown-rule swap.** The swap consists of two switches, `V3ModelConfig.unknownLikelihoodFloor` in `models.v3` and
  `NhimgConfig.unknownFactorLow` in `models.guidebased`, plus options of `ThreeModelRunner`. It has no package of its
  own.
- **Pattern tables.** These come from a Python script saved with the run
  (`results/2026-11-14-pattern-tables-and-graphs/scripts/make_pattern_tables.py`). The Java port of graphs a to e is
  `ui.GraphData`, which only the UI uses.
- **Run records (`run.json`).** The CLI runners write none; each `results/` folder's record was written with that
  run. Only the UI writes `run.json` itself (`ui.RunService`).
- **Report 5 protocol on all six models** (P-062, P-069) is not implemented.

Tests mirror the package of the class they test. `BaselinesTest` covers B1, B2 and B3 together, so it sits in the
test-only package `com.nhi.experiment.models`.

## 4. Old to new path map

Paths are under `src/main/java/com/nhi/experiment/` (and `src/test/java/com/nhi/experiment/` for tests).

| Old path | New path |
|---|---|
| model3/Level.java | models/common/Level.java |
| model3/Provenance.java | models/common/Provenance.java |
| model3/SignalCell.java | models/common/SignalCell.java |
| model3/V3Signal.java | models/common/V3Signal.java |
| model3/V3Decision.java | models/common/V3Decision.java |
| threemodel/ModelOutcome.java | models/common/ModelOutcome.java |
| threemodel/RangeDecision.java | models/common/RangeDecision.java |
| threemodel/PriorityQueueStats.java | models/common/PriorityQueueStats.java |
| model3/V3RiskModel.java | models/v3/V3RiskModel.java |
| model3/V3ModelConfig.java | models/v3/V3ModelConfig.java |
| model3/V3Assessment.java | models/v3/V3Assessment.java |
| model3/V3Evaluation.java | models/v3/V3Evaluation.java |
| threemodel/NhimgModel.java | models/guidebased/NhimgModel.java |
| threemodel/NhimgConfig.java | models/guidebased/NhimgConfig.java |
| threemodel/NhimgCodes.java | models/guidebased/NhimgCodes.java |
| threemodel/V2CrosswalkModel.java | models/v2/V2CrosswalkModel.java |
| engine/RiskCalculatorV2.java | models/v2/engine/RiskCalculatorV2.java |
| engine/DecisionEngineV2.java | models/v2/engine/DecisionEngineV2.java |
| engine/EvidenceCompletenessEngine.java | models/v2/engine/EvidenceCompletenessEngine.java |
| model/Evidence.java | models/v2/engine/Evidence.java |
| model/EvidenceQuality.java | models/v2/engine/EvidenceQuality.java |
| model/RiskCalculationV2.java | models/v2/engine/RiskCalculationV2.java |
| threemodel/WeightedAverageModel.java | models/weightedaverage/WeightedAverageModel.java |
| threemodel/PrivilegeOnlyBaseline.java | models/privilegeonly/PrivilegeOnlyBaseline.java |
| threemodel/WorstCaseBaseline.java | models/worstcase/WorstCaseBaseline.java |
| revised/*.java (9 files) | models/report5/*.java (same file names) |
| nhi5/*.java (7 files) | models/report5/pipeline/*.java (same file names) |
| model3/V3BaselineValidation.java | experiments/baseline/V3BaselineValidation.java |
| threemodel/PerturbationProtocol.java | experiments/perturbation/PerturbationProtocol.java |
| threemodel/CoverageRules.java | experiments/perturbation/CoverageRules.java |
| model3/V3DimensionRemoval.java | experiments/perturbation/V3DimensionRemoval.java |
| model3/V3PerturbationHarness.java | experiments/report5protocol/V3PerturbationHarness.java |
| model3/V3MseAnalysis.java | experiments/mse/V3MseAnalysis.java |
| threemodel/MseAnalysis.java | experiments/mse/MseAnalysis.java |
| model3/V3InfluenceAnalysis.java | experiments/aggregation/V3InfluenceAnalysis.java |
| model3/V3ExperimentRunner.java | experiments/runners/V3ExperimentRunner.java |
| model3/V3Report.java | experiments/runners/V3Report.java |
| threemodel/ThreeModelRunner.java | experiments/runners/ThreeModelRunner.java |
| threemodel/CoverageCompletionRunner.java | experiments/runners/CoverageCompletionRunner.java |
| model3/V3DatasetLoader.java | data/V3DatasetLoader.java |
| model3/V3Scenario.java | data/V3Scenario.java |
| model3/V3Arm.java | data/V3Arm.java |
| model3/Report5SignalMerge.java | data/Report5SignalMerge.java |
| threemodel/NhimgCardLoader.java | data/NhimgCardLoader.java |
| Main.java | legacy/Main.java |
| engine/RiskEngine.java, engine/DecisionEngine.java | legacy/v1/ (same names) |
| model/RiskAssessment.java, model/NhiIdentity.java, model/GroundTruth.java | legacy/v1/ (same names) |
| service/AssessmentService.java | legacy/v1/AssessmentService.java |
| engine/BatchRankingEngine.java, model/RiskAssessmentV2.java, model/RankedRiskAssessmentV2.java, service/AssessmentServiceV2.java | legacy/v2app/ (same names) |
| experiment/BaselineScenario.java, experiment/BaselineScenarios.java, experiment/EvidencePerturbation.java | legacy/v2experiment/ (same names) |
| (new) | azure/package-info.java |
| ui/*.java, NhiExperimentApplication.java | not moved |

Tests:

| Old test path | New test path |
|---|---|
| engine/DecisionEngineV2Test, EvidenceCompletenessEngineTest, RiskCalculatorV2Test | models/v2/engine/ |
| engine/RiskEngineTest | legacy/v1/ |
| engine/BatchRankingEngineTest | legacy/v2app/ |
| experiment/*Test (8 files) | legacy/v2experiment/ |
| model3/V3RiskModelTest, V3UnknownRuleSwapTest | models/v3/ |
| model3/V3ExpectedOutputsTest | experiments/baseline/ |
| model3/V3PerturbationHarnessTest | experiments/report5protocol/ |
| model3/V3PipelineTest | experiments/runners/ |
| nhi5/Nhi5ExperimentRunnerTest | models/report5/pipeline/ |
| revised/RevisedRiskCalculatorTest | models/report5/ |
| service/AssessmentServiceTest | legacy/v1/ |
| service/AssessmentServiceV2Test | legacy/v2app/ |
| threemodel/BaselinesTest | models/ (test-only package) |
| threemodel/NhimgModelTest, NhimgUnknownRuleSwapTest | models/guidebased/ |
| threemodel/V2CrosswalkModelTest | models/v2/ |
| threemodel/PerturbationProtocolTest, CoverageStressTest | experiments/perturbation/ |
| threemodel/MseAnalysisTest | experiments/mse/ |
| threemodel/CoverageRegressionTest | experiments/runners/ |
| threemodel/NhimgCardCodesTranscriptionTest | data/ |
| ui/*Test | not moved |

Resources did not move: `src/main/resources/threemodel/nhimg_card_codes_first_pass.json` and
`src/main/resources/nhi5/scenarios.json` keep their paths, because the run records and scripts cite them as input
paths.

## 5. What else changed besides moves (for transparency)

- **Package and import lines** were updated in every moved file.
- **Visibility only.** Some members were package-private and are now used across the new package boundaries, so they
  were made `public`. No logic changed. The members are:
  - `PerturbationProtocol.privilegeCoded` and `privilegeUnknown`;
  - `MseAnalysis.factor`;
  - `ThreeModelRunner.Options`, `parse` and `v3Outcome`;
  - `CoverageCompletionRunner.sameAsV3`;
  - `V3MseAnalysis.search` and `subset`;
  - `WeightedAverageModel.Fraction.of(long)`;
  - `NhimgCardLoader.part`;
  - `Report5SignalMerge.merge`;
  - in test code, the class `V2CrosswalkModelTest` and its helpers `zeros`, `with`, `s` and `M`.
- **Comments** that named the old fully qualified classes now name the new ones (`ThreeModelRunner`,
  `V3ExperimentRunner`, `V3Arm`). One test line used a fully qualified type name, and it was updated.
- **The `run-*.sh` scripts** compile the same source files from their new paths and start the runners under their
  new class names. `run-ui.sh` needed no change.
- **UI run records.** The `runner` field now shows the new class names. The code-hash keys show the new paths. The
  aggregate code hash covers `models/`, `experiments/` and `data/`; before, it covered `model3/` and `threemodel/`.
  Model output files are byte-identical.
