"""Run the unchanged v3 Python reference on a variant input file and compare with a baseline.

Usage: python3 run_reference_variant.py <variant.json> <out.json>
Imports docs/nhi-v3-reference/reference/nhi_v3_reference.py without modifying it.
"""
import json, os, sys
ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
sys.path.insert(0, os.path.join(ROOT, "docs", "nhi-v3-reference", "reference"))
import nhi_v3_reference as ref

def score(data):
    return {sid: {arm: ref.run(sc[arm]) for arm in ("arm1", "arm2")}
            for sid, sc in sorted(data["scenarios"].items())}

base_data = ref.load()
var_data = json.load(open(sys.argv[1]))
base, var = score(base_data), score(var_data)
labels = {sid: sc["expected_action_report5"] for sid, sc in base_data["scenarios"].items()}
changed = {sid: {arm: {"before": base[sid][arm], "after": var[sid][arm]}
                 for arm in ("arm1", "arm2") if base[sid][arm] != var[sid][arm]}
           for sid in base}
changed = {k: v for k, v in changed.items() if v}
agree = {name: {arm: sum(r[sid][arm]["decision"] == labels[sid] for sid in r) for arm in ("arm1", "arm2")}
         for name, r in (("before", base), ("after", var))}
gaps = {name: {arm: sum(r[sid][arm]["evidence_gap"] for sid in r) for arm in ("arm1", "arm2")}
        for name, r in (("before", base), ("after", var))}
out = {"changed_scenarios": changed, "agreement_with_report5_labels": agree, "evidence_gaps": gaps,
       "report5_label_S29": labels["S29"], "variant_results": var}
json.dump(out, open(sys.argv[2], "w"), indent=2)
print(json.dumps({k: out[k] for k in ("changed_scenarios", "agreement_with_report5_labels", "evidence_gaps", "report5_label_S29")}, indent=2))
