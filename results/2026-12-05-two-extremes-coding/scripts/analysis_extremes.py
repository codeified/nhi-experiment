"""Two-extremes coding sensitivity (POST HOC, exploratory; researcher request 2026-12-05). Seven models, 30 cards, Arm 2 coding, on the synced
11-card behavior-recode inputs. C = as coded; N = every M signal assumed normal (A, 0); M = every A signal missing (M).
Verification of model behaviour on synthetic development cards; not validation.
Run from the repository root: python3 -I results/2026-12-05-two-extremes-coding/scripts/analysis_extremes.py"""
import csv, json, sys
sys.path.insert(0, "docs/nhi-v3-reference/reference")
import nhi_v3_reference as ref
E = "results/2026-12-05-two-extremes-coding/"
C7 = "results/2026-12-05-behavior-recode-11cards/"
LV5 = ["Very low", "Low", "Moderate", "High", "Very high"]; NH = ["Note", "Low", "Medium", "High", "Critical"]
DEC = {"LOW": 0, "MONITOR_REMEDIATE": 1, "INVESTIGATE": 2, "HIGH": 3, "CRITICAL": 4}
CARDS = ["S%02d" % i for i in range(1, 31)]
rd = lambda p: list(csv.DictReader(open(p, encoding="utf-8")))
DIRS = {"C": (C7 + "baselines/java/output/", C7 + "coverage-completion/java/output/", C7 + "v2-on-v3-inputs/java/output/"),
        "N": (E + "N/baselines/java/output/", E + "N/coverage/java/output/", E + "N/v2ref/java/output/"),
        "M": (E + "M/baselines/java/output/", E + "M/coverage/java/output/", E + "M/v2ref/java/output/")}
MODELS = ["v3", "NHIMG-based", "v1", "equal-weight", "privilege only", "worst case", "v2 (reference) on v3 inputs"]
V2R = "v2 (reference) on v3 inputs"
res = {}   # (model, card, cond) -> (range text, decision, gap, extra)


def rng(a, b):
    return a if a == b else "%s to %s" % (a, b)


for cond, (bd, cd, vd) in DIRS.items():
    for x in rd(bd + "v3_baseline.csv"):
        if x["arm"] == "arm2": res[("v3", x["scenarioId"], cond)] = (rng(x["riskLow"], x["riskHigh"]), x["decision"], x["evidenceGap"], "")
    for x in rd(cd + "v2_baseline.csv"):
        if x["arm"] == "arm2" and x["configuration"] == "v2 crosswalk=X1 policy=SHARED(D-a)":
            res[("v1", x["scenarioId"], cond)] = (rng(LV5[int(x["lowLevel"])], LV5[int(x["highLevel"])]), x["decision"], x["evidenceGap"], "")
    for x in rd(bd + "weighted_average_baseline.csv"):
        if x["arm"] == "arm2" and x["weights"] == "equal-dimension": res[("equal-weight", x["scenarioId"], cond)] = (rng(x["lowLabel"], x["highLabel"]), x["decision"], x["evidenceGap"], "")
    for x in rd(bd + "b1_privilege_only.csv"):
        if x["arm"] == "arm2": res[("privilege only", x["scenarioId"], cond)] = (rng(LV5[int(x["lowLevel"])], LV5[int(x["highLevel"])]), x["decision"], x["evidenceGap"], "")
    for x in rd(bd + "b3_worst_case.csv"):
        if x["arm"] == "arm2" and x["variant"] == "B3": res[("worst case", x["scenarioId"], cond)] = (x["levelLabel"], x["decision"], "n/a (single level)", "")
    for x in rd(vd + "v2ref_baseline_both_arms.csv"):
        if x["arm"] == "arm2":
            res[(V2R, x["card"], cond)] = (rng(x["lowest_name"], x["upper_name"]), x["shared_decision"], "true" if x["lowest_level"] != x["upper_level"] else "false", "native " + x["native_decision"])

# NHIMG-based: C and M from the baseline (no assumed-normal code exists, N9, so M = C); N from the pre-declared reverse operation F3-N-b
# (analysis plan 11.2a: every U factor to its Low point, every U impact part to its lowest value).
nc = {x["cardId"]: x for x in rd(C7 + "baselines/java/output/nhimg_baseline.csv") if x["configuration"] == "primary"}
nn = {x["scenarioId"]: x for x in rd(C7 + "coverage-completion/java/output/perturbation_runs.csv") if x["model"] == "nhimg-based" and x["family"] == "F3-N-b"}
for c in CARDS:
    b = nc[c]
    res[("NHIMG-based", c, "C")] = (rng(b["levelLow"], b["levelHigh"]), b["decision"], b["evidenceGap"], "")
    res[("NHIMG-based", c, "M")] = res[("NHIMG-based", c, "C")][:3] + ("M = C: no assumed-normal code",)
    r = nn[c]
    assert r["baseDecision"] == b["decision"] and NH[int(r["baseLow"])] == b["levelLow"], c
    res[("NHIMG-based", c, "N")] = (rng(NH[int(r["pertLow"])], NH[int(r["pertHigh"])]), r["pertDecision"], r["pertGap"], "U set to low anchor: " + r["cell"])

w = csv.writer(open(E + "per_card_N_C_M.csv", "w", newline=""))
w.writerow(["model", "card", "N_range", "N_decision", "N_gap", "C_range", "C_decision", "C_gap", "M_range", "M_decision", "M_gap", "note"])
for m in MODELS:
    for c in CARDS:
        n, cc, mm = res[(m, c, "N")], res[(m, c, "C")], res[(m, c, "M")]
        w.writerow([m, c, n[0], n[1], n[2], cc[0], cc[1], cc[2], mm[0], mm[1], mm[2], (n[3] or mm[3] or cc[3])])


def groups(dec_of):
    g = {}
    for m in MODELS:
        a = [c for c in CARDS if DEC[dec_of(m, c, "N")] < 2 and DEC[dec_of(m, c, "M")] >= 2]
        b = [c for c in CARDS if DEC[dec_of(m, c, "M")] > DEC[dec_of(m, c, "N")]]
        s = [c for c in CARDS if DEC[dec_of(m, c, "M")] == DEC[dec_of(m, c, "N")]]
        d = [c for c in CARDS if DEC[dec_of(m, c, "N")] > DEC[dec_of(m, c, "M")]]
        g[m] = (a, b, s, d)
    return g


G = groups(lambda m, c, k: res[(m, c, k)][1])
out = ["# Two-extremes coding: group counts and card lists (post hoc, exploratory; Arm 2; 30 cards)\n",
       "N = every M signal assumed normal; C = as coded; M = every A signal missing. Decision order LOW < MONITOR_REMEDIATE < INVESTIGATE < HIGH < CRITICAL. v2 (reference) uses the shared-policy decision; native-policy counts follow after the card lists.\n",
       "| Model | (a) N below INVESTIGATE and M at INVESTIGATE or higher | (b) M higher than N (any reason; includes a) | (c) N = M | (d) N higher than M | (b) not in (a) |", "|---|---|---|---|---|---|"]
for m in MODELS:
    a, b, s, d = G[m]
    out.append("| %s | %d | %d | %d | %d | %d |" % (m, len(a), len(b), len(s), len(d), len([c for c in b if c not in a])))
out.append("\n## Card lists\n")
for m in MODELS:
    a, b, s, d = G[m]
    out += ["### " + m, "- (a) N below INVESTIGATE, M at INVESTIGATE or higher (%d): %s" % (len(a), " ".join(a) or "none"),
            "- (b) M higher than N, any reason (%d): %s" % (len(b), " ".join(b) or "none"), "- (c) N = M (%d): %s" % (len(s), " ".join(s) or "none"),
            "- (d) N higher than M (%d): %s" % (len(d), " ".join(d) or "NONE"), ""]
nat = lambda m, c, k: res[(m, c, k)][3].split()[1] if m == V2R else res[(m, c, k)][1]
gn = groups(nat)[V2R]
out += ["### v2 (reference) on v3 inputs, native (own) policy decision", "- (a) %d: %s" % (len(gn[0]), " ".join(gn[0]) or "none"), "- (b) %d: %s" % (len(gn[1]), " ".join(gn[1]) or "none"),
        "- (c) %d: %s" % (len(gn[2]), " ".join(gn[2]) or "none"), "- (d) N higher than M %d: %s" % (len(gn[3]), " ".join(gn[3]) or "NONE"), ""]
open(E + "group_counts_and_cards.md", "w").write("\n".join(out))
print("\n".join(out[:12]))

# ---- v3 Python reference cross-check
lines = []
mis = 0
for cond, f in (("C", "docs/nhi-v3-reference/data/scenarios_v3_signals_v2.json"), ("N", E + "inputs/scenarios_v3_signals_v2_extreme_N.json"), ("M", E + "inputs/scenarios_v3_signals_v2_extreme_M.json")):
    d = json.load(open(f))
    for c in CARDS:
        r = ref.run(d["scenarios"][c]["arm2"])
        py = (r["risk"][0] if r["risk"][0] == r["risk"][1] else "%s to %s" % tuple(r["risk"]), r["decision"], str(r["evidence_gap"]).lower())
        jv = res[("v3", c, cond)][:3]
        if py != jv:
            mis += 1; lines.append("MISMATCH %s %s python %s java %s" % (cond, c, py, jv))
lines.append("v3 Java vs Python reference (nhi_v3_reference.run on the same Arm 2 vectors): 90 results (30 cards x C, N, M), %d mismatches" % mis)
open(E + "v3_python_crosscheck.txt", "w").write("\n".join(lines) + "\n")
print(lines[-1])

# ---- M reproduction against the existing all-at-once assumed-normal-to-missing test (F3b)
cov = rd(C7 + "coverage-completion/java/output/perturbation_runs.csv")
lines = []
ok = True
for label, model, key in (("v3", "v3", "v3"), ("equal-weight", "weighted-average", "equal-weight"), ("worst case", "B3-worst-case", "worst case"), ("v1", "v2", "v1"), ("privilege only", "B1-privilege-only", "privilege only")):
    rows = {x["scenarioId"]: x for x in cov if x["model"] == model and x["arm"] == "arm2" and x["family"] == "F3b" and x["status"] == "T"}
    n = mism = 0
    for c in CARDS:
        cd, md = res[(key, c, "C")][1], res[(key, c, "M")][1]
        if c in rows:
            if rows[c]["pertDecision"] != md or rows[c]["baseDecision"] != cd: mism += 1
        elif cd != md:
            mism += 1
        n += cd != md
    lines.append("%s: cards whose decision differs C vs M = %d; existing F3b all-at-once decisionChanged rows = %d; per-card base and perturbed decision equal the C and M runs on %d of 30 cards (mismatches %d)" % (label, n, sum(r["decisionChanged"] == "true" for r in rows.values()), 30 - mism, mism))
    ok &= mism == 0
a2m = {(x["policy"], x["arm"], x["family"]): x for x in rd(C7 + "v2-on-v3-inputs-mse-a2m/java/output/v2ref_a2m_summary.csv")}
for pol in ("shared", "native"):
    pick = (lambda c, k: res[(V2R, c, k)][1]) if pol == "shared" else (lambda c, k: res[(V2R, c, k)][3].split()[1])
    n = sum(pick(c, "C") != pick(c, "M") for c in CARDS)
    lines.append("v2 (reference) %s policy: cards C vs M differing %d; existing F3b decisionChanged (arm2) = %s" % (pol, n, a2m[(pol, "arm2", "F3b")]["decisionChanged"]))
    ok &= n == int(a2m[(pol, "arm2", "F3b")]["decisionChanged"])
lines.append("NHIMG-based: no assumed-normal code exists (N9), so M = C by construction.")
lines.append("RESULT: " + ("existing all-at-once counts reproduced" if ok else "DIFFERENCES"))
open(E + "m_reproduction_check.txt", "w").write("\n".join(lines) + "\n")
print("\n".join(lines))
