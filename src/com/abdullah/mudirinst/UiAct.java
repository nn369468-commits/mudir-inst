package com.abdullah.mudirinst;

import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes.dex */
public final class UiAct {
    static final int MAX_STEPS = 8;

    UiAct() {
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* JADX WARN: Removed duplicated region for block: B:25:0x00fc  */
    /* JADX WARN: Removed duplicated region for block: B:28:0x0106  */
    /* JADX WARN: Removed duplicated region for block: B:31:0x0111 A[LOOP:0: B:7:0x0024->B:31:0x0111, LOOP_END] */
    /* JADX WARN: Removed duplicated region for block: B:32:0x0115 A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:37:0x012e A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:42:0x00fe  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static org.json.JSONObject run(org.json.JSONObject r18) throws java.lang.Exception {
        JSONArray optJSONArray = r18.optJSONArray("acts");
        if (optJSONArray == null) {
            optJSONArray = r18.optJSONArray("steps");
        }
        if (optJSONArray == null || optJSONArray.length() == 0) {
            throw new IllegalArgumentException("params.acts required");
        }
        if (optJSONArray.length() > MAX_STEPS) {
            throw new IllegalArgumentException("max " + MAX_STEPS + " acts");
        }
        String str = UiSess.pkg;
        JSONArray jSONArray = new JSONArray();
        int i = 0;
        String str2 = null;
        for (int i2 = 0; i2 < optJSONArray.length(); i2++) {
            JSONObject jSONObject = optJSONArray.getJSONObject(i2);
            JSONObject jSONObject2 = new JSONObject();
            jSONObject2.put("n", i2 + 1);
            jSONObject2.put("do", jSONObject.optString("do"));
            String str3 = null;
            try {
                if ("read".equals(jSONObject.optString("do"))) {
                    jSONObject2.put("result", UiService.exec("ui_read", new JSONObject()));
                } else {
                    str3 = UiPlan.step(Api.ctx(), str, jSONObject);
                }
            } catch (Exception e) {
                str3 = e.getMessage() == null ? String.valueOf(e) : e.getMessage();
            }
            if (str3 == null) {
                jSONObject2.put("ok", true);
                i++;
            } else {
                jSONObject2.put("ok", false);
                jSONObject2.put("error", str3);
                str2 = "الحركة " + (i2 + 1) + ": " + str3;
            }
            jSONArray.put(jSONObject2);
            if (str2 != null) {
                break;
            }
        }
        JSONObject jSONObject3 = new JSONObject();
        jSONObject3.put("acts", jSONArray);
        jSONObject3.put("done", i);
        jSONObject3.put("total", optJSONArray.length());
        if (str2 != null) {
            jSONObject3.put("stopped", str2);
        }
        return jSONObject3;
    }

    static JSONObject compact(JSONObject jSONObject) throws Exception {
        JSONObject jSONObject2 = new JSONObject();
        jSONObject2.put("package", jSONObject.optString("package"));
        String optString = jSONObject.optString("text", "");
        if (optString.length() > 500) {
            optString = optString.substring(0, 500);
        }
        jSONObject2.put("text", optString);
        JSONArray optJSONArray = jSONObject.optJSONArray("elements");
        JSONArray jSONArray = new JSONArray();
        if (optJSONArray != null) {
            for (int i = 0; i < optJSONArray.length() && jSONArray.length() < 40; i++) {
                JSONObject jSONObject3 = optJSONArray.getJSONObject(i);
                String optString2 = jSONObject3.optString("text", "");
                String optString3 = jSONObject3.optString("desc", "");
                String optString4 = jSONObject3.optString("id", "");
                if ((!optString2.isEmpty() || !optString3.isEmpty() || !optString4.isEmpty()) && (jSONObject3.optBoolean("clickable") || jSONObject3.has("editable") || !optString2.isEmpty() || !optString3.isEmpty())) {
                    JSONObject jSONObject4 = new JSONObject();
                    jSONObject4.put("ref", jSONObject3.optString("ref"));
                    if (!optString2.isEmpty()) {
                        if (optString2.length() > 40) {
                            optString2 = optString2.substring(0, 40);
                        }
                        jSONObject4.put("t", optString2);
                    }
                    if (!optString3.isEmpty()) {
                        if (optString3.length() > 40) {
                            optString3 = optString3.substring(0, 40);
                        }
                        jSONObject4.put("d", optString3);
                    }
                    if (!optString4.isEmpty()) {
                        jSONObject4.put("id", optString4);
                    }
                    jSONArray.put(jSONObject4);
                }
            }
        }
        jSONObject2.put("elements", jSONArray);
        return jSONObject2;
    }
}
