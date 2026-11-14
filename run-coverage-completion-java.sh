#!/usr/bin/env bash
set -euo pipefail

# Coverage completion run (v2 adapter, stress tests for B1/B3/v2 with row status, generalised MSE) on JDK 21+ without Maven.
# Usage: ./run-coverage-completion-java.sh [outputDir] [--data=scenarios.json] [--nhimg=codes.json]
PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$PROJECT_DIR"
BUILD_DIR="target/coverage-completion-cli-classes"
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
  find src/main/java/com/nhi/experiment/revised src/main/java/com/nhi/experiment/nhi5 \
    src/main/java/com/nhi/experiment/model3 src/main/java/com/nhi/experiment/threemodel -type f -name '*.java' -print0
)
# The unchanged v2 engine (calculator, decision engine, completeness engine) and its model classes.
for f in engine/RiskCalculatorV2 engine/DecisionEngineV2 engine/EvidenceCompletenessEngine \
         model/Evidence model/EvidenceQuality model/RiskCalculationV2; do
  SOURCES[${#SOURCES[@]}]="src/main/java/com/nhi/experiment/$f.java"
done

javac --release 21 -d "$BUILD_DIR" "${SOURCES[@]}"
java -cp "$BUILD_DIR" com.nhi.experiment.threemodel.CoverageCompletionRunner "$@"
