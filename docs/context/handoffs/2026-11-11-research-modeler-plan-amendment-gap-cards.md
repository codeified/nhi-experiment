# Research-modeler: analysis plan amended, gap cards, freeze list

## What was done
- Amended `docs/research/analysis-plan.md` for the researcher's decisions (R-1, R-2, R-5, P-030 as
  amended, P-031 as amended):
  - draft-shown expert arm removed; anchoring hypothesis withdrawn (label kept);
  - dimension or factor as the cross-model unit, with dimension-level families (11.2), restated
    patterns G1-G6 (11.4);
  - unknown-rule swap as a pre-declared appendix-only sensitivity run (11.7);
  - gap-card rules and the breach-analogue tag (new sections 12.1, 12.2);
  - plain-language list of decisions to freeze the plan (13) and a change log (14).
- Wrote `docs/research/gap-cards.md`: four test-only cards G01-G04, each checked against a primary page
  read on 2026-11-11 (raw HTML hashes in SOURCES), with a sentence-level source trace.
- Dropped two leads and said why (DOJ Cisco release unreadable; LastPass key detail not in the primary
  text I could read). Did not work around a blocked fetch.
- Proposed P-032 to P-043 (freeze list). Added Q25-Q29.

## Files changed
- `docs/research/analysis-plan.md`
- `docs/research/gap-cards.md` (new)
- `docs/context/DECISIONS.md` (P-032 to P-043, Proposed)
- `docs/context/OPEN_QUESTIONS.md` (Q25-Q29 and a note on Q24 and Q10)
- `docs/context/SOURCES.md` (8 rows)
- `docs/context/STATE.md` (Research, Model)

## Decisions proposed
P-032 to P-043 (all Proposed). Existing P-004 and P-009 still need an answer before models are frozen.
Nothing was marked Accepted, Rejected or Superseded.

## Sources added
Okta RCA (G01), Cloudflare Salesloft Drift post (G02), Huntress and NVD record (G03), CISA AA24-046A
(G04); read-not-used: LastPass 1 Mar 2023, Mandiant Snowflake; unconfirmed lead: DOJ Cisco release.

## Facts versus opinions to note
- Fact: each card sentence traces to quoted text in `gap-cards.md` section 3. Neither G03 source states
  that the key values are identical in every installation; the card says so.
- Opinion: the sanity-check rule, the tag rule, the dimension-level operations, the swap
  operationalisation, and every recommended number (0.10, 0.40, 0.60).

## Next
- Researcher: decide P-032 to P-043 one at a time, then P-004 and P-009, then accept or reject the plan
  documents and tag before expert data.
- java-implementer (only after acceptance): dimension-level families, the unknown-rule switch (needs its
  own spec proposal first), gap-card data file (needs approval), tagged-versus-untagged reporting.
- Independent coder: code G01-G04 under the frozen rubrics, blind to model outputs.
- Critic: review gap cards for hindsight leakage and the "state, not event" design choice.

## Open questions
Q25 (tag rule), Q26 (dimension definitions), Q27 (swap form), Q28 (G04), Q29 (freeze list);
Q2 and Q3 unchanged.
