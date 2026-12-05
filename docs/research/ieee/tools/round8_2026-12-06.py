"""Round 8 (2026-12-05): Table XVI commit hashes after the history rewrite (docs/context/commit-hash-map-2026-12-05.md).
Existing rows: tracked replacement. The two rows Claude inserted in round 7 (tracked insertions, never accepted):
their hash is corrected inside the insertion itself."""
import sys, re, html
SCR = '/private/tmp/claude-501/-Users-vinit-khera-nhi-experiment/361562d6-1c3a-4857-9a24-2e571e36f949/scratchpad/'
s6 = open(SCR + 'round6b.py').read()
exec(s6[:s6.index('# ---- Abstract')])
trk.DATE = '2026-12-06T00:30:00Z'
OLD_ROWS = {'Recoded inputs': ('fac5b58', '9d39876'),
            'One-fact tests and minimum evidence, all models': ('b702eb8', 'd0734b2'),
            'S29 sensitivity': ('c764007', '483ee18'),
            'Expert plan (committed before ratings)': ('4ec33b6', 'ef15caf'),
            'Expert agreement analysis': ('05b8280', 'd192a0d'),
            'Azure lab extraction and scoring; breach-pattern check': ('9018255', '26adc3e'),
            'v2 on the v3 inputs (post hoc)': ('18063ab', '45d2cd2'),
            'v2 on the v3 inputs: minimum evidence and assumed normal to missing (post hoc)': ('6f6fe2c', '8d76f07')}
for row, (o, n) in OLD_ROWS.items():
    cell('Commit', row, 1, o, n)
ts, te = find_table('Commit')
t = d[ts:te]
assert t.count('>75d4f89<') == 2, t.count('>75d4f89<')
d = d[:ts] + t.replace('>75d4f89<', '>b7b94e4<') + d[te:]
open(W + 'document.xml', 'w').write(d)
print('ok')
