# Handoff: paper reference list and citation check (research-modeler, 2026-11-26)

## What was done
- Collected every source cited in `docs/research/paper-draft.md` (read 2026-11-26 while another agent was editing it)
  and in `docs/research/unanchored-expert-analysis-plan.md`. Matched each to `docs/context/SOURCES.md`.
- Wrote an APA 7 reference list with DOIs or stable URLs.
- Checked the six unconfirmed citations against public records: Crossref DOI metadata, OpenAlex, BibBase and
  Open Library. Only metadata was checked; no full text was read.
- As instructed, did not edit the paper, STATE.md, DECISIONS.md or OPEN_QUESTIONS.md. Nothing was committed.

## Files changed
- New: `docs/research/paper-references.md`
- `docs/context/SOURCES.md`: added a dated confirmation note to the rows for Cohen 1968, Cameron et al. 2008,
  Holm 1979, Gwet 2008, Hubbard & Evans 2010, Krippendorff, Hayes & Krippendorff 2007 and Cox 2008. No other change.

## Results
| Citation | Result | Checked at |
|---|---|---|
| Cohen (1968) | Confirmed: Psychol. Bull. 70(4), 213–220, doi 10.1037/h0026256 | api.crossref.org/works/10.1037/h0026256 |
| Cameron, Gelbach & Miller (2008) | Confirmed: Rev. Econ. Stat. 90(3), 414–427, doi 10.1162/rest.90.3.414 | Crossref |
| Holm (1979) | Confirmed: Scand. J. Statist. 6(2), 65–70, JSTOR 4615733 (no working DOI) | OpenAlex; BibBase (JSTOR page blocked) |
| Gwet (2008) | Confirmed, with issue (1) added: BJMSP 61(1), 29–48, doi 10.1348/000711006X126600 | Crossref |
| Krippendorff | Could not confirm the page or wording of the .667/.800 convention. Editions confirmed | Open Library; Krippendorff's 2011/2013 note on asc.upenn.edu |
| Hubbard & Evans (2010) | Confirmed: IBM J. Res. Dev. 54(3), Article 2, 2:1–2:10, doi 10.1147/JRD.2010.2042914 | Crossref |

No cited source is missing from SOURCES.md.

## Decisions proposed
None.

## Sources added
None (the task allowed only status updates on existing rows).

## Next agent
- Whoever edits the paper should apply the in-text corrections listed in the final report (for example, remove
  "citation unconfirmed" for the confirmed four, and fix the author names for the incident reports). Line numbers
  will move while the paper is being edited.
- The researcher should check Krippendorff's *Content Analysis* in print (2nd ed. 2004, about p. 241, or whichever
  edition the library holds) and record the page and exact wording.

## Open questions (not added to OPEN_QUESTIONS.md; that was out of scope)
- In-text style for incident reports: APA uses the named author (Bradbury; Masters; Zaman et al.). Should the paper
  follow APA, or keep the organisation as author?
- Which CVSS v4.0 specification revision was read: v1.0 (2023) or v1.2 (2024)?
- Author, date and institution for the Report 5 self-citation.
