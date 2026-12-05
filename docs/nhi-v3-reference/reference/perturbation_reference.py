"""Evidence perturbation experiment for model v3 (Report 5 protocol).

Eligible scenarios: Arm 1 baseline resolves to one risk level (no evidence gap).
Eligible signals: provenance S or S0 (evidenced). One signal is perturbed at a time:
  missing   -> value could be 0..100        affected if the risk range spans more than one level
  degraded  -> value +/- 25 (clipped)       affected if the risk range spans more than one level
  incorrect -> value +25 or -25 (if valid)  affected if the lowest risk level changes
Decision changed = the decision differs from the baseline decision.
Run: python3 perturbation_reference.py [--check]
"""
import json, os, sys
from collections import defaultdict
from nhi_v3_reference import load, bounds, decide, DATA

CONDITIONS = ("missing", "degraded", "incorrect")


def main():
    data = load()["scenarios"]
    res = {c: defaultdict(lambda: [0, 0]) for c in CONDITIONS}
    dec_changed = {c: 0 for c in CONDITIONS}
    eligible = []
    for sid, sc in sorted(data.items()):
        v = sc["arm1"]
        b_lo, b_hi = bounds(v)
        if b_lo[0] != b_hi[0]:
            continue
        eligible.append(sid)
        base = b_lo[0]
        base_dec = decide(b_lo, b_hi)[0]
        for k, cell in v.items():
            if cell["prov"] not in ("S", "S0"):
                continue
            val = cell["value"]
            runs = []
            runs.append(("missing", bounds({**v, k: {"prov": "M", "value": 0}})))
            lo_v, hi_v = max(0, val - 25), min(100, val + 25)
            a = bounds({**v, k: {"prov": "S", "value": lo_v}})[0]
            b = bounds({**v, k: {"prov": "S", "value": hi_v}})[1]
            runs.append(("degraded", (a, b)))
            for nv in (val + 25, val - 25):
                if 0 <= nv <= 100:
                    runs.append(("incorrect", bounds({**v, k: {"prov": "S", "value": nv}})))
            for cond, (a, b) in runs:
                res[cond][k][1] += 1
                affected = (a[0] != b[0]) if cond != "incorrect" else (a[0] != base)
                if affected:
                    res[cond][k][0] += 1
                if decide(a, b)[0] != base_dec:
                    dec_changed[cond] += 1
    out = {"eligible": len(eligible)}
    for c in CONDITIONS:
        A = sum(x[0] for x in res[c].values()); T = sum(x[1] for x in res[c].values())
        out[c] = {"affected": A, "tests": T, "pct": round(100 * A / T, 1), "dec_changed": dec_changed[c],
                  "by_signal": {k: res[c][k] for k in sorted(res[c])}}
    return out


if __name__ == "__main__":
    out = main()
    for c in CONDITIONS:
        print(c, out[c]["affected"], "of", out[c]["tests"], f"({out[c]['pct']}%)", "decision changed", out[c]["dec_changed"])
    print("eligible scenarios", out["eligible"])
    if "--check" in sys.argv:
        with open(os.path.join(DATA, "perturbation_expected.json")) as f:
            exp = json.load(f)
        ok = all(out[c][f] == exp[c][f] for c in CONDITIONS for f in ("affected", "tests", "dec_changed")) and out["eligible"] == exp["eligible"]
        print("matches expected" if ok else "DIFFERS from expected")
