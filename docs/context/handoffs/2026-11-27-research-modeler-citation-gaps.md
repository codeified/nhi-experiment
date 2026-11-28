# Handoff: research-modeler, four citation gaps (2026-11-27)

## What was done
Checked the four citation gaps listed in `2026-11-27-main-session-summary-2.md` (open item 3) using public pages and
the researcher's own Report 5 file only. No paper body, spec, code, data or decision status was changed.

1. **Incident-report authorship** [evidence-backed]. All three pages name people as authors: Okta, David Bradbury
   (CSO), 3 Nov 2023; Cloudflare, Sourov Zaman, Craig Strubhart and Grant Bourzikas, 2 Sep 2025 (visible byline and
   `blogAuthor` in raw HTML); Huntress, Bryan Masters, published 10 Dec 2025, last updated 18 Dec 2025. The reference
   entries were already correct. The body (section 2.2) still says "Okta (2023)", "Cloudflare (2025)", "Huntress (2025)".
   A correction table is now in `paper-references.md`. Confidence: high.
2. **CVSS v4.0** [evidence-backed for the change log]. The revision history has three entries, not two: v1.0
   2023-11-01, v1.1 2023-11-09, v1.2 2024-06-18. v1.1 and v1.2 are listed as corrections (metric order; Table 7).
   The passage the paper relies on (Exploitability vs Impact metric sets) is not among them. Recommend FIRST (2023).
   [opinion] The read revision is still not recorded. Confidence: high on the facts, moderate on the recommendation.
3. **Report 5** [evidence-backed]. The first page reads "Progress Report 5", then "Section: CS | Vinit Khera |
   November 1, 2026", then the title. No institution, department or course is named anywhere in the document. Author,
   date and title were filled in; institution left as a placeholder. Confidence: high (author, date, title); the
   institution cannot be found from repository material.
4. **Krippendorff 2nd ed., p. 241**: **not verified.** Secondary sources disagree on the range (Statistics How To p. 241;
   Wikipedia pp. 241–243). The Internet Archive holds a borrowable copy of the 2004 Sage edition, but its search-inside
   was refused to the tools. The flag stays. Confidence that the convention is in the 2nd ed. around pp. 241–243:
   moderate (secondary sources only).

## Files changed
- `docs/research/paper-references.md`: Report 5 entry filled in (author, date, title; institution placeholder);
  new "In-text corrections" table; notes rows for Bradbury, FIRST, Krippendorff, Masters and Zaman et al. updated;
  header date line. Pre-edit copy (session scratch, may be cleared):
  `/private/tmp/claude-501/-Users-vinit-khera-nhi-experiment/66073f9a-97c1-435d-ab99-7c84b4cc0ff3/scratchpad/paper-references.pre-2026-11-27-citation-gaps.md`
  (SHA-256 `1eee05ba...d937`).
- `docs/context/SOURCES.md`: 7 rows appended.
- This handoff.
- `STATE.md` not updated, in line with the 2026-11-27 practice recorded in the main session summary (that file is the
  record today).

## Decisions proposed
None (no `P-` entries). Researcher rulings are listed below.

## Sources added
FIRST CVSS v4.0 spec page (STD, re-read); incident bylines re-read (INC, IND); Report 5 first page (own report);
Wikipedia and Statistics How To (PRAC, leads only); Internet Archive catalogue record; Krippendorff (2004) Human
Communication Research article (PR, unconfirmed lead, not cited).

## Next agent
- Whoever edits the paper body: apply the three in-text author changes in section 2.2 (lines about G01 to G03) once
  the researcher agrees, and the Report 5 citation form if the researcher wants it cited.
- Keep "page unconfirmed" in sections 2.5 and 5 until the researcher has seen the printed page.

## Open questions (for the researcher, one at a time)
1. In-text form for the three incident reports: person authors (recommended) or keep organisation names.
2. CVSS year: 2023 (recommended) or 2024 if v1.2 was read.
3. Report 5: department and institution to add; and whether to self-cite by name or anonymise.
4. Krippendorff page: check pp. 241–243 of the 2nd ed. (for example the Internet Archive loan copy); until then keep
   "page unconfirmed", or drop the page and cite the book only.
