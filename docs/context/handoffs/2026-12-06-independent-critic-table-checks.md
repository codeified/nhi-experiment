# Handoff: independent-critic, table checks (2026-12-06)

**Reviewed.** Paper text (accepted view, rev19 `cur.txt`), Tables IX–XV and paragraphs P406–P553, against the final outputs. Those outputs are in:
- `results/2026-12-05-behavior-recode-11cards/` (report5-protocol-all-models, coverage-completion, v2-on-v3-inputs, v2-on-v3-inputs-mse-a2m, unanchored-expert-agreement);
- `results/2026-12-06-holm-set-v2/`;
- `results/2026-12-05-two-extremes-coding/`;
- `results/2026-11-27-azure-lab-scoring/v2-report5/`;
- `results/2026-12-06-azure-lab-nhimg-intent/`.

The method was my own `python3 -I` recounts in the session scratchpad, plus `nhi_v3_reference.py` for the decisions under the minimum sets. Nothing outside `docs/critique/` and `docs/context/` was edited.

**Critique file.** `docs/critique/2026-12-06-critique-table-checks.md`

**Top items**
1. P465: on S29 the floor set raises the decision MON → INVESTIGATE, and 5 of the 9 "kept" decisions carry a gap flag. 9/10 (floor) and 7/10 (exact) count different targets and do not conflict.
2. Table IX worst case, blurred: 8% (9, 0) can replace "same as +25 wrong".
3. Table IX caption n: NHIMG blurred n is 109, and the wrong-value n differs for every model.
4. New Table X row for v2 (same inputs, shared): 7, 23 | HIGH→INV 16; MON→INV 7; CRIT→INV 5; CRIT→HIGH 2 | 21, 17.
5. Table XIII: tau-b and AC2 for all six models from the saved outputs (v2: 0.55 [0.30, 0.73] and 0.85 [0.75, 0.93]). The point estimates were recomputed independently.
6. Table XV: v2 under the shared policy gives HIGH on all five (gap flag in the telemetry-plus-declared view). This is a derivation; no saved run exists.
7. "Credential signals 0 of 6" means D1 only; D5.2 credential leakage is 3/4.

**Confirmed.** Every other checked cell in Tables IX, X, XI, XII and XIII. The v2 figures in Table XII, all-at-once and two-extremes are under the shared policy.

**Resolved.** No earlier items; this review extends the 2026-12-06 professor-review spot checks.

**Proposals and questions added.** None. All findings are wording or caption fixes.

**Next for the research-modeler.** Apply the wording and caption fixes in items 1–3 and 7, and add the v2 Table X row and the tau-b/AC2 values. If the paper shows v2's lab decisions under the shared policy, ask the java-implementer for a saved shared-policy output first.
