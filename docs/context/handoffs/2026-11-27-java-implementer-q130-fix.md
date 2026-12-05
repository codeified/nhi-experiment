# Handoff 2026-11-27, java-implementer: Q130 implementation correction (not committed; not yet parsed)

## What was done
- Applied the Accepted Q130 rule (2026-11-25, option A; DECISIONS ruling 2026-11-27 "Q130 not applied"): NHI01 D1.2 = 50 (Report 5 Appendix A8: secret valid over 90 days or possibly permanent), scored from the secret's start and end dates.
- Root cause: the rules file lab-rules-1.0 did not state Q130 (only the mechanism scores, D4.1, D6.1 and D6.2 anchors). `LabExtractor.d12()` therefore always returned `rawSupported(... "not scored (Q121)")` when the credential-change activity list is empty. The 2026-11-25 ruling was never turned into a rule key or code path, so this is a rule-file plus code change, not code-only. The "Q121" in the reason text was the generic open question for the D1.2 bands.
- Rules file: new keys `d12_long_lived_secret_score` (50), `d12_secret_over_days` (90), `d12_scored_research_ids` (["NHI01"]) with a comment. Version bumped lab-rules-1.0 to lab-rules-1.1 and the status string says 1.1 adds only the Q130 rule, so the extraction manifest records which rules produced it.
- Code: `RuleSet` three accessors (absent keys mean the rule is off); `LabExtractor.d12()` returns `supported(50, "Q130: ...")` when the identity is in the list and has an active secret whose start is known and whose end is null or more than 90 days after start. Otherwise the cell is unchanged. Provenance S, evidence class stays "configured", source CFG; raw quantities unchanged. The audit-rotation branch (non-empty activity list) is untouched.
- Scope decision: the rule is limited to research id NHI01 because Q130 is worded for NHI01. A generic rule would also score NHI02 (max lifetime 365 days, 3 active credentials, in the q145 cells) and change the L02 cell, which the task said not to change. Open question for the researcher: should L02 D1.2 be scored by the same Report 5 band (secret over 90 days)? Not decided here.

## Files changed
- src/main/resources/azure/lab-rules-draft.json
- src/main/java/com/nhi/experiment/azure/RuleSet.java
- src/main/java/com/nhi/experiment/azure/LabExtractor.java
- src/test/java/com/nhi/experiment/azure/LabExtractionTest.java (L01 expected D1.2:S=50 in the hand-worked table; new test q130ScoresNhi01SecretValidityAndNothingElse; version assertion 1.1)

## Tests
Full suite with IntelliJ's Maven: 421 run, 0 failures, 0 errors (one test added by this change). The other cards in the hand-worked baseline table, the replay tests, the S01-S30 and intent-card tests pass unchanged, so no other fixture cell changed. The real export was not run or opened.

## Command for the researcher (not run by me)
    cd ~/nhi-experiment && "/Applications/IntelliJ IDEA.app/Contents/plugins/maven-plugin/lib/maven3/bin/mvn" -q -o compile
    java -cp target/classes com.nhi.experiment.azure.LabExtractionRunner --export=$HOME/nhi-lab-export-2026-11-27-2 --mapping=$HOME/nhi-lab-private/mapping.json --declared=$HOME/nhi-lab-private/declared.json --out=results/2026-11-27-azure-lab-extraction-q130
with the HMAC key exposed as for the q145 run (NHI_LAB_HMAC_KEY, NHI_LAB_HMAC_KEY_FILE or NHI_LAB_HMAC_KEYCHAIN_SERVICE; the same key, so pseudonyms match). The mapping and declared paths are my reading of DECISIONS and earlier handoffs; I did not open that folder, so use whatever paths the q145 run used (the manifest hashes the two files: mapping 15df3da4..., declared 36717dbb...).
Expected diff against q145 (to confirm, not a score prediction): only D1.2 on L01, in every replay that reads the directory configuration, changes from S unscored to S 50 scored with the Q130 reason; DG7 (directory removed) stays M. Everything else, including the L02 D1.2 cell and raw quantities, should be identical except run_manifest (rule version, hashes) and replay_changes.csv rows if any.

## Downstream re-run list after the new extraction exists
1. Seven-model scoring (v3, v1, v2 reference, privilege only, worst case, equal-weight; NHIMG-based separately): re-run, both views, both arms, all replays. L01 D1.2 becomes a scored input instead of M under the unscored-cells ruling, so the six signal models' L01 inputs change; L02 and the other cards' inputs do not.
2. DG replays (DG1-DG9) and the replay-level change tables: re-run from the new folder; the D1.2 cell is present in every replay that reads the directory.
3. Telemetry-only versus telemetry-plus-declared: re-run both; D1.2 is directory configuration, so it is the same in both views and the comparison needs re-running only because L01's inputs changed.
4. Pre-export prediction comparison (comparison_with_predictions.csv): re-run; the intent card already has L01 D1.2 = 50 (IntentCardsTest), so this cell now matches the register where it was M.
5. Lab fact cards and NHIMG lab codes: the fact cards draw on the raw D1.2 quantities (longest lifetime 180 days, age 58 days, no credential without expiry), not on the score or provenance, and the raw quantities do not change. So I expect neither the fact cards nor the NHIMG codes to need re-coding, but the writer should regenerate the fact cards from the new extraction and diff them against the current files; if they are identical, the codes stand. If they are not identical, stop and ask. The NHIMG-based scoring itself depends only on the codes, so it needs no re-run unless the cards or codes change. Its README hashes the older `2026-11-27-azure-lab-extraction` folder, not q145; the hash record would need updating if the researcher wants it to point to q130.
6. Paper lab numbers and the critic re-check (as the ruling already says).

## For the critic
- That the reason text and provenance (S, configured, CFG) are right for a rule that cannot show rotation.
- The NHI01-only scope versus NHI02 (open question above).
- The version bump to lab-rules-1.1 against the "frozen" status of 1.0.

## Not done
No commit, no parse, no edits to DECISIONS, OPEN_QUESTIONS, STATE.md or the paper (per the task). The Implementation section of STATE.md was not updated for that reason; the main session should record test count 421 and this change.

## Addendum: researcher ruling B (NHI02 extended), same day
- `d12_scored_research_ids` is now ["NHI01", "NHI02"]; lab-rules-1.1 status string and `_d12` comment record the Q130 rule for NHI01 plus its post-export extension to NHI02 (ruling 2026-11-27). Same condition for both: an active secret with known start and an end that is null or over 90 days after start; score 50, provenance S.
- Test renamed `q130ScoresNhi01AndNhi02SecretValidityAndNothingElse`: L01 D1.2 = S 50; the default rule list is NHI01 and NHI02; fixture L02 (certificate only, no secret) stays unscored. The fixture has no L02 with a secret, so L02 under the full condition is verified only by the real parse, not by a unit test.
- Full suite: 421 run, 0 failures, 0 errors (no test added in this step).
- Expected diff against q145: D1.2 on L01 and on L02 change from S unscored to S 50 scored (Q130 reason), in every replay that reads the directory configuration; DG7 stays M. If the real L02 has an active secret over 90 days (its q145 raw: max lifetime 365 days; the number of active secrets among its 3 credentials is not shown there), the L02 cell changes; if its only long credential is a certificate, L02 stays unscored and the researcher should tell me. No other cell, raw quantity or card should change; run_manifest and replay_changes.csv differ.
- The command above applies unchanged.

## Addendum 2026-11-27 (later): re-score on the q130 extraction (java-implementer)
- Stale label fixed in src/main/resources/azure/lab-rules-draft.json: status now says 1.1 adds only the Q130 D1.2 rule for NHI01 plus its post-export extension to NHI02 (researcher ruling 2026-11-27); `_d12` already stated the NHI02 extension. No re-parse. The q130 extraction's run_manifest.json keeps the old wording (noted in the new README).
- New folder results/2026-11-27-azure-lab-scoring-q130/ (README, run.json with hashes, seven_model_table.md, comparison_with_previous_scoring.csv vs q145, comparison_with_predictions.csv, replay_level_changes.csv, per-view, v1/, v2-report5/). Base commit 39c82ed, working tree dirty, nothing committed.
- Method: replay-change and prediction-comparison script was not stored in q145; re-created in the scratchpad and validated by reproducing all 18 q145 output files byte for byte.
- Result: no range or decision of any signal model changes on any card in either view. Changes: card cells (L01, L02 D1.2 M 0 to S 50), ruling-M and total-M counts (primary view 28 to 26 and 44 to 42; telemetry-only 31 to 29 and 62 to 60), v2 (reference) missing Report 5 cells (primary L01 and L02 12 to 10; telemetry-only L01 15 to 13, L02 14 to 12), and two replay rows (DG8 L01 and L02 equal-weight no longer change; 34 to 32 lines). Details in the README.
- NHIMG fact cards: raw column of all 1,105 cells identical to q145; cards hold no D1.2 score or provenance wording. The card generator no longer exists, so this is an input-equality check, not a literal regeneration. Cards and codes stand; NHIMG results unchanged.
- Tests: 421 run, 0 failures, 0 errors. STATE.md not updated (not asked); main session to record.
- For the critic: that the equal-weight DG8 change is genuinely a base-equality effect (DG8 L01 Low-High under q130, Low-Very high under q145); that v3, v1, privilege only and worst case are unmoved by a scored D1.2 (identical outputs); the NHI02 rule fired on a real secret (not unit-tested; the L02 cell shows it).
