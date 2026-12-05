"""Cards and inputs the unknown-rule swap actually touched, for every swap run (counts only; no level, decision or
distribution is printed, so the output can be read without unblinding model outputs card by card).

Runs (each compared with the switch-off run of the same code, which is byte-identical to the recorded runs):
  run1 = results/2026-11-13-unknown-rule-swap/run1-v3-unknown-rule-nhimg      (v3 floor MEDIUM; NHIMG primary)
  run2 = results/2026-11-13-unknown-rule-swap/run2-nhimg-unknown-rule-v3      (v3 default; NHIMG primary, U low 0 = N-S2)
  run3 = results/2026-11-13-unknown-rule-swap-ns3-pairing/run3-v3-swap-vs-nhimg-NS3 (v3 floor MEDIUM; NHIMG N-S3)
Switch-off references: v3 baseline = results/2026-11-11-contract-reissue-s29/java/output/v3_baseline.csv (it carries the
likelihood/impact columns); everything else = results/2026-11-11-three-model-first-pass/java/output (NHIMG: rows
"primary").

Definitions
  Inputs eligible (input facts, from the input files):
    v3: likelihood-side cells (13 signals) with provenance M or R (rulings A1, scope: A, S, S0, NA never count).
    NHIMG: likelihood factors (exposure, age, ownership, usage) coded U (p codes are not U and are unchanged by both
      run 2 and N-S3). The same cells are touched in run 2 (U low 3 -> 0) and in run 3 (U low 3 -> 0, plus the
      likelihood-level floor of N-S3, which needs at least one U).
  Baseline (S01-S30), cards whose output the swap actually changed, at four depths:
    computation  = v3: unknownFloorApplied true; NHIMG: likelihoodMeanLow or a likelihood band differs.
    any output   = v3: any of likelihood/impact low/high, risk low/high, decision, gap, r11Applied, actionText differs
                   (driver excluded: it gains the reporting suffix by design); NHIMG: any column except the label.
    risk/dec/gap = risk (or level) low or high, decision or evidence gap differs.
    decision     = decision differs.
  Perturbation protocol: a row (model, arm, family, unit, scenario, cell, direction) counts as touched when any of
    baseLow, baseHigh, baseDecision, baseGap, pertLow, pertHigh, pertDecision, pertGap differs from the switch-off row;
    "decisionChanged flag differs" counts rows whose decision-change outcome itself differs. Cards = distinct
    scenarios among touched rows. Fleet runs: decisionsChanged, kendallTauB or top10Overlap differs.
  Patterns: families used by each pre-declared pattern of analysis plan 11.4 (G1-G6). No pattern has been
    classified yet (no bootstrap code exists; the minimum effect size e is deferred), so the classification column
    reads "not classified".

Usage: python3 -I count_touched.py <repo_root>
"""
import csv, json, os, sys
from collections import defaultdict

ROOT = sys.argv[1]
P = lambda *a: os.path.join(ROOT, *a)
FP = P("results", "2026-11-11-three-model-first-pass", "java", "output")
V3OFF = P("results", "2026-11-11-contract-reissue-s29", "java", "output", "v3_baseline.csv")
RUNS = {
    "run1 v3-unknown-rule-nhimg": (P("results", "2026-11-13-unknown-rule-swap", "run1-v3-unknown-rule-nhimg", "java", "output"), True, "primary"),
    "run2 nhimg-unknown-rule-v3": (P("results", "2026-11-13-unknown-rule-swap", "run2-nhimg-unknown-rule-v3", "java", "output"), False, "primary unknownRule=v3"),
    "run3 v3-swap-vs-nhimg-NS3": (P("results", "2026-11-13-unknown-rule-swap-ns3-pairing", "run3-v3-swap-vs-nhimg-NS3", "java", "output"), True, "N-S3"),
}
LIKELIHOOD_SIDE = ["D1.1", "D1.2", "D1.3", "D2.1", "D2.2", "D2.3", "D4.3", "D3.1", "D3.2", "D3.3", "D5.1", "D5.2", "D5.3"]
FACTORS = ["exposure", "age", "ownership", "usage"]
PATTERNS = [  # (id, v3 and weighted-average families, NHIMG families, note)
    ("G1", ["F2"], ["F2-N", "F2-N-all"], "F2-N-all is the 'all' sensitivity"),
    ("G2", ["F2", "F1"], ["F2-N", "F1-N"], "F1/F1-N are detail"),
    ("G3", ["F3-dim", "F3a", "F3b"], ["F3-dim-N", "F3-N-a", "F3-N-b"], "single-cell and all-at-once rows descriptive"),
    ("G4", ["F2-fleet"], ["F2-fleet-N"], "fleet statistics counted separately"),
    ("G5", ["F2", "F4-dim"], ["F2-N", "F4-dim-N"], ""),
    ("G6", ["F4-dim"], ["F4-dim-N"], ""),
]


def rows(path):
    with open(path, newline="") as f:
        return list(csv.DictReader(f))


out = []
pr = out.append
csv_rows = [["run", "level", "model", "arm", "item", "tests_or_cards", "touched_rows_or_inputs", "touched_cards",
             "decisionChanged_flag_differs", "classification"]]

# ---------------------------------------------------------------- input facts
sig = json.load(open(P("docs", "nhi-v3-reference", "data", "scenarios_v3_signals.json")))["scenarios"]
v3_inputs = {}
for arm in ("arm2", "arm1"):
    cells = [(sid, k) for sid in sig for k in LIKELIHOOD_SIDE if sig[sid][arm][k]["prov"] in ("M", "R")]
    v3_inputs[arm] = (len(cells), len({s for s, _ in cells}), sum(sig[s][arm][k]["prov"] == "M" for s, k in cells),
                      sum(sig[s][arm][k]["prov"] == "R" for s, k in cells))
nh = json.load(open(P("src", "main", "resources", "threemodel", "nhimg_card_codes_first_pass.json")))["cards"]
nh_u = {f: sum(c[f]["code"] == "U" for c in nh.values()) for f in FACTORS}
nh_cells = sum(nh_u.values())
nh_cards = sum(any(c[f]["code"] == "U" for f in FACTORS) for c in nh.values())

pr("INPUTS ELIGIBLE FOR THE SWAP RULE (input facts; counts only)")
for arm in ("arm2", "arm1"):
    n, c, m, r = v3_inputs[arm]
    pr(f"  v3 {arm}: likelihood-side M/R cells {n} (M {m}, R {r}) of {13 * len(sig)}; cards with at least one: {c} of {len(sig)}")
pr(f"  NHIMG-based (first-pass codes): U likelihood-factor codes {nh_cells} of {4 * len(nh)} "
   f"({', '.join(f'{f} {nh_u[f]}' for f in FACTORS)}); cards with at least one: {nh_cards} of {len(nh)}")
pr("  weighted-average, B1, B3: not touched by any swap run (ruling A3)")
pr("")

# ---------------------------------------------------------------- baseline outputs
v3off = {(r["arm"], r["scenarioId"]): r for r in rows(V3OFF)}
nhoff = {r["cardId"]: r for r in rows(os.path.join(FP, "nhimg_baseline.csv")) if r["configuration"] == "primary"}
V3F = ["likelihoodLow", "likelihoodHigh", "impactLow", "impactHigh", "riskLow", "riskHigh", "decision", "evidenceGap", "r11Applied", "actionText"]
V3R = ["riskLow", "riskHigh", "decision", "evidenceGap"]
NHR = ["levelLow", "levelHigh", "decision", "evidenceGap"]
pr("BASELINE S01-S30: CARDS WHOSE OUTPUT THE SWAP ACTUALLY CHANGED (vs switch-off)")
for run, (d, v3swap, nhlabel) in RUNS.items():
    pr(f"  {run}:")
    for arm in ("arm2", "arm1"):
        if v3swap:
            rs = [r for r in rows(os.path.join(d, "v3_baseline.csv")) if r["arm"] == arm]
            o = lambda r: v3off[(arm, r["scenarioId"])]
            comp = sum(r["unknownFloorApplied"] == "true" for r in rs)
            anyc = sum(any(r[f] != o(r)[f] for f in V3F) for r in rs)
            rdg = sum(any(r[f] != o(r)[f] for f in V3R) for r in rs)
            dec = sum(r["decision"] != o(r)["decision"] for r in rs)
            act = sum(r["actionText"] != o(r)["actionText"] and not any(r[f] != o(r)[f] for f in V3R) for r in rs)
            n, c, _, _ = v3_inputs[arm]
            pr(f"    v3 {arm}: inputs eligible {n} cells on {c} cards; computation changed (floor applied) {comp}; "
               f"any output {anyc} (action-text-only {act}); risk/decision/gap {rdg}; decision {dec}")
            csv_rows.append([run, "baseline", "v3", arm, "cards", len(rs), n, comp, dec, ""])
        else:
            same = open(os.path.join(d, "v3_baseline.csv"), "rb").read() == open(os.path.join(FP, "v3_baseline.csv"), "rb").read()
            pr(f"    v3 {arm}: not swapped in this run (v3_baseline.csv byte-identical to switch-off: {same}); touched 0")
            csv_rows.append([run, "baseline", "v3", arm, "cards", 30, 0, 0, 0, ""])
    nrs = rows(os.path.join(d, "nhimg_baseline.csv"))
    labels = {r["configuration"] for r in nrs}
    if labels == {"primary"}:
        same = all({k: v for k, v in r.items() if k != "configuration"} == {k: v for k, v in nhoff[r["cardId"]].items() if k != "configuration"} for r in nrs)
        pr(f"    NHIMG-based: not swapped in this run (rows equal the primary switch-off rows: {same}); touched 0")
        csv_rows.append([run, "baseline", "nhimg-based", "cards", "cards", 30, 0, 0, 0, ""])
    else:
        assert labels == {nhlabel}, labels
        o = lambda r: nhoff[r["cardId"]]
        comp = sum(any(r[f] != o(r)[f] for f in ("likelihoodMeanLow", "likelihoodBandLow", "likelihoodBandHigh")) for r in nrs)
        anyc = sum(any(r[k] != o(r)[k] for k in r if k != "configuration") for r in nrs)
        rdg = sum(any(r[f] != o(r)[f] for f in NHR) for r in nrs)
        dec = sum(r["decision"] != o(r)["decision"] for r in nrs)
        hi = sum(r["likelihoodBandHigh"] != o(r)["likelihoodBandHigh"] for r in nrs)
        pr(f"    NHIMG-based ({nhlabel}): inputs eligible {nh_cells} U factor codes on {nh_cards} cards; computation changed "
           f"(low mean or a likelihood band) {comp} (high band changed {hi}); any output {anyc}; level/decision/gap {rdg}; decision {dec}")
        csv_rows.append([run, "baseline", "nhimg-based", "cards", "cards", 30, nh_cells, comp, dec, ""])
    for fn in ("weighted_average_baseline.csv", "b1_privilege_only.csv", "b3_worst_case.csv"):
        same = open(os.path.join(d, fn), "rb").read() == open(os.path.join(FP, fn), "rb").read()
        assert same, (run, fn)
    pr("    weighted-average, B1, B3: byte-identical to switch-off (touched 0)")
pr("")

# ---------------------------------------------------------------- perturbation rows
KEY = ["model", "arm", "family", "unit", "scenarioId", "cell", "direction"]
OUTC = ["baseLow", "baseHigh", "baseDecision", "baseGap", "pertLow", "pertHigh", "pertDecision", "pertGap"]
off = {tuple(r[k] for k in KEY): r for r in rows(os.path.join(FP, "perturbation_runs.csv"))}
offfleet = {tuple(r[k] for k in ("model", "arm", "family", "unit")): r for r in rows(os.path.join(FP, "perturbation_fleet.csv"))}
pr("PERTURBATION PROTOCOL: ROWS AND CARDS THE SWAP TOUCHED, BY PATTERN (vs switch-off; counts only)")
pr("  Format per model/arm: touched rows / tests; touched cards; rows whose decisionChanged outcome differs. Classification: not classified")
for run, (d, v3swap, nhlabel) in RUNS.items():
    pr(f"  {run}:")
    cur = {tuple(r[k] for k in KEY): r for r in rows(os.path.join(d, "perturbation_runs.csv"))}
    assert cur.keys() == off.keys(), run
    stat = defaultdict(lambda: [0, 0, set(), 0])   # tests, touched, cards, decisionChanged differs
    for k, r in cur.items():
        o = off[k]
        s = stat[(r["model"], r["arm"], r["family"])]
        s[0] += 1
        if any(r[f] != o[f] for f in OUTC):
            s[1] += 1; s[2].add(r["scenarioId"])
        if r["decisionChanged"] != o["decisionChanged"]: s[3] += 1
    for pid, sigfam, nhfam, note in PATTERNS:
        parts = []
        for model, arms, fams in (("v3", ("arm2", "arm1"), sigfam), ("weighted-average", ("arm2", "arm1"), sigfam), ("nhimg-based", ("cards",), nhfam)):
            for arm in arms:
                t = sum(stat[(model, arm, f)][0] for f in fams)
                x = sum(stat[(model, arm, f)][1] for f in fams)
                cards = set().union(*[stat[(model, arm, f)][2] for f in fams])
                dc = sum(stat[(model, arm, f)][3] for f in fams)
                parts.append(f"{model} {arm} {x}/{t}; {len(cards)} cards; {dc}")
                csv_rows.append([run, "perturbation " + pid, model, arm, "+".join(fams), t, x, len(cards), dc, "not classified"])
        pr(f"    {pid} ({'/'.join(sigfam)} | {'/'.join(nhfam)}{'; ' + note if note else ''}): " + " | ".join(parts) + " | classification: not classified")
    curfleet = {tuple(r[k] for k in ("model", "arm", "family", "unit")): r for r in rows(os.path.join(d, "perturbation_fleet.csv"))}
    assert curfleet.keys() == offfleet.keys()
    fl = defaultdict(lambda: [0, 0])
    for k, r in curfleet.items():
        fl[(k[0], k[1])][0] += 1
        if any(r[f] != offfleet[k][f] for f in ("scenarios", "decisionsChanged", "kendallTauB", "top10Overlap")): fl[(k[0], k[1])][1] += 1
    pr("    G4 fleet runs differing / fleet runs: " + "; ".join(f"{m} {a} {v[1]}/{v[0]}" for (m, a), v in sorted(fl.items())))
    for (m, a), v in sorted(fl.items()):
        csv_rows.append([run, "fleet G4", m, a, "fleet runs", v[0], v[1], "", "", "not classified"])
    tot = {m: [0, 0, 0, set()] for m in ("v3", "weighted-average", "nhimg-based")}
    for (m, a, f), s in stat.items():
        tot[m][0] += s[0]; tot[m][1] += s[1]; tot[m][2] += s[3]; tot[m][3] |= {(a, c) for c in s[2]}
    pr("    all families (incl. F4a/F4b and other detail families outside G1-G6): " + "; ".join(
        f"{m} {v[1]}/{v[0]} rows touched, {len(v[3])} arm-cards, decisionChanged differs on {v[2]}" for m, v in tot.items()))
    for m, v in tot.items():
        csv_rows.append([run, "perturbation all families", m, "all arms", "all", v[0], v[1], len(v[3]), v[2], "not classified"])
pr("")
pr("No pattern of analysis plan 11.4 has been classified for any run (primary or swap): the bootstrap is not built and")
pr("the minimum effect size e is deferred. The counts above are the denominators to place beside each classification.")

print("\n".join(out))
with open(os.path.join(ROOT, "results", "2026-11-13-unknown-rule-swap-ns3-pairing", "touched_counts.csv"), "w", newline="") as f:
    csv.writer(f).writerows(csv_rows)
