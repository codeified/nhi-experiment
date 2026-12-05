"""Regenerate the v3 contract files (expected_outputs.json, perturbation_expected.json) from a scenario file.

Usage:
  python3 regenerate_contract.py <scenarios.json> <out_dir>

Uses the unchanged reference code (nhi_v3_reference.run / bounds / decide and the perturbation protocol of
perturbation_reference.py). Fields that the reference scripts do not compute are added with these definitions,
which are checked by reproducing the previous contract files byte for byte (see run.json):
  d43        informational label of the Arm 1 D4.3 cell: S/S0 -> value, A/M -> "A", NA -> "NA", R -> [lo, hi]
  down       lowest risk below the baseline risk
  up         highest risk above baseline (incorrect: lowest risk above baseline)
  widths     count of runs by (highest - lowest risk level); missing and degraded only
  dims       by_signal summed by dimension (signal id prefix)
Output formats match the existing files: expected_outputs indent 1, perturbation compact, no trailing newline.
"""
import json, os, sys
from collections import defaultdict

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
sys.path.insert(0, os.path.join(ROOT, "docs", "nhi-v3-reference", "reference"))
import nhi_v3_reference as ref
import perturbation_reference as pr

ORDER = ref.LEVELS


def d43_label(cell):
    p = cell["prov"]
    if p in ("A", "M"):
        return "A"
    if p == "NA":
        return "NA"
    return cell["value"]          # S, S0 -> int; R -> [lo, hi]


def expected_outputs(data):
    out = {}
    for sid, sc in sorted(data["scenarios"].items()):
        out[sid] = {}
        for arm in ("arm1", "arm2"):
            r = ref.run(sc[arm])
            r["d43"] = d43_label(sc["arm1"]["D4.3"])
            out[sid][arm] = r
    return {"scenarios": out}


def perturbation(data):
    scen = data["scenarios"]
    conds = pr.CONDITIONS
    res = {c: defaultdict(lambda: [0, 0]) for c in conds}
    stats = {c: {"down": 0, "up": 0, "dec": 0, "widths": defaultdict(int)} for c in conds}
    eligible = 0
    for sid, sc in sorted(scen.items()):
        v = sc["arm1"]
        b_lo, b_hi = ref.bounds(v)
        if b_lo[0] != b_hi[0]:
            continue
        eligible += 1
        base = b_lo[0]
        base_dec = ref.decide(b_lo, b_hi)[0]
        for k, cell in v.items():
            if cell["prov"] not in ("S", "S0"):
                continue
            val = cell["value"]
            runs = [("missing", ref.bounds({**v, k: {"prov": "M", "value": 0}}))]
            a = ref.bounds({**v, k: {"prov": "S", "value": max(0, val - 25)}})[0]
            b = ref.bounds({**v, k: {"prov": "S", "value": min(100, val + 25)}})[1]
            runs.append(("degraded", (a, b)))
            for nv in (val + 25, val - 25):
                if 0 <= nv <= 100:
                    runs.append(("incorrect", ref.bounds({**v, k: {"prov": "S", "value": nv}})))
            for cond, (a, b) in runs:
                lo, hi = a[0], b[0]
                res[cond][k][1] += 1
                affected = (lo != hi) if cond != "incorrect" else (lo != base)
                if affected:
                    res[cond][k][0] += 1
                st = stats[cond]
                if lo < base:
                    st["down"] += 1
                if (lo if cond == "incorrect" else hi) > base:
                    st["up"] += 1
                if ref.decide(a, b)[0] != base_dec:
                    st["dec"] += 1
                if cond != "incorrect":
                    st["widths"][hi - lo] += 1
    out = {"eligible": eligible}
    dims = defaultdict(dict)
    for c in conds:
        by = {k: res[c][k] for k in sorted(res[c])}
        A = sum(x[0] for x in by.values()); T = sum(x[1] for x in by.values())
        st = stats[c]
        out[c] = {"affected": A, "tests": T, "pct": round(100 * A / T, 1), "down": st["down"], "up": st["up"],
                  "dec_changed": st["dec"], "by_signal": by,
                  "widths": {str(w): st["widths"][w] for w in sorted(st["widths"])}}
        agg = defaultdict(lambda: [0, 0])
        for k, (x, t) in by.items():
            agg[k.split(".")[0]][0] += x
            agg[k.split(".")[0]][1] += t
        for d in agg:
            dims[d][c] = agg[d]
    out["dims"] = {d: dims[d] for d in sorted(dims)}
    return out


if __name__ == "__main__":
    data = json.load(open(sys.argv[1]))
    od = sys.argv[2]
    os.makedirs(od, exist_ok=True)
    with open(os.path.join(od, "expected_outputs.json"), "w") as f:
        f.write(json.dumps(expected_outputs(data), indent=1))
    with open(os.path.join(od, "perturbation_expected.json"), "w") as f:
        f.write(json.dumps(perturbation(data)))
    print("written to", od)
