# 2026-11-11 independent-critic: S29 correction to critique D2

- **Reviewed:** critique D2 (`docs/critique/NHI_Critique_v3_2026-11-08.md` line 183 onwards),
  the S29 card in `review_cards.json`, the S29 signals in `scenarios_v3_signals.json`, the
  SPEC_v3.md D4.3 table, and the P-004 entries in DECISIONS.md.
- **Critique file:** `docs/critique/2026-11-11-critique-correction-S29.md` (addendum; the
  original is not changed).
- **Top items:**
  1. D2's description of S29 was wrong. The quote "no review in 2 years" is not on the card.
  2. The sensitivity holds but was overstated. Recomputed with the reference code, D4.3 at 25
     gives MONITOR_REMEDIATE, at 50 gives INVESTIGATE, and only 75 gives HIGH. The range
     [25, 100] gives INVESTIGATE with an evidence gap, upper bound High.
  3. The grant does not contain the stated need, and the spec has no D4.3 anchor for that case.
  4. The S29 signals title ("Cryptographic Key Material Extraction Overreach", Report 5
     INVESTIGATE) does not match the card. A possible rewrite was not checked against Report 5.
- **Resolved:** none. D2 is corrected; P-004 is still open.
- **Proposals and questions added:** none. This is covered by P-004 and Q21.
- **Next for the research-modeler:** confirm whether S29 was rewritten after Report 5 and, if
  so, flag its label like S22 and S24. Decide how D4.3 treats a grant that does not contain the
  need. Ask the java-implementer to rerun S29 with the partial-range coding (pre-tag task 1).
