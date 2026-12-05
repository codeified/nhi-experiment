# Handoff: independent-critic, 10-card behavior recode (final check), 2026-12-05

**Critique:** `docs/critique/2026-12-05-critique-behavior-recode-10cards.md` (supersedes the 4-card and 7-card critiques' numbers).

## What was reviewed
- The rulings "P-085 answered" and "Behavior recode extended to 10 cards" (DECISIONS.md).
- `results/2026-12-05-behavior-recode-10cards/` (README, run.json, paper_figures_changed.md, paper_numbers_before_after.csv, nhimg_equality_check.txt, ten_cards_before_after_arm2.csv, before_inputs/, pack_regenerated/, subfolders).
- `results/2026-12-05-two-extremes-coding/` (rebuilt), and the implementer handoff addendum 3.
- `review_cards.json`, both scenario files, both NHIMG files, the regenerated contract, and `arm-coding-rule-v2.md`.
- The current master `docs/research/ieee/main.docx` (SHA-1 `e9ca971c…`, 11:43, with round 6a): accepted text only.
- Own code throughout (scratch folder, `python3 -I`); saved Java CSVs for recounts; no raw expert ratings.

## Verified
- **Input diff:** 60 cells per scenario file (D3.1-D3.3, A → M, 10 cards, both arms), nothing else.
- **NHIMG and contract:** both NHIMG files equal their pre-recode codes (status note only). The contract is reproduced in every field (eligible 14; 37/65, 24/65, 24/113).
- **Baselines:** per-card v3 (S03 and S24 gain a gap; decisions unchanged on all 30); v3 resolved 10, flagged 20, 7 at HIGH.
- **Paper figures:** Table IV 301/90; Table IX v3 and equal-weight; exact category v3 7/10; Table XI 55/175; minimum evidence 10/10, mean 2.50; Table XII 301/51/33/12; all-at-once counts; V-G 24/27 and 10/27; QWK 0.50, tau-b 0.45, −0.08 (p 0.65); shift test +0.24 [0.03, 0.45]; floor check 15/22.
- **NHIMG equality:** checked independently, including +0.17 (0.4286 − 0.2571) and Holm p 0.046 (inputs unchanged; same Holm rank).
- **Two extremes:** v3, equal-weight and worst case 90/90 each, with the card lists; NHIMG 9/15/15/0.

## Mismatches
- **Consensus inside v3's range:** the handoff says 27; the data say **28/30** (outside: S12, S29). The run's own `counts_below_equal_above_in_range.csv` also says 28.
- **Worst-case exact category:** the handoff says 24/30; the data say **25/30 (83%)**. The run's `mse_cards.csv` has 20 trivial plus 5 solved.

## Top-ranked items
1. **L1, boundary.** The one-sentence rule gives the 10 ruled cards plus **S23** if "use" includes retrieval or access by others, which the ruling relies on for S02 and S05. S14 is a weaker candidate. It gives 8 (without S02 and S05) if "use" is read strictly. Adding S23 changes no v3 decision; it moves worst case on S23 to CRITICAL and the v3 upper-end and worst-case QWK from 0.505 to 0.486.
2. **L2, direction of the post-hoc effect.** The primary figures are unchanged by construction. The upper-end and averaging-model upper figures moved toward the experts. "Exact level 58% → 70%" (in the abstract) is a denominator effect. v3 minus worst case widened (−0.03 → −0.08); the shift-test lower bound fell to 0.03.
3. **L3:** the two mismatches above.
4. **L4:** round 6a is verified, but the table note "which the coding rule does not score (Section III-B)" now points to text that was removed. "the record of its use" in the S17 paragraph is the wrong branch of the rule.
5. **L5:** `arm-coding-rule-v2.md` (T2, (f), E9, 2.4) still contradicts the data.
6. **L6:** 95 numbered old → new locations, items 1-87 in the paper (critique section 6).

## Resolved
- 7-card K1, by the 10-card ruling.
- 7-card K2, by P-085 option A (verified).
- 7-card K3 partly: the paper is done in round 6a; the coding-rule document is open.
- Q157 and Q158 marked answered.
- Self-critique: my 7-card check of the blind rule missed S23.

## Added
- **Proposal:** P-087 (scope of "use" in the behavior rule: (i) add S23, (ii) write a separating clause, or (iii) blind second coder).
- **Question:** Q159.

## Next, for the research-modeler
- Bring Q159 / P-087 to the researcher before the coding rule is final.
- Update `arm-coding-rule-v2.md` (critique items 88-94).
- Update the stale contract counts in `SPEC_v3.md` lines 161 and 168-169 and in the reference README lines 59-60 (item 95).
- Use 28/30 and 25/30 (83%), not the handoff's 27 and 24, when the paper is edited.
- Decide the wording items marked [opinion] (4, 8, 14, 37, 47, 63, 73, 75, 78, 81, 82).

## For the java-implementer
- Correct the two figures in the handoff and README.
- Commit the 10-card and two-extremes runs, record the SHA in `run.json` and in Table XVI (P-083, P-086).
