# Handoff: research-modeler, research docs synced to the 2026-12-05 behavior-recode rulings (2026-12-05)

**Writing only. Post hoc: the rulings were made after results existed. No Java, test, data, result, paper
(`docs/research/ieee/`) or decision status changed. Nothing committed.**

## What was done
1. **`docs/research/arm-coding-rule-v2.md`** (critique 10-card section 6 items 88-94, as updated by the 11-card
   addendum section E):
   - header note: the 11-card ruling, the paper's rule sentence, S14 excluded, NHIMG unchanged, list of amended places;
   - rule (5): exception paragraph (paper wording);
   - T1: exception for "does not establish that" about use or retrieval by others (S23); S14 stays an observation;
   - T2 event bullet: exception (item 88); record bullet rewritten (item 89; question 7 superseded; D2.3 sentence kept);
   - label departure (a): marked superseded; (f): item 90; cross-tabulation updated (Arm 1: 2 / 8 / 3 / 17);
   - 2.2a S08 D2.3 row: item 94; 2.3 E9 row: item 91;
   - 2.4: heading note; 11 entries annotated "D3.1-D3.3 missing (ruling 2026-12-05, post hoc)" (item 92); S14 with the
     ruling's reason; S12 note: activity observed and coded (D3.2 S:50), only its continuation open (item 93);
   - 3.1 and 3.3: current counts (Arm 1 A 315 / M 76, Arm 2 A 298 / M 93; complete Arm 1 5: S01 S06 S10 S18 S29;
     Arm 2 3: S06 S10 S29); the 2026-11-14 tables are kept as the record;
   - 7.1 writing rule 5 amended; section 8: update and one new bullet on the direction of the post-hoc effect
     (critic 11-card addendum section D).
   - Sections 5 and 6 (2026-11-14 disclosure paragraph and implementer request) are kept as records.
2. **Reference pack (item 95):** `SPEC_v3.md` section 8 lines 161 and 168-169 now quote 14 scenarios; 37/65,
   24/65, 24/113; decisions changed 32, 21, 24, with a dated note (lines 173-177). `README.md`: new dated changelog
   entry "2026-12-05: behavior recode of the inputs (post hoc ...)"; the 2026-11-11 entry's totals (lines 76-78) are
   kept and marked superseded, not overwritten (see Q160). Values are taken from
   `docs/nhi-v3-reference/data/perturbation_expected.json`, which equals
   `results/2026-12-05-behavior-recode-11cards/pack_regenerated/perturbation_expected.json` byte for byte. Python
   `--check` on `nhi_v3_reference.py` and `perturbation_reference.py`: all match / matches expected.
3. **`unknown-rule-swap-spec.md`:** line 87 contract totals; section 2.6 item 3 trigger counts recomputed by a
   `python3 -I` script (reproduces 2 and 18 on the pre-recode file): Arm 1 12 cards (11 under A1-b), Arm 2 22 (21);
   v2 file 22 / 26 for reference.
4. **Grep of `docs/research/*.md` (not `ieee/`)** for statements that the 11 cards' behavior is assumed normal or that
   event/usage wording is never coded:
   - Fixed or annotated (factual statements of the coding): `assumptions-register.md` rows 1.3 and 1.24 (amended,
     dated); `unknown-rule-swap-spec.md` (above).
   - Marked superseded (historical records or superseded drafts): `analysis-plan.md` scope bullet (line 41);
     `paper-draft.md` lines 123, 179 and C5 row (1187); `paper-methods-draft.md` lines 88 and 199;
     `second-coder-pack.md` rule 5 (line 258, research note; replacement text in P-089).
   - Left unchanged: `evidence-labels-ai*.md` and `evidence-labels-researcher.md` (frozen card-level labels, not
     signal coding); `analysis-plan.md` line 711 and `paper-draft.md` line 1168 (changelog/register records);
     `second-coder-pack.md` line 403 (D5.2 definition, still correct); NHIMG docs (codes unchanged).

## Files changed
`docs/research/arm-coding-rule-v2.md`, `docs/research/unknown-rule-swap-spec.md`, `docs/research/analysis-plan.md`,
`docs/research/assumptions-register.md`, `docs/research/paper-draft.md`, `docs/research/paper-methods-draft.md`,
`docs/research/second-coder-pack.md`, `docs/nhi-v3-reference/SPEC_v3.md`, `docs/nhi-v3-reference/README.md`,
`docs/context/DECISIONS.md`, `docs/context/OPEN_QUESTIONS.md`, `docs/context/STATE.md` (Research, Model), this note.

## Decisions proposed
- **P-088:** reword the `SPEC_v3.md` section 2 "Scope" paragraph. Its example (S02 "accessed by an unauthorized
  reader") is now one of the 11 cards whose D3 is Missing because of that wording. Wording only; no output changes.
- **P-089:** coder-facing replacement text for `second-coder-pack.md` (rule 5, Step 1, Step 2, examples), and
  add the 13 boundary cards' D3 cells to the named cells in `arm-coding-rule-v2.md` 7.2.

## Sources added
None. No external source was used. Internal repository inputs: DECISIONS rulings 2026-12-05, the critic's
10-card critique and 11-card addendum, `results/2026-12-05-behavior-recode-11cards/`, the reference pack data.

## Next
- **Researcher:** decide P-088, P-089 and Q160. Bring the critic's [opinion] items for the paper as listed in the
  critic's 11-card handoff (not part of this task).
- **java-implementer:** nothing to build. Commit the 11-card and two-extremes runs and record the SHA (critic L8).
- **independent-critic:** check that the amended `arm-coding-rule-v2.md` text produces the coded data (L5).

## Open questions
- Q160 (new): old contract totals in historical records: overwrite or mark superseded.
- [opinion] The incident-scope sentence in SPEC section 2 sits uneasily with coding unknown use by others as
  Missing (P-088 rationale).

## Addendum, same day: accepted proposals applied
The researcher accepted P-088, P-089 and Q160 (annotate) on 2026-12-05, as recorded at the end of DECISIONS.md. I did
not edit any status in DECISIONS.md.
- **P-088: applied.** `docs/nhi-v3-reference/SPEC_v3.md` section 2, the "Scope" paragraph: the misuse sentences
  are replaced by the accepted wording (the behavior exception and the S02 example), followed by a dated italic note
  ("Wording corrected 2026-12-05 ... No change in behaviour").
- **P-089: applied.** `docs/research/second-coder-pack.md`:
  - A3 rule 5 replaced, and the 2026-12-05 research note removed (it is now resolved);
  - Step 1 exception added after the "do not count" list;
  - Step 2 event bullet extended, and the record bullet rewritten;
  - the Step 2 example now uses "whether a later clean-up job ran", and the invented print-server example is
    added.
  - `docs/research/arm-coding-rule-v2.md` 7.2: the D3.1-D3.3 cells of the 13 boundary cards (the 11 recoded cards
    plus S12 and S14) are added to the cells reported one by one.
- **Q160: applied (annotate).** The old totals are kept, and dated "superseded by the 2026-12-05 behavior recode"
  notes give the new values:
  - `assumptions-register.md` row 4.3.3;
  - `report5-protocol-all-models.md`, item 8 and the reproduction-targets bullet;
  - `paper-results-discussion-draft.md`, a note under the Report 5 table. Only the v3 row is updated there; the
    other rows were not rechecked.
  - New values: on the old file 14 eligible, 37/65, 24/65, 24/113 (decisions changed 32, 21, 24); on the v2 file
    (Arm 1) 11 eligible, 37/53, 23/53, 20/93 (decisions changed 27, 18, 20), from
    `results/2026-12-05-behavior-recode-11cards/v3-detail/`.
  - The README is kept as it was left.
- **Reference checks rerun:** `nhi_v3_reference.py --check` gives "all match", and `perturbation_reference.py
  --check` gives "matches expected" (14; 37/65, 24/65, 24/113). The data, code and paper are unchanged, and nothing
  is committed.
