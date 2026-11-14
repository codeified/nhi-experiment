#!/usr/bin/env bash
set -euo pipefail

# Run model v3 (Arms 1 and 2 + perturbation) on JDK 21+ without Maven or Spring Boot.
# Options are passed through, e.g.: ./run-v3-java.sh --matrix=nist --cap=50 --floor=off --bound=off
PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$PROJECT_DIR"
BUILD_DIR="target/v3-cli-classes"
mkdir -p "$BUILD_DIR"

SOURCES=()
while IFS= read -r -d '' source_file; do
  case "$source_file" in
    */Nhi5ExperimentController.java|*/Nhi5ExperimentConfiguration.java)
      continue
      ;;
  esac
  SOURCES[${#SOURCES[@]}]="$source_file"
done < <(
  # models/report5 = former revised/ and nhi5/ (package restructure 2026-11-14)
  find src/main/java/com/nhi/experiment/models/report5 -type f -name '*.java' -print0
)
# The former model3/ classes at their new paths (package restructure 2026-11-14): same source files as before.
for f in models/common/Level models/common/Provenance models/common/SignalCell models/common/V3Signal models/common/V3Decision \
         models/v3/V3RiskModel models/v3/V3ModelConfig models/v3/V3Assessment models/v3/V3Evaluation \
         data/V3DatasetLoader data/V3Scenario data/V3Arm data/Report5SignalMerge \
         experiments/baseline/V3BaselineValidation experiments/perturbation/V3DimensionRemoval \
         experiments/aggregation/V3InfluenceAnalysis experiments/report5protocol/V3PerturbationHarness \
         experiments/mse/V3MseAnalysis experiments/runners/V3ExperimentRunner experiments/runners/V3Report; do
  SOURCES[${#SOURCES[@]}]="src/main/java/com/nhi/experiment/$f.java"
done

javac --release 21 -d "$BUILD_DIR" "${SOURCES[@]}"
java -cp "$BUILD_DIR" com.nhi.experiment.experiments.runners.V3ExperimentRunner "$@"
