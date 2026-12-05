#!/usr/bin/env bash
# Java runs of the 7-card behavior recode (post hoc, exploratory). Run from the repository root. Uses the three wrappers (fixed 2026-12-05).
set -euo pipefail
R=results/2026-12-05-behavior-recode-11cards
D=docs/nhi-v3-reference/data/scenarios_v3_signals_v2.json
N=src/main/resources/threemodel/nhimg_card_codes_first_pass_v2.json
python3 -I $R/regenerate_contract.py $D $R/v3-detail/reference > $R/v3-detail/regenerate_stdout.txt
mkdir -p $R/baselines $R/v3-detail $R/coverage-completion $R/report5-protocol-all-models $R/unknown-rule-swap/{run1-v3-unknown-rule-nhimg,run2-nhimg-unknown-rule-v3,run3-v3-swap-vs-nhimg-NS3}
./run-three-model-java.sh $R/baselines/java/output --data=$D --nhimg=$N > $R/baselines/java_stdout.txt 2>&1
./run-v3-java.sh $R/v3-detail/java/output --data=$D --expected=$R/v3-detail/reference/expected_outputs.json > $R/v3-detail/java_stdout.txt 2>&1
./run-coverage-completion-java.sh $R/coverage-completion/java/output --data=$D --nhimg=$N > $R/coverage-completion/java_stdout.txt 2>&1
./run-report5-all-models-java.sh $R/report5-protocol-all-models/java/output --data=$D --nhimg=$N --expected=$R/v3-detail/reference/expected_outputs.json > $R/report5-protocol-all-models/java_stdout.txt 2>&1
U=$R/unknown-rule-swap
./run-three-model-java.sh $U/run1-v3-unknown-rule-nhimg/java/output --data=$D --nhimg=$N --v3-unknown-floor=medium > $U/run1-v3-unknown-rule-nhimg/java_stdout.txt 2>&1
./run-three-model-java.sh $U/run2-nhimg-unknown-rule-v3/java/output --data=$D --nhimg=$N --nhimg-unknown-factor-low=0 > $U/run2-nhimg-unknown-rule-v3/java_stdout.txt 2>&1
./run-three-model-java.sh $U/run3-v3-swap-vs-nhimg-NS3/java/output --data=$D --nhimg=$N --v3-unknown-floor=medium --nhimg-variant=N-S3 > $U/run3-v3-swap-vs-nhimg-NS3/java_stdout.txt 2>&1
python3 -I $R/scripts/check_v3_java_vs_python.py | tee $R/v3-detail/java_vs_python_check.txt
