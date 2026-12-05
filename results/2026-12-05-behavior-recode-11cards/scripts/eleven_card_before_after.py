"""Per-card before/after (before = committed coding-rule-v2 runs, after = this folder) for the 11 recoded cards, Arm 2. Post hoc, exploratory."""
import csv, json
R7 = "results/2026-12-05-behavior-recode-11cards/"
cards = ["S02", "S03", "S05", "S08", "S17", "S19", "S21", "S22", "S23", "S24", "S30"]
O = {"b": "results/2026-11-14-v2-baselines/java/output/", "c": "results/2026-11-14-v2-coverage-completion/java/output/", "v": "results/2026-11-28-v2-on-v3-inputs/java/output/",
     "e": "results/2026-11-14-v2-v3-detail/reference/expected_outputs.json"}
N = {"b": R7 + "baselines/java/output/", "c": R7 + "coverage-completion/java/output/", "v": R7 + "v2-on-v3-inputs/java/output/", "e": R7 + "v3-detail/reference/expected_outputs.json"}
rd = lambda p: list(csv.DictReader(open(p)))
def get(P):
    d = {}
    e = json.load(open(P["e"]))["scenarios"]
    for s in cards:
        r = e[s]["arm2"]; d[("v3", s)] = "lik %s-%s | risk %s-%s | %s | gap %s" % (r["likelihood"][0], r["likelihood"][1], r["risk"][0], r["risk"][1], r["decision"], str(r["evidence_gap"]).lower())
    for x in rd(P["b"] + "nhimg_baseline.csv"):
        if x["configuration"] == "primary" and x["cardId"] in cards: d[("NHIMG-based", x["cardId"])] = "levels %s-%s | %s | gap %s | usage %s" % (x["levelLow"], x["levelHigh"], x["decision"], x["evidenceGap"], x["usage"])
    for x in rd(P["c"] + "v2_baseline.csv"):
        if x["arm"] == "arm2" and x["configuration"].startswith("v2 crosswalk=X1 policy=SHARED") and x["scenarioId"] in cards: d[("v1", x["scenarioId"])] = "levels %s-%s | %s | gap %s" % (x["lowLevel"], x["highLevel"], x["decision"], x["evidenceGap"])
    for x in rd(P["b"] + "weighted_average_baseline.csv"):
        if x["arm"] == "arm2" and x["weights"] == "equal-dimension" and x["scenarioId"] in cards: d[("equal-weight", x["scenarioId"])] = "%s-%s | %s | gap %s" % (x["lowLabel"], x["highLabel"], x["decision"], x["evidenceGap"])
    for x in rd(P["b"] + "b1_privilege_only.csv"):
        if x["arm"] == "arm2" and x["scenarioId"] in cards: d[("privilege only", x["scenarioId"])] = "levels %s-%s | %s | gap %s" % (x["lowLevel"], x["highLevel"], x["decision"], x["evidenceGap"])
    for x in rd(P["b"] + "b3_worst_case.csv"):
        if x["arm"] == "arm2" and x["variant"] == "B3" and x["scenarioId"] in cards: d[("worst case", x["scenarioId"])] = "%s | %s" % (x["levelLabel"], x["decision"])
    for x in rd(P["v"] + "v2ref_baseline_both_arms.csv"):
        if x["arm"] == "arm2" and x["card"] in cards: d[("v2 (ref) on v3 inputs", x["card"])] = "levels %s-%s | native %s | shared %s | %s" % (x["lowest_level"], x["upper_level"], x["native_decision"], x["shared_decision"], x["matrix_category"])
    return d
a, b = get(O), get(N)
w = csv.writer(open(R7 + "eleven_cards_before_after_arm2.csv", "w", newline="")); w.writerow(["card", "model", "status", "before", "after"])
for k in sorted(a, key=lambda k: (k[1], k[0])):
    w.writerow([k[1], k[0], "CHANGED" if a[k] != b[k] else "same", a[k], b[k]])
    print(k[1], k[0].ljust(24), "CHG" if a[k] != b[k] else "same", "|", a[k], "=>", b[k] if a[k] != b[k] else "")
