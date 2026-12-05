#!/usr/bin/env bash
set -euo pipefail

# Report 5 protocol on six models (exploratory; beside the common protocol) on JDK 21+ without Maven.
# Usage: ./run-report5-all-models-java.sh [outputDir] [--data=scenarios.json] [--nhimg=codes.json] [--expected=expected_outputs.json] [--report5-dir=experiment-results/nhi5-java-run]
PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$PROJECT_DIR"
BUILD_DIR="target/report5-all-models-cli-classes"
mkdir -p "$BUILD_DIR"

SOURCES=()
while IFS= read -r -d '' source_file; do
  case "$source_file" in
    */Nhi5ExperimentController.java|*/Nhi5ExperimentConfiguration.java)
      continue
      ;;
    # Need the azure package (not part of this CLI's source list); no runner here uses them (fix 2026-12-05, build wiring only).
    */V2RefOnV3Inputs.java|*/V2RefMseAndAssumedNormal.java)
      continue
      ;;
  esac
  SOURCES[${#SOURCES[@]}]="$source_file"
done < <(
  find src/main/java/com/nhi/experiment/models src/main/java/com/nhi/experiment/data \
    src/main/java/com/nhi/experiment/experiments -type f -name '*.java' -print0
)
# models/ includes models/v2/engine: the six unchanged v2 engine and model classes (formerly engine/ and model/) that
# models/v2/V2CrosswalkModel imports. Package restructure 2026-11-14: same source files as before, new paths.

javac --release 21 -d "$BUILD_DIR" "${SOURCES[@]}"
java -cp "$BUILD_DIR" com.nhi.experiment.experiments.runners.Report5AllModelsRunner "$@"
