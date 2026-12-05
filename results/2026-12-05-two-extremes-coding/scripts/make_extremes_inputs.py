"""Two-extremes coding inputs (POST HOC, exploratory; researcher request 2026-12-05). From the synced v2 scenario file:
N: every M cell becomes A (value 0); M: every A cell becomes M (value 0). S, S0, R, NA unchanged. Both arms transformed alike (Arm 2 is used).
Run from the repository root: python3 -I results/2026-12-05-two-extremes-coding/scripts/make_extremes_inputs.py"""
import json, hashlib, collections
SRC = "docs/nhi-v3-reference/data/scenarios_v3_signals_v2.json"
OUT = "results/2026-12-05-two-extremes-coding/inputs/"
raw = open(SRC).read(); d0 = json.loads(raw)
indent = 2 if raw.startswith('{\n  "') else 1
for tag, frm, to in (("N", "M", "A"), ("M", "A", "M")):
    d = json.loads(raw); n = 0
    for sc in d["scenarios"].values():
        for arm in ("arm1", "arm2"):
            for k, c in sc[arm].items():
                if c["prov"] == frm:
                    assert c["value"] == 0, (k, c); c["prov"] = to; n += 1
    p = OUT + "scenarios_v3_signals_v2_extreme_%s.json" % tag
    open(p, "w").write(json.dumps(d, indent=indent, ensure_ascii=False) + ("\n" if raw.endswith("\n") else ""))
    cnt = collections.Counter(c["prov"] for sc in d["scenarios"].values() for c in sc["arm2"].values())
    print(tag, "cells changed (both arms)", n, "arm2 counts", dict(cnt), hashlib.sha256(open(p, "rb").read()).hexdigest())
