package com.abdullah.mudirinst;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class OpenAppActivity extends Activity {
    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        final String stringExtra = getIntent().getStringExtra("id");
        if (stringExtra == null) {
            finish();
        } else {
            final Context applicationContext = getApplicationContext();
            new Thread(new Runnable() { // from class: com.abdullah.mudirinst.OpenAppActivity$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    OpenAppActivity.this.m62lambda$onCreate$1$comabdullahmudirinstOpenAppActivity(applicationContext, stringExtra);
                }
            }).start();
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$1$com-abdullah-mudirinst-OpenAppActivity, reason: not valid java name */
    public /* synthetic */ void m62lambda$onCreate$1$comabdullahmudirinstOpenAppActivity(final Context context, String str) {
        String result;
        try {
            result = run(context, str);
        } catch (Exception e) {
            result = "خطأ: " + e.getMessage();
        }
        final String str2 = result;
        new Handler(Looper.getMainLooper()).post(new Runnable() { // from class: com.abdullah.mudirinst.OpenAppActivity$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                OpenAppActivity.this.m61lambda$onCreate$0$comabdullahmudirinstOpenAppActivity(context, str2);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$0$com-abdullah-mudirinst-OpenAppActivity, reason: not valid java name */
    public /* synthetic */ void m61lambda$onCreate$0$comabdullahmudirinstOpenAppActivity(Context context, String str) {
        Toast.makeText(context, str, 1).show();
        finish();
    }

    String run(Context context, String str) throws Exception {
        String str2;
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
        if (System.currentTimeMillis() > task.optLong("expiresAt", 0L)) {
            Tasks.set(str, "status", "\"expired\"");
            return "انتهت مهلة المهمة";
        }
        String optString = task.optString("type");
        boolean equals = "ui_control".equals(optString);
        if (!equals && !"open_app".equals(optString)) {
            return "نوع غير متوقع";
        }
        String optString2 = task.optJSONObject("params").optString("package");
        Tasks.set(str, "decidedAt", String.valueOf(System.currentTimeMillis()));
        String blockedReason = Policy.blockedReason(optString2);
        if (blockedReason == null && !Policy.allowed(context).contains(optString2)) {
            blockedReason = "not_in_allowlist";
        }
        if (blockedReason != null) {
            Browser.fail(str, blockedReason);
            return "التطبيق غير مسموح: " + blockedReason;
        }
        if (equals && !UiService.enabled()) {
            Browser.fail(str, "accessibility_not_enabled");
            return "فعّل خدمة إمكانية الوصول أولًا";
        }
        if (equals && !FloatBrowser.canShow(context)) {
            Browser.fail(str, "overlay_permission_needed");
            return "فعّل العرض فوق التطبيقات أولًا";
        }
        Tasks.set(str, "status", "\"approved\"");
        Intent launchIntentForPackage = context.getPackageManager().getLaunchIntentForPackage(optString2);
        if (launchIntentForPackage == null) {
            Browser.fail(str, "app_not_installed_or_no_launcher");
            return "التطبيق غير موجود";
        }
        try {
            str2 = String.valueOf(context.getPackageManager().getApplicationLabel(context.getPackageManager().getApplicationInfo(optString2, 0)));
        } catch (Exception unused) {
            str2 = optString2;
        }
        launchIntentForPackage.addFlags(268435456);
        if (equals) {
            UiSess.start(context, optString2, str2);
        }
        startActivity(launchIntentForPackage);
        JSONObject jSONObject = new JSONObject();
        jSONObject.put(equals ? "controlling" : "opened", true);
        if (equals) {
            jSONObject.put("session_minutes", 10);
        }
        jSONObject.put("package", optString2);
        jSONObject.put("label", str2);
        Tasks.setType(str, optString);
        Tasks.set(str, "result", jSONObject.toString());
        Tasks.set(str, "status", "\"done\"");
        return "تم فتح " + str2;
    }
}
