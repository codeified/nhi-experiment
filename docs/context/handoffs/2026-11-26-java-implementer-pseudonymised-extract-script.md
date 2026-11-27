# Handoff 2026-11-26, java-implementer: pseudonymised extract script (Q140 option A, P-077 as amended)

## Done
- Wrote `scripts/expert-extract/extract_unanchored.py` (Python 3 stdlib, runs with `python3 -I`), `README.md`, and `test_extract_unanchored.py` (12 tests, synthetic fixtures, fake names only).
- Added `scripts/expert-extract/out/`, `scripts/expert-extract/local/`, `*unanchored_extract*.csv` and `__pycache__/` to `.gitignore`.
- No real rating file was opened, searched or read. Not committed. DECISIONS, STATE, OPEN_QUESTIONS, SOURCES, plan not edited.

## Behavior (as specified)
- Inputs: admin JSON, single-reviewer JSON, optional CSV export; several files allowed. Names via `--names-file` (two lines) or `--expert-name` twice. Match is case-insensitive, whitespace-normalised equality on the response name. Errors if an expert is missing or matches more than one response (also across files).
- Pseudonyms: alphabetical case-insensitive order, A then B.
- Output columns: card, rater, overall_rating, rating_index, nei_flag (true/false), nei_reason_present (true/false). Exactly S01-S30 per expert; absent or extra card ids, off-scale levels, non-boolean flags are errors. Null or empty rating gives a blank row, counted and listed by card id on stdout.
- Stdout: counts, blanks, flag counts, submitted true/false per pseudonym, SHA-256 of each input (no file names) and of the output. No names, no rating values. Errors go to stderr, with no names or values, and tracebacks are suppressed.
- Name scan: full name and every token of 3+ characters, case-insensitive substring, on the content before writing and on the written file; a hit aborts, writes nothing (or removes the file) and exits 1. Any hit is a stop even if it is a false match (for example a token like "high").
- Refuses to overwrite an existing output unless `--force`.

## Command for the researcher
    python3 -I scripts/expert-extract/extract_unanchored.py --names-file ~/expert-names.txt --out scripts/expert-extract/out/unanchored_extract.csv /path/to/admin-export.json
(Names file: one name per line, outside the repository or under the gitignored `scripts/expert-extract/local/`.) Paste back stdout only.

## Tests
`python3 -I scripts/expert-extract/test_extract_unanchored.py`: 12 tests, all pass (both formats, CSV, extra non-expert responses, missing expert, duplicate in one file and across files, blank rating, bad level, missing card, name scan, overwrite guard, garbage input). Verification only; no validation claim.

## For the critic to check
- Match rule is exact equality after case-fold and whitespace collapse; a name spelled differently in the tool will give "not found" (safe failure).
- "submitted" prints true only if the JSON value is boolean true; CSV uses true/1/yes.
- The CSV path was tested on a synthetic file matching the stated header only; the real CSV may differ.
- The extract has no timestamps, so "latest ratings" cannot be chosen by the script; duplicates must be resolved by the researcher.

## Open questions
None new. Commit SHAs: none (not committed, as instructed).
