# Java-implementer: three-model study built and run (verification only)

## What was done
- Built a new package, `com.nhi.experiment.threemodel`. `model3` was not edited: the v3 pipeline output is
  byte-identical to `results/2026-11-11-contract-reissue-s29/java/output`.
- **NHIMG-based model**, built as specified in `nhimg-model.md` revision 2:
  - impact from the three-part rule in `nhimg-card-scores.md` 2.1;
  - unknown floor 3 at factor level (N8); p codes have a high value of 9;
  - the 3 x 3 matrix and the raise-only overrides;
  - the N10 decision policy and the rank key;
  - variants N-S2, N-S3, N-S4, N-S6 and V-G.
- **NHIMG inputs:** a JSON transcription of the first-pass AI codes in `nhimg-card-scores.md` section 3,
  at `src/main/resources/threemodel/nhimg_card_codes_first_pass.json`. These are first-pass codes. They
  are not an approved data addition and await the researcher's re-coding (R-3, Q21).
- **Weighted-average model:** B2 exactly as defined, using exact rationals, with weight variants (a) and
  (b) as descriptive extras. Also built **B1**, **B3** and **B3-A**. B3 uses unchanged v3 on the high
  vector.
- **Common perturbation protocol** (plan 11.2 and 11.2a), run on all 30 scenarios for v3 (Arm 2 and
  Arm 1), the weighted-average model (Arm 2 and Arm 1) and the NHIMG-based model:
  - v3 and weighted-average families: F1, F2, F2-fleet, F3a, F3b, F3-dim, F4a, F4b, F4-dim.
  - NHIMG families: F1-N, F2-N (any rule), F2-N-all, F2-fleet-N (including "no activity data"),
    F3-N-a, F3-N-b, F3-dim-N, F4-N-a, F4-N-b, F4-dim-N.
  - Outcomes recorded: decision change and its direction, gap opened or closed, low and high level
    change, width change, rank displacement, top-10 membership, and Kendall tau-b plus top-10 overlap
    for the fleet runs.
- **Not built:**
  - the unknown-rule swap (instructed not to build; its spec P-044 is not accepted);
  - the F4-N ±1-band sensitivity (not defined enough to build, Q40).
- **Gap cards G01-G03:** neither v3 signal codes nor NHIMG factor codes exist for them, so they were
  skipped.

## Files changed
- New main code, in `src/main/java/com/nhi/experiment/threemodel/`: `ModelOutcome`, `RangeDecision`,
  `PriorityQueueStats`, `PrivilegeOnlyBaseline`, `WeightedAverageModel`, `WorstCaseBaseline`,
  `NhimgCodes`, `NhimgConfig`, `NhimgModel`, `NhimgCardLoader`, `PerturbationProtocol`,
  `ThreeModelRunner`.
- New tests, in `src/test/java/com/nhi/experiment/threemodel/`: `NhimgModelTest` (17),
  `NhimgCardCodesTranscriptionTest` (4), `BaselinesTest` (12), `PerturbationProtocolTest` (9).
- New data transcription: `src/main/resources/threemodel/nhimg_card_codes_first_pass.json`.
- New run script: `run-three-model-java.sh`.
- `results/2026-11-11-three-model-first-pass/`.
- `docs/context/OPEN_QUESTIONS.md` (Q38-Q45 added), `docs/context/STATE.md` (Implementation only),
  and this note.

## Decisions implemented
P-015 (B1, B2, B3), P-019 (three-model lineup), P-020 remainder and P-030 (NHIMG revision 2), P-025
(impact rule), P-029 (first-pass codes used only for building), P-021 and P-041 (perturbation protocol,
dimension-level definitions).

## Test results
- `mvn -q clean test`: **191 tests**, 0 failures, 0 errors, 0 skipped (149 existing, 42 new).
- Hand-checked cases:
  - nhimg-model.md section 9, T1-T9 and T11; T10 as a random-completion property test;
  - the guide-anchor check of the impact rule;
  - S05, S08, S16 and S24 worked by hand;
  - the baselines.md requests (a) B1 low 2 / high 4; (b) one signal at 100 gives level 0 under B2 (by
    dilution); (c) B3 equals the v3 high half on all 60 scenario-arms;
  - B2 cut-points round half up exactly.
- The transcription test re-parses the markdown. Every code, deciding part and flag matches. The
  model's impact equals the coder's Impact column on all 30 cards, and the section 4 counts are
  reproduced.
- The reference contract is reproduced. On the SPEC section 8 eligible set, the per-cell v3 families give
  missing 47/77 (34), degraded 29/77 (23) and incorrect 30/134 (30). Degraded here is built as one
  range cell, and it gives the same totals as the reference's two-run method.
- Python cross-check (`scripts/crosscheck_three_model.py`):
  - it is a second implementation by the same agent, so it is not independent;
  - v3 comes from the reference-pack `bounds` and `decide`;
  - all 600 baseline rows, 7163 perturbation rows, 31 fleet runs and 150 queue positions match.

## Headline outputs (verification and model behaviour; not validation)
Decision counts are LOW / MONITOR_REMEDIATE / INVESTIGATE / HIGH / CRITICAL, then gaps:

| Model | Counts | Gaps |
|---|---|---|
| v3 Arm 2 | 0/0/14/12/4 | 16 |
| v3 Arm 1 | 0/1/13/12/4 | 14 |
| Weighted-average Arm 2 | 2/14/14/0/0 | 14 |
| Weighted-average Arm 1 | 3/14/13/0/0 | 13 |
| NHIMG-based (first pass) | 0/0/19/9/2 | 27 |
| B1 Arm 2 | 0/3/19/5/3 | |
| B1 Arm 1 | 4/4/14/5/3 | |
| B3 Arm 2 | 0/0/2/12/16 | |
| B3 Arm 1 | 0/1/2/14/13 | |
| B3-A (both arms) | 0/0/0/7/23 | |

- NHIMG variants: N-S2 0/0/25/3/2, N-S3 0/1/15/12/2, N-S4 0/0/22/8/0, N-S6 0/0/18/8/4.
- V-G is identical to the primary by construction (Q39).
- The weighted-average model gives no HIGH or CRITICAL decision in any arm. This is a fact, and
  baselines.md predicted it as compression.
- 27 of 30 NHIMG cards have a gap. Only three have none: S05 and S21 are CRITICAL through the LEAK
  override (ownership U), and S06 is HIGH (all four factors coded). 25 of the 27 gap cards have
  ownership U; the other two, S08 and S10, have other unknowns.
- B3: 27/30 at High or above in Arm 1, which matches D-008. Arm 2 gives 28/30 (Q45).
- F2 decision-change rates per dimension (Arm 2; NHIMG via the linkage):

  | Model | D1 | D2 | D3 | D4 | D5 | D6 |
  |---|---|---|---|---|---|---|
  | v3 | 0/30 | 2 | 2 | 11 | 3 | 16 |
  | Weighted-average | 10 | 10 | 10 | 10 | 10 | 12 |
  | NHIMG | 1 | 4 | 0 | 8 | 1 | 8 |

  - v3: all changes are downward.
  - Weighted-average: all changes are upward.
  - NHIMG: 19 down, 3 up.
- Report 5 label agreement was not computed.

## Result folder and commits
- `results/2026-11-11-three-model-first-pass/`: `run.json` (configuration, commands, SHA-256 of inputs,
  specs, code and outputs), `java/output/*.csv`, `java_stdout.txt`, `crosscheck_stdout.txt`,
  `maven_test_summary.txt`, `v3_unchanged_check_stdout.txt` and `scripts/`.
- **No commit**, per instruction. HEAD is 229883b and the working tree is dirty. The code is
  identified by its SHA-256 values in `run.json`.

## What the critic should check
- Whether any of the readings in Q38-Q43 is the wrong reading of the plan:
  - override flags are held fixed;
  - F2-N counts no-op rows;
  - C is linked to D6 only;
  - shift no-ops are skipped, and R and S can be shifted above 7;
  - S0 counts as "supported";
  - the B2 rank key orders T(high) before T(low).
- The structural facts in Q44:
  - in v3, missingness can lower the upper bound, through R11;
  - in the NHIMG model, missingness can raise the low bound and the reverse operation can lower it.

  These affect how G2 and G3 can be read.
- That nothing in the NHIMG outputs is presented as more than first-pass coding.
- The NC handling for W and R on S16-S18, S20, S25 and S30: a test confirms that no card's result
  depends on it.

## Open questions
Q38-Q45 are new. Still relevant: Q11, Q21 and Q37 (the swap spec).
