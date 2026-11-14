"""Run the unchanged v3 perturbation reference on a variant input file.

Usage: python3 run_perturbation_variant.py <variant.json> <out.json>
Redirects perturbation_reference.load to the variant file; no reference code is modified.
"""
import json, os, sys
ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
sys.path.insert(0, os.path.join(ROOT, "docs", "nhi-v3-reference", "reference"))
import perturbation_reference as pr

variant = json.load(open(sys.argv[1]))
pr.load = lambda: variant
out = pr.main()
json.dump(out, open(sys.argv[2], "w"), indent=2)
for c in pr.CONDITIONS:
    print(c, out[c]["affected"], "of", out[c]["tests"], f"({out[c]['pct']}%)", "decision changed", out[c]["dec_changed"])
print("eligible scenarios", out["eligible"])
