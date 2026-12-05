"""Critic fixes (docs/critique/2026-12-02-critique-round3-4.md) that are factual or concern Claude's own text.
Not applied (researcher decisions): R1 NHIMG review sentence, R2 Limitations disclosures, R3 post-hoc labels, R11, D3, D4."""
import sys, re, html
SCR = '/Users/vinit.khera/nhi-experiment/docs/research/ieee/tools/'
src = open(SCR + 'round3_2026-12-01.py').read()
exec(src[:src.index('# ===== 1.')])
trk.DATE = '2026-12-03T00:40:00Z'

# R2b AI use dates, grammar
R('October to November 2026 [21]', 'October to December 2026 [21]')
R('accessed via Claude Code, Oct.–Nov. 2026.', 'accessed via Claude Code, Oct.–Dec. 2026.')
R('analysis run is saved with its code and inputs.', 'each analysis run is saved with its code and inputs.')
R('A second Python implementation by the implementing agent (not independent)', 'A second Python implementation by the AI implementing agent (not independent)')
# R4 statistics (Claude's round-4 text)
R('from 10,000 resamples of the cards (a card-cluster pairs bootstrap [12])', 'from resampled cards (10,000 resamples unless stated; a card-cluster pairs bootstrap [12])')
R('because intervals from fewer cards are unreliable;', 'a threshold set in advance, since intervals from so few cards would be very unstable;')
# R5 seed range (2026-11-27 ruling: 0.04 to 0.06)
R('ranges from about 0.04 to 0.05 with other bootstrap seeds', 'lies between 0.04 and 0.06 with other bootstrap seeds')
# R6 blurred
R('Like every change, it is applied to one stated fact at a time', 'Like the other two changes, it is applied to one stated fact at a time')
# R7 model descriptions (factual corrections of wording)
R("v1. This was project's earliest model, using an additive weighted scorecard with unchanged weights. It combines them as follows,",
  "v1. The project’s earliest model: an additive weighted scorecard with unchanged weights. Its eight inputs are filled from the 17 signals by a fixed crosswalk, and it combines them as follows,")
R('Worst case. This is v3 model but rated on high pass only. Unlike NHIMG which treats missing signal as moderate at minimum, v3 worst case treats missing signal at max value i.e 100.',
  'Worst case. v3’s high pass alone: every missing fact counts as 100 (a partial range at its top), while assumed-normal facts still count 0. It tests whether the range adds anything over assuming the worst.')
R('v2 (reference). This was an earlier variant of v3 with 18-signal model, which also lets',
  'v2 (reference). The project’s earlier 18-signal model, from which v3 was derived. It also lets')
R('Missing facts moved urgent decisions down to INVESTIGATE, never lower;', 'Missing facts moved decisions down in 29 of 32 changes, never below INVESTIGATE;')
# R8 unknown rule
R("(as per the guide's “at least Medium”)", '(our factor-level reading of the guide’s “at least Medium” likelihood)')
# R9 override 1
R('(1) a valid credential found leaked is Critical until rotated;', '(1) a valid credential found leaked is Critical until rotated (applied when the leak is outside the organization);')
# R10 minor
R('condensed to one row per group', 'condensed to one row per category')
R('We recorded predictions for five models and then the export.', 'We recorded predictions for five models before the export.')
R('“actual usage  is not specified”', '“actual usage is not specified”')

REPLY_EDIT = []
open(W + 'document.xml', 'w').write(d)
print('ok')
