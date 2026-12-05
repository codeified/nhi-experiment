# Handoff: java-implementer, v2 (reference) on the v3 inputs (2026-11-28)

**Exploratory, post hoc. Agreement with two experts on development cards. Not validation.** Not committed (instruction). STATE.md, DECISIONS.md and the paper were not edited.

## What was done
Ran the Report 5 model (v2 reference) on the coding-rule-v2 S01-S30 v3 cards, both arms, with the accepted reverse mapping (F17, F18) from `azure/LabReport5Runner` (reused, not changed; no lab file touched). No v3 cell lacked a mapping. Two policies: own (Report 5 action) and shared (SPEC_v3 section 5). Protocol rows (missing, degraded, incorrect) on the v3 cells, perturbed card then translated. Agreement with the expert consensus (consensus column only), paired difference v2 minus v3, label agreement, Table 1-style side-by-side.

## Files changed (all new, none tracked)
- `src/main/java/com/nhi/experiment/experiments/report5protocol/V2RefOnV3Inputs.java`
- `src/test/java/com/nhi/experiment/experiments/report5protocol/V2RefOnV3InputsTest.java` (9 tests: hand-worked matrix cases, D1.2/D3.2 copy, R as degraded, D4.3 dropped so arms identical, D4.3 rows NO, S02 scored, policies, input-difference shape)
- `results/2026-11-28-v2-on-v3-inputs/` (README, run.json, java/output, output, scripts)

## Decision implemented
DECISIONS.md 2026-11-28 "v2 (reference) on the v3 inputs" (researcher instruction); rules F17 and F18 (accepted 2026-11-28); E7 level mapping for the own policy.

## Tests
430 tests, 0 failures (421 before + 9 new). v3 60/60 against expected outputs (`./run-v3-java.sh`). Lab outputs not regenerated: no lab code changed (new class only imports `LabReport5Runner.map` and `sourceOf`).

## Key results (Arm 2; Arm 1 identical for v2 because the mapping drops D4.3)
- Input difference, 29 shared cards: 0 identical on status and score; 4 identical on effective value (S01, S03, S10, S29). 108 of 522 cells differ strictly, 66 effectively. D3.4 differs on 28 cards and D2.4 on 17 (not applicable in Report 5's own data, copied from D3.2 and D1.2 here).
- Baseline: 10/30 resolved (v3 12). Shared decisions 1/14/11/4 (v3 1/13/12/4). Own decisions 1/25/3/1. Labels: own 12/30, shared 20/30 on both arms (v3 19/30 Arm 2, 20/30 Arm 1).
- Protocol (Arm 2, all 30): missing point category-sensitive 72% (36/50); missing decision changed own 28% (29/103) (7, 22), shared 29% (30/103) (7, 23); degraded point 36% (18/50); degraded decision changed own 28% (29/103), shared 17% (18/103) (3, 15); incorrect category changed 24% (44/183); false reassurance 24% (22/91); unnecessary escalation 24% (22/92); incorrect decision changed own 7% (12/183) (8, 4), shared 21% (38/183) (21, 17).
- Expert agreement (QWK with consensus): lowest end v2 0.46 [0.20, 0.69] vs v3 0.43 [0.25, 0.62]; upper end 0.46 [-0.03, 0.72] vs 0.46 [0.05, 0.67]; decision shared 0.51 [0.22, 0.74] vs 0.52 [0.30, 0.69]; decision own (E7) 0.16 [-0.01, 0.36]. Lowest end below/equal/above: 15/15/0 vs 18/12/0. Consensus in range: 27 vs 26. Paired v2 minus v3 lowest end +0.03 [-0.12, 0.15] (descriptive only).

## What the critic should check
1. D4.3 treatment in the protocol: rows on D4.3 are status NO (not tested), so the v2 denominators are 103/103/183 against 112/112/197. The alternative (count them as tested no-change rows) would lower v2's rates; the rows are in `v2ref_report5_protocol_rows.csv`.
2. "Effective value" definition for input identity (NA, assumed normal and supported zero all contribute 0 to the MAX).
3. Own-policy E7 level for gap cards is Moderate (INVESTIGATE), which drives the low own-policy QWK.
4. Same-author cross-check only (pure-Python recomputation of ranges, rates and the six-model recount; 0 mismatches).
5. Wording: not validation; v2's own data and labels came from this model; two experts.

## Open questions
- Does any of this enter the paper? Researcher's decision.
- Provenance: the run is uncommitted, so `run.json` has the base SHA 4a11834 and a dirty-tree note, not a code SHA.
