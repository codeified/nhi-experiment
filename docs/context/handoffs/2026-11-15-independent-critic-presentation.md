# Handoff: presentation critique (independent-critic, 2026-11-15)

## What was reviewed
The 33-slide deck (read-only copy in the session scratch area; `deck.json` order): visible text and speaker notes.
I checked it against:
- the `results/2026-11-14-v2-*` folders, including the S29-gap folder;
- `DECISIONS.md`;
- `paper-results-discussion-draft.md`;
- my 2026-11-13 and 2026-11-14 critiques.

I recomputed the two main-session number sets with my own `python3 -I` scripts, kept outside the repository. No
name is written anywhere.

## Critique file
`docs/critique/2026-11-15-critique-presentation.md`

## Verified
- Point-baseline split (eval-all): all ten figures reproduce.
- v3 against the experts:
  - lowest level 25/29, decision 25/29;
  - range vs gap 25/29 (15 both, 10 neither) under the "either expert gave a range" rule; 24/29 under the primary
    rule;
  - consensus level distributions reproduce.
- Corrections to that slide: "the other 23 match" should be 22 (S15 also differs). Lowest level and decision match
  together on 24/29.

## Top-ranked items
1. **v3-vs-experts "why" column (High).** On S01, S05, S21, S26 and S28 both experts kept every displayed value.
   S04 is a 1-1 split rounded up. S05 and S21 come from the tool displaying damage as "?".
2. **"Pre-registered" (High).** The analysis plan is a draft. "Settings fixed before results" contradicts the
   disclosures slide.
3. **finding1 is stale (High).** On the recoded inputs the v3 swap reaches 21 cells on 16 cards (Arm 1) and 38 on 25
   (Arm 2), with 0 decision changes and 3 of 2,876 rows. F3b was run.
4. **Minimum evidence (High).** "Two or three facts hold most priorities" covers 13 resolved cards, with the other
   inputs held at assumed normal.
5. **Medium items.** x/y and the 29-card base on the agreement slides. The direction wording (9 of the 29
   down-moves are Critical to High; worst case is not an averaging model). The arm for 12/331. "v2" on the v1
   slide. Contradictions on the defensible slide. The least-privilege "top driver" claim. Azure "planted /
   pre-registered" wording. A missing limit: guide-based inputs are AI first-pass codes.

## Self-correction
My 2026-11-13 claim that "the drafts-derived low end equals v3 on 30/30" holds for the drafts file, but not for what
the tool displayed and derived (S05 and S21).

## Resolved earlier items
- Rerun item 1 (point-baseline lead): resolved in the deck.
- Rerun item 2 (20/30): resolved in the deck.
- Rerun item 5: resolved in the deck.
- Rerun item 3: partly resolved (the S29 cause is in the notes only).
- Still open: C2, C5 and P-066.

## Added
- Proposals P-073 (per-card attribution of expert differences) and P-074 (re-state the swap finding on the recoded
  inputs).
- Questions Q127 (the tool's display of S05 and S21) and Q128 ("pre-registered" wording).
- `STATE.md`: critic line dated 2026-11-15.

## For the research-modeler next
1. Apply the replacement wording in critique sections 3, 5 and 6 (deck owner) and the same points in the paper
   draft: sections 10.5, 10.7 and the per-card text.
2. Add the card-base sentences in section 4.1. Use the x/y table in 4.2 and the v2/v3 naming line in 4.3.
3. Re-state the swap result (P-074) in the draft and in the methods.
4. Ask the researcher about Q127 and Q128.
