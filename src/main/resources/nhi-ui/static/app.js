'use strict';
// Local NHI experiment viewer. Plain JS and hand-built SVG; no external requests.

const S = { meta: null, runs: [], run: null, models: [], arm: 'arm2', tab: 'runs', cache: {}, sel: null, polling: false, gopt: {} };
const $ = id => document.getElementById(id);
const esc = s => String(s === undefined || s === null ? '' : s).replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
const ABBR = { LOW: 'LOW', MONITOR_REMEDIATE: 'MON', INVESTIGATE: 'INV', HIGH: 'HIGH', CRITICAL: 'CRIT' };
const DISPLAY_TO_KEY = { 'v3': 'v3', 'guide-based': 'nhimg-based', 'v2': 'v2', 'weighted average': 'weighted-average',
  'privilege only (reference)': 'B1-privilege-only', 'worst case (reference)': 'B3-worst-case' };
const TYPES = ['dimension missing (F2)', 'signal missing (F1)', 'degraded (F4a)', 'wrong value (F4b)', 'assumed-normal to unknown (F3a)'];

async function api(path, opts) {
  const r = await fetch(path, opts);
  const t = await r.text();
  let j;
  try { j = JSON.parse(t); } catch (e) { j = { error: t }; }
  if (!r.ok) throw new Error((j && j.error) || r.statusText);
  return j;
}
function model(k) { return S.meta.models.find(m => m.key === k); }
function colour(k) { const m = model(k); return m ? m.colour : '#777777'; }
function disp(k) { const m = model(k); return m ? m.display : k; }
function shown(k) { return S.models.includes(k); }
function armOk(a) { return a === S.arm || String(a).startsWith('cards'); }
function fail(el, e) { el.innerHTML = '<p class="error">' + esc(e.message || e) + '</p>'; }
function num(v) { const x = parseFloat(v); return isNaN(x) ? null : x; }
function f3(v) { const x = num(v); return x === null ? 'n/a' : (Math.round(x * 1000) / 1000).toString(); }

// ------------------------------------------------------------------ start-up
async function init() {
  S.meta = await api('/api/meta');
  $('labels').innerHTML = S.meta.labels.map(l => '<span>' + esc(l) + '</span>').join('');
  S.models = S.meta.models.map(m => m.key);
  $('modelFilter').innerHTML = S.meta.models.map(m => '<label><input type="checkbox" value="' + esc(m.key) + '" checked> <span class="swatch" style="background:' + m.colour + '"></span>' + esc(m.display) + '</label> ').join('');
  $('modelFilter').addEventListener('change', () => { S.models = [...$('modelFilter').querySelectorAll('input:checked')].map(i => i.value); render(); });
  $('armFilter').innerHTML = S.meta.arms.map(a => '<label title="' + esc(a.label) + '"><input type="radio" name="arm" value="' + a.key + '"' + (a.key === 'arm2' ? ' checked' : '') + '> ' + esc(a.key) + '</label> ').join('');
  $('armFilter').addEventListener('change', () => { S.arm = $('armFilter').querySelector('input:checked').value; S.cache.perts = null; render(); });
  document.querySelectorAll('#tabs button').forEach(b => b.addEventListener('click', () => {
    document.querySelectorAll('#tabs button').forEach(x => x.classList.toggle('active', x === b));
    document.querySelectorAll('.tab').forEach(x => x.classList.toggle('active', x.id === 'tab-' + b.dataset.tab));
    S.tab = b.dataset.tab; render();
  }));
  $('runSelect').addEventListener('change', () => setRun($('runSelect').value));
  setupRunPanel();
  $('pertSelect').addEventListener('change', renderGrid);
  ['byUnit', 'showAppendix'].forEach(id => $(id).addEventListener('change', () => { if (id === 'byUnit') S.cache.summary = null; renderSummary(); }));
  $('testFilter').innerHTML = '<option value="">all</option>' + Object.entries(S.meta.tests).filter(([k]) => !['baseline', 'mse', 'swap'].includes(k)).map(([k, v]) => '<option value="' + k + '">' + esc(v) + '</option>').join('');
  $('testFilter').addEventListener('change', renderSummary);
  $('cmpBtn').addEventListener('click', renderCompare);
  await loadRuns();
  const pref = S.runs.find(r => r.id === '2026-11-13-coverage-completion') || S.runs.find(r => r.coverage) || S.runs[0];
  const hp = new URLSearchParams(location.hash.slice(1));
  const want = hp.get('run');
  setRun(want && S.runs.some(r => r.id === want) ? want : pref ? pref.id : '');
  const tab = hp.get('tab');
  const btn = tab && document.querySelector('#tabs button[data-tab="' + tab.replace(/[^a-z]/g, '') + '"]');
  if (btn) btn.click(); else render();
}

async function loadRuns() {
  S.runs = await api('/api/runs');
  const opts = S.runs.map(r => '<option value="' + esc(r.id) + '">' + esc(r.id) + '</option>').join('');
  $('runSelect').innerHTML = opts;
  $('cmpA').innerHTML = opts;
  $('cmpB').innerHTML = opts;
  if (S.run) $('runSelect').value = S.run.id;
  const pt = S.runs.find(r => r.id === '2026-11-14-pattern-tables-and-graphs');
  if (pt) $('cmpB').value = pt.id;
  const cov = S.runs.find(r => r.id === '2026-11-13-coverage-completion');
  if (cov) $('cmpA').value = cov.id;
  renderRuns();
}

function kinds(r) {
  const k = [];
  if (r.uiRun) k.push('UI run');
  if (r.coverage) k.push('coverage outputs');
  if (r.swap) k.push('swap runs ' + r.swapRuns.join(', '));
  if (r.graphs && !r.coverage) k.push('graph data');
  if (r.patternTables) k.push('pattern tables');
  return k.join('; ');
}

function setRun(id) {
  S.run = S.runs.find(r => r.id === id) || null;
  S.cache = {};
  S.sel = null;
  $('runSelect').value = id;
  if (S.run) {
    $('runBadges').innerHTML = '<span class="badge verif">verification, not validation</span><span class="badge expl">' + esc(S.run.exploratoryLabel) + '</span>' +
      '<span class="badge">' + esc(kinds(S.run)) + '</span><span class="badge">state: ' + esc(S.run.state) + '</span>';
    $('runStatusText').textContent = S.run.statusText || '(no status text in run.json)';
  }
  render();
}

function render() {
  if (!S.meta) return;
  if (S.tab === 'runs') renderRuns();
  if (S.tab === 'scenarios') renderScenarios();
  if (S.tab === 'summary') renderSummary();
  if (S.tab === 'graphs') renderGraphs();
}

// ------------------------------------------------------------------ saved runs
function renderRuns() {
  const rows = S.runs.map(r => '<tr><td><button data-run="' + esc(r.id) + '">view</button></td><td>' + esc(r.id) + '</td><td>' + esc(kinds(r)) +
    '</td><td class="state-' + esc(r.state) + '">' + esc(r.state) + '</td><td>' + esc(r.exploratoryLabel) + '</td></tr>').join('');
  $('runsList').innerHTML = '<table><tr><th></th><th>Folder</th><th>Contains</th><th>State</th><th>Label</th></tr>' + rows + '</table>';
  $('runsList').querySelectorAll('button[data-run]').forEach(b => b.addEventListener('click', () => setRun(b.dataset.run)));
}

// ------------------------------------------------------------------ run panel
function setupRunPanel() {
  const m = S.meta;
  $('testChoices').innerHTML = Object.entries(m.tests).map(([k, v]) => '<label><input type="checkbox" name="test" value="' + k + '"' + (k === 'swap' ? '' : ' checked') + '> ' + esc(v) + '</label><br>').join('');
  $('modelChoices').innerHTML = m.models.map(x => '<label><input type="checkbox" name="model" value="' + x.key + '" checked> <span class="swatch" style="background:' + x.colour + '"></span>' + esc(x.display) + '</label> ').join('');
  $('armChoices').innerHTML = m.arms.map(a => '<label><input type="checkbox" name="arm" value="' + a.key + '" checked> ' + esc(a.label) + '</label><br>').join('');
  $('armNote').textContent = m.armNote;
  $('dataSelect').innerHTML = m.inputs.data.map(p => '<option' + (p === m.defaults.data ? ' selected' : '') + '>' + esc(p) + '</option>').join('');
  $('nhimgSelect').innerHTML = m.inputs.nhimg.map(p => '<option' + (p === m.defaults.nhimg ? ' selected' : '') + '>' + esc(p) + '</option>').join('');
  $('runForm').addEventListener('submit', async ev => {
    ev.preventDefault();
    const pick = n => [...document.querySelectorAll('#runForm input[name="' + n + '"]:checked')].map(i => i.value);
    const body = { tests: pick('test'), models: pick('model'), arms: pick('arm'),
      dataFile: $('dataCustom').value.trim() || $('dataSelect').value, nhimgFile: $('nhimgCustom').value.trim() || $('nhimgSelect').value };
    $('runFormMsg').textContent = 'starting...';
    try {
      const j = await api('/api/runs', { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) });
      $('runFormMsg').textContent = 'queued as ' + j.id + ' (saved under results/' + j.id + '/)';
      await loadRuns();
      poll();
    } catch (e) { $('runFormMsg').innerHTML = '<span class="error">' + esc(e.message) + '</span>'; }
  });
}

async function poll() {
  if (S.polling) return;
  S.polling = true;
  try {
    for (;;) {
      const jobs = await api('/api/jobs');
      renderJobs(jobs);
      if (!jobs.some(j => j.state === 'QUEUED' || j.state === 'RUNNING')) break;
      await new Promise(r => setTimeout(r, 1500));
    }
    await loadRuns();
  } finally { S.polling = false; }
}

function renderJobs(jobs) {
  $('jobs').innerHTML = jobs.map(j => {
    const pct = j.stepsTotal ? Math.round(100 * j.stepsDone / j.stepsTotal) : 0;
    const running = j.state === 'RUNNING';
    const elapsed = j.startedAt ? Math.round(((j.finishedAt ? new Date(j.finishedAt) : new Date()) - new Date(j.startedAt)) / 1000) + ' s' : '';
    const steps = j.steps.map(s => '<li>' + esc(s.name) + ': <span class="state-' + esc(s.state) + '">' + esc(s.state) + '</span>' + (s.seconds !== null && s.seconds !== undefined ? ' (' + s.seconds + ' s)' : '') + '</li>').join('');
    return '<div><b>' + esc(j.id) + '</b> <span class="state-' + esc(j.state) + '">' + esc(j.state) + '</span> ' +
      '<span class="progress' + (running ? ' indeterminate' : '') + '" role="progressbar" aria-valuenow="' + pct + '"><span style="width:' + (running ? 30 : pct) + '%"></span></span> ' +
      j.stepsDone + ' of ' + j.stepsTotal + ' runner steps done; elapsed ' + elapsed +
      (j.state === 'COMPLETED' ? ' <button data-view="' + esc(j.id) + '">view this run</button>' : '') +
      (j.error ? '<p class="error">' + esc(j.error) + '</p>' : '') + '<ul>' + steps + '</ul></div>';
  }).join('');
  $('jobs').querySelectorAll('button[data-view]').forEach(b => b.addEventListener('click', async () => { await loadRuns(); setRun(b.dataset.view); }));
}

// ------------------------------------------------------------------ scenario grid
async function renderScenarios() {
  const r = S.run;
  if (!r) return;
  if (!r.coverage && !r.swap) {
    $('pertSelect').innerHTML = '';
    $('gridWrap').innerHTML = '<p class="note">This run has no per-card outputs (graph data or tables only). Choose a coverage-completion or UI run.</p>';
    return;
  }
  try {
    if (!S.cache.perts) {
      S.cache.perts = r.coverage ? await api('/api/runs/' + encodeURIComponent(r.id) + '/perturbations?arm=' + S.arm) : [];
      const prev = $('pertSelect').value;
      let h = '';
      if (r.coverage) h += '<optgroup label="Baseline"><option value="baseline">Baseline decisions</option></optgroup>';
      if (r.swap) {
        h += '<optgroup label="Unknown-rule swap (appendix-only sensitivity)"><option value="swap|run12">Swap: v3 run 1 vs default; guide-based N-S2 (run 2) vs primary</option>';
        if (r.swapRuns.includes('run3')) h += '<option value="swap|run3">Swap pairing: v3 run 3 vs default; guide-based N-S3 (run 3) vs primary</option>';
        h += '</optgroup>';
      }
      for (const [tk, tl] of Object.entries(S.meta.tests)) {
        const ps = S.cache.perts.filter(p => p.test === tk);
        if (!ps.length) continue;
        h += '<optgroup label="' + esc(tl) + '">' + ps.map(p => '<option value="' + esc(p.key) + '">' + esc(p.family + ' ' + p.unit + (p.direction ? ' ' + p.direction : '') + ' - ' + p.familyLabel + (p.guideBasedOnly ? ' (guide-based only)' : '')) + '</option>').join('') + '</optgroup>';
      }
      const other = S.cache.perts.filter(p => p.test === 'other');
      if (other.length) h += '<optgroup label="Other guide-based families">' + other.map(p => '<option value="' + esc(p.key) + '">' + esc(p.family + ' ' + p.unit + ' ' + p.direction + ' - ' + p.familyLabel) + '</option>').join('') + '</optgroup>';
      $('pertSelect').innerHTML = h;
      if ([...$('pertSelect').options].some(o => o.value === prev)) $('pertSelect').value = prev;
    }
    await renderGrid();
  } catch (e) { fail($('gridWrap'), e); }
}

function cellHtml(c) {
  const b = c.before, a = c.after;
  const rk = x => (x && x.rank > 0 ? '#' + x.rank : '-');
  const lv = x => esc(x.lowLabel + (x.low === x.high ? '' : ' to ' + x.highLabel));
  const gap = x => (x.gap === 'true' ? ' gap' : x.gap === 'NA' ? '' : '');
  if (c.state === 'none') return { cls: 'none', html: '&ndash;' + (b ? '<small>' + esc(ABBR[b.decision] || b.decision) + ' (baseline)</small>' : ''), title: c.reason || '' };
  if (c.state === 'baseline') return { cls: 'same', html: '<b>' + esc(ABBR[b.decision]) + '</b><small>' + lv(b) + gap(b) + ' ' + rk(b) + '</small>', title: 'baseline' };
  const st = String(c.status || '');
  if (st === 'NO' || st.startsWith('NO ')) return { cls: 'status-no', html: 'NO <small>' + esc(ABBR[b.decision]) + ' unchanged</small>', title: st };
  if (st === 'DG') return { cls: 'status-dg', html: 'DG <small>' + esc(ABBR[b.decision]) + ' to ' + esc(ABBR[a.decision]) + '</small>', title: 'degenerate duplicate test; excluded from rates' };
  const sym = c.changed ? (c.direction > 0 ? ' &#9650;' : ' &#9660;') : ' =';
  const cls = c.changed ? (c.direction > 0 ? 'up' : 'down') : 'same';
  const extra = st.startsWith('not applied') ? '<small>not applied (A3)</small>' : '';
  return { cls, html: '<b>' + esc(ABBR[b.decision]) + (c.changed ? ' &rarr; ' + esc(ABBR[a.decision]) : '') + sym + '</b><small>' + lv(a) + gap(a) + ' ' + rk(b) + '&rarr;' + rk(a) + '</small>' + extra,
    title: (c.changed ? (c.direction > 0 ? 'up: ' : 'down: ') : 'unchanged: ') + b.decision + ' to ' + a.decision };
}

async function renderGrid() {
  const r = S.run;
  const key = $('pertSelect').value || 'baseline';
  try {
    const g = await api('/api/runs/' + encodeURIComponent(r.id) + '/grid?arm=' + S.arm + '&key=' + encodeURIComponent(key));
    S.cache.grid = g;
    const p = (S.cache.perts || []).find(x => x.key === key);
    $('pertNote').textContent = g.note + (p && p.guideBasedOnly ? ' This unit exists for the guide-based model only.' : '') +
      (p && p.family.startsWith('F3') ? ' Guide-based F3-N rows are the reverse operation (unknown to low value).' : '');
    const ms = S.meta.models.filter(m => shown(m.key));
    let h = '<table class="grid"><tr><th>Card</th>' + ms.map(m => '<th class="model" style="border-top-color:' + m.colour + '"><span class="swatch" style="background:' + m.colour + '"></span>' + esc(m.display) + (m.key === 'nhimg-based' ? ' (arm-free)' : '') + '</th>').join('') + '</tr>';
    const tally = {};
    ms.forEach(m => { tally[m.key] = { up: 0, down: 0, same: 0, 'status-no': 0, 'status-dg': 0, none: 0 }; });
    g.cards.forEach((card, ci) => {
      h += '<tr><th>' + esc(card.id) + '</th>';
      card.cells.forEach((c, mi) => {
        if (!shown(c.model)) return;
        const x = cellHtml(c);
        tally[c.model][x.cls] = (tally[c.model][x.cls] || 0) + 1;
        h += '<td class="cell ' + x.cls + '" tabindex="0" data-c="' + ci + '" data-m="' + mi + '" title="' + esc(x.title) + '">' + x.html + '</td>';
      });
      h += '</tr>';
    });
    if (key !== 'baseline') h += '<tr><th>counts (n = 30)</th>' + ms.map(m => { const t = tally[m.key]; return '<td class="num">&#9650; ' + t.up + ' &#9660; ' + t.down + ' = ' + t.same + '<br>NO ' + t['status-no'] + ' DG ' + t['status-dg'] + ' not run ' + t.none + '</td>'; }).join('') + '</tr>';
    h += '</table>';
    $('gridWrap').innerHTML = h;
    $('gridWrap').querySelectorAll('td.cell').forEach(td => {
      const show = () => { $('gridWrap').querySelectorAll('.selected').forEach(x => x.classList.remove('selected')); td.classList.add('selected'); detail(g.cards[td.dataset.c], g.cards[td.dataset.c].cells[td.dataset.m]); };
      td.addEventListener('click', show);
      td.addEventListener('keydown', e => { if (e.key === 'Enter' || e.key === ' ') { e.preventDefault(); show(); } });
    });
    $('detail').innerHTML = '';
  } catch (e) { fail($('gridWrap'), e); }
}

function detail(card, c) {
  const side = (n, x) => x ? '<tr><th>' + n + '</th><td>' + esc(x.lowLabel) + ' (' + x.low + ')</td><td>' + esc(x.highLabel) + ' (' + x.high + ')</td><td>' + esc(x.decision) + '</td><td>' + esc(x.gap) + '</td><td>' + (x.rank > 0 ? x.rank : 'not recorded') + '</td></tr>' : '';
  let h = '<h3>' + esc(card.id) + ' / <span class="swatch" style="background:' + colour(c.model) + '"></span>' + esc(disp(c.model)) + '</h3>';
  h += '<table><tr><th></th><th>low level</th><th>high level</th><th>decision</th><th>gap flag</th><th>rank</th></tr>' + side('before', c.before) + side('after', c.after) + '</table>';
  const kv = [['row status', c.status], ['family', c.family], ['cell(s) perturbed', c.cell], ['decision change', c.state === 'row' ? (c.changed ? (c.direction > 0 ? 'up (more urgent)' : 'down (less urgent)') : 'none') : ''],
    ['flag rule', c.flagRule], ['note', c.note], ['reason', c.reason]].filter(x => x[1]);
  h += '<table>' + kv.map(x => '<tr><th>' + esc(x[0]) + '</th><td>' + esc(x[1]) + '</td></tr>').join('') + '</table>';
  $('detail').innerHTML = h;
}

// ------------------------------------------------------------------ tables
function table(t, opts) {
  opts = opts || {};
  const cols = t.header.map((h, i) => i).filter(i => !(opts.hide || []).includes(t.header[i]));
  const rows = t.rows.filter(opts.filter || (() => true));
  if (!rows.length) return '<p class="note">No rows for the current filters.</p>';
  return '<table><tr>' + cols.map(i => '<th>' + esc(t.header[i]) + '</th>').join('') + '</tr>' + rows.map(r => '<tr>' + cols.map(i => {
    const v = r[i];
    const isNum = v !== '' && !isNaN(Number(v));
    let cell = esc(v);
    if (t.header[i] === 'modelDisplay' || t.header[i] === 'measure') cell = esc(v);
    if (t.header[i] === 'modelDisplay') { const k = DISPLAY_TO_KEY[v] || r[0]; cell = '<span class="swatch" style="background:' + colour(k) + '"></span>' + esc(v); }
    return '<td class="' + (isNum ? 'num' : '') + '">' + cell + '</td>';
  }).join('') + '</tr>').join('') + '</table>';
}

async function renderSummary() {
  const r = S.run;
  const w = $('summaryWrap');
  if (!r) return;
  try {
    const parts = [];
    if (r.coverage || r.swap) {
      if (!S.cache.summary) S.cache.summary = await api('/api/runs/' + encodeURIComponent(r.id) + '/summary?byUnit=' + $('byUnit').checked);
      const s = S.cache.summary;
      const appendix = $('showAppendix').checked, test = $('testFilter').value;
      if (s.perturbation) {
        const t = s.perturbation;
        const ci = t.header.indexOf('model'), ai = t.header.indexOf('arm'), ti = t.header.indexOf('test');
        parts.push('<h3>Perturbation change rates per model and family (tested rows only)</h3><p class="note">' + t.notes.map(esc).join('<br>') + '<br>Source: ' + esc(t.source) + '</p>' +
          table(t, { hide: ['model'], filter: row => (shown(row[ci]) || (appendix && row[ci].startsWith('v2-'))) && armOk(row[ai]) && (!test || row[ti] === test) }));
      }
      if (s.swap) {
        s.swap.forEach(t => {
          const ci = t.header.indexOf('model'), ai = t.header.indexOf('arm');
          parts.push('<h3>Unknown-rule swap: card-level changes (' + esc(t.rows.length ? t.rows[0][3] : '') + ')</h3><p class="note">' + t.notes.map(esc).join('<br>') + '</p>' +
            table(t, { hide: ['model'], filter: row => shown(row[ci]) && armOk(row[ai]) }));
        });
      }
      if (s.mse) {
        parts.push('<h3>Minimum sufficient evidence</h3><p class="warn">' + esc(s.mse.label) + '</p><p class="note">' + s.mse.notes.map(esc).join('<br>') + '<br>Source: ' + esc(s.mse.source) + '</p>');
        s.mse.blocks.filter(b => b.arm === S.arm).forEach(b => {
          const keep = b.header.map((h, i) => i === 0 || S.meta.models.some(m => shown(m.key) && (h === m.display || h.startsWith(m.display + ' ('))));
          const t2 = { header: b.header.filter((h, i) => keep[i]), rows: b.rows.map(row => row.filter((v, i) => keep[i])) };
          parts.push('<h4>' + esc(b.name) + '</h4>' + table(t2));
        });
      }
    }
    if (r.patternTables) {
      if (!S.cache.pt) S.cache.pt = await api('/api/runs/' + encodeURIComponent(r.id) + '/pattern-tables');
      parts.push('<h3>Pattern-class tables (saved files of this run; exploratory)</h3>');
      S.cache.pt.forEach(t => parts.push('<h4>' + esc(t.name) + '</h4>' + table(t)));
    }
    w.innerHTML = parts.join('') || '<p class="note">No tables in this run.</p>';
  } catch (e) { fail(w, e); }
}

// ------------------------------------------------------------------ SVG charts
function pid(k) { return 'h-' + String(k).replace(/[^A-Za-z0-9]/g, '_'); }
function defs() {
  return '<defs>' + S.meta.models.map(m => '<pattern id="' + pid(m.key) + '" patternUnits="userSpaceOnUse" width="6" height="6" patternTransform="rotate(45)"><rect width="6" height="6" fill="#ffffff"/><rect width="3" height="6" fill="' + m.colour + '"/></pattern>').join('') + '</defs>';
}
// groups: [{label, items: [{key, label, segs: [{v, style}], text}]}]; values on [0, max].
function hbars(groups, max, opts) {
  opts = opts || {};
  const L = opts.labelWidth || 220, W = opts.barWidth || 420, T = 420, rowH = 17, gapH = 20;
  let y = 18, body = '';
  const ticks = [0, 0.25, 0.5, 0.75, 1].map(f => f * max);
  groups.forEach(g => {
    body += '<text x="0" y="' + (y + 12) + '" font-weight="600" font-size="12">' + esc(g.label) + '</text>';
    y += gapH;
    g.items.forEach(it => {
      const c = colour(it.key);
      body += '<rect x="2" y="' + (y + 2) + '" width="10" height="10" fill="' + c + '" stroke="#333"/>';
      body += '<text x="16" y="' + (y + 11) + '" font-size="11">' + esc(it.label) + '</text>';
      let x = L;
      it.segs.forEach(s => {
        const w = Math.max(0, (s.v || 0) / max * W);
        const fill = s.fill || (s.style === 'hatch' ? 'url(#' + pid(it.key) + ')' : s.style === 'outline' ? '#ffffff' : c);
        if (w > 0) body += '<rect x="' + x.toFixed(1) + '" y="' + y + '" width="' + w.toFixed(1) + '" height="' + (rowH - 4) + '" fill="' + fill + '" stroke="' + (s.stroke || '#333') + '" stroke-width="0.6"><title>' + esc(s.title || '') + '</title></rect>';
        if (s.inner && w > 16) body += '<text x="' + (x + w / 2).toFixed(1) + '" y="' + (y + 10) + '" font-size="10" text-anchor="middle" fill="' + (s.innerColour || '#000') + '">' + esc(s.inner) + '</text>';
        x += w;
      });
      body += '<text x="' + (L + W + 6) + '" y="' + (y + 11) + '" font-size="11">' + esc(it.text) + '</text>';
      y += rowH;
    });
  });
  let axis = '';
  ticks.forEach(t => { const x = L + t / max * W; axis += '<line x1="' + x + '" y1="14" x2="' + x + '" y2="' + y + '" stroke="#ddd"/><text x="' + x + '" y="10" font-size="10" text-anchor="middle">' + esc(opts.tickFmt ? opts.tickFmt(t) : (Math.round(t * 100) / 100)) + '</text>'; });
  return '<svg xmlns="http://www.w3.org/2000/svg" width="' + (L + W + T) + '" height="' + (y + 8) + '" role="img">' + defs() + axis + body + '</svg>';
}
function niceMax(v) { if (!(v > 0)) return 1; const s = [0.1, 0.2, 0.25, 0.5, 1, 2, 2.5, 5, 10, 20, 25, 50, 100]; return s.find(x => x >= v) || v; }
function rowsOf(t) { return t.rows.map(r => Object.fromEntries(t.header.map((h, i) => [h, r[i]]))); }
function legendDir() { return '<p class="note"><span class="swatch" style="background:#555"></span>solid = &#9650; up to a higher (more urgent) decision; <span class="swatch" style="background:repeating-linear-gradient(45deg,#555 0 3px,#fff 3px 6px)"></span>hatched = &#9660; down to a lower decision. Colour marks the model; every bar is labelled with its counts and n.</p>'; }
function sel(id, values, cur) { return '<select data-g="' + id + '">' + values.map(v => '<option' + (v === cur ? ' selected' : '') + '>' + esc(v) + '</option>').join('') + '</select>'; }

async function renderGraphs() {
  const r = S.run;
  const w = $('graphsWrap');
  if (!r) return;
  if (!r.graphs) { $('graphSource').textContent = ''; w.innerHTML = '<p class="note">This run has no graph data (swap-only run).</p>'; return; }
  try {
    if (!S.cache.graphs) S.cache.graphs = await api('/api/runs/' + encodeURIComponent(r.id) + '/graphs');
    const G = S.cache.graphs;
    $('graphSource').innerHTML = '<span class="badge expl">' + esc(G.label) + '</span> Source: ' + esc(G.source) + '.';
    const o = S.gopt;
    const keyOf = d => DISPLAY_TO_KEY[d] || d;
    const out = [];
    // (a)
    if (G.graphs['graph_a_change_rate_by_perturbation.csv']) {
      const rows = rowsOf(G.graphs['graph_a_change_rate_by_perturbation.csv']).filter(x => armOk(x.arm) && shown(keyOf(x.model)));
      const scopes = [...new Set(rows.map(x => x.scope))];
      o.aScope = scopes.includes(o.aScope) ? o.aScope : scopes[0];
      const groups = TYPES.map(t => ({ label: t, items: rows.filter(x => x.perturbation === t && x.scope === o.aScope).map(x => ({
        key: keyOf(x.model), label: x.model, segs: [{ v: num(x.rate_up), style: 'solid', title: 'up ' + x.up_to_higher_decision }, { v: num(x.rate_down), style: 'hatch', title: 'down ' + x.down_to_lower_decision }],
        text: Number(x.n_tested) ? f3(x.rate) + ' (' + x.changed + '/' + x.n_tested + ')  ▲' + x.up_to_higher_decision + ' ▼' + x.down_to_lower_decision + (x.note ? '  ' + x.note : '') : 'n = 0 (no tested rows)' })) }));
      const mx = niceMax(Math.max(...rows.filter(x => x.scope === o.aScope).map(x => num(x.rate) || 0)));
      out.push('<div class="graph"><h3>a. Decision-change rate by perturbation type (tested rows only)</h3>Scope ' + sel('aScope', scopes, o.aScope) + legendDir() + hbars(groups, mx) + '</div>');
    }
    // (b)
    if (G.graphs['graph_b_decision_distribution.csv']) {
      const rows = rowsOf(G.graphs['graph_b_decision_distribution.csv']).filter(x => armOk(x.arm) && shown(keyOf(x.model)));
      const ramp = ['#f2f2f2', '#c6c6c6', '#969696', '#5a5a5a', '#1f1f1f'], ink = ['#000', '#000', '#000', '#fff', '#fff'];
      const ks = ['LOW', 'MONITOR_REMEDIATE', 'INVESTIGATE', 'HIGH', 'CRITICAL'];
      const items = rows.map(x => ({ key: keyOf(x.model), label: x.model + (x.arm.startsWith('cards') ? ' (arm-free)' : ''),
        segs: ks.map((k, i) => ({ v: Number(x[k]), fill: ramp[i], inner: Number(x[k]) ? ABBR[k] + ' ' + x[k] : '', innerColour: ink[i], title: k + ' ' + x[k] })),
        text: 'n = ' + x.cards + '; High or Critical ' + x.high_or_critical + '; evidence gaps ' + x.evidence_gaps }));
      out.push('<div class="graph"><h3>b. Decision distribution (cards per decision)</h3><p class="note">Segments from LOW (lightest) to CRITICAL (darkest), each labelled; the square marks the model.</p>' + hbars([{ label: 'baseline, ' + S.arm, items }], 30, { tickFmt: t => Math.round(t) }) + '</div>');
    }
    // (c)
    if (G.graphs['graph_c_rank_movement_by_perturbation.csv']) {
      const rows = rowsOf(G.graphs['graph_c_rank_movement_by_perturbation.csv']).filter(x => armOk(x.arm) && shown(keyOf(x.model)));
      const groups = TYPES.map(t => ({ label: t, items: rows.filter(x => x.perturbation === t).map(x => ({ key: keyOf(x.model), label: x.model,
        segs: [{ v: num(x.mean_rank_displacement), style: 'solid' }], text: f3(x.mean_rank_displacement) + ' places (n = ' + x.n_tested + '; any move ' + f3(x.share_any_rank_move) + '; top-10 changed ' + f3(x.share_top10_membership_changed) + ')' })) }));
      const mx = niceMax(Math.max(...rows.map(x => num(x.mean_rank_displacement) || 0)));
      out.push('<div class="graph"><h3>c. Rank movement: mean queue displacement by perturbation type</h3><p class="warn">Rank keys and ties differ by model: sizes are not comparable across models.</p>' + hbars(groups, mx) + '</div>');
    }
    // (d)
    const dc = G.graphs['graph_d_eligible_counts.csv'], du = G.graphs['graph_d_minimum_evidence_by_unit.csv'];
    if (dc && du) {
      const crow = rowsOf(dc).filter(x => armOk(x.arm) && shown(keyOf(x.model)));
      const targets = [...new Set(crow.map(x => x.target))], rules = [...new Set(crow.map(x => x.rule))];
      o.dT = targets.includes(o.dT) ? o.dT : targets[0];
      o.dR = rules.includes(o.dR) ? o.dR : rules[0];
      const c2 = crow.filter(x => x.target === o.dT && x.rule === o.dR);
      const items = c2.map(x => ({ key: keyOf(x.model), label: x.model, segs: [{ v: Number(x.eligible_no_gap), style: 'solid' }],
        text: 'eligible ' + x.eligible_no_gap + ' of ' + x.cards + '; trivial ' + x.trivial + '; not achievable ' + x.not_achievable + '; solved ' + x.solved_nontrivial + '; median size ' + (x.min_size_median || 'n/a') }));
      const urow = rowsOf(du).filter(x => armOk(x.arm) && shown(keyOf(x.model)) && x.target === o.dT && x.rule === o.dR);
      const models = [...new Set(urow.map(x => x.model))];
      const groups = models.map(m => ({ label: m, items: urow.filter(x => x.model === m).flatMap(x => [
        { key: keyOf(m), label: x.unit + ' essential', segs: [{ v: num(x.essential_rate), style: 'solid' }], text: 'essential ' + x.essential + '/' + x.N_unit_evidenced + ' = ' + (x.essential_rate === '' ? 'n/a' : f3(x.essential_rate)) + (x.ci_low ? ' [' + f3(x.ci_low) + ', ' + f3(x.ci_high) + ']' : '') + (x.note ? ' ' + x.note : '') },
        { key: keyOf(m), label: x.unit + ' evidenced share', segs: [{ v: num(x.evidenced_share), style: 'hatch' }], text: 'evidenced on ' + x.N_unit_evidenced + ' of ' + x.solved_nontrivial + ' solved cards = ' + f3(x.evidenced_share) }]) }));
      out.push('<div class="graph"><h3>d. Minimum sufficient evidence: eligible counts and evidenced share beside essential rate</h3>Target ' + sel('dT', targets, o.dT) + ' Rule ' + sel('dR', rules, o.dR) +
        '<p class="warn">Not comparable across models: each model has its own eligible cards and units.</p>' + hbars([{ label: 'eligible (no-gap) cards, ' + S.arm, items }], 30, { tickFmt: t => Math.round(t) }) +
        '<p class="note">Solid = essential rate (essential / N_u); hatched = evidenced share (N_u / solved). N &lt; 8: counts only, no interval.</p>' + hbars(groups, 1) + '</div>');
    }
    // (e)
    if (G.graphs['graph_e_dimension_removal_by_direction.csv']) {
      const rows = rowsOf(G.graphs['graph_e_dimension_removal_by_direction.csv']).filter(x => armOk(x.arm) && shown(keyOf(x.model)));
      const sets = [...new Set(rows.map(x => x.card_set))];
      o.eSet = sets.includes(o.eSet) ? o.eSet : sets[sets.length - 1];
      const dims = ['D1', 'D2', 'D3', 'D4', 'D5', 'D6'];
      const groups = dims.map(d => ({ label: 'remove ' + d, items: rows.filter(x => x.dimension_removed === d && x.card_set === o.eSet).map(x => ({ key: keyOf(x.model), label: x.model,
        segs: [{ v: Number(x.n_tested) ? Number(x.up_to_higher_decision) / Number(x.n_tested) : 0, style: 'solid' }, { v: Number(x.n_tested) ? Number(x.down_to_lower_decision) / Number(x.n_tested) : 0, style: 'hatch' }],
        text: Number(x.n_tested) ? f3(x.rate) + ' (' + x.changed + '/' + x.n_tested + ')  ▲' + x.up_to_higher_decision + ' ▼' + x.down_to_lower_decision + '; set ' + x.cards_in_set + ' cards' : 'n = 0 (set ' + x.cards_in_set + ' cards)' })) }));
      const mx = niceMax(Math.max(...rows.filter(x => x.card_set === o.eSet).map(x => num(x.rate) || 0)));
      out.push('<div class="graph"><h3>e. Dimension removal by direction (F2, tested rows)</h3>Card set ' + sel('eSet', sets, o.eSet) + legendDir() + hbars(groups, mx) + '</div>');
    }
    w.innerHTML = out.join('') || '<p class="note">No graph data.</p>';
    w.querySelectorAll('select[data-g]').forEach(s => s.addEventListener('change', () => { S.gopt[s.dataset.g] = s.value; renderGraphs(); }));
  } catch (e) { fail(w, e); }
}

// ------------------------------------------------------------------ compare
async function renderCompare() {
  const w = $('compareWrap');
  const a = $('cmpA').value, b = $('cmpB').value;
  w.innerHTML = '<p class="note">comparing...</p>';
  try {
    const c = await api('/api/compare?a=' + encodeURIComponent(a) + '&b=' + encodeURIComponent(b));
    w.innerHTML = '<p class="note">' + esc(c.note) + '</p>' + c.tables.map(t => {
      const head = '<b>' + esc(t.table) + '</b> <span class="diff-' + esc(t.status) + '">' + esc(t.status) + '</span>';
      if (t.identicalRows === undefined) return '<div>' + head + '</div>';
      let h = '<details><summary>' + head + ' &mdash; identical rows ' + t.identicalRows + ', changed ' + t.changedRows + ', only in A ' + t.onlyInA + ', only in B ' + t.onlyInB + ' (key: ' + esc(t.keyColumns.join(', ')) + ')</summary>';
      if (t.changed.length) h += '<table><tr><th>key</th><th>column</th><th>A</th><th>B</th></tr>' + t.changed.map(x => x.columns.map((col, i) => '<tr><td>' + esc(x.key.join(' | ')) + '</td><td>' + esc(col) + '</td><td>' + esc(x.a[i]) + '</td><td>' + esc(x.b[i]) + '</td></tr>').join('')).join('') + '</table>';
      const keysOf = rows => rows.map(r => esc(t.keyColumns.map(k => r[t.header.indexOf(k)]).join(' | '))).join('<br>');
      if (t.onlyARows.length) h += '<p><b>only in A</b><br>' + keysOf(t.onlyARows) + '</p>';
      if (t.onlyBRows.length) h += '<p><b>only in B</b><br>' + keysOf(t.onlyBRows) + '</p>';
      if (t.changedRows > t.listedLimit) h += '<p class="note">first ' + t.listedLimit + ' changed rows listed</p>';
      return '<div>' + h + '</details></div>';
    }).join('');
  } catch (e) { fail(w, e); }
}

init().catch(e => { document.body.insertAdjacentHTML('afterbegin', '<p class="error">' + esc(e.message) + '</p>'); });
