"""Round-4 tracked edits (researcher comments of 2026-12-02). Reuses the helpers of round3.py (header part only)."""
import sys, re, html
SCR = '/Users/vinit.khera/nhi-experiment/docs/research/ieee/tools/'
src = open(SCR + 'round3_2026-12-01.py').read()
exec(src[:src.index('# ===== 1.')])          # defines trk, d, W, R, del_para, P, TBL, cell, A, fz, ...
trk.DATE = '2026-12-02T23:55:00Z'

# ---- 0. renumber the last two tables (new Table XX goes into Appendix A-G) ----
RXN = re.compile(r'\b(?:Tables?|TABLE)[  ](?:XIII and )?(XXI|XX)(?![-A-Za-z0-9])')
MAPN = {'XX': 'XXI', 'XXI': 'XXII'}
for s, e in reversed(trk.paragraphs(d)):
    p = d[s:e]
    if 'XX' not in p:
        continue
    h, at = trk.parse(p)
    t = trk.text_of(at)
    spans = [(m.start(1), m.end(1), MAPN[m.group(1)]) for m in RXN.finditer(t)]
    if spans:
        for s1, e1, new in sorted(spans, reverse=True):
            i = trk._split(at, s1); j = trk._split(at, e1)
            rpr = next((a['rpr'] for a in at[i:j] if a['type'] == 'text' and not a['dele']), '')
            for a in at[i:j]:
                if a['type'] == 'text':
                    a['dele'] = True
            at.insert(j, dict(type='text', text=new, rpr=rpr, wrap='CLAUDE', dele=False))
        d = d[:s] + trk.build(h, at) + d[e:]

# ---- 1. NHIMG paragraph (comments 160, 164, 167) ----
N = 'NHIMG-based model [11].'
R('on a 0-9 scale.', 'on a 0–9 scale.', needle=N)
R('Impact is the privilege of what the identity can do and its reach.',
  'Impact is the privilege of what the identity can do and its reach. The guide’s factor anchors are in Table XX (Appendix A-G).', needle=N)
R('The guide\'s 3x3 matrix is mapped to five levels, and five overrides rules.',
  'The guide’s 3×3 matrix gives five outcomes (Note, Low, Medium, High and Critical), which we map to the five risk levels Very low to Very high, and four override rules can only raise the result (Appendix A-G).', needle=N)
R('so that it would not inherit v3\'s reading of the cards with the assistance of an AI Agent and reviewed by the researcher.',
  'by an AI agent and reviewed by the researcher, so that it would not inherit v3’s reading of the cards.', needle=N)

# ---- 2. Equal-weight (199, 204) and privilege only (205) ----
EW = 'Equal-weight average. We take the mean'
R('the level is the total divided by 25, rounded.',
  'this total is still on the 0–100 signal scale, so dividing it by 25 and rounding gives a level from 0 (Very low) to 4 (Very high).', needle=EW)
R('This is the practice Hubbard and Evans criticize [7].',
  'This is the practice Hubbard and Evans criticize [7]: averaging treats ordinal scores as if they were measurements, and lets clean signals dilute a severe one. On S17, the severe privilege and consequence signals were averaged with eleven assumed-normal ones, which gave Low.', needle=EW)
R('The worst of permission depth, boundary crossing and the least-privilege gap,',
  'The worst of permission depth, boundary crossing and the least-privilege gap: level = max(D4.1, D4.2, D4.3) ÷ 25,')

# ---- 3. Blurred (223, 224) ----
R('(two points on the NHIMG-based model\'s 0–9 scale).',
  '(two points on the NHIMG-based model’s 0–9 scale). Unlike a wrong value, the model knows the value is uncertain, so this test shows whether a small, acknowledged uncertainty is enough to open a range or change the decision. Like every change, it is applied to one stated fact at a time and compared with the baseline (112 tests for v3; Table IX).',
  needle='Blurred (degraded): the model is told')

# ---- 4. Minimum evidence (240) ----
R('It finds the smallest sets of facts that still guarantee (a) at least the current level (the priority floor) or (b) exactly the current level (the exact category).',
  'It answers two questions. (a) Priority floor: what is the smallest set of verified facts that keeps the risk level from falling below the current level, whatever the other facts turn out to be? (b) Exact category: what is the smallest set that fixes the current level exactly, so that it can neither fall nor rise? A floor is enough to act on (the identity is at least this urgent); an exact category is needed to classify it.')

# ---- 5. Statistics (241) ----
R('Statistics. Cards are the unit of resampling. Intervals are 95% card-cluster (pairs) percentile bootstrap intervals with 10,000 resamples [12], given only when a group has at least 8 cards; smaller groups are reported as counts.',
  'Statistics. The tests on one card share that card’s other facts, so they are not independent; treating them as independent would overstate precision. We therefore resample whole cards: each interval is a 95% percentile bootstrap interval from 10,000 resamples of the cards (a card-cluster pairs bootstrap [12]), which needs no assumption about the shape of the distribution. Intervals are given only when a group has at least 8 cards, because intervals from fewer cards are unreliable; smaller groups are reported as counts.')

# ---- 6. Table X note (269) ----
R('INV INVESTIGATE; MON MONITOR_REMEDIATE; CRIT CRITICAL.',
  'How to read it: each row counts one model’s decision changes in the tests of Table IX. “Missing (up, down)” gives how many changes went to a more urgent and to a less urgent decision when one fact went missing; “Main moves” lists the most common changes with their counts (for v3, 18 went from HIGH to INVESTIGATE); “Wrong (up, down)” is the same for wrong values. The table shows that the models move in different directions even though their change rates are similar. INV INVESTIGATE; MON MONITOR_REMEDIATE; CRIT CRITICAL.')

# ---- 7. Dangling reference after the researcher's IV-E edit ----
R('The AI agents that assisted (Section IV-E) are not independent reviewers.',
  'The AI agents that assisted (AI use statement) are not independent reviewers.')

# ---- 8. New Appendix A-G: NHIMG-based model details (Table XX) ----
hs, he = trk.find_para(d, 'F. The models compared: formulas and what we observed')
HEAD_PPR = re.search(r'<w:pPr>.*?</w:pPr>', d[hs:he], re.S).group(0)
hh, hat = trk.parse(d[hs:he])
HEAD_RPR = next(a['rpr'] for a in hat if a['type'] == 'text' and not a['dele'])
SZ16 = '<w:rPr><w:sz w:val="16"/><w:szCs w:val="16"/></w:rPr>'
SC16 = '<w:rPr><w:smallCaps/><w:sz w:val="16"/><w:szCs w:val="16"/></w:rPr>'
CAP1 = '<w:pPr><w:keepNext/><w:spacing w:before="120"/><w:jc w:val="center"/></w:pPr>'
CAP2 = '<w:pPr><w:keepNext/><w:spacing w:after="60"/><w:jc w:val="center"/></w:pPr>'
rows = [
    ['Privilege (impact)', '9', 'Can change identity or access configuration tenant-wide or organization-wide (e.g., directory role assignment, permission to read all mailboxes), or holds a signing key trusted by production'],
    ['', '7', 'Write or delete access to production data stores or deployment pipelines, or broad read of regulated data'],
    ['', '5', 'Write access to a single production application’s resources'],
    ['', '3', 'Read access to internal, non-sensitive resources'],
    ['', '1', 'Read-only, single resource, no sensitive data, non-production with no path to production'],
    ['Exposure', 'Low', 'Managed identity or workload identity federation, no static secret'],
    ['', 'Medium', 'Static secret stored in a vault, network-restricted'],
    ['', 'High', 'Static secret in code, config files, CI variables or shared with a third party; any secret-scanning hit'],
    ['Age', 'Low', 'Short-lived or auto-rotated within policy'],
    ['', 'Medium', 'Rotated within the last year, has an expiry'],
    ['', 'High', 'No expiry, or not rotated for more than a year'],
    ['Ownership', 'Low', 'Active owner and backup owner, attested this cycle'],
    ['', 'Medium', 'Active owner, attestation overdue'],
    ['', 'High', 'Owner left or unknown; orphaned'],
    ['Usage', 'Low', 'Used regularly, matching its purpose, permissions largely used'],
    ['', 'Medium', 'Used, but with a large share of unused permissions'],
    ['', 'High', 'Dormant but enabled; or sudden use after dormancy, interactive human sign-in, or threat detection'],
]
appG = (P([('G. The NHIMG-based model: factors, matrix and overrides', HEAD_RPR)], HEAD_PPR)
        + P([('The NHI Mgmt Group guide [11] scores five factors from 0 to 9 (Table XX): privilege is the impact factor, and exposure, age, ownership and usage are the likelihood factors. Likelihood is their equal-weight mean. Impact and likelihood are each banded Low (below 3), Medium (3 to below 6) or High (6 to 9) and combined in the guide’s 3×3 matrix. With high impact, low, medium and high likelihood give Medium, High and Critical; with medium impact, Low, Medium and High; with low impact, Note, Low and Medium. We map the five outcomes Note, Low, Medium, High and Critical to the risk levels Very low to Very high. The guide does not say how the elements of privilege combine; our rule takes the worst of three channels: control over identity or access configuration, bounded by the criticality of what it reaches; write access, bounded by criticality; and read access, bounded by data sensitivity.', '')])
        + P([('Override rules.', '<w:rPr><w:b/><w:bCs/></w:rPr>'), (' The guide lists four overrides, which can only raise the result: (1) a valid credential found leaked is Critical until rotated; (2) a platform report of compromise is Critical; (3) a dormant identity with admin rights is at least High; (4) human use of an NHI raises usage to High. No card states a compromise report or human use, so overrides 2 and 4 never apply to S01–S30.', '')])
        + P([('TABLE XX', SZ16)], CAP1) + P([('NHIMG guide factor anchors [11]', SC16)], CAP2)
        + TBL([1060, 620, 3360], ['Factor', 'Score', 'Anchor'], rows, center_cols=(1,))
        + P([('Likelihood bands: Low 0–2, Medium 3–5, High 6–9. Anchors condensed from the guide; the within-band points used for each card are in the project repository.', SZ14)], NOTE_PPR))
hits = [(a, b) for a, b in trk.paragraphs(d) if html.unescape(''.join(re.findall(r'<w:t(?: [^>]*)?>([^<]*)</w:t>', d[a:b]))).strip() == 'Appendix B']
assert len(hits) == 1, len(hits)
bs, be = hits[0]
d = d[:bs] + appG + d[bs:]

# ---- 9. Replies ----
REPLIES = {
    160: 'Added: the sentence points to a new Appendix A-G with Table XX, the guide’s own anchors for privilege (impact) and the four likelihood factors (Low, Medium, High bands), taken from the archived guide page.',
    164: 'The guide’s 3×3 matrix has five outcomes: Note, Low, Medium, High and Critical. We map them to v3’s five risk levels, Very low to Very high. The sentence now says so, and Appendix A-G gives the full matrix.',
    167: 'Listed in Appendix A-G. The guide has four override rules, not five, so I corrected the sentence: (1) valid credential found leaked: Critical until rotated; (2) platform reports compromise: Critical; (3) dormant identity with admin rights: at least High; (4) human use of an NHI raises usage to High. Rules 2 and 4 never fire on our 30 cards.',
    199: 'Because the six categories are already averaged at that point: the total is the mean of the six category means, so it is still on the 0–100 signal scale. Dividing by 25 converts 0–100 into the five levels 0–4 (Very low to Very high), the same conversion every model uses. The sentence now says this.',
    204: 'Added: averaging treats ordinal scores as if they were measurements and lets clean signals dilute a severe one; on S17 the severe privilege and consequence signals were averaged with eleven assumed-normal ones, which gave Low.',
    205: 'Added: level = max(D4.1, D4.2, D4.3) ÷ 25.',
    223: 'Added the purpose: both use 25, but they test different things. Blurred tells the model the value is uncertain (a range), so it shows whether a small, acknowledged uncertainty opens a range or changes the decision. Wrong gives the model an incorrect value that it believes, so it shows the cost of an undetected error (false reassurance or unnecessary escalation).',
    224: 'Yes. Like every change, blurring is applied to one stated fact at a time and the decision is compared with the baseline: 112 tests for v3. The result is the “Blurred, decision changed” row of Table IX (21% for v3). The bullet now says this.',
    240: 'Rewritten as two questions: the priority floor is the smallest set of verified facts that keeps the level from falling below today’s, whatever the rest turn out to be; the exact category is the smallest set that pins the level so it can neither fall nor rise. A floor is enough to act on; the exact category is needed to classify.',
    241: 'Explained: tests on the same card share its other facts, so they are not independent; resampling whole cards keeps intervals honest. The bootstrap needs no distribution assumption, 10,000 resamples make the interval stable, and groups under 8 cards are reported as counts because intervals from so few cards are unreliable.',
    269: 'Added a “how to read it” note: each row counts one model’s decision changes (up = more urgent, down = less urgent) under one missing fact and under one wrong value, with the most common moves. The point of the table is that the models move in different directions even though their change rates in Table IX are similar.',
}
for cid, txt in REPLIES.items():
    d = trk.add_reply(W, d, str(cid), txt)

open(W + 'document.xml', 'w').write(d)
print('ok')
