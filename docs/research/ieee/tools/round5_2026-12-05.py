"""Round-5 tracked edits (researcher answers of 2026-12-05): NHIMG codes reviewed without changes; AI use line on proposed rules.
Disclosures kept out of the paper by researcher ruling (recorded in the repository instead)."""
import sys, re, html
SCR = '/private/tmp/claude-501/-Users-vinit-khera-nhi-experiment/361562d6-1c3a-4857-9a24-2e571e36f949/scratchpad/'
src = open(SCR + 'round3.py').read()
exec(src[:src.index('# ===== 1.')])
trk.DATE = '2026-12-05T12:00:00Z'
R('and it did so on provisional codes that two of three alternative coding choices undo.',
  'and it did so on codes that two of three alternative coding choices undo.')
R('and the NHIMG-based codes are a provisional AI first pass.',
  'and the NHIMG-based codes are an AI first pass that the researcher reviewed without changing any code.')
R('its codes are a provisional AI first pass', 'its codes are an AI first pass reviewed by the researcher')
R('and to search for and check public sources.',
  'and to search for and check public sources. AI agents also proposed model and analysis rules; the author accepted or rejected each one, and the decision log records them.')
open(W + 'document.xml', 'w').write(d)
print('ok')
