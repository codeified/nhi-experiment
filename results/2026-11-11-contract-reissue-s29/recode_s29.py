"""Write a copy of scenarios_v3_signals.json with S29 D4.3 = R [25, 100] in both arms (researcher, 2026-11-11).

Usage: python3 recode_s29.py <in.json> <out.json>
Keeps the existing format (indent 1, no trailing newline); fails if the source cell is not S 25.
"""
import json, sys

data = json.load(open(sys.argv[1]))
for arm in ("arm1", "arm2"):
    cell = data["scenarios"]["S29"][arm]["D4.3"]
    assert cell == {"prov": "S", "value": 25}, cell
    data["scenarios"]["S29"][arm]["D4.3"] = {"prov": "R", "value": [25, 100]}
with open(sys.argv[2], "w") as f:
    f.write(json.dumps(data, indent=1))
