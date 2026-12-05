# 2026-11-28 research-modeler: unsure-sentence wording fixes

## What was done
- Applied wording fixes from `docs/critique/2026-11-27-critique-unsure-sentences.md` to
  `docs/research/paper-draft.md`, following the researcher's 2026-11-28 rulings:
  - Item 1 (2.5 Standing): "no anchor" replaced by "no draft was shown in this round ... carry-over from the earlier
    drafts cannot be ruled out".
  - Item 3 (2.5 data handling): structure check opened "by mistake"; field lengths separated from counts, "not tabulated
    or used".
  - Item 4 (abstract, 3.8 headline): "moderately" dropped; headline tag now "[evidence-backed]". No Landis and Koch.
  - Item 5 (3.8 Exploratory): 26 of 30 for both v3 and the NHIMG-based model, NHIMG-based ranges wider, count from the
    card-by-card results file; "critic's count" removed.
  - Item 6 (3.8 Exploratory): "no evidence of a difference" limited to partial/full; breach-analogue given as
    descriptive (0.43, 0.36 on 8, difference 0.07, no interval).
  - Item 7 (3.8 expert reference): 47% share replaced by the saved 95% interval (0.35 to 0.89).
  - Item 9 (Discussion): comparison tagged [evidence-backed] (Tables 5 and 5a), "worst-signal view" [opinion].
  - Item 13 (A.5 E1): "met in the round used as the reference: no draft or model output was shown". No card-text
    mention.
  - Items 2, 8, 10, 11, 12: unchanged.
- Numbers verified (fact): alpha 0.676 [0.351 to 0.886] (`expert_reference_and_gate.csv`); partial minus full 0.09
  [-0.29 to 0.43], tagged 0.43, untagged 0.36 (n 8), difference 0.07 descriptive (`exploratory_v3_groups.csv`);
  range coverage v3 26/30 (mean width 1.20 levels), NHIMG-based 26/30 (1.80), recomputed with `python3 -I` from
  `card_by_card_consensus_and_models.csv` (throwaway, not kept).

## Files changed
- `docs/research/paper-draft.md`
- `docs/context/DECISIONS.md` (one bullet: 2026-11-28 rulings on items 2, 4, 7, 13; no status changes)
- `docs/context/STATE.md` (Research section, 2026-11-28 update)
- This handoff. Pre-edit copy: scratchpad `paper-draft.pre-unsure-fixes.md` (session-only).

## Decisions proposed
- None.

## Sources added
- None.

## Next agent
- Researcher: decide whether "moderately" should also go at the two places outside 3.8 and the abstract (Discussion
  answer paragraph, about line 920; Conclusion, about line 1040). Not changed, since the ruling named 3.8 and the
  abstract only.
- Note: the data-availability sentence (about line 1184) already says "subject to the experts' consent"; left as is
  under the item 2 ruling.

## Open questions
- None new.
