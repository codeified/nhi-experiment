# NHI5 Java Experiment

This project now contains the Java implementation of the NHI5 maximum-severity model and evidence-perturbation experiment. The Java application is the calculation authority for the experiment; spreadsheet/Python calculations are not used to generate the Java experiment results.

## Dataset

`src/main/resources/nhi5/scenarios.json` contains the adjudicated NHI5 input set:

- 30 scenarios (`S01`–`S30`)
- 18 signal records per scenario (540 records)
- individual signal anchor, evidence state, ground-truth fact, evidence requirement, provenance, and scoring status
- expected action and its rationale, plus the recorded freeze status

Dataset evidence states include `SCENARIO_SUPPORTED`, `ASSUMED_NORMAL`, `MISSING`, `NOT_APPLICABLE`, `STALE`, `DEGRADED`, and `INCORRECT`. A MISSING signal has a null score. An ASSUMED_NORMAL signal is a baseline zero convention, not verified telemetry. STALE, DEGRADED, and detected `INCORRECT` are uncertainty states, not zero scores. The incorrect-evidence perturbation introduces a separate transient status, `INCORRECT_UNDETECTED`, to represent an erroneous point value that the consuming decision engine has not detected and therefore accepts for calculation; it is not counted as verified evidence.

## Active risk model

1. Each signal retains its 0, 25, 50, 75, or 100 anchor.
2. Each parent dimension D1–D6 is the maximum applicable signal score in that dimension. There is no compound uplift.
3. Likelihood is `L = MAX(D1, D2, D3, D4, D5)`.
4. Consequence is `C = MAX(D6.1, D6.2)`.
5. The fixed 5×5 ordinal decision matrix maps L and C to LOW, MONITOR_REMEDIATE, INVESTIGATE, HIGH, or CRITICAL. There is no averaging, multiplication, additive score, or 20-point consequence floor.
6. Missing evidence remains nonnumeric. The matrix output is `UNRESOLVED`; where a material evidence gap warrants action, the separate final action is `INVESTIGATE — EVIDENCE_GAP`.
7. The degraded-evidence experiment retains the source-supported nominal signal score for traceability but applies a bounded one-anchor uncertainty interval (nominal ±25, clipped to 0..100). The matrix uses the interval's lower/upper bounds; the result remains incomplete and has the separate evidence-gap action. This is a controlled sensitivity assumption, not an empirically estimated error distribution. Missing evidence remains broader (0..100).
8. The incorrect-evidence experiment changes one scenario-supported signal by one adjacent 25-point anchor, in separate under-reporting and over-reporting passes. The perturbed value is marked `INCORRECT_UNDETECTED`: it is deliberately wrong but is consumed as a point estimate to test the consequence of an upstream error that is not detected. If incorrect evidence is detected and flagged as `INCORRECT`, the existing uncertainty policy keeps the matrix output `UNRESOLVED` and returns `INVESTIGATE — EVIDENCE_GAP`.

## Run the experiment

Requirements: JDK 21 or newer (the user's JDK 27 is compatible) and Maven.

Run the tests:

```bash
mvn clean test
```

Run the NHI5 Java experiment directly using only JDK 21+ (the script compiles the Java experiment engine, loads the classpath JSON dataset, and runs the experiment):

```bash
./run-nhi5-java.sh
```

Or, after a Maven package build:

```bash
mvn -DskipTests package
java -cp target/classes:src/main/resources com.nhi.experiment.models.report5.pipeline.Nhi5ExperimentRunner
```

The runner writes CSV and text outputs to:

```text
target/experiment-results/nhi5/
```

Alternatively, start the Spring Boot application and invoke the API:

```bash
mvn spring-boot:run
curl -X POST http://localhost:8080/api/nhi5/experiments/run
```

The endpoint runs the same Java experiment and returns a JSON summary. It does not use a separate calculation path.

## Experiment passes and outputs

- `nhi5_baseline.csv`: one row per scenario; S02 is reported as an evidence-gap action and excluded from the 29-scenario numeric matrix cohort.
- `nhi5_perturbation_leave_one_out_supported.csv`: one-at-a-time removal of every SCENARIO_SUPPORTED signal; 130 runs. Each removed signal becomes MISSING. Five possible anchors are evaluated to calculate the category envelope.
- `nhi5_assumed_normal_sensitivity.csv`: separate one-at-a-time sensitivity for the 352 ASSUMED_NORMAL baseline entries. These are assumptions, not verified evidence.
- `nhi5_perturbation_by_dimension.csv` and `nhi5_perturbation_by_signal.csv`: aggregated sensitivity summaries.
- `nhi5_factor_sensitivity_ranked.csv`: signal-level ranking by the number of category-sensitive scenario tests, followed by sensitivity rate, average category-range width, and test count. Includes affected scenario IDs and possible downward/upward category shifts.
- `nhi5_dimension_sensitivity_ranked.csv`: equivalent parent-dimension ranking.
- `nhi5_scenario_level_report.csv`: one row per numeric baseline scenario, combining factor sensitivity, possible category downgrade/escalation signals, and all MSE variants.
- `nhi5_assumption_stress.csv`: simultaneous treatment of all ASSUMED_NORMAL entries as unknown for each numeric scenario.
- `nhi5_degraded_evidence_one_anchor.csv`: one-at-a-time degradation of each scenario-supported signal, retaining its nominal score and widening its plausible range by one adjacent anchor (±25). Includes scenario, signal, lower/upper score, matrix category range, evidence-gap action, and possible downgrade/escalation.
- `nhi5_degraded_sensitivity_by_signal.csv` and `nhi5_degraded_sensitivity_by_dimension.csv`: signal- and dimension-level summaries of degraded-evidence sensitivity.
- `nhi5_degraded_sensitivity_ranked_by_signal.csv` and `nhi5_degraded_sensitivity_ranked_by_dimension.csv`: ranked factor and dimension sensitivity, prioritizing absolute category-sensitive counts, then rate and category-range width.
- `nhi5_degraded_scenario_summary.csv`: per-scenario summary of signals whose one-anchor degradation can change the category, including possible downgrade and escalation factors.
- `nhi5_degraded_run_summary.txt`: the standalone degraded-evidence experiment summary and methodological assumptions.
- `nhi5_incorrect_evidence_all.csv`: all one-anchor incorrect-evidence runs, with true score, incorrectly reported score, direction, baseline decision, perturbed decision, and outcome.
- `nhi5_incorrect_evidence_under_reporting.csv`: runs where the reported score is one anchor below the scenario-supported value.
- `nhi5_incorrect_evidence_over_reporting.csv`: runs where the reported score is one anchor above the scenario-supported value.
- `nhi5_incorrect_sensitivity_by_signal.csv` and `nhi5_incorrect_sensitivity_by_dimension.csv`: ranked signal and dimension impacts, including false-reassurance and unnecessary-escalation counts.
- `nhi5_incorrect_scenario_summary.csv`: per-scenario sensitivity summary with the signals that caused false reassurance or unnecessary escalation.
- `nhi5_incorrect_run_summary.txt`: incorrect-evidence experiment totals, headline findings, and treatment assumptions.
- `nhi5_mse_priority_floor.csv` and `nhi5_mse_exact_category.csv`: assumption-inclusive MSE results. `ASSUMED_NORMAL` signals may be retained as baseline conventions and are reported separately from scenario-supported signals; they must not be described as verified evidence.
- `nhi5_mse_priority_floor_evidence_only.csv`: strict priority-floor MSE using only `SCENARIO_SUPPORTED` signals. `ASSUMED_NORMAL` signals are treated as unknown for this calculation.
- `nhi5_mse_exact_category_evidence_only.csv`: strict exact-category MSE using only `SCENARIO_SUPPORTED` signals. A scenario may be marked not achievable when its category cannot be held exactly stable while assumed-normal signals remain unknown.
- `nhi5_mse_aggregate_summary.csv`: average, median, minimum, maximum, achievable scenario count, and not-achievable scenario count for each MSE definition.
- `nhi5_mse_alternatives.csv` and `nhi5_mse_detail.csv`: equivalent minimum sets and retained-signal details for all MSE definitions.
- `nhi5_run_summary.txt`: experiment counts and headline results.

## Current run scope and interpretation

- 29 scenarios have complete numeric matrix inputs. S02 already has D5.2=MISSING and remains `INVESTIGATE — EVIDENCE_GAP` outside the numeric cohort.
- The current adjudicated numeric baseline yields 29/29 matrix-category matches. This is post-adjudication consistency, not independent validation or out-of-sample performance.
- Primary one-at-a-time perturbation: 130 runs; 94 can change category and 36 are category-stable across the five possible values of the removed signal.
- ASSUMED_NORMAL sensitivity: 352 runs; 183 can change category.
- One-anchor degraded-evidence sensitivity: 130 runs across the same 29 numeric baseline scenarios. Each signal's original score is expanded to an interval from one scoring anchor below to one anchor above (±25, clipped to 0..100). The degraded signal is still marked uncertain; `UNRESOLVED` and `INVESTIGATE — EVIDENCE_GAP` remain distinct from the possible category envelope.
- One-anchor incorrect-evidence experiment: 235 runs (117 under-reporting and 118 over-reporting). A direction is tested only when the original score has an adjacent anchor available (no under-reporting below 0 and no over-reporting above 100). Each run changes one signal and leaves the other signals at baseline values. The engine consumes the wrong value as a point estimate only because the perturbation is explicitly marked `INCORRECT_UNDETECTED`.
- In the current incorrect-evidence run, 51/235 perturbations (21.7%) changed the matrix category: 27 false-reassurance outcomes (under-reporting lowered the category) and 24 unnecessary-escalation outcomes (over-reporting raised the category). The remaining 184 perturbations did not change the category. D6.1 had the highest absolute count of category-changing tests (23/55); D6 had the highest parent-dimension count (28/110). These denominators count directional perturbation runs, not unique scenarios. A signal may be tested once or twice per scenario depending on whether one or both adjacent anchors are available.
- The one-anchor incorrect-evidence magnitude is researcher-defined and does not estimate real-world error rates. The results model unrecognized incorrect data being consumed by the decision engine; detected incorrect evidence is handled separately by the existing evidence-gap route.
- Current one-anchor degradation run: 51/130 runs (39.2%) had a possible category range wider than one category, while 79/130 remained category-stable. D6.1 was the most sensitive signal (23/29, 79.3%); the D6 parent dimension had 28/58 category-sensitive signal-level tests (48.3%). These are results under the stated one-anchor sensitivity assumption, not empirical evidence-quality failure rates.
- Priority-floor MSE: 1.90 scenario-supported signals on average; achievable for all 29 numeric scenarios under the evidence-only definition.
- Exact-category MSE: the assumption-inclusive definition averages 9.66 retained inputs and is achievable for all 29 scenarios. The stricter evidence-only definition is achievable for 14/29 scenarios; among those 14, the average is 2.50 scenario-supported signals. The 15 unachievable cases indicate that exact category stability cannot be demonstrated while all assumed-normal signals are treated as unknown.
- Factor rankings prioritize the absolute number of category-sensitive scenario tests, then the sensitivity rate and category-range width. This avoids allowing a factor tested in only one or two scenarios to rank first solely because its small-sample rate is 100%.
- The model is ordinal. The experiment therefore reports category ranges and category stability, not fabricated continuous risk-score deltas, probabilistic confidence, or within-category priority rankings.
- The one-anchor degradation interval is a researcher-defined perturbation to test sensitivity on the model's existing 25-point anchor spacing. It should be presented as a controlled experimental treatment, not as a measured field error rate or a universal definition of degraded evidence.

### Interpretation of factor sensitivity

The one-at-a-time test identifies which signal's removal permits a wider range of possible decision categories under the approved matrix. This is a model sensitivity result, not proof that the signal causes real-world incidents or that the signal is universally the most important in all enterprise environments. Interpret the sensitivity percentage together with the denominator, number of affected scenarios, and category-range width. The scenario-level report preserves these details for paper tables and auditability.

The root-level `experiment-results/nhi5-java-run/` directory contains the output files from the packaged Java run for review and practicum evidence. Re-run the Java runner to regenerate them from the classpath dataset.
