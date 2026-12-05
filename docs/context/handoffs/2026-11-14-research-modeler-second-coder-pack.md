# Handoff: research-modeler, blind second-coder pack (2026-11-14)

## What was done
- Filled `docs/research/second-coder-pack.md` (was a stub). Two parts:
  - **Part B, researcher only (do not send):** eight blinding departures from rule v2 (section B1); the pre-stated
    comparison against the v2 Arm 1 coding (B2); leak check (B3); pre-send checklist (B4); choices for the
    researcher (B5); example check (B6).
  - **Part A, coder packet (everything below `CODER PACKET STARTS HERE`):** plain-language task and working rules;
    the codes (S, S0, M, R, A, NA, NS); the governing principle and the seven rules; steps 1 to 8 (= T1 to T8) with
    invented examples; definitions sheet for the 17 items (SPEC_v3 anchors only: D4.1 at 50, D4.3 table and NA rule,
    D6.2 at 75; glosses marked as not spec text); CSV return spec (510 rows); 30 blank sheets with verbatim card
    text.
- Card text copied by a `python3 -I` script (session scratch area, `build_pack.py`). It asserts the card-file hash
  (`5cc75a81...1943aa`) and checks that every field and title appears verbatim in the output. The script also checked
  that no invented example sentence occurs in any card; two near-matches were reworded ("authentication and
  rotation" and "No approved exception is recorded", both card phrases).
- Reference coding checked (read only): `scenarios_v3_signals_v2.json` SHA-256 `cdf2f008...1e33`, Arm 1
  348/100/12/43/4/3, NA on S06, S08, S10 D4.3 only, 17 "Not stated" cards as listed in the rule file.

## Files changed
- `docs/research/second-coder-pack.md`
- `docs/context/STATE.md` (Research, dated line)
- `docs/context/SOURCES.md` (two rows)
- this note

## Decisions proposed
- None new in `DECISIONS.md` (not edited, as instructed). The pack details P-066 / rule file section 7.2. Its
  additions to section 7.2 need the researcher's decision (section B5): per-signal kappa; NS handling; the
  non-response rule with its 5% threshold; bootstrap seed 20261114; D2.1 on all 30 cards as the "normal-operation"
  group; the blinding departures in B1 (T5 "level from other cards" removed, owner value 50 removed, S0 card-word
  examples removed, titles kept but not coded).

## Sources added
- Cohen (1960), Educational and Psychological Measurement 20(1) 37-46 (PR).
- Feinstein and Cicchetti (1990), J Clin Epidemiol 43(6) 543-549 (PR).
Both bibliographic details confirmed via secondary records; full texts not read.

## Next agent
- **Researcher:** decide B5; commit the pack; assign who writes the comparison script; extract Part A to a separate
  file and send it; keep the coder's name outside the repository.
- **java-implementer (when assigned):** write the comparison script to section B2, commit it and run it once on a
  dummy file before the packet is sent. Not during the current re-run.
- **independent-critic (optional):** check Part A for leaks I missed, and whether the invented examples teach each test
  without pointing to a card.

## Open questions
- Not added to `OPEN_QUESTIONS.md` (instructed not to edit it). For the researcher: titles keep or strip; whether
  value comparisons are worth reporting while most anchors are unwritten (Q14, Q35, Q88).
