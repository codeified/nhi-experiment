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
  find src/main/java/com/nhi/experiment/revised src/main/java/com/nhi/experiment/nhi5 \
    src/main/java/com/nhi/experiment/model3 -type f -name '*.java' -print0
)

javac --release 21 -d "$BUILD_DIR" "${SOURCES[@]}"
java -cp "$BUILD_DIR" com.nhi.experiment.model3.V3ExperimentRunner "$@"
