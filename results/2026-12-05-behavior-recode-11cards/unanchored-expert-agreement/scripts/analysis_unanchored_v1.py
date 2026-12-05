#!/usr/bin/env python3
"""Unanchored expert round: agreement analysis, exactly as in docs/research/unanchored-expert-analysis-plan.md (P-076).

Label on every output: agreement with two experts; development cards; exploratory; not validation.
No model is run or changed; model outputs are read from committed result folders. Nothing is tuned.

Statistics (QWK, Gwet AC2, exact agreement, Kendall tau-b, card-cluster percentile bootstrap) are the functions of
results/2026-11-15-v2-expert-agreement-s24-single/scripts/analysis_v4.py, copied unchanged. New here: Krippendorff ordinal
alpha, paired differences, Holm, seed 20261125.

Storage ruling (P-077): the extract is read in place (gitignored) and is not copied. Per-expert per-card ratings and flags
are never written to any file or to stdout. Only per-card consensus and summary numbers are written. Cards 2+ levels
apart are counted only.

Usage: python3 -B analysis_unanchored_v1.py <repo_root> <extract_csv> <run_dir>
"""
import csv, sys, os, math, zlib, json, hashlib
import numpy as np

ROOT, EXTRACT, RUN = sys.argv[1], sys.argv[2], sys.argv[3]
OUT = os.path.join(RUN, "output"); os.makedirs(OUT, exist_ok=True)
B = 10000
SEED = 20261125
LABEL = "agreement with two experts; development cards; exploratory; not validation"
EXTRACT_SHA = "266126e6440b99395b4505c5e21cb64764b7f8534a4eb12bd24344c4e082278f"
SIDE = "side comparison produced for the researcher's review"


def sha(p):
    return hashlib.sha256(open(p, "rb").read()).hexdigest()


assert sha(EXTRACT) == EXTRACT_SHA, "extract changed"

LEVELS = ["Very low", "Low", "Moderate", "High", "Very high"]
RISK = {n: i for i, n in enumerate(LEVELS)}
DAMAGE_ACT = {"LOW": 0, "MONITOR_REMEDIATE": 1, "INVESTIGATE": 2, "HIGH": 3, "CRITICAL": 4}
NHL = {"Note": 0, "Low": 1, "Medium": 2, "High": 3, "Critical": 4}
SC30 = ["S%02d" % i for i in range(1, 31)]
Q = 5
MIN_GROUP = 8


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

# ---------------------------------------------------------------- expert extract (never echoed)
rows = list(csv.DictReader(open(EXTRACT, encoding="utf-8")))
assert len(rows) == 60 and {r["rater"] for r in rows} == {"Expert A", "Expert B"}
EX = {"Expert A": {}, "Expert B": {}}
FLAG = {"Expert A": set(), "Expert B": set()}
REASON = {"Expert A": 0, "Expert B": 0}
for r in rows:
    lvl = int(r["rating_index"]) - 1
    assert LEVELS[lvl] == r["overall_rating"], "rating label and index disagree"
    EX[r["rater"]][r["card"]] = lvl
    if r["nei_flag"] == "true":
        FLAG[r["rater"]].add(r["card"])
        REASON[r["rater"]] += (r["nei_reason_present"] == "true")
assert all(sorted(EX[e]) == SC30 for e in EX)
A = np.array([EX["Expert A"][s] for s in SC30]); Bv = np.array([EX["Expert B"][s] for s in SC30])
FLAG_ANY = np.array([(s in FLAG["Expert A"]) or (s in FLAG["Expert B"]) for s in SC30])
gap = np.abs(A - Bv)
C_hi_t = np.ceil((A + Bv) / 2).astype(int)      # consensus: ties to the higher level (primary)
C_lo_t = np.floor((A + Bv) / 2).astype(int)     # sensitivity: ties to the lower level
N30 = 30
n_two_plus = int((gap >= 2).sum()); n_one = int((gap == 1).sum()); n_same = int((gap == 0).sum())
n_single = 0   # every card has two ratings (asserted above); no single-rater and no unrated card
KEEP_2PLUS = gap < 2


# ---------------------------------------------------------------- model outputs (reused)
def rd(path):
    return list(csv.DictReader(open(os.path.join(ROOT, path), encoding="utf-8")))


FP = "results/2026-12-05-behavior-recode-11cards/baselines/java/output/"
CC = "results/2026-12-05-behavior-recode-11cards/coverage-completion/java/output/"
FP29 = "results/2026-12-05-behavior-recode-11cards/s29-gap-sensitivity/baselines/java/output/"
CC29 = "results/2026-12-05-behavior-recode-11cards/s29-gap-sensitivity/coverage-completion/java/output/"
V2CFG = "v2 crosswalk=X1 policy=SHARED(D-a)"
MODEL_FILES = [FP + "v3_baseline.csv", FP + "nhimg_baseline.csv", FP + "weighted_average_baseline.csv", FP + "b1_privilege_only.csv",
               FP + "b3_worst_case.csv", CC + "v2_baseline.csv", "experiment-results/nhi5-java-run/nhi5_baseline.csv",
               FP29 + "v3_baseline.csv", FP29 + "nhimg_baseline.csv", FP29 + "weighted_average_baseline.csv",
               FP29 + "b1_privilege_only.csv", FP29 + "b3_worst_case.csv", CC29 + "v2_baseline.csv",
               "docs/research/evidence-labels-ai.md"]

PAPER = ["v3", "Guide-based", "v1", "Equal-weight average", "Privilege only", "Worst case"]


def by(rs, key, f):
    d = {r[key]: r for r in rs}
    return np.array([f(d[s]) for s in SC30])


def load_models(fp, cc):
    M = {}
    r = [x for x in rd(fp + "v3_baseline.csv") if x["arm"] == "arm2"]
    M["v3"] = (by(r, "scenarioId", lambda x: RISK[x["riskLow"]]), by(r, "scenarioId", lambda x: RISK[x["riskHigh"]]))
    r = [x for x in rd(fp + "v3_baseline.csv") if x["arm"] == "arm1"]
    M["v3 Arm 1 (side check)"] = (by(r, "scenarioId", lambda x: RISK[x["riskLow"]]), by(r, "scenarioId", lambda x: RISK[x["riskHigh"]]))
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
    for k, (lo, hi) in M.items():
        assert len(lo) == 30 and (lo >= 0).all() and (hi <= 4).all() and (lo <= hi).all(), k
    return M


MODELS = load_models(FP, CC)
MODELS29 = load_models(FP29, CC29)

# v2 (reference): Report 5 model, own data; five actions mapped in order; S02 not evaluable -> left out
v2r = rd("experiment-results/nhi5-java-run/nhi5_baseline.csv")
V2REF = {}
for r in v2r:
    if r["baselineMatch"] == "NOT_EVALUABLE":
        assert r["scenarioId"] == "S02"; continue
    V2REF[r["scenarioId"]] = DAMAGE_ACT[r["finalAction"]]
assert len(V2REF) == 29 and "S02" not in V2REF
V2_IDX = np.array([i for i, s in enumerate(SC30) if s in V2REF])
V2_VEC = np.array([V2REF[SC30[i]] for i in V2_IDX])

# evidence labels (frozen; FULL = 10) and breach-analogue tag (mechanical rule P-040: 8 untagged)
lab = {}
for line in open(os.path.join(ROOT, "docs/research/evidence-labels-ai.md"), encoding="utf-8"):
    if line.startswith("| S") and ("| FULL |" in line or "| PARTIAL |" in line):
        p = [x.strip() for x in line.split("|")]; lab[p[1]] = p[2]
assert sorted(lab) == SC30 and sum(v == "FULL" for v in lab.values()) == 10
FULL = np.array([lab[s] == "FULL" for s in SC30])
UNTAGGED = {"S01", "S11", "S12", "S13", "S15", "S24", "S27", "S29"}
TAGGED = np.array([s not in UNTAGGED for s in SC30]); assert TAGGED.sum() == 22

FACT14 = ["S03", "S06", "S09", "S10", "S12", "S13", "S14", "S16", "S18", "S22", "S23", "S24", "S25", "S26"]
FACT14_MASK = np.array([s in FACT14 for s in SC30])
S02S22 = np.array([s in ("S02", "S22") for s in SC30])


# ---------------------------------------------------------------- set analysis
def analyse(mask, cons, models, tag_cards=None, include_arm1=False):
    """Primary measure, expert-expert reference, C1 and C2 on the cards in `mask` with consensus `cons`."""
    ix = np.where(mask)[0]; n = len(ix)
    tag = "set:" + ",".join(SC30[i] for i in ix)
    I = with_point(n, boot_idx(n, tag))
    c = cons[ix]
    res = {"n": n, "tag": tag, "cards": [SC30[i] for i in ix]}
    ee = qwk_O(conf(A[ix], Bv[ix], I))
    res["ee"] = ee
    res["alpha"] = alpha_ord_O(conf(A[ix], Bv[ix], I))
    res["q"] = {}
    for nm in PAPER:
        res["q"][nm] = qwk_O(conf(models[nm][0][ix], c, I))
    res["c1"] = res["q"]["v3"] - ee
    res["c2"] = {nm: res["q"]["v3"] - res["q"][nm] for nm in PAPER[1:]}
    return res


def pval(vals):
    bs = vals[1:]; ok = bs[~np.isnan(bs)]
    if len(ok) == 0: return float("nan")
    return min(1.0, 2 * min(float((ok <= 0).mean()), float((ok >= 0).mean())))


def c2_table(res, what):
    ps = [pval(res["c2"][nm]) for nm in PAPER[1:]]
    adj = holm(ps) if not any(np.isnan(ps)) else [float("nan")] * 5
    out = []
    for nm, p, a in zip(PAPER[1:], ps, adj):
        t = summarize(res["c2"][nm], "%s C2 v3 minus %s" % (what, nm))
        out.append((nm, t, p, a))
    return out


GATE = None


def wording(t, adj, alpha_pt):
    """Allowed wording from the plan's decision-rule table, for one C2 comparison."""
    if alpha_pt < 0.667:
        return "Gate failed: the two experts did not agree enough to act as a reference; comparison descriptive"
    tent = " (tentative: alpha below 0.800)" if alpha_pt < 0.800 else ""
    pt, lo, hi, _ = t
    if adj < 0.05 and lo > 0:
        return "v3 agreed with the two experts better than this model on the 30 development cards" + tent
    base = "No evidence that v3 agrees better with the two experts than this model" + tent
    if pt < 0:
        base += "; this model is above v3 on the point estimate and is reported prominently with the same test"
    return base


def fp(p):
    return "<0.0001 (no resample at or beyond 0)" if p == 0 else "%.4f" % p


def write(name, header, lines, outdir=None):
    # header fields containing a comma are quoted so the header has the same number of fields as the rows
    hdr = ",".join('"%s"' % h if "," in h else h for h in header)
    open(os.path.join(outdir or OUT, name), "w").write(hdr + "\n" + "\n".join(lines) + "\n")


# ================================================================ 1. primary analysis (all 30 cards)
ALL = np.ones(30, bool)
P = analyse(ALL, C_hi_t, MODELS)
ee_t = summarize(P["ee"], "primary expert-vs-expert QWK")
al_t = summarize(P["alpha"], "primary expert-vs-expert alpha")
ALPHA_PT = float(P["alpha"][0])
GATE = "FAILED (alpha < 0.667): consensus not used as an arbiter; every model comparison descriptive" if ALPHA_PT < 0.667 else (
    "PASSED, tentative (0.667 <= alpha < 0.800): every confirmatory statement carries the word tentative" if ALPHA_PT < 0.800 else
    "PASSED (alpha >= 0.800)")

# expert-expert reference (summary numbers only)
IP = with_point(30, boot_idx(30, P["tag"]))
Oee = conf(A, Bv, IP)
ee_rows = [
    ("QWK Expert A vs Expert B (reference ceiling)", fmt(ee_t), "30 cards both rated"),
    ("Krippendorff ordinal alpha, point estimate", fmt_pt(al_t, 3), "gate uses the point estimate"),
    ("Krippendorff ordinal alpha, bootstrap 95% interval (descriptive)", fmt(al_t, 3), "percentile, B=10,000, same resamples"),
    ("Gwet AC2 Expert A vs Expert B", fmt(summarize(ac2_O(Oee), "ee ac2")), ""),
    ("exact agreement Expert A vs Expert B", fmt(summarize(exact_O(Oee), "ee exact")), "share of 30 cards"),
    ("Kendall tau-b Expert A vs Expert B", fmt(summarize(tau_b(A.astype(float), Bv.astype(float), IP), "ee tau")), ""),
    ("cards with identical ratings (count)", str(n_same), ""),
    ("cards 1 level apart (count)", str(n_one), "consensus rounds up on these"),
    ("cards 2 or more levels apart (count only; no card IDs)", str(n_two_plus), "researcher ruling 2026-11-26"),
    ("cards with two ratings / one rating / no rating", "30 / 0 / 0", "section 4.1"),
    ("'not enough information' flags, Expert A", str(len(FLAG["Expert A"])), "all flagged cards also rated"),
    ("'not enough information' flags, Expert B", str(len(FLAG["Expert B"])), "all flagged cards also rated"),
    ("cards flagged by either expert (count)", str(int(FLAG_ANY.sum())), ""),
    ("flags with a reason present, Expert A / Expert B (text not used)", "%d / %d" % (REASON["Expert A"], REASON["Expert B"]), "Q135"),
    ("reliability gate", GATE, "section 4.4; alpha edition and page unconfirmed (SOURCES.md)"),
]
write("expert_reference_and_gate.csv", ["item", "value", "note", "label"], ['"%s","%s","%s",%s' % (a, b, c, '"%s"' % LABEL) for a, b, c in ee_rows])

# primary table: lowest end QWK + secondary measures, per model
def measure_rows(models, outcome_key, cons, mask, tag_prefix, extra_label=""):
    ix = np.where(mask)[0]; n = len(ix); I = with_point(n, boot_idx(n, "set:" + ",".join(SC30[i] for i in ix)))
    out = []
    for nm in list(PAPER) + (["v3 Arm 1 (side check)"] if "v3 Arm 1 (side check)" in models else []):
        mv = models[nm][0 if outcome_key == "lowest end" else 1][ix]; cv = cons[ix]
        O = conf(mv, cv, I)
        und = (mv < cv)[I].mean(1); ov = (mv > cv)[I].mean(1)
        q = summarize(qwk_O(O), "%s %s QWK %s" % (tag_prefix, outcome_key, nm))
        out.append((nm, outcome_key, n, fmt(q), fmt(summarize(ac2_O(O), "%s %s AC2 %s" % (tag_prefix, outcome_key, nm))),
                    fmt(summarize(exact_O(O), "%s %s exact %s" % (tag_prefix, outcome_key, nm))),
                    fmt(summarize(und, "%s %s under %s" % (tag_prefix, outcome_key, nm))), fmt(summarize(ov, "%s %s over %s" % (tag_prefix, outcome_key, nm))),
                    fmt(summarize(tau_b(mv.astype(float), cv.astype(float), I), "%s %s tau %s" % (tag_prefix, outcome_key, nm)))))
    return out


hdr = ["model", "model_level_used", "n_cards", "qwk_with_consensus", "gwet_ac2", "exact_agreement", "model_below_consensus_(under_triage)",
       "model_above_consensus_(over_triage)", "kendall_tau_b", "role", "label"]
lines = []
for r in measure_rows(MODELS, "lowest end", C_hi_t, ALL, "primary"):
    lines.append(",".join(['"%s"' % r[0]] + [str(x) if i == 2 else '"%s"' % x for i, x in enumerate(r[1:], 1)] +
                          ['"primary measure (confirmatory set)"' if r[0] in PAPER else '"side check (Arm 1)"', '"%s"' % LABEL]))
for r in measure_rows(MODELS, "upper end", C_hi_t, ALL, "primary"):
    lines.append(",".join(['"%s"' % r[0]] + [str(x) if i == 2 else '"%s"' % x for i, x in enumerate(r[1:], 1)] +
                          ['"secondary (upper end; worst case has one value)"', '"%s"' % LABEL]))
# v2 (reference) descriptive row: points only, 29 cards
vi = V2_IDX; vc = C_hi_t[vi]; O1 = conf(V2_VEC, vc, np.arange(29)[None, :])
lines.append(",".join(['"v2 (reference)"', '"action mapped to five levels (assumption)"', "29", '"%s"' % fmt_pt((float(qwk_O(O1)[0]),)*4),
                       '"%s"' % fmt_pt((float(ac2_O(O1)[0]),)*4), '"%s"' % fmt_pt((float(exact_O(O1)[0]),)*4),
                       '"%s"' % fmt_pt((float((V2_VEC < vc).mean()),)*4), '"%s"' % fmt_pt((float((V2_VEC > vc).mean()),)*4),
                       '"%s"' % fmt_pt((float(tau_b(V2_VEC.astype(float), vc.astype(float), np.arange(29)[None, :])[0]),)*4),
                       '"descriptive only: own 18-signal data, S02 left out, point estimates, no test"', '"%s"' % LABEL]))
write("primary_and_secondary_by_model.csv", hdr, lines)

# C1, C2
c1_t = summarize(P["c1"], "primary C1")
c2 = c2_table(P, "primary")
cl = ['"C1","v3 QWK with consensus minus Expert A vs Expert B QWK","%s","estimate with interval, no margin; never as good as an expert","%s"' % (fmt(c1_t), LABEL)]
write("confirmatory_C1.csv", ["hypothesis", "quantity", "estimate_[95%_CI]", "note", "label"], cl)
c2l = []
for nm, t, p, a in c2:
    c2l.append('"C2","v3 minus %s","%s","%s","%s","%s","%s","%s"' % (nm, fmt(t), fp(p), fp(a), "yes" if (a < 0.05) else "no", wording(t, a, ALPHA_PT), LABEL))
write("confirmatory_C2.csv", ["hypothesis", "comparison_(QWK_difference)", "estimate_[95%_CI]", "bootstrap_p_two_sided", "holm_adjusted_p_(5_comparisons)",
                              "holm_rejects_at_0.05", "allowed_wording_(plan_5.2)", "label"], c2l)

# each expert separately (summary numbers only)
sep = []
for nm in PAPER + ["v3 Arm 1 (side check)"]:
    qa = summarize(qwk_O(conf(MODELS[nm][0], A, IP)), "per-expert QWK A %s" % nm); qb = summarize(qwk_O(conf(MODELS[nm][0], Bv, IP)), "per-expert QWK B %s" % nm)
    sep.append('"%s",30,"%s","%s","%s"' % (nm, fmt(qa), fmt(qb), LABEL))
qa = float(qwk_O(conf(V2_VEC, A[V2_IDX], np.arange(29)[None, :]))[0]); qb = float(qwk_O(conf(V2_VEC, Bv[V2_IDX], np.arange(29)[None, :]))[0])
sep.append('"v2 (reference)",29,"%.2f (point only)","%.2f (point only)","%s"' % (qa, qb, LABEL))
write("qwk_with_each_expert_separately.csv", ["model", "n_cards", "qwk_with_Expert_A_[95%_CI]", "qwk_with_Expert_B_[95%_CI]", "label"], sep)

# card-by-card table (consensus only; no per-expert column)
def nm5(m, i): return LEVELS[m[i]]
cb = []
for i, s in enumerate(SC30):
    rng = lambda nm: (nm5(MODELS[nm][0], i) if MODELS[nm][0][i] == MODELS[nm][1][i] else "%s to %s" % (nm5(MODELS[nm][0], i), nm5(MODELS[nm][1], i)))
    d = int(MODELS["v3"][0][i] - C_hi_t[i])
    cb.append(",".join(['"%s"' % s, '"%s"' % LEVELS[C_hi_t[i]], '"two ratings"'] + ['"%s"' % rng(nm) for nm in PAPER] +
                       ['"%s"' % (LEVELS[V2REF[s]] if s in V2REF else "not evaluable"), '"%+d"' % d,
                        '"%s"' % ("v3 lowest end below consensus" if d < 0 else "v3 lowest end above consensus" if d > 0 else "equal"), '"%s"' % LABEL]))
write("card_by_card_consensus_and_models.csv", ["card", "consensus_(median_of_two,_ties_to_higher)", "status"] + ["%s_range_(lowest_to_upper)" % nm for nm in PAPER] +
      ["v2_(reference)_action_as_level", "v3_lowest_end_minus_consensus_(levels)", "v3_difference", "label"], cb)

# ================================================================ 2. sensitivities and side comparisons
def set_rows(res, what, role, models_label=""):
    out = []
    ee_ = summarize(res["ee"], what + " ee")
    c1_ = summarize(res["c1"], what + " C1"); c2_ = c2_table(res, what)
    for nm in PAPER:
        out.append('"%s","%s",%d,"%s","%s","","","%s","%s"' % (what, nm, res["n"], fmt(summarize(res["q"][nm], what + " QWK " + nm)), "", role, LABEL))
    out.append('"%s","Expert A vs Expert B (reference)",%d,"%s","","","","%s","%s"' % (what, res["n"], fmt(ee_), role, LABEL))
    out.append('"%s","C1: v3 minus expert-expert",%d,"%s","","","","%s","%s"' % (what, res["n"], fmt(c1_), role, LABEL))
    for nm, t, p, a in c2_:
        out.append('"%s","C2: v3 minus %s",%d,"%s","%s","%s","%s","%s","%s"' % (what, nm, res["n"], fmt(t), fp(p), fp(a), "Holm rejects" if a < 0.05 else "Holm does not reject", role, LABEL))
    return out


H2 = ["set", "model_or_comparison", "n_cards", "qwk_or_difference_[95%_CI]", "bootstrap_p", "holm_adjusted_p", "holm_result", "role", "label"]
sens = []
facts_sets = {}
# (i) ties to the lower level
R = analyse(ALL, C_lo_t, MODELS); sens += set_rows(R, "ties to the lower level", "sensitivity (pre-specified, descriptive)"); facts_sets["ties_lower"] = 30
# (ii) drop cards 2+ apart: rows go ONLY to a local gitignored file (researcher ruling 2026-11-26, critique issue 5); never to a committed file
R = analyse(KEEP_2PLUS, C_hi_t, MODELS)
LOCAL = os.path.join(RUN, "local-review"); os.makedirs(LOCAL, exist_ok=True)
write("sensitivity_drop_2plus_LOCAL_ONLY.csv", H2, set_rows(R, "drop cards 2+ levels apart (%d dropped)" % n_two_plus, "sensitivity (pre-specified, descriptive)"), LOCAL)
# (iii) drop single-rater cards: none exist
sens.append('"drop single-rater cards","(no card affected)",30,"identical to the primary analysis: 0 single-rater cards","","","","sensitivity (pre-specified, descriptive)","%s"' % LABEL)
# (iv) flag sensitivity: rows go ONLY to the local gitignored folder (researcher ruling 2026-11-26): the leak test showed that the 23-card
# model values, with the committed per-card consensus and model levels, narrow the flagged set to 53 of 2,035,800 candidate sets
R = analyse(~FLAG_ANY, C_hi_t, MODELS)
write("sensitivity_flag_LOCAL_ONLY.csv", H2, set_rows(R, "flag sensitivity: leave out every card either expert flagged (%d left out)" % int(FLAG_ANY.sum()), "sensitivity (pre-specified, descriptive)"), LOCAL); facts_sets["flag"] = R["n"]; FLAGR = R
# (v) S29-as-gap inputs
R = analyse(ALL, C_hi_t, MODELS29); sens += set_rows(R, "S29-as-gap inputs (results/2026-12-05-behavior-recode-11cards/s29-gap-sensitivity)", "sensitivity (pre-specified, descriptive)"); facts_sets["s29gap"] = 30
write("sensitivities.csv", H2, sens)

side = []
Ra = analyse(~FACT14_MASK, C_hi_t, MODELS); side += set_rows(Ra, "(a) without the 14 fact-difference cards", SIDE)
Rb = analyse(~S02S22, C_hi_t, MODELS); side += set_rows(Rb, "(b) without S02 and S22 (action wording)", SIDE)
facts_sets["side_a"] = Ra["n"]; facts_sets["side_b"] = Rb["n"]
assert Ra["n"] == 16 and Rb["n"] == 28
write("side_comparisons.csv", H2, side)

# alpha in each set (descriptive)
al_lines = []
al_local = []
for nm_, R_ in (("primary (30)", P), ("flag sensitivity", FLAGR), ("side (a)", Ra), ("side (b)", Rb)):
    (al_local if nm_ == "flag sensitivity" else al_lines).append('"%s",%d,"%s","%s","%s"' % (nm_, R_["n"], fmt(summarize(R_["alpha"], nm_ + " alpha"), 3), fmt(summarize(R_["ee"], nm_ + " ee qwk")), LABEL))
write("expert_expert_alpha_by_set.csv", ["set", "n_cards", "ordinal_alpha_[95%_CI]", "expert_expert_qwk_[95%_CI]", "label"], al_lines)
write("alpha_flag_sensitivity_LOCAL_ONLY.csv", ["set", "n_cards", "ordinal_alpha_[95%_CI]", "expert_expert_qwk_[95%_CI]", "label"], al_local, LOCAL)

# ================================================================ 3. exploratory
def group_rows(name, gmask_a, gmask_b, la, lb, descriptive_b=False):
    out = []; res = {}
    for g, gm in ((la, gmask_a), (lb, gmask_b)):
        ix = np.where(gm)[0]; n = len(ix); I = with_point(n, boot_idx(n, "grp:" + g))
        q = qwk_O(conf(MODELS["v3"][0][ix], C_hi_t[ix], I)); ex = exact_O(conf(MODELS["v3"][0][ix], C_hi_t[ix], I))
        small = n < MIN_GROUP or (descriptive_b and g == lb)
        f_ = fmt_pt if small else fmt
        out.append('"%s","%s",%d,"%s","%s","%s","%s"' % (name, g, n, f_(summarize(q, "expl %s QWK" % g)), f_(summarize(ex, "expl %s exact" % g)),
                                                       "descriptive only (no interval)" if small else "interval shown", LABEL))
        res[g] = (n, q, small)
    small = res[la][2] or res[lb][2]
    dq = res[la][1] - res[lb][1]
    out.append('"%s","%s minus %s (v3 QWK)",%d,"%s","","%s","%s"' % (name, la, lb, res[la][0] + res[lb][0],
                                                                   (fmt_pt if small else fmt)(summarize(dq, "expl diff %s" % name)),
                                                                   "descriptive only (a group is under 8 cards or fixed descriptive by the plan)" if small else "interval shown", LABEL))
    return out


ex_lines = group_rows("partial-evidence vs full-evidence cards (frozen card-text labels; EXPLORATORY)", ~FULL, FULL, "partial", "full")
ex_lines += group_rows("breach-analogue tagged vs untagged (EXPLORATORY; untagged group descriptive by plan 5.4)", TAGGED, ~TAGGED, "tagged", "untagged", descriptive_b=True)
write("exploratory_v3_groups.csv", ["analysis", "group", "n_cards", "v3_qwk_with_consensus", "v3_exact_agreement", "reporting", "label"], ex_lines)

# ================================================================ 4. cross-checks
chk = ["LABEL: " + LABEL]; bad = 0
def ck(name, v, p):
    global bad
    ok = (np.isnan(v) and np.isnan(p)) or abs(v - p) < 1e-9; bad += (not ok)
    chk.append("%s|vectorised %.6f|pure-python %.6f|%s" % (name, v, p, "ok" if ok else "MISMATCH"))
for nm in PAPER + ["v3 Arm 1 (side check)"]:
    ck("primary QWK %s" % nm, float(qwk_O(conf(MODELS[nm][0], C_hi_t, np.arange(30)[None, :]))[0]), py_qwk([int(x) for x in MODELS[nm][0]], [int(x) for x in C_hi_t]))
ck("expert-expert QWK", float(P["ee"][0]), py_qwk([int(x) for x in A], [int(x) for x in Bv]))
ck("expert-expert ordinal alpha", float(P["alpha"][0]), py_alpha_ord([int(x) for x in A], [int(x) for x in Bv]))
ck("expert-expert tau-b", float(tau_b(A.astype(float), Bv.astype(float), np.arange(30)[None, :])[0]), py_tau_b(list(A.astype(float)), list(Bv.astype(float))))
ck("v3 tau-b with consensus", float(tau_b(MODELS["v3"][0].astype(float), C_hi_t.astype(float), np.arange(30)[None, :])[0]), py_tau_b(list(MODELS["v3"][0].astype(float)), list(C_hi_t.astype(float))))
ck("v2 (reference) QWK", float(qwk_O(O1)[0]), py_qwk([int(x) for x in V2_VEC], [int(x) for x in vc]))
# consensus rule check on every card, both tie rules
assert all(C_hi_t[i] == max(A[i], Bv[i]) if abs(A[i] - Bv[i]) == 1 else C_hi_t[i] == (A[i] + Bv[i]) // 2 for i in range(30))
chk.append("consensus rule: median of two with ties to the higher level re-derived card by card: ok")
chk.append("TOTAL mismatches: %d" % bad)
open(os.path.join(OUT, "crosscheck_pure_python_point_estimates.txt"), "w").write("\n".join(chk) + "\n")

dropped_total = sum(d for _, d in DROPPED)
facts = {
    "label": LABEL, "cards": 30, "card_status": {"two_ratings": 30, "one_rating": 0, "no_rating": 0},
    "flags": {"Expert A": len(FLAG["Expert A"]), "Expert B": len(FLAG["Expert B"]), "cards_flagged_by_either": int(FLAG_ANY.sum()),
              "reasons_present": REASON},
    "cards_two_or_more_levels_apart_count_only": n_two_plus, "cards_one_level_apart": n_one, "cards_identical": n_same,
    "gate": {"alpha_point": ALPHA_PT, "result": GATE},
    "set_sizes": facts_sets,
    "bootstrap": {"resamples": B, "seed": SEED, "unit": "card", "interval": "percentile 95%", "stream": "numpy SeedSequence([seed, crc32('set:' + comma-joined card IDs)]); identical card sets share resamples"},
    "resamples_dropped_total_all_statistics": dropped_total,
    "resamples_dropped_by_statistic": {w: d for w, d in DROPPED if d > 0},
    "crosscheck_mismatches": bad,
}
json.dump(facts, open(os.path.join(OUT, "facts.json"), "w"), indent=1)
print("label:", LABEL)
print("gate:", GATE, "alpha point %.4f" % ALPHA_PT)
print("crosscheck mismatches:", bad, "| resamples dropped (all statistics):", dropped_total)
print(json.dumps(facts["set_sizes"]))
