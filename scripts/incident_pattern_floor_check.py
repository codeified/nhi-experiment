#!/usr/bin/env python3
"""Incident-pattern floor check (exploratory, post-hoc). Rule: DECISIONS.md, 2026-11-27.
Primary set: analysis-plan 12.2 breach-analogue tag (22 cards); main 19 and strict 7 are secondary; 8 untagged cards descriptive only.
Usage: python3 -I scripts/incident_pattern_floor_check.py <card_by_card csv> <primary_and_secondary csv> <outdir>"""
import csv, sys
L = {"Very low":0,"Low":1,"Moderate":2,"High":3,"Very high":4}
TAG22 = "S02 S03 S04 S05 S06 S07 S08 S09 S10 S14 S16 S17 S18 S19 S20 S21 S22 S23 S25 S26 S28 S30".split()
UNTAGGED = "S01 S11 S12 S13 S15 S24 S27 S29".split()
MAIN = "S02 S03 S04 S05 S07 S09 S10 S14 S16 S17 S18 S20 S21 S22 S23 S25 S26 S28 S30".split()
STRICT = "S21 S05 S02 S25 S23 S26 S04".split()
MODELS = [("v3","v3_range_(lowest_to_upper)","v3"),
 ("NHIMG-based","Guide-based_range_(lowest_to_upper)","Guide-based"),
 ("v1","v1_range_(lowest_to_upper)","v1"),
 ("Equal-weight average","Equal-weight average_range_(lowest_to_upper)","Equal-weight average"),
 ("Privilege only","Privilege only_range_(lowest_to_upper)","Privilege only"),
 ("Worst case","Worst case_range_(lowest_to_upper)","Worst case")]
def rng(s):
    a,_,b = s.partition(" to "); return L[a], L[b or a]
rows = {r["card"]:r for r in csv.DictReader(open(sys.argv[1]))}
prim = {(r["model"],r["model_level_used"]):r for r in csv.DictReader(open(sys.argv[2]))}
cons = {c:L[r["consensus_(median_of_two,_ties_to_higher)"]] for c,r in rows.items()}
out = sys.argv[3]
# reconciliation: below/above consensus on all 30 cards vs primary file
rec = []
for name,col,pk in MODELS:
    for idx,lvl in ((0,"lowest end"),(1,"upper end")):
        b = sum(rng(r[col])[idx] < cons[c] for c,r in rows.items())/30
        a = sum(rng(r[col])[idx] > cons[c] for c,r in rows.items())/30
        p = prim[(pk,lvl)]
        pb=p["model_below_consensus_(under_triage)"].split()[0]; pa=p["model_above_consensus_(over_triage)"].split()[0]
        ok = "%.2f"%b==pb and "%.2f"%a==pa
        rec.append((name,lvl,"%.2f"%b,pb,"%.2f"%a,pa,"OK" if ok else "MISMATCH"))
with open(out+"/reconciliation.csv","w",newline="") as f:
    w=csv.writer(f); w.writerow(["model","level","below_recomputed","below_in_primary_file","above_recomputed","above_in_primary_file","status"]); w.writerows(rec)
assert len(TAG22)==22 and len(UNTAGGED)==8 and not set(TAG22)&set(UNTAGGED) and set(MAIN)<=set(TAG22)
def tagof(c):
    t=["tag22"] if c in TAG22 else ["untagged"]
    if c in MAIN: t.append("main19")
    if c in STRICT: t.append("strict7")
    return "+".join(t)
with open(out+"/scenario_by_model.csv","w",newline="") as f:
    w=csv.writer(f); h=["scenario","set","expert_consensus","consensus_level"]
    for n,_,_ in MODELS: h += [n+" lowest",n+" upper",n+" miss"]
    h += ["v2 (reference) action level (not scored here)"]
    w.writerow(h)
    for c in TAG22+UNTAGGED:
        r=rows[c]; line=[c,tagof(c),r["consensus_(median_of_two,_ties_to_higher)"],cons[c]]
        for n,col,_ in MODELS:
            lo,up=rng(r[col]); line += [lo,up,"MISS" if lo<3 else ""]
        line.append(r["v2_(reference)_action_as_level"]); w.writerow(line)
SETS=[("tag22 (primary)",TAG22),("main19 (secondary)",MAIN),("strict7 (secondary)",STRICT),("untagged8 (descriptive only)",UNTAGGED)]
miss={s:{} for s,_ in SETS}; summ=[]
for n,col,_ in MODELS:
    line=[n]
    for s,cards in SETS:
        m=[c for c in cards if rng(rows[c][col])[0]<3]; miss[s][n]=m
        u=len([c for c in cards if rng(rows[c][col])[1]<3])
        line += [len(m),u]
    summ.append(line)
h=["model"]
for s,cards in SETS: h += [f"misses {s} (n/{len(cards)})",f"upper end also below High {s} (n/{len(cards)})"]
with open(out+"/summary_by_model.csv","w",newline="") as f:
    w=csv.writer(f); w.writerow(h); w.writerows(summ)
    w.writerow(["expert consensus (reference, cards below High)"]+sum([[len([c for c in cards if cons[c]<3]),"n/a"] for _,cards in SETS],[]))
with open(out+"/misses_by_model.txt","w") as f:
    for s,cards in SETS:
        f.write(f"== {s}\n")
        for n in miss[s]: f.write(f"{n}: {', '.join(miss[s][n]) or 'none'}\n")
        f.write("expert consensus below High: "+(", ".join(c for c in cards if cons[c]<3) or "none")+"\n")
for s in summ: print(s)
for r in rec: print(r)
print(open(out+"/misses_by_model.txt").read())
