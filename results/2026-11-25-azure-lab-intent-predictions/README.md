# Azure lab intent-card predictions (2026-11-25)
Pre-export record. The five lab identities are scored from the design-intent register and the Accepted rulings only (research IDs only; no Azure names, no times). Arms 1 and 2 are identical because every need is declared.
Files: `lab_predictions.csv` (per card, arm, model: risk range, decision, evidence gap), `card_cells.csv` (every cell with its basis and source), `not_designed_cells.csv` (49 cells coded "not designed" = assumed normal), `model_configurations.txt`, `lab-intent-cards.json` (the input), `run.json`.
Derived scores for the researcher to check (Q130, Q132): NHI01 D1.2 = 50; ownership (owner 0, none 50); "Active" D2.3 = 0.
Not run: guide-based (no card codes); telemetry-only view (empty by construction). The commit SHA is the parent commit; the tree was dirty.

Relabel (Q132, option A, Accepted 2026-11-25): 'has an owner' and 'Active' cells (7) are now A (assumed normal), not S0, value 0. lab_predictions.csv, not_designed_cells.csv and model_configurations.txt are byte-identical to the earlier run; only provenance labels in card_cells.csv and lab-intent-cards.json differ. Arms 1 and 2 are still identical, and the Arm 2 / R11 outputs are unchanged (R11 and the evidence gap are triggered by M and R cells, not A or S0).
