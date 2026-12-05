# Critique: lab section, appendix A.6, margin wording, floor check, new Limits bullet (2026-11-27)

Independent critic. Reviewed `docs/research/paper-draft.md` (untracked) in these parts only: §2.7, §2.8 item 6, §3.11
and Table 7; Appendix A.6 rows F7 to F22 and the §2.2 structured-cards paragraph; the v3-versus-NHIMG-based margin
wording (abstract, §3.8, §4, §6); the §3.8 incident-pattern floor check, Table 5a and its §4 sentence; the §5 bullet
"No independent standards-based reference" and the §6 clause on blind coding of public incidents. No paper, decision,
question, state, code or data file was edited. Not opened: `~/nhi-lab-*`, `scripts/azure-export/local/*`,
`results/*/local-review/`, raw rating files.

**How numbers were produced.** Read-only `python3 -I` scripts in the session scratchpad (not kept in the repository):
(a) provenance counts and causes from `results/2026-11-27-azure-lab-scoring-q145/{telemetry_plus_declared,telemetry_only}/card_cells.csv`
and the BASE rows of `results/2026-11-27-azure-lab-extraction-q145/extraction_cells.csv`; (b) Table 7 and replay
claims against `seven_model_table.md`, `lab_predictions.csv`, `v1/`, `v2-report5/`, `replay_level_changes.csv`,
`results/2026-11-27-azure-lab-scoring/nhimg/*.csv`, `results/2026-11-27-azure-lab-scoring/comparison_with_predictions.csv`
and the extraction `run_manifest.json`; (c) floor-check counts recomputed from
`results/2026-11-26-unanchored-expert-agreement/output/card_by_card_consensus_and_models.csv` (level < 3 on the
lowest end, Very low = 0 … Very high = 4), with the scenario set rebuilt from `nhimg-breach-coverage.md` §3;
(d) v3 minus NHIMG-based QWK by my own card-cluster bootstrap (pure Python `random`, B = 10,000, seeds 1 to 20 plus
20261125; two-sided p = 2 × min share; Holm p = 2 × raw p, since three comparisons are < 0.0001 and worst case is
0.89); (e) SHA-256 of the floor-check script and inputs against the README.

## Summary table (ranked by impact on the paper's conclusions)

| # | Location | Issue | Kind | Severity | Tag |
|---|---|---|---|---|---|
| 1 | §2.7 Setting | "paid by the researcher's employer, disclosed as funding" contradicts the 2026-11-27 ruling "the study had no funding; the paper carries no funding statement". Q73 (lab independence) is still OPEN | Error (contradiction with record) | High | evidence-backed |
| 2 | §3.8 floor check, Table 5a | Uses nhimg.org material to judge models, against Accepted P-024 and `nhimg-breach-coverage.md` §1; replaces the pre-specified 22-card breach-analogue tag (plan §12.2, "stays primary") with a post-hoc 19-card set; the mapping was to be re-coded independently before expert data (not done) | Error (undisclosed departure) | High | evidence-backed; opinion on remedy |
| 3 | §3.8 floor check | Cross-reference "(section 2.2 …)" points to the OWASP draft mapping, not the NHIMG breach-coverage mapping. The breach one-liners are unverified (source §1), and risk 9 (S04) has no incident at all; "resemble public breach patterns" overstates | Error (wrong reference; overstated) | Medium | evidence-backed |
| 4 | §5 new bullet | "v3, whose signals and weights draw on the same sources": v3 has no weights, and MITRE ATT&CK and KEV are not v3 design sources anywhere in the paper or SPEC | Error | Medium | evidence-backed |
| 5 | §3.11 causes | "network location on NHI07 and NHI10 (the IP address is empty on every sign-in row)": L07 has 0 sign-in rows, so for NHI07 there is no activity, not an empty field | Error | Medium | evidence-backed |
| 6 | §2.7, §2.8 item 6, A.6 F12 | "Differences between register and export are reported, not corrected", but NHI02's declared type was changed after the export to match it (F12). This is missing from the deviations list | Error (inconsistency) | Medium | evidence-backed |
| 7 | §3.11 bullet 1 | "HIGH on all five, as the pre-export prediction said": decision matched, range did not (file says "differs" on 5/5). The text does not say that v1, equal-weight and worst-case decisions missed the prediction on 5/5 | Error (partial) / selective | Medium | evidence-backed |
| 8 | §3.11 + §4 lab paragraph | v3's HIGH on L07 and L10 comes from declared consequence through the damage floor, with likelihood Very low–Very high. The paper attributes the decision to configuration and never names this | Wording / interpretation | Medium | evidence-backed + opinion |
| 9 | Abstract lab sentence | "44 of 85 evidence inputs were missing": 28 of the 44 were observed and set to missing by the study's own ruling. A reader will take it as a telemetry gap | Wording | Medium | evidence-backed + opinion |
| 10 | §3.8 / abstract / §4 / §6 margin | Wording matches the ruling exactly. The "1 of 20 seeds" count depends on the seed set (my check: 2 of 20). The stronger evidence of non-robustness (3 of 6 sensitivity/side sets) cannot be cited under current rulings | Wording | Medium-Low | evidence-backed + opinion |
| 11 | §4 sentence citing Table 5a | Cites the secondary column (upper end) and omits the rule's own miss measure (v3 7/19). "on most (… equal-weight average 19)" means all 19. NHIMG-based and worst case also always reach High at the upper end | Wording / selective | Medium-Low | evidence-backed |
| 12 | Front matter model-names note | "v2 … never a seventh like-for-like column" vs Table 7 (seven columns, v2 on lab data). "Before 2026-11-14, v2 means v1" misses lab files up to 2026-11-27, including the cited q145 `replay_level_changes.csv` | Consistency | Low-Medium | evidence-backed |
| 13 | §6 | "kappa 0.43" vs "quadratic-weighted kappa" (abstract) and "QWK" (§3.8) | Consistency | Low | evidence-backed |
| 14 | §2.7, §2.8 | "pre-registered" vs P-076(g) "pre-specified, not pre-registered". P-063 is Proposed (A.6 F1) | Wording | Low | evidence-backed |
| 15 | §3.11 replays | DG2, DG3b, DG3c, DG4, DG5-7, DG5-30, DG6 leave all cell counts equal to BASE. Sign-in, audit and activity records span ≤ 2 days, so "no output changes" is close to mechanical | Wording | Low | evidence-backed |
| 16 | §3.11 | "28 observed, no rule" includes 2 cells extracted as partial ranges (L07 D2.3 short window; L10 D1.3 partly unobservable). "0 partial range" hides this | Wording | Low | evidence-backed |
| 17 | §3.11 | v2's possible range HIGH–CRITICAL equals v3's High–Very high under the paper's own action-to-level mapping (A.5 E7). "Unresolved" is a difference in the decision rule | Wording | Low | evidence-backed + opinion |
| 18 | §3.11 | "only one that separates them" holds for decisions only. The equal-weight ranges split on the same line | Wording | Low | evidence-backed |
| 19 | §2.7 "One read-only export" | The export was rerun after script changes (DECISIONS 2026-11-27 export-scoping entry). The number of runs and whether earlier runs were parsed are not stated | Disclosure | Low | evidence-backed (rerun); question |
| 20 | §3.8 floor check | "A rule fixed before the figures were read" vs "added after the results were known": the per-scenario levels it uses had already been read. Floor context: v3 misses 7/11 on the other scenarios | Wording | Low | evidence-backed |
| 21 | §5 bullet tag; §6 clause | The bullet is tagged [opinion] but carries factual claims. Public incidents are positives only (P-023), and the OWASP NHI Top 10 (a v3 source) is breach-backed, so "does not share v3's sources" is not assured. Gap cards G01–G03 already exist | Wording | Low | opinion |
| 22 | A.6, §2.2 | F16 is "Proposed" but was applied (README). A.6 has no rows for the Accepted 2026-11-25 extraction rulings. F7 says "every log query" where the log says "every Log Analytics query". §2.2 "built that way" differs from the ruling's table format | Wording | Low | evidence-backed |
| 23 | Reproducibility | Table 5/5a inputs, the floor-check script and outputs are untracked. Lab `run.json` records base 4ec33b6 (dirty), while the paper cites 39c82ed | Record | Low | evidence-backed |
| 24 | Independence | Commit author metadata uses an employer-domain address. If the history is shared, that links the study to the employer | Independence flag | Low | evidence-backed |

## Errors (wrong number or claim)

### 1. Funding sentence contradicts the funding ruling (High)
- **[evidence-backed]** §2.7: "(paid by the researcher's employer, disclosed as funding; no employer data or system
  used)". DECISIONS 2026-11-27: "the study had no funding; the paper carries no funding statement". DECISIONS
  2026-11-14 (Q73): "the subscription is **paid by the employer**". OPEN_QUESTIONS Q73 (lab independence) is still
  OPEN. §2.7 therefore discloses funding that the ruling says does not exist, and calls the paying subscription
  "not an employer system" while Q73 is unresolved.
- **For the text:** the researcher stated the tenant is their own directory (2026-11-14), so "no employer data" is
  supported.
- **[opinion]** This is the researcher's call, but the paper cannot say both things. Fix: either keep the §2.7
  disclosure and amend the funding ruling (in-kind cloud cost borne by the employer), or remove "disclosed as funding"
  and keep a plain statement of who paid. In both cases, close Q73.

### 2. Floor check departs from Accepted P-024 and from the pre-specified breach tag (High)
- **[evidence-backed]** P-024 (Accepted 2026-11-11): "nhimg.org material is **not** used to judge or validate the
  models." `nhimg-breach-coverage.md` §1: "this mapping is a **coverage** statement. It is not used to judge or
  validate any model." The floor check counts model "misses" on scenarios chosen from that mapping, with "should be
  High" as the yardstick. That is judging models with nhimg.org material. The 2026-11-27 ruling does not mention
  P-024.
- **[evidence-backed]** `analysis-plan.md` §12.2 fixed a mechanical breach-analogue tag (Covered or Partly, 22 cards)
  as **primary**: "Any revised rule is reported as a secondary split; if it is set after any rating is seen, it is
  exploratory. The mechanical rule stays primary in every case." It also required that the mapping "is to be re-coded
  independently before expert data are analysed". The paper says "not independently checked", so this was not done.
  The 19-card set (Covered only, S24 excluded) is a revised rule set after the ratings were seen.
- **Against the concern [evidence-backed]:** the result does not depend on the set. My recount on the pre-specified 22
  tagged cards gives lowest-end misses: v3 9, NHIMG-based 11, v1 22, equal-weight 22, privilege only 15, worst case 0,
  consensus 2 (strict-7 counts unchanged). The order is the same as Table 5a.
- **Fix:** state that the check departs from P-024 (or have the researcher amend P-024). Report the 22-card
  pre-specified tag first, or beside the 19-card set. Name the unmet re-coding requirement.

### 3. Wrong cross-reference and overstated "public breach patterns" (Medium)
- **[evidence-backed]** §3.8 points to "our breach-coverage mapping (section 2.2 …)". §2.2 describes only "A draft
  mapping of S01 to S30 to the OWASP NHI Top 10 (2025)", which finds no primary card for NHI3, NHI4 and NHI10. The
  floor check uses a different document, `nhimg-breach-coverage.md` (six risks Covered), which the paper never names.
- **[evidence-backed]** That source says: "The breach examples have not been checked against any primary disclosure.
  They are used only to describe each risk's pattern." The page is PRAC and AI-assisted. Risk 9 (S04, in both the main
  and strict sets, and a v3 miss) is "Blast-radius illustration (no separate incident)".
- **Fix:** cite `nhimg-breach-coverage.md` §3 directly. Say "scenarios matched to risk descriptions on a practitioner
  page whose breach examples are unverified; one matched risk has no incident".

### 4. "signals and weights draw on the same sources" (Medium)
- **[evidence-backed]** v3 is a worst-signal model with no weights (§2.3; SPEC_v3 has no weighting step). The design
  sources in §2.3 are NIST SP 800-30, NIST SP 800-53 AC-6, OWASP NHI5, CISA SSVC and FIRST CVSS v4.0. "MITRE" and
  "KEV" occur nowhere in SPEC_v3 (grep, 0 hits). ATT&CK occurs in the paper only in this bullet. The overlap is OWASP
  NHI and CVSS, and CVSS is used only conceptually ("separating exploitability from impact").
- **For the bullet:** the conclusion still holds for an OWASP- or CVSS-derived rubric. The ruling's P-023 reasoning
  was written about NHIMG, not v3.
- **Fix:** "would not be independent of v3, whose design draws on OWASP NHI and CVSS v4.0; ATT&CK and KEV list
  techniques and exploited vulnerabilities and rate no scenario". Re-tag the factual parts [evidence-backed].

### 5. NHI07 "IP empty on every sign-in row" (Medium)
- **[evidence-backed]** For L07, BASE D3.1 raw is `MI-SI rows 0, KV rows 0, ACT rows 0`. The register marks NHI07
  "Dormant" and F5 left dormant identities out of the traffic. The D3.3 reason "IP empty on all rows" is vacuously
  true. L10 is genuine (MI-SI rows 3).
- **Fix:** "network location on NHI07 (no sign-in rows) and NHI10 (IP empty on its sign-in rows)".

### 6. "Reported, not corrected" vs the NHI02 type correction (Medium)
- **[evidence-backed]** §2.7: "differences between register and export are reported, not corrected". F12 / DECISIONS
  2026-11-27: NHI02's declared type was set to SPS "matching the export … The register's 'certificate' entry is
  superseded". §3.11 then reports the certificate-versus-secret difference as if it had been left alone. §2.8 item 6
  does not list the change.
- **Against:** D1.1 for L02 is coded from observed sources (`types_used_in_window: secret`, source SP-SI and CFG), so
  the signal models may be unaffected.
- **Test:** re-parse with the declared type set to certificate and diff all outputs, including the NHIMG fact card and
  codes. NHIMG separation rests on the credential type: E 4p, G 4 for L01 and L02 (NHIMG README). Add the change to
  item 6.

### 7. Prediction match is partial and reported selectively (Medium)
- **[evidence-backed]** `comparison_with_predictions.csv`, plus-declared Arm 2: v3 "differs" on 5/5 (predicted
  High–High; observed High–Very high; decision HIGH matches). v1 and equal-weight went from MONITOR_REMEDIATE predicted
  to INVESTIGATE observed on 5/5. Worst case went from High/HIGH predicted to Very high/CRITICAL observed on 5/5.
  Privilege only matched exactly on 5/5.
- Table 7 shows the rows, but the text names only v3's match.
- **Fix:** "v3's decision matched the prediction (its range widened to Very high). v1, equal-weight and worst case
  differed from their predictions on all five, each moved upward by missing evidence. Privilege only matched."

## Wording, interpretation and consistency

8. **What makes v3 HIGH.** **[evidence-backed]** v3 detail column: L07 and L10 "likelihood Very low–Very high; impact
   High-High; driver: Impact only/damage floor". L06 "Privilege gap/damage floor". L01 and L02 "Hygiene". D6.1 = 75 on
   all five and D6.2 = 50 to 75, all from source DES (declared). Telemetry only (DES removed) gives INVESTIGATE on all
   five. **[opinion]** The finding "v3 does not separate them" is mostly "declared consequence is High on all five, and
   R13 turns that into HIGH whatever the likelihood". §4's "configuration evidence, not log evidence, moved v3's
   decision" is true for DG8 but leaves out that declared inputs set the level. Add one sentence.
9. **Abstract "44 of 85 … missing".** **[evidence-backed]** 28/44 are observed quantities coded M by the 2026-11-27
   ruling (`ruling_coded_m_cells.csv`). Only 16 are missing at extraction. **[opinion]** Suggest "44 of 85 inputs could
   not be used, 28 of them observed but without an accepted scoring rule".
10. **Margin wording.** **[evidence-backed]** The text matches the 2026-11-27 ruling verbatim (§3.8). The short form
    appears in the abstract, §4 and §6. Point estimates reproduce: QWK 0.4286 and 0.2571, difference 0.1715. Holm p
    0.0456 (C2 file). My 20-seed check gives raw p 0.020 to 0.028 and Holm p 0.040 to 0.056, above 0.05 for seeds 17
    and 20 (2 of 20). The earlier critic check found 1 of 20 (raw 0.019 to 0.026). The count is Monte Carlo noise
    around a p that sits on the line. **[opinion]** Clearer: "Holm p 0.046; between 0.04 and 0.06 under other bootstrap
    seeds". Under current rulings the paper cannot cite the stronger evidence of non-robustness: it fails in 3 of 6
    sensitivity and side sets, two of them withheld and one (16 fact-matching cards) tied to the card-text difference
    the researcher chose not to report. "Not robust" is therefore justified by more than the paper can show. See Q-C3.
11. **§4 sentence on Table 5a.** **[evidence-backed]** The rule defines a miss on the **lowest** end; the upper end is
    "shown alongside". §4 quotes only the upper-end column, so v3's 7/19 primary misses are not in the discussion.
    Equal-weight is 19/19 ("all", not "most"). NHIMG-based and worst case also have 0 upper-end misses, so "v3's range
    always reached High" does not set v3 apart: its upper end is the worst-case model. Fix: report both columns, or say
    "the upper ends of v3, NHIMG-based and worst case always reached High".
12. **Model-names note.** **[evidence-backed]** "v2 is a reference on its own data, never a seventh like-for-like
    column" vs Table 7 (seven columns; v2 on lab cards through a reverse mapping). The "v2" = v1 rule also applies to
    lab files up to 2026-11-27: `results/2026-11-27-azure-lab-scoring-q145/replay_level_changes.csv` (cited for DG7
    and DG8) labels v1 "v2", as do `comparison_with_predictions.csv` and the 2026-11-25 intent predictions. Fix: "except
    in the Azure lab (section 3.11), where it is run on lab cards by a post-export mapping". Extend the date rule to
    "lab files to 2026-11-27". The title and date line still say "six models" and "2026-11-24 … 2026-11-26".
13. **"kappa 0.43" in §6.** Use "QWK 0.43" (defined in §3.8) or "quadratic-weighted kappa".
14. **"pre-registered".** P-076(g) says "'pre-specified', not 'pre-registered'". P-063 is Proposed (F1), with no
    external registration. Use "pre-specified" in §2.7 and §2.8.
15. **Replays are near-mechanical.** **[evidence-backed]** The extraction manifest gives cell counts equal to BASE
    (M 16, R 2, S 44, S0 23) for DG2, DG3b, DG3c, DG4, DG5-7, DG5-30 and DG6. Only DG1, DG3a, DG7, DG8 and DG9 change
    any cell. Log coverage, earliest record before T: SP-SI 1 day, MI-SI 0, AUD 1, ACT 2, KV 27. A 7-day window
    therefore removes almost nothing. **[opinion]** Say that log replays could hardly matter because the identities
    had 0 to 2 days of history and behaviour was already missing.
16. **The 28 include two former partial ranges.** **[evidence-backed]** L07 D2.3 (R: "no use in a window shorter than
    one day") and L10 D1.3 (R: "human use through the agent app is not observable") are in `ruling_coded_m_cells.csv`.
    Before the rule: M 16, R 2, S 44 (26 unscored), S0 23. Add "(including 2 partial ranges)".
17. **v2 range.** **[evidence-backed]** v2 possible range is HIGH–CRITICAL on all five. Under A.5 E7 (LOW = Very low …
    CRITICAL = Very high) that is High–Very high, identical to v3. **[opinion]** One clause would stop the reader
    taking "unresolved" as "lower".
18. **"Only one that separates them".** **[evidence-backed]** Equal-weight ranges: L01 and L02 Low–High; L06, L07 and
    L10 Low–Moderate (same split, same decision). Say "the only one whose decision separates them". On the NHIMG
    sensitivities (all checked correct): under change (1) L06 joins at HIGH, so the static-secret versus
    managed-identity split survives none of the three changes in its stated form. "Two of three undo it" is accurate
    for the L01/L02 HIGH.
19. **Export runs.** **[evidence-backed]** DECISIONS 2026-11-27 (export scoping): "The researcher reruns the export
    into a new, empty folder with the same cut-off". The main-session summary lists three older export folders.
    §2.7 says "One read-only export". See Q-C4.
20. **Floor-check timing and context.** The levels in the input file were read on 2026-11-26 (critique of that date).
    Say "fixed before the floor-check counts were computed". **[evidence-backed]** On the 11 scenarios outside the
    set, v3 misses 7/11 while the consensus is below High on 2/11. Inside the set it misses 7/19. **[opinion]** The
    check mostly restates the general downward offset of v3's lowest end (below the consensus on 18/30), rather than
    showing something specific to incident patterns.
21. **New Limits bullet and conclusion clause.** **[opinion]** Split the tag (facts [evidence-backed]; independence
    judgement [opinion]). Public incident disclosures are positives only (P-023's own reasoning), so blind coding would
    measure sensitivity, not specificity. "Documented outcomes" rarely include a risk level. The OWASP NHI Top 10, a
    v3 source, is itself breach-backed, so "does not share v3's sources" is not assured. The project already has three
    gap cards from public disclosures (G01–G03, §2.2, not run). Naming them as the first step would be concrete.
22. **A.6 and §2.2.** **[evidence-backed]** F7–F22 match the 2026-11-27 log entries in content and status; none is
    marked Accepted in the log. Small points: F7 "every log query" should read "every Log Analytics query" (log text).
    F16 is applied per `results/2026-11-27-azure-lab-nhimg/README.md` change log; add "applied" to the Source column.
    A.6 has no row for the Accepted 2026-11-25 extraction rulings, and F2 "M for … short sources" predates the
    accepted shortened-window rule. §2.2: ruling (c) of 2026-11-14 asked for a table of "stated value / explicitly
    unknown / not mentioned, with the supporting sentence". The lab cells are one row per signal with
    S/S0/M/R, value, evidence class, sources, reason and raw (verified columns in `extraction_cells.csv`), and the
    NHIMG path used free-text fact cards. Say "in an equivalent per-signal format; the NHIMG coder worked from
    free-text fact cards". "Gap cards were written before the ruling" is correct (gap-cards.md dated 2026-11-11;
    ruling 2026-11-14).
23. **Records.** **[evidence-backed]** `results/2026-11-26-unanchored-expert-agreement/`,
    `results/2026-11-27-incident-pattern-floor-check/` and `scripts/incident_pattern_floor_check.py` are untracked
    (`git status`). The lab folders are tracked in 39c82ed. Lab `run.json` and the NHIMG README record "base 4ec33b6,
    working tree dirty". The paper's "commit 39c82ed" rests on the DECISIONS commit fact. All recorded hashes match:
    script `a3ac684a…`, consensus file `322994a3…`, primary file `dae1e2f5…`, NHIMG predictions `1d1ddd92…`, q145
    manifest `3102f8af…`.
24. **Independence flag.** **[evidence-backed]** `git log` author addresses on lab commits use an employer domain.
    This is not content, but it ties the repository to the employer if it is shared. For the researcher only.

## Checked and found correct [evidence-backed]
- 85 primary-view cells: S 18, S0 23, M 44, R 0. Telemetry only: S 4, S0 19, M 62.
- Causes of the 44: 28 ruling-coded (L01 6, L02 6, L06 6, L07 5, L10 5; D1.3 5, D2.2 5, D2.3 5, D5.1 5, D3.3 3,
  D2.1 3, D1.2 2), matching the paper's list of signal names; behaviour 10 (D3.1, D3.2 × 5); workload binding 2
  (L01, L02 D2.1); network location 2 (L07, L10 D3.3; see item 5 on the cause); leakage 2 (L01, L02 D5.2). Total 44.
- Cut-off 2026-11-25T18:01:14Z, 30-day window, lab-rules-1.0 final; storage 0 rows; SQL latest 50 h before T; no
  assumed-normal cell (manifest cross-check).
- Table 7, all 35 model cells, against `seven_model_table.md` and the underlying CSVs. Arm 1 = Arm 2 in both views
  (25/25 rows each). Pre-export row (v3 High/HIGH; v1 and equal-weight Low/MONITOR_REMEDIATE; privilege only
  Moderate/INVESTIGATE; worst case High/HIGH). Evidence gap true everywhere except privilege only and worst case
  (NHIMG true 5/5; v2 UNRESOLVED 5/5).
- v3 HIGH on all five; NHIMG-based L01 and L02 HIGH, others INVESTIGATE; v2 UNRESOLVED on all five; telemetry only
  all INVESTIGATE except worst case CRITICAL (v2 unresolved; NHIMG INVESTIGATE 5/5).
- NHIMG sensitivities: read reach U and sensitivity 5 drop L01 and L02 to INVESTIGATE; criticality 8 lifts L06 to
  HIGH.
- Replays: DG7 raises upper ends for v1 (L01, L02, L10 = 3), equal-weight 5 and privilege only 5, with no decision
  change. DG8 takes v3 HIGH to INVESTIGATE on 5/5, widens v1, equal-weight and privilege only on 5/5 and v2 on 3
  (L06, L07, L10). Worst case appears in no replay row. DG1 to DG6 have no rows.
- Declared vs observed: NHI01 and NHI02 owners 0; NHI06 owner_tag false; NHI02 configured certificate and secret,
  used secret; NHI01 2 active secrets, max lifetime 180 days; register lines match.
- §2.8 item 6 matches the ruled amendments, except item 6 above (NHI02 type).
- A.6 F7 to F22: wording and Proposed status match the log. The Q149 correction is in F14. The F10 wording is as
  confirmed.
- Floor check: the 19-card and strict-7 sets match `nhimg-breach-coverage.md` §3 under the rule (risks 1, 2, 3, 6, 8,
  9; "partly" mentions and S24 excluded; strict-7 has two cards for risk 1). All Table 5a counts reproduce: v3 7/3/0,
  NHIMG 10/5/0, v1 19/7/17, equal-weight 19/7/19, privilege only 12/6/2, worst case 0/0/0, consensus 2/0. v3's
  misses S02, S04, S07, S09, S20, S22, S23 (strict S02, S04, S23) and the consensus below High on S07 and S09 are
  correct. Upper end High or above on all of v3's misses.
- Margin wording is present and consistent in the abstract (l. 56), §3.8 (l. 664), §4 (l. 851) and §6 (l. 945). No
  "narrowly" remains.

## Status of earlier critique items
- 2026-11-26 item 1 (v2 row): **resolved**. The row was dropped (Table 5 note).
- Item 2 (worst case above v3; 18/30 below): **resolved** in the abstract and §3.8.
- Item 3 (tie rule): **resolved** (0.60 and C1 −0.11 in the abstract and §5).
- Item 4 (NHIMG comparison fragile): **partly resolved**. The ruling's "small, not robust" wording is in place, but
  the only reason given is seed instability (item 10).
- Item 6 (reliability): **resolved** (interval and 47% share in §3.8; §5).
- Item 7 (CSV header): **resolved** (13 header fields = 13 data fields; used above).
- Item 8 (records): **still open** for code and results commit (item 23).
- 2026-11-27 lab fact-card critique: corrections **reported applied** (NHIMG README change log, hashes updated). Not
  re-verified in this pass.

## Proposed questions (for the researcher; not added to OPEN_QUESTIONS.md by instruction)
- **Q-C1 (item 1).** Funding: keep the §2.7 employer-paid disclosure and amend the funding ruling, or remove
  "disclosed as funding"? Is Q73 closed?
- **Q-C2 (item 2).** Does the floor check amend P-024? If so, record it. Should the pre-specified 22-card tag be
  reported as primary, as plan §12.2 requires?
- **Q-C3 (item 10).** May the paper say the NHIMG comparison "also fails in some withheld or side sensitivities"
  without naming them, or does that conflict with the withholding and card-text rulings?
- **Q-C4 (item 19).** How many exports were run with this cut-off? Was any earlier one parsed or inspected, and what
  changed between runs?
- **Q-C5 (item 6).** Test whether the NHI02 declared-type change alters any output, and list it in §2.8 item 6.

---

## Re-check after lab-rules-1.1 (2026-11-27, later)

Scope: the lab numbers and claims in `docs/research/paper-draft.md` after the Q130 re-run
(`results/2026-11-27-azure-lab-extraction-q130/`, `results/2026-11-27-azure-lab-scoring-q130/`), against q145; and
whether this critique's items 1-9, 11-18, 22 and the seed-wording ruling were applied. No paper, decision, question,
state, code or data file was edited. Not opened: `~/nhi-lab-*`, `scripts/azure-export/local/*`,
`results/*/local-review/`, raw rating files.

**How numbers were produced.** Read-only `python3 -I` scripts and `java -cp target/classes` runs in the session
scratchpad (not kept): (a) field-by-field diff of the two `extraction_cells.csv` files (1,105 keys each, keyed by
replay, view, card, signal); (b) `LabModelRunner`, `LabModelRunner$V1Main`, `LabReport5Runner` and
`LabReport5Runner$ReplayMain` re-run on the q130 cards and all 11 replay files, outputs compared byte for byte with the
q130 folder; (c) my own replay-change list (Arm 2, each replay versus the plus-declared base, both q145 and q130),
compared with both `replay_level_changes.csv` files; (d) provenance and cause counts from both views' `card_cells.csv`,
`ruling_coded_m_cells.csv` and the BASE rows of the extraction; (e) Table 5a recount from
`results/2026-11-26-unanchored-expert-agreement/output/card_by_card_consensus_and_models.csv`; (f) SHA-256 of the q130
extraction files against `run.json`.

### Summary (ranked)

| # | Location | Issue | Kind | Tag |
|---|---|---|---|---|
| R1 | §2.8 item 6; §3.11 lead; §5 lab bullet | "No range or decision changed for any card, model, view or arm" / "every range ... is unchanged": true for the base outputs and Table 7, not for the replays. DG8 equal-weight on L01 and L02 changed from Low–Very high to Low–High. The NHIMG-based model was not re-run (inputs shown equal), and F42 says "all seven models re-scored" | Error (overstated; small) | evidence-backed |
| R2 | §2.8 item 6; §2.7 Setting | NHI02 declared-type change (F12) still missing from the deviations list; §2.7 still says "reported, not corrected" without the exception that §3.11 now states | Disclosure (carried over, item 6) | evidence-backed |
| R3 | §2.8 item 6; §2.7 (4) | The NHI02 extension was ruled after the q145 lab outputs and the L02 raw values were known. "Made after the export" is true but understates it | Disclosure | evidence-backed (timing) + opinion |
| R4 | §3.8 floor check, first sentence | "cards that resemble a public breach pattern" survives (item 3 asked to soften it); S04's risk having no incident is not stated | Wording (item 3 partly applied) | evidence-backed |
| R5 | §4 lab paragraph | "short history, type design, empty fields or absent feeds" omits dormancy (NHI07 has no sign-in rows, item 5) | Wording | evidence-backed |
| R6 | A.6 F14 | "five pre-registered signal models" (item 14); quotes the DECISIONS wording, but §2.7 and §2.8 now say "pre-specified" | Wording | evidence-backed |
| R7 | Records | The extraction manifest records no code commit and no rules-file hash. `run.json` hashes the rules file after its status text was edited (post-parse), so the parse-time rules file is not hashed. Nothing in q130 is committed | Record | evidence-backed |
| R8 | L02 D1.2 evidence | The raw D1.2 fields mix certificates and secrets (L02: 3 active credentials, max lifetime 365). The output cannot show by itself that the secret, not the certificate, passes 90 days. Only the code path shows it (`LabExtractor.d12()` tests `active("secret")`), and no unit test covers an L02 with a secret | Verification gap | evidence-backed |

### Checks 1-3: confirmed [evidence-backed]
- **Cell diff.** 24 of 1,105 cells differ, all D1.2 on L01 (12) and L02 (12), in every replay and view except DG7.
  The fields that change are `value`, `scored` and `reason` only: from S null unscored to S 50 scored, with the
  Q130 reason. Evidence class (configured), source (CFG) and raw are unchanged. DG7 D1.2 on L01 and L02 stays M 0
  ("directory config not read"). The card JSONs differ from q145 only in the rules label and these cells. In
  `replay_changes.csv` only the two DG7 D1.2 base values differ (S,null to S,50). In the manifest, only the rules label
  and `cells_not_scored` change (by −2 per replay, 28 to 26 in BASE). The SHA-256 of the q130 manifest, card files,
  extraction cells and replay changes match `run.json`.
- **No range or decision change (base).** Re-running the four runners on the q130 cards reproduces every q130 file
  byte for byte (both views: `card_cells`, `lab_predictions`, `ruling_coded_m_cells`, `not_designed_cells`, v1,
  v2-report5, and the v2-report5 replays). `lab_predictions.csv` (v3, v1-as-"v2", equal-weight, privilege only, worst
  case) and v1 are byte-identical to q145. The v2 (reference) outputs differ only in the missing-cell count (12 to 10
  on L01 and L02) and the uncertain-signal list. Category, range and action are unchanged. Arm 1 equals Arm 2 on every
  row in both views. Table 7 equals `seven_model_table.md`, and every cell equals q145.
- **Replays.** My own change list matches both `replay_level_changes.csv` files exactly (q145 33 rows, q130 31 rows).
  The only difference is that DG8 equal-weight on L01 and L02 no longer changes (the replay now gives Low–High, as the
  base does). DG7: v1 on 3 cards, equal-weight 5, privilege only 5, no decision change. DG8: v3 HIGH to INVESTIGATE on
  5, v1 and privilege only widen on 5, equal-weight on 3 (L06, L07, L10), v2 on 3. Worst case changes in no replay.
  DG1 to DG6 have no rows. Of DG1 to DG6, only DG1 (9) and DG3a (1) change any cell. The §3.11 DG8 sentence is correct.
- **Paper numbers.** Primary view S 20, S0 23, M 42, R 0. Telemetry only S 6, S0 19, M 60. Causes 26 + 10 + 2 + 2 + 2
  = 42. The 26 ruling-coded cells are D1.3 5, D2.2 5, D2.3 5, D5.1 5, D3.3 3 and D2.1 3. Credential lifetime is
  correctly gone from the list. The 26 include L07 D2.3 and L10 D1.3, which were extracted as R (dormancy and sharing,
  as the paper says). The other 16 are D3.1/D3.2 × 5, D2.1 L01/L02, D3.3 L07/L10 and D5.2 L01/L02. The item-16 line
  is correct: before the rule, BASE has M 16, R 2, S 44 (24 unscored) and S0 23. The abstract, §4 (42 of 85, 26) and
  §2.2/§2.7 (lab-rules-1.1) are correct. The prediction comparison (plus-declared: privilege only same 5/5; v3, v1,
  equal-weight and worst case differ 5/5; telemetry only differs 25/25) and the v3 drivers (Hygiene on L01/L02,
  Privilege gap/damage floor on L06, Impact only/damage floor on L07/L10; impact High on all) are correct. So are A.6
  F11, F38, F42 (except R1) and F43, which match the DECISIONS entries.

### Check 4: deviation disclosure
- **Accurate [evidence-backed].** (a) The Q130 rule was Accepted on 2026-11-25 (DECISIONS) and was missing from the
  rules file and the code. `LabExtractor.d12()` returned "not scored (Q121)" in 1.0, as the java-implementer handoff
  says, and the q145 reason text shows it. (b) The NHI02 extension is a post-export rule (ruling 2026-11-27). "Two cells
  per view changed from missing to scored" is correct for the model-input cells.
- **Incomplete.** R1, R2 and R3. **[opinion]** One added clause in §2.8 item 6 would make it complete: "...;
  NHI02's declared credential type was changed to match the export (F12); the NHI02 extension was ruled after the
  lab outputs were known. Apart from one replay row (DG8, equal-weight, L01 and L02, now narrower), no range or
  decision changed; the NHIMG-based inputs were unchanged and it was not re-run." **For the paper:** no Table 7 cell
  and no stated finding depends on R1. The §3.11 DG8 sentence already gives the new state.
- **On the Q130 timing [evidence-backed].** The 2026-11-25 ruling cannot be dated relative to the cut-off
  (18:01:14Z) from the log. It does predate the export run that was parsed (the export was re-run after the
  2026-11-27 scoping change). Calling (a) an implementation correction of an accepted rule is fair.

### Check 5: earlier items
| Item | Status | Evidence |
|---|---|---|
| 1 funding | Resolved | No "fund"/"paid" in the paper; §2.7 "no employer data or system used". Q73 still open (record) |
| 2 floor check vs P-024, 22-card tag | Resolved | §3.8 discloses P-024 and the missing re-coding; 22-card tag primary. Table 5a recount: tag 9/11/22/22/15/0, consensus 2; upper end 0/0/20/22/5/0; untagged 5/8/8/8/7/3, consensus 2; v3 misses S02, S04, S07, S08, S09, S19, S20, S22, S23; NHIMG 8 of those + S18, S25, S26: all match |
| 3 cross-reference, "resemble" | Partly | `nhimg-breach-coverage.md` §3 cited, examples called unverified; R4 |
| 4 "signals and weights" | Resolved | §5 bullet rewritten; tags split |
| 5 NHI07 sign-in rows | Resolved in §3.11 | R5 in §4 |
| 6 NHI02 type | Partly | "certificate" absent from the paper; §3.11 states the exception; R2 |
| 7 prediction match | Resolved | §3.11 bullets 1-2 |
| 8 declared consequence drives HIGH | Resolved | §3.11 bullet 1; §4 |
| 9 abstract "missing" | Resolved | "could not be used, 26 of them observed but without an accepted scoring rule" |
| 11 §4 Table 5a sentence | Resolved | Both columns; 22-card numbers correct |
| 12 model-names note | Resolved | Lab-file date rule and seventh-column sentence added; title "seven" |
| 13 "kappa 0.43" | Resolved | §6 "QWK 0.43" |
| 14 "pre-registered" | Partly | §2.7/§2.8 fixed; R6 (F14) |
| 15 near-mechanical replays | Resolved | §3.11 replays paragraph |
| 16 partial ranges | Resolved | §3.11 cause line and before-rule counts |
| 17 v2 range | Resolved | Table 7 note |
| 18 "only one that separates" | Resolved | "whose decision separates"; equal-weight split noted |
| 22 A.6 / §2.2 | Resolved | F7 wording, F16 "applied", F23-F41 added, F2 annotated, §2.2 "equivalent per-signal format" |
| Seed ruling | Resolved | §3.8: "between 0.04 and 0.06", plus the one-sentence reason (count varies, 1 and 2 of 20) |

Items 10, 19, 20, 21, 23 and 24 were not in this fix batch and remain as recorded. Item 23 (records) is now joined by R7.
