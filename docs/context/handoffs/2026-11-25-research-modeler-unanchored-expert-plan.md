# Handoff: analysis plan for the unanchored expert round, final state after clean-up (research-modeler, 2026-11-25)

This note replaces the first version of this handoff, which described a plan file that no longer exists.

## Coordination error (facts)
- Two research-modeler runs on 2026-11-25 wrote overlapping material for the unanchored round.
- **Run 1 (finished first)** opened the two raw rating files for a structure check only (`python3 -I`, scratch area,
  outside the repository). Counts: each expert 30/30 valid levels; "not enough information" flags Expert A 5,
  Expert B 3, each flagged card also rated; S24 rated by both; the rating tool's card titles differ from
  `review_cards.json` on 30 of 30 cards. It also noted that one file says "submitted": false, and that the
  alphabetical pseudonym rule gives the same Expert A / Expert B mapping as the earlier round. No name was printed.
  A first dump showed text-field lengths, which could partly reveal rating values; they were not tabulated, compared
  or used. No rating was compared with any model, the anchored round or the other expert.
- **Run 2** wrote `docs/research/unanchored-expert-analysis-plan.md` blind (never opened the raw files), which
  overwrote Run 1's plan file. It was stopped part-way by the main session; its plan file turned out complete
  (sections 1-10), and its DECISIONS, OPEN_QUESTIONS, STATE and SOURCES edits were present.
- **Researcher's decision (2026-11-25):** keep Run 2's plan. This clean-up run (research-modeler) did not open the
  raw files.

## What was done in the clean-up
- One version only: Run 1's P-076 row and its Q134-Q137 rows removed; Run 2's P-076, P-077 and Q134-Q140 kept.
  Run 1's researcher statements (same two experts; no drafts shown; both files final; pseudonym rule; researcher
  unblinded) moved into Run 2's DECISIONS section, once.
- Disclosure of the coordination error added to the plan's blind statement and to DECISIONS.md.
- Card-text precondition added (plan section 3, item 0; stop rule updated): before any rating is read, the card text
  the tool showed is checked against the facts on the model's cards. Run 1's card-text question carried over as Q141;
  the overlapping parts of Q136 (card text, card order) moved to Q141.
- Researcher's ruling on the flags recorded verbatim: Q134 ANSWERED; DECISIONS researcher-choice bullet; plan
  sections 4.1, 4.2, 5.3 item 5, 5.4 and 7 updated. Parts of Run 2's option A the ruling does not cover are open as
  Q142. P-076 and P-077 stay Proposed.
- STATE.md Research and Model entries for 2026-11-25 merged into one each. SOURCES.md: Kendall row points to plan
  section 5.3 item 4; Tversky and Kahneman row marked as added for the overwritten plan version and not cited in the
  kept plan (row kept).
- Name scan of every changed file: no participant name introduced (see final report).

## Files changed
- `docs/research/unanchored-expert-analysis-plan.md`
- `docs/context/DECISIONS.md`
- `docs/context/OPEN_QUESTIONS.md`
- `docs/context/STATE.md` (Research, Model)
- `docs/context/SOURCES.md` (two usage notes)
- this handoff

No Java, test, data, spec or `results/` file changed. Nothing committed.

## Decisions proposed
- P-076 (adopt the plan) and P-077 (data handling), both Proposed (Run 2). No new proposal in the clean-up.
- Researcher choice recorded: Q134 flag ruling.

## Sources added
- None in the clean-up. Existing rows from 2026-11-25: Kendall (1945); Tversky and Kahneman (1974); Hayes and
  Krippendorff (2007, UNCONFIRMED).

## Points from Run 1 with no counterpart in the kept plan (for the researcher; not decided here)
- Result label: Run 1 recommended "... exploratory; not validation"; the kept plan allows "validation" only in a
  qualified form (plan section 2; P-076(g)).
- Per-rater storage: Run 1 recommended committing only aggregates and a per-card consensus table, no individual
  expert levels, until consent (Q4) is settled, since two known raters make pseudonyms weak. The kept plan's
  section 5.3 item 6 lists a card-by-card table with each expert, and does not say what is committed.

## What the next agent should do
1. **Researcher:** decide P-076 and P-077; answer the blocking questions Q136, Q138, Q140, Q141 (for Q141, supply the
   tool's card text, no participant data); then Q135, Q137, Q139, Q142; consider the two points above.
2. **java-implementer** (after acceptance and commit): card-text check (plan section 3 item 0), extract script per
   P-077, analysis script per plan sections 4-6 and 10, checked on synthetic ratings first.
3. **independent-critic:** review the plan and the disclosure before acceptance.

## Open questions (this round)
Q134 ANSWERED; open: Q135, Q136, Q137, Q138, Q139, Q140, Q141, Q142.
