# Handoff 2026-11-27: independent-critic, lab fact cards

**Reviewed:** the two lab fact-card files in `results/2026-11-27-azure-lab-nhimg/fact-cards/` (L01, L02, L06, L07, L10 in each view), their README and the writer's handoff. I checked them against `results/2026-11-27-azure-lab-extraction/` (CSV raw column, both card JSONs, run manifest) and the guide-based rubric (section 2). I did not open the intent-predictions or scoring folders, the home-directory exports or `scripts/azure-export/local/`. No card, code, data or decision status was edited.

**Critique:** `docs/critique/2026-11-27-critique-lab-fact-cards.md`

**Result:** all 10 card-views fail on wording or attribution. No numeric value is wrong. The CSV and JSONs agree (85/85 rows per view), and the hashes match the README.

**Top items:**
1. Telemetry-only L01, L02 and L10 keep "the data is sensitive" from the catalog record, which carries declared sensitivity (2026-11-26 item 3, still open).
2. "SQL logs: not in the export" is false on all cards. The export has 15 rows, but the last one is 50 hours before the cutoff, so the source is not covered.
3. L10's "agent identity read from the directory" is wrong. The directory shows a user-assigned managed identity, and "agent" is declared. "(AGT)" is a type code on the card.
4. Telemetry-only action lists are inconsistent: L07 states "read", the others say "not specified in the export", which is false.
5. Under-one-day sign-in windows: "0 days" next to "2 active days", and L07's "at least 0 days" can read as dormancy.
6. Rotation is "not read by ruling", not "not observed".

**Resolved earlier items:** 2026-11-26 items 1 and 2, in the extraction output. Item 3 is still open.

**Added:** P-080 (it sits above P-079 in the table; a reorder was blocked, so the researcher or clerk may move it). Q145 to Q148, in a new section at the end of OPEN_QUESTIONS.md.

**For the writer (java-implementer) next:** apply the corrections in the critique after the researcher rules on Q145 to Q147. Regenerate both files, run a scripted fact-to-raw check, and update the README hashes. Separately, the telemetry-only JSON keeps declared wording in L01 and L02 D2.1.

**For the research-modeler:** the paper should disclose the catalog sensitivity treatment and the generated traffic (Q148).
