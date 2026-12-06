# Handoff: research-modeler, related-work draft for the paper (2026-12-05)

**Writing only. `docs/research/ieee/main.docx` not touched (open in Word). No Java, test, data, result, spec or
decision status changed. Nothing committed.**

## What was done
- Drafted a compact "Related work" subsection (443 words, four paragraphs, first person singular) answering the
  four reviewer comments in the paper: OAT sensitivity analysis and its blind spot for interactions; prior work on
  lower/upper bounds (interval analysis, Dempster-Shafer, imprecise probability); sufficient-reason / abductive /
  anchor explanations; and academic identity-risk work (risk-based access control, least privilege and role mining,
  insider-threat detection, one public vendor workload-identity page).
- Included the researcher's three access-control papers (Atlam et al. 2020; Khambhammettu et al. 2013; Shaikh et al.
  2012) and reused the paper's [8] for NIST SP 800-30 (the researcher's "Ross 2012" item) instead of a duplicate.
- Each reference is mapped to the sentence it supports, with how it was verified and what was read; each sentence is
  tagged [evidence-backed] or [opinion]. No novelty ("first") claim is made.
- Optional Limitations sentence (33 words) included.
- Checked the paper's own facts in the repo: one-fact tests are one at a time (Section IV-A, SPEC_v3 section 8);
  the minimum-evidence search is exhaustive over subsets of stated facts with others unknown, and runs only on cards
  the model resolves (Section IV-B); v3 bounds are two passes, monotone (SPEC_v3 section 4); seven models = v3 plus
  six alternatives, three of them simple baselines.

## Files changed
- `docs/research/related-work-draft-2026-12-06.md` (new)
- `docs/context/SOURCES.md` (18 rows appended)
- `docs/context/STATE.md` (Research and Model, dated entries)
- this note

## Decisions proposed
None (paper text is the researcher's call; no model or protocol change).

## Sources added
Atlam et al. 2020; Khambhammettu et al. 2013; Shaikh et al. 2012; Sanders & Yue 2019 (ACSAC); Vaidya et al. 2007;
Liu et al. 2018; Microsoft Learn Entra ID Protection workload identities (updated 2026-03-26); Saltelli et al. 2019;
Moore, Kearfott & Cloud 2009; Shafer 1976; Walley 1991; Darwiche & Hirth 2020; Ignatiev et al. 2019; Ribeiro et al.
2018. Verified but not cited: Saltelli et al. Primer; Morris 1991 (resolves the earlier UNCONFIRMED row); de Ru &
Eloff 1996. Dropped: Ferson et al. 2003 (author list inconsistent across records).

## Next
- Researcher: decide whether to use the draft, where (suggested: last subsection of Section II), and renumber the
  IEEE references in order of first citation in Word.
- Researcher: confirm the Microsoft Learn page [29] does not conflict with the employer-product rule; drop it if so.
- Anyone: check the Anchors page range (1527-1535 from a secondary record only) before final submission.
- Independent critic (if asked): check the [opinion]-tagged sentences and the "My problem is different" sentence
  against the full texts of the three access-control papers (only abstracts/first pages were read).

## Open questions
- Should the paper cite a source specifically for "OAT misses interactions"? The draft states it as a consequence of
  the design; Saltelli et al. 2019's abstract supports "one-dimensional corridors" but does not use the word
  "interactions". A full-text check of that paper or the Primer is needed before citing it for interactions.
