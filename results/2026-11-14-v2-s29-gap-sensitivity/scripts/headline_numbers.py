"""Headline numbers: primary (coding-rule-v2) vs S29-as-gap sensitivity (P-072). EXPLORATORY; verification of model
behaviour on S01-S30, not validation.

Run (repository root): python3 -I results/2026-11-14-v2-s29-gap-sensitivity/scripts/headline_numbers.py

Every headline number used in the deck slides eval-all, signal-story, learnings and v2-vs-v3 and in
docs/research/paper-results-discussion-draft.md section 10 is recomputed here by ONE function from the saved files,
for the primary folders and for the sensitivity folders. The "quoted" column is the figure as written in the deck or
draft; the script asserts that its primary recomputation equals the quoted figure (where a figure is quoted), so the
two columns are produced by the same code. Reads saved CSV/TXT files only; no model is run. Reviewers appear only as
Expert A + Expert B (consensus) and "researcher" (separate column); no name is read or written by this script.

Writes: results/2026-11-14-v2-s29-gap-sensitivity/comparison/headline_comparison.csv
"""
import csv
import json
import re
from collections import Counter

R = "results/"
X0 = R + "2026-11-14-v2-s29-gap-sensitivity/"
P = {"three": R + "2026-11-14-v2-baselines/java/output/", "cov": R + "2026-11-14-v2-coverage-completion/java/output/",
     "v3": R + "2026-11-14-v2-v3-detail/java/output/", "r5": R + "2026-11-14-v2-report5-protocol-all-models/java/output/",
     "ea": R + "2026-11-14-v2-expert-agreement/output/", "pat": R + "2026-11-14-v2-pattern-tables/tables/",
     "data": "docs/nhi-v3-reference/data/scenarios_v3_signals_v2.json"}
X = {"three": X0 + "baselines/java/output/", "cov": X0 + "coverage-completion/java/output/",
     "v3": X0 + "v3-detail/java/output/", "r5": X0 + "report5-protocol-all-models/java/output/",
     "ea": X0 + "expert-agreement/output/", "pat": X0 + "pattern-tables/tables/",
     "data": X0 + "inputs/scenarios_v3_signals_v2_s29gap.json"}
O = {"three": R + "2026-11-11-three-model-first-pass/java/output/", "cov": R + "2026-11-13-coverage-completion/java/output/",
     "data": "docs/nhi-v3-reference/data/scenarios_v3_signals.json"}
DEC = ["LOW", "MONITOR_REMEDIATE", "INVESTIGATE", "HIGH", "CRITICAL"]
MODELS = ["v3", "guide-based", "v2", "weighted-average", "privilege-only", "worst-case"]
NAME = {"v3": "v3", "guide-based": "guide-based", "v2": "v1 (code 'v2')", "weighted-average": "equal-weight average",
        "privilege-only": "privilege only", "worst-case": "worst case"}
_cache = {}


def rd(p):
    if p not in _cache:
        with open(p, newline="", encoding="utf-8") as f:
            _cache[p] = list(csv.DictReader(f))
    return _cache[p]


def frac(k, n):
    return "%d/%d" % (k, n)


# ----------------------------------------------------------------- baselines (same reader as before_after.py)
def baselines(F):
    out = {}
    for r in rd(F["three"] + "v3_baseline.csv"):
        out.setdefault(("v3", r["arm"]), {})[r["scenarioId"]] = (r["riskLow"], r["riskHigh"], r["decision"], r["evidenceGap"])
    for r in rd(F["three"] + "weighted_average_baseline.csv"):
        if r["weights"] == "equal-dimension":
            out.setdefault(("weighted-average", r["arm"]), {})[r["scenarioId"]] = (r["lowLevel"], r["highLevel"], r["decision"], r["evidenceGap"])
    for r in rd(F["three"] + "nhimg_baseline.csv"):
        if r["configuration"] == "primary":
            for arm in ("arm1", "arm2"):
                out.setdefault(("guide-based", arm), {})[r["cardId"]] = (r["levelLow"], r["levelHigh"], r["decision"], r["evidenceGap"])
    for r in rd(F["three"] + "b1_privilege_only.csv"):
        out.setdefault(("privilege-only", r["arm"]), {})[r["scenarioId"]] = (r["lowLevel"], r["highLevel"], r["decision"], r["evidenceGap"])
    for r in rd(F["three"] + "b3_worst_case.csv"):
        if r["variant"] == "B3":
            out.setdefault(("worst-case", r["arm"]), {})[r["scenarioId"]] = (r["level"], r["level"], r["decision"], "NA")
    for r in rd(F["cov"] + "v2_baseline.csv"):
        if r["configuration"] == "v2 crosswalk=X1 policy=SHARED(D-a)":
            out.setdefault(("v2", r["arm"]), {})[r["scenarioId"]] = (r["lowLevel"], r["highLevel"], r["decision"], r["evidenceGap"])
    return out


def inputs(F):
    d = json.load(open(F["data"]))["scenarios"]
    res = {}
    for arm in ("arm1", "arm2"):
        c = Counter(cell["prov"] for sc in d.values() for cell in sc[arm].values())
        comp = sorted(s for s, sc in d.items() if not any(x["prov"] in ("M", "R") for x in sc[arm].values()))
        res[arm] = (c, comp)
    return res, {s: sc["expected_action_report5"] for s, sc in d.items()}


def changed_vs_old(F, model, arm):
    o, n = baselines(O)[(model, arm)], baselines(F)[(model, arm)]
    ch = [c for c in sorted(o) if o[c][2] != n[c][2]]
    up = [c for c in ch if DEC.index(n[c][2]) > DEC.index(o[c][2])]
    return "%d (up %d, down %d: %s)" % (len(ch), len(up), len(ch) - len(up), " ".join(ch) if ch else "-")


def label_agreement(F, arm):
    _, lab = inputs(F)
    b = baselines(F)[("v3", arm)]
    return frac(sum(1 for c in b if b[c][2] == lab[c]), len(b))


# ----------------------------------------------------------------- Report 5 table (long file and rows)
def r5long(F, measure, model, arm="arm1", cs="all"):
    for r in rd(F["r5"] + "report5_table_long.csv"):
        if r["measure"] == measure and r["model"] == model and r["arm"] == arm and r["cardSet"] == cs:
            return r
    raise KeyError((measure, model, arm, cs))


def r5kn(F, measure, model, arm="arm1", cs="all", updown=False):
    r = r5long(F, measure, model, arm, cs)
    s = r["k"] + "/" + r["n"]
    if updown:
        s += " (%s, %s)" % (r["up"], r["down"])
    return s


R5M = {"miss": "Missing: category-sensitive", "missdec": "Missing: decision changed (up, down)",
       "deg": "Degraded: category-sensitive", "degdec": "Degraded: decision changed (up, down)",
       "inc": "Incorrect: category changed", "under": "of which under-reporting: false reassurance",
       "over": "of which over-reporting: unnecessary escalation", "incdec": "Incorrect: decision changed (up, down)",
       "res": "baseline: resolved (low level = high level)", "mpf": "MSE priority floor, evidence only",
       "mec": "MSE exact category, evidence only"}


def r5rows(F, model, cond, arm="arm1", pt=None):
    out = []
    if model == "guide-based":
        arm = "cards"   # guide-based has no arms; its rows carry arm "cards"
    for r in rd(F["r5"] + "report5_rows.csv"):
        if r["model"] == model and r["arm"] == arm and r["condition"] == cond and r["status"] == "T":
            if pt is None or (r["baseLow"] == r["baseHigh"]) == pt:
                out.append(r)
    return out


def pt_sens(F, model, cond):
    rows = r5rows(F, model, cond, pt=True)
    return frac(sum(1 for r in rows if r["categorySensitiveOrChanged"] == "true"), len(rows))


def pt_dec(F, model, cond):
    rows = r5rows(F, model, cond, pt=True)
    up = sum(1 for r in rows if r["decisionDirection"] == "1")
    dn = sum(1 for r in rows if r["decisionDirection"] == "-1")
    return "%d/%d (%d, %d)" % (up + dn, len(rows), up, dn)


def upmove_cards(F, model, cond):
    c = Counter(r["scenarioId"] for r in r5rows(F, model, cond) if r["decisionDirection"] == "1")
    return " ".join("%s %d" % kv for kv in sorted(c.items())) or "none"


def transitions(F, model, cond, top=4):
    c = Counter("%s>%s" % (r["baseDecision"], r["pertDecision"]) for r in r5rows(F, model, cond) if r["decisionDirection"] != "0")
    return "; ".join("%s %d" % kv for kv in sorted(c.items(), key=lambda kv: (-kv[1], kv[0]))[:top])


def dist(F, model, arm):
    b = baselines(F)[(model, arm)]
    c = Counter(v[2] for v in b.values())
    return "/".join(str(c[d]) for d in DEC)


def mse_line(F, model, which):
    r = r5long(F, R5M[which], model)
    m = re.search(r"mean ([0-9.]+|n/a)", r["note"] + " " + r.get("status", "")) if False else None
    return r["k"] + "/" + r["n"]


def mse_mean(F, model, which):
    md = open(F["r5"] + "report5_tables.md", encoding="utf-8").read()
    sec = md.split("## Arm 1 (primary), card set: all")[1].split("## ")[0]
    head = [h.strip() for h in [l for l in sec.splitlines() if l.startswith("| Measure")][0].strip("|").split("|")]
    line = [l for l in sec.splitlines() if l.startswith("| " + R5M[which] + " |")][0]
    cells = [c.strip() for c in line.strip("|").split("|")]
    col = {"v3": "v3", "guide-based": "guide-based", "v2": "v2", "weighted-average": "weighted-average",
           "privilege-only": "privilege-only", "worst-case": "worst-case"}[model]
    return cells[head.index(col)]


# ----------------------------------------------------------------- v3 detail
def v3summary(F):
    return open(F["v3"] + "v3_run_summary.txt", encoding="utf-8").read()


def v3step3(F, cond):
    m = re.search(r"^\s*%s\s+affected (\d+) of (\d+) .*?decision changed (\d+)" % cond, v3summary(F), re.M)
    return "%s/%s (dec %s)" % m.groups()


def v3eligible(F):
    m = re.search(r"Step 3 perturbation \(Arm 1, eligible scenarios (\d+)\)", v3summary(F))
    return m.group(1)


def v3mse(F, label):
    m = re.search(r"%s\s+achievable (\d+) of (\d+), average ([0-9.]+), median ([0-9.]+), range (\S+)" % re.escape(label), v3summary(F))
    return "%s/%s mean %s median %s range %s" % m.groups()


def influence(F):
    return {r["signal"]: r for r in rd(F["v3"] + "v3_influence_signals.csv")}


def sig(F, s):
    r = influence(F).get(s)
    if r is None:
        return "not tested"
    return "cards %s; %s/%s (m %s/%s, d %s/%s, i %s/%s)" % (r["evidencedScenarios"], r["totalDecisionChanged"], r["totalTests"],
                                                            r["missingDecisionChanged"], r["missingTests"], r["degradedDecisionChanged"],
                                                            r["degradedTests"], r["incorrectDecisionChanged"], r["incorrectTests"])


def sig_rank(F, n=4):
    rows = sorted(influence(F).values(), key=lambda r: int(r["rank"]))
    return ", ".join("%s (%s)" % (r["signal"], r["totalDecisionChanged"]) for r in rows[:n])


def sig_dim(F, prefix):
    rows = [r for r in influence(F).values() if r["signal"].startswith(prefix)]
    return frac(sum(int(r["totalDecisionChanged"]) for r in rows), sum(int(r["totalTests"]) for r in rows))


def sig_total(F):
    rows = influence(F).values()
    return frac(sum(int(r["totalDecisionChanged"]) for r in rows), sum(int(r["totalTests"]) for r in rows))


def essential(F, col):
    rows = sorted(influence(F).values(), key=lambda r: (-int(r[col]), r["signal"]))
    return ", ".join("%s %s" % (r["signal"], r[col]) for r in rows if int(r[col]) > 0)


def dimrm(F, d):
    for r in rd(F["v3"] + "v3_step2_dimension_summary.csv"):
        if r["dimension"] == d:
            return "range %s/%s, decision %s" % (r["rangeOpened"], r["tests"], r["decisionChanged"])


# ----------------------------------------------------------------- common protocol (coverage completion, T rows)
def covrows(F, model, arm, family):
    return [r for r in rd(F["cov"] + "perturbation_runs.csv")
            if r["model"] == model and r["arm"] == arm and r["family"] == family and r["status"] == "T"]


def f3a(F, model, arm):
    rows = covrows(F, model, arm, "F3a")
    hi = sum(1 for r in rows if r["highChanged"] == "true")
    gap = sum(1 for r in rows if r["gapOpened"] == "true")
    dc = [r for r in rows if r["decisionChanged"] == "true"]
    up = sum(1 for r in dc if r["decisionDirection"] == "1")
    gnd = sum(1 for r in rows if r["gapOpened"] == "true" and r["decisionChanged"] != "true")
    cards = Counter(r["scenarioId"] for r in dc)
    return "tests %d; upper raised %d; gap opened %d; decision changed %d (up %d); gap opened, decision unchanged %d; cards %s" % (
        len(rows), hi, gap, len(dc), up, gnd, " ".join("%s %d" % kv for kv in sorted(cards.items())) or "-")


def f3a_dec(F, model, arm):
    rows = covrows(F, model, arm, "F3a")
    return frac(sum(1 for r in rows if r["decisionChanged"] == "true"), len(rows))


def f3b(F, model, arm):
    rows = covrows(F, model, arm, "F3b")
    hi = sum(1 for r in rows if r["highChanged"] == "true")
    gap = sum(1 for r in rows if r["gapOpened"] == "true")
    dc = [r["scenarioId"] for r in rows if r["decisionChanged"] == "true"]
    return "cards %d; upper raised %d; gap opened %d; decision changed %d (%s)" % (len(rows), hi, gap, len(dc), " ".join(dc) if len(dc) <= 3 else "")


def summ(F, model, arm, family):
    for r in rd(F["cov"] + "perturbation_summary.csv"):
        if r["model"] == model and r["arm"] == arm and r["family"] == family and r["unit"] == "ALL":
            return "%s/%s" % (r["decisionChanged"], r["testsT"])


def guide_f3(F):
    rows = covrows(F, "nhimg-based", "cards", "F3-N-a")
    dc = [r for r in rows if r["decisionChanged"] == "true"]
    return "%d/%d (down %d)" % (len(dc), len(rows), sum(1 for r in dc if r["decisionDirection"] == "-1"))


# ----------------------------------------------------------------- patterns and expert agreement
def effect(F, arm, pattern_prefix, model):
    for r in rd(F["pat"] + "pattern_effects_by_model.csv"):
        if r["source"].startswith("primary") and r["arm"] == arm and r["pattern"].startswith(pattern_prefix) and r["model"] == model:
            return "%+.2f [%.2f, %.2f] n %s" % (float(r["effect"]), float(r["ci_lo"]), float(r["ci_hi"]), r["n_pairs_or_rows"])


EAM = {"v3": "v3 Arm 2", "v3a1": "v3 Arm 1", "guide-based": "NHIMG-based (first-pass AI codes)", "privilege-only": "B1 privilege-only Arm 2",
       "v2": "v2 X1/D-a Arm 2 (primary)", "weighted-average": "Weighted-average Arm 2", "worst-case": "B3 worst-case Arm 2"}
OUTC = {"low": "risk level lowest end (primary)", "up": "risk level upper end (sensitivity)", "dec": "decision (secondary)"}


def ea(F, model, outcome, col="qwk"):
    for r in rd(F["ea"] + "model_vs_expert_consensus.csv"):
        if r["model"] == EAM[model] and r["outcome"] == OUTC[outcome]:
            return r[col]


def ea_r(F, model):
    for r in rd(F["ea"] + "model_vs_consensus_and_researcher.csv"):
        if r["model"] == EAM[model] and r["outcome"] == OUTC["low"]:
            return r["qwk_vs_researcher_(separate column; not part of the reference)"]


def nei(F, model):
    for r in rd(F["ea"] + "evidence_gap_vs_expert_NEI.csv"):
        if r["model"] == EAM[model] and r["expert_rule"].startswith("all experts"):
            return r["cohen_kappa"]


def below_above(F, model):
    return "%s / %s" % (ea(F, model, "low", "model_below_consensus").split()[0], ea(F, model, "low", "model_above_consensus").split()[0])


def pt_cards(F, model):
    return r5kn(F, R5M["res"], model)


# ----------------------------------------------------------------- the headline list
H = []   # (id, used_in, statement, quoted, fn)


def h(i, used, stmt, quoted, fn):
    H.append((i, used, stmt, quoted, fn))


h("IN1", "learnings 5; draft 10.9", "Complete cards, Arm 1 / Arm 2", "7 / 3",
  lambda F: "%d / %d" % (len(inputs(F)[0]["arm1"][1]), len(inputs(F)[0]["arm2"][1])))
h("IN2", "signal-story; draft 10.6, 10.9", "Arm 1 assumed normal (A) of 510", "348/510", lambda F: frac(inputs(F)[0]["arm1"][0]["A"], 510))
h("IN3", "critique 1.1", "Evidenced cells (S + S0) per arm", "112", lambda F: str(inputs(F)[0]["arm1"][0]["S"] + inputs(F)[0]["arm1"][0]["S0"]))
for m in MODELS:
    for arm in ("arm1", "arm2"):
        q = {"v3": "1 (up 0, down 1: S29)"}.get(m) if True else None
        h("BL-%s-%s" % (m, arm), "draft 10.9; critique 3", "%s %s: cards whose baseline decision changed, old inputs -> this input" % (NAME[m], arm),
          None, lambda F, m=m, arm=arm: changed_vs_old(F, m, arm))
h("BL-gap-v3", "draft 10.9", "v3 evidence-gap cards Arm 1 / Arm 2 (old inputs 14 / 16)", "17 / 18",
  lambda F: "%d / %d" % tuple(sum(1 for v in baselines(F)[("v3", a)].values() if v[3] == "true") for a in ("arm1", "arm2")))
h("LA", "v2-vs-v3; draft 10.8, 10.9; critique 3", "v3 agreement with Report 5 labels, Arm 1 / Arm 2 (old inputs 21 / 20)", "20/30 / 19/30",
  lambda F: label_agreement(F, "arm1") + " / " + label_agreement(F, "arm2"))
h("S29-dec", "draft 10.9", "S29 v3 baseline, Arm 1 / Arm 2 (levels, decision)", None,
  lambda F: " / ".join("%s-%s %s gap %s" % baselines(F)[("v3", a)]["S29"] for a in ("arm1", "arm2")))
for m, q in (("v2", "3/10/17/0/0"), ("weighted-average", "2/14/14/0/0"), ("v3", None)):
    h("DIST-" + m, "draft 10.3", "%s Arm 1 baseline decisions LOW/MON/INV/HIGH/CRIT" % NAME[m], q, lambda F, m=m: dist(F, m, "arm1"))
QR = {"res": ["13/30", "3/30", "14/30", "16/30", "20/30", "30/30"],
      "miss": ["93/112", "98/106", "86/112", "59/112", "29/32", None],
      "missdec": ["38/112 (9, 29)", "24/106 (3, 21)", "38/112 (38, 0)", "24/112 (24, 0)", "12/32 (7, 5)", "35/112 (35, 0)"],
      "deg": ["73/112", "98/109", "58/112", "42/112", "27/32", None],
      "degdec": ["26/112 (3, 23)", "12/109 (0, 12)", "14/112 (14, 0)", "7/112 (7, 0)", "11/32 (6, 5)", "0/3 (0, 0)"],
      "inc": ["45/197", "31/167", "21/197", "20/197", "37/59", "29/197"],
      "under": ["31/99", "22/93", "9/99", "7/99", "13/30", "17/99"],
      "over": ["14/98", "9/74", "12/98", "13/98", "24/29", "12/98"],
      "incdec": ["35/197 (9, 26)", "16/167 (4, 12)", "24/197 (18, 6)", "20/197 (3, 17)", "36/59 (24, 12)", "29/197 (12, 17)"],
      "mpf": ["13/13", "3/3", "14/14", "16/16", "20/20", "30/30"],
      "mec": ["7/13", "3/3", "0/14", "0/16", "4/20", "23/30"]}
for key, qs in QR.items():
    for m, q in zip(MODELS, qs):
        if key in ("miss", "deg") and m == "worst-case":
            continue
        ud = key in ("missdec", "degdec", "incdec")
        h("R5-%s-%s" % (key, m), "eval-all; draft 10.1, 10.4", "Report 5 table Arm 1 all cards: %s, %s" % (R5M[key], NAME[m]), q,
          lambda F, key=key, m=m, ud=ud: r5kn(F, R5M[key], m, updown=ud))
QPT = {"miss": ["48/67", "6/14", "42/68", "24/77", "28/31"], "deg": ["28/67", "2/13", "14/68", "7/77", "26/31"]}
for key, qs in QPT.items():
    for m, q in zip(MODELS[:5], qs):
        cond = "missing" if key == "miss" else "degraded"
        h("R5pt-%s-%s" % (key, m), "eval-all; draft 10.1", "Report 5 table Arm 1, point-baseline rows: %s category-sensitive, %s" % (cond, NAME[m]), q,
          lambda F, m=m, cond=cond: pt_sens(F, m, cond))
QPTD = {"missing": ["29/67 (9, 20)", "4/14 (0, 4)", "38/68 (38, 0)", "24/77 (24, 0)", "12/31 (7, 5)"],
        "degraded": ["20/67 (3, 17)", "2/13 (0, 2)", "14/68 (14, 0)", "7/77 (7, 0)", "11/31 (6, 5)"]}
for cond, qs in QPTD.items():
    for m, q in zip(MODELS[:5], qs):
        h("R5ptdec-%s-%s" % (cond, m), "draft 10.1", "Report 5 table Arm 1, point-baseline rows: %s decision changed (up, down), %s" % (cond, NAME[m]), q,
          lambda F, m=m, cond=cond: pt_dec(F, m, cond))
for m, q in zip(MODELS, ["26/116", "2/21", "9/119", "7/132", "35/57", "29/197"]):
    h("R5ptinc-" + m, "draft 10.1", "Report 5 table Arm 1, point-baseline rows: incorrect category changed, %s" % NAME[m], q,
      lambda F, m=m: pt_sens(F, m, "incorrect"))
for m, q in zip(MODELS, ["13/13; mean 2.3846", "3/3; mean 1.3333", "14/14; mean 2.4286", "16/16; mean 2.4375", "20/20; mean 0.95", "30/30; mean 0"]):
    h("R5mpfmean-" + m, "eval-all", "MSE priority floor, evidence only (achievable; mean), %s" % NAME[m], q, lambda F, m=m: mse_mean(F, m, "mpf"))
for m, q in zip(MODELS, ["7/13; mean 3.1429", "3/3; mean 2.3333", "0/14; mean n/a", "0/16; mean n/a", "4/20; mean 1.25", "23/30; mean 0.3478"]):
    h("R5mecmean-" + m, "eval-all", "MSE exact category, evidence only (achievable; mean), %s" % NAME[m], q, lambda F, m=m: mse_mean(F, m, "mec"))
h("R5-v3-bycon", "draft 10.9; critique item 1", "v3 Arm 1 all cards: missing rows with a range baseline (sensitive by construction)", "45/112",
  lambda F: r5kn(F, "of which the baseline was already a range (sensitive by construction)", "v3"))
h("UP-v3-missing", "learnings (S29 box); draft 10.3", "v3 Arm 1 up-moves under missing evidence, by card", "S01 6 S29 3",
  lambda F: upmove_cards(F, "v3", "missing"))
h("UP-v3-degraded", "learnings (S29 box); draft 10.3", "v3 Arm 1 up-moves under degraded evidence, by card", "S01 2 S29 1",
  lambda F: upmove_cards(F, "v3", "degraded"))
h("TR-v3-missing", "draft 10.3", "v3 Arm 1 main transitions under missing evidence",
  "HIGH>INVESTIGATE 18; CRITICAL>HIGH 9; MONITOR_REMEDIATE>INVESTIGATE 9; CRITICAL>INVESTIGATE 2",
  lambda F: transitions(F, "v3", "missing"))
h("TR-wc-missing", "draft 10.3", "worst case Arm 1 main transitions under missing evidence", "HIGH>CRITICAL 19; MONITOR_REMEDIATE>HIGH 9; INVESTIGATE>HIGH 7",
  lambda F: transitions(F, "worst-case", "missing", 3))
h("TR-v1-missing", "draft 10.3", "v1 Arm 1 main transitions under missing evidence", "MONITOR_REMEDIATE>INVESTIGATE 27; LOW>INVESTIGATE 11",
  lambda F: transitions(F, "v2", "missing", 2))
h("TR-eq-missing", "draft 10.3", "equal-weight average Arm 1 main transitions under missing evidence", "MONITOR_REMEDIATE>INVESTIGATE 19; LOW>INVESTIGATE 5",
  lambda F: transitions(F, "weighted-average", "missing", 2))
h("TR-po-missing", "draft 10.3", "privilege only Arm 1 main transitions under missing evidence", None,
  lambda F: transitions(F, "privilege-only", "missing", 3))
h("V3-elig", "signal-story; draft 10.2, 10.5", "v3 own resolved Arm 1 cards (eligible)", "13", v3eligible)
for cond, q in (("missing", "48/67 (dec 29)"), ("degraded", "28/67 (dec 20)"), ("incorrect", "26/116 (dec 26)")):
    h("V3-" + cond, "draft 10.1, 10.8; critique 3", "v3 own-resolved Report 5 protocol, Arm 1: %s" % cond, q, lambda F, cond=cond: v3step3(F, cond))
for lab, q in (("Priority floor, evidence only", "13/13 mean 2.38 median 2.0 range 2-3"),
               ("Exact category, evidence only", "7/13 mean 3.14 median 3.0 range 3-4"),
               ("Exact category, assumption inclusive", "13/13 mean 8.46 median 4.0 range 3-15")):
    h("MSE-v3-" + lab.split(",")[0].replace(" ", "") + ("-AI" if "inclusive" in lab else ""), "learnings 3; draft 10.5",
      "v3 MSE %s" % lab, q, lambda F, lab=lab: v3mse(F, lab))
h("MSE-ess-pf", "draft 10.5", "v3 essential signals, priority floor, evidence only (cards)", "D6.1 7, D4.1 5, D4.3 3, D6.2 3",
  lambda F: essential(F, "essential_PRIORITY_FLOOR_EVIDENCE_ONLY"))
h("MSE-ess-ec", "draft 10.5", "v3 essential signals, exact category, evidence only (cards)", "D6.1 6, D4.1 4, D6.2 4, D4.3 3",
  lambda F: essential(F, "essential_EXACT_CATEGORY_EVIDENCE_ONLY"))
for s, q in (("D6.1", "cards 13; 21/48 (m 7/13, d 6/13, i 8/22)"), ("D4.1", "cards 11; 15/44 (m 5/11, d 5/11, i 5/22)"),
             ("D6.2", "cards 13; 10/50 (m 4/13, d 2/13, i 4/24)"), ("D4.3", "cards 5; 10/19 (m 4/5, d 3/5, i 3/9)"),
             ("D5.2", "cards 3; 4/12 (m 1/3, d 1/3, i 2/6)"), ("D5.1", "cards 2; 4/8 (m 1/2, d 1/2, i 2/4)"),
             ("D3.2", "cards 2; 3/8 (m 1/2, d 1/2, i 1/4)"), ("D4.2", "cards 4; 3/15 (m 1/4, d 1/4, i 1/7)"),
             ("D2.1", "cards 3; 2/10 (m 2/3, d 0/3, i 0/4)"), ("D2.3", "cards 1; 1/3 (m 1/1, d 0/1, i 0/1)"),
             ("D1.1", "cards 5; 1/16 (m 1/5, d 0/5, i 0/6)"), ("D1.3", "cards 1; 1/3 (m 1/1, d 0/1, i 0/1)")):
    h("SIG-" + s, "signal-story; draft 10.2", "v3 per-signal decision changes, %s" % s, q, lambda F, s=s: sig(F, s))
h("SIG-rank", "signal-story; v2-vs-v3; draft 10.2", "v3 signal count ranking (top 4)", "D6.1 (21), D4.1 (15), D6.2 (10), D4.3 (10)", lambda F: sig_rank(F))
h("SIG-total", "draft 10.2", "v3 per-signal totals (decision changes / tests)", "75/250", sig_total)
h("SIG-D6", "draft 10.2", "consequence dimension (D6) changes / tests", "31/98", lambda F: sig_dim(F, "D6"))
h("SIG-D4", "draft 10.2", "capability-and-gap dimension (D4) changes / tests", "28/78", lambda F: sig_dim(F, "D4"))
h("DIM-D6", "draft 10.2", "v3 whole-dimension removal, consequence (Arm 1, own resolved cards)", "range 13/13, decision 12", lambda F: dimrm(F, "D6"))
h("DIM-D4", "draft 10.2", "v3 whole-dimension removal, capability", "range 8/12, decision 8", lambda F: dimrm(F, "D4"))
h("F3a-v3-arm2", "learnings 4; draft 10.6, 10.9", "F3a assumed normal to missing, v3 Arm 2",
  "tests 331; upper raised 68; gap opened 50; decision changed 12 (up 12); gap opened, decision unchanged 38; cards S29 12",
  lambda F: f3a(F, "v3", "arm2"))
h("F3a-v3-arm1", "learnings (S29 box); draft 10.6", "F3a, v3 Arm 1",
  "tests 348; upper raised 69; gap opened 59; decision changed 21 (up 21); gap opened, decision unchanged 38; cards S01 9 S29 12",
  lambda F: f3a(F, "v3", "arm1"))
for m, q in (("weighted-average", "tests 331; upper raised 128; gap opened 43; decision changed 43"),
             ("v2", "tests 331; upper raised 184; gap opened 78; decision changed 72"),
             ("B1-privilege-only", "tests 27; upper raised 8; gap opened 8; decision changed 3"),
             ("B3-worst-case", "tests 331; upper raised 68; gap opened 0; decision changed 68")):
    h("F3a-" + m, "draft 10.6", "F3a, %s Arm 2" % m, q, lambda F, m=m: f3a(F, m, "arm2"))
h("F3b-v3-arm2", "draft 10.6", "all assumed-normal cells at once (F3b), v3 Arm 2", "cards 30; upper raised 7; gap opened 5; decision changed 1 (S29)",
  lambda F: f3b(F, "v3", "arm2"))
h("F3b-v3-arm1", "draft 10.6", "F3b, v3 Arm 1 decision changes", "decision changed 2 (S01 S29)", lambda F: f3b(F, "v3", "arm1"))
h("F3b-eq-arm2", "draft 10.6", "F3b, equal-weight average Arm 2 decision changes", "decision changed 16", lambda F: f3b(F, "weighted-average", "arm2"))
h("F3b-v1-arm2", "draft 10.6", "F3b, v1 Arm 2 decision changes", "decision changed 9", lambda F: f3b(F, "v2", "arm2"))
h("F3-guide", "draft 10.6", "guide-based unknown to low point (F3-N-a), decisions changed", "18/110 (down 18)", guide_f3)
for k, q in ((("v3", "arm2", "F1"), "32/112"), (("v3", "arm2", "F3a"), "12/331"), (("weighted-average", "arm2", "F2"), "75/177"),
             (("v2", "arm2", "F2"), "42/177"), (("nhimg-based", "cards", "F1-N"), "24/106"), (("nhimg-based", "cards", "F4-N-b"), "16/167")):
    h("CP-" + "-".join(k), "draft 10.9; critique 1.3", "common protocol T-only decision changes, %s" % " ".join(k), q, lambda F, k=k: summ(F, *k))
for m, q in (("v3", "+0.25 [0.06, 0.46] n 63"), ("weighted average", "-0.10 [-0.28, 0.10] n 63"), ("v2", "-0.11 [-0.32, 0.11] n 63"),
             ("guide-based", "+0.10 [-0.04, 0.24] n 52"), ("privilege only (reference)", "-0.05 [-0.32, 0.21] n 20"),
             ("worst case (reference)", "+0.02 [-0.14, 0.18] n 63")):
    h("G6-arm2-" + m, "draft 10.4", "claim 6 under minus over (F4-dim), Arm 2, %s" % m, q, lambda F, m=m: effect(F, "arm2", "G6", m))
h("G6-arm1-v3", "draft 10.4", "claim 6, Arm 1, v3", "+0.30 [0.10, 0.50] n 63", lambda F: effect(F, "arm1", "G6", "v3"))
for m, q in (("v2", "+0.07 [-0.06, 0.20] n 135"), ("v3", "+0.25 [0.13, 0.37] n 135"), ("weighted average", "+0.33 [0.15, 0.51] n 135")):
    h("G5-arm2-" + m, "draft 10.9", "claim 5 removal minus shift (G5), Arm 2, %s" % m, q, lambda F, m=m: effect(F, "arm2", "G5", m))
for m, ql in (("v3", ("0.94 [0.87 to 0.99]", "0.80 [0.35 to 0.92]", "0.89 [0.72 to 0.98]")),
              ("guide-based", ("0.49 [0.21 to 0.71]", "0.66 [0.24 to 0.87]", "0.22 [-0.10 to 0.51]")),
              ("privilege-only", ("0.50 [0.22 to 0.70]", "0.29 [-0.13 to 0.65]", "0.47 [0.14 to 0.69]")),
              ("v2", ("0.18 [0.09 to 0.27]", "0.12 [-0.02 to 0.26]", "0.09 [-0.20 to 0.32]")),
              ("weighted-average", ("0.15 [0.09 to 0.22]", "0.05 [0.00 to 0.11]", "-0.03 [-0.25 to 0.18]")),
              ("worst-case", ("0.11 [-0.07 to 0.33]", "0.80 [0.35 to 0.92]", "0.22 [-0.06 to 0.48]")),
              ("v3a1", ("0.94", "0.84 [0.35 to 0.96]", "0.92 [0.77 to 1.00]"))):
    for oc, q in zip(("low", "up", "dec"), ql):
        h("EA-%s-%s" % (m, oc), "draft 10.7, 10.9; critique 1.5", "QWK vs Expert A + B consensus, %s, %s" % (EAM[m], OUTC[oc]),
          q if "[" in q else None, lambda F, m=m, oc=oc: ea(F, m, oc))
for m, q in (("v3", "0.86"), ("worst-case", "0.38")):
    h("EAx-" + m, "draft 10.9", "exact agreement, lowest end, %s" % EAM[m], q, lambda F, m=m: ea(F, m, "low", "exact_agreement").split()[0])
for m, q in (("v3", "0.65 [0.36 to 0.92]"), ("weighted-average", "0.66 [0.36 to 0.93]"), ("v2", "0.58 [0.27 to 0.86]"),
             ("privilege-only", "0.44 [0.10 to 0.73]"), ("guide-based", "-0.06 [-0.28 to 0.17]")):
    h("NEI-" + m, "draft 10.7", "gap flag vs experts' 'not enough information' (kappa, primary rule), %s" % EAM[m], q, lambda F, m=m: nei(F, m))
h("EA-researcher-v3", "draft 10.7", "v3 Arm 2 lowest end vs researcher (separate column)", "0.79 [0.57 to 0.95]", lambda F: ea_r(F, "v3"))
for m, q in (("v3", "0.07 / 0.07"), ("guide-based", "0.45 / 0.14"), ("v2", "0.97 / 0.00"), ("weighted-average", "1.00 / 0.00"),
             ("privilege-only", "0.69 / 0.10"), ("worst-case", "0.00 / 0.62")):
    h("BA-" + m, "draft 10.3", "share of cards below / above consensus (lowest end, Arm 2), %s" % NAME[m], q, lambda F, m=m: below_above(F, m))


def norm(s):
    return re.sub(r"\s+", " ", s.replace(" to ", ", ").strip()) if s is not None else None


# Quoted figures that differ from the saved file for a stated reason (reported, not hidden)
QUOTE_NOTES = {"G5-arm2-v2": "draft 10.9 gives the lower bound -0.06; pattern_effects_by_model.csv has -0.0652 (rounds to -0.07); "
                             "-0.06 matches the critic's own bootstrap range (-0.067 to -0.064), not the saved file"}
rows, bad = [], []
for i, used, stmt, quoted, fn in H:
    p, x = fn(P), fn(X)
    if quoted is not None and i in QUOTE_NOTES:
        bad.append((i, quoted, p, "known: " + QUOTE_NOTES[i]))
    elif quoted is not None:
        okq = norm(quoted) == norm(p) or norm(quoted) in norm(p) or norm(p).startswith(norm(quoted))
        if not okq:
            bad.append((i, quoted, p))
    rows.append([i, used, stmt, quoted if quoted is not None else "", p, x, "yes" if p != x else ""])
with open(X0 + "comparison/headline_comparison.csv", "w", newline="", encoding="utf-8") as f:
    w = csv.writer(f, lineterminator="\n")
    w.writerow(["id", "used_in", "statement", "quoted_in_deck_or_draft", "primary_v2_recomputed", "s29_as_gap", "changed"])
    w.writerows(rows)
for r in rows:
    print(" | ".join(r))
print("\nheadline items: %d; changed: %d" % (len(rows), sum(1 for r in rows if r[6])))
print("quoted vs primary recomputation, not equal: %d (known and explained: %d)" % (len(bad), sum(1 for b in bad if len(b) == 4)))
for b in bad:
    print("  QUOTE CHECK", b)
