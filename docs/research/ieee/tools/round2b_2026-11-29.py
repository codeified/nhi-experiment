"""Replace Claude's pending Table XVIII (D4.3 only) and the A-E intro with a 17-signal score table (Report 5 A8 + SPEC_v3).
Both targets are Claude's own pending tracked insertions from round 2, so they are rewritten in place (still tracked as Claude insertions)."""
import sys, re, html
sys.path.insert(0, '/Users/vinit.khera/nhi-experiment/docs/research/ieee/tools')
import trk

W = sys.argv[1].rstrip('/') + '/word/'
trk.DATE = '2026-11-30T00:30:00Z'
d = open(W + 'document.xml').read()
trk._id[0] = max(int(x) for x in re.findall(r'w:id="(\d+)"', d)) + 100


def A():
    return 'w:author="%s" w:date="%s"' % (trk.AUTH, trk.DATE)


SZ14 = '<w:rPr><w:sz w:val="14"/><w:szCs w:val="14"/></w:rPr>'
SZ16 = '<w:rPr><w:sz w:val="16"/><w:szCs w:val="16"/></w:rPr>'
SC16 = '<w:rPr><w:smallCaps/><w:sz w:val="16"/><w:szCs w:val="16"/></w:rPr>'
BODY_PPR = '<w:pPr><w:spacing w:after="60"/><w:ind w:firstLine="200"/><w:jc w:val="both"/></w:pPr>'
CAP1_PPR = '<w:pPr><w:keepNext/><w:spacing w:before="120"/><w:jc w:val="center"/></w:pPr>'
CAP2_PPR = '<w:pPr><w:keepNext/><w:spacing w:after="60"/><w:jc w:val="center"/></w:pPr>'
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
    body = '' if text == '' else '<w:ins w:id="%s" %s><w:r>%s<w:t xml:space="preserve">%s</w:t></w:r></w:ins>' % (trk.nid(), A(), rpr, trk.E(text))
    return '<w:tc>%s<w:p>%s%s</w:p></w:tc>' % (tcpr, ppr, body)


SIG = [
 ('D1.1 Mechanism strength', ['No static secret: platform identity with short-lived tokens', 'Strong asymmetric keys (RSA 2048+ or suitable elliptic-curve)', 'Standard symmetric secret (API key, connection string, client secret)', 'Weak or legacy mechanism (Basic authentication, short user-chosen password)', 'No condition set; 100 may not be assigned']),
 ('D1.2 Validity and renewal', ['Token valid one hour or less, expiring automatically', 'Automated rotation at intervals under 90 days', 'Lifetime over 90 days, manually rotated in the last 12 months', 'Past its validity boundary, or not rotated for over 12 months', 'Never expires, with no way to rotate it']),
 ('D1.3 Sharing and reuse', ['Unique to one workload and one environment', 'Shared by replicas of one workload', 'Reused across environments (e.g., development and staging)', 'Reused across application stacks or business units', 'Root or administrative credential shared tenant-wide']),
 ('D2.1 Workload binding', ['Verified, active binding to its workload', 'Intermittent but expected binding (e.g., serverless)', 'Broken or unverifiable binding after changes', 'Enabled, with no valid workload', 'Workload deleted; identity still enabled with entitlements']),
 ('D2.2 Ownership', ['Owner, purpose and cost center verified and current', 'Metadata stale; the named owner is still active', 'Required metadata missing', 'The named owner has left or is invalid', 'Owner and purpose cannot be reconstructed']),
 ('D2.3 Dormancy', ['No inactivity concern for its expected cadence', '1–29 days inactive, abnormal for its cadence', '30–89 days inactive', '90–364 days inactive', '365 days or more inactive, with no exception']),
 ('D3.1 Volume and rate', ['Within ±2 standard deviations of the 30-day mean', 'Brief spike (up to 3 SD, under an hour)', 'Sustained drift (over 5× for 4+ hours) or a sharp surge', 'Automated authentication-failure pattern (password spray)', 'Bulk queries at throttling limits with extraction']),
 ('D3.2 Sequence and tool use', ['Usual methods on usual resources; an agent’s tool calls stay within approved bounds', 'Isolated discovery calls, or agent loops contained in its workspace', 'A new state-changing method, or agent tools reaching unmapped data', 'Automated recursive reconnaissance or tool probing beyond its domain', 'Confirmed unauthorized administration or exfiltration']),
 ('D3.3 Network location', ['Approved internal networks or gateways', 'Cloud-provider or rare regional sites within approved geography', 'Outside its usual regional footprint', 'VPN, proxy, Tor exit or unvetted cloud host', 'Impossible travel between regions']),
 ('D4.1 Permission depth', ['One action on one resource', 'Bounded read across a defined collection', 'Environment-scoped data change, or read of sensitive or regulated cleartext', 'Infrastructure or access administration on a critical tier', 'Tenant-wide or root administration']),
 ('D4.2 Boundary crossing', ['Confined to its own environment', 'Read-only view of sibling non-production environments', 'Non-production to production, data plane only', 'Non-production to production with control-plane administration', 'Administrative authority across tenants or organizations']),
 ('D4.3 Least-privilege gap', ['No verified gap, or excess covered by an approved, time-bound exception', 'Surplus within the required class (unused actions, broader scope)', 'One class above the need, or sensitive or regulated read beyond need', 'Administrative surplus where the need is data-plane change or less', 'Escalation-capable surplus: can grant roles, consent or bindings, or mint credentials']),
 ('D5.1 Network exposure', ['Private runtime with no public path', 'Public, behind an authenticated perimeter (WAF, mTLS)', 'Internal only, but broadly reachable without segmentation', 'Exposed without adequate filtering, or a verified exploit path (e.g., SSRF)', 'Unauthenticated public interface grants access']),
 ('D5.2 Credential leakage', ['Full recent scan coverage, no active leak', 'Live secret in restricted admin logs, or a leak blocked at the perimeter', 'Live secret in cleartext in broad-audience internal stores', 'Untrusted code or an exploit can obtain live secrets', 'Live production secret exposed publicly']),
 ('D5.3 Federation and trust', ['Trust limited to its own workload', 'Cross-account trust within the enterprise only', 'Named external partner, with caller conditions', 'External federation with weak claim checks', 'Wildcard or open multi-tenant trust']),
 ('D6.1 Target criticality', ['Isolated sandbox with no dependencies', 'Tier 3 non-critical utility', 'Tier 2 standalone production service', 'Tier 1 core platform with many dependents', 'Tenant or control-plane apex']),
 ('D6.2 Asset consequence', ['No material disruption', 'Recovers automatically within minutes', 'Multi-hour outage of an essential workflow', 'Regulated or highly sensitive data whose exposure requires disclosure, penalties or a regulatory response', 'Unrecoverable loss (e.g., master configuration, disaster-recovery resources)']),
]
assert len(SIG) == 17 and all(len(c) == 5 for _, c in SIG)
SC = ['0', '25', '50', '75', '100']
widths = [1180, 420, 3440]
t = ['<w:tbl><w:tblPr><w:tblW w:w="5040" w:type="dxa"/><w:jc w:val="center"/><w:tblCellMar><w:left w:w="10" w:type="dxa"/>'
     '<w:right w:w="10" w:type="dxa"/></w:tblCellMar><w:tblLook w:val="0000" w:firstRow="0" w:lastRow="0" w:firstColumn="0" '
     'w:lastColumn="0" w:noHBand="0" w:noVBand="0"/></w:tblPr><w:tblGrid>' + ''.join('<w:gridCol w:w="%d"/>' % w for w in widths) + '</w:tblGrid>']


def row(cells, top, bottom, bold, header=False):
    tr = '<w:tr><w:trPr>%s<w:jc w:val="center"/><w:ins w:id="%s" %s/></w:trPr>' % ('<w:cantSplit/>' + ('<w:tblHeader/>' if header else ''), trk.nid(), A())
    return tr + ''.join(cell(c, widths[i], top, bottom, bold, i == 1) for i, c in enumerate(cells)) + '</w:tr>'


t.append(row(['Signal', 'Score', 'Condition'], True, True, True, header=True))
for k, (name, conds) in enumerate(SIG):
    for j in range(5):
        t.append(row([name if j == 0 else '', SC[j], conds[j]], j == 0 and k > 0, k == 16 and j == 4, False))
t.append('</w:tbl>')

new_table = (P([('TABLE XVIII', SZ16)], CAP1_PPR)
             + P([('Signal scores: the condition for each score, from 0 (normal) to 100 (maximum)', SC16)], CAP2_PPR)
             + ''.join(t)
             + P([('Conditions shortened from Report 5, Appendix A8, with SPEC_v3.md revisions for permission depth at 50, asset consequence at 75 and the least-privilege gap. D1.2 also takes the certificate conditions of the former D2.4, and D3.2 the AI-agent conditions of the former D3.4; the higher level met applies. A score is given only when its condition is stated. Mechanism strength has no condition at 100, and the behavior conditions at 100 describe confirmed misuse, which the coding rule does not score (Section III-B); no card is coded at these levels. Least-privilege classes, from permission depth: single action or resource; bounded read; data-plane change; infrastructure or access administration; tenant or root administration. Unstated need: assumed 0 in Arm 1, missing in Arm 2.', SZ14)], NOTE_PPR))

# locate Claude's pending block: caption "TABLE XVIII" ... through the note starting "Classes, from permission depth"
paras = trk.paragraphs(d)
def ptext(s, e):
    return html.unescape(''.join(re.findall(r'<w:t(?: [^>]*)?>([^<]*)</w:t>', d[s:e])))
cap = [(s, e) for s, e in paras if ptext(s, e) == 'TABLE XVIII']
note = [(s, e) for s, e in paras if ptext(s, e).startswith('Classes, from permission depth')]
assert len(cap) == 1 and len(note) == 1, (len(cap), len(note))
bs, be = cap[0][0], note[0][1]
block = d[bs:be]
assert 'w:author="Claude"' in block and 'Vinit' not in block, 'block is not purely Claude-pending'
d = d[:bs] + new_table + d[be:]

# rewrite Claude's pending A-E intro paragraph
intro = [(s, e) for s, e in trk.paragraphs(d) if ptext(s, e).startswith('Every signal is scored on five anchors')]
assert len(intro) == 1
s, e = intro[0]
assert 'Vinit' not in d[s:e]
d = d[:s] + P([('Every signal is scored on five levels: 0 is normal (the risky condition is absent), 25, 50 and 75 are rising levels, and 100 is the maximum; level = score/25. Table XVIII gives the condition each score requires, for all 17 signals. The conditions are shortened from the project’s fifth progress report (Report 5, Appendix A8, in the repository under docs/sources/), which also lists the evidence each score needs. v3’s changes come from SPEC_v3.md: two merged pairs, revised conditions for permission depth at 50 and asset consequence at 75, and the new least-privilege gap.', '')]) + d[e:]

open(W + 'document.xml', 'w').write(d)
print('ok')
