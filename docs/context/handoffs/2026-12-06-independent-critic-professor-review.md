# Handoff: independent-critic, professor-style review of the paper (2026-12-06)

**Reviewed**
- `docs/research/ieee/main.docx`, with tracked changes accepted, and its `word/comments.xml` (read-only).
- STATE, DECISIONS, OPEN_QUESTIONS and SOURCES.
- The three latest handoffs and the 2026-12-05 critiques.
- `results/2026-12-05-behavior-recode-11cards/`: `run.json`, `paper_numbers_before_after.csv`, and the coverage-completion, baselines and unanchored expert outputs.
- Scenario data `scenarios_v3_signals_v2.json`.

**Critique file:** `docs/critique/2026-12-06-critique-professor-review.md`

**How checked:** my own `python3 -I` scripts in the session scratchpad, recounting from saved CSVs and the scenario JSON. Nothing outside `docs/critique/` and `docs/context/` was edited.

**Top-ranked items**
1. The RQ1 direction result is deductive under the shared policy. 103/103 changes follow the start-position rule.
2. The RQ3 positive result is against models that cannot reach the consensus range. There is no difference against worst case, v2 or (robustly) NHIMG.
3. The direction of the post hoc recode is not disclosed. The abstract's 70% was 58% (7/12), and upper-end QWK moved 0.46 → 0.49.
4. v3's design rules are untested (comment 45). V-G points at the matrix cells.
5. RQ2 is answered on the 10 resolved cards only.
6. V-E and VII rest on a shift test that departed from its plan.
7. Ethics statement and "personal" tenant (opinion; researcher decision).
8. Missing-data literature not cited.
9. Length and copy-editing.
10. The stale `run.json` commit field.

**Numbers:** all spot-checked figures match. These cover Table IV, the V-A baselines, Table IX (missing, blurred and wrong rows, false reassurance and escalation), the V-B text, Table XIII and C1, tau-b, exact 7/10, and the Table XVII note.

**Resolved:**
- Related work.
- The comment items listed in critique section 3.
- 2026-12-05 R2b (AI-use dates) and B1 (S17 and clause 4).

**Proposals and questions added:** P-090 (text for items 1-3), P-091 (one-switch sensitivity run); Q161 (ethics sentence), Q162 ("personal" tenant). Source added: Rubin 1976.

**Next for the research-modeler (with researcher sign-off)**
1. Draft the P-090 text changes as tracked changes: V-B and abstract or conclusion direction sentence, III-E comparator sentence, VIII recode-direction sentence.
2. Add the III-C design-assumptions sentence. The researcher decides whether to run P-091.
3. Put the RQ2 scope in the abstract. Retitle V-E or give the reason for the plan departure.
4. Trim the abstract to ≤250 words, copy-edit I-A and I-E, reconcile the policy statements in III-C, VI and Tables IX and XII, and check the body is ≤12 pages in the PDF.
5. java-implementer: update `run.json` `code_commit` to the committed SHA.
