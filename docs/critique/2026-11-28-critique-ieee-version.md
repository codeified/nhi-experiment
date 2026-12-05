# Critique: condensed IEEE version before submission (2026-11-28)

Reviewer: independent-critic. Reviewed: `docs/research/ieee/main.tex` (632 lines as of 16:10; the author block was
edited while I read, and the line numbers below are for that version) and `docs/research/ieee/references.bib` (17
entries). I checked numbers against `results/`. I used the long draft only to find the right folder. As instructed, no
other file was edited: STATE.md, the handoff note, DECISIONS.md and OPEN_QUESTIONS.md are unchanged.

**How numbers were produced.** I ran a throwaway script, `python3 -I`, in the session scratchpad (not kept):
- `results/2026-11-14-v2-report5-protocol-all-models/java/output/report5_rows.csv` (Arm 2, status T) gave Table 1 for
  v3, v1, the equal-weight average, privilege only and worst case: missing/degraded decision-changed counts and
  directions, and the point-row counts. It also gave the decisions reached under every perturbation.
- I read `results/2026-11-28-v2-on-v3-inputs/card-level/card_level_output.txt` and `README.md` card by card, and
  re-derived the 9 v2/v3 differences and their causes.
- I read `results/2026-11-27-azure-lab-extraction-q130/extraction_cells.csv` for the agent card (L10).
- Expert figures: checked against the saved outputs only, as in `2026-11-28-critique-final-paper.md`. No rating file
  was opened.
- `git cat-file` on all seven commits cited in the run-record table.

**Overall [evidence-backed].** Every number I checked in the abstract, the body, Tables 1 and 2 and the appendix tables
matches the saved results. The problems are wording that condensing made stronger or broader than the evidence, one
factual slip in the v2 paragraph, two placeholders, and some layout risks.

## Summary table

| # | Severity | Line(s) | Issue | Tag |
|---|---|---|---|---|
| M1 | Must-fix | 20–22, 513 | Red placeholders: course, university, email, repository URL | evidence-backed |
| M2 | Must-fix | 292 | "The earlier model's 82% is not a property of the model" contradicts the 71% vs 27% same-input result | evidence-backed |
| M3 | Must-fix | 430–431 | "Under-reported values … twice as often": true for v3 only, false for 4 of the other 5 models | evidence-backed |
| M4 | Must-fix | 39 | Abstract drops "tentatively" (alpha 0.68 gate) from the expert comparison | evidence-backed |
| M5 | Must-fix | 380 | "when consequence is unknown" is wrong for 2 of the 6 matrix cards | evidence-backed |
| M6 | Must-fix | 438–439 | The AI-agent sentence implies the method worked on the agent card; its tool-use signal was missing (no tool-call logs in telemetry) | evidence-backed |
| S1 | Should-fix | 406–407 | "barely above chance" for the averaging models ignores their tau-b 0.40 (a level offset, not random) | evidence-backed |
| S2 | Should-fix | 407–408 | "agreed best": a point-estimate ordering, untested against NHIMG for v2 and worst case | evidence-backed / opinion |
| S3 | Should-fix | 409–411 | "what they bought" credits v3's rules with features of the shared decision policy and of the MSE method | evidence-backed |
| S4 | Should-fix | 495 | "The method, not the model, is the transferable result" is new and unsupported (the method was applied once) | opinion |
| S5 | Should-fix | 41 | "half of real evidence inputs could not be used" leaves out that 26 of 42 are a missing scoring rule | evidence-backed |
| S6 | Should-fix | 228 vs 461–462 | "written, frozen rules" contradicts "several lab rules were set after the export" | evidence-backed |
| S7 | Should-fix | 181–182, 451 | NHIMG-based coder: "so that it would not inherit v3's reading" but the AI coder was not blind to v3 material | evidence-backed |
| S8 | Should-fix | 368–371 | Breach check drops two qualifiers: v3 also misses 5 of 8 untagged cards, and the mapping is our own, not re-coded | evidence-backed |
| S9 | Should-fix | 432–436 | Practical items 5 and 6 are stronger than the draft ("Avoid"; "Expect configuration, not logs") | opinion |
| S10 | Should-fix | 550–563 | Appendix formula cites `Matrix[Lik][Impact]`, but the cells, on which the v2/v3 result rests, are not given | evidence-backed |
| S11 | Should-fix | 268–280, 334–349 | Table widths: table* and Table 2's footnote row probably overfull | opinion (estimate) |
| S12 | Should-fix (researcher check) | 513 | Before publishing the URL: commit author metadata carries an employer-domain address | evidence-backed |
| S13 | Should-fix | 215–216 | "committed before any rating was read" leaves out the accidental structure check of the response files | opinion (materiality) |
| m1–m13 | Minor | various | See below | |

Standing constraints, checked [evidence-backed]:
- **Validation.** It appears only as a negation (l. 42), as the definition (l. 86) and as a future aim (l. 475). No
  claim of validation is made.
- **Experts.** Only "Expert A" and "Expert B" (l. 214) are used.
- **Funding.** 0 hits for fund, sponsor or grant.
- **NHI02.** "two service principals with client secrets" (l. 227). 0 hits for "certificat".
- **Employer and internal content.** The employer is named nowhere. It appears only as "share the researcher's
  employer" (l. 224, 447). The lab is a "personal Azure lab tenant".
- **Card text.** No sentence states or implies that the experts and models saw the same text. Experts rate
  "scenarios" and models read "coded cards". The closest point is l. 214 next to l. 114. It is acceptable.
- **Final runs only.** The lab text is q130 only, and no run history is given. The v2 same-input run is the committed
  `18063ab`.
- **AI usage.** Disclosed at l. 238–239.

---

## Must-fix

**M1. Placeholders (l. 20–22, 513)** [evidence-backed]. The red text for course name and number, university, email
and repository URL will print in red. Fill them in, or for the author block delete l. 20–22 and use
`\IEEEauthorblockA{Practicum report, November 2026}`. If no public URL is ready, replace l. 513 with **"The repository
is available to the graders on request."** Then delete `\usepackage{xcolor}` if nothing else uses it.

**M2. l. 292, "The earlier model's 82% is not a property of the model"** [evidence-backed].
- The run shows a policy effect. On the 7 cards v2 resolves on the same inputs, its own policy changes 71% (29/41) of
  missing tests, against 27% (11/41) under the shared policy (`results/2026-11-28-v2-on-v3-inputs/`; my 2026-11-28
  critique, l. 141–143).
- The long draft (l. 824–825) correctly says the 82% "reflects v2's own data … as well as its missing-evidence rule".
- Against [evidence-backed]: across all cards, the own-policy rate on the same inputs is 28% (29/103). So the data
  explain most of the gap.
- Replace the sentence with: **"The earlier model's 82\% reflects its own data as well as its rule: on its own data
  every card it scored was complete, so any removal sent the card to its evidence-gap action."** Keep the next
  sentence.

**M3. l. 430–431, practical item 4** [evidence-backed, Table 1].
- False reassurance against unnecessary escalation:
  - v3: 31% against 14%.
  - NHIMG-based model: 24% against 12%.
  - v1: 9% against 12%.
  - Equal-weight average: 7% against 13%.
  - Privilege only: 43% against 83%.
  - Worst case: 11% against 14%.
- So the claim holds for v3 (and loosely for the NHIMG-based model) and is reversed for the other four.
- Replace with: **"In v3, under-reported values (``read-only'', ``non-production'') caused false reassurance twice as
  often as over-reported values caused escalation."**

**M4. l. 39, abstract: "it agreed better than"** [evidence-backed].
- The pre-set gate makes every comparison tentative (alpha 0.68, 0.009 above 0.667). The long abstract and the
  Conclusion (l. 493) both say "tentatively".
- Replace "and erred only downward; it agreed better than" with: **"and erred only downward; tentatively (expert
  reliability alpha 0.68), it agreed better than"**.

**M5. l. 380, "when consequence is unknown"** [evidence-backed, `card-level/card_level_output.txt`].
- The six matrix cards are S02, S07, S09, S11, S15 and S23.
- v3's lowest-end impact is Very low on S02, S07, S15 and S23, Low on S09 and Moderate on S11. On S09 and S11 the
  consequence is evidenced, not unknown.
- The card-level README says only "risk matrix at low impact".
- Replace "cause was the risk matrix at low impact: when consequence is unknown, the earlier matrix gives one level
  more than v3's tailored matrix." with: **"cause was the risk matrix at low impact (lowest-end impact Very low on four
  of them, Low or Moderate on two), where the earlier matrix gives one level more than v3's tailored matrix."**

**M6. l. 438–439, AI agents** [evidence-backed].
- In the lab, L10 (the agent identity) has D3.1, D3.2 and D3.3 all M. The D3.2 raw record says "agent tool-call logs
  are not in platform telemetry", with history 0 days against 14 needed (`extraction_cells.csv`, BASE row).
- "Applies unchanged … with tool-use deviation as part of behaviour" reads as if the agent-specific signal was used.
  It was not.
- Against [opinion]: the S01–S30 agent cards do code tool use. "Applies unchanged" is literally true of the coding
  procedure.
- Replace with: **"For AI-agent identities the method applies without change in the scenario cards, where tool-use
  deviation is part of behaviour. In the lab, the agent's behaviour signals were all missing, because agent tool-call
  logs are not in platform telemetry and history was too short, so the lab does not test the agent-specific signal."**

## Should-fix

**S1. l. 406–407, "barely above chance"** [evidence-backed, Table 5 of the draft].
- For: QWK 0.05 and 0.04.
- Against: both are below the consensus on 30 of 30 scenarios, yet tau-b is 0.40 for both (NHIMG 0.48, privilege
  only 0.42). The low kappa reflects a constant downward offset, not chance-level ordering.
- Replace "and agreed with the experts barely above chance" with: **"and their lowest levels sat below the experts'
  consensus on all 30 scenarios (QWK 0.05 and 0.04), although they ordered the scenarios moderately (tau-b 0.40)"**.

**S2. l. 407–408, "agreed best, and we could not separate them"** [evidence-backed numbers; opinion reading].
- For: the point estimates are v3 0.43, worst case 0.46 and v2 0.46, against NHIMG 0.26.
- Against: v3's margin over NHIMG is not robust (Holm p 0.046; 0.056 and 0.076 in two checks). v2 and worst case were
  never tested against NHIMG.
- Replace "agreed best, and we could not separate them" with: **"had the highest agreement point estimates (0.43 to
  0.46, tentatively), and we could not separate them"**.

**S3. l. 409–411, "what they bought"** [evidence-backed].
- "A decision that never falls below INVESTIGATE under missing evidence" and "a separate gap flag" come from the
  shared decision policy (v3's R9). It is applied to every comparator: v1, the equal-weight average and v2-shared also
  never drop below INVESTIGATE under missing evidence.
- The minimum evidence set is an output of the method. It was computed for v2 too (48% exact).
- Replace from "what they bought" to the sentence end with: **"what v3 adds over v2 is its decision policy, which
  never falls below INVESTIGATE under missing evidence and keeps a separate gap flag (we applied it to every
  comparator), and a range that the minimum-evidence search can use."**

**S4. l. 495, "The method, not the model, is the transferable result"** [opinion].
- This is not in the long draft. It asserts transferability, which was not tested: one card set and one lab.
- Replace with: **"We offer the method, more than v3 itself, as the part most likely to be useful elsewhere: code
  provenance explicitly, perturb the evidence, and find the facts a decision depends on."**

**S5. l. 41, abstract lab sentence** [evidence-backed]. The 42/85 missing cells include 26 that were observed but had
no accepted scoring rule. That is a study-rule gap, not unusable telemetry. Replace with: **"In a small cloud lab, 42
of 85 evidence inputs could not be scored, 26 of them because no scoring rule existed for an observed quantity, and v3
rated all five identities alike."**

**S6. l. 228, "written, frozen rules"** [evidence-backed]. The draft (2.7, amendments 1 and 4) and this paper (l.
461–462) say that rules were set after the export. Replace "under written, frozen rules" with **"under written rules
(some set after the export; Section~VIII)"**, or simply **"under written rules"**.

**S7. l. 181–182 and l. 451, NHIMG-based coder** [evidence-backed, draft l. 207–210].
- The codes are an AI first pass by an agent "not blind to v3 material". The current wording states the aim of
  independence without saying it was not achieved.
- Append to l. 182: **"The codes are a provisional first pass by an AI agent that was not blind to v3 material."**
- l. 451 can then stay.

**S8. l. 368–371, breach-analogue check** [evidence-backed, draft l. 762–785; Table 5a untagged column: v3 5 of 8].
- After "(a check added after the results)", insert: **"; the breach mapping is our own and was not re-coded
  independently, and v3's lowest level was also below High on 5 of the 8 untagged scenarios, so the check largely
  restates its general downward offset"**.

**S9. l. 432–436, practical items 5 and 6** [opinion; supporting facts evidence-backed].
- Item 5: the draft says "Be cautious with". The averaging result also depends on the shared policy and the v1
  crosswalk. Replace "Avoid averaging scorecards for NHIs." with **"Be cautious with averaging scorecards for NHIs."**
- Item 6: the log-removal null was close to automatic. The logs began 0 to 2 days before the cut-off, and behaviour
  was already missing (draft l. 919–920).
- Retitle item 6 **"In our lab, configuration, not logs, drove the decision."** Add: **"Log history covered only 0 to
  2 days, so removing logs could hardly change anything."**

**S10. Appendix, matrix cells** [evidence-backed, SPEC_v3 §3].
- The v2/v3 explanation (l. 380, 411, 479) and Cox's critique both turn on the cell values, but the paper never gives
  them.
- After the align block, add: "Tailored matrix (rows likelihood 0–4, columns impact 0–4): VL 0 0 1 1 1; L 0 1 1 2 2;
  M 1 1 2 3 3; H 1 2 3 3 4; VH 2 3 3 4 4." This matches SPEC_v3 l. 100–105.
- The other formulas agree with SPEC_v3 §3–4: Cap/Con, Impact with ceil and the min bound, Hyg with min(D4.3, 75),
  the Beh escalation capped at 100, Lik, the damage floor, R11 (both A or NA, low likelihood ≥ 2, high D4.1 = 100), and
  the gap rule.

**S11. Table widths** [opinion; estimates from character counts at Times 8 pt and 9 pt, not compiled].
- Table 1 (`table*`, 9 columns): the natural width is about 530 pt against a text width of about 516 pt, so it may
  be slightly overfull. Fix: two-line headers, e.g. `\begin{tabular}{@{}lcccccc|cc@{}}` with header cells
  `Equal-\\weight`, `Privilege\\only`, `v2 (own\\data)`, `v2 (same\\inputs)` via `\makecell` (add
  `\usepackage{makecell}`). Or wrap the tabular in `\resizebox{\textwidth}{!}{...}` (add `graphicx`).
- Table 2 (single column, `\small`): the first column "v2, same inputs$^\dagger$" and the
  `\multicolumn{4}{@{}l}{…}` note at l. 348 (about 280 pt) exceed the column width (about 252 pt). An overlong `l`
  multicolumn widens the table. Fix: switch to `\footnotesize`, and move the note below the tabular as plain text,
  e.g. `\par\footnotesize $^\dagger$Post hoc. $^\ddagger$…` before `\end{table}`.
- The same applies to the lab-table notes (l. 625–626) and, marginally, the sensitivity table (l. 586).
- Check the log for "Overfull \hbox" on Overleaf.

**S12. Repository publication (researcher check)** [evidence-backed]. `git log` shows an employer-domain author
address on the commits. The handoff of 2026-11-28 lists this as housekeeping. If the repository URL becomes public,
graders will see it. That is not confidential content, but it ties the work to the employer, against the
independence rule. Decide before inserting the URL (M1).

**S13. l. 215–216, pre-specification** [opinion on materiality; fact from draft l. 343–345].
- Before the plan was fixed, one agent run opened the response files for a structure check. It saw completeness and
  flag counts, plus text-field lengths. No rating was compared.
- Append: **"(one accidental structure check of the response files, for completeness and flag counts, preceded the
  plan; no rating was compared)"**.

## Minor

- **m1 l. 403** [evidence-backed, SPEC §4.3]: "the true priority is higher" becomes **"v3's priority could only be
  the same or higher"**. There is no ground truth, and the monotone relation is non-decreasing.
- **m2 l. 390** [evidence-backed]: "changed no model's output" becomes **"changed no replayed model's output (the
  NHIMG-based model was not replayed)"**.
- **m3 l. 489–490**: add "(post hoc)" after "on the same inputs". Change "never drops below it" to **"never drops
  below it under missing evidence"**. Under a wrong value, one v3 row did fall below INVESTIGATE (`report5_rows.csv`,
  incorrect, 1 row). The abstract (l. 35) is in a missing-evidence sentence and is fine.
- **m4 l. 167**: "if permission evidence is absent" becomes **"if both permission signals are assumed normal or not
  applicable"** (R11; M does not trigger it).
- **m5 l. 426**: "mostly target criticality and permission depth" becomes **"always including consequence evidence
  and, on 8 of 12 cards, capability evidence"**. Target criticality is essential on 6 cards and permission depth on 5.
- **m6 l. 353**: "rated most of them High or Very high (26 of 30)" becomes **"the consensus was High or Very high on
  26 of 30"**.
- **m7 l. 237**: "A second Python implementation" becomes **"A second Python implementation by the implementing
  agent (not independent)"**.
- **m8 Table 1**: the decision rows have no denominators; add "n = 112 (v3, v1, equal-weight, worst case), 106
  NHIMG-based, 32 privilege only, 130 v2 own, 103 v2 same" to the caption. Add to the caption: "v2 (own data): its
  own 29 cards and policy."
- **m9 references.bib**:
  - (a) The `@misc` entries with the date inside `howpublished` will also print `year` again at the end. Use
    `howpublished = {Okta Security}`, `month = nov`, `day`/`note`, and IEEEtran's `url = {...}` field, which prints
    "[Online]. Available:".
  - (b) IEEE web references need "Accessed: <date>". Add `note = {Accessed: Nov. 28, 2026}`.
  - (c) Krippendorff: add `address = {Thousand Oaks, CA}`.
  - (d) `cisa2022ssvc` URL contains `%20`. Check that it prints; if not, use `\%20`.
  - (e) `organization` and `editor` in `@misc` are ignored by IEEEtran.bst (harmless).
  - All 17 keys are cited, and every cited key exists.
- **m10**: the `[h]` floats in the appendix become `[ht]` with a LaTeX warning; use `[!ht]`.
- **m11 Table 2 ‡ note**: [−0.15, 0.12] is v3 minus v2. l. 377 gives v2 minus v3 (+0.03 [−0.12, 0.15]). Both are
  correct, but say "v2 minus v3" at l. 377.
- **m12 l. 321**: add "or policy-free check" to the safeguards not applied (draft l. 666).
- **m13 (not paper text; for the java-implementer)**: `run.json` in `2026-11-26-unanchored-expert-agreement/` and
  `2026-11-28-v2-on-v3-inputs/` still says "code_commit: NOT COMMITTED", though both are now committed (`05b8280`,
  `18063ab`).

## Disclosures a grader needs (item 2)
Present and adequate:
- Exploratory status and development cards (l. 84–87, 251, 445).
- Recode after results, S29 three times, Arm 2 chosen late, post-hoc breach and v2 checks, no blind coder (l. 243–246).
- Expert employer link and earlier v3-aligned drafts (l. 222–223, 447).
- Tie-rule dependence (l. 357).
- Pattern safeguards (l. 321).
- Lab traffic generated and rules set after the export (l. 461–462).

Missing ones that qualify a result: S7 (NHIMG coder not blind), S8 (breach qualifiers), S13 (structure check), M6 (lab
agent signals missing), and the replay near-automaticity (S9). The cut process detail (fixed order, the unsubmitted
response, the no-op relabelling, the unknown-rule swap, run history) need not be restored.

## LaTeX and length (item 4)
- **Compile** [opinion; no TeX installed]: I found no hard error in the source.
  - `\cite[p.~241]{…}` works with `cite`.
  - `\appendices` after the bibliography is legal; the course asks for an appendix, so the order is fine.
  - `\ref` to subsections prints "V-G"-style labels.
  - Underscores are escaped. The math in `align*` is valid.
  - Risk: S11 overfull boxes; m9(d).
- **Page estimate** [opinion; from word counts by script]:
  - Abstract 236 words; body about 4,450 words; three body tables (one full width).
  - About 1,000 to 1,100 words per IEEE two-column page gives roughly 6 pages of body including title and floats.
  - About 0.7 page of references; the appendix (about 880 words, 3 tables, formulas) about 1.5 to 2 pages.
  - Total about 8 to 9 pages: under 12 even if the appendix is counted. Confirm on Overleaf.

## Earlier critique items
- **Final-paper critique (2026-11-28):**
  - Item 3 (82% without "on its own data"): resolved in the IEEE text (l. 489).
  - Item 1 ("not rejected"): resolved (l. 362–365, 598 say "Holm rejects 'no difference'").
  - Item 4 ("rejected" defined): resolved.
  - Items 2, 5 to 15 concern the long draft's appendix, banner and APA forms. They are not applicable to this version.
- **v2-on-v3 critique (2026-11-28):**
  - Item 1: resolved (l. 292–294, 489).
  - Item 2: resolved (§V-G reports the run).
  - Item 3 (keep the own-data 0.71 out): resolved (absent).
  - Item 4 (commit): resolved by `18063ab`, except the stale `run.json` (m13).
  - Item 5 (disclose the D4.3 no-ops): resolved (l. 375–376).
- No earlier claim of mine is contradicted.

## Counts
Must-fix 6, should-fix 13, minor 13.

---

# Re-check (2026-11-28, evening): expanded IEEE version

Reviewed: `docs/research/ieee/main.tex` (839 lines; the line numbers below are for this version) and
`references.bib` (17 entries). As instructed, no other file was edited: STATE.md, the handoff, DECISIONS.md and
OPEN_QUESTIONS.md are unchanged.

**How numbers were produced** (`python3 -I`, throwaway scripts in the session scratchpad, not kept):
- S17: the codes come from `scenarios_v3_signals_v2.json` (arm2) and the text from `review_cards.json`. Baselines and
  stress rows are from `report5_rows.csv`, MSE from `mse_cards.csv`, and the A-to-M rows (F3a/F3b) from
  `2026-11-14-v2-coverage-completion/java/output/perturbation_runs.csv`. The consensus comes from the consensus column
  only. No rating file was opened.
- Tables IV to VI: recomputed from `report5_rows.csv` (status T, Arm 2) and `perturbation_runs.csv`.
  - Label map: the file's `v2` is the paper's v1, and `weighted-average` is the equal-weight average. I confirmed the
    map against Table III.
  - The under/over difference is from `2026-11-14-v2-pattern-tables/tables/pattern_effects_by_model.csv` (G6).
- Lab: `2026-11-27-azure-lab-scoring-q130/` (`card_cells.csv`, `seven_model_table.md`,
  `comparison_with_predictions.csv`, replay change files). Also `2026-11-27-azure-lab-extraction-q130/`
  (`extraction_cells.csv` BASE rows; `log_coverage` block in `run_manifest.json`).
- v1 weights: `V2CrosswalkModel.java` (global weights ×3200; cut-points). NHIMG: the `NhimgModel.java` header.

**Overall [evidence-backed].** These all match the files:
- S17: every coded value and the v3 arithmetic. Every stress-test and minimum-evidence statement. The v1 and
  equal-weight levels and the consensus.
- Table IV (all transitions and incorrect up/down counts), Table V (every cell), Table VI (every cell), the
  all-at-once counts (v3 1, v1 9, equal-weight 16 of 30), Table VIII (26/10/2/2/2) and Table IX (every cell and the
  prediction row).
- The lab cell counts (20 S, 23 S0, 42 M; 60 M telemetry-only), the storage and database log facts, and the replay
  statements.
- The v1 weights and cut-points, the equal-weight rule and the NHIMG unknown rule.

There are three problems:
- One sentence pairs a number with the wrong measure.
- One lab reason I supplied earlier (S9) is false for one log source.
- Table II's last row hides the coding judgement that a reader of S17 will ask about.

## Summary table (re-check)

| # | Severity | Line(s) | Issue | Tag |
|---|---|---|---|---|
| RM1 | Must-fix | 382–384 | "v3 opens a range more often under … wrong values (23% against 11%)": those are all-card category-change rates; on the range-opening measure v3 and v1 are equal (19% vs 20%) | evidence-backed |
| RM2 | Must-fix | 593–594, 649–650 | "log history began only 0 to 2 days before the cut-off": false for Key Vault logs (27 days); my own S9 wording | evidence-backed |
| RM3 | Must-fix | 300 (Table II) | "11 other signals: Not mentioned" misstates the card: behaviour is the subject of two sentences read as event wording | evidence-backed |
| RS1 | Should-fix | 309–310 | "The expert consensus was also Very high" right after the card text can read as if experts rated this text | opinion |
| RS2 | Should-fix | 295, 313–316 | Permission depth 75 (not 100) is a recorded judgement; two of S17's three D4.1 decision changes depend on it | evidence-backed / opinion |
| RS3 | Should-fix | 467–469 | "the pattern reverses" for v1 and the equal-weight average: point estimates only, intervals include zero | evidence-backed |
| RS4 | Should-fix | 370 (Table IV note) | Equal-weight "incorrect down 12" all come from over-reporting; the note should say so | evidence-backed |
| RS5 | Should-fix | 133 (Table I) | Provenance-code table probably overfull in one column | opinion (estimate) |
| RS6 | Should-fix | 193–196 | v1 description omits the fixed crosswalk from 17 signals to its 8 inputs | evidence-backed |
| RS7 | Should-fix | 324 | "the equal-weight average never exceeds Low at either bound": true of baselines only; perturbed upper ends reach Moderate | evidence-backed |
| Rm1–Rm9 | Minor | various | See below | |

## Must-fix

**RM1. l. 382–384, v1 against v3 by test type** [evidence-backed].
- Missing: range opens on 77% (36/47) of v1's tests on its resolved cards, against 72% (43/60) for v3. Correct.
- Degraded: 30% (14/47) for v1, 43% (26/60) for v3. Correct.
- Wrong values: "23% against 11%" are Table III's "Incorrect, category changed" rates on all 30 cards: v3 45/197,
  v1 21/197.
- On the measure the sentence names (a range opening on resolved cards), v3 is at 19% (20/106) and v1 at 20% (17/84).
  So under that measure the stated order reverses.
- Replace "v3 more often under degraded (43\% against 30\%) and wrong values (23\% against 11\%)." with: **"v3 more
  often under degraded evidence (43\% against 30\%); under wrong values v3's category changed more often (23\% against
  11\%, all cards), although on resolved cards the two opened a range equally often (19\% and 20\%)."**
- Also replace "Among the three signal models that read every signal" with **"Between v3 and v1, which both read every
  signal,"**. The sentence compares only two models, and worst case also reads every signal.

**RM2. l. 593–594 and 649–650, log history** [evidence-backed; this corrects my own S9 wording].
- From `run_manifest.json` `log_coverage`, the earliest record in days before the cut-off was:
  - sign-in: 1 (service principals) and 0 (managed identities);
  - audit: 1; activity: 2; database: 2;
  - Key Vault: **27** (304 rows);
  - storage: no rows.
- Behaviour history in the D3 records was 0 to 1 day, against 14 needed. So the near-automatic null still holds,
  because behaviour was missing anyway. But "log history began only 0 to 2 days" is false for Key Vault.
- l. 593–594: replace "because log history began only 0 to 2 days before the cut-off and behaviour was already missing"
  with **"because behaviour history was only 0 to 1 day against the 14 required, so behaviour was already missing (most
  log sources began 0 to 2 days before the cut-off; Key Vault logs 27 days)"**.
- l. 649–650: replace "Log history covered only 0 to 2 days, so removing logs could hardly change anything" with
  **"Behaviour history covered only 0 to 1 day, so removing logs could hardly change anything"**.

**RM3. l. 300, Table II last row** [evidence-backed, from the card and `arm-coding-rule-v2.md` l. 226–227, 378].
- The card states "No unauthorized directory modification is described" (observed behaviour) and "Actual usage of the
  elevated permissions is not specified" (evidence limits). The coding rule reads both as event wording (clause 5), so
  behaviour stays A. The AI label pass marked the usage sentence as ambiguous.
- The text at l. 283 itself says the actual use "is not specified". "Not mentioned" is therefore inaccurate, and it
  hides the one coding call a reader will question.
- Against [evidence-backed]: the call does not matter for S17. Turning any single A cell into M (F3a, 11 rows), or all
  11 at once (F3b), leaves S17 at Very high and CRITICAL with no gap, because the high vector is already Very high.
- Replace the row with: **`Behaviour (3 signals) & Event wording only (``no unauthorized modification is described'';
  ``actual usage \dots\ is not specified'') & A \\` and `8 other signals & Not mentioned & A \\`**.
- After "The two unknown credential facts do not matter for this card." (l. 309), add: **"Nor does the reading of the
  usage sentence: treating every assumed-normal signal of S17 as unknown leaves it CRITICAL."**

## Should-fix

**RS1. l. 309–310, consensus next to the card text** [opinion].
- The paragraph narrates the card text, then says "The expert consensus was also Very high". A reader can infer that
  the experts rated the text in Table II.
- Replace with: **"The experts' consensus for this scenario, rated without any codes or model output, was also Very
  high."**

**RS2. l. 295 and 313–316, permission depth 75** [evidence-backed arithmetic; opinion on the reading].
- `anchor-text-proposal.md` l. 479–485 records that the D4.1 100 anchor ("unconstrained tenant-wide … administrative
  authority capable of changing global identity/role definitions") is arguably met by application-level
  RoleManagement.ReadWrite.Directory. 75 follows the Report 5 precedent.
- At 100:
  - Impact is unchanged: Cap 3 or 4 with Con 4 gives Impact 4.
  - Degraded [75, 100] no longer changes the decision.
  - Under-reporting to 75 no longer changes the decision.
  - Only missing would still give HIGH.
- So the sentence "Under-reporting permission depth … also gives HIGH" rests on the 75 judgement.
- Add after l. 316 "over-reporting changes nothing.": **"(Permission depth is coded 75; a plain reading of the
  role-management scope could justify 100, and at 100 neither degrading nor under-reporting it would change the
  decision.)"**

**RS3. l. 467–469, reversal** [evidence-backed, G6 rows].
- Dimension-shift under minus over: v1 −0.11 [−0.32, 0.11], equal-weight −0.10 [−0.28, 0.10]. Single-cell (Table III):
  v1 9% vs 12%, equal-weight 7% vs 13%.
- The explanation holds: v1's lowest level is Very low on 15 of 30 cards, and the equal-weight average's on 16.
- After "the pattern reverses", insert **"in the point estimates (both intervals include zero)"**.

**RS4. l. 370, Table IV note** [evidence-backed].
- Equal-weight incorrect: all 12 downward moves come from over-reported values, and 7 of its 10 upward moves from
  under-reported values. For v1 the figures are 3 of 8 and 4 of 17. v3, privilege only and worst case have none.
- The cause is the shared range rule: a corrected value closes a range and removes the lift to INVESTIGATE, and a
  lowered partial-range floor opens one.
- Without this, "(up, down)" reads as over- and under-reporting. Append to the note: **"Incorrect (up, down) are
  decision moves, not error direction: for the equal-weight average all 12 downward moves came from over-reported
  values, because a raised value closed a range and removed the shared lift to INVESTIGATE."**

**RS5. l. 133, Table I width** [opinion; estimated at Times 8 pt, not compiled].
- The longest meaning cell, "Supported zero: risky condition stated absent", is about 160 pt. With the other three
  columns and the default `\tabcolsep`, the table is about 270 pt against a 252 pt column.
- Use `\begin{tabular}{@{}lp{4.2cm}ll@{}}`.

**RS6. l. 193–196, v1 inputs** [evidence-backed, `V2CrosswalkModel.java` l. 21, 48–52].
- The weights are right: global ×3200 = A 320, B 640, M 320, P 280, S 420, O 420, R 560, AS 240, with cut-points 80,
  60, 40 and 20.
- But v1 reads its eight inputs through crosswalk X1, and the averaging result depends on it (my S9).
- After "unchanged weights", add **"(its eight inputs are filled from the 17 signals by a fixed crosswalk)"**.

**RS7. l. 324** [evidence-backed]. Under perturbation, the equal-weight upper end reaches Moderate in 20 tests on 8
cards (10 missing, 5 degraded, 5 incorrect). Replace "the equal-weight average never exceeds Low at either bound" with
**"the equal-weight average's baseline never exceeds Low at either bound"**.

## Minor
- **Rm1 l. 299**: the quotation drops a word. Write **``Application credential configuration is not specified''**.
- **Rm2 l. 296**: D4.3 = 100 requires role-granting surplus and no approved exception (SPEC_v3 D4.3 table). Write
  **"Role-granting writes granted, no approved exception; only profile lookup needed"**.
- **Rm3 l. 612**: S17 has two severe privilege-side signals (D4.1 75, D4.3 100). "one severe privilege signal and one
  severe consequence signal" becomes **"the severe privilege and consequence signals"**, as at l. 311.
- **Rm4 l. 187**: in the code, the control channel is min(9, criticality) when control = yes. "control capability"
  becomes **"criticality where the identity has control capability"**.
- **Rm5 l. 511–512**: my 2026-11-26 seed check gave raw p 0.019 to 0.026 over 20 seeds. With Holm's ×2 at that rank,
  that is about 0.04 to 0.05, above 0.05 in 1 or 2 of 20. Write **"ranges from about 0.04 to 0.05 with other bootstrap
  seeds in the critic's re-runs"**.
- **Rm6 l. 550**: both D3.3 cells (L07, L10) carry "IP empty on all rows". Write **"Network location: IP field empty on
  every sign-in row (L07, L10)"**, unless the researcher holds a separate dormancy fact.
- **Rm7 l. 233–234** [opinion]: Cameron et al. recommend refinements (wild cluster bootstrap-t) over the plain pairs
  percentile bootstrap for few clusters. 30 clusters is acceptable, but write "a card-cluster (pairs) percentile
  bootstrap~\cite{…}" so the citation is not read as endorsing the exact variant.
- **Rm8 (LaTeX)**: the kernel keeps `table` and `table*` in caption order, so Table IV may be held until Table III
  prints at the top of the next page. Check float placement on Overleaf, and move the `table*` earlier in the source if
  Tables IV to VI drift.
- **Rm9 references.bib**: m9 is applied (url and Accessed fields, address, month forms). The red `[date]` placeholders
  are intentional. All 17 keys are cited and exist, and all `\ref` targets have labels.

## Earlier fixes (item 3) [evidence-backed]
- M2 to M6: applied as worded (l. 387–388, 645–646, 37, 531–532, 653–655). M1: placeholders remain (intentional).
- S1 to S11 and S13: applied as worded.
  - S1: l. 610–612. S2: l. 614. S3: l. 616–618. S4: l. 712–714. S5: l. 39–40. S6: l. 254. S7: l. 191–192. S8:
    l. 518–520. S10: the matrix table, l. 783–798, which matches SPEC_v3 l. 100–105.
  - S9: l. 647 and 649–650. Its log-history clause is corrected in RM2.
  - S11: the Table VII note now sits below the tabular, and Table III uses `p` columns.
  - S13: l. 240–241.
- S12 is a researcher check and has no text.
- m1 to m12: applied (l. 607, 592, 706–708, 173, 639–640, 501, 263, Table III caption, bib, `[!ht]`, 528, 465). m13 is
  outside the paper.
- **Standing constraints:**
  - "Validation" appears only as a negation, definition or aim (l. 41, 85, 692).
  - Only Expert A and B are named.
  - There is no funding text.
  - NHI02 is "client secrets" (l. 252), with 0 hits for "certificat".
  - The employer appears only as "share the researcher's employer".
  - The lab is q130 only, and no run history is given.
  - The one card-text risk is RS1.

## LaTeX and length (item 4) [opinion; no TeX installed, widths estimated at 8 pt Times]
- `array` is loaded (l. 6), so the `>{\centering\arraybackslash}p{…}` specs compile.
- Estimated widths: Table III (table*) about 17.1 cm against 18.2 cm; IV about 7.7 cm; V about 236 pt; VI about 217 pt;
  VIII about 236 pt; IX about 220 pt; II about 7.9 cm; VII about 220 pt. All fit within the 252 pt column (8.9 cm).
- Cells in `p` columns wrap at spaces and hyphens ("NHIMG-based", "Equal-weight"), so no overfull box is expected.
- The only likely overfull table is Table I (RS5).
- **Body pages:**
  - The abstract to the Conclusion comes to about 5,800 words outside tables, or about 5.5 pages of text.
  - There are nine body floats (one full width), about 1.5 pages, plus the title block.
  - So the body is about **7 to 7.5 pages**, well inside 12. The appendix is about 1.5 pages and the references about
    0.7.

## Counts (re-check)
Must-fix 3, should-fix 7, minor 9.
- RM1: l. 382–384, "23% against 11%" are category-change rates, not range openings; on range openings v3 and v1 are
  equal (19% vs 20%).
- RM2: l. 593–594, 649–650, Key Vault logs began 27 days before the cut-off; use "behaviour history 0 to 1 day".
- RM3: l. 300, Table II "Not mentioned" hides the usage and modification sentences read as event wording; split the
  row and note that the reading does not change S17.

---

## Readability-rewrite check (2026-11-28)

**Scope.** I compared `main.tex` (945 lines) with the saved pre-rewrite copy (`scratchpad/main.pre-readability.tex`, 839 lines). I used a word diff and a count of every number in each file. I rechecked the new claims against `2026-11-14-v2-report5-protocol-all-models/java/output/report5_rows.csv` (Arm 2, status T) and `2026-11-14-v2-coverage-completion/java/output/b3_f4a_degenerate_check.csv`. Line numbers below refer to the new file.

**Numbers [evidence-backed].** No number changed by accident. The only numbers removed are 0.06 (Rm5), "11 other signals" (RM3), the old clause labels (5) to (7) and two column widths. The numbers added come from the re-check fixes, the key-terms table and the reused S17 text.

**Qualifiers and claim strength (item 1)**
- **RW-M1 l. 33 [evidence-backed].** "not mainly in its rate" became "not in how often", so "mainly" was lost. The rates range from 23% to 34%, and the Conclusion (l. 812) still says "not mainly".
- **RW-M2 l. 35–36 [evidence-backed].** "guaranteed at least the current priority" became "were enough to secure the current priority", so "at least" was lost. The search guarantees a floor: on S29 the level held but a gap opened (l. 503).

**New sentences (item 2)**
- **RW-M3 l. 146, key term "Minimum evidence set" [evidence-backed].** The definition says the set "secures the decision". But the sets kept the decision on only 11 of 12 cards (l. 503).
- **RW-M4 l. 515–516, Section V-C takeaway [evidence-backed].** "two or three verified facts are enough to secure it" (the action) has the same 11-of-12 problem. It also drops the caution in the paragraph just above it.
- **RW-M5 l. 453 [evidence-backed].** "S17 shows the typical case" is not supported. CRITICAL to HIGH is 9 of v3's 32 missing-fact changes. HIGH to INVESTIGATE, at 18, is the typical move (Table V).
- **RW-S1 l. 142, "Gap flag" [evidence-backed].** "Spans more than one level" can be read as "levels more than one step apart". But High to Very high sets the flag (S17 under perturbation; 6 flagged cards at HIGH). The appendix rule (l. 884) is "the two passes give different risk levels".
- **RW-S2 l. 199 [opinion].** "a real card" can read as real-world data, but S17 is synthetic.
- **RW-S3 l. 396–397, Section V-A takeaway [opinion].** "certainty" overstates a single level under the coding rules when 65% of signals are assumed normal. "cannot reach" overstates "did not reach on these cards".
- **RW-S4 l. 469–470, Section V-B takeaway [evidence-backed for the drop; opinion for the fix].** It drops "on these cards" and the policy caveat at l. 457. "never lower" holds for urgent decisions, but one v3 wrong-value test went from INVESTIGATE to MONITOR_REMEDIATE (S24 D6.2 −25). So the takeaway should be limited to missing evidence.
- **RW-S5 l. 561–562, Section V-E takeaway [opinion].** "the one to check" reads as a firm rule. The difference is exploratory: the planned threshold and the Holm correction were not applied (l. 556).
- **RW-S6 l. 616–617, Section V-F takeaway [evidence-backed].** "tentatively" is missing (alpha 0.68). "sits below them" is true on 18 of 30 scenarios and equal on the other 12.
- **RW-S7 l. 505 [opinion].** "a typical set" is loose. The mean set size is 2.4 facts, and the least-privilege gap is stated on only 5 resolved cards.
- **RW-S8 l. 388, RQ roadmap [opinion].** The RQ2 answer (l. 714–717) relies on Sections V-A and V-B, not only on V-F and V-G.
- **Supported [evidence-backed].** "Worst case: same as +25 wrong" holds: 98 of 98 twins are identical, the 14 cells at 100 are unchanged and the 3 capability-rule cells (S04) do not change the decision. Also supported:
  - the reused S17 sentences in Section IV (D4.1, D4.3 and D6.1 give HIGH; D6.2 changes nothing; the three-fact set pins CRITICAL; the assumed-to-missing tests change nothing);
  - the other key terms;
  - the takeaways in V-D, V-G and V-H.
- **Minor.**
  - Rw-m1 l. 751: "dilute one severe signal, as on S17" undoes Rm3 (S17 has several severe signals).
  - Rw-m2 l. 316: "within 0–100" was dropped from the wrong-value test.
  - Rw-m3 l. 416 (optional): the cell could add "(no change at 100)".
  - Rw-m4 l. 145, "Missing": in the lab, "missing" also covers observed facts that had no scoring rule.

**Re-check fixes (item 3) [evidence-backed].** All are applied as worded:
- RM1 (l. 459–462). "category changed" now reads "level changed", which matches the Table IV row.
- RM2 (l. 695–697, 753).
- RM3 (l. 254–256, 269–270).
- RS1 (l. 272). RS2 (l. 328–329). "degrading" now reads "blurring", which is fine.
- RS3 (l. 559–560). RS4 (l. 443–445). RS5 (l. 181). RS6 (l. 288–289). RS7 (l. 395–396).
- Rm1 to Rm7 (l. 253, 250, 273–274 and 717, 281–282, 605–606, 651, 341).

The one exception is that Rw-m1 brings the Rm3 wording back in the Practical Application section.

**Internal references (item 4) [evidence-backed].** Every hard-coded reference matches the section order. The order is I Introduction to X Conclusion, with III-A Key terms, III-B Cards and coding (arms), III-D S17, V-F experts and breach-pattern check, V-G v2, V-H lab and VIII Limitations, then Appendices A (specification and matrix) and B (sensitivity checks). There is no broken reference. The table numbers moved up by one because of the key-terms table, and no body text hard-codes a table number.

**Standing constraints.** All hold:
- "validation" appears only at l. 41, 92 and 797, as a negation, a definition and an aim.
- Only Expert A and B are named.
- There is no funding text.
- There are no hits for "certificat".
- The employer appears only as "share the researcher's employer".
- The text does not say that the experts saw the coded card text.

**Counts.** Must-fix 5, should-fix 8, minor 4.
