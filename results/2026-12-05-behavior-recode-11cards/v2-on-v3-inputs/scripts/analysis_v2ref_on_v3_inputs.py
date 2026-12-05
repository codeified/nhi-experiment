#!/usr/bin/env python3
"""v2 (reference) = Report 5 model on the v3 coding-rule-v2 S01-S30 inputs: agreement with the expert consensus,
Table 1-style side-by-side, label agreement and independent cross-checks.

EXPLORATORY, post hoc (researcher instruction recorded in DECISIONS.md 2026-11-28). Agreement with two experts on
development cards; not validation. Nothing is tuned; no model, rule or parameter is changed here.

Expert data: ONLY the per-card consensus column of
results/2026-11-26-unanchored-expert-agreement/output/card_by_card_consensus_and_models.csv is read. No raw rating file is
opened, no per-expert value exists in this script.

Statistics (QWK, Gwet AC2, exact agreement, Kendall tau-b, percentile bootstrap, seed stream) are the functions of
results/2026-11-26-unanchored-expert-agreement/scripts/analysis_unanchored_v1.py, copied unchanged: B = 10,000,
seed 20261125, numpy SeedSequence([20261125, crc32('set:' + comma-joined card IDs)]); the 30-card set therefore shares its
resamples with the unanchored analysis, so the v3 rows reproduce and the paired difference uses the same resamples.

Usage: python3 -B analysis_v2ref_on_v3_inputs.py <repo_root> <run_dir>
Reads <run_dir>/java/output/*.csv written by V2RefOnV3Inputs.
"""
import csv, sys, os, zlib, json, hashlib, math
import numpy as np

ROOT, RUN = sys.argv[1], sys.argv[2]
JOUT = os.path.join(RUN, "java", "output")
OUT = os.path.join(RUN, "output"); os.makedirs(OUT, exist_ok=True)
B = 10000
SEED = 20261125
LABEL = "EXPLORATORY, post hoc; agreement with two experts on development cards; not validation"
Q = 5
LEVELS = ["Very low", "Low", "Moderate", "High", "Very high"]
RISK = {n: i for i, n in enumerate(LEVELS)}
ACT = {"LOW": 0, "MONITOR_REMEDIATE": 1, "INVESTIGATE": 2, "HIGH": 3, "CRITICAL": 4}
SC30 = ["S%02d" % i for i in range(1, 31)]


def p(*a): return os.path.join(ROOT, *a)


def sha(path): return hashlib.sha256(open(path, "rb").read()).hexdigest()


def rd(path): return list(csv.DictReader(open(path, encoding="utf-8")))


# ---------------------------------------------------------------- statistics (copied unchanged from analysis_unanchored_v1.py)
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


DROPPED = []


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


def py_qwk(a, b, q=Q):
    n = len(a); O = [[0] * q for _ in range(q)]
    for x, y in zip(a, b): O[x][y] += 1
    r = [sum(O[i]) for i in range(q)]; c = [sum(O[i][j] for i in range(q)) for j in range(q)]
    num = sum(((i - j) ** 2) * O[i][j] for i in range(q) for j in range(q))
    den = sum(((i - j) ** 2) * r[i] * c[j] / n for i in range(q) for j in range(q))
    return float("nan") if den == 0 else 1 - num / den


# self-test (hand-worked, as in the source script)
_a = np.array([0, 0, 1, 1]); _b = np.array([0, 1, 1, 1])
assert abs(qwk_O(conf(_a, _b, np.arange(4)[None, :]))[0] - 0.5) < 1e-12
_x = np.array([1., 2, 3, 4]); _y = np.array([1., 3, 2, 4])
assert abs(tau_b(_x, _y, np.arange(4)[None, :])[0] - 4 / 6) < 1e-12

# ---------------------------------------------------------------- inputs
CBC = p("results", "2026-12-05-behavior-recode-11cards", "unanchored-expert-agreement", "output", "card_by_card_consensus_and_models.csv")
PRIM = p("results", "2026-12-05-behavior-recode-11cards", "unanchored-expert-agreement", "output", "primary_and_secondary_by_model.csv")
V3B = p("results", "2026-12-05-behavior-recode-11cards", "baselines", "java", "output", "v3_baseline.csv")
R5ROWS = p("results", "2026-12-05-behavior-recode-11cards", "report5-protocol-all-models", "java", "output", "report5_rows.csv")
R5LONG = p("results", "2026-12-05-behavior-recode-11cards", "report5-protocol-all-models", "java", "output", "report5_table_long.csv")
R5OWN = p("experiment-results", "nhi5-java-run", "nhi5_baseline.csv")
JBASE = os.path.join(JOUT, "v2ref_baseline_both_arms.csv")
JCELLS = os.path.join(JOUT, "v2ref_translated_cells.csv")
JROWS = os.path.join(JOUT, "v2ref_report5_protocol_rows.csv")
JRATES = os.path.join(JOUT, "v2ref_report5_protocol_rates.csv")

cbc = rd(CBC)
assert [r["card"] for r in cbc] == SC30
CONS_COL = "consensus_(median_of_two,_ties_to_higher)"
CONS = np.array([RISK[r[CONS_COL]] for r in cbc])


def parse_range(s):
    if " to " in s:
        a, b = s.split(" to "); return RISK[a], RISK[b]
    return RISK[s], RISK[s]


COLS = {"v3": "v3_range_(lowest_to_upper)", "Guide-based": "Guide-based_range_(lowest_to_upper)", "v1": "v1_range_(lowest_to_upper)",
        "Equal-weight average": "Equal-weight average_range_(lowest_to_upper)", "Privilege only": "Privilege only_range_(lowest_to_upper)",
        "Worst case": "Worst case_range_(lowest_to_upper)"}
RNG = {nm: [parse_range(r[c]) for r in cbc] for nm, c in COLS.items()}

# v2 (reference) on v3 inputs
jb = {(r["arm"], r["card"]): r for r in rd(JBASE)}
assert len(jb) == 60
V2 = {}
for arm in ("arm1", "arm2"):
    lo = np.array([int(jb[(arm, s)]["lowest_level"]) for s in SC30]); hi = np.array([int(jb[(arm, s)]["upper_level"]) for s in SC30])
    sh = np.array([ACT[jb[(arm, s)]["shared_decision"]] for s in SC30]); na = np.array([ACT[jb[(arm, s)]["native_decision"]] for s in SC30])
    V2[arm] = dict(lo=lo, hi=hi, shared=sh, native=na)
V3 = {}
v3rows = rd(V3B)
for arm in ("arm1", "arm2"):
    d = {r["scenarioId"]: r for r in v3rows if r["arm"] == arm}
    V3[arm] = dict(lo=np.array([RISK[d[s]["riskLow"]] for s in SC30]), hi=np.array([RISK[d[s]["riskHigh"]] for s in SC30]),
                   dec=np.array([ACT[d[s]["decision"]] for s in SC30]), label={s: d[s] for s in SC30})
# the committed card_by_card v3 range (Arm 2) must equal the v3 baseline file
assert (np.array([r[0] for r in RNG["v3"]]) == V3["arm2"]["lo"]).all() and (np.array([r[1] for r in RNG["v3"]]) == V3["arm2"]["hi"]).all()

# ---------------------------------------------------------------- 1. agreement with the consensus
TAG = "set:" + ",".join(SC30)
I = with_point(30, boot_idx(30, TAG))


def measure(name, level, what, role):
    O = conf(level, CONS, I)
    und = (level < CONS)[I].mean(1); ov = (level > CONS)[I].mean(1)
    k = lambda t: "%s" % t
    return dict(model=name, level_used=what, n=30,
                qwk=summarize(qwk_O(O), name + what + " qwk"), ac2=summarize(ac2_O(O), name + what + " ac2"),
                exact=summarize(exact_O(O), name + what + " exact"), under=summarize(und, name + what + " under"),
                over=summarize(ov, name + what + " over"), tau=summarize(tau_b(level.astype(float), CONS.astype(float), I), name + what + " tau"),
                below_n=int((level < CONS).sum()), equal_n=int((level == CONS).sum()), above_n=int((level > CONS).sum()), role=role)


rows = []
v3 = V3["arm2"]
rows.append(measure("v3 (Arm 2)", v3["lo"], "lowest end", "reproduces the unanchored primary row"))
rows.append(measure("v3 (Arm 2)", v3["hi"], "upper end", "reproduces the unanchored secondary row"))
rows.append(measure("v3 (Arm 2)", v3["dec"], "decision (shared policy; v3 own)", "added here for the decision row"))
v2 = V2["arm2"]
rows.append(measure("v2 (reference) on v3 inputs (Arm 2)", v2["lo"], "lowest end of risk range", "post hoc exploratory"))
rows.append(measure("v2 (reference) on v3 inputs (Arm 2)", v2["hi"], "upper end of risk range", "post hoc exploratory"))
rows.append(measure("v2 (reference) on v3 inputs (Arm 2)", v2["shared"], "decision, shared policy (SPEC_v3 section 5)", "post hoc exploratory"))
rows.append(measure("v2 (reference) on v3 inputs (Arm 2)", v2["native"], "decision, own policy as level (E7: LOW=Very low ... CRITICAL=Very high)", "post hoc exploratory"))
# Arm 1 side check (v3 Arm 1 and v2 (reference) Arm 1)
v31 = V3["arm1"]; v21 = V2["arm1"]
rows.append(measure("v3 (Arm 1, side check)", v31["lo"], "lowest end", "side check"))
rows.append(measure("v2 (reference) on v3 inputs (Arm 1, side check)", v21["lo"], "lowest end of risk range", "side check; Arm 1 = Arm 2 for this model (D4.3 dropped)"))
rows.append(measure("v2 (reference) on v3 inputs (Arm 1, side check)", v21["native"], "decision, own policy as level (E7)", "side check"))

# reproduction check against the committed unanchored table (same resamples)
prim = {(r["model"], r["model_level_used"]): r for r in rd(PRIM)}
for nm, key, row in (("v3", "lowest end", rows[0]), ("v3", "upper end", rows[1]), ("v3 Arm 1 (side check)", "lowest end", rows[7])):
    ref = prim[(nm, key)]
    got = (fmt(row["qwk"]), fmt(row["ac2"]), fmt(row["exact"]), fmt(row["under"]), fmt(row["over"]), fmt(row["tau"]))
    exp = (ref["qwk_with_consensus"], ref["gwet_ac2"], ref["exact_agreement"], ref["model_below_consensus_(under_triage)"],
           ref["model_above_consensus_(over_triage)"], ref["kendall_tau_b"])
    assert got == exp, (nm, key, got, exp)

hdr = ["model", "model_level_used", "n_cards", "qwk_with_consensus_[95%_CI]", "gwet_ac2", "exact_agreement", "model_below_consensus_(share)",
       "model_above_consensus_(share)", "kendall_tau_b", "cards_below", "cards_equal", "cards_above", "role", "label"]
with open(os.path.join(OUT, "agreement_with_consensus_v2ref_and_v3.csv"), "w", newline="") as f:
    w = csv.writer(f); w.writerow(hdr)
    for r in rows:
        w.writerow([r["model"], r["level_used"], r["n"], fmt(r["qwk"]), fmt(r["ac2"]), fmt(r["exact"]), fmt(r["under"]), fmt(r["over"]), fmt(r["tau"]),
                    r["below_n"], r["equal_n"], r["above_n"], r["role"], LABEL])

# paired difference, v2 (reference) minus v3, lowest end, same resamples; descriptive only (no Holm, no test)
qv2 = qwk_O(conf(v2["lo"], CONS, I)); qv3 = qwk_O(conf(v3["lo"], CONS, I))
dif = summarize(qv2 - qv3, "paired v2ref minus v3 lowest end")
dif_ub = summarize(qwk_O(conf(v2["hi"], CONS, I)) - qwk_O(conf(v3["hi"], CONS, I)), "paired v2ref minus v3 upper end")
with open(os.path.join(OUT, "paired_difference_v2ref_minus_v3.csv"), "w", newline="") as f:
    w = csv.writer(f)
    w.writerow(["comparison", "difference_in_qwk_with_consensus_[95%_paired_bootstrap_CI]", "note", "label"])
    w.writerow(["v2 (reference) on v3 inputs minus v3, lowest end (Arm 2)", fmt(dif),
                "descriptive only: no Holm, no test claim; same resamples as the unanchored analysis (seed %d, B %d)" % (SEED, B), LABEL])
    w.writerow(["v2 (reference) on v3 inputs minus v3, upper end (Arm 2)", fmt(dif_ub), "descriptive only; extra, not requested", LABEL])

# counts: below / equal / above at the lowest end, and consensus inside the range
cnt = []
for nm in COLS:
    lo = np.array([r[0] for r in RNG[nm]]); hi = np.array([r[1] for r in RNG[nm]])
    cnt.append([nm, 30, int((lo < CONS).sum()), int((lo == CONS).sum()), int((lo > CONS).sum()), int(((lo <= CONS) & (CONS <= hi)).sum()), "from card_by_card CSV (Arm 2)"])
cnt.append(["v2 (reference) on v3 inputs, risk range", 30, int((v2["lo"] < CONS).sum()), int((v2["lo"] == CONS).sum()), int((v2["lo"] > CONS).sum()),
            int(((v2["lo"] <= CONS) & (CONS <= v2["hi"])).sum()), "Arm 2 (= Arm 1)"])
cnt.append(["v2 (reference) on v3 inputs, decision shared policy", 30, int((v2["shared"] < CONS).sum()), int((v2["shared"] == CONS).sum()), int((v2["shared"] > CONS).sum()),
            int((v2["shared"] == CONS).sum()), "point value: in range = equal"])
cnt.append(["v2 (reference) on v3 inputs, decision own policy (E7)", 30, int((v2["native"] < CONS).sum()), int((v2["native"] == CONS).sum()), int((v2["native"] > CONS).sum()),
            int((v2["native"] == CONS).sum()), "point value: in range = equal"])
own = {r["scenarioId"]: ACT[r["finalAction"].split(" ")[0]] for r in rd(R5OWN) if r["baselineMatch"] != "NOT_EVALUABLE"}
ix = [i for i, s in enumerate(SC30) if s in own]; ov = np.array([own[SC30[i]] for i in ix])
cnt.append(["v2 (reference), own Report 5 data (29 cards, S02 not evaluable)", 29, int((ov < CONS[ix]).sum()), int((ov == CONS[ix]).sum()), int((ov > CONS[ix]).sum()),
            int((ov == CONS[ix]).sum()), "point value; from experiment-results/nhi5-java-run"])
with open(os.path.join(OUT, "counts_below_equal_above_in_range.csv"), "w", newline="") as f:
    w = csv.writer(f); w.writerow(["model", "n_cards", "lowest_end_below_consensus", "lowest_end_equal", "lowest_end_above_consensus", "consensus_within_model_range", "source", "label"])
    for r in cnt: w.writerow(r + [LABEL])

# ---------------------------------------------------------------- 2. agreement with the Report 5 labels (both arms, both policies)
lab = []
for arm in ("arm1", "arm2"):
    n_nat = sum(jb[(arm, s)]["native_matches_label"] == "true" for s in SC30)
    n_sh = sum(jb[(arm, s)]["shared_matches_label"] == "true" for s in SC30)
    v3m = sum(V3[arm]["label"][s]["decision"] == jb[(arm, s)]["report5_label"] for s in SC30)
    lab.append([arm, "v2 (reference) on v3 inputs, own policy", n_nat, 30])
    lab.append([arm, "v2 (reference) on v3 inputs, shared policy", n_sh, 30])
    lab.append([arm, "v3 (existing run)", v3m, 30])
lab_lines = [[a, m, "%d/30" % k, "%.0f%%" % (100 * k / 30)] for a, m, k, n in lab]
with open(os.path.join(OUT, "label_agreement_report5_labels.csv"), "w", newline="") as f:
    w = csv.writer(f); w.writerow(["arm", "model_and_policy", "decision_equals_label", "share", "note", "label"])
    for r in lab_lines:
        w.writerow(r + ["labels were adjudicated on the Report 5 model; S02 now scored on these inputs; descriptive only; not validation", LABEL])

# ---------------------------------------------------------------- 3. Table 1-style side-by-side (Arm 2, all 30 cards)
def pct(k, n): return "%d%% (%d/%d)" % (int(100 * k / n + 0.5), k, n) if n else "n/a"


rr = rd(R5ROWS)


def six(model, arm="arm2"):
    rs = [r for r in rr if r["model"] == model and (r["arm"] == arm or model == "guide-based") and r["status"] == "T"]
    out = {}
    for cond in ("missing", "degraded", "incorrect"):
        t = [r for r in rs if r["condition"] == cond]
        pt = [r for r in t if r["baseLow"] == r["baseHigh"]]
        out[cond + "_point"] = (sum(r["categorySensitiveOrChanged"] == "true" for r in pt), len(pt))
        out[cond + "_cat"] = (sum(r["categorySensitiveOrChanged"] == "true" for r in t), len(t))
        up = sum(int(r["decisionDirection"]) > 0 for r in t); dn = sum(int(r["decisionDirection"]) < 0 for r in t)
        out[cond + "_dec"] = (up + dn, len(t), up, dn)
        if cond == "incorrect":
            u = [r for r in t if r["direction"].startswith("-")]; o = [r for r in t if r["direction"].startswith("+")]
            out["fr"] = (sum(int(r["pertLow"]) < int(r["baseLow"]) for r in u), len(u))
            out["ue"] = (sum(int(r["pertLow"]) > int(r["baseLow"]) for r in o), len(o))
    return out


S = {"v3": six("v3"), "NHIMG-based": six("guide-based"), "v1": six("v2"), "Equal-weight": six("weighted-average"),
     "Privilege only": six("privilege-only"), "Worst case": six("worst-case")}
# regression guard (restored 2026-12-05, P-083): the recount must reproduce these six-model figures on the 11-card behavior-recode inputs (before the recode: v3 missing_point (43, 60), incorrect_dec (33, 197, 9, 24); NHIMG missing_dec (24, 106) unchanged; worst case incorrect_dec (25, 197, 14, 11))
assert S["v3"]["missing_point"] == (32, 46) and S["v3"]["missing_dec"] == (32, 112, 3, 29), S["v3"]
assert S["v3"]["incorrect_cat"] == (45, 197) and S["v3"]["fr"] == (31, 99) and S["v3"]["ue"] == (14, 98) and S["v3"]["incorrect_dec"] == (32, 197, 9, 23)
assert S["v1"]["missing_point"] == (36, 47) and S["Equal-weight"]["incorrect_cat"] == (20, 197) and S["Privilege only"]["missing_point"] == (19, 22)
assert S["NHIMG-based"]["missing_dec"][:2] == (24, 106) and S["Worst case"]["incorrect_dec"] == (21, 197, 9, 12)

# v2 own data (reference column) from the saved long CSV
ref = {}
for r in rd(R5LONG):
    if r["model"] == "report5-reference": ref[r["measure"].strip()] = r


def refcell(m, dec=False):
    r = ref[m.strip()]
    s = pct(int(r["k"]), int(r["n"]))
    return s + (" (%s, %s)" % (r["up"], r["down"]) if dec else "")


# v2 (reference) on v3 inputs, from the Java rates file; recount independently from the Java rows file
rates = rd(JRATES)
jr = rd(JROWS)


def v2count(policy, arm="arm2"):
    rs = [r for r in jr if r["model"] == "v2ref-" + policy.lower() and r["arm"] == arm and r["status"] == "T"]
    out = {}
    for cond in ("missing", "degraded", "incorrect"):
        t = [r for r in rs if r["condition"] == cond]
        pt = [r for r in t if r["baseLow"] == r["baseHigh"]]
        out[cond + "_point"] = (sum(r["categorySensitiveOrChanged"] == "true" for r in pt), len(pt))
        out[cond + "_cat"] = (sum(r["categorySensitiveOrChanged"] == "true" for r in t), len(t))
        up = sum(int(r["decisionDirection"]) > 0 for r in t); dn = sum(int(r["decisionDirection"]) < 0 for r in t)
        out[cond + "_dec"] = (up + dn, len(t), up, dn)
        if cond == "incorrect":
            u = [r for r in t if r["direction"].startswith("-")]; o = [r for r in t if r["direction"].startswith("+")]
            out["fr"] = (sum(int(r["pertLow"]) < int(r["baseLow"]) for r in u), len(u))
            out["ue"] = (sum(int(r["pertLow"]) > int(r["baseLow"]) for r in o), len(o))
    return out


def jrate(policy, arm, measure):
    for r in rates:
        if r["policy"] == policy and r["arm"] == arm and r["card_set"] == "all" and r["measure"] == measure: return r
    raise KeyError(measure)


chk = ["LABEL: " + LABEL, ""]
bad = 0


def ck(name, a, b):
    global bad
    ok = a == b; bad += (not ok)
    chk.append("%s | python %s | java %s | %s" % (name, a, b, "ok" if ok else "MISMATCH"))


MAP = {"missing_point": "Missing: category-sensitive, point rows (baseline a single level)",
       "degraded_point": "Degraded: category-sensitive, point rows (baseline a single level)",
       "incorrect_cat": "Incorrect: category changed", "fr": "  of which under-reporting: false reassurance",
       "ue": "  of which over-reporting: unnecessary escalation"}
DEC = {"missing_dec": "Missing: decision changed (up, down)", "degraded_dec": "Degraded: decision changed (up, down)",
       "incorrect_dec": "Incorrect: decision changed (up, down)"}
V = {}
for pol in ("NATIVE", "SHARED"):
    V[pol] = v2count(pol)
    for arm in ("arm1", "arm2"):
        c = v2count(pol, arm)
        for key, m in MAP.items():
            if arm == "arm2": ck("rates %s %s" % (pol, key), c[key], (int(jrate(pol, arm, m)["k"]), int(jrate(pol, arm, m)["n"])))
        for key, m in DEC.items():
            r = jrate(pol, arm, m)
            if arm == "arm2": ck("rates %s %s" % (pol, key), c[key], (int(r["k"]), int(r["n"]), int(r["up"]), int(r["down"])))

ROWS_T1 = [("Missing, category-sensitive, point", "missing_point", "missing_point", False),
           ("Missing, decision changed (up, down)", "missing_dec", "missing_dec", True),
           ("Degraded, category-sensitive, point", "degraded_point", "degraded_point", False),
           ("Degraded, decision changed (up, down)", "degraded_dec", "degraded_dec", True),
           ("Incorrect, category changed", "incorrect_cat", "incorrect_cat", False),
           ("  of which false reassurance (under-reporting)", "fr", "fr", False),
           ("  of which unnecessary escalation (over-reporting)", "ue", "ue", False),
           ("Incorrect, decision changed (up, down)", "incorrect_dec", "incorrect_dec", True)]
REFMEAS = {"missing_point": "Missing: category-sensitive", "missing_dec": "Missing: decision changed (up, down)",
           "degraded_point": "Degraded: category-sensitive", "degraded_dec": "Degraded: decision changed (up, down)",
           "incorrect_cat": "Incorrect: category changed", "fr": "  of which under-reporting: false reassurance",
           "ue": "  of which over-reporting: unnecessary escalation", "incorrect_dec": "Incorrect: decision changed (up, down)"}


def cell(c, dec):
    if dec: return pct(c[0], c[1]) + " (%d, %d)" % (c[2], c[3])
    return pct(*c)


models = list(S)
t1 = []
header = ["Measure"] + models + ["v2 (reference, own data)", "v2 on v3 inputs, own policy", "v2 on v3 inputs, shared policy"]
for label, key, _, dec in ROWS_T1:
    line = [label]
    for m in models:
        if m == "Worst case" and key in ("missing_point", "degraded_point"): line.append("not applicable")
        elif m == "Worst case" and key == "degraded_dec": line.append("degenerate")
        elif m == "NHIMG-based" and key in ("missing_point", "degraded_point"):
            c = S[m][key]; line.append("%d/%d" % c)
        else: line.append(cell(S[m][key], dec))
    line.append(refcell(REFMEAS[key], dec))
    line.append(cell(V["NATIVE"][key], dec)); line.append(cell(V["SHARED"][key], dec))
    t1.append(line)
with open(os.path.join(OUT, "table1_style_side_by_side_arm2_all30.csv"), "w", newline="") as f:
    w = csv.writer(f); w.writerow(header)
    for l in t1: w.writerow(l)
md = ["# Table 1-style rows, Arm 2, all 30 cards (EXPLORATORY, post hoc; verification of model behaviour; not validation)", "",
      "| " + " | ".join(header) + " |", "|" + "---|" * len(header)] + ["| " + " | ".join(l) + " |" for l in t1]
md += ["", "Notes. Six-model columns and v2 (own data) are recounted from the saved 2026-11-14 run (the recount reproduces the paper's Table 1 figures, asserted in the script). "
       "v2 on v3 inputs: the v3 cell is perturbed, then translated (rule F17, F18). v3 D4.3 reaches no Report 5 signal, so its rows are not tested (9 per missing and degraded condition, 14 for incorrect, per arm); "
       "the 'tested rows' denominators are therefore 103 / 103 / 183 where other models have 112 / 112 / 197. Arm 1 and Arm 2 are identical for this model (the arms differ only in D4.3). "
       "Own policy: any uncertain signal gives INVESTIGATE (evidence gap), so removing or widening a signal on a complete card moves its action to INVESTIGATE (up from LOW or MONITOR_REMEDIATE, down from HIGH or CRITICAL) and leaves a gap card's action unchanged. "
       "Shared policy: SPEC_v3 section 5. MSE rows are not computed for v2 on v3 inputs. Own-data v2 column uses its own policy and 29 cards; it is a reference, not a comparison."]
open(os.path.join(OUT, "table1_style_side_by_side_arm2_all30.md"), "w").write("\n".join(md) + "\n")

# ---------------------------------------------------------------- 4. independent cross-checks of the Java translation and scoring
MATRIX = [["LOW", "MONITOR_REMEDIATE", "MONITOR_REMEDIATE", "INVESTIGATE", "INVESTIGATE"],
          ["MONITOR_REMEDIATE", "MONITOR_REMEDIATE", "INVESTIGATE", "INVESTIGATE", "HIGH"],
          ["MONITOR_REMEDIATE", "INVESTIGATE", "INVESTIGATE", "HIGH", "HIGH"],
          ["INVESTIGATE", "INVESTIGATE", "HIGH", "HIGH", "CRITICAL"],
          ["INVESTIGATE", "HIGH", "HIGH", "CRITICAL", "CRITICAL"]]
cells = rd(JCELLS)
by = {}
for r in cells: by.setdefault((r["arm"], r["card"]), []).append(r)
for (arm, card), cs in by.items():
    assert len(cs) == 18
    lo = {}; hi = {}; has = {}
    for r in cs:
        d = r["report5_signal"][:2]
        if r["report5_status"] == "NOT_APPLICABLE": continue
        has[d] = True
        if r["report5_status"] == "MISSING": l, h = 0, 100
        elif r["report5_status"] == "DEGRADED": l, h = int(r["interval_low"]), int(r["interval_high"])
        else: l, h = int(r["report5_score"]), int(r["report5_score"])
        lo[d] = max(lo.get(d, 0), l); hi[d] = max(hi.get(d, 0), h)
    Lmin = max(lo.get(d, 0) for d in ("D1", "D2", "D3", "D4", "D5")); Lmax = max(hi.get(d, 0) for d in ("D1", "D2", "D3", "D4", "D5"))
    Cmin = lo.get("D6", 0); Cmax = hi.get("D6", 0)
    sev = {"LOW": 0, "MONITOR_REMEDIATE": 1, "INVESTIGATE": 2, "HIGH": 3, "CRITICAL": 4}
    a = sev[MATRIX[Lmin // 25][Cmin // 25]]; b = sev[MATRIX[Lmax // 25][Cmax // 25]]
    j = jb[(arm, card)]
    ck("independent range %s %s" % (arm, card), (a, b), (int(j["lowest_level"]), int(j["upper_level"])))
    # translation rule check: D2.4 equals D1.2 cell; D3.4 equals D3.2 cell; D4.3 absent
    d = {r["report5_signal"]: r for r in cs}
    ck("D2.4 copies D1.2 %s %s" % (arm, card), (d["D2.4"]["report5_status"], d["D2.4"]["report5_score"], d["D2.4"]["interval_low"]),
       (d["D1.2"]["report5_status"], d["D1.2"]["report5_score"], d["D1.2"]["interval_low"]))
    ck("D3.4 copies D3.2 %s %s" % (arm, card), (d["D3.4"]["report5_status"], d["D3.4"]["report5_score"], d["D3.4"]["interval_low"]),
       (d["D3.2"]["report5_status"], d["D3.2"]["report5_score"], d["D3.2"]["interval_low"]))
    assert all(r["source_v3_signal"] != "D4.3" for r in cs)
ck("QWK v2 lowest end vectorised vs pure python", round(float(qv2[0]), 9), round(py_qwk([int(x) for x in v2["lo"]], [int(x) for x in CONS]), 9))
ck("QWK v3 lowest end vectorised vs pure python", round(float(qv3[0]), 9), round(py_qwk([int(x) for x in v3["lo"]], [int(x) for x in CONS]), 9))
ck("Arm 1 = Arm 2 for every card (v2 on v3 inputs)", True, all(jb[("arm1", s)]["lowest_level"] == jb[("arm2", s)]["lowest_level"] and jb[("arm1", s)]["upper_level"] == jb[("arm2", s)]["upper_level"]
                                                                  and jb[("arm1", s)]["native_decision"] == jb[("arm2", s)]["native_decision"] for s in SC30))
chk.append("TOTAL mismatches: %d" % bad)
open(os.path.join(OUT, "crosscheck_independent_python.txt"), "w").write("\n".join(chk) + "\n")

# ---------------------------------------------------------------- 5. own-data comparison at the output level (29 shared cards)
own_full = {r["scenarioId"]: r for r in rd(R5OWN)}
same_range = 0; same_native = 0; lines = []
for s in SC30:
    if s == "S02": continue
    o = own_full[s]; lvl = ACT[o["matrixOutput"]] if o["matrixOutput"] in ACT else None
    j = jb[("arm2", s)]
    sr = (int(j["lowest_level"]) == int(j["upper_level"]) == lvl)
    sn = ACT[o["finalAction"].split(" ")[0]] == ACT[j["native_decision"]]
    same_range += sr; same_native += sn
    lines.append([s, o["finalAction"], o["expectedAction"], j["lowest_level"] + "-" + j["upper_level"], j["native_decision"], j["shared_decision"], sr, sn])
with open(os.path.join(OUT, "own_data_vs_v3_input_output_level.csv"), "w", newline="") as f:
    w = csv.writer(f); w.writerow(["card", "report5_own_data_final_action", "report5_label", "v2ref_on_v3_inputs_range_levels", "v2ref_native_decision", "v2ref_shared_decision",
                                   "own_data_level_equals_v2ref_single_level", "own_data_action_equals_v2ref_native_decision"])
    w.writerows(lines)

facts = dict(label=LABEL, bootstrap=dict(B=B, seed=SEED, tag="set of all 30 cards (same resamples as the unanchored analysis)"),
             resamples_dropped_total=sum(d for _, d in DROPPED), resamples_dropped_by_statistic={w_: d for w_, d in DROPPED if d > 0},
             crosscheck_mismatches=bad,
             own_data_vs_v3_input_output_level=dict(cards=29, v2ref_single_level_equals_own_level=same_range, native_decision_equals_own_action=same_native),
             paired_lowest_end_v2ref_minus_v3=fmt(dif),
             inputs_sha256={os.path.relpath(x, ROOT): sha(x) for x in (CBC, PRIM, V3B, R5ROWS, R5LONG, R5OWN, JBASE, JCELLS, JROWS, JRATES)})
json.dump(facts, open(os.path.join(OUT, "facts.json"), "w"), indent=1)
print(LABEL)
print("crosscheck mismatches:", bad, "| resamples dropped:", facts["resamples_dropped_total"])
for r in rows: print("%-52s %-62s QWK %s | below %d eq %d above %d" % (r["model"], r["level_used"], fmt(r["qwk"]), r["below_n"], r["equal_n"], r["above_n"]))
print("paired v2ref minus v3, lowest end:", fmt(dif), "| upper end:", fmt(dif_ub))
print("own data vs v2ref on v3 inputs, output level:", facts["own_data_vs_v3_input_output_level"])
