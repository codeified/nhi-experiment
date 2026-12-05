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
java -cp "$BUILD_DIR" com.nhi.experiment.experiments.runners.CoverageCompletionRunner "$@"
