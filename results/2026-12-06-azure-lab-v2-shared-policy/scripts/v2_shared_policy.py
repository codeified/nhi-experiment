#!/usr/bin/env python3
"""Apply the shared decision policy to saved v2 (Report 5) lab ranges. No model change.
Level index: 0 LOW(Very low) 1 MONITOR_REMEDIATE(Low) 2 INVESTIGATE(Moderate) 3 HIGH 4 CRITICAL.
Policy: lo==hi -> level decision; else max(lo, INVESTIGATE), gap flag set (RangeDecision.java)."""
import csv, sys, os
root, out = sys.argv[1], sys.argv[2]
L = ["LOW", "MONITOR_REMEDIATE", "INVESTIGATE", "HIGH", "CRITICAL"]
def decide(lo, hi): return (L[lo] if lo == hi else L[max(lo, 2)], lo != hi)
def rd(f): return list(csv.DictReader(open(os.path.join(root, f), encoding="utf-8")))
rows = []
def add(view, r, rng, own):
    lo, hi = (L.index(x) for x in rng.split("-", 1)) if rng.count("-") == 1 else (None, None)
    d, g = decide(lo, hi)
    rows.append([r["card"], r.get("arm", ""), view, L[lo], L[hi], d, str(g).lower(), own, lo, hi])
for f, view in [("v2_report5_predictions_telemetry_plus_declared.csv", "telemetry_plus_declared (primary)"),
                ("v2_report5_predictions_telemetry_only.csv", "telemetry_only (DG9)"),
                ("v2_report5_intent_cards_added_after_export.csv", "intent_cards")]:
    for r in rd(f): add(view, r, r["possible_category_range"], r["final_action"])
for r in rd("v2_report5_replay_level_changes.csv"):
    if r["replay"] == "DG7": continue
    add("replay_" + r["replay"] + " (Arm 2, plus-declared base)", r, r["replay_range"], r["replay_final_action"])
with open(out, "w", newline="", encoding="utf-8") as fh:
    w = csv.writer(fh)
    w.writerow(["identity", "arm", "view", "lowest", "highest", "decision_shared", "gap_flag", "decision_own_reference", "lo_idx", "hi_idx"])
    w.writerows(rows)
