"""Which output rows change on the OLD data files when the guide-based shift rule changes from the legacy clip-to-0..9
rule to the researcher's Q67 rule (2026-11-14)?

Usage: python3 -I q67_row_diff.py <tag_output_root> <new_output_root> <out_dir>
Both roots hold the subfolders coverage, threemodel, swap1, swap2, swap3 (plus v3default, v3variant, nhi5) written by the
same CLI invocations. Writes q67_row_diff.csv (every differing perturbation row with its classification) and
q67_row_diff_summary.txt. Fails if any differing line is not a guide-based shift line.
"""
import csv
import io
import os
import sys
from collections import Counter

SHIFT = ("F4-N-a", "F4-N-b", "F4-dim-N")
RUNS = ["coverage", "threemodel", "swap1", "swap2", "swap3"]
SAME = ["v3default", "v3variant", "nhi5"]

# own scales (Q67): factors 0..9; parts W 0..9, R 1..7, C 1..9, S 1..7
PART_SCALE = {"W": (0, 9), "R": (1, 7), "C": (1, 9), "S": (1, 7)}


def read(p):
    with open(p, newline="") as f:
        return list(csv.reader(f))


def key_cols(head):
    k = ["model", "arm", "family", "unit", "scenarioId", "cell", "direction"]
    return [head.index(c) for c in k]


def files(root):
    out = []
    for d, _, fs in os.walk(root):
        for f in fs:
            out.append(os.path.relpath(os.path.join(d, f), root))
    return sorted(out)


def main():
    tag, new, od = sys.argv[1:4]
    os.makedirs(od, exist_ok=True)
    summary, detail = [], []
    detail.append(["run", "file", "change", "model", "arm", "family", "unit", "scenarioId", "cell", "direction", "reason",
                   "tagPert", "newPert"])
    for run in SAME:
        a, b = files(os.path.join(tag, run)), files(os.path.join(new, run))
        assert a == b, run
        for f in a:
            with open(os.path.join(tag, run, f), "rb") as x, open(os.path.join(new, run, f), "rb") as y:
                assert x.read() == y.read(), (run, f)
        summary.append(f"{run}: {len(a)} files byte-identical")
    for run in RUNS:
        fa, fb = files(os.path.join(tag, run)), files(os.path.join(new, run))
        assert fa == fb, run
        for f in fa:
            pa, pb = os.path.join(tag, run, f), os.path.join(new, run, f)
            with open(pa, "rb") as x, open(pb, "rb") as y:
                if x.read() == y.read():
                    continue
            if f == "perturbation_runs.csv":
                A, B = read(pa), read(pb)
                assert A[0] == B[0]
                ki = key_cols(A[0])
                ia, ib = A[0].index("pertLow"), A[0].index("pertHigh")
                da = {tuple(r[i] for i in ki): r for r in A[1:]}
                db = {tuple(r[i] for i in ki): r for r in B[1:]}
                assert len(da) == len(A) - 1 and len(db) == len(B) - 1, "duplicate keys"
                c = Counter()
                for k in sorted(set(da) | set(db)):
                    ra, rb = da.get(k), db.get(k)
                    if ra == rb:
                        continue
                    model, arm, fam, unit, sid, cell, d = k
                    assert "nhimg" in model and fam in SHIFT, ("non-shift row differs", run, k)
                    if ra and not rb:
                        change = "removed"
                        reason = "wrong-value step no longer run: full 2-point step outside the unit's own scale"
                        if fam == "F4-dim-N" and unit == "impact":
                            reason = "impact dimension shift: moved parts changed (a part with no room for the full step)"
                    elif rb and not ra:
                        change = "added"
                        reason = "impact dimension shift with a different set of moved parts"
                    else:
                        change = "values changed"
                        reason = ("degraded range clipped to the part's own scale" if fam == "F4-N-a"
                                  else "other")
                    c[(fam, change)] += 1
                    detail.append([run, f, change, model, arm, fam, unit, sid, cell, d, reason,
                                   "" if not ra else ra[ia] + "-" + ra[ib], "" if not rb else rb[ia] + "-" + rb[ib]])
                summary.append(f"{run}/{f}: rows tag {len(A) - 1}, new {len(B) - 1}; differing rows by (family, change): "
                               + ", ".join(f"{k[0]} {k[1]} {v}" for k, v in sorted(c.items())))
            else:
                la = open(pa).read().splitlines()
                lb = open(pb).read().splitlines()
                sa, sb = Counter(la), Counter(lb)
                only_a = list((sa - sb).elements())
                only_b = list((sb - sa).elements())
                bad = [l for l in only_a + only_b if not dependent(l)]
                assert not bad, (run, f, bad[:5])
                summary.append(f"{run}/{f}: {len(only_a)} lines only in tag, {len(only_b)} only in new; all guide-based shift"
                               f" lines or run totals")
    with open(os.path.join(od, "q67_row_diff.csv"), "w", newline="") as f:
        csv.writer(f, lineterminator="\n").writerows(detail)
    with open(os.path.join(od, "q67_row_diff_summary.txt"), "w") as f:
        f.write("\n".join(summary) + "\n")
    print("\n".join(summary))


def dependent(line):
    import re
    return (re.search(r"nhimg.*(,F4-N-a,|,F4-N-b,|,F4-dim-N,)", line) is not None
            or re.search(r"^\s+nhimg-based\s.*(F4-N-a|F4-N-b|F4-dim-N)\s", line) is not None
            or re.search(r"^\s+nhimg-based\s.*\sT\s+\d+\s+NO\s+\d+", line) is not None
            or line.startswith("Perturbation protocol: ") or line.startswith("STEPS 2-3, 5-6 - perturbation rows: ")
            or "Guide-based shift rule Q67" in line)


if __name__ == "__main__":
    main()
