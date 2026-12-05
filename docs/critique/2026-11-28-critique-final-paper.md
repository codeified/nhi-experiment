# Critique: final pre-submission check of the whole paper (2026-11-28)

Reviewer: independent-critic. Paper reviewed: `docs/research/paper-draft.md` (uncommitted working copy, 1,285 lines,
read 2026-11-28 after the References merge). Checked against the latest saved results, not against older drafts.
The paper and every other file were left unchanged. On the caller's instruction, STATE.md and the handoff note were also
not edited.

**How numbers were produced.** Throwaway scripts, `python3 -I`, session scratchpad (not kept):
- `results/2026-11-26-unanchored-expert-agreement/output/card_by_card_consensus_and_models.csv` gave every model's
  lowest-end and upper-end QWK against the consensus (point estimates), same-level, below and above counts, in-range
  counts, resolved counts, consensus distribution, Table 5a misses (22 / 19 / 7 / untagged 8) and the v3 decision mix.
- `results/2026-11-14-v2-report5-protocol-all-models/java/output/report5_rows.csv` (status T, Arm 2) gave all of
  Table 1, Table 2 transitions, Table 3 per signal and per dimension, Table 6 v3 column, and the floor-effect counts.
- `results/2026-11-14-v2-coverage-completion/java/output/mse_cards.csv` and `perturbation_summary.csv` gave the
  section 3.5 MSE figures, Table 4 and the all-at-once and relabelling figures.
- `results/2026-11-27-azure-lab-scoring-q130/` (`card_cells.csv`, `ruling_coded_m_cells.csv`, `lab_predictions.csv`,
  `replay_level_changes.csv`, `v1/`, `v2-report5/`, `comparison_with_predictions.csv`) and
  `results/2026-11-27-azure-lab-extraction-q130/` (`extraction_cells.csv`, `replay_changes.csv`, `run_manifest.json`)
  gave the section 3.11 cell counts, causes, Table 7, drivers, replays and log coverage.
- Table 5b was read from `output/sensitivities.csv`, `confirmatory_C2.csv` and the three `local-review/` files.

**What could not be recomputed.** Expert-expert QWK, alpha, the ties-to-lower figures and every interval need the
per-expert ratings, which were not opened (by design). They were checked against the saved output files only. The
unknown-rule swap figures (3.6) and the before/after figures (3.10) were not recomputed today. Earlier critiques
verified them, and the files are unchanged.

**Overall [evidence-backed].** Every recomputed number in the abstract, results, Tables 1 to 7, discussion and
conclusion matches the saved results. I found no arithmetic error. The findings below are wording, status and
consistency defects.

## Summary table (ranked by impact on what the paper claims)

| # | Severity | Line(s) | Issue | Tag |
|---|---|---|---|---|
| 1 | Must-fix | 979 | Limits says "v3's lead over the NHIMG-based model is not rejected", which states the opposite of the result | evidence-backed |
| 2 | Must-fix | 1107–1111, 1118, 1119, 1123, 1125, 1143 | Appendix A shows five rules as "No decision entry", but the researcher Accepted them on 2026-11-26. The header's status dates are also out of date | evidence-backed |
| 3 | Must-fix | 1028–1029 | The Conclusion compares 23–34% with "82% for the earlier 18-signal model" without "on its own data", which breaks the paper's own rule (l. 35) | evidence-backed |
| 4 | Should-fix | 711–712, 728–729, 738–739, Table 5b caption | "Rejected / not rejected" is applied to "comparisons" without saying what is rejected | opinion (evidence-backed figures) |
| 5 | Should-fix | 377–378 (and 2026-11-26 folder) | "(code commit pending)": the expert reference folder is untracked in git, and the floor check reads from it | evidence-backed |
| 6 | Should-fix | 3–9 | The draft banner is out of date ("2026-11-24 … 2026-11-27", "Merged by research-modeler") | evidence-backed |
| 7 | Should-fix | 515–516 | "the equal-weight average moves least on every category row" is false for unnecessary escalation | evidence-backed |
| 8 | Should-fix | 713–715 | The seed sentence reports counts while saying that it reports a range "rather than a count". The range is not in `results/` | evidence-backed |
| 9 | Should-fix (researcher check) | 1237 | "subject to the experts' consent" against the 2026-11-28 "say nothing" consent ruling | opinion |
| 10 | Minor | 399–401 | Two researcher statements sit under an [evidence-backed] header without being marked as statements | opinion |
| 11 | Minor | 634–635, 659–661, 819–820, 822–824, 895–897 | The six models are not in the stated order | evidence-backed |
| 12 | Minor | 45–47, Tables 1/5b/7 headers, 457, 654, 660 | Names drift from the name table ("Equal-weight", "equal-weight", "NHIMG-based"; abstract first mentions) | evidence-backed |
| 13 | Minor | 93–94, 945, 239, 1087 | APA in-text form (Cox ×2, CISA abbreviation; Masters date form optional) | evidence-backed |
| 14 | Minor | 926 | "worst case sends almost everything to the top": 19 of 30 are CRITICAL and 27 of 30 are HIGH or above | evidence-backed |
| 15 | Minor | 1013 | MITRE ATT&CK and CISA KEV are named without a reference entry | opinion |

Standing constraints, checked [evidence-backed]:
- **No funding text.** 0 hits for "fund", "sponsor" or "paid".
- **NHI02.** 0 hits for "certificat". NHI02 is described as a client secret at l. 396, 440, 905 and 1254.
- **Experts.** Only "Expert A/B" appear, with no names.
- **No employer or internal content.** The employer is never named. It appears only as "share the researcher's
  employer" (l. 333, 972) and "no employer data or system used" (l. 391).
- **Validation language.** Every "validation" is a negation or the definition (l. 9, 16–18, 63, 365, 416, 448, 670,
  673, 685, 1037).
- **Lab run history.** It is cut, leaving the allowed one-clause disclosures: 2.7(4), 2.8 item 6, Limits, and "Earlier
  export runs were discarded unread". q145 is not cited. Section 3.10 and the 3.6 relabelling give S01–S30 before/after
  figures. The DECISIONS ruling of 2026-11-28 scopes the cut to the lab run history, so I read these sections as allowed
  disclosures, not a breach (not relitigated).
- **Card text.** No sentence states that the experts and models saw the same card text (Q151 ruling). "The 30
  scenarios" follows the 2026-11-26 "same 30 scenarios" ruling.

## Must-fix

**1. Limits, l. 979: the sentence states the opposite of the result** [evidence-backed].
- Evidence: in both checks Holm does *not* reject the hypothesis of no difference between v3 and the NHIMG-based model
  (`local-review/sensitivity_drop_2plus_LOCAL_ONLY.csv`: +0.17 [0.02, 0.34], Holm p 0.0556; `sensitivity_flag_LOCAL_ONLY.csv`:
  +0.19 [0.01, 0.40], Holm p 0.0760).
- The problem: "v3's lead … is not rejected" reads as "the lead stands", which is the opposite of l. 682 and l. 735.
- Replace "in both, v3's lead over the NHIMG-based model is not rejected (Table 5b)" with: **"in both, v3's lead over
  the NHIMG-based model is not significant after the Holm correction (Holm p 0.056 and 0.076; Table 5b)."**

**2. Appendix A status column out of date for five rules** [evidence-backed].
- DECISIONS l. 501, 2026-11-26: "**ACCEPTED by the researcher (2026-11-26), rules specified only in SPEC_v3 …:** R11,
  the evidence codes S, S0 and NA, and the Arm 1 / Arm 2 definitions are Accepted as specified in SPEC_v3".
- The paper still marks these "No decision entry": A2 (l. 1118), A3 (l. 1119), A7 (l. 1123), A9 (l. 1125) and B10
  (l. 1143).
- Proposed status text for each: **"Accepted (researcher 2026-11-26, as specified in SPEC_v3)"**. For B10: **"Accepted
  (researcher 2026-11-26, as specified in SPEC_v3 4.2)"**.
- Header l. 1107–1108: replace "(section A.5 and rows D3, D4 and D15: 2026-11-26; rows F7 to F43: 2026-11-27)" with
  **"(section A.5, rows A2, A3, A7, A9, B10, D3, D4 and D15: 2026-11-26; rows F23 to F41: 2026-11-25; rows F1 to F22,
  F42 and F43: 2026-11-28)"**.
- Then delete the now-empty definition at l. 1110–1111 ("**No decision entry** = … neither accepts nor proposes it.").
  No row uses it after the fix.
- Against [opinion]: this understates rather than overstates status, so no claim is inflated. But brief item 3 asks
  for the columns to match the log, and they do not.

**3. Conclusion, l. 1028–1029: unqualified comparison with v2** [evidence-backed].
- l. 35–36 says that on S01–S30 v2 "is a reference on its own data, never a like-for-like column".
- The 82% is 106/130 on Report 5's own 29 cards (Table 1 note, l. 496). The abstract (l. 51) qualifies it; the
  Conclusion does not.
- Replace "against 82% for the earlier 18-signal model" with **"against 82% for the earlier 18-signal model on its own
  data"**.

## Should-fix

**4. Define "rejected"** [opinion; figures evidence-backed].
- "The comparisons with v1 … are rejected in every check" (l. 738) can be read as rejecting v3's advantage.
- Add to the Table 5b caption (after l. 721): **"'Rejected' means Holm rejects 'no difference' at 0.05."**
- Change l. 738–739 to **"Holm rejects 'no difference' for v1, the equal-weight average and privilege only in every
  check, and for worst case in none."**
- l. 711 and l. 712 ("not rejected") can then stand.

**5. Expert-round code commit, l. 377–378** [evidence-backed].
- `git status`: `?? results/2026-11-26-unanchored-expert-agreement/`. `run.json` `code_commit`: "NOT COMMITTED".
- The floor check (committed in `9018255`) reads its input from this untracked folder (DECISIONS l. 545).
- The paper's primary expert result therefore has no commit. This is an open item (handoff, open item 2).
- Option A (preferred, if the researcher authorises a commit): commit the folder (local-review is gitignored) and
  replace "(code commit pending)" with the SHA.
- Option B: **"(saved in the repository; not yet committed at submission)"**.

**6. Draft banner, l. 3–9** [evidence-backed].
- It is dated 2026-11-24 to 2026-11-27 and names an agent. It omits the 2026-11-28 edits (Table 5b column, References,
  A.6 acceptance).
- Replace l. 3–6 up to "before it was used here." with **"_Practicum report, 2026-11-29. Every number was re-checked
  against the saved `results/` folders (or the Report 5 model's saved run) before it was used here._"** Keep the
  sentences from "The study is exploratory" onwards.

**7. l. 515–516, "moves least on every category row"** [evidence-backed].
- Table 1 unnecessary escalation: equal-weight 13% (13/98) against v1 12% (12/98). It holds on the other four category
  rows (42/77, 13/77, 10/197, 7/99 against v3's and v1's values).
- Replace with **"… the equal-weight average moves least on every category row except unnecessary escalation (13%
  against v1's 12%)."**

**8. Seed sentence, l. 713–715** [evidence-backed].
- It gives "1 and 2 of the 20" and then says the range is reported "rather than a count". Also, the 0.04–0.06 range
  exists only in `docs/critique/2026-11-27-critique-lab-and-new-sections.md` (l. 141), not under `results/`.
- Replace l. 714–715 with **"… its Holm-adjusted p ranged from 0.04 to 0.06 (above 0.05 for 1 and 2 of the 20; critic
  re-runs, recorded in the critique log, not in the results folder). The headline gives the range, not a count,
  because the count changes from one set of seeds to the next."**

**9. Data statement, l. 1237** [opinion].
- 2026-11-28 ruling (DECISIONS l. 572): "item 2 (consent): say nothing; the paper keeps no consent or ethics sentence".
  "Subject to the experts' consent" is the only consent mention left.
- For the researcher: keep it (it is about future data sharing, not participation; my weak preference) or cut it to
  "**… may be offered to a reviewer on request.**" Do not relitigate beyond confirming.

## Minor

**10. l. 399–401** [opinion]. DECISIONS l. 558 records "Earlier export runs were discarded unread" as "the researcher's
statement … not checked against the repository". "No grant changes were made in between" is also a researcher
statement (l. 537). Append **"(researcher's statement)"** after each sentence, as 2.5 does for its statements.

**11. Model order** [evidence-backed]. The name table order is v3, NHIMG-based, v1, equal-weight, privilege only, worst
case.
- l. 634–635: reorder to "v3 changes 1 decision of 30 (S29); v1 30% (9/30); the equal-weight average 53% (16/30);
  privilege only 3 of 26; worst case 23% (7/30)".
- l. 659–661: reorder to "v3 +0.25 [0.06, 0.46]; NHIMG-based model +0.10 [−0.04, 0.24]; v1 −0.11 [−0.32, 0.11];
  equal-weight −0.10 [−0.28, 0.10]; privilege only …; worst case …".
- l. 819–820: "NHIMG-based model 0; v1 5; equal-weight 2; privilege only 2; worst case 6".
- l. 822–824: move "NHIMG-based model unchanged at 23% (24/106)" to directly after v3.
- l. 896–897: "v1 and privilege only widen on all five and equal-weight on three" becomes "v1 widens on all five,
  equal-weight on three (L06, L07, L10) and privilege only on all five".

**12. Names** [evidence-backed].
- Abstract l. 45: "a model built on a practitioner scoring guide" becomes "**the NHIMG-based model, built on a
  practitioner scoring guide**".
- l. 47: "(v2)" becomes "**(v2 (reference))**".
- Table headers "Equal-weight" (l. 472, 861) and text "equal-weight" (l. 457, 654, 660, 819, 894) could become
  "equal-weight average". Table 7 "NHIMG-based" (l. 861) could become "NHIMG-based model". Optional if column width
  matters; say "short forms in tables" once in the name-table note.

**13. APA** [evidence-backed against `paper-references.md`, which sets the house form].
- l. 93–94: "Cox (2008, *Risk Analysis* 28(2)) shows" becomes "**Cox (2008) shows**".
- l. 945: "(Cox 2008 on coarse aggregation;" becomes "**(Cox, 2008, on coarse aggregation;**".
- l. 239: at first use, "CISA SSVC (CISA, 2022)" becomes "**CISA SSVC (Cybersecurity and Infrastructure Security
  Agency [CISA], 2022)**".
- Optional: the Masters entry (l. 1087) "2025, December 10; updated 2025, December 18" is not a standard APA 7 date. It
  matches `paper-references.md`, so leave it unless strict APA is wanted ("(2025, December 18)").
- Reference list check [evidence-backed]:
  - All 17 entries are cited in the body, and every in-text citation has an entry.
  - Hayes and Krippendorff (2007) is correctly absent, since it is not cited.
  - "Report 5" is handled by the note at l. 1100–1101.

**14. l. 926** [evidence-backed]. Worst-case levels from the card-by-card file: Very high 19, High 8, Moderate 2,
Low 1. Replace "sends almost everything to the top" with **"sends 27 of 30 cards to HIGH or CRITICAL"**.

**15. l. 1013** [opinion]. MITRE ATT&CK and CISA's KEV catalog are named as sources, with no entries. They are named
only to say that they are not v3 sources. Either add entries or write "technique catalogues and exploited-vulnerability
lists are not v3 sources". Low priority.

## Verified as consistent (no change needed) [evidence-backed, recomputed]

**Abstract and section 3.8.**
- v3 QWK 0.429 (0.43); worst case 0.459 (0.46); NHIMG-based 0.257; v1 0.046; equal-weight 0.039; privilege only 0.182.
- Upper ends: NHIMG-based 0.380, v1 0.096, privilege only −0.033.
- C2 point differences: +0.17, +0.38, +0.39, +0.25, −0.03.
- Below / above for v3: 18 / 0. Same level: 12, 6, 0, 0, 2, 13.
- Inside range: v3 26, NHIMG-based 26.
- Consensus distribution: Low 1, Moderate 3, High 16, Very high 10.
- Rating agreement: 21 identical, 8 one level apart, 1 two or more apart. Flags 5 / 3 / 7. Alpha 0.676 (gate +0.009);
  flag-check alpha 0.670 (+0.003).
- Every Table 5 and Table 5b cell matches the output and local-review files, including the new worst-case column
  (0.46, 0.35, 0.38, 0.46, 0.61). "Three of five rows" is correct.

**Table 5a.** Every count matches `summary_by_model.csv` and my recount. The two miss lists (v3 9; NHIMG-based "8 of
the same plus S18, S25, S26") are correct.

**Sections 3.1 to 3.4.**
- Resolved: 12 / 3 / 10 / 16 / 12. Gap flags: 18 / 27 / 20 / 14 / 18.
- v3 decisions: MONITOR_REMEDIATE 1, INVESTIGATE 13, HIGH 12, CRITICAL 4. 6 of the 18 gap cards are at HIGH; 15 of the
  18 have a Very high upper bound.
- v1's upper end reaches High on 2 cards.
- Table 1, all cells, including the all-row note values (95/112, 98/106, 101/112, 67/112, 29/32) and the Arm 1 side
  check (48/67; 38/112).
- Table 2 transitions. 27 of 29 v3 down-moves keep the upper level. All v3 up-moves are on S29.
- Table 3, every row; totals 65/226 (23/60, 18/60, 24/106); dimensions 27/91, 28/74, 5/19, 3/12, 2/14, 0/16.

**Sections 3.5 to 3.7 and Table 6.**
- MSE: floor mean 2.42, median 2, range 2–3; exact 7/12, mean 3.14; with assumed-normal cells mean 7.92 (3 to 4 and 14
  to 15). Essential signals 6 / 5 / 3 / 3. D6 is in 12 of 12, D4 in 8.
- Table 4, every cell. All at once: 1/30, 16/30, 9/30, 7/30, 3/26. NHIMG-based 18/110 down.
- Relabelling: v3 40/177.
- Floor effect: 38 and 40 of 99; 9/61 and 7/59.
- Table 6, v3 column.

**Section 3.11, Table 7 and the lab text.**
- Primary view: 20 S, 23 S0, 42 M. Before the rule: 16 M, 2 R (L07 D2.3, L10 D1.3), 44 S (24 unscored), 23 S0.
- Causes: 26 + 10 + 2 + 2 + 2.
- Telemetry only: 6 / 19 / 60.
- Table 7 equals `seven_model_table.md`. v3 drivers as stated. Prediction comparison as stated.
- DG7 and DG8 replay changes as stated. DG1 to DG6: none. Cells change only in DG1 (9) and DG3a (1).
- Log coverage (0 to 2 days; Key Vault 27; database 50 h; storage 0 rows). NHI01 secret lifetime 180 days.
- NHIMG-based coder-call changes as stated (`nhimg/nhimg_sensitivity_exploratory.csv`).

**Commits cited.** All exist with matching subjects: `a3126f7`, `fac5b58`, `b702eb8`, `c764007`, `4ec33b6`, `9018255`
(the last contains the q130 extraction, q130 scoring and floor-check folders).

**Appendix A.6.** F1–F22, F42 and F43 are "Accepted by the researcher 2026-11-28", which matches DECISIONS l. 579.
F23–F41 are "Accepted (2026-11-25)", which matches l. 439–446.

## Earlier critique items
- **2026-11-27 unsure sentences**:
  - **Resolved:** items 1, 3, 4, 5, 6, 7 and 13, as ruled (l. 335, 340–342, 749–753; no "moderately"; interval
    0.35–0.89; E1 wording). Also the worst-case-above-v3 point (Table 5b column and the l. 739–743 sentence, 2026-11-28).
  - **Item 2 (consent):** resolved by the ruling, except the residual mention in the data statement (item 9 above).
- **2026-11-27 lab and new sections, and its re-check R1–R8 and Q-C1 to Q-C5:** closed by the researcher's
  2026-11-28 rulings, not reopened. The seed-range traceability (item 8) is a residue of item 141 there.
- **New in this critique:** items 1, 2, 3, 7 and 14. No earlier claim of mine is contradicted by today's recomputation.

## Proposals and questions
None added to DECISIONS.md or OPEN_QUESTIONS.md (caller instruction: no other file edited). Item 9 is a question for
the researcher. Items 2 and 5 need the researcher only for the commit decision. The rest are mechanical edits for the
research-modeler.
