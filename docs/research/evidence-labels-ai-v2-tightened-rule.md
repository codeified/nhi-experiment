# Evidence-completeness labels (independent AI coding), version 2

- **Version:** 2, coded under the tightened rule. Version 1, coded under the original rule, is kept unchanged at `docs/research/evidence-labels-ai-v1-original-rule.md`.
- **Coder:** AI, general-purpose agent
- **Date:** 2026-11-11
- **Input read:** only `docs/nhi-v3-reference/data/review_cards.json` (cards S01-S30, eight fields each). No other repository file was opened or searched.

## Rule (verbatim, tightened by the researcher)

> A card is PARTIAL only if its Evidence limits field states that a fact about the identity is unknown, not supplied or not verified. "Access needed: Not stated" alone does not count. A statement that something was not observed (e.g. no misuse described, no evidence of an attack) is an observation, not a gap. Otherwise FULL. Mark AMBIGUOUS where the wording could be read either way, with a note.

## How I applied it

- Only the Evidence limits field decides the label. Other fields were used only to interpret what an Evidence-limits sentence means.
- I counted as "about the identity": its permissions and access scope, credential history and state, activity and access logs, ownership, and the controls on it. I did not count facts only about the target resource, such as its data contents, classification, backups or business impact.
- "No X is described/reported/supplied", where X is an attack, misuse or harmful event, counts as an observation.
- "No evidence of X is supplied", where X is a record or quantity about the identity (for example key access history), counts as a gap.
- "Does not establish whether/that ..." and "has not been verified", when they concern whether the identity's credential was compromised or used for harm, sit between a gap and an observation. I labelled those cards PARTIAL, because the wording says the fact is unverified, and marked them AMBIGUOUS.

## Labels

| Card | Label | Deciding Evidence-limits sentence | Ambiguous? |
|---|---|---|---|
| S01 | PARTIAL | "The application description supplies no independent penetration-test result or broader inventory of identity permissions." | No. The missing permission inventory is a fact about the identity. |
| S02 | PARTIAL | "Log-content verification and effective reader authorization for the secret value remain unavailable." | No |
| S03 | PARTIAL | "No evidence of external publication, key access history, or incident is supplied." | No. Publication and incident are observations, but key access history is a record about the identity's credential that was not supplied. |
| S04 | PARTIAL | "Warehouse contents, credential rotation history, and external exposure are not specified." | No. Credential rotation history concerns the identity. |
| S05 | PARTIAL | "Actual downloads, external retrieval of the key, and API-specific downstream impact are not specified." | **Yes.** The only item about the identity is whether its key was retrieved, which is an attack outcome. "Not specified" reads as a gap, but the content is the kind of thing the rule calls an observation. Downstream impact concerns the API, not the identity. |
| S06 | PARTIAL | "No current owner, replacement workload, or observed misuse is specified." | **Yes.** "No current owner ... is specified" can mean the owner is unknown (a gap) or that the identity has no owner (an observed orphan). "Observed misuse" is an observation. |
| S07 | FULL | "No evidence of credential misuse or database contents is provided." | **Yes.** Credential misuse is an observation. Database contents are not supplied, but that is a fact about the target database rather than the identity. Other fields leave the identity's permission scope undescribed, but the rule looks only at Evidence limits. |
| S08 | PARTIAL | "No current owner, access log, or authorized exception is identified." | **Yes.** An unidentified access log reads as a missing fact about the identity, but "No ... is identified" could also mean none exists. Owner and exception carry the same two readings. |
| S09 | PARTIAL | "Remaining validity period, renewal recovery plan, and access scope are not specified." | No |
| S10 | FULL | "No new workload assignment, restoration arrangement, or additional activity is specified." | **Yes.** "No new workload assignment" and "additional activity" read as observations. "Restoration arrangement" concerns the resource, and Business consequence already says objects can be restored within minutes. "Is specified" wording leaves room for a gap reading. |
| S11 | FULL | "No actual transaction interruption or continuing anomalous activity is reported." | No |
| S12 | PARTIAL | "The record does not establish persistence, a continuing attacker session, or external distribution of the returned information." | **Yes.** "Does not establish" says the fact is not verified, but the facts are attack outcomes, which the rule treats as observations when phrased as "not observed". |
| S13 | FULL | "No verified exfiltration destination, unauthorized user, or confirmed secret reuse is described." | No. This is the "No X is described" form with X an attack. The words "verified" and "confirmed" qualify X but do not say a fact about the identity is unknown. |
| S14 | PARTIAL | "Execution of the defective cleanup operation against the archive has not been verified." | **Yes.** It states that something has not been verified, but that something is a harmful event (deletion by the identity's script), not a static fact about the identity. |
| S15 | FULL | "No successful external delivery, subsequent token use, or attacker attribution is established." | No. This is the "No X is ..." form with X an attack or misuse. Observed behavior also states that the packet was blocked. |
| S16 | PARTIAL | "No duration of retained rights or affected subscription asset inventory is stated." | No. How long the rights were retained is a fact about the identity, and it is not stated. |
| S17 | PARTIAL | "Actual usage of the elevated permissions is not specified." | No. The identity's use of its permissions is not specified. |
| S18 | FULL | "No evidence of successful malicious code execution or credential theft is supplied." | No. X is an attack. |
| S19 | PARTIAL | "The bucket data classification and observed assumption events are not supplied." | No. Role-assumption events are the identity's activity record. |
| S20 | PARTIAL | "No additional controls or cluster resource inventory is provided." | **Yes.** "Controls" could mean controls on the service account (a fact about the identity) or controls in general. "No ... is provided" could mean not supplied or not present. The cluster resource inventory bears on what the identity can reach, but it is mainly about the resource. |
| S21 | PARTIAL | "Access logs, database contents, and downstream permissions are not supplied." | No |
| S22 | PARTIAL | "Token permissions, the importance of the downstream API, and whether anyone has reused a logged token are unknown." | No |
| S23 | PARTIAL | "The record does not establish that an external actor successfully retrieved the secret." | **Yes.** The fact is not established, but it is an attack outcome, which is the observation category. Same pattern as S12. |
| S24 | PARTIAL | "The record does not establish whether an external requester received or used the token." | **Yes.** "Whether" states plainly that the fact is unknown, but it is an attack outcome. Same pattern as S12 and S23. |
| S25 | FULL | "No actual role modification, identity misuse, or management-group-level authority is established." | **Yes.** Role modification and misuse are observations. "Management-group-level authority" concerns the identity's scope, and "not established" could mean unknown. Business consequence states that the subscription is not the management-group apex, which favours the observation reading. |
| S26 | PARTIAL | "Network reachability, authorized use exceptions, and detailed database permissions remain to be verified." | No |
| S27 | FULL | "Other independent copies, if any, are not described." | **Yes.** It states that a fact is not described, but the fact concerns the vault's recovery copies, not the identity. Read more loosely ("a fact relevant to the identity's impact"), it would be PARTIAL. |
| S28 | PARTIAL | "No evidence of completed misuse or exact volume of accessible PAN records is supplied." | No. Misuse is an observation. The exact volume of records the identity can access is a fact about its access scope, and it was not supplied. |
| S29 | FULL | "No evidence of uncontrolled key export or broader privileges is supplied." | **Yes.** Key export is a misuse, so an observation. "Broader privileges" could mean the identity's full permission set was not supplied (a gap) or that no extra privileges were seen (an observation). |
| S30 | PARTIAL | "No existing safeguards, change approvals, or transaction logs are specified." | **Yes.** Unspecified transaction logs and safeguards read as missing facts about the identity's activity and controls, but "No ... is specified" could also mean none exist. Same pattern as S08. |

## Counts

- FULL: 9 (S07, S10, S11, S13, S15, S18, S25, S27, S29)
- PARTIAL: 21
- AMBIGUOUS: 14 (S05, S06, S07, S08, S10, S12, S14, S20, S23, S24, S25, S27, S29, S30)
