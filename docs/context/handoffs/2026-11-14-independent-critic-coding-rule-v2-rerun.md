# Handoff: coding-rule v2 re-run verified (independent-critic, 2026-11-14)

## What was reviewed
- Commits `fac5b58` (data), `ddb3f10` and `cd28814` (code), and `b702eb8` (results).
- The ten `results/2026-11-14-v2-*` folders.
- `arm-coding-rule-v2.md` section 2.2 and `report5-protocol-all-models.md` section 1a.
- DECISIONS Q67 and Q94-Q113.
- The java-implementer re-run handoff.

All numbers were recomputed with the critic's own `python3 -I` scripts, kept in the session scratch area outside the
repository. No implementer cross-check script was used.

## Critique file
`docs/critique/2026-11-14-critique-coding-rule-v2-rerun.md`. It contains model output and agreement figures. Do not
show it to the blind second coder. No participants are named.

## Verdict
Every requested figure reproduces:
- data diff (38 cells; guide-based S04 only);
- 330/330 baselines and the decision-change lists;
- every stress-test row (20,132 signal-model, 1,312 guide-based) and all summaries;
- the Q67 rule and old-data diff;
- the Report 5 rows (4,210 + 382) and 48/67, 28/67, 26/116;
- all QWK figures;
- 0 name hits.

No headline number is wrong.

## Top-ranked items
1. Report 5 missing/degraded "sensitive" cells on all 30 cards are mostly sensitive by construction (guide-based 92
   of 98; v3 45 of 93). Lead with point-baseline rows (v3 48/67, guide-based 6/14).
2. S29 is the only v3 decision change. v3 label agreement falls to 20/30 (Arm 1) and 19/30 (Arm 2); the plan still
   cites 21/30.
3. v3 upper-end and decision QWK rose after a recode ruled with the expert data seen. Worst case 0.11 is not an
   improvement: its interval [-0.07, 0.33] overlaps the earlier one, and exact agreement fell from 0.45 to 0.38.
4. `note.md` item 2 gives the wrong cause for worst case's two down-moves. They are S23 and S29, not the M-to-A
   cells.
5. Worst-case degraded rows on S04 are degenerate in fact.
6. The G5 change is real; it does not depend on the number of resamples.

## Resolved
- Apply-ready critique items 1-3.
- Commit/tag before runs, for this re-run.

## Still open
P-066, C5, C2.

## Proposals and questions added
- P-071 (point-baseline lead figure in the Report 5 table).
- P-072 (S29-as-gap sensitivity row; replace "21/30").
- Q125 (S04 worst-case degraded status).
- Q126 (report all three agreement outcomes in the disclosure).

## What the research-modeler should address next
1. Wording for the deck and paper per critique section 3. Avoid "83%/92.5% sensitive to missing evidence", "worst
   case improved" and "generic".
2. Correct analysis-plan 5.1 and line 708 (21/30 is superseded), and decide on P-072.
3. Disclosure text for the recode's effect on expert agreement (Q126).
4. Ask the java-implementer to fix `note.md` item 2 and the 0.361 rounding, and, if P-071 is accepted, to add the
   point-baseline line.
