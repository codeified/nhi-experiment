"""Tracked-change helpers for editing a .docx document.xml with regexes (no reformatting).
Edits work on one paragraph at a time and respect other authors' existing <w:ins>/<w:del>."""
import re, html

AUTH = 'Claude'
DATE = '2026-11-29T21:00:00Z'
_id = [7000]


def nid():
    _id[0] += 1
    return str(_id[0])


def E(s):
    return html.escape(s, quote=False)


TOK = re.compile(r'<w:pPr>.*?</w:pPr>|<w:ins [^>]*>.*?</w:ins>|<w:moveTo [^>]*>.*?</w:moveTo>|<w:del [^>]*>.*?</w:del>|<w:moveFrom [^>]*>.*?</w:moveFrom>|<w:hyperlink[^>]*>.*?</w:hyperlink>|<w:r(?: [^>]*)?>.*?</w:r>|<w:[A-Za-z]+[^>]*/>', re.S)
RUN = re.compile(r'<w:r(?: [^>]*)?>.*?</w:r>', re.S)


def run_atoms(run, wrap):
    if '<w:t' not in run or re.search(r'<w:(commentReference|footnoteReference|tab|br|drawing)', run):
        return [dict(type='opaque', xml=run if wrap is None else wrap[0] + run + wrap[1])]
    m = re.search(r'<w:rPr>.*?</w:rPr>', run, re.S)
    rpr = m.group(0) if m else ''
    text = ''.join(html.unescape(t) for t in re.findall(r'<w:t(?: [^>]*)?>([^<]*)</w:t>', run))
    return [dict(type='text', text=text, rpr=rpr, wrap=wrap, dele=False)]


def parse(p):
    head = re.match(r'<w:p(?: [^>]*)?>', p).group(0)
    body = p[len(head):-len('</w:p>')]
    atoms, pos = [], 0
    for m in TOK.finditer(body):
        assert body[pos:m.start()].strip() == '', body[pos:m.start()][:80]
        t = m.group(0); pos = m.end()
        if t.startswith('<w:ins ') or t.startswith('<w:moveTo '):
            tag = 'w:ins' if t.startswith('<w:ins ') else 'w:moveTo'
            op = re.match(r'<%s [^>]*>' % tag, t).group(0)
            cl = '</%s>' % tag
            inner = t[len(op):-len(cl)]
            if '<w:del ' in inner or '<w:moveFrom' in inner:
                atoms.append(dict(type='opaque', xml=t))
            else:
                # keep every element inside the insertion (runs AND markers such as commentRangeStart);
                # before 2026-12-02 only runs were kept, which silently dropped markers inside another author's w:ins
                for m2 in TOK.finditer(inner):
                    t2 = m2.group(0)
                    if t2.startswith('<w:r') and not t2.startswith('<w:rPr'):
                        atoms += run_atoms(t2, (op, cl))
                    else:
                        atoms.append(dict(type='opaque', xml=t2))
        elif t.startswith('<w:r'):
            atoms += run_atoms(t, None)
        else:
            atoms.append(dict(type='opaque', xml=t))
    assert body[pos:].strip() == ''
    return head, atoms


def text_of(atoms):
    return ''.join(a['text'] for a in atoms if a['type'] == 'text' and not a['dele'])


def _split(atoms, off):
    """Ensure an atom boundary at accepted-text offset `off`; return index of the first atom at/after it."""
    c = 0
    for i, a in enumerate(atoms):
        if a['type'] != 'text' or a['dele']:
            continue
        L = len(a['text'])
        if c == off:
            return i
        if c < off < c + L:
            k = off - c
            b = dict(a); b['text'] = a['text'][k:]
            a['text'] = a['text'][:k]
            atoms.insert(i + 1, b)
            return i + 1
        c += L
    return len(atoms)


def replace(atoms, old, new):
    t = text_of(atoms)
    assert t.count(old) == 1, ('match count', t.count(old), old[:70])
    s = t.index(old); e = s + len(old)
    i = _split(atoms, s); j = _split(atoms, e)
    rpr = next((a['rpr'] for a in atoms[i:j] if a['type'] == 'text'), '')
    for a in atoms[i:j]:
        if a['type'] == 'text':
            a['dele'] = True
    if new:
        atoms.insert(j, dict(type='text', text=new, rpr=rpr, wrap='CLAUDE', dele=False))


def insert_after(atoms, anchor, new, rpr=None):
    t = text_of(atoms)
    assert t.count(anchor) == 1, ('anchor count', t.count(anchor), anchor[:70])
    e = t.index(anchor) + len(anchor)
    j = _split(atoms, e)
    if rpr is None:
        prev = [a for a in atoms[:j] if a['type'] == 'text']
        rpr = prev[-1]['rpr'] if prev else ''
    atoms.insert(j, dict(type='text', text=new, rpr=rpr, wrap='CLAUDE', dele=False))


def _wrap_open(op):
    return re.sub(r'w:id="\d+"', 'w:id="%s"' % nid(), op)


def build(head, atoms):
    out = [head]
    for a in atoms:
        if a['type'] == 'opaque':
            out.append(a['xml']); continue
        if a['text'] == '':
            continue
        A = 'w:author="%s" w:date="%s"' % (AUTH, DATE)
        if a['wrap'] == 'CLAUDE':
            out.append('<w:ins w:id="%s" %s><w:r>%s<w:t xml:space="preserve">%s</w:t></w:r></w:ins>' % (nid(), A, a['rpr'], E(a['text'])))
        elif a['dele']:
            r = '<w:del w:id="%s" %s><w:r>%s<w:delText xml:space="preserve">%s</w:delText></w:r></w:del>' % (nid(), A, a['rpr'], E(a['text']))
            out.append(r if a['wrap'] is None else _wrap_open(a['wrap'][0]) + r + a['wrap'][1])
        else:
            r = '<w:r>%s<w:t xml:space="preserve">%s</w:t></w:r>' % (a['rpr'], E(a['text']))
            out.append(r if a['wrap'] is None else _wrap_open(a['wrap'][0]) + r + a['wrap'][1])
    out.append('</w:p>')
    return ''.join(out)


def paragraphs(d):
    return [(m.start(), m.end()) for m in re.finditer(r'<w:p(?: [^>]*)?>.*?</w:p>', d, re.S)]


def find_para(d, needle):
    hits = []
    for s, e in paragraphs(d):
        p = d[s:e]
        if '<w:tbl' in p:
            continue
        raw = html.unescape(''.join(re.findall(r'<w:t(?: [^>]*)?>([^<]*)</w:t>', p)))
        if needle.split()[0] not in raw:
            continue
        h, at = parse(p)
        if needle in text_of(at):
            hits.append((s, e))
    assert len(hits) == 1, ('para hits', len(hits), needle[:60])
    return hits[0]


def edit(d, needle, fn):
    s, e = find_para(d, needle)
    h, at = parse(d[s:e])
    fn(at)
    return d[:s] + build(h, at) + d[e:]


def new_para(ppr, runs):
    """runs: list of (text, rpr). Whole paragraph tracked as inserted."""
    A = 'w:author="%s" w:date="%s"' % (AUTH, DATE)
    ppr2 = ppr.replace('</w:pPr>', '<w:rPr><w:ins w:id="%s" %s/></w:rPr></w:pPr>' % (nid(), A)) if '<w:rPr>' not in ppr else ppr
    body = ''.join('<w:r>%s<w:t xml:space="preserve">%s</w:t></w:r>' % (rp, E(t)) for t, rp in runs)
    return '<w:p>%s<w:ins w:id="%s" %s>%s</w:ins></w:p>' % (ppr2, nid(), A, body)


def add_reply(W, d, parent_id, text):
    """Add a threaded reply by AUTH to comment parent_id. Edits comments*.xml files in W; returns new document.xml."""
    c = open(W + 'comments.xml').read()
    pm = re.search(r'<w:comment [^>]*w:id="%s"[^>]*>.*?</w:comment>' % parent_id, c, re.S)
    ppara = re.search(r'w14:paraId="([0-9A-F]+)"', pm.group(0)).group(1)
    cid = nid()
    para = '%08X' % (0x2A000000 + int(cid))
    dur = '%08X' % (0x3B000000 + int(cid))
    c = c.replace('</w:comments>', '<w:comment w:id="%s" w:author="%s" w:date="%s" w:initials="CL"><w:p w14:paraId="%s" w14:textId="77777777"><w:r><w:rPr><w:rStyle w:val="CommentReference"/></w:rPr><w:annotationRef/></w:r><w:r><w:t xml:space="preserve">%s</w:t></w:r></w:p></w:comment></w:comments>' % (cid, AUTH, DATE, para, E(text)))
    open(W + 'comments.xml', 'w').write(c)
    x = open(W + 'commentsExtended.xml').read()
    x = x.replace('</w15:commentsEx>', '<w15:commentEx w15:paraId="%s" w15:paraIdParent="%s" w15:done="0"/></w15:commentsEx>' % (para, ppara))
    open(W + 'commentsExtended.xml', 'w').write(x)
    x = open(W + 'commentsIds.xml').read()
    x = x.replace('</w16cid:commentsIds>', '<w16cid:commentId w16cid:paraId="%s" w16cid:durableId="%s"/></w16cid:commentsIds>' % (para, dur))
    open(W + 'commentsIds.xml', 'w').write(x)
    x = open(W + 'commentsExtensible.xml').read()
    x = x.replace('</w16cex:commentsExtensible>', '<w16cex:commentExtensible w16cex:durableId="%s" w16cex:dateUtc="%s"/></w16cex:commentsExtensible>' % (dur, DATE))
    open(W + 'commentsExtensible.xml', 'w').write(x)
    a = '<w:commentRangeStart w:id="%s"/>' % parent_id
    b = '<w:commentRangeEnd w:id="%s"/>' % parent_id
    assert d.count(a) == 1 and d.count(b) == 1, parent_id
    d = d.replace(a, a + '<w:commentRangeStart w:id="%s"/>' % cid)
    d = d.replace(b, b + '<w:commentRangeEnd w:id="%s"/>' % cid)
    ref = re.search(r'<w:r(?: [^>]*)?>(?:(?!</w:r>).)*<w:commentReference w:id="%s"/></w:r>' % parent_id, d, re.S)
    d = d[:ref.end()] + '<w:r><w:rPr><w:rStyle w:val="CommentReference"/></w:rPr><w:commentReference w:id="%s"/></w:r>' % cid + d[ref.end():]
    return d
