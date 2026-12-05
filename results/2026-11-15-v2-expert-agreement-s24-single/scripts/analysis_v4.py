#!/usr/bin/env python3
"""Expert agreement analysis with v2 added (pilot, S01-S30). Description of agreement, not validation.

Same rules, statistics, interval method and seed as
results/2026-11-13-expert-agreement-analysis/scripts/analysis.py (SHA-256 f0195c04...d838691):
submitted rows only, researcher excluded, consensus = ceil(mean of two expert values) (ties -> higher level),
quadratic-weighted kappa, Kendall tau-b, scenario-cluster percentile bootstrap B = 10,000,
seed 20261113 with the same per-tag streams (numpy SeedSequence([seed, crc32(tag)])).

Added in this run (researcher instruction, DECISIONS.md 2026-11-14):
  * v2 (X1/D-a primary; X2/D-a and X1/D-c appendix; X1/D-a Arm 1 sensitivity) read from
    results/2026-11-13-coverage-completion/java/output/v2_baseline.csv and v2_baseline_queues.csv;
  * the critic's alternative reading of expert risk ranges ("range = could not decide"), applied to
    every model (critique 2026-11-13 item 4);
  * groups under 8 cards in the partial/full split are descriptive only: no interval (Q33; critique item 6).

No model output is computed here; nothing is tuned. Participant names are never written: the experts are
"Expert A" and "Expert B" (alphabetical order of the reviewer field), and the researcher's reviewer string
is read from the earlier, hashed analysis.py rather than written into this file.
Usage: python3 -I analysis_v2.py <repo_root> <run_dir>

2026-11-14 (later) copy: results/2026-11-14-v2-expert-agreement/scripts/analysis_v3.py. The earlier file is unchanged.
Edits, and nothing else:
  (1) usage: python3 -B analysis_v3.py <repo_root> <run_dir> <three_model_output_dir> <coverage_output_dir> [label]; the two model
      folders (formerly fixed to the 2026-11-11 first pass and the 2026-11-13 coverage run) are arguments, so the same
      analysis runs on the coding-rule-v2 outputs; the optional [label] replaces the label column text of every model row;
  (2) one new output, model_vs_consensus_and_researcher.csv: the reference is still the equal-weight consensus of the
      two qualifying experts (Expert A, Expert B; researcher excluded), and the researcher's own submitted ratings are
      shown in a separate column (agreement of each model with the researcher), never pooled into the reference
      (researcher's ruling, DECISIONS.md 2026-11-14 "expert reference weighting"). The researcher is labelled
      "researcher" only; no name is written. All other outputs keep their format, so a run on the old folders
      reproduces results/2026-11-14-expert-agreement-v2/output byte for byte (self-check in run.json).

2026-11-15 copy: results/2026-11-15-v2-expert-agreement-s24-single/scripts/analysis_v4.py. analysis_v3.py
(SHA-256 137c625a...956c27b9) is unchanged. One edit, and nothing else:
  (3) option --single-expert-on-skip (OFF by default). Researcher approval 2026-11-15, added after the results
      existed, so every output of a run with the option on is EXPLORATORY. When it is on, a card on which exactly one
      of the two qualifying experts submitted a "skip" row and the other submitted a rating is analysed, and its
      consensus is that one expert's rating (risk lowest end, risk upper end, decision). On the v5 input this adds S24
      only (Expert A skipped, no comment). Consequences, all stated in the outputs:
        * model-vs-consensus measures use 30 cards;
        * evidence-gap "all experts" / "any expert" rules read the one available expert on that card;
        * the alternative range reading uses the available expert's point rating only;
        * Expert A vs Expert B measures (tau-b reference rows, partial/full reference rows) stay on the two-rater
          cards, with the same bootstrap tags and sizes, so they equal the primary run;
        * the researcher stays a separate column, never pooled; the researcher's own S24 rating is context only.
      With the option off, the code paths are those of analysis_v3.py and the output is byte-identical to
      results/2026-11-14-v2-expert-agreement (checked; see run.json).
Usage: python3 -B analysis_v4.py <repo_root> <run_dir> <three_model_output_dir> <coverage_output_dir> [label] [--single-expert-on-skip]
"""
import csv, sys, os, math, zlib, json, re, hashlib
import numpy as np

SINGLE_FLAG = "--single-expert-on-skip"
SINGLE = SINGLE_FLAG in sys.argv  # edit (3): off by default
sys.argv = [a for a in sys.argv if a != SINGLE_FLAG]

ROOT = sys.argv[1]
RUN = sys.argv[2]
FP_ARG, CC_ARG = sys.argv[3].rstrip("/") + "/", sys.argv[4].rstrip("/") + "/"
B = 10000
SEED = 20261113
OUT = os.path.join(RUN, "output")
os.makedirs(OUT, exist_ok=True)
PREV = os.path.join(ROOT, "results/2026-11-13-expert-agreement-analysis")
INP = os.path.join(PREV, "inputs", "nhi_calibration_answers_v5.csv")
PREV_SCRIPT = os.path.join(PREV, "scripts", "analysis.py")


def sha(p):
    return hashlib.sha256(open(p, "rb").read()).hexdigest()


assert sha(INP) == "22ce3f2a9d9b5e6aebdd999d4a45aa672e2492cde78262ae8b1cefff98b91621", "expert input changed"
assert sha(PREV_SCRIPT) == "f0195c04bb6236d7273dc965c26b947b0e62f1a82a97164584919fb31d838691", "earlier script changed"

V2_LABEL = "anchored, v3-aggregated draft; exploratory; not validation"
OTHER_LABEL = "existing model (as in results/2026-11-13-expert-agreement-analysis); anchored, v3-aggregated responses; not validation"
if len(sys.argv) > 5:  # optional label for every model row (used for the coding-rule-v2 run; default keeps the old text)
    V2_LABEL = OTHER_LABEL = sys.argv[5]

RISK = {"Very low": 0, "Low": 1, "Moderate": 2, "High": 3, "Very high": 4}
DAMAGE = {"Minimal": 0, "Limited": 1, "Serious": 2, "Severe": 3, "Catastrophic": 4}
HYG = {"Well maintained": 0, "Minor gaps": 1, "Clear gaps": 2, "Serious gaps": 3, "Unmanaged": 4}
EXPO = {"None": 0, "Limited": 1, "Internal": 2, "Wide": 3, "Public or active": 4}
DEC = {"LOW": 0, "MONITOR_REMEDIATE": 1, "INVESTIGATE": 2, "HIGH": 3, "CRITICAL": 4}
NHL = {"Note": 0, "Low": 1, "Medium": 2, "High": 3, "Critical": 4}
Q = 5
SC30 = ["S%02d" % i for i in range(1, 31)]
MIN_GROUP = 8  # Q33: fewer than 8 cards in a group -> descriptive only


# ---------------------------------------------------------------- parsing (identical to analysis.py)
def parse_risk(s):
    s = s.strip()
    if "–" in s:
        lo, hi = s.split("–")
        return RISK[lo.strip()], RISK[hi.strip()]
    return RISK[s], RISK[s]


def action_to_decision(a):
    a = a.strip()
    if a == "No action needed": return 0
    if a == "Fix in the normal backlog": return 1
    if a.startswith("Investigate"): return 2
    if a.startswith("Review now"): return 3
    if a.startswith("Fix now, as top priority"): return 4
    if a.startswith("Contain now"): return 4
    if a.startswith("Fix now"): return 3
    raise ValueError(a)


def comp(scale, s):
    s = s.strip()
    return None if s == "?" else scale[s]


rows = list(csv.DictReader(open(INP, encoding="utf-8")))
m_ = re.search(r'^RESEARCHER = "(.*)"$', open(PREV_SCRIPT, encoding="utf-8").read(), re.M)
RESEARCHER = m_.group(1)  # never written to any output
sub = [r for r in rows if r["status"] == "submitted"]
exp_rows = [r for r in sub if r["reviewer"] != RESEARCHER]
experts = sorted({r["reviewer"] for r in exp_rows})
assert len(experts) == 2, len(experts)
PSEUDO = {experts[0]: "Expert A", experts[1]: "Expert B"}


def enrich(r):
    d = dict(r)
    d["risk_lo"], d["risk_hi"] = parse_risk(r["risk"])
    d["dec"] = action_to_decision(r["action"])
    d["dam"] = comp(DAMAGE, r["damage"]); d["hyg"] = comp(HYG, r["hygiene"]); d["exp"] = comp(EXPO, r["exposure"])
    return d


E = {}
for r in exp_rows:
    if r["decision"] == "skip": continue
    E.setdefault(r["reviewer"], {})[r["scenario"]] = enrich(r)
SC = [s for s in SC30 if all(s in E[e] for e in experts)]
SINGLE_CARDS = []  # edit (3): cards whose consensus is one qualifying expert's rating
if SINGLE:
    for s in SC30:
        rated = [e for e in experts if s in E[e]]
        skipped = [e for e in experts if any(r["reviewer"] == e and r["scenario"] == s and r["decision"] == "skip" for r in exp_rows)]
        if len(rated) == 1 and len(skipped) == 1 and rated[0] not in skipped:
            SINGLE_CARDS.append(s)
    SC = [s for s in SC30 if all(s in E[e] for e in experts) or s in SINGLE_CARDS]
N = len(SC)
print("scenarios with >=2 expert ratings:", N - len(SINGLE_CARDS), "excluded:", [s for s in SC30 if s not in SC])
if SINGLE:
    print("EXPLORATORY option %s: single-expert consensus on %s" % (SINGLE_FLAG, SINGLE_CARDS))


# ---------------------------------------------------------------- statistics (identical to analysis.py)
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


def kappa_nom_O(O):
    n = O.sum((1, 2)); po = np.trace(O, axis1=1, axis2=2) / n
    pe = (O.sum(2) * O.sum(1)).sum(1) / n ** 2
    with np.errstate(divide="ignore", invalid="ignore"):
        return np.where(pe < 1, (po - pe) / (1 - pe), np.nan)


def ac1_O(O):
    q = O.shape[1]; n = O.sum((1, 2)); po = np.trace(O, axis1=1, axis2=2) / n
    pi = (O.sum(2) + O.sum(1)) / (2 * n[:, None])
    pe = (pi * (1 - pi)).sum(1) / (q - 1)
    with np.errstate(divide="ignore", invalid="ignore"):
        return np.where(pe < 1, (po - pe) / (1 - pe), np.nan)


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


def summarize(vals):
    pt = vals[0]; bs = vals[1:]; ok = bs[~np.isnan(bs)]
    if len(ok) == 0 or np.isnan(pt):
        return (pt, float("nan"), float("nan"), int(len(bs) - len(ok)))
    return (pt, float(np.percentile(ok, 2.5)), float(np.percentile(ok, 97.5)), int(len(bs) - len(ok)))


def with_point(n, idx):
    return np.vstack([np.arange(n)[None, :], idx])


def fmt(t, d=2):
    pt, lo, hi, nan = t
    if np.isnan(pt): return "n/a"
    s = ("%." + str(d) + "f") % pt
    if not np.isnan(lo): s += " [%s to %s]" % (("%." + str(d) + "f") % lo, ("%." + str(d) + "f") % hi)
    return s


def fmt_pt(t, d=2):
    """Point only (descriptive; groups under 8 cards)."""
    pt = t[0]
    return "n/a" if np.isnan(pt) else ("%." + str(d) + "f") % pt


def py_qwk(a, b, q=Q):
    n = len(a)
    O = [[0] * q for _ in range(q)]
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


def selftest():
    a = np.array([0, 1, 2, 3, 4]); idx1 = np.arange(5)[None, :]
    assert abs(qwk_O(conf(a, a, idx1))[0] - 1) < 1e-12
    a = np.array([0, 0, 1, 1]); b = np.array([0, 1, 1, 1])
    assert abs(qwk_O(conf(a, b, np.arange(4)[None, :]))[0] - 0.5) < 1e-12
    assert abs(py_qwk(list(a), list(b)) - 0.5) < 1e-12
    x = np.array([1., 2, 3, 4]); y = np.array([1., 3, 2, 4])
    assert abs(tau_b(x, y, np.arange(4)[None, :])[0] - 4 / 6) < 1e-12
    assert abs(py_tau_b(list(x), list(y)) - 4 / 6) < 1e-12
    # hand-worked alternative-reading consensus: points [2], [1,2] -> ceil(1.5)=2, ranges only -> undecidable
    assert math.ceil(sum([1, 2]) / 2) == 2


selftest()

e1, e2 = experts


def arr(reviewer, key):
    # edit (3): -1 placeholder where the expert has no rating (only possible with the option on); never used as a value
    return np.array([(E[reviewer][s][key] if E[reviewer][s][key] is not None else -1) if s in E[reviewer] else -1 for s in SC])


RL = {e: arr(e, "risk_lo") for e in experts}; RH = {e: arr(e, "risk_hi") for e in experts}
DC = {e: arr(e, "dec") for e in experts}
RATED = {e: np.array([s in E[e] for s in SC]) for e in experts}  # all True with the option off
BOTH = RATED[e1] & RATED[e2]


def cons(a, b):
    c = np.ceil((a + b) / 2).astype(int)
    if SINGLE:  # edit (3): one available expert -> that expert's value
        c = np.where(RATED[e1] & ~RATED[e2], a, c)
        c = np.where(RATED[e2] & ~RATED[e1], b, c).astype(int)
    return c


C_lo = cons(RL[e1], RL[e2]); C_hi = cons(RH[e1], RH[e2]); C_dec = cons(DC[e1], DC[e2])
assert BOTH.all() or SINGLE
assert (C_lo >= 0).all() and (C_hi >= 0).all() and (C_dec >= 0).all()

# ---------------------------------------------------------------- model outputs
def rd(path):
    return list(csv.DictReader(open(os.path.join(ROOT, path), encoding="utf-8")))


FP = FP_ARG
CC = CC_ARG


class M:
    def __init__(s, name, lo, hi, dec, gap=None, tlo=None, thi=None, pos=None):
        s.name = name; s.lo = np.array(lo); s.hi = np.array(hi); s.dec = np.array(dec)
        s.gap = None if gap is None else np.array(gap, dtype=int)
        s.tlo = None if tlo is None else np.array(tlo, dtype=float); s.thi = None if thi is None else np.array(thi, dtype=float)
        s.pos = None if pos is None else np.array(pos, dtype=float)


def by_sc(rows_, keyf):
    d = {r["scenarioId"] if "scenarioId" in r else r["cardId"]: r for r in rows_}
    return [keyf(d[s]) for s in SC]


queues = rd(FP + "baseline_queues.csv")


def qpos(model, arm, qrows=None):
    qrows = queues if qrows is None else qrows
    d = {r["scenarioId"]: int(r["position"]) for r in qrows if r["model"] == model and r["arm"] == arm}
    return [d[s] for s in SC]


MODELS = {}


def add_v3(name, arm):
    rs = [r for r in rd(FP + "v3_baseline.csv") if r["arm"] == arm]
    MODELS[name] = M(name, by_sc(rs, lambda r: RISK[r["riskLow"]]), by_sc(rs, lambda r: RISK[r["riskHigh"]]),
                     by_sc(rs, lambda r: DEC[r["decision"]]), by_sc(rs, lambda r: r["evidenceGap"] == "true"), pos=qpos("v3", arm))


add_v3("v3 Arm 2", "arm2"); add_v3("v3 Arm 1", "arm1")
rs = [r for r in rd(FP + "nhimg_baseline.csv") if r["configuration"] == "primary"]
MODELS["NHIMG-based (first-pass AI codes)"] = M("", by_sc(rs, lambda r: NHL[r["levelLow"]]), by_sc(rs, lambda r: NHL[r["levelHigh"]]),
                                                by_sc(rs, lambda r: DEC[r["decision"]]), by_sc(rs, lambda r: r["evidenceGap"] == "true"))
dq = {r["scenarioId"]: int(r["position"]) for r in queues if r["model"] == "nhimg-based"}
MODELS["NHIMG-based (first-pass AI codes)"].pos = np.array([dq[s] for s in SC], dtype=float)


def add_wa(name, arm):
    rs = [r for r in rd(FP + "weighted_average_baseline.csv") if r["arm"] == arm and r["weights"] == "equal-dimension"]
    MODELS[name] = M(name, by_sc(rs, lambda r: int(r["lowLevel"])), by_sc(rs, lambda r: int(r["highLevel"])),
                     by_sc(rs, lambda r: DEC[r["decision"]]), by_sc(rs, lambda r: r["evidenceGap"] == "true"),
                     tlo=by_sc(rs, lambda r: float(r["TLowDecimal"])), thi=by_sc(rs, lambda r: float(r["THighDecimal"])),
                     pos=qpos("weighted-average", arm))


add_wa("Weighted-average Arm 2", "arm2"); add_wa("Weighted-average Arm 1", "arm1")


def add_b1(name, arm):
    rs = [r for r in rd(FP + "b1_privilege_only.csv") if r["arm"] == arm]
    MODELS[name] = M(name, by_sc(rs, lambda r: int(r["lowLevel"])), by_sc(rs, lambda r: int(r["highLevel"])),
                     by_sc(rs, lambda r: DEC[r["decision"]]), by_sc(rs, lambda r: r["evidenceGap"] == "true"),
                     tlo=by_sc(rs, lambda r: float(r["scoreLow"])), thi=by_sc(rs, lambda r: float(r["scoreHigh"])))


add_b1("B1 privilege-only Arm 2", "arm2"); add_b1("B1 privilege-only Arm 1", "arm1")


def add_b3(name, arm, variant):
    rs = [r for r in rd(FP + "b3_worst_case.csv") if r["arm"] == arm and r["variant"] == variant]
    lv = by_sc(rs, lambda r: int(r["level"]))
    MODELS[name] = M(name, lv, lv, by_sc(rs, lambda r: DEC[r["decision"]]))


add_b3("B3 worst-case Arm 2", "arm2", "B3"); add_b3("B3 worst-case Arm 1", "arm1", "B3")

# v2 (new in this run)
v2rows = rd(CC + "v2_baseline.csv"); v2q = rd(CC + "v2_baseline_queues.csv")


def add_v2(name, config, arm, queue_model):
    rs = [r for r in v2rows if r["configuration"] == config and r["arm"] == arm]
    assert len(rs) == 30, (config, arm, len(rs))
    for r in rs:  # integrity: levels on the 0-4 scale and ordered
        assert 0 <= int(r["lowLevel"]) <= int(r["highLevel"]) <= 4, r["scenarioId"]
    MODELS[name] = M(name, by_sc(rs, lambda r: int(r["lowLevel"])), by_sc(rs, lambda r: int(r["highLevel"])),
                     by_sc(rs, lambda r: DEC[r["decision"]]), by_sc(rs, lambda r: r["evidenceGap"] == "true"),
                     tlo=by_sc(rs, lambda r: float(r["riskLowExact"])), thi=by_sc(rs, lambda r: float(r["riskHighExact"])),
                     pos=qpos(queue_model, arm, v2q))


V2P = "v2 X1/D-a Arm 2 (primary)"
add_v2(V2P, "v2 crosswalk=X1 policy=SHARED(D-a)", "arm2", "v2")
add_v2("v2 X1/D-a Arm 1 (sensitivity)", "v2 crosswalk=X1 policy=SHARED(D-a)", "arm1", "v2")
add_v2("v2 X2/D-a Arm 2 (appendix)", "v2 crosswalk=X2 policy=SHARED(D-a)", "arm2", "v2-X2-sensitivity")
add_v2("v2 X1/D-c Arm 2 (appendix)", "v2 crosswalk=X1 policy=NATIVE(D-c)", "arm2", "v2-Dc-native-policy")

PRIMARY = ["v3 Arm 2", "NHIMG-based (first-pass AI codes)", "Weighted-average Arm 2", "B1 privilege-only Arm 2", "B3 worst-case Arm 2"]
ARM1 = ["v3 Arm 1", "Weighted-average Arm 1", "B1 privilege-only Arm 1", "B3 worst-case Arm 1"]
V2 = [V2P, "v2 X1/D-a Arm 1 (sensitivity)", "v2 X2/D-a Arm 2 (appendix)", "v2 X1/D-c Arm 2 (appendix)"]
ALL = PRIMARY + [V2P] + ARM1 + V2[1:]


def label(nm):
    return V2_LABEL if nm in V2 else OTHER_LABEL


def role(nm):
    if nm in V2:
        return "primary" if nm == V2P else ("sensitivity" if "Arm 1" in nm else "appendix")
    return "sensitivity" if nm in ARM1 else "primary"


# ---------------------------------------------------------------- evidence labels (AI v3)
lab = {}
for line in open(os.path.join(ROOT, "docs/research/evidence-labels-ai.md"), encoding="utf-8"):
    if line.startswith("| S") and ("| FULL |" in line or "| PARTIAL |" in line):
        p = [x.strip() for x in line.split("|")]
        lab[p[1]] = (p[2], p[-2].startswith("**Yes"))
assert sorted(lab) == SC30 and sum(v[0] == "FULL" for v in lab.values()) == 10
AMBIG = {s for s, v in lab.items() if v[1]}
assert AMBIG == {"S11", "S14", "S17", "S25", "S29"}, AMBIG
FULL = np.array([lab[s][0] == "FULL" for s in SC])

IA = with_point(N, boot_idx(N, "all"))  # same resamples as analysis.py

# ---------------------------------------------------------------- 1. model vs consensus (lowest end primary, upper end, decision)
outcomes = {
    "risk level lowest end (primary)": (lambda m: m.lo, C_lo),
    "risk level upper end (sensitivity)": (lambda m: m.hi, C_hi),
    "decision (secondary)": (lambda m: m.dec, C_dec),
}
mc = ["model,role,outcome,n_cards,qwk,gwet_ac2,exact_agreement,model_below_consensus,model_above_consensus,label"]
MQ = {}
for nm in ALL:
    m = MODELS[nm]
    for on, (getm, cv) in outcomes.items():
        mv = np.asarray(getm(m)); O = conf(mv, cv, IA)
        q_vec = qwk_O(O); MQ[(nm, on)] = q_vec
        und = (mv < cv)[IA].mean(1); ov = (mv > cv)[IA].mean(1)
        mc.append("%s,%s,%s,%d,%s,%s,%s,%s,%s,%s" % (nm, role(nm), on, N, fmt(summarize(q_vec)), fmt(summarize(ac2_O(O))),
                                                    fmt(summarize(exact_O(O))), fmt(summarize(und)), fmt(summarize(ov)), label(nm)))
open(os.path.join(OUT, "model_vs_expert_consensus.csv"), "w").write("\n".join(mc) + "\n")

# ---------------------------------------------------------------- 2. alternative reading: range = could not decide
# Per card: use only the experts' point (single-level) risk ratings; consensus = ceil(mean of the points);
# if every expert gave a range the card is undecidable for experts and is left out. Model compared at its lowest end.
pts = []
for i in range(N):
    p = [int(RL[e][i]) for e in experts if RATED[e][i] and RL[e][i] == RH[e][i]]
    pts.append(p)
keep_alt = np.array([len(p) > 0 for p in pts])
C_alt = np.array([math.ceil(sum(p) / len(p)) if p else -1 for p in pts])
n_alt = int(keep_alt.sum()); one_rating = int(sum(len(p) == 1 for p in pts))
IX_ALT = with_point(n_alt, boot_idx(n_alt, "alt_range_undecidable"))
alt = ["model,role,n_cards,cards_resting_on_one_point_rating,cards_undecidable_for_experts_(left_out),qwk_lowest_end_alternative,exact_agreement,qwk_lowest_end_main_reading_29_cards,label"]
if SINGLE:  # edit (3): the main reading has N cards in this run
    alt[0] = alt[0].replace("main_reading_29_cards", "main_reading_%d_cards" % N)
ALTQ = {}
for nm in ALL:
    m = MODELS[nm]
    a = m.lo[keep_alt]; b = C_alt[keep_alt]
    O = conf(a, b, IX_ALT); qv = qwk_O(O); ALTQ[nm] = qv
    alt.append("%s,%s,%d,%d,%d,%s,%s,%s,%s" % (nm, role(nm), n_alt, one_rating, N - n_alt, fmt(summarize(qv)), fmt(summarize(exact_O(O))),
                                              fmt(summarize(MQ[(nm, "risk level lowest end (primary)")])), label(nm)))
open(os.path.join(OUT, "alternative_range_reading_could_not_decide.csv"), "w").write("\n".join(alt) + "\n")

# ---------------------------------------------------------------- 3. evidence-gap match (card level, as in analysis.py)
gap = ["model,role,expert_rule,cards_gap_both,cards_gap_model_only,cards_gap_expert_only,cards_gap_neither,percent_agreement,cohen_kappa,gwet_ac1,label"]
exp_gap_all = ((RL[e1] != RH[e1]) & (RL[e2] != RH[e2])).astype(int)
exp_gap_any = ((RL[e1] != RH[e1]) | (RL[e2] != RH[e2])).astype(int)
if SINGLE:  # edit (3): "all" / "any" over the experts who rated the card
    exp_gap_all = (((RL[e1] != RH[e1]) | ~RATED[e1]) & ((RL[e2] != RH[e2]) | ~RATED[e2])).astype(int)
    exp_gap_any = (((RL[e1] != RH[e1]) & RATED[e1]) | ((RL[e2] != RH[e2]) & RATED[e2])).astype(int)
for nm in ALL:
    g = MODELS[nm].gap
    if g is None: continue  # B3 has no gap flag
    for rule, eg in (("all experts have a risk range (primary: 'undecidable for experts')", exp_gap_all), ("any expert has a risk range (sensitivity)", exp_gap_any)):
        O = conf(g, eg, IA, 2)
        gap.append("%s,%s,%s,%d,%d,%d,%d,%s,%s,%s,%s" % (nm, role(nm), rule, ((g == 1) & (eg == 1)).sum(), ((g == 1) & (eg == 0)).sum(),
                                                         ((g == 0) & (eg == 1)).sum(), ((g == 0) & (eg == 0)).sum(),
                                                         fmt(summarize(exact_O(O) * 100), 0), fmt(summarize(kappa_nom_O(O))), fmt(summarize(ac1_O(O))), label(nm)))
open(os.path.join(OUT, "evidence_gap_vs_expert_NEI.csv"), "w").write("\n".join(gap) + "\n")

# ---------------------------------------------------------------- 4. Kendall tau-b rank agreement (same candidates as analysis.py)
rk = ["model,role,score_used,vs_consensus,kendall_tau_b,label"]
TAU = {}
for nm in ALL:
    m = MODELS[nm]
    cands = []
    if m.tlo is not None:
        cands.append(("continuous total low vector", m.tlo, "risk level lowest end", C_lo))
        cands.append(("continuous total high vector", m.thi, "risk level upper end", C_hi))
        cands.append(("continuous total low vector", m.tlo, "decision", C_dec))
    cands.append(("risk level low end", m.lo.astype(float), "risk level lowest end", C_lo))
    cands.append(("risk level high end", m.hi.astype(float), "risk level upper end", C_hi))
    cands.append(("decision", m.dec.astype(float), "decision", C_dec))
    if m.pos is not None:
        cands.append(("priority-queue position (negated)", -m.pos, "risk level lowest end", C_lo))
        cands.append(("priority-queue position (negated)", -m.pos, "decision", C_dec))
    for sname, x, cname, y in cands:
        t = summarize(tau_b(x, y.astype(float), IA)); TAU[(nm, sname, cname)] = t
        rk.append("%s,%s,%s,%s,%s,%s" % (nm, role(nm), sname, cname, fmt(t), label(nm)))
if SINGLE:  # edit (3): expert-expert agreement only on two-rater cards; same tag and size as the primary run
    N2 = int(BOTH.sum()); IA2 = with_point(N2, boot_idx(N2, "all"))
for nm_, a, b in (("risk level lowest end", RL[e1], RL[e2]), ("decision", DC[e1], DC[e2])):
    if SINGLE:
        rk.append("Expert A vs Expert B,reference,%s,%s,%s,expert reference (anchored); two-rater cards only (%d)" % (
            nm_, nm_, fmt(summarize(tau_b(a[BOTH].astype(float), b[BOTH].astype(float), IA2))), N2))
        continue
    rk.append("Expert A vs Expert B,reference,%s,%s,%s,expert reference (anchored)" % (nm_, nm_, fmt(summarize(tau_b(a.astype(float), b.astype(float), IA)))))
open(os.path.join(OUT, "rank_agreement_kendall_tau_b.csv"), "w").write("\n".join(rk) + "\n")

# ---------------------------------------------------------------- 5. reach (structural)
reach = ["model,role,min_level_reached,max_level_reached_by_high_end,cards_with_low_end_High_or_above,cards_with_high_end_High_or_above,consensus_cards_High_or_above(risk lowest),label"]
for nm in ALL:
    m = MODELS[nm]
    reach.append("%s,%s,%d,%d,%d,%d,%d,%s" % (nm, role(nm), m.lo.min(), m.hi.max(), int((m.lo >= 3).sum()), int((m.hi >= 3).sum()), int((C_lo >= 3).sum()), label(nm)))
open(os.path.join(OUT, "model_reach.csv"), "w").write("\n".join(reach) + "\n")

# ---------------------------------------------------------------- 6. partial vs full (AI labels v3; EXPLORATORY; groups < 8 descriptive only)
fp = ["model,role,outcome,group,n_cards,qwk,exact_agreement,reporting,label"]
fd = ["model,role,outcome,cards_used,n_partial,n_full,qwk_partial,qwk_full,difference_partial_minus_full,exact_partial,exact_full,exact_difference,reporting,label"]
mP = ~FULL
variants = [("AI labels v3 (all cards analysed)", np.ones(N, bool)), ("excluding the 5 ambiguous cards (S11 S14 S17 S25 S29)", np.array([s not in AMBIG for s in SC]))]
subjects = [nm for nm in PRIMARY + [V2P, "v3 Arm 1"] + V2[1:]]
for vname, keep in variants:
    for on in ("risk level lowest end (primary)", "decision (secondary)"):
        getm, cv = outcomes[on]
        for nm in subjects + ["Expert A vs Expert B"]:
            res = {}
            for gname, gm in (("partial", mP & keep), ("full", FULL & keep)):
                if nm == "Expert A vs Expert B":
                    if SINGLE: gm = gm & BOTH  # edit (3): two-rater cards only
                    a = (RL[e1] if on.startswith("risk") else DC[e1])[gm]; b = (RL[e2] if on.startswith("risk") else DC[e2])[gm]
                else:
                    a = np.asarray(getm(MODELS[nm]))[gm]; b = np.asarray(cv)[gm]
                n = len(a); ix = boot_idx(n, "grp_%s_%s" % (gname, vname[:6]))
                O = conf(a, b, with_point(n, ix))
                res[gname] = (n, qwk_O(O), exact_O(O))
                small = n < MIN_GROUP
                f_ = fmt_pt if small else fmt
                fp.append("%s,%s,%s,%s [%s],%d,%s,%s,%s,%s" % (nm, role(nm) if nm in MODELS else "reference", on, gname, vname[:12], n,
                                                              f_(summarize(res[gname][1])), f_(summarize(res[gname][2])),
                                                              "descriptive only (fewer than 8 cards; no interval)" if small else "interval shown",
                                                              label(nm) if nm in MODELS else "expert reference (anchored)"))
            small = min(res["partial"][0], res["full"][0]) < MIN_GROUP
            f_ = fmt_pt if small else fmt
            dq_ = res["partial"][1] - res["full"][1]; de_ = res["partial"][2] - res["full"][2]
            fd.append("%s,%s,%s,%s,%d,%d,%s,%s,%s,%s,%s,%s,%s,%s" % (
                nm, role(nm) if nm in MODELS else "reference", on, vname, res["partial"][0], res["full"][0],
                fmt(summarize(res["partial"][1])) if res["partial"][0] >= MIN_GROUP else fmt_pt(summarize(res["partial"][1])),
                fmt(summarize(res["full"][1])) if res["full"][0] >= MIN_GROUP else fmt_pt(summarize(res["full"][1])),
                f_(summarize(dq_)),
                fmt(summarize(res["partial"][2])) if res["partial"][0] >= MIN_GROUP else fmt_pt(summarize(res["partial"][2])),
                fmt(summarize(res["full"][2])) if res["full"][0] >= MIN_GROUP else fmt_pt(summarize(res["full"][2])),
                f_(summarize(de_)),
                "descriptive only (a group has fewer than 8 cards; no interval)" if small else "EXPLORATORY: interval shown",
                (label(nm) if nm in MODELS else "expert reference (anchored)") + "; AI labels (not reconciled with the researcher); mixes evidence level with scenario content; no equivalence test"))
open(os.path.join(OUT, "partial_vs_full_by_group.csv"), "w").write("\n".join(fp) + "\n")
open(os.path.join(OUT, "partial_vs_full_difference_EXPLORATORY.csv"), "w").write("\n".join(fd) + "\n")

# ---------------------------------------------------------------- 7. pure-python point-estimate cross-check (same author; not independent)
chk = []; bad = 0
for nm in ALL:
    m = MODELS[nm]
    for on, (getm, cv) in outcomes.items():
        v = float(MQ[(nm, on)][0]); p = py_qwk([int(x) for x in getm(m)], [int(x) for x in cv])
        ok = (np.isnan(v) and np.isnan(p)) or abs(v - p) < 1e-9; bad += (not ok)
        chk.append("%s|%s|vectorised %.6f|pure-python %.6f|%s" % (nm, on, v, p, "ok" if ok else "MISMATCH"))
    v = float(ALTQ[nm][0]); p = py_qwk([int(x) for x in m.lo[keep_alt]], [int(x) for x in C_alt[keep_alt]])
    ok = (np.isnan(v) and np.isnan(p)) or abs(v - p) < 1e-9; bad += (not ok)
    chk.append("%s|alternative reading|vectorised %.6f|pure-python %.6f|%s" % (nm, v, p, "ok" if ok else "MISMATCH"))
for nm in V2:
    m = MODELS[nm]
    for sname, x, y in (("continuous total low vector vs risk lowest", m.tlo, C_lo), ("queue position (negated) vs risk lowest", -m.pos, C_lo)):
        v = float(tau_b(x, y.astype(float), IA[:1])[0]); p = py_tau_b(list(x), list(y.astype(float)))
        ok = abs(v - p) < 1e-9; bad += (not ok)
        chk.append("%s|tau-b %s|%.6f|%.6f|%s" % (nm, sname, v, p, "ok" if ok else "MISMATCH"))
chk.append("TOTAL mismatches: %d" % bad)
open(os.path.join(OUT, "crosscheck_pure_python_point_estimates.txt"), "w").write("\n".join(chk) + "\n")

# ---------------------------------------------------------------- 8. researcher in a separate column (never pooled)
R_ROWS = {r["scenario"]: enrich(r) for r in sub if r["reviewer"] == RESEARCHER and r["decision"] != "skip"}
R_SC = [s for s in SC if s in R_ROWS]
assert R_SC == SC, "researcher has no submitted rating on some analysed card"
R_LO = np.array([R_ROWS[s]["risk_lo"] for s in SC]); R_HI = np.array([R_ROWS[s]["risk_hi"] for s in SC])
R_DEC = np.array([R_ROWS[s]["dec"] for s in SC])
R_KEPT = sum(1 for s in SC if R_ROWS[s]["decision"] == "agree")
r_out = {"risk level lowest end (primary)": R_LO, "risk level upper end (sensitivity)": R_HI, "decision (secondary)": R_DEC}
IR = with_point(N, boot_idx(N, "researcher_column"))
mr = ["model,role,outcome,n_cards,qwk_vs_expert_consensus_(reference: Expert A and Expert B equal weight),exact_vs_expert_consensus,"
      "qwk_vs_researcher_(separate column; not part of the reference),exact_vs_researcher,label"]
for nm in ALL:
    m = MODELS[nm]
    for on, (getm, cv) in outcomes.items():
        mv = np.asarray(getm(m)); Oc = conf(mv, cv, IA); Or = conf(mv, r_out[on], IR)
        mr.append("%s,%s,%s,%d,%s,%s,%s,%s,%s" % (nm, role(nm), on, N, fmt(summarize(qwk_O(Oc))), fmt(summarize(exact_O(Oc))),
                                                fmt(summarize(qwk_O(Or))), fmt(summarize(exact_O(Or))), label(nm)))
for on, cv in (("risk level lowest end (primary)", C_lo), ("risk level upper end (sensitivity)", C_hi), ("decision (secondary)", C_dec)):
    O = conf(r_out[on], cv, IR)
    mr.append("researcher vs expert consensus,context,%s,%d,,,%s,%s,researcher = model designer; unblinded since 2026-11-13; "
              "rated with the same anchored tool (kept the draft on %d of %d cards); never pooled into the reference" % (
                  on, N, fmt(summarize(qwk_O(O))), fmt(summarize(exact_O(O))), R_KEPT, N))
open(os.path.join(OUT, "model_vs_consensus_and_researcher.csv"), "w").write("\n".join(mr) + "\n")

facts = {
    "experts": ["Expert A", "Expert B"], "pseudonym_rule": "alphabetical order of the reviewer field; names are not written",
    "scenarios_analysed": N, "scenarios_left_out": [s for s in SC30 if s not in SC],
    "alternative_reading": {"cards_kept": n_alt, "cards_resting_on_one_point_rating": one_rating, "cards_undecidable_for_experts": N - n_alt,
                            "undecidable_cards": [s for s, k in zip(SC, keep_alt) if not k]},
    "partial_full_groups": {"all": {"partial": int(mP.sum()), "full": int(FULL.sum())},
                            "excluding_ambiguous": {"partial": int((mP & np.array([s not in AMBIG for s in SC])).sum()),
                                                    "full": int((FULL & np.array([s not in AMBIG for s in SC])).sum())}},
    "v2_decision_counts_29_cards_(LOW,MON,INV,HIGH,CRIT)": {nm: [int((MODELS[nm].dec == k).sum()) for k in range(5)] for nm in V2},
    "v2_gap_cards_29": {nm: int(MODELS[nm].gap.sum()) for nm in V2},
    "bootstrap": {"resamples": B, "seed": SEED, "unit": "scenario (card)", "interval": "percentile 95%", "new_tag": "alt_range_undecidable"},
    "crosscheck_mismatches": bad,
}
if SINGLE:  # edit (3): recorded only when the option is on, so the default facts.json is unchanged
    facts["single_expert_on_skip"] = {
        "status": "EXPLORATORY sensitivity; researcher approval 2026-11-15, added after the results existed",
        "cards": SINGLE_CARDS,
        "rule": "exactly one qualifying expert submitted 'skip', the other submitted a rating -> consensus = that rating",
        "consensus_on_these_cards": {s: {"risk_lowest": int(C_lo[SC.index(s)]), "risk_upper": int(C_hi[SC.index(s)]),
                                         "decision": int(C_dec[SC.index(s)]),
                                         "rated_by": [PSEUDO[e] for e in experts if s in E[e]]} for s in SINGLE_CARDS},
        "two_rater_cards": int(BOTH.sum()),
        "expert_vs_expert_measures": "two-rater cards only (same as the primary run)",
    }
facts_r = {"researcher_column": {"label": "researcher", "cards": len(R_SC), "kept_draft": R_KEPT,
                                 "file": "model_vs_consensus_and_researcher.csv", "bootstrap_tag": "researcher_column"}}
json.dump(facts, open(os.path.join(OUT, "facts.json"), "w"), indent=1)
json.dump(facts_r, open(os.path.join(OUT, "facts_researcher_column.json"), "w"), indent=1)
print(json.dumps(facts, indent=1))
print("crosscheck mismatches:", bad)
