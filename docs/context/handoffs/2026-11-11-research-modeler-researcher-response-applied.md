# Research-modeler: researcher response applied (R11 wording, G04 drop, plan update)

## What was done
- `SPEC_v3.md` section 4 step 3: replaced "lowest and highest possible results" with "lowest and
  highest results under the evidence rules of this section (the provenance table and R11)", with a
  one-line reason. Wording only (option A). No change to the calculation, R11 or any expected output.
- `gap-cards.md`: G04 marked DROPPED (human account, not an NHI). Its text and source trace are kept
  for traceability. G01-G03 are the cards in use. "Machine credentials surviving offboarding" is
  reported as uncovered. Added a change log (section 6).
- `analysis-plan.md`: applied every researcher response from the DECISIONS.md section "Researcher
  response, 2026-11-11". See the header, sections 0, 1.1, 1.2, 1.6, 2 (H1), 3, 5.1 (new: S29 and R11),
  7, 10, 11.2, 11.2a, 11.4, 11.6 item 3, 11.7, 12.1, 12.2, the status table in 13, and the change log
  in 14.
- `OPEN_QUESTIONS.md`: Q30 records that the critique's S29 description ("privilege creep", "no review
  in 2 years") does not match the card text, and that critique D2 points to Q2, which is unrelated.
  Added Q31-Q33 and a note on which earlier questions the response answers. `docs/critique/` was not
  edited.
- Checked the S29 card text and its current coding by reading `data/` (read only).

## Files changed
- `docs/nhi-v3-reference/SPEC_v3.md` (section 4 step 3 only)
- `docs/research/gap-cards.md`
- `docs/research/analysis-plan.md`
- `docs/context/OPEN_QUESTIONS.md`
- `docs/context/STATE.md` (Research, Model)
- this note

## Decisions proposed
None. No status was changed in `DECISIONS.md`.

## Sources added
None. The only material used was repository data (the S29 card).

## Facts versus opinions to note
- Fact: with 3 experts per card, the NEI rule as written drops a component from ordinal agreement
  whenever one expert answers NEI (Q31). The leave-one-rater-out reference becomes a median of two,
  so the tie rule decides it.
- Opinion: an employer-only panel may raise expert-expert agreement. Also, e should be fixed before
  any perturbation output is seen.

## Next
- **java-implementer:** has already rerun S29 on a variant input (see STATE Implementation;
  `results/2026-11-11-s29-d43-partial-range/`). Plan 5.1 cites that output: Arm 1 agreement with
  Report 5 labels went from 20 to 21/30, from a coding choice, not tuning. The output is final only
  once the researcher commits it. Changing `data/` itself needs the researcher's go-ahead.
- **independent-critic:** has filed `docs/critique/2026-11-11-critique-correction-S29.md` (Q30). The
  researcher decides whether that closes Q30.
- **Researcher:**
  - settle Q4 (rating tool, ethics);
  - settle Q31-Q33 before ratings are seen;
  - set the deferred numbers before ratings are seen, if they are to stay confirmatory;
  - mark the formal statuses in `DECISIONS.md`.
- **research-modeler (later):** write the spec proposal for the unknown-rule swap switch (plan 11.7)
  before it is built.

## Open questions
Q30-Q33 (new). Q4 is still blocking.

## Addendum (same day): perturbation figures after the S29 reissue
- Checked against `data/perturbation_expected.json`: 16 eligible scenarios; missing 47/77 (34 decisions
  changed); degraded 29/77 (23); incorrect 30/134 (30).
- `SPEC_v3.md` section 8 updated to these figures, with a one-line note giving the old figures and pointing
  to the `README.md` Changelog. Figures only; no behaviour change.
- `analysis-plan.md`: section 6 figures updated (34/77, 23/77, 30/134). The critique's CIs were computed on
  the old figures and are flagged for recomputation. Section 11.2 now says 17, now 16. Section 5.1 adds the
  Changelog caveat that the S29 recoding was made after the S29 label was known. Change-log row added.

## Addendum 2: Q33 clarification 1 coding check
- I checked `scenarios_v3_signals.json` (both arms) and `nhimg-card-scores.md` for Missing or unknown
  codes driven by "not established whether misuse happened" wording. I did not read the
  `evidence-labels-*.md` files.
- None found clearly affected. No D3 signal is M. NHIMG usage U on S07 and S24 rests on the card
  saying nothing about whether the identity is used. LEAK = ne fires no override.
- Borderline: S02 D5.2 = M. An in-memory reference check shows only the likelihood upper bound moves
  (Very high to High) if it were A; the decision and label agreement are unchanged. Logged as Q34. No
  proposal drafted, and no data or coding changed.

## Addendum 3: model scope statement (Q34 ruling)
- Researcher ruling: S02 D5.2 stays Missing. The models score exposure conditions only. Suspected or
  confirmed unauthorized use of a credential is an incident for immediate response and is outside the
  model. Misuse wording is neither scored nor coded as unknown.
- `SPEC_v3.md` section 2: scope statement added after the dimension table, plus a note that the D5.2
  anchors are not written in the spec or the reference pack. Wording only; no behaviour change.
- `analysis-plan.md`: scope bullet added in section 0, and a change-log row in section 14.
- `OPEN_QUESTIONS.md`: Q34 closed. New Q35 on the missing D5.2 anchors. Q35 notes that the Report 5
  enum names D5.2 "Credential Leakage & Unauthorized Access to Secrets", which overlaps the new scope.
  No anchors were invented.
