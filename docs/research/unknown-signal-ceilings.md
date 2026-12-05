# Unknown-signal ceilings: how a single Missing signal should move the upper bound

_**P-018 was REJECTED by the researcher on 2026-11-11 (researcher judgment).** This file is kept as a
record. Its single-signal table is not used by any model._

_Research-modeler, 2026-11-11. Original status: proposal (P-018). No spec, code, data or
results changed. All S01-S30 figures below are **descriptive** (development data). They were not
used to choose any ceiling._

## 1. The concern, re-verified

**[evidence-backed]** SPEC_v3 section 4 scores a Missing (M) signal as 0 in the low vector and 100
in the high vector, whatever the signal. Likelihood = level(MAX(hygiene, exposure)) (section 3),
so the high vector reaches likelihood Very high whenever any one of the 12 likelihood signals
D1.1-D1.3, D2.1-D2.3, D3.1-D3.3 or D5.1-D5.3 is Missing. D4.3 is the exception: its unknown
reaches only High, because it enters likelihood as MIN(D4.3, 75).

I re-ran the check with the reference `evaluate()`/`bounds()` (scratch script, not in the repo).
The case is D2.3 Missing, D4.1 and D6.1 varied, and everything else a supported 0. Each cell is
low risk to high risk:

| capability \ consequence | VL | L | M | H | VH |
|---|---|---|---|---|---|
| Very low | VL-M | VL-H | VL-H | L-H | L-H |
| Low | VL-M | VL-H | L-H | L-H | **H-VH** |
| Moderate | VL-M | VL-H | L-H | H-VH | H-VH |
| High / Very high | VL-M | VL-H | L-H | H-VH | H-VH |

This confirms the researcher's numbers. For capability Low with consequence Very high the upper
bound is Very high. For capability Low with consequence Low to High it is High. In the researcher's
example (protected, limited-access identity on a Tier-1 app) the **low** bound is already High,
because the damage floor applies (impact = min(ceil((1+4)/2), 4) = 3). So the decision is HIGH
with an evidence gap, and the Very high upper bound only sets queue priority.

**[evidence-backed]** Literal single-signal facts: with every other signal at 0, no signal alone
reaches High.

| Signal at 100, all others 0 | Result |
|---|---|
| Each of the 12 likelihood signals | Likelihood Very high, impact 0, risk Moderate |
| D4.3 | Likelihood High (cap), risk Low |
| D4.1 or D4.2 | Impact 0 (R14 bounds impact by consequence), risk Very low |
| D6.1 or D6.2 | Impact Moderate, risk Low |

So "on its own" below means: given material impact, how far should this one signal be able to
push **likelihood** by itself?

**[evidence-backed] Where S01-S30 saturation actually comes from.** In Arm 1 the M/R cells are
D4.1 (7), D6.1 (10), D6.2 (12) and D5.2 (1). In Arm 2, D4.3 (17) is added. Apart from one D5.2
cell, **no likelihood signal is unknown in Arms 1 and 2.** Every Very high upper bound in the
13 Arm 1 gap scenarios comes from unknown impact signals (D6.x or D4.1 at 100) or from R11
(S04, S21, S22, S23). Upper bounds by arm:

| Arm | Upper bound distribution | High or above |
|---|---|---|
| Arm 1 | VH 13, H 13, M 2, L 2 | 26/30 |
| Arm 2 | VH 16, H 11, M 2, L 1 | 27/30 |
| Arm 3 (every A set to M; not accepted, descriptive only) | VH 23, H 7 | 30/30 |

Arm 2 matches the "27/30 High or above" figure in D-008 (which arm D-008 used is still Q11). I
have not confirmed that this is the figure's source.

**Implication [opinion]:** the single-unknown concern is a real structural property. It will
matter in real inventories, where telemetry (D3) and dormancy (D2.3) are often unknown. But
**S01-S30 cannot test it**, and fixing likelihood unknowns would not reduce the saturation that
critique C4 and D-008 describe. That saturation is on the impact side (section 6, Q12).

## 2. Sources used

| Source | Type | What it gives | Confirmed |
|---|---|---|---|
| OWASP Non-Human Identities Top 10 (2025), individual risk pages NHI1-NHI10 (owasp.github.io/www-project-non-human-identities-top-10/2025/) | STD (community) | Per-category Exploitability / Prevalence / Detectability / Technical / Business ratings | Ratings read from each risk page, 2026-11-11. The "Methodology and Data" page was not read |
| NHI Mgmt Group, *NHI Risk Scoring Guide: Prioritising Machine Identity Risk*, ed. L. Choda, updated 24 Oct 2026 (nhimg.org/nhi-risk-scoring-guide) | PRAC (AI-assisted, stated on the page) | Five-factor model; overrides; unknown handling | Read 2026-11-11 through a fetch summary. Quotes are from that summary, not a verbatim copy. No original publication date. Motivation only |
| Microsoft MSRC, "Microsoft Actions Following Attack by Nation State Actor Midnight Blizzard", 19 Jan 2024 | INC | "the threat actor used a password spray attack to compromise a legacy non-production test tenant account" | Sentence confirmed 2026-11-11. Later OAuth-app details were **not** confirmed and are not used |
| NIST SP 800-30 Rev. 1 (2012) | STD | Model frame (already used) | Already in SOURCES |

OWASP ratings (from each risk page):

| Risk | Exploitability | Prevalence | Detectability | Technical impact |
|---|---|---|---|---|
| NHI1 Improper Offboarding | Easy | Widespread | Hard | Severe |
| NHI2 Secret Leakage | Easy | Common | Hard | Severe |
| NHI3 Vulnerable Third-Party NHI | Average | Common | Hard | Severe |
| NHI4 Insecure Authentication | Easy | Widespread | Easy | Moderate |
| NHI5 Overprivileged NHI | Hard | Widespread | Average | Severe |
| NHI6 Insecure Cloud Deployment Configurations | Average | Common | Easy | Severe |
| NHI7 Long-Lived Secrets | Hard | Widespread | Easy | Severe |
| NHI8 Environment Isolation | Average | Uncommon | Hard | Moderate |
| NHI9 NHI Reuse | Hard | Widespread | Hard | Low |
| NHI10 Human Use of NHI | Hard | Common | Hard | Low |

Business impact is "Specific" for every risk.

NHI Mgmt Group guide, relevant points (PRAC, AI-assisted; motivation only):
- Likelihood is a weighted average of Exposure, Age, Ownership and Usage (0-9 each); impact =
  privilege. This is not a MAX.
- The following overrides apply regardless of score:
  - A valid leaked credential is "Critical until rotated, whatever the privilege".
  - A platform-reported compromise is Critical.
  - A dormant identity with admin rights is "at least High".
  - Human use of an NHI raises usage to High.
- Without an override, dormant-but-enabled, owner unknown, and no rotation for over a year each
  set one factor High. None of them sets the risk to Critical.
- Unknowns: "mark missing data as unknown, not low" and "Score unknown as at least Medium
  likelihood". Track the "unknown-data share".

**[opinion]** The OWASP ratings describe risk *categories*, not a signal at its 100 anchor. The
mapping from categories to v3 signals below is mine. The Report 6 anchor text for each signal at
100 is not in this repository, so each row assumes the 100 anchor is the worst state of the
signal's name. That assumption is a limitation.

## 3. Single-signal significance table

Tiers:
- **100**: the worst state is itself an attacker-usable path or evidence of misuse, so it can set
  likelihood Very high alone.
- **75**: the condition needs a second step, such as obtaining the credential, so alone it sets at
  most High.
- **none**: impact signal, unchanged.

| Signal | Mapped public evidence | Proposed standalone ceiling | Tag |
|---|---|---|---|
| D1.1 mechanism strength | NHI4: Easy / Moderate technical. MSRC 2024: password spray on a legacy test-tenant account was the initial access | 75 (sensitivity: 100) | [opinion]; **conflict**: OWASP Easy and the MSRC case favour 100 |
| D1.2 validity and renewal | NHI7: Hard / Severe. NHIMG: no rotation > 1 yr sets age High, no override | 75 | [evidence-informed opinion] |
| D1.3 sharing and reuse | NHI9 and NHI10: Hard / Low. NHIMG: human use raises usage to High, not Critical | 75 (50 arguable) | [evidence-informed opinion] |
| D2.1 workload association | NHI1: Easy / Severe. NHIMG: no override for an orphaned identity alone | 75 (sensitivity: 100) | [opinion]; **conflict** with OWASP Easy |
| D2.2 ownership | NHI1. NHIMG: owner unknown sets ownership High, no override | 75 (sensitivity: 100) | [opinion]; conflict with OWASP Easy |
| D2.3 dormancy | NHIMG: dormant-enabled sets usage High; dormant + admin is "at least High", not Critical. No separate OWASP category | 75 | [evidence-informed opinion] |
| D3.1 volume and rate | NHIMG: platform-reported compromise is Critical. Observed activity is direct evidence. R6 escalation | 100 | [evidence-informed opinion] (IND/PRAC only) |
| D3.2 sequence / tool-use deviation | As D3.1 | 100 | as above |
| D3.3 network location | As D3.1 | 100 | as above |
| D4.1 permission depth | Impact signal; alone, impact 0 (R14). NHIMG: impact = privilege | none (unknown stays 100, R12) | fact (rule); keeping 100 is [opinion] |
| D4.2 boundary crossing | NHI8: Average / Moderate. Impact signal | none | as D4.1 |
| D4.3 least-privilege gap | NHI5: Hard / Severe. Already capped at 75 (D-004) | 75 (existing) | accepted decision |
| D5.1 network exposure | NHI6: Average / Severe (mapping uncertain). Reachability alone still needs a credential | 75 | [opinion] |
| D5.2 credential leakage | NHI2: Easy / Severe. NHIMG: valid leaked credential is Critical | 100 | [evidence-backed] (STD community + PRAC) |
| D5.3 federation and trust | NHI3: Average / Severe. NHI6. An open trust may need no secret at all | 100 (75 arguable) | [opinion] |
| D6.1 target criticality | Impact signal; alone, impact Moderate | none (R12) | fact (rule) |
| D6.2 asset consequence | As D6.1 | none (R12) | fact (rule) |

Summary: 5 signals at 100 (D3.1-D3.3, D5.2, D5.3); 8 at 75 (D1.1-D1.3, D2.1-D2.3, D5.1, plus
D4.3 already); 4 impact signals unchanged. Three rows conflict with OWASP "Easy" exploitability
(D1.1, D2.1, D2.2) and are covered by a pre-declared sensitivity set (section 5).

Consistency check against the NHIMG overrides (descriptive, PRAC). With D2.3 at 75, D4.1 at 100
and D6.1 at 75 (dormant plus admin), v3 gives High. That matches "at least High".

**Note [evidence-backed]:** because of the R6 escalation (D3 ≥ 50 adds 25), any D3 ceiling of 75
behaves as 100, and a ceiling of 50 behaves as 75.

## 4. Options

| Option | What changes | Decisions | Queue priority | Tuning risk | Cost | S01-S30 effect (descriptive) |
|---|---|---|---|---|---|---|
| **A. Worst case (current)** | Nothing: M gives 100 | Unchanged | Upper bound, saturates | None | None | Baseline |
| **B. Per-signal unknown ceiling** | M (and the open top of R) gives the tier ceiling for likelihood signals only. Kept as a second, "plausible" upper bound beside the worst-case one | Unchanged **if** the gap flag and decision stay on the worst-case bounds. If the gap flag used B, the researcher's example would lose its gap flag (H-H) | Uses the plausible upper bound | Medium: ceilings are judgement. Mitigated by fixing them from section 3 before any expert data | Small: ceiling map, a second high vector, one output field, tests | **None** in Arms 1, 2 and 3: all upper bounds identical |
| **C. Tiered weighting inside likelihood** | The same caps apply to *known* values too (generalises the D4.3 cap). The researcher's example is then High even when dormancy is supported | Can change. Arm 1: S08 low bound Moderate to Low (supported D2.1 = 100); decision unchanged (INVESTIGATE floor) | Same as B | Higher: changes measurement and an accepted rule family (D-004). Overlaps the accumulation and cap vignettes (P-014) | Small code; new expected outputs as a separate arm | 1 low-bound change, 0 decision changes; supported cells above a ceiling: S06, S08 (D2.1), S10 (D2.3), S21 (D5.1) |
| **D. Report the upper bound, don't let it drive priority** | Gap-queue key = (low desc, upper desc), or upper as a tie-break only | Unchanged | Low bound first | Low | Trivial | Arm 1: 3 to 6 priority classes, largest tie 9 to 4. Arm 2: 3 to 6, 12 to 5. Arm 3: 2 to 6, 19 to 9 |

Agreement with Report 5 labels (20/30 in Arm 1): **unchanged** under A, B and D, because the
decision does not change. Under C it is also unchanged on S01-S30: 0 decision changes in Arms 1
and 2. Report 5 labels are not evidence for any option.

Validation, the same for B, C and D. S01-S30 cannot discriminate between them (fact above).
Evidence must come from:
1. **Minimal-pair vignettes** in the blinded, no-draft review, extending P-014. Use one benign
   card with material impact and make one likelihood signal unknown, rotating through all 12.
   Experts give the "worst plausible level" and an investigation urgency. Pre-declared test:
   expert worst-plausible is lower for tier-75 signals than for tier-100 signals (Wilcoxon signed
   rank on paired vignettes, clustered by expert).
2. **Rank order** (analysis plan H7): Kendall tau-b between each option's gap queue and the
   blinded expert ordering, on held-out scenarios, using a scenario-cluster bootstrap.
3. Ceilings and sensitivity sets are frozen before any expert data. Results are reported for
   every set, whichever agrees best.

Not proposed: the NHIMG floor ("unknown as at least Medium likelihood") raises the **low** bound,
so it would change decisions widely. It is noted as a contrasting practice only (PRAC).

## 5. Recommendation

**Adopt B + D as a new arm alongside the existing arms ("ceiling arm": Arm 2C, with Arm 1C as
sensitivity). Keep plain worst case (option A) as the baseline. Keep C as a sensitivity row
only.**

Specification for the java-implementer (if accepted):
1. Add a configurable `unknownCeiling` map; the default is all 100, which equals current
   behaviour. The ceiling-arm values are the section 3 column: 100 for D3.1-D3.3, D5.2 and D5.3;
   75 for D1.1-D1.3, D2.1-D2.3, D5.1 and D4.3; 100 for D4.1, D4.2, D6.1 and D6.2.
2. Build a third vector, `plausibleHigh`, which is the high vector with:
   - each M cell at its ceiling;
   - each R cell [lo, hi] at max(lo, min(hi, ceiling));
   - the R11 rule applied exactly as now (D4.1 = 100).

   S, S0 and A cells are untouched.
3. `risk`, `decision`, `evidenceGap`, action text and driver stay computed from the existing low
   and worst-case high vectors, so they are unchanged.
4. New output field `plausibleUpper` (level). Gap-queue key: plausibleUpper desc, low desc,
   worst-case upper desc, then scenario id.
5. Pre-declared sensitivity sets:
   - (i) all 100, which equals Arm 2;
   - (ii) section 3 tiers;
   - (iii) D1.1, D2.1 and D2.2 at 100, per the OWASP "Easy" conflict;
   - (iv) every likelihood signal at 75;
   - (v) option C (caps on known values too).
6. Tests:
   - with the default map, outputs are identical to `expected_outputs.json`;
   - the researcher's grid (section 1) gives H-H plausible bounds at capability Low and
     consequence Very high, with a worst-case upper bound of VH and the gap flag still true;
   - plausibleUpper ≤ worst-case upper, and plausibleUpper ≥ low, in every case.

Rationale:
- **[evidence-backed]** Under B + D, decisions and the gap flag are unchanged, so the
  INVESTIGATE-on-gap safety property and every existing result stand.
- **[evidence-backed]** The worst-case bound stays reported, so the spec's "highest possible
  result" remains true. The plausible bound is labelled as a judgement.
- **[evidence-backed]** Public sources treat signals unequally: OWASP exploitability ranges from
  Easy to Hard, and NHIMG has overrides only for leaked or compromised credentials.
- **[opinion]** Single-signal saturation of queue priority treats "telemetry not collected" the
  same as "leaked credential". A practitioner would not. Option C fixes the supported case too, but
  it changes measurement, and the public basis for that is PRAC plus my category mapping. That is
  too weak for a default.
- **[opinion]** D makes the queue informative even where B has no effect.

Limitations (stated against my own proposal):
- It has zero effect on S01-S30, so it adds nothing to the current results. Its value is
  structural and untested.
- The ceilings rest on an opinion-based mapping, with three rows in conflict with OWASP.
- It does nothing about impact-side saturation, which is what actually drives the C4/D-008
  pattern (Q12).
- Plausible ceilings take a MAX and do not accumulate: two unknown tier-75 signals still give 75
  (consistent with R6; tested by P-014).
- Risk-matrix coarseness (Cox 2008) means that one-level ceiling differences only matter in some
  matrix cells. In the grid, they matter only where consequence or capability is High or above.
- The expert crosswalk works on components, so the ceiling for a hygiene "not enough information"
  is 75 and for exposure is 100 (Q13).
