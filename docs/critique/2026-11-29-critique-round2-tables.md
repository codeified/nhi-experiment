# Critique: round-2 tracked edits to the paper master (new tables II, IV, V, VII, VIII, XVIII, XIX; renumbering) (2026-11-29)

**Reviewed:** `docs/research/ieee/main.docx`, tracked changes by "Claude" dated 2026-11-29T23:50 (672 marked runs), against
the pre-edit text. Edit script `docs/research/ieee/tools/round2_2026-11-29.py` was not used as evidence.
**Scope:** wording and numbers in the paper only. No model behaviour, code, spec or data is affected by anything below.

## How the numbers were produced

All scripts are in a scratch folder outside the repository and were run with `python3 -I`.
- **Accepted text.** I unzipped `main.docx` and stripped `<w:del>` (open tags only, not self-closing paragraph-mark tags).
  The result is byte-identical to the supplied `text2.txt`; the pre-edit `main_read.docx` matches `text.txt`.
- **Integrity.** I rejected every Claude 23:50 change and restored its deletions. The result equals the pre-edit text word
  for word, so no edit is untracked. Every `.xml` part parses.
- **v3 values.** My own v3 calculator, written from `SPEC_v3.md` §3–4 (not the reference code), was run on
  `scenarios_v3_signals_v2.json`.
- **Results files.** Compared with `results/2026-11-14-v2-baselines/java/output/{perturbation_runs,v3_baseline,decision_distribution}.csv`
  and `results/2026-11-14-v2-coverage-completion/decision_distribution_all_models.csv`.
- **Sources.** Report 5 §A7 mapping table (`docs/sources/NHI_Progress_Report_5 (1).docx`). NIST SP 800-30 Rev. 1 PDF
  (nvlpubs.nist.gov), with text read from its content streams. OWASP NHI5 page (owasp.github.io), read 2026-11-29.

## Checks

| # | Claim in the paper | My value | Verdict |
|---|---|---|---|
| 1 | Table IV, Arm 2: A 331 (65%), S 100 (20%), M 60 (12%), S0 12 (2%), R 4 (1%), NA 3 (1%) | 331/100/60/12/4/3 of 510 (64.9, 19.6, 11.8, 2.4, 0.8, 0.6%) | Match [evidence-backed] |
| 2 | Table IV, Arm 1: A 348 (68%), M 43 (8%), others as Arm 2 | 348 (68.2%), 43 (8.4%); others identical | Match [evidence-backed] |
| 3 | Cards with no M or R cell: 3 (Arm 2), 7 (Arm 1) | 3, 7 | Match [evidence-backed] |
| 4 | Partial ranges: S05 D6.1 25–100, S09 D1.2 50–100, S13 D4.1 and D4.3 25–100; "arms differ only in the 17 least-privilege cells" | Same 4 cells; arms differ in 17 cells, all D4.3 | Match [evidence-backed] |
| 5 | Arm 1 side check: only S01 changes (INVESTIGATE with gap → MONITOR_REMEDIATE); 17 vs 18 flags | My calculator and `v3_baseline.csv` agree: S01 Low–Moderate INVESTIGATE gap (Arm 2) vs Low MONITOR_REMEDIATE (Arm 1); gaps 17/18; no other card differs in range or decision | Match [evidence-backed] |
| 6 | Table VI/VII, S17 inputs: D4.1 S75, D4.3 S100, D6.1 S100, D6.2 S50, D1.1/D1.2 M, 11 A | Same; the 8 "other" A signals are D1.3, D2.1–2.3, D4.2, D5.1–5.3 (3 + 8 = 11 A) | Match [evidence-backed] |
| 7 | Table VII steps: Cap 3, Con 4, Impact 4; Hyg low 75 / high 100; Exp 0/0; Lik 3/4; Risk 4/4; CRITICAL, no gap | Identical; `v3_baseline.csv` S17 Arm 2 = Very high/Very high CRITICAL, gap false | Match [evidence-backed] |
| 8 | Table VIII rows (F1 missing, F4a blurred, F4b wrong) | `perturbation_runs.csv` v3/arm2/S17: F1 D4.1, D4.3, D6.1 → 3–4 HIGH gap; F1 D6.2 → 4–4 CRITICAL; F4a D4.1, D6.1 → HIGH gap; F4a D4.3, D6.2 → CRITICAL; F4b D4.1−25, D6.1−25 → HIGH gap; D4.1+25, D4.3−25, D6.2±25 → CRITICAL | Match, all 13 rows [evidence-backed] |
| 9 | "At 100 neither blurring nor under-reporting [D4.1] would change the decision" | D4.1=100: blurred low 75 → Cap 3, Impact min(⌈3.5⌉,4)=4; same at −25 | Holds [evidence-backed] |
| 10 | "Treating every assumed-normal signal of S17 as unknown leaves it CRITICAL" | F3b row: 4–4 CRITICAL | Match [evidence-backed] |
| 11 | Table V vs SPEC §5 | Five level rows match. The gap row's action and the two qualified rows differ (fix F2) | Partly [evidence-backed] |
| 12 | NIST Table I-2 values under Table XVII | NIST PDF: VH and H rows VL L M H VH; M: VL L M M H; L: VL L L L M; VL: VL VL VL L L. Equals the quoted 0 0 0 1 1 / 0 1 1 1 2 / 0 1 2 2 3 / 0 1 2 3 4 / 0 1 2 3 4 and SPEC §9 | Match [evidence-backed] |
| 13 | "v3 raises 11 of 25 cells, 7 in High/Very high likelihood rows, lowers none" | 11 raised (VL 1, L 1, M 2, H 3, VH 4); 7 in H+VH; 0 lowered | Match [evidence-backed] |
| 14 | Table XVIII vs SPEC §2 D4.3 | Five anchors, the C0–C4 classes, N/A and the arm rule all match; the paper omits the N/A trigger "(D2.1 ≥ 75 or stated ended purpose)", which is acceptable | Match [evidence-backed] |
| 15 | Table XIX: worst case 27/30 at HIGH or above | B3 Arm 2: HIGH 8 + CRITICAL 19 = 27 (my calculator gives the same) | Match [evidence-backed] |
| 16 | Table XIX: NHIMG resolves 3/30; v1 never HIGH; v3 31%/14% and 18 of 30 below; PO 63%; EW S17 Low | NHIMG gaps 27/30; v1 (the "v2 crosswalk" model in coverage completion) has 0 HIGH/CRITICAL in all 1,428 Arm 2 perturbed rows; the rest equal Tables IX and XIII | Match [evidence-backed] |
| 17 | Table XIX v2 row: "any missing fact sent the card to its evidence-gap action (82% of tests)" | The 82% (106/130) is decision change. "Any … (82%)" reads as self-contradictory | Wording (fix F7) [evidence-backed] |
| 18 | Table II sources "carried over from the earlier 18-signal model" | Report 5 §A7: D4.3 has no row (new in v3), and "agentic [20]" appears nowhere. The merges drop NHI8 (D1.3), T1485 (D3.2, D6.2), and NHI5, NHI6, AC-3 and AC-6 (from D3.4, now in D3.2) | Mismatch (fix F1) [evidence-backed] |
| 19 | Table II "Usual card field" | Not checkable: the JSON cells carry no field attribute | Unverifiable; label as our reading [evidence-backed] |
| 20 | OWASP rates NHI5 "Hard" to exploit | NHI5 page: Exploitability "Hard", Prevalence "Widespread", Detectability "Average", Technical impact "Severe". Cap rationale = accepted D-004 | Match [evidence-backed] |
| 21 | NIST SP 800-30 "describes three ways to express risk" | NIST §2.3: risk "can be assessed … quantitatively, qualitatively, or semi-quantitatively"; semi-quantitative uses "bins, scales, or representative numbers" | Acceptable; "approaches" is closer (fix F9, optional) [evidence-backed] |
| 22 | SSVC ends in actions such as "track" or "act" | SSVC decisions are Track, Track*, Attend, Act | Match [evidence-backed] |
| 23 | Captions I–XXI in order; in-text references follow the old→new map | 21 captions in order. All 27 in-text references point to the intended table (12 use NBSP, so a plain-space search misses them) | Match [evidence-backed] |
| 24 | Section I-E deletion of the verification sentence | The old sentence said a separate implementation checks "each model". Only v3 has an independent Python reference (IV-E), so deleting it removes an overstatement | Resolved, an improvement [evidence-backed] |
| 25 | Standing constraints | Experts named only "Expert A/B". No new text implies the experts saw coded cards. "Verification" is used only for implementation agreement and "validation" only in the correct sense | Pass [evidence-backed] |

## Required fixes (ranked by impact on the paper)

**F1 (should-fix). Table II note overstates the source** [evidence-backed]. Replace the second sentence of the note
under Table II with:
> "The mapping follows the earlier 18-signal model's mapping table, condensed to one row per group. D1.2 and D3.2 absorb
> its D2.4 and D3.4. The least-privilege gap (D4.3) and the agentic mapping are new in v3. The mapping is our own choice,
> not a compliance claim."

Optionally add NHI8 to D1 and T1485 to D3 and D6, so that nothing in the source is dropped silently.

**F2 (should-fix). Table V gap row drops the spec's action for flagged cards already at High** [evidence-backed]. SPEC §5:
"Investigate the missing fact; if lowest is already High, act now and confirm". This applies to 6 of the 18 flagged
cards (Table XXI). In the Action cell, replace "Collect the missing facts; the upper level orders the queue" with:
> "Collect the missing facts; if the lowest level is already High, act now and confirm. The upper level orders the queue."

[opinion] Also add after the caption: "Action texts are v3's (SPEC_v3 §5, which adds variants for a High set by the
damage floor alone and for Very high with no exposure or activity)."

**F3 (should-fix). "Largest single assumption" contradicts the paper's own figures** [evidence-backed]. The arm choice
touches 17 cells, while assumed normal covers 331 of 510 (65%). Section VI calls the assumed-normal convention "the
largest single influence". In III-B "Two arms", replace "Because it is the largest single assumption in the coding," with:
> "Because it is the one coding choice that the written rule settles only by convention,"

**F4 (should-fix). Reference [22] does not cover the techniques cited** [evidence-backed]. [22] is the page for T1078
only. Table II cites T1078.004, T1098.001 and T1552 under [22]. Change [22] to:
> MITRE, "MITRE ATT&CK Enterprise Matrix," techniques T1078 (incl. T1078.004), T1098.001 and T1552. [Online].
> Available: https://attack.mitre.org/ Accessed: Nov. 29, 2026.

The alternative is to add one reference per technique. Either way, check the technique pages first.

**F5 (minor). Missing-permissions wording is ambiguous** [evidence-backed]. "Neither … is stated or applicable" can be
read as "not stated and not applicable". It also reads as if an explicitly unknown (M) permission triggers the rule. The
spec trigger is "both A or NA". Outcomes are the same either way: M or R already gives 100 in the high pass, and R11
fires on 2 card-arm rows. Replace the III-C step with:
> "Missing permissions. If neither permission signal is stated (both are assumed normal or not applicable), and the low
> pass already gives likelihood of at least Moderate, the high pass sets permission depth to 100."

**F6 (minor). Opinion stated as fact in Section II** [opinion]. "There are no outcome records from which to estimate…"
is true of this study, not of every organisation. Replace with:
> "In this study, and in our judgement in most organisations, there are no outcome records from which to estimate…"

**F7 (minor). Table XIX cells** [evidence-backed + opinion].
- v2 "Watch out for": replace with "On its own data, a missing fact sent a complete card to its evidence-gap action; the
  decision changed in 82% of tests".
- Worst case: "Cannot prioritize" overstates. It separates 19 CRITICAL, 8 HIGH, 2 INVESTIGATE and 1 MONITOR_REMEDIATE.
  Replace with "Little separation: 27 of 30 cards at HIGH or above".

**F8 (minor). Source verbs** [opinion].
- I-A: "as Cox [6] and Hubbard and Evans [7] show" → "as Cox [6] shows and Hubbard and Evans [7] argue". H&E is a
  critique of scoring practice, not a demonstration.
- III-C: "as CISA's SSVC recommends [9]" → "following CISA's SSVC [9], which ends prioritization in an action rather
  than a score". SSVC replaces severity scores; it does not prescribe a separate risk level. This wording predates
  round 2.

**F9 (optional). NIST wording** [evidence-backed]. Use "describes three assessment approaches" instead of "three ways
to express risk". Keep "Numerical scorecards add or average such scores" visibly as our statement, not NIST's.

**F10 (minor). Small consistencies** [evidence-backed].
- (a) III-B says "The coding rule makes it missing", but Appendix A-D says the gap "follows the arm". Use "Clause (2)
  of the coding rule makes it missing (Arm 2)".
- (b) V-F cites "(Table XIII)" for the sensitivity checks, which are in Table XX. Use "(Tables XIII and XX)".
- (c) Table VI and III-D shorten the card's quotes without ellipses. The card reads "No unauthorized directory
  modification is described" and "Actual usage of the elevated permissions is not specified". Quote exactly or add
  "…". Also remove the double space in the Table VI cell. This wording predates round 2.
- (d) A-E says "every signal is scored on five anchors … set out per signal in Report 5 A8". This does not hold for
  D5.2 in v3 (Q35: v3's reading excludes unauthorized access) or for the merged D1.2 and D3.2. Add "(for D5.2 and the
  two merged signals the v3 reading differs; Q35)".

## Earlier items

- 2026-11-29 MSE critique item 1 ("7 cards it resolves"): resolved. V-G now reads "On the 7 cards where none of the
  facts v2 reads is missing or partial…".
- Item 2: resolved. The Table XII v2 row is labelled shared policy, and all moves are upward.
- Item 3: resolved. `6f6fe2c` is cited in Table XVI.
- No earlier claim of mine is contradicted by this check.

## What would settle the open points

- F1: compare Table II cell by cell with Report 5 §A7 after the D2.4 and D3.4 merges, then list the differences.
- F4: check each technique ID on attack.mitre.org.
- No experiment is needed. None of these fixes changes a number or a model output.
