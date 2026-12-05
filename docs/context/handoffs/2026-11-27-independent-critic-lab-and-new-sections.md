# Handoff: independent-critic, lab section and new paper sections (2026-11-27)

## What was reviewed
`docs/research/paper-draft.md` (untracked), these parts only: §2.7, §2.8 item 6, §3.11 and Table 7; Appendix A.6 F7 to F22
and the §2.2 structured-cards paragraph; the v3-versus-NHIMG-based margin wording (abstract, §3.8, §4, §6); the §3.8
floor check, Table 5a and its §4 sentence; the new §5 Limits bullet and the §6 clause. I checked these against the q145
extraction and scoring folders, the NHIMG lab scoring, the 2026-11-25 intent predictions, the floor-check folder, the
expert-agreement output, `nhimg-breach-coverage.md`, `analysis-plan.md` §12.2 and the 2026-11-27 DECISIONS entries.

## Critique file
`docs/critique/2026-11-27-critique-lab-and-new-sections.md`

## Top-ranked items
1. §2.7 says the employer-paid subscription is "disclosed as funding", but the 2026-11-27 ruling says there was no
   funding and no funding statement. Q73 is still open.
2. The floor check judges models with nhimg.org material, against Accepted P-024. It also replaces the pre-specified
   22-card breach-analogue tag (plan §12.2) with a post-hoc 19-card set. The result holds on the 22 cards (v3 9,
   NHIMG 11, v1 22, equal-weight 22, privilege only 15, worst case 0, consensus 2).
3. Floor-check cross-reference points to the wrong mapping (§2.2 OWASP draft). The breach examples are unverified, and
   S04's risk has no incident.
4. The Limits bullet says v3's "signals and weights" draw on OWASP, ATT&CK, CVSS and KEV. v3 has no weights, and ATT&CK
   and KEV are not its sources.
5. "IP empty on every sign-in row" is wrong for NHI07, which has 0 sign-in rows.
6. NHI02's declared type was corrected to match the export (F12), against "reported, not corrected", and the change
   is missing from §2.8 item 6.
7. "As the pre-export prediction said" is partial: v3's range differs, and v1, equal-weight and worst case missed their
   predictions on 5/5.

All headline lab numbers verify: 85 cells; 18/23/44/0; 44 = 28 + 10 + 2 + 2 + 2; telemetry only 4/19/62; Table 7; the
replays; v3 HIGH 5/5; NHIMG separates L01 and L02; v2 UNRESOLVED 5/5. All Table 5a counts reproduce.

## Items resolved (earlier critiques)
2026-11-26 items 1, 2, 3, 6 and 7 resolved. Item 4 partly resolved (margin wording in place; reason given is seed-only).
Item 8 still open (results and scripts uncommitted). Lab fact-card corrections reported applied, not re-verified.

## Proposals and questions added
No DECISIONS, OPEN_QUESTIONS or STATE edits (by instruction). Five proposed questions, Q-C1 to Q-C5, are in the
critique file only.

## What the research-modeler should address next
Items 3, 4, 5, 7, 9, 11 to 18 and 20 to 22 are text fixes inside the paper. Items 1, 2, 10, 19 and 6 need the
researcher's ruling first (Q-C1 to Q-C5). Item 23 (commit the expert-agreement and floor-check results and script) is
the researcher's call. The STATE.md "Latest critique" section was not updated because this task told me not to edit
STATE.md. The main session should copy the top items there.

## Addendum 2026-11-27 (later): re-check after lab-rules-1.1
- **Reviewed:** paper lab numbers (abstract, §2.2, §2.6, §2.7, §2.8 item 6, §3.11, Table 7, §4, §5, A.6 F11/F38/F42/F43)
  against `results/2026-11-27-azure-lab-extraction-q130/` and `results/2026-11-27-azure-lab-scoring-q130/` versus q145,
  plus how this critique's items 1-9, 11-18, 22 and the seed ruling were applied. Section "Re-check after
  lab-rules-1.1" in `docs/critique/2026-11-27-critique-lab-and-new-sections.md`.
- **Verified independently:** the cell diff (24 cells, all D1.2 on L01 and L02, every replay except DG7; value, scored
  and reason only). All model outputs, re-run from the q130 cards in the scratchpad, are byte-identical to the q130
  folder. Base ranges and decisions are unchanged from q145, and Table 7 is unchanged. My own replay-change lists match
  both folders (33 to 31 rows; only the DG8 equal-weight rows for L01 and L02 are gone). Confirmed: 20/23/42, 26/10/2/2/2,
  6/19/60, the before-rule line (16/2/44 with 24 unscored/23), the DG8 wording, and Table 5a in full.
- **Top items:** R1, the blanket "no range ... changed for any model, view or arm" is not true of the DG8 replay
  (equal-weight on L01 and L02 now narrower), and NHIMG was not re-run (F42 says "all seven re-scored"). R2, the NHI02
  type change is still missing from §2.8 item 6, and §2.7 still says "reported, not corrected" without the exception.
  R3, the NHI02 extension was ruled after the lab outputs were known. R4 to R6 are wording (the "resemble" sentence,
  the §4 cause list leaving out dormancy, "pre-registered" in F14). R7 records (no code commit or rules hash in the
  extraction manifest; q130 uncommitted). R8, L02's secret lifetime is not visible in the raw output.
- **Resolved:** items 1, 2, 4, 7, 8, 9, 11, 12, 13, 15, 16, 17, 18, 22 and the seed ruling. **Partly:** 3, 5 (§4), 6 and 14.
- **Proposals and questions:** none added to DECISIONS or OPEN_QUESTIONS, and STATE was not edited (by instruction).
- **Next for the research-modeler:** one clause in §2.8 item 6 and the §3.11 lead/§5 to cover R1 to R3 (suggested text in
  the critique), and fix R4 to R6. R7 and committing the q130 folders are the researcher's call.
