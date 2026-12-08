package com.abdullah.mudirinst;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.telephony.TelephonyManager;
import android.util.Base64;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.interfaces.ECPublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Locale;
import org.json.JSONObject;

/** كود الربط (٦ أرقام، ١٠ دقايق، استخدام واحد) وربط الجهاز بمفتاح إنست العام. */
final class Pair {
    static final long TTL = 600000L;
    static final String KEY_PREFIX = "MRKEY-";
    static final String CODE_PREFIX = "MRCODE-";

    private Pair() {
    }

    static String code(Context context) {
        return context.getSharedPreferences(Dev.PREFS, 0).getString("code", "");
    }

    static long codeAt(Context context) {
        return context.getSharedPreferences(Dev.PREFS, 0).getLong("codeAt", 0L);
    }

    static boolean codeLive(Context context) {
        return !code(context).isEmpty() && System.currentTimeMillis() < codeAt(context) + TTL;
    }

    static String newCode(Context context) throws Exception {
        Dev.ensure(context);
        String previous = code(context);
        if (!previous.isEmpty()) {
            try {
                Net.del(context, "/pair/" + previous);
            } catch (Exception ignored) {
            }
        }
        String devUid = Auth.uid(context);
        for (int attempt = 0; attempt < 8; attempt++) {
            String candidate = String.format(Locale.US, "%06d", new SecureRandom().nextInt(1000000));
            try {
                String existing = Net.get(context, "/pair/" + candidate).trim();
                if (!existing.isEmpty() && !"null".equals(existing)) {
                    continue;
                }
            } catch (Exception e) {
                SessLog.add(context, "قراءة الكود قبل الكتابة فشلت، هنكتب على طول: " + e.getMessage());
            }
            long now = System.currentTimeMillis();
            String pairToken = hex32() + hex32();
            JSONObject o = new JSONObject();
            o.put("devUid", devUid);
            o.put("deviceId", Dev.id(context));
            o.put("pub", Dev.pub());
            o.put("model", Build.MODEL);
            o.put("createdAt", now);
            o.put("expiresAt", now + TTL);
            o.put("used", false);
            o.put("sig", Dev.sign(devUid + "\n" + Dev.id(context) + "\n" + candidate));
            try {
                Net.put(context, "/pair/" + candidate, o.toString());
            } catch (Exception e) {
                SessLog.add(context, "كتابة كود الربط فشلت: " + e.getMessage());
                continue;
            }
            String devFp = "";
            try {
                devFp = fingerprint(Dev.pub());
            } catch (Exception ignored) {
            }
            context.getSharedPreferences(Dev.PREFS, 0).edit()
                    .putString("code", candidate)
                    .putLong("codeAt", now)
                    .putString("pairToken", pairToken)
                    .putString("devUid", devUid)
                    .putString("devFp", devFp)
                    .apply();
            return candidate;
        }
        throw new Exception("مفيش كود متاح، جرّب تاني");
    }

    /** الرسالة الجاهزة اللي بتتبعت لإنست على واتساب. */
    static String msg(Context context) {
        String code = code(context);
        if (code.isEmpty()) {
            code = "------";
        }
        String token = pairToken(context);
        String devUid = context.getSharedPreferences(Dev.PREFS, 0).getString("devUid", "");
        String devFp = context.getSharedPreferences(Dev.PREFS, 0).getString("devFp", "");
        return "أنا صاحب الحساب ده، وانت إنستي. اربط التطبيق اللي على جهازي بحسابي.\n\n"
                + "الخطوات على حسابي، بالترتيب:\n"
                + "1. اعمل مشروع Firebase جديد على الخطة المجانية (Spark)، ومتفعّلش الفاتورة.\n"
                + "2. من Authentication فعّل Email/Password.\n"
                + "3. من Realtime Database اعمل قاعدة جديدة، اختار منطقة قريبة، وانسخ رابط القاعدة اللي شكله https://...firebasedatabase.app\n"
                + "4. من تبويب Rules امسح اللي موجود، والصق القواعد اللي جاية من زرار «انسخ القواعد»، واتأكد إنها فيها cmd و pub و res و pair و link و owners، وبعدها اضغط Publish.\n"
                + "5. اعمل مشروع Apps Script جديد، والصق الكود من زرار «انسخ السكربت»، واتأكد إن أول سطر فيه رابط قاعدتك من خطوة 3.\n"
                + "6. من Deploy اعمل New deployment واختار Web app: التنفيذ باسمي، والوصول: أي شخص. اعمل Authorize، وانسخ الرابط اللي بينتهي بـ /exec.\n"
                + "7. ابعتلي بلوك الإعدادات اللي تحت، وأنا هحطه في نفس الشاشة.\n\n"
                + "MUDIRCFG\n"
                + "db=https://<اسم-المشروع>-default-rtdb.<المنطقة>.firebasedatabase.app\n"
                + "key=<مفتاح الويب من Project settings ثم General ثم Web API key>\n"
                + "cmd=https://script.google.com/macros/s/<DEPLOYMENT_ID>/exec\n"
                + "dev=" + devUid + "\n"
                + "fp=" + devFp + "\n\n"
                + "قبل ما تبعت: اضغط «موافقة» الأول، وبعدها ابعت الرسالة، ومتضغطش «كود جديد» بعد «موافقة».\n\n"
                + "الكود: " + code + "\n"
                + (token.isEmpty() ? "" : "رمز الربط: " + CODE_PREFIX + token + "\n")
                + (devUid.isEmpty() ? "" : "معرّف الجهاز: " + devUid + "\n")
                + (devFp.isEmpty() ? "" : "بصمة الجهاز: " + devFp);
    }

    /** بيطلّع المفتاح من السطر اللي المستخدم لزقه. */
    static String normalize(String line) throws Exception {
        if (line == null) {
            throw new Exception("مفيش مفتاح");
        }
        String text = line.replace("\u200f", "").replace("\u200e", "").trim();
        int at = text.indexOf(KEY_PREFIX);
        if (at < 0) {
            throw new Exception("السطر لازم يحتوي " + KEY_PREFIX);
        }
        String body = text.substring(at + KEY_PREFIX.length());
        int end = body.indexOf('\n');
        if (end >= 0) {
            body = body.substring(0, end);
        }
        body = body.replaceAll("\\s+", "");
        if (body.isEmpty()) {
            throw new Exception("المفتاح فاضي");
        }
        return body;
    }

    /** يتحقق إنه مفتاح EC P-256 صالح، ويرجع بصمة قصيرة يقارنها المستخدم. */
    static String checkKey(String pubB64) throws Exception {
        PublicKey key = KeyFactory.getInstance("EC")
                .generatePublic(new X509EncodedKeySpec(Base64.decode(pubB64, 2)));
        if (!(key instanceof ECPublicKey)) {
            throw new Exception("المفتاح مش مفتاح EC");
        }
        if (((ECPublicKey) key).getParams().getCurve().getField().getFieldSize() != 256) {
            throw new Exception("المفتاح لازم يكون P-256");
        }
        return fingerprint(pubB64);
    }

    static String fingerprint(String pubB64) throws Exception {
        byte[] hash = MessageDigest.getInstance("SHA-256").digest(Base64.decode(pubB64, 2));
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            sb.append(String.format(Locale.US, "%02X", hash[i]));
        }
        return sb.toString();
    }

    /** الربط الفعلي: الجهاز بيكتب مساره هو بس. */
    static void acceptKey(Context context, String line) throws Exception {
        boolean byCode = line == null || line.trim().isEmpty();
        String pub;
        String fp;
        String mode;
        String salt = "";
        if (byCode) {
            String token = tokenPart(context);
            pub = Dev.pub();
            fp = fingerprint(pub);
            mode = "code";
            salt = token.substring(32, 64);
        } else {
            pub = normalize(line);
            fp = checkKey(pub);
            mode = "key";
        }
        String devUid = Auth.uid(context);
        long now = System.currentTimeMillis();
        String app = appVersion(context);
        JSONObject link = new JSONObject();
        link.put("devUid", devUid);
        link.put("deviceId", Dev.id(context));
        link.put("key", pub);
        link.put("keyFp", fp);
        link.put("mode", mode);
        if (!salt.isEmpty()) {
            link.put("salt", salt);
            link.put("tokenHash", tokenHash(context));
        }
        link.put("model", Build.MODEL);
        link.put("app", app);
        link.put("linkedAt", now);
        String phone = phone(context);
        if (!phone.isEmpty()) {
            link.put("phone", phone);
        }
        Net.put(context, "/link/" + devUid, link.toString());
        JSONObject dev = new JSONObject();
        dev.put("devUid", devUid);
        dev.put("key", pub);
        dev.put("model", Build.MODEL);
        dev.put("app", app);
        dev.put("linkedAt", now);
        dev.put("lastSeen", now);
        Net.put(context, "/owners/" + fp + "/devices/" + devUid, dev.toString());
        // عقدة عامة للقراءة بس: هاش الرمز والموديل، من غير أي سر تاني.
        // الجسر بيقراها عشان يتأكد إن الرمز بتاع الجهاز ده. لو القاعدة القديمة مش فيها القاعدة دي،
        // الربط بيكمل عادي ومش بنوقف عشانها.
        try {
            JSONObject pubNode = new JSONObject();
            pubNode.put("devUid", devUid);
            pubNode.put("mode", mode);
            pubNode.put("model", Build.MODEL);
            pubNode.put("app", app);
            if ("code".equals(mode)) {
                pubNode.put("tokenHash", tokenHash(context));
            }
            Net.put(context, "/pub/" + devUid, pubNode.toString());
        } catch (Exception e) {
            SessLog.add(context, "عقدة /pub مش مكتوبة (القواعد مش متظبطة)، الربط كمل: " + e.getMessage());
        }
        String current = code(context);
        if (!current.isEmpty()) {
            try {
                Net.patch(context, "/pair/" + current, "{\"used\":true}");
            } catch (Exception ignored) {
            }
        }
        context.getSharedPreferences(Dev.PREFS, 0).edit()
                .putString("ownerPub", byCode ? "" : pub)
                .putString("keyFp", fp)
                .putString("linkMode", mode)
                .putLong("linkedAt", now)
                .apply();
        SessLog.add(context, byCode ? "تم الربط بالكود، بصمة الجهاز " + fp : "تم الربط بمفتاح إنست " + fp);
    }

    static boolean linked(Context context) {
        return !ownerPub(context).isEmpty() || "code".equals(linkMode(context));
    }

    /** وضع الربط: key لمفتاح إنست، code للربط بالرمز. */
    static String linkMode(Context context) {
        return context.getSharedPreferences(Dev.PREFS, 0).getString("linkMode", "");
    }

    static boolean keyMode(Context context) {
        return !ownerPub(context).isEmpty();
    }

    static String pairToken(Context context) {
        return context.getSharedPreferences(Dev.PREFS, 0).getString("pairToken", "");
    }

    /** هاش الرمز: هو اللي بيتقارن بيه كل أمر في وضع الربط بالكود. */
    static String tokenHash(Context context) {
        String t = pairToken(context);
        if (t.isEmpty()) {
            return "";
        }
        try {
            byte[] d = MessageDigest.getInstance("SHA-256").digest(t.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : d) {
                sb.append(String.format(Locale.US, "%02x", b & 255));
            }
            return sb.toString();
        } catch (Exception e) {
            return "";
        }
    }

    private static String tokenPart(Context context) throws Exception {
        String t = pairToken(context);
        if (t.length() < 64) {
            throw new Exception("مفيش رمز ربط على الجهاز، اضغط «كود جديد» الأول");
        }
        return t;
    }

    /** مفتاح توقيع الأوامر في وضع الربط بالكود. */
    static String cmdSecret(Context context) throws Exception {
        String t = tokenPart(context);
        String material = "mudir-cmd-1|" + t.substring(0, 32) + "|" + t.substring(32, 64) + "|" + Auth.uid(context);
        return hex(MessageDigest.getInstance("SHA-256").digest(material.getBytes(StandardCharsets.UTF_8)));
    }

    /** مفتاح تشفير النتايج في وضع الربط بالكود. */
    static byte[] resKey(Context context) throws Exception {
        String t = tokenPart(context);
        String material = "mudir-res-1|" + t.substring(0, 32) + "|" + t.substring(32, 64) + "|" + Auth.uid(context);
        return MessageDigest.getInstance("SHA-256").digest(material.getBytes(StandardCharsets.UTF_8));
    }

    private static String hex(byte[] data) {
        StringBuilder sb = new StringBuilder();
        for (byte b : data) {
            sb.append(String.format(Locale.US, "%02x", b & 255));
        }
        return sb.toString();
    }

    private static String hex32() {
        byte[] r = new byte[16];
        new SecureRandom().nextBytes(r);
        return hex(r);
    }

    static String ownerPub(Context context) {
        return context.getSharedPreferences(Dev.PREFS, 0).getString("ownerPub", "");
    }

    static String keyFp(Context context) {
        return context.getSharedPreferences(Dev.PREFS, 0).getString("keyFp", "");
    }

    static void unpair(Context context) throws Exception {
        String fp = keyFp(context);
        // الفك المحلي الأول ومهما كان حال الشبكة أو الدخول: الجهاز لازم يتفك من عند صاحبه.
        context.getSharedPreferences(Dev.PREFS, 0).edit()
                .remove("ownerPub").remove("keyFp").remove("linkedAt")
                .remove("ownerId").remove("ownerName").remove("accountPub")
                .remove("linkMode").remove("pairToken").remove("done")
                .putString("code", "").putLong("codeAt", 0L).apply();
        Tasks.setEnabled(context, false);
        WatcherService.stop(context);
        SessLog.add(context, "تم فك ربط الجهاز محليًا");
        // وبعدها مسح عقد السيرفر: أفضل مجهود، وفشله بيتسجل ومش بيرجّع الربط.
        try {
            String devUid = Auth.uid(context);
            try {
                Net.del(context, "/link/" + devUid);
            } catch (Exception ignored) {
            }
            try {
                Net.del(context, "/cmd/" + devUid);
            } catch (Exception ignored) {
            }
            try {
                Net.del(context, "/pub/" + devUid);
            } catch (Exception ignored) {
            }
            try {
                Net.del(context, "/res/" + devUid);
            } catch (Exception ignored) {
            }
            if (!fp.isEmpty()) {
                try {
                    Net.del(context, "/owners/" + fp + "/devices/" + devUid);
                } catch (Exception ignored) {
                }
            }
            SessLog.add(context, "تم مسح ربط الجهاز من السيرفر");
        } catch (Exception e) {
            SessLog.add(context, "مسح الربط من السيرفر ما تمش (الجهاز اتفك محليًا): " + e.getMessage());
        }
    }

    /** ربط النسخة القديمة (حساب مالك) بيتشال، والمستخدم يعمل ربط جديد بمفتاح إنست. */
    static void migrate(Context context) {
        try {
            SharedPreferences p = context.getSharedPreferences(Dev.PREFS, 0);
            if (!p.getString("ownerId", "").isEmpty() && p.getString("ownerPub", "").isEmpty()) {
                p.edit().remove("ownerId").remove("ownerName").remove("accountPub").apply();
                Tasks.setEnabled(context, false);
                WatcherService.stop(context);
                SessLog.add(context, "الربط القديم اتلغى، لازم ربط جديد بمفتاح إنست");
                final String devUid = Auth.uid(context);
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            Net.del(Api.ctx(), "/link/" + devUid);
                        } catch (Exception ignored) {
                        }
                    }
                }).start();
            }
        } catch (Exception ignored) {
        }
    }

    static void heartbeat(Context context) {
        try {
            String devUid = Auth.uid(context);
            String app = appVersion(context);
            JSONObject dev = new JSONObject();
            dev.put("devUid", devUid);
            dev.put("deviceId", Dev.id(context));
            dev.put("pub", Dev.pub());
            dev.put("model", Build.MODEL);
            dev.put("app", app);
            dev.put("lastSeen", System.currentTimeMillis());
            if (!context.getSharedPreferences(Dev.PREFS, 0).contains("devCreated")) {
                dev.put("createdAt", System.currentTimeMillis());
                context.getSharedPreferences(Dev.PREFS, 0).edit().putBoolean("devCreated", true).apply();
            }
            Net.patch(context, "/dev/" + devUid, dev.toString());
            String fp = keyFp(context);
            if (!fp.isEmpty()) {
                Net.patch(context, "/owners/" + fp + "/devices/" + devUid,
                        "{\"lastSeen\":" + System.currentTimeMillis() + ",\"app\":" + JSONObject.quote(app) + "}");
            }
        } catch (Exception ignored) {
        }
    }

    private static String appVersion(Context context) {
        try {
            return context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName;
        } catch (Exception e) {
            return "";
        }
    }

    private static String phone(Context context) {
        try {
            TelephonyManager tm = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
            String number = tm == null ? null : tm.getLine1Number();
            return number == null ? "" : number.trim();
        } catch (Exception e) {
            return "";
        }
    }
}
