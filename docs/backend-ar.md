# الباكند بعد الربط: القواعد وحساب المالك والسكربت وأنواع الأوامر

الورقة دي مكتوبة من التجربة الحقيقية على مشاريع Firebase حقيقية (Spark مجاني، Realtime Database)، مش من الافتراضات. كل حاجة هنا اتجربت فعلًا، واللي مانفعش مكتوب مع السبب.

اللي بيعمل ده مش لازم يكون إنست: أي مساعد عنده القدرة على إدارة بريد صاحب الحساب (لقراءة الكود أو رسالة الحساب) والوصول لمشروع Firebase بتاعه (القواعد والسكربت) يقدر ينفّذ الدليل ده ويربط الجهاز — إنست أو ميوز أو غيره.

## ٠. الطريق الأسرع: زرار «انسخ الكل» جوه التطبيق

من 2.1.16 شاشة «الباكند» فيها خانة **«uid حساب المالك»** وزرار واحد **«انسخ الكل (القواعد + السكربت)»**. الزرار بينسخ دليل تنفيذ مرقّم يتنفّذه أي مساعد (إنست أو ميوز أو غيره) خطوة بخطوة من غير أي سياق تاني:

1. اعمل مشروع Firebase على حساب صاحب الجهاز (خطة Spark).
2. فعّل Email/Password، واعمل حساب المالك، وخد الـuid بتاعه.
3. اعمل Realtime Database وخد رابط القاعدة.
4. الصق القواعد في تبويب Rules وانشر.
5. اعمل مشروع Apps Script والصق الكود، وحط Script Properties.
6. Deploy ← Web app (Execute as: Me، Who has access: Anyone)، وامسح أي deployment قديم.
7. بلوك `MUDIRCFG` النهائي اللي بيتلصق في شاشة «الباكند».

الأقسام مفصولة بعلامات واضحة: `=== بداية القواعد (Rules) ===` … `=== نهاية القواعد ===`، و`=== بداية الكود (Code.gs) ===` … `=== نهاية الكود ===`. الـuid اللي في الخانة بيدخل لوحده جوه شرط قراءة `res`، وبلوك `MUDIRCFG` في الآخر بيتكتب ببيانات الجهاز الحالية (ولو قيمة لسه فاضية بتتحط بين `<>`).

اللي الزرار بينسخه هو **النسخة الأساسية**: قواعد + سكربت إرسال الأوامر. لو عايز تقرا النتايج من برّه كمان، استخدم نسخة السكربت في القسم ٣ تحت (نفس الفكرة بزيادة قراءة النتيجة).

## ١. العقد الست في القاعدة

| العقدة | مين بيكتب | مين بيقرا | الغرض |
| --- | --- | --- | --- |
| `cmd/<devUid>/<cmdId>` | السكربت (بتحقق من هاش الرمز) | صاحب الجهاز بس | الأوامر الجاية للجهاز |
| `pub/<devUid>` | الجهاز | أي حد (عام) | بيانات عامة للجهاز: `tokenHash` وبصمة المفتاح |
| `res/<devUid>/<cmdId>` | الجهاز | صاحب الجهاز + حساب المالك | نتايج الأوامر |
| `pair/<code>` | الجهاز | أي حد (عام) | كود الربط ٦ أرقام |
| `link/<devUid>` | الجهاز | صاحب الجهاز بس | ربط الجهاز بحسابه |
| `owners/<fp>/devices/<devUid>` | الجهاز | صاحب الجهاز بس | قايمة أجهزة صاحب الحساب |

## ٢. القاعدة الحاسمة: قراءة `/res` محتاجة حساب مالك

النتايج بتتكتب في `res` والقراءة عليها مقفولة على `auth.uid === $devUid` (يعني الجهاز نفسه). أي طرف تاني، بما فيهم المساعد اللي بعت الأمر، بياخد `Permission denied`. من غير حساب مالك، الحلقة بتقف عند «الأمر اتنفذ» من غير ما حد يعرف النتيجة.

الحل اللي اشتغل: حساب Firebase Auth واحد للمالك (Email/Password)، والـuid بتاعه جوّه شرط قراءة `res`:

```
"res": {
  "$devUid": {
    ".read": "auth != null && (auth.uid === $devUid || auth.uid === 'OWNER_UID')",
    "$cmdId": {
      ".write": "auth != null && auth.uid === $devUid"
    }
  }
}
```

### ليه مش بنفتح `res` للاستعلام العام على `tokenHash`؟

لأن في وضع الربط بالكود (من غير `MRKEY`) التطبيق بيكتب النتيجة **نص صريح** في `res`، والـ`tokenHash` نفسه مقروء للعام في `pub`. يعني أي حد يعرف الرمز (أو يقرا `tokenHash` من `pub`) هيقدر يقرا نتايج الأوامر. فالقراءة تفضل على حساب المالك، وأي فتح للعام لازم يتسبقه تشفير النتايج على مفتاح المالك.

### نص القواعد الكامل (انسخه كله والصقه في تبويب Rules ثم Publish)

```json
{
  "rules": {
    "cmd": {
      "$devUid": {
        ".read": "auth != null && auth.uid === $devUid",
        "$cmdId": {
          ".write": "newData.child('tokenHash').val() != null && newData.child('tokenHash').val() === root.child('pub').child($devUid).child('tokenHash').val()"
        }
      }
    },
    "pub": {
      "$devUid": {
        ".read": true,
        ".write": "auth != null && auth.uid === $devUid"
      }
    },
    "res": {
      "$devUid": {
        ".read": "auth != null && (auth.uid === $devUid || auth.uid === 'OWNER_UID')",
        "$cmdId": {
          ".write": "auth != null && auth.uid === $devUid"
        }
      }
    },
    "pair": {
      "$code": {
        ".read": true,
        ".write": "auth != null && (newData.child('devUid').val() === auth.uid || data.child('devUid').val() === auth.uid)"
      }
    },
    "link": {
      "$devUid": {
        ".read": "auth != null && auth.uid === $devUid",
        ".write": "auth != null && auth.uid === $devUid"
      }
    },
    "owners": {
      "$fp": {
        "devices": {
          "$devUid": {
            ".read": "auth != null && auth.uid === $devUid",
            ".write": "auth != null && auth.uid === $devUid"
          }
        }
      }
    }
  }
}
```

بدّل `OWNER_UID` بالـuid الحقيقي قبل النشر. لو نسيت، القاعدة هتشتغل لكن المالك مش هيلاقي uid يطابقه.

من 2.1.16: حط الـuid في خانة «uid حساب المالك» جوه شاشة «الباكند» قبل ما تنسخ الدليل، والتطبيق بيحطه لوحده في مكان `OWNER_UID` — مش محتاج تلصقه بإيدك.

### خطوات عمل حساب المالك

1. تأكد إن Email/Password مفعّل: Authentication ← Sign-in method ← Email/Password ← Enable.
2. أسرع طريقة من غير كونسول: نداء واحد على REST بمفتاح الويب بتاع نفس المشروع:

```
POST https://identitytoolkit.googleapis.com/v1/accounts:signUp?key=<مفتاح الويب>
{"email":"owner@<اسم-المشروع>.local","password":"<باسورد قوي مولّد>","returnSecureToken":true}
```

الرد فيه `localId` وهو الـuid اللي بيتحط في القاعدة. الإيميل شكلي ومش محتاج صندوق بريد ولا تأكيد.

3. الباسورد ميتحطش في القاعدة ولا في الشات ولا في المستودع. مكانه `Script Properties` في Apps Script (أو ڤولت صاحب الحساب).
4. `idToken` صلاحيته ساعة. السكربت بيعمل `signInWithPassword` في كل نداء وياخد توكن جديد، أو يخزنه في `CacheService` ساعة كحد أقصى. ممنوع تحط توكن ثابت في القاعدة أو في الكود، لأن بعد ساعة كل حاجة هترجع `Permission denied`.
5. لو الحساب اتمسح أو الباسورد اتغير، القواعد لازم تتحدث بالـuid الجديد.

## ٣. السكربت: نسخة تقرا النتايج كمان

السكربت اللي زرار «انسخ الكل» بينسخه بيبعت الأوامر بس. النسخة اللي تحت زيادة عليها قراءة النتيجة بحساب المالك (`r=1`).

النسخة دي بتبعت أمر، وبترجّع نتيجة بأمر تاني. `Script Properties` المطلوبة:

| الاسم | القيمة |
| --- | --- |
| `FIREBASE_KEY` | مفتاح الويب بتاع المشروع |
| `OWNER_EMAIL` | إيميل حساب المالك |
| `OWNER_PASS` | باسورد حساب المالك |

الاستخدام:

- إرسال أمر: `.../exec?d=<devUid>&t=<الرمز ٦٤ حرف>&c=<نوع الأمر>&v=<JSON>`
- قراءة نتيجة: `.../exec?r=1&d=<devUid>&t=<الرمز>&id=<cmdId>` — ومن غير `id` بيرجّع آخر نتيجة.

```javascript
/**
 * مدير إنست — جسر أوامر ونتايج بنداء GET واحد.
 * يُنشر كتطبيق وِب: التنفيذ باسمي، الوصول: أي شخص.
 */
var DB = 'https://<project>-default-rtdb.firebaseio.com';
var IDP = 'https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword';

function doGet(e) {
  try {
    var p = (e && e.parameter) || {};
    var d = String(p.d || '').trim();
    var t = String(p.t || '').trim().toLowerCase();
    if (!/^[A-Za-z0-9]{20,40}$/.test(d)) return out('معرّف الجهاز غلط');
    if (!/^[0-9a-f]{64}$/.test(t)) return out('الرمز غلط');
    var hash = hex(Utilities.computeDigest(Utilities.DigestAlgorithm.SHA_256, t));
    var pub = getJson(DB + '/pub/' + d + '.json');
    if (!pub || pub.tokenHash !== hash) return out('الرمز مش مطابق للجهاز ده');
    if (String(p.r || '') === '1') return result(d, String(p.id || p.cmdId || '').trim());
    return command(d, hash, p);
  } catch (err) {
    return out('خطأ: ' + err);
  }
}

function command(d, hash, p) {
  var c = String(p.c || p.k || '').trim();
  var v = p.v ? String(p.v) : '{}';
  if (!/^[a-z_]{3,20}$/.test(c)) return out('نوع الأمر غلط');
  var params;
  try { params = JSON.parse(v); } catch (err) { return out('القيمة مش JSON صحيح'); }
  if (JSON.stringify(params).length > 2000) return out('القيمة طويلة');
  var id = '-cmd' + Utilities.getUuid().replace(/-/g, '').slice(0, 16);
  var now = Date.now();
  var res = UrlFetchApp.fetch(DB + '/cmd/' + d + '/' + id + '.json', {
    method: 'put',
    contentType: 'application/json',
    payload: JSON.stringify({
      type: c, pj: JSON.stringify(params), tokenHash: hash,
      createdAt: now, expiresAt: now + 600000
    }),
    muteHttpExceptions: true
  });
  if (res.getResponseCode() !== 200) return out('قاعدة البيانات رفضت: ' + res.getResponseCode());
  return out('تم. الأمر مستني موافقة صاحب الجهاز على شاشته. id=' + id);
}

function result(d, cmdId) {
  var token = ownerToken();
  if (!token) return out('حساب المالك مش مضبوط في Script Properties');
  var url = DB + '/res/' + d + (cmdId ? '/' + cmdId : '') + '.json?auth=' + encodeURIComponent(token);
  var r = UrlFetchApp.fetch(url, { muteHttpExceptions: true });
  var code = r.getResponseCode();
  if (code === 401 || code === 403) return out('مفيش صلاحية قراءة النتيجة (' + code + ')');
  if (code !== 200) return out('قاعدة البيانات رفضت: ' + code);
  var data;
  try { data = JSON.parse(r.getContentText() || 'null'); } catch (err) { data = null; }
  if (!data) return out('مفيش نتيجة لسه');
  if (!cmdId) {
    var best = null, bestAt = -1;
    for (var k in data) {
      var it = data[k] || {};
      var at = Number(it.decidedAt || it.createdAt || 0);
      if (at >= bestAt) { bestAt = at; best = it; best.id = k; }
    }
    if (!best) return out('مفيش نتيجة لسه');
    data = best;
  } else {
    data.id = cmdId;
  }
  return out(JSON.stringify(data));
}

function ownerToken() {
  var props = PropertiesService.getScriptProperties();
  var key = props.getProperty('FIREBASE_KEY');
  var email = props.getProperty('OWNER_EMAIL');
  var pass = props.getProperty('OWNER_PASS');
  if (!key || !email || !pass) return null;
  var r = UrlFetchApp.fetch(IDP + '?key=' + key, {
    method: 'post',
    contentType: 'application/json',
    payload: JSON.stringify({ email: email, password: pass, returnSecureToken: true }),
    muteHttpExceptions: true
  });
  if (r.getResponseCode() !== 200) return null;
  try { return JSON.parse(r.getContentText()).idToken || null; } catch (err) { return null; }
}

function getJson(url) {
  var r = UrlFetchApp.fetch(url, { muteHttpExceptions: true });
  if (r.getResponseCode() !== 200) return null;
  try { return JSON.parse(r.getContentText()); } catch (err) { return null; }
}

function hex(bytes) {
  var s = '';
  for (var i = 0; i < bytes.length; i++) {
    var b = (bytes[i] < 0 ? bytes[i] + 256 : bytes[i]).toString(16);
    s += (b.length === 1 ? '0' : '') + b;
  }
  return s;
}

function out(text) {
  return ContentService.createTextOutput(text).setMimeType(ContentService.MimeType.TEXT);
}
```

## ٤. عمليتي النشر: التحذير اللي كلّفنا وقت

Apps Script بيسيب النسخ القديمة شغالة. لو فيه أكتر من deployment، الرابط القديم بيفضل بكود قديم، وبيرفض الأوامر أو يتصرف بمنطق قديم، وإنت فاكر إنك عدّلت.

- بعد أي تعديل: Deploy ← Manage deployments ← New version، مش بس Save.
- خد الرابط اللي بيتحط في بلوك `MUDIRCFG` (`cmd=`) وتأكد إنه هو اللي شغال: ابعت أمر بسيط وشوف الرد المتوقع، مش بس إن الصفحة بترد.
- امسح النسخ القديمة أو حدّثها، وبلوك الجهاز لازم يتحدث بالرابط الجديد بعد أي نشر.
- الرابط اللي بيشتغل هو `/exec` مش `/dev`.

## ٥. أنواع الأوامر في 2.1.15

### تعديلات (٧) — كلها بتعرض شاشة تأكيد على الفون قبل التنفيذ

`delete_file`, `move_file`, `uninstall_app`, `set_brightness`, `set_screen_timeout`, `set_ringer`, `set_volume`

### قراءة وتحكم (٣٩)

`wifi`, `battery`, `storage`, `memory`, `network`, `internet`, `device`, `apps`, `app_info`, `browsers`, `perms_report`, `storage_full`, `big_files`, `files_list`, `write_file`, `apps_storage`, `ring_phone`, `app_log`, `open_app`, `ui_control`, `ui_plan`, `ui_act`, `ui_read`, `ui_tap`, `ui_type`, `ui_scroll`, `ui_back`, `ui_screenshot`, `ui_close`, `browser_open`, `browser_fill_login`, `browser_save_login`, `browser_read`, `browser_click`, `browser_type`, `browser_scroll`, `browser_screenshot`, `browser_back`, `browser_close`

### الجلسات: الموافقة الواحدة اللي بتفتح ١٠ دقايق

- **جلسة متصفح:** الموافقة على `browser_open` (أو `browser_fill_login`) بتفتح جلسة ١٠ دقايق، وأي أمر `browser_*` تاني بيتنفذ تلقائي من غير موافقة جديدة. بتنتهي بعد ١٠ دقايق، أو بـ `browser_close`، أو لو المستخدم قفل النافذة، أو خمول دقيقتين في النافذة العائمة.
- **جلسة تحكم في تطبيق:** الموافقة على `open_app` أو `ui_control` بتفتح جلسة ١٠ دقايق + خمول ٥ دقايق، وأوامر `ui_read/ui_tap/ui_type/ui_scroll/ui_back/ui_screenshot/ui_close` بتمشي لوحدها. بتنتهي بخروج المستخدم من التطبيق المسموح، أو فصل خدمة الوصول، أو الإيقاف من الفقاعة.
- **`ui_plan`:** موافقة واحدة على الخطة، وكل خطوة بتتنفذ لما المستخدم يدوس «تنفيذ».

### دفعة أوامر بموافقة واحدة (`batch`) — من 2.1.17

بدل ما تبعت عشر أوامر وكل واحد محتاج موافقة، تبعت أمر واحد نوعه `batch` والـ`params` فيه الخطوات:

```json
{
  "title": "تنظيف وتقرير",
  "steps": [
    { "type": "storage_full" },
    { "type": "big_files", "params": { "limit": 10 } },
    { "type": "battery" }
  ]
}
```

- أقصى عدد خطوات: **١٢**، وكل خطوة `type` لازم يكون من الأنواع المدعومة (ومش `batch` نفسه). أي خطوة غلط بترفض الطلب كله قبل أي تنفيذ.
- على الفون بتظهر شاشة «موافقة على عدة عمليات» فيها الخطوات مرقّمة وكلها متعلّم عليها، مع بيانات كل خطوة مختصرة. فيه تلات أزرار: «تنفيذ الكل»، «تنفيذ المحدد» (اللي سايب عليه علامة)، «رفض الكل».
- التنفيذ بالترتيب. لو خطوة فشلت، الباقي بيكمل، والخطأ بيتسجل في نتيجتها.
- النتيجة في `/res/<devUid>/<cmdId>/batch`:

```json
{
  "steps": [
    { "n": 1, "type": "storage_full", "ok": true, "result": { } },
    { "n": 2, "type": "big_files", "ok": true, "result": { } },
    { "n": 3, "type": "battery", "skipped": true }
  ],
  "done": 2,
  "failed": 0,
  "skipped": 1
}
```

- الموافقة الواحدة دي هي الموافقة على كل الخطوات المختارة، فمفيش تأكيد تاني لكل خطوة تغيير.
- من السكربت: `.../exec?d=<devUid>&t=<الرمز>&c=batch&v=<الـJSON>` — خلي بالك السكربت بيرفض `v` أطول من ٢٠٠٠ حرف، فاختصر الخطوات (مثلًا شيل `params` اللي مش لازم).
- لو الجلسة مش شغالة وأمر تفاعلي وصل: بيرجع `no_active_session: send browser_open first` (أو `ui_control first`) ومش بيتنفذ.
- الجلسة في ذاكرة التطبيق: قفل التطبيق أو إعادة تشغيل الفون بينهيها.
- من 2.1.16 كل نتيجة بتتكتب في `/res` ومعاها `type` بتاع الأمر، فاللي بيقرا النتايج يعرف نوع كل أمر من غير ما يقرا `/cmd`.

## ٦. احتياطات الإعداد على حساب جديد

- **التحقق بخطوتين (2FA):** لو حساب جوجل عليه 2FA، إنشاء المشروع أو تفعيل خدمات Firebase بيقف لحد ما صاحب الحساب يأكد من تليفونه. مش حاجة تتخطى، لازم صاحب الحساب موجود.
- **المنطقة (region):** مش لازم تكون قريبة من المستخدم. المهم إن رابط القاعدة اللي بيتحط في البلوك يطابق اللي في الكونسول.
- **صيغة الرابط:** `https://<project>-default-rtdb.firebaseio.com` أو `https://<project>-default-rtdb.<region>.firebasedatabase.app`. التطبيق من 2.1.13 بيقبل الاتنين.
- **مفتاح الويب:** من نفس المشروع، و Email/Password مفعّل، وقاعدة Realtime Database موجودة.
- **بارامتر نوع الأمر في السكربت هو `k`** (والتطبيق بيقبل `c` كمان). لو بعت `c` لسكربت بيقرا `k` بس، الرد «نوع الأمر غلط».
- **`res` مش بيخزن نوع الأمر:** النوع موجود في `/cmd` والجهاز هو اللي بيقراه. فلو عايز تربط النتيجة بنوعها، سجّل النوع عندك ساعة الإرسال (السكربت بيرجع `cmdId`).
- **`accounts:signUp` بجسم فاضي بيرجع `ADMIN_ONLY_OPERATION`** وده مش معناه إن الميزة مقفولة: لازم إيميل وباسورد.
- **النتايج في وضع الكود نص صريح**، فمتحطهاش في عقدة عامة. لو عايز نتايج مشفّرة دايمًا، لازم تشفير على مفتاح المالك في وضع الكود كمان (تحت التنفيذ).

## ٧. أخطاء شائعة ومعناها

| الرسالة | المعنى | الحل |
| --- | --- | --- |
| `Permission denied` على `/res` | مفيش حساب مالك مطابق، أو التوكن منتهي | ضيف uid المالك للقاعدة، وجدّد الـidToken |
| `الرمز مش مطابق للجهاز` | `/pub/<devUid>` فاضي أو `tokenHash` مختلف | تأكد إن الجهاز مربوط فعلًا وإن `devUid` صح |
| `قاعدة البيانات رفضت: 401` | السكربت مش مسجل دخول أو القاعدة مقفولة | راجع Script Properties والقواعد |
| `مفيش صلاحية قراءة النتيجة (401/403)` | حساب المالك مش موجود في شرط `res` | حدّث القاعدة بالuid الصح |
| `ADMIN_ONLY_OPERATION` | `signUp` بجسم فاضي أو المزوّد مقفول | ابعت إيميل وباسورد، وفعّل Email/Password |
| `EMAIL_EXISTS` | الحساب موجود بباسورد مش عند الجهاز | التطبيق بيعمل هوية جهاز جديدة، ويعيد الربط بكود جديد |
| `no_active_session` | أمر تفاعلي من غير جلسة | ابعت `browser_open` أو `ui_control` الأول |
