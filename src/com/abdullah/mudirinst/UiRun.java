package com.abdullah.mudirinst;

import org.json.JSONObject;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes.dex */
public final class UiRun {
    UiRun() {
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void auto(String str, JSONObject jSONObject) {
        String optString = jSONObject.optString("type");
        try {
            if ("\"pending\"".equals(Api.status(Api.ctx(), str))) {
                if (System.currentTimeMillis() > jSONObject.optLong("expiresAt", 0L)) {
                    Tasks.set(str, "status", "\"expired\"");
                    return;
                }
                if (!UiSess.active()) {
                    Browser.fail(str, "no_active_session: send ui_control first");
                    return;
                }
                Tasks.set(str, "decidedAt", String.valueOf(System.currentTimeMillis()));
                Tasks.set(str, "status", "\"approved\"");
                if (optString.equals("ui_close")) {
                    JSONObject jSONObject2 = new JSONObject();
                    jSONObject2.put("closed", true);
                    Tasks.setType(str, optString);
                    Tasks.set(str, "result", jSONObject2.toString());
                    Tasks.set(str, "status", "\"done\"");
                    UiSess.end("أغلقتها مهمة إغلاق");
                    return;
                }
                JSONObject exec = UiService.exec(optString, jSONObject.optJSONObject("params") == null ? new JSONObject() : jSONObject.optJSONObject("params"));
                UiSess.action(optString, true, null);
                Tasks.setType(str, optString);
                Tasks.set(str, "result", exec.toString());
                Tasks.set(str, "status", "\"done\"");
            }
        } catch (Exception e) {
            String message = e.getMessage();
            String str2 = String.valueOf(e);
            if (message != null) {
                str2 = e.getMessage();
            }
            String valueOf = String.valueOf(str2);
            UiSess.action(optString, false, valueOf);
            try {
                Browser.fail(str, valueOf);
            } catch (Exception unused) {
            }
        }
    }
}
