package com.abdullah.mudirinst;

import android.app.Activity;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class ConfirmActivity extends Activity {
    static final int BG = -16777216;
    static final int GREEN = -14498466;
    static final int MUTED = -6579301;
    static final int RED = -1096636;
    static final int S1 = -15198184;
    static final int S2 = -14211289;
    static final int TXT = -1;
    LinearLayout box;
    Button go;
    final Handler h = new Handler(Looper.getMainLooper());
    String id;
    TextView msg;

    int dp(int i) {
        return Math.round(i * getResources().getDisplayMetrics().density);
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        String stringExtra = getIntent().getStringExtra("id");
        this.id = stringExtra;
        if (stringExtra == null) {
            finish();
            return;
        }
        getWindow().setBackgroundDrawable(new ColorDrawable(BG));
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(20), dp(24), dp(20), dp(20));
        Typeface createFromAsset;
        Typeface createFromAsset2;
        try {
            createFromAsset = Typeface.createFromAsset(getAssets(), "Tajawal-Bold.ttf");
            createFromAsset2 = Typeface.createFromAsset(getAssets(), "Tajawal-Medium.ttf");
        } catch (Throwable e) {
            createFromAsset = Typeface.DEFAULT_BOLD;
            createFromAsset2 = Typeface.DEFAULT;
        }
        TextView textView = new TextView(this);
        textView.setText("تأكيد مهمة تغيير");
        textView.setTextColor(TXT);
        textView.setTextSize(22.0f);
        textView.setTypeface(createFromAsset);
        textView.setLayoutDirection(1);
        linearLayout.addView(textView);
        TextView textView2 = new TextView(this);
        this.msg = textView2;
        textView2.setTextColor(MUTED);
        this.msg.setTextSize(15.0f);
        this.msg.setTypeface(createFromAsset2);
        this.msg.setText("جاري تحميل التفاصيل...");
        this.msg.setLayoutDirection(1);
        this.msg.setPadding(0, dp(16), 0, dp(16));
        ScrollView scrollView = new ScrollView(this);
        scrollView.addView(this.msg);
        linearLayout.addView(scrollView, new LinearLayout.LayoutParams(TXT, 0, 1.0f));
        LinearLayout linearLayout2 = new LinearLayout(this);
        this.box = linearLayout2;
        linearLayout2.setOrientation(0);
        this.box.setGravity(17);
        Button btn = btn("تنفيذ", RED, createFromAsset);
        this.go = btn;
        btn.setEnabled(false);
        this.go.setOnClickListener(new View.OnClickListener() { // from class: com.abdullah.mudirinst.ConfirmActivity$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                ConfirmActivity.this.m12lambda$onCreate$0$comabdullahmudirinstConfirmActivity(view);
            }
        });
        Button btn2 = btn("إلغاء", S2, createFromAsset);
        btn2.setOnClickListener(new View.OnClickListener() { // from class: com.abdullah.mudirinst.ConfirmActivity$$ExternalSyntheticLambda3
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                ConfirmActivity.this.m13lambda$onCreate$1$comabdullahmudirinstConfirmActivity(view);
            }
        });
        this.box.addView(btn2, new LinearLayout.LayoutParams(0, dp(52), 1.0f));
        this.box.addView(this.go, new LinearLayout.LayoutParams(0, dp(52), 1.0f));
        ((LinearLayout.LayoutParams) this.go.getLayoutParams()).setMarginStart(dp(10));
        linearLayout.addView(this.box);
        setContentView(linearLayout);
        load();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$0$com-abdullah-mudirinst-ConfirmActivity, reason: not valid java name */
    public /* synthetic */ void m12lambda$onCreate$0$comabdullahmudirinstConfirmActivity(View view) {
        execute();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$1$com-abdullah-mudirinst-ConfirmActivity, reason: not valid java name */
    public /* synthetic */ void m13lambda$onCreate$1$comabdullahmudirinstConfirmActivity(View view) {
        reject();
    }

    Button btn(String str, int i, Typeface typeface) {
        Button button = new Button(this);
        button.setText(str);
        button.setTextColor(TXT);
        button.setTextSize(16.0f);
        button.setTypeface(typeface);
        button.setAllCaps(false);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(i);
        gradientDrawable.setCornerRadius(dp(14));
        button.setBackground(gradientDrawable);
        return button;
    }

    void load() {
        final Context applicationContext = getApplicationContext();
        new Thread(new Runnable() { // from class: com.abdullah.mudirinst.ConfirmActivity$$ExternalSyntheticLambda4
            @Override // java.lang.Runnable
            public final void run() {
                ConfirmActivity.this.m11lambda$load$3$comabdullahmudirinstConfirmActivity(applicationContext);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$load$3$com-abdullah-mudirinst-ConfirmActivity, reason: not valid java name */
    public /* synthetic */ void m11lambda$load$3$comabdullahmudirinstConfirmActivity(final Context context) {
        String text;
        boolean ok;
        try {
            JSONObject task = Api.task(this.id);
            if (task == null) {
                throw new IllegalStateException("المهمة غير موجودة أو غير موقّعة");
            }
            if (!Tasks.pending(task)) {
                throw new IllegalStateException("المهمة لم تعد بانتظار القرار");
            }
            if (System.currentTimeMillis() > task.optLong("expiresAt", 0L)) {
                throw new IllegalStateException("انتهت مهلة المهمة");
            }
            String type = task.optString("type");
            if (!Mutation.isMutation(type) && !"ui_plan".equals(type)) {
                throw new IllegalStateException("نوع غير متوقع");
            }
            JSONObject params = task.optJSONObject("params") == null ? new JSONObject() : task.optJSONObject("params");
            String owner = task.optString("accountName");
            if (owner.isEmpty()) {
                owner = Pair.keyMode(context) ? "مفتاح إنست (بصمة " + Pair.keyFp(context) + ")" : "ربط بالكود (بصمة الجهاز " + Pair.keyFp(context) + ")";
            }
            text = (owner.isEmpty() ? "" : "من حساب: " + owner + "\n\n") + Collector.label(type) + "\n\n" + ("ui_plan".equals(type) ? UiPlan.describe(context, params) : Mutation.detail(context, type, params));
            ok = true;
        } catch (Exception e) {
            text = "لا يمكن تنفيذ المهمة:\n" + e.getMessage();
            ok = false;
        }
        final String fText = text;
        final boolean fOk = ok;
        this.h.post(new Runnable() {
            @Override // java.lang.Runnable
            public void run() {
                ConfirmActivity.this.m10lambda$load$2$comabdullahmudirinstConfirmActivity(fText, fOk);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$load$2$com-abdullah-mudirinst-ConfirmActivity, reason: not valid java name */
    public /* synthetic */ void m10lambda$load$2$comabdullahmudirinstConfirmActivity(String str, boolean z) {
        this.msg.setText(str);
        this.msg.setTextColor(z ? TXT : RED);
        this.go.setEnabled(z);
    }

    void execute() {
        this.go.setEnabled(false);
        final Context applicationContext = getApplicationContext();
        new Thread(new Runnable() { // from class: com.abdullah.mudirinst.ConfirmActivity$$ExternalSyntheticLambda5
            @Override // java.lang.Runnable
            public final void run() {
                ConfirmActivity.this.m9lambda$execute$5$comabdullahmudirinstConfirmActivity(applicationContext);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$execute$5$com-abdullah-mudirinst-ConfirmActivity, reason: not valid java name */
    public /* synthetic */ void m9lambda$execute$5$comabdullahmudirinstConfirmActivity(final Context context) {
        String text;
        try {
            JSONObject task = Api.task(this.id);
            if (task == null || !Tasks.pending(task)) {
                throw new IllegalStateException("المهمة لم تعد بانتظار القرار");
            }
            if (System.currentTimeMillis() > task.optLong("expiresAt", 0L)) {
                Tasks.set(this.id, "status", "\"expired\"");
                throw new IllegalStateException("انتهت مهلة المهمة");
            }
            String type = task.optString("type");
            JSONObject params = task.optJSONObject("params") == null ? new JSONObject() : task.optJSONObject("params");
            Tasks.set(this.id, "decidedAt", String.valueOf(System.currentTimeMillis()));
            Tasks.set(this.id, "status", "\"approved\"");
            JSONObject run = "ui_plan".equals(type) ? UiPlan.run(context, params) : Mutation.run(context, type, params);
            SessLog.add(context, type + " نجح");
            Tasks.setType(this.id, type);
            Tasks.set(this.id, "result", run.toString());
            Tasks.set(this.id, "status", "\"done\"");
            text = "تم التنفيذ";
        } catch (Exception e) {
            try {
                SessLog.add(context, "مهمة تغيير فشلت");
                Tasks.set(this.id, "error", JSONObject.quote(String.valueOf(e.getMessage() == null ? e : e.getMessage())));
                Tasks.set(this.id, "status", "\"error\"");
            } catch (Exception ignored) {
            }
            text = "فشل: " + e.getMessage();
        }
        final String fText = text;
        this.h.post(new Runnable() {
            @Override // java.lang.Runnable
            public void run() {
                ConfirmActivity.this.m8lambda$execute$4$comabdullahmudirinstConfirmActivity(context, fText);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$execute$4$com-abdullah-mudirinst-ConfirmActivity, reason: not valid java name */
    public /* synthetic */ void m8lambda$execute$4$comabdullahmudirinstConfirmActivity(Context context, String str) {
        Toast.makeText(context, str, 1).show();
        finish();
    }

    void reject() {
        final Context applicationContext = getApplicationContext();
        new Thread(new Runnable() { // from class: com.abdullah.mudirinst.ConfirmActivity$$ExternalSyntheticLambda7
            @Override // java.lang.Runnable
            public final void run() {
                ConfirmActivity.this.m14lambda$reject$6$comabdullahmudirinstConfirmActivity(applicationContext);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$reject$6$com-abdullah-mudirinst-ConfirmActivity, reason: not valid java name */
    public /* synthetic */ void m14lambda$reject$6$comabdullahmudirinstConfirmActivity(Context context) {
        try {
            Tasks.set(this.id, "decidedAt", String.valueOf(System.currentTimeMillis()));
            Tasks.set(this.id, "status", "\"rejected\"");
            SessLog.add(context, "مهمة تغيير رُفضت من شاشة التأكيد");
        } catch (Exception unused) {
        }
        this.h.post(new Runnable() { // from class: com.abdullah.mudirinst.ConfirmActivity$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                ConfirmActivity.this.finish();
            }
        });
    }
}
