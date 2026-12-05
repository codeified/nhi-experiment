"""Behavior recode, 11-card scope (researcher ruling 2026-12-05, 'S23 added'; supersedes the 10-card scope). POST HOC. Input data only.
D3.1, D3.2, D3.3 (cells coded A only) on S23 become M/0 in both arms and both scenario files; the ten cards S02, S03, S05, S08, S17, S19, S21, S22,
S24, S30 are asserted already M. Any non-A cell on S23 is reported (assertion fails with the cell). Final set: S02 S03 S05 S08 S17 S19 S21 S22 S23 S24 S30.
S14 and the NHIMG files do not change. Run from the repository root: python3 -I <this script> "$PWD" """
import json, sys
root = sys.argv[1]
TEN = ["S02", "S03", "S05", "S08", "S17", "S19", "S21", "S22", "S24", "S30"]
for f in ("scenarios_v3_signals_v2.json", "scenarios_v3_signals.json"):
    p = root + "/docs/nhi-v3-reference/data/" + f
    raw = open(p).read(); d = json.loads(raw); n = 0
    for s in TEN:
        for arm in ("arm1", "arm2"):
            for k in ("D3.1", "D3.2", "D3.3"):
                assert d["scenarios"][s][arm][k] == {"prov": "M", "value": 0}, (f, s, arm, k)
    for arm in ("arm1", "arm2"):
        for k in ("D3.1", "D3.2", "D3.3"):
            c = d["scenarios"]["S23"][arm][k]
            assert c == {"prov": "A", "value": 0}, ("not coded A: report", f, "S23", arm, k, c)
            d["scenarios"]["S23"][arm][k] = {"prov": "M", "value": 0}; n += 1
    indent = 2 if raw.startswith('{\n  "') else 1
    open(p, "w").write(json.dumps(d, indent=indent, ensure_ascii=False) + ("\n" if raw.endswith("\n") else ""))
    print(f, "cells changed", n)
