"""Statement-level reading of headline_comparison.csv: which deck/draft statements change direction or conclusion when
S29 is a gap card (P-072). EXPLORATORY; verification of model behaviour on S01-S30, not validation.

Run (repository root): python3 -I results/2026-11-14-v2-s29-gap-sensitivity/scripts/write_statement_changes.py
Every number below is copied from comparison/headline_comparison.csv (ids given) and is checked against it by this
script. The column "changes" is a judgement [opinion]: YES = the direction or the conclusion of the statement changes;
NUMBER = only the figure changes, the statement's direction and conclusion hold; NO = unchanged.
"""
import csv

D = "results/2026-11-14-v2-s29-gap-sensitivity/comparison/"
HC = {r["id"]: r for r in csv.DictReader(open(D + "headline_comparison.csv", encoding="utf-8"))}

# (where used, statement as written, ids, primary, s29-as-gap, changes, note)
S = [
    ("v2-vs-v3 (Reference row, FACTS); draft 10.8, 10.9; critique 3",
     "v3 agreement with Report 5 labels fell from 21 to 20/30 (Arm 1) and from 20 to 19/30 (Arm 2) after the recode",
     ["LA"], "20/30 / 19/30", "21/30 / 20/30", "YES",
     "With S29 as a gap card, agreement equals the old-input figures: the whole fall comes from S29's third coding."),
    ("draft 10.9; critique 3 (safe headline)",
     "Recode changed v3's decision on 1 card per arm (S29, INVESTIGATE to MONITOR_REMEDIATE)",
     ["BL-v3-arm1", "BL-v3-arm2"], "1 / 1 (S29)", "0 / 0", "YES",
     "With S29 as a gap card the recode changes no v3 baseline decision in either arm (levels still move on other cards)."),
    ("draft 10.9", "v3 gap cards rose from 14 to 17 (Arm 1) and from 16 to 18 (Arm 2)",
     ["BL-gap-v3"], "17 / 18", "18 / 19", "NUMBER", "S29 is a gap card again; the rise is larger by one card per arm."),
    ("draft 10.9; critique 3", "Cards with a changed decision (old to recoded), Arm 1 / Arm 2: v1 7/5; equal-weight average 3/2; "
     "privilege only 5/2; worst case 10/6; guide-based 0",
     ["BL-v2-arm1", "BL-v2-arm2", "BL-weighted-average-arm1", "BL-weighted-average-arm2", "BL-privilege-only-arm1",
      "BL-privilege-only-arm2", "BL-worst-case-arm1", "BL-worst-case-arm2"],
     "7/5; 3/2; 5/2; 10/6; 0", "6/4; 2/1; 4/1; 9/5; 0", "NUMBER",
     "Each signal model loses exactly S29 (a down-move in every case). Without S29, every remaining change of the equal-weight "
     "average and privilege only is up, and v1 Arm 2 is all up."),
    ("draft 10.9", "Worst case's two Arm 1 down-moves are S23 and S29", ["BL-worst-case-arm1"], "S23, S29", "S23 only", "NUMBER",
     "The S23 explanation stands."),
    ("learnings item 4 and source 4; draft 10.6, 10.9; critique 1.3",
     "Assumed normal to missing (F3a): v3 changes 12 of 331 decisions in Arm 2 (0 before the recode), all on S29",
     ["F3a-v3-arm2", "CP-v3-arm2-F3a"], "12/331 (all S29); gap opened 50", "0/331; gap opened 38", "YES",
     "The before/after statement '0 to 12' becomes '0 to 0'. The learnings message (removing assumptions moves flags, not "
     "decisions) holds and becomes stronger: no decision changes in Arm 2. Gap opened without a decision change: 38 in both."),
    ("learnings (S29 box); draft 10.6", "F3a v3 Arm 1: 21 decision changes, on S29 (12) and S01 (9)",
     ["F3a-v3-arm1"], "21/348 (S29 12, S01 9)", "9/348 (S01 9)", "NUMBER", "Only S01 remains."),
    ("draft 10.6", "All assumed-normal cells at once (F3b): v3 changes 1 decision in Arm 2 (S29) and 2 in Arm 1 (S01, S29); "
     "equal-weight average 16, v1 9 (Arm 2)", ["F3b-v3-arm2", "F3b-v3-arm1", "F3b-eq-arm2", "F3b-v1-arm2"],
     "1; 2; 16; 9", "0; 1 (S01); 15; 8", "NUMBER", ""),
    ("draft 10.6 table", "F3a other models, Arm 2: equal-weight average 43/331, v1 72/331, privilege only 3/27, worst case 68/331",
     ["F3a-weighted-average", "F3a-v2", "F3a-B1-privilege-only", "F3a-B3-worst-case"], "43; 72; 3; 68", "30; 59; 2; 56", "NUMBER",
     "S29 also carried 13 (equal-weight average), 13 (v1), 1 (privilege only) and 12 (worst case) of these changes. Every change "
     "is still up; 'gap opened, decision unchanged' is unchanged (0, 6, 5)."),
    ("learnings (S29 box); draft 10.3",
     "v3's up-moves under missing and degraded evidence are on S01 and S29 only, its only Arm 1 cards rated MONITOR_REMEDIATE",
     ["UP-v3-missing", "UP-v3-degraded", "DIST-v3"], "S01 6+2, S29 3+1", "S01 6+2 only (S01 is the only Arm 1 MONITOR_REMEDIATE card)",
     "NUMBER", "The mechanism (the INVESTIGATE minimum lifts the only cards below it) is unchanged; one card instead of two."),
    ("learnings item 1; draft 10.3", "Missing evidence pushes v3 down to INVESTIGATE (29 down, 9 up) but v1 and the averaging models "
     "only up (38, 24, 35 up)", ["R5-missdec-v3", "R5-missdec-v2", "R5-missdec-weighted-average", "R5-missdec-worst-case"],
     "v3 9 up 29 down; 38, 24, 35 up", "v3 6 up 29 down; 34, 20, 34 up", "NO", "Direction holds for every model."),
    ("learnings item 2; draft 10.4, 11.1", "v3 under-reporting gives false reassurance in 31/99 tests, over-reporting escalation in 14/98",
     ["R5-under-v3", "R5-over-v3"], "31/99 vs 14/98", "31/97 vs 13/96", "NO", ""),
    ("draft 10.4", "Claim 6 (under minus over, F4-dim, Arm 2): only v3's interval excludes 0, +0.25 [0.06, 0.46]; Arm 1 +0.30",
     ["G6-arm2-v3", "G6-arm1-v3", "G6-arm2-weighted average", "G6-arm2-v2"], "+0.25 [0.06, 0.46] n 63; +0.30",
     "+0.26 [0.06, 0.47] n 62; +0.31", "NO", "Still only v3 excludes 0."),
    ("learnings item 3; draft 10.5", "2-3 verified facts hold v3's priority on 13 of 13 cards; the exact level on 7 of 13 "
     "(assumption-inclusive 13/13, mean 8.5)", ["MSE-v3-Priorityfloor", "MSE-v3-Exactcategory", "MSE-v3-Exactcategory-AI"],
     "13/13 mean 2.38; 7/13 mean 3.14; 13/13 mean 8.46", "12/12 mean 2.42; 7/12 mean 3.14; 12/12 mean 7.92", "NUMBER",
     "Draft 10.5 'on 6 of 13 cards they cannot be supplied from evidence alone' becomes 5 of 12."),
    ("eval-all; draft 10.1, 10.8", "v3 own resolved cards: missing 48/67 (72%), degraded 28/67 (42%), incorrect 26/116 (22%); "
     "decisions 29, 20, 26", ["V3-elig", "V3-missing", "V3-degraded", "V3-incorrect", "R5pt-miss-v3", "R5pt-deg-v3"],
     "13 cards; 48/67, 28/67, 26/116", "12 cards; 45/63 (71%), 27/63 (43%), 25/108 (23%); decisions 26, 19, 25", "NUMBER", ""),
    ("eval-all; draft 10.1", "Point-baseline missing / degraded rows, other models: v1 42/68, 14/68; equal-weight average 24/77, "
     "7/77; privilege only 28/31, 26/31; guide-based 6/14, 2/13",
     ["R5pt-miss-v2", "R5pt-deg-v2", "R5pt-miss-weighted-average", "R5pt-deg-weighted-average", "R5pt-miss-privilege-only",
      "R5pt-deg-privilege-only", "R5pt-miss-guide-based"], "as written", "38/64, 14/64; 20/73, 7/73; 26/29, 24/29; 6/14, 2/13",
     "NUMBER", "Guide-based is unchanged (own card codes, not touched)."),
    ("eval-all footnote; draft 10.1, 10.9", "All-card missing: v3 93/112, guide-based 98/106, v1 86/112, equal-weight average 59/112, "
     "privilege only 29/32", ["R5-miss-v3", "R5-miss-v2", "R5-miss-weighted-average", "R5-miss-privilege-only", "R5-v3-bycon"],
     "93/112 (45 by construction); 86/112; 59/112; 29/32", "92/110 (47 by construction); 84/110; 57/110; 27/30", "NUMBER", ""),
    ("v2-vs-v3", "Missing-evidence decision changes: v2 106/130 (82%) vs v3 38/112 (34%)", ["R5-missdec-v3"], "38/112",
     "35/110 (32%)", "NO", ""),
    ("signal-story", "Least-privilege gap: evidenced on 5 of 13, 10/19 (53%), 'highest rate when known'",
     ["SIG-D4.3", "SIG-D5.1"], "5 of 13; 10/19 (0.53); D5.1 4/8 (0.50)", "4 of 12; 7/15 (0.47); D5.1 4/8 (0.50)", "YES",
     "D4.3 no longer has the highest per-test rate; network exposure (D5.1, 2 cards) does. The slide caution 'the least-privilege "
     "gap and network exposure change decisions more often than criticality' still holds narrowly (0.47 and 0.50 against D6.1 0.45)."),
    ("signal-story; draft 10.2", "Per-signal: D6.1 13 of 13, 21/48 (44%); D4.1 11 of 13, 15/44 (34%); D6.2 13 of 13, 10/50 (20%)",
     ["SIG-D6.1", "SIG-D4.1", "SIG-D6.2"], "as written", "D6.1 12 of 12, 20/44 (45%); D4.1 10 of 12, 15/40 (38%); D6.2 12 of 12, 9/46 (20%)",
     "NUMBER", "Credential, lifecycle, behaviour, D5.1, D5.2, D3.2, D4.2 rows unchanged."),
    ("v2-vs-v3 ('least-privilege gap becomes a top driver'; 'permission depth is the second driver')",
     "Count ranking D6.1 (21), D4.1 (15), D6.2 (10), D4.3 (10)", ["SIG-rank"], "D4.3 tied third", "D6.1 (20), D4.1 (15), D6.2 (9), D4.3 (7)",
     "NUMBER", "Permission depth stays second. D4.3 falls to fourth alone; 'top driver' is weaker [opinion]."),
    ("draft 10.2", "Totals 75/250; consequence 31/98 (0.32) vs capability-and-gap 28/78 (0.36); dimension removal: consequence "
     "13/13 ranges, 12 decisions; capability 8/12", ["SIG-total", "SIG-D6", "SIG-D4", "DIM-D6", "DIM-D4"], "as written",
     "70/234; 29/90 (0.32) vs 25/70 (0.36); 12/12, 11; 7/11", "NO", "Per-test reading unchanged."),
    ("draft 10.3", "Baseline decisions Arm 1 (LOW..CRITICAL): v1 3/10/17/0/0; equal-weight average 2/14/14/0/0; never HIGH or CRITICAL",
     ["DIST-v2", "DIST-weighted-average"], "3/10/17/0/0; 2/14/14/0/0", "2/10/18/0/0; 1/14/15/0/0", "NUMBER", ""),
    ("draft 10.3", "Share of cards below / above the consensus (lowest end, Arm 2)", ["BA-v3", "BA-worst-case"],
     "v3 0.07/0.07; worst case 0.00/0.62", "v3 0.07/0.07; worst case 0.00/0.66; others unchanged", "NO", ""),
    ("draft 10.7; critique 3", "QWK lowest end (primary outcome), Arm 2: v3 0.94, guide-based 0.49, privilege only 0.50, v1 0.18, "
     "equal-weight average 0.15, worst case 0.11", ["EA-v3-low", "EA-worst-case-low"], "as written",
     "unchanged except worst case 0.05 [-0.08, 0.21]", "NO", "Primary outcome unchanged for five of six models."),
    ("draft 10.7 table", "QWK upper end and decision, Arm 2: v3 0.80 / 0.89; worst case 0.80 / 0.22; privilege only 0.29 / 0.47; "
     "v1 0.12 / 0.09; equal-weight average 0.05 / -0.03; v3 Arm 1 0.84 / 0.92",
     ["EA-v3-up", "EA-v3-dec", "EA-worst-case-up", "EA-worst-case-dec", "EA-privilege-only-up", "EA-privilege-only-dec",
      "EA-v2-dec", "EA-weighted-average-dec", "EA-v3a1-up", "EA-v3a1-dec"],
     "as written", "v3 0.62 / 0.85; worst case 0.62 / 0.12; privilege only 0.01 / 0.41; v1 0.09 / -0.03; equal-weight average "
     "0.02 / -0.13; v3 Arm 1 0.69 / 0.89", "NUMBER",
     "Large drops on secondary outcomes from one card; intervals still wide. No ordering claim is made in the draft."),
    ("draft 10.9 (expert agreement before to after); critique item 3",
     "v3's secondary agreement rose after the recode: upper end 0.65 to 0.80, decision 0.85 to 0.89 (Arm 1 0.68 to 0.84, 0.89 to 0.92)",
     ["EA-v3-up", "EA-v3-dec", "EA-v3a1-up", "EA-v3a1-dec"], "0.80, 0.89 (Arm 1 0.84, 0.92)", "0.62, 0.85 (Arm 1 0.69, 0.89)", "YES",
     "With S29 as a gap card, v3's secondary agreement is at its old-input level (0.65, 0.85; Arm 1 0.68, 0.89) or slightly below. "
     "The whole rise comes from S29's label-aware coding."),
    ("draft 10.9", "Worst case lowest end 0.01 to 0.11, exact agreement 0.45 to 0.38; no change claimed",
     ["EA-worst-case-low", "EAx-worst-case"], "0.11; 0.38", "0.05; 0.34", "NUMBER", "'No change claimed' stands."),
    ("draft 10.7", "Gap flag vs experts' 'not enough information' (kappa, Arm 2): v3 0.65, equal-weight average 0.66, v1 0.58, "
     "privilege only 0.44, guide-based -0.06", ["NEI-v3", "NEI-weighted-average", "NEI-v2", "NEI-privilege-only", "NEI-guide-based"],
     "as written", "0.58, 0.59, 0.51, 0.37, -0.06", "NUMBER", "Same order; intervals overlap."),
    ("draft 10.7", "Researcher column (separate): v3 lowest end 0.79", ["EA-researcher-v3"], "0.79 [0.57, 0.95]", "0.79 [0.57, 0.95]", "NO", ""),
    ("draft 10.9 (common protocol)", "v3 single-signal removal 28/114 to 32/112; equal-weight average dimension removal 62/172 to 75/177; "
     "v1 53/172 to 42/177; guide-based 24/106 and 16/167", ["CP-v3-arm2-F1", "CP-weighted-average-arm2-F2", "CP-v2-arm2-F2",
                                                           "CP-nhimg-based-cards-F1-N", "CP-nhimg-based-cards-F4-N-b"],
     "32/112; 75/177; 42/177; 24/106; 16/167", "29/110; 69/177; 36/177; 24/106; 16/167", "NUMBER",
     "Before-to-after direction holds for each (v3 0.246 to 0.264; equal-weight average 0.360 to 0.390; v1 0.308 to 0.203)."),
    ("draft 10.9 (claim 5)", "Removal minus shift (G5, Arm 2): v1 0.07 [-0.06, 0.20]; v3 0.25 [0.13, 0.37]; equal-weight average 0.33 [0.15, 0.51]",
     ["G5-arm2-v2", "G5-arm2-v3", "G5-arm2-weighted average"], "as written", "0.05 [-0.09, 0.18]; 0.24 [0.11, 0.36]; 0.31 [0.12, 0.49]",
     "NO", "Not cited in the deck: the Arm 1 four-model G5 class also moves generic to partial (pattern_classes_before_after.csv)."),
    ("draft 10.9 (Report 5 table before to after)", "v3 point-baseline 47/77 to 48/67, 29/77 to 28/67, 30/134 to 26/116; all-card "
     "missing 84/114 to 93/112", ["R5pt-miss-v3", "R5pt-deg-v3", "R5ptinc-v3", "R5-miss-v3"], "48/67; 28/67; 26/116; 93/112",
     "45/63; 27/63; 25/108; 92/110", "NUMBER", "Point-baseline missing rate 0.61 (old) to 0.71 (sensitivity) against 0.72 (primary)."),
    ("learnings item 5; draft 10.9", "Complete cards 14 to 7 (Arm 1) and 9 to 3 (Arm 2)", ["IN1"], "7 / 3", "6 / 2", "NUMBER",
     "Input fact of the sensitivity file."),
]

out = []
for where, stmt, ids, p, x, ch, note in S:
    for i in ids:
        assert i in HC, i
    out.append([where, stmt, " ".join(ids), p, x, ch, note])
with open(D + "statement_changes.csv", "w", newline="", encoding="utf-8") as f:
    w = csv.writer(f, lineterminator="\n")
    w.writerow(["used_in", "statement_as_written", "headline_ids", "primary_v2", "s29_as_gap", "changes_[opinion]", "note"])
    w.writerows(out)
print("statements: %d; YES %d; NUMBER %d; NO %d" % (len(out), sum(r[5] == "YES" for r in out), sum(r[5] == "NUMBER" for r in out),
                                                     sum(r[5] == "NO" for r in out)))
