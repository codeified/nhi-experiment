# Recount of the A->M and MSE figures from the saved Java row files (same author as the Java code: verification, not independent validation).
import csv, sys, statistics
d = sys.argv[1]
rows = list(csv.DictReader(open(d + "/v2ref_a2m_rows.csv")))
ok = True
for pol in ("native", "shared"):
    for arm in ("arm1", "arm2"):
        for fam in ("F3a", "F3b"):
            r = [x for x in rows if x["policy"] == pol and x["arm"] == arm and x["family"] == fam and x["status"] == "T"]
            up = sum(int(x["pertHigh"]) > int(x["baseHigh"]) for x in r)
            gap = sum(x["baseGap"] == "false" and x["pertGap"] == "true" for x in r)
            ch = sum(x["baseDecision"] != x["pertDecision"] for x in r)
            s = [x for x in csv.DictReader(open(d + "/v2ref_a2m_summary.csv")) if x["policy"] == pol and x["arm"] == arm and x["family"] == fam][0]
            m = (len(r), up, gap, ch) == (int(s["testsT"]), int(s["upperRaised"]), int(s["gapOpened"]), int(s["decisionChanged"]))
            ok &= m
            print(pol, arm, fam, "tests", len(r), "upper raised", up, "gap opened", gap, "decision changed", ch, "MATCH" if m else "MISMATCH")
cards = list(csv.DictReader(open(d + "/v2ref_mse_cards.csv")))
sets = list(csv.DictReader(open(d + "/v2ref_mse_sets.csv")))
for c in csv.DictReader(open(d + "/v2ref_mse_counts.csv")):
    cs = [x for x in cards if (x["arm"], x["target"], x["rule"]) == (c["arm"], c["target"], c["rule"]) and x["status"] == "SOLVED"]
    sz = [int(x["minimumSize"]) for x in cs]
    # sizes of the recorded sets must equal minimumSize and the number of sets must equal setsAtMinimum
    good = int(c["solved"]) == len(cs)
    for x in cs:
        ss = [y for y in sets if (y["arm"], y["target"], y["rule"], y["scenarioId"]) == (x["arm"], x["target"], x["rule"], x["scenarioId"])]
        good &= len(ss) == int(x["setsAtMinimum"]) and all(int(y["size"]) == int(x["minimumSize"]) == len(y["units"].split()) for y in ss)
        good &= "D4.3" not in x["appearingUnits"].split()
    if sz:
        good &= (min(sz), max(sz), round(statistics.mean(sz), 4)) == (int(c["minSizeMin"]), int(c["minSizeMax"]), round(float(c["minSizeMean"]), 4))
    ok &= good
    print("MSE", c["arm"], c["target"], c["rule"], "solved", len(cs), "sizes", sz, "MATCH" if good else "MISMATCH")
print("ALL MATCH" if ok else "MISMATCHES")
