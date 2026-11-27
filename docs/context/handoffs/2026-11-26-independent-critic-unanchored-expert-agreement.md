# Handoff: unanchored expert round, independent verification (independent-critic, 2026-11-26)

## What was reviewed
- `results/2026-11-26-unanchored-expert-agreement/` (run.json, script, stdout, 12 output files).
- The accepted plan `docs/research/unanchored-expert-analysis-plan.md` (P-076, `4ec33b6`).
- The java-implementer handoff of 2026-11-26.
- The pseudonymised extract, read in memory only (SHA-256 checked). No raw rating file was opened.

## Critique file
`docs/critique/2026-11-26-critique-unanchored-expert-agreement.md`

## Result
- Every headline point estimate reproduces at 2 decimals with independent code (scratchpad, not in the repository).
  This covers the 6 models, v2 (reference), expert-expert QWK, alpha, C1, C2 with Holm, side (a) and (b), the flag,
  tie, drop-2+ and S29 sensitivities, and the card-by-card file.
- Interval ends agree to within 0.01 (different seed).
- The inputs and configurations match the plan, and all 15 hashes match.

## Top-ranked items
1. **(High)** The v2 (reference) row (0.71) equals the Report 5 labels on 29/29 cards and was coded from the text the
   experts read. It is a label-agreement figure, not a model benchmark. Drop it from the paper or present it
   separately with its provenance.
2. **(High)** Worst case, which equals v3's upper end on 30/30 cards, scores 0.46 against v3's 0.43. v3's lowest end is
   below the consensus on 18/30 cards and above it on 0/30.
3. **(Medium-High)** With ties to the lower level, v3 scores 0.60 and C1 -0.11 [-0.32, 0.15].
4. **(Medium)** v3 beating Guide-based (Holm p 0.046) fails in 3 of 6 sensitivity and side sets, including side (a).
5. **(Medium)** Storage ruling: the drop-2+ sensitivity rows, together with committed files, uniquely identify the 2+
   gap card.
6. **(Medium)** alpha 0.676 passes the gate by 0.009, with interval [0.35, 0.89]. "Tentative" is correct but needs the
   interval beside it.
7. **(Low)** The `card_by_card_consensus_and_models.csv` header is misaligned (14 header fields against 13 data
   fields). The confirmatory files are labelled "exploratory", and the plan header still says PROPOSED.

## Items resolved
- Critique 2026-11-13 (expert agreement) items 1 and 2 are resolved for this round.
- The plan was committed before the extract was made.
- The card-text critique of 2026-11-25 is partly resolved.

## Proposals and questions added
- Proposals are inside the critique file only (task instruction: DECISIONS.md and OPEN_QUESTIONS.md not edited):
  - remove or coarsen the drop-2+ rows, or rule the exposure accepted;
  - move the v2 (reference) row out of the model table;
  - relabel C1, C2 and the primary measure "pre-specified";
  - fix the CSV header.
- Questions added: none.

## Next for the research-modeler
- Use the headline wording in the critique (last section) or something no stronger.
- Report Worst case above v3 prominently, together with v3's under-placement and the ties-to-lower figures.
- Ask the researcher to rule on the v2 (reference) row under option 3, and on the drop-2+ inference exposure.

## Next for the java-implementer (after a ruling)
- Fix the card-by-card header and the labels.
- Add the code commit and the raw-file hashes.
- Have the researcher's name scan done before commit.
