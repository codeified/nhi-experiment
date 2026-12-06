#!/usr/bin/env python3
"""Holm set v2: expert-agreement comparison with the researcher's new Holm set (decision of 2026-12-06, post hoc).

POST HOC change of the comparison set by researcher decision. Holm set (5): Guide-based (NHIMG-based), Equal-weight average,
Privilege only, Worst case, v2 (reference) on the v3 inputs (Arm 2, lowest end of the risk range). v1 is NOT in the set; its
figures are reported unadjusted for an appendix table.

Everything else is the unanchored analysis (results/2026-12-05-behavior-recode-11cards/unanchored-expert-agreement/scripts/
analysis_unanchored_v1.py): the statistics block below is copied from it unchanged (lines 44-203), same consensus rule (median of
two, ties to the higher level), same card-cluster percentile bootstrap (B 10,000, seed 20261125, SeedSequence([seed,
crc32('set:' + comma-joined card IDs)])), same two-sided bootstrap p and same Holm function. Raw p-values of the four unchanged
comparisons are asserted equal to the existing outputs. Nothing is tuned; no model is run here (v2 (reference) levels come from
V2RefOnV3Inputs output saved in this folder).

Per-expert per-card ratings and flags are never written. Rows for 'cards 2+ apart left out' and 'flagged cards left out' go only
to the gitignored local-review folder, as in the existing analysis (researcher ruling 2026-11-26).

Usage: python3 -I analysis_holm_set_v2.py <repo_root> <extract_csv> <run_dir>
"""
import csv, sys, os, math, zlib, json, hashlib
import numpy as np

ROOT, EXTRACT, RUN = sys.argv[1], sys.argv[2], sys.argv[3]
OUT = os.path.join(RUN, "output"); os.makedirs(OUT, exist_ok=True)
LOCAL = os.path.join(RUN, "local-review"); os.makedirs(LOCAL, exist_ok=True)
B = 10000
SEED = 20261125
Q = 5
LABEL = "POST HOC comparison set (researcher decision 2026-12-06); agreement with two experts; development cards; exploratory; not validation"
EXTRACT_SHA = "266126e6440b99395b4505c5e21cb64764b7f8534a4eb12bd24344c4e082278f"
LEVELS = ["Very low", "Low", "Moderate", "High", "Very high"]
RISK = {n: i for i, n in enumerate(LEVELS)}
NHL = {"Note": 0, "Low": 1, "Medium": 2, "High": 3, "Critical": 4}
SC30 = ["S%02d" % i for i in range(1, 31)]
BASE = "results/2026-12-05-behavior-recode-11cards/"
UNA = BASE + "unanchored-expert-agreement/"


def sha(p):
    return hashlib.sha256(open(p, "rb").read()).hexdigest()


assert sha(EXTRACT) == EXTRACT_SHA, "extract changed"

# ---------------------------------------------------------------- statistics (copied unchanged from analysis_unanchored_v1.py)
# ---------------------------------------------------------------- statistics (copied from analysis_v4.py)
def conf(a, b, idx, q=Q):
    oa = np.eye(q)[a]; ob = np.eye(q)[b]
    return np.einsum("bni,bnj->bij", oa[idx], ob[idx])


def wmat(q):
    i = np.arange(q)
    return (i[:, None] - i[None, :]) ** 2 / (q - 1) ** 2


def qwk_O(O):
    q = O.shape[1]; w = wmat(q); n = O.sum((1, 2))
    row = O.sum(2); col = O.sum(1)
    Ex = row[:, :, None] * col[:, None, :] / n[:, None, None]
    num = (w * O).sum((1, 2)); den = (w * Ex).sum((1, 2))
    with np.errstate(divide="ignore", invalid="ignore"):
        k = 1 - num / den
    return np.where(den > 0, k, np.nan)


def ac2_O(O):
    q = O.shape[1]; w = 1 - wmat(q); n = O.sum((1, 2))
    pa = (w * O).sum((1, 2)) / n
    pi = (O.sum(2) + O.sum(1)) / (2 * n[:, None])
    pe = w.sum() / (q * (q - 1)) * (pi * (1 - pi)).sum(1)
    with np.errstate(divide="ignore", invalid="ignore"):
        return np.where(pe < 1, (pa - pe) / (1 - pe), np.nan)


def exact_O(O):
    return np.trace(O, axis1=1, axis2=2) / O.sum((1, 2))


def tau_b(x, y, idx):
    X = x[idx]; Y = y[idx]
    sx = np.sign(X[:, :, None] - X[:, None, :]); sy = np.sign(Y[:, :, None] - Y[:, None, :])
    num = (sx * sy).sum((1, 2)); dx = (sx ** 2).sum((1, 2)); dy = (sy ** 2).sum((1, 2))
    with np.errstate(divide="ignore", invalid="ignore"):
        return np.where((dx > 0) & (dy > 0), num / np.sqrt(dx * dy), np.nan)


def rng_for(tag):
    return np.random.default_rng(np.random.SeedSequence([SEED, zlib.crc32(tag.encode())]))


def boot_idx(n, tag):
    return rng_for(tag).integers(0, n, (B, n))


def with_point(n, idx):
    return np.vstack([np.arange(n)[None, :], idx])


DROPPED = []  # (output, statistic, dropped resamples)


def summarize(vals, what=""):
    pt = vals[0]; bs = vals[1:]; ok = bs[~np.isnan(bs)]
    dropped = int(len(bs) - len(ok))
    if what: DROPPED.append((what, dropped))
    if len(ok) == 0 or np.isnan(pt):
        return (pt, float("nan"), float("nan"), dropped)
    return (pt, float(np.percentile(ok, 2.5)), float(np.percentile(ok, 97.5)), dropped)


def fmt(t, d=2):
    pt, lo, hi, _ = t
    if np.isnan(pt): return "n/a"
    s = ("%." + str(d) + "f") % pt
    if not np.isnan(lo): s += " [%s to %s]" % (("%." + str(d) + "f") % lo, ("%." + str(d) + "f") % hi)
    return s


def fmt_pt(t, d=2):
    return "n/a" if np.isnan(t[0]) else ("%." + str(d) + "f") % t[0]


def py_qwk(a, b, q=Q):
    n = len(a); O = [[0] * q for _ in range(q)]
    for x, y in zip(a, b): O[x][y] += 1
    r = [sum(O[i]) for i in range(q)]; c = [sum(O[i][j] for i in range(q)) for j in range(q)]
    num = sum(((i - j) ** 2) * O[i][j] for i in range(q) for j in range(q))
    den = sum(((i - j) ** 2) * r[i] * c[j] / n for i in range(q) for j in range(q))
    return float("nan") if den == 0 else 1 - num / den


def py_tau_b(x, y):
    n = len(x); s = 0; tx = 0; ty = 0
    sg = lambda v: int(v > 0) - int(v < 0)
    for i in range(n):
        for j in range(n):
            a = sg(x[i] - x[j]); b = sg(y[i] - y[j]); s += a * b; tx += a * a; ty += b * b
    return float("nan") if tx == 0 or ty == 0 else s / math.sqrt(tx * ty)


# ---------------------------------------------------------------- Krippendorff ordinal alpha, two raters, no missing
def alpha_ord_O(O):
    """O: (b, q, q) contingency of rater 1 x rater 2. Coincidence matrix = O + O^T. Ordinal metric
    delta^2(c,k) = (sum_{g=c..k} n_g - (n_c + n_k)/2)^2. alpha = 1 - (n-1) sum o_ck d2 / sum n_c n_k d2."""
    q = O.shape[1]
    o = O + np.transpose(O, (0, 2, 1))
    nc = o.sum(2)                       # (b, q)
    n = nc.sum(1)                       # 2N
    cum = np.cumsum(nc, axis=1)
    d2 = np.zeros((O.shape[0], q, q))
    for c in range(q):
        for k in range(c, q):
            s = cum[:, k] - cum[:, c] + nc[:, c]
            v = (s - (nc[:, c] + nc[:, k]) / 2) ** 2 if c != k else np.zeros(O.shape[0])
            d2[:, c, k] = v; d2[:, k, c] = v
    do = (o * d2).sum((1, 2))
    de = (nc[:, :, None] * nc[:, None, :] * d2).sum((1, 2))
    with np.errstate(divide="ignore", invalid="ignore"):
        return np.where(de > 0, 1 - (n - 1) * do / de, np.nan)


def py_alpha_ord(a, b, q=Q):
    """Independent pair formulation: alpha = 1 - D_o / D_e."""
    N = len(a); vals = list(a) + list(b); n = len(vals)
    ng = [vals.count(g) for g in range(q)]
    def d2(c, k):
        lo, hi = min(c, k), max(c, k)
        if lo == hi: return 0.0
        return (sum(ng[lo:hi + 1]) - (ng[c] + ng[k]) / 2) ** 2
    Do = sum(d2(x, y) for x, y in zip(a, b)) / N
    De = sum(d2(vals[i], vals[j]) for i in range(n) for j in range(n) if i != j) / (n * (n - 1))
    return float("nan") if De == 0 else 1 - Do / De


# ---------------------------------------------------------------- self tests (hand-worked)
def selftest():
    a = np.array([0, 1, 2, 3, 4]); idx1 = np.arange(5)[None, :]
    assert abs(qwk_O(conf(a, a, idx1))[0] - 1) < 1e-12
    a = np.array([0, 0, 1, 1]); b = np.array([0, 1, 1, 1])
    assert abs(qwk_O(conf(a, b, np.arange(4)[None, :]))[0] - 0.5) < 1e-12
    x = np.array([1., 2, 3, 4]); y = np.array([1., 3, 2, 4])
    assert abs(tau_b(x, y, np.arange(4)[None, :])[0] - 4 / 6) < 1e-12
    # alpha: identical ratings -> 1; hand-worked 2 units, values (0,0),(1,2) on q=3 -> compare both implementations
    assert abs(alpha_ord_O(conf(np.array([0, 1, 2]), np.array([0, 1, 2]), np.arange(3)[None, :]))[0] - 1) < 1e-12
    aa = [0, 1, 3, 4, 2, 2]; bb = [0, 2, 3, 4, 1, 2]
    v = alpha_ord_O(conf(np.array(aa), np.array(bb), np.arange(6)[None, :]))[0]
    assert abs(v - py_alpha_ord(aa, bb)) < 1e-12, (v, py_alpha_ord(aa, bb))
    # hand-worked ordinal alpha: units (0,1),(1,1),(2,2) on q=3. n_g = [1,3,2], n=6. d2(0,1) = (1+3-(1+3)/2)^2 = 4,
    # d2(1,2) = (3+2-(3+2)/2)^2 = 6.25, d2(0,2) = (1+3+2-(1+2)/2)^2 = 20.25. Do = 4/3. De = sum over ordered pairs of
    # n_c n_k d2 / (n(n-1)) with n_c n_k pairs: 2*(1*3*4 + 3*2*6.25 + 1*2*20.25) / 30 = 2*(12+37.5+40.5)/30 = 6. alpha = 1 - (4/3)/6
    assert abs(py_alpha_ord([0, 1, 2], [1, 1, 2], 3) - (1 - (4 / 3) / 6)) < 1e-12
    assert abs(alpha_ord_O(conf(np.array([0, 1, 2]), np.array([1, 1, 2]), np.arange(3)[None, :], 3))[0] - (1 - (4 / 3) / 6)) < 1e-12
    # Holm: p = (0.01, 0.04, 0.03, 0.2, 0.5) -> sorted .01,.03,.04,.2,.5 adj = .05,.12,.12,.4,.5 (monotone)
    assert [round(x, 10) for x in holm([0.01, 0.04, 0.03, 0.2, 0.5])] == [0.05, 0.12, 0.12, 0.4, 0.5]


def holm(ps):
    m = len(ps); order = sorted(range(m), key=lambda i: ps[i]); adj = [0.0] * m; run = 0.0
    for r, i in enumerate(order):
        run = max(run, min(1.0, (m - r) * ps[i])); adj[i] = run
    return adj


selftest()

def pval(vals):
    bs = vals[1:]; ok = bs[~np.isnan(bs)]
    if len(ok) == 0: return float("nan")
    return min(1.0, 2 * min(float((ok <= 0).mean()), float((ok >= 0).mean())))


def fp(p):
    return "<0.0001 (no resample at or beyond 0)" if p == 0 else "%.4f" % p


def write(name, header, lines, outdir=None):
    hdr = ",".join('"%s"' % h if "," in h else h for h in header)
    open(os.path.join(outdir or OUT, name), "w").write(hdr + "\n" + "\n".join(lines) + "\n")


# ---------------------------------------------------------------- expert extract (never echoed)
rows = list(csv.DictReader(open(EXTRACT, encoding="utf-8")))
assert len(rows) == 60 and {r["rater"] for r in rows} == {"Expert A", "Expert B"}
EX = {"Expert A": {}, "Expert B": {}}
FLAG = {"Expert A": set(), "Expert B": set()}
for r in rows:
    lvl = int(r["rating_index"]) - 1
    assert LEVELS[lvl] == r["overall_rating"]
    EX[r["rater"]][r["card"]] = lvl
    if r["nei_flag"] == "true": FLAG[r["rater"]].add(r["card"])
assert all(sorted(EX[e]) == SC30 for e in EX)
A = np.array([EX["Expert A"][s] for s in SC30]); Bv = np.array([EX["Expert B"][s] for s in SC30])
FLAG_ANY = np.array([(s in FLAG["Expert A"]) or (s in FLAG["Expert B"]) for s in SC30])
gap = np.abs(A - Bv)
C_hi_t = np.ceil((A + Bv) / 2).astype(int)
C_lo_t = np.floor((A + Bv) / 2).astype(int)
KEEP_2PLUS = gap < 2
ALL = np.ones(30, bool)
assert int(FLAG_ANY.sum()) == 7 and int((~KEEP_2PLUS).sum()) == 1

# ---------------------------------------------------------------- model outputs (read from saved result folders)
def rd(path):
    return list(csv.DictReader(open(os.path.join(ROOT, path), encoding="utf-8")))


FP = BASE + "baselines/java/output/"
CC = BASE + "coverage-completion/java/output/"
FP29 = BASE + "s29-gap-sensitivity/baselines/java/output/"
CC29 = BASE + "s29-gap-sensitivity/coverage-completion/java/output/"
V2CFG = "v2 crosswalk=X1 policy=SHARED(D-a)"
V2REF = "results/2026-12-06-holm-set-v2/v2ref-java/"
HOLM_SET = ["Guide-based", "Equal-weight average", "Privilege only", "Worst case", "v2 (reference)"]
ALLM = ["v3"] + HOLM_SET + ["v1"]


def by(rs, key, f):
    d = {r[key]: r for r in rs}
    return np.array([f(d[s]) for s in SC30])


def load_models(fp, cc, v2dir):
    M = {}
    r = [x for x in rd(fp + "v3_baseline.csv") if x["arm"] == "arm2"]
    M["v3"] = (by(r, "scenarioId", lambda x: RISK[x["riskLow"]]), by(r, "scenarioId", lambda x: RISK[x["riskHigh"]]))
    r = [x for x in rd(fp + "nhimg_baseline.csv") if x["configuration"] == "primary"]
    M["Guide-based"] = (by(r, "cardId", lambda x: NHL[x["levelLow"]]), by(r, "cardId", lambda x: NHL[x["levelHigh"]]))
    r = [x for x in rd(cc + "v2_baseline.csv") if x["configuration"] == V2CFG and x["arm"] == "arm2"]
    assert len(r) == 30
    M["v1"] = (by(r, "scenarioId", lambda x: int(x["lowLevel"])), by(r, "scenarioId", lambda x: int(x["highLevel"])))
    r = [x for x in rd(fp + "weighted_average_baseline.csv") if x["arm"] == "arm2" and x["weights"] == "equal-dimension"]
    M["Equal-weight average"] = (by(r, "scenarioId", lambda x: int(x["lowLevel"])), by(r, "scenarioId", lambda x: int(x["highLevel"])))
    r = [x for x in rd(fp + "b1_privilege_only.csv") if x["arm"] == "arm2"]
    M["Privilege only"] = (by(r, "scenarioId", lambda x: int(x["lowLevel"])), by(r, "scenarioId", lambda x: int(x["highLevel"])))
    r = [x for x in rd(fp + "b3_worst_case.csv") if x["arm"] == "arm2" and x["variant"] == "B3"]
    lv = by(r, "scenarioId", lambda x: int(x["level"]))
    M["Worst case"] = (lv, lv)
    r = [x for x in rd(v2dir + "v2ref_baseline_both_arms.csv") if x["arm"] == "arm2"]
    assert len(r) == 30
    M["v2 (reference)"] = (by(r, "card", lambda x: int(x["lowest_level"])), by(r, "card", lambda x: int(x["upper_level"])))
    for k, (lo, hi) in M.items():
        assert len(lo) == 30 and (lo >= 0).all() and (hi <= 4).all() and (lo <= hi).all(), k
    return M


MODELS = load_models(FP, CC, V2REF + "primary/")
MODELS29 = load_models(FP29, CC29, V2REF + "s29gap/")


def analyse(mask, cons, models):
    ix = np.where(mask)[0]; n = len(ix)
    tag = "set:" + ",".join(SC30[i] for i in ix)
    I = with_point(n, boot_idx(n, tag))
    c = cons[ix]
    q = {nm: qwk_O(conf(models[nm][0][ix], c, I)) for nm in ALLM}
    tau = {nm: tau_b(models[nm][0][ix].astype(float), c.astype(float), I) for nm in ALLM}
    ac2 = {nm: ac2_O(conf(models[nm][0][ix], c, I)) for nm in ALLM}
    return {"n": n, "q": q, "tau": tau, "ac2": ac2, "c2": {nm: q["v3"] - q[nm] for nm in ALLM[1:]}}


def holm_rows(res, what, role):
    """Holm over the new set of five; v1 reported unadjusted, outside the set."""
    ps = [pval(res["c2"][nm]) for nm in HOLM_SET]
    adj = holm(ps) if not any(np.isnan(ps)) else [float("nan")] * 5
    out = []
    for nm in ALLM:
        out.append('"%s","%s",%d,"%s","","","","%s","%s"' % (what, nm + (" (not in the Holm set)" if nm == "v1" else ""), res["n"],
                                                       fmt(summarize(res["q"][nm], what + " QWK " + nm)), role, LABEL))
    pairs = {}
    for nm, p, a in zip(HOLM_SET, ps, adj):
        t = summarize(res["c2"][nm], what + " C2 v3 minus " + nm)
        pairs[nm] = (t, p, a)
        out.append('"%s","C2: v3 minus %s",%d,"%s","%s","%s","%s","%s","%s"' % (what, nm, res["n"], fmt(t), fp(p), fp(a),
                   "Holm rejects" if a < 0.05 else "Holm does not reject", role, LABEL))
    t1 = summarize(res["c2"]["v1"], what + " C2 v3 minus v1"); p1 = pval(res["c2"]["v1"])
    out.append('"%s","v3 minus v1 (NOT in the Holm set; raw p, unadjusted)",%d,"%s","%s","n/a","not in the Holm set","%s","%s"' % (what, res["n"], fmt(t1), fp(p1), role, LABEL))
    return out, pairs, (t1, p1)


H2 = ["set", "model_or_comparison", "n_cards", "qwk_or_difference_[95%_CI]", "bootstrap_p_raw", "holm_adjusted_p_(5_comparisons)", "holm_result", "role", "label"]
RES = {}; ALLP = {}
primary_role = "primary (post hoc comparison set)"; sens_role = "sensitivity (descriptive)"
sets = [("primary (all 30 cards, ties to the higher level)", ALL, C_hi_t, MODELS, primary_role, "primary"),
        ("ties to the lower level", ALL, C_lo_t, MODELS, sens_role, "ties_lower"),
        ("S29-as-gap inputs (results/2026-12-05-behavior-recode-11cards/s29-gap-sensitivity)", ALL, C_hi_t, MODELS29, sens_role, "s29gap"),
        ("drop cards 2+ levels apart (1 dropped)", KEEP_2PLUS, C_hi_t, MODELS, sens_role, "drop2plus"),
        ("flag sensitivity: leave out every card either expert flagged (7 left out)", ~FLAG_ANY, C_hi_t, MODELS, sens_role, "flag")]
pub = {}; loc = {}
for what, mask, cons, mods, role, key in sets:
    R = analyse(mask, cons, mods); lines, pairs, v1 = holm_rows(R, what, role)
    RES[key] = R; ALLP[key] = (pairs, v1)
    (loc if key in ("drop2plus", "flag") else pub)[key] = lines
write("confirmatory_C2_holm_set_v2_primary.csv", H2, pub["primary"])
write("sensitivities_holm_set_v2.csv", H2, pub["ties_lower"] + pub["s29gap"])
write("sensitivity_drop_2plus_and_flag_LOCAL_ONLY.csv", H2, loc["drop2plus"] + loc["flag"], LOCAL)

# ---------------------------------------------------------------- v1 appendix figures (primary; lowest end; not in the Holm set)
R = RES["primary"]; n = 30
mv = MODELS["v1"][0]; I = with_point(30, boot_idx(30, "set:" + ",".join(SC30))); O = conf(mv, C_hi_t, I)
v1q = summarize(qwk_O(O), "v1 qwk"); v1t = summarize(tau_b(mv.astype(float), C_hi_t.astype(float), I), "v1 tau"); v1a = summarize(ac2_O(O), "v1 ac2")
p1 = pval(R["c2"]["v1"]); d1 = summarize(R["c2"]["v1"], "v1 diff")
v1_lines = ['"v1 (not in the Holm set)","lowest end, Arm 2",30,"%s","%s","%s","%s","%s","%s"' % (fmt(v1q), fmt(v1t), fmt(v1a), fmt(d1), fp(p1), LABEL)]
write("v1_appendix_figures_NOT_IN_HOLM_SET.csv", ["model", "level_used", "n_cards", "qwk_with_consensus_[95%_CI]", "kendall_tau_b_[95%_CI]", "gwet_ac2_[95%_CI]",
      "v3_minus_v1_qwk_[95%_CI]", "paired_bootstrap_p_raw_unadjusted_(not_in_the_Holm_set)", "label"], v1_lines)

# ---------------------------------------------------------------- reproduction checks against existing outputs
def cell(csvrow, key): return csvrow[key]
chk = ["LABEL: " + LABEL]; bad = 0


def ck(name, got, exp):
    global bad
    ok = (got == exp); bad += (not ok)
    chk.append("%s | new %s | existing %s | %s" % (name, got, exp, "ok" if ok else "MISMATCH"))


NAMEMAP = {"Guide-based": "Guide-based", "Equal-weight average": "Equal-weight average", "Privilege only": "Privilege only", "Worst case": "Worst case"}
ex_c2 = {r["comparison_(QWK_difference)"]: r for r in rd(UNA + "output/confirmatory_C2.csv")}
for nm in NAMEMAP:
    t, p, a = ALLP["primary"][0][nm]; e = ex_c2["v3 minus " + nm]
    ck("primary raw p v3 minus " + nm, fp(p), e["bootstrap_p_two_sided"]); ck("primary estimate v3 minus " + nm, fmt(t), e["estimate_[95%_CI]"])
(t1, pp1) = ALLP["primary"][1]; e = ex_c2["v3 minus v1"]
ck("primary raw p v3 minus v1", fp(pp1), e["bootstrap_p_two_sided"]); ck("primary estimate v3 minus v1", fmt(t1), e["estimate_[95%_CI]"])
prim = {(r["model"], r["model_level_used"]): r for r in rd(UNA + "output/primary_and_secondary_by_model.csv")}
r = prim[("v1", "lowest end")]
ck("v1 QWK", fmt(v1q), r["qwk_with_consensus"]); ck("v1 tau-b", fmt(v1t), r["kendall_tau_b"]); ck("v1 AC2", fmt(v1a), r["gwet_ac2"])
v2prim = {(r["model"], r["model_level_used"]): r for r in csv.DictReader(open(os.path.join(ROOT, BASE + "v2-on-v3-inputs/output/agreement_with_consensus_v2ref_and_v3.csv"), encoding="utf-8"))}
ck("v2 (reference) QWK lowest end", fmt(summarize(R["q"]["v2 (reference)"], "")), v2prim[("v2 (reference) on v3 inputs (Arm 2)", "lowest end of risk range")]["qwk_with_consensus_[95%_CI]"])
pd = list(csv.DictReader(open(os.path.join(ROOT, BASE + "v2-on-v3-inputs/output/paired_difference_v2ref_minus_v3.csv"), encoding="utf-8")))[0]
ck("v2 minus v3 paired (sign reversed here: v3 minus v2 = -(v2 minus v3))", fmt(summarize(-R["c2"]["v2 (reference)"], "")), pd["difference_in_qwk_with_consensus_[95%_paired_bootstrap_CI]"])


def read_rows(path):
    return {(r["set"], r["model_or_comparison"]): r for r in csv.DictReader(open(os.path.join(ROOT, path), encoding="utf-8"))}


ex_s = read_rows(UNA + "output/sensitivities.csv")
ex_l = read_rows(UNA + "local-review/sensitivity_drop_2plus_LOCAL_ONLY.csv"); ex_l.update(read_rows(UNA + "local-review/sensitivity_flag_LOCAL_ONLY.csv"))
for key, ex in (("ties_lower", ex_s), ("s29gap", ex_s), ("drop2plus", ex_l), ("flag", ex_l)):
    what = [w for w, _, _, _, _, k in sets if k == key][0]
    if key == "drop2plus": what_ex = "drop cards 2+ levels apart (%d dropped)" % 1
    elif key == "flag": what_ex = "flag sensitivity: leave out every card either expert flagged (7 left out)"
    else: what_ex = what
    for nm in list(NAMEMAP) + ["v1"]:
        t, p, a = (ALLP[key][0][nm] if nm != "v1" else (ALLP[key][1][0], ALLP[key][1][1], None))
        e = ex[(what_ex, "C2: v3 minus " + nm)]
        ck("%s raw p v3 minus %s" % (key, nm), fp(p), e["bootstrap_p"]); ck("%s estimate v3 minus %s" % (key, nm), fmt(t), e["qwk_or_difference_[95%_CI]"])
    for nm in ["v3"] + list(NAMEMAP) + ["v1"]:
        ck("%s QWK %s" % (key, nm), fmt(summarize(RES[key]["q"][nm], "")), ex[(what_ex, nm)]["qwk_or_difference_[95%_CI]"])
chk.append("TOTAL mismatches vs existing outputs: %d" % bad)
open(os.path.join(OUT, "reproduction_check_vs_existing_outputs.txt"), "w").write("\n".join(chk) + "\n")
json.dump({"label": LABEL, "holm_set": HOLM_SET, "not_in_set": ["v1"], "bootstrap": {"B": B, "seed": SEED, "unit": "card"},
           "reproduction_mismatches": bad,
           "extract_sha256": EXTRACT_SHA}, open(os.path.join(OUT, "facts.json"), "w"), indent=1)
print("label:", LABEL); print("reproduction mismatches vs existing outputs:", bad)
