# Evidence-completeness labels (independent AI coding)

- **Coder:** AI, general-purpose agent
- **Date:** 2026-11-11
- **Input read:** only `docs/nhi-v3-reference/data/review_cards.json` (cards S01-S30, eight fields each). No other repository file was opened or searched.

## Rule (verbatim, fixed by the researcher)

> A card is PARTIAL if its text states that a fact relevant to the risk is unknown, not supplied, or not verified, in any field (usually "Evidence limits"). Otherwise FULL. A statement of an observed absence (e.g. "No unusual activity is described", "No evidence of X is supplied" where X is an attack or misuse rather than a missing fact about the identity) is an observation, not a gap. If a sentence is genuinely ambiguous under the rule, still pick a label but mark it AMBIGUOUS and explain.

## How I applied it

- I treated "Access needed: Not stated." as a stated gap, because the rule covers any field and the access the identity needs bears on the risk (it is how excess privilege is judged). Where that is the only gap on a card, I marked the card AMBIGUOUS.
- I treated "does not establish whether/that ..." as "not verified", so a gap, even when the missing fact is about attacker success.
- I treated "No evidence of [attack, misuse, export, theft, incident] is supplied/described" as an observation.

## Labels

| Card | Label | Deciding sentence(s) | Ambiguous? |
|---|---|---|---|
| S01 | PARTIAL | "The application description supplies no independent penetration-test result or broader inventory of identity permissions."; "Access needed: Not stated." | No |
| S02 | PARTIAL | "The permissions associated with the service principal are not specified."; "Log-content verification and effective reader authorization for the secret value remain unavailable." | No |
| S03 | PARTIAL | "No evidence of external publication, key access history, or incident is supplied."; "Access needed: Not stated." | No. Note: the Evidence-limits sentence mixes observations (publication, incident) with a missing fact (key access history), and the missing fact is enough. |
| S04 | PARTIAL | "Warehouse contents, credential rotation history, and external exposure are not specified." | No |
| S05 | PARTIAL | "its API permissions are not detailed."; "Actual downloads, external retrieval of the key, and API-specific downstream impact are not specified." | No |
| S06 | PARTIAL | "No current owner, replacement workload, or observed misuse is specified." | **Yes.** "No current owner ... is specified" can mean the owner is unknown (a gap) or that the identity has no owner (an observation that it is orphaned). "Replacement workload" and "observed misuse" read as observations. No other field states a gap; Access needed is stated ("None"). I chose PARTIAL because "is specified" is wording about what was supplied, not what was observed. |
| S07 | PARTIAL | "its data and permission scope are not described."; "with no stated business-criticality classification."; "No evidence of ... database contents is provided." | No |
| S08 | PARTIAL | "The cloud resources covered by Contributor permissions are not itemized." | No. Note: Evidence limits ("No current owner, access log, or authorized exception is identified") is itself mixed, but the Business-consequence sentence is a clear gap. |
| S09 | PARTIAL | "The API account permissions are not supplied."; "Remaining validity period, renewal recovery plan, and access scope are not specified." | No |
| S10 | FULL | "No new workload assignment, restoration arrangement, or additional activity is specified." | **Yes.** "New workload assignment" and "additional activity" read as observed absences. "Restoration arrangement ... not specified" could be a missing fact, but Business consequence already states "lost objects can be restored within minutes". Every other field is stated, including Access needed ("None"). I chose FULL. |
| S11 | PARTIAL | "its credential mechanism and rotation are not described."; "Downstream API permissions are not enumerated." | No |
| S12 | PARTIAL | "The service identity authentication mechanism is not described."; "The record does not establish persistence, a continuing attacker session, or external distribution of the returned information." | No |
| S13 | PARTIAL | "its maximum allowed secret scope is not specified." | No |
| S14 | PARTIAL | "its credential mechanism is not specified."; "Execution of the defective cleanup operation against the archive has not been verified." | No |
| S15 | PARTIAL | "The exact authentication mechanism of the microservice is not specified."; "the token permissions are not enumerated."; "with no asset-criticality details provided." | No |
| S16 | PARTIAL | "Credential and rotation details are not specified."; "No duration of retained rights or affected subscription asset inventory is stated." | No |
| S17 | PARTIAL | "Application credential configuration is not specified."; "Actual usage of the elevated permissions is not specified." | No |
| S18 | PARTIAL | "Access needed: Not stated." | **Yes.** This is the only gap. Evidence limits ("No evidence of successful malicious code execution or credential theft is supplied") is an observation under the rule. The label depends entirely on counting "Not stated" in Access needed as a gap. |
| S19 | PARTIAL | "The role-assumption credential mechanism is not further specified."; "The bucket data classification and observed assumption events are not supplied." | No |
| S20 | PARTIAL | "the cluster business tier is not specified."; "No additional controls or cluster resource inventory is provided." | No |
| S21 | PARTIAL | "specific database permissions are not detailed."; "Access logs, database contents, and downstream permissions are not supplied." | No |
| S22 | PARTIAL | "Token permissions, the importance of the downstream API, and whether anyone has reused a logged token are unknown." | No |
| S23 | PARTIAL | "the target environment and data classes are not further detailed."; "The record does not establish that an external actor successfully retrieved the secret." | No |
| S24 | PARTIAL | "The record does not establish whether an external requester received or used the token."; "Access needed: Not stated." | No. Note: the Observed-behavior sentence ("no completed external token receipt or use is reported") alone would be an observation, but Evidence limits states the fact is not established. |
| S25 | PARTIAL | "The credential mechanism is not supplied." | No |
| S26 | PARTIAL | "the effective network route between the workload and production database is not fully described."; "Network reachability, authorized use exceptions, and detailed database permissions remain to be verified." | No |
| S27 | PARTIAL | "Authentication and rotation specifics are not provided."; "Other independent copies, if any, are not described." | No |
| S28 | PARTIAL | "The identity authentication method is not supplied."; "No evidence of completed misuse or exact volume of accessible PAN records is supplied." | No |
| S29 | FULL | "No evidence of uncontrolled key export or broader privileges is supplied." | **Yes.** "Uncontrolled key export" is a misuse, so an observation. "Broader privileges" could be read as a missing fact about the identity (its full permission set is not supplied) or as an observed absence of extra privileges. Every other field is stated, including Access needed. I chose FULL. |
| S30 | PARTIAL | "Its credential mechanism is not specified."; "No existing safeguards, change approvals, or transaction logs are specified." | No |

## Counts

- FULL: 2 (S10, S29)
- PARTIAL: 28
- AMBIGUOUS: 4 (S06, S10, S18, S29)
