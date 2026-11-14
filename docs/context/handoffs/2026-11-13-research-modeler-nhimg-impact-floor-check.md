# Research-modeler: NHIMG "baseline floor" passage verification

## What was done
- The researcher quoted a passage said to come from the NHIMG Risk Scoring Guide. It describes a
  "baseline floor" that gives unknown privilege a Medium impact floor ("3 to 5 on the 0–9 scale").
  I checked it word by word against:
  - the archived raw copy `docs/sources/nhimg/guide.html` (SHA-256 `ee6fdc5d...c0fc`, which matches
    the README; retrieved 2026-11-11);
  - a live re-fetch on 2026-11-14 00:12 UTC, SHA-256
    `6b93435676dd8c27b97de941a2ca8d78bf4f223d2a747d6a85049dae309864dd`, kept in session scratch only
    and not archived. The page still says "Updated 24 October 2026". The article text matches the
    archived copy word for word; only the "More guides" sidebar differs.
- **Result: the passage is not on the page.** These phrases do not appear in either copy: "baseline
  floor", "NHIMG advises", "drop to the bottom", "Impact axis", "drives the Impact", "Medium Impact",
  "unknown privilege", "escalates", "0–9". The page writes the scale as "0 to 9".
- Some words in the passage do appear on the page, but in other contexts:
  - "at least Medium" appears once, in "Score unknown as at least Medium likelihood." (Pitfalls).
  - "remediation queue" appears only in the introduction ("the remediation queue is ordered by whoever
    complains loudest").
  - "Medium (3 to 5)" is the column header of the **likelihood** factor table. Privilege uses the
    anchors 9/7/5/3/1 and has no band header.
  - "severity matrix", "unowned" and "unrotated" also appear, in other sentences.
  - Related verbatim text: "mark missing data as unknown, not low" and "treat \"no data\" as unknown,
    not low".
- The guide does not say that unknown privilege or impact should get a floor.
- Following the task instruction, I stopped at item 1. No decision was drafted, and the swap spec
  ruling A2 was not revisited. The current design still matches the source: the Medium floor applies
  to likelihood factors only, and unknown impact is an open low-high range.
- Results, `src/main/resources/threemodel/`, `evidence-labels-*` and Java were not opened.

## Files changed
- `docs/context/SOURCES.md` (one row: live re-fetch and the verification result)
- `docs/context/STATE.md` (Research, dated 2026-11-13)
- this note

## Decisions proposed
- None.

## Sources added
- NHIMG Risk Scoring Guide, live re-fetch 2026-11-14 UTC (PRAC, AI-assisted), SHA-256 above.

## Next agent
- No action is needed by the java-implementer or the critic.
- If the researcher still wants an impact-side floor, it would be the researcher's own design choice
  and not an NHIMG rule. It would need its own proposal, and its effect on agreement would have to be
  reported. It links to Q12.

## Open questions
- [opinion] The passage refers to "NHIMG" in the third person and uses wording the page does not have,
  which suggests it came from a secondary or AI-generated summary. Only the researcher can say where it
  came from. It should not be cited as NHIMG.
