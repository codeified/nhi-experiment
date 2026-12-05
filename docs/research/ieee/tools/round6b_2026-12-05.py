"""Round 6b (2026-12-05): final 11-card behavior-recode figures in the paper, from
docs/critique/2026-12-05-critique-behavior-recode-11cards-addendum.md section E (items 1-87),
plus the two-extremes sentence (results/2026-12-05-two-extremes-coding/). Item 80 (Table XVI rows) waits for a commit;
items 81-82 not needed because item 4 restores the event sentence."""
import sys, re, html
SCR = '/private/tmp/claude-501/-Users-vinit-khera-nhi-experiment/361562d6-1c3a-4857-9a24-2e571e36f949/scratchpad/'
src = open(SCR + 'round3.py').read()
exec(src[:src.index('# ===== 1.')])
trk.DATE = '2026-12-05T21:00:00Z'
TX = lambda x: html.unescape(''.join(re.findall(r'<w:t(?: [^>]*)?>([^<]*)</w:t>', re.sub(r'<w:del [^>]*>.*?</w:del>', '', x, flags=re.S))))


def tables():
    return [(m.start(), m.end()) for m in re.finditer(r'<w:tbl>.*?</w:tbl>', d, re.S)]


def find_table(head):
    hits = [(ts, te) for ts, te in tables() if head in TX(re.search(r'<w:tr[ >].*?</w:tr>', d[ts:te], re.S).group(0))]
    assert len(hits) == 1, ('table', head, len(hits))
    return hits[0]


def cell(head, row, col, old, new):
    """Table whose first row contains `head`; row whose first cell text == row; 0-based col."""
    global d
    ts, te = find_table(head)
    t = d[ts:te]
    rh = []
    for m in re.finditer(r'<w:tr[ >].*?</w:tr>', t, re.S):
        r = m.group(0)
        cs = [(c.start(), c.end()) for c in re.finditer(r'<w:tc>.*?</w:tc>', r, re.S)]
        if TX(r[cs[0][0]:cs[0][1]]).strip() == row:
            rh.append((m.start(), cs))
    assert len(rh) == 1, ('row', head, row, len(rh))
    rs, cs = rh[0]
    c0 = ts + rs + cs[col][0]
    c1 = ts + rs + cs[col][1]
    c = d[c0:c1]
    ps = [(m.start(), m.end()) for m in re.finditer(r'<w:p(?: [^>]*)?>.*?</w:p>', c, re.S)]
    ph = [(a, b) for a, b in ps if old in trk.text_of(trk.parse(c[a:b])[1])]
    assert len(ph) == 1, ('cell para', head, row, col, old, TX(c))
    a, b = ph[0]
    h, at = trk.parse(c[a:b])
    trk.replace(at, old, new)
    d = d[:c0 + a] + trk.build(h, at) + d[c0 + b:]


def insert_row_after(head, after_row, texts):
    global d
    ts, te = find_table(head)
    t = d[ts:te]
    for m in re.finditer(r'<w:tr[ >].*?</w:tr>', t, re.S):
        r = m.group(0)
        if TX(re.search(r'<w:tc>.*?</w:tc>', r, re.S).group(0)).strip() == after_row:
            break
    else:
        raise AssertionError(after_row)
    assert '<w:ins ' not in r and '<w:del ' not in r
    new = re.sub(r' w14:(paraId|textId)="[0-9A-F]+"', '', r)
    new = new.replace('<w:trPr>', '<w:trPr><w:ins w:id="%s" %s/>' % (trk.nid(), A()), 1)
    tcs = re.findall(r'<w:tc>.*?</w:tc>', new, re.S)
    assert len(tcs) == len(texts)
    out = new
    for tc, txt in zip(tcs, texts):
        run = re.search(r'<w:r>.*?</w:r>', tc, re.S).group(0)
        rpr = re.search(r'<w:rPr>.*?</w:rPr>', run, re.S).group(0)
        tc2 = tc.replace(run, '<w:ins w:id="%s" %s><w:r>%s<w:t xml:space="preserve">%s</w:t></w:r></w:ins>' % (trk.nid(), A(), rpr, trk.E(txt)))
        out = out.replace(tc, tc2, 1)
    pos = ts + m.end()
    d = d[:pos] + out + d[pos:]


# ---- Abstract, I-B ----
R('For v3, the exact level was recovered on 58% of the scenarios it resolves', 'For v3, the exact level was recovered on 70% of the scenarios it resolves')   # 1
R('v3 does this on 18 of the 30 scenarios', 'v3 does this on 20 of the 30 scenarios')   # 3
# ---- III-B ----
R('leaves them assumed normal. Section III-D shows the rule on one of the cards.',
  'leaves them assumed normal. Other wording about whether misuse or another event happened is neither scored nor treated as unknown. Section III-D shows the rule on one of the cards.')   # 4
R('65% (331/510) of signals are assumed normal', '58% (298/510) of signals are assumed normal')   # 5
cell('Signals (of 510)', 'A  Assumed normal', 1, '331 (65%)', '298 (58%)')   # 6
cell('Signals (of 510)', 'M  Missing', 1, '60 (12%)', '93 (18%)')   # 7
R('says the record of its use is unknown', 'says its use is unknown')   # 8
# ---- IV ----
R('Source: results/2026-11-14-v2-baselines/ (perturbation_runs.csv).', 'Source: results/2026-12-05-behavior-recode-11cards/baselines/ (perturbation_runs.csv).')   # 9
R('with 430 automated tests', 'with 442 automated tests')   # 10
R('matched all 21,444 test rows', 'matched all 20,828 test rows')   # 11
# ---- V-A ----
R('v3 resolves 12 of 30 cards to a single level, the NHIMG-based model 3, v1 10, the equal-weight average 16 and privilege only 12',
  'v3 resolves 10 of 30 cards to a single level, the NHIMG-based model 3, v1 10, the equal-weight average 11 and privilege only 12')   # 12
R('six of its 18 flagged cards (Table XXII) are already at HIGH', 'seven of its 20 flagged cards (Table XXII) are already at HIGH')   # 13
R("the equal-weight average's baseline never exceeds Low at either end", "the equal-weight average's lowest level never exceeds Low")   # 14
# ---- Table IX ----
H9 = 'Equal-weight average'
cell(H9, 'Missing, range opens', 1, '72% (43/60)', '70% (32/46)')   # 15
cell(H9, 'Missing, range opens', 4, '42% (32/77)', '52% (29/56)')   # 16
cell(H9, 'Missing, range opens', 8, '72% (36/50)', '64% (23/36)')   # 17
cell(H9, 'Missing, decision changed', 4, '29% (32, 0)', '26% (29, 0)')   # 18
cell(H9, 'Missing, decision changed', 6, '33% (37, 0)', '23% (26, 0)')   # 19
cell(H9, 'Wrong, level changed', 6, '13%', '11%')   # 20
cell(H9, 'False reassurance', 6, '11% (11/99)', '12% (12/99)')   # 21
cell(H9, 'Unnecessary escalation', 6, '14% (14/98)', '9% (9/98)')   # 22
cell(H9, 'Exact category from evidence alone', 1, '58% (7/12)', '70% (7/10)')   # 23
cell(H9, 'Exact category from evidence alone', 4, '0% (0/16)', '0% (0/11)')   # 24
cell(H9, 'Exact category from evidence alone', 6, '77% (23/30)', '87% (26/30)')   # 25
cell(H9, 'Exact category from evidence alone', 8, '60% (6/10)', '75% (6/8)')   # 26
# ---- Table X ----
H10 = 'Main moves under missing'
cell(H10, 'v3', 3, '9, 24', '9, 23')   # 27
cell(H10, 'v1', 3, '17, 8', '17, 0')   # 28
cell(H10, 'Equal-weight', 1, '32, 0', '29, 0')   # 29
cell(H10, 'Equal-weight', 2, 'MON→INV 21', 'MON→INV 18')   # 30
cell(H10, 'Equal-weight', 3, '10, 12', '11, 8')   # 31
cell(H10, 'Worst case', 1, '37, 0', '26, 0')   # 32
cell(H10, 'Worst case', 2, 'HIGH→CRIT 21; INV→HIGH 13', 'HIGH→CRIT 17; INV→HIGH 6')   # 33
cell(H10, 'Worst case', 3, '14, 11', '9, 12')   # 34
R('for the equal-weight average all 12 downward moves came from over-reported values', 'for the equal-weight average all 8 downward moves came from over-reported values')   # 34a
# ---- V-B ----
R('(77% against 72%)', '(77% against 70%)')   # 35
R('(43% against 30%)', '(46% against 30%)')   # 36
R('the two opened a range equally often (19% and 20%)', 'the two opened a range about equally often (22% and 20%)')   # 37
R('it changed 28% (own policy) to 29% (shared policy) of decisions', 'it changed 23% (own policy) to 29% (shared policy) of decisions')   # 38
# ---- V-C, Table XI ----
R('v3 decision changes per signal on its 12 resolved cards (missing, blurred and wrong tests)', 'v3 decision changes per signal on its 10 resolved cards (missing, blurred and wrong tests)')   # 39
H11 = 'Blur.'
for row, olds, news in [
        ('Target criticality', ['12', '6/12', '5/12', '7/20', '41% (18/44)'], ['10', '5/10', '4/10', '6/17', '41% (15/37)']),
        ('Permission depth', ['10', '5/10', '5/10', '5/20', '38% (15/40)'], ['8', '4/8', '4/8', '4/16', '38% (12/32)']),
        ('Asset consequence', ['12', '3/12', '2/12', '4/23', '19% (9/47)'], ['10', '3/10', '2/10', '2/19', '18% (7/39)']),
        ('Credential leakage', ['3', '1/3', '1/3', '2/6', '4/12'], ['1', '1/1', '1/1', '1/2', '3/4']),
        ('Boundary crossing', ['4', '1/4', '1/4', '1/7', '3/15'], ['3', '1/3', '1/3', '1/6', '3/12']),
        ('Credential mechanism', ['4', '0/4', '0/4', '0/5', '0/13'], ['2', '0/2', '0/2', '0/2', '0/6'])]:   # 40-46
    for k, (o, n) in enumerate(zip(olds, news)):
        if o != n:
            cell(H11, row, k + 1, o, n)
R('Other signals were stated on at most two resolved cards.', 'Other signals were stated on at most two resolved cards; credential leakage and mechanism are shown for comparison.')   # 47
R("Across v3's tests on its 12 resolved cards, 29% (65/226) changed the decision.", "Across v3's tests on its 10 resolved cards, 31% (55/175) changed the decision.")   # 48
R('(30%, 27/91) is not ahead of capability (38%, 28/74)', '(29%, 22/76) is not ahead of capability (40%, 25/63)')   # 49
R('changed the decision in 0 of 16 tests', 'changed the decision in 0 of 6 tests')   # 50
R('On all 12 resolved cards, two or three verified facts (mean 2.4)', 'On all 10 resolved cards, two or three verified facts (mean 2.5)')   # 51
R('They kept the decision itself on 11 of 12', 'They kept the decision itself on 9 of 10')   # 52
R('and capability evidence in 8 of 12', 'and capability evidence in 7 of 10')   # 53
R('Target criticality was essential on 6 cards and permission depth on 5', 'Target criticality was essential on 5 cards and permission depth on 4')   # 54
R('the mean was 2.4', 'the mean was 2.5')   # 55
R('it was possible from evidence alone on 7 of 12 cards, with 3 or 4 facts. On the other 5 it needed 14 or 15 inputs',
  'it was possible from evidence alone on 7 of 10 cards, with 3 or 4 facts. On the other 3 it needed 14 or 15 inputs')   # 56
# ---- V-D, Table XII ----
H12 = 'Upper level raised'
for row, olds, news in [('v3', ['331', '21%', '15%'], ['298', '14%', '11%']),
                        ('v1', ['331', '56%', '24%', '22%'], ['298', '51%', '26%', '24%']),
                        ('Equal-weight', ['331', '39%', '13%', '13%'], ['298', '23%', '9%', '9%']),
                        ('Worst case', ['331', '21%', None, '21%'], ['298', '14%', None, '14%']),
                        ('v2 (same inputs)†', ['331', '12%', '12%'], ['298', '7%', '7%'])]:   # 57-61
    for k, (o, n) in enumerate(zip(olds, news)):
        if o is not None and o != n:
            cell(H12, row, k + 1, o, n)
R('raised the upper level in 21% of 331 tests and opened a gap flag in 15%', 'raised the upper level in 14% of 298 tests and opened a gap flag in 11%')   # 62
R('against 16 of 30 for the equal-weight average 9 of 30 for v1', 'against 11 of 30 for the equal-weight average, 9 of 30 for v1')   # 63
R('On S17 it changed nothing.',
  'On S17 it changed nothing. Taking the two extremes instead (post hoc), every unstated signal assumed normal against every unstated signal missing, the all-normal reading put a card below INVESTIGATE while the all-missing reading put it at INVESTIGATE or above on 9 of 30 cards for v3, the NHIMG-based model and worst case, 13 for privilege only, 27 for v1, 28 for the equal-weight average and 3 for v2 (same inputs); the reverse never happened under the shared policy. Reading silence as normal can make an identity look clean that the same evidence, read as unknown, would send for investigation.')   # two extremes
R('With 65% of facts assumed normal', 'With 58% of facts assumed normal')   # 64
# ---- V-E, V-F, V-G ----
R('+0.25 [0.06, 0.46] for v3', '+0.24 [0.03, 0.45] for v3')   # 65
H13 = 'Below/above'
cell(H13, 'Worst case', 1, '0.46 [0.05, 0.67]', '0.49 [0.08, 0.69]')   # 66
cell(H13, 'Worst case', 2, '4/13', '2/14')
cell(H13, 'Worst case', 3, '−0.03; 0.89', '−0.06; 0.74')
R("The consensus fell inside v3's range on 26 of 30 scenarios.", "The consensus fell inside v3's range on 28 of 30 scenarios.")   # 67
R("v3's own upper end (worst case) agreed slightly better (0.46)", "v3's own upper end (worst case) agreed slightly better (0.49)")   # 68
R('(tau-b 0.63 against 0.36)', '(tau-b 0.63 against 0.43)')   # 69
R("while v1's stayed below High on 20", "while v1's stayed below High on 14")   # 70
R('On the 7 cards where none of the facts v2 reads is missing or partial, its own rule still changed 71% (29/41) of missing tests, against 27% (11/41) under the shared rule.',
  'On the 5 cards where none of the facts v2 reads is missing or partial, its own rule still changed 89% (24/27) of missing tests, against 37% (10/27) under the shared rule.')   # 71
# ---- VI-X ----
R('pinned the exact level on only 7 of 12', 'pinned the exact level on only 7 of 10')   # 72
R('about two-thirds of inputs rest on it', 'about three-fifths of inputs (58%) rest on it')   # 73
R('(0.43 to 0.46, tentatively)', '(0.43 to 0.49, tentatively)')   # 74
R('two-thirds of the inputs were not mentioned', 'three-fifths (58%) of the inputs were not mentioned')   # 75
R('on 8 of 12 cards, capability evidence, guaranteed at least the current priority, but fixed the exact level on only 7 of 12',
  'on 7 of 10 cards, capability evidence, guaranteed at least the current priority, but fixed the exact level on only 7 of 10')   # 76
R('65% of inputs are assumed normal', '58% of inputs are assumed normal')   # 77
R('fell to 28% on the same inputs', 'fell to 23% on the same inputs')   # 78
R('src/test/: 430 automated tests', 'src/test/: 442 automated tests')   # 79
# ---- Appendix tables ----
cell('What we observed', 'Worst case', 2, '27 of 30 cards at HIGH or above; QWK 0.46', '28 of 30 cards at HIGH or above; QWK 0.49')   # 83
H21 = 'v3 minus NHIMG-based; Holm p'
cell(H21, 'Primary', 2, '0.46', '0.49')   # 84
cell(H21, 'Ties to lower level', 2, '0.35', '0.39')
cell(H21, 'S29 as a gap card', 2, '0.38', '0.41')
cell(H21, '2+ levels apart left out (1)', 2, '0.46', '0.48')
cell(H21, 'Flagged cards left out (7)', 2, '0.61', '0.66')
R('It did so on 18 of the 30 scenarios: 12 end at INVESTIGATE and 6 are already at HIGH',
  'It did so on 20 of the 30 scenarios: 13 end at INVESTIGATE and 7 are already at HIGH')   # 85
H22 = 'v3 risk range'
insert_row_after(H22, 'S02', ['S03', 'High to Very high', 'HIGH'])   # 86
insert_row_after(H22, 'S23', ['S24', 'Moderate to High', 'INVESTIGATE'])
cell(H22, 'S23', 1, 'Low to High', 'Low to Very high')   # 86a
R('Source: results/2026-11-14-v2-v3-detail/ (expected outputs, recoded inputs).', 'Source: results/2026-12-05-behavior-recode-11cards/v3-detail/ (expected outputs, recoded inputs).')   # 87
open(W + 'document.xml', 'w').write(d)
print('ok')
