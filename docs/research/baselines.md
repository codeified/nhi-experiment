# Baseline definitions (proposal P-015, refines P-001)

Status: PROPOSED, not accepted. Written 2026-11-11 by research-modeler. Nothing here changes the v3 model
(Arms 0-2). Baselines are separate comparators; they must not share code paths that could alter v3.

Purpose [evidence-backed need, critique C1/C2]: without comparators, agreement of v3 with labels or experts
cannot show that v3's structure adds anything. Each baseline answers one question:
B1 "is privilege alone enough?", B2 "does a conventional additive score do as well?",
B3 "does the evidence-range logic (R9) add anything over simply assuming the worst?"

## Common conventions (all three baselines)

- **Input:** the same 17 signal values and provenance codes as v3, from `data/scenarios_v3_signals.json`,
  for the same arm (Arm 1 and Arm 2 each run separately; Arm 2 is the comparator for expert data, P-003).
- **Low and high vectors:** built exactly as SPEC_v3 section 4 step 1 (S/S0 = value; A = 0/0; M = 0/100;
  R = [lo, hi]; NA excluded). **R11 is not applied** to B1 and B2 (it is a v3 rule). B3 is v3 itself, so it
  uses R11.
- **Levels:** all outputs are ordinal levels 0-4 (Very low ... Very high) so they are comparable with v3.
- **Output per scenario:** `lowLevel`, `highLevel`, `decision`, `evidenceGap` (true if lowLevel != highLevel
  for B1/B2; always false for B3), `rankKey`.
- **Decision policy:** the SPEC_v3 section 5 table, applied identically, so that differences come from the
  scoring, not from the policy (D-001). Damage-floor wording ("review now") is v3-specific and is not used;
  baselines map level 3 to HIGH, level 4 to CRITICAL. For B1/B2 the range rule of R9 is applied
  (lowest level, at least INVESTIGATE, when the range spans more than one level). This is deliberately
  generous to the baselines. A variant "point-only" (decision from highLevel, no gap) is not run; B3 is that variant.
- **Ranking (priority queue):** sort scenarios by (highLevel desc, lowLevel desc, raw continuous score desc
  where defined, scenario id asc). Ties are kept as ties for rank-correlation statistics (Kendall tau-b).
- **No tuning.** Weights, cut-points and mappings below are fixed here, before expert data exist. They must not
  be changed after seeing agreement with Report 5 labels or expert ratings. Any change is a new proposal
  and is reported as a deviation.

## B1 Privilege-only ranking

Question: does the OWASP NHI5 / least-privilege view (the most-cited single NHI risk) already rank risk?

- Signals used: D4.1, D4.2, D4.3 (uncapped). Nothing else.
- `score = MAX(D4.1, D4.2, D4.3)` on each vector (NA excluded; if all three NA, score = 0).
- `level = score / 25` (integer).
- Low level from the low vector, high level from the high vector.
- No matrix, no consequence, no likelihood, no floor.
- Expected behaviour (a prediction, to be checked, not tuned): flags high-capability identities regardless of
  exposure or asset value, so it should over-triage identities with low consequence and under-triage exposed
  identities with small privilege.

Sources: OWASP NHI Top 10 (2025) NHI5; NIST SP 800-53 Rev. 5 AC-6 (motivation only).

## B2 Weighted additive score

Question: does a conventional scoring-and-summing method (common in industry scorecards) perform as well
as the structured likelihood x impact model?

- Dimension score `Dk` (k = 1..6) = arithmetic mean of the non-NA signals in dimension k on the given vector.
  D4 has three signals (D4.1, D4.2, D4.3). A dimension with all signals NA is dropped.
- Total `T` = arithmetic mean of the (retained) dimension scores. **Equal weights throughout** (each dimension 1/6).
  Equal weights are chosen because no public source supports any other set; they are a neutral default,
  not an optimum. Weight sensitivity is reported separately (below), never used to pick the baseline.
- `level = MIN(4, FLOOR(T / 25 + 0.5))` (round half up on the 0-4 scale; cut-points at 12.5, 37.5, 62.5, 87.5).
- Low level from the low vector, high level from the high vector. `T` is monotone in every signal, so the
  range is valid.
- Raw continuous score `T` is kept for tie-breaking in the ranking.
- **Weight sensitivity (secondary, descriptive):** (a) likelihood-group 50% / impact-group 50% where
  likelihood group = D1, D2, D3, D5 and impact group = D4, D6 (OWASP-style factor averaging); (b) 1/17 per signal
  (signal-count weighting). Report all three; the primary is equal-dimension weights.
- Known limitation, stated up front: summing ordinal levels breaks R1 and is the practice criticised by
  Cox (2008) and by Hubbard and Evans (2010, UNCONFIRMED). The baseline exists to test whether this matters
  empirically, not to endorse it. Compression is expected: one severe signal is diluted by many zeros, so B2
  should under-triage single-point-of-failure identities.

Sources: OWASP Risk Rating Methodology (averaging of factors; motivation only); Cox (2008); NIST SP 800-30
Rev. 1 (counter-position: likelihood x impact).

## B3 Worst-case on unknowns

Question: is the evidence-range machinery (R9, evidence-gap flag, INVESTIGATE floor, upper-bound priority)
useful beyond the cautious shortcut "treat every unknown as the worst case"?

- Run **v3 unchanged** (all rules R1-R15, including R11, matrix, cap, floor, bound) on the **high vector only**.
- `level = high-vector risk level`. `lowLevel := highLevel`. No evidence-gap flag, no INVESTIGATE minimum.
- Decision from the SPEC_v3 section 5 table on that single level (including "review now" text for floor-only High).
- Unknowns = provenance M and R only. A (assumed normal) stays 0. This matches D-008's reference statement that
  worst-case rates 27/30 High or above; the implementer should confirm that figure and report it.
- **Variant B3-A (secondary, linked to P-008 Arm 3):** same, but A also taken as 100. This is the extreme
  conservative end and shows how much of v3's calibration depends on the assumed-normal convention (critique C5).
- Implementation note: B3 equals the `high` half of the existing v3 output; no new model logic.
- Expected behaviour (prediction): very high sensitivity, low specificity; queue discrimination collapses
  because most scenarios have an upper bound of Very high; rank ties are heavy, so the tie-breaking rule above
  (raw continuous score absent -> id) must not be allowed to manufacture agreement. Report tied-rank
  statistics only.

Sources: NIST SP 800-30 Rev. 1 (expression of uncertainty); D-008 (worst-case count).

## What the baselines are compared on

See `analysis-plan.md`. In short: against blinded expert ratings (validation), never against v3's own outputs
or Report 5 labels as proof. On S01-S30 against Report 5 labels the comparison is descriptive only (C2, C6).

## Proposed amendment 2026-11-11: three-model study (P-019)

The researcher's new direction asks for three models run in parallel:
- the NHIMG-based model (`nhimg-model.md`);
- a weighted-average model;
- v3.

This section settles what the weighted-average model is and what happens to B1 and B3.

**Relation between B2 and the NHIMG model [evidence-backed by the two definitions]:**

| Feature | B2 (equal-dimension average) | NHIMG-based model | v3 |
|---|---|---|---|
| Where averaging happens | Everything, including impact signals, into one total | Only across the four likelihood factors | Nowhere (MAX), apart from the R5 two-term impact average |
| Impact vs likelihood | Not separated | Separated; 3 x 3 matrix | Separated; 5 x 5 matrix |
| Consequence (D6) | Used, as 1/6 of the total | Not used | Used, with the R14 bound |
| Overrides or floors | None | Leak, compromise, dormant + admin | Damage floor |
| Unknown low value | 0 | Factor floor 3 on 0-9 | 0 (+ R11) |
| Compensation | Full: a low score offsets a high one | Partial: within likelihood only | None: worst signal dominates |

**Proposal [opinion]: the weighted-average model is B2 exactly as already defined above.** It is
promoted from baseline to study model and renamed "weighted-average model". It is not redefined.

Reasons:
- (1) B2 is already frozen, before any output was computed. Redefining it now would risk choosing
  a definition after seeing data.
- (2) A likelihood-only average with a matrix would be a near-duplicate of the NHIMG-based model.
- (3) B2 is the fully compensatory end of an axis. The NHIMG-based model sits in the middle (partly
  compensatory) and v3 at the other end (non-compensatory). That axis is the structural contrast the
  generic-pattern analysis needs.

The critique's example weights (0.35/0.35/0.30) and B2 weight variant (a) remain descriptive
sensitivity rows only.

**B1 and B3 [opinion]:**
- **B1 privilege-only** stays a baseline. It is used in expert validation (does any model beat
  "privilege alone"?). It is excluded from the generic-pattern rule: a privilege-only score cannot
  respond to most missing-evidence perturbations, so including it would make "holds in all models"
  impossible by construction.
- **B3 worst-case** stays as defined for v3. It is also generalised into a **worst-case view** of
  each of the three models (decision from that model's high vector, no gap flag). This answers "does
  the range logic help?" per model, without adding three more models.

## Implementation request for java-implementer (after acceptance of P-015)

1. A new package, separate from `model3`, taking `scenarios_v3_signals.json` and emitting per scenario, arm and
   baseline the fields listed under "Output per scenario" into `results/` with configuration and commit.
2. Unit tests with hand-computed cases: (a) B1 with D4.1 = 50, D4.3 = M -> low 2, high 4; (b) B2 on a scenario with
   one signal at 100 and the rest 0 -> expected level; (c) B3 high-vector equals v3 high half for all 60 scenario-arms.
3. Run on both arms; save outputs. Do not compute agreement with Report 5 labels as a selection criterion.
