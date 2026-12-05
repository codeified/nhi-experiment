# Handoff 2026-11-27: independent-critic, lab fact cards re-check

**Reviewed:** `results/2026-11-27-azure-lab-nhimg/fact-cards/lab_fact_cards_telemetry_plus_declared.md` (SHA-256 5df47639...) and
`lab_fact_cards_telemetry_only.md` (c989c27a...), the folder README, and rulings Q145 to Q148 (DECISIONS.md 2026-11-27). Checked against
`results/2026-11-27-azure-lab-extraction/` (CSV BASE and DG9 rows, run manifest; source hashes equal the README). Not opened: the
intent-predictions and scoring folders, home exports, `~/nhi-lab-private/`, `scripts/azure-export/local/`. Nothing edited except the
critique file, STATE.md (Latest critique) and this note.

**Critique:** `docs/critique/2026-11-27-critique-lab-fact-cards.md`, section "Re-check of the corrected cards".

**Verdict:** telemetry plus declared FAIL, telemetry only FAIL. Both are text fixes, and no number changes.

**Top items:**
1. RC1 (required, both views): "taken 6 hours before the cutoff" on L01, L02 and L10. Raw `catalog_check_offset_hours_before_cutoff: -6` means after
   the cutoff (DECISIONS 2026-11-27 timing fact). Fix: "taken about 6 hours after the cutoff, outside the export".
2. RC2 (required, telemetry only): the preamble says action lists are absent, which contradicts Q147 and the card bodies. Replacement text is in the critique.
3. RC3 to RC5 (recommended): label the role actions as the lab rule set's action list; plus-view "The researcher's catalog-check record marks the grant
   as reading sensitive data"; the preamble's "export" claim and the telemetry-only L10 heading.

**Resolved:** S1, S2, S3(a) (Q148), S3(b), S3(c), #3, #5, #8, #9, #10, #11, T4; T1 to T3 superseded by Q147. Q145, Q146 and Q148 are applied; Q147 is applied in
the bodies, and the values equal the BASE D4.3 granted actions. Not applied: the first-pass #1 "if kept" wording (now RC4).

**Proposals and questions:** none added to DECISIONS.md or OPEN_QUESTIONS.md (as instructed). One question is in the critique file only: should evidence gathered after
the cutoff appear on the cards, and how should the "before the cut-off" ruling and paper wording be amended?

**Next:** java-implementer applies RC1 and RC2 (and ideally RC3 to RC5), regenerates both files, updates the README hashes, and commits both results folders
with the commit recorded. After the DG9 re-parse, check that DG9 D4.1 for L01, L02 and L10 no longer reports `sensitive_read: true`.
Research-modeler: amend the paper's catalog-check timing ("after the cut-off") and disclose it.
