# Handoff: independent-critic, round-2 tracked edits to main.docx (2026-11-29)

**Reviewed.** I reviewed `docs/research/ieee/main.docx`: the Claude tracked changes dated 2026-11-29T23:50, against
the pre-edit text. My sources were:
- `scenarios_v3_signals_v2.json`, `review_cards.json` and `SPEC_v3.md`;
- `results/2026-11-14-v2-baselines/java/output/` (perturbation_runs, v3_baseline, decision_distribution) and
  `results/2026-11-14-v2-coverage-completion/`;
- Report 5 §A7;
- the NIST SP 800-30 Rev. 1 PDF and the OWASP NHI5 page.

**Critique file.** `docs/critique/2026-11-29-critique-round2-tables.md`

**Verified, matching** [evidence-backed]:
- Table IV counts for both arms;
- S17 in Tables VI–VIII (13 of 13 perturbation rows);
- the Arm 1 side check (only S01; 17 vs 18 flags);
- the NIST Table I-2 values and the 11/7/0 cell counts;
- Table XVIII against SPEC §2;
- the Table XIX figures (worst case 27/30);
- the OWASP NHI5 "Hard" rating;
- caption order and all 27 in-text table references.

All edits are tracked, and the docx XML is valid.

**Top items:**
1. F1: the Table II note says "carried over". In fact D4.3 and "agentic [20]" are new, and some Report 5 codes were
   dropped.
2. F2: the Table V gap-row action omits SPEC §5's "if lowest is already High, act now and confirm" (6 of 18 flagged
   cards).
3. F3: "largest single assumption" in III-B contradicts 331/510 assumed normal and Section VI.
4. F4: reference [22] is the T1078 page only, but Table II cites T1078.004, T1098.001 and T1552.

Minor: F5–F10. The critique file gives exact replacement wording for each.

**Resolved.** 2026-11-29 MSE critique items 1–3.

**Proposals and questions added.** None. All fixes are wording only; no decision entry is needed.

**Next (main session or research-modeler).**
- Apply F1–F4 as tracked changes, and F5–F10 at the researcher's choice.
- Re-check the MITRE technique pages for F4.
- Do not edit while Word has `main.docx` open.
