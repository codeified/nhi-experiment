"""Pattern-class tables and graph data from SAVED runs only (no model is run).

Run:  python3 -I results/2026-11-14-pattern-tables-and-graphs/scripts/make_pattern_tables.py
Exploratory. Verification of model behaviour on synthetic development cards S01-S30, not validation.
Nothing here changes a model; it only reads CSV files saved under results/.
"""
import csv, os, random, sys, collections, json

ROOT = os.getcwd()
COV = ROOT + '/results/2026-11-13-coverage-completion/java/output/'
SW1 = ROOT + '/results/2026-11-13-unknown-rule-swap/run1-v3-unknown-rule-nhimg/java/output/'
SW2 = ROOT + '/results/2026-11-13-unknown-rule-swap/run2-nhimg-unknown-rule-v3/java/output/'
SW3 = ROOT + '/results/2026-11-13-unknown-rule-swap-ns3-pairing/run3-v3-swap-vs-nhimg-NS3/java/output/'
OUT = ROOT + '/results/2026-11-14-pattern-tables-and-graphs/'
TAB = OUT + 'tables/'
GRA = OUT + 'graph_data/'
os.makedirs(TAB, exist_ok=True)
os.makedirs(GRA, exist_ok=True)

B = 2000
SEED = 20261114
CARDS = ['S%02d' % i for i in range(1, 31)]
DIMS = ['D1', 'D2', 'D3', 'D4', 'D5', 'D6']

FOUR = ['v3', 'weighted-average', 'v2', 'nhimg-based']
THREE = ['v3', 'weighted-average', 'nhimg-based']
REFS = ['B1-privilege-only', 'B3-worst-case']
DISPLAY = {'v3': 'v3', 'weighted-average': 'weighted average', 'v2': 'v2',
           'nhimg-based': 'guide-based', 'B1-privilege-only': 'privilege only (reference)',
           'B3-worst-case': 'worst case (reference)'}
FAM = {
    'std': dict(F1='F1', F2='F2', F3a='F3a', F3dim='F3-dim', F4a='F4a', F4b='F4b', F4dim='F4-dim', fleet='F2-fleet'),
    'nhimg-based': dict(F1='F1-N', F2='F2-N', F3a='F3-N-a', F3dim='F3-dim-N', F4a='F4-N-a', F4b='F4-N-b',
                        F4dim='F4-dim-N', fleet='F2-fleet-N'),
}


def fam(model, key):
    return (FAM['nhimg-based'] if model == 'nhimg-based' else FAM['std'])[key]


def armkey(model, arm):
    return 'cards' if model == 'nhimg-based' else arm


def rkey(r):
    return (r['model'], r['arm'], r['family'], r['unit'], r['scenarioId'], r['cell'], r['direction'])


def load_rows(path, status_map=None):
    out = []
    with open(path) as f:
        for r in csv.DictReader(f):
            if status_map is not None:
                r['status'] = status_map[rkey(r)]
            out.append(r)
    return out


def typed(r):
    return dict(model=r['model'], arm=r['arm'], family=r['family'], unit=r['unit'], sid=r['scenarioId'],
                cell=r['cell'], direction=r['direction'], chg=1 if r['decisionChanged'] == 'true' else 0,
                ddir=int(r['decisionDirection']), low=1 if r['lowChanged'] == 'true' else 0,
                high=1 if r['highChanged'] == 'true' else 0, disp=int(r['rankDisplacement']),
                top10=1 if r['top10Before'] != r['top10After'] else 0, status=r['status'])


# ---------------------------------------------------------------- load
cov_rows = load_rows(COV + 'perturbation_runs.csv')
status_map = {}
for r in cov_rows:
    k = rkey(r)
    if k in status_map:
        sys.exit('duplicate row key in coverage rows: %s' % (k,))
    status_map[k] = r['status']
COVT = [typed(r) for r in cov_rows]


def load_swap(path):
    rows = load_rows(path + 'perturbation_runs.csv', status_map)
    return [typed(r) for r in rows]


SW = {'run1': load_swap(SW1), 'run2': load_swap(SW2), 'run3': load_swap(SW3)}


def build_index(rows):
    idx = collections.defaultdict(list)
    for r in rows:
        if r['status'] == 'T':
            idx[(r['model'], r['arm'], r['family'])].append(r)
    return idx


# sources: name -> (index, per-model source label)
def make_source(rowsets):
    """rowsets: model -> list of typed rows"""
    idx = {}
    for m, rows in rowsets.items():
        for k, v in build_index(rows).items():
            idx[k] = v
    return idx


def by_model(rows, models):
    return {m: [r for r in rows if r['model'] == m] for m in models}


SRC = {}
SRC['primary'] = make_source(by_model(COVT, FOUR + REFS))
SRC['primary_oldgen'] = make_source({'v3': [r for r in SW['run2'] if r['model'] == 'v3'],
                                     'weighted-average': [r for r in SW['run2'] if r['model'] == 'weighted-average'],
                                     'nhimg-based': [r for r in SW['run1'] if r['model'] == 'nhimg-based']})
SRC['swap'] = make_source({'v3': [r for r in SW['run1'] if r['model'] == 'v3'],
                           'weighted-average': [r for r in SW['run1'] if r['model'] == 'weighted-average'],
                           'nhimg-based': [r for r in SW['run2'] if r['model'] == 'nhimg-based']})
SRC['swap_pair'] = make_source({'v3': [r for r in SW['run3'] if r['model'] == 'v3'],
                                'weighted-average': [r for r in SW['run3'] if r['model'] == 'weighted-average'],
                                'nhimg-based': [r for r in SW['run3'] if r['model'] == 'nhimg-based']})


def rows(src, model, arm, key):
    return SRC[src].get((model, armkey(model, arm), fam(model, key)), [])


# ---------------------------------------------------------------- bootstrap
rng = random.Random(SEED)
DRAWS = [[rng.randrange(30) for _ in range(30)] for _ in range(B)]
CI = CARDS


def stat(pc):
    """pc: card -> [num, den]. Returns point, lo, hi, den."""
    n = [pc.get(c, [0, 0])[0] for c in CARDS]
    d = [pc.get(c, [0, 0])[1] for c in CARDS]
    D = sum(d)
    if D == 0:
        return None, None, None, 0
    point = sum(n) / D
    vals = []
    for dr in DRAWS:
        dd = sum(d[i] for i in dr)
        if dd:
            vals.append(sum(n[i] for i in dr) / dd)
    vals.sort()
    lo = vals[int(0.025 * (len(vals) - 1))]
    hi = vals[int(0.975 * (len(vals) - 1) + 0.9999999)]
    return point, lo, hi, D


def stat2(pc):
    """pc: card -> [n1, d1, n2, d2]; effect = sum n1/sum d1 - sum n2/sum d2 (unpaired difference of two pooled rates)."""
    v = [pc.get(c, [0, 0, 0, 0]) for c in CARDS]
    if sum(x[1] for x in v) == 0 or sum(x[3] for x in v) == 0:
        return None, None, None, 0
    f = lambda idx: (sum(v[i][0] for i in idx) / sum(v[i][1] for i in idx)) - (sum(v[i][2] for i in idx) / sum(v[i][3] for i in idx))
    point = f(range(30))
    vals = []
    for dr in DRAWS:
        if sum(v[i][1] for i in dr) and sum(v[i][3] for i in dr):
            vals.append(f(dr))
    vals.sort()
    return point, vals[int(0.025 * (len(vals) - 1))], vals[int(0.975 * (len(vals) - 1) + 0.9999999)], sum(x[1] + x[3] for x in v)


def pc_G5_unpaired(src, model, arm):
    pc = {}
    for r in rows(src, model, arm, 'F2'):
        v = pc.setdefault(r['sid'], [0, 0, 0, 0]); v[0] += r['chg']; v[1] += 1
    for r in rows(src, model, arm, 'F4dim'):
        v = pc.setdefault(r['sid'], [0, 0, 0, 0]); v[2] += r['chg']; v[3] += 1
    return pc


def verdict(point, lo, hi, den):
    if den == 0:
        return 'n/e'
    if lo > 0:
        return '+'
    if hi < 0:
        return '-'
    return '0'


def dirsign(point, den):
    if den == 0:
        return 'n/e'
    return '+' if point > 1e-12 else ('-' if point < -1e-12 else '0')


def add(pc, c, n, d):
    v = pc.setdefault(c, [0, 0])
    v[0] += n
    v[1] += d


def pc_G1(src, model, arm, X, Y):
    rs = {(r['sid'], r['unit']): r['chg'] for r in rows(src, model, arm, 'F2')}
    pc = {}
    for c in CARDS:
        if (c, X) in rs and (c, Y) in rs:
            add(pc, c, rs[(c, X)] - rs[(c, Y)], 1)
    return pc


def pc_G2(src, model, arm, key):
    pc = {}
    for r in rows(src, model, arm, key):
        add(pc, r['sid'], r['ddir'], 1)
    return pc


def pc_G3(src, model, arm):
    f2 = {(r['sid'], r['unit']): r['chg'] for r in rows(src, model, arm, 'F2')}
    pc = {}
    for r in rows(src, model, arm, 'F3dim'):
        k = (r['sid'], r['unit'])
        if k in f2:
            add(pc, r['sid'], r['chg'] - f2[k], 1)
    return pc


def pc_G5(src, model, arm):
    f2 = {(r['sid'], r['unit']): r['chg'] for r in rows(src, model, arm, 'F2')}
    pc = {}
    for r in rows(src, model, arm, 'F4dim'):
        k = (r['sid'], r['unit'])
        if k in f2:
            add(pc, r['sid'], f2[k] - r['chg'], 1)
    return pc


def pc_G6(src, model, arm):
    under, over = {}, {}
    for r in rows(src, model, arm, 'F4dim'):
        (under if r['direction'].startswith('-') else over)[(r['sid'], r['unit'])] = r['chg']
    pc = {}
    for k in under:
        if k in over:
            add(pc, k[0], under[k] - over[k], 1)
    return pc


def classify(verd, models):
    """verd: model -> '+', '-', '0', 'n/e'. Returns (class, text)."""
    pos = [m for m in models if verd.get(m) == '+']
    neg = [m for m in models if verd.get(m) == '-']
    nm = lambda ms: ', '.join(DISPLAY[m] for m in ms)
    if pos and neg:
        return 'contradicted', '+: %s; -: %s' % (nm(pos), nm(neg))
    grp, sign = (pos, '+') if pos else (neg, '-')
    k = len(grp)
    if k == 0:
        return 'not shown in any model', ''
    if k == len(models):
        return 'generic', 'all %d (%s)' % (k, sign)
    if k == 1:
        return 'model-specific', '%s only (%s)' % (nm(grp), sign)
    return 'partial', '%s (%s)' % (nm(grp), sign)


# ---------------------------------------------------------------- pattern evaluation
PAIRS = [(DIMS[i], DIMS[j]) for i in range(6) for j in range(i + 1, 6)]


def evaluate(src, arm, models):
    """Returns list of dicts, one per (pattern, model)."""
    res = []

    def put(pat, model, pc, note=''):
        p, lo, hi, d = stat(pc)
        res.append(dict(pattern=pat, model=model, point=p, lo=lo, hi=hi, n=d,
                        verdict=verdict(p, lo, hi, d), dirOnly=dirsign(p, d), note=note))

    for m in models:
        for X, Y in PAIRS:
            put('G1 %s - %s (rate of decision change, F2)' % (X, Y), m, pc_G1(src, m, arm, X, Y))
        put('G2 F2 (up minus down, share of tested rows)', m, pc_G2(src, m, arm, 'F2'))
        put('G2d F1 detail (up minus down)', m, pc_G2(src, m, arm, 'F1'))
        if m != 'nhimg-based':
            put('G3 F3-dim minus F2 (same unit)', m, pc_G3(src, m, arm))
        if m == 'nhimg-based':
            p, lo, hi, d = stat2(pc_G5_unpaired(src, m, arm))
            res.append(dict(pattern='G5 F2 minus F4-dim (same unit and card)', model=m, point=p, lo=lo, hi=hi, n=d,
                            verdict=verdict(p, lo, hi, d), dirOnly=dirsign(p, d),
                            note='unpaired: F2-N units are dimensions, F4-dim-N units are factors, so no same-unit pairing; difference of two pooled rates'))
        else:
            put('G5 F2 minus F4-dim (same unit and card)', m, pc_G5(src, m, arm))
        put('G6 under- minus over-reporting (F4-dim)', m, pc_G6(src, m, arm))
    return res


def class_rows(res, models, view):
    out = []
    pats = []
    for r in res:
        if r['pattern'] not in pats:
            pats.append(r['pattern'])
    for p in pats:
        ms = [m for m in models if m != 'nhimg-based'] if p.startswith('G3') else models
        for mode in ('ci', 'dir'):
            v = {r['model']: (r['verdict'] if mode == 'ci' else r['dirOnly']) for r in res if r['pattern'] == p}
            cl, txt = classify(v, ms)
            note = ''
            if p.startswith('G3'):
                note = 'guide-based excluded: its F3 is the reverse operation (analysis plan 11.2a: at most partial)'
                if cl == 'generic':
                    cl = 'partial (capped: at most partial by pre-declaration)'
            out.append(dict(view=view, pattern=p, rule='CI excludes 0' if mode == 'ci' else 'direction of point estimate',
                            cls=cl, models=txt, note=note))
    return out


def write_csv(path, rows_, cols):
    with open(path, 'w', newline='') as f:
        w = csv.writer(f)
        w.writerow(cols)
        for r in rows_:
            w.writerow([('' if r.get(c) is None else (round(r[c], 4) if isinstance(r.get(c), float) else r.get(c))) for c in cols])


EFFECT_COLS = ['source', 'arm', 'pattern', 'model', 'n_pairs_or_rows', 'effect', 'ci_lo', 'ci_hi', 'verdict_CI', 'direction_only', 'note']
CLASS_COLS = ['source', 'arm', 'view', 'pattern', 'rule', 'class', 'models', 'note']

all_effects, all_classes = [], []


def run_eval(src, arm, label, class_views):
    models_all = sorted(set(m for (m, a, f) in SRC[src].keys()), key=lambda m: (FOUR + REFS).index(m) if m in FOUR + REFS else 99)
    res = evaluate(src, arm, models_all)
    for r in res:
        all_effects.append(dict(source=label, arm=arm, pattern=r['pattern'], model=DISPLAY[r['model']],
                                n_pairs_or_rows=r['n'], effect=r['point'], ci_lo=r['lo'], ci_hi=r['hi'],
                                verdict_CI=r['verdict'], direction_only=r['dirOnly'], note=r['note']))
    for view, ms in class_views:
        for c in class_rows(res, ms, view):
            all_classes.append(dict(source=label, arm=arm, view=c['view'], pattern=c['pattern'], rule=c['rule'],
                                    **{'class': c['cls']}, models=c['models'], note=c['note']))
    return res


# ---------------------------------------------------------------- G4 (fleet tau)
def fleet_rows(path, model_filter):
    out = []
    with open(path) as f:
        for r in csv.DictReader(f):
            if r['model'] in model_filter:
                out.append(r)
    return out


def g4(label, fleet_file, models, view_name, arm):
    fr = fleet_rows(fleet_file, models)
    per = {}
    detail = []
    for m in models:
        rs = [r for r in fr if r['model'] == m and r['arm'] == armkey(m, arm) and r['unit'] in DIMS]
        if not rs:
            continue
        mn = min(float(r['kendallTauB']) for r in rs)
        arg = [r['unit'] for r in rs if abs(float(r['kendallTauB']) - mn) < 1e-9]
        per[m] = arg
        for r in rs:
            detail.append(dict(source=label, arm=arm, model=DISPLAY[m], unit=r['unit'], tau=float(r['kendallTauB']),
                               scenariosT=r.get('scenariosT', 'n/a (old format)'), decisionsChanged=r['decisionsChanged'],
                               lowest=('yes' if r['unit'] in arg else ''), top10Overlap=r['top10Overlap']))
    ms = [m for m in models if m in per]
    cnt = collections.Counter(u for m in ms for u in per[m])
    best, k = (cnt.most_common(1)[0] if cnt else (None, 0))
    names = [DISPLAY[m] for m in ms if best in per[m]]
    if k == len(ms):
        cl = 'generic'
    elif k >= 2:
        cl = 'partial'
    else:
        cl = 'model-specific (no two models share the lowest-tau unit)'
    row = dict(source=label, arm=arm, view=view_name, pattern='G4 F2-fleet: unit whose absence lowers queue tau-b most',
               rule='lowest tau-b (single number per unit, no interval)', **{'class': cl},
               models='; '.join('%s: %s' % (DISPLAY[m], '/'.join(per[m])) for m in ms) +
               ('; shared unit %s by %s' % (best, ', '.join(names)) if k >= 2 else ''), note='')
    all_classes.append(row)
    return detail


G4_COLS = ['source', 'arm', 'model', 'unit', 'tau', 'scenariosT', 'decisionsChanged', 'top10Overlap', 'lowest']
g4_detail = []

for arm in ('arm2', 'arm1'):
    res = run_eval('primary', arm, 'primary (coverage completion, T rows, flag rule)', [('four-model', FOUR), ('three-model (original)', THREE)])
    g4_detail += g4('primary (coverage completion, T rows, flag rule)', COV + 'perturbation_fleet.csv', FOUR, 'four-model', arm)
    g4_detail += g4('primary (coverage completion, T rows, flag rule)', COV + 'perturbation_fleet.csv', THREE, 'three-model (original)', arm)
    # swap views: three applicable models only
    run_eval('primary_oldgen', arm, 'swap comparator: each model under its own rule (first-pass generation, T status joined)', [('three-model (swap set)', THREE)])
    run_eval('swap', arm, 'swap: v3 with guide-based rule (run 1), guide-based with v3 rule N-S2 (run 2)', [('three-model (swap set)', THREE)])
    run_eval('swap_pair', arm, 'swap pairing: v3 swapped vs guide-based N-S3 (run 3)', [('three-model (swap set)', THREE)])
    # G4 under swap: v3 from run1 fleet, guide-based from run2 fleet (separate files), weighted average run1
    def comb_fleet(label, parts):
        rowsout = []
        for model, path in parts:
            rowsout += fleet_rows(path, [model])
        tmp = OUT + 'tmp_fleet.csv'
        with open(tmp, 'w', newline='') as f:
            w = csv.DictWriter(f, fieldnames=['model', 'arm', 'family', 'unit', 'scenarios', 'scenariosT', 'decisionsChanged', 'kendallTauB', 'top10Overlap'], extrasaction='ignore', restval='n/a')
            w.writeheader()
            for r in rowsout:
                w.writerow(r)
        d = g4(label, tmp, THREE, 'three-model (swap set)', arm)
        os.remove(tmp)
        return d
    g4_detail += comb_fleet('swap comparator: each model under its own rule (first-pass generation, T status joined)',
                            [('v3', SW2 + 'perturbation_fleet.csv'), ('weighted-average', SW2 + 'perturbation_fleet.csv'), ('nhimg-based', SW1 + 'perturbation_fleet.csv')])
    g4_detail += comb_fleet('swap: v3 with guide-based rule (run 1), guide-based with v3 rule N-S2 (run 2)',
                            [('v3', SW1 + 'perturbation_fleet.csv'), ('weighted-average', SW1 + 'perturbation_fleet.csv'), ('nhimg-based', SW2 + 'perturbation_fleet.csv')])
    g4_detail += comb_fleet('swap pairing: v3 swapped vs guide-based N-S3 (run 3)',
                            [('v3', SW3 + 'perturbation_fleet.csv'), ('weighted-average', SW3 + 'perturbation_fleet.csv'), ('nhimg-based', SW3 + 'perturbation_fleet.csv')])

write_csv(TAB + 'pattern_effects_by_model.csv', all_effects, EFFECT_COLS)
write_csv(TAB + 'pattern_classes_long.csv', all_classes, CLASS_COLS)
write_csv(TAB + 'pattern_G4_fleet_tau_detail.csv', g4_detail, G4_COLS)

# ---------------------------------------------------------------- compact class tables
def pat_short(p):
    return p.split(' (')[0] if p.startswith('G1') else p


def side_by_side(source_label, arm, rule, views, fname):
    rows_ = []
    pats = []
    for c in all_classes:
        if c['source'] == source_label and c['arm'] == arm and c['rule'] in (rule, 'lowest tau-b (single number per unit, no interval)'):
            if c['pattern'] not in pats:
                pats.append(c['pattern'])
    for p in pats:
        row = {'pattern': p}
        for v in views:
            for c in all_classes:
                if c['source'] == source_label and c['arm'] == arm and c['view'] == v and c['pattern'] == p and \
                        c['rule'] in (rule, 'lowest tau-b (single number per unit, no interval)'):
                    row[v + ' class'] = c['class']
                    row[v + ' models'] = c['models']
        rows_.append(row)
    cols = ['pattern']
    for v in views:
        cols += [v + ' class', v + ' models']
    write_csv(fname, rows_, cols)
    return rows_


PRIM = 'primary (coverage completion, T rows, flag rule)'
for arm in ('arm2', 'arm1'):
    for rule, tag in (('CI excludes 0', 'ci'), ('direction of point estimate', 'dir')):
        side_by_side(PRIM, arm, rule, ['four-model', 'three-model (original)'], TAB + 'class_table_primary_%s_%s.csv' % (arm, tag))
        # swap table: comparator vs swap vs pairing
        rows_ = []
        labs = [('own rule', 'swap comparator: each model under its own rule (first-pass generation, T status joined)'),
                ('swap (run 1 + run 2)', 'swap: v3 with guide-based rule (run 1), guide-based with v3 rule N-S2 (run 2)'),
                ('swap pairing (run 3)', 'swap pairing: v3 swapped vs guide-based N-S3 (run 3)')]
        pats = []
        for c in all_classes:
            if c['source'] == labs[0][1] and c['arm'] == arm and c['pattern'] not in pats and c['rule'] in (rule, 'lowest tau-b (single number per unit, no interval)'):
                pats.append(c['pattern'])
        for p in pats:
            row = {'pattern': p}
            for short, lab in labs:
                for c in all_classes:
                    if c['source'] == lab and c['arm'] == arm and c['pattern'] == p and c['rule'] in (rule, 'lowest tau-b (single number per unit, no interval)'):
                        row[short + ' class'] = c['class']
                        row[short + ' models'] = c['models']
            rows_.append(row)
        cols = ['pattern']
        for short, _ in labs:
            cols += [short + ' class', short + ' models']
        write_csv(TAB + 'class_table_swap_%s_%s.csv' % (arm, tag), rows_, cols)

# class count summary (G1 pairs counted as 15 separate claims)
summ = []
for c in all_classes:
    pass
cnt = collections.Counter()
for c in all_classes:
    p = c['pattern']
    pg = 'G1 (15 dimension pairs)' if p.startswith('G1 ') else p
    cnt[(c['source'], c['arm'], c['view'], c['rule'], pg, c['class'])] += 1
for k, v in sorted(cnt.items()):
    summ.append(dict(source=k[0], arm=k[1], view=k[2], rule=k[3], pattern=k[4], **{'class': k[5]}, count=v))
write_csv(TAB + 'class_counts.csv', summ, ['source', 'arm', 'view', 'rule', 'pattern', 'class', 'count'])

# ---------------------------------------------------------------- graph data
TYPES = [('dimension missing (F2)', 'F2'), ('signal missing (F1)', 'F1'), ('degraded (F4a)', 'F4a'),
         ('wrong value (F4b)', 'F4b'), ('assumed-normal to unknown (F3a)', 'F3a')]
GM = FOUR + REFS


def counts(rs):
    n = len(rs)
    ch = sum(r['chg'] for r in rs)
    up = sum(1 for r in rs if r['ddir'] > 0)
    dn = sum(1 for r in rs if r['ddir'] < 0)
    return n, ch, up, dn


# (a)
ga = []
common = {}
for arm in ('arm2', 'arm1'):
    # common card set = cards on which every dimension is tested (F2 T rows) in v3, weighted average and v2
    # (the guide-based model is excluded from the intersection: only 3 cards have a tested D3 row there)
    sets = []
    for m in ('v3', 'weighted-average', 'v2'):
        rs = rows('primary', m, arm, 'F2')
        for d in DIMS:
            sets.append(set(r['sid'] for r in rs if r['unit'] == d))
    common[arm] = sorted(set(CARDS).intersection(*sets))
for arm in ('arm2', 'arm1'):
    for m in GM:
        if m == 'nhimg-based' and arm == 'arm1':
            continue  # arm-free codes: listed once (under arm2 loop)
        for tname, k in TYPES:
            allr = rows('primary', m, arm, k)
            for scope, sub in (('all tested rows', allr), ('common card set (%d cards)' % len(common[arm]), [r for r in allr if r['sid'] in common[arm]])):
                n, ch, up, dn = counts(sub)
                note = ''
                if m == 'nhimg-based' and k == 'F3a':
                    note = 'reverse operation (unknown to low value), not the same direction as the others'
                if m in REFS:
                    note = 'reference row, not in class count'
                ga.append(dict(model=DISPLAY[m], arm=('cards (arm-free)' if m == 'nhimg-based' else arm), perturbation=tname, scope=scope,
                               n_tested=n, changed=ch, rate=(ch / n if n else None), up_to_higher_decision=up, down_to_lower_decision=dn,
                               rate_up=(up / n if n else None), rate_down=(dn / n if n else None), note=note))
write_csv(GRA + 'graph_a_change_rate_by_perturbation.csv', ga,
          ['model', 'arm', 'perturbation', 'scope', 'n_tested', 'changed', 'rate', 'up_to_higher_decision', 'down_to_lower_decision', 'rate_up', 'rate_down', 'note'])

# (b)
gb = []
with open(COV + 'decision_distribution_all_models.csv') as f:
    for r in csv.DictReader(f):
        if r['model'] in ('v2-X2-sensitivity', 'v2-Dc-native-policy'):
            continue
        tot = int(r['scenarios'])
        vals = [int(r[k]) for k in ('LOW', 'MONITOR_REMEDIATE', 'INVESTIGATE', 'HIGH', 'CRITICAL')]
        gb.append(dict(model=DISPLAY.get(r['model'], r['model']), arm=r['arm'], LOW=vals[0], MONITOR_REMEDIATE=vals[1], INVESTIGATE=vals[2],
                       HIGH=vals[3], CRITICAL=vals[4], high_or_critical=vals[3] + vals[4], share_high_or_critical=(vals[3] + vals[4]) / tot,
                       evidence_gaps=r['evidenceGaps'], cards=tot, note='arm-free card codes' if r['model'] == 'nhimg-based' else ''))
write_csv(GRA + 'graph_b_decision_distribution.csv', gb,
          ['model', 'arm', 'LOW', 'MONITOR_REMEDIATE', 'INVESTIGATE', 'HIGH', 'CRITICAL', 'high_or_critical', 'share_high_or_critical', 'evidence_gaps', 'cards', 'note'])

# (c)
gc = []
for arm in ('arm2', 'arm1'):
    for m in GM:
        if m == 'nhimg-based' and arm == 'arm1':
            continue  # arm-free codes: listed once (under arm2 loop)
        for tname, k in TYPES:
            rs = rows('primary', m, arm, k)
            n = len(rs)
            if n:
                gc.append(dict(model=DISPLAY[m], arm=('cards (arm-free)' if m == 'nhimg-based' else arm), perturbation=tname, n_tested=n,
                               mean_rank_displacement=sum(r['disp'] for r in rs) / n, share_any_rank_move=sum(1 for r in rs if r['disp'] > 0) / n,
                               share_top10_membership_changed=sum(r['top10'] for r in rs) / n,
                               note='rank key and ties differ by model: sizes not comparable across models'))
write_csv(GRA + 'graph_c_rank_movement_by_perturbation.csv', gc,
          ['model', 'arm', 'perturbation', 'n_tested', 'mean_rank_displacement', 'share_any_rank_move', 'share_top10_membership_changed', 'note'])
gcf = [dict(source=d['source'], arm=d['arm'], model=d['model'], unit=d['unit'], kendall_tau_b=d['tau'], scenarios_tested=d['scenariosT'],
            decisions_changed=d['decisionsChanged'], top10_overlap=d['top10Overlap'])
       for d in g4_detail if d['source'] == PRIM and True]
seen = set()
gcf2 = []
for d in gcf:
    k = (d['arm'], d['model'], d['unit'])
    if k not in seen:
        seen.add(k)
        gcf2.append(d)
write_csv(GRA + 'graph_c_queue_stability_fleet.csv', gcf2,
          ['source', 'arm', 'model', 'unit', 'kendall_tau_b', 'scenarios_tested', 'decisions_changed', 'top10_overlap'])

# (d)
counts_rows = {}
with open(COV + 'mse_counts.csv') as f:
    for r in csv.DictReader(f):
        counts_rows[(r['model'], r['arm'], r['target'], r['rule'])] = r
gd = []
with open(COV + 'mse_rates.csv') as f:
    for r in csv.DictReader(f):
        if r['level'] not in ('dimension', 'nhimg-unit'):
            continue
        if r['model'] not in ('v3', 'weighted-average', 'v2', 'nhimg-based', 'B1-privilege-only', 'B3-worst-case'):
            continue
        c = counts_rows[(r['model'], r['arm'], r['target'], r['rule'])]
        solved = int(c['solved'])
        N = int(r['N'])
        gd.append(dict(model=DISPLAY[r['model']], arm=r['arm'], target=r['target'], rule=r['rule'], unit=r['unit'], cards=int(c['cards']),
                       eligible_no_gap=int(c['eligible']), solved_nontrivial=solved, trivial=c['trivial'], not_achievable=c['notAchievable'],
                       N_unit_evidenced=N, evidenced_share=(N / solved if solved else None), essential=int(r['essential']),
                       essential_rate=r['essentialRate'], appearing=int(r['appearing']), appearing_rate=r['appearingRate'],
                       ci_low=r['essentialCiLow'], ci_high=r['essentialCiHigh'], zero_evidence_cards=r['zeroEvidenceCards'],
                       note=('reference row' if r['model'] in REFS else '') + ('; N<8: counts only' if N < 8 else '')))
write_csv(GRA + 'graph_d_minimum_evidence_by_unit.csv', gd,
          ['model', 'arm', 'target', 'rule', 'unit', 'cards', 'eligible_no_gap', 'solved_nontrivial', 'trivial', 'not_achievable', 'N_unit_evidenced',
           'evidenced_share', 'essential', 'essential_rate', 'appearing', 'appearing_rate', 'ci_low', 'ci_high', 'zero_evidence_cards', 'note'])
ge = []
for (mk, arm, tg, rl), c in counts_rows.items():
    if mk in ('v3', 'weighted-average', 'v2', 'nhimg-based', 'B1-privilege-only', 'B3-worst-case'):
        ge.append(dict(model=DISPLAY[mk], arm=arm, target=tg, rule=rl, cards=int(c['cards']), eligible_no_gap=int(c['eligible']),
                       ineligible_gap=int(c['ineligibleGap']), trivial=c['trivial'], not_achievable=c['notAchievable'], solved_nontrivial=c['solved'],
                       min_size_median=c['minSizeMedian']))
write_csv(GRA + 'graph_d_eligible_counts.csv', ge,
          ['model', 'arm', 'target', 'rule', 'cards', 'eligible_no_gap', 'ineligible_gap', 'trivial', 'not_achievable', 'solved_nontrivial', 'min_size_median'])

# (e)
gee = []
for arm in ('arm2', 'arm1'):
    own = {}
    for m in GM:
        if m == 'nhimg-based' and arm == 'arm1':
            continue  # arm-free codes: listed once (under arm2 loop)
        rs = rows('primary', m, arm, 'F2')
        cards_by_dim = {d: set(r['sid'] for r in rs if r['unit'] == d) for d in DIMS}
        own[m] = set.intersection(*cards_by_dim.values()) if all(cards_by_dim.values()) else set()
    four = set(common[arm])
    for m in GM:
        if m == 'nhimg-based' and arm == 'arm1':
            continue  # arm-free codes: listed once (under arm2 loop)
        for setname, cs in (('own-model card set (all six dimensions tested)', own[m]), ('common card set (v3, weighted average and v2 all tested on every dimension)', four)):
            for d in DIMS:
                rs = [r for r in rows('primary', m, arm, 'F2') if r['unit'] == d and r['sid'] in cs]
                n, ch, up, dn = counts(rs)
                gee.append(dict(model=DISPLAY[m], arm=('cards (arm-free)' if m == 'nhimg-based' else arm), card_set=setname, cards_in_set=len(cs),
                                dimension_removed=d, n_tested=n, changed=ch, rate=(ch / n if n else None), up_to_higher_decision=up,
                                down_to_lower_decision=dn, note='reference row' if m in REFS else ''))
write_csv(GRA + 'graph_e_dimension_removal_by_direction.csv', gee,
          ['model', 'arm', 'card_set', 'cards_in_set', 'dimension_removed', 'n_tested', 'changed', 'rate', 'up_to_higher_decision', 'down_to_lower_decision', 'note'])

print('common card sets (graph a):', {a: len(c) for a, c in common.items()})
print('bootstrap B=%d seed=%d' % (B, SEED))
print('rows written:', len(all_effects), len(all_classes))
