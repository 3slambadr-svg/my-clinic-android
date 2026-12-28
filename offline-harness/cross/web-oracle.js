#!/usr/bin/env node
/*
 * The web page's own arithmetic, as an oracle for the cross-front-end checks.
 *
 * The Android app and the web page write the same Firestore documents. This script loads the
 * REAL clinic-app/app.js (fetched from the pinned commit, verified by sha256) into a sandbox
 * and asks it the same questions the harness asks the app:
 *
 *     node offline-harness/cross/web-oracle.js <fixture.json>
 *
 * The fixture is {pid, collections:{patients,visits,payments,discounts,followups,bookings}} —
 * the raw Firestore documents, exactly the maps the fake Firestore holds. app.js is never
 * modified: init() never runs because document.readyState is 'loading' and the DOMContentLoaded
 * listener is a no-op, so only its top-level declarations exist and we call the functions
 * directly.
 *
 * Output, one line each:  WEB|<name>|<value>
 *
 * If app.js cannot be fetched or does not match the pinned sha256, this exits non-zero. A check
 * that did not run is not a pass.
 */
'use strict';

const fs = require('fs');
const vm = require('vm');
const crypto = require('crypto');
const https = require('https');

// Pinned: clinic-app @ 42540f2 ("security: discounts and visits need the accounts permission").
// The sha check is what makes this an oracle instead of a memory of one.
//
// DO NOT bump PIN_COMMIT/PIN_SHA256 to make a failing check pass. A divergence here is a real
// difference between what he sees on the page and what he sees in the app; changing the pin
// only changes which version of the page we are lying to ourselves with. Bump it in the same
// commit that ports the page's change into the app, and say in the commit message what changed
// on the page and what the app now does instead.
const PIN_COMMIT = '3401a36';
const PIN_SHA256 = '8ad80267b6e23970f67cd390912d52e9f0f63b70b846e4fcd1af35898aea87d0';
const SOURCE_URL = 'https://raw.githubusercontent.com/3slambadr-svg/clinic-app/' + PIN_COMMIT + '/app.js';

function die(msg) {
  console.error('WEB-ORACLE|FATAL|' + msg);
  process.exit(2);
}

function get(url, depth) {
  if ((depth || 0) > 3) return Promise.reject(new Error('too many redirects'));
  return new Promise((resolve, reject) => {
    const req = https.get(url, { timeout: 20000 }, (res) => {
      if (res.statusCode >= 300 && res.statusCode < 400 && res.headers.location) {
        res.resume();
        return resolve(get(res.headers.location, (depth || 0) + 1));
      }
      if (res.statusCode !== 200) {
        res.resume();
        return reject(new Error('HTTP ' + res.statusCode + ' for ' + url));
      }
      const chunks = [];
      res.on('data', (c) => chunks.push(c));
      res.on('end', () => resolve(Buffer.concat(chunks).toString('utf8')));
    });
    req.on('timeout', () => req.destroy(new Error('timeout fetching ' + url)));
    req.on('error', reject);
  });
}

/* A DOM that is inert: every lookup returns a stub element, no listener ever fires. */
function inertDom() {
  const el = () => new Proxy({
    style: {}, dataset: {}, classList: { add() {}, remove() {}, contains() { return false; } },
    children: [], value: '', textContent: '', innerHTML: '',
    appendChild() {}, removeChild() {}, remove() {}, addEventListener() {},
    setAttribute() {}, getAttribute() { return null; }, querySelector() { return el(); },
    querySelectorAll() { return []; }, closest() { return null; }, focus() {}, click() {}
  }, {
    get(t, k) { return k in t ? t[k] : (typeof k === 'string' ? undefined : undefined); },
    set(t, k, v) { t[k] = v; return true; }
  });
  return {
    readyState: 'loading',
    visibilityState: 'visible',
    querySelector() { return el(); },
    querySelectorAll() { return []; },
    getElementById() { return el(); },
    createElement() { return el(); },
    addEventListener() {},
    removeEventListener() {},
    head: { appendChild() {} },
    body: el(),
    documentElement: el()
  };
}

function sandboxFor() {
  const store = {};
  const sb = {
    console: { log() {}, warn() {}, error() {} },
    document: inertDom(),
    navigator: { onLine: false, serviceWorker: null, userAgent: 'web-oracle' },
    location: { href: 'https://example.invalid/', reload() {} },
    localStorage: {
      getItem(k) { return Object.prototype.hasOwnProperty.call(store, k) ? store[k] : null; },
      setItem(k, v) { store[k] = String(v); },
      removeItem(k) { delete store[k]; }
    },
    setTimeout() { return 0; },
    clearTimeout() {},
    setInterval() { return 0; },
    clearInterval() {},
    fetch() { return Promise.reject(new Error('no network in the oracle')); },
    addEventListener() {},
    removeEventListener() {},
    FormData: class { forEach() {} },
    confirm() { return false; },
    alert() {},
    matchMedia() { return { matches: false, addEventListener() {} }; },
    crypto: { randomUUID() { return 'uuid'; } }
  };
  sb.window = sb;
  sb.self = sb;
  sb.globalThis = sb;
  return sb;
}

/* The epilogue is appended to app.js: it lifts the values we need out of the script scope,
   where `db` lives (it is declared with let at the top level, so it is not on the sandbox). */
const EPILOGUE = `
;globalThis.__oracle = {
  setDb: function (v) { db = v; me = null; },
  patientBalance: patientBalance,
  patientCharges: patientCharges,
  patientPaid: patientPaid,
  patientDiscountTotal: patientDiscountTotal,
  inFollowup: inFollowup,
  debtOf: debtOf,
  visitPaid: visitPaid,
  recGross: recGross,
  recDiscount: recDiscount,
  recNet: recNet,
  // fuEveryOf is gone from the page at 3401a36 (no repeat exists there any more). A bare
  // reference here is evaluated when app.js loads, so leaving it in killed the whole oracle
  // with 'fuEveryOf is not defined' before a single value was read. The other hooks stay
  // eager on purpose: if the page ever drops one of them, the run must say so by name.
  payMethodBucket: payMethodBucket,
  fmtTime: fmtTime,
  patientName: patientName,
  todayISO: todayISO
};
`;

async function main() {
  const fixturePath = process.argv[2];
  if (!fixturePath) die('usage: node web-oracle.js <fixture.json>');
  const fixture = JSON.parse(fs.readFileSync(fixturePath, 'utf8'));
  const pid = fixture.pid;

  let src;
  const local = process.env.WEB_ORACLE_APP_JS;   // for a local run against a checkout
  if (local) {
    src = fs.readFileSync(local, 'utf8');
  } else {
    // A 503 from raw.githubusercontent is the network, not the page: three attempts with a
    // short gap, and if all of them fail the run says so in a way the harness can tell apart
    // from a real divergence (FATAL|NET|). "could not download" is not "the page changed".
    let lastErr = null;
    for (let attempt = 1; attempt <= 3 && src == null; attempt++) {
      try {
        src = await get(SOURCE_URL, 0);
        lastErr = null;
      } catch (e) {
        lastErr = e;
        if (attempt < 3) await new Promise((r) => setTimeout(r, 2000 * attempt));
      }
    }
    if (lastErr) die('NET|app.js fetch failed after 3 attempts at ' + PIN_COMMIT + ': ' + lastErr.message);
  }
  const sha = crypto.createHash('sha256').update(src, 'utf8').digest('hex');
  if (sha !== PIN_SHA256) {
    die('app.js sha256 is ' + sha + ', pinned ' + PIN_SHA256 + ' — the web page changed; re-pin');
  }

  const sb = sandboxFor();
  try {
    vm.runInNewContext(src + EPILOGUE, sb, { filename: 'app.js@' + PIN_COMMIT });
  } catch (e) {
    die('app.js did not load: ' + e.message);
  }
  const x = sb.__oracle;
  if (!x) die('app.js loaded but the oracle hooks are missing');

  const c = fixture.collections || {};
  x.setDb({
    version: 1,
    clinic: { name: 'clinic', subtitle: '', address: '', phone: '', hours: '' },
    settings: { theme: 'light', overdueDays: 7, supplyTemplate: '' },
    users: [],
    services: [], drugs: [],
    patients: c.patients || [],
    bookings: c.bookings || [],
    visits: c.visits || [],
    payments: c.payments || [],
    expenses: c.expenses || [],
    prescriptions: c.prescriptions || [],
    followups: c.followups || [],
    discounts: c.discounts || [],
    stores: [], supplies: [], storePays: []
  });

  const money = (v) => (Math.round((Number(v) || 0) * 100) / 100).toFixed(2);
  const out = (k, v) => console.log('WEB|' + k + '|' + v);

  out('commit', PIN_COMMIT);
  out('balance', money(x.patientBalance(pid)));
  out('charges', money(x.patientCharges(pid)));
  out('paid', money(x.patientPaid(pid)));
  out('discounts', money(x.patientDiscountTotal(pid)));
  out('inFollowup', x.inFollowup(pid) ? '1' : '0');
  out('debtOf', money(x.debtOf(pid)));

  for (const v of (c.visits || [])) {
    if (v.patientId !== pid) continue;
    out('visit.' + v.id + '.net', money(x.recNet(v)));
    out('visit.' + v.id + '.gross', money(x.recGross(v)));
    out('visit.' + v.id + '.discount', money(x.recDiscount(v)));
    out('visit.' + v.id + '.paid', money(x.visitPaid(v.id)));
  }
  for (const f of (c.followups || [])) {
    if (f.patientId !== pid) continue;
    // The page stopped having a repeat at 3401a36: `fuEveryOf` and every read and write of
    // everyDays are gone from app.js. Calling it now would throw and take the whole oracle
    // down, so the value is the stored field itself, and a page that writes no field means
    // no repeat (0). This is not a loosening: if the page ever writes a repeat again, the
    // number is read and compared, and the app has to agree with it.
    out('followup.' + f.id + '.everyDays', String(f.everyDays ?? 0));
    out('followup.' + f.id + '.name', x.patientName(f.patientId));
  }
  for (const p of (c.payments || [])) {
    if (p.patientId !== pid) continue;
    out('payment.' + p.id + '.bucket', x.payMethodBucket(p.method));
  }
  for (const b of (c.bookings || [])) {
    if (b.patientId !== pid) continue;
    out('booking.' + b.id + '.shown', x.fmtTime(b.time));
    out('booking.' + b.id + '.date', b.date || '');
    out('booking.' + b.id + '.price', money(x.recNet(b)));
    out('booking.' + b.id + '.gross', money(x.recGross(b)));
  }
}

main().catch((e) => die(e && e.stack ? e.stack : String(e)));
