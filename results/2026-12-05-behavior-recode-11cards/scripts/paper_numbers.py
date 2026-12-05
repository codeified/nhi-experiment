"""Paper-reported figures recomputed from saved outputs: before (committed coding-rule-v2 runs) vs after (this behavior recode).
POST HOC, exploratory, verification not validation. Writes paper_numbers_before_after.csv. Run from the repository root."""
import csv, json, collections, re, sys
R = "results/2026-12-05-behavior-recode-11cards/"
OLD = {"base": "results/2026-11-14-v2-baselines/java/output/", "cov": "results/2026-11-14-v2-coverage-completion/java/output/",
       "r5": "results/2026-11-14-v2-report5-protocol-all-models/java/output/", "data": R + "before_inputs/scenarios_v3_signals_v2_pre-2026-12-05.json",
       "a2m": "results/2026-11-29-v2-on-v3-inputs-mse-a2m/java/output/", "v2v3": "results/2026-11-28-v2-on-v3-inputs/java/output/",
       "fl": "results/2026-11-27-incident-pattern-floor-check/", "una": "results/2026-11-26-unanchored-expert-agreement/output/"}
NEW = {"base": R + "baselines/java/output/", "cov": R + "coverage-completion/java/output/", "r5": R + "report5-protocol-all-models/java/output/",
       "data": "docs/nhi-v3-reference/data/scenarios_v3_signals_v2.json", "a2m": R + "v2-on-v3-inputs-mse-a2m/java/output/",
       "v2v3": R + "v2-on-v3-inputs/java/output/", "fl": R + "incident-pattern-floor-check/", "una": R + "unanchored-expert-agreement/output/"}
rd = lambda p: list(csv.DictReader(open(p, encoding="utf-8")))
out = []
def add(group, item, f):
    try:
        o, n = f(OLD), f(NEW)
    except Exception as e:
        o, n = "ERR", repr(e)
    out.append((group, item, str(o), str(n), "CHANGED" if o != n else "same"))

# --- inputs (Table IV)
def counts(P, arm):
    d = json.load(open(P["data"])); c = collections.Counter(x["prov"] for s in d["scenarios"].values() for x in s[arm].values())
    return " ".join("%s %d" % (k, c[k]) for k in ("A", "S", "S0", "M", "R", "NA"))
add("Table IV inputs", "Arm 2 provenance counts (A S S0 M R NA)", lambda P: counts(P, "arm2"))
add("Table IV inputs", "Arm 1 provenance counts", lambda P: counts(P, "arm1"))
# --- baselines
def v3b(P):
    r = [x for x in rd(P["base"] + "v3_baseline.csv") if x["arm"] == "arm2"]
    dec = collections.Counter(x["decision"] for x in r); gap = [x for x in r if x["evidenceGap"] == "true"]
    return "resolved %d; decisions %s; flagged %d (at HIGH %d)" % (sum(x["riskLow"] == x["riskHigh"] for x in r), dict(sorted(dec.items())), len(gap), sum(x["decision"] == "HIGH" for x in gap))
add("Baseline (V-A)", "v3 Arm 2", v3b)
for fam, col in (("weighted-average (equal-dimension)", None),):
    pass
def wab(P):
    r = [x for x in rd(P["base"] + "weighted_average_baseline.csv") if x["arm"] == "arm2" and x["weights"] == "equal-dimension"]
    return "resolved %d; decisions %s; max level high end %s" % (sum(x["lowLevel"] == x["highLevel"] for x in r), dict(sorted(collections.Counter(x["decision"] for x in r).items())), max(int(x["highLevel"]) for x in r))
add("Baseline (V-A)", "equal-weight average Arm 2", wab)
def b1(P):
    r = [x for x in rd(P["base"] + "b1_privilege_only.csv") if x["arm"] == "arm2"]
    return "resolved %d; decisions %s" % (sum(x["lowLevel"] == x["highLevel"] for x in r), dict(sorted(collections.Counter(x["decision"] for x in r).items())))
add("Baseline (V-A)", "privilege only Arm 2", b1)
def b3(P):
    r = [x for x in rd(P["base"] + "b3_worst_case.csv") if x["arm"] == "arm2" and x["variant"] == "B3"]
    return "decisions %s" % dict(sorted(collections.Counter(x["decision"] for x in r).items()))
add("Baseline (V-A)", "worst case Arm 2", b3)
def v1b(P):
    r = [x for x in rd(P["cov"] + "v2_baseline.csv") if x["arm"] == "arm2" and x["configuration"].startswith("v2 crosswalk=X1 policy=SHARED")]
    return "resolved %d; decisions %s; flagged %d" % (sum(x["lowLevel"] == x["highLevel"] for x in r), dict(sorted(collections.Counter(x["decision"] for x in r).items())), sum(x["evidenceGap"] == "true" for x in r))
add("Baseline (V-A)", "v1 (code v2, X1, shared) Arm 2", v1b)
def ng(P):
    r = [x for x in rd(P["base"] + "nhimg_baseline.csv") if x["configuration"] == "primary"]
    return "resolved %d; decisions %s" % (sum(x["levelLow"] == x["levelHigh"] for x in r), dict(sorted(collections.Counter(x["decision"] for x in r).items())))
add("Baseline (V-A)", "NHIMG-based primary", ng)
# --- Table IX/X rates (coverage, common protocol, Arm 2, unit ALL, T rows)
NFAM = {"F1": "F1-N", "F4a": "F4-N-a", "F4b": "F4-N-b", "F3a": "F3-N-a", "F3b": "F3-N-b"}
def summ(P, model, fam, arm="arm2"):
    if model == "nhimg-based": fam = NFAM[fam]
    for x in rd(P["cov"] + "perturbation_summary.csv"):
        if x["model"] == model and x["family"] == fam and x["unit"] == "ALL" and x["arm"] == arm: return x
for model, arm in (("v3", "arm2"), ("nhimg-based", "cards"), ("v2", "arm2"), ("weighted-average", "arm2"), ("B1-privilege-only", "arm2"), ("B3-worst-case", "arm2")):
    for fam, lab in (("F1", "Missing"), ("F4a", "Blurred (+/-25 degrade)"), ("F4b", "Wrong value"), ("F3a", "Assumed normal to missing, one at a time"), ("F3b", "Assumed normal to missing, all at once")):
        add("Table IX/XII decision changed", "%s %s: T, changed, up, down" % (model, lab),
            lambda P, model=model, fam=fam, arm=arm: (lambda x: "%s tests, %s changed (%.1f%%), up %s, down %s" % (x["testsT"], x["decisionChanged"], 100 * float(x["decisionChangedRate"]) if x["decisionChangedRate"][0].isdigit() else -1, x["up"], x["down"]))(summ(P, model, fam, arm)))
# Table X main moves for v3 Missing
def moves(P, model="v3", arm="arm2"):
    c = collections.Counter(); s17 = 0
    for x in rd(P["cov"] + "perturbation_runs.csv"):
        if x["model"] == model and x["arm"] == arm and x["family"] == "F1" and x["status"] == "T" and x["unit"] != "ALL" and x["decisionChanged"] == "true":
            c[x["baseDecision"] + ">" + x["pertDecision"]] += 1; s17 += x["scenarioId"] == "S17"
    return "%s; S17 %d" % (dict(sorted(c.items(), key=lambda kv: -kv[1])), s17)
add("Table X moves", "v3 Missing main moves (Arm 2)", moves)
for m in ("weighted-average", "B3-worst-case", "B1-privilege-only", "v2"):
    add("Table X moves", m + " Missing main moves", lambda P, m=m: moves(P, m, "arm2"))
def upperkept(P):
    r = [x for x in rd(P["cov"] + "perturbation_runs.csv") if x["model"] == "v3" and x["arm"] == "arm2" and x["family"] == "F1" and x["status"] == "T" and x["decisionChanged"] == "true" and int(x["decisionDirection"]) < 0]
    return "down moves %d; upper level kept %d" % (len(r), sum(x["highChanged"] == "false" for x in r))
add("Table X moves", "v3 Missing: down moves and upper level kept", upperkept)
# Table XI per signal (Arm 2, v3 resolved cards, F1+F4a+F4b)
def persig(P):
    r = [x for x in rd(P["cov"] + "perturbation_runs.csv") if x["model"] == "v3" and x["arm"] == "arm2" and x["status"] == "T" and x["family"] in ("F1", "F4a", "F4b")]
    res = {x["scenarioId"] for x in r if x["baseLow"] == x["baseHigh"]}
    s = [x for x in r if x["scenarioId"] in res and x["unit"] != "ALL"]
    return len(res), s
add("Table XI per signal", "v3 resolved cards (Arm 2)", lambda P: persig(P)[0])
add("Table XI per signal", "v3 total decision changes / tests", lambda P: "%d/%d" % (sum(x["decisionChanged"] == "true" for x in persig(P)[1]), len(persig(P)[1])))
for sig in ("D6.1", "D4.1", "D6.2", "D4.3", "D5.2", "D4.2", "D1.1", "D1.2", "D1.3", "D2.1", "D2.2", "D2.3", "D3.1", "D3.2", "D3.3", "D5.1", "D5.3", "D6.1"):
    for fam, lab in (("F1", "Miss."), ("F4a", "Blur."), ("F4b", "Wrong"), (None, "Total")):
        add("Table XI per signal", "%s %s (changed/tests; cards)" % (sig, lab), lambda P, sig=sig, fam=fam: (lambda s: "%d/%d; %d cards" % (sum(x["decisionChanged"] == "true" for x in s), len(s), len({x["scenarioId"] for x in s})))([x for x in persig(P)[1] if x["cell"] == sig and (fam is None or x["family"] == fam)]))
for d, lab in (("D6", "consequence"), ("D4", "capability"), ("D1", "credential")):
    add("Table XI per signal", "category %s: changed/tests" % lab, lambda P, d=d: (lambda s: "%d/%d" % (sum(x["decisionChanged"] == "true" for x in s), len(s)))([x for x in persig(P)[1] if x["cell"].startswith(d + ".")]))
# --- MSE (coverage, Arm 2)
def mse(P, model, target, rule="evidence-only", arm="arm2"):
    c = [x for x in rd(P["cov"] + "mse_cards.csv") if x["model"] == model and x["arm"] == arm and x["target"] == target and x["rule"] == rule]
    el = [x for x in c if x["status"] != "INELIGIBLE_GAP"]; so = [x for x in c if x["status"] == "SOLVED"]
    sz = [int(x["minimumSize"]) for x in so]
    return "eligible %d, solved %d, mean size %.2f, range %s-%s" % (len(el), len(so), sum(sz) / len(sz) if sz else float("nan"), min(sz) if sz else "-", max(sz) if sz else "-")
for model in ("v3", "weighted-average", "v2", "B1-privilege-only", "B3-worst-case"):
    for target in ("priority-floor", "exact-category"):
        for rule in ("evidence-only", "assumption-inclusive"):
            add("MSE (Arm 2)", "%s %s %s" % (model, target, rule), lambda P, model=model, target=target, rule=rule: mse(P, model, target, rule))
def v3groups(P):
    c = [x for x in rd(P["cov"] + "mse_cards.csv") if x["model"] == "v3" and x["arm"] == "arm2" and x["target"] == "priority-floor" and x["rule"] == "evidence-only" and x["status"] == "SOLVED"]
    cons = sum("D6" in x["appearingGroups"] for x in c); cap = sum("D4" in x["appearingGroups"] for x in c)
    return "cards %d; consequence in a minimum set on %d; capability on %d; D6.1 essential on %d; D4.1 essential on %d" % (len(c), cons, cap, sum("D6.1" in x["essentialUnits"].split() for x in c), sum("D4.1" in x["essentialUnits"].split() for x in c))
add("MSE (Arm 2)", "v3 priority floor: groups and essential signals", v3groups)
def decheld(P):
    r = rd(P["cov"] + "mse_cards.csv"); return len([x for x in r if x["model"] == "v3" and x["arm"] == "arm2" and x["target"] == "exact-category" and x["rule"] == "evidence-only" and x["status"] == "NOT_ACHIEVABLE"])
add("MSE (Arm 2)", "v3 exact category evidence only: not achievable cards", lambda P: " ".join(sorted(x["scenarioId"] for x in rd(P["cov"] + "mse_cards.csv") if x["model"] == "v3" and x["arm"] == "arm2" and x["target"] == "exact-category" and x["rule"] == "evidence-only" and x["status"] == "NOT_ACHIEVABLE")))
# --- Report 5 table (Arm 1 primary table; Table IX columns "Range opens", "Wrong")
def r5six(P):
    return None
# --- v2 on v3 inputs
def v2same(P):
    r = [x for x in rd(P["cov"] + "v2_baseline.csv") if x["arm"] == "arm2" and x["configuration"].startswith("v2 crosswalk=X1 policy=SHARED")]
    return None
def a2m(P, pol, arm, fam):
    for x in rd(P["a2m"] + "v2ref_a2m_summary.csv"):
        if x["policy"] == pol and x["arm"] == arm and x["family"] == fam: return "tests %s, upperRaised %s (%.1f%%), gapOpened %s (%.1f%%), decisionChanged %s (%.1f%%)" % (x["testsT"], x["upperRaised"], 100 * float(x["upperRaisedRate"]), x["gapOpened"], 100 * float(x["gapOpenedRate"]), x["decisionChanged"], 100 * float(x["decisionChangedRate"]))
for pol in ("shared", "native"):
    for fam in ("F3a", "F3b"):
        add("v2 (ref) on v3 inputs: assumed normal to missing", "%s Arm 2 %s" % (pol, fam), lambda P, pol=pol, fam=fam: a2m(P, pol, "arm2", fam))
def v2mse(P):
    r = rd(P["a2m"] + "v2ref_mse_counts.csv"); return "; ".join("%s %s: eligible %s solved %s mean %s" % (x["target"], x["rule"], x["eligible"], x["solved"], x["minSizeMean"]) for x in r if x["arm"] == "arm2")
add("v2 (ref) on v3 inputs: MSE", "Arm 2", v2mse)
def v2agree(P):
    r = rd(P["v2v3"] + "v2ref_baseline_both_arms.csv"); return None
def v2rates(P, pol, arm, cs, meas):
    for x in rd(P["v2v3"] + "v2ref_report5_protocol_rates.csv"):
        if x["policy"] == pol and x["arm"] == arm and x["card_set"] == cs and x["measure"].startswith(meas): return "%s/%s (%.1f%%) up %s down %s" % (x["k"], x["n"], 100 * float(x["rate"]), x["up"], x["down"])
for pol in ("NATIVE", "SHARED"):
    for arm in ("arm2",):
        for cs in ("all", "complete"):
            for meas in ("Missing: decision changed", "Degraded: decision changed", "Incorrect: decision changed", "Missing: category-sensitive, point", "Degraded: category-sensitive, point"):
                add("v2 (ref) on v3 inputs: Report 5 protocol", "%s %s %s %s" % (pol, arm, cs, meas), lambda P, pol=pol, arm=arm, cs=cs, meas=meas: v2rates(P, pol, arm, cs, meas))
def sixdump(P):
    return None
# --- unanchored agreement
def una(P, model, lvl):
    for x in rd(P["una"] + "primary_and_secondary_by_model.csv"):
        if x["model"] == model and x["model_level_used"] == lvl: return "QWK %s; exact %s; under %s; over %s; tau-b %s" % (x["qwk_with_consensus"], x["exact_agreement"], x["model_below_consensus_(under_triage)"], x["model_above_consensus_(over_triage)"], x["kendall_tau_b"])
for model in ("v3", "Guide-based", "v1", "Equal-weight average", "Privilege only", "Worst case", "v3 Arm 1 (side check)"):
    for lvl in ("lowest end", "upper end"):
        add("Expert agreement (unanchored)", "%s %s" % (model, lvl), lambda P, model=model, lvl=lvl: una(P, model, lvl))
for x in rd(NEW["una"] + "confirmatory_C2.csv"):
    key = x["contrast"] if "contrast" in x else list(x.values())[1]
    add("Expert agreement (unanchored)", "C2 " + key, lambda P, key=key: [", ".join(v for v in y.values()) for y in rd(P["una"] + "confirmatory_C2.csv") if (y.get("contrast") or list(y.values())[1]) == key][0])
def tie(P):
    return None
# --- floor check
def fl(P):
    r = rd(P["fl"] + "summary_by_model.csv"); return "; ".join(",".join(x.values()) for x in r)
add("Incident-pattern floor check", "summary_by_model.csv rows (model, misses of 22, ...)", fl)
with open(R + "paper_numbers_before_after.csv", "w", newline="") as f:
    w = csv.writer(f); w.writerow(["group", "item", "before", "after", "status"]); w.writerows(out)
ch = [o for o in out if o[4] == "CHANGED"]
print("items %d, changed %d, same %d" % (len(out), len(ch), len(out) - len(ch)))
