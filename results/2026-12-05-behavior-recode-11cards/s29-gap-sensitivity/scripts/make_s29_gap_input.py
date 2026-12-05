"""S29-as-gap sensitivity input (P-072; researcher-approved run, 2026-11-14). EXPLORATORY.

Run (repository root):
  python3 -I results/2026-12-05-behavior-recode-11cards/s29-gap-sensitivity/scripts/make_s29_gap_input.py

Reads (never writes):
  docs/nhi-v3-reference/data/scenarios_v3_signals_v2.json   (primary coding-rule-v2 inputs)
  docs/nhi-v3-reference/data/scenarios_v3_signals.json      (old inputs; read only to record S29's earlier codes)
Writes:
  results/2026-12-05-behavior-recode-11cards/s29-gap-sensitivity/inputs/scenarios_v3_signals_v2_s29gap.json

What it does. Copies the v2 file and restores ONLY S29 D4.1 and S29 D4.3, in both arms, to the codes of the
pre-Q109 coding-rule-v2 list (the 34-cell list after the Q95 ruling; arm-coding-rule-v2.md section 2.3 row E1,
"First (question 2): D4.1 R [25, 100], D4.3 R [25, 100]", and section 2.2a row S29 D4.1):
  S29 D4.1  S:25 -> R [25, 100]
  S29 D4.3  S:25 -> R [25, 100]
Every other cell and every non-cell field must equal the v2 file; the script asserts this, and asserts the old codes
first. No model, rule, parameter or default is changed; only one card's input codes.

Why the pre-Q109 list and not the old data file: the old file (before rule v2) has S29 D4.1 S:25 and D4.3 R [25, 100];
the pre-Q109 rule-v2 list has both cells R [25, 100]. The task asks for both cells restored to their pre-Q109 codes,
i.e. S29 under rule v2 as it stood before the label-aware Q109 ruling and its follow-on. The script prints the old-file
codes as well so the difference is on record (only D4.1 differs between the two readings).
"""
import hashlib
import json
import os
from collections import Counter

V2 = "docs/nhi-v3-reference/data/scenarios_v3_signals_v2.json"
OLD = "results/2026-12-05-behavior-recode-11cards/before_inputs/scenarios_v3_signals_pre-2026-12-05.json"  # pre-recode copy (the data-folder file is recoded)
OUT_DIR = "results/2026-12-05-behavior-recode-11cards/s29-gap-sensitivity/inputs/"
OUT = OUT_DIR + "scenarios_v3_signals_v2_s29gap.json"
V2_SHA = "217903afb9b5cd21ce49d37448fec1feccfbe6e0488cfd6ce79df0ea498bcd6a"
OLD_SHA = "9bba3e7e4c154cac08d60979b78841ab2bbd824c7fb6be0d1ee0c5328a5632fd"
ARMS = ("arm1", "arm2")
CHANGES = {("S29", "D4.1"): ({"prov": "S", "value": 25}, {"prov": "R", "value": [25, 100]}),
           ("S29", "D4.3"): ({"prov": "S", "value": 25}, {"prov": "R", "value": [25, 100]})}


def sha(p):
    return hashlib.sha256(open(p, "rb").read()).hexdigest()


def counts(d, arm):
    c = Counter(cell["prov"] for sc in d["scenarios"].values() for cell in sc[arm].values())
    comp = sorted(s for s, sc in d["scenarios"].items() if not any(x["prov"] in ("M", "R") for x in sc[arm].values()))
    return c, comp


assert sha(V2) == V2_SHA, "v2 file changed"
assert sha(OLD) == OLD_SHA, "old file changed"
raw = open(V2, encoding="utf-8").read()
v2 = json.loads(raw)
assert json.dumps(v2, indent=1) == raw, "v2 file is not in the indent-1 format"
old = json.load(open(OLD, encoding="utf-8"))

# 1. assert the current (v2) codes of the two cells, both arms
for (sid, sig), (cur, new) in CHANGES.items():
    for arm in ARMS:
        assert v2["scenarios"][sid][arm][sig] == cur, (sid, arm, sig, v2["scenarios"][sid][arm][sig])
print("v2 codes asserted: S29 D4.1 and D4.3 are S:25 in both arms")
for arm in ARMS:
    print("old-file codes (for the record) %s: D4.1 %s, D4.3 %s" % (arm, json.dumps(old["scenarios"]["S29"][arm]["D4.1"]),
                                                                    json.dumps(old["scenarios"]["S29"][arm]["D4.3"])))

# 2. apply
data = json.loads(raw)
for (sid, sig), (cur, new) in CHANGES.items():
    for arm in ARMS:
        data["scenarios"][sid][arm][sig] = dict(new)

# 3. assert every other cell and field equals v2
diff = []
assert set(data) == set(v2)
for k in data:
    if k != "scenarios":
        assert data[k] == v2[k], k
assert list(data["scenarios"]) == list(v2["scenarios"])
for sid, sc in data["scenarios"].items():
    assert set(sc) == set(v2["scenarios"][sid])
    for k in sc:
        if k in ARMS:
            assert list(sc[k]) == list(v2["scenarios"][sid][k])
            for sig in sc[k]:
                if sc[k][sig] != v2["scenarios"][sid][k][sig]:
                    diff.append((sid, k, sig))
        else:
            assert sc[k] == v2["scenarios"][sid][k], (sid, k)
assert sorted(diff) == sorted((s, a, g) for (s, g) in CHANGES for a in ARMS), diff
print("cells differing from v2: %d (%s)" % (len(diff), ", ".join("%s %s %s" % d for d in sorted(diff))))

# 4. counts
for arm in ARMS:
    c0, comp0 = counts(v2, arm)
    c1, comp1 = counts(data, arm)
    print("%s v2       A/S/S0/M/R/NA %d/%d/%d/%d/%d/%d evidenced %d complete %d (%s)" % (
        arm, c0["A"], c0["S"], c0["S0"], c0["M"], c0["R"], c0["NA"], c0["S"] + c0["S0"], len(comp0), " ".join(comp0)))
    print("%s s29-gap  A/S/S0/M/R/NA %d/%d/%d/%d/%d/%d evidenced %d complete %d (%s)" % (
        arm, c1["A"], c1["S"], c1["S0"], c1["M"], c1["R"], c1["NA"], c1["S"] + c1["S0"], len(comp1), " ".join(comp1)))
    assert c1["S"] == c0["S"] - 2 and c1["R"] == c0["R"] + 2
    assert comp1 == [s for s in comp0 if s != "S29"]

os.makedirs(OUT_DIR, exist_ok=True)
out = json.dumps(data, indent=1)
with open(OUT, "w", encoding="utf-8") as f:
    f.write(out)
assert sha(OUT) == hashlib.sha256(out.encode("utf-8")).hexdigest()
print("wrote %s sha256 %s" % (OUT, sha(OUT)))
