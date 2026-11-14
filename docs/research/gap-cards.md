# Gap cards G01-G03 in use, G04 dropped (test only)

_Research-modeler, 2026-11-11. Status: DRAFT for the researcher. Implements the researcher's decision on
gap cards (P-031, accepted with change). Cards were written from primary public disclosures read on
2026-11-11. They are written by the design side, so they are **not held-out data**._

> **Update 2026-11-11 (researcher response on P-043).** **G04 is dropped**: it describes a human
> administrator account, not a non-human identity. The cards in use are **G01, G02 and G03**. The risk
> "machine credentials surviving offboarding" is therefore **uncovered** by S01-S30 and by this set, and
> is reported as uncovered. G04's text and source trace are kept below, marked DROPPED, for traceability
> only; G04 is not coded, not run and not counted. The sanity-check rule (section 1 and analysis plan
> 12.1) is as accepted by the researcher. Change log in section 6.

## 1. Rules for this set (from the researcher's decision)

- **Test only.** No expert review. No validation claim and no expert-agreement claim may rest on these
  cards. Allowed uses: model behaviour, perturbation, and a "known-breach sanity check" (do the models
  rate the cards High or Critical). Say "verification" and "behaviour", never "validation".
- **Outside S01-S30.** IDs G01-G06 are reserved; G01-G03 are used. G04 was written and then dropped
  (human account); its ID is not reused. They are never pooled with S01-S30.
- **Tag.** Every card is a breach analogue. The tag appears in analysis and write-up only, and is never
  shown to experts (there is no expert review of this set; the rule is recorded in case a card is
  ever reused).
- **Model-neutral.** Cards use the repository's eight-field template. They contain no model terms,
  rule names, scores, levels, decisions or signal values. They name no vendor or victim.
- **State, not event [opinion, design choice].** The existing cards describe a condition and say that no
  misuse is described. These cards follow the same convention, so the models are tested on the
  condition and not on hindsight about the breach. The cost: a sanity check on a pre-breach condition is
  a weaker test than one on the breach itself. Each card's "Observed behavior" field therefore says only
  that no unauthorized use is described; the disclosure's account of the breach is in section 3 and is
  not on the card.
- **Facts only from the disclosure.** Every card sentence is traceable to the text in section 3. Where the
  disclosure is silent, the card says "Not stated", as in the existing cards.

## 2. Cards

### G01 Service-account password saved in a personal browser profile

| Field | Text |
|---|---|
| Identity & workload | A service account stored in a customer-support case-management system. |
| Credentials & lifecycle | The account authenticates with a username and password. An employee had signed in to a personal (non-company) browser profile on a company-managed laptop, and the account's username and password had been saved into that personal account. Password age and rotation history are not stated. |
| Access granted | Permission to view and update customer support cases. |
| Access needed | Not stated. |
| Exposure & trust | The saved credential sits in an account the company does not manage. Whether the personal account or device is secured is not stated. |
| Observed behavior | No unauthorized use of the account is described. |
| Business consequence | The case system holds files that customers upload to support cases. Some of those files contain session tokens. |
| Evidence limits | The permissions on case attachments, the strength of the personal account's protection, and whether other service accounts are stored the same way are not stated. |

### G02 Integration token held by a third-party vendor

| Field | Text |
|---|---|
| Identity & workload | An OAuth-based integration between a chat-agent product operated by a third-party vendor and the organization's customer-relationship platform. |
| Credentials & lifecycle | The integration authenticates with OAuth credentials that the vendor stores and uses on the organization's behalf. Credential age and rotation history are not stated. |
| Access granted | Access to the organization's customer-relationship platform, including support-case records (customer contact details, subject lines and message bodies). The full set of permissions is not stated. |
| Access needed | Not stated. |
| Exposure & trust | The credentials are held in the vendor's systems, outside the organization's control. The vendor's own protection of them is not described. |
| Observed behavior | No unauthorized use of the integration is described. |
| Business consequence | Support-case text can include pasted logs, tokens and passwords that customers choose to share, although the organization does not ask for them. |
| Evidence limits | Whether the organization monitors the integration's activity, restricts it by network location, or can revoke the vendor's access itself is not stated. |

### G03 Fixed key values built into a product's ticket encryption

| Field | Text |
|---|---|
| Identity & workload | A commercial file-sharing server product, reachable from the internet, that issues encrypted access tickets in request URLs to authorize file downloads. |
| Credentials & lifecycle | The product encrypts and decrypts tickets with an AES key and initialization value that are fixed text strings in the product's code. The function that supplies them returns the same strings every time it runs, so the values never change. |
| Access granted | A valid ticket carries the authorization and the requested file path. The scope of files reachable through tickets is not stated. |
| Access needed | Not stated. |
| Exposure & trust | The download endpoint is reachable by anyone who can send it a request. A party who knows the fixed values can read or create tickets. |
| Observed behavior | No unauthorized use is described. |
| Business consequence | The server holds the organization's shared files and a configuration file that contains further key material. |
| Evidence limits | Whether the same values are used in every installation is not stated on the card; the vendor's code is described as returning fixed strings. The product's deployment count and the organization's patch level are not stated. |

### G04 Administrator account of a departed employee left enabled (DROPPED 2026-11-11, kept for traceability)

_Dropped by the researcher: a human account, not an NHI. Not coded, not run, not counted._

| Field | Text |
|---|---|
| Identity & workload | An administrator account created for a former employee of a state government organization. |
| Credentials & lifecycle | The account was not disabled immediately after the employee left. The account's password age and rotation history are not stated. |
| Access granted | Administrative privileges, including access to two virtualized servers (one running a document-collaboration service) and the former employee's workstation. |
| Access needed | Not stated. |
| Exposure & trust | The account's credentials appear in publicly available channels that contain leaked account information. The account does not use multifactor authentication. The organization's VPN accepts the account. |
| Observed behavior | No unauthorized use of the account is described. |
| Business consequence | A second administrator account, whose credentials are stored locally on one of the servers, has access to on-premises and cloud directory services. |
| Evidence limits | Whether other former employees' accounts remain enabled, and the account's recent sign-in history, are not stated. |

**Fit warning for G04 [opinion].** This is a **human** administrator account, not a machine credential. It
exercises the offboarding gap (a credential outliving its owner's role) but not the machine-credential
part of that gap. I did not find a readable primary disclosure of a retained **machine** credential (see
section 4). The researcher should decide whether to keep it (question 4 of the decision list).
**Outcome (2026-11-11):** the researcher dropped G04 for this reason.

## 3. Source trace (what each card sentence rests on)

All pages were read on 2026-11-11. SHA-256 of the raw HTML is listed because the pages can change.
Quoted text is verbatim from the raw copy unless marked.

| Card | Source (type) | Facts used | Checked |
|---|---|---|---|
| G01 | Okta, "Unauthorized Access to Okta's Support Case Management System: Root Cause and Remediation," D. Bradbury (CSO), 3 Nov 2023, sec.okta.com/articles/2023/11/unauthorized-access-oktas-support-case-management-system-root-cause/ (INC). SHA-256 `9b526e3864d00dcc39dccb79ef240d8cd39d1a1710b9287580a1733ef9fd2332` | "a service account stored in the system itself"; "granted permissions to view and update customer support cases"; "an employee had signed-in to their personal Google profile on the Chrome browser of their Okta-managed laptop. The username and password of the service account had been saved into the employee's personal Google account"; "Some of these files were HAR files that contained session tokens" | Verbatim from raw HTML. The disclosure says the personal-account compromise is "the most likely avenue" (not confirmed); the card therefore says nothing about how the credential was exposed |
| G02 | Cloudflare, "The impact of the Salesloft Drift breach on Cloudflare and our customers," 2 Sep 2025, blog.cloudflare.com/response-to-salesloft-drift-incident/ (INC; the victim's own disclosure that relays the vendor's announcement). SHA-256 `a4c09df676b321c43bd6aeee11488ef22a4cff304de71052e9d81f80e51716fd` | "the threat actor was able to obtain OAuth credentials associated with the Salesloft Drift chat agent's Salesforce integration"; exposure "limited to Salesforce case objects" with "customer contact information related to the support case, case subject lines, and the body of the case correspondence"; "Cloudflare does not request or require customers to share secrets, credentials, or API keys in support cases. However, in some troubleshooting scenarios, customers may paste keys, logs, or othe[r]..." | Verbatim from raw HTML. The vendor's own announcement was **not** read; the credential-theft fact is as relayed by Cloudflare. That the vendor "stores and uses" the credentials is the card's reading of an integration run by the vendor [opinion] |
| G03 | Huntress, "Active Exploitation of Gladinet CentreStack/Triofox Insecure Cryptography Vulnerability," B. Masters, 10 Dec 2025 (updated 18 Dec 2025), huntress.com/blog/active-exploitation-gladinet-centrestack-triofox-insecure-cryptography-vulnerability (IND). SHA-256 `17566dad18ec323299f73eac587d3c8f0924e6c9d7d3bda184fddc40e4419ef9`. NVD record CVE-2025-14611, published 12 Dec 2025 (STD) | "The AES implementation of Gladinet's CentreStack and Triofox products contains hardcoded cryptographic keys"; `GenerateSecKey` "returns the exact same 100-byte text strings"; "Because these keys never change, we could extract them from memory once and use them to decrypt any ticket generated by the server or worse, encrypt our own"; access ticket in query parameter `t` carries "all necessary authorization data and the file being requested"; a forged ticket requested `web.config`, which holds machine keys. NVD: "used hardcoded values for their implementation of the AES cryptoscheme" | Verbatim from raw HTML; NVD via the NVD REST API. **Not stated by either source:** that the values are identical in every installation. The card says so openly. It is inferred from "hardcoded" [opinion] |
| G04 (DROPPED) | CISA and MS-ISAC, advisory AA24-046A, "Threat Actor Leverages Compromised Account of Former Employee to Access State Government Organization," 15 Feb 2024, cisa.gov/news-events/cybersecurity-advisories/aa24-046a (INC, government advisory). SHA-256 `1507704500e3f3d808c873cf1843409bb5673600fc7da4f3a69742551cd70241` | "the compromised account of a former employee with administrative privileges"; "this account was not disabled immediately following the employee's departure"; credentials "appearing in publicly available channels containing leaked account information"; "Neither of the administrative accounts had multifactor authentication (MFA) enabled"; "USER1 had access to two virtualized servers including SharePoint and the workstation of the former employee"; the second account's credentials "were stored locally on this server" and its access covered "both the on-premises AD and Azure AD"; access "through the victim's VPN" | Verbatim from raw HTML. The advisory says the credentials were "likely" obtained from a separate breach; the card states only that they appear in public channels |

## 4. Cards dropped or not written

Fact unless marked.

- **Offboarding with a retained machine credential: no card.** The US Department of Justice press
  release on a former Cisco engineer (N.D. Cal., sentenced December 2020) was the best lead. My fetch
  tools returned an empty page for it, and I did not work around that. Secondary news reports exist but
  are not primary, so the card was dropped. G04 (CISA) was written as a human-account substitute and was
  then dropped by the researcher (2026-11-11). **This risk is uncovered** by S01-S30 and by the gap cards,
  and the write-up reports it as uncovered.
- **LastPass 2022-2023:** the primary post of 1 Mar 2023 was read and says a senior DevOps engineer was
  targeted through vulnerable third-party software, and that API secrets and third-party integration
  secrets were taken. The detail that matters for human custody ("home computer", keylogger, corporate
  vault) is **not** in that post. It is in a support page my tools could not open (certificate error),
  and only in secondary coverage that I did not use. Dropped.
- **Cisco, LastPass, Snowflake (Mandiant, 10 Jun 2024):** Snowflake was read and fits long-lived leaked
  credentials, which S01-S30 already cover, so it is not a gap card.
- **Not written, by scope:** the legacy test-tenant account (Midnight Blizzard) and the agent-found
  token were options in the earlier proposal but are not among the four risks in the researcher's
  decision. The Midnight Blizzard post is already a known positive in SOURCES. Up to 6 cards were
  allowed; 4 were written.
- **Not verified, so not used:** any breach detail that appears only on nhimg.org pages (Coupang, Bybit,
  Home Depot, PocketOS, Codecov and others). They stay leads.
- **Human use of a machine credential.** G01 is a human-**custody** case (a service-account password in
  a personal account). I found no verified primary disclosure of a human **using** a machine credential
  to act. The NHIMG human-use override therefore stays untested by this set [fact about this set].

## 5. Limits of this set

- Three cards in use (G01-G03), positives only, written by the design side. They can show how models
  behave on breach-like conditions. They cannot estimate false positives, and they cannot be called
  held-out.
- Uncovered risks, reported as such: machine credentials surviving offboarding (G04 dropped), and human
  use of a machine credential (section 4).
- The cards omit the breach outcomes on purpose. A model that rates them High or Critical is
  rating a risky condition, not recognizing a breach.
- Coding these cards (v3 signals, NHIMG factors) must follow the same frozen rules and the same
  coders as S01-S30 (R-3). Nothing in the card text was chosen to steer a score. No model was run.

## 6. Change log

| Date | Change | Decision |
|---|---|---|
| 2026-11-11 | Four cards G01-G04 written from primary disclosures | P-031 as amended |
| 2026-11-11 | G04 marked DROPPED (human account, not an NHI); text and source trace kept for traceability; cards in use are G01-G03; "machine credentials surviving offboarding" reported as uncovered; sanity-check rule as accepted | Researcher response on P-043 |
