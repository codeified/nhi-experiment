"""Round 6a (2026-12-05): text-only edits that the behavior recode fixes regardless of the final run:
the coding-rule clause (4) and the S17 coding, Table VI/VII and S17 averaging sentences (S17 inputs are final)."""
import sys, re, html
SCR = '/private/tmp/claude-501/-Users-vinit-khera-nhi-experiment/361562d6-1c3a-4857-9a24-2e571e36f949/scratchpad/'
src = open(SCR + 'round3.py').read()
exec(src[:src.index('# ===== 1.')])
trk.DATE = '2026-12-05T18:00:00Z'
R('(4) Any wording about whether misuse or another event happened is neither scored nor treated as unknown.',
  '(4) Behavior signals are missing when the card says that the identity’s use, or the record that would show its use, is unknown or not supplied; wording that no anomaly or misuse is described, reported or evidenced leaves them assumed normal.')
R('Event wording only (“no unauthorized modification is described”; “actual usage is not specified”)',
  '“Actual usage of the elevated permissions is not specified”')
# Table VI behavior code A -> M: the cell right after that text
def cell_after(needle, k, old, new):
    global d
    ps = trk.paragraphs(d)
    idx = [i for i, (a, b) in enumerate(ps) if needle in html.unescape(''.join(re.findall(r'<w:t(?: [^>]*)?>([^<]*)</w:t>', d[a:b])))]
    assert len(idx) == 1, (needle, idx)
    a, b = ps[idx[0] + k]
    h, at = trk.parse(d[a:b])
    assert trk.text_of(at) == old, trk.text_of(at)
    trk.replace(at, old, new)
    d = d[:a] + trk.build(h, at) + d[b:]
# apply after the R above changed the text
cell_after('“Actual usage of the elevated permissions is not specified”', 1, 'A', 'M')
cell_after('Exposure = max(D5, behavior)', 2, '0', 'max(0, 100) = 100')
R('“No unauthorized modification is described” and “actual usage is not specified” are about whether something happened, so they are event wording, and behavior stays assumed normal.',
  '“Actual usage of the elevated permissions is not specified” says the record of its use is unknown, so the three behavior signals are missing too. “No unauthorized modification is described” on its own would have left them assumed normal.')
R('The two unknown credential facts do not change this card. Nor does the reading of the usage sentence: treating every assumed-normal signal of S17 as unknown leaves it CRITICAL.',
  'Its five unknown facts (two credential, three behavior) do not change this card, and treating its remaining assumed-normal signals as unknown would leave it CRITICAL too.')
R('The two credential signals are missing, so they count', 'The two credential signals and the three behavior signals are missing, so they count')
R('the additive scorecard v1 gave Low to Moderate, and the equal-weight average gave Low: the severe privilege and consequence signals were averaged with eleven assumed-normal ones.',
  'the additive scorecard v1 gave Low to High, and the equal-weight average gave Low to Moderate: at their low ends, the severe privilege and consequence signals were averaged with eight assumed-normal and five unknown signals, all counted as 0.')
R('On S17, the severe privilege and consequence signals were averaged with eleven assumed-normal ones, which gave Low.',
  'On S17, the severe privilege and consequence signals were averaged with eight assumed-normal and five unknown signals, which gave Low at the low end (Low to Moderate overall).')
R('S17 shows why: the severe privilege and consequence signals were averaged with eleven assumed-normal ones.',
  'S17 shows why: the severe privilege and consequence signals were averaged with eight assumed-normal and five unknown ones.')
R('on S17 they gave Low or Low to Moderate where the experts gave Very high.',
  'on S17 they gave Low to Moderate (equal-weight) and Low to High (v1) where the experts gave Very high.')
R('(S17: Low where the experts gave Very high)', '(S17: Low to Moderate where the experts gave Very high)')
open(W + 'document.xml', 'w').write(d)
print('ok')
