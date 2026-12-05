"""Critic fixes (docs/critique/2026-11-29-critique-round2-tables.md, F1-F3, F5-F10) as tracked changes; updates two of Claude's own reply texts."""
import sys, re, html
sys.path.insert(0, '/Users/vinit.khera/nhi-experiment/docs/research/ieee/tools')
import trk

W = sys.argv[1].rstrip('/') + '/word/'
trk.DATE = '2026-11-30T00:40:00Z'
d = open(W + 'document.xml').read()
trk._id[0] = max(int(x) for x in re.findall(r'w:id="(\d+)"', d)) + 100


def rx_of(s):
    return re.compile(''.join('[  ]' if ch == ' ' else re.escape(ch) for ch in s))


def fz(text, s):
    hits = [m.group(0) for m in rx_of(s).finditer(text)]
    assert len(hits) == 1, ('fuzzy count', len(hits), s[:70])
    return hits[0]


def find_para_fz(d, needle):
    rx = rx_of(needle); hits = []
    for s, e in trk.paragraphs(d):
        p = d[s:e]
        if '<w:tbl' in p:
            continue
        raw = html.unescape(''.join(re.findall(r'<w:t(?: [^>]*)?>([^<]*)</w:t>', p))).replace(' ', ' ')
        if needle.split()[0] not in raw:
            continue
        h, at = trk.parse(p)
        if rx.search(trk.text_of(at)):
            hits.append((s, e))
    assert len(hits) == 1, ('para hits', len(hits), needle[:60])
    return hits[0]


trk.find_para = find_para_fz


def R(old, new, needle=None):
    global d
    d = trk.edit(d, needle or old, lambda at: trk.replace(at, fz(trk.text_of(at), old), new))


# F1 Table II note
R('The mapping is carried over from the earlier 18-signal model (D1.2 and D3.2 absorb its D2.4 and D3.4) and is our own choice, not a compliance claim.',
  'The mapping follows the earlier 18-signal model’s mapping table, condensed to one row per group (D1.2 and D3.2 absorb its D2.4 and D3.4); the least-privilege gap and the agentic mapping are new in v3. The mapping is our own choice, not a compliance claim.')
# F2 Table V gap row
R('Collect the missing facts; the upper level orders the queue',
  'Collect the missing facts; if the lowest level is already High, act now and confirm. The upper level orders the queue')
# F3 + F10a arms paragraph
R('The coding rule makes it missing, and this coding (Arm 2)', 'Under the coding rule, “not stated” is missing, and this coding (Arm 2)')
R('Because it is the largest single assumption in the coding, we also ran', 'Because this one choice changes 17 cells, we also ran')
# F5 missing permissions
R('If the card says nothing about what the identity can do (neither permission depth nor boundary crossing is stated or applicable), and the stated facts already make likelihood at least Moderate, the high pass assumes full permission depth (100).',
  'If the card states neither permission signal (permission depth and boundary crossing are both assumed normal or not applicable), and the low pass already gives a likelihood of at least Moderate, the high pass sets permission depth to 100.')
# F6 opinion label
R('there are no outcome records from which to estimate how likely an identity is to be compromised, or what that would cost,',
  'this study has no outcome records from which to estimate how likely an identity is to be compromised, or what that would cost (and, in our judgment, few organizations have them),')
# F7 Table XIX cells
R('On its own data, any missing fact sent the card to its evidence-gap action (82% of tests)',
  'On its own data, a missing fact sent a complete card to its evidence-gap action; the decision changed in 82% of tests')
R('Cannot prioritize: 27 of 30 cards at HIGH or above', 'Little separation: 27 of 30 cards at HIGH or above')
# F8
R('as Cox [6] and Hubbard and Evans [7] show.', 'as Cox [6] shows and Hubbard and Evans [7] argue.')
R('The risk level and the decision are kept separate, as CISA’s Stakeholder-Specific Vulnerability Categorization (SSVC) recommends [9]: a decision tree that ends in an action rather than a score.',
  'The risk level and the decision are kept separate, following CISA’s Stakeholder-Specific Vulnerability Categorization (SSVC) [9], which ends prioritization in an action rather than a score.')
# F9
R('describes three ways to express risk:', 'describes three assessment approaches:')
# F10b sensitivity checks are in Table XX
R('in every pre-specified sensitivity check (Table XIII).', 'in every pre-specified sensitivity check (Tables XIII and XX).')

open(W + 'document.xml', 'w').write(d)

c = open(W + 'comments.xml').read()
pairs = [
    ('It is the largest single assumption in the coding, so we kept it as a side check of how much that one choice matters.',
     'It changes 17 cells, so we kept it as a side check of how much that one choice matters.'),
    ('Simplified: “If the card says nothing about what the identity can do (neither permission depth nor boundary crossing is stated or applicable), and the stated facts already make likelihood at least Moderate, the high pass assumes full permission depth (100).”',
     'Simplified: “If the card states neither permission signal (permission depth and boundary crossing are both assumed normal or not applicable), and the low pass already gives a likelihood of at least Moderate, the high pass sets permission depth to 100.”'),
]
for a, b in pairs:
    a2, b2 = trk.E(a), trk.E(b)
    assert c.count(a2) == 1, a[:50]
    c = c.replace(a2, b2)
open(W + 'comments.xml', 'w').write(c)
print('ok')
