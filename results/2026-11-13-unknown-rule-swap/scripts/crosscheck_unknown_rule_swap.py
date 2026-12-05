"""Cross-check of the Java unknown-rule swap runs (P-044). Verification, not validation.

Re-uses the first-pass three-model cross-check (results/2026-11-11-three-model-first-pass/scripts/
crosscheck_three_model.py, unchanged on disk) with two substitutions:
  * run 1 (--v3-floor=medium): the v3 function uses swap_bounds() below, written from
    docs/research/unknown-rule-swap-spec.md section 2.3 on top of the UNCHANGED reference-pack
    ref.bounds() / ref.evaluate(). R11 therefore reads the unraised likelihood (ruling A2), because
    ref.bounds() applies R11 before the raise. Trigger: any of the 13 likelihood-side signals is M or R
    (ruling A1). B3 keeps the unchanged ref.bounds().
  * run 2 (--nhimg-ulow=0): the NHIMG primary uses U low = 0 (spec section 3).
Then every baseline row, every perturbation row, fleet statistic and queue position is compared, plus
(run 1) the extra v3 columns: likelihood, impact, r11Applied, driver and unknownFloorApplied.
Same author as the Java code: a second implementation, not an independent one.

Usage: python3 -I crosscheck_unknown_rule_swap.py <repo_root> <java_output_dir> --v3-floor=none|medium --nhimg-ulow=3|0
"""
import os, sys

ROOT, OUT = sys.argv[1], sys.argv[2]
opts = dict(a[2:].split("=", 1) for a in sys.argv[3:])
V3_FLOOR = opts.get("v3-floor", "none")
NH_ULOW = int(opts.get("nhimg-ulow", "3"))
assert V3_FLOOR in ("none", "medium") and NH_ULOW in (0, 3)

BASE = os.path.join(ROOT, "results", "2026-11-11-three-model-first-pass", "scripts", "crosscheck_three_model.py")
src = open(BASE).read()


def sub(old, new):
    global src
    assert src.count(old) == 1, old
    src = src.replace(old, new)


sub("def v3(vec):\n    lo, hi = ref.bounds(vec)", "def v3(vec):\n    lo, hi = SWAP_BOUNDS(vec)")
sub('    ulow = cfg.get("ulow", 3)', '    ulow = cfg.get("ulow", NH_DEFAULT_ULOW)')
sub('CFG = {"primary": {},', 'CFG = {"primary unknownRule=v3": {"ulow": 0}, "primary": {},')
head, sep, tail = src.partition('print("ALL MATCH" if not problems')
assert sep, "tail marker not found"

ns = {"__name__": "crosscheck", "__file__": BASE, "NH_DEFAULT_ULOW": NH_ULOW}
sys.argv = [BASE, ROOT, OUT]
sys.path.insert(0, os.path.join(ROOT, "docs", "nhi-v3-reference", "reference"))
import nhi_v3_reference as ref  # noqa: E402

LIKELIHOOD_SIDE = ref.HYGIENE + ref.ACTIVITY + ref.EXPOSURE + ["D4.3"]
assert len(LIKELIHOOD_SIDE) == 13
APPLIED = {}


def swap_bounds(vector):
    lo, hi = ref.bounds(vector)                         # unchanged reference; R11 reads the unraised low
    applied = False
    if V3_FLOOR == "medium" and any(vector[k]["prov"] in ("M", "R") for k in LIKELIHOOD_SIDE):
        target = min(2, hi[1])
        if lo[1] < target:
            impact = lo[2]
            raw = ref.RISK_MATRIX[target][impact]
            risk = max(raw, 3) if (ref.DAMAGE_FLOOR and impact >= 3) else raw
            lo = (risk, target, impact, risk > raw)
            applied = True
    APPLIED[id(vector)] = applied
    return lo, hi


ns["SWAP_BOUNDS"] = swap_bounds
exec(compile(head, BASE, "exec"), ns)
problems, rows, check, SIG = ns["problems"], ns["rows"], ns["check"], ns["SIG"]

extra = 0
if V3_FLOOR == "medium":
    for r in rows("v3_baseline.csv"):
        vec = SIG[r["scenarioId"]][r["arm"]]
        lo, hi = swap_bounds(vec)
        applied = APPLIED[id(vec)]
        unraised_lo, _ = ref.bounds(vec)
        drv = ref.driver(vec)
        if unraised_lo[3]: drv.append("damage floor")           # driver from the unraised low vector (spec 2.4)
        if applied: drv.append("unknown floor")
        r11 = all(vec[k]["prov"] in ("A", "NA") for k in ref.CAPABILITY) and unraised_lo[1] >= 2
        check("v3 swap " + r["scenarioId"] + r["arm"],
              (r["likelihoodLow"], r["likelihoodHigh"], r["impactLow"], r["impactHigh"], r["r11Applied"],
               r["unknownFloorApplied"], r["driver"], r["configuration"]),
              (ref.LEVELS[lo[1]], ref.LEVELS[hi[1]], ref.LEVELS[lo[2]], ref.LEVELS[hi[2]], str(r11).lower(),
               str(applied).lower(), "/".join(drv), "matrix=tailored cap=75 floor=on bound=on unknownRule=nhimg"))
        extra += 1
print(f"swap settings: v3-floor={V3_FLOOR} nhimg-ulow={NH_ULOW}; extra v3 swap rows checked: {extra}")
exec(compile(sep + tail, BASE, "exec"), ns)
