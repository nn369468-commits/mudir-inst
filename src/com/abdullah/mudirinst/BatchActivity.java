package com.abdullah.mudirinst;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/** موافقة واحدة على عدة عمليات: تنفيذ الكل أو المحدد بس، أو رفض. */
public class BatchActivity extends Activity {
    private final Handler h = new Handler(Looper.getMainLooper());
    private final List<CheckBox> boxes = new ArrayList<CheckBox>();
    private String id;
    private JSONArray steps;
    private TextView msg;
    private TextView status;
    private Button goAll;
    private Button goSel;
    private Button reject;

    @Override
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.id = getIntent().getStringExtra("id");
        if (this.id == null) {
            finish();
            return;
        }
        getWindow().setBackgroundDrawable(new ColorDrawable(Ui.BG));
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(1);
        root.setPadding(Ui.dp(this, 18), Ui.dp(this, 26), Ui.dp(this, 18), Ui.dp(this, 18));
        root.setLayoutDirection(1);
        root.addView(Ui.tv(this, "موافقة على عدة عمليات", 22, Ui.TXT, true));
        this.msg = Ui.tv(this, "جاري تحميل الطلب...", 15, Ui.MUTED, false);
        this.msg.setPadding(0, Ui.dp(this, 14), 0, Ui.dp(this, 10));
        ScrollView scroll = new ScrollView(this);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(1);
        list.addView(this.msg);
        scroll.addView(list);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(0);
        this.reject = Ui.btn(this, "رفض الكل", Ui.RED, Ui.TXT);
        this.goSel = Ui.btn(this, "تنفيذ المحدد", Ui.S2, Ui.TXT);
        this.goAll = Ui.btn(this, "تنفيذ الكل", Ui.S1, Ui.TXT);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, Ui.dp(this, 50), 1f);
        lp.setMargins(Ui.dp(this, 4), 0, 0, 0);
        row.addView(this.reject, new LinearLayout.LayoutParams(0, Ui.dp(this, 50), 1f));
        row.addView(this.goSel, lp);
        row.addView(this.goAll, new LinearLayout.LayoutParams(0, Ui.dp(this, 50), 1f));
        root.addView(row);
        this.status = Ui.tv(this, "", 14, Ui.MUTED, false);
        this.status.setPadding(0, Ui.dp(this, 10), 0, 0);
        root.addView(this.status);
        setContentView(root);

        this.goAll.setEnabled(false);
        this.goSel.setEnabled(false);
        this.reject.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                doReject();
            }
        });
        this.goAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                doRun(true);
            }
        });
        this.goSel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                doRun(false);
            }
        });
        load(list);
    }

    private void load(final LinearLayout list) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                String text;
                boolean ok = false;
                JSONArray arr = null;
                try {
                    JSONObject task = Api.task(id);
                    if (task == null) {
                        throw new IllegalStateException("الطلب غير موجود أو غير موقّع");
                    }
                    if (!Tasks.pending(task)) {
                        throw new IllegalStateException("الطلب لم يعد بانتظار القرار");
                    }
                    if (System.currentTimeMillis() > task.optLong("expiresAt", 0L)) {
                        throw new IllegalStateException("انتهت مهلة الطلب");
                    }
                    if (!"batch".equals(task.optString("type"))) {
                        throw new IllegalStateException("نوع غير متوقع");
                    }
                    JSONObject params = task.optJSONObject("params") == null ? new JSONObject() : task.optJSONObject("params");
                    arr = Batch.steps(params);
                    String owner = task.optString("accountName");
                    if (owner.isEmpty()) {
                        owner = Pair.keyMode(BatchActivity.this) ? "مفتاح إنست (بصمة " + Pair.keyFp(BatchActivity.this) + ")" : "ربط بالكود (بصمة الجهاز " + Pair.keyFp(BatchActivity.this) + ")";
                    }
                    text = "من حساب: " + owner + "\n\n" + Batch.describe(BatchActivity.this, params);
                    ok = true;
                } catch (Exception e) {
                    text = "لا يمكن تنفيذ الطلب:\n" + (e.getMessage() == null ? e.toString() : e.getMessage());
                }
                final String fText = text;
                final boolean fOk = ok;
                final JSONArray fArr = arr;
                h.post(new Runnable() {
                    @Override
                    public void run() {
                        render(list, fText, fOk, fArr);
                    }
                });
            }
        }).start();
    }

    private void render(LinearLayout list, String text, boolean ok, JSONArray arr) {
        this.steps = arr;
        this.msg.setText(text);
        this.msg.setTextColor(ok ? Ui.TXT : Ui.RED);
        if (!ok || arr == null) {
            return;
        }
        for (int i = 0; i < arr.length(); i++) {
            JSONObject s = arr.optJSONObject(i);
            if (s == null) {
                continue;
            }
            CheckBox cb = new CheckBox(this);
            cb.setText((i + 1) + ") " + Collector.label(s.optString("type")));
            cb.setTextSize(15.0f);
            cb.setTextColor(Ui.TXT);
            cb.setChecked(true);
            cb.setLayoutDirection(1);
            cb.setPadding(0, Ui.dp(this, 6), 0, Ui.dp(this, 6));
            this.boxes.add(cb);
            list.addView(cb);
            JSONObject p = s.optJSONObject("params");
            if (p != null && p.length() > 0) {
                String q = p.toString();
                if (q.length() > 140) {
                    q = q.substring(0, 140) + "…";
                }
                TextView sub = Ui.tv(this, q, 12, Ui.MUTED, false);
                sub.setPadding(Ui.dp(this, 34), 0, 0, Ui.dp(this, 6));
                sub.setBackgroundColor(Color.TRANSPARENT);
                list.addView(sub);
            }
        }
        TextView hint = Ui.tv(this, "الكل محدد. شيل علامة أي خطوة مش عايزها، وبعدها «تنفيذ المحدد».", 12, Ui.MUTED, false);
        hint.setPadding(0, Ui.dp(this, 10), 0, 0);
        list.addView(hint);
        this.goAll.setEnabled(true);
        this.goSel.setEnabled(true);
    }

    private void doReject() {
        this.goAll.setEnabled(false);
        this.goSel.setEnabled(false);
        this.reject.setEnabled(false);
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    Tasks.set(id, "decidedAt", String.valueOf(System.currentTimeMillis()));
                    Tasks.set(id, "status", "\"rejected\"");
                } catch (Exception ignored) {
                }
                h.post(new Runnable() {
                    @Override
                    public void run() {
                        Toast.makeText(BatchActivity.this, "تم الرفض", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                });
            }
        }).start();
    }

    private void doRun(final boolean all) {
        this.goAll.setEnabled(false);
        this.goSel.setEnabled(false);
        this.reject.setEnabled(false);
        this.status.setText("بينفّذ...");
        final Context ctx = getApplicationContext();
        final boolean[] pick = new boolean[this.boxes.size()];
        int chosen = 0;
        for (int i = 0; i < pick.length; i++) {
            pick[i] = all || this.boxes.get(i).isChecked();
            if (pick[i]) {
                chosen++;
            }
        }
        if (chosen == 0) {
            this.status.setText("مفيش خطوة محددة");
            this.goAll.setEnabled(true);
            this.goSel.setEnabled(true);
            this.reject.setEnabled(true);
            return;
        }
        new Thread(new Runnable() {
            @Override
            public void run() {
                String note;
                try {
                    JSONObject task = Api.task(id);
                    if (task == null || !Tasks.pending(task)) {
                        throw new IllegalStateException("الطلب لم يعد بانتظار القرار");
                    }
                    if (System.currentTimeMillis() > task.optLong("expiresAt", 0L)) {
                        Tasks.set(id, "status", "\"expired\"");
                        throw new IllegalStateException("انتهت مهلة الطلب");
                    }
                    JSONObject params = task.optJSONObject("params") == null ? new JSONObject() : task.optJSONObject("params");
                    JSONArray arr = Batch.steps(params);
                    Tasks.set(id, "decidedAt", String.valueOf(System.currentTimeMillis()));
                    Tasks.set(id, "status", "\"approved\"");
                    JSONObject result = Batch.run(ctx, arr, pick);
                    Tasks.setEnc(id, "batch", result);
                    Tasks.set(id, "status", "\"done\"");
                    SessLog.add(ctx, "batch: " + result.optInt("done") + " نجح، " + result.optInt("failed") + " فشل، " + result.optInt("skipped") + " اتخطى");
                    note = "تم: " + result.optInt("done") + " نجح، " + result.optInt("failed") + " فشل، " + result.optInt("skipped") + " متخطى";
                } catch (Exception e) {
                    note = "فشل: " + (e.getMessage() == null ? e.toString() : e.getMessage());
                    try {
                        JSONObject err = new JSONObject();
                        err.put("error", note);
                        Tasks.setEnc(id, "batch", err);
                        Tasks.set(id, "status", "\"error\"");
                    } catch (Exception ignored) {
                    }
                }
                final String fNote = note;
                h.post(new Runnable() {
                    @Override
                    public void run() {
                        status.setText(fNote);
                        Toast.makeText(BatchActivity.this, fNote, Toast.LENGTH_LONG).show();
                    }
                });
            }
        }).start();
    }
}
