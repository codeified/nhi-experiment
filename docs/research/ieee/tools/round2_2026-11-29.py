"""Round-2 tracked edits to main.docx (document.xml + comment replies). Run on a fresh unzip in sys.argv[1]."""
import sys, re, html
sys.path.insert(0, '/Users/vinit.khera/nhi-experiment/docs/research/ieee/tools')
import trk

ROOT = sys.argv[1].rstrip('/') + '/'
W = ROOT + 'word/'
trk.DATE = '2026-11-29T23:50:00Z'
trk._id[0] = 8000
NB = ' '
d = open(W + 'document.xml').read()


def A():
    return 'w:author="%s" w:date="%s"' % (trk.AUTH, trk.DATE)


def rep_spans(at, spans):
    """spans: list of (start, end, new) on accepted text; applied right to left."""
    for s, e, new in sorted(spans, reverse=True):
        i = trk._split(at, s); j = trk._split(at, e)
        rpr = next((a['rpr'] for a in at[i:j] if a['type'] == 'text' and not a['dele']), None)
        if rpr is None:
            prev = [a for a in at[:j] if a['type'] == 'text']
            rpr = prev[-1]['rpr'] if prev else ''
        for a in at[i:j]:
            if a['type'] == 'text':
                a['dele'] = True
        if new:
            at.insert(j, dict(type='text', text=new, rpr=rpr, wrap='CLAUDE', dele=False))


def all_paras(d):
    return trk.paragraphs(d)


def accepted(p):
    h, at = trk.parse(p)
    return trk.text_of(at)


# ---------- 1. Renumber tables (old -> new) ----------
MAP = {'I': 'I', 'II': 'III', 'III': 'VI', 'IV': 'IX', 'V': 'X', 'VI': 'XI', 'VII': 'XII', 'VIII': 'XIII',
       'IX': 'XIV', 'X': 'XV', 'XI': 'XVI', 'XII': 'XVII', 'XIII': 'XX', 'XIV': 'XXI'}
RX = re.compile(r'\b(?:Tables?|TABLE)[  ](XIV|XIII|XII|XI|X|IX|VIII|VII|VI|V|IV|III|II|I)(?![-A-Za-z0-9])')
renum_log = []
for s, e in reversed(all_paras(d)):
    p = d[s:e]
    raw = html.unescape(''.join(re.findall(r'<w:t(?: [^>]*)?>([^<]*)</w:t>', p)))
    if 'able' not in raw and 'ABLE' not in raw:
        continue
    h, at = trk.parse(p)
    t = trk.text_of(at)
    spans = []
    for m in RX.finditer(t):
        old = m.group(1); new = MAP[old]
        if new != old:
            spans.append((m.start(1), m.end(1), new)); renum_log.append(m.group(0) + ' -> ' + new)
    if spans:
        rep_spans(at, spans)
        d = d[:s] + trk.build(h, at) + d[e:]


# ---------- helpers for content (space-insensitive: ' ' matches NBSP) ----------
def fz(text, s):
    rx = re.compile(''.join('[  ]' if ch == ' ' else re.escape(ch) for ch in s))
    hits = [m.group(0) for m in rx.finditer(text)]
    assert len(hits) == 1, ('fuzzy count', len(hits), s[:70])
    return hits[0]


_orig_find = trk.find_para


def find_para_fz(d, needle):
    hits = []
    rx = re.compile(''.join('[  ]' if ch == ' ' else re.escape(ch) for ch in needle))
    for s, e in trk.paragraphs(d):
        p = d[s:e]
        if '<w:tbl' in p:
            continue
        raw = html.unescape(''.join(re.findall(r'<w:t(?: [^>]*)?>([^<]*)</w:t>', p)))
        if needle.split()[0] not in raw.replace(' ', ' '):
            continue
        h, at = trk.parse(p)
        if rx.search(trk.text_of(at)):
            hits.append((s, e))
    assert len(hits) == 1, ('para hits', len(hits), needle[:60])
    return hits[0]


trk.find_para = find_para_fz


def R(needle, old, new):
    global d
    def f(at):
        trk.replace(at, fz(trk.text_of(at), old), new)
    d = trk.edit(d, needle, f)


def INS(needle, anchor, new):
    global d
    def f(at):
        trk.insert_after(at, fz(trk.text_of(at), anchor), new)
    d = trk.edit(d, needle, f)


def para_after(needle, xml):
    global d
    s, e = trk.find_para(d, needle)
    d = d[:e] + xml + d[e:]


def del_para(needle):
    global d
    s, e = trk.find_para(d, needle)
    h, at = trk.parse(d[s:e])
    for a in at:
        if a['type'] == 'text':
            a['dele'] = True
    p = trk.build(h, at)
    mark = '<w:del w:id="%s" %s/>' % (trk.nid(), A())
    pp = re.search(r'<w:pPr>.*?</w:pPr>', p, re.S).group(0)
    if '<w:rPr>' in pp:
        pp2 = pp.replace('<w:rPr>', '<w:rPr>' + mark, 1)
    else:
        pp2 = pp.replace('</w:pPr>', '<w:rPr>' + mark + '</w:rPr></w:pPr>')
    p = p.replace(pp, pp2, 1)
    d = d[:s] + p + d[e:]


BODY_PPR = '<w:pPr><w:spacing w:after="60"/><w:ind w:firstLine="200"/><w:jc w:val="both"/></w:pPr>'
FORM_PPR = '<w:pPr><w:spacing w:after="20"/><w:jc w:val="center"/></w:pPr>'
CAP1_PPR = '<w:pPr><w:keepNext/><w:spacing w:before="120"/><w:jc w:val="center"/></w:pPr>'
CAP2_PPR = '<w:pPr><w:keepNext/><w:spacing w:after="60"/><w:jc w:val="center"/></w:pPr>'
SZ16 = '<w:rPr><w:sz w:val="16"/><w:szCs w:val="16"/></w:rPr>'
SC16 = '<w:rPr><w:smallCaps/><w:sz w:val="16"/><w:szCs w:val="16"/></w:rPr>'
BOLD = '<w:rPr><w:b/><w:bCs/></w:rPr>'
ITAL = '<w:rPr><w:i/><w:iCs/></w:rPr>'


def P(runs, ppr=BODY_PPR):
    return trk.new_para(ppr, runs)


def note_ppr():
    s, e = trk.find_para(d, 'INV INVESTIGATE; MON MONITOR_REMEDIATE; CRIT CRITICAL. Wrong')
    return re.search(r'<w:pPr>.*?</w:pPr>', d[s:e], re.S).group(0)


NOTE_PPR = '<w:pPr><w:spacing w:after="80"/></w:pPr>'
SZ14 = '<w:rPr><w:sz w:val="14"/><w:szCs w:val="14"/></w:rPr>'


def NOTE(text):
    return P([(text, SZ14)], NOTE_PPR)


def cell(text, w, top, bottom, bold, center):
    def bd(side, on):
        return ('<w:%s w:val="single" w:sz="4" w:space="0" w:color="000000"/>' % side) if on else \
               ('<w:%s w:val="none" w:sz="0" w:space="0" w:color="FFFFFF"/>' % side)
    tcpr = ('<w:tcPr><w:tcW w:w="%d" w:type="dxa"/><w:tcBorders>%s%s%s%s</w:tcBorders><w:tcMar><w:top w:w="20" w:type="dxa"/>'
            '<w:left w:w="50" w:type="dxa"/><w:bottom w:w="20" w:type="dxa"/><w:right w:w="50" w:type="dxa"/></w:tcMar></w:tcPr>') % (
        w, bd('top', top), bd('left', False), bd('bottom', bottom), bd('right', False))
    rpr = '<w:rPr>%s<w:sz w:val="15"/><w:szCs w:val="15"/></w:rPr>' % ('<w:b/><w:bCs/>' if bold else '')
    ppr = '<w:pPr>%s<w:rPr><w:ins w:id="%s" %s/></w:rPr></w:pPr>' % ('<w:jc w:val="center"/>' if center else '', trk.nid(), A())
    return '<w:tc>%s<w:p>%s<w:ins w:id="%s" %s><w:r>%s<w:t xml:space="preserve">%s</w:t></w:r></w:ins></w:p></w:tc>' % (
        tcpr, ppr, trk.nid(), A(), rpr, trk.E(text))


def TABLE(num, title, widths, header, rows, center_cols=()):
    assert abs(sum(widths) - 5040) <= 2, sum(widths)
    out = [P([('TABLE ' + num, SZ16)], CAP1_PPR), P([(title, SC16)], CAP2_PPR)]
    t = ['<w:tbl><w:tblPr><w:tblW w:w="5040" w:type="dxa"/><w:jc w:val="center"/><w:tblCellMar><w:left w:w="10" w:type="dxa"/>'
         '<w:right w:w="10" w:type="dxa"/></w:tblCellMar><w:tblLook w:val="0000" w:firstRow="0" w:lastRow="0" w:firstColumn="0" '
         'w:lastColumn="0" w:noHBand="0" w:noVBand="0"/></w:tblPr><w:tblGrid>']
    t += ['<w:gridCol w:w="%d"/>' % w for w in widths]
    t.append('</w:tblGrid>')
    allrows = [header] + rows
    for ri, row in enumerate(allrows):
        assert len(row) == len(widths), row
        t.append('<w:tr><w:trPr><w:jc w:val="center"/><w:ins w:id="%s" %s/></w:trPr>' % (trk.nid(), A()))
        for ci, txt in enumerate(row):
            t.append(cell(txt, widths[ci], ri <= 1, ri == 0 or ri == len(allrows) - 1, ri == 0, ci in center_cols))
        t.append('</w:tr>')
    t.append('</w:tbl>')
    out.append(''.join(t))
    return ''.join(out)


# ---------- 2. Section I ----------
R('The study shows how the models behave.',
  "It also checks that the software computes exactly what each model's written rules say, because a second, separate implementation gives the same outputs (verification). ", '')
R('Risk matrices themselves can rank risks wrongly', 'because their categories are coarse [6], [7].',
  'because their categories are coarse, as Cox [6] and Hubbard and Evans [7] show.')
R('Section II gives the background.', 'Section II gives the background.',
  'Section II reviews how risk is assessed, numerical against ordinal scoring, and why we use ordinal levels.')

# ---------- 3. Section II (D1) ----------
R('Risk frameworks. NIST', 'Risk frameworks.', 'How risk is assessed.')
R('How risk is assessed. NIST', ' combines likelihood and impact through an ordinal matrix (',
  ' defines risk as a combination of the likelihood of a threat event and its impact, each rated on ordered levels, and gives an example matrix for combining them (')
INS('How risk is assessed. NIST', 'its Table I-2', "; v3's tailored version is Table XVII in Appendix A, with the original for comparison")
R('How risk is assessed. NIST', "CISA's Stakeholder-Specific Vulnerability Categorization [9] keeps the decision separate from the severity score.",
  "CISA's Stakeholder-Specific Vulnerability Categorization (SSVC) [9] goes one step further: a decision tree ends in an action, such as “track” or “act”, rather than in a score.")
R('Critique of matrices and scores.', 'Critique of matrices and scores.', 'Numerical or ordinal scoring.')
R('Numerical or ordinal scoring.',
  ' Cox [6] shows that risk matrices can give higher ratings to smaller risks and lose information at category boundaries. Hubbard and Evans [7] criticize averaging ordinal scores. We respond only in part: v3 reports ranges rather than single points, we compare it with averaging and worst-case alternatives on the same inputs, and we treat levels as ordered categories, never as probabilities. ',
  ' NIST SP 800-30 [5] describes three ways to express risk: quantitative (numbers such as probabilities and losses), qualitative (ordered levels such as Low to Very high) and semi-quantitative (scores such as 0–100 that stand for those levels). Numerical scorecards add or average such scores. Hubbard and Evans [7] criticize this, because ordinal scores are not measurements, and Cox [6] shows that risk matrices can give higher ratings to smaller risks and lose information at category boundaries. ')
R('Numerical or ordinal scoring.', 'Without outcome data, no study of this kind can show that a matrix ranks better than a numerical model.',
  'Without outcome data, no study of this kind can show which of the two ranks NHI risk better, so the choice rests on what the evidence can support.')
para_after('Numerical or ordinal scoring.', P([
    ('Why ordinal levels suit NHI risk.', BOLD),
    (' NHI risk has to be judged without the data a numerical model needs: there are no outcome records from which to estimate how likely an identity is to be compromised, or what that would cost, and the facts on a card are themselves categories (“administrative scope”, “production directory”). Ordinal levels also keep unknowns visible: a missing fact becomes a range between two levels and a gap flag, instead of disappearing into an average. In our view, Cox’s critique is a known limit of every risk matrix, not a flaw specific to v3. We address it only in part: v3 reports ranges rather than single points, we compare it with averaging and worst-case models on the same inputs (Section III-E), and we treat levels as ordered categories, never as probabilities. Whether a matrix or a numerical model ranks real identities better can only be tested against outcome data, which this study does not have (Section VIII).', '')]))

# ---------- 4. Table I arm row (D2) ----------
R('Arm 1 / Arm 2', 'Arm 1 / Arm 2', 'Arm 2 / Arm 1')
R('Two codings that differ only in the least-privilege gap',
  'Two codings that differ only in the least-privilege gap on the 17 cards whose needed access is not stated: assumed normal (Arm 1) or missing (Arm 2). Both are run to show how much this one assumption matters; Arm 2 is primary. They apply to every model that reads the 17 signals, not only v3.',
  'Two codings of the least-privilege gap on the 17 cards whose needed access is not stated. Arm 2 codes it as missing, as the coding rule says, and is used throughout. Arm 1, an older convention, codes it as assumed normal and is a side check (Section III-B). Both apply to every model that reads the 17 signals.')

# ---------- 5. Section III-B ----------
INS('Each card has eight fields', 'and evidence limits.',
    ' The fields describe the scenario; the signals score its risk, so the two do not map one to one. One field can feed several signals (access granted feeds permission depth, boundary crossing and the least-privilege gap), a fact is coded wherever on the card it appears, and the evidence-limits field mainly says which facts are unknown. Table II shows the field each signal is usually read from.')
R('Each card is coded into 17 signals in six groups', '(dimensions):', '(dimensions), listed in Table II.')
INS('Each card is coded into 17 signals in six groups', 'listed in Table II.',
    ' The signals come from the project’s earlier 18-signal model (v2, Section III-E): v3 merged two overlapping pairs and added the least-privilege gap. Each signal is tied to a published risk or control, an OWASP NHI risk [1], an OWASP agentic risk [20], a NIST SP 800-53 control [8] or a MITRE ATT&CK technique [22], so that each one describes a known way NHIs are attacked or a known control. The mapping and the scores are our own choice; no standard sets them.')
for n in ['credentials: mechanism, validity, sharing;', 'lifecycle: workload binding, ownership, dormancy;',
          'volume, sequence and tool use, network location;', 'capability: permission depth, boundary crossing, and the least-privilege gap',
          'exposure: network exposure, credential leakage, federation;', 'consequence: target criticality, asset consequence.']:
    del_para(n)
para_after('Each card is coded into 17 signals in six groups', TABLE('II',
    'The 17 signals: the part of v3 they feed, where on the card they are read, and their sources',
    [760, 1420, 900, 960, 1000],
    ['Dimension', 'Signals', 'Feeds in v3', 'Usual card field', 'Sources'],
    [['D1 Credentials', 'D1.1 mechanism; D1.2 validity; D1.3 sharing', 'Likelihood: hygiene', 'Credentials and lifecycle', 'NHI4, NHI7, NHI9; IA-5'],
     ['D2 Lifecycle', 'D2.1 workload binding; D2.2 ownership; D2.3 dormancy', 'Likelihood: hygiene', 'Identity and workload; credentials and lifecycle', 'NHI1, NHI6; AC-2, CM-8'],
     ['D3 Behavior', 'D3.1 volume; D3.2 sequence and tool use; D3.3 network location', 'Likelihood: exposure (one step up at 50+)', 'Observed behavior', 'T1078.004, T1098.001; agentic [20]; AU-6, SI-4'],
     ['D4 Capability', 'D4.1 permission depth; D4.2 boundary crossing', 'Impact: capability', 'Access granted', 'NHI5, NHI8; AC-3, AC-4, AC-6'],
     ['D4 Privilege gap', 'D4.3 least-privilege gap', 'Likelihood: hygiene (at most High)', 'Access granted and access needed', 'NHI5; AC-6'],
     ['D5 Exposure', 'D5.1 network exposure; D5.2 credential leakage; D5.3 federation', 'Likelihood: exposure', 'Exposure and trust', 'NHI2, NHI3, NHI6; T1552; SC-7, AC-20'],
     ['D6 Consequence', 'D6.1 target criticality; D6.2 asset consequence', 'Impact: consequence', 'Business consequence', 'SP 800-30 [5]; RA-3, RA-9, CP-2']])
    + NOTE('NHIn: OWASP NHI Top 10 [1]; Tnnnn: MITRE ATT&CK techniques [22]; two-letter codes: NIST SP 800-53 controls [8]; agentic: OWASP Agentic Top 10 [20]. The mapping is carried over from the earlier 18-signal model (D1.2 and D3.2 absorb its D2.4 and D3.4) and is our own choice, not a compliance claim. A fact is coded wherever on the card it appears.'))

INS('The coding rule. For all 17 signals', 'when another stated fact sets a floor', ' (4 cells; Table IV)')
R('Two arms.', 'Seventeen cards where the required access was not stated i.e. the least-privilege gap cannot be judged, Arm 1 treated it as assumed normal and Arm 2 treats it as missing. Nothing else differs. Arm 2 is the primary analysis in this paper.',
  'On 17 cards the access needed is “Not stated”, so the least-privilege gap cannot be judged. The coding rule makes it missing, and this coding (Arm 2) is used throughout the paper. Because it is the largest single assumption in the coding, we also ran the older convention, which treats the gap as assumed normal (Arm 1), as a side check; nothing else differs. Under Arm 1, v3 changes one decision (S01, from INVESTIGATE with a gap flag to MONITOR_REMEDIATE) and flags 17 cards instead of 18.')
R('How much is assumed.', 'After coding, 65%', 'Table IV counts the codes: 65%')
para_after('How much is assumed.', TABLE('IV', 'Coding summary: 510 signals (30 cards × 17)', [2400, 1320, 1320],
    ['Code', 'Arm 2 (used)', 'Arm 1 (side check)'],
    [['A  Assumed normal', '331 (65%)', '348 (68%)'],
     ['S  Supported', '100 (20%)', '100 (20%)'],
     ['M  Missing', '60 (12%)', '43 (8%)'],
     ['S0  Supported zero', '12 (2%)', '12 (2%)'],
     ['R  Partial range', '4 (1%)', '4 (1%)'],
     ['NA  Not applicable', '3 (1%)', '3 (1%)'],
     ['Cards with no M or R cell', '3', '7']], center_cols=(1, 2))
    + NOTE('The four partial ranges: S05 target criticality (25 to 100), S09 credential validity (50 to 100), and S13 permission depth and least-privilege gap (25 to 100 each). The arms differ only in the 17 least-privilege cells. Source: docs/nhi-v3-reference/data/scenarios_v3_signals_v2.json.'))

# ---------- 6. Section III-C ----------
R('Impact. Capability is the level', 'Impact is min(⌈(capability+consequence)/2⌉, consequence), so damage',
  'Impact is the average of the two, rounded up, but never above consequence, so damage')
para_after('Impact. Capability is the level', P([('Impact = min(⌈(Capability + Consequence)/2⌉, Consequence)', '')], FORM_PPR))
R('Hygiene is the worst credential', 'capped at 75', '(on its own, at most High; Appendix A-E)')
para_after('Hygiene is the worst credential', P([('Likelihood = level(max(Hygiene, Exposure))', '')], FORM_PPR))
R('likelihood-by-impact matrix, tailored', 'I-2 (Appendix A)', 'I-2 (Table XVII, Appendix A)')
R('Missing permissions.', ' If both permission signals are assumed normal or not applicable and likelihood is at least Moderate, the high pass assumes full permission depth.',
  ' If the card says nothing about what the identity can do (neither permission depth nor boundary crossing is stated or applicable), and the stated facts already make likelihood at least Moderate, the high pass assumes full permission depth (100).')
R('The two passes give the lowest and highest risk level.',
  'A shared decision policy turns them into a decision. Very low gives LOW, Low gives MONITOR_REMEDIATE, Moderate gives INVESTIGATE, High gives HIGH and Very high gives CRITICAL.',
  'A shared decision policy turns them into a decision (Table V).')
R('The two passes give the lowest and highest risk level.', 'As SSVC recommends [9], the risk level and the decision are kept separate.',
  'The risk level and the decision are kept separate, as CISA’s Stakeholder-Specific Vulnerability Categorization (SSVC) recommends [9]: a decision tree that ends in an action rather than a score.')
para_after('The two passes give the lowest and highest risk level.', TABLE('V', 'Decision policy shared by the compared models', [1300, 1640, 2100],
    ['Risk level', 'Decision', 'Action'],
    [['Very low', 'LOW', 'No action needed'],
     ['Low', 'MONITOR_REMEDIATE', 'Fix in the normal backlog'],
     ['Moderate', 'INVESTIGATE', 'Investigate within days'],
     ['High', 'HIGH', 'Fix now, with a named owner'],
     ['Very high', 'CRITICAL', 'Contain now, then fix'],
     ['Lowest and highest differ', 'The lowest level’s decision, but at least INVESTIGATE; gap flag set', 'Collect the missing facts; the upper level orders the queue']]))

# ---------- 7. Section III-D (S17) ----------
R('Scenario S17 describes an internal room-booking', ' where S is Stated fact (Table III) and 75 is score (Appendix ?).',
  ': S marks a supported (stated) value and M a missing one (Table III), and each number is the signal’s score on the 0–100 scale (Appendix A-E).')
R("v3's result. Capability is High",
  'Capability is High (75) and consequence is Very high (100), so impact is min(⌈(3+4)/2⌉, 4), which is Very high. The least-privilege gap, capped at 75, sets hygiene to High. In the high pass, the two unknown credential signals reach 100, so likelihood ranges from High to Very high. In the matrix, both High×Very high and Very high×Very high give Very high. v3 therefore resolves S17 to a single level, Very high, and decides CRITICAL with no gap flag.',
  'Table VII follows the calculation step by step. Both passes end at Very high, so v3 resolves S17 to a single level and decides CRITICAL with no gap flag.')
para_after("v3's result. Table VII follows", TABLE('VII', 'v3 on S17, step by step (Arm 2)', [2240, 1400, 1400],
    ['Step', 'Low pass', 'High pass'],
    [['Capability = level(max(D4.1, D4.2))', 'level(75) = High (3)', 'High (3)'],
     ['Consequence = level(max(D6.1, D6.2))', 'level(100) = Very high (4)', 'Very high (4)'],
     ['Impact = min(⌈(Cap + Con)/2⌉, Con)', 'min(⌈3.5⌉, 4) = Very high', 'Very high'],
     ['Hygiene = max(D1, D2, min(D4.3, 75))', 'max(0, 0, 75) = 75', 'max(100, 0, 75) = 100'],
     ['Exposure = max(D5, behavior)', '0', '0'],
     ['Likelihood = level(max(Hygiene, Exposure))', 'High (3)', 'Very high (4)'],
     ['Risk = matrix(Likelihood, Impact)', 'High × Very high = Very high', 'Very high × Very high = Very high'],
     ['Decision', 'Both passes Very high', 'CRITICAL, no gap flag']])
    + NOTE('The two credential signals are missing, so they count 0 in the low pass and 100 in the high pass; every assumed-normal signal counts 0 in both.'))

# ---------- 8. Section III-E ----------
INS('All models return a lowest and highest level, a decision and a gap flag.', 'a decision and a gap flag.',
    ' Table XIX (Appendix A-F) gives each model’s formula and our reading of its strengths and weaknesses.')
R("v1. The project's earliest model",
  'Threat = 0.25 authentication + 0.50 behaviour + 0.25 misconfiguration. Exposure = 0.25 privilege + 0.375 sensitive access + 0.375 observed exposure. Impact = 0.70 criticality + 0.30 asset sensitivity. Risk = 0.40 Threat + 0.35 Exposure + 0.25 Impact, with level cut-points at 80, 60, 40 and 20.',
  'It combines them as follows, with level cut-points at 80, 60, 40 and 20 on the risk score:')
v1f = ['Threat = 0.25 Authentication + 0.50 Behavior + 0.25 Misconfiguration',
       'Exposure = 0.25 Privilege + 0.375 Sensitive access + 0.375 Observed exposure',
       'Impact = 0.70 Criticality + 0.30 Asset sensitivity',
       'Risk = 0.40 Threat + 0.35 Exposure + 0.25 Impact']
para_after("v1. The project's earliest model", ''.join(P([(f, '')], FORM_PPR) for f in v1f))
R('Equal-weight average. Each dimension', 'This is the practice criticized in [7].', 'This is the practice Hubbard and Evans criticize [7].')

# ---------- 9. Section IV-A ----------
R('Each model is tested on every stated fact of every card',
  "Each model is tested on every stated fact of every card, one fact at a time. The result is always compared with the same model's own result before the change, never with a label. There are four kinds of change:",
  "Each model is first run on the stated facts and coded signals of every card, which gives its baseline. Then each stated fact is changed, one at a time, and the result is compared with the same model’s baseline, never with a label. There are three kinds of change:")
R('Blurred (degraded): the value v becomes', ' the value v becomes the range', ' the model is told the value is uncertain, so v becomes the range')
R('Wrong (incorrect): the value is off by one step', 'the value is off by one step', 'the value is silently off by one step')
R('Wrong (incorrect): the value is silently off', 'within 0–100.', 'within 0–100, and the model takes it as true.')
del_para('Assumed normal to missing: a fact that was not mentioned is treated as unknown instead.')
R('We record whether the decision changed and in which direction', 'We record whether the decision changed',
  'A fourth test, assumed normal to missing, does the same to a fact the card does not mention (Section V-D). We record whether the decision changed')
R('On S17. Removing permission depth',
  'Removing permission depth, the least-privilege gap or target criticality each moves v3 from CRITICAL to HIGH, with the range now High to Very high and a gap flag. Removing asset consequence changes nothing, because target criticality already sets consequence. Under-reporting permission depth or target criticality by one step also gives HIGH; over-reporting changes nothing.',
  'Table VIII shows the results. If any of the three facts that set S17’s level is missing, or if permission depth or target criticality is blurred or too low, v3 can no longer rule out High, so the decision falls from CRITICAL to HIGH with a gap flag. Lowering the least-privilege gap from 100 changes nothing, because it counts at most 75; asset consequence does not matter, because target criticality already sets consequence; and no over-reported value changes anything.')
para_after('On S17. Table VIII shows the results.', TABLE('VIII', 'S17 under one changed fact (v3, Arm 2)', [2640, 1200, 1200],
    ['Change', 'v3 range', 'Decision'],
    [['None (baseline)', 'Very high', 'CRITICAL'],
     ['Permission depth, least-privilege gap or target criticality missing', 'High to Very high', 'HIGH, gap flag'],
     ['Permission depth or target criticality blurred or 25 too low', 'High to Very high', 'HIGH, gap flag'],
     ['Least-privilege gap blurred or 25 too low', 'Very high', 'CRITICAL'],
     ['Asset consequence missing, blurred, or 25 too low or high', 'Very high', 'CRITICAL'],
     ['Permission depth 25 too high', 'Very high', 'CRITICAL']])
    + NOTE('Source: results/2026-11-14-v2-baselines/ (perturbation_runs.csv).'))

# ---------- 10. Section VI ----------
R('Those cells are the next thing to examine', 'Those cells are the next thing to examine [6].',
  'Those cells are the next thing to examine, since coarse matrix cells are where Cox [6] shows rankings can go wrong.')

# ---------- 11. Appendix A ----------
NIST = [[0, 0, 0, 1, 1], [0, 1, 1, 1, 2], [0, 1, 2, 2, 3], [0, 1, 2, 3, 4], [0, 1, 2, 3, 4]]
V3 = [[0, 0, 1, 1, 1], [0, 1, 1, 2, 2], [1, 1, 2, 3, 3], [1, 2, 3, 3, 4], [2, 3, 3, 4, 4]]
raised = sum(1 for i in range(5) for j in range(5) if V3[i][j] > NIST[i][j])
lower = sum(1 for i in range(5) for j in range(5) if V3[i][j] < NIST[i][j])
hi_rows = sum(1 for i in (3, 4) for j in range(5) if V3[i][j] > NIST[i][j])
assert lower == 0
s, e = trk.find_para(d, 'v3 risk matrix, tailored from NIST SP 800-30 Table I-2')
te = d.find('</w:tbl>', e) + len('</w:tbl>')
d = d[:te] + NOTE('For comparison, NIST SP 800-30 Table I-2 as published [5], rows Very low to Very high likelihood, columns Very low to Very high impact: '
                  + '; '.join(' '.join(str(x) for x in r) for r in NIST) + '. v3 raises %d of the 25 cells, %d of them where likelihood is High or Very high, and lowers none.' % (raised, hi_rows)) + d[te:]

hs, he = trk.find_para(d, 'D. Coding rule: remaining clauses')
HEAD_PPR = re.search(r'<w:pPr>.*?</w:pPr>', d[hs:he], re.S).group(0)
hh, hat = trk.parse(d[hs:he])
HEAD_RPR = next(a['rpr'] for a in hat if a['type'] == 'text')

appE = (P([('E. Signal scores and the least-privilege cap', HEAD_RPR)], HEAD_PPR)
        + P([('Every signal is scored on five anchors (0, 25, 50, 75 and 100; level = score/25), each tied to a condition the card must state; for example, credential validity scores 0 only for tokens valid for one hour or less. The condition and the evidence required for each anchor are set out per signal in the project’s fifth progress report (its Appendix A8, written for the 18-signal model), which is available on request. SPEC_v3.md in the repository lists v3’s changes: two merged pairs, revised anchors for permission depth at 50 and asset consequence at 75, and the new least-privilege gap (Table XVIII).', '')])
        + P([('Why the gap is capped at 75.', BOLD), (' The least-privilege gap measures surplus permission. It enters likelihood, as part of hygiene, but on its own it can raise likelihood only to High. This is a design decision: OWASP rates over-privileged NHIs (NHI5) “Hard” to exploit [1], and we judged that surplus privilege mainly amplifies an attack after a foothold rather than providing one. Very high likelihood therefore needs a credential, lifecycle, exposure or behavior signal. The damage the surplus permission could do is counted separately, through permission depth in impact.', '')])
        + TABLE('XVIII', 'Least-privilege gap (D4.3) scores', [700, 4340], ['Score', 'Condition'],
                [['0', 'No verified gap, or the excess is covered by an approved, time-bound exception'],
                 ['25', 'Surplus within the required class (unused actions, broader scope, same class)'],
                 ['50', 'One class above the requirement, or sensitive or regulated read beyond need'],
                 ['75', 'Administrative surplus: infrastructure, access or tenant administration where the need is data-plane change or less'],
                 ['100', 'Escalation-capable surplus: can grant roles, consent, bindings or mint credentials']], center_cols=(0,))
        + NOTE('Classes, from permission depth: single action or resource; bounded read; data-plane change; infrastructure or access administration; tenant or root administration. Not applicable when the identity has no valid function. Unstated need: assumed 0 in Arm 1, missing in Arm 2. Source: SPEC_v3.md, Section 2.'))
appF = (P([('F. The models compared: formulas and our reading', HEAD_RPR)], HEAD_PPR)
        + P([('Table XIX gives each model’s formula and our reading of when it is useful and what to watch for. The formulas are facts about the models; the last two columns are our opinion, based on the results in Section V.', '')])
        + TABLE('XIX', 'The compared models: formula, and when to use each (our opinion)', [720, 1660, 1220, 1440],
                ['Model', 'Formula', 'Use it when', 'Watch out for'],
                [['v3', 'L = level(max(Hyg, Exp)); I = min(⌈(Cap + Con)/2⌉, Con); 5×5 matrix; risk ≥ High if I ≥ High', 'The worst signal must stay visible and missing evidence must be flagged', 'Under-reported facts (false reassurance 31% against escalation 14%); its lowest level is a floor (below the experts on 18 of 30)'],
                 ['NHIMG-based', 'L = mean(exposure, age, ownership, usage) on 0–9; I = largest privilege-based term; 3×3 matrix, then overrides', 'A published, explainable method is wanted quickly', 'Resolves only 3 of 30 cards; its codes are a provisional AI first pass'],
                 ['v1', 'Risk = 0.40 Threat + 0.35 Exposure + 0.25 Impact (Section III-E)', 'Order is needed within a band', 'Never reached HIGH on these cards; the weights are hard to defend'],
                 ['Equal-weight', 'Risk = mean of the six dimension means, ÷ 25', 'A simple sanity baseline is needed', 'Dilution: S17 got Low where the experts gave Very high'],
                 ['Privilege only', 'Risk = max(D4.1, D4.2, D4.3) ÷ 25', 'Running an over-privilege clean-up queue (NHI5)', 'Blind to exposure and consequence; level changed in 63% of wrong-value tests'],
                 ['Worst case', 'v3 on its high pass only', 'A ceiling is wanted: what if every unknown is bad', 'Cannot prioritize: 27 of 30 cards at HIGH or above'],
                 ['v2', 'L = max(D1…D5); C = max(D6.1, D6.2); 5×5 matrix; any uncertain signal → evidence-gap action', 'Continuity with earlier work', 'On its own data, any missing fact sent the card to its evidence-gap action (82% of tests)']]))
s, e = trk.find_para(d, 'In addition to the clauses in Section III-B: the least-privilege gap')
d = d[:e] + appE + appF + d[e:]

# ---------- 12. American spelling (D4), body and appendix, not references ----------
SP = [('behaviour', 'behavior'), ('Behaviour', 'Behavior'), ('labelled', 'labeled'), ('modeller', 'modeler'), ('favours', 'favors')]
ref_s, _ = trk.find_para(d, '[1] OWASP Foundation, "OWASP Non-Human Identities Top 10')
ref_e = d.find('Appendix A', ref_s)
spell_log = []
for s, e in reversed(all_paras(d)):
    if ref_s <= s < ref_e:
        continue
    p = d[s:e]
    raw = html.unescape(''.join(re.findall(r'<w:t(?: [^>]*)?>([^<]*)</w:t>', p)))
    if not any(b in raw for b, _ in SP):
        continue
    h, at = trk.parse(p)
    t = trk.text_of(at)
    spans = []
    for b, a in SP:
        for m in re.finditer(r'\b' + b, t):
            spans.append((m.start(), m.end(), a)); spell_log.append(b)
    if spans:
        rep_spans(at, spans)
        d = d[:s] + trk.build(h, at) + d[e:]

# ---------- 13. Comment replies ----------
REPLIES = {
    0: 'Done: sentence deleted. Verification is still described in Section IV-E.',
    1: 'Restructured into three parts: (a) how risk is assessed (NIST SP 800-30, AC-6 and OWASP NHI5, CVSS, CISA SSVC, then the NHIMG guide); (b) numerical or ordinal scoring (NIST’s three approaches, Hubbard and Evans, Cox); (c) a new paragraph on why ordinal levels suit NHI risk when evidence is missing.',
    2: 'Pointed to Table XVII in Appendix A (v3’s tailored matrix) and added a note under it with NIST’s published Table I-2 values for comparison: v3 raises 11 of the 25 cells and lowers none.',
    4: 'No flaw specific to our ranking is implied: Cox’s critique applies to every risk matrix. The sentence now says that without outcome data no study can show which approach ranks NHI risk better, so the choice rests on what the evidence supports. The new paragraph “Why ordinal levels suit NHI risk” gives the reasons (no probability or loss data; card facts are categories; ranges and gap flags keep unknowns visible) and says what we do about the critique.',
    11: 'Added: the fields describe the scenario and the signals score its risk, so they are not one-to-one. One field can feed several signals (access granted feeds permission depth, boundary crossing and the least-privilege gap), and a fact is coded wherever it appears (for example, S06’s ownership is stated under evidence limits). Table II shows the usual field for each signal.',
    12: 'Added why these 17: they come from the earlier 18-signal model (two overlapping pairs merged, the least-privilege gap added), and each maps to an OWASP NHI or agentic risk, a NIST SP 800-53 control or a MITRE ATT&CK technique (Report 5’s mapping table). The text says the mapping and scores are our own choice.',
    13: 'Replaced the bullet list with Table II: dimension, signals, the part of v3 each feeds, the usual card field, and sources.',
    31: 'Yes, on 4 cells, the same in both arms: S05 target criticality (25 to 100), S09 credential validity (50 to 100), and S13 permission depth and least-privilege gap (25 to 100 each). The sentence now points to Table IV, whose note lists them.',
    41: 'The reason: before the written coding rule, the older convention treated “access needed: not stated” as normal (Arm 1). It is the largest single assumption in the coding, so we kept it as a side check of how much that one choice matters. Rewrote the paragraph and fixed the broken sentence: Arm 2 follows the rule and is used throughout; Arm 1 is reported once, with its effect (v3 changes one decision, S01, and flags 17 cards instead of 18).',
    48: 'Added Table IV, the coding summary for both arms. Arm 2: A 331, S 100, M 60, S0 12, R 4, NA 3; complete cards 3 (7 in Arm 1). Counts rechecked from scenarios_v3_signals_v2.json.',
    49: 'The impact and likelihood formulas are now on their own lines.',
    50: 'Removed “75” here. The text now says the gap raises hygiene at most to High on its own, and points to Appendix A-E, which gives the score table for the gap and the reason for the cap.',
    51: 'Added Appendix A-E: how signals are scored, the least-privilege gap score table, and why the gap is capped. The per-signal anchor tables are in Report 5, Appendix A8 (18 signals). I described them as “available on request” because Report 5 is gitignored, so it is not in the repository. Tell me if you want it added and the text changed to a link.',
    53: 'Simplified: “If the card says nothing about what the identity can do (neither permission depth nor boundary crossing is stated or applicable), and the stated facts already make likelihood at least Moderate, the high pass assumes full permission depth (100).”',
    54: 'Permission depth (D4.1) and boundary crossing (D4.2). Both are now named in the sentence.',
    55: 'Added Table V: risk level, decision and action, with the rule for a gap.',
    56: 'Spelled out here: CISA’s Stakeholder-Specific Vulnerability Categorization, a decision tree that ends in an action rather than a score. Section II now introduces it too.',
    61: 'The calculation is now in Table VII, one step per row, with each formula in the first column.',
    62: 'Added Table VII (step, low pass, high pass). Both passes end at Very high, so the decision is CRITICAL with no gap flag.',
    65: 'The four v1 formulas are now on separate lines.',
    66: 'Named: “Hubbard and Evans criticize [7]”. I also named the authors where [6] or [7] stood alone in Sections I-A and VI.',
    67: 'Added Table XIX (Appendix A-F): each model’s formula, when to use it and what to watch for, using only figures already in the paper. The last two columns are marked as our opinion. One pointer sentence added here.',
    68: 'Added: each model is first run on the stated facts and coded signals (its baseline); then each stated fact is changed, one at a time.',
    69: 'Clarified: blurred means the model is told the value is uncertain (it becomes a range of ±25); wrong means the value is silently off by 25 and the model takes it as true.',
    70: 'Removed the bullet. A short sentence after the list says the fourth test does the same to facts the card does not mention, and points to Section V-D.',
    71: 'Simplified the paragraph and added Table VIII (change, v3 range, decision), rechecked against perturbation_runs.csv. Kept the note that permission depth is coded 75.',
}
for cid, txt in REPLIES.items():
    d = trk.add_reply(W, d, str(cid), txt)

open(W + 'document.xml', 'w').write(d)
print('renumbered', len(renum_log)); print('\n'.join(renum_log))
print('spelling', len(spell_log), sorted(set(spell_log)))
print('matrix raised', raised, 'high rows', hi_rows)
