# NHIMG-based model: implementable specification (proposal, revision 2)

_Research-modeler, 2026-11-11. Status: PROPOSED (P-020 as amended by P-025 to P-027 and P-029,
P-030), not accepted. No Java, spec, data or results changed. **No output of this model has been
computed on S01-S30.** Every assumption was fixed before any such computation._

**Revision 2 (same day, researcher decisions in session):**
- Inputs now come from **direct coding of the 30 cards** against the guide's factor definitions
  (`nhimg-card-scores.md`). The v3 signal-to-factor crosswalk, the scale map N1 and the D4.3 cap are
  **withdrawn**.
- **Correction:** revision 1 said that consequence is not used and called this a "faithful reading".
  **That was wrong.** The guide's privilege factor includes "data sensitivity", and its anchors
  include production status and "broad read of regulated data". Impact is now coded from three
  parts: privilege, resource criticality and data sensitivity (researcher decision, P-025).

Tags: **[evidence-backed]** = stated in the cited source or repository files; **[opinion]** = my
judgement, frozen here.

## 0. Source and its standing

| Item | Detail |
|---|---|
| Source | NHI Mgmt Group, *NHI Risk Scoring Guide: Prioritising Machine Identity Risk*, ed. Lalit Choda, "Updated 24 October 2026", nhimg.org/nhi-risk-scoring-guide |
| Companion | NHI Mgmt Group, *Top 10 NHI Risks: OWASP-Aligned, Breach-Backed*, same date, nhimg.org/top-10-nhi-risks |
| Type | PRAC, AI-assisted (both pages say so) |
| How read | 2026-11-11. The factor table, anchors, bands, matrix, worked example and overrides were checked **verbatim** against a raw HTML copy (SHA-256 in SOURCES). The copy is not yet archived in the repository (Q16, Q22) |
| Standing | A **practitioner comparator**, not a method grounded in STD or PR sources. The guide calls its rubrics "illustrative" and asks users to "Adjust the anchors to your platforms and data classifications" |

**[evidence-backed] (verbatim)** What the guide specifies:
- Five factors, each scored 0-9: "Privilege is the impact factor. Exposure, age, ownership and usage
  are likelihood factors."
- Privilege measures "What the identity can do and reach: admin rights, write vs read, number of
  resources, data sensitivity, ability to grant itself more access". Its anchors:
  - 9: identity or access configuration tenant-wide, or a production-trusted signing key;
  - 7: "Write or delete access to production data stores or deployment pipelines, or broad read of
    regulated data";
  - 5: write to a single production application's resources;
  - 3: "Read access to internal, non-sensitive resources";
  - 1: "Read-only, single resource, no sensitive data, non-production with no path to production".
- Likelihood factor anchors in three bands (Low 0-2, Medium 3-5, High 6-9): as listed in
  `nhimg-card-scores.md` sections 2.2-2.5.
- "Likelihood = the weighted average of exposure, age, ownership and usage (0 to 9). Start with equal
  weights, then adjust during calibration." The guide adds that "models should be tuned against
  expert ratings".
- Bands: "0 to below 3 is Low, 3 to below 6 is Medium, 6 to 9 is High".
- The 3 x 3 matrix (section 4) and the four overrides (section 5).
- On unknowns: "Score unknown as at least Medium likelihood"; "mark missing data as unknown, not
  low"; "Unknown-data share: percentage of identities with one or more factors unscored".
- Worked example: P 9, E 7, G 8, O 8, U 2 gives likelihood 6.25 and Critical; with E 1 and G 1,
  likelihood 3, Medium, and High.

The guide does **not** state:
- fixed weights;
- whether "at least Medium" applies to a factor or to overall likelihood;
- how to choose a point within a band;
- how its privilege elements combine;
- any handling of AI agents or prompt manipulation.

## 1. Inputs (revised)

- For each card, the inputs are the five factor codes from `nhimg-card-scores.md` (rubric frozen with
  SHA-256 `1b22fd17...bb6c`):
  - **impact** as a `low-high` pair from the three parts;
  - **exposure, age, ownership and usage**, each an integer 0-9, an integer with **p** (floor), or
    **U**;
  - the **override flags** LEAK, COMP, DORM-ADM and HUMAN.
- **Primary input = adjudicated codes from independent re-coding (Q21).** The research-modeler's
  first pass is used only for building and testing the pipeline. Any analysis on it is labelled
  "first-pass coding".
- **Consequence (fact):** the NHIMG model no longer shares inputs with v3 and B2. See section 11 for
  the limitation and the benefit.
- There are no arms. Arms 1 and 2 differ only in how v3 codes an unstated D4.3 need. The card coding
  has its own rule for unstated facts (U), so the NHIMG model has one configuration. **[opinion]**
  It is compared with v3 Arm 2 as primary, the arm that also treats an unstated need as missing.

## 2. Scale (replaces N1)

There is no scale map. Codes are already on the guide's 0-9 scale. The within-band points (Low 1 or
2, Medium 4, High 7-9) are part of the frozen rubric.

## 3. Factor definitions (replaces the crosswalk, N2-N4)

The direct coding rubric is in `nhimg-card-scores.md` section 2. The withdrawn crosswalk is no longer
part of the model. It remains in the git history of this file for audit.

## 4. Aggregation (unchanged)

```
L     = (E + G + O + U) / 4          # equal weights, never calibrated (N5)
band(x) = Low if x < 3; Medium if 3 <= x < 6; High if x >= 6   # compare exact sums (N6)
I     = band(impact); Lk = band(L)
```

| Impact \ Likelihood | Low | Medium | High |
|---|---|---|---|
| High | Medium | High | Critical |
| Medium | Low | Medium | High |
| Low | Note | Low | Medium |

The matrix was verified verbatim. Output map: Note 0, Low 1, Medium 2, High 3, Critical 4 (an
ordinal identity map, [opinion]).

## 5. Overrides (revised N7): raise only, after the matrix, per vector

| Guide override | Trigger (card flag) | Result |
|---|---|---|
| "Valid credential found leaked" | LEAK = ext (variant N-S6: ext or int) | 4 |
| "Platform reports compromise" | COMP = yes (no card at present) | 4 |
| "Dormant identity with admin rights: at least High" | DORM-ADM = yes | MAX(level, 3) |
| "Human use of an NHI ... raises usage to High" | HUMAN = yes → usage = MAX(usage, 7) before averaging | Now representable. HUMAN = ns on all 30 cards, so it does not fire on S01-S30 |

Q17 is resolved by the change of input: the flag comes from card text, not from v3's D1.3.

## 6. Unknowns, ranges and decisions (revised N8, N9; N10 unchanged)

| Code | Low vector | High vector |
|---|---|---|
| Integer s | s | s |
| s **p** (floor) | s | 9 |
| **U**, likelihood factor | 3 ("at least Medium", factor level, N8) | 9 |
| Impact `lo-hi` | lo | hi |

- **N8 (kept) [opinion]:** the floor applies at factor level, because the guide's unknown-data share
  counts "factors unscored". A **p** code gets no floor: a stated fact sets it, as with v3's R15.
- **N9 (replaced):** there is no "assumed normal" code. Unstated means U, as the guide says ("not
  low"). This is the main input-convention difference from v3 (fact).
- **N10 (unchanged):**
  - if low = high, the decision comes from the level;
  - otherwise the decision is the low level, at least INVESTIGATE, and `evidenceGap = true`.

  The guide's response bands are not used.
- **Monotonicity:** every operation is monotone non-decreasing, so the low and high vectors bound
  every completion. Property test: T10.
- **Outputs:**
  - `unknownFactorCount` (likelihood factors with U);
  - `partialFactorCount`;
  - `likelihoodMeanLow` and `likelihoodMeanHigh`;
  - `impactLow` and `impactHigh`;
  - `overrideApplied` (low and high).

  Rank key: highLevel desc, lowLevel desc, likelihoodMeanHigh desc, impactHigh desc, id asc.

## 7. Pre-declared sensitivity variants (reported, never selected)

| Id | Change | Isolates |
|---|---|---|
| N-S2 | No unknown floor (U low = 0) | The guide's unknown rule |
| N-S3 | Floor at likelihood level: if any factor is U, the low likelihood band is at least Medium; U factors' low = 0 | Ambiguity of "at least Medium likelihood" |
| N-S4 | Overrides off | Override contribution |
| N-S6 | LEAK = int also triggers the leak override | Narrow vs broad "found leaked" |
| V-G | Guide-only impact: criticality limited to {1, 3, 7} (`nhimg-card-scores.md` 2.1) | The researcher's tier extension of impact |
| N-S1, N-S5 | **Withdrawn** (scale map and D4.3 cap no longer exist) | — |

## 8. Faithfulness (revised)

- **Faithful:**
  - the five factors and their definitions;
  - the bands;
  - equal weights;
  - averaging within likelihood only;
  - the matrix;
  - all four overrides;
  - "unknown, not low";
  - the unknown floor;
  - the unknown-data share.
- **Adaptations [opinion]:**
  - within-band points;
  - the three-part impact combination and its tier steps;
  - the factor-level unknown floor;
  - the decision policy (N10).
- **Naming point for the researcher (Q23):** revision 1 said that adding a consequence factor to
  privilege would make the model unfaithful. With the corrected reading, data sensitivity *is* in the
  guide's factor. Resource criticality beyond production / non-production (C = 6, 8, 9) is an
  extension. Two options:
  - keep the name "NHIMG-based model" and report V-G as the guide-only variant;
  - call the primary configuration "NHIMG-based (extended impact)".
- **Unfaithful (the model must be renamed) if:**
  - weights or anchors are calibrated to S01-S30, labels or expert ratings;
  - MAX replaces the likelihood average;
  - overrides are removed in the primary configuration;
  - a guide version other than the archived 24 Oct 2026 copy is used.

## 9. Verification tests (synthetic, factor-level API)

| # | Input (P as impact lo-hi; E, G, O, U; flags) | Expected |
|---|---|---|
| T1 | P 9, E 7, G 8, O 8, U 2 | L 6.25 High; I High → Critical (guide example) |
| T2 | P 9, E 1, G 1, O 8, U 2 | L 3.0 Medium (boundary inclusive) → High (guide example) |
| T3 | P 1, E 1, G 1, O 1, U 2 | L 1.25 Low, I Low → Note; LOW; no gap |
| T4 | P 9, E 1, G 1, O 1, U 2 | L Low, I High → Medium; INVESTIGATE |
| T5 | P 1, E 9, G 1, O 1, U 2; LEAK ext | Matrix Low (L 3.25 Medium, I Low); override → Critical |
| T6 | P 1, E 1, G 1, O U, U 2 | Low: O 3, L 1.75 → Note. High: O 9, L 3.25 → Low. Gap; INVESTIGATE |
| T7 | P 7, E 1, G 1, O 1, U 7; DORM-ADM yes | L 2.5 Low, I High → Medium; override → High |
| T8 | P 1-9, E 1, G 1, O 1, U 2 | Low: Note. High: L Low, I High → Medium. Gap; INVESTIGATE |
| T9 | P 1, E 1, G 1, O 1, U 2p | Low: Note. High: U 9, L 3.0 → Low. Gap; INVESTIGATE |
| T10 | Random completions of U, p and impact ranges | low level ≤ completed level ≤ high level |
| T11 | HUMAN yes with U 2 | Usage becomes 7 before averaging |

Implementation note (after acceptance): use a separate package and do not touch `model3`. The input
file is a new data file of adjudicated card codes, which the researcher must approve as a data
addition. Write outputs with the configuration, commit, rubric hash and source hash.

## 10. Perturbation alignment

The NHIMG equivalent of each perturbation family is defined in analysis plan section 11.2a. It uses
the deciding-part linkage in `nhimg-card-scores.md` section 2.7, and only for alignment.

## 11. Limitation and benefit of card-based inputs

- **Fact (limitation):** the three models no longer run on identical inputs. v3 and B2 use the 17
  signals; the NHIMG model uses its own card coding. A between-model difference can therefore come
  from coding as well as from aggregation.
  - The "generic pattern" rule (analysis plan 11.4) can no longer attribute differences to
    aggregation alone.
  - Unknown conventions differ: v3 has A cells, while the NHIMG coding has none and uses U.
- **Opinion (benefit):** an independent coding path, from the cards straight to the guide's own
  definitions, is less circular than mapping v3's signals, which were designed with the same cards
  and labels. A pattern found by both coding paths is stronger evidence than one found through a
  shared crosswalk.
