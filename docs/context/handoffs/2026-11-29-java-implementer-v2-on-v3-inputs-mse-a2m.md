# Handoff: java-implementer, v2 (reference) on the v3 inputs: MSE and assumed normal to missing (2026-11-29)

**Exploratory, post hoc. Verification of model behaviour on development cards. Not validation.** Not committed (instruction). STATE.md, DECISIONS.md and the paper were not edited.

## What was done
Completed the 2026-11-28 run: for v2 (reference) on the coding-rule-v2 S01-S30 inputs (same `LabReport5Runner.map` translation, F17/F18), added (1) generalised minimum sufficient evidence and (2) assumed normal to missing (F3a, F3b), Arm 2 primary, Arm 1 side check, using the existing `MseAnalysis` and `PerturbationProtocol` code unchanged.

## Files changed (all new, untracked)
- `src/main/java/com/nhi/experiment/experiments/report5protocol/V2RefMseAndAssumedNormal.java`
- `src/test/java/com/nhi/experiment/experiments/report5protocol/V2RefMseAndAssumedNormalTest.java` (11 tests)
- `results/2026-11-29-v2-on-v3-inputs-mse-a2m/` (README, run.json, java/output CSVs, java_stdout, recount script and stdout)

## Decision implemented
DECISIONS.md 2026-11-29 (researcher instruction); F17, F18 (translation); P-054 (generalised MSE) and the common protocol F3a/F3b as already implemented.

## Tests
441 tests, 0 failures (430 + 11). v3 60/60 (`./run-v3-java.sh`). Same-author Python recount of A to M and MSE figures from saved rows: ALL MATCH.

## Handling choices to check
- MSE targets are levels, so the search runs once (shared-policy function); the own policy gives the same levels.
- D4.3: selectable when evidenced, never read by v2, so it never appears in a minimum set (proved by test); it stays in the selectable-unit lists and means (Arm 1 lists differ from Arm 2 only through it and assumed-normal counts).
- A to M: rows whose only changed cell is D4.3 are status NO and excluded (Arm 1: 17 of 348 rows; tests 331 in both arms). F3b rows containing D4.3 plus other cells are tested.
- Own policy gap flag = any uncertain signal (Report 5 complete = false), so it opens more often (71) than the range-width flag (40); own-policy decision falls on a complete card as soon as one signal is missing.

## Key results (Arm 2; Arm 1 identical on baseline, MSE status/size/sets, and A to M rates)
- v2 resolves 10/30 cards (S01 S03 S06 S10 S14 S17 S18 S24 S29 S30).
- MSE floor evidence only 10/10 achievable, sizes 1-2 (median 2, mean 1.8); exact 6/10 (not S01 S03 S24 S29), sizes 2-3 (mean 2.33). Assumption-inclusive: floor same sets; exact 10/10, sizes 2-16 (mean 7.7). Essential: D6.1 (5/10 floor, 5/6 exact), D4.1 (4/10, 3/6); D6 dimension essential on 8/10 floor and 6/6 exact.
- A to M: 331 tests; upper raised 12% (40); flag opened shared 12% (40), own 21% (71); decision changed shared 2.7% (9, all up, all S01), own 15% (51: 9 up on S01, 42 down on S03 S06 S10 S18); all at once shared 1/30 (S01), own 5/30 (1 up, 4 down). Lower level never changes.

## What the critic should check
1. D4.3 handling (selectable but unread; NO rows in A to M) and the Arm 1 denominator 331 of 348.
2. Comparison table in the README: other models' eligible sets differ (v2 10, v3 12; 9 shared cards), so sizes are not like for like.
3. Own-policy down-moves are an artefact of the INVESTIGATE rule for incomplete cards, not a risk finding.
4. Same-author recount only.

## Open questions
- Whether any of this enters the paper (researcher's decision). Provenance: uncommitted, so run.json gives the base SHA 18063ab and a dirty-tree note.
