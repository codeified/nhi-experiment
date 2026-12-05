"""Cross-check of the Java coverage-completion outputs (VERIFICATION, not validation).

Second implementation, written by the same agent as the Java code (so not independent), from
docs/research/coverage-completion-proposal.md sections 2-6 and the researcher responses in DECISIONS.md:
  - v2 crosswalk X1 / X2, interval bounds, shared policy D-a and native policy D-c (exact arithmetic x 3200);
  - every perturbation row of every model (v3 via the unchanged reference-pack Python, weighted-average, v2 x 3, B1, B3,
    NHIMG-based with the override-flag rule): perturbed levels, decision, gap, ranks and the row STATUS, which is computed
    here from the actual cell differences between the base and perturbed inputs (not from the row's cell text);
  - T-only summaries (decision / low / high changed counts per model, arm, family, unit);
  - the generalised MSE for all models: card status, minimum size, every minimum set, essential and appearing units and
    groups, and the rate table including the bootstrap intervals (Java's java.util.Random is re-implemented).

Usage: python3 -I crosscheck_coverage_completion_v2.py <repo_root> <java_output_dir> <scenarios.json> <nhimg_codes.json>

2026-11-14 copy of results/2026-11-13-coverage-completion/scripts/crosscheck_coverage_completion.py (unchanged there) with
two edits only: (1) the scenario and guide-based code files are arguments (for the coding-rule-v2 files); (2) the
guide-based shift families F4-N-a, F4-N-b and F4-dim-N follow the researcher's Q67 ruling (each unit on its own scale:
factors 0..9, W 0..9, R 1..7, C 1..9, S 1..7; wrong-value steps only where the full 2-point step fits).
"""
import csv, json, math, os, sys
from fractions import Fraction
from itertools import combinations

ROOT, OUT, SIG_PATH, NH_PATH = sys.argv[1], sys.argv[2], sys.argv[3], sys.argv[4]
sys.path.insert(0, os.path.join(ROOT, "docs", "nhi-v3-reference", "reference"))
import nhi_v3_reference as ref  # noqa: E402

SIG = json.load(open(os.path.join(ROOT, SIG_PATH)))["scenarios"]
NH = json.load(open(os.path.join(ROOT, NH_PATH)))["cards"]
OWN = {"W": (0, 9), "R": (1, 7), "C": (1, 9), "S": (1, 7)}   # Q67: impact parts on their own scales; factors 0..9
SIGNALS = ["D1.1", "D1.2", "D1.3", "D2.1", "D2.2", "D2.3", "D3.1", "D3.2", "D3.3", "D4.1", "D4.2", "D4.3",
           "D5.1", "D5.2", "D5.3", "D6.1", "D6.2"]
DIMS = ["D1", "D2", "D3", "D4", "D5", "D6"]
DEC = ["LOW", "MONITOR_REMEDIATE", "INVESTIGATE", "HIGH", "CRITICAL"]
problems = []
M = {"prov": "M", "value": 0}


def check(label, java, py):
    if str(java) != str(py):
        problems.append(f"{label}: java={java} python={py}")


def rows(name):
    with open(os.path.join(OUT, name), newline="") as f:
        return list(csv.DictReader(f))


def fmt(x):
    if x != x: return "NaN"
    if x == int(x): return str(int(x))
    return ("%.4f" % x).rstrip("0")


def decide(lo, hi):
    return (DEC[lo], False) if lo == hi else (DEC[max(lo, 2)], True)


def lohi(cell):
    p, v = cell["prov"], cell["value"]
    if p == "NA": return None
    if p == "M": return (0, 100)
    if p == "R": return tuple(v)
    return (v, v)


# ------------------------------------------------------------------ signal models: outcome = (lo, hi, decision, gap, key)
def v3(vec):
    lo, hi = ref.bounds(vec)
    d, gap = ref.decide(lo, hi)
    return lo[0], hi[0], d, gap, (hi[0], lo[0])


def b1(vec):
    lo = hi = 0
    for k in ("D4.1", "D4.2", "D4.3"):
        r = lohi(vec[k])
        if r: lo, hi = max(lo, r[0]), max(hi, r[1])
    lo, hi = lo // 25, hi // 25
    d, gap = decide(lo, hi)
    return lo, hi, d, gap, (hi, lo)


def b2_total(vec, side):
    vals = {k: lohi(c)[side] for k, c in vec.items() if lohi(c) is not None}
    dims = {}
    for k, v in vals.items(): dims.setdefault(k[:2], []).append(v)
    means = [Fraction(sum(v), len(v)) for v in dims.values()]
    return sum(means) / len(means)


def b2(vec):
    tl, th = b2_total(vec, 0), b2_total(vec, 1)
    lo, hi = (min(4, math.floor(t / 25 + Fraction(1, 2))) for t in (tl, th))
    d, gap = decide(lo, hi)
    return lo, hi, d, gap, (hi, lo, float(th), float(tl))


def b3(vec):
    lo_t, _ = ref.bounds(vec)
    hi = {}
    for k, c in vec.items():
        r = lohi(c)
        if r is not None: hi[k] = r[1]
    if all(vec[k]["prov"] in ("A", "NA") for k in ref.CAPABILITY) and lo_t[1] >= 2:
        hi["D4.1"] = 100
    lvl = ref.evaluate(hi)[0]
    return lvl, lvl, DEC[lvl], False, (lvl,)


# v2
INPUTS = ["A", "B", "M", "P", "S", "O", "R", "AS"]
W3200 = {"A": 320, "B": 640, "M": 320, "P": 280, "S": 420, "O": 420, "R": 560, "AS": 240}
WDBL = {"A": 0.10000, "B": 0.20000, "M": 0.10000, "P": 0.08750, "S": 0.13125, "O": 0.13125, "R": 0.17500, "AS": 0.07500}
X1 = {"A": ["D1.1", "D1.2", "D1.3"], "B": ["D3.1", "D3.2", "D3.3"], "M": ["D2.1", "D2.2", "D2.3", "D4.3"], "P": ["D4.1"],
      "S": ["D4.2"], "O": ["D5.1", "D5.2", "D5.3"], "R": ["D6.1"], "AS": ["D6.2"]}
X2 = dict(X1, A=["D1.1"], M=["D1.2", "D1.3", "D2.1", "D2.2", "D2.3"], P=["D4.1", "D4.3"])
QW = {"COMPLETE": 1.0, "PARTIAL": 0.5, "MISSING": 0.0}


def jround(x):  # Java Math.round(x * 100.0) / 100.0
    return math.floor(x * 100.0 + 0.5) / 100.0


def v2_cat(e3200):
    return 4 if e3200 >= 256000 else 3 if e3200 >= 192000 else 2 if e3200 >= 128000 else 1 if e3200 >= 64000 else 0


def v2_detail(vec, x="X1"):
    mp = X1 if x == "X1" else X2
    lo, hi, q = {}, {}, {}
    for i in INPUTS:
        cells = [vec[k] for k in mp[i] if vec[k]["prov"] != "NA"]
        l = max([lohi(c)[0] for c in cells], default=0)
        h = max([lohi(c)[1] for c in cells], default=0)
        lo[i], hi[i] = l, h
        q[i] = "COMPLETE" if l == h else ("MISSING" if cells and all(c["prov"] == "M" for c in cells) else "PARTIAL")
    el = sum(W3200[i] * lo[i] for i in INPUTS)
    eh = sum(W3200[i] * hi[i] for i in INPUTS)
    rl = rh = 0.0
    for i in INPUTS: rl += WDBL[i] * lo[i]
    for i in INPUTS: rh += WDBL[i] * hi[i]
    order = ["P", "A", "B", "S", "O", "M", "R", "AS"]   # EvidenceCompletenessEngine summation order
    tot = 0.0
    for i in order: tot += QW[q[i]]
    conf = jround((tot / 8.0) * 100.0)
    return dict(lo=lo, hi=hi, q=q, el=el, eh=eh, rl=jround(rl), rh=jround(rh), L=v2_cat(el), H=v2_cat(eh), conf=conf)


def v2(vec, x="X1", native=False):
    d = v2_detail(vec, x)
    L, H = d["L"], d["H"]
    key = (H, L, d["eh"] / 3200.0, d["el"] / 3200.0)
    if not native:
        dec, gap = decide(L, H)
        return L, H, dec, gap, key
    if d["conf"] < 75: return L, H, "INVESTIGATE", True, key
    if L != H: return L, H, "INVESTIGATE", True, key
    return L, H, DEC[L], False, key


def v2_native_category(vec):
    d = v2_detail(vec)
    if d["conf"] < 75: return "LOW_CONFIDENCE"
    if d["L"] != d["H"]: return "RISK_UNCERTAIN"
    return DEC[d["L"]]


SIGNAL_MODELS = {
    "v3": (v3, set(SIGNALS)), "weighted-average": (b2, set(SIGNALS)), "v2": (lambda v: v2(v), set(SIGNALS)),
    "v2-X2-sensitivity": (lambda v: v2(v, "X2"), set(SIGNALS)), "v2-Dc-native-policy": (lambda v: v2(v, "X1", True), set(SIGNALS)),
    "B1-privilege-only": (b1, {"D4.1", "D4.2", "D4.3"}), "B3-worst-case": (b3, set(SIGNALS)),
}

# ------------------------------------------------------------------ step 1: v2 baseline
def exact_str(e):
    fr = Fraction(e, 3200)
    v = fr.numerator * 10 ** 6 // fr.denominator
    txt = f"{v // 10 ** 6}.{v % 10 ** 6:06d}".rstrip("0").rstrip(".")
    return txt


n_v2 = 0
for r in rows("v2_baseline.csv"):
    vec = SIG[r["scenarioId"]][r["arm"]]
    x = "X2" if "X2" in r["configuration"] else "X1"
    native = "NATIVE" in r["configuration"]
    d = v2_detail(vec, x)
    L, H, dec, gap, _ = v2(vec, x, native)
    lab = f"v2 {r['configuration']} {r['arm']} {r['scenarioId']}"
    check(lab + " bounds", (r["riskLowExact"], r["riskHighExact"], r["riskLow"], r["riskHigh"]),
          (exact_str(d["el"]), exact_str(d["eh"]), fmt(d["rl"]), fmt(d["rh"])))
    check(lab + " out", (r["lowLevel"], r["highLevel"], r["decision"], r["evidenceGap"], r["confidence"]),
          (str(L), str(H), dec, str(gap).lower(), fmt(d["conf"])))
    for i in INPUTS:
        check(lab + " input " + i, (r[i + "Low"], r[i + "High"], r[i + "Quality"]), (str(d["lo"][i]), str(d["hi"][i]), d["q"][i]))
    if native: check(lab + " category", r["nativeDecisionCategory"], v2_native_category(vec))
    n_v2 += 1

# ------------------------------------------------------------------ NHIMG with the flag rule
PART_RANGE = {"W": (0, 9), "R": (1, 7), "C": (1, 9), "S": (1, 7)}
LINK = {"mech": "D1", "share": "D1", "store": "D5", "reach": "D5", "net": "D5", "trust": "D5", "valid": "D1",
        "owner": "D2", "use": "D2", "unused": "D4", "anom": "D3", "human": "D1"}
FACTORS = ["exposure", "age", "ownership", "usage"]
LOWPT = {"exposure": 1, "age": 1, "ownership": 1, "usage": 2}
MAT = [[0, 1, 2], [1, 2, 3], [2, 3, 4]]
U = ("U",)


def fval(code, high, ulow):
    t = code[0]
    if t == "K": return code[1]
    if t == "P": return 9 if high else code[1]
    if t == "U": return 9 if high else ulow
    return code[2] if high else code[1]


def pval(code, part, high):
    t = code[0]
    if t == "K": return code[1]
    if t == "G": return code[2] if high else code[1]
    return PART_RANGE[part][1] if high else PART_RANGE[part][0]


def impact(ctrl, parts, high):
    ctl = ctrl == "yes" or (ctrl == "U" and high)
    w, r, c, s = (pval(parts[p], p, high) for p in "WRCS")
    return max(min(9, c) if ctl else 0, min(w, c), min(r, s))


def band(x): return 0 if x < 3 else 1 if x < 6 else 2


def lband(total): return 0 if total < 12 else 1 if total < 24 else 2


def priv_coded(c): return c["ctrl"] != "U" or c["parts"]["W"] != U or c["parts"]["R"] != U


def nh(card, base=None, ulow=3):
    base = base or card
    leak_rm = base["f"]["exposure"] != U and card["f"]["exposure"] == U
    dorm_rm = (base["f"]["usage"] != U and card["f"]["usage"] == U) or (priv_coded(base) and not priv_coded(card))
    leak = card["leak"] == "ext"
    out = []
    for high in (False, True):
        imp = impact(card["ctrl"], card["parts"], high)
        tot = 0
        for f in FACTORS:
            v = fval(card["f"][f], high, ulow)
            if f == "usage" and card["human"]: v = max(v, 7)
            tot += v
        lvl = MAT[band(imp)][lband(tot)]
        if (leak and (high or not leak_rm)) or card["comp"]: lvl = 4
        if card["dorm"] and (high or not dorm_rm): lvl = max(lvl, 3)
        out.append((lvl, imp, tot))
    lo, hi = out[0][0], out[1][0]
    d, gap = decide(lo, hi)
    return lo, hi, d, gap, (hi, lo, out[1][2] / 4, out[1][1])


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


def same_card(a, b):
    return a["ctrl"] == b["ctrl"] and a["parts"] == b["parts"] and a["f"] == b["f"]


def f2n(card, dim, all_rule):
    n = cp(card)
    cells = []
    if dim == "D4" and priv_coded(card):
        n["ctrl"] = "U"; n["parts"]["W"] = U; n["parts"]["R"] = U; cells.append("impact.privilege")
    if dim == "D6":
        for p in "CS":
            if card["parts"][p] != U: n["parts"][p] = U; cells.append("impact." + p)
    for f in FACTORS:
        if card["f"][f] == U: continue
        linked = {LINK[p] for p in card["fp"][f]}
        if (linked == {dim}) if all_rule else (dim in linked): n["f"][f] = U; cells.append(f)
    return n, " ".join(cells)


# ------------------------------------------------------------------ perturbation rows
def positions(keys):
    order = sorted(keys, key=lambda i: tuple([-x for x in keys[i]]) + (i,))
    return {i: n + 1 for n, i in enumerate(order)}


PY = {}


def emit(model, arm, fam, unit, sid, cell, dirn, base_in, pert_in, f, base_keys, base_pos, status):
    res = f(pert_in)
    keys = dict(base_keys); keys[sid] = res[4]
    pos = positions(keys)
    PY[(model, arm, fam, unit, sid, cell, dirn)] = (str(res[0]), str(res[1]), res[2], str(res[3]).lower(),
                                                    str(base_pos[sid]), str(pos[sid]), status)


def sig_status(model, fam, base, pert):
    reads = SIGNAL_MODELS[model][1]
    changed = {k for k in SIGNALS if base[k] != pert[k]} & reads
    if not changed: return "NO"
    if model == "B3-worst-case" and fam == "F4a": return "DG"
    return "T"


FLEET_PY = {}
for arm in ("arm2", "arm1"):
    for model, (f, reads) in SIGNAL_MODELS.items():
        base_keys = {sid: f(SIG[sid][arm])[4] for sid in SIG}
        base_pos = positions(base_keys)
        for sid in sorted(SIG):
            v = SIG[sid][arm]
            E = lambda fam, unit, cell, dirn, p: emit(model, arm, fam, unit, sid, cell, dirn, v, p, f, base_keys, base_pos,
                                                       sig_status(model, fam, v, p))
            for k in SIGNALS:
                c = v[k]
                if c["prov"] in ("S", "S0"):
                    val = c["value"]
                    E("F1", k[:2], k, "", {**v, k: M})
                    E("F4a", k[:2], k, "", {**v, k: {"prov": "R", "value": [max(0, val - 25), min(100, val + 25)]}})
                    for d in (25, -25):
                        if 0 <= val + d <= 100:
                            E("F4b", k[:2], k, ("+%d" % d) if d > 0 else str(d), {**v, k: {"prov": "S", "value": val + d}})
                if c["prov"] == "A":
                    E("F3a", k[:2], k, "", {**v, k: M})
            A = [k for k in SIGNALS if v[k]["prov"] == "A"]
            if A: E("F3b", "all", " ".join(A), "", {**v, **{k: M for k in A}})
            for dim in DIMS:
                app = [k for k in SIGNALS if k[:2] == dim and v[k]["prov"] != "NA"]
                E("F2", dim, " ".join(app), "", {**v, **{k: M for k in app}})
                Ad = [k for k in A if k[:2] == dim]
                if Ad: E("F3-dim", dim, " ".join(Ad), "", {**v, **{k: M for k in Ad}})
                for d in (25, -25):
                    mv = {k: {"prov": "S", "value": v[k]["value"] + d} for k in SIGNALS
                          if k[:2] == dim and v[k]["prov"] in ("S", "S0") and 0 <= v[k]["value"] + d <= 100}
                    if mv: E("F4-dim", dim, " ".join(mv), ("+%d" % d) if d > 0 else str(d), {**v, **mv})
        for dim in DIMS:
            pert = {sid: {**SIG[sid][arm], **{k: M for k in SIGNALS if k[:2] == dim and SIG[sid][arm][k]["prov"] != "NA"}} for sid in SIG}
            res = {sid: f(pert[sid]) for sid in SIG}
            pos = positions({sid: res[sid][4] for sid in SIG})
            for sid in SIG:
                PY[(model, arm, "F2-fleet", dim, sid, "", "")] = (str(res[sid][0]), str(res[sid][1]), res[sid][2], str(res[sid][3]).lower(),
                                                                   str(base_pos[sid]), str(pos[sid]),
                                                                   sig_status(model, "F2-fleet", SIG[sid][arm], pert[sid]))

nbase_keys = {sid: nh(CARDS[sid])[4] for sid in CARDS}
nbase_pos = positions(nbase_keys)
nhf = lambda base: (lambda card: nh(card, base))
FLAG_PY = {}
for sid in sorted(CARDS):
    c = CARDS[sid]

    def P(fam, unit, cell, dirn, card):
        st = "NO" if same_card(c, card) else "T"
        emit("nhimg-based", "cards", fam, unit, sid, cell, dirn, c, card, nhf(c), nbase_keys, nbase_pos, st)
        leak_rm = c["f"]["exposure"] != U and card["f"]["exposure"] == U
        dorm_rm = (c["f"]["usage"] != U and card["f"]["usage"] == U) or (priv_coded(c) and not priv_coded(card))
        notes = []
        if c["leak"] == "ext" and leak_rm: notes.append("LEAK-unknown")
        if c["dorm"] and dorm_rm: notes.append("DORM-ADM-unknown")
        FLAG_PY[("nhimg-based", "cards", fam, unit, sid, cell, dirn)] = " ".join(notes)

    for f in FACTORS:
        if c["f"][f] != U: P("F1-N", f, f, "", cp(c, f={**c["f"], f: U}))
    if priv_coded(c):
        P("F1-N", "impact", "privilege", "", cp(c, ctrl="U", parts={**c["parts"], "W": U, "R": U}))
    for p in "CS":
        if c["parts"][p] != U: P("F1-N", "impact", p, "", cp(c, parts={**c["parts"], p: U}))
    for dim in DIMS:
        n, cells = f2n(c, dim, False); P("F2-N", dim, cells, "", n)
        n, cells = f2n(c, dim, True); P("F2-N-all", dim, cells, "", n)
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
            ns = s + d
            if ns < 0 or ns > 9: continue
            P("F4-N-b", f, f, "+2" if d > 0 else "-2", cp(c, f={**c["f"], f: (code[0], ns)}))
            P("F4-dim-N", f, f, "+2" if d > 0 else "-2", cp(c, f={**c["f"], f: (code[0], ns)}))
    for p in "WRCS":
        if c["parts"][p][0] != "K": continue
        x = c["parts"][p][1]
        lo_s, hi_s = OWN[p]
        P("F4-N-a", "impact", p, "", cp(c, parts={**c["parts"], p: ("G", max(lo_s, x - 2), min(hi_s, x + 2))}))
        for d in (2, -2):
            nx = x + d
            if lo_s <= nx <= hi_s: P("F4-N-b", "impact", p, "+2" if d > 0 else "-2", cp(c, parts={**c["parts"], p: ("K", nx)}))
    for d in (2, -2):
        moved = {p: ("K", c["parts"][p][1] + d) for p in "WRCS"
                 if c["parts"][p][0] == "K" and OWN[p][0] <= c["parts"][p][1] + d <= OWN[p][1]}
        if moved: P("F4-dim-N", "impact", " ".join(moved), "+2" if d > 0 else "-2", cp(c, parts={**c["parts"], **moved}))


def noact(c):
    u = c["f"]["usage"]
    return cp(c, f={**c["f"], "usage": U}) if (u != U and ("use" in c["fp"]["usage"] or "anom" in c["fp"]["usage"])) else c


for unit in DIMS + ["no-activity-data"]:
    pert = {sid: (noact(CARDS[sid]) if unit == "no-activity-data" else f2n(CARDS[sid], unit, False)[0]) for sid in CARDS}
    res = {sid: nh(pert[sid], CARDS[sid]) for sid in CARDS}
    pos = positions({sid: res[sid][4] for sid in CARDS})
    for sid in CARDS:
        k = ("nhimg-based", "cards", "F2-fleet-N", unit, sid, "", "")
        PY[k] = (str(res[sid][0]), str(res[sid][1]), res[sid][2], str(res[sid][3]).lower(), str(nbase_pos[sid]), str(pos[sid]),
                 "NO" if same_card(CARDS[sid], pert[sid]) else "T")
        c = CARDS[sid]; card = pert[sid]
        notes = []
        if c["leak"] == "ext" and c["f"]["exposure"] != U and card["f"]["exposure"] == U: notes.append("LEAK-unknown")
        if c["dorm"] and ((c["f"]["usage"] != U and card["f"]["usage"] == U) or (priv_coded(c) and not priv_coded(card))):
            notes.append("DORM-ADM-unknown")
        FLAG_PY[k] = " ".join(notes)

JAVA, JFLAG, JROWS = {}, {}, rows("perturbation_runs.csv")
for r in JROWS:
    k = (r["model"], r["arm"], r["family"], r["unit"], r["scenarioId"], r["cell"], r["direction"])
    gap = r["pertGap"] if r["pertGap"] != "NA" else "false"
    JAVA[k] = (r["pertLow"], r["pertHigh"], r["pertDecision"], gap, r["rankBefore"], r["rankAfter"], r["status"])
    JFLAG[k] = r["flagRule"]
only_java = sorted(set(JAVA) - set(PY)); only_py = sorted(set(PY) - set(JAVA))
for k in only_java[:10]: problems.append(f"row only in Java: {k}")
for k in only_py[:10]: problems.append(f"row only in Python: {k}")
diff = [k for k in JAVA if k in PY and JAVA[k] != PY[k]]
for k in diff[:20]: problems.append(f"row differs {k}: java={JAVA[k]} python={PY[k]}")
fdiff = [k for k in FLAG_PY if JFLAG.get(k) != FLAG_PY[k]]
for k in fdiff[:10]: problems.append(f"flagRule differs {k}: java={JFLAG.get(k)} python={FLAG_PY[k]}")

# ------------------------------------------------------------------ T-only summaries
agg = {}
for r in JROWS:
    py = PY.get((r["model"], r["arm"], r["family"], r["unit"], r["scenarioId"], r["cell"], r["direction"]))
    if py is None: continue
    for unit in (r["unit"], "ALL"):
        a = agg.setdefault((r["model"], r["arm"], r["family"], unit), [0, 0, 0, 0, 0, 0, 0])
        a[0] += 1
        st = py[6]
        if st == "NO": a[2] += 1; continue
        if st == "DG": a[3] += 1; continue
        a[1] += 1
        if py[2] != r["baseDecision"]: a[4] += 1
        if py[0] != r["baseLow"]: a[5] += 1
        if py[1] != r["baseHigh"]: a[6] += 1
nsum = 0
for s in rows("perturbation_summary.csv"):
    a = agg.get((s["model"], s["arm"], s["family"], s["unit"]))
    if a is None: problems.append(f"summary group missing in Python: {s['model']} {s['arm']} {s['family']} {s['unit']}"); continue
    check(f"summary {s['model']} {s['arm']} {s['family']} {s['unit']}",
          (s["rowsTotal"], s["testsT"], s["excludedNO"], s["excludedDG"], s["decisionChanged"], s["lowChanged"], s["highChanged"]),
          tuple(str(x) for x in (a[0], a[1], a[2], a[3], a[4], a[5], a[6])))
    nsum += 1
check("summary group count", nsum, len(agg))

# ------------------------------------------------------------------ generalised MSE
def sig_selectable(cell, rule):
    p = cell["prov"]
    return p in ("S", "S0", "R") or (p == "A" and rule == "assumption-inclusive")


def sig_keep(v, kept, rule):
    out = {}
    for k in SIGNALS:
        c = v[k]
        drop = (sig_selectable(c, rule) and k not in kept) or (c["prov"] == "A" and rule == "evidence-only")
        out[k] = M if drop else c
    return out


NH_UNITS = ["exposure", "age", "ownership", "usage", "privilege", "C", "S"]


def nh_selectable(c, u):
    if u == "privilege": return priv_coded(c)
    if u in ("C", "S"): return c["parts"][u] != U
    return c["f"][u] != U


def nh_keep(c, kept):
    n = cp(c)
    for u in NH_UNITS:
        if u in kept or not nh_selectable(c, u): continue
        if u == "privilege": n["ctrl"] = "U"; n["parts"]["W"] = U; n["parts"]["R"] = U
        elif u in ("C", "S"): n["parts"][u] = U
        else: n["f"][u] = U
    return n


def search(inp, f, units, selectable, keep, target, rule):
    base = f(inp)
    sel = [u for u in units if selectable(inp, u)]
    if base[0] != base[1]: return base, sel, -1, []
    lvl = base[0]
    for size in range(len(sel) + 1):
        sets = []
        for combo in combinations(sel, size):
            o = f(keep(inp, set(combo)))
            ok = (o[0] == lvl and o[1] == lvl) if target == "exact-category" else o[0] >= lvl
            if ok: sets.append(list(combo))
        if sets: return base, sel, size, sets
    return base, sel, -1, []


class JavaRandom:
    def __init__(self, seed): self.s = (seed ^ 0x5DEECE66D) & ((1 << 48) - 1)

    def next(self, bits):
        self.s = (self.s * 0x5DEECE66D + 0xB) & ((1 << 48) - 1)
        r = self.s >> (48 - bits)
        return r - (1 << bits) if r >= 1 << (bits - 1) and bits == 32 else r

    def nextInt(self, bound):
        if bound & (bound - 1) == 0: return (bound * self.next(31)) >> 31
        while True:
            bits = self.next(31); val = bits % bound
            if bits - val + (bound - 1) < (1 << 31): return val


def boot(flags):
    n = len(flags); rnd = JavaRandom(20261113); st = []
    for _ in range(10000):
        k = 0
        for _ in range(n):
            if flags[rnd.nextInt(n)]: k += 1
        st.append(k / n)
    st.sort()

    def pct(p):
        pos = p * (len(st) - 1); lo = math.floor(pos); hi = min(len(st) - 1, lo + 1)
        return st[lo] + (pos - lo) * (st[hi] - st[lo])
    return pct(0.025), pct(0.975)


JCARDS = {(r["model"], r["arm"], r["target"], r["rule"], r["scenarioId"]): r for r in rows("mse_cards.csv")}
JSETS = {}
for r in rows("mse_sets.csv"):
    JSETS.setdefault((r["model"], r["arm"], r["target"], r["rule"], r["scenarioId"]), []).append(r["units"])
JRATES = {(r["model"], r["arm"], r["target"], r["rule"], r["level"], r["unit"]): r for r in rows("mse_rates.csv")}
MSE_SIG = ["v3", "weighted-average", "v2", "B1-privilege-only", "B3-worst-case"]
mse_checked = rate_checked = ci_checked = 0
for target in ("priority-floor", "exact-category"):
    for rule in ("evidence-only", "assumption-inclusive"):
        jobs = []
        for arm in ("arm2", "arm1"):
            for m in MSE_SIG:
                f = SIGNAL_MODELS[m][0]
                res = {sid: search(SIG[sid][arm], f, SIGNALS, lambda v, u: sig_selectable(v[u], rule),
                                   lambda v, kept: sig_keep(v, kept, rule), target, rule) for sid in sorted(SIG)}
                jobs.append((m, arm, res, lambda u: u[:2], DIMS, "signal", "dimension", SIGNALS))
        for m, ulow in (("nhimg-based", 3), ("nhimg-based N-S2 companion (unknown low 0)", 0)):
            res = {sid: search(CARDS[sid], (lambda base: (lambda card: nh(card, base, ulow)))(CARDS[sid]), NH_UNITS, nh_selectable,
                               nh_keep, target, rule) for sid in sorted(CARDS)}
            grp = lambda u: "impact" if u in ("privilege", "C", "S") else u
            jobs.append((m, "cards (first-pass)", res, grp, ["exposure", "age", "ownership", "usage", "impact"], "nhimg-unit", "nhimg-group", NH_UNITS))
        for m, arm, res, grp, groups, ulevel, glevel, units in jobs:
            stats = {}
            for sid, (base, sel, size, sets) in res.items():
                j = JCARDS.get((m, arm, target, rule, sid))
                if j is None: problems.append(f"MSE card missing in Java {m} {arm} {target} {rule} {sid}"); continue
                status = "INELIGIBLE_GAP" if base[0] != base[1] else "NOT_ACHIEVABLE" if not sets else "TRIVIAL" if size == 0 else "SOLVED"
                ess = [u for u in sets[0] if all(u in s for s in sets)] if sets else []
                app = []
                for s in sets:
                    for u in s:
                        if u not in app: app.append(u)
                eg = sorted({g for g in {grp(u) for s in sets for u in s} if all(any(grp(u) == g for u in s) for s in sets)}) if sets else []
                ag = sorted({grp(u) for s in sets for u in s})
                check(f"MSE {m} {arm} {target} {rule} {sid}",
                      (j["status"], j["minimumSize"], j["setsAtMinimum"], j["selectableUnits"], j["essentialUnits"], j["appearingUnits"],
                       j["essentialGroups"], j["appearingGroups"]),
                      (status, str(size), str(len(sets)), " ".join(sel), " ".join(ess), " ".join(app), " ".join(eg), " ".join(ag)))
                check(f"MSE sets {m} {arm} {target} {rule} {sid}", JSETS.get((m, arm, target, rule, sid), []), [" ".join(s) for s in sets])
                stats[sid] = (status, sel, set(ess), set(app), set(eg), set(ag))
                mse_checked += 1
            for level, keys, is_group in ((ulevel, units, False), (glevel, groups, True)):
                for key in keys:
                    n = e = a = 0; ef, af, zero = [], [], []
                    for sid, (status, sel, ess, app, eg, ag) in stats.items():
                        if status != "SOLVED": continue
                        selectable = any(grp(u) == key for u in sel) if is_group else key in sel
                        if not selectable: zero.append(sid); continue
                        n += 1
                        ie = key in (eg if is_group else ess); ia = key in (ag if is_group else app)
                        e += ie; a += ia; ef.append(ie); af.append(ia)
                    j = JRATES.get((m, arm, target, rule, level, key))
                    if j is None: problems.append(f"rate row missing {m} {arm} {target} {rule} {level} {key}"); continue
                    check(f"rate {m} {arm} {target} {rule} {level} {key}", (j["N"], j["essential"], j["appearing"], j["zeroEvidenceIds"]),
                          (str(n), str(e), str(a), " ".join(zero)))
                    rate_checked += 1
                    if n >= 8:
                        el, eh = boot(ef); al, ah = boot(af)
                        check(f"CI {m} {arm} {target} {rule} {level} {key}",
                              (j["essentialCiLow"], j["essentialCiHigh"], j["appearingCiLow"], j["appearingCiHigh"]),
                              (fmt(el), fmt(eh), fmt(al), fmt(ah)))
                        ci_checked += 1

print(f"v2 baseline rows checked: {n_v2}")
print(f"perturbation rows: java {len(JAVA)}, python {len(PY)}, only-java {len(only_java)}, only-python {len(only_py)}, "
      f"differing {len(diff)} (levels, decision, gap, ranks, STATUS); flagRule notes differing {len(fdiff)}")
print(f"summary groups checked: {nsum}")
print(f"MSE card results checked: {mse_checked}; rate rows checked: {rate_checked}; bootstrap intervals checked: {ci_checked}")
print("ALL MATCH" if not problems else f"{len(problems)} PROBLEMS (first shown):")
for p in problems[:40]: print("  ", p)
sys.exit(1 if problems else 0)
