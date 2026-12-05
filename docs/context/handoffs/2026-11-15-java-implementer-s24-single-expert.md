# Handoff: S24 single-expert consensus side check (java-implementer, 2026-11-15)

## What was done
- Researcher approval 2026-11-15 (relayed by the main session), given after the primary results existed: a sensitivity
  run of the expert-agreement analysis on 30 cards. For S24 only, the consensus is the single qualifying expert's
  rating. Everything is labelled **exploratory**. This is agreement with an anchored, v3-aggregated reference, not
  validation.
- Facts on S24 (from the v5 input, read in place):
  - Expert A submitted "skip" with no comment.
  - Expert B rated Moderate / "Investigate within days" (INVESTIGATE) and kept every draft value.
  - The researcher gave the same rating. It is context only and is never in the reference.
- Copied `analysis_v3.py` to `analysis_v4.py` and added one documented option, `--single-expert-on-skip`, off by
  default. With the option on:
  - a card where exactly one qualifying expert skipped and the other rated takes that rating as consensus;
  - the evidence-gap "all"/"any" rules and the alternative range reading use the one available expert;
  - the Expert A vs Expert B measures stay on the 29 two-rater cards, with the same bootstrap tag and size, so they
    equal the primary.
- **Default-off check:** all 11 output files and the stdout are byte-identical to `results/2026-11-14-v2-expert-agreement`.
- Ran with the option on, using the same inputs as the primary (`results/2026-11-14-v2-baselines/java/output`,
  `results/2026-11-14-v2-coverage-completion/java/output`).
- Added `compare_primary_vs_s24_single.py`. It is pure Python, by the same author, so it is not independent. It
  re-derives the consensus and the model levels from the raw files and asserts that n and the point QWK equal both
  runs' outputs (0 mismatches). It writes the comparison table.

## Comparison (six models, Arm 2; QWK with 95% CI; counts are exact / model lower / model higher)
| Model | Outcome | Primary (29) QWK | Side (30) QWK | Exact 29 / 30 | Lower 29 / 30 | Higher 29 / 30 |
|---|---|---|---|---|---|---|
| v3 | lowest | 0.94 [0.87, 0.99] | 0.94 [0.87, 0.99] | 25 / 26 | 2 / 2 | 2 / 2 |
| v3 | upper | 0.80 [0.35, 0.92] | 0.82 [0.47, 0.93] | 22 / 23 | 2 / 2 | 5 / 5 |
| v3 | decision | 0.89 [0.72, 0.98] | 0.89 [0.73, 0.98] | 25 / 26 | 1 / 1 | 3 / 3 |
| guide-based | lowest | 0.49 [0.21, 0.71] | 0.48 [0.22, 0.69] | 12 / 12 | 13 / 14 | 4 / 4 |
| guide-based | upper | 0.66 [0.24, 0.87] | 0.70 [0.33, 0.88] | 20 / 21 | 1 / 1 | 8 / 8 |
| guide-based | decision | 0.22 [-0.10, 0.51] | 0.23 [-0.08, 0.52] | 14 / 15 | 10 / 10 | 5 / 5 |
| equal-weight average | lowest | 0.15 [0.09, 0.22] | 0.15 [0.08, 0.22] | 0 / 0 | 29 / 30 | 0 / 0 |
| equal-weight average | upper | 0.05 [0.00, 0.11] | 0.05 [0.00, 0.11] | 0 / 0 | 29 / 30 | 0 / 0 |
| equal-weight average | decision | -0.03 [-0.25, 0.18] | -0.02 [-0.23, 0.18] | 10 / 10 | 19 / 20 | 0 / 0 |
| privilege only | lowest | 0.50 [0.22, 0.70] | 0.50 [0.22, 0.70] | 6 / 7 | 20 / 20 | 3 / 3 |
| privilege only | upper | 0.29 [-0.13, 0.65] | 0.24 [-0.15, 0.62] | 14 / 14 | 8 / 8 | 7 / 8 |
| privilege only | decision | 0.47 [0.14, 0.69] | 0.47 [0.15, 0.70] | 14 / 15 | 12 / 12 | 3 / 3 |
| worst case | lowest | 0.11 [-0.07, 0.33] | 0.12 [-0.06, 0.35] | 11 / 12 | 0 / 0 | 18 / 18 |
| worst case | upper | 0.80 [0.35, 0.92] | 0.82 [0.47, 0.93] | 22 / 23 | 2 / 2 | 5 / 5 |
| worst case | decision | 0.22 [-0.06, 0.48] | 0.24 [-0.03, 0.49] | 11 / 12 | 0 / 0 | 18 / 18 |
| v1 (code v2 X1/D-a) | lowest | 0.18 [0.09, 0.27] | 0.18 [0.09, 0.27] | 1 / 1 | 28 / 29 | 0 / 0 |
| v1 (code v2 X1/D-a) | upper | 0.12 [-0.02, 0.26] | 0.12 [-0.00, 0.26] | 1 / 1 | 28 / 29 | 0 / 0 |
| v1 (code v2 X1/D-a) | decision | 0.09 [-0.20, 0.32] | 0.08 [-0.21, 0.32] | 12 / 13 | 17 / 17 | 0 / 0 |

S24 (Expert B: Moderate / Moderate / INVESTIGATE):
- v3: Moderate-Moderate, INVESTIGATE (same at all three).
- worst case: Moderate, INVESTIGATE (same at all three).
- guide-based: Low-Moderate, INVESTIGATE (lower at the lowest level).
- privilege only: Moderate-Very high, INVESTIGATE (higher at the upper level).
- v1: Very low-Low, INVESTIGATE (lower at both levels).
- equal-weight average: Low-Low, MONITOR_REMEDIATE (lower at all three).

Facts:
- No QWK moves by more than 0.05. The largest moves are privilege-only upper (-0.05) and guide-based upper (+0.04).
- Every interval overlaps the primary interval.
- Worst case's upper level equals v3's on S24, and its row is identical to v3's upper row in both runs.

## Files changed
- New: `results/2026-11-15-v2-expert-agreement-s24-single/` (`run.json`, `analysis_stdout.txt`, `scripts/`, `output/`,
  `comparison/`).
- `docs/context/STATE.md`: one dated Implementation line. Not committed, because the file also holds other agents'
  uncommitted edits.
- This note.

## Decisions implemented
- The researcher's 2026-11-15 approval of the S24 single-expert side check. It is not in `DECISIONS.md`; I do not edit
  decision status, so the researcher or the main session should record it.

## Tests and verification
- 369 tests pass (`mvn -o -q clean test`, 0 failures, errors or skips). This count includes the uncommitted azure tests.
  No Java was changed.
- Default-off output is byte-identical to the primary run.
- Two cross-checks, both 0 mismatches: the internal pure-Python point check, and the comparison script against both
  runs.
- Participant-name scan: 5 reviewer strings and their name parts, word-boundary, case-insensitive. It found 0 hits in
  the 17 files of the new folder, and 0 in this note and the STATE line.

## Commits (local, practicum-work, not pushed)
- `ed6f774`: analysis code (scripts).
- `e6f1ffe`: results folder.
- A handoff commit follows with this note.

## What the critic should check
- Byte-identity of the default-off run against `results/2026-11-14-v2-expert-agreement`.
- That S24 is the only card the option adds, and that its consensus equals Expert B's rating.
- The readings where the task was silent. On S24 the gap rules and the alternative reading use one expert. The
  expert-vs-expert measures stay on 29 cards.
- The table above, recomputed with the critic's own code.

## Open questions
- Should the 2026-11-15 approval be written into `DECISIONS.md` (researcher or main session)?
- Is "one expert's rating" an acceptable reference on S24, given that the rating kept every draft value? This is an
  anchoring point and does not affect the arithmetic.
