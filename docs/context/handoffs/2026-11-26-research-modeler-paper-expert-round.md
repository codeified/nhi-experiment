# Handoff 2026-11-26 (research-modeler): paper draft updated with the expert round

## What was done
- Put the expert round (the one without drafts) into `docs/research/paper-draft.md` as the paper's expert
  reference, following the researcher's rulings of 2026-11-25/26 (DECISIONS.md, end of the log).
- Every number comes from the committed-side files in `results/2026-11-26-unanchored-expert-agreement/output/` or from
  the critique of 2026-11-26. I opened no raw rating file, no extract and no `local-review/` folder.
- Renamed "guide-based" to "NHIMG-based model" throughout. The only remaining "guide-based" strings are deliberate:
  the names-table entry that points to the old name, and Appendix row D4.
- Not committed. STATE.md, DECISIONS.md, OPEN_QUESTIONS.md and SOURCES.md were not edited (task instruction; the main
  session updates them).

## Files changed
- `docs/research/paper-draft.md` (untracked file; pre-edit copy in the session scratchpad only).
- This handoff.

## Sections changed
- Header note, Words paragraph, Model names table, Abstract, RQ2.
- Methods: 2.1, 2.2 (two neutral wording fixes), 2.5 (rewritten), 2.6 (run records, critic recomputation), 2.8.
- Results: intro line, 3.1 (v1 upper bound now "2 of the 30 cards", checked against the card file: S05, S22),
  3.8 (rewritten), 3.9 reading, 3.10 (earlier-round agreement figures removed).
- Discussion, Limits, Conclusion, Appendix A header, A.4 rows D3, D4 and D15, and A.5 (rewritten).
- Word count went from 12,150 to about 13,400 (+1,250). Section 3.8 went from about 500 to about 790 words. Most of
  the increase is the headline paragraph and the C2 column. Section 2.5 went from about 340 to about 600 words.

## Decisions proposed
None.

## Sources added
None. Kendall (1945) and Hayes and Krippendorff (2007) are already in SOURCES.md; the paper's citations-limit bullet
now matches their status there.

## Next agent
- **Critic:** check the new sections 2.5, 3.8 and 5 against the results files and the rulings, in particular for
  anything that could reveal an individual expert's rating or flag, or that implies the experts and the models saw
  the same text.
- **Main session:** put the items under "Open questions" to the researcher.

## Open questions (for the researcher, via the main session)
1. **Withheld sensitivities are named in the methods.** Section 2.5 says that two pre-specified sensitivities (the
   2+ scenario left out; flagged scenarios left out) were run but are withheld, and why. No numbers are given. Is this
   wording acceptable, or should the paper say nothing?
2. **The NHIMG-based comparison and the unreported checks.** In the reportable checks (ties to the lower level; S29
   as a gap card) this result holds. It fails in the withheld and unreported sets (drop 2+, flags, side (a)). The
   paper can show its fragility only through the Holm p of 0.046 and the critic's seed check (above 0.05 for 1 of 20
   seeds). A reader cannot see the three failures.
3. **Earlier round mentioned more than once.** The required wording ("raters had earlier seen v3-aligned drafts") and
   the existing process disclosures (2.2 recode, 2.8 items 1 and 2, 3.10, the recode limit) refer to the earlier round
   as "the earlier review round's ratings". No result from that round is given. Does this fit the "one neutral
   sentence" ruling?
4. **The reason given for leaving out v2 (reference).** Section 3.8 says its actions equal the Report 5 labels on all
   29 scenarios it scores. The plan's descriptive row is also listed as dropped after results, in 2.8 item 4. Please
   confirm this wording.
5. **RQ2 reworded.** "...when the review is anchored?" now reads "...with two experts' ratings, and what can such a
   comparison show on development scenarios?"
6. **Consent and ethics.** Section 2.5 says "the researcher states that consent and ethics sign-off are settled",
   based on the researcher's statement of 2026-11-25.
