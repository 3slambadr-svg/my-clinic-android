/**
 * اختبارات مُرسل الإشعارات (sender/fcm-sender.gs) — من غير حساب جوجل ومن غير شبكة.
 *
 * الملف اللي بيتقاس هو نفسه اللي بيتلصق في Apps Script: بيتحمّل هنا زي ما هو، والأدوات
 * اللي Apps Script بيوفّرها (UrlFetchApp, PropertiesService, Utilities) بتتحاكى، فالسطور
 * اللي بتتبعت فعلًا هي اللي بتتفحص: الـURL، والجسم، والهيدر، والـpayload.
 *
 * التشغيل: node sender/sender_test.js
 */
const fs = require('fs');
const path = require('path');
const vm = require('vm');

const SRC = fs.readFileSync(path.join(__dirname, 'fcm-sender.gs'), 'utf8');
const PROJECT = 'clinic-app-8a117';
const BASE = 'https://firestore.googleapis.com/v1/projects/' + PROJECT + '/databases/(default)/documents/';

let failures = 0;
function check(name, ok, detail) {
  if (ok) {
    console.log('  PASS  ' + name);
  } else {
    failures++;
    console.log('  FAIL  ' + name + (detail ? ' — ' + detail : ''));
  }
}

/** بيئة Apps Script محاكاة: كل نداء بيتسجل، والردود بتيجي من [routes]. */
function env(routes) {
  const props = new Map();
  const calls = [];
  const fetch_ = (url, params) => {
    calls.push({ url: String(url), params: params || {} });
    for (const r of routes) {
      if (r.match(String(url), params || {})) {
        const body = typeof r.body === 'function' ? r.body(params || {}) : r.body;
        return {
          getResponseCode: () => r.code,
          getContentText: () => (typeof body === 'string' ? body : JSON.stringify(body === undefined ? {} : body))
        };
      }
    }
    return { getResponseCode: () => 404, getContentText: () => '{"error":"no route"}' };
  };
  const sandbox = {
    console: { log: () => {} },
    Date: Date,
    Math: Math,
    JSON: JSON,
    Number: Number,
    String: String,
    Object: Object,
    Array: Array,
    isFinite: isFinite,
    PropertiesService: {
      getScriptProperties: () => ({
        getProperty: (k) => (props.has(k) ? props.get(k) : null),
        setProperty: (k, v) => { props.set(k, String(v)); },
        setProperties: (o) => { for (const k of Object.keys(o)) props.set(k, String(o[k])); },
        // **`getProperties` و`deleteProperty` موجودين في Apps Script فعلًا**، والمحاكي
        // كان ناقصهم — فتنضيف ذاكرة «اتبعت» كان بيقع في الاختبار مش في الإنتاج.
        getProperties: () => {
          const o = {};
          for (const [k, v] of props) o[k] = v;
          return o;
        },
        deleteProperty: (k) => { props.delete(k); }
      })
    },
    UrlFetchApp: { fetch: fetch_ },
    Utilities: {
      computeRsaSha256Signature: () => [1, 2, 3, 4],
      base64EncodeWebSafe: (bytes) => Buffer.from(bytes).toString('base64url'),
      newBlob: (s) => ({ getBytes: () => Buffer.from(String(s), 'utf8') })
    }
  };
  vm.createContext(sandbox);
  vm.runInContext(SRC, sandbox);
  return { api: sandbox, props, calls };
}

const SERVICE_ACCOUNT = JSON.stringify({ client_email: 'push@x.iam.gserviceaccount.com', private_key: 'KEY' });

function doc(id, fields) { return { name: 'projects/' + PROJECT + '/databases/(default)/documents/clinics/main2/' + id, fields: fields }; }
function s(v) { return { stringValue: v }; }
function b(v) { return { booleanValue: v }; }

const DEVICES = {
  documents: [
    doc('devices/uidA_aaaa', { uid: s('uidA'), token: s('tokA'), role: s('admin'), active: b(true) }),
    doc('devices/uidB_bbbb', { uid: s('uidB'), token: s('tokB'), role: s('assistant'), active: b(true) })
  ]
};

function rows(list) {
  return list.map((r) => ({
    document: {
      name: 'projects/' + PROJECT + '/databases/(default)/documents/clinics/main2/' + r.coll + '/' + r.id,
      fields: {
        createdAt: s(r.createdAt),
        updatedAt: s(r.updatedAt || r.createdAt),
        by: s(r.by || 'منى'),
        updatedBy: s(r.updatedBy || ''),
        patientName: s('مريض'),
        price: { integerValue: '200' }
      }
    }
  }));
}

const isToken = (u) => u === 'https://oauth2.googleapis.com/token';
const isDevices = (u) => u === BASE + 'clinics/main2/devices?pageSize=300';
const isQuery = (u) => u === BASE + 'clinics/main2:runQuery';
/** رد الاستعلام حسب المجموعة اللي في الجسم — الحجوزات والدفعات بيسألوا في نفس الجولة. */
function byCollection(map, fallback) {
  return (params) => {
    let coll = '';
    try { coll = JSON.parse(params.payload).structuredQuery.from[0].collectionId; } catch (e) { coll = ''; }
    return map[coll] || fallback || [];
  };
}
const isSend = (u) => u.indexOf('/messages:send') >= 0;
const isDelete = (u, p) => (p.method || '').toLowerCase() === 'delete';

// ---------------------------------------------------------------------------
console.log('\n[1] الاستعلام بيروح على المسار الصح (مكان الباج)');
// ---------------------------------------------------------------------------
{
  let qBody = null;
  const { api, props, calls } = env([
    { match: isToken, code: 200, body: { access_token: 'TOK' } },
    { match: isDevices, code: 200, body: DEVICES },
    { match: isQuery, code: 200, body: (p) => { qBody = JSON.parse(p.payload); return []; } }
  ]);
  props.set('FCM_SERVICE_ACCOUNT', SERVICE_ACCOUNT);
  api.sendClinicPush();
  const q = calls.filter((c) => isQuery(c.url))[0];
  check('الاستعلام اتبعت', !!q, 'مفيش نداء runQuery');
  const body = q ? JSON.parse(q.params.payload) : {};
  check('مفيش `projects/` مكرر في الـURL', !/documents\/projects\//.test(q ? q.url : ''), q && q.url);
  check('الـURL = clinics/main2:runQuery', !!q && q.url === BASE + 'clinics/main2:runQuery', q && q.url);
  check('parent في الجسم', !!body.parent && body.parent === 'projects/' + PROJECT + '/databases/(default)/documents/clinics/main2', JSON.stringify(body.parent));
  check('المجموعة bookings', body.structuredQuery && body.structuredQuery.from[0].collectionId === 'bookings', JSON.stringify(body.structuredQuery));
  check('مرتّب على createdAt', body.structuredQuery && body.structuredQuery.orderBy[0].field.fieldPath === 'createdAt');
}

// ---------------------------------------------------------------------------
console.log('\n[2] أول تشغيل: المؤشر بيتحط على دلوقتي، ومفيش تنبيهات قديمة');
// ---------------------------------------------------------------------------
{
  const { api, props, calls } = env([
    { match: isToken, code: 200, body: { access_token: 'TOK' } },
    { match: isDevices, code: 200, body: DEVICES },
    { match: isQuery, code: 200, body: rows([{ coll: 'bookings', id: 'old1', createdAt: '2026-12-01T10:00:00Z' }]) }
  ]);
  props.set('FCM_SERVICE_ACCOUNT', SERVICE_ACCOUNT);
  api.sendClinicPush();
  check('مفيش إرسال على أول جولة', calls.filter((c) => isSend(c.url)).length === 0);
  check('مؤشر الحجوزات اتكتب', !!props.get('cursor:bookings:at'), props.get('cursor:bookings:at'));
  check('مؤشر الدفعات اتكتب', !!props.get('cursor:payments:at'));
  check('last_log بيقول seed', /first run: cursor seeded/.test(props.get('last_log') || ''), props.get('last_log'));
}

// ---------------------------------------------------------------------------
console.log('\n[3] مستند أقدم من المؤشر: جوه النافذة بيوصل، وبرّاها لأ');
// ---------------------------------------------------------------------------
// **ده قلب الباج اللي اتصلح** (٢ يناير ٢٠٢٧): `createdAt` بيتكتب من ساعة التليفون
// وقت الإنشاء، فحجز اتعمل أوفلاين واترفع بعدين بيكون تاريخه أقدم من المؤشر. الشرط
// القديم كان بيرميه للأبد. الجديد: بنعيد مسح آخر ساعة، وبنمنع التكرار بمفتاح الحدث.
{
  const first = env([
    { match: isToken, code: 200, body: { access_token: 'TOK' } },
    { match: isDevices, code: 200, body: DEVICES },
    { match: isQuery, code: 200, body: [] },
    { match: isSend, code: 200, body: { name: 'ok' } }
  ]);
  first.props.set('FCM_SERVICE_ACCOUNT', SERVICE_ACCOUNT);
  first.api.sendClinicPush();                       // جولة التأسيس
  const seeded = first.props.get('cursor:bookings:at');

  // (أ) أقدم من المؤشر بس **جوه النافذة** = الحدث اللي اترفع متأخر. لازم يوصل.
  const late = new Date(Date.parse(seeded) - 5 * 60 * 1000).toISOString();
  const second = env([
    { match: isToken, code: 200, body: { access_token: 'TOK' } },
    { match: isDevices, code: 200, body: DEVICES },
    { match: isQuery, code: 200, body: rows([{ coll: 'bookings', id: 'late1', createdAt: late }]) },
    { match: isSend, code: 200, body: { name: 'ok' } }
  ]);
  for (const [k, v] of first.props) second.props.set(k, v);
  second.api.sendClinicPush();
  check('حدث اترفع متأخر (أقدم من المؤشر، جوه الساعة) بيتبعت',
    second.calls.filter((c) => isSend(c.url)).length === 2,
    String(second.calls.filter((c) => isSend(c.url)).length));
  check('اتسجل في ذاكرة «اتبعت»',
    !!second.props.get('sent:bookings:late1:' + late),
    Object.keys(Object.fromEntries(second.props)).filter((k) => k.indexOf('sent:') === 0).join(','));

  // (ب) نفس الحدث في الجولة اللي بعدها: ممنوع يتبعت تاني.
  const third = env([
    { match: isToken, code: 200, body: { access_token: 'TOK' } },
    { match: isDevices, code: 200, body: DEVICES },
    { match: isQuery, code: 200, body: rows([{ coll: 'bookings', id: 'late1', createdAt: late }]) },
    { match: isSend, code: 200, body: { name: 'ok' } }
  ]);
  for (const [k, v] of second.props) third.props.set(k, v);
  third.api.sendClinicPush();
  check('نفس الحدث مابيتكررش', third.calls.filter((c) => isSend(c.url)).length === 0,
    String(third.calls.filter((c) => isSend(c.url)).length));

  // (ج) أقدم من النافذة = تاريخ العيادة القديم، ممنوع يتبعت.
  const ancient = new Date(Date.parse(seeded) - 3 * 60 * 60 * 1000).toISOString();
  const fourth = env([
    { match: isToken, code: 200, body: { access_token: 'TOK' } },
    { match: isDevices, code: 200, body: DEVICES },
    { match: isQuery, code: 200, body: rows([{ coll: 'bookings', id: 'ancient', createdAt: ancient }]) },
    { match: isSend, code: 200, body: { name: 'ok' } }
  ]);
  for (const [k, v] of third.props) fourth.props.set(k, v);
  fourth.api.sendClinicPush();
  check('مستند أقدم من النافذة مابيتنبّش عنه', fourth.calls.filter((c) => isSend(c.url)).length === 0,
    String(fourth.calls.filter((c) => isSend(c.url)).length));
  check('المؤشر مارجعش لورا', fourth.props.get('cursor:bookings:at') === seeded,
    fourth.props.get('cursor:bookings:at'));
}

console.log('\n[4] حدث جديد فعلاً: إرسال لكل الأجهزة + payload القايمة البيضا');
// ---------------------------------------------------------------------------
{
  const { api, props, calls } = env([
    { match: isToken, code: 200, body: { access_token: 'TOK' } },
    { match: isDevices, code: 200, body: DEVICES },
    { match: isQuery, code: 200, body: [] },
    { match: isSend, code: 200, body: { name: 'ok' } }
  ]);
  props.set('FCM_SERVICE_ACCOUNT', SERVICE_ACCOUNT);
  api.sendClinicPush();                       // تأسيس المؤشر على دلوقتي
  const at = new Date(Date.parse(props.get('cursor:bookings:at')) + 5000).toISOString();
  // الجولة الجاية بترجّع الحدث الجديد
  calls.length = 0;
  const env2 = { api, props, calls };
  api.__routes = null;
  // نعيد تعريف رد الاستعلام عن طريق بيئة جديدة بنفس الخصائص
  const second = env([
    { match: isToken, code: 200, body: { access_token: 'TOK' } },
    { match: isDevices, code: 200, body: DEVICES },
    { match: isQuery, code: 200, body: byCollection({ bookings: rows([{ coll: 'bookings', id: 'b2', createdAt: at, by: 'منى', updatedBy: '' }]) }) },
    { match: isSend, code: 200, body: { name: 'ok' } }
  ]);
  for (const [k, v] of props) second.props.set(k, v);
  second.api.sendClinicPush();
  const sends = second.calls.filter((c) => isSend(c.url));
  check('رسالتين (جهازين)', sends.length === 2, String(sends.length));
  const body = sends.length ? JSON.parse(sends[0].params.payload) : {};
  const m = body.message || {};
  check('الـURL صح', sends.length > 0 && sends[0].url === 'https://fcm.googleapis.com/v1/projects/' + PROJECT + '/messages:send', sends[0] && sends[0].url);
  check('توكن الجهاز', m.token === 'tokA', m.token);
  check('priority HIGH', m.android && m.android.priority === 'HIGH', JSON.stringify(m.android));
  check('ttl 1800s', m.android && m.android.ttl === '1800s', m.android && m.android.ttl);
  const keys = Object.keys(m.data || {}).sort().join(',');
  check('مفاتيح الـpayload = القايمة البيضا', keys === 'by,eventId,kind,uid', keys);
  check('kind=booking', m.data && m.data.kind === 'booking', m.data && m.data.kind);
  check('uid = صاحب الجهاز', m.data && m.data.uid === 'uidA', m.data && m.data.uid);
  check('eventId = collection:docId:createdAt', m.data && m.data.eventId === 'bookings:b2:' + at, m.data && m.data.eventId);
  check('مفيش اسم مريض ولا مبلغ في الـpayload', JSON.stringify(m.data).indexOf('مريض') < 0 && JSON.stringify(m.data).indexOf('200') < 0);
  check('المؤشر اتقدّم', second.props.get('cursor:bookings:at') === new Date(Date.parse(at)).toISOString(), second.props.get('cursor:bookings:at'));
  check('eventId الأول للمؤشر (مفيش إعادة)', second.props.get('cursor:bookings:id') === 'b2', second.props.get('cursor:bookings:id'));
}

// ---------------------------------------------------------------------------
console.log('\n[5] اللي سجّل الحدث مابيتنبّهش على نفسه');
// ---------------------------------------------------------------------------
{
  const { api, props, calls } = env([
    { match: isToken, code: 200, body: { access_token: 'TOK' } },
    { match: isDevices, code: 200, body: DEVICES },
    { match: isQuery, code: 200, body: [] },
    { match: isSend, code: 200, body: { name: 'ok' } }
  ]);
  props.set('FCM_SERVICE_ACCOUNT', SERVICE_ACCOUNT);
  api.sendClinicPush();
  const at = new Date(Date.parse(props.get('cursor:bookings:at')) + 5000).toISOString();
  const second = env([
    { match: isToken, code: 200, body: { access_token: 'TOK' } },
    { match: isDevices, code: 200, body: DEVICES },
    { match: isQuery, code: 200, body: byCollection({ payments: rows([{ coll: 'payments', id: 'p1', createdAt: at, updatedBy: 'uidA' }]) }) },
    { match: isSend, code: 200, body: { name: 'ok' } }
  ]);
  for (const [k, v] of props) second.props.set(k, v);
  second.api.sendClinicPush();
  const sends = second.calls.filter((c) => isSend(c.url));
  check('جهاز اللي سجّل اتخطى، والتاني خد', sends.length === 1 && JSON.parse(sends[0].params.payload).message.token === 'tokB',
    sends.map((c) => JSON.parse(c.params.payload).message.token).join(','));
}

// ---------------------------------------------------------------------------
console.log('\n[6] توكن ميت (404/UNREGISTERED) = المستند بيتمسح');
// ---------------------------------------------------------------------------
{
  const { api, props, calls } = env([
    { match: isToken, code: 200, body: { access_token: 'TOK' } },
    { match: isDevices, code: 200, body: DEVICES },
    { match: isQuery, code: 200, body: [] },
    { match: isSend, code: 404, body: { error: { status: 'NOT_FOUND', details: [{ errorCode: 'UNREGISTERED' }] } } }
  ]);
  props.set('FCM_SERVICE_ACCOUNT', SERVICE_ACCOUNT);
  api.sendClinicPush();
  const at = new Date(Date.parse(props.get('cursor:bookings:at')) + 5000).toISOString();
  const second = env([
    { match: isToken, code: 200, body: { access_token: 'TOK' } },
    { match: isDevices, code: 200, body: DEVICES },
    { match: isQuery, code: 200, body: byCollection({ bookings: rows([{ coll: 'bookings', id: 'b3', createdAt: at }]) }) },
    { match: isSend, code: 404, body: { error: { status: 'NOT_FOUND', details: [{ errorCode: 'UNREGISTERED' }] } } }
  ]);
  for (const [k, v] of props) second.props.set(k, v);
  second.api.sendClinicPush();
  const dels = second.calls.filter((c) => isDelete(c.url, c.params));
  check('مستندين اتشالوا (جهازين ميتين)', dels.length === 2, String(dels.length));
  check('الحذف على مسار الأجهزة', dels.every((c) => c.url.indexOf('/clinics/main2/devices/') > 0));
}

// ---------------------------------------------------------------------------
console.log('\n[7] استعلام فاشل مابيسكتش');
// ---------------------------------------------------------------------------
{
  const { api, props, calls } = env([
    { match: isToken, code: 200, body: { access_token: 'TOK' } },
    { match: isDevices, code: 200, body: DEVICES },
    { match: isQuery, code: 400, body: { error: { message: 'Document parent name ... lacks "/"' } } }
  ]);
  props.set('FCM_SERVICE_ACCOUNT', SERVICE_ACCOUNT);
  props.set('cursor:bookings:at', '2027-01-01T00:00:00.000Z');
  props.set('cursor:payments:at', '2027-01-01T00:00:00.000Z');
  api.sendClinicPush();
  check('مفيش إرسال', calls.filter((c) => isSend(c.url)).length === 0);
  check('last_log فيه runQuery failed', /runQuery (bookings|payments) failed/.test(props.get('last_log') || ''), props.get('last_log'));
}

// ---------------------------------------------------------------------------
console.log('\n[8] مفيش أجهزة = السطر اللي بيفسّر الحالة');
// ---------------------------------------------------------------------------
{
  const { api, props } = env([
    { match: isToken, code: 200, body: { access_token: 'TOK' } },
    { match: isDevices, code: 200, body: { documents: [] } }
  ]);
  props.set('FCM_SERVICE_ACCOUNT', SERVICE_ACCOUNT);
  api.sendClinicPush();
  check('last_log بيقول no active devices', /no active devices registered/.test(props.get('last_log') || ''), props.get('last_log'));
}

console.log('\n' + (failures ? failures + ' FAILED' : 'all checks passed'));
process.exit(failures ? 1 : 0);
