#!/usr/bin/env bash
set -euo pipefail

# Local web UI for running and viewing the NHI experiments (tooling only; the runners and models are unchanged).
# Usage: ./run-ui.sh [--nhi.ui.port=8770]      then open http://127.0.0.1:8770/
# Bound to 127.0.0.1 only. Runs started from the page are saved under results/<date>-ui-<id>/.
#
# Maven is not on PATH here; set MVN to override the IntelliJ-bundled Maven. The build runs offline (-o) and needs no
# artifact beyond those already in ~/.m2: the classes are compiled by Maven, and the compile classpath (the same as the
# runtime classpath for this project) is read from Maven's debug output, then the UI is started with plain java.
PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$PROJECT_DIR"
MVN="${MVN:-/Applications/IntelliJ IDEA.app/Contents/plugins/maven-plugin/lib/maven3/bin/mvn}"
CP_FILE="target/ui-classpath.txt"

mkdir -p target
"$MVN" -o -X compile > target/ui-build.log 2>&1 || { echo "Maven compile failed; see target/ui-build.log"; exit 1; }
grep -m1 '(f) compilePath = \[' target/ui-build.log | sed -e 's/.*(f) compilePath = \[//' -e 's/\]$//' -e 's/, /:/g' > "$CP_FILE"
[ -s "$CP_FILE" ] || { echo "could not read the classpath from Maven output (target/ui-build.log)"; exit 1; }

exec java -cp "$(cat "$CP_FILE")" com.nhi.experiment.ui.NhiUiApplication --nhi.ui.repo-root="$PROJECT_DIR" "$@"
