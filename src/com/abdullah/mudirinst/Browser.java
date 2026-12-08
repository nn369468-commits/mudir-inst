package com.abdullah.mudirinst;

import android.content.Context;
import com.abdullah.mudirinst.Sess;
import java.net.URI;
import org.json.JSONObject;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes.dex */
public final class Browser {
    Browser() {
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static boolean urlAllowed(String str) {
        try {
            URI uri = new URI(str);
            String scheme = uri.getScheme();
            String host = uri.getHost();
            if (scheme != null && host != null) {
                if (scheme.equalsIgnoreCase("https")) {
                    return true;
                }
                if (scheme.equalsIgnoreCase("http")) {
                    return privateHost(host);
                }
                return false;
            }
        } catch (Exception unused) {
        }
        return false;
    }

    static boolean privateHost(String str) {
        int i;
        int i2;
        String[] split = str.split("\\.");
        if (split.length != 4) {
            return false;
        }
        int[] iArr = new int[4];
        for (int k = 0; k < 4; k++) {
            try {
                int parseInt = Integer.parseInt(split[k]);
                if (parseInt < 0 || parseInt > 255) {
                    return false;
                }
                iArr[k] = parseInt;
            } catch (NumberFormatException unused) {
                return false;
            }
        }
        int i3 = iArr[0];
        return i3 == 10 || (i3 == 192 && iArr[1] == 168) || (i3 == 172 && (i2 = iArr[1]) >= 16 && i2 <= 31);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static boolean isBrowser(String str) {
        return str != null && str.startsWith("browser_");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void autoRun(String str, JSONObject jSONObject) {
        String optString = jSONObject.optString("type");
        try {
            if ("\"pending\"".equals(Api.status(Api.ctx(), str))) {
                if (System.currentTimeMillis() > jSONObject.optLong("expiresAt", 0L)) {
                    Tasks.set(str, "status", "\"expired\"");
                    return;
                }
                Sess.Host host = Sess.act;
                if (Sess.active() && host != null) {
                    Tasks.set(str, "decidedAt", String.valueOf(System.currentTimeMillis()));
                    Tasks.set(str, "status", "\"approved\"");
                    if (optString.equals("browser_close")) {
                        JSONObject jSONObject2 = new JSONObject();
                        jSONObject2.put("closed", true);
                        Tasks.setType(str, optString);
                        Tasks.set(str, "result", jSONObject2.toString());
                        Tasks.set(str, "status", "\"done\"");
                        Sess.end("أغلقتها مهمة إغلاق");
                        return;
                    }
                    JSONObject exec = host.exec(optString, jSONObject.optJSONObject("params") == null ? new JSONObject() : jSONObject.optJSONObject("params"));
                    SessLog.add(optString + " نجح");
                    Tasks.setType(str, optString);
                    Tasks.set(str, "result", exec.toString());
                    Tasks.set(str, "status", "\"done\"");
                    return;
                }
                fail(str, "no_active_session");
            }
        } catch (Exception e) {
            SessLog.add(optString + " فشل");
            try {
                fail(str, String.valueOf(e));
            } catch (Exception unused) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void fail(String str, String str2) throws Exception {
        Tasks.set(str, "error", JSONObject.quote(str2));
        Tasks.set(str, "status", "\"error\"");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static String approveOpen(Context context, String str) {
        String str2 = "browser_fill_login";
        try {
            if (!Tasks.enabled(context)) {
                return "الاستماع متوقف";
            }
            JSONObject task = Api.task(str);
            if (task == null) {
                return "المهمة غير موجودة أو غير موقّعة";
            }
            if (!Tasks.pending(task)) {
                return "المهمة لم تعد بانتظار القرار";
            }
            String optString = task.optString("type");
            boolean equals = "browser_fill_login".equals(optString);
            if (!equals && !"browser_open".equals(optString)) {
                return "نوع غير متوقع";
            }
            JSONObject jSONObject = task.optJSONObject("params") == null ? new JSONObject() : task.optJSONObject("params");
            if (equals) {
                String origin = LoginStore.origin(jSONObject.optString("site"));
                if (origin == null) {
                    fail(str, "site must be https or a private http address");
                    return "موقع غير مسموح";
                }
                if (!LoginStore.has(context, origin)) {
                    Tasks.set(str, "decidedAt", String.valueOf(System.currentTimeMillis()));
                    fail(str, "no_saved_login_for_this_site");
                    return "لا يوجد دخول محفوظ لهذا الموقع";
                }

            }
            if (System.currentTimeMillis() > task.optLong("expiresAt", 0L)) {
                Tasks.set(str, "status", "\"expired\"");
                return "انتهت مهلة المهمة";
            }
            Sess.start();
            for (int i = 0; Sess.act == null && i < 50; i++) {
                Thread.sleep(100L);
            }
            Tasks.set(str, "decidedAt", String.valueOf(System.currentTimeMillis()));
            Tasks.set(str, "status", "\"approved\"");
            Sess.Host host = Sess.act;
            if (host == null) {
                fail(str, "browser screen not available");
                return "تعذر فتح المتصفح";
            }
            if (!equals) {
                str2 = "browser_open";
            }
            JSONObject exec = host.exec(str2, jSONObject);
            exec.put("session_minutes", 10);
            StringBuilder sb = new StringBuilder();
            sb.append("بدأت جلسة متصفح");
            sb.append(equals ? " (تعبئة دخول محفوظ)" : ": " + jSONObject.optString("url"));
            SessLog.add(context, sb.toString());
            Tasks.setType(str, str2);
            Tasks.set(str, "result", exec.toString());
            Tasks.set(str, "status", "\"done\"");
            return null;
        } catch (Exception e) {
            try {
                fail(str, String.valueOf(e));
            } catch (Exception unused) {
            }
            Sess.end();
            return "فشل: " + e.getMessage();
        }
    }
}
