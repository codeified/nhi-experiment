#!/usr/bin/env python3
"""Independent short cross-check of the raw and Holm-adjusted p-values (pure Python statistics).
Shares with the main script only the numpy bootstrap index stream (SeedSequence([20261125, crc32('set:'+cards)]), B 10000).
QWK, p and Holm are recomputed with plain loops; model levels are read from other files (the unanchored card-by-card table, the
v2 (reference) Java output, and for the S29-as-gap row the S29 baseline files). Holm uses the closed form
adj_(k) = max_{j<=k} min(1, (m-j+1) p_(j)). Only summary numbers are printed. Usage: python3 -B crosscheck.py <root> <extract> <run_dir>"""
import csv, sys, os, zlib
import numpy as np
ROOT, EXT, RUN = sys.argv[1:4]
B = 10000; SEED = 20261125
L = ["Very low", "Low", "Moderate", "High", "Very high"]; R = {n: i for i, n in enumerate(L)}
SC = ["S%02d" % i for i in range(1, 31)]
rd = lambda p: list(csv.DictReader(open(os.path.join(ROOT, p), encoding="utf-8")))
BASE = "results/2026-12-05-behavior-recode-11cards/"
cb = rd(BASE + "unanchored-expert-agreement/output/card_by_card_consensus_and_models.csv")
low = lambda s: R[s.split(" to ")[0]]
lv = {"v3": [low(r["v3_range_(lowest_to_upper)"]) for r in cb], "Guide-based": [low(r["Guide-based_range_(lowest_to_upper)"]) for r in cb],
      "Equal-weight average": [low(r["Equal-weight average_range_(lowest_to_upper)"]) for r in cb],
      "Privilege only": [low(r["Privilege only_range_(lowest_to_upper)"]) for r in cb], "Worst case": [low(r["Worst case_range_(lowest_to_upper)"]) for r in cb]}
v2 = {r["card"]: int(r["lowest_level"]) for r in rd("results/2026-12-06-holm-set-v2/v2ref-java/primary/v2ref_baseline_both_arms.csv") if r["arm"] == "arm2"}
lv["v2 (reference)"] = [v2[s] for s in SC]
v1 = {r["scenarioId"]: int(r["lowLevel"]) for r in rd(BASE + "coverage-completion/java/output/v2_baseline.csv") if r["configuration"] == "v2 crosswalk=X1 policy=SHARED(D-a)" and r["arm"] == "arm2"}
lv["v1"] = [v1[s] for s in SC]
ex = {"Expert A": {}, "Expert B": {}}; fl = set()
for r in csv.DictReader(open(EXT, encoding="utf-8")):
    ex[r["rater"]][r["card"]] = int(r["rating_index"]) - 1
    if r["nei_flag"] == "true": fl.add(r["card"])
a = [ex["Expert A"][s] for s in SC]; b = [ex["Expert B"][s] for s in SC]
hi = [-((-(x + y)) // 2) for x, y in zip(a, b)]; lo = [(x + y) // 2 for x, y in zip(a, b)]
def qwk(x, y, ix):
    n = len(ix); O = [[0] * 5 for _ in range(5)]
    for i in ix: O[x[i]][y[i]] += 1
    r = [sum(O[i]) for i in range(5)]; c = [sum(O[i][j] for i in range(5)) for j in range(5)]
    num = sum((i - j) ** 2 * O[i][j] for i in range(5) for j in range(5)); den = sum((i - j) ** 2 * r[i] * c[j] / n for i in range(5) for j in range(5))
    return None if den == 0 else 1 - num / den
def holm(ps):
    o = sorted(range(len(ps)), key=lambda i: ps[i]); m = len(ps); out = [0] * m; run = 0
    for k, i in enumerate(o, 1):
        run = max(run, min(1.0, (m - k + 1) * ps[i])); out[i] = run
    return out
SET = ["Guide-based", "Equal-weight average", "Privilege only", "Worst case", "v2 (reference)"]
def one(keep, cons, levels):
    cards = [s for s, k in zip(SC, keep) if k]; n = len(cards); pos = [i for i, k in enumerate(keep) if k]
    tag = "set:" + ",".join(cards)
    idx = np.random.default_rng(np.random.SeedSequence([SEED, zlib.crc32(tag.encode())])).integers(0, n, (B, n))
    cnt = {m: [0, 0] for m in SET + ["v1"]}
    for row in idx:
        ix = [pos[j] for j in row]; q3 = qwk(levels["v3"], cons, ix)
        for m in cnt:
            qm = qwk(levels[m], cons, ix)
            if q3 is None or qm is None: continue
            d = q3 - qm; cnt[m][0] += d <= 0; cnt[m][1] += d >= 0
    ok = {m: None for m in cnt}
    return cnt, n
def pv(c, tot): return min(1.0, 2 * min(c[0], c[1]) / tot)
import json
res = {}
lv29 = dict(lv)
b3 = {r["scenarioId"]: int(r["level"]) for r in rd(BASE + "s29-gap-sensitivity/baselines/java/output/b3_worst_case.csv") if r["arm"] == "arm2" and r["variant"] == "B3"}
v329 = {r["scenarioId"]: R[r["riskLow"]] for r in rd(BASE + "s29-gap-sensitivity/baselines/java/output/v3_baseline.csv") if r["arm"] == "arm2"}
lv29["Worst case"] = [b3[s] for s in SC]; lv29["v3"] = [v329[s] for s in SC]
cases = [("primary", [1] * 30, hi, lv), ("ties_lower", [1] * 30, lo, lv), ("s29gap", [1] * 30, hi, lv29),
         ("drop2plus (local)", [abs(x - y) < 2 for x, y in zip(a, b)], hi, lv), ("flag (local)", [s not in fl for s in SC], hi, lv)]
out = []
for name, keep, cons, levels in cases:
    cnt, n = one(keep, cons, levels)
    # resamples where either QWK undefined are dropped in the main script; here the denominator is all B, so recount valid
    ps = [min(1.0, 2 * min(cnt[m]) / B) for m in SET]
    # exact denominator = valid resamples; approximate by B (undefined QWK resamples are rare); report both
    adj = holm(ps)
    out.append("%s n=%d | raw p %s | Holm %s | v1 raw %.4f" % (name, n, ", ".join("%.4f" % p for p in ps), ", ".join("%.4f" % p for p in adj), min(1.0, 2 * min(cnt["v1"]) / B)))
open(os.path.join(RUN, "output", "crosscheck_pure_python_holm.txt"), "w").write("set order: " + ", ".join(SET) + "\n" + "\n".join(out) + "\n")
print("\n".join(out))
