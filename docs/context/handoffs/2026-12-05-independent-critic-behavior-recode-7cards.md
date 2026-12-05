# Handoff: independent-critic, 7-card behavior recode and two-extremes sensitivity (2026-12-05)

**What I reviewed**
- The Q155 ruling (DECISIONS.md) and Q154 to Q156.
- `results/2026-12-05-behavior-recode-7cards/` (run.json, README, `paper_figures_changed.md`, `paper_numbers_before_after.csv`, `before_after/`, `before_inputs/` and the subfolders).
- `results/2026-12-05-two-extremes-coding/` (all files).
- Implementer handoff, addendum 2.
- Both scenario files, the NHIMG v2 file, the regenerated `expected_outputs.json` and `perturbation_expected.json`, the three wrappers and the 11 changed tests.
- `review_cards.json`, `arm-coding-rule-v2.md` (T1, T2, 2.4), `nhimg-card-scores.md` (2.5, 2.6), analysis plan 11.2a.
- The accepted text of `docs/research/ieee/main.docx` (SHA-1 `937f79aa…`, with rounds 4, 4b and 5).

**How I checked:** own code in the scratchpad, run with `python3 -I`, using my 4-card scripts repointed to the 7-card inputs.
- v3: reference functions.
- Equal-weight, worst case, the perturbation families, minimum evidence, QWK and the N/C/M extremes: my own code.
- v1, NHIMG-based, privilege only and v2 (ref): recounts from the saved CSVs.
- Scratch Java runs (outputs in the scratchpad only): `ThreeModelRunner` with NHIMG S08 usage U (and DORM-ADM "no"), and the fixed wrapper.

**Critique file:** `docs/critique/2026-12-05-critique-behavior-recode-7cards.md`

**Result:** verified. No mismatch with the implementer on any figure I recomputed.
- The input diff is exactly the ruling.
- Q156 is resolved: every field of both contract files reproduces.
- The two-extremes figures match: own code for v3, equal-weight and worst case (90/90 each); the group counts for all seven models match.

**Top-ranked items**
1. **K1.** The 7-card line splits the coding rule's own "activity record" class. S08 and S21 move to missing; S03, S19 and S30 stay assumed normal. S19 reads like S21. Adding S03 would drop v3's resolved cards to 10.
2. **K2.** The NHIMG usage change has no basis in the 11.2a linkage (D3 maps to [anom]), and S08 is left halfway. U on S08, with DORM-ADM following its own rule, gives HIGH → INVESTIGATE and an NHIMG QWK point estimate of 0.257 → 0.216. That is a post-hoc move in v3's favour.
3. **K3.** III-B clause (4), the S17 worked example and `arm-coding-rule-v2.md` T2 and 2.4 still contradict the data.
4. **K4.** 82 numbered paper locations (old → new) are in critique section 4. New among them:
   - "23% to 34%" → "24% to 34%" (abstract, V-B, X);
   - "9% to 31%" now holds;
   - Table XII v3 now 20% and 14%;
   - "19%" → 22%.
5. **K5.** v3 results are identical between the 4-card and 7-card runs. Only the averaging models change.
6. **K6, K7.** The two extremes bracket any D3 boundary choice for the signal models, because the N and M inputs are identical before and after the recode. For v3, (a) = (b) by construction. For NHIMG, M = C. The 13 v2-own-policy cases where N is above M come from the evidence-gap action, not from coding.
7. **K8.** The wrapper fix is sound (byte-identical rerun). The rebased tests keep the regression guard: the pre-recode copy equals HEAD. But they read an untracked results file, and no test ties the current inputs to the 7-card outputs.

**Resolved**
- B7: assertions restored.
- B6, partly: wrappers fixed; row-keyed diff; sync checked.
- B2, partly: Q155 ruled, but the boundary is not written as a rule.
- Q156: resolved by this check.
- Self-correction: my 4-card "abstract 10% to 31%" item is withdrawn.

**Proposals and questions added:**
- P-084: write the boundary as one rule; extend it to S03, S19 and S30 or state the exclusion.
- P-085: NHIMG usage, option (A) manual reading or (B) ruling reading.
- P-086: commit, add a regression test on the current inputs, test hygiene, Appendix A commands.
- Q157 (activity-record class) and Q158 (NHIMG usage reading).
- Q156 marked resolved.

**Next for the research-modeler / main session**
1. Get the researcher's answers to Q157 and Q158 before rewriting III-B clause (4), III-D and the NHIMG sentence in III-E. Under P-085 (B), or under (i) of P-084, the implementer must rerun first.
2. Update `arm-coding-rule-v2.md` T2, 2.4(a) and 2.4(f) to the chosen rule (critique 4.1).
3. Apply critique section 4 (items 1–82) as tracked changes after the run is committed. Items marked [opinion] are wording proposals for the researcher.
4. If the two-extremes result goes into the paper: report the invariance (it brackets the boundary choice), say that v3's low pass is identical under N, C and M, and keep NHIMG and v2-own-policy rows separate with their caveats (critique 5.3).
5. Implementer: P-086, and `SPEC_v3.md` lines 168–169 and the pack README line 60 (old contract totals).
