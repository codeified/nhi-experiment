# Handoff: independent-critic, paper rounds 3-4 and the researcher's own edits (2026-12-02)

**Reviewed.** Scratchpad copies only (the master was not touched):
- Claude round-3 output (dump a);
- the researcher's saved version (dump b);
- the round-4 candidate `r4/main_new.docx` (dump c).

Diffs a→b and b→c. Sources checked: `results/2026-11-26-unanchored-expert-agreement/` (output, script; local-review
aggregate rows only), `results/2026-11-14-v2-baselines/java/output/perturbation_runs.csv`, `scenarios_v3_signals*.json`,
SPEC_v3, `docs/sources/nhimg/guide.txt`, `nhimg-model.md`, `nhimg-card-scores.md`, the NHIMG code file, and the model
code for the equal-weight and privilege-only models.

**Critique file.** `docs/critique/2026-12-02-critique-round3-4.md`

**Top-ranked items.**
- R1: the NHIMG "reviewed by the researcher" claim is unsupported.
- R2: disclosures lost with IV-F (38/510, S29 label-aware coding, the S01 choice, breach mapping).
- R2b: the AI-use dates.
- R3: post-hoc labels in V-F and V-G.
- R4: the statistics paragraph (2,000 vs 10,000; 8-card rationale).
- R5: the seed range 0.04-0.06.
- R7: the worst case, v2 and v1 descriptions, and the Table XIX v3 cell.

**Verified correct.**
- The arm removal.
- V-F QWK and Holm figures.
- Table XXI values and note.
- The NHIMG paragraph, A-G and Table XX against the guide; overrides 2 and 4 never fire.
- The divide-by-25 sentence and the privilege-only formula.
- The 112 blurred tests.
- The minimum-evidence wording (faithful to P-054).
- The Table X note.
- The renumbering.

**Resolved earlier items.** Round 2: F1, F2, F5, F7 and F10(b) resolved. F3 and F10(a) are moot. F4 and F10(d) are
open.

**Proposals and questions added.** P-081; Q152 (NHIMG review record), Q153 (where the deleted disclosures go).

**Next for the research-modeler / main session.**
1. Get the researcher's answers on D1-D5.
2. Apply R1-R11 as tracked changes.
3. Check reference [12] for the percentile pairs-cluster use.
4. Fix [22].
