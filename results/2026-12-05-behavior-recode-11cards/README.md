# Behavior recode rerun, 11-card scope (2026-12-05) - exploratory, post hoc

Researcher rulings 2026-12-05: D3.1-D3.3 (cells coded A only) are missing on S02, S03, S05, S08, S17, S19, S21, S22, S23, S24, S30 (Q154, Q155, extended to 11 cards, S23 added); NHIMG usage codes are NOT changed (P-085, restored). Supersedes `results/2026-12-05-behavior-recode-10cards/`, `-7cards/` and `results/2026-12-05-behavior-recode/` (both kept, marked SUPERSEDED). Input data only. Verification, not validation. Not committed.

- `run.json`: configuration, commands, hashes, deviations. `scripts/run_java_steps.sh`: the Java steps (through the three fixed wrappers).
- `before_inputs/`: pre-recode input and contract files for both scenario files and both NHIMG files (suffix `_pre-2026-12-05`); old-data regression tests read them.
- Subfolders repeat every reported run; `s29-gap-sensitivity/` repeats the S29-as-gap sensitivity.
- `before_after/diff_rows.csv`, `diff_files.csv`: row-keyed diff against the committed originals (ADDED and REMOVED rows listed).
- `paper_numbers_before_after.csv`, `paper_figures_changed.md` (against the ORIGINAL values) and `figures_11_vs_10.md`, both generated from the saved outputs by script, `eleven_cards_before_after_arm2.csv`, `nhimg_equality_check.txt`.
- Verification: v3 Java = Python on 60/60 rows and perturbation counts; coverage cross-check ALL MATCH (20,828 rows); expert scripts 0 mismatches; v2 (ref) recount ALL MATCH; v2-on-v3 regression assertions restored; 442 tests pass; Python --check all match.
