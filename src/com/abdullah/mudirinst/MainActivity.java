package com.abdullah.mudirinst;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.NotificationManager;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.View;
import android.webkit.CookieManager;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class MainActivity extends Activity {
    static final int ACCENT = -12877066;
    static final int BG = -16777216;
    static final int GREEN = -14498466;
    static final int MUTED = -6579301;
    static final int RED = -1096636;
    static final int S1 = -15198184;
    static final int S2 = -14211289;
    static final int TXT = -1;
    static final int YELLOW = -1395960;
    LinearLayout allowBox;
    Typeface bold;
    LinearLayout historyBox;
    LinearLayout loginsBox;
    LinearLayout pendingBox;
    Typeface regular;
    LinearLayout root;
    LinearLayout sessLogBox;
    TextView status;
    TextView devStatus;
    Button devBtn;
    Switch sw;
    Handler h = new Handler(Looper.getMainLooper());
    boolean visible = false;
    String lastSig = "";

    int dp(int i) {
        return Math.round(i * getResources().getDisplayMetrics().density);
    }

    TextView tv(String str, int i, int i2, boolean z) {
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextSize(i);
        textView.setTextColor(i2);
        textView.setTypeface(z ? this.bold : this.regular);
        textView.setTextDirection(4);
        return textView;
    }

    GradientDrawable box(int i, int i2) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(i);
        gradientDrawable.setCornerRadius(dp(i2));
        return gradientDrawable;
    }

    LinearLayout card() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setBackground(box(S1, 16));
        linearLayout.setPadding(dp(16), dp(16), dp(16), dp(16));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(TXT, -2);
        layoutParams.setMargins(0, 0, 0, dp(12));
        linearLayout.setLayoutParams(layoutParams);
        return linearLayout;
    }

    Button btn(String str, int i, int i2) {
        Button button = new Button(this);
        button.setText(str);
        button.setTextColor(i2);
        button.setTextSize(16.0f);
        button.setTypeface(this.bold);
        button.setAllCaps(false);
        button.setBackground(box(i, 12));
        button.setPadding(dp(12), dp(8), dp(12), dp(8));
        button.setStateListAnimator(null);
        return button;
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        Api.init(this);
        this.regular = Typeface.createFromAsset(getAssets(), "Tajawal-Medium.ttf");
        this.bold = Typeface.createFromAsset(getAssets(), "Tajawal-Bold.ttf");
        WatcherService.channels(this);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(BG);
        scrollView.setLayoutDirection(1);
        LinearLayout linearLayout = new LinearLayout(this);
        this.root = linearLayout;
        linearLayout.setOrientation(1);
        this.root.setPadding(dp(16), dp(32), dp(16), dp(32));
        scrollView.addView(this.root);
        setContentView(scrollView);
        this.root.addView(tv("مدير inst", 24, TXT, true));
        TextView tv = tv("إنست يرسل مهمة من الويب، وأنت توافق قبل أي تنفيذ", 14, MUTED, false);
        tv.setPadding(0, dp(4), 0, dp(24));
        this.root.addView(tv);
        this.root.addView(deviceCard());
        LinearLayout card = card();
        TextView tv2 = tv("...", 18, TXT, true);
        this.status = tv2;
        card.addView(tv2);
        TextView tv3 = tv("المهام للقراءة فقط: لا حذف ولا تغيير إعدادات", 14, MUTED, false);
        tv3.setPadding(0, dp(4), 0, dp(12));
        card.addView(tv3);
        Switch r1 = new Switch(this);
        this.sw = r1;
        r1.setText("تشغيل الاستماع (زر الإيقاف)");
        this.sw.setTextColor(TXT);
        this.sw.setTextSize(16.0f);
        this.sw.setTypeface(this.bold);
        this.sw.setChecked(Tasks.enabled(this) && Pair.linked(this));
        this.sw.setEnabled(Pair.linked(this));
        this.sw.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.abdullah.mudirinst.MainActivity$$ExternalSyntheticLambda9
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                MainActivity.this.m38lambda$onCreate$0$comabdullahmudirinstMainActivity(compoundButton, z);
            }
        });
        card.addView(this.sw);
        this.root.addView(card);
        Button btn = btn("إظهار المتصفح العائم", S1, TXT);
        btn.setOnClickListener(new View.OnClickListener() { // from class: com.abdullah.mudirinst.MainActivity$$ExternalSyntheticLambda12
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m39lambda$onCreate$1$comabdullahmudirinstMainActivity(view);
            }
        });
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(TXT, dp(48));
        layoutParams.setMargins(0, 0, 0, dp(12));
        this.root.addView(btn, layoutParams);
        this.root.addView(tv("بانتظار موافقتك", 20, TXT, true));
        LinearLayout linearLayout2 = this.root;
        ((LinearLayout.LayoutParams) linearLayout2.getChildAt(linearLayout2.getChildCount() - 1).getLayoutParams()).setMargins(0, dp(12), 0, dp(8));
        LinearLayout linearLayout3 = new LinearLayout(this);
        this.pendingBox = linearLayout3;
        linearLayout3.setOrientation(1);
        this.root.addView(this.pendingBox);
        TextView tv4 = tv("آخر المهام", 20, TXT, true);
        tv4.setPadding(0, dp(12), 0, dp(8));
        this.root.addView(tv4);
        LinearLayout linearLayout4 = new LinearLayout(this);
        this.historyBox = linearLayout4;
        linearLayout4.setOrientation(1);
        this.root.addView(this.historyBox);
        TextView tv5 = tv("الصلاحيات", 20, TXT, true);
        tv5.setPadding(0, dp(12), 0, dp(8));
        this.root.addView(tv5);
        LinearLayout card2 = card();
        card2.addView(permRow("الإشعارات (لازم لطلبات الموافقة)", "السماح", new View.OnClickListener() { // from class: com.abdullah.mudirinst.MainActivity$$ExternalSyntheticLambda13
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m42lambda$onCreate$2$comabdullahmudirinstMainActivity(view);
            }
        }));
        card2.addView(permRow("الموقع (لقراءة اسم شبكة الواي فاي)", "السماح", new View.OnClickListener() { // from class: com.abdullah.mudirinst.MainActivity$$ExternalSyntheticLambda14
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m43lambda$onCreate$3$comabdullahmudirinstMainActivity(view);
            }
        }));
        card2.addView(permRow("الموقع دائمًا (للقراءة من الإشعار)", "الإعدادات", new View.OnClickListener() { // from class: com.abdullah.mudirinst.MainActivity$$ExternalSyntheticLambda15
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m44lambda$onCreate$4$comabdullahmudirinstMainActivity(view);
            }
        }));
        card2.addView(permRow("تجاهل توفير البطارية (يبقى متصل)", "السماح", new View.OnClickListener() { // from class: com.abdullah.mudirinst.MainActivity$$ExternalSyntheticLambda16
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m45lambda$onCreate$5$comabdullahmudirinstMainActivity(view);
            }
        }));
        card2.addView(permRow("العرض فوق التطبيقات (للمتصفح العائم)", "السماح", new View.OnClickListener() { // from class: com.abdullah.mudirinst.MainActivity$$ExternalSyntheticLambda17
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m46lambda$onCreate$6$comabdullahmudirinstMainActivity(view);
            }
        }));
        card2.addView(permRow("خطوة 1 للتحكم داخل التطبيقات: السماح بالإعدادات المقيدة (من ⋮ أعلى الشاشة)", "الإعدادات", new View.OnClickListener() { // from class: com.abdullah.mudirinst.MainActivity$$ExternalSyntheticLambda18
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m47lambda$onCreate$7$comabdullahmudirinstMainActivity(view);
            }
        }));
        card2.addView(permRow("خطوة 2: تفعيل خدمة إمكانية الوصول لمدير inst".concat(UiService.enabled() ? " (مفعّلة)" : ""), "الإعدادات", new View.OnClickListener() { // from class: com.abdullah.mudirinst.MainActivity$$ExternalSyntheticLambda19
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m48lambda$onCreate$8$comabdullahmudirinstMainActivity(view);
            }
        }));
        card2.addView(permRow("الوصول لكل الملفات (لفحص التخزين وإدارة الملفات)".concat((Build.VERSION.SDK_INT >= 30 && Environment.isExternalStorageManager()) ? " (مفعّل)" : ""), "الإعدادات", new View.OnClickListener() { // from class: com.abdullah.mudirinst.MainActivity$$ExternalSyntheticLambda20
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m49lambda$onCreate$9$comabdullahmudirinstMainActivity(view);
            }
        }));
        card2.addView(permRow("إحصائيات الاستخدام (لأحجام بيانات التطبيقات وكاشها)".concat(Files.usageGranted(this) ? " (مفعّل)" : ""), "الإعدادات", new View.OnClickListener() { // from class: com.abdullah.mudirinst.MainActivity$$ExternalSyntheticLambda10
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m40lambda$onCreate$10$comabdullahmudirinstMainActivity(view);
            }
        }));
        card2.addView(permRow("تعديل إعدادات النظام (للسطوع ومهلة الشاشة)".concat(Settings.System.canWrite(this) ? " (مفعّل)" : ""), "الإعدادات", new View.OnClickListener() { // from class: com.abdullah.mudirinst.MainActivity$$ExternalSyntheticLambda11
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m41lambda$onCreate$11$comabdullahmudirinstMainActivity(view);
            }
        }));
        this.root.addView(card2);
        TextView tv6 = tv("الدخول المحفوظ (مشفّر على الهاتف فقط)", 20, TXT, true);
        tv6.setPadding(0, dp(12), 0, dp(8));
        this.root.addView(tv6);
        LinearLayout card3 = card();
        this.loginsBox = card3;
        this.root.addView(card3);
        renderLogins();
        TextView tv7 = tv("التطبيقات المسموح فتحها", 20, TXT, true);
        tv7.setPadding(0, dp(12), 0, dp(8));
        this.root.addView(tv7);
        LinearLayout card4 = card();
        this.allowBox = card4;
        this.root.addView(card4);
        renderAllow();
        TextView tv8 = tv("سجل الجلسات (يبقى على الهاتف فقط)", 20, TXT, true);
        tv8.setPadding(0, dp(12), 0, dp(8));
        this.root.addView(tv8);
        LinearLayout card5 = card();
        this.sessLogBox = card5;
        this.root.addView(card5);
        renderSessLog();
        TextView tvB = tv("الباكند", 20, TXT, true);
        tvB.setPadding(0, dp(12), 0, dp(8));
        this.root.addView(tvB);
        LinearLayout cardB = card();
        cardB.addView(tv(Cfg.custom(this) ? "قاعدة مخصصة مربوطة" : "الإعدادات الافتراضية", 14, MUTED, false));
        Button bcfg = btn("إعدادات الباكند", S1, TXT);
        bcfg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Safe.open(MainActivity.this, new Intent(MainActivity.this, BackendActivity.class));
            }
        });
        cardB.addView(bcfg);
        this.root.addView(cardB);
        showCrash();
        try {
            if (Tasks.enabled(this)) {
                WatcherService.start(this);
            }
        } catch (Throwable e) {
            SessLog.add(this, "تشغيل الخدمة عند الفتح فشل: " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$0$com-abdullah-mudirinst-MainActivity, reason: not valid java name */
    public /* synthetic */ void m38lambda$onCreate$0$comabdullahmudirinstMainActivity(CompoundButton compoundButton, boolean z) {
        try {
            Tasks.setEnabled(this, z);
            if (z) {
                WatcherService.start(this);
            } else {
                WatcherService.stop(this);
            }
        } catch (Throwable e) {
            SessLog.add(this, "تشغيل الاستماع فشل: " + e);
            Safe.toast(this, "تعذر تغيير حالة الاستماع: " + e.getMessage());
        }
        refresh();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$1$com-abdullah-mudirinst-MainActivity, reason: not valid java name */
    public /* synthetic */ void m39lambda$onCreate$1$comabdullahmudirinstMainActivity(View view) {
        try {
            if (FloatBrowser.canShow(this)) {
                FloatBrowser.ensure(getApplicationContext());
            } else {
                FloatBrowser.requestPermission(this);
            }
        } catch (Throwable e) {
            SessLog.add(this, "المتصفح العائم فشل: " + e);
            Safe.toast(this, "تعذر فتح المتصفح العائم: " + e.getMessage());
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$2$com-abdullah-mudirinst-MainActivity, reason: not valid java name */
    public /* synthetic */ void m42lambda$onCreate$2$comabdullahmudirinstMainActivity(View view) {
        try {
            if (Build.VERSION.SDK_INT >= 33) {
                requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
                return;
            }
            Intent i = new Intent("android.settings.APP_NOTIFICATION_SETTINGS");
            i.putExtra("android.provider.extra.APP_PACKAGE", getPackageName());
            if (!Safe.open(this, i)) {
                Safe.settings(this, "android.settings.APPLICATION_DETAILS_SETTINGS", Uri.parse("package:" + getPackageName()), "تعذر فتح إعدادات الإشعارات");
            }
        } catch (Throwable e) {
            Safe.toast(this, "تعذر فتح إعدادات الإشعارات");
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$3$com-abdullah-mudirinst-MainActivity, reason: not valid java name */
    public /* synthetic */ void m43lambda$onCreate$3$comabdullahmudirinstMainActivity(View view) {
        try {
            requestPermissions(new String[]{"android.permission.ACCESS_FINE_LOCATION"}, 2);
        } catch (Throwable e) {
            Safe.toast(this, "تعذر طلب صلاحية الموقع");
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$4$com-abdullah-mudirinst-MainActivity, reason: not valid java name */
    public /* synthetic */ void m44lambda$onCreate$4$comabdullahmudirinstMainActivity(View view) {
        Safe.settings(this, "android.settings.APPLICATION_DETAILS_SETTINGS", Uri.parse("package:" + getPackageName()), "تعذر فتح إعدادات التطبيق");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$5$com-abdullah-mudirinst-MainActivity, reason: not valid java name */
    public /* synthetic */ void m45lambda$onCreate$5$comabdullahmudirinstMainActivity(View view) {
        if (!Safe.settings(this, "android.settings.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS", Uri.parse("package:" + getPackageName()), null)) {
            Safe.settings(this, "android.settings.IGNORE_BATTERY_OPTIMIZATION_SETTINGS", null, "تعذر فتح إعدادات البطارية");
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$6$com-abdullah-mudirinst-MainActivity, reason: not valid java name */
    public /* synthetic */ void m46lambda$onCreate$6$comabdullahmudirinstMainActivity(View view) {
        try {
            if (FloatBrowser.canShow(this)) {
                Toast.makeText(this, "مفعّل بالفعل", 0).show();
            } else {
                FloatBrowser.requestPermission(this);
            }
        } catch (Throwable e) {
            SessLog.add(this, "صلاحية العرض فوق التطبيقات فشلت: " + e);
            Safe.toast(this, "تعذر فتح إعدادات العرض فوق التطبيقات");
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$7$com-abdullah-mudirinst-MainActivity, reason: not valid java name */
    public /* synthetic */ void m47lambda$onCreate$7$comabdullahmudirinstMainActivity(View view) {
        Safe.settings(this, "android.settings.APPLICATION_DETAILS_SETTINGS", Uri.parse("package:" + getPackageName()), "تعذر فتح إعدادات التطبيق");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$8$com-abdullah-mudirinst-MainActivity, reason: not valid java name */
    public /* synthetic */ void m48lambda$onCreate$8$comabdullahmudirinstMainActivity(View view) {
        Safe.settings(this, "android.settings.ACCESSIBILITY_SETTINGS", null, "تعذر فتح إعدادات إمكانية الوصول");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$9$com-abdullah-mudirinst-MainActivity, reason: not valid java name */
    public /* synthetic */ void m49lambda$onCreate$9$comabdullahmudirinstMainActivity(View view) {
        if (Build.VERSION.SDK_INT >= 30) {
            Safe.settings(this, "android.settings.MANAGE_ALL_FILES_ACCESS_PERMISSION", null, "تعذر فتح إعدادات الملفات");
        } else {
            Safe.toast(this, "الوصول لكل الملفات مش موجود في أندرويد ١٠. التطبيق بيشتغل بالمساحة اللي النظام بيسمح بها.");
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$10$com-abdullah-mudirinst-MainActivity, reason: not valid java name */
    public /* synthetic */ void m40lambda$onCreate$10$comabdullahmudirinstMainActivity(View view) {
        Safe.settings(this, "android.settings.USAGE_ACCESS_SETTINGS", null, "تعذر فتح إعدادات إحصائيات الاستخدام");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$11$com-abdullah-mudirinst-MainActivity, reason: not valid java name */
    public /* synthetic */ void m41lambda$onCreate$11$comabdullahmudirinstMainActivity(View view) {
        Safe.settings(this, "android.settings.action.MANAGE_WRITE_SETTINGS", Uri.parse("package:" + getPackageName()), "تعذر فتح إعدادات تعديل النظام");
    }

    void renderAllow() {
        String str;
        this.allowBox.removeAllViews();
        this.allowBox.addView(tv("إنست لا يستطيع فتح أي تطبيق إلا لو أضفته هنا. تطبيقات البنوك والدفع وكلمات السر والإعدادات ممنوعة دائمًا.", 13, MUTED, false));
        PackageManager packageManager = getPackageManager();
        for (final String str2 : Policy.allowed(this)) {
            try {
                str = String.valueOf(packageManager.getApplicationLabel(packageManager.getApplicationInfo(str2, 0)));
            } catch (Exception unused) {
                str = str2;
            }
            this.allowBox.addView(permRow(str, "حذف", new View.OnClickListener() { // from class: com.abdullah.mudirinst.MainActivity$$ExternalSyntheticLambda1
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    MainActivity.this.m56lambda$renderAllow$12$comabdullahmudirinstMainActivity(str2, view);
                }
            }));
        }
        Button btn = btn("إضافة تطبيق", S2, TXT);
        btn.setOnClickListener(new View.OnClickListener() { // from class: com.abdullah.mudirinst.MainActivity$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m57lambda$renderAllow$13$comabdullahmudirinstMainActivity(view);
            }
        });
        this.allowBox.addView(btn, new LinearLayout.LayoutParams(TXT, dp(44)));
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$renderAllow$12$com-abdullah-mudirinst-MainActivity, reason: not valid java name */
    public /* synthetic */ void m56lambda$renderAllow$12$comabdullahmudirinstMainActivity(String str, View view) {
        Policy.remove(this, str);
        renderAllow();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$renderAllow$13$com-abdullah-mudirinst-MainActivity, reason: not valid java name */
    public /* synthetic */ void m57lambda$renderAllow$13$comabdullahmudirinstMainActivity(View view) {
        pickApp();
    }

    void pickApp() {
        PackageManager packageManager = getPackageManager();
        List<ResolveInfo> queryIntentActivities = packageManager.queryIntentActivities(new Intent("android.intent.action.MAIN").addCategory("android.intent.category.LAUNCHER"), 0);
        ArrayList arrayList = new ArrayList();
        final ArrayList arrayList2 = new ArrayList();
        TreeMap treeMap = new TreeMap(String.CASE_INSENSITIVE_ORDER);
        for (ResolveInfo resolveInfo : queryIntentActivities) {
            String str = resolveInfo.activityInfo.packageName;
            if (Policy.blockedReason(str) == null && !Policy.allowed(this).contains(str)) {
                treeMap.put(String.valueOf(resolveInfo.loadLabel(packageManager)) + "  (" + str + ")", str);
            }
        }
        for (Object o : treeMap.entrySet()) {
            Map.Entry entry = (Map.Entry) o;
            arrayList.add((String) entry.getKey());
            arrayList2.add((String) entry.getValue());
        }
        try {
        new AlertDialog.Builder(this).setTitle("اختر تطبيقًا للسماح").setItems((CharSequence[]) arrayList.toArray(new String[0]), new DialogInterface.OnClickListener() { // from class: com.abdullah.mudirinst.MainActivity$$ExternalSyntheticLambda24
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                MainActivity.this.m50lambda$pickApp$14$comabdullahmudirinstMainActivity(arrayList2, dialogInterface, i);
            }
        }).setNegativeButton("إلغاء", (DialogInterface.OnClickListener) null).show();
        } catch (Throwable e) {
            Safe.toast(this, "تعذر فتح قائمة التطبيقات");
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$pickApp$14$com-abdullah-mudirinst-MainActivity, reason: not valid java name */
    public /* synthetic */ void m50lambda$pickApp$14$comabdullahmudirinstMainActivity(List list, DialogInterface dialogInterface, int i) {
        Policy.add(this, (String) list.get(i));
        renderAllow();
    }

    void renderLogins() {
        this.loginsBox.removeAllViews();
        List<String> sites = LoginStore.sites(this);
        if (sites.isEmpty()) {
            this.loginsBox.addView(tv("لا يوجد دخول محفوظ. افتح موقعًا في المتصفح العائم، اكتب الدخول بنفسك، ثم اضغط «حفظ الدخول».", 14, MUTED, false));
        }
        for (final String str : sites) {
            this.loginsBox.addView(permRow(str, "حذف", new View.OnClickListener() { // from class: com.abdullah.mudirinst.MainActivity$$ExternalSyntheticLambda7
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    MainActivity.this.m58lambda$renderLogins$15$comabdullahmudirinstMainActivity(str, view);
                }
            }));
        }
        this.loginsBox.addView(permRow("جلسات المتصفح (الكوكيز)", "مسح", new View.OnClickListener() { // from class: com.abdullah.mudirinst.MainActivity$$ExternalSyntheticLambda8
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m59lambda$renderLogins$16$comabdullahmudirinstMainActivity(view);
            }
        }));
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$renderLogins$15$com-abdullah-mudirinst-MainActivity, reason: not valid java name */
    public /* synthetic */ void m58lambda$renderLogins$15$comabdullahmudirinstMainActivity(String str, View view) {
        LoginStore.delete(this, str);
        renderLogins();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$renderLogins$16$com-abdullah-mudirinst-MainActivity, reason: not valid java name */
    public /* synthetic */ void m59lambda$renderLogins$16$comabdullahmudirinstMainActivity(View view) {
        CookieManager.getInstance().removeAllCookies(null);
        CookieManager.getInstance().flush();
        Toast.makeText(this, "تم مسح جلسات المتصفح", 0).show();
    }

    void renderSessLog() {
        this.sessLogBox.removeAllViews();
        List<String> read = SessLog.read(this);
        if (read.isEmpty()) {
            this.sessLogBox.addView(tv("لا يوجد شيء بعد. كل جلسة متصفح أو تحكم تُسجَّل هنا: متى بدأت، ماذا حدث فيها، ولماذا انتهت. لا يقرأها إنست ولا تغادر الهاتف.", 14, MUTED, false));
            return;
        }
        int max = Math.max(0, read.size() - 15);
        for (int size = read.size() + TXT; size >= max; size += TXT) {
            this.sessLogBox.addView(tv(read.get(size), 12, MUTED, false));
        }
        this.sessLogBox.addView(permRow("آخر " + Math.min(15, read.size()) + " سطر من أصل " + read.size(), "مسح السجل", new View.OnClickListener() { // from class: com.abdullah.mudirinst.MainActivity$$ExternalSyntheticLambda3
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m60lambda$renderSessLog$17$comabdullahmudirinstMainActivity(view);
            }
        }));
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$renderSessLog$17$com-abdullah-mudirinst-MainActivity, reason: not valid java name */
    public /* synthetic */ void m60lambda$renderSessLog$17$comabdullahmudirinstMainActivity(View view) {
        SessLog.clear(this);
        renderSessLog();
    }

    View permRow(String str, String str2, View.OnClickListener onClickListener) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        linearLayout.setPadding(0, dp(8), 0, dp(8));
        linearLayout.addView(tv(str, 14, TXT, false), new LinearLayout.LayoutParams(0, -2, 1.0f));
        Button btn = btn(str2, S2, TXT);
        btn.setTextSize(14.0f);
        btn.setOnClickListener(onClickListener);
        linearLayout.addView(btn, new LinearLayout.LayoutParams(-2, dp(40)));
        return linearLayout;
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        this.visible = true;
        if (this.loginsBox != null) {
            renderLogins();
        }
        if (this.sessLogBox != null) {
            renderSessLog();
        }
        tick();
    }

    @Override // android.app.Activity
    protected void onPause() {
        super.onPause();
        this.visible = false;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void tick() {
        if (this.visible) {
            refresh();
            this.h.postDelayed(new Runnable() { // from class: com.abdullah.mudirinst.MainActivity$$ExternalSyntheticLambda6
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.this.tick();
                }
            }, 3000L);
        }
    }

    void refresh() {
        if (this.devStatus != null) {
            boolean linked = Pair.linked(this);
            this.devStatus.setText(linked ? (Pair.keyMode(this) ? "مربوط بمفتاح إنست (بصمة " + Pair.keyFp(this) + ")" : "مربوط بالكود (بصمة الجهاز " + Pair.keyFp(this) + ")") : "الجهاز مش مربوط بأي حساب");
            this.devStatus.setTextColor(linked ? GREEN : YELLOW);
            this.devBtn.setText(linked ? "أجهزتك" : "ربط الجهاز");
            this.sw.setEnabled(linked);
        }
        boolean enabled = Tasks.enabled(this);
        boolean ready = Cfg.ready(this);
        boolean z = WatcherService.connected;
        this.status.setText(!enabled ? "الاستماع متوقف" : !ready ? "محتاج إعدادات الباكند: اضغط «الباكند» وحط رابط القاعدة والمفتاح" : z ? "متصل ويستقبل المهام" : "جاري الاتصال...");
        this.status.setTextColor(!enabled ? RED : !ready ? YELLOW : z ? GREEN : YELLOW);
        if (enabled && ready && !z) {
            try {
                WatcherService.start(this);
            } catch (Exception unused) {
            }
        }
        new Thread(new Runnable() { // from class: com.abdullah.mudirinst.MainActivity$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.m52lambda$refresh$20$comabdullahmudirinstMainActivity();
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$refresh$20$com-abdullah-mudirinst-MainActivity, reason: not valid java name */
    public /* synthetic */ void m52lambda$refresh$20$comabdullahmudirinstMainActivity() {
        try {
            JSONObject tasks = Api.tasks();
            final ArrayList arrayList = new ArrayList();
            Iterator<String> keys = tasks.keys();
            while (keys.hasNext()) {
                String next = keys.next();
                JSONObject optJSONObject = tasks.optJSONObject(next);
                if (optJSONObject != null) {
                    optJSONObject.put("id", next);
                    arrayList.add(optJSONObject);
                }
            }
            Collections.sort(arrayList, new Comparator() { // from class: com.abdullah.mudirinst.MainActivity$$ExternalSyntheticLambda4
                @Override // java.util.Comparator
                public final int compare(Object obj, Object obj2) {
                    int compare;
                    compare = Long.compare(((JSONObject) obj2).optLong("createdAt"), ((JSONObject) obj).optLong("createdAt"));
                    return compare;
                }
            });
            final String jSONObject = tasks.toString();
            this.h.post(new Runnable() { // from class: com.abdullah.mudirinst.MainActivity$$ExternalSyntheticLambda5
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.this.m51lambda$refresh$19$comabdullahmudirinstMainActivity(arrayList, jSONObject);
                }
            });
        } catch (Exception unused) {
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r4v7 */
    /* JADX WARN: Type inference failed for: r4v8, types: [boolean, int] */
    /* JADX WARN: Type inference failed for: r4v9 */
    /* renamed from: render, reason: merged with bridge method [inline-methods] */
    public void m51lambda$refresh$19$comabdullahmudirinstMainActivity(List<JSONObject> list, String str) {
        int i;
        int i2;
        int r4;
        int i3;
        long j;
        String str2;
        long currentTimeMillis = System.currentTimeMillis();
        String str3 = str + (currentTimeMillis / 5000);
        if (str3.equals(this.lastSig)) {
            return;
        }
        this.lastSig = str3;
        this.pendingBox.removeAllViews();
        this.historyBox.removeAllViews();
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("d/M HH:mm", Locale.US);
        int i4 = 0;
        int i5 = 0;
        for (JSONObject jSONObject : list) {
            String optString = jSONObject.optString("status");
            final String optString2 = jSONObject.optString("type");
            final String optString3 = jSONObject.optString("id");
            if ((optString.isEmpty() || "pending".equals(optString)) && currentTimeMillis < jSONObject.optLong("expiresAt") && Collector.allowed(optString2)) {
                i4++;
                LinearLayout card = card();
                card.addView(tv(Collector.label(optString2), 18, TXT, true));
                JSONObject optJSONObject = jSONObject.optJSONObject("params");
                if (optJSONObject != null && optJSONObject.length() > 0) {
                    card.addView(tv(optJSONObject.toString(), 14, MUTED, false));
                }
                TextView tv = tv("بتنتهي خلال " + Math.max(1L, (jSONObject.optLong("expiresAt") - currentTimeMillis) / 1000) + " ثانية", 12, MUTED, false);
                tv.setPadding(0, dp(4), 0, dp(12));
                card.addView(tv);
                LinearLayout linearLayout = new LinearLayout(this);
                Button btn = btn("موافقة", ACCENT, TXT);
                Button btn2 = btn("رفض", S2, TXT);
                btn.setOnClickListener(new View.OnClickListener() { // from class: com.abdullah.mudirinst.MainActivity$$ExternalSyntheticLambda21
                    @Override // android.view.View.OnClickListener
                    public final void onClick(View view) {
                        MainActivity.this.m53lambda$render$21$comabdullahmudirinstMainActivity(optString3, view);
                    }
                });
                btn2.setOnClickListener(new View.OnClickListener() { // from class: com.abdullah.mudirinst.MainActivity$$ExternalSyntheticLambda22
                    @Override // android.view.View.OnClickListener
                    public final void onClick(View view) {
                        MainActivity.this.m54lambda$render$22$comabdullahmudirinstMainActivity(optString3, view);
                    }
                });
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, dp(48), 1.0f);
                layoutParams.setMargins(dp(4), 0, dp(4), 0);
                linearLayout.addView(btn, layoutParams);
                linearLayout.addView(btn2, layoutParams);
                card.addView(linearLayout);
                this.pendingBox.addView(card);
            } else if (i5 < 15) {
                i5++;
                LinearLayout card2 = card();
                j = currentTimeMillis;
                card2.setPadding(dp(16), dp(12), dp(16), dp(12));
                if (optString.equals("done")) {
                    str2 = "تم";
                } else if (optString.equals("rejected")) {
                    str2 = "مرفوض";
                } else if (optString.equals("error")) {
                    str2 = "خطأ";
                } else {
                    str2 = (optString.equals("expired") || optString.equals("pending")) ? "منتهي" : optString.equals("approved") ? "جاري" : optString;
                }
                int i6 = optString.equals("done") ? GREEN : optString.equals("error") ? RED : MUTED;
                LinearLayout linearLayout2 = new LinearLayout(this);
                linearLayout2.addView(tv(Collector.label(optString2), 16, TXT, true), new LinearLayout.LayoutParams(0, -2, 1.0f));
                linearLayout2.addView(tv(str2, 14, i6, true));
                card2.addView(linearLayout2);
                card2.addView(tv(simpleDateFormat.format(new Date(jSONObject.optLong("createdAt"))), 12, MUTED, false));
                if (jSONObject.has("result")) {
                    final String pretty = jSONObject.optJSONObject("result") != null ? pretty(jSONObject.optJSONObject("result")) : jSONObject.optString("result");
                    card2.setOnClickListener(new View.OnClickListener() { // from class: com.abdullah.mudirinst.MainActivity$$ExternalSyntheticLambda23
                        @Override // android.view.View.OnClickListener
                        public final void onClick(View view) {
                            MainActivity.this.m55lambda$render$23$comabdullahmudirinstMainActivity(optString2, pretty, view);
                        }
                    });
                }
                this.historyBox.addView(card2);
                currentTimeMillis = j;
            }
            j = currentTimeMillis;
            currentTimeMillis = j;
        }
        if (i4 == 0) {
            i = 14;
            i2 = MUTED;
            r4 = 0;
            TextView tv2 = tv("مفيش مهام دلوقتي", 14, MUTED, false);
            i3 = 12;
            tv2.setPadding(0, 0, 0, dp(12));
            this.pendingBox.addView(tv2);
        } else {
            i = 14;
            i2 = MUTED;
            r4 = 0;
            i3 = 12;
        }
        if (i5 == 0) {
            TextView tv3 = tv("لسه مفيش مهام سابقة", i, i2, false);
            tv3.setPadding(r4, r4, r4, dp(i3));
            this.historyBox.addView(tv3);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$render$21$com-abdullah-mudirinst-MainActivity, reason: not valid java name */
    public /* synthetic */ void m53lambda$render$21$comabdullahmudirinstMainActivity(String str, View view) {
        act(str, true);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$render$22$com-abdullah-mudirinst-MainActivity, reason: not valid java name */
    public /* synthetic */ void m54lambda$render$22$comabdullahmudirinstMainActivity(String str, View view) {
        act(str, false);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$render$23$com-abdullah-mudirinst-MainActivity, reason: not valid java name */
    public /* synthetic */ void m55lambda$render$23$comabdullahmudirinstMainActivity(String str, String str2, View view) {
        Safe.dialog(this, Collector.label(str), str2);
    }

    String pretty(JSONObject jSONObject) {
        try {
            return jSONObject.toString(2);
        } catch (Exception unused) {
            return jSONObject.toString();
        }
    }

    void act(final String str, final boolean z) {
        ((NotificationManager) getSystemService("notification")).cancel(str.hashCode());
        new Thread(new Runnable() { // from class: com.abdullah.mudirinst.MainActivity$$ExternalSyntheticLambda25
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.m37lambda$act$25$comabdullahmudirinstMainActivity(str, z);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$act$25$com-abdullah-mudirinst-MainActivity, reason: not valid java name */
    public /* synthetic */ void m37lambda$act$25$comabdullahmudirinstMainActivity(String str, boolean z) {
        final String decide = Tasks.decide(getApplicationContext(), str, z);
        this.h.post(new Runnable() { // from class: com.abdullah.mudirinst.MainActivity$$ExternalSyntheticLambda26
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.m36lambda$act$24$comabdullahmudirinstMainActivity(decide);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$act$24$com-abdullah-mudirinst-MainActivity, reason: not valid java name */
    public /* synthetic */ void m36lambda$act$24$comabdullahmudirinstMainActivity(String str) {
        Toast.makeText(this, str, 1).show();
        this.lastSig = "";
        refresh();
    }

    @Override // android.app.Activity
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        if (i != 2 || iArr.length <= 0 || iArr[0] != 0 || Build.VERSION.SDK_INT < 29) {
            return;
        }
        Toast.makeText(this, "للقراءة من الإشعار اختار الموقع: السماح دائمًا من الإعدادات", 1).show();
    }

    void showCrash() {
        String text = Crash.text(this);
        if (text.isEmpty()) {
            return;
        }
        final LinearLayout box = card();
        box.addView(tv("آخر خطأ على الجهاز (صوّره وابعته)", 15, RED, true));
        box.addView(tv(text, 11, MUTED, false));
        Button clear = btn("مسح", ACCENT, TXT);
        clear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Crash.clear(MainActivity.this);
                MainActivity.this.root.removeView(box);
            }
        });
        box.addView(clear);
        this.root.addView(box);
    }

    LinearLayout deviceCard() {
        LinearLayout c = card();
        this.devStatus = tv("...", 18, TXT, true);
        c.addView(this.devStatus);
        TextView note = tv("كل جهاز له مفتاحه وحسابه، ومحدش يتحكم في جهاز حد", 13, MUTED, false);
        note.setPadding(0, dp(4), 0, dp(12));
        c.addView(note);
        Button b = btn("ربط الجهاز", ACCENT, TXT);
        this.devBtn = b;
        b.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Safe.open(MainActivity.this, new Intent(MainActivity.this, Pair.linked(MainActivity.this) ? DevicesActivity.class : PairActivity.class));
            }
        });
        c.addView(b);
        return c;
    }
}
