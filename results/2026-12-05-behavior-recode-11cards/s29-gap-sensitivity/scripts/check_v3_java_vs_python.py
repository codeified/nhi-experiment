"""Verification: Java v3 detail run vs the Python reference targets on the S29-as-gap input (same agent; the targets come
from the unchanged reference code via results/2026-11-14-v2-v3-detail/regenerate_contract.py).

Run (repository root): python3 -I results/2026-11-14-v2-s29-gap-sensitivity/scripts/check_v3_java_vs_python.py
"""
import csv
import json
import re

S = "results/2026-12-05-behavior-recode-11cards/s29-gap-sensitivity/v3-detail/"
py = json.load(open(S + "reference/perturbation_expected.json"))
mism, n = 0, 0
for r in csv.DictReader(open(S + "java/output/v3_perturbation_by_signal.csv")):
    n += 1
    exp = py[r["condition"]]["by_signal"].get(r["signal"])
    if exp != [int(r["affected"]), int(r["tests"])]:
        mism += 1
        print("MISMATCH", r, exp)
nexp = sum(len(py[c]["by_signal"]) for c in ("missing", "degraded", "incorrect"))
print("per-signal perturbation counts: %d Java rows vs %d Python rows: %d mismatches" % (n, nexp, mism))
out = open(S + "java_stdout.txt").read()
print("Java step 1:", re.search(r"Step 1 validation.*", out).group(0))
tot = "; ".join("%s %d/%d dec %d down %d up %d" % (c, py[c]["affected"], py[c]["tests"], py[c]["dec_changed"], py[c]["down"], py[c]["up"])
                for c in ("missing", "degraded", "incorrect"))
print("totals (Python): eligible %d; %s" % (py["eligible"], tot))
for c in ("missing", "degraded", "incorrect"):
    m = re.search(r"^\s*%s\s+affected (\d+) of (\d+) .*?down (\d+), up (\d+), decision changed (\d+)" % c, out, re.M)
    j = tuple(int(x) for x in m.groups())
    p = (py[c]["affected"], py[c]["tests"], py[c]["down"], py[c]["up"], py[c]["dec_changed"])
    print("totals %s Java %s Python %s %s" % (c, j, p, "MATCH" if j == p else "MISMATCH"))
    assert j == p
assert mism == 0 and n == nexp
print("ALL MATCH")
