# NHI risk prioritization under imperfect evidence

Code, data and analysis runs for an academic practicum study. The study prioritizes the risk of
non-human identities (NHI) and AI agents when the evidence about them is incomplete. It compares
model v3 with six baselines: v1, v2, equal-weight, NHIMG-based, worst case and privilege only.
They run on 30 synthetic scenario cards (S01–S30).

The Java code computes every model and experiment and is the calculation authority. The Python
code covers three things: the v3 reference implementation that the Java is verified against, the
expert-agreement and table scripts that turn Java outputs into the reported figures, and the
independent cross-checks.

All results describe model behavior on synthetic development cards. Agreement between the Java
code and the Python reference is **verification**, not validation.

## Requirements

- JDK 21 or newer. The shell runners compile with `javac --release 21` and need no Maven.
- Python 3.9 or newer, standard library only, for the reference checks and analysis scripts.
- Maven 3.9 or newer, needed only for the JUnit suite and the local web UI.

## Quick start

From the repository root:

```bash
# 1. The Python reference reproduces the model contract
cd docs/nhi-v3-reference/reference
python3 nhi_v3_reference.py --check        # expect: all match
python3 perturbation_reference.py --check  # expect: eligible scenarios 14 / matches expected
cd -

# 2. Run model v3 (Arms 1 and 2, perturbation, MSE) into a folder of your choice
./run-v3-java.sh /tmp/nhi-v3
#    expect: "Step 1 validation against expected_outputs.json: 60/60 match"; report in /tmp/nhi-v3/v3_report.md

# 3. Run the JUnit tests (442 tests)
mvn clean test
```

## Reproduce the paper's final run

The paper's figures come from `results/2026-12-05-behavior-recode-11cards/`. That run uses the
11-card behavior coding, the final inputs. One script repeats every Java step: the baselines,
v3 detail with the Python check, coverage completion, the Report 5 protocol on all models, and the
unknown-rule swap runs.

```bash
results/2026-12-05-behavior-recode-11cards/scripts/run_java_steps.sh
git status --short results/   # expect no changes: the outputs are reproduced byte for byte
```

This step takes under a minute. It writes over the committed outputs in place, so `git status`
shows any difference.

Each run folder under `results/` has a `run.json`. It records the run's configuration, the
code commit, the SHA-256 of every input, and the exact commands, including the Python
cross-checks and table scripts. To repeat any other run, follow the commands in its `run.json`.
For example, the two-extremes coding sensitivity is in
`results/2026-12-05-two-extremes-coding/run.json`.

## Individual runners

Each runner compiles its own classes under `target/` and takes an output folder as its first
argument.

| Script | What it runs |
|---|---|
| `run-v3-java.sh` | Model v3: baseline validation, perturbation, influence and MSE analysis. Sensitivity options: `--matrix=nist`, `--cap=50`, `--floor=off`, `--bound=off` |
| `run-three-model-java.sh` | v3, equal-weight and NHIMG-based models plus privilege-only and worst-case baselines, with the perturbation protocol. Options: `--data=`, `--nhimg=`, `--v3-unknown-floor=`, `--nhimg-variant=` |
| `run-coverage-completion-java.sh` | Stress tests for the baselines and v2 with row status, and the generalized MSE analysis |
| `run-report5-all-models-java.sh` | The Report 5 protocol on six models (exploratory) |
| `run-nhi5-java.sh` | The earlier Report 5 (NHI5) model, kept as Arm 0 (see `README-NHI5-JAVA.md`) |
| `run-ui.sh` | A local web UI on `127.0.0.1:8770` for starting and viewing runs. It needs Maven |

With no options, the runners read the reference-pack inputs. The final run passes these instead:
`--data=docs/nhi-v3-reference/data/scenarios_v3_signals_v2.json` and
`--nhimg=src/main/resources/threemodel/nhimg_card_codes_first_pass_v2.json`.
For v3 with that data file, also pass
`--expected=results/2026-12-05-behavior-recode-11cards/v3-detail/reference/expected_outputs.json`.
That file is the contract regenerated for the v2 file; without it, step 1 reports 34/60.

## What is not in the repository

The expert ratings are left out (gitignored), so the expert-agreement analyses cannot be rerun
from this repository. These are the anchored answers and the unanchored extract. The committed
results include the outputs of those analyses, and the hashes of their inputs are in `run.json`.
The Azure lab runs read a lab export that is not part of the public data.

## Repository layout

| Path | Contents |
|---|---|
| `docs/nhi-v3-reference/` | The model contract: `SPEC_v3.md`, scenario data, expected outputs and the Python reference. Its `README.md` keeps a changelog of input changes |
| `src/main/java/com/nhi/experiment/` | The Java models, data loaders, experiments and runners (see `docs/research/code-structure.md`) |
| `src/test/` | JUnit tests that check the Java code against the contract |
| `results/` | One folder per analysis run, each with its `run.json`, inputs, scripts and outputs |
| `docs/research/` | The analysis plan, baselines, coding rules and research notes. The paper is in `docs/research/ieee/` |
| `docs/context/` | Decision log, open questions, sources, state and handoff notes |
| `docs/critique/` | The independent critiques |
| `CLAUDE.md`, `.claude/agents/` | Instructions for the AI agents that helped with the project |
