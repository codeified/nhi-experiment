"""NHIMG-based model equality check (ruling P-085: NHIMG usage codes restored). Compares every NHIMG figure of the 10-card run with the
ORIGINAL committed pre-recode outputs. The NHIMG model reads no scenario-file cell, so every NHIMG-only figure must be equal; figures that
involve another model (paired tests with v3, swap pairings, card sets defined by other models' inputs) may legitimately differ and are listed.
Run from the repository root: python3 -I results/2026-12-05-behavior-recode-11cards/scripts/nhimg_equality_check.py"""
import csv
R = "results/2026-12-05-behavior-recode-11cards/"
OLD = {"base": "results/2026-11-14-v2-baselines/java/output/", "cov": "results/2026-11-14-v2-coverage-completion/java/output/", "ea": "results/2026-11-14-v2-expert-agreement/output/",
       "una": "results/2026-11-26-unanchored-expert-agreement/output/", "fl": "results/2026-11-27-incident-pattern-floor-check/", "v2v3": "results/2026-11-28-v2-on-v3-inputs/output/",
       "sw1": "results/2026-11-14-v2-unknown-rule-swap/run1-v3-unknown-rule-nhimg/java/output/", "sw2": "results/2026-11-14-v2-unknown-rule-swap/run2-nhimg-unknown-rule-v3/java/output/",
       "sw3": "results/2026-11-14-v2-unknown-rule-swap/run3-v3-swap-vs-nhimg-NS3/java/output/", "r5": "results/2026-11-14-v2-report5-protocol-all-models/java/output/"}
NEW = {"base": R + "baselines/java/output/", "cov": R + "coverage-completion/java/output/", "ea": R + "expert-agreement/output/", "una": R + "unanchored-expert-agreement/output/",
       "fl": R + "incident-pattern-floor-check/", "v2v3": R + "v2-on-v3-inputs/output/", "sw1": R + "unknown-rule-swap/run1-v3-unknown-rule-nhimg/java/output/",
       "sw2": R + "unknown-rule-swap/run2-nhimg-unknown-rule-v3/java/output/", "sw3": R + "unknown-rule-swap/run3-v3-swap-vs-nhimg-NS3/java/output/", "r5": R + "report5-protocol-all-models/java/output/"}
rd = lambda p: list(csv.DictReader(open(p, encoding="utf-8")))
out = []; bad = 0
def cmp(tag, a, b, drop=()):
    global bad
    a = [{k: v for k, v in r.items() if k not in drop} for r in a]; b = [{k: v for k, v in r.items() if k not in drop} for r in b]
    ok = a == b; out.append("%s %s (%d rows)" % ("EQUAL    " if ok else "DIFFERENT", tag, len(a)))
    if not ok:
        bad += 1; n = 0
        for x, y in zip(a, b):
            if x != y and n < 3: out.append("    " + str({k: (x[k], y[k]) for k in x if x[k] != y.get(k)})[:300]); n += 1
# 1. NHIMG baseline, all eight configurations x 30 cards
for sec in ("base", "sw1", "sw2", "sw3"):
    cmp("%s nhimg_baseline.csv" % sec, rd(OLD[sec] + "nhimg_baseline.csv"), rd(NEW[sec] + "nhimg_baseline.csv"))
# 2. common-protocol stress rows and summaries of the NHIMG model
for f in ("perturbation_runs.csv", "perturbation_summary.csv"):
    a = [r for r in rd(OLD["cov"] + f) if r["model"] == "nhimg-based"]; b = [r for r in rd(NEW["cov"] + f) if r["model"] == "nhimg-based"]
    cmp("coverage %s, model nhimg-based" % f, a, b)
for f in ("mse_counts.csv", "mse_cards.csv", "mse_rates.csv"):
    a = [r for r in rd(OLD["cov"] + f) if r["model"] == "nhimg-based"]; b = [r for r in rd(NEW["cov"] + f) if r["model"] == "nhimg-based"]
    cmp("coverage %s, model nhimg-based (%s)" % (f, "empty: NHIMG has no MSE rows" if not a else "rows"), a, b)
# 3. expert agreement (anchored): NHIMG rows, all columns except the label text
for f in ("model_vs_expert_consensus.csv", "model_vs_consensus_and_researcher.csv", "rank_agreement_kendall_tau_b.csv", "partial_vs_full_by_group.csv", "partial_vs_full_difference_EXPLORATORY.csv", "model_reach.csv", "evidence_gap_vs_expert_NEI.csv", "alternative_range_reading_could_not_decide.csv"):
    a = rd(OLD["ea"] + f); b = rd(NEW["ea"] + f); k0 = list(a[0].keys())[0]
    cmp("anchored expert agreement %s, NHIMG rows (label column ignored)" % f, [r for r in a if r[k0].startswith("NHIMG")], [r for r in b if r[k0].startswith("NHIMG")], drop=("label",))
# 4. unanchored expert agreement: NHIMG model rows and the v3 minus NHIMG contrast (Holm family includes models whose inputs changed)
a = [r for r in rd(OLD["una"] + "primary_and_secondary_by_model.csv") if r["model"] == "Guide-based"]; b = [r for r in rd(NEW["una"] + "primary_and_secondary_by_model.csv") if r["model"] == "Guide-based"]
cmp("unanchored primary_and_secondary_by_model.csv, Guide-based (NHIMG) rows", a, b)
a = [r for r in rd(OLD["una"] + "qwk_with_each_expert_separately.csv") if r["model"] == "Guide-based"]; b = [r for r in rd(NEW["una"] + "qwk_with_each_expert_separately.csv") if r["model"] == "Guide-based"]
cmp("unanchored qwk_with_each_expert_separately.csv, Guide-based rows", a, b)
a = [r for r in rd(OLD["una"] + "confirmatory_C2.csv") if "Guide-based" in str(list(r.values())[1])]; b = [r for r in rd(NEW["una"] + "confirmatory_C2.csv") if "Guide-based" in str(list(r.values())[1])]
cmp("unanchored confirmatory_C2.csv, v3 minus Guide-based (NHIMG margin and Holm p)", a, b)
a = [r for r in rd(OLD["una"] + "sensitivities.csv") if "Guide-based" in str(list(r.values())[:3])]; b = [r for r in rd(NEW["una"] + "sensitivities.csv") if "Guide-based" in str(list(r.values())[:3])]
a = [r for r in a if "s29-gap" not in r.get("set", "").lower()]; b = [r for r in b if "s29-gap" not in r.get("set", "").lower()]
cmp("unanchored sensitivities.csv, Guide-based rows (S29 set excluded: label differs)", a, b)
# 5. floor check and Table IX NHIMG column
a = [r for r in rd(OLD["fl"] + "summary_by_model.csv") if r["model"] == "NHIMG-based"]; b = [r for r in rd(NEW["fl"] + "summary_by_model.csv") if r["model"] == "NHIMG-based"]
cmp("incident-pattern floor check summary, NHIMG-based", a, b)
def col(path):
    rows = [l for l in open(path).read().splitlines() if l.startswith("|") and not l.startswith("|---")]
    hdr = [c.strip() for c in rows[0].split("|")[1:-1]]; i = hdr.index("NHIMG-based")
    return [(r.split("|")[1].strip(), r.split("|")[1:-1][i].strip()) for r in rows[1:]]
cmp("Table IX NHIMG column (table1_style_side_by_side_arm2_all30.md)", [{"m": m, "v": v} for m, v in col(OLD["v2v3"] + "table1_style_side_by_side_arm2_all30.md")], [{"m": m, "v": v} for m, v in col(NEW["v2v3"] + "table1_style_side_by_side_arm2_all30.md")])
# 6. Report 5 protocol NHIMG ('guide-based') column, Arm 1 and Arm 2, all cards and the card-set split
a = [r for r in rd(OLD["r5"] + "report5_table_long.csv") if r["model"] == "guide-based"]; b = [r for r in rd(NEW["r5"] + "report5_table_long.csv") if r["model"] == "guide-based"]
out.append("Report 5 protocol, guide-based column (card sets are defined by v3-shared inputs, so the complete/gap split changes legitimately): old %d rows, new %d rows" % (len(a), len(b)))
for arm in ("arm2", "arm1"):
    for cs in ("all", "complete", "gap"):
        pa = [r for r in a if r["arm"] == arm and r["cardSet"] == cs]; pb = [r for r in b if r["arm"] == arm and r["cardSet"] == cs]
        out.append("   (%s, card set %s) %d rows old, %d rows new" % (arm, cs, len(pa), len(pb)))
    cmp("Report 5 protocol guide-based, %s, card set 'all' (all 30 cards)" % arm, [r for r in a if r["arm"] == arm and r["cardSet"] == "all"], [r for r in b if r["arm"] == arm and r["cardSet"] == "all"])
    ca = [r for r in a if r["arm"] == arm and r["cardSet"] in ("complete", "gap")]; cb = [r for r in b if r["arm"] == arm and r["cardSet"] in ("complete", "gap")]
    cmp("Report 5 protocol guide-based, %s, complete and gap card sets (membership depends on other models' inputs; may differ legitimately)" % arm, ca, cb)
open(R + "nhimg_equality_check.txt", "w").write("\n".join(out) + "\n")
print("\n".join(out)); print("DIFFERENT checks:", bad)
