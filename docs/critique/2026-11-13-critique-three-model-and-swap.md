# Independent critique: three-model build and unknown-rule swap (2026-11-13)

Reviewer: independent-critic. Scope: `src/main/java/com/nhi/experiment/model3/` and `threemodel/`, the
tests under `src/test`, `results/2026-11-11-three-model-first-pass/`, `results/2026-11-13-unknown-rule-swap/`,
the swap spec (P-044) and the rulings A1-A3.

**Blinding.** The researcher is blind to model output. This file therefore contains no decision
counts, levels, card-level outputs or distributions. Output-dependent facts that support the points
below are in the companion file `2026-11-13-critique-three-model-and-swap-OUTPUT-DETAIL.md`. The
researcher should not open that file until their own coding is finished. The points here stand on
code, specs and arithmetic alone.

Tags: **[evidence-backed]** = supported by code, spec text, repository data or a number I
computed (method stated); **[opinion]** = reasoned judgement the data cannot settle.

## 1. Summary table (ranked by impact on the paper's conclusions)

| # | Severity | Issue | Short action |
|---|---|---|---|
| 1 | High | The swap does not give a "common unknown rule"; the NHIMG variant that matches v3's swapped rule (N-S3) is omitted from the swap runs | Pre-declare the pairing v3-swap with N-S3, and reword the report sentence |
| 2 | High | In the NHIMG-based primary model an unknown factor's low value (3) can exceed the value of a legitimate completion, so the "range" is not a bound; run 2 partly removes this artefact rather than adopting v3's rule | Report it as a structural fact; add a coherence test; read run 2 differences accordingly |
| 3 | Medium | Driver text and the damage-floor flag disagree in swap runs (your question 1) | Decide the driver's source; add a consistency test; keep a flag column |
| 4 | Medium | NHIMG override flags are held fixed under perturbation, and F2-N counts no-op pairs, so rates are partly structural | Rule on Q38 and Q42 before any NHIMG rate is reported |
| 5 | Medium | The swap leaves untouched the largest v3/NHIMG difference (assumed normal vs unknown), so "does the pattern depend on the unknown rule" is only partly tested | Say so in the appendix; use the F3 family as the companion result |
| 6 | Medium | Provenance: code and results are untracked; NHIMG inputs are first-pass AI codes from the author of the v3 crosswalk | Commit and tag before the sealed responses are opened; label every NHIMG number "first-pass" |
| 7 | Medium | "Verification" is correctly worded, but the cross-checks are by the same agent; only part of the swap output has an independent check (mine) | Independent recompute of the NHIMG side and of the perturbation rows before they are cited |
| 8 | Low | A1 treats a partial v3 range as unknown while the NHIMG model's partial code gets no floor | Disclose in the appendix |
| 9 | Low | Legacy v3 report and CSV names still say "validation" for implementation agreement | Rename when P-006 is accepted |
| 10 | Low | Document inconsistencies (Q37 row, spec header, runner accepts any factor-low value) | Tidy |

Counts: 2 High, 5 Medium, 3 Low (10 points).

## 2. Points the main session asked about

### 2.1 Driver versus damage-floor flag (point 3)

**What the code does [evidence-backed].** `V3RiskModel.assess` builds the driver from
`b.unraisedLow()` and appends "/unknown floor". The action text and `damageFloorApplied()` come from
the raised low vector (`b.low()`). The swap spec 2.4 says "driver computed as now from the unraised
low vector", so the implementer followed the spec literally. The implementation notes in `run.json`
state the consequence.

**Why it matters [evidence-backed, by arithmetic].** The damage floor applies when impact is at
least High and the matrix result is below High. The swap raises the low likelihood. If the raised
matrix cell is already High, the floor no longer fires in the raised vector, but the unraised vector
still has it. So the driver can say "damage floor" while the flag is false, and the action text
(chosen from the raised vector) is then the non-floor text. The spec itself notes this arithmetic in
2.6 item 4 ("for impact High or Very high it is High, which the damage floor already gave"). The driver
can also begin "Impact only" (unraised likelihood 0) beside a raised likelihood of Moderate.

**Independent check.** I recomputed all 60 v3 rows of run 1 with my own implementation of spec 2.3
(script in the scratchpad, using the unchanged reference `evaluate`; method in section 6). Risk bounds,
decision, gap, low likelihood, low impact and `unknownFloorApplied` match in 60/60 rows. In the swap
run, the driver contains "damage floor" while the raised low vector's floor is false on 3 rows (count
only; which rows are in the companion file).

**Evidence for the implementer's reading.** The driver is "reporting only" (spec 2.4), the decision is
unaffected, and showing the unraised driver preserves why the card was High before the swap. The
column set of the swap CSV has no `damageFloorApplied` column, so nothing downstream consumes the
flag.

**Evidence against / my assessment [opinion].** D-007 ties the floor to a specific action ("floor-only
High: review action"). A reader cannot tell from the swap CSV why two outputs with the same decision
carry different action texts. Where the two disagree, the driver misdescribes the evaluated vector.
This is a spec-level ambiguity, not an implementer error. Floor-prevalence statements (P-011, P-014)
would also depend on which source is used.

**Test that would settle it.** Add a consistency property over random vectors, both switch settings:
the driver contains "damage floor" if and only if the floor flag of the vector that fed the action
text is true; and "Impact only" appears only when that vector's likelihood score is 0. Choose one of:
(a) driver from the raised vector with a separate "unknown floor" token; (b) keep the unraised driver
but add columns `damageFloorApplied` and `damageFloorAppliedUnraised`. This needs a decision; I propose
it as P-045.

### 2.2 NHIMG variants omitted in swap runs (point 1)

**Facts [evidence-backed].** Run 2's `nhimg_baseline.csv` has one configuration ("primary
unknownRule=v3"); the first-pass run has six (primary, N-S2, N-S3, N-S4, N-S6, V-G). Run 1 keeps the
NHIMG primary at factor-level floor 3. Perturbation in both runs uses a single NHIMG configuration.
`V3ExperimentRunner` has no swap option.

**Does the omission fit the spec?** Yes on the letter [evidence-backed]. Plan 11.7 names two runs;
spec A7 says to report N-S2 as the single-variant row and Run 2 as the full run; spec 2.5 and the
run notes keep the Report 5 label harness out of the swap. Run 2 equals N-S2 field by field (my check:
0 differing fields in the 30 rows, script in section 6), so omitting a separate N-S2 row loses nothing.

**Why it still matters [evidence-backed + opinion].**
1. Spec A6 states that the NHIMG guide's own wording ("at least Medium likelihood") is variant N-S3,
   a likelihood-level floor, while the NHIMG primary applies the floor per factor. v3's swap is a
   likelihood-level floor. So the one NHIMG configuration that shares v3's swapped rule is N-S3, and it
   is the one left out. In run 1, v3 (likelihood-level floor) is set beside the NHIMG primary
   (factor-level floor, different rule). The main-report sentence template ("Under a common unknown
   rule ...") would be inaccurate for run 1 [opinion on wording, fact on the code].
2. The NHIMG variants N-S4, N-S6 and V-G interact with unknown handling only through the unknown
   low value; omitting them is defensible. N-S3 is the exception.
3. Whether a cross-model pattern "depends on the unknown rule" is only answerable if each pair of
   models shares the rule being tested. Currently one pair does (run 2) and one does not (run 1).

**Test.** Run the existing N-S3 configuration through the same perturbation protocol (no new model code;
the configuration exists) and report v3-swap against N-S3 as the run 1 pairing, appendix only. Proposed
as P-046. Pre-declare it before the researcher sees any swap output.

## 3. Other issues

### 3.1 [High] The NHIMG primary range is not a bound on its own completions (point 2)

**Evidence [evidence-backed, spec arithmetic].** `NhimgModel.factorValue` gives an unknown likelihood
factor a low value of `unknownFactorLow` = 3. Spec test N1 (P 1; E 1; G 1; O unknown; Us 2): default low
likelihood mean 1.75. A completion with O = 1 has mean (1+1+1+2)/4 = 1.25, which is below the stated
"low". So the interval [low, high] does not contain a possible true value. This follows from applying a
floor at factor level to a factor that could legitimately be coded below 3. The implementer's Q44(b)
reports the same effect on perturbation rows (25 rows raised, 61 rows lowered, counts from the
implementer, not re-derived by me).

**Consequences [opinion].** (a) Setting a coded factor to unknown can raise the low risk, which
contradicts the idea that removing evidence only widens a range. (b) F1-N, F2-N and F3-N rates mix
"evidence removed" with "floor artefact". (c) The test T10 property ("low <= completed <= high") is
stated for completions of the unknown cell in a card, so it passes while the property above fails.
(d) Run 2 removes the artefact (low 0), so differences between primary and run 2 partly reflect the
fix, not just v3's rule.

**Evidence against.** The guide's rule is a floor for "unknown", so a floor above a coded low value
may be what the source intends; the model is faithful to the source (nhimg-model.md section 8).
Faithfulness to a rule that is incoherent as an interval is still a finding.

**Test.** Add the property "for every card and every coded factor, replacing the code by U gives a
low vector at or below the original value's evaluation" and report the number of failures under the
primary and under N-S2. Report the finding as structural before classifying cross-model patterns (it
belongs with Q44).

### 3.2 [Medium] Override flags fixed under perturbation; no-op pairs counted (point 4)

Q38 and Q42 are the implementer's own flags. I agree they should be ruled on before rates are
reported [opinion]. Evidence from the question text [evidence-backed]: 55 perturbation rows perturb the
premise of a flag that stays fixed, so the override pins the output (the card cannot change); F2-N
counts every card x dimension pair including pairs where nothing is linked (D3 is a no-op on 27 of 30
cards). Rates computed that way contain structural zeros, and the NHIMG model would look more robust
than v3 for reasons unrelated to evidence. Test: report each rate with and without pinned or no-op
rows, and a pre-stated rule for which one enters a pattern test (plan 11.4).

### 3.3 [Medium] The swap leaves the largest convention difference untouched (point 5)

The researcher ruled (2026-11-13) that v3's A stays 0 and that NHIMG treats unstated as U (N9).
Spec 3.3 item 4 notes that ownership is unknown on 27 cards in the first pass, so run 2 touches almost
every NHIMG card, while run 1 touches only cards with a likelihood-side M or R (spec 2.6 item 3:
2 cards in Arm 1, 18 in Arm 2, by input counts). The two runs therefore differ in how much they test
by an order of magnitude, for input-convention reasons [evidence-backed on input counts]. The
sentence "whether each cross-model pattern holds under a common unknown rule" will mostly report the
effect of the NHIMG input convention in run 2 and of a handful of D4.3 cells in run 1 [opinion]. The
F3 family (assumed normal to missing) is the right companion; the appendix should say the swap is not
the test of the A-versus-U convention. Test: report the share of cards each run touches next to every
pattern classification.

### 3.4 [Medium] Provenance and reproducibility (point 6)

[evidence-backed] The run folders record configuration, commands, input and code SHA-256 and the git
head. I recomputed five of the recorded hashes (V3RiskModel, ThreeModelRunner, the swap spec, the signals
file, the first-pass codes JSON) and all match. But HEAD (229883b) does not contain the code; `model3/`,
`threemodel/`, tests, docs and results are untracked. So no commit reproduces the run, and the hashes
are the only anchor. [opinion] Commit and tag before the sealed expert responses are opened, so
that "models frozen first" (P-022) is demonstrable and not asserted. Also, every NHIMG output rests on
first-pass codes made by the same agent family that wrote the v3 crosswalk (P-029 discloses this). The
run files are labelled "first-pass", which is correct. Keep that label on every table.

### 3.5 [Medium] Verification independence (point 7)

All cross-checks (`crosscheck_three_model.py`, `crosscheck_unknown_rule_swap.py`) are second
implementations by the implementing agent, and the run notes say so. That is honest wording. My own
independent check covers the v3 swap baseline (60/60 rows, section 6) and the Run 2 = N-S2 identity. I
did not independently recompute the NHIMG model, the weighted-average model, the 7163 perturbation
rows or the queue statistics. Those remain "verified by the author only". Test: before any
perturbation rate is cited, recompute a random sample of rows (say 10 per family) from the specs by
someone who has not read the Java.

### 3.6 [Low] A1: R counts as unknown in v3 but p gets no floor in NHIMG (point 8)

Spec A1 itself says option b mirrors the NHIMG model more faithfully. The researcher ruled option a,
which is allowed. Residual asymmetry: it affects one card in v3 (by input) and none of the NHIMG side.
Say so in the appendix. [evidence-backed: spec A1; opinion on materiality]

### 3.7 [Low] Wording: "verification" vs "validation" (point 9)

**Checked [evidence-backed].** New runs (`run.json`, `run_summary.txt`, `ThreeModelRunner` log lines,
`V3UnknownRuleSwapTest` header) say "verification ... not validation" and compare nothing with Report 5
labels or experts. This is correct. Residual: the older v3 outputs still use "validation" for
implementation agreement (`v3_step1_validation.csv`, "Step 1 validation against expected_outputs.json:
60/60 match", report heading "Baseline scoring and validation", class `V3BaselineValidation`), which
P-006 proposes to rename; it is still Proposed. STATE.md implementation entries use "expected outputs"
and "verification" correctly.

### 3.8 [Low] Documentation inconsistencies (point 10)

[evidence-backed] (a) `OPEN_QUESTIONS.md` row Q37 still reads OPEN while the footer note says Q27 and
Q37 are closed. (b) The swap spec header still reads "PROPOSED, not accepted", and says no output has
been computed. DECISIONS.md records approval; the researcher marks the status. (c) The runner accepts
any `--nhimg-unknown-factor-low` between 0 and 9 though documented values are 3 and 0; other values are
labelled but not tested. (d) The STATE.md Implementation note on the three-model run lists "Not built:
unknown-rule swap"; the later swap note supersedes it.

## 4. Conformity with the accepted spec and rulings

| Item | Check | Result |
|---|---|---|
| P-044 trigger: 13 likelihood-side signals, M or R, A/S/S0/NA never trigger (A1, scope ruling) | read `LIKELIHOOD_SIDE`, `hasLikelihoodUnknown` | conforms [evidence-backed] |
| Raise = MAX(L, MIN(2, highL)) after aggregation, before matrix; high side unchanged | read `bounds()`; independent recompute, 60/60 | conforms |
| A2: R11 reads unraised low likelihood | `bounds()` evaluates `low` first, runs R11 on it; test V5 | conforms |
| A3: B2 unchanged; B1, B3 unchanged | runner passes defaults to these | conforms (log line states it) |
| Off by default and byte-identical | recorded `diff` in `off_by_default_check_stdout.txt`; `--check` on the reference: all match; selected swap and v3 test classes pass in my re-run (no `clean`; `results/` untouched) | conforms |
| NHIMG swap = N-S2 | 0 differing fields over 30 cards | conforms; equals by construction |
| Driver source | spec 2.4 | conforms to the spec, see 2.1 for the spec's own problem |
| Label `unknownRule=nhimg` / `unknownRule=v3` | `describe()` | conforms |
| `V3ExperimentRunner` not given a swap option | spec 2.5 and run notes | agree this is right, since that harness sets outputs beside Report 5 labels (spec section 1: never compared) |
| Extra v3 CSV columns only in swap runs | header of `v3_baseline.csv` | conforms; note there is no flag column (see 2.1) |

## 5. Status of earlier critique items

| Item | Status | Basis |
|---|---|---|
| C1 verification vs validation | Partly resolved | New runs use "verification" correctly; legacy file names still say validation; P-006 Proposed |
| C2 circularity | Open, and extended | NHIMG inputs are AI first-pass codes by the v3 crosswalk author; the researcher recoding is pending (R-3) |
| C4 INVESTIGATE as uncertainty sink | Partly resolved | Arm 3 style perturbation (F3b) and worst-case view are built; per-model reporting of range width exists in the protocol; no results interpreted here |
| C5 assumed-normal share | Partly resolved | F3 families exist; the swap deliberately leaves A alone (point 5) |
| C7 no inferential statistics | Open | No bootstrap code exists in the source tree (searched `src/main`); the protocol records rates only |
| C8 17-scenario perturbation | Resolved in the implementation | Common protocol runs on all 30; the old counts are kept as v3 verification targets (reproduced) |
| P-001 baselines | Resolved in the implementation | B1, B2, B3 built and verified; their evaluation against experts is pending |
| D2 S29 | Resolved | Reissue of the reference data (coded as R [25, 100]) |

## 6. How I produced the numbers (reproducible)

- Reference check: `python3 -I docs/nhi-v3-reference/reference/nhi_v3_reference.py --check` (all match).
- Independent v3-swap recompute: a throwaway script in the scratchpad
  (`/private/tmp/claude-501/-Users-vinit-khera-nhi-experiment/d27a02f6-837c-4ad2-b615-bf46b4e3611b/scratchpad/chk.py`)
  loads the reference module, builds low and high vectors itself, applies the spec 2.3 raise, and
  compares with `run1-v3-unknown-rule-nhimg/java/output/v3_baseline.csv`: 60 rows, 0 mismatches.
  Run: `python3 -I chk.py results/2026-11-13-unknown-rule-swap/run1-v3-unknown-rule-nhimg/java/output`
  (from the repository root, path argument relative to it).
- Run 2 vs N-S2: compared `nhimg_baseline.csv` of run 2 with the N-S2 rows of the first-pass file, every
  field except `configuration`: 0 differences.
- Hashes: `shasum -a 256` on the five files named in 3.4 against `run.json`: all equal.
- Tests: `mvn -q test -Dtest='V3UnknownRuleSwapTest,NhimgUnknownRuleSwapTest,V3ExpectedOutputsTest,NhimgModelTest'`
  with IntelliJ's bundled Maven: no failures. I did not re-run the full suite or `clean`; the recorded
  220-test summary is the implementer's, not re-run by me.

## 7. Limits of this review

I did not read the NHIMG card codes, the first-pass scores or the evidence labels (blinding). I did not
re-derive the perturbation row counts quoted from the implementer's questions. I did not review the
accepted analysis plan's statistics, which are outside this task. No new external source was used, so
`SOURCES.md` is unchanged. No employer or internal content was found in the files read.

## 8. Proposals and questions added

Proposed (in `DECISIONS.md`): P-045 (driver and damage-floor flag in swap outputs), P-046 (pre-declare
the v3-swap with N-S3 pairing; report-sentence wording), P-047 (structural fact on NHIMG unknown low
and a coherence test). Questions (in `OPEN_QUESTIONS.md`): Q46 (swap pairing and sentence), Q47 (NHIMG
range coherence), Q48 (independent recompute before rates are cited).
