"""Cross-check of the Java v3-swap vs NHIMG N-S3 pairing run. Verification, not validation.

Derived from results/2026-11-13-unknown-rule-swap/scripts/crosscheck_unknown_rule_swap.py (unchanged on disk), which
itself re-uses results/2026-11-11-three-model-first-pass/scripts/crosscheck_three_model.py (unchanged on disk).
Same substitutions as the swap wrapper, plus one: the NHIMG perturbation function, the NHIMG queue and the NHIMG
fleet runs use the configuration given by --nhimg-config (primary = {} as before; N-S3 = the first-pass script's
own existing CFG["N-S3"] = {"ulow": 0, "lfloor": True}). No model rule is written here; N-S3 is the definition
already in the first-pass cross-check, which matched the Java N-S3 baseline rows on 2026-11-11.
Same author as the Java code: a second implementation, not an independent one.

Usage: python3 -I crosscheck_ns3_pairing.py <repo_root> <java_output_dir> --v3-floor=none|medium --nhimg-config=primary|N-S3
"""
import os, sys

ROOT, OUT = sys.argv[1], sys.argv[2]
opts = dict(a[2:].split("=", 1) for a in sys.argv[3:])
V3_FLOOR = opts.get("v3-floor", "none")
NH_CONFIG = opts.get("nhimg-config", "primary")
assert V3_FLOOR in ("none", "medium") and NH_CONFIG in ("primary", "N-S3")

BASE = os.path.join(ROOT, "results", "2026-11-11-three-model-first-pass", "scripts", "crosscheck_three_model.py")
src = open(BASE).read()


def sub(old, new, count=1):
    global src
    assert src.count(old) == count, (old, src.count(old))
    src = src.replace(old, new)


sub("def v3(vec):\n    lo, hi = ref.bounds(vec)", "def v3(vec):\n    lo, hi = SWAP_BOUNDS(vec)")
# NHIMG perturbation rows (nhf), the NHIMG fleet baseline and the two fleet families: use the run configuration
sub("lo, hi, d, gap, *_ = nh_assess(c, {})", "lo, hi, d, gap, *_ = nh_assess(c, NH_PERT_CFG)")
sub("nbase = {sid: nh_assess(CARDS[sid], {})[4] for sid in CARDS}", "nbase = {sid: nh_assess(CARDS[sid], NH_PERT_CFG)[4] for sid in CARDS}")
sub("nh_assess(f2n(CARDS[sid], dim, False)[0], {})[4]", "nh_assess(f2n(CARDS[sid], dim, False)[0], NH_PERT_CFG)[4]")
sub("nh_assess(noact(CARDS[sid]), {})[4]", "nh_assess(noact(CARDS[sid]), NH_PERT_CFG)[4]")
assert src.count(", {})") == 0, "an NHIMG call with the default configuration is left"
head, sep, tail = src.partition('print("ALL MATCH" if not problems')
assert sep, "tail marker not found"

ns = {"__name__": "crosscheck", "__file__": BASE}
sys.argv = [BASE, ROOT, OUT]
sys.path.insert(0, os.path.join(ROOT, "docs", "nhi-v3-reference", "reference"))
import nhi_v3_reference as ref  # noqa: E402

LIKELIHOOD_SIDE = ref.HYGIENE + ref.ACTIVITY + ref.EXPOSURE + ["D4.3"]
assert len(LIKELIHOOD_SIDE) == 13
APPLIED = {}


def swap_bounds(vector):                                 # identical to crosscheck_unknown_rule_swap.py
    lo, hi = ref.bounds(vector)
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
ns["NH_PERT_CFG"] = {}
# CFG is defined in the middle of the base script; bind NH_PERT_CFG after it exists (before perturbations run)
sub2_marker = 'LL = ["Note", "Low", "Medium", "High", "Critical"]'
assert head.count(sub2_marker) == 1
head = head.replace(sub2_marker, sub2_marker + "\nNH_PERT_CFG = CFG[NH_RUN_CONFIG]")
ns["NH_RUN_CONFIG"] = NH_CONFIG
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
        if unraised_lo[3]: drv.append("damage floor")
        if applied: drv.append("unknown floor")
        r11 = all(vec[k]["prov"] in ("A", "NA") for k in ref.CAPABILITY) and unraised_lo[1] >= 2
        check("v3 swap " + r["scenarioId"] + r["arm"],
              (r["likelihoodLow"], r["likelihoodHigh"], r["impactLow"], r["impactHigh"], r["r11Applied"],
               r["unknownFloorApplied"], r["driver"], r["configuration"]),
              (ref.LEVELS[lo[1]], ref.LEVELS[hi[1]], ref.LEVELS[lo[2]], ref.LEVELS[hi[2]], str(r11).lower(),
               str(applied).lower(), "/".join(drv), "matrix=tailored cap=75 floor=on bound=on unknownRule=nhimg"))
        extra += 1
nh_labels = sorted({r["configuration"] for r in rows("nhimg_baseline.csv")})
print(f"settings: v3-floor={V3_FLOOR} nhimg-config={NH_CONFIG}; NHIMG baseline configurations in file: {nh_labels}; "
      f"extra v3 swap rows checked: {extra}")
if NH_CONFIG == "N-S3" and nh_labels != ["N-S3"]:
    problems.append(f"NHIMG baseline file does not hold N-S3 only: {nh_labels}")
exec(compile(sep + tail, BASE, "exec"), ns)
