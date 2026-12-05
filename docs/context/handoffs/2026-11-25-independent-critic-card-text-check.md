# Handoff: card-text check for the unanchored round (independent-critic, 2026-11-25)

- **Reviewed:**
  - the researcher's rating-tool card file (session scratchpad, not copied into the repository; SHA-256 `0045997f...c8f6`);
  - `docs/nhi-v3-reference/data/review_cards.json`;
  - the Arm 2 codes in `scenarios_v3_signals_v2.json`;
  - coding rule v2 (`docs/research/arm-coding-rule-v2.md`);
  - the Report 5 scenario file `src/main/resources/nhi5/scenarios.json`.

  **No rating file was opened, searched for or read.** No rating result is used.
- **Critique:** `docs/critique/2026-11-25-critique-card-text-check.md`. It contains input codes, so do not send it to the blind second coder.
- **Counts:** 1 same (S29), 1 minor (S01), 28 material. Of the 28, 14 differ in a stated fact and 14 only in explicit-unknown wording.
- **Top items:**
  1. The tool showed the Report 5 descriptions: exact on 18/30, and with score annotations removed on 12/30. It did not show the review cards. The comparison with card-coded inputs is therefore not like-for-like, and the item 0 leave-out sensitivity would leave 2 cards.
  2. The models had facts the experts did not see: tiers on 8 cards, recovery times, the S03 and S24 permission bounds, S24 "verified" isolation, the S18 route and the S23 edge routing.
  3. Experts saw events or confirmed states that the cards state as not established: S24, S14, S12, S26.
  4. Action and scoring cues remain in the tool text: S02 and S22 "investigation", S13, S23.
  5. Plan section 6 is confounded by the text change.
- **Resolved or updated:**
  - The 2026-11-11 point "card rewritten after Report 5" is confirmed for all cards.
  - Circularity is still open.
  - Q141 is partly answered: order is fixed and the scale labels are known. Whether definitions were on screen, and whether experts could see each other's answers, are still open.
- **Added:** Proposed P-078 (as-shown recode as the like-for-like input) and P-079 (fact-card and cue sensitivities; section 6 label; disclosure). Questions Q143 (blocks the run) and Q144. `SOURCES.md` is unchanged, because no new source was used.
- **Next for the research-modeler:**
  1. Bring Q143 to the researcher before any extract is made.
  2. If option A is chosen, prepare an as-shown coding pack for a coder who has not seen the current codes.
  3. Amend plan section 3 item 0, section 5.3 and section 6 accordingly. These are amendments to a plan that is not yet accepted, so they are still pre-specification.
  4. Ask the researcher which text the anchored round showed.
