# Correction to critique NHI_Critique_v3_2026-11-08, item D2 (S29)

Date: 2026-11-11. Author: independent-critic. The original file is not changed; this note
supersedes the S29 description and the sensitivity statement in item D2 (line 183 onwards).

## 1. What D2 got wrong

**[evidence-backed]** D2 calls S29 "privilege creep over time" and says the card states "no
review in 2 years". The card does not say that. `docs/nhi-v3-reference/data/review_cards.json`,
id S29, is titled "Messaging service with nonexportable key operations". Its fields are:
- Identity & workload: a notification service uses key-management functions from a standalone Tier-2 messaging cryptographic service.
- Credentials & lifecycle: signing and encryption keys are nonexportable. The account cannot retrieve raw key bytes.
- Access granted: "inspect assigned key metadata and invoke specified resource-scoped cryptographic operations".
- Access needed: "Reading configuration strings stored in the shared key vault".
- Exposure & trust: no dependency on the enterprise authentication control plane.
- Observed behavior: no unusual cryptographic invocation is described.
- Business consequence: keys can be reissued through a bounded service-recovery process.
- Evidence limits: no evidence of uncontrolled key export or broader privileges.

Nothing in the card mentions review history, time, accumulation or creep. A search of `docs/`,
`src/`, `scripts/` and `results/` for "2 years", "two years" and "privilege creep" finds the
phrase only in D2 itself and in unrelated NHIMG material: the guide's worked example "not
rotated for two years", `nhimg-card-scores.md` and `nhimg-breach-coverage.md`. I cannot
confirm where D2's wording came from. It should be treated as an error, not as a quote.

**[evidence-backed]** D2 also paraphrases the D4.3 anchors wrongly. SPEC_v3.md section 2 defines
25 as "Surplus within the required class (unused actions, broader scope, same class)" and 50 as
"One class above requirement, or sensitive/regulated read beyond need". These do not match
"excess over observed need" and "significant unreviewed access". "Unreviewed" is not part of
either anchor.

## 2. The ambiguity, restated against the card and the spec

**[evidence-backed]** S29 signals in `scenarios_v3_signals.json` (both arms are the same): D4.1 =
S 25, D4.3 = S 25, D6.1 = S 50, D6.2 = S 25, all others A 0. The coded D4.1 of 25 means the
coder treated the granted authority as bounded-read level (C1).

**[opinion]** The main session's reading is correct. The 25-vs-50 question is whether "invoke
specified resource-scoped cryptographic operations" (signing, encryption) is in the same
capability class as the needed "reading configuration strings" (C1, which gives 25), or one
class above (which gives 50). Under the spec's class list a signing or encryption call is not
obviously a "bounded read" (C1). It could be argued to be a single-resource action (C0), or a
data-plane operation that produces artefacts in the service's name (closer to C2). The
"sensitive read beyond need" branch of the 50 anchor does not obviously apply: key metadata is
not described as sensitive, and the keys cannot be exported.

**[opinion] Two further coding problems the original critique missed:**
1. **Need not covered by the grant.** The granted access, as worded, does not include the
   needed access (reading configuration strings from a shared key vault). D4.3 scores surplus
   only. It has no anchor for "grant and need are disjoint". So a coder has to decide whether
   all of the granted authority counts as surplus.
2. **Coupling with D4.1.** If the cryptographic operations are coded one class above C1, then
   consistency suggests D4.1 should also rise to 50. **[evidence-backed]** For S29 this
   coupling does not change the output: with D4.1 = 50 and D4.3 = 50 the result is risk
   Moderate, decision INVESTIGATE, the same as D4.3 = 50 alone. Capability level 2 with
   consequence level 2 gives impact 2, the same as before.

**[evidence-backed] Title inconsistency.** In `scenarios_v3_signals.json`, S29 is titled
"Cryptographic Key Material Extraction Overreach" with Report 5 expected action INVESTIGATE. The
card describes keys that cannot be exported and gives no evidence of extraction. Like S22 and
S24 (D1 and D4 of the original critique), the S29 card appears to have been rewritten after
Report 5. If so, the Report 5 label for S29 may not describe the current card. D4's list of
rewritten cards should include S29. I have not checked Report 5 directly to confirm the
rewrite.

## 3. Does the sensitivity point still hold?

Recomputed with `docs/nhi-v3-reference/reference/nhi_v3_reference.py` (`run()`), Python `-I`.
The script was kept out of the repository. It loads S29 from `scenarios_v3_signals.json`,
replaces only D4.3, and runs both arms. The two arms gave the same results. The baseline matches
`expected_outputs.json` (S29: risk Low, MONITOR_REMEDIATE, d43 25).

| D4.3 coding | Likelihood | Impact | Risk | Decision | Evidence gap |
|---|---|---|---|---|---|
| S 0 | Very low | Moderate | Low | MONITOR_REMEDIATE | no |
| S 25 (current) | Low | Moderate | Low | MONITOR_REMEDIATE | no |
| S 50 | Moderate | Moderate | Moderate | INVESTIGATE | no |
| S 75 | High | Moderate | High | HIGH | no |
| R [25, 50] | Low–Moderate | Moderate | Low–Moderate | INVESTIGATE | yes |
| R [25, 75] or [25, 100] | Low–High | Moderate | Low–High | INVESTIGATE | yes |

- **[evidence-backed] The core point holds.** Moving D4.3 from 25 to 50 changes the S29
  decision by one step, from MONITOR_REMEDIATE to INVESTIGATE. S29 stays sensitive to this one
  coding choice.
- **[evidence-backed] The original wording overstated it in two ways.** (a) "Low" in D2 is the
  risk level. The decision at 25 is MONITOR_REMEDIATE, not the LOW decision. (b) A value of 50
  gives Moderate only. High needs D4.3 = 75 (administrative surplus, C3/C4 where C2 or less is
  needed). Nothing on the card supports 75. So "Moderate or High" should read "Moderate".
- **[evidence-backed]** Under the partial-range coding the researcher chose for P-004
  (DECISIONS.md line 212: floor 25, open ceiling), S29 becomes an evidence-gap case with decision
  INVESTIGATE. The upper bound is High, because the D4.3 cap of 75 binds when the ceiling is
  100. Its decision is then the same as with a point value of 50, but it is flagged as a gap.
  This number comes from the reference code, not from a rerun by the java-implementer. That
  rerun is still the pre-tag task (1) in DECISIONS.md.
- **[opinion]** D2's "High" severity still fits. A one-step decision change hangs on a
  class-membership judgement that the spec does not settle for cryptographic operations. The
  card has a second gap (grant and need are disjoint), and the Report 5 label may be stale.

## 4. Test that would settle it

Give the S29 card and the D4.3 table to at least two independent coders, blinded to signals,
outputs and labels (the P-010 / Q21 pool). Ask two questions: (1) which capability class are
"resource-scoped cryptographic operations" in? (2) how should a grant that does not contain the
stated need be scored? Report agreement. If they disagree, keep the partial range [25, 100] as
the primary coding and report 25 and 50 as sensitivity points. Separately, compare the S29
Report 5 scenario text with the current card to confirm or rule out a rewrite.
