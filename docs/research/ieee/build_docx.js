// Builds main.docx (IEEE-style Word layout) from main.tex and references.bib.
// Handles only the LaTeX subset used in main.tex. Usage: node build_docx.js  (needs the npm package docx)
const fs = require('fs');
const path = require('path');
const D = require('docx');
const { Document, Packer, Paragraph, TextRun, Table, TableRow, TableCell, WidthType, AlignmentType,
  BorderStyle, SectionType, LevelFormat, Footer, PageNumber, ShadingType } = D;

const dir = __dirname;
const tex = fs.readFileSync(path.join(dir, 'main.tex'), 'utf8').replace(/^\s*%.*$/gm, '');
const bib = fs.readFileSync(path.join(dir, 'references.bib'), 'utf8');

const FONT = 'Times New Roman', PT = 20; // 10 pt body
const RED = 'C00000';

// ---------- references (IEEE, citation order) ----------
const REF = {
  owasp2025nhi: 'OWASP Foundation, "OWASP Non-Human Identities Top 10 – 2025," 2025. [Online]. Available: https://owasp.github.io/www-project-non-human-identities-top-10/2025/',
  nist80030r1: 'Joint Task Force Transformation Initiative, "Guide for conducting risk assessments," National Institute of Standards and Technology, NIST Special Publication 800-30 Rev. 1, 2012, doi: 10.6028/NIST.SP.800-30r1.',
  nist80053r5: 'Joint Task Force, "Security and privacy controls for information systems and organizations," National Institute of Standards and Technology, NIST Special Publication 800-53 Rev. 5, 2020, doi: 10.6028/NIST.SP.800-53r5.',
  cox2008matrices: 'L. A. Cox Jr., "What\'s wrong with risk matrices?," Risk Analysis, vol. 28, no. 2, pp. 497–512, 2008, doi: 10.1111/j.1539-6924.2008.01030.x.',
  hubbard2010scoring: 'D. Hubbard and D. Evans, "Problems with scoring methods and ordinal scales in risk assessment," IBM Journal of Research and Development, vol. 54, no. 3, pp. 2:1–2:10, 2010, doi: 10.1147/JRD.2010.2042914.',
  cisa2022ssvc: 'Cybersecurity and Infrastructure Security Agency, "CISA stakeholder-specific vulnerability categorization guide," Nov. 2022. [Online]. Available: https://www.cisa.gov/sites/default/files/publications/cisa-ssvc-guide%20508c.pdf',
  first2023cvss4: 'FIRST, "Common Vulnerability Scoring System version 4.0: Specification document," Forum of Incident Response and Security Teams, 2023. [Online]. Available: https://www.first.org/cvss/v4.0/specification-document',
  nhimg2026guide: 'NHI Mgmt Group, "NHI risk scoring guide: Prioritising machine identity risk," L. Choda, Ed., Oct. 2026. [Online]. Available: https://nhimg.org/nhi-risk-scoring-guide',
  bradbury2023okta: 'D. Bradbury, "Unauthorized access to Okta\'s support case management system: Root cause and remediation," Okta Security, Nov. 3, 2023. [Online]. Available: https://sec.okta.com/articles/2023/11/unauthorized-access-oktas-support-case-management-system-root-cause/',
  zaman2025cloudflare: 'S. Zaman, C. Strubhart, and G. Bourzikas, "The impact of the Salesloft Drift breach on Cloudflare and our customers," The Cloudflare Blog, Sep. 2, 2025. [Online]. Available: https://blog.cloudflare.com/response-to-salesloft-drift-incident/',
  masters2025huntress: 'B. Masters, "Active exploitation of Gladinet CentreStack/Triofox insecure cryptography vulnerability," Huntress, Dec. 10, 2025 (updated Dec. 18, 2025). [Online]. Available: https://www.huntress.com/blog/active-exploitation-gladinet-centrestack-triofox-insecure-cryptography-vulnerability',
  cohen1968kappa: 'J. Cohen, "Weighted kappa: Nominal scale agreement provision for scaled disagreement or partial credit," Psychological Bulletin, vol. 70, no. 4, pp. 213–220, 1968, doi: 10.1037/h0026256.',
  krippendorff2004content: 'K. Krippendorff, Content Analysis: An Introduction to Its Methodology, 2nd ed. Thousand Oaks, CA, USA: Sage, 2004.',
  holm1979: 'S. Holm, "A simple sequentially rejective multiple test procedure," Scandinavian Journal of Statistics, vol. 6, no. 2, pp. 65–70, 1979.',
  gwet2008ac2: 'K. L. Gwet, "Computing inter-rater reliability and its variance in the presence of high agreement," British Journal of Mathematical and Statistical Psychology, vol. 61, no. 1, pp. 29–48, 2008, doi: 10.1348/000711006X126600.',
  kendall1945ties: 'M. G. Kendall, "The treatment of ties in ranking problems," Biometrika, vol. 33, no. 3, pp. 239–251, 1945, doi: 10.1093/biomet/33.3.239.',
  cameron2008bootstrap: 'A. C. Cameron, J. B. Gelbach, and D. L. Miller, "Bootstrap-based improvements for inference with clustered errors," The Review of Economics and Statistics, vol. 90, no. 3, pp. 414–427, 2008, doi: 10.1162/rest.90.3.414.',
};
const bibKeys = [...bib.matchAll(/@\w+\{([^,]+),/g)].map(m => m[1].trim());
const onlineKeys = new Set([...bib.matchAll(/@\w+\{([^,]+),[^@]*?Accessed/g)].map(m => m[1].trim()));
for (const k of bibKeys) if (!REF[k]) throw new Error('No formatted reference for ' + k);

const docStart = tex.indexOf('\\begin{document}');
const citeOrder = [];
for (const m of tex.slice(docStart).matchAll(/\\cite(?:\[[^\]]*\])?\{([^}]*)\}/g))
  for (const k of m[1].split(',').map(s => s.trim())) if (!citeOrder.includes(k)) citeOrder.push(k);
for (const k of citeOrder) if (!REF[k]) throw new Error('Cited key not in bib: ' + k);
const citeNum = k => citeOrder.indexOf(k) + 1;

// ---------- labels: sections and tables ----------
const ROMAN = ['', 'I', 'II', 'III', 'IV', 'V', 'VI', 'VII', 'VIII', 'IX', 'X', 'XI', 'XII', 'XIII', 'XIV', 'XV', 'XVI', 'XVII', 'XVIII', 'XIX', 'XX'];
const LET = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ';
const labels = {};
(function assignLabels() {
  let sec = 0, sub = 0, tab = 0, inApp = false, app = -1;
  const re = /\\(section\*?|subsection|appendices|label|caption)\{?([^}]*)\}?/g;
  let m;
  const body = tex.slice(docStart);
  while ((m = re.exec(body))) {
    if (m[1] === 'appendices') { inApp = true; continue; }
    if (m[1] === 'section') { if (inApp) { app++; sub = 0; } else { sec++; sub = 0; } }
    else if (m[1] === 'subsection') sub++;
    else if (m[1] === 'caption') tab++;
    else if (m[1] === 'label') {
      const before = body.slice(Math.max(0, m.index - 400), m.index);
      const isTable = before.lastIndexOf('\\caption') > before.lastIndexOf('\\subsection') && /tab:/.test(m[2]);
      labels[m[2]] = isTable ? ROMAN[tab] : (inApp ? LET[app] + (sub ? '-' + sub : '') : ROMAN[sec] + (sub ? '-' + LET[sub - 1] : ''));
    }
  }
})();

// ---------- inline LaTeX to runs ----------
function readGroup(s, i) { // s[i] === '{'
  let depth = 0, j = i;
  for (; j < s.length; j++) {
    if (s[j] === '\\') { j++; continue; }
    if (s[j] === '{') depth++;
    else if (s[j] === '}') { depth--; if (depth === 0) break; }
  }
  return [s.slice(i + 1, j), j + 1];
}
function mathText(m) {
  const map = { '\\times': '×', '\\ge': '≥', '\\le': '≤', '\\pm': '±', '\\dagger': '†', '\\ddagger': '‡',
    '\\Rightarrow': '⇒', '\\to': '→', '\\lceil': '⌈', '\\rceil': '⌉', '\\lfloor': '⌊', '\\rfloor': '⌋',
    '\\cdot': '·', '\\ast': '*', '\\quad': '  ', '\\min': 'min', '\\max': 'max', '\\,': ' ', '\\ ': ' ' };
  let t = m.replace(/\\text\{([^}]*)\}/g, '$1');
  for (const [k, v] of Object.entries(map)) t = t.split(k).join(v);
  t = t.replace(/\^\{?([†‡])\}?/g, '$1').replace(/</g, '<').replace(/&/g, '').replace(/[{}]/g, '');
  t = t.replace(/(^|[^\w])-(?=[\d.])/g, '$1−').replace(/^-$/, '−').replace(/\s+/g, ' ');
  return t.trim() === '' ? t : t;
}
function inline(s, st = {}) {
  const runs = [];
  let buf = '';
  const flush = () => { if (buf) { runs.push({ text: buf, ...st }); buf = ''; } };
  for (let i = 0; i < s.length;) {
    const c = s[i];
    if (c === '\\') {
      const m = /^\\([a-zA-Z]+\*?|.)/.exec(s.slice(i));
      const cmd = m[1]; i += m[0].length;
      const arg = () => { while (s[i] === ' ') i++; if (s[i] === '{') { const [g, j] = readGroup(s, i); i = j; return g; } return ''; };
      const opt = () => { if (s[i] === '[') { const j = s.indexOf(']', i); const o = s.slice(i + 1, j); i = j + 1; return o; } return null; };
      const simple = { '%': '%', '&': '&', '_': '_', '#': '#', '$': '$', ',': ' ', ' ': ' ', '\\': ' ', ldots: '…', quad: '  ', textbackslash: '\\' };
      if (cmd in simple) { buf += simple[cmd]; continue; }
      flush();
      if (cmd === 'textbf') runs.push(...inline(arg(), { ...st, bold: true }));
      else if (cmd === 'emph' || cmd === 'textit') runs.push(...inline(arg(), { ...st, italics: true }));
      else if (cmd === 'texttt' || cmd === 'url') runs.push(...inline(arg(), { ...st, font: 'Courier New' }));
      else if (cmd === 'textcolor') { arg(); runs.push(...inline(arg(), { ...st, color: RED, bold: true })); }
      else if (cmd === 'cite') {
        const o = opt(); const keys = arg().split(',').map(k => k.trim());
        const nums = keys.map(citeNum);
        let txt = nums.map(n => `[${n}]`).join(', ');
        if (o) txt = `[${nums[0]}, ${o.replace(/~/g, ' ')}]`;
        runs.push({ text: txt, ...st });
      } else if (cmd === 'ref') runs.push({ text: labels[arg()] || '??', ...st });
      else if (cmd === 'label' || cmd === 'vthree' || cmd === 'footnotesize' || cmd === 'small' || cmd === 'scriptsize') { if (cmd === 'label') arg(); if (cmd === 'vthree') buf += 'v3'; }
      else if (cmd === 'multicolumn') { arg(); arg(); runs.push(...inline(arg(), st)); }
      else { const a = arg(); if (a) runs.push(...inline(a, st)); }
    } else if (c === '$') {
      const j = s.indexOf('$', i + 1); flush();
      runs.push({ text: mathText(s.slice(i + 1, j)), ...st }); i = j + 1;
    } else if (c === '{') { flush(); const [g, j] = readGroup(s, i); runs.push(...inline(g, st)); i = j; }
    else if (c === '~') { buf += ' '; i++; }
    else if (s.startsWith('---', i)) { buf += '—'; i += 3; }
    else if (s.startsWith('--', i)) { buf += '–'; i += 2; }
    else if (s.startsWith('``', i)) { buf += '“'; i += 2; }
    else if (s.startsWith("''", i)) { buf += '”'; i += 2; }
    else if (c === '`') { buf += '‘'; i++; }
    else if (c === '\n') { buf += ' '; i++; }
    else { buf += c; i++; }
  }
  flush();
  return runs.map(r => ({ ...r, text: r.text.replace(/ {2,}/g, ' ') }));
}
const tr = (r, size = PT) => new TextRun({ text: r.text, bold: r.bold, italics: r.italics, color: r.color,
  font: r.font || FONT, size: r.size || size });
const para = (s, o = {}) => new Paragraph({ alignment: o.align || AlignmentType.JUSTIFIED,
  spacing: { after: o.after ?? 60, before: o.before ?? 0, line: 240 }, indent: o.indent,
  keepNext: o.keepNext, numbering: o.numbering,
  children: (typeof s === 'string' ? inline(s) : s).map(r => tr(r, o.size)) });

// ---------- tables ----------
let tableNo = 0;
const border = { style: BorderStyle.SINGLE, size: 4, color: '000000' };
const none = { style: BorderStyle.NONE, size: 0, color: 'FFFFFF' };
function buildTable(src, width) {
  const caption = (/\\caption\{/.exec(src)) ? readGroup(src, src.indexOf('\\caption{') + 8)[0] : '';
  const label = (/\\label\{([^}]*)\}/.exec(src) || [])[1];
  const fsz = /\\scriptsize|\\footnotesize/.test(src) ? 15 : 16;
  tableNo++;
  let body = src.slice(src.indexOf('\\begin{tabular}') + '\\begin{tabular}'.length);
  body = body.slice(readGroup(body, body.indexOf('{'))[1], body.indexOf('\\end{tabular}'));
  const notes = [];
  const after = src.slice(src.indexOf('\\end{tabular}') + 13).replace(/\\label\{[^}]*\}/g, '')
    .replace(/\\vspace\{[^}]*\}/g, '').replace(/\\(par|raggedright|scriptsize|footnotesize)\b/g, '').trim();
  if (after) notes.push(after);
  const rows = [];
  let lineAfter = new Set();
  const parts = body.split(/\\\\/);
  for (let raw of parts) {
    const hadRule = /\\(midrule|toprule)/.test(raw);
    raw = raw.replace(/\\(toprule|midrule|bottomrule)/g, '').replace(/\\setlength\{[^}]*\}\{[^}]*\}/g, '').trim();
    if (hadRule && rows.length) lineAfter.add(rows.length - 1);
    if (!raw) continue;
    if (/^\\multicolumn/.test(raw) && !raw.includes('&')) {
      let k = raw.indexOf('{'); k = readGroup(raw, k)[1]; k = readGroup(raw, raw.indexOf('{', k))[1];
      notes.push(readGroup(raw, raw.indexOf('{', k))[0]); continue;
    }
    rows.push(raw.split(/(?<!\\)&/).map(c => c.trim()));
  }
  const ncol = Math.max(...rows.map(r => r.length));
  const first = Math.round(width * (ncol > 6 ? 0.2 : ncol > 3 ? 0.3 : 0.28));
  const rest = Math.floor((width - first) / (ncol - 1));
  const cols = [first, ...Array(ncol - 1).fill(rest)];
  cols[ncol - 1] = width - first - rest * (ncol - 2);
  const trows = rows.map((r, ri) => new TableRow({ children: r.map((c, ci) => new TableCell({
    width: { size: cols[ci], type: WidthType.DXA },
    margins: { top: 20, bottom: 20, left: 50, right: 50 },
    borders: { left: none, right: none, top: ri === 0 ? border : none, bottom: (lineAfter.has(ri) || ri === rows.length - 1) ? border : none },
    children: [new Paragraph({ alignment: ci === 0 ? AlignmentType.LEFT : AlignmentType.CENTER, spacing: { after: 0 },
      children: inline(c, ri === 0 ? { bold: true } : {}).map(x => tr(x, fsz)) })] })) }));
  const out = [];
  out.push(new Paragraph({ alignment: AlignmentType.CENTER, spacing: { before: 120, after: 0 }, keepNext: true,
    children: [new TextRun({ text: 'TABLE ' + ROMAN[tableNo], font: FONT, size: 16 })] }));
  out.push(new Paragraph({ alignment: AlignmentType.CENTER, spacing: { after: 60 }, keepNext: true,
    children: inline(caption).map(r => new TextRun({ text: r.text, smallCaps: true, font: FONT, size: 16, bold: r.bold, color: r.color })) }));
  out.push(new Table({ width: { size: width, type: WidthType.DXA }, columnWidths: cols, rows: trows, alignment: AlignmentType.CENTER }));
  for (const n of notes) out.push(para(n, { size: 14, align: AlignmentType.LEFT, after: 0 }));
  out.push(new Paragraph({ spacing: { after: 80 }, children: [] }));
  return out;
}

// ---------- page geometry (US Letter, IEEE conference) ----------
const PAGE = { size: { width: 12240, height: 15840 }, margin: { top: 1080, bottom: 1440, left: 900, right: 900 } };
const FULLW = 12240 - 1800, GAP = 360, COLW = Math.floor((FULLW - GAP) / 2);
const footer = { default: new Footer({ children: [new Paragraph({ alignment: AlignmentType.CENTER,
  children: [new TextRun({ children: [PageNumber.CURRENT], font: FONT, size: 16 })] })] }) };

// ---------- body walk ----------
const sections = [];
let cur = [];
let curCols = 2;
const pushSection = (cols, children, first = false) => sections.push({
  properties: { page: PAGE, type: first ? undefined : SectionType.CONTINUOUS, column: { count: cols, space: GAP, equalWidth: true } },
  footers: footer, children });
const flushCols = () => { if (cur.length) pushSection(curCols, cur); cur = []; };

// title block
const title = readGroup(tex, tex.indexOf('\\title{') + 6)[0];
const authorSrc = readGroup(tex, tex.indexOf('\\author{') + 7)[0];
const authorName = readGroup(authorSrc, authorSrc.indexOf('\\IEEEauthorblockN{') + 17)[0];
const authorAff = readGroup(authorSrc, authorSrc.indexOf('\\IEEEauthorblockA{') + 17)[0].split('\\\\');
const head = [];
head.push(new Paragraph({ alignment: AlignmentType.CENTER, spacing: { after: 200 },
  children: inline(title).map(r => tr(r, 48)) }));
head.push(new Paragraph({ alignment: AlignmentType.CENTER, spacing: { after: 20 }, children: inline(authorName).map(r => tr(r, 22)) }));
for (const a of authorAff) head.push(new Paragraph({ alignment: AlignmentType.CENTER, spacing: { after: 0 },
  children: inline(a.trim()).map(r => tr({ ...r, italics: !r.color }, 18)) }));
head.push(new Paragraph({ spacing: { after: 200 }, children: [] }));
pushSection(1, head, true);

// abstract + keywords (two-column body begins)
const abs = tex.slice(tex.indexOf('\\begin{abstract}') + 16, tex.indexOf('\\end{abstract}')).trim();
cur.push(new Paragraph({ alignment: AlignmentType.JUSTIFIED, spacing: { after: 80 },
  children: [new TextRun({ text: 'Abstract—', bold: true, italics: true, font: FONT, size: 18 }),
    ...inline(abs).map(r => tr({ ...r, bold: true }, 18))] }));
const kw = tex.slice(tex.indexOf('\\begin{IEEEkeywords}') + 20, tex.indexOf('\\end{IEEEkeywords}')).trim();
cur.push(new Paragraph({ alignment: AlignmentType.JUSTIFIED, spacing: { after: 160 },
  children: [new TextRun({ text: 'Index Terms—', bold: true, italics: true, font: FONT, size: 18 }),
    ...inline(kw).map(r => tr({ ...r, bold: true }, 18))] }));

let body = tex.slice(tex.indexOf('\\end{IEEEkeywords}') + 18, tex.indexOf('\\end{document}'));
const bibAt = body.indexOf('\\bibliographystyle');
const appAt = body.indexOf('\\appendices');
let secN = 0, subN = 0, inApp = false, appN = -1;
const H1 = (t) => new Paragraph({ alignment: AlignmentType.CENTER, spacing: { before: 160, after: 80 }, keepNext: true,
  children: inline(t).map(r => tr({ ...r }, 20)) });
const H2 = (t) => new Paragraph({ alignment: AlignmentType.LEFT, spacing: { before: 100, after: 60 }, keepNext: true,
  children: inline(t).map(r => tr({ ...r, italics: true }, 20)) });

function walk(src) {
  // split into blocks by environments and commands
  const tokenRe = /\\(section\*?|subsection)\{|\\begin\{(itemize|enumerate|table\*?|align\*)\}|\\bibliographystyle\{[^}]*\}\s*\\bibliography\{[^}]*\}|\\appendices/g;
  let last = 0, m;
  const text = (t) => {
    for (const p of t.split(/\n\s*\n/)) { const s = p.trim(); if (s) cur.push(para(s, { indent: { firstLine: 200 } })); }
  };
  while ((m = tokenRe.exec(src))) {
    text(src.slice(last, m.index));
    if (m[0].startsWith('\\bibliographystyle')) {
      cur.push(H1('References'));
      citeOrder.forEach((k, i) => {
        const runs = [{ text: `[${i + 1}] ` }, { text: REF[k] }];
        if (onlineKeys.has(k)) runs.push({ text: ' Accessed: ' }, { text: '[date]', color: RED, bold: true }, { text: '.' });
        cur.push(new Paragraph({ alignment: AlignmentType.JUSTIFIED, spacing: { after: 40 }, indent: { left: 360, hanging: 360 },
          children: runs.map(r => tr(r, 16)) }));
      });
      last = tokenRe.lastIndex; continue;
    }
    if (m[0] === '\\appendices') { inApp = true; last = tokenRe.lastIndex; continue; }
    if (m[1]) {
      const [t, j] = readGroup(src, m.index + m[0].length - 1);
      let lab = '';
      const tail = src.slice(j, j + 40); const lm = /^\s*\\label\{[^}]*\}/.exec(tail);
      const end = lm ? j + lm[0].length : j;
      if (m[1] === 'section') {
        subN = 0;
        if (inApp) { appN++; cur.push(H1(`Appendix ${LET[appN]}`)); cur.push(H1(t.toUpperCase())); }
        else { secN++; cur.push(H1(`${ROMAN[secN]}. ${t.toUpperCase()}`)); }
      } else if (m[1] === 'section*') cur.push(H1(t.toUpperCase()));
      else { subN++; cur.push(H2(`${LET[subN - 1]}. ${t}`)); }
      last = tokenRe.lastIndex = end; continue;
    }
    const env = m[2];
    const endTag = `\\end{${env}}`;
    const close = src.indexOf(endTag, m.index);
    const inner = src.slice(m.index + m[0].length, close);
    if (env === 'itemize' || env === 'enumerate') {
      const items = inner.split(/\\item\s*/).map(s => s.trim()).filter(Boolean);
      const ref = env === 'itemize' ? 'bul' : 'num' + (++numCount);
      for (const it of items) cur.push(para(it, { numbering: { reference: ref, level: 0 }, after: 30 }));
    } else if (env === 'align*') {
      for (const line of inner.split('\\\\')) { const l = line.trim(); if (l) cur.push(para(mathText(l), { align: AlignmentType.CENTER, after: 20 })); }
    } else if (env.startsWith('table')) {
      if (env === 'table*') { flushCols(); pushSection(1, buildTable(inner, FULLW)); }
      else cur.push(...buildTable(inner, COLW));
    }
    last = tokenRe.lastIndex = close + endTag.length;
  }
  text(src.slice(last));
}
let numCount = 0;
walk(body.replace(/\\maketitle/, ''));
flushCols();

const numbering = { config: [{ reference: 'bul', levels: [{ level: 0, format: LevelFormat.BULLET, text: '•', alignment: AlignmentType.LEFT,
  style: { paragraph: { indent: { left: 280, hanging: 200 } } } }] }] };
for (let i = 1; i <= numCount; i++) numbering.config.push({ reference: 'num' + i, levels: [{ level: 0, format: LevelFormat.DECIMAL, text: '%1)',
  alignment: AlignmentType.LEFT, style: { paragraph: { indent: { left: 320, hanging: 240 } } } }] });

const doc = new Document({ creator: 'Vinit Khera', title: title.replace(/\\[a-z]+/g, ''),
  styles: { default: { document: { run: { font: FONT, size: PT } } } }, numbering, sections });
Packer.toBuffer(doc).then(b => { fs.writeFileSync(path.join(dir, 'main.docx'), b);
  console.log('wrote main.docx; refs', citeOrder.length, 'labels', JSON.stringify(labels)); });
