# Project state

_Last updated: 2026-11-08 (seeded from the research design sessions). Each agent updates only
its own sections._

> **2026-11-28:** Model, Implementation and Latest critique sections refreshed by the main session from the 2026-11-27 and 2026-11-28 handoffs (entries marked "recorded by the main session"). Last commit `4a11834`. Current state and open queue: `handoffs/2026-11-28-main-session-summary-2.md`.
>
> **2026-11-27 (late):** lab re-run on lab-rules-1.1 committed as `9018255`; paper updated (floor check, critic fixes, q130 lab numbers).

## Research (owner: research-modeler)
- **Question:** how does imperfect evidence (missing, degraded, incorrect) change NHI risk
  prioritization, and which evidence is decision-critical?
- **Claimed contribution:** a repeatable method: structured ground-truth scenarios → a
  transparent ordinal model that reproduces them → evidence perturbation that identifies
  the signals decisions depend on.
- **Reference standard:** no observable ground truth exists. Planned: blinded expert
  consensus (IAM and security practitioners) plus six public NHI incidents as known
  positives (Microsoft 2024, Cloudflare 2024, Okta 2023, Internet Archive 2024,
  GitHub advisory GHSA-mrrh-fwg8-r2c3 2025, Uber 2022).
- **Status:** expert review not yet run. Analysis plan not yet committed (P-007 proposes its contents).
- **Update 2026-11-11:** critique v3 reviewed (file at `docs/research-notes/critique-v3.md`); P-006 to P-014 proposed. No model behaviour changed. Spec wording fix on R11 pending (P-009).

- **Update 2026-11-11 (analysis plan):** drafted `docs/research/analysis-plan.md` (P-016, P-017) and `docs/research/baselines.md` (P-015). Both proposed, not accepted; plan not committed or frozen. Needs researcher inputs Q10 before freezing.
- **Update 2026-11-11 (unknown-signal ceilings):** re-verified that one Missing likelihood signal sets the upper bound's likelihood to Very high (12 of 13 signals; D4.3 reaches only High). Wrote `docs/research/unknown-signal-ceilings.md`: a single-signal significance table (OWASP NHI Top 10 2025 ratings; NHI Mgmt Group guide as PRAC), four options, and a recommendation. Proposed P-018 (ceiling arm, priority only). Descriptive finding: S01-S30 upper-bound saturation comes from impact unknowns and R11, not likelihood unknowns (Q12).
- **Update 2026-11-11 (three-model study):** P-018 recorded as Rejected (researcher, 2026-11-11). On the researcher's new direction, the study becomes three models on identical inputs and the same decision policy:
  - the NHIMG-based model (`docs/research/nhimg-model.md`, P-020);
  - the weighted-average model, which is B2 as already defined (P-019);
  - v3.

  Added analysis-plan amendment A1 (section 11, P-021 to P-023):
  - a common perturbation protocol on all 30 scenarios;
  - pre-declared generic-pattern rules;
  - expert data used for validation only, including a reduced-card perturbation test (H10);
  - "triangulated" vs "fragile" decision reporting.

  NHIMG publishes no 10 scored scenarios (Q15). A draft OWASP mapping of S01-S30 shows that NHI3, NHI4 and NHI10 have no primary scenario. Nothing is frozen yet; the NHIMG source copy is not yet archived (Q16).
- **Update 2026-11-11 (NHIMG card coding; researcher decisions P-024 to P-028 recorded, awaiting sign-off):**
  - nhimg.org material is not used for validation; S01-S30 are used for perturbation; experts judge.
  - The NHIMG card-coding rubric is written and frozen (SHA-256 `1b22fd17...bb6c`). Impact is scored
    from three parts: privilege, resource criticality and data sensitivity.
  - All 30 cards have first-pass codes from an AI agent (`docs/research/nhimg-card-scores.md`). This
    pass is provisional; independent re-coding is required (Q21).
  - Unknowns in the first pass: exposure 14, age 22, ownership 27, usage 2. Impact: 13 single values,
    9 ranges, 8 fully open.
  - Breach coverage (`docs/research/nhimg-breach-coverage.md`): 6 of 10 NHIMG risks covered, 3 partly,
    NHI10 not covered. Gap-card options are in P-031.
  - Perturbation equivalents for the NHIMG model are in analysis plan 11.2a (P-030).
  - The guide pages were verified verbatim from raw copies (Q22 on archiving them).
  - No NHIMG levels have been computed and no comparison with labels has been made.

- **Update 2026-11-11 (analysis plan amended; gap cards; freeze list):** researcher decisions R-1 to R-6,
  P-030 as amended and P-031 as amended are reflected in `docs/research/analysis-plan.md` (change log in
  its section 14). Experts rate cold, with no draft-shown arm. The dimension (v3) or factor (NHIMG-based)
  is the cross-model unit. The unknown-rule swap is declared as an appendix-only sensitivity run. The
  breach-analogue tag is hidden from experts and used for separate agreement reporting (22 tagged, 8
  untagged, draft rule). Four test-only gap cards G01-G04 are in `docs/research/gap-cards.md`, each
  checked against a primary page read on 2026-11-11. G04 is a human account (partial fit). Two leads were
  dropped (a DOJ release my tools could not read; LastPass, where the key detail was not in the primary
  text I could read). The decisions needed to freeze the plan are P-032 to P-043 (all Proposed), plus
  the older P-004 and P-009. No model was run; no output exists for the gap cards.
- **Update 2026-11-11 (researcher response applied to the plan):** `analysis-plan.md` and `gap-cards.md`
  now reflect the researcher's responses recorded in `DECISIONS.md` (change logs: plan section 14,
  gap cards section 6). Summary:
  - pilot only, with the held-out route open;
  - pilot coders are the AI first pass plus the researcher, with a 0.60 weighted-kappa cut-off applied
    once expert scores are in;
  - 3 experts per scenario; employer-affiliated raters from different teams, shared employer stated as
    a limitation;
  - deferred items (margin, reliability threshold, pattern size) are labelled "to be set before expert
    ratings are seen; otherwise exploratory";
  - the paired reduced-card test is replaced by the across-card full/partial-evidence comparison, with
    the limited wording;
  - mechanical tag rule primary; dimension definitions and unknown-rule swap as accepted;
  - G04 dropped, so "machine credentials surviving offboarding" is uncovered; sanity check counts
    out of 3.
  - **Still blocking contact with raters:** the rating tool and the ethics sign-off (Q4).
  - **Pre-tag tasks:** the S29 rerun has been done by the java-implementer but is not committed. The
    critic has filed the S29 correction (Q30). Plan 5.1 cites the rerun output: agreement with
    Report 5 labels rose from 20 to 21/30 (Arm 1) through a coding choice, not tuning.
  - New questions Q31-Q33 must be settled before ratings are seen.
- **Update 2026-11-11 (unknown-rule swap spec; open questions tidied):** wrote the spec proposal
  `docs/research/unknown-rule-swap-spec.md` (P-044, Proposed). `OPEN_QUESTIONS.md` now has a status
  column; the original text is kept.
  - Closed: Q7, Q19, Q22, Q23, Q24, Q25 (rule), Q26, Q28, Q31, Q32, Q33, Q34.
  - Partly closed: Q8, Q10, Q18, Q27, Q29, Q30.
  - Still open: the rest, including Q4 (rating tool and ethics, blocking).
  - New: Q36 (checks on the two sealed expert responses) and Q37 (swap-spec rulings A1-A3).
  - No outputs computed; no status changed.
- **Update 2026-11-13 (NHIMG "baseline floor" passage checked):** a passage quoted to the researcher
  as from the NHIMG scoring guide (a Medium floor for unknown privilege/impact) is **not on the page**.
  Checked against the archived copy (SHA-256 matches the README) and a live re-fetch (article text
  identical). The guide's only floor is "Score unknown as at least Medium likelihood", so the current
  model (likelihood-only floor, unknown impact as an open range) still matches the source. No decision
  was proposed, and no model, spec, data or output was changed or opened.
- **Update 2026-11-13 (late; coverage completion across six models):** wrote
  `docs/research/coverage-completion-proposal.md` (P-051 to P-057, all Proposed; Q54 to Q59). It sets out
  one stress-test programme for v3, NHIMG-based, weighted-average, v2, B1 and B3. It covers:
  - baseline against the expert file;
  - F1 to F4 and F2-fleet;
  - the swap;
  - a generalised MSE with a normalised "essential / appears" metric.

  It also includes a status column that keeps structural no-ops out of any robustness claim, and a
  recommendation to keep the v3-only deep runs as verification targets only. The whole programme is
  declared as added **after first results were seen**. It is exploratory where it uses a deferred number,
  and nothing in it is tuned. No model was run; no Java, data or output was changed.
- **Update 2026-11-13 (late; plan amendment registered):** appended "Amendment, 13 November 2026, made
  after first results were seen" to `docs/research/analysis-plan.md`. Earlier plan text is byte-identical.
  It registers the researcher's responses to the coverage-completion proposals:
  - v2 contract and crosswalk X1 (X2 sensitivity); policy D-a primary, D-c secondary;
  - the full protocol for B1, B3 and v2 with T/NO/NA/DG statuses, T rows only in rates, and existing
    no-op rows relabelled (before/after rates required in the paper and deck);
  - v2 added to the generic-pattern set (researcher override), with the three-model classification
    reported beside the four-model one;
  - generalised MSE and its descriptive comparison measure; the NHIMG flag rule (premise removed, flag
    unknown), with before/after NHIMG rates;
  - v3 deep runs kept as verification, with their findings reported.

  Exploratory: anything using the three deferred numbers and anything compared with the anchored expert
  file. The proposal header records the responses; all statuses are still Proposed. New Q60 (how
  "partial" is defined with four models). No model was run; no Java, data or output was changed.
- **Update 2026-11-14 (Report 5 protocol on all six models; exploratory):** recorded the researcher's choice
  ("go with recommendation B") in `DECISIONS.md`. It reverses the earlier v3-only decision; formal status is
  pending. The choice was made after cross-model outputs existed and after summaries were shown to the
  researcher, and the researcher has been unblinded since 2026-11-13, so all results are exploratory. The
  protocol sits beside the common protocol; both are reported.
  - Wrote the adaptation spec (P-062). The intended file is `docs/research/report5-protocol-all-models.md`,
    but the write was blocked for this agent, so the text is in the handoff report to the main session.
  - Recommended: the complete-evidence cards as a shared set (Arm 1 14, Arm 2 9; equal to the intersection of
    the resolved sets of v3, weighted average, v2 and privilege only); Arm 1 primary; both outcomes reported
    (category-sensitive and decision changed, with direction); guide-based on its own 3 resolved cards.
  - Open questions Q65-Q72 (Q65-Q67 block the implementer).
  - No model was run, and no summary for this protocol was computed. Only input counts and saved baseline
    card lists were used. No Java, data or output was changed.
- **Update 2026-11-14 (Azure lab protocol, Proposed P-063 and P-064; questions Q73-Q84):** proposed how the
  researcher's personal Azure lab (10 identities, 8 applications, logs in one workspace) enters the study.
  - Claims: an observability map of the 17 signals per identity type, verification of the evidence pipeline
    against conditions true by construction, and model behaviour under real, correlated missingness. **No ground
    truth for risk; no validation; not held out.**
  - Minimal version: existing identities, one snapshot, free-tier logs, five signal models, degradation by
    replay only. Order: independence check, design-intent register, predictions, frozen rules, snapshot.
  - Lab cards are a separate test-only set, never pooled with S01-S30 or the gap cards.
  - Microsoft documentation for each telemetry source was read 2026-11-14 and logged; licence points that could
    not be confirmed are marked UNCONFIRMED (for example, whether exporting Entra logs needs a paid edition).
  - Fact used: S01-S30 inputs are 71% assumed normal in Arm 1 (362/510) and 68% in Arm 2 (345/510).
  - The intended file `docs/research/azure-lab-protocol.md` was not created (new research files were blocked
    before); the full text is in the report to the main session. Nothing was extracted; no agent connected to
    Azure; no Java, data or output changed.
- **Update 2026-11-14 (assumptions register for the paper; compilation only):** filled
  `docs/research/assumptions-register.md`. It lists every rule, prerequisite and assumption by data and coding,
  by model (six), shared decision policy, by experiment run (twelve), expert reference, disclosures and open
  items, each with status (Accepted / Yes, pending / Proposed / Open / Fact), date and source. Section 8 lists 17
  rules stated inconsistently between documents (largest: the stated Arm 1 rule vs the data as coded; the
  Report 5 card set after the all-30 ruling; pattern-table bootstrap 2000 vs 10,000). No rule proposed or
  changed, no status marked, no model run, no output read. (The Report 5 and Azure files noted above as "not
  created" now exist, saved by the main session.)

- **Update 2026-11-14 (Azure preparation, no Azure connection):** filled `docs/research/azure-design-intent-register.md`:
  register template (NHI01-NHI10, worked example with placeholders, NHI06 role-mismatch and NHI09 credential fields),
  extraction rules per signal with sources, anchors where SPEC_v3 has them and "raw, not scored" elsewhere,
  pseudonymisation and pre-snapshot checklist, researcher inputs in order. Questions Q88-Q93 added. No decision
  proposed or marked; no model, data or Java changed.
- **Update 2026-11-14 (coding rule v2 and recode list; Proposed P-067 to P-069):** filled
  `docs/research/arm-coding-rule-v2.md`:
  - the rule text for the paper and eight decision tests a second coder can apply;
  - a census of all 510 cells per arm: 36 cells change, identically in both arms (list with quotes);
  - fifteen edge cases, each with a ruling and an alternative;
  - the effect on the guide-based codes (one recommended correction, S04 exposure 7 to 7p; two conditional
    conflicts with rubric C5);
  - a disclosure paragraph.

  Proposed counts: complete cards Arm 1 14 to 4, Arm 2 9 to 1; evidenced cells 114 to 106 per arm. Other files:
  - amended `report5-protocol-all-models.md` (section 1a: all 30 cards on recoded inputs, counts to be
    recomputed);
  - added assumptions-register rows 1.24-1.27, 2.2.13, 4.9.10, 6.11 and 8.18, and marked 1.9, 1.10, 4.9.9, 8.1,
    8.2, 8.5 and 8.16;
  - added questions Q94-Q107.

  Recode made after results existed; the coder is not blind. No data, Java or result changed; no model run.
- **Update 2026-11-14 (later; final coding rule v2 cell list after the researcher's rulings on Q94-Q107):**
  `arm-coding-rule-v2.md` now holds the final list: **34 cells per arm**, identical in both arms. New written tests:
  owner wording states the orphaned condition (S06 D2.2 to S:50; S08 stays S:50); inventory remarks are not unknowns
  (S01 D4.1 and S16 D6.2 keep S:25; S20 D6.2 M to A, found by applying the test to every card); "no evidence of
  [harmful event]" means none reported. Added the reconciliation with label clarification 2 (labels unchanged,
  difference reported). Final complete cards: Arm 1 **6** (S01 S03 S06 S10 S18 S24), Arm 2 **2** (S06 S10);
  evidenced cells 114 to 110; capability-rule precondition on S04 only. Updated the Report 5 amendment split and the
  register rows 1.24, 1.25 and 1.27. New question Q108 (basis of S16 D6.2 S:25). No data, Java, result or decision
  status changed; no model run.
- **Update 2026-11-14 (final, apply-ready coding rule v2 after the rulings on Q108-Q112 and the critic's check):**
  `arm-coding-rule-v2.md` now states the governing principle (an explicit-unknown phrase opens only the signal whose
  subject it names; event wording is not an unknown), with tests derived from it; the "inventory" word test is
  removed (S01 and S29 read alike: nothing further beyond the stated grant, supported at 25). Final list **38 cells
  per arm**, identical in both arms, recounted by script with every old code asserted. Arm 1 A/S/S0/M/R/NA
  348/99/12/43/5/3, Arm 2 331/99/12/60/5/3; evidenced 111 per arm. Complete cards: Arm 1 **7** (S01 S03 S06 S10 S18
  S24 S29), Arm 2 **3** (S06 S10 S29); S29 (coded three times, final values chosen with its label known) is the one
  gap-to-complete move. Capability-rule precondition on S04 only. Disclosure and label reconciliation corrected per
  the critic; structured 17-row card format for new cards and the blind second-coder procedure added (section 7).
  Report 5 amendment split, register rows 1.24-1.28 and Q94-Q112 (answered) updated. No data, Java, result or
  decision status changed; no model run.
- **Update 2026-11-14 (Q113 and critic fixes):** `arm-coding-rule-v2.md` updated for the researcher's Q113 ruling
  (S23 D4.1 S:50, replacing R [50, 100]). Final counts (recount with old-code asserts): Arm 1 348/100/12/43/4/3,
  Arm 2 331/100/12/60/4/3 (A/S/S0/M/R/NA); evidenced 112 per arm; R cells S05 D6.1, S09 D1.2, S13 D4.1, S13 D4.3;
  complete cards unchanged (Arm 1 S01 S03 S06 S10 S18 S24 S29; Arm 2 S06 S10 S29); 25 raise / 8 lower a bound.
  Critic items 2-5 applied (T4b 0-anchor clause; S19 D1.1 and S23 D4.1 added to the second-coding named cells;
  disclosure wording; single reason for restoration/duration; S26 quote). Report 5 protocol figures and register
  row 1.25 updated; Q113 answered. No data, Java or decision changed.
- **Update 2026-11-14 (blind second-coder pack):** `docs/research/second-coder-pack.md` written (PROPOSED; details
  rule file section 7.2 / P-066). Part B (researcher only, do not send): blinding departures from rule v2, the
  pre-stated comparison against the v2 Arm 1 coding (`scenarios_v3_signals_v2.json`, SHA-256 `cdf2f008...1e33`):
  primary = cell disagreement rate over 493 non-mechanical cells (classes A / S+S0 / M+R / NA), kappa overall, per
  dimension and per signal, card gap status, named cells, cluster bootstrap by card (B 10,000, seed 20261114), leak
  check, pre-send checklist. Part A (coder packet): plain-language rule and steps with invented examples, 17-item
  definitions sheet (SPEC_v3 anchors only), CSV return spec, 30 blank sheets with verbatim card text (script-checked).
  No current codes, labels, outputs or model names in Part A. No data, Java, result or decision changed.
- **Update 2026-11-14 (paper methods draft; writing only):** filled `docs/research/paper-methods-draft.md` (sections
  1-9: design, cards and coding rule v2 with recode disclosure, six models and shared rules, experiments, anchored expert
  review, implementation and reproducibility, proposed Azure lab, deviations, limitations). No result numbers; input
  counts and design facts only; pending rules marked "(status pending)". Working notes list 14 document disagreements
  (for example a stale register on the recode and commits, 71% vs 68% assumed normal, B 2,000 vs 10,000) and 11 items
  for the researcher. No data, Java, result, decision or question file changed; no model run; no output read.
- **Update 2026-11-14 (paper results and discussion draft; writing only):** wrote
  `docs/research/paper-results-discussion-draft.md`. Sections 10.1-10.9 and 11.1-11.2 use the new model names
  (v1 = weighted scorecard, v2 = Report 5 model, v3; name-map footnote). Content: Report 5 table, Arm 1, with
  point-baseline lines first; v3 per-signal findings; direction of failure; under/over; MSE; flags vs decisions;
  expert agreement (three measures, anchored); model evolution; recode before/after; implications [opinion];
  limitations. Point-baseline split recomputed from `report5_rows.csv` and matches the main session and critic.
  New facts from recounts: all 12 v3 Arm 2 assumed-normal-to-missing decision changes are on S29; v3's up-moves sit on
  S01 and S29. Everything is labelled exploratory. No data, Java, result, decision or question changed; no model run.
- **Update 2026-11-24 (paper drafts merged; writing only):** wrote `docs/research/paper-draft.md`: abstract,
  introduction, methods, results, discussion, limits, conclusion, and Appendix A "Assumptions and coding rules" (status
  copied from DECISIONS.md: Accepted / Proposed / no decision entry; nothing upgraded). Arm 2 primary throughout (researcher
  choice 2026-11-15), Arm 1 as side check; six models plus v2 as reference, in a fixed order; MSE kept as a core outcome
  with the critic's 2026-11-15 framing (floor holds whatever the other inputs are; decision kept 11 of 12; exact split 3
  vs 14-15). Every number re-traced to `results/` or `experiment-results/nhi5-java-run/` with read-only scripts (scratch
  area, outside the repository); the Python reference was used read-only for the 11-of-12 check. "Exploratory study"
  replaces "pilot"; no expert "not enough information" rule or result recorded; participants named Expert A and Expert
  B only; Azure lab described as method only, research IDs only. The two source drafts are left unchanged. No data,
  Java, spec, result, decision or question changed; no model run.
- **Update 2026-11-25 (unanchored expert round: single pre-specified plan; writing only; nothing run):**
  - Plan: `docs/research/unanchored-expert-analysis-plan.md` (Proposed P-076, P-077). Kept by the researcher's
    decision (2026-11-25) as the single plan. Written without opening the raw rating files; its author has seen all
    model outputs and the anchored round. Stop rule: no comparison with any model or the anchored round until the
    researcher accepts the plan, rules on the blocking questions and has it committed.
  - Content: consensus of Expert A and Expert B (median, ties higher); primary v3 Arm 2 lowest-end QWK; reliability
    gate alpha 0.667 (convention, page unconfirmed); confirmatory set limited to v3 vs the expert-expert reference
    (estimate only, no margin) and v3 vs five like-for-like models (Holm); v2 (reference) descriptive; movement from
    the anchored round as a separate descriptive analysis. Limits: two raters, 30 development cards, raters previously
    saw v3-aligned drafts, shared employer, instrument changed. Not validation except in the plan's qualified form.
  - Researcher statements recorded once in DECISIONS.md: same two experts; no drafts or model output shown; both
    files final; pseudonyms by the earlier alphabetical rule; researcher unblinded since 2026-11-13.
  - **Coordination error (fact):** a separate research-modeler run the same day opened the raw files for a structure
    check only (each expert 30/30 valid levels; flags Expert A 5, Expert B 3, each flagged card also rated; S24 rated
    by both; tool card titles differ from `review_cards.json` on 30/30). Its text-field-length dump (could partly
    reveal values) was not tabulated or used. Its plan file was overwritten; its duplicate P-076 row and Q134-Q137 were
    removed in the clean-up. Disclosed in the plan's blind statement and in DECISIONS.md.
  - Clean-up additions: card-text check as a precondition (plan section 3 item 0; Q141, blocks the run); researcher's
    flag ruling recorded (Q134 ANSWERED: every rating used as given, flag counts reported, one sensitivity without
    flagged cards); remaining flag details open (Q142).
  - Open for this round: Q135-Q142 except Q134 (blocking: Q136, Q138, Q140, Q141). No data, Java, spec, result or
    decision status changed; nothing committed.
- **Update 2026-11-26 (unanchored plan amended to the researcher's rulings):** `docs/research/unanchored-expert-analysis-plan.md`
  now matches the Q134-Q143 rulings (change log, plan section 11): existing Arm 2 inputs on all 30 cards; two fixed
  side comparisons (14 fact-difference cards; S02 and S22); anchored-round comparison and its extract removed;
  one researcher-run extract outside git; no per-expert per-card value committed; "agreement with two experts",
  never "validation". P-076 row points to the amended plan; still Proposed, awaiting the researcher. No rating read;
  nothing committed.
- **Update 2026-11-27 (paper: Azure lab section; writing only):** `docs/research/paper-draft.md` (uncommitted) now
  has the lab as one short illustration: section 2.7 rewritten as the method used (resource-group-only export, cut-off
  2026-11-25T18:01:14Z, 30-day window, five identities, lab-rules-1.0, two views, replays DG1-DG9, generated traffic,
  catalog query about 6 hours after the cut-off, three post-export amendments); section 2.8 item 6 (lab deviations);
  new section 3.11 with Table 7 (seven models, primary view); one paragraph in section 4, one bullet in section 5, one
  abstract sentence. Counts only, never pooled, "verification". Numbers taken from
  `results/2026-11-27-azure-lab-scoring-q145/`, `.../azure-lab-scoring/nhimg/`, `.../azure-lab-extraction-q145/`
  and `.../2026-11-25-azure-lab-intent-predictions/` (list in the handoff). **Record discrepancy found:** the five
  pre-registered signal models already included v1 (filed as "v2" in the runner and pre-export record), so the lab
  amendment added the NHIMG-based model and v2 (reference), not v1; the paper says so; the 2026-11-27 seven-model
  ruling text says otherwise (Q149). Title unchanged; appendix A.6 not edited (Q150). No data, Java, spec, result or
  decision status changed; nothing committed.
- **Update 2026-11-28 (paper: unsure-sentence wording fixes; writing only):** applied critique 2026-11-27
  (unsure sentences) items 1, 3, 4, 5, 6, 7, 9 and 13 to `docs/research/paper-draft.md` per the researcher's
  2026-11-28 rulings (item 2: no consent sentence; items 8, 10-12 unchanged). Numbers checked against
  `expert_reference_and_gate.csv`, `exploratory_v3_groups.csv` and `card_by_card_consensus_and_models.csv`. Rulings
  recorded in DECISIONS (no status changes). Pre-edit copy in the session scratchpad. Nothing committed.
- **Update 2026-12-05 (research docs synced to the behavior-recode rulings; writing only, post hoc):**
  `docs/research/arm-coding-rule-v2.md` amended per critique items 88-94 and the 11-card addendum section E (header
  note; rule (5) exception; T1 and T2 exceptions; label departures (a) and (f); 2.2a S08 D2.3; 2.3 E9; 2.4 entries
  for the 11 cards, S12 and S14; current counts in 3.1 and 3.3; 7.1 writing rule 5; section 8). Superseded notes
  added in `analysis-plan.md` (scope bullet), `assumptions-register.md` (1.3, 1.24), `paper-draft.md` and
  `paper-methods-draft.md` (scope and rule (5); C5 row) and `second-coder-pack.md` (rule 5; replacement text in
  P-089). `unknown-rule-swap-spec.md` contract and 2.6 item 3 trigger counts updated (Arm 1 12 cards, Arm 2 22).
  Proposed P-088 (SPEC section 2 scope wording) and P-089 (second-coder pack text). Paper (`ieee/`) not edited;
  nothing committed. Handoff: `handoffs/2026-12-05-research-modeler-behavior-recode-docs.md`.
- **Update 2026-12-05 (later; P-089 and Q160 applied after the researcher accepted them):** P-089 wording applied
  to `second-coder-pack.md` (rule 5, Step 1 exception, Step 2 event and record bullets, new invented examples; the
  2026-12-05 research note removed) and the 13 boundary cards' D3 cells added to `arm-coding-rule-v2.md` 7.2.
  Q160 (annotate): dated superseded notes with the new totals in `assumptions-register.md` 4.3.3,
  `report5-protocol-all-models.md` (target 8 and reproduction targets) and `paper-results-discussion-draft.md`
  (under the Report 5 table); the old totals are kept. Nothing committed.

- **Update 2026-12-05 (related-work draft; writing only):** drafted `docs/research/related-work-draft-2026-12-06.md`
  (one subsection, 443 words: identity and access risk incl. risk-based access control; one-at-a-time sensitivity
  analysis; bounds and sufficient-evidence explanations; what the paper adds) with 14 new IEEE references [23]-[36]
  plus existing [8], each verified by Crossref/OpenAlex/Open Library or the issuer page, and an optional Limitations
  sentence. 18 rows added to SOURCES.md (incl. 3 verified-not-used and 1 dropped as unconfirmed). `main.docx` not
  edited; no decision proposed; nothing committed. Handoff: `handoffs/2026-12-05-research-modeler-related-work.md`.

- **Update 2026-12-06 (NHIMG intent-card codes; AI first pass, coded after the export):** per the researcher's 2026-12-06 decision, coded the five lab intent cards (L01, L02, L06, L07, L10) for the NHIMG-based model from `results/2026-11-25-azure-lab-intent-predictions/lab-intent-cards.json` only, under the frozen rubric (SHA-256 1b22fd17... rechecked). Not a pre-export prediction; no model run; no output seen. Partial exposure disclosed: `LabNhimgRunner.java` comments show some export-view codes (C U on Tier-1 cards; R 7 on L01, L02, L10). Files: `results/2026-12-06-azure-lab-nhimg-intent/` (README, `codes/lab_nhimg_intent_codes.csv`, view label `intent`). Eight hardest calls listed for the researcher; Q163. Nothing committed.

## Model (owner: research-modeler)
- **Version:** v3, card-aligned (Report 6). Contract: `docs/nhi-v3-reference/SPEC_v3.md`.
- 17 signals in six dimensions (D1 credentials, D2 lifecycle, D3 behavior, D4 capability
  + D4.3 least-privilege gap, D5 exposure, D6 consequence).
- Inherent impact = MIN(ceil((capability + consequence)/2), consequence).
- Likelihood = worse of hygiene (D1, D2, MIN(D4.3, 75)) and exposure (D5, D3 escalated).
- Risk = matrix tailored from NIST SP 800-30 Table I-2; damage floor (impact ≥ High → risk ≥ High).
- Unknowns are ranges; evidence gap → at least INVESTIGATE; upper bound sets priority.
- Arms: 0 = Report 5 model; 1 = D4.3 assumed 0 when need unstated; 2 = D4.3 missing.
- **Update 2026-11-11:** three baselines (B1 privilege-only, B2 weighted additive, B3 worst-case on unknowns) defined for implementation; model v3 unchanged.
- **Update 2026-11-11 (unknowns):** model v3 unchanged. Proposed (P-018) an optional per-signal `unknownCeiling` map giving a "plausible upper" for gap-queue priority only. **P-018 Rejected by the researcher 2026-11-11; no ceiling map will be built.**
- **Update 2026-11-11 (three-model study):** v3 unchanged. A second model is proposed: the NHIMG-based model (P-020).
  - Inputs: the 17 signals mapped to five 0-9 factors.
  - Likelihood: the equal-weight average of Exposure, Age, Ownership and Usage.
  - Impact: Privilege only.
  - Risk: a 3 x 3 matrix to five levels, plus three raise-only overrides.
  - Unknowns: an unknown likelihood factor's low value is at least Medium.
  - No outputs computed.

  Third model: B2 (fully compensatory average), unchanged.
- **Update 2026-11-11 (NHIMG revision 2):** v3 and B2 unchanged. The NHIMG-based model
  (`nhimg-model.md` revision 2, P-030) changes as follows:
  - Inputs are direct card codes, not the 17 signals. The crosswalk, scale map and D4.3 cap are
    withdrawn.
  - Impact = `MAX(control, MIN(write, criticality), MIN(read, sensitivity))`, as a low-high range.
  - Revision 1's "D6 unused" was wrong and has been corrected.
  - Unknown likelihood factor: low 3, high 9.
  - The overrides come from card flags; the human-use override is now representable.
  - Variant V-G = guide-only impact.
  - Limitation (fact): the three models no longer share inputs.
  - No outputs computed.
- **Update 2026-11-11 (freeze list):** no model change. Cross-model perturbation definitions at dimension level (analysis plan 11.2) and the unknown-rule swap (11.7) are proposed as P-041 and P-042; the swap needs a written spec proposal before it is built.
- **Update 2026-11-11 (R11 wording, S29 coding):**
  - `SPEC_v3.md` section 4 step 3 reworded (option A): the low and high vectors give the lowest and
    highest results under the evidence rules, including R11. No behaviour change.
  - S29 D4.3 is to be coded as an R15 partial range, R [25, 100], in both arms. This is the
    researcher's coding choice and changes S29's output: expected to become an evidence-gap case with
    a decision of at least INVESTIGATE, previously MONITOR_REMEDIATE. The java-implementer's rerun
    confirms Low-High, INVESTIGATE, with an evidence gap (see Implementation). The rerun is not yet
    committed.
  - Reference data were not changed by research-modeler.
- **Update 2026-11-11 (unknown-rule swap, P-044 Proposed):** no model change; both switches are off
  by default.
  - v3 `unknownLikelihoodFloor = MEDIUM`: if a likelihood-side M or R is present, the low likelihood
    level is raised to Moderate after aggregation. R11 reads the unraised level; the high side is
    unchanged.
  - NHIMG-based `unknownFactorLow = 0` (equals N-S2).
  - B2 is unchanged.
  - Structural prediction: under v3 defaults the swap changes decisions only where D4.3 is the only
    unknown (the gap can close, and the decision can fall to MONITOR_REMEDIATE).
  - Not built and not run.
- **Update 2026-11-13 (late; v2 written down as a study model, Proposed):** v3, NHIMG-based and B2 are
  unchanged. The v2 model (`RiskCalculatorV2` / `DecisionEngineV2`, weights and cut-points as in the code)
  gets its first written contract in `coverage-completion-proposal.md` sections 2-4:
  - crosswalk X1 from the 17 signals (X2 as sensitivity);
  - interval bounds from two unchanged calculator calls;
  - shared decision policy as primary, native policy as secondary.

  Not built, not run.
- **Update 2026-11-14 (Report 5 protocol adaptation, Proposed P-062):** no model changed. The spec adapts the
  Report 5 protocol to each model's own scale and rules:
  - 25-point steps on signals;
  - 2-point steps on the guide-based 0-9 codes, full steps only for incorrect evidence;
  - privilege only reads D4 only (other cells no-op);
  - for worst case, the envelope is not applicable and degraded is degenerate.

  Structural facts:
  - the capability rule (R11) cannot act on the complete-evidence cards;
  - on those cards, worst-case incorrect-evidence rows equal v3's by construction;
  - no guide-based card is complete-evidence.
- **Update 2026-11-14 (Azure lab, Proposed P-064):** no model changed. Proposed an input-coding convention for
  telemetry-derived lab cards only: S/S0 when the source covered the window, R when telemetry sets only a floor,
  M when the source is missing or too short, NA by the spec, never A. Declared design inputs are coded S
  "declared". Structural fact (from section 3 and 4 arithmetic): if consequence and the privilege gap are
  missing, v3 always opens an evidence gap, because every matrix row rises from the Very-low impact column to
  the Moderate one.
- **Update 2026-11-14 (input coding rule v2, Proposed P-067):** no model, rule, parameter or default changed.
  The proposal is a coding change: one provenance rule for all 17 signals (explicit unknown = M, or R from a
  stated floor; unmentioned = A; "Access needed: Not stated" follows the arm), applied to 36 cells per arm.
  Structural facts:
  - after the recode, the capability rule's precondition holds on S04 only (now S04, S21, S22, S23);
  - credential-mechanism unknowns now enter the likelihood side on 12 cards.

  Outputs not computed. If accepted, the reference pack must be reissued, as for S29.
- **Update 2026-11-14 (later; final list):** still no model, rule, parameter or default change. The final list is 34
  cells per arm. Two input values change, not only codes: S06 ownership 0 to 50, and S20 asset consequence upper
  value 100 to 0. Capability-rule precondition: S04 only. Outputs not computed.
- **Update 2026-11-14 (final, apply-ready list):** still no model, rule, parameter or default change. 38 cells per
  arm; 33 change a value bound (25 raise, 8 lower). Capability-rule precondition: S04 only. Outputs not computed.
- **Update 2026-11-14 (Q113):** no model change. S23 D4.1 input becomes S:50 (was R [50, 100] in the list); R 4,
  S 100, evidenced 112 per arm; bound counts and capability-rule precondition (S04 only) unchanged.
- **Update 2026-11-14 (anchor text, Proposed P-070, in the handoff):** no model, spec, data or default changed. Proposed
  0/25/50/75/100 wording for 16 signals (all except D4.3; the missing levels of D4.1 and D6.2), each level sourced
  (STD) or marked data-derived or opinion, plus a telemetry form for the lab. This is new text, not Report 6's (Q114),
  adopted after results if at all, and not tuned. Checked against the recoded inputs (v2 file): 3 definite conflicts
  (S08, S17, S18 D4.1 under the class-table option; S08 only under the data option), 8 possible conflicts, 1 fragile
  (S10 D2.1). Report only; no recode; no output computed. File: `docs/research/anchor-text-proposal.md`; Q114-Q121.
- **Update 2026-11-14 (anchor text reconciled with Report 5; P-070 revised):** no model, spec, data or default changed. The researcher's Report 5 Appendix A8 score tables, with the SPEC_v3 revisions, cover 84 of 85 level cells of the 17 signals (only credential mechanism at 100 has no anchor); the D5.2 gap in SPEC_v3 is closed by Report 5. The earlier proposed wording is withdrawn except gap text (G1-G10, new, after results). Re-check of the v2 inputs: 1 conflict group (S08 50 vs S14, S20 75 on permission depth over a tier not shown critical), 1 plain-reading conflict (S17 permission depth at 100), 8 possible, 4 precedent-based groups. No recode; no output computed. Q114-Q121 revised, Q122-Q124 added, Q117 and the S21 part of Q119 proposed for closure, Q77 recommendation revised. File: `docs/research/anchor-text-proposal.md`.
- Rules R1–R15 and limitations L1–L18 are in the Report 6 register (summarized in the spec).
- **Update 2026-11-25:** no model, spec, data or default changed. The unanchored expert plan (P-076) reuses saved
  coding-rule-v2 outputs only (commit `b702eb8`; v2 (reference) from `a815c05`) and fixes models, arms and
  configurations before the run; nothing is re-run or tuned.
- **Update 2026-11-28 (recorded by the main session):** no change to v3, SPEC_v3, the other five models or any
  S01-S30 input since 2026-11-25. The 2026-11-27 lab changes (lab-rules-1.1: the Q130 credential-validity rule for
  NHI01, D1.2 = 50, extended to NHI02 after the export) are lab extraction rules on the lab cards only, not model
  rules. The researcher accepted 24 lab rows on 2026-11-28 (F1-F22, F42, F43; paper Appendix A.6).
- **Update 2026-12-05 (inputs recoded post hoc; v3 unchanged):** by the researcher's 2026-12-05 rulings, D3.1-D3.3
  are missing on S02, S03, S05, S08, S17, S19, S21, S22, S23, S24, S30 in both input files (S14 excluded; NHIMG codes
  unchanged). No rule, parameter or reference code changed. `SPEC_v3.md` section 8 now quotes the regenerated
  contract (14 eligible; missing 37/65, degraded 24/65, incorrect 24/113; decisions changed 32, 21, 24), with a
  dated note; README changelog entry added. Python `--check` on both reference scripts: all match. Open: P-088
  (spec section 2 scope paragraph still says misuse wording never codes D3 Missing, contradicted by S02).
- **Update 2026-12-05 (later): P-088 applied** after the researcher accepted it: the `SPEC_v3.md` section 2 "Scope"
  paragraph now states the behavior exception, with the S02 example and a dated "no change in behaviour" note.
  Wording only. Both reference checks were rerun afterwards: all match / matches expected (14 eligible; 37/65,
  24/65, 24/113).

- **Update 2026-12-05 (related-work draft):** no model change. The draft describes v3's bounds as two passes over
  ordinal levels (SPEC_v3 section 4) and the one-fact tests as one-at-a-time (section 8).

- **Update 2026-12-06 (NHIMG intent-card codes):** no model, rubric, spec or default changed. Intent-card cells coded A ("not designed") are read as no evidence (rubric C3; nhimg-model N9), so they give U or a p floor, not Low.

## Implementation (owner: java-implementer)
- **2026-12-06 (v2 lab under shared policy):** `results/2026-12-06-azure-lab-v2-shared-policy/`; saved v2 ranges re-expressed under RangeDecision (primary HIGH+gap, telemetry-only INVESTIGATE+gap, intent HIGH no gap, DG8 INVESTIGATE+gap; DG7 not run); 33/33 rows cross-checked with Java; no code change, no test change, not committed. Handoff: `handoffs/2026-12-06-java-implementer-lab-v2-shared-policy.md`.
- Java v3 implemented in `com.nhi.experiment.model3`; 149 tests passing; 60/60 expected
  outputs; perturbation totals match the reissued contract (2026-11-11): 16 eligible; missing 47/77
  (decisions changed 34), degraded 29/77 (23), incorrect 30/134 (30).
- MSE minimum sets reproduced; results in `target/experiment-results/v3`.
- **Update 2026-11-11 (S29 recoding, P-004 researcher response):** no code change; 149 tests pass.
  Reran Python reference and Java on a variant input (S29 D4.3 S 25 -> R [25, 100]; contract files
  untouched). Open ceiling = hi 100 (existing R convention). S29 Arms 1 and 2: risk Low-Low ->
  Low-High, decision MONITOR_REMEDIATE -> INVESTIGATE, evidence gap true. Agreement with Report 5
  labels: Arm 1 20 -> 21/30, Arm 2 19 -> 20/30. Arm 1 perturbation set drops to 16 scenarios
  (missing 47/77, degraded 29/77, incorrect 30/134). Java = Python on all 60 rows and perturbation
  totals (verification). Results: `results/2026-11-11-s29-d43-partial-range/`. Not committed
  (left to the researcher); model3 code is still untracked, so the run has no code commit SHA yet.
- **Update 2026-11-11 (contract reissue for S29, researcher-approved):** `docs/nhi-v3-reference/data`
  reissued: S29 D4.3 = R [25, 100] in both arms. Expected outputs and perturbation expectations were
  regenerated from the reference code; the generator reproduces the previous files byte for byte. Prior
  files are kept in `data/previous/2026-11-11-pre-S29-reissue/`. New contract: 60/60 expected outputs;
  perturbation eligible 16, missing 47/77, degraded 29/77, incorrect 30/134 (decisions changed 34, 23,
  30). Three Java tests with hard-coded old values were updated; no main code changed. **149 tests pass.**
  Python `--check` all match; perturbation reference matches. SPEC_v3.md section 8 still quotes the old
  totals (not edited). Results: `results/2026-11-11-contract-reissue-s29/`. Not committed.
- **Update 2026-11-11 (three-model study built and run; verification only):** new package
  `com.nhi.experiment.threemodel` (model3 untouched; v3 output byte-identical to the contract-reissue run).
  - Implemented: the NHIMG-based model (P-030 rev. 2, P-025 impact rule, variants N-S2, N-S3, N-S4, N-S6,
    V-G); the weighted-average model = B2 (P-015, P-019) with weight variants (a), (b); B1; B3 and B3-A
    (Q11 open); the common perturbation protocol (P-021, P-041, plan 11.2/11.2a) for v3, weighted-average
    and NHIMG-based.
  - NHIMG inputs: JSON transcription of the **first-pass AI codes** (`src/main/resources/threemodel/`),
    checked against the markdown by a test; awaiting the researcher's re-coding (R-3, Q21).
  - **191 tests pass** (149 + 42 new). Python cross-check (second implementation, same agent): all 600
    baseline rows, 7163 perturbation rows, 31 fleet runs and 150 queue positions match. Per-cell v3
    families reproduce the reference perturbation totals on the eligible set.
  - Decisions (LOW/MON/INV/HIGH/CRIT): v3 Arm 2 0/0/14/12/4, Arm 1 0/1/13/12/4; weighted-average Arm 2
    2/14/14/0/0, Arm 1 3/14/13/0/0; NHIMG-based (first pass) 0/0/19/9/2 with 27 gaps. B3 High or above:
    27/30 Arm 1, 28/30 Arm 2.
  - Not built: unknown-rule swap (not accepted); F4-N ±1-band sensitivity (Q40). Gap cards not coded, so
    not run. Readings where the specs are silent: Q38-Q45.
  - Results: `results/2026-11-11-three-model-first-pass/`. Not committed (left to the researcher).
- **Update 2026-11-13 (unknown-rule swap built and run once; P-044 with rulings A1-A3; appendix-only; verification only):**
  - v3: `V3ModelConfig.unknownLikelihoodFloor` (`NONE` default, `MEDIUM`; builder `withUnknownLikelihoodFloor`;
    label `unknownRule=nhimg` in `describe()`, `equals()`, `hashCode()`). Trigger = any of the 13 likelihood-side
    signals M or R (A1); A, S, S0, NA never trigger. Low likelihood raised to MAX(L, MIN(2, highL)) after aggregation,
    before the matrix; R11 reads the unraised level (A2); high side unchanged. New output field `unknownFloorApplied`;
    driver from the unraised low vector plus "/unknown floor".
  - NHIMG-based: `NhimgConfig.unknownFactorLow` (renamed from `unknownLow`; default 3, swap 0, label `unknownRule=v3`);
    `NhimgConfig.unknownRuleV3()` reuses the N-S2 code path (test N8: identical outputs). B2, B1, B3 unchanged (A3).
  - `ThreeModelRunner` options `--v3-unknown-floor=none|medium` and `--nhimg-unknown-factor-low=3|0`, both off by default.
  - **220 tests pass** (191 + 29 new: V1-V10, N1-N8, label, trigger and runner checks). With the switch off, both
    pipelines are byte-identical to `results/2026-11-11-contract-reissue-s29/` and `results/2026-11-11-three-model-first-pass/`.
    Python cross-check (same agent, not independent): all rows of both swap runs match.
  - Results: `results/2026-11-13-unknown-rule-swap/` (run 1 `v3-unknown-rule-nhimg`, run 2 `nhimg-unknown-rule-v3`).
    The folder contains model outputs; the researcher stays blind until their coding is done. Not committed or tagged.
- **Update 2026-11-13 (expert agreement analysis, pilot; agreement only, not validation):** ran the frozen-choice analysis on `nhi_calibration_answers_v5.csv` (copied unchanged; SHA-256 `22ce3f2a...1b91621`). No Java changed; 220 tests pass. Results: `results/2026-11-13-expert-agreement-analysis/` (run.json, scripts, output; not committed). Handoff: `docs/context/handoffs/2026-11-13-java-implementer-expert-agreement-analysis.md`.
  - Rule applied: submitted rows only, researcher excluded. Two qualifying experts; 29 scenarios with 2 ratings; S24 has 1 (skipped); 0 scenarios with 3. Draft-status reviewers (Reviewer C 11 rows, Reviewer D 5) excluded.
  - **Data problem (fact):** the rating tool showed the draft values (88 of 90 equal `review_drafts.json`) and derived risk and action from the components. Experts mostly accepted the draft, so ratings are anchored, not cold. Expert consensus equals the draft on 27 of 29 cards.
  - Overall risk, lowest end, QWK against consensus: v3 0.94, NHIMG-based (AI codes) 0.49, privilege-only 0.53, weighted-average 0.15 (rank-based tau-b 0.70), worst-case 0.01. Expert-expert 0.97. Results depending on deferred numbers or on AI evidence labels are labelled exploratory. Nothing tuned.
- **Update 2026-11-13 (swap reporting run: v3-swap paired with NHIMG N-S3, plus touched counts; appendix-only; verification only):**
  - Researcher instruction ("yes run it", DECISIONS.md end); the pairing proposal P-046 is still Proposed. No model behaviour,
    rule, parameter or default changed.
  - Wiring only: `ThreeModelRunner --nhimg-variant=primary|N-S3` runs the existing variant `NhimgConfig.nS3()` (unchanged)
    through the baseline and the perturbation protocol. It cannot be combined with `--nhimg-unknown-factor-low`.
  - **225 tests pass** (220 + 5 wiring tests). Regression: the default, explicit-off, run 1 and run 2 settings are
    byte-identical to the recorded folders; `run-v3-java.sh` equals the contract-reissue run. Python cross-check of run 3
    (same agent, not independent): ALL MATCH (7163 perturbation rows). Negative controls fail as they should.
  - Touched counts for runs 1-3 (baseline and per pattern G1-G6) are in `touched_counts.txt` / `.csv`. No pattern has been
    classified yet for any run.
  - Results: `results/2026-11-13-unknown-rule-swap-ns3-pairing/`. Not committed (HEAD 229883b, dirty tree). Handoff:
    `docs/context/handoffs/2026-11-13-java-implementer-swap-ns3-pairing.md`.
- **Update 2026-11-14 (coverage completion built and run on 2026-11-13; verification only; added after first results were seen):**
  - Authority: researcher responses to P-051 to P-057, the Q38 flag rule and the v2 contract (DECISIONS.md, 2026-11-13 late);
    formal status is the researcher's. v2 added to the generic-pattern set (researcher override); outputs carry a
    `patternSet` column so the three-model and four-model views are both possible. No pattern is classified.
  - New in `threemodel`: `V2CrosswalkModel` (X1 primary, X2; D-a primary, D-c secondary; the unchanged
    `RiskCalculatorV2` / `DecisionEngineV2` / `EvidenceCompletenessEngine`), `CoverageRules` (row status T/NO/NA/DG;
    NHIMG flag rule), `MseAnalysis` (generalised MSE, all six models, NHIMG N-S2 companion), `CoverageCompletionRunner`
    and `run-coverage-completion-java.sh`. `NhimgModel` gains a flag-rule overload (default path unchanged).
    `run-three-model-java.sh` now also compiles the six v2 engine/model sources (build only).
  - **278 tests pass** (225 + 53). Regression: the three-model default, swap runs 1-3 and `run-v3-java.sh` are
    byte-identical to their folders; the "before relabelling" summary is byte-identical to the first-pass summary;
    v3 Arm 1 MSE through the new engine equals `V3MseAnalysis` (64/64). Python cross-check (same agent, not
    independent): ALL MATCH on 21,668 perturbation rows with status, 180 v2 baseline rows, 1,440 MSE card results,
    1,016 rate rows and 449 bootstrap intervals.
  - Intended differences (reporting only): rates now use T rows only. v3 and weighted-average F2/F2-fleet D6 rows on 8
    cards per arm (D6 already all M) become NO; NHIMG 294 rows become NO; the NHIMG flag rule changes rows on S05, S21
    and S08 only. Before/after rates are in `perturbation_before_after_relabelling.csv`.
  - Readings to rule on: B3 F4a is not a duplicate by construction (S22 D5.2, both arms, differs through R11; labelled DG
    as documented); hand case V2-14 contradicts the written quality rule (rule implemented); v2 rank key uses the exact
    risk (half-cent rounding artefact found by test V2-15).
  - Results: `results/2026-11-13-coverage-completion/`. Not committed (HEAD 229883b, dirty tree). Handoff:
    `docs/context/handoffs/2026-11-14-java-implementer-coverage-completion.md`.
- **Update 2026-11-14 (v2 added to the expert-agreement analysis; anchored, v3-aggregated draft; exploratory; not validation):**
  - Authority: researcher instruction, DECISIONS.md end, 2026-11-14. Same rules, interval method, seed and tags as the
    2026-11-13 analysis. v2 X1/D-a Arm 2 primary; X2/D-a and X1/D-c appendix; X1/D-a Arm 1 sensitivity. Read from the
    coverage-completion outputs; no model rerun; no Java changed; **278 tests pass**. Nothing tuned.
  - Added for all models: the critic's "range = could not decide" reading (14 cards) as a sensitivity; partial/full
    groups under 8 cards are descriptive only (no interval).
  - Verification: every existing-model figure equals the 2026-11-13 folder (646 checks, 0 mismatches). The
    alternative reading reproduces the critic's points (v3 0.96, B3 0.67, NHIMG 0.44, B1 0.42, weighted-average 0.09).
  - v2 X1/D-a Arm 2 (29 cards): risk lowest-end QWK 0.18 [0.09 to 0.27]; alternative reading 0.12; decision QWK
    -0.11; gap match 83% (kappa 0.65); tau-b on the continuous low score 0.71 [0.55 to 0.83]. Its low end never
    reaches High (0 of 29; consensus 15). D-c figures equal D-a.
  - No participant names in the new folder (Expert A / Expert B). The input is referenced in the earlier folder, not
    copied. Results: `results/2026-11-14-expert-agreement-v2/`. Not committed (HEAD 229883b, dirty tree). Handoff:
    `docs/context/handoffs/2026-11-14-java-implementer-expert-agreement-v2.md`.
- **Update 2026-11-14 (pattern-class tables and graph data from saved runs; exploratory; verification of behaviour, not validation):**
  - Authority: researcher decision 11 (four-model classes, three-model beside, swap on the three applicable models) and the
    analysis-plan amendment, change 7. No Java or scoring code changed; no model run; no decision marked Accepted. 278 tests
    last run 2026-11-13 (not rerun; nothing in `src/` changed).
  - Python only (`python3 -I`, standard library), from the saved coverage-completion, swap and pairing outputs. Classes use a
    card-cluster bootstrap (B 2000, seed 20261114) and T rows only; e, the policy-free check and Holm are not applied.
  - Four-model classes (Arm 2): missing-evidence direction contradicted; assumed-normal vs removal partial (capped); removal vs
    25-point shift generic; under vs over-reporting model-specific; fleet-removal unit partial. Three-model classes are shown
    beside them. Swap (three models): unchanged except removal vs shift becomes partial under the guide-based N-S2 rule.
  - **No PNG files:** matplotlib is not installed; the CSV behind each of graphs a to e is in `graph_data/`. A findings note was
    not written to the folder (blocked); its content is in the handoff and the report.
  - Results: `results/2026-11-14-pattern-tables-and-graphs/`. Not committed (HEAD 229883b, dirty tree). Handoff:
    `docs/context/handoffs/2026-11-14-java-implementer-pattern-tables-and-graphs.md`.
- **Update 2026-11-14 (local web UI, tooling only, no model change):** new package `com.nhi.experiment.ui` plus `run-ui.sh` (http://127.0.0.1:8770/, loopback only). It calls the unchanged `CoverageCompletionRunner` and `ThreeModelRunner` (swap runs 1 to 3) and records every UI run under `results/<date>-ui-<id>/` with a run.json. **300 tests pass** (278 + 22 new). These include: a UI run is byte-identical to the CLI `main` entry points and to the recorded coverage and swap folders; graph data a to e ported to Java is byte-identical to the pattern-tables `graph_data/`. No UI run is saved yet; nothing committed. Handoff: `docs/context/handoffs/2026-11-14-java-implementer-web-ui.md`.
- **Update 2026-11-14 (package restructure into layers; moves and renames only, no logic change):** packages are now `models.*` (common, v3, guidebased, v2, v2.engine, weightedaverage, privilegeonly, worstcase, report5 legacy, report5.pipeline legacy), `experiments.*` (baseline, perturbation, report5protocol, mse, aggregation, runners), `data`, `azure` (empty, package-info only), `ui` (unchanged) and `legacy.*` (v1, v2app, v2experiment). The old `model3`, `threemodel`, `revised`, `nhi5`, `engine`, `model`, `service` and `experiment` packages are gone. The full map is in `docs/research/code-structure.md`. 103 files moved with `git mv`; some members were widened to public (listed there). **300 tests pass**, with the same count per test class as the tag. All 8 CLI runner invocations are byte-identical to a build of tag `pre-recode-2026-11-14`: coverage, three-model default, swap runs 1 to 3, v3 default and one variant, and Nhi5. That is 152 files including stdout; manifest SHA-256 `cb7cd230...beaaa`. The outputs also equal the saved folders. UI run records show new class names and paths. Staged, not committed. Handoff: `docs/context/handoffs/2026-11-14-java-implementer-package-restructure.md`.
- **Update 2026-11-14 (coding rule v2 applied as new data files; Q67 guide-based step rule; Report 5 table on six models; every experiment re-run; exploratory, inputs recoded after results existed; verification, not validation):**
  - Data (commit `fac5b58`): `docs/nhi-v3-reference/data/scenarios_v3_signals_v2.json` (SHA-256 `cdf2f008...1e33`; old file `9bba3e7e...32fd` untouched) with the 38-cell list of `arm-coding-rule-v2.md` in both arms; script asserted every old code, then Arm 1 348/100/12/43/4/3, Arm 2 331/100/12/60/4/3, 112 evidenced, complete Arm 1 S01 S03 S06 S10 S18 S24 S29 and Arm 2 S06 S10 S29, R11 precondition S04 only. Guide-based `nhimg_card_codes_first_pass_v2.json` (`7ab683d1...dec7`): only S04 exposure 7 -> 7p (Q105). Reference pack expected files not edited; v2-data targets generated into `results/2026-11-14-v2-v3-detail/reference/`.
  - Code (commits `ddb3f10`, `cd28814`): Q67 shift rule is the default for guide-based shifts (own scales, full steps only, skipped steps counted); legacy rule kept as `--nhimg-shift-rule=clip09-legacy` for reproduction only. New `Report5AllModels` / `Report5AllModelsRunner` (P-062 as amended by section 1a, P-069). `--expected=` option on the v3 runner. **326 tests pass** (300 + 26). On the old inputs, legacy rule: all 152 runner files byte-identical to tag `pre-recode-2026-11-14`; Q67 default: only guide-based F4-N-b / F4-dim-N rows change (33 + 28 removed, 12 added per run), listed in `results/2026-11-14-v2-q67-rule-old-data/`.
  - Results (commit `b702eb8`): `results/2026-11-14-v2-{baselines, coverage-completion, unknown-rule-swap, v3-detail, report5-protocol-all-models, pattern-tables, expert-agreement, q67-rule-old-data, before-after}/`. Coverage Python cross-check ALL MATCH (21,444 rows). v3 = Python on v2 targets: 60/60; 48/67, 28/67, 26/116 (eligible 13). Expert files name no participant (0 hits on a word-boundary scan). Azure layer not run. Q68-Q72 readings follow the research-modeler's recommendations (still OPEN). Handoff: `docs/context/handoffs/2026-11-14-java-implementer-coding-rule-v2-rerun.md`.
- **Update 2026-11-14 (S29-as-gap sensitivity, P-072, run approved by the researcher; exploratory; verification, not validation):** no code or model change; **326 tests pass**. Input (commit `bda73d1`): copy of the v2 file with only S29 D4.1 and D4.3 set to the pre-Q109 codes R [25, 100] in both arms (`14ce8624...d390`; generator asserts all other cells equal v2). All headline runs repeated (baselines, coverage completion, swaps 1-3, v3 detail, Report 5 table, pattern tables, expert agreement); v3 = Python reference 60/60 and 48/48 per-signal rows; coverage cross-check ALL MATCH; 0 name hits. Main results: v3 label agreement 21/30 and 20/30 (primary 20, 19); the recode then changes no v3 baseline decision; v3 F3a 0/331 Arm 2 (primary 12); v3 own-resolved 12 cards, 45/63, 27/63, 25/108; v3 upper-end and decision QWK 0.62 and 0.85 (primary 0.80, 0.89; old inputs 0.65, 0.85); lowest end 0.94 unchanged. Results (commit `c764007`): `results/2026-11-14-v2-s29-gap-sensitivity/` (`comparison/headline_comparison.csv`, `comparison/statement_changes.csv`). Handoff: `docs/context/handoffs/2026-11-14-java-implementer-s29-gap-sensitivity.md`.
- **Update 2026-11-14 (Azure lab export-then-parse layer, synthetic fixtures only; tooling for P-063/P-064, both PROPOSED; no model change; verification only):** **369 tests pass** (326 + 43 new in `com.nhi.experiment.azure`). Added: the read-only export script `scripts/azure-export/export-lab.sh` (researcher-run, own `az login`; allow-list of up to ten object IDs; prints the exact plan first; `--plan-only`; guarded read-only allow-list and deny-list; export folder must be outside the repository), with README and templates. Added the Java parser `azure.*`: HMAC-SHA-256 pseudonyms (per-field prefixes, 12 hex, fail on collision, key from env/file outside the repository/macOS keychain; labels cross-checked against Python `hmac`), allow-list filter on parse, secret-value guard, P-064 provenance (A impossible by construction), the configurable rule set `src/main/resources/azure/lab-rules-draft.json` (version `lab-rules-draft-0.1`, "draft, not frozen"), unscored raw quantities where anchors or their measurable forms are not ruled, lab cards L01-L10 in the scenario-file shape (separate files), replays DG1-DG9 and a leak check on every output. Fixtures: `src/test/resources/azure-fixtures/` (SPS, SPC, FED, SMI, UMI, AGT and one outsider; made-up IDs). Not run against any tenant; no results folder (no lab data exists). `.gitignore` gains `scripts/azure-export/local/`. Nothing committed. Handoff: `docs/context/handoffs/2026-11-14-java-implementer-azure-export-parse.md`.
- **Update 2026-11-15 (S24 single-expert consensus side check of the expert-agreement analysis; researcher approval 2026-11-15, added after results existed; exploratory; agreement, not validation):** no Java, model or data change; **369 tests pass**. `analysis_v4.py` = `analysis_v3.py` plus the option `--single-expert-on-skip` (off by default; off reproduces `results/2026-11-14-v2-expert-agreement` byte for byte, 11 files and stdout). With it on, S24 (Expert A skipped, no comment) takes Expert B's rating (Moderate / INVESTIGATE) as consensus: 30 cards; researcher excluded from the reference, S24 rating as context only; expert-vs-expert measures stay on the 29 two-rater cards. Same inputs as the primary. Six models, Arm 2, QWK 29 to 30 cards: v3 0.94/0.80/0.89 to 0.94/0.82/0.89 (lowest/upper/decision); guide-based 0.49/0.66/0.22 to 0.48/0.70/0.23; equal-weight average 0.15/0.05/-0.03 to 0.15/0.05/-0.02; privilege only 0.50/0.29/0.47 to 0.50/0.24/0.47; worst case 0.11/0.80/0.22 to 0.12/0.82/0.24; v1 (code v2 X1/D-a) 0.18/0.12/0.09 to 0.18/0.12/0.08. v3 and worst case match Expert B on S24 at all three; no headline moves by more than 0.05. Same-author cross-check 0 mismatches; 0 name hits. Results: `results/2026-11-15-v2-expert-agreement-s24-single/` (code `ed6f774`, results `e6f1ffe`). Handoff: `docs/context/handoffs/2026-11-15-java-implementer-s24-single-expert.md`.

- **Update 2026-11-25 (Azure lab: Accepted extraction rules implemented; intent cards built; intent-card run done after Q129; verification only; nothing committed):** **398 tests pass** (376 + 22 new; the 4 changed expectations are listed in the handoff). No model, SPEC_v3 or S01-S30 datum changed; the v3 verification against `expected_outputs.json` holds on all 60 rows through the new runner.
  - Window rule (Accepted 2026-11-24/25): a log table's window starts at its earliest record (and no earlier than T minus retention); the shortened window is stated on the card and on each cell that reads it; D3 cells from it carry `short_window`; D2.3 is scored at most 25 in a window under 30 days, only for a declared `regular` cadence (NHI07 ruling). Tests: `ShortWindowTest` (10).
  - Role-to-class table: `data_read` and `actions` added; a data read counts as sensitive when the target's declared sensitivity is confidential or regulated; surplus actions beyond the declared need give D4.3 = 25; a role not in the table is flagged `ROLE-REVIEW` and never scored by the parser. Tests: `RoleTableTest` (5).
  - Credential-change activity list emptied (D1.2 from credential dates only). Times in outputs are offsets from the cut-off (already so).
  - New `LabModelRunner` (v3, v2 X1 shared, weighted-average, privilege-only, worst-case on lab cards) and the draft intent cards `src/main/resources/azure/lab-intent-cards-draft.json` (NHI01, NHI02, NHI06, NHI07, NHI10; 49 "not designed" cells). Q129 answered (highest value among targets): NHI10 D6.1 = D6.2 = 75; the run was then made. Derived scores to check: Q130 (NHI01 D1.2 = 50), Q132 (ownership, activity). Other open: Q131 (SQL in-database roles are not in the export), Q133 (two readings in the window rule).
  - Results folder: `results/2026-11-25-azure-lab-intent-predictions/` (source commit d2c7012, tree dirty, not committed). Handoff: `docs/context/handoffs/2026-11-25-java-implementer-azure-lab-rules-and-intent-cards.md`.
  - Q131 (Accepted option C, 2026-11-25): optional declared `database_grant` stands in for unobserved in-database roles on SQL targets; D4.1 and D4.3 carry evidence class "declared (database grant not observed)"; removed with the declared inputs in the telemetry-only view, where the existing floor rule applies (range from observed roles; floor unscored when only C1 roles are seen; D4.3 M). **399 tests pass.** Intent-card predictions unchanged.
  - Q131 amended (Accepted 2026-11-25, catalog check): optional `catalog_check` input (research IDs, date once, offsets) gives D4.1/D4.3 on SQL targets the class "observed (researcher catalog query)", priority over the declared stand-in, kept in the telemetry-only view (D4.3 there stays M: the need is declared); a difference from the register is a `DECLARED-VS-OBSERVED` finding. **402 tests pass**, v3 60/60; intent cards and saved predictions byte-identical.
  - Q132 option A applied (2026-11-25): intent-card "has an owner" and "Active" cells (7) relabelled S0 to A; predictions byte-identical, only provenance labels differ. **403 tests pass**, v3 60/60.
- **Update 2026-11-26 (unanchored expert round, P-076 accepted plan):** analysis run exactly as specified; no Java or model change; **403 tests pass**. Folder `results/2026-11-26-unanchored-expert-agreement/` (script `scripts/analysis_unanchored_v1.py`; seed 20261125, B 10,000; extract SHA-256 266126e6...e4082278f checked; raw-file hashes are a placeholder in run.json). Not committed (task instruction), so code SHA pending. Reliability gate: ordinal alpha 0.676 (tentative band). Primary: v3 QWK 0.43 [0.25 to 0.62]; expert-expert QWK 0.70 [0.39 to 0.88]. All outputs labelled agreement with two experts; development cards; exploratory; not validation. Handoff: `docs/context/handoffs/2026-11-26-java-implementer-unanchored-expert-agreement.md`.
- **Update 2026-11-26 (follow-up to the critique, issues 5 and 7; no model or measure change; 403 tests unchanged, no Java touched):** the "drop cards 2+ levels apart" rows and the flag-sensitivity rows (model table and alpha row) moved from committed outputs to gitignored `results/2026-11-26-unanchored-expert-agreement/local-review/` (`.gitignore`: `results/*/local-review/`). Flag-row leak test on committed files only: 53 of 2,035,800 possible seven-card sets reproduce the six reported 23-card QWKs, the true set is among them, one card is in all 53 and 14 in none, so the rows were moved. `card_by_card_consensus_and_models.csv` header fixed (13 fields, quoted comma) in the script and regenerated; every other number is byte- or value-identical. v2 (reference) row kept as a descriptive record, not reported in the paper's expert-agreement results (noted in run.json). Still not committed. Handoff section "Follow-up 2026-11-26".
- **Update 2026-11-27 (Azure lab declared-inputs file; no Java change, nothing committed):** real `declared.json` (schema nhi-lab-declared-v1) written outside the repository (`/Users/vinit.khera/nhi-lab-private/declared.json`) from the register (last changed in 816c7ee) and the Accepted lab rulings. Researcher must still fill three `offset_hours_before_cutoff` values (NHI01, NHI02, NHI10); the unquoted placeholder fails JSON parsing on purpose. Loads with `DeclaredInputs`; lab-shaped pre-parse reproduces intent-card D4.1/D4.3/D6.1/D6.2 on all five. **408 tests pass.** Note: `register_commit` is the 7-character hash because the leak check rejects a 40-character hex run. Handoff `docs/context/handoffs/2026-11-27-java-implementer-lab-declared-file.md`.
- **Update 2026-11-27 (Azure lab scoring after the ruling on unscored observed cells; nothing committed; supersedes the stopped-run entry):** `LabModelRunner` codes observed cells with no accepted scoring rule (scored false, value null) as M, marked in `ruling_coded_m_cells.csv` and card_cells note; lab cards only. 411 tests pass (3 new); v3 60/60 unchanged; intent-card outputs byte-identical. Scored the lab-rules-1.0 extraction (both views, five models, Arm 1 = Arm 2): v3 does not separate the five identities (High-Very high on all in the primary view). Results: `results/2026-11-27-azure-lab-scoring/`. Handoff: `docs/context/handoffs/2026-11-27-java-implementer-lab-scoring-ruling.md`.
- **Update 2026-11-27 (v1 on the Azure lab; nothing committed):** the runner's "v2" column was already v1 (code `models.v2`, X1/shared, the 2026-11-14 configuration); v1 entry point `LabModelRunner$V1Main` writes it under the label v1 in `results/2026-11-27-azure-lab-scoring/v1/` (both views, replay changes, intent cards added after the export). Arm 2 plus-declared Low-High INVESTIGATE on all five; telemetry-only Very low-Very high; replay 8 changes. 412 tests pass (1 new). Five-model outputs not regenerated. The Report 5 model (paper v2) is not scored on the lab. Handoff: `docs/context/handoffs/2026-11-27-java-implementer-lab-v1.md`.

- **Update 2026-11-27 (v2 (reference) = Report 5 model on the Azure lab; nothing committed; added after export):** new `LabReport5Runner` applies the researcher's reverse mapping (D1.2 to D1.2 and D2.4; D3.2 to D3.2 and D3.4; D4.3 dropped; 15 one to one) and the documented migration statuses (inverse of `Report5SignalMerge.toCell`); **416 tests pass** (4 new). Both views: UNRESOLVED on all five cards (HIGH-CRITICAL plus-declared); intent cards: HIGH on all five (separate file). Replay DG7 not run: scored partial ranges (R) have no documented Report 5 status, awaiting the researcher. Folder `results/2026-11-27-azure-lab-scoring/v2-report5/`; handoff `handoffs/2026-11-27-java-implementer-lab-v2-report5.md`.
- **Update 2026-11-27 (lab NHIMG codes exist; NHIMG run on the lab cards):** (a) Note recorded for the research-modeler, who could not update STATE.md: first-pass provisional NHIMG codes for the five lab cards in both views exist (`results/2026-11-27-azure-lab-nhimg/codes/lab_nhimg_codes.csv` and `.md`, rubric v1; coder not blind to the extraction cells, a deviation from P-063(e); hardest calls awaiting the researcher). (b) NHIMG (primary configuration, unchanged code path as for S01-S30) run on those codes in both views, plus an exploratory one-at-a-time sensitivity table and a seven-model table. New class `azure.LabNhimgRunner`, one wiring test `LabNhimgRunnerTest`, two public pass-through methods in `NhimgCardLoader` (no behaviour change). 420 tests pass (419 plus 1). Plus-declared: L01 and L02 High-Critical (HIGH); L06 and L10 Medium-Critical, L07 Medium-High (INVESTIGATE). Added after the export; no pre-export NHIMG prediction. Telemetry-only scores of the six signal models predate the Q145 re-parse and are marked to be re-run. Results: `results/2026-11-27-azure-lab-scoring/nhimg/`. Not committed. Handoff: `docs/context/handoffs/2026-11-27-java-implementer-lab-nhimg-run.md`.
- **Update 2026-11-27 (six signal models re-scored on the Q145 re-parse; nothing committed):** `results/2026-11-27-azure-lab-scoring-q145/`. Plus-declared outputs byte-identical to the earlier scoring; telemetry-only changes only on L01 and L10 (D4.1 S 50 to M by the ruling): privilege-only low end Moderate to Very low, v2 (ref) L10 low end MONITOR_REMEDIATE to LOW; v3, v1, worst case, equal-weight ranges and decisions unchanged. Researcher ruling applied: Report 5 mapping of R to DEGRADED (nominal = low end, explicit interval) in `LabReport5Runner`, DG7 now run for v2 (all UNRESOLVED, HIGH-CRITICAL, no change from base). Final seven-model table: `seven_model_table.md` (NHIMG unchanged). 420 tests pass (one test replaced). Verification, not validation. Handoff `2026-11-27-java-implementer-lab-scoring-q145.md`.
- **Update 2026-11-27 (Q130 correction, lab-rules-1.1, re-parse and re-score; recorded by the main session on 2026-11-28 from the handoffs):**
  - Fix: the Accepted Q130 rule (NHI01 D1.2 = 50) had never been implemented. New rule keys in
    `lab-rules-draft.json`, version lab-rules-1.0 to 1.1; extended to NHI02 by the researcher's later ruling
    (post-export addition). **421 tests pass.** Handoff `2026-11-27-java-implementer-q130-fix.md`.
  - Re-parse `results/2026-11-27-azure-lab-extraction-q130/`; re-score `results/2026-11-27-azure-lab-scoring-q130/`.
    Only cell change against q145: D1.2 on L01 and L02, M to S 50. No range or decision of any signal model changes
    on any card in either view. Ruling-coded M cells: 28 to 26 (plus-declared), 31 to 29 (telemetry only). The
    extraction manifest keeps the older rules status wording (NHI01 only); the cells show NHI02 was applied.
  - NHIMG-based lab scores not re-run: their inputs do not read extraction cells, the raw columns are identical, and
    a re-run on the same codes is byte-identical (`2026-11-27-java-implementer-nhimg-q130-check.md`).
  - NHI02 declared-type check: setting the declared type back to certificate changes no cell or score, only a label
    and one mismatch finding (`2026-11-27-java-implementer-nhi02-declared-type-check.md`).
  - The latest lab run is q130; the paper reports it and the seven-model analysis on it.
- **Update 2026-11-27 (incident-pattern floor check; exploratory, post hoc; recorded by the main session on 2026-11-28):**
  `scripts/incident_pattern_floor_check.py`, `results/2026-11-27-incident-pattern-floor-check/`. Primary set: the
  22-card breach-analogue tag (plan section 12.2; researcher ruling). Misses (lowest end below High) of 22: v3 9,
  NHIMG-based 11, v1 22, equal-weight 22, privilege only 15, worst case 0; consensus below High on 2 (S07, S09).
  Reconciliation 12/12. No Java change. Handoff `2026-11-27-java-implementer-incident-floor-check.md`.
- **Commit status (2026-11-28, fact):** the lab scoring, q145 and NHIMG lab folders are in `39c82ed`; the q130
  extraction and scoring folders and the floor check are in `9018255`. Earlier "not committed" notes for those
  folders are superseded. `results/2026-11-26-unanchored-expert-agreement/` (with its script) committed as
  `05b8280` on the researcher's instruction (2026-11-28); `local-review/` stays gitignored.
- **Update 2026-11-28 (v2 (reference) on the v3 inputs; post hoc, exploratory; recorded by the main session):**
  `results/2026-11-28-v2-on-v3-inputs/`, new `V2RefOnV3Inputs` and test; **430 tests pass**; v3 60/60. Committed
  `18063ab`. Same inputs via F17/F18: v2 missing decision changed 28% (own policy) / 29% (shared), against 82% on its
  own data; lowest-end QWK 0.46 against v3 0.43 (paired +0.03 [-0.12, 0.15]). Card-level check (main session):
  same lowest level on 21/30; of 9 differences, v2 higher and closer on 8 (risk matrix at low impact 6, permission
  depth as likelihood 2), v3 on 1. Critic verified (`docs/critique/2026-11-28-critique-v2-on-v3-inputs.md`). Handoff
  `2026-11-28-java-implementer-v2-on-v3-inputs.md`.
- **Update 2026-12-05 (behavior recode rerun; POST HOC input recoding made after results existed; researcher ruling Q154 option 2 plus same-day consistency ruling; exploratory; verification, not validation; nothing committed):**
  - Input data only. `scenarios_v3_signals_v2.json`: D3.1-D3.3 on S05, S17, S22, S24 (both arms) assumed normal to missing (24 cells). `nhimg_card_codes_first_pass_v2.json`: usage set to unknown on S05 (was 2p), S17 (was 4), S22 (was 2p); S24 already unknown. No model rule, parameter or default changed; no main Java changed.
  - **442 tests pass** (441 + 1 new; five expected-value tests updated). v3 Java = Python reference 60/60 on the recoded data and on perturbation counts and totals; coverage-completion cross-check ALL MATCH (21,208 rows). The pre-recode contract file `scenarios_v3_signals.json` and the reference pack are unchanged (Python `--check` all match); this is a deviation from the brief ("start with both files") reported for the researcher's decision.
  - v3 effect: only S24 changes (Moderate to Moderate-High, gap false to true); S05, S22, S17 unchanged. v3 resolves 11 of 30 (was 12), flagged 19 (was 18). Equal-weight S17 MONITOR_REMEDIATE to INVESTIGATE; worst case S24 INVESTIGATE to HIGH.
  - Every reported run rerun (baselines, v3 detail, coverage completion, Report 5 protocol, swap runs, pattern tables, anchored and unanchored expert agreement, floor check, v2 on v3 inputs, v2 MSE and assumed-to-missing, S29-as-gap sensitivity). Results `results/2026-12-05-behavior-recode/` (run.json, before_after/, `paper_numbers_before_after.csv`). Base HEAD f1ce20c, tree dirty.
  - Tooling note: `run-three-model-java.sh`, `run-coverage-completion-java.sh`, `run-report5-all-models-java.sh` do not compile since 2026-11-28 (V2RefOnV3Inputs needs the azure package); runners were run from `target/classes` instead.
  - Handoff `2026-12-05-java-implementer-behavior-recode.md` (figure-by-figure old to new list).
- **Update 2026-12-05 (7-card scope; supersedes the 4-card entry above; POST HOC; researcher rulings Q154, Q155; nothing committed):** behavior signals D3.1-D3.3 missing on S02, S05, S08, S17, S21, S22, S24 in both scenario files (the old contract file `scenarios_v3_signals.json` is now synced too); NHIMG usage unknown on S02, S05, S17, S21, S22 (S24 already; **S08 left at 7, it rests on the stated ended contract; researcher to decide**). Reference pack regenerated from the unchanged reference code (Python `--check` all match; eligible 15; 41/70, 26/70, 26/123). **442 tests pass.** Wrappers `run-three-model-java.sh`, `run-coverage-completion-java.sh`, `run-report5-all-models-java.sh` fixed (azure-dependent sources skipped) and used for all Java steps; v2-on-v3 script assertions restored; before/after diff row-keyed. Results `results/2026-12-05-behavior-recode-7cards/` (4-card folder kept, marked SUPERSEDED). v3 changes only on S24 (Moderate to Moderate-High, gap on); v3 resolves 11, flagged 19. Two-extremes coding sensitivity (post hoc): `results/2026-12-05-two-extremes-coding/`. Base HEAD f1ce20c, tree dirty. Handoff addendum 2 in `2026-12-05-java-implementer-behavior-recode.md`.
- **Update 2026-12-05 (FINAL: 10-card scope, NHIMG usage codes restored; supersedes the 4-card and 7-card entries above; POST HOC; nothing committed):** D3.1-D3.3 missing (A to M) on S02, S03, S05, S08, S17, S19, S21, S22, S24, S30 in both scenario files; NHIMG usage codes at their original values in both files (P-085; status notes only: reviewed by the researcher, no codes changed; known difference S04 exposure 7 vs 7p). Reference pack regenerated from the unchanged reference code (Python `--check` all match; eligible 14; 37/65, 24/65, 24/113). **442 tests pass.** Wrappers fixed and used; v2-on-v3 assertions restored; row-keyed before/after diff. Results `results/2026-12-05-behavior-recode-10cards/` (4-card and 7-card folders kept, SUPERSEDED); `nhimg_equality_check.txt`: every NHIMG-only figure equals the original (only the Report 5 Arm 1 complete/gap split and v3-involving pairings differ). v3 changes on S03 and S24 only (gap on); resolved 10, flagged 20. Two-extremes coding rebuilt: `results/2026-12-05-two-extremes-coding/` (NHIMG counts 9/15/15/0). Base HEAD f1ce20c, tree dirty. Handoff addendum 3.
- **Update 2026-12-05 (FINAL: 11-card scope, S23 added; supersedes the 10-card entry above; POST HOC; nothing committed):** D3.1-D3.3 missing on S02, S03, S05, S08, S17, S19, S21, S22, S23, S24, S30 in both scenario files (66 cells per file against the original); NHIMG files at their original usage codes. Contract regenerated (`--check` all match; eligible 14). **442 tests pass.** Results `results/2026-12-05-behavior-recode-11cards/` (earlier folders SUPERSEDED); `paper_figures_changed.md` and `figures_11_vs_10.md` are generated from saved outputs by script. NHIMG-only figures equal the original. Two-extremes rebuilt. Base HEAD f1ce20c, tree dirty. Handoff addendum 4.
- **Update 2026-12-06 (new Holm set; POST HOC by researcher decision, P-092; nothing committed):** `results/2026-12-06-holm-set-v2/`: Holm over NHIMG-based, equal-weight, privilege only, worst case, v2 (reference) on v3 inputs (v1 out, unadjusted for appendix), primary and four sensitivity rows, unanchored-run method unchanged. Raw p of the four unchanged comparisons reproduce (79 checks, 0 mismatches); NHIMG-based Holm p 0.0456 to 0.0684 (no longer rejects). No Java changed; no test run (tests unchanged, 442 from the last run). Handoff `2026-12-06-java-implementer-holm-set-v2.md`.
- **Update 2026-12-06 (NHIMG-based model on the five Azure intent cards; POST HOC, P-092 item 3; nothing committed):** `LabNhimgRunner` accepts view `intent` (input path only; export outputs byte-identical); test `intentViewIsRead` added; 443 tests pass. Scoring in `results/2026-12-06-azure-lab-nhimg-intent/scoring/`, labelled "coded after the export, AI first pass; not a pre-export prediction; codes pending researcher review (Q163)". Handoff `2026-12-06-java-implementer-holm-set-v2.md` (section added).

## Latest critique (owner: independent-critic)
- **2026-12-06: final readiness review of `main.docx`** (`docs/critique/2026-12-06-critique-final-readiness.md`).
  - **Readiness:** 58% now (science 68, presentation 64, compliance and integrity 30; weights 50/25/25); about 77% after the blocking fixes.
  - **Blocking:**
    - (B1) the shared-employer disclosure and the "Coding after results" limitation are in HEAD `ba13fe8` but gone from the working copy (untracked removal, no ruling);
    - (B2) 174/167 tracked changes and 108 comments (62 open); a corporate account ID in `people.xml`; stale "Seven Risk Models" title;
    - (B3) P-092 Proposed, Q163 open, and Table XV "Predicted" not marked post-export for NHIMG and v2;
    - (B4) 11 references lack access dates, [28]/[29] order, missing years;
    - (B5) Holm and lab runs untracked, `run.json` "NOT committed", A-A ends in a dangling colon;
    - (B6) abstract 345 words, body at the 12-page limit (check in PDF).
  - **Numbers:** all recomputed with independent code and matching, except the abstract: blur range 9–31% vs Table IX 8–31%; "softened into investigate" (9 of 29 are CRIT→HIGH); "for every model" true only on resolved cards; 70% = 7/10, which was 7/12 before the post hoc recode.
  - **Resolved:** table-checks items 1, 2, 3 and 7.
  - **Partly resolved:** professor-review items 1, 2, 5 and 9.
  - **Regressed:** professor-review item 3.
  - **Still open:** professor-review items 4, 6, 7, 8 and 10.
  - **Added:** P-093, P-094 and Q164.
- **2026-12-06: figure checks for Tables IX–XV and V-C** (`docs/critique/2026-12-06-critique-table-checks.md`). Every checked cell in Tables IX (except v2 own data), X, XI, XII and XIII matches the final outputs.
  - Supplied: the worst-case blurred cell, 8% (9, 0); a v2 (same inputs, shared) Table X row (missing 7, 23; HIGH→INV 16, MON→INV 7, CRIT→INV 5, CRIT→HIGH 2; wrong 21, 17); tau-b and AC2 for all six models (v2: 0.55 [0.30, 0.73] and 0.85 [0.75, 0.93]); floor and exact-category sizes per model; per-category change counts for every model.
  - v2's lab decisions under the shared policy are HIGH on all five identities (gap flag in the telemetry-plus-declared view; none on the intent cards). This is derived, not a saved run.
  - Wording: on S29 the floor set raises the decision to INVESTIGATE, and 5 of the 9 kept decisions carry a gap flag. The caption's n differs from the blurred and wrong-value n.
  - The v2 figures in Table XII and P503 are under the shared policy, as labelled.
- **2026-12-06: professor-style review of `main.docx` (all tracked changes accepted)** (`docs/critique/2026-12-06-critique-professor-review.md`). Verdict: careful, honest, reproducible; held back because the two headline results are largely consequences of the design. Top items:
  - (1) the RQ1 "direction, not rate" result is deductive: 103/103 missing-fact decision changes (v3, v1, EW, privilege only) follow the start-position rule under the shared policy;
  - (2) the RQ3 wins are against comparators that cannot reach High (EW lowest level never above Low; consensus High/VH on 26/30); there is no difference against worst case, v2 or (robustly) NHIMG;
  - (3) the paper does not state the direction of the post hoc recode: the abstract's 70% was 58% (7/12) before it;
  - (4) v3's design rules are untested (comment 45 unapplied), yet V-G points at the matrix;
  - (5) RQ2 rests only on the 10 resolved cards;
  - (6) V-E and VII rest on a shift test that departed from its plan.
  - Also: ethics statement and "personal" tenant (opinion), missing-data literature, abstract 338 words, body near or over 12 pages, stale `run.json` commit field.
  - All spot-checked numbers match the saved outputs.
  - Resolved: the related work, the comment fixes listed in section 3 of the critique, 2026-12-05 R2b (AI-use dates) and B1.
  - Added: P-090 and P-091; Q161 and Q162.
- First critique (pre-agent) ranked C1–C13 and D1–D8. Top items: verification vs
  validation; circularity of scenarios, drafts, labels and model; downgrade-only
  disagreements; INVESTIGATE minimum absorbing uncertainty; 71% assumed-normal inputs;
  rules fitted to the development set; no inferential statistics; no baselines.
- 2026-11-11: correction to D2 (S29) in `docs/critique/2026-11-11-critique-correction-S29.md`.
  The D2 wording "privilege creep, no review in 2 years" is not on the card. S29 is a messaging
  service with nonexportable keys: it is granted cryptographic operations and needs config
  reads. The sensitivity point holds but was overstated. D4.3 at 50 gives INVESTIGATE, not
  High; the partial range [25, 100] gives an INVESTIGATE gap with upper bound High. New points:
  the grant does not contain the stated need, and the S29 signals-file title ("Key Material
  Extraction Overreach") suggests the card was rewritten after Report 5.
- **2026-11-13: three-model build and unknown-rule swap reviewed** (`docs/critique/2026-11-13-critique-three-model-and-swap.md`; output-dependent detail in `...-OUTPUT-DETAIL.md`, which the researcher should not open before finishing their coding). 10 points: 2 High, 5 Medium, 3 Low.
  - Top items: (1) the swap is not a common-rule test, and NHIMG N-S3, the variant matching v3's swapped rule, is omitted from the swap runs; (2) the NHIMG primary's unknown low value (3) can exceed a legitimate completion, so its range is not a bound; (3) driver text and damage-floor flag disagree in swap outputs (a spec-level ambiguity, implemented as written); (4) override flags fixed under perturbation and no-op pairs counted; (5) the swap leaves the assumed-normal vs unknown convention untouched.
  - Verified independently: v3 swap baseline 60/60 rows; run 2 equals N-S2; recorded hashes; reference `--check`. Not independently verified: NHIMG, weighted-average and perturbation rows (cross-checks are by the implementing agent).
  - Earlier items: C8 resolved in the implementation (common protocol on all 30); P-001 baselines built; C1 partly resolved (new runs say "verification"; legacy names remain, P-006 Proposed); C2 open and extended to the AI first-pass NHIMG codes; C7 open (no bootstrap code).
  - Proposed P-045 to P-047; questions Q46 to Q48.
  - **Addendum (second pass, same date):** `docs/critique/2026-11-13-critique-three-model-and-swap-addendum.md` (sections 3 and 4 contain model output; researcher not to open before finishing their coding). Independently recomputed or reproduced: all three runs byte-identical when rebuilt from current code; 220 tests pass on a clean copy; v3, weighted-average, B1 and B3 decision counts; v3 perturbation contract totals. Not independently implemented: the NHIMG factor means and impact rule. New points: swap runs differ greatly in strength (A1); weighted-average model cannot reach High on S01-S30 (A2); N-S2 mislabelled in nhimg-model.md (A4); stale code hashes in the first-pass run record (A5). Question Q49 added; no new decision proposal.
- **2026-11-13 (late): expert-agreement analysis and Q48 spot-check** (`docs/critique/2026-11-13-critique-expert-agreement-and-q48.md`; contains output, by researcher consent; participants not named). 10 points: 3 High, 3 Medium, 4 Low.
  - **Reproduces:** every headline number in the implementer's handoff (own pure-Python code, not `analysis.py`): v3 Arm 2 0.945, NHIMG-based 0.486, privilege-only 0.526, weighted-average 0.155, worst-case 0.008, expert-expert 0.972; weighted-average tau-b 0.704; gap match 83/83/72/48%; partial vs full; displayed = drafts 88/90. Hashes in run.json match.
  - **Top items:** (1) expert "risk" and "action" are computed by the tool with v3's matrix, floor and range logic from the components (102/102 rows), so H1/H2 and every baseline comparison score models against v3's aggregation; (2) `review_drafts.json` is a hand-written, v3-aligned draft (inside v3 Arm 2 component ranges 90/90; derived risk low end = v3's on 30/30) and experts mostly kept it; where either departed, they disagreed 13/13 times; (3) collection before tool/ethics clearance and before freeze; loss of coder blinding; participant names in repo documents.
  - Medium: the lowest-end reading of expert ranges decides baseline order (worst-case 0.01 vs 0.67 under the Q31-style reading); one-NEI exclusion and card-level H4 depart from recorded rulings (small effect); the 5-card partial/full interval is a degenerate bootstrap and descriptive only under Q33.
  - **Q48:** NHIMG 240/240 baseline rows, weighted-average 540/540, all 7,163 first-pass and 4,262 swap perturbation rows match on levels, decisions and gaps (ranks not checked).
  - Earlier items: C2 open and now shown in the expert data; C7 partly resolved (bootstrap implemented and reproduced); item 6 of the three-model critique (commit/tag before opening responses) not met; Q48 resolved for the fields checked.
  - Proposed P-048 to P-050; questions Q50 to Q53.
- **2026-11-14: coverage-completion run and v2 expert agreement reviewed** (`docs/critique/2026-11-14-critique-coverage-completion.md`; contains output, researcher not to open before finishing their coding; no participants named). 10 points: 2 High, 5 Medium, 3 Low.
  - **Reproduces (own code, not the implementer's Python):** v2 baseline 180/180; all 20,307 signal-model and 1,361 NHIMG perturbation rows, including ranks and T/NO/NA/DG status (status follows from inputs); 872/872 T-only summaries; MSE 1,440/1,440 card results and 1,016/1,016 rate rows; v3 Arm 1 MSE 64/64 against the original; sampled bootstrap intervals; every handoff headline rate; v2 expert figures (risk QWK 0.18, queue tau-b -0.13). v2 engine unmodified; all run.json hashes match. Not done: Java rebuild (permission denied).
  - **Top items:** (1) "D6 highest per-dimension rate across models" holds clearly only for v3: on a common card set D6 ties with other dimensions in v2, B3 and NHIMG, and the changes go in opposite directions (v3 and NHIMG down to INVESTIGATE; weighted-average and v2 up); (2) MSE "D6 essential" is mostly built in (eligible cards all have D6 evidenced; near-saturated sets; NHIMG 3 cards, 2 decided by an override); (3) give the NHIMG before/after split as counts (relabelling changes the denominator, the flag rule the numerator); (4) v2 queue tau-b -0.13 comes from the upper-bound-first rank key, not from ties; (5) the MSE denominator reading departs from "evidenced".
  - Readings: B3 F4a DG can be narrowed by an input condition (R11 cards); V2-14 table wrong, rule right; exact rank key right; asymmetric flag rule defensible but a choice; D-c identical to D-a on every row.
  - Earlier items: three-model item 4 and Q38/Q42a resolved; Q48 resolved for signal models (NHIMG ranks open); C4 open and now central; commit/tag and Q51 open.
  - Proposed P-058 to P-061; questions Q61 to Q64.
- **2026-11-14 (later): Arm 1 coding rule checked before the Report 5 protocol runs on all 30 cards** (`docs/critique/2026-11-14-critique-arm1-coding-rule.md`; card text and input codes only, no model output; no participants named). 9 points: 3 High, 4 Medium, 2 Low.
  - **Recomputed:** Arm 1 has 362 A, 100 S, 14 S0, 28 M, 3 R and 3 NA cells, with 31 M/R cells on 16 cards. These match the task list, except that S05 D6.1 and S21 D6.1 are R, not M. All 510 cells were read against `review_cards.json`.
  - **Top items:** (1) the rule as stated is not the rule the data follow: all M/R cells are in D4.1, D5.2, D6.1, D6.2 or D4.3, while 19 A cells (mostly "credential mechanism not specified" in D1.1) quote explicit "not specified" wording; (2) applied literally, it would move 9 of the 14 complete cards into the gap set (about 24 gap and 6 complete), but only 1 of the 16 gap cards (S29) would change; (3) "Access needed: Not stated" is A on 17 cards by the spec's Arm 1 definition, an exception the stated rule leaves out. 28 of 31 M/R cells are consistent; S19 D6.1, S21 D6.1 and S29 D4.3 are unclear. Inconsistent pairs: S06/S08 owner, S16/S20 inventory, S21/S22 against S02/S05/S07 permissions; S23 D4.1 is A against a stated "high-privilege".
  - Earlier items: C5 (assumed normal) still open and sharpened; S29 correction still open; nothing resolved.
  - Proposed P-065 to P-066; questions Q85 to Q87.
- **2026-11-14 (latest): final coding rule v2 and the 35-cell list checked before applying** (`docs/critique/2026-11-14-critique-coding-rule-v2-final.md`; card text and codes only, no model output; no participants named). Verdict: **needs fixes**.
  - **Reproduces:** all 35 listed cells, from the written tests and the rulings; old codes match in both arms; the arms differ only in the 17 "Not stated" D4.3 cells, which are untouched; the R11 precondition holds on S04 only. With S16 the final counts are **Arm 1 345/97/12/46/7/3 and Arm 2 328/97/12/63/7/3 (A/S/S0/M/R/NA); evidenced 109**. The document still shows 344/98 and 110. Complete cards: Arm 1 S01 S03 S06 S10 S18 S24; Arm 2 S06 S10. S16 changes neither list.
  - **Top items:**
    1. S01 and S29 are the same kind of sentence, coded opposite ways. Only the word "inventory" separates them, and the AI label coder read them the other way round.
    2. Under T3 as written, S02, S08 and S15 D6.2 (M) would be A.
    3. S28 D6.2 ("exact volume") and the S26 network route were ruled "no change" without a written test.
    4. The section 0.4 claim that "two cells change a value" is wrong: 30 of 35 change a bound.
    5. The disclosure and reconciliation text are inaccurate in places (19 cells are not all credential/exposure; 5 supported cells change, not 2; S29 and S28 are missing from the label departures).
  - Resolved from the 2026-11-14 Arm 1 critique: items 3, 6, 7, the S19 and S21 parts of item 4, and pairs S06/S08, S16/S20, S21-S22. S29 D4.3 partly resolved. The blind second coder (P-066) is still open. Questions Q109-Q112 added.
- **2026-11-14 (recheck): apply-ready rule v2, 38-cell list** (`docs/critique/2026-11-14-critique-coding-rule-v2-apply-ready.md`). **Ready to apply as listed**: all 38 old/new codes, 16 kept cells, counts (348/99/12/43/5/3 and 331/99/12/60/5/3; evidenced 111; complete 7 and 3; R11 S04 only), the disclosure numbers and the label cross-tab reproduce with the critic's own script. Top items: (1) S23 D4.1 R [50, 100] is the only R cell with no unknown phrase naming its signal, which rule (2) needs; researcher sentence or recode needed (Q113); (2) T4b needs a "0-anchor facts are not stated values" clause (S19 D1.1); (3)-(5) editorial (Arm 2 has 7 complete-to-gap cards, not 8; S01 quote; "restoration" given two reasons; S26 AG quote). All items of the previous critique are resolved except item 9 (ruled, reason opinion), P-066 and C5.
- **2026-11-14 (latest): coding-rule v2 re-run verified** (`docs/critique/2026-11-14-critique-coding-rule-v2-rerun.md`;
  contains model output and agreement figures, not for the blind second coder; no participants named). **Every
  requested figure reproduces** with the critic's own code:
  - data: 38 cells, counts, guide-based S04 only;
  - 330/330 baseline rows and the decision-change lists;
  - every stress-test row (20,132 signal-model and 1,312 guide-based), 872 summaries, and the Q67 rule and old-data
    diff;
  - 4,210 + 382 Report 5 rows and the 48/67, 28/67, 26/116 figures;
  - all QWK figures, with no names in any output.

  No headline number is wrong. Top items:
  1. The Report 5 "missing/degraded sensitive" cells on all 30 cards are mostly sensitive by construction
     (guide-based: 92 of 98; v3: 45 of 93). Lead with point-baseline rows instead (v3 48/67).
  2. S29 is the only v3 decision change. v3 label agreement falls to 20/30 (Arm 1) and 19/30 (Arm 2); the plan still
     cites 21/30.
  3. v3 upper-end and decision QWK rose after a recode ruled with the expert data seen (Arm 2: 0.65 to 0.80; 0.85 to
     0.89). Do not say worst case "improved" (0.11, interval [-0.07, 0.33]).
  4. The before/after note gives the wrong cause for worst case's two down-moves (they are S23 and S29).
  5. Worst-case degraded S04 rows are degenerate in fact.
  6. The G5 change is real, not a bootstrap artefact (v2 0.21 to 0.07; same at B 2,000 and 10,000).

  Resolved: apply-ready items 1-3; commit/tag before runs. Open: P-066, C5, C2. Proposed P-071 and P-072; questions
  Q125 and Q126.
- **2026-11-15: 33-slide presentation reviewed** (`docs/critique/2026-11-15-critique-presentation.md`; contains output;
  no participant named). Both main-session number sets reproduce with the critic's own code: the point-baseline split
  (v3 28/67, guide 2/13, v1 14/68, equal-weight 7/77, privilege 26/31), and v3 against the experts (lowest level 25/29,
  decision 25/29, range vs gap 25/29 under the "either expert" rule (24/29 under the primary rule), and the level
  distributions). Top items:
  1. On 5 of the 6 differing cards both experts kept every displayed draft value. S04 is a 1-1 split rounded up, and
     S05 and S21 come from the tool showing damage as "?".
  2. "Pre-registered analysis plan" is false (the plan is a draft).
  3. The unknown-rule swap slide is stale: the v3 swap now reaches 16 and 25 cards and still changes 0 decisions.
  4. "Two or three facts hold most priorities" applies to 13 resolved cards, with assumed-normal inputs fixed.

  Self-correction: the 2026-11-13 "drafts-derived low end = v3 on 30/30" fails for the displayed values on S05 and
  S21. Resolved in the deck: rerun items 1, 2 and 5; item 3 partly. Proposed P-073 and P-074; questions Q127 and Q128.
- **2026-11-15 (recheck): rewritten 25+5-slide deck** (`docs/critique/2026-11-15-critique-presentation-recheck.md`).
  All High and Medium fixes are applied. H3 (finding1) and M5 (models-vs-experts) are partly applied. Every new number
  reproduces with the critic's own code: S04 codes, outputs and test; swap reach 21/16 and 38/25; F3b; 76/87 and 86/90;
  the direction split; the S29 lines. **Ready after five small text fixes:**
  1. models-vs-experts: worst case's lowest-level kappa moves 0.11 to 0.05 with S29 as a gap card, so it is not
     "unchanged".
  2. finding1 notes: the swap changes risk levels on 2 cards (S11, S15), not 3.
  3. finding1 notes: "3 of 2,876 rows" are decision changes.
  4. finding1 headline: "only flags" should read "only risk ranges" (self-correction).
  5. experiment-flow step 3 order.

  Rerun item 3 is now resolved.
- **2026-11-15 (final): takeaway blocks, drivers-all, eval-read** (`docs/critique/2026-11-15-critique-presentation-takeaways.md`).
  Every number reproduces with the critic's own code:
  - all drivers-all cells and directions (v3 36 down / 9 up; v1 2/41; equal-weight 7/17; worst case 9/21);
  - eval-read;
  - all percentage conversions;
  - all 14 takeaway blocks.

  **Do not lock yet. Six text fixes:**
  1. drivers-all headline: "every signal model" is false for guide-based and privilege only, holds by count only,
     and is a cross-model superlative.
  2. drivers-all: the guide-based bold should be on capability 18/86, and the footer should say critic-checked.
  3. v3-vs-experts: S15, the "22 others" count and the range/gap counts left the slide.
  4. models-vs-experts: the kappa explanation and the S29 line left the slide.
  5. signal-story: 348/510 is on a different base from the slide.
  6. finding1: 6 gap cards per arm are at High, so the mechanism needs "mainly" (self-correction).

  Layout risk (estimated): summary, disclosures, learnings and example-s04 may overflow.

  Recheck fixes 2-5 are applied. Fix 1 is in the notes only (see item 4).
- **2026-11-15 (latest): Arm 2 switch and model-set consistency** (`docs/critique/2026-11-15-critique-arm2-switch.md`).
  Every Arm 2 figure and every Arm 1 side-check note reproduces with the critic's own code. That covers
  `report5_rows.csv` for both the primary and S29 runs, `mse_cards.csv`, the data files and v3_baseline. No Arm 1
  figure is shown as primary, the disclosure is present, and the summary layout edit is kept. **Do not lock yet.
  Five text and order fixes:**
  1. eval-all: v2 moves to a separated last reference column; row 1 becomes "certainty, not accuracy"; add a
     reading line.
  2. One model-set rule (six compared models plus v2 as a reference) on models, models-vs-experts (rule order, not
     kappa order), drivers-all (footer stating why v2 is absent; no row), finding2, experiment-flow and cover.
  3. The eval-all closing line and the eval-read title: v1 (77%) is now above v3 (72%) on missing.
  4. Three "not yet critic-checked" notes.
  5. The viewer copy is still on Arm 1.
- **2026-11-15 (tradeoffs and model-fit; three rewordings)** (`docs/critique/2026-11-15-critique-tradeoffs.md`). Every
  number reproduces with the critic's own code, except that the rank correlation is 0.63-0.70, not 0.65-0.71. **Not fine
  yet:**
  1. The tradeoffs takeaway "only model that both surfaces severe risk and flags what it does not know" is false.
     Guide-based surfaces 11 and flags all 27 of its ranges, and every model flags each range it gives.
  2. Several marks are inconsistent in v3's favour: privilege only 18 ranges ● against v3's 18 ✓; privilege only 43%
     false reassurance ● against v3's 31% ✗; worst case ● against v1 ✓.
  3. The headline "every model does something well" contradicts the grid.
  4. The eval-read title "moves on most tests" holds only for missing evidence.

  Finding2 is fine. Layout: tradeoffs overlaps the footer if the viewer does not reset margins. (agreed with the researcher)
- **2026-11-15 (MSE slides and four edits)** (`docs/critique/2026-11-15-critique-mse-slides.md`). Every number reproduces,
  including the critic's own v3 search with the reference code. **Not fine yet:**
  1. "The 2-3 facts hold only because the rest is assumed normal" is wrong for the floor. The floor holds whatever
     the other inputs are. What rests on assumptions is the level being held. The "about 8" is a 3.1 / 14-15 split.
     This corrects the critic's own 15 Nov wording (P-075).
  2. The mse body needs the selection caveat beside "12 of 12 ... verify first".
  3. "Keeps its action" holds on 11 of 12 (S29 becomes Investigate).
  4. Smaller fixes: "on these cards", counts only for N = 3, S09 partly known fact, question notes.
  Selection item of 14 Nov: partly resolved.
- **2026-11-25 (latest): card-text check for the unanchored round** (`docs/critique/2026-11-25-critique-card-text-check.md`;
  no rating file opened or read; input codes only, no model output). The rating tool showed the **Report 5 scenario
  descriptions** (exact on 18/30; the other 12 had the score annotations removed), not `review_cards.json`.
  Classes: **1 same (S29), 1 minor (S01), 28 material**. Of the 28, 14 differ in a fact (S03 S06 S09 S10 S12 S13 S14 S16
  S18 S22 S23 S24 S25 S26) and 14 only in explicit-unknown wording (M or R codes that would become A under rule (3)).
  Top items:
  1. The comparison with card-coded inputs is not like-for-like, and the item 0 leave-out sensitivity would leave 2 cards.
  2. Models had tiers, recovery times, permission bounds and "verified" isolation facts that the experts did not see.
  3. Experts saw events stated as not established on the cards (S24 token forwarded, S14 active deletion, S12
     malicious injection, S26 direct path).
  4. Action and scoring cues remain (S02 and S22 "investigation"; S13; S23).
  5. Plan section 6 (change from the anchored round) is confounded by the text change.

  Earlier: the 2026-11-11 "card rewritten after Report 5" point is confirmed and widened; circularity is still open;
  Q141 is partly answered (order fixed). Proposed P-078 and P-079; questions Q143 and Q144.
- **2026-11-26 (latest): unanchored expert round, headline numbers verified** (`docs/critique/2026-11-26-critique-unanchored-expert-agreement.md`;
  contains model output and agreement figures, no per-expert per-card value, the 2+ gap card not named).
  - **Reproduces, with the critic's own code:**
    - every headline point estimate at 2 decimals: v3 0.43, Guide-based 0.26, v1 0.05, Equal-weight average 0.04,
      Privilege only 0.18, Worst case 0.46, v2 (reference) 0.71, expert-expert 0.70, alpha 0.676, C1 -0.28, and the
      C2 pattern;
    - the side comparisons, the flag, tie and drop-2+ sensitivities, and the card-by-card file (0 mismatches);
    - the 15 input hashes.
    - Interval ends agree to within 0.01 (seed).
  - **Top items:**
    1. The v2 (reference) row equals the Report 5 labels on 29/29 cards and is the only row coded from the text the
       experts read. It should not stand beside v3 as a model.
    2. Worst case (= v3's upper end) scores above v3's lowest end. v3 is below the consensus on 18/30 cards and above
       it on 0/30.
    3. With ties to the lower level, v3 scores 0.60 and C1 -0.11.
    4. v3 beating Guide-based fails in 3 of 6 sensitivity and side sets.
    5. The drop-2+ row identifies the 2+ gap card by inference.
    6. alpha passes by 0.009, and the bootstrap share below 0.667 is 0.47.
    7. The card-by-card CSV header is misaligned (14 header fields against 13 data fields).
  - Resolved for this round: the anchoring items 1 and 2 of 2026-11-13, and plan committed before the extract.
    Card-text critique: partly resolved. Proposals are in the critique file only (not in DECISIONS.md, per task).
- **2026-11-27: lab fact cards for the guide-based coding** (`docs/critique/2026-11-27-critique-lab-fact-cards.md`; card text against extraction output; no model output used). All 10 card-views fail on wording, but every numeric value matches the source (BASE and telemetry-only CSV rows equal the JSONs, 85/85 each; hashes match the README).
  - Top items: (1) the telemetry-only L01, L02 and L10 cards keep "data is sensitive" from the catalog record, which carries declared sensitivity (2026-11-26 item 3, still open; ruling R1); (2) "SQL logs: not in the export" is false on all cards (15 rows, last record 50 hours before the cutoff, so not covered); (3) L10's agent label comes from the declared type, not the directory (ruling R2); (4) telemetry-only action lists are inconsistent (L07 states "read", the others "not specified in the export", which is false) (ruling R3); (5) the under-one-day sign-in windows and L07's "at least 0 days" can read as dormancy; (6) rotation is "not read", not "not observed".
  - Resolved: 2026-11-26 items 1 and 2, in the extraction output. Still open: item 3.
  - Proposed P-080; questions Q145 to Q148.
- **2026-11-27 (latest): lab fact cards re-checked after the corrections and the Q145-Q148 rulings** (re-check section appended to `docs/critique/2026-11-27-critique-lab-fact-cards.md`; no model output used). Both views **FAIL on text only**. Hashes match the README; every other fact matches the BASE and DG9 rows; no leakage; no absent-as-normal wording.
  - Required: (RC1) "catalog check taken 6 hours before the cutoff" (L01, L02, L10, both views) is wrong. The raw offset is -6, so the check ran about 6 hours after the cutoff. (RC2) The telemetry-only preamble still says action lists are absent, which contradicts Q147. Recommended: the role-action source label (lab rule-set table, not a role definition), the plus-view "catalog query flags" wording, and the preamble and L10 heading.
  - Resolved: S1, S2, S3(a) (by Q148), S3(b), S3(c), #3, #5, #8, #9, #10, #11, T4; T1 to T3 superseded by Q147; Q145, Q146 and Q148 applied; Q147 applied in the card bodies. Not applied: the #1 "if kept" wording. Self-critique: the first pass missed RC1. Results folders are still uncommitted.
- **2026-11-27 (latest): 13 sentences the research-modeler flagged as uncertain in the expert-round sections** (`docs/critique/2026-11-27-critique-unsure-sentences.md`; summary figures only, no raw ratings opened). Verdicts: 5 fine (8 to 12), 5 fix wording (1, 3, 4, 5, 6), 3 need a researcher ruling (2, 7, 13); no wrong number found. None conflicts with Table 5a or 5b.
  - Top items: (1) the paper never says that the rating tool showed the earlier scenario text, whose facts differ from the model inputs on 14 of 30 cards (DECISIONS 2026-11-26). Without those cards, v3 minus NHIMG-based is +0.05, Holm p 1.00. This bears on E1 "met". (2) "No evidence of a difference" also covers the breach-analogue groups, which have no interval. (3) The 47% alpha share rests on the critic's uncommitted script. (4) The consent sentence is gone from 2.5. (5) "No anchor in this round" overstates, given the earlier drafts.
  - Confirmed: 26/30 inside the range for v3 and for NHIMG-based; worst case 13/30 against v3 12/30 exact; alpha 0.009 above the gate.
  - Question Q151 added; no new decision proposal.
- **2026-11-27: lab section and new paper sections** (`docs/critique/2026-11-27-critique-lab-and-new-sections.md`;
  recorded by the main session on 2026-11-28 from the critic's handoff). Every headline lab number verified (85 cells;
  Table 7; replays; Table 5a counts).
  - Top items: (1) "disclosed as funding" contradicted the no-funding ruling; (2) the floor check used a post-hoc
    19-card set instead of the pre-specified 22-card tag, and judged models with nhimg.org material; (3) wrong
    cross-reference and unverified breach examples; (4) Limits said v3 has "weights" and named ATT&CK and KEV as
    sources; (5) "IP empty on every sign-in row" wrong for NHI07; (6) NHI02's corrected declared type missing from
    section 2.8; (7) "as the pre-export prediction said" only partly true.
  - Follow-up: an addendum re-checked the paper's lab numbers against lab-rules-1.1 (q130). Critic questions Q-C1 to
    Q-C5 and re-check items R1-R6 closed; R7 and R8 need no action (researcher, 2026-11-28).
- **2026-11-28: final critic pass over the whole paper** (`docs/critique/2026-11-28-critique-final-paper.md`;
  recorded by the main session). Every number recomputed from saved results matches; no arithmetic error. Measures
  needing per-expert ratings were checked against saved outputs only. Standing constraints and references hold.
  Must-fix 3, should-fix 6, minor 6. Must-fix: (1) Limits says v3's lead over NHIMG-based "is not rejected" (should
  be "not significant after Holm"); (2) Appendix A rows A2, A3, A7, A9, B10 say "No decision entry" though Accepted
  2026-11-26; (3) Conclusion's 82% for v2 lacks "on its own data".
- **2026-11-29: round-2 tracked edits to main.docx checked** (`docs/critique/2026-11-29-critique-round2-tables.md`).
  - All edits are tracked: rejecting them restores the pre-edit text word for word.
  - Every number checked in the new Tables II, IV, V, VII, VIII, XVIII and XIX, the Arm 1 sentence and the NIST
    Table I-2 note matches the data, results or sources. I used my own spec-based calculator, the CSVs and the NIST PDF.
  - Captions I–XXI are in order and all 27 table references are correct.
  - Should-fix: (F1) Table II note says the mapping is "carried over", but D4.3 and "agentic" are new and some Report 5
    codes were dropped; (F2) the Table V gap-row action drops "if lowest is already High, act now and confirm";
    (F3) "largest single assumption" (17 cells) contradicts the 331 assumed-normal cells; (F4) reference [22] covers
    T1078 only.
  - Six minor wording items (F5–F10). No model behaviour is affected.
  - Items 1–3 of the 11-29 MSE critique are resolved in the text.
- **2026-12-02: paper rounds 3-4 and the researcher's own edits checked** (`docs/critique/2026-12-02-critique-round3-4.md`).
  - **Verified** [evidence-backed]:
    - the arm removal: no Arm-1-dependent figure remains;
    - the V-F rejected-model numbers;
    - all 20 values in Table XXI and its row meanings (checked against `analysis_unanchored_v1.py`);
    - the NHIMG matrix, bands, four overrides and anchors against the archived guide; overrides 2 and 4 never fire
      (COMP no and HUMAN ns on all 30 cards);
    - the equal-weight and privilege-only formulas against the code;
    - 112 blurred tests and the Table X counts;
    - the table renumbering and all references.
  - **Top items:**
    - (R1) "reviewed by the researcher" for the NHIMG codes has no record and contradicts the code file status and
      Limitations (Q152);
    - (R2) the deletion of IV-F leaves four disclosures stated nowhere: 38/510 recoded, S29 coded three times with its
      label known, the post-hoc S01 choice, and a breach mapping that was not re-coded independently (Q153);
    - (R2b) the AI-use dates say Oct.-Nov. 2026;
    - (R3) the in-place post-hoc labels in V-F and V-G were deleted;
    - (R4) the statistics paragraph says 10,000 resamples for every interval, but V-E uses 2,000;
    - (R5) the seed range should read 0.04-0.06;
    - (R7) the new worst-case and v2 descriptions are inaccurate, and v1 lost its crosswalk clause.
  - Round 2 F1, F2, F5, F7 resolved; F4 ([22]) and F10(d) still open. Proposed P-081; questions Q152, Q153.
- **2026-12-05: behavior recode and rerun checked** (`docs/critique/2026-12-05-critique-behavior-recode.md`; post hoc,
  exploratory; verification only).
  - **Verified with own code** (reference functions on `scenarios_v3_signals_v2.json`; own equal-weight and worst case;
    own QWK point estimates):
    - the input diff is exactly the ruling (24 v3 cells; NHIMG usage on S05, S17, S22);
    - per-card v3 results for S05, S17, S22, S24; v3 resolves 11 of 30 and flags 19;
    - Tables IV, IX, X, XI and XII, the minimum-evidence figures and the shift-test point estimates;
    - QWK 0.47 (v3 upper end and worst case); consensus inside the v3 range on 27 of 30;
    - V-G: 29/32 and 11/32.
  - **No mismatch with the implementer.**
  - **Resolved here (implementer had left them open):**
    - "19% and 20%" is now 22% and 20%;
    - "decision kept on 11 of 12" is now 10 of 11;
    - the equal-weight Table X note still holds;
    - figures the implementer missed: v1 S17 is now Low to High; worst case is at HIGH or above on 28 of 30; the abstract blurred range is now 10% to 31%; the flagged-out worst case is 0.62; the cross-check covers 21,208 rows.
  - **Top items:**
    - (B1) the paper's coding rule clause (4), the S17 worked example (Table VI, Table VII exposure row, its paragraph) and `arm-coding-rule-v2.md` T2 now contradict the data;
    - (B2) S02 uses the same "does not establish whether ..." form as S24, and six more cards use counted unknown forms about misuse. A consistent extension would move v3's S29 to INVESTIGATE and drop resolved cards to 9 (Q155);
    - (B3) 73 numbered paper locations need old → new changes;
    - (B6) the run is uncommitted, three wrappers cited in Appendix A do not compile, and the parallel sync of the old contract file is not yet checked (Q156).
  - **Earlier items:** 2026-12-02 R1 closed by ruling; R2 and R3 closed by ruling (not in substance); R2b accepted but not in `main.docx`.
  - **Proposals and questions:** proposed P-082, P-083; questions Q155, Q156.
- **2026-12-05 (later): 7-card behavior recode and two-extremes sensitivity checked** (`docs/critique/2026-12-05-critique-behavior-recode-7cards.md`; post hoc, exploratory; verification only; supersedes the 4-card numbers above).
  - **Verified with own code, no mismatch with the implementer:**
    - the input diff is exactly the ruling (42 cells per scenario file; NHIMG usage U on S02, S05, S17, S21, S22; S08 left at 7);
    - Q156 resolved: every field of both regenerated contract files reproduces;
    - per-card v3 (only S24 changes) and baselines;
    - Tables IV, IX to XII, minimum evidence, QWK, consensus 27/30, shift test, floor check;
    - two-extremes N/C/M for v3, equal-weight and worst case (90/90 each), and the group counts for all seven models;
    - the NHIMG N extreme is the pre-declared F3-N-b operation (plan 11.2a); its use here is post hoc.
  - **Top items:**
    - (K1) the 7-card line splits the coding rule's own "activity record" class: S08 and S21 move to missing, S03, S19 and S30 stay assumed normal. S19 is the closest twin of S21; adding S03 would drop v3's resolved cards to 10;
    - (K2) the NHIMG half of the consistency ruling has no basis in the 11.2a linkage (D3 maps to usage [anom], not [use]), and S08 is left halfway. U on S08 with DORM-ADM following its rule turns S08 from HIGH to INVESTIGATE and lowers the NHIMG QWK point from 0.257 to 0.216;
    - (K3) III-B clause (4), the S17 worked example and `arm-coding-rule-v2.md` T2 and 2.4 still contradict the data;
    - (K4) 82 numbered paper locations, new among them "23% to 34%" → "24% to 34%", "9% to 31%" now holding, and Table XII v3 at 20% and 14%.
  - **Resolved:** B7 (assertions restored); B6 partly (wrappers fixed and byte-identical; keyed diff; sync checked); B2 partly (Q155 ruled). Self-correction: my 4-card "abstract 10% to 31%" item is withdrawn.
  - **Proposals and questions:** proposed P-084 to P-086; questions Q157, Q158; Q156 marked resolved.
- **2026-12-05 (final): 10-card behavior recode, NHIMG codes restored, two-extremes rebuilt, checked** (`docs/critique/2026-12-05-critique-behavior-recode-10cards.md`; post hoc, exploratory; verification only; supersedes the 4-card and 7-card numbers).
  - **Verified with own code:**
    - the input diff is exactly the ruling (60 cells per scenario file); both NHIMG files equal their pre-recode codes; every field of the regenerated contract;
    - per-card v3 (only S03 and S24 change: the gap opens) and the baselines (v3 resolved 10, flagged 20, 7 at HIGH);
    - Tables IV, IX to XII, minimum evidence 10/10 mean 2.50, all-at-once counts, V-G 24/27 and 10/27, QWK 0.50, tau-b 0.45, −0.08 (p 0.65), shift test, floor check 15/22;
    - NHIMG equality, including +0.17 and Holm p 0.046;
    - two-extremes v3, equal-weight and worst case 90/90 each; NHIMG 9/15/15/0.
  - **Mismatches (implementer):** consensus inside v3's range is **28/30**, not 27; worst-case exact category is **25/30 (83%)**, not 24/30. The run's own CSVs give 28 and 25.
  - **Top items:**
    - (L1) applied to the card text, the one-sentence rule gives the ruled 10 plus S23 if "use" includes retrieval by others (as S02 and S05 need), or 8 without S02 and S05 if it does not. Adding S23 changes no v3 decision but lowers the v3 upper-end and worst-case QWK from 0.505 to 0.486;
    - (L2) direction: the primary figures are unchanged by construction. The upper-end figures moved toward the experts (0.46 → 0.50; equal-weight and v1 upper ends too). The abstract's "exact level 58% → 70%" is a denominator effect (7/12 → 7/10). v3 minus worst case widened to −0.08;
    - (L4) round 6a verified, but the table note "which the coding rule does not score (Section III-B)" now points to removed text;
    - (L5) `arm-coding-rule-v2.md` still contradicts the data;
    - (L6) 95 numbered locations (87 in the paper).
  - **Resolved:** 7-card K1 (by the 10-card ruling); K2 (P-085 option A, verified); K3 partly (paper text done in round 6a; coding-rule document open). Self-critique: my 7-card blind-rule check missed S23.
  - **Proposals and questions:** proposed P-087; question Q159; Q157 and Q158 marked answered.
- **2026-12-05 (final, 11 cards, S23 added): checked** (`docs/critique/2026-12-05-critique-behavior-recode-11cards-addendum.md`; supersedes sections 5 and 6 of the 10-card critique).
  - **Verified with own code, no mismatches:**
    - the input diff (66 cells per file, S23 the only addition); the contract;
    - S23 under v3 (Low–Very high, INVESTIGATE), worst case (CRITICAL), equal-weight (upper Moderate) and v1 (upper High);
    - Table IV 298/93; Table XII 298/41/33/12; the worst-case figures (exact 26/30); QWK 0.49; tau-b 0.43; −0.06 (p 0.74); consensus in range 28/30; floor check 14/22;
    - NHIMG equality; the two extremes.
  - **Values the implementer did not report:** V-G 24/27 and 10/27 (unchanged); shift test v3 +0.24 [0.03, 0.45], equal-weight −0.06 [−0.20, 0.07], v1 −0.11 [−0.26, 0.03], worst case +0.10 [−0.07, 0.25].
  - **Boundary:** exactly the 11 cards, apart from S14 (ruled out) and S12 (newly named; "does not establish ... a continuing attacker session"). Neither moves a reported figure.
  - **Locations:** final list of 95 items (plus 34a and 86a) in section E of the addendum.
  - **Resolved:** L1 (S23 ruling) and L3 (28 and 26/30 now in the outputs).
1. Baseline comparison: privilege-only ranking, weighted additive score, worst-case-on-unknowns.
2. Pre-registered analysis plan; blinded expert review with a no-draft group.
3. Statistics: scenario-cluster bootstrap CIs, range width and upper bound as outcomes,
   Arm 3 (all assumed values missing), perturbation of evidence-gap scenarios.
4. Literature: engage with risk-matrix criticism (Cox 2008) and peer-reviewed methods.
5. Held-out scenario set written by people outside the design team.

- **Update 2026-11-27 (lab parser, Q145 applied consistently):** in the telemetry-only view (DG9) the catalog
  record's sensitive-read flag is treated as declared and removed (class and actions stay). Where the flag could
  change D4.1 (class at most C2 and class score below 50) the cell becomes a floor range via the existing
  "part not read" rule. 419 tests pass (416 plus 3 new). Not committed. The researcher must re-parse; no new
  result folder yet. Details: `docs/context/handoffs/2026-11-27-java-implementer-dg9-catalog-sensitivity.md`.
