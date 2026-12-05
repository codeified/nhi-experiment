"""Round 7 (2026-12-05): references renumbered in first-cited order (IEEE), [22] widened to the ATT&CK
Enterprise matrix (it is cited for T1078.004, T1098.001 and T1552; pages checked 2026-12-05, content v20.1),
and Table XVI rows for the 11-card recode run and the two-extremes run (commit 75d4f89).
Number changes are tracked; the reference-list paragraphs are reordered physically (not tracked) so that
accepting all changes leaves the list in numeric order."""
import sys, re, html
SCR = '/private/tmp/claude-501/-Users-vinit-khera-nhi-experiment/361562d6-1c3a-4857-9a24-2e571e36f949/scratchpad/'
s6 = open(SCR + 'round6b.py').read()
exec(s6[:s6.index('# ---- Abstract')])          # helpers: trk, d, W, R, cell, insert_row_after, TX, A
trk.DATE = '2026-12-05T23:00:00Z'

# ---- 1. [22] text (before renumbering, while it is still [22]) ----
R('MITRE, “Valid Accounts, Technique T1078 – Enterprise,” MITRE ATT&CK. [Online]. Available: https://attack.mitre.org/techniques/T1078/ Accessed: Nov. 29, 2026.',
  'The MITRE Corporation, “Enterprise matrix,” MITRE ATT&CK, content v20.1 (techniques T1078.004, T1098.001, T1552). [Online]. Available: https://attack.mitre.org/matrices/enterprise/ Accessed: Dec. 5, 2026.')

# ---- 2. renumber in first-cited order ----
ORDER = [1, 2, 3, 4, 18, 20, 19, 5, 6, 7, 22, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 21]
MAP = {old: i + 1 for i, old in enumerate(ORDER)}
assert sorted(MAP) == list(range(1, 23))
RX = re.compile(r'\[(\d{1,2})(?=(?:, p\. \d+)?\])')
changed = 0
for s, e in reversed(trk.paragraphs(d)):
    p = d[s:e]
    if '[' not in p:
        continue
    h, at = trk.parse(p)
    t = trk.text_of(at)
    spans = [(m.start(1), m.end(1), str(MAP[int(m.group(1))])) for m in RX.finditer(t)
             if int(m.group(1)) in MAP and MAP[int(m.group(1))] != int(m.group(1))]
    if not spans:
        continue
    for s1, e1, new in sorted(spans, reverse=True):
        i = trk._split(at, s1); j = trk._split(at, e1)
        rpr = next((a['rpr'] for a in at[i:j] if a['type'] == 'text' and not a['dele']), '')
        for a in at[i:j]:
            if a['type'] == 'text':
                a['dele'] = True
        at.insert(j, dict(type='text', text=new, rpr=rpr, wrap='CLAUDE', dele=False))
        changed += 1
    d = d[:s] + trk.build(h, at) + d[e:]
print('number changes', changed)

# ---- 3. reorder the reference list by its (new) label ----
ps = trk.paragraphs(d)
idx = [k for k, (a, b) in enumerate(ps) if TX(d[a:b]).strip() == 'References']
assert len(idx) == 1
refs = []
for a, b in ps[idx[0] + 1:]:
    m = re.match(r'\[(\d+)\]', TX(d[a:b]))
    if not m:
        break
    refs.append((int(m.group(1)), a, b))
assert sorted(n for n, _, _ in refs) == list(range(1, 23)), [n for n, _, _ in refs]
start, end = refs[0][1], refs[-1][2]
gaps = [d[refs[k][2]:refs[k + 1][1]] for k in range(len(refs) - 1)]
assert all(g.strip() == '' for g in gaps)
d = d[:start] + ''.join(d[a:b] for n, a, b in sorted(refs)) + d[end:]

# ---- 4. Table XVI rows ----
LAST = 'v2 on the v3 inputs: minimum evidence and assumed normal to missing (post hoc)'
insert_row_after('Commit', LAST, ['All unstated signals normal against all missing (post hoc)', '75d4f89'])
insert_row_after('Commit', LAST, ['Behavior recode of 11 cards: all models rerun (post hoc)', '75d4f89'])
open(W + 'document.xml', 'w').write(d)
print('ok')
