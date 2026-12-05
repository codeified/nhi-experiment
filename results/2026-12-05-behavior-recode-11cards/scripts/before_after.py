"""Row-keyed before/after of every CSV output (P-083, critic item B6). POST HOC, exploratory.
'before' = committed runs on the coding-rule-v2 inputs (before any 2026-12-05 recode); 'after' = this folder (7-card behavior recode).
Key = the shortest column prefix that is unique in the 'before' file (all columns plus an occurrence counter if none is). Rows present on one
side only are written as ADDED / REMOVED, so files whose row count changed are covered. Writes before_after/diff_rows.csv (cell changes,
ADDED, REMOVED) and before_after/diff_files.csv (per-file counts).
Run from the repository root: python3 -I results/2026-12-05-behavior-recode-11cards/scripts/before_after.py"""
import csv, os, collections
R = "results/2026-12-05-behavior-recode-11cards/"
PAIRS = [("baselines/java/output", "2026-11-14-v2-baselines/java/output"), ("coverage-completion/java/output", "2026-11-14-v2-coverage-completion/java/output"),
 ("report5-protocol-all-models/java/output", "2026-11-14-v2-report5-protocol-all-models/java/output"), ("v3-detail/java/output", "2026-11-14-v2-v3-detail/java/output"),
 ("unknown-rule-swap/run1-v3-unknown-rule-nhimg/java/output", "2026-11-14-v2-unknown-rule-swap/run1-v3-unknown-rule-nhimg/java/output"),
 ("unknown-rule-swap/run2-nhimg-unknown-rule-v3/java/output", "2026-11-14-v2-unknown-rule-swap/run2-nhimg-unknown-rule-v3/java/output"),
 ("unknown-rule-swap/run3-v3-swap-vs-nhimg-NS3/java/output", "2026-11-14-v2-unknown-rule-swap/run3-v3-swap-vs-nhimg-NS3/java/output"),
 ("pattern-tables/tables", "2026-11-14-v2-pattern-tables/tables"), ("expert-agreement/output", "2026-11-14-v2-expert-agreement/output"),
 ("unanchored-expert-agreement/output", "2026-11-26-unanchored-expert-agreement/output"), ("v2-on-v3-inputs/java/output", "2026-11-28-v2-on-v3-inputs/java/output"),
 ("v2-on-v3-inputs/output", "2026-11-28-v2-on-v3-inputs/output"), ("v2-on-v3-inputs-mse-a2m/java/output", "2026-11-29-v2-on-v3-inputs-mse-a2m/java/output"),
 ("s29-gap-sensitivity/baselines/java/output", "2026-11-14-v2-s29-gap-sensitivity/baselines/java/output"),
 ("s29-gap-sensitivity/coverage-completion/java/output", "2026-11-14-v2-s29-gap-sensitivity/coverage-completion/java/output"),
 ("s29-gap-sensitivity/expert-agreement/output", "2026-11-14-v2-s29-gap-sensitivity/expert-agreement/output"),
 ("s29-gap-sensitivity/pattern-tables/tables", "2026-11-14-v2-s29-gap-sensitivity/pattern-tables/tables"),
 ("s29-gap-sensitivity/report5-protocol-all-models/java/output", "2026-11-14-v2-s29-gap-sensitivity/report5-protocol-all-models/java/output"),
 ("incident-pattern-floor-check", "2026-11-27-incident-pattern-floor-check")]

def keyed(rows, k):
    seen = collections.Counter(); out = {}
    for r in rows:
        key = tuple(r[:k]); seen[key] += 1; out[key + (seen[key],)] = r
    return out

def choose_k(rows):
    for k in range(1, len(rows[0]) + 1):
        if len({tuple(r[:k]) for r in rows}) == len(rows): return k
    return len(rows[0])

os.makedirs(R + "before_after", exist_ok=True)
cw = csv.writer(open(R + "before_after/diff_rows.csv", "w", newline="")); cw.writerow(["folder", "file", "kind", "row_key", "column", "before", "after"])
fw = csv.writer(open(R + "before_after/diff_files.csv", "w", newline="")); fw.writerow(["folder", "file", "header_same", "rows_before", "rows_after", "rows_added", "rows_removed", "cells_changed_in_common_rows", "key_columns"])
for n, o in PAIRS:
    nd, od = R + n, "results/" + o
    for f in sorted(os.listdir(nd)):
        if not f.endswith(".csv") or not os.path.exists(od + "/" + f): continue
        a = list(csv.reader(open(od + "/" + f, encoding="utf-8"))); b = list(csv.reader(open(nd + "/" + f, encoding="utf-8")))
        if not a or not b: continue
        same_hdr = a[0] == b[0]
        k = choose_k(a[1:]) if len(a) > 1 else 1
        ka, kb = keyed(a[1:], k), keyed(b[1:], k)
        added = [x for x in kb if x not in ka]; removed = [x for x in ka if x not in kb]; ch = 0
        for x in added: cw.writerow([n, f, "ADDED", "|".join(x[:-1]), "", "", "|".join(kb[x])[:200]])
        for x in removed: cw.writerow([n, f, "REMOVED", "|".join(x[:-1]), "", "|".join(ka[x])[:200], ""])
        if same_hdr:
            for x in ka:
                if x in kb:
                    for i, (u, v) in enumerate(zip(ka[x], kb[x])):
                        if u != v: ch += 1; cw.writerow([n, f, "CHANGED", "|".join(x[:-1]), a[0][i], u, v])
        fw.writerow([n, f, same_hdr, len(a) - 1, len(b) - 1, len(added), len(removed), ch, k])
