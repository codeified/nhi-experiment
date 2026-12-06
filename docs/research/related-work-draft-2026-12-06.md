# Related work: draft subsection for the paper (2026-12-06)

_Research-modeler, written 2026-12-05 for the 2026-12-06 paper round. **Draft only. Not in `main.docx`.** The
researcher decides whether, where and how to use it. Suggested place: a new last subsection of Section II
(Background)._

Responds to the reviewer comments in the paper: (1) one-fact tests are one-at-a-time (OAT) sensitivity analysis and
ignore interactions; (2) lowest/highest risk under missing evidence has prior work (intervals, Dempster–Shafer,
imprecise probability); (3) the minimum-evidence search resembles sufficient-reason / abductive / anchor
explanations; (4) no academic identity-risk work is cited. It also uses the four access-control sources the
researcher supplied (one of them, NIST SP 800-30, is already reference [8]).

**Numbering.** New references are numbered [23]–[36] in order of first use in this draft, after the paper's current
[1]–[22]. IEEE style numbers in order of first citation, so if the subsection goes into Section II the list must be
renumbered in Word. [8] is the paper's existing NIST SP 800-30 Rev. 1 entry.

---

## Draft text (body: 443 words by script count, run-in labels included, citation numbers and the heading excluded)

### F. Related work

*Identity and access risk.* Risk-based access control estimates the risk of each access request at run time and
uses it to grant or deny access [23]. For example, risk can be the product of threat and impact scores for a
subject's access to an object [24], or come from trust and risk values that a subject's record of use updates after
each request [25]. Like NIST SP 800-30 [8], these works combine likelihood-type and impact-type factors. My problem is
different: I rank the standing risk of each non-human identity for remediation when some of the facts behind that
ranking are unknown, rather than decide single requests. Least-privilege research measures over- and under-privilege
from audit logs [26] and derives roles from existing permissions [27]; insider-threat detection uses host, network
and contextual audit data [28]; and one public vendor service flags risky workload identities from sign-in behavior
and offline indicators such as leaked credentials [29]. Such work supplies the kinds of facts my cards record; my
tests ask what happens to the decision when those facts are missing or wrong.

*Sensitivity analysis.* My one-fact tests (missing, blurred, wrong, and assumed normal to missing) are one-at-a-time
(OAT) sensitivity analysis. Saltelli et al. [30] found that many highly cited studies explore the inputs only along
such one-dimensional corridors and leave most of the input space unexplored. In particular, OAT cannot show effects
that appear only when two or more facts change together. My minimum-evidence search does not share this limit: it
evaluates every subset of a card's stated facts, with all other inputs unknown, so it does examine combinations.

*Bounds and sufficient evidence.* Reporting a lowest and highest value has a long history: interval analysis carries
ranges through a calculation [31], Dempster–Shafer theory gives belief and plausibility as lower and upper bounds
[32], and imprecise probability works with lower and upper previsions [33]. v3 is far simpler: it runs two passes over
ordinal levels, with every unknown fact at its lowest and then its highest value, and because it never falls when an
input rises, these two passes give its bounds. It uses no probabilities or belief functions. My minimum-evidence set
is close to a sufficient reason [34] or abductive explanation [35] in explainable AI: a minimal set of inputs that
guarantees a decision whatever the other inputs are. Anchors [36] find such sufficient conditions by sampling, with
probabilistic guarantees; I search all subsets exactly, which a small model allows.

*What this paper adds.* I code every fact as stated, explicitly unknown or not mentioned (assumed normal), and test
the assumed-normal facts separately. I apply the same tests to seven models, including simple baselines, on the same
coded inputs, and I report the direction of each decision change, not only its rate.

---

## Sentence for Limitations (optional)

The one-fact tests change a single fact at a time, so they ignore interactions among facts; only the minimum-evidence
search looks at combinations, and it runs only on the cards each model resolves.

---

## Facts and opinions in the draft

| Sentence (short form) | Tag | Basis |
|---|---|---|
| Risk-based access control estimates risk per access request at run time [23] | [evidence-backed] | [23] abstract: "estimates the security risk value related to the access request dynamically to determine the access decision" |
| Threat × impact per subject–object access [24] | [evidence-backed] | [24] abstract (author preprint): "make authorization decisions by determining the security risk associated with access requests"; "estimates risk as a product of threat and impact scores" |
| Trust and risk values updated by record of use after each request [25] | [evidence-backed] | [25] introduction (author preprint): "Each time a subject requests access to a resource, the history variable is used to determine risk and trust values associated with the request"; reward/penalty points update the history after access |
| These works combine likelihood-type and impact-type factors, like [8] | [opinion] | My reading: [24] states threat × impact; "likelihood-type" for [23] and [25] is my characterization |
| My problem differs (standing risk, remediation, unknown facts, not single requests) | [evidence-backed] for the paper's own design (SPEC_v3 sections 4–5); [opinion] that this is the main difference | I have read abstracts and first pages of [23]–[25] only, not their full treatment of missing attributes. I make no claim that they ignore missing evidence |
| Over- and under-privilege from audit logs [26] | [evidence-backed] | [26] abstract: rule mining of AWS audit logs; "minimize both under-privilege and over-privilege" |
| Roles derived from existing permissions [27] | [evidence-backed] | [27] abstract: "discovering an optimal set of roles from existing user permissions" |
| Insider-threat detection uses host, network and contextual audit data [28] | [evidence-backed] | [28] abstract: works "categorised as host, network, or contextual data-based according to audit data source" |
| Vendor service flags risky workload identities from sign-in behavior and offline indicators such as leaked credentials [29] | [evidence-backed] | [29]: "We detect risk on workload identities across sign-in behavior and offline indicators of compromise"; detection "Leaked Credentials" |
| Such work supplies the kinds of facts my cards record | [opinion] | My mapping (over-privilege to D4.3, activity to D3, leaked secrets to D5.2) |
| One-fact tests are OAT | [evidence-backed] for the design | Paper Section IV-A; SPEC_v3 section 8 "One signal at a time" |
| Saltelli et al.: many highly cited studies explore only one-dimensional corridors [30] | [evidence-backed] | [30] abstract: "explore the input space moving along one-dimensional corridors leaving space of the input factors mostly unexplored"; 42% of highly cited papers in their review |
| OAT cannot show effects that appear only when two or more facts change together | [evidence-backed] as a logical consequence of the design | Not quoted from [30]'s abstract; it follows from changing one input with all others at baseline. If the researcher wants a citation for "interactions" specifically, [30]'s full text or the Saltelli et al. *Primer* (verified below, not read) must be checked first |
| Minimum-evidence search evaluates every subset of stated facts, others unknown | [evidence-backed] | Paper Section IV-B: "an exhaustive search keeps only some of the stated facts and makes every other input unknown" |
| Interval analysis carries ranges through a calculation [31] | [evidence-backed] (standard content of the field) | Title and publisher of [31] verified; text not read |
| Dempster–Shafer belief and plausibility as lower and upper bounds [32] | [evidence-backed] (standard content of the theory) | Bibliographic record of [32] verified; text not read |
| Imprecise probability uses lower and upper previsions [33] | [evidence-backed] (standard content) | Bibliographic record of [33] verified; text not read |
| v3: two passes over ordinal levels; monotone, so the passes give its bounds; no probabilities | [evidence-backed] | SPEC_v3 section 4 items 1 and 3 ("Risk is monotonic in every signal ... lowest and highest results under the evidence rules of this section") |
| Minimum-evidence set is close to a sufficient reason / abductive explanation | [opinion] (the closeness); definitions [evidence-backed] | [34] abstract: "sufficient, necessary and complete reasons behind decisions"; [35] abstract: "cardinality- or subset-minimal explanations" via abductive reasoning |
| Anchors: sufficient conditions by sampling, probabilistic guarantees [36] | [evidence-backed] | [36] abstract: "local, 'sufficient' conditions for predictions"; "with high-probability guarantees". "By sampling" is my summary of the black-box method (abstract says it explains "any black-box model") |
| What this paper adds (three sentences) | [evidence-backed] that the paper does these things (Table III, Sections IV-A, V-B; RQ1 "in which direction"); **no claim of novelty is made** | A "first" claim would need a systematic search, which I did not do |

Notes on scope of the paper's own facts (checked in the repository, 2026-12-05):
- The minimum-evidence search runs only on cards a model resolves (paper Section IV-B "For each card a model
  resolves"); hence the clause in the Limitations sentence.
- "Seven models" = v3 and six alternatives (paper Section I-D: "v3 and six alternatives"), of which three are simple
  baselines (equal-weight average, privilege only, worst case). I say "seven models, including simple baselines",
  not "seven NHI risk models".

---

## References (IEEE), with the sentence each supports and how it was verified

Verification means the bibliographic record was confirmed. It does not mean the full text was read; the "Read"
column says what was read.

| No. | Reference (IEEE) | Supports | Verified how (2026-12-05) | Read |
|---|---|---|---|---|
| [8] | (existing) Joint Task Force Transformation Initiative, "Guide for conducting risk assessments," NIST SP 800-30 Rev. 1, 2012, doi: 10.6028/NIST.SP.800-30r1. | "Like NIST SP 800-30 [8] ..." | Already in the paper; researcher's item 3 (Ross 2012) is the same document, so no duplicate is added | — |
| [23] | H. F. Atlam, M. A. Azad, M. O. Alassafi, A. A. Alshdadi, and A. Alenezi, "Risk-based access control model: A systematic literature review," *Future Internet*, vol. 12, no. 6, Art. no. 103, 2020, doi: 10.3390/fi12060103. | First sentence (risk per access request at run time) | Crossref record (title, five authors, vol. 12, no. 6, article 103, issued 2020-06-11) | Abstract (Crossref) |
| [24] | H. Khambhammettu, S. Boulares, K. Adi, and L. Logrippo, "A framework for risk assessment in access control systems," *Computers & Security*, vol. 39, pp. 86–103, 2013, doi: 10.1016/j.cose.2013.03.010. | "risk can be the product of threat and impact scores ..." | Crossref and OpenAlex (vol. 39, pp. 86–103, Nov. 2013). Note: the DOI suffix is `03.010`, not the `05.003` sometimes guessed | Abstract from the authors' preprint (site.uottawa.ca/~luigi/papers/13_COSE.pdf); publisher page returned HTTP 403 |
| [25] | R. A. Shaikh, K. Adi, and L. Logrippo, "Dynamic risk-based decision methods for access control systems," *Computers & Security*, vol. 31, no. 4, pp. 447–464, 2012, doi: 10.1016/j.cose.2012.02.006. | "... or come from trust and risk values that a subject's record of use updates after each request" | Crossref and OpenAlex (vol. 31, no. 4, pp. 447–464, June 2012) | Introduction of the authors' preprint (lotos.eecs.uottawa.ca/~luigi/papers/12_COSE.pdf); abstract only via a search summary |
| [26] | M. W. Sanders and C. Yue, "Mining least privilege attribute based access control policies," in *Proc. 35th Annu. Comput. Secur. Appl. Conf. (ACSAC)*, 2019, pp. 404–416, doi: 10.1145/3359789.3359805. | "Least-privilege research measures over- and under-privilege from audit logs" | Crossref (pp. 404–416, Dec. 2019) | Abstract (OpenAlex) |
| [27] | J. Vaidya, V. Atluri, and Q. Guo, "The role mining problem," in *Proc. 12th ACM Symp. Access Control Models Technol. (SACMAT)*, 2007, pp. 175–184, doi: 10.1145/1266840.1266870. | "... and derives roles from existing permissions" | Crossref (title "The role mining problem", pp. 175–184, June 2007). Crossref gives the short title "The role mining problem" only; a longer subtitle sometimes seen is not verified and is not used | Abstract (OpenAlex) |
| [28] | L. Liu, O. De Vel, Q.-L. Han, J. Zhang, and Y. Xiang, "Detecting and preventing cyber insider threats: A survey," *IEEE Commun. Surveys Tuts.*, vol. 20, no. 2, pp. 1397–1417, 2018, doi: 10.1109/COMST.2018.2800740. | "insider-threat detection uses host, network and contextual audit data" | Crossref (vol. 20, no. 2, pp. 1397–1417, 2018) | Abstract (OpenAlex) |
| [29] | Microsoft, "Securing workload identities with Microsoft Entra ID Protection," Microsoft Learn, updated Mar. 26, 2026. [Online]. Available: https://learn.microsoft.com/en-us/entra/id-protection/concept-workload-identity-risk. Accessed: Dec. 5, 2026. | "one public vendor service flags risky workload identities ..." | Page fetched 2026-12-05 (canonical URL, `updated_at` 2026-03-26) | Full page (fetch) |
| [30] | A. Saltelli, K. Aleksankina, W. Becker, P. Fennell, F. Ferretti, N. Holst, S. Li, and Q. Wu, "Why so many published sensitivity analyses are false: A systematic review of sensitivity analysis practices," *Environ. Model. Softw.*, vol. 114, pp. 29–39, 2019, doi: 10.1016/j.envsoft.2019.01.012. | "Saltelli et al. [30] found that many highly cited studies explore the inputs only along such one-dimensional corridors ..." | Crossref (eight authors, vol. 114, pp. 29–39, Apr. 2019) | Abstract (OpenAlex) |
| [31] | R. E. Moore, R. B. Kearfott, and M. J. Cloud, *Introduction to Interval Analysis*. Philadelphia, PA, USA: SIAM, 2009, doi: 10.1137/1.9780898717716. | "interval analysis carries ranges through a calculation" | Crossref monograph record (SIAM, 2009; ISBN 9780898716696) | Not read |
| [32] | G. Shafer, *A Mathematical Theory of Evidence*. Princeton, NJ, USA: Princeton Univ. Press, 1976. | "Dempster–Shafer theory gives belief and plausibility as lower and upper bounds" | Crossref record of the De Gruyter reissue (doi 10.1515/9780691214696; author Glenn Shafer; issued 1976; Princeton University Press). Cite the 1976 original; the DOI belongs to the reissue | Not read |
| [33] | P. Walley, *Statistical Reasoning with Imprecise Probabilities* (Monographs on Statistics and Applied Probability, vol. 42). London, U.K.: Chapman and Hall, 1991. | "imprecise probability works with lower and upper previsions" | Open Library edition record OL1882054M (ISBN 0412286602; Chapman and Hall; London, New York; series no. 42; xii, 706 p.; first publish year 1991) | Not read |
| [34] | A. Darwiche and A. Hirth, "On the reasons behind decisions," in *Proc. 24th Eur. Conf. Artif. Intell. (ECAI)*, Frontiers in Artificial Intelligence and Applications, vol. 325, 2020, pp. 712–720, doi: 10.3233/FAIA200158. | "close to a sufficient reason [34]" | Crossref (title, authors, ECAI 2020, start page 712) and IOS Press ebook page (FAIA vol. 325, pp. 712–720) | Abstract (OpenAlex) |
| [35] | A. Ignatiev, N. Narodytska, and J. Marques-Silva, "Abduction-based explanations for machine learning models," in *Proc. AAAI Conf. Artif. Intell.*, vol. 33, no. 1, 2019, pp. 1511–1519, doi: 10.1609/aaai.v33i01.33011511. | "... or abductive explanation [35]" | Crossref (vol. 33, no. 01, pp. 1511–1519, 2019) | Abstract (OpenAlex) |
| [36] | M. T. Ribeiro, S. Singh, and C. Guestrin, "Anchors: High-precision model-agnostic explanations," in *Proc. AAAI Conf. Artif. Intell.*, vol. 32, no. 1, 2018, pp. 1527–1535, doi: 10.1609/aaai.v32i1.11491. | "Anchors [36] find such sufficient conditions by sampling, with probabilistic guarantees" | Crossref (title, authors, vol. 32, no. 1, 2018; no pages in Crossref). **Pages 1527–1535 from a secondary record** (mlanthology.org, via web search); the AAAI page was blocked by a bot check. Check the pages or drop them | Abstract (OpenAlex) |

### Verified but not used (to keep within the word limit)

| Reference | Verified how | Why not used |
|---|---|---|
| A. Saltelli et al., *Global Sensitivity Analysis: The Primer*. Chichester, U.K.: Wiley, 2008, doi: 10.1002/9780470725184 | Crossref monograph (eight authors; online 2007-12-18; ISBN 9780470059975). Print year 2008 not confirmed in the record | Standard text on OAT and interactions, but not read; [30] covers the OAT point |
| M. D. Morris, "Factorial sampling plans for preliminary computational experiments," *Technometrics*, vol. 33, no. 2, pp. 161–174, 1991, doi: 10.1080/00401706.1991.10484804 | Crossref | Screening method built from one-at-a-time steps; not needed for the argument. Confirms the SOURCES row that was marked UNCONFIRMED |
| W. G. de Ru and J. H. P. Eloff, "Risk analysis modelling with the use of fuzzy logic," *Computers & Security*, vol. 15, no. 3, pp. 239–248, 1996, doi: 10.1016/0167-4048(96)00008-9 | Crossref, OpenAlex | Fuzzy risk scoring (reviewer item 2). No abstract available to read; can be added as "and fuzzy risk scoring [x]" in the bounds sentence if the researcher wants it (+5 words) |
| I. Homoliak, F. Toffalini, J. Guarnizo, Y. Elovici, and M. Ochoa, "Insight into insiders and IT: A survey of insider threat taxonomies, analysis, modeling, and countermeasures," *ACM Comput. Surv.*, vol. 52, no. 2, 2019, doi: 10.1145/3303771 | Crossref (title given as "Insight Into Insiders and IT"; subtitle from memory, not verified; pp. 1–40) | Alternative to [28]; one survey is enough |

### Dropped (could not verify)

- **Ferson et al. (2003), "Constructing probability boxes and Dempster–Shafer structures," Sandia report
  SAND2002-4015, doi: 10.2172/809606.** The report exists (OSTI record 809606, 143 pages, Jan. 2003), but the author
  list is inconsistent across records: OSTI and OpenAlex list four (Ferson, "Kreinovick" [sic], Ginzburg, Sentz), a
  search summary lists five (adding D. S. Myers), and the Sandia publication page lists W. L. Oberkampf. The PDF's
  title page is a scan that could not be read. Not cited.
- **Molloy et al. (role mining).** Not searched in detail; [27] covers role mining.
- **A specific "privilege creep" paper.** Not found in this task. The draft therefore speaks of over-privilege and
  role mining, not "privilege creep".
- **A UEBA-specific peer-reviewed survey.** Not found in this task; [28] (insider-threat detection from audit data) is
  used, and the draft does not use the term UEBA.

### For the researcher to check

- [29] is a Microsoft product page. The paper already cites Microsoft ([7]) and uses an Azure lab; please confirm
  that citing it does not conflict with the rule against citing the employer's products. If it does, drop [29] and
  its clause (about 20 words).
- The draft says "Least-privilege research" for [26] and [27]; [27] is about role engineering rather than least
  privilege as such. "Access-control research" is a safer alternative wording.
