# Unknown-rule swap: implementable specification (proposal P-044)

_Research-modeler, 2026-11-11. Status: **PROPOSED**, not accepted. It implements the operational form
the researcher accepted on 2026-11-11 (analysis plan 11.7, P-042; researcher decision R-5). No Java,
reference code, data or results were changed. **No output of either swap run has been computed.**
Nothing was tuned._

Tags: **[evidence-backed]** = follows from `SPEC_v3.md`, `nhimg-model.md`, repository data or
arithmetic on the stated rules; **[opinion]** = my judgement, to be ruled on by the researcher.

## 1. Purpose and standing

- Each model keeps its **own** rule for unknown inputs as the primary rule. This is a pre-declared
  sensitivity run. It checks whether a cross-model pattern depends on the unknown rule.
- **Off by default.** With the switch off, every existing output must stay exactly as it is.
- **Reporting:** full tables in an appendix only. One sentence in the main report (template in
  section 6).
- It is never used to choose a model, a rule, a configuration or a threshold. Its outputs are never
  compared with Report 5 labels or expert ratings for any claim.

## 2. Run 1: v3 with the NHIMG rule ("an unknown likelihood input is at least Medium")

### 2.1 Configuration

| Item | Value |
|---|---|
| Config field | `unknownLikelihoodFloor`, values `NONE` (default) and `MEDIUM` |
| Builder | `V3ModelConfig.withUnknownLikelihoodFloor(...)`, in the same style as `withDamageFloor` |
| Config label | `unknownRule=nhimg` when `MEDIUM`. Add it to `describe()`, `equals()` and `hashCode()` so that results record it. Leave the default label unchanged |
| Run name | `v3-unknown-rule-nhimg`, in both arms (Arm 2 primary, Arm 1 sensitivity, as plan 11.1) |

### 2.2 Trigger

- **Likelihood-side signals** (13): D1.1, D1.2, D1.3, D2.1, D2.2, D2.3, D4.3, D3.1, D3.2, D3.3, D5.1,
  D5.2, D5.3. The impact side (D4.1, D4.2, D6.1, D6.2) never triggers the swap.
- **Trigger:** at least one likelihood-side signal has provenance **M**, or **R** (see ambiguity A1).
- A (assumed normal), S, S0 and NA never trigger it. A is a coded value, not an unknown, in v3.
- The accepted wording says "a range that reaches below it". This adds no separate test. The raise
  changes nothing when the low likelihood is already Medium or higher, so "any R" and "an R whose low
  end is below Medium" give identical outputs [evidence-backed].

### 2.3 Where the switch acts

The switch acts at one point: **the likelihood level of the low vector**, after aggregation and before
the matrix lookup.

Order of operations in `bounds()` (SPEC_v3 section 4; `V3RiskModel.bounds`):

1. Build the low and high vectors exactly as now (R9, R10, R15).
2. Evaluate the low vector **without** the floor. Use this unraised likelihood for the **R11 check**
   (see ambiguity A2).
3. Apply R11 to the high vector as now. Evaluate the high vector as now.
4. If the switch is `MEDIUM` and the trigger holds, re-evaluate the low vector with
   `likelihood = MAX(likelihood, MIN(2, highLikelihood))`.
   - Level 2 is "Moderate" in v3's five-level scale. It is the level that corresponds to the guide's
     "Medium" (ambiguity A5).
   - The `MIN(2, highLikelihood)` guard keeps the low likelihood at or below the high likelihood. It
     binds only for an R cell whose ceiling is below 50. No such cell exists in S01-S30: all three R
     cells have ceiling 100 [evidence-backed].
5. Then apply the matrix, the damage floor (R13), R14 and the decision rule (R9) unchanged, using the
   raised low likelihood.

Implementation shape [opinion]: give `evaluate` an optional minimum likelihood level (default 0), and
use it only for step 4. Then `evaluate` with the default is byte-identical to today.

Unchanged:
- the high vector and every high-side output;
- R11, inherent impact (low and high) and the activity escalation;
- the D4.3 cap and the matrix choice;
- the action text table.

### 2.4 Outputs

- `likelihood[0]` reports the raised level.
- New field `unknownFloorApplied` (boolean): true if step 4 changed the low likelihood level. It is
  written only in swap runs.
- Driver (reporting only): computed as now from the unraised low vector. In swap runs, append
  `unknown floor` when `unknownFloorApplied` is true.
- Results directory: `results/<date>-unknown-rule-swap/`, with configuration, commit and inputs, as
  required for every run.

### 2.5 Perturbation

- The dimension-level families of plan 11.2 run with the switch on for both the baseline and the
  perturbed vectors.
- A perturbation that sets a likelihood-side cell to M (F1, F2, F3) therefore also triggers the floor.
- The v3 perturbation contract in SPEC_v3 section 8 (14 eligible scenarios; 37/65, 24/65, 24/113, after the
  2026-12-05 post-hoc behavior recode; was 16 scenarios, 47/77, 29/77, 30/134) is a switch-off result and must
  still be reproduced with the switch off.

### 2.6 Expected effects (structural, to be checked by the run; derived from the spec, not computed on data)

1. **Cards with no likelihood-side M or R give identical outputs** with the switch on or off
   [evidence-backed].
2. **The high side never changes.** Low likelihood never falls. Low risk never falls
   [evidence-backed: every step is monotone].
3. **Inputs that trigger the swap in S01-S30 (fact from `scenarios_v3_signals.json`, input counts
   only):**
   - _Updated 2026-12-05 for the post-hoc behavior recode (D3.1-D3.3 = M on S02, S03, S05, S08, S17,
     S19, S21, S22, S23, S24, S30); recount by a `python3 -I` script that reproduces the earlier counts
     (2 and 18) on the pre-recode file._
   - Arm 1: S02 (D5.2 = M and D3.1-D3.3 = M), ten more cards with D3.1-D3.3 = M (S03, S05, S08, S17, S19,
     S21, S22, S23, S24, S30) and S29 (D4.3 = R [25, 100]), so 12 cards. Under reading A1-b, the 11 cards
     with an M trigger. (Before the recode: S02 and S29, 2 cards; S02 only under A1-b.)
   - Arm 2: 17 cards have D4.3 = M; four of the 11 D3 cards are not among them (S08, S17, S19, S30);
     S29 has D4.3 = R. That makes 22 cards (21 under A1-b).
     (Before the recode: 18 cards, 17 under A1-b.)
   - So the swap tests D4.3 in Arm 2 and, since the recode, D3 on 11 cards in both arms.
   - For reference, on `scenarios_v3_signals_v2.json` (the coding-rule v2 file the reported runs read): 22
     cards in Arm 1 and 26 in Arm 2 (R cells S09, S13), same script.
4. **When the high likelihood is Very high** (any M other than D4.3, or another high cell at 100):
   - Under the tailored matrix with defaults, no decision changes and no evidence-gap flag changes.
     Only the low risk level can rise.
   - Reason: the new low risk is matrix[Moderate][impact low], with the floor. That is at most
     Moderate for impact up to Moderate, so the decision stays INVESTIGATE. For impact High or Very
     high it is High, which the damage floor already gave.
   - The high risk, matrix[Very high][impact high], is always above the new low risk.
     [evidence-backed, arithmetic on SPEC_v3 section 3]
5. **When D4.3 is the only likelihood unknown,** the high likelihood is at most High because of the
   cap at 75.
   - If inherent impact is Very low in both vectors, the low and high risk are both Low. The gap
     closes and the **decision falls** from INVESTIGATE to MONITOR_REMEDIATE.
   - So the swap is **not** monotone in the decision, and the number of evidence-gap cards can only
     fall. This is the expected direction of the guide's rule, not a defect [evidence-backed for the
     arithmetic; opinion on interpretation].
6. Under the sensitivity configurations of SPEC_v3 section 9 (NIST matrix, floor off, cap 50/100),
   items 4 and 5 do not necessarily hold. Those configurations are not part of the swap run unless
   the researcher adds them.

### 2.7 Verification tests (synthetic; hand-computed from SPEC_v3)

Expected values for V2 to V7 were hand-computed, then checked with a scratch script outside the
repository. The "Off" column used the unchanged reference `run()`; the "On" column used an in-memory
re-implementation of section 2.3. No repository code or data were changed, and no S01-S30 card was
evaluated with the switch on. Unlisted signals are S0 = 0. "Off" = default; "On" = `MEDIUM`.

| # | Input | Off | On |
|---|---|---|---|
| V1 | Any vector with no likelihood-side M or R | (as now) | Identical to Off, field by field |
| V2 | D5.2 M; D4.1 S 25; D6.1 S 25 (impact Low) | Likelihood VL-VH; risk VL-High; gap; INVESTIGATE | Likelihood Moderate-VH; risk Low-High; gap; INVESTIGATE; `unknownFloorApplied` true |
| V3 | D4.3 M; D4.1, D4.2, D6.1, D6.2 S0 (impact VL) | Likelihood VL-High; risk VL-Low; gap; INVESTIGATE | Likelihood Moderate-High; risk Low-Low; **no gap; MONITOR_REMEDIATE** |
| V4 | D4.3 R [25, 100]; D4.1 S 25; D6.1 S 50 (impact Moderate) | Likelihood Low-High; risk Low-High; gap; INVESTIGATE | A1-a: likelihood Moderate-High; risk Moderate-High; gap; INVESTIGATE. A1-b: identical to Off |
| V5 (R11 order) | D4.1 A; D4.2 A; D5.2 M; D6.1 S 75 | R11 not applied; impact Moderate both; risk Low-High; gap | R11 **still not applied**; impact Moderate both; risk Moderate-High; gap; INVESTIGATE. (If R11 read the raised likelihood, high impact would become High and high risk Very high: the test must fail in that case) |
| V6 (escalation) | D3.1 M; D4.1 S 25; D6.1 S 25 | Likelihood VL-VH; risk VL-High; gap; INVESTIGATE | Likelihood **Moderate**-VH (not High: the floor acts after escalation); risk Low-High; gap; INVESTIGATE |
| V7 (guard) | D1.2 R [0, 25] (synthetic; ceiling below 50); D4.1 S 25; D6.1 S 25 | Likelihood VL-Low; risk VL-Low; gap; INVESTIGATE | A1-a: likelihood Low-Low (raised only up to the high level); risk Low-Low; no gap; MONITOR_REMEDIATE |
| V8 | D4.3 NA; D1.2 A; no M or R | (as now) | Identical (NA and A do not trigger) |
| V9 (property) | Random vectors over all codes | | High outputs identical to Off; low likelihood ≥ Off; low ≤ high for likelihood and risk |
| V10 (regression) | All 30 scenarios, both arms, switch off | 60/60 expected outputs and SPEC section 8 perturbation totals | n/a |

## 3. Run 2: NHIMG-based model with the v3 rule ("an unknown starts at 0")

### 3.1 Configuration

| Item | Value |
|---|---|
| Config field | `unknownFactorLow`, integer, default **3**, swap value **0** |
| Config label | `unknownRule=v3` when 0 |
| Run name | `nhimg-unknown-rule-v3` |

### 3.2 Where the switch acts

- One cell of the table in `nhimg-model.md` section 6: **U, likelihood factor → low vector value**.
  It changes from 3 to `unknownFactorLow`.
- It acts on factor values **before** the likelihood average and before the HUMAN usage rule.
- Unchanged:
  - the high value (9);
  - p codes (low = the stated score, as with v3's R15);
  - impact `lo-hi`;
  - the bands, the matrix and all overrides;
  - the decision rule (N10);
  - `unknownFactorCount` and the unknown-data share.

### 3.3 Expected effects (structural)

1. Each U factor lowers `likelihoodMeanLow` by 0.75. The low level can only fall or stay the same.
   The high side is unchanged. A gap can only open or stay open [evidence-backed].
2. **The decision can move either way:**
   - it falls when a gap card's low level drops (for example High to Medium gives HIGH to
     INVESTIGATE);
   - it rises to INVESTIGATE when a card without a gap and with a level below Medium gains a gap.
3. Overrides that fire on both vectors (LEAK, COMP) pin the output, so no change.
   DORM-ADM keeps both vectors at High or above.
4. **Scope on S01-S30 (fact from the first-pass coding, inputs only):** ownership is U on 27 cards,
   age on 22, exposure on 14 and usage on 2. So this run touches almost every card. The first-pass
   codes are provisional (P-029). The swap run uses whatever input is primary at the time.

### 3.4 Verification tests (factor API, as `nhimg-model.md` section 9)

Factors: P = impact, E = exposure, G = age, O = ownership, Us = usage. "unk" means a U code.

| # | Input | Default (3) | Swap (0) |
|---|---|---|---|
| N1 | P 1; E 1; G 1; O unk; Us 2 (= T6) | Low mean 1.75, Note; high 3.25, Low; gap; INVESTIGATE | Low mean 1.0, Note; high unchanged; gap; INVESTIGATE |
| N2 | P 9; E 3; G 4; O unk; Us 4 | Low 3.5 Medium → High; high 5.0 Medium → High; no gap; HIGH | Low 2.75 Low → Medium; high High; **gap; INVESTIGATE** |
| N3 | P 1; E 1; G 1; O 1; Us 2p (= T9) | (as T9) | Identical (p codes unchanged) |
| N4 | P 1; E unk; G 1; O 1; Us 2; LEAK ext | Critical both | Critical both (override pins) |
| N5 | HUMAN yes; Us unk | Low usage MAX(3, 7) = 7 | Low usage MAX(0, 7) = 7 |
| N6 | Any card with no U | (as now) | Identical |
| N7 (property) | T10 random completions | low ≤ completed ≤ high | Still holds |
| N8 (equivalence) | Any input | n/a | Output equals variant N-S2 exactly |

## 4. The weighted-average model (B2) in the swap runs

- B2 already uses v3's rule (unknown low = 0; `baselines.md` comparison table). The accepted wording
  of 11.7 names only v3 and the NHIMG-based model, so **B2 is unchanged in both runs** (ambiguity
  A3).
- So a "common unknown rule" holds for all three models only in Run 2. In Run 1, v3 and the
  NHIMG-based model share the NHIMG rule and B2 keeps the v3 rule.
- The main-report sentence must say so.

## 5. Ambiguities needing a researcher ruling (before the java-implementer builds)

| # | Point | Options | My recommendation | Effect |
|---|---|---|---|---|
| A1 | Does an **R** (partial range, stated floor) trigger the v3 floor? | **a** M or R (the accepted wording); **b** M only | Build **a**, as accepted. Note that **b** mirrors the NHIMG model more faithfully, where a stated floor (p) gets no Medium floor [opinion] | S29 only, in both arms (input fact). b removes S29 from the triggered set |
| A2 | Does R11 read the raised or the unraised low likelihood? | **unraised**; raised | **Unraised.** The accepted text says the impact side is unchanged. Reading the raised level would make R11 fire on cards where D4.1 and D4.2 are A or NA, and that changes impact [evidence-backed by test V5] | Raised would widen high bounds; not recommended |
| A3 | B2 in Run 1 | unchanged; give B2 an NHIMG-style rule | **Unchanged** (accepted text). Giving B2 a likelihood floor needs a new rule, because B2 has no likelihood level [opinion] | Wording of the main-report sentence |
| A4 | Floor at likelihood level, or at signal level (set an unknown signal's low value to 50)? | likelihood level; signal level | **Likelihood level**, as accepted. Because v3 takes the MAX, the two are identical except for D3: a D3 signal at 50 is escalated to 75, which would give High, not Medium [evidence-backed, test V6] | D3 unknowns only; none in S01-S30 (input fact) |
| A5 | Which v3 level equals the guide's "Medium"? | level 2 (Moderate) | **Level 2.** It is the middle of v3's five levels, as Medium is the middle of the guide's three bands [opinion] | n/a |
| A6 | Asymmetry | (statement, no choice) | NHIMG's own rule acts per factor before averaging. With one U and three Low factors, the NHIMG low likelihood can still be Low. Run 1 instead guarantees a Moderate low likelihood in v3. The accepted wording follows the guide's sentence ("at least Medium likelihood"), which is variant N-S3, not the model's factor-level reading N8. This should be stated in the appendix [evidence-backed] | Appendix wording |
| A7 | Run 2 equals N-S2 | report once or twice | Same code path. Report N-S2 as the single-variant row (section 7 of `nhimg-model.md`), and Run 2 as the full perturbation and pattern run under plan 11.2 and 11.4 [opinion] | Avoids duplicate tables |

## 6. Main-report sentence (template, filled in after the run)

"Under a common unknown rule (v3 and the NHIMG-based model each run with the other's rule; the
weighted-average model keeps its own, which equals v3's), [k of n] cross-model patterns kept their
classification; [list] changed (Appendix X)."

## 7. Effect on results

- **Primary results:** none. The switch is off by default.
- **Agreement with Report 5 labels and experts:** unchanged, and not computed for the swap runs.
- **Before and after:** not applicable, because nothing primary changes.
- **New outputs:** two appendix runs.
