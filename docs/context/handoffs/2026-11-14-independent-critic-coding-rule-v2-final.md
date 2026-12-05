# Handoff: independent-critic, final coding rule v2 check (2026-11-14)

## What was reviewed
- `docs/research/arm-coding-rule-v2.md` (final: rule text, tests T1-T8, 34-cell table).
- The researcher's rulings Q94-Q108 at the end of `DECISIONS.md`, including S16 D6.2 S:25 to A, which makes 35 cells.
- All 30 cards in `review_cards.json` against all 510 cells per arm in `scenarios_v3_signals.json`.
- SPEC_v3 sections 2-4, `evidence-labels-ai.md`, and my 2026-11-14 Arm 1 critique.
- Own `python3 -I` scripts in the session scratch directory (not in the repository):
  - a sentence scan, which found 109 sentences;
  - the 35-cell list applied with old-code asserts;
  - counts and alternative scenarios.
- Data hashes: signals `9bba3e7e4c154cac08d60979b78841ab2bbd824c7fb6be0d1ee0c5328a5632fd`, cards
  `5cc75a81b023eea152a0bbca3cf98981209b01dc6db0d905412459815e1943aa` (both untracked in git).

## Critique file
`docs/critique/2026-11-14-critique-coding-rule-v2-final.md`. Verdict: **needs fixes before applying**. The 35 cells
themselves are right.

## Top-ranked items
1. S01 and S29 are the same kind of sentence, coded opposite ways. T1b is lexical (the word "inventory"). The AI
   label coder read the two sentences the other way round.
2. The document still gives the 34-cell counts. The final counts are Arm 1 345/97/12/46/7/3 and Arm 2
   328/97/12/63/7/3, with 109 evidenced cells. The complete-card lists are unchanged. The R11 precondition is on S04
   only.
3. Under T3 as written, S02, S08 and S15 D6.2 (M) would be A.
4. S28 D6.2 ("exact volume") and the S26 network route were ruled "no change" with no written test.
5. Section 0.4 is wrong: 30 of 35 cells change a bound, not 2. The disclosure has errors:
   - "19 credential/exposure cells" includes 2 D4.1 cells;
   - 5 supported cells move to R or M, not 2;
   - it leaves out S16.
6. The label reconciliation leaves out S29 (labels FULL), S28, S10, S30 and S17.

## Resolved from earlier critiques
From the 2026-11-14 Arm 1 coding critique:
- item 3 (D4.3 exception), item 6 (S13, S16) and item 7 (S23);
- S19 D6.1 and S21 D6.1;
- the pairs S06/S08, S16/S20 and S21-S22 against S02/S05/S07.

S29 D4.3 is partly resolved. P-066 (blind second coder) and C5 are open. One self-correction: my earlier "consistent"
verdicts on S02, S08 and S15 D6.2 used a broader mapping than T3.

## Proposals and questions added
- No new `DECISIONS.md` proposals.
- Questions added to `OPEN_QUESTIONS.md`:
  - Q109: S01 against S29;
  - Q110: D6.2 on S02, S08 and S15;
  - Q111: S28 volume and S26 route;
  - Q112: S18 and S17 D6.2 under the Q108 test.

## What the research-modeler should address next
1. Get the researcher's rulings on Q109-Q111 (Q112 optional), then update the list.
2. Update sections 0.4, 2.2a, 3.1-3.3, 5 and 6 step 5 to the 35-cell figures (or the figures after the new rulings).
3. Rewrite the disclosure sentences in critique section 4.1. Widen the reconciliation paragraph (section 4.2).
4. If T1b stays a word test, say so in the rule text. Add to T1b the condition "the field carrying the fact states a
   value" so that S08, S11 and S15 are clearly outside it.
5. Then the java-implementer applies the list. Step 5 must check the corrected counts.
