package com.abdullah.mudirinst;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONObject;

/* إعدادات الاتصال: الافتراضي مثبت في الكود، والمستخدم يقدر يحط باكند بتاعه في وقت التشغيل.
   من غير بلوك مفيش أي تغيير، والقيم الافتراضية تفضل هي المستخدمة. */
final class Cfg {
    /* مفيش قيم افتراضية: الباكند بيتبعت وقت التشغيل من شاشة «إعدادات الباكند». */
    static final String DB_DEFAULT = "";
    static final String KEY_DEFAULT = "";
    static final String DOMAIN = "dev.mudirinst.app";
    private static final String PREFS = "cfg";

    private Cfg() {
    }

    private static SharedPreferences p(Context c) {
        return c.getSharedPreferences(PREFS, 0);
    }

    static String db(Context c) {
        String v = p(c).getString("db", "");
        return v.isEmpty() ? DB_DEFAULT : v;
    }

    static String key(Context c) {
        String v = p(c).getString("key", "");
        return v.isEmpty() ? KEY_DEFAULT : v;
    }

    static String cmd(Context c) {
        return p(c).getString("cmd", "");
    }

    /** uid حساب المالك، بيتحط جوه نص القواعد اللي بيتنسخ. */
    static String ownerUid(Context c) {
        return p(c).getString("owner", "");
    }

    static void setOwnerUid(Context c, String uid) {
        p(c).edit().putString("owner", uid == null ? "" : uid.trim()).apply();
    }

    /** هل الباكند متظبط؟ من غيره مفيش اتصال ولا أوامر. */
    static boolean ready(Context c) {
        String d = db(c);
        String k = key(c);
        return d != null && !d.isEmpty() && k != null && !k.isEmpty();
    }

    static boolean custom(Context c) {
        return !p(c).getString("db", "").isEmpty();
    }

    /** صورة كاملة للإعدادات الحالية، عشان الرجوع يرجّع كل حاجة زي ما كانت. */
    static JSONObject snapshot(Context c) {
        JSONObject o = new JSONObject();
        try {
            o.put("db", p(c).getString("db", ""));
            o.put("key", p(c).getString("key", ""));
            o.put("cmd", p(c).getString("cmd", ""));
            o.put("rt", c.getSharedPreferences(Dev.PREFS, 0).getString("rt", ""));
        } catch (Exception ignored) {
        }
        return o;
    }

    /** بيكتب الإعدادات الجديدة وبيصفّر جلسة الدخول، ومش بيتنادى غير بعد نجاح التحقق. */
    static void write(Context c, JSONObject cfg) {
        p(c).edit()
                .putString("db", cfg.optString("db"))
                .putString("key", cfg.optString("key"))
                .putString("cmd", cfg.optString("cmd"))
                .apply();
        c.getSharedPreferences(Dev.PREFS, 0).edit().putString("rt", "").apply();
        Auth.forget();
    }

    static void savePrev(Context c, JSONObject prev) {
        p(c).edit().putString("prev", prev == null ? "" : prev.toString()).apply();
    }

    static JSONObject prev(Context c) {
        try {
            String s = p(c).getString("prev", "");
            return s.isEmpty() ? null : new JSONObject(s);
        } catch (Exception e) {
            return null;
        }
    }

    /** رجوع كامل: نفس القاعدة والمفتاح والجلسة القديمة. */
    static void restore(Context c, JSONObject prev) {
        if (prev == null) {
            return;
        }
        p(c).edit()
                .putString("db", prev.optString("db"))
                .putString("key", prev.optString("key"))
                .putString("cmd", prev.optString("cmd"))
                .apply();
        c.getSharedPreferences(Dev.PREFS, 0).edit().putString("rt", prev.optString("rt", "")).apply();
        Auth.forget();
    }
}
