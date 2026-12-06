# NHIMG-based model codes for the five Azure lab intent cards (2026-12-06)

_Research-modeler, 2026-12-06. Codes only: no model was run and no level or decision was computed._

## Status (facts)
- **AI first pass, for the researcher's review.** The coder is a repository agent (the research-modeler), not an
  independent human coder. The standing is the same as the S01-S30 first pass and the 2026-11-27 export-based lab
  codes: first-pass and provisional.
- **Coded after the export (2026-12-06). This is not a pre-export prediction.** The pre-export record of
  2026-11-25 (`results/2026-11-25-azure-lab-intent-predictions/`) has no NHIMG codes. These codes fill the NHIMG cell
  of the intent-card comparison after the fact. Any table that uses them must label them "coded after the export".
- Researcher decision of 2026-12-06 (recorded in `docs/context/DECISIONS.md` by the clerk).

## Inputs and rules
- **Card facts:** `results/2026-11-25-azure-lab-intent-predictions/lab-intent-cards.json`, arm1 cells only (arm1 =
  arm2), fields `basis`, `source` and `note`. SHA-256 at coding time:
  `23033bcc463801ef55c7942f8ff403b1af8ececab1f660985b48fc2a64835cfc`.
- **Rubric:** `docs/research/nhimg-card-scores.md` sections 2.0-2.7, frozen (P-029). I recomputed the SHA-256 from the
  file: `1b22fd17570f52ddf6be60f68d8405530ed41e33cf9a2ae4843d173aa0b8bb6c`. It matches section 2.8, and I did not
  change the rubric. Model inputs follow `docs/research/nhimg-model.md` section 1. Per P-026, I coded the facts against
  the guide's factor definitions, not through a crosswalk of the 17 signals.
- **Cells coded "not designed" (A) on the intent card are not evidence of the Low state (rubric C3).** The NHIMG model
  has no "assumed normal" code (`nhimg-model.md` section 6, N9). So where only an A cell carries a fact, the factor is
  U or carries a p floor. This is a convention difference from v3 (Q91 option A applies to v3 signal coding), not a new
  rule.
- **Format:** `codes/lab_nhimg_intent_codes.csv` has the same 5 columns and 14 rows per card as
  `results/2026-11-27-azure-lab-nhimg/codes/lab_nhimg_codes.csv`, which `LabNhimgRunner` reads. There are 70 rows. The
  one line of rationale per code, citing the intent-card cell text, is in the `justification` column. Factor
  justifications start with `code [deciding parts]`, as the runner requires. The `impact` rows are derived values
  that the runner does not read.
- **View label:** `intent`. `LabNhimgRunner.VIEWS` currently reads only `telemetry_plus_declared` and
  `telemetry_only`, so scoring this file needs the implementer to pass or add the view `intent`. That is a run-path
  change, not a model change. I did not relabel the rows as a telemetry view because these cards hold no telemetry.

## What I did and did not see (disclosure)
- **Not opened:**
  - `lab_predictions.csv`, `card_cells.csv`, `not_designed_cells.csv` and `model_configurations.txt` of the
    2026-11-25 run;
  - the 2026-11-27 fact cards and every other export or extraction output;
  - any NHIMG or other model output for L01-L10.
- **Opened only for format:**
  - from `results/2026-11-27-azure-lab-nhimg/codes/`: the CSV header, and the view, card and factor columns only;
  - the method preamble (lines 1-29) of `lab_nhimg_codes.md`, not its code tables or hardest calls;
  - the 2026-11-27 README.
- **Partial exposure, disclosed.** To find the file format I read `LabNhimgRunner.java`. Its comments and its
  exploratory-sensitivity code show some export-view codes:
  - C = U on the five view-1 cards that state a Tier-1 tier;
  - R = 7 on L01, L02 and L10;
  - S = 7 on some cards.

  I read these before coding. My C = U follows the rubric's own text ("U: the environment is not stated"). My L02
  R = 5 differs from the export-view 7. I also read S01-S30 first-pass codes (rubric section 3) as precedent.
- No model was run. The impact ranges are the rubric's mechanical combination of the part codes (rubric 2.1).

## Codes per card

| Card | Ctrl | W | R | C | S | Impact | Exposure | Age | Ownership | Usage | LEAK | COMP | DORM-ADM | HUMAN |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| L01 | no | 0 | 7 | U | 7 | 7 | 4p [mech] | 7p [valid] | 1p [owner] | 2 [use, unused] | no | no | no | ns |
| L02 | no | 5 | 5 | U | 7 | 5 | 4p [mech] | U | 1p [owner] | 2 [use, unused] | no | no | no | ns |
| L06 | no | 7 | 7 | U | 5 | 5-7 | 1 [mech] | 1 [valid] | 1p [owner] | 4 [use, unused] | no | no | no | ns |
| L07 | no | 0 | 7 | U | 5 | 5 | 1 [mech] | 1 [valid] | 7 [owner] | 7 [use] | no | no | no | ns |
| L10 | no | 0 | 7 | U | 7 | 7 | 1 [mech] | 1 [valid] | 7 [owner] | 2 [use, unused] | no | no | no | ns |

## Hardest calls (for the researcher to check first)
Each call is my reading of the frozen rubric **[opinion]**, with the alternative stated.

1. **C = U on all five cards.** Each card states "Tier 1" but no environment. Rubric 2.1 gives C 8 only to
   "production Tier-1", and C4 names no inference from a tier to production. The alternative is C = 8, which is the
   S13 precedent ("Tier-1 payment-gateway backend" coded 8). Only L06's impact would move, from 5-7 to 7. On L01, L02,
   L07 and L10 the disclosure channel MIN(R, S) already sets the impact.
2. **L02 W 5 and R 5.** "data change and read in the regulated database (APP06 test table)" is read as scoped to one
   table. If the grant is database-wide, the codes are W 7 and R 7, and impact is 7 instead of 5.
3. **L10 R 7 and S 7 come from different targets.** The whole-database read is of confidential data (APP02). The
   regulated read is one table (APP06). The rubric codes one R and one S per card, so impact is 7, although the card
   states no "broad read of regulated data". Pairing reach with sensitivity per target would give 5. Pairing is not
   a rubric rule.
4. **Ownership 1p for "has an owner" (L01, L02, L06).** The owner exists, but backup owner and attestation are not
   stated. C2 requires the card to say that a fact is not stated. These cards only omit it, so the strict alternative
   is U. U would set a low value of 3 instead of 1.
5. **L01 age 7p.** "long-lived client secret, treated as permanent" is read as no expiry (inf), following the S07
   precedent of 7 for inferred no expiry. The alternative is 8, reading "no expiry" also as the rubric's aggravator.
6. **L06 usage 4.** The declared grant exceeds the declared need only by the right to delete secrets. The rubric's
   test ("Access needed narrower than Access granted") is met literally. Whether the excess is "substantial" is a
   judgement. The alternative is 2.
7. **L07 usage 7.** "dormant (no use planned)" is a declared design, not observed inactivity. "Enabled" is inferred
   from the declared grant. The rubric has no minimum duration for 7, while v3 capped the corresponding D2.3 at 25
   because of the short window.
8. **Usage 2 with parts [use, unused] (L01, L02, L10).** "Active" is taken as "in use". The declared need equals the
   declared grant, so the score is 2 rather than 2p, and `unused` is listed as a deciding part.

## Not done
No model run, no comparison with any output, nothing committed. Scoring is for the java-implementer.
