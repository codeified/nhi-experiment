#!/usr/bin/env python3
"""Verification: figures for the existing models in this run equal the figures of
results/2026-11-13-expert-agreement-analysis (same rules, seed, resamples); the alternative reading
reproduces the point estimates published in docs/critique/2026-11-13-critique-expert-agreement-and-q48.md 3.1.
Usage: python3 -I regression_check.py <repo_root>
"""
import csv, os, sys

ROOT = sys.argv[1]
OLD = os.path.join(ROOT, "results/2026-11-13-expert-agreement-analysis/output")
NEW = os.path.join(ROOT, "results/2026-11-14-expert-agreement-v2/output")
bad = 0; n = 0


def rows(d, f):
    return list(csv.DictReader(open(os.path.join(d, f), encoding="utf-8")))


def cmp(tag, a, b):
    global bad, n
    n += 1
    if a != b:
        bad += 1; print("MISMATCH", tag, repr(a), repr(b))


# 1. model vs consensus
old = {(r["model"], r["outcome"]): r for r in rows(OLD, "model_vs_expert_consensus.csv")}
for r in rows(NEW, "model_vs_expert_consensus.csv"):
    k = (r["model"], r["outcome"])
    if k in old:
        for c in ("n_cards", "qwk", "gwet_ac2", "exact_agreement", "model_below_consensus", "model_above_consensus"):
            cmp(("mvc",) + k + (c,), r[c], old[k][c])
print("model_vs_expert_consensus compared rows:", sum(1 for r in rows(NEW, "model_vs_expert_consensus.csv") if (r["model"], r["outcome"]) in old))

# 2. rank tau-b
old = {(r["model"], r["score_used"], r["vs_consensus"]): r["kendall_tau_b"] for r in rows(OLD, "rank_agreement_kendall_tau_b.csv")}
k_ = 0
for r in rows(NEW, "rank_agreement_kendall_tau_b.csv"):
    k = (r["model"], r["score_used"], r["vs_consensus"])
    if r["model"] == "Expert A vs Expert B": k = ("expert vs expert",) + k[1:]
    if k in old:
        k_ += 1; cmp(("tau",) + k, r["kendall_tau_b"], old[k])
print("tau-b compared rows:", k_)

# 3. gap
old = {(r["model"], r["expert_rule"]): r for r in rows(OLD, "evidence_gap_vs_expert_NEI.csv")}
k_ = 0
for r in rows(NEW, "evidence_gap_vs_expert_NEI.csv"):
    k = (r["model"], r["expert_rule"])
    if k in old:
        k_ += 1
        for c in ("cards_gap_both", "cards_gap_model_only", "cards_gap_expert_only", "cards_gap_neither", "percent_agreement", "cohen_kappa", "gwet_ac1"):
            cmp(("gap",) + k + (c,), r[c], old[k][c])
print("gap compared rows:", k_)

# 4. reach
old = {r["model"]: r for r in rows(OLD, "model_reach.csv")}
k_ = 0
for r in rows(NEW, "model_reach.csv"):
    if r["model"] in old:
        k_ += 1
        for c in old[r["model"]]:
            if c != "model": cmp(("reach", r["model"], c), r[c], old[r["model"]][c])
print("reach compared rows:", k_)

# 5. partial/full differences: point estimates must match; interval may be removed (groups < 8)
def pt(s): return s.split(" [")[0]
old = {(r["model"], r["outcome"], r["cards_used"]): r for r in rows(OLD, "partial_vs_full_difference_EXPLORATORY.csv")}
k_ = 0
for r in rows(NEW, "partial_vs_full_difference_EXPLORATORY.csv"):
    m = "expert vs expert" if r["model"] == "Expert A vs Expert B" else r["model"]
    k = (m, r["outcome"], r["cards_used"])
    if k in old:
        k_ += 1
        for c in ("n_partial", "n_full"): cmp(("pf",) + k + (c,), r[c], old[k][c])
        for c in ("qwk_partial", "qwk_full", "difference_partial_minus_full", "exact_partial", "exact_full", "exact_difference"):
            cmp(("pf-point",) + k + (c,), pt(r[c]), pt(old[k][c]))
            if int(r["n_partial"]) >= 8 and int(r["n_full"]) >= 8:
                cmp(("pf-interval",) + k + (c,), r[c], old[k][c])
print("partial/full compared rows:", k_)

# 6. alternative reading vs the critic's published point estimates (critique 3.1, 14 cards)
crit = {"v3 Arm 2": "0.96", "B3 worst-case Arm 2": "0.67", "NHIMG-based (first-pass AI codes)": "0.44",
        "B1 privilege-only Arm 2": "0.42", "Weighted-average Arm 2": "0.09"}
alt = {r["model"]: r for r in rows(NEW, "alternative_range_reading_could_not_decide.csv")}
for m, v in crit.items():
    cmp(("alt-critic", m), pt(alt[m]["qwk_lowest_end_alternative"]), v)
    cmp(("alt-critic n", m), alt[m]["n_cards"], "14")
print("checks:", n, "mismatches:", bad)
print("RESULT:", "ALL MATCH" if bad == 0 else "MISMATCHES FOUND")
