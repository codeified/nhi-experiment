# Handoff: research-modeler, NHIMG codes for the five lab intent cards (2026-12-06)

**AI first pass, coded after the export. Not a pre-export prediction. No model run. Nothing committed. No Java, paper,
spec, rubric or existing results folder edited.**

## What was done
- Coded L01, L02, L06, L07 and L10 for the NHIMG-based model. The only source of card facts was
  `results/2026-11-25-azure-lab-intent-predictions/lab-intent-cards.json` (arm1; SHA-256 `23033bcc...35cfc`).
- Rules applied: the frozen rubric `nhimg-card-scores.md` sections 2.0-2.7. I recomputed its SHA-256 (`1b22fd17...bb6c`)
  and it matches.
- Intent cells marked A ("not designed") were treated as no evidence (rubric C3; nhimg-model N9).
- Output has the same 5-column, 14-rows-per-card layout as the 2026-11-27 lab CSV that `LabNhimgRunner` reads. I checked
  it with a script: the factor justifications match the runner's lead pattern, the deciding parts are valid, and the
  impact rows equal the rubric 2.1 combination of the part codes.
- Disclosure, also in the README:
  - Not opened: export outputs, fact cards, and any model output for the lab cards.
  - `LabNhimgRunner.java` comments revealed some export-view codes before I coded: C U on Tier-1 cards, and R 7 on
    L01, L02 and L10.

## Codes
| Card | Ctrl/W/R | C | S | Impact | Exposure | Age | Ownership | Usage | Flags (LEAK/COMP/DORM-ADM/HUMAN) |
|---|---|---|---|---|---|---|---|---|---|
| L01 | no/0/7 | U | 7 | 7 | 4p [mech] | 7p [valid] | 1p [owner] | 2 [use, unused] | no/no/no/ns |
| L02 | no/5/5 | U | 7 | 5 | 4p [mech] | U | 1p [owner] | 2 [use, unused] | no/no/no/ns |
| L06 | no/7/7 | U | 5 | 5-7 | 1 [mech] | 1 [valid] | 1p [owner] | 4 [use, unused] | no/no/no/ns |
| L07 | no/0/7 | U | 5 | 5 | 1 [mech] | 1 [valid] | 7 [owner] | 7 [use] | no/no/no/ns |
| L10 | no/0/7 | U | 7 | 7 | 1 [mech] | 1 [valid] | 7 [owner] | 2 [use, unused] | no/no/no/ns |

## Files changed
- `results/2026-12-06-azure-lab-nhimg-intent/README.md` (new)
- `results/2026-12-06-azure-lab-nhimg-intent/codes/lab_nhimg_intent_codes.csv` (new, 70 rows)
- `docs/context/STATE.md`: Research and Model sections, dated entries
- `docs/context/OPEN_QUESTIONS.md`: Q163
- this note

## Decisions proposed
None. The coding follows the researcher's 2026-12-06 decision. The hardest calls are listed for review (Q163).

## Sources added
None. All sources used are already logged: the NHI Mgmt Group guide (via the frozen rubric) and the repository
intent cards.

## Next
- java-implementer: score the CSV with `NhimgConfig.primary()`. The view label is `intent`, but `LabNhimgRunner.VIEWS`
  reads only the two telemetry views, so pass or add `intent` (a run-path change, not a model change). Save the run
  with config, commit and inputs, and label every output "coded after the export, AI first pass".
- Researcher: review the README's hardest calls (Q163) before the Table XV NHIMG Predicted cell is filled.
  Recoding after the scored result is seen would be post hoc and must be disclosed.

## Open questions
- Q163 (above).
