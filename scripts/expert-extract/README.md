# Pseudonymised extract for the unanchored expert round (P-077, Q140 option A)

Run this on your own machine on the raw rating files. No agent opens those files. The output stays out of git.

1. Write a local names file (one expert name per line, exactly as shown in the rating tool; do not commit it), e.g. `~/expert-names.txt`.
2. Run from the repository root:

       python3 -I scripts/expert-extract/extract_unanchored.py --names-file ~/expert-names.txt --out scripts/expert-extract/out/unanchored_extract.csv /path/to/admin-export.json [/path/to/other-raw-file ...]

3. Paste back stdout only (counts, submitted true/false, SHA-256 of inputs and of the extract; no names, file names or rating values).

Accepts the admin `Download JSON` export, single-reviewer "Download my responses" JSON, or the CSV export. Other people's responses are ignored. It errors if an expert is missing or matches more than one response (remove the duplicate or draft and rerun), if cards are not exactly S01-S30, or if a rating is off the 5-level scale. Blank ratings are written blank and counted. Pseudonyms: Expert A / Expert B by case-insensitive alphabetical order of name. Output columns: card, rater, overall_rating, rating_index, nei_flag, nei_reason_present (flags are true/false). A name scan (full name and every token of 3+ letters, case-insensitive) fails loudly and writes nothing. Any scan hit is a stop, even a false match.

Tests (synthetic fake names only): `python3 -I scripts/expert-extract/test_extract_unanchored.py`
