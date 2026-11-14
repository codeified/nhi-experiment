# Output-dependent detail for the 2026-11-13 critique

**Researcher: do not open this file until your own coding is finished.** It names cards and quotes
model outputs from `results/2026-11-13-unknown-rule-swap/` and
`results/2026-11-11-contract-reissue-s29/`. The main critique is
`2026-11-13-critique-three-model-and-swap.md` and does not need this file to be read.

## Driver versus damage-floor flag (critique 2.1)

Source: `run1-v3-unknown-rule-nhimg/java/output/v3_baseline.csv` (swap) against
`2026-11-11-contract-reissue-s29/java/output/v3_baseline.csv` (switch off). Method: filter
`unknownFloorApplied = true` (8 rows of 60), then compare the driver text with the raised vector.

- Three rows (Arm 2: S25, S26, S27) carry the driver "Impact only/damage floor/unknown floor". Their
  raised low likelihood is Moderate and impact is High, so the matrix cell is High and the floor does
  not fire in the vector that feeds the action text. "Impact only" is also wrong for the raised vector.
- Switch off, S25 and S26 (Arm 2) carry the action "Review now, with a named owner: confirm the access
  is needed, scoped and monitored". Under the swap they carry "Fix now, with a named owner". The
  decision (HIGH) does not change. So the swap changes the action text of two of the three
  floor-test cards without changing any decision, and the "decisions changed" counts in
  `changed_card_counts.txt` do not show it.
- S27 (Arm 2) keeps "Act now and confirm the missing fact" in both runs.
- Cards S25-S27 are the floor cards named in P-011, so floor-prevalence statements would differ by
  which source (driver or flag) is used.

## Other output facts I relied on (counts only)

- Run 1 sets `unknownFloorApplied` on 8 of 60 v3 rows (1 in Arm 1, 7 in Arm 2), matching the
  implementer's `changed_card_counts.txt` (7 and 1). The high side is unchanged on all 60 rows in my
  recompute.
- Run 2 NHIMG rows equal the first-pass N-S2 rows on every field except the configuration label.
