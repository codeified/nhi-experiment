#!/usr/bin/env python3
"""Primary (29 cards) vs S24 single-expert side check (30 cards), six models, Arm 2. EXPLORATORY; not validation.

Pure Python (standard library), written separately from analysis_v4.py by the same agent (a cross-check, not an
independent one). It re-derives the consensus and the per-card model levels from the raw files, computes exact /
lower / higher counts and the point quadratic-weighted kappa, asserts that the point kappas equal the ones written by
analysis_v4.py in both folders, and writes the comparison table with the bootstrap intervals copied from those files.
No participant name is written: Expert A / Expert B (alphabetical order of the reviewer field) and "researcher".
Usage: python3 -I compare_primary_vs_s24_single.py <repo_root>
"""
import csv, os, re, sys, math

ROOT = sys.argv[1]
PRIM = os.path.join(ROOT, "results/2026-11-14-v2-expert-agreement")
SIDE = os.path.join(ROOT, "results/2026-11-15-v2-expert-agreement-s24-single")
FP = os.path.join(ROOT, "results/2026-11-14-v2-baselines/java/output")
CC = os.path.join(ROOT, "results/2026-11-14-v2-coverage-completion/java/output")
INP = os.path.join(ROOT, "results/2026-11-13-expert-agreement-analysis/inputs/nhi_calibration_answers_v5.csv")
PREV_SCRIPT = os.path.join(ROOT, "results/2026-11-13-expert-agreement-analysis/scripts/analysis.py")
OUT = os.path.join(SIDE, "comparison")
os.makedirs(OUT, exist_ok=True)

RISK = {"Very low": 0, "Low": 1, "Moderate": 2, "High": 3, "Very high": 4}
RNAME = {v: k for k, v in RISK.items()}
DEC = {"LOW": 0, "MONITOR_REMEDIATE": 1, "INVESTIGATE": 2, "HIGH": 3, "CRITICAL": 4}
DNAME = {v: k for k, v in DEC.items()}
NHL = {"Note": 0, "Low": 1, "Medium": 2, "High": 3, "Critical": 4}
SC30 = ["S%02d" % i for i in range(1, 31)]


def risk(s):
    s = s.strip()
    if "–" in s:
        a, b = s.split("–"); return RISK[a.strip()], RISK[b.strip()]
    return RISK[s], RISK[s]


def action(a):
    a = a.strip()
    for pre, v in (("No action needed", 0), ("Fix in the normal backlog", 1), ("Investigate", 2), ("Review now", 3),
                   ("Fix now, as top priority", 4), ("Contain now", 4), ("Fix now", 3)):
        if a.startswith(pre): return v
    raise ValueError(a)


rows = list(csv.DictReader(open(INP, encoding="utf-8")))
RESEARCHER = re.search(r'^RESEARCHER = "(.*)"$', open(PREV_SCRIPT, encoding="utf-8").read(), re.M).group(1)
sub = [r for r in rows if r["status"] == "submitted"]
experts = sorted({r["reviewer"] for r in sub if r["reviewer"] != RESEARCHER})
assert len(experts) == 2
PS = {experts[0]: "Expert A", experts[1]: "Expert B"}
rated = {e: {} for e in experts}; skipped = {e: set() for e in experts}; res = {}
for r in sub:
    if r["reviewer"] == RESEARCHER:
        if r["decision"] != "skip": res[r["scenario"]] = (risk(r["risk"]) + (action(r["action"]),), r["decision"])
        continue
    if r["decision"] == "skip": skipped[r["reviewer"]].add(r["scenario"]); continue
    rated[r["reviewer"]][r["scenario"]] = risk(r["risk"]) + (action(r["action"]),)


def consensus(single):
    c = {}
    for s in SC30:
        have = [e for e in experts if s in rated[e]]
        if len(have) == 2:
            c[s] = tuple(math.ceil((rated[experts[0]][s][k] + rated[experts[1]][s][k]) / 2) for k in range(3))
        elif single and len(have) == 1 and any(s in skipped[e] for e in experts if e not in have):
            c[s] = rated[have[0]][s]
    return c


C = {"primary": consensus(False), "side": consensus(True)}
assert len(C["primary"]) == 29 and len(C["side"]) == 30 and set(C["side"]) - set(C["primary"]) == {"S24"}


def rd(d, f):
    return list(csv.DictReader(open(os.path.join(d, f), encoding="utf-8")))


def idx(rs):
    return {(r["scenarioId"] if "scenarioId" in r else r["cardId"]): r for r in rs}


MOD = {}  # display name -> (analysis_v4 row name, {card: (lo, hi, dec)})
v = idx(r for r in rd(FP, "v3_baseline.csv") if r["arm"] == "arm2")
MOD["v3"] = ("v3 Arm 2", {s: (RISK[v[s]["riskLow"]], RISK[v[s]["riskHigh"]], DEC[v[s]["decision"]]) for s in SC30})
g = idx(r for r in rd(FP, "nhimg_baseline.csv") if r["configuration"] == "primary")
MOD["guide-based (code: NHIMG-based; AI first-pass codes)"] = ("NHIMG-based (first-pass AI codes)",
    {s: (NHL[g[s]["levelLow"]], NHL[g[s]["levelHigh"]], DEC[g[s]["decision"]]) for s in SC30})
w = idx(r for r in rd(FP, "weighted_average_baseline.csv") if r["arm"] == "arm2" and r["weights"] == "equal-dimension")
MOD["equal-weight average (code: weighted-average)"] = ("Weighted-average Arm 2",
    {s: (int(w[s]["lowLevel"]), int(w[s]["highLevel"]), DEC[w[s]["decision"]]) for s in SC30})
b1 = idx(r for r in rd(FP, "b1_privilege_only.csv") if r["arm"] == "arm2")
MOD["privilege only (code: B1)"] = ("B1 privilege-only Arm 2", {s: (int(b1[s]["lowLevel"]), int(b1[s]["highLevel"]), DEC[b1[s]["decision"]]) for s in SC30})
b3 = idx(r for r in rd(FP, "b3_worst_case.csv") if r["arm"] == "arm2" and r["variant"] == "B3")
MOD["worst case (code: B3)"] = ("B3 worst-case Arm 2", {s: (int(b3[s]["level"]), int(b3[s]["level"]), DEC[b3[s]["decision"]]) for s in SC30})
v1 = idx(r for r in rd(CC, "v2_baseline.csv") if r["arm"] == "arm2" and r["configuration"] == "v2 crosswalk=X1 policy=SHARED(D-a)")
MOD["v1 weighted scorecard (code: v2 X1/D-a)"] = ("v2 X1/D-a Arm 2 (primary)", {s: (int(v1[s]["lowLevel"]), int(v1[s]["highLevel"]), DEC[v1[s]["decision"]]) for s in SC30})


def qwk(a, b, q=5):
    n = len(a); O = [[0] * q for _ in range(q)]
    for x, y in zip(a, b): O[x][y] += 1
    r = [sum(O[i]) for i in range(q)]; c = [sum(O[i][j] for i in range(q)) for j in range(q)]
    num = sum((i - j) ** 2 * O[i][j] for i in range(q) for j in range(q))
    den = sum((i - j) ** 2 * r[i] * c[j] / n for i in range(q) for j in range(q))
    return float("nan") if den == 0 else 1 - num / den


def written(folder):
    d = {}
    for r in csv.reader(open(os.path.join(folder, "output", "model_vs_expert_consensus.csv"), encoding="utf-8")):
        if r[0] == "model": continue
        d[(r[0], r[2])] = (r[3], r[4])  # n_cards, "qwk [lo to hi]"
    return d


W = {"primary": written(PRIM), "side": written(SIDE)}
OUTC = [("risk lowest level", 0, "risk level lowest end (primary)"), ("risk upper level", 1, "risk level upper end (sensitivity)"),
        ("decision", 2, "decision (secondary)")]
tab = ["model,outcome,n_primary,qwk_primary_[95% CI],n_side,qwk_side_[95% CI],qwk_change,exact_primary,exact_side,"
       "lower_primary,lower_side,higher_primary,higher_side"]
bad = 0
for disp, (rowname, m) in MOD.items():
    for on, k, wname in OUTC:
        cells = {}
        for run in ("primary", "side"):
            cs = [s for s in SC30 if s in C[run]]
            a = [m[s][k] for s in cs]; b = [C[run][s][k] for s in cs]
            q = qwk(a, b)
            n_w, q_w = W[run][(rowname, wname)]
            pt_w = float(q_w.split(" ")[0]) if q_w != "n/a" else float("nan")
            ok = int(n_w) == len(cs) and ((math.isnan(q) and math.isnan(pt_w)) or abs(round(q, 2) - pt_w) < 1e-9)
            bad += not ok
            cells[run] = (len(cs), q_w, q, sum(x == y for x, y in zip(a, b)), sum(x < y for x, y in zip(a, b)), sum(x > y for x, y in zip(a, b)))
        p, s_ = cells["primary"], cells["side"]
        tab.append('%s,%s,%d,"%s",%d,"%s",%+.3f,%d,%d,%d,%d,%d,%d' % (disp, on, p[0], p[1], s_[0], s_[1], s_[2] - p[2],
                                                                    p[3], s_[3], p[4], s_[4], p[5], s_[5]))
open(os.path.join(OUT, "primary_vs_s24_single.csv"), "w").write("\n".join(tab) + "\n")

lv = ["model,S24_risk_lowest,S24_risk_upper,S24_decision,vs_single_expert_risk_lowest,vs_single_expert_risk_upper,vs_single_expert_decision"]
c24 = C["side"]["S24"]
cmpw = lambda x, y: "same" if x == y else ("model lower" if x < y else "model higher")
for disp, (rowname, m) in MOD.items():
    lo, hi, dc = m["S24"]
    lv.append("%s,%s,%s,%s,%s,%s,%s" % (disp, RNAME[lo], RNAME[hi], DNAME[dc], cmpw(lo, c24[0]), cmpw(hi, c24[1]), cmpw(dc, c24[2])))
single = [PS[e] for e in experts if "S24" in rated[e]]; skp = [PS[e] for e in experts if "S24" in skipped[e]]
lv.append("%s (single qualifying expert; the reference on S24 in this run),%s,%s,%s,,," % (single[0], RNAME[c24[0]], RNAME[c24[1]], DNAME[c24[2]]))
rr = res["S24"]
lv.append("researcher (context only; not part of the reference),%s,%s,%s,,," % (RNAME[rr[0][0]], RNAME[rr[0][1]], DNAME[rr[0][2]]))
open(os.path.join(OUT, "s24_levels.csv"), "w").write("\n".join(lv) + "\n")
print("S24: rated by %s, skipped by %s" % (single, skp))
print("point-kappa and n checks against analysis_v4 outputs: %d mismatches" % bad)
assert bad == 0
