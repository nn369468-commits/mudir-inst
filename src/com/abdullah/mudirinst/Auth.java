package com.abdullah.mudirinst;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import org.json.JSONObject;

/** حساب Firebase خاص بالجهاز نفسه — مش مفتاح مشترك. */
final class Auth {
    private static String idToken;
    private static String refresh;
    private static String uid;
    private static long expiresAt;

    private Auth() {
    }

    static synchronized void forget() {
        idToken = null;
        expiresAt = 0L;
        uid = null;
    }

    static synchronized String token(Context context) throws Exception {
        if (!Cfg.ready(context)) {
            throw new IllegalStateException("مافيش باكند متظبط. افتح «الباكند» وحط رابط قاعدة البيانات والمفتاح.");
        }
        long now = System.currentTimeMillis();
        if (idToken != null && now < expiresAt - 120000L) {
            return idToken;
        }
        SharedPreferences p = context.getSharedPreferences(Dev.PREFS, 0);
        String rt = p.getString("rt", "");
        if (!rt.isEmpty()) {
            try {
                JSONObject r = post("https://securetoken.googleapis.com/v1/token?key=" + Cfg.key(context),
                        "grant_type=refresh_token&refresh_token=" + rt, "application/x-www-form-urlencoded");
                accept(r, "id_token", "refresh_token", "expires_in");
                return idToken;
            } catch (Exception e) {
                p.edit().putString("rt", "").apply();
            }
        }
        Dev.ensure(context);
        try {
            return signIn(context);
        } catch (Exception signInFailed) {
            try {
                return signUp(context);
            } catch (Exception signUpFailed) {
                String reason = String.valueOf(signUpFailed.getMessage());
                if (reason.contains("EMAIL_EXISTS")) {
                    // الحساب القديم موجود بباسورد مش عندنا: هوية جهاز جديدة، والربط القديم بيتشال عشان يعيد الربط.
                    Dev.renew(context);
                    String fresh;
                    try {
                        fresh = signUp(context);
                    } catch (Exception again) {
                        throw new IllegalStateException("تعذر إنشاء حساب الجهاز على الباكند بعد تجديد الهوية. راجع إعدادات الباكند وحاول تاني.");
                    }
                    Pair.unpair(context);
                    return fresh;
                }
                throw new IllegalStateException("تعذر تسجيل دخول الجهاز بالباكند: " + arabicReason(reason));
            }
        }
    }

    private static String signIn(Context context) throws Exception {
        JSONObject r = post("https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=" + Cfg.key(context),
                body(Dev.email(context), Dev.password(context), false), "application/json");
        accept(r, "idToken", "refreshToken", "expiresIn");
        return idToken;
    }

    private static String signUp(Context context) throws Exception {
        JSONObject r = post("https://identitytoolkit.googleapis.com/v1/accounts:signUp?key=" + Cfg.key(context),
                body(Dev.email(context), Dev.password(context), true), "application/json");
        accept(r, "idToken", "refreshToken", "expiresIn");
        return idToken;
    }

    /** رسالة عربية مفهومة بدل نص جوجل الخام. */
    private static String arabicReason(String raw) {
        if (raw.contains("PASSWORD_LOGIN_DISABLED") || raw.contains("OPERATION_NOT_ALLOWED")) {
            return "تسجيل الدخول بالإيميل والباسورد مقفول على المشروع، فعّله من Firebase Authentication.";
        }
        if (raw.contains("API_KEY_INVALID") || raw.contains("API key not valid")) {
            return "مفتاح الويب غلط أو مش بتاع نفس المشروع.";
        }
        if (raw.contains("PERMISSION_DENIED")) {
            return "القاعدة رافضة الوصول. راجع قواعد Realtime Database.";
        }
        if (raw.contains("EMAIL_EXISTS")) {
            return "حساب الجهاز موجود بالفعل.";
        }
        if (raw.contains("WEAK_PASSWORD")) {
            return "باسورد الحساب ضعيف.";
        }
        return "خطأ من الخدمة، راجع إعدادات الباكند.";
    }

    static synchronized String uid(Context context) throws Exception {
        token(context);
        return uid;
    }

    private static String body(String email, String password, boolean signUp) throws Exception {
        JSONObject o = new JSONObject();
        o.put("email", email);
        o.put("password", password);
        o.put("returnSecureToken", true);
        return o.toString();
    }

    private static void accept(JSONObject r, String tokenKey, String refreshKey, String expKey) throws Exception {
        idToken = r.getString(tokenKey);
        refresh = r.getString(refreshKey);
        expiresAt = System.currentTimeMillis() + (Long.parseLong(r.getString(expKey)) * 1000L);
        uid = parseUid(idToken);
        if (uid == null || uid.isEmpty()) {
            throw new IOException("no uid in token");
        }
    }

    static synchronized void save(Context context) {
        if (refresh != null) {
            try {
                context.getSharedPreferences(Dev.PREFS, 0).edit().putString("rt", Dev.seal(refresh)).apply();
            } catch (Exception ignored) {
            }
        }
    }

    static synchronized void load(Context context) {
        try {
            String v = context.getSharedPreferences(Dev.PREFS, 0).getString("rt", "");
            if (refresh == null && !v.isEmpty()) {
                refresh = Dev.open(v);
            }
        } catch (Exception ignored) {
        }
    }

    private static String parseUid(String jwt) {
        try {
            String[] parts = jwt.split("\\.");
            String json = new String(Base64.decode(parts[1], Base64.URL_SAFE | Base64.NO_WRAP | Base64.NO_PADDING), StandardCharsets.UTF_8);
            JSONObject o = new JSONObject(json);
            String v = o.optString("user_id");
            return v.isEmpty() ? o.optString("sub") : v;
        } catch (Exception e) {
            return null;
        }
    }

    private static JSONObject post(String url, String body, String type) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(15000);
        c.setReadTimeout(20000);
        c.setRequestMethod("POST");
        c.setDoOutput(true);
        c.setRequestProperty("Content-Type", type);
        OutputStream out = c.getOutputStream();
        try {
            out.write(body.getBytes(StandardCharsets.UTF_8));
        } finally {
            out.close();
        }
        int code = c.getResponseCode();
        String text = read(code >= 400 ? c.getErrorStream() : c.getInputStream());
        if (code >= 400) {
            throw new IOException("auth " + code + " " + text);
        }
        return new JSONObject(text);
    }

    static String read(InputStream in) throws IOException {
        if (in == null) {
            return "";
        }
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) > 0) {
            bos.write(buf, 0, n);
        }
        in.close();
        return bos.toString("UTF-8");
    }
}
