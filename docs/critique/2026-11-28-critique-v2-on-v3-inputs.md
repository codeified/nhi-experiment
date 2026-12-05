# Critique: v2 (reference) on the v3 inputs (2026-11-28)

Reviewer: independent-critic. Scope: `results/2026-11-28-v2-on-v3-inputs/`,
`src/main/java/com/nhi/experiment/experiments/report5protocol/V2RefOnV3Inputs.java` and its test,
`azure/LabReport5Runner.map`, `data/Report5SignalMerge.toCell`, `perturbation/PerturbationProtocol.signalModel`,
`perturbation/CoverageRules`, `report5/RevisedRiskCalculator`, `DecisionMatrix`, `RangeDecision`, and the paper
passages that mention v2 (`docs/research/paper-draft.md` l. 35, 47–51, 269–272, 472–507, 702, 789–810, 997, 1028–1029).
The run is **exploratory and post hoc** (researcher instruction, DECISIONS.md 2026-11-28). As instructed, no file other
than this one was edited (no STATE.md, DECISIONS.md, OPEN_QUESTIONS.md, handoff or paper edit).

## How the numbers were checked
A throwaway script in the session scratchpad (`v2chk.py`, `inert.py`; not in the repository), run with `python3 -I`.
It reads `docs/nhi-v3-reference/data/scenarios_v3_signals_v2.json` directly (not the Java translated-cells file),
applies F17/F18 itself, re-implements the Report 5 calculator (dimension MAX, L = MAX D1–D5, C = MAX D6, 5 x 5 matrix,
MISSING = 0–100, DEGRADED = explicit interval), both policies, and the F1 / F4a / F4b single-cell operations, and counts
the rows. Expert data: only the consensus column of
`results/2026-11-26-unanchored-expert-agreement/output/card_by_card_consensus_and_models.csv`; no raw rating file was
opened. QWK with five fixed categories. Intervals were checked with a separate 4,000-resample card bootstrap (own seed),
not the run's exact resamples. The input-difference counts (0/29, 4/29, 108 and 66 of 522) were not re-checked.

## Summary table (ranked by impact on the paper)

| # | Rank | Issue | Tag |
|---|---|---|---|
| 1 | Must-fix | The abstract and Conclusion set 23–34% against "82% for v2"; this run shows that, on the same inputs, v2 under its own policy changes decisions in 28% (29/103) of missing tests. The 82% mainly reflects v2's own data (all 29 scored cards complete), so the contrast reads as a model property it is not | evidence-backed (numbers); opinion (reading) |
| 2 | Must-fix (if the run is not reported) / Should-fix (otherwise) | The Limits bullet "v2 not comparable [evidence-backed]" (l. 997) and the guide sentence "never a like-for-like column" (l. 35) are now a reporting choice, not a fact. The run also shows that v3 does not agree better with the experts than its predecessor on the same inputs (0.43 against 0.46); leaving it out after seeing it is a selective-reporting risk | evidence-backed (numbers); opinion (risk) |
| 3 | Should-fix | Do not cite v2's own-data QWK 0.71 (README) next to 0.46 in the paper: the honest explanation of the gap may involve the card-text difference that the paper may not disclose (2026-11-28 ruling) | opinion |
| 4 | Should-fix | Run uncommitted: `run.json` records base 4a11834 and a dirty tree, so a paper citation would point to no code commit | evidence-backed |
| 5 | Minor | D4.3 rows marked not tested (NO): consistent with precedent; alternative rates differ by at most 3 points | evidence-backed |
| 6 | Minor | The README's "copies two signals" limit has no effect on any output; the real differences are D4.3 and the policy | evidence-backed |
| 7 | Minor | Own-policy decision QWK (0.16) and the label-agreement rows should stay out of the paper | opinion |

Verdict: **the headline numbers verify**. All baseline counts, every Table 1-style row under both policies and arms, and
all QWK point values match the run's outputs exactly.

---

## 1. Correctness

**1a. Translation** [evidence-backed]. `LabReport5Runner.map` sends S to SCENARIO_SUPPORTED(value), S0 to
SCENARIO_SUPPORTED(0), A to ASSUMED_NORMAL, M to MISSING and NA to NOT_APPLICABLE. This is the exact inverse of
`Report5SignalMerge.toCell` (SS 0 to S0, SS > 0 to S, AN to A, MISSING to M, NA to NA). R becomes DEGRADED with
nominal = low and an explicit interval (F18). `toCell` has no inverse for this (it throws on DEGRADED), so it is an
extension by ruling, not part of the inverse. The copies match F17 (`sourceOf`: D2.4 from D1.2, D3.4 from D3.2) and
D4.3 has no target. My own translation, built from the JSON, reproduces every baseline range.

**1b. Perturbations match the six models** [evidence-backed]. The new class calls the same
`PerturbationProtocol.signalModel` as `Report5AllModels`. It uses the same family-to-condition map (F1 missing, F4a
degraded, F4b incorrect), the same `CoverageRules.signalRowStatus` (with `worstCaseB3 = false`) and the same
`TableRow` definitions (category-sensitive, decision direction). The perturbation is applied to the v3 cell before
translation, which is the right order for a like-for-like input.

**1c. Policies** [evidence-backed]. Shared: `RangeDecision.decide(severity(min), severity(max))`, the same rule as the
six models. Own: matrix category if no uncertain signal, else INVESTIGATE (Report 5's evidence-gap action). Both are
as specified.

**1d. Recomputed headline numbers** [evidence-backed]. These are identical on Arm 1 and Arm 2 (see item 6).

| Item | Mine | Run |
|---|---|---|
| Single-level cards | 10/30 | 10 |
| Shared decisions MON / INV / HIGH / CRIT (LOW 0) | 1 / 14 / 11 / 4 | same |
| Own decisions | 1 / 25 / 3 / 1 | same |
| Label match own / shared | 12 / 20 | same |
| Missing point category-sensitive | 36/50 (72%) | same |
| Missing decision changed, own | 29/103 (28.2%) (7 up, 22 down) | same |
| Missing decision changed, shared | 30/103 (29.1%) (7, 23) | same |
| Degraded point | 18/50 (36%) | same |
| Degraded decision changed, own | 29/103 (28.2%) (7, 22) | same |
| Degraded decision changed, shared | 18/103 (17.5%) (3, 15) | same |
| Incorrect category changed | 44/183 (24.0%); FR 22/91; UE 22/92 | same |
| Incorrect decision changed, own | 12/183 (6.6%) (8, 4) | same |
| Incorrect decision changed, shared | 38/183 (20.8%) (21, 17) | same |
| QWK lowest end v2 / v3 | 0.456 / 0.429 | 0.46 / 0.43 |
| QWK upper end v2 / v3 | 0.462 / 0.459 | 0.46 / 0.46 |
| QWK decision shared / own | 0.512 / 0.156 | 0.51 / 0.16 |
| Below / equal / above, v2 (v3) | 15/15/0 (18/12/0) | same |
| Consensus in range, v2 (v3) | 27 (26) | same |
| Own-seed bootstrap, v2 lowest end; paired difference | 0.21 to 0.69; −0.13 to 0.15 | 0.20 to 0.69; −0.12 to 0.15 |

Evidence against my check [evidence-backed]: it re-implements the same published rules, so a shared misreading of
the Report 5 specification would not be caught. It is verification, not validation.

## 2. The D4.3 "not tested" choice (item 5, Minor)

**For the choice** [evidence-backed]. It follows the repository's rule: a row is NO when no cell the model reads was
changed (`CoverageRules` Javadoc). The paper already applies that rule to privilege only (Table 1 note: "80 no-op rows
per missing and degraded condition and 138 for incorrect", denominators 32/32/59) and to the NHIMG-based model (106,
109, 167). Counting the D4.3 rows would be the only exception in Table 1.

**Against** [opinion]. Privilege only skips cells by design. v2 skips D4.3 only because of a translation rule made
after the fact, and the skipped signal is v3's newest one (the least-privilege gap). A reader could argue that "this
evidence does not move v2" is itself a finding. That supports disclosing the 32 rows, not counting them.

**Alternative rates** (D4.3 rows counted as tested; all 32 leave the decision and the level unchanged, which I
checked) [evidence-backed]:

| Row | As run (NO excluded) | Alternative |
|---|---|---|
| Missing point | 72% (36/50) | 67% (36/54) |
| Missing decision, own / shared | 28% (29/103) / 29% (30/103) | 26% (29/112) / 27% (30/112) |
| Degraded point | 36% (18/50) | 33% (18/54) |
| Degraded decision, own / shared | 28% (29/103) / 17% (18/103) | 26% (29/112) / 16% (18/112) |
| Incorrect category changed | 24% (44/183) | 22% (44/197) |
| False reassurance / unnecessary escalation | 24% (22/91) / 24% (22/92) | 22% (22/99) / 22% (22/98) |
| Incorrect decision, own / shared | 7% (12/183) / 21% (38/183) | 6% (12/197) / 19% (38/197) |

**Verdict.** Keep the choice. It is consistent with the paper's treatment of privilege only. If the run is reported,
disclose it the same way: "9 no-op rows per missing and degraded condition and 14 for incorrect (v3 D4.3, which the
mapping drops)". No reading changes under the alternative: every missing-decision rate stays inside 23–34%.

## 3. Comparability with the six models

**3a. The signal copies have no effect on any output (item 6, Minor)** [evidence-backed]. Likelihood is the maximum
over every D1–D5 signal, so a copy of D1.2 into D2.4 (or of D3.2 into D3.4) cannot change the lower or upper
likelihood bound. An uncertain source makes both copies uncertain, which leaves "complete" unchanged. Test: I set D2.4
and D3.4 to not applicable instead of copying them, and 0 of 60 card-arm baselines changed (low, high, complete). The
same argument covers the perturbed rows. The README's first limit is real for the input-difference counts only. The
paper can say the copies "do not change any result".

**3b. What does differ** [evidence-backed]:
- *D4.3 dropped.* D4.3 is A in Arm 1 and M in Arm 2 on 17 cards, S on 9, NA on 3 and R [25, 100] on 1 (S13). v2
  therefore never sees Arm 2's 17 D4.3 unknowns, which is why its arms are identical. On Arm 2 it reads less
  missingness than v3 does. On S13 it also loses a known floor.
- *Policy.* The six models' Table 1 columns all use the shared policy, so only v2's shared-policy column is
  like-for-like in policy. Its own-policy column is like-for-like in inputs but not in policy.
- *Level scale.* Report 5 categories (LOW to CRITICAL) are read as levels 0 to 4 (E7 for the own policy, `severity()`
  for both). That treats v2's matrix categories as v3 risk levels. The rule is stated, but the expert comparison
  depends on it [opinion: acceptable, and stated in the run].
- *Not independent.* v2, its labels and the v3 coding share a design team. The run is post hoc, on development cards.

**3c. Verdict** [opinion]. Under the shared policy, this is the closest to a like-for-like v2 column the repository can
produce. The only input loss is D4.3 (disclose it). It is not identical to the six models, which read all 17 signals.

## 4. Implications for the paper

**4a. The 82% contrast (item 1, Must-fix)** [evidence-backed numbers]:
- v2's own data: 30 cards, 1 non-default uncertain cell in total (S02 D5.2 missing). All 29 scored cards are
  complete, so under its own policy every removal sends a card to INVESTIGATE. The 106/130 are simply the rows whose
  baseline was not INVESTIGATE (paper l. 507–509).
- Same model, same policy, on the v3 inputs: 28% (29/103), inside the six models' 23–34%. v2 resolves only 7 cards
  here (S01, S03, S06, S10, S18, S24, S29). On those 7 the own policy changes 71% (29/41) of missing tests and the
  shared policy 27% (11/41), on the same rows.
- The run's own `facts.json`: the translated v3 inputs reproduce v2's own-data level on 9 of 29 cards and its own
  action on 11 of 29.

Reading [opinion]:
- The rule explanation in the Table 6 reading (l. 808–809, "because of the change in the missing-evidence rule") is
  **supported** on resolved cards: 71% against 27% on the same inputs.
- The abstract (l. 51) and Conclusion (l. 1028–1029) put 82% beside all-card rates of other models on other data. A
  reader will take it as "the earlier model is about three times as fragile". The like-for-like all-card figure is
  28%. The abstract's "on its own data" is accurate but does not stop that reading. The Conclusion lacks even that
  qualifier; earlier critique 2026-11-28 (final paper) item 3 is **still open** (l. 1029 unchanged).
- Even if the run is not reported, the abstract and Conclusion need a qualifier that rests on existing data: "where
  every card it scores is complete".

**4b. The expert-agreement statements (item 2)** [evidence-backed numbers; opinion reading]:
- The paper does not claim v3 beats v2 on agreement; v2 was left out under E10. E10's reason ("its actions equal the
  Report 5 labels on all 29 scenarios", l. 702) is true of v2 on its own data. It does not hold here: own-policy
  actions match the labels on 12/30.
- On the same inputs, v2's lowest end agrees at 0.46 against v3's 0.43 (paired +0.03, −0.12 to 0.15). Its consensus
  coverage is 27 against 26, and it is below the consensus on 15 cards against 18.
- The model-evolution section (3.9) lists the v2-to-v3 changes. A reader may infer that they improved agreement with
  the experts, and this run gives no support for that.
- No existing sentence becomes false. Two become a choice presented as a fact: l. 35 ("never a like-for-like column")
  and l. 997 ("v2 not comparable [evidence-backed]").
- The run was chosen after the expert results were known. Its result is unfavourable to v3, so reporting it reduces
  selection bias, and leaving it out raises it.

**4c. The own-data QWK 0.71 (item 3, Should-fix)** [opinion]. The README cites it "for reference". In the paper, a
0.71 against 0.46 contrast invites the explanation "the inputs differ". Part of that difference may be the card-text
difference that the 2026-11-28 ruling keeps out of the paper. I have not checked this and did not open the earlier
texts. Citing 0.71 without that disclosure could imply that the experts and the models saw the same card text, which
the ruling forbids. Keep 0.71 out of the paper. It is also agreement with the labels' own model (E10 reasoning).

**4d. Provenance (item 4, Should-fix)** [evidence-backed]. `run.json`: "code_commit: NOT COMMITTED"; base 4a11834,
dirty tree. If any figure enters the paper, commit the class, test, script and results folder first, and cite that
commit (the "only final runs reported" ruling is easiest to defend with a commit).

**4e. What not to report (item 7, Minor)** [opinion]. Own-policy decision QWK 0.16 measures how many cards are complete
(INVESTIGATE is read as Moderate on 25 cards). Label agreement (20/30 shared) is not independent. Neither adds
anything a reader needs.

## Experiments that would settle open points
- D4.3 effect: rerun v3 with D4.3 set NA on every card and compare QWK and the missing-decision rate with v2 (shared).
  If v3 moves to about 0.46, the v2–v3 gap is the D4.3 handling, not the model structure.
- Rule versus data: the 71% / 27% split on the 7 resolved cards already isolates the policy on fixed inputs. A larger
  resolved set (Arm 1 with A for M) would firm it up.

## Earlier critique items
- 2026-11-28 final-paper item 3 (Conclusion "82%" without "on its own data"): **open**, and strengthened by this run.
- No earlier claim of mine is contradicted. My earlier acceptance of "v2 not comparable" as evidence-backed (prior
  critiques) is now **revised**: it is comparable under a stated mapping, at the cost of D4.3.

---

## Proposed paper wording (if the researcher includes the run)

**Section 3.9, new paragraph after the Table 6 reading:**

> **Post-hoc check: v2 on the v3 inputs** [evidence-backed; exploratory, chosen after all results, including the
> expert round, were known; not pre-specified]. v2 was also run on the same 30 coded cards as the six models,
> translated by the lab's reverse mapping (Appendix A.6, F17 and F18). The two copied signals do not change any
> result, because likelihood is the maximum over all its signals. v3 D4.3 is dropped, so Arm 1 and Arm 2 are
> identical for v2, and its 9 missing, 9 degraded and 14 wrong-value tests on D4.3 are no-op rows, left out as for
> privilege only. Under its own policy, v2's decision changed in 28% (29/103) of missing tests, inside the six models'
> 23% to 34%. On the 7 cards it resolves, the rate was 71% (29/41), against 27% (11/41) for the same rows under the
> shared policy. Under the shared policy its rates were 29% (30/103) for missing, 17% (18/103) for degraded and 21%
> (38/183) for wrong values. The 82% in Table 1 therefore reflects v2's own data, on which every card it scores is
> complete, as well as its missing-evidence rule. v2's lowest end agreed with the two experts' consensus at QWK 0.46
> (95% CI 0.20 to 0.69), against 0.43 for v3 (paired difference +0.03, −0.12 to 0.15; descriptive only). On the same
> inputs, v3 is not shown to agree better with the experts than its predecessor. This is agreement with two experts on
> development cards, not validation. Source: `results/2026-11-28-v2-on-v3-inputs/`.

**Abstract, l. 51:** "...against 82% (106/130) for v2 on its own data, where every card it scores is complete (28%
on the same inputs as the others, in a post-hoc check)."

**Conclusion, l. 1028–1029:** "...against 82% for the earlier 18-signal model on its own data (28% on the same inputs,
post hoc)."

**l. 35:** append "A post-hoc run of v2 on the v3 inputs is reported in section 3.9."

**Limits, l. 997:** "**v2 comparable only post hoc** [evidence-backed]. Its Table 1 column runs on its own data and
policy. The post-hoc run on the shared inputs (section 3.9) drops v3 D4.3 and was chosen after the results were
known."

**If the run is not included**, apply only the abstract and Conclusion qualifier "where every card it scores is
complete", which rests on the existing data, not on this run.
