# Handoff: independent-critic, MSE slides check (2026-11-15)

**Reviewed:** viewer-copy slides mse, mse-caveats, question (Sufficiency card), summary (What we found), conclusion
(What it showed), learnings (item 3), against Arm 2 `results/2026-11-14-v2-coverage-completion/java/output/mse_*.csv`.
I also ran my own exhaustive v3 search with the Python reference.

**Critique file:** `docs/critique/2026-11-15-critique-mse-slides.md`

**Verdict:** every number reproduces, but the slides are not fine yet.

**Top items:**
1. (High) "Holds only because the rest is assumed normal" is wrong for the floor. The minimum facts hold the floor
   whatever the other inputs are: all A values are 0 and v3 never decreases when an input rises. What rests on
   assumptions is the held level, and any error from them runs upward. The 7.9 / 8.5 average is a 3.1 / 14-15
   split. This corrects my own 15 Nov wording.
2. (Medium) The mse body gives "consequence 12 of 12 ... verify first" without the selection caveat, which breaks
   the 14 Nov ruling. Capability is partly selected too.
3. (Medium) "Keeps its action" holds on 11 of 12. On S29 the decision becomes Investigate with a gap flag.
4. (Low) Smaller fixes: add "on these cards" to the additive claim; "two or three" is wrong for privilege only,
   guide-based and worst case; counts only for N = 3; S09's gap comes from a partly known fact; the verify-first
   order in the notes; the question notes name only two questions.

**Resolved:** 14 Nov selection item, partly resolved (caveat 4). 15 Nov item 4: the base is resolved and the
framing is superseded.

**Proposals added:** P-075 (re-state the minimum-evidence claim). **Questions added:** none.

**Next for research-modeler:** apply the exact rewordings in sections 1-4 of the critique to the slides and to
any paper-draft text that says the facts hold "only because" the rest is assumed normal. Report the
assumption-inclusive split, not the mean alone.
