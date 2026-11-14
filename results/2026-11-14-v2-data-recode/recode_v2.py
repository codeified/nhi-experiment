"""Apply signal coding rule v2 (docs/research/arm-coding-rule-v2.md, section 2.2: 38 cells, both arms) and the
guide-based S04 exposure fix (section 4; researcher ruling Q105: 7 -> 7p) as NEW versioned data files.

Usage (from the repository root):
  python3 -I results/2026-11-14-v2-data-recode/recode_v2.py

Reads (never writes):
  docs/nhi-v3-reference/data/scenarios_v3_signals.json
  src/main/resources/threemodel/nhimg_card_codes_first_pass.json
Writes:
  docs/nhi-v3-reference/data/scenarios_v3_signals_v2.json      (same format: indent 1, no trailing newline)
  src/main/resources/threemodel/nhimg_card_codes_first_pass_v2.json   (text edit of one code; header lines updated)

Order of checks (any failure aborts before anything is written):
  1. old file hash equals the hash recorded in arm-coding-rule-v2.md;
  2. old provenance counts per arm equal section 3.1 "now";
  3. every old code of the 38 listed cells, in both arms, equals the list; the 18 kept cells of section 2.2a equal
     their codes; the arms differ only in D4.3 on the 17 "Access needed: Not stated" cards (A in Arm 1, M in Arm 2);
  4. apply the list; then assert section 3.1 "final" counts, 112 evidenced cells per arm, complete-card lists
     (section 3.3), the four R cells, S23 D4.1 = S:50, capability-rule precondition on S04 only (section 3.4), and
     the arm difference (unchanged);
  5. a cell-by-cell diff old vs new lists exactly the 38 cells per arm and nothing else.
The only non-cell change is the legend of code A (section 6 step 1: "A is used in both arms").
"""
import hashlib
import json
import sys

OLD = "docs/nhi-v3-reference/data/scenarios_v3_signals.json"
NEW = "docs/nhi-v3-reference/data/scenarios_v3_signals_v2.json"
OLD_SHA = "9bba3e7e4c154cac08d60979b78841ab2bbd824c7fb6be0d1ee0c5328a5632fd"
GUIDE_OLD = "src/main/resources/threemodel/nhimg_card_codes_first_pass.json"
GUIDE_NEW = "src/main/resources/threemodel/nhimg_card_codes_first_pass_v2.json"

A = {"prov": "A", "value": 0}
M = {"prov": "M", "value": 0}
S0 = {"prov": "S0", "value": 0}


def S(v):
    return {"prov": "S", "value": v}


def R(lo, hi):
    return {"prov": "R", "value": [lo, hi]}


# (row, card, signal, old, new) -- arm-coding-rule-v2.md section 2.2, rows 1-38, identical in both arms
LIST = [
    (1, "S04", "D1.2", A, M), (2, "S04", "D5.2", A, M), (3, "S11", "D1.1", A, M), (4, "S11", "D1.2", A, M),
    (5, "S12", "D1.1", A, M), (6, "S14", "D1.1", A, M), (7, "S15", "D1.1", A, M), (8, "S16", "D1.1", A, M),
    (9, "S16", "D1.2", A, M), (10, "S17", "D1.1", A, M), (11, "S17", "D1.2", A, M), (12, "S19", "D1.1", A, M),
    (13, "S21", "D4.1", A, M), (14, "S22", "D4.1", A, M), (15, "S25", "D1.1", A, M), (16, "S27", "D1.1", A, M),
    (17, "S27", "D1.2", A, M), (18, "S28", "D1.1", A, M), (19, "S30", "D1.1", A, M),
    (20, "S23", "D4.1", A, S(50)),
    (21, "S09", "D1.2", S(50), R(50, 100)), (22, "S13", "D4.1", S(25), R(25, 100)),
    (23, "S13", "D4.3", S(25), R(25, 100)), (24, "S22", "D1.1", S0, M),
    (25, "S06", "D2.2", A, S(50)),
    (26, "S19", "D6.1", M, A), (27, "S21", "D6.1", R(25, 100), S(25)), (28, "S20", "D6.2", M, A),
    (29, "S02", "D6.2", M, A), (30, "S08", "D6.2", M, A), (31, "S15", "D6.2", M, A),
    (32, "S16", "D6.2", S(25), A), (33, "S29", "D4.3", R(25, 100), S(25)),
    (34, "S01", "D4.2", S0, A), (35, "S01", "D5.3", S0, A), (36, "S25", "D4.2", S0, A),
    (37, "S24", "D4.2", A, S0), (38, "S24", "D5.3", A, S0),
]

# section 2.2a, cells checked and kept (S26 has two)
KEPT = [
    ("S01", "D4.1", S(25)), ("S29", "D4.1", S(25)), ("S08", "D2.2", S(50)), ("S28", "D6.2", S(75)),
    ("S26", "D4.2", S(50)), ("S26", "D5.1", A), ("S17", "D6.2", S(50)), ("S18", "D6.2", S(25)),
    ("S08", "D2.3", A), ("S03", "D5.2", S(50)),
]

NOT_STATED = ["S01", "S02", "S03", "S04", "S05", "S07", "S09", "S11", "S15", "S18", "S21", "S22", "S23", "S24",
              "S25", "S26", "S27"]

CODES = ["A", "S", "S0", "M", "R", "NA"]
COUNTS_NOW = {"arm1": [362, 100, 14, 28, 3, 3], "arm2": [345, 100, 14, 45, 3, 3]}
COUNTS_FINAL = {"arm1": [348, 100, 12, 43, 4, 3], "arm2": [331, 100, 12, 60, 4, 3]}
COMPLETE_FINAL = {"arm1": ["S01", "S03", "S06", "S10", "S18", "S24", "S29"], "arm2": ["S06", "S10", "S29"]}
COMPLETE_NOW = {"arm1": ["S01", "S03", "S06", "S10", "S12", "S13", "S14", "S16", "S17", "S18", "S24", "S25", "S28",
                         "S30"],
                "arm2": ["S06", "S10", "S12", "S13", "S14", "S16", "S17", "S28", "S30"]}
R_FINAL = [("S05", "D6.1"), ("S09", "D1.2"), ("S13", "D4.1"), ("S13", "D4.3")]


def sha(path):
    with open(path, "rb") as f:
        return hashlib.sha256(f.read()).hexdigest()


def counts(data, arm):
    c = dict.fromkeys(CODES, 0)
    for sc in data["scenarios"].values():
        for cell in sc[arm].values():
            c[cell["prov"]] += 1
    return [c[k] for k in CODES]


def complete(data, arm):
    return sorted(sid for sid, sc in data["scenarios"].items()
                  if not any(c["prov"] in ("M", "R") for c in sc[arm].values()))


def capability(data, arm):
    return sorted(sid for sid, sc in data["scenarios"].items()
                  if sc[arm]["D4.1"]["prov"] in ("A", "NA") and sc[arm]["D4.2"]["prov"] in ("A", "NA"))


def r_cells(data, arm):
    return sorted((sid, k) for sid, sc in data["scenarios"].items() for k, c in sc[arm].items() if c["prov"] == "R")


def arm_diff(data):
    out = []
    for sid, sc in sorted(data["scenarios"].items()):
        for k in sc["arm1"]:
            if sc["arm1"][k] != sc["arm2"][k]:
                out.append((sid, k, sc["arm1"][k]["prov"], sc["arm2"][k]["prov"]))
    return out


def check_arm_diff(data):
    d = arm_diff(data)
    expect = [(sid, "D4.3", "A", "M") for sid in NOT_STATED]
    assert d == expect, d


def main():
    log = []
    assert sha(OLD) == OLD_SHA, "old file hash differs from arm-coding-rule-v2.md"
    log.append(f"old file {OLD} sha256 {OLD_SHA} (matches the hash recorded in arm-coding-rule-v2.md)")
    with open(OLD) as f:
        raw = f.read()
    data = json.loads(raw)
    assert json.dumps(data, indent=1) == raw, "old file is not in the indent-1 format; format would change"
    for arm in ("arm1", "arm2"):
        assert counts(data, arm) == COUNTS_NOW[arm], (arm, counts(data, arm))
        assert complete(data, arm) == COMPLETE_NOW[arm], (arm, complete(data, arm))
    check_arm_diff(data)
    log.append("old counts A/S/S0/M/R/NA arm1 %s arm2 %s (section 3.1 'now'): OK" % (COUNTS_NOW["arm1"], COUNTS_NOW["arm2"]))
    log.append("old complete cards arm1 %d, arm2 %d (section 3.3 'now'): OK" % (len(COMPLETE_NOW["arm1"]), len(COMPLETE_NOW["arm2"])))
    assert len(LIST) == 38 and len({(c, s) for _, c, s, _, _ in LIST}) == 38
    assert [r[0] for r in LIST] == list(range(1, 39))
    for arm in ("arm1", "arm2"):
        for row, sid, sig, old, new in LIST:
            got = data["scenarios"][sid][arm][sig]
            assert got == old, f"row {row} {sid} {sig} {arm}: expected old {old}, found {got}"
        for sid, sig, code in KEPT:
            got = data["scenarios"][sid][arm][sig]
            assert got == code, f"kept {sid} {sig} {arm}: expected {code}, found {got}"
    log.append("old codes of all 38 listed cells asserted in both arms (76 cell checks): OK")
    log.append("kept cells of section 2.2a asserted in both arms (%d cell checks): OK" % (2 * len(KEPT)))
    log.append("arms differ only in D4.3 on the 17 'Not stated' cards (A in arm1, M in arm2): OK (before)")

    old_data = json.loads(raw)
    for arm in ("arm1", "arm2"):
        for row, sid, sig, old, new in LIST:
            data["scenarios"][sid][arm][sig] = dict(new)
    data["provenance_codes"]["A"] = "assumed normal (used in both arms)"

    for arm in ("arm1", "arm2"):
        assert counts(data, arm) == COUNTS_FINAL[arm], (arm, counts(data, arm))
        c = counts(data, arm)
        assert c[1] + c[2] == 112, (arm, c)
        assert complete(data, arm) == COMPLETE_FINAL[arm], (arm, complete(data, arm))
        assert r_cells(data, arm) == R_FINAL, (arm, r_cells(data, arm))
        assert data["scenarios"]["S23"][arm]["D4.1"] == S(50)
        assert capability(data, arm) == ["S04"], (arm, capability(data, arm))
        assert sum(1 for sc in data["scenarios"].values() if any(x["prov"] in ("M", "R") for x in sc[arm].values())) \
            == 30 - len(COMPLETE_FINAL[arm])
    check_arm_diff(data)
    for arm in ("arm1", "arm2"):
        log.append("new %s counts A/S/S0/M/R/NA %s; evidenced (S+S0) 112; complete %s (%d), gap %d: OK"
                   % (arm, COUNTS_FINAL[arm], " ".join(COMPLETE_FINAL[arm]), len(COMPLETE_FINAL[arm]),
                      30 - len(COMPLETE_FINAL[arm])))
    log.append("R cells (both arms): " + ", ".join(f"{a} {b}" for a, b in R_FINAL) + "; S23 D4.1 = S:50: OK")
    log.append("capability-rule precondition (D4.1 and D4.2 both A or NA): S04 only, both arms: OK")
    log.append("arms differ only in D4.3 on the 17 'Not stated' cards: OK (after)")

    diffs = []
    for sid in sorted(data["scenarios"]):
        for arm in ("arm1", "arm2"):
            for k in data["scenarios"][sid][arm]:
                if data["scenarios"][sid][arm][k] != old_data["scenarios"][sid][arm][k]:
                    diffs.append((arm, sid, k))
    assert len(diffs) == 76 and {(s, k) for _, s, k in diffs} == {(c, s) for _, c, s, _, _ in LIST}, diffs
    assert {k: data[k] for k in data if k not in ("scenarios", "provenance_codes")} == \
        {k: old_data[k] for k in old_data if k not in ("scenarios", "provenance_codes")}
    assert [x for x in data["provenance_codes"] if data["provenance_codes"][x] != old_data["provenance_codes"][x]] == ["A"]
    for sid in data["scenarios"]:
        for f in ("title", "expected_action_report5"):
            assert data["scenarios"][sid][f] == old_data["scenarios"][sid][f]
    log.append("diff old vs new: exactly the 38 listed cells per arm (76 cells) and the A legend; nothing else: OK")

    out = json.dumps(data, indent=1)
    with open(NEW, "w") as f:
        f.write(out)
    log.append(f"wrote {NEW} sha256 {sha(NEW)}")

    # ---- guide-based codes: S04 exposure 7 -> 7p (section 4; Q105), text edit of one code
    with open(GUIDE_OLD) as f:
        g = f.read()
    gold = json.loads(g)
    before = '"S04": {"impact": {"ctrl": "no", "W": "U", "R": "U", "C": "3", "S": "U"},\n' \
             '            "exposure": {"code": "7", "parts": ["mech", "store", "share"]}'
    after = before.replace('"exposure": {"code": "7",', '"exposure": {"code": "7p",')
    assert g.count(before) == 1, "S04 exposure text not found exactly once"
    g2 = g.replace(before, after)
    hv_old = '"version": "nhimg-card-codes-first-pass-v1",'
    assert g2.count(hv_old) == 1
    g2 = g2.replace(hv_old, '"version": "nhimg-card-codes-first-pass-v2 (v1 with one recorded coding fix: S04 exposure 7 -> 7p, '
                            'researcher ruling Q105, 2026-11-14; arm-coding-rule-v2.md section 4; previous file kept unchanged)",')
    gnew = json.loads(g2)
    assert gnew["cards"]["S04"]["exposure"] == {"code": "7p", "parts": ["mech", "store", "share"]}
    gnew_cmp = json.loads(g2)
    gnew_cmp["cards"]["S04"]["exposure"]["code"] = "7"
    gnew_cmp["version"] = gold["version"]
    assert gnew_cmp == gold, "guide-based file differs in more than the S04 exposure code and the version line"
    with open(GUIDE_NEW, "w") as f:
        f.write(g2)
    log.append(f"guide-based: {GUIDE_OLD} sha256 {sha(GUIDE_OLD)} (unchanged)")
    log.append(f"guide-based: wrote {GUIDE_NEW} sha256 {sha(GUIDE_NEW)}; differs only in S04 exposure 7 -> 7p and the version line: OK")
    log.append(f"old scenario file unchanged: sha256 {sha(OLD)}")
    assert sha(OLD) == OLD_SHA
    print("\n".join(log))


if __name__ == "__main__":
    sys.exit(main())
