#!/usr/bin/env bash
set -euo pipefail

# Run the NHI5 experiment engine directly on JDK 21+ without requiring the Spring Boot layer.
PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$PROJECT_DIR"
BUILD_DIR="target/nhi5-cli-classes"
mkdir -p "$BUILD_DIR"

# Bash 3.2 (the default on many macOS installations) does not provide
# mapfile/readarray. Populate the array with a portable read loop instead.
SOURCES=()
while IFS= read -r -d '' source_file; do
  case "$source_file" in
    */Nhi5ExperimentController.java|*/Nhi5ExperimentConfiguration.java)
      continue
      ;;
  esac
  SOURCES[${#SOURCES[@]}]="$source_file"
done < <(
  # models/report5 = former revised/ (calculator); models/report5/pipeline = former nhi5/ (package restructure 2026-11-14)
  find src/main/java/com/nhi/experiment/models/report5 -type f -name '*.java' -print0
)

if [ "${#SOURCES[@]}" -eq 0 ]; then
  echo "No NHI5 Java source files were found." >&2
  exit 1
fi

javac --release 21 -d "$BUILD_DIR" "${SOURCES[@]}"
java -cp "$BUILD_DIR:src/main/resources" \
  com.nhi.experiment.models.report5.pipeline.Nhi5ExperimentRunner "$@"
