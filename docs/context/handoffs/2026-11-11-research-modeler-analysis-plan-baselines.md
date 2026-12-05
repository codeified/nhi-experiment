# Research-modeler: analysis plan and baselines (C1, C2, C6, C7, P-001)

- **Done:** drafted the analysis plan (hypotheses, outcomes, statistics, decision rules, a-priori configuration choice, NEI handling) and precise baseline definitions. C1: verification/validation wording fixed in plan. C2: blinding, draft-randomization, independent coders. C6: rule-ablation standard stated in advance, R14 admission. C7: scenario-cluster bootstrap, Holm, mixed-model backup.
- **Files changed:** `docs/research/analysis-plan.md` (new), `docs/research/baselines.md` (new), `docs/context/DECISIONS.md` (P-015, P-016, P-017), `SOURCES.md` (4 UNCONFIRMED rows), `OPEN_QUESTIONS.md` (Q10, Q11), `STATE.md`.
- **Not done:** no Java, spec, data or results touched; no status changes. I did not recompute critique figures (CIs, 20/30 to 24/30, 27/30). No baseline outputs computed, to avoid any appearance of choosing baseline parameters by agreement.
- **Next:** researcher decides P-015 to P-017 and Q10 (and earlier P-001..P-014, Q4, Q8). Then java-implementer builds baselines in a separate package with the tests listed in baselines.md, Arm 3 (P-008), cluster bootstrap. Critic moves the critique file to `docs/critique/` (Q6) and verifies UNCONFIRMED sources.
- **Open questions:** Q10, Q11 (and Q4, Q5, Q8).
