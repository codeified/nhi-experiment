# Open questions

| # | Question | Raised by | Blocking? | Status (2026-11-11) |
|---|---|---|---|---|
| Q1 | Spec machine conditions: "no exposure or activity" = exposure component 0? "damage unknown" = any D4/D6 M or R? S/A merge tie-break? Proposed answers in critique D7 | critic | Yes, for action text | OPEN. No researcher ruling yet; critique D7 proposed answers stand |
| Q2 | Freeze the Report 5 expected-action labels (15 still pending confirmation) | critic D8 | Yes, for any Report 5 comparison | OPEN. Report 5 labels are descriptive only in the plan, so this does not block the freeze [opinion, DECISIONS.md note after P-043]; still needed for any Report 5 comparison |
| Q3 | Facts-changed audit for rewritten cards (S12, S14, S22, S24 and cards with facts added back) | critic D1 | Yes, for Report 5 comparison | OPEN. Same standing as Q2 |
| Q4 | Academic independence of the expert review: the current instrument is hosted in an employer environment with employer branding and reviewers are colleagues. Decide whether to use an unbranded, independent instrument, and confirm ethics/IRB requirements with the advisor | researcher | Yes, before sending | OPEN, partly answered. Employer-affiliated raters from different teams are allowed and the shared employer is a stated limitation (P-035 response, DECISIONS.md, "Researcher response, 2026-11-11"). **The rating tool and ethics sign-off are still open and block any contact with raters** |
| Q5 | Held-out scenarios: who outside the design team can write 15+ scenarios from public incident patterns? | professor review | No (strengthens claims) | OPEN (not blocking). The study is a pilot; the held-out amendment route stays open (P-032 response) |
| Q6 | Critique file is at `docs/research-notes/critique-v3.md`, but `docs/critique/` is empty and STATE/handoff point there. Move or copy it (critic's area, so not done by research-modeler)? | research-modeler | No | OPEN, probably resolved: `docs/critique/` now holds the critiques. Not a researcher ruling; the researcher confirms closure |
| Q7 | P-009: reword R11 only (A) or also restrict it (B)? | research-modeler | No, but before spec freeze | **CLOSED 2026-11-11.** Option A; spec reworded (P-009 response, DECISIONS.md, "Researcher response, 2026-11-11"; `SPEC_v3.md` section 4 step 3) |
| Q8 | Who are the 2+ independent coders (P-010) and the 3-5 experts per card? Sample size and recruitment need advisor/ethics input alongside Q4 | research-modeler | Yes, for the analysis plan | **PARTLY CLOSED 2026-11-11.** Pilot coders are the AI first pass plus the researcher (R-3; P-033 response); 3 experts per scenario (P-034 response). Open: an outside coder before any non-pilot claim (Q21) |
| Q9 | Elicited base rates for Arm 4 (A replaced by distributions) need a public, citable source or an elicitation protocol; none identified yet | research-modeler | No | OPEN (not blocking). No source or elicitation protocol yet |
| Q10 | Analysis plan numbers only the researcher can set: non-inferiority margin delta (suggest 0.10), expert-alpha threshold, bootstrap B, whether to include a draft-shown arm (P-016) | research-modeler | Yes, before the plan is committed | **PARTLY CLOSED 2026-11-11.** Draft-shown arm removed (R-1); bootstrap B = 10,000 fixed (Q32 response). Delta (P-036) and the alpha threshold (P-037) are deferred: they must be set before expert ratings are seen, or results depending on them are exploratory |
| Q11 | B3 definition: do unknowns include only M and R (primary) or also A (variant B3-A)? Is the D-008 "27/30 High or above" figure for Arm 1 or Arm 2? Implementer to confirm from outputs | research-modeler | No | OPEN (not blocking). Implementer to confirm the D-008 figure from outputs |
| Q12 | Upper-bound saturation in S01-S30 comes from unknown impact signals (D6.1/D6.2/D4.1 at 100) and R11, not from likelihood unknowns. Should impact-side unknown handling be studied (separate proposal), given R12 "unknown damage → investigate"? | research-modeler | No | OPEN (not blocking). No proposal written |
| Q13 | The expert crosswalk works on components: under P-018, should a hygiene "not enough information" map to ceiling 75 and an exposure one to 100 (the MAX of member ceilings)? | research-modeler | No, but before the review is scored | OPEN, probably moot: P-018 was rejected, so no ceiling map exists. The researcher confirms closure |
| Q14 | Report 6 anchor text at 100 for each signal is not in the repo; the P-018 ceiling table assumes the worst state of the signal name. Add anchors to the reference pack? | research-modeler | No | OPEN (not blocking). Anchor text still not in the reference pack; linked to Q35 |
| Q15 | The researcher mentioned 10 NHIMG baseline scenarios mapped to the OWASP NHI Top 10. Neither the Top 10 page nor the scoring guide publishes scored scenarios (Top 10 = 10 risks with breach examples; guide = one worked example). Is there another URL? If not, P-023 applies | research-modeler | No | OPEN (not blocking). No other URL supplied; P-023 and P-024 (accepted) apply meanwhile |
| Q16 | Freeze the NHIMG source: save a dated archived copy of both pages (version "Updated 24 October 2026") and check the matrix, bands, overrides and unknown sentence verbatim before the model is run or cited | research-modeler | Yes, before the NHIMG model is run | OPEN, probably resolved: R-4 (accepted) archives both pages; copies and README are in `docs/sources/nhimg/`. The researcher confirms closure together with Q22 |
| Q17 | v3's D1.3 mixes sharing/reuse and human use, so the NHIMG human-use override (usage → High) cannot be represented. Accept as a limitation, or add a coding flag (a data change, needs its own proposal)? | research-modeler | No | OPEN, probably resolved: NHIMG revision 2 (P-030, accepted with amendment) takes the HUMAN flag from card text. The researcher confirms closure |
| Q18 | Minimum effect size e for "generic" patterns (suggest 0.10 absolute difference in rates, opinion). Should "partial" (two of three models) be reported as a finding, or only descriptively? | research-modeler | Yes, before A1 is frozen | **PARTLY CLOSED 2026-11-11.** Deferred by the researcher (P-038 response). It must be set before expert ratings are seen; otherwise the results are exploratory |
| Q19 | H10 reduced-card design: how many card x removed-dimension pairs? Each needs two expert groups, which multiplies the Q8 sample | research-modeler | Yes, for the expert instrument | **CLOSED 2026-11-11.** Paired reduced-card test not used in the pilot; replaced by the across-card full/partial-evidence comparison with the confirmed limited wording (P-039 response, DECISIONS.md, "Researcher response, 2026-11-11"). Causal claim is future work |
| Q20 | Who independently re-codes the draft OWASP NHI mapping of S01-S30 and the NHIMG signal-to-factor crosswalk (with the P-010 coders)? | research-modeler | No, but before the paper reports coverage | OPEN. No independent re-coder named |
| Q21 | Who independently re-codes the 30 cards against the frozen NHIMG rubric (`nhimg-card-scores.md`, P-029)? The coder must not have seen v3 signals, outputs, drafts or labels. This replaces the crosswalk part of Q20 and draws on the same pool as Q8/P-010. The adjudication rule and the kappa threshold must be set before coding | research-modeler | Yes, before the NHIMG model is run on S01-S30 | OPEN. Outside coder still sought before any non-pilot claim (R-3; P-033 response) |
| Q22 | Archive the raw copies of both NHIMG pages retrieved 2026-11-11 in the repository (guide SHA-256 `ee6fdc5d...c0fc`, Top 10 `8a705f7b...518e`; currently in session scratch only)? The verbatim check part of Q16 is done for the factor table, anchors, bands, matrix, worked example, overrides and unknown sentences | research-modeler | Yes, before the NHIMG model is run (closes Q16) | **CLOSED 2026-11-11.** R-4 (accepted): dated copies in `docs/sources/nhimg/` (git-ignored), README with fingerprints tracked; model frozen to these versions |
| Q23 | Naming: with the three-part impact (P-025), the tier steps of criticality go beyond the guide. Keep "NHIMG-based model" (V-G reported as the guide-only variant), or call the primary "NHIMG-based (extended impact)"? | research-modeler | No, but before the paper | **CLOSED 2026-11-11.** R-6 (accepted): "NHIMG-based model", with the stated write-up wording; V-G in the appendix |
| Q24 | Gap cards (P-031): option A, B or C? If B or C, who writes them from primary disclosures, which still have to be found and confirmed? | research-modeler | No | **CLOSED 2026-11-11.** P-031 / Q24 accepted with change (up to 6 test-only gap cards from primary disclosures, written by the design side, no expert review) |
| Q25 | Breach-analogue tag rule (R-2): use the mechanical rule from the coverage table (22 tagged, 8 untagged)? Independent re-coding of the mapping is still needed (see Q20). Proposed P-040 | research-modeler | Yes, before expert data are analysed | **CLOSED 2026-11-11** for the rule: mechanical rule primary, revisit later; any later rule secondary (P-040 response, DECISIONS.md, "Researcher response, 2026-11-11"). Independent re-coding of the mapping remains under Q20 |
| Q26 | Dimension-level definitions of the shifted and assumed-normal perturbations for cross-model comparison (analysis plan 11.2). Proposed P-041 | research-modeler | Yes, before A1 is frozen | **CLOSED 2026-11-11.** Plan 11.2 definitions accepted (P-041 response) |
| Q27 | Exact operationalisation of the unknown-rule swap (analysis plan 11.7). Needs a written spec proposal before the java-implementer builds the switch. Proposed P-042 | research-modeler | Yes, before the swap is run | **PARTLY CLOSED 2026-11-11.** Form accepted (P-042 response; R-5). Spec proposal written: `docs/research/unknown-rule-swap-spec.md`, **P-044 (Proposed)**. Closes when the researcher approves P-044 and rules on its points A1-A3 (see Q37) |
| Q28 | Gap card G04 is a human administrator account, not a machine credential. Keep (flagged), drop, or find another primary disclosure of a retained machine credential? Proposed P-043 | research-modeler | No | **CLOSED 2026-11-11.** G04 dropped; offboarding of machine credentials reported as uncovered; sanity-check rule accepted (P-043 response) |
| Q29 | Freeze-list decisions P-032 to P-039 (claims, coder, panel, instrument and ethics, margin, thresholds, effect size, H10 size). Q4, Q5, Q8, Q10, Q18, Q19 and Q21 feed these | research-modeler | Yes, before the plan is frozen | **PARTLY CLOSED 2026-11-11.** Researcher responses recorded for P-032 to P-039. Deferred: P-036, the alpha threshold in P-037, and P-038. Formal status marking is the researcher's |
| Q30 | **Critique S29 description does not match the card.** `docs/critique/NHI_Critique_v3_2026-11-08.md`, item D2, describes S29 as "privilege creep over time" and says the card states "no review in 2 years". The card text (`docs/nhi-v3-reference/data/review_cards.json`, S29, "Messaging service with nonexportable key operations") says nothing about review age: it is a notification service using a Tier-2 messaging cryptographic service with nonexportable keys; granted = inspect key metadata and invoke resource-scoped cryptographic operations; needed = read configuration strings in the shared key vault. The real 25-vs-50 ambiguity is whether crypto operations are the same capability class as config reads or one class above. D2 also points to Q2, which is about Report 5 labels, not S29. Correction belongs to the independent critic (pre-tag task 4); not edited by research-modeler. **Update 2026-11-11:** the critic has filed `docs/critique/2026-11-11-critique-correction-S29.md`; the researcher decides whether that closes this question | research-modeler | Yes, before the plan is tagged | **PARTLY CLOSED 2026-11-11.** The critic filed the correction (`docs/critique/2026-11-11-critique-correction-S29.md`), and the P-004 response records the corrected description. The researcher confirms closure (pre-tag task 4) |
| Q31 | With 3 experts per card, the NEI rule (analysis plan section 4 item 2) excludes a component from ordinal agreement whenever exactly one expert answers NEI (2 numeric answers < 3). Keep the rule as written, or change the minimum to 2 numeric answers before any rating is seen? Changing it after ratings are seen would be exploratory | research-modeler | Yes, before ratings are seen | **CLOSED 2026-11-11.** Researcher's Q31 rule: use the ratings given; if all experts answer NEI, the card is "undecidable for experts" and is compared with the model's gap/INVESTIGATE output; report how many cards rest on 1 or 2 ratings |
| Q32 | The researcher deferred P-037. Does the deferral cover only the expert-reliability threshold, or also B = 10,000, the tie rule (higher level) and the strict-majority NEI rule? The plan currently keeps those three as written | research-modeler | Yes, before ratings are seen | **CLOSED 2026-11-11.** B = 10,000; ties resolve to the higher level; the strict-majority NEI rule is replaced by the Q31 rule. Only the alpha threshold stays deferred (Q10) |
| Q33 | Full- vs partial-evidence comparison (analysis plan 11.6 item 3): what rule classes each card as full or partial evidence? It must use card text only (not model output) and be fixed before ratings are seen; otherwise the comparison is exploratory | research-modeler | Yes, before ratings are seen | **CLOSED 2026-11-11.** Tightened rule frozen with clarifications 1-3 (Q33 entries, DECISIONS.md, "Researcher response, 2026-11-11"). Remaining label ambiguities are settled at reconciliation, each with its reason |
| Q34 | Q33 clarification 1 check ("not established whether misuse happened" must not drive an unknown code). Result: no cell is clearly affected. No D3 signal is M in either arm, and no NHIMG U code rests on misuse wording (S07 and S24 usage U rest on the card being silent about whether the identity is used). **Borderline: S02 D5.2 = M (both arms).** The deciding sentence mixes an exposure fact and a misuse fact: "The available record does not establish whether the actual secret value appeared in logs or was accessed by an unauthorized reader". The Evidence limits field adds "Log-content verification ... remain[s] unavailable". My reading [opinion]: the M rests on the exposure half (whether the secret is in the logs), so it stands under the ruling. In-memory reference check, data unchanged: with D5.2 = A instead, only the likelihood upper bound moves (Very high to High); risk Low-Very high, INVESTIGATE, the evidence gap and agreement with Report 5 labels are unchanged in both arms. Does the researcher agree that S02 D5.2 stays M? **CLOSED 2026-11-11 (researcher ruling):** S02 D5.2 stays Missing, no change. A scope statement was added to `SPEC_v3.md` section 2 and to analysis plan section 0: exposure conditions only; suspected or confirmed unauthorized use is an incident, outside the model; misuse wording is neither scored nor coded as unknown | research-modeler | Closed | **CLOSED 2026-11-11** (see text; Q34 response, DECISIONS.md, "Researcher response, 2026-11-11") |
| Q35 | D5.2 (credential leakage) anchor definitions at 0/25/50/75/100 are not written in `SPEC_v3.md` or elsewhere in the v3 reference pack, so S02 and other D5.2 codes cannot be checked against written anchors. Facts found, not used as anchors: the Report 5 Java enum names D5.2 "Credential Leakage & Unauthorized Access to Secrets" (`src/main/java/com/nhi/experiment/revised/SignalDefinition.java`). That older name includes unauthorized access, which the 2026-11-11 scope ruling places outside the model. Report 5 scenario notes (`src/main/resources/nhi5/scenarios.json`, S24) give scenario-level readings of 25 and 75 only. Add the Report 6 anchor text to the reference pack (with Q14)? research-modeler has not written any anchors | research-modeler | No, but before independent coding of D5.2 is adjudicated | OPEN. No anchors written; linked to Q14 |
| Q36 | Two expert responses arrived before the freeze and are sealed until the tag. Confirm for them: the collection tool, the ethics clearance, and that the experts rated cold (no draft ratings, no breach-analogue tag). If any check fails, say how those responses are treated (excluded, or reported separately) before the seal is broken | research-modeler (from the researcher response on expert data) | Yes, before the sealed responses are opened | OPEN |
| Q37 | Unknown-rule swap spec (P-044) rulings: A1, does a partial range (R) trigger the v3 Medium floor (accepted wording: yes; affects S29 only)? A2, R11 reads the unraised low likelihood (recommended)? A3, the weighted-average model stays unchanged in both swap runs? | research-modeler | Yes, before the swap is built | OPEN |
| Q38 | **NHIMG override flags under perturbation.** Plan 11.2a perturbs factor codes only and says nothing about the LEAK and DORM-ADM flags. Implemented literally: flags are card codes and stay fixed. Effect: 55 perturbation rows (S03, S05, S08, S21, S22) perturb a flag's premise factor (exposure for LEAK; usage or the privilege part for DORM-ADM); e.g. S05 exposure set to U still fires LEAK, so S05 stays Critical. Should a flag become unknown (low: off, high: on) when its premise factor is set to U, or be re-derived after a shift? Rows are marked in column `note` of `results/2026-11-11-three-model-first-pass/java/output/perturbation_runs.csv` | java-implementer | Yes, before NHIMG F1-N/F2-N/F4-N rates are reported | OPEN |
| Q39 | **NHIMG variant definitions.** (a) V-G "C limited to {1, 3, 7}" implemented as C 6, 8, 9 -> 7 and U high -> 7. Every C >= 6 lies in the High band, so V-G cannot change any impact band, level or decision (proved by test; confirmed on all 30 first-pass cards); only the `impactHigh` rank tie-break changes. Is that the intended mapping, and is a variant that is level-identical by construction still wanted? (b) N-S3 implemented as: U factors' low = 0; if any factor is U (p does not count), the likelihood band is at least Medium on both vectors. On S01-S30 the floor never raised a high band | java-implementer | No, but before the appendix is written | OPEN |
| Q40 | **F4-N "±1 band" sensitivity (plan 11.2a) is not defined enough to build.** Which point does a code take after moving one band (e.g. exposure 7 -> 4 or 1; usage 2p -> ?; impact parts)? Not built | java-implementer | No (sensitivity only) | OPEN |
| Q41 | **Shift edge cases (F4-dim, F4-N).** Implemented: (a) a cell that cannot move (v3/B2 outside 0..100; NHIMG clipped to the same value) is left unchanged, and a test where no cell moves is not run; (b) NHIMG values are clipped to 0..9 as written, so R and S can be shifted to 8 or 9, above their own scale maximum of 7; (c) a shifted p code keeps p (low = s +/- 2, high 9); (d) "supported" cells = S and S0, as in SPEC_v3 section 8 (plan F4 says "S cells"); (e) Ctrl (yes/no/U) is never shifted. Confirm or replace | java-implementer | Yes, before F4 rates are reported | OPEN |
| Q42 | **F2-N unit of exposure and linkage.** (a) Every card x dimension pair is a test, including pairs where nothing is linked (no-op): D3 27 of 30, D1 19, D5 19, D2 12, D6 10, D4 6. Rates per card x dimension therefore include structural zeros. Keep, or also report rates over affected pairs? (b) Criticality C is linked to D6 only (plan 11.2a table); `nhimg-card-scores.md` 2.7 adds "the environment split also touches D4.2". Should F2-N(D4) also set C to U? | java-implementer | Yes, before G1/G4 are evaluated | OPEN |
| Q43 | **Rank keys.** v3: (highLevel, lowLevel), then id. Weighted-average: baselines.md says "raw continuous score desc" without naming the vector; implemented T(high vector), then T(low vector). Kendall tau-b uses the rank keys without the id tie-break (ties stay ties); top-10 membership and rank displacement use positions with the id tie-break, so they depend on id order when ties straddle position 10. Confirm | java-implementer | Yes, before queue outcomes are reported | OPEN |
| Q44 | **Structural facts found while building** (add to plan 11.4 "structural" before any pattern is classified?). Facts from the run: (a) in v3, missing evidence can **lower** the upper bound, only through R11 (R11 fires when the low-vector likelihood is >= Moderate, and missing evidence lowers the low vector): 7 rows (S04 both arms, S22 Arm 2); (b) in the NHIMG model, U has low value 3, above coded values 1 and 2, so setting a coded factor to U can **raise** the low level (25 rows in F1-N/F2-N/F2-fleet-N), and the reverse operation can **lower** it (61 rows in F3-N); both disappear under N-S2; (c) the NHIMG side of the unknown-rule swap (11.7) is the same operation as N-S2 | java-implementer | Yes, before the generic-pattern classification | OPEN |
| Q45 | **Q11 data point.** B3 (A stays 0) gives 27/30 at High or above in **Arm 1** and 28/30 in Arm 2; B3-A gives 30/30 in both. The D-008 figure 27/30 matches Arm 1. Whether A counts as unknown for B3 is still the researcher's call | java-implementer | No | OPEN |


Note 2026-11-11 (researcher response, recorded in `DECISIONS.md`): Q7 answered (option A, spec reworded). Q28 answered (G04 dropped; offboarding of machine credentials uncovered). Q8 partly answered (pilot coders are the AI first pass plus the researcher; 3 experts per scenario); an outside coder (Q21) is still sought before any non-pilot claim. Q18 and Q10 (delta, alpha threshold) deferred: to be set before expert ratings are seen; otherwise exploratory. Q19 superseded by the across-card comparison (see Q33). Q25, Q26, Q27 answered (mechanical tag rule primary; dimension definitions accepted; swap form accepted, spec proposal still needed). Q4 remains open and blocking for the rating tool and the ethics sign-off.

Note 2026-11-11: Q24 (gap cards) is answered by the researcher's decision: option B with changes, up to 6 cards, test only, written by the design side (not an outside writer). Four cards are drafted in `docs/research/gap-cards.md`; the open point is Q28. Part of Q10 is closed: the draft-shown arm is removed (R-1).

| Q46 | Should the swap report pair v3-swap with NHIMG N-S3 (the literal guide rule) and avoid the phrase "common unknown rule" for run 1? (P-046) | independent-critic | Yes, before the swap sentence is written | OPEN (2026-11-13) |
| Q47 | NHIMG primary: a floor of 3 on an unknown factor can lie above a coded value, so the range is not a bound. Accept as a stated structural fact (P-047), or revisit N8? | independent-critic | No, but before G2/G3 are classified | OPEN (2026-11-13) |
| Q48 | Who recomputes a sample of NHIMG, weighted-average and perturbation rows independently of the Java and of the implementer's Python before any rate is cited? | independent-critic | Yes, before rates are reported | OPEN (2026-11-13) |
| Q49 | Weighted-average model reach: on S01-S30 its worst-case vectors cannot reach the High cut-point, so it can never output HIGH or CRITICAL there. Report this as a structural fact before any agreement comparison, and add a cut-point-free (rank) outcome as primary for this model? Also report cards touched per swap run beside every pattern classification (see addendum A1, A2) | independent-critic (addendum 2026-11-13) | No, but before the plan is frozen | OPEN |
| Q50 | Who wrote `docs/nhi-v3-reference/data/review_drafts.json`, when, and from what? Its components lie inside v3 Arm 2 component ranges on 90 of 90 cells and its derived risk has v3's low end on 30 of 30 cards, but it is not a mechanical v3 run (S01 and S11 share provenance yet differ). No generator is in the repository | independent-critic (2026-11-13) | Yes, before any statement about drafts or circularity in the paper | OPEN |
| Q51 | Rating tool and ethics for the five reviewers in `nhi_calibration_answers_v5.csv`: where was the tool hosted, was consent recorded, and may participant names stay in repository documents (handoff, STATE, run.json, output CSVs), or should they be replaced by codes? Extends Q4 and Q36 | independent-critic (2026-11-13) | Yes, before the data are reported | OPEN |
| Q52 | Which reading of an expert risk range is primary: its lowest end (implementer) or "could not decide" under the Q31 rule? The worst-case baseline moves from 0.01 to 0.67 between readings. Fix before any new ratings are seen | independent-critic (2026-11-13) | Yes, before H2 is reported | OPEN |
| Q53 | The researcher now sees model output before finishing their own NHIMG coding and full/partial labels (R-3 safeguard). Will that coding be reported as non-blind, and is an outside coder (Q21) now needed for the pilot coding too? | independent-critic (2026-11-13) | Yes, before coding results are reported | OPEN |

- 2026-11-13 (independent-critic): Q48 update. Independent recompute done: NHIMG baseline 240 of 240 rows, weighted-average 540 of 540, perturbation rows 5,802 (v3 and weighted-average) and 1,361 (NHIMG) in the first pass, and 2,901 and 1,361 in the swap runs, all match on levels, decisions and gaps. Rank and top-10 fields not checked. Suggested status: partly closed (ranks open); the researcher confirms. See `docs/critique/2026-11-13-critique-expert-agreement-and-q48.md` section 4.

- 2026-11-13: Q27 and Q37 closed. Swap rulings A1-A3 answered by the researcher, spec P-044 approved and built (results/2026-11-13-unknown-rule-swap/). See DECISIONS.md, researcher responses.

| Q54 | v2 crosswalk (P-051): X1 (D1 to authentication, D2 and D4.3 to misconfiguration, MAX within input) as primary and X2 (v2's historical coding) as the only sensitivity? Must be ruled before any v2 output exists; a choice made after seeing v2 output is exploratory | research-modeler (2026-11-13) | Yes, before v2 is run | OPEN |
| Q55 | v2 decision (P-052): shared policy as primary and native `DecisionEngineV2` with computed confidence as secondary? Is the per-input quality rule (COMPLETE if low = high, MISSING if all members M, else PARTIAL; A counts as known) acceptable? | research-modeler (2026-11-13) | Yes, before v2 is run | OPEN |
| Q56 | MSE eligibility (P-054): no-gap cards per model only (recommended), or also an all-30 "range-preserving" target (low and high unchanged)? The second removes the eligibility difference between models but is a third target added after results were seen | research-modeler (2026-11-13) | Yes, before MSE is run for the new models | OPEN |
| Q57 | Does v2 enter the generic-pattern rule (plan 11.4), which was fixed for three named models? Recommended: no; v2 is reported beside them like B1 and B3 | research-modeler (2026-11-13) | Yes, before any pattern is classified | OPEN |
| Q58 | NHIMG override flags in MSE: apply the Q38 ruling to MSE as well (recommended: one reading for both; my recommendation for Q38 is "premise dropped -> flag unknown: off low, on high")? Until ruled, MSE runs with flags fixed and marks affected rows | research-modeler (2026-11-13) | Yes, before NHIMG MSE is reported | OPEN |
| Q59 | v2 has no written specification; the code is its only contract, and `model/Evidence.java` comments group privilege under Threat and misconfiguration under Exposure, the opposite of `RiskCalculatorV2`. Confirm the calculator governs (overall risk is unaffected; construct sub-scores depend on it) and that `coverage-completion-proposal.md` sections 2-4 serve as v2's contract | research-modeler (2026-11-13) | No, but before v2 construct scores are reported | OPEN |
| Q60 | With v2 added, the generic-pattern rule (plan 11.4) has four models, but "partial" was defined as "holds in exactly two models" and "model-specific" as "one model". How are patterns that hold in two or three of the four classed in the four-model classification? Also: v2 is NA in the unknown-rule swap, so does the swap sentence ("does each pattern hold under a common rule") use the three swapped models only? Suggested reading [opinion]: "partial" = holds in two or three of four, with the models named; swap sentence on the three-model set, v2 marked NA. Must be fixed before any pattern is classified; the three-model classification is unaffected | research-modeler (2026-11-13, plan amendment of 13 November) | Yes, before any four-model pattern is classified | OPEN |

| Q61 | Missing-dimension rates: should cross-model "most contributing dimension" claims use a common card set and require the same direction of change (P-058)? Current per-dimension rates use different denominators per dimension, and the changes go down to INVESTIGATE in some models and up to INVESTIGATE in others | independent-critic (2026-11-14) | Yes, before any cross-model dimension sentence | OPEN |
| Q62 | MSE denominator under "assumption inclusive": selectable cells (implemented, A counts) or evidenced cells only (S, S0, R; the researcher's wording)? Coverage reading 5 (P-059) | independent-critic (2026-11-14) | Yes, before MSE rates are reported | OPEN |
| Q63 | NHIMG flag rule: does a flag the card does not set stay off when its premise is removed (implemented), or become unknown too? Decisions are unchanged either way; upper levels differ on 3 cards. Coverage reading 4 | independent-critic (2026-11-14) | No, but before NHIMG upper-level rates are reported | OPEN |
| Q64 | Is queue-position agreement with the experts' lowest end a meaningful outcome at all, given that the queue sorts on the upper bound first and the experts gave no priority order (P-061)? | independent-critic (2026-11-14) | No, but before queue outcomes are reported | OPEN |

### Running the Report 5 protocol on all six models (research-modeler, 2026-11-14; all OPEN)

Glossary: question 1 = Q65, 2 = Q66, 3 = Q67, 4 = Q68, 5 = Q69, 6 = Q70, 7 = Q71, 8 = Q72. The spec is proposal
P-062; the researcher decision it implements reverses P-056; the shift question links to Q41; the worst-case
narrowing is P-060; the MSE display rule comes from P-055. "Complete-evidence card" = no missing and no
partial-range input in the arm. "Resolved card" = the model's own baseline has no evidence gap. All results of
this protocol are exploratory (chosen after cross-model outputs existed). Questions 1 to 3 block the implementer.

1. **Which cards are perturbed?** Report 5 perturbed only cards with complete evidence. For our models I suggest
   the same rule, one shared set: 14 cards in Arm 1, 9 in Arm 2. It is decided from inputs only, and it happens
   to equal the cards that v3, weighted average, v2 and privilege only all resolve. Each model's own resolved
   cards would be the side check. The guide-based model has no complete-evidence card, so it uses its own 3
   resolved cards either way. **Recommendation: shared complete-evidence set first, own resolved cards as the
   side check.** Blocking.
2. **Which arm comes first?** Report 5 had no least-privilege-gap signal, and the existing v3 run of this
   protocol is Arm 1 (unstated need assumed 0). The common protocol uses Arm 2 first. **Recommendation: Arm 1
   first, Arm 2 as the side check, for this protocol only.** Blocking.
3. **How big is "one step" for the guide-based model, and what happens at the edge?** I suggest 2 points on its
   0-9 scale (one step of the guide's privilege anchors 1/3/5/7/9), each impact part on its own scale, the
   control yes/no part never shifted, and a wrong-value test run only when the full 2-point step fits (Report 5's
   rule). The current stress tests clip instead, and that question is still open. **Recommendation: full steps
   only, and use the same ruling for both protocols.** Blocking for the guide-based incorrect-evidence row.
4. **Keep the guide-based column?** It rests on 3 cards and on first-pass AI codes, and two of the three cards
   are decided by the leaked-credential override. **Recommendation: keep it, counts only, labelled "3 cards,
   first-pass codes".**
5. **Show MSE averages side by side?** You ruled earlier that raw MSE sizes are never compared across models.
   The Report 5 table shows averages. **Recommendation: show them as a display exception, each with its number
   of selectable inputs and the note "not comparable across columns"; no sentence ranks models by size.**
6. **Decision-change row for the Report 5 column?** The Report 5 model sends every uncertain card to
   "investigate", so its decision-change count mostly counts cards that were not already at investigate.
   **Recommendation: compute it from the saved Report 5 files (no rerun) and label it "own policy, not
   comparable".**
7. **Worst-case degraded row.** The worst-case model reads only the upper end, so degraded equals
   over-reporting. On the shared card set there is no exception. **Recommendation: mark it "degenerate" on the
   shared set; in the side check, follow the critic's narrowing proposal if you accept it.**
8. **Missing-evidence range: each model's own rule, or Report 5's "try all five values"?** On the shared set they
   give the same answer for every signal model. They differ only for the guide-based model, whose unknown low
   point (3) can sit above a coded 1 or 2. **Recommendation: each model's own rule; no extra run.**

| Q65 | Report 5 protocol card set (question 1 above) | research-modeler (2026-11-14) | Yes, before aggregation | OPEN |
| Q66 | Report 5 protocol arm (question 2 above) | research-modeler (2026-11-14) | Yes, before aggregation | OPEN |
| Q67 | Guide-based step size and edge rule (question 3 above; links to Q41) | research-modeler (2026-11-14) | Yes, for the guide-based incorrect row | OPEN |
| Q68 | Keep the guide-based column (question 4 above) | research-modeler (2026-11-14) | No | OPEN |
| Q69 | MSE averages side by side (question 5 above) | research-modeler (2026-11-14) | No, but before the table is shown | OPEN |
| Q70 | Report 5 decision-change row (question 6 above) | research-modeler (2026-11-14) | No | OPEN |
| Q71 | Worst-case degraded row (question 7 above) | research-modeler (2026-11-14) | No | OPEN |
| Q72 | Missing-evidence range rule (question 8 above) | research-modeler (2026-11-14) | No | OPEN |

### Using the researcher's Azure lab (research-modeler, 2026-11-14; all OPEN)

Glossary: question 1 = Q73, 2 = Q74, 3 = Q75, 4 = Q76, 5 = Q77, 6 = Q78, 7 = Q79, 8 = Q80, 9 = Q81, 10 = Q82, 11 = Q83,
12 = Q84. The protocol is proposal P-063; the evidence-coding convention for lab cards is P-064. Question 6 is the same gap
as the earlier anchor questions Q14 and Q35; question 12 draws on the coder pool of Q21; a cold expert round on lab cards
would be blocked by Q4 and Q51. "Design-intent register" = the researcher's written record, made before any extraction, of
what each lab identity was built to be. "Snapshot" = one read-only export of lab telemetry at a fixed time. "Replay" =
re-running extraction on the saved snapshot with one source left out. Lab identities are named by research ID only.
Questions 1 to 8 block the minimal version.

1. **Is the lab fully independent of your employer?** You describe it as a personal environment built for this study. To
   satisfy the independence rule, please confirm: the tenant and subscription are yours and paid by you (not employer
   credits or an employer-provided subscription benefit); no employer accounts, guests, devices or tooling are linked;
   nobody else's activity or data is in it. **Recommendation: confirm in writing in the decisions log; if any link
   exists, stop and we redesign.** Blocking.
2. **Start small?** The minimal version uses the 10 identities as they are, one snapshot, free-tier logs, five of the six
   models, and replay only (no changes in Azure). Planted additions, a real log switch-off, blind card coding and the
   guide-based model come later, each with its own dated go-ahead. **Recommendation: yes, minimal version first.**
   Blocking.
3. **Write the design-intent register before anything is extracted.** For each identity: what it is meant to be able to
   do, what it actually needs, how critical and how sensitive its target is, which conditions you built in on purpose,
   and the credential type of the identity-administration service principal (not stated in the inventory). This is what
   the models' predictions are computed from, so it must be committed first. **Recommendation: yes; I can supply a blank
   template.** Blocking.
4. **The Key Vault identity has two names that disagree.** Its canonical name says it is a vault "officer" (a role that
   can change secrets); its Azure name says "reader". Which role does it hold, which does it need, and is the mismatch a
   planted condition or a naming slip? **Recommendation: record both the granted and the needed role in the register; do
   not rename anything in Azure before the snapshot, because a rename is itself logged.** Blocking for that identity.
5. **How do your 0-100 criticality numbers become model values?** The models use 0/25/50/75/100. **Recommendation:
   nearest step, ties go up (30 to 25, 60 to 50, 80 to 75, 95 to 100), and data sensitivity is taken from the register,
   marked "declared", not from telemetry.** Blocking.
6. **Several signals have no written cut-points.** The rules for credential age, sharing, workload link, ownership,
   dormancy, activity and exposure need the Report 6 anchor text, which is not in the repository (same gap as before).
   **Recommendation: add the anchor text first; until then those signals are extracted as raw quantities (for example
   "days since last sign-in") and reported, but not scored.** Blocking for those signals.
7. **Data handling.** Read-only access; no secret values or app-setting values ever read; no credentials in the
   repository; tenant, subscription, object, app and key identifiers, resource names and IP addresses replaced by stable
   pseudonyms in `results/`; your own sign-in identity removed; the raw export kept outside the repository; you run the
   export yourself and no agent connects to Azure. **Recommendation: approve as written.** Blocking before the snapshot.
8. **Which licences and log categories does the tenant have now?** Some sources need paid Entra editions (for example
   usage reports and leaked-credential details). Please state the Entra edition and which Entra log categories already
   flow to the workspace (service-principal and managed-identity sign-ins in particular). **Recommendation: report it;
   buy nothing for the minimal version.** Blocking for the final column of the observability map.
9. **Keep logs for 90 days from now?** Dormancy and need-from-observed-use both require a long window, and the workspace
   default is 30 days. **Recommendation: set 90-day retention now on the sign-in, audit and resource-log tables (small
   cost), and record the date; this is a change to the lab, not to any model.**
10. **The guide-based model needs card codes, not signals.** **Recommendation: include it only in the extended version,
    coded from the rendered lab cards by the blind coder under the frozen rubric.**
11. **Add conditions that no identity covers yet?** Human use of a machine identity, an orphaned identity (workload
    deleted, access kept, no owner), one credential used by two workloads, and a dormant identity. Never leak a real
    credential to test leak detection. Keep the identity-administration principal limited to test objects, with no
    secret stored outside the vault. **Recommendation: add human use and the orphan first, as twins of existing
    identities.**
12. **Who codes the lab cards blind?** It cannot be you (you designed the lab) or any agent of this repository (they
    have seen the register and outputs). **Recommendation: an outside coder; fall-back is a fresh AI session given only
    the rubric and the cards, labelled as such.**

| Q73 | Lab independence from the employer (question 1 above) | research-modeler (2026-11-14) | Yes, before any lab work | OPEN |
| Q74 | Minimal version first (question 2 above) | research-modeler (2026-11-14) | Yes | OPEN |
| Q75 | Design-intent register before extraction (question 3 above) | research-modeler (2026-11-14) | Yes | OPEN |
| Q76 | Key Vault identity role and name mismatch (question 4 above) | research-modeler (2026-11-14) | Yes, for that identity | OPEN |
| Q77 | Criticality mapping to model values (question 5 above) | research-modeler (2026-11-14) | Yes | ANSWERED 2026-11-25 (Accepted: declared Report 5 tiers in the lab register; DECISIONS.md) |
| Q78 | Anchor text for extraction cut-points (question 6 above; links to Q14, Q35) | research-modeler (2026-11-14) | Yes, for the affected signals | OPEN |
| Q79 | Lab data handling (question 7 above) | research-modeler (2026-11-14) | Yes, before the snapshot | OPEN |
| Q80 | Tenant licences and log categories (question 8 above) | research-modeler (2026-11-14) | Yes, for the observability map | OPEN |
| Q81 | 90-day retention (question 9 above) | research-modeler (2026-11-14) | No | OPEN |
| Q82 | Guide-based model on lab cards (question 10 above) | research-modeler (2026-11-14) | No | OPEN |
| Q83 | Planted additions and safety (question 11 above) | research-modeler (2026-11-14) | No | OPEN |
| Q84 | Blind coder for lab cards (question 12 above; links to Q21) | research-modeler (2026-11-14) | No, not for the minimal version | OPEN |

### Added 2026-11-14 by independent-critic (Arm 1 coding rule; `docs/critique/2026-11-14-critique-arm1-coding-rule.md`)
| ID | Question | Raised by | Blocking? | Status |
|---|---|---|---|---|
| Q85 | Which written coding rule governs Arm 1? Option 1 is the stated rule (any explicit unknown is missing) with the "Access needed: Not stated" exception. Option 2 is the rule as practised (missing only for permission depth, credential leakage, target criticality and asset consequence). The answer decides whether 19 assumed-normal cells and 2 supported cells are errors or follow the rule | independent-critic (2026-11-14) | Yes, before the Report 5 protocol runs | OPEN |
| Q86 | S29's least-privilege gap is a partial range, but no card sentence marks anything unknown, and the cell was recoded after the label was known. Does it stay a partial range under the written rule? | independent-critic (2026-11-14) | Yes, for S29's gap status | OPEN |
| Q87 | S23's permission depth is coded assumed normal although the card states "high-privilege deployment secrets". Is assumed normal allowed where a stated fact sets a floor? The same question applies to target criticality on S19 and S21, where the card states either a floor or nothing | independent-critic (2026-11-14) | No (S19, S21 and S23 stay gap cards either way) | OPEN |

### Azure preparation (research-modeler, 2026-11-14; all OPEN; from `docs/research/azure-design-intent-register.md`)
Glossary: "register" = the researcher's design-intent record; "telemetry card" = inputs extracted from the lab snapshot;
"telemetry-only card" = the same with declared inputs (need, criticality, sensitivity) removed. If another agent has
used these numbers in the meantime, renumber this block and keep the text.

| ID | Question | Raised by | Blocking? | Status |
|---|---|---|---|---|
| Q88 | Scoring conventions with no written anchor. (a) Credential mechanism: accept the S01-S30 convention (managed identity 0, certificate or federated 25, secret 50) for lab extraction? (b) Permission depth: the spec gives only the 50 anchor; accept a class table (C0 0, C1 25, C2 50, C3 75, C4 100; sensitive or regulated read counts as 50) or keep raw classes unscored? **Recommendation: decide both before the rules are frozen; until then raw, not scored.** Part of the anchor gap (Q78) | research-modeler (2026-11-14) | Yes, for scoring telemetry cards | ANSWERED 2026-11-25 (Accepted: D1.1 from Report 5 table; D4.1 from Report 5 table as revised by SPEC_v3; DECISIONS.md) |
| Q89 | Unstated need on telemetry cards: the arm rule makes the least-privilege gap assumed normal in Arm 1, but lab telemetry cards never use assumed normal. **Recommendation: the need is a declared input, so the arm rule applies on telemetry-plus-declared cards (recorded as the only assumed-normal cell); missing in both arms on telemetry-only cards. Avoided entirely if every identity has a declared need** | research-modeler (2026-11-14) | Only if a need is left unstated | NOT ARISING 2026-11-24 (every lab identity has a declared need; DECISIONS.md, least-privilege gap ruling) |
| Q90 | Least-privilege cases the spec table does not cover: required C0 with granted C2 (two classes, not administrative), and required C3 with granted C4 without escalation capability. **Recommendation: treat both as "one class above or more" = 50, stated as a reading of the table, not a change** | research-modeler (2026-11-14) | Yes, if any lab identity falls in these cases | OPEN |
| Q91 | Blank register fields: under coding rule v2 an unmentioned fact is assumed normal. **Recommendation: every signal row is mandatory (value, "unknown" or "not designed"); "not designed" is coded assumed normal on the intent card and recorded as such** | research-modeler (2026-11-14) | Yes, before the register is committed | ANSWERED 2026-11-25 (option A: "not designed" = assumed normal on the intent card, listed; DECISIONS.md) |
| Q92 | Timestamps in `results/`: keep as offsets from the cut-off (plus the cut-off date) rather than absolute times? **Recommendation: yes** | research-modeler (2026-11-14) | No, but before the rules are frozen | ANSWERED 2026-11-25 (option A: offsets from the cut-off; DECISIONS.md) |
| Q93 | Definition of "the source was ingesting for the whole window": retention at least the window, earliest record of the table (any identity) within one day of the window start, latest within one day of the cut-off. **Recommendation: accept; record per table** | research-modeler (2026-11-14) | Yes, before the rules are frozen | ANSWERED 2026-11-25 (Accepted: coverage test per table; shorter coverage shortens the window, stated; DECISIONS.md) |

### Coding rule v2 and recode list (research-modeler, 2026-11-14; all OPEN; from `docs/research/arm-coding-rule-v2.md`)
Plain-language questions in priority order, each with a recommendation. The full ruling, card quote and
alternative for each are in sections 2.3 to 2.5 and 4 of the file. Nothing is applied until you sign off and the
critic has checked the list.

1. **Confirm the rule by its text, not its option number.** The decisions log says you chose "option 2". In the
   critic's question, option 2 was "keep the rule as practised". The rule you wrote out is the critic's option 1:
   one rule for every signal, with the "Access needed: Not stated" exception. **Recommendation: confirm the text,
   and let the log record the content, not the number.**
2. **S29: is "No evidence of ... broader privileges is supplied" an unknown or an observation?** Read as an unknown
   (the "No evidence of X is supplied" form), the card's permissions are open. The least-privilege range then has
   card wording behind it, and S29 stays a gap card. Read as an observation, the range has no wording behind it,
   and you must choose a point value (25 or 50). The earlier S29 recode was made after its label was known.
   **Recommendation: read it as an unknown, by the same form test used on every card, and keep the disclosure of
   the earlier recode.**
3. **S01 (the baseline card): does "supplies no ... broader inventory of identity permissions" open its
   permissions?** Yes under the form test, which makes S01 a gap card. The guide rubric has a frozen rule saying
   that such inventory remarks do not create an unknown, so the two instruments would then differ on S01 and S29.
   **Recommendation: apply the rule (open range), keep the guide rubric frozen, and report the difference between
   the instruments.**
4. **Owner on S06 and S08.** "No current owner is specified / identified": the proposal codes S06 as missing and
   S08 as a range from 50 (the absent ownership tag sets the floor). This follows your own label ruling that "no
   owner is specified" means "not supplied". The alternative reads it as the orphaned condition itself, and both
   cards become 50. **Recommendation: as proposed (missing; range from 50).**
5. **Two changes remove an unknown.** On S19 and S21, target criticality has no unknown wording: S19 becomes
   assumed normal, and S21 becomes a point value of 25 ("a production database"). Both cards stay gap cards for
   other reasons. **Recommendation: accept both, as literal applications, and name them in the paper.**
6. **Assumed normal versus supported zero (value 0 either way).** Five cells change code only:
   - S01 boundary and trust become assumed normal (the card says nothing about them);
   - S25 boundary becomes assumed normal ("No ... boundary is described" is the observation form);
   - S24 boundary and trust become supported zero (the card says "no role assignments, trust relationships or
     network routes into production (verified)").
   These change which cells the stress tests perturb, not any value. Separately, many cards that describe normal
   operation are coded assumed normal, not supported zero. The rule does not cover that case. **Recommendation:
   accept the five as a block; leave the normal-operation cells as coded; disclose; include both in the blind
   second coding.**
7. **Missing activity records.** Access logs (S08, S21), transaction logs (S30), key access history (S03) and
   assumption events (S19) are "not supplied". The proposal does not code them, because on these cards they would
   show misuse or use by others, which is out of scope. Your earlier label ruling listed "access log" as not
   supplied, so the two instruments disagree. Coding them would make S03 a gap card. **Recommendation: do not code
   them (scope ruling); state the difference from the label rule.**
8. **S03 "No evidence of external publication".** The proposal treats publication as an event (no change). The
   alternative treats it as an exposure condition (a range from 50), which would make S03 a gap card.
   **Recommendation: no change.**
9. **S23 permission depth floor.** "access to high-privilege deployment secrets" contradicts assumed normal. The
   proposal codes a range from 50 (deployment = modify); the alternative is a range from 75 ("high-privilege" =
   administrative). **Recommendation: from 50, the lowest level the words certainly meet.**
10. **S13 least-privilege gap.** The grant's scope is "not specified" while the need is stated, so the proposal
    opens the gap to a range from 25. The alternative keeps 25. **Recommendation: range from 25 (same form as
    S29).**
11. **Smaller wording calls, as a block.** Each has no effect on gap status:
    - S17 "credential configuration" also opens credential validity;
    - S22 keeps its one-hour token validity, while its own mechanism becomes missing;
    - S28 "exact volume" does not open asset consequence;
    - S04 "external exposure" is credential leakage, not network exposure;
    - S04 renewal is missing, not a range;
    - S26's network route changes no signal.
    **Recommendation: accept the block as proposed.**
12. **Guide-based correction.** On S04 the guide's own rubric requires a floor mark on exposure ("external exposure
    ... not specified"), so 7 becomes 7p. The first pass missed it. **Recommendation: apply it as a recorded coding
    fix, with before and after reported.**
13. **Report 5 table on all 30 cards.** The protocol amendment reports every cell for all, complete and gap cards,
    re-runs all rows on the recoded inputs, and marks every count "to be recomputed". The guide-based column uses
    all 30 cards (coded units only), split like the signal models. **Recommendation: accept.**
14. **Order of work.** **Recommendation:**
    - first, you rule on questions 1 to 11;
    - then the critic checks the list against the cards;
    - then the implementer writes the new data file (old file kept and hashed) and re-runs;
    - a blind second coder for provenance is still requested, and its result is reported whenever it arrives.

Glossary: question 1 = Q94, 2 = Q95, 3 = Q96, 4 = Q97, 5 = Q98, 6 = Q99, 7 = Q100, 8 = Q101, 9 = Q102, 10 = Q103,
11 = Q104, 12 = Q105, 13 = Q106, 14 = Q107. Edge cases in the file: E1 = Q95, E2 = Q96, E3 = Q97, E6 = Q98, E15 =
Q99, E9 = Q100, E10 = Q101, E4 = Q102, E5 = Q103, E7, E8, E11-E14 = Q104. Proposals: P-067 (rule and list), P-068
(guide correction), P-069 (R5P amendment); R5P amendment = section 1a of `docs/research/report5-protocol-all-models.md`. Related: Q85-Q87
(critic), P-065, P-066.

| ID | Question | Raised by | Blocking? | Status |
|---|---|---|---|---|
| Q94 | Confirm rule v2 by its text (option-number mismatch) (question 1 above) | research-modeler (2026-11-14) | Yes, before the recode | ANSWERED 2026-11-14 (main-session clarification: the rule text is what the researcher chose) |
| Q95 | S29 permissions sentence: unknown or observation (question 2) | research-modeler (2026-11-14) | Yes, for S29 | ANSWERED 2026-11-14 (R from 25), then REVERSED by the Q109 ruling (S:25) |
| Q96 | S01 inventory sentence; guide rubric C5 conflict (question 3) | research-modeler (2026-11-14) | Yes, for S01 | ANSWERED 2026-11-14 (S01 D4.1 stays S:25) |
| Q97 | S06 and S08 owner coding (question 4) | research-modeler (2026-11-14) | Yes, for S06 | ANSWERED 2026-11-14 (S06, S08 D2.2 both S:50) |
| Q98 | S19 and S21 criticality: remove unknowns (question 5) | research-modeler (2026-11-14) | Yes | ANSWERED 2026-11-14 (S19 D6.1 M to A; S21 D6.1 R to S:25) |
| Q99 | Assumed normal vs supported zero block; normal-operation cells (question 6) | research-modeler (2026-11-14) | Yes, for tested-row counts | ANSWERED 2026-11-14 (block accepted; normal-operation cells left as coded, disclosed) |
| Q100 | Missing activity records not coded (question 7) | research-modeler (2026-11-14) | Yes, for S03 | ANSWERED 2026-11-14 (activity records not coded) |
| Q101 | S03 external publication (question 8) | research-modeler (2026-11-14) | Yes, for S03 | ANSWERED 2026-11-14 (S03 D5.2 no change) |
| Q102 | S23 permission floor 50 or 75 (question 9) | research-modeler (2026-11-14) | No | ANSWERED 2026-11-14 (S23 D4.1 R [50, 100]) |
| Q103 | S13 least-privilege range (question 10) | research-modeler (2026-11-14) | No | ANSWERED 2026-11-14 (S13 D4.3 R [25, 100]) |
| Q104 | Smaller wording calls as a block (question 11) | research-modeler (2026-11-14) | No | ANSWERED 2026-11-14 (as proposed; S28, S26 given written tests by the Q110-Q112 ruling) |
| Q105 | Guide-based S04 exposure 7 to 7p (question 12) | research-modeler (2026-11-14) | No | ANSWERED 2026-11-14 (S04 7 to 7p as a recorded coding fix) |
| Q106 | Report 5 protocol amendment, all 30 cards on recoded inputs (question 13) | research-modeler (2026-11-14) | Yes, before that table runs | ANSWERED 2026-11-14 (all 30 cards on recoded inputs) |
| Q107 | Order of work: ruling, critic check, recode, re-run; second coder (question 14) | research-modeler (2026-11-14) | No | ANSWERED 2026-11-14 (order accepted; blind second coder still requested) |
| Q108 | S16 asset consequence (D6.2) returns to its original S:25 once the inventory test removes the proposed M. No S16 sentence states asset or data content (BC states only "root subscription, which hosts Tier-1 shared services", already scored as criticality 75). Keep S:25 as originally coded, or recode to A (0) under the supported-value test? Effect: none on gap status (S16 is a gap card through D1.1 and D1.2); A would lower S16's D6.2 value from 25 to 0. The critic named S16 against S20 as an inconsistent pair; under the final list S16 is S:25 and S20 is A. See `docs/research/arm-coding-rule-v2.md` section 2.2a | research-modeler (2026-11-14, later) | No (before the critic's check, ideally) | ANSWERED 2026-11-14 (S16 and S20 D6.2 both A) |
| Q109 | S01 and S29: both Evidence-limits sentences concern permissions beyond the value AG states ("supplies no ... broader inventory of identity permissions"; "No evidence of ... broader privileges is supplied"), yet S01 D4.1 stays S:25 and S29 D4.1 becomes R [25, 100]. Only the word "inventory" separates them, and the AI evidence-label coder read them the other way (S01 PARTIAL, S29 FULL). Keep the word test and disclose it as lexical, or code both the same way (both R: Arm 1 complete cards 5; both S, with S29 D4.3 also S: Arm 1 complete cards 7). See `docs/critique/2026-11-14-critique-coding-rule-v2-final.md` item 1 | independent-critic (2026-11-14) | Yes, before the recode | ANSWERED 2026-11-14 (option 3: S01 and S29 D4.1 S:25; S29 D4.3 S:25) |
| Q110 | S02, S08 and S15 asset consequence (D6.2) are M, but their only unknown wording ("resources reachable ... not specified"; "resources covered ... not itemized"; "no asset-criticality details provided") maps to D6.1 alone under test T3, the same logic used for S19 D6.1 (M to A). Extend T3 so these phrases open D6.1 and D6.2 (keep M), or add the 3 cells as M to A? No gap-status change; v3 high vector unchanged (D6.1 is M). Critique item 3 | independent-critic (2026-11-14) | Yes, before the recode | ANSWERED 2026-11-14 (one-principle ruling: S02, S08, S15 D6.2 M to A) |
| Q111 | Two "no change" rulings in the question 11 block have no written test. S28 "exact volume of accessible PAN records" is a condition under T1c, with a stated floor of 75 (T5 gives R [75, 100]). S26 "network route ... not fully described" / "Network reachability ... remain to be verified" is a T1 form about an exposure path that T3 maps to no signal. Write the test that gives "no change", or recode. Critique item 4 | independent-critic (2026-11-14) | Yes, before the recode | ANSWERED 2026-11-14 (one-principle ruling: S28 D6.2 and S26 unchanged; tests T4a, T4b in arm-coding-rule-v2.md) |
| Q112 | Apply the Q108 test ("S needs wording stating asset or data content") to S18 D6.2 S:25 (BC states only "production enterprise authentication control plane", scored as criticality 100) and S17 D6.2 S:50? No gap-status change. Critique item 9 | independent-critic (2026-11-14) | No | ANSWERED 2026-11-14 (one-principle ruling: S17, S18 D6.2 unchanged) |
| Q113 | S23 permission depth (D4.1) is R [50, 100], but no S23 phrase marks permissions unknown (the only unknown, "target environment and data classes are not further detailed", names D6.1/D6.2), and rule (2) creates R only after an explicit unknown. The same "lowest level the stated words certainly meet" principle gives S29 D4.3 a point value (S:25). Either confirm R and add a sentence to rule (2)/T6 ("a stated privilege class without the actions leaves the value open"), or recode S23 D4.1 to S:50 (R 4, S 100, evidenced 112 per arm; no gap-status change). Critique 2026-11-14 apply-ready, item 1 | independent-critic (2026-11-14) | Yes, for the step-5 counts if recoded | ANSWERED 2026-11-14 (S23 D4.1 recoded to S:50, replacing R [50, 100]; R 4, S 100, evidenced 112 per arm; no gap-status change) |

### Anchor text (2026-11-14; revised the same day after reading Report 5)
Raised by research-modeler from `docs/research/anchor-text-proposal.md` (proposal P-070, in the handoff note; not in
`DECISIONS.md`). Revised after reading the researcher's own Report 5 (Appendix A8 score tables): Report 5 plus the
SPEC_v3 revisions now govern, covering 84 of 85 level cells; only gap text is new (file section 3). **Priority order:
Q114, Q115, Q116, Q120, Q118, Q119, Q121, Q122, Q123, Q124; Q117 is proposed for closure.** Gap text would be adopted
after results: a disclosed change, not tuned to agreement. No recode is proposed; conflicts are in section 5 of the
file. Links: Q3, Q14, Q35, Q77, Q78, Q88, Q90, Q98, Q112.

| ID | Question | Raised by | Blocking? | Status |
|---|---|---|---|---|
| Q114 | Use the Report 5 score tables (Appendix A8), with the SPEC_v3 revisions (permission depth at 50, asset consequence at 75, the least-privilege table, the merge rules, the scope statement), as the governing anchors for checking codes, the second-coder pack and the lab rules? Also: Report 5 says each signal has a "scoring-rules table" (exclusions, evidence rules, guardrails), but the docx has none. Do they exist? **Recommendation: yes, adopt; supply the scoring-rules tables if they exist; until then the score tables alone govern. Q14 and Q35 can then close (Report 5 gives credential leakage at every level), and Q78 and Q88 mostly** | research-modeler (2026-11-14; reworded) | Yes, for scoring telemetry cards and for the second-coder pack | OPEN |
| Q115 | Permission depth for infrastructure or access administration over a target whose tier is not shown critical. Report 5's 75 needs "a critical environment tier"; the spec's capability classes put all such administration in one class. Coded now: S08 (Contributor) 50, S14 (administrative delete) 75, S20 (cluster-admin) 75. Option (a), class reading: 75 at any tier below the root (S08 conflicts). Option (b), tier reading: 50 below a critical tier (S14 and S20 conflict). **Recommendation: (a), because the tier belongs to the target (criticality signal), not to the identity; report the conflict; any recode is a separate decision with before and after outputs. S14's impact cannot change** | research-modeler (2026-11-14; reworded, replaces the earlier Option A/B question) | Yes, for permission-depth scoring on the lab | OPEN |
| Q116 | Permission depth at 100: Report 5 gives 100 to "Unconstrained tenant-wide or organization-root administrative authority capable of changing global identity/role definitions". S17 (tenant-wide directory and role-management write permissions) meets it on a plain reading; S18 (Domain Admin in the forest root) may meet "equivalent root control-plane settings". Both are coded 75, as Report 5 also coded them. **Recommendation: report S17 as a plain-reading conflict and S18 as possible; no recode. Their v3 impact cannot change (criticality is at the top); other models not computed** | research-modeler (2026-11-14; reworded, replaces the S08 question, now in Q115) | No | OPEN |
| Q117 | Workload association split (S10 at 50, S06 and S08 at 100). **Proposed for closure:** Report 5 already requires the identity to be "enabled" at 75 and 100, so S10 ("remains present") at 50 follows the researcher's own text and was not written from S10. Keep S10 as a named cell for the blind second coder | research-modeler (2026-11-14) | No | PROPOSED FOR CLOSURE (researcher confirms) |
| Q118 | Lowest-certain readings for unstated detail, each against the Report 5 text: (a) S07, S26 credential mechanism: a static credential of unstated type is at least 25, not assumed normal; (c) S13 permission depth: Key Vault lookups returning connection strings meet "read access to sensitive ... cleartext", floor 50; (d) S24 credential validity: "short-lived" does not state "one hour or less", so 25 rather than supported zero; (e) S20 sharing: a daemonset's pods sharing one service account may meet the replica anchor at 25. Item (b), S04 "hardcoded", is withdrawn: Report 5's 50 needs a broad-audience location, so missing stands. **Recommendation: rule each as a coding-rule question; report either way; note that Report 5 itself used the lower value in every case** | research-modeler (2026-11-14; reworded) | No (report only) | OPEN |
| Q119 | S18: is one card sentence ("pull-request code from lower-trust developer environments ... hybrid runner route ... privileged environment") two conditions, boundary crossing at 75 and credential leakage at 75, or one fact scored twice? Report 5 scored only boundary crossing for S18; S23 scores only leakage. The S21 part of the earlier question is answered by Report 5 ("Treat the unauthenticated public endpoint and the public credential disclosure as separate facts"). **Recommendation: two conditions, by the same reasoning Report 5 gave for S21; disclose the Report 5 difference** | research-modeler (2026-11-14; reworded) | No | OPEN |
| Q120 | Behaviour anchors and the scope statement. Report 5's volume at 100 ("independently verified successful extraction"), sequence at 100 ("Forensic evidence confirms unauthorized ..."), agent tool use at 100 ("Confirmed ... abuse") and agent tool use at 50 ("prompt injection ... changed agent behavior") require confirmed misuse or an attack. Are these clauses outside the model under the scope statement? **Recommendation: yes; use the same conditions without the confirmation or attack clause (file gap G5); S12 stays at 50 on its tool behaviour. Keep network location at 75 (threat intelligence) and 100 (impossible travel) as anomaly conditions (Report 5: "not standalone proof of compromise"). My earlier exclusion of threat-intelligence sign-ins is withdrawn** | research-modeler (2026-11-14; reworded) | No | OPEN |
| Q121 | Numeric bands for the lab extraction rules. Report 5 already gives them: credential validity (1 hour, 90 days, 12 months), certificates (24 hours, 30 days, about 1 year), dormancy (1-29, 30-89, 90-364, 365+ days), volume (2 and 3 standard deviations, 10x under 15 minutes, 5x over 4 hours, 15x within 1 minute). **Recommendation: use the Report 5 numbers as written, frozen before the snapshot; my earlier numbers (12/24 months, 30/45/90/365 days, 3x, 92-day review) are withdrawn** | research-modeler (2026-11-14; reworded) | Yes, before the lab extraction rules are frozen | OPEN |
| Q122 | Merged credential validity (old validity plus certificate lifecycle) has two level conflicts: at 0, tokens need "one hour or less" but certificates "below 24 hours", so under "the higher of the two" the certificate band can never decide; at 100, the certificate text includes "loss of tenant/service connectivity", a consequence. **Recommendation: score certificates on the certificate text only and other credentials on the validity text; read the 100 clause as "cannot be reissued or renewed" and score connectivity loss under consequence. No S01-S30 cell is affected** | research-modeler (2026-11-14) | No (lab certificates only) | OPEN |
| Q123 | Credential mechanism at 100 has no anchor; Report 5 says none may be assigned until an intrinsic-mechanism-only criterion is approved. Proposed: "no effective authentication mechanism: anonymous access, or trust based only on network location" (the default-credential clause is dropped as a disclosure fact). Structural fact: a missing credential mechanism still ranges to 100 (12 cards), a value no anchor describes. **Recommendation: approve the text for the lab and the second coder; leave the missing range unchanged and state the fact in the paper** | research-modeler (2026-11-14) | No | OPEN |
| Q124 | The remaining gap texts as one block (file section 3): failed automated renewal while still valid = 50 (S09's existing floor); human use of a machine identity = 75 (sharing signal); private runtime without attestation evidence = 0 on the lab, attestation recorded as evidence; data that is not regulated is scored on the operational consequence anchors and does not reach 75 on its own. **Recommendation: adopt as a block, disclosed as written after results.** The permission-depth gap is decided by Q115, the least-privilege cases by Q90 | research-modeler (2026-11-14) | Yes, for lab scoring of those cases | OPEN |

Note 2026-11-14 (research-modeler): Report 5 Appendix E says the Report 4 criticality values "30, 60, 80, and 95 ... are
not substituted into the current 0/25/50/75/100 D6.1 rubric". The Q77 recommendation (nearest step) does that
substitution, so it is revised: declare each lab target's tier and dependency facts in the register, and score
criticality from the Report 5 tier anchors; report the 0-100 numbers as historical annotations only. Q77 stays open.

### Added 2026-11-14 by independent-critic (coding-rule v2 re-run; `docs/critique/2026-11-14-critique-coding-rule-v2-rerun.md`)
| ID | Question | Raised by | Blocking? | Status |
|---|---|---|---|---|
| Q125 | Worst-case degraded rows on S04 (3 per arm) have status T under Report 5 amendment item 5. On the v2 inputs, however, every one stays Critical, and worst-case degraded equals the +25 wrong-value row on all 224 evidenced-cell rows. Should the table report them as T ("0/3") or as degenerate, with a footnote? | independent-critic (2026-11-14) | No (reporting) | OPEN |
| Q126 | For the before/after disclosure of expert agreement, the recode was ruled after expert ratings were seen. Should all three outcomes be reported (lowest end, upper end, decision)? v3's upper end rose from 0.65 to 0.80 and its decision QWK from 0.85 to 0.89 (Arm 2), while the lowest end is unchanged. | independent-critic (2026-11-14) | Yes, for the disclosure text | OPEN |

### Added 2026-11-15 by independent-critic (presentation review; `docs/critique/2026-11-15-critique-presentation.md`)
| ID | Question | Raised by | Blocking? | Status |
|---|---|---|---|---|
| Q127 | The rating tool displayed S05 and S21 damage as "?" although `review_drafts.json` has 1 ("at least Limited"). Both experts kept every displayed value on these cards, and the tool derived a lowest level of Moderate where v3 gives High. Was dropping the "at least" floor intended? If not, should S05 and S21 be reported as tool-display differences (not expert disagreements) in the paper and deck? | independent-critic (2026-11-15) | Yes, for the per-card expert text | OPEN |
| Q128 | Is the analysis plan to be described as "pre-registered" anywhere? `analysis-plan.md` line 3 says it is a draft, not committed or pre-registered, and the expert data were collected before any freeze. The deck's question and measures slides say "pre-registered". | independent-critic (2026-11-15) | Yes, for the deck and the methods text | OPEN |

## Azure lab: implementation of the Accepted extraction rules (java-implementer, 2026-11-25)
| ID | Question | Raised by | Needed by | Status |
|---|---|---|---|---|
| Q129 | **Blocks the intent-card run.** Which target sets NHI10's D6.1 and D6.2? The register lists APP02 (Tier 2 = 50; consequence 50) and the controlled APP06 test table (Tier 1 = 75; regulated = 75) and names no primary target (F3). The rulings of 2026-11-25 set values per target, not per identity. The intent-card file holds both NHI10 cells as OPEN, and the model runner refuses to run while any cell is OPEN. | java-implementer (2026-11-25) | Researcher, before the intent-card run | ANSWERED 2026-11-25: option A, highest of its targets; NHI10 D6.1 = 75, D6.2 = 75 (DECISIONS.md). Accepted |
| Q130 | NHI01's long-lived secret has no score yet. Derived from Report 5 A8 D1.2: 50 (lifetime over 90 days or may be permanent; the 75 and 100 bands need an overdue boundary or a verified absence of rotation, which the register does not declare, and a lab secret cannot be set to never expire in the portal). The rotation clause of the 50 band is not declared either. Alternatives: a range 50-100 (floor set, ceiling open, as for S09), 75, or 100. | java-implementer (2026-11-25) | Researcher to confirm or replace | ANSWERED 2026-11-25: option A, D1.2 = 50 from the credential dates (DECISIONS.md). Accepted |
| Q131 | SQL in-database roles are not in the export (the export reads ARM and Graph only), and NHI10 has no ARM role by design. The parser therefore sees no grant for NHI01, NHI02 and NHI10, and cannot reproduce D4.1 = 50 for them from observed grants: the cell is a range with an unscored floor. The role table was aligned for the roles the export can see (Secrets Officer, Blob Data Reader). Options: (a) add a read-only metadata query to the export script (not my file); (b) use the declared grant as a stand-in, labelled declared-not-observed, removed in the telemetry-only view; (c) accept the unscored floor. | java-implementer (2026-11-25) | Researcher, before the export | ANSWERED 2026-11-25: option C, declared grant as a labelled stand-in; gap reported as a lab finding (DECISIONS.md). Accepted |
| Q132 | Ownership and activity scores on the intent cards are derived, not ruled: has an owner = 0 (A8 D2.2 0 needs full attribution, which the register does not state); no owner = 50 (the value the researcher ruled for S06 and S08; A8 50 = missing context); Active = D2.3 0. Provenance S0 for stated zeros. Numerically equal to "assumed normal" for every model, so only the labels are open. D2.1 (attachment, laptop use) is coded "not designed" although the register records attachments, because no D2.1 condition was built. | java-implementer (2026-11-25) | Researcher to check | ANSWERED 2026-11-25: option A, both zeros coded assumed normal (DECISIONS.md). Accepted |
| Q133 | Two readings in the window rule. (a) A table whose retention is shorter than the window is treated like a table that began late: its window is T minus retention, stated on the card (register E0.1 says W is the retention if shorter). The ruling names only "not collecting for the whole window". (b) For D2.3, "abnormal for the expected cadence" is implemented as a declared input `expected_cadence = regular` (NHI07's ruling); an identity with activity in the window and no numeric cadence is left unscored. A full-window "no use" stays an unscored floor, as before the ruling. | java-implementer (2026-11-25) | Researcher / critic to check | ANSWERED 2026-11-25: option A, both readings accepted as implemented (DECISIONS.md). Accepted |

## Azure export-and-parse build (2026-11-14, logged by main session from the implementer's handoff)
Readings the implementer made where the texts are silent or conflict; each needs a researcher ruling before the lab rules are frozen.
- Federated credential mechanism score: protocol says 25; Report 5's 0 anchor may fit. Left unscored.
- Window vs retention: protocol says "30 days, or table retention if shorter"; P-064 and the coverage test say a shorter source is missing. Implemented the stricter reading (missing).
- Snapshot-delay replay value: 20 minutes dropped (draft).
- Role-to-capability-class tables: drafts.
- Credential-change audit activity names and the interactive user-agent list: empty or unconfirmed in the draft rules.
- Whether the identity type stays in the telemetry-only view (implemented: stays).
