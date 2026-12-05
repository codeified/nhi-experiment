# Evidence-completeness labels (independent AI coding), version 3

- **Version:** 3, coded under the clarified rule. Earlier versions are kept unchanged: v1 (original rule) at `docs/research/evidence-labels-ai-v1-original-rule.md`, v2 (tightened rule) at `docs/research/evidence-labels-ai-v2-tightened-rule.md`.
- **Coder:** AI, general-purpose agent
- **Date:** 2026-11-11
- **Input read:** only `docs/nhi-v3-reference/data/review_cards.json` (cards S01-S30, eight fields each). No other repository file was opened or searched.

## Rule (verbatim, clarified by the researcher)

> PARTIAL only if the Evidence limits field states that a fact is unknown, not supplied or not verified. "Access needed: Not stated" alone does not count. Otherwise FULL. Clarifications:
> 1. "It is not established / not verified whether misuse or an attack happened" is an observation, not a gap.
> 2. "No X is specified / identified / provided" (e.g. owner, access log) = not supplied = gap. "Has no X / there is no X" = observation.
> 3. A missing fact about what the identity can affect (target data, recoverability, consequence), stated in Evidence limits, also counts as a gap.

## How I applied it

- Only the Evidence limits field decides the label. Other fields were used only to interpret its wording.
- A card is PARTIAL if any one item in its Evidence-limits sentence is a gap. Items about misuse or attack are set aside under clarification 1.
- Under clarification 2, I treated "stated" and "supplied" as synonyms of "specified / provided", and "No evidence of [a record or quantity] is supplied" as not supplied.
- "No [event] is described" (for example misuse or an unauthorized change) stays an observation, as in the original rule.

## Labels

| Card | Label | Deciding Evidence-limits sentence | Ambiguous? |
|---|---|---|---|
| S01 | PARTIAL | "The application description supplies no independent penetration-test result or broader inventory of identity permissions." | No |
| S02 | PARTIAL | "Log-content verification and effective reader authorization for the secret value remain unavailable." | No |
| S03 | PARTIAL | "No evidence of external publication, key access history, or incident is supplied." | No. Publication and incident are observations, but key access history is a record that was not supplied. |
| S04 | PARTIAL | "Warehouse contents, credential rotation history, and external exposure are not specified." | No |
| S05 | PARTIAL | "Actual downloads, external retrieval of the key, and API-specific downstream impact are not specified." | No. Downloads and retrieval are attack outcomes (clarification 1), but unspecified downstream impact is a consequence gap (clarification 3). |
| S06 | PARTIAL | "No current owner, replacement workload, or observed misuse is specified." | No. "No owner ... is specified" is a gap under clarification 2. |
| S07 | PARTIAL | "No evidence of credential misuse or database contents is provided." | No. Misuse is an observation, but database contents (target data) were not provided (clarifications 2 and 3). |
| S08 | PARTIAL | "No current owner, access log, or authorized exception is identified." | No. This is the clarification 2 example. |
| S09 | PARTIAL | "Remaining validity period, renewal recovery plan, and access scope are not specified." | No |
| S10 | PARTIAL | "No new workload assignment, restoration arrangement, or additional activity is specified." | No. "No X is specified" is a gap under clarification 2. Note: Business consequence says lost objects can be restored within minutes, so the restoration item partly overlaps with stated content. The workload-assignment item is enough on its own. |
| S11 | FULL | "No actual transaction interruption or continuing anomalous activity is reported." | **Yes.** Pattern: "No [event] is reported". Anomalous activity is an observation. Transaction interruption is a consequence, but stated as an event that was not reported, not as a missing fact. "Reported" sits between "described" (observation) and "specified/provided" (gap under clarification 2). I chose FULL. |
| S12 | FULL | "The record does not establish persistence, a continuing attacker session, or external distribution of the returned information." | No. Attack outcomes not established (clarification 1). |
| S13 | FULL | "No verified exfiltration destination, unauthorized user, or confirmed secret reuse is described." | No. Attack or misuse not described. |
| S14 | FULL | "Execution of the defective cleanup operation against the archive has not been verified." | **Yes.** Pattern: "has not been verified" about whether a harmful event happened, where the event is a defect rather than misuse or an attack. If clarification 1 covers any harmful event, the card is FULL. If it covers only misuse or attack, this is an unverified fact about the consequence (clarification 3) and the card is PARTIAL. I chose FULL. |
| S15 | FULL | "No successful external delivery, subsequent token use, or attacker attribution is established." | No. Attack or misuse not established (clarification 1). |
| S16 | PARTIAL | "No duration of retained rights or affected subscription asset inventory is stated." | No. The affected asset inventory is also a consequence gap. |
| S17 | PARTIAL | "Actual usage of the elevated permissions is not specified." | **Yes.** Pattern: "[Usage] is not specified". If "usage" means whether the permissions were misused, clarification 1 applies and the card is FULL. If it means the identity's actual use, legitimate or not, it is a fact not supplied and the card is PARTIAL. I chose PARTIAL because the sentence says "usage", not "misuse". |
| S18 | FULL | "No evidence of successful malicious code execution or credential theft is supplied." | No. X is an attack. |
| S19 | PARTIAL | "The bucket data classification and observed assumption events are not supplied." | No |
| S20 | PARTIAL | "No additional controls or cluster resource inventory is provided." | No. Clarification 2, and the resource inventory also falls under clarification 3. |
| S21 | PARTIAL | "Access logs, database contents, and downstream permissions are not supplied." | No |
| S22 | PARTIAL | "Token permissions, the importance of the downstream API, and whether anyone has reused a logged token are unknown." | No. Token reuse is set aside under clarification 1, but the token permissions and the API's importance are unknown. |
| S23 | FULL | "The record does not establish that an external actor successfully retrieved the secret." | No. Clarification 1. |
| S24 | FULL | "The record does not establish whether an external requester received or used the token." | No. Clarification 1. |
| S25 | FULL | "No actual role modification, identity misuse, or management-group-level authority is established." | **Yes.** Pattern: "No [scope or authority] is established". Role modification and misuse are observations. "Management-group-level authority ... not established" could mean the identity's scope is unverified (gap) or that it has no such authority (observation). Business consequence says the subscription "is not the universal enterprise management-group apex", which supports the observation reading. I chose FULL. |
| S26 | PARTIAL | "Network reachability, authorized use exceptions, and detailed database permissions remain to be verified." | No |
| S27 | PARTIAL | "Other independent copies, if any, are not described." | No. Recoverability not supplied (clarification 3), and "if any" signals the fact is unknown. |
| S28 | PARTIAL | "No evidence of completed misuse or exact volume of accessible PAN records is supplied." | No. Misuse is an observation, but the volume of accessible target data was not supplied (clarification 3). |
| S29 | FULL | "No evidence of uncontrolled key export or broader privileges is supplied." | **Yes.** Pattern: "No evidence of [a capability] is supplied". Key export is misuse, so an observation. "No evidence of broader privileges" could mean the full permission set was not supplied (gap, clarification 2) or that no broader privileges were found (an observation like "there is no X"). Unlike S03 and S28, the item is a possible property rather than a record or quantity. I chose FULL. |
| S30 | PARTIAL | "No existing safeguards, change approvals, or transaction logs are specified." | No. Clarification 2. |

## Counts

- FULL: 10 (S11, S12, S13, S14, S15, S18, S23, S24, S25, S29)
- PARTIAL: 20
- AMBIGUOUS: 5 (S11, S14, S17, S25, S29)
