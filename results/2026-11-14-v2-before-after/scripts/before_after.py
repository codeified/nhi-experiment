"""Before/after tables for the coding-rule-v2 recode (EXPLORATORY; verification of model behaviour, not validation).

Usage (repository root): python3 -I results/2026-11-14-v2-before-after/scripts/before_after.py
Reads saved folders only (no model is run). "Before" = the folders recorded on the old inputs; "after" = the
2026-11-14-v2-* folders on the new inputs. For the guide-based model, the shift rule also changed (Q67), so the guide-based
change rates are decomposed: before (old inputs, legacy rule) -> old inputs, Q67 rule (results/2026-11-14-v2-q67-rule-old-data)
-> after (new inputs, Q67 rule). Reviewers are labelled Expert A, Expert B and researcher only.
Writes CSVs into results/2026-11-14-v2-before-after/ and prints a counts summary.
"""
import csv
import json
import os
from collections import Counter, OrderedDict

R = "results/"
OUT = R + "2026-11-14-v2-before-after/"
OLD = {"three": R + "2026-11-11-three-model-first-pass/java/output/", "cov": R + "2026-11-13-coverage-completion/java/output/",
       "sw1": R + "2026-11-13-unknown-rule-swap/run1-v3-unknown-rule-nhimg/java/output/",
       "sw2": R + "2026-11-13-unknown-rule-swap/run2-nhimg-unknown-rule-v3/java/output/",
       "sw3": R + "2026-11-13-unknown-rule-swap-ns3-pairing/run3-v3-swap-vs-nhimg-NS3/java/output/",
       "v3": R + "2026-11-11-contract-reissue-s29/java/output/", "ea": R + "2026-11-14-expert-agreement-v2/output/",
       "ea_r": R + "2026-11-14-v2-expert-agreement/selfcheck_old_inputs/output/",
       "pat": R + "2026-11-14-pattern-tables-and-graphs/tables/",
       "r5": R + "2026-11-14-v2-report5-protocol-all-models/java/output-old-data-before/",
       "data": "docs/nhi-v3-reference/data/scenarios_v3_signals.json"}
NEW = {"three": R + "2026-11-14-v2-baselines/java/output/", "cov": R + "2026-11-14-v2-coverage-completion/java/output/",
       "sw1": R + "2026-11-14-v2-unknown-rule-swap/run1-v3-unknown-rule-nhimg/java/output/",
       "sw2": R + "2026-11-14-v2-unknown-rule-swap/run2-nhimg-unknown-rule-v3/java/output/",
       "sw3": R + "2026-11-14-v2-unknown-rule-swap/run3-v3-swap-vs-nhimg-NS3/java/output/",
       "v3": R + "2026-11-14-v2-v3-detail/java/output/", "ea": R + "2026-11-14-v2-expert-agreement/output/",
       "ea_r": R + "2026-11-14-v2-expert-agreement/output/",
       "pat": R + "2026-11-14-v2-pattern-tables/tables/",
       "r5": R + "2026-11-14-v2-report5-protocol-all-models/java/output/",
       "data": "docs/nhi-v3-reference/data/scenarios_v3_signals_v2.json"}
Q67OLD = R + "2026-11-14-v2-q67-rule-old-data/coverage/"
DEC = ["LOW", "MONITOR_REMEDIATE", "INVESTIGATE", "HIGH", "CRITICAL"]
counts = []   # (section, item, before, after, change)


def rd(p):
    with open(p, newline="", encoding="utf-8") as f:
        return list(csv.DictReader(f))


def wr(name, head, rows):
    with open(OUT + name, "w", newline="", encoding="utf-8") as f:
        w = csv.writer(f, lineterminator="\n")
        w.writerow(head)
        w.writerows(rows)


def cnt(section, item, b, a):
    try:
        ch = round(float(a) - float(b), 4)
    except (TypeError, ValueError):
        ch = "" if b == a else "changed"
    counts.append((section, item, b, a, ch))


# ------------------------------------------------------------------ 0. inputs
def provenance(path):
    d = json.load(open(path))["scenarios"]
    out = {}
    for arm in ("arm1", "arm2"):
        c = Counter(cell["prov"] for sc in d.values() for cell in sc[arm].values())
        comp = sorted(s for s, sc in d.items() if not any(x["prov"] in ("M", "R") for x in sc[arm].values()))
        out[arm] = (c, comp)
    return out


po, pn = provenance(OLD["data"]), provenance(NEW["data"])
for arm in ("arm1", "arm2"):
    for code in ("A", "S", "S0", "M", "R", "NA"):
        cnt("inputs " + arm, "cells " + code, po[arm][0][code], pn[arm][0][code])
    cnt("inputs " + arm, "evidenced cells (S + S0)", po[arm][0]["S"] + po[arm][0]["S0"], pn[arm][0]["S"] + pn[arm][0]["S0"])
    cnt("inputs " + arm, "complete cards", len(po[arm][1]), len(pn[arm][1]))
    cnt("inputs " + arm, "complete card ids", " ".join(po[arm][1]), " ".join(pn[arm][1]))


# ------------------------------------------------------------------ 1. baseline decisions per card, six models
def baselines(F):
    out = {}   # (model, arm) -> {card: (low, high, decision, gap)}
    for r in rd(F["three"] + "v3_baseline.csv"):
        out.setdefault(("v3", r["arm"]), {})[r["scenarioId"]] = (r["riskLow"], r["riskHigh"], r["decision"], r["evidenceGap"])
    for r in rd(F["three"] + "weighted_average_baseline.csv"):
        if r["weights"] == "equal-dimension":
            out.setdefault(("weighted-average", r["arm"]), {})[r["scenarioId"]] = (r["lowLevel"], r["highLevel"], r["decision"], r["evidenceGap"])
    for r in rd(F["three"] + "nhimg_baseline.csv"):
        if r["configuration"] == "primary":
            for arm in ("arm1", "arm2"):   # guide-based has no arms; listed under both for the table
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


bo, bn = baselines(OLD), baselines(NEW)
MODELS = ["v3", "guide-based", "v2", "weighted-average", "privilege-only", "worst-case"]
per_card, dist = [], []
for model in MODELS:
    for arm in ("arm1", "arm2"):
        o, n = bo[(model, arm)], bn[(model, arm)]
        assert len(o) == len(n) == 30, (model, arm)
        changed = [c for c in sorted(o) if o[c][2] != n[c][2]]
        up = [c for c in changed if DEC.index(n[c][2]) > DEC.index(o[c][2])]
        gap_o = sum(1 for c in o if o[c][3] == "true"); gap_n = sum(1 for c in n if n[c][3] == "true")
        for c in sorted(o):
            per_card.append([model, arm, c, o[c][0] + "-" + o[c][1], n[c][0] + "-" + n[c][1], o[c][2], n[c][2],
                             o[c][3], n[c][3], "yes" if o[c][2] != n[c][2] else "", "yes" if o[c][:2] != n[c][:2] else ""])
        do, dn = Counter(v[2] for v in o.values()), Counter(v[2] for v in n.values())
        dist.append([model, arm] + ["%d -> %d" % (do[d], dn[d]) for d in DEC] + ["%d -> %d" % (gap_o, gap_n) if model != "worst-case" else "NA",
                     len(changed), len(up), len(changed) - len(up), " ".join(changed)])
        cnt("baseline " + model + " " + arm, "cards whose decision changed (of 30)", 0, len(changed))
        if model != "worst-case":
            cnt("baseline " + model + " " + arm, "evidence-gap cards", gap_o, gap_n)
wr("baseline_decisions_per_card.csv", ["model", "arm", "scenarioId", "levelsBefore", "levelsAfter", "decisionBefore", "decisionAfter",
                                        "gapBefore", "gapAfter", "decisionChanged", "levelsChanged"], per_card)
wr("baseline_decision_distribution.csv", ["model", "arm"] + DEC + ["evidenceGaps", "cardsDecisionChanged", "up", "down", "cards"], dist)


# ------------------------------------------------------------------ 2. change rates (common protocol, T rows, unit ALL)
def summary(path):
    return {(r["model"], r["arm"], r["family"]): r for r in rd(path + "perturbation_summary.csv") if r["unit"] == "ALL"}


so, sn, sq = summary(OLD["cov"]), summary(NEW["cov"]), summary(Q67OLD)
rates = []
for k in sorted(set(so) | set(sn)):
    a, b, q = so.get(k), sn.get(k), sq.get(k)
    g = k[0] == "nhimg-based"
    rates.append(list(k) + [a["testsT"] if a else "", a["decisionChanged"] if a else "", a["decisionChangedRate"] if a else "",
                            (q["testsT"] + " / " + q["decisionChangedRate"]) if (g and q) else "",
                            b["testsT"] if b else "", b["decisionChanged"] if b else "", b["decisionChangedRate"] if b else "",
                            a["lowChangedRate"] if a else "", b["lowChangedRate"] if b else ""])
wr("change_rates_common_protocol.csv", ["model", "arm", "family", "testsT_before", "decisionChanged_before", "decisionChangedRate_before",
                                        "guide_old_inputs_Q67_rule_(testsT / rate)", "testsT_after", "decisionChanged_after",
                                        "decisionChangedRate_after", "lowChangedRate_before", "lowChangedRate_after"], rates)
for k in [("v3", "arm2", "F1"), ("v3", "arm1", "F1"), ("v2", "arm2", "F1"), ("weighted-average", "arm2", "F1"), ("v3", "arm2", "F2"),
          ("v3", "arm2", "F3a"), ("nhimg-based", "cards", "F1-N"), ("nhimg-based", "cards", "F4-N-b")]:
    if k in so and k in sn:
        cnt("change rate " + " ".join(k), "T rows", so[k]["testsT"], sn[k]["testsT"])
        cnt("change rate " + " ".join(k), "decision-change rate", so[k]["decisionChangedRate"], sn[k]["decisionChangedRate"])


# ------------------------------------------------------------------ 3. MSE
def mse(path):
    return {(r["model"], r["arm"], r["target"], r["rule"]): r for r in rd(path + "mse_counts.csv")}


mo, mn = mse(OLD["cov"]), mse(NEW["cov"])
mrows = []
for k in sorted(set(mo) | set(mn)):
    a, b = mo.get(k), mn.get(k)
    mrows.append(list(k) + [a["eligible"], b["eligible"], a["trivial"], b["trivial"], a["notAchievable"], b["notAchievable"],
                            a["solved"], b["solved"], a["minSizeMedian"], b["minSizeMedian"], a["selectableUnitsMean"], b["selectableUnitsMean"]])
    if k[3] == "evidence-only":
        cnt("MSE " + " ".join(k[:3]), "eligible (own no-gap cards)", a["eligible"], b["eligible"])
wr("mse_counts_before_after.csv", ["model", "arm", "target", "rule", "eligible_before", "eligible_after", "trivial_before", "trivial_after",
                                    "notAchievable_before", "notAchievable_after", "solved_before", "solved_after", "medianSize_before",
                                    "medianSize_after", "meanSelectable_before", "meanSelectable_after"], mrows)


# ------------------------------------------------------------------ 4. unknown-rule swap: cards whose output the swap changed
def v3rows(path):
    return {(r["arm"], r["scenarioId"]): (r["riskLow"], r["riskHigh"], r["decision"], r["evidenceGap"]) for r in rd(path + "v3_baseline.csv")}


def nhrows(path, cfg=None):
    out = {}
    for r in rd(path + "nhimg_baseline.csv"):
        if cfg is None or r["configuration"] == cfg:
            out[r["cardId"]] = (r["levelLow"], r["levelHigh"], r["decision"], r["evidenceGap"])
    return out


swap = []
for label, F in (("before", OLD), ("after", NEW)):
    base_v3, base_nh = v3rows(F["three"]), nhrows(F["three"], "primary")
    for run, key, which in (("run1 v3 floor", "sw1", "v3"), ("run2 guide U low 0", "sw2", "nh"), ("run3 v3 floor + guide N-S3", "sw3", "v3"),
                            ("run3 v3 floor + guide N-S3", "sw3", "nh")):
        if which == "v3":
            s = v3rows(F[key])
            for arm in ("arm1", "arm2"):
                ks = [k for k in base_v3 if k[0] == arm]
                lv = sum(1 for k in ks if s[k][:2] != base_v3[k][:2]); dc = sum(1 for k in ks if s[k][2] != base_v3[k][2])
                swap.append([label, run, "v3 " + arm, lv, dc])
        else:
            s = nhrows(F[key])
            lv = sum(1 for c in base_nh if s[c][:2] != base_nh[c][:2]); dc = sum(1 for c in base_nh if s[c][2] != base_nh[c][2])
            swap.append([label, run, "guide-based", lv, dc])
wr("swap_cards_changed_before_after.csv", ["state", "run", "model", "cardsLevelsChanged_vs_switch_off", "cardsDecisionChanged_vs_switch_off"], swap)
for i in range(len(swap) // 2):
    b, a = swap[i], swap[i + len(swap) // 2]
    cnt("swap " + b[1] + " " + b[2], "cards whose levels changed vs switch-off", b[3], a[3])
    cnt("swap " + b[1] + " " + b[2], "cards whose decision changed vs switch-off", b[4], a[4])


# ------------------------------------------------------------------ 5. expert agreement (reference: Expert A + Expert B, equal weight)
ea_o = {(r["model"], r["outcome"]): r for r in rd(OLD["ea"] + "model_vs_expert_consensus.csv")}
ea_n = {(r["model"], r["outcome"]): r for r in rd(NEW["ea"] + "model_vs_expert_consensus.csv")}
rr_o = {(r["model"], r["outcome"]): r for r in rd(OLD["ea_r"] + "model_vs_consensus_and_researcher.csv")}
rr_n = {(r["model"], r["outcome"]): r for r in rd(NEW["ea_r"] + "model_vs_consensus_and_researcher.csv")}
RCOL = "qwk_vs_researcher_(separate column; not part of the reference)"
earows = []
for k in ea_o:
    a, b = ea_o[k], ea_n[k]
    earows.append(list(k) + [a["qwk"], b["qwk"], a["exact_agreement"], b["exact_agreement"], rr_o[k][RCOL], rr_n[k][RCOL]])
    if k[1] == "risk level lowest end (primary)" and ("Arm 2" in k[0] or "NHIMG" in k[0]) and "appendix" not in k[0]:
        cnt("agreement " + k[0], "QWK risk lowest end vs Expert A+B consensus (point)", a["qwk"].split()[0], b["qwk"].split()[0])
wr("expert_agreement_before_after.csv", ["model", "outcome", "qwk_vs_expertAB_before", "qwk_vs_expertAB_after", "exact_vs_expertAB_before",
                                          "exact_vs_expertAB_after", "qwk_vs_researcher_before_(separate column)",
                                          "qwk_vs_researcher_after_(separate column)"], earows)


# ------------------------------------------------------------------ 6. pattern classes
def pat(path):
    return {(r["source"], r["arm"], r["view"], r["pattern"], r["rule"]): (r["class"], r["models"]) for r in rd(path + "pattern_classes_long.csv")}


pa, pb = pat(OLD["pat"]), pat(NEW["pat"])
prow = []
moved = Counter()
for k in sorted(set(pa) | set(pb)):
    a, b = pa.get(k, ("", "")), pb.get(k, ("", ""))
    prow.append(list(k) + [a[0], b[0], a[1], b[1], "yes" if a[0] != b[0] else ""])
    if a[0] != b[0]:
        moved[(k[2], k[4])] += 1
wr("pattern_classes_before_after.csv", ["source", "arm", "view", "pattern", "rule", "classBefore", "classAfter", "modelsBefore",
                                         "modelsAfter", "classChanged"], prow)
for (view, rule), n in sorted(moved.items()):
    cnt("pattern classes " + view + " / " + rule, "rows whose class changed", 0, n)
cnt("pattern classes", "rows compared", len(pa), len(pb))


# ------------------------------------------------------------------ 7. v3 detail (Report 5 protocol on v3's own resolved Arm 1 cards)
def v3sum(path):
    t = open(path + "v3_run_summary.txt").read().splitlines()
    return [l.strip() for l in t if l.strip().startswith(("missing", "degraded", "incorrect", "Step 3", "Priority floor", "Exact category"))]


for a, b in zip(v3sum(OLD["v3"]), v3sum(NEW["v3"])):
    cnt("v3 detail (SPEC_v3 section 8)", a.split("  ")[0][:40], a, b)


# ------------------------------------------------------------------ 8. Report 5 table (all 30 cards), same code, old vs new inputs
def r5(path):
    return {(r["measure"], r["model"], r["arm"], r["cardSet"]): r for r in rd(path + "report5_table_long.csv")}


ro, rn = r5(OLD["r5"]), r5(NEW["r5"])
r5rows = []
for k in sorted(set(ro) | set(rn)):
    a, b = ro.get(k), rn.get(k)
    if k[1] == "report5-reference": continue
    r5rows.append(list(k) + [a["k"] if a else "", a["n"] if a else "", a["rate"] if a else "", b["k"] if b else "", b["n"] if b else "",
                             b["rate"] if b else ""])
    if k[2] == "arm1" and k[3] == "all" and k[0] in ("Missing: category-sensitive", "Degraded: category-sensitive", "Incorrect: category changed"):
        cnt("Report 5 table arm1 all " + k[1], k[0], (a["k"] + "/" + a["n"]) if a else "", (b["k"] + "/" + b["n"]) if b else "")
wr("report5_table_before_after.csv", ["measure", "model", "arm", "cardSet", "k_before", "n_before", "rate_before", "k_after", "n_after", "rate_after"], r5rows)

wr("before_after_counts.csv", ["section", "item", "before", "after", "change"], counts)
for c in counts:
    print(" | ".join(str(x) for x in c))
