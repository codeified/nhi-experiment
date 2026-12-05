"""NHI identity risk model v3 - reference implementation (Report 6).

The Java implementation must reproduce this file's outputs exactly.
Run:  python3 nhi_v3_reference.py            # print results for all 30 scenarios
      python3 nhi_v3_reference.py --check    # compare against data/expected_outputs.json
See SPEC_v3.md for the rules (R1-R15) this code implements.
"""
import json, math, os, sys

HERE = os.path.dirname(os.path.abspath(__file__))
DATA = os.path.join(HERE, "..", "data")

LEVELS = ["Very low", "Low", "Moderate", "High", "Very high"]
DECISIONS = ["LOW", "MONITOR_REMEDIATE", "INVESTIGATE", "HIGH", "CRITICAL"]

# Risk matrix tailored from NIST SP 800-30 Rev.1 Table I-2: RISK_MATRIX[likelihood][impact] (R7)
RISK_MATRIX = [
    [0, 0, 1, 1, 1],
    [0, 1, 1, 2, 2],
    [1, 1, 2, 3, 3],
    [1, 2, 3, 3, 4],
    [2, 3, 3, 4, 4],
]
D43_CAP = 75          # R6: D4.3 enters likelihood as MIN(D4.3, 75)
DAMAGE_FLOOR = True   # R13
BOUND_BY_CONSEQUENCE = True  # R14

HYGIENE = ["D1.1", "D1.2", "D1.3", "D2.1", "D2.2", "D2.3"]
ACTIVITY = ["D3.1", "D3.2", "D3.3"]
EXPOSURE = ["D5.1", "D5.2", "D5.3"]
CAPABILITY = ["D4.1", "D4.2"]
CONSEQUENCE = ["D6.1", "D6.2"]


def level(score):
    """0,25,50,75,100 -> 0..4 (R1: ordinal levels, never probabilities)."""
    return score // 25


def evaluate(values, cap=D43_CAP, floor=DAMAGE_FLOOR, bound=BOUND_BY_CONSEQUENCE, matrix=RISK_MATRIX):
    """Score one fully specified vector {signal: 0..100}. Returns (risk, likelihood, impact, floor_applied)."""
    g = lambda k: values.get(k, 0)
    hygiene = max([g(k) for k in HYGIENE] + [min(g("D4.3"), cap)])
    d3 = max(g(k) for k in ACTIVITY)
    if d3 >= 50:                      # R6: observed activity at 50+ counts one level higher
        d3 = min(100, d3 + 25)
    exposure = max([g(k) for k in EXPOSURE] + [d3])
    likelihood = level(max(hygiene, exposure))
    consequence = level(max(g(k) for k in CONSEQUENCE))
    capability = level(max(g(k) for k in CAPABILITY))
    impact = math.ceil((capability + consequence) / 2)   # R5
    if bound:
        impact = min(impact, consequence)                 # R14
    raw = matrix[likelihood][impact]
    risk = max(raw, 3) if (floor and impact >= 3) else raw   # R13
    return risk, likelihood, impact, risk > raw


def bounds(vector, **kw):
    """vector: {signal: {"prov": code, "value": v}}. Returns (low_tuple, high_tuple) per R9-R11, R15."""
    lo, hi = {}, {}
    for k, cell in vector.items():
        prov, val = cell["prov"], cell["value"]
        if prov == "NA":
            continue                      # R10: not applicable is excluded, not unknown
        if prov == "M":
            lo[k], hi[k] = 0, 100         # R9: missing = any value
        elif prov == "R":
            lo[k], hi[k] = val            # R15: stated floor, open ceiling
        else:
            lo[k] = hi[k] = val           # S, S0, A
    # R11: capability cannot be assumed normal when the lowest likelihood is 50 or more
    if all(vector[k]["prov"] in ("A", "NA") for k in CAPABILITY):
        if evaluate(lo, **kw)[1] >= 2:
            hi["D4.1"] = 100
    return evaluate(lo, **kw), evaluate(hi, **kw)


def decide(low, high):
    """R9: if bounds differ, decision = lowest level but never below INVESTIGATE, flagged as a gap."""
    gap = low[0] != high[0]
    d = max(low[0], 2) if gap else low[0]
    return DECISIONS[d], gap


def driver(vector, cap=D43_CAP):
    lo = {k: (0 if c["prov"] in ("M", "NA") else (c["value"][0] if c["prov"] == "R" else c["value"]))
          for k, c in vector.items()}
    g = lambda k: lo.get(k, 0)
    hyg = max(g(k) for k in HYGIENE)
    gap = min(g("D4.3"), cap)
    d3 = max(g(k) for k in ACTIVITY)
    d3e = min(100, d3 + 25) if d3 >= 50 else d3
    exp = max(g(k) for k in EXPOSURE)
    L = max(hyg, gap, d3e, exp)
    if L == 0:
        return ["Impact only"]
    out = []
    if hyg == L: out.append("Hygiene")
    if gap == L: out.append("Privilege gap")
    if exp == L: out.append("Exposure")
    if d3e == L and d3 > 0: out.append("Activity")
    return out


def run(vector, **kw):
    low, high = bounds(vector, **kw)
    dec, gap = decide(low, high)
    drv = driver(vector, kw.get("cap", D43_CAP))
    if low[3]:
        drv.append("damage floor")
    return {
        "likelihood": [LEVELS[low[1]], LEVELS[high[1]]],
        "inherent_impact": [LEVELS[low[2]], LEVELS[high[2]]],
        "risk": [LEVELS[low[0]], LEVELS[high[0]]],
        "decision": dec,
        "evidence_gap": gap,
        "damage_floor_applied": low[3],
        "driver": "/".join(drv),
    }


def load():
    with open(os.path.join(DATA, "scenarios_v3_signals.json")) as f:
        return json.load(f)


if __name__ == "__main__":
    data = load()
    results = {}
    for sid, sc in sorted(data["scenarios"].items()):
        results[sid] = {arm: run(sc[arm]) for arm in ("arm1", "arm2")}
    if "--check" in sys.argv:
        with open(os.path.join(DATA, "expected_outputs.json")) as f:
            exp = json.load(f)["scenarios"]
        bad = 0
        for sid, arms in results.items():
            for arm, r in arms.items():
                e = {k: v for k, v in exp[sid][arm].items() if k != "d43"}
                if r != e:
                    bad += 1
                    print("MISMATCH", sid, arm, r, e)
        print("all match" if not bad else f"{bad} mismatches")
    else:
        for sid, arms in results.items():
            r = arms["arm1"]
            print(sid, r["risk"], r["decision"], "gap" if r["evidence_gap"] else "", r["driver"])
