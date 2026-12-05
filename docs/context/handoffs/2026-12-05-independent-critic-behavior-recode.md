# Handoff: independent-critic, behavior recode and rerun (2026-12-05)

**What I reviewed**
- The 2026-12-05 ruling (DECISIONS.md, Q154).
- The two recoded input files and their `before_inputs/` copies.
- `review_cards.json` and `arm-coding-rule-v2.md` (T1, T2, §2.4).
- `results/2026-12-05-behavior-recode/` (`run.json`, README, `paper_numbers_before_after.csv`, `before_after/` and the subfolders).
- The implementer's handoff.
- The accepted text of `docs/research/ieee/main.docx` (dated 2026-12-02).

**How I checked**
- Own code in the scratchpad, run with `python3 -I`.
- v3 from the reference functions on `scenarios_v3_signals_v2.json` (never `load()`).
- My own equal-weight and worst-case models, written from `baselines.md`.
- My own perturbation families, minimum-evidence search and QWK point estimates.
- For NHIMG, v1 and v2 on v3 inputs, recounts from the saved CSVs.
- Bootstrap intervals and Holm p taken from the saved outputs.

**Critique file:** `docs/critique/2026-12-05-critique-behavior-recode.md`

**Result:** verified. No mismatch with the implementer on any figure I recomputed.

**Top-ranked items**
1. **B1.** The paper's coding rule clause (4) and the S17 worked example (Table VI behavior row, its paragraph, the Table VII exposure high pass 0 → 100) now contradict the data. So do `arm-coding-rule-v2.md` T2 and §2.4.
2. **B2.** The ruling's boundary is not written down and is narrower than T1:
   - S02 uses the same form as S24.
   - S06, S07, S18, S26, S28 and S29 use T1-counted forms about misuse.
   - Extending the ruling would move v3's S29 to INVESTIGATE and drop resolved cards from 11 to 9 (Q155).
3. **B3.** There are 73 numbered paper locations with old → new text (critique section 4).
4. **B4.** Items the implementer missed or left open, all now resolved:
   - "19% and 20%" → 22% and 20%;
   - "decision kept on 11 of 12" → 10 of 11;
   - v1 S17 is now Low to High;
   - worst case is at HIGH or above on 28 of 30;
   - the abstract blurred range is now 10% to 31%;
   - Table XX flagged-out worst case is 0.62;
   - the cross-check covers 21,208 rows;
   - mean 2.45 rounds to 2.5;
   - the EW Table X note still holds.
5. **B5.** "The equal-weight baseline never exceeds Low" is now false. "Never issues HIGH or CRITICAL" still holds.
6. **B6.** The run is uncommitted. Three wrappers cited in Appendix A do not compile. `diff_cells.csv` skips 26 files whose row counts changed. The parallel sync of the old contract file is not yet checked (Q156).

**Deviations.** None of the three affects a reported number:
- the old file not recoded (now being synced);
- the wrappers;
- the assertions replaced by a print.

**Earlier items**
- 2026-12-02 R1: closed by ruling.
- R2 and R3: closed by ruling, not in substance.
- R2b (AI-use dates): accepted, but still "October to November 2026" in `main.docx`.
- My 2026-12-02 item 15 (S17 equal-weight "Low"; "eleven assumed-normal") is stale after the recode.

**Proposals and questions added:** P-082 (write the boundary as a rule, align paper and coding-rule text), P-083 (commit, Table XVI row, wrappers, assertions, keyed diff); Q155 (boundary), Q156 (sync check).

**Next for the research-modeler / main session**
1. Get the researcher's answer on Q155 before rewriting III-B clause (4) and III-D.
2. Apply critique section 4 (items 1–73) as tracked changes, after the run is committed.
3. Update `arm-coding-rule-v2.md` T2 and §2.4 (S05, S17, S22, S24 entries) to the ruling.
4. The implementer should complete P-083 and the Q156 sync. Then the critic checks the sync.
