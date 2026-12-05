"""Round-3 tracked edits (researcher comments of 2026-12-01). Run on a fresh unzip in sys.argv[1]."""
import sys, re, html
sys.path.insert(0, '/Users/vinit.khera/nhi-experiment/docs/research/ieee/tools')
import trk

ROOT = sys.argv[1].rstrip('/') + '/'
W = ROOT + 'word/'
trk.DATE = '2026-12-01T23:30:00Z'
d = open(W + 'document.xml').read()
cx = open(W + 'comments.xml').read()
trk._id[0] = max(int(x) for x in re.findall(r'w:id="(\d+)"', d + cx)) + 1000


def A():
    return 'w:author="%s" w:date="%s"' % (trk.AUTH, trk.DATE)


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


def del_para(needle):
    global d
    s, e = trk.find_para(d, needle)
    h, at = trk.parse(d[s:e])
    for a in at:
        if a['type'] == 'text':
            a['dele'] = True
    p = trk.build(h, at)
    mark = '<w:del w:id="%s" %s/>' % (trk.nid(), A())
    m = re.search(r'<w:pPr>.*?</w:pPr>', p, re.S)
    if m is None:
        p = p.replace(h, h + '<w:pPr><w:rPr>' + mark + '</w:rPr></w:pPr>', 1)
    else:
        pp = m.group(0)
        if '<w:rPr>' in pp:
            pp2 = pp.replace('<w:rPr>', '<w:rPr>' + mark, 1)
        else:
            pp2 = pp.replace('</w:pPr>', '<w:rPr>' + mark + '</w:rPr></w:pPr>')
        p = p.replace(pp, pp2, 1)
    d = d[:s] + p + d[e:]


def del_runs(x):
    def one(m):
        r = m.group(0)
        if '<w:t' not in r:
            return r
        r = re.sub(r'<w:t(\s[^>]*)?>', lambda mm: '<w:delText xml:space="preserve">', r).replace('</w:t>', '</w:delText>')
        return '<w:del w:id="%s" %s>%s</w:del>' % (trk.nid(), A(), r)
    return re.sub(r'<w:r(?: [^>]*)?>(?:(?!</w:r>).)*</w:r>', one, x, flags=re.S)


def del_row_xml(tr):
    tr = del_runs(tr)
    mk = '<w:del w:id="%s" %s/>' % (trk.nid(), A())
    if '<w:trPr>' in tr:
        tr = tr.replace('</w:trPr>', mk + '</w:trPr>', 1)
    else:
        tr = re.sub(r'(<w:tr(?: [^>]*)?>)', lambda m: m.group(1) + '<w:trPr>' + mk + '</w:trPr>', tr, count=1)
    return tr


def table_after_caption(caption):
    """span of the first <w:tbl> after the caption paragraph whose text equals `caption`."""
    for s, e in trk.paragraphs(d):
        if html.unescape(''.join(re.findall(r'<w:t(?: [^>]*)?>([^<]*)</w:t>', d[s:e]))) == caption:
            ts = d.find('<w:tbl>', e); te = d.find('</w:tbl>', ts) + len('</w:tbl>')
            return ts, te
    raise AssertionError(caption)


# ---- table builders (same look as round 2) ----
SZ14 = '<w:rPr><w:sz w:val="14"/><w:szCs w:val="14"/></w:rPr>'
BODY_PPR = '<w:pPr><w:spacing w:after="60"/><w:ind w:firstLine="200"/><w:jc w:val="both"/></w:pPr>'
NOTE_PPR = '<w:pPr><w:spacing w:after="80"/></w:pPr>'


def P(runs, ppr=BODY_PPR):
    return trk.new_para(ppr, runs)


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


def TBL(widths, header, rows, center_cols=()):
    assert abs(sum(widths) - 5040) <= 2
    t = ['<w:tbl><w:tblPr><w:tblW w:w="5040" w:type="dxa"/><w:jc w:val="center"/><w:tblCellMar><w:left w:w="10" w:type="dxa"/>'
         '<w:right w:w="10" w:type="dxa"/></w:tblCellMar><w:tblLook w:val="0000" w:firstRow="0" w:lastRow="0" w:firstColumn="0" '
         'w:lastColumn="0" w:noHBand="0" w:noVBand="0"/></w:tblPr><w:tblGrid>' + ''.join('<w:gridCol w:w="%d"/>' % w for w in widths) + '</w:tblGrid>']
    allrows = [header] + rows
    for ri, row in enumerate(allrows):
        t.append('<w:tr><w:trPr><w:jc w:val="center"/><w:ins w:id="%s" %s/></w:trPr>' % (trk.nid(), A()))
        t += [cell(c, widths[i], ri <= 1, ri == 0 or ri == len(allrows) - 1, ri == 0, i in center_cols) for i, c in enumerate(row)]
        t.append('</w:tr>')
    t.append('</w:tbl>')
    return ''.join(t)


def replace_table(caption, new_tbl):
    """new table first, an inserted empty paragraph, then the old table marked deleted."""
    global d
    ts, te = table_after_caption(caption)
    old = d[ts:te]
    old = re.sub(r'<w:tr(?: [^>]*)?>.*?</w:tr>', lambda m: del_row_xml(m.group(0)), old, flags=re.S)
    sep = '<w:p><w:pPr><w:spacing w:after="0"/><w:rPr><w:ins w:id="%s" %s/></w:rPr></w:pPr></w:p>' % (trk.nid(), A())
    d = d[:ts] + new_tbl + sep + old + d[te:]


# ===== 1. Remove Arm 1 / Arm 2 (comments 8, 9, 23) =====
s, e = trk.find_para(d, 'Two codings of the least-privilege gap on the 17 cards')
ts = d.rfind('<w:tr ', 0, s); ts2 = d.rfind('<w:tr>', 0, s); ts = max(ts, ts2)
te = d.find('</w:tr>', e) + len('</w:tr>')
assert 'Arm 2 / Arm 1' in html.unescape(re.sub(r'<[^>]+>', '', d[ts:te]))
d = d[:ts] + del_row_xml(d[ts:te]) + d[te:]

R('Two arms.', 'Access needed not stated.')
R('On 17 cards the access needed is “Not stated”, so the least-privilege gap cannot be judged. Under the coding rule, “not stated” is missing, and this coding (Arm 2) is used throughout the paper. Because this one choice changes 17 cells, we also ran the older convention, which treats the gap as assumed normal (Arm 1), as a side check; nothing else differs. Under Arm 1, v3 changes one decision (S01, from INVESTIGATE with a gap flag to MONITOR_REMEDIATE) and flags 17 cards instead of 18.',
  'On 17 cards the access needed is “Not stated”, so the least-privilege gap cannot be judged. Under the coding rule, “not stated” is missing, so the gap is coded missing on these cards.')
R('of Arm 2 signals are assumed normal', 'of signals are assumed normal')
R(' The arms differ only in the 17 least-privilege cells.', '')
replace_table('TABLE IV', TBL([2800, 2240], ['Code', 'Signals (of 510)'],
    [['A  Assumed normal', '331 (65%)'], ['S  Supported', '100 (20%)'], ['M  Missing', '60 (12%)'],
     ['S0  Supported zero', '12 (2%)'], ['R  Partial range', '4 (1%)'], ['NA  Not applicable', '3 (1%)'],
     ['Cards with no M or R cell', '3']], center_cols=(1,)))
for cap_old, cap_new in [('Scenario S17: card evidence and its coding (Arm 2)', ' (Arm 2)'),
                         ('v3 on S17, step by step (Arm 2)', ' (Arm 2)'),
                         ('S17 under one changed fact (v3, Arm 2)', ', Arm 2'),
                         ('Which way decisions move under one missing fact, and under one wrong value (Arm 2)', ' (Arm 2)'),
                         ('Assumed normal to missing, one fact at a time (Arm 2)', ' (Arm 2)'),
                         ('Scenarios with a v3 gap flag (Arm 2)', ' (Arm 2)')]:
    R(cap_new, '', needle=cap_old)
R('Changing one fact at a time (Arm 2, all 30 cards).', 'Changing one fact at a time (all 30 cards).')
R('expert consensus (30 scenarios, Arm 2).', 'expert consensus (30 scenarios).')
R('It did so on 18 of the 30 scenarios (Arm 2):', 'It did so on 18 of the 30 scenarios:')
R('all 60 card-arm rows', 'all 60 rows of the v3 contract')
R('(38 of 510 signals per arm)', '(38 of 510 signals)')
R('Arm 2 was made primary after results existed.',
  'Coding an unstated access need as missing, rather than as assumed normal, was chosen after results existed; the earlier choice changes one v3 decision (S01).')
R('All figures are for Arm 2 and all 30 development cards unless stated.', 'All figures are for all 30 development cards unless stated.')
R('(scenarios_v3_signals_v2.json, both arms)', '(scenarios_v3_signals_v2.json)')
R('under “access needed: not stated” follows the arm;', 'under “access needed: not stated” is missing;')
R('applied to every signal of both arms with a script', 'applied to every signal with a script')

# ===== 2. Fields, signals, signal categories (comment 16) =====
R('The fields describe the scenario; the signals score its risk, so the two do not map one to one. One field can feed several signals (access granted feeds permission depth, boundary crossing and the least-privilege gap), a fact is coded wherever on the card it appears, and the evidence-limits field mainly says which facts are unknown.',
  'The researcher reads each card and codes it into 17 signals, each scored on predefined bands from 0 to 100 (Appendix A-E). The fields are only how a card is written: one field can feed several signals (access granted feeds permission depth, boundary crossing and the least-privilege gap), and the evidence-limits field mainly says which facts are unknown.')
R('Each card is coded into 17 signals in six groups (dimensions), listed in Table II.', 'The 17 signals fall into six signal categories (Table II).')
R('Dimension', 'Category', needle='Dimension')
R('Each dimension is the mean of its signals; the total is the mean of the six dimensions;', 'Each category is the mean of its signals; the total is the mean of the six categories;')
R('the consequence dimension (30%, 27/91)', 'the consequence category (30%, 27/91)')
R('When a whole dimension was shifted,', 'When all signals of one category were shifted,')

# ===== 3. Impact formula (comment 26): say the units =====
R('Impact = min(⌈(Capability + Consequence)/2⌉, Consequence)', 'Impact = min(⌈(Capability + Consequence)/2⌉, Consequence), on levels 0–4',
  needle='Impact = min(⌈(Capability + Consequence)/2⌉, Consequence)')

# ===== 4. V-F rejected models (comment 83) =====
R('are rejected in the primary analysis and in every pre-specified sensitivity check (Tables XIII and XX).',
  'are rejected in the primary analysis (QWK 0.05, 0.04 and 0.18 against v3’s 0.43; Holm-adjusted p < 0.0001 for each) and in every pre-specified sensitivity check (Tables XIII and XX).')

# ===== 5. Appendix A-E (comments 75-79) =====
R('E. Signal scores and the least-privilege cap', 'E. Signal scores')
R('Table XVIII gives the condition each score requires, for all 17 signals. The conditions are shortened from the project’s fifth progress report (Report 5, Appendix A8, in the repository under docs/sources/), which also lists the evidence each score needs. v3’s changes come from SPEC_v3.md: two merged pairs, revised conditions for permission depth at 50 and asset consequence at 75, and the new least-privilege gap.',
  'A score is given only when its condition is stated. Table XVIII gives the condition each score requires, for all 17 signals, in short form; the full definitions, with the evidence each score needs, are in the project repository ([Repository URL], docs/sources/). v3 changed the earlier 18-signal definitions in four ways: credential validity also covers certificates, and sequence and tool use also covers AI-agent tool use (for each, the higher level met applies); permission depth at 50 and asset consequence at 75 were reworded so that each describes only the identity’s access or only the asset; and the least-privilege gap is new.')
del_para('Why the gap is capped at 75. The least-privilege gap measures surplus permission.')
R('D4.3 Least-privilege gap', 'D4.3 Least-privilege gap*', needle='D4.3 Least-privilege gap')
R('Conditions shortened from Report 5, Appendix A8, with SPEC_v3.md revisions for permission depth at 50, asset consequence at 75 and the least-privilege gap. D1.2 also takes the certificate conditions of the former D2.4, and D3.2 the AI-agent conditions of the former D3.4; the higher level met applies. A score is given only when its condition is stated. ',
  '*The gap enters likelihood, as part of hygiene, but on its own can raise it at most to High (75): OWASP rates over-privileged NHIs (NHI5) “Hard” to exploit [1], and we judged that surplus permission mainly amplifies an attack after a foothold rather than providing one. The damage it could do is counted through permission depth, in impact. ')
R(' Unstated need: assumed 0 in Arm 1, missing in Arm 2.', ' Unstated need: missing.')

# ===== 6. Appendix A-F, Table XIX (comments 80, 81) =====
R('F. The models compared: formulas and our reading', 'F. The models compared: formulas and what we observed')
R('Table XIX gives each model’s formula and our reading of when it is useful and what to watch for. The formulas are facts about the models; the last two columns are our opinion, based on the results in Section V.',
  'Table XIX gives each model’s formula and a short summary of how it behaved in this experiment (Section V). The summary describes these 30 synthetic cards; it is not a ranking or a recommendation.')
R('The compared models: formula, and when to use each (our opinion)', 'The compared models: formula and what we observed')
replace_table('The compared models: formula and what we observed', TBL([760, 2060, 2220], ['Model', 'Formula', 'What we observed'],
    [['v3', 'Likelihood = level(max(Hygiene, Exposure)); Impact = min(⌈(Capability + Consequence)/2⌉, Consequence); risk from the 5×5 matrix, at least High when impact is High or above',
      'Missing facts moved urgent decisions down to INVESTIGATE, never lower; under-reported facts caused false reassurance in 31% of tests (escalation 14%); lowest level below the experts on 18 of 30 (QWK 0.43)'],
     ['NHIMG-based', 'Likelihood = mean(exposure, age, ownership, usage) on 0–9; Impact = largest privilege-based term; 3×3 matrix, then overrides',
      'Resolved 3 of 30 cards; missing facts changed 23% of decisions; QWK 0.26; its codes are a provisional AI first pass'],
     ['v1', 'Risk = 0.40 Threat + 0.35 Exposure + 0.25 Impact (Section III-E)',
      'Never reached HIGH or CRITICAL; missing facts only lifted decisions to INVESTIGATE; QWK 0.05'],
     ['Equal-weight', 'Risk = mean of the six category means, ÷ 25',
      'Never reached HIGH or CRITICAL; severe signals were averaged away (S17: Low where the experts gave Very high); QWK 0.04'],
     ['Privilege only', 'Risk = max(permission depth, boundary crossing, least-privilege gap) ÷ 25',
      'Reads only three signals; its level changed in 63% of wrong-value tests; QWK 0.18'],
     ['Worst case', 'v3 on its high pass only', '27 of 30 cards at HIGH or above; QWK 0.46'],
     ['v2', 'Likelihood = max(credential, lifecycle, behavior, capability and exposure signals); Consequence = max(target criticality, asset consequence); 5×5 matrix; any uncertain signal → evidence-gap action',
      'On its own data, the decision changed in 82% of missing-fact tests; on the same inputs, 29%, with QWK 0.46']]))
R('gives each model’s formula and our reading of its strengths and weaknesses.', 'gives each model’s formula and what we observed for it.')

# ===== 7. Appendix B (comments 82, 84) =====
R('Pre-specified sensitivity checks (lowest level against consensus)', 'Pre-specified sensitivity checks: QWK of each model’s lowest level against the expert consensus')
R('v3 − NHIMG; Holm p', 'v3 minus NHIMG-based; Holm p')
R('In every row the comparisons with v1, the equal-weight average and privilege only are rejected, and in no row the comparison with worst case.',
  'How to read it: each number is a QWK (1 is perfect agreement, 0 is chance); the A vs. B column is the agreement between the two experts, and the last column is v3’s QWK minus the NHIMG-based model’s, with its Holm-adjusted p (below 0.05 means the difference holds after correction). Rows: Primary is the analysis of Table XIII. Ties to lower level: when the two experts’ ratings have no single middle level (for example High and Very high), the consensus takes the lower one instead of the higher. S29 as a gap card: S29 with its earlier coding, which left it a range. 2+ levels apart left out: the one scenario where the experts were two or more levels apart is dropped. Flagged cards left out: the 7 scenarios that either expert marked “not enough information” are dropped. In every row the comparisons with v1, the equal-weight average and privilege only are rejected, and in no row the comparison with worst case.')
del_para('B. Breach-pattern check (post hoc)')
del_para('Lowest level below High on the 22 tagged cards:')
R('C. NHIMG-based lab codes', 'B. NHIMG-based lab codes')
R('D. Scenarios v3 flags for more evidence', 'C. Scenarios v3 flags for more evidence')

# ===== 8. Replies =====
REPLIES = {
    8: 'Done. Arm 1 and Arm 2 are gone from the whole paper: Table I row, Section III-B, Table IV (now one column), every caption, the results intro and the appendix. The analysis is the one coded as missing. One honest trace stays in the Disclosures (Section IV-F): coding an unstated need as missing was chosen after results existed, and the earlier choice changes one v3 decision (S01). Dropping that sentence would hide a post-results choice, so I kept it; tell me if you want it worded differently.',
    9: 'Agreed. See the reply above: the arms are removed and only the coded-as-missing analysis is reported.',
    16: 'Simplified. The paragraph now says: the researcher reads each card and codes it into 17 signals, each scored on predefined bands from 0 to 100 (Appendix A-E); the fields are only how a card is written; one field can feed several signals; the evidence-limits field mainly says which facts are unknown. The six groups are now called “signal categories” throughout (Table II header, the equal-weight model, Sections V-C and V-E, Table XIX).',
    23: 'Done: the paragraph is now “Access needed not stated. On 17 cards ... Under the coding rule, ‘not stated’ is missing, so the gap is coded missing on these cards.”',
    26: 'Checked: the formula is correct and matches the specification, the Python reference and the Java. Capability and consequence are levels 0–4 (now stated on the line). Impact is their average rounded up, but never above consequence. S17: ⌈(3 + 4)/2⌉ = ⌈3.5⌉ = 4, min(4, 4) = 4, Very high. Another example: full permissions (4) over a low-value target (1): ⌈(4 + 1)/2⌉ = 3, but capped at 1, so Low: an identity cannot do more damage than its target can suffer.',
    31: 'Not without changing the model, so I left the text as it is. The rule does not use 50. It only affects the upper (worst-case) pass: when no permission fact is stated and other facts already make likelihood at least Moderate, the upper pass assumes full permissions (100); the lower pass keeps 0. Writing “treated as 50” would describe a different model and different results. If you want a plainer sentence instead: “If the card says nothing about permissions, v3’s upper estimate assumes full permissions, but only when other facts already make compromise at least moderately likely.” Tell me and I will use it.',
    39: 'There is a written rule behind this, so it is not a contradiction; but it is your call whether to keep it. Decision test T2 of the coding rule (arm-coding-rule-v2.md, ruled 2026-11-14) codes an unknown only when the phrase names a condition a signal scores. “Credential configuration is not specified” names the credential, which D1.1 and D1.2 score, so those are missing. “Actual usage ... is not specified” is about whether something happened (usage of a permission is listed as an event), and events are neither scored nor treated as unknown (rule 4). Also, the paper already shows the result does not depend on it: treating every assumed-normal S17 signal as unknown leaves S17 CRITICAL. My recommendation: keep the code and make the sentence below clearer; no rerun. If you prefer to recode, S17 is the only card with this wording, but every table would need a rerun and a new critic check.',
    75: 'Done: the reference to the fifth progress report is removed.',
    76: 'Done: the text points to the repository ([Repository URL], docs/sources/) for the full definitions. The URL is still the red placeholder in Appendix A-A; it fills in when you set the repository URL.',
    77: 'Done: the four v3 changes are listed (certificates folded into credential validity, agent tool use into sequence and tool use, permission depth at 50 and asset consequence at 75 reworded, least-privilege gap new). No SPEC_v3.md pointer.',
    78: 'Done: the paragraph is removed. The D4.3 row is marked * and the reason is a * note under the table.',
    79: 'Done: the repeated sentences are removed from the note, and so is every mention of Report 5 in this section. The note keeps only the * cap reason, the two levels with no usable condition, the least-privilege classes and “unstated need: missing”.',
    80: 'Done: Table XIX formulas use full words (Likelihood, Hygiene, Capability, Consequence, permission depth ...), no abbreviations or signal codes.',
    81: 'Agreed. The two opinion columns are replaced by one column, “What we observed”, with facts from Section V only (for example v1: never reached HIGH or CRITICAL; missing facts only lifted decisions to INVESTIGATE; QWK 0.05). The intro says it describes these 30 cards and is not a ranking.',
    82: 'Added a “how to read it” note under the table and clearer headings: every number is a QWK between a model’s lowest level and the consensus (1 perfect, 0 chance); the A vs. B column is expert-to-expert agreement; the last column is v3 minus NHIMG-based with its Holm-adjusted p. Each row is explained, including “ties to lower level” (when the two ratings have no single middle level, such as High and Very high, the consensus takes the lower one).',
    83: 'Added to the sentence: v1 0.05, equal-weight 0.04 and privilege only 0.18, against v3’s 0.43; Holm-adjusted p < 0.0001 for each (from Table XIII).',
    84: 'Removed the appendix section and relettered the rest (B, C). Its value was small: it was post hoc and largely restated v3’s downward offset. Section V-F still has a short “Breach-like scenarios” paragraph with the same caveat. Do you want that removed too? It is also mentioned in the Disclosures and the Limitations.',
}
for cid, txt in REPLIES.items():
    d = trk.add_reply(W, d, str(cid), txt)

open(W + 'document.xml', 'w').write(d)
print('ok')
