# Main session summary, 2026-11-27 (start point for the next chat)

Read this first, then `STATE.md`, the 2026-11-26/27 entries at the end of `DECISIONS.md`, and the open rows of
`OPEN_QUESTIONS.md` (Q149, Q150 and older open rows). Paper deadline: **Sunday 2026-11-29**.

## Where things stand (facts)
- **Commit `39c82ed`** (local, not pushed): lab code, tests (420 pass), export-script changes, final rules
  `lab-rules-1.0`, all lab results folders, 26-27 Nov handoffs and critiques, context files. Commit message uses a
  generic AI-usage statement (researcher's request for that commit). After the commit, `DECISIONS.md` gained one line
  and the paper/STATE/OPEN_QUESTIONS changed again (uncommitted).
- **Not committed on purpose:** paper drafts (`docs/research/paper-*.md`), `.claude/agents/*`, the amended expert
  analysis plan, `results/2026-11-26-unanchored-expert-agreement/` (researcher has not said whether to commit it),
  older 14-15 Nov critiques and handoffs.
- **Paper:** `docs/research/paper-draft.md`, about 14,500 words. Lab section written today (§2.7 method, §2.8 item 6
  deviations, §3.11 results with Table 7, Discussion and Limits additions, one abstract sentence). Handoff with every
  number and its source: `2026-11-27-research-modeler-paper-lab-section.md`. Table 1: "all" row moved to a note; v2
  column kept.
- **Deck:** claude.ai artifact Eyy5A85kYv14x13LdBYQSj (version 54). Open fixes: cover date (14 Nov), 31/98 to 31/99,
  slide 8 and changed wording not yet critic-checked; no lab results on the deck yet.

## Azure lab (done)
- Export `~/nhi-lab-export-2026-11-27-2` (outside the repo; never open). Cut-off 2026-11-25T18:01:14Z, 30 days, five
  identities, coverage queries limited to the allow-listed identities, no failed calls.
- Parse: `results/2026-11-27-azure-lab-extraction-q145/` is the current extraction (Q145 applied in DG9). Scoring:
  `results/2026-11-27-azure-lab-scoring-q145/` (six signal models, final seven-model table) plus
  `results/2026-11-27-azure-lab-scoring/nhimg/` (NHIMG-based, provisional codes).
- Result: v3 HIGH on all five (does not separate them, as predicted). NHIMG-based is the only model that separates
  L01/L02 (HIGH) from the managed identities, on first-pass provisional codes; fragile under the coder's hardest calls.
  v2 (reference) UNRESOLVED on all five. 44 of 85 main-view cells missing, by cause: 28 observed but no scoring rule
  (Q78/Q121 open), 10 baseline too short, 2 workload binding by design, 2 IP empty, 2 no leaked-credential feed.
- Label correction: in pre-2026-11-27 lab files, "v2" means **v1** (`V2CrosswalkModel`).

## Researcher rulings today (all in DECISIONS.md)
Export scoped to allow-listed IDs; parser reads "None" timestamps as missing; declared file built by java-implementer;
catalog offset -6 (query about 6 h after cut-off, no grant changes in between); rules final; NHI02 = SPS; observed
unscored cells coded M; seven models on the lab; NHIMG coded by an agent from fact cards (deviation from P-063(e));
v2 reverse mapping (D1.2 to D1.2+D2.4, D3.2 to D3.2+D3.4, D4.3 dropped) and known ranges as DEGRADED intervals on DG7;
Q145 drop catalog sensitivity in telemetry-only (applied to cards and parser); Q146 keep L10 agent label; Q147 show
action lists; Q148 keep "observed", disclose generated traffic; keep gaps as missing, not assumed normal.

## Open, one at a time with a recommended option
1. **Q149** (from the lab-section writer): the seven-model amendment added **NHIMG-based and v2 (reference)**, not v1
   (v1 was already one of the five pre-registered models, under the label "v2"). Recommended A: confirm; the paper
   already says this. The 2026-11-27 DECISIONS ruling text says "v1 and NHIMG added" and needs correcting.
2. **Q150**: appendix A.6 still says "Azure lab (method only)"; §2.2 says lab cards "will use". Update both.
3. Critic pass on §2.7, §2.8 item 6, §3.11 and Table 7 (numbers against source files).
4. Funding statement.
5. Wording of v3 vs the NHIMG-based model on S01-S30 (recommended: small and not robust, Holm p 0.046).
6. A's wording checks (earlier round mentions; withheld sensitivities; RQ2 rewording; unsure sentences).
7. Citations: incident-report authorship (person or organisation); CVSS v4.0 document version; Report 5 author, date,
   institution; Krippendorff 2nd ed. p. 241.
8. Final critic pass over the whole paper; merge the reference list (`paper-references.md`) into the paper.
9. Deck fixes; add a short lab slide if the researcher wants one.
10. Commit when the researcher asks (paper drafts and agent files only if asked). Mark P-078 Declined only if the
    researcher says so.
11. Housekeeping: delete old export folders `~/nhi-lab-export-2026-11-26`, `-27`, `-27-1` only with the researcher's
    say-so (the researcher deletes them); delete the lab working folder on the APP02 host; confirm the lost Cloud Shell
    secret for NHI02 was deleted.

## Standing constraints
- No agent connects to Azure; the researcher runs every export and traffic script.
- Never open `scripts/azure-export/local/*`, `~/nhi-lab-private/mapping.json`, `~/nhi-lab-private/traffic-ledger.csv`
  (header/research-ID columns only if needed), any `~/nhi-lab-export-*` (aggregate coverage fields only if needed),
  `results/*/local-review/`, or raw expert rating files (names). Research IDs only; no Azure names or IDs anywhere.
- Experts are Expert A / Expert B; raw rating files stay in Downloads.
- Commit locally only when the researcher asks; never push.
- Plain language; one decision at a time, recommended option first; only the researcher accepts decisions.
- Say "verification" for implementation agreement; the expert round is "agreement with two experts", never validation.
- The critic tends to write into DECISIONS/OPEN_QUESTIONS; tell it not to.
