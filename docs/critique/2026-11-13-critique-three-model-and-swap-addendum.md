# Addendum: second independent review of the three-model build and the unknown-rule swap (2026-11-13)

Reviewer: independent-critic (second pass). A first critique of the same material was filed minutes
earlier: `2026-11-13-critique-three-model-and-swap.md` (with `...-OUTPUT-DETAIL.md`, and P-045 to P-047,
Q46 to Q48). I did not know of it when I started. I did not edit it. This addendum records (A) what I
recomputed independently, which closes the "verified by the author only" gap named in its section 3.5,
(B) points the first critique does not make, and (C) where I agree. Where I agree, I do not repeat the
argument.

**Blinding.** The researcher is blind to model output. Section 3 below contains output-dependent counts
(my own recomputation and comparisons of the result files). **The researcher should not open section 3
or section 4 before finishing their own coding.** Sections 1, 2 and 5 contain no model output.
I did not open the sealed expert responses, the evidence-label files or the NHIMG first-pass score tables.

Tags: **[evidence-backed]** = supported by code, spec text, repository data or a number I computed
(method given); **[opinion]** = reasoned judgement the data cannot settle.

## 1. Summary table (new or changed points only)

| # | Severity | Issue | Action |
|---|---|---|---|
| A1 | High | The two swap runs are not comparable in strength: run 1 can only move a handful of v3 inputs, run 2 touches almost every NHIMG card. A sentence "patterns held under a common rule" will be close to true by construction for v3 | Report cards touched per run beside every classification; do not use "common unknown rule" |
| A2 | Medium | The weighted-average model cannot reach High or Critical on any S01-S30 card, even on its worst-case vector. Its role as a comparator is structurally limited, and "compression" is not a finding | Report the reachable range as a structural fact before any agreement comparison |
| A3 | Medium | Driver contradiction also changes the action text of floor-test cards (agrees with the first critique; adds the "which cards" evidence in section 3) | P-045 |
| A4 | Low | `nhimg-model.md` section 7 describes N-S2 as "The guide's unknown rule". N-S2 removes the guide's floor. Run 2 inherits the confusion | Reword the variant table |
| A5 | Low | The first-pass `run.json` hashes of two changed source files no longer match the files on disk (code was edited by the swap). Outputs are still byte-identical (I re-ran) | Note in the first-pass run record that hashes predate the swap edit |

Verification result: every headline number I recomputed reproduces (section 3). No evidence of tuning toward
labels was found (section 5).

## 2. How I verified (reproducible; scripts in the scratchpad, not in the repository)

Scratchpad: `/private/tmp/claude-501/-Users-vinit-khera-nhi-experiment/d27a02f6-837c-4ad2-b615-bf46b4e3611b/scratchpad/`

1. **Clean rebuild and tests.** Copied `src/`, `pom.xml` and docs to `scratchpad/repo/` (excluding `results/`,
   `.git`, `target/`), ran IntelliJ's bundled Maven `mvn -o test`. Result: 220 tests, 0 failures, BUILD SUCCESS.
   This is a full rebuild, not the recorded summary, and `results/` was untouched.
2. **Off-by-default and swap reproduction.** Compiled the same 46 source files with `javac --release 21` into
   `scratchpad/cls/` and ran `ThreeModelRunner` three times (no options; `--v3-unknown-floor=medium`;
   `--nhimg-unknown-factor-low=0`). `diff -r` against `results/2026-11-11-three-model-first-pass/java/output`,
   `run1-v3-unknown-rule-nhimg/java/output` and `run2-nhimg-unknown-rule-v3/java/output`: **all three
   identical** (every file). This reproduces every CSV, including the 7163 perturbation rows, the fleet runs
   and the queues, from the current code.
3. **Reference check.** `python3 -I docs/nhi-v3-reference/reference/nhi_v3_reference.py --check`: all match.
4. **Independent v3 swap recompute** (`swapcheck.py`, my own implementation of spec 2.3 on the unchanged
   reference `evaluate`/`bounds`): 60 of 60 rows match run 1 on risk bounds, decision, gap, low and high
   likelihood and `unknownFloorApplied`. (The first critique did the same; this is a second recompute.)
5. **Baselines recompute** (`base.py`, from the data file and the reference only; B2 with exact fractions,
   B1 and B3 from the definitions in `baselines.md`): decision counts for v3, weighted-average, B1 and B3 in
   both arms match `decision_distribution.csv` in every cell. The D-008 "27/30" for B3 matches Arm 1
   (Arm 2 differs; Q45).
6. **v3 perturbation totals** (`pert.py`, one signal at a time, from the reference): 16 eligible scenarios,
   missing 47/77 with 34 decisions changed, incorrect 30/134. These equal the SPEC section 8 contract
   (`perturbation_expected.json`) and the Java totals.
7. **NHIMG internal consistency.** From the `nhimg_baseline.csv` columns I recomputed the likelihood band
   from the mean and the matrix level from the bands for both sides of all rows in the three folders (480
   side-rows). All agree except the N-S3 rows, which differ by design (likelihood-level floor). This checks
   the band, matrix and N-S3 logic. It does **not** recompute the factor means from the codes or the impact
   rule, because I did not open the first-pass code tables (blinding). So the NHIMG model is still not
   independently recomputed end to end.
8. **Hashes.** SHA-256 of `V3RiskModel.java`, `ThreeModelRunner.java`, the swap spec, `SPEC_v3.md`, the signals
   file and the first-pass codes file equal the values in the swap `run.json`.

## 3. OUTPUT-DEPENDENT FACTS (researcher: do not open until your coding is finished)

**3.1 The two swap runs differ greatly in how much they can move anything (A1) [evidence-backed].**
- Likelihood-side cells of the signals file (13 signals x 30 cards = 390 per arm): Arm 1 has 332 assumed-normal
  (A) cells and 2 unknown cells (1 M, 1 R). Arm 2 has 315 A cells and 19 unknown cells (18 M, 1 R). So
  run 1 can touch 2 cells in Arm 1 and 19 in Arm 2, out of 390. (Counts from `scenarios_v3_signals.json`.)
- Effect on the run 1 baseline: low likelihood raised on 1 card in Arm 1 and 7 in Arm 2; no high-side output
  changes; the decision counts per level and the number of gap cards are the same as the switch-off run in
  both arms.
- Effect on the run 1 perturbation summary (116 v3 rows): decision-changed differs on 6 rows (3 of them
  "ALL" rows, all in the F4 families), gap-opened on 2, gap-closed on 4, high-level-changed on 0, low-level
  changed on 62 (a policy-free outcome that can only move because the low end rose).
- Run 2 perturbation summary (60 NHIMG rows): decision-changed differs on 43 rows, gap-opened on 5,
  low-level-changed on 41. The "ALL" decision-change rates fall sharply for F1-N, F2-N and F3-dim-N.
- Reading [opinion]: run 1 is close to a null test on decisions by construction (the spec says so in 2.6
  items 4-5), run 2 is a large change dominated by the NHIMG ownership-unknown convention. So the single
  main-report sentence will mostly describe the NHIMG side. The sentence cannot support "the patterns do
  not depend on the unknown rule" for v3, because the v3 rule was barely exercised.
- Evidence against: run 1 may legitimately find little because v3's INVESTIGATE rule already absorbs
  unknowns; "robust" can then be a true finding about v3.
- **Test:** report, per run, the number of cards and cells touched, and add to run 1 the arm-3-style
  companion (all A set to M) with and without the floor, which exercises the rule on the 330-odd A cells.
  The F3b family (all A to M at once) already exists in the protocol; its swap-on rows are in the run
  summaries and should be shown next to the baseline-level result.

**3.2 Weighted-average model reach (A2) [evidence-backed].**
- Maximum mean-of-dimension-means over all 60 high vectors is about 40.3. The High cut-point is 62.5 (the
  cut-points are frozen in `baselines.md`). So no S01-S30 vector, worst case included, can reach High or
  Critical. Its High/Critical decision counts are 0 in both arms because of the scale, not because of how it
  scores any particular card.
- Consequence [opinion]: any model-vs-expert comparison for this model on S01-S30 will measure the
  distance between a compressed scale and the experts' scale. Against an expert panel that rates some
  cards High or Critical, the model has zero chance on those cards by construction. That is a valid
  property of "full compensation", but it is a property of cut-points chosen without data (documented as
  not tuned), and it makes the comparison close to uninformative at the top of the scale.
- Evidence against: the plan pre-declared this (baselines.md predicted compression); the cut-points are
  the natural round-half-up on the 0-100 scale, and moving them after seeing the outputs would be tuning.
- **Test (analysis, not a tuning step):** report the reachable range and also a rank-based agreement
  (Spearman or Kendall on the continuous total T), which does not depend on the cut-points. State in the
  plan that rank outcomes are primary for this model.

**3.3 Action text on floor-test cards (A3) [evidence-backed].**
- In run 1, Arm 2, three cards (S25, S26, S27) carry the driver "Impact only/damage floor/unknown floor",
  with raised low likelihood Moderate and impact High. S25 and S26 change action text from the floor-only
  "Review now, with a named owner: confirm the access is needed, scoped and monitored" to "Fix now, with a
  named owner", with the decision HIGH unchanged. S27 keeps "Act now and confirm the missing fact".
  The row-level facts are the same ones the first critique cites (OUTPUT-DETAIL); I confirmed them
  separately from the CSV.
- A unit test (`V3UnknownRuleSwapTest.driverIsFromTheUnraisedLowVectorWithUnknownFloorAppended`) pins the
  contradictory driver, so the behaviour is deliberate, not accidental.
- `changed_card_counts.txt` counts "any output changed" but states that the driver column is excluded, and
  it does not report the action-text-only changes separately. Two of the 7 changed Arm 2 cards in the swap
  are action-text-only changes (decision, risk range and gap unchanged).

## 4. Other output-dependent facts

- The first-pass `run.json` records `NhimgConfig.java` and `ThreeModelRunner.java` hashes that differ from
  the files now on disk (the swap edited both). The first-pass outputs still reproduce byte for byte (section
  2, item 2), so no result is affected; the record is stale about the code, not about the results (A5).
- Run 1's NHIMG file contains only the primary configuration, and run 2's contains only the swapped one. The
  six-configuration first-pass file is therefore the only place where N-S3 outputs exist, and N-S3 has no
  perturbation rows anywhere (variants are baseline-only). Any "v3-swap against N-S3" pairing (the first
  critique's P-046) needs a new perturbation run, not a re-read of existing files.

## 5. Points without output content

**5.1 Variant labelling (A4) [evidence-backed].** `docs/research/nhimg-model.md` section 7 lists N-S2 as
"No unknown floor (U low = 0)" with the isolating question "The guide's unknown rule". The guide's rule is
"Score unknown as at least Medium likelihood" (STATE, 2026-11-13 check), so removing the floor is the
opposite of the guide's rule. Run 2 is therefore "NHIMG-based with v3's rule", and calling N-S2 "the
guide's unknown rule" invites a reader to misread it. [opinion] Reword to "no floor (v3's rule)".

**5.2 Tuning check [evidence-backed].** I searched `src/main/java/com/nhi/experiment/threemodel` for any
use of Report 5 labels or expert data: no read of either (the only hits are labels in the sense of text
names). The swap's level 2 (Moderate) and the trigger set were fixed in the spec before any output (spec
header: "No output of either swap run has been computed"), and the run notes say no label comparison was
made. The one post-label change in this period is the S29 recoding, which the researcher's record
already describes as a coding change. I found no parameter tuned toward labels or ratings.
Residual risk [opinion]: the NHIMG impact tier steps (C = 6, 8, 9) go beyond the guide (R-6 and V-G
disclose this); they were frozen before scoring but chosen by the same agent that wrote the v3 crosswalk.

**5.3 Verification and validation wording [evidence-backed].** New code, `run.json` files and run logs say
"verification ... not validation". Legacy v3 report text (`Step 1: Baseline scoring and validation`,
`v3_step1_validation.csv`, class `V3BaselineValidation`) still uses "validation" for agreement with expected
outputs and with Report 5 labels; P-006 is Proposed and not applied. Status: partly resolved.

**5.4 Independence check [evidence-backed].** No employer, customer or internal content found in the
files I read (code, specs, run records). The scope of my reading excluded the sealed responses and the
researcher's evidence-label files.

## 6. Where I agree with the first critique

- Items 1 to 10 of its table. In particular: the swap pairing (its item 1; my A1 adds the strength
  asymmetry), the NHIMG range not being a bound (item 2; I did not re-derive the 25 and 61 row counts),
  the driver/flag split (item 3), Q38 and Q42 (item 4), provenance (item 6), same-agent cross-checks
  (item 7, now partly closed by section 2 above).
- Its statement that the NHIMG model, the weighted-average model and the perturbation rows were "verified
  by the author only": now partly closed. Items 2 and 5 of section 2 above recompute the weighted-average,
  B1, B3 and v3 numbers independently, and item 2 reproduces every perturbation row by re-running the code.
  Re-running the same code is verification of reproducibility, not an independent second implementation.
  The NHIMG model's factor means and impact rule, and the perturbation row logic for the NHIMG and
  weighted-average models, still have no independent implementation outside the implementer's own
  Python cross-check.

## 7. Status of earlier critique items (changes from this pass only)

| Item | Status | Basis |
|---|---|---|
| C1 verification vs validation | Partly resolved (unchanged) | See 5.3 |
| C8 17-scenario perturbation | Resolved in the implementation; v3 contract totals independently reproduced | Section 2 item 6 |
| P-001 baselines | Resolved in the implementation; B1, B2, B3 decision counts independently recomputed | Section 2 item 5 |
| New: comparator reach (A2) | Open | Section 3.2 |

## 8. Proposals and questions added

- Question **Q49** (OPEN_QUESTIONS.md): how to treat the weighted-average model's limited reach (A2).
- No new decision proposal. The driver fix (P-045), the swap pairing (P-046) and the NHIMG range fact
  (P-047) from the first critique cover the rest. A1 is addressed by P-046's sentence rewording if the
  researcher adds "cards touched per run".
