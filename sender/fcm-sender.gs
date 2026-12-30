/**
 * مُرسل إشعارات أندرويد — FCM HTTP v1، من غير أي سيرفر مدفوع (SPEC 12.9).
 *
 * بيشتغل في نفس سكريبت جوجل اللي بيبعت تلجرام، على مؤقت **كل دقيقة**. كل جولة:
 *   يقرا المؤشر → يجيب الحجوزات والدفعات الجديدة من فايرستور → يقرا أجهزة العيادة
 *   المسجّلة → يبعت رسالة **data-only** لكل جهاز → يقدّم المؤشر.
 *
 * ليه Apps Script: الخطة المجانية فيها مؤقت كل دقيقة، والتكلفة صفر. التأخير المتوقع
 * ٢٠–٩٠ ثانية. Cloud Functions أسرع (١–٣ ثواني) بس لازم خطة Blaze وبطاقة — وده
 * بيخالف «كل حاجة في حدود المجاني».
 *
 * **الأسرار مش في الكود:** مفتاح حساب الخدمة في Script Properties باسم
 * FCM_SERVICE_ACCOUNT (نص JSON كامل)، وباسورد مشروع فايربيز مش محتاج هنا خالص.
 *
 * **الرسالة data-only** (مفيش بلوك `notification`): النظام بيرسم رسالة الـnotification
 * لوحده والتطبيق ما بيتناداش، فمش هنضمن النص ولا القناة ولا التجميع (SPEC 12.2).
 *
 * **القايمة البيضا هي كل اللي بيتبعت:** kind, by, eventId, uid (+ title, body لو
 * SEND_DETAILS مفتوح). ممنوع اسم مريض أو مبلغ أو تليفون في أي حقل تاني.
 */

// ---------------------------------------------------------------------------
// الإعداد
// ---------------------------------------------------------------------------

var PROJECT = 'clinic-app-8a117';
var CLINIC = 'clinics/main2';
var SCOPE = 'https://www.googleapis.com/auth/datastore https://www.googleapis.com/auth/firebase.messaging';

/** التذكير: تنبيه حجز بيوصل بعد ساعتين بيبقى كذبة (SPEC 12.2). */
var TTL_SECONDS = 1800;

/** سقف الجولة الواحدة — حماية من حلقة لو المؤشر اتلخبط، ومن تجاوز وقت السكريبت. */
var MAX_EVENTS_PER_RUN = 40;
var MAX_SENDS_PER_RUN = 120;

/**
 * التفاصيل في الـpayload (اسم المريض والمبلغ والخدمة) — **مقفول افتراضيًا**.
 *
 * مقفول لأن SPEC 12.3 بيمنع بيانات المريض في الـpayload: الحجب في المصدر، عشان
 * البيانات ما تسافرش لجوجل أصلاً. والتطبيق لما الحقلين دول مش موجودين بيبني نص
 * نظيف على الجهاز («حجز جديد — سجّله منى»)، وده اللي بيوصله دلوقتي.
 *
 * لو الدكتور عايز الإشعار يقول الاسم والمبلغ زي اللي بيطلع من التطبيق نفسه (قراره
 * 28/12 23:34)، خلّي القيمة true — وقتها الاسم والمبلغ بيسافروا في الرسالة، وده
 * قراره هو مش قرار السكريبت.
 */
var SEND_DETAILS = false;

var BOOKINGS = 'bookings';
var PAYMENTS = 'payments';

// ---------------------------------------------------------------------------
// نقطة البداية — اربطها بمؤقت كل دقيقة من Script editor → Triggers
// ---------------------------------------------------------------------------

function sendClinicPush() {
  var props = PropertiesService.getScriptProperties();
  var account = readServiceAccount(props);
  if (!account) return;
  var token = accessToken(account);
  if (!token) return;

  var devices = activeDevices(token);
  if (!devices.length) {
    logLine('no active devices registered — nothing to send');
    return;
  }

  var sent = 0;
  [BOOKINGS, PAYMENTS].forEach(function (collection) {
    if (sent >= MAX_SENDS_PER_RUN) return;
    sent += drainCollection(collection, token, props, devices, MAX_SENDS_PER_RUN - sent);
  });
}

// ---------------------------------------------------------------------------
// القراءة: مستندات جديدة من آخر مؤشر
// ---------------------------------------------------------------------------

/**
 * مؤشر لكل مجموعة: آخر (createdAt, docId) اتقرأ.
 *
 * ليه الاتنين: أكتر من مستند ممكن يتكتبوا في نفس الميلي ثانية، فمؤشر بالتاريخ لوحده
 * إما بيفوّت واحد أو بيعيد واحد. المقارنة هنا على الزوج، والمكرر اللي بيفضل بيتشال
 * في التطبيق نفسه بـ `eventId` (SPEC 12.1).
 */
function drainCollection(collection, token, props, devices, budget) {
  var key = 'cursor:' + collection;
  var cursorAt = props.getProperty(key + ':at') || '';
  var cursorId = props.getProperty(key + ':id') || '';

  var rows = queryNew(collection, cursorAt);
  if (!rows.length) return 0;

  var sent = 0;
  var lastAt = cursorAt;
  var lastId = cursorId;

  for (var i = 0; i < rows.length && sent < budget; i++) {
    var row = rows[i];
    var docId = row.id;
    var createdAt = row.createdAt;
    if (!createdAt) continue;                       // مستند من غير تاريخ: مش حدث جديد نعرفه
    if (createdAt < cursorAt) continue;
    if (createdAt === cursorAt && docId <= cursorId) continue;

    sent += sendFor(row, collection, token, devices);
    lastAt = createdAt;
    lastId = docId;
  }

  if (lastAt && (lastAt !== cursorAt || lastId !== cursorId)) {
    props.setProperties(
      (function () {
        var o = {};
        o[key + ':at'] = lastAt;
        o[key + ':id'] = lastId;
        return o;
      })()
    );
  }
  return sent;
}

/**
 * مستندات المجموعة اللي `createdAt` بتاعها أكبر من المؤشر (أو يساويه، والمقارنة
 * الدقيقة بتتعمل فوق).
 */
function queryNew(collection, cursorAt) {
  var parent = 'projects/' + PROJECT + '/databases/(default)/documents/' + CLINIC;
  var structured = {
    from: [{ collectionId: collection }],
    orderBy: [{ field: { fieldPath: 'createdAt' }, direction: 'ASCENDING' }],
    limit: MAX_EVENTS_PER_RUN
  };
  if (cursorAt) {
    structured.where = {
      fieldFilter: {
        field: { fieldPath: 'createdAt' },
        op: 'GREATER_THAN_OR_EQUAL',
        value: { stringValue: cursorAt }
      }
    };
  }
  var res = firestore('POST', parent + ':runQuery', { structuredQuery: structured });
  if (!res) return [];
  var out = [];
  for (var i = 0; i < res.length; i++) {
    var doc = res[i].document;
    if (!doc) continue;
    var f = doc.fields || {};
    out.push({
      id: doc.name.split('/').pop(),
      createdAt: str(f.createdAt),
      updatedAt: str(f.updatedAt),
      updatedBy: str(f.updatedBy),
      by: str(f.by) || str(f.recordedBy),
      patientId: str(f.patientId),
      patientName: str(f.patientName),
      serviceName: str(f.serviceName),
      time: str(f.time),
      date: str(f.date),
      amount: num(f.amount) || num(f.price),
      method: str(f.method)
    });
  }
  return out;
}

// ---------------------------------------------------------------------------
// الإرسال
// ---------------------------------------------------------------------------

/** بيبعت الحدث لكل جهاز مفعّل، ما عدا أجهزة الحساب اللي سجّل الحدث نفسه. */
function sendFor(row, collection, token, devices) {
  var kind = collection === PAYMENTS ? 'payment' : 'booking';
  var eventId = collection + ':' + row.id + ':' + (row.updatedAt || row.createdAt);
  var by = row.by || userName(row.updatedBy, token) || '';
  var sent = 0;

  for (var i = 0; i < devices.length; i++) {
    var device = devices[i];
    if (!device.token) continue;
    // اللي سجّل الحدث مابيتنبّهش على نفسه — نفس قاعدة التطبيق ([EventPoster]).
    // المقارنة بالـuid مش بالاسم: الاسم بيتكرر وبيتغيّر.
    if (row.updatedBy && device.uid === row.updatedBy) continue;

    var payload = payloadFor(kind, by, eventId, device, row);
    var result = fcmSend(device.token, payload);
    if (result === 'dead') {
      deleteDevice(device.id, token);
      continue;
    }
    if (result === 'ok') sent++;
  }
  return sent;
}

/**
 * الرسالة نفسها. **الحقول هنا هي القايمة البيضا وبس** — التطبيق بيقرا الأربعة دول
 * وبيتجاهل أي حاجة تانية، والفحص الثابت S12 بيقيس نفس القايمة.
 */
function payloadFor(kind, by, eventId, device, row) {
  var data = {
    kind: kind,
    by: by,
    eventId: eventId,
    uid: device.uid
  };
  if (SEND_DETAILS && device.accounts === true) {
    // نفس شكل النص اللي التطبيق بيبنيه محليًا، عشان الإشعارين ما يختلفوش.
    data.title = (kind === 'payment' ? 'دفعة جديدة — ' : 'حجز جديد — ') + (row.patientName || '');
    data.body = detailsLine(kind, row, by);
  }
  return data;
}

function detailsLine(kind, row, by) {
  var parts = [];
  if (kind === 'payment') {
    if (row.amount) parts.push(money(row.amount));
    if (row.method) parts.push(row.method);
    if (by) parts.push('سجّلها ' + by);
  } else {
    if (row.serviceName) parts.push(row.serviceName);
    if (row.amount) parts.push(money(row.amount));
    if (row.time) parts.push(row.time);
    if (by) parts.push('سجّله ' + by);
  }
  return parts.join(' · ');
}

/** رسالة واحدة. 'ok' | 'dead' (توكن ميت) | 'error'. */
function fcmSend(deviceToken, data) {
  var url = 'https://fcm.googleapis.com/v1/projects/' + PROJECT + '/messages:send';
  var body = {
    message: {
      token: deviceToken,
      data: data,
      android: {
        priority: 'HIGH',
        ttl: TTL_SECONDS + 's'
      }
    }
  };
  var res = UrlFetchApp.fetch(url, {
    method: 'post',
    contentType: 'application/json',
    headers: { Authorization: 'Bearer ' + serviceToken() },
    payload: JSON.stringify(body),
    muteHttpExceptions: true
  });
  var code = res.getResponseCode();
  if (code === 200) return 'ok';
  var text = res.getContentText() || '';
  // UNREGISTERED أو 404 = التوكن ميت. المُرسل بيمسح المستند (SPEC 12.6).
  if (code === 404 || text.indexOf('UNREGISTERED') >= 0 || text.indexOf('NOT_FOUND') >= 0) {
    return 'dead';
  }
  logLine('fcm ' + code + ' for device: ' + text.substring(0, 200));
  return 'error';
}

// ---------------------------------------------------------------------------
// الأجهزة
// ---------------------------------------------------------------------------

/** أجهزة العيادة المفعّلة بس: حساب مقفول أو جهاز مش مسجّل مابيوصلوش حاجة. */
function activeDevices(token) {
  var res = firestore('GET', CLINIC + '/devices?pageSize=300', null);
  if (!res || !res.documents) return [];
  var out = [];
  res.documents.forEach(function (doc) {
    var f = doc.fields || {};
    var uid = str(f.uid);
    var deviceToken = str(f.token);
    if (!uid || !deviceToken) return;
    if (f.active && f.active.booleanValue !== true) return;
    out.push({
      id: doc.name.split('/').pop(),
      uid: uid,
      token: deviceToken,
      role: str(f.role),
      accounts: f.accounts ? f.accounts.booleanValue === true : str(f.role) === 'admin'
    });
  });
  return out;
}

function deleteDevice(docId, token) {
  var res = firestore('DELETE', CLINIC + '/devices/' + encodeURIComponent(docId), null);
  logLine('deleted dead device doc ' + docId + ' (' + (res === null ? 'ok' : 'retry later') + ')');
}

/** اسم صاحب الحساب — قراية واحدة في الجولة، وبتتحفظ في الكاش. */
var nameCache = {};
function userName(uid, token) {
  if (!uid) return '';
  if (nameCache[uid] !== undefined) return nameCache[uid];
  var doc = firestore('GET', CLINIC + '/users/' + encodeURIComponent(uid), null);
  var name = doc && doc.fields ? str(doc.fields.name) : '';
  nameCache[uid] = name;
  return name;
}

// ---------------------------------------------------------------------------
// فايرستور REST
// ---------------------------------------------------------------------------

function firestore(method, path, body) {
  var url = 'https://firestore.googleapis.com/v1/projects/' + PROJECT +
    '/databases/(default)/documents/' + path;
  var params = {
    method: method.toLowerCase(),
    headers: { Authorization: 'Bearer ' + serviceToken() },
    muteHttpExceptions: true
  };
  if (body !== null) {
    params.contentType = 'application/json';
    params.payload = JSON.stringify(body);
  }
  var res = UrlFetchApp.fetch(url, params);
  var code = res.getResponseCode();
  var text = res.getContentText() || '';
  if (code === 404 && method === 'DELETE') return null;
  if (code < 200 || code >= 300) {
    logLine('firestore ' + method + ' ' + code + ': ' + text.substring(0, 200));
    return null;
  }
  if (method === 'DELETE') return null;
  return text ? JSON.parse(text) : null;
}

// ---------------------------------------------------------------------------
// حساب الخدمة: JWT → access token
// ---------------------------------------------------------------------------

/** مفتاح حساب الخدمة كامل (JSON) في Script Properties — مش في الريبو ولا في الكود. */
function readServiceAccount(props) {
  var raw = props.getProperty('FCM_SERVICE_ACCOUNT');
  if (!raw) {
    logLine('FCM_SERVICE_ACCOUNT is not set in Script Properties — no push can be sent');
    return null;
  }
  try {
    var account = JSON.parse(raw);
    if (!account.client_email || !account.private_key) {
      logLine('FCM_SERVICE_ACCOUNT has no client_email/private_key');
      return null;
    }
    return account;
  } catch (e) {
    logLine('FCM_SERVICE_ACCOUNT is not valid JSON: ' + e);
    return null;
  }
}

/**
 * توكن OAuth لحساب الخدمة. بيتحفظ في Script Properties لحد ما يقرب ينتهي —
 * التوكن ساعة، والجولة كل دقيقة، فمن غير الكاش بنعمل ١٤٤٠ توقيع في اليوم.
 */
function serviceToken() {
  var props = PropertiesService.getScriptProperties();
  var cached = props.getProperty('FCM_TOKEN');
  var until = Number(props.getProperty('FCM_TOKEN_UNTIL') || '0');
  if (cached && Date.now() < until - 60000) return cached;
  var account = readServiceAccount(props);
  if (!account) return '';
  var fresh = accessToken(account);
  if (fresh) {
    props.setProperties({ FCM_TOKEN: fresh, FCM_TOKEN_UNTIL: String(Date.now() + 3500000) });
  }
  return fresh;
}

function accessToken(account) {
  var now = Math.floor(Date.now() / 1000);
  var header = { alg: 'RS256', typ: 'JWT' };
  var claim = {
    iss: account.client_email,
    scope: SCOPE,
    aud: 'https://oauth2.googleapis.com/token',
    iat: now,
    exp: now + 3600
  };
  var toSign = base64url(JSON.stringify(header)) + '.' + base64url(JSON.stringify(claim));
  var signature = Utilities.computeRsaSha256Signature(toSign, account.private_key);
  var assertion = toSign + '.' + base64url(signature);

  var res = UrlFetchApp.fetch('https://oauth2.googleapis.com/token', {
    method: 'post',
    contentType: 'application/x-www-form-urlencoded',
    payload: {
      grant_type: 'urn:ietf:params:oauth:grant-type:jwt-bearer',
      assertion: assertion
    },
    muteHttpExceptions: true
  });
  if (res.getResponseCode() !== 200) {
    logLine('token ' + res.getResponseCode() + ': ' + res.getContentText().substring(0, 200));
    return '';
  }
  return JSON.parse(res.getContentText()).access_token || '';
}

// ---------------------------------------------------------------------------
// أدوات صغيرة
// ---------------------------------------------------------------------------

function base64url(input) {
  var bytes = typeof input === 'string' ? Utilities.newBlob(input).getBytes() : input;
  return Utilities.base64EncodeWebSafe(bytes).replace(/=+$/, '');
}

function str(field) {
  return field && field.stringValue ? field.stringValue : '';
}

function num(field) {
  if (!field) return 0;
  if (field.integerValue) return Number(field.integerValue);
  if (field.doubleValue) return Number(field.doubleValue);
  return 0;
}

/** «1,250 ج.م» — نفس صيغة التطبيق، من غير كسور لما تبقى صحيحة. */
function money(value) {
  var n = Math.round(value * 100) / 100;
  var text = n % 1 === 0 ? String(n) : n.toFixed(2);
  return text.replace(/\B(?=(\d{3})+(?!\d))/g, ',') + ' ج.م';
}

/**
 * اللوج في Script Properties، مش في الـconsole بس: السكريبت بيشتغل بمؤقت ومحدش
 * شايف الـconsole. الشاشة في التطبيق مابتعرفش تقرا ده، بس اللي بيفتح السكريبت
 * بيلاقي آخر سطر.
 */
function logLine(line) {
  var props = PropertiesService.getScriptProperties();
  props.setProperties({
    last_log: new Date().toISOString() + ' — ' + line
  });
  console.log(line);
}
