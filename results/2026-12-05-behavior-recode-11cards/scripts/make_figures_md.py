"""Builds paper_figures_changed.md and figures_11_vs_10.md directly from saved output files (no typed figures). ORIGINAL = committed pre-recode runs.
Run from the repository root."""
import csv, re
R = "results/2026-12-05-behavior-recode-11cards/"; R10 = "results/2026-12-05-behavior-recode-10cards/"
rd = lambda p: list(csv.DictReader(open(p, encoding="utf-8")))
def tbl(path):
    rows = [l for l in open(path).read().splitlines() if l.startswith("|") and not l.startswith("|---")]
    return [[c.strip() for c in r.split("|")[1:-1]] for r in rows]
def md_rows(a, b, title):
    out = ["\n### " + title + "\n"]
    ha = a[0]
    for ra, rb in zip(a[1:], b[1:]):
        ch = [(ha[i], ra[i], rb[i]) for i in range(len(ha)) if ra[i] != rb[i]]
        if ch: out.append("- **%s**: " % ra[0] + "; ".join("%s: %s to %s" % c for c in ch))
    return out
def csv_changes(pa, pb, keycols, cols, title, filt=None):
    out = ["\n### " + title + "\n"]; a = rd(pa); b = rd(pb)
    kb = {tuple(r[k] for k in keycols): r for r in b}
    for r in a:
        k = tuple(r[c] for c in keycols)
        if filt and not filt(r): continue
        if k in kb:
            ch = [(c, r[c], kb[k][c]) for c in cols if c in r and r[c] != kb[k][c]]
            if ch: out.append("- **%s**: " % " | ".join(k) + "; ".join("%s: %s to %s" % c for c in ch))
        else: out.append("- **%s**: row absent after" % " | ".join(k))
    return out
def build(old, new, head, outpath, pn_old=None):
    L = [head]
    # 1 paper_numbers (script-computed from saved outputs)
    pn = rd(R + "paper_numbers_before_after.csv")
    L.append("\n### A. Items computed by `scripts/paper_numbers.py` (changed only)\n\n| Group | Item | Before | After |\n|---|---|---|---|")
    if pn_old:
        po = {(r["group"], r["item"]): r["after"] for r in rd(pn_old)}
        for r in pn:
            b = po.get((r["group"], r["item"]))
            if b != r["after"]: L.append("| %s | %s | %s | %s |" % (r["group"], r["item"], str(b).replace("|", "/"), r["after"].replace("|", "/")))
    else:
        for r in pn:
            if r["status"] == "CHANGED": L.append("| %s | %s | %s | %s |" % (r["group"], r["item"], r["before"].replace("|", "/"), r["after"].replace("|", "/")))
    # 2 Table IX side by side (rows changed)
    L += md_rows(tbl(old["t1"]), tbl(new["t1"]), "B. Table IX style (six models plus v2), rows with a change (columns: " + " / ".join(tbl(old["t1"])[0][1:]) + ")")
    # 3 counts inside range
    L += csv_changes(old["cnt"], new["cnt"], ["model"], ["lowest_end_below_consensus", "lowest_end_equal", "lowest_end_above_consensus", "consensus_within_model_range"], "C. Counts below / equal / above the consensus and consensus inside the model range (counts_below_equal_above_in_range.csv)")
    L.append("\nAll rows of the new file:\n")
    for r in rd(new["cnt"]): L.append("- %s: below %s, equal %s, above %s, consensus inside range %s of %s" % (r["model"], r["lowest_end_below_consensus"], r["lowest_end_equal"], r["lowest_end_above_consensus"], r["consensus_within_model_range"], r["n_cards"]))
    # 4 unanchored agreement
    L += csv_changes(old["una"], new["una"], ["model", "model_level_used"], ["qwk_with_consensus", "gwet_ac2", "exact_agreement", "model_below_consensus_(under_triage)", "model_above_consensus_(over_triage)", "kendall_tau_b"], "D. Agreement with the consensus (primary_and_secondary_by_model.csv), changed rows")
    L += csv_changes(old["c2"], new["c2"], ["contrast"] if "contrast" in rd(new["c2"])[0] else [list(rd(new["c2"])[0].keys())[1]], [c for c in rd(new["c2"])[0].keys() if c.startswith(("estimate", "bootstrap", "holm"))], "E. Confirmatory contrasts (confirmatory_C2.csv), changed rows")
    # 5 MSE
    L += csv_changes(old["mse"], new["mse"], ["model", "arm", "target", "rule"], ["eligible", "ineligibleGap", "trivial", "notAchievable", "notAchievableIds", "solved", "minSizeMin", "minSizeMedian", "minSizeMax"], "F. Minimum sufficient evidence, coverage run (mse_counts.csv), changed rows", filt=lambda r: r["arm"] in ("arm2", "cards"))
    # 6 floor check
    L += csv_changes(old["fl"], new["fl"], ["model"], [c for c in rd(new["fl"])[0].keys() if c != "model"], "G. Incident-pattern floor check (summary_by_model.csv), changed rows")
    def exact(path):
        out = {}
        for r in rd(path):
            if r["target"] == "exact-category" and r["rule"] == "evidence-only" and r["arm"] in ("arm2", "cards"):
                out[r["model"]] = "%d/%d" % (int(r["solved"]) + int(r["trivial"]), int(r["eligible"]))
        return out
    def f3(path):
        out = {}
        for r in rd(path):
            if r["unit"] == "ALL" and r["family"] in ("F3a", "F3b") and r["arm"] in ("arm2", "cards"):
                out[(r["model"], r["family"])] = "tests %s, decisions changed %s, up %s, gap opened %s, upper changed %s" % (r["testsT"], r["decisionChanged"], r["up"], r["gapOpened"], r["highChanged"])
        return out
    fa, fb = f3(old["mse"].replace("mse_counts", "perturbation_summary")), f3(new["mse"].replace("mse_counts", "perturbation_summary"))
    L.append("\n### I. Assumed normal to missing (Table XII), perturbation_summary.csv, all units, Arm 2\n")
    for k in fa: L.append("- **%s %s**: %s%s" % (k[0], k[1], fa[k], "" if fa[k] == fb.get(k) else "  =>  " + str(fb.get(k))))
    ea, eb = exact(old["mse"]), exact(new["mse"])
    L.append("\n### H. Exact category from evidence alone, (solved + trivial) / eligible, from mse_counts.csv (evidence-only, Arm 2)\n")
    for m in ea: L.append("- **%s**: %s to %s%s" % (m, ea[m], eb.get(m), "" if ea[m] == eb.get(m) else "  (changed)"))
    open(outpath, "w").write("\n".join(L) + "\n")
ORIG = {"t1": "results/2026-11-28-v2-on-v3-inputs/output/table1_style_side_by_side_arm2_all30.md", "cnt": "results/2026-11-28-v2-on-v3-inputs/output/counts_below_equal_above_in_range.csv",
        "una": "results/2026-11-26-unanchored-expert-agreement/output/primary_and_secondary_by_model.csv", "c2": "results/2026-11-26-unanchored-expert-agreement/output/confirmatory_C2.csv",
        "mse": "results/2026-11-14-v2-coverage-completion/java/output/mse_counts.csv", "fl": "results/2026-11-27-incident-pattern-floor-check/summary_by_model.csv"}
def at(root): return {"t1": root + "v2-on-v3-inputs/output/table1_style_side_by_side_arm2_all30.md", "cnt": root + "v2-on-v3-inputs/output/counts_below_equal_above_in_range.csv",
        "una": root + "unanchored-expert-agreement/output/primary_and_secondary_by_model.csv", "c2": root + "unanchored-expert-agreement/output/confirmatory_C2.csv",
        "mse": root + "coverage-completion/java/output/mse_counts.csv", "fl": root + "incident-pattern-floor-check/summary_by_model.csv"}
build(ORIG, at(R), "# Figures that change against the ORIGINAL (pre-recode, committed coding-rule-v2) values: 11-card behavior recode, NHIMG usage codes at original values (post hoc, exploratory)\n\nEvery figure below is copied by script from saved output files (`scripts/make_figures_md.py`, `scripts/paper_numbers.py`); nothing is typed. Arm 2 unless stated. 'Before' = the committed originals named in `run.json`; 'After' = this folder. NHIMG-only figures are all equal to the original (`nhimg_equality_check.txt`).", R + "paper_figures_changed.md")
# 11 vs 10: use the 10-card paper_numbers csv as 'old'
build(at(R10), at(R), "# Figures that differ between the 10-card run and the 11-card run (S23 added), copied by script from saved outputs\n\n'Before' = results/2026-12-05-behavior-recode-10cards, 'After' = this folder.", R + "figures_11_vs_10.md", pn_old=R10 + "paper_numbers_before_after.csv")
