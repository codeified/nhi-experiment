# NHI risk-model research project (academic practicum)

This repository supports an academic study: **prioritizing non-human identity (NHI) and
AI-agent risk under imperfect evidence.** Correctness, independence and reproducibility
matter more than speed.

## Academic independence (applies to every agent and session)
- Use **only public, industry or synthetic material**: standards bodies, peer-reviewed
  research, named public reports and incident disclosures, and the repository's synthetic
  scenarios.
- **Do not use employer, customer or internal content**: no internal documents, data,
  systems, tooling output, branding, templates or confidential knowledge. If a task seems to
  need it, stop and ask the researcher.
- Internal application of the model happens only after the research is complete, and
  outside this repository.

## The agent cohort
| Agent | Owns | Never does |
|---|---|---|
| `research-modeler` | Spec, research docs, analysis plans, `STATE.md` Model/Research | Edit Java |
| `java-implementer` | Java code, tests, `results/`, `STATE.md` Implementation | Change model behavior on its own |
| `independent-critic` | `docs/critique/` | Edit code, spec, data or decisions |

The human researcher is the decision-maker. Only the researcher marks a decision Accepted.

## Shared context (every agent reads at start, writes at end)
- `docs/context/STATE.md`: current state of the model, research and implementation.
- `docs/context/DECISIONS.md`: proposed and accepted decisions with rationale.
- `docs/context/OPEN_QUESTIONS.md`: blocking questions and ambiguities.
- `docs/context/SOURCES.md`: every source used, with its type.
- `docs/context/handoffs/`: one note per task per agent, newest last.
- `docs/critique/`: independent critiques.
- `docs/nhi-v3-reference/`: the model contract (spec, data, expected outputs, reference code).

## Working rules
- Never change model behavior silently. Proposals go to `DECISIONS.md` first.
- Never tune parameters to raise agreement with labels or expert ratings without saying so.
- Development scenarios are S01–S30. Evaluation claims need held-out data or blinded
  expert ratings.
- Every experiment run is saved with its configuration, commit and inputs under `results/`.
- Distinguish facts from opinions in every write-up.
- Say "verification" for implementation agreement and "validation" only for agreement with
  an independent reference.
