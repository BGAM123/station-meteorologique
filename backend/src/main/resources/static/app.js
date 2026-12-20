'use strict';
/* ---------- helpers ---------- */
const $ = s => document.querySelector(s), $$ = s => [...document.querySelectorAll(s)];
const esc = s => String(s ?? '').replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
const num = (v, d = 1) => typeof v === 'number' ? v.toFixed(d) : '–';
const ago = t => { if (!t) return 'never'; const s = Math.max(0, Math.round((Date.now() - new Date(t)) / 1000));
  return s < 60 ? s + ' s ago' : s < 3600 ? Math.round(s / 60) + ' min ago' : Math.round(s / 3600) + ' h ago'; };
const clock = t => new Date(t).toLocaleTimeString([], {hour: '2-digit', minute: '2-digit', second: '2-digit'});
const COLORS = {ONLINE: '#2e7d4f', OFFLINE: '#b86e00', FAULTY: '#b3261e', INACTIVE: '#7a8894'};
const PAL = ['#1f6f8b', '#d9822b', '#4c9a5f', '#8e5ea2', '#c0504d', '#3b7dd8', '#7f8c2f', '#a0646b'];

async function api(path, opt = {}) {
  const r = await fetch('/api' + path, {headers: {'Content-Type': 'application/json'}, ...opt});
  if (!r.ok) { let m = r.statusText; try { m = (await r.json()).detail || m; } catch {} throw new Error(m); }
  return r.status === 204 ? null : r.json();
}
let toastTimer;
function toast(msg, err) {
  document.querySelector('.toast')?.remove();
  const t = Object.assign(document.createElement('div'), {className: 'toast' + (err ? ' err' : ''), textContent: msg});
  document.body.append(t); clearTimeout(toastTimer); toastTimer = setTimeout(() => t.remove(), 4000);
}
const run = fn => async (...a) => { try { await fn(...a); } catch (e) { toast(e.message, true); } };

/* ---------- state ---------- */
const S = {params: [], sensors: [], latest: {}, health: {}, terms: 0, param: null, series: {}, feed: []};

/* ---------- theme + charts ---------- */
function styleCharts() {
  const cs = getComputedStyle(document.body);
  Chart.defaults.color = cs.getPropertyValue('--muted'); Chart.defaults.borderColor = cs.getPropertyValue('--line');
  Chart.defaults.font.family = cs.fontFamily;
  [live, hist].forEach(c => c.update());
}
function mkChart(el) {
  return new Chart(el, {type: 'line', data: {datasets: []}, options: {
    animation: false, responsive: true, maintainAspectRatio: false, parsing: false,
    interaction: {mode: 'nearest', intersect: false},
    scales: {x: {type: 'linear', ticks: {maxTicksLimit: 7, callback: v => new Date(v).toLocaleTimeString([], {hour: '2-digit', minute: '2-digit'})}}, y: {grace: '8%'}},
    plugins: {legend: {position: 'bottom', labels: {boxWidth: 10}}, tooltip: {callbacks: {title: i => new Date(i[0].parsed.x).toLocaleString()}}},
    elements: {point: {radius: 0, hitRadius: 8}, line: {tension: .25, borderWidth: 2}}}});
}
function setData(ch, groups) {
  ch.data.datasets = Object.entries(groups).map(([n, d], i) => ({label: n, data: d, borderColor: PAL[i % PAL.length]}));
  ch.update();
}
const live = mkChart($('#liveChart')), hist = mkChart($('#histChart'));
const stored = localStorage.getItem('theme'); if (stored) document.documentElement.dataset.theme = stored;
$('#theme').onclick = () => {
  const dark = getComputedStyle(document.body).getPropertyValue('--bg').trim() === '#0e1920';
  const next = dark ? 'light' : 'dark'; document.documentElement.dataset.theme = next;
  localStorage.setItem('theme', next); styleCharts();
};

/* ---------- map ---------- */
const map = L.map('map', {scrollWheelZoom: false}).setView([3.8667, 11.5167], 12);
L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {attribution: '&copy; OpenStreetMap contributors', maxZoom: 18}).addTo(map);
const markers = new Map(); let fitted = false;
function renderMap() {
  S.sensors.forEach(s => {
    const m = S.latest[s.id], tip = `<b>${esc(s.name)}</b><br>${esc(s.parameter)}: ${m ? num(m.value, 2) + ' ' + esc(m.unit) : 'no data'}<br>${s.health.toLowerCase()}`;
    let mk = markers.get(s.id);
    if (!mk) { mk = L.circleMarker([s.latitude, s.longitude], {radius: 9, weight: 2, fillOpacity: .75}).addTo(map); markers.set(s.id, mk); }
    mk.setStyle({color: COLORS[s.health] || '#333', fillColor: COLORS[s.health] || '#333'}).bindPopup(tip);
  });
  if (!fitted && S.sensors.length) { map.fitBounds(S.sensors.map(s => [s.latitude, s.longitude]), {padding: [40, 40], maxZoom: 14}); fitted = true; }
}

/* ---------- renderers ---------- */
function kpi(l, v, sub) { return `<div class="kpi"><div class="l">${esc(l)}</div><div class="v">${esc(v)}</div><small>${esc(sub || '')}</small></div>`; }
function renderKpis() {
  const h = S.health, total = S.sensors.length, bad = (h.OFFLINE || 0) + (h.FAULTY || 0);
  const cards = [kpi('Sensors online', `${h.ONLINE || 0} / ${total}`, bad ? bad + ' need attention' : 'All reporting'), kpi('Terminals listening', S.terms, 'Registered and active')];
  S.params.forEach(p => {
    const v = Object.values(S.latest).filter(m => m.parameter === p.code).map(m => m.value);
    cards.push(kpi(p.label, v.length ? num(v.reduce((a, b) => a + b, 0) / v.length, 1) + ' ' + p.unit : '–', v.length ? `Average of ${v.length} sensor${v.length > 1 ? 's' : ''}` : 'No readings yet'));
  });
  $('#kpis').innerHTML = cards.join('');
  $('#sum').textContent = Object.entries(h).map(([k, v]) => `${v} ${k.toLowerCase()}`).join(', ');
}
function renderFeed() {
  $('#feed').innerHTML = S.feed.length ? S.feed.map(m => `<li><span>${esc(m.sensorName)}<br><small>${clock(m.measuredAt)}</small></span><span class="num">${num(m.value, 2)} ${esc(m.unit)}</span></li>`).join('')
    : '<li class="empty">Waiting for the next reading…</li>';
}
function table(cols, rows, empty) {
  if (!rows.length) return `<div class="empty">${empty}</div>`;
  return `<table><thead><tr>${cols.map(c => `<th>${c}</th>`).join('')}</tr></thead><tbody>${rows.join('')}</tbody></table>`;
}
function renderSensors() {
  if (document.activeElement?.closest('#sensorTbl select')) return;
  $('#sensorTbl').innerHTML = table(['Sensor', 'Parameter', 'Position', 'Latest', 'Last seen', 'State', 'Status'], S.sensors.map(s => {
    const m = S.latest[s.id];
    return `<tr><td>${esc(s.name)}<br><small>${s.mode === 'PUSH' ? 'Real device' : 'Simulated'}</small></td><td>${esc(s.parameter)}</td>
      <td><code>${s.latitude.toFixed(4)}, ${s.longitude.toFixed(4)}</code></td><td class="num">${m ? num(m.value, 2) + ' ' + esc(s.unit) : '–'}</td>
      <td>${ago(s.lastSeenAt)}</td><td><span class="pill ${s.health}">${s.health.toLowerCase()}</span></td>
      <td><select data-id="${s.id}" aria-label="Status of ${esc(s.name)}">${['ACTIVE', 'INACTIVE', 'FAULTY'].map(x => `<option ${x === s.status ? 'selected' : ''}>${x}</option>`).join('')}</select></td></tr>`;
  }), 'No sensors yet. Add one below.');
}
function fillSelects() {
  $$('.pSel').forEach(sel => { const v = sel.value; sel.innerHTML = (sel.classList.contains('all') ? '<option value="">All parameters</option>' : '') + S.params.map(p => `<option value="${p.code}">${esc(p.label)} (${esc(p.unit)})</option>`).join(''); sel.value = v || sel.value; });
  const s = $('#sSel'), v = s.value; s.innerHTML = '<option value="">All sensors</option>' + S.sensors.map(x => `<option value="${x.id}">${esc(x.name)}</option>`).join(''); s.value = v;
}

/* ---------- data loading ---------- */
const refresh = run(async () => {
  const d = await api('/admin/dashboard');
  S.sensors = d.sensors; S.health = d.sensorsByHealth; S.terms = d.activeTerminals; S.latest = {};
  d.latest.forEach(m => S.latest[m.sensorId] = m);
  renderKpis(); renderMap(); renderSensors(); fillSelects();
});
const loadParam = run(async code => {
  S.param = code; S.series = {};
  $$('#ptabs button').forEach(b => b.classList.toggle('on', b.dataset.c === code));
  (await api(`/measurements?parameter=${code}&limit=300`)).reverse().forEach(m => (S.series[m.sensorName] ??= []).push({x: +new Date(m.measuredAt), y: m.value}));
  setData(live, S.series);
});
function onMeasurement(m) {
  S.latest[m.sensorId] = m; S.feed = [m, ...S.feed].slice(0, 12);
  const s = S.sensors.find(x => x.id === m.sensorId); if (s) { s.lastSeenAt = m.measuredAt; s.health = s.status === 'ACTIVE' ? 'ONLINE' : s.health; }
  renderKpis(); renderFeed(); renderMap();
  if (m.parameter === S.param) { const a = (S.series[m.sensorName] ??= []); a.push({x: +new Date(m.measuredAt), y: m.value}); if (a.length > 300) a.shift(); setData(live, S.series); }
}

/* ---------- live connection (the dashboard is itself a registered terminal) ---------- */
const setLive = (cls, txt) => { const p = $('#live'); p.className = 'pill ' + cls; p.textContent = txt; };
async function connectLive() {
  try {
    let id = +localStorage.getItem('termId');
    const known = (await api('/terminals')).find(t => t.id === id && t.active && t.type === 'SSE');
    if (!known) { id = (await api('/terminals/register', {method: 'POST', body: JSON.stringify({name: 'Dashboard', type: 'SSE'})})).id; localStorage.setItem('termId', id); }
    const es = new EventSource(`/api/terminals/${id}/stream`);
    es.onopen = () => setLive('live', 'Live');
    es.onerror = () => setLive('wait', 'Reconnecting');
    es.addEventListener('measurement', e => onMeasurement(JSON.parse(e.data)));
  } catch (e) { setLive('down', 'Station unreachable'); }
}

/* ---------- sensors ---------- */
$('#sensorTbl').addEventListener('change', run(async e => {
  if (!e.target.dataset.id) return;
  await api(`/sensors/${e.target.dataset.id}/status`, {method: 'PATCH', body: JSON.stringify({status: e.target.value})});
  toast('Sensor status updated'); await refresh();
}));
$('#fSensor').onsubmit = run(async e => {
  e.preventDefault(); const f = Object.fromEntries(new FormData(e.target));
  await api('/sensors', {method: 'POST', body: JSON.stringify({...f, latitude: +f.latitude, longitude: +f.longitude})});
  toast('Sensor added'); await refresh();
});

/* ---------- history + export ---------- */
function histQuery() {
  const f = $('#fData').elements, q = new URLSearchParams();
  if (f.param.value) q.set('parameter', f.param.value); if (f.sensor.value) q.set('sensorId', f.sensor.value);
  if (f.from.value) q.set('from', new Date(f.from.value).toISOString()); if (f.to.value) q.set('to', new Date(f.to.value).toISOString());
  q.set('limit', f.limit.value || 1000); return q;
}
$('#fData').onsubmit = run(async e => {
  e.preventDefault();
  const rows = await api('/measurements?' + histQuery()), g = {};
  [...rows].reverse().forEach(m => (g[`${m.sensorName} (${m.unit})`] ??= []).push({x: +new Date(m.measuredAt), y: m.value}));
  setData(hist, g); $('#histCount').textContent = `${rows.length} reading${rows.length === 1 ? '' : 's'}${rows.length > 200 ? ', first 200 shown' : ''}`;
  $('#histTbl').innerHTML = table(['Time', 'Sensor', 'Parameter', 'Value'], rows.slice(0, 200).map(m =>
    `<tr><td>${new Date(m.measuredAt).toLocaleString()}</td><td>${esc(m.sensorName)}</td><td>${esc(m.parameter)}</td><td class="num">${num(m.value, 2)} ${esc(m.unit)}</td></tr>`), 'No readings match these filters. Widen the period or pick another sensor.');
});
$$('[data-fmt]').forEach(b => b.onclick = () => { const q = histQuery(); q.set('format', b.dataset.fmt); location.href = '/api/export?' + q; });

/* ---------- terminals ---------- */
const loadTerminals = run(async () => {
  const t = await api('/terminals');
  $('#termTbl').innerHTML = table(['Name', 'Delivery', 'Target', 'Parameter', 'Registered', 'State', ''], t.map(x =>
    `<tr><td>${esc(x.name)}</td><td>${x.type === 'SSE' ? 'Live stream' : 'Webhook'}</td><td><code>${esc(x.callbackUrl || `/api/terminals/${x.id}/stream`)}</code></td>
     <td>${esc(x.parameterCode || 'All')}</td><td>${ago(x.registeredAt)}</td><td><span class="pill ${x.active ? 'ONLINE' : ''}">${x.active ? 'active' : 'removed'}</span></td>
     <td>${x.active ? `<button class="btn danger sm" data-del="${x.id}">Remove</button>` : ''}</td></tr>`), 'No terminals registered yet.');
});
$('#termTbl').addEventListener('click', run(async e => {
  const id = e.target.dataset.del; if (!id) return;
  await api('/terminals/' + id, {method: 'DELETE'}); toast('Terminal removed'); await loadTerminals(); await refresh();
}));
$('#fTerm').onsubmit = run(async e => {
  e.preventDefault(); const f = Object.fromEntries(new FormData(e.target));
  await api('/terminals/register', {method: 'POST', body: JSON.stringify(f)}); toast('Terminal registered'); e.target.reset(); await loadTerminals(); await refresh();
});

/* ---------- integrations ---------- */
function renderIntegrations() {
  const o = location.origin; $('#base').textContent = o + '/api';
  const eps = [['GET', '/sensors', 'List sensors with position and health'], ['GET', '/sensors/nearby?lat=&lon=&radius=', 'Sensors within a radius (metres)'],
    ['GET', '/measurements/latest', 'Latest reading of every sensor'], ['GET', '/measurements?parameter=&from=&to=', 'Reading history (ISO-8601 dates)'],
    ['POST', '/measurements', 'Push a reading from a real device'], ['POST', '/terminals/register', 'Subscribe a webhook or live stream'],
    ['GET', '/export?format=csv|xls|json', 'Download data in the format you choose'], ['POST', '/parameters', 'Add a new measurable parameter']];
  $('#eps').innerHTML = eps.map(([m, p, d]) => `<tr><td><span class="pill">${m}</span></td><td><code>/api${p}</code></td><td>${d}</td></tr>`).join('');
  const snips = [
    ['Read the latest values (curl)', `curl ${o}/api/measurements/latest`],
    ['Read data from a web page (jQuery / AJAX)', `$.getJSON("${o}/api/measurements/latest", function (rows) {\n  rows.forEach(function (m) {\n    console.log(m.sensorName, m.value, m.unit);\n  });\n});`],
    ['Get notified: register a webhook', `curl -X POST ${o}/api/terminals/register \\\n  -H "Content-Type: application/json" \\\n  -d '{"name":"My app","type":"WEBHOOK","callbackUrl":"https://my-app.example/hook","parameterCode":"TEMPERATURE"}'`],
    ['What your webhook receives (POST, JSON)', `{\n  "id": 1204, "sensorId": 1, "sensorName": "Thermometer Campus",\n  "parameter": "TEMPERATURE", "unit": "°C", "value": 27.4,\n  "measuredAt": "2026-12-16T10:15:30Z", "latitude": 3.8667, "longitude": 11.5167\n}`],
    ['Get notified in a browser (live stream)', `// 1. register once: {"name":"Display","type":"SSE"} -> returns an id\nconst es = new EventSource("${o}/api/terminals/<id>/stream");\nes.addEventListener("measurement", e => console.log(JSON.parse(e.data)));`]];
  $('#snips').innerHTML = snips.map(([t, c], i) => `<div class="card"><div class="code-h"><h2>${t}</h2><button class="btn ghost sm" data-copy="${i}">Copy</button></div><pre>${esc(c)}</pre></div>`).join('');
  $('#snips').onclick = e => { const i = e.target.dataset.copy; if (i == null) return; navigator.clipboard?.writeText(snips[i][1]).then(() => toast('Copied to clipboard')); };
}

/* ---------- routing + start ---------- */
const TITLES = {overview: 'Overview', sensors: 'Sensors', data: 'Data and export', terminals: 'Terminals', integrations: 'Integrations'};
function route() {
  const n = TITLES[location.hash.slice(1)] ? location.hash.slice(1) : 'overview';
  $$('main > section').forEach(s => s.hidden = s.id !== 'v-' + n);
  $$('.nav nav a').forEach(a => a.classList.toggle('on', a.hash === '#' + n));
  $('#title').textContent = TITLES[n]; document.title = TITLES[n] + ' · Weather station';
  if (n === 'overview') setTimeout(() => map.invalidateSize(), 50);
  if (n === 'terminals') loadTerminals();
}
addEventListener('hashchange', route);
(async () => {
  route(); renderFeed(); renderIntegrations(); styleCharts();
  try { S.params = await api('/parameters'); } catch (e) { setLive('down', 'Station unreachable'); toast(e.message, true); }
  $('#ptabs').innerHTML = S.params.map(p => `<button data-c="${p.code}">${esc(p.label)}</button>`).join('');
  $('#ptabs').onclick = e => e.target.dataset.c && loadParam(e.target.dataset.c);
  await refresh(); if (S.params[0]) loadParam(S.params[0].code);
  connectLive(); setInterval(refresh, 10000);
})();
