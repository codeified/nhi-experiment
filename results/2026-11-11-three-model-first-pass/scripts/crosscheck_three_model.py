"""Cross-check of the Java three-model outputs (verification, not validation).

Re-implements, from baselines.md, nhimg-model.md rev. 2, nhimg-card-scores.md 2.1 and analysis plan
11.2/11.2a, the baselines B1/B2/B3, the NHIMG-based model and the perturbation families, and compares
every row with the Java CSVs. v3 itself is the reference-pack Python (bounds/decide), unchanged.
Same author as the Java code, so this is a second implementation, not an independent one.

Usage: python3 crosscheck_three_model.py <repo_root> <java_output_dir>
"""
import csv, json, math, os, sys
from fractions import Fraction

ROOT, OUT = sys.argv[1], sys.argv[2]
sys.path.insert(0, os.path.join(ROOT, "docs", "nhi-v3-reference", "reference"))
import nhi_v3_reference as ref  # noqa: E402

SIG = json.load(open(os.path.join(ROOT, "docs/nhi-v3-reference/data/scenarios_v3_signals.json")))["scenarios"]
NH = json.load(open(os.path.join(ROOT, "src/main/resources/threemodel/nhimg_card_codes_first_pass.json")))["cards"]
SIGNALS = ["D1.1", "D1.2", "D1.3", "D2.1", "D2.2", "D2.3", "D3.1", "D3.2", "D3.3", "D4.1", "D4.2", "D4.3",
           "D5.1", "D5.2", "D5.3", "D6.1", "D6.2"]
DIMS = ["D1", "D2", "D3", "D4", "D5", "D6"]
DEC = ["LOW", "MONITOR_REMEDIATE", "INVESTIGATE", "HIGH", "CRITICAL"]
problems = []


def decide(lo, hi):
    return (DEC[lo], False) if lo == hi else (DEC[max(lo, 2)], True)


def lohi(cell):
    p, v = cell["prov"], cell["value"]
    if p == "NA": return None
    if p == "M": return (0, 100)
    if p == "R": return tuple(v)
    return (v, v)


# ---------------------------------------------------------------- v3 (reference) / B1 / B2 / B3
def v3(vec):
    lo, hi = ref.bounds(vec)
    d, gap = ref.decide(lo, hi)
    return lo[0], hi[0], d, gap, (hi[0], lo[0])


def b1(vec):
    lo = hi = 0
    for k in ("D4.1", "D4.2", "D4.3"):
        r = lohi(vec[k])
        if r: lo, hi = max(lo, r[0]), max(hi, r[1])
    return lo // 25, hi // 25


def b2_total(vec, side, weights="equal"):
    vals = {k: lohi(c)[side] for k, c in vec.items() if lohi(c) is not None}
    if weights == "signal":
        return Fraction(sum(vals.values()), len(vals))
    dims = {}
    for k, v in vals.items(): dims.setdefault(k[:2], []).append(v)
    means = {d: Fraction(sum(v), len(v)) for d, v in dims.items()}
    if weights == "equal":
        return sum(means.values()) / len(means)
    lik = [means[d] for d in means if d in ("D1", "D2", "D3", "D5")]
    imp = [means[d] for d in means if d in ("D4", "D6")]
    return (sum(lik) / len(lik) + sum(imp) / len(imp)) / 2


def b2_level(t):
    return min(4, math.floor(t / 25 + Fraction(1, 2)))


def b2(vec, weights="equal"):
    tl, th = b2_total(vec, 0, weights), b2_total(vec, 1, weights)
    lo, hi = b2_level(tl), b2_level(th)
    d, gap = decide(lo, hi)
    return lo, hi, d, gap, (hi, lo, float(th), float(tl))


def b3(vec, variant):
    lo_t, _ = ref.bounds(vec)
    hi = {}
    for k, c in vec.items():
        r = lohi(c)
        if r is None: continue
        hi[k] = 100 if (variant == "B3-A" and c["prov"] == "A") else r[1]
    if all(vec[k]["prov"] in ("A", "NA") for k in ref.CAPABILITY) and lo_t[1] >= 2:
        hi["D4.1"] = 100
    return ref.evaluate(hi)[0]


# ---------------------------------------------------------------- NHIMG
PART_RANGE = {"W": (0, 9), "R": (1, 7), "C": (1, 9), "S": (1, 7)}
LINK = {"mech": "D1", "share": "D1", "store": "D5", "reach": "D5", "net": "D5", "trust": "D5", "valid": "D1",
        "owner": "D2", "use": "D2", "unused": "D4", "anom": "D3", "human": "D1"}
FACTORS = ["exposure", "age", "ownership", "usage"]
LOWPT = {"exposure": 1, "age": 1, "ownership": 1, "usage": 2}
MAT = [[0, 1, 2], [1, 2, 3], [2, 3, 4]]


def fval(code, high, ulow):
    # code: ("K", s) | ("P", s) | ("U",) | ("G", lo, hi)
    t = code[0]
    if t == "K": return code[1]
    if t == "P": return 9 if high else code[1]
    if t == "U": return 9 if high else ulow
    return code[2] if high else code[1]


def pval(code, part, high):
    t = code[0]
    if t == "K": return code[1]
    if t == "G": return code[2] if high else code[1]
    if t in ("U", "NC"): return PART_RANGE[part][1] if high else PART_RANGE[part][0]


def vg(c):
    return 7 if c >= 6 else c


def impact(ctrl, parts, high, guide=False):
    ctl = ctrl == "yes" or (ctrl == "U" and high)
    w, r, c, s = (pval(parts[p], p, high) for p in "WRCS")
    if guide: c = vg(c)
    return max(min(9, c) if ctl else 0, min(w, c), min(r, s))


def band(x): return 0 if x < 3 else 1 if x < 6 else 2


def lband(total): return 0 if total < 12 else 1 if total < 24 else 2


def nh_assess(card, cfg):
    ulow = cfg.get("ulow", 3)
    anyu = any(card["f"][f][0] == "U" for f in FACTORS)
    leak = card["leak"] == "ext" or (cfg.get("broad") and card["leak"] == "int")
    out = []
    for high in (False, True):
        imp = impact(card["ctrl"], card["parts"], high, cfg.get("vg"))
        tot = 0
        for f in FACTORS:
            v = fval(card["f"][f], high, ulow)
            if f == "usage" and card["human"]: v = max(v, 7)
            tot += v
        lb = lband(tot)
        if cfg.get("lfloor") and anyu: lb = max(lb, 1)
        lvl = MAT[band(imp)][lb]
        if cfg.get("ovr", True):
            if leak or card["comp"]: lvl = 4
            if card["dorm"]: lvl = max(lvl, 3)
        out.append((lvl, imp, tot))
    lo, hi = out[0][0], out[1][0]
    d, gap = decide(lo, hi)
    return lo, hi, d, gap, (hi, lo, out[1][2] / 4, out[1][1]), out


def parse_f(code):
    if code == "U": return ("U",)
    if code.endswith("p"): return ("P", int(code[:-1]))
    return ("K", int(code))


def parse_p(code):
    if code in ("U", "NC"): return (code,)
    return ("K", int(code))


CARDS = {}
for cid, c in NH.items():
    CARDS[cid] = {"ctrl": c["impact"]["ctrl"], "parts": {p: parse_p(c["impact"][p]) for p in "WRCS"},
                  "f": {f: parse_f(c[f]["code"]) for f in FACTORS}, "fp": {f: c[f]["parts"] for f in FACTORS},
                  "leak": c["flags"]["LEAK"], "comp": c["flags"]["COMP"] == "yes", "dorm": c["flags"]["DORM_ADM"] == "yes",
                  "human": c["flags"]["HUMAN"] == "yes"}


def cp(card, **kw):
    n = {"ctrl": card["ctrl"], "parts": dict(card["parts"]), "f": dict(card["f"]), "fp": dict(card["fp"]),
         "leak": card["leak"], "comp": card["comp"], "dorm": card["dorm"], "human": card["human"]}
    n.update(kw)
    return n


# ---------------------------------------------------------------- read Java CSVs
def rows(name):
    with open(os.path.join(OUT, name), newline="") as f:
        return list(csv.DictReader(f))


def check(label, java, py):
    if str(java) != str(py):
        problems.append(f"{label}: java={java} python={py}")


# baselines
for r in rows("weighted_average_baseline.csv"):
    vec = SIG[r["scenarioId"]][r["arm"]]
    w = {"equal-dimension": "equal", "variant-a-likelihood50-impact50": "group", "variant-b-per-signal": "signal"}[r["weights"]]
    lo, hi, d, gap, _ = b2(vec, w)
    check("B2 " + str(list(r.values())[:3]), (r["lowLevel"], r["highLevel"], r["decision"], r["evidenceGap"]),
          (str(lo), str(hi), d, str(gap).lower()))
    check("B2 T " + r["scenarioId"], r["TLow"] + "|" + r["THigh"],
          f"{b2_total(vec, 0, w)}|{b2_total(vec, 1, w)}".replace("Fraction", ""))
for r in rows("b1_privilege_only.csv"):
    lo, hi = b1(SIG[r["scenarioId"]][r["arm"]])
    d, gap = decide(lo, hi)
    check("B1 " + r["scenarioId"] + r["arm"], (r["lowLevel"], r["highLevel"], r["decision"]), (str(lo), str(hi), d))
for r in rows("b3_worst_case.csv"):
    lvl = b3(SIG[r["scenarioId"]][r["arm"]], r["variant"])
    check("B3 " + r["scenarioId"] + r["arm"] + r["variant"], (r["level"], r["decision"]), (str(lvl), DEC[lvl]))
for r in rows("v3_baseline.csv"):
    lo, hi, d, gap, _ = v3(SIG[r["scenarioId"]][r["arm"]])
    check("v3 " + r["scenarioId"] + r["arm"], (r["riskLow"], r["riskHigh"], r["decision"]), (ref.LEVELS[lo], ref.LEVELS[hi], d))
CFG = {"primary": {}, "N-S2": {"ulow": 0}, "N-S3": {"ulow": 0, "lfloor": True}, "N-S4": {"ovr": False},
       "N-S6": {"broad": True}, "V-G": {"vg": True}}
LL = ["Note", "Low", "Medium", "High", "Critical"]
for r in rows("nhimg_baseline.csv"):
    lo, hi, d, gap, key, vecs = nh_assess(CARDS[r["cardId"]], CFG[r["configuration"]])
    check("NH " + r["configuration"] + r["cardId"],
          (r["levelLow"], r["levelHigh"], r["decision"], r["impactLow"], r["impactHigh"]),
          (LL[lo], LL[hi], d, str(vecs[0][1]), str(vecs[1][1])))

# ---------------------------------------------------------------- perturbations
PY = {}


def put(model, arm, fam, unit, sid, cell, dirn, res):
    PY[(model, arm, fam, unit, sid, cell, dirn)] = (str(res[0]), str(res[1]), res[2], str(res[3]).lower())


def signal_families(model, arm, f):
    for sid in sorted(SIG):
        v = SIG[sid][arm]
        def w(**cells):
            n = dict(v)
            for k, c in cells.items(): n[k.replace("_", ".")] = c
            return n
        M = {"prov": "M", "value": 0}
        for k in SIGNALS:
            c = v[k]
            if c["prov"] in ("S", "S0"):
                val = c["value"]
                put(model, arm, "F1", k[:2], sid, k, "", f({**v, k: M}))
                put(model, arm, "F4a", k[:2], sid, k, "", f({**v, k: {"prov": "R", "value": [max(0, val - 25), min(100, val + 25)]}}))
                for d in (25, -25):
                    if 0 <= val + d <= 100:
                        put(model, arm, "F4b", k[:2], sid, k, ("+%d" % d) if d > 0 else str(d), f({**v, k: {"prov": "S", "value": val + d}}))
            if c["prov"] == "A":
                put(model, arm, "F3a", k[:2], sid, k, "", f({**v, k: M}))
        A = [k for k in SIGNALS if v[k]["prov"] == "A"]
        if A: put(model, arm, "F3b", "all", sid, " ".join(A), "", f({**v, **{k: M for k in A}}))
        for dim in DIMS:
            app = [k for k in SIGNALS if k[:2] == dim and v[k]["prov"] != "NA"]
            put(model, arm, "F2", dim, sid, " ".join(app), "", f({**v, **{k: M for k in app}}))
            put(model, arm, "F2-fleet", dim, sid, "", "", f({**v, **{k: M for k in app}}))
            Ad = [k for k in A if k[:2] == dim]
            if Ad: put(model, arm, "F3-dim", dim, sid, " ".join(Ad), "", f({**v, **{k: M for k in Ad}}))
            for d in (25, -25):
                mv = {k: {"prov": "S", "value": v[k]["value"] + d} for k in SIGNALS
                      if k[:2] == dim and v[k]["prov"] in ("S", "S0") and 0 <= v[k]["value"] + d <= 100}
                if mv: put(model, arm, "F4-dim", dim, sid, " ".join(mv), ("+%d" % d) if d > 0 else str(d), f({**v, **mv}))


for arm in ("arm2", "arm1"):
    signal_families("v3", arm, v3)
    signal_families("weighted-average", arm, b2)

U = ("U",)


def f2n(card, dim, all_rule):
    n = cp(card)
    cells = []
    priv_coded = card["ctrl"] != "U" or card["parts"]["W"] != U or card["parts"]["R"] != U
    if dim == "D4" and priv_coded:
        n["ctrl"] = "U"; n["parts"]["W"] = U; n["parts"]["R"] = U; cells.append("impact.privilege")
    if dim == "D6":
        for p in "CS":
            if card["parts"][p] != U: n["parts"][p] = U; cells.append("impact." + p)
    for f in FACTORS:
        if card["f"][f] == U: continue
        linked = {LINK[p] for p in card["fp"][f]}
        hit = (linked == {dim}) if all_rule else (dim in linked)
        if hit: n["f"][f] = U; cells.append(f)
    return n, " ".join(cells)


def nhf(c):
    lo, hi, d, gap, *_ = nh_assess(c, {})
    return lo, hi, d, gap


for sid in sorted(CARDS):
    c = CARDS[sid]
    P = lambda fam, unit, cell, dirn, card: put("nhimg-based", "cards", fam, unit, sid, cell, dirn, nhf(card))
    for f in FACTORS:
        if c["f"][f] != U: P("F1-N", f, f, "", cp(c, f={**c["f"], f: U}))
    if c["ctrl"] != "U" or c["parts"]["W"] != U or c["parts"]["R"] != U:
        P("F1-N", "impact", "privilege", "", cp(c, ctrl="U", parts={**c["parts"], "W": U, "R": U}))
    for p in "CS":
        if c["parts"][p] != U: P("F1-N", "impact", p, "", cp(c, parts={**c["parts"], p: U}))
    for dim in DIMS:
        n, cells = f2n(c, dim, False); P("F2-N", dim, cells, "", n)
        n, cells = f2n(c, dim, True); P("F2-N-all", dim, cells, "", n)
        n, _ = f2n(c, dim, False); P("F2-fleet-N", dim, "", "", n)
    u = c["f"]["usage"]
    na = cp(c, f={**c["f"], "usage": U}) if (u != U and ("use" in c["fp"]["usage"] or "anom" in c["fp"]["usage"])) else c
    P("F2-fleet-N", "no-activity-data", "", "", na)
    allf, allcells = dict(c["f"]), []
    for f in FACTORS:
        if c["f"][f] == U:
            P("F3-N-a", f, f, "", cp(c, f={**c["f"], f: ("K", LOWPT[f])}))
            P("F3-dim-N", f, f, "", cp(c, f={**c["f"], f: ("K", LOWPT[f])}))
            allf[f] = ("K", LOWPT[f]); allcells.append(f)
    lowpriv = {"ctrl": "no" if c["ctrl"] == "U" else c["ctrl"],
               "parts": {**c["parts"], **{p: ("K", PART_RANGE[p][0]) for p in "WR" if c["parts"][p] == U}}}
    if c["ctrl"] == "U" or c["parts"]["W"] == U or c["parts"]["R"] == U:
        P("F3-N-a", "impact", "privilege", "", cp(c, **lowpriv))
    for p in "CS":
        if c["parts"][p] == U: P("F3-N-a", "impact", p, "", cp(c, parts={**c["parts"], p: ("K", 1)}))
    lowall = {"ctrl": lowpriv["ctrl"], "parts": {**lowpriv["parts"], **{p: ("K", 1) for p in "CS" if c["parts"][p] == U}}}
    if lowall["ctrl"] != c["ctrl"] or lowall["parts"] != c["parts"]:
        P("F3-dim-N", "impact", "impact-U-parts", "", cp(c, **lowall)); allcells.append("impact-U-parts")
    if allcells:
        P("F3-N-b", "all", " ".join(allcells), "", cp(c, f=allf, **(lowall if "impact-U-parts" in allcells else {})))
    for f in FACTORS:
        code = c["f"][f]
        if code[0] not in ("K", "P"): continue
        s = code[1]
        P("F4-N-a", f, f, "", cp(c, f={**c["f"], f: ("G", max(0, s - 2), min(9, s + 2) if code[0] == "K" else 9)}))
        for d in (2, -2):
            ns = max(0, min(9, s + d))
            if ns == s: continue
            P("F4-N-b", f, f, "+2" if d > 0 else "-2", cp(c, f={**c["f"], f: (code[0], ns)}))
            P("F4-dim-N", f, f, "+2" if d > 0 else "-2", cp(c, f={**c["f"], f: (code[0], ns)}))
    for p in "WRCS":
        if c["parts"][p][0] != "K": continue
        x = c["parts"][p][1]
        P("F4-N-a", "impact", p, "", cp(c, parts={**c["parts"], p: ("G", max(0, x - 2), min(9, x + 2))}))
        for d in (2, -2):
            nx = max(0, min(9, x + d))
            if nx != x: P("F4-N-b", "impact", p, "+2" if d > 0 else "-2", cp(c, parts={**c["parts"], p: ("K", nx)}))
    for d in (2, -2):
        moved = {p: ("K", max(0, min(9, c["parts"][p][1] + d))) for p in "WRCS"
                 if c["parts"][p][0] == "K" and max(0, min(9, c["parts"][p][1] + d)) != c["parts"][p][1]}
        if moved: P("F4-dim-N", "impact", " ".join(moved), "+2" if d > 0 else "-2", cp(c, parts={**c["parts"], **moved}))

JAVA = {}
for r in rows("perturbation_runs.csv"):
    JAVA[(r["model"], r["arm"], r["family"], r["unit"], r["scenarioId"], r["cell"], r["direction"])] = \
        (r["pertLow"], r["pertHigh"], r["pertDecision"], r["pertGap"])
missing_py = sorted(set(JAVA) - set(PY))
missing_java = sorted(set(PY) - set(JAVA))
for k in missing_py[:10]: problems.append(f"row only in Java: {k}")
for k in missing_java[:10]: problems.append(f"row only in Python: {k}")
diff = [k for k in JAVA if k in PY and JAVA[k] != PY[k]]
for k in diff[:20]: problems.append(f"row differs {k}: java={JAVA[k]} python={PY[k]}")

# ---------------------------------------------------------------- queues and fleet statistics
def positions(keys):
    order = sorted(keys, key=lambda i: tuple([-x for x in keys[i]]) + (i,))
    return {i: n + 1 for n, i in enumerate(order)}


def taub(a, b):
    ids = sorted(a)
    nc = nd = ta = tb = n0 = 0
    for i in range(len(ids)):
        for j in range(i + 1, len(ids)):
            sa = (a[ids[i]] > a[ids[j]]) - (a[ids[i]] < a[ids[j]])
            sb = (b[ids[i]] > b[ids[j]]) - (b[ids[i]] < b[ids[j]])
            n0 += 1; ta += sa == 0; tb += sb == 0
            if sa and sb: nc += sa == sb; nd += sa != sb
    den = math.sqrt((n0 - ta) * (n0 - tb))
    return float("nan") if den == 0 else (nc - nd) / den


def fmt(x):
    if x != x: return "NaN"
    if x == int(x): return str(int(x))
    return ("%.4f" % x).rstrip("0")


FLEET = {(r["model"], r["arm"], r["family"], r["unit"]): r for r in rows("perturbation_fleet.csv")}
QUEUE = {(r["model"], r["arm"], r["scenarioId"]): r["position"] for r in rows("baseline_queues.csv")}


def fleet_check(model, arm, family, unit, base_keys, pert_keys):
    j = FLEET.get((model, arm, family, unit))
    if j is None: problems.append(f"fleet row missing {model} {arm} {family} {unit}"); return
    bp, pp = positions(base_keys), positions(pert_keys)
    top = len({i for i in bp if bp[i] <= 10} & {i for i in pp if pp[i] <= 10})
    check(f"fleet {model} {arm} {family} {unit}", (j["kendallTauB"], j["top10Overlap"]), (fmt(taub(base_keys, pert_keys)), str(top)))


for arm in ("arm2", "arm1"):
    for model, f in (("v3", v3), ("weighted-average", b2)):
        base = {sid: f(SIG[sid][arm])[4] for sid in SIG}
        for sid, p in positions(base).items(): check(f"queue {model} {arm} {sid}", QUEUE[(model, arm, sid)], str(p))
        for dim in DIMS:
            pert = {}
            for sid in SIG:
                v = SIG[sid][arm]
                pert[sid] = f({**v, **{k: {"prov": "M", "value": 0} for k in SIGNALS if k[:2] == dim and v[k]["prov"] != "NA"}})[4]
            fleet_check(model, arm, "F2-fleet", dim, base, pert)
nbase = {sid: nh_assess(CARDS[sid], {})[4] for sid in CARDS}
for sid, p in positions(nbase).items(): check(f"queue nhimg {sid}", QUEUE[("nhimg-based", "cards (first-pass)", sid)], str(p))
for dim in DIMS:
    fleet_check("nhimg-based", "cards", "F2-fleet-N", dim, nbase, {sid: nh_assess(f2n(CARDS[sid], dim, False)[0], {})[4] for sid in CARDS})


def noact(c):
    u = c["f"]["usage"]
    return cp(c, f={**c["f"], "usage": U}) if (u != U and ("use" in c["fp"]["usage"] or "anom" in c["fp"]["usage"])) else c


fleet_check("nhimg-based", "cards", "F2-fleet-N", "no-activity-data", nbase, {sid: nh_assess(noact(CARDS[sid]), {})[4] for sid in CARDS})
print(f"fleet runs checked: {len(FLEET)}; queue positions checked: {len(QUEUE)}")

print(f"baseline rows checked: B2 {len(rows('weighted_average_baseline.csv'))}, B1 {len(rows('b1_privilege_only.csv'))}, "
      f"B3 {len(rows('b3_worst_case.csv'))}, v3 {len(rows('v3_baseline.csv'))}, NHIMG {len(rows('nhimg_baseline.csv'))}")
print(f"perturbation rows: java {len(JAVA)}, python {len(PY)}, only-java {len(missing_py)}, only-python {len(missing_java)}, differing {len(diff)}")
print("ALL MATCH" if not problems else f"{len(problems)} PROBLEMS (first shown):")
for p in problems[:40]: print("  ", p)
sys.exit(1 if problems else 0)
