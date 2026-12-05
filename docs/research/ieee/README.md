# IEEE version of the practicum paper

**Master file: `main.docx` (researcher's decision, 2026-11-28).** Edit the paper in Word. Do not run
`build_docx.js` again: it regenerates `main.docx` from `main.tex` and would overwrite Word edits. `main.tex` and
`references.bib` are a frozen LaTeX backup as of 2026-11-28 and are not kept in sync.

Workflow: the researcher marks up `main.docx` with Word comments and saves it (closed in Word); Claude reads the
comments and answers with tracked changes and comment replies, checking any number or claim against `results/`.

- `main.tex`: the paper (IEEEtran conference class).
- `references.bib`: the 17 references in IEEE style (converted from `../paper-references.md`, which records how each
  was checked).

Compile on Overleaf: new blank project, upload both files, set the compiler to pdfLaTeX, and compile (bibtex runs
automatically). Page limit: 12 pages excluding references; check the count before the bibliography in the PDF.

Source of every number: `../paper-draft.md`, which cites the `results/` folder for each figure. Placeholder to fill
before submission: the repository URL in Appendix A (marked in red).
