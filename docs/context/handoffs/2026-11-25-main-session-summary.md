# Main session summary, 2026-11-25 (start point for the next chat)

Read this first, then `STATE.md`, the end of `DECISIONS.md` and the open rows of `OPEN_QUESTIONS.md`.

## Where things stand (facts)
- **Paper:** `docs/research/paper-draft.md` (about 12,150 words, Arm 2 primary, Appendix A "Assumptions and coding
  rules"). The research-modeler's handoff is `2026-11-24-research-modeler-paper-merge.md`. Not committed.
- **Deck:** claude.ai artifact Eyy5A85kYv14x13LdBYQSj (version 54). Wording changed from "fact" to "signal" where it
  means one input, and from "pilot" to "exploratory study". Open items: the cover date still reads 14 November 2026;
  the tradeoffs notes say 31/98, but elsewhere the figure is 31/99; the critic has not yet checked slide 8 or the
  changed wording.
- **Azure lab:** the researcher frames it as one practical illustration, not part of the paper's core (short
  section, counts only).
  - All extraction rulings are Accepted (DECISIONS.md, 2026-11-24/25), including:
    - Q129: NHI10 takes the highest consequence of its targets (75/75).
    - Q131: a database-grant stand-in, amended so that the researcher's catalog query is used as observed evidence
      ("observed (researcher catalog query)", kept in the telemetry-only view).
    - Q130: NHI01's credential validity is 50.
    - Q132: the owner and active zeros are coded assumed normal.
    - Q133: both window readings are accepted.
  - The researcher's catalog query of 2026-11-25 showed that the database grants match the register exactly.
  - **Commit `816c7ee`** (local, not pushed) holds the lab rules, code and tests (403 pass, v3 at 60/60), plus the
    pre-export intent predictions in `results/2026-11-25-azure-lab-intent-predictions/`.
  - In that run, v3 rates all five identities High; the Report 5 and equal-weight models rate them Low; privilege
    only rates them Moderate; worst case rates them High. No card has an evidence gap, and Arms 1 and 2 are
    identical. v3 does not separate the five lab identities, and the write-up must say so.
- **Uncommitted, left out of `816c7ee` on purpose:**
  - the agent model files (`.claude/agents/*`, including the new `clerk.md`);
  - the paper drafts, older handoffs and critiques.

## Next steps
1. **Researcher:** fill in the object IDs in the private mapping file (outside the repository), then run the export
   with cut-off `2026-11-25T18:01:14Z` (or later if more traffic is generated). Paste back only the first and last
   lines of the output, or STOP lines with IDs replaced by `<id>`.
2. After the export:
   - the critic checks the role table;
   - java-implementer parses the export (telemetry-only and full views) and compares them with the committed
     predictions;
   - research-modeler writes the short lab section.
3. Two lab points the researcher has not answered:
   - **Guide-based model:** it was not run on the lab cards because no guide codes exist for them. Recommended:
     report the lab with five models and say why.
   - **"v1":** confirm that it means the Report 5 model, which the paper's table labels "v2 (reference)".
4. **New expert ratings (arrived 2026-11-25, not yet used):** the researcher has two reviewers' answers, described as
   conducted independently. Format: one overall rating per card (S01–S30), a "not enough information" flag with a
   reason, and free-text reflections.
   - **Facts:** one file is marked not submitted (last saved 2026-11-23); the other is submitted (2026-11-25).
   - The raw files contain participant names and stay outside the repository, in the researcher's Downloads folder.
   - **Before any analysis, ask the researcher:**
     - Are these Expert A and Expert B again, or new reviewers?
     - Did either reviewer see the drafts or any model output?
     - Is the unsubmitted file final?
     - Should the analysis be pre-registered first?
   - Unanchored, independent ratings would be the study's first independent reference. Two raters is still a small
     sample, and results are exploratory unless pre-registered.
5. **Paper questions, one at a time:**
   1. naming: "guide-based", with NHIMG-based named at first mention;
   2. record "exploratory study" in the decisions log;
   3. leave out the gap-flag versus "not enough information" comparison;
   4. decision entries for R11, the S/S0/NA codes and the arms;
   5. card-level expert differences;
   6. Table 1 rows;
   7. the funding statement;
   8. unconfirmed citations.
6. **Housekeeping:**
   - delete the lab working folder on the APP02 host after the export;
   - confirm the lost Cloud Shell secret for NHI02 was deleted;
   - commit the remaining work when the researcher asks.

## Update (later on 2026-11-25): new expert ratings
- **Researcher's answers:** the raters are the same two experts. They rated without any drafts. Both files are final.
- **Pseudonyms:** Expert A and Expert B use the same rule as before, the alphabetical order of the reviewer name.
- **research-modeler** was started on a pre-registered plan, `docs/research/unanchored-expert-analysis-plan.md`, with
  its handoff at `2026-11-25-research-modeler-unanchored-expert-plan.md`.
  - If both files exist, read the handoff and put its open questions to the researcher, one at a time.
  - If they are missing, the run did not finish. Start it again with the same brief: plan before comparison; no
    names; no rule for the "not enough information" flags, offered as a question instead.
- **No comparison** with any model or the earlier round may run until the researcher accepts the plan.
- **Guide-based model in the lab:** settled by P-063(g), which says it joins only in the extended version. The lab
  reports five models.

## Standing constraints
- No agent connects to Azure; the researcher runs every export and traffic script.
- No secrets, Azure names or IDs in the repository or the chat; research IDs only.
- Participants are named Expert A / Expert B in all repository files, and the researcher's ratings are never pooled.
  The expert "not enough information" rule is not recorded.
- Commit locally only when the researcher asks; never push.
- Use plain language, one decision at a time, with a recommended option first.
