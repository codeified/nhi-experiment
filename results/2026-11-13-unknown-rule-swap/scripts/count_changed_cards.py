"""Count cards whose baseline output changed under the unknown-rule swap (counts only; no levels or decisions
are printed, so the researcher can stay blind to model outputs).

v3 (run 1 vs the switch-off contract run results/2026-11-11-contract-reissue-s29): a card counts as changed if
any of likelihoodLow, likelihoodHigh, impactLow, impactHigh, riskLow, riskHigh, decision, evidenceGap,
r11Applied or actionText differs. The driver column is excluded (it gains the reporting suffix
"unknown floor" by design). Also printed: cards with unknownFloorApplied = true, and cards whose
risk range, decision or gap differs (a subset).
NHIMG-based (run 2 vs the primary rows of results/2026-11-11-three-model-first-pass): a card counts as changed
if any column except the configuration label differs.

Usage: python3 -I count_changed_cards.py <repo_root>
"""
import csv, os, sys

ROOT = sys.argv[1]
SWAP = os.path.join(ROOT, "results", "2026-11-13-unknown-rule-swap")


def rows(path):
    with open(path, newline="") as f:
        return list(csv.DictReader(f))


base = {(r["arm"], r["scenarioId"]): r for r in rows(os.path.join(ROOT, "results", "2026-11-11-contract-reissue-s29",
                                                                     "java", "output", "v3_baseline.csv"))}
run1 = rows(os.path.join(SWAP, "run1-v3-unknown-rule-nhimg", "java", "output", "v3_baseline.csv"))
fields = ["likelihoodLow", "likelihoodHigh", "impactLow", "impactHigh", "riskLow", "riskHigh", "decision", "evidenceGap",
          "r11Applied", "actionText"]
for arm in ("arm2", "arm1"):
    rs = [r for r in run1 if r["arm"] == arm]
    changed = sum(any(r[f] != base[(arm, r["scenarioId"])][f] for f in fields) for r in rs)
    risk_dec_gap = sum(any(r[f] != base[(arm, r["scenarioId"])][f] for f in ("riskLow", "riskHigh", "decision", "evidenceGap"))
                       for r in rs)
    applied = sum(r["unknownFloorApplied"] == "true" for r in rs)
    high_changed = sum(any(r[f] != base[(arm, r["scenarioId"])][f] for f in ("likelihoodHigh", "impactHigh", "riskHigh"))
                       for r in rs)
    print(f"v3 {arm}: cards {len(rs)}; any output changed {changed}; unknownFloorApplied {applied}; "
          f"risk range/decision/gap changed {risk_dec_gap}; high side changed {high_changed}")

nb = {}
with open(os.path.join(ROOT, "results", "2026-11-11-three-model-first-pass", "java", "output", "nhimg_baseline.csv"), newline="") as f:
    for r in csv.reader(f):
        if r[0] == "primary": nb[r[1]] = r[1:]
n2 = {}
with open(os.path.join(SWAP, "run2-nhimg-unknown-rule-v3", "java", "output", "nhimg_baseline.csv"), newline="") as f:
    for r in csv.reader(f):
        if r[0] == "primary unknownRule=v3": n2[r[1]] = r[1:]
assert set(nb) == set(n2) and len(nb) == 30
print(f"nhimg-based: cards {len(n2)}; any output changed {sum(n2[k] != nb[k] for k in n2)}")
