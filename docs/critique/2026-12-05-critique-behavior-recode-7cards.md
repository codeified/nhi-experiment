# Critique: 7-card behavior recode and the two-extremes coding sensitivity (2026-12-05; post hoc, exploratory)

Supersedes the numbers in `docs/critique/2026-12-05-critique-behavior-recode.md` (4-card run), except where this file says an item carries over.

**What I reviewed**
- The ruling: DECISIONS.md, the Q155 entry under "Researcher rulings 2026-12-05", and OPEN_QUESTIONS Q154 to Q156.
- `results/2026-12-05-behavior-recode-7cards/`: README, `run.json`, `paper_figures_changed.md`, `paper_numbers_before_after.csv`, `seven_cards_before_after_arm2.csv`, `before_after/`, `before_inputs/`, and every subfolder used below.
- `results/2026-12-05-two-extremes-coding/`: README, `run.json`, `per_card_N_C_M.csv`, `group_counts_and_cards.md`, `v3_python_crosscheck.txt`, `m_reproduction_check.txt` and the two extreme input files.
- The implementer's handoff `docs/context/handoffs/2026-12-05-java-implementer-behavior-recode.md`, addendum 2.
- The input files and the regenerated contract files in `docs/nhi-v3-reference/data/`, the unchanged reference code, and the three wrapper scripts.
- The 11 changed test files (`git diff src/test`).
- `review_cards.json`, `docs/research/arm-coding-rule-v2.md` (T1, T2, section 2.4), `docs/research/nhimg-card-scores.md` (2.5, 2.6), `docs/research/analysis-plan.md` 11.2a and `docs/research/assumptions-register.md` 4.6.2.
- The accepted text of `docs/research/ieee/main.docx`: SHA-1 `937f79aa…`, dated 2026-12-05 10:53, including rounds 4, 4b and 5. I took `word/document.xml` and dropped `w:del`, `w:delText` and `w:moveFrom`; the file has 1 `w:del` and 1 `w:ins` left.

**Method.** All work was done in a scratch folder outside the repository, with `python3 -I`, using my own code. I reused my scripts from the 4-card check, repointed to the 7-card `before_inputs/`.
- **v3:** `bounds`, `decide`, `evaluate` and `run` from the unchanged `nhi_v3_reference.py`. I did not use its `load()` for any reported figure.
- **Equal-weight and worst case:** my own code, written from `baselines.md`.
- **Perturbation families, minimum-evidence search, QWK point estimates and the two extremes (N, C, M):** my own code.
- **v1, NHIMG-based, privilege only and v2 on v3 inputs:** recounted from saved Java CSVs, marked "recount". Bootstrap intervals and Holm p values are read from saved outputs.
- **Java runs:** I ran `ThreeModelRunner` from `target/classes` three times (as coded; NHIMG S08 usage U; S08 usage U with DORM-ADM "no") and the fixed wrapper `./run-three-model-java.sh` once. All four runs wrote only to the scratch folder.
- I read no raw expert ratings: only the consensus column and the aggregate sensitivity rows.

## Summary table (ranked by impact on the paper's conclusions)

| # | Issue | Impact | Tag |
|---|---|---|---|
| K1 | **The 7-card line splits a class the project's own coding rule defines.** `arm-coding-rule-v2.md` T2 and 2.4(a) name one class, "a record whose role on the card is to show events": S03 key access history, S08 access log, S19 observed assumption events, S21 access logs, S30 transaction logs. The ruling moves S08 and S21 to missing and leaves S03, S19 and S30 assumed normal. The ruling's own test ("the record of use is unknown or unavailable") reads on S19 ("observed assumption events are not supplied") as directly as on S21. Adding S19 or S30 changes no v3 result. Adding S03 drops v3's resolved cards from 11 to 10 (S03 High → High–Very high, decision HIGH unchanged) and moves worst case on S03 from HIGH to CRITICAL | High: the boundary is post hoc. As drawn, it cannot be written as a rule without naming cards or the words "access log" | evidence-backed (quotes, codes, counts); opinion (which reading is right) |
| K2 | **The NHIMG half of the consistency ruling has no basis in the pre-declared linkage, and S08 is left halfway.** Plan 11.2a links D3 to the usage part **[anom]**, not **[use]**. None of the seven cards had an [anom] usage code. The five changed codes (2p [use] on S02, S05, S21, S22; 4 [unused] on S17) rested on stated facts, and the coding manual defines U as "the card does not say whether or how the identity is used". S08 (7 [use], stated ended contract) is the same case. If S08 is set to U as ruled and DORM-ADM follows its rule (it needs usage 7), NHIMG S08 goes from HIGH to INVESTIGATE (High–Critical → Low–Critical). The NHIMG lowest-end QWK point estimate then falls from 0.257 to 0.216, which widens v3's margin over NHIMG | High for the NHIMG comparison: a pending post-hoc choice would move the one Holm-borderline result (p 0.046) in v3's favour | evidence-backed (linkage text, codes, scratch run); opinion (which option) |
| K3 | **The paper's coding rule and worked example still contradict the data**, now on 7 cards. III-B clause (4); III-D Table VI behavior row, its paragraph, the Table VII exposure high pass and the note; `arm-coding-rule-v2.md` T2 (both the "usage of a permission" event bullet and the "record ... opens none" bullet) and 2.4(a) and (f). This is carried over from B1 and is unchanged in the master and in the coding-rule document | High: the method section describes a rule that does not produce the inputs | evidence-backed |
| K4 | **About 80 paper locations are stale** (section 4). Three are new against my 4-card list: the abstract, V-B and X ranges "23% to 34%" now read **24% to 34%** (NHIMG 24/101 = 23.8%); the abstract blurred range "9% to 31%" now **holds** again (my 4-card item 1 is withdrawn: EW 10/112 = 8.9%); and the Table XII v3 percentages round to **20% and 14%** (61/310, 43/310), not 19% and 13% | High for the submission; low for the conclusions: directions and rankings hold | evidence-backed |
| K5 | **v3 results are identical between the 4-card and 7-card runs.** S02, S08 and S21 were already v3 gap cards, so every v3 count is unchanged and only the denominators of the assumed-normal test move (319 → 310). The extension changes only the averaging models: equal-weight S08, S17 and S21 go MONITOR_REMEDIATE → INVESTIGATE, and six equal-weight upper ends reach Moderate. v1 upper ends rise on all seven cards (S05 and S22 to Very high) | Medium: the v3 story is robust to the 4-vs-7 choice; the averaging-model sentences are not | evidence-backed |
| K6 | **Two-extremes sensitivity: verified.** It has three properties a reader needs. (i) For the v3-input models, N and M are identical whether built from the pre-recode or the 7-card inputs, so they bracket any D3 boundary choice. (ii) For v3, the low pass is identical under N, C and M on all 30 cards, so every N/M difference is the INVESTIGATE lift of the gap rule, and (a) = (b) by construction. (iii) For NHIMG, M = C and N is F3-N-b, so its spread is C − N, not M − N, and it does depend on the recode (and on K2) | Medium: correct numbers that need careful wording if reported | evidence-backed |
| K7 | v2 (reference) own policy: N above M on 13 cards. All 13 are HIGH or CRITICAL under N, and the own policy sends any incomplete card to its evidence-gap action, which the analysis ranks as INVESTIGATE. This is the same mechanism as the paper's 82% and V-G's 91%. It is not a coding effect, and "higher" depends on placing the gap action on the decision scale | Low to Medium | evidence-backed (mechanism); opinion (reporting) |
| K8 | Reproducibility and tests. The wrapper fix is sound: it excludes two classes that nothing else imports, compiles, and reproduces the saved baselines byte for byte. The rebased tests do not weaken the code-regression checks (the pre-recode copy equals HEAD byte for byte). Four smaller points remain: (a) the tests now read a file in an uncommitted `results/` folder, so a fresh checkout fails; (b) no test ties the current inputs to the saved 7-card outputs; (c) `behaviorSignalsAreMissingOnTheSevenUseUnknownCardsOnly` checks 15 of 30 cards, not "only"; (d) two names and comments are stale | Low to Medium for reproducibility; no reported figure affected | evidence-backed |

## 1. Inputs, contract sync (Q156) and the boundary

**1.1 The diff is exactly the ruling.** [evidence-backed]
- Both scenario files: `before_inputs/*_pre-2026-12-05.json` equal HEAD byte for byte (SHA-256 `cdf2f008…` and `9bba3e7e…`).
- A recursive JSON diff finds 42 changed leaves per file, all `prov` A → M on D3.1, D3.2 and D3.3. They cover S02, S05, S08, S17, S21, S22 and S24, 21 per arm. No other key changed, and `value` stays 0.
- New hashes match `run.json`: `7c2c5c25…` (v2 file) and `e92f3fbe…` (old file).
- After the recode, D3 is M on exactly the seven cards and A elsewhere, except the stated cells S11 D3.1 (S 25), S12 D3.2 (S 50) and S13 D3.1–3.2 (S 50).
- NHIMG v2 file: 11 changed leaves. Usage is U with parts [] on S02 (was 2p [use]), S05 (2p [use]), S17 (4 [unused]), S21 (2p [use]) and S22 (2p [use]), plus the status note. S08 stays 7 [use]; S24 was already U.
- Counts, Arm 2: A 310 (61%), S 100, S0 12, M 81 (16%), R 4, NA 3. Arm 1: A 327, M 64. Cards with no M or R cell: Arm 2 3, Arm 1 6.

**1.2 Q156: the contract sync is checked and resolved.** [evidence-backed]
- `python3 -I nhi_v3_reference.py --check`: all match. `perturbation_reference.py --check` (run with the reference folder on the path): matches.
- `--check` compares only `affected`, `tests`, `dec_changed` and `eligible`. So I recomputed every field of both files with my own loop:
  - `expected_outputs.json`: 60 of 60 rows equal `ref.run` on the synced old file, including the `d43` label.
  - `perturbation_expected.json`: equal on eligible (15), and on affected, tests, up, down, dec_changed, widths, by_signal and dims. The counts are missing 41/70 (up 15, down 29, dec 34), degraded 26/70 (3, 23, 23) and incorrect 26/123 (3, 23, 26).
- The 11 changed `expected_outputs` fields are on S17 (likelihood high), S22 (likelihood and, in Arm 1, risk high) and S24 (gap opens). S02, S08 and S21 rows are unchanged, so the 4-card and 7-card contracts are the same.
- The regenerated rows should not equal the v2-file reference rows, because the two files differ outside D3. Q156 is resolved.
- Still stale (not mine to edit): `SPEC_v3.md` lines 168–169 and `docs/nhi-v3-reference/README.md` line 60 ("47/77, 29/77, 30/134").

**1.3 Is the boundary applied consistently to the card text?**
- [evidence-backed] The seven cards and their deciding sentences:
  - S02 OB "does not establish whether ... was accessed by an unauthorized reader";
  - S05 EL "Actual downloads, external retrieval ... are not specified";
  - S08 EL "No current owner, access log, or authorized exception is identified";
  - S17 EL "Actual usage of the elevated permissions is not specified";
  - S21 EL "Access logs, database contents, and downstream permissions are not supplied";
  - S22 EL "whether anyone has reused a logged token are unknown";
  - S24 EL "does not establish whether an external requester received or used the token".
- [evidence-backed] The eight cards ruled to stay assumed normal all use absence-of-anomaly wording, so the ruling is consistent for them: S01, S06, S07, S11, S18, S26, S28 and S29.
- [evidence-backed] **Not consistent: the activity-record class.** `arm-coding-rule-v2.md` T2 treats one class together, "a record whose role on the card is to show events (access logs, transaction logs, key access history, observed assumption events)". Section 2.4(a) lists its members: S03, S08, S19, S21 and S30. The ruling takes S08 and S21 out of the class and leaves:
  - S03 EL: "No evidence of external publication, **key access history**, or incident is supplied." (D3 AAA)
  - S19 EL: "The bucket data classification and **observed assumption events are not supplied**." (AAA)
  - S30 EL: "No existing safeguards, change approvals, or **transaction logs** are specified." (AAA)
- [evidence-backed] Sensitivity, my code, Arm 2, D3 A → M on the named cards only:

| Added card(s) | v3 | Equal-weight | Worst case | A cells |
|---|---|---|---|---|
| S19 | no change | upper Low → Moderate (INVESTIGATE kept) | no change | 307 |
| S30 | no change | MONITOR_REMEDIATE → INVESTIGATE, gap | no change | 307 |
| S03 | High → High–Very high, gap; HIGH kept; resolved 11 → 10 | MONITOR_REMEDIATE → INVESTIGATE | HIGH → CRITICAL | 307 |
| S03, S19, S30 | resolved 10 | resolved 11 | as S03 | 301 |

- [opinion] The evidence for keeping S03 as it is: its sentence has the "No evidence of X is supplied" form, which the ruling keeps as an observation. The evidence against: here X is a record, not misuse, which is exactly the S08 and S21 case. For S19 I see no textual reason to treat it differently from S21. S30's transaction logs are a weaker case, because they may not record the identity's own use. A peer reviewer will notice that the only card in the class whose recode would cost v3 a resolved card (S03) stayed out.
- **Test that would settle it:** write the boundary as one sentence, give it to a second coder who has not seen any output, have them apply it to all 30 cards, and report the code list and agreement. If the researcher keeps exactly seven, the paper or the coding-rule document should say why S03, S19 and S30 are excluded.

**1.4 S08 NHIMG usage: 7 or U?**
- [evidence-backed] The card text:
  - Identity & workload: "An external consultancy contract has expired and was offboarded in the HR system."
  - Access needed: "None. The contract has ended and no authorized workload remains."
  - OB: "No post-contract authentication activity is described."
- [evidence-backed] The coding manual, `nhimg-card-scores.md` 2.5, defines usage 7 as "Dormant but enabled: observed inactivity, or the workload or purpose has ended while the identity stays enabled (inf)", and U as "The card does not say whether or how the identity is used". DORM-ADM (2.6) is "yes if usage = 7 or more via use ... and ... administrative role".
- [evidence-backed] Plan 11.2a links usage [use] to D2 and usage [anom] to D3.
- [evidence-backed] The other recoded NHIMG cards rested on stated facts too:
  - S02 2p from "workflow authenticates as an Azure service principal" (IW);
  - S05 2p from "uses an API gateway key during a container build";
  - S21 2p from "accessed using a service-account username and password";
  - S22 2p from "requests a new one as it runs";
  - S17 4 from the stated excess grant.
- [evidence-backed] Effect, from my scratch run of `ThreeModelRunner` on the current scenario file:
  - S08 usage U, DORM-ADM left "yes": likelihood band High–High → Medium–High, matrix level Medium–Critical → Low–Critical, final level High–Critical and decision HIGH unchanged.
  - S08 usage U with DORM-ADM "no", as its rule requires: level **Low–Critical, decision INVESTIGATE** (was HIGH). The NHIMG lowest-end QWK point estimate falls from 0.257 to 0.216 (S08 consensus Very high; 23 below and 1 above, both unchanged). S08 is in the tag22 set, so the NHIMG floor-check misses would rise from 11 to 12 (inferred from S08's lowest level falling below High; not rerun).
- [opinion] My view:
  - By the coding manual, 7 is the right code for S08. The card states the fact that 7 requires, and U does not fit its definition.
  - But the same argument says the 2p and 4 codes on S02, S05, S17, S21 and S22 were also right. The consistency ruling set them to U for a reason the manual does not contain ("use by others is unknown"). In NHIMG terms that is an [anom] question, not a [use] one.
  - The current state is a hybrid: five cards follow the ruling and one follows the manual. The paper cannot then say every model reads the same seven cards as use unknown.
  - Two coherent options (P-085):
    - (A) Manual reading: restore the first-pass usage codes on S02, S05, S17, S21 and S22, keep S08 at 7, and say that the D3 recode has no NHIMG counterpart under 11.2a.
    - (B) Ruling reading: S08 U and DORM-ADM "no", so S08 becomes INVESTIGATE. Disclose that this post-hoc choice lowers the NHIMG baseline and widens v3's QWK margin.
  - I lean to (A), because it follows a rule written before the results; (B) moves a borderline comparison in v3's favour after the fact. Either way the choice is the researcher's.

## 2. Per-card v3 and baseline

[evidence-backed: reference code on `scenarios_v3_signals_v2.json`. Arm 1 is identical on these cards.]

| Card | Likelihood | Risk | Decision | Gap | Change vs pre-recode |
|---|---|---|---|---|---|
| S02 | High–Very high | Low–Very high | INVESTIGATE | yes | none |
| S05 | Very high | High–Very high | HIGH | yes | none |
| S08 | Very high | Moderate–Very high | INVESTIGATE | yes | none |
| S17 | High–Very high | Very high | CRITICAL | no | likelihood upper High → Very high only |
| S21 | Very high | High–Very high | HIGH | yes | none |
| S22 | Moderate–Very high | Low–Very high | INVESTIGATE | yes | likelihood upper only |
| S24 | High–Very high | Moderate–High | INVESTIGATE | **yes** | was High / Moderate, no gap |

- v3 baseline, Arm 2: resolved 11, flagged 19 (6 at HIGH). Decisions are unchanged: MONITOR 1, INVESTIGATE 13, HIGH 12, CRITICAL 4. Arm 1: resolved 12.
- Equal-weight, Arm 2: resolved 13; INVESTIGATE 17, MONITOR_REMEDIATE 11, LOW 2. Its lowest level never exceeds Low. Its upper end reaches Moderate on S02, S05, S08, S17, S21 and S22.
- Worst case: CRITICAL 19, HIGH 9, INVESTIGATE 1, MONITOR 1. HIGH or above on 28 of 30.
- v1 (recount): resolved 10. Decisions are unchanged (INVESTIGATE 21, MONITOR 7, LOW 2). Its upper level now reaches Very high (S05, S22). On S17 it gives Low to High.
- NHIMG (recount): levels and decisions unchanged on all 30 cards.
- **All of these match the implementer.**

## 3. Sample of changed paper figures (mine vs implementer)

All values are Arm 2. "Own" means my code; "recount" means counted from saved CSVs.

| Figure | Before | After (mine) | Implementer | Verdict |
|---|---|---|---|---|
| Table IV A / M | 331 (65%) / 60 (12%) | 310 (61%) / 81 (16%) | same | match (own) |
| v3 missing, range opens | 43/60 | 36/51 (71%) | same | match (own) |
| v3 blurred, range opens | 26/60 | 23/51 (45%) | same | match (own) |
| v3 missing decision | 32/112 (3, 29) | unchanged | same | match (own) |
| v3 wrong: level; decision (up, down) | 45/197; (9, 24) | 45/197; (9, 23) | same | match (own) |
| EW missing: range opens; decision | 32/77; 32 up | 30/65 (46%); 30 up (27%) | same | match (own) |
| EW blurred: range opens; decision | 10/77; 10 | 10/65 (15%); 10 (9%) | same | match (own) |
| EW wrong (up, down); the 12 downs | (10, 12) | (11, 12); all 12 from +25, gap closed | same | match (own) |
| WC missing; wrong level; (up, down) | 37; 25/197; (14, 11) | 32 (29%); 21/197 (11%); (11, 10) | same | match (own) |
| WC false reassurance / escalation | 11/99; 14/98 | 10/99; 11/98 | same | match (own; 10 + 11 = 21) |
| NHIMG missing dec; range opens; blurred dec; wrong level; (up, down) | 24/106; 6/14; 12/109; 31/167; (4, 12) | 24/101 (23.8%); 6/12; 11/104; 28/157; (4, 11) | same | match (recount) |
| v1 wrong decision | 25 (17, 8) | 22 (17, 5) | same | match (recount) |
| v1 F4b gap opened on resolved cards ("20%") | 17/84 | 17/84 | — | recount |
| v3 F4b gap opened on resolved cards ("19%") | 20/106 | 20/93 = **22%** | not listed | own |
| Exact category: v3 / EW / WC / v2 same inputs | 7/12; 0/16; 23/30; 6/10 | 7/11; 0/13; 24/30; 6/9 | same | match (own for v3 and WC) |
| Table XI total and rows | 65/226 | 61/195, and the rows as in the 4-card critique | same | match (own) |
| Minimum evidence: floor; decision kept; consequence / capability; exact | 12/12 mean 2.42; 11/12; 12, 8; 7/12 | 11/11 mean 2.455; **10/11 (S29 not)**; 11, 8; 7/11 (not S03 S13 S26 S29; the rest need 15, 14, 15, 15) | "decision kept" not listed | own |
| EW priority floor | 14/16 | 11/13 | same | recount |
| Table XII v3: tests, upper, gap, decision | 331, 68, 50, 12 | 310, 61 (**19.7%**), 43 (**13.9%**), 12 (3.9%, all S29) | counts same; % not given | own; paper rounds to **20% and 14%** |
| Table XII v1 | 331: 184, 78, 72 | 310: 163 (52.6%), 78 (25.2%), 72 (23.2%) | 163, 72 | recount |
| Table XII EW | 128, 43, 43 | 79 (25.5%), 26 (8.4%), 26 (8.4%) | 79, 26 | own |
| Table XII WC | 68 / 68 | 61 (19.7%) / 61 | same | own |
| Table XII v2 same inputs | 40, 40, 9 | 33 (10.6%), 33, 9 (2.9%, all S01) | same | recount |
| All at once: v3 / EW / WC / v1 / v2 | 1 / 16 / 7 / 9 / 1 | 1 / 13 / 6 / 9 / 1 | same | own (v3, EW, WC) |
| QWK v3 upper = worst case; below / above; exact | 0.459; 4 / 13 | 0.467; 3 / 13; 14 | 0.47 [0.03, 0.69] | match (own point) |
| QWK EW upper; v1 upper | 0.040; 0.096 | 0.072; 0.139 | 0.07; 0.14 | match (own EW; v1 recount) |
| v3 lowest QWK; below | 0.429; 18 | unchanged | same | own |
| Consensus inside v3 range | 26 | 27 | same | own |
| Shift test v3 / EW / WC (point) | +0.254 / −0.095 / +0.016 | +0.238 / −0.127 / +0.032 | +0.24 [0.03, 0.45]; −0.13 [−0.28, 0.03]; +0.03 | match (own point; intervals from `pattern_effects_by_model.csv`) |
| Floor check, v1 upper below High (tag22 / main19 / strict7) | 20 / 17 / 6 | 17 / 14 / 4 | 17 | recount |
| Table XXI worst case (primary; ties lower; S29 gap; 2+ apart; flagged out) | 0.46; 0.35; 0.38; 0.46; 0.61 | 0.47; 0.36; 0.39; 0.46; 0.62 | first three | read from saved aggregates |
| Averaging models issue HIGH or CRITICAL under any change | none | none (EW own; v1 recount) | — | holds |

**No mismatches between my values and the implementer's.** The implementer did not list the "19%" → 22% figure, "decision kept 10 of 11" or the Table XII percentages. The range change "23% to 34%" → "24% to 34%" is implied by the NHIMG row but not flagged.

## 4. Paper locations to change (accepted text of `main.docx`, SHA-1 `937f79aa…`)

Old → new. Unmarked items are evidence-backed figure changes. Items marked [opinion] are wording proposals.

**Abstract**
1. "one missing fact changed the decision in 23% to 34% of tests" → "24% to 34%". NHIMG 24/101 = 23.8% is now the lowest of the six.
2. "and one blurred fact in 9% to 31%": **keep**. EW 10/112 = 8.9%. I withdraw my 4-card item 1.
3. "the exact level was recovered on 58%" → "64%".
4. "the averaging models never reached an urgent decision": keep.

**I-B**
5. "v3 does this on 18 of the 30 scenarios" → "19 of the 30".

**III-B**
6. Clause (4), "Any wording about whether misuse or another event happened is neither scored nor treated as unknown." Rewrite as in 4.1 below. [opinion]
7. "65% (331/510) of signals are assumed normal" → "61% (310/510)". "Only 3 of the 30 cards": unchanged.
8. Table IV: "331 (65%)" → "310 (61%)"; "60 (12%)" → "81 (16%)". The other rows are unchanged.

**III-D (S17)**
9. Table VI, behavior row: "Event wording only (...) | A" → "'Actual usage of the elevated permissions is not specified' | M". "8 other signals" stays 8.
10. Paragraph "... are about whether something happened, so they are event wording, and behavior stays assumed normal" → "... 'actual usage is not specified' says that use is unknown, so the three behavior signals are missing; 'no unauthorized modification is described' alone would leave them assumed normal". [opinion on wording]
11. "The two unknown credential facts do not change this card. Nor does the reading of the usage sentence: treating every assumed-normal signal of S17 as unknown leaves it CRITICAL." → "The five unknown facts (two credential, three behavior) do not change this card, and treating the eight remaining assumed-normal signals as unknown also leaves it CRITICAL." The facts are checked: F3b on S17 gives CRITICAL with no gap. [opinion on wording]
12. Table VII, "Exposure = max(D5, behavior)": high pass "0" → "100". The likelihood high pass is already Very high, so the rows below are unchanged.
13. Note under Table VII: "The two credential signals are missing" → "The two credential and three behavior signals are missing".
14. "v1 gave Low to Moderate, and the equal-weight average gave Low ... averaged with eleven assumed-normal ones" → "v1 gave Low to High, and the equal-weight average Low to Moderate ... averaged with eight assumed-normal and five missing ones, which count 0 at the lowest end".

**III-E**
15. Equal-weight paragraph: "On S17, ... averaged with eleven assumed-normal ones, which gave Low." → "... with eight assumed-normal and five missing ones, which gave Low at the lowest end (range Low to Moderate)."
16. NHIMG paragraph, "coded directly from the card text against the guide's own definitions". Depending on P-085: under (B), add "except usage on six cards, set to unknown by a later ruling to match the behavior coding"; under (A), no change. [opinion]

**IV-A, Table VIII**
17. Rows unchanged. "Source: results/2026-11-14-v2-baselines/" → the 7-card run, once committed.

**IV-E**
18. "430 automated tests" → "442".
19. "matched all 21,444 test rows" → "21,032".

**V-A**
20. "v3 resolves 12 of 30 ... the equal-weight average 16" → "11 of 30 ... 13". NHIMG 3, v1 10 and privilege only 12 are unchanged.
21. "six of its 18 flagged cards" → "19".
22. "the equal-weight average's baseline never exceeds Low at either end" is **false** (upper end Moderate on S02, S05, S08, S17, S21 and S22). → "the equal-weight average's lowest level never exceeds Low". "Never issue HIGH or CRITICAL ... before or after any change" holds.

**V-B, Table IX**
23. Caption: "106 NHIMG-based" → "101".
24. Missing, range opens: v3 "72% (43/60)" → "71% (36/51)"; NHIMG "6/14" → "6/12"; EW "42% (32/77)" → "46% (30/65)"; v2 same inputs "72% (36/50)" → "66% (27/41)".
25. Missing, decision changed: NHIMG "23% (3, 21)" → "24% (3, 21)"; EW "29% (32, 0)" → "27% (30, 0)"; WC "33% (37, 0)" → "29% (32, 0)".
26. Blurred, decision changed: NHIMG "11% (0, 12)" → "11% (0, 11)". EW "9% (10, 0)": unchanged.
27. Wrong, level changed: NHIMG "19%" → "18%"; WC "13%" → "11%".
28. False reassurance: NHIMG "24% (22/93)" → "22% (19/88)"; WC "11% (11/99)" → "10% (10/99)".
29. Unnecessary escalation: NHIMG "12% (9/74)" → "13% (9/69)"; WC "14% (14/98)" → "11% (11/98)".
30. Exact category: v3 "58% (7/12)" → "64% (7/11)"; EW "0% (0/16)" → "0% (0/13)"; WC "77% (23/30)" → "80% (24/30)"; v2 same inputs "60% (6/10)" → "67% (6/9)".

**Table X**
31. NHIMG: wrong "4, 12" → "4, 11". Missing and main moves are unchanged (recount: HIGH→INV 19, INV→HIGH 3, CRIT→INV 2).
32. v1: wrong "17, 8" → "17, 5". Missing moves are unchanged (MON→INV 21, LOW→INV 10).
33. EW: "32, 0 | MON→INV 21; LOW→INV 11 | 10, 12" → "30, 0 | MON→INV 19; LOW→INV 11 | 11, 12".
34. WC: "37, 0 | HIGH→CRIT 21; INV→HIGH 13; MON→HIGH 3 | 14, 11" → "32, 0 | HIGH→CRIT 23; INV→HIGH 6; MON→HIGH 3 | 11, 10".
35. v3: wrong "9, 24" → "9, 23". The note "all 12 downward moves came from over-reported values" holds.

**V-B text**
36. "changed their decision in 23% to 34% of tests" → "24% to 34%". "for v3 it was 29%, 32 of 112": unchanged.
37. "29 of its 32 ... 20 ... 9 ... 27 of the 29 ... S29 ... 9 of 32": unchanged. "v1 and the equal-weight average moved only up, and only to INVESTIGATE": holds.
38. "(77% against 72%)" → "(77% against 71%)".
39. "(43% against 30%)" → "(45% against 30%)".
40. "equally often (19% and 20%)" → "about equally often (22% and 20%)". [opinion: "equally" no longer fits]
41. "28% (own policy) to 29% (shared policy) ... inside the six models' band": holds (29/103 and 30/103; band 24% to 34%).

**V-C, Table XI and text** (v3 is unchanged from the 4-card list)
42. Title "12 resolved cards" → "11".
43. Rows (cards, miss, blur, wrong, total):
    - target criticality: 11, 6/11, 5/11, 7/19, 44% (18/41)
    - permission depth: 9, 5/9, 5/9, 5/18, 42% (15/36)
    - asset consequence: 11, 3/11, 2/11, 2/21, 16% (7/43)
    - least-privilege gap: unchanged
    - credential leakage: 2, 1/2, 1/2, 1/4, 3/8
    - boundary crossing: 3, 1/3, 1/3, 1/6, 3/12
    - credential mechanism: 3, 0/3, 0/3, 0/4, 0/10
    - [opinion] Credential leakage is now on 2 cards, so by the table's own note it could move to "other signals".
44. "12 resolved cards, 29% (65/226)" → "11 ..., 31% (61/195)"; "(30%, 27/91) ... (38%, 28/74)" → "(30%, 25/84) ... (42%, 28/67)"; "0 of 16 tests" → "0 of 10".
45. "On all 12 resolved cards ... (mean 2.4)" → "On all 11 ... (mean 2.5)". The second "the mean was 2.4" → "2.5" (2.455).
46. "They kept the decision itself on 11 of 12" → "10 of 11" (S29 still the exception).
47. "capability evidence in 8 of 12" → "8 of 11". "6 ... 5": unchanged.
48. "7 of 12 cards ... On the other 5 it needed 14 or 15" → "7 of 11 ... other 4 ... 14 or 15".

**V-D, Table XII and text**
49. v3: "331 | 21% | 15% | 4% (all S29)" → "310 | 20% | 14% | 4% (all S29)".
50. v1: "331 | 56% | 24% | 22%" → "310 | 53% | 25% | 23%".
51. EW: "331 | 39% | 13% | 13%" → "310 | 25% | 8% | 8%".
52. Privilege only: unchanged.
53. WC: "331 | 21% | n/a | 21%" → "310 | 20% | n/a | 20%".
54. v2 same inputs: "331 | 12% | 12% | 3% (all S01)" → "310 | 11% | 11% | 3% (all S01)".
55. "raised the upper level in 21% of 331 tests and opened a gap flag in 15%" → "20% of 310 ... 14%". "4% (12 tests, all on S29)": unchanged.
56. "against 16 of 30 for the equal-weight average" → "13 of 30". v1 9, v2 1 and "On S17 it changed nothing" hold.
57. "With 65% of facts assumed normal" → "61%".

**V-E**
58. "+0.25 [0.06, 0.46]" → "+0.24 [0.03, 0.45]". "The only model whose interval excluded zero" and "both intervals include zero" hold (EW −0.13 [−0.28, 0.03]; v1 −0.05 [−0.24, 0.16]).

**V-F**
59. Table XIII worst case: "0.46 [0.05, 0.67] | 4/13 | −0.03; 0.89" → "0.47 [0.03, 0.69] | 3/13 | −0.04; 0.86". The other rows are unchanged.
60. "The consensus fell inside v3's range on 26 of 30" → "27 of 30". (The separate "High or Very high on 26 of 30" is about the consensus and is unchanged.)
61. "(worst case) agreed slightly better (0.46)" → "(0.47)"; "tau-b 0.63 against 0.36" → "against 0.37".
62. "v1's stayed below High on 20" → "17". Under option (B) of P-085 the NHIMG figures in V-F would also move (K2).

**V-G**
63. "On the 7 cards ... 71% (29/41) ..., against 27% (11/41)" → "On the 6 cards ... 91% (29/32) ..., against 34% (11/32)". The QWK, 21 of 30, 8 and 1, and 6 of 8 are unchanged.

**VI**
64. "pinned the exact level on only 7 of 12" → "7 of 11".
65. "about two-thirds of inputs rest on it" → "about three-fifths (61%)". [opinion on wording]
66. "averaged with eleven assumed-normal ones" → "eight assumed-normal and five missing ones".
67. "(0.43 to 0.46, tentatively)" → "(0.43 to 0.47, tentatively)". "tau-b 0.40": unchanged (lowest ends).

**VII**
68. "two-thirds of the inputs were not mentioned" → "three-fifths (61%)". [opinion on wording]
69. "on S17 they gave Low or Low to Moderate" → "Low to Moderate (equal-weight) and Low to High (v1)". [opinion: the averaging argument now rests on the lowest end and on decisions]
70. "on 8 of 12 cards ... only 7 of 12" → "8 of 11 ... 7 of 11".

**VIII**
71. "65% of inputs are assumed normal" → "61%". [opinion] "Coding after results" covers this recode in general terms. The researcher ruled out detailed disclosures (P-081(b)), so I do not re-propose them.

**X**
72. "changed their decision in 23% to 34%" → "24% to 34%". "82% ... 28%": unchanged.

**Appendix A**
73. A-A: "430 automated tests" → "442".
74. "./run-report5-all-models-java.sh and ./run-coverage-completion-java.sh reproduce the tests" is **now true** (wrappers fixed; verified for `run-three-model-java.sh`). The two v2-on-v3 runners are not in any wrapper. Add "mvn test, then `java -cp target/classes ...V2RefOnV3Inputs` and `...V2RefMseAndAssumedNormal`". [opinion on wording]
75. Table XVI: add the 7-card run and the two-extremes run once committed. "Recoded inputs fac5b58", "One-fact tests ... b702eb8", "v2 on the v3 inputs 18063ab / 6f6fe2c" and "Expert agreement 05b8280" are superseded as sources of the reported figures.
76. A-D "Coding rule: remaining clauses": add the behavior clause if it does not go into III-B (4.1 below).

**Table XIX**
77. NHIMG: "missing facts changed 23% of decisions" → "24%".
78. Equal-weight: "(S17: Low where the experts gave Very high)" → "(S17: Low to Moderate ...)".
79. Worst case: "27 of 30 cards at HIGH or above; QWK 0.46" → "28 of 30 ...; QWK 0.47". v1 "Never reached HIGH or CRITICAL" and v2 "29%, QWK 0.46": hold.

**Appendix B**
80. Table XXI worst-case column: "0.46" → "0.47"; "0.35" → "0.36"; "0.38" → "0.39"; "0.46" unchanged; "0.61" → "0.62". "In no row the comparison with worst case [is rejected]" holds (ties-lower p 0.083).
81. B-C: "18 of the 30 scenarios: 12 end at INVESTIGATE and 6" → "19 ...: 13 ... and 6".
82. Table XXII: add "S24 | Moderate to High | INVESTIGATE" between S23 and S25.

**4.1 Coding-rule text and a one-sentence rule** [opinion]
- **Paper III-B, clause (4).** Proposed text, if the researcher keeps the 7-card result: "(4) Behavior signals are coded missing when the card says that the identity's use, or the record that would show its use, is unknown or not supplied; wording that no anomaly or misuse is described, reported or evidenced is an observation and leaves them assumed normal. Other event wording is neither scored nor treated as unknown."
- **Caveat.** Applied blind, this sentence also makes S19, and arguably S03 and S30, missing (K1). Writing a sentence that gives exactly the seven cards needs a record clause limited to "access log(s)". I would not defend that. If the researcher keeps seven, the paper should state that line honestly: "the record clause covers access logs only".
- **`arm-coding-rule-v2.md`** (not edited, owner research-modeler):
  - In T2, remove "usage of a permission" and "use by others" from the event list, or qualify them.
  - In T2's "A record whose role ... opens none" bullet, add "except the behavior signals, which become missing (2026-12-05 ruling)", or restrict it to S03, S19 and S30 with a reason.
  - In 2.4(a), remove S08 and S21 (or all five).
  - In 2.4(f) (S17 usage), change "reads it as an event" to "missing (2026-12-05 ruling)".
  - Line 330: the S08 D2.3 row is still correct for D2.3, but note that the same record now opens D3.
- **`nhimg-card-scores.md` 2.5:** under P-085 (B), add a sentence that usage is U when the use of the identity by others is stated unknown. That is a new meaning of U.

**4.2 Not caused by this recode, still in this file** [evidence-backed]
- Header line: "Practicum report, November 2026".
- Several references end "Accessed: [date]".

## 5. Two-extremes coding sensitivity

**5.1 Recomputed.** [evidence-backed, own code]
- My N (every M cell → A, value 0) and M (every A cell → M) constructions equal the implementer's input files on all 510 Arm 2 cells.
- v3, equal-weight and worst case: my range, decision and gap equal `per_card_N_C_M.csv` on 90 of 90 card × coding results per model, with 0 mismatches.
- Group counts, own code:

| Model | (a) | (b) | (c) | (d) | Source |
|---|---|---|---|---|---|
| v3 | 9 (S01 S02 S07 S11 S15 S20 S22 S23 S29) | 9 | 21 | 0 | own |
| Equal-weight | 28 | 28 | 2 (S05 S09) | 0 | own |
| Worst case | 9 (same as v3) | 21 | 9 | 0 | own |
| NHIMG-based | 10 | 16 | 14 | 0 | recount of CSV |
| v1 | 27 | 27 | 3 | 0 | recount of CSV |
| Privilege only | 13 | 13 | 17 | 0 | recount of CSV |
| v2 (ref) shared | 3 (S01 S15 S22) | 3 | 27 | 0 | recount of CSV |
| v2 (ref) own policy | 3 | 3 | 14 | 13 | implementer's lists (sums to 30) |

- All of these equal `group_counts_and_cards.md`.
- The NHIMG N column equals the saved coverage-completion `F3-N-b` rows on 30 of 30 cards (range and decision), and its C column equals the NHIMG baseline. M = C on all 30. Four cards have no U code, so N = C on them trivially: S01, S05, S06 and S21.
- `m_reproduction_check.txt` is consistent with my F3b counts: v3 1, EW 13, WC 6.

**5.2 Is the NHIMG N extreme pre-declared?** [evidence-backed]
- Yes, for the operation. Plan 11.2a (in the 2026-11-14 snapshot `a3126f7`; P-030; assumptions register 4.6.2, "Accepted (amendment) 2026-11-11") defines "F3-N (reverse): U → the factor's Low point (exposure 1, age 1, ownership 1, usage 2), and impact U parts → their lowest values. (a) one at a time; (b) all at once".
- The run reuses the saved F3-N-b rows; it does not reimplement the operation.
- [opinion] Its use as the NHIMG "N" arm of a two-extremes comparison is new and post hoc, like the comparison itself (a researcher request of 2026-12-05). The README should say "pre-declared operation, post-hoc use".

**5.3 What a reader must be told** [evidence-backed]
- **Invariance.** The N and M input files built from the pre-recode inputs are identical to those built from the 7-card inputs (checked on all 30 cards). For v3, equal-weight, worst case, v1, privilege only and v2, the two extremes do not depend on Q155 or on K1: they bracket any boundary choice. This is the strongest use of the sensitivity.
- **v3 low pass.** v3's lowest level is identical under N, C and M on every card, because A and M both count 0 in the low pass. Every v3 N-vs-M difference is therefore the INVESTIGATE lift of the gap rule, so (a) = (b) and (d) = 0 by construction. The 9 cards are v3's cards whose lowest level is below Moderate.
- **NHIMG asymmetry.** For NHIMG, M = C (no A code, N9), so its (b) is "as coded above all-unknown-as-low". That is a different contrast from the other models' M − N. It does depend on the recode: the five new U usage codes enter N. It also depends on P-085.
- **v2 own policy, (d) = 13.** All 13 cards are HIGH or CRITICAL under N (for example S03, S14, S17, S18, S30). Under M, any A → M makes the card incomplete for v2, and its own policy returns the evidence-gap action. The analysis orders that action as INVESTIGATE, so it counts as lower. This is the mechanism behind the paper's v2 82% (9 up, 97 down) and V-G's 91% (29/32). It is not a coding effect. [opinion] If reported, present it as "the own policy replaces a matrix decision with the evidence-gap action", not as "less urgent".

## 6. Wrapper fix and rebased tests

- [evidence-backed] **Wrappers.**
  - The three scripts skip `V2RefOnV3Inputs.java` (the only file that imports `com.nhi.experiment.azure`) and `V2RefMseAndAssumedNormal.java` (which imports it). No other source under `models/`, `data/` or `experiments/` references either class.
  - The wrappers compile and run CLI runners; they run no tests, so excluding two classes from their compile list removes no check.
  - I ran `./run-three-model-java.sh` on the current inputs: all 11 output files are byte-identical to `results/2026-12-05-behavior-recode-7cards/baselines/java/output/`.
  - The two excluded runners are reproducible only through the Maven-built classes (Appendix A item 74).
- [evidence-backed] **Rebased tests.**
  - `CoverageRegressionTest` (5 runner calls), `UiRunByteIdentityTest.defaultInputsReproduceTheRecordedCliFolders` and `UiControllerTest.swapOnly...` now read `results/2026-12-05-behavior-recode-7cards/before_inputs/scenarios_v3_signals_pre-2026-12-05.json`. That file is byte-identical to HEAD's `scenarios_v3_signals.json`, the input the 2026-11-13 folders were recorded on. The byte-identity assertions themselves are unchanged. So **the code-regression guard is as strong as before**.
  - The other edits change expected values only, and every changed number matches my recomputation: 310/327; 15 eligible; 41/70, 26/70, 26/123; B3 HIGH or above 28 and 29; complete cards 6 and 3; v2 (ref) MSE 9; F3a 310/33/64; swap trigger sets.
  - The one removal (S24 from the V3PipelineTest MSE map) follows from S24 leaving the eligible set.
- [evidence-backed] **What is lost or weak.**
  - (a) The pre-recode copy is in an untracked `results/` folder. Until it is committed, a fresh checkout would hand the runner a missing path in `CoverageRegressionTest`'s `@BeforeAll` (no `assumeTrue` guards it), so the class would likely error instead of skipping. I inferred this from the code and did not run it.
  - (b) No byte-identity test ties the current inputs to the saved 7-card outputs. The current-input checks are counts only.
  - (c) `behaviorSignalsAreMissingOnTheSevenUseUnknownCardsOnly` asserts M on the 7 cards and "not M" on the 8 named cards, but not on the other 15. Only the aggregate count test (81 M) guards them. Its set variable is still called `four`.
  - (d) The comment in `V3PerturbationHarnessTest` still says "S05, S17, S22, S24", and the UI test name says "default inputs" while it runs on the pre-recode copy.
  - [opinion] (a) and (b) matter for the submission. (c) and (d) are hygiene (P-086).

## 7. Earlier critique items

- **B1** (coding rule and worked example contradict the data): **open**. Unchanged in `main.docx` and in `arm-coding-rule-v2.md`. Now K3.
- **B2** (boundary narrower than T1): **partly resolved** by the Q155 ruling (S02, S08 and S21 added; absence-of-anomaly wording kept A, which I accept as a defensible line). Still not written as a rule. The record class is now split (K1).
- **B3** (stale paper locations): open. The list is replaced by section 4.
- **B4**: the resolved items carry over, with one **self-correction**. My 4-card item "abstract blurred range is now 10% to 31%" is withdrawn for the 7-card data: EW blurred 10/112 = 8.9%, so "9% to 31%" holds. New in the same spirit: "23% to 34%" → "24% to 34%".
- **B5**: holds and is wider. The equal-weight upper end reaches Moderate on six cards.
- **B6**: **partly resolved**.
  - Wrappers fixed and verified (byte-identical).
  - Before/after diff now row-keyed (`diff_files.csv`, 176 file pairs).
  - Old-contract sync checked: Q156 resolved (section 1.2).
  - Still open: no commit, and `run.json` has no SHA.
- **B7** (assertions replaced by a print): **resolved**. Four assertions were restored with the new values (lines 301–304 of the v2-on-v3 script), and my values match them.
- **B8**: not rechecked.
- **P-083**: three of four parts are done (wrappers, assertions, keyed diff). The commit and Table XVI part is still open.

## 8. Language

- [evidence-backed] `run.json`, the READMEs and the handoff say "verification ... not validation" and "post hoc, exploratory". The two-extremes README does too.
- [opinion] Nothing here supports an evaluation claim. Every figure is on development cards S01–S30, recoded post hoc by non-blind coders. The two-extremes result describes model mechanics. It is not evidence that any model is right.

## Sources

No new external sources. Repository material only: the synthetic cards and the project's own code, data, plans and results.
