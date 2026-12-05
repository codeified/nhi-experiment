# Handoff: NHIMG-based lab scores vs lab-rules-1.1 (read-only check)

Date: 2026-11-27. Agent: java-implementer. No code, rules, results or commits changed.

## Question
Paper line ~839 cites results/2026-11-27-azure-lab-scoring/nhimg/ (made at 39c82ed, before lab-rules-1.1). Do credential validity (L01, L02 missing -> 50) and the NHI02 extension reach the NHIMG-based lab scores?

## Findings
Facts:
1. Inputs. LabNhimgRunner reads only results/2026-11-27-azure-lab-nhimg/codes/lab_nhimg_codes.csv (SHA-256 7d0098f6...). It does not read extraction cells, signal scores or rule files. Codes were written from the separate fact cards in results/2026-11-27-azure-lab-nhimg/fact-cards/. Cards were written from the raw quantities, not from signal scores.
2. The only credential-validity content on the cards is the raw lifetime, age, expiry and expired-count facts, which are unchanged. The D1.2 score (missing vs 50) and the NHI02 type rule are scoring-layer outputs and appear nowhere in the cards or codes.
3. Raw-column check (my own re-run): BASE rows, 85 cells, results/2026-11-27-azure-lab-extraction/extraction_cells.csv vs -extraction-q130/extraction_cells.csv: zero differences in `raw`. This matches the q130 scoring README's statement.
4. Re-score: ran LabNhimgRunner (existing target/classes, unchanged) on the same codes into scratchpad/nhimg-rescore/. All three outputs are byte-identical to the cited files (nhimg_predictions_telemetry_only.csv, nhimg_predictions_telemetry_plus_declared.csv, nhimg_sensitivity_exploratory.csv). Cell-by-cell differences: none. Decisions: none changed.
5. Code and card files under results/2026-11-27-azure-lab-nhimg/ and -scoring/nhimg/ are unmodified since 39c82ed (git diff against HEAD empty); card SHA-256 values match the README.

Caveat: the re-score uses the same codes, so it is deterministic and proves the output does not depend on the q130 extraction only by construction (plus the raw-column equality). A fresh coding of cards regenerated from q130 would be needed to test coder variability; none is warranted since the cards are unchanged.

## Answer on the citation
Line ~839 is still correct: the NHIMG-based outputs are unaffected by lab-rules-1.1, and the q130 scoring README already says "NHIMG taken unchanged". Optional wording for the researcher: note that the NHIMG folder predates lab-rules-1.1 but is unchanged by it (input-equality plus byte-identical re-run). Provenance caveats stay: codes are first-pass provisional, coder not blind to extraction cells.

## For the critic
Check that the raw-equality argument is accepted as sufficient, and that the paper says NHIMG codes are provisional.

## Open questions
None new.
