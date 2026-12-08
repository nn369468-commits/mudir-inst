package com.abdullah.mudirinst;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.Locale;
import org.json.JSONObject;

/** أجهزة المستخدم: كل جهاز مربوط بحسابه، وفك الربط من هنا. */
public class DevicesActivity extends Activity {
    private final Handler h = new Handler(Looper.getMainLooper());
    private LinearLayout list;
    private TextView status;
    private Button unpair;
    private Button refresh;
    private volatile boolean finished;

    @Override
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        Api.init(this);
        getWindow().setStatusBarColor(Color.BLACK);
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.BLACK);
        scroll.setLayoutDirection(1);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(1);
        root.setPadding(Ui.dp(this, 16), Ui.dp(this, 32), Ui.dp(this, 16), Ui.dp(this, 32));
        scroll.addView(root);
        setContentView(scroll);

        root.addView(Ui.tv(this, "أجهزتك", 24, Ui.TXT, true));
        TextView sub = Ui.tv(this, "كل جهاز مربوط بحساب صاحبه، ومحدش يقدر يتحكم في جهاز حد", 14, Ui.MUTED, false);
        sub.setPadding(0, Ui.dp(this, 4), 0, Ui.dp(this, 20));
        root.addView(sub);

        LinearLayout card = Ui.card(this);
        this.status = Ui.tv(this, "جاري القراءة...", 16, Ui.TXT, true);
        card.addView(this.status);
        TextView note = Ui.tv(this, "الجهاز ده: " + android.os.Build.MODEL, 14, Ui.MUTED, false);
        note.setPadding(0, Ui.dp(this, 4), 0, 0);
        card.addView(note);
        root.addView(card);

        root.addView(Ui.tv(this, "الأجهزة المربوطة", 20, Ui.TXT, true));
        this.list = new LinearLayout(this);
        this.list.setOrientation(1);
        root.addView(this.list);

        this.refresh = Ui.btn(this, "تحديث", Ui.S1, Ui.TXT);
        LinearLayout.LayoutParams lpr = new LinearLayout.LayoutParams(-1, Ui.dp(this, 48));
        lpr.setMargins(0, Ui.dp(this, 16), 0, 0);
        root.addView(this.refresh, lpr);
        this.refresh.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                load();
            }
        });
        this.unpair = Ui.btn(this, "فك ربط الجهاز ده", Ui.RED, Ui.TXT);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, Ui.dp(this, 48));
        lp.setMargins(0, Ui.dp(this, 10), 0, 0);
        root.addView(this.unpair, lp);
        this.unpair.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                confirmUnpair();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        load();
    }

    private void load() {
        final boolean linked = Pair.linked(this);
        if (!linked) {
            this.status.setText("الجهاز مش مربوط بأي حساب");
            this.status.setTextColor(Ui.YELLOW);
            this.list.removeAllViews();
            TextView t = Ui.tv(this, "من شاشة «ربط الجهاز» اعمل كود وابعته لإنست، أو الصق سطر MRKEY.", 15, Ui.TXT, false);
            t.setPadding(0, Ui.dp(this, 8), 0, 0);
            this.list.addView(t);
            this.unpair.setVisibility(View.GONE);
            return;
        }
        this.unpair.setVisibility(View.VISIBLE);
        this.status.setText("بقرأ الأجهزة...");
        this.status.setTextColor(Ui.MUTED);
        final Runnable giveUp = new Runnable() {
            @Override
            public void run() {
                if (!finished) {
                    finished = true;
                    status.setText("تعذر قراءة الأجهزة. اتأكد من النت واضغط «تحديث».");
                    status.setTextColor(Ui.RED);
                }
            }
        };
        finished = false;
        h.postDelayed(giveUp, 6000L);
        new Thread(new Runnable() {
            @Override
            public void run() {
                String head;
                StringBuilder sb = new StringBuilder();
                try {
                    head = Pair.keyMode(DevicesActivity.this)
                            ? "مربوط بمفتاح إنست (بصمة " + Pair.keyFp(DevicesActivity.this) + ")"
                            : "مربوط بالكود (بصمة الجهاز " + Pair.keyFp(DevicesActivity.this) + ")";
                    try {
                        String raw = Net.get(DevicesActivity.this, "/owners/" + Pair.keyFp(DevicesActivity.this) + "/devices").trim();
                        if (raw.isEmpty() || "null".equals(raw)) {
                            sb.append("مفيش أجهزة مسجلة على القاعدة.");
                        } else {
                            JSONObject all = new JSONObject(raw);
                            Iterator<String> keys = all.keys();
                            SimpleDateFormat f = new SimpleDateFormat("d/M HH:mm", Locale.US);
                            int n = 0;
                            while (keys.hasNext()) {
                                String id = keys.next();
                                JSONObject d = all.optJSONObject(id);
                                if (d == null) {
                                    continue;
                                }
                                n++;
                                sb.append("• ").append(d.optString("name", d.optString("model", "جهاز")))
                                  .append("\n   آخر ظهور: ").append(f.format(new Date(d.optLong("lastSeen", 0L))));
                                try {
                                    if (id.equals(Auth.uid(DevicesActivity.this))) {
                                        sb.append("  (الجهاز ده)");
                                    }
                                } catch (Throwable ignored) {
                                }
                                sb.append("\n");
                            }
                            if (n == 0) {
                                sb.append("مفيش أجهزة مسجلة.");
                            }
                        }
                    } catch (Throwable e) {
                        sb.append("تعذر قراءة القايمة: ").append(String.valueOf(e.getMessage()));
                    }
                } catch (Throwable e) {
                    head = "مربوط";
                    sb.append("تعذر قراءة البيانات: ").append(String.valueOf(e.getMessage()));
                }
                final String title = head;
                final String bodyText = sb.toString();
                h.post(new Runnable() {
                    @Override
                    public void run() {
                        if (finished) {
                            return;
                        }
                        finished = true;
                        h.removeCallbacks(giveUp);
                        status.setText(title);
                        status.setTextColor(Ui.GREEN);
                        list.removeAllViews();
                        TextView t = Ui.tv(DevicesActivity.this, bodyText, 15, Ui.TXT, false);
                        t.setPadding(0, Ui.dp(DevicesActivity.this, 8), 0, 0);
                        list.addView(t);
                    }
                });
            }
        }).start();
    }

    private void confirmUnpair() {
        try {
        new AlertDialog.Builder(this)
                .setTitle("فك الربط")
                .setMessage("هيتشال الربط من السيرفر، والجهاز مش هيستقبل أوامر من أي حساب لحد ما تربطه تاني. متأكد؟")
                .setPositiveButton("فك الربط", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        doUnpair();
                    }
                })
                .setNegativeButton("إلغاء", null)
                .show();
        } catch (Throwable e) {
            SessLog.add(this, "نافذة فك الربط فشلت: " + e);
            Safe.toast(this, "تعذر فتح نافذة فك الربط");
        }
    }

    private void doUnpair() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                String error = null;
                try {
                    Pair.unpair(DevicesActivity.this);
                } catch (Exception e) {
                    error = e.getMessage();
                }
                final String message = error;
                h.post(new Runnable() {
                    @Override
                    public void run() {
                        Toast.makeText(DevicesActivity.this, message == null ? "اتفك محليًا" : "تعذر: " + message, Toast.LENGTH_LONG).show();
                        load();
                    }
                });
            }
        }).start();
    }
}
