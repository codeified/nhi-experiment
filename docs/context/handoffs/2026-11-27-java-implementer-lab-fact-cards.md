# Handoff 2026-11-27: java-implementer, lab fact cards

Done: wrote plain factual lab cards L01, L02, L06, L07, L10 in two views for a separate NHIMG coder. No coding, no scoring, no model run. Not committed.

Files: results/2026-11-27-azure-lab-nhimg/README.md; results/2026-11-27-azure-lab-nhimg/fact-cards/lab_fact_cards_telemetry_plus_declared.md; .../lab_fact_cards_telemetry_only.md. No Java changed; no tests run.

Inputs: results/2026-11-27-azure-lab-extraction (cells csv, two card JSONs; hashes in the README). Did not open the intent-predictions or scoring folders, home-directory exports, or scripts/azure-export/local.

Not blind: writer saw the extraction cells with their scores.

For the critic: grep the cards for signal ids, provenance codes, class codes (done: none); check each stated fact against the raw column; check the telemetry-only view drops declared facts.

Open questions: see report ambiguities (catalog sensitivity flag in telemetry-only, L10 tier pairing, L06 window counts, host resource RES-3a5f..., oldest-credential reading of the age field).

## Update 2026-11-27: critic corrections applied (java-implementer)

Applied from docs/critique/2026-11-27-critique-lab-fact-cards.md, using the critic's wording: SQL/storage log sentence (S1), rotation "not read" (S2), source-class labels for the managed-identity credential and L01/L02 ownership (S3), L06 network sentence and double space, "less than 1 day of history before the cutoff" and "(calendar dates, UTC)", L07 dormancy wording, L10 agent label (full view) and "(AGT)" removed in both views, L10 empty-IP line, telemetry-only preamble, L01/L02 telemetry-only "target" fix, L10 tier pairing (full view), and "Environment: not specified in the export" on every card. Escalation-capable flag not added.

Pending, left unchanged and marked with HTML comments (PENDING Q145 to Q148): Q145 catalog "sensitive" sentence (telemetry-only L01, L02, L10); Q146 agent label on telemetry-only L10; Q147 action lists on telemetry-only L01, L02, L06, L07, L10; Q148 observed vs lab-generated traffic wording (Observed behavior line of all cards, both views). Remove the comments before the coder receives the files.

Method: edited by a scratchpad script (assert on match counts) rather than gen.py, which no longer matched the files. New SHA-256 values are in the README (plus declared e5c6346c..., telemetry only bf4be9e9...). Not committed. The critic's suggested assertion test (card numbers against raw fields) was not rerun.

## Update 2026-11-27 (later): pending items resolved (java-implementer)

Applied the researcher's rulings Q145-Q148 (end of DECISIONS.md). Telemetry-only view: Q145 sensitive sentence removed on L01, L02, L10; Q146 L10 directory type "user-assigned managed identity" plus the AI-agent label marked "[declared; kept in this view by the 2026-11-25 identity-type ruling]", agent notes unchanged; Q147 action lists added (L01 read, L02 read/update, L10 read [researcher catalog query]; L06 delete/read/update, L07 read [configured, role definition]), values from extraction_cells.csv full-view D4.3 granted_actions_at_highest_class. Q148 no card change; README now states the traffic-script origin. All PENDING comments removed in both files (grep finds none). Full view changed only by removing the Q148 comments. README hashes and change log updated: telemetry plus declared 5df476399d93657117cf0955523f326aa3a461d72d85188ce2b19f239174396f; telemetry only c989c27a1a11fb6c776e5dac426646b4ec9a16f48f90670525650849e02c9074. Not committed; no Java changed; no tests run.

## Main session, 2026-11-27: re-check corrections RC1-RC5 applied
Card SHA-256: 854af08e66701dd8424c6aca9742b953f9d47f6ef6bcf7830c2aeb3094b629f0  lab_fact_cards_telemetry_only.md;10f47cac4d52bb2d6d91133c25897b030ebdbf9a777597627295cb2b31dd161c  lab_fact_cards_telemetry_plus_declared.md;
