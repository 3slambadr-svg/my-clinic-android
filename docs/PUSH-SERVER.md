# الإشعارات الفورية: التطبيق ↔ سيرفر `clinic-push`

آخر تحديث: ٢/١/٢٠٢٧ — فرع `feat/fcm-app`.

ده المسار الجديد اللي بيبعت التنبيه في أقل من ثانية. المسارين القديمين شغالين
زي ما هما ومش بيتشالوا: [السكريبت](../../sender/README.md) (كل دقيقة) و[تلجرام](../INSTANT-POLL.md).

## الرحلة كاملة

| # | مين | بيعمل إيه | المكان في الكود |
|---|---|---|---|
| ١ | التطبيق | بيكتب مستند في `clinics/main2/outbox/{id}` | `core/PushAlert.kt` |
| ٢ | التطبيق | `POST /alert` بهيدر `Authorization: Bearer <ID token>` وجسم `{"id":"<doc id>"}` | `core/PushAlert.kt` |
| ٣ | الـWorker | بيتحقق من التوكن (RS256، `aud`/`iss` بتوع `clinic-app-8a117`، `exp`، `users/{sub}.active`) | منشور، مش في الريبو |
| ٤ | الـWorker | بيقرا مستند الـoutbox، وبيبعت FCM للأجهزة | منشور |
| ٥ | التطبيق | بيستقبل، بيقرر، بيعرض | `core/Notify.kt` → `core/PushPayload.kt` → `core/NotificationCenter.kt` |

**الترتيب مش تفصيلة:** النداء على مستند لسه مش مكتوب بيرجع `502 not found`، والكتابة
من غير نداء بتستنى الـcron (كل دقيقة).

## مستند الـoutbox

```
clinics/main2/outbox/{id}
  id        معرّف المستند نفسه، نمطه ^[A-Za-z0-9_-]{1,80}$
  title     عنوان التنبيه
  body      سطر التنبيه
  kind      booking | payment | discount | patient | audit
  money     true = تنبيه فيه فلوس (الـWorker بيبعته للأدمن أو perms.accounts بس)
  notified  false
```

**مفيش بيانات مريض في المستند.** النص بيتبني من نوع الحدث بس (`PushText`)، لأن
الرسالة بتعدي على جوجل وبتتعرض على شاشة القفل (SPEC 12.3). التفاصيل الكاملة بتفضل
على الجهاز في `EventDetails` و`AlertLog`.

## رسالة FCM (اللي الـWorker بيبعتها)

```json
{"message":{
 "token":"<devices/{uid}_*.token>",
 "notification":{"title":"<outbox.title>","body":"<outbox.body>"},
 "data":{"id":"<outbox.id>","kind":"<outbox.kind>","versionCode":"<اختياري>","url":"<اختياري>"},
 "android":{"priority":"HIGH","notification":{
   "channel_id":"events_v3","tag":"<outbox.id>",
   "click_action":"com.drbadr.myclinic.PUSH_OPEN"}}}}
```

- **القناة `events_v3`** — نفس `NotificationCenter.CHANNEL_EVENTS` بالحرف.
- **`click_action`** `com.drbadr.myclinic.PUSH_OPEN` — الـintent-filter في `AndroidManifest.xml`.
- **`tag`** = معرّف الـoutbox: نفس الحدث مرتين بيتستبدل بدل ما يتكدّس. التطبيق بيحط
  نفس الوسم في الإشعار المحلي (`NotificationCenter.deliver`).

## القرار على الجهاز (`PushPayload.decide`)

| الحالة | النتيجة | السبب |
|---|---|---|
| مفيش حساب داخل على الجهاز | **يتشال** | `not-signed-in` |
| `data.uid` موجود ومش حساب الجلسة | **يتشال** | `other-account` (المُرسل الجديد مابيبعتهوش) |
| نفس `data.id` اتقال قبل كده | **يتشال** | `duplicate` |
| `data.ver` موجود والمثبّت أحدث | **يتشال** | `newer-installed` |
| النص جاي من الـ`notification` والجهاز بيشوف فلوس | **يتعرض** بنص الرسالة | |
| غير كده | **يتعرض** بنص `NotifyText` من النوع | |

`data.versionCode` (نص رقمي، `^\d{1,10}$`، ≤ ٢٬٠٠٠٬٠٠٠٬٠٠٠) و`data.url` (`https`،
≤ ٥٠٠ حرف) اختياريين. غيابهم مش سبب شيل: الرسالة من غير رقم نسخة بتتعرض عادي،
والرسالة من غير رابط بتفتح التطبيق زي أي تنبيه. `data.ver` اسم قديم ولسه مقروء.

**تنبيه «فيه تحديث» (`kind == "update"`):** لو `versionCode` موجود والمثبّت أحدث →
بيتشال. لو فيه `url` سليم → الضغطة بتفتحه في المتصفح؛ غير كده بتفتح التطبيق.

## النداء (`/alert`)

- **المصادقة:** هيدر `Authorization: Bearer <Firebase ID token>`، مش حقل في الجسم.
- **الجسم:** `{"id":"<outbox doc id>"}` وبس.
- **النجاح:** ٢٠٠–٢٩٩ (`{"ok":true,"sent":N,…}` أو `{"ok":true,"already":true}`).
- **الفشل:** `400 bad json` · `400 id` · `401 unauthorized` · `502 not found` ·
  `502 no device` · `502 alert`.

النداء بيحصل من `InstantPoll.ping()` — نفس نقطة الكتابات المهمة (حجز، دفعة، خصم،
تعديل ملف مريض، سجل النشاط). مهلة ٣ ثواني، مفيش إعادة محاولة، والـcron بيغطي.

## «جرّب إشعار حقيقي» (`/test-push`)

```
POST /test-push
Authorization: Bearer <ID token بتاع الأدمن>
{"probeId":"^[A-Za-z0-9_-]{6,64}$"}

200 {"ok":true,"probeId":"…","sent":N,"dropped":N,"devices":N}
400 bad json | 400 probeId | 401 unauthorized | 403 owner only | 502 test
```

الـWorker بيكتب `clinics/main2/pushProbes/{probeId}` فيه `at` و`delivered:false` و`uid`.
الرسالة بترجع بـ`data.kind == "test"` و`data.probeId`، والتطبيق بيكتب `delivered = true`
على نفس المستند (`PushProbe.noteDelivered`).

الشاشة (الإعدادات ← الإشعارات ← حالة الإشعارات) بتقول:

| الحالة | النص |
|---|---|
| `delivered == true` لنفس المعرّف | «وصل» |
| لسه في الدقيقتين | «مستنيين… اقفل التطبيق واستنى دقيقتين» |
| عدّت الدقيقتين من غير تأكيد | «مش متأكد — التليفون ده محتاج إعداد زيادة» |

**«مش متأكد» مش «واقف».** الإشعار ممكن يكون وصل وعرضه النظام من غير ما يشغّل خدمة
التطبيق (رسالة بـ`notification` والتطبيق مقفول) — ساعتها مفيش تأكيد، والحقيقة
الوحيدة اللي عندنا إننا مش عارفين.

## تسجيل الجهاز

`clinics/main2/devices/{uid}_{بصمة التوكن}` — **أربع حقول بس**: `token`, `platform`,
`active`, `updatedAt`. القواعد بترفض أي حقل زيادة وبترفض الكتابة كلها معاه، فالمستند
بيتكتب بـ`set` استبدال مش `merge` (الحقول القديمة كانت هتفضل والرفض يفضل).

- الدور والصلاحيات **مش** في المستند: الـWorker بيقراهم من `users/{uid}`.
- `active:false` = الجهاز متوقف.
- الخروج: التوكن بيتشال (`deleteToken`) والكاش المحلي بيتنضف (`DeviceRegistry.releaseDevice`).

## إزاي نتأكد إنها شغالة

1. **التوكن:** بعد الدخول، `clinics/main2/devices` لازم يكون فيه مستند باسم
   `{uid}_{16 حرف}` وأربع حقول بس.
2. **الكتابة:** اعمل حجز → لازم يظهر مستند في `outbox` بـ`notified:false`.
3. **الوصول والتطبيق مقفول:** شيل التطبيق من قائمة التطبيقات الأخيرة، واعمل دفعة من
   تليفون تاني → الإشعار لازم يظهر في ثواني.
4. **شاشة القفل:** الدفعة والخصم لازم يبانوا «محتوى مخفي» على القفل (مش المبلغ).
