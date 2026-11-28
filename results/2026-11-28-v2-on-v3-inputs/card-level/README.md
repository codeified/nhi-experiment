# Card-level check: where v2 (reference) and v3 differ on the same inputs (2026-11-28)

Exploratory, post hoc, descriptive. Agreement with two experts on development cards, not validation. Researcher
instruction 2026-11-28 (DECISIONS.md). Run by the main session; no repository code run or changed.

- Script: `card_level_check.py` (SHA-256 4b1ed701edf3ab79; run as `python3 -I card_level_check.py`), output `card_level_output.txt`.
- The v2 calculator in the script is the critic's independent re-implementation
  (`docs/critique/2026-11-28-critique-v2-on-v3-inputs.md`), which reproduces the Java run; the baseline row here
  reproduces it again (lowest-end QWK 0.456; 15 below, 15 equal, 0 above).
- Inputs (SHA-256 prefixes): `docs/nhi-v3-reference/data/scenarios_v3_signals_v2.json` cdf2f0087368e4b7 (Arm 2);
  `results/2026-11-26-unanchored-expert-agreement/output/card_by_card_consensus_and_models.csv` 322994a3bfe55236
  (consensus column and v3 ranges only; no raw rating file opened);
  `results/2026-11-14-v2-v3-detail/reference/expected_outputs.json` cb61b34b65187ab2 (v3 likelihood and impact).
- Two counterfactual v2 variants, descriptive only: `nod4` (D4 removed from likelihood) and `v3impact` (D4 removed from
  likelihood and placed in impact as min(ceil((capability + consequence)/2), consequence) on levels).

## Findings [evidence-backed]
- v2 and v3 lowest ends equal on 21 of 30 cards; differ on 9 (marked `*`). v2 higher and closer to the consensus on 8
  (S02, S07, S09, S11, S15, S20, S23, S29; exact on S07, S09, S29); v3 higher and closer on 1 (S12).
- Cause by card: risk matrix at low impact on 6 (S02, S07, S09, S11, S15, S23; the Report 5 matrix gives one level more
  than v3's tailored matrix; removing D4 from v2's likelihood changes none of them); access in v2's likelihood on 2
  (S20, S29; v2's lowest likelihood comes from D4 only); v3's likelihood higher on 1 (S12; rule not traced).
- Lowest-end QWK with the consensus: v3 0.43; v2 0.46; v2 `nod4` 0.19; v2 `v3impact` 0.19.

## Opinion
Both models raise broad-access cards; v2 through permission depth in likelihood, v3 by other routes (least-privilege gap
in hygiene, damage floor; inferred, not traced per card). The placement of access is not what separates their results on
these cards; the matrix at low impact is.
