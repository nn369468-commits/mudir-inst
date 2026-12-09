package com.abdullah.mudirinst;

import android.content.Context;
import android.content.Intent;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes.dex */
public final class UiPlan {
    static final int MAX_STEPS = 12;
    static volatile String cur = "";

    UiPlan() {
    }

    /* JADX WARN: Failed to find 'out' block for switch in B:17:0x0051. Please report as an issue. */
    static void validate(Context context, JSONObject jSONObject) throws Exception {
        String optString = jSONObject.optString("package", "");
        if (optString.isEmpty()) {
            throw new IllegalArgumentException("params.package required");
        }
        if (Policy.blockedReason(optString) != null) {
            throw new IllegalArgumentException("blocked_category");
        }
        if (!Policy.allowed(context).contains(optString)) {
            throw new IllegalArgumentException("not_in_allowlist: " + optString);
        }
        JSONArray optJSONArray = jSONObject.optJSONArray("steps");
        if (optJSONArray == null || optJSONArray.length() == 0) {
            throw new IllegalArgumentException("params.steps required");
        }
        if (optJSONArray.length() > MAX_STEPS) {
            throw new IllegalArgumentException("max 12 steps");
        }
        int i = 0;
        while (i < optJSONArray.length()) {
            JSONObject jSONObject2 = optJSONArray.getJSONObject(i);
            String optString2 = jSONObject2.optString("do", "");
            i++;
            optString2.hashCode();
            char c = 65535;
            switch (optString2.hashCode()) {
                case -907680051:
                    if (optString2.equals("scroll")) {
                        c = 0;
                        break;
                    }
                    break;
                case 114595:
                    if (optString2.equals("tap")) {
                        c = 1;
                        break;
                    }
                    break;
                case 3015911:
                    if (optString2.equals("back")) {
                        c = 2;
                        break;
                    }
                    break;
                case 3575610:
                    if (optString2.equals("type")) {
                        c = 3;
                        break;
                    }
                    break;
                case 3641717:
                    if (optString2.equals("wait")) {
                        c = 4;
                        break;
                    }
                    break;
                case 404989574:
                    if (optString2.equals("assert_text")) {
                        c = 5;
                        break;
                    }
                    break;
                case 1247789783:
                    if (optString2.equals("send_via")) {
                        c = 6;
                        break;
                    }
                    break;
            }
            switch (c) {
                case 0:
                case 2:
                    break;
                case 1:
                    if (!jSONObject2.has("text") && !jSONObject2.has("desc") && !jSONObject2.has("id") && !jSONObject2.has("point")) {
                        throw new IllegalArgumentException("step " + i + ": tap needs text|desc|id|point");
                    }
                    String optString3 = jSONObject2.optString("fallback", "");
                    if (optString3.isEmpty()) {
                        continue;
                    } else {
                        if (Policy.blockedReason(optString3) != null) {
                            throw new IllegalArgumentException("step " + i + ": fallback blocked");
                        }
                        if (!Policy.allowed(context).contains(optString3)) {
                            throw new IllegalArgumentException("step " + i + ": fallback not_in_allowlist: " + optString3);
                        }
                        break;
                    }
                case 3:
                    if (!jSONObject2.has("text")) {
                        throw new IllegalArgumentException("step " + i + ": type needs text");
                    }
                    break;
                case 4:
                    int optInt = jSONObject2.optInt("seconds", 0);
                    if (optInt >= 1 && optInt <= 10) {
                        break;
                    } else {
                        throw new IllegalArgumentException("step " + i + ": wait seconds 1..10");
                    }
                case 5:
                    if (!jSONObject2.optString("text", "").isEmpty()) {
                        break;
                    } else {
                        throw new IllegalArgumentException("step " + i + ": assert_text needs text");
                    }
                case 6:
                    String optString4 = jSONObject2.optString("package", "");
                    if (optString4.isEmpty() || jSONObject2.optString("to", "").isEmpty()) {
                        throw new IllegalArgumentException("step " + i + ": send_via needs package + to");
                    }
                    if (Policy.blockedReason(optString4) != null) {
                        throw new IllegalArgumentException("step " + i + ": share target blocked");
                    }
                    if (!Policy.allowed(context).contains(optString4)) {
                        throw new IllegalArgumentException("step " + i + ": share target not in allowlist");
                    }
                    break;
                default:
                    throw new IllegalArgumentException("step " + i + ": unknown do: " + optString2);
            }
        }
    }

    static String labelOf(Context context, String str) {
        try {
            return String.valueOf(context.getPackageManager().getApplicationLabel(context.getPackageManager().getApplicationInfo(str, 0)));
        } catch (Exception unused) {
            return str;
        }
    }

    static String matcherAr(JSONObject jSONObject) {
        if (jSONObject.has("text")) {
            return "«" + jSONObject.optString("text") + "»";
        }
        if (jSONObject.has("desc")) {
            return "زر «" + jSONObject.optString("desc") + "»";
        }
        if (jSONObject.has("id")) {
            return "عنصر " + jSONObject.optString("id");
        }
        return "النقطة " + jSONObject.optString("point");
    }

    static String stepAr(Context context, JSONObject jSONObject) {
        String str;
        String optString = jSONObject.optString("do");
        optString.hashCode();
        char c = 65535;
        switch (optString.hashCode()) {
            case -907680051:
                if (optString.equals("scroll")) {
                    c = 0;
                    break;
                }
                break;
            case 114595:
                if (optString.equals("tap")) {
                    c = 1;
                    break;
                }
                break;
            case 3015911:
                if (optString.equals("back")) {
                    c = 2;
                    break;
                }
                break;
            case 3575610:
                if (optString.equals("type")) {
                    c = 3;
                    break;
                }
                break;
            case 3641717:
                if (optString.equals("wait")) {
                    c = 4;
                    break;
                }
                break;
            case 404989574:
                if (optString.equals("assert_text")) {
                    c = 5;
                    break;
                }
                break;
            case 1247789783:
                if (optString.equals("send_via")) {
                    c = 6;
                    break;
                }
                break;
        }
        String str2 = "";
        switch (c) {
            case 0:
                return "up".equals(jSONObject.optString("direction")) ? "تمرير لأعلى" : "تمرير لأسفل";
            case 1:
                StringBuilder sb = new StringBuilder("ضغط على ");
                sb.append(matcherAr(jSONObject));
                if (!jSONObject.optString("fallback", "").isEmpty()) {
                    str2 = " (إن لم يوجد: التبديل مرة واحدة إلى «" + labelOf(context, jSONObject.optString("fallback")) + "» وتجربة نفس الخطوة)";
                }
                sb.append(str2);
                return sb.toString();
            case 2:
                return "رجوع";
            case 3:
                StringBuilder sb2 = new StringBuilder("كتابة «");
                sb2.append(jSONObject.optString("text"));
                sb2.append("»");
                if (jSONObject.has("into")) {
                    str = " في حقل «" + jSONObject.optString("into") + "»";
                } else {
                    str = " في الحقل المفتوح";
                }
                sb2.append(str);
                return sb2.toString();
            case 4:
                return "انتظار " + jSONObject.optInt("seconds") + " ثانية";
            case 5:
                return "التأكد أن الشاشة تحتوي «" + jSONObject.optString("text") + "»";
            case 6:
                StringBuilder sb3 = new StringBuilder("إرسال المحتوى المحدد عبر «");
                sb3.append(labelOf(context, jSONObject.optString("package")));
                sb3.append("» إلى «");
                sb3.append(jSONObject.optString("to"));
                sb3.append("»");
                if (!jSONObject.optString("caption", "").isEmpty()) {
                    str2 = " مع النص: «" + jSONObject.optString("caption") + "»";
                }
                sb3.append(str2);
                sb3.append(" — لن يُرسَل شيء إلا إذا ظهر الاسم مطابقًا تمامًا");
                return sb3.toString();
            default:
                return jSONObject.optString("do");
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static String describe(Context context, JSONObject jSONObject) throws Exception {
        validate(context, jSONObject);
        StringBuilder sb = new StringBuilder("خطة داخل تطبيق «");
        sb.append(labelOf(context, jSONObject.optString("package")));
        sb.append("» (جلسة 10 دقائق تُغلق عند النهاية).\nستُنفَّذ هذه الخطوات فقط وبالترتيب، وأي شاشة غير متوقعة توقف الخطة فورًا:\n");
        JSONArray jSONArray = jSONObject.getJSONArray("steps");
        int i = 0;
        while (i < jSONArray.length()) {
            sb.append("\n");
            int i2 = i + 1;
            sb.append(i2);
            sb.append(". ");
            sb.append(stepAr(context, jSONArray.getJSONObject(i)));
            i = i2;
        }
        return sb.toString();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* JADX WARN: Code restructure failed: missing block: B:23:0x0081, code lost:
    
        r12 = "الخطوة " + r4 + ": " + r9;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static org.json.JSONObject run(android.content.Context r12, org.json.JSONObject r13) throws java.lang.Exception {
        validate(r12, r13);
        String optString = r13.optString("package", "");
        String labelOf = labelOf(r12, optString);
        if (!UiService.enabled()) {
            throw new IllegalStateException("accessibility_not_enabled");
        }
        Intent launchIntentForPackage = r12.getPackageManager().getLaunchIntentForPackage(optString);
        if (launchIntentForPackage == null) {
            throw new IllegalStateException("app_not_installed_or_no_launcher");
        }
        UiSess.start(r12, optString, labelOf);
        launchIntentForPackage.addFlags(268435456);
        r12.startActivity(launchIntentForPackage);
        Thread.sleep(2500L);
        JSONArray optJSONArray = r13.getJSONArray("steps");
        JSONArray jSONArray = new JSONArray();
        int i = 0;
        String str = null;
        for (int i2 = 0; i2 < optJSONArray.length(); i2++) {
            JSONObject jSONObject = optJSONArray.getJSONObject(i2);
            JSONObject jSONObject2 = new JSONObject();
            jSONObject2.put("n", i2 + 1);
            jSONObject2.put("do", jSONObject.optString("do"));
            String step = null;
            try {
                step = step(r12, optString, jSONObject);
            } catch (Exception e) {
                step = e.getMessage() == null ? String.valueOf(e) : e.getMessage();
            }
            if (step == null) {
                jSONObject2.put("ok", true);
                i++;
                jSONArray.put(jSONObject2);
                Thread.sleep(300L);
            } else {
                jSONObject2.put("ok", false);
                jSONObject2.put("error", step);
                jSONArray.put(jSONObject2);
                str = "الخطوة " + (i2 + 1) + ": " + step;
                break;
            }
        }
        JSONObject jSONObject3 = new JSONObject();
        jSONObject3.put("steps", jSONArray);
        jSONObject3.put("done", i);
        jSONObject3.put("total", optJSONArray.length());
        jSONObject3.put("package", optString);
        jSONObject3.put("label", labelOf);
        if (str != null) {
            jSONObject3.put("stopped", str);
        }
        UiSess.end(str == null ? "" : "خطة متوقفة");
        SessLog.add(r12, "خطة " + labelOf + ": " + i + "/" + optJSONArray.length() + (str == null ? " نجحت" : " — " + str));
        return jSONObject3;
    }

    static String step(Context context, String str, JSONObject jSONObject) {
        char c;
        String guardForeground;
        try {
            String optString = jSONObject.optString("do");
            if (!"wait".equals(optString) && !"send_via".equals(optString) && ((!"tap".equals(optString) || jSONObject.optString("fallback", "").isEmpty()) && (guardForeground = guardForeground(str)) != null)) {
                return guardForeground;
            }
            switch (optString.hashCode()) {
                case -907680051:
                    if (optString.equals("scroll")) {
                        c = 2;
                        break;
                    }
                    c = 65535;
                    break;
                case 114595:
                    if (optString.equals("tap")) {
                        c = 3;
                        break;
                    }
                    c = 65535;
                    break;
                case 3015911:
                    if (optString.equals("back")) {
                        c = 1;
                        break;
                    }
                    c = 65535;
                    break;
                case 3575610:
                    if (optString.equals("type")) {
                        c = 4;
                        break;
                    }
                    c = 65535;
                    break;
                case 3641717:
                    if (optString.equals("wait")) {
                        c = 0;
                        break;
                    }
                    c = 65535;
                    break;
                case 404989574:
                    if (optString.equals("assert_text")) {
                        c = 5;
                        break;
                    }
                    c = 65535;
                    break;
                case 1247789783:
                    if (optString.equals("send_via")) {
                        c = 6;
                        break;
                    }
                    c = 65535;
                    break;
                default:
                    c = 65535;
                    break;
            }
            switch (c) {
                case 0:
                    Thread.sleep(jSONObject.optInt("seconds") * 1000);
                    return null;
                case 1:
                    UiService.exec("ui_back", new JSONObject());
                    Thread.sleep(1000L);
                    return null;
                case 2:
                    UiService.exec("ui_scroll", jSONObject);
                    Thread.sleep(1000L);
                    return null;
                case 3:
                    return tapWithFallback(context, jSONObject);
                case 4:
                    return typeStep(jSONObject);
                case 5:
                    return assertStep(jSONObject);
                case 6:
                    return sendVia(context, jSONObject);
                default:
                    return "unknown step";
            }
        } catch (Exception e) {
            String message = e.getMessage();
            String str2 = String.valueOf(e);
            if (message != null) {
                str2 = e.getMessage();
            }
            return String.valueOf(str2);
        }
    }

    static String guardForeground(String str) throws Exception {
        long currentTimeMillis = System.currentTimeMillis() + 6000;
        while (System.currentTimeMillis() < currentTimeMillis) {
            String foregroundPkg = UiService.foregroundPkg();
            if (str.equals(foregroundPkg)) {
                return null;
            }
            if (foregroundPkg != null && !foregroundPkg.equals(UiSess.pkg) && !foregroundPkg.equals("com.abdullah.mudirinst")) {
                return "شاشة غير متوقعة: " + foregroundPkg;
            }
            Thread.sleep(500L);
        }
        return null;
    }

    static String tapWithFallback(Context context, JSONObject jSONObject) throws Exception {
        Intent launchIntentForPackage;
        String tapStep = tapStep(jSONObject);
        String optString = jSONObject.optString("fallback", "");
        if (tapStep == null || optString.isEmpty() || optString.equals(cur) || Policy.blockedReason(optString) != null || !Policy.allowed(context).contains(optString) || (launchIntentForPackage = context.getPackageManager().getLaunchIntentForPackage(optString)) == null) {
            return tapStep;
        }
        SessLog.add(context, "تبديل داخل الخطة: " + labelOf(context, cur) + " ← " + labelOf(context, optString));
        UiSess.pkg = optString;
        UiSess.label = labelOf(context, optString);
        cur = optString;
        launchIntentForPackage.addFlags(268435456);
        context.startActivity(launchIntentForPackage);
        Thread.sleep(2500L);
        String tapStep2 = tapStep(jSONObject);
        if (tapStep2 == null) {
            return null;
        }
        return tapStep + " | بعد التبديل إلى «" + labelOf(context, optString) + "»: " + tapStep2;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static String tapStep(JSONObject jSONObject) throws Exception {
        if (jSONObject.has("point")) {
            JSONArray jSONArray = jSONObject.getJSONArray("point");
            JSONObject jSONObject2 = new JSONObject();
            jSONObject2.put("x", jSONArray.getInt(0));
            jSONObject2.put("y", jSONArray.getInt(1));
            UiService.exec("ui_tap", jSONObject2);
            Thread.sleep(1200L);
            return null;
        }
        for (int i = 0; i < 4; i++) {
            try {
                JSONObject jSONObject3 = new JSONObject();
                if (jSONObject.has("text")) {
                    jSONObject3.put("text", jSONObject.getString("text"));
                }
                if (jSONObject.has("desc")) {
                    jSONObject3.put("desc", jSONObject.getString("desc"));
                }
                if (jSONObject.has("id")) {
                    jSONObject3.put("id", jSONObject.getString("id"));
                }
                UiService.exec("ui_tap", jSONObject3);
                Thread.sleep(1200L);
                return null;
            } catch (Exception unused) {
                Thread.sleep(2000L);
            }
        }
        return "لم أجد العنصر: " + matcherAr(jSONObject);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static String typeStep(JSONObject jSONObject) throws Exception {
        JSONObject jSONObject2 = new JSONObject();
        jSONObject2.put("text", jSONObject.getString("text"));
        if (jSONObject.has("into")) {
            jSONObject2.put("into", jSONObject.getString("into"));
        }
        UiService.exec("ui_type", jSONObject2);
        Thread.sleep(800L);
        return null;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static String assertStep(JSONObject jSONObject) throws Exception {
        String lowerCase = jSONObject.getString("text").toLowerCase();
        for (int i = 0; i < 4; i++) {
            if (UiService.exec("ui_read", new JSONObject()).optString("text", "").toLowerCase().contains(lowerCase)) {
                return null;
            }
            Thread.sleep(2000L);
        }
        return "الشاشة لا تحتوي «" + jSONObject.getString("text") + "»";
    }

    static String sendVia(Context context, JSONObject jSONObject) throws Exception {
        String string = jSONObject.getString("package");
        String string2 = jSONObject.getString("to");
        String labelOf = labelOf(context, string);
        UiSess.extra.add("android");
        UiSess.extra.add("com.android.systemui");
        UiSess.extra.add(string);
        try {
            long currentTimeMillis = System.currentTimeMillis() + 10000;
            boolean z = false;
            boolean z2 = false;
            while (true) {
                boolean z3 = true;
                if (System.currentTimeMillis() >= currentTimeMillis || z2) {
                    break;
                }
                if (jSONObject.optString("app_text", "").length() > 0) {
                    z2 = UiService.planTap(jSONObject.optString("app_text"), false);
                }
                if (!z2) {
                    if (!UiService.planTap(labelOf, false) && !UiService.planTap("WhatsApp", false) && !UiService.planTap(string, false)) {
                        z3 = false;
                    }
                    z2 = z3;
                }
                if (!z2) {
                    Thread.sleep(1500L);
                }
            }
            if (!z2) {
                return "لم أجد «" + labelOf + "» في قائمة المشاركة — لم يُرسَل شيء [" + UiService.planTexts() + "]";
            }
            Thread.sleep(2500L);
            long currentTimeMillis2 = System.currentTimeMillis() + 12000;
            while (System.currentTimeMillis() < currentTimeMillis2 && !z) {
                z = UiService.planTap(string2, true);
                if (!z) {
                    Thread.sleep(1500L);
                }
            }
            if (!z) {
                return "لم أجد جهة الاتصال «" + string2 + "» — لم يُرسَل شيء [" + UiService.planTexts() + "]";
            }
            Thread.sleep(2000L);
            if (!UiService.planScreenHas(string2)) {
                return "اسم الجهة على الشاشة غير مطابق — لم يُرسَل شيء";
            }
            if (jSONObject.optString("caption", "").length() > 0) {
                if (!UiService.planType(jSONObject.optString("caption"))) {
                    return "لم أستطع كتابة النص المرافق — لم يُرسَل شيء";
                }
                Thread.sleep(800L);
            }
            if (!UiService.planTapSend()) {
                return "لم أجد زر الإرسال — لم يُرسَل شيء";
            }
            Thread.sleep(1500L);
            UiSess.extra.clear();
            return null;
        } finally {
            UiSess.extra.clear();
        }
    }
}
